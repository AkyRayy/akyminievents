package ru.akydevv.service;

import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import ru.akydevv.config.MiniEventsConfigurationRepository;
import ru.akydevv.config.MiniEventsConfigurationHolder;
import ru.akydevv.config.MiniEventsMessages;
import ru.akydevv.display.ActiveEventDisplay;
import ru.akydevv.scheduler.PluginTaskScheduler;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletionException;
import java.util.logging.Level;

/* made by @akydevv1 */
public final class ConfigurationReloadService {
    private final JavaPlugin plugin;
    private final MiniEventsConfigurationRepository repository;
    private final MiniEventsConfigurationHolder configurationHolder;
    private final AutomaticEventStartService automaticStartService;
    private final ActiveEventDisplay display;
    private final LocalizedMessageService messages;
    private final PluginTaskScheduler scheduler;

    public ConfigurationReloadService(
        JavaPlugin plugin,
        MiniEventsConfigurationRepository repository,
        MiniEventsConfigurationHolder configurationHolder,
        AutomaticEventStartService automaticStartService,
        ActiveEventDisplay display,
        LocalizedMessageService messages,
        PluginTaskScheduler scheduler
    ) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.repository = Objects.requireNonNull(repository, "repository");
        this.configurationHolder = Objects.requireNonNull(configurationHolder, "configurationHolder");
        this.automaticStartService = Objects.requireNonNull(automaticStartService, "automaticStartService");
        this.display = Objects.requireNonNull(display, "display");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
    }

    public void reload(CommandSender sender) {
        Objects.requireNonNull(sender, "sender");
        messages.send(sender, MiniEventsMessages::reloadStarted, Map.of());
        repository.loadAsync().whenComplete((configuration, throwable) -> scheduler.runSync(() -> {
            if (!plugin.isEnabled()) {
                return;
            }

            if (throwable != null) {
                Throwable root = unwrap(throwable);
                plugin.getLogger().log(Level.SEVERE, "Не удалось перезагрузить config.yml", root);
                messages.send(sender, MiniEventsMessages::reloadFailed, Map.of("error", root.getMessage()));
                return;
            }

            configurationHolder.update(configuration);
            automaticStartService.applyConfiguration(configuration);
            display.refresh();
            messages.send(sender, MiniEventsMessages::reloadSuccess, Map.of());
        }));
    }

    private Throwable unwrap(Throwable throwable) {
        if (throwable instanceof CompletionException && throwable.getCause() != null) {
            return throwable.getCause();
        }
        return throwable;
    }
}
