package doom.app;

import doom.wad.MapLineDef;
import doom.wad.MapVertex;
import java.util.List;

/** The map seen from above, as an SVG image. Not in the original: it lets us see a map before there is a window. */
public final class MapSvg {

    private static final int MARGIN = 64;

    private MapSvg() {}

    /** Solid walls in red and the other lines in gray. IllegalArgumentException if the map is damaged. */
    public static String draw(List<MapVertex> vertexes, List<MapLineDef> lines) {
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

        for (MapLineDef line : lines) {
            if (!exists(line.start(), vertexes) || !exists(line.end(), vertexes)) {
                throw new IllegalArgumentException("damaged map: a line uses a vertex that does not exist");
            }
            MapVertex start = vertexes.get(line.start());
            MapVertex end = vertexes.get(line.end());
            svg.append("<line x1=\"%d\" y1=\"%d\" x2=\"%d\" y2=\"%d\" stroke=\"%s\"/>\n"
                    .formatted(start.x(), -start.y(), end.x(), -end.y(), line.isTwoSided() ? "gray" : "red"));
        }

        return svg.append("</svg>\n").toString();
    }

    private static boolean exists(int index, List<?> list) {
        return index >= 0 && index < list.size();
    }
}
