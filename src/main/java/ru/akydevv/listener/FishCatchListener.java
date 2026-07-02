package ru.akydevv.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import ru.akydevv.domain.EventType;
import ru.akydevv.service.ActiveEventStateService;

import java.util.Objects;

/* made by @akydevv1 */
public final class FishCatchListener implements Listener {
    private final ActiveEventStateService stateService;

    public FishCatchListener(ActiveEventStateService stateService) {
        this.stateService = Objects.requireNonNull(stateService, "stateService");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFishCaught(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) {
            return;
        }

        stateService.recordScore(EventType.FISH_CAUGHT, event.getPlayer(), 1.0D);
    }
}
