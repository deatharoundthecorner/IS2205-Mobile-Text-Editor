package com.editor.core.features.editor.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.editor.core.data.repository.DiskFileRepository
import com.editor.core.features.editor.domain.TextFile
import com.editor.core.features.versioncontrol.DiffEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * MVVM ViewModel managing editor UI state and business logic orchestration.
 * Exposes StateFlow for reactive UI binding and provides functional operations.
 * All coroutines are scoped to ViewModel lifecycle for automatic cleanup.
 */
class EditorViewModel(
    private val repository: DiskFileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<EditorUiState>(EditorUiState.Idle)
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    /**
     * Loads a file from disk and updates UI state.
     * Emits Loading state during operation, then Success or Error.
     *
     * @param path Absolute file path to open
     */
    fun openFile(path: String) {
        viewModelScope.launch {
            _uiState.value = EditorUiState.Loading

            val result = runCatching {
                repository.readFile(path)
            }

            _uiState.value = result.fold(
                onSuccess = { file ->
                    EditorUiState.Success(file = file, message = "File opened: ${file.name}")
                },
                onFailure = { exception ->
                    EditorUiState.Error(exception)
                }
            )
        }
    }

    /**
     * Saves file content to disk and commits version snapshot.
     * Updates UI state to reflect save operation result.
     *
     * @param name File name
     * @param path Absolute file path
     * @param content Text content to save
     */
    fun saveFile(name: String, path: String, content: String) {
        viewModelScope.launch {
            _uiState.value = EditorUiState.Loading

            val result = runCatching {
                // Create TextFile domain object
                val file = TextFile(
                    name = name,
                    path = path,
                    content = content,
                    isReadOnly = false
                )

                // Write to disk
                repository.writeFile(file)

                // Commit version snapshot
                repository.saveVersionSnapshot(path, "Manual save at ${System.currentTimeMillis()}")

                file
            }

            _uiState.value = result.fold(
                onSuccess = { file ->
                    EditorUiState.Success(file = file, message = "File saved successfully")
                },
                onFailure = { exception ->
                    EditorUiState.Error(exception)
                }
            )
        }
    }

    /**
     * Rolls back file to a previous version snapshot.
     * Applies patch from target version and saves new version with rollback message.
     *
     * @param path Absolute file path
     * @param targetSnapshotText Complete text of target version
     * @param commitMsg Rollback commit message
     */
    fun rollBackToVersion(
        path: String,
        targetSnapshotText: String,
        commitMsg: String
    ) {
        viewModelScope.launch {
            _uiState.value = EditorUiState.Loading

            val result = runCatching {
                // Create rollback file
                val rollbackFile = TextFile(
                    name = java.io.File(path).name,
                    path = path,
                    content = targetSnapshotText,
                    isReadOnly = false
                )

                // Write to disk
                repository.writeFile(rollbackFile)

                // Commit rollback as new version
                repository.saveVersionSnapshot(path, commitMsg)

                rollbackFile
            }

            _uiState.value = result.fold(
                onSuccess = { file ->
                    EditorUiState.Success(file = file, message = "Rolled back to previous version")
                },
                onFailure = { exception ->
                    EditorUiState.Error(exception)
                }
            )
        }
    }

    /**
     * Clears the current UI state back to Idle.
     */
    fun clearError() {
        _uiState.value = EditorUiState.Idle
    }
}
