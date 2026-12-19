package dev.mshajkarami.core.mvi

import androidx.compose.runtime.Immutable

/**
 * Marker interface for immutable screen/feature UI state.
 * Annotate concrete data classes with @Immutable for optimal Compose skippability.
 */
interface UiState

/**
 * Marker interface for explicit user actions / intents dispatched to a ViewModel.
 */
interface UiIntent

/**
 * Marker interface for one-off side effects (Snackbars, Toasts, Navigation, Share sheets).
 * Never store one-off effects inside persistent UiState.
 */
interface UiEffect

/**
 * Mutually exclusive async phase model — replaces conflicting boolean flags
 * such as `isLoading` + `errorMessage` + `data`.
 */
@Immutable
sealed interface AsyncState<out T> {
    data object Idle : AsyncState<Nothing>
    data object Loading : AsyncState<Nothing>
    data class Success<T>(val data: T) : AsyncState<T>
    data class Error(
        val message: String,
        val retryable: Boolean = true
    ) : AsyncState<Nothing>
}
