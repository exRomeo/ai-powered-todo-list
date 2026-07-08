package com.example.todo.modules.todolist.frameworksndrivers.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todo.modules.todolist.frameworksndrivers.ui.models.TodoListUiState
import com.example.todo.modules.todolist.frameworksndrivers.ui.screen.components.TodoCard
import com.example.todo.modules.todolist.interfaceadapters.viewmodel.TodoListViewModel
import com.example.todo.modules.todolist.interfaceadapters.viewmodel.events.TodoListViewModelEvents
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListScreen(
    onNavigateToAdd: () -> Unit,
    onNavigateToEdit: (String) -> Unit,
    viewModel: TodoListViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.navEvents.collect { event ->
            when (event) {
                is TodoListViewModelEvents.OpenAddTodo -> onNavigateToAdd()
                is TodoListViewModelEvents.OpenEditTodo -> onNavigateToEdit(event.todoId)
                is TodoListViewModelEvents.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    TodoListContent(state = state)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListContent(state: TodoListUiState) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("My Todos (Offline-First)") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { state.onAddClick() }) {
                Icon(Icons.Default.Add, contentDescription = "Add Todo")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (state.todos.isEmpty()) {
                Text(
                    text = "No todos yet. Tap + to add one!",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.todos, key = { it.id }) { todo ->
                        TodoCard(todo = todo)
                    }
                }
            }
        }
    }
}
