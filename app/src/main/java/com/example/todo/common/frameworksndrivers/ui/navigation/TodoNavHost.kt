package com.example.todo.common.frameworksndrivers.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.todo.modules.addedit.frameworksndrivers.ui.screen.AddEditTodoScreen
import com.example.todo.modules.todolist.frameworksndrivers.ui.screen.TodoListScreen
import kotlinx.serialization.Serializable

@Serializable
data object TodoListRoute

@Serializable
data class AddEditTodoRoute(val todoId: String? = null)

@Composable
fun TodoNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = TodoListRoute,
        modifier = modifier
    ) {
        composable<TodoListRoute> {
            TodoListScreen(
                onNavigateToAdd = {
                    navController.navigate(AddEditTodoRoute(todoId = null))
                },
                onNavigateToEdit = { id ->
                    navController.navigate(AddEditTodoRoute(todoId = id))
                }
            )
        }
        composable<AddEditTodoRoute> { backStackEntry ->
            val route: AddEditTodoRoute = backStackEntry.toRoute()
            AddEditTodoScreen(
                todoId = route.todoId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
