package jacob_vejvoda.infernal_mobs.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class CommandUtilsTest {

    @Test
    void spawnHereAbilitySuggestionsExcludeNumbersAndOneUp() {
        List<String> choices = List.of("1", "10", "1up", "20", "5", "archer", "armoured");

        assertEquals(
                List.of("archer", "armoured"), CommandUtils.filterSpawnHereAbilities(choices, ""));
    }
}
