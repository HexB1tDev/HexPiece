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

import com.hexhaki.piece.family.HomeShip;
import com.hexhaki.piece.family.ShipLife;
import com.hexhaki.piece.fleet.DeckNav;
import com.hexhaki.piece.fleet.ShipHomeProbe;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.npc.DeckBrush;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import com.hexhaki.piece.npc.ShipLines;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Life aboard: the day of those who live on a player's ship, where it leads on every ship of the fleet, and what they say. */
public final class ShipLifeTests {
    private ShipLifeTests() {
    }

    public static void main(String[] args) throws Exception {
        day();
        noticed();
        decks();
        lines();
        talk();
        oneHome();
        still();
        brush();
        guns();
        beds();
        Check.done("ShipLifeTests");
    }

    static void day() {
        for (int seed = -5000; seed < 5000; seed += 37) {
            Check.that(!ShipLife.night(6000L, seed, false) && !ShipLife.night(6000L, seed, true), "up at noon");
            Check.that(ShipLife.night(18000L, seed, false) && ShipLife.night(18000L, seed, true), "in bed at midnight");
            Check.that(ShipLife.night(13000L, seed, true) && !ShipLife.night(13000L, seed, false), "the children first");
            Set<ShipLife.Doing> did = EnumSet.noneOf(ShipLife.Doing.class);
            for (long spell = 0; spell < 200; spell++) {
                ShipLife.Doing d = ShipLife.doing(new ShipLife.Sea(6000L, false, false), spell, seed, false, true, true);
                Check.that(d != ShipLife.Doing.BED && d != ShipLife.Doing.BELOW, "a day on deck: " + d);
                did.add(d);
                Check.that(ShipLife.doing(new ShipLife.Sea(6000L, false, false), spell, seed, false, true, false) != ShipLife.Doing.SEAT, "no seat, no sitting");
            }
            Check.that(did.size() == 5, "a day of many things: " + did);
            int suns = 0;
            for (long spell = 0; spell < 300; spell++) {
                suns += ShipLife.suns(ShipLife.Doing.STROLL, spell, seed, false, true) ? 1 : 0;
                Check.that(!ShipLife.suns(ShipLife.Doing.STROLL, spell, seed, true, true), "a child plays on");
                Check.that(!ShipLife.suns(ShipLife.Doing.STROLL, spell, seed, false, false), "no sun, no towel");
                Check.that(!ShipLife.suns(ShipLife.Doing.BED, spell, seed, false, true) && !ShipLife.suns(ShipLife.Doing.BELOW, spell, seed, false, true),
                    "neither out of bed nor in a fight");
                Check.that(ShipLife.suns(ShipLife.Doing.STROLL, spell, seed, false, true) == ShipLife.suns(ShipLife.Doing.RAIL, spell - spell % 3, seed, false, true),
                    "a while in the sun is three spells long");
            }
            Check.that(suns > 50 && suns < 170, "often in the sun: " + suns + " of 300");
            Check.that(ShipLife.doing(new ShipLife.Sea(18000L, false, false), 3, seed, false, true, true) == ShipLife.Doing.BED, "to bed");
            Check.that(ShipLife.doing(new ShipLife.Sea(18000L, false, true), 3, seed, false, true, true) == ShipLife.Doing.BELOW, "a fight wakes them");
            Check.that(ShipLife.doing(new ShipLife.Sea(6000L, true, false), 3, seed, true, true, true) == ShipLife.Doing.BELOW, "out of the storm");
        }
        Check.that(ShipLife.spared(50.0F, 20.0F) == 19.0F && ShipLife.spared(3.0F, 20.0F) == 3.0F && ShipLife.spared(5.0F, 0.5F) == 0.0F, "never the last blow");
    }

    static void noticed() {
        ShipLife.Watch rest = new ShipLife.Watch(false, false, true, false, false, true);
        ShipLife.Watch off = new ShipLife.Watch(true, false, true, false, false, true);
        ShipLife.Watch out = new ShipLife.Watch(true, false, false, false, false, true);
        ShipLife.Watch hit = new ShipLife.Watch(true, false, false, false, true, true);
        Check.that(ShipLife.noticed(null, rest) == null && ShipLife.noticed(rest, rest) == null, "nothing new, nothing said");
        Check.that(ShipLife.noticed(rest, off) == ShipLife.Word.DEPART && ShipLife.noticed(off, out) == ShipLife.Word.OPENSEA
            && ShipLife.noticed(out, off) == ShipLife.Word.LAND, "off, out of sight of land, land again");
        Check.that(ShipLife.noticed(out, hit) == ShipLife.Word.BATTLE && ShipLife.noticed(hit, out) == ShipLife.Word.WON, "a fight, and after");
    }

    /** On every ship, fitted: from her helm a walk to her beds, a seat, her rail and below, near enough to use them. */
    static void decks() throws Exception {
        for (String id : ShipTypes.IDS) {
            ShipType bare = DeckTests.load(id);
            ShipType t = ShipTypes.fitted(bare, bare.slots.stream().map(ShipType.Slot::socket).toList());
            DeckNav nav = DeckNav.build(t);
            System.out.println(id + ": " + ShipHomeProbe.report(t, nav));
            String wrong = ShipHomeProbe.wrong(t, nav);
            Check.that(wrong == null, id + ": " + wrong);
        }
    }

    static void lines() throws IOException {
        ShipLines lines;
        try (var in = Files.newInputStream(Path.of("src/main/resources" + ShipLines.PATH))) {
            lines = ShipLines.read(in);
        }
        Set<String> words = new HashSet<>();
        for (ShipLife.Word w : ShipLife.Word.values()) {
            words.add(w.key());
        }
        Set<String> tempers = new HashSet<>();
        for (SeaTalk.Temper t : SeaTalk.Temper.values()) {
            tempers.add(t.name().toLowerCase(java.util.Locale.ROOT));
        }
        Set<String> seen = new HashSet<>();
        for (ShipLines.Line line : lines.lines()) {
            Check.that(List.of(ShipLines.WHO).contains(line.who()) && words.contains(line.word()) && tempers.containsAll(line.tempers()), "known: " + line);
            Check.that(seen.add(line.text()), "no line twice: " + line.text());
            Check.that(!line.text().replace("{player}", "").replace("{it}", "").replace("{where}", "").replace("{isle}", "").contains("{"), "nothing left unfilled: " + line.text());
            Check.that(!line.text().contains("{it}") || List.of("fish", "beast").contains(line.word()), "only what is seen has a name: " + line.text());
            Check.that(line.text().contains("{where}") == line.word().equals("hail"), "land called out, and nothing else, lies somewhere: " + line.text());
            Check.that(line.text().contains("{isle}") == List.of("known", "ours").contains(line.word()), "an island on the chart has its name: " + line.text());
        }
        for (String who : ShipLines.WHO) {
            for (ShipLife.Word w : ShipLife.Word.values()) {
                Check.that(!lines.find(who, w, "none").isEmpty(), who + " has a word for " + w + " in any temper");
            }
        }
        Check.that(lines.lines().size() >= 150, "many lines: " + lines.lines().size());
    }

    /** The deck brush through the whole of the scrubbing: both fists on the shaft, the bristles on the planks, the arms never through the body. */
    static void brush() {
        Check.that(ShipLines.it("Look, {it}!", "Octopus").equals("Look, an octopus!") && ShipLines.it("{it}", "Cod").equals("a cod"), "its article");
        double least = 99.0;
        double most = -99.0;
        for (double t = 0.0; t <= Gesture.SWEEP.ticks; t += 0.25) {
            float[][] p = GesturePose.pose(Gesture.SWEEP, (float) t);
            double[] right = {Math.toRadians(p[2][3]), Math.toRadians(p[2][4]), Math.toRadians(p[2][5])};
            double[][] lies = DeckBrush.lies(Gesture.SWEEP, t, right);
            Check.that(p[2][7] == 1.0F, "the right hand never lets go");
            for (double[] v : lies) {
                for (double c : v) {
                    Check.that(Double.isFinite(c), "somewhere: " + t);
                }
            }
            double lean = Math.toRadians(-p[0][3]);
            double foot = (lies[0][1] - 12.0) * Math.cos(lean) - lies[0][2] * Math.sin(lean) + 12.0;
            Check.that(foot < 24.01 && foot > 22.3, "over the planks at " + t + ": " + foot);
            if (DeckBrush.both(Gesture.SWEEP, t) >= 1.0) {
                Check.that(Math.abs(foot - 24.0) < 0.05, "on the planks at " + t + ": " + foot);
                double ahead = -((lies[0][1] - 12.0) * Math.sin(lean) + lies[0][2] * Math.cos(lean));
                least = Math.min(least, ahead);
                most = Math.max(most, ahead);
                Check.that(ahead > 4.5, "before the feet: " + ahead);
                Check.that(p[3][7] == 1.0F, "both hands at it");
                for (int side : new int[] {-1, 1}) {
                    double[] fist = DeckBrush.fist(side, Math.toRadians(p[side < 0 ? 2 : 3][3]), Math.toRadians(p[side < 0 ? 2 : 3][4]), 0.0);
                    double[] off = {fist[0] - lies[0][0], fist[1] - lies[0][1], fist[2] - lies[0][2]};
                    double along = off[0] * lies[1][0] + off[1] * lies[1][1] + off[2] * lies[1][2];
                    double away = Math.sqrt(Math.max(0.0, off[0] * off[0] + off[1] * off[1] + off[2] * off[2] - along * along));
                    Check.that(away < 0.05 && along > 8.0 && along < DeckBrush.LENGTH + 1.0, "the fist on the shaft at " + t + ": " + away + ", " + along);
                    Check.that(fist[2] < -3.2, "before the chest: " + fist[2]);
                }
            }
        }
        Check.that(most - least > 6.0, "a stroke worth the name: " + least + " to " + most);
        // one chain: taken up, carried, scrubbed with, carried, put away, each from the last one's pose, from the body's own and back to it
        double[][] chain = {{Gesture.TAKE.ordinal(), 0.0}, {Gesture.TAKE.ordinal(), Gesture.TAKE.ticks - 1.0E-3}, {Gesture.CARRY.ordinal(), 0.0},
            {Gesture.CARRY.ordinal(), 400.0}, {Gesture.SWEEP.ordinal(), 0.0}, {Gesture.SWEEP.ordinal(), Gesture.SWEEP.ticks - 1.0E-3},
            {Gesture.CARRY.ordinal(), 0.0}, {Gesture.STOW.ordinal(), 0.0}, {Gesture.STOW.ordinal(), Gesture.STOW.ticks - 1.0E-3}};
        for (int i = 0; i < chain.length; i++) {
            float[][] p = GesturePose.pose(Gesture.byOrdinal((int) chain[i][0]), (float) chain[i][1]);
            boolean rest = i == 0 || i == chain.length - 1;
            for (int part = 0; part < GesturePose.PARTS; part++) {
                double want = part == 2 && !rest ? 1.0 : 0.0;
                for (int c = 3; c < 6; c++) {
                    double shown = p[part][c] * p[part][7];
                    double held = want * (c == 3 ? -47.0 : c == 4 ? -12.0 : 0.0);
                    Check.that(Math.abs(shown - held) < 0.6, "from pose to pose, link " + i + ", part " + part + ": " + shown + " for " + held);
                }
            }
        }
        for (Gesture g : new Gesture[] {Gesture.TAKE, Gesture.CARRY, Gesture.SWEEP, Gesture.STOW}) {
            float[][] was = GesturePose.pose(g, 0.0F);
            for (float t = 1.0F; t < Math.min(g.ticks, 200); t++) {
                float[][] p = GesturePose.pose(g, t);
                for (int part = 0; part < GesturePose.PARTS; part++) {
                    for (int c = 3; c < 6; c++) {
                        Check.that(Math.abs(p[part][c] * p[part][7] - was[part][c] * was[part][7]) < 11.0F, g + ": no snap at " + t + ", part " + part);
                    }
                }
                was = p;
            }
        }
        Check.that(!DeckBrush.shown(Gesture.TAKE, 0.0) && DeckBrush.shown(Gesture.TAKE, 11.0) && DeckBrush.shown(Gesture.STOW, 0.0)
            && !DeckBrush.shown(Gesture.STOW, 11.0) && DeckBrush.shown(Gesture.SWEEP, 0.0), "seen in the hand, not at a hanging arm");
        float[][] carried = GesturePose.pose(Gesture.CARRY, 30.0F);
        Check.that(carried[4][7] == 0.0F && carried[5][7] == 0.0F && carried[3][7] == 0.0F && carried[2][7] == 1.0F, "carried in one hand, the legs walking");
        int[] faces = {0};
        DeckBrush.draw((xyz, argb) -> faces[0]++, DeckBrush.lies(Gesture.CARRY, 30.0, new double[] {-0.8, -0.2, 0.0}), 1.0);
        Check.that(faces[0] == 12 * 6, "a shaft, a block, five tufts: " + faces[0]);
    }

    /** Beds: which are a couple's, who goes to which, and when one only lies in them. */
    static void beds() throws Exception {
        com.hexhaki.piece.fleet.BedProbe.pairs();
        com.hexhaki.piece.fleet.BedProbe.chosen();
        com.hexhaki.piece.fleet.BedProbe.placed();
        for (long t = -24000L; t < 48000L; t += 10L) {
            long day = Math.floorMod(t, 24000L);
            Check.that(com.hexhaki.piece.family.Rest.byDay(t, false, false) == (day < 12542L || day >= 23460L), "clear weather at " + t);
            Check.that(!com.hexhaki.piece.family.Rest.byDay(t, true, true), "a thunderstorm is slept through");
            Check.that(!com.hexhaki.piece.family.Rest.byDay(t, true, false) || com.hexhaki.piece.family.Rest.byDay(t, false, false)
                || day >= 23460L, "rain only shortens the day");
        }
    }

    /** A player's own people at the guns: only with an enemy, only with balls, never in the player's place, never into their own. */
    static void guns() throws Exception {
        java.nio.file.Path src = java.nio.file.Path.of("src/main/java/com/hexhaki/piece/fleet");
        String guns = java.nio.file.Files.readString(src.resolve("HomeGuns.java"));
        Check.that(guns.contains("ship.natural || ship.owner == null") && guns.contains("instanceof Player") && guns.contains("!clear(ship, level, foe)")
            && guns.contains("balls || ship.gunLoad[g] > 0"), "their rules");
        String ship = java.nio.file.Files.readString(src.resolve("FleetShip.java"));
        Check.that(ship.contains("HomeGuns.tick(this, level)") && ship.contains("HomeGuns.work(this, level, g, hand, l, aim)")
            && ship.contains("this.leavePost(hand)"), "asked every tick, a player given the gun");
        Check.that(ship.contains("this.gunLoad[g] = Gunnery.afterShot(this.gunLoad[g], firing, false)"), "a ball spent a barrel");
    }

    /** One standing still aboard keeps still: its head turned by one mind at a time, no walk against what holds it up, nobody in another's spot. */
    static void still() throws Exception {
        java.nio.file.Path src = java.nio.file.Path.of("src/main/java/com/hexhaki/piece/fleet");
        String home = java.nio.file.Files.readString(src.resolve("DeckHome.java"));
        Check.that(home.contains("m_186069_()") && home.split("m_24946_\\(|m_24950_\\(", -1).length == 2, "the ship turns a head only through look(), when it looks at nothing");
        Check.that(home.contains("st.navStuck >= HELD_UP") && home.contains("taken(ship, mob, nav, this.goal)"), "held up, it gives up; a spot is one person's");
        Check.that(java.nio.file.Files.readString(src.resolve("FleetShip.java")).contains("navStuck"), "the walk counts what holds it up");
    }

    static void talk() {
        for (int home = 0; home < 4; home++) {
            SeaTalk.Context c = new SeaTalk.Context(SeaTalk.Speaker.CIVILIAN, SeaTalk.Temper.KIND, 0, true, "Mira", 7, SeaTalk.Trade.FARMER,
                Faction.PIRATE, 60, false, false, false, true, 0, false, false, true, SeaTalk.Family.NONE, Standing.NONE, home);
            List<SeaTalk.Choice> offered = SeaTalk.choices(c);
            Check.that(offered.contains(SeaTalk.Choice.ABOARD) == (home == 1) && offered.contains(SeaTalk.Choice.ASHORE) == (home >= 2), "asked aboard, or ashore");
            Check.that(offered.contains(SeaTalk.Choice.NEW_SHIP) == (home == 3), "asked to change ships where there is another");
            Check.that(home < 2 || !offered.contains(SeaTalk.Choice.ROB) && !offered.contains(SeaTalk.Choice.INSULT), "no robbing one's own");
            Check.that(SeaTalk.answer(c, SeaTalk.Choice.ABOARD).effect() == (home == 1 ? SeaTalk.Effect.MOVE_IN : SeaTalk.Effect.NONE), "only when asked");
            Check.that(SeaTalk.answer(c, SeaTalk.Choice.ASHORE).effect() == (home >= 2 ? SeaTalk.Effect.MOVE_OUT : SeaTalk.Effect.NONE), "only from aboard");
            Check.that(SeaTalk.answer(c, SeaTalk.Choice.NEW_SHIP).effect() == (home == 3 ? SeaTalk.Effect.MOVE_SHIP : SeaTalk.Effect.NONE), "only to another ship");
        }
    }

    /**
     * A captain with two ships has one home: a crossing back and forth is what each of the two calling its own aboard came to. The ship written
     * down stays home whichever ship is nearer, stood on or looked at first; only her loss or the captain's word makes it the other.
     */
    static void oneHome() {
        java.util.UUID a = new java.util.UUID(1L, 1L);
        java.util.UUID b = new java.util.UUID(2L, 2L);
        java.util.UUID written = null;
        java.util.UUID aboard = null;
        int crossings = 0;
        java.util.Random random = new java.util.Random(11L);
        for (int second = 0; second < 600; second++) {
            if (second == 400) {
                written = b; // the captain says so
            }
            List<HomeShip.Ship> afloat = new java.util.ArrayList<>(List.of(new HomeShip.Ship(a, second % 7 < 3, random.nextDouble() * 90.0, second),
                new HomeShip.Ship(b, second % 7 > 4, random.nextDouble() * 90.0, second + 1)));
            if (second % 2 == 1) {
                java.util.Collections.reverse(afloat);
            }
            for (HomeShip.Ship ship : afloat) { // each of them looks after her own, as server/ShipFamily.tick does
                written = HomeShip.of(written, afloat);
                if (ship.id().equals(written) && !ship.id().equals(aboard)) {
                    aboard = ship.id();
                    crossings++;
                }
            }
        }
        Check.that(crossings == 2 && b.equals(aboard), "ten minutes beside two ships, moved once by the captain's word: aboard twice in all, " + crossings);
        Check.that(b.equals(HomeShip.of(a, List.of(new HomeShip.Ship(b, false, Double.MAX_VALUE, 5L)))), "her home lost: the other is");
        Check.that(HomeShip.of(a, List.of()) == null, "no ship afloat: no home");
        java.util.UUID c = new java.util.UUID(3L, 3L);
        List<HomeShip.Ship> three = List.of(new HomeShip.Ship(a, false, 10.0, 9L), new HomeShip.Ship(b, false, Double.MAX_VALUE, 99L), new HomeShip.Ship(c, true, 60.0, 1L));
        Check.that(c.equals(HomeShip.of(null, three)), "none written down yet: the one stood on");
        Check.that(a.equals(HomeShip.of(null, three.subList(0, 2))), "else the nearest");
    }
}
