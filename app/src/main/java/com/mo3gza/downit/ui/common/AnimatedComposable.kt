package com.mo3gza.downit.ui.common

import android.os.Build
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibilityScope
import com.mo3gza.downit.ui.component.DownitTopRoutes
import com.mo3gza.downit.ui.component.motionSpring
import com.mo3gza.downit.ui.component.motionTween
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDeepLink
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mo3gza.downit.ui.common.motion.EmphasizeEasing
import com.mo3gza.downit.ui.common.motion.EmphasizedAccelerate
import com.mo3gza.downit.ui.common.motion.EmphasizedDecelerate
import com.mo3gza.downit.ui.common.motion.materialSharedAxisXIn
import com.mo3gza.downit.ui.common.motion.materialSharedAxisXOut

const val DURATION_ENTER = 400
const val DURATION_EXIT = 200
const val initialOffset = 0.10f

private fun <T> enterTween() = tween<T>(durationMillis = DURATION_ENTER, easing = EmphasizeEasing)

private fun <T> exitTween() = tween<T>(durationMillis = DURATION_ENTER, easing = EmphasizeEasing)

private val fadeSpring =
    spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
private val fadeTween = tween<Float>(durationMillis = DURATION_EXIT)

private val fadeSpec = fadeTween

fun NavGraphBuilder.animatedComposable(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    deepLinks: List<NavDeepLink> = emptyList(),
    usePredictiveBack: Boolean = Build.VERSION.SDK_INT >= 34,
    content: @Composable AnimatedVisibilityScope.(NavBackStackEntry) -> Unit,
) {
    if (usePredictiveBack) {
        animatedComposablePredictiveBack(route, arguments, deepLinks, content)
    } else {
        animatedComposableLegacy(route, arguments, deepLinks, content)
    }
}

fun NavGraphBuilder.animatedComposablePredictiveBack(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    deepLinks: List<NavDeepLink> = emptyList(),
    content: @Composable AnimatedVisibilityScope.(NavBackStackEntry) -> Unit,
) = animatedComposableLegacy(route, arguments, deepLinks, content)

private fun tabIndex(route: String?): Int = DownitTopRoutes.indexOf(route?.substringBefore("?"))

private fun AnimatedContentTransitionScope<NavBackStackEntry>.tabDirection(): Int {
    val from = tabIndex(initialState.destination.route)
    val to = tabIndex(targetState.destination.route)
    return if (from >= 0 && to >= 0 && from != to) (if (to > from) 1 else -1) else 0
}

fun NavGraphBuilder.animatedComposableLegacy(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    deepLinks: List<NavDeepLink> = emptyList(),
    content: @Composable AnimatedVisibilityScope.(NavBackStackEntry) -> Unit,
) =
    composable(
        route = route,
        arguments = arguments,
        deepLinks = deepLinks,
        enterTransition = {
            val dir = tabDirection()
            if (dir != 0) {
                slideInHorizontally(motionTween(300)) { it / 6 * dir } +
                    fadeIn(motionTween(220, delay = 40))
            } else {
                slideInHorizontally(motionSpring(1f, 320f)) { it / 8 } +
                    fadeIn(motionTween(220, delay = 40))
            }
        },
        exitTransition = {
            val dir = tabDirection()
            if (dir != 0) {
                slideOutHorizontally(motionTween(300)) { -it / 6 * dir } +
                    fadeOut(motionTween(140))
            } else {
                slideOutHorizontally(motionSpring(1f, 320f)) { -it / 3 } +
                    fadeOut(motionTween(200))
            }
        },
        popEnterTransition = {
            val dir = tabDirection()
            if (dir != 0) {
                slideInHorizontally(motionTween(300)) { it / 6 * dir } +
                    fadeIn(motionTween(220, delay = 40))
            } else {
                slideInHorizontally(motionSpring(1f, 320f)) { -it / 3 } +
                    fadeIn(motionTween(220, delay = 40))
            }
        },
        popExitTransition = {
            val dir = tabDirection()
            if (dir != 0) {
                slideOutHorizontally(motionTween(300)) { -it / 6 * dir } +
                    fadeOut(motionTween(140))
            } else {
                slideOutHorizontally(motionSpring(1f, 320f)) { it } + fadeOut(motionTween(200))
            }
        },
        content = content,
    )

fun NavGraphBuilder.animatedComposableVariant(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    deepLinks: List<NavDeepLink> = emptyList(),
    content: @Composable AnimatedVisibilityScope.(NavBackStackEntry) -> Unit,
) =
    composable(
        route = route,
        arguments = arguments,
        deepLinks = deepLinks,
        enterTransition = {
            slideInHorizontally(enterTween(), initialOffsetX = { (it * initialOffset).toInt() }) +
                fadeIn(fadeSpec)
        },
        exitTransition = { fadeOut(fadeSpec) },
        popEnterTransition = { fadeIn(fadeSpec) },
        popExitTransition = {
            slideOutHorizontally(exitTween(), targetOffsetX = { (it * initialOffset).toInt() }) +
                fadeOut(fadeSpec)
        },
        content = content,
    )

val springSpec =
    spring(stiffness = Spring.StiffnessMedium, visibilityThreshold = IntOffset.VisibilityThreshold)

@OptIn(ExperimentalAnimationApi::class)
fun NavGraphBuilder.slideInVerticallyComposable(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    deepLinks: List<NavDeepLink> = emptyList(),
    content: @Composable AnimatedVisibilityScope.(NavBackStackEntry) -> Unit,
) =
    composable(
        route = route,
        arguments = arguments,
        deepLinks = deepLinks,
        enterTransition = {
            slideInVertically(initialOffsetY = { it }, animationSpec = enterTween()) + fadeIn()
        },
        exitTransition = { slideOutVertically() },
        popEnterTransition = { slideInVertically() },
        popExitTransition = {
            slideOutVertically(targetOffsetY = { it }, animationSpec = enterTween()) + fadeOut()
        },
        content = content,
    )
