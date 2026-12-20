package doom.app;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import doom.wad.MapLineDef;
import doom.wad.MapVertex;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("app")
class MapSvgTest {

    @Test
    void drawsTheLinesWithYUpsideDown() {
        List<MapVertex> vertexes = List.of(new MapVertex(0, 0), new MapVertex(100, 50));
        List<MapLineDef> lines = List.of(new MapLineDef(0, 1, 0, 0, 0, 0, -1), new MapLineDef(1, 0, 4, 0, 0, 0, 1));
        String svg = MapSvg.draw(vertexes, lines);

        assertTrue(svg.contains("viewBox=\"-64 -114 228 178\""), svg);
        assertTrue(svg.contains("x2=\"100\" y2=\"-50\" stroke=\"red\""), svg);
        assertTrue(svg.contains("stroke=\"gray\""), svg);
    }

    @Test
    void rejectsADamagedMap() {
        List<MapVertex> vertexes = List.of(new MapVertex(0, 0));
        List<MapLineDef> lines = List.of(new MapLineDef(0, 1, 0, 0, 0, 0, -1));
        assertThrows(IllegalArgumentException.class, () -> MapSvg.draw(vertexes, lines));
        assertThrows(IllegalArgumentException.class, () -> MapSvg.draw(List.of(), List.of()));
    }
}
