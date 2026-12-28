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
package com.hexhaki.piece.fleet;

import com.hexhaki.piece.Check;
import com.hexhaki.piece.DeckTests;
import com.hexhaki.piece.family.Landfall;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.world.Shores;
import com.hexhaki.piece.world.VillageGround;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Land called out from a player's ship: which island and when (family/Landfall, world/Shores), where from (fleet/Lookout), and who hears of it. */
public final class LandfallTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    private LandfallTests() {
    }

    public static void main(String[] args) throws Exception {
        shores();
        port();
        voyage();
        busy();
        where();
        lookout();
        gesture();
        wiring();
        Check.done("LandfallTests");
    }

    /** The shore found is the shore: sea just outside it, the island just inside. */
    static void shores() {
        int found = 0;
        Random random = new Random(29);
        for (int k = 0; k < 4000; k++) {
            long seed = random.nextInt(5) * 7919L + 12345L;
            double x = (random.nextDouble() - 0.5) * 60000.0;
            double z = (random.nextDouble() - 0.5) * 60000.0;
            List<Shores.Shore> about = Shores.about(x, z, seed, Landfall.FORGOTTEN);
            double last = 0.0;
            for (Shores.Shore s : about) {
                Check.that(s.away() >= last && s.away() <= Landfall.FORGOTTEN, "the nearest first");
                last = s.away();
                if (s.away() > 0.0) {
                    found++;
                    Check.that(Math.abs(Math.hypot(s.x() - x, s.z() - z) - s.away()) < 1.0e-6, "as far off as it says");
                    double[] in = s.inland(6.0);
                    double[] out = s.inland(-6.0);
                    double[] is = VillageGround.island(in[0], in[1], seed);
                    Check.that(is != null && com.hexhaki.piece.world.Islands.of((long) is[6], (long) is[7]) == s.island(), "six blocks in: that island");
                    Check.that(VillageGround.island(out[0], out[1], seed) == null, "six blocks out: the sea");
                }
            }
            double[] on = VillageGround.island(x, z, seed);
            Check.that((on != null) == (!about.isEmpty() && about.get(0).away() == 0.0), "on an island, its shore is no way off");
        }
        Check.that(found > 200, "shores looked at: " + found);
    }

    private static Shores.Shore shore(long island, double away) {
        return new Shores.Shore(island, away, 0.0, away, 1.0, 0.0);
    }

    /** What is there when she is first looked at is no news, nor is it as she leaves; it is again once she has been gone. */
    static void port() {
        Landfall lands = new Landfall();
        long now = 1000;
        Check.that(lands.sighted(List.of(shore(1, 20.0), shore(2, 200.0)), now, s -> true) == null, "in port: nothing to call out");
        for (double away = 20.0; away < Landfall.FORGOTTEN; away += 10.0) {
            now += 100;
            Check.that(lands.sighted(List.of(shore(1, away)), now, s -> true) == null, "leaving it behind");
        }
        now += 100;
        lands.sighted(List.of(), now, s -> true);
        Check.that(lands.sighted(List.of(shore(1, 200.0)), now + 100, s -> true) == null, "turned round at once: no news yet");
        lands.sighted(List.of(), now + Landfall.AGAIN, s -> true);
        Shores.Shore back = lands.sighted(List.of(shore(1, 200.0)), now + Landfall.AGAIN + 100, s -> true);
        Check.that(back != null && back.island() == 1, "come back to after a while: land!");
        Landfall turned = new Landfall();
        turned.sighted(List.of(shore(1, 20.0)), 50_000, s -> true);
        turned.sighted(List.of(), 10, s -> true);
        Check.that(turned.sighted(List.of(shore(1, 150.0)), 20, s -> true) != null, "the world's time set back: it does not stay quiet for ever");
    }

    /** Across the sea at full sail, looked at every hundred ticks: every island she nears called out once, in sight and in good time. */
    static void voyage() {
        int calls = 0;
        int late = 0;
        for (int trip = 0; trip < 60; trip++) {
            long seed = 777L + trip;
            Random random = new Random(seed);
            double a = random.nextDouble() * Math.PI * 2.0;
            double x = 0.0;
            double z = 0.0;
            Landfall lands = new Landfall();
            Map<Long, Integer> called = new HashMap<>();
            Map<Long, Double> nearest = new HashMap<>();
            for (long now = 0; now < 40_000; now += 100) {
                List<Shores.Shore> about = Shores.about(x, z, seed, Landfall.FORGOTTEN);
                if (!about.isEmpty() && about.get(0).away() < 30.0) {
                    a += 0.6; // (round it)
                }
                for (Shores.Shore s : about) {
                    nearest.merge(s.island(), s.away(), Math::min);
                }
                boolean first = now == 0;
                Shores.Shore s = lands.sighted(about, now, one -> one.away() <= 160.0);
                if (s != null) {
                    Check.that(!first && s.away() <= 160.0 && s.away() >= Landfall.NEAREST, "in sight, and not on top of it: " + s.away());
                    late += s.away() < 90.0 ? 1 : 0;
                    lands.told(s.island(), now);
                    called.merge(s.island(), 1, Integer::sum);
                    calls++;
                }
                x += Math.cos(a) * 45.0;
                z += Math.sin(a) * 45.0;
            }
            for (int n : called.values()) {
                Check.that(n <= 4, "not over and over: " + n);
            }
        }
        System.out.println("calls " + calls + ", nearer than ninety blocks " + late);
        Check.that(calls > 60 && late * 4 < calls, "called out in good time: " + calls + ", late " + late);
    }

    /** Nobody free to call it: it waits for the next look; near enough for everyone to see, it is let go. */
    static void busy() {
        Landfall lands = new Landfall();
        lands.sighted(List.of(), 0, s -> true);
        Check.that(lands.sighted(List.of(shore(5, 180.0)), 100, s -> false) == null, "not in sight");
        for (double away = 180.0; away >= Landfall.NEAREST; away -= 20.0) {
            Check.that(lands.sighted(List.of(shore(5, away)), 200, s -> true) != null, "still to be called out");
        }
        Check.that(lands.sighted(List.of(shore(5, 30.0)), 300, s -> true) == null && lands.knows(5), "too near for news");
    }

    static void where() {
        Check.that(Landfall.where(0.0, -100.0).equals("straight ahead") && Landfall.where(0.0, 100.0).equals("behind us"), "bow and stern");
        Check.that(Landfall.where(100.0, 0.0).equals("on the right") && Landfall.where(-100.0, 0.0).equals("on the left"), "her sides");
        Check.that(Landfall.where(100.0, -100.0).equals("ahead to the right") && Landfall.where(-100.0, 100.0).equals("behind us to the left"), "between them");
        // as whoever stands at her helm sees it: her bow at -z, starboard +x, which is on the right of one who faces her bow
        for (int yaw = 0; yaw < 360; yaw += 15) {
            Frame frame = new Frame();
            frame.set(100.0, 63.0, -40.0, yaw);
            double[] bow = new double[3];
            double[] side = new double[3];
            frame.toWorld(0.0, 0.0, -50.0, bow);
            frame.toWorld(50.0, 0.0, 0.0, side);
            double bx = bow[0] - 100.0;
            double bz = bow[2] + 40.0;
            double sx = side[0] - 100.0;
            double sz = side[2] + 40.0;
            Check.that(bx * sz - bz * sx > 0.0, "the right hand of one facing her bow, at " + yaw);
        }
    }

    /** On every ship of the fleet, whichever way the land lies: a spot under the sky with nothing of hers in the way, that can be walked to. */
    static void lookout() throws Exception {
        for (String id : ShipTypes.IDS) {
            ShipType bare = DeckTests.load(id);
            ShipType t = ShipTypes.fitted(bare, bare.slots.stream().map(ShipType.Slot::socket).toList());
            DeckNav nav = DeckNav.build(t);
            Random random = new Random(id.hashCode());
            int helm = ShipHomeProbe.from(t, nav);
            int none = 0;
            int tries = 0;
            List<Integer> froms = new ArrayList<>(List.of(helm));
            for (int i = 0; i < 4; i++) {
                int other = nav.anywhere(helm, random);
                if (other >= 0) {
                    froms.add(other);
                }
            }
            froms.add(DeckHome.below(nav, helm));
            for (int from : froms) {
                for (int k = 0; k < 16; k++) {
                    double a = Math.PI * 2.0 * k / 16.0;
                    int spot = Lookout.spot(t, nav, t.deckY, from, Math.cos(a), Math.sin(a), n -> false, random);
                    tries++;
                    if (spot < 0) {
                        none++;
                        continue;
                    }
                    Check.that(nav.walk(spot) == nav.walk(from) && nav.open(spot) && nav.ny[spot] >= t.deckY - 0.6, id + ": a clear spot of her deck that can be walked to");
                    ShipType.Point wheel = t.points.get("helm_control");
                    Check.that(Math.abs(wheel.y() - nav.ny[spot]) >= 2.5 || Math.hypot(wheel.x() - nav.nx[spot], wheel.z() - nav.nz[spot]) >= 2.2, id + ": not at the wheel");
                    Check.that(Lookout.clear(t, nav.nx[spot], nav.ny[spot], nav.nz[spot], Math.cos(a), Math.sin(a)), id + ": the sky over it, the land before it");
                }
            }
            System.out.println(id + ": " + (tries - none) + " of " + tries);
            Check.that(none * 20 <= tries, id + ": somewhere to call from, " + none + " of " + tries + " without");
            Check.that(Lookout.spot(t, nav, t.deckY, helm, 1.0, 0.0, n -> true, random) == -1, id + ": not on anyone's toes");
        }
        Check.that(Lookout.spot(null, null, 0.0, -1, 1.0, 0.0, n -> false, new Random(1)) == -1, "off her: nowhere");
    }

    static void gesture() {
        Check.that(Gesture.CALLS >= 40 && Gesture.CALLED - Gesture.CALLS >= 15 + 30 && Gesture.NAMED >= Gesture.CALLED + 15, "time to turn right round, call, and turn back");
        Check.that(Gesture.NAMED < Gesture.HAIL.ticks - 30 && Gesture.HAIL.ticks < Landfall.LASTS / 2, "said within it, and time to get there");
        Check.that(!Gesture.HAIL.idle() && !Gesture.HAIL.together() && !Gesture.HAIL.down() && !Gesture.HAIL.solo() && !Gesture.HAIL.fright()
            && !Gesture.HAIL.bond(), "a thing of its own");
    }

    static void wiring() throws Exception {
        String family = Files.readString(SRC.resolve("server/ShipFamily.java"));
        Check.that(family.contains("now % 100 < LOOK_EVERY && landfall(ship, level, v, hers, now, watch)"), "looked for every five seconds, not every tick");
        Check.that(family.contains("Minds.take(com.hexhaki.piece.mind.MindBudget.Cost.PLACE, now) && Decks.hails("), "asks the budget first");
        String home = Files.readString(SRC.resolve("fleet/DeckHome.java"));
        Check.that(home.contains("boolean keeps = hailing(mob) &&") && home.contains("st.home.landDone();") && home.contains("ship.threatened())) {\n            st.home.landDone"),
            "kept to until it is said, and dropped in a fight or when it takes too long");
        Check.that(home.contains("if (!home && !asked && !hailing(mob) &&"), "a partner at the player's heels calls it out too");
    }
}
