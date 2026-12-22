package doom.play;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import doom.math.Angle;
import doom.math.Fixed;
import doom.testsupport.TwoRooms;
import doom.wad.WadFile;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("play")
class MapObjectTest {

    @Test
    void putsTheThingsOnTheFloor() {
        Level level = MapLoader.load(
                new WadFile(new TwoRooms()
                        .thing(96, 32, 100, 2028, 7) // a lamp in the second room
                        .thing(32, 32, 0, 15, 2) // a dead player, only in the medium skill
                        .thing(32, 32, 0, 2035, 5) // a barrel, but not in the medium skill
                        .thing(32, 32, 0, 2035, 7 | 16) // only with several players
                        .thing(32, 32, 0, 9999, 7) // unknown
                        .build()),
                "E1M1");

        // The start of the player is not one of them
        List<MapObject> objects = MapObject.spawnAll(level);
        assertEquals(2, objects.size());

        MapObject lamp = objects.get(0);
        assertEquals(Fixed.fromInt(96), lamp.x());
        assertEquals(Fixed.fromInt(32), lamp.y());
        assertEquals(Fixed.fromInt(8), lamp.z()); // the floor of the second room
        assertEquals(Angle.ANG90, lamp.angle()); // 100 degrees are 90
        assertEquals("COLU", lamp.sprite());
        assertEquals(0, lamp.frame());
        assertTrue(lamp.bright());
        assertSame(level.sectors().get(1), lamp.sector());

        assertEquals(13, objects.get(1).frame()); // N
        assertFalse(objects.get(1).bright());
    }
}
