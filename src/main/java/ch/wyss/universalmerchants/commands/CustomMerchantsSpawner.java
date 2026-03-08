package ch.wyss.universalmerchants.commands;

import ch.wyss.universalmerchants.config.PresetManager;
import ch.wyss.universalmerchants.utils.Lang;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowman;
import org.bukkit.event.player.PlayerShearEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;

import java.util.List;
import java.util.Objects;


public class CustomMerchantsSpawner implements CommandExecutor {

    private final PresetManager presetManager;

    public CustomMerchantsSpawner(PresetManager presetManager) {
        this.presetManager = presetManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.isOp()) {
            sender.sendMessage(ChatColor.RED + Lang.NO_PERMISSION.getTranslation(sender));
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /universalmerchants <entityType> <preset> [name] [--flags]");
            sender.sendMessage(ChatColor.YELLOW + "Beispiel: /universalmerchants snow_golem basic \"Mein Händler\" --ai --no-movement");
            return true;
        }

        // Parse entity type
        EntityType entityType;
        try {
            entityType = EntityType.valueOf(args[0].toUpperCase());
            if (!entityType.isSpawnable() || !entityType.isAlive()) {
                sender.sendMessage(ChatColor.RED + "Entity-Typ " + args[0] + " kann nicht gespawnt werden!");
                return true;
            }
        } catch (IllegalArgumentException e) {
            sender.sendMessage(ChatColor.RED + "Ungültiger Entity-Typ: " + args[0]);
            return true;
        }

        // Parse preset
        String presetName = args[1];
        if (!presetManager.hasPreset(presetName)) {
            sender.sendMessage(ChatColor.RED + "Preset '" + presetName + "' existiert nicht!");
            sender.sendMessage(ChatColor.YELLOW + "Verfügbare Presets: " + String.join(", ", presetManager.getPresetNames()));
            return true;
        }

        // Parse optional name
        String customName = null;
        if (args.length > 2) {
            StringBuilder nameBuilder = new StringBuilder();

            for (int i = 2; i < args.length; i++) {
                String arg = args[i];
                if (arg.startsWith("--")) break; // stop before flags
                if (!nameBuilder.isEmpty()) nameBuilder.append(" ");
                nameBuilder.append(arg);
            }

            customName = nameBuilder.toString().replace("\"", "").trim();
        }

        // Parse flags
        MerchantConfig config = parseFlags(args);

        // Spawn the merchant
        spawnCustomMerchant(sender, entityType, presetName, customName, config);
        return true;
    }

    private MerchantConfig parseFlags(String[] args) {
        MerchantConfig config = new MerchantConfig();

        for (String arg : args) {
            if (!arg.startsWith("--")) continue;

            switch (arg.toLowerCase()) {
                case "--ai" -> config.hasAI = true;
                case "--no-ai" -> config.hasAI = false;
                case "--movement" -> config.canMove = true;
                case "--no-movement" -> config.canMove = false;
                case "--silent" -> config.isSilent = true;
                case "--no-silent" -> config.isSilent = false;
                case "--invulnerable" -> config.isInvulnerable = true;
                case "--vulnerable" -> config.isInvulnerable = false;
                case "--collidable" -> config.isCollidable = true;
                case "--no-collidable" -> config.isCollidable = false;
                case "--glowing" -> config.isGlowing = true;
                case "--no-glowing" -> config.isGlowing = false;
                case "--gravity" -> config.hasGravity = true;
                case "--no-gravity" -> config.hasGravity = false;
            }
        }

        return config;
    }

    private void spawnCustomMerchant(CommandSender sender, EntityType entityType, String presetName, String customName, MerchantConfig config) {
        World world;
        Location location;
        if (!(sender instanceof Player player)) {
            location = presetManager.getSpawnLocation();
            Bukkit.getLogger().info("Blabla1: " + location + location.getY());
            location.setY(location.getY() + 200);
            Bukkit.getLogger().info("Blabla2: " + location + location.getY());
            world = location.getWorld();
        } else {
            world = player.getWorld();
            location = player.getLocation();
        }


        // Spawn entity
        assert world != null;
        Entity entity = world.spawnEntity(location, entityType);

        if (!(entity instanceof LivingEntity livingEntity)) {
            sender.sendMessage(ChatColor.RED + "Fehler: Gespawntes Entity ist nicht lebendig!");
            entity.remove();
            return;
        }

        // Apply basic settings
        livingEntity.setPersistent(true);
        livingEntity.addScoreboardTag("universalMerchant:" + presetName);

        // Apply configuration
        if (livingEntity instanceof Mob mob) {
            mob.setAI(config.hasAI);
        }

        livingEntity.setSilent(config.isSilent);
        livingEntity.setInvulnerable(config.isInvulnerable);
        livingEntity.setCollidable(config.isCollidable);
        livingEntity.setGlowing(config.isGlowing);
        livingEntity.setGravity(config.hasGravity);

        // Set movement speed
        if (!config.canMove && livingEntity.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED) != null) {
            Objects.requireNonNull(livingEntity.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED)).setBaseValue(0.0);
        }

        // Set custom name
        if (customName != null && !customName.isEmpty()) {
            livingEntity.setCustomName(ChatColor.translateAlternateColorCodes('&', customName));
            livingEntity.setCustomNameVisible(false);
        } else {
            livingEntity.setCustomName(ChatColor.GOLD + "§lUniversal Merchant");
            livingEntity.setCustomNameVisible(false);
        }

        ///  if the enity is a snow golem, remove the pumpkin head
        if (livingEntity instanceof Snowman snowman) {
            snowman.setDerp(true);
        }

        // Setup merchant recipes (if applicable)
        if (livingEntity instanceof AbstractVillager villager) {
            List<MerchantRecipe> recipes = presetManager.getPresetRecipes(presetName);
            villager.setRecipes(recipes);
        }

        sender.sendMessage(ChatColor.GREEN + "Custom Merchant erfolgreich gespawnt!");

        if (!(sender instanceof Player)) {
            location.setY(location.getY() - 200);
            livingEntity.teleport(location);
        }
    }

    private static class MerchantConfig {
        boolean hasAI = false;
        boolean canMove = false;
        boolean isSilent = true;
        boolean isInvulnerable = true;
        boolean isCollidable = false;
        boolean isGlowing = false;
        boolean hasGravity = true;
    }
}
