package com.maxrave.simpmusic.ui.navigation.graph

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.maxrave.simpmusic.Platform
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.ui.navigation.destination.home.AnalyticsDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.InfoSonaviaDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.ProfileDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.ProfileEditDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.PublicProfileDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.SonaviaPreviewDestination
import com.maxrave.simpmusic.ui.screen.other.SonaviaPreviewScreen
import androidx.navigation.toRoute
import com.maxrave.simpmusic.ui.screen.home.InfoSonaviaScreen
import com.maxrave.simpmusic.ui.screen.home.ProfileScreen
import com.maxrave.simpmusic.ui.screen.home.ProfileEditScreen
import com.maxrave.simpmusic.ui.screen.home.PublicProfileScreen
import com.maxrave.simpmusic.ui.navigation.destination.home.HomeDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.WrappedDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.WidgetDestination
import com.maxrave.simpmusic.ui.theme.ForceDarkContent
import com.maxrave.simpmusic.ui.navigation.destination.library.LibraryDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.MixForYouDestination
import com.maxrave.simpmusic.ui.navigation.destination.player.FullscreenDestination
import com.maxrave.simpmusic.ui.navigation.destination.search.SearchDestination
import com.maxrave.simpmusic.ui.screen.home.HomeScreen
import com.maxrave.simpmusic.ui.screen.home.analytics.AnalyticsScreen
import com.maxrave.simpmusic.ui.screen.home.WidgetGalleryScreen
import com.maxrave.simpmusic.ui.screen.home.wrapped.WrappedScreen
import com.maxrave.simpmusic.ui.screen.library.LibraryScreen
import com.maxrave.simpmusic.ui.screen.library.MixForYouScreen
import com.maxrave.simpmusic.ui.screen.other.SearchScreen
import com.maxrave.simpmusic.ui.screen.player.FullscreenPlayer

internal inline fun <reified T : Any> NavGraphBuilder.screen(
    crossinline content: @Composable (NavBackStackEntry) -> Unit,
) {
    composable<T> { entry ->
        if (getPlatform() == Platform.Android) {
            // Predictive back scales the destination. Its background must move with it.
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                content(entry)
            }
        } else {
            content(entry)
        }
    }
}

@Composable
@ExperimentalMaterial3Api
@ExperimentalFoundationApi
fun AppNavigationGraph(
    innerPadding: PaddingValues,
    navController: NavHostController,
    startDestination: Any = HomeDestination,
    hideNavBar: () -> Unit = { },
    showNavBar: (shouldShowNowPlayingSheet: Boolean) -> Unit = { },
    showNowPlayingSheet: () -> Unit = {},
    onScrolling: (onTop: Boolean) -> Unit = {},
) {
    NavHost(
        navController,
        startDestination = startDestination,
        // Sonavia: perpindahan layar hanya pudar singkat, tanpa geser atau zoom.
        enterTransition = { fadeIn(tween(120)) },
        exitTransition = { fadeOut(tween(100)) },
        popEnterTransition = { fadeIn(tween(120)) },
        popExitTransition = { fadeOut(tween(100)) },
    ) {
        // Bottom bar destinations
        screen<HomeDestination> {
            HomeScreen(
                onScrolling = onScrolling,
                navController = navController,
            )
        }
        screen<SearchDestination> {
            SearchScreen(
                navController = navController,
            )
        }
        screen<LibraryDestination> {
            LibraryScreen(
                innerPadding = innerPadding,
                navController = navController,
                onScrolling = onScrolling,
            )
        }
        // Only reachable as a tab while signed in to YouTube
        screen<MixForYouDestination> {
            MixForYouScreen(
                innerPadding = innerPadding,
                navController = navController,
                onScrolling = onScrolling,
            )
        }
        // Sonavia information page follows the selected app theme.
        screen<InfoSonaviaDestination> {
            InfoSonaviaScreen(
                innerPadding = innerPadding,
                navController = navController,
            )
        }
        screen<com.maxrave.simpmusic.ui.navigation.destination.home.PosterDestination> {
            com.maxrave.simpmusic.ui.screen.home.PosterScreen(
                innerPadding = innerPadding,
                navController = navController,
            )
        }
        screen<SonaviaPreviewDestination> { entry ->
            val previewKind = entry.toRoute<SonaviaPreviewDestination>().kind
            if (previewKind.startsWith("profile") || previewKind.startsWith("public-profile") || previewKind.startsWith("account-hub")) {
                androidx.compose.runtime.LaunchedEffect(Unit) { hideNavBar() }
                DisposableEffect(Unit) { onDispose { showNavBar(false) } }
            }
            SonaviaPreviewScreen(kind = previewKind)
        }
        screen<ProfileDestination> {
            ProfileScreen(
                innerPadding = innerPadding,
                navController = navController,
            )
        }
        screen<ProfileEditDestination> {
            androidx.compose.runtime.LaunchedEffect(Unit) { hideNavBar() }
            DisposableEffect(Unit) { onDispose { showNavBar(false) } }
            ProfileEditScreen(navController)
        }
        screen<PublicProfileDestination> {
            androidx.compose.runtime.LaunchedEffect(Unit) { hideNavBar() }
            DisposableEffect(Unit) { onDispose { showNavBar(false) } }
            PublicProfileScreen(navController)
        }
        screen<AnalyticsDestination> {
            AnalyticsScreen(
                navController = navController,
                innerPadding = innerPadding,
            )
        }
        // Reached only from the Analytics screen's entry banner, so it inherits that screen's
        // gate on local tracking. ForceDarkContent for a different reason than Analytics: the reel
        // is drawn on its own near-black ground whatever the user's theme is, because it is an
        // event and because every card is also a share image that has to survive leaving the app.
        screen<WrappedDestination> {
            ForceDarkContent {
                WrappedScreen(
                    navController = navController,
                    hideNavBar = hideNavBar,
                    // Deliberately not the fullscreen player's `showNavBar(true)` + open sheet:
                    // leaving the reel goes back to Analytics, and raising the Now Playing sheet
                    // over it would be a screen the user never asked for.
                    showNavBar = { showNavBar(false) },
                )
            }
        }
        screen<WidgetDestination> {
            androidx.compose.runtime.LaunchedEffect(Unit) { hideNavBar() }
            DisposableEffect(Unit) {
                onDispose { showNavBar(false) }
            }
            WidgetGalleryScreen(navController)
        }
        screen<FullscreenDestination> {
            FullscreenPlayer(
                navController,
                hideNavBar = hideNavBar,
                showNavBar = {
                    showNavBar.invoke(true)
                    showNowPlayingSheet.invoke()
                },
            )
        }
        // Home screen graph
        homeScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        // Library screen graph
        libraryScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        // List screen graph
        listScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        // Login screen graph
        loginScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
            hideBottomBar = hideNavBar,
            showBottomBar = {
                showNavBar(false)
            },
        )
    }
}
