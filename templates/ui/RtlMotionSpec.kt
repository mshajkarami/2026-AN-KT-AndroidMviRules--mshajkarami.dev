package dev.mshajkarami.presentation.ui.motion

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import dev.mshajkarami.domain.motion.RtlMotionDirection
import dev.mshajkarami.domain.motion.RtlMotionResolver

private const val ENTER_MS = 220
private const val EXIT_MS = 160
private const val SLIDE_DIVISOR = 6

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) { isReducedMotionEnabled(context) }
}

fun isReducedMotionEnabled(context: Context): Boolean = runCatching {
    val scale = Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
    )
    scale <= 0f
}.getOrDefault(false)

fun rtlContentTransform(
    direction: RtlMotionDirection,
    reducedMotion: Boolean
): ContentTransform {
    val scale = if (reducedMotion) 0f else 1f
    val enterMs = RtlMotionResolver.resolveDurationMs(ENTER_MS, scale)
    val exitMs = RtlMotionResolver.resolveDurationMs(EXIT_MS, scale)
    val enterSign = RtlMotionResolver.enterSlideSign(direction)
    val exitSign = RtlMotionResolver.exitSlideSign(direction)

    val enter = if (enterMs == 0 || enterSign == 0) {
        fadeIn(animationSpec = tween(enterMs))
    } else {
        slideInHorizontally(
            animationSpec = tween(enterMs, easing = FastOutSlowInEasing)
        ) { fullWidth -> enterSign * (fullWidth / SLIDE_DIVISOR) } +
            fadeIn(animationSpec = tween(enterMs))
    }

    val exit = if (exitMs == 0 || exitSign == 0) {
        fadeOut(animationSpec = tween(exitMs))
    } else {
        slideOutHorizontally(
            animationSpec = tween(exitMs, easing = FastOutSlowInEasing)
        ) { fullWidth -> exitSign * (fullWidth / SLIDE_DIVISOR) } +
            fadeOut(animationSpec = tween(exitMs))
    }

    return ContentTransform(
        targetContentEnter = enter,
        initialContentExit = exit,
        sizeTransform = SizeTransform(clip = false)
    )
}

fun rtlIndexedContentTransform(
    initialIndex: Int,
    targetIndex: Int,
    reducedMotion: Boolean
): ContentTransform = rtlContentTransform(
    direction = RtlMotionResolver.resolveIndexedDirection(initialIndex, targetIndex),
    reducedMotion = reducedMotion
)

fun rtlNavEnterTransition(
    direction: RtlMotionDirection,
    reducedMotion: Boolean
): EnterTransition {
    val scale = if (reducedMotion) 0f else 1f
    val enterMs = RtlMotionResolver.resolveDurationMs(ENTER_MS, scale)
    val sign = RtlMotionResolver.enterSlideSign(direction)
    return if (enterMs == 0 || sign == 0) {
        fadeIn(animationSpec = tween(enterMs))
    } else {
        slideInHorizontally(
            animationSpec = tween(enterMs, easing = FastOutSlowInEasing)
        ) { width -> sign * (width / 5) } + fadeIn(tween(enterMs))
    }
}

fun rtlNavExitTransition(
    direction: RtlMotionDirection,
    reducedMotion: Boolean
): ExitTransition {
    val scale = if (reducedMotion) 0f else 1f
    val exitMs = RtlMotionResolver.resolveDurationMs(EXIT_MS, scale)
    val sign = RtlMotionResolver.exitSlideSign(direction)
    return if (exitMs == 0 || sign == 0) {
        fadeOut(animationSpec = tween(exitMs))
    } else {
        slideOutHorizontally(
            animationSpec = tween(exitMs, easing = FastOutSlowInEasing)
        ) { width -> sign * (width / 5) } + fadeOut(tween(exitMs))
    }
}
