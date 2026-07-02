package ru.akydevv.service;

import org.bukkit.entity.Player;
import ru.akydevv.domain.ActiveMiniEvent;
import ru.akydevv.domain.EventType;

import java.util.Optional;

/* made by @akydevv1 */
public interface ActiveEventStateService {
    Optional<ActiveMiniEvent> activeEvent();

    void activate(ActiveMiniEvent event);

    Optional<ActiveMiniEvent> clearActiveEvent();

    void recordScore(EventType expectedType, Player player, double amount);
}
