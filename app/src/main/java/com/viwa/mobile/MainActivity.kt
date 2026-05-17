package com.viwa.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.viwa.mobile.ui.navigation.ViwaNavGraph
import com.viwa.mobile.ui.theme.ViwaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ViwaTheme {
                val navController = rememberNavController()
                ViwaNavGraph(navController = navController)
            }
        }
    }
}
