package ch.wyss.universalmerchants;

import ch.wyss.universalmerchants.commands.CustomMerchantsReloader;
import ch.wyss.universalmerchants.commands.CustomMerchantsSpawner;
import ch.wyss.universalmerchants.commands.completer.CustomMerchantCommandCompleter;
import ch.wyss.universalmerchants.config.PresetManager;
import ch.wyss.universalmerchants.listeners.CustomUniversalMerchantsListener;
import ch.wyss.universalmerchants.listeners.FrostieWelcomeMessageListener;
import ch.wyss.universalmerchants.scheduler.OneTimeMerchantSpawner;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class UniversalMerchants extends JavaPlugin {

    private static UniversalMerchants plugin;
    private static FileConfiguration config;
    private PresetManager presetManager;

    @Override
    public void onEnable() {
        // Plugin startup logic
        plugin = this;
        saveDefaultConfig(); // creates a config.yml file if it does not exist
        config = getConfig(); // loads the config.yml file

        // Initialize PresetManager
        presetManager = new PresetManager(this);

        getServer().getPluginManager().registerEvents(new CustomUniversalMerchantsListener(), this);

        // Register commands
        CustomMerchantsSpawner spawner = new CustomMerchantsSpawner(presetManager);
        Objects.requireNonNull(getCommand("universalmerchants")).setExecutor(spawner);

        CustomMerchantsReloader reloader =  new CustomMerchantsReloader();
        Objects.requireNonNull(getCommand("universalmerchants-reload")).setExecutor(reloader);

        // Register tab completer
        CustomMerchantCommandCompleter completer = new CustomMerchantCommandCompleter(presetManager);
        Objects.requireNonNull(getCommand("universalmerchants")).setTabCompleter(completer);

        // Register FrostieWelcomeMessageListener
        getServer().getPluginManager().registerEvents(new FrostieWelcomeMessageListener(presetManager), this);

        new OneTimeMerchantSpawner(this).scheduleMerchantSpawn();

        getLogger().info("UniversalMerchants enabled");
    }

    @Override
    public void onDisable() {
        getLogger().info("UniversalMerchants disabled");
    }

    public static UniversalMerchants getInstance() {
        return plugin;
    }

    public PresetManager getPresetManager() {
        return presetManager;
    }
}
