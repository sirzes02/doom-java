// Ported from linuxdoom-1.10/p_spec.h and p_spec.c
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

import java.util.ArrayList;
import java.util.List;

/** What some sectors and walls do by themselves. For now, the lights and the walls that scroll. */
public final class Specials {

    /** FASTDARK: how many tics a fast strobe is dark. */
    private static final int FAST_DARK = 15;

    /** SLOWDARK: the same for a slow one, a second. */
    private static final int SLOW_DARK = 35;

    /** The special of a line whose front side scrolls. */
    private static final int SCROLLING_WALL = 48;

    private Specials() {}

    /** P_SpawnSpecials: starts what the special sectors do. The numbers are those of the maps. */
    static void spawnAll(World world) {
        for (Sector sector : world.level().sectors()) {
            switch (sector.special()) {
                case 1 -> SectorLights.spawnFlash(world, sector);
                case 2 -> SectorLights.spawnStrobe(world, sector, FAST_DARK, false);
                case 3 -> SectorLights.spawnStrobe(world, sector, SLOW_DARK, false);
                case 4 -> {
                    SectorLights.spawnStrobe(world, sector, FAST_DARK, false);
                    sector.setSpecial(4); // its floor still has to hurt
                }
                case 8 -> SectorLights.spawnGlow(world, sector);
                case 12 -> SectorLights.spawnStrobe(world, sector, SLOW_DARK, true);
                case 13 -> SectorLights.spawnStrobe(world, sector, FAST_DARK, true);
                case 17 -> SectorLights.spawnFireFlicker(world, sector);
                default -> {
                    // 9 is a secret, and 10 and 14 are doors. The rest act on the player who is there
                }
            }
        }
    }

    /** P_SpawnSpecials, its second part: the sides that scroll. */
    static List<Side> scrollingSides(Level level) {
        List<Side> sides = new ArrayList<>();

        for (Line line : level.lines()) {
            if (line.special() == SCROLLING_WALL && line.front() != null) {
                sides.add(line.front());
            }
        }

        return sides;
    }

    /** getNextSector: the sector on the other side of a line, or null if there is none. */
    static Sector sectorAcross(Line line, Sector sector) {
        if (!line.isTwoSided()) {
            return null;
        }

        Sector front = line.front().sector();

        return front == sector ? line.back().sector() : front;
    }

    /** P_FindMinSurroundingLight: the lowest light of a sector and those around it. */
    static int lowestLightAround(Sector sector) {
        int lowest = sector.lightLevel();

        for (Line line : sector.lines()) {
            Sector other = sectorAcross(line, sector);

            if (other != null) {
                lowest = Math.min(lowest, other.lightLevel());
            }
        }

        return lowest;
    }
}
