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
 * ({@link IkokuRules}'s FROM_* and its steps) and is pointed straight ahead, level, in both hands. Prometheus and Zeus, enraged, float on either side of
 * his blade and blast it, the one with fire, the other with lightning, from {@link #POURED} until {@link #BREATH}; everything holds its breath; at
 * {@link #CHARGE} the beam leaves the front of his blade as a needle that is as far as it goes within a few ticks, and {@link #NEEDLE} ticks on it swells
 * all at once into a beam that tears through whatever it meets, until {@link #CHARGE} + {@link #FIRE}. Its aim is fixed as it leaves. Then everyone goes
 * back to the form and the place they had. It takes three stored souls and rests long.
 */
public final class MaserRules {
    /** What it costs and how long it cools (ticks). */
    public static final int SOULS = 3;
    public static final int COOL = 900;
    /** The homies are by the blade by {@link #GATHER}, blast it from {@link #POURED} to {@link #BREATH}; the needle leaves at {@link #CHARGE}, swells
     * {@link #NEEDLE} ticks later and pours until {@link #CHARGE} + {@link #FIRE} (tools/maser_clip.py keeps the same clock). */
    public static final int GATHER = 8;
    public static final int POURED = 16;
    public static final int BREATH = 58;
    public static final int CHARGE = 64;
    public static final int NEEDLE = 7;
    public static final int FIRE = 52;
    /** Napoleon's blade back into his crown from {@link #BACK}, he back where he was by {@link #END} (IkokuRules' steps). */
    public static final int BACK = CHARGE + FIRE + 2;
    public static final int END = BACK + IkokuRules.SHEATHE + IkokuRules.HOP;
    /** Already his blade: the clip ends here, on the Kanabo's stance. */
    public static final int STANCE_END = BACK + 4;
    /** The beam: its longest (blocks), how fast its front runs out (blocks a tick), how far its aim may turn a tick while it is still the needle (degrees:
     * the view is held from the let-go, and the server hears of it a few ticks late). */
    public static final double RANGE = 200.0;
    public static final double RUN = 50.0;
    public static final double TURN = 12.0;
    /** How wide it hurts round its line (blocks) as the needle and swollen, what either hurts every {@link #HURT_EVERY} ticks, how long it sets alight (s). */
    public static final double PRICK = 0.5;
    public static final double REACH = 3.4;
    public static final float PRICK_HURT = 4.0F;
    public static final float HURT = 8.0F;
    public static final int HURT_EVERY = 4;
    public static final int BURN = 8;
    /** The blast where it strikes as it swells: radius, damage at the middle, throw. */
    public static final double IMPACT = 9.0;
    public static final float IMPACT_HURT = 35.0F;
    public static final double IMPACT_KNOCK = 2.8;
    /** The last and greatest blast, where it ends as it dies. */
    public static final double LAST = 13.0;
    public static final float LAST_HURT = 60.0F;
    public static final double LAST_KNOCK = 3.4;
    /** Where it keeps striking while it pours: a smaller blast this often (ticks), this wide, this hard; and it bores on through what it struck: every
     * {@link #BORE_EVERY} ticks a hole {@link #BORE} blocks round, {@link #BORE_IN} blocks further in. */
    public static final int SPLASH_EVERY = 6;
    public static final double SPLASH = 5.5;
    public static final float SPLASH_HURT = 8.0F;
    public static final int BORE_EVERY = 2;
    public static final double BORE = 4.6;
    public static final double BORE_IN = 2.2;
    /** Land it only passes through is torn out of its way: holes this round, this far apart, from this far out (blocks), at most so many a tick. */
    public static final double TEAR = 2.7;
    public static final double TEAR_STEP = 3.0;
    public static final double TEAR_FROM = 7.0;
    public static final int TEAR_MOST = 6;
    /** Napoleon held out level (soru_maser, measured off the clip's still hold with the blade as it is drawn: tools/preview/SoulShots, TIP=1): the foot of
     * his blade and the front of its curve ({@link #FRONT_AT}), from the eye (blocks down, blocks ahead along the body's facing, blocks to its right). The
     * beam leaves from that front, at the height of the hands. */
    public static final double HILT_DOWN = 0.76;
    public static final double HILT_AHEAD = 1.03;
    public static final double HILT_RIGHT = 0.1;
    public static final double FRONT_DOWN = 0.45;
    public static final double FRONT_AHEAD = 3.06;
    public static final double FRONT_RIGHT = 0.0;
    /** The front of his blade's curve in the blade form's own units: its outer edge, furthest along him, as high as the hand that holds him. */
    public static final double[] FRONT_AT = {-8.7, 43.1};
    /** How far his blade bows under the line from its foot to that front at its middle (blocks). */
    public static final double BOW = 0.38;
    /** Off the front of his blade the beam meets the look where the first foe or block on it is: how far off the look a foe still counts as on it (blocks),
     * and how near it may meet at the least (blocks). */
    public static final double ON = 0.4;
    public static final double NEAREST = 6.0;
    /** Where the homies float while they blast him: blocks ahead, out to the side, over the blade; and how big they are drawn there, of their enraged size. */
    public static final double BESIDE = 2.1;
    public static final double SIDE = 3.1;
    public static final double OVER = 1.05;
    public static final double DRAWN = 0.85;
    /** The beam's look: the needle's radius, the swollen beam's (its skin, and its white core of it), the neck it leaves the blade by, how far out it is full. */
    public static final double THIN = 0.085;
    public static final double WIDTH = 3.3;
    public static final double CORE = 0.6;
    public static final double NECK = 0.16;
    public static final double NECK_LONG = 11.0;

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

    /** How full the blade is {@code age} ticks into the move (0 to 1, from the first of the fire and lightning to the last). */
    public static double charge(double age) {
        return IkokuRules.ease(clamp((age - POURED) / (BREATH - POURED)));
    }

    /** How hard the two blast the blade {@code age} ticks into the move (0 to 1): until the breath, and again as the swollen beam pours. */
    public static double fed(double age) {
        double first = Math.min(clamp((age - POURED) / 3.0), clamp((BREATH + 1.5 - age) / 1.5));
        double again = 0.8 * Math.min(clamp((age - CHARGE - NEEDLE) / 3.0), clamp((CHARGE + FIRE - 5.0 - age) / 5.0));
        return Math.max(first, again);
    }

    /** How deep the breath before the let-go is (0 to 1): everything drawn in to the front of the blade. */
    public static double breath(double age) {
        return age >= CHARGE ? 0.0 : clamp((age - BREATH) / (CHARGE - 1.0 - BREATH));
    }

    /** How strong the beam is {@code age} ticks into the move: there at once, thinned away over its last 7. */
    public static double strength(double age) {
        double t = age - CHARGE;
        return t < 0.0 || t > FIRE ? 0.0 : IkokuRules.ease(clamp((FIRE - t) / 7.0));
    }

    /** How far swollen the beam is {@code d} blocks out, {@code fired} ticks after it left: 0 the needle, 1 the beam, a little past it as it bursts open. The
     * swelling runs out along it from the blade. */
    public static double swell(double fired, double d) {
        double u = clamp((fired - NEEDLE - d / RUN) / 2.2) - 1.0;
        return u <= -1.0 ? 0.0 : 1.0 + 2.6 * u * u * u + 1.6 * u * u;
    }

    /** The beam's radius {@code d} blocks out of the blade, {@code fired} ticks after it left (blocks): a needle, then the beam, narrow at the blade. */
    public static double radius(double fired, double d) {
        double u = clamp(d / NECK_LONG);
        double full = WIDTH * (NECK + (1.0 - NECK) * u * (2.0 - u));
        double open = swell(fired, d);
        return (THIN + (full - THIN) * open) * strength(CHARGE + fired);
    }

    /** Whether the beam has swollen {@code fired} ticks after it left. */
    public static boolean swollen(double fired) {
        return fired >= NEEDLE;
    }

    /** The aim turned toward {@code want} (degrees) from {@code now} by at most {@link #TURN}. */
    public static double follow(double now, double want) {
        double d = ((want - now) % 360.0 + 540.0) % 360.0 - 180.0;
        return now + Math.max(-TURN, Math.min(TURN, d));
    }

    /**
     * A point {@code u} of the way (0 the foot of his blade, 1 the front of its curve) between them as he is held out, for an eye at ({@code x}, {@code y},
     * {@code z}) and a body facing {@code yaw} (degrees): into {@code out}.
     */
    public static void blade(double x, double y, double z, double yaw, double u, double[] out) {
        double ahead = HILT_AHEAD + (FRONT_AHEAD - HILT_AHEAD) * u;
        double down = HILT_DOWN + (FRONT_DOWN - HILT_DOWN) * u;
        double right = HILT_RIGHT + (FRONT_RIGHT - HILT_RIGHT) * u;
        off(x, y, z, yaw, ahead, -down, right, out);
    }

    /** A point on his blade's own bow, {@code u} of the way from its foot {@code hilt} to its front {@code front} (both in the world): into {@code out}. */
    public static void along(double[] hilt, double[] front, double u, double[] out) {
        for (int k = 0; k < 3; k++) {
            out[k] = hilt[k] + (front[k] - hilt[k]) * u;
        }
        out[1] -= BOW * 4.0 * u * (1.0 - u);
    }

    /**
     * Where Prometheus ({@code prometheus}: on the blade's right) or Zeus (on its left) floats {@code age} ticks into the move beside the blade held out
     * (eye and facing as {@link #blade}): shuddering as he blasts it, thrown back as the beam swells. Into {@code out}.
     */
    public static void homie(double x, double y, double z, double yaw, boolean prometheus, double age, double[] out) {
        double phase = prometheus ? 0.0 : 1.7;
        double shudder = 0.05 * fed(age);
        double since = age - CHARGE - NEEDLE;
        double back = since < 0.0 ? 0.0 : 0.9 * Math.exp(-since / 6.0) * clamp(since / 1.5);
        double side = (SIDE + back) * (prometheus ? 1.0 : -1.0) + shudder * Math.sin(age * 2.9 + phase);
        double up = -HILT_DOWN + OVER + 0.1 * Math.sin(age * 0.35 + phase) + shudder * Math.sin(age * 3.7 + phase) + 0.3 * back;
        off(x, y, z, yaw, BESIDE - 0.4 * back, up, side, out);
    }

    /** ({@code ahead}, {@code up}, {@code right}) blocks off (x, y, z) for a body facing {@code yaw} degrees. */
    private static void off(double x, double y, double z, double yaw, double ahead, double up, double right, double[] out) {
        double r = Math.toRadians(yaw);
        // the facing (-sin, 0, cos) and the body's right (-cos, 0, -sin)
        out[0] = x - Math.sin(r) * ahead - Math.cos(r) * right;
        out[1] = y + up;
        out[2] = z + Math.cos(r) * ahead - Math.sin(r) * right;
    }

    static double clamp(double x) {
        return x < 0.0 ? 0.0 : Math.min(1.0, x);
    }
}
