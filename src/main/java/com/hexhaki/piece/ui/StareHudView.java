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

import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.stare.StareGame;
import com.hexhaki.piece.stare.StareMoment;
import com.hexhaki.piece.stare.StareTrick;

/**
 * What the screen shows in a staring contest, in place of every other bar (pure, on any {@link UiCanvas}): along the foot of it what holds
 * the player's eyes open on the left, what may close the partner's on the right, each on its key; over them two eyes that close as the
 * nerve behind them goes, and the rounds won between them. What the partner tries lights up its one right answer, a ring round it running
 * out; when they waver the tricks light up. After a match the prizes take their place.
 */
public final class StareHudView {
    static final String SHEET = "hexhaki:textures/piece/cosy/stare.png";
    static final int PATCH = 26;
    static final int PITCH = 44;
    /** What it takes of the screen: to either side of the middle, and from the bottom up. */
    public static final int HALF = 158;
    public static final int HIGH = 96;
    /** What they say stands at the top, never over the eyes the player looks into; everything else begins below its three lines. */
    static final int BELOW = 42;
    public static final int POP = 28;

    static final int INK = 0xFF1C2140;
    static final int ICE = 0xFFE4F1F7;
    static final int ICE_LOW = 0xFFBCD6E4;
    static final int ROSE = 0xFFFFE3E4;
    static final int ROSE_LOW = 0xFFF4BBC4;
    static final int GOLD = 0xFFFFD166;
    static final int CREAM = 0xFFFFF4E4;
    static final int DEEP = 0xFF2B3566;
    static final int WINE = 0xFF8C2F4B;

    /** What there is to show. */
    public static final class State {
        public String name = "";
        public String[] keys = {"Z", "X", "C", "V", "B", "N", "M"};
        public StareMoment moment = new StareMoment();
        /** Of a tick. */
        public double partial;
        /** How far the look is off their eyes (tenths of a degree); negative: not out of the player's own eyes, nothing to show. */
        public double off;
        public int wins;
        public int theirWins;
        /** Ticks left of the count before a round, and which match this is (0: the first). */
        public double counts;
        public int match;
        /** The player's own tricks: ready again (0..1), how new each still is (0..1), known to be their weakness. */
        public double ready = 1.0;
        public final double[] fresh = {1.0, 1.0, 1.0};
        public final boolean[] found = new boolean[3];
        public String said = "";
        public double saidFor = -1.0;
        public String pop = "";
        public int popInk = GOLD;
        public double popFor = -1.0;
        /** Holding the key that stops (0..1). */
        public double leaving;
        public double time;
        /** 0..1: in and out with the contest. */
        public double shown = 1.0;
    }

    private StareHudView() {
    }

    /** What is said of {@code what} under their face ("": nothing). */
    public static String pop(StareGame.Event what) {
        return switch (what) {
            case GO -> "Don't blink!";
            case HELD -> "Held!";
            case SHARP -> "Not even close!";
            case WRONG -> "Wrong one!";
            case MISSED -> "Your eyes sting!";
            case SHRUGS -> "They shrug it off";
            case LANDS -> "It got to them";
            case SOFT -> "They can't resist that!";
            case GOTCHA -> "Got them!";
            case WAVERS -> "They waver! Now!";
            case THEY_BLINK -> "They blinked!";
            case I_BLINK -> "You blinked!";
            default -> "";
        };
    }

    public static int popInk(StareGame.Event what) {
        return switch (what) {
            case WRONG, MISSED, I_BLINK -> 0xFFFF9AA2;
            case SHRUGS -> 0xFFC6CCDD;
            case SOFT, GOTCHA -> 0xFFFFA9C2;
            case SHARP, THEY_BLINK, WAVERS -> GOLD;
            default -> CREAM;
        };
    }

    public static void draw(UiCanvas c, int width, int height, State s) {
        double k = CosyScene.smooth(s.shown);
        if (k <= 0.01) {
            return;
        }
        StareMoment m = s.moment;
        int cx = width / 2;
        int top = height - 42 + (int) Math.round((1.0 - k) * 70.0);
        c.gradient(0, top - 50, width, height, 0x000E1230, 0xB40E1230);
        int lines = CosyHudView.lines(c, s.said, Math.min(300, width - 60) - c.width(s.name + "  ")).size();
        CosyHudView.said(c, width, 10 + lines * 10, s.name, s.said, s.saidFor);
        if (m.phase == StareGame.Phase.CHOOSE) {
            prizes(c, cx, top, s);
        } else if (m.phase == StareGame.Phase.AGAIN) {
            again(c, cx, top, s);
        } else if (m.phase != StareGame.Phase.PRIZE) {
            patches(c, cx, top, width, s);
            eyes(c, cx, top - 31, s);
        }
        middle(c, width, height, s);
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    private static void patches(UiCanvas c, int cx, int top, int width, State s) {
        StareMoment m = s.moment;
        boolean on = m.phase == StareGame.Phase.STARE;
        int pitch = Math.min(PITCH, (width - 40) / 6);
        double age = m.theirsAge + s.partial;
        boolean tries = on && m.theirs != StareTrick.NONE && m.answer == 0;
        for (int i = 0; i < 6; i++) {
            StareTrick trick = StareTrick.key(i);
            int x = cx + (i < 3 ? -12 - (3 - i) * pitch : 12 + (i - 3) * pitch) + pitch / 2;
            boolean wanted = tries && trick == m.theirs;
            boolean now = on && i >= 3 && m.waver >= 0;
            double held = m.theirs == trick && m.answer > 0 ? CosyScene.smooth((StareGame.TRICK - age) / 10.0) : 0.0;
            boolean mine = m.mine == trick;
            double dim = i < 3 ? tries && !wanted ? 0.45 : 0.0 : s.ready < 1.0 && !mine ? 0.5 : 0.0;
            // the answer stands out more and more, the longer it is waited for
            double calls = wanted ? CosyScene.smooth((age - 3.0) / 8.0) : now && s.ready >= 1.0 ? 0.5 : 0.0;
            patch(c, x, top + PATCH / 2, i, i, trick.title, s, calls, held > 0.0 || mine, dim, i >= 3);
            if (wanted) {
                double left = 1.0 - age / StareGame.WINDOW;
                CosyHudView.arc(c, x, top + PATCH / 2.0F, 19.0, 0.0, 1.0, 3.0F, INK);
                CosyHudView.arc(c, x, top + PATCH / 2.0F, 19.0, 0.0, Math.max(0.0, left), 1.8F, left < 0.35 ? 0xFFFF7A86 : GOLD);
                CosyHudView.small(c, trick.told, x, top - 17, GOLD, 0.8F);
            }
            if (i >= 3) {
                if (s.ready < 1.0) {
                    CosyHudView.arc(c, x, top + PATCH / 2.0F, 9.0, 0.0, s.ready, 2.0F, 0xE0FFFFFF);
                }
                // how much of its wit is left in it
                int wide = (int) Math.round((PATCH - 6) * s.fresh[i - 3]);
                c.fill(x - PATCH / 2 + 3, top + PATCH - 5, x + PATCH / 2 - 3, top + PATCH - 3, 0x60401828);
                c.fill(x - PATCH / 2 + 3, top + PATCH - 5, x - PATCH / 2 + 3 + wide, top + PATCH - 3, 0xFFE8627F);
                if (s.found[i - 3]) {
                    c.texture(CosyHudView.SHEET, x + PATCH / 2 - 7, top - 4, 10, 10, 0, 48, 14, 14, 128, 64);
                }
            }
        }
        if (s.leaving > 0.0) {
            CosyHudView.small(c, "Giving in...", cx, top + PATCH + 5, GOLD, 0.8F);
            c.fill(cx - 20, top + PATCH + 13, cx - 20 + (int) Math.round(40 * s.leaving), top + PATCH + 14, GOLD);
        }
    }

    private static void patch(UiCanvas c, int x, int y, int icon, int key, String text, State s, double calls, boolean on, double dim, boolean rose) {
        c.push();
        c.translate(x, y + (on ? 1 : 0));
        c.scale((float) (1.0 + calls * (0.10 + 0.05 * Math.sin(s.time * 0.5))));
        int h = PATCH / 2;
        int border = calls > 0.3 ? GOLD : INK;
        int face = on ? GOLD : rose ? ROSE : ICE;
        int low = on ? 0xFFF0B24A : rose ? ROSE_LOW : ICE_LOW;
        c.batch(() -> {
            c.fill(-h + 1, h, h - 1, h + 2, 0x660E1230);
            c.fill(-h + 1, -h, h - 1, h, border);
            c.fill(-h, -h + 1, h, h - 1, border);
            c.fill(-h + 1, -h + 1, h - 1, 2, face);
            c.fill(-h + 1, 2, h - 1, h - 1, low);
        });
        if (icon < 8) {
            c.texture(SHEET, -8, -9, 16, 16, icon * 16, 0, 16, 16, 128, 16);
        } else {
            c.texture(CosyHudView.SHEET, -8, -9, 16, 16, (icon - 8) % 8 * 16, (icon - 8) / 8 * 16, 16, 16, 128, 64);
        }
        if (dim > 0.0) {
            c.fill(-h + 1, -h + 1, h - 1, h - 1, (int) (255 * dim) << 24 | 0x1C2140);
        }
        c.pop();
        String cap = s.keys[key];
        int w = c.width(cap) + 5;
        c.fill(x - h - 3, y - h - 5, x - h - 3 + w, y - h + 5, INK);
        c.fill(x - h - 2, y - h - 4, x - h - 4 + w, y - h + 4, calls > 0.3 ? 0xFFB06A12 : rose ? WINE : DEEP);
        c.text(cap, x - h, y - h - 4, CREAM, false);
        CosyHudView.small(c, text, x, y + h + 5, calls > 0.3 ? GOLD : dim > 0.0 ? 0xFFA9AFC6 : CREAM, c.width(text) > 52 ? 0.7F : 0.8F);
    }

    // ------------------------------------------------------------------------------------------------------ the two nerves, the rounds

    private static void eyes(UiCanvas c, int cx, int y, State s) {
        StareMoment m = s.moment;
        gauge(c, cx - 92, y, m.nerve, s, false, m.phase == StareGame.Phase.BLINK && m.blinked);
        gauge(c, cx + 92, y, m.theirNerve, s, true, m.phase == StareGame.Phase.BLINK && !m.blinked);
        // a heart for every round won, the player's from the left
        for (int i = 0; i < StareGame.ROUNDS; i++) {
            heart(c, cx - 14 - (StareGame.ROUNDS - 1 - i) * 13, y, i < s.wins, s, i);
            heart(c, cx + 14 + i * 13, y, StareGame.ROUNDS - 1 - i < s.theirWins, s, i + 2);
        }
        CosyHudView.small(c, "to", cx, y - 3, 0xFFC6CCDD, 0.8F);
    }

    private static void heart(UiCanvas c, int x, int y, boolean full, State s, int n) {
        int beat = full && Math.floorMod((int) (s.time / 3.0) - n * 2, 24) < 2 ? 1 : 0;
        c.texture(CosyHudView.SHEET, x - 6, y - 6 - beat, 12, 12, full ? 0 : 16, 48, 14, 14, 128, 64);
    }

    /** An eye that closes as the nerve behind it goes, and how much is left of it. */
    private static void gauge(UiCanvas c, int x, int y, double nerve, State s, boolean theirs, boolean blinked) {
        double k = blinked ? 0.0 : Math.max(0.0, Math.min(1.0, nerve));
        double low = CosyScene.smooth((0.4 - k) / 0.4);
        double shakes = low * 0.9 * Math.sin(s.time * 2.1);
        int side = theirs ? 1 : -1;
        int ex = x + side * 34;
        double open = blinked ? 0.0 : 0.22 + 0.78 * CosyScene.smooth(k * 1.15);
        int iris = theirs ? 0xFFE8627F : 0xFF5AA0DC;
        c.batch(() -> {
            for (int row = -7; row <= 7; row++) {
                double half = 12.0 * Math.sqrt(Math.max(0.0, 1.0 - row * row / 52.0));
                int w = (int) Math.round(half);
                int at = (int) Math.round(ex + shakes);
                if (w <= 0) {
                    continue;
                }
                c.fill(at - w - 1, y + row, at + w + 1, y + row + 1, INK);
                boolean seen = Math.abs(row) <= 6.0 * open;
                c.fill(at - w, y + row, at + w, y + row + 1, seen ? low > 0.5 ? 0xFFFFE4E2 : 0xFFFFFFFF : theirs ? 0xFFF4BBC4 : 0xFFBCD6E4);
                if (seen && Math.abs(row) <= 4) {
                    int i = Math.abs(row) == 4 ? 3 : 4;
                    c.fill(at - i, y + row, at + i, y + row + 1, iris);
                    if (Math.abs(row) <= 2) {
                        c.fill(at - 2, y + row, at + 2, y + row + 1, INK);
                    }
                    if (row == -2 || row == -3) {
                        c.fill(at + 1, y + row, at + 3, y + row + 1, 0xFFFFFFFF);
                    }
                }
            }
            int lid = (int) Math.round(6.0 * open);
            c.fill(ex - 11, y - lid - 1, ex + 11, y - lid, INK);
            // the bar beside it, running out toward it
            int from = theirs ? x - 30 : x - 18;
            c.fill(from - 1, y - 4, from + 49, y + 4, INK);
            c.fill(from, y - 3, from + 48, y + 3, 0xFF39406A);
            int w = (int) Math.round(48 * k);
            int ink = k < 0.3 ? 0xFFFF7A86 : theirs ? 0xFFE8627F : 0xFF6FBCEB;
            int x0 = theirs ? from + 48 - w : from;
            c.fill(x0, y - 3, x0 + w, y + 3, ink);
            c.fill(x0, y - 3, x0 + w, y - 1, 0x50FFFFFF);
        });
        CosyHudView.small(c, theirs ? s.name : "You", theirs ? x - 6 : x + 6, y - 13, CREAM, 0.8F);
    }

    // ------------------------------------------------------------------------------------------------------ over their face

    private static void middle(UiCanvas c, int width, int height, State s) {
        StareMoment m = s.moment;
        int cx = width / 2;
        int cy = height / 2;
        if (m.phase == StareGame.Phase.STARE && s.off >= 0.0) {
            // where the player looks, and how far off their eyes it is
            double off = CosyScene.smooth((s.off - StareGame.STEADY) / (double) (StareGame.STRAY - StareGame.STEADY));
            int ink = FireInk.mix(0xFFF4DE, 0xFF6F80, off);
            CosyHudView.arc(c, cx, cy, 7.0 + 3.0 * off, 0.0, 1.0, 0.9F, (int) (90 + 140 * off) << 24 | ink);
            PirateUi.circle(c, cx, cy, 1.0F, (int) (150 + 100 * off) << 24 | ink);
            if (off > 0.35) {
                c.bigCentered("Look into their eyes!", cx, cy + 16, (int) (255 * Math.min(1.0, off * 1.4)) << 24 | 0xFFC2C8, true, 0.9F);
            }
        }
        if (m.phase == StareGame.Phase.READY) {
            double left = s.counts;
            int n = (int) Math.ceil(left / 15.0);
            if (n >= 1 && n <= 3) {
                double into = 1.0 - (left / 15.0 - (n - 1));
                int a = (int) (255 * (1.0 - CosyScene.smooth((into - 0.6) / 0.4)));
                if (a > 8) {
                    c.bigCentered(Integer.toString(n), cx, BELOW + 30, a << 24 | 0xFFE6A8, true, (float) (3.4 - 0.7 * CosyScene.smooth(into * 3.0)));
                }
            }
            if (s.match == 0 && s.wins + s.theirWins == 0 && left > 12.0) {
                double k = CosyScene.smooth(s.time / 12.0);
                c.bigCentered("The staring contest", cx, BELOW, (int) (255 * k) << 24 | 0xFFF4E4, true, 1.5F);
                CosyHudView.small(c, "Keep your eyes on theirs. Whoever blinks first loses the round.", cx, BELOW + 17, (int) (255 * k) << 24 | 0xD5DCF2, 0.9F);
            }
        }
        if (s.popFor >= 0.0 && s.popFor < POP) {
            double k = s.popFor / POP;
            int a = (int) (255 * (1.0 - CosyScene.smooth((k - 0.6) / 0.4)));
            boolean big = m.phase == StareGame.Phase.BLINK;
            if (a > 8) {
                c.bigCentered(s.pop, cx, (int) (BELOW + 8 - 8 * CosyScene.smooth(k * 3.0)), a << 24 | s.popInk & 0xFFFFFF, true, big ? 2.2F : 1.3F);
            }
        }
    }

    /** Two colours mixed, without anything of the game's. */
    private static final class FireInk {
        static int mix(int a, int b, double k) {
            int out = 0;
            for (int shift = 0; shift <= 16; shift += 8) {
                int x = a >> shift & 255;
                int y = b >> shift & 255;
                out |= (int) Math.round(x + (y - x) * k) << shift;
            }
            return out;
        }
    }

    // ------------------------------------------------------------------------------------------------------ after it

    private static void prizes(UiCanvas c, int cx, int top, State s) {
        double in = CosyScene.smooth((s.moment.since + s.partial) / 10.0);
        int y = top + PATCH / 2 + (int) Math.round((1.0 - in) * 50.0);
        c.bigCentered("You win! What will it be?", cx, top - 26, (int) (255 * in) << 24 | 0xFFE6A8, true, 1.2F);
        int[] icons = {8 + 2, 6, 7};
        for (int i = 0; i < 3; i++) {
            patch(c, cx + (i - 1) * 62, y, icons[i], i, StareGame.Prize.byOrdinal(i).title, s, 0.5, false, 0.0, true);
        }
    }

    private static void again(UiCanvas c, int cx, int top, State s) {
        double in = CosyScene.smooth((s.moment.since + s.partial) / 10.0);
        int y = top + PATCH / 2 + (int) Math.round((1.0 - in) * 50.0);
        patch(c, cx - 34, y, 8 + 22, 0, "Rematch", s, 0.5, false, 0.0, false);
        patch(c, cx + 34, y, 8 + 18, 6, "That's enough", s, 0.0, false, 0.0, true);
        double left = 1.0 - (s.moment.since + s.partial) / StareGame.REMATCH;
        c.fill(cx - 30, top - 8, cx - 30 + (int) Math.round(60 * Math.max(0.0, left)), top - 7, 0xFFC6CCDD);
    }
}
