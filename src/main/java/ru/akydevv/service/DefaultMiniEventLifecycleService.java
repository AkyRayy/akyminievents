package ru.akydevv.service;

import ru.akydevv.config.MiniEventsConfiguration;
import ru.akydevv.config.MiniEventsConfigurationHolder;
import ru.akydevv.display.ActiveEventDisplay;
import ru.akydevv.domain.ActiveMiniEvent;
import ru.akydevv.domain.CompletedMiniEvent;
import ru.akydevv.domain.EventStartResult;
import ru.akydevv.domain.EventType;
import ru.akydevv.domain.FinishReason;
import ru.akydevv.domain.MiniEventDefinition;
import ru.akydevv.domain.StartReason;
import ru.akydevv.scheduler.PluginTaskScheduler;
import ru.akydevv.scheduler.ScheduledPluginTask;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/* made by @akydevv1 */
public final class DefaultMiniEventLifecycleService implements MiniEventLifecycleService {
    private static final long TICKS_PER_SECOND = 20L;

    private final MiniEventsConfigurationHolder configurationHolder;
    private final ActiveEventStateService stateService;
    private final RandomMiniEventSelector randomSelector;
    private final OnlinePlayerCounter onlinePlayerCounter;
    private final PluginTaskScheduler scheduler;
    private final MiniEventAnnouncementService announcementService;
    private final MiniEventRewardService rewardService;
    private final ActiveEventDisplay display;
    private final Clock clock;

    private ScheduledPluginTask finishTask;

    public DefaultMiniEventLifecycleService(
        MiniEventsConfigurationHolder configurationHolder,
        ActiveEventStateService stateService,
        RandomMiniEventSelector randomSelector,
        OnlinePlayerCounter onlinePlayerCounter,
        PluginTaskScheduler scheduler,
        MiniEventAnnouncementService announcementService,
        MiniEventRewardService rewardService,
        ActiveEventDisplay display,
        Clock clock
    ) {
        this.configurationHolder = Objects.requireNonNull(configurationHolder, "configurationHolder");
        this.stateService = Objects.requireNonNull(stateService, "stateService");
        this.randomSelector = Objects.requireNonNull(randomSelector, "randomSelector");
        this.onlinePlayerCounter = Objects.requireNonNull(onlinePlayerCounter, "onlinePlayerCounter");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.announcementService = Objects.requireNonNull(announcementService, "announcementService");
        this.rewardService = Objects.requireNonNull(rewardService, "rewardService");
        this.display = Objects.requireNonNull(display, "display");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public EventStartResult startEvent(EventType type, StartReason reason) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(reason, "reason");

        if (stateService.activeEvent().isPresent()) {
            return EventStartResult.ALREADY_RUNNING;
        }

        MiniEventsConfiguration configuration = configurationHolder.current();
        if (onlinePlayerCounter.onlinePlayers() < configuration.minimalOnlinePlayers()) {
            return EventStartResult.NOT_ENOUGH_PLAYERS;
        }

        Optional<MiniEventDefinition> definition = configuration.enabledDefinition(type);
        if (definition.isEmpty()) {
            return EventStartResult.DISABLED_EVENT;
        }

        startDefinition(definition.get(), reason, configuration);
        return EventStartResult.STARTED;
    }

    @Override
    public EventStartResult startRandomEvent(StartReason reason) {
        Objects.requireNonNull(reason, "reason");

        if (stateService.activeEvent().isPresent()) {
            return EventStartResult.ALREADY_RUNNING;
        }

        MiniEventsConfiguration configuration = configurationHolder.current();
        if (onlinePlayerCounter.onlinePlayers() < configuration.minimalOnlinePlayers()) {
            return EventStartResult.NOT_ENOUGH_PLAYERS;
        }

        Optional<MiniEventDefinition> definition = randomSelector.select();
        if (definition.isEmpty()) {
            return EventStartResult.NO_ENABLED_EVENTS;
        }

        startDefinition(definition.get(), reason, configuration);
        return EventStartResult.STARTED;
    }

    @Override
    public boolean finishCurrentEvent(FinishReason reason) {
        Objects.requireNonNull(reason, "reason");
        Optional<ActiveMiniEvent> clearedEvent = stateService.clearActiveEvent();
        if (clearedEvent.isEmpty()) {
            return false;
        }

        cancelFinishTask();
        display.hide();

        ActiveMiniEvent event = clearedEvent.get();
        List<ru.akydevv.domain.PlayerScore> leaderboard = event.leaderboard();
        CompletedMiniEvent completedEvent = new CompletedMiniEvent(event, reason, leaderboard);
        announcementService.announceFinish(completedEvent);
        rewardService.rewardWinners(completedEvent);
        return true;
    }

    @Override
    public void shutdown() {
        finishCurrentEvent(FinishReason.PLUGIN_DISABLE);
        cancelFinishTask();
        display.hide();
    }

    private void startDefinition(MiniEventDefinition definition, StartReason reason, MiniEventsConfiguration configuration) {
        Instant startedAt = clock.instant();
        ActiveMiniEvent event = new ActiveMiniEvent(definition, startedAt, startedAt.plus(configuration.eventDuration()));
        stateService.activate(event);
        display.show(event);
        announcementService.announceStart(event, reason);
        finishTask = scheduler.runSyncLater(
            () -> finishCurrentEvent(FinishReason.TIME_EXPIRED),
            Math.max(1L, configuration.eventDuration().toSeconds() * TICKS_PER_SECOND)
        );
    }

    private void cancelFinishTask() {
        if (finishTask != null) {
            finishTask.cancel();
            finishTask = null;
        }
    }
}
