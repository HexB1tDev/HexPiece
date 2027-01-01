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
package com.hexhaki.piece.haki;

/**
 * 2.4.4: a body a Haki stun lands on falls down (pure, tested in {@code LightningTests.stunFall}; {@code server/HakiFalls} starts it,
 * {@code client/fx/Tumbles} draws it). The owner: "whenever haki stun lands on the entity or player, no matter if it's modded or not, I
 * want that entity to ragdoll and like fall to a random side, usually like opposite where the lightning hit the entity, like just a
 * small ... just a very small like fall backwards type thing and like keep them stunned. Like instead of the current animation, that
 * makes them like just like look up weird. Make them like actually fall down, like, and stay stunned, like for a little while" and "this
 * should affect literally all entities".
 *
 * <p>The original knocked a stunned body down by forcing the swimming pose on it, which on anything but a player only tips its head back
 * (the "look up weird"), and played a player its knockdown animations. Now every body goes over the same way, whatever its model: the
 * whole of it tips over from its feet away from the Haki user ({@link #direction}: mostly straight away, now and then to one side),
 * falling faster as it goes ({@link #FALL_TICKS}) and sliding back a little ({@link #SLIDE}), thumps down nearly flat ({@link #LIE}) with
 * a small bounce, lies there while it is stunned (at least {@link #MIN_DOWN} ticks: {@link #down}) with its head lolled to one side, its
 * limbs as they fell ({@link #limp}) and its eyes shut, still, then gets back up ({@link #GETUP_TICKS}).
 */
public final class StunFall {
    /** How long the fall takes, the bounce after it, getting up (ticks). */
    public static final int FALL_TICKS = 7;
    public static final int SETTLE_TICKS = 5;
    public static final int GETUP_TICKS = 12;
    /** It stays down at least this long (ticks), however short the stun that knocked it down. */
    public static final int MIN_DOWN = 40;
    /** How far over it lies (radians from upright), how far it bounces back up on landing, how far it slides back (blocks). */
    public static final double LIE = Math.toRadians(84.0);
    public static final double BOUNCE = 0.16;
    public static final double SLIDE = 0.25;
    /** How far its head lolls to one side lying there (radians). */
    public static final double HEAD_LOLL = 0.5;
    /** Most falls go this far either side of straight away from the Haki user (degrees); one in {@link #SIDEWAYS_ONE_IN} goes to a side. */
    public static final double SPREAD = 35.0;
    public static final int SIDEWAYS_ONE_IN = 4;

    /** How fast a push may lift a body that lies stunned (blocks a tick: about a jump), and how high over where it last lay (blocks). */
    public static final double RISE = 0.42;
    public static final double HIGH = 2.5;
    /** How fast a stunned body that nothing pulls down sinks (blocks a tick). */
    public static final double SINK = 0.08;

    /** What a stunned body keeps of a push {@code up} (blocks a tick), {@code over} blocks above where it last lay. */
    public static double rise(double up, double over) {
        return over >= HIGH ? Math.min(up, 0.0) : Math.min(up, RISE);
    }

    /**
     * The limbs of a body that lies stunned, {@code flat} (0 upright to 1 lying) down: nothing holds them, so on its back or its face the
     * arms fall out from its sides and the legs apart; on a side ({@code aside}: 1 its right, -1 its left, 0 neither) nothing stays up in
     * the air: they drop before it. No two bodies lie quite the same ({@code seed}). As the people's clips have it
     * (client/npc/StylePoser): a row for the body, the head, the right arm, the left arm, the right leg, the left leg, the hand and the
     * scabbard; x, y, z, pitch, yaw, roll, bend (degrees) and how much of it shows. The body and the head are the fall's own.
     */
    public static float[][] limp(long seed, double flat, double aside) {
        float[][] p = new float[8][8];
        float shows = (float) Math.max(0.0, Math.min(1.0, flat));
        double on = Math.min(1.0, Math.abs(aside));
        on *= on;
        for (int part = 2; part < 6; part++) {
            boolean arm = part < 4;
            boolean under = (part % 2 == 0) == (aside > 0.0);
            double out = arm ? 34.0 + 34.0 * draw(seed, part) : 5.0 + 11.0 * draw(seed, part);
            double pitch = (arm ? -4.0 : -3.0) + (arm ? 10.0 : 8.0) * (draw(seed, part + 8) - 0.5);
            double before = arm ? under ? -62.0 - 24.0 * draw(seed, part + 4) : -24.0 - 22.0 * draw(seed, part + 4)
                : under ? 4.0 : -12.0 - 14.0 * draw(seed, part + 4);
            out += ((arm ? under ? 4.0 : -3.0 : 0.0) - out) * on;
            p[part][3] = (float) (pitch + (before - pitch) * on);
            p[part][5] = (float) (part % 2 == 0 ? out : -out);
            p[part][7] = shows;
        }
        return p;
    }

    /** One of {@code seed}'s draws (0 to 1). */
    private static double draw(long seed, int which) {
        long h = (seed + which * 0x9E3779B97F4A7C15L) * 0xBF58476D1CE4E5B9L;
        h ^= h >>> 29;
        return ((h * 0x94D049BB133111EBL) >>> 40) / (double) (1L << 24);
    }

    /** One moment of a fall: how far over (radians), how far slid back (blocks), the head's loll (radians, + to the right), how flat. */
    public record Frame(double angle, double slide, double head, double flat) {
        public static final Frame NONE = new Frame(0.0, 0.0, 0.0, 0.0);
    }

    private StunFall() {
    }

    /** How long a body knocked down by a stun of {@code ticks} stays down (ticks). */
    public static int down(int ticks) {
        return Math.max(MIN_DOWN, ticks);
    }

    /**
     * The way a body falls (a unit vector on the ground, x and z) given the way away from the Haki user ({@code awayX}, {@code awayZ}; zero
     * for none known: a random way) and two random draws (0 to 1): mostly within {@link #SPREAD} of straight away, one in
     * {@link #SIDEWAYS_ONE_IN} to one side.
     */
    public static double[] direction(double awayX, double awayZ, double roll, double roll2) {
        double length = Math.hypot(awayX, awayZ);
        double base = length < 1.0E-6 ? roll2 * Math.PI * 2.0 : Math.atan2(awayZ, awayX);
        double turn;
        if (length >= 1.0E-6 && (int) Math.floor(roll * SIDEWAYS_ONE_IN) == 0) {
            // to one side: a quarter turn either way, give or take 20 degrees
            turn = Math.toRadians((roll2 < 0.5 ? -1.0 : 1.0) * (70.0 + 40.0 * Math.abs(roll2 - 0.5) * 2.0));
        } else {
            turn = Math.toRadians((roll2 * 2.0 - 1.0) * SPREAD);
        }
        double a = base + turn;
        return new double[] {Math.cos(a), Math.sin(a)};
    }

    /** {@code t} ticks after the stun landed, the body down for {@code down} ticks, {@code seed} its own (which way the head lolls). */
    public static Frame at(double t, int down, long seed) {
        if (t < 0.0 || over(t, down)) {
            return Frame.NONE;
        }
        double side = (seed & 1L) == 0 ? 1.0 : -1.0;
        double angle;
        double slide;
        if (t < FALL_TICKS) {
            // over faster and faster, as a body falls
            double u = t / FALL_TICKS;
            angle = LIE * u * u;
            slide = SLIDE * smooth(u);
        } else if (t < FALL_TICKS + SETTLE_TICKS) {
            // the thump: a small bounce back up off the ground, settling
            double s = (t - FALL_TICKS) / SETTLE_TICKS;
            angle = LIE - BOUNCE * Math.sin(Math.PI * s) * (1.0 - s);
            slide = SLIDE;
        } else {
            angle = LIE; // out cold: it lies still
            slide = SLIDE;
        }
        double up = t > down ? smooth((t - down) / GETUP_TICKS) : 0.0;
        angle *= 1.0 - up;
        slide *= 1.0 - up;
        double head = HEAD_LOLL * side * smooth(Math.min(1.0, t / FALL_TICKS)) * (1.0 - up);
        return new Frame(angle, slide, head, Math.abs(Math.sin(angle)));
    }

    /** Thrown against a wall: how long it takes to be flat against it, and how long after that it comes down off it (ticks). */
    public static final double SLAM_TICKS = 1.5;
    public static final double PINNED_TICKS = 6.0;

    /** Whether a body {@code s} ticks after it met a wall is over the way out of it (before that, still the way it fell). */
    public static boolean off(double s) {
        return s >= SLAM_TICKS;
    }

    /**
     * As {@link #at}, a body that met a wall {@code s} ticks ago: thrown up flat against it from however far over it was, still a moment, then
     * over the other way, out of the wall ({@link #off}), and lying there as after any fall. It would lie in the wall otherwise.
     */
    public static Frame slammed(double t, double s, int down, long seed) {
        if (s < 0.0 || over(t, down)) {
            return at(t, down, seed);
        }
        if (!off(s)) {
            Frame was = at(t, down, seed);
            double left = 1.0 - smooth(s / SLAM_TICKS);
            return new Frame(was.angle * left, was.slide * left, was.head * left, Math.abs(Math.sin(was.angle * left)));
        }
        double falls = s - SLAM_TICKS - PINNED_TICKS;
        if (falls < 0.0) {
            return Frame.NONE;
        }
        return at(falls, (int) Math.max(1.0, Math.round(down - (t - falls))), seed);
    }

    /**
     * 2.5.1: a stunned player's own first-person view as they go over (the open item since 2.4.4: their own camera did not fall with
     * them; the game cannot lower the eye, so the view turns as the head would): how far it rolls (degrees; + the world turning
     * anticlockwise on the screen, as when the head goes over to the right) and pitches (degrees; + down) at {@code angle} over (radians,
     * a {@link Frame}'s), falling along {@code fallX, fallZ} (unit, on the ground) while facing {@code yaw} (degrees, Minecraft's: 0 looks
     * along +z) as they fell. Over backwards they lie looking at the sky, forwards at the ground, to a side with the world on its side.
     */
    public static double[] view(double angle, double fallX, double fallZ, double yaw) {
        double r = Math.toRadians(yaw);
        double forward = fallX * -Math.sin(r) + fallZ * Math.cos(r);
        double right = fallX * -Math.cos(r) + fallZ * -Math.sin(r);
        double degrees = Math.toDegrees(angle);
        return new double[] {degrees * right, degrees * forward};
    }

    /** True once it is back on its feet. */
    public static boolean over(double t, int down) {
        return t >= down + GETUP_TICKS;
    }

    static double smooth(double t) {
        double u = Math.max(0.0, Math.min(1.0, t));
        return u * u * (3.0 - 2.0 * u);
    }
}
