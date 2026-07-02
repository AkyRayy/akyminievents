package ru.akydevv.scheduler;

/* made by @akydevv1 */
public interface ScheduledPluginTask {
    void cancel();

    boolean cancelled();
}
