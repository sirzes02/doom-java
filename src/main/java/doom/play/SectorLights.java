// Ported from linuxdoom-1.10/p_lights.c
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.play;

/**
 * The lights that change by themselves, between the light of their sector and the lowest one around it. Each method
 * adds a thinker, and the sector is no longer special.
 */
final class SectorLights {

    /** STROBEBRIGHT: how many tics a strobe is bright. */
    private static final int STROBE_BRIGHT = 5;

    /** GLOWSPEED: how much a glow changes in a tic. */
    private static final int GLOW_SPEED = 8;

    /** How many tics each light of a fire lasts. */
    private static final int FIRE_TICS = 4;

    private SectorLights() {}

    /** P_SpawnLightFlash: a broken lamp, which goes off for a moment now and then. */
    static void spawnFlash(World world, Sector sector) {
        sector.setSpecial(0);
        world.thinkers().add(new Flash(sector, Flash.brightTics(world)));
    }

    /**
     * P_SpawnStrobeFlash: a short light, again and again.
     *
     * @param darkTics how long it is dark
     * @param inSync if it starts at once, with the others like it, or at any moment
     */
    static void spawnStrobe(World world, Sector sector, int darkTics, boolean inSync) {
        sector.setSpecial(0);
        int tics = inSync ? 1 : (world.random().next() & 7) + 1;
        int low = Specials.lowestLightAround(sector);
        // With the same light all around, it goes completely dark
        world.thinkers().add(new Strobe(sector, low == sector.lightLevel() ? 0 : low, darkTics, tics));
    }

    /** P_SpawnGlowingLight: down and up, little by little. */
    static void spawnGlow(World world, Sector sector) {
        sector.setSpecial(0);
        world.thinkers().add(new Glow(sector));
    }

    /** P_SpawnFireFlicker: like the light of a fire. */
    static void spawnFireFlicker(World world, Sector sector) {
        sector.setSpecial(0);
        world.thinkers().add(new FireFlicker(sector));
    }

    /** A light that waits for some tics between a change and the next one. */
    private abstract static class Blinking extends Thinker {

        final Sector sector;
        final int high;
        final int low;
        private int tics;

        Blinking(Sector sector, int low, int tics) {
            this.sector = sector;
            this.high = sector.lightLevel();
            this.low = low;
            this.tics = tics;
        }

        @Override
        protected void think(World world) {
            tics--;

            if (tics == 0) {
                tics = change(world);
            }
        }

        /** Changes the light, and tells how many tics are left until the next change. */
        abstract int change(World world);
    }

    /** T_LightFlash. */
    private static final class Flash extends Blinking {

        Flash(Sector sector, int tics) {
            super(sector, Specials.lowestLightAround(sector), tics);
        }

        /** maxtime is used as a mask, and 64 is a single bit: it is always 1 or 65. */
        static int brightTics(World world) {
            return (world.random().next() & 64) + 1;
        }

        @Override
        int change(World world) {
            if (sector.lightLevel() == high) {
                sector.setLightLevel(low);
                return (world.random().next() & 7) + 1;
            }

            sector.setLightLevel(high);
            return brightTics(world);
        }
    }

    /** T_StrobeFlash. */
    private static final class Strobe extends Blinking {

        private final int darkTics;

        Strobe(Sector sector, int low, int darkTics, int tics) {
            super(sector, low, tics);
            this.darkTics = darkTics;
        }

        @Override
        int change(World world) {
            if (sector.lightLevel() == low) {
                sector.setLightLevel(high);
                return STROBE_BRIGHT;
            }

            sector.setLightLevel(low);
            return darkTics;
        }
    }

    /** T_FireFlicker. */
    private static final class FireFlicker extends Blinking {

        FireFlicker(Sector sector) {
            super(sector, Specials.lowestLightAround(sector) + 16, FIRE_TICS);
        }

        @Override
        int change(World world) {
            int amount = (world.random().next() & 3) * 16;
            // The original compares with the light of now, not with the highest one: after a dark moment, another one
            // is easier
            sector.setLightLevel(sector.lightLevel() - amount < low ? low : high - amount);
            return FIRE_TICS;
        }
    }

    /** T_Glow. */
    private static final class Glow extends Thinker {

        private final Sector sector;
        private final int high;
        private final int low;
        private boolean goingUp;

        Glow(Sector sector) {
            this.sector = sector;
            this.high = sector.lightLevel();
            this.low = Specials.lowestLightAround(sector);
        }

        @Override
        protected void think(World world) {
            int next = sector.lightLevel() + (goingUp ? GLOW_SPEED : -GLOW_SPEED);

            // It never gets to the ends: it waits for a tic and turns
            if (goingUp ? next >= high : next <= low) {
                goingUp = !goingUp;
            } else {
                sector.setLightLevel(next);
            }
        }
    }
}
