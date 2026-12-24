package doom.play;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import doom.math.Angle;
import doom.math.Fixed;
import doom.testsupport.TwoRooms;
import doom.wad.WadFile;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("play")
class MapLoaderTest {

    private static Level twoRooms() {
        return MapLoader.load(new WadFile(TwoRooms.wad()), "E1M1");
    }

    @Test
    void readsSectorsAndSides() {
        Level level = twoRooms();
        assertEquals(2, level.sectors().size());

        Sector second = level.sectors().get(1);
        assertEquals(Fixed.fromInt(8), second.floorHeight());
        assertEquals(Fixed.fromInt(72), second.ceilingHeight());
        assertEquals("FLAT14", second.floorPicture());
        assertEquals("F_SKY1", second.ceilingPicture());
        assertEquals(255, second.lightLevel());
        assertEquals(7, second.special());
        assertEquals(5, second.tag());
        assertEquals(4, level.sides().size());

        Side secondRoom = level.sides().get(3);
        assertEquals("BROWN1", secondRoom.middleTexture());
        assertEquals(Fixed.fromInt(16), secondRoom.textureOffset());
        assertEquals(Fixed.fromInt(-8), secondRoom.rowOffset());
        assertSame(level.sectors().get(1), secondRoom.sector());
    }

    @Test
    void joinsLinesWithTheirVertexesAndSides() {
        Level level = twoRooms();
        Line wall = level.lines().get(0);
        assertSame(level.vertexes().get(1), wall.end());
        assertEquals("STARTAN3", wall.front().middleTexture());
        assertNull(wall.back());
        assertSame(level.sides().get(2), level.lines().get(1).back());
        assertEquals(11, level.lines().get(2).special());
    }

    @Test
    void joinsSegsWithTheirLinesSidesAndSectors() {
        Level level = twoRooms();
        Seg wall = level.segs().get(0);
        assertEquals("FLOOR4_8", wall.frontSector().floorPicture());
        assertNull(wall.backSector());
        assertEquals(Angle.ANG90, wall.angle());
        assertEquals(Angle.ANG270, level.segs().get(1).angle());

        Seg step = level.segs().get(2); // the step, seen from the second room
        assertSame(level.sides().get(2), step.side());
        assertSame(level.lines().get(1), step.line());
        assertSame(level.sectors().get(1), step.frontSector());
        assertSame(level.sectors().get(0), step.backSector());
    }

    @Test
    void findsTheSectorOfAPoint() {
        Level level = twoRooms();
        assertEquals(
                "FLOOR4_8", level.sectorAt(Fixed.fromInt(32), Fixed.fromInt(32)).floorPicture());
        assertEquals(
                "FLAT14", level.sectorAt(Fixed.fromInt(96), Fixed.fromInt(32)).floorPicture());

        SubSector second = level.subSectors().get(1);
        assertEquals(2, second.segs().size());
        assertSame(level.segs().get(2), second.segs().get(0));
        assertSame(level.sectors().get(1), second.sector());
    }

    @ParameterizedTest
    @ValueSource(strings = {"VERTEXES", "SECTORS", "SIDEDEFS", "LINEDEFS", "SEGS", "BLOCKMAP"})
    void rejectsAMapThatUsesPiecesItDoesNotHave(String emptied) {
        WadFile wad = new WadFile(TwoRooms.wad(emptied));
        assertThrows(IllegalArgumentException.class, () -> MapLoader.load(wad, "E1M1"));
    }

    @Test
    void tellsEachSectorItsLines() {
        Level level = twoRooms();
        List<Line> lines = level.lines();
        assertEquals(List.of(lines.get(0), lines.get(1)), level.sectors().get(0).lines());
        assertEquals(List.of(lines.get(1), lines.get(2)), level.sectors().get(1).lines()); // the step is in both
    }
}
