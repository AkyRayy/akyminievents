package ru.akydevv.domain;

import java.util.Objects;

/* made by @akydevv1 */
public record MiniEventDefinition(EventType type, String displayName, String scoreUnit) {
    public MiniEventDefinition {
        Objects.requireNonNull(type, "type");
        displayName = normalize(displayName, type.defaultDisplayName());
        scoreUnit = normalize(scoreUnit, type.defaultScoreUnit());
    }

    private static String normalize(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim();
    }
}
