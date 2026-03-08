package ch.wyss.universalmerchants.listeners;

import ch.wyss.universalmerchants.UniversalMerchants;
import org.bukkit.Material;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.MerchantInventory;
import org.bukkit.inventory.MerchantRecipe;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CustomMerchantShulker implements Listener {
    @EventHandler
    public void onOpenMerchantInventory(InventoryOpenEvent event) {
        if (!(event.getInventory() instanceof MerchantInventory merchantInventory)) return;

        Merchant merchant = merchantInventory.getMerchant();
        if (!(merchantInventory.getHolder() instanceof Villager merchantHolder)) return;
        if (merchantHolder.getProfession() != Villager.Profession.CLERIC || merchantHolder.getVillagerLevel() < 5)
            return;

        try {
            String lastTradeDate = UniversalMerchants.getInstance().getConfig().getString("ShulkerTradingSettings.shulkerTradeLastDay");
            DateTimeFormatter format = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            LocalDate currentDate = LocalDate.now();
            assert lastTradeDate != null;
            LocalDate lastTrade = LocalDate.parse(lastTradeDate, format);

            if (lastTrade.isAfter(currentDate) || lastTrade.isEqual(currentDate)) {
                addShulkerShellRecipe(merchant);
            } else {
                removeShulkerShellRecipe(merchant);
            }
        } catch (Exception e) {
            UniversalMerchants.getInstance().getLogger().warning("Something went wrong while trying to add the shulker shell recipe at: " + Object.class.getEnclosingMethod().getName());
        }
    }

    private void removeShulkerShellRecipe(Merchant merchant) {
        List<MerchantRecipe> recipes = new ArrayList<>(merchant.getRecipes());
        recipes.removeIf(recipe -> recipe.getResult().getType() == Material.SHULKER_SHELL);
        merchant.setRecipes(recipes);
    }

    private void addShulkerShellRecipe(Merchant merchant) {
        List<MerchantRecipe> recipes = new ArrayList<>(merchant.getRecipes());
        MerchantRecipe shulkerShell;
        try {
            shulkerShell = getShulkerShell();
        } catch (Exception e) {
            UniversalMerchants.getInstance().getLogger().warning("Something went wrong while creating the shulker shell recipe at: " + Object.class.getEnclosingMethod().getName());
            return;
        }

        boolean hasShulkerShellRecipe = false;
        boolean hasEnderPearlRecipe = false;
        for (MerchantRecipe recipe : recipes) {
            Material resultType = recipe.getResult().getType();
            if (resultType == Material.ENDER_PEARL) {
                hasEnderPearlRecipe = true;
            }
            if (resultType == Material.SHULKER_SHELL) {
                hasShulkerShellRecipe = true;
            }
        }

        if (hasShulkerShellRecipe || hasEnderPearlRecipe) {
            return;
        }
        recipes.add(shulkerShell);
        merchant.setRecipes(recipes);
    }

    private MerchantRecipe getShulkerShell() {
        Material resultType;
        try {
            resultType = Material.valueOf(UniversalMerchants.getInstance().getConfig().getString("ShulkerTradingSettings.shulkerTradeItemResult"));
        } catch (IllegalArgumentException e) {
            UniversalMerchants.getInstance().getLogger().warning("Invalid material in config for shulkerTradeItemResult");
            throw e;
        }
        int resultAmount = UniversalMerchants.getInstance().getConfig().getInt("ShulkerTradingSettings.shulkerTradeResultAmount");
        ItemStack result = new ItemStack(resultType, resultAmount);

        int maxTradeUses = UniversalMerchants.getInstance().getConfig().getInt("ShulkerTradingSettings.shulkerTradeMaxTrades");
        MerchantRecipe recipe = new MerchantRecipe(result, maxTradeUses);

        try {
            Material ingredientType1 = Material.valueOf(UniversalMerchants.getInstance().getConfig().getString("ShulkerTradingSettings.shulkerTradeItemIngredient1"));
            int ingredientAmount1 = UniversalMerchants.getInstance().getConfig().getInt("ShulkerTradingSettings.shulkerTradeIngredient1Cost");
            recipe.addIngredient(new ItemStack(ingredientType1, ingredientAmount1));
        } catch (IllegalArgumentException e) {
            UniversalMerchants.getInstance().getLogger().warning("Invalid material in config for shulkerTradeItemIngredient1");
            throw e;
        }

        try {
            String ingredientString = "ShulkerTradingSettings.shulkerTradeItemIngredient2";
            if (UniversalMerchants.getInstance().getConfig().contains(ingredientString) && !Objects.requireNonNull(UniversalMerchants.getInstance().getConfig().getString(ingredientString)).isEmpty()) {
                Material ingredientType2 = Material.valueOf(UniversalMerchants.getInstance().getConfig().getString(ingredientString));
                int ingredientAmount2 = UniversalMerchants.getInstance().getConfig().getInt("ShulkerTradingSettings.shulkerTradeIngredient2Cost");
                recipe.addIngredient(new ItemStack(ingredientType2, ingredientAmount2));
            }
        } catch (IllegalArgumentException e) {
            UniversalMerchants.getInstance().getLogger().warning("Invalid material in config for shulkerTradeItemIngredient2");
        }
        return recipe;
    }
}
