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

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.Gender;
import com.hexhaki.piece.style.FightingStyle;

/**
 * The start menu, drawn (pure, previewed by tools/preview/UiPreview): two pages on a parchment scroll over a dusk sea where a ship
 * sails, who the player is (male or female) and which flag they sail under (pirate or marine). Back and Next under it; the last page's
 * Next is "Set Sail". 6.7.1: no fighting style is picked (the fists are the game's own, a sword is anyone's).
 */
public final class CreationView {
    /** The pages (the Ryou colour is the Conqueror's will's, chosen by its questions when the Conqueror's Haki awakens). */
    public static final String[] STEPS = {"Who are you?", "Which flag do you sail under?"};

    /** What is picked so far and which page is open. */
    public static final class State {
        public int step;
        public Gender gender = Gender.UNSET;
        public Faction faction = Faction.UNSET;
        /** Always none (6.7.1): kept for the message the menu sends. */
        public FightingStyle style = FightingStyle.NONE;

        public boolean pageDone() {
            return this.step == 0 ? this.gender.choice() : this.faction.choice();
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

    /** What is under the mouse: "back", "next", "pick:N" (a card of the open page), or null. */
    public static String at(Layout layout, State state, double x, double y) {
        if (inside(layout.back(), x, y)) {
            return "back";
        }
        if (inside(layout.next(), x, y)) {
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

    /** Applies a click on {@code what}; returns true when the last page's "Set Sail" was pressed with every pick made. */
    public static boolean click(State state, String what) {
        if (what == null) {
            return false;
        }
        if (what.equals("back")) {
            state.step = Math.max(0, state.step - 1);
        } else if (what.equals("next")) {
            if (!state.pageDone()) {
                return false;
            }
            if (state.step == STEPS.length - 1) {
                return true;
            }
            state.step++;
        } else if (what.startsWith("pick:")) {
            int index = Integer.parseInt(what.substring(5));
            if (state.step == 0) {
                state.gender = index == 0 ? Gender.MALE : Gender.FEMALE;
            } else {
                state.faction = index == 0 ? Faction.PIRATE : Faction.MARINE;
            }
        }
        return false;
    }

    public static void draw(UiCanvas c, Layout l, State state, String hover, double time) {
        int horizon = l.height * 3 / 5;
        PirateUi.sky(c, 0, 0, l.width, horizon, time);
        PirateUi.sea(c, 0, horizon, l.width, l.height, time, PirateUi.SEA_TOP, PirateUi.SEA_LOW, PirateUi.CREST);
        float shipX = (float) ((l.width + 260) * ((time * 0.012) % 1.0)) - 130;
        PirateUi.ship(c, shipX, horizon + 18, 90, time, 0xFF3B2414, 0xFFEDE3CC,
            state.faction == Faction.MARINE ? PirateUi.SAIL : 0xFF151515, state.faction == Faction.MARINE);
        // the title over the scroll
        c.bigCentered("SET SAIL", l.width / 2, Math.max(4, l.y0 - 24), PirateUi.GOLD, true, 2.0F);
        PirateUi.parchment(c, l.x0, l.y0, l.x1, l.y1);
        // the page header: the steps along a rope
        int stepsY = l.y0 + 8;
        int span = (l.x1 - l.x0 - 60) / STEPS.length;
        for (int i = 0; i < STEPS.length; i++) {
            int cx = l.x0 + 30 + span * i + span / 2;
            boolean done = i < state.step || (i == state.step && state.pageDone());
            int colour = i == state.step ? PirateUi.RED : done ? 0xFF3C8A3C : PirateUi.INK_SOFT;
            if (i < STEPS.length - 1) {
                c.fill(cx + 8, stepsY + 4, cx + span - 8, stepsY + 5, PirateUi.PARCHMENT_DARK);
            }
            PirateUi.circle(c, cx, stepsY + 4, 6, colour);
            c.centered(String.valueOf(i + 1), cx, stepsY + 1, 0xFFFFFFFF, false);
        }
        c.centered(STEPS[state.step], (l.x0 + l.x1) / 2, l.y0 + 24, PirateUi.INK, false);
        c.fill(l.x0 + 40, l.y0 + 36, l.x1 - 40, l.y0 + 37, PirateUi.PARCHMENT_DARK);
        if (state.step == 0) {
            genders(c, l, state, hover);
        } else {
            flags(c, l, state, hover, time);
        }
        int[] back = l.back();
        int[] next = l.next();
        PirateUi.ropeButton(c, back[0], back[1], back[2], back[3], "Back", "back".equals(hover), state.step > 0);
        PirateUi.ropeButton(c, next[0], next[1], next[2], next[3], state.step == STEPS.length - 1 ? "Set Sail!" : "Next", "next".equals(hover),
            state.pageDone());
        String summary = (state.gender.choice() ? state.gender.display() : "?") + "  /  " + (state.faction.choice() ? state.faction.display()
            : "?");
        c.centered(c.fit(summary, next[0] - back[2] - 10), (back[2] + next[0]) / 2, l.y1 - 20, PirateUi.INK_SOFT, false);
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

    static void flags(UiCanvas c, Layout l, State state, String hover, double time) {
        int[][] cards = l.cards(2);
        Faction[] options = {Faction.PIRATE, Faction.MARINE};
        for (int i = 0; i < 2; i++) {
            int[] b = cards[i];
            boolean picked = state.faction == options[i];
            PirateUi.card(c, b[0], b[1], b[2], b[3], picked, ("pick:" + i).equals(hover), i == 0 ? 0xFF1A1A1A : PirateUi.BLUE);
            int cx = (b[0] + b[2]) / 2;
            int fw = Math.min(84, b[2] - b[0] - 40);
            int fh = fw * 3 / 5;
            int fy = b[1] + 12;
            PirateUi.line(c, cx - fw / 2F - 3, fy - 4, cx - fw / 2F - 3, fy + fh + 18, 2, 0xFF5A3A20);
            if (i == 0) {
                PirateUi.jollyRoger(c, cx - fw / 2, fy, fw, fh, time);
            } else {
                PirateUi.marineFlag(c, cx - fw / 2, fy, fw, fh, time);
            }
            int y = fy + fh + 10;
            c.bigCentered(options[i].display(), cx, y, i == 0 ? PirateUi.INK : PirateUi.BLUE_INK, false, 1.4F);
            y += 16;
            y = c.wrap(options[i].blurb(), b[0] + 8, y, b[2] - b[0] - 16, PirateUi.INK_SOFT, 10, 4) + 6;
            String[] perks = i == 0
                ? new String[] {"Bounty: from Grunt to King Of The Pirates", "Marines attack you on sight", "Your log is a wanted poster"}
                : new String[] {"Rank: from Recruit to Fleet Admiral", "Pirates attack you on sight", "Your log is a service record"};
            for (String perk : perks) {
                if (y + 10 > b[3] - 4) {
                    break;
                }
                PirateUi.circle(c, b[0] + 11, y + 3, 2, i == 0 ? PirateUi.RED : PirateUi.BLUE);
                c.text(c.fit(perk, b[2] - b[0] - 24), b[0] + 17, y, PirateUi.INK, false);
                y += 11;
            }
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
