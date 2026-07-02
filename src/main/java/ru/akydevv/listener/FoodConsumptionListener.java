package ru.akydevv.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import ru.akydevv.domain.EventType;
import ru.akydevv.service.ActiveEventStateService;

import java.util.Objects;

/* made by @akydevv1 */
public final class FoodConsumptionListener implements Listener {
    private final ActiveEventStateService stateService;

    public FoodConsumptionListener(ActiveEventStateService stateService) {
        this.stateService = Objects.requireNonNull(stateService, "stateService");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFoodConsumed(PlayerItemConsumeEvent event) {
        ItemStack consumedItem = event.getItem();
        if (!consumedItem.getType().isEdible()) {
            return;
        }

        stateService.recordScore(EventType.FOOD_EATEN, event.getPlayer(), 1.0D);
    }
}
