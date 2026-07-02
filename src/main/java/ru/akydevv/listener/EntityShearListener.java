package ru.akydevv.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerShearEntityEvent;
import ru.akydevv.domain.EventType;
import ru.akydevv.service.ActiveEventStateService;

import java.util.Objects;

/* made by @akydevv1 */
public final class EntityShearListener implements Listener {
    private final ActiveEventStateService stateService;

    public EntityShearListener(ActiveEventStateService stateService) {
        this.stateService = Objects.requireNonNull(stateService, "stateService");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityShear(PlayerShearEntityEvent event) {
        stateService.recordScore(EventType.ENTITIES_SHEARED, event.getPlayer(), 1.0D);
    }
}
