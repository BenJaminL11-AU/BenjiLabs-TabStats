package xyz.benjilab;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

final class TabDisplay {
    private static final TextColor AQUA = TextColor.color(0x55E6D5);
    private static final TextColor DIM = TextColor.color(0x578B97);
    private static final TextColor LABEL = TextColor.color(0xAEC4D6);
    private static final TextColor WHITE = TextColor.color(0xF3F8FF);
    private static final TextColor GOOD = TextColor.color(0x80EDAA);
    private static final TextColor WARN = TextColor.color(0xFFCF70);
    private static final TextColor LOW = TextColor.color(0xFF8080);
    private static final Component DOT = Component.text("  •  ", DIM);
    private static final Component RAM = Component.text("RAM ", LABEL);
    private static final Component TPS = Component.text("TPS ", LABEL);
    private final Component title, capacity, footer;
    private final DateTimeFormatter clock;
    private final long timeUnit;
    private long lastTime = Long.MIN_VALUE;
    private int lastRam, lastTps;
    private Component header, time;

    TabDisplay(String name, String website, String note, ZoneId zone, boolean seconds, long maxBytes) {
        clock = DateTimeFormatter.ofPattern(seconds ? "h:mm:ss a z" : "h:mm a z", Locale.US).withZone(zone);
        timeUnit = seconds ? 1000 : 60000;
        title = name.isEmpty() ? Component.empty() : Component.text()
            .append(Component.text("───  ◆  ", DIM))
            .append(Component.text(name, AQUA, TextDecoration.BOLD))
            .append(Component.text("  ◆  ───\n", DIM)).build();
        capacity = Component.text(" / " + decimal(tenthsGiB(maxBytes)) + " GiB", LABEL);
        var lines = Component.text();
        if (!note.isEmpty()) lines.append(Component.text(note, WHITE));
        if (!website.isEmpty()) {
            if (!note.isEmpty()) lines.append(Component.newline());
            lines.append(Component.text(website, AQUA));
        }
        footer = lines.build();
    }

    private static int tenthsGiB(long bytes) {
        return (int) Math.round(bytes * (10.0 / (1L << 30)));
    }

    private static String decimal(int tenths) {
        return tenths / 10 + "." + tenths % 10;
    }

    // Compare what players can see before formatting text or building components.
    boolean update(long millis, long usedBytes, double average) {
        long tick = millis / timeUnit;
        int ram = tenthsGiB(usedBytes);
        int tps = (int) Math.round(Math.max(0, Math.min(20, average)) * 10);
        if (tick == lastTime && ram == lastRam && tps == lastTps) return false;
        if (tick != lastTime) time = Component.text(clock.format(Instant.ofEpochMilli(millis)), WHITE);
        TextColor health = tps >= 190 ? GOOD : tps >= 170 ? WARN : LOW;
        header = Component.text().append(title).append(time).append(DOT)
            .append(RAM).append(Component.text(decimal(ram), WHITE)).append(capacity)
            .append(DOT).append(TPS).append(Component.text(decimal(tps), health)).build();
        lastTime = tick;
        lastRam = ram;
        lastTps = tps;
        return true;
    }

    Component header() { return header; }
    Component footer() { return footer; }
}
