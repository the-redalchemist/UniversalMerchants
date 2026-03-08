package ch.wyss.universalmerchants.commands.completer;

import ch.wyss.universalmerchants.config.PresetManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.EntityType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class CustomMerchantCommandCompleter implements TabCompleter {

    private final PresetManager presetManager;

    public CustomMerchantCommandCompleter(PresetManager presetManager) {
        this.presetManager = presetManager;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        switch (args.length) {
            case 1 -> {
                // Entity types - nur spawn-bare und lebende Entities
                return Arrays.stream(EntityType.values())
                        .filter(type -> type.isSpawnable() && type.isAlive())
                        .map(type -> type.name().toLowerCase())
                        .filter(name -> name.startsWith(args[0].toLowerCase()))
                        .sorted()
                        .collect(Collectors.toList());
            }
            case 2 -> {
                // Presets
                return presetManager.getPresetNames().stream()
                        .filter(preset -> preset.toLowerCase().startsWith(args[1].toLowerCase()))
                        .sorted()
                        .collect(Collectors.toList());
            }
            case 3 -> {
                // Custom name oder flags
                if (args[2].startsWith("--")) {
                    return getFlags().stream()
                            .filter(flag -> flag.startsWith(args[2].toLowerCase()))
                            .filter(flag -> !isAlreadyUsed(flag, args))
                            .collect(Collectors.toList());
                } else {
                    // Suggest some example names
                    List<String> nameExamples = Arrays.asList(
                            "\"Mein Händler\"",
                            "\"Shop Keeper\"",
                            "\"Trader\"",
                            "\"Merchant\""
                    );
                    return nameExamples.stream()
                            .filter(name -> name.toLowerCase().contains(args[2].toLowerCase()))
                            .collect(Collectors.toList());
                }
            }
            case 4 -> {
                // Nach dem dritten Argument - könnte ein Flag sein oder erstes Flag nach Name
                if (args[3].startsWith("--")) {
                    return getFlags().stream()
                            .filter(flag -> flag.startsWith(args[3].toLowerCase()))
                            .filter(flag -> !isAlreadyUsed(flag, args))
                            .collect(Collectors.toList());
                } else {
                    // Wenn das dritte Argument kein Flag war (also ein Name), dann zeige alle verfügbaren Flags
                    if (!args[2].startsWith("--")) {
                        return getFlags().stream()
                                .filter(flag -> !isAlreadyUsed(flag, args))
                                .collect(Collectors.toList());
                    }
                }
                return new ArrayList<>();
            }
            default -> {
                // Weitere Flags für zusätzliche Argumente (5+)
                if (args[args.length - 1].startsWith("--")) {
                    return getFlags().stream()
                            .filter(flag -> flag.startsWith(args[args.length - 1].toLowerCase()))
                            .filter(flag -> !isAlreadyUsed(flag, args))
                            .collect(Collectors.toList());
                } else {
                    // Zeige verfügbare Flags wenn das letzte Argument kein Flag ist
                    return getFlags().stream()
                            .filter(flag -> !isAlreadyUsed(flag, args))
                            .collect(Collectors.toList());
                }
            }
        }
    }

    private List<String> getFlags() {
        return Arrays.asList(
                "--ai", "--no-ai",
                "--movement", "--no-movement",
                "--silent", "--no-silent",
                "--invulnerable", "--vulnerable",
                "--collidable", "--no-collidable",
                "--glowing", "--no-glowing",
                "--gravity", "--no-gravity"
        );
    }

    private boolean isAlreadyUsed(String flag, String[] args) {
        // Check if flag or its opposite is already used
        String opposite = getOppositeFlag(flag);

        for (String arg : args) {
            if (arg.equalsIgnoreCase(flag) || arg.equalsIgnoreCase(opposite)) {
                return true;
            }
        }
        return false;
    }

    private String getOppositeFlag(String flag) {
        return switch (flag) {
            case "--ai" -> "--no-ai";
            case "--no-ai" -> "--ai";
            case "--movement" -> "--no-movement";
            case "--no-movement" -> "--movement";
            case "--silent" -> "--no-silent";
            case "--no-silent" -> "--silent";
            case "--invulnerable" -> "--vulnerable";
            case "--vulnerable" -> "--invulnerable";
            case "--collidable" -> "--no-collidable";
            case "--no-collidable" -> "--collidable";
            case "--glowing" -> "--no-glowing";
            case "--no-glowing" -> "--glowing";
            case "--gravity" -> "--no-gravity";
            case "--no-gravity" -> "--gravity";
            default -> "";
        };
    }
}
