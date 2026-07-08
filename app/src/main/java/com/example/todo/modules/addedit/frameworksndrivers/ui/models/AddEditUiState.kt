package com.example.todo.modules.addedit.frameworksndrivers.ui.models

import com.example.todo.common.entity.models.Priority

data class AddEditUiState(
    val isLoading: Boolean = false,
    val title: String = "",
    val description: String = "",
    val priority: Priority = Priority.MEDIUM,
    val category: String = "General",
    val colorCode: String = "#FF202124",
    val dueDate: Long? = null,
    val errorMessage: String? = null,
    val isSaved: Boolean = false,
    val onTitleChange: (String) -> Unit = {},
    val onDescriptionChange: (String) -> Unit = {},
    val onPriorityChange: (Priority) -> Unit = {},
    val onCategoryChange: (String) -> Unit = {},
    val onColorChange: (String) -> Unit = {},
    val onDueDateChange: (Long?) -> Unit = {},
    val onSave: () -> Unit = {},
    val onBack: () -> Unit = {}
)
