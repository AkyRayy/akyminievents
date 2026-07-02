package ru.akydevv.service;

import org.bukkit.Server;

import java.util.Objects;

/* made by @akydevv1 */
public final class BukkitOnlinePlayerCounter implements OnlinePlayerCounter {
    private final Server server;

    public BukkitOnlinePlayerCounter(Server server) {
        this.server = Objects.requireNonNull(server, "server");
    }

    @Override
    public int onlinePlayers() {
        return server.getOnlinePlayers().size();
    }
}
