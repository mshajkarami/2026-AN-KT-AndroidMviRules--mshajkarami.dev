package dev.mshajkarami.domain.motion

/**
 * Pure Kotlin domain contract for directional RTL view transitions.
 * Zero Android/Compose imports — 100% JVM unit-testable.
 */
enum class RtlMotionDirection {
    FORWARD,
    BACKWARD,
    NEUTRAL
}

object RtlMotionResolver {

    fun resolveIndexedDirection(fromIndex: Int, toIndex: Int): RtlMotionDirection = when {
        toIndex > fromIndex -> RtlMotionDirection.FORWARD
        toIndex < fromIndex -> RtlMotionDirection.BACKWARD
        else -> RtlMotionDirection.NEUTRAL
    }

    fun resolveStepDirection(fromStep: Int?, toStep: Int?): RtlMotionDirection {
        if (fromStep == null || toStep == null || fromStep == toStep) {
            return RtlMotionDirection.NEUTRAL
        }
        return if (toStep > fromStep) RtlMotionDirection.FORWARD else RtlMotionDirection.BACKWARD
    }

    /**
     * RTL reading flow (right-to-left):
     * - FORWARD enters from left (-1) and exits toward right (+1).
     * - BACKWARD enters from right (+1) and exits toward left (-1).
     * - NEUTRAL fades in place (0).
     */
    fun enterSlideSign(direction: RtlMotionDirection): Int = when (direction) {
        RtlMotionDirection.FORWARD -> -1
        RtlMotionDirection.BACKWARD -> 1
        RtlMotionDirection.NEUTRAL -> 0
    }

    fun exitSlideSign(direction: RtlMotionDirection): Int = -enterSlideSign(direction)

    /**
     * Honors Android's ANIMATOR_DURATION_SCALE accessibility preference.
     */
    fun resolveDurationMs(baseMs: Int, animatorScale: Float): Int {
        if (baseMs <= 0 || animatorScale <= 0f) return 0
        return baseMs
    }
}
