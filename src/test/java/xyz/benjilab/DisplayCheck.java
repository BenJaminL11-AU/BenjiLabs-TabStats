package xyz.benjilab;

import java.time.ZoneId;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;

public class DisplayCheck {
    private static String plain(Component value) {
        StringBuilder text = new StringBuilder();
        if (value instanceof TextComponent part) text.append(part.content());
        for (var child : value.children()) text.append(plain(child));
        return text.toString();
    }

    public static void main(String[] args) {
        long gib = 1L << 30;
        var zone = ZoneId.of("Australia/Brisbane");
        var tab = new TabDisplay("BenjiLab", "https://example.org", "Welcome!", zone, false, 8*gib);
        long start = java.time.Instant.parse("2026-12-12T01:00:00Z").toEpochMilli();
        assert tab.update(start, 3*gib, 20.1);
        var initial = tab.header();
        System.out.println(plain(initial));
        System.out.println(plain(tab.footer()));
        assert plain(initial).contains("11:00 AM AEST  •  RAM 3.0 / 8.0 GiB  •  TPS 20.0");
        assert plain(tab.footer()).equals("Welcome!\nhttps://example.org");
        for (int i=1; i<12; i++) assert !tab.update(start+i*5000, 3*gib+i*1024, 19.99);
        assert initial == tab.header();
        assert tab.update(start+60000, 3*gib, 20);
        assert plain(tab.header()).contains("11:01 AM");
        assert tab.update(start+65000, 4*gib, 20);
        assert tab.update(start+70000, 4*gib, 18.9);
        assert plain(tab.header()).endsWith("TPS 18.9");
        assert tab.update(start+75000, 4*gib, 16.9);
        var minimal = new TabDisplay("", "", "", zone, true, gib);
        assert minimal.update(start, 0, 0);
        assert minimal.update(start+1000, 0, 0);
        assert plain(minimal.header()).startsWith("11:00:01 AM");
        assert plain(minimal.footer()).isEmpty();
        assert plain(new TabDisplay("", "web", "", zone, false, gib).footer()).equals("web");
        assert plain(new TabDisplay("", "", "note", zone, false, gib).footer()).equals("note");
        System.out.println("Checks passed");
    }
}
