package com.example.todo.frameworksndrivers.appfunctions

import com.example.todo.entity.TodoItem

/**
 * Gateway contract for interacting with remote Firebase App Functions (Cloud Functions).
 *
 * This service provides structured triggers for server-side computing tasks that exceed client capabilities,
 * such as natural language processing for task categorization, batch analytics, and AI summaries.
 *
 * @see [com.google.firebase.functions.FirebaseFunctions]
 */
interface TodoAppFunctionsService {

    /**
     * Invokes the remote `summarizeUserTasks` Cloud Function to generate an AI executive summary
     * of all pending tasks for the current user.
     *
     * @param ownerDeviceId The anonymous device identifier whose tasks should be summarized.
     * @param maxTasks The maximum number of recent tasks to include in the summary analysis (default: 50).
     * @return A Result wrapping the generated markdown summary string if successful, or an exception
     *         if network connection fails or remote execution times out.
     */
    suspend fun generateTaskSummary(ownerDeviceId: String, maxTasks: Int = 50): Result<String>

    /**
     * Invokes the remote `autoCategorizeTask` Cloud Function to analyze task title and description
     * and recommend an appropriate category and priority level.
     *
     * @param title The title of the todo item to analyze.
     * @param description The detailed description of the todo item.
     * @return A Result containing a Pair of (RecommendedCategory: String, RecommendedPriority: String).
     */
    suspend fun suggestTaskCategoryAndPriority(title: String, description: String): Result<Pair<String, String>>
}
