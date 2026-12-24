package doom.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import doom.testsupport.TextureWad;
import doom.testsupport.WadBuilder;
import doom.wad.WadFile;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("render")
class FlatsTest {

    @Test
    void findsAFlatByItsName() {
        Flats flats = new Flats(new WadFile(TextureWad.wad(
                List.of(), List.of(), Map.of("FLOOR1", TextureWad.plainFlat(3), "FLOOR2", TextureWad.plainFlat(4)))));
        assertEquals(3, flats.find("FLOOR1").pixel(0, 0));
        assertEquals(4, flats.find("floor2").pixel(63, 63));
        assertEquals(4, flats.find("FLOOR2").pixel(-1, 64)); // it is repeated
        assertThrows(IllegalArgumentException.class, () -> flats.find("PNAMES")); // not between the marks
        assertThrows(IllegalArgumentException.class, () -> flats.find("NOTHING"));
    }

    /** With these lumps between the marks. Each flat is filled with its number in this list. */
    private static Flats flats(String... names) {
        WadBuilder wad = new WadBuilder().lump("F_START", "");

        for (int i = 0; i < names.length; i++) {
            wad.lump(names[i], names[i].endsWith("_START") ? new byte[0] : TextureWad.plainFlat(i));
        }

        return new Flats(new WadFile(wad.lump("F_END", "").build()));
    }

    @Test
    void changesTheAnimatedOnes() {
        Flats flats = flats("NUKAGE1", "NUKAGE2", "NUKAGE3", "FLOOR1");
        assertEquals(0, flats.find("NUKAGE1").pixel(0, 0));
        flats.update(8);
        assertEquals(1, flats.find("NUKAGE1").pixel(0, 0));
        assertEquals(0, flats.find("NUKAGE3").pixel(0, 0));
        assertEquals(3, flats.find("FLOOR1").pixel(0, 0));
    }

    @Test
    void countsTheMarksInBetween() {
        Flats flats = flats("F1_START", "NUKAGE1", "NUKAGE2", "NUKAGE3");
        assertThrows(IllegalArgumentException.class, () -> flats.find("F1_START"));
        // The mark is the number 0 and the first flat the 1: the cycle starts with the second one
        flats.update(0);
        assertEquals(2, flats.find("NUKAGE1").pixel(0, 0));
    }

    @Test
    void needsItsMarks() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Flats(new WadFile(new WadBuilder().lump("F_START", "").build())));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Flats(new WadFile(new WadBuilder().lump("F_END", "").build())));
    }
}
