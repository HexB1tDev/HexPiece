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

import com.hexhaki.piece.Gender;

/**
 * The start menu, drawn (pure, previewed by tools/preview/UiPreview): a parchment scroll over a dusk sea where a pirate ship sails, and on
 * it who the player is, male or female; then "Set Sail". Every player is a pirate: the Marines are the sea's own people, never a player's
 * side. No fighting style is picked (the fists are the game's own, a sword is anyone's).
 */
public final class CreationView {
    public static final String ASKED = "Who are you?";
    /** Under it: what everyone sets out as. */
    public static final String WORDS = "A pirate, whoever you are. The flag and the crew are yours to make.";

    /** What is picked so far. */
    public static final class State {
        public Gender gender = Gender.UNSET;

        /** Whether everything is picked that has to be. */
        public boolean done() {
            return this.gender.choice();
        }
    }

    /** Where everything sits for a screen of {@code width} x {@code height}. */
    public record Layout(int width, int height, int x0, int y0, int x1, int y1) {
        public static Layout of(int width, int height) {
            int w = Math.min(440, width - 24);
            int h = Math.min(272, height - 40);
            int x0 = (width - w) / 2;
            int y0 = Math.max(26, (height - h) / 2 + 8);
            return new Layout(width, height, x0, y0, x0 + w, y0 + h);
        }

        int contentTop() {
            return this.y0 + 46;
        }

        int contentBottom() {
            return this.y1 - 30;
        }

        int[] back() {
            return new int[] {this.x0 + 12, this.y1 - 24, this.x0 + 92, this.y1 - 8};
        }

        int[] next() {
            return new int[] {this.x1 - 102, this.y1 - 24, this.x1 - 12, this.y1 - 8};
        }

        /** The cards of a page: {x0, y0, x1, y1} each. */
        int[][] cards(int count) {
            int gap = 8;
            int left = this.x0 + 14;
            int right = this.x1 - 14;
            int w = (right - left - gap * (count - 1)) / count;
            int[][] cards = new int[count][];
            for (int i = 0; i < count; i++) {
                int x = left + i * (w + gap);
                cards[i] = new int[] {x, this.contentTop(), x + w, this.contentBottom()};
            }
            return cards;
        }
    }

    private CreationView() {
    }

    static boolean inside(int[] box, double x, double y) {
        return x >= box[0] && x < box[2] && y >= box[1] && y < box[3];
    }

    /** "Set Sail!", under the cards. */
    static int[] sail(Layout l) {
        int mid = (l.x0 + l.x1) / 2;
        return new int[] {mid - 52, l.y1 - 25, mid + 52, l.y1 - 8};
    }

    /** What is under the mouse: "next" (Set Sail), "pick:N" (a card), or null. */
    public static String at(Layout layout, State state, double x, double y) {
        if (inside(sail(layout), x, y)) {
            return "next";
        }
        int[][] cards = layout.cards(2);
        for (int i = 0; i < cards.length; i++) {
            if (inside(cards[i], x, y)) {
                return "pick:" + i;
            }
        }
        return null;
    }

    /** Applies a click on {@code what}; returns true when "Set Sail" was pressed with everything picked. */
    public static boolean click(State state, String what) {
        if (what == null) {
            return false;
        }
        if (what.equals("next")) {
            return state.done();
        }
        if (what.startsWith("pick:")) {
            state.gender = Integer.parseInt(what.substring(5)) == 0 ? Gender.MALE : Gender.FEMALE;
        }
        return false;
    }

    public static void draw(UiCanvas c, Layout l, State state, String hover, double time) {
        int horizon = l.height * 3 / 5;
        PirateUi.sky(c, 0, 0, l.width, horizon, time);
        PirateUi.sea(c, 0, horizon, l.width, l.height, time, PirateUi.SEA_TOP, PirateUi.SEA_LOW, PirateUi.CREST);
        float shipX = (float) ((l.width + 260) * ((time * 0.012) % 1.0)) - 130;
        PirateUi.ship(c, shipX, horizon + 18, 90, time, 0xFF3B2414, 0xFFEDE3CC, 0xFF151515, false);
        // the title over the scroll
        c.bigCentered("SET SAIL", l.width / 2, Math.max(4, l.y0 - 24), PirateUi.GOLD, true, 2.0F);
        PirateUi.parchment(c, l.x0, l.y0, l.x1, l.y1);
        int mid = (l.x0 + l.x1) / 2;
        c.bigCentered(ASKED, mid, l.y0 + 9, PirateUi.INK, false, 1.4F);
        c.centered(c.fit(WORDS, l.x1 - l.x0 - 40), mid, l.y0 + 25, PirateUi.INK_SOFT, false);
        c.fill(l.x0 + 40, l.y0 + 38, l.x1 - 40, l.y0 + 39, PirateUi.PARCHMENT_DARK);
        genders(c, l, state, hover);
        int[] sail = sail(l);
        PirateUi.ropeButton(c, sail[0], sail[1], sail[2], sail[3], "Set Sail!", "next".equals(hover), state.done());
    }

    static void genders(UiCanvas c, Layout l, State state, String hover) {
        int[][] cards = l.cards(2);
        Gender[] options = {Gender.MALE, Gender.FEMALE};
        String[] lines = {"Broad shoulders, the classic build.", "A woman's figure: slim arms, curves."};
        for (int i = 0; i < 2; i++) {
            int[] b = cards[i];
            boolean picked = state.gender == options[i];
            PirateUi.card(c, b[0], b[1], b[2], b[3], picked, ("pick:" + i).equals(hover), i == 0 ? 0xFF3C6EA8 : 0xFFB04C7A);
            int cx = (b[0] + b[2]) / 2;
            int figureTop = b[1] + 14;
            int figureHeight = Math.max(40, b[3] - b[1] - 62);
            Silhouette.draw(c, cx, figureTop, figureHeight, i == 1);
            c.centered(options[i].display(), cx, b[3] - 40, PirateUi.INK, false);
            c.centered(c.fit(lines[i], b[2] - b[0] - 10), cx, b[3] - 26, PirateUi.INK_SOFT, false);
        }
    }

    /**
     * A coated fist and forearm (a black block, rounded) in its glow: haze, band, hot rim, black, a glint on the knuckles. 3.6.0's Ryou
     * colour cards' (gone in 4.4.8); 4.4.9: the Conqueror's will's page draws its Ryou with it (ui/WillView).
     */
    static void fist(UiCanvas c, int cx, int cy, float size, com.hexhaki.piece.haki.RyouColour colour, double time) {
        int band = 0xFF000000 | colour.band;
        int haze = colour.haze;
        int hot = BoltMeshColours.hot(colour.band);
        float breathe = (float) (1.0 + 0.06 * Math.sin(time * 2.0));
        // the haze: many faint layers, so it fades out softly (each drawn over the last, the inner ones in the band)
        for (int k = 0; k < 8; k++) {
            float reach = 2.3F - k * 0.13F;
            int alpha = 0x10 + k * 0x06;
            int tint = k < 5 ? haze : band & 0xFFFFFF;
            box(c, cx, cy, size * reach * (k < 5 ? breathe : 1.0F), alpha << 24 | tint);
        }
        box(c, cx, cy, size * 1.18F, band);
        box(c, cx, cy, size * 1.08F, 0xFF000000 | hot);
        box(c, cx, cy, size, 0xFF0B0A0E);
        // the forearm up from the fist, black, its glow fading up it
        c.fill(cx - (int) (size * 0.55F), cy - (int) (size * 2.4F), cx + (int) (size * 0.55F), cy - (int) size, 0xFF0B0A0E);
        c.fill(cx - (int) (size * 0.55F) - 2, cy - (int) (size * 2.4F), cx - (int) (size * 0.55F), cy - (int) size, 0x80000000 | (band & 0xFFFFFF));
        c.fill(cx + (int) (size * 0.55F), cy - (int) (size * 2.4F), cx + (int) (size * 0.55F) + 2, cy - (int) size, 0x80000000 | (band & 0xFFFFFF));
        c.fill(cx - (int) (size * 0.6F), cy - (int) (size * 0.75F), cx - (int) (size * 0.1F), cy - (int) (size * 0.55F), 0xFFDCE2EC);
    }

    /** A square of half-side {@code half} round ({@code cx}, {@code cy}), its corners cut (a rounded block). */
    static void box(UiCanvas c, int cx, int cy, float half, int argb) {
        float cut = half * 0.3F;
        c.polygon(new float[] {cx - half + cut, cx + half - cut, cx + half, cx + half, cx + half - cut, cx - half + cut, cx - half, cx - half},
            new float[] {cy - half, cy - half, cy - half + cut, cy + half - cut, cy + half, cy + half, cy + half - cut, cy - half + cut}, argb);
    }

    /** The rim's hot colour for a band: most of the way to white (as the arms' glow draws it). */
    static final class BoltMeshColours {
        static int hot(int rgb) {
            int r = (rgb >> 16) & 255;
            int g = (rgb >> 8) & 255;
            int b = rgb & 255;
            return (int) (r + (255 - r) * 0.72) << 16 | (int) (g + (255 - g) * 0.72) << 8 | (int) (b + (255 - b) * 0.72);
        }
    }
}
