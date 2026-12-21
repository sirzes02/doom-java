// Ported from linuxdoom-1.10/r_data.c (R_InitColormaps) and r_main.c (scalelight, R_ExecuteSetViewSize)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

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

    /** DISTMAP: one map lighter every 2 steps. */
    private static final int DIST_MAP = 2;

    /** scalelight: the map of each light level at each step of scale. */
    private final ColorMap[][] scaleLight = new ColorMap[LIGHT_LEVELS][MAX_LIGHT_SCALE];

    /** R_InitColormaps and the tables of R_ExecuteSetViewSize. IllegalArgumentException if COLORMAP is missing. */
    public Lights(WadFile wad) {
        ByteBuffer data = wad.data("COLORMAP");

        if (data.limit() < MAP_COUNT * ColorMap.SIZE) {
            throw new IllegalArgumentException("damaged COLORMAP");
        }

        ColorMap[] maps = new ColorMap[MAP_COUNT];

        for (int i = 0; i < MAP_COUNT; i++) {
            byte[] colors = new byte[ColorMap.SIZE];
            data.get(i * ColorMap.SIZE, colors);
            maps[i] = new ColorMap(colors);
        }

        for (int light = 0; light < LIGHT_LEVELS; light++) {
            // The map of a wall very far away: 4 darker for each level less
            int startMap = ((LIGHT_LEVELS - 1 - light) * 2) * MAP_COUNT / LIGHT_LEVELS;

            for (int step = 0; step < MAX_LIGHT_SCALE; step++) {
                // The view takes the whole screen, with high detail: Screen.WIDTH / View.WIDTH is 1
                int level = startMap - step * Screen.WIDTH / View.WIDTH / DIST_MAP;
                scaleLight[light][step] = maps[Math.clamp(level, 0, MAP_COUNT - 1)];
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
}
