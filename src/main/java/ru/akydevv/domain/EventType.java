package ru.akydevv.domain;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

/* made by @akydevv1 */
public enum EventType {
    FOOD_EATEN("food_eaten", "Обжора", "съедено еды", true),
    DAMAGE_DEALT("damage_dealt", "Берсерк", "нанесено урона", false),
    DAMAGE_RECEIVED("damage_received", "Танк", "получено урона", false),
    BLOCKS_MINED("blocks_mined", "Шахтер", "сломано блоков", true),
    MOBS_KILLED("mobs_killed", "Охотник", "убито мобов", true),
    PLAYERS_KILLED("players_killed", "Дуэлянт", "убито игроков", true),
    FISH_CAUGHT("fish_caught", "Рыбак", "поймано рыбы", true),
    EXPERIENCE_GAINED("experience_gained", "Опытный", "получено опыта", true),
    ITEMS_PICKED_UP("items_picked_up", "Пылесос", "поднято предметов", true),
    BLOCKS_PLACED("blocks_placed", "Строитель", "поставлено блоков", true),
    ARROWS_SHOT("arrows_shot", "Лучник", "выпущено стрел", true),
    PROJECTILES_THROWN("projectiles_thrown", "Метатель", "брошено снарядов", true),
    ANIMALS_BRED("animals_bred", "Животновод", "разведено животных", true),
    ITEMS_ENCHANTED("items_enchanted", "Чародей", "зачаровано предметов", true),
    BUCKETS_USED("buckets_used", "Водолей", "использовано ведер", true),
    ENTITIES_SHEARED("entities_sheared", "Парикмахер", "пострижено существ", true),
    POTIONS_DRUNK("potions_drunk", "Алхимик", "выпито зелий", true);

    private final String id;
    private final String defaultDisplayName;
    private final String defaultScoreUnit;
    private final boolean wholeNumberScore;

    EventType(String id, String defaultDisplayName, String defaultScoreUnit, boolean wholeNumberScore) {
        this.id = id;
        this.defaultDisplayName = defaultDisplayName;
        this.defaultScoreUnit = defaultScoreUnit;
        this.wholeNumberScore = wholeNumberScore;
    }

    public String id() {
        return id;
    }

    public String defaultDisplayName() {
        return defaultDisplayName;
    }

    public String defaultScoreUnit() {
        return defaultScoreUnit;
    }

    public boolean wholeNumberScore() {
        return wholeNumberScore;
    }

    public static Optional<EventType> fromId(String rawId) {
        if (rawId == null || rawId.isBlank()) {
            return Optional.empty();
        }

        String normalized = rawId.trim().toLowerCase(Locale.ROOT);
        return Arrays.stream(values())
            .filter(type -> type.id.equals(normalized))
            .findFirst();
    }

    public static String availableIds() {
        return Arrays.stream(values())
            .map(EventType::id)
            .collect(Collectors.joining(", "));
    }
}
