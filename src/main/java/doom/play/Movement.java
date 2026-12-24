// Ported from linuxdoom-1.10/p_map.c (PIT_CheckLine, P_CheckPosition, P_TryMove)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

import doom.math.BoundingBox;
import doom.math.Fixed;
import doom.wad.MapLineDef;
import java.util.Optional;

/** Where things can go. For now only the walls stop them, not the other things. */
public final class Movement {

    /** The highest step that can be gone up, and also the highest drop for a monster. */
    private static final int HIGHEST_STEP = Fixed.fromInt(24);

    private Movement() {}

    /** P_CheckPosition: what a thing would find at a point, without moving it. Empty if a wall stops it. */
    static Optional<Spot> checkPosition(Level level, MapObject object, int x, int y) {
        Sector sector = level.sectorAt(x, y);
        int floor = sector.floorHeight();
        int ceiling = sector.ceilingHeight();
        int lowFloor = floor;

        if (object.has(ObjectFlag.NOCLIP)) {
            return Optional.of(new Spot(sector, floor, ceiling, lowFloor));
        }

        BoundingBox box = BoundingBox.around(x, y, object.radius());
        BlockMap blocks = level.blockMap();

        // A line that is in several blocks is looked at again. The original marks it to avoid it (validcount), but the
        // result is the same
        for (int column = blocks.columnOf(box.left()); column <= blocks.columnOf(box.right()); column++) {
            for (int row = blocks.rowOf(box.bottom()); row <= blocks.rowOf(box.top()); row++) {
                for (Line line : blocks.linesAt(column, row)) {
                    if (!line.crosses(box)) {
                        continue;
                    }

                    if (isWall(line, object)) {
                        return Optional.empty();
                    }

                    Opening opening = line.opening();
                    floor = Math.max(floor, opening.bottom());
                    ceiling = Math.min(ceiling, opening.top());
                    lowFloor = Math.min(lowFloor, opening.lowFloor());
                }
            }
        }

        return Optional.of(new Spot(sector, floor, ceiling, lowFloor));
    }

    /** The middle of PIT_CheckLine: if a line stops a thing, whatever its heights are. */
    private static boolean isWall(Line line, MapObject object) {
        if (line.back() == null) {
            return true;
        }

        if (object.has(ObjectFlag.MISSILE)) {
            return false;
        }

        boolean stopsMonsters = (line.flags() & MapLineDef.BLOCKS_MONSTERS) != 0;

        return (line.flags() & MapLineDef.BLOCKS) != 0 || (stopsMonsters && object.kind() != ObjectKind.PLAYER);
    }

    /**
     * P_TryMove: moves a thing to a point, if it fits there and does not have to go up or down too much. If not, it
     * stays where it was and the result is false.
     */
    public static boolean tryMove(Level level, MapObject object, int x, int y) {
        Optional<Spot> found = checkPosition(level, object, x, y);

        if (found.isEmpty() || !(object.has(ObjectFlag.NOCLIP) || canStand(object, found.get()))) {
            return false;
        }

        object.moveTo(x, y, found.get());
        // Here the original also looks at the special lines that were crossed. They come with the doors and the lifts

        return true;
    }

    /** The rules of P_TryMove about heights. */
    private static boolean canStand(MapObject object, Spot spot) {
        if (spot.ceiling() - spot.floor() < object.height()) {
            return false; // it does not fit
        }

        if (!object.has(ObjectFlag.TELEPORT)
                && (spot.ceiling() - object.z() < object.height() || spot.floor() - object.z() > HIGHEST_STEP)) {
            return false; // it would hit its head, or the step is too high
        }

        // Monsters do not go near a drop
        return object.has(ObjectFlag.DROPOFF)
                || object.has(ObjectFlag.FLOAT)
                || spot.floor() - spot.lowFloor() <= HIGHEST_STEP;
    }
}
