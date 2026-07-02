package ru.akydevv.bootstrap;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import ru.akydevv.config.MiniEventsConfigurationRepository;
import ru.akydevv.config.YamlMiniEventsConfigurationRepository;
import ru.akydevv.scheduler.BukkitPluginTaskScheduler;
import ru.akydevv.scheduler.PluginTaskScheduler;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.logging.Level;

/* made by @akydevv1 */
public final class AkyMiniEventsBootstrap {
    private final JavaPlugin plugin;
    private ExecutorService ioExecutor;
    private PluginTaskScheduler scheduler;
    private AkyMiniEventsRuntime runtime;
    private CompletableFuture<?> enableFuture;

    public AkyMiniEventsBootstrap(JavaPlugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
    }

    public void enable() {
        ioExecutor = Executors.newSingleThreadExecutor(new NamedThreadFactory("AkyMiniEvents-IO"));
        scheduler = new BukkitPluginTaskScheduler(plugin);
        MiniEventsConfigurationRepository configurationRepository = new YamlMiniEventsConfigurationRepository(plugin, ioExecutor);

        enableFuture = configurationRepository.loadAsync().whenComplete((configuration, throwable) -> scheduler.runSync(() -> {
            if (!plugin.isEnabled()) {
                return;
            }

            if (throwable != null) {
                plugin.getLogger().log(Level.SEVERE, "AkyMiniEvents не смог загрузить config.yml", throwable);
                Bukkit.getPluginManager().disablePlugin(plugin);
                return;
            }

            runtime = new AkyMiniEventsRuntime(plugin, configuration, configurationRepository, scheduler);
            runtime.enable();
            plugin.getLogger().info("AkyMiniEvents включен, made by @akydevv1");
        }));
    }

    public void disable() {
        if (enableFuture != null) {
            enableFuture.cancel(true);
            enableFuture = null;
        }

        if (runtime != null) {
            runtime.disable();
            runtime = null;
        }

        if (scheduler != null) {
            scheduler.cancelOwnedTasks();
            scheduler = null;
        }

        if (ioExecutor != null) {
            ioExecutor.shutdownNow();
            ioExecutor = null;
        }
    }

    private static final class NamedThreadFactory implements ThreadFactory {
        private final String name;

        private NamedThreadFactory(String name) {
            this.name = name;
        }

        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, name);
            thread.setDaemon(true);
            return thread;
        }
    }
}
