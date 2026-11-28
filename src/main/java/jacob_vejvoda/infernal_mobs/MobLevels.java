package jacob_vejvoda.infernal_mobs;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/**
 * Pure level logic for Infernal Mobs. Maps between an Infernal mob's ability count and its level
 * using the {@code levels.abilities} ranges.
 *
 * <p>This class is deliberately free of Bukkit dependencies so the derivation rules can be unit
 * tested in isolation.
 */
public final class MobLevels {
    public static final int DEFAULT_MAX_LEVEL = 20;
    public static final double DEFAULT_HEALTH_BASE = 4.0;
    public static final double DEFAULT_HEALTH_PER_LEVEL = 0.5;
    public static final double DEFAULT_HEALTH_CAP = 20.0;

    private static final Map<Integer, int[]> DEFAULT_ABILITIES = buildDefaultAbilities();

    private final int maxLevel;
    private final Map<Integer, int[]> abilitiesByLevel;

    public MobLevels(int maxLevel, Map<Integer, int[]> abilitiesByLevel) {
        this.maxLevel = Math.max(1, maxLevel);
        this.abilitiesByLevel = abilitiesByLevel;
    }

    /** The highest level a mob can be assigned. */
    public int getMaxLevel() {
        return maxLevel;
    }

    /** The inclusive {min,max} ability count for the given level, or {@code null} if unknown. */
    public int[] getAbilityRange(int level) {
        return abilitiesByLevel.get(level);
    }

    /** Rolls an inclusive ability count for a configured level. */
    public int rollAbilityCount(int level, Random random) {
        int[] range = getAbilityRange(level);
        if (range == null) {
            throw new IllegalArgumentException("No ability range configured for level " + level);
        }
        return range[0] + random.nextInt(range[1] - range[0] + 1);
    }

    /**
     * Derives a level from an ability count, picking the lowest level whose ability range reaches
     * the count (e.g. with the default ranges a 4-ability mob is level 2). Counts above every range
     * are clamped to {@link #getMaxLevel()}, and counts at or below zero clamp to level 1.
     */
    public int deriveLevelFromAbilityCount(int abilityCount) {
        if (abilityCount <= 0) {
            return 1;
        }
        for (int level = 1; level <= maxLevel; level++) {
            int[] range = abilitiesByLevel.get(level);
            if (range == null) {
                continue;
            }
            if (abilityCount <= range[1]) {
                return level;
            }
        }
        return maxLevel;
    }

    /**
     * Parses an ability range value such as {@code "1"} or {@code "3-5"} into an inclusive
     * {min,max} pair. Returns {@code null} when the value is missing or malformed.
     */
    public static int[] parseRange(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.contains("-")) {
            String[] parts = trimmed.split("-", 2);
            try {
                int min = Integer.parseInt(parts[0].trim());
                int max = Integer.parseInt(parts[1].trim());
                return new int[] {min, max};
            } catch (NumberFormatException e) {
                return null;
            }
        }
        try {
            int count = Integer.parseInt(trimmed);
            return new int[] {count, count};
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** A mutable copy of the built-in default level to ability range mapping. */
    public static Map<Integer, int[]> defaultAbilitiesByLevel() {
        return new LinkedHashMap<>(DEFAULT_ABILITIES);
    }

    /**
     * Builds the level mapping from raw configuration values, falling back to the built-in defaults
     * for any key that is missing or malformed. This is what lets old config.yml files (which have
     * no {@code levels} section at all) keep working without edits.
     *
     * @param configuredMaxLevel the {@code levels.maxLevel} value, or {@code null} when not set
     * @param rawAbilities a map of level to its raw ability range string (e.g. {@code 3 -> "3-5"});
     *     missing levels use the built-in default range
     */
    public static MobLevels fromConfig(
            Integer configuredMaxLevel, Map<Integer, String> rawAbilities) {
        int maxLevel = configuredMaxLevel != null ? configuredMaxLevel : DEFAULT_MAX_LEVEL;
        Map<Integer, int[]> abilities = defaultAbilitiesByLevel();
        if (rawAbilities != null) {
            for (Map.Entry<Integer, String> entry : rawAbilities.entrySet()) {
                int[] range = parseRange(entry.getValue());
                if (range != null) {
                    abilities.put(entry.getKey(), range);
                }
            }
        }
        return new MobLevels(maxLevel, abilities);
    }

    private static Map<Integer, int[]> buildDefaultAbilities() {
        Map<Integer, int[]> abilities = new LinkedHashMap<>();
        abilities.put(1, new int[] {1, 1});
        for (int level = 2; level <= 5; level++) {
            abilities.put(level, new int[] {3, 5});
        }
        for (int level = 6; level <= 10; level++) {
            abilities.put(level, new int[] {5, 8});
        }
        for (int level = 11; level <= DEFAULT_MAX_LEVEL; level++) {
            abilities.put(level, new int[] {8, 12});
        }
        return abilities;
    }
}
