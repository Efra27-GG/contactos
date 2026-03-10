package com.example.contactos.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.contactos.ui.screens.detail.ContactDetailScreen
import com.example.contactos.ui.screens.form.ContactFormScreen
import com.example.contactos.ui.screens.list.ContactListScreen
import com.example.contactos.viewmodel.ContactViewModel
@Composable
fun AppNavGraph(
    navController: NavHostController,
    viewModel: ContactViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Routes.CONTACT_LIST,
        modifier = modifier
    ) {
        composable(Routes.CONTACT_LIST) {
            ContactListScreen(
                viewModel = viewModel,
                onAddContact = {
                    navController.navigate(Routes.CONTACT_FORM)
                },
                onContactClick = { contactId ->
                    navController.navigate("${Routes.CONTACT_DETAIL}/$contactId")
                }
            )
        }

        composable(
            route = Routes.CONTACT_DETAIL_ROUTE,
            arguments = listOf(
                navArgument(Routes.CONTACT_ID_ARG) {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val contactId = backStackEntry.arguments?.getInt(Routes.CONTACT_ID_ARG) ?: 0

            ContactDetailScreen(
                contactId = contactId,
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                },
                onEdit = {
                    navController.navigate("${Routes.CONTACT_FORM}/$contactId")
                },
                onDeleted = {
                    navController.navigate(Routes.CONTACT_LIST) {
                        popUpTo(Routes.CONTACT_LIST) { inclusive = false }
                    }
                }
            )
        }

        composable(Routes.CONTACT_FORM) {
            ContactFormScreen(
                contactId = null,
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                },
                onSaved = { newContactId ->
                    navController.navigate("${Routes.CONTACT_DETAIL}/$newContactId") {
                        popUpTo(Routes.CONTACT_FORM) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.CONTACT_FORM_EDIT_ROUTE,
            arguments = listOf(
                navArgument(Routes.CONTACT_ID_ARG) {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val contactId = backStackEntry.arguments?.getInt(Routes.CONTACT_ID_ARG)

            ContactFormScreen(
                contactId = contactId,
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                },
                onSaved = { updatedId ->
                    navController.navigate("${Routes.CONTACT_DETAIL}/$updatedId") {
                        popUpTo("${Routes.CONTACT_DETAIL}/$updatedId") { inclusive = true }
                    }
                }
            )
        }
    }
}