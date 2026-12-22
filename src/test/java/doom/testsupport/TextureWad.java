package doom.testsupport;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** WADs with patches and textures made of letters: each pixel is the code of a letter. */
public final class TextureWad {

    private TextureWad() {}

    /** A patch where each text is a column, from top to bottom: a single post of up to 254 pixels. */
    public static byte[] patch(String... columns) {
        return makePatch(-1, columns);
    }

    /** The same, without the pixels of color {@code hole}: each run between two holes is a post. */
    public static byte[] patchWithHoles(char hole, String... columns) {
        return makePatch(hole, columns);
    }

    private static byte[] makePatch(int hole, String[] columns) {
        int width = columns.length;
        int[] offsets = new int[width];
        ByteArrayOutputStream posts = new ByteArrayOutputStream();

        for (int x = 0; x < width; x++) {
            offsets[x] = 8 + 4 * width + posts.size();
            byte[] pixels = columns[x].getBytes(StandardCharsets.ISO_8859_1);
            int start = 0;

            while (start < pixels.length) {
                if (Byte.toUnsignedInt(pixels[start]) == hole) {
                    start++;
                    continue;
                }

                int end = start;

                while (end < pixels.length && Byte.toUnsignedInt(pixels[end]) != hole) {
                    end++;
                }

                // Its row, its length, an unused byte, the pixels and another unused byte
                posts.write(start);
                posts.write(end - start);
                posts.write(0);
                posts.write(pixels, start, end - start);
                posts.write(0);
                start = end;
            }

            posts.write(0xff); // the end of the column
        }

        ByteBuffer patch = ByteBuffer.allocate(8 + 4 * width + posts.size()).order(ByteOrder.LITTLE_ENDIAN);
        patch.putShort((short) width)
                .putShort((short) columns[0].length())
                .putShort((short) 0)
                .putShort((short) 0);

        for (int offset : offsets) {
            patch.putInt(offset);
        }

        patch.put(posts.toByteArray());
        return patch.array();
    }

    /** mappatch_t: the number of a patch in PNAMES and where it goes in a texture. */
    public static byte[] place(int patch, int left, int top) {
        ByteBuffer place = ByteBuffer.allocate(10).order(ByteOrder.LITTLE_ENDIAN);
        place.putShort((short) left).putShort((short) top).putShort((short) patch);
        place.putShort((short) 0).putShort((short) 0);
        return place.array();
    }

    /** maptexture_t: a texture as it is in TEXTURE1. */
    public static byte[] texture(String name, int width, int height, byte[]... places) {
        ByteBuffer texture = ByteBuffer.allocate(22 + 10 * places.length).order(ByteOrder.LITTLE_ENDIAN);
        texture.put(name(name)).putInt(0).putShort((short) width).putShort((short) height);
        texture.putInt(0).putShort((short) places.length);

        for (byte[] place : places) {
            texture.put(place);
        }

        return texture.array();
    }

    /** A WAD with these patches and textures, as {@link #wad(List, List, Map, Map)}, and no flats or sprites. */
    public static byte[] wad(List<byte[]> patches, List<byte[]> textures) {
        return wad(patches, textures, Map.of());
    }

    /** A WAD with these patches, textures and flats, as {@link #wad(List, List, Map, Map)}, and no sprites. */
    public static byte[] wad(List<byte[]> patches, List<byte[]> textures, Map<String, byte[]> flats) {
        return wad(patches, textures, flats, Map.of());
    }

    /**
     * A WAD with these patches, called P0, P1..., listed in PNAMES, these textures in TEXTURE1, colorMap(), these flats
     * between F_START and F_END, and these sprites between S_START and S_END.
     */
    public static byte[] wad(
            List<byte[]> patches, List<byte[]> textures, Map<String, byte[]> flats, Map<String, byte[]> sprites) {
        ByteBuffer names = ByteBuffer.allocate(4 + 8 * patches.size()).order(ByteOrder.LITTLE_ENDIAN);
        names.putInt(patches.size());

        for (int i = 0; i < patches.size(); i++) {
            names.put(name("P" + i));
        }

        int definitionsSize =
                textures.stream().mapToInt(texture -> texture.length).sum();
        ByteBuffer directory =
                ByteBuffer.allocate(4 + 4 * textures.size() + definitionsSize).order(ByteOrder.LITTLE_ENDIAN);
        directory.putInt(textures.size());
        int definition = 4 + 4 * textures.size();

        for (byte[] texture : textures) {
            directory.putInt(definition);
            definition += texture.length;
        }

        textures.forEach(directory::put);

        WadBuilder wad = new WadBuilder()
                .lump("PNAMES", names.array())
                .lump("COLORMAP", colorMap())
                .lump("TEXTURE1", directory.array());

        for (int i = 0; i < patches.size(); i++) {
            wad.lump("P" + i, patches.get(i));
        }

        wad.lump("F_START", new byte[0]);
        flats.forEach(wad::lump);
        wad.lump("F_END", new byte[0]);

        wad.lump("S_START", new byte[0]);
        sprites.forEach(wad::lump);
        wad.lump("S_END", new byte[0]);

        return wad.build();
    }

    /** 8 letters, filled with zeros. */
    private static byte[] name(String text) {
        byte[] name = new byte[8];
        byte[] letters = text.getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(letters, 0, name, 0, letters.length);
        return name;
    }

    /**
     * A COLORMAP of 34 maps where the lights change nothing, except color 255: it becomes the number of the map, to
     * know which one is used.
     */
    public static byte[] colorMap() {
        byte[] maps = new byte[34 * 256];

        for (int map = 0; map < 34; map++) {
            for (int color = 0; color < 255; color++) {
                maps[map * 256 + color] = (byte) color;
            }

            maps[map * 256 + 255] = (byte) map;
        }

        return maps;
    }

    /** A flat of a single color. */
    public static byte[] plainFlat(int color) {
        byte[] flat = new byte[64 * 64];
        Arrays.fill(flat, (byte) color);
        return flat;
    }

    /** A patch for a sprite, with the place of the thing in it: from its left edge and down from its top. */
    public static byte[] sprite(int left, int top, String... columns) {
        byte[] sprite = patch(columns);
        ByteBuffer.wrap(sprite)
                .order(ByteOrder.LITTLE_ENDIAN)
                .putShort(4, (short) left)
                .putShort(6, (short) top);
        return sprite;
    }
}
