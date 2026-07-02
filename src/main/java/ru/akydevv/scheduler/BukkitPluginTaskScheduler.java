package ru.akydevv.scheduler;

import org.bukkit.Bukkit;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Objects;
import java.util.logging.Level;

/* made by @akydevv1 */
public final class BukkitPluginTaskScheduler implements PluginTaskScheduler {
    private final JavaPlugin plugin;

    public BukkitPluginTaskScheduler(JavaPlugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
    }

    @Override
    public ScheduledPluginTask runSync(Runnable task) {
        if (!plugin.isEnabled()) {
            return new NoopScheduledPluginTask();
        }
        return schedule(() -> Bukkit.getScheduler().runTask(plugin, protect(task)));
    }

    @Override
    public ScheduledPluginTask runSyncLater(Runnable task, long delayTicks) {
        if (!plugin.isEnabled()) {
            return new NoopScheduledPluginTask();
        }
        return schedule(() -> Bukkit.getScheduler().runTaskLater(plugin, protect(task), Math.max(0L, delayTicks)));
    }

    @Override
    public ScheduledPluginTask runSyncTimer(Runnable task, long delayTicks, long periodTicks) {
        if (!plugin.isEnabled()) {
            return new NoopScheduledPluginTask();
        }
        return schedule(() -> Bukkit.getScheduler().runTaskTimer(plugin, protect(task), Math.max(0L, delayTicks), Math.max(1L, periodTicks)));
    }

    @Override
    public void cancelOwnedTasks() {
        Bukkit.getScheduler().cancelTasks(plugin);
    }

    private ScheduledPluginTask schedule(BukkitTaskFactory factory) {
        try {
            return new BukkitScheduledPluginTask(factory.create());
        } catch (IllegalPluginAccessException exception) {
            return new NoopScheduledPluginTask();
        }
    }

    private Runnable protect(Runnable task) {
        Objects.requireNonNull(task, "task");
        return () -> {
            try {
                task.run();
            } catch (RuntimeException exception) {
                plugin.getLogger().log(Level.SEVERE, "Ошибка выполнения задачи AkyMiniEvents", exception);
            }
        };
    }

    @FunctionalInterface
    private interface BukkitTaskFactory {
        BukkitTask create();
    }
}
