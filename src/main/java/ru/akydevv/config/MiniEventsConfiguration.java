package ru.akydevv.config;

import ru.akydevv.domain.EventType;
import ru.akydevv.domain.MiniEventDefinition;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/* made by @akydevv1 */
public final class MiniEventsConfiguration {
    private final Duration eventDuration;
    private final int minimalOnlinePlayers;
    private final AutomaticStartSettings automaticStartSettings;
    private final BossBarSettings bossBarSettings;
    private final RewardSettings rewardSettings;
    private final MiniEventsMessages messages;
    private final Map<EventType, MiniEventDefinition> eventDefinitions;
    private final Set<EventType> enabledEventTypes;

    public MiniEventsConfiguration(
        Duration eventDuration,
        int minimalOnlinePlayers,
        AutomaticStartSettings automaticStartSettings,
        BossBarSettings bossBarSettings,
        RewardSettings rewardSettings,
        MiniEventsMessages messages,
        Map<EventType, MiniEventDefinition> eventDefinitions,
        Set<EventType> enabledEventTypes
    ) {
        this.eventDuration = normalizeDuration(eventDuration);
        this.minimalOnlinePlayers = Math.max(0, minimalOnlinePlayers);
        this.automaticStartSettings = Objects.requireNonNull(automaticStartSettings, "automaticStartSettings");
        this.bossBarSettings = Objects.requireNonNull(bossBarSettings, "bossBarSettings");
        this.rewardSettings = Objects.requireNonNull(rewardSettings, "rewardSettings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.eventDefinitions = immutableDefinitions(eventDefinitions);
        this.enabledEventTypes = immutableEnabledTypes(enabledEventTypes);
    }

    public Duration eventDuration() {
        return eventDuration;
    }

    public int minimalOnlinePlayers() {
        return minimalOnlinePlayers;
    }

    public AutomaticStartSettings automaticStartSettings() {
        return automaticStartSettings;
    }

    public BossBarSettings bossBarSettings() {
        return bossBarSettings;
    }

    public RewardSettings rewardSettings() {
        return rewardSettings;
    }

    public MiniEventsMessages messages() {
        return messages;
    }

    public Optional<MiniEventDefinition> enabledDefinition(EventType type) {
        if (!enabledEventTypes.contains(type)) {
            return Optional.empty();
        }
        return Optional.ofNullable(eventDefinitions.get(type));
    }

    public List<MiniEventDefinition> enabledDefinitions() {
        List<MiniEventDefinition> definitions = new ArrayList<>();
        for (EventType type : EventType.values()) {
            if (enabledEventTypes.contains(type)) {
                definitions.add(eventDefinitions.get(type));
            }
        }
        return List.copyOf(definitions);
    }

    public Set<EventType> enabledEventTypes() {
        return enabledEventTypes;
    }

    private static Duration normalizeDuration(Duration duration) {
        Duration fallback = Duration.ofMinutes(3);
        if (duration == null || duration.compareTo(Duration.ofSeconds(10)) < 0) {
            return fallback;
        }
        return duration;
    }

    private static Map<EventType, MiniEventDefinition> immutableDefinitions(Map<EventType, MiniEventDefinition> source) {
        Objects.requireNonNull(source, "source");
        EnumMap<EventType, MiniEventDefinition> copy = new EnumMap<>(EventType.class);
        for (EventType type : EventType.values()) {
            copy.put(type, source.getOrDefault(type, new MiniEventDefinition(type, type.defaultDisplayName(), type.defaultScoreUnit())));
        }
        return Collections.unmodifiableMap(copy);
    }

    private static Set<EventType> immutableEnabledTypes(Set<EventType> source) {
        Objects.requireNonNull(source, "source");
        if (source.isEmpty()) {
            return Collections.unmodifiableSet(EnumSet.allOf(EventType.class));
        }
        return Collections.unmodifiableSet(EnumSet.copyOf(source));
    }
}
