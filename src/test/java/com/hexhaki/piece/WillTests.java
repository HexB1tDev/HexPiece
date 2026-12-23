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

    public static void main(String[] args) throws Exception {
        wills();
        quiz();
        view();
        lines();
        gates();
        Check.done("WillTests");
    }

    /**
     * The wills: Protector red and black (its Ryou red and yellow), Strength purple and pink, King gold and yellow, and since 6.2.3
     * Control (the blue fading into teal-green), Freedom (white and silver), Fury (crimson and orange) and Ambition (violet and black).
     * Every one the questions give has its own Haki set, its own Ryou and its own words; the saved codes of the first ones never move.
     */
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
        // the saved codes: the first wills keep theirs (a player's will is kept as its ordinal)
        Check.that(ConquerorWill.NONE.ordinal() == 0 && ConquerorWill.GOOD.ordinal() == 1 && ConquerorWill.STRENGTH.ordinal() == 2
            && ConquerorWill.KING.ordinal() == 3 && ConquerorWill.RETIRED_SECOND.ordinal() == 5, "the saved codes of the first wills never move");
        Check.that(!ConquerorWill.RETIRED.chosen() && !ConquerorWill.RETIRED_SECOND.chosen() && !ConquerorWill.NONE.chosen(),
            "the retired codes and none are never a player's");
        // Control takes the blue fading into teal-green as it was, its Ryou that teal-green
        Check.that(ConquerorWill.CONTROL.haki == HakiColour.CONTROL && HakiColour.CONTROL.rim == HakiColour.CONTROL_RIM
            && HakiColour.CONTROL.glow == HakiColour.CONTROL_GLOW && HakiColour.CONTROL.body == 0
            && HakiColour.CONTROL_RIM == 0x3D62FF && HakiColour.CONTROL_GLOW == 0x4C7CFF && HakiColour.CONTROL_FADE == 0x2BF0A8
            && HakiColour.fades(HakiColour.CONTROL.rim), "Control: the vivid blue fading into teal-green, as it was");
        Check.that(ConquerorWill.CONTROL.ryou == com.hexhaki.piece.haki.RyouColour.TEAL_BLUE
            && com.hexhaki.piece.haki.RyouColour.TEAL_BLUE.band == HakiColour.CONTROL_FADE, "Control: its Ryou that teal-green");
        Check.that(ConquerorWill.CHOSEN.length == 7, "seven wills the questions give");
        java.util.Set<HakiColour> sets = new java.util.HashSet<>();
        java.util.Set<com.hexhaki.piece.haki.RyouColour> ryous = new java.util.HashSet<>();
        for (ConquerorWill will : ConquerorWill.CHOSEN) {
            Check.that(will.chosen() && will.index() >= 0 && ConquerorWill.CHOSEN[will.index()] == will, will + ": one the questions give");
            Check.that(will.haki != null && will.ryou != null && sets.add(will.haki) && ryous.add(will.ryou),
                will + ": a Haki set and a Ryou of its own");
            Check.that(will.title.startsWith("The Will of") && !will.blurb.isEmpty() && will.traits.length >= 3 && will.deeds.length >= 3
                && will.lines.length >= 4, will + ": its name, its words, its traits, what drives it and its clash lines");
            Check.that(!will.blurb.contains("you") && !will.blurb.contains("You"), will + ": its words never address the player");
        }
        for (ConquerorWill will : ConquerorWill.values()) {
            Check.that(ConquerorWill.byCode(will.ordinal()) == will, will + " saved and found again");
        }
        for (HakiColour colour : HakiColour.values()) {
            Check.that(HakiColour.thick(colour.rim) && HakiColour.thick((colour.rim >> 1) & 0x7F7F7F), colour + ": the thick glow, at any brightness");
        }
        Check.that(!HakiColour.thick(0x3C8CFF), "a plain blue is no will's");
        Check.that(HakiColour.blackCore(HakiColour.RED.rim) && !HakiColour.blackCore(HakiColour.STRENGTH.rim)
            && !HakiColour.blackCore(HakiColour.KING.rim), "only the red's core is pure black");
    }

    /**
     * The questions: 42 of them, twelve a sitting, four answers each, shuffled; each answer leans one way (3) and sometimes a little a
     * second (1); every question offers four different wills; answering as one kind of person gives that will in almost every sitting;
     * random answers give every will about as often (none under a tenth, none over a fifth); the server's tally the client's.
     */
    static void quiz() {
        Check.that(WillQuiz.POOL >= 40 && WillQuiz.ASKED == 12 && WillQuiz.ANSWERS == 4, "over forty questions, twelve a sitting, four answers");
        java.util.Set<String> texts = new java.util.HashSet<>();
        int[] leans = new int[ConquerorWill.CHOSEN.length];
        for (WillQuiz.Question q : WillQuiz.QUESTIONS) {
            Check.that(texts.add(q.text()) && q.answers().length == WillQuiz.ANSWERS, "each question once, four answers: " + q.text());
            java.util.Set<Integer> mains = new java.util.HashSet<>();
            for (WillQuiz.Answer a : q.answers()) {
                Check.that(a.text().length() <= 60, "an answer fits its card: " + a.text());
                int main = -1;
                int total = 0;
                for (int i = 0; i < a.weights().length; i++) {
                    total += a.weights()[i];
                    if (a.weights()[i] == 3) {
                        main = i;
                    }
                }
                Check.that(main >= 0 && total <= 4, "each answer leans one way, at most a little another: " + a.text());
                mains.add(main);
                leans[main]++;
                String lower = a.text().toLowerCase();
                for (String word : new String[] {"red", "purple", "yellow", "blue", "teal", "white", "silver", "orange", "violet", "colour"}) {
                    Check.that(!lower.matches(".*\\b" + word + "\\b.*"), "no answer names a colour: " + a.text());
                }
            }
            Check.that(mains.size() == WillQuiz.ANSWERS, "four different wills offered: " + q.text());
        }
        for (int i = 0; i < leans.length; i++) {
            Check.that(leans[i] >= 21 && leans[i] <= 27, ConquerorWill.CHOSEN[i] + ": as many answers as the others (" + leans[i] + ")");
        }
        java.util.Map<ConquerorWill, Integer> seen = new java.util.EnumMap<>(ConquerorWill.class);
        java.util.Map<ConquerorWill, Integer> reached = new java.util.EnumMap<>(ConquerorWill.class);
        java.util.Set<Integer> firsts = new java.util.HashSet<>();
        int sittings = 2000;
        for (long seed = 1; seed <= sittings; seed++) {
            int[] drawn = WillQuiz.draw(seed);
            Check.that(java.util.Arrays.stream(drawn).distinct().count() == WillQuiz.ASKED, "no question twice in a sitting");
            firsts.add(drawn[0]);
            // a player who always picks the answer that leans furthest one way
            for (ConquerorWill will : ConquerorWill.CHOSEN) {
                int[] shown = new int[WillQuiz.ASKED];
                for (int k = 0; k < WillQuiz.ASKED; k++) {
                    int best = 0;
                    for (int c = 0; c < WillQuiz.ANSWERS; c++) {
                        if (WillQuiz.picked(seed, k, c).points(will) > WillQuiz.picked(seed, k, best).points(will)) {
                            best = c;
                        }
                    }
                    shown[k] = best;
                }
                if (WillQuiz.result(seed, shown) == will) {
                    reached.merge(will, 1, Integer::sum);
                }
            }
            java.util.SplittableRandom r = new java.util.SplittableRandom(seed);
            int[] shown = new int[WillQuiz.ASKED];
            for (int k = 0; k < shown.length; k++) {
                shown[k] = r.nextInt(WillQuiz.ANSWERS);
            }
            ConquerorWill got = WillQuiz.result(seed, shown);
            Check.that(got.chosen(), "random answers give one of the wills");
            seen.merge(got, 1, Integer::sum);
        }
        Check.that(firsts.size() > 30, "sittings begin with different questions");
        for (ConquerorWill will : ConquerorWill.CHOSEN) {
            int s = seen.getOrDefault(will, 0);
            Check.that(s > sittings / 10 && s < sittings / 5, will + " comes of random answers about as often as the others (" + s + " of "
                + sittings + ")");
            int got = reached.getOrDefault(will, 0);
            Check.that(got > sittings * 85 / 100, "answering as " + will + " gives " + will + " (" + got + " of " + sittings + ")");
        }
        // the answers are shuffled: the first card is not always the same will's
        int[] first = new int[ConquerorWill.CHOSEN.length];
        for (long seed = 1; seed <= 400; seed++) {
            WillQuiz.Answer a = WillQuiz.picked(seed, 0, 0);
            for (int i = 0; i < first.length; i++) {
                if (a.weights()[i] == 3) {
                    first[i]++;
                }
            }
        }
        for (int i = 0; i < first.length; i++) {
            Check.that(first[i] > 20 && first[i] < 110, ConquerorWill.CHOSEN[i] + ": the first card is its now and then (" + first[i] + ")");
        }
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
            Check.that(s.answers().length == WillQuiz.ANSWERS && s.question() == WillQuiz.draw(seed)[0], "the sitting's first question, four answers");
            int[] cards = new int[WillQuiz.ANSWERS];
            String hit = com.hexhaki.piece.ui.WillView.at(l, s, (l.x0() + l.x1()) / 2.0, l.y0() + 100);
            Check.that("pick:0".equals(hit), "the first answer card under the mouse: " + hit);
            int[] picks = new int[WillQuiz.ASKED];
            for (int k = 0; k < WillQuiz.ASKED; k++) {
                picks[k] = Math.floorMod(seed * 31 + k * 7, WillQuiz.ANSWERS);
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

    /** Each will has its own lines in a clash: the winner's line is their will's; the picture's look too. */
    static void lines() {
        for (ConquerorWill will : ConquerorWill.values()) {
            boolean kind = will == ConquerorWill.GOOD || will == ConquerorWill.FREEDOM;
            Check.that(com.hexhaki.piece.haki.ClashFinale.look(will) == (kind ? com.hexhaki.piece.haki.ClashFinale.FRIENDLY
                : com.hexhaki.piece.haki.ClashFinale.DARK), will + ": its picture's look");
        }
        java.util.Set<String> all = new java.util.HashSet<>();
        for (ConquerorWill will : ConquerorWill.values()) {
            for (int id = 0; id < 12; id++) {
                String line = com.hexhaki.piece.haki.ClashFinale.line(will, id);
                if (will.lines.length == 0) {
                    Check.that(line.equals(com.hexhaki.piece.haki.ClashFinale.line(null, id)) && !line.isEmpty(), "no will: a line all the same");
                } else {
                    Check.that(java.util.Arrays.asList(will.lines).contains(line), will + ": its own line, " + line);
                    all.add(will + line);
                }
            }
            if (will.lines.length > 0) {
                for (ConquerorWill other : ConquerorWill.values()) {
                    if (other != will && other.lines.length > 0) {
                        for (String line : will.lines) {
                            Check.that(!java.util.Arrays.asList(other.lines).contains(line), will + " and " + other + " never share a line");
                        }
                    }
                }
            }
        }
        Check.that(all.size() >= 12, "several lines of each will come up");
    }

    /**
     * The Gates of Control: the Will of Control's alone, whatever fruit is eaten (server/WillGates holds only a player whose will is
     * Control; no fruit is named there or in the will's server); the gate key bound to K in the Haki keys; the seal, the pillar and the
     * flames finite and light at every age (haki/GateArt); a boss is never taken through a gate (BossTests walks it).
     */
    static void gates() throws Exception {
        String gates = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/WillGates.java"));
        String will = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/WillServer.java"));
        Check.that(gates.contains("return WillServer.stored(player) == ConquerorWill.CONTROL;") && gates.contains("if (!holds(player)")
            && !gates.contains("Fruit"), "the gates held by the Will of Control alone, never by a fruit");
        Check.that(!will.contains("FruitData") && !will.contains("Fruit.") && !will.contains("fruit("), "no fruit decides, changes or clears the will");
        String keys = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/PieceKeys.java"));
        Check.that(keys.contains("\"key.hexpiece.will_gates\", InputConstants.Type.KEYSYM, 85") && keys.contains("event.register(WILL_GATES);"),
            "the gate key U, registered (rebound in the Controls menu): never K, the original's Conqueror's Dominion's, which took its presses");
        String layout = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/KeyLayout.java"));
        Check.that(layout.contains("if (\"key.keyboard.k\".equals(gates.m_90865_())) {") && layout.contains("gatesOnce(minecraft);"),
            "a gate key left on K from before is moved to U once");
        String press = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/WillGateKey.java"));
        Check.that(press.contains("asked |= down && !wasDown;"), "its press read from its held state too, so a shared key still opens the gates");
        Check.that(will.contains("opened with the gate key"), "the Will of Control told its key");
        String lang = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        Check.that(lang.contains("\"key.hexpiece.will_gates\": \"Gates of Control\""), "the gate key named");
        for (String sound : com.hexhaki.piece.server.WillGates.SOUNDS) {
            Check.that(lang.contains("\"subtitles.hexhaki." + sound + "\""), sound + ": its subtitle");
        }
        int[] count = new int[1];
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        com.hexhaki.piece.haki.GateArt.Ground flat = (x, z) -> 0.0;
        for (int age = 0; age <= com.hexhaki.piece.haki.GateArt.GATE_FORM + 20; age += 10) {
            count[0] = 0;
            com.hexhaki.piece.haki.GateArt.seal(sink, flat, 0, 0, age, 1.0, 7);
            Check.that(finite[0] && count[0] < 10000, "a seal drawn finite and light at age " + age + " (" + count[0] + " quads)");
            count[0] = 0;
            com.hexhaki.piece.haki.GateArt.pillar(sink, 0, 0, com.hexhaki.piece.server.WillGates.SKY, 0, 1.5, age, 1.0, age % 20 == 0, 7);
            Check.that(finite[0] && count[0] > 0 && count[0] < 10000, "a pillar into the sky finite and light at age " + age + " ("
                + count[0] + " quads)");
            count[0] = 0;
            com.hexhaki.piece.haki.GateArt.engulf(sink, 1, 0, 1, 1.8, Math.min(0.99, age / 40.0), null, age, 3);
            Check.that(finite[0] && count[0] < 4000, "the flames on a body finite and light at age " + age + " (" + count[0] + " quads)");
        }
    }
}
