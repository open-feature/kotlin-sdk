package dev.openfeature.kotlin.sdk;

import java.util.Collections;
import java.util.Map;

/** Compile-time coverage for the Java-facing SDK surface. */
public final class JavaInteropCompileCheck {
    private JavaInteropCompileCheck() {}

    public static void compileSurface() {
        OpenFeatureAPIInstance api = OpenFeatureAPI.OpenFeatureAPI;
        NoOpProvider provider = new NoOpProvider(Collections.<Hook<?>>emptyList());
        CallbackFeatureProvider javaProvider = new JavaCallbackProvider();
        CompletionCallback callback = error -> {};

        api.setProvider(provider);
        api.setProvider(javaProvider);
        Client client = api.getClient();
        EventSubscription apiSubscription = api.addHandler(
            ProviderEventType.PROVIDER_READY,
            event -> {}
        );
        EventSubscription clientSubscription = client.addHandler(event -> {});
        api.setProviderAndWait(provider, callback);
        api.setEvaluationContextAndWait(
            new ImmutableContext("java", Collections.<String, Value>emptyMap()),
            callback
        );
        api.clearProvider(callback);
        api.shutdown(callback);

        Map<String, Value> values = Collections.emptyMap();
        Value.Structure.invoke(values);
        apiSubscription.cancel();
        clientSubscription.cancel();
    }
}
