/*
 * HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
 * Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
 *
 * HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
 * characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
 * material and claims no rights to it.
 * NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
 * See LICENSE, LEGAL.md and CREDITS.md.
 */
package com.hexhaki.piece.fist;

/**
 * Kingbreaker in numbers (pure, tested): one punch whose force goes on through the air in a cone, tapped or held. Tapped it is quick and
 * short; held it gathers for {@link #FULL} ticks, hits far harder, goes further and opens wider. The Haki on the fist ({@link Coat}) makes
 * either deal more, reach further and open wider; none is needed. The server (server/Kingbreaker), the drawing (fist/KingArt), the hand and
 * the clips (tools/fist_anims.py) all read these beats.
 */
public final class KingRules {
    /** What is on the fist: nothing, Armament, or Ryou over it. */
    public enum Coat {
        BARE(1.0, 1.0, 0.0),
        ARMAMENT(1.35, 1.2, 4.0),
        RYOU(1.7, 1.45, 8.0);

        /** The damage and the reach times this, the cone's half angle this many degrees wider. */
        public final double damage;
        public final double reach;
        public final double wider;

        Coat(double damage, double reach, double wider) {
            this.damage = damage;
            this.reach = reach;
            this.wider = wider;
        }

        public static Coat byCode(int code) {
            return values()[Math.max(0, Math.min(values().length - 1, code))];
        }
    }

    /** Let go within this many ticks of the press, it is a tap. */
    public static final int TAP = 6;
    /** Held this long it is full; held {@link #MOST} it goes by itself. */
    public static final int FULL = 30;
    public static final int MOST = 100;
    /** Ticks from the punch let go to its force: the tap has its whole wind-up in it, the held one is drawn back already. */
    public static final int TAP_AT = 5;
    public static final int HELD_AT = 3;
    /** How long the punch keeps the user from another (ticks from its force). */
    public static final int AFTER = 9;
    public static final int TAP_COOLDOWN = 120;
    public static final int HELD_COOLDOWN = 280;
    /** The damage of a tap, and of a held one at no charge and at full. */
    public static final double TAP_DAMAGE = 14.0;
    public static final double HELD_LEAST = 18.0;
    public static final double HELD_MOST = 34.0;
    /** How far the force goes (blocks), and how wide it opens (degrees either side of the look). */
    public static final double TAP_RANGE = 8.0;
    public static final double HELD_RANGE_LEAST = 10.0;
    public static final double HELD_RANGE_MOST = 16.0;
    public static final double TAP_HALF = 22.0;
    public static final double HELD_HALF = 28.0;
    /** At its far end the force has lost this share of its damage. */
    public static final double SPENT = 0.4;
    /** What the coat costs in Haki's energy, tapped and held; with less than that left the punch goes bare. */
    public static final double TAP_ENERGY = 10.0;
    public static final double HELD_ENERGY = 30.0;
    /** How long the force flies (ticks), and how long all of it is drawn. */
    public static final int BLOWN = 11;
    public static final int LIFE = 26;
    /** The ground broken under it: how far down it looks for some (blocks), and how deep the breaking goes tapped and full. */
    public static final double FLOOR = 3.2;
    public static final double TAP_DEEP = 1.0;
    public static final double HELD_DEEP = 3.0;
    /** The user is slowed this much while the fist is held. */
    public static final double SLOWED = 0.45;

    private KingRules() {
    }

    /** How full the punch is, {@code held} ticks after the press (0 to 1; a tap is always 0). */
    public static double charge(double held) {
        return Math.max(0.0, Math.min(1.0, (held - TAP) / (FULL - TAP)));
    }

    public static boolean tapped(long held) {
        return held < TAP;
    }

    /** Its damage right before the fist. */
    public static double damage(boolean tap, double charge, Coat coat) {
        return (tap ? TAP_DAMAGE : HELD_LEAST + (HELD_MOST - HELD_LEAST) * unit(charge)) * coat.damage;
    }

    /** Its damage {@code far} blocks out of its {@code range}. */
    public static double damageAt(double damage, double far, double range) {
        return damage * (1.0 - SPENT * unit(far / Math.max(1.0, range)));
    }

    public static double range(boolean tap, double charge, Coat coat) {
        return (tap ? TAP_RANGE : HELD_RANGE_LEAST + (HELD_RANGE_MOST - HELD_RANGE_LEAST) * unit(charge)) * coat.reach;
    }

    /** Its cone: degrees either side of the look. */
    public static double half(boolean tap, double charge, Coat coat) {
        return (tap ? TAP_HALF : TAP_HALF + (HELD_HALF - TAP_HALF) * unit(charge)) + coat.wider;
    }

    /** How hard whoever it takes is thrown back (blocks a tick, level) and up. */
    public static double push(boolean tap, double charge, Coat coat) {
        return (tap ? 1.0 : 1.3 + 0.8 * unit(charge)) * (0.7 + 0.3 * coat.reach);
    }

    public static double lift(boolean tap, double charge) {
        return tap ? 0.28 : 0.34 + 0.16 * unit(charge);
    }

    public static int cooldown(boolean tap) {
        return tap ? TAP_COOLDOWN : HELD_COOLDOWN;
    }

    public static double energy(boolean tap) {
        return tap ? TAP_ENERGY : HELD_ENERGY;
    }

    /**
     * Whether a point ({@code dx}, {@code dy}, {@code dz} from the fist) of a body {@code width} wide (half its width) is under the punch
     * thrown along ({@code lx}, {@code ly}, {@code lz}, unit): within {@code range} and {@code half} degrees of it, its width allowed.
     */
    public static boolean inside(double dx, double dy, double dz, double lx, double ly, double lz, double range, double half, double width) {
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist > range + width) {
            return false;
        }
        if (dist < Math.max(0.6, width)) {
            return true;
        }
        double along = (dx * lx + dy * ly + dz * lz) / dist;
        return along > 0.0 && Math.toDegrees(Math.acos(Math.min(1.0, along))) <= half + Math.toDegrees(Math.atan2(width, dist));
    }

    /** How long the force takes to come {@code far} blocks out of its {@code range} (ticks): fast at first, slower toward its end. */
    public static double arrives(double far, double range) {
        double share = Math.max(0.0, Math.min(0.98, far / Math.max(1.0, range)));
        return BLOWN * (1.0 - Math.pow(1.0 - share, 1.0 / 1.8));
    }

    /** How strong the punch looks and shakes the ground (0 to 1). */
    public static double strength(boolean tap, double charge, Coat coat) {
        return unit((tap ? 0.25 : 0.4 + 0.35 * unit(charge)) + 0.125 * coat.ordinal());
    }

    /**
     * Whether a cell of the ground ({@code along} blocks out before the fist's foot, {@code across} to its side) breaks, and how deep
     * (blocks; 0: not at all): under the cone from a block and a half out, deepest in the middle of it, ragged by {@code noise} (0 to 1), and
     * no further than two thirds of its reach.
     */
    public static double breaks(double along, double across, double range, double half, double deep, double noise) {
        double end = range * 0.66;
        if (along < 1.5 || along > end) {
            return 0.0;
        }
        double wide = 0.9 + along * Math.tan(Math.toRadians(half)) * 0.8;
        double off = Math.abs(across) / wide;
        double u = (along - 1.5) / Math.max(1.0E-6, end - 1.5);
        double dish = Math.sqrt(Math.max(0.0, 1.0 - off * off)) * Math.sin(Math.PI * Math.min(1.0, 0.18 + 0.82 * u));
        double d = deep * dish * (0.55 + 0.9 * noise);
        return d < 0.35 ? 0.0 : d;
    }

    /** How many places along its middle the ground bursts up at as the force passes, how far out the {@code k}th is, and its chunks there. */
    public static int bursts(boolean tap) {
        return tap ? 2 : 4;
    }

    public static double burst(int k, boolean tap, double range) {
        return range * 0.66 * (k + 0.9) / (bursts(tap) + 0.4);
    }

    /** How far to the side of its middle the {@code k}th is (blocks; one side, then the other), {@code along} out: the middle stays clear to see. */
    public static double aside(int k, double along, double half) {
        return ((k & 1) == 0 ? -1.0 : 1.0) * (0.5 + 0.6 * along * Math.tan(Math.toRadians(half)));
    }

    public static int chunks(boolean tap, double strength) {
        return tap ? 4 : 4 + (int) Math.round(3 * unit(strength));
    }

    private static double unit(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }
}
