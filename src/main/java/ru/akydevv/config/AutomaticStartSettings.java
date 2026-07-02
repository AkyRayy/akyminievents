package ru.akydevv.config;

import java.time.Duration;
import java.util.Objects;

/* made by @akydevv1 */
public record AutomaticStartSettings(boolean enabled, Duration initialDelay, Duration interval) {
    private static final Duration MINIMAL_INTERVAL = Duration.ofSeconds(30);

    public AutomaticStartSettings {
        Objects.requireNonNull(initialDelay, "initialDelay");
        Objects.requireNonNull(interval, "interval");
        if (initialDelay.isNegative()) {
            initialDelay = Duration.ZERO;
        }
        if (interval.compareTo(MINIMAL_INTERVAL) < 0) {
            interval = MINIMAL_INTERVAL;
        }
    }
}
