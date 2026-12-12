package xyz.benjilab;

import java.time.DateTimeException;
import java.time.ZoneId;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class TabStats extends JavaPlugin implements Listener {
    private UpdateChecker updates;
    private TabDisplay display;
    private BukkitTask task;
    private long period;

    @Override public void onEnable() {
        xyz.benjilabs.suite.LegacyData.importOnce(getDataFolder().toPath(), "TabStats", getLogger());
        saveDefaultConfig();
        var config = getConfig();
        if (!config.contains("updates.enabled", true) || !config.contains("show-load-message", true)
                || !config.contains("title", true) || !config.contains("show-seconds", true)) {
            config.options().copyDefaults(true);
            saveConfig();
        }
        ZoneId zone;
        try {
            zone = ZoneId.of(config.getString("timezone", "Australia/Brisbane"));
        } catch (DateTimeException ex) {
            getLogger().warning("Invalid timezone. Using Australia/Brisbane.");
            zone = ZoneId.of("Australia/Brisbane");
        }
        boolean seconds = config.getBoolean("show-seconds", false);
        period = seconds ? 20L : 100L;
        display = new TabDisplay(config.getString("title", "BenjiLabs").strip(),
            config.getString("website", "").strip(), config.getString("note", "").strip(),
            zone, seconds, Runtime.getRuntime().maxMemory());
        Bukkit.getPluginManager().registerEvents(this, this);
        updates = new UpdateChecker(this);
        Bukkit.getPluginManager().registerEvents(updates, this);
        updates.start();
        if (!Bukkit.getOnlinePlayers().isEmpty()) start();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        if (task == null) {
            start();
        } else {
            event.getPlayer().sendPlayerListHeaderAndFooter(display.header(), display.footer());
        }
    }

    private void start() {
        sample();
        broadcast();
        task = Bukkit.getScheduler().runTaskTimer(this, this::refresh, period, period);
    }

    private boolean sample() {
        Runtime vm = Runtime.getRuntime();
        return display.update(System.currentTimeMillis(), vm.totalMemory() - vm.freeMemory(),
            Bukkit.getTPS()[0]);
    }

    private void refresh() {
        if (Bukkit.getOnlinePlayers().isEmpty()) {
            task.cancel();
            task = null;
        } else if (sample()) {
            broadcast();
        }
    }

    private void broadcast() {
        for (var player : Bukkit.getOnlinePlayers()) {
            player.sendPlayerListHeaderAndFooter(display.header(), display.footer());
        }
    }

    @Override public void onDisable() {
        if (updates != null) updates.stop();
        if (task != null) task.cancel();
        task = null;
        for (var player : Bukkit.getOnlinePlayers()) {
            player.sendPlayerListHeaderAndFooter(Component.empty(), Component.empty());
        }
    }
}
