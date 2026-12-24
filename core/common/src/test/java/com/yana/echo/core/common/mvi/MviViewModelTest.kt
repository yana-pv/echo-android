package com.yana.echo.core.common.mvi

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MviViewModelTest {
    private val viewModelStore = ViewModelStore()
    private lateinit var viewModel: CounterViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        val factory = viewModelFactory { initializer { CounterViewModel() } }
        val provider = ViewModelProvider.create(viewModelStore, factory)
        viewModel = provider[CounterViewModel::class]
    }

    @After
    fun tearDown() {
        viewModelStore.clear()
        Dispatchers.resetMain()
    }

    @Test
    fun intentUpdatesStateForNewCollectors() = runTest {
        assertEquals(CounterState(count = 0), viewModel.state.first())

        viewModel.onIntent(CounterIntent.Increment)
        viewModel.onIntent(CounterIntent.Increment)

        assertEquals(CounterState(count = 2), viewModel.state.first())
    }

    @Test
    fun labelsWaitForCollectorAndAreDeliveredOnceInOrder() = runTest {
        viewModel.onIntent(CounterIntent.ReportCount)
        viewModel.onIntent(CounterIntent.Increment)
        viewModel.onIntent(CounterIntent.ReportCount)
        runCurrent()

        val labels = withTimeout(1_000) { viewModel.labels.take(2).toList() }
        assertEquals(listOf(CountReported(count = 0), CountReported(count = 1)), labels)

        viewModel.onIntent(CounterIntent.Increment)
        viewModel.onIntent(CounterIntent.ReportCount)

        assertEquals(CountReported(count = 2), withTimeout(1_000) { viewModel.labels.first() })
    }

    @Test
    fun clearingViewModelCancelsLabelCollection() = runTest {
        viewModel.onIntent(CounterIntent.ReportCount)
        runCurrent()
        viewModelStore.clear()

        val failure = runCatching {
            withTimeout(1_000) { viewModel.labels.first() }
        }.exceptionOrNull()

        assertTrue(failure is CancellationException && failure !is TimeoutCancellationException)
    }

    private data class CounterState(val count: Int)

    private sealed interface CounterIntent {
        data object Increment : CounterIntent
        data object ReportCount : CounterIntent
    }

    private data class CountReported(val count: Int)

    private class CounterViewModel : MviViewModel<CounterState, CounterIntent, CountReported>(
        initialState = CounterState(count = 0)
    ) {
        override fun onIntent(intent: CounterIntent) {
            when (intent) {
                CounterIntent.Increment -> updateState { it.copy(count = it.count + 1) }
                CounterIntent.ReportCount -> {
                    val label = CountReported(count = state.value.count)
                    viewModelScope.launch { sendLabel(label) }
                }
            }
        }
    }
}
