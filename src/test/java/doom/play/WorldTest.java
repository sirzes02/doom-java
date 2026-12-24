package doom.play;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import doom.math.Fixed;
import doom.testsupport.TwoRooms;
import doom.wad.WadFile;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("play")
class WorldTest {

    private static World load(byte[] wad) {
        return new World(MapLoader.load(new WadFile(wad), "E1M1"));
    }

    @Test
    void startsWithTheThingsOfTheMap() {
        World world = load(TwoRooms.wad());
        assertEquals(List.of(world.player()), world.level().sectors().get(0).objects());
        assertEquals(Fixed.fromInt(16), world.player().y());
    }

    @Test
    void needsAPlayerToMoveIt() {
        World world = load(TwoRooms.wad("THINGS"));
        assertThrows(IllegalStateException.class, world::player);
    }

    @Test
    void forgetsAThingThatEnds() {
        World world = load(TwoRooms.wad());
        Sector room = world.level().sectors().get(1);
        // The smoke of a shot lasts 16 tics
        MapObject smoke = new MapObject(ObjectKind.PUFF, Fixed.fromInt(96), Fixed.fromInt(32), 0, 0, room);
        world.add(smoke);

        for (int i = 0; i < 15; i++) {
            world.update();
        }

        assertEquals(List.of(smoke), room.objects());
        world.update();
        assertEquals(List.of(), room.objects());
        assertTrue(smoke.isRemoved());
    }

    @Test
    void scrollsTheWallsWithTheSpecial48() {
        TwoRooms rooms = new TwoRooms().wallSpecial(48).wallOffsets(5, 3);
        World world = load(rooms.build());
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
