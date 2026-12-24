// Ported from linuxdoom-1.10/p_setup.c (the end of P_SetupLevel) and p_tick.c (P_Ticker)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

import doom.math.Random;
import java.util.Collections;
import java.util.List;

/** A level that is being played, with all that lives in it. In the original these are global variables. */
public final class World {

    private final Level level;

    /** P_Random: the numbers of the simulation. */
    private final Random random = new Random();

    private final List<MapObject> objects;
    private final Thinkers thinkers = new Thinkers();

    /** Puts in a level its things and then its special sectors: in this order they take their random numbers. */
    public World(Level level) {
        this.level = level;
        this.objects = MapObject.spawnAll(level, random);
        Specials.spawnAll(this);
    }

    /** One tic. */
    public void update() {
        // In the original the things are thinkers too, the first ones of the list
        MapObject.updateAll(objects);
        thinkers.run(this);
    }

    public Level level() {
        return level;
    }

    public Random random() {
        return random;
    }

    public List<MapObject> objects() {
        return Collections.unmodifiableList(objects);
    }

    public Thinkers thinkers() {
        return thinkers;
    }
}
