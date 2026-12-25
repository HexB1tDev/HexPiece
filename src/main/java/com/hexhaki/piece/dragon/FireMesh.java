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
package com.hexhaki.piece.dragon;

/**
 * 2.7.6 (the owner: "the attacks have to be more aggressive more violent ... sparks, explosions, GO CRAZY all of it must be 3d", and,
 * with two frames of Kaido's Bolo Breath, "the fire has to be beautiful I mean look at the reference"): the Uo Uo no Mi's fire,
 * air and wind as real 3D geometry, worked out here with no game class (the game draws it, tools/preview/FxPreview renders it
 * off-game to judge it against docs/handoff/uo-fire-target-*.jpg, the tests check it).
 *
 * <p>The look is the anime's: flat cel bands of colour, white-hot, pale yellow, yellow, amber, orange, red, deep red, never a
 * smooth gradient; a flame's heart is the colour of its age (white as it leaves the mouth, red when it is spent) and its rim burns a
 * band or two hotter (the yellow outline round the red in the reference); noise breaks every band's edge into licks. Each puff of
 * fire is an icosphere pushed out by noise and drawn out into a tear behind its motion; a breath is a stream of them over a white
 * core, with white shock crescents round it; an explosion a flash, a ball of puffs that burn down to smoke, a shock shell and ring,
 * rock shards and streaks. Everything comes in eye-centred coordinates (the eye at the origin, as RenderLevelStageEvent's pose
 * expects) and goes out as quads with a colour per corner (a triangle repeats its last corner).
 */
public final class FireMesh {
    /** Where the quads go: four corners (x, y, z each) and four ARGB colours; both arrays are reused, copy them. */
    public interface Sink {
        void quad(double[] xyz, int[] argb);
    }

    // ------------------------------------------------------------------------------------------------------ the anime's palette

    /** The cel bands, coolest first: spent ember, deep red, red, orange, amber, yellow, pale yellow, white-hot. */
    public static final int[] BAND = {0x6E1006, 0xA3170A, 0xD8301A, 0xF5651A, 0xFFA215, 0xFFD52B, 0xFFF29A, 0xFFFDF2};
    /** Where each band starts (heat 0 to 1). */
    static final double[] EDGE = {0.10, 0.21, 0.34, 0.47, 0.60, 0.75, 0.88};

    /** 2.7.6: other materials cut the same way: smoke (soot to ash), Wind Force's wind (deep to pale green), air (grey-blue to white). */
    public static final int[] SMOKE = {0x2A2220, 0x3A302C, 0x4B403B, 0x5E534D, 0x726760, 0x887D75, 0x9F948C, 0xB6ABA2};
    public static final int[] WIND = {0x1F6B45, 0x2E8A57, 0x48A86A, 0x6CC584, 0x95DCA2, 0xBDEEC4, 0xDDF8E0, 0xF4FFF4};
    public static final int[] AIR = {0x8FA3B8, 0xA8BACB, 0xBFCEDB, 0xD3DFE8, 0xE2EBF2, 0xEEF4F8, 0xF7FAFC, 0xFFFFFF};
    /** 2.7.8: Kizaru's light (the Pika Pika no Mi): deep amber to gold to white. */
    public static final int[] LIGHT = {0x8A5A06, 0xB57A10, 0xE0A41C, 0xF7C935, 0xFFE05E, 0xFFEF9A, 0xFFF9D6, 0xFFFFFF};
    /** The palette the next puffs are cut from ({@link #BAND} unless a caller sets another for its own puffs, then puts it back). */
    static int[] palette = BAND;

    /** The next puffs in {@code bands} (one of {@link #BAND}, {@link #SMOKE}, {@link #WIND}, {@link #AIR}). */
    public static void palette(int[] bands) {
        palette = bands;
    }

    /** The band of {@code heat} at {@code alpha}. */
    public static int fire(double heat, double alpha) {
        int i = 0;
        while (i < EDGE.length && heat >= EDGE[i]) {
            i++;
        }
        return argb(alpha, BAND[i]);
    }

    public static int argb(double alpha, int rgb) {
        int a = (int) Math.round(Math.max(0.0, Math.min(1.0, alpha)) * 255.0);
        return a << 24 | rgb & 0xFFFFFF;
    }

    /** {@code a} to {@code b} by {@code t} (RGB only). */
    public static int mix(int a, int b, double t) {
        double u = Math.max(0.0, Math.min(1.0, t));
        double w = 1.0 - u;
        int r = (int) (((a >> 16) & 255) * w + ((b >> 16) & 255) * u + 0.5); // (never under 0: cut off after a half is rounded)
        int g = (int) (((a >> 8) & 255) * w + ((b >> 8) & 255) * u + 0.5);
        int bl = (int) ((a & 255) * w + (b & 255) * u + 0.5);
        return r << 16 | g << 8 | bl;
    }

    // ------------------------------------------------------------------------------------------------------ the spheres

    /** Unit icospheres: 20, 80, 320 and 1280 faces (their corners' directions, then their faces' corner indices). */
    static final float[][] DIRS = new float[4][];
    static final int[][] FACES = new int[4][];

    static {
        double t = (1.0 + Math.sqrt(5.0)) / 2.0;
        double[][] v = {{-1, t, 0}, {1, t, 0}, {-1, -t, 0}, {1, -t, 0}, {0, -1, t}, {0, 1, t}, {0, -1, -t}, {0, 1, -t}, {t, 0, -1},
            {t, 0, 1}, {-t, 0, -1}, {-t, 0, 1}};
        int[] f = {0, 11, 5, 0, 5, 1, 0, 1, 7, 0, 7, 10, 0, 10, 11, 1, 5, 9, 5, 11, 4, 11, 10, 2, 10, 7, 6, 7, 1, 8, 3, 9, 4, 3, 4, 2, 3, 2,
            6, 3, 6, 8, 3, 8, 9, 4, 9, 5, 2, 4, 11, 6, 2, 10, 8, 6, 7, 9, 8, 1};
        java.util.List<double[]> verts = new java.util.ArrayList<>();
        for (double[] p : v) {
            double l = Math.sqrt(p[0] * p[0] + p[1] * p[1] + p[2] * p[2]);
            verts.add(new double[] {p[0] / l, p[1] / l, p[2] / l});
        }
        int[] faces = f;
        for (int level = 0; level < 4; level++) {
            DIRS[level] = new float[verts.size() * 3];
            for (int i = 0; i < verts.size(); i++) {
                for (int k = 0; k < 3; k++) {
                    DIRS[level][i * 3 + k] = (float) verts.get(i)[k];
                }
            }
            FACES[level] = faces;
            if (level == 3) {
                break;
            }
            java.util.Map<Long, Integer> mid = new java.util.HashMap<>();
            int[] next = new int[faces.length * 4];
            int o = 0;
            for (int i = 0; i < faces.length; i += 3) {
                int a = faces[i];
                int b = faces[i + 1];
                int c = faces[i + 2];
                int ab = middle(verts, mid, a, b);
                int bc = middle(verts, mid, b, c);
                int ca = middle(verts, mid, c, a);
                int[] add = {a, ab, ca, b, bc, ab, c, ca, bc, ab, bc, ca};
                System.arraycopy(add, 0, next, o, 12);
                o += 12;
            }
            faces = next;
        }
    }

    static int middle(java.util.List<double[]> verts, java.util.Map<Long, Integer> mid, int a, int b) {
        long key = Math.min(a, b) * 100000L + Math.max(a, b);
        Integer known = mid.get(key);
        if (known != null) {
            return known;
        }
        double[] p = verts.get(a);
        double[] q = verts.get(b);
        double x = p[0] + q[0];
        double y = p[1] + q[1];
        double z = p[2] + q[2];
        double l = Math.sqrt(x * x + y * y + z * z);
        verts.add(new double[] {x / l, y / l, z / l});
        mid.put(key, verts.size() - 1);
        return verts.size() - 1;
    }

    // ------------------------------------------------------------------------------------------------------ noise

    /** A hash of a lattice point to -1..1. */
    static double hash(int x, int y, int z, int seed) {
        int h = x * 374761393 + y * 668265263 + z * 1274126177 + seed * 1442695041;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / (double) 0x7FFFFF - 1.0;
    }

    /** Smooth value noise, -1..1. */
    public static double noise(double x, double y, double z, int seed) {
        int ix = (int) Math.floor(x);
        int iy = (int) Math.floor(y);
        int iz = (int) Math.floor(z);
        double fx = x - ix;
        double fy = y - iy;
        double fz = z - iz;
        double u = fx * fx * (3 - 2 * fx);
        double v = fy * fy * (3 - 2 * fy);
        double w = fz * fz * (3 - 2 * fz);
        // the eight corners' hashes ({@link #hash}), the parts they share worked out once and scaled to -1..1 once at the end
        int h = ix * 374761393 + iy * 668265263 + iz * 1274126177 + seed * 1442695041;
        double a = lerp(u, mixed(h), mixed(h + 374761393));
        double b = lerp(u, mixed(h + 668265263), mixed(h + 668265263 + 374761393));
        h += 1274126177;
        double c = lerp(u, mixed(h), mixed(h + 374761393));
        double d = lerp(u, mixed(h + 668265263), mixed(h + 668265263 + 374761393));
        return lerp(w, lerp(v, a, b), lerp(v, c, d)) / 0x7FFFFF - 1.0;
    }

    /** The last steps of {@link #hash}, 0 to 0xFFFFFF. */
    private static int mixed(int sum) {
        int h = (sum ^ (sum >>> 13)) * 1274126177;
        return (h ^ h >>> 16) & 0xFFFFFF;
    }

    static double lerp(double t, double a, double b) {
        return a + (b - a) * t;
    }

    /** A number 0..1 for {@code i} under {@code seed} (the same every frame). */
    public static double rand(int seed, int i) {
        return (hash(i, i * 7 + 3, seed, seed ^ 0x5bd1e995) + 1.0) * 0.5;
    }

    // ------------------------------------------------------------------------------------------------------ scratch (render thread)

    static final double[] XYZ = new double[12];
    static final int[] ARGB = new int[4];
    /** As many corners as the finest sphere has. */
    static final int MOST = 642;
    static final double[] P = new double[MOST * 3];
    static final int[] C = new int[MOST];

    public static void tri(Sink sink, double[] p, int[] c, int a, int b, int d) {
        XYZ[0] = p[a * 3];
        XYZ[1] = p[a * 3 + 1];
        XYZ[2] = p[a * 3 + 2];
        XYZ[3] = p[b * 3];
        XYZ[4] = p[b * 3 + 1];
        XYZ[5] = p[b * 3 + 2];
        XYZ[6] = p[d * 3];
        XYZ[7] = p[d * 3 + 1];
        XYZ[8] = p[d * 3 + 2];
        XYZ[9] = XYZ[6];
        XYZ[10] = XYZ[7];
        XYZ[11] = XYZ[8];
        ARGB[0] = c[a];
        ARGB[1] = c[b];
        ARGB[2] = c[d];
        ARGB[3] = c[d];
        sink.quad(XYZ, ARGB);
    }

    public static void quad(Sink sink, double ax, double ay, double az, int ca, double bx, double by, double bz, int cb, double cx, double cy,
                     double cz, int cc, double dx, double dy, double dz, int cd) {
        XYZ[0] = ax;
        XYZ[1] = ay;
        XYZ[2] = az;
        XYZ[3] = bx;
        XYZ[4] = by;
        XYZ[5] = bz;
        XYZ[6] = cx;
        XYZ[7] = cy;
        XYZ[8] = cz;
        XYZ[9] = dx;
        XYZ[10] = dy;
        XYZ[11] = dz;
        ARGB[0] = ca;
        ARGB[1] = cb;
        ARGB[2] = cc;
        ARGB[3] = cd;
        sink.quad(XYZ, ARGB);
    }

    /** 2.7.6: how much detail the player's particle setting allows (1 all, 0.5 decreased, 0.25 minimal): the client sets it. */
    public static double quality = 1.0;

    /** The detail a sphere of {@code radius} at {@code distance} from the eye needs (0: 20 faces, 1: 80, 2: 320). */
    static int detail(double radius, double distance) {
        // 2.9.0 (the owner: "how laggy the game in general is"): 320 faces only for a puff filling a good part of the view, 80 for the
        // rest (0.06 and 0.012 before): the fire's own cel bands hide the facets
        double size = radius / Math.max(0.5, distance) * quality;
        return size > 0.16 ? 2 : size > 0.02 ? 1 : 0;
    }

    // ------------------------------------------------------------------------------------------------------ the primitives

    /** Where a flame's rim burns (yellow): every puff's outline is pulled toward it, whatever its heart. */
    public static final double RIM = 0.68;

    /**
     * One puff of fire at ({@code x}, {@code y}, {@code z}): {@code radius} across, moving along ({@code vx}, {@code vy}, {@code vz})
     * and drawn out behind by {@code stretch} (0 round, 1 a tear twice as long), its outline torn into tongues by {@code tongues}; its
     * heart at {@code heat}, its outline {@code rim} of the way to {@link #RIM} (the reference's yellow round red), a thin deep-red
     * line at the very edge when {@code outline}; {@code time} (ticks) rolls its noise, {@code seed} makes it its own. Every colour
     * band is cut out of the triangles along its edge, so the bands are flat and sharp as the anime's, never a smear.
     */
    public static void puff(Sink sink, double x, double y, double z, double radius, double vx, double vy, double vz, double stretch,
                            double tongues, double heat, double rim, boolean outline, double alpha, double time, int seed) {
        if (radius < 0.02 || alpha < 0.004) {
            return;
        }
        double dist = Math.sqrt(x * x + y * y + z * z);
        if (dist < radius * 1.1) {
            return; // the eye in the fire: drawn, it would fill the view with one flat colour
        }
        // 2.7.7: right by the eye (first person, a shot just out of the mouth) a puff is never wider than a sixth of its distance (20
        // degrees of the view), so the fire never buries the crosshair
        radius = Math.min(radius, dist / 6.0);
        int level = detail(radius, dist);
        float[] dirs = DIRS[level];
        int[] faces = FACES[level];
        int n = dirs.length / 3;
        double vl = Math.sqrt(vx * vx + vy * vy + vz * vz);
        double ux = vl > 1.0E-6 ? vx / vl : 0.0;
        double uy = vl > 1.0E-6 ? vy / vl : 0.0;
        double uz = vl > 1.0E-6 ? vz / vl : 0.0;
        double ox = rand(seed, 1) * 50.0;
        double oy = rand(seed, 2) * 50.0;
        double oz = rand(seed, 3) * 50.0;
        double roll = time * 0.13;
        for (int i = 0; i < n; i++) {
            double dx = dirs[i * 3];
            double dy = dirs[i * 3 + 1];
            double dz = dirs[i * 3 + 2];
            double big = noise(dx * 1.4 + ox, dy * 1.4 + oy - roll, dz * 1.4 + oz, seed);
            double back = -(dx * ux + dy * uy + dz * uz);
            boolean drawn = back > 0.0 && stretch > 0.0;
            double ridge = tongues == 0.0 && !drawn ? 0.0
                : 1.0 - Math.abs(noise(dx * 2.6 + oz, dy * 2.6 + ox - roll * 1.8, dz * 2.6 + oy, seed + 17));
            double r = radius * (0.8 + 0.26 * big + tongues * ridge * ridge * ridge);
            if (drawn) {
                r *= 1.0 + stretch * back * back * (0.6 + 0.8 * ridge * ridge);
            }
            double px = x + dx * r;
            double py = y + dy * r;
            double pz = z + dz * r;
            P[i * 3] = px;
            P[i * 3 + 1] = py;
            P[i * 3 + 2] = pz;
            double el = Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
            double facing = -(dx * px + dy * py + dz * pz) / el;
            double edge = 1.0 - Math.min(1.0, Math.abs(facing));
            double pull = rim == 0.0 ? 0.0 : edge > PULLED ? rim : rim * Math.min(1.0, Math.pow(edge, 1.4) * 1.6);
            double h = heat + (RIM - heat) * pull + 0.16 * big;
            if (outline && edge > 0.94 && heat < 0.86) {
                h = 0.15; // the dark red line round a spent flame
            }
            H[i] = h;
            K[i] = band(h);
        }
        for (int f = 0; f < faces.length; f += 3) {
            banded(sink, faces[f], faces[f + 1], faces[f + 2], alpha);
        }
    }

    /**
     * 3.1.3: a lump of magma (the Magu fruit, magu/MaguArt; refs docs/handoff/magu-ref 14, 19, 37: orange-red with yellow-white hot spots,
     * darker lines and plates of crust over it): as {@link #puff}, its heat {@code heat} flat (no shading by the view), mottled by the
     * noise into hot spots and crust ({@code crust}: how much of it is crust, 0 none to 1 thick). Drawn in the current palette (MaguArt
     * sets its own).
     */
    public static void lump(Sink sink, double x, double y, double z, double radius, double vx, double vy, double vz, double stretch, double heat,
                            double crust, double alpha, double time, int seed) {
        if (radius < 0.02 || alpha < 0.004) {
            return;
        }
        double dist = Math.sqrt(x * x + y * y + z * z);
        if (dist < radius * 1.1) {
            return;
        }
        radius = Math.min(radius, dist / 5.0);
        // its crust lines cut many band pieces: 80 faces unless it is a big lump filling the view
        int level = Math.min(detail(radius, dist), radius > 1.2 ? 2 : 1);
        float[] dirs = DIRS[level];
        int[] faces = FACES[level];
        int n = dirs.length / 3;
        double vl = Math.sqrt(vx * vx + vy * vy + vz * vz);
        double ux = vl > 1.0E-6 ? vx / vl : 0.0;
        double uy = vl > 1.0E-6 ? vy / vl : 0.0;
        double uz = vl > 1.0E-6 ? vz / vl : 0.0;
        double ox = rand(seed, 1) * 50.0;
        double oy = rand(seed, 2) * 50.0;
        double oz = rand(seed, 3) * 50.0;
        double roll = time * 0.06;
        double line = 1.0 - 0.17 * crust;
        for (int i = 0; i < n; i++) {
            double dx = dirs[i * 3];
            double dy = dirs[i * 3 + 1];
            double dz = dirs[i * 3 + 2];
            double big = noise(dx * 1.3 + ox, dy * 1.3 + oy - roll, dz * 1.3 + oz, seed);
            double fine = noise(dx * 2.8 + oz, dy * 2.8 + ox - roll * 1.4, dz * 2.8 + oy, seed + 17);
            double r = radius * (0.88 + 0.18 * big);
            double back = -(dx * ux + dy * uy + dz * uz);
            if (back > 0.0 && stretch > 0.0) {
                r *= 1.0 + stretch * back * back;
            }
            double px = x + dx * r;
            double py = y + dy * r;
            double pz = z + dz * r;
            P[i * 3] = px;
            P[i * 3 + 1] = py;
            P[i * 3 + 2] = pz;
            double el = Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
            double facing = Math.min(1.0, Math.abs((dx * px + dy * py + dz * pz) / el));
            // flat as the anime draws it: one orange, yellow-white where the noise swells (its hot spots), red-brown plates of crust
            // where it sinks and along the fine noise's zero lines, no shading by the view (heat is cut into bands linearly across each
            // face, so every step is kept to a neighbouring band or two: never a ring of every band at an outline)
            double h = heat - 0.1 + 0.1 * big + (big > 0.5 ? 0.12 : 0.0) - (big < -0.45 ? 0.26 * crust : 0.0);
            if (1.0 - Math.abs(fine) > line) {
                h -= 0.22 * crust;
            }
            H[i] = h;
            K[i] = band(h);
        }
        for (int f = 0; f < faces.length; f += 3) {
            banded(sink, faces[f], faces[f + 1], faces[f + 2], alpha);
        }
    }

    /** How far round a puff ({@link #puff}: 1 at its outline) its colour is wholly pulled to the rim's: pow(edge, 1.4) * 1.6 is 1 there. */
    private static final double PULLED = 0.715;
    /** Each corner's heat and the band it lies in. */
    static final double[] H = new double[MOST];
    static final int[] K = new int[MOST];
    /** A face's corners as it is cut (x, y, z, heat each), and the piece that is left of it. */
    static final double[] POLY = new double[8 * 4];
    static final double[] CLIP = new double[8 * 4];
    static final double[] CUT = new double[8 * 4];

    static int band(double heat) {
        int i = 0;
        while (i < EDGE.length && heat >= EDGE[i]) {
            i++;
        }
        return i;
    }

    /** One face of a puff, cut along the band edges its heat crosses (heat is linear over a face), each piece in its band's colour. */
    static void banded(Sink sink, int a, int b, int c, double alpha) {
        int ba = K[a];
        int bb = K[b];
        int bc = K[c];
        if (ba == bb && bb == bc) {
            int col = argb(alpha, palette[ba]);
            C[a] = col;
            C[b] = col;
            C[c] = col;
            tri(sink, P, C, a, b, c);
            return;
        }
        int lo = Math.min(ba, Math.min(bb, bc));
        int hi = Math.max(ba, Math.max(bb, bc));
        corner(0, a);
        corner(1, b);
        corner(2, c);
        for (int k = lo; k <= hi; k++) {
            // the face's part in this band: over its lower edge, under its upper one (what lies in no band is never cut)
            double[] p = POLY;
            int m = 3;
            if (k > lo) {
                m = clip(p, CLIP, m, EDGE[k - 1], true);
                p = CLIP;
            }
            if (k < hi && m >= 3) {
                m = clip(p, CUT, m, EDGE[k], false);
                p = CUT;
            }
            if (m < 3) {
                continue;
            }
            int col = argb(alpha, palette[k]);
            for (int i = 1; i + 1 < m; i += 2) {
                int j = Math.min(i + 2, m - 1);
                quad(sink, p[0], p[1], p[2], col, p[i * 4], p[i * 4 + 1], p[i * 4 + 2], col, p[(i + 1) * 4], p[(i + 1) * 4 + 1], p[(i + 1) * 4 + 2],
                    col, p[j * 4], p[j * 4 + 1], p[j * 4 + 2], col);
            }
        }
    }

    private static void corner(int v, int i) {
        POLY[v * 4] = P[i * 3];
        POLY[v * 4 + 1] = P[i * 3 + 1];
        POLY[v * 4 + 2] = P[i * 3 + 2];
        POLY[v * 4 + 3] = H[i];
    }

    /** {@code from}'s first {@code m} corners kept where heat is over (or under) {@code edge}, into {@code to}; returns how many are left. */
    static int clip(double[] from, double[] to, int m, double edge, boolean over) {
        int out = 0;
        double hi = from[3];
        boolean in = over ? hi >= edge : hi < edge;
        for (int i = 0; i < m; i++) {
            int a = i * 4;
            int b = i + 1 == m ? 0 : a + 4;
            double hj = from[b + 3];
            boolean jin = over ? hj >= edge : hj < edge;
            if (in) {
                to[out] = from[a];
                to[out + 1] = from[a + 1];
                to[out + 2] = from[a + 2];
                to[out + 3] = hi;
                out += 4;
            }
            if (in != jin) {
                double t = (edge - hi) / (hj - hi);
                to[out] = from[a] + (from[b] - from[a]) * t;
                to[out + 1] = from[a + 1] + (from[b + 1] - from[a + 1]) * t;
                to[out + 2] = from[a + 2] + (from[b + 2] - from[a + 2]) * t;
                to[out + 3] = hi + (hj - hi) * t;
                out += 4;
            }
            hi = hj;
            in = jin;
        }
        return out >> 2;
    }

    /** A soft-edged ball in one colour: {@code centre} alpha in its middle, {@code rim} alpha at its outline (a shock shell: rim > centre). */
    public static void shell(Sink sink, double x, double y, double z, double radius, int rgb, double centre, double rim) {
        shell(sink, x, y, z, radius, rgb, centre, rim, false);
    }

    /** The same for a shock dome filling the view (the Bajrang Gun's): its bright rim round, not a polygon, at full quality. */
    public static void vast(Sink sink, double x, double y, double z, double radius, int rgb, double centre, double rim) {
        shell(sink, x, y, z, radius, rgb, centre, rim, true);
    }

    private static void shell(Sink sink, double x, double y, double z, double radius, int rgb, double centre, double rim, boolean vast) {
        if (radius < 0.02 || Math.max(centre, rim) < 0.004) {
            return;
        }
        double dist = Math.sqrt(x * x + y * y + z * z);
        // a glow (clear at its rim) never shows its outline: 80 faces do; a shock shell (bright rim) needs the round outline
        int level = rim > centre || radius > 5.0 ? detail(radius, dist) : Math.min(1, detail(radius, dist));
        if (vast && level == 2 && radius > 20.0 && quality > 0.6) {
            level = 3;
        }
        float[] dirs = DIRS[level];
        int[] faces = FACES[level];
        int n = dirs.length / 3;
        for (int i = 0; i < n; i++) {
            double dx = dirs[i * 3];
            double dy = dirs[i * 3 + 1];
            double dz = dirs[i * 3 + 2];
            double px = x + dx * radius;
            double py = y + dy * radius;
            double pz = z + dz * radius;
            P[i * 3] = px;
            P[i * 3 + 1] = py;
            P[i * 3 + 2] = pz;
            double el = Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
            double facing = Math.min(1.0, Math.abs((dx * px + dy * py + dz * pz) / el));
            double edge = 1.0 - facing;
            // a shock shell's rim lights only at the outline; a glow thins all the way out from its middle (never a disc)
            C[i] = argb(rim > centre ? centre + (rim - centre) * edge * edge * edge : rim + (centre - rim) * facing * facing * facing, rgb);
        }
        for (int f = 0; f < faces.length; f += 3) {
            tri(sink, P, C, faces[f], faces[f + 1], faces[f + 2]);
        }
    }

    /**
     * A solid ball of toon smoke: billowed by {@code lobes} (0 round, 0.3 a cauliflower), lit from above through three soft tones
     * ({@code light}, {@code mid}, {@code shade}), rolling with {@code time}. It never thins: a puff goes by shrinking.
     */
    public static void cloud(Sink sink, double x, double y, double z, double radius, double lobes, int light, int mid, int shade, double alpha,
                             double time, int seed) {
        double dist = Math.sqrt(x * x + y * y + z * z);
        if (radius < 0.015 || alpha < 0.004 || dist < radius * 1.15) {
            return;
        }
        double size = radius / Math.max(0.5, dist) * quality;
        int level = size > 0.03 ? 2 : size > 0.008 ? 1 : 0;
        float[] dirs = DIRS[level];
        int[] faces = FACES[level];
        int n = dirs.length / 3;
        double ox = rand(seed, 1) * 50.0;
        double oy = rand(seed, 2) * 50.0;
        double oz = rand(seed, 3) * 50.0;
        double roll = time * 0.05;
        for (int i = 0; i < n; i++) {
            double dx = dirs[i * 3];
            double dy = dirs[i * 3 + 1];
            double dz = dirs[i * 3 + 2];
            double bump = Math.abs(noise(dx * 1.9 + ox, dy * 1.9 + oy - roll, dz * 1.9 + oz, seed));
            double r = radius * (1.0 - lobes * 0.35 + lobes * bump);
            P[i * 3] = x + dx * r;
            P[i * 3 + 1] = y + dy * r;
            P[i * 3 + 2] = z + dz * r;
            // the hollows between the billows lie in shade
            double lit = 0.5 + 0.5 * (dy * 0.85 + dx * 0.3 - dz * 0.25) + (bump - 0.4) * lobes * 1.2;
            double up = Math.max(0.0, Math.min(1.0, (lit - 0.46) / 0.22));
            double low = Math.max(0.0, Math.min(1.0, (lit - 0.1) / 0.24));
            C[i] = argb(alpha, mix(mix(shade, mid, low * low * (3.0 - 2.0 * low)), light, up * up * (3.0 - 2.0 * up)));
        }
        for (int f = 0; f < faces.length; f += 3) {
            tri(sink, P, C, faces[f], faces[f + 1], faces[f + 2]);
        }
    }

    /** Two unit vectors square to {@code (ux, uy, uz)} (unit) into {@code out} (6). */
    public static void basis(double ux, double uy, double uz, double[] out) {
        double ax = Math.abs(uy) < 0.9 ? 0.0 : 1.0;
        double ay = Math.abs(uy) < 0.9 ? 1.0 : 0.0;
        double sx = uy * 0.0 - uz * ay;
        double sy = uz * ax - ux * 0.0;
        double sz = ux * ay - uy * ax;
        double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
        sx /= sl;
        sy /= sl;
        sz /= sl;
        out[0] = sx;
        out[1] = sy;
        out[2] = sz;
        out[3] = uy * sz - uz * sy;
        out[4] = uz * sx - ux * sz;
        out[5] = ux * sy - uy * sx;
    }

    static final double[] B = new double[6];
    static final double[] RING_A = new double[3 * 49];
    static final double[] RING_B = new double[3 * 49];

    /**
     * A crescent ribbon round ({@code ux}, {@code uy}, {@code uz}) (unit): {@code radius} out, {@code width} wide at its middle and
     * nothing at its ends, from {@code start} through {@code sweep} radians, leaning {@code lean} along the axis at its ends (a shock
     * arc: the white slashes round the breath in the reference).
     */
    public static void arc(Sink sink, double x, double y, double z, double ux, double uy, double uz, double radius, double width, double start,
                           double sweep, double lean, int rgb, double alpha) {
        if (alpha < 0.004 || radius < 0.02) {
            return;
        }
        basis(ux, uy, uz, B);
        int steps = Math.max(6, Math.min(48, (int) (Math.abs(sweep) * radius * 2.0 / Math.max(0.5, Math.sqrt(x * x + y * y + z * z) * 0.06))));
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            double a = start + sweep * t;
            double cos = Math.cos(a);
            double sin = Math.sin(a);
            double ox = B[0] * cos + B[3] * sin;
            double oy = B[1] * cos + B[4] * sin;
            double oz = B[2] * cos + B[5] * sin;
            double w = width * Math.sin(Math.PI * t);
            double along = lean * (2.0 * t - 1.0) * (2.0 * t - 1.0);
            double inner = radius - w * 0.5;
            double outer = radius + w * 0.5;
            RING_A[i * 3] = x + ox * inner + ux * along;
            RING_A[i * 3 + 1] = y + oy * inner + uy * along;
            RING_A[i * 3 + 2] = z + oz * inner + uz * along;
            RING_B[i * 3] = x + ox * outer + ux * along;
            RING_B[i * 3 + 1] = y + oy * outer + uy * along;
            RING_B[i * 3 + 2] = z + oz * outer + uz * along;
        }
        int c = argb(alpha, rgb);
        int fade = argb(alpha * 0.25, rgb);
        for (int i = 0; i < steps; i++) {
            int j = i + 1;
            quad(sink, RING_A[i * 3], RING_A[i * 3 + 1], RING_A[i * 3 + 2], fade, RING_B[i * 3], RING_B[i * 3 + 1], RING_B[i * 3 + 2], c,
                RING_B[j * 3], RING_B[j * 3 + 1], RING_B[j * 3 + 2], c, RING_A[j * 3], RING_A[j * 3 + 1], RING_A[j * 3 + 2], fade);
        }
    }

    /**
     * A ring of shock round ({@code ux}, {@code uy}, {@code uz}) (unit): a band {@code width} wide at {@code radius}, its middle at
     * {@code alpha} and both edges clear, its outer edge {@code rise} further along the axis (a low cone, so it is never a flat line).
     */
    public static void ring(Sink sink, double x, double y, double z, double ux, double uy, double uz, double radius, double width, double rise,
                            int rgb, double alpha) {
        if (alpha < 0.004 || radius < 0.02) {
            return;
        }
        basis(ux, uy, uz, B);
        int steps = Math.max(10, Math.min(48, (int) (radius * 6.0 / Math.max(0.5, Math.sqrt(x * x + y * y + z * z) * 0.05))));
        int mid = argb(alpha, rgb);
        int clear = argb(0.0, rgb);
        double r0 = Math.max(0.0, radius - width * 0.5);
        double r2 = radius + width * 0.5;
        for (int i = 0; i < steps; i++) {
            double a0 = i * Math.PI * 2.0 / steps;
            double a1 = (i + 1) * Math.PI * 2.0 / steps;
            double c0 = Math.cos(a0);
            double s0 = Math.sin(a0);
            double c1 = Math.cos(a1);
            double s1 = Math.sin(a1);
            double ax = B[0] * c0 + B[3] * s0;
            double ay = B[1] * c0 + B[4] * s0;
            double az = B[2] * c0 + B[5] * s0;
            double bx = B[0] * c1 + B[3] * s1;
            double by = B[1] * c1 + B[4] * s1;
            double bz = B[2] * c1 + B[5] * s1;
            double h1 = rise * 0.5;
            quad(sink, x + ax * r0, y + ay * r0, z + az * r0, clear, x + ax * radius + ux * h1, y + ay * radius + uy * h1,
                z + az * radius + uz * h1, mid, x + bx * radius + ux * h1, y + by * radius + uy * h1, z + bz * radius + uz * h1, mid,
                x + bx * r0, y + by * r0, z + bz * r0, clear);
            quad(sink, x + ax * radius + ux * h1, y + ay * radius + uy * h1, z + az * radius + uz * h1, mid, x + ax * r2 + ux * rise,
                y + ay * r2 + uy * rise, z + az * r2 + uz * rise, clear, x + bx * r2 + ux * rise, y + by * r2 + uy * rise,
                z + bz * r2 + uz * rise, clear, x + bx * radius + ux * h1, y + by * radius + uy * h1, z + bz * radius + uz * h1, mid);
        }
    }

    /**
     * A beam of light from ({@code x}, {@code y}, {@code z}) along ({@code ux}, {@code uy}, {@code uz}) (unit), {@code length} long
     * and {@code width} wide: two crossed blades, cut into {@code dashes} dashes (0: whole), bright at its root, clear at its tip.
     */
    public static void ray(Sink sink, double x, double y, double z, double ux, double uy, double uz, double length, double width, int dashes,
                           double phase, int rgb, double alpha) {
        if (alpha < 0.004 || length < 0.05) {
            return;
        }
        basis(ux, uy, uz, B);
        int pieces = Math.max(1, dashes);
        for (int d = 0; d < pieces; d++) {
            double t0 = (d + (dashes > 0 ? (phase % 1.0 + 1.0) % 1.0 * 0.5 : 0.0)) / pieces;
            double t1 = Math.min(1.0, t0 + (dashes > 0 ? 0.55 / pieces : 1.0 / pieces));
            if (t0 >= 1.0) {
                continue;
            }
            double a0 = alpha * (1.0 - t0);
            double a1 = alpha * (1.0 - t1);
            double w0 = width * (1.0 - 0.6 * t0);
            double w1 = width * (1.0 - 0.6 * t1);
            double px = x + ux * length * t0;
            double py = y + uy * length * t0;
            double pz = z + uz * length * t0;
            double qx = x + ux * length * t1;
            double qy = y + uy * length * t1;
            double qz = z + uz * length * t1;
            for (int side = 0; side < 2; side++) {
                double sx = B[side * 3];
                double sy = B[side * 3 + 1];
                double sz = B[side * 3 + 2];
                int c0 = argb(a0, rgb);
                int c1 = argb(a1, rgb);
                quad(sink, px - sx * w0, py - sy * w0, pz - sz * w0, argb(0.0, rgb), px, py, pz, c0, qx, qy, qz, c1, qx - sx * w1,
                    qy - sy * w1, qz - sz * w1, argb(0.0, rgb));
                quad(sink, px, py, pz, c0, px + sx * w0, py + sy * w0, pz + sz * w0, argb(0.0, rgb), qx + sx * w1, qy + sy * w1,
                    qz + sz * w1, argb(0.0, rgb), qx, qy, qz, c1);
            }
        }
    }

    /**
     * A 3D spark: a long thin double pyramid at ({@code x}, {@code y}, {@code z}) pointing along its motion ({@code vx}, {@code vy},
     * {@code vz}), {@code length} long (its head white, its tail {@code rgb} and clear).
     */
    public static void streak(Sink sink, double x, double y, double z, double vx, double vy, double vz, double length, double width, int rgb,
                              double alpha) {
        double vl = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (vl < 1.0E-6 || alpha < 0.004) {
            return;
        }
        double ux = vx / vl;
        double uy = vy / vl;
        double uz = vz / vl;
        basis(ux, uy, uz, B);
        double hx = x + ux * length * 0.25;
        double hy = y + uy * length * 0.25;
        double hz = z + uz * length * 0.25;
        double tx = x - ux * length * 0.75;
        double ty = y - uy * length * 0.75;
        double tz = z - uz * length * 0.75;
        int head = argb(alpha, 0xFFFDF2);
        int tail = argb(0.0, rgb);
        int mid = argb(alpha, rgb);
        // 3.4.8: the four corners round its middle in a reused array (it allocated five arrays a spark, every frame)
        double[] ring = STREAK_RING;
        for (int k = 0; k < 4; k++) {
            // the four quarter turns: cos and sin of 0, 90, 180 and 270 degrees
            double c = k == 0 ? 1.0 : k == 2 ? -1.0 : 0.0;
            double sn = k == 1 ? 1.0 : k == 3 ? -1.0 : 0.0;
            ring[k * 3] = x + (B[0] * c + B[3] * sn) * width;
            ring[k * 3 + 1] = y + (B[1] * c + B[4] * sn) * width;
            ring[k * 3 + 2] = z + (B[2] * c + B[5] * sn) * width;
        }
        for (int k = 0; k < 4; k++) {
            int a = k * 3;
            int b = ((k + 1) % 4) * 3;
            quad(sink, hx, hy, hz, head, ring[a], ring[a + 1], ring[a + 2], mid, ring[b], ring[b + 1], ring[b + 2], mid, ring[b], ring[b + 1],
                ring[b + 2], mid);
            quad(sink, tx, ty, tz, tail, ring[b], ring[b + 1], ring[b + 2], mid, ring[a], ring[a + 1], ring[a + 2], mid, ring[a], ring[a + 1],
                ring[a + 2], mid);
        }
    }

    static final double[] STREAK_RING = new double[12];
    static final double[] SHARD_CORNERS = new double[24];
    static final int[][] SHARD_SIDES = {{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}};
    static final int TUBE_AROUND = 12;
    /** The ways round a tube, the same for every one. */
    private static final double[] TUBE_COS = new double[TUBE_AROUND];
    private static final double[] TUBE_SIN = new double[TUBE_AROUND];

    static {
        for (int i = 0; i < TUBE_AROUND; i++) {
            TUBE_COS[i] = Math.cos(i * Math.PI * 2.0 / TUBE_AROUND);
            TUBE_SIN[i] = Math.sin(i * Math.PI * 2.0 / TUBE_AROUND);
        }
    }

    static final double[] TUBE_A = new double[TUBE_AROUND * 3];
    static final double[] TUBE_B = new double[TUBE_AROUND * 3];
    static final int[] TUBE_CA = new int[TUBE_AROUND];
    static final int[] TUBE_CB = new int[TUBE_AROUND];

    /** A rock torn loose: a rough box {@code size} across at ({@code x}, {@code y}, {@code z}), turned by {@code spin}, lit from above. */
    public static void shard(Sink sink, double x, double y, double z, double size, double spin, int seed, int rgb, double alpha) {
        if (alpha < 0.004 || size < 0.02) {
            return;
        }
        double[] c = SHARD_CORNERS; // 3.4.8: reused (render thread only), no allocation a rock a frame
        double a = spin + rand(seed, 5) * 6.28;
        double b = spin * 0.7 + rand(seed, 6) * 6.28;
        double ca = Math.cos(a);
        double sa = Math.sin(a);
        double cb = Math.cos(b);
        double sb = Math.sin(b);
        for (int k = 0; k < 8; k++) {
            double px = ((k & 1) == 0 ? -0.5 : 0.5) * size * (0.7 + 0.6 * rand(seed, 10 + k));
            double py = ((k & 2) == 0 ? -0.5 : 0.5) * size * (0.5 + 0.5 * rand(seed, 20 + k));
            double pz = ((k & 4) == 0 ? -0.5 : 0.5) * size * (0.7 + 0.6 * rand(seed, 30 + k));
            double qx = px * ca - pz * sa;
            double qz = px * sa + pz * ca;
            double qy = py * cb - qz * sb;
            qz = py * sb + qz * cb;
            c[k * 3] = x + qx;
            c[k * 3 + 1] = y + qy;
            c[k * 3 + 2] = z + qz;
        }
        for (int[] s : SHARD_SIDES) {
            double ex = c[s[1] * 3] - c[s[0] * 3];
            double ey = c[s[1] * 3 + 1] - c[s[0] * 3 + 1];
            double ez = c[s[1] * 3 + 2] - c[s[0] * 3 + 2];
            double fx = c[s[3] * 3] - c[s[0] * 3];
            double fy = c[s[3] * 3 + 1] - c[s[0] * 3 + 1];
            double fz = c[s[3] * 3 + 2] - c[s[0] * 3 + 2];
            double ny = ez * fx - ex * fz;
            double nl = Math.sqrt(Math.pow(ey * fz - ez * fy, 2) + ny * ny + Math.pow(ex * fy - ey * fx, 2));
            double lit = 0.55 + 0.45 * Math.abs(ny / Math.max(1.0E-9, nl));
            int shade = mix(0, rgb, lit);
            int col = argb(alpha, shade);
            quad(sink, c[s[0] * 3], c[s[0] * 3 + 1], c[s[0] * 3 + 2], col, c[s[1] * 3], c[s[1] * 3 + 1], c[s[1] * 3 + 2], col, c[s[2] * 3],
                c[s[2] * 3 + 1], c[s[2] * 3 + 2], col, c[s[3] * 3], c[s[3] * 3 + 1], c[s[3] * 3 + 2], col);
        }
    }

    /**
     * A tube from A to B, {@code ra} round at A and {@code rb} at B, its colour {@code ca} to {@code cb} along it, its rim {@code rim}
     * of the way to {@code edge} (a white-hot core with a yellow skin), wobbling by {@code wobble} of its radius as {@code time} runs.
     */
    public static void tube(Sink sink, double ax, double ay, double az, double bx, double by, double bz, double ra, double rb, int ca, int cb,
                            int edge, double rim, double alpha, double wobble, double time, int seed) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-4 || alpha < 0.004) {
            return;
        }
        double ux = dx / len;
        double uy = dy / len;
        double uz = dz / len;
        basis(ux, uy, uz, B);
        int around = TUBE_AROUND;
        int along = Math.max(2, Math.min(24, (int) (len / 1.2)));
        // 3.4.8: two rings swapped back and forth in reused arrays (render thread only): no allocation a tube a frame
        double[] prev = TUBE_A;
        int[] prevC = TUBE_CA;
        double[] cur = TUBE_B;
        int[] curC = TUBE_CB;
        for (int j = 0; j <= along; j++) {
            double t = j / (double) along;
            double r = ra + (rb - ra) * t;
            double cx = ax + dx * t;
            double cy = ay + dy * t;
            double cz = az + dz * t;
            int base = mix(ca, cb, t);
            for (int i = 0; i < around; i++) {
                double cos = TUBE_COS[i];
                double sin = TUBE_SIN[i];
                double ox = B[0] * cos + B[3] * sin;
                double oy = B[1] * cos + B[4] * sin;
                double oz = B[2] * cos + B[5] * sin;
                double rr = wobble == 0.0 ? r : r * (1.0 + wobble * noise(cos * 1.3 + 7.0, sin * 1.3, t * len * 0.35 - time * 0.45, seed));
                double px = cx + ox * rr;
                double py = cy + oy * rr;
                double pz = cz + oz * rr;
                cur[i * 3] = px;
                cur[i * 3 + 1] = py;
                cur[i * 3 + 2] = pz;
                double el = Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
                double facing = Math.min(1.0, Math.abs((ox * px + oy * py + oz * pz) / el));
                double e = 1.0 - facing;
                curC[i] = argb(alpha, e * e > 1.0 - rim ? edge : base);
            }
            if (j > 0) {
                for (int i = 0; i < around; i++) {
                    int k = (i + 1) % around;
                    quad(sink, prev[i * 3], prev[i * 3 + 1], prev[i * 3 + 2], prevC[i], prev[k * 3], prev[k * 3 + 1], prev[k * 3 + 2], prevC[k],
                        cur[k * 3], cur[k * 3 + 1], cur[k * 3 + 2], curC[k], cur[i * 3], cur[i * 3 + 1], cur[i * 3 + 2], curC[i]);
                }
            }
            double[] swap = prev;
            prev = cur;
            cur = swap;
            int[] swapC = prevC;
            prevC = curC;
            curC = swapC;
        }
    }

    private FireMesh() {
    }
}
