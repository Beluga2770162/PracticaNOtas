package com.example.notas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.notas.data.local.NoteDatabase
import com.example.notas.repository.NoteRepository
import com.example.notas.ui.NoteScreen
import com.example.notas.ui.NoteViewModel
import com.example.notas.ui.NoteViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        val database = NoteDatabase.getDatabase(this)


        val repository = NoteRepository(database.noteDao(), this)

        setContent {
            MaterialTheme {
                Surface(color = MaterialTheme.colorScheme.background) {


                    val factory = NoteViewModelFactory(repository)
                    val viewModel: NoteViewModel = viewModel(factory = factory)


                    NoteScreen(viewModel = viewModel)
                }
            }
        }
    }
}