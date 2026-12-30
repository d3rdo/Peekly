package io.github.denis201git.tgspyglass.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import io.github.denis201git.tgspyglass.data.AppSnackbarManager
import io.github.denis201git.tgspyglass.data.AppSnackbarVisuals
import io.github.denis201git.tgspyglass.ui.components.AppNoticeHost
import io.github.denis201git.tgspyglass.ui.screens.ChannelScreen
import io.github.denis201git.tgspyglass.ui.screens.ChannelsScreen
import io.github.denis201git.tgspyglass.ui.screens.SettingsScreen


private const val ScreenTransitionDurationMs = 300
private const val ScreenTransitionSlideFraction = 0.25f

// Forward navigation keeps the outgoing screen visible while the incoming
// screen slides/fades in, instead of fading the outgoing screen out first
// (which used to reveal the empty window background and made the transition
// feel abrupt). Both screens move a quarter of the width in sync with a
// gentle cross-fade.
private fun AnimatedContentTransitionScope<NavBackStackEntry>.screenEnterForward(): EnterTransition =
    slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Left,
        animationSpec = tween(
            durationMillis = ScreenTransitionDurationMs,
            easing = FastOutSlowInEasing
        ),
        initialOffset = { (it * ScreenTransitionSlideFraction).toInt() }
    ) + fadeIn(
        animationSpec = tween(
            durationMillis = ScreenTransitionDurationMs,
            easing = FastOutSlowInEasing
        )
    )

private fun AnimatedContentTransitionScope<NavBackStackEntry>.screenExitForward(): ExitTransition =
    slideOutOfContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Left,
        animationSpec = tween(
            durationMillis = ScreenTransitionDurationMs,
            easing = FastOutSlowInEasing
        ),
        targetOffset = { (it * ScreenTransitionSlideFraction).toInt() }
    ) + fadeOut(
        animationSpec = tween(
            durationMillis = ScreenTransitionDurationMs,
            easing = FastOutSlowInEasing
        )
    )

private fun AnimatedContentTransitionScope<NavBackStackEntry>.screenEnterBack(): EnterTransition =
    slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Right,
        animationSpec = tween(
            durationMillis = ScreenTransitionDurationMs,
            easing = FastOutSlowInEasing
        ),
        initialOffset = { (it * ScreenTransitionSlideFraction).toInt() }
    ) + fadeIn(
        animationSpec = tween(
            durationMillis = ScreenTransitionDurationMs,
            easing = FastOutSlowInEasing
        )
    )

private fun AnimatedContentTransitionScope<NavBackStackEntry>.screenExitBack(): ExitTransition =
    slideOutOfContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Right,
        animationSpec = tween(
            durationMillis = ScreenTransitionDurationMs,
            easing = FastOutSlowInEasing
        ),
        targetOffset = { (it * ScreenTransitionSlideFraction).toInt() }
    ) + fadeOut(
        animationSpec = tween(
            durationMillis = ScreenTransitionDurationMs,
            easing = FastOutSlowInEasing
        )
    )

@Composable
private fun AppRootBackground(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.background)
    )
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        AppRootBackground(modifier = Modifier.matchParentSize())

        CompositionLocalProvider(
            LocalAppNavigation provides AppNavigation { channelId, messageId ->
                navController.navigate("channel/$channelId?messageId=${messageId ?: -1}")
            }
        ) {
            NavHost(
                navController = navController,
                startDestination = "channels"
            ) {

                composable(
                    route = "channels",
                    enterTransition = {
                        fadeIn(
                            animationSpec = tween(ScreenTransitionDurationMs)
                        )
                    },
                    exitTransition = {
                        screenExitForward()
                    },
                    popEnterTransition = {
                        screenEnterBack()
                    },
                    popExitTransition = {
                        screenExitBack()
                    }
                ) {
                    ChannelsScreen(
                        onChannelClick = { username ->
                            navController.navigate("channel/$username?messageId=-1")
                        },
                        onSettingsClick = {
                            navController.navigate("settings")
                        },
                    )
                }

                composable(
                    route = "channel/{channelId}?messageId={messageId}",
                    arguments = listOf(
                        navArgument("channelId") { type = NavType.StringType },
                        navArgument("messageId") {
                            type = NavType.IntType
                            defaultValue = -1
                        }
                    ),
                    enterTransition = {
                        screenEnterForward()
                    },
                    exitTransition = {
                        screenExitForward()
                    },
                    popEnterTransition = {
                        screenEnterBack()
                    },
                    popExitTransition = {
                        screenExitBack()
                    }
                ) { backStackEntry ->
                    val channelId =
                        backStackEntry.arguments?.getString("channelId") ?: ""
                    val targetMessageId =
                        backStackEntry.arguments?.getInt("messageId") ?: -1

                    ChannelScreen(
                        channelId = channelId,
                        targetMessageId = targetMessageId,
                        onBackClick = {
                            navController.popBackStack()
                        }
                    )
                }

            composable(
                route = "settings",
                enterTransition = {
                    screenEnterForward()
                },
                exitTransition = {
                    screenExitForward()
                },
                popEnterTransition = {
                    screenEnterBack()
                },
                popExitTransition = {
                    screenExitBack()
                }
            ) {
                SettingsScreen(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
        }

        SnackbarHost(
            hostState = AppSnackbarManager.hostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 72.dp, start = 16.dp, end = 16.dp)
        ) { data ->
            val dismissState = rememberSwipeToDismissBoxState(
                confirmValueChange = { value ->
                    if (value != SwipeToDismissBoxValue.Settled) {
                        data.dismiss()
                        true
                    } else {
                        false
                    }
                }
            )

            val isError = (data.visuals as? AppSnackbarVisuals)?.isError ?: true

            SwipeToDismissBox(
                state = dismissState,
                backgroundContent = {},
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color =
                        if (isError)
                            MaterialTheme.colorScheme.errorContainer
                        else
                            MaterialTheme.colorScheme.secondaryContainer,
                    contentColor =
                        if (isError)
                            MaterialTheme.colorScheme.onErrorContainer
                        else
                            MaterialTheme.colorScheme.onSecondaryContainer,
                    tonalElevation = 6.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = data.visuals.message,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(
                            horizontal = 16.dp,
                            vertical = 14.dp
                        )
                    )
                }
            }
        }

        AppNoticeHost(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp)
        )
    }
}