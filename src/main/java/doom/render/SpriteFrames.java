// Ported from linuxdoom-1.10/r_things.c (R_InitSpriteDefs, R_InstallSpriteLump) and r_defs.h (spriteframe_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.wad.Lump;
import doom.wad.WadFile;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * All the sprites of a WAD: the pictures between S_START and S_END, by frame and side. The original only looks for the
 * sprites of its list (sprnames, in info.c); until that list comes, all the sprites of the WAD are taken.
 */
public final class SpriteFrames {

    /** The sides a thing can be seen from, every 45 degrees. */
    public static final int ROTATIONS = 8;

    /** The letters of the name that say which sprite it is. */
    private static final int SPRITE_SIZE = 4;

    /** The letter of a frame and the digit of a side. */
    private static final int SIDE_SIZE = 2;

    /** The frames go from A to the 29th letter, as R_InstallSpriteLump checks. */
    private static final int MAX_FRAMES = 29;

    /** spriteframe_t: the side seen from each rotation, by the sprite and the letter of its frame, such as "TROOA". */
    private final Map<String, SpriteSide[]> frames = new HashMap<>();

    /** IllegalArgumentException if a mark is missing, a name is wrong or a frame is not complete. */
    public SpriteFrames(WadFile wad) {
        int start = wad.find("S_START").orElseThrow(() -> new IllegalArgumentException("the WAD has no S_START"));
        int end = wad.find("S_END").orElseThrow(() -> new IllegalArgumentException("the WAD has no S_END"));
        List<Lump> lumps = wad.lumps();

        for (int i = start + 1; i < end; i++) {
            Lump lump = lumps.get(i);
            String name = lump.name();

            // Other marks in between, such as S1_START, have nothing in them
            if (lump.size() == 0) {
                continue;
            }

            if (name.length() != SPRITE_SIZE + SIDE_SIZE && name.length() != SPRITE_SIZE + 2 * SIDE_SIZE) {
                throw new IllegalArgumentException("wrong sprite name: " + name);
            }

            SpritePicture picture = SpritePicture.read(wad.data(lump));
            String sprite = name.substring(0, SPRITE_SIZE);
            install(sprite, name.charAt(4), name.charAt(5), new SpriteSide(picture, false));

            // TROOA2A8 is side 2 and, flipped, also side 8
            if (name.length() > SPRITE_SIZE + SIDE_SIZE) {
                install(sprite, name.charAt(6), name.charAt(7), new SpriteSide(picture, true));
            }
        }

        checkComplete();
    }

    /**
     * What is seen of a sprite: {@code frame} is 0 for A, and {@code rotation} goes from 0, its front, to 7, turning
     * around it. IllegalArgumentException if there is none.
     */
    public SpriteSide find(String sprite, int frame, int rotation) {
        SpriteSide[] sides = frames.get(sprite + (char) ('A' + frame));

        if (sides == null) {
            throw new IllegalArgumentException("sprite not found: " + sprite + (char) ('A' + frame));
        }

        return sides[rotation];
    }

    /** R_InstallSpriteLump: a picture for a side of a frame. Side 0 is the same from everywhere. */
    private void install(String sprite, char frameLetter, char rotationDigit, SpriteSide side) {
        int frame = frameLetter - 'A';
        int rotation = rotationDigit - '0';
        String name = sprite + frameLetter;

        if (frame < 0 || frame > MAX_FRAMES || rotation < 0 || rotation > ROTATIONS) {
            throw new IllegalArgumentException("bad frame characters in sprite " + name + rotationDigit);
        }

        SpriteSide[] sides = frames.computeIfAbsent(name, key -> new SpriteSide[ROTATIONS]);

        if (rotation == 0) {
            if (!Arrays.asList(sides).stream().allMatch(existing -> existing == null)) {
                throw new IllegalArgumentException("sprite " + name + " has rotations and a picture for all sides");
            }

            Arrays.fill(sides, side);
            return;
        }

        if (sides[rotation - 1] != null) {
            throw new IllegalArgumentException("sprite " + name + " has two pictures for side " + rotation);
        }

        sides[rotation - 1] = side;
    }

    /** The end of R_InitSpriteDefs: no side of a frame is missing, and no frame between A and the last one. */
    private void checkComplete() {
        frames.forEach((name, sides) -> {
            if (Arrays.asList(sides).contains(null)) {
                throw new IllegalArgumentException("sprite " + name + " is missing rotations");
            }

            char frame = name.charAt(SPRITE_SIZE);
            String before = name.substring(0, SPRITE_SIZE) + (char) (frame - 1);

            if (frame > 'A' && !frames.containsKey(before)) {
                throw new IllegalArgumentException("no pictures for sprite " + before);
            }
        });
    }
}
