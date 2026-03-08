package ch.wyss.universalmerchants.listeners;

import ch.wyss.universalmerchants.UniversalMerchants;
import ch.wyss.universalmerchants.utils.Lang;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.MerchantRecipe;

import java.util.List;

/**
 * This class handles the interaction with custom merchant entities.
 * When a player right-clicks a custom merchant, it opens a trade interface
 * with predefined trades. What counts as a custom merchant is defined by scoreboard tags.
 */
public class CustomUniversalMerchantsListener implements Listener {

    private static final String UNIVERSAL_MERCHANT_TAG_PREFIX = "universalMerchant:";

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPlayerInteractAtEntity(PlayerInteractAtEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        Entity entity = event.getRightClicked();
        if (!(entity instanceof LivingEntity livingEntity)) return;

        String presetName = extractPresetFromEntity(livingEntity);
        if (presetName == null) return;

        event.setCancelled(true);

        openMerchantInterface(event.getPlayer(), livingEntity, presetName);
    }

    /**
     * Extrahiert den Preset-Namen aus den Scoreboard-Tags eines Entities.
     *
     * @param entity Das zu prüfende Entity
     * @return Der Preset-Name oder null wenn kein Universal Merchant
     */
    private String extractPresetFromEntity(LivingEntity entity) {
        for (String tag : entity.getScoreboardTags()) {
            if (tag.startsWith(UNIVERSAL_MERCHANT_TAG_PREFIX)) {
                return tag.substring(UNIVERSAL_MERCHANT_TAG_PREFIX.length());
            }
        }

        return null;
    }

    /**
     * Öffnet die Merchant-Oberfläche für einen Spieler.
     *
     * @param player         Der Spieler
     * @param merchantEntity Das Merchant-Entity
     * @param presetName     Der Name des Presets
     */
    private void openMerchantInterface(Player player, LivingEntity merchantEntity, String presetName) {
        try {
            List<MerchantRecipe> recipes;

            recipes = UniversalMerchants.getInstance().getPresetManager().getPresetRecipes(presetName);

            if (recipes.isEmpty()) {
                player.sendMessage(ChatColor.RED + "Fehler: Keine Handelsrezepte verfügbar!");
                return;
            }

            String merchantName = determineMerchantName(merchantEntity, player);

            Merchant merchant = Bukkit.createMerchant(merchantName);
            merchant.setRecipes(recipes);

            player.openMerchant(merchant, true);

        } catch (Exception e) {
            player.sendMessage(ChatColor.RED + "Fehler beim Öffnen des Handels!");
            UniversalMerchants.getInstance().getLogger().severe(
                    "Fehler beim Öffnen des Merchant-Interface: " + e.getMessage());
            UniversalMerchants.getInstance().getLogger().severe(e.getMessage());
        }
    }

    /**
     * Bestimmt den Anzeige-Namen für einen Merchant.
     *
     * @param merchantEntity Das Merchant-Entity
     * @return Der Anzeige-Name
     */
    private String determineMerchantName(LivingEntity merchantEntity, Player player) {
        String customName = merchantEntity.getCustomName();
        if (customName != null && !customName.trim().isEmpty()) {
            return customName;
        }
        return Lang.DEFAULT_MERCHANT_NAME.getTranslation(player);
    }
}
