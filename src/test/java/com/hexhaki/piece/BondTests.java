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

import com.hexhaki.piece.mind.Awe.Who;
import com.hexhaki.piece.mind.Bond;
import com.hexhaki.piece.mind.Bond.In;
import com.hexhaki.piece.mind.Bond.Stage;
import com.hexhaki.piece.mind.Danger;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.KinLines;
import com.hexhaki.piece.npc.SeaTalk.Temper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** A player's own in danger beside them (mind/Bond): what they do, where they stand, what they call out (talk/kin.txt), and who carries it out. */
public final class BondTests {
    private static final List<Temper> TOWN = List.of(Temper.KIND, Temper.TIMID, Temper.GRUFF, Temper.CHATTY, Temper.SHREWD);
    private static final List<Temper> CHILDREN = List.of(Temper.CHEERFUL, Temper.SHY, Temper.CHEEKY);
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    private BondTests() {
    }

    public static void main(String[] args) throws Exception {
        choices();
        course();
        steady();
        tended();
        spots();
        ways();
        poses();
        lines();
        wired();
        Check.done("BondTests");
    }

    private static In in(long now, int threats, double odds, double health, boolean kids) {
        return new In(now, threats, 8.0, 2.0, odds, health, 1.0, kids, false);
    }

    private static In insists(long now, double odds, double health) {
        return new In(now, 1, 8.0, 2.0, odds, health, 1.0, false, false, true);
    }

    private static Stage choose(Who who, Temper temper, double odds, double health, boolean kids) {
        return Bond.choose(who, temper, in(0, 1, odds, health, kids), null);
    }

    /** What they do goes by their heart, the odds, their wounds and the children. */
    private static void choices() {
        Check.that(choose(Who.LOVE, Temper.GRUFF, 1.5, 1.0, false) == Stage.BESIDE && choose(Who.LOVE, Temper.KIND, 1.5, 1.0, false) == Stage.BESIDE,
            "with the odds good a brave one stands by them");
        Check.that(choose(Who.LOVE, Temper.TIMID, 1.3, 1.0, false) == Stage.BEHIND, "a timid one keeps behind them");
        Check.that(choose(Who.LOVE, Temper.TIMID, 9.0, 1.0, false) == Stage.BEHIND, "however good they are");
        Check.that(choose(Who.LOVE, Temper.KIND, 0.6, 1.0, false) == Stage.BEHIND, "in an even fight they keep behind the player");
        Check.that(choose(Who.LOVE, Temper.KIND, 0.6, 1.0, true) == Stage.BEHIND, "the children keep behind them too");
        for (Temper temper : TOWN) {
            for (double odds = 0.0; odds < 5.0; odds += 0.05) {
                Check.that(choose(Who.LOVE, temper, odds, 1.0, false) != Stage.AWAY, "the one who loves them never leaves them for bad odds");
                Check.that(Bond.choose(Who.LOVE, temper, insists(0, odds, 1.0), null) == Stage.BESIDE, "one who insists stands beside them, whatever comes");
            }
            Check.that(Bond.choose(Who.LOVE, temper, insists(0, 1.0, 0.4), null) == Stage.BEHIND && Bond.choose(Who.LOVE, temper, insists(0, 1.0, 0.4), Stage.BESIDE)
                == Stage.BESIDE && Bond.choose(Who.LOVE, temper, insists(0, 1.0, 0.3), Stage.BESIDE) == Stage.AWAY, "until they can hardly stand");
            Check.that(Bond.stubborn(Who.LOVE, temper, in(0, 1, 0.1, 1.0, false)) && !Bond.stubborn(Who.LOVE, temper, in(0, 1, 0.1, 0.2, false))
                && !Bond.stubborn(Who.CREW, temper, in(0, 1, 0.1, 1.0, false)), "that they should go they know");
        }
        Check.that(choose(Who.CREW, Temper.GRUFF, 0.1, 1.0, false) == Stage.AWAY, "that much only love does");
        for (Who who : List.of(Who.LOVE, Who.CREW)) {
            for (Temper temper : TOWN) {
                Check.that(choose(who, temper, 9.0, 0.3, false) == Stage.AWAY, "badly hurt nobody stays");
                Check.that(choose(who, temper, 9.0, 0.45, false) == Stage.BEHIND, "hurt nobody stands in front");
                Stage last = Stage.AWAY;
                for (double odds = 0.0; odds < 4.0; odds += 0.05) {
                    Stage next = choose(who, temper, odds, 1.0, false);
                    Check.that(rank(next) >= rank(last) || last == Stage.BEHIND && Bond.heart(who, temper) >= 1.3, "the better the odds the braver: " + temper);
                    last = next;
                }
            }
        }
        for (Temper temper : CHILDREN) {
            for (double odds = 0.0; odds < 6.0; odds += 0.1) {
                Stage stage = choose(Who.CHILD, temper, odds, 1.0, false);
                Check.that(stage == Stage.BEHIND || stage == Stage.AWAY, "a child never stands up to it");
                Check.that(stage == Stage.BEHIND, "nor leaves their parent for bad odds");
            }
            Check.that(choose(Who.CHILD, temper, 3.0, 1.0, false) == Stage.BEHIND && choose(Who.CHILD, temper, 3.0, 0.5, false) == Stage.AWAY,
                "behind their parent, and away once hurt");
        }
    }

    private static int rank(Stage stage) {
        return stage == Stage.AWAY ? 0 : stage == Stage.BEHIND ? 1 : 2;
    }

    /** From the first moment to the last. */
    private static void course() {
        Bond bond = new Bond(Who.LOVE, Temper.KIND);
        Check.that(bond.alarm(false, 0) == Stage.START, "they notice it");
        long now = 0;
        while (bond.stage() == Stage.START) {
            bond.step(in(now += 5, 1, 0.6, 1.0, false));
            Check.that(now < 40, "and do not stand there for long");
        }
        Check.that(bond.stage() == Stage.BEHIND, "behind the player");
        Check.that(bond.alarm(true, now) == Stage.WARN && bond.told(), "another one, that the player does not see: they say so");
        long at = now;
        while (bond.stage() == Stage.WARN) {
            bond.step(in(now += 5, 2, 0.6, 1.0, false));
        }
        Check.that(now - at >= 30 && now - at < 45 && bond.stage() == Stage.BEHIND, "the arm out long enough to be seen, and back behind them");
        at = now;
        while (bond.stage() == Stage.BEHIND) {
            bond.step(in(now += 5, 0, 9.0, 1.0, false));
        }
        Check.that(bond.stage() == Stage.AFTER && now - at >= 45 && now - at <= 60, "nothing there any more: over to the player");
        at = now;
        while (bond.stage() == Stage.AFTER) {
            bond.step(in(now += 5, 0, 9.0, 1.0, false));
            Check.that(now - at < 200, "and then on with the day");
        }
        Check.that(bond.stage() == Stage.CALM, "calm");
        for (Stage when : List.of(Stage.AFTER, Stage.TEND)) {
            Bond again = new Bond(Who.LOVE, Temper.KIND);
            again.alarm(false, 0);
            for (now = 5; now < 40; now += 5) {
                again.step(in(now, 1, 0.6, 1.0, false));
            }
            for (; again.stage() != when; now += 5) {
                again.step(new In(now, 0, 1.0e6, 2.0, 9.0, 1.0, 0.4, false, true));
                Check.that(now < 400, "it comes to " + when);
            }
            Check.that(again.step(in(now, 1, 0.6, 1.0, false)) == Stage.START, "it comes again while they are at " + when + ": they see it");
        }
        Bond little = new Bond(Who.CHILD, Temper.CHEEKY);
        Check.that(little.called(0) == Stage.CALM, "nobody is called away from nothing");
        little.alarm(false, 0);
        Check.that(little.called(3) == Stage.AWAY, "called away by their mother or father a child goes at once");
        Bond gone = new Bond(Who.LOVE, Temper.TIMID);
        gone.alarm(false, 0);
        for (now = 5; gone.stage() == Stage.START; now += 5) {
            gone.step(in(now, 0, 0.1, 0.2, false));
        }
        Check.that(gone.stage() == Stage.AFTER, "gone before they knew what it was: nothing to run from");
        Bond late = new Bond(Who.CREW, Temper.GRUFF);
        late.alarm(false, 0);
        for (now = 5; late.stage() != Stage.BESIDE; now += 5) {
            late.step(in(now, 1, 2.0, 1.0, false));
        }
        Check.that(late.step(new In(now, 1, 30.0, 40.0, 2.0, 1.0, 1.0, false, false)) == Stage.CALM, "the player gone off, and it with them: nothing to do");
        Bond left = new Bond(Who.CHILD, Temper.CHEERFUL);
        left.alarm(false, 0);
        for (now = 5; left.stage() != Stage.BEHIND; now += 5) {
            left.step(in(now, 1, 2.0, 1.0, false));
        }
        Check.that(left.step(new In(now, 1, 6.0, 40.0, 2.0, 1.0, 1.0, false, false)) == Stage.CALM, "left behind, a child does not run anywhere: they catch up");
    }

    /** Nobody dithers between two things while the scales swing a little. */
    private static void steady() {
        for (Temper temper : TOWN) {
            for (double about : new double[] {0.26, 0.3, 0.5, 0.87, 1.0, 1.2}) {
                Bond bond = new Bond(Who.LOVE, temper);
                bond.alarm(false, 0);
                int changes = 0;
                Stage last = null;
                for (long now = 5; now < 1200 && bond.stage() != Stage.AWAY; now += 5) {
                    Stage stage = bond.step(in(now, 1, about * (1.0 + 0.08 * Math.sin(now * 0.7)), 1.0, false));
                    changes += last != null && stage != last ? 1 : 0;
                    last = stage;
                }
                Check.that(changes <= 2, temper + " at " + about + " changes its mind " + changes + " times");
            }
        }
    }

    /** A wounded player is seen to afterwards, by a grown one, once. */
    private static void tended() {
        for (Who who : List.of(Who.LOVE, Who.CREW, Who.CHILD)) {
            Bond bond = new Bond(who, who == Who.CHILD ? Temper.SHY : Temper.TIMID);
            bond.alarm(false, 0);
            boolean tends = false;
            long now = 5;
            for (; now < 60; now += 5) {
                bond.step(in(now, 1, 2.0, 1.0, false));
            }
            for (; now < 600 && bond.stage() != Stage.CALM; now += 5) {
                tends |= bond.step(new In(now, 0, 1.0e6, 2.0, 9.0, 1.0, 0.4, false, true)) == Stage.TEND;
            }
            Check.that(tends == (who != Who.CHILD), who + (tends ? " tends a wound" : " leaves that to the grown ones"));
            Check.that(bond.stage() == Stage.CALM, "and that ends too");
        }
    }

    private static final double PX = 100.0;
    private static final double PZ = -40.0;

    /** Behind means behind, nobody stands in anybody, and nobody stands in the fight. */
    private static void spots() {
        for (int i = 0; i < 48; i++) {
            double a = i * Math.PI / 24.0;
            for (double gap : new double[] {1.5, 3.0, 5.0, 8.0, 14.0, 28.0}) {
                double[] threat = {PX + Math.cos(a) * gap, PZ + Math.sin(a) * gap};
                for (boolean beside : new boolean[] {false, true}) {
                    List<double[]> all = new ArrayList<>();
                    for (int place = 0; place < 6; place++) {
                        double[] spot = Bond.spot(PX, PZ, List.of(threat), beside, place);
                        double off = Math.hypot(spot[0] - threat[0], spot[1] - threat[1]);
                        Check.that(off > gap, "further from it than the player is: " + off + " of " + gap);
                        Check.that(gap > 4.0 || off > gap + 2.0, "and well out of a brawl");
                        double by = Math.hypot(spot[0] - PX, spot[1] - PZ);
                        Check.that(by > 1.2 && by < 9.0, "by the player, not in them: " + by);
                        for (double[] other : all) {
                            Check.that(Math.hypot(spot[0] - other[0], spot[1] - other[1]) > 0.95, "nobody inside anybody");
                        }
                        all.add(spot);
                        if (!beside && place == 0) {
                            Check.that(!Bond.clear(spot[0], spot[1], threat[0], threat[1], PX, PZ), "the player between it and them");
                        }
                        if (beside) {
                            Check.that(Bond.clear(spot[0], spot[1], threat[0], threat[1], PX, PZ), "room for a stone past the player: " + gap + " " + place);
                        }
                    }
                }
            }
        }
        double[] two = Bond.spot(0, 0, List.of(new double[] {6, 0}, new double[] {0, 6}), false, 0);
        Check.that(two[0] < -0.5 && two[1] < -0.5, "two of them: away from both");
        double[] round = Bond.spot(0, 0, List.of(new double[] {6, 0}, new double[] {-6, 0}), false, 0);
        Check.that(Math.hypot(round[0], round[1]) < 0.1, "from both sides: close to the player");
        double[] far = Bond.spot(0, 0, List.of(new double[] {20, 0}), false, 0);
        double[] near = Bond.spot(0, 0, List.of(new double[] {3, 0}), false, 0);
        Check.that(-far[0] < 1.6 && -near[0] > 4.0, "close at the player's back while it is far off, further back once it is upon them");
    }

    /** Which side it comes from, as the player looks. */
    private static void ways() {
        // yaw 0 looks along +z, its right hand toward -x; yaw 90 looks along -x, its right hand toward -z
        Check.that(Bond.way(0, 0, 5).equals("ahead") && Bond.way(0, 0, -5).equals("behind") && Bond.way(0, -5, 0).equals("right") && Bond.way(0, 5, 0).equals("left"),
            "looking south");
        Check.that(Bond.way(90, -5, 0).equals("ahead") && Bond.way(90, 5, 0).equals("behind") && Bond.way(90, 0, -5).equals("right")
            && Bond.way(450, 0, 5).equals("left"), "looking west, however often turned");
        Check.that(!Bond.worth("ahead", 5, 1, 3.0) && Bond.worth("ahead", 20, 1, 3.0) && Bond.worth("behind", 5, 1, 3.0) && Bond.worth("ahead", 5, 3, 3.0)
            && Bond.worth("ahead", 5, 1, Danger.GREAT), "nobody tells them what they see for themselves");
        Check.that(Bond.call("left", 1, 3.0).equals("left") && Bond.call("left", 4, 3.0).equals("many") && Bond.call("left", 4, Danger.WARLORD).equals("great"),
            "the worst of it first");
        for (String way : List.of("ahead", "behind", "left", "right", "many", "great")) {
            Check.that(KinLines.WORDS.contains(way), "there are words for " + way);
        }
        Check.that(!Bond.clear(0, 0, 10, 0, 5, 0.5) && Bond.clear(0, 0, 10, 0, 5, 1.5) && Bond.clear(0, 0, 10, 0, 12, 0) && Bond.clear(0, 0, 10, 0, -2, 0),
            "in the line of a stone, or not");
    }

    /** The body: nothing jumps, a head least of all. */
    private static void poses() {
        for (Gesture gesture : List.of(Gesture.SHELTER, Gesture.FISTS, Gesture.TEND, Gesture.SHIELD)) {
            Check.that(gesture.bond() && gesture.flows() && !gesture.awe() && !gesture.fright() && !gesture.together() && !gesture.down(), gesture + " is one of theirs");
            float[][] was = null;
            for (float t = 0.0F; t <= Math.min(400, gesture.ticks); t += 1.0F) {
                float[][] pose = GesturePose.pose(gesture, t);
                if (was != null) {
                    for (int part = 0; part < pose.length; part++) {
                        for (int k = 3; k < 6; k++) {
                            float by = Math.abs(pose[part][k] * pose[part][7] - was[part][k] * was[part][7]);
                            Check.that(by < (part == 1 ? 8.0F : 30.0F), gesture + " at " + t + ": part " + part + " jumps by " + by);
                        }
                    }
                }
                was = pose;
            }
        }
        for (Gesture stands : List.of(Gesture.SHELTER, Gesture.FISTS, Gesture.SHIELD)) {
            for (float t = 10.0F; t < 300.0F; t += 1.0F) {
                float[][] pose = GesturePose.pose(stands, t);
                Check.that(Math.abs(pose[0][3]) < 1.0F, stands + " stands upright: the whole body tips with any lean");
                Check.that(Math.abs(pose[4][3]) < 14.0F && Math.abs(pose[5][3]) < 14.0F, stands + " has both feet on the ground");
            }
        }
        Check.that(Stage.BEHIND.gesture == Gesture.SHELTER && Stage.BESIDE.gesture == Gesture.FISTS && Stage.TEND.gesture == Gesture.TEND, "each at its place");
    }

    private static void lines() {
        HeartLines all = KinLines.get();
        Set<String> tempers = new HashSet<>();
        for (Temper temper : Temper.values()) {
            tempers.add(temper.name().toLowerCase(Locale.ROOT));
        }
        Set<String> words = new HashSet<>();
        for (Who who : List.of(Who.LOVE, Who.CHILD, Who.CREW)) {
            for (String word : KinLines.words(who)) {
                words.add(who.word() + "_" + word);
                for (Temper temper : who == Who.CHILD ? CHILDREN : List.of(Temper.values())) {
                    Check.that(all.find(who.word() + "_" + word, temper.name()).size() >= 2, who + " " + word + " " + temper + ": two at least");
                    for (int roll = 0; roll < 40; roll++) {
                        String line = KinLines.pick(who, word, temper.name(), roll * 13, "Ann");
                        Check.that(!line.isEmpty() && !line.contains("{"), who + " " + word + ": " + line);
                    }
                }
            }
        }
        Set<String> seen = new HashSet<>();
        for (HeartLines.Line line : all.lines()) {
            Check.that(words.contains(line.word()), "a word there is: " + line.word());
            Check.that(tempers.containsAll(line.tempers()), "tempers there are: " + line.tempers());
            Check.that(line.text().length() <= 96, "short enough to be read in a fight: " + line.text());
            Check.that(seen.add(line.text().toLowerCase(Locale.ROOT)), "said once: " + line.text());
            Check.that(line.text().replace("{player}", "").indexOf('{') < 0, "no other blank: " + line.text());
        }
    }

    private static String read(String file) throws Exception {
        return Files.readString(SRC.resolve(file));
    }

    private static void wired() throws Exception {
        for (String who : List.of("npc/Civilian.java", "npc/Child.java")) {
            String body = read(who);
            int bond = body.indexOf("Bonds.drives(this, level, now)");
            Check.that(bond > 0 && bond < body.indexOf("this.fear().drives(level, now)"), who + ": beside their player before anything a stranger does");
        }
        String fighter = read("npc/SeaFighter.java");
        Check.that(fighter.contains("Bonds.sailor(this, now)") && fighter.contains("Bonds.foe("), "a fighter warns its captain, and goes for what is after them");
        Check.that(read("server/Fear.java").contains("Bonds.heard(this.body, by)"), "a fright is asked first");
        Check.that(read("server/Minds.java").contains("Bonds.fights(fighter, foe, level, now)"), "a fight is noticed");
        String bonds = read("server/Bonds.java");
        Check.that(bonds.contains("by instanceof Civilian || by instanceof Child ||"), "nobody of a town is taken for an enemy");
        Check.that(bonds.contains("stage == Bond.Stage.AWAY && from != null"), "nobody runs from nothing");
        Check.that(bonds.contains("other.called |= other.player == care.player && other.bond.who() == Awe.Who.CHILD"), "a parent who goes calls the children along");
        Check.that(bonds.contains("care.stuck = now + STUCK"), "a place that cannot be reached is let be");
        int paths = bonds.split("m_26519_\\(|m_5624_\\(", -1).length - 1;
        int paid = bonds.split("take\\(MindBudget.Cost.PATH", -1).length - 1;
        Check.that(paths <= paid, "no way is searched unpaid: " + paths + ", " + paid + " paid");
        Check.that(bonds.contains("take(MindBudget.Cost.VOICE") && !bonds.contains("m_142582_("), "nor a word, nor a look");
        Check.that(read("server/HoldupServer.java").contains("m_269390_(event.getProjectile(), null), STONE)"), "a stone of theirs does not turn it on them");
    }
}
