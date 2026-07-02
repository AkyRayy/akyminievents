package ru.akydevv.domain;

import org.bukkit.entity.Player;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/* made by @akydevv1 */
public final class ActiveMiniEvent {
    private final MiniEventDefinition definition;
    private final Instant startedAt;
    private final Instant endsAt;
    private final Map<UUID, PlayerScore> scoresByPlayerId;

    public ActiveMiniEvent(MiniEventDefinition definition, Instant startedAt, Instant endsAt) {
        this.definition = Objects.requireNonNull(definition, "definition");
        this.startedAt = Objects.requireNonNull(startedAt, "startedAt");
        this.endsAt = Objects.requireNonNull(endsAt, "endsAt");
        this.scoresByPlayerId = new HashMap<>();
    }

    public MiniEventDefinition definition() {
        return definition;
    }

    public Instant startedAt() {
        return startedAt;
    }

    public Instant endsAt() {
        return endsAt;
    }

    public Duration duration() {
        return Duration.between(startedAt, endsAt);
    }

    public Duration remainingTime(Instant now) {
        if (!now.isBefore(endsAt)) {
            return Duration.ZERO;
        }
        return Duration.between(now, endsAt);
    }

    public int participantCount() {
        return scoresByPlayerId.size();
    }

    public void addScore(Player player, double amount) {
        if (amount <= 0.0D) {
            return;
        }

        UUID playerId = player.getUniqueId();
        PlayerScore current = scoresByPlayerId.get(playerId);
        if (current == null) {
            scoresByPlayerId.put(playerId, new PlayerScore(playerId, player.getName(), amount));
            return;
        }

        scoresByPlayerId.put(playerId, current.withAddedScore(player.getName(), amount));
    }

    public Optional<PlayerScore> leader() {
        return leaderboard().stream().findFirst();
    }

    public List<PlayerScore> leaderboard() {
        List<PlayerScore> scores = new ArrayList<>(scoresByPlayerId.values());
        scores.sort(Comparator
            .comparingDouble(PlayerScore::score).reversed()
            .thenComparing(PlayerScore::playerName, String.CASE_INSENSITIVE_ORDER));
        return List.copyOf(scores);
    }
}
