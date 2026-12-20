// Ported from linuxdoom-1.10/r_bsp.c (R_RenderBSPNode, R_AddLine), r_main.c (R_ScaleFromGlobalAngle) and r_segs.c
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.render;

import doom.math.Angle;
import doom.math.Fixed;
import doom.math.Tables;
import doom.play.Level;
import doom.play.Sector;
import doom.play.Seg;
import doom.play.SubSector;
import doom.video.Screen;
import java.util.Optional;

/** Draws one picture of a level. For now only its solid walls, in gray, over a plain floor and ceiling. */
public final class Walls {

    /** HEIGHTBITS: rows keep 12 bits of fraction, not 16, so that walls far above or below the screen fit. */
    private static final int ROW_BITS = 12;

    private static final int ROW_UNIT = 1 << ROW_BITS;

    /** The >> 4 that turns a height in fixed point into one with ROW_BITS of fraction. */
    private static final int FIXED_TO_ROW = Fixed.FRAC_BITS - ROW_BITS;

    private static final int LARGEST_SCALE = 64 * Fixed.FRAC_UNIT;
    private static final int SMALLEST_SCALE = 256;

    /** Almost black. */
    private static final int CEILING_COLOR = 5;

    /** Dark brown. */
    private static final int FLOOR_COLOR = 76;

    private final View view;
    private final Screen screen;
    private final ColumnClipper clipper = new ColumnClipper();

    public Walls(View view, Screen screen) {
        this.view = view;
        this.screen = screen;
    }

    /** R_RenderBSPNode: the subsectors from near to far, until the screen is full. */
    public void draw(Level level) {
        clipper.clear();
        for (int number : level.bsp().nearToFar(view.camera().x(), view.camera().y())) {
            if (clipper.isFull()) {
                break;
            }

            SubSector subSector = level.subSectors().get(number);

            for (Seg seg : subSector.segs()) {
                addSeg(seg, subSector.sector());
            }
        }
    }

    /** R_AddLine, its last part. */
    private void addSeg(Seg seg, Sector front) {
        Optional<ColumnRange> columns = columnsOf(seg);

        // What is behind a line with two sides can be seen: its steps come in the next lesson
        if (columns.isEmpty() || !isSolid(seg, front)) {
            return;
        }

        for (ColumnRange part : clipper.visibleParts(columns.get())) {
            drawRange(seg, front, part);
        }

        clipper.cover(columns.get());
    }

    /** The door of a closed door has two sides, but no room between its floor and its ceiling. */
    private static boolean isSolid(Seg seg, Sector front) {
        Sector back = seg.backSector();

        return back == null
                || back.ceilingHeight() <= front.floorHeight()
                || back.floorHeight() >= front.ceilingHeight();
    }

    /**
     * R_AddLine, its first part: the columns a seg takes, hidden or not. Empty if it is out of view or seen from
     * behind. Angles are unsigned, so they are compared with Angle.compare.
     */
    private Optional<ColumnRange> columnsOf(Seg seg) {
        int clipAngle = view.clipAngle();
        int angle1 = view.angleTo(seg.start().x(), seg.start().y());
        int angle2 = view.angleTo(seg.end().x(), seg.end().y());
        // Seen from its front, a seg goes from left to right: from a larger angle to a smaller one
        int span = angle1 - angle2;

        if (Angle.compare(span, Angle.ANG180) >= 0) {
            return Optional.empty();
        }

        angle1 -= view.camera().angle();
        angle2 -= view.camera().angle();

        int tspan = angle1 + clipAngle;

        if (Angle.compare(tspan, 2 * clipAngle) > 0) {
            tspan -= 2 * clipAngle;

            // Totally off the left edge?
            if (Angle.compare(tspan, span) >= 0) {
                return Optional.empty();
            }

            angle1 = clipAngle;
        }

        tspan = clipAngle - angle2;

        if (Angle.compare(tspan, 2 * clipAngle) > 0) {
            tspan -= 2 * clipAngle;

            // Totally off the right edge?
            if (Angle.compare(tspan, span) >= 0) {
                return Optional.empty();
            }

            angle2 = -clipAngle;
        }

        int x1 = view.columnAt(angle1);
        int x2 = view.columnAt(angle2);

        // Does not cross a pixel?
        if (x1 == x2) {
            return Optional.empty();
        }

        return Optional.of(new ColumnRange(x1, x2 - 1));
    }

    /** R_StoreWallRange and R_RenderSegLoop. */
    private void drawRange(Seg seg, Sector front, ColumnRange range) {
        Camera camera = view.camera();
        // rw_distance: how far the line of the wall is, measured straight towards it
        int normal = seg.angle() + Angle.ANG90;
        // abs of an unsigned angle reads it as signed, as the original's abs does: 350 degrees are -10
        int offset = Math.abs(normal - view.angleTo(seg.start().x(), seg.start().y()));

        if (Angle.compare(offset, Angle.ANG90) > 0) {
            offset = Angle.ANG90;
        }

        int hypotenuse = view.distanceTo(seg.start().x(), seg.start().y());
        int distance = Fixed.mul(hypotenuse, Tables.sine(Angle.ANG90 - offset));
        // The exact scale at both ends. In between it grows by the same amount in each column: no more divisions
        int scale = scaleAt(camera.angle() + view.angleOf(range.first()), normal, distance);
        int scaleStep = 0;

        if (range.last() > range.first()) {
            int lastScale = scaleAt(camera.angle() + view.angleOf(range.last()), normal, distance);
            scaleStep = (lastScale - scale) / (range.last() - range.first());
        }

        int worldTop = (front.ceilingHeight() - camera.z()) >> FIXED_TO_ROW;
        int worldBottom = (front.floorHeight() - camera.z()) >> FIXED_TO_ROW;
        int topStep = -Fixed.mul(scaleStep, worldTop);
        int topFrac = (View.CENTER_Y_FRAC >> FIXED_TO_ROW) - Fixed.mul(worldTop, scale);
        int bottomStep = -Fixed.mul(scaleStep, worldBottom);
        int bottomFrac = (View.CENTER_Y_FRAC >> FIXED_TO_ROW) - Fixed.mul(worldBottom, scale);
        int color = colorOf(seg, front);

        for (int x = range.first(); x <= range.last(); x++) {
            // The first row fully inside the wall, and the last one, kept inside the screen
            int top = Math.clamp((topFrac + ROW_UNIT - 1) >> ROW_BITS, 0, View.HEIGHT);
            int bottom = Math.clamp(bottomFrac >> ROW_BITS, -1, View.HEIGHT - 1);
            screen.fillColumn(x, 0, top - 1, CEILING_COLOR);
            screen.fillColumn(x, top, bottom, color);
            screen.fillColumn(x, bottom + 1, View.HEIGHT - 1, FLOOR_COLOR);
            topFrac += topStep;
            bottomFrac += bottomStep;
        }
    }

    /**
     * R_ScaleFromGlobalAngle: how large the wall is seen at an angle of the map, the projection divided by how far it
     * is towards the front.
     */
    private int scaleAt(int visibleAngle, int normal, int distance) {
        // Both sines are always positive
        int sineA = Tables.sine(Angle.ANG90 + (visibleAngle - view.camera().angle()));
        int sineB = Tables.sine(Angle.ANG90 + (visibleAngle - normal));
        int num = Fixed.mul(View.PROJECTION, sineB);
        int den = Fixed.mul(distance, sineA);

        // So close that the division would overflow
        if (den <= num >> 16) {
            return LARGEST_SCALE;
        }

        return Math.clamp(Fixed.div(num, den), SMALLEST_SCALE, LARGEST_SCALE);
    }

    /**
     * A gray for the light of the sector, until there are textures. Like in the original, walls that go from east to
     * west are a bit darker and those from north to south a bit lighter, so that corners can be seen.
     */
    private static int colorOf(Seg seg, Sector front) {
        int light = front.lightLevel() / 16;

        if (seg.start().y() == seg.end().y()) {
            light--;
        } else if (seg.start().x() == seg.end().x()) {
            light++;
        }

        // The grays of the palette go from 80, the lightest, to 111
        return 110 - 2 * Math.clamp(light, 0, 15);
    }
}
