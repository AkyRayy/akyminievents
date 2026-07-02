package ru.akydevv.config;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/* made by @akydevv1 */
public final class RewardSettings {
    private final boolean enabled;
    private final Map<Integer, List<String>> commandsByPlace;

    public RewardSettings(boolean enabled, Map<Integer, List<String>> commandsByPlace) {
        this.enabled = enabled;
        this.commandsByPlace = immutableRewardCommands(commandsByPlace);
    }

    public boolean enabled() {
        return enabled;
    }

    public Map<Integer, List<String>> commandsByPlace() {
        return commandsByPlace;
    }

    public int highestRewardedPlace() {
        return commandsByPlace.keySet().stream()
            .mapToInt(Integer::intValue)
            .max()
            .orElse(0);
    }

    private static Map<Integer, List<String>> immutableRewardCommands(Map<Integer, List<String>> source) {
        Objects.requireNonNull(source, "source");
        Map<Integer, List<String>> copy = new LinkedHashMap<>();
        source.entrySet().stream()
            .filter(entry -> entry.getKey() != null && entry.getKey() > 0)
            .sorted(Map.Entry.comparingByKey())
            .forEach(entry -> copy.put(entry.getKey(), List.copyOf(entry.getValue())));
        return Collections.unmodifiableMap(copy);
    }
}
