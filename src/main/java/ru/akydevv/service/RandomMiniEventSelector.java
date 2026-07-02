package ru.akydevv.service;

import ru.akydevv.config.MiniEventsConfigurationHolder;
import ru.akydevv.domain.MiniEventDefinition;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/* made by @akydevv1 */
public final class RandomMiniEventSelector {
    private final MiniEventsConfigurationHolder configurationHolder;

    public RandomMiniEventSelector(MiniEventsConfigurationHolder configurationHolder) {
        this.configurationHolder = Objects.requireNonNull(configurationHolder, "configurationHolder");
    }

    public Optional<MiniEventDefinition> select() {
        List<MiniEventDefinition> definitions = configurationHolder.current().enabledDefinitions();
        if (definitions.isEmpty()) {
            return Optional.empty();
        }
        int index = ThreadLocalRandom.current().nextInt(definitions.size());
        return Optional.of(definitions.get(index));
    }
}
