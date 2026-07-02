package ru.akydevv.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import ru.akydevv.config.MiniEventsConfigurationHolder;
import ru.akydevv.config.MiniEventsMessages;
import ru.akydevv.domain.ActiveMiniEvent;
import ru.akydevv.domain.EventStartResult;
import ru.akydevv.domain.EventType;
import ru.akydevv.domain.FinishReason;
import ru.akydevv.domain.PlayerScore;
import ru.akydevv.domain.StartReason;
import ru.akydevv.service.ActiveEventStateService;
import ru.akydevv.service.ConfigurationReloadService;
import ru.akydevv.service.LocalizedMessageService;
import ru.akydevv.service.MiniEventLifecycleService;
import ru.akydevv.service.OnlinePlayerCounter;
import ru.akydevv.text.ScoreFormatter;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/* made by @akydevv1 */
public final class AkyMiniEventsCommand implements CommandExecutor, TabCompleter {
    private static final String USE_PERMISSION = "akyminievents.use";
    private static final String ADMIN_PERMISSION = "akyminievents.admin";

    private final MiniEventLifecycleService lifecycleService;
    private final ActiveEventStateService stateService;
    private final ConfigurationReloadService reloadService;
    private final MiniEventsConfigurationHolder configurationHolder;
    private final OnlinePlayerCounter onlinePlayerCounter;
    private final LocalizedMessageService messages;
    private final ScoreFormatter scoreFormatter;
    private final Clock clock;

    public AkyMiniEventsCommand(
        MiniEventLifecycleService lifecycleService,
        ActiveEventStateService stateService,
        ConfigurationReloadService reloadService,
        MiniEventsConfigurationHolder configurationHolder,
        OnlinePlayerCounter onlinePlayerCounter,
        LocalizedMessageService messages,
        ScoreFormatter scoreFormatter,
        Clock clock
    ) {
        this.lifecycleService = Objects.requireNonNull(lifecycleService, "lifecycleService");
        this.stateService = Objects.requireNonNull(stateService, "stateService");
        this.reloadService = Objects.requireNonNull(reloadService, "reloadService");
        this.configurationHolder = Objects.requireNonNull(configurationHolder, "configurationHolder");
        this.onlinePlayerCounter = Objects.requireNonNull(onlinePlayerCounter, "onlinePlayerCounter");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.scoreFormatter = Objects.requireNonNull(scoreFormatter, "scoreFormatter");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || equalsIgnoreCase(args[0], "help")) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase(Locale.ROOT);
        switch (subCommand) {
            case "status" -> handleStatus(sender);
            case "top", "leaderboard" -> handleLeaderboard(sender);
            case "start" -> handleStart(sender, args);
            case "stop" -> handleStop(sender);
            case "reload" -> handleReload(sender);
            default -> messages.send(sender, MiniEventsMessages::unknownSubcommand, Map.of());
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> options = new ArrayList<>(List.of("help", "status", "top"));
            if (sender.hasPermission(ADMIN_PERMISSION)) {
                options.addAll(List.of("start", "stop", "reload"));
            }
            return startsWith(options, args[0]);
        }

        if (args.length == 2 && equalsIgnoreCase(args[0], "start") && sender.hasPermission(ADMIN_PERMISSION)) {
            List<String> options = new ArrayList<>();
            options.add("random");
            options.addAll(Arrays.stream(EventType.values()).map(EventType::id).toList());
            return startsWith(options, args[1]);
        }

        return List.of();
    }

    private void sendHelp(CommandSender sender) {
        messages.sendLines(sender, MiniEventsMessages::help, Map.of());
    }

    private void handleStatus(CommandSender sender) {
        if (!hasPermission(sender, USE_PERMISSION)) {
            return;
        }

        Optional<ActiveMiniEvent> activeEvent = stateService.activeEvent();
        if (activeEvent.isEmpty()) {
            messages.send(sender, MiniEventsMessages::statusNoEvent, Map.of());
            return;
        }

        ActiveMiniEvent event = activeEvent.get();
        messages.send(sender, MiniEventsMessages::statusActive, Map.of(
            "event", event.definition().displayName(),
            "time", scoreFormatter.duration(event.remainingTime(clock.instant())),
            "participants", Integer.toString(event.participantCount())
        ));
    }

    private void handleLeaderboard(CommandSender sender) {
        if (!hasPermission(sender, USE_PERMISSION)) {
            return;
        }

        Optional<ActiveMiniEvent> activeEvent = stateService.activeEvent();
        if (activeEvent.isEmpty()) {
            messages.send(sender, MiniEventsMessages::eventNotRunning, Map.of());
            return;
        }

        ActiveMiniEvent event = activeEvent.get();
        List<PlayerScore> leaderboard = event.leaderboard();
        if (leaderboard.isEmpty()) {
            messages.send(sender, MiniEventsMessages::noParticipants, Map.of());
            return;
        }

        messages.sendRaw(sender, configurationHolder.current().messages().leaderboardHeader(), Map.of("event", event.definition().displayName()));
        int limit = Math.min(10, leaderboard.size());
        for (int index = 0; index < limit; index++) {
            PlayerScore score = leaderboard.get(index);
            messages.sendRaw(sender, configurationHolder.current().messages().leaderboardLine(), Map.of(
                "place", Integer.toString(index + 1),
                "player", score.playerName(),
                "score", scoreFormatter.score(event.definition().type(), score.score()),
                "unit", event.definition().scoreUnit()
            ));
        }
    }

    private void handleStart(CommandSender sender, String[] args) {
        if (!hasPermission(sender, ADMIN_PERMISSION)) {
            return;
        }

        if (args.length < 2) {
            messages.send(sender, MiniEventsMessages::invalidEvent, Map.of("events", "random, " + EventType.availableIds()));
            return;
        }

        EventStartResult result;
        if (equalsIgnoreCase(args[1], "random")) {
            result = lifecycleService.startRandomEvent(StartReason.MANUAL);
        } else {
            Optional<EventType> type = EventType.fromId(args[1]);
            if (type.isEmpty()) {
                messages.send(sender, MiniEventsMessages::invalidEvent, Map.of("events", "random, " + EventType.availableIds()));
                return;
            }
            result = lifecycleService.startEvent(type.get(), StartReason.MANUAL);
        }

        sendStartResult(sender, result);
    }

    private void handleStop(CommandSender sender) {
        if (!hasPermission(sender, ADMIN_PERMISSION)) {
            return;
        }

        boolean stopped = lifecycleService.finishCurrentEvent(FinishReason.ADMIN_STOP);
        if (!stopped) {
            messages.send(sender, MiniEventsMessages::eventNotRunning, Map.of());
        }
    }

    private void handleReload(CommandSender sender) {
        if (!hasPermission(sender, ADMIN_PERMISSION)) {
            return;
        }
        reloadService.reload(sender);
    }

    private void sendStartResult(CommandSender sender, EventStartResult result) {
        switch (result) {
            case STARTED -> {
            }
            case ALREADY_RUNNING -> stateService.activeEvent().ifPresentOrElse(
                event -> messages.send(sender, MiniEventsMessages::eventAlreadyRunning, Map.of("event", event.definition().displayName())),
                () -> messages.send(sender, MiniEventsMessages::eventAlreadyRunning, Map.of("event", "неизвестный"))
            );
            case DISABLED_EVENT -> messages.send(sender, MiniEventsMessages::eventDisabled, Map.of());
            case NO_ENABLED_EVENTS -> messages.send(sender, MiniEventsMessages::invalidEvent, Map.of("events", EventType.availableIds()));
            case NOT_ENOUGH_PLAYERS -> messages.send(sender, MiniEventsMessages::notEnoughPlayers, Map.of(
                "required", Integer.toString(configurationHolder.current().minimalOnlinePlayers()),
                "online", Integer.toString(onlinePlayerCounter.onlinePlayers())
            ));
        }
    }

    private boolean hasPermission(CommandSender sender, String permission) {
        if (sender.hasPermission(permission)) {
            return true;
        }
        messages.send(sender, MiniEventsMessages::noPermission, Map.of());
        return false;
    }

    private List<String> startsWith(List<String> options, String rawPrefix) {
        String prefix = rawPrefix.toLowerCase(Locale.ROOT);
        return options.stream()
            .filter(option -> option.toLowerCase(Locale.ROOT).startsWith(prefix))
            .collect(Collectors.toList());
    }

    private boolean equalsIgnoreCase(String first, String second) {
        return first.equalsIgnoreCase(second);
    }
}
