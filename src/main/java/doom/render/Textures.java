// Ported from linuxdoom-1.10/r_data.c (R_InitTextures, R_GenerateLookup, R_GenerateComposite, R_DrawColumnInCache)
// and p_spec.c (animdefs)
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

    /** The textures that are animated, in Doom and in Doom II. */
    private static final List<Animations.Names> ANIMATIONS = List.of(
            new Animations.Names("BLODGR1", "BLODGR4"),
            new Animations.Names("SLADRIP1", "SLADRIP3"),
            new Animations.Names("BLODRIP1", "BLODRIP4"),
            new Animations.Names("FIREWALA", "FIREWALL"),
            new Animations.Names("GSTFONT1", "GSTFONT3"),
            new Animations.Names("FIRELAV3", "FIRELAVA"),
            new Animations.Names("FIREMAG1", "FIREMAG3"),
            new Animations.Names("FIREBLU1", "FIREBLU2"),
            new Animations.Names("ROCKRED1", "ROCKRED3"),
            new Animations.Names("BFALL1", "BFALL4"),
            new Animations.Names("SFALL1", "SFALL4"),
            new Animations.Names("WFALL1", "WFALL4"),
            new Animations.Names("DBRAIN1", "DBRAIN4"));

    private final List<Texture> textures = new ArrayList<>();
    private final Map<String, Integer> numbers = new HashMap<>();
    private final Animations animations;

    /** IllegalArgumentException if a lump is missing or damaged. */
    public Textures(WadFile wad) {
        List<String> patchNames = readPatchNames(wad.data("PNAMES"));
        addLump(wad, "TEXTURE1", patchNames);

        // Only in the registered game
        if (wad.find("TEXTURE2").isPresent()) {
            addLump(wad, "TEXTURE2", patchNames);
        }

        animations = new Animations(numbers, textures.size(), ANIMATIONS);
    }

    /** Moves the animations to a tic. */
    void update(int tic) {
        animations.update(tic);
    }

    /**
     * R_TextureNumForName: empty for "-", which means no texture. The original uses the number 0 for that, so the first
     * texture of the WAD is never drawn either. If it is animated, it gives the one that is seen now.
     * IllegalArgumentException if there is none with that name, in upper or lower case.
     */
    public Optional<Texture> find(String name) {
        if (name.startsWith("-")) {
            return Optional.empty();
        }

        Integer number = numbers.get(name.toUpperCase(Locale.ROOT));

        if (number == null) {
            throw new IllegalArgumentException("texture not found: " + name);
        }

        return number == 0 ? Optional.empty() : Optional.of(textures.get(animations.current(number)));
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

                int[] patchCount = countPatches(width, pieces);
                // If a name is repeated, the first one counts
                numbers.putIfAbsent(name.toUpperCase(Locale.ROOT), textures.size());
                textures.add(new Texture(
                        width,
                        height,
                        compose(width, height, pieces, patchCount),
                        collectPosts(width, pieces, patchCount)));
            }
        } catch (IndexOutOfBoundsException e) {
            throw new IllegalArgumentException("damaged " + lump, e);
        }
    }

    /** R_GenerateLookup, its first part: how many patches cover each column of the texture. */
    private static int[] countPatches(int width, List<Piece> pieces) {
        int[] patchCount = new int[width];

        for (Piece piece : pieces) {
            for (int x = piece.first(); x < piece.end(width); x++) {
                patchCount[x]++;
            }
        }

        return patchCount;
    }

    /**
     * R_GenerateLookup and R_GenerateComposite. A column with a single patch is not composed: the original draws it
     * from the patch itself, from its first pixel, even if the texture puts the patch higher or lower. The others are
     * composed one after another in a block, as tall as the texture.
     */
    private static byte[] compose(int width, int height, List<Piece> pieces, int[] patchCount) {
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
                int column = piece.columnOffset(x);

                if (patchCount[x] > 1) {
                    pasteColumn(Post.read(piece.patch(), column), piece.top(), block, blockOffsets[x], height);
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

    /**
     * R_DrawColumnInCache: puts the posts of a column over what is in the block, cutting what is out of the texture.
     */
    private static void pasteColumn(List<Post> posts, int top, byte[] block, int start, int height) {
        for (Post post : posts) {
            int position = top + post.top();
            int count = post.length();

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
                post.copyTo(block, start + position, count);
            }
        }
    }

    /**
     * The posts of each column, for the textures with holes. In a column with several patches the original reads as
     * posts what is not: the pixels of the composed column. They are seen as stripes of any color (the "Medusa effect")
     * and some crash the game; no map of the original has them. Here the posts of all its patches are kept, each one in
     * its place, and the later ones are drawn over the earlier ones, as in compose.
     */
    private static List<List<Post>> collectPosts(int width, List<Piece> pieces, int[] patchCount) {
        List<List<Post>> columns = new ArrayList<>();

        for (int x = 0; x < width; x++) {
            columns.add(new ArrayList<>());
        }

        for (Piece piece : pieces) {
            for (int x = piece.first(); x < piece.end(width); x++) {
                // As in compose, a column with a single patch does not move
                int rows = patchCount[x] > 1 ? piece.top() : 0;

                for (Post post : Post.read(piece.patch(), piece.columnOffset(x))) {
                    columns.get(x).add(post.moved(rows));
                }
            }
        }

        return columns.stream().map(List::copyOf).toList();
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

        /** Where the posts of column x of the texture start in the patch. */
        int columnOffset(int x) {
            return patch.getInt(PatchHeader.SIZE + (x - left) * 4);
        }
    }
}
