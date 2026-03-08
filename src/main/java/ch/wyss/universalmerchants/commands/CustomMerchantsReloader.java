package ch.wyss.universalmerchants.commands;

import ch.wyss.universalmerchants.UniversalMerchants;
import ch.wyss.universalmerchants.utils.Lang;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class CustomMerchantsReloader implements CommandExecutor {

    /**
     * Executes the given command, returning its success.
     * <br>
     * If false is returned, then the "usage" plugin.yml entry for this command
     * (if defined) will be sent to the player.
     *
     * @param sender  Source of the command
     * @param command Command which was executed
     * @param label   Alias of the command which was used
     * @param args    Passed command arguments
     * @return true if a valid command, otherwise false
     */
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.isOp()) {
            sender.sendMessage(ChatColor.RED + Lang.NO_PERMISSION.getTranslation(sender));
            return true;
        }

        try {
            UniversalMerchants.getInstance().getPresetManager().reloadPresets();
            sender.sendMessage(ChatColor.GREEN + Lang.RELOAD_SUCCESS.getTranslation(sender));
        } catch (Exception e) {
            sender.sendMessage(ChatColor.RED + Lang.RELOAD_FAILED.getTranslation(sender));
            UniversalMerchants.getInstance().getLogger().severe(e.getMessage());
            return false;
        }
        return true;
    }
}
