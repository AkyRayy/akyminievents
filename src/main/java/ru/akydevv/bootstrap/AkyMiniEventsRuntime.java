package ru.akydevv.bootstrap;

import org.bukkit.command.PluginCommand;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;
import ru.akydevv.command.AkyMiniEventsCommand;
import ru.akydevv.config.MiniEventsConfiguration;
import ru.akydevv.config.MiniEventsConfigurationHolder;
import ru.akydevv.config.MiniEventsConfigurationRepository;
import ru.akydevv.display.ActiveEventDisplay;
import ru.akydevv.display.BossBarActiveEventDisplay;
import ru.akydevv.display.BossBarConnectionListener;
import ru.akydevv.listener.AnimalBreedListener;
import ru.akydevv.listener.ArrowShotListener;
import ru.akydevv.listener.BlockMiningListener;
import ru.akydevv.listener.BlockPlacementListener;
import ru.akydevv.listener.BucketUseListener;
import ru.akydevv.listener.DamageDealtListener;
import ru.akydevv.listener.DamageReceivedListener;
import ru.akydevv.listener.EntityShearListener;
import ru.akydevv.listener.ExperienceGainListener;
import ru.akydevv.listener.FishCatchListener;
import ru.akydevv.listener.FoodConsumptionListener;
import ru.akydevv.listener.ItemEnchantListener;
import ru.akydevv.listener.ItemPickupListener;
import ru.akydevv.listener.MobKillListener;
import ru.akydevv.listener.PlayerKillListener;
import ru.akydevv.listener.PotionDrinkListener;
import ru.akydevv.listener.ProjectileThrowListener;
import ru.akydevv.scheduler.PluginTaskScheduler;
import ru.akydevv.service.ActiveEventStateService;
import ru.akydevv.service.AutomaticEventStartService;
import ru.akydevv.service.BroadcastMiniEventAnnouncementService;
import ru.akydevv.service.BukkitOnlinePlayerCounter;
import ru.akydevv.service.ConfigurationReloadService;
import ru.akydevv.service.ConsoleCommandRewardService;
import ru.akydevv.service.DefaultActiveEventStateService;
import ru.akydevv.service.DefaultMiniEventLifecycleService;
import ru.akydevv.service.LocalizedMessageService;
import ru.akydevv.service.MiniEventAnnouncementService;
import ru.akydevv.service.MiniEventLifecycleService;
import ru.akydevv.service.MiniEventRewardService;
import ru.akydevv.service.OnlinePlayerCounter;
import ru.akydevv.service.RandomMiniEventSelector;
import ru.akydevv.text.LegacyText;
import ru.akydevv.text.ScoreFormatter;

import java.time.Clock;
import java.util.Objects;

/* made by @akydevv1 */
public final class AkyMiniEventsRuntime {
    private static final String COMMAND_NAME = "akyminievents";

    private final JavaPlugin plugin;
    private final MiniEventsConfigurationRepository configurationRepository;
    private final PluginTaskScheduler scheduler;
    private final MiniEventsConfigurationHolder configurationHolder;
    private final ActiveEventStateService stateService;
    private final ActiveEventDisplay display;
    private final MiniEventLifecycleService lifecycleService;
    private final AutomaticEventStartService automaticStartService;
    private final LocalizedMessageService messages;
    private final ScoreFormatter scoreFormatter;
    private final OnlinePlayerCounter onlinePlayerCounter;
    private final Clock clock;

    public AkyMiniEventsRuntime(
        JavaPlugin plugin,
        MiniEventsConfiguration initialConfiguration,
        MiniEventsConfigurationRepository configurationRepository,
        PluginTaskScheduler scheduler
    ) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.configurationRepository = Objects.requireNonNull(configurationRepository, "configurationRepository");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.clock = Clock.systemDefaultZone();
        this.configurationHolder = new MiniEventsConfigurationHolder(Objects.requireNonNull(initialConfiguration, "initialConfiguration"));
        this.stateService = new DefaultActiveEventStateService();
        this.scoreFormatter = new ScoreFormatter();
        this.onlinePlayerCounter = new BukkitOnlinePlayerCounter(plugin.getServer());

        LegacyText legacyText = new LegacyText();
        this.messages = new LocalizedMessageService(configurationHolder, legacyText);
        this.display = new BossBarActiveEventDisplay(configurationHolder, stateService, scheduler, legacyText, scoreFormatter, clock);

        RandomMiniEventSelector randomSelector = new RandomMiniEventSelector(configurationHolder);
        MiniEventAnnouncementService announcementService = new BroadcastMiniEventAnnouncementService(messages, scoreFormatter, clock);
        MiniEventRewardService rewardService = new ConsoleCommandRewardService(plugin.getServer(), configurationHolder, messages, scoreFormatter);
        this.lifecycleService = new DefaultMiniEventLifecycleService(
            configurationHolder,
            stateService,
            randomSelector,
            onlinePlayerCounter,
            scheduler,
            announcementService,
            rewardService,
            display,
            clock
        );
        this.automaticStartService = new AutomaticEventStartService(lifecycleService, scheduler);
    }

    public void enable() {
        registerListeners();
        registerCommand();
        automaticStartService.applyConfiguration(configurationHolder.current());
    }

    public void disable() {
        automaticStartService.stop();
        lifecycleService.shutdown();
        display.hide();
        HandlerList.unregisterAll(plugin);
    }

    private void registerListeners() {
        plugin.getServer().getPluginManager().registerEvents(new FoodConsumptionListener(stateService), plugin);
        plugin.getServer().getPluginManager().registerEvents(new DamageDealtListener(stateService), plugin);
        plugin.getServer().getPluginManager().registerEvents(new DamageReceivedListener(stateService), plugin);
        plugin.getServer().getPluginManager().registerEvents(new BlockMiningListener(stateService), plugin);
        plugin.getServer().getPluginManager().registerEvents(new MobKillListener(stateService), plugin);
        plugin.getServer().getPluginManager().registerEvents(new PlayerKillListener(stateService), plugin);
        plugin.getServer().getPluginManager().registerEvents(new FishCatchListener(stateService), plugin);
        plugin.getServer().getPluginManager().registerEvents(new ExperienceGainListener(stateService), plugin);
        plugin.getServer().getPluginManager().registerEvents(new ItemPickupListener(stateService), plugin);
        plugin.getServer().getPluginManager().registerEvents(new BlockPlacementListener(stateService), plugin);
        plugin.getServer().getPluginManager().registerEvents(new ArrowShotListener(stateService), plugin);
        plugin.getServer().getPluginManager().registerEvents(new ProjectileThrowListener(stateService), plugin);
        plugin.getServer().getPluginManager().registerEvents(new AnimalBreedListener(stateService), plugin);
        plugin.getServer().getPluginManager().registerEvents(new ItemEnchantListener(stateService), plugin);
        plugin.getServer().getPluginManager().registerEvents(new BucketUseListener(stateService), plugin);
        plugin.getServer().getPluginManager().registerEvents(new EntityShearListener(stateService), plugin);
        plugin.getServer().getPluginManager().registerEvents(new PotionDrinkListener(stateService), plugin);
        plugin.getServer().getPluginManager().registerEvents(new BossBarConnectionListener(display), plugin);
    }

    private void registerCommand() {
        PluginCommand command = plugin.getCommand(COMMAND_NAME);
        if (command == null) {
            throw new IllegalStateException("Команда /" + COMMAND_NAME + " не найдена в plugin.yml");
        }

        ConfigurationReloadService reloadService = new ConfigurationReloadService(
            plugin,
            configurationRepository,
            configurationHolder,
            automaticStartService,
            display,
            messages,
            scheduler
        );
        AkyMiniEventsCommand commandExecutor = new AkyMiniEventsCommand(
            lifecycleService,
            stateService,
            reloadService,
            configurationHolder,
            onlinePlayerCounter,
            messages,
            scoreFormatter,
            clock
        );
        command.setExecutor(commandExecutor);
        command.setTabCompleter(commandExecutor);
    }
}
