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
package com.hexhaki.piece.ui;

import com.hexhaki.piece.ruin.Find;
import com.hexhaki.piece.vault.Relic;
import com.hexhaki.piece.vault.VaultRules;
import java.util.List;

/**
 * What is written in the vaults, read as if off the stone itself (pure; client/vault/VaultScreen shows it): the round door with its three
 * hollows, each with its riddle and, once the reader has found a place that holds what it asks for, that place and the way to be led to
 * it; and the words cut in a chamber.
 */
public final class VaultView {
    /** A place the reader has found where a relic lies: which hollow asks for it, how far and which way, whether it is there. */
    public record Home(int hollow, Find find, int x, int z, long island, String far, boolean there) {
    }

    /** The door as it is: {@code asked} its three relics, {@code bits} which are in it. */
    public static final class Door {
        public int look;
        public int bits;
        public Relic[] asked = {Relic.SUN, Relic.DRAGON, Relic.LION};
        public List<Home> homes = List.of();
    }

    /** Stone, its light edge, its dark edge, its accent: of the sun, the dragon and the deep. */
    private static final int[][] STONE = {
        {0xFF8C6E45, 0xFFC29C63, 0xFF4A3821, 0xFFFFC95A}, {0xFF3A3F49, 0xFF6A7280, 0xFF1B1E25, 0xFFFF7A4E}, {0xFF2C6A66, 0xFF5BA59A, 0xFF123532, 0xFF7DF3E4},
    };
    private static final int CUT = 0xFF17120C;
    /** A known place: its name, how far under it. */
    private static final int LINE = 23;

    private VaultView() {
    }

    // ------------------------------------------------------------------------------------------------------------------ where
    /** The slab on a screen {@code w} by {@code h}. */
    public static int[] slab(int w, int h) {
        int wide = Math.min(384, w - 16);
        int tall = Math.min(224, h - 12);
        return new int[] {(w - wide) / 2, (h - tall) / 2, (w + wide) / 2, (h + tall) / 2};
    }

    static int[] close(int[] b) {
        return new int[] {b[2] - 20, b[1] + 6, b[2] - 6, b[1] + 20};
    }

    /** The slab of the words: as tall as they need. */
    static int[] table(int w, int h, int lines) {
        int wide = Math.min(306, w - 16);
        int tall = Math.min(h - 12, 66 + lines * 22);
        return new int[] {(w - wide) / 2, (h - tall) / 2, (w + wide) / 2, (h + tall) / 2};
    }

    static int[] column(int[] b, int i) {
        int gap = 6;
        int wide = (b[2] - b[0] - 20 - gap * 2) / 3;
        int x = b[0] + 10 + i * (wide + gap);
        return new int[] {x, b[1] + 36, x + wide, b[3] - 10};
    }

    /** The {@code k}th known place under hollow {@code i}. */
    static int[] line(int[] col, int k) {
        int y = col[3] - 4 - LINE * VaultRules.HOMES + k * LINE;
        return new int[] {col[0] + 3, y, col[2] - 3, y + LINE - 1};
    }

    private static boolean in(int[] b, double x, double y) {
        return x >= b[0] && x < b[2] && y >= b[1] && y < b[3];
    }

    /** What the mouse is on: "close", "go:n" (the nth known place), or null. */
    public static String at(int w, int h, Door d, double mx, double my) {
        int[] b = slab(w, h);
        if (in(close(b), mx, my)) {
            return "close";
        }
        int[] n = new int[3];
        for (int i = 0; i < d.homes.size(); i++) {
            Home home = d.homes.get(i);
            int k = n[home.hollow]++;
            if (k < VaultRules.HOMES && (d.bits >> home.hollow & 1) == 0 && in(line(column(b, home.hollow), k), mx, my)) {
                return "go:" + i;
            }
        }
        return null;
    }

    public static boolean closes(int w, int h, int lines, double mx, double my) {
        int[] b = table(w, h, lines);
        return in(close(b), mx, my) || !in(b, mx, my);
    }

    // ------------------------------------------------------------------------------------------------------------------ drawn
    /** A slab of the vault's stone: courses, a cut border, a light edge above and a dark one below. */
    private static void stone(UiCanvas c, int[] b, int look) {
        int[] s = STONE[look];
        c.fill(b[0] - 2, b[1] - 2, b[2] + 2, b[3] + 2, 0xFF000000);
        c.fill(b[0], b[1], b[2], b[3], s[0]);
        long seed = 91L + look;
        int course = 0;
        for (int y = b[1]; y < b[3]; y += 17) {
            int x = b[0] - (course++ % 2 == 0 ? 0 : 19);
            while (x < b[2]) {
                seed = seed * 6364136223846793005L + 1442695040888963407L;
                int wide = 30 + (int) (seed >>> 40 & 15);
                int tone = (int) (seed >>> 33 & 15) - 7;
                int x0 = Math.max(b[0], x);
                int x1 = Math.min(b[2], x + wide);
                int y1 = Math.min(b[3], y + 17);
                if (x1 > x0) {
                    c.fill(x0, y, x1, y1, DeckTint.shade(s[0], tone * 0.013));
                    c.fill(x0, y1 - 1, x1, y1, DeckTint.shade(s[0], -0.28));
                    c.fill(x1 - 1, y, x1, y1, DeckTint.shade(s[0], -0.24));
                    c.fill(x0, y, x1 - 1, y + 1, DeckTint.shade(s[0], 0.1));
                }
                x += wide;
            }
        }
        c.fill(b[0], b[1], b[2], b[1] + 2, s[1]);
        c.fill(b[0], b[1], b[0] + 2, b[3], DeckTint.shade(s[1], -0.12));
        c.fill(b[0], b[3] - 2, b[2], b[3], s[2]);
        c.fill(b[2] - 2, b[1], b[2], b[3], s[2]);
    }

    private static void sunk(UiCanvas c, int[] b, int look) {
        int[] s = STONE[look];
        c.gradient(b[0], b[1], b[2], b[3], DeckTint.shade(s[2], -0.35), DeckTint.shade(s[2], -0.1));
        c.fill(b[0], b[1], b[2], b[1] + 1, 0xFF000000);
        c.fill(b[0], b[1], b[0] + 1, b[3], 0xFF000000);
        c.fill(b[0], b[3] - 1, b[2], b[3], DeckTint.shade(s[1], -0.1));
        c.fill(b[2] - 1, b[1], b[2], b[3], DeckTint.shade(s[1], -0.1));
    }

    private static void ring(UiCanvas c, double x, double y, double r, int argb) {
        int n = 26;
        float[] xs = new float[n];
        float[] ys = new float[n];
        for (int i = 0; i < n; i++) {
            xs[i] = (float) (x + Math.cos(Math.PI * 2 * i / n) * r);
            ys[i] = (float) (y + Math.sin(Math.PI * 2 * i / n) * r);
        }
        c.polygon(xs, ys, argb);
    }

    private static void title(UiCanvas c, int[] b, int look, String over, String text) {
        c.text(text, b[0] + 11, b[1] + 10, CUT, false);
        c.text(text, b[0] + 10, b[1] + 9, 0xFFFFF4DC, false);
        c.text(over, b[0] + 11, b[1] + 22, CUT, false);
        c.text(over, b[0] + 10, b[1] + 21, DeckTint.shade(STONE[look][1], 0.35), false);
    }

    public static void door(UiCanvas c, int w, int h, Door d, Find vault, String over, double time) {
        int[] b = slab(w, h);
        c.fill(0, 0, w, h, 0x90000000);
        int left = Relic.ASKED - Integer.bitCount(d.bits);
        c.batch(() -> {
            stone(c, b, d.look);
            for (int i = 0; i < 3; i++) {
                sunk(c, column(b, i), d.look);
            }
        });
        title(c, b, d.look, "A door without a handle, and " + VaultRules.left(left) + ".", vault.label);
        DeckUi.closeButton(c, close(b), "close".equals(over));
        int[] n = new int[3];
        for (int i = 0; i < 3; i++) {
            hollow(c, column(b, i), d, i, time);
        }
        for (int i = 0; i < d.homes.size(); i++) {
            Home home = d.homes.get(i);
            int k = n[home.hollow]++;
            if (k < VaultRules.HOMES && (d.bits >> home.hollow & 1) == 0) {
                place(c, line(column(b, home.hollow), k), home, ("go:" + i).equals(over));
            }
        }
        for (int i = 0; i < 3; i++) {
            if ((d.bits >> i & 1) != 0) {
                continue;
            }
            int[] col = column(b, i);
            int y = line(col, 0)[1];
            DeckUi.label(c, n[i] == 0 ? "No place found" : "It lies at", col[0] + 6, y - 11, col[2] - 5);
            if (n[i] == 0) {
                c.wrap("Follow the riddle over the sea.", col[0] + 6, y + 1, col[2] - col[0] - 12, DeckUi.FAINT, 10, 3);
            }
        }
    }

    private static void hollow(UiCanvas c, int[] col, Door d, int i, double time) {
        Relic r = d.asked[i];
        boolean set = (d.bits >> i & 1) != 0;
        int x = (col[0] + col[2]) / 2;
        int y = col[1] + 27;
        int[] s = STONE[d.look];
        c.batch(() -> {
            ring(c, x, y + 0.6, 23, 0xFF000000);
            ring(c, x, y, 22, s[1]);
            ring(c, x, y + 0.8, 19.5, DeckTint.shade(s[0], -0.15));
            ring(c, x, y, 17.5, 0xFF08070A);
            if (set) {
                ring(c, x, y, 16.5 + 0.8 * Math.sin(time * 2.2 + i), r.colour & 0xFFFFFF | 0x66000000);
            } else {
                double glow = 0.5 + 0.5 * Math.sin(time * 1.4 + i * 1.7);
                ring(c, x, y, 16, r.colour & 0xFFFFFF | (int) (20 + 26 * glow) << 24);
                ring(c, x, y, 12.5, 0xFF0B0A0E);
            }
        });
        if (set) {
            c.item("hexhaki:relic_" + r.id, x - 14, y - 14, 28);
        }
        int wide = col[2] - col[0] - 12;
        int at = col[1] + 55;
        if (set) {
            c.centered(c.fit(r.label, wide), x, at, r.colour, false);
            int y0 = c.wrap("It is in its place.", col[0] + 6, at + 13, wide, DeckUi.DIM, 10, 2);
            c.wrap("\"" + r.riddle + "\"", col[0] + 6, y0 + 6, wide, DeckUi.FAINT, 10, 6);
        } else {
            c.wrap("\"" + r.riddle + "\"", col[0] + 6, at, wide, 0xFFEFE2C6, 10, Math.max(3, (line(col, 0)[1] - 14 - at) / 10));
        }
    }

    private static void place(UiCanvas c, int[] b, Home h, boolean lit) {
        if (lit) {
            DeckUi.round(c, b[0], b[1], b[2], b[3], 2, 0xFF4A3A22);
        }
        String far = h.there ? h.far : "Its stone is bare";
        c.text(c.fit(h.find.label, b[2] - b[0] - 6), b[0] + 3, b[1] + 2, lit ? DeckUi.BRASS_LIGHT : DeckUi.TEXT, false);
        c.text(far, b[0] + 3, b[1] + 12, h.there ? DeckUi.DIM : 0xFFB0604A, false);
        if (lit) {
            c.text("Lead me", b[2] - 3 - c.width("Lead me"), b[1] + 12, DeckUi.BRASS_LIGHT, false);
        }
    }

    /** The words in a chamber. */
    public static void words(UiCanvas c, int w, int h, int look, List<String> lines, boolean close) {
        int[] b = table(w, h, lines.size());
        c.fill(0, 0, w, h, 0x90000000);
        int[] in = {b[0] + 10, b[1] + 36, b[2] - 10, b[3] - 10};
        c.batch(() -> {
            stone(c, b, look);
            sunk(c, in, look);
        });
        title(c, b, look, "The sun comes up in the east and goes down in the west.", "The Four Kings");
        DeckUi.closeButton(c, close(b), close);
        int y = in[1] + 9;
        for (String line : lines) {
            y = c.wrap(line, in[0] + 9, y, in[2] - in[0] - 18, 0xFFEFE2C6, 11, 2) + 7;
        }
    }

    /** Colours made lighter and darker. */
    private static final class DeckTint {
        static int shade(int argb, double by) {
            int out = argb & 0xFF000000;
            for (int s = 0; s <= 16; s += 8) {
                double v = argb >> s & 255;
                v = by >= 0 ? v + (255 - v) * by : v * (1 + by);
                out |= (int) Math.max(0, Math.min(255, v)) << s;
            }
            return out;
        }
    }
}
