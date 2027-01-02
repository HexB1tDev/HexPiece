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

import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.Kiss;
import com.hexhaki.piece.npc.KissArt;
import com.hexhaki.piece.npc.KissCamera;
import com.hexhaki.piece.npc.KissChance;
import com.hexhaki.piece.npc.KissLines;
import com.hexhaki.piece.npc.RomanceRules;
import com.hexhaki.piece.npc.SeaBonds;
import com.hexhaki.piece.npc.SeaTalk;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

/**
 * The romance's scenes for two (npc/Kiss, KissTable, KissArt, server/RomanceActs, client/npc/KissFx): both halves of each last as long as
 * one another, the partner's flows without a jump, the camera keeps clear of both bodies and of the ground, the kiss on the lips lasts as
 * long as it is held, and everything a scene takes from the player is given back.
 */
public final class KissTests {
    private static final Path CLIPS = Path.of("src/main/resources/assets/hexhaki/player_animation");
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    public static void main(String[] args) throws Exception {
        clips();
        flow();
        again();
        camera();
        film();
        hold();
        hearts();
        grows();
        stolen();
        said();
        wiring();
        Check.done("KissTests");
    }

    static void clips() throws Exception {
        Set<String> own = new HashSet<>();
        for (int i = 0; i < Kiss.values().length * 2; i++) {
            Kiss kiss = Kiss.values()[i / 2];
            String clip = Files.readString(CLIPS.resolve(kiss.clip(i % 2 == 1) + ".json"));
            Check.that(own.add(kiss.clip(i % 2 == 1)) && (i % 2 == 1 || own.add(kiss.gesture.name())) && kiss.gesture.together(), kiss + ": a scene of its own for the partner");
            Check.that((kiss.near() || kiss.touch > Kiss.STEP) && kiss.touch < kiss.apart && kiss.apart <= kiss.ticks(), kiss + ": they come together, then part");
            if (kiss == Kiss.LIPS || kiss.holding()) {
                int again = kiss == Kiss.LIPS ? Kiss.AGAIN : kiss == Kiss.HANDS ? Kiss.TAKEN : 0;
                Check.that(clip.contains("\"isLoop\": true") && clip.contains("\"returnTick\": " + again), kiss + ": it goes on while held");
            } else {
                Check.that(clip.contains("\"endTick\": " + kiss.ticks()) && clip.contains("\"isLoop\": false"),
                    kiss + ": the player's half as long as the partner's");
            }
            Check.that(Kiss.byOrdinal(kiss.ordinal()) == kiss, "read back from the wire");
        }
        for (boolean woman : new boolean[] {false, true}) {
            Check.that(Files.readString(CLIPS.resolve(Kiss.parted(woman) + ".json")).contains("\"endTick\": " + Gesture.PARTED.ticks), "the parting's halves alike");
        }
        Check.that(Kiss.byOrdinal(-1) == Kiss.LIPS && Kiss.byOrdinal(Kiss.values().length) == Kiss.LIPS, "a number out of range is no crash");
    }

    /** No part jumps from one tick to the next (a turn is taken the short way round), the held kiss's round included. */
    static void flow() {
        for (int i = 0; i < Kiss.values().length * 2; i++) {
            Kiss kiss = Kiss.values()[i / 2];
            boolean woman = i % 2 == 1;
            float last = kiss == Kiss.LIPS || kiss.holding() ? 300.0F : kiss.gesture.stays() ? kiss.ticks() + 30.0F : kiss.ticks();
            float[][] before = GesturePose.pose(kiss.gesture, 1.0F, woman);
            for (float t = 1.5F; t <= last; t += 0.5F) {
                float[][] now = GesturePose.pose(kiss.gesture, t, woman);
                for (int part = 0; part < GesturePose.PARTS; part++) {
                    for (int c = 0; c < 6; c++) {
                        double a = before[part][c] * before[part][GesturePose.WEIGHT];
                        double b = now[part][c] * now[part][GesturePose.WEIGHT];
                        double step = c < 3 ? Math.abs(b - a) : Math.abs(Math.IEEEremainder(b - a, 360.0));
                        Check.that(step < (c < 3 ? 0.3 : 32.0), kiss + " at " + t + ": part " + part + " channel " + c + " jumps by " + step);
                    }
                }
                before = now;
            }
        }
    }

    /**
     * From one thing hand in hand to the next there is no moment with neither: each ends as it holds till the server's word of the next, however
     * late, on both of them; and those who let go for it take hands again, never there at once.
     */
    static void again() throws Exception {
        for (Kiss kiss : Kiss.values()) {
            Gesture g = kiss.gesture;
            Check.that(g.shown((float) 0x3FFFFFFF) == 0.0F, kiss + ": begun by a clock a moment ahead");
            if (kiss == Kiss.LIPS || kiss.holding() || kiss == Kiss.LETGO) {
                continue;
            }
            Check.that(kiss.back() == (kiss.near() ? Kiss.HOLD : Kiss.HANDS), kiss + ": hand in hand after it");
            Check.that(!kiss.near() || g.shown(kiss.ticks() + 60.0F) == kiss.ticks(), kiss + ": held for the next");
            for (int i = 0; i < 2 && kiss.near(); i++) {
                String clip = Files.readString(CLIPS.resolve(kiss.clip(i == 1) + ".json"));
                java.util.regex.Matcher stop = java.util.regex.Pattern.compile("\"stopTick\": (\\d+)").matcher(clip);
                Check.that(stop.find() && Integer.parseInt(stop.group(1)) >= kiss.ticks() + 100, kiss + ": the player's half held as long");
            }
        }
    }

    static void camera() {
        double[] cam = new double[3];
        double[] aim = new double[3];
        double[] lips = new double[3];
        for (Kiss kiss : Kiss.values()) {
            int last = kiss == Kiss.LIPS || kiss.holding() ? 300 : kiss.ticks();
            for (int side = -1; side <= 1; side += 2) {
                for (int t = 0; t <= last; t++) {
                    kiss.camera(t, side, cam, aim);
                    kiss.lips(t, lips);
                    double toPlayer = Math.hypot(cam[0], cam[2]);
                    double toPartner = Math.hypot(cam[0], cam[2] - Kiss.FACE);
                    Check.that(toPlayer > 1.4 && toPartner > 1.4, kiss + ": the camera clear of both of them");
                    Check.that(cam[1] > 0.6 && cam[0] * side > 0.0, kiss + ": over the ground, on the side it was given");
                    Check.that(Math.abs(lips[1] - aim[1]) < 0.5, kiss + ": the kiss in the picture's middle");
                }
            }
            Check.that(Kiss.out(0.0, 100.0) == 0.0 && Kiss.out(50.0, 50.0) == 1.0 && Kiss.out(50.0, 0.0) == 0.0,
                "it leaves the player's own camera and comes back to it");
        }
    }

    /** Hand in hand the camera goes on from the scene before, and the mouse turns it about the two of them as it turns a player's view. */
    static void film() {
        double[] cam = new double[3];
        double[] aim = new double[3];
        double[] was = new double[3];
        for (Kiss from : Kiss.values()) {
            for (Kiss to : Kiss.values()) {
                KissCamera before = new KissCamera(from);
                before.side(-1);
                before.at(40.0, was, aim);
                KissCamera now = new KissCamera(to);
                now.after(before, 40.0);
                for (double t = 0.0; t < 30.0; t += 0.5) {
                    now.at(t, cam, aim);
                    double step = Math.sqrt(Math.pow(cam[0] - was[0], 2) + Math.pow(cam[1] - was[1], 2) + Math.pow(cam[2] - was[2], 2));
                    Check.that(step < 0.32, from + " to " + to + " at " + t + ": the camera jumps by " + step);
                    Check.that(Math.hypot(cam[0], cam[2]) > 1.2 && Math.hypot(cam[0], cam[2] - Kiss.FACE) > 1.2, from + " to " + to + ": clear of both of them");
                    System.arraycopy(cam, 0, was, 0, 3);
                }
            }
        }
        for (double let = 40.0; let < 330.0; let += 23.0) {
            // a kiss let go wherever it has got to: the camera eases back to a tender one's
            KissCamera film = new KissCamera(Kiss.LIPS);
            film.at(0.0, was, aim);
            for (double t = 0.5; t < let + 50.0; t += 0.5) {
                if (t >= let) {
                    film.let(let);
                }
                film.at(t, cam, aim);
                double step = Math.sqrt(Math.pow(cam[0] - was[0], 2) + Math.pow(cam[1] - was[1], 2) + Math.pow(cam[2] - was[2], 2));
                Check.that(step < 0.06, "let go at " + let + ", " + t + ": the camera jumps by " + step);
                System.arraycopy(cam, 0, was, 0, 3);
            }
        }
        KissCamera turned = new KissCamera(Kiss.HOLD);
        turned.at(40.0, was, aim);
        turned.turn(90.0, 0.0);
        turned.at(40.0, cam, aim);
        Check.that(was[0] > 1.5 && cam[2] < aim[2] - 1.5, "the mouse to the right takes it from the player's right to behind them");
        for (int i = 0; i < 80; i++) {
            turned.turn(13.0, i < 40 ? 9.0 : -9.0);
            turned.at(40.0, cam, aim);
            Check.that(cam[1] >= 0.25 && cam[1] < 4.0 && Math.hypot(cam[0] - aim[0], cam[2] - aim[2]) > 0.4, "never under the ground nor over the top");
        }
    }

    static void hold() {
        Check.that(!RomanceRules.parts(RomanceRules.LINGER - 1, false, true) && RomanceRules.parts(RomanceRules.LINGER, false, true), "given by a click: a whole kiss");
        for (boolean woman : new boolean[] {false, true}) {
            float[][] held = GesturePose.pose(Gesture.LIPS, RomanceRules.LINGER, woman);
            float[][] parted = GesturePose.pose(Gesture.PARTED, 0.0F, woman);
            for (int part = 0; part < GesturePose.PARTS; part++) {
                for (int c = 0; c < 6; c++) {
                    Check.that(Math.abs(held[part][c] - parted[part][c]) < 0.01F, "a kiss given by a click parts where the parting begins: no jump");
                }
            }
        }
        Check.that(RomanceRules.LINGER > Kiss.LEAST && RomanceRules.LINGER <= Kiss.TENDER, "and is a tender one");
        // held on, it grows: never at once, never back, and wild well before anybody's finger is tired
        double before = 0.0;
        for (double t = 0.0; t < 600.0; t += 0.5) {
            double heat = Kiss.heat(t);
            Check.that(heat >= before && heat - before < 0.02 && Math.abs(Kiss.tip(t)) <= 1.0 && Math.abs(Kiss.tip(t + 0.5) - Kiss.tip(t)) < 0.2, "it grows, their heads change sides without a jump, at " + t);
            before = heat;
        }
        Check.that(Kiss.heat(50.0) == 0.0 && Kiss.heat(Kiss.AGAIN - Kiss.LIPS.touch) == 1.0 && Kiss.AGAIN + Kiss.ROUND <= RomanceRules.HOLD_MOST, "tender at first, wild from " + Kiss.AGAIN);
        Check.that(Kiss.tip(60.0) == 1.0 && Kiss.tip(102.0) == -1.0 && Kiss.tip(135.0) == 1.0 && Kiss.tip(170.0) == -1.0 && Kiss.tip(270.0) == -1.0, "from side to side");
        Check.that(!RomanceRules.parts(200, true, false), "it lasts as long as the key is held");
        Check.that(RomanceRules.parts(RomanceRules.HOLD_MOST, true, false) && RomanceRules.HOLD_MOST < Kiss.LIPS.ticks(), "and never for good");
    }

    /**
     * A kiss nobody asked for: a chance at every trust and with every temper, next to none with a stranger, better with every bit of trust;
     * none at all with another player's; turned down it is half of it again. The scene of one turned down is the kiss itself until they bend back.
     */
    static void stolen() {
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            double before = 0.0;
            for (int trust = -100; trust <= 100; trust++) {
                double chance = KissChance.chance(trust, temper, true, false, 0, 0L);
                Check.that(chance > 0.0 && chance < 1.0 && chance >= before, temper + " at " + trust + ": never for sure, never hopeless, better with trust: " + chance);
                before = chance;
                double other = KissChance.chance(trust, temper, false, false, 0, 0L);
                Check.that(other > 0.0 && other < chance * 0.5, temper + " at " + trust + ": somebody who goes for others, seldom");
                Check.that(Math.abs(KissChance.chance(trust, temper, true, false, 1, 0L) - chance * 0.5) < 0.02, temper + ": half of it the second time that day");
                Check.that(KissChance.chance(trust, temper, true, true, 0, 0L) == 0.0, temper + ": another player's: never");
                for (int times = 0; times < KissChance.ENOUGH; times++) {
                    double slap = KissChance.slap(trust, temper, times);
                    Check.that(slap >= 0.05 && slap <= 0.95, temper + ": a shove or a slap, either may be");
                }
                Check.that(KissChance.mine(trust, 0L) >= 0.1 && (trust < SeaBonds.ROMANCE) == (KissChance.mine(trust, 0L) < 1.0), "asked to be theirs: for sure only from the trust anybody is courted at");
            }
            double stranger = KissChance.chance(SeaBonds.CIVILIAN_PIRATE, temper, true, false, 0, 0L);
            Check.that(stranger > 0.01 && stranger < 0.06, temper + ": a pirate nobody knows: " + stranger);
            double courted = KissChance.chance(SeaBonds.ROMANCE, temper, true, false, 0, 0L);
            Check.that(courted > 0.5 && courted < 0.85, temper + ": one they would be with: " + courted);
        }
        // the more a pirate's head is worth the sooner they are kissed back, and asked for: the King of the Pirates by nearly anybody
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            for (int trust : new int[] {-100, SeaBonds.CIVILIAN_PIRATE, 0, 40, 100}) {
                double last = 0.0;
                double asked = 0.0;
                for (long bounty : new long[] {0L, 20_000_000L, 100_000_000L, 300_000_000L, 750_000_000L, 2_500_000_000L, 5_000_000_000L, 9_000_000_000L}) {
                    double chance = KissChance.chance(trust, temper, true, false, 0, bounty);
                    Check.that(chance >= last && chance < 1.0 && (chance > last || chance > 0.9 || bounty > 5_000_000_000L), temper + " at " + trust + ", " + bounty + ": a name helps: " + chance);
                    Check.that(KissChance.mine(trust, bounty) >= asked && KissChance.mine(trust, bounty) <= 1.0, "and to be theirs as well");
                    Check.that(KissChance.chance(trust, temper, true, true, 0, bounty) == 0.0, "another player's has eyes for nobody else, whoever asks");
                    last = chance;
                    asked = KissChance.mine(trust, bounty);
                }
            }
            double king = KissChance.chance(SeaBonds.CIVILIAN_PIRATE, temper, true, false, 0, com.hexhaki.piece.Standing.least(5));
            Check.that(king > 0.75, temper + ": a stranger, and the King of the Pirates: " + king);
            Check.that(KissChance.chance(-100, temper, true, false, 0, com.hexhaki.piece.Standing.least(5)) < 0.35, temper + ": whoever cannot stand them still seldom");
        }
        Check.that(KissChance.of(0.3, 0.5, 0.29, 0.9) == KissChance.Outcome.MELTS && KissChance.of(0.3, 0.5, 0.3, 0.49) == KissChance.Outcome.SLAPS
            && KissChance.of(0.3, 0.5, 0.99, 0.5) == KissChance.Outcome.SHOVES, "the draws");
        Check.that(KissChance.near(0.7, 0.0, 0.99) && !KissChance.near(1.6, 0.0, 0.99) && !KissChance.near(0.7, 1.0, 0.99) && !KissChance.near(0.7, 0.0, 0.5), "nose to nose, on one floor, face to face");
        for (Kiss kiss : new Kiss[] {Kiss.SHOVED, Kiss.SLAPPED}) {
            Check.that(kiss.refused() && !kiss.hearts() && !Kiss.LIPS.refused(), kiss + ": no hearts");
            double[] cam = new double[3];
            double[] aim = new double[3];
            double[] lips = new double[3];
            double[] at = new double[3];
            for (int t = 0; t <= 10; t++) {
                kiss.camera(t, 1, cam, aim);
                Kiss.LIPS.camera(t, 1, lips, at);
                Check.that(Math.abs(cam[0] - lips[0]) + Math.abs(cam[1] - lips[1]) + Math.abs(cam[2] - lips[2]) < 0.08, kiss + " at " + t + ": nobody can tell yet");
            }
            for (int i = 0; i < 2; i++) {
                float[][] held = GesturePose.pose(kiss.gesture, 4.0F, i == 1);
                float[][] kissed = GesturePose.pose(Gesture.LIPS, 4.0F, i == 1);
                for (int part = 0; part < GesturePose.PARTS; part++) {
                    for (int c = 0; c < 6; c++) {
                        Check.that(Math.abs(held[part][c] - kissed[part][c]) < 0.6F, kiss + ": the step nearer is the kiss's own, part " + part);
                    }
                }
                Check.that(!Kiss.shut(kiss.gesture, 20.0), kiss + ": with open eyes");
            }
        }
    }

    /** Words for all of it in every temper, short enough for a bubble and a page. */
    static void said() {
        HeartLines lines = KissLines.get();
        Set<String> known = new HashSet<>(KissLines.WORDS);
        Check.that(known.size() == KissLines.WORDS.size() && lines.lines().size() > 180, "words for all of it: " + lines.lines().size());
        Set<String> tempers = new HashSet<>();
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            tempers.add(temper.name().toLowerCase(java.util.Locale.ROOT));
            for (String word : known) {
                Check.that(lines.find(word, temper.name()).size() >= 3, word + " " + temper + ": enough to say");
                for (int roll = 0; roll < 40; roll++) {
                    String line = lines.pick(word, temper.name(), roll, "SixteenLettersXY", 0);
                    Check.that(!line.isEmpty() && line.length() <= 118 && line.indexOf('{') < 0, word + " " + temper + ": " + line.length() + " " + line);
                }
            }
        }
        Set<String> once = new HashSet<>();
        for (HeartLines.Line line : lines.lines()) {
            Check.that(known.contains(line.word()) && tempers.containsAll(line.tempers()) && once.add(line.text()), line.word() + ": a word and tempers there are, said once: " + line.text());
        }
    }

    static void hearts() {
        for (Kiss kiss : Kiss.values()) {
            if (!kiss.hearts()) {
                continue; // (hands held: the hearts are for what they do)
            }
            int[] quads = new int[1];
            for (double t = 0.0; t <= 120.0; t += 1.5) {
                double at = t;
                int before = quads[0];
                KissArt.draw((xyz, argb) -> {
                    quads[0]++;
                    for (double v : xyz) {
                        Check.that(Double.isFinite(v) && Math.abs(v) < 8.0, kiss + ": the hearts stay about the two of them");
                    }
                }, 0.0, 0.0, 3.0, 40.0, t, kiss.touch, Math.min(kiss.apart, 80), 1.0, 5);
                Check.that(at >= kiss.touch || quads[0] == before, kiss + ": no heart before the kiss");
                Check.that(quads[0] - before < 4000, kiss + ": light on the screen");
            }
            Check.that(quads[0] > 0, kiss + ": it has its hearts");
        }
    }

    /** Held on, a kiss has more hearts than a tender one, and no more than a screen bears. */
    static void grows() {
        int[] quads = new int[1];
        int tender = 0;
        for (double t = 20.0; t < 400.0; t += 5.0) {
            quads[0] = 0;
            KissArt.draw((xyz, argb) -> {
                quads[0]++;
                for (double v : xyz) {
                    Check.that(Double.isFinite(v) && Math.abs(v) < 8.0, "the hearts stay about the two of them");
                }
            }, 0.0, 0.0, 3.0, 40.0, t, Kiss.LIPS.touch, 1.0E6, 1.0, true, 5);
            tender = t <= 60.0 ? Math.max(tender, quads[0]) : tender;
            Check.that(quads[0] < 5500 && (t < 170.0 || quads[0] > tender * 1.4), "at " + t + ": " + quads[0] + " quads, " + tender + " at first");
        }
    }

    static String source(String name) throws Exception {
        return Files.readString(SRC.resolve(name));
    }

    static void wiring() throws Exception {
        String fx = source("client/npc/KissFx.java");
        Check.that(fx.contains("THIRD_PERSON_BACK") && fx.contains("restore();") && fx.contains("stands ? Pose.STANDING : null"),
            "filmed in the third person; the camera and the body given back");
        Check.that(source("client/dragon/DragonCamera.java").contains("KissFx.camera(") && source("client/dragon/UoFx.java").contains("KissFx.accept("),
            "the scene's camera and its word from the server");
        Check.that(source("client/BodyLock.java").contains("KissFx.holds()"), "the keys are held through it");
        Check.that(source("client/npc/GestureFade.java").contains("gesture == Gesture.PARTED"), "let go from wherever it has got to, without a jump");
        String server = source("server/RomanceActs.java");
        Check.that(server.contains("if (!RomanceRules.waits(act.kiss, act.own)) {\n                        together(npc, player, act, now);"),
            "asked for, it begins by itself; the kiss on the lips waits for the sneak key");
        Check.that(source("server/SeaTalkServer.java").contains("RomanceActs.answer("), "one of its own accord is answered by a right click");
        String fighter = source("npc/SeaFighter.java");
        Check.that(fighter.split("this\\.withOthers\\(level, now\\)", -1).length == 3, "swordsmen and brawlers alike come for a kiss, talk and follow");
        Check.that(server.contains("setForcedPose(null)") && server.contains("tell(Kiss.OFF") && server.contains("ServerStoppingEvent"),
            "a scene cut short lets go of both");
        Check.that(server.contains("UPRIGHT.containsKey(act.player)"), "one scene at a time for a player");
        for (String body : new String[] {"npc/Civilian.java", "npc/SeaFighter.java"}) {
            Check.that(source(body).matches("(?s).*return !this\\.gesture\\(\\)\\.together\\(\\) (&& !this\\.m_20068_\\(\\) )?&& super\\.m_6094_\\(\\);.*"),
                body + ": not pushed out of a kiss");
        }
    }
}
