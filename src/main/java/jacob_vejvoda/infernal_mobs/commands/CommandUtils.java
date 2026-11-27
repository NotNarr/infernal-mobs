package jacob_vejvoda.infernal_mobs.commands;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.HumanEntity;

public class CommandUtils {

    public static final List<String> ALL_ABILITIES =
            Arrays.asList(
                    "confusing",
                    "ghost",
                    "morph",
                    "mounted",
                    "flying",
                    "gravity",
                    "firework",
                    "necromancer",
                    "archer",
                    "molten",
                    "mama",
                    "potions",
                    "explode",
                    "berserk",
                    "weakness",
                    "vengeance",
                    "webber",
                    "storm",
                    "sprint",
                    "lifesteal",
                    "ghastly",
                    "ender",
                    "cloaked",
                    "1up",
                    "sapper",
                    "rust",
                    "bullwark",
                    "quicksand",
                    "thief",
                    "tosser",
                    "withering",
                    "blinding",
                    "armoured",
                    "poisonous");

    public static List<String> getSpawnableEntities() {
        return Arrays.stream(EntityType.values())
                .filter(type -> type.isSpawnable() && type.isAlive())
                .map(Enum::name)
                .collect(Collectors.toList());
    }

    /**
     * Forgiving mob lookup so players don't have to type the exact enum name: ignores case,
     * accepts spaces/dashes/missing underscores ("wither-skeleton", "witherskeleton") and a
     * unique prefix ("creep" -> CREEPER). Returns null if nothing (or more than one mob) matches.
     */
    public static EntityType resolveEntityType(String input) {
        if (input == null || input.isEmpty()) {
            return null;
        }
        String normalized = input.toUpperCase().replace('-', '_').replace(' ', '_');
        try {
            return EntityType.valueOf(normalized);
        } catch (IllegalArgumentException ignored) {
        }
        String squashed = normalized.replace("_", "");
        List<EntityType> prefixMatches = new ArrayList<>();
        for (EntityType type : EntityType.values()) {
            if (!type.isSpawnable() || !type.isAlive()) {
                continue;
            }
            String typeName = type.name().replace("_", "");
            if (typeName.equals(squashed)) {
                return type;
            }
            if (typeName.startsWith(squashed)) {
                prefixMatches.add(type);
            }
        }
        return prefixMatches.size() == 1 ? prefixMatches.get(0) : null;
    }

    /**
     * Forgiving ability lookup: ignores case and accepts a unique prefix ("pois" -> poisonous).
     * Returns null if nothing (or more than one ability) matches.
     */
    public static String resolveAbility(String input) {
        if (input == null || input.isEmpty()) {
            return null;
        }
        String lower = input.toLowerCase();
        if (ALL_ABILITIES.contains(lower)) {
            return lower;
        }
        List<String> matches = filterStartsWith(ALL_ABILITIES, lower);
        return matches.size() == 1 ? matches.get(0) : null;
    }

    public static List<String> getOnlinePlayerNames() {
        return Bukkit.getOnlinePlayers().stream()
                .map(HumanEntity::getName)
                .collect(Collectors.toList());
    }

    public static List<String> getWorldNames() {
        return Bukkit.getWorlds().stream().map(World::getName).collect(Collectors.toList());
    }

    public static List<String> filterStartsWith(List<String> list, String partial) {
        return list.stream()
                .filter(item -> item.toLowerCase().startsWith(partial.toLowerCase()))
                .collect(Collectors.toList());
    }
}
