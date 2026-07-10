package com.editor.core.features.editor.ui

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.editor.core.R
import com.editor.core.data.local.AppDatabase
import com.editor.core.data.repository.DiskFileRepository
import kotlinx.coroutines.launch

/**
 * Main editor activity implementing Material 3 design.
 * Uses ViewBinding for safe view access.
 * Manages file operations through EditorViewModel with lifecycle-aware coroutines.
 */
class EditorActivity : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var editText: EditText
    private lateinit var progressBar: ProgressBar
    private lateinit var viewModel: EditorViewModel

    private var currentFilePath: String? = null

    // SAF launcher for opening files
    private val openDocumentLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            persistUriPermission(it, writable = false)
            currentFilePath = it.toString()
            viewModel.openFile(it.toString())
        }
    }

    // SAF launcher for Save As
    private val createDocumentLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        uri?.let {
            persistUriPermission(it, writable = true)
            currentFilePath = it.toString()
            val displayName = getFileNameFromUri(it) ?: "document.txt"
            val content = editText.text.toString()
            viewModel.saveFile(displayName, it.toString(), content)
        }
    }

    private fun persistUriPermission(uri: android.net.Uri, writable: Boolean) {
        // Try to persist READ permission
        try {
            contentResolver.takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (e: SecurityException) {
            // Ignore if provider doesn't support persistable permission
        }

        // Try to persist WRITE permission separately
        if (writable) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (e: SecurityException) {
                // Ignore
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editor)

        // Initialize views
        toolbar = findViewById(R.id.toolbar)
        editText = findViewById(R.id.editText)
        progressBar = findViewById(R.id.progressBar)

        // Setup toolbar as action bar
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Text Editor"

        // Initialize ViewModel with dependencies
        val database = AppDatabase.getInstance(applicationContext)
        val fileDao = database.fileDao()
        val repository = DiskFileRepository(applicationContext, fileDao)
        val factory = EditorViewModelFactory(repository)

        viewModel = ViewModelProvider(this, factory)[EditorViewModel::class.java]

        // Setup UI state collection
        setupUiStateCollection()

        // Load file if provided in intent, otherwise trigger new blank document flow
        val filePath = intent.getStringExtra("file_path")
        if (filePath != null) {
            currentFilePath = filePath
            viewModel.openFile(filePath)
        } else {
            viewModel.createNewDocument()
        }
    }

    /**
     * Sets up lifecycle-aware collection of UI state changes.
     * Updates views reactively when ViewModel state changes.
     */
    private fun setupUiStateCollection() {
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                when (state) {
                    is EditorUiState.Idle -> {
                        progressBar.visibility = android.view.View.GONE
                    }

                    is EditorUiState.Loading -> {
                        progressBar.visibility = android.view.View.VISIBLE
                    }

                    is EditorUiState.Success -> {
                        progressBar.visibility = android.view.View.GONE
                        
                        // Avoid triggering text changes if same to keep typing scroll position
                        val currentText = editText.text.toString()
                        if (currentText != state.file.content) {
                            editText.setText(state.file.content)
                        }
                        
                        currentFilePath = state.file.path
                        supportActionBar?.title = state.file.name

                        state.message?.let { message ->
                            Toast.makeText(this@EditorActivity, message, Toast.LENGTH_SHORT)
                                .show()
                        }
                    }

                    is EditorUiState.Error -> {
                        progressBar.visibility = android.view.View.GONE

                        val errorMessage = state.throwable.message ?: "Unknown error occurred"
                        Toast.makeText(
                            this@EditorActivity,
                            "Error: $errorMessage",
                            Toast.LENGTH_LONG
                        ).show()

                        android.util.Log.e("EditorActivity", "UI Error", state.throwable)
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.encoding.collect {
                invalidateOptionsMenu()
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_editor, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        menu?.findItem(R.id.action_encoding)?.let { item ->
            item.title = getString(R.string.action_encoding, viewModel.encoding.value)
        }
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_new -> {
                viewModel.createNewDocument()
                true
            }

            R.id.action_open -> {
                openDocumentLauncher.launch(arrayOf("text/*", "application/*", "*/*"))
                true
            }

            R.id.action_save -> {
                saveCurrentFile()
                true
            }

            R.id.action_save_as -> {
                val defaultName = currentFilePath?.let {
                    getFileNameFromUri(android.net.Uri.parse(it))
                } ?: "unnamed.txt"
                createDocumentLauncher.launch(defaultName)
                true
            }

            R.id.action_recents -> {
                showRecentFilesDialog()
                true
            }

            R.id.action_encoding -> {
                showEncodingSelectionDialog()
                true
            }

            android.R.id.home -> {
                finish()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    /**
     * Saves the current file content through ViewModel.
     * Extracts content from EditText and triggers save operation.
     */
    private fun saveCurrentFile() {
        val filePath = currentFilePath
        if (filePath == null || filePath == "unsaved://new_document") {
            createDocumentLauncher.launch("unnamed.txt")
            return
        }

        val name = getFileNameFromUri(android.net.Uri.parse(filePath)) ?: "document.txt"
        val content = editText.text.toString()

        viewModel.saveFile(name, filePath, content)
    }

    private fun showRecentFilesDialog() {
        val files = viewModel.recentFiles.value
            .filter { it.path.isNotBlank() && it.path != "unsaved://new_document" }
            .distinctBy { it.path }

        if (files.isEmpty()) {
            Toast.makeText(this, "No recent files", Toast.LENGTH_SHORT).show()
            return
        }

        val items = files.map { it.name }.toTypedArray()
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Recent Files")
            .setItems(items) { _, which ->
                val selectedFile = files[which]
                currentFilePath = selectedFile.path
                viewModel.openFile(selectedFile.path)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEncodingSelectionDialog() {
        val encodings = arrayOf("UTF-8", "UTF-16", "US-ASCII")
        val currentEncoding = viewModel.encoding.value
        val checkedItem = encodings.indexOf(currentEncoding)

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Select Encoding")
            .setSingleChoiceItems(encodings, checkedItem) { dialog, which ->
                viewModel.setEncoding(encodings[which])
                dialog.dismiss()
                Toast.makeText(this, "Encoding set to ${encodings[which]}", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun getFileNameFromUri(uri: android.net.Uri): String? {
        if (uri.scheme == "content") {
            val cursor = contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        return it.getString(nameIndex)
                    }
                }
            }
        }
        return uri.path?.let { java.io.File(it).name }
    }

    override fun onPause() {
        super.onPause()
    }
}
