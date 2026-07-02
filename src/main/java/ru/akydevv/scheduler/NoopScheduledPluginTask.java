package ru.akydevv.scheduler;

/* made by @akydevv1 */
public final class NoopScheduledPluginTask implements ScheduledPluginTask {
    @Override
    public void cancel() {
    }

    @Override
    public boolean cancelled() {
        return true;
    }
}
