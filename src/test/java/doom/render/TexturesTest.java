package doom.render;

import static doom.testsupport.TextureWad.patch;
import static doom.testsupport.TextureWad.place;
import static doom.testsupport.TextureWad.texture;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import doom.testsupport.TextureWad;
import doom.testsupport.WadBuilder;
import doom.wad.WadFile;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("render")
class TexturesTest {

    private static Textures some() {
        return new Textures(new WadFile(TextureWad.wad(
                List.of(patch("abcd", "efgh"), patch("1234")),
                List.of(
                        texture("FIRST", 2, 4, place(0, 0, 0)),
                        texture("PLAIN", 2, 4, place(0, 0, 0)),
                        texture("PASTED", 2, 4, place(0, 0, 0), place(1, 1, 2)),
                        texture("CUT", 2, 4, place(0, 0, 0), place(1, 0, -1)),
                        texture("MOVED", 3, 4, place(0, -1, 2), place(1, 1, 0), place(1, 2, 0))))));
    }

    /** The first rows of a column, as letters. */
    private static String text(Texture texture, int column, int rows) {
        StringBuilder text = new StringBuilder();

        for (int row = 0; row < rows; row++) {
            text.append((char) texture.pixel(column, row));
        }

        return text.toString();
    }

    private static Texture find(String name) {
        return some().find(name).orElseThrow();
    }

    @Test
    void findsATextureByItsName() {
        Textures textures = some();
        assertEquals("abcd", text(textures.find("PLAIN").orElseThrow(), 0, 4));
        assertEquals("efgh", text(textures.find("plain").orElseThrow(), 1, 4));
        assertEquals(4, textures.find("PLAIN").orElseThrow().height());
        assertTrue(textures.find("-").isEmpty());
        assertTrue(textures.find("FIRST").isEmpty()); // like in the original
        assertThrows(IllegalArgumentException.class, () -> textures.find("NOTHING"));
    }

    @Test
    void isRepeatedToBothSides() {
        Texture plain = find("PLAIN");
        assertEquals("abcd", text(plain, 2, 4));
        assertEquals("efgh", text(plain, 7, 4));
        assertEquals("efgh", text(plain, -1, 4));

        // Only a power of two can be repeated: of 3 columns, 2
        Texture moved = find("MOVED");
        assertEquals(text(moved, 0, 4), text(moved, 2, 4));
    }

    @Test
    void pastesAPatchOverAnother() {
        assertEquals("abcd", text(find("PASTED"), 0, 4));
        assertEquals("ef12", text(find("PASTED"), 1, 4));
        // Over the top the last pixel is lost, not the first
        assertEquals("123d", text(find("CUT"), 0, 4));
    }

    @Test
    void doesNotMoveAColumnWithASinglePatch() {
        // MOVED puts its first patch 2 rows down, but the column is drawn from its start
        assertEquals("efgh", text(find("MOVED"), 0, 4));
    }

    @Test
    void goesOnWithWhatIsNextAfterAShortColumn() {
        String text = text(find("PLAIN"), 0, 12);
        assertEquals("abcd", text.substring(0, 4));
        // After the end of the post and the start of the next one: tutti-frutti
        assertEquals("efg", text.substring(9, 12));
    }

    @Test
    void needsItsLumps() {
        assertThrows(IllegalArgumentException.class, () -> new Textures(new WadFile(new WadBuilder().build())));
        // A texture with a patch that is not in the list
        assertThrows(
                IllegalArgumentException.class,
                () -> new Textures(new WadFile(
                        TextureWad.wad(List.of(patch("abcd")), List.of(texture("BAD", 1, 4, place(7, 0, 0)))))));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Textures(new WadFile(TextureWad.wad(List.of(patch("abcd")), List.of(texture("BAD", 0, 4))))));
        // A patch without the start of its columns
        byte[] cut = Arrays.copyOf(patch("abcd"), 8);
        assertThrows(
                IllegalArgumentException.class,
                () -> new Textures(new WadFile(
                        TextureWad.wad(List.of(cut), List.of(texture("BAD", 1, 4, place(0, 0, 0)))))));
    }

    @Test
    void changesTheAnimatedOnes() {
        Textures textures = new Textures(new WadFile(TextureWad.wad(
                List.of(patch("aaaa"), patch("bbbb"), patch("cccc")),
                List.of(
                        texture("FIRST", 1, 4, place(0, 0, 0)),
                        texture("PLAIN", 1, 4, place(0, 0, 0)),
                        texture("WALL", 1, 4, place(0, 0, 0)),
                        texture("SLADRIP1", 1, 4, place(0, 0, 0)),
                        texture("SLADRIP2", 1, 4, place(1, 0, 0)),
                        texture("SLADRIP3", 1, 4, place(2, 0, 0))))));
        assertEquals("aaaa", text(textures.find("SLADRIP1").orElseThrow(), 0, 4));
        textures.update(8);
        assertEquals("bbbb", text(textures.find("SLADRIP1").orElseThrow(), 0, 4));
        assertEquals("aaaa", text(textures.find("SLADRIP3").orElseThrow(), 0, 4));
        assertEquals("aaaa", text(textures.find("PLAIN").orElseThrow(), 0, 4));
    }

    @Test
    void knowsItsHoles() {
        Textures textures = new Textures(new WadFile(TextureWad.wad(
                List.of(TextureWad.patchWithHoles('.', ".ab.", "c..d"), patch("12")),
                List.of(
                        texture("FIRST", 2, 4, place(0, 0, 0)),
                        texture("HOLES", 2, 4, place(0, 0, 1)),
                        texture("PASTED", 2, 4, place(0, 0, 0), place(1, 1, 2))))));
        Texture holes = textures.find("HOLES").orElseThrow();
        assertEquals(1, holes.posts(0).size());
        assertEquals(1, holes.posts(0).get(0).top()); // a single patch does not move
        List<Post> repeated = holes.posts(3); // column 1 again
        assertEquals(2, repeated.size());
        assertEquals(3, repeated.get(1).top());
        assertEquals('d', repeated.get(1).pixel(0));

        // With two patches, the posts of both, each one in its place
        List<Post> pasted = textures.find("PASTED").orElseThrow().posts(1);
        assertEquals(3, pasted.size());
        assertEquals(2, pasted.get(2).top());
        assertEquals('1', pasted.get(2).pixel(0));
    }
}
