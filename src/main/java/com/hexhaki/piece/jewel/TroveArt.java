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
package com.hexhaki.piece.jewel;

import static com.hexhaki.piece.jewel.Smith.DISC;
import static com.hexhaki.piece.jewel.Smith.GOLD;
import static com.hexhaki.piece.jewel.Smith.LOZENGE;
import static com.hexhaki.piece.jewel.Smith.OLD_GOLD;
import static com.hexhaki.piece.jewel.Smith.PEARL;
import static com.hexhaki.piece.jewel.Smith.ROUND;

import com.hexhaki.piece.armor.ClothDrape;
import com.hexhaki.piece.armor.ClothGeo;
import com.hexhaki.piece.cosy.DuoProps.Paint;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The ten named treasures as they are worn (pure): each modelled on the goldsmith's bench ({@link Smith}) in the frame of the part that wears it, in
 * model pixels (a head is 8 wide with its chin at 0 and its crown at -8; the trunk's shoulders are at 0, its back at 2; an arm's top is at -2).
 * What moves on one (a halo's turn, a tentacle's wave, embers that rise) comes round again after {@link #loop} seconds and is worked out in
 * {@link #STEPS} steps kept for good, the frames between two of them half of each: drawing one costs what drawing a crown costs.
 */
public final class TroveArt {
    /** How many meshes a loop is made of; the last leads to one more, the loop's end: the first's picture, each part of it where the one before it was. */
    static final int STEPS = 24;
    private static final int KEPT = 320;

    private static final int[] STRAW = {0xF6E3AC, 0xE2C278, 0xC49C50, 0x946E34, 0x5C4220};
    private static final int[] STRAW_DARK = {0xE0C482, 0xC49E54, 0xA27C3A, 0x775628, 0x493318};
    private static final int[] CHAR = {0x8E7F70, 0x5E4F43, 0x40332B, 0x281F1A, 0x15100D};
    private static final int[] CORD = {0xE2606A, 0xBC2E3C, 0x8E1C2A, 0x62111C, 0x3A0810};
    private static final int[] EMBER = {0xFFF29A, 0xFFD52B, 0xFFA215, 0xF5651A, 0xD8301A};
    private static final int[] SUN = {0xFFFBE0, 0xFFEE9E, 0xFFDA55, 0xFFC02C, 0xF39A18};
    private static final int[] CORAL = {0xFFD2C4, 0xFF8E7C, 0xE85A54, 0xB03A40, 0x6E2230};
    private static final int[] SEA_BRONZE = {0xD8FFF0, 0x7FE0C6, 0x3EB09A, 0x23786E, 0x124A48};
    private static final int[] SEA_GLASS = {0xEFFFFF, 0xA8F4F0, 0x5AD6DA, 0x2A9FB2, 0x176A84};
    private static final int[] LACQUER = {0xFFB4A0, 0xF0503C, 0xC82A22, 0x8E1618, 0x540A10};
    private static final int[] BONE = {0xFFFBEA, 0xF1E3C0, 0xD6BF92, 0xA98E64, 0x6E5A3E};
    private static final int[] INK = {0x6A6470, 0x3A3540, 0x241F28, 0x151218, 0x09070B};
    private static final int[] TYRANT = {0xFF9C84, 0xC8342C, 0x8C1720, 0x560C18, 0x2C060E};
    private static final int[] FUR = {0xE6EEF6, 0xB4C2D2, 0x8595AA, 0x5C6B82, 0x374256};
    private static final int[] FUR_DARK = {0xB9C6D6, 0x8494A8, 0x5E6D84, 0x404C62, 0x262E40};
    private static final int[] SPARK = {0xFFFFFF, 0xE6F6FF, 0xB6E4FF, 0x86CCFF, 0x5AAEFF};
    private static final int[] ENAMEL = {0xCFE6FF, 0x6FA8F0, 0x3570CC, 0x1E4694, 0x122A60};
    private static final int[] NIGHT = {0x8A6CB8, 0x54397E, 0x382456, 0x231638, 0x120A20};
    private static final int[] VEIL = {0x7A4FB4, 0x5A3390, 0x43246E, 0x301A52, 0x1E1036};
    private static final int[] VEIN = {0xF6E6FF, 0xDDB2FF, 0xB97CFF, 0x9556EA, 0x7038C0};
    private static final int[] SQUID = {0xF2C8FF, 0xC583E8, 0x9550C4, 0x673394, 0x3E1D62};
    private static final int[] SUCKER = {0xFFF4FA, 0xFFD8EA, 0xF4B4D2, 0xD48AB2, 0x9C5E88};
    private static final int[] WHITE = {0xFFFFFF, 0xFFFFFF, 0xF2F4FA, 0xD6DCEA, 0xAEB8CE};

    private TroveArt() {
    }

    /** What it is worn with this frame: the seconds of its own clock, how far the dragon's eye is open (0 to 1), and how far the arms are thrown back (radians). */
    public record Now(double time, double open, double back) {
        public static final Now STILL = new Now(0.0, 0.0, 0.0);
    }

    // ================================================================================================================ laid on somebody

    private record Key(Trove trove, int part, int a, int b, int c, int d, int e, int step) {
    }

    private static final Map<Key, JewelMesh> MADE = new LinkedHashMap<>(64, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Key, JewelMesh> eldest) {
            return this.size() > KEPT;
        }
    };

    private static synchronized JewelMesh made(Key key, java.util.function.Consumer<Paint> art) {
        JewelMesh kept = MADE.get(key);
        if (kept == null) {
            kept = JewelMesh.of(art);
            MADE.put(key, kept);
        }
        return kept;
    }

    /** After how many seconds what moves on {@code t} is where it was; 0: nothing on it does. */
    static double loop(Trove t) {
        return switch (t) {
            case HALO -> 10.0;
            case TIDE -> 4.0;
            case KASA, HORNS -> 3.0;
            case STAR -> 6.0;
            case PELT, MASK -> 2.4;
            case WINGS -> 4.5;
            case KRAKENLING -> 3.6;
            case EYE -> 0.0;
        };
    }

    /**
     * {@code trove} into {@code to}, on a body posed {@code pose}, its head posed {@code head} (null: not in the frame) with something {@code hat} thick on
     * it, over {@code chest}; {@code still}: from far off, where nothing on it is seen to move.
     */
    public static void lay(Trove trove, Now now, boolean still, ClothDrape.Pose pose, float[] head, double hat, WornArt.Chest chest, JewelMesh.Sink to) {
        double loop = loop(trove);
        double at = still || loop == 0.0 ? 0.0 : (now.time / loop - Math.floor(now.time / loop)) * STEPS;
        int step = (int) at % STEPS;
        float k = (float) (at - Math.floor(at));
        boolean turns = !still && loop > 0.0;
        switch (trove.spot) {
            case HEAD -> {
                if (head != null) {
                    int over = (int) Math.round(hat * 24.0);
                    java.util.function.IntFunction<JewelMesh> of = s -> made(new Key(trove, 0, over, 0, 0, 0, 0, s), p -> head(p, trove, over / 24.0, s / (double) STEPS));
                    of.apply(step).lay(new ClothDrape.Way(pose, head), to, turns ? of.apply(step + 1) : null, k, null);
                }
            }
            case NECK -> {
                if (!pose.hidden[ClothGeo.BODY]) {
                    double fine = JewelMesh.CHEST_STEP;
                    int open = (int) Math.round(Math.max(0.0, Math.min(1.0, now.open)) * 8.0);
                    Key key = new Key(trove, 1, round(chest.over(), fine), round(chest.bust(), fine), round(chest.rise(), fine), round(chest.aside(), fine), round(chest.belly(), fine), open);
                    made(key, p -> neck(p, new WornArt.Chest(key.a / fine, key.b / fine, key.c / fine, key.d / fine, key.e / fine), open / 8.0))
                        .lay(new ClothDrape.Way(pose, ClothGeo.BODY), to);
                }
            }
            case BACK -> {
                if (!pose.hidden[ClothGeo.BODY]) {
                    java.util.function.IntFunction<JewelMesh> of = s -> made(new Key(trove, 1, 0, 0, 0, 0, 0, s), p -> back(p, trove, s / (double) STEPS));
                    of.apply(step).lay(new ClothDrape.Way(pose, ClothGeo.BODY), to, turns ? of.apply(step + 1) : null, k,
                        trove == Trove.HALO ? behind(pose, head, hat) : raised(chest.over(), now.back));
                }
            }
            case SHOULDERS -> {
                for (int side = 0; side < 2; side++) {
                    boolean right = side == 0;
                    int arm = right ? ClothGeo.RIGHT_ARM : ClothGeo.LEFT_ARM;
                    if (!pose.hidden[arm]) {
                        int slim = pose.slim ? 1 : 0;
                        int over = (int) Math.round(Math.max(0.0, chest.over() - WornArt.Chest.SHIRT.over()) * 24.0);
                        java.util.function.IntFunction<JewelMesh> of = s -> made(new Key(trove, arm, slim, over, 0, 0, 0, s), p -> shoulder(p, trove, right, slim == 1, over / 24.0, s / (double) STEPS));
                        of.apply(step).lay(new ClothDrape.Way(pose, arm), to, turns ? of.apply(step + 1) : null, k, null);
                    }
                }
                if (trove == Trove.PELT && !pose.hidden[ClothGeo.BODY]) {
                    int over = round(chest.over(), 24.0);
                    made(new Key(trove, 1, over, 0, 0, 0, 0, 0), p -> ruff(p, over / 24.0)).lay(new ClothDrape.Way(pose, ClothGeo.BODY), to);
                }
            }
        }
    }

    /**
     * Whether {@code t} stays on while two hold each other: what is wide, or stands before a face or behind a back somebody's arms go round, comes off
     * for it.
     */
    public static boolean close(Trove t) {
        return t == Trove.HALO || t == Trove.EYE || t == Trove.TIDE || t == Trove.HORNS;
    }

    /**
     * One of those that stay on ({@link #close}), at {@code time} seconds of its clock, in its part's own frame (the head's for what is on a head, else the
     * chest's), for the bodies of the scenes, which no model poses (jewel/CosyJewels); the halo {@code behind} the middle (model pixels).
     */
    public static void plain(Trove t, double time, WornArt.Chest chest, double behind, JewelMesh.Sink to) {
        double loop = loop(t);
        double at = loop == 0.0 ? 0.0 : (time / loop - Math.floor(time / loop)) * STEPS;
        int step = (int) at % STEPS;
        float k = (float) (at - Math.floor(at));
        if (t.spot == Trove.Spot.NECK) {
            double fine = JewelMesh.CHEST_STEP;
            Key key = new Key(t, 1, round(chest.over(), fine), round(chest.bust(), fine), round(chest.rise(), fine), round(chest.aside(), fine), round(chest.belly(), fine), 0);
            made(key, p -> neck(p, new WornArt.Chest(key.a / fine, key.b / fine, key.c / fine, key.d / fine, key.e / fine), 0.0)).plain(to);
            return;
        }
        boolean head = t.spot == Trove.Spot.HEAD;
        java.util.function.IntFunction<JewelMesh> of = s -> made(new Key(t, head ? 0 : 1, 0, 0, 0, 0, 0, s), p -> {
            if (head) {
                head(p, t, 0.0, s / (double) STEPS);
            } else {
                back(p, t, s / (double) STEPS);
            }
        });
        of.apply(step).plain(to, of.apply(step + 1), k, head ? null : (p, i) -> p[i + 2] += (float) behind);
    }

    private static int round(double v, double steps) {
        return (int) Math.round(v * steps);
    }

    /** The halo stands behind the head wherever that head leans: as far out as its hindmost corner reaches and a little more. */
    static JewelMesh.Move behind(ClothDrape.Pose pose, float[] head, double hat) {
        double out = 5.4;
        if (head != null) {
            ClothDrape.Way skull = new ClothDrape.Way(pose, head);
            float[] p = new float[3];
            for (int i = 0; i < 8; i++) {
                p[0] = (float) ((i & 1) == 0 ? -4.5 - hat : 4.5 + hat);
                p[1] = (float) ((i & 2) == 0 ? -8.5 - hat : 0.0);
                p[2] = (float) ((i & 4) == 0 ? -4.5 - hat : 4.5 + hat);
                skull.put(p, 0);
                ClothDrape.unplace(p, pose.part[ClothGeo.BODY]);
                out = Math.max(out, p[2] + 0.7);
            }
        }
        float by = (float) Math.min(11.0, out);
        return (p, i) -> p[i + 2] += by;
    }

    /** The wings stand off what is worn ({@code over} thick), and lift out of the way of arms thrown {@code back} (radians). */
    static JewelMesh.Move raised(double over, double back) {
        double up = Math.max(0.0, Math.min(1.0, (back - 0.5) / 0.9)) * 0.62;
        float cos = (float) Math.cos(up);
        float sin = (float) Math.sin(up);
        float off = (float) Math.max(0.0, over - 0.32);
        return (p, i) -> {
            float x = p[i];
            float side = x < 0.0F ? -1.0F : 1.0F;
            float dx = x - side * 1.2F;
            float dy = p[i + 1] - 1.8F;
            p[i] = side * 1.2F + dx * cos + side * dy * sin;
            p[i + 1] = 1.8F + dy * cos - side * dx * sin;
            p[i + 2] += off;
        };
    }

    // ================================================================================================================ tools of its own

    private interface Skin {
        double[] at(double u, double v);
    }

    private interface Tones {
        int[] of(int i, int j);
    }

    /** A surface in {@code n} by {@code m} faces, looking away from ({@code x}, {@code y}, {@code z}). */
    private static void skin(Smith s, Tones tones, double by, int n, int m, double x, double y, double z, Skin f) {
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                double[] a = f.at(i / (double) n, j / (double) m);
                double[] b = f.at((i + 1) / (double) n, j / (double) m);
                double[] c = f.at((i + 1) / (double) n, (j + 1) / (double) m);
                double[] d = f.at(i / (double) n, (j + 1) / (double) m);
                s.tone(tones.of(i, j), by, new double[] {a[0], a[1], a[2], b[0], b[1], b[2], c[0], c[1], c[2], d[0], d[1], d[2]}, x, y, z);
            }
        }
    }

    /** A round tube along {@code way}, {@code thick[i]} at each of its points, {@code m} sided, each ring of it in {@code tones}. */
    private static void tube(Smith s, Tones tones, double[][] way, double[] thick, int m) {
        double[] side = {1, 0, 0};
        double[][] before = null;
        for (int i = 0; i < way.length; i++) {
            double[] p = way[Math.max(0, i - 1)];
            double[] q = way[Math.min(way.length - 1, i + 1)];
            double[] u = Smith.unit(q[0] - p[0], q[1] - p[1], q[2] - p[2]);
            double d = side[0] * u[0] + side[1] * u[1] + side[2] * u[2];
            if (Math.abs(d) > 0.95) {
                side = new double[] {0, 0, 1};
                d = u[2];
            }
            side = Smith.unit(side[0] - u[0] * d, side[1] - u[1] * d, side[2] - u[2] * d);
            double[] t = {u[1] * side[2] - u[2] * side[1], u[2] * side[0] - u[0] * side[2], u[0] * side[1] - u[1] * side[0]};
            double[][] ring = new double[m][];
            for (int k = 0; k < m; k++) {
                double a = 2.0 * Math.PI * (k + 0.5) / m;
                double c = Math.cos(a) * thick[i];
                double e = Math.sin(a) * thick[i];
                ring[k] = new double[] {way[i][0] + side[0] * c + t[0] * e, way[i][1] + side[1] * c + t[1] * e, way[i][2] + side[2] * c + t[2] * e};
            }
            if (before != null) {
                for (int k = 0; k < m; k++) {
                    double[] a = before[k];
                    double[] b = before[(k + 1) % m];
                    double[] c = ring[(k + 1) % m];
                    double[] e = ring[k];
                    s.tone(tones.of(i - 1, k), 0, new double[] {a[0], a[1], a[2], b[0], b[1], b[2], c[0], c[1], c[2], e[0], e[1], e[2]},
                        (way[i][0] + way[i - 1][0]) / 2, (way[i][1] + way[i - 1][1]) / 2, (way[i][2] + way[i - 1][2]) / 2);
                }
            }
            before = ring;
        }
    }

    /** {@code n + 1} points of the curve that leaves {@code a} toward {@code b} and comes to {@code d} from {@code c}. */
    private static double[][] curve(double[] a, double[] b, double[] c, double[] d, int n) {
        double[][] out = new double[n + 1][3];
        for (int i = 0; i <= n; i++) {
            double t = i / (double) n;
            double r = 1.0 - t;
            for (int k = 0; k < 3; k++) {
                out[i][k] = r * r * r * a[k] + 3 * r * r * t * b[k] + 3 * r * t * t * c[k] + t * t * t * d[k];
            }
        }
        return out;
    }

    /** Thick {@code r} at the root of {@code n + 1} points and {@code tip} at the end, fullest near the root as {@code bend} grows. */
    private static double[] taper(double r, double tip, double bend, int n) {
        double[] out = new double[n + 1];
        for (int i = 0; i <= n; i++) {
            out[i] = tip + (r - tip) * Math.pow(1.0 - i / (double) n, bend);
        }
        return out;
    }

    /** A stream of {@code n} sparks: the {@code i}th's way from 0 to 1 at {@code turn} of the loop. */
    private static double along(int i, int n, double turn) {
        double v = turn + i * 0.618034;
        return v - Math.floor(v);
    }

    /** How large something is that comes and goes at the ends of its way: never quite nothing. */
    private static double swell(double v) {
        return 0.03 + 0.97 * Math.sin(Math.PI * v);
    }

    /** A star of five points, the first straight up; {@code in}: how far in its notches are. */
    private static double[][] star(double in) {
        double[][] out = new double[10][];
        for (int i = 0; i < 10; i++) {
            double a = Math.PI * i / 5.0;
            double r = i % 2 == 0 ? 1.0 : in;
            out[i] = new double[] {Math.sin(a) * r, -Math.cos(a) * r};
        }
        return out;
    }

    // ================================================================================================================ the head

    /** One worn on the head, {@code over} it (0 hair, 0.7 a helmet), at {@code turn} (0 to 1) of its loop. */
    public static void head(Paint to, Trove t, double over, double turn) {
        Smith s = new Smith(to);
        switch (t) {
            case KASA -> kasa(s.at(0, -over, 0), over, turn);
            case TIDE -> tide(s, over, turn);
            case MASK -> mask(s, over, turn);
            case KRAKENLING -> krakenling(s, over, turn);
            case HORNS -> horns(s, over, turn);
            default -> {
            }
        }
    }

    /** A ronin's wide hat of plaited straw, its rim burnt, embers still rising from it. */
    private static void kasa(Smith s, double over, double turn) {
        double top = -12.6;
        double[] rows = {0.05, 0.16, 0.34, 0.52, 0.70, 0.86, 1.0};
        double wide = 9.6;
        int n = 20;
        for (int side = 0; side < 2; side++) {
            boolean under = side == 1;
            for (int r = 0; r + 1 < rows.length; r++) {
                for (int i = 0; i < n; i++) {
                    double[][] c = new double[4][];
                    for (int k = 0; k < 4; k++) {
                        double row = rows[k < 2 ? r : r + 1];
                        double a = 2.0 * Math.PI * (i + (k == 1 || k == 2 ? 1 : 0)) / n;
                        // the rim is burnt away here and there
                        double torn = r + 2 == rows.length && k >= 2 ? 1.0 - 0.055 * Math.max(0.0, Math.sin(a * 3.0 + 1.1)) - 0.04 * Math.max(0.0, Math.sin(a * 7.0)) : 1.0;
                        double at = wide * row * torn;
                        double y = top + 5.5 * Math.pow(row, 0.94) + (under ? 0.42 : 0.0);
                        c[k] = new double[] {Math.sin(a) * at, y, -Math.cos(a) * at};
                    }
                    int[] tones = r + 2 == rows.length ? CHAR : under ? STRAW_DARK : (r + i) % 2 == 0 ? STRAW : STRAW_DARK;
                    s.tone(tones, under ? 1.2 : r % 2 == 0 ? 0.0 : 0.25, new double[] {c[0][0], c[0][1], c[0][2], c[1][0], c[1][1], c[1][2], c[2][0], c[2][1], c[2][2], c[3][0], c[3][1], c[3][2]},
                        0, under ? top - 20.0 : 4.0, 0);
                }
            }
        }
        s.egg(STRAW, 0, top + 0.35, 0, 0.8, 0.55, 0.8, 7);
        for (int i = 0; i < n; i += 5) { // the ribs it is bound with
            double a = 2.0 * Math.PI * (i + 2.5) / n;
            double[][] way = new double[6][];
            for (int k = 0; k < 6; k++) {
                double row = 0.08 + 0.76 * k / 5.0;
                way[k] = new double[] {Math.sin(a) * wide * row, top + 5.5 * Math.pow(row, 0.94) - 0.12, -Math.cos(a) * wide * row};
            }
            s.rod(CHAR, way, 0.17, 0.17, false);
        }
        double out = 4.35 + over;
        for (int side = -1; side <= 1; side += 2) { // its cord, tied under the chin
            s.rod(CORD, new double[][] {{side * out, -7.4, -1.0}, {side * out, -3.6, -1.6}, {side * (out - 0.2), 0.0 + over, -2.2}, {side * 2.4, 0.55 + over, -3.0}, {0, 0.8 + over, -3.5}}, 0.24, 0.24, true);
            s.rod(CORD, new double[][] {{0, 0.8 + over, -3.7}, {side * 0.5, 1.7 + over, -3.9}, {side * 0.75, 2.7 + over, -3.8}}, 0.22, 0.30, true);
        }
        s.bead(CORD, 0, 0.8 + over, -3.7, 0.42, 6);
        Smith lit = s.lit();
        for (int i = 0; i < 9; i++) {
            double v = along(i, 9, turn);
            double a = i * 2.4 + 0.5 * v;
            double r = wide * (0.94 + 0.05 * Math.sin(i * 1.7)) + 0.5 * v;
            lit.bead(EMBER, Math.sin(a) * r, top + 5.2 - 4.2 * v, -Math.cos(a) * r, 0.23 * swell(v), 4);
        }
        for (int i = 0; i < 7; i++) { // where it still glows
            double a = i * 0.93 + 0.4;
            double g = 0.75 + 0.25 * Math.sin(2.0 * Math.PI * (turn + i * 0.29));
            lit.bead(EMBER, Math.sin(a) * wide * 0.955, top + 5.32, -Math.cos(a) * wide * 0.955, 0.24 * g, 4);
        }
    }

    /** The crown of a king the sea kept: green bronze, coral grown through it, glass the tide has worn, bubbles going round. */
    private static void tide(Smith s, double over, double turn) {
        double half = 4.92 + over;
        CrownArt.Loop l = new CrownArt.Loop(0, half, half, 0.7);
        l.band(s, SEA_BRONZE, 0, 8, -7.35 - over, -6.0 - over, 0.42, 32);
        l.band(s, OLD_GOLD, 0, 8, -7.62 - over, -7.35 - over, 0.6, 32);
        l.band(s, OLD_GOLD, 0, 8, -6.0 - over, -5.74 - over, 0.6, 32);
        for (int i = 0; i < 16; i++) {
            double u = i * 0.5;
            Smith at = l.at(s, u, -7.5 - over, 0.24);
            if (i % 4 == 0) { // a blade of sea glass, the tallest over the brow
                double tall = i == 0 ? 5.4 : 4.2;
                at.at(0, 0.2, 0).size(1, -1, 1).fang(SEA_GLASS, 0.95, tall, 0.0);
                at.at(0, 0.35, -0.28).set(OLD_GOLD, PEARL, ROUND, 0, 0, 0, 0.52, 0.52, 0.5, 0.18);
            } else if (i % 2 == 0) { // a branch of coral
                double lean = i % 8 == 2 ? 0.5 : -0.5;
                at.rod(CORAL, new double[][] {{0, 0.2, 0}, {lean * 0.35, -1.2, 0}, {lean * 0.2, -2.4, -0.05}, {lean, -3.5, 0}}, 0.36, 0.17, false);
                at.rod(CORAL, new double[][] {{lean * 0.35, -1.2, 0}, {-lean * 1.1, -2.2, 0.05}, {-lean * 1.2, -3.0, 0}}, 0.25, 0.13, false);
                at.rod(CORAL, new double[][] {{lean * 0.2, -2.4, 0}, {-lean * 0.45, -3.6, 0}}, 0.2, 0.12, false);
                at.rod(CORAL, new double[][] {{lean * 0.6, -3.0, 0}, {lean * 1.7, -3.5, 0.05}}, 0.17, 0.10, false);
            } else {
                at.pearl(PEARL, 0, -0.35, 0.05, 0.42);
            }
        }
        for (int i = 0; i < 8; i++) { // a wave cut into the bronze
            l.at(s, i + 0.5, -6.7 - over, 0.45).set(OLD_GOLD, SEA_GLASS, LOZENGE, 0, 0, 0, 0.34, 0.44, 0.3, 0.12);
        }
        Smith lit = s.lit();
        for (int i = 0; i < 7; i++) {
            double v = along(i, 7, turn);
            double a = i * 0.9 + 2.0 * Math.PI * turn * (i % 2 == 0 ? 1 : -1) / 1.0;
            double r = half + 1.5 + 0.5 * Math.sin(i * 2.1);
            double b = (0.24 + 0.12 * (i % 3)) * swell(v);
            lit.bead(SEA_GLASS, Math.sin(a) * r, -6.0 - over - 6.0 * v, -Math.cos(a) * r, b, 5);
        }
    }

    /** An ogre's mask of red lacquer pushed up on the brow, the fire of the gate still behind its eyes. */
    private static void mask(Smith s, double over, double turn) {
        double half = 4.62 + over;
        CrownArt.Loop l = new CrownArt.Loop(0, half, half, 0.6);
        l.band(s, CORD, 0.9, 7.1, -6.2 - over, -5.5 - over, 0.25, 26);
        Smith at = s.at(-0.7, -7.6 - over, -half - 0.1).turn(2, -0.10).turn(1, 0.10).turn(0, -0.62);
        // its face: u across, v down
        Skin face = (u, v) -> {
            double x = (u - 0.5) * 2.0;
            double y = (v - 0.5) * 2.0;
            double wide = 3.55 * (1.0 - 0.10 * y * y - (y > 0.0 ? 0.30 * y * y : 0.0));
            double z = -1.7 * Math.sqrt(Math.max(0.0, 1.0 - 0.80 * x * x)) * (1.0 - 0.22 * y * y);
            z -= 0.75 * Math.exp(-(x * x * 26.0 + (y - 0.12) * (y - 0.12) * 7.0)); // the nose
            z -= 0.55 * Math.exp(-(Math.pow(Math.abs(x) - 0.42, 2) * 18.0 + Math.pow(y + 0.42, 2) * 26.0)); // the brows
            z -= 0.38 * Math.exp(-(Math.pow(Math.abs(x) - 0.56, 2) * 20.0 + Math.pow(y - 0.30, 2) * 14.0)); // the cheeks
            z += 0.42 * Math.exp(-(Math.pow(Math.abs(x) - 0.42, 2) * 22.0 + Math.pow(y + 0.12, 2) * 38.0)); // the eyes' hollows
            return new double[] {x * wide, y * 3.9, z};
        };
        skin(at, (i, j) -> LACQUER, 0.0, 14, 14, 0, 0, 3.0, face);
        skin(at, (i, j) -> INK, 0.6, 6, 6, 0, 0, -8.0, (u, v) -> { // its inside
            double[] p = face.at(u, v);
            return new double[] {p[0] * 0.96, p[1] * 0.97, p[2] * 0.5 + 0.15};
        });
        Smith lit = at.lit();
        double glow = 0.82 + 0.18 * Math.sin(2.0 * Math.PI * turn);
        for (int side = -1; side <= 1; side += 2) {
            // the eyes, slanted, a black rim about the fire
            Smith eye = at.at(side * 1.42, -0.52, -1.42).turn(1, -side * 0.34).turn(2, -side * 0.34);
            eye.plate(INK, LOZENGE, 0, 0, 0, 1.05, 0.62, 0.14);
            lit.at(side * 1.42, -0.52, -1.42).turn(1, -side * 0.34).turn(2, -side * 0.34).plate(EMBER, LOZENGE, 0, 0.02, -0.12, 0.76 * glow, 0.34 * glow, 0.10);
            // the brows
            at.at(side * 1.40, -1.42, -2.06).turn(1, -side * 0.40).turn(2, -side * 0.46).egg(INK, 0, 0, 0, 1.25, 0.36, 0.26, 7);
            // the horns
            double[][] horn = curve(new double[] {side * 1.75, -3.2, -0.9}, new double[] {side * 2.5, -4.4, -1.5}, new double[] {side * 3.5, -5.4, -1.2}, new double[] {side * 2.7, -7.6, -1.6}, 8);
            tube(at, (i, k) -> i == 0 ? GOLD : i == 1 ? OLD_GOLD : BONE, horn, taper(0.78, 0.07, 0.8, 8), 7);
            // the fangs, two up from below, two down
            at.at(side * 1.15, 2.55, -1.62).size(1, -1, 1).fang(BONE, 0.30, 1.35, -side * 0.12);
            at.at(side * 0.62, 1.55, -1.92).fang(BONE, 0.20, 0.75, 0.0);
            // the cheeks' gold and the ears
            at.at(side * 2.95, -0.2, -0.75).turn(1, -side * 0.9).set(OLD_GOLD, GOLD, DISC, 0, 0, 0, 0.36, 0.36, 0.3, 0.14);
        }
        // the mouth
        at.at(0, 1.98, -1.72).egg(INK, 0, 0, 0, 1.55, 0.52, 0.22, 9);
        for (int i = -2; i <= 2; i++) {
            at.box(GOLD, i * 0.44 - 0.17, 1.78, -2.02 + Math.abs(i) * 0.06, i * 0.44 + 0.17, 2.12, -1.80);
        }
        at.at(0, -2.55, -1.55).turn(0, 0.25).set(OLD_GOLD, Smith.RUBY, ROUND, 0, 0, 0, 0.42, 0.52, 0.4, 0.2);
        for (int i = 0; i < 6; i++) { // sparks out of its eyes
            double v = along(i, 6, turn);
            double side = i % 2 == 0 ? -1.0 : 1.0;
            lit.bead(EMBER, side * (1.5 + 0.9 * v + 0.2 * Math.sin(i * 2.0)), -0.7 - 2.9 * v, -1.9 - 0.7 * v, 0.17 * swell(v), 4);
        }
    }

    /** The Kraken's last young: it sat down on somebody's head and will not be moved. */
    private static void krakenling(Smith s, double over, double turn) {
        double w = 2.0 * Math.PI * turn;
        double breath = 0.5 + 0.5 * Math.sin(w);
        double y0 = -8.55 - over;
        // the arms: over the edge of the head and down, each in its own time
        for (int i = 0; i < 8; i++) {
            double a = (i + 0.5) * Math.PI / 4.0;
            double sin = Math.sin(a);
            double cos = -Math.cos(a);
            double edge = (4.62 + over) / Math.max(Math.abs(sin), Math.abs(cos)) * 0.95;
            boolean front = cos < -0.5;
            double low = front ? 2.0 : 4.4 + 0.8 * Math.sin(i * 1.9);
            double wave = Math.sin(w + i * 1.35);
            double curl = 0.9 + 0.5 * Math.sin(w * 1.0 + i * 1.35 + 1.0);
            double tx = -cos;
            double tz = sin;
            double[][] way = new double[11][];
            double[][] knots = {{1.5, -0.7, 0}, {edge * 0.62, -0.45, 0}, {edge + 0.15, -0.25, 0}, {edge + 0.62, low * 0.36, 0.25 * wave}, {edge + 0.42 + 0.15 * wave, low * 0.78, 0.75 * wave}, {edge + 1.1 * curl, low, 1.1 * wave}};
            for (int k = 0; k < way.length; k++) {
                double[] p = spline(knots, k / (way.length - 1.0));
                way[k] = new double[] {sin * p[0] + tx * p[2], y0 + p[1], cos * p[0] + tz * p[2]};
            }
            tube(s, (r, k) -> SQUID, way, taper(0.86, 0.16, 0.75, way.length - 1), 6);
            for (int k = 3; k < way.length - 2; k += 2) { // the suckers of a tip that curls out
                double r = 0.30 - k * 0.018;
                s.bead(SUCKER, way[k][0] + tx * 0.5, way[k][1] + 0.05, way[k][2] + tz * 0.5, r, 5);
            }
        }
        // the head: fuller as it breathes
        double fat = 3.05 + 0.10 * breath;
        double tall = 3.35 - 0.12 * breath;
        Smith h = s.at(0, y0 - 2.65, 0.25).turn(0, -0.10 + 0.03 * Math.sin(w)).turn(2, 0.05 * Math.sin(w + 0.8));
        skin(h, (i, j) -> SQUID, 0.0, 14, 9, 0, 0, 0, (u, v) -> {
            double a = 2.0 * Math.PI * u;
            double b = Math.PI * v;
            double r = Math.sin(b);
            double y = -Math.cos(b);
            double lift = y < 0.0 ? 1.0 + 0.42 * y * y : 1.0; // drawn up to its crown
            double k = y < 0.0 ? 1.0 - 0.16 * y * y : 1.0;
            return new double[] {Math.sin(a) * r * fat * k, y * tall * lift, -Math.cos(a) * r * fat * 0.95 * k + (y < 0.0 ? 0.55 * y * y : 0.0)};
        });
        for (int side = -1; side <= 1; side += 2) {
            // the fins at its crown
            h.at(side * 1.75, -3.35, 0.6).turn(2, side * (1.05 + 0.10 * Math.sin(w + 0.4))).leaf(SQUID, 0.95, 2.5, 0.35);
            // the eyes: great, wet, looking where its wearer does
            double shut = turn > 0.90 && turn < 0.98 ? 0.16 : 1.0;
            Smith eye = h.at(side * 1.42, 0.55, -2.35).turn(1, -side * 0.48);
            eye.egg(WHITE, 0, 0, 0, 1.02, 1.12 * shut, 0.55, 10);
            eye.egg(INK, side * -0.12, 0.10 * shut, -0.34, 0.66, 0.78 * shut, 0.34, 9);
            eye.lit().bead(WHITE, side * -0.12 - 0.26, -0.28 * shut, -0.68, 0.22 * shut, 5);
            eye.lit().bead(WHITE, side * -0.12 + 0.22, 0.32 * shut, -0.66, 0.11 * shut, 5);
            // the cheeks
            h.at(side * 2.05, 1.72, -1.98).turn(1, -side * 0.72).egg(SUCKER, 0, 0, 0, 0.52, 0.30, 0.16, 7);
        }
        h.at(0, 1.72, -2.72).egg(INK, 0, 0, 0, 0.34, 0.20 + 0.10 * breath, 0.14, 7); // an o of a mouth
        for (int i = 0; i < 5; i++) { // paler spots on its crown
            double a = 2.2 + i * 0.55;
            h.at(Math.sin(a) * 2.2, -2.1 - 0.5 * Math.sin(i * 2.0), -Math.cos(a) * 2.2 + 0.1).egg(SUCKER, 0, 0, 0, 0.34, 0.30, 0.34, 5);
        }
    }

    /** The point {@code t} (0 to 1) along a smooth line through {@code knots}. */
    private static double[] spline(double[][] knots, double t) {
        double at = t * (knots.length - 1);
        int i = Math.min(knots.length - 2, (int) at);
        double f = at - i;
        double[] out = new double[3];
        for (int k = 0; k < 3; k++) {
            double a = knots[Math.max(0, i - 1)][k];
            double b = knots[i][k];
            double c = knots[i + 1][k];
            double d = knots[Math.min(knots.length - 1, i + 2)][k];
            out[k] = 0.5 * (2 * b + (c - a) * f + (2 * a - 5 * b + 4 * c - d) * f * f + (3 * b - a - 3 * c + d) * f * f * f);
        }
        return out;
    }

    /** Pyrrhax's own: two great horns swept back, two small before them, a ridge of scales over the brow, fire in their seams. */
    private static void horns(Smith s, double over, double turn) {
        double half = 4.62 + over;
        double up = -over;
        CrownArt.Loop l = new CrownArt.Loop(0, half, half, 0.6);
        double glow = 0.5 + 0.5 * Math.sin(2.0 * Math.PI * turn);
        for (int i = -5; i <= 5; i++) { // the scales
            double u = i * 0.42;
            double k = 1.0 - 0.07 * Math.abs(i);
            l.at(s, u, -6.1 + up - 0.09 * Math.abs(i), 0.25).turn(0, 0.22).size(1, -1, 1).leaf(TYRANT, 0.92 * k, 2.5 * k, 0.42);
            l.at(s, u + 0.21, -6.9 + up, 0.12).turn(0, 0.16).size(1, -1, 1).leaf(TYRANT, 0.80 * k, 1.8 * k, 0.36);
        }
        l.band(s, OLD_GOLD, -2.6, 2.6, -7.7 + up, -7.15 + up, 0.42, 18);
        l.at(s, 0, -7.35 + up, 0.5).set(GOLD, Smith.RUBY, LOZENGE, 0, 0, 0, 0.62, 0.95, 0.7, 0.24);
        Smith lit = s.lit();
        for (int side = -1; side <= 1; side += 2) {
            double[][] great = curve(new double[] {side * (3.4 + over), -7.2 + up, -1.2}, new double[] {side * (6.6 + over), -9.6 + up, -1.8}, new double[] {side * (8.4 + over), -11.4 + up, 3.4},
                new double[] {side * (5.6 + over), -15.4 + up, 6.6}, 15);
            tube(s, (i, k) -> i == 0 || i == 3 ? OLD_GOLD : i % 3 == 0 ? INK : TYRANT, great, taper(1.55, 0.10, 0.85, 15), 8);
            for (int i = 4; i < 13; i += 3) { // the seams that burn
                double r = taper(1.55, 0.10, 0.85, 15)[i] * 1.06;
                double[] p = great[i];
                double[] q = great[i + 1];
                tube(lit, (a, k) -> EMBER, new double[][] {p, {p[0] + (q[0] - p[0]) * (0.20 + 0.10 * glow), p[1] + (q[1] - p[1]) * (0.20 + 0.10 * glow), p[2] + (q[2] - p[2]) * (0.20 + 0.10 * glow)}},
                    new double[] {r, r * 0.985}, 8);
            }
            double[][] small = curve(new double[] {side * (2.0 + 0.4 * over), -7.6 + up, -3.9 - over}, new double[] {side * 2.6, -9.0 + up, -5.0 - over}, new double[] {side * 3.3, -10.2 + up, -4.6 - over},
                new double[] {side * 2.7, -11.8 + up, -3.6 - over}, 8);
            tube(s, (i, k) -> i == 0 ? OLD_GOLD : i % 2 == 0 ? INK : TYRANT, small, taper(0.70, 0.06, 0.85, 8), 6);
            double[][] cheek = curve(new double[] {side * half, -4.4 + up, 0.8}, new double[] {side * (half + 1.3), -4.8 + up, 1.6}, new double[] {side * (half + 1.9), -5.4 + up, 3.2},
                new double[] {side * (half + 1.3), -6.4 + up, 5.2}, 7);
            tube(s, (i, k) -> i % 2 == 0 ? INK : TYRANT, cheek, taper(0.62, 0.06, 0.85, 7), 6);
            double[] tip = great[15];
            for (int i = 0; i < 4; i++) { // embers off the tips
                double v = along(i + (side + 1) * 2, 8, turn);
                lit.bead(EMBER, tip[0] - side * (0.3 + 0.8 * v) + 0.3 * Math.sin(i * 2.3), tip[1] - 0.2 - 3.2 * v, tip[2] + 0.5 * v, 0.24 * swell(v), 4);
            }
        }
    }

    // ================================================================================================================ the chest

    /** An amulet that is an eye: amber round a slit that was never carved, between two lids of old gold, {@code open} (0 asleep, 1 awake). */
    public static void neck(Paint to, WornArt.Chest chest, double open) {
        Smith s = new Smith(to);
        double[][] way = WornArt.loop(chest, 3.2, 4.1, 0.9, 22);
        WornArt.chain(s, chest, way, OLD_GOLD, 0.62, 0.42);
        for (int i = 2; i <= 20; i += 3) {
            if (i != 11) {
                s.at(way[i][0], way[i][1], way[i][2] - 0.1).size(1, 1, 1).fang(BONE, 0.26, 1.05, 0.0);
            }
        }
        WornArt.nape(s, chest, OLD_GOLD, 0.6);
        Smith m = WornArt.hung(s, chest, 0.0, 4.0, 2.4, 3.8).at(0, 2.0, 0);
        m.plate(OLD_GOLD, DISC, 0, 0, 0, 2.35, 1.98, 0.45);
        m.plate(INK, DISC, 0, 0, -0.40, 1.98, 1.62, 0.12);
        // the claws that hold it
        for (int i = 0; i < 6; i++) {
            double a = (i + 0.5) * Math.PI / 3.0;
            double[] at = {Math.sin(a) * 2.35, -Math.cos(a) * 2.02};
            m.rod(BONE, new double[][] {{at[0] * 1.12, at[1] * 1.12, 0.0}, {at[0] * 1.05, at[1] * 1.05, -0.75}, {at[0] * 0.74, at[1] * 0.74, -1.12}}, 0.28, 0.07, false);
        }
        int[] amber = {0xFFE08A, 0xFFB02A, 0xF07A14, 0xC24A0C, 0x7C2406};
        int[] dull = {0xE8CE92, 0xB58A3C, 0x8A6224, 0x5E3E16, 0x38240E};
        boolean wakes = open > 0.05;
        Smith ball = wakes ? m.lit() : m;
        ball.egg(wakes ? amber : dull, 0, 0, -0.42, 1.55, 1.24, 0.82, 12);
        double slit = 0.10 + 0.20 * (1.0 - open);
        // the iris: a ring that burns and a dark one round it, cut by a slit as tall as itself
        ball.plate(wakes ? new int[] {0x8A1C08, 0x8A1C08, 0x8A1C08, 0x6C1406, 0x540E04} : INK, DISC, 0, 0, -1.10, 0.98, 1.00, 0.10);
        ball.plate(wakes ? new int[] {0xFFF29A, 0xFFE05A, 0xFFD23C, 0xFFB428, 0xF08C18} : dull, DISC, 0, 0, -1.18, 0.80, 0.84, 0.08);
        m.plate(INK, new double[][] {{0, -1}, {0.72, -0.42}, {1, 0}, {0.72, 0.42}, {0, 1}, {-0.72, 0.42}, {-1, 0}, {-0.72, -0.42}}, 0, 0, -1.24, slit * 1.5, 0.90, 0.08);
        ball.bead(WHITE, -0.42, -0.40, -1.34, 0.15, 5);
        for (int lid = -1; lid <= 1; lid += 2) { // the lids
            int side = lid;
            double shut = side < 0 ? 0.62 : 0.42;
            double far = shut * (1.0 - open) + 0.02;
            skin(m, (i, j) -> j == 3 ? GOLD : OLD_GOLD, side < 0 ? 0.0 : 0.4, 10, 4, 0, 0, 0.6, (u, v) -> {
                double x = (u - 0.5) * 2.0;
                double edge = Math.sqrt(Math.max(0.0, 1.0 - x * x));
                double y = side * 1.46 * edge * (1.0 - v * far * 1.35);
                double z = -0.44 - 1.06 * Math.sqrt(Math.max(0.0, 1.0 - x * x * 0.92 - (y / 1.42) * (y / 1.42)));
                return new double[] {x * 1.86, y, z};
            });
        }
        m.at(0, 1.95, -0.1).fang(BONE, 0.42, 1.5, 0.0);
        m.at(0, -1.95, -0.35).set(OLD_GOLD, Smith.RUBY, ROUND, 0, 0, 0, 0.34, 0.34, 0.35, 0.14);
    }

    // ================================================================================================================ the back

    /** One that stands behind its wearer, about the trunk's own middle; the halo at z 0 ({@link #behind}), the wings from the back. */
    public static void back(Paint to, Trove t, double turn) {
        Smith s = new Smith(to);
        if (t == Trove.HALO) {
            halo(s, turn);
        } else if (t == Trove.WINGS) {
            wings(s, turn);
        }
    }

    /** The first people's sun: a ring of old gold and a ring of light, tongues of fire between straight rays, turning behind the head. */
    private static void halo(Smith s, double turn) {
        Smith mid = s.at(0, -4.4, 0);
        Smith lit = mid.lit();
        double a0 = turn * Math.PI / 2.0; // a quarter of the way round and it looks as it did, gems and all
        ring(lit, SUN, 5.35, 5.95, 0.10, 32, 0.0);
        ring(mid, OLD_GOLD, 5.95, 6.75, 0.34, 32, 0.0);
        ring(lit, SUN, 6.75, 7.0, 0.20, 32, 0.0);
        for (int i = 0; i < 16; i++) {
            double a = a0 + i * Math.PI / 8.0;
            Smith ray = mid.turn(2, a);
            Smith glow = lit.turn(2, a);
            if (i % 2 == 0) { // a tongue of fire: it leans and comes back
                double[][] way = curve(new double[] {0, -7.0, 0}, new double[] {-1.25, -8.3, 0}, new double[] {1.15, -9.3, 0}, new double[] {0.1, -11.3, 0}, 6);
                blade(glow, SUN, way, new double[] {0.95, 0.92, 0.80, 0.66, 0.46, 0.24, 0.02}, 0.26);
            } else {
                ray.plate(OLD_GOLD, LOZENGE, 0, -8.1, 0.12, 0.52, 1.55, 0.24);
                glow.plate(SUN, LOZENGE, 0, -8.1, -0.12, 0.26, 1.05, 0.10);
            }
            ray.at(0, -6.35, -0.34).set(GOLD, i % 4 == 0 ? Smith.TURQUOISE : Smith.RUBY, ROUND, 0, 0, 0, 0.27, 0.27, 0.22, 0.08);
        }
        for (int i = 0; i < 8; i++) { // motes of light round it, the other way
            double a = -a0 + i * Math.PI / 4.0 + 0.2;
            double r = 9.6 + 0.4 * Math.sin(3.0 * Math.PI * turn + i * Math.PI / 2.0); // (at the loop's end each is where the one two on began)
            lit.bead(SUN, Math.sin(a) * r, -Math.cos(a) * r, -0.1, 0.17, 4);
        }
    }

    /** A flat ring about (0, 0) from {@code in} to {@code out}, {@code thick} each way. */
    private static void ring(Smith s, int[] tones, double in, double out, double thick, int n, double by) {
        for (int i = 0; i < n; i++) {
            double a = 2.0 * Math.PI * i / n;
            double b = 2.0 * Math.PI * (i + 1) / n;
            double[] sa = {Math.sin(a), -Math.cos(a)};
            double[] sb = {Math.sin(b), -Math.cos(b)};
            double mx = (sa[0] + sb[0]) / 2 * (in + out) / 2;
            double my = (sa[1] + sb[1]) / 2 * (in + out) / 2;
            for (int side = -1; side <= 1; side += 2) {
                s.tone(tones, by, new double[] {sa[0] * in, sa[1] * in, side * thick, sb[0] * in, sb[1] * in, side * thick, sb[0] * out, sb[1] * out, side * thick, sa[0] * out, sa[1] * out, side * thick}, mx, my, 0);
                double r = side < 0 ? in : out;
                s.tone(tones, by, new double[] {sa[0] * r, sa[1] * r, -thick, sb[0] * r, sb[1] * r, -thick, sb[0] * r, sb[1] * r, thick, sa[0] * r, sa[1] * r, thick}, mx, my, 0);
            }
        }
    }

    /** A flat tongue along {@code way} in the plane of x and y, {@code wide[i]} to each side, {@code thick} at its middle. */
    private static void blade(Smith s, int[] tones, double[][] way, double[] wide, double thick) {
        for (int i = 0; i + 1 < way.length; i++) {
            double[] p = way[i];
            double[] q = way[i + 1];
            double mx = (p[0] + q[0]) / 2;
            double my = (p[1] + q[1]) / 2;
            for (int side = -1; side <= 1; side += 2) {
                for (int face = -1; face <= 1; face += 2) {
                    s.tone(tones, side < 0 ? 0.0 : 0.6, new double[] {p[0], p[1], face * thick, q[0], q[1], face * thick * 0.8, q[0] + side * wide[i + 1], q[1], 0, p[0] + side * wide[i], p[1], 0}, mx, my, 0);
                }
            }
        }
    }

    /** A night queen's wings, half folded: bones as dark as she was, a veil between them, light in its veins; they breathe. */
    private static void wings(Smith s, double turn) {
        double beat = Math.sin(2.0 * Math.PI * turn);
        for (int side = -1; side <= 1; side += 2) {
            double w = 0.05 * beat;
            double[] root = {side * 1.2, 1.8, 2.5};
            double[] elbow = {side * (5.0 + 0.2 * beat), -5.2 + 0.3 * beat, 4.0 + 0.5 * beat};
            double[] wrist = {side * (10.4 + 0.5 * beat), -8.6 + 0.6 * beat, 5.2 + 0.9 * beat};
            double[][] tips = {{side * (15.6 + 0.5 * beat), -4.4 + 0.5 * beat, 6.0 + 1.4 * beat}, {side * (13.9 + 0.4 * beat), 1.6 + 0.3 * beat, 5.9 + 1.2 * beat},
                {side * (10.2 + 0.3 * beat), 4.6, 5.4 + 0.9 * beat}, {side * (5.9 + 0.2 * beat), 4.9, 4.4 + 0.5 * beat}};
            tube(s, (i, k) -> NIGHT, curve(root, new double[] {side * 2.0, -1.4, 2.8}, new double[] {side * 3.4, -4.0, 3.4}, elbow, 5), taper(0.62, 0.46, 1.0, 5), 6);
            tube(s, (i, k) -> NIGHT, new double[][] {elbow, mix(elbow, wrist, 0.5, 0, -0.5, 0), wrist}, new double[] {0.46, 0.40, 0.42}, 6);
            s.at(wrist[0], wrist[1] + 0.1, wrist[2]).turn(2, side * 0.35).size(1, -1, 1).fang(BONE, 0.34, 2.0, side * 0.35);
            s.bead(NIGHT, elbow[0], elbow[1], elbow[2], 0.58, 6);
            double[][][] fingers = new double[4][][];
            for (int f = 0; f < 4; f++) {
                double[] from = f == 3 ? elbow : wrist;
                double[] bow = mix(from, tips[f], 0.5, side * (1.1 - 0.35 * f), -0.9 + 0.2 * f, 0.7);
                fingers[f] = curve(from, mix(from, bow, 0.66, 0, 0, 0), mix(tips[f], bow, 0.66, 0, 0, 0), tips[f], 6);
                tube(s, (i, k) -> NIGHT, fingers[f], taper(0.34, 0.07, 0.9, 6), 5);
            }
            // the veil: between the fingers and from the last of them to the back, its hem drawn up in arcs
            for (int f = 0; f < 4; f++) {
                double[][] a = fingers[f];
                double[][] b = f < 3 ? fingers[f + 1] : curve(elbow, new double[] {side * 3.4, -3.6, 3.3}, new double[] {side * 2.0, -0.6, 2.8}, new double[] {side * 1.5, 3.4, 2.6}, 6);
                int n = 6;
                int m = 5;
                double[][][] p = new double[n + 1][m + 1][];
                for (int i = 0; i <= n; i++) {
                    for (int j = 0; j <= m; j++) {
                        double v = j / (double) m;
                        double sag = Math.sin(Math.PI * v);
                        double at = i / (double) n * (1.0 - 0.24 * sag); // the hem
                        double[] x = on(a, at);
                        double[] y = on(b, at);
                        p[i][j] = new double[] {x[0] + (y[0] - x[0]) * v, x[1] + (y[1] - x[1]) * v, x[2] + (y[2] - x[2]) * v + 0.55 * sag * i / n + w};
                    }
                }
                for (int i = 0; i < n; i++) {
                    for (int j = 0; j < m; j++) {
                        double[] c = p[i][j];
                        double[] d = p[i + 1][j];
                        double[] e = p[i + 1][j + 1];
                        double[] g = p[i][j + 1];
                        s.tone(VEIL, i == n - 1 ? -0.9 : 0.35 * (j % 2), new double[] {c[0], c[1], c[2], d[0], d[1], d[2], e[0], e[1], e[2], g[0], g[1], g[2]}, 0, 0, 40.0);
                    }
                }
                Smith lit = s.lit();
                double[][] vein = new double[5][]; // one vein of light in every span
                for (int i = 0; i < 5; i++) {
                    double[] c = p[1 + i][2];
                    vein[i] = new double[] {c[0], c[1], c[2] + (i % 2 == 0 ? 0.03 : -0.03)};
                }
                lit.rod(VEIN, vein, 0.12, 0.05, false);
            }
        }
        s.at(0, 1.6, 2.7).turn(1, Math.PI).set(NIGHT, Smith.AMETHYST, LOZENGE, 0, 0, 0, 0.9, 1.3, 0.8, 0.35);
    }

    /** The point {@code t} (0 to 1) along the line {@code way}. */
    private static double[] on(double[][] way, double t) {
        double at = Math.max(0.0, Math.min(1.0, t)) * (way.length - 1);
        int i = Math.min(way.length - 2, (int) at);
        return mix(way[i], way[i + 1], at - i, 0, 0, 0);
    }

    private static double[] mix(double[] a, double[] b, double t, double x, double y, double z) {
        return new double[] {a[0] + (b[0] - a[0]) * t + x, a[1] + (b[1] - a[1]) * t + y, a[2] + (b[2] - a[2]) * t + z};
    }

    // ================================================================================================================ the shoulders

    /** One worn on the shoulders: what of it lies on this arm ({@code slim}: three pixels wide), {@code over} more than a shirt. */
    public static void shoulder(Paint to, Trove t, boolean right, boolean slim, double over, double turn) {
        double mid = (right ? -1.0 : 1.0) * (slim ? 0.5 : 1.0);
        double half = (slim ? 1.5 : 2.0) + over;
        // from here on -x is away from the neck, whichever arm it is
        Smith s = new Smith(to).at(mid, -2.0 - over, 0).size(right ? 1 : -1, 1, 1);
        if (t == Trove.STAR) {
            epaulette(s, half, over, right, turn);
        } else if (t == Trove.PELT) {
            pelt(s, half, over, right, turn);
        }
    }

    /** An admiral's board of gold with its fringe, and the star that fell: on the left shoulder, and one no larger than a spark about it. */
    private static void epaulette(Smith s, double half, double over, boolean right, double turn) {
        double x0 = -half - 0.85;
        double x1 = half + 0.1;
        double z = 2.15 + over;
        // the board: rounded at its outer end, higher along its middle
        skin(s, (i, j) -> j == 0 || j == 7 || i == 0 ? OLD_GOLD : GOLD, 0.0, 8, 8, 0, 4.0, 0, (u, v) -> {
            double c = (v - 0.5) * 2.0;
            double x = x0 + (x1 - x0) * u;
            double round = u < 0.28 ? Math.sqrt(Math.max(0.0, 1.0 - Math.pow((0.28 - u) / 0.28, 2) * 0.86)) : 1.0;
            return new double[] {x, -0.42 - 0.62 * Math.cos(c * 1.35) - 0.12 * (1.0 - u), c * z * round};
        });
        skin(s, (i, j) -> ENAMEL, 0.0, 5, 4, 0, 4.0, 0, (u, v) -> {
            double c = (v - 0.5) * 1.05;
            return new double[] {x0 + 0.95 + (x1 - x0 - 1.4) * u, -0.50 - 0.62 * Math.cos(c * 1.35) - 0.12, c * z};
        });
        for (int i = 0; i < 11; i++) { // the fringe, swinging a little
            double v = (i / 10.0 - 0.5) * 2.0;
            double round = 1.0 - 0.18 * v * v;
            double sway = 0.10 * Math.sin(2.0 * Math.PI * turn + i * 0.7);
            double x = x0 * round + (1.0 - round) * 0.6;
            s.rod(i % 2 == 0 ? GOLD : OLD_GOLD, new double[][] {{x, -0.35, v * z * 0.94}, {x - 0.28, 0.55, v * z * 0.97}, {x - 0.22 - sway, 2.35, v * z * 0.98 + sway}}, 0.27, 0.30, true);
        }
        // the star, standing on the board, its face up and out
        double big = right ? 1.25 : 2.0;
        Smith up = s.at(-half * 0.55, -1.0 - big * 0.88, 0).turn(1, 0.30);
        for (int k = 0; k < 2; k++) { // the same before and behind
            Smith face = k == 0 ? up : up.turn(1, Math.PI);
            face.plate(GOLD, star(0.46), 0, 0, 0, big + 0.28, big + 0.28, 0.34);
            face.lit().plate(SPARK, star(0.42), 0, 0, -0.30, big * 0.74, big * 0.74, 0.16);
        }
        if (!right) { // the one that is still falling
            Smith lit = s.lit();
            double a = 2.0 * Math.PI * turn;
            for (int i = 0; i < 9; i++) {
                double b = a - i * 0.15;
                double x = Math.sin(b) * 3.6 - 0.8;
                double y = -4.9 - 1.2 * Math.cos(b * 2.0 + 0.6);
                double d = Math.cos(b) * 3.4;
                if (i == 0) {
                    lit.at(x, y, d).turn(1, -b).plate(SPARK, star(0.42), 0, 0, 0.12, 0.72, 0.72, 0.2);
                    lit.at(x, y, d).turn(1, Math.PI - b).plate(SPARK, star(0.42), 0, 0, 0.12, 0.72, 0.72, 0.2);
                } else {
                    lit.bead(SPARK, x, y, d, 0.27 * (1.0 - i / 9.5), 4);
                }
            }
        }
    }

    /** A storm wolf's pelt: its fur over both shoulders, on the right one its head, the storm still in its eyes. */
    private static void pelt(Smith s, double half, double over, boolean right, double turn) {
        // tufts in rows from the outside in, each lying over the last
        double[][] rows = {{-half - 0.35, 1.7, 2.6, 0.45}, {-half - 0.1, 0.5, 2.5, 0.75}, {-half + 0.7, -0.35, 2.3, 1.15}, {-half + 1.9, -0.6, 2.1, 1.35}};
        for (int r = 0; r < rows.length; r++) {
            double[] w = rows[r];
            for (int i = 0; i <= 6; i++) {
                double v = (i + (r % 2) * 0.5 - 0.25) / 6.0 * 2.0 - 1.0;
                double z = v * (2.5 + over);
                double droop = 0.8 * v * v;
                double tall = w[2] * (0.88 + 0.16 * Math.sin(i * 2.3 + r));
                s.at(w[0] + 0.25 * v * v, w[1] + droop, z).turn(0, v * 0.62).turn(2, w[3]).at(0, 0, 0).turn(1, Math.PI / 2.0).fang((i + r) % 2 == 0 ? FUR : FUR_DARK, 0.66, tall, 0.10 * Math.sin(i * 1.7));
            }
        }
        for (int side = -1; side <= 1; side += 2) { // and down before and behind the arm
            for (int i = 0; i < 4; i++) {
                double x = -half + 0.3 + i * (2.0 * half - 0.4) / 3.0;
                s.at(x, 0.1, side * (2.25 + over)).turn(0, side * -0.10).fang(i % 2 == 0 ? FUR_DARK : FUR, 0.72, 2.5 + 0.4 * Math.sin(i * 2.1), 0.1);
            }
        }
        if (!right) {
            return;
        }
        // the wolf's head, asleep on the shoulder but for its eyes, looking ahead
        Smith h = s.at(-half * 0.45, -1.55, -0.55).turn(0, 0.16);
        h.egg(FUR, 0, 0, 0.6, 1.85, 1.55, 1.95, 9);
        skin(h, (i, j) -> FUR, 0.0, 8, 5, 0, 0.35, -1.6, (u, v) -> { // the snout
            double a = 2.0 * Math.PI * u;
            double r = 1.12 - 0.46 * v;
            return new double[] {Math.sin(a) * r * 0.95, 0.45 - Math.cos(a) * r * 0.78 + 0.18 * v, -0.75 - 2.5 * v};
        });
        h.egg(INK, 0, 0.32, -3.32, 0.46, 0.38, 0.36, 7);
        Smith lit = h.lit();
        double glow = 0.85 + 0.15 * Math.sin(2.0 * Math.PI * turn);
        for (int side = -1; side <= 1; side += 2) {
            h.at(side * 1.15, -1.15, 0.75).turn(2, side * 0.30).size(1, -1, 1).fang(FUR_DARK, 0.68, 1.75, 0.0);
            h.at(side * 1.12, -1.15, 0.52).turn(2, side * 0.30).size(1, -1, 1).fang(FUR, 0.40, 1.25, 0.0);
            lit.at(side * 0.92, -0.42, -1.12).turn(1, -side * 0.55).turn(2, side * 0.28).plate(SPARK, LOZENGE, 0, 0, 0, 0.46 * glow, 0.24 * glow, 0.14);
            h.at(side * 1.05, -0.86, -0.95).turn(1, -side * 0.5).turn(2, side * 0.35).egg(FUR_DARK, 0, 0, 0, 0.62, 0.20, 0.24, 6);
            h.at(side * 0.42, 1.02, -2.85).fang(BONE, 0.15, 0.62, 0.0);
            h.at(side * 1.75, 0.55, 0.0).turn(2, side * -0.25).fang(FUR_DARK, 0.62, 1.7, 0.0);
        }
        // what is left of the storm: a spark that runs over the fur
        int at = (int) Math.floor(turn * STEPS) % 8;
        double on = at < 3 ? 1.0 : 0.05;
        double[][] bolt = new double[6][];
        for (int i = 0; i < 6; i++) {
            double v = i / 5.0;
            bolt[i] = new double[] {-half - 0.6 + 3.2 * v * on, -2.2 - 1.6 * Math.sin(Math.PI * v) * on + (i % 2 == 0 ? 0.35 : -0.35) * on, 1.8 - 3.0 * v * on};
        }
        s.lit().rod(SPARK, bolt, 0.13 * on + 0.005, 0.05 * on + 0.003, false);
    }

    /** The pelt round the neck, over whatever is worn. */
    public static void ruff(Paint to, double over) {
        Smith s = new Smith(to);
        double off = Math.max(0.0, over - 0.32);
        for (int r = 0; r < 2; r++) {
            int n = 18;
            for (int i = 0; i < n; i++) {
                double a = 2.0 * Math.PI * (i + r * 0.5) / n;
                double sin = Math.sin(a);
                double cos = -Math.cos(a);
                double x = sin * (4.05 - 0.75 * r);
                double z = cos * (2.35 + off + 0.15 - 0.10 * r);
                double tall = (r == 0 ? 2.7 : 2.0) * (0.90 + 0.18 * Math.sin(i * 2.7 + r));
                double out = Math.atan2(sin, -cos);
                s.at(x, -0.35 - 0.55 * r - off * 0.5, z).turn(1, -out).turn(0, -0.52 - 0.20 * Math.abs(sin)).fang((i + r) % 2 == 0 ? FUR : FUR_DARK, 0.74, tall, 0.10 * Math.sin(i * 1.3));
            }
        }
        s.at(0, 2.05, -2.55 - off).set(OLD_GOLD, Smith.SAPPHIRE, ROUND, 0, 0, 0, 0.62, 0.62, 0.5, 0.26);
    }
}
