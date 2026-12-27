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
package com.hexhaki.piece.cosy;

/**
 * A partner carried in the player's arms (pure): their back over the left arm, their knees over the right one, an arm about the player's
 * neck and their head by the player's shoulder, looking up. The frame is {@link CosyStand}'s, its middle under the player's feet, turned as
 * their body is. The player goes on being drawn by the game, their arms held out by a clip ({@link #CLIP}); this is the partner, and the
 * player's own arms as their own eyes see them (client/cosy/CarryFx, tools/preview/CarryShots).
 */
public final class CarryScene {
    /** The player's arms while they carry (assets player_animation, tools/kiss_anims.py). */
    public static final String CLIP = "carry_hold";
    /** Ticks to sweep them up, and to set them down on their feet again. */
    public static final double UP = 15.0;
    public static final double DOWN = 13.0;
    /** A kiss on the player's cheek (ticks). */
    public static final int KISS = 46;
    /** What the player's Conqueror's Haki is doing: nothing, gathering, its gust out, its release out; so long is it still felt after (ticks). */
    public static final int CALM = 0;
    public static final int GATHERS = 1;
    public static final int GUST = 2;
    public static final int BURST = 3;
    public static final int AFTER = 90;
    /** How long they stay pressed close once it is out, and until when they look at what it did (ticks). */
    static final double CLOSE = 26.0;
    static final double LOOKS = 78.0;
    /** How fast they press close, and let go again (a tick). */
    public static final double PRESS = 0.13;
    public static final double EASE = 0.07;
    /** Where they stand before and after (blocks ahead). */
    public static final double BEFORE = 0.85;
    /** Where {@link #CLIP} has the player's hands: the left one at the nape of their neck, the right one under their knees (right, ahead, up). */
    public static final double[] LEFT_HOLD = {-0.530, 0.420, 1.215};
    public static final double[] RIGHT_HOLD = {0.330, 0.460, 1.035};

    private CarryScene() {
    }

    /**
     * The moment {@code time} (ticks), {@code age} since they were picked up, {@code gone} since they are being set down (negative: they are
     * not), {@code kiss} ticks into a kiss (negative: none), the player's stride at {@code swing}, {@code amount} (0 to 1) of a run;
     * {@code own}: as the player's own eyes have them, a hand's breadth further ahead, so that their face is in sight. Into {@code c} ({@link CosyScene}'s channels) and {@code
     * legs} ({@link CosyStand#LEGS}).
     */
    public static void at(double time, double age, double gone, double kiss, double swing, double amount, boolean own, int seed, double wide, double tall,
                          double[] c, double[] legs) {
        at(time, age, gone, kiss, 0.0, 0.0, swing, amount, own, seed, wide, tall, c, legs);
    }

    /** How close they press ({@code since} ticks into {@code will}) once they are as close as they mean to be (0 to 1). */
    public static double wantsClose(int will, double since) {
        return will == GATHERS || will == BURST && since < CLOSE ? 1.0 : will == GUST && since < CLOSE * 0.6 ? 0.55 : 0.0;
    }

    /** How much they look at what it did, {@code since} ticks into {@code will} (0 to 1). */
    public static double wantsLook(int will, double since) {
        return (will == GUST && since >= CLOSE * 0.4 || will == BURST && since >= CLOSE) && since < LOOKS ? 1.0 : 0.0;
    }

    /** From {@code now} toward {@code want}, a tick on. */
    public static double eased(double now, double want) {
        double k = want > now ? PRESS : EASE;
        return Math.abs(want - now) < 0.004 ? want : now + (want - now) * k;
    }

    /** ... pressed {@code close} to the player (0 to 1) while their Conqueror's Haki gathers and goes out, and looking at what it did ({@code look}, 0 to 1). */
    public static void at(double time, double age, double gone, double kiss, double close, double look, double swing, double amount, boolean own, int seed,
                          double wide, double tall, double[] c, double[] legs) {
        java.util.Arrays.fill(c, 0.0);
        c[CosyScene.WIDE] = wide;
        c[CosyScene.TALL] = tall;
        double up = up(age, gone);
        double breath = Math.sin(time * 0.085 + seed % 7);
        c[CosyScene.BREATH] = breath;
        // the player, as the game has them: upright, the step's rise and fall
        double bob = amount * 0.035 * Math.abs(Math.sin(swing * 0.6662));
        CosyStand.put(c, CosyScene.ME, 0.0, 0.0, 12.0 / 16.0 * CosyScene.MINE, 0.0, 0.0, 0.0);
        double near = kiss < 0.0 ? 0.0 : CosyScene.smooth(kiss / 12.0) * CosyScene.smooth((KISS - kiss) / 12.0);
        // now and then they lay their head on the player's shoulder and shut their eyes for a while
        double rest = near > 0.0 ? 0.0 : CosyScene.glance(time, seed, 330.0, 120.0);
        // the air going tight: their face in the player's shoulder, their arms tighter
        close = CosyScene.smooth(close) * (1.0 - near);
        look = CosyScene.smooth(look) * (1.0 - near) * (1.0 - close);
        rest = Math.max(rest * (1.0 - look), close);
        double rock = Math.sin(time * 0.045 + seed) * 0.6 + amount * 2.2 * Math.sin(swing * 0.6662);

        double r = lerp(0.0, 0.10 + 0.029 * near, up) + (own ? 0.10 * up : 0.0);
        double u = lerp(BEFORE, 0.375 - 0.07 * near, up) + (own ? 0.13 * up : 0.0);
        double stands = 12.0 / 16.0 * tall;
        // swept up in an arc: down a little into the arms, then up
        double arc = -0.10 * Math.sin(Math.PI * Math.min(1.0, up * 1.0)) * (1.0 - up);
        double h = lerp(stands, 1.050 + 0.036 * near, up) + arc - (own ? 0.06 * up : 0.0) + up * (bob + 0.006 * breath);
        double roll = lerp(-180.0, -86.0 - 16.0 * near - 8.0 * rest, up);
        double tilt = lerp(0.0, 55.0 - 4.0 * near + rock, up);
        // whatever their size, it is their shoulders that lie at the player's own
        double longer = 12.0 / 16.0 * (tall - CosyScene.MINE) * up;
        r += longer * 0.70;
        h -= longer * 0.45;
        CosyStand.put(c, CosyScene.HEAD, r, u, h, roll, tilt, 0.0);

        // the look: up at the player, out ahead, or none at all
        double[] face = new double[3];
        CosyScene.body(c, CosyScene.ME, 0.0, -4.2, -3.0, face);
        double ahead = near > 0.0 ? 0.0 : Math.max(look, CosyScene.glance(time + 90.0, seed * 3 + 1, 210.0, 60.0) * (1.0 - close));
        CosyStand.gaze(c, CosyScene.HEAD, face[0], face[1] - 0.05, face[2], 1.0);
        CosyStand.gaze(c, CosyScene.HEAD, 0.6, 4.0, 1.3, (own ? 0.35 : 0.75) * ahead * up);
        // (the arm about the player's neck lies along their own head: it turns and tips no further than leaves room for it)
        c[CosyScene.HEAD + CosyScene.TURN] *= 1.0 - 0.15 * up;
        c[CosyScene.HEAD + CosyScene.NOD] = Math.min(c[CosyScene.HEAD + CosyScene.NOD], 36.0);
        c[CosyScene.HEAD + CosyScene.COCK] += up * (-7.0 - 13.0 * rest + 2.0 * breath);
        c[CosyScene.HEAD + CosyScene.NOD] += up * 2.0 * rest;
        c[CosyScene.SHUT] = Math.max(rest > 0.6 ? 1.0 : 0.0, near > 0.7 ? 1.0 : 0.0);
        c[CosyScene.BLUSH] = up * (0.45 + 0.45 * near + 0.1 * breath);

        // knees over the player's right arm, the shins hanging, swinging with the step
        double[] hip = new double[3];
        for (int side = 0; side < 2; side++) {
            double way = side == 0 ? -1.0 : 1.0;
            CosyScene.body(c, CosyScene.HEAD, way * 1.9, 12.0, 0.0, hip);
            double kick = 0.035 * Math.sin(time * 0.09 + side * 2.1 + seed) + amount * 0.05 * Math.sin(swing * 0.6662 + side * 1.4);
            double l = 6.0 / 16.0 * tall;
            int at = CosyStand.HERS + side * 6;
            CosyStand.leg(legs, at, 1.0, hip[0], hip[1], h - stands, 0.0, -1.0, 0.0);
            CosyStand.leg(legs, at, up, hip[0] + l * 1.68 + kick, hip[1] + 0.02 * way, hip[2] - l * 0.12 + 0.05 * side, -0.25, 0.0, 1.0);
        }

        // hands: hanging while they stand; then one about the player's neck, the other on their own belly
        rest(c, CosyScene.HEAD, CosyScene.RIGHT_HAND, CosyScene.LEFT_HAND, 0.0, 1.0);
        CosyStand.hand(c, CosyScene.RIGHT_HAND, up, CosyScene.ME, 0.4, 2.6, 3.7, -0.97, -0.10, -0.24); // (over the near shoulder, across the back)
        CosyStand.hand(c, CosyScene.LEFT_HAND, up, CosyScene.HEAD, 0.6, 8.6 - 0.8 * near, -3.4 + 0.1 * breath, 0.9, 0.3, 0.3); // (on their own belly)

        // the player's own arms, as the clip has them; to their own eyes as much further as the partner is
        rest(c, CosyScene.ME, CosyScene.MY_RIGHT, CosyScene.MY_LEFT, 0.0, -1.0);
        CosyStand.hand(c, CosyScene.MY_LEFT, up, LEFT_HOLD[0], LEFT_HOLD[1], LEFT_HOLD[2], -0.5, -0.2, -1.0);
        CosyStand.hand(c, CosyScene.MY_RIGHT, up, RIGHT_HOLD[0], RIGHT_HOLD[1], RIGHT_HOLD[2], 0.4, -0.2, -1.0);
        if (own) {
            for (int hand : new int[] {CosyScene.MY_LEFT, CosyScene.MY_RIGHT}) {
                c[hand] += 0.10 * up;
                c[hand + 1] += 0.13 * up;
                c[hand + 2] -= 0.06 * up;
            }
        }
        c[CosyScene.EYE] = face[0];
        c[CosyScene.EYE + 1] = face[1];
        c[CosyScene.EYE + 2] = face[2];
    }

    /** Where to the player's own eyes the near side of the one they hold is: how far ahead, how far under the eyes (blocks). */
    static final double EDGE = 0.40;
    static final double UNDER = 0.50;
    /** So far back under the eyes they come at most. */
    static final double CLOSEST = 0.70;

    /**
     * How much nearer the player's own eyes have the one they hold while they look {@code down} (degrees; the lens {@code half} as wide again up
     * and down): their own chest is not in their view, and the ground where it is would lie open between the two. As far as it takes for
     * the near side to be at the lower edge of the picture; nothing while they look ahead.
     */
    public static double nearer(double down, double half) {
        double low = Math.min(130.0, down + half);
        if (low <= 20.0) {
            return 0.0;
        }
        double seen = UNDER / Math.tan(Math.toRadians(low));
        return Math.max(0.0, Math.min(CLOSEST, EDGE - seen + 0.02));
    }

    /** How far they are up in the arms (0 to 1), {@code age} since they were picked up, {@code gone} since they are being set down. */
    public static double up(double age, double gone) {
        return CosyScene.smooth(age / UP) * (gone < 0.0 ? 1.0 : 1.0 - CosyScene.smooth(gone / DOWN));
    }

    /** Both hands hanging by the sides. */
    static void rest(double[] c, int body, int right, int left, double pr, double pu) {
        CosyStand.hand(c, right, 1.0, body, -6.0, 11.8, 0.0, pr, pu, 0.0);
        CosyStand.hand(c, left, 1.0, body, 6.0, 11.8, 0.0, pr, pu, 0.0);
    }

    private static double lerp(double a, double b, double k) {
        return a + (b - a) * k;
    }
}
