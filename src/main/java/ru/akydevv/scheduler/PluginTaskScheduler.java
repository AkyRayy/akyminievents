package ru.akydevv.scheduler;

/* made by @akydevv1 */
public interface PluginTaskScheduler {
    ScheduledPluginTask runSync(Runnable task);

    ScheduledPluginTask runSyncLater(Runnable task, long delayTicks);

    ScheduledPluginTask runSyncTimer(Runnable task, long delayTicks, long periodTicks);

    void cancelOwnedTasks();
}
