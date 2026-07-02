package ru.akydevv.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerExpChangeEvent;
import ru.akydevv.domain.EventType;
import ru.akydevv.service.ActiveEventStateService;

import java.util.Objects;

/* made by @akydevv1 */
public final class ExperienceGainListener implements Listener {
    private final ActiveEventStateService stateService;

    public ExperienceGainListener(ActiveEventStateService stateService) {
        this.stateService = Objects.requireNonNull(stateService, "stateService");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onExperienceGain(PlayerExpChangeEvent event) {
        if (event.getAmount() <= 0) {
            return;
        }

        stateService.recordScore(EventType.EXPERIENCE_GAINED, event.getPlayer(), event.getAmount());
    }
}
