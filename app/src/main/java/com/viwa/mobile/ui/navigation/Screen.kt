package com.viwa.mobile.ui.navigation

sealed class Screen(val route: String) {
    data object Welcome : Screen("welcome")
    data object Main : Screen("main")
}

sealed class BottomTab(val route: String, val label: String) {
    data object Home : BottomTab("home", "首页")
    data object Todo : BottomTab("todo", "待办")
    data object Health : BottomTab("health", "健康")
    data object Mood : BottomTab("mood", "心情")
    data object Profile : BottomTab("profile", "我的")
}
