package ru.akydevv.domain;

import java.util.List;
import java.util.Objects;

/* made by @akydevv1 */
public record CompletedMiniEvent(ActiveMiniEvent event, FinishReason finishReason, List<PlayerScore> leaderboard) {
    public CompletedMiniEvent {
        Objects.requireNonNull(event, "event");
        Objects.requireNonNull(finishReason, "finishReason");
        leaderboard = List.copyOf(Objects.requireNonNull(leaderboard, "leaderboard"));
    }
}
