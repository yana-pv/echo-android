package com.yana.echo.core.common.mvi

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

abstract class MviViewModel<State : Any, Intent : Any, Label : Any>(
    initialState: State
) : ViewModel() {
    private val mutableState = MutableStateFlow(initialState)
    val state: StateFlow<State> = mutableState.asStateFlow()

    private val labelChannel = Channel<Label>(Channel.BUFFERED)

    /** Поток разовых событий для одного активного подписчика экрана. */
    val labels: Flow<Label> = labelChannel.receiveAsFlow()

    init {
        addCloseable(AutoCloseable { labelChannel.cancel() })
    }

    abstract fun onIntent(intent: Intent)

    /** Преобразование состояния без побочных эффектов. Оно может выполниться повторно. */
    protected fun updateState(transform: (State) -> State) {
        mutableState.update(transform)
    }

    protected suspend fun sendLabel(label: Label) {
        labelChannel.send(label)
    }
}
