package ru.akydevv.display;

import org.bukkit.Bukkit;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import ru.akydevv.config.BossBarSettings;
import ru.akydevv.config.MiniEventsConfigurationHolder;
import ru.akydevv.config.MiniEventsMessages;
import ru.akydevv.domain.ActiveMiniEvent;
import ru.akydevv.domain.PlayerScore;
import ru.akydevv.scheduler.PluginTaskScheduler;
import ru.akydevv.scheduler.ScheduledPluginTask;
import ru.akydevv.service.ActiveEventStateService;
import ru.akydevv.text.LegacyText;
import ru.akydevv.text.ScoreFormatter;

import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/* made by @akydevv1 */
public final class BossBarActiveEventDisplay implements ActiveEventDisplay {
    private static final java.util.UUID EMPTY_LEADER_ID = new java.util.UUID(0L, 0L);

    private final MiniEventsConfigurationHolder configurationHolder;
    private final ActiveEventStateService stateService;
    private final PluginTaskScheduler scheduler;
    private final LegacyText legacyText;
    private final ScoreFormatter scoreFormatter;
    private final Clock clock;

    private BossBar bossBar;
    private ScheduledPluginTask refreshTask;

    public BossBarActiveEventDisplay(
        MiniEventsConfigurationHolder configurationHolder,
        ActiveEventStateService stateService,
        PluginTaskScheduler scheduler,
        LegacyText legacyText,
        ScoreFormatter scoreFormatter,
        Clock clock
    ) {
        this.configurationHolder = Objects.requireNonNull(configurationHolder, "configurationHolder");
        this.stateService = Objects.requireNonNull(stateService, "stateService");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.legacyText = Objects.requireNonNull(legacyText, "legacyText");
        this.scoreFormatter = Objects.requireNonNull(scoreFormatter, "scoreFormatter");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public void show(ActiveMiniEvent event) {
        Objects.requireNonNull(event, "event");
        hide();

        BossBarSettings settings = configurationHolder.current().bossBarSettings();
        if (!settings.enabled()) {
            return;
        }

        bossBar = Bukkit.createBossBar("", settings.color(), settings.style());
        for (Player player : Bukkit.getOnlinePlayers()) {
            bossBar.addPlayer(player);
        }
        bossBar.setVisible(true);
        refresh();
        refreshTask = scheduler.runSyncTimer(this::refresh, 20L, 20L);
    }

    @Override
    public void refresh() {
        BossBar currentBossBar = bossBar;
        if (currentBossBar == null) {
            return;
        }

        Optional<ActiveMiniEvent> optionalEvent = stateService.activeEvent();
        if (optionalEvent.isEmpty()) {
            hide();
            return;
        }

        ActiveMiniEvent event = optionalEvent.get();
        Duration remainingTime = event.remainingTime(clock.instant());
        currentBossBar.setTitle(title(event, remainingTime));
        currentBossBar.setProgress(progress(event, remainingTime));
    }

    @Override
    public void hide() {
        if (refreshTask != null) {
            refreshTask.cancel();
            refreshTask = null;
        }

        if (bossBar != null) {
            bossBar.removeAll();
            bossBar.setVisible(false);
            bossBar = null;
        }
    }

    @Override
    public void addViewer(Player player) {
        if (bossBar != null && configurationHolder.current().bossBarSettings().enabled()) {
            bossBar.addPlayer(player);
        }
    }

    @Override
    public void removeViewer(Player player) {
        if (bossBar != null) {
            bossBar.removePlayer(player);
        }
    }

    private String title(ActiveMiniEvent event, Duration remainingTime) {
        PlayerScore leader = event.leader().orElse(new PlayerScore(EMPTY_LEADER_ID, "нет", 0.0D));
        MiniEventsMessages messages = configurationHolder.current().messages();
        return legacyText.render(messages.bossBarTitle(), Map.of(
            "event", event.definition().displayName(),
            "time", scoreFormatter.duration(remainingTime),
            "leader", leader.playerName(),
            "score", scoreFormatter.score(event.definition().type(), leader.score()),
            "unit", event.definition().scoreUnit()
        ));
    }

    private double progress(ActiveMiniEvent event, Duration remainingTime) {
        long totalMillis = Math.max(1L, event.duration().toMillis());
        double rawProgress = (double) remainingTime.toMillis() / (double) totalMillis;
        return Math.max(0.0D, Math.min(1.0D, rawProgress));
    }
}
