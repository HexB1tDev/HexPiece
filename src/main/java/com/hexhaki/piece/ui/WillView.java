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

import com.hexhaki.piece.haki.ConquerorWill;
import com.hexhaki.piece.haki.HakiColour;
import com.hexhaki.piece.haki.RyouColour;
import com.hexhaki.piece.haki.WillQuiz;

/**
 * The Conqueror's will's questions, drawn (pure, previewed by tools/preview/UiPreview "will", run by client/WillScreen). The start menu's
 * parchment over a storm-dark sea: an opening page, the sitting's {@link WillQuiz#ASKED} questions ({@link WillQuiz#ANSWERS} answers
 * each, in the sitting's order; a click picks one and turns the page; Back goes back to change it) and the will they decide: its name in
 * its colours, its Haki (a sphere in its core, rim and glow), its Ryou (a coated fist in its glow) and what drives it. The will is
 * revealed once: from its page there is no going back to the answers.
 */
public final class WillView {
    private WillView() {
    }

    /** The pages: the opening one, the questions (1 to ASKED), the will. */
    public static final int INTRO = 0;
    public static final int RESULT = WillQuiz.ASKED + 1;

    /** What {@link #click} asks the screen to do. */
    public static final int NOTHING = 0;
    public static final int REVEAL = 1;
    public static final int ACCEPT = 2;

    /** A sitting: its seed (the server's), the page open, the card picked at each question (-1 none), the will once revealed. */
    public static final class State {
        public final int seed;
        public int step;
        public final int[] shown = new int[WillQuiz.ASKED];
        public ConquerorWill result;

        public State(int seed) {
            this.seed = seed;
            java.util.Arrays.fill(this.shown, -1);
        }

        public boolean pageDone() {
            return this.step == INTRO || this.step == RESULT || this.shown[this.step - 1] >= 0;
        }

        /** The question open (its index in WillQuiz.QUESTIONS), or -1 off the question pages. */
        public int question() {
            return this.step >= 1 && this.step <= WillQuiz.ASKED ? WillQuiz.draw(this.seed)[this.step - 1] : -1;
        }

        /** The open question's answers in the order they show. */
        public WillQuiz.Answer[] answers() {
            int index = this.question();
            if (index < 0) {
                return new WillQuiz.Answer[0];
            }
            int[] order = WillQuiz.order(this.seed, index);
            WillQuiz.Answer[] all = WillQuiz.QUESTIONS[index].answers();
            WillQuiz.Answer[] out = new WillQuiz.Answer[order.length];
            for (int i = 0; i < order.length; i++) {
                out[i] = all[order[i]];
            }
            return out;
        }
    }

    /** The answer cards of a question page: {x0, y0, x1, y1} each. */
    static int[][] answerCards(CreationView.Layout l) {
        int top = l.y0() + 78;
        int bottom = l.contentBottom() + 2;
        int n = WillQuiz.ANSWERS;
        int gap = 5;
        int h = (bottom - top - gap * (n - 1)) / n;
        int[][] cards = new int[n][];
        for (int i = 0; i < n; i++) {
            int y = top + i * (h + gap);
            cards[i] = new int[] {l.x0() + 18, y, l.x1() - 18, y + h};
        }
        return cards;
    }

    /** What is under the mouse: "back", "next", "pick:N" (an answer of the open question), or null. */
    public static String at(CreationView.Layout l, State state, double x, double y) {
        if (state.step != RESULT && state.step != INTRO && CreationView.inside(l.back(), x, y)) {
            return "back";
        }
        if (CreationView.inside(l.next(), x, y)) {
            return "next";
        }
        if (state.question() >= 0) {
            int[][] cards = answerCards(l);
            for (int i = 0; i < cards.length; i++) {
                if (CreationView.inside(cards[i], x, y)) {
                    return "pick:" + i;
                }
            }
        }
        return null;
    }

    /** Applies a click on {@code what}: the page turned or an answer picked; returns {@link #REVEAL} or {@link #ACCEPT} for the screen. */
    public static int click(State state, String what) {
        if (what == null) {
            return NOTHING;
        }
        if (what.equals("back")) {
            if (state.step >= 1 && state.step <= WillQuiz.ASKED) {
                state.step--;
            }
            return NOTHING;
        }
        if (what.equals("next")) {
            if (state.step == RESULT) {
                return ACCEPT;
            }
            if (!state.pageDone()) {
                return NOTHING;
            }
            if (state.step == WillQuiz.ASKED) {
                state.result = WillQuiz.result(state.seed, state.shown);
                state.step = RESULT;
                return REVEAL;
            }
            state.step++;
            return NOTHING;
        }
        if (what.startsWith("pick:") && state.question() >= 0) {
            int index = Math.max(0, Math.min(WillQuiz.ANSWERS - 1, Integer.parseInt(what.substring(5))));
            state.shown[state.step - 1] = index;
            if (state.step < WillQuiz.ASKED) {
                state.step++; // a click answers and turns the page (the last one waits for "Reveal my will")
            }
        }
        return NOTHING;
    }

    /** The darker sky and sea of an awakening: the start menu's dusk gone to storm. */
    static void storm(UiCanvas c, int w, int h, double time) {
        int horizon = h * 3 / 5;
        int mid = horizon * 3 / 5;
        c.gradient(0, 0, w, mid, 0xFF07070D, 0xFF241020);
        c.gradient(0, mid, w, horizon, 0xFF241020, 0xFF5A1E22);
        // a low red sun behind the clouds
        float sunX = w * 0.28F;
        PirateUi.circle(c, sunX, horizon - 2, 30, 0x30FF5A3A);
        PirateUi.circle(c, sunX, horizon - 2, 20, 0x50FF6E48);
        PirateUi.circle(c, sunX, horizon - 2, 12, 0xC0FF9A6A);
        for (int i = 0; i < 7; i++) {
            float cloudX = (float) ((((i * 113 + time * (6 + i * 2)) % (w + 120))) - 60);
            float cloudY = 10 + i * 9 + (i % 3) * 4;
            int shade = i < 4 ? 0x60000000 : 0x40100810;
            c.fill((int) cloudX, (int) cloudY, (int) cloudX + 60 + i * 9, (int) cloudY + 5, shade);
            c.fill((int) cloudX + 12, (int) cloudY - 3, (int) cloudX + 40 + i * 4, (int) cloudY, shade);
        }
        PirateUi.sea(c, 0, horizon, w, h, time, 0xFF16263A, 0xFF04080F, 0x70B4C4D4);
    }

    public static void draw(UiCanvas c, CreationView.Layout l, State state, String hover, double time) {
        storm(c, l.width(), l.height(), time);
        c.bigCentered("CONQUEROR'S HAKI", l.width() / 2, Math.max(4, l.y0() - 24), PirateUi.GOLD, true, 2.0F);
        PirateUi.parchment(c, l.x0(), l.y0(), l.x1(), l.y1());
        if (state.step == INTRO) {
            intro(c, l, time);
        } else if (state.step == RESULT) {
            result(c, l, state.result == null ? ConquerorWill.GOOD : state.result, time);
        } else {
            question(c, l, state, hover);
        }
        int[] back = l.back();
        int[] next = l.next();
        if (state.step != INTRO && state.step != RESULT) {
            PirateUi.ropeButton(c, back[0], back[1], back[2], back[3], "Back", "back".equals(hover), true);
        }
        String label = state.step == INTRO ? "Begin" : state.step == RESULT ? "Accept" : state.step == WillQuiz.ASKED ? "Reveal my will"
            : "Next";
        PirateUi.ropeButton(c, next[0], next[1], next[2], next[3], label, "next".equals(hover), state.pageDone());
        String foot = state.step == INTRO ? "Esc: answer later" : state.step == RESULT ? "Your will is yours for good"
            : "Question " + state.step + " of " + WillQuiz.ASKED;
        c.centered(c.fit(foot, next[0] - back[2] - 10), (back[2] + next[0]) / 2, l.y1() - 20, PirateUi.INK_SOFT, false);
    }

    /** The opening page: what has happened, what the questions decide, the wills they can give (four over three). */
    static void intro(UiCanvas c, CreationView.Layout l, double time) {
        int cx = (l.x0() + l.x1()) / 2;
        c.bigCentered("Your Conqueror's Haki has awakened.", cx, l.y0() + 12, PirateUi.INK, false, 1.35F);
        c.fill(l.x0() + 40, l.y0() + 30, l.x1() - 40, l.y0() + 31, PirateUi.PARCHMENT_DARK);
        int y = centeredWrap(c, "Only one in millions is born with the will to bend others to their own, and no two such wills are alike. "
            + "Answer " + WillQuiz.ASKED + " questions honestly: the answers decide the will, its colours and what drives it.", cx,
            l.y0() + 37, l.x1() - l.x0() - 48, PirateUi.INK_SOFT, 10, 4);
        int top = y + 5;
        int bottom = l.contentBottom() - 2;
        int gap = 5;
        int rowH = (bottom - top - gap) / 2;
        int w = (l.x1() - l.x0() - 28 - gap * 3) / 4;
        ConquerorWill[] wills = ConquerorWill.CHOSEN;
        for (int i = 0; i < wills.length; i++) {
            ConquerorWill will = wills[i];
            int row = i < 4 ? 0 : 1;
            int inRow = row == 0 ? 4 : wills.length - 4;
            int col = row == 0 ? i : i - 4;
            int left = (l.x0() + l.x1()) / 2 - (inRow * w + (inRow - 1) * gap) / 2;
            int x0 = left + col * (w + gap);
            int x1 = x0 + w;
            int y0 = top + row * (rowH + gap);
            int y1 = y0 + rowH;
            int mid = (x0 + x1) / 2;
            c.fill(x0 + 2, y0 + 3, x1 + 2, y1 + 3, 0x40000000);
            c.gradient(x0, y0, x1, y1, 0xFF151820, 0xFF242833);
            PirateUi.border(c, x0, y0, x1, y1, 0xFFB59A68);
            int textTop = y1 - 21;
            sphere(c, mid, (y0 + textTop) / 2 + 1, Math.min(w * 0.13F, (textTop - y0) * 0.22F), will.haki, time + i * 1.7);
            // the will's own word (Protector, Strength, ...): the whole name is on its page once found
            c.centered(c.fit(will.title.replaceFirst("^The Will of (a )?", ""), w - 6), mid, textTop, titleColour(will, true), false);
            c.centered(c.fit(will.haki.display, w - 6), mid, textTop + 10, 0xFFB8AE9C, false);
        }
    }

    /** A question page: the progress along the rope, the question, its answers. */
    static void question(UiCanvas c, CreationView.Layout l, State state, String hover) {
        int k = state.step - 1;
        int stepsY = l.y0() + 9;
        int left = l.x0() + 34;
        int span = (l.x1() - l.x0() - 68) / (WillQuiz.ASKED - 1);
        c.fill(left, stepsY + 4, left + span * (WillQuiz.ASKED - 1), stepsY + 5, PirateUi.PARCHMENT_DARK);
        for (int i = 0; i < WillQuiz.ASKED; i++) {
            int x = left + span * i;
            boolean done = state.shown[i] >= 0;
            int colour = i == k ? PirateUi.RED : done ? 0xFF3C8A3C : PirateUi.INK_SOFT;
            PirateUi.circle(c, x, stepsY + 4, i == k ? 8 : 7, colour);
            c.centered(String.valueOf(i + 1), x + 1, stepsY + 1, 0xFFFFFFFF, false);
        }
        WillQuiz.Question q = WillQuiz.QUESTIONS[state.question()];
        int cx = (l.x0() + l.x1()) / 2;
        int width = l.x1() - l.x0() - 40;
        if (c.width(q.text()) * 1.3F <= width) {
            c.bigCentered(q.text(), cx, l.y0() + 32, PirateUi.INK, false, 1.3F);
        } else {
            centeredWrap(c, q.text(), cx, l.y0() + 27, width, PirateUi.INK, 10, 3);
        }
        c.fill(l.x0() + 40, l.y0() + 50, l.x1() - 40, l.y0() + 51, PirateUi.PARCHMENT_DARK);
        c.centered("Answer as you truly are.", cx, l.y0() + 58, PirateUi.INK_SOFT, false);
        WillQuiz.Answer[] answers = state.answers();
        int[][] cards = answerCards(l);
        for (int i = 0; i < cards.length; i++) {
            int[] b = cards[i];
            boolean picked = state.shown[k] == i;
            boolean over = ("pick:" + i).equals(hover);
            PirateUi.card(c, b[0], b[1], b[2], b[3], picked, over, picked ? PirateUi.RED : 0xFF8A6A40);
            int lift = over && !picked ? 1 : 0;
            int by = (b[1] + b[3]) / 2 - lift + 1;
            PirateUi.circle(c, b[0] + 17, by, 8, picked ? PirateUi.RED : PirateUi.INK);
            c.centered(String.valueOf((char) ('A' + i)), b[0] + 17, by - 4, 0xFFFFF4DC, false);
            String text = answers[i].text();
            int tx = b[0] + 32;
            int tw = b[2] - tx - 18;
            if (c.width(text) <= tw) {
                c.text(text, tx, by - 4, PirateUi.INK, false);
            } else {
                c.wrap(text, tx, by - 9, tw, PirateUi.INK, 10, 2);
            }
        }
    }

    /**
     * The will's page: its name in its colours; its Haki (a sphere in its colours) and its Ryou (a coated fist in its glow) side by side
     * with its words; what drives it; one of its lines in a clash.
     */
    /** The word over each panel's colour name: softer than the name. */
    static final int KIND = 0xFF9C9178;

    static void result(UiCanvas c, CreationView.Layout l, ConquerorWill will, double time) {
        int cx = (l.x0() + l.x1()) / 2;
        c.centered("YOUR CONQUEROR'S WILL", cx, l.y0() + 9, PirateUi.INK_SOFT, false);
        c.bigCentered(will.title, cx, l.y0() + 21, titleColour(will, false), false, 1.7F);
        c.fill(l.x0() + 40, l.y0() + 40, l.x1() - 40, l.y0() + 41, PirateUi.PARCHMENT_DARK);
        int top = l.y0() + 47;
        int bottom = l.contentBottom();
        int row = Math.max(44, Math.min(118, bottom - top - 22 - 11 * will.deeds.length));
        int panel = 92;
        int gap = 6;
        int px = l.x0() + 16;
        HakiColour haki = will.haki == null ? HakiColour.RED : will.haki;
        RyouColour ryou = will.ryou == null ? RyouColour.RED_YELLOW : will.ryou;
        for (int i = 0; i < 2; i++) {
            int x0 = px + i * (panel + gap);
            int x1 = x0 + panel;
            int y1 = top + row;
            int mid = (x0 + x1) / 2;
            c.fill(x0 + 2, top + 3, x1 + 2, y1 + 3, 0x40000000);
            c.gradient(x0, top, x1, y1, 0xFF141821, 0xFF262B36);
            PirateUi.border(c, x0, top, x1, y1, 0xFFB59A68);
            int label = y1 - 12;
            int kind = label - 10; // 5.7.7: "Haki" or "Ryou" over the colour's whole name (on one line it was cut: "Red and Bl...")
            if (i == 0) {
                sphere(c, mid, (top + kind) / 2 + 1, (kind - top) * 0.2F, haki, time);
                c.centered("Haki", mid, kind, KIND, false);
                c.centered(c.fit(haki.display, panel - 4), mid, label, 0xFFE8DCC0, false);
            } else {
                float size = (kind - top) * 0.135F;
                CreationView.fist(c, mid, (top + kind) / 2 + (int) (size * 0.7F), size, ryou, time);
                c.centered("Ryou", mid, kind, KIND, false);
                c.centered(c.fit(ryou.display, panel - 4), mid, label, 0xFFE8DCC0, false);
            }
        }
        int tx = px + panel * 2 + gap + 10;
        int tw = l.x1() - 18 - tx;
        int y = c.wrap(will.blurb, tx, top + 3, tw, PirateUi.INK, 10, 5) + 4;
        if (will.lines.length > 0 && y + 20 <= top + row) {
            c.text("In a clash:", tx, y, PirateUi.INK_SOFT, false);
            c.wrap("\"" + will.lines[0] + "\"", tx, y + 10, tw, titleColour(will, false), 10, 2);
        }
        if (will == ConquerorWill.CONTROL && y + 52 <= top + row) {
            // the Will of Control's own power (server/WillGates)
            c.text("Its own power:", tx, y + 32, PirateUi.INK_SOFT, false);
            c.wrap("The Gates of Control (the gate key, U by default)", tx, y + 42, tw, titleColour(will, false), 10, 2);
        }
        y = top + row + 7;
        c.text("What drives it:", px, y, PirateUi.INK_SOFT, false);
        y += 11;
        int dw = l.x1() - 18 - px - 9;
        for (String deed : will.deeds) {
            if (y + 9 > bottom + 2) {
                break;
            }
            PirateUi.circle(c, px + 3, y + 3, 2, titleColour(will, false));
            y = c.wrap(deed, px + 9, y, dw, PirateUi.INK, 9, 2) + 1;
        }
    }

    /** The will's name colour: its own, deep enough to read on parchment ({@code dark}: on the dark panels, bright). */
    static int titleColour(ConquerorWill will, boolean dark) {
        return switch (will) {
            case STRENGTH -> dark ? 0xFFFF6FD2 : 0xFF7A22B8;
            case KING -> dark ? 0xFFFFE04A : 0xFFA8720A;
            case CONTROL -> dark ? 0xFF5C8CFF : 0xFF1F46C8;
            case FREEDOM -> dark ? 0xFFE8F0FF : 0xFF4A6A9A;
            case FURY -> dark ? 0xFFFF7A2A : 0xFFB8400A;
            case AMBITION -> dark ? 0xFFA66CFF : 0xFF4A1A9A;
            default -> dark ? 0xFFFF4250 : 0xFFB0121E;
        };
    }

    /**
     * A sphere of the will's Haki, as its lightning wears the colours: its glow (soft layers), its rim (the bright edge) and its core
     * (the Protector's pure black, Strength's purple, a King's gold), a glint on it.
     */
    static void sphere(UiCanvas c, int cx, int cy, float r, HakiColour haki, double time) {
        int glow = haki.glow;
        int rim = haki.rim;
        float breathe = (float) (1.0 + 0.05 * Math.sin(time * 2.2));
        for (int k = 0; k < 7; k++) {
            float reach = 2.2F - k * 0.15F;
            int alpha = 0x0E + k * 0x07;
            // the Will of Control's glow fades from its blue into teal-green toward its edge (haki/HakiColour.fades)
            int tone = HakiColour.fades(rim) && k < 3 ? HakiColour.CONTROL_FADE : glow;
            PirateUi.circle(c, cx, cy, r * reach * breathe, alpha << 24 | tone);
        }
        PirateUi.circle(c, cx, cy, r * 1.16F, 0xFF000000 | rim);
        PirateUi.circle(c, cx, cy, r * 1.07F, 0xFF000000 | hot(rim));
        int core = haki.body;
        PirateUi.circle(c, cx, cy, r, 0xFF000000 | core);
        // the core's depth: a darker lower half, a lighter upper rim
        PirateUi.circle(c, cx + r * 0.12F, cy + r * 0.14F, r * 0.82F, 0xFF000000 | shade(core, 0.72));
        PirateUi.circle(c, cx - r * 0.36F, cy - r * 0.4F, r * 0.15F, 0x70FFFFFF);
        PirateUi.circle(c, cx - r * 0.42F, cy - r * 0.46F, r * 0.07F, 0xC8FFFFFF);
    }

    static int hot(int rgb) {
        int r = (rgb >> 16) & 255;
        int g = (rgb >> 8) & 255;
        int b = rgb & 255;
        return (int) (r + (255 - r) * 0.6) << 16 | (int) (g + (255 - g) * 0.6) << 8 | (int) (b + (255 - b) * 0.6);
    }

    static int shade(int rgb, double k) {
        return (int) (((rgb >> 16) & 255) * k) << 16 | (int) (((rgb >> 8) & 255) * k) << 8 | (int) ((rgb & 255) * k);
    }

    /** {@code text} wrapped to {@code width}, each line centred on {@code cx}; returns the y under the last line. */
    static int centeredWrap(UiCanvas c, String text, int cx, int y, int width, int argb, int lineHeight, int maxLines) {
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        int lines = 0;
        for (String word : words) {
            String tried = line.length() == 0 ? word : line + " " + word;
            if (c.width(tried) > width && line.length() > 0) {
                c.centered(line.toString(), cx, y, argb, false);
                y += lineHeight;
                lines++;
                if (lines >= maxLines) {
                    return y;
                }
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(tried);
            }
        }
        if (line.length() > 0) {
            c.centered(line.toString(), cx, y, argb, false);
            y += lineHeight;
        }
        return y;
    }
}
