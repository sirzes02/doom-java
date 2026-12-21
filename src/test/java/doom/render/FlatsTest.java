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
