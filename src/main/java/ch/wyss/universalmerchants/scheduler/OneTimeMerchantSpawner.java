package ch.wyss.universalmerchants.scheduler;

import ch.wyss.universalmerchants.UniversalMerchants;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

public class OneTimeMerchantSpawner {

    private final UniversalMerchants plugin;

    private final LocalDateTime targetDateTime;
    private final Location spawnLocation;

    public OneTimeMerchantSpawner(UniversalMerchants plugin) {
        this.plugin = plugin;
        targetDateTime = plugin.getPresetManager().getTargetDateTime();
        spawnLocation = plugin.getPresetManager().getSpawnLocation();
    }

    public void scheduleMerchantSpawn() {
        if (targetDateTime == null || spawnLocation == null) {
            plugin.getLogger().warning("Cannot schedule merchant spawn: date/time or location not set!");
            return;
        }

        ZonedDateTime now = ZonedDateTime.now(ZoneId.systemDefault());
        ZonedDateTime target = targetDateTime.atZone(ZoneId.systemDefault());

        long secondsUntilSpawn = ChronoUnit.SECONDS.between(now, target);
        if (secondsUntilSpawn <= 0) {
            plugin.getLogger().info("Target time has already passed. Merchant will not spawn.");
            return;
        }

        long ticksUntilSpawn = secondsUntilSpawn * 20; // 20 ticks = 1 second
        plugin.getLogger().info("Merchant spawn scheduled in " + secondsUntilSpawn + " seconds (" + (secondsUntilSpawn / 3600.0) + " hours)");

        Bukkit.getScheduler().runTaskLater(plugin, this::spawnMerchant, ticksUntilSpawn);
    }

    public void spawnMerchant() {
        // Execute your command to spawn the merchant
        Bukkit.getServer().dispatchCommand(
                Bukkit.getServer().getConsoleSender(),
                "um snow_golem basic \"&bFrosty der Schneemann\" --ai --no-movement --no-collidable"
        );
        plugin.getLogger().info("Merchant was spawned as scheduled.");
        Bukkit.broadcastMessage(
                ChatColor.DARK_AQUA + "" + ChatColor.BOLD + "❄──────────────────────────────❄\n" +
                        ChatColor.YELLOW + "Hallo zusammen!\nIch bin von meiner Schneewanderung zurück\n" +
                        "und habe euch ein paar nützliche Dinge mitgebracht.\n" +
                        "Schaut gerne bei meiner Hütte am Spawn vorbei –\n" +
                        "ich freue mich auf euren Besuch!\n\n" +
                        ChatColor.AQUA + "" + ChatColor.BOLD + "~ Frosty der Schneemann ~\n" +
                        ChatColor.DARK_AQUA + "" + ChatColor.BOLD + "❄──────────────────────────────❄"
        );

    }
}
