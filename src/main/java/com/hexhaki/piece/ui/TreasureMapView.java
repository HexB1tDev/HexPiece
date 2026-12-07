package com.hexhaki.piece.ui;

import com.hexhaki.piece.treasure.TreasureRules;
import com.hexhaki.piece.world.IslandField;

/**
 * 5.4.4 (the owner: "A custom map of ours, just like a Minecraft map, but different. This map is gonna tell you exactly like where north,
 * east, south, and west is. It's gonna tell you all that, like in the menu, like on the map, and it's gonna signal an island with an X
 * mark, exactly where the spot that it is"): a treasure map read (treasure/TreasureMapItem, client/treasure/TreasureMapScreen), pure, in
 * the ships' chart's inks (fleet/Chart: parchment, its grid, the land's sage green with its darker edge, its red-brown).
 * <ul>
 *   <li>A sheet of parchment, its title and its rank (the fruits' ranks' colours and stars).</li>
 *   <li>The chart, north up: the island's own coast (world/IslandField's shape), its shelf of shallows, the grid, the X in red where the
 *       chest is buried, the reader as an arrow the way they face (at the chart's edge, pointing to them, when they are off it).</li>
 *   <li>A compass rose with north, east, south and west, and a scale bar.</li>
 *   <li>Under the chart, the way to the X from the reader and how far ("612 blocks north-east"); near it, the chart closes in on the X so
 *       it is exact to the block.</li>
 * </ul>
 */
public final class TreasureMapView {
    /** The map: its rank (0 common to 4 mythical), its island (IslandField.held's: middle x, z, radius, lobes' phases), its X. */
    public record Data(int rank, double[] island, int x, int z) {
    }

    /** Where the reader is and the way they face (Minecraft's yaw: 0 faces south, +z). */
    public record Reader(double x, double z, float yaw) {
    }

    /** The sheet and its chart, laid out on a screen. */
    public record Layout(int x, int y, int w, int h, int chartX, int chartY, int chart) {
        public static Layout of(int width, int height) {
            int chart = Math.max(96, Math.min(176, Math.min(width - 60, height - 96)));
            int w = chart + 28;
            int h = chart + 78;
            int x = (width - w) / 2;
            int y = Math.max(2, (height - h) / 2);
            return new Layout(x, y, w, h, x + 14, y + 30, chart);
        }
    }

    // the chart's inks (fleet/Chart.PALETTE) and the map's own
    static final int PAPER = 0xFFD3B888;
    static final int PAPER_LIGHT = 0xFFE2CB9E;
    static final int PAPER_DARK = 0xFFB89A6A;
    static final int GRID = 0xFFC5AA7D;
    static final int LAND = 0xFF839375;
    static final int LAND_LIGHT = 0xFF97A685;
    static final int EDGE = 0xFF637362;
    static final int SHALLOWS = 0xFFC9B486;
    static final int ROUTE = 0xFF974E42;
    static final int INK = 0xFF4A3424;
    static final int INK_LIGHT = 0xFF7A5C3E;
    static final int X_RED = 0xFFB3261E;
    static final int X_DARK = 0xFF6E1410;
    static final int READER = 0xFF2E4A78;
    /** The ranks' colours (the fruits': white, green, blue, gold, pink) and names. */
    static final int[] RANK = {0xFFFFFFFF, 0xFF55FF55, 0xFF5555FF, 0xFFFFAA00, 0xFFFF55FF};
    static final int[] RANK_INK = {0xFF5A4A38, 0xFF2F7A2F, 0xFF2F3FA8, 0xFFB06A00, 0xFFA02CA0};
    public static final String[] RANK_NAME = {"Common", "Uncommon", "Rare", "Legendary", "Mythical"};
    /** Within this many blocks of the X, the chart closes in on it (its span this many times the way to it, never under the least). */
    public static final double NEAR = 260.0;
    public static final double CLOSE = 2.6;
    public static final double LEAST_SPAN = 40.0;

    private TreasureMapView() {
    }

    /** The chart's middle (x, z) and its span (blocks across) for a reader at {@code r}. */
    public static double[] frame(Data data, Reader r) {
        double far = 0.0;
        for (int k = 0; k < 72; k++) {
            far = Math.max(far, IslandField.coast(data.island(), k / 72.0 * Math.PI * 2.0));
        }
        double island = (far + IslandField.SHELF * 0.5) * 2.0;
        double d = r == null ? Double.MAX_VALUE : Math.hypot(r.x() - data.x(), r.z() - data.z());
        if (d < NEAR) {
            return new double[] {data.x(), data.z(), Math.max(LEAST_SPAN, d * CLOSE)};
        }
        return new double[] {data.island()[0], data.island()[1], island};
    }

    /** The sheet. */
    public static void draw(UiCanvas c, Layout l, Data data, Reader reader) {
        int rank = Math.max(0, Math.min(4, data.rank()));
        // the parchment: a dark edge, its body, its lighter middle, its corners worn
        c.fill(l.x() - 1, l.y() - 1, l.x() + l.w() + 1, l.y() + l.h() + 1, INK);
        c.fill(l.x(), l.y(), l.x() + l.w(), l.y() + l.h(), PAPER_DARK);
        c.fill(l.x() + 2, l.y() + 2, l.x() + l.w() - 2, l.y() + l.h() - 2, PAPER);
        c.gradient(l.x() + 4, l.y() + 4, l.x() + l.w() - 4, l.y() + l.h() / 2, PAPER_LIGHT, PAPER);
        for (int[] corner : new int[][] {{l.x(), l.y()}, {l.x() + l.w() - 3, l.y()}, {l.x(), l.y() + l.h() - 3},
            {l.x() + l.w() - 3, l.y() + l.h() - 3}}) {
            c.fill(corner[0], corner[1], corner[0] + 3, corner[1] + 3, INK_LIGHT);
        }
        // its title and its rank, in the rank's colour, with its stars
        c.centered("Treasure Map", l.x() + l.w() / 2, l.y() + 7, INK, false);
        String stars = "★".repeat(rank + 1) + "☆".repeat(4 - rank);
        String line = stars + " " + RANK_NAME[rank];
        c.centered(line, l.x() + l.w() / 2, l.y() + 18, RANK_INK[rank], false);

        double[] frame = frame(data, reader);
        chart(c, l, data, reader, frame);

        // under it: the way to the X
        int under = l.chartY() + l.chart() + 6;
        String way;
        if (reader == null) {
            way = "Dig where the X is.";
        } else {
            double d = Math.hypot(reader.x() - data.x(), reader.z() - data.z());
            if (d < 1.5) {
                way = "You stand on the X: dig down.";
            } else {
                way = "The X: " + blocks(d) + " blocks " + TreasureRules.way(reader.x(), reader.z(), data.x(), data.z());
            }
        }
        c.centered(way, l.x() + l.w() / 2, under, INK, false);
        c.centered("Buried a few blocks deep.", l.x() + l.w() / 2, under + 12, INK_LIGHT, false);
        seal(c, l.x() + l.w() - 14, l.y() + 14, rank);
    }

    /** The chart: north up, x east to the right, z south down. */
    static void chart(UiCanvas c, Layout l, Data data, Reader reader, double[] frame) {
        int n = l.chart();
        int x0 = l.chartX();
        int y0 = l.chartY();
        double per = frame[2] / n; // blocks a pixel
        double left = frame[0] - frame[2] / 2.0;
        double top = frame[1] - frame[2] / 2.0;
        double[] is = data.island();
        // the sea, its frame
        c.fill(x0 - 1, y0 - 1, x0 + n + 1, y0 + n + 1, INK_LIGHT);
        c.fill(x0, y0, x0 + n, y0 + n, PAPER);
        // the shallows, the land and its edge, in runs (worked out again only when the chart moves)
        for (int[] run : land(is, left, top, per, n)) {
            c.fill(x0 + run[1], y0 + run[0], x0 + run[2], y0 + run[0] + 1, run[3]);
        }
        // the land's woods: tufts pinned to the world (they keep their place as the chart closes in), a dozen pixels apart or so
        tufts(c, is, x0, y0, n, left, top, per);
        // the trail: dashed from the shore the reader comes from (the south's without a reader) to the X
        trail(c, data, reader, x0, y0, n, left, top, per);
        // the grid, every 16 pixels, over the sea and the land alike (faint)
        for (int g = 16; g < n; g += 16) {
            c.fill(x0 + g, y0, x0 + g + 1, y0 + n, 0x40A08060);
            c.fill(x0, y0 + g, x0 + n, y0 + g + 1, 0x40A08060);
        }
        // the X
        float xx = (float) (x0 + (data.x() + 0.5 - left) / per);
        float xz = (float) (y0 + (data.z() + 0.5 - top) / per);
        cross(c, xx, xz, 5.0F, 1.6F, X_DARK);
        cross(c, xx, xz, 4.4F, 1.0F, X_RED);
        rose(c, x0 + n - 25, y0 + 25, 14);
        scale(c, x0 + 6, y0 + n - 7, per);
        // the reader, over all of it
        if (reader != null) {
            float rx = (float) (x0 + (reader.x() - left) / per);
            float rz = (float) (y0 + (reader.z() - top) / per);
            boolean on = rx >= x0 + 3 && rx <= x0 + n - 3 && rz >= y0 + 3 && rz <= y0 + n - 3;
            if (on) {
                // facing: yaw 0 is south (+z, down the chart), 90 west (-x)
                double a = Math.toRadians(reader.yaw());
                arrow(c, rx, rz, (float) -Math.sin(a), (float) Math.cos(a), 7.0F, READER);
            } else {
                // at the edge, pointing out toward them
                float dx = rx - (x0 + n / 2.0F);
                float dz = rz - (y0 + n / 2.0F);
                float k = (n / 2.0F - 5.0F) / Math.max(Math.abs(dx), Math.abs(dz));
                float ex = x0 + n / 2.0F + dx * k;
                float ez = y0 + n / 2.0F + dz * k;
                float len = (float) Math.hypot(dx, dz);
                arrow(c, ex, ez, dx / len, dz / len, 6.5F, READER);
            }
        }
    }

    private static String landKey;
    private static java.util.List<int[]> landRuns = java.util.List.of();

    /** The land's runs on the chart ({row, from, to, ink}; the sea's paper left out), the last ones kept while the chart is the same. */
    static java.util.List<int[]> land(double[] is, double left, double top, double per, int n) {
        String key = java.util.Arrays.toString(is) + " " + left + " " + top + " " + per + " " + n;
        if (key.equals(landKey)) {
            return landRuns;
        }
        java.util.List<int[]> runs = new java.util.ArrayList<>();
        int[] kind = new int[n + 2];
        int[] above = new int[n + 2];
        int[] below = new int[n + 2];
        row(is, left, top, per, -1, n, above);
        row(is, left, top, per, 0, n, kind);
        for (int py = 0; py < n; py++) {
            row(is, left, top, per, py + 1, n, below);
            int start = 0;
            int ink = ink(kind, above, below, 0, n);
            for (int px = 1; px <= n; px++) {
                int next = px < n ? ink(kind, above, below, px, n) : -1;
                if (next != ink) {
                    if (ink != PAPER) {
                        runs.add(new int[] {py, start, px, ink});
                    }
                    start = px;
                    ink = next;
                }
            }
            int[] spare = above;
            above = kind;
            kind = below;
            below = spare;
        }
        landKey = key;
        landRuns = runs;
        return runs;
    }

    /** What each pixel of chart row {@code py} is: 0 sea, 1 shallows, 2 land (its column at its middle). */
    static void row(double[] is, double left, double top, double per, int py, int n, int[] out) {
        double z = top + (py + 0.5) * per;
        for (int px = 0; px < n; px++) {
            double x = left + (px + 0.5) * per;
            double dx = x - is[0];
            double dz = z - is[1];
            double d = Math.sqrt(dx * dx + dz * dz);
            double coast = IslandField.coast(is, Math.atan2(dz, dx));
            out[px] = d <= coast ? 2 : d <= coast + IslandField.SHELF * 0.35 ? 1 : 0;
        }
    }

    /** A pixel's ink: land (its edge where it meets the shallows or the sea), the shallows, or the sea's paper. */
    static int ink(int[] kind, int[] above, int[] below, int px, int n) {
        int k = kind[px];
        if (k == 2) {
            boolean edge = px > 0 && kind[px - 1] < 2 || px < n - 1 && kind[px + 1] < 2 || above[px] < 2 || below[px] < 2;
            return edge ? EDGE : LAND;
        }
        return k == 1 ? SHALLOWS : PAPER;
    }

    /** An X of two strokes at (x, y), {@code arm} pixels out each way, {@code half} thick. */
    static void cross(UiCanvas c, float x, float y, float arm, float half, int argb) {
        float s = half * 0.7071F;
        c.polygon(new float[] {x - arm - s, x - arm + s, x + arm + s, x + arm - s}, new float[] {y - arm + s, y - arm - s, y + arm - s,
            y + arm + s}, argb);
        c.polygon(new float[] {x + arm - s, x + arm + s, x - arm + s, x - arm - s}, new float[] {y - arm - s, y - arm + s, y + arm + s,
            y + arm - s}, argb);
    }

    /** An arrow at (x, y) pointing (dx, dy) (unit), {@code size} long: inked round, a pale rim, its colour. */
    static void arrow(UiCanvas c, float x, float y, float dx, float dy, float size, int argb) {
        head(c, x, y, dx, dy, size * 1.18F, INK);
        head(c, x, y, dx, dy, size, 0xFFF2E6C8);
        head(c, x, y, dx, dy, size * 0.72F, argb);
    }

    /** An arrowhead (a triangle) at (x, y) pointing (dx, dy), {@code size} from its middle to its tip. */
    static void head(UiCanvas c, float x, float y, float dx, float dy, float size, int argb) {
        float px = -dy;
        float py = dx;
        c.polygon(new float[] {x + dx * size, x - dx * size * 0.6F + px * size * 0.72F, x - dx * size * 0.6F - px * size * 0.72F},
            new float[] {y + dy * size, y - dy * size * 0.6F + py * size * 0.72F, y - dy * size * 0.6F - py * size * 0.72F}, argb);
    }

    /** The woods' tufts on the land: little dark triangles at world points a hashed jitter off a grid. */
    static void tufts(UiCanvas c, double[] is, int x0, int y0, int n, double left, double top, double per) {
        double step = per * 13.0;
        // a round step in blocks (so the tufts keep their place while the chart is the same zoom)
        double grid = 4.0;
        while (grid < step) {
            grid *= 2.0;
        }
        long gx0 = (long) Math.floor(left / grid);
        long gz0 = (long) Math.floor(top / grid);
        long count = (long) Math.ceil(n * per / grid) + 1;
        for (long i = 0; i <= count; i++) {
            for (long j = 0; j <= count; j++) {
                long h = (gx0 + i) * 0x9E3779B97F4A7C15L ^ (gz0 + j) * 0xC2B2AE3D27D4EB4FL;
                h ^= h >>> 29;
                h *= 0xBF58476D1CE4E5B9L;
                h ^= h >>> 32;
                double wx = (gx0 + i + ((h & 1023) / 1023.0) * 0.8) * grid;
                double wz = (gz0 + j + (((h >>> 10) & 1023) / 1023.0) * 0.8) * grid;
                double dx = wx - is[0];
                double dz = wz - is[1];
                double coast = IslandField.coast(is, Math.atan2(dz, dx));
                if (Math.sqrt(dx * dx + dz * dz) > coast - 4.0 * per || ((h >>> 20) & 3) == 0) {
                    continue; // at sea, on the very coast, or a clearing
                }
                float px = (float) (x0 + (wx - left) / per);
                float py = (float) (y0 + (wz - top) / per);
                if (px < x0 + 2 || px > x0 + n - 3 || py < y0 + 3 || py > y0 + n - 2) {
                    continue;
                }
                c.polygon(new float[] {px, px + 2.0F, px - 2.0F}, new float[] {py - 2.5F, py + 1.5F, py + 1.5F}, EDGE);
            }
        }
    }

    private static String shoreKey;
    private static double[] shore;

    /**
     * The X's nearest shore: the way from the X to the coast that is shortest (of 72 ways) and how far (blocks): {angle, reach}. Kept for
     * the last map read.
     */
    public static double[] shore(Data data) {
        String key = java.util.Arrays.toString(data.island()) + " " + data.x() + " " + data.z();
        if (key.equals(shoreKey)) {
            return shore;
        }
        double[] is = data.island();
        double best = Double.MAX_VALUE;
        double way = Math.PI / 2.0;
        for (int k = 0; k < 72; k++) {
            double a = k / 72.0 * Math.PI * 2.0;
            double d = 0.0;
            while (d < 4000.0) {
                double wx = data.x() + 0.5 + Math.cos(a) * d;
                double wz = data.z() + 0.5 + Math.sin(a) * d;
                if (Math.hypot(wx - is[0], wz - is[1]) > IslandField.coast(is, Math.atan2(wz - is[1], wx - is[0]))) {
                    break;
                }
                d += 2.0;
            }
            if (d < best) {
                best = d;
                way = a;
            }
        }
        shoreKey = key;
        shore = new double[] {way, best};
        return shore;
    }

    /** The trail: dashed from the X's nearest shore (land there) to the X, in the chart's red-brown, gently winding. */
    static void trail(UiCanvas c, Data data, Reader reader, int x0, int y0, int n, double left, double top, double per) {
        double[] way = shore(data);
        double a = way[0];
        double reach = way[1];
        double dash = per * 5.0;
        for (double d = 7.0 * per; d < reach; d += dash * 2.0) { // clear of the X itself
            double e = Math.min(reach, d + dash);
            // a gentle wave across the way, so it reads as a path walked rather than a ruled line
            double w0 = Math.sin(d / Math.max(1.0, reach) * Math.PI * 3.0) * per * 3.0;
            double w1 = Math.sin(e / Math.max(1.0, reach) * Math.PI * 3.0) * per * 3.0;
            float ax = (float) (x0 + (data.x() + 0.5 + Math.cos(a) * d - Math.sin(a) * w0 - left) / per);
            float az = (float) (y0 + (data.z() + 0.5 + Math.sin(a) * d + Math.cos(a) * w0 - top) / per);
            float bx = (float) (x0 + (data.x() + 0.5 + Math.cos(a) * e - Math.sin(a) * w1 - left) / per);
            float bz = (float) (y0 + (data.z() + 0.5 + Math.sin(a) * e + Math.cos(a) * w1 - top) / per);
            if (Math.min(ax, bx) < x0 + 1 || Math.max(ax, bx) > x0 + n - 1 || Math.min(az, bz) < y0 + 1 || Math.max(az, bz) > y0 + n - 1) {
                continue;
            }
            stroke(c, ax, az, bx, bz, 0.9F, ROUTE);
        }
    }

    /** A straight stroke from (ax, ay) to (bx, by), {@code half} thick. */
    static void stroke(UiCanvas c, float ax, float ay, float bx, float by, float half, int argb) {
        float dx = bx - ax;
        float dy = by - ay;
        float len = (float) Math.max(1e-3, Math.hypot(dx, dy));
        float px = -dy / len * half;
        float py = dx / len * half;
        c.polygon(new float[] {ax + px, bx + px, bx - px, ax - px}, new float[] {ay + py, by + py, by - py, ay - py}, argb);
    }

    /** The wax seal at a corner of the sheet, in its rank's colour, its stars' count pressed in it. */
    static void seal(UiCanvas c, int cx, int cy, int rank) {
        int wax = RANK_INK[rank];
        int dark = darker(wax);
        disc(c, cx, cy, 8.5F, dark);
        disc(c, cx, cy, 7.5F, wax);
        disc(c, cx - 1, cy - 1, 4.0F, lighter(wax));
        disc(c, cx, cy, 3.6F, wax);
        c.centered("\u2605", cx + 1, cy - 3, dark, false);
    }

    /** A disc of radius {@code r} (a sixteen-sided polygon). */
    static void disc(UiCanvas c, float cx, float cy, float r, int argb) {
        float[] xs = new float[16];
        float[] ys = new float[16];
        for (int k = 0; k < 16; k++) {
            double a = k / 16.0 * Math.PI * 2.0;
            xs[k] = (float) (cx + Math.cos(a) * r);
            ys[k] = (float) (cy + Math.sin(a) * r);
        }
        c.polygon(xs, ys, argb);
    }

    static int darker(int argb) {
        return 0xFF000000 | (((argb >> 16) & 255) * 3 / 5) << 16 | (((argb >> 8) & 255) * 3 / 5) << 8 | (argb & 255) * 3 / 5;
    }

    static int lighter(int argb) {
        int r = (argb >> 16) & 255;
        int g = (argb >> 8) & 255;
        int b = argb & 255;
        return 0xFF000000 | (r + (255 - r) * 2 / 5) << 16 | (g + (255 - g) * 2 / 5) << 8 | (b + (255 - b) * 2 / 5);
    }

    /** Blocks with thousands' commas. */
    static String blocks(double d) {
        return String.format(java.util.Locale.ROOT, "%,d", Math.round(d));
    }

    /** The compass rose: four long points (north's red), four short between, a ring, and N, E, S, W. */
    static void rose(UiCanvas c, int cx, int cy, int r) {
        // its own round of parchment, so it reads over the land
        disc(c, cx, cy, r + 9.5F, 0x66C5AA7D);
        disc(c, cx, cy, r + 8.5F, PAPER_LIGHT);
        // the ring
        for (int k = 0; k < 48; k++) {
            double a = k / 48.0 * Math.PI * 2.0;
            int px = (int) Math.round(cx + Math.cos(a) * (r - 4));
            int py = (int) Math.round(cy + Math.sin(a) * (r - 4));
            c.fill(px, py, px + 1, py + 1, INK_LIGHT);
        }
        // the short points (the half ways), then the long ones
        for (int k = 0; k < 4; k++) {
            double a = Math.PI / 4.0 + k * Math.PI / 2.0;
            point(c, cx, cy, a, r * 0.5F, 2.0F, INK_LIGHT, PAPER_DARK);
        }
        for (int k = 0; k < 4; k++) {
            double a = -Math.PI / 2.0 + k * Math.PI / 2.0;
            point(c, cx, cy, a, r * 0.86F, 3.0F, k == 0 ? X_RED : INK, k == 0 ? X_DARK : INK_LIGHT);
        }
        c.fill(cx - 1, cy - 1, cx + 1, cy + 1, PAPER_LIGHT);
        // the letters, just outside
        c.centered("N", cx + 1, cy - r - 8, X_DARK, false);
        c.centered("S", cx + 1, cy + r, INK, false);
        c.text("E", cx + r + 1, cy - 4, INK, false);
        c.text("W", cx - r - c.width("W"), cy - 4, INK, false);
    }

    /** One point of the rose: a long diamond out along {@code a}, its two halves lit and shaded. */
    static void point(UiCanvas c, int cx, int cy, double a, float len, float half, int lit, int shade) {
        float dx = (float) Math.cos(a);
        float dy = (float) Math.sin(a);
        float px = -dy;
        float py = dx;
        float tx = cx + dx * len;
        float ty = cy + dy * len;
        c.polygon(new float[] {cx, tx, cx + px * half}, new float[] {cy, ty, cy + py * half}, lit);
        c.polygon(new float[] {cx, cx - px * half, tx}, new float[] {cy, cy - py * half, ty}, shade);
    }

    /** A scale bar: a round number of blocks near 40 pixels long. */
    static void scale(UiCanvas c, int x, int y, double per) {
        double want = per * 60.0;
        double[] steps = {5, 10, 25, 50, 100, 250, 500, 1000};
        double blocks = steps[0];
        for (double s : steps) {
            if (s <= want) {
                blocks = s;
            }
        }
        int len = (int) Math.max(4, Math.round(blocks / per));
        c.fill(x, y, x + len, y + 2, INK);
        c.fill(x, y - 2, x + 1, y + 4, INK);
        c.fill(x + len - 1, y - 2, x + len, y + 4, INK);
        c.fill(x + len / 2, y, x + len, y + 2, PAPER_LIGHT);
        c.text((int) blocks + " blocks", x, y - 11, INK, false);
    }
}
