package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.SpiceDatabase
import com.example.data.SpiceRepository
import com.example.ui.RempahAppUI
import com.example.ui.SpiceViewModel
import com.example.ui.SpiceViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Initialize Room Database & repositories
    val database = SpiceDatabase.getDatabase(applicationContext)
    val repository = SpiceRepository(database.spiceDao())
    val factory = SpiceViewModelFactory(repository)
    val viewModel = ViewModelProvider(this, factory)[SpiceViewModel::class.java]

    setContent {
      MyApplicationTheme {
        RempahAppUI(viewModel = viewModel)
      }
    }
  }
}

