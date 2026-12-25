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

import com.hexhaki.piece.haki.ConquerorStorm;
import com.hexhaki.piece.haki.ConquerorWill;
import com.hexhaki.piece.mind.Awe;
import com.hexhaki.piece.mind.Awe.Stage;
import com.hexhaki.piece.mind.Awe.Who;
import com.hexhaki.piece.npc.ConquerorLines;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.SeaTalk.Temper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** A player's Conqueror's Haki as everybody about them takes it (mind/Awe), what is said of it (talk/conqueror.txt), and who carries it out. */
public final class AweTests {
    private static final List<Temper> TOWN = List.of(Temper.KIND, Temper.TIMID, Temper.GRUFF, Temper.CHATTY, Temper.SHREWD);
    private static final List<Temper> MARINES = List.of(Temper.DUTIFUL, Temper.STERN, Temper.EASY);
    private static final List<Temper> PIRATES = List.of(Temper.ROWDY, Temper.CUNNING, Temper.LOYAL);
    private static final List<Temper> CHILDREN = List.of(Temper.CHEERFUL, Temper.SHY, Temper.CHEEKY);
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");
    private static final int SEEDS = 1500;
    /** What only somebody who fell, or saw somebody fall, would say. */
    private static final Pattern DOWN = Pattern.compile("(?i)\\b(fell|fall over|drop|flat on|unconscious|on the floor|lay there|lie here|help me up|down here)\\b");

    private AweTests() {
    }

    public static void main(String[] args) throws Exception {
        colours();
        same();
        goesOn();
        felled();
        own();
        unbowed();
        poses();
        lines();
        wired();
        Check.done("AweTests");
    }

    private static List<Temper> tempers(Who who) {
        List<Temper> all = new ArrayList<>(TOWN);
        all.addAll(MARINES);
        all.addAll(PIRATES);
        return switch (who) {
            case CHILD -> CHILDREN;
            case FOLK -> TOWN;
            case MARINE -> MARINES;
            case PIRATE -> PIRATES;
            default -> all;
        };
    }

    private static int seed(int i) {
        return i * 7753 + 11;
    }

    /** How a street of the town takes a will: hundredths of it. */
    private static Map<Stage, Double> street(ConquerorWill will, double power, boolean felled) {
        Map<Stage, Double> out = new EnumMap<>(Stage.class);
        for (Stage stage : Stage.values()) {
            out.put(stage, 0.0);
        }
        for (Temper temper : TOWN) {
            for (int i = 0; i < SEEDS; i++) {
                out.merge(Awe.after(Who.FOLK, temper, seed(i), will, power, felled), 100.0 / SEEDS / TOWN.size(), Double::sum);
            }
        }
        return out;
    }

    /** Each colour has its own way with a street. */
    private static void colours() {
        Map<ConquerorWill, Map<Stage, Double>> all = new EnumMap<>(ConquerorWill.class);
        for (ConquerorWill will : ConquerorWill.CHOSEN) {
            all.put(will, street(will, 1.0, false));
        }
        for (ConquerorWill will : ConquerorWill.CHOSEN) {
            Map<Stage, Double> one = all.get(will);
            String said = will + ": " + one;
            Check.that(will == ConquerorWill.KING || one.get(Stage.KNEEL) < all.get(ConquerorWill.KING).get(Stage.KNEEL) - 10, "a king's has the most on their knees; " + said);
            Check.that(will == ConquerorWill.FURY || one.get(Stage.RUN) < all.get(ConquerorWill.FURY).get(Stage.RUN) - 10, "fury has the most running; " + said);
            Check.that(will == ConquerorWill.CONTROL || one.get(Stage.BACK) < all.get(ConquerorWill.CONTROL).get(Stage.BACK) - 5, "control has the most stepping back; " + said);
            Check.that(will == ConquerorWill.FREEDOM ? one.get(Stage.LAUGH) > 40 : one.get(Stage.LAUGH) == 0.0, "a free one's alone has them laughing; " + said);
            Check.that(one.get(Stage.WAIT) + one.get(Stage.OVER) + one.get(Stage.PROUD) == 0.0, "nobody shrugs it off; " + said);
        }
        Map<Stage, Double> guard = all.get(ConquerorWill.GOOD);
        Check.that(all.get(ConquerorWill.KING).get(Stage.KNEEL) > 50, "before a king most of a street kneels");
        Check.that(guard.get(Stage.RUN) < 12 && guard.get(Stage.MARVEL) > 25, "few run from a protector, many stand there: " + guard);
        Map<Stage, Double> faint = street(ConquerorWill.KING, 0.0, false);
        Check.that(faint.get(Stage.KNEEL) < all.get(ConquerorWill.KING).get(Stage.KNEEL) - 10, "the stronger it is the more of them kneel");
        Check.that(street(ConquerorWill.STRENGTH, 1.0, true).get(Stage.KNEEL) > all.get(ConquerorWill.STRENGTH).get(Stage.KNEEL), "and of those it felled");
        for (ConquerorWill will : ConquerorWill.values()) {
            for (Temper temper : MARINES) {
                for (int i = 0; i < SEEDS; i++) {
                    Check.that(Awe.after(Who.MARINE, temper, seed(i), will, 1.0, i % 2 == 0) != Stage.RUN, "a Marine never runs from it");
                }
            }
            for (Temper temper : CHILDREN) {
                for (int i = 0; i < SEEDS; i++) {
                    Check.that(Awe.after(Who.FOLK, temper, seed(i), will, 1.0, i % 2 == 0) != Stage.KNEEL, "a child does not know what one kneels for");
                }
            }
        }
        Check.that(Awe.kneels(ConquerorWill.KING, 9) > Awe.kneels(ConquerorWill.FURY, 9), "nobody is knelt before longer than a king");
    }

    /** The same person takes the same will the same way, and another will by itself. */
    private static void same() {
        int changed = 0;
        for (int i = 0; i < SEEDS; i++) {
            Stage king = Awe.after(Who.FOLK, Temper.KIND, seed(i), ConquerorWill.KING, 1.0, false);
            Check.that(king == Awe.after(Who.FOLK, Temper.KIND, seed(i), ConquerorWill.KING, 1.0, false), "the same again");
            Check.that(Awe.stands(Temper.GRUFF, seed(i)) == Awe.stands(Temper.GRUFF, seed(i)), "and off balance or not, too");
            changed += king != Awe.after(Who.FOLK, Temper.KIND, seed(i), ConquerorWill.FURY, 1.0, false) ? 1 : 0;
        }
        Check.that(changed > SEEDS / 3, "another colour, another mind: " + changed);
    }

    /** The stages one goes through, in order; fails if it never ends. Down from {@code from} to {@code to} (none: -1). */
    private static List<Stage> course(Awe awe, int from, int to, int most) {
        List<Stage> out = new ArrayList<>();
        Stage last = awe.stage();
        out.add(last);
        for (int now = 0; now < most; now++) {
            Stage stage = awe.step(now, now >= from && now < to);
            if (stage != last) {
                out.add(stage);
                last = stage;
            }
            if (stage == Stage.OVER || stage == Stage.RUN) {
                return out;
            }
        }
        throw new AssertionError("FAILED: it never ends: " + out);
    }

    /** Past its reach: off balance or leaned into, then a stare, then their own way; and always an end. */
    private static void goesOn() {
        Set<Stage> seen = new HashSet<>();
        for (ConquerorWill will : ConquerorWill.values()) {
            for (Who who : List.of(Who.FOLK, Who.MARINE, Who.PIRATE)) {
                for (Temper temper : who == Who.FOLK ? List.of(Temper.KIND, Temper.TIMID, Temper.GRUFF, Temper.CHATTY, Temper.SHREWD, Temper.CHEEKY, Temper.SHY)
                    : tempers(who)) {
                    for (int i = 0; i < 40; i++) {
                        List<Stage> way = course(new Awe(who, temper, seed(i), will, 1.0, 4 + i, false, 0, ConquerorStorm.HOLD_FULL), -1, -1, 900);
                        Check.that(way.get(0) == Stage.WAIT && (way.get(1) == Stage.STAGGER || way.get(1) == Stage.BRACE) && way.get(2) == Stage.MARVEL,
                            "it goes through them, then they stare: " + way);
                        Check.that(way.size() >= 4 && way.size() <= 5, "then one thing, and it is over: " + way);
                        Stage last = way.get(way.size() - 1);
                        Check.that(last == Stage.OVER || last == Stage.RUN, "an end: " + way);
                        seen.addAll(way);
                    }
                }
            }
        }
        Check.that(seen.containsAll(List.of(Stage.KNEEL, Stage.BACK, Stage.RUN, Stage.LAUGH, Stage.COPY)), "everything there is happens: " + seen);
        Awe near = new Awe(Who.FOLK, Temper.TIMID, 40, ConquerorWill.KING, 1.0, 4, false, 0, 40);
        Awe far = new Awe(Who.FOLK, Temper.TIMID, 40, ConquerorWill.KING, 1.0, 60, false, 0, 40);
        int first = 0;
        while (near.step(first, false) == Stage.WAIT) {
            Check.that(far.step(first, false) == Stage.WAIT, "it spreads: the near ones feel it first");
            first++;
        }
        Check.that(far.step(first, false) == Stage.WAIT, "and the far ones after them");
        Awe late = new Awe(Who.FOLK, Temper.KIND, 3, ConquerorWill.KING, 1.0, 10, false, 0, 40);
        Check.that(late.step(500, false) == Stage.OVER, "one who was not there for it does not stagger long after it");
    }

    /** Felled: up again, a hand to the head, then the same; felled once more in the middle of it, from the start. */
    private static void felled() {
        for (ConquerorWill will : ConquerorWill.values()) {
            for (Temper temper : TOWN) {
                for (int i = 0; i < 40; i++) {
                    List<Stage> way = course(new Awe(Who.FOLK, temper, seed(i), will, 1.0, 5, false, 0, 40), 2, 90, 900);
                    Check.that(way.get(0) == Stage.WAIT && way.get(1) == Stage.DAZED && !way.contains(Stage.STAGGER) && !way.contains(Stage.BRACE),
                        "nobody staggers who has been knocked down: " + way);
                    Check.that(way.size() == 3 && way.get(2) == Stage.RUN || way.size() == 4, "then one thing: " + way);
                }
            }
        }
        Awe again = new Awe(Who.PIRATE, Temper.LOYAL, 5, ConquerorWill.KING, 1.0, 5, false, 0, 40);
        again.step(2, true);
        Check.that(again.felled() && again.step(50, false) == Stage.DAZED, "up again");
        Check.that(again.step(60, true) == Stage.WAIT && again.step(100, false) == Stage.DAZED, "down once more, and up once more");
    }

    /** The player's own: after it is over, one after another, one thing, and never a knee or a step back. */
    private static void own() {
        for (Who who : List.of(Who.LOVE, Who.CHILD, Who.CREW)) {
            Check.that(who.own(), who + " is theirs");
            for (Temper temper : tempers(who)) {
                for (int i = 0; i < 60; i++) {
                    Awe awe = new Awe(who, temper, seed(i), ConquerorWill.FURY, 1.0, 3, false, 0, 40);
                    for (int now = 0; now <= 40; now++) {
                        Check.that(awe.step(now, false) == Stage.WAIT, "they have seen it before: they wait for the end of it");
                    }
                    Check.that(course(new Awe(who, temper, seed(i), ConquerorWill.FURY, 1.0, 3, false, 0, 40), -1, -1, 400).equals(
                        List.of(Stage.WAIT, Stage.PROUD, Stage.OVER)), "proud, and that is all");
                    Gesture gesture = Awe.proud(who, temper, seed(i));
                    Check.that(gesture != null && gesture != Gesture.HOMAGE && gesture != Gesture.WARD && !gesture.together(), who + " on their own: " + gesture);
                    Check.that(gesture != Gesture.SWOON || who == Who.LOVE, "only the one who loves them swoons");
                }
            }
        }
        for (Who who : List.of(Who.FOLK, Who.MARINE, Who.PIRATE)) {
            Check.that(!who.own(), who + " is not");
        }
    }

    /** A match for the player leans into it and goes on; knocked down they go on as well, once up. */
    private static void unbowed() {
        for (int i = 0; i < 200; i++) {
            Check.that(course(new Awe(Who.PIRATE, Temper.CUNNING, seed(i), ConquerorWill.KING, 1.0, 9, true, 0, 40), -1, -1, 400).equals(
                List.of(Stage.WAIT, Stage.BRACE, Stage.OVER)), "leaned into, no more");
            Check.that(course(new Awe(Who.MARINE, Temper.EASY, seed(i), ConquerorWill.KING, 1.0, 9, true, 0, 40), 3, 60, 400).equals(
                List.of(Stage.WAIT, Stage.OVER)), "nobody holds them back from the fight");
        }
    }

    /** What the body does: each stage's gesture outlasts the stage or holds, and nothing leaves the ground or goes through it. */
    private static void poses() {
        Check.that(Gesture.STAGGER.awe() && Gesture.HOMAGE.awe() && Gesture.AWED.flows() && !Gesture.LAUGH.awe(), "which gestures are of it");
        Check.that(Gesture.AWED.ticks >= 600 && Gesture.HOMAGE.ticks >= 400 && Gesture.WARD.ticks >= 200, "what holds outlasts its stage");
        for (Stage stage : List.of(Stage.STAGGER, Stage.BRACE, Stage.MARVEL, Stage.DAZED, Stage.KNEEL, Stage.BACK, Stage.COPY)) {
            Check.that(stage.gesture != null && stage.gesture.awe() && !stage.gesture.together(), stage + " has a gesture of its own");
            float[][] was = null;
            for (float t = 0.0F; t < Math.min(160, stage.gesture.ticks); t += 1.0F) {
                float[][] pose = GesturePose.pose(stage.gesture, t);
                if (was != null) {
                    for (int part = 0; part < pose.length; part++) {
                        for (int k = 3; k < 6; k++) {
                            float a = was[part][k] * was[part][7];
                            float b = pose[part][k] * pose[part][7];
                            // (a blast throws the arms; a head, part 1, never snaps)
                            Check.that(Math.abs(a - b) < (part == 1 ? 15.0F : 40.0F), stage + " at " + t + ": part " + part + " jumps by " + (b - a));
                        }
                    }
                }
                was = pose;
            }
        }
        Check.that(Awe.kneels(ConquerorWill.KING, 0x7FFFFFFF) < Gesture.HOMAGE.ticks, "nobody is on their knees for longer than the pose is held");
    }

    /** Everybody has words for every colour, enough of them, short enough to be read, none twice. */
    private static void lines() {
        HeartLines all = ConquerorLines.get();
        Set<String> tempers = new HashSet<>();
        for (Temper temper : Temper.values()) {
            tempers.add(temper.name().toLowerCase(Locale.ROOT));
        }
        List<String> words = ConquerorLines.words();
        Check.that(words.size() == Who.values().length * 9 && new HashSet<>(words).size() == words.size(), "seven colours, any of them, and the fallen, for each: " + words.size());
        Set<String> seen = new HashSet<>();
        for (HeartLines.Line line : all.lines()) {
            Check.that(words.contains(line.word()), "a word there is: " + line.word());
            Check.that(tempers.containsAll(line.tempers()), "tempers there are: " + line.tempers());
            Check.that(line.text().length() <= 110, "short enough: " + line.text());
            Check.that(seen.add(line.text().toLowerCase(Locale.ROOT)), "said once: " + line.text());
            Check.that(line.word().endsWith("_fell") || !DOWN.matcher(line.text()).find(), "nobody speaks of falling where nobody fell: " + line.text());
            Check.that(line.text().replace("{player}", "").indexOf('{') < 0, "no other blank: " + line.text());
        }
        for (Who who : Who.values()) {
            for (Temper temper : tempers(who)) {
                for (ConquerorWill will : ConquerorWill.values()) {
                    Check.that(all.find(who.word() + "_" + ConquerorLines.colour(will), temper.name()).size() >= 2, who + ", " + temper + ", of " + will + ": two at least");
                    for (int roll = 0; roll < 2048; roll += 97) {
                        String line = ConquerorLines.pick(who, temper.name(), will, roll % 2 == 0, roll, "Ann");
                        Check.that(roll % 2 == 0 || !DOWN.matcher(line).find(), "and nobody says so: " + line);
                        Check.that(!line.isEmpty() && !line.contains("{"), who + " of " + will + ": " + line);
                    }
                }
                Check.that(all.find(who.word() + "_" + ConquerorLines.FELL, temper.name()).size() >= 2, who + ", " + temper + ", up again: two at least");
                Check.that(all.find(who.word() + "_" + ConquerorLines.ANY, temper.name()).size() >= 2, who + ", " + temper + ", whatever the colour");
            }
        }
        Check.that(ConquerorLines.colour(ConquerorWill.NONE).equals("red") && ConquerorLines.colour(ConquerorWill.GOOD).equals("red"), "no will found yet is red, as it looks");
    }

    private static String read(String file) throws Exception {
        return Files.readString(SRC.resolve(file));
    }

    /** Who carries it out. */
    private static void wired() throws Exception {
        Check.that(read("server/ConquerorRelease.java").contains("HakiAwe.released(player, "), "a release is noticed");
        for (String who : List.of("npc/Civilian.java", "npc/Child.java", "npc/SeaFighter.java")) {
            String body = read(who);
            Check.that(body.contains("HakiAwe.drives(this, level, now)"), who + " is moved by it");
            Check.that(body.indexOf("HoldupServer.drives(this") < body.indexOf("HakiAwe.drives(this"), who + ": a gun pointed at them comes first");
        }
        String awe = read("server/HakiAwe.java");
        Check.that(awe.contains("take(MindBudget.Cost.VOICE") && awe.contains("take(MindBudget.Cost.LOOK"), "it pays for its look and its words");
        Check.that(!awe.contains("m_26519_(") && !awe.contains("m_7864_("), "and searches no way of its own");
        Check.that(!read("server/NpcBarks.java").contains("HAKI_"), "and nobody speaks of it twice");
    }
}
