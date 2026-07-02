package ru.akydevv.config;

import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;

import java.util.Objects;

/* made by @akydevv1 */
public record BossBarSettings(boolean enabled, BarColor color, BarStyle style) {
    public BossBarSettings {
        color = Objects.requireNonNullElse(color, BarColor.YELLOW);
        style = Objects.requireNonNullElse(style, BarStyle.SOLID);
    }
}
