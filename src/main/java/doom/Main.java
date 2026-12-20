package doom;

import doom.app.Arguments;
import doom.app.MapSvg;
import doom.app.Version;
import doom.wad.Lump;
import doom.wad.MapFormat;
import doom.wad.MapLineDef;
import doom.wad.MapLump;
import doom.wad.MapVertex;
import doom.wad.WadFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Starts the port. It grows lesson by lesson, as d_main.c and i_main.c are ported (docs/ROADMAP.md). */
public final class Main {

    private Main() {}

    public static void main(String[] args) {
        Arguments arguments = Arguments.of(args);
        System.out.println("DOOM v" + Version.versionText() + " (Java port)");

        // -iwad is not in the original, which looked for doom1.wad and others by itself. Later ports added it
        Path path = Path.of(arguments.valueAfter("-iwad").orElse("wads/doom1.wad"));

        try {
            WadFile wad = WadFile.open(path);
            Optional<String> map = arguments.valueAfter("-map");

            if (map.isPresent()) {
                drawMap(wad, map.get());
            } else {
                listLump(wad);
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Cannot read " + path + ": " + e);
            System.exit(1);
        }
    }

    private static void listLump(WadFile wad) {
        List<Lump> lumps = wad.lumps();

        for (int i = 0; i < lumps.size(); i++) {
            Lump lump = lumps.get(i);
            System.out.printf("%5d  %-8s  %7d bytes%n", i, lump.name(), lump.size());
        }
    }

    /** Draws a map in build/MAP.svg, a folder git ignores: maps are id Software's. */
    private static void drawMap(WadFile wad, String map) throws IOException {
        List<MapVertex> vertexes = MapFormat.readVertexes(MapFormat.findLump(wad, map, MapLump.VERTEXES));
        List<MapLineDef> lines = MapFormat.readLineDefs(MapFormat.findLump(wad, map, MapLump.LINEDEFS));
        Path svg = Path.of("build", map.toUpperCase(Locale.ROOT) + ".svg");
        Files.createDirectories(svg.getParent());
        Files.writeString(svg, MapSvg.draw(vertexes, lines));
        System.out.printf("%d vertexes, %d lines: %s%n", vertexes.size(), lines.size(), svg);
    }
}
