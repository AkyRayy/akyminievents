package ru.akydevv.scheduler;

import org.bukkit.scheduler.BukkitTask;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/* made by @akydevv1 */
public final class BukkitScheduledPluginTask implements ScheduledPluginTask {
    private final BukkitTask bukkitTask;
    private final AtomicBoolean cancelled;

    public BukkitScheduledPluginTask(BukkitTask bukkitTask) {
        this.bukkitTask = Objects.requireNonNull(bukkitTask, "bukkitTask");
        this.cancelled = new AtomicBoolean(false);
    }

    @Override
    public void cancel() {
        if (cancelled.compareAndSet(false, true)) {
            bukkitTask.cancel();
        }
    }

    @Override
    public boolean cancelled() {
        return cancelled.get();
    }
}
