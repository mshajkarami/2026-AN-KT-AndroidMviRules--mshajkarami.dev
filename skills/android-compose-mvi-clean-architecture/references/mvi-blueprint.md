# MVI Blueprint for Jetpack Compose + Clean Architecture

## 1. Core Contracts (`core/mvi/MviContract.kt`)

```kotlin
package dev.mshajkarami.core.mvi

import androidx.compose.runtime.Immutable

interface UiState
interface UiIntent
interface UiEffect

@Immutable
sealed interface AsyncState<out T> {
    data object Idle : AsyncState<Nothing>
    data object Loading : AsyncState<Nothing>
    data class Success<T>(val data: T) : AsyncState<T>
    data class Error(val message: String, val retryable: Boolean = true) : AsyncState<Nothing>
}
```

## 2. Base MVI ViewModel (`core/mvi/BaseMviViewModel.kt`)

```kotlin
package dev.mshajkarami.core.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

abstract class BaseMviViewModel<S : UiState, I : UiIntent, E : UiEffect>(
    initialState: S
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState)
    val uiState: StateFlow<S> = _uiState.asStateFlow()

    private val _effect = Channel<E>(capacity = Channel.BUFFERED)
    val effect: Flow<E> = _effect.receiveAsFlow()

    protected val currentState: S get() = _uiState.value

    abstract fun onIntent(intent: I)

    protected fun reduce(reducer: S.() -> S) {
        _uiState.update(reducer)
    }

    protected fun sendEffect(builder: () -> E) {
        viewModelScope.launch {
            _effect.send(builder())
        }
    }
}
```

## 3. Stateless Screen + Stateful Route Pattern

```kotlin
@Composable
fun ProductListRoute(
    viewModel: ProductListViewModel,
    onNavigateToDetail: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ProductListEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
                is ProductListEffect.OpenDetail -> onNavigateToDetail(effect.productId)
            }
        }
    }

    ProductListScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent
    )
}
```
