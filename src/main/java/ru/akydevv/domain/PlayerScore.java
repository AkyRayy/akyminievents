package ru.akydevv.domain;

import java.util.Objects;
import java.util.UUID;

/* made by @akydevv1 */
public record PlayerScore(UUID playerId, String playerName, double score) {
    public PlayerScore {
        Objects.requireNonNull(playerId, "playerId");
        playerName = normalizePlayerName(playerName);
        score = Math.max(0.0D, score);
    }

    private static String normalizePlayerName(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            return "Unknown";
        }
        return playerName;
    }

    public PlayerScore withAddedScore(String latestPlayerName, double amount) {
        return new PlayerScore(playerId, latestPlayerName, score + Math.max(0.0D, amount));
    }
}
