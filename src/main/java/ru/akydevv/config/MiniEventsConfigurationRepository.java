package ru.akydevv.config;

import java.util.concurrent.CompletableFuture;

/* made by @akydevv1 */
public interface MiniEventsConfigurationRepository {
    CompletableFuture<MiniEventsConfiguration> loadAsync();
}
