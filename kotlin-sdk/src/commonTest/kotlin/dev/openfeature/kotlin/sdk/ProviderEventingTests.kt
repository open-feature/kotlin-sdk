package dev.openfeature.kotlin.sdk

import dev.openfeature.kotlin.sdk.events.OpenFeatureProviderEvents
import dev.openfeature.kotlin.sdk.exceptions.ErrorCode
import dev.openfeature.kotlin.sdk.helpers.DoSomethingProvider
import dev.openfeature.kotlin.sdk.helpers.OverlyEmittingProvider
import dev.openfeature.kotlin.sdk.helpers.TrackedProvider
import kotlinx.atomicfu.atomic
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.toCollection
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ProviderEventingTests {

    @BeforeTest
    fun tearDown() = runTest {
        OpenFeatureAPI.shutdown()
    }

    @Test
    fun testProviderThatErrorsAndThenSendsConfigurationChanged() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val healDelayMillis = 1000L
        val provider = object : DoSomethingProvider() {
            override suspend fun initialize(initialContext: EvaluationContext?) {
                statusTracker.send(OpenFeatureProviderEvents.ProviderReady())
            }

            override suspend fun onContextSet(
                oldContext: EvaluationContext?,
                newContext: EvaluationContext
            ) {
                statusTracker.send(
                    OpenFeatureProviderEvents.ProviderError(
                        OpenFeatureProviderEvents.EventDetails(
                            message = "test error",
                            errorCode = ErrorCode.PROVIDER_NOT_READY
                        )
                    )
                )
                delay(healDelayMillis)
                statusTracker.send(OpenFeatureProviderEvents.ProviderConfigurationChanged())
            }
        }
        val statusList = mutableListOf<OpenFeatureStatus>()
        val j = async(testDispatcher) {
            OpenFeatureAPI.statusFlow.toCollection(statusList)
        }

        OpenFeatureAPI.setProviderAndWait(
            provider,
            dispatcher = testDispatcher,
            initialContext = ImmutableContext()
        )
        testScheduler.advanceUntilIdle()
        waitAssert {
            assertEquals(OpenFeatureStatus.Ready, OpenFeatureAPI.getStatus())
        }
        OpenFeatureAPI.setEvaluationContextAndWait(ImmutableContext("new"))
        testScheduler.advanceUntilIdle()
        OpenFeatureAPI.shutdown()
        testScheduler.advanceUntilIdle()
        j.cancelAndJoin()
        waitAssert {
            assertEquals(3, statusList.size, "collected $statusList")
        }
        // A configuration change carries no status, so it no longer clears the error.
        assertEquals(OpenFeatureStatus.Ready, statusList[0])
        assertTrue(statusList[1] is OpenFeatureStatus.Error)
        assertEquals(OpenFeatureStatus.NotReady, statusList[2])
    }

    @Test
    fun testProviderEventFlowShouldSupportSwappingProviders() = runTest {
        val firstProvider = OverlyEmittingProvider("First Provider")
        val secondProvider = OverlyEmittingProvider("Second Provider")

        val emittedEvents = mutableListOf<OpenFeatureProviderEvents>()
        val job = launch {
            OpenFeatureAPI.observe<OpenFeatureProviderEvents>().collect {
                emittedEvents.add(it)
            }
        }

        // emits ProviderReady
        OpenFeatureAPI.setProviderAndWait(
            firstProvider,
            initialContext = ImmutableContext("first"),
            dispatcher = StandardTestDispatcher(testScheduler)
        )
        // emits ProviderStale + ProviderConfigurationChanged
        OpenFeatureAPI.setEvaluationContextAndWait(ImmutableContext("first.v2"))
        testScheduler.advanceUntilIdle()
        assertEquals(
            listOf(
                OpenFeatureProviderEvents.ProviderReady(),
                OpenFeatureProviderEvents.ProviderStale(),
                OpenFeatureProviderEvents.ProviderConfigurationChanged()
            ),
            emittedEvents
        )
        // emits ProviderReady
        OpenFeatureAPI.setProviderAndWait(
            secondProvider,
            initialContext = ImmutableContext("second"),
            dispatcher = StandardTestDispatcher(testScheduler)
        )
        testScheduler.advanceUntilIdle()
        // emits ProviderStale + ProviderStale + ProviderStale
        OpenFeatureAPI.getClient().track("hello-world")
        testScheduler.advanceUntilIdle()

        // emits ProviderStale + ProviderConfigurationChanged
        OpenFeatureAPI.setEvaluationContextAndWait(ImmutableContext("second.v2"))
        testScheduler.advanceUntilIdle()

        OpenFeatureAPI.shutdown()
        job.cancelAndJoin()
        assertEquals(
            listOf(
                OpenFeatureProviderEvents.ProviderReady(),
                OpenFeatureProviderEvents.ProviderStale(),
                OpenFeatureProviderEvents.ProviderConfigurationChanged(),
                OpenFeatureProviderEvents.ProviderReady(),
                OpenFeatureProviderEvents.ProviderStale(),
                OpenFeatureProviderEvents.ProviderStale(),
                OpenFeatureProviderEvents.ProviderStale(),
                OpenFeatureProviderEvents.ProviderStale(),
                OpenFeatureProviderEvents.ProviderConfigurationChanged()
            ),
            emittedEvents
        )
    }

    @Test
    fun clientObserveMatchesApiObserveWhenCollectingAllProviderEvents() = runTest {
        val provider = OverlyEmittingProvider("Client parity provider")
        val fromApi = mutableListOf<OpenFeatureProviderEvents>()
        val fromClient = mutableListOf<OpenFeatureProviderEvents>()
        val client = OpenFeatureAPI.getClient("test")

        val apiJob = launch {
            OpenFeatureAPI.observe<OpenFeatureProviderEvents>().collect { fromApi.add(it) }
        }
        val clientJob = launch {
            client.observe().collect { fromClient.add(it) }
        }

        OpenFeatureAPI.setProviderAndWait(
            provider,
            initialContext = ImmutableContext("ctx"),
            dispatcher = StandardTestDispatcher(testScheduler)
        )
        testScheduler.advanceUntilIdle()
        OpenFeatureAPI.shutdown()
        apiJob.cancelAndJoin()
        clientJob.cancelAndJoin()

        assertTrue(fromApi.isNotEmpty())
        assertEquals(fromApi, fromClient)
    }

    @Test
    fun clientObserveFiltersByReifiedEventType() = runTest {
        val provider = OverlyEmittingProvider("filter-by-type")
        val client = OpenFeatureAPI.getClient("filter-by-type")
        val staleEvents = mutableListOf<OpenFeatureProviderEvents.ProviderStale>()
        val configurationChangedEvents =
            mutableListOf<OpenFeatureProviderEvents.ProviderConfigurationChanged>()

        val staleJob = launch {
            client.observe()
                .filterIsInstance<OpenFeatureProviderEvents.ProviderStale>()
                .collect { staleEvents.add(it) }
        }
        val configJob = launch {
            client.observe()
                .filterIsInstance<OpenFeatureProviderEvents.ProviderConfigurationChanged>()
                .collect { configurationChangedEvents.add(it) }
        }

        OpenFeatureAPI.setProviderAndWait(
            provider,
            initialContext = ImmutableContext("ctx"),
            dispatcher = StandardTestDispatcher(testScheduler)
        )
        testScheduler.advanceUntilIdle()
        OpenFeatureAPI.setEvaluationContextAndWait(ImmutableContext("ctx.v2"))
        testScheduler.advanceUntilIdle()
        OpenFeatureAPI.shutdown()
        staleJob.cancelAndJoin()
        configJob.cancelAndJoin()

        assertEquals(listOf(OpenFeatureProviderEvents.ProviderStale()), staleEvents)
        assertEquals(
            listOf(OpenFeatureProviderEvents.ProviderConfigurationChanged()),
            configurationChangedEvents
        )
    }

    @Test
    fun lifecycleOperationsCanBeAwaitedWithCallbacks() = runTest {
        fun callbackResult(start: (CompletionCallback) -> Unit): CompletableDeferred<Throwable?> {
            val result = CompletableDeferred<Throwable?>()
            start(CompletionCallback { error -> result.complete(error) })
            return result
        }

        assertNull(
            callbackResult { OpenFeatureAPI.setProviderAndWait(NoOpProvider(), it) }.awaitInBackground()
        )
        assertNull(
            callbackResult {
                OpenFeatureAPI.setEvaluationContextAndWait(ImmutableContext("java"), it)
            }.awaitInBackground()
        )
        assertNull(
            callbackResult { OpenFeatureAPI.clearProvider(it) }.awaitInBackground()
        )
        assertNull(
            callbackResult { OpenFeatureAPI.shutdown(it) }.awaitInBackground()
        )
    }

    @Test
    fun callbackLifecycleReportsSynchronousRegistrationErrors() = runTest {
        val first = OpenFeatureAPIInstance()
        val second = OpenFeatureAPIInstance()
        val provider = NoOpProvider()

        val firstResult = CompletableDeferred<Throwable?>()
        first.setProviderAndWait(provider, CompletionCallback { firstResult.complete(it) })
        assertNull(firstResult.awaitInBackground())

        val secondResult = CompletableDeferred<Throwable?>()
        second.setProviderAndWait(provider, CompletionCallback { secondResult.complete(it) })
        assertIs<IllegalStateException>(secondResult.awaitInBackground())

        first.shutdown()
        second.shutdown()
    }

    @Test
    fun apiAndClientCanRegisterCallbackHandlersForProviderEvents() = runTest {
        OpenFeatureAPI.setProviderAndWait(NoOpProvider())

        val apiEvent = CompletableDeferred<OpenFeatureProviderEvents>()
        val apiSubscription = OpenFeatureAPI.addHandler(ProviderEventType.PROVIDER_READY) {
            apiEvent.complete(it)
        }
        assertIs<OpenFeatureProviderEvents.ProviderReady>(
            apiEvent.awaitInBackground()
        )

        val clientEvent = CompletableDeferred<OpenFeatureProviderEvents>()
        val clientSubscription = OpenFeatureAPI.getClient().addHandler {
            clientEvent.complete(it)
        }
        assertIs<OpenFeatureProviderEvents.ProviderReady>(
            clientEvent.awaitInBackground()
        )

        apiSubscription.cancel()
        clientSubscription.cancel()
        OpenFeatureAPI.shutdown()
    }

    @Test
    fun callbackHandlerSubscribesBeforeRegistrationReturns() = runTest {
        val events = MutableSharedFlow<OpenFeatureProviderEvents>()
        val received = CompletableDeferred<OpenFeatureProviderEvents>()
        val subscription = events.addHandler(null) { received.complete(it) }
        try {
            assertEquals(1, events.subscriptionCount.value)
            events.emit(OpenFeatureProviderEvents.ProviderReady())
            assertIs<OpenFeatureProviderEvents.ProviderReady>(received.awaitInBackground())
        } finally {
            subscription.cancel()
        }
    }

    @Test
    fun callbackHandlersFilterEventsContinueAfterErrorsAndCanBeCancelled() = runTest {
        val provider = object : TrackedProvider() {}
        OpenFeatureAPI.setProviderAndWait(provider)

        val firstEvent = CompletableDeferred<OpenFeatureProviderEvents>()
        val eventAfterCancellation = CompletableDeferred<OpenFeatureProviderEvents>()
        val successfulCalls = atomic(0)
        val failingSubscription = OpenFeatureAPI.addHandler(ProviderEventType.PROVIDER_STALE) {
            error("Application handler failure")
        }
        val successfulSubscription = OpenFeatureAPI.addHandler(ProviderEventType.PROVIDER_STALE) { event ->
            if (successfulCalls.incrementAndGet() == 1) {
                firstEvent.complete(event)
            } else {
                eventAfterCancellation.complete(event)
            }
        }

        provider.emit(OpenFeatureProviderEvents.ProviderStale())
        assertIs<OpenFeatureProviderEvents.ProviderStale>(firstEvent.awaitInBackground())

        failingSubscription.cancel()
        successfulSubscription.cancel()
        provider.emit(OpenFeatureProviderEvents.ProviderStale())
        assertNull(
            withContext(Dispatchers.Default) {
                withTimeoutOrNull(100L) { eventAfterCancellation.await() }
            }
        )
        OpenFeatureAPI.shutdown()
    }
}

private suspend fun <T> CompletableDeferred<T>.awaitInBackground(timeoutMillis: Long = 5_000L): T =
    withContext(Dispatchers.Default) {
        withTimeout(timeoutMillis) { await() }
    }