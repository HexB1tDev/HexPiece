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
package com.hexhaki.piece.phoenix;

/**
 * Majestic Kick's cutscene, beat by beat (pure: server/PhoenixMoves runs it, client/phoenix/PhoenixFx and PhoenixFlight show it, {@code
 * PhoenixTests} and the preview read it), the same beats in the half form and as the full phoenix. The wings flare and the flight stops
 * dead ({@link #LIGHT}); the leg is drawn up and catches fire ({@link #RISE}); one beat of the wings carries the kicker high over the
 * target ({@link #APEX}), where it hangs a moment, the half form turning over in the air; it falls on the target along one straight line,
 * the burning foot first ({@link #DIVE}); the foot meets the body ({@link #CONTACT}) and everything stops; then the blow goes through
 * ({@link #HIT}), the target is thrown and the kicker springs back off it, and hangs on its wings as the camera comes home ({@link #HOME},
 * {@link #OVER}).
 *
 * <p>The scene's frame: the origin is the middle of the target, {@code along} the flat way from the kicker to it, {@code up} the world's,
 * {@code right} the kicker's right. Lengths in blocks, times in ticks.
 */
public final class KickScene {
    private KickScene() {
    }

    public static final int LIGHT = 10;
    public static final int RISE = 34;
    public static final int APEX = 46;
    public static final int DIVE = 58;
    public static final int CONTACT = 66;
    public static final int HIT = 70;
    /** The kicker is back on its wings, clear of the target. */
    public static final int CLEAR = 86;
    public static final int HOME = 96;
    public static final int OVER = 108;

    /** The angle the fall makes with the ground (degrees) and how long its line is (half form, full phoenix). */
    public static final double FALL = 32.0;
    public static final double LINE = 10.0;
    public static final double LINE_FULL = 15.0;
    /** How the kicker lies as its foot leads: the half form leaned back until it is one line with the fall, the bird reared back. */
    public static final double SPEAR = FALL - 90.0;
    public static final double REARED = 38.0;
    /** Where the half form's leading foot is off its feet's own place as it lies so (ahead, up). */
    public static final double[] FOOT = {0.75, 0.42};
    /** How big the kicker is to the camera (a man 1). */
    public static final double SIZE_FULL = 2.5;

    static double smooth(double x) {
        double u = Math.max(0.0, Math.min(1.0, x));
        return u * u * (3.0 - 2.0 * u);
    }

    /** {@code keys} ({tick, value}, in order) at {@code t}, eased from each to the next; the first and the last held beyond them. */
    static double keyed(double[][] keys, double t) {
        if (t <= keys[0][0]) {
            return keys[0][1];
        }
        for (int i = 1; i < keys.length; i++) {
            if (t <= keys[i][0]) {
                return keys[i - 1][1] + (keys[i][1] - keys[i - 1][1]) * smooth((t - keys[i - 1][0]) / (keys[i][0] - keys[i - 1][0]));
            }
        }
        return keys[keys.length - 1][1];
    }

    public static double size(boolean full) {
        return full ? SIZE_FULL : 1.0;
    }

    // -------------------------------------------------------------------------------------------------- where the kicker is

    public static double line(boolean full) {
        return full ? LINE_FULL : LINE;
    }

    /**
     * Where the kicker's feet are as its foot meets the target, {@code half} wide from its middle and {@code tall} high: {along, up}.
     * {@code toe}: the foot off them then (ahead, up), {@link #FOOT} or the bird's talon (PhoenixRig.talonAt). Never lower than the
     * target's own feet, where the ground would stop it: {@link #sunk} makes up the rest.
     */
    public static double[] stop(double half, double tall, double[] toe) {
        return new double[] {-half - toe[0], Math.max(-toe[1], -tall * 0.5)};
    }

    /** How far under its feet's place the full phoenix is drawn (blocks), so that its talon, not its breast, is what meets the target. */
    public static double sunk(double t, double tall, double[] toe) {
        double most = Math.max(0.0, toe[1] - tall * 0.5);
        return most * fall(t) * (1.0 - smooth((t - HIT) / 12.0));
    }

    /** Where it falls from, {along, up}: {@code line} blocks back up the fall's own line from {@code stop}. */
    public static double[] apex(double line, double[] stop) {
        double a = Math.toRadians(FALL);
        return new double[] {stop[0] - Math.cos(a) * line, stop[1] + Math.sin(a) * line};
    }

    /** How far it has risen from where it was cast to the apex (0 to 1), and fallen from there onto the target (0 to 1). */
    public static double rise(double t) {
        double u = Math.max(0.0, Math.min(1.0, (t - RISE) / (APEX - RISE)));
        return 1.0 - (1.0 - u) * (1.0 - u) * (1.0 - u);
    }

    public static double fall(double t) {
        double u = Math.max(0.0, Math.min(1.0, (t - DIVE) / (CONTACT - DIVE)));
        return u * (0.35 + 0.65 * u);
    }

    /** How far it has sprung back off the target (0 to 1). */
    public static double spring(double t) {
        double u = Math.max(0.0, Math.min(1.0, (t - HIT) / (CLEAR - HIT)));
        return 1.0 - (1.0 - u) * (1.0 - u) * (1.0 - u);
    }

    /**
     * The kicker's feet {@code t} ticks in, from {@code from} where it was cast, for a fall of {@code line} blocks onto {@code stop}; each
     * {along, up}, the result into {@code out}.
     */
    public static void path(boolean full, double t, double[] from, double[] stop, double line, double[] out) {
        double[] apex = apex(line, stop);
        double r = rise(t);
        double f = fall(t);
        double b = spring(t);
        double s = size(full);
        // drawn up a little further as it hangs there, and let go
        double hang = 0.35 * s * Math.sin(Math.PI * Math.max(0.0, Math.min(1.0, (t - APEX) / (DIVE - APEX))));
        double a = from[0] + (apex[0] - from[0]) * r;
        double u = from[1] + (apex[1] - from[1]) * r + hang;
        out[0] = a + (stop[0] - a) * f - 2.6 * s * b;
        out[1] = u + (stop[1] - u) * f + 1.7 * s * b;
    }

    // -------------------------------------------------------------------------------------------------- how it holds itself

    /**
     * The half form's whole body leaned forward (degrees, + head first): thrown back as it stops; turned right over at the apex into the
     * fall, feet first; and back over the other way as it springs off.
     */
    private static final double[][] LEAN = {{0, 0}, {5, -20}, {LIGHT + 4, -7}, {RISE - 3, -9}, {RISE + 4, 17}, {APEX, 6}, {DIVE - 1, 360 + SPEAR},
        {HIT, 360 + SPEAR}, {HIT + 13, -12}, {CLEAR + 2, 3}, {HOME, 0}};
    /** The full phoenix's nose (degrees, + up): reared back as it stops, higher to rise, and back again to put its talons first. */
    private static final double[][] TILT = {{0, 0}, {6, 27}, {LIGHT + 6, 13}, {RISE - 2, 15}, {RISE + 5, 33}, {APEX + 2, 18}, {DIVE, REARED},
        {HIT, REARED}, {HIT + 8, 44}, {CLEAR + 2, 8}, {HOME, 0}};

    public static double lean(double t) {
        return keyed(LEAN, t);
    }

    public static double tilt(double t) {
        return keyed(TILT, t);
    }

    /** The bird's talon clip (seconds into it): the leg coiled as it lights, held so, thrown out through the fall, let go after the blow. */
    private static final double[][] TALON = {{LIGHT - 5, 0.0}, {LIGHT + 12, 0.28}, {DIVE - 3, 0.28}, {CONTACT, PhoenixRig.TALON_BLOW}, {HIT, PhoenixRig.TALON_BLOW},
        {HIT + 11, 1.4}};
    private static final double[][] TALON_SHARE = {{LIGHT - 5, 0}, {LIGHT + 6, 1}, {HIT + 5, 1}, {HIT + 14, 0}};
    /** The beat of its wings laid over that (seconds into it, and its share): one to stop, one to rise, held high, one to spring back. */
    private static final double[][] BEAT = {{0, 0.1}, {LIGHT, 0.95}, {LIGHT + 1, 0.0}, {RISE - 8, 0.0}, {RISE, 0.3}, {APEX - 2, 1.05}, {APEX + 4, 0.3}, {DIVE - 2, 0.3},
        {HIT, 0.3}, {HIT + 14, 1.15}, {CLEAR + 4, 1.4}};
    private static final double[][] BEAT_SHARE = {{0, 0}, {3, 1}, {LIGHT - 2, 1}, {LIGHT + 4, 0}, {RISE - 6, 0}, {RISE - 1, 1}, {DIVE - 2, 1}, {DIVE + 3, 0}, {HIT, 0},
        {HIT + 3, 1}, {CLEAR - 2, 1}, {CLEAR + 5, 0}};

    public static double talon(double t) {
        return keyed(TALON, t);
    }

    public static double talonShare(double t) {
        return keyed(TALON_SHARE, t);
    }

    public static double beat(double t) {
        return keyed(BEAT, t);
    }

    public static double beatShare(double t) {
        return keyed(BEAT_SHARE, t);
    }

    /** How hard the leg burns (0 to 1): caught as it is drawn up, hardest through the fall, out once the blow is through. */
    public static double fire(double t) {
        return (0.8 * smooth((t - LIGHT + 2.0) / 13.0) + 0.2 * smooth((t - DIVE + 3.0) / 5.0)) * (1.0 - smooth((t - HIT - 6.0) / 12.0));
    }

    // -------------------------------------------------------------------------------------------------- the camera

    /** The tick each shot starts on. */
    public static final int[] CUTS = {0, LIGHT, RISE, APEX - 1, DIVE, CONTACT, HIT, HOME};

    /**
     * The camera's place and what it looks at, {@code t} ticks in ({right, up, along} of the target's middle), for a target {@code half}
     * wide from its middle and {@code tall} high; {@code at}: the kicker's feet now ({@link #path}).
     */
    public static void camera(boolean full, double t, double half, double tall, double[] at, double[] cam, double[] aim) {
        double s = size(full);
        double chest = full ? 1.75 : 1.15;
        double girth = Math.max(0.0, half - 0.3) + Math.max(0.0, tall - 1.8) * 0.5;
        double ka = at[0];
        double ku = at[1];
        if (t < LIGHT) {
            // thrown back on its wings, from ahead of it and below
            double k = t / LIGHT;
            double d = (4.3 - 0.7 * smooth(k)) * s;
            polar(cam, 34.0 + 8.0 * k, d, ku + (0.3 + 0.12 * k) * s, ka);
            set(aim, 0.0, ku + chest + 0.05 * s, ka);
        } else if (t < RISE) {
            // close round the leg as it burns, then up to the face
            double k = (t - LIGHT) / (RISE - LIGHT);
            double up = smooth((k - 0.62) / 0.38);
            double leg = full ? 0.75 : 0.78;
            polar(cam, 47.0 - 29.0 * smooth(k), (2.75 - 0.75 * k + 0.45 * up) * s, ku + leg + (0.3 - 0.35 * k) * s + (chest - leg) * 0.7 * up, ka + 0.2 * s);
            set(aim, 0.0, ku + leg + (full ? 2.0 : 0.72) * up, ka + (0.32 + (full ? 0.5 : -0.2) * up) * s);
        } else if (t < APEX - 1) {
            // from the ground behind the target, up past it, as the kicker climbs
            double k = (t - RISE) / (APEX - 1.0 - RISE);
            set(cam, 1.1 + 0.4 * s + girth, -0.45 - 0.1 * k, 2.6 + girth * 1.6 + 0.8 * s - 0.4 * k);
            set(aim, 0.0, ku + chest, ka);
        } else if (t < DIVE) {
            // beside it at the top, turning with it
            double k = (t - APEX + 1.0) / (DIVE - APEX + 1.0);
            polar(cam, -12.0 - 26.0 * smooth(k), (4.5 - 0.6 * smooth(k)) * s, ku + chest - (1.15 - 0.4 * k) * s, ka);
            set(aim, 0.0, ku + chest * 0.95, ka);
        } else if (t < CONTACT) {
            // behind it down the line of the fall, the target rushing up
            double k = (t - DIVE) / (CONTACT - DIVE);
            double a = Math.toRadians(FALL);
            double back = (4.4 - 0.9 * k) * s;
            set(cam, (2.3 + 0.3 * k) * s, ku + chest * 0.7 + Math.sin(a) * back + 0.55 * s, ka - Math.cos(a) * back);
            set(aim, 0.0, (ku + chest * 0.5) * 0.45 * (1.0 - k), ka * 0.45 * (1.0 - k));
        } else if (t < HIT) {
            // the foot on the body: everything still, the camera creeping in
            double k = (t - CONTACT) / (HIT - CONTACT);
            polar(cam, full ? -56.0 : -100.0, (4.3 - 0.35 * k) * (0.55 + 0.45 * s) + girth, 0.1 * s, -half - 0.35 * s);
            set(aim, 0.0, 0.3 * s, -half - 0.45 * s);
        } else if (t < HOME) {
            // the blow comes through at the camera, and the kicker rises behind it
            double k = (t - HIT) / (HOME - HIT);
            double turn = smooth((t - HIT - 5.0) / 15.0);
            polar(cam, -50.0 + 6.0 * k, (7.4 - 1.0 * k) * (0.5 + 0.5 * s) + girth, 0.2 + 0.5 * s * k, 0.0);
            set(aim, 0.0, 0.15 * s + (ku + chest - 0.15 * s) * turn, ka * turn);
        } else {
            // behind it, where the player's own camera is taken up again
            set(cam, 1.1 * s, ku + chest + 1.4 * s, ka - 5.6 * s);
            set(aim, 0.0, ku + chest + 0.2 * s, ka + 4.0 * s);
        }
    }

    /** {@code out} at {@code far} from (0, {@code up}, {@code along}), {@code turn} degrees round to the right from straight ahead of the kicker. */
    private static void polar(double[] out, double turn, double far, double up, double along) {
        double a = Math.toRadians(turn);
        set(out, Math.sin(a) * far, up, along + Math.cos(a) * far);
    }

    private static void set(double[] out, double right, double up, double along) {
        out[0] = right;
        out[1] = up;
        out[2] = along;
    }

    /** How far the camera has come home to the player's own (0 to 1). */
    public static double home(double t) {
        return smooth((t - HOME) / (OVER - HOME));
    }

    /** The view's width over the player's own (degrees): drawn in on the leg, wide through the fall and at the blow. */
    public static double fov(double t) {
        if (t < LIGHT || t >= OVER) {
            return 0.0;
        }
        if (t < RISE) {
            return -8.0 - 6.0 * smooth((t - LIGHT) / (RISE - LIGHT));
        }
        if (t < APEX - 1) {
            return 6.0;
        }
        if (t < DIVE) {
            return -4.0;
        }
        if (t < CONTACT) {
            return 8.0 + 16.0 * smooth((t - DIVE) / (CONTACT - DIVE));
        }
        if (t < HIT) {
            return -10.0;
        }
        return 18.0 * Math.exp(-(t - HIT) / 5.0) * (1.0 - home(t));
    }

    /** How hard the view is shaken (0 to about 1). */
    public static double shaken(double t) {
        double fall = t >= DIVE && t < CONTACT ? 0.16 * (t - DIVE) / (CONTACT - DIVE) : 0.0;
        return Math.max(fall, Math.max(struck(t - CONTACT, 0.35, 1.6), struck(t - HIT, 1.0, 5.0)));
    }

    private static double struck(double since, double hard, double fade) {
        return since < 0.0 ? 0.0 : hard * Math.exp(-since / fade);
    }

    /** How far the black bars of the picture have come in (0 to 1). */
    public static double bars(double t) {
        return smooth(t / 5.0) * (1.0 - smooth((t - HOME) / (OVER - HOME - 2.0)));
    }

    /** The picture white for an instant as the blow goes through (0 to 1). */
    public static double white(double t) {
        return t < HIT || t > HIT + 5.0 ? 0.0 : 0.55 * (1.0 - smooth((t - HIT) / 5.0));
    }
}
