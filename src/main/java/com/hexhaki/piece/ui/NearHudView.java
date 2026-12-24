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
import com.hexhaki.piece.npc.Kiss;
import com.hexhaki.piece.npc.NearGame;

/**
 * What the screen shows hand in hand (npc/NearGame), in place of every other bar (pure, on any {@link UiCanvas}): the bed's quilted patches
 * along its foot, one a key, the last of them turning the rest over; how warm the two of them are in five hearts, the partner's wish in
 * gold; what the sneak and the jump key do beside them.
 */
public final class NearHudView {
    /** What there is to show. */
    public static final class State {
        public String name = "";
        public String[] keys = {"Z", "X", "C", "V", "B", "N", "M"};
        public String kissKey = "SHIFT";
        public String leaveKey = "SPACE";
        public int row;
        /** 0..1: the patches turned over (1 done). */
        public double turned = 1.0;
        /** Under way, asked for next, wished for. */
        public Kiss now = Kiss.HOLD;
        public Kiss next;
        public Kiss wish;
        /** 0..1 of what is under way. */
        public double done;
        /** 0..1 of the five hearts, eased, and as it is drawn between two ticks. */
        public double warmth;
        public double shownWarmth;
        public String pop = "";
        public double popFor = -1.0;
        public boolean leaving;
        public double time;
        /** 0..1: in and out with the scene. */
        public double shown = 1.0;
    }

    private static final String SHEET = "hexhaki:textures/piece/cosy/near.png";

    private NearHudView() {
    }

    /** What stands under the patch of {@code kiss} (null: the other row). */
    public static String text(Kiss kiss, int row) {
        if (kiss == null) {
            return row == 0 ? "More" : "Back";
        }
        return switch (kiss) {
            case STROKE -> "Stroke hair";
            case HUG -> "Hug";
            case BEHIND -> "Hug behind";
            case NOSES -> "Rub noses";
            case BOOP -> "Boop nose";
            case SQUISH -> "Squish";
            case WHISPER -> "Whisper";
            case TWIRL -> "Twirl";
            case CHEEK -> "Cheek kiss";
            case BROW -> "Brow kiss";
            case DIP -> "Dip";
            case LIFT -> "Lift";
            default -> "Kiss";
        };
    }

    /** Its picture's place on the sheet (tools/cosy_art.py's order: the patches', row by row). */
    static int icon(Kiss kiss, int row) {
        return kiss == null ? 12 + row : NearGame.all().indexOf(kiss);
    }

    public static void draw(UiCanvas c, int width, int height, State s) {
        double k = CosyScene.smooth(s.shown);
        if (k <= 0.01) {
            return;
        }
        int pitch = Math.min(CosyHudView.PITCH, (width - 24) / 7);
        int left = width / 2 - pitch * 7 / 2;
        int top = height - 42 + (int) Math.round((1.0 - k) * 60.0);
        c.gradient(0, top - 46, width, height, 0x00200A12, 0xB4200A12);
        Kiss[] row = NearGame.KEYS[s.row];
        double flip = CosyScene.smooth(s.turned);
        for (int i = 0; i < 7; i++) {
            Kiss kiss = row[i];
            int x = left + i * pitch + (pitch - CosyHudView.PATCH) / 2;
            boolean on = kiss != null && kiss == s.now;
            boolean elsewhere = kiss == null && s.wish != null && !java.util.Arrays.asList(row).contains(s.wish);
            // each turns over a moment after the one before it
            double own = Math.max(0.0, Math.min(1.0, flip * 1.6 - i * 0.1));
            patch(c, x, top, kiss, s, i, on, kiss != null && kiss == s.next, kiss != null && kiss == s.wish || elsewhere, own);
        }
        hearts(c, width / 2, top - 19, s);
        // what the two other keys do, on either side of the hearts
        int half = pitch * 7 / 2;
        hint(c, width / 2 - half + 6, top - 16, s.kissKey, "hold to kiss", s.now == Kiss.LIPS, false);
        hint(c, width / 2 + half - 6, top - 16, s.leaveKey, "let go", s.leaving, true);
    }

    private static void hint(UiCanvas c, int x, int y, String key, String text, boolean on, boolean right) {
        int wide = c.width(key) + 5;
        int all = wide + 4 + Math.round(c.width(text) * 0.8F);
        int at = right ? x - all : x;
        c.fill(at, y, at + wide, y + 10, CosyHudView.INK);
        c.fill(at + 1, y + 1, at + wide - 1, y + 9, on ? 0xFF9A5A1C : CosyHudView.WINE);
        c.text(key, at + 3, y + 1, 0xFFFFF4E4, false);
        c.bigText(text, at + wide + 4, y + 2, on ? CosyHudView.GOLD : 0xFFFFE3D2, true, 0.8F);
    }

    private static void hearts(UiCanvas c, int cx, int y, State s) {
        CosyHudView.hearts(c, cx, y, s.shownWarmth, s.time);
        if (s.popFor >= 0.0 && s.popFor < 40.0 && !s.pop.isEmpty()) {
            double k = s.popFor / 40.0;
            int alpha = (int) (255 * (1.0 - CosyScene.smooth((k - 0.65) / 0.35)));
            if (alpha > 8) {
                c.bigCentered(s.pop, cx, (int) (y - 6 - 8 * CosyScene.smooth(k * 2.0)), alpha << 24 | CosyHudView.GOLD & 0xFFFFFF, true, 1.0F);
            }
        } else if (s.wish != null) {
            String text = s.name + " wishes: " + text(s.wish, 0).toLowerCase(java.util.Locale.ROOT);
            CosyHudView.small(c, text, cx, y - 10, CosyHudView.GOLD, 0.8F);
        }
    }

    private static void patch(UiCanvas c, int x, int y, Kiss kiss, State s, int key, boolean on, boolean next, boolean wanted, double turned) {
        int lift = on || next ? 1 : 0;
        float cx = x + CosyHudView.PATCH / 2.0F;
        float cy = y + CosyHudView.PATCH / 2.0F + lift;
        c.push();
        c.translate(cx, cy);
        if (wanted) {
            // it asks to be picked
            c.scale((float) (1.0 + 0.05 * Math.sin(s.time * 0.25)));
        }
        int half = Math.max(2, (int) Math.round(CosyHudView.PATCH / 2.0 * turned));
        CosyHudView.quilt(c, half, wanted ? CosyHudView.GOLD : CosyHudView.INK, on ? CosyHudView.ROSE : next ? 0xFFF9D6A8 : CosyHudView.CREAM,
            on ? CosyHudView.ROSE_LOW : next ? 0xFFEDB97C : CosyHudView.CREAM_LOW);
        if (turned > 0.55) {
            int icon = icon(kiss, s.row);
            c.texture(SHEET, -8, -8, 16, 16, icon % 8 * 16, icon / 8 * 16, 16, 16, 128, 32);
        }
        c.pop();
        if (on && s.done > 0.0 && s.done < 1.0) {
            CosyHudView.arc(c, cx, cy, 17.0, 0.0, s.done, 2.0F, 0xFFFFD9E0);
        }
        // its key on a tag at the corner, what it does below
        String cap = s.keys[key];
        int w = c.width(cap) + 5;
        int kx = x - 3;
        int ky = y - 5 + lift;
        c.fill(kx, ky, kx + w, ky + 10, CosyHudView.INK);
        c.fill(kx + 1, ky + 1, kx + w - 1, ky + 9, wanted ? 0xFF9A5A1C : CosyHudView.WINE);
        c.text(cap, kx + 3, ky + 1, 0xFFFFF4E4, false);
        String text = text(kiss, s.row);
        CosyHudView.small(c, text, x + CosyHudView.PATCH / 2, y + CosyHudView.PATCH + 5, wanted ? CosyHudView.GOLD : 0xFFFFF0DE, c.width(text) > CosyHudView.PITCH * 1.2F ? 0.7F : 0.8F);
    }
}
