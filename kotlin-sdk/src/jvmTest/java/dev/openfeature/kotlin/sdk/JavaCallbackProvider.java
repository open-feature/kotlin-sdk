package dev.openfeature.kotlin.sdk;

import dev.openfeature.kotlin.sdk.events.OpenFeatureProviderEvents;

/** Compile-time example of implementing the provider lifecycle from Java. */
final class JavaCallbackProvider extends CallbackFeatureProvider {
    @Override
    public ProviderMetadata getMetadata() {
        return new NoOpProvider.NoOpProviderMetadata("Java provider");
    }

    private static <T> ProviderEvaluation<T> evaluation(T value) {
        return new ProviderEvaluation<>(
            value,
            null,
            null,
            null,
            null,
            EvaluationMetadata.Companion.getEMPTY()
        );
    }

    @Override
    protected void onInitialize(EvaluationContext initialContext, CompletionCallback callback) {
        emitEvent(new OpenFeatureProviderEvents.ProviderReady(null));
        callback.onComplete(null);
    }

    @Override
    protected void onEvaluationContextChanged(
        EvaluationContext oldContext,
        EvaluationContext newContext,
        CompletionCallback callback
    ) {
        emitEvent(new OpenFeatureProviderEvents.ProviderContextChanged(null));
        callback.onComplete(null);
    }

    @Override
    public ProviderEvaluation<Boolean> getBooleanEvaluation(
        String key,
        boolean defaultValue,
        EvaluationContext context
    ) {
        return evaluation(defaultValue);
    }

    @Override
    public ProviderEvaluation<String> getStringEvaluation(
        String key,
        String defaultValue,
        EvaluationContext context
    ) {
        return evaluation(defaultValue);
    }

    @Override
    public ProviderEvaluation<Integer> getIntegerEvaluation(
        String key,
        int defaultValue,
        EvaluationContext context
    ) {
        return evaluation(defaultValue);
    }

    @Override
    public ProviderEvaluation<Long> getLongEvaluation(
        String key,
        long defaultValue,
        EvaluationContext context
    ) {
        return evaluation(defaultValue);
    }

    @Override
    public ProviderEvaluation<Double> getDoubleEvaluation(
        String key,
        double defaultValue,
        EvaluationContext context
    ) {
        return evaluation(defaultValue);
    }

    @Override
    public ProviderEvaluation<Value> getObjectEvaluation(
        String key,
        Value defaultValue,
        EvaluationContext context
    ) {
        return evaluation(defaultValue);
    }
}
