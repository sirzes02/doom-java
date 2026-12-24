// Ported from linuxdoom-1.10/p_setup.c (the end of P_SetupLevel) and p_tick.c (P_Ticker)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

import doom.math.Fixed;
import doom.math.Random;
import java.util.List;

/** A level that is being played, with all that lives in it. In the original these are global variables. */
public final class World {

    private final Level level;

    /** P_Random: the numbers of the simulation. */
    private final Random random = new Random();

    /** All that does something in each tic: first the things, and then the lights. */
    private final Thinkers thinkers = new Thinkers();

    /** linespeciallist: the walls that scroll. */
    private final List<Side> scrollingSides;

    /** Null if the map has no place for it. */
    private MapObject player;

    /** leveltime: how many tics have passed. */
    private int tic;

    /** Puts in a level its things and then its special sectors: in this order they take their random numbers. */
    public World(Level level) {
        this.level = level;
        MapObject.spawnAll(level, random).forEach(this::add);
        Specials.spawnAll(this);
        this.scrollingSides = Specials.scrollingSides(level);
    }

    /** Puts a thing in the map: from now on it thinks, and it can be seen and hit. */
    public void add(MapObject object) {
        thinkers.add(object);
        object.enterMap(level);

        if (object.kind() == ObjectKind.PLAYER) {
            player = object;
        }
    }

    /** One tic. */
    public void update() {
        thinkers.run(this);

        // P_UpdateSpecials: a column in each tic. After 15 minutes the number overflows, and nothing is noticed
        for (Side side : scrollingSides) {
            side.setTextureOffset(side.textureOffset() + Fixed.FRAC_UNIT);
        }

        tic++;
    }

    /** How many tics have passed. */
    public int tic() {
        return tic;
    }

    /** The thing that the player moves. IllegalStateException if the map has no place for it. */
    public MapObject player() {
        if (player == null) {
            throw new IllegalStateException("the map has no place for the player");
        }

        return player;
    }

    public Level level() {
        return level;
    }

    public Random random() {
        return random;
    }

    public Thinkers thinkers() {
        return thinkers;
    }
}
