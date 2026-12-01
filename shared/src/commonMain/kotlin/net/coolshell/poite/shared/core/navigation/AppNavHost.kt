package net.coolshell.poite.shared.core.navigation

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.serialization.Serializable
import net.coolshell.poite.shared.core.tracking.AppEvent
import net.coolshell.poite.shared.core.tracking.Tracker
import net.coolshell.poite.shared.core.ui.LocalHazeState
import net.coolshell.poite.shared.feature.settings.presentation.SettingsScreen
import net.coolshell.poite.shared.feature.summary.presentation.CollectionDetailScreen
import net.coolshell.poite.shared.feature.summary.presentation.CollectionsScreen
import net.coolshell.poite.shared.feature.summary.presentation.LibraryScreen
import net.coolshell.poite.shared.feature.summary.presentation.NewSummaryScreen
import net.coolshell.poite.shared.feature.summary.presentation.VideoDetailScreen
import org.koin.compose.koinInject

@Serializable data object HomeRoute
@Serializable data object CollectionsRoute
@Serializable data object SettingsRoute
@Serializable data object NewSummaryRoute
@Serializable data class VideoDetailRoute(val videoId: String)
@Serializable data class CollectionDetailRoute(val collectionId: String)

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val hazeState = remember { HazeState() }
    val tracker = koinInject<Tracker>()
    val currentEntry by navController.currentBackStackEntryAsState()
    val route = currentEntry?.destination?.route?.substringAfterLast('.')?.substringBefore('/')
    val isRoot = route in setOf(HomeRoute::class.simpleName, CollectionsRoute::class.simpleName, SettingsRoute::class.simpleName)

    DisposableEffect(currentEntry) {
        currentEntry?.destination?.route?.let { tracker.track(AppEvent.ScreenView(it.substringAfterLast('.'))) }
        onDispose { }
    }
    CompositionLocalProvider(LocalHazeState provides hazeState) {
        Scaffold(bottomBar = { if (isRoot) AppBottomBar(navController) }) { _ ->
            NavHost(navController = navController, startDestination = HomeRoute, modifier = Modifier.hazeSource(hazeState)) {
                composable<HomeRoute> {
                    LibraryScreen(onOpenVideo = { navController.navigate(VideoDetailRoute(it)) },
                        onAdd = { navController.navigate(NewSummaryRoute) },
                        onSettings = { navController.navigate(SettingsRoute) })
                }
                composable<CollectionsRoute> {
                    CollectionsScreen(onOpen = { navController.navigate(CollectionDetailRoute(it)) })
                }
                composable<SettingsRoute> { SettingsScreen() }
                composable<NewSummaryRoute> {
                    NewSummaryScreen(onBack = { navController.popBackStack() }, onCompleted = {
                        navController.navigate(VideoDetailRoute(it)) { popUpTo(HomeRoute) }
                    })
                }
                composable<VideoDetailRoute> {
                    VideoDetailScreen(it.toRoute<VideoDetailRoute>().videoId, onBack = { navController.popBackStack() })
                }
                composable<CollectionDetailRoute> {
                    CollectionDetailScreen(it.toRoute<CollectionDetailRoute>().collectionId,
                        onBack = { navController.popBackStack() },
                        onOpenVideo = { id -> navController.navigate(VideoDetailRoute(id)) })
                }
            }
        }
    }
}
