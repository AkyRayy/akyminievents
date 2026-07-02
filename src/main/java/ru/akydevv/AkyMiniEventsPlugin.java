package ru.akydevv;

import org.bukkit.plugin.java.JavaPlugin;
import ru.akydevv.bootstrap.AkyMiniEventsBootstrap;

/* made by @akydevv1 */
public final class AkyMiniEventsPlugin extends JavaPlugin {
    private AkyMiniEventsBootstrap bootstrap;

    @Override
    public void onEnable() {
        bootstrap = new AkyMiniEventsBootstrap(this);
        bootstrap.enable();
    }

    @Override
    public void onDisable() {
        if (bootstrap != null) {
            bootstrap.disable();
            bootstrap = null;
        }
    }
}
