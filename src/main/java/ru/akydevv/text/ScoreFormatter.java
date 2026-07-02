package ru.akydevv.text;

import ru.akydevv.domain.EventType;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Duration;
import java.util.Locale;

/* made by @akydevv1 */
public final class ScoreFormatter {
    public String score(EventType eventType, double score) {
        if (eventType.wholeNumberScore()) {
            return Long.toString(Math.round(score));
        }

        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
        DecimalFormat decimalFormat = new DecimalFormat("0.0", symbols);
        return decimalFormat.format(score);
    }

    public String duration(Duration duration) {
        long seconds = Math.max(0L, duration.toSeconds());
        long minutesPart = seconds / 60L;
        long secondsPart = seconds % 60L;
        return String.format(Locale.ROOT, "%02d:%02d", minutesPart, secondsPart);
    }
}
