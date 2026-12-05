package com.hexhaki.piece.fleet;

import java.util.List;

/**
 * 5.0.5 (the owner: "painting the ship like different colors, the changing the flag, like being able to draw the flag yourself ... The
 * entire ship should be entirely customizable"; the pack's prompt: any 24-bit colour for her parts, a pixel banner drawn from scratch,
 * the cloth's shading and the wood's grain kept): how a ship looks beyond her model (pure: the game paints her texture with it,
 * client/fleet/ShipTextures; the hammer's menu edits it, ui/ShipyardView; the server checks it, server/ShipyardServer; FleetTests).
 *
 * <p>Her atlas (the pack's README: 512 x 512, its materials in 64-pixel swatches, the sails' two 256 tiles below them, the ensign at
 * (0,192)-(96,240)) is repainted region by region: each of her {@link ShipType.PaintGroup}s (one material swatch, or her sails' tiles)
 * takes its new colour times each pixel's brightness over the region's mean, so the grain, seams, folds and shading of the original stay
 * (and its alpha). Her flag is a 32 x 16 canvas over the ensign (each cell 3 x 3 of its pixels): 0 the cloth as it was, 1..16 one of
 * the {@link #PALETTE}'s colours, shaded by the cloth under it.
 */
public final class ShipLook {
    /** The flag canvas: 32 x 16 cells over the ensign's 96 x 48 pixels at (0, 192) of her atlas. */
    public static final int FLAG_W = 32;
    public static final int FLAG_H = 16;
    public static final int FLAG_X = 0;
    public static final int FLAG_Y = 192;
    public static final int FLAG_CELL = 3;
    /** A name's most characters. */
    public static final int NAME_MAX = 24;
    /** A paint not set: her own colour. */
    public static final int ORIGINAL = -1;

    /** The flag's colours (Minecraft's sixteen dyes; a cell's value 1..16), 0xRRGGBB. */
    public static final int[] PALETTE = {
        0xF9FFFE, 0x9D9D97, 0x474F52, 0x1D1D21, 0x835432, 0xB02E26, 0xF9801D, 0xFED83D,
        0x80C71F, 0x5E7C16, 0x169C9C, 0x3AB3DA, 0x3C44AA, 0x8932B8, 0xC74EBD, 0xF38BAA,
    };
    public static final String[] PALETTE_NAMES = {
        "White", "Light grey", "Grey", "Black", "Brown", "Red", "Orange", "Yellow",
        "Lime", "Green", "Cyan", "Light blue", "Blue", "Purple", "Magenta", "Pink",
    };

    private ShipLook() {
    }

    /** A fresh flag canvas (all cloth). */
    public static byte[] blankFlag() {
        return new byte[FLAG_W * FLAG_H];
    }

    /** Fresh paint for {@code type}: every group her own colour. */
    public static int[] originalPaint(ShipType type) {
        int[] p = new int[type.paintGroups.size()];
        java.util.Arrays.fill(p, ORIGINAL);
        return p;
    }

    /** Whether {@code paint} and {@code flag} are well formed for {@code type} (the server's check of what a client sends). */
    public static boolean valid(ShipType type, int[] paint, byte[] flag) {
        if (paint == null || paint.length != type.paintGroups.size() || flag == null || flag.length != FLAG_W * FLAG_H) {
            return false;
        }
        for (int p : paint) {
            if (p != ORIGINAL && (p < 0 || p > 0xFFFFFF)) {
                return false;
            }
        }
        for (byte b : flag) {
            if (b < 0 || b > PALETTE.length) {
                return false;
            }
        }
        return true;
    }

    /** A name as a captain may give it: printable characters only (no formatting codes), trimmed, at most {@link #NAME_MAX}. */
    public static String cleanName(String name) {
        if (name == null) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < name.length() && out.length() < NAME_MAX; i++) {
            char c = name.charAt(i);
            if (c >= ' ' && c != '§' && c != 127 && !Character.isISOControl(c) && !Character.isSurrogate(c)) {
                out.append(c);
            }
        }
        return out.toString().strip().replaceAll("\\s{2,}", " ");
    }

    /** Whether she looks as built (no paint, a blank flag). */
    public static boolean plain(int[] paint, byte[] flag) {
        if (paint != null) {
            for (int p : paint) {
                if (p != ORIGINAL) {
                    return false;
                }
            }
        }
        if (flag != null) {
            for (byte b : flag) {
                if (b != 0) {
                    return false;
                }
            }
        }
        return true;
    }

    /** A pixel's brightness (0..255), ARGB. */
    static double luma(int argb) {
        return 0.299 * (argb >> 16 & 0xFF) + 0.587 * (argb >> 8 & 0xFF) + 0.114 * (argb & 0xFF);
    }

    /** The mean colour (0xRRGGBB) of the opaque pixels of {@code rects} in {@code base} (w wide): a group's colour as built. */
    public static int meanColour(int[] base, int w, int h, List<int[]> rects) {
        long r = 0;
        long g = 0;
        long b = 0;
        long n = 0;
        for (int[] q : rects) {
            for (int y = Math.max(0, q[1]); y < Math.min(h, q[3]); y++) {
                for (int x = Math.max(0, q[0]); x < Math.min(w, q[2]); x++) {
                    int c = base[y * w + x];
                    if ((c >>> 24) > 8) {
                        r += c >> 16 & 0xFF;
                        g += c >> 8 & 0xFF;
                        b += c & 0xFF;
                        n++;
                    }
                }
            }
        }
        return n == 0 ? 0x808080 : (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n);
    }

    /** {@code rgb} carried by the brightness ratio {@code k} (the original pixel's over its region's mean), alpha {@code a}. */
    public static int shade(int rgb, double k, int a) {
        int r = (int) Math.round(Math.min(255.0, (rgb >> 16 & 0xFF) * k));
        int g = (int) Math.round(Math.min(255.0, (rgb >> 8 & 0xFF) * k));
        int b = (int) Math.round(Math.min(255.0, (rgb & 0xFF) * k));
        return a << 24 | r << 16 | g << 8 | b;
    }

    /**
     * Her atlas painted: {@code base} (ARGB, w x h) with each group of {@code groups} whose {@code paint} is set recoloured, then her
     * flag's cells drawn over the ensign. A new array; {@code base} is left as it was.
     */
    /** 5.1.3: her livery (0 her standard atlas, 1 the pack's alternate) and her sail cloth (0 heraldic, 1 plain) as built. */
    public static final int STANDARD = 0;
    public static final int HERALDIC = 0;
    public static final int PLAIN = 1;

    /** Whether {@code livery} and {@code sails} are hers to choose (a livery the pack gives her; plain sails only with a plain tile). */
    public static boolean validCloth(ShipType bare, int livery, int sails) {
        return livery >= 0 && livery < bare.liveries.size() && (sails == HERALDIC || sails == PLAIN && bare.sailCloth != null);
    }

    /** Whether she looks as built in all of it: no paint, no flag, her standard livery, her heraldic sails. */
    public static boolean plain(int[] paint, byte[] flag, int livery, int sails) {
        return livery == STANDARD && sails == HERALDIC && plain(paint, flag);
    }

    /**
     * 5.1.3: her atlas with plain canvas on her sails: the plain tile copied over the heraldic one ({@code tiles}: {heraldic, plain},
     * the same size; alpha and all); the atlas itself where she has none or the tiles do not fit it.
     */
    public static int[] cloth(int[] atlas, int w, int h, int[][] tiles) {
        if (tiles == null) {
            return atlas;
        }
        int[] to = tiles[0];
        int[] from = tiles[1];
        int tw = to[2] - to[0];
        int th = to[3] - to[1];
        if (tw != from[2] - from[0] || th != from[3] - from[1] || Math.max(to[2], from[2]) > w || Math.max(to[3], from[3]) > h
            || Math.min(Math.min(to[0], to[1]), Math.min(from[0], from[1])) < 0) {
            return atlas;
        }
        int[] out = atlas.clone();
        for (int y = 0; y < th; y++) {
            System.arraycopy(atlas, (from[1] + y) * w + from[0], out, (to[1] + y) * w + to[0], tw);
        }
        return out;
    }

    public static int[] apply(int[] base, int w, int h, List<ShipType.PaintGroup> groups, int[] paint, byte[] flag) {
        int[] out = base.clone();
        for (int i = 0; i < groups.size() && paint != null && i < paint.length; i++) {
            if (paint[i] == ORIGINAL) {
                continue;
            }
            List<int[]> rects = groups.get(i).rects();
            double mean = luma(0xFF000000 | meanColour(base, w, h, rects));
            if (mean < 1.0) {
                mean = 1.0;
            }
            for (int[] q : rects) {
                for (int y = Math.max(0, q[1]); y < Math.min(h, q[3]); y++) {
                    for (int x = Math.max(0, q[0]); x < Math.min(w, q[2]); x++) {
                        int c = base[y * w + x];
                        out[y * w + x] = shade(paint[i], luma(c) / mean, c >>> 24);
                    }
                }
            }
        }
        if (flag != null && flag.length == FLAG_W * FLAG_H && w >= FLAG_X + FLAG_W * FLAG_CELL && h >= FLAG_Y + FLAG_H * FLAG_CELL) {
            double mean = luma(0xFF000000 | meanColour(base, w, h, List.of(flagRect())));
            if (mean < 1.0) {
                mean = 1.0;
            }
            for (int cy = 0; cy < FLAG_H; cy++) {
                for (int cx = 0; cx < FLAG_W; cx++) {
                    int v = flag[cy * FLAG_W + cx];
                    if (v <= 0 || v > PALETTE.length) {
                        continue;
                    }
                    for (int dy = 0; dy < FLAG_CELL; dy++) {
                        for (int dx = 0; dx < FLAG_CELL; dx++) {
                            int x = FLAG_X + cx * FLAG_CELL + dx;
                            int y = FLAG_Y + cy * FLAG_CELL + dy;
                            int c = base[y * w + x];
                            // the cloth's folds kept, gently (a flag's colour reads true): halfway between flat and the cloth's shading
                            double k = 0.5 + 0.5 * luma(c) / mean;
                            out[y * w + x] = shade(PALETTE[v - 1], k, (c >>> 24) == 0 ? 0 : 255);
                        }
                    }
                }
            }
        }
        return out;
    }

    /** The ensign's pixels in her atlas: (x0, y0, x1, y1). */
    public static int[] flagRect() {
        return new int[] {FLAG_X, FLAG_Y, FLAG_X + FLAG_W * FLAG_CELL, FLAG_Y + FLAG_H * FLAG_CELL};
    }

    /** Each flag cell's cloth shading (its pixels' brightness over the ensign's mean), for drawing the canvas as the cloth will show it. */
    public static double[] clothShade(int[] base, int w, int h) {
        double[] k = new double[FLAG_W * FLAG_H];
        if (w < FLAG_X + FLAG_W * FLAG_CELL || h < FLAG_Y + FLAG_H * FLAG_CELL) {
            java.util.Arrays.fill(k, 1.0);
            return k;
        }
        double mean = Math.max(1.0, luma(0xFF000000 | meanColour(base, w, h, List.of(flagRect()))));
        for (int cy = 0; cy < FLAG_H; cy++) {
            for (int cx = 0; cx < FLAG_W; cx++) {
                double sum = 0;
                for (int dy = 0; dy < FLAG_CELL; dy++) {
                    for (int dx = 0; dx < FLAG_CELL; dx++) {
                        sum += luma(base[(FLAG_Y + cy * FLAG_CELL + dy) * w + FLAG_X + cx * FLAG_CELL + dx]);
                    }
                }
                k[cy * FLAG_W + cx] = 0.5 + 0.5 * sum / (FLAG_CELL * FLAG_CELL) / mean;
            }
        }
        return k;
    }

    /** The flag's colour as the canvas cell's own (0xRRGGBB), or -1 for the cloth. */
    public static int cellColour(byte v) {
        return v <= 0 || v > PALETTE.length ? -1 : PALETTE[v - 1];
    }

    /** A flood fill of the canvas from (x, y) with {@code value} (4-connected, the cells of the starting value). */
    public static void fill(byte[] flag, int x, int y, byte value) {
        if (x < 0 || y < 0 || x >= FLAG_W || y >= FLAG_H) {
            return;
        }
        byte from = flag[y * FLAG_W + x];
        if (from == value) {
            return;
        }
        int[] stack = new int[FLAG_W * FLAG_H];
        int top = 0;
        stack[top++] = y * FLAG_W + x;
        flag[y * FLAG_W + x] = value;
        while (top > 0) {
            int at = stack[--top];
            int ax = at % FLAG_W;
            int ay = at / FLAG_W;
            int[][] next = {{ax - 1, ay}, {ax + 1, ay}, {ax, ay - 1}, {ax, ay + 1}};
            for (int[] n : next) {
                if (n[0] >= 0 && n[1] >= 0 && n[0] < FLAG_W && n[1] < FLAG_H && flag[n[1] * FLAG_W + n[0]] == from) {
                    flag[n[1] * FLAG_W + n[0]] = value;
                    stack[top++] = n[1] * FLAG_W + n[0];
                }
            }
        }
    }

    /** A brush stroke at (x, y): {@code size} 1 or 2 cells square, mirrored left-right if {@code mirror}. */
    public static void brush(byte[] flag, int x, int y, int size, boolean mirror, byte value) {
        for (int dy = 0; dy < size; dy++) {
            for (int dx = 0; dx < size; dx++) {
                set(flag, x + dx, y + dy, value);
                if (mirror) {
                    set(flag, FLAG_W - 1 - (x + dx), y + dy, value);
                }
            }
        }
    }

    static void set(byte[] flag, int x, int y, byte value) {
        if (x >= 0 && y >= 0 && x < FLAG_W && y < FLAG_H) {
            flag[y * FLAG_W + x] = value;
        }
    }

    /** HSV (h 0..360, s and v 0..1) to 0xRRGGBB. */
    public static int hsv(double h, double s, double v) {
        h = ((h % 360) + 360) % 360;
        double c = v * s;
        double x = c * (1 - Math.abs((h / 60.0) % 2 - 1));
        double m = v - c;
        double[] rgb = h < 60 ? new double[] {c, x, 0} : h < 120 ? new double[] {x, c, 0} : h < 180 ? new double[] {0, c, x}
            : h < 240 ? new double[] {0, x, c} : h < 300 ? new double[] {x, 0, c} : new double[] {c, 0, x};
        int r = (int) Math.round((rgb[0] + m) * 255);
        int g = (int) Math.round((rgb[1] + m) * 255);
        int b = (int) Math.round((rgb[2] + m) * 255);
        return r << 16 | g << 8 | b;
    }

    /** 0xRRGGBB to HSV ({h 0..360, s, v}). */
    public static double[] toHsv(int rgb) {
        double r = (rgb >> 16 & 0xFF) / 255.0;
        double g = (rgb >> 8 & 0xFF) / 255.0;
        double b = (rgb & 0xFF) / 255.0;
        double max = Math.max(r, Math.max(g, b));
        double min = Math.min(r, Math.min(g, b));
        double d = max - min;
        double h = d == 0 ? 0 : max == r ? 60 * (((g - b) / d) % 6) : max == g ? 60 * ((b - r) / d + 2) : 60 * ((r - g) / d + 4);
        return new double[] {(h + 360) % 360, max == 0 ? 0 : d / max, max};
    }

    /** "#RRGGBB" for 0xRRGGBB. */
    public static String hex(int rgb) {
        return String.format(java.util.Locale.ROOT, "#%06X", rgb & 0xFFFFFF);
    }

    /** 0xRRGGBB from "#RRGGBB" or "RRGGBB" (3-digit "#RGB" too), or -1 if it is not one. */
    public static int parseHex(String s) {
        if (s == null) {
            return -1;
        }
        String t = s.strip();
        if (t.startsWith("#")) {
            t = t.substring(1);
        }
        if (t.length() == 3) {
            t = "" + t.charAt(0) + t.charAt(0) + t.charAt(1) + t.charAt(1) + t.charAt(2) + t.charAt(2);
        }
        if (t.length() != 6) {
            return -1;
        }
        try {
            return Integer.parseInt(t, 16);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
