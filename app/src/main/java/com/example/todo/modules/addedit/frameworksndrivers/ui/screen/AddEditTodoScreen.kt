package com.example.todo.modules.addedit.frameworksndrivers.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import com.example.todo.common.entity.models.Priority
import com.example.todo.modules.addedit.frameworksndrivers.ui.models.AddEditUiState
import com.example.todo.modules.addedit.frameworksndrivers.ui.screen.components.ColorPicker
import com.example.todo.modules.addedit.interfaceadapters.viewmodel.AddEditTodoViewModel
import com.example.todo.modules.addedit.interfaceadapters.viewmodel.events.AddEditTodoViewModelEvents
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun AddEditTodoScreen(
    todoId: String?,
    onNavigateBack: () -> Unit,
) {
    val viewModel: AddEditTodoViewModel = koinViewModel { parametersOf(todoId) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.navEvents.collect { event ->
            when (event) {
                is AddEditTodoViewModelEvents.NavigateUp -> onNavigateBack()
                is AddEditTodoViewModelEvents.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    AddEditContent(state = state, isEditing = todoId != null)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditContent(state: AddEditUiState, isEditing: Boolean) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Todo" else "New Todo") },
                navigationIcon = {
                    IconButton(onClick = { state.onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.title,
                onValueChange = { state.onTitleChange(it) },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
            OutlinedTextField(
                value = state.description,
                onValueChange = { state.onDescriptionChange(it) },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 3
            )
            Text("PRIORITY", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Priority.entries.forEach { prio ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = state.priority == prio,
                            onClick = { state.onPriorityChange(prio) }
                        )
                        Text(
                            text = prio.name.lowercase().replaceFirstChar { it.titlecase() },
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
            Text("COLOR TAG", style = MaterialTheme.typography.titleSmall)
            ColorPicker(
                selectedColorCode = state.colorCode,
                onColorSelected = { state.onColorChange(it) }
            )
            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { state.onSave() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Todo")
            }
        }
    }
}
