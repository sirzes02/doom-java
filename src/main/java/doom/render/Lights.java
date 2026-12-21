// Ported from linuxdoom-1.10/r_data.c (R_InitColormaps) and r_main.c (scalelight, zlight)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.math.Fixed;
import doom.video.Screen;
import doom.wad.WadFile;
import java.nio.ByteBuffer;

/**
 * The COLORMAP lump: the colors of the palette with 32 lights, from 0, as they are, to 31, almost black. There are only
 * 256 colors on the screen, so a darker one has to be looked for among them; id Software did it beforehand.
 */
public final class Lights {

    /** LIGHTLEVELS: the light of a sector, from 0 to 255, is used in 16 steps. */
    public static final int LIGHT_LEVELS = 16;

    /** LIGHTSEGSHIFT: from the light of a sector to its level. */
    public static final int LIGHT_SEG_SHIFT = 4;

    /** NUMCOLORMAPS: the maps of the lights. COLORMAP has two more, for the invulnerability and all black. */
    private static final int MAP_COUNT = 32;

    /** MAXLIGHTSCALE: how many steps of scale there are. Closer than the last one, walls get no lighter. */
    private static final int MAX_LIGHT_SCALE = 48;

    /** LIGHTSCALESHIFT: 16 steps for each unit of scale. */
    private static final int LIGHT_SCALE_SHIFT = 12;

    /** MAXLIGHTZ: how many steps of distance there are. Farther than the last one, floors get no darker. */
    private static final int MAX_LIGHT_Z = 128;

    /** LIGHTZSHIFT: steps of 16 units of distance. */
    private static final int LIGHT_Z_SHIFT = 20;

    /** DISTMAP: one map lighter every 2 steps. */
    private static final int DIST_MAP = 2;

    private final ColorMap[] maps = new ColorMap[MAP_COUNT];

    /** scalelight: the map of each light level at each step of scale, for walls. */
    private final ColorMap[][] scaleLight = new ColorMap[LIGHT_LEVELS][MAX_LIGHT_SCALE];

    /** zlight: the map of each light level at each step of distance, for floors and ceilings. */
    private final ColorMap[][] zLight = new ColorMap[LIGHT_LEVELS][MAX_LIGHT_Z];

    /**
     * R_InitColormaps, and the tables of R_InitLightTables and R_ExecuteSetViewSize. IllegalArgumentException if
     * COLORMAP is missing or too short.
     */
    public Lights(WadFile wad) {
        ByteBuffer data = wad.data("COLORMAP");

        if (data.limit() < MAP_COUNT * ColorMap.SIZE) {
            throw new IllegalArgumentException("damaged COLORMAP");
        }

        for (int i = 0; i < MAP_COUNT; i++) {
            byte[] colors = new byte[ColorMap.SIZE];
            data.get(i * ColorMap.SIZE, colors);
            maps[i] = new ColorMap(colors);
        }

        for (int light = 0; light < LIGHT_LEVELS; light++) {
            // The map of something very far away: 4 darker for each level less
            int startMap = ((LIGHT_LEVELS - 1 - light) * 2) * MAP_COUNT / LIGHT_LEVELS;

            for (int step = 0; step < MAX_LIGHT_SCALE; step++) {
                // The view takes the whole screen, with high detail: Screen.WIDTH / View.WIDTH is 1
                int level = startMap - step * Screen.WIDTH / View.WIDTH / DIST_MAP;
                scaleLight[light][step] = map(level);
            }

            for (int step = 0; step < MAX_LIGHT_Z; step++) {
                // The scale of a wall at the end of this step of distance
                int scale = Fixed.div(Screen.WIDTH / 2 * Fixed.FRAC_UNIT, (step + 1) << LIGHT_Z_SHIFT);
                int level = startMap - (scale >> LIGHT_SCALE_SHIFT) / DIST_MAP;
                zLight[light][step] = map(level);
            }
        }
    }

    /**
     * walllights[rw_scale >> LIGHTSCALESHIFT]: the colors of a wall with a light level, from 0 to 15 (what is out of
     * there is the nearest one), seen at a scale. The smaller the scale, the farther and darker.
     */
    public ColorMap forWall(int light, int scale) {
        ColorMap[] byScale = scaleLight[Math.clamp(light, 0, LIGHT_LEVELS - 1)];
        return byScale[Math.min(scale >> LIGHT_SCALE_SHIFT, MAX_LIGHT_SCALE - 1)];
    }

    /**
     * planezlight[distance >> LIGHTZSHIFT]: the colors of a floor or a ceiling with a light level, from 0 to 15, at a
     * distance towards the front, in fixed point. The distance is read without sign: one so large that it did not fit
     * and became negative counts as very far. The original reads outside its table there.
     */
    public ColorMap forPlane(int light, int distance) {
        ColorMap[] byDistance = zLight[Math.clamp(light, 0, LIGHT_LEVELS - 1)];
        return byDistance[Math.min(distance >>> LIGHT_Z_SHIFT, MAX_LIGHT_Z - 1)];
    }

    /** The colors as they are: the sky, and whatever has all the light. */
    public ColorMap full() {
        return maps[0];
    }

    /** The map of a level, kept between the lightest and the darkest. */
    private ColorMap map(int level) {
        return maps[Math.clamp(level, 0, MAP_COUNT - 1)];
    }
}
