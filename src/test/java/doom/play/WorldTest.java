package doom.play;

import static org.junit.jupiter.api.Assertions.assertEquals;

import doom.math.Fixed;
import doom.testsupport.TwoRooms;
import doom.wad.WadFile;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("play")
class WorldTest {

    @Test
    void scrollsTheWallsWithTheSpecial48() {
        TwoRooms rooms = new TwoRooms().wallSpecial(48).wallOffsets(5, 3);
        World world = new World(MapLoader.load(new WadFile(rooms.build()), "E1M1"));
        Side moving = world.level().sides().get(0);
        Side still = world.level().sides().get(3);

        world.update();
        world.update();
        assertEquals(2, world.tic());
        assertEquals(Fixed.fromInt(7), moving.textureOffset()); // a column in each tic
        assertEquals(Fixed.fromInt(3), moving.rowOffset());
        assertEquals(Fixed.fromInt(16), still.textureOffset());
    }
}
