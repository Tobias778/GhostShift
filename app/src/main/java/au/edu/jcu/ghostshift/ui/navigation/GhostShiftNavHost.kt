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
import au.edu.jcu.ghostshift.ui.mission.MissionResult
import au.edu.jcu.ghostshift.ui.mission.OsintPuzzleScreen
import au.edu.jcu.ghostshift.ui.mission.IotPuzzleScreen
import au.edu.jcu.ghostshift.ui.mission.PhishingPuzzleScreen
import au.edu.jcu.ghostshift.ui.mission.ReportPuzzleScreen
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
                        MissionRoutes.graphFor(missionId)?.let { navController.navigate(it) }
                    },
                    onOpenPasswordLab = { navController.navigate(PasswordLabRoute) },
                )
            }
            composable<StatsRoute> { StatsScreen() }
            composable<SettingsRoute> { SettingsScreen() }
            composable<PasswordLabRoute> { PasswordLabScreen(onBack = { navController.popBackStack() }) }

            navigation<CipherMissionGraph>(startDestination = CipherBriefRoute) {
                composable<CipherBriefRoute> {
                    MissionBriefScreen(
                        missionId = MissionCatalog.CIPHER_ID,
                        onAccept = { navController.navigate(CipherPuzzleRoute) },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable<CipherPuzzleRoute> {
                    CipherPuzzleScreen(
                        onFinished = { navController.showDebrief(MissionCatalog.CIPHER_ID, it) },
                        onAbort = { navController.popBackStack() },
                    )
                }
            }

            navigation<OsintMissionGraph>(startDestination = OsintBriefRoute) {
                composable<OsintBriefRoute> {
                    MissionBriefScreen(
                        missionId = MissionCatalog.OSINT_ID,
                        onAccept = { navController.navigate(OsintPuzzleRoute) },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable<OsintPuzzleRoute> {
                    OsintPuzzleScreen(
                        onFinished = { navController.showDebrief(MissionCatalog.OSINT_ID, it) },
                        onAbort = { navController.popBackStack() },
                    )
                }
            }

            navigation<PhishingMissionGraph>(startDestination = PhishingBriefRoute) {
                composable<PhishingBriefRoute> {
                    MissionBriefScreen(
                        missionId = MissionCatalog.PHISHING_ID,
                        onAccept = { navController.navigate(PhishingPuzzleRoute) },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable<PhishingPuzzleRoute> {
                    PhishingPuzzleScreen(
                        onFinished = { navController.showDebrief(MissionCatalog.PHISHING_ID, it) },
                        onAbort = { navController.popBackStack() },
                    )
                }
            }

            navigation<IotMissionGraph>(startDestination = IotBriefRoute) {
                composable<IotBriefRoute> {
                    MissionBriefScreen(
                        missionId = MissionCatalog.IOT_ID,
                        onAccept = { navController.navigate(IotPuzzleRoute) },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable<IotPuzzleRoute> {
                    IotPuzzleScreen(
                        onFinished = { navController.showDebrief(MissionCatalog.IOT_ID, it) },
                        onAbort = { navController.popBackStack() },
                    )
                }
            }

            navigation<ReportMissionGraph>(startDestination = ReportBriefRoute) {
                composable<ReportBriefRoute> {
                    MissionBriefScreen(
                        missionId = MissionCatalog.REPORT_ID,
                        onAccept = { navController.navigate(ReportPuzzleRoute) },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable<ReportPuzzleRoute> {
                    ReportPuzzleScreen(
                        onFinished = { navController.showDebrief(MissionCatalog.REPORT_ID, it) },
                        onAbort = { navController.popBackStack() },
                    )
                }
            }

            composable<MissionDebriefRoute> { entry ->
                val args = entry.toRoute<MissionDebriefRoute>()
                MissionDebriefScreen(
                    args = args,
                    onRetry = {
                        MissionRoutes.puzzleFor(args.missionId)?.let { puzzle ->
                            navController.navigate(puzzle) {
                                popUpTo<MissionDebriefRoute> { inclusive = true }
                            }
                        }
                    },
                    onDone = { navController.popBackStack<HomeRoute>(inclusive = false) },
                )
            }
        }
    }
}

/** Opens the debrief and removes the finished puzzle, so Back can't return to it. */
private fun NavHostController.showDebrief(missionId: String, result: MissionResult) {
    val finishedPuzzle = currentBackStackEntry?.destination?.id
    navigate(MissionDebriefRoute(missionId, result.success, result.trace, result.hintsUsed)) {
        if (finishedPuzzle != null) popUpTo(finishedPuzzle) { inclusive = true }
    }
}
