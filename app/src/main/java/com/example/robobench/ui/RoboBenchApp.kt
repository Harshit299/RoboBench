package com.example.robobench.ui

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.robobench.data.catalog.ComponentAndBoardCatalog
import com.example.robobench.data.catalog.CourseCatalog
import com.example.robobench.data.catalog.ProjectAndCodeCatalog
import com.example.robobench.ui.components.RoboBenchTopBar
import com.example.robobench.ui.screens.AiAssistantScreen
import com.example.robobench.ui.screens.CircuitBuilderScreen
import com.example.robobench.ui.screens.ComponentLibraryAndCompatibilityScreen
import com.example.robobench.ui.screens.ControlSystemsLabScreen
import com.example.robobench.ui.screens.ElectronicsCalculatorsScreen
import com.example.robobench.ui.screens.EmbeddedSystemsLabScreen
import com.example.robobench.ui.screens.FlashcardsScreen
import com.example.robobench.ui.screens.HomeDashboardScreen
import com.example.robobench.ui.screens.HowItWorksScreen
import com.example.robobench.ui.screens.InteractiveLessonScreen
import com.example.robobench.ui.screens.LabsHubScreen
import com.example.robobench.ui.screens.LearnCoursesScreen
import com.example.robobench.ui.screens.LearningRoadmapsScreen
import com.example.robobench.ui.screens.LogicAndBitwiseLabScreen
import com.example.robobench.ui.screens.ModuleDetailScreen
import com.example.robobench.ui.screens.ModuleExplorerListScreen
import com.example.robobench.ui.screens.PcbDesignLabScreen
import com.example.robobench.ui.screens.ProfileAndProgressScreen
import com.example.robobench.ui.screens.ProgrammingStudioScreen
import com.example.robobench.ui.screens.ProjectSimulatorDetailScreen
import com.example.robobench.ui.screens.ProjectSimulatorLibraryScreen
import com.example.robobench.ui.screens.ProjectWorkspaceScreen
import com.example.robobench.ui.screens.RoboticsLabScreen
import com.example.robobench.ui.screens.SensorsAndActuatorsLabScreen
import com.example.ui.theme.PhosphorCyan

private data class PrimaryNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val primaryNavItems = listOf(
    PrimaryNavItem("home", "Home", Icons.Default.Home),
    PrimaryNavItem("learn", "Learn", Icons.Default.MenuBook),
    PrimaryNavItem("circuit_builder", "Circuits", Icons.Default.Hub),
    PrimaryNavItem("labs_hub", "Labs", Icons.Default.Science)
)

@Composable
fun RoboBenchApp(vm: RoboBenchViewModel) {
    val navController = rememberNavController()
    val prefs by vm.preferences.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "home"

    val navItems = primaryNavItems
    val navAccent = MaterialTheme.colorScheme.primary

    val (screenTitle, breadcrumb) = remember(currentRoute, backStackEntry?.arguments) {
        resolveHeaderMeta(
            route = currentRoute,
            lessonId = backStackEntry?.arguments?.getString("lessonId"),
            projectId = backStackEntry?.arguments?.getString("projectId"),
            moduleId = backStackEntry?.arguments?.getString("moduleId")
        )
    }

    val navigateTo: (String) -> Unit = { destination ->
        if (destination != currentRoute) {
            navController.navigate(destination) {
                launchSingleTop = true
            }
        }
    }

    val handleGlobalBack: () -> Unit = {
        val popped = navController.popBackStack()
        if (!popped) {
            val fallback = resolveParentFallback(currentRoute)
            if (fallback != null && fallback != currentRoute) {
                navController.navigate(fallback) {
                    launchSingleTop = true
                }
            }
        }
    }

    val activeTabRoute = remember(currentRoute) {
        when {
            currentRoute == "home" || currentRoute == "profile" -> "home"
            currentRoute == "learn" || currentRoute.startsWith("lesson/") ||
                currentRoute == "roadmaps" || currentRoute == "flashcards" -> "learn"
            currentRoute == "circuit_builder" -> "circuit_builder"
            else -> "labs_hub"
        }
    }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus(force = true)
                    keyboardController?.hide()
                })
            }
    ) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                RoboBenchTopBar(
                    title = screenTitle,
                    breadcrumb = breadcrumb,
                    isDarkTheme = prefs.isDarkTheme,
                    showBackButton = currentRoute != "home",
                    onBackClick = handleGlobalBack,
                    onThemeToggle = { vm.setDarkTheme(!prefs.isDarkTheme) }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navItems.forEach { item ->
                            NavigationBarItem(
                                selected = activeTabRoute == item.route,
                                onClick = { navigateTo(item.route) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = {
                                    Text(
                                        item.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = navAccent,
                                    selectedTextColor = navAccent,
                                    indicatorColor = navAccent.copy(alpha = 0.18f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_tab_${item.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { item ->
                            NavigationRailItem(
                                selected = activeTabRoute == item.route,
                                onClick = { navigateTo(item.route) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = {
                                    Text(
                                        item.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = navAccent,
                                    selectedTextColor = navAccent,
                                    indicatorColor = navAccent.copy(alpha = 0.18f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_rail_${item.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = "home"
                    ) {
                        composable("home") {
                            HomeDashboardScreen(vm = vm, onNavigate = navigateTo)
                        }
                        composable("learn") {
                            LearnCoursesScreen(vm = vm, onNavigate = navigateTo)
                        }
                        composable("labs_hub") {
                            LabsHubScreen(vm = vm, onNavigate = navigateTo)
                        }
                        composable("ai_assistant") {
                            AiAssistantScreen(vm = vm, onNavigate = navigateTo)
                        }
                        composable("profile") {
                            ProfileAndProgressScreen(vm = vm, onNavigate = navigateTo)
                        }
                        composable("roadmaps") {
                            LearningRoadmapsScreen(vm = vm, onNavigate = navigateTo)
                        }
                        composable("flashcards") {
                            FlashcardsScreen(vm = vm)
                        }
                        composable(
                            route = "lesson/{lessonId}",
                            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                        ) { entry ->
                            val lessonId = entry.arguments?.getString("lessonId")
                                ?: CourseCatalog.allLessons.first().id
                            InteractiveLessonScreen(lessonId = lessonId, vm = vm, onNavigate = navigateTo)
                        }
                        composable("electronics_lab") {
                            ElectronicsCalculatorsScreen(vm = vm, onNavigate = navigateTo)
                        }
                        composable(
                            route = "calculator/{calcId}",
                            arguments = listOf(navArgument("calcId") { type = NavType.StringType })
                        ) {
                            ElectronicsCalculatorsScreen(vm = vm, onNavigate = navigateTo)
                        }
                        composable("circuit_builder") {
                            CircuitBuilderScreen(vm = vm)
                        }
                        composable("logic_lab") {
                            LogicAndBitwiseLabScreen()
                        }
                        composable("project_sim") {
                            ProjectSimulatorLibraryScreen(onNavigate = navigateTo)
                        }
                        composable(
                            route = "project_sim/{projectId}",
                            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                        ) { entry ->
                            val projectId = entry.arguments?.getString("projectId")
                                ?: ProjectAndCodeCatalog.projects.first().id
                            ProjectSimulatorDetailScreen(
                                projectId = projectId,
                                vm = vm,
                                onNavigate = navigateTo
                            )
                        }
                        composable("how_it_works") {
                            HowItWorksScreen(
                                projectId = ProjectAndCodeCatalog.projects.first().id,
                                vm = vm,
                                onNavigate = navigateTo
                            )
                        }
                        composable(
                            route = "how_it_works/{projectId}",
                            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                        ) { entry ->
                            val projectId = entry.arguments?.getString("projectId")
                                ?: ProjectAndCodeCatalog.projects.first().id
                            HowItWorksScreen(projectId = projectId, vm = vm, onNavigate = navigateTo)
                        }
                        composable("module_explorer") {
                            ModuleExplorerListScreen(onNavigate = navigateTo)
                        }
                        composable(
                            route = "module/{moduleId}",
                            arguments = listOf(navArgument("moduleId") { type = NavType.StringType })
                        ) { entry ->
                            val moduleId = entry.arguments?.getString("moduleId")
                                ?: ComponentAndBoardCatalog.modules.first().id
                            ModuleDetailScreen(moduleId = moduleId, onNavigate = navigateTo)
                        }
                        composable("component_lib") {
                            ComponentLibraryAndCompatibilityScreen(onNavigate = navigateTo)
                        }
                        composable("embedded_lab") {
                            EmbeddedSystemsLabScreen(onNavigate = navigateTo)
                        }
                        composable("sensors_lab") {
                            SensorsAndActuatorsLabScreen(vm = vm, onNavigate = navigateTo)
                        }
                        composable("robotics_lab") {
                            RoboticsLabScreen(vm = vm, onNavigate = navigateTo)
                        }
                        composable("control_lab") {
                            ControlSystemsLabScreen(vm = vm)
                        }
                        composable("pcb_lab") {
                            PcbDesignLabScreen(onNavigate = navigateTo)
                        }
                        composable("programming_studio") {
                            ProgrammingStudioScreen(vm = vm, onNavigate = navigateTo)
                        }
                        composable("workspace") {
                            ProjectWorkspaceScreen(vm = vm, onNavigate = navigateTo)
                        }
                    }
                }
            }
        }
    }
}

private fun resolveHeaderMeta(
    route: String,
    lessonId: String?,
    projectId: String?,
    moduleId: String?
): Pair<String, String> = when {
    route == "home" -> "RoboBench" to "Engineering Workbench"
    route == "learn" -> "Academy" to "Learn › 13 Tracks"
    route == "labs_hub" -> "Labs Hub" to "Workbench › 19 Labs"
    route == "ai_assistant" -> "AI Assistant" to "Workbench › 6 Modes"
    route == "profile" -> "Profile" to "Progress › Mastery"
    route == "roadmaps" -> "Roadmaps" to "Learn › Plans"
    route == "flashcards" -> "Flashcards" to "Learn › Active Recall"
    route.startsWith("lesson/") -> {
        val title = lessonId?.let { CourseCatalog.findLesson(it)?.title } ?: "Lesson"
        title to "Learn › Interactive"
    }
    route == "electronics_lab" || route.startsWith("calculator/") ->
        "Electronics Lab" to "Labs › 4/5-Band & SI"
    route == "circuit_builder" -> "Circuit Studio" to "Workbench › Schematic & MNA"
    route == "logic_lab" -> "Logic & Bitwise" to "Labs › Gates, Shifts & ALU"
    route == "project_sim" -> "Project Sim" to "Labs › Interactive Models"
    route.startsWith("project_sim/") -> {
        val title = projectId?.let { ProjectAndCodeCatalog.findProject(it)?.title } ?: "Simulator"
        title to "Labs › Live Simulator"
    }
    route == "how_it_works" || route.startsWith("how_it_works/") -> {
        val title = projectId?.let { ProjectAndCodeCatalog.findProject(it)?.title } ?: "How It Works"
        title to "Labs › Guided Flow"
    }
    route == "module_explorer" -> "Modules" to "Labs › Internals"
    route.startsWith("module/") -> {
        val title = moduleId?.let { ComponentAndBoardCatalog.findModule(it)?.name } ?: "Module"
        title to "Labs › Module Explorer"
    }
    route == "component_lib" -> "Compatibility" to "Labs › Parts Check"
    route == "embedded_lab" -> "Embedded Lab" to "Labs › Pinouts & Bus"
    route == "sensors_lab" -> "Sensors Lab" to "Labs › IMU & CSV"
    route == "robotics_lab" -> "Robotics Lab" to "Labs › 2D/3D Arm & Path"
    route == "control_lab" -> "Control Lab" to "Labs › PID & Kalman"
    route == "pcb_lab" -> "PCB Lab" to "Labs › Stackup & DRC"
    route == "programming_studio" -> "Code Studio" to "Labs › Firmware"
    route == "workspace" -> "Workspace" to "Workbench › Saved Projects"
    else -> "RoboBench" to "Engineering Workbench"
}

private fun resolveParentFallback(route: String): String? = when {
    route == "home" -> null
    route.startsWith("lesson/") -> "learn"
    route == "roadmaps" || route == "flashcards" -> "learn"
    route.startsWith("project_sim/") -> "project_sim"
    route.startsWith("how_it_works") -> "project_sim"
    route.startsWith("module/") -> "module_explorer"
    route == "learn" || route == "labs_hub" || route == "ai_assistant" || route == "profile" -> "home"
    else -> "labs_hub"
}
