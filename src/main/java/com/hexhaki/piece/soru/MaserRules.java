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
package com.hexhaki.piece.soru;

/**
 * M, Maser Cannon: the ultimate of the three special homies, its numbers (pure). Napoleon comes into the hand as for Ikoku Sovereignty
 * ({@link IkokuRules}'s FROM_* and its steps); Prometheus's flames and Zeus's purple lightning gather round his blade while it charges
 * ({@link #CHARGE}), held forward in both hands; the beam of all three pours for {@link #FIRE} ticks; then everyone goes back to the form
 * and the place they had. It takes three stored souls and rests long.
 */
public final class MaserRules {
    /** What it costs and how long it cools (ticks). */
    public static final int SOULS = 3;
    public static final int COOL = 900;
    /** The homies reach the blade by {@link #GATHER}; the beam leaves at {@link #CHARGE} and pours until {@link #CHARGE} + {@link #FIRE}. */
    public static final int GATHER = 8;
    public static final int CHARGE = 30;
    public static final int FIRE = 40;
    /** Napoleon's blade back into his crown from {@link #BACK}, he back where he was by {@link #END} (IkokuRules' steps). */
    public static final int BACK = CHARGE + FIRE + 2;
    public static final int END = BACK + IkokuRules.SHEATHE + IkokuRules.HOP;
    /** Already his blade: the clip ends here, on the Kanabo's stance. */
    public static final int STANCE_END = BACK + 4;
    /** The beam: its longest (blocks), how fast its front runs out (blocks a tick), how far its aim may turn a tick (degrees). */
    public static final double RANGE = 64.0;
    public static final double RUN = 9.0;
    public static final double TURN = 2.5;
    /** Its body: how wide it hurts round its line (blocks), what it hurts every {@link #HURT_EVERY} ticks, how long it sets alight (s). */
    public static final double REACH = 1.5;
    public static final float HURT = 2.5F;
    public static final int HURT_EVERY = 4;
    public static final int BURN = 5;
    /** The impact where it first strikes: radius, damage at the middle, throw. */
    public static final double IMPACT = 6.5;
    public static final float IMPACT_HURT = 24.0F;
    public static final double IMPACT_KNOCK = 2.6;
    /** Where it keeps striking while it pours: a smaller blast this often (ticks), this wide, this hard. */
    public static final int SPLASH_EVERY = 8;
    public static final double SPLASH = 3.2;
    public static final float SPLASH_HURT = 3.0F;
    /** Napoleon's blade reared up over the fists, his edge back and the hook of him looking ahead (soru_maser, measured off the clip's still hold
     * with the blade as it is drawn: tools/preview/SoulShots, TIP=1, whose body is 1.0517 of its model, a player 15/16 of it): the foot of his blade and his very point, from the eye (blocks down, blocks
     * ahead along the body's facing, blocks to its right). The beam leaves from his point. */
    public static final double HILT_DOWN = 0.351;
    public static final double HILT_AHEAD = 0.633;
    public static final double HILT_RIGHT = 0.121;
    public static final double TIP_DOWN = -1.355;
    public static final double TIP_AHEAD = 1.342;
    public static final double TIP_RIGHT = 1.394;
    /** Out of his point the beam meets the look where the first foe or block on it is: how far off the look a foe still counts as on it (blocks), how
     * near it may meet at the least (blocks), and how much one over that distance may change a tick (from one foe to the next with no jump). */
    public static final double ON = 0.4;
    public static final double NEAREST = 4.0;
    public static final double NEARER = 0.06;
    /** Where the homies float while it charges and pours: beside his blade (blocks out to its side, up), {@link #ALONG} of the way from
     * his guard to his point. */
    public static final double SIDE = 2.1;
    public static final double OVER = 0.25;
    public static final double ALONG = 0.15;
    /** How big the two are drawn there, of their enraged size: the blade and its point are never behind them. */
    public static final double DRAWN = 0.62;
    /** The beam's look: its core's radius, the fire round it, at full strength. */
    public static final double CORE = 0.6;
    public static final double WIDTH = 1.6;

    private MaserRules() {
    }

    /** Where Napoleon is drawn {@code age} ticks into the move (IkokuRules' timeline, held until {@link #BACK}). */
    public static double inHand(int from, double age) {
        return IkokuRules.inHand(from, shift(age));
    }

    public static double appear(int from, double age) {
        return IkokuRules.appear(from, shift(age));
    }

    public static int turn(int from, double age) {
        return IkokuRules.turn(from, shift(age));
    }

    public static double turnAge(int from, double age) {
        return IkokuRules.turnAge(from, shift(age));
    }

    /** Ikoku's timeline held at its slash until {@link #BACK}, then run on from its own BACK. */
    static double shift(double age) {
        double hold = BACK - IkokuRules.BACK;
        if (age < IkokuRules.OUT) {
            return age;
        }
        return age < BACK ? Math.min(age, IkokuRules.BACK - 0.5) : age - hold;
    }

    /** The tick {@code from}'s move ends. */
    public static int end(int from) {
        return from == IkokuRules.FROM_BLADE ? STANCE_END : END;
    }

    /** How far the beam's front has run {@code age} ticks after it left (blocks), never past {@code reach} (where it strikes). */
    public static double front(double age, double reach) {
        return Math.min(reach, Math.max(0.0, age) * RUN);
    }

    /** How strong the charge is {@code age} ticks into the move (0 to 1, from the homies gathered to the let-go). */
    public static double charge(double age) {
        return IkokuRules.ease(clamp((age - GATHER) / (CHARGE - GATHER)));
    }

    /** How strong the beam is {@code age} ticks into the move: grown out in 3 ticks, full, thinned over its last 6. */
    public static double strength(double age) {
        double t = age - CHARGE;
        if (t < 0.0 || t > FIRE) {
            return 0.0;
        }
        return Math.min(IkokuRules.ease(clamp(t / 3.0)), IkokuRules.ease(clamp((FIRE - t) / 6.0)));
    }

    /** The aim turned toward {@code want} (degrees) from {@code now} by at most {@link #TURN}. */
    public static double follow(double now, double want) {
        double d = ((want - now) % 360.0 + 540.0) % 360.0 - 180.0;
        return now + Math.max(-TURN, Math.min(TURN, d));
    }

    /** One over the distance the beam meets the look at, {@code was} a tick ago (NaN: it only now leaves), {@code meet} blocks out now. */
    public static double near(double was, double meet) {
        double want = 1.0 / Math.max(0.5, meet);
        return Double.isNaN(was) ? want : was + Math.max(-NEARER, Math.min(NEARER, want - was));
    }

    /**
     * A point {@code u} of the way (0 the foot of his blade, 1 his point) along Napoleon's blade as the cannon, for an eye at ({@code x}, {@code y},
     * {@code z}) and a body facing {@code yaw} (degrees): into {@code out}.
     */
    public static void blade(double x, double y, double z, double yaw, double u, double[] out) {
        double r = Math.toRadians(yaw);
        double ahead = HILT_AHEAD + (TIP_AHEAD - HILT_AHEAD) * u;
        double down = HILT_DOWN + (TIP_DOWN - HILT_DOWN) * u;
        double right = HILT_RIGHT + (TIP_RIGHT - HILT_RIGHT) * u;
        // the facing (-sin, 0, cos) and the body's right (-cos, 0, -sin)
        out[0] = x - Math.sin(r) * ahead - Math.cos(r) * right;
        out[1] = y - down;
        out[2] = z + Math.cos(r) * ahead - Math.sin(r) * right;
    }

    /**
     * Where Prometheus ({@code prometheus}: on the blade's right) or Zeus (on its left, a little higher) floats {@code age} ticks into
     * the move beside the blade held forward (eye and facing as {@link #blade}), bobbing as the power gathers: into {@code out}.
     */
    public static void homie(double x, double y, double z, double yaw, boolean prometheus, double age, double[] out) {
        blade(x, y, z, yaw, ALONG, out);
        double r = Math.toRadians(yaw);
        double fx = -Math.sin(r);
        double fz = Math.cos(r);
        // the body's right: (-fz, 0, fx)
        double side = prometheus ? SIDE : -SIDE;
        double bob = 0.12 * Math.sin(age * 0.35 + (prometheus ? 0.0 : 1.7));
        out[0] += -fz * side;
        out[1] += OVER + (prometheus ? 0.0 : 0.2) + bob;
        out[2] += fx * side;
    }

    static double clamp(double x) {
        return x < 0.0 ? 0.0 : Math.min(1.0, x);
    }
}
