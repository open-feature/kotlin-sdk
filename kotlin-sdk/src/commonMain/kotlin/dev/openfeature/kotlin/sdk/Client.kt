package dev.openfeature.kotlin.sdk

import dev.openfeature.kotlin.sdk.events.OpenFeatureProviderEvents
import kotlinx.coroutines.flow.Flow

interface Client : Features, Tracking {
    val metadata: ClientMetadata
    val hooks: List<Hook<*>>
    val statusFlow: Flow<OpenFeatureStatus>

    /**
     * Cold flow of events from the SDK's current [FeatureProvider], same pipeline as
     * [OpenFeatureAPIInstance.observe]. To handle a single event type, narrow with
     * [kotlinx.coroutines.flow.filterIsInstance] (or equivalent) in application code.
     */
    fun observe(): Flow<OpenFeatureProviderEvents>

    /** Adds a Java-friendly handler for all provider events. Cancel its subscription to remove it. */
    fun addHandler(handler: ProviderEventHandler): EventSubscription =
        observe().addHandler(eventType = null, handler = handler)

    /** Adds a Java-friendly handler for one provider event type. Cancel its subscription to remove it. */
    fun addHandler(
        eventType: ProviderEventType,
        handler: ProviderEventHandler
    ): EventSubscription = observe().addHandler(eventType, handler)

    fun addHooks(hooks: List<Hook<*>>)
}