// Ported from linuxdoom-1.10/r_defs.h (sector_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A part of the map with the same floor, ceiling and light. It is a class and not a record because it changes during
 * the game, and because two sectors with the same values are still two sectors. The original keeps the number of each
 * flat instead of its name.
 */
public final class Sector {

    /** skyflatnum: a ceiling with this flat is the open sky. */
    public static final String SKY_FLAT = "F_SKY1";

    private final int floorHeight;
    private final int ceilingHeight;
    private final String floorPicture;
    private final String ceilingPicture;
    private final int tag;
    private final List<Line> lines = new ArrayList<>();
    private final List<MapObject> objects = new ArrayList<>();

    private int lightLevel;
    private int special;

    /** Heights are in fixed point. */
    public Sector(
            int floorHeight,
            int ceilingHeight,
            String floorPicture,
            String ceilingPicture,
            int lightLevel,
            int special,
            int tag) {
        this.floorHeight = floorHeight;
        this.ceilingHeight = ceilingHeight;
        this.floorPicture = floorPicture;
        this.ceilingPicture = ceilingPicture;
        this.lightLevel = lightLevel;
        this.special = special;
        this.tag = tag;
    }

    /** In fixed point. */
    public int floorHeight() {
        return floorHeight;
    }

    /** In fixed point. */
    public int ceilingHeight() {
        return ceilingHeight;
    }

    /** The name of its floor's flat. */
    public String floorPicture() {
        return floorPicture;
    }

    /** The name of its ceiling's flat. */
    public String ceilingPicture() {
        return ceilingPicture;
    }

    public boolean hasSky() {
        return ceilingPicture.equals(SKY_FLAT);
    }

    /** From 0, dark, to 255. */
    public int lightLevel() {
        return lightLevel;
    }

    public void setLightLevel(int lightLevel) {
        this.lightLevel = lightLevel;
    }

    /** What it does: blink, hurt, be a secret... 0 for nothing. */
    public int special() {
        return special;
    }

    public void setSpecial(int special) {
        this.special = special;
    }

    /** The lines with the same number act on it. */
    public int tag() {
        return tag;
    }

    /** The lines that have it on one side or on both. */
    public List<Line> lines() {
        return Collections.unmodifiableList(lines);
    }

    /** thinglist: the things that are in it and can be seen. The last one that came is the first. */
    public List<MapObject> objects() {
        return Collections.unmodifiableList(objects);
    }

    /** Only for MapObject, which knows when it comes and goes. */
    void addObject(MapObject object) {
        objects.addFirst(object);
    }

    void removeObject(MapObject object) {
        objects.remove(object);
    }

    /** Only for MapLoader: a line needs its sectors first, so they get their lines later. */
    void addLine(Line line) {
        lines.add(line);
    }
}
