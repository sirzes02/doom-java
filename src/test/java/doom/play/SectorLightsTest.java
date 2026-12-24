package doom.play;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import doom.testsupport.TwoRooms;
import doom.wad.WadFile;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** The random table starts with 8, 109, 220, 222 and 241. The player, who is always there, takes the first one. */
@Tag("play")
class SectorLightsTest {

    /** The second room is special and has a light of 200. */
    private static World world(int special, int lightAround) {
        TwoRooms rooms = new TwoRooms().firstLight(lightAround).secondLight(200).secondSpecial(special);
        return new World(MapLoader.load(new WadFile(rooms.build()), "E1M1"));
    }

    private static World world(int special) {
        return world(special, 160);
    }

    private static Sector secondRoom(World world) {
        return world.level().sectors().get(1);
    }

    /** The light of the second room after each tic. */
    private static List<Integer> lights(World world, int tics) {
        List<Integer> lights = new ArrayList<>();

        for (int i = 0; i < tics; i++) {
            world.update();
            lights.add(secondRoom(world).lightLevel());
        }

        return lights;
    }

    /** The lights one after another, each with how many tics it lasts: "160x35". */
    private static String lengths(World world, int tics) {
        List<String> lengths = new ArrayList<>();
        int length = 0;
        List<Integer> lights = lights(world, tics);

        for (int i = 0; i < tics; i++) {
            length++;

            if (i == tics - 1 || !lights.get(i).equals(lights.get(i + 1))) {
                lengths.add(lights.get(i) + "x" + length);
                length = 0;
            }
        }

        return String.join(" ", lengths);
    }

    @Test
    void looksAtTheOtherSideOfTheLines() {
        Level level = world(0).level();
        Sector first = level.sectors().get(0);
        Sector second = level.sectors().get(1);
        Line step = level.lines().get(1);
        assertSame(second, Specials.sectorAcross(step, first));
        assertSame(first, Specials.sectorAcross(step, second));
        assertNull(Specials.sectorAcross(level.lines().get(0), first));
        assertEquals(160, Specials.lowestLightAround(second));
        assertEquals(160, Specials.lowestLightAround(first)); // its own
    }

    @Test
    void aGlowGoesDownAndUp() {
        World world = world(8);
        assertEquals(0, secondRoom(world).special());
        assertEquals(List.of(192, 184, 176, 168, 168, 176, 184, 192, 192, 184), lights(world, 10));
    }

    @Test
    void aStrobeIsBrightFor5Tics() {
        assertEquals("160x35 200x5 160x35 200x5", lengths(world(12), 80));
        assertEquals("160x15 200x5 160x15 200x5", lengths(world(13), 40));
        // With the same light around, it goes completely dark
        assertEquals("0x35 200x5", lengths(world(12, 200), 40));
    }

    @Test
    void someStrobesStartAtAnyMoment() {
        // 109 & 7 is 5: the first change is in the tic 6
        assertEquals("200x5 160x15 200x5", lengths(world(2), 25));
        assertEquals("200x5 160x35 200x5", lengths(world(3), 45));

        World slime = world(4);
        assertEquals(4, secondRoom(slime).special()); // it still hurts
        assertEquals("200x5 160x15 200x5", lengths(slime, 25));
    }

    @Test
    void aFlashGoesOffForAMoment() {
        // 109 & 64 is 64, 220 & 7 is 4, 222 & 64 is 64 and 241 & 7 is 1
        assertEquals("200x64 160x5 200x65 160x2", lengths(world(1), 136));
    }

    @Test
    void aFireChangesEvery4Tics() {
        // With & 3, the numbers are 1, 0, 2 and 1, times 16. The last one would be 184, but from 176 it stays dark
        assertEquals("200x3 184x4 200x4 176x8", lengths(world(17), 19));
    }
}
