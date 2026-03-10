package com.example.contactos_app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.contactos_app.ui.screens.AddEditContactScreen
import com.example.contactos_app.ui.screens.ContactDetailScreen
import com.example.contactos_app.ui.screens.ContactListScreen
import com.example.contactos_app.viewmodel.ContactViewModel

@Composable
fun AppNavigation(
    contactViewModel: ContactViewModel
) {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "contact_list"
    ) {

        // Pantalla lista de contactos
        composable("contact_list") {

            ContactListScreen(
                contactViewModel = contactViewModel,

                onContactClick = { contactId ->
                    navController.navigate("contact_detail/$contactId")
                },

                onAddClick = {
                    navController.navigate("add_contact")
                }
            )
        }

        // Pantalla detalle de contacto
        composable(
            route = "contact_detail/{contactId}",
            arguments = listOf(
                navArgument("contactId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val contactId = backStackEntry.arguments?.getInt("contactId") ?: 0

            ContactDetailScreen(
                contactId = contactId,
                contactViewModel = contactViewModel,

                onBackClick = {
                    navController.popBackStack()
                },

                onEditClick = {
                    navController.navigate("edit_contact/$contactId")
                }
            )
        }

        // Pantalla agregar contacto
        composable("add_contact") {

            AddEditContactScreen(
                isEditing = false,
                contactId = 0,
                contactViewModel = contactViewModel,

                onBackClick = {
                    navController.popBackStack()
                },

                onSaveClick = {
                    navController.popBackStack()
                }
            )
        }

        // Pantalla editar contacto
        composable(
            route = "edit_contact/{contactId}",
            arguments = listOf(
                navArgument("contactId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val contactId = backStackEntry.arguments?.getInt("contactId") ?: 0

            AddEditContactScreen(
                isEditing = true,
                contactId = contactId,
                contactViewModel = contactViewModel,

                onBackClick = {
                    navController.popBackStack()
                },

                onSaveClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}