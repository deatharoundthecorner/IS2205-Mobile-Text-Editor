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
import kotlinx.coroutines.flow.collect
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
        val repository = DiskFileRepository(fileDao)
        val factory = EditorViewModelFactory(repository)

        viewModel = ViewModelProvider(this, factory)[EditorViewModel::class.java]

        // Setup UI state collection
        setupUiStateCollection()

        // Load file if provided in intent
        intent.getStringExtra("file_path")?.let { filePath ->
            currentFilePath = filePath
            viewModel.openFile(filePath)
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
                        editText.setText(state.file.content)
                        currentFilePath = state.file.path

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

                        // Log exception for debugging
                        android.util.Log.e("EditorActivity", "UI Error", state.throwable)
                    }
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_editor, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_save -> {
                saveCurrentFile()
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
        val filePath = currentFilePath ?: run {
            Toast.makeText(this, "No file loaded", Toast.LENGTH_SHORT).show()
            return
        }

        val fileName = java.io.File(filePath).name
        val content = editText.text.toString()

        viewModel.saveFile(fileName, filePath, content)
    }

    override fun onPause() {
        super.onPause()
        // Optional: Auto-save on pause for safety
        // saveCurrentFile()
    }
}
