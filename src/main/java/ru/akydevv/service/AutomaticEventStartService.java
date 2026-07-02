package ru.akydevv.service;

import ru.akydevv.config.AutomaticStartSettings;
import ru.akydevv.config.MiniEventsConfiguration;
import ru.akydevv.domain.StartReason;
import ru.akydevv.scheduler.PluginTaskScheduler;
import ru.akydevv.scheduler.ScheduledPluginTask;

import java.time.Duration;
import java.util.Objects;

/* made by @akydevv1 */
public final class AutomaticEventStartService {
    private static final long TICKS_PER_SECOND = 20L;

    private final MiniEventLifecycleService lifecycleService;
    private final PluginTaskScheduler scheduler;
    private ScheduledPluginTask automaticTask;

    public AutomaticEventStartService(MiniEventLifecycleService lifecycleService, PluginTaskScheduler scheduler) {
        this.lifecycleService = Objects.requireNonNull(lifecycleService, "lifecycleService");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
    }

    public void applyConfiguration(MiniEventsConfiguration configuration) {
        Objects.requireNonNull(configuration, "configuration");
        stop();

        AutomaticStartSettings settings = configuration.automaticStartSettings();
        if (!settings.enabled()) {
            return;
        }

        automaticTask = scheduler.runSyncTimer(
            () -> lifecycleService.startRandomEvent(StartReason.AUTOMATIC),
            toTicks(settings.initialDelay()),
            toTicks(settings.interval())
        );
    }

    public void stop() {
        if (automaticTask != null) {
            automaticTask.cancel();
            automaticTask = null;
        }
    }

    private long toTicks(Duration duration) {
        return Math.max(1L, duration.toSeconds() * TICKS_PER_SECOND);
    }
}
