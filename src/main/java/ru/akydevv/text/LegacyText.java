package ru.akydevv.text;

import org.bukkit.ChatColor;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* made by @akydevv1 */
public final class LegacyText {
    private static final Pattern DECORATED_HEX_PATTERN = Pattern.compile("(?i)(?:&?#|<#|\\{#)([0-9a-f]{6})(?:>|\\})?");
    private static final Pattern RGB_PATTERN = Pattern.compile("(?i)rgb\\(\\s*(\\d{1,3})\\s*,\\s*(\\d{1,3})\\s*,\\s*(\\d{1,3})\\s*\\)");

    public String colorize(String text) {
        String normalizedText = Objects.requireNonNullElse(text, "");
        String withHexColors = translateRgbColors(translateHexColors(normalizedText));
        return ChatColor.translateAlternateColorCodes('&', withHexColors);
    }

    public String render(String template, Map<String, String> placeholders) {
        String rendered = Objects.requireNonNullElse(template, "");
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            rendered = rendered.replace("%" + entry.getKey() + "%", Objects.requireNonNullElse(entry.getValue(), ""));
        }
        return colorize(rendered);
    }

    private String translateHexColors(String text) {
        Matcher matcher = DECORATED_HEX_PATTERN.matcher(text);
        StringBuffer output = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(output, Matcher.quoteReplacement(toLegacyHexColor(matcher.group(1))));
        }
        matcher.appendTail(output);
        return output.toString();
    }

    private String translateRgbColors(String text) {
        Matcher matcher = RGB_PATTERN.matcher(text);
        StringBuffer output = new StringBuffer();
        while (matcher.find()) {
            int red = Integer.parseInt(matcher.group(1));
            int green = Integer.parseInt(matcher.group(2));
            int blue = Integer.parseInt(matcher.group(3));
            String replacement = isRgbColor(red, green, blue)
                ? toLegacyHexColor(String.format(Locale.ROOT, "%02X%02X%02X", red, green, blue))
                : matcher.group(0);
            matcher.appendReplacement(output, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(output);
        return output.toString();
    }

    private boolean isRgbColor(int red, int green, int blue) {
        return red <= 255 && green <= 255 && blue <= 255;
    }

    private String toLegacyHexColor(String hexColor) {
        String upperHex = hexColor.toUpperCase(Locale.ROOT);
        StringBuilder builder = new StringBuilder("§x");
        for (char symbol : upperHex.toCharArray()) {
            builder.append('§').append(symbol);
        }
        return builder.toString();
    }
}
