package com.example.contactos_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.contactos_app.data.local.ContactDatabase
import com.example.contactos_app.navigation.AppNavigation
import com.example.contactos_app.repository.ContactRepository
import com.example.contactos_app.ui.theme.Contactos_appTheme
import com.example.contactos_app.viewmodel.ContactViewModel
import com.example.contactos_app.viewmodel.ContactViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = Room.databaseBuilder(
            applicationContext,
            ContactDatabase::class.java,
            "contact_database"
        )
            .fallbackToDestructiveMigration()
            .build()

        val repository = ContactRepository(database.contactDao())

        setContent {
            Contactos_appTheme {
                val contactViewModel: ContactViewModel = viewModel(
                    factory = ContactViewModelFactory(repository)
                )

                AppNavigation(contactViewModel = contactViewModel)
            }
        }
    }
}