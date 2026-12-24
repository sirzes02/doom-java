// Ported from linuxdoom-1.10/p_setup.c (the end of P_SetupLevel) and p_tick.c (P_Ticker)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

import doom.math.Fixed;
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

    /** linespeciallist: the walls that scroll. */
    private final List<Side> scrollingSides;

    /** leveltime: how many tics have passed. */
    private int tic;

    /** Puts in a level its things and then its special sectors: in this order they take their random numbers. */
    public World(Level level) {
        this.level = level;
        this.objects = MapObject.spawnAll(level, random);
        Specials.spawnAll(this);
        this.scrollingSides = Specials.scrollingSides(level);
    }

    /** One tic. */
    public void update() {
        // In the original the things are thinkers too, the first ones of the list
        MapObject.updateAll(objects);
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
        return objects.stream()
                .filter(object -> object.kind() == ObjectKind.PLAYER)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("the map has no place for the player"));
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
