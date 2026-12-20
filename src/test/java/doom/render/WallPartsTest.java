package doom.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import doom.math.Fixed;
import doom.play.MapLoader;
import doom.play.Seg;
import doom.testsupport.TwoRooms;
import doom.wad.WadFile;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("render")
class WallPartsTest {

    private static final int EYES = Fixed.fromInt(40);

    /** Seg 0 is the wall of the first room, seg 1 the step seen from it. */
    private static Seg seg(TwoRooms rooms, int number) {
        return MapLoader.load(new WadFile(rooms.build()), "E1M1").segs().get(number);
    }

    private static WallParts partsOf(Seg seg, int eyes) {
        return WallParts.of(seg, seg.frontSector(), eyes);
    }

    @Test
    void aLineWithOneSideHasOnlyAMiddle() {
        WallParts parts = partsOf(seg(new TwoRooms(), 0), EYES);
        assertTrue(parts.hasMiddle());
        assertFalse(parts.hasUpper());
        assertFalse(parts.hasLower());
        assertTrue(parts.marksCeiling());
        assertTrue(parts.marksFloor());
        assertEquals(Fixed.fromInt(88), parts.top());
        assertEquals(Fixed.fromInt(-40), parts.bottom());
    }

    @Test
    void aStepHasALowerWallAndAnUpperOneOnlyWithItsTexture() {
        WallParts parts = partsOf(seg(new TwoRooms(), 1), EYES);
        assertFalse(parts.hasMiddle());
        assertTrue(parts.hasLower());
        assertFalse(parts.hasUpper()); // the ceiling behind is lower, but there is no texture for it
        assertEquals(Fixed.fromInt(32), parts.high());
        assertEquals(Fixed.fromInt(-32), parts.low());

        assertTrue(partsOf(seg(new TwoRooms().stepUpper("BRICK1"), 1), EYES).hasUpper());
    }

    @Test
    void theSkyGoesOnOverALowerOne() {
        WallParts parts = partsOf(seg(new TwoRooms().firstCeiling("F_SKY1").stepUpper("BRICK1"), 1), EYES);
        assertEquals(parts.high(), parts.top());
        assertFalse(parts.hasUpper());
    }

    @Test
    void doesNotMarkAFloorOrACeilingSeenFromBehind() {
        Seg wall = seg(new TwoRooms(), 0);
        WallParts under = partsOf(wall, Fixed.fromInt(-10)); // the eyes under the floor
        assertFalse(under.marksFloor());
        assertTrue(under.marksCeiling());

        WallParts over = partsOf(wall, Fixed.fromInt(200)); // and over the ceiling
        assertTrue(over.marksFloor());
        assertFalse(over.marksCeiling());
    }
}
