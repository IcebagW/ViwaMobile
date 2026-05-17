package com.viwa.mobile.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.viwa.mobile.ui.screens.todo.TodoScreen
import com.viwa.mobile.ui.screens.health.HealthScreen
import com.viwa.mobile.ui.screens.home.HomeScreen
import com.viwa.mobile.ui.screens.mood.MoodScreen
import com.viwa.mobile.ui.screens.profile.ProfileScreen
import com.viwa.mobile.ui.theme.PinkPrimary
import com.viwa.mobile.ui.theme.TodoSky

data class TabItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val accentColor: Color? = null
)

@Composable
fun MainScreen() {
    val tabs = listOf(
        TabItem("首页", Icons.Filled.Home, Icons.Outlined.Home),
        TabItem("待办", Icons.Filled.CheckCircle, Icons.Outlined.CheckCircle, TodoSky),
        TabItem("健康", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
        TabItem("心情", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
        TabItem("我的", Icons.Filled.Person, Icons.Outlined.Person)
    )

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 4.dp
            ) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                imageVector = if (selectedTab == index) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label
                            )
                        },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PinkPrimary,
                            selectedTextColor = PinkPrimary
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    (fadeIn(animationSpec = spring(dampingRatio = 0.7f)) +
                            scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = 0.7f)))
                        .togetherWith(
                            fadeOut(animationSpec = spring(dampingRatio = 0.7f)) +
                                    scaleOut(targetScale = 0.94f, animationSpec = spring(dampingRatio = 0.7f))
                        )
                },
                label = "tab_transition"
            ) { tab ->
                when (tab) {
                    0 -> HomeScreen()
                    1 -> TodoScreen()
                    2 -> HealthScreen()
                    3 -> MoodScreen()
                    4 -> ProfileScreen()
                }
            }
        }
    }
}
