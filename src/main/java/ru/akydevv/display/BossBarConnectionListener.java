package ru.akydevv.display;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Objects;

/* made by @akydevv1 */
public final class BossBarConnectionListener implements Listener {
    private final ActiveEventDisplay display;

    public BossBarConnectionListener(ActiveEventDisplay display) {
        this.display = Objects.requireNonNull(display, "display");
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        display.addViewer(event.getPlayer());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        display.removeViewer(event.getPlayer());
    }
}
