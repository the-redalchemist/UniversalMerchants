package ch.wyss.universalmerchants.listeners;

import ch.wyss.universalmerchants.config.PresetManager;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class FrostieWelcomeMessageListener  implements Listener {
    String message =
            ChatColor.DARK_AQUA + "" + ChatColor.BOLD + "❄──────────────────────────────❄\n" +
                    ChatColor.YELLOW + "Hallo zusammen!\nIch bin von meiner Schneewanderung zurück\n" +
                    "und habe euch ein paar nützliche Dinge mitgebracht.\n" +
                    "Schaut gerne bei meiner Hütte am Spawn vorbei –\n" +
                    "ich freue mich auf euren Besuch!\n\n" +
                    ChatColor.AQUA + "" + ChatColor.BOLD + "~ Frosty der Schneemann ~\n" +
                    ChatColor.DARK_AQUA + "" + ChatColor.BOLD + "❄──────────────────────────────❄";
    PresetManager presetManager;

    public FrostieWelcomeMessageListener(PresetManager presetManager) {
        this.presetManager = presetManager;
    }
    // when a player joins the server on the day where the Frostie event is active, send them a welcome message
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onJoin(PlayerJoinEvent event) {
        if (presetManager.isFrostieEventActive()) {
            event.getPlayer().sendMessage(message);
        }
    }
}
