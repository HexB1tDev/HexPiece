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

    /**
     * The flag's colours (Minecraft's sixteen dyes; a cell's value 1..16), 0xRRGGBB. 5.1.7 (the owner: "the black that you pick from the
     * color of like the flag, it should be actual black. Like it's kind of grayish instead of pure black"): its Black is pure black (the
     * dye's own 0x1D1D21 is grey on cloth).
     */
    public static final int[] PALETTE = {
        0xF9FFFE, 0x9D9D97, 0x474F52, 0x000000, 0x835432, 0xB02E26, 0xF9801D, 0xFED83D,
        0x80C71F, 0x5E7C16, 0x169C9C, 0x3AB3DA, 0x3C44AA, 0x8932B8, 0xC74EBD, 0xF38BAA,
    };
    /** 5.1.7: the Paint tab's sixteen presets: the dyes as Minecraft colours them (its Black the dye's own, so painted wood keeps its grain). */
    public static final int[] PRESETS = {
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
        return apply(base, w, h, groups, paint, flag, null);
    }

    /**
     * 5.1.7: the same with her banner sails' tile ({@code banner}: {@link #banner}; null: none) left out of her paint: those sails are
     * her flag (the owner: "you shouldn't like pick the color of the sails ... At least not the ones that have like the banner, because
     * like they should be the same color as the banner that you picked").
     */
    public static int[] apply(int[] base, int w, int h, List<ShipType.PaintGroup> groups, int[] paint, byte[] flag, int[] banner) {
        int[] out = base.clone();
        for (int i = 0; i < groups.size() && paint != null && i < paint.length; i++) {
            if (paint[i] == ORIGINAL) {
                continue;
            }
            List<int[]> rects = outside(groups.get(i).rects(), banner);
            if (rects.isEmpty()) {
                continue;
            }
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
        if (drawn(flag) && w >= FLAG_X + FLAG_W * FLAG_CELL && h >= FLAG_Y + FLAG_H * FLAG_CELL) {
            // 5.1.4 (the owner: "no matter what color you paint it, the skull is always in the back"): a drawn flag is all of her
            // ensign: each cell its colour, every undrawn one the ensign's own plain cloth (its field), no emblem showing through;
            // folds kept gently (fold)
            int field = field(base, w, h, flagRect());
            for (int cy = 0; cy < FLAG_H; cy++) {
                for (int cx = 0; cx < FLAG_W; cx++) {
                    int v = flag[cy * FLAG_W + cx];
                    int colour = v > 0 && v <= PALETTE.length ? PALETTE[v - 1] : field;
                    for (int dy = 0; dy < FLAG_CELL; dy++) {
                        for (int dx = 0; dx < FLAG_CELL; dx++) {
                            int x = FLAG_X + cx * FLAG_CELL + dx;
                            int y = FLAG_Y + cy * FLAG_CELL + dy;
                            int c = base[y * w + x];
                            out[y * w + x] = shade(colour, fold(x - FLAG_X, FLAG_W * FLAG_CELL), (c >>> 24) == 0 ? 0 : 255);
                        }
                    }
                }
            }
        }
        return out;
    }

    /** 5.1.4: whether anything is drawn on {@code flag}. */
    public static boolean drawn(byte[] flag) {
        if (flag == null || flag.length != FLAG_W * FLAG_H) {
            return false;
        }
        for (byte b : flag) {
            if (b > 0) {
                return true;
            }
        }
        return false;
    }

    /** 5.1.4: a flag's folds across its fly, as its brightness at {@code x} of {@code width} (two soft folds, five hundredths deep). */
    public static double fold(int x, int width) {
        return 0.96 + 0.04 * Math.cos(2.0 * Math.PI * 2.0 * (x + 0.5) / Math.max(1, width));
    }

    /**
     * 5.1.4: the colour most of {@code rect} is (its plain cloth or ground; opaque pixels only), 0xRRGGBB: its pixels counted in close
     * shades (eight levels a channel apart: a cloth's grain is many shades of one colour, an emblem's flat colour only one), the mean of
     * the commonest.
     */
    public static int field(int[] base, int w, int h, int[] rect) {
        java.util.Map<Integer, int[]> buckets = new java.util.HashMap<>();
        int[] best = null;
        for (int y = Math.max(0, rect[1]); y < Math.min(h, rect[3]); y++) {
            for (int x = Math.max(0, rect[0]); x < Math.min(w, rect[2]); x++) {
                int c = base[y * w + x];
                if ((c >>> 24) < 128) {
                    continue;
                }
                int key = (c >> 19 & 0x1F) << 10 | (c >> 11 & 0x1F) << 5 | (c >> 3 & 0x1F);
                int[] b = buckets.computeIfAbsent(key, k -> new int[4]);
                b[0]++;
                b[1] += c >> 16 & 0xFF;
                b[2] += c >> 8 & 0xFF;
                b[3] += c & 0xFF;
                if (best == null || b[0] > best[0]) {
                    best = b;
                }
            }
        }
        if (best == null) {
            return 0x808080;
        }
        return Math.round(best[1] / (float) best[0]) << 16 | Math.round(best[2] / (float) best[0]) << 8 | Math.round(best[3] / (float) best[0]);
    }

    static int distance(int a, int b) {
        return Math.abs((a >> 16 & 0xFF) - (b >> 16 & 0xFF)) + Math.abs((a >> 8 & 0xFF) - (b >> 8 & 0xFF)) + Math.abs((a & 0xFF) - (b & 0xFF));
    }

    /**
     * 5.1.4: her whole look composed from her (pure; client/fleet/ShipTextures makes her texture of it): her livery's atlas {@code base},
     * plain canvas on her sails if chosen, her paint, her drawn flag on her ensign and over the whole of her banner sails, and her name
     * on her stern's plate (the owner: "the name on the back should also self-update"). A new array.
     *
     * <p>5.1.7 (the owner, with a screenshot of a sail painted black and their flag a small grey patch in its middle: "Make sure that
     * they are the same as the flag, and that the flag fills the entire thing. It's like the entire fucking sail is the flag ... for
     * every single one of them"): every hull's banner sails (each sail drawn from her heraldic tile: the starters' mainsails and
     * topsails, the brigs' courses, the flagships' banner sails) take her drawn flag over all of that tile, stretched to it; they are
     * never painted (her other sails are); with no flag drawn they keep her own banner as built; plain cloth (the flagships' choice)
     * with no flag drawn has no banner, and paints like her other sails (5.2.3: a flag drawn fills them in plain cloth too).
     */
    public static int[] compose(int[] base, int w, int h, ShipType bare, int[] paint, byte[] flag, int sails, String name) {
        int[] cloth = sails == PLAIN ? cloth(base, w, h, bare.sailCloth) : base;
        int[] banner = banner(bare, sails, flag);
        int[] out = apply(cloth, w, h, bare.paintGroups, paint, flag, banner);
        if (banner != null && drawn(flag)) {
            // 5.1.8 (the owner, testing the Wyrm: "There's still a few banners that are not like our color ... Like the sales"): every
            // tile her flag fills (ShipType.flagTiles): her banner sails' and, on the brigs and the flagships, her other square sails'
            int field = field(base, w, h, flagRect());
            for (int[] tile : bare.flagTiles) {
                bannerSail(out, w, h, tile, flag, field);
            }
        }
        if (name != null && !name.isEmpty() && bare.namePlate != null) {
            plate(out, w, h, bare.namePlate, name);
        }
        return out;
    }

    /**
     * 5.1.7: her banner sails' tile in her atlas (every hull's (0,256)-(256,512)), else null. 5.2.3 (the owner, testing 5.2.2 on a
     * flagship in plain cloth, every sail teal and her pennants flying the flag: "flags are still bugged, I made the banner but the sails
     * are still plain colors"): a drawn flag fills her banner sails whatever her cloth; plain cloth has no banner only while no flag is
     * drawn (its sails then plain canvas, painted as her others).
     */
    public static int[] banner(ShipType bare, int sails, byte[] flag) {
        return sails == PLAIN && !drawn(flag) ? null : bare.emblemTile;
    }

    /** 5.1.7: the parts of {@code rects} (x0, y0, x1, y1) outside {@code cut} (null: {@code rects} as they are). */
    public static List<int[]> outside(List<int[]> rects, int[] cut) {
        if (cut == null) {
            return rects;
        }
        List<int[]> out = new java.util.ArrayList<>();
        for (int[] r : rects) {
            int x0 = Math.max(r[0], cut[0]);
            int y0 = Math.max(r[1], cut[1]);
            int x1 = Math.min(r[2], cut[2]);
            int y1 = Math.min(r[3], cut[3]);
            if (x0 >= x1 || y0 >= y1) {
                out.add(r);
                continue;
            }
            // above, below, then left and right of the cut (within its rows)
            add(out, r[0], r[1], r[2], y0);
            add(out, r[0], y1, r[2], r[3]);
            add(out, r[0], y0, x0, y1);
            add(out, x1, y0, r[2], y1);
        }
        return out;
    }

    static void add(List<int[]> out, int x0, int y0, int x1, int y1) {
        if (x0 < x1 && y0 < y1) {
            out.add(new int[] {x0, y0, x1, y1});
        }
    }

    /**
     * 5.1.7: her drawn flag over the whole of her banner sails' tile {@code t}: the 32 x 16 cells stretched to it (8 x 16 pixels each on
     * a 256 tile), each its colour, an undrawn cell her ensign's own cloth ({@code field}, as her ensign shows it), so the sail IS her
     * flag; nothing of the emblem or the tile's border left; the cloth only in its seams ({@link #seam}); every pixel's alpha kept.
     */
    static void bannerSail(int[] out, int w, int h, int[] t, byte[] flag, int field) {
        int tw = t[2] - t[0];
        int th = t[3] - t[1];
        if (t[0] < 0 || t[1] < 0 || t[2] > w || t[3] > h || tw < FLAG_W || th < FLAG_H) {
            return;
        }
        for (int y = t[1]; y < t[3]; y++) {
            int cy = Math.min(FLAG_H - 1, (y - t[1]) * FLAG_H / th);
            for (int x = t[0]; x < t[2]; x++) {
                int cx = Math.min(FLAG_W - 1, (x - t[0]) * FLAG_W / tw);
                int v = flag[cy * FLAG_W + cx];
                int colour = v > 0 && v <= PALETTE.length ? PALETTE[v - 1] : field;
                int i = y * w + x;
                out[i] = shade(colour, seam(x - t[0], y - t[1], tw, th), out[i] >>> 24);
            }
        }
    }

    /**
     * 5.1.7: a banner sail's cloth over its flag, as a brightness at (x, y) of a {@code w} x {@code h} tile: its panels' seams (every
     * eighth of its width, a pixel 8% darker) and two soft bellies across it (3% at most); black stays black.
     */
    public static double seam(int x, int y, int w, int h) {
        int panel = Math.max(2, w / 8);
        double k = 0.985 + 0.015 * Math.cos(2.0 * Math.PI * 2.0 * (x + 0.5) / Math.max(1, w));
        if (x % panel == 0 && x > 0) {
            k *= 0.92;
        }
        return k;
    }

    /**
     * 5.1.4: her name on her stern's plate: the plate's ground over its old name (its most common colour inside its border), her name
     * in capitals in the old name's colour (the one most unlike the ground), five by seven pixels a letter, centred; letters closer when
     * it is long, cut short if it still does not fit.
     */
    static void plate(int[] out, int w, int h, int[] r, String name) {
        int x0 = r[0] + 2;
        int x1 = r[2] - 2;
        int y0 = r[1] + 2;
        int y1 = r[3] - 2;
        if (r[0] < 0 || r[1] < 0 || r[2] > w || r[3] > h || x1 - x0 < 8 || y1 - y0 < 7) {
            return;
        }
        int[] inner = {x0, y0, x1, y1};
        int ground = field(out, w, h, inner);
        int ink = ground;
        java.util.Map<Integer, Integer> count = new java.util.HashMap<>();
        for (int y = y0; y < y1; y++) {
            for (int x = x0; x < x1; x++) {
                count.merge(out[y * w + x] & 0xFFFFFF, 1, Integer::sum);
            }
        }
        for (java.util.Map.Entry<Integer, Integer> e : count.entrySet()) {
            if (e.getValue() >= 6 && distance(e.getKey(), ground) > distance(ink, ground)) {
                ink = e.getKey();
            }
        }
        for (int y = y0; y < y1; y++) {
            for (int x = x0; x < x1; x++) {
                out[y * w + x] = out[y * w + x] & 0xFF000000 | ground;
            }
        }
        StringBuilder text = new StringBuilder();
        for (char c : name.toUpperCase(java.util.Locale.ROOT).toCharArray()) {
            text.append(PlateFont.has(c) ? c : ' ');
        }
        String t = text.toString().strip();
        int room = x1 - x0;
        int pitch = t.length() * 6 - 1 <= room ? 6 : 5;
        while (t.length() * pitch - (pitch - 5) > room && !t.isEmpty()) {
            t = t.substring(0, t.length() - 1).stripTrailing();
        }
        int width = t.length() * pitch - (pitch - 5);
        int left = x0 + (room - width) / 2;
        int top = y0 + (y1 - y0 - 7) / 2;
        for (int i = 0; i < t.length(); i++) {
            int[] rows = PlateFont.glyph(t.charAt(i));
            for (int gy = 0; gy < 7; gy++) {
                for (int gx = 0; gx < 5; gx++) {
                    if ((rows[gy] >> (4 - gx) & 1) != 0) {
                        int x = left + i * pitch + gx;
                        int y = top + gy;
                        out[y * w + x] = out[y * w + x] & 0xFF000000 | ink;
                    }
                }
            }
        }
    }

    /** The ensign's pixels in her atlas: (x0, y0, x1, y1). */
    public static int[] flagRect() {
        return new int[] {FLAG_X, FLAG_Y, FLAG_X + FLAG_W * FLAG_CELL, FLAG_Y + FLAG_H * FLAG_CELL};
    }

    /** 5.1.4: each flag cell's shading as her ensign shows a drawn flag (its folds: {@link #fold}), for the canvas. */
    public static double[] foldShade() {
        double[] k = new double[FLAG_W * FLAG_H];
        for (int i = 0; i < k.length; i++) {
            k[i] = fold((i % FLAG_W) * FLAG_CELL + FLAG_CELL / 2, FLAG_W * FLAG_CELL);
        }
        return k;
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
