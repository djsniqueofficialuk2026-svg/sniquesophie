package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.data.AppDatabase
import com.example.data.LoveRepository
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: LoveViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize offline Room Database & Repository
        val database = AppDatabase.getDatabase(applicationContext, lifecycleScope)
        val repository = LoveRepository(database)

        // Initialize ViewModel using Factory
        val factory = LoveViewModelFactory(application, repository)
        viewModel = ViewModelProvider(this, factory)[LoveViewModel::class.java]

        setContent {
            val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
            val lang by viewModel.language.collectAsStateWithLifecycle()

            MyApplicationTheme(darkTheme = isDarkMode) {
                // Main Navigation Layout Frame
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Explore) }
                val backStack = remember { mutableStateListOf<Screen>(Screen.Explore) }

                fun navigateTo(screen: Screen) {
                    // Prevent duplicate consecutive screens
                    if (backStack.lastOrNull() != screen) {
                        backStack.add(screen)
                    }
                    currentScreen = screen
                }

                fun navigateBack() {
                    if (backStack.size > 1) {
                        backStack.removeAt(backStack.size - 1)
                        currentScreen = backStack.last()
                    }
                }

                // Handle Hardware Backpresses gracefully
                BackHandler(enabled = backStack.size > 1) {
                    navigateBack()
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize().testTag("main_scaffold"),
                    bottomBar = {
                        // Only show bottom navigation on root-level screens
                        val isRootScreen = currentScreen in listOf(
                            Screen.Explore,
                            Screen.AiWriter,
                            Screen.Favorites,
                            Screen.Search,
                            Screen.Settings
                        )
                        if (isRootScreen) {
                            NavigationBar(
                                modifier = Modifier.testTag("bottom_nav_bar"),
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 8.dp
                            ) {
                                NavigationBarItem(
                                    selected = currentScreen == Screen.Explore,
                                    onClick = {
                                        backStack.clear()
                                        navigateTo(Screen.Explore)
                                    },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                    label = { Text(if (lang == "English") "Explore" else "Saka") },
                                    modifier = Modifier.testTag("nav_explore")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == Screen.AiWriter,
                                    onClick = {
                                        backStack.clear()
                                        backStack.add(Screen.Explore)
                                        navigateTo(Screen.AiWriter)
                                    },
                                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI Writer") },
                                    label = { Text("AI Writer") },
                                    modifier = Modifier.testTag("nav_ai_writer")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == Screen.Favorites,
                                    onClick = {
                                        backStack.clear()
                                        backStack.add(Screen.Explore)
                                        navigateTo(Screen.Favorites)
                                    },
                                    icon = { Icon(Icons.Default.Favorite, contentDescription = "Favorites") },
                                    label = { Text(if (lang == "English") "Favorites" else "Ebirunze") },
                                    modifier = Modifier.testTag("nav_favorites")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == Screen.Search,
                                    onClick = {
                                        backStack.clear()
                                        backStack.add(Screen.Explore)
                                        navigateTo(Screen.Search)
                                    },
                                    icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                                    label = { Text(if (lang == "English") "Search" else "Noonya") },
                                    modifier = Modifier.testTag("nav_search")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == Screen.Settings,
                                    onClick = {
                                        backStack.clear()
                                        backStack.add(Screen.Explore)
                                        navigateTo(Screen.Settings)
                                    },
                                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                                    label = { Text(if (lang == "English") "Settings" else "Entegeka") },
                                    modifier = Modifier.testTag("nav_settings")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentScreen) {
                            is Screen.Explore -> {
                                ExploreScreen(
                                    viewModel = viewModel,
                                    onNavigate = { navigateTo(it) },
                                    onSelectSmsCategory = { viewModel.selectSmsCategory(it) }
                                )
                            }
                            is Screen.CategoryViewer -> {
                                CategoryViewerScreen(
                                    viewModel = viewModel,
                                    onBack = { navigateBack() }
                                )
                            }
                            is Screen.StoryChapters -> {
                                StoryChaptersScreen(
                                    viewModel = viewModel,
                                    onNavigate = { navigateTo(it) },
                                    onBack = { navigateBack() }
                                )
                            }
                            is Screen.StoryReader -> {
                                StoryReaderScreen(
                                    viewModel = viewModel,
                                    onBack = { navigateBack() }
                                )
                            }
                            is Screen.Riddles -> {
                                RiddlesScreen(
                                    viewModel = viewModel,
                                    onBack = { navigateBack() }
                                )
                            }
                            is Screen.Proverbs -> {
                                ProverbsScreen(
                                    viewModel = viewModel,
                                    onBack = { navigateBack() }
                                )
                            }
                            is Screen.Advice -> {
                                AdviceScreen(
                                    viewModel = viewModel,
                                    onBack = { navigateBack() }
                                )
                            }
                            is Screen.Quotes -> {
                                QuotesScreen(
                                    viewModel = viewModel,
                                    onBack = { navigateBack() }
                                )
                            }
                            is Screen.Poems -> {
                                PoemsScreen(
                                    viewModel = viewModel,
                                    onNavigate = { navigateTo(it) },
                                    onBack = { navigateBack() }
                                )
                            }
                            is Screen.PoemReader -> {
                                PoemReaderScreen(
                                    viewModel = viewModel,
                                    onBack = { navigateBack() }
                                )
                            }
                            is Screen.AiWriter -> {
                                AiWriterScreen(viewModel = viewModel)
                            }
                            is Screen.Favorites -> {
                                FavoritesScreen(
                                    viewModel = viewModel,
                                    onNavigate = { navigateTo(it) }
                                )
                            }
                            is Screen.Search -> {
                                SearchScreen(
                                    viewModel = viewModel,
                                    onNavigate = { navigateTo(it) }
                                )
                            }
                            is Screen.Settings -> {
                                SettingsScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
