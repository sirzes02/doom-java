package doom.math;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("math")
class RandomTest {

    @Test
    void startsAtTheSecondNumberOfTheTable() {
        Random random = new Random();
        assertEquals(8, random.next());
        assertEquals(109, random.next());
        assertEquals(220, random.next());
    }

    @Test
    void goesBackToTheStartAfter256Numbers() {
        Random random = new Random();
        int sum = 0;
        for (int i = 0; i < 255; i++) {
            sum += random.next();
        }
        assertEquals(32986, sum, "the sum of the whole table: a mistyped number changes it");
        assertEquals(0, random.next());
        assertEquals(8, random.next());
    }

    @Test
    void resetRepeatsTheSequence() {
        Random random = new Random();
        random.next();
        random.next();
        random.reset();
        assertEquals(8, random.next());
    }

    @Test
    void eachRandomAdvancesOnItsOwn() {
        Random play = new Random();
        Random menu = new Random();
        play.next();
        play.next();
        assertEquals(8, menu.next());
    }
}
