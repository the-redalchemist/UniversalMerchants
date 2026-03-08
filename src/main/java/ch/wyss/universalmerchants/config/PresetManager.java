package ch.wyss.universalmerchants.config;

import ch.wyss.universalmerchants.UniversalMerchants;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Stream;

public class PresetManager {
    private final UniversalMerchants plugin;
    private final Map<String, List<MerchantRecipe>> presets;
    Location spawnLocation;
    LocalDateTime targetDateTime;

    public PresetManager(UniversalMerchants plugin) {
        this.plugin = plugin;
        this.presets = new HashMap<>();
        loadPresets();
        loadConfigAndSchedule();
    }

    public void loadPresets() {
        presets.clear();
        FileConfiguration config = plugin.getConfig();

        ConfigurationSection presetsSection = config.getConfigurationSection("presets");

        assert presetsSection != null;
        for (String presetName : presetsSection.getKeys(false)) {
            List<MerchantRecipe> recipes = new ArrayList<>();
            List<Map<?, ?>> recipesMap = presetsSection.getMapList(presetName);
            if (!recipesMap.isEmpty()) {
                for (Map<?, ?> recipe : recipesMap) {
                    for (Map.Entry<?, ?> entry : recipe.entrySet()) {

                        List<?> innerList = (List<?>) entry.getValue();
                        MerchantRecipe merchantRecipe;

                        ItemStack result = null;
                        List<ItemStack> ingredients = new ArrayList<>();

                        for (Object obj : innerList) {
                            Map<?, ?> itemMap = (Map<?, ?>) obj;
                            ItemStack itemStack;
                            if (itemMap.get("material").equals("CUSTOM")) {
                                itemStack = createCustomVoucher(itemMap);
                            } else {
                                Material material = Material.valueOf(((String) itemMap.get("material")).toUpperCase());
                                int amount = (int) itemMap.get("amount");
                                itemStack = new ItemStack(material, amount);
                            }

                            if (itemMap.containsKey("result")) {
                                result = itemStack;
                            } else {
                                ingredients.add(itemStack);
                            }
                        }

                        if (result != null) {
                            merchantRecipe = new MerchantRecipe(result, 999999);
                            for (ItemStack ingredient : ingredients) {
                                merchantRecipe.addIngredient(ingredient);
                            }
                            recipes.add(merchantRecipe);
                        } else {
                            plugin.getLogger().warning("Skipping recipe in preset '" + presetName + "' because no result item was defined!");
                        }
                    }
                    presets.put(presetName, recipes);
                }
            }
        }
    }

    public List<MerchantRecipe> getPresetRecipes(String presetName) {
        return presets.getOrDefault(presetName, new ArrayList<>());
    }

    public Set<String> getPresetNames() {
        return presets.keySet();
    }

    public boolean hasPreset(String presetName) {
        return presets.containsKey(presetName);
    }

    public void reloadPresets() {
        plugin.reloadConfig();
        loadPresets();
    }

    private ItemStack createCustomVoucher(Map<?, ?> itemMap) {
        ItemStack voucher = new ItemStack(Material.PAPER);
        ItemMeta meta = voucher.getItemMeta();
        String name = (String) itemMap.get("name");
        String lore = (String) itemMap.get("lore");
        assert meta != null;
        meta.setDisplayName(ChatColor.GOLD + name);
        meta.setLore(List.of(ChatColor.GRAY + lore));

        int amount = (int) itemMap.get("amount");
        voucher.setAmount(amount);

        String securityId = (String) itemMap.get("securityId");
        NamespacedKey key = new NamespacedKey(UniversalMerchants.getInstance(), "voucher");
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, securityId);

        voucher.setItemMeta(meta);

        return voucher;
    }


    public void loadConfigAndSchedule() {
        /*
        oneTimeSpawn:
          date: 05-12-2025
          time: 08:00
          location:
            world: world
            x: 100
            y: 100
            z: 100
         */
        String dateString = plugin.getConfig().getString("oneTimeSpawn.date");
        String timeString = plugin.getConfig().getString("oneTimeSpawn.time");
        String worldName = plugin.getConfig().getString("oneTimeSpawn.location.world");
        double x = plugin.getConfig().getDouble("oneTimeSpawn.location.x");
        double y = plugin.getConfig().getDouble("oneTimeSpawn.location.y");
        double z = plugin.getConfig().getDouble("oneTimeSpawn.location.z");

        // Log missing fields for debugging
        Stream.of(
                        new ObjectWithLabel("dateString", dateString),
                        new ObjectWithLabel("timeString", timeString),
                        new ObjectWithLabel("worldName", worldName)
                )
                .filter(obj -> obj.value == null)
                .forEach(obj -> plugin.getLogger().warning(obj.name + " is null in config!"));

        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            plugin.getLogger().severe("World '" + worldName + "' not found! Merchant will not spawn.");
            return;
        }

        spawnLocation = new Location(world, x, y, z);
        targetDateTime = parseDateTime(dateString, timeString);

        if (targetDateTime == null) {
            plugin.getLogger().severe("Failed to parse date/time. Check config formatting!");
            return;
        }

        plugin.getLogger().info("Merchant schedul loaded from config for " + targetDateTime + " at " + spawnLocation);
    }

    public boolean isFrostieEventActive() {
        // This method checks if the current date is within the Frostie event period (so from the time that is configureg in the config until 23:59 on the same day)
        LocalDateTime now = LocalDateTime.now();
        if (targetDateTime == null) return false;
        LocalDateTime eventEnd = targetDateTime.toLocalDate().atTime(23, 59);
        return now.isAfter(targetDateTime) && now.isBefore(eventEnd);
    }

    private static class ObjectWithLabel {
        String name;
        Object value;

        public ObjectWithLabel(String name, Object value) {
            this.name = name;
            this.value = value;
        }
    }

    private LocalDateTime parseDateTime(String dateString, String timeString) {
        try {
            // Format: "05-12-2025" -> dd-MM-yyyy
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            LocalDate date = LocalDate.parse(dateString, dateFormatter);

            // Format: "08:00" -> HH:mm
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
            LocalTime time = LocalTime.parse(timeString, timeFormatter);

            return LocalDateTime.of(date, time);
        } catch (Exception e) {
            plugin.getLogger().severe("Error parsing date/time: " + e.getMessage());
            return null;
        }
    }

    public Location getSpawnLocation() {
        return spawnLocation;
    }

    public LocalDateTime getTargetDateTime() {
        return targetDateTime;
    }
}
