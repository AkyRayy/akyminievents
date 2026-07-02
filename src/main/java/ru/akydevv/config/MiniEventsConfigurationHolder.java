package ru.akydevv.config;

import java.util.Objects;

/* made by @akydevv1 */
public final class MiniEventsConfigurationHolder {
    private volatile MiniEventsConfiguration configuration;

    public MiniEventsConfigurationHolder(MiniEventsConfiguration configuration) {
        this.configuration = Objects.requireNonNull(configuration, "configuration");
    }

    public MiniEventsConfiguration current() {
        return configuration;
    }

    public void update(MiniEventsConfiguration configuration) {
        this.configuration = Objects.requireNonNull(configuration, "configuration");
    }
}
