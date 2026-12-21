package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.RiderBlack
import com.example.ui.theme.RiderCardBg
import com.example.ui.theme.RiderSkyBlue
import com.example.ui.theme.RiderTextPrimary
import com.example.ui.theme.RiderTextSecondary
import com.example.ui.theme.RiderWebCraftTheme
import com.example.ui.viewmodel.RiderViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Projects : Screen("projects", "Projects", Icons.Default.Folder)
    object CreateApp : Screen("create_app", "Create", Icons.Default.AddCircle)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themePrefs = remember {
                getSharedPreferences("rider_webcraft_settings", MODE_PRIVATE)
            }
            var isDarkTheme by remember {
                mutableStateOf(themePrefs.getBoolean("dark_theme", true))
            }

            RiderWebCraftTheme(darkTheme = isDarkTheme) {
                val navController = rememberNavController()
                val viewModel: RiderViewModel = viewModel()
                val projects by viewModel.projects.collectAsState()
                val buildMessage by viewModel.buildMessage.collectAsState()

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val items = listOf(
                    Screen.Home,
                    Screen.Projects,
                    Screen.CreateApp,
                    Screen.Settings
                )

                val showBottomBar = currentRoute in items.map { it.route }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = RiderBlack,
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = RiderCardBg,
                                contentColor = RiderTextPrimary
                            ) {
                                items.forEach { screen ->
                                    val selected = currentRoute == screen.route
                                    NavigationBarItem(
                                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                                        label = { Text(screen.title) },
                                        selected = selected,
                                        onClick = {
                                            if (!selected) {
                                                navController.navigate(screen.route) {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = RiderSkyBlue,
                                            selectedTextColor = RiderSkyBlue,
                                            unselectedIconColor = RiderTextSecondary,
                                            unselectedTextColor = RiderTextSecondary,
                                            indicatorColor = RiderBlack
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Home.route) {
                            HomeScreen(
                                projects = projects,
                                onCreateNewClick = {
                                    navController.navigate(Screen.CreateApp.route)
                                },
                                onProjectClick = { projectId ->
                                    navController.navigate("project_detail/$projectId")
                                },
                                onViewAllProjects = {
                                    navController.navigate(Screen.Projects.route)
                                }
                            )
                        }

                        composable(Screen.Projects.route) {
                            ProjectsScreen(
                                projects = projects,
                                onProjectClick = { projectId ->
                                    navController.navigate("project_detail/$projectId")
                                },
                                onCreateNewClick = {
                                    navController.navigate(Screen.CreateApp.route)
                                },
                                onDeleteProject = { project ->
                                    viewModel.deleteProject(project)
                                }
                            )
                        }

                        composable(Screen.CreateApp.route) {
                            CreateAppWizard(
                                onSaveProject = { appName, websiteUrl, websiteHtml, isBuiltInWebsite, packageId, appDescription, iconUri, splashScreenUri, themeColor, statusBarAppearance, pullToRefresh, offlineScreen, externalLinkHandling, fileUpload, fileDownload, backButtonHandling, nativeShare, cameraPermission, micPermission, status ->
                                    viewModel.saveProject(
                                        appName = appName,
                                        websiteUrl = websiteUrl,
                                        websiteHtml = websiteHtml,
                                        isBuiltInWebsite = isBuiltInWebsite,
                                        packageId = packageId,
                                        appDescription = appDescription,
                                        iconUri = iconUri,
                                        splashScreenUri = splashScreenUri,
                                        themeColor = themeColor,
                                        statusBarAppearance = statusBarAppearance,
                                        pullToRefresh = pullToRefresh,
                                        offlineScreen = offlineScreen,
                                        externalLinkHandling = externalLinkHandling,
                                        fileUpload = fileUpload,
                                        fileDownload = fileDownload,
                                        backButtonHandling = backButtonHandling,
                                        nativeShare = nativeShare,
                                        cameraPermission = cameraPermission,
                                        micPermission = micPermission,
                                        status = status
                                    ) { savedId ->
                                        navController.navigate("project_detail/$savedId") {
                                            popUpTo(Screen.Home.route)
                                        }
                                    }
                                },
                                onCancel = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(Screen.Settings.route) {
                            SettingsScreen(
                                isDarkTheme = isDarkTheme,
                                onThemeChange = { dark ->
                                    isDarkTheme = dark
                                    themePrefs.edit().putBoolean("dark_theme", dark).apply()
                                }
                            )
                        }

                        composable(
                            route = "project_detail/{projectId}",
                            arguments = listOf(navArgument("projectId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val projectId = backStackEntry.arguments?.getLong("projectId") ?: 0L
                            val project = projects.find { it.id == projectId }

                            if (project != null) {
                                ProjectDetailScreen(
                                    project = project,
                                    onBack = { navController.popBackStack() },
                                    onDelete = {
                                        viewModel.deleteProject(project)
                                        navController.popBackStack()
                                    },
                                    onGenerateApk = { viewModel.generateApk(project) },
                                    onRefreshBuildStatus = { viewModel.refreshBuildStatus(project) },
                                    buildMessage = buildMessage
                                )
                            } else {
                                // Fallback loading or not found
                                androidx.compose.foundation.layout.Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = androidx.compose.ui.Alignment.Center
                                ) {
                                    Text("Project not found", color = RiderTextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
