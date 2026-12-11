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
 * 5.3.6, M: Maser Cannon (the owner's spec: "Ultimate ability combining all three special Homies. Napoleon transforms into his weapon
 * form. Prometheus switches to his aggressive attack model and surrounds Napoleon's blade with intense animated flames. Zeus switches to
 * his black thundercloud attack model and surrounds the blade with violent deep-purple lightning. All three Homies combine their power
 * into one devastating attack. After a brief charging period, the player releases an enormous concentrated beam of combined elemental
 * energy ... Consumes three stored souls. Long cooldown. Player animation: Hold Napoleon forward with both hands during charging and
 * firing. After execution, Prometheus and Zeus immediately return to their normal models and positions. Napoleon returns to whichever form
 * he was using before the ability was activated"): its numbers (pure). Napoleon comes into the hand as for Ikoku Sovereignty
 * ({@link IkokuRules}'s FROM_* and its steps), the homies gather round his blade while it charges ({@link #CHARGE}), the beam pours for
 * {@link #FIRE} ticks, then everyone goes back.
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
    public static final float HURT = 9.0F;
    public static final int HURT_EVERY = 4;
    public static final int BURN = 5;
    /** The impact where it first strikes: radius, damage at the middle, throw. */
    public static final double IMPACT = 6.5;
    public static final float IMPACT_HURT = 50.0F;
    public static final double IMPACT_KNOCK = 2.6;
    /** Where it keeps striking while it pours: a smaller blast this often (ticks), this wide, this hard. */
    public static final int SPLASH_EVERY = 8;
    public static final double SPLASH = 3.2;
    public static final float SPLASH_HURT = 10.0F;
    /** Napoleon's blade held forward low, braced at the hip as a cannon (soru_maser, measured off the clip's still hold on the game's rig
     * by tools/napoleon_preview's chain): his guard and his point, from the eye (blocks down, blocks ahead along the body's facing,
     * blocks to its right). The beam leaves from his point. */
    public static final double HILT_DOWN = 0.52;
    public static final double HILT_AHEAD = 0.73;
    public static final double HILT_RIGHT = 0.25;
    public static final double TIP_DOWN = 0.15;
    public static final double TIP_AHEAD = 3.49;
    public static final double TIP_RIGHT = -0.12;
    /** Where the homies float while it charges and pours: beside his blade (blocks out to its side, up), {@link #ALONG} of the way from
     * his guard to his point. */
    public static final double SIDE = 1.15;
    public static final double OVER = 0.55;
    public static final double ALONG = 0.4;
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

    /**
     * A point {@code u} of the way (0 his guard, 1 his point) along Napoleon's blade held forward, for an eye at ({@code x}, {@code y},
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
