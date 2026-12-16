package dev.openfeature.kotlin.sdk

import dev.openfeature.kotlin.sdk.events.OpenFeatureProviderEvents
import kotlinx.atomicfu.atomic
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Base class for providers implemented from Java.
 *
 * Java subclasses implement the synchronous evaluation methods from [FeatureProvider] and can
 * override [onInitialize] and [onEvaluationContextChanged] to complete lifecycle work with a
 * callback. Emit provider events with [emitEvent] so the SDK and event handlers can observe status
 * transitions. Initialization must emit a non-not-ready event before completing. A context change
 * can complete without emitting an event when no reconciliation is needed; when it changes provider
 * state, emit the corresponding transitions before completing.
 */
abstract class CallbackFeatureProvider : FeatureProvider {
    private val statusTracker = ProviderStatusTracker()

    open override val hooks: List<Hook<*>> = emptyList()

    override val status: OpenFeatureStatus
        get() = statusTracker.status

    final override fun observe(): Flow<OpenFeatureProviderEvents> = statusTracker.observe()

    /** Publish an event and update this provider's status. */
    protected fun emitEvent(event: OpenFeatureProviderEvents) {
        statusTracker.send(event)
    }

    final override suspend fun initialize(initialContext: EvaluationContext?) {
        awaitCallback { callback -> onInitialize(initialContext, callback) }
    }

    /** Java-friendly replacement for overriding the suspend `initialize` method. */
    protected open fun onInitialize(
        initialContext: EvaluationContext?,
        callback: CompletionCallback
    ) {
        emitEvent(OpenFeatureProviderEvents.ProviderReady())
        callback.onComplete(null)
    }

    final override suspend fun onContextSet(
        oldContext: EvaluationContext?,
        newContext: EvaluationContext
    ) {
        awaitCallback { callback -> onEvaluationContextChanged(oldContext, newContext, callback) }
    }

    /** Java-friendly replacement for overriding the suspend `onContextSet` method. */
    protected open fun onEvaluationContextChanged(
        oldContext: EvaluationContext?,
        newContext: EvaluationContext,
        callback: CompletionCallback
    ) {
        callback.onComplete(null)
    }

    final override fun shutdown() {
        try {
            onShutdown()
        } finally {
            statusTracker.reset()
        }
    }

    /** Optional synchronous cleanup hook for Java subclasses. */
    protected open fun onShutdown() {}

    abstract override val metadata: ProviderMetadata
}

private suspend fun awaitCallback(register: (CompletionCallback) -> Unit) {
    suspendCancellableCoroutine { continuation ->
        val completed = atomic(false)
        continuation.invokeOnCancellation { completed.value = true }
        val callback = CompletionCallback { error ->
            if (completed.compareAndSet(false, true)) {
                if (error == null) {
                    continuation.resume(Unit)
                } else {
                    continuation.resumeWithException(error)
                }
            }
        }
        try {
            register(callback)
        } catch (error: Throwable) {
            if (completed.compareAndSet(false, true)) {
                continuation.resumeWithException(error)
            }
        }
    }
}
