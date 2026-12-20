package doom.app;

import doom.wad.MapVertex;
import java.util.List;

/**
 * A piece of the map filled with one color.
 *
 * @param corners the points of its outline
 * @param distance from 0, red, for the nearest piece, to 255, blue, for the farthest one
 */
public record MapArea(List<MapVertex> corners, int distance) {

    public MapArea {
        corners = List.copyOf(corners);
    }
}
