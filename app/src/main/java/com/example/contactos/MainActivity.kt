package com.example.contactos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.navigation.compose.rememberNavController
import com.example.contactos.data.local.ContactDatabase
import com.example.contactos.data.repository.ContactRepository
import com.example.contactos.navigation.AppNavGraph
import com.example.contactos.ui.theme.ContactosTheme
import com.example.contactos.viewmodel.ContactViewModel
import com.example.contactos.viewmodel.ContactViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: ContactViewModel by viewModels {
        ContactViewModelFactory(
            ContactRepository(
                ContactDatabase.getDatabase(applicationContext).contactDao()
            )
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ContactosTheme {
                val navController = rememberNavController()
                AppNavGraph(
                    navController = navController,
                    viewModel = viewModel
                )
            }
        }
    }
}