package ru.akydevv.config;

import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import ru.akydevv.domain.EventType;
import ru.akydevv.domain.MiniEventDefinition;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/* made by @akydevv1 */
public final class YamlMiniEventsConfigurationRepository implements MiniEventsConfigurationRepository {
    private static final String CONFIG_RESOURCE = "config.yml";

    private final JavaPlugin plugin;
    private final Executor ioExecutor;

    public YamlMiniEventsConfigurationRepository(JavaPlugin plugin, Executor ioExecutor) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.ioExecutor = Objects.requireNonNull(ioExecutor, "ioExecutor");
    }

    @Override
    public CompletableFuture<MiniEventsConfiguration> loadAsync() {
        return CompletableFuture.supplyAsync(this::load, ioExecutor);
    }

    private MiniEventsConfiguration load() {
        try {
            Path configPath = plugin.getDataFolder().toPath().resolve(CONFIG_RESOURCE);
            copyDefaultConfigIfMissing(configPath);
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(configPath.toFile());
            return parseConfiguration(yaml);
        } catch (IOException exception) {
            throw new IllegalStateException("Ошибка чтения config.yml", exception);
        }
    }

    private void copyDefaultConfigIfMissing(Path configPath) throws IOException {
        if (Files.exists(configPath)) {
            return;
        }

        Files.createDirectories(configPath.getParent());
        try (InputStream inputStream = plugin.getResource(CONFIG_RESOURCE)) {
            if (inputStream == null) {
                throw new IOException("Ресурс " + CONFIG_RESOURCE + " не найден внутри jar");
            }
            Files.copy(inputStream, configPath, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private MiniEventsConfiguration parseConfiguration(YamlConfiguration yaml) {
        Duration eventDuration = Duration.ofSeconds(Math.max(10, yaml.getLong("settings.duration-seconds", 180L)));
        int minimalOnlinePlayers = Math.max(0, yaml.getInt("settings.minimal-online-players", 2));
        AutomaticStartSettings automaticStartSettings = parseAutomaticStartSettings(yaml);
        BossBarSettings bossBarSettings = parseBossBarSettings(yaml);
        RewardSettings rewardSettings = parseRewardSettings(yaml);
        MiniEventsMessages messages = parseMessages(yaml);
        Map<EventType, MiniEventDefinition> definitions = parseEventDefinitions(yaml);
        Set<EventType> enabledTypes = parseEnabledEventTypes(yaml.getStringList("settings.enabled-events"));

        return new MiniEventsConfiguration(
            eventDuration,
            minimalOnlinePlayers,
            automaticStartSettings,
            bossBarSettings,
            rewardSettings,
            messages,
            definitions,
            enabledTypes
        );
    }

    private AutomaticStartSettings parseAutomaticStartSettings(YamlConfiguration yaml) {
        boolean enabled = yaml.getBoolean("automatic-start.enabled", true);
        Duration initialDelay = Duration.ofMinutes(Math.max(0L, yaml.getLong("automatic-start.initial-delay-minutes", 5L)));
        Duration interval = Duration.ofMinutes(Math.max(1L, yaml.getLong("automatic-start.interval-minutes", 30L)));
        return new AutomaticStartSettings(enabled, initialDelay, interval);
    }

    private BossBarSettings parseBossBarSettings(YamlConfiguration yaml) {
        boolean enabled = yaml.getBoolean("boss-bar.enabled", true);
        BarColor color = enumValue(BarColor.class, yaml.getString("boss-bar.color", "YELLOW"), BarColor.YELLOW);
        BarStyle style = enumValue(BarStyle.class, yaml.getString("boss-bar.style", "SOLID"), BarStyle.SOLID);
        return new BossBarSettings(enabled, color, style);
    }

    private RewardSettings parseRewardSettings(YamlConfiguration yaml) {
        boolean enabled = yaml.getBoolean("rewards.enabled", true);
        Map<Integer, List<String>> commandsByPlace = new LinkedHashMap<>();
        ConfigurationSection commandSection = yaml.getConfigurationSection("rewards.commands");
        if (commandSection != null) {
            for (String key : commandSection.getKeys(false)) {
                try {
                    int place = Integer.parseInt(key);
                    commandsByPlace.put(place, commandSection.getStringList(key));
                } catch (NumberFormatException ignored) {
                    plugin.getLogger().warning("Пропущена награда rewards.commands." + key + ": место должно быть числом");
                }
            }
        }
        return new RewardSettings(enabled, commandsByPlace);
    }

    private MiniEventsMessages parseMessages(YamlConfiguration yaml) {
        return new MiniEventsMessages(
            yaml.getString("messages.prefix"),
            yaml.getString("messages.no-permission"),
            yaml.getString("messages.reload-started"),
            yaml.getString("messages.reload-success"),
            yaml.getString("messages.reload-failed"),
            yaml.getString("messages.unknown-subcommand"),
            yaml.getString("messages.invalid-event"),
            yaml.getString("messages.event-already-running"),
            yaml.getString("messages.event-not-running"),
            yaml.getString("messages.event-disabled"),
            yaml.getString("messages.not-enough-players"),
            yaml.getString("messages.event-started"),
            yaml.getString("messages.event-stopped"),
            yaml.getString("messages.event-finished"),
            yaml.getString("messages.no-participants"),
            yaml.getString("messages.reward-issued"),
            yaml.getString("messages.status-no-event"),
            yaml.getString("messages.status-active"),
            yaml.getString("messages.leaderboard-header"),
            yaml.getString("messages.leaderboard-line"),
            yaml.getString("messages.boss-bar-title"),
            yaml.getStringList("messages.help")
        );
    }

    private Map<EventType, MiniEventDefinition> parseEventDefinitions(YamlConfiguration yaml) {
        Map<EventType, MiniEventDefinition> definitions = new EnumMap<>(EventType.class);
        for (EventType type : EventType.values()) {
            String basePath = "events." + type.id();
            String displayName = yaml.getString(basePath + ".display-name", type.defaultDisplayName());
            String scoreUnit = yaml.getString(basePath + ".score-unit", type.defaultScoreUnit());
            definitions.put(type, new MiniEventDefinition(type, displayName, scoreUnit));
        }
        return definitions;
    }

    private Set<EventType> parseEnabledEventTypes(List<String> rawTypes) {
        if (rawTypes == null || rawTypes.isEmpty()) {
            return EnumSet.allOf(EventType.class);
        }

        EnumSet<EventType> enabledTypes = EnumSet.noneOf(EventType.class);
        for (String rawType : rawTypes) {
            if (rawType == null) {
                continue;
            }

            String normalizedType = rawType.trim().toLowerCase(Locale.ROOT);
            if (normalizedType.equals("all") || normalizedType.equals("*")) {
                return EnumSet.allOf(EventType.class);
            }

            EventType.fromId(rawType).ifPresentOrElse(
                enabledTypes::add,
                () -> plugin.getLogger().warning("Неизвестный тип мини-ивента в config.yml: " + rawType)
            );
        }
        return enabledTypes.isEmpty() ? EnumSet.allOf(EventType.class) : enabledTypes;
    }

    private <T extends Enum<T>> T enumValue(Class<T> enumType, String rawValue, T fallback) {
        if (rawValue == null || rawValue.isBlank()) {
            return fallback;
        }

        try {
            return Enum.valueOf(enumType, rawValue.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            plugin.getLogger().warning("Некорректное значение " + rawValue + " для " + enumType.getSimpleName() + ", использую " + fallback.name());
            return fallback;
        }
    }
}
