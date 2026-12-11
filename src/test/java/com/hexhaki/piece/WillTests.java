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
package com.hexhaki.piece;

import com.hexhaki.piece.haki.ConquerorWill;
import com.hexhaki.piece.haki.HakiColour;
import com.hexhaki.piece.haki.WillQuiz;

/** 4.4.9: the Conqueror's will (haki/ConquerorWill) and its questions (haki/WillQuiz). */
public final class WillTests {
    private WillTests() {
    }

    public static void main(String[] args) {
        wills();
        quiz();
        view();
        lines();
        Check.done("WillTests");
    }

    /** The owner's colours: Good red and black (its Ryou red and yellow), Strength purple and pink, King gold and yellow. */
    static void wills() {
        Check.that(ConquerorWill.GOOD.haki == HakiColour.RED && ConquerorWill.GOOD.ryou == com.hexhaki.piece.haki.RyouColour.RED_YELLOW,
            "Good: the red and black, a red and yellow Ryou");
        int core = HakiColour.STRENGTH.body;
        int glow = HakiColour.STRENGTH.glow;
        Check.that(((core >> 16) & 255) > ((core >> 8) & 255) && (core & 255) > ((core >> 8) & 255) && (core & 255) > ((core >> 16) & 255),
            "Strength: a purple core (blue over red over green)");
        Check.that(((glow >> 16) & 255) == 255 && (glow & 255) > ((glow >> 8) & 255), "Strength: a pink glow");
        Check.that(ConquerorWill.STRENGTH.ryou == com.hexhaki.piece.haki.RyouColour.PINK_PURPLE, "Strength: a pink and purple Ryou");
        int gold = HakiColour.KING.body;
        int yellow = HakiColour.KING.glow;
        Check.that(((gold >> 16) & 255) > ((gold >> 8) & 255) && ((gold >> 8) & 255) > (gold & 255), "King: a gold core");
        Check.that(((yellow >> 16) & 255) == 255 && ((yellow >> 8) & 255) > 200 && (yellow & 255) < 100, "King: a yellow glow");
        Check.that(ConquerorWill.KING.ryou == com.hexhaki.piece.haki.RyouColour.GOLD, "King: a gold and yellow Ryou");
        Check.that(ConquerorWill.ITSUMADE.haki == null && ConquerorWill.ITSUMADE.ryou == null, "the Itsumade's stays its own");
        for (ConquerorWill will : ConquerorWill.values()) {
            Check.that(ConquerorWill.byCode(will.ordinal()) == will, will + " saved and found again");
            if (will != ConquerorWill.NONE) {
                Check.that(will.lines.length >= 4 && will.deeds.length >= 3, will + ": its own clash lines and deeds");
            }
        }
        for (HakiColour colour : HakiColour.values()) {
            Check.that(HakiColour.thick(colour.rim) && HakiColour.thick((colour.rim >> 1) & 0x7F7F7F), colour + ": the thick glow, at any brightness");
        }
        Check.that(!HakiColour.thick(0x3C8CFF) && !HakiColour.thick(HakiColour.ITSU_RIM), "a blue is no will's");
        Check.that(HakiColour.blackCore(HakiColour.RED.rim) && !HakiColour.blackCore(HakiColour.STRENGTH.rim)
            && !HakiColour.blackCore(HakiColour.KING.rim), "only the red's core is pure black");
    }

    /** The questions: tons of them, ten a sitting, the answers shuffled, every will reachable, the server's tally the client's. */
    static void quiz() {
        Check.that(WillQuiz.POOL >= 30 && WillQuiz.ASKED == 10, "thirty questions, ten a sitting");
        java.util.Set<String> texts = new java.util.HashSet<>();
        for (WillQuiz.Question q : WillQuiz.QUESTIONS) {
            Check.that(texts.add(q.text()) && q.answers().length == 3, "each question once, three answers: " + q.text());
            int[] lean = new int[3];
            for (WillQuiz.Answer a : q.answers()) {
                lean[0] += a.good();
                lean[1] += a.strength();
                lean[2] += a.king();
                Check.that(a.text().length() <= 60, "an answer fits its card: " + a.text());
            }
            Check.that(lean[0] > 0 && lean[1] > 0 && lean[2] > 0, "every question has an answer for each will: " + q.text());
        }
        java.util.Map<ConquerorWill, Integer> seen = new java.util.EnumMap<>(ConquerorWill.class);
        java.util.Set<Integer> firsts = new java.util.HashSet<>();
        for (long seed = 1; seed <= 300; seed++) {
            int[] drawn = WillQuiz.draw(seed);
            Check.that(java.util.Arrays.stream(drawn).distinct().count() == WillQuiz.ASKED, "no question twice in a sitting");
            firsts.add(drawn[0]);
            // a player who always picks the answer that leans furthest one way gets that will
            for (ConquerorWill will : ConquerorWill.CHOSEN) {
                int[] shown = new int[WillQuiz.ASKED];
                for (int k = 0; k < WillQuiz.ASKED; k++) {
                    int best = 0;
                    for (int c = 0; c < 3; c++) {
                        if (pointsFor(WillQuiz.picked(seed, k, c), will) > pointsFor(WillQuiz.picked(seed, k, best), will)) {
                            best = c;
                        }
                    }
                    shown[k] = best;
                }
                Check.that(WillQuiz.result(seed, shown) == will, "answering as " + will + " gives " + will + " (seed " + seed + ")");
            }
            // random answers: every will comes from someone
            java.util.SplittableRandom r = new java.util.SplittableRandom(seed);
            int[] shown = new int[WillQuiz.ASKED];
            for (int k = 0; k < shown.length; k++) {
                shown[k] = r.nextInt(3);
            }
            seen.merge(WillQuiz.result(seed, shown), 1, Integer::sum);
        }
        Check.that(firsts.size() > 15, "sittings begin with different questions");
        for (ConquerorWill will : ConquerorWill.CHOSEN) {
            Check.that(seen.getOrDefault(will, 0) > 40, will + " comes of random answers too (" + seen.getOrDefault(will, 0) + " of 300)");
        }
        // the answers are shuffled: the first card is not always the same will's
        int goodFirst = 0;
        for (long seed = 1; seed <= 200; seed++) {
            if (WillQuiz.picked(seed, 0, 0).good() == 3) {
                goodFirst++;
            }
        }
        Check.that(goodFirst > 40 && goodFirst < 110, "the first card is Good's about a third of the time (" + goodFirst + ")");
    }

    static int pointsFor(WillQuiz.Answer a, ConquerorWill will) {
        return will == ConquerorWill.GOOD ? a.good() : will == ConquerorWill.STRENGTH ? a.strength() : a.king();
    }

    /** The questions' pages (ui/WillView): the flow a player clicks through, the will revealed once, no going back from it. */
    static void view() {
        for (int seed : new int[] {1, -77, 0x2C49A1, 123456789}) {
            com.hexhaki.piece.ui.WillView.State s = new com.hexhaki.piece.ui.WillView.State(seed);
            com.hexhaki.piece.ui.CreationView.Layout l = com.hexhaki.piece.ui.CreationView.Layout.of(480, 300);
            Check.that(s.step == com.hexhaki.piece.ui.WillView.INTRO && s.pageDone(), "opens on its first page, ready to begin");
            Check.that(com.hexhaki.piece.ui.WillView.at(l, s, l.x0() + 20, l.y1() - 16) == null, "no Back on the first page");
            Check.that(com.hexhaki.piece.ui.WillView.click(s, "pick:0") == com.hexhaki.piece.ui.WillView.NOTHING && s.step == 0,
                "no answer on the first page");
            com.hexhaki.piece.ui.WillView.click(s, "next");
            Check.that(s.step == 1 && !s.pageDone(), "Begin: the first question, unanswered");
            Check.that(com.hexhaki.piece.ui.WillView.click(s, "next") == com.hexhaki.piece.ui.WillView.NOTHING && s.step == 1,
                "no next page without an answer");
            Check.that(s.answers().length == 3 && s.question() == WillQuiz.draw(seed)[0], "the sitting's first question, three answers");
            int[] cards = {0, 0, 0};
            String hit = com.hexhaki.piece.ui.WillView.at(l, s, (l.x0() + l.x1()) / 2.0, l.y0() + 100);
            Check.that("pick:0".equals(hit), "the first answer card under the mouse: " + hit);
            int[] picks = new int[WillQuiz.ASKED];
            for (int k = 0; k < WillQuiz.ASKED; k++) {
                picks[k] = Math.floorMod(seed * 31 + k * 7, 3);
                cards[picks[k]]++;
                com.hexhaki.piece.ui.WillView.click(s, "pick:" + picks[k]);
                if (k < WillQuiz.ASKED - 1) {
                    Check.that(s.step == k + 2, "a click answers and turns the page");
                }
                if (k == 3) {
                    com.hexhaki.piece.ui.WillView.click(s, "back");
                    Check.that(s.step == 4 && s.shown[3] == picks[3], "Back: the last answer still picked");
                    com.hexhaki.piece.ui.WillView.click(s, "next");
                }
            }
            Check.that(s.step == WillQuiz.ASKED && s.pageDone(), "the last question waits for Reveal my will");
            Check.that(com.hexhaki.piece.ui.WillView.click(s, "next") == com.hexhaki.piece.ui.WillView.REVEAL
                && s.step == com.hexhaki.piece.ui.WillView.RESULT, "Reveal my will: the answers sent, the will's page");
            Check.that(s.result == WillQuiz.result(seed, picks) && s.result.chosen(), "the will the server works out: " + s.result);
            com.hexhaki.piece.ui.WillView.click(s, "back");
            Check.that(s.step == com.hexhaki.piece.ui.WillView.RESULT, "no going back to the answers once the will is revealed");
            Check.that(com.hexhaki.piece.ui.WillView.at(l, s, l.x0() + 20, l.y1() - 16) == null, "no Back on the will's page");
            Check.that(com.hexhaki.piece.ui.WillView.click(s, "next") == com.hexhaki.piece.ui.WillView.ACCEPT, "Accept closes it");
        }
    }

    /** The owner: "each color will have their own lines during clash": the winner's line is their will's (no will: their alignment's). */
    static void lines() {
        java.util.Set<String> all = new java.util.HashSet<>();
        for (ConquerorWill will : ConquerorWill.values()) {
            for (int id = 0; id < 12; id++) {
                String line = com.hexhaki.piece.haki.ClashFinale.line(will, 80, id);
                if (will == ConquerorWill.NONE) {
                    Check.that(line.equals(com.hexhaki.piece.haki.ClashFinale.line(80, id)), "no will: the alignment's line");
                } else {
                    Check.that(java.util.Arrays.asList(will.lines).contains(line), will + ": its own line, " + line);
                    all.add(will + line);
                }
            }
            if (will != ConquerorWill.NONE) {
                for (ConquerorWill other : ConquerorWill.values()) {
                    if (other != will && other != ConquerorWill.NONE) {
                        for (String line : will.lines) {
                            Check.that(!java.util.Arrays.asList(other.lines).contains(line), will + " and " + other + " never share a line");
                        }
                    }
                }
            }
        }
        Check.that(all.size() >= 12, "several lines of each will come up");
    }
}
