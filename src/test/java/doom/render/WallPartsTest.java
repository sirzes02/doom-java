package doom.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import doom.math.Fixed;
import doom.play.MapLoader;
import doom.play.Seg;
import doom.testsupport.TwoRooms;
import doom.wad.MapLineDef;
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
        return WallParts.of(seg, seg.frontSector(), eyes, TwoRooms.textures());
    }

    @Test
    void aLineWithOneSideHasOnlyAMiddle() {
        WallParts parts = partsOf(seg(new TwoRooms(), 0), EYES);
        assertTrue(parts.middle().isPresent());
        assertTrue(parts.upper().isEmpty());
        assertTrue(parts.lower().isEmpty());
        assertTrue(parts.marksCeiling());
        assertTrue(parts.marksFloor());
        assertEquals(Fixed.fromInt(88), parts.top());
        assertEquals(Fixed.fromInt(-40), parts.bottom());
        // Hanging from the ceiling
        assertEquals(parts.top(), parts.middle().orElseThrow().textureTop());
    }

    @Test
    void aStepHasALowerWallAndAnUpperOneOnlyWithItsTexture() {
        WallParts parts = partsOf(seg(new TwoRooms(), 1), EYES);
        assertTrue(parts.middle().isEmpty());
        assertTrue(parts.lower().isPresent());
        assertTrue(parts.upper().isEmpty()); // the ceiling behind is lower, but there is no texture for it
        assertEquals(Fixed.fromInt(32), parts.high());
        assertEquals(Fixed.fromInt(-32), parts.low());

        assertTrue(
                partsOf(seg(new TwoRooms().stepUpper("DOOR"), 1), EYES).upper().isPresent());
    }

    @Test
    void theSkyGoesOnOverALowerOne() {
        WallParts parts = partsOf(seg(new TwoRooms().firstCeiling("F_SKY1").stepUpper("DOOR"), 1), EYES);
        assertEquals(parts.high(), parts.top());
        assertTrue(parts.upper().isEmpty());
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

    @Test
    void aGratingHangsFromTheLowerCeilingOrStandsOnTheHigherFloor() {
        assertTrue(partsOf(seg(new TwoRooms(), 1), EYES).masked().isEmpty());

        // The ceilings are at 128 and 72, and the floors at 0 and 8
        TwoRooms rooms = new TwoRooms().stepMiddle("GRATING");
        assertEquals(
                Fixed.fromInt(32),
                partsOf(seg(rooms, 1), EYES).masked().orElseThrow().textureTop());
        // 8 + 32 of the texture: its first row at the eyes
        rooms.stepFlags(MapLineDef.LOWER_UNPEGGED);
        assertEquals(0, partsOf(seg(rooms, 1), EYES).masked().orElseThrow().textureTop());
    }
}
