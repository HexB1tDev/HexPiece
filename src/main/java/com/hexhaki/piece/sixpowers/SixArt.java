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
package com.hexhaki.piece.sixpowers;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * Six Powers' art in 3D (FireMesh geometry, eye-centred: every point is relative to the camera), pure so the tests and the previews draw
 * it as the game does: Moon Walk's ring of kicked air ({@link #geppo}), the wind round the breakdance while Storm Leg is charged
 * ({@link #charge}) and Storm Leg's blade of cut air in flight ({@link #blade}). Air is drawn pale and cool; with Armament Haki on it
 * is steel-blue at its heart with a white edge. Nothing is laid along the ground: every piece lives in the air where it is made.
 */
public final class SixArt {
    private SixArt() {
    }

    /** Air: its white edge, its pale body, its cool haze; with Haki: the steel heart. */
    public static final int EDGE = 0xFFFFFF;
    public static final int AIR = 0xDDF2FF;
    public static final int HAZE = 0x9CCBEA;
    public static final int STEEL = 0x4A63A8;
    public static final int STEEL_HAZE = 0x7088C8;

    static final double[] B = new double[6];

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    static double smooth(double v) {
        double u = clamp(v);
        return u * u * (3.0 - 2.0 * u);
    }

    /** A small hash in [0, 1). */
    static double rnd(int seed, int k) {
        int h = seed * 0x9E3779B1 + k * 0x85EBCA77;
        h ^= h >>> 15;
        h *= 0x2C1B3C6D;
        h ^= h >>> 12;
        return (h >>> 8) / (double) (1 << 24);
    }

    // ------------------------------------------------------------------------------------------------------ Moon Walk

    /**
     * Moon Walk's kick at the feet (x, y, z), {@code age} ticks after it: a flat ring of air punched out under the soles and racing
     * outward, a second, quicker one inside it, a flash of compressed air at the sole, and short streaks of air blown down and out.
     * {@code step} (0 the first) turns the streaks so no two kicks look alike.
     */
    public static void geppo(FireMesh.Sink sink, double x, double y, double z, double age, int step, boolean haki, int seed) {
        double life = Geppo.LIFE;
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double out = 1.0 - (1.0 - u) * (1.0 - u);
        double fade = 1.0 - smooth((u - 0.25) / 0.75);
        int body = haki ? STEEL_HAZE : AIR;
        double sole = y - 0.05;
        // the ring punched out under the soles: a low cone opening downward, so it reads from the side as well as from above
        FireMesh.ring(sink, x, sole, z, 0, 1, 0, 0.35 + 1.55 * out, 0.42 - 0.2 * u, -0.22, EDGE, 0.75 * fade);
        FireMesh.ring(sink, x, sole - 0.04, z, 0, 1, 0, 0.3 + 1.7 * out, 0.9 - 0.4 * u, -0.3, body, 0.32 * fade);
        double quick = Math.min(1.0, age / (life * 0.45));
        FireMesh.ring(sink, x, sole + 0.02, z, 0, 1, 0, 0.2 + 0.9 * quick, 0.22, -0.1, EDGE, 0.6 * (1.0 - quick));
        // the compressed air at the sole, for a moment
        if (age < 3.0) {
            double flash = 1.0 - age / 3.0;
            FireMesh.shell(sink, x, sole, z, 0.28 + 0.25 * (1.0 - flash), haki ? STEEL_HAZE : EDGE, 0.35 * flash, 0.55 * flash);
        }
        // streaks of air blown down and out from the sole
        int n = 6;
        double turn = step * 0.7 + rnd(seed, 1) * Math.PI;
        for (int i = 0; i < n; i++) {
            double a = turn + i * Math.PI * 2.0 / n + (rnd(seed, i + 3) - 0.5) * 0.5;
            double dx = Math.cos(a) * 0.85;
            double dz = Math.sin(a) * 0.85;
            double dy = -0.52;
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            double reach = 0.25 + 1.1 * out;
            FireMesh.ray(sink, x + dx / len * reach, sole + dy / len * reach, z + dz / len * reach, dx / len, dy / len, dz / len,
                0.55 + 0.35 * (1.0 - u), 0.07, 0, 0.0, EDGE, 0.55 * fade);
        }
    }

    // ------------------------------------------------------------------------------------------------------ Storm Leg's charge

    /** The lowest and highest the spin's wind is whipped round (blocks over the feet). */
    public static final double WIND_LEAST = 0.5;
    public static final double WIND_MOST = 2.4;
    /** The white tornado, whole: how tall it stands over the hand, and how wide it is round at its foot and at its top (blocks). */
    public static final double TWISTER_TALL = 3.1;
    public static final double TWISTER_LOW = 0.3;
    public static final double TWISTER_HIGH = 1.35;

    /**
     * The wind round Storm Leg's spin, the feet at (x, y, z), while it is charged ({@code charge} 0 to 1), {@code time} in ticks:
     * crescents of air whipped round the body at the height of the spinning legs, turning with them, more, wider and brighter as it
     * charges; blades of air flung off them, flying out and fading; the blur of the legs; from seven tenths of the charge the wind
     * closes round the body into a small white tornado ({@link #tornado}), whole at a full charge, with a ring of air pulsing out.
     */

    public static void charge(FireMesh.Sink sink, double x, double y, double z, double charge, double time, boolean haki, int seed) {
        charge(sink, x, y, z, charge, time, haki, seed, 0.9);
    }

    /**
     * The same, the wind whipped round at {@code legs} blocks over the feet: where the legs sweep at that moment of the routine (high
     * through the flares, low through the backspin and the hand glide), never lower than {@link #WIND_LEAST} so it stays in the air
     * round the body and never runs along the floor.
     */
    public static void charge(FireMesh.Sink sink, double x, double y, double z, double charge, double time, boolean haki, int seed,
                              double legs) {
        double c = clamp(charge);
        double lift = Math.max(WIND_LEAST, Math.min(WIND_MOST, legs));
        int arcs = 2 + (int) Math.round(3.0 * c);
        // the wind dragged round by the spinning legs, lagging them (Rankyaku.wind)
        double spin = Math.toRadians(Rankyaku.wind(time));
        double twister = Rankyaku.tornado(c);
        tornado(sink, x, y, z, twister, time, spin, haki, seed);
        // the loose wind gives way to the tornado as it closes
        double loose = 1.0 - 0.9 * twister;
        int body = haki ? STEEL : AIR;
        for (int k = 0; k < arcs; k++) {
            double r = 0.95 + 0.9 * c + 0.28 * k;
            double h = y + lift + 0.2 * (k - 1) + 0.08 * Math.sin(time * 0.4 + k);
            double start = -(spin + k * 2.1 + rnd(seed, k) * 0.6);
            double sweep = -(1.6 + 0.9 * c);
            double a = (0.3 + 0.35 * c) * (1.0 - 0.12 * k) * loose;
            FireMesh.arc(sink, x, h, z, 0, 1, 0, r, 0.16 + 0.22 * c, start, sweep, 0.12, EDGE, a);
            FireMesh.arc(sink, x, h - 0.03, z, 0, 1, 0, r - 0.05, 0.36 + 0.4 * c, start + 0.12, sweep * 0.9, 0.1, body, a * 0.55);
        }
        // blades of air flung off the spinning legs, flying out and fading
        int flung = 1 + (int) Math.round(3.0 * c);
        for (int k = 0; k < flung; k++) {
            double ph = ((time * (0.08 + 0.06 * c) + k / (double) flung) % 1.0);
            double r = 1.0 + 4.5 * ph;
            double start = -(spin * 0.5 + k * 2.4 + rnd(seed, 20 + k));
            FireMesh.arc(sink, x, y + lift + 0.15 * (k % 2 == 0 ? 1 : -1), z, 0, 1, 0, r, 0.12 + 0.12 * c, start, -0.9, 0.05, EDGE,
                (0.55 + 0.3 * c) * (1.0 - ph));
        }
        // the blur of the legs: a pale disc of moving air where they turn, denser as they speed up
        FireMesh.ring(sink, x, y + lift, z, 0, 1, 0, 0.55 + 0.35 * c, 0.9, 0.0, haki ? STEEL_HAZE : HAZE, (0.12 + 0.25 * c) * loose);
        if (c >= 0.999) {
            double pulse = (time % 10.0) / 10.0;
            // a ring of air pulsing out of the tornado's middle
            FireMesh.ring(sink, x, y + TWISTER_TALL * 0.45, z, 0, 1, 0, twisterRadius(0.45, 1.0) + 2.0 * pulse, 0.3, 0.12,
                haki ? STEEL_HAZE : EDGE, 0.35 * (1.0 - pulse));
        }
    }

    /**
     * 6.6.1: Storm Leg spun to its height, the user a small white tornado on its hand: its foot at (x, y, z), {@code amount} of it
     * (Rankyaku.tornado: 0 none, 1 whole), {@code time} ticks into the charge, the wind turned {@code spin} radians. A funnel of pale
     * wind, narrow at the hand and wide over the legs, its top swaying round; a soft white body of air inside it that all but hides
     * the spinning user when whole; white bands wound up it turning with the body; streaks whipped round it; dust lifted off its foot
     * and carried round. With Armament Haki on the air is tinged steel.
     */
    public static void tornado(FireMesh.Sink sink, double x, double y, double z, double amount, double time, double spin, boolean haki,
                               int seed) {
        double k = clamp(amount);
        if (k <= 0.0) {
            return;
        }
        double tall = TWISTER_TALL * (0.6 + 0.4 * k);
        double sway = 0.16 * k;
        int air = haki ? STEEL_HAZE : AIR;
        int haze = haki ? STEEL_HAZE : HAZE;
        // the funnel in short stacked rings of air, each a little wider and swung a little further round than the one below it, soft
        // at its foot and thinning away to nothing at its top (no hard rim)
        int rings = 10;
        double px = x;
        double py = y;
        double pz = z;
        double pr = twisterRadius(0.0, k);
        for (int i = 1; i <= rings; i++) {
            double f = i / (double) rings;
            double cx = x + sway * f * f * Math.cos(time * 0.23 + seed);
            double cz = z + sway * f * f * Math.sin(time * 0.19 + seed);
            double cy = y + tall * f;
            double cr = twisterRadius(f, k);
            double body = Math.pow(Math.sin(Math.PI * Math.pow(f - 0.5 / rings, 0.75)), 0.7);
            FireMesh.tube(sink, px, py, pz, cx, cy, cz, pr * 0.78, cr * 0.78, air, EDGE, EDGE, 0.35, (0.08 + 0.6 * k * k) * body, 0.3,
                time * 1.4, seed + i);
            FireMesh.tube(sink, px, py, pz, cx, cy, cz, pr * 1.02, cr * 1.02, haze, air, EDGE, 0.3, (0.05 + 0.16 * k) * body, 0.4,
                time * 1.8, seed + 20 + i);
            px = cx;
            py = cy;
            pz = cz;
            pr = cr;
        }
        // soft puffs of wind wound round it and carried up it, turning with the body: the blur of the air spun round
        int puffs = 5 + (int) Math.round(6.0 * k);
        for (int i = 0; i < puffs; i++) {
            double f = (i * 0.6180339 + time * 0.03) % 1.0;
            double a = -spin * 0.9 - f * 7.0 - i * 2.39;
            double r = twisterRadius(f, k) * (0.85 + 0.2 * rnd(seed, 80 + i));
            double cx = x + sway * f * f * Math.cos(time * 0.23 + seed);
            double cz = z + sway * f * f * Math.sin(time * 0.19 + seed);
            double fade = Math.sin(Math.PI * f);
            FireMesh.shell(sink, cx + Math.cos(a) * r, y + tall * f, cz + Math.sin(a) * r, (0.3 + 0.5 * f) * (0.7 + 0.3 * k), air,
                (0.1 + 0.14 * k) * k * fade, 0.05 * k * fade);
        }
        // white bands wound up the funnel, turning with the body
        int bands = 6;
        int steps = 20;
        for (int b = 0; b < bands; b++) {
            double pix = 0;
            double piy = 0;
            double piz = 0;
            double pox = 0;
            double poy = 0;
            double poz = 0;
            for (int i = 0; i <= steps; i++) {
                double f = i / (double) steps;
                double h = tall * f;
                double a = -spin - h * 1.5 - b * Math.PI * 2.0 / bands;
                double r = twisterRadius(f, k) * (1.0 + 0.06 * Math.sin(time * 0.5 + b));
                double cx = x + sway * f * f * Math.cos(time * 0.23 + seed);
                double cz = z + sway * f * f * Math.sin(time * 0.19 + seed);
                double band = 0.2 + 0.35 * f;
                double ix = cx + Math.cos(a) * r;
                double iy = y + h;
                double iz = cz + Math.sin(a) * r;
                double ox = cx + Math.cos(a + 0.3) * r * 1.03;
                double oy = y + h + band;
                double oz = cz + Math.sin(a + 0.3) * r * 1.03;
                if (i > 0) {
                    double fade = Math.sin(Math.PI * f);
                    int edge = FireMesh.argb(0.0, EDGE);
                    int mid = FireMesh.argb((0.35 + 0.4 * k) * k * fade, b % 2 == 0 ? EDGE : air);
                    FireMesh.quad(sink, pix, piy, piz, mid, pox, poy, poz, edge, ox, oy, oz, edge, ix, iy, iz, mid);
                }
                pix = ix;
                piy = iy;
                piz = iz;
                pox = ox;
                poy = oy;
                poz = oz;
            }
        }
        // thin crescents of wind whipped round it, hugging the funnel
        int streaks = 5 + (int) Math.round(9.0 * k);
        for (int i = 0; i < streaks; i++) {
            double f = 0.1 + 0.82 * ((i * 0.6180339 + time * 0.05) % 1.0);
            double a = -spin * 1.1 - i * 2.4 - f * 4.0;
            double r = twisterRadius(f, k) * (1.1 + 0.1 * rnd(seed, 40 + i));
            double cx = x + sway * f * f * Math.cos(time * 0.23 + seed);
            double cz = z + sway * f * f * Math.sin(time * 0.19 + seed);
            FireMesh.arc(sink, cx, y + tall * f, cz, 0, 1, 0, r, 0.05 + 0.04 * k, a, -(0.9 + 0.6 * k), 0.12, EDGE,
                (0.4 + 0.35 * k) * k * Math.sin(Math.PI * f));
        }
        // dust lifted off its foot and carried round and up it, held close round the hand
        for (int i = 0; i < 4; i++) {
            double f = (time * 0.035 + i / 4.0) % 1.0;
            double a = -spin * 0.8 - i * 2.1;
            double r = TWISTER_LOW + 0.55 * f + 0.15 * rnd(seed, 60 + i);
            FireMesh.shell(sink, x + Math.cos(a) * r, y + 0.1 + 0.9 * f, z + Math.sin(a) * r, (0.16 + 0.2 * (1.0 - f)) * (0.6 + 0.4 * k),
                0xD8D2C4, 0.28 * k * (1.0 - f), 0.12 * k * (1.0 - f));
        }
        FireMesh.ring(sink, x, y + 0.04, z, 0, 1, 0, 0.45 + 0.35 * k, 0.55, 0.16, 0xE4DED2, 0.22 * k);
    }

    /** The white tornado's radius {@code f} of the way up it, at {@code amount} of it: narrow at the hand, opening out over the legs. */
    static double twisterRadius(double f, double amount) {
        return (TWISTER_LOW + (TWISTER_HIGH - TWISTER_LOW) * Math.pow(clamp(f), 1.4)) * (0.6 + 0.4 * clamp(amount));
    }

    // ------------------------------------------------------------------------------------------------------ Storm Leg's blade

    /** The air's colour Storm Leg's blade is drawn in (pale, almost white), and with Armament Haki. */
    public static final int YORU_AIR = 0xCFEAFF;
    public static final int YORU_STEEL = 0x9AB0E8;
    /** How many rows each half of the blade's outline is cut into. */
    static final int YORU_ROWS = 14;

    /**
     * Storm Leg's blade in the shape of the Swordsman's Yoru wave (sword/SlashMesh.Frame's own outline: its leading edge
     * {@code front(v)}, its back edge {@code back(v)} and its thickness {@code across(v)} from its trench to its tip) laid flat and made
     * of air: its centre at (x, y, z) (from the eye), flying along (dx, dy, dz) (unit) with its span along (ax, ay, az) (unit, level,
     * square to the flight), {@code width} across, {@code age} ticks in flight, {@code fade} 0 to 1 as it dies. Two halves lie back to
     * back on the wave's trench, one each way along the span, so the whole is Yoru's crescent on its side, thickest and furthest ahead
     * at its middle, its tips swept back. Air, not energy: a pale body thinning to clear toward its back, a white cutting edge, streaks of
     * wind racing back off the edge and curls of air off its tips.
     */
    public static void yoru(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double ax, double ay, double az,
                            double width, double age, double fade, boolean haki, int seed) {
        double live = 1.0 - clamp(fade);
        double half = width * 0.5 * Rankyaku.open(age);
        if (live < 0.02 || half < 0.05) {
            return;
        }
        com.hexhaki.piece.sword.SlashMesh.Frame frame = new com.hexhaki.piece.sword.SlashMesh.Frame(new double[3], new double[] {1, 0, 0},
            new double[] {0, 0, 1}, half, Math.min(1.0, 0.35 + age / 5.0));
        // the side square to the blade's plane (up, for a blade thrown level)
        double ux = ay * dz - az * dy;
        double uy = az * dx - ax * dz;
        double uz = ax * dy - ay * dx;
        int body = haki ? YORU_STEEL : YORU_AIR;
        double[][] edge = new double[2 * YORU_ROWS + 1][];
        double[][] back = new double[2 * YORU_ROWS + 1][];
        double[] thick = new double[2 * YORU_ROWS + 1];
        double[] lit = new double[2 * YORU_ROWS + 1];
        for (int i = 0; i <= 2 * YORU_ROWS; i++) {
            double sv = (i - YORU_ROWS) / (double) YORU_ROWS;
            double v = Math.abs(sv);
            double along = sv * half;
            double f = frame.front(v);
            double b = frame.back(v);
            edge[i] = new double[] {x + ax * along + dx * f, y + ay * along + dy * f, z + az * along + dz * f};
            back[i] = new double[] {x + ax * along + dx * b, y + ay * along + dy * b, z + az * along + dz * b};
            thick[i] = frame.across(v) * 0.6;
            lit[i] = live * (1.0 - 0.55 * v * v);
        }
        for (int i = 0; i < 2 * YORU_ROWS; i++) {
            int j = i + 1;
            // the body: two thin sheets either side of its middle plane, pale at the edge and clear at the back
            for (int side = -1; side <= 1; side += 2) {
                double ta = thick[i] * side;
                double tb = thick[j] * side;
                FireMesh.quad(sink, edge[i][0], edge[i][1], edge[i][2], FireMesh.argb(0.55 * lit[i], body),
                    edge[j][0], edge[j][1], edge[j][2], FireMesh.argb(0.55 * lit[j], body),
                    back[j][0] + ux * tb, back[j][1] + uy * tb, back[j][2] + uz * tb, FireMesh.argb(0.0, body),
                    back[i][0] + ux * ta, back[i][1] + uy * ta, back[i][2] + uz * ta, FireMesh.argb(0.0, body));
            }
            // a core of brighter air just behind the edge, in its middle plane
            double ca = Math.max(0.12, ((edge[i][0] - back[i][0]) * dx + (edge[i][1] - back[i][1]) * dy + (edge[i][2] - back[i][2]) * dz) * 0.3);
            double cb = Math.max(0.12, ((edge[j][0] - back[j][0]) * dx + (edge[j][1] - back[j][1]) * dy + (edge[j][2] - back[j][2]) * dz) * 0.3);
            FireMesh.quad(sink, edge[i][0], edge[i][1], edge[i][2], FireMesh.argb(0.6 * lit[i], EDGE),
                edge[j][0], edge[j][1], edge[j][2], FireMesh.argb(0.6 * lit[j], EDGE),
                edge[j][0] - dx * cb, edge[j][1] - dy * cb, edge[j][2] - dz * cb, FireMesh.argb(0.0, body),
                edge[i][0] - dx * ca, edge[i][1] - dy * ca, edge[i][2] - dz * ca, FireMesh.argb(0.0, body));
            // the cutting edge: a keen white ribbon along its front, standing a little over and under its plane
            double w = 0.05 + 0.006 * half;
            FireMesh.quad(sink, edge[i][0] + ux * w, edge[i][1] + uy * w, edge[i][2] + uz * w, FireMesh.argb(0.95 * lit[i], EDGE),
                edge[j][0] + ux * w, edge[j][1] + uy * w, edge[j][2] + uz * w, FireMesh.argb(0.95 * lit[j], EDGE),
                edge[j][0] - ux * w, edge[j][1] - uy * w, edge[j][2] - uz * w, FireMesh.argb(0.95 * lit[j], EDGE),
                edge[i][0] - ux * w, edge[i][1] - uy * w, edge[i][2] - uz * w, FireMesh.argb(0.95 * lit[i], EDGE));
        }
        // streaks of wind racing back off the edge, and curls of air off the tips
        int streaks = 10 + (int) Math.round(half * 1.6);
        for (int k = 0; k < streaks; k++) {
            double ph = (age * 0.35 + rnd(seed, 40 + k)) % 1.0;
            int i = (int) Math.round(rnd(seed, 60 + k) * 2 * YORU_ROWS);
            double depth = (edge[i][0] - back[i][0]) * dx + (edge[i][1] - back[i][1]) * dy + (edge[i][2] - back[i][2]) * dz;
            double off = depth * (0.1 + 0.9 * ph);
            double t = (rnd(seed, 80 + k) - 0.5) * thick[i] * 1.6;
            FireMesh.streak(sink, edge[i][0] - dx * off + ux * t, edge[i][1] - dy * off + uy * t, edge[i][2] - dz * off + uz * t, -dx, -dy, -dz,
                0.6 + 0.4 * half * 0.3, 0.03 + 0.004 * half, k % 3 == 0 ? body : EDGE, 0.7 * lit[i] * (1.0 - ph));
        }
        for (int tip = 0; tip <= 1; tip++) {
            double[] e = edge[tip == 0 ? 0 : 2 * YORU_ROWS];
            double sgn = tip == 0 ? -1.0 : 1.0;
            for (int k = 0; k < 3; k++) {
                double ph = (age * 0.25 + k / 3.0) % 1.0;
                FireMesh.arc(sink, e[0] - dx * (0.4 + 1.6 * ph) + ax * sgn * 0.3 * ph, e[1] - dy * (0.4 + 1.6 * ph),
                    e[2] - dz * (0.4 + 1.6 * ph) + az * sgn * 0.3 * ph, ux, uy, uz, 0.25 + 0.5 * ph, 0.06, age * 0.4 + k * 2.1, 2.2, 0.0, EDGE,
                    0.55 * live * (1.0 - ph));
            }
        }
    }

    static double sq(double a) {
        return a * a;
    }

    /**
     * Storm Leg's blade with its centre at (x, y, z), flying along (dx, dy, dz) (unit) with its span along (ax, ay, az) (unit, square to
     * the flight), {@code width} across at its fullest; {@code age} ticks in flight, {@code fade} 0 to 1 as it dies at its end. A crescent
     * lying flat across its flight, its rounded belly leading and its tips swept back (so from behind and above it is an arch flying
     * away): small as it leaves the foot and opening as it goes, its leading edge white and keen, its body pale air swelling behind the
     * edge and thinning to clear at its trailing edge, a short wake of torn air behind it and streaks of air from both tips.
     * Steel-blue at its heart with Armament Haki on.
     */
    public static void blade(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double ax, double ay,
                             double az, double width, double age, double fade, boolean haki, int seed) {
        double live = 1.0 - clamp(fade);
        if (live < 0.02 || width < 0.05) {
            return;
        }
        double w = width * Rankyaku.open(age);
        // the third axis, square to the span and the flight (up, for a blade thrown level)
        double ux = ay * dz - az * dy;
        double uy = az * dx - ax * dz;
        double uz = ax * dy - ay * dx;
        // the blade's plane leans its belly up off the flight by PITCH: (fx, fy, fz) is the way its belly points within its plane,
        // (nx, ny, nz) square to its plane, tipped back toward the thrower
        double lean = Math.toRadians(Rankyaku.PITCH);
        double c = Math.cos(lean);
        double sn = Math.sin(lean);
        double fx = dx * c + ux * sn;
        double fy = dy * c + uy * sn;
        double fz = dz * c + uz * sn;
        double nx = ux * c - dx * sn;
        double ny = uy * c - dy * sn;
        double nz = uz * c - dz * sn;
        int steps = Math.max(14, Math.min(44, (int) (w * 3.5)));
        int heart = haki ? STEEL : AIR;
        int haze = haki ? STEEL_HAZE : HAZE;
        double rim = 0.035 + 0.004 * w;
        double[] prev = null;
        for (int i = 0; i <= steps; i++) {
            double s = -1.0 + 2.0 * i / steps;
            double across = s * w * 0.5;
            double lead = Rankyaku.lead(s, w);
            double m = Rankyaku.moon(s, w);
            double t = Rankyaku.thickness(s) * Math.min(1.0, 0.4 + w / 10.0) * 0.5;
            double lx = x + ax * across + fx * lead;
            double ly = y + ay * across + fy * lead;
            double lz = z + az * across + fz * lead;
            double back = m * 0.35;
            double wake = m + 0.5 + 0.1 * w;
            double[] cur = {
                lx, ly, lz, // the leading edge
                lx - fx * back + nx * t, ly - fy * back + ny * t, lz - fz * back + nz * t, // the body's swell, over
                lx - fx * back - nx * t, ly - fy * back - ny * t, lz - fz * back - nz * t, // and under
                lx - fx * m, ly - fy * m, lz - fz * m, // the trailing edge
                lx - fx * m - dx * (wake - m), ly - fy * m - dy * (wake - m), lz - fz * m - dz * (wake - m), // the wake's end
                live * (1.0 - Math.abs(s) * 0.4)};
            if (prev != null) {
                double ea = prev[15];
                double eb = cur[15];
                int edgeA = FireMesh.argb(0.95 * ea, EDGE);
                int edgeB = FireMesh.argb(0.95 * eb, EDGE);
                int bodyA = FireMesh.argb(0.5 * ea, heart);
                int bodyB = FireMesh.argb(0.5 * eb, heart);
                int tailA = FireMesh.argb(0.1 * ea, heart);
                int tailB = FireMesh.argb(0.1 * eb, heart);
                int hazeA = FireMesh.argb(0.22 * ea, haze);
                int hazeB = FireMesh.argb(0.22 * eb, haze);
                int clearA = FireMesh.argb(0.0, haze);
                int clearB = FireMesh.argb(0.0, haze);
                for (int side = 3; side <= 6; side += 3) {
                    // over and under: from the keen white edge out to the swell, then thinning back to the clear trailing edge
                    FireMesh.quad(sink, prev[0], prev[1], prev[2], edgeA, cur[0], cur[1], cur[2], edgeB, cur[side], cur[side + 1],
                        cur[side + 2], bodyB, prev[side], prev[side + 1], prev[side + 2], bodyA);
                    FireMesh.quad(sink, prev[side], prev[side + 1], prev[side + 2], bodyA, cur[side], cur[side + 1], cur[side + 2], bodyB,
                        cur[9], cur[10], cur[11], tailB, prev[9], prev[10], prev[11], tailA);
                }
                // the leading edge itself, a white rim standing square to the blade so it reads edge-on as well
                FireMesh.quad(sink, prev[0] + nx * rim, prev[1] + ny * rim, prev[2] + nz * rim, edgeA, cur[0] + nx * rim, cur[1] + ny * rim,
                    cur[2] + nz * rim, edgeB, cur[0] - nx * rim, cur[1] - ny * rim, cur[2] - nz * rim, edgeB, prev[0] - nx * rim,
                    prev[1] - ny * rim, prev[2] - nz * rim, edgeA);
                // the wake of torn air trailing from the trailing edge
                FireMesh.quad(sink, prev[9], prev[10], prev[11], hazeA, cur[9], cur[10], cur[11], hazeB, cur[12], cur[13], cur[14], clearB,
                    prev[12], prev[13], prev[14], clearA);
            }
            prev = cur;
        }
        // streaks of air from both tips, trailing back along the flight
        for (int side = -1; side <= 1; side += 2) {
            double s = side * 0.97;
            double across = s * w * 0.5;
            double lead = Rankyaku.lead(s, w);
            FireMesh.ray(sink, x + ax * across + fx * lead, y + ay * across + fy * lead, z + az * across + fz * lead, -dx, -dy, -dz,
                0.9 + 0.12 * w, 0.05 + 0.006 * w, 0, 0.0, EDGE, 0.55 * live);
        }
        // and from the body, broken streaks of air dragged along behind it
        for (int k = 0; k < 3; k++) {
            double s = -0.5 + 0.5 * k + (rnd(seed, k + (int) age * 7) - 0.5) * 0.2;
            double across = s * w * 0.5;
            double lead = Rankyaku.lead(s, w) - Rankyaku.moon(s, w) * 0.6;
            FireMesh.ray(sink, x + ax * across + fx * lead, y + ay * across + fy * lead, z + az * across + fz * lead, -dx, -dy, -dz,
                0.8 + 0.1 * w, 0.05, 2, age * 0.5, AIR, 0.35 * live);
        }
    }

    /**
     * Where Storm Leg's blade cut through a body (x, y, z), flying along (dx, dy, dz), {@code age} ticks after: a white slash across the
     * cut along the blade's span (ax, ay, az), a ring of torn air square to the flight, and a puff of air blown on through.
     */
    public static void cut(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double ax, double ay, double az,
                           double age, boolean haki, int seed) {
        double life = 8.0;
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double fade = 1.0 - smooth(u);
        double len = 1.4 + 0.8 * u;
        FireMesh.ray(sink, x, y, z, ax, ay, az, len, 0.12 * fade + 0.02, 0, 0.0, EDGE, 0.9 * fade);
        FireMesh.ray(sink, x, y, z, -ax, -ay, -az, len, 0.12 * fade + 0.02, 0, 0.0, EDGE, 0.9 * fade);
        FireMesh.ring(sink, x, y, z, dx, dy, dz, 0.3 + 1.4 * (1.0 - (1.0 - u) * (1.0 - u)), 0.3, 0.2, haki ? STEEL_HAZE : AIR, 0.55 * fade);
        if (age < 3.0) {
            FireMesh.shell(sink, x + dx * 0.4, y + dy * 0.4, z + dz * 0.4, 0.35 + 0.2 * age, haki ? STEEL_HAZE : EDGE, 0.2 * (1.0 - age / 3.0),
                0.4 * (1.0 - age / 3.0));
        }
    }
}
