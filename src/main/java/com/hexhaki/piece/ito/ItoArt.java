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
 * Here are the strand itself, the Birdcage, the Haki Awakening's tentacles, Sky Road and the stitches; ito/Silk draws the other moves.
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
        // in a palette while one is set (the tentacle's strands wound round it); the Birdcage's set none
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

    // ------------------------------------------------------------------------------------------------------ M with Haki: the tentacles

    /**
     * A massive tentacle of string from its root (rx, ry, rz: the ground, or the top of a tree's trunk) to its tip (tx, ty, tz): a thick tube
     * of string banded by how square it faces the eye, {@link #TENTACLE_ROOT} round where it bursts out (flaring into the ground or round
     * the trunk) narrowing to {@link #TENTACLE_NECK}, made of {@link #TENTACLE_PLIES} thick plies twisted round each other as a rope's
     * strands are; it rises
     * straight out of its root, arches over and comes down onto the tip, writhing slowly; its last {@link #TENTACLE_COAT_FROM} onward
     * Haki-black (rim-lit violet), ending in a flat black spear head driven {@link #TENTACLE_PIERCE} through the body, in a violet glow.
     * {@code age} writhes it and turns its strands; {@code seed} its own.
     */
    public static void tentacle(FireMesh.Sink sink, double rx, double ry, double rz, double tx, double ty, double tz, double age, boolean tree,
                                int seed) {
        double dx = tx - rx;
        double dy = ty - ry;
        double dz = tz - rz;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.3) {
            return;
        }
        // the way it leans over, flat (root to tip), and the square to it across (the arch's plane is up and along)
        double hl = Math.hypot(dx, dz);
        double hx = hl > 1.0E-4 ? dx / hl : 1.0;
        double hz = hl > 1.0E-4 ? dz / hl : 0.0;
        double px = -hz;
        double pz = hx;
        // a cubic spine: up out of the root leaning back and aside (a cobra before it strikes: never back over the user, who may stand
        // behind the root), arching over, down onto the tip from above and behind it
        double aside = (seed & 1) == 0 ? 1.0 : -1.0;
        double c1x = rx - hx * len * 0.1 + px * aside * len * 0.2;
        double c1y = ry + len * 0.6;
        double c1z = rz - hz * len * 0.1 + pz * aside * len * 0.2;
        double back = 0.3 * hl + 0.22 * len;
        double c2x = tx - hx * back;
        double c2y = ty + len * 0.32;
        double c2z = tz - hz * back;
        double phase = age * 0.3 + FireMesh.rand(seed, 3) * 6.0;
        // out of the ground its foot starts under it (the world hides that part): it bursts out, its flare cut by the ground
        double sunk = tree ? 0.2 : TENTACLE_SUNK;
        double fy = ry - sunk;
        double writhe = Math.min(1.4, 0.09 * len);
        int n = TENTACLE_PIECES;
        for (int j = 0; j <= n; j++) {
            double s = j / (double) n;
            double u = 1.0 - s;
            double b0 = u * u * u;
            double b1 = 3 * u * u * s;
            double b2 = 3 * u * s * s;
            double b3 = s * s * s;
            // it writhes across its arch (never at its root or its tip: the body is held there)
            double w = writhe * Math.sin(Math.PI * s) * Math.sin(phase + s * 4.0);
            TS[j * 3] = b0 * rx + b1 * c1x + b2 * c2x + b3 * tx + px * w;
            TS[j * 3 + 1] = b0 * fy + b1 * c1y + b2 * c2y + b3 * ty + 0.3 * w * Math.cos(phase * 0.7 + s * 3.0);
            TS[j * 3 + 2] = b0 * rz + b1 * c1z + b2 * c2z + b3 * tz + pz * w;
        }
        // each station's way and two axes across it (the arch's square, so the tube never twists as it bends over)
        for (int j = 0; j <= n; j++) {
            int a = Math.max(0, j - 1);
            int b = Math.min(n, j + 1);
            frame(j, TS[b * 3] - TS[a * 3], TS[b * 3 + 1] - TS[a * 3 + 1], TS[b * 3 + 2] - TS[a * 3 + 2], px, pz);
        }
        // out of a tree it is the trunk's own top turned to string (as wide as the trunk, no flare); out of the ground it bursts, flared
        double r0 = tree ? TENTACLE_TRUNK : TENTACLE_ROOT;
        double flare = tree ? 0.0 : TENTACLE_FLARE;
        int coat = (int) Math.round(n * TENTACLE_COAT_FROM);
        for (int j = 0; j <= n; j++) {
            TR[j] = radius(j / (double) n, r0, flare);
        }
        // its soft pink glow round it, then the white body, then the black (its rings shared where they meet)
        glow(sink, 0, coat, GLOW, 0.2);
        glow(sink, coat, n, COAT_GLOW, 0.3);
        for (int p = 0; p < TENTACLE_PLIES; p++) {
            ply(sink, 0, Math.min(n, coat + 1), p, seed);
        }
        tube(sink, coat, n, TENTACLE_COAT_BANDS, age, seed);
        // where it bursts out: cords of string splaying from its foot over the ground and into it, or wound down the trunk
        for (int k = 0; k < TENTACLE_ROOTS; k++) {
            double a = 2 * Math.PI * (k + 0.5 * FireMesh.rand(seed, 20 + k)) / TENTACLE_ROOTS;
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            cordBegin();
            for (int j = 0; j <= 4; j++) {
                double f = j / 4.0;
                if (tree) {
                    // down the trunk, winding half round it
                    double b = a + f * Math.PI;
                    double rr = 0.5;
                    cordPoint(rx + Math.cos(b) * rr, ry - 0.1 - f * 3.4, rz + Math.sin(b) * rr, Math.cos(b), 0.0, Math.sin(b), 0.13 * (1.0 - 0.6 * f));
                } else {
                    double rr = r0 * (0.8 + flare) + r0 * 2.2 * f;
                    cordPoint(rx + ca * rr, ry + 0.06 - 0.3 * f * f, rz + sa * rr, 0.0, 1.0, 0.0, 0.2 * (1.0 - 0.75 * f));
                }
            }
            cord(sink, TENTACLE_BANDS, 5);
        }
        spear(sink, n, age);
    }

    /** The tentacle's thickness: round where it bursts out (at s 0), its neck at the black, flaring into its root. */
    static double radius(double s, double r0, double flareBy) {
        double r = TENTACLE_NECK + (r0 - TENTACLE_NECK) * Math.pow(Math.max(0.0, 1.0 - s / TENTACLE_COAT_FROM), 0.85);
        if (s > TENTACLE_COAT_FROM) {
            r = TENTACLE_NECK * (1.0 - 0.35 * (s - TENTACLE_COAT_FROM) / (1.0 - TENTACLE_COAT_FROM));
        }
        double flare = Math.max(0.0, 1.0 - s / 0.09);
        return r * (1.0 + flareBy * flare * flare);
    }

    /** Station {@code j}'s frame into TF: its way, then two unit axes square to it (the first along the arch's square px, pz). */
    static void frame(int j, double wx, double wy, double wz, double px, double pz) {
        double wl = Math.max(1.0E-9, Math.sqrt(wx * wx + wy * wy + wz * wz));
        wx /= wl;
        wy /= wl;
        wz /= wl;
        double d = px * wx + pz * wz;
        double sx = px - d * wx;
        double sy = -d * wy;
        double sz = pz - d * wz;
        double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (sl < 1.0E-6) {
            sx = 1;
            sy = 0;
            sz = 0;
            sl = 1;
        }
        sx /= sl;
        sy /= sl;
        sz /= sl;
        int o = j * 9;
        TF[o] = wx;
        TF[o + 1] = wy;
        TF[o + 2] = wz;
        TF[o + 3] = sx;
        TF[o + 4] = sy;
        TF[o + 5] = sz;
        TF[o + 6] = wy * sz - wz * sy;
        TF[o + 7] = wz * sx - wx * sz;
        TF[o + 8] = wx * sy - wy * sx;
    }

    /**
     * The tube through stations {@code from} to {@code to}: {@link #TENTACLE_AROUND} sides, opaque, each vertex in {@code bands} (its
     * heart to its rim) by how square it faces the eye, its three plies twisting round it (a ply's middle a band lighter, its grooves a
     * band darker) as a rope of wound string is.
     */
    static void tube(FireMesh.Sink sink, int from, int to, int[] bands, double age, int seed) {
        int around = TENTACLE_AROUND;
        double twist = FireMesh.rand(seed, 5) * 6.0;
        for (int j = from; j <= to; j++) {
            double s = j / (double) TENTACLE_PIECES;
            int o = j * 9;
            for (int i = 0; i <= around; i++) {
                double a = 2 * Math.PI * i / around;
                double ox = TF[o + 3] * Math.cos(a) + TF[o + 6] * Math.sin(a);
                double oy = TF[o + 4] * Math.cos(a) + TF[o + 7] * Math.sin(a);
                double oz = TF[o + 5] * Math.cos(a) + TF[o + 8] * Math.sin(a);
                double x = TS[j * 3] + ox * TR[j];
                double y = TS[j * 3 + 1] + oy * TR[j];
                double z = TS[j * 3 + 2] + oz * TR[j];
                int v = (j - from) * (around + 1) + i;
                RING[v * 3] = x;
                RING[v * 3 + 1] = y;
                RING[v * 3 + 2] = z;
                double el = Math.max(1.0E-6, Math.sqrt(x * x + y * y + z * z));
                double facing = Math.abs((ox * x + oy * y + oz * z) / el);
                int band = facing > 0.8 ? 0 : facing > 0.55 ? 1 : facing > 0.3 ? 2 : 3;
                // the plies: three strands of the rope twisting round it two turns along its length
                double ply = Math.cos(3.0 * (a - s * 4.0 * Math.PI - twist));
                if (ply > 0.6 && band > 0) {
                    band--;
                } else if (ply < -0.6) {
                    band = Math.min(3, band + 2);
                }
                RING_C[v] = FireMesh.argb(1.0, bands[band]);
            }
        }
        for (int j = 0; j + from < to; j++) {
            for (int i = 0; i < around; i++) {
                int a = j * (around + 1) + i;
                int c = a + around + 1;
                FireMesh.quad(sink, RING[a * 3], RING[a * 3 + 1], RING[a * 3 + 2], RING_C[a], RING[(a + 1) * 3], RING[(a + 1) * 3 + 1],
                    RING[(a + 1) * 3 + 2], RING_C[a + 1], RING[(c + 1) * 3], RING[(c + 1) * 3 + 1], RING[(c + 1) * 3 + 2], RING_C[c + 1], RING[c * 3],
                    RING[c * 3 + 1], RING[c * 3 + 2], RING_C[c]);
            }
        }
    }

    /**
     * One of the tentacle's {@link #TENTACLE_PLIES} plies (a rope's strands): a thick round cord through stations {@code from} to
     * {@code to}, {@link #PLY_OUT} of the tentacle's radius off its spine and {@link #PLY_ROUND} of it round (the plies overlap: no gap
     * between them), twisting round the others {@link #PLY_TURNS} times along it; opaque, banded by how square it faces the eye (the house's
     * bands: the grooves between the plies fall in their rim bands, dark), so the tentacle reads as a giant rope of string.
     */
    static void ply(FireMesh.Sink sink, int from, int to, int p, int seed) {
        int around = PLY_AROUND;
        double twist = FireMesh.rand(seed, 5) * 6.0 + 2 * Math.PI * p / TENTACLE_PLIES;
        for (int j = from; j <= to; j++) {
            double s = j / (double) TENTACLE_PIECES;
            int o = j * 9;
            double th = twist + s * PLY_TURNS * 2 * Math.PI;
            double off = TR[j] * PLY_OUT;
            double cx = TS[j * 3] + (TF[o + 3] * Math.cos(th) + TF[o + 6] * Math.sin(th)) * off;
            double cy = TS[j * 3 + 1] + (TF[o + 4] * Math.cos(th) + TF[o + 7] * Math.sin(th)) * off;
            double cz = TS[j * 3 + 2] + (TF[o + 5] * Math.cos(th) + TF[o + 8] * Math.sin(th)) * off;
            double r = TR[j] * PLY_ROUND;
            for (int i = 0; i <= around; i++) {
                double a = 2 * Math.PI * i / around;
                double ox = TF[o + 3] * Math.cos(a) + TF[o + 6] * Math.sin(a);
                double oy = TF[o + 4] * Math.cos(a) + TF[o + 7] * Math.sin(a);
                double oz = TF[o + 5] * Math.cos(a) + TF[o + 8] * Math.sin(a);
                double x = cx + ox * r;
                double y = cy + oy * r;
                double z = cz + oz * r;
                int v = (j - from) * (around + 1) + i;
                RING[v * 3] = x;
                RING[v * 3 + 1] = y;
                RING[v * 3 + 2] = z;
                double el = Math.max(1.0E-6, Math.sqrt(x * x + y * y + z * z));
                double facing = Math.abs((ox * x + oy * y + oz * z) / el);
                RING_C[v] = FireMesh.argb(1.0, TENTACLE_BANDS[facing > 0.8 ? 0 : facing > 0.55 ? 1 : facing > 0.3 ? 2 : 3]);
            }
        }
        for (int j = 0; j + from < to; j++) {
            for (int i = 0; i < around; i++) {
                int a = j * (around + 1) + i;
                int c = a + around + 1;
                FireMesh.quad(sink, RING[a * 3], RING[a * 3 + 1], RING[a * 3 + 2], RING_C[a], RING[(a + 1) * 3], RING[(a + 1) * 3 + 1],
                    RING[(a + 1) * 3 + 2], RING_C[a + 1], RING[(c + 1) * 3], RING[(c + 1) * 3 + 1], RING[(c + 1) * 3 + 2], RING_C[c + 1], RING[c * 3],
                    RING[c * 3 + 1], RING[c * 3 + 2], RING_C[c]);
            }
        }
    }

    /** The plies: how many, how far off the spine and how round (shares of the tentacle's radius), turns along it, sides round each. */
    public static final int TENTACLE_PLIES = 3;
    static final double PLY_OUT = 0.5;
    static final double PLY_ROUND = 0.62;
    static final double PLY_TURNS = 2.2;
    static final int PLY_AROUND = 8;

    /** A soft glow round the tube from station {@code from} to {@code to}: a ribbon turned to the eye, 2.2 times as wide, clear at its edges. */
    static void glow(FireMesh.Sink sink, int from, int to, int rgb, double alpha) {
        for (int j = from; j < to; j++) {
            int k = j + 1;
            double ha = TR[j] * 2.2;
            double hb = TR[k] * 2.2;
            // the side square to the way and to the line of sight at each end
            double ax = TF[j * 9 + 1] * TS[j * 3 + 2] - TF[j * 9 + 2] * TS[j * 3 + 1];
            double ay = TF[j * 9 + 2] * TS[j * 3] - TF[j * 9] * TS[j * 3 + 2];
            double az = TF[j * 9] * TS[j * 3 + 1] - TF[j * 9 + 1] * TS[j * 3];
            double al = Math.max(1.0E-9, Math.sqrt(ax * ax + ay * ay + az * az));
            double bx = TF[k * 9 + 1] * TS[k * 3 + 2] - TF[k * 9 + 2] * TS[k * 3 + 1];
            double by = TF[k * 9 + 2] * TS[k * 3] - TF[k * 9] * TS[k * 3 + 2];
            double bz = TF[k * 9] * TS[k * 3 + 1] - TF[k * 9 + 1] * TS[k * 3];
            double bl = Math.max(1.0E-9, Math.sqrt(bx * bx + by * by + bz * bz));
            int ca = FireMesh.argb(alpha, rgb);
            int ce = FireMesh.argb(0.0, rgb);
            // a translucent ribbon through the tube's middle writes the depth and punches holes in the body drawn after it: pushed back
            // from the eye past its far side, every face of the tube lies in front of it
            double da = 1.15 * TR[j] / Math.max(1.0E-6, Math.sqrt(TS[j * 3] * TS[j * 3] + TS[j * 3 + 1] * TS[j * 3 + 1] + TS[j * 3 + 2] * TS[j * 3 + 2]));
            double db = 1.15 * TR[k] / Math.max(1.0E-6, Math.sqrt(TS[k * 3] * TS[k * 3] + TS[k * 3 + 1] * TS[k * 3 + 1] + TS[k * 3 + 2] * TS[k * 3 + 2]));
            double jx = TS[j * 3] * (1.0 + da);
            double jy = TS[j * 3 + 1] * (1.0 + da);
            double jz = TS[j * 3 + 2] * (1.0 + da);
            double kx = TS[k * 3] * (1.0 + db);
            double ky = TS[k * 3 + 1] * (1.0 + db);
            double kz = TS[k * 3 + 2] * (1.0 + db);
            for (int side = -1; side <= 1; side += 2) {
                FireMesh.quad(sink, jx, jy, jz, ca, kx, ky, kz, ca, kx + bx / bl * hb * side, ky + by / bl * hb * side, kz + bz / bl * hb * side, ce,
                    jx + ax / al * ha * side, jy + ay / al * ha * side, jz + az / al * ha * side, ce);
            }
        }
    }

    /**
     * The spear head at the tentacle's tip (station {@code n}): a flat black blade, a long diamond driven on {@link #TENTACLE_PIERCE}
     * through the body along the tip's way, rim-lit violet as the black body, in a violet glow; its two flats and two edges.
     */
    static void spear(FireMesh.Sink sink, int n, double age) {
        int o = n * 9;
        double nx = TS[n * 3];
        double ny = TS[n * 3 + 1];
        double nz = TS[n * 3 + 2];
        double wx = TF[o];
        double wy = TF[o + 1];
        double wz = TF[o + 2];
        // the blade's flat lies along the first axis across (wide), its edges along the second (thin)
        double sx = TF[o + 3];
        double sy = TF[o + 4];
        double sz = TF[o + 5];
        double qx = TF[o + 6];
        double qy = TF[o + 7];
        double qz = TF[o + 8];
        double wide = TENTACLE_NECK * 2.6;
        double thin = TENTACLE_NECK * 0.7;
        double at = TENTACLE_PIERCE * 0.3;
        // the neck (behind), the widest (shoulders), the point
        double bx = nx - wx * 0.25;
        double by = ny - wy * 0.25;
        double bz = nz - wz * 0.25;
        double mx = nx + wx * at;
        double my = ny + wy * at;
        double mz = nz + wz * at;
        double ex = nx + wx * TENTACLE_PIERCE;
        double ey = ny + wy * TENTACLE_PIERCE;
        double ez = nz + wz * TENTACLE_PIERCE;
        int[] c = TENTACLE_COAT_BANDS;
        for (int side = -1; side <= 1; side += 2) {
            for (int face = -1; face <= 1; face += 2) {
                double fx = mx + sx * wide * side;
                double fy = my + sy * wide * side;
                double fz = mz + sz * wide * side;
                double gx = mx + qx * thin * face;
                double gy = my + qy * thin * face;
                double gz = mz + qz * thin * face;
                double el = Math.max(1.0E-6, Math.sqrt(gx * gx + gy * gy + gz * gz));
                double facing = Math.abs((qx * face * gx + qy * face * gy + qz * face * gz) / el);
                int flat = facing > 0.6 ? c[0] : facing > 0.3 ? c[1] : c[2];
                int rim = c[3];
                // the back half (neck to shoulders) and the front (shoulders to the point): each a quad with its edge vertex rim-lit
                FireMesh.quad(sink, bx, by, bz, FireMesh.argb(1.0, flat), gx, gy, gz, FireMesh.argb(1.0, flat), fx, fy, fz, FireMesh.argb(1.0, rim),
                    fx, fy, fz, FireMesh.argb(1.0, rim));
                FireMesh.quad(sink, gx, gy, gz, FireMesh.argb(1.0, flat), ex, ey, ez, FireMesh.argb(1.0, rim), ex, ey, ez, FireMesh.argb(1.0, rim), fx,
                    fy, fz, FireMesh.argb(1.0, rim));
            }
        }
        // the violet glow round the blade, pulsing a little
        double pulse = 0.85 + 0.15 * Math.sin(age * 0.9);
        FireMesh.shell(sink, mx, my, mz, 0.75 * pulse, COAT_GLOW, 0.32, 0.0);
    }

    /** A cord's points (x, y, z each), an axis out from what it lies on at each, its radius at each (no allocation a frame). */
    static final double[] CP = new double[16 * 3];
    static final double[] CO = new double[16 * 3];
    static final double[] CR = new double[16];
    static int cords;

    static void cordBegin() {
        cords = 0;
    }

    static void cordPoint(double x, double y, double z, double ox, double oy, double oz, double r) {
        if (cords >= CR.length) {
            return;
        }
        CP[cords * 3] = x;
        CP[cords * 3 + 1] = y;
        CP[cords * 3 + 2] = z;
        CO[cords * 3] = ox;
        CO[cords * 3 + 1] = oy;
        CO[cords * 3 + 2] = oz;
        CR[cords] = r;
        cords++;
    }

    /**
     * A solid cord of string through the points given since {@link #cordBegin}: {@code around} sides, opaque, banded by how square
     * it faces the eye ({@code bands} its heart to its rim), its frame turned by the axis out at each point (it never twists), narrowing to
     * a point at its end.
     */
    static void cord(FireMesh.Sink sink, int[] bands, int around) {
        if (cords < 2) {
            return;
        }
        for (int j = 0; j < cords; j++) {
            int a = Math.max(0, j - 1);
            int b = Math.min(cords - 1, j + 1);
            double tx = CP[b * 3] - CP[a * 3];
            double ty = CP[b * 3 + 1] - CP[a * 3 + 1];
            double tz = CP[b * 3 + 2] - CP[a * 3 + 2];
            double tl = Math.max(1.0E-9, Math.sqrt(tx * tx + ty * ty + tz * tz));
            tx /= tl;
            ty /= tl;
            tz /= tl;
            double d = CO[j * 3] * tx + CO[j * 3 + 1] * ty + CO[j * 3 + 2] * tz;
            double ux = CO[j * 3] - d * tx;
            double uy = CO[j * 3 + 1] - d * ty;
            double uz = CO[j * 3 + 2] - d * tz;
            double ul = Math.max(1.0E-9, Math.sqrt(ux * ux + uy * uy + uz * uz));
            ux /= ul;
            uy /= ul;
            uz /= ul;
            double vx = ty * uz - tz * uy;
            double vy = tz * ux - tx * uz;
            double vz = tx * uy - ty * ux;
            double r = j == cords - 1 ? 0.0 : CR[j];
            for (int i = 0; i <= around; i++) {
                double an = 2 * Math.PI * i / around;
                double ox = ux * Math.cos(an) + vx * Math.sin(an);
                double oy = uy * Math.cos(an) + vy * Math.sin(an);
                double oz = uz * Math.cos(an) + vz * Math.sin(an);
                double x = CP[j * 3] + ox * r;
                double y = CP[j * 3 + 1] + oy * r;
                double z = CP[j * 3 + 2] + oz * r;
                int v = j * (around + 1) + i;
                RING[v * 3] = x;
                RING[v * 3 + 1] = y;
                RING[v * 3 + 2] = z;
                double el = Math.max(1.0E-6, Math.sqrt(x * x + y * y + z * z));
                double facing = Math.abs((ox * x + oy * y + oz * z) / el);
                RING_C[v] = FireMesh.argb(1.0, bands[facing > 0.8 ? 0 : facing > 0.55 ? 1 : facing > 0.3 ? 2 : 3]);
            }
        }
        for (int j = 0; j + 1 < cords; j++) {
            for (int i = 0; i < around; i++) {
                int a = j * (around + 1) + i;
                int c = a + around + 1;
                FireMesh.quad(sink, RING[a * 3], RING[a * 3 + 1], RING[a * 3 + 2], RING_C[a], RING[(a + 1) * 3], RING[(a + 1) * 3 + 1],
                    RING[(a + 1) * 3 + 2], RING_C[a + 1], RING[(c + 1) * 3], RING[(c + 1) * 3 + 1], RING[(c + 1) * 3 + 2], RING_C[c + 1], RING[c * 3],
                    RING[c * 3 + 1], RING[c * 3 + 2], RING_C[c]);
            }
        }
    }

    /** The tentacle's size: round where it bursts out, its neck where the black begins, how far its spear goes through the body. */
    public static final double TENTACLE_ROOT = 0.8;
    /** Out of a tree: as round as the trunk where it starts; how much wider the foot flares out of the ground. */
    public static final double TENTACLE_TRUNK = 0.58;
    public static final double TENTACLE_FLARE = 0.55;
    /** How far under the ground its foot starts (it bursts out of it). */
    public static final double TENTACLE_SUNK = 0.5;
    public static final double TENTACLE_NECK = 0.24;
    public static final double TENTACLE_PIERCE = 1.2;
    /** Where along it the Haki-black begins; its pieces along and the black tip's sides round; the cords splaying at its root. */
    public static final double TENTACLE_COAT_FROM = 0.8;
    public static final int TENTACLE_PIECES = 20;
    public static final int TENTACLE_AROUND = 12;
    public static final int TENTACLE_ROOTS = 6;
    /** The white body's bands, its heart (square to the eye) to its rim; the black tip's, rim-lit violet. */
    static final int[] TENTACLE_BANDS = {0xFFFFFF, 0xF2E4F6, 0xD6BCEA, 0x9C7EC4};
    static final int[] TENTACLE_COAT_BANDS = {0x3E2462, 0x281640, 0x180B26, 0x7A48C0};
    /** The spine's stations, their frames (way, across, across) and radii (no allocation a frame). */
    /** One tube's or ply's corners and their colours. */
    static final double[] RING = new double[33 * 9 * 3];
    static final int[] RING_C = new int[33 * 9];
    static final double[] TS = new double[(TENTACLE_PIECES + 1) * 3];
    static final double[] TF = new double[(TENTACLE_PIECES + 1) * 9];
    static final double[] TR = new double[TENTACLE_PIECES + 1];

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
