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
package com.hexhaki.piece.fleet;

import java.util.ArrayList;
import java.util.List;

/**
 * Every sail of a ship in a colour of its own. Her sails share a tile or two of her atlas ({@link ShipType.Sail}), so a sail her captain
 * has coloured cannot be drawn from it: it is drawn from a sheet of her own instead ({@link #sheet}), a cell for each coloured sail with
 * the same cloth, grain and seams in its colour. What a sail is given is one number: any 24-bit colour, or none, and whether the banner
 * shows on it. The banner is what the sail would carry uncoloured: her captain's drawn flag, or the emblem she was built with. On a
 * coloured sail the flag's field, the one colour it is drawn on ({@link #device}), gives way to the sail's: a skull drawn on black is a
 * skull on the crimson sail. A sail not touched (0) is drawn from her atlas as every sail was before.
 *
 * <p>Pure: client/fleet/ShipTextures makes a texture of the sheet, client/fleet/LitGeo draws the sails from it, ui/ShipyardView edits the
 * numbers and server/ShipyardServer checks them.
 */
public final class SailPaint {
    /** A sail as she was built, her flag on it if she has one. */
    public static final int AS_BUILT = 0;
    /** Set where the low 24 bits are the sail's colour. */
    public static final int COLOURED = 1 << 24;
    /** Set where no banner shows on the sail. */
    public static final int BARE = 1 << 25;
    static final int ALL = COLOURED | BARE | 0xFFFFFF;
    /** A cell of the sheet: the cloth's side, and the strip under it for the cloth's edges (pixels). */
    public static final int CLOTH = 256;
    public static final int EDGE = 8;
    /** The most sails a ship may have (the wire's bound). */
    public static final int MOST = 16;
    /** How far a pixel may be from its cloth's colour, at the pixel's own brightness, and be cloth (a seam, a fold); more, it is the emblem. */
    static final double EMBLEM = 52.0;

    private SailPaint() {
    }

    /** Every sail of {@code type} as built. */
    public static int[] blank(ShipType type) {
        return new int[type.bare.sails.size()];
    }

    /** Whether {@code sails} is well formed for {@code type} (the server's check of what a client sends, and of what a save holds). */
    public static boolean valid(ShipType type, int[] sails) {
        if (sails == null || sails.length != type.bare.sails.size()) {
            return false;
        }
        for (int v : sails) {
            if ((v & ~ALL) != 0 || (v & COLOURED) == 0 && (v & 0xFFFFFF) != 0) {
                return false;
            }
        }
        return true;
    }

    public static boolean plain(int[] sails) {
        if (sails != null) {
            for (int v : sails) {
                if (v != AS_BUILT) {
                    return false;
                }
            }
        }
        return true;
    }

    /** A sail's colour (0xRRGGBB), or -1 for her own cloth's. */
    public static int colour(int sail) {
        return (sail & COLOURED) == 0 ? -1 : sail & 0xFFFFFF;
    }

    /** {@code sail} in {@code rgb} (-1: her own cloth again), its banner shown or not as before. */
    public static int coloured(int sail, int rgb) {
        return sail & BARE | (rgb < 0 ? 0 : COLOURED | rgb & 0xFFFFFF);
    }

    public static boolean bare(int sail) {
        return (sail & BARE) != 0;
    }

    /** {@code sail} with its banner shown or not, its colour kept. */
    public static int bare(int sail, boolean bare) {
        return bare ? sail | BARE : sail & ~BARE;
    }

    /** Whether a banner can show on {@code sail}: her heraldic tile's, or one her drawn flag fills. */
    public static boolean carries(ShipType type, ShipType.Sail sail) {
        return same(sail.tile(), type.bare.emblemTile) || flagged(type.bare, sail);
    }

    private static boolean flagged(ShipType bare, ShipType.Sail sail) {
        for (int[] tile : bare.flagTiles) {
            if (same(tile, sail.tile())) {
                return true;
            }
        }
        return false;
    }

    private static boolean same(int[] a, int[] b) {
        return a != null && b != null && java.util.Arrays.equals(a, b);
    }

    /** The sails {@code rig} carries that are drawn from the sheet, in its cells' order: their places in {@code type}'s list. */
    public static List<Integer> cells(ShipType type, String rig, int[] sails) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; sails != null && i < sails.length && i < type.bare.sails.size(); i++) {
            if (sails[i] != AS_BUILT && type.bare.sails.get(i).rigs().contains(rig)) {
                out.add(i);
            }
        }
        return out;
    }

    /** The sheet's width and height for {@code cells} sails. */
    public static int width(int cells) {
        return cells * CLOTH;
    }

    public static int height() {
        return CLOTH + EDGE;
    }

    /** A place in the sheet's cell {@code cell} of {@code cells}: {@code k} of the way across the sail's tile, as the sheet's u (0..1). */
    public static float u(int cell, int cells, double k) {
        return (float) ((cell + inside(k)) / cells);
    }

    /** The same down the tile, as the sheet's v. */
    public static float v(double k) {
        return (float) (inside(k) * CLOTH / height());
    }

    /** The middle of the edges' strip. */
    public static float edge() {
        return (float) ((CLOTH + EDGE / 2.0) / height());
    }

    /**
     * What is drawn on {@code flag}, without the field it is drawn on: the colour that more than half of the flag's rim is of, taken off from
     * the rim inwards as far as it goes (a skull's black eyes are not of the black round it). A flag with no such field is all device.
     */
    public static byte[] device(byte[] flag) {
        int w = ShipLook.FLAG_W;
        int h = ShipLook.FLAG_H;
        int[] times = new int[ShipLook.PALETTE.length + 1];
        List<Integer> reached = new ArrayList<>();
        for (int i = 0; i < w * h; i++) {
            if (i % w == 0 || i % w == w - 1 || i < w || i >= w * (h - 1)) {
                times[flag[i]]++;
                reached.add(i);
            }
        }
        int field = 0;
        for (int v = 1; v < times.length; v++) {
            field = 2 * times[v] > reached.size() ? v : field;
        }
        byte[] out = flag.clone();
        for (int k = 0; field > 0 && k < reached.size(); k++) {
            int i = reached.get(k);
            if (out[i] != field) {
                continue;
            }
            out[i] = 0;
            for (int n : new int[] {i % w > 0 ? i - 1 : -1, i % w < w - 1 ? i + 1 : -1, i - w, i + w}) {
                if (n >= 0 && n < w * h && out[n] == field) {
                    reached.add(n);
                }
            }
        }
        return out;
    }

    /** Whether {@code flag} leaves nothing to be seen of the colour of a sail it is on. */
    public static boolean covers(byte[] flag) {
        for (byte v : device(flag)) {
            if (v == 0) {
                return false;
            }
        }
        return true;
    }

    /** (A cell's rim kept a hair inside it: never the cell beside it.) */
    private static double inside(double k) {
        double rim = 0.02 / CLOTH;
        return Math.max(rim, Math.min(1.0 - rim, k));
    }

    /**
     * The sheet of the coloured sails of {@code cells} ({@link #cells}): {@code base} her livery's atlas (ARGB, w x h), {@code flag} the
     * flag she flies, {@code cloth} her sail cloth (ShipLook.HERALDIC or PLAIN). ARGB, {@link #width} by {@link #height}.
     */
    public static int[] sheet(int[] base, int w, int h, ShipType type, List<Integer> cells, int[] sails, byte[] flag, int cloth) {
        ShipType bare = type.bare;
        int wide = width(cells.size());
        int[] out = new int[wide * height()];
        byte[] device = ShipLook.drawn(flag) ? device(flag) : null;
        for (int c = 0; c < cells.size(); c++) {
            ShipType.Sail sail = bare.sails.get(cells.get(c));
            cell(out, wide, c * CLOTH, base, w, h, bare, sail, sails[cells.get(c)], flagged(bare, sail) ? device : null, cloth);
        }
        return out;
    }

    private static void cell(int[] out, int wide, int left, int[] base, int w, int h, ShipType bare, ShipType.Sail sail, int value, byte[] flag,
                             int cloth) {
        boolean heraldic = same(sail.tile(), bare.emblemTile);
        // her plain cloth chosen: her heraldic sails are of it too, and have no emblem
        int[] tile = heraldic && cloth == ShipLook.PLAIN && bare.sailCloth != null ? bare.sailCloth[1] : sail.tile();
        heraldic &= tile == sail.tile();
        if (tile[0] < 0 || tile[1] < 0 || tile[2] > w || tile[3] > h) {
            return;
        }
        int tw = tile[2] - tile[0];
        int th = tile[3] - tile[1];
        int own = ShipLook.field(base, w, h, tile);
        double light = Math.max(1.0, ShipLook.luma(own));
        int colour = colour(value);
        int ground = colour < 0 ? own : colour;
        boolean banner = !bare(value);
        for (int y = 0; y < CLOTH; y++) {
            for (int x = 0; x < CLOTH; x++) {
                int c = base[(tile[1] + y * th / CLOTH) * w + tile[0] + x * tw / CLOTH];
                int a = c >>> 24;
                int put;
                int cell = flag == null || !banner ? 0 : flag[y * ShipLook.FLAG_H / CLOTH * ShipLook.FLAG_W + x * ShipLook.FLAG_W / CLOTH];
                if (cell > 0 && cell <= ShipLook.PALETTE.length) {
                    put = ShipLook.shade(ShipLook.PALETTE[cell - 1], ShipLook.seam(x, y, CLOTH, CLOTH), a);
                } else if (heraldic && emblem(c, own, light)) {
                    // the emblem she was built with: kept, or covered by the cloth (none shows round a drawn flag)
                    put = banner && flag == null ? c : ShipLook.shade(ground, ShipLook.seam(x, y, CLOTH, CLOTH), a);
                } else {
                    put = colour < 0 ? c : ShipLook.shade(ground, ShipLook.luma(c) / light, a);
                }
                out[y * wide + left + x] = put;
            }
        }
        int edge = ShipLook.shade(ground, 0.9, 255);
        for (int y = CLOTH; y < height(); y++) {
            java.util.Arrays.fill(out, y * wide + left, y * wide + left + CLOTH, edge);
        }
    }

    /** Whether the pixel {@code c} is of the emblem on a cloth of {@code own}: a hue the cloth has at no brightness. */
    static boolean emblem(int c, int own, double light) {
        double k = ShipLook.luma(c) / light;
        double off = Math.abs((c >> 16 & 0xFF) - (own >> 16 & 0xFF) * k) + Math.abs((c >> 8 & 0xFF) - (own >> 8 & 0xFF) * k)
            + Math.abs((c & 0xFF) - (own & 0xFF) * k);
        return off > EMBLEM;
    }

    /** The colour {@code sail} shows as built (0xRRGGBB): its cloth's, in the livery {@code base} and the cloth she has. */
    public static int own(int[] base, int w, int h, ShipType type, ShipType.Sail sail, int cloth) {
        int[] tile = same(sail.tile(), type.bare.emblemTile) && cloth == ShipLook.PLAIN && type.bare.sailCloth != null ? type.bare.sailCloth[1]
            : sail.tile();
        return base == null || tile[2] > w || tile[3] > h ? 0x808080 : ShipLook.field(base, w, h, tile);
    }

    /**
     * The sails of a ship saved before each had its own: the one colour her plain sails were painted in ({@code paint}'s "sails"), on
     * the sails that showed it. Nothing that her banner covered.
     */
    public static int[] fromPaint(ShipType type, int[] paint, byte[] flag, int cloth) {
        int[] out = blank(type);
        int group = group(type);
        if (group < 0 || paint == null || group >= paint.length || paint[group] == ShipLook.ORIGINAL) {
            return out;
        }
        int[] banner = ShipLook.banner(type.bare, cloth, flag);
        for (int i = 0; i < out.length; i++) {
            ShipType.Sail sail = type.bare.sails.get(i);
            boolean covered = same(sail.tile(), banner) || ShipLook.drawn(flag) && flagged(type.bare, sail);
            if (!covered && sail.tile()[1] >= CLOTH) {
                out[i] = coloured(AS_BUILT, paint[group]);
            }
        }
        return out;
    }

    /** Where {@code type}'s paint groups have her sails (-1: they have not): painted sail by sail here instead. */
    public static int group(ShipType type) {
        for (int i = 0; i < type.bare.paintGroups.size(); i++) {
            if ("sails".equals(type.bare.paintGroups.get(i).id())) {
                return i;
            }
        }
        return -1;
    }

    /**
     * The sails of a hull made into {@code next}: a sail of the same bone keeps what it had; one the old hull had not takes the sail's as
     * high on the nearest mast, so a black-sailed ship is black-sailed on every mast she gains.
     */
    public static int[] carry(ShipType old, int[] sails, ShipType next) {
        int[] out = blank(next);
        if (!valid(old, sails) || sails.length == 0) {
            return out;
        }
        List<ShipType.Sail> from = old.bare.sails;
        for (int i = 0; i < out.length; i++) {
            ShipType.Sail sail = next.bare.sails.get(i);
            int best = 0;
            double least = Double.MAX_VALUE;
            for (int j = 0; j < from.size(); j++) {
                double far = from.get(j).bone().equals(sail.bone()) ? -1.0
                    : 2.0 * Math.abs(from.get(j).level() - sail.level()) + Math.abs(from.get(j).mast() - sail.mast());
                if (far < least) {
                    least = far;
                    best = j;
                }
            }
            out[i] = sails[best];
        }
        return out;
    }
}
