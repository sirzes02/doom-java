package doom.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("render")
class AnimationsTest {

    private static final List<Animations.Names> ACID = List.of(new Animations.Names("ACID1", "ACID3"));

    /** What is seen instead of each number. */
    private static List<Integer> seen(Animations animations, int count) {
        return IntStream.range(0, count).map(animations::current).boxed().toList();
    }

    @Test
    void changeEvery8Tics() {
        Animations animations = new Animations(Map.of("ACID1", 3, "ACID2", 4, "ACID3", 5), 7, ACID);
        assertEquals(List.of(0, 1, 2, 3, 4, 5, 6), seen(animations, 7)); // before the first tic
        animations.update(7);
        assertEquals(List.of(0, 1, 2, 3, 4, 5, 6), seen(animations, 7));
        animations.update(8);
        assertEquals(List.of(0, 1, 2, 4, 5, 3, 6), seen(animations, 7));
        animations.update(16);
        assertEquals(List.of(0, 1, 2, 5, 3, 4, 6), seen(animations, 7));
        animations.update(24);
        assertEquals(List.of(0, 1, 2, 3, 4, 5, 6), seen(animations, 7));
    }

    @Test
    void canStartWithAnotherPicture() {
        // Like in the original: 4 is not a multiple of 3
        Animations animations = new Animations(Map.of("ACID1", 4, "ACID3", 6), 7, ACID);
        animations.update(0);
        assertEquals(List.of(0, 1, 2, 3, 5, 6, 4), seen(animations, 7));
    }

    @Test
    void ignoreWhatTheWadDoesNotHave() {
        Animations animations = new Animations(Map.of("FLOOR", 0), 1, ACID);
        animations.update(8);
        assertEquals(0, animations.current(0));
    }

    @Test
    void needTheEndOfEachCycle() {
        assertThrows(IllegalArgumentException.class, () -> new Animations(Map.of("ACID1", 1), 2, ACID));
        assertThrows(IllegalArgumentException.class, () -> new Animations(Map.of("ACID1", 1, "ACID3", 0), 2, ACID));
    }
}
