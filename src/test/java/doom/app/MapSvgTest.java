package doom.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import doom.wad.MapLineDef;
import doom.wad.MapSeg;
import doom.wad.MapSubSector;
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
        assertTrue(svg.contains("x2=\"100\" y2=\"-50\" stroke=\"white\""), svg);
        assertTrue(svg.contains("stroke=\"gray\""), svg);
    }

    @Test
    void rejectsADamagedMap() {
        List<MapVertex> vertexes = List.of(new MapVertex(0, 0));
        List<MapLineDef> lines = List.of(new MapLineDef(0, 1, 0, 0, 0, 0, -1));
        assertThrows(IllegalArgumentException.class, () -> MapSvg.draw(vertexes, lines));
        assertThrows(IllegalArgumentException.class, () -> MapSvg.draw(List.of(), List.of()));
    }

    @Test
    void colorsTheSubSectorsFromRedToBlueInTheOrderGiven() {
        List<MapVertex> vertexes = List.of(new MapVertex(0, 0), new MapVertex(8, 0), new MapVertex(8, 8));
        List<MapSeg> segs =
                List.of(new MapSeg(0, 1, 0, 0, 0, 0), new MapSeg(1, 2, 0, 0, 0, 0), new MapSeg(2, 0, 0, 0, 0, 0));
        List<MapSubSector> subSectors = List.of(new MapSubSector(1, 0), new MapSubSector(2, 1));

        List<MapArea> areas = MapSvg.colorSubSectors(vertexes, segs, subSectors, List.of(1, 0));
        assertEquals(2, areas.size());
        assertEquals(0, areas.get(0).distance());
        assertEquals(4, areas.get(0).corners().size());
        assertEquals(127, areas.get(1).distance());

        String svg = MapSvg.draw(vertexes, List.of(), areas);
        assertTrue(svg.contains("points=\"8,0 8,-8 8,-8 0,0 \" fill=\"rgb(255,60,0)\""), svg);
    }

    @Test
    void rejectsASubSectorWithoutItsSegs() {
        List<MapVertex> vertexes = List.of(new MapVertex(0, 0));
        List<MapSubSector> subSectors = List.of(new MapSubSector(5, 0));
        assertThrows(
                IllegalArgumentException.class,
                () -> MapSvg.colorSubSectors(vertexes, List.of(), subSectors, List.of(0)));
    }
}
