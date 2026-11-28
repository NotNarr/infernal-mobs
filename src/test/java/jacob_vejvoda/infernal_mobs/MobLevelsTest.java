package jacob_vejvoda.infernal_mobs;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

class MobLevelsTest {

    private MobLevels defaults() {
        return new MobLevels(MobLevels.DEFAULT_MAX_LEVEL, MobLevels.defaultAbilitiesByLevel());
    }

    @Test
    void parseRangeParsesSingleValue() {
        assertArrayEquals(new int[] {1, 1}, MobLevels.parseRange("1"));
    }

    @Test
    void parseRangeParsesRangeWithWhitespace() {
        assertArrayEquals(new int[] {3, 5}, MobLevels.parseRange("3-5"));
        assertArrayEquals(new int[] {8, 12}, MobLevels.parseRange(" 8 - 12 "));
    }

    @Test
    void parseRangeRejectsInvalidInput() {
        assertNull(MobLevels.parseRange(null));
        assertNull(MobLevels.parseRange(""));
        assertNull(MobLevels.parseRange("abc"));
        assertNull(MobLevels.parseRange("3-"));
    }

    @Test
    void defaultAbilitiesMatchSpecification() {
        Map<Integer, int[]> abilities = MobLevels.defaultAbilitiesByLevel();
        assertArrayEquals(new int[] {1, 1}, abilities.get(1));
        assertArrayEquals(new int[] {3, 5}, abilities.get(2));
        assertArrayEquals(new int[] {3, 5}, abilities.get(5));
        assertArrayEquals(new int[] {5, 8}, abilities.get(6));
        assertArrayEquals(new int[] {5, 8}, abilities.get(10));
        assertArrayEquals(new int[] {8, 12}, abilities.get(11));
        assertArrayEquals(new int[] {8, 12}, abilities.get(20));
    }

    @Test
    void deriveLevelPicksLowestLevelWhoseRangeContainsCount() {
        MobLevels levels = defaults();
        assertEquals(1, levels.deriveLevelFromAbilityCount(1));
        assertEquals(2, levels.deriveLevelFromAbilityCount(4)); // within level 2's 3-5 range
        assertEquals(6, levels.deriveLevelFromAbilityCount(8)); // within level 6's 5-8 range
        assertEquals(11, levels.deriveLevelFromAbilityCount(12)); // within level 11's 8-12 range
    }

    @Test
    void deriveLevelClampsOutsideKnownRanges() {
        MobLevels levels = defaults();
        assertEquals(1, levels.deriveLevelFromAbilityCount(0));
        assertEquals(2, levels.deriveLevelFromAbilityCount(2)); // below 3-5 -> next level
        assertEquals(levels.getMaxLevel(), levels.deriveLevelFromAbilityCount(99));
    }

    @Test
    void fromConfigFallsBackToBuiltInDefaultsWhenNothingIsConfigured() {
        MobLevels levels = MobLevels.fromConfig(null, Map.of());
        assertEquals(MobLevels.DEFAULT_MAX_LEVEL, levels.getMaxLevel());
        assertEquals(1, levels.deriveLevelFromAbilityCount(1));
        assertEquals(2, levels.deriveLevelFromAbilityCount(4));
        assertEquals(6, levels.deriveLevelFromAbilityCount(8));
        assertEquals(11, levels.deriveLevelFromAbilityCount(12));
    }

    @Test
    void fromConfigAppliesConfiguredLevelsAndKeepsDefaultsForTheRest() {
        Map<Integer, String> raw = new HashMap<>();
        raw.put(1, "2");
        raw.put(2, "4-6");

        MobLevels levels = MobLevels.fromConfig(null, raw);

        assertArrayEquals(new int[] {2, 2}, levels.getAbilityRange(1));
        assertArrayEquals(new int[] {4, 6}, levels.getAbilityRange(2));
        // A level that was not overridden keeps its built-in default.
        assertArrayEquals(new int[] {5, 8}, levels.getAbilityRange(6));
    }

    @Test
    void fromConfigRespectsConfiguredMaxLevel() {
        MobLevels levels = MobLevels.fromConfig(5, Map.of());
        assertEquals(5, levels.getMaxLevel());
        assertEquals(5, levels.deriveLevelFromAbilityCount(99));
    }

    @Test
    void fromConfigIgnoresMalformedRanges() {
        Map<Integer, String> raw = new HashMap<>();
        raw.put(1, "not-a-range");

        MobLevels levels = MobLevels.fromConfig(null, raw);

        assertArrayEquals(new int[] {1, 1}, levels.getAbilityRange(1));
    }

    @Test
    void getAbilityRangeAndMaxLevelReflectConfiguration() {
        MobLevels levels =
                new MobLevels(
                        3,
                        Map.of(
                                1, new int[] {1, 1},
                                2, new int[] {2, 4},
                                3, new int[] {5, 9}));
        assertEquals(3, levels.getMaxLevel());
        assertArrayEquals(new int[] {2, 4}, levels.getAbilityRange(2));
        assertNull(levels.getAbilityRange(99));
    }

    @Test
    void rollAbilityCountStaysWithinTheSelectedLevelsConfiguredRange() {
        MobLevels levels = defaults();
        Random random = new Random(21);

        for (int i = 0; i < 100; i++) {
            int count = levels.rollAbilityCount(20, random);
            assertTrue(count >= 8 && count <= 12);
        }
    }
}
