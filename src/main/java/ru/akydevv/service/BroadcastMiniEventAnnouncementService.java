package ru.akydevv.service;

import ru.akydevv.domain.ActiveMiniEvent;
import ru.akydevv.domain.CompletedMiniEvent;
import ru.akydevv.domain.FinishReason;
import ru.akydevv.domain.PlayerScore;
import ru.akydevv.domain.StartReason;
import ru.akydevv.config.MiniEventsMessages;
import ru.akydevv.text.ScoreFormatter;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/* made by @akydevv1 */
public final class BroadcastMiniEventAnnouncementService implements MiniEventAnnouncementService {
    private final LocalizedMessageService messages;
    private final ScoreFormatter scoreFormatter;
    private final Clock clock;

    public BroadcastMiniEventAnnouncementService(LocalizedMessageService messages, ScoreFormatter scoreFormatter, Clock clock) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.scoreFormatter = Objects.requireNonNull(scoreFormatter, "scoreFormatter");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public void announceStart(ActiveMiniEvent event, StartReason reason) {
        messages.broadcast(MiniEventsMessages::eventStarted, Map.of(
            "event", event.definition().displayName(),
            "time", scoreFormatter.duration(event.remainingTime(clock.instant()))
        ));
    }

    @Override
    public void announceFinish(CompletedMiniEvent completedEvent) {
        ActiveMiniEvent event = completedEvent.event();
        if (completedEvent.finishReason() == FinishReason.ADMIN_STOP) {
            messages.broadcast(MiniEventsMessages::eventStopped, Map.of("event", event.definition().displayName()));
            return;
        }

        if (completedEvent.finishReason() == FinishReason.PLUGIN_DISABLE) {
            return;
        }

        messages.broadcast(MiniEventsMessages::eventFinished, Map.of("event", event.definition().displayName()));
        List<PlayerScore> leaderboard = completedEvent.leaderboard();
        if (leaderboard.isEmpty()) {
            messages.broadcast(MiniEventsMessages::noParticipants, Map.of());
            return;
        }

        messages.broadcast(MiniEventsMessages::leaderboardHeader, Map.of("event", event.definition().displayName()));
        int limit = Math.min(leaderboard.size(), 5);
        for (int index = 0; index < limit; index++) {
            PlayerScore score = leaderboard.get(index);
            messages.broadcast(MiniEventsMessages::leaderboardLine, Map.of(
                "place", Integer.toString(index + 1),
                "player", score.playerName(),
                "score", scoreFormatter.score(event.definition().type(), score.score()),
                "unit", event.definition().scoreUnit()
            ));
        }
    }
}
