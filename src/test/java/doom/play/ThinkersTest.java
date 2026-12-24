package doom.play;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import doom.testsupport.TwoRooms;
import doom.wad.WadFile;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("play")
class ThinkersTest {

    private final World world = new World(MapLoader.load(new WadFile(TwoRooms.wad()), "E1M1"));
    private final StringBuilder text = new StringBuilder();

    /** Writes its letter each time it thinks. */
    private class Writer extends Thinker {

        private final char letter;

        Writer(char letter) {
            this.letter = letter;
        }

        @Override
        protected void think(World world) {
            text.append(letter);
        }
    }

    @Test
    void runInOrderWithTheNewOnesAtTheEnd() {
        world.thinkers().add(new Writer('a') {
            private boolean added;

            @Override
            protected void think(World world) {
                super.think(world);

                if (!added) {
                    world.thinkers().add(new Writer('c'));
                    added = true;
                }
            }
        });
        world.thinkers().add(new Writer('b'));

        world.update();
        assertEquals("abc", text.toString()); // the new one, in the same tic
        world.update();
        assertEquals("abcabc", text.toString());
    }

    @Test
    void forgetTheOnesThatAreRemoved() {
        Thinker first = new Writer('a');
        world.thinkers().add(first);
        world.thinkers().add(new Writer('b'));

        world.update();
        first.remove();
        assertTrue(first.isRemoved());
        world.update();
        world.update();
        assertEquals("abbb", text.toString()); // the one after it does not lose its turn
    }
}
