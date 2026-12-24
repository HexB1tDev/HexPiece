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
import com.hexhaki.piece.duo.Duo;
import com.hexhaki.piece.duo.DuoGame;
import com.hexhaki.piece.duo.DuoMove;

/**
 * What the screen shows while two are at a ship's decoration, in place of every other bar (pure, on any {@link UiCanvas}): a plank along
 * the foot of it with what the keys do there as six pictures, the last key held to go; the hearts over it. What the partner wishes for just
 * now shines, a ring round it running out.
 */
public final class DuoHudView {
    static final String SHEET = "hexhaki:textures/piece/cosy/duo.png";
    static final int PATCH = 26;
    static final int PITCH = 48;
    /** What it takes of the screen: to either side of the middle, and from the bottom up, three lines of theirs included. */
    public static final int HALF = 176;
    public static final int HIGH = 118;
    public static final int POP = 34;

    static final int INK = 0xFF2A1A12;
    static final int WOOD = 0xE0533521;
    static final int WOOD_LIGHT = 0xE0704A2E;
    static final int ROPE = 0xFFE2BE84;
    static final int CREAM = 0xFFFFF4E4;
    static final int CREAM_LOW = 0xFFE9D3AE;
    static final int ROSE = 0xFFFFE0E0;
    static final int ROSE_LOW = 0xFFF2B4BC;
    static final int GOLD = 0xFFFFD166;
    static final int WINE = 0xFF8C2F4B;

    /** What there is to show. */
    public static final class State {
        public String name = "";
        public String[] keys = {"Z", "X", "C", "V", "B", "N", "M"};
        public Duo scene = Duo.TEA;
        public DuoMove move = DuoMove.NONE;
        /** Whether its key is down, and its height can be held. */
        public boolean holding;
        /** 0..1 of the five hearts. */
        public double warmth;
        public DuoMove wish = DuoMove.NONE;
        /** How much of the wish's time is left (0..1). */
        public double wishLeft;
        public String said = "";
        public double saidFor = -1.0;
        public String pop = "";
        public double popFor = -1.0;
        /** Holding the key that stops (0..1). */
        public double leaving;
        public double time;
        /** 0..1: in and out with the scene. */
        public double shown = 1.0;
    }

    private DuoHudView() {
    }

    /** What is said of {@code what} beside the hearts ("": nothing). */
    public static String pop(DuoGame.Event what) {
        return what == DuoGame.Event.GRANTED ? "Just what they wanted!" : what == DuoGame.Event.FULL ? "Their heart is full!" : "";
    }

    public static void draw(UiCanvas c, int width, int height, State s) {
        double k = CosyScene.smooth(s.shown);
        if (k <= 0.01) {
            return;
        }
        int cx = width / 2;
        int y = height - 34 + (int) Math.round((1.0 - k) * 64.0);
        int pitch = Math.min(PITCH, (width - 12) / 7);
        c.gradient(0, y - 52, width, height, 0x00190E08, 0xB4190E08);
        int half = pitch * 7 / 2 + 2;
        plank(c, cx - half, y - 9, cx + half, y + 9);
        for (int i = 0; i < 6; i++) {
            DuoMove move = s.scene.move(i);
            boolean wished = s.wish == move;
            int x = cx + (int) Math.round((i - 3.0) * pitch);
            patch(c, x, y, s, i, move, wished);
        }
        leave(c, cx + 3 * pitch, y, s);
        CosyHudView.hearts(c, cx, y - 36, s.warmth, s.time);
        if (s.popFor >= 0.0 && s.popFor < POP) {
            double p = s.popFor / POP;
            int alpha = (int) (255 * (1.0 - CosyScene.smooth((p - 0.6) / 0.4)));
            if (alpha > 8) {
                c.bigText(s.pop, cx + 42, (int) (y - 33 - 5 * CosyScene.smooth(p * 2.5)), alpha << 24 | GOLD & 0xFFFFFF, true, 0.9F);
            }
        } else if (s.wish != DuoMove.NONE) {
            // in words too, beside the hearts
            String wish = "They'd love: " + s.wish.text;
            c.bigText(wish, cx + 42, y - 33, GOLD, true, 0.8F);
        }
        CosyHudView.said(c, width, y - 42, s.name, s.said, s.saidFor);
    }

    private static void plank(UiCanvas c, int x0, int y0, int x1, int y1) {
        c.batch(() -> {
            c.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, INK);
            c.fill(x0, y0, x1, y1, WOOD);
            c.fill(x0, y0, x1, y0 + 2, WOOD_LIGHT);
            for (int x = x0 + 9; x < x1 - 14; x += 31) {
                c.fill(x, y0 + 5 + x % 3 * 3, x + 12, y0 + 6 + x % 3 * 3, 0x502A1A12); // (the grain)
            }
            c.fill(x0 + 3, y0 + 7, x0 + 5, y0 + 9, ROPE);
            c.fill(x1 - 5, y0 + 7, x1 - 3, y0 + 9, ROPE);
        });
    }

    private static void patch(UiCanvas c, int x, int y, State s, int key, DuoMove move, boolean wished) {
        boolean on = s.move == move;
        c.push();
        c.translate(x, y + (on ? 1 : 0));
        c.scale((float) (wished ? 1.06 + 0.05 * Math.sin(s.time * 0.35) : 1.0));
        int h = PATCH / 2;
        boolean rose = key >= 3;
        int face = on ? GOLD : rose ? ROSE : CREAM;
        int low = on ? 0xFFF0B24A : rose ? ROSE_LOW : CREAM_LOW;
        c.batch(() -> {
            c.fill(-h + 1, h, h - 1, h + 2, 0x66190E08);
            c.fill(-h + 1, -h, h - 1, h, wished ? GOLD : INK);
            c.fill(-h, -h + 1, h, h - 1, wished ? GOLD : INK);
            c.fill(-h + 1, -h + 1, h - 1, 2, face);
            c.fill(-h + 1, 2, h - 1, h - 1, low);
        });
        c.texture(SHEET, -8, -8, 16, 16, move.icon % 8 * 16, move.icon / 8 * 16, 16, 16, 128, 48);
        c.pop();
        if (wished) {
            CosyHudView.arc(c, x, y, 19.0, 0.0, 1.0, 3.0F, INK);
            CosyHudView.arc(c, x, y, 19.0, 0.0, Math.max(0.02, s.wishLeft), 1.8F, GOLD);
        }
        cap(c, x - h - 3, y - h - 5, s.keys[key], wished ? 0xFFB06A12 : rose ? WINE : 0xFF4A2E1C);
        CosyHudView.small(c, on && s.holding && move.most > 0 ? "Holding" : move.text, x, y + h + 5, wished || on ? GOLD : CREAM, c.width(move.text) > 54 ? 0.7F : 0.8F);
    }

    private static void cap(UiCanvas c, int x, int y, String key, int ink) {
        int w = c.width(key) + 5;
        c.fill(x, y, x + w, y + 10, INK);
        c.fill(x + 1, y + 1, x + w - 1, y + 9, ink);
        c.text(key, x + 3, y + 1, CREAM, false);
    }

    private static void leave(UiCanvas c, int x, int y, State s) {
        int h = PATCH / 2;
        c.fill(x - h + 1, y - h, x + h - 1, y + h, INK);
        c.fill(x - h, y - h + 1, x + h, y + h - 1, INK);
        c.fill(x - h + 1, y - h + 1, x + h - 1, y + h - 1, 0xFF6B4630);
        c.bigCentered(s.keys[Duo.LEAVE], x, y - 6, CREAM, true, 1.4F);
        if (s.leaving > 0.0) {
            CosyHudView.arc(c, x, y, 19.0, 0.0, 1.0, 3.0F, INK);
            CosyHudView.arc(c, x, y, 19.0, 0.0, s.leaving, 1.8F, GOLD);
        }
        CosyHudView.small(c, "Hold to go", x, y + h + 5, s.leaving > 0.0 ? GOLD : CREAM_LOW, 0.8F);
    }
}
