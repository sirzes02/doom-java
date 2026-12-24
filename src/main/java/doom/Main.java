package doom;

import doom.app.Arguments;
import doom.app.Event;
import doom.app.FreeWalk;
import doom.app.Keyboard;
import doom.app.Keys;
import doom.app.MapArea;
import doom.app.MapSvg;
import doom.app.ScreenPpm;
import doom.app.TicCounter;
import doom.app.Version;
import doom.math.Fixed;
import doom.math.Random;
import doom.platform.SystemClock;
import doom.platform.Window;
import doom.play.Level;
import doom.play.MapLoader;
import doom.play.MapObject;
import doom.play.Sector;
import doom.render.Camera;
import doom.render.ColorMap;
import doom.render.Draw;
import doom.render.Flat;
import doom.render.Flats;
import doom.render.Graphics;
import doom.render.Lights;
import doom.render.Texture;
import doom.render.TexturedSpan;
import doom.render.Textures;
import doom.render.View;
import doom.render.Walls;
import doom.video.Palette;
import doom.video.PatchHeader;
import doom.video.Screen;
import doom.wad.Lump;
import doom.wad.MapFormat;
import doom.wad.MapLineDef;
import doom.wad.MapLump;
import doom.wad.MapSeg;
import doom.wad.MapSubSector;
import doom.wad.MapThing;
import doom.wad.MapVertex;
import doom.wad.WadFile;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Starts the port. It grows lesson by lesson, as d_main.c and i_main.c are ported (docs/ROADMAP.md). */
public final class Main {

    /** VIEWHEIGHT: the player's eyes are 41 units above the floor. */
    private static final int VIEW_HEIGHT = Fixed.fromInt(41);

    private Main() {}

    public static void main(String[] args) {
        Arguments arguments = Arguments.of(args);
        System.out.println("DOOM v" + Version.versionText() + " (Java port)");

        // -iwad is not in the original, which looked for doom1.wad and others by itself. Later ports added it
        Path path = Path.of(arguments.valueAfter("-iwad").orElse("wads/doom1.wad"));

        try {
            WadFile wad = WadFile.open(path);
            Optional<String> map = arguments.valueAfter("-map");
            Optional<String> patch = arguments.valueAfter("-patch");
            Optional<String> texture = arguments.valueAfter("-texture");
            Optional<String> flat = arguments.valueAfter("-flat");

            if (arguments.has("-lumps")) {
                listLump(wad);
            } else if (map.isPresent()) {
                drawMap(wad, map.get());
            } else {
                int paletteIndex =
                        Integer.parseInt(arguments.valueAfter("-palette").orElse("0"));
                Palette palette = Palette.read(wad.data("PLAYPAL"), paletteIndex);

                if (patch.isPresent()) {
                    writePpm(patch.get(), drawPatch(wad, patch.get()), palette);
                } else if (texture.isPresent()) {
                    writePpm(texture.get(), drawTexture(wad, texture.get()), palette);
                } else if (flat.isPresent()) {
                    writePpm(flat.get(), drawFlat(wad, flat.get()), palette);
                } else {
                    run(wad, palette);
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Cannot read " + path + ": " + e);
            System.exit(1);
        }
    }

    /** The title screen and, after Enter, a walk through E1M1 with the arrows. Until Escape or the window is closed. */
    private static void run(WadFile wad, Palette palette) {
        Screen title = drawPatch(wad, "TITLEPIC");
        Level level = MapLoader.load(wad, "E1M1");
        Random random = new Random(); // P_Random: the numbers of the simulation
        List<MapObject> objects = MapObject.spawnAll(level, random);
        Graphics graphics = Graphics.read(wad);
        MapThing start = playerStart(level);
        FreeWalk walk = new FreeWalk(Fixed.fromInt(start.x()), Fixed.fromInt(start.y()), MapObject.angleOf(start));
        Screen screen = new Screen();
        View view = new View();
        Walls walls = new Walls(view, graphics, screen);
        Window window = Window.open("DOOM");
        window.setPalette(palette);
        Keyboard keyboard = new Keyboard();
        TicCounter tics = new TicCounter();
        SystemClock clock = new SystemClock();
        boolean onTitle = true;

        while (true) {
            for (Event event : window.takeEvents()) {
                if (event.type() == Event.Type.QUIT || event.isKeyDown(Keys.ESCAPE)) {
                    window.close();
                    return;
                }

                if (event.isKeyDown(Keys.ENTER)) {
                    onTitle = false;
                }

                keyboard.handle(event);
            }

            int ticsToRun = tics.advanceTo(clock.elapsed());

            if (ticsToRun == 0) {
                // Nothing has moved, so there is nothing new to show
                clock.pause();
                continue;
            }

            for (int i = 0; i < ticsToRun; i++) {
                if (!onTitle) {
                    walk.update(keyboard);
                    MapObject.updateAll(objects);
                }
            }

            if (onTitle) {
                screen.copyFrom(title);
            } else {
                int floor = level.sectorAt(walk.x(), walk.y()).floorHeight();
                view.setCamera(new Camera(walk.x(), walk.y(), floor + VIEW_HEIGHT, walk.angle()));
                walls.draw(level, objects);
            }

            window.show(screen);
        }
    }

    /** Where the first player starts. */
    private static MapThing playerStart(Level level) {
        return level.things().stream()
                .filter(thing -> thing.type() == MapThing.PLAYER1_START)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("the map has no place for the player"));
    }

    private static void listLump(WadFile wad) {
        List<Lump> lumps = wad.lumps();

        for (int i = 0; i < lumps.size(); i++) {
            Lump lump = lumps.get(i);
            System.out.printf("%5d  %-8s  %7d bytes%n", i, lump.name(), lump.size());
        }
    }

    /** Draws a map in build/MAP.svg, with its subsectors from near to far from the player. Maps are id Software's. */
    private static void drawMap(WadFile wad, String map) throws IOException {
        Level level = MapLoader.load(wad, map);
        MapThing player = playerStart(level);
        int x = Fixed.fromInt(player.x());
        int y = Fixed.fromInt(player.y());

        Sector start = level.sectorAt(x, y);
        System.out.printf(
                "The player starts on %s, floor %d, ceiling %d, light %d%n",
                start.floorPicture(),
                Fixed.toInt(start.floorHeight()),
                Fixed.toInt(start.ceilingHeight()),
                start.lightLevel());

        // The picture uses the pieces as stored, with their positions
        List<MapVertex> vertexes = MapFormat.readVertexes(MapFormat.findLump(wad, map, MapLump.VERTEXES));
        List<MapLineDef> lines = MapFormat.readLineDefs(MapFormat.findLump(wad, map, MapLump.LINEDEFS));
        List<MapSeg> segs = MapFormat.readSegs(MapFormat.findLump(wad, map, MapLump.SEGS));
        List<MapSubSector> subSectors = MapFormat.readSubSectors(MapFormat.findLump(wad, map, MapLump.SSECTORS));
        List<Integer> order = level.bsp().nearToFar(x, y);
        List<MapArea> areas = MapSvg.colorSubSectors(vertexes, segs, subSectors, order);

        Path svg = Path.of("build", map.toUpperCase(Locale.ROOT) + ".svg");
        Files.createDirectories(svg.getParent());
        Files.writeString(svg, MapSvg.draw(vertexes, lines, areas));
        System.out.printf("%d subsectors seen from (%d, %d): %s%n", order.size(), player.x(), player.y(), svg);
    }

    /** A screen with a picture of the WAD in the middle. */
    private static Screen drawPatch(WadFile wad, String name) {
        ByteBuffer patch = wad.data(name);
        PatchHeader header = PatchHeader.read(patch);
        Screen screen = new Screen();
        screen.drawPatch(
                (Screen.WIDTH - header.width()) / 2 + header.left(),
                (Screen.HEIGHT - header.height()) / 2 + header.top(),
                patch);

        return screen;
    }

    /**
     * A screen with a texture repeated along its top, as on a wall: all the rows the game can read, also the ones under
     * a short texture.
     */
    private static Screen drawTexture(WadFile wad, String name) {
        Texture texture = new Textures(wad)
                .find(name)
                .orElseThrow(() -> new IllegalArgumentException("no texture to draw: " + name));
        Screen screen = new Screen();

        for (int x = 0; x < Screen.WIDTH; x++) {
            for (int y = 0; y < Texture.ROWS; y++) {
                screen.setPixel(x, y, texture.pixel(x, y));
            }
        }

        return screen;
    }

    /** A screen covered with a flat, as a floor seen from straight above: a span for each row. */
    private static Screen drawFlat(WadFile wad, String name) {
        Flat flat = new Flats(wad).find(name);
        ColorMap full = new Lights(wad).full();
        Screen screen = new Screen();

        for (int y = 0; y < Screen.HEIGHT; y++) {
            Draw.span(
                    screen,
                    y,
                    0,
                    Screen.WIDTH - 1,
                    new TexturedSpan(flat, 0, y << Fixed.FRAC_BITS, Fixed.FRAC_UNIT, 0, full));
        }

        return screen;
    }

    /** Writes a screen in build/NAME.ppm. */
    private static void writePpm(String name, Screen screen, Palette palette) throws IOException {
        Path ppm = Path.of("build", name.toUpperCase(Locale.ROOT) + ".ppm");
        Files.createDirectories(ppm.getParent());
        Files.write(ppm, ScreenPpm.write(screen, palette));
        System.out.println(ppm);
    }
}
