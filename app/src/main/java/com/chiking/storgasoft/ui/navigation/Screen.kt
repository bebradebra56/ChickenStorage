package com.chiking.storgasoft.ui.navigation

sealed class Screen(val route: String) {
    object Main : Screen("main")
    object AddBatch : Screen("add_batch")
    object Storage : Screen("storage")
    object BatchDetails : Screen("batch_details/{batchId}") {
        fun createRoute(batchId: Long) = "batch_details/$batchId"
    }
    object Calendar : Screen("calendar")
    object Analytics : Screen("analytics")
    object Settings : Screen("settings")
}

