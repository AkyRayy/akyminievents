package ru.akydevv.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import ru.akydevv.domain.EventType;
import ru.akydevv.service.ActiveEventStateService;

import java.util.Objects;

/* made by @akydevv1 */
public final class ItemEnchantListener implements Listener {
    private final ActiveEventStateService stateService;

    public ItemEnchantListener(ActiveEventStateService stateService) {
        this.stateService = Objects.requireNonNull(stateService, "stateService");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onItemEnchant(EnchantItemEvent event) {
        stateService.recordScore(EventType.ITEMS_ENCHANTED, event.getEnchanter(), 1.0D);
    }
}
