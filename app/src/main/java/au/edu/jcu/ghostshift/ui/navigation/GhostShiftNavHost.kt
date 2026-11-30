package au.edu.jcu.ghostshift.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import au.edu.jcu.ghostshift.domain.MissionCatalog
import au.edu.jcu.ghostshift.ui.home.HomeScreen
import au.edu.jcu.ghostshift.ui.lab.PasswordLabScreen
import au.edu.jcu.ghostshift.ui.mission.CipherPuzzleScreen
import au.edu.jcu.ghostshift.ui.mission.MissionBriefScreen
import au.edu.jcu.ghostshift.ui.mission.MissionDebriefScreen
import au.edu.jcu.ghostshift.ui.settings.SettingsScreen
import au.edu.jcu.ghostshift.ui.stats.StatsScreen

private data class TopLevelDestination(
    val route: Any,
    val matches: (NavDestination) -> Boolean,
    val label: String,
    val icon: ImageVector,
)

private val topLevel = listOf(
    TopLevelDestination(HomeRoute, { it.hasRoute<HomeRoute>() }, "Contracts", Icons.Filled.Home),
    TopLevelDestination(StatsRoute, { it.hasRoute<StatsRoute>() }, "Stats", Icons.Filled.BarChart),
    TopLevelDestination(SettingsRoute, { it.hasRoute<SettingsRoute>() }, "Settings", Icons.Filled.Settings),
)

@Composable
fun GhostShiftNavHost(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    // The bottom bar only shows on the three top-level screens, not inside a mission.
    val showBottomBar = topLevel.any { dest -> destination?.hierarchy?.any(dest.matches) == true }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    topLevel.forEach { dest ->
                        val selected = destination?.hierarchy?.any(dest.matches) == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(dest.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(dest.icon, contentDescription = null) },
                            label = { Text(dest.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(padding),
        ) {
            composable<HomeRoute> {
                HomeScreen(
                    onStartMission = { missionId ->
                        if (missionId == MissionCatalog.CIPHER_ID) navController.navigate(CipherMissionGraph)
                    },
                    onOpenPasswordLab = { navController.navigate(PasswordLabRoute) },
                )
            }
            composable<StatsRoute> { StatsScreen() }
            composable<SettingsRoute> { SettingsScreen() }
            composable<PasswordLabRoute> { PasswordLabScreen(onBack = { navController.popBackStack() }) }

            navigation<CipherMissionGraph>(startDestination = MissionBriefRoute) {
                composable<MissionBriefRoute> {
                    MissionBriefScreen(
                        onAccept = { navController.navigate(CipherPuzzleRoute) },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable<CipherPuzzleRoute> {
                    CipherPuzzleScreen(
                        onFinished = { result ->
                            navController.navigate(
                                MissionDebriefRoute(MissionCatalog.CIPHER_ID, result.success, result.trace, result.hintsUsed)
                            ) {
                                // Back from the debrief must not return to a finished puzzle.
                                popUpTo<CipherPuzzleRoute> { inclusive = true }
                            }
                        },
                        onAbort = { navController.popBackStack() },
                    )
                }
                composable<MissionDebriefRoute> { entry ->
                    val args = entry.toRoute<MissionDebriefRoute>()
                    MissionDebriefScreen(
                        args = args,
                        onRetry = {
                            navController.navigate(CipherPuzzleRoute) {
                                popUpTo<MissionDebriefRoute> { inclusive = true }
                            }
                        },
                        onDone = {
                            navController.popBackStack<HomeRoute>(inclusive = false)
                        },
                    )
                }
            }
        }
    }
}
