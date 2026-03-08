package ch.wyss.universalmerchants.utils;

import org.bukkit.entity.Player;

public enum Lang {
    NO_PERMISSION("§cDu hast keine Berechtigung für diesen Befehl", "§cYou do not have permission for this command"),
    RELOAD_SUCCESS("§aUniversal Merchants config neu geladen", "§aUniversal Merchants config reloaded"),
    RELOAD_FAILED("§cFehler beim neuladen der Universal Merchants config, siehe Serverkonsole für mehr Details.", "§cError reloading Universal Merchants config, see the server console for more details."),
    DEFAULT_MERCHANT_NAME("§6Universaler Händler", "§6Universal Merchant"),
    ;


    private final String deTranslation;
    private final String enTranslation;

    Lang(String deTranslation, String enTranslation) {
        this.deTranslation = deTranslation;
        this.enTranslation = enTranslation;
    }

    public String getTranslation(Object user) {

        if (user instanceof Player player) {
            String language = player.getLocale().split("_")[0];
            if (language.equals("de")) {
                return deTranslation;
            } else {
                return enTranslation;
            }
        } else {
            return getDefaultTranslation();
        }
    }

    public String getDefaultTranslation() {
        return enTranslation;
    }
}
