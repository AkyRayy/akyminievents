package ru.akydevv.service;

import org.bukkit.Server;
import ru.akydevv.config.MiniEventsConfigurationHolder;
import ru.akydevv.config.RewardSettings;
import ru.akydevv.config.MiniEventsMessages;
import ru.akydevv.domain.ActiveMiniEvent;
import ru.akydevv.domain.CompletedMiniEvent;
import ru.akydevv.domain.FinishReason;
import ru.akydevv.domain.PlayerScore;
import ru.akydevv.text.ScoreFormatter;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/* made by @akydevv1 */
public final class ConsoleCommandRewardService implements MiniEventRewardService {
    private final Server server;
    private final MiniEventsConfigurationHolder configurationHolder;
    private final LocalizedMessageService messages;
    private final ScoreFormatter scoreFormatter;

    public ConsoleCommandRewardService(
        Server server,
        MiniEventsConfigurationHolder configurationHolder,
        LocalizedMessageService messages,
        ScoreFormatter scoreFormatter
    ) {
        this.server = Objects.requireNonNull(server, "server");
        this.configurationHolder = Objects.requireNonNull(configurationHolder, "configurationHolder");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.scoreFormatter = Objects.requireNonNull(scoreFormatter, "scoreFormatter");
    }

    @Override
    public void rewardWinners(CompletedMiniEvent completedEvent) {
        if (completedEvent.finishReason() != FinishReason.TIME_EXPIRED) {
            return;
        }

        RewardSettings rewardSettings = configurationHolder.current().rewardSettings();
        if (!rewardSettings.enabled() || rewardSettings.commandsByPlace().isEmpty()) {
            return;
        }

        ActiveMiniEvent event = completedEvent.event();
        List<PlayerScore> leaderboard = completedEvent.leaderboard();
        int limit = Math.min(leaderboard.size(), rewardSettings.highestRewardedPlace());
        for (int index = 0; index < limit; index++) {
            int place = index + 1;
            PlayerScore score = leaderboard.get(index);
            List<String> commands = rewardSettings.commandsByPlace().getOrDefault(place, List.of());
            if (commands.isEmpty()) {
                continue;
            }

            for (String command : commands) {
                server.dispatchCommand(server.getConsoleSender(), replacePlaceholders(command, event, score, place));
            }
            messages.broadcast(MiniEventsMessages::rewardIssued, Map.of(
                "place", Integer.toString(place),
                "player", score.playerName(),
                "score", scoreFormatter.score(event.definition().type(), score.score()),
                "event", event.definition().displayName()
            ));
        }
    }

    private String replacePlaceholders(String command, ActiveMiniEvent event, PlayerScore score, int place) {
        return command
            .replace("%player%", score.playerName())
            .replace("%place%", Integer.toString(place))
            .replace("%event%", event.definition().displayName())
            .replace("%score%", scoreFormatter.score(event.definition().type(), score.score()));
    }
}
