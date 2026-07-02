package ru.akydevv.service;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import ru.akydevv.config.MiniEventsConfigurationHolder;
import ru.akydevv.config.MiniEventsMessages;
import ru.akydevv.text.LegacyText;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/* made by @akydevv1 */
public final class LocalizedMessageService {
    private final MiniEventsConfigurationHolder configurationHolder;
    private final LegacyText legacyText;

    public LocalizedMessageService(MiniEventsConfigurationHolder configurationHolder, LegacyText legacyText) {
        this.configurationHolder = Objects.requireNonNull(configurationHolder, "configurationHolder");
        this.legacyText = Objects.requireNonNull(legacyText, "legacyText");
    }

    public void send(CommandSender sender, Function<MiniEventsMessages, String> message, Map<String, String> placeholders) {
        MiniEventsMessages messages = configurationHolder.current().messages();
        sender.sendMessage(legacyText.render(messages.prefix() + message.apply(messages), placeholders));
    }

    public void sendLines(CommandSender sender, Function<MiniEventsMessages, List<String>> lines, Map<String, String> placeholders) {
        MiniEventsMessages messages = configurationHolder.current().messages();
        for (String line : lines.apply(messages)) {
            sender.sendMessage(legacyText.render(line, placeholders));
        }
    }

    public void sendRaw(CommandSender sender, String rawMessage, Map<String, String> placeholders) {
        sender.sendMessage(legacyText.render(rawMessage, placeholders));
    }

    public void broadcast(Function<MiniEventsMessages, String> message, Map<String, String> placeholders) {
        MiniEventsMessages messages = configurationHolder.current().messages();
        Bukkit.broadcastMessage(legacyText.render(messages.prefix() + message.apply(messages), placeholders));
    }
}
