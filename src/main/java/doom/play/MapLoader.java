// Ported from linuxdoom-1.10/p_setup.c
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

import doom.math.Fixed;
import doom.render.Bsp;
import doom.wad.MapFormat;
import doom.wad.MapLineDef;
import doom.wad.MapLump;
import doom.wad.MapSector;
import doom.wad.MapSeg;
import doom.wad.MapSideDef;
import doom.wad.MapSubSector;
import doom.wad.WadFile;
import java.nio.ByteBuffer;
import java.util.List;

/** Loads a map and joins its pieces (P_SetupLevel). The reject table comes with the monsters. */
public final class MapLoader {

    private MapLoader() {}

    /** Reads a map, such as E1M1. IllegalArgumentException if it is not in the WAD or is damaged. */
    public static Level load(WadFile wad, String name) {
        // The order matters: each piece points to others that have to be there already
        List<Vertex> vertexes = MapFormat.readVertexes(lump(wad, name, MapLump.VERTEXES)).stream()
                .map(vertex -> new Vertex(Fixed.fromInt(vertex.x()), Fixed.fromInt(vertex.y())))
                .toList();
        List<Sector> sectors = MapFormat.readSectors(lump(wad, name, MapLump.SECTORS)).stream()
                .map(MapLoader::sector)
                .toList();
        List<Side> sides = MapFormat.readSideDefs(lump(wad, name, MapLump.SIDEDEFS)).stream()
                .map(side -> side(side, sectors))
                .toList();
        List<Line> lines = MapFormat.readLineDefs(lump(wad, name, MapLump.LINEDEFS)).stream()
                .map(line -> line(line, vertexes, sides))
                .toList();
        groupLines(lines);
        List<Seg> segs = MapFormat.readSegs(lump(wad, name, MapLump.SEGS)).stream()
                .map(seg -> seg(seg, vertexes, lines))
                .toList();
        List<SubSector> subSectors = MapFormat.readSubSectors(lump(wad, name, MapLump.SSECTORS)).stream()
                .map(subSector -> subSector(subSector, segs))
                .toList();
        Bsp bsp = new Bsp(MapFormat.readNodes(lump(wad, name, MapLump.NODES)));

        return new Level(
                vertexes,
                sectors,
                sides,
                lines,
                segs,
                subSectors,
                MapFormat.readThings(lump(wad, name, MapLump.THINGS)),
                bsp,
                new BlockMap(lump(wad, name, MapLump.BLOCKMAP), lines));
    }

    private static ByteBuffer lump(WadFile wad, String name, MapLump lump) {
        return MapFormat.findLump(wad, name, lump);
    }

    /** P_LoadSectors. */
    private static Sector sector(MapSector stored) {
        return new Sector(
                Fixed.fromInt(stored.floorHeight()),
                Fixed.fromInt(stored.ceilingHeight()),
                stored.floorPicture(),
                stored.ceilingPicture(),
                stored.lightLevel(),
                stored.special(),
                stored.tag());
    }

    /** P_LoadSideDefs. */
    private static Side side(MapSideDef stored, List<Sector> sectors) {
        return new Side(
                Fixed.fromInt(stored.textureOffset()),
                Fixed.fromInt(stored.rowOffset()),
                stored.topTexture(),
                stored.bottomTexture(),
                stored.middleTexture(),
                pieceAt(sectors, stored.sector()));
    }

    /** P_LoadLineDefs. */
    private static Line line(MapLineDef stored, List<Vertex> vertexes, List<Side> sides) {
        return new Line(
                pieceAt(vertexes, stored.start()),
                pieceAt(vertexes, stored.end()),
                stored.flags(),
                stored.special(),
                stored.tag(),
                sideAt(sides, stored.frontSide()),
                sideAt(sides, stored.backSide()));
    }

    /** P_GroupLines: tells each sector which lines it has. */
    private static void groupLines(List<Line> lines) {
        for (Line line : lines) {
            Sector front = line.front() == null ? null : line.front().sector();
            Sector back = line.back() == null ? null : line.back().sector();

            if (front != null) {
                front.addLine(line);
            }

            // A line with the same sector on both sides counts once
            if (back != null && back != front) {
                back.addLine(line);
            }
        }
    }

    /** P_LoadSegs. */
    private static Seg seg(MapSeg stored, List<Vertex> vertexes, List<Line> lines) {
        Line line = pieceAt(lines, stored.line());
        Side side = stored.side() == 0 ? line.front() : line.back();
        Side otherSide = stored.side() == 0 ? line.back() : line.front();

        if (side == null || (line.isTwoSided() && otherSide == null)) {
            throw new IllegalArgumentException("damaged map: a line does not have a side it needs");
        }

        return new Seg(
                pieceAt(vertexes, stored.start()),
                pieceAt(vertexes, stored.end()),
                Fixed.fromInt(stored.offset()),
                // The WAD keeps the 16 high bits of the angle
                stored.angle() << 16,
                side,
                line,
                side.sector(),
                line.isTwoSided() ? otherSide.sector() : null);
    }

    /** P_LoadSubsectors and the first loop of P_GroupLines: all the segs of a subsector face the same sector. */
    private static SubSector subSector(MapSubSector stored, List<Seg> segs) {
        int first = stored.firstSeg();

        if (stored.segCount() <= 0 || first < 0 || first + stored.segCount() > segs.size()) {
            throw new IllegalArgumentException("damaged map: a subsector without its segs");
        }

        return new SubSector(segs.get(first).frontSector(), segs.subList(first, first + stored.segCount()));
    }

    /** The piece that another one names by its position. The original does not check that it exists. */
    private static <T> T pieceAt(List<T> pieces, int index) {
        if (index < 0 || index >= pieces.size()) {
            throw new IllegalArgumentException("damaged map: it uses a piece that does not exist");
        }

        return pieces.get(index);
    }

    /** A line without one of its sides has -1 in its place. */
    private static Side sideAt(List<Side> sides, int index) {
        return index == -1 ? null : pieceAt(sides, index);
    }
}
