package doom.app;

import doom.wad.MapLineDef;
import doom.wad.MapSeg;
import doom.wad.MapSubSector;
import doom.wad.MapVertex;
import java.util.ArrayList;
import java.util.List;

/** The map seen from above, as an SVG image. Not in the original: it lets us see a map before there is a renderer. */
public final class MapSvg {

    private static final int MARGIN = 64;

    private MapSvg() {}

    /**
     * The subsectors in {@code order}, each one with its place in it: 0 for the first one and up to 255 for the last
     * one. IllegalArgumentException if the map is damaged.
     */
    public static List<MapArea> colorSubSectors(
            List<MapVertex> vertexes, List<MapSeg> segs, List<MapSubSector> subSectors, List<Integer> order) {
        List<MapArea> areas = new ArrayList<>();

        for (int i = 0; i < order.size(); i++) {
            MapSubSector subSector = subSectors.get(order.get(i));
            int first = subSector.firstSeg();

            if (first < 0 || subSector.segCount() < 0 || first + subSector.segCount() > segs.size()) {
                throw new IllegalArgumentException("damaged map: a subsector without its segs");
            }

            List<MapVertex> corners = new ArrayList<>();

            for (MapSeg seg : segs.subList(first, first + subSector.segCount())) {
                corners.add(vertexAt(vertexes, seg.start()));
                corners.add(vertexAt(vertexes, seg.end()));
            }

            areas.add(new MapArea(corners, i * 255 / order.size()));
        }

        return List.copyOf(areas);
    }

    /** Solid walls in white and the other lines in gray. IllegalArgumentException if the map is damaged. */
    public static String draw(List<MapVertex> vertexes, List<MapLineDef> lines) {
        return draw(vertexes, lines, List.of());
    }

    /** The same, over areas filled from red to blue. */
    public static String draw(List<MapVertex> vertexes, List<MapLineDef> lines, List<MapArea> areas) {
        if (vertexes.isEmpty()) {
            throw new IllegalArgumentException("the map has no vertexes");
        }

        int left = vertexes.stream().mapToInt(MapVertex::x).min().orElseThrow();
        int right = vertexes.stream().mapToInt(MapVertex::x).max().orElseThrow();
        int bottom = vertexes.stream().mapToInt(MapVertex::y).min().orElseThrow();
        int top = vertexes.stream().mapToInt(MapVertex::y).max().orElseThrow();

        // In the map y grows upwards and in an SVG downwards, so every y changes its sign
        StringBuilder svg = new StringBuilder();
        svg.append("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"%d %d %d %d\" "
                .formatted(left - MARGIN, -top - MARGIN, right - left + 2 * MARGIN, top - bottom + 2 * MARGIN));
        svg.append("style=\"background:black\" stroke-width=\"8\" stroke-linecap=\"round\">\n");

        for (MapArea area : areas) {
            svg.append("<polygon points=\"");

            for (MapVertex corner : area.corners()) {
                svg.append("%d,%d ".formatted(corner.x(), -corner.y()));
            }

            svg.append("\" fill=\"rgb(%d,60,%d)\"/>\n".formatted(255 - area.distance(), area.distance()));
        }

        for (MapLineDef line : lines) {
            MapVertex start = vertexAt(vertexes, line.start());
            MapVertex end = vertexAt(vertexes, line.end());
            svg.append("<line x1=\"%d\" y1=\"%d\" x2=\"%d\" y2=\"%d\" stroke=\"%s\"/>\n"
                    .formatted(start.x(), -start.y(), end.x(), -end.y(), line.isTwoSided() ? "gray" : "white"));
        }

        return svg.append("</svg>\n").toString();
    }

    private static MapVertex vertexAt(List<MapVertex> vertexes, int index) {
        if (index < 0 || index >= vertexes.size()) {
            throw new IllegalArgumentException("damaged map: a line uses a vertex that does not exist");
        }

        return vertexes.get(index);
    }
}
