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
package com.hexhaki.piece.ito;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The Ito Ito no Mi's strings in 3D (pure), eye-centred (x, y, z from the eye), alpha blended, depth tested, never additive. A string is
 * never a thin pale line: it is a strand of light, a white-hot core under a pink-white halo under a soft pink glow, each a ribbon turned to
 * the eye and soft at its edges, its ends drawn to points. With Armament on every string is coated: a near-black core in a violet glow.
 * Here are the strand itself, the Birdcage, Sky Road and the stitches; ito/Silk draws the other moves, ito/Loom the Awakening.
 *
 * <p>No allocation per frame: every point goes through static scratch arrays (the render thread only).
 */
public final class ItoArt {
    private ItoArt() {
    }

    /** A string's core, halo and glow; coated (Armament on). */
    public static final int CORE = 0xFFFFFF;
    public static final int HALO = 0xFFE4F2;
    public static final int GLOW = 0xF59ACB;
    public static final int COAT_CORE = 0x1C0C28;
    public static final int COAT_HALO = 0x5E2E92;
    public static final int COAT_GLOW = 0x9A5BE0;
    /**
     * The Birdcage's radius {@code age} ticks into closing over {@code close} ticks: from {@code radius} to {@code shut}, slowly
     * at first, fastest in the middle, slowing as it shuts (the server cuts and pulls at it, every client draws it from the same numbers).
     */
    public static double closing(double radius, double shut, double age, double close) {
        double t = clamp(age / Math.max(1.0, close));
        return radius + (shut - radius) * t * t * (3.0 - 2.0 * t);
    }

    /** Let go, the Birdcage's strings spread down from its crown to the ground over this many ticks; its bars. */
    public static final double CAGE_SPREAD = 36;
    public static final int CAGE_BARS = 40;
    /** The thinner strings between the bars, as wide as this share of a bar. */
    public static final double CAGE_THIN = 0.45;

    // ------------------------------------------------------------------------------------------------------ the strand

    static final int MOST = 64;
    static final double[] PX = new double[MOST * 3];
    static final double[] SIDE = new double[MOST * 3];
    static final double[] FADE = new double[MOST];
    static int count;

    /** Starts a string's points. */
    static void begin() {
        count = 0;
    }

    /** One more point of the string, {@code fade} of its light there (0 to 1). */
    static void point(double x, double y, double z, double fade) {
        if (count >= MOST) {
            return;
        }
        PX[count * 3] = x;
        PX[count * 3 + 1] = y;
        PX[count * 3 + 2] = z;
        FADE[count] = fade;
        count++;
    }

    /**
     * The string through the points given since {@link #begin}: {@code width} its core's half width (blocks), {@code coat} coated,
     * {@code alpha} of it there. Three ribbons turned to the eye, each soft at its edges: the glow (3.2 times as wide), the halo (1.5
     * times), the core.
     */
    static void strand(FireMesh.Sink sink, double width, boolean coat, double alpha) {
        if (count < 2 || alpha < 0.01) {
            return;
        }
        sides();
        // the core is solid (as opaque at its edges as on its line) and never under about a pixel and a half wide however far it is: thinner,
        // it breaks up into specks; the halo a little wider, the glow soft and low under them. The three ribbons are never in one plane:
        // drawn through the same line they would fight in the depth test pixel by pixel, so each lies a hair nearer the eye than the one
        // under it. A string's last stretch narrows to a point (a ring, {@link #ring}, has no end and does not)
        double w = width * SLIM;
        // a strand may be drawn in another palette for a while (Overheat's red-hot strands, Goshikito's five colours)
        int[] t = coat || tint == null ? null : tint;
        // a hot strand glows harder (a red-hot string, never a pale wisp)
        layer(sink, w * 3.6, coat ? COAT_GLOW : t != null ? t[2] : GLOW, (t != null ? 0.3 : 0.14) * alpha, 0.0, 0.0, 0.0);
        layer(sink, w * 1.6, coat ? COAT_HALO : t != null ? t[1] : HALO, (t != null ? 0.7 : 0.45) * alpha, 0.0, 1.6, 0.002);
        layer(sink, w * 0.7, coat ? COAT_CORE : t != null ? t[0] : CORE, 1.0 * alpha, 1.0, 0.8, 0.004);
    }

    /** A thin string (the Birdcage's in-between ones): the halo and the solid core only, no wide glow under them. */
    static void thinStrand(FireMesh.Sink sink, double width, boolean coat, double alpha) {
        if (count < 2 || alpha < 0.01) {
            return;
        }
        sides();
        double w = width * SLIM;
        // in a palette while one is set; the Birdcage's strings set none
        int[] t = coat || tint == null ? null : tint;
        layer(sink, w * 1.6, coat ? COAT_HALO : t != null ? t[1] : HALO, (t != null ? 0.7 : 0.45) * alpha, 0.0, 1.6, 0.002);
        layer(sink, w * 0.7, coat ? COAT_CORE : t != null ? t[0] : CORE, 1.0 * alpha, 1.0, 0.8, 0.004);
    }

    /** The palette strands are drawn in while set ({core, halo, glow}; null: the string's own white and pink). */
    static int[] tint;
    static final int[] COOLING = {0xFF9A50, 0xD0401A, 0x7A1A10};

    /** How slim the strings are against the widths each move gives them; how much of a string's length its point takes. */
    static final double SLIM = 0.42;
    static final double POINT = 0.3;
    /** While a closed ring is drawn: no point at its end. */
    static boolean round;

    /** The string through the points given, closed on itself (a ring: no pointed end). */
    static void ring(FireMesh.Sink sink, double width, boolean coat, double alpha) {
        round = true;
        strand(sink, width, coat, alpha);
        round = false;
    }

    /**
     * How much of its width a string keeps at point {@code i} of {@link #count}: 1 along it, narrowing to 0 at its tip over {@link #POINT}
     * of its length and at its start over {@link #POINT_START}: both ends of every string are points.
     */
    static double taper(int i) {
        if (round || count < 2) {
            return 1.0;
        }
        double left = (count - 1 - i) / ((count - 1) * POINT);
        double from = i / ((count - 1) * POINT_START);
        return Math.min(1.0, Math.max(0.0, Math.min(left, from)));
    }

    /** How much of a string's length its starting point takes. */
    static final double POINT_START = 0.15;

    /** About the angle one pixel takes on a phone's screen (radians): a string's core is never thinner than a couple of these. */
    static final double PIXEL = 0.0016;

    /** Each point's side: square to the string and to the line of sight (a ribbon through the points faces the eye). */
    static void sides() {
        for (int i = 0; i < count; i++) {
            int a = Math.max(0, i - 1);
            int b = Math.min(count - 1, i + 1);
            double tx = PX[b * 3] - PX[a * 3];
            double ty = PX[b * 3 + 1] - PX[a * 3 + 1];
            double tz = PX[b * 3 + 2] - PX[a * 3 + 2];
            double vx = PX[i * 3];
            double vy = PX[i * 3 + 1];
            double vz = PX[i * 3 + 2];
            double sx = ty * vz - tz * vy;
            double sy = tz * vx - tx * vz;
            double sz = tx * vy - ty * vx;
            double l = Math.sqrt(sx * sx + sy * sy + sz * sz);
            if (l < 1.0E-9) {
                sx = 1;
                sy = 0;
                sz = 0;
                l = 1;
            }
            SIDE[i * 3] = sx / l;
            SIDE[i * 3 + 1] = sy / l;
            SIDE[i * 3 + 2] = sz / l;
        }
    }

    /** One ribbon of the strand: {@code half} wide each side, {@code rgb} at {@code alpha} on its line, {@code edge} of that at its edges. */
    static void layer(FireMesh.Sink sink, double half, int rgb, double alpha, double edge) {
        layer(sink, half, rgb, alpha, edge, 0.0, 0.0);
    }

    /**
     * As above, at least {@code pixels} pixels wide each side wherever it is (a line that never breaks into specks), drawn {@code lift}
     * of its distance nearer the eye (layers through one line never share a plane).
     */
    static void layer(FireMesh.Sink sink, double half, int rgb, double alpha, double edge, double pixels, double lift) {
        double k = 1.0 - lift;
        for (int i = 0; i + 1 < count; i++) {
            int a = i * 3;
            int b = (i + 1) * 3;
            int ca = FireMesh.argb(alpha * FADE[i], rgb);
            int cb = FireMesh.argb(alpha * FADE[i + 1], rgb);
            int ea = FireMesh.argb(alpha * FADE[i] * edge, rgb);
            int eb = FireMesh.argb(alpha * FADE[i + 1] * edge, rgb);
            // right by the eye (one's own strings in first person) a string thins, never a band across the view
            double da = Math.sqrt(PX[a] * PX[a] + PX[a + 1] * PX[a + 1] + PX[a + 2] * PX[a + 2]);
            double db = Math.sqrt(PX[b] * PX[b] + PX[b + 1] * PX[b + 1] + PX[b + 2] * PX[b + 2]);
            double ha = Math.max(half * near(PX[a], PX[a + 1], PX[a + 2], within), da * PIXEL * pixels) * taper(i);
            double hb = Math.max(half * near(PX[b], PX[b + 1], PX[b + 2], within), db * PIXEL * pixels) * taper(i + 1);
            for (int side = -1; side <= 1; side += 2) {
                double ox = SIDE[a] * ha * side;
                double oy = SIDE[a + 1] * ha * side;
                double oz = SIDE[a + 2] * ha * side;
                double qx = SIDE[b] * hb * side;
                double qy = SIDE[b + 1] * hb * side;
                double qz = SIDE[b + 2] * hb * side;
                FireMesh.quad(sink, PX[a] * k, PX[a + 1] * k, PX[a + 2] * k, ca, PX[b] * k, PX[b + 1] * k, PX[b + 2] * k, cb, (PX[b] + qx) * k,
                    (PX[b + 1] + qy) * k, (PX[b + 2] + qz) * k, eb, (PX[a] + ox) * k, (PX[a + 1] + oy) * k, (PX[a + 2] + oz) * k, ea);
            }
        }
    }

    /** Within this far of the eye a string thins (a fifth of its width at the eye); a move's wide strings from further off (ito/Silk sets it). */
    static final double NEAR = 1.5;
    static double within = NEAR;

    /** How much of its width a string keeps at (x, y, z) from the eye. */
    static double near(double x, double y, double z, double within) {
        return Math.max(0.2, Math.min(1.0, Math.sqrt(x * x + y * y + z * z) / within));
    }

    /** A straight string from A to B in {@code pieces} pieces, its light fading from {@code fa} to {@code fb}. */
    public static void line(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double width, boolean coat,
                            double alpha, double fa, double fb, int pieces) {
        // enough pieces for its two points to narrow smoothly to nothing with a body between them
        pieces = Math.max(pieces, 6);
        begin();
        for (int k = 0; k <= pieces; k++) {
            double t = k / (double) pieces;
            point(ax + (bx - ax) * t, ay + (by - ay) * t, az + (bz - az) * t, fa + (fb - fa) * t);
        }
        strand(sink, width, coat, alpha);
    }

    static double ease(double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        return 1.0 - (1.0 - t) * (1.0 - t);
    }

    static double clamp(double t) {
        return Math.max(0.0, Math.min(1.0, t));
    }

    /**
     * The Birdcage: its middle on the ground (x, y, z), {@code radius} now: {@link #CAGE_BARS} strings from its crown down to the ground
     * all round, come down from the crown as far as {@code spread} (0 to 1: let go they spread from the crown the stream reached
     * down to the ground), a ring of light round its middle; {@code tension} (0 to 1) while it closes: the strings pulled taut, brighter
     * and thicker, quivering; {@code alpha} of it there.
     *
     * <p>Each string runs on round the whole sphere (under its middle too), so wherever the ground falls away the strings go on down into it
     * (the world hides the buried part: depth-tested), never leaving a gap; and a thinner string runs between every two (CAGE_THIN of the
     * width, a little fainter), so that the cage reads as solid.
     */
    public static void cage(FireMesh.Sink sink, double x, double y, double z, double radius, double spread, double tension, double alpha,
                            boolean coat) {
        double dist = Math.sqrt(x * x + y * y + z * z);
        // fewer pieces a bar when the cage is small on the screen; the half under its middle (mostly in the ground) coarser
        boolean far = dist - radius > 60;
        int upper = far ? 5 : 7;
        int lower = 2;
        int thinPieces = far ? 3 : 4;
        double width = (0.08 + radius * 0.003) * (1.0 + 0.6 * tension);
        // down from the crown (elevation 90 degrees) as far as it has spread: to the bottom of the sphere (-90) when it is all down
        double low = Math.PI / 2 - Math.PI * clamp(spread);
        for (int k = 0; k < CAGE_BARS * 2; k++) {
            boolean thin = k % 2 == 1;
            double a = Math.PI * k / CAGE_BARS + 0.05;
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            double quiver = tension * 0.012 * radius * Math.sin(k * 2.3 + tension * 40.0);
            // a bar: the crown to the middle in its upper pieces, on down to the bottom in its lower ones (its pointed end in the ground);
            // a thin string: the dome only (the half above the ground, where it shows)
            int up = thin ? thinPieces : upper;
            int down = thin ? 0 : lower;
            begin();
            for (int j = 0; j <= up + down; j++) {
                double f = j <= up ? 0.5 * j / up : 0.5 + 0.5 * (j - up) / (double) down;
                double e = Math.max(low, Math.PI / 2 - Math.PI * f);
                double rr = radius * Math.cos(e) + quiver * Math.sin(Math.PI * f);
                point(x + ca * rr, y + radius * Math.sin(e), z + sa * rr, 0.75 + 0.25 * Math.sin(e) + 0.25 * tension);
                if (e <= low) {
                    break;
                }
            }
            if (thin) {
                thinStrand(sink, width * CAGE_THIN, coat, alpha * 0.8);
            } else {
                strand(sink, width, coat, alpha);
            }
        }
        // two rings round it: round its middle, and a third of the way up
        for (int ring = 0; ring < 2; ring++) {
            double e = ring == 0 ? 0.02 : 0.6;
            if (e < low) {
                continue;
            }
            double rr = radius * Math.cos(e);
            begin();
            for (int k = 0; k <= CAGE_BARS; k++) {
                double a = 2 * Math.PI * k / CAGE_BARS + 0.05;
                point(x + Math.cos(a) * rr, y + radius * Math.sin(e), z + Math.sin(a) * rr, ring == 0 ? 1.0 : 0.7);
            }
            if (ring == 0) {
                ring(sink, width * 1.4, coat, alpha);
            } else {
                round = true; // (the upper ring light, a ring: no pointed ends)
                thinStrand(sink, width * 0.9, coat, alpha);
                round = false;
            }
        }
        if (spread < 1.0) {
            // the crown the stream reached, still glowing as the strings spread from it
            FireMesh.shell(sink, x, y + radius, z, 1.0 + radius * 0.03, coat ? COAT_GLOW : GLOW, 0.4 * alpha * (1.0 - spread), 0.0);
        }
    }

    /**
     * Sky Road: one string, thin and half clear, from the hand (ax, ay, az) up to (bx, by, bz) (its anchor, or as far as it has been
     * thrown), fading toward the sky; {@code taut} (0 to 1) brightens it as it tightens, a tiny flash at the hand and, once {@code caught},
     * where it holds in the sky.
     */
    public static void sky(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double alpha, double taut,
                           boolean caught, boolean coat) {
        if (alpha < 0.01) {
            return;
        }
        line(sink, ax, ay, az, bx, by, bz, 0.022 + 0.01 * taut, coat, Math.min(1.0, alpha), 0.9, 0.2, 10);
        if (taut > 0.01) {
            FireMesh.shell(sink, ax, ay, az, 0.12 + 0.08 * taut, coat ? COAT_HALO : CORE, 0.7 * taut, 0.2);
            if (caught) {
                FireMesh.shell(sink, bx, by, bz, 0.35 + 0.25 * taut, coat ? COAT_GLOW : GLOW, 0.5 * taut, 0.0);
                FireMesh.shell(sink, bx, by, bz, 0.12, coat ? COAT_HALO : CORE, 0.9 * taut, 0.3);
            }
        }
    }

    /** How long a climbing step of string shows (ticks), how wide it is. */
    public static final double TREAD_LIFE = 18.0;
    public static final double TREAD_WIDTH = 1.5;
    /** A step's string as thin as a taut Sky Road string (ItoArt.sky: 0.022 + 0.01). */
    public static final double TREAD_STRING = 0.032;

    /**
     * A step of string (one string) under a climbing foot at (x, y, z), across the
     * way {@code yaw} faces (degrees, the game's): shot out from the middle to both sides in 2 ticks with a flash where the foot comes down,
     * giving under the foot (a sag at 3 to 6 ticks), then fading by {@link #TREAD_LIFE}. Pointed at both ends as every string.
     */
    public static void tread(FireMesh.Sink sink, double x, double y, double z, double yaw, double age, boolean coat) {
        if (age < 0 || age > TREAD_LIFE) {
            return;
        }
        double r = Math.toRadians(yaw);
        // across the way it faces: the step's string runs side to side
        double cx = Math.cos(r);
        double cz = Math.sin(r);
        double out = TREAD_WIDTH * 0.5 * ease(age / 2.0);
        double sag = 0.08 * Math.sin(Math.PI * clamp((age - 2.0) / 5.0));
        double fade = 1.0 - clamp((age - 9.0) / (TREAD_LIFE - 9.0));
        // one string under the foot, as thin as Sky Road's other strings, and only a tiny flash where the foot comes down
        begin();
        for (int k = 0; k <= 6; k++) {
            double t = k / 6.0 * 2.0 - 1.0;
            point(x + cx * out * t, y - sag * (1.0 - t * t), z + cz * out * t, 1.0);
        }
        strand(sink, TREAD_STRING, coat, fade);
        if (age < 4.0) {
            double f = 1.0 - age / 4.0;
            FireMesh.shell(sink, x, y, z, 0.12 + 0.06 * (1.0 - f), coat ? COAT_HALO : CORE, 0.6 * f, 0.2);
        }
    }

    /**
     * Sky Road's faint streak behind the feet: through the feet's last places {@code feet} (world: x, y, z each, the newest first),
     * {@code count} of them, less of it the slower ({@code speed} 0 to 1), fading toward its tail.
     */
    public static void streak(FireMesh.Sink sink, double[] feet, int count, double cx, double cy, double cz, double speed, boolean coat) {
        begin();
        for (int i = 0; i < count; i++) {
            point(feet[i * 3] - cx, feet[i * 3 + 1] - cy, feet[i * 3 + 2] - cz, 1.0 - (double) i / count);
        }
        strand(sink, 0.035, coat, 0.35 * speed);
    }

    /**
     * Self-Surgery: strings stitching the body whose middle is (x, y, z), {@code height} tall: crossed stitches of light over it,
     * pulling tight, gone by {@code life}.
     */
    public static void stitch(FireMesh.Sink sink, double x, double y, double z, double height, double age, double life, int seed) {
        if (age < 0 || age > life) {
            return;
        }
        double t = age / life;
        double fade = Math.min(1.0, age / 4.0) * (1.0 - t * t);
        for (int i = 0; i < 8; i++) {
            double a = FireMesh.rand(seed, i) * 2 * Math.PI;
            double h = (FireMesh.rand(seed, i + 20) - 0.5) * height * 0.8;
            double cx = x + Math.cos(a) * 0.36;
            double cz = z + Math.sin(a) * 0.36;
            double cy = y + h;
            double tx = -Math.sin(a) * 0.14;
            double tz = Math.cos(a) * 0.14;
            double pull = 1.0 - 0.3 * ease(age / 10.0);
            line(sink, cx - tx * pull, cy - 0.14 * pull, cz - tz * pull, cx + tx * pull, cy + 0.14 * pull, cz + tz * pull, 0.026, false, fade, 1.0, 1.0,
                1);
            line(sink, cx - tx * pull, cy + 0.14 * pull, cz - tz * pull, cx + tx * pull, cy - 0.14 * pull, cz + tz * pull, 0.026, false, fade, 1.0, 1.0,
                1);
        }
    }
}
