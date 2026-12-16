package dev.openfeature.kotlin.sdk

import dev.openfeature.kotlin.sdk.events.OpenFeatureProviderEvents
import dev.openfeature.kotlin.sdk.logging.LoggerFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/** Provider event types that can be used to register a Java-friendly event handler. */
enum class ProviderEventType {
    PROVIDER_READY,
    PROVIDER_ERROR,
    PROVIDER_CONFIGURATION_CHANGED,
    PROVIDER_STALE,
    PROVIDER_RECONCILING,
    PROVIDER_CONTEXT_CHANGED
}

/** Receives provider events registered with [OpenFeatureAPIInstance.addHandler] or [Client.addHandler]. */
fun interface ProviderEventHandler {
    fun onEvent(event: OpenFeatureProviderEvents)
}

/** Completes a callback-based lifecycle operation; [error] is null when the operation succeeds. */
fun interface CompletionCallback {
    fun onComplete(error: Throwable?)
}

/** Cancels a callback-based provider event registration. */
interface EventSubscription {
    fun cancel()
}

internal fun Flow<OpenFeatureProviderEvents>.addHandler(
    eventType: ProviderEventType?,
    handler: ProviderEventHandler
): EventSubscription {
    val parentJob = SupervisorJob()
    val scope = CoroutineScope(parentJob + Dispatchers.Default)
    // Subscribe before returning so an immediate event cannot race registration.
    scope.launch(start = CoroutineStart.UNDISPATCHED) {
        collect { event ->
            if (eventType == null || eventType.matches(event)) {
                try {
                    handler.onEvent(event)
                } catch (error: Throwable) {
                    // One application handler must not stop delivery to other handlers or later events.
                    EventHandlerLogger.warn("Provider event handler failed", error)
                }
            }
        }
    }
    return object : EventSubscription {
        override fun cancel() {
            parentJob.cancel()
        }
    }
}

private fun ProviderEventType.matches(event: OpenFeatureProviderEvents): Boolean = when (this) {
    ProviderEventType.PROVIDER_READY -> event is OpenFeatureProviderEvents.ProviderReady
    ProviderEventType.PROVIDER_ERROR -> event is OpenFeatureProviderEvents.ProviderError
    ProviderEventType.PROVIDER_CONFIGURATION_CHANGED ->
        event is OpenFeatureProviderEvents.ProviderConfigurationChanged
    ProviderEventType.PROVIDER_STALE -> event is OpenFeatureProviderEvents.ProviderStale
    ProviderEventType.PROVIDER_RECONCILING -> event is OpenFeatureProviderEvents.ProviderReconciling
    ProviderEventType.PROVIDER_CONTEXT_CHANGED -> event is OpenFeatureProviderEvents.ProviderContextChanged
}

private object EventHandlerLogger {
    private val logger = LoggerFactory.getLogger("OpenFeatureEventHandler")

    fun warn(message: String, error: Throwable) {
        logger.warn({ message }, throwable = error)
    }
}