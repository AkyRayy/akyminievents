package ru.akydevv.display;

import org.bukkit.entity.Player;
import ru.akydevv.domain.ActiveMiniEvent;

/* made by @akydevv1 */
public interface ActiveEventDisplay {
    void show(ActiveMiniEvent event);

    void refresh();

    void hide();

    void addViewer(Player player);

    void removeViewer(Player player);
}
