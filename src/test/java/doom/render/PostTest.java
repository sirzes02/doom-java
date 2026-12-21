package doom.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import doom.testsupport.TextureWad;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("render")
class PostTest {

    /** The posts of the first column of a patch one column wide: after the header and the start of the column. */
    private static List<Post> readFirst(byte[] patch) {
        return Post.read(ByteBuffer.wrap(patch), 12);
    }

    @Test
    void separatesTheRunsOfAColumn() {
        List<Post> posts = readFirst(TextureWad.patchWithHoles('.', "..ab...c"));
        assertEquals(2, posts.size());
        assertEquals(2, posts.get(0).top());
        assertEquals(2, posts.get(0).length());
        assertEquals('a', posts.get(0).pixel(0));
        assertEquals('b', posts.get(0).pixel(1));
        assertEquals(7, posts.get(1).top());
        assertEquals('c', posts.get(1).pixel(0));
        assertTrue(readFirst(TextureWad.patchWithHoles('.', "...")).isEmpty());
    }

    @Test
    void doesNotReadOutOfADamagedPatch() {
        byte[] patch = TextureWad.patch("abcd");
        assertThrows(IllegalArgumentException.class, () -> readFirst(Arrays.copyOf(patch, 12))); // no post
        assertThrows(IllegalArgumentException.class, () -> readFirst(Arrays.copyOf(patch, 17))); // half the pixels
        assertThrows(IllegalArgumentException.class, () -> readFirst(Arrays.copyOf(patch, patch.length - 1))); // no end
    }
}
