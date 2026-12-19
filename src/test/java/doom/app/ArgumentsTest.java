package doom.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("app")
class ArgumentsTest {

    @Test
    void findsANameInUpperOrLowerCase() {
        Arguments arguments = Arguments.of("-NoMonsters");
        assertTrue(arguments.has("-nomonsters"));
        assertFalse(arguments.has("-fast"));
        assertFalse(arguments.has("-nomonster"));
    }

    @Test
    void anEmptyCommandLineHasNothing() {
        assertFalse(Arguments.of().has("-nomonsters"));
    }

    @Test
    void givesTheValueAfterAName() {
        Arguments arguments = Arguments.of("-skill", "4", "-warp");
        assertEquals(Optional.of("4"), arguments.valueAfter("-skill"));
        assertEquals(Optional.empty(), arguments.valueAfter("-warp"));
        assertEquals(Optional.empty(), arguments.valueAfter("-episode"));
    }

    @Test
    void keepsItsOwnCopyOfTheValues() {
        List<String> values = new ArrayList<>(List.of("-fast"));
        Arguments arguments = new Arguments(values);
        values.add("-respawn");

        assertFalse(arguments.has("-respawn"));
        List<String> copy = arguments.values();
        assertThrows(UnsupportedOperationException.class, () -> copy.add("-respawn"));
    }

    @Test
    void comparesByItsValues() {
        assertEquals(Arguments.of("-fast"), Arguments.of("-fast"));
    }
}
