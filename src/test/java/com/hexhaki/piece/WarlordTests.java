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

import com.hexhaki.piece.client.npc.StylePoser;
import com.hexhaki.piece.haki.ConquerorClashRules;
import com.hexhaki.piece.haki.ConquerorStun;
import com.hexhaki.piece.haki.ConquerorWill;
import com.hexhaki.piece.npc.Warlord;
import com.hexhaki.piece.npc.WarlordArt;
import com.hexhaki.piece.npc.WarlordRules;
import com.hexhaki.piece.npc.WarlordRules.Act;
import com.hexhaki.piece.npc.WarlordRules.Blow;
import com.hexhaki.piece.npc.WarlordRules.Hit;
import com.hexhaki.piece.npc.WarlordRules.Stroke;
import com.hexhaki.piece.npc.WarlordRules.Who;
import com.hexhaki.piece.npc.WarlordShow;
import com.hexhaki.piece.npc.WarlordWill;
import com.hexhaki.piece.sword.BladePaths;
import com.hexhaki.piece.treasure.TreasureBlades;
import com.hexhaki.piece.world.Islands;
import com.hexhaki.piece.world.Seas;
import com.hexhaki.piece.world.Strongholds;
import com.hexhaki.piece.world.Strongholds.Keep;
import com.hexhaki.piece.world.Strongholds.Site;
import com.hexhaki.piece.world.VillageGround;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** The warlords: where their strongholds stand, how they fight, what they guard. */
public final class WarlordTests {
    private static final Path DATA = Path.of("src/main/resources/data/hexhaki");

    public static void main(String[] args) throws Exception {
        places();
        fights();
        choices();
        wills();
        clashes();
        shows();
        effects();
        world();
        Check.done("WarlordTests");
    }

    /** One of each to a world, on an island of its own, in its own sea, never beside another's course. */
    static void places() throws Exception {
        int turned = 0;
        for (long seed = 1; seed <= 60; seed++) {
            long s = seed * 7_919L - 200_000L;
            Map<Keep, Site> all = Strongholds.of(s);
            Check.that(all.size() == Keep.values().length, "every stronghold finds an island in world " + s + ": " + all.keySet());
            Set<Long> islands = new HashSet<>();
            for (Site site : all.values()) {
                double far = Math.hypot(site.x(), site.z());
                Check.that(far > site.keep().least - 900 && far < site.keep().most + 900, site.keep() + " stands in its range: " + far);
                Seas.Sea home = site.keep() == Keep.DOJO ? Seas.Sea.EAST_BLUE : site.keep() == Keep.BASTION ? Seas.Sea.GRAND_LINE : Seas.Sea.NEW_WORLD;
                Check.that(Seas.sea(Seas.far(site.x(), site.z(), s)) == home && Seas.at(site.x(), site.z()) == home && far < Seas.FARTHEST + 900,
                    site.keep() + " stands in " + home + ": " + far);
                Check.that(Strongholds.at(site.keep(), site.chunkX(), site.chunkZ(), site.i(), site.j(), s).equals(site), "kept as four numbers");
                Check.that(islands.add(Islands.of(site.i(), site.j())), "no two on one island");
                Check.that(VillageGround.chosen(site.x(), site.z(), s) == null, "no village on a warlord's island");
                Check.that(Strongholds.on(site.x(), site.z(), s) == site, "its island knows it");
                Check.that(!Strongholds.refused(site.keep().structure(), site.chunkX(), site.chunkZ(), s)
                    && Strongholds.refused(site.keep().structure(), site.chunkX() + 1, site.chunkZ(), s)
                    && !Strongholds.refused("hexhaki:sea_village", site.chunkX(), site.chunkZ(), s), "it starts there and nowhere else");
                Check.that(Math.abs(site.x() - site.chunkX() * 16) < 31 && Math.abs(site.z() - site.chunkZ() * 16) < 31, "its middle is by its start");
                turned |= 1 << site.turn();
            }
            for (Keep keep : Keep.values()) {
                Check.that(keep.ordinal() == 0 || keep.least > Keep.values()[keep.ordinal() - 1].least && keep.most > Keep.values()[keep.ordinal() - 1].most,
                    keep + " lies farther out than the one before");
            }
        }
        Check.that(turned == 15, "turned all four ways");
        // the older worlds: what was found there stays, the others move in, and never onto land that is already made
        double[][] first = {{4_500, 9_000}, {11_000, 18_000}, {18_000, 24_000}, {26_000, 30_000}, {29_000, 34_000}};
        double[][] grown = {{4_500, 9_000}, {31_000, 35_500}, {34_500, 39_000}, {41_000, 45_000}, {44_000, 49_000}};
        double[][] close = {{3_000, 6_500}, {5_000, 8_500}, {7_000, 10_500}, {9_000, 12_500}, {11_500, 15_500}};
        for (long s : new long[] {5L, 77L, -190_000L}) {
            Map<Keep, Site> now = Strongholds.of(s);
            Map<Keep, Site> then = Strongholds.then(s, Strongholds.FIRST, Set.of());
            Map<Keep, Site> later = Strongholds.then(s, Strongholds.GROWN, Set.of(Keep.ONI));
            for (Keep keep : Keep.values()) {
                double far = Math.hypot(then.get(keep).x(), then.get(keep).z());
                Check.that(far > first[keep.ordinal()][0] - 900 && far < first[keep.ordinal()][1] + 900, keep + " as it was at first: " + far);
                double out = Math.hypot(later.get(keep).x(), later.get(keep).z());
                double[] range = (keep == Keep.ONI ? first : grown)[keep.ordinal()];
                Check.that(out > range[0] - 900 && out < range[1] + 900, keep + " as it was once the sea had grown: " + out);
            }
            Check.that(later.get(Keep.ONI).equals(then.get(Keep.ONI)), "found before it grew, it had stayed");
            Set<Long> barred = Set.of(Islands.of(now.get(Keep.HALL).i(), now.get(Keep.HALL).j()), Islands.of(now.get(Keep.GOTHIC).i(), now.get(Keep.GOTHIC).j()));
            Map<Keep, Site> near = Strongholds.then(s, Strongholds.CLOSE, Map.of(), Set.of());
            for (Keep keep : Keep.values()) {
                double far = Math.hypot(near.get(keep).x(), near.get(keep).z());
                Check.that(far > close[keep.ordinal()][0] - 900 && far < close[keep.ordinal()][1] + 900, keep + " as it was with all five in the East Blue: " + far);
                Check.that(Strongholds.stays(now.get(keep)) && Strongholds.stays(near.get(Keep.DOJO)) && !Strongholds.stays(near.get(Keep.HALL))
                    && !Strongholds.stays(near.get(Keep.GOTHIC)) && Strongholds.stays(later.get(Keep.HALL)), "who stays where he was found: in his own sea alone");
            }
            Check.that(Strongholds.then(s, Strongholds.CLOSE, Map.of(Keep.ONI, later.get(Keep.ONI)), Set.of()).get(Keep.ONI).equals(later.get(Keep.ONI)),
                "what had been found before that was where it was found");
            behind(s, now, near);
            Strongholds.settle(s, Map.of(Keep.BASTION, later.get(Keep.BASTION)), Map.of(), barred);
            Map<Keep, Site> mixed = Strongholds.of(s);
            Set<Long> islands = new HashSet<>();
            for (Keep keep : Keep.values()) {
                Site site = mixed.get(keep);
                Check.that(site != null && islands.add(Islands.of(site.i(), site.j())), "each on an island of its own");
                Check.that(keep == Keep.BASTION ? site.equals(later.get(keep)) : !barred.contains(Islands.of(site.i(), site.j())),
                    keep + " found, it stays; else it stands on new land");
            }
            Check.that(mixed.get(Keep.DOJO).equals(now.get(Keep.DOJO)), "nothing in its way, it stands where it would");
            Strongholds.settle(s, Map.of(), Map.of(), Set.of());
            Check.that(Strongholds.of(s).equals(now), "a new world of the same seed has them all where they belong");
        }
        older();
        String keeper = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/WarlordServer.java"));
        Check.that(keeper.contains("LevelEvent.Load event") && keeper.contains(".settle(level.m_7328_(),"), "told as the world opens");
        String set = Files.readString(DATA.resolve("worldgen/structure_set/strongholds.json"));
        Check.that(set.contains("\"spacing\": " + Strongholds.SPACING) && set.contains("\"separation\": " + Strongholds.SEPARATION)
            && set.contains("\"salt\": " + Strongholds.SALT), "the structure set's spread is the one worked out here");
        for (Keep keep : Keep.values()) {
            Check.that(set.contains(keep.structure()) && Files.exists(DATA.resolve("structures/stronghold/" + keep.key + ".nbt"))
                && Files.exists(DATA.resolve("worldgen/structure/stronghold_" + keep.key + ".json")), keep + " is in the world");
        }
        String tool = Files.readString(Path.of("tools/strongholds.py"));
        Check.that(tool.contains("MID = " + Strongholds.MIDDLE) && tool.contains("SIZE = " + Strongholds.SIZE), "the size the tool builds them to");
    }

    /** Left behind: the walls stay, no lord's, on an island that is still theirs alone; the lord has a new hall in his own sea. */
    private static void behind(long s, Map<Keep, Site> now, Map<Keep, Site> near) {
        Site old = near.get(Keep.HALL);
        Strongholds.settle(s, Map.of(Keep.DOJO, near.get(Keep.DOJO)), Map.of(Keep.HALL, old, Keep.GOTHIC, near.get(Keep.GOTHIC)), Set.of());
        Map<Keep, Site> all = Strongholds.of(s);
        Check.that(all.size() == 5 && all.get(Keep.HALL).equals(now.get(Keep.HALL)) && all.get(Keep.DOJO).equals(near.get(Keep.DOJO)), "each lord in one hall, his new one");
        Check.that(Strongholds.left(s).size() == 2 && Strongholds.left(s).get(Keep.HALL).equals(old), "the old ones known");
        Check.that(Strongholds.on(old.x(), old.z(), s) == Strongholds.left(s).get(Keep.HALL) && Strongholds.held(old.i(), old.j(), s)
            && VillageGround.chosen(old.x(), old.z(), s) == null, "no town, no ruin and no other hall is set on the walls left behind");
        for (Site site : all.values()) {
            Check.that(site.i() != old.i() || site.j() != old.j(), "nor another lord");
        }
        Check.that(!Strongholds.refused(old.keep().structure(), old.chunkX(), old.chunkZ(), s)
            && !Strongholds.refused(old.keep().structure(), all.get(Keep.HALL).chunkX(), all.get(Keep.HALL).chunkZ(), s)
            && Strongholds.refused(old.keep().structure(), old.chunkX() + 1, old.chunkZ(), s), "both halls are built, and no third");
        Strongholds.settle(s, Map.of(), Map.of(), Set.of());
        Check.that(Strongholds.left(s).isEmpty() && Strongholds.of(s).equals(now), "a new world has none left behind");
    }

    /** Which chunks a world's region files hold, read from their tables. */
    static void older() throws Exception {
        Path folder = Files.createTempDirectory("regions");
        com.hexhaki.piece.world.OlderLand none = new com.hexhaki.piece.world.OlderLand(folder.resolve("nowhere"));
        Check.that(!none.made(0, 0) && !none.about(0.0, 0.0, 200.0), "a new world has none");
        byte[] table = new byte[8192];
        table[((-3 & 31) + (40 & 31) * 32) * 4 + 2] = 2; // the chunk (-3, 40), in the region (-1, 1)
        Files.write(folder.resolve("r.-1.1.mca"), table);
        Files.write(folder.resolve("r.0.1.mca"), new byte[100]); // cut short: it holds nothing
        com.hexhaki.piece.world.OlderLand land = new com.hexhaki.piece.world.OlderLand(folder);
        Check.that(land.made(-3, 40) && !land.made(-4, 40) && !land.made(-3, 41) && !land.made(3, 40) && !land.made(29, 8), "the one chunk made");
        Check.that(land.about(-40.0, 648.0, 1.0) && land.about(40.0, 700.0, 100.0) && !land.about(150.0, 648.0, 96.0), "and what lies about it");
        for (String name : new String[] {"r.-1.1.mca", "r.0.1.mca"}) {
            Files.delete(folder.resolve(name));
        }
        Files.delete(folder);
    }

    /** Every act is made of clips there are, its blows inside its strokes, a heavy one seen coming, and the second part opens with his Haki. */
    static void fights() {
        for (Who who : Who.values()) {
            Check.that(Who.of(who.key) == who && who.commander() == Who.commanders().contains(who) && who.commander() != Who.lords().contains(who),
                who + " is a warlord or a siege's commander");
            Check.that(who.commander() ? who.keep == null && who.blade == null : who.keep.ordinal() == who.ordinal() && Who.guards(who.blade) == who,
                who + (who.commander() ? " comes to a siege, bare-handed" : " in a stronghold with a blade"));
            Check.that(who.acts().size() >= 6, who + " has a fight of his own");
            for (int i = 0; i < who.acts().size(); i++) {
                Act act = who.acts().get(i);
                String name = who + "'s act " + i;
                double before = 0.0;
                boolean haki = false;
                for (Stroke s : act.strokes()) {
                    Check.that(s.to() > s.from() && s.from() >= 0.0 && s.speed() > 0.0, name + ": a stroke runs forward");
                    float[][] pose = StylePoser.warlord(s.clip(), s.to());
                    Check.that(pose[2][StylePoser.WEIGHT] > 0.9F, name + ": " + s.clip() + " is made for him");
                    for (Blow b : s.blows()) {
                        Check.that(b.at() >= s.from() && b.to() <= s.to() && b.at() <= b.to(), name + ": a blow of " + s.clip() + " falls in it");
                        if (b.hit() == Hit.BLADE || b.hit() == Hit.SLAM) {
                            Check.that(BladePaths.of(s.clip()) != null || who.keep == Keep.HALL || who.commander(), name + ": where the blade of " + s.clip() + " goes is known");
                        }
                        if (b.hit() == Hit.BLADE && BladePaths.of(s.clip()) != null) {
                            crossing(name, s.clip(), b);
                        }
                        double seen = before + s.when(b.at());
                        if (b.power() >= 1.6 && b.hit() != Hit.METEORS && !act.answer()) { // (a meteor falls long after it is called)
                            Check.that(seen >= 6.0, name + ": a heavy blow is seen coming (" + seen + " ticks)");
                        }
                        haki |= b.hit() == Hit.HAKI;
                    }
                    before += s.ticks();
                }
                Check.near(before, act.ticks(), 1e-6, name + ": as long as its strokes");
                Check.that(act.ticks() >= 10.0 && act.ticks() <= 120.0, name + ": neither a flicker nor an age (" + act.ticks() + ")");
                Check.that(haki == (act.answer() && act.phase() == 2), name + ": his Haki breaks out as the second part opens");
            }
            Check.that(who.turning() >= 0 && who.acts().get(who.turning()).phase() == 2 && who.acts().get(who.turning()).answer(), who + ": a second part");
            boolean guards = who.acts().stream().anyMatch(a -> a.strokes().stream().anyMatch(s -> s.blows().stream().anyMatch(b -> b.hit() == Hit.GUARD)));
            Check.that(guards == who.answer() >= 0, who + ": a guard has its answer");
        }
        Check.that(Who.lords().size() == Keep.values().length && Who.commanders().size() == 3, "five thrones and three who come to a siege");
        for (int i = 1; i < Who.lords().size(); i++) {
            Who weaker = Who.lords().get(i - 1);
            Who who = Who.lords().get(i);
            Check.that(who.health > weaker.health && who.hexes > weaker.hexes && who.worth > weaker.worth && WarlordWill.mastery(who) > WarlordWill.mastery(weaker),
                who + " is more than " + weaker);
        }
    }

    /**
     * A cut strikes while its blade crosses before him: of the clip's whole swing, the stretch in which the tip goes fastest with the
     * blade ahead of him lies in the blow's ticks, read on the clip's own clock (a slowed cut's path is the move's, not the clip's).
     */
    static void crossing(String name, String clip, Blow b) {
        float[] path = BladePaths.of(clip);
        int pace = com.hexhaki.piece.sword.SwordAnims.pace(clip);
        double most = 0.0;
        double at = -1.0;
        for (int k = 1; k < path.length / 6; k++) {
            if (path[k * 6 + 5] > 1.0F || path[k * 6 - 1] > 1.0F) {
                double gone = Math.hypot(path[k * 6 + 3] - path[k * 6 - 3], Math.hypot(path[k * 6 + 4] - path[k * 6 - 2], path[k * 6 + 5] - path[k * 6 - 1]));
                if (gone > most) {
                    most = gone;
                    at = (k - 0.5) / 2.0 * pace;
                }
            }
        }
        Check.that(at >= b.at() - 0.5 * pace && at <= b.to() + 0.5 * pace,
            name + ": " + clip + " strikes as its blade crosses (at " + at + ", struck from " + b.at() + " to " + b.to() + ")");
    }

    /** Whatever his foe's distance, there is something to do, never an answer unasked, never the same twice when there is another. */
    static void choices() {
        Random random = new Random(41);
        for (Who who : Who.values()) {
            boolean[] ready = new boolean[who.acts().size()];
            Arrays.fill(ready, true);
            Set<Integer> done = new HashSet<>();
            for (int phase = 1; phase <= 2; phase++) {
                int last = -1;
                for (int i = 0; i < 4000; i++) {
                    double far = random.nextDouble() * 18.0;
                    int act = WarlordRules.choose(who, far, phase, ready, last, random::nextDouble);
                    if (act < 0) {
                        Check.that(far > 4.0, who + " has something for a foe " + far + " blocks off");
                        continue;
                    }
                    Act a = who.acts().get(act);
                    Check.that(!a.answer() && a.phase() <= phase && far >= a.least() && far <= a.most(), who + " chooses what is open to him");
                    done.add(act);
                    last = act;
                }
            }
            for (int i = 0; i < ready.length; i++) {
                Check.that(done.contains(i) != who.acts().get(i).answer(), who + "'s act " + i + " comes in a fight");
            }
            Arrays.fill(ready, false);
            Check.that(WarlordRules.choose(who, 3.0, 2, ready, -1, random::nextDouble) == -1, "nothing rested, nothing done");
        }
    }

    /** Each has a Conqueror's Haki out of the colours there are, no two the same, and words of his own in a clash. */
    static void wills() {
        Set<Object> colours = new HashSet<>();
        Set<String> said = new HashSet<>();
        for (ConquerorWill will : ConquerorWill.CHOSEN) {
            said.addAll(List.of(will.lines));
        }
        for (Who who : Who.values()) {
            ConquerorWill will = WarlordWill.will(who);
            Check.that(!will.chosen() && will.haki != null && will.ryou != null, who + ": a will no player is given");
            Check.that(Arrays.stream(ConquerorWill.CHOSEN).anyMatch(w -> w.haki == will.haki), who + ": a colour of the pool");
            Check.that(who.commander() || colours.add(will.haki) && colours.add(will.ryou), who + ": a colour of his own");
            Check.that(will.lines.length >= 4, who + ": lines enough");
            for (String line : will.lines) {
                Check.that(line.length() <= 34 && said.add(line), who + ": a line that fits the card and is his alone: " + line);
            }
            for (String[] lines : new String[][] {WarlordRules.hello(who), WarlordRules.won(who), {WarlordRules.fell(who)}, WarlordWill.answers(who),
                {WarlordWill.broken(who)}}) {
                for (String line : lines) {
                    Check.that(com.hexhaki.piece.ui.SpeechBubble.wrap(line).size() <= 3, "a bubble holds it: " + line);
                }
            }
            String all = (who + who.label + who.title + String.join(" ", will.lines)).toLowerCase(java.util.Locale.ROOT);
            for (String name : new String[] {"mihawk", "shanks", "kaido", "linlin", "teach", "roger", "whitebeard", "garp", "akainu", "fujitora", "issho", "crocodile", "doflamingo",
                "hancock", "moria", "perona", "buggy", "oden", "zoro", "law ", "king of"}) {
                Check.that(!all.contains(name), who + " is no one from the source material");
            }
            for (int state : new int[] {Warlord.CHARGING, Warlord.CLASHING, Warlord.PROUD, Warlord.BROKEN}) {
                Check.that(StylePoser.warlord(WarlordWill.clip(who, state), 40.0)[2][StylePoser.WEIGHT] > 0.9F, who + " has a stance for " + state);
            }
            // his fist against a player's: every beat of it his own clip, his weapon put away, and no arm that jumps from one into the next
            int[] beats = {Warlord.FISTED, Warlord.RUSHING, Warlord.SWINGING, Warlord.PRESSING};
            double[] lasts = {com.hexhaki.piece.fist.MeetRules.GATHER, 13.0, com.hexhaki.piece.fist.MeetRules.SWING};
            for (int i = 0; i < beats.length; i++) {
                Check.that(WarlordWill.fist(beats[i]) && !WarlordShow.of(who, beats[i], 5.0).drawn(), who + ": no weapon in the fist that punches");
                float[][] now = StylePoser.warlord(WarlordWill.clip(who, beats[i]), 0.0);
                Check.that(now[2][StylePoser.WEIGHT] > 0.9F && now[4][StylePoser.WEIGHT] < 0.1F == (i < 3), who + ": his own arm, and his legs his own until the fists hold");
                if (i > 0) {
                    float[][] was = StylePoser.warlord(WarlordWill.clip(who, beats[i - 1]), lasts[i - 1]);
                    Check.that(Math.abs(was[2][3] - now[2][3]) < 25.0F && Math.abs(was[0][4] - now[0][4]) < 25.0F, who + ": beat " + i + " takes up where the last one ends");
                }
            }
            Check.that(!WarlordWill.fist(Warlord.FALLING) && !WarlordWill.fist(Warlord.CLASHING) && !WarlordWill.fist(0), "nothing else is a fist against a fist");
        }
    }

    /** A clash with each is won by someone with his mastery who presses hard, and not by one who hardly presses. */
    static void clashes() {
        for (Who who : Who.values()) {
            int m = WarlordWill.mastery(who);
            Check.that(clash(who, m, 0.45) > 0, who + ": nine presses a second beat him at his own mastery");
            Check.that(clash(who, m, 0.2) < 0, who + ": four do not");
            Check.that(clash(who, 1000, 0.3) > 0, who + ": a master beats him at six");
            Check.that(clash(who, m, 0.45) <= clash(who, 1000, 0.45), who + ": more mastery never hurts");
            Check.that(WarlordWill.charge(who, 0) == 0 && WarlordWill.charge(who, 400) == 100, who + ": his charge fills");
        }
        Check.that(clash(Who.VALERIA, 100, 0.6) < 0 && clash(Who.SOJIN, 100, 0.6) > 0, "a beginner's will beats the first of them, never the last");
        Check.that(WarlordWill.rate(-1.0) > WarlordWill.rate(0.0) && WarlordWill.rate(0.0) > WarlordWill.rate(1.0), "he presses harder when losing");
        // the one he beats is up again before he moves; the one who beats him has time to come and make use of it
        Check.that(ConquerorClashRules.PLOUGH_MOST + ConquerorClashRules.loserStun(true) < WarlordWill.PROUD, "no one is cut down where they lie");
        Check.that(ConquerorClashRules.loserStun() > ConquerorStun.HOLD_MAX && WarlordWill.BROKEN >= 100 && WarlordWill.OPEN > 1.0, "his broken will is worth winning");
    }

    /** A player of {@code mastery} (A) pressing {@code rate} times a tick against {@code who} (B), as the server steps it: 1 the player wins. */
    static int clash(Who who, int mastery, double rate) {
        double v = 0.0;
        double[] mine = {0.0};
        double[] his = {0.0};
        for (int t = 0; t < ConquerorClashRules.GAME_MOST; t++) {
            v = ConquerorClashRules.step(v, WarlordWill.taps(mine, rate), WarlordWill.taps(his, WarlordWill.rate(-v)), mastery, WarlordWill.mastery(who));
            boolean over = t == ConquerorClashRules.GAME_MOST - 1;
            int won = ConquerorClashRules.winner(v, over);
            if (won != 0 || over) {
                return won;
            }
        }
        return 0;
    }

    /** What he is seen to do: at his ease, drawing as he rises, behind his weapon, every act in its clip, the blade's light only as it cuts. */
    static void shows() {
        for (Who who : Who.values()) {
            if (who.commander()) {
                comes(who);
                continue;
            }
            boolean always = WarlordShow.carried(who.blade);
            Check.that(WarlordShow.of(who, Warlord.CALM, 40.0).drawn() == always, who + " at his ease");
            Check.that(WarlordShow.of(who, Warlord.RISING, 2.0).drawn() == always && WarlordShow.of(who, Warlord.RISING, WarlordRules.INTRO - 1.0).drawn()
                && who.guard.equals(WarlordShow.of(who, Warlord.RISING, WarlordRules.INTRO - 1.0).clip()), who + " draws before the fight");
            Check.that(who.guard.equals(WarlordShow.of(who, Warlord.STANDING, 5.0).clip()), who + " stands behind his weapon");
            for (int i = 0; i < who.acts().size(); i++) {
                Act act = who.acts().get(i);
                int cut = 0;
                double last = -1.0;
                String clip = null;
                for (double t = 0.0; t <= act.ticks() + 4.0; t += 0.25) {
                    WarlordShow show = WarlordShow.of(who, i, t);
                    Check.that(show.drawn() && show.clip() != null, who + "'s act " + i + " is seen");
                    Check.that(!show.clip().equals(clip) || show.tick() >= last || act.strokes().size() > 1, "a clip never runs back");
                    clip = show.clip();
                    last = show.tick();
                    cut += WarlordShow.cutting(who, i, t) ? 1 : 0;
                }
                boolean swings = act.strokes().stream().anyMatch(s -> s.blows().stream().anyMatch(b -> b.hit() == Hit.BLADE || b.hit() == Hit.SLASH || b.hit() == Hit.SLAM));
                Check.that(cut > 0 || !swings, who + "'s act " + i + " leaves its light");
                Check.that(cut * 0.25 < act.ticks(), who + "'s act " + i + " leaves it only as it cuts");
            }
            Check.that(!WarlordShow.cutting(who, Warlord.STANDING, 3.0), "none as he stands");
        }
        float[][] a = StylePoser.warlord("warlord_charge", 4.0);
        float[][] b = StylePoser.warlord("sword_guard", 4.0);
        Check.near(WarlordShow.mix(a, b, 0.0F)[2][3], a[2][3], 1e-3, "one pose at the start of a blend");
        double turn = Math.IEEEremainder(WarlordShow.mix(a, b, 1.0F)[2][3] - b[2][3], 360.0);
        Check.near(turn, 0.0, 1e-3, "the other at its end");
    }

    /** A siege's commander: down from the sky, up from his knee, behind his fists, and no blade's light in anything he does. */
    static void comes(Who who) {
        Check.that("warlord_fall".equals(WarlordShow.of(who, Warlord.FALLING, 5.0).clip()), who + " falls from the sky");
        Check.that("warlord_lands".equals(WarlordShow.of(who, Warlord.RISING, 4.0).clip()), who + " comes down on his fist");
        Check.that(who.guard.equals(WarlordShow.of(who, Warlord.STANDING, 5.0).clip()), who + " stands behind his fists");
        for (int i = 0; i < who.acts().size(); i++) {
            for (double t = 0.0; t <= who.acts().get(i).ticks() + 4.0; t += 0.5) {
                Check.that(WarlordShow.of(who, i, t).clip() != null, who + "'s act " + i + " is seen");
                Check.that(!WarlordShow.cutting(who, i, t), who + " has no blade to cut with");
            }
            for (Stroke s : who.acts().get(i).strokes()) {
                for (Blow b : s.blows()) {
                    Check.that(b.hit() != Hit.BLADE && b.hit() != Hit.SLASH, who + "'s act " + i + " is one of fists");
                }
            }
        }
    }

    /** Their effects: every point finite, no more shapes than a frame can take, gone when they are over. */
    static void effects() {
        int[] n = {0};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            n[0]++;
            for (double v : xyz) {
                if (!(Math.abs(v) < 1.0E4)) {
                    throw new IllegalStateException("a warlord's effect goes astray: " + v);
                }
            }
        };
        int glow = Who.RASHOMARU.glow;
        for (double t = 0.0; t <= 60.0; t += 0.5) {
            int[] most = {4000, 900, 1200, 1500, 1200};
            for (int kind = 0; kind < 5; kind++) {
                n[0] = 0;
                switch (kind) {
                    case 0 -> WarlordArt.slam(sink, 3, -1.5, 9, 9.0, glow, t, 7);
                    case 1 -> WarlordArt.whirl(sink, 3, -1.5, 9, 8.0, glow, t / 6.0, t - 6.0, 0.4, 7);
                    case 2 -> WarlordArt.gust(sink, 3, -1.5, 9, 0.6, 0.0, 0.8, 20.0, glow, t, 7);
                    case 3 -> WarlordArt.press(sink, 3, -1.5, 9, 7.5, glow, t, 40.0, 7);
                    default -> WarlordArt.meteor(sink, 3, -1.5, 9, 12, 46, 18, 4.2, glow, WarlordArt.FALLS - t, 7);
                }
                Check.that(n[0] <= most[kind], "effect " + kind + " at " + t + ": " + n[0] + " shapes");
                double over = new double[] {WarlordArt.SLAM_LIFE, 6.0 + WarlordArt.WHIRL_AFTER, WarlordArt.GUST_LIFE, 40.0 + WarlordArt.PRESS_AFTER, WarlordArt.FALLS}[kind];
                Check.that(t > over ? n[0] == 0 : n[0] > 0 || t < 1.0 || t > over - 2.0, "effect " + kind + " is seen as long as it lasts (" + t + ")");
            }
        }
    }

    /** Their blades are theirs alone, their pictures there, their quests and their marks on the map. */
    static void world() throws Exception {
        Path pictures = Path.of("src/main/resources/assets/hexhaki/textures/piece/npc");
        String build = Files.readString(Path.of("build.py"));
        for (Who who : Who.values()) {
            Check.that(who.commander() || !TreasureBlades.found(who.blade) && TreasureBlades.where(who.blade).contains(who.label),
                who.blade + " is won from " + who.label);
            for (String kind : new String[] {"", "_closed", "_gear"}) {
                java.awt.image.BufferedImage picture = javax.imageio.ImageIO.read(pictures.resolve("warlord_" + who.key + kind + ".png").toFile());
                Check.that(picture.getWidth() == (kind.equals("_gear") ? 256 : 128) && picture.getHeight() == picture.getWidth(), who + ": his " + kind + " picture");
            }
            Check.that(who.commander() == (com.hexhaki.piece.quest.QuestBook.get("lt_warlord_" + who.key) == null), who + ": a quest to beat a warlord");
        }
        Check.that(build.contains("check_red_hair()"), "the build refuses the Emperor who was removed");
        List<com.hexhaki.piece.network.S2CWarlords.Mark> marks = List.of(new com.hexhaki.piece.network.S2CWarlords.Mark(0, 5000, -20, 0, 6000),
            new com.hexhaki.piece.network.S2CWarlords.Mark(4, 31_000, 90, 1200, 0), new com.hexhaki.piece.network.S2CWarlords.Mark(9, 1, 1, 0, 0));
        com.hexhaki.piece.island.Chart.warlords(marks, 1_000_000L);
        var holds = com.hexhaki.piece.island.Chart.holds();
        Check.that(holds.size() == 2 && holds.get(0).who() == Who.SOJIN && holds.get(0).back() <= 1_000_000L && holds.get(1).who() == Who.VALERIA
            && holds.get(1).back() == 1_060_000L, "the map's strongholds, one of them a minute without its lord");
        Check.that(holds.get(0).pays() == 1_300_000L && holds.get(1).pays() == 1_000_000L, "whose chest rests for the player who looks at it");
    }
}
