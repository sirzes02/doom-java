package doom.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("render")
class ColumnClipperTest {

    @Test
    void givesThePartsThatNothingCoversYet() {
        ColumnClipper clipper = new ColumnClipper();
        assertEquals(List.of(new ColumnRange(10, 20)), clipper.visibleParts(new ColumnRange(10, 20)));

        clipper.cover(new ColumnRange(10, 20));
        clipper.cover(new ColumnRange(30, 40));
        assertEquals(List.of(), clipper.visibleParts(new ColumnRange(12, 20)));
        assertEquals(
                List.of(new ColumnRange(5, 9), new ColumnRange(21, 29), new ColumnRange(41, 50)),
                clipper.visibleParts(new ColumnRange(5, 50)));
    }

    @Test
    void knowsWhenTheScreenIsFull() {
        ColumnClipper clipper = new ColumnClipper();
        clipper.cover(new ColumnRange(0, 200));
        clipper.cover(new ColumnRange(100, View.WIDTH - 2)); // some columns twice
        assertFalse(clipper.isFull());
        clipper.cover(new ColumnRange(View.WIDTH - 1, View.WIDTH - 1));
        assertTrue(clipper.isFull());

        clipper.clear();
        assertFalse(clipper.isFull());
        assertEquals(List.of(new ColumnRange(0, 5)), clipper.visibleParts(new ColumnRange(0, 5)));
    }
}
