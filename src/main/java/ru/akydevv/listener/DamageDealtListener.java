package ru.akydevv.listener;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import ru.akydevv.domain.EventType;
import ru.akydevv.service.ActiveEventStateService;

import java.util.Objects;
import java.util.Optional;

/* made by @akydevv1 */
public final class DamageDealtListener implements Listener {
    private final ActiveEventStateService stateService;

    public DamageDealtListener(ActiveEventStateService stateService) {
        this.stateService = Objects.requireNonNull(stateService, "stateService");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamageDealt(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof LivingEntity)) {
            return;
        }

        Optional<Player> attacker = attackingPlayer(event);
        if (attacker.isEmpty()) {
            return;
        }

        Player player = attacker.get();
        if (event.getEntity().getUniqueId().equals(player.getUniqueId())) {
            return;
        }

        stateService.recordScore(EventType.DAMAGE_DEALT, player, Math.max(0.0D, event.getFinalDamage()));
    }

    private Optional<Player> attackingPlayer(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player) {
            return Optional.of(player);
        }

        if (event.getDamager() instanceof Projectile projectile && projectile.getShooter() instanceof Player player) {
            return Optional.of(player);
        }

        return Optional.empty();
    }
}
