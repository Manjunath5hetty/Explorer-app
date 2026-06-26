package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.screens.MapScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.SafetyScreen
import com.example.ui.screens.SettingsScreen
import com.example.viewmodel.ExplorerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: ExplorerViewModel = viewModel()
                MainAppFrame(viewModel = viewModel)
            }
        }
    }
}

enum class NavigationTab(val title: String, val filledIcon: ImageVector, val outlinedIcon: ImageVector, val tag: String) {
    MAP("Map", Icons.Default.Map, Icons.Outlined.Map, "tab_map"),
    EXPLORE("Explore", Icons.Default.Explore, Icons.Outlined.Explore, "tab_explore"),
    SAFETY("Safety", Icons.Default.Shield, Icons.Outlined.Shield, "tab_safety"),
    SETTINGS("Settings", Icons.Default.Settings, Icons.Outlined.Settings, "tab_settings")
}

@Composable
fun MainAppFrame(viewModel: ExplorerViewModel) {
    var currentTab by remember { mutableStateOf(NavigationTab.MAP) }
    val activeSOS by viewModel.activeSOS.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            // Hide Bottom navigation bar if there is an active distress event to keep traveler focused on safety
            if (activeSOS == null) {
                NavigationBar(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .height(72.dp)
                        .testTag("app_navigation_bar")
                ) {
                    NavigationTab.values().forEach { tab ->
                        val isSelected = currentTab == tab
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) tab.filledIcon else tab.outlinedIcon,
                                    contentDescription = tab.title,
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            label = { Text(tab.title) },
                            modifier = Modifier.testTag(tab.tag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (activeSOS == null) innerPadding.calculateBottomPadding() else 0.dp)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Crossfade(targetState = currentTab, label = "tab_fade") { tab ->
                when (tab) {
                    NavigationTab.MAP -> MapScreen(viewModel = viewModel)
                    NavigationTab.EXPLORE -> ExploreScreen(viewModel = viewModel)
                    NavigationTab.SAFETY -> SafetyScreen(viewModel = viewModel)
                    NavigationTab.SETTINGS -> SettingsScreen(viewModel = viewModel)
                }
            }
        }
    }
}
