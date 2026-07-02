package ru.akydevv.service;

import org.bukkit.entity.Player;
import ru.akydevv.domain.ActiveMiniEvent;
import ru.akydevv.domain.EventType;

import java.util.Objects;
import java.util.Optional;

/* made by @akydevv1 */
public final class DefaultActiveEventStateService implements ActiveEventStateService {
    private ActiveMiniEvent activeEvent;

    @Override
    public Optional<ActiveMiniEvent> activeEvent() {
        return Optional.ofNullable(activeEvent);
    }

    @Override
    public void activate(ActiveMiniEvent event) {
        this.activeEvent = Objects.requireNonNull(event, "event");
    }

    @Override
    public Optional<ActiveMiniEvent> clearActiveEvent() {
        ActiveMiniEvent clearedEvent = activeEvent;
        activeEvent = null;
        return Optional.ofNullable(clearedEvent);
    }

    @Override
    public void recordScore(EventType expectedType, Player player, double amount) {
        if (amount <= 0.0D) {
            return;
        }

        ActiveMiniEvent event = activeEvent;
        if (event == null || event.definition().type() != expectedType) {
            return;
        }

        event.addScore(player, amount);
    }
}
