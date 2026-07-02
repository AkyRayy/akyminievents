package ru.akydevv.config;

import java.util.List;
import java.util.Objects;

/* made by @akydevv1 */
public record MiniEventsMessages(
    String prefix,
    String noPermission,
    String reloadStarted,
    String reloadSuccess,
    String reloadFailed,
    String unknownSubcommand,
    String invalidEvent,
    String eventAlreadyRunning,
    String eventNotRunning,
    String eventDisabled,
    String notEnoughPlayers,
    String eventStarted,
    String eventStopped,
    String eventFinished,
    String noParticipants,
    String rewardIssued,
    String statusNoEvent,
    String statusActive,
    String leaderboardHeader,
    String leaderboardLine,
    String bossBarTitle,
    List<String> help
) {
    public MiniEventsMessages {
        prefix = fallback(prefix, "&6&lAkyMiniEvents &8» &r");
        noPermission = fallback(noPermission, "&cУ тебя нет прав для этой команды.");
        reloadStarted = fallback(reloadStarted, "&eПерезагружаю конфиг...");
        reloadSuccess = fallback(reloadSuccess, "&aКонфиг успешно перезагружен.");
        reloadFailed = fallback(reloadFailed, "&cНе удалось перезагрузить конфиг: &f%error%");
        unknownSubcommand = fallback(unknownSubcommand, "&cНеизвестная подкоманда.");
        invalidEvent = fallback(invalidEvent, "&cНеизвестный ивент. Доступно: &e%events%&c.");
        eventAlreadyRunning = fallback(eventAlreadyRunning, "&cСейчас уже идет ивент &e%event%&c.");
        eventNotRunning = fallback(eventNotRunning, "&cСейчас нет активного мини-ивента.");
        eventDisabled = fallback(eventDisabled, "&cЭтот мини-ивент выключен в конфиге.");
        notEnoughPlayers = fallback(notEnoughPlayers, "&cНедостаточно игроков: &e%online%&c/&e%required%&c.");
        eventStarted = fallback(eventStarted, "&aСтартовал мини-ивент &e%event%&a!");
        eventStopped = fallback(eventStopped, "&eМини-ивент &6%event% &eостановлен.");
        eventFinished = fallback(eventFinished, "&aМини-ивент &e%event% &aзавершен!");
        noParticipants = fallback(noParticipants, "&eУ мини-ивента нет участников с очками.");
        rewardIssued = fallback(rewardIssued, "&aВыдана награда игроку &e%player%&a.");
        statusNoEvent = fallback(statusNoEvent, "&eСейчас нет активного мини-ивента.");
        statusActive = fallback(statusActive, "&aАктивный ивент: &e%event%&a. Осталось: &e%time%&a.");
        leaderboardHeader = fallback(leaderboardHeader, "&6&lТоп мини-ивента &e%event%&6&l:");
        leaderboardLine = fallback(leaderboardLine, "&e#%place% &f%player% &8— &a%score% &7(%unit%)");
        bossBarTitle = fallback(bossBarTitle, "&6%event% &8| &e%time% &8| &fЛидер: &a%leader% &7(%score%)");
        help = List.copyOf(Objects.requireNonNullElse(help, defaultHelp()));
    }

    private static String fallback(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value;
    }

    private static List<String> defaultHelp() {
        return List.of(
            "&6&lAkyMiniEvents &7— made by @akydevv1",
            "&e/ame status &7— текущий мини-ивент",
            "&e/ame top &7— топ активного мини-ивента",
            "&e/ame start random &7— случайный старт",
            "&e/ame start food_eaten &7— кто съест больше еды",
            "&e/ame start damage_dealt &7— кто нанесет больше урона",
            "&e/ame start damage_received &7— кто получит больше урона",
            "&e/ame start blocks_mined &7— кто сломает больше блоков",
            "&e/ame start mobs_killed &7— кто убьет больше мобов",
            "&e/ame start players_killed &7— кто убьет больше игроков",
            "&e/ame start fish_caught &7— кто поймает больше рыбы",
            "&e/ame start experience_gained &7— кто соберет больше опыта",
            "&e/ame start items_picked_up &7— кто поднимет больше предметов",
            "&e/ame start blocks_placed &7— кто поставит больше блоков",
            "&e/ame start arrows_shot &7— кто выпустит больше стрел",
            "&e/ame start projectiles_thrown &7— кто бросит больше снарядов",
            "&e/ame start animals_bred &7— кто разведет больше животных",
            "&e/ame start items_enchanted &7— кто зачарует больше предметов",
            "&e/ame start buckets_used &7— кто использует больше ведер",
            "&e/ame start entities_sheared &7— кто пострижет больше существ",
            "&e/ame start potions_drunk &7— кто выпьет больше зелий",
            "&e/ame stop &7— остановить активный мини-ивент",
            "&e/ame reload &7— перезагрузить конфиг"
        );
    }
}
