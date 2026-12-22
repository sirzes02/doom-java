package doom.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import doom.math.Fixed;
import doom.testsupport.TextureWad;
import doom.testsupport.WadBuilder;
import doom.wad.WadFile;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("render")
class SpriteFramesTest {

    /**
     * Sprites with these names, all of two columns, "a" and "b", with the thing 1 from the left and 5 under the top.
     */
    private static SpriteFrames load(String... names) {
        Map<String, byte[]> sprites = new HashMap<>();

        for (String name : names) {
            sprites.put(name, TextureWad.sprite(1, 5, "a", "b"));
        }

        return new SpriteFrames(new WadFile(TextureWad.wad(List.of(), List.of(), Map.of(), sprites)));
    }

    @Test
    void findsAPictureWithItsPlace() {
        SpriteFrames sprites = load("BAR1A0", "BAR1B0");
        SpriteSide side = sprites.find("BAR1", 1, 0);
        assertFalse(side.flipped());
        assertEquals(Fixed.fromInt(2), side.picture().width());
        assertEquals(Fixed.fromInt(1), side.picture().left());
        assertEquals(Fixed.fromInt(5), side.picture().top());
        assertEquals('b', side.picture().column(1).get(0).pixel(0));

        // Side 0 is for all the sides
        assertSame(side, sprites.find("BAR1", 1, 7));
        assertThrows(IllegalArgumentException.class, () -> sprites.find("BAR1", 2, 0));
        assertThrows(IllegalArgumentException.class, () -> sprites.find("TROO", 0, 0));
    }

    @Test
    void usesAPictureForTwoSides() {
        SpriteFrames sprites = load("TROOA1", "TROOA2A8", "TROOA3A7", "TROOA4A6", "TROOA5");
        assertFalse(sprites.find("TROO", 0, 1).flipped());
        assertTrue(sprites.find("TROO", 0, 7).flipped());
        assertSame(
                sprites.find("TROO", 0, 1).picture(), sprites.find("TROO", 0, 7).picture());
        assertNotSame(
                sprites.find("TROO", 0, 0).picture(), sprites.find("TROO", 0, 1).picture());
    }

    @Test
    void needsItsMarksGoodNamesAndWholeFrames() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SpriteFrames(
                        new WadFile(new WadBuilder().lump("S_START", "").build())));
        assertThrows(
                IllegalArgumentException.class,
                () -> new SpriteFrames(
                        new WadFile(new WadBuilder().lump("S_END", "").build())));
        assertThrows(IllegalArgumentException.class, () -> load("TROO")); // without frame and side
        assertThrows(IllegalArgumentException.class, () -> load("TROOA9")); // there is no side 9
        assertThrows(IllegalArgumentException.class, () -> load("TROOA1")); // only one side
        assertThrows(IllegalArgumentException.class, () -> load("BAR1A0", "BAR1A1")); // two pictures for side 1
        assertThrows(IllegalArgumentException.class, () -> load("BAR1A0", "BAR1C0")); // no frame B
    }
}
