package ru.akydevv.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import ru.akydevv.domain.EventType;
import ru.akydevv.service.ActiveEventStateService;

import java.util.Objects;

/* made by @akydevv1 */
public final class BlockMiningListener implements Listener {
    private final ActiveEventStateService stateService;

    public BlockMiningListener(ActiveEventStateService stateService) {
        this.stateService = Objects.requireNonNull(stateService, "stateService");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        stateService.recordScore(EventType.BLOCKS_MINED, event.getPlayer(), 1.0D);
    }
}
