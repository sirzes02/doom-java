// Ported from linuxdoom-1.10/r_data.c (R_InitTextures, R_GenerateLookup, R_GenerateComposite, R_DrawColumnInCache)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.video.PatchHeader;
import doom.wad.MapFormat;
import doom.wad.WadFile;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * All the textures of a WAD (R_InitTextures). The original composes each one the first time it is drawn, and lets the
 * memory manager throw it away when it needs room; today they all fit at once.
 */
public final class Textures {

    private static final int NAME_SIZE = 8;

    /** maptexture_t without its patches: name, masked, width, height, columndirectory and patchcount. */
    private static final int TEXTURE_HEADER_SIZE = 22;

    /** mappatch_t: originx, originy, patch, stepdir and colormap. */
    private static final int PIECE_SIZE = 10;

    /** A post starts with its row, its length and an unused byte. */
    private static final int POST_HEADER_SIZE = 3;

    private static final int LAST_POST = 0xff;

    private final List<Texture> textures = new ArrayList<>();
    private final Map<String, Integer> numbers = new HashMap<>();

    /** IllegalArgumentException if a lump is missing or damaged. */
    public Textures(WadFile wad) {
        List<String> patchNames = readPatchNames(wad.data("PNAMES"));
        addLump(wad, "TEXTURE1", patchNames);

        // Only in the registered game
        if (wad.find("TEXTURE2").isPresent()) {
            addLump(wad, "TEXTURE2", patchNames);
        }
    }

    /**
     * R_TextureNumForName: empty for "-", which means no texture. The original uses the number 0 for that, so the first
     * texture of the WAD is never drawn either. IllegalArgumentException if there is none with that name, in upper or
     * lower case.
     */
    public Optional<Texture> find(String name) {
        if (name.startsWith("-")) {
            return Optional.empty();
        }

        Integer number = numbers.get(name.toUpperCase(Locale.ROOT));

        if (number == null) {
            throw new IllegalArgumentException("texture not found: " + name);
        }

        return number == 0 ? Optional.empty() : Optional.of(textures.get(number));
    }

    /** PNAMES: the names of the patches that textures can use. Textures refer to them by number. */
    private static List<String> readPatchNames(ByteBuffer data) {
        try {
            int count = data.getInt(0);
            List<String> names = new ArrayList<>();

            for (int i = 0; i < count; i++) {
                names.add(MapFormat.readName(data, 4 + i * NAME_SIZE));
            }

            return names;
        } catch (IndexOutOfBoundsException e) {
            throw new IllegalArgumentException("damaged PNAMES", e);
        }
    }

    /** TEXTURE1 or TEXTURE2: how many textures there are, where each one starts, and then the textures. */
    private void addLump(WadFile wad, String lump, List<String> patchNames) {
        ByteBuffer data = wad.data(lump);

        try {
            int count = data.getInt(0);

            for (int i = 0; i < count; i++) {
                int entry = data.getInt(4 + i * 4);
                String name = MapFormat.readName(data, entry);
                int width = data.getShort(entry + 12);
                int height = data.getShort(entry + 14);
                int pieceCount = data.getShort(entry + 20);

                if (width <= 0 || height <= 0) {
                    throw new IllegalArgumentException("damaged texture: " + name);
                }

                List<Piece> pieces = new ArrayList<>();

                for (int j = 0; j < pieceCount; j++) {
                    int offset = entry + TEXTURE_HEADER_SIZE + j * PIECE_SIZE;
                    ByteBuffer patch = wad.data(patchNames.get(data.getShort(offset + 4)));
                    pieces.add(new Piece(
                            data.getShort(offset),
                            data.getShort(offset + 2),
                            PatchHeader.read(patch).width(),
                            patch));
                }

                // If a name is repeated, the first one counts
                numbers.putIfAbsent(name.toUpperCase(Locale.ROOT), textures.size());
                textures.add(new Texture(width, height, compose(width, height, pieces)));
            }
        } catch (IndexOutOfBoundsException e) {
            throw new IllegalArgumentException("damaged " + lump, e);
        }
    }

    /**
     * R_GenerateLookup and R_GenerateComposite. A column with a single patch is not composed: the original draws it
     * from the patch itself, from its first pixel, even if the texture puts the patch higher or lower. The others are
     * composed one after another in a block, as tall as the texture.
     */
    private static byte[] compose(int width, int height, List<Piece> pieces) {
        int[] patchCount = new int[width];

        for (Piece piece : pieces) {
            for (int x = piece.first(); x < piece.end(width); x++) {
                patchCount[x]++;
            }
        }
        int[] blockOffsets = new int[width];
        int blockSize = 0;

        for (int x = 0; x < width; x++) {
            blockOffsets[x] = blockSize;

            if (patchCount[x] > 1) {
                blockSize += height;
            }
        }

        // With ROWS more at the end, so that the last column can be read whole too
        byte[] block = new byte[blockSize + Texture.ROWS];
        byte[] pixels = new byte[width * Texture.ROWS];

        for (Piece piece : pieces) {
            for (int x = piece.first(); x < piece.end(width); x++) {
                int column = piece.patch().getInt(PatchHeader.SIZE + (x - piece.left()) * 4);

                if (patchCount[x] > 1) {
                    pasteColumn(piece.patch(), column, piece.top(), block, blockOffsets[x], height);
                } else {
                    int from = column + POST_HEADER_SIZE;
                    int count = Math.min(Texture.ROWS, piece.patch().limit() - from);
                    piece.patch().get(from, pixels, x * Texture.ROWS, count);
                }
            }
        }

        for (int x = 0; x < width; x++) {
            if (patchCount[x] > 1) {
                System.arraycopy(block, blockOffsets[x], pixels, x * Texture.ROWS, Texture.ROWS);
            }
        }

        return pixels;
    }

    /** R_DrawColumnInCache: puts a column of a patch over what is in the block, cutting what is out of the texture. */
    private static void pasteColumn(ByteBuffer patch, int post, int top, byte[] block, int start, int height) {
        while (Byte.toUnsignedInt(patch.get(post)) != LAST_POST) {
            int length = Byte.toUnsignedInt(patch.get(post + 1));
            int position = top + Byte.toUnsignedInt(patch.get(post));
            int count = length;

            // A post that starts above the texture should lose its first pixels. The original loses the last ones,
            // and so do we
            if (position < 0) {
                count += position;
                position = 0;
            }

            if (position + count > height) {
                count = height - position;
            }

            if (count > 0) {
                patch.get(post + POST_HEADER_SIZE, block, start + position, count);
            }

            post += length + 4;
        }
    }

    /**
     * texpatch_t: a patch and where it goes in a texture.
     *
     * @param left its first column in the texture; it can be negative
     * @param top its first row; it can be negative too
     * @param width how many columns the patch has
     * @param patch the patch, as it is in the WAD
     */
    private record Piece(int left, int top, int width, ByteBuffer patch) {

        /** The first column of the texture it covers. */
        int first() {
            return Math.max(left, 0);
        }

        /** And the one after its last, in a texture of that width. */
        int end(int textureWidth) {
            return Math.min(left + width, textureWidth);
        }
    }
}
