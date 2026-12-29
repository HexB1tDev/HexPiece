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

import com.hexhaki.piece.fleet.ChestArt;
import com.hexhaki.piece.treasure.FruitLedger;
import com.hexhaki.piece.treasure.TreasureRules;
import com.hexhaki.piece.ui.TreasureMapView;
import com.hexhaki.piece.world.IslandField;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.UUID;

/**
 * 5.4.4: the treasure maps and the world's one of each devil fruit (the owner: "this is one rule that cannot pass at all ... 1 devil fruit
 * per world ... There's only 1 of each. And that is very, very, very important"): treasure/FruitLedger's every path, a long random
 * world in which no fruit is ever in two eaters or eaten twice from copies, treasure/TreasureRules' chances, ranks and X on dry inland
 * ground, the map's frame, the lid's swing, and the game's wiring (server/TreasureServer, fleet/FleetShip, fleet/FloatingCrate).
 */
public final class TreasureTests {
    private TreasureTests() {
    }

    public static void main(String[] args) throws Exception {
        ledger();
        oneOfEach();
        rules();
        spots();
        view();
        lid();
        wiring();
        root();
        round();
        Check.done("TreasureTests");
    }

    static UUID id(long n) {
        return new UUID(0x5EAL, n);
    }

    /** Every path of the ledger, one at a time. */
    static void ledger() {
        List<String> keys = FruitLedger.keys();
        Check.that(keys.size() == com.hexhaki.fruit.Fruit.values().length, "every fruit has its key (the enum's but NONE, and Nika's): "
            + keys.size());
        Check.that(new HashSet<>(keys).size() == keys.size(), "no key twice");
        Check.that(keys.contains(FruitLedger.NIKA) && keys.contains("GURA") && !keys.contains("NONE"), "Nika and Gura are fruits, NONE none");
        for (int i = 1; i < keys.size(); i++) {
            Check.that(FruitLedger.rank(keys.get(i - 1)) <= FruitLedger.rank(keys.get(i)), "keys rank by rank from common");
        }
        Check.that(FruitLedger.rank("NOPE") < 0, "a key no fruit's has no rank");
        int[] perRank = new int[5];
        for (String k : keys) {
            perRank[FruitLedger.rank(k)]++;
        }
        for (int r = 0; r < 5; r++) {
            Check.that(perRank[r] > 0, "rank " + r + " has fruits (" + perRank[r] + ")");
        }

        FruitLedger l = new FruitLedger();
        int[] changes = {0};
        l.onChange(() -> changes[0]++);
        Check.that(l.state("GURA") == FruitLedger.FREE && l.free(4).size() == perRank[4], "a new world: every fruit free");
        Check.that(l.mayEat("GURA", null) == FruitLedger.CLAIM, "a free fruit is claimed when eaten, a copy or not");
        Check.that(l.mayEat("NOPE", null) == FruitLedger.ONE, "an item no fruit of ours: not the ledger's to judge");

        // a map: buried, its chest put in, dug, eaten, lost
        UUID t = id(1);
        Check.that(l.map("GURA", t, 100, -40) && l.state("GURA") == FruitLedger.MAPPED, "a free fruit is mapped");
        Check.that(!l.map("GURA", id(2), 0, 0), "never two maps to one fruit");
        Check.that(l.mayEat("GURA", null) == FruitLedger.SPARE && l.mayEat("GURA", id(9)) == FruitLedger.REFUSE,
            "while it lies buried a stale world copy is hollow; the creative menu's is eaten freely");
        Check.that(l.unplaced().equals(List.of("GURA")), "its chest is waiting to be put in");
        l.placed("GURA");
        Check.that(l.unplaced().isEmpty() && l.entry("GURA").placed() && l.entry("GURA").x() == 100 && l.entry("GURA").z() == -40,
            "its chest is in, at its X");
        Check.that(!l.dug("GURA", id(9)), "a chest with another token holds nothing");
        Check.that(l.dug("GURA", t) && l.state("GURA") == FruitLedger.ITEM, "dug up: an item now");
        Check.that(!l.abandon("GURA", t), "dug up, it is no lost map's to free");
        Check.that(l.mayEat("GURA", t) == FruitLedger.ONE && l.mayEat("GURA", null) == FruitLedger.SPARE,
            "the dug fruit is the world's one; the creative menu's is eaten freely");
        l.eaten("GURA", id(100));
        Check.that(l.state("GURA") == FruitLedger.EATEN && id(100).equals(l.entry("GURA").eater()) && l.entry("GURA").token() == null,
            "eaten: its eater's, its token spent");
        Check.that(l.mayEat("GURA", t) == FruitLedger.REFUSE && l.mayEat("GURA", null) == FruitLedger.SPARE,
            "once eaten the old token's copy is hollow; the creative menu's is eaten freely");
        Check.that(!l.release("GURA", t), "an eaten fruit is no lost item's to free");
        Check.that(!l.lost("GURA", id(101)), "only its eater loses it");
        Check.that(l.lost("GURA", id(100)) && l.state("GURA") == FruitLedger.FREE, "its eater lost it: free again");

        // a fruit item lost (burned), a map lost at sea, an operator's say
        UUID u = id(3);
        l.map("HIE", u, 5, 5);
        Check.that(l.abandon("HIE", u) && l.state("HIE") == FruitLedger.FREE, "its map lost before its chest was found: free");
        l.map("HIE", u, 5, 5);
        l.dug("HIE", u);
        Check.that(!l.release("HIE", id(77)) && l.release("HIE", u) && l.state("HIE") == FruitLedger.FREE, "the world's one burned: free");
        Check.that(l.claim("MAGU", id(5)) && l.state("MAGU") == FruitLedger.EATEN && !l.claim("MAGU", id(6)),
            "a fruit eaten before the ledger is its eater's, once");
        Check.that(l.forget("MAGU") && l.state("MAGU") == FruitLedger.FREE && !l.forget("MAGU"), "an operator frees a fruit");

        // the falling pick
        FruitLedger p = new FruitLedger();
        int n = 0;
        for (String k : p.free(4)) {
            p.map(k, id(1000 + n++), 0, 0);
        }
        String picked = p.pick(4, true, b -> 0);
        Check.that(picked != null && FruitLedger.rank(picked) == 3, "no mythical left: a legendary instead (" + picked + ")");
        for (int r = 0; r < 5; r++) {
            for (String k : p.free(r)) {
                p.map(k, id(2000 + n++), 0, 0);
            }
        }
        Check.that(p.pick(4, true, b -> 0) == null && p.pick(0, true, b -> 0) == null, "none free at all: no map");

        // charts nobody follows and fruits nobody eats do not hold a fruit back for good
        String chart = FruitLedger.keys().stream().filter(k -> FruitLedger.rank(k) == 4).findFirst().orElseThrow();
        UUID first = p.entry(chart).token();
        Check.that(p.passes(FruitLedger.KEPT - 1) && p.pick(4, true, b -> 0) == null && !p.entry(chart).loose(), "a chart is its keeper's until its time is up");
        p.passes(1);
        Check.that(p.entry(chart).loose() && p.pick(4, false, b -> 0) != null && FruitLedger.rank(p.pick(4, false, b -> 0)) == 4, "then another may lead to its fruit");
        Check.that(p.dug(chart, first) && !p.entry(chart).loose(), "though whoever has it may still dig it up, and has the fruit's own time");
        for (String k : FruitLedger.keys()) {
            if (p.state(k) == FruitLedger.MAPPED) {
                p.dug(k, p.entry(k).token());
            }
        }
        p.passes(FruitLedger.KEPT);
        Check.that(p.pick(4, false, b -> 0) == null, "alone in the world: a fruit kept is never taken back, there is nobody to keep it from");
        String kept = p.pick(4, true, b -> 0);
        UUID old = p.entry(kept).token();
        Check.that(p.mayEat(kept, old) == FruitLedger.ONE, "kept too long, and still the world's one while nobody has found it anew");
        Check.that(p.map(kept, id(9001), 1, 1) && p.mayEat(kept, old) == FruitLedger.REFUSE && !p.dug(kept, old) && !p.release(kept, old),
            "found anew under another X: the one kept is hollow, and no word of it counts");
        Check.that(p.dug(kept, id(9001)) && p.mayEat(kept, id(9001)) == FruitLedger.ONE && !p.entry(kept).loose(), "and the new one is the world's one");
        p.eaten(kept, id(1));
        p.passes(FruitLedger.KEPT * 2);
        Check.that(!p.entry(kept).loose() && !p.map(kept, id(9002), 0, 0), "a fruit eaten is its eater's, however long");
        FruitLedger hours = new FruitLedger();
        hours.map("ITO", id(7), 1, 2);
        hours.passes(1234);
        FruitLedger again = new FruitLedger();
        hours.lines().forEach(again::read);
        Check.that(again.lines().equals(hours.lines()) && hours.lines().get("ITO").endsWith(" 1234"), "its hours are kept with the world");
        again.read("SUBE", "1 " + id(9) + " - 0 0 0");
        Check.that(again.state("SUBE") == FruitLedger.MAPPED && !again.entry("SUBE").loose(), "one written before its hours were counted starts anew");

        // saved and read back, a client's copy
        FruitLedger w = new FruitLedger();
        w.map("ITO", id(7), 12, 34);
        w.placed("ITO");
        w.eaten("PIKA", id(8));
        w.map("SUBE", id(9), -1, -2);
        w.dug("SUBE", id(9));
        Map<String, String> lines = w.lines();
        Check.that(lines.size() == 3, "only fruits not free are written: " + lines.keySet());
        FruitLedger back = new FruitLedger();
        for (Map.Entry<String, String> e : lines.entrySet()) {
            back.read(e.getKey(), e.getValue());
        }
        Check.that(back.lines().equals(lines), "read back as written");
        Check.that(back.entry("ITO").placed() && back.entry("ITO").x() == 12 && id(8).equals(back.entry("PIKA").eater()),
            "its X, its chest put in and its eater kept");
        FruitLedger seen = new FruitLedger();
        seen.map("GURA", id(1), 0, 0);
        seen.replace(lines);
        Check.that(seen.lines().equals(lines) && seen.state("GURA") == FruitLedger.FREE, "a client's copy is replaced whole");
        FruitLedger bad = new FruitLedger();
        bad.read("ITO", "1 not-a-uuid - 0 0 0");
        bad.read("ITO", "3 - - 0 0 0");
        bad.read("NOPE", "3 - " + id(1) + " 0 0 0");
        bad.read("ITO", "2");
        Check.that(bad.lines().isEmpty(), "an unreadable or half line is dropped: the fruit is free");
        Check.that(changes[0] > 0, "every change is told (the saved data marks itself)");
    }

    /**
     * A long random world: maps drawn for free fruits, chests dug, fruits eaten by players, copies from the creative tab bitten, items
     * burned, maps lost, powers lost. Whatever happens: a fruit's power is never in two players, no copy is ever eaten while the world's one
     * is buried, out there or in someone, and every dug fruit came out of its own chest.
     */
    static void oneOfEach() {
        SplittableRandom r = new SplittableRandom(54);
        FruitLedger l = new FruitLedger();
        List<String> keys = FruitLedger.keys();
        Map<String, UUID> chests = new HashMap<>(); // buried, by fruit: their tokens
        List<String[]> maps = new ArrayList<>(); // {key, token}
        List<String[]> items = new ArrayList<>(); // dug fruits as items: {key, token}
        Map<String, UUID> powers = new HashMap<>(); // the truth: who has each fruit's power
        Map<UUID, String> holds = new HashMap<>();
        int eats = 0;
        int refused = 0;
        int spare = 0;
        for (int step = 0; step < 60000; step++) {
            UUID player = id(r.nextInt(12));
            switch (r.nextInt(8)) {
                case 0 -> { // a sunk ship's map
                    String k = l.pick(r.nextInt(5), true, r::nextInt);
                    if (k != null) {
                        UUID t = new UUID(r.nextLong(), r.nextLong());
                        Check.that(l.map(k, t, 0, 0), "a picked fruit is free to map");
                        chests.put(k, t);
                        maps.add(new String[] {k, t.toString()});
                    }
                }
                case 1 -> { // a chest dug
                    if (!maps.isEmpty()) {
                        String[] m = maps.get(r.nextInt(maps.size()));
                        UUID t = UUID.fromString(m[1]);
                        boolean ours = t.equals(chests.get(m[0])) && l.state(m[0]) == FruitLedger.MAPPED;
                        boolean dug = l.dug(m[0], t);
                        Check.that(dug == ours, "only a chest's own token digs its fruit up, once");
                        if (dug) {
                            chests.remove(m[0]);
                            items.add(new String[] {m[0], m[1]});
                        }
                    }
                }
                case 2 -> { // a dug fruit bitten
                    if (!items.isEmpty()) {
                        String[] it = items.get(r.nextInt(items.size()));
                        int v = l.mayEat(it[0], UUID.fromString(it[1]));
                        if (v != FruitLedger.REFUSE && !holds.containsKey(player)) {
                            Check.that(!powers.containsKey(it[0]), "a fruit eaten is in nobody yet: " + it[0]);
                            l.eaten(it[0], player);
                            powers.put(it[0], player);
                            holds.put(player, it[0]);
                            items.remove(it);
                            eats++;
                        } else if (v == FruitLedger.REFUSE) {
                            refused++;
                        }
                    }
                }
                case 3 -> { // a creative copy bitten (no token)
                    String k = keys.get(r.nextInt(keys.size()));
                    int v = l.mayEat(k, null);
                    Check.that(v != FruitLedger.REFUSE, "a creative copy is never refused");
                    if (v == FruitLedger.SPARE) {
                        spare++;
                        Check.that(l.state(k) != FruitLedger.FREE, "a creative copy stays outside the ledger only while its fruit is out");
                    } else if (!holds.containsKey(player)) {
                        Check.that(v == FruitLedger.CLAIM && !powers.containsKey(k), "a copy is claimed only while its fruit is free");
                        l.eaten(k, player);
                        powers.put(k, player);
                        holds.put(player, k);
                        eats++;
                    }
                }
                case 4 -> { // a dug fruit burned
                    if (!items.isEmpty()) {
                        String[] it = items.remove(r.nextInt(items.size()));
                        l.release(it[0], UUID.fromString(it[1]));
                    }
                }
                case 5 -> { // a map lost at sea
                    if (!maps.isEmpty()) {
                        String[] m = maps.remove(r.nextInt(maps.size()));
                        if (l.abandon(m[0], UUID.fromString(m[1]))) {
                            chests.remove(m[0]);
                        }
                    }
                }
                case 6 -> { // a power lost (the audit sees it)
                    String k = holds.remove(player);
                    if (k != null) {
                        powers.remove(k);
                        Check.that(l.lost(k, player), "a power lost frees its fruit");
                    }
                }
                default -> { // the audit: nothing changes for a player who still has their fruit
                    String k = holds.get(player);
                    if (k != null) {
                        Check.that(!l.claim(k, player) && l.state(k) == FruitLedger.EATEN, "a held fruit is already its eater's");
                    }
                }
            }
            for (Map.Entry<String, UUID> e : powers.entrySet()) {
                if (step % 500 == 0) {
                    Check.that(l.state(e.getKey()) == FruitLedger.EATEN && e.getValue().equals(l.entry(e.getKey()).eater()),
                        "the ledger knows who has " + e.getKey());
                }
            }
        }
        Set<UUID> eaters = new HashSet<>(l.eaters().values());
        Check.that(eaters.size() == l.eaters().size(), "no player holds two fruits by the ledger");
        Check.that(eats > 100 && spare > 100, "the world was busy: " + eats + " eaten, " + refused
            + " hollow bites refused, " + spare + " creative copies eaten freely");
    }

    /** The chances and ranks of a sunk ship's map. */
    static void rules() {
        Check.that(TreasureRules.CHANCE[1] > 0 && TreasureRules.CHANCE[1] < TreasureRules.CHANCE[2]
            && TreasureRules.CHANCE[2] < TreasureRules.CHANCE[3] && TreasureRules.CHANCE[3] <= 50, "a bigger ship more likely leaves a map, "
            + "never most of the time");
        for (int tier = 1; tier <= 3; tier++) {
            int sum = 0;
            for (int w : TreasureRules.WEIGHTS[tier]) {
                sum += w;
            }
            Check.that(sum == 100, "tier " + tier + "'s weights are percent");
            for (int k = 1; k < 5; k++) {
                Check.that(TreasureRules.WEIGHTS[tier][k] <= TreasureRules.WEIGHTS[tier][k - 1] + 3, "tier " + tier + ": rarer ranks no likelier");
            }
            Check.that(TreasureRules.WEIGHTS[tier][4] < TreasureRules.WEIGHTS[tier][0] / 3, "tier " + tier + ": mythical the rarest");
        }
        Check.that(TreasureRules.WEIGHTS[3][4] > TreasureRules.WEIGHTS[1][4], "a flagship more likely leaves a mythical map");
        SplittableRandom r = new SplittableRandom(3);
        int[] seen = new int[5];
        int found = 0;
        for (int i = 0; i < 100000; i++) {
            seen[TreasureRules.rank(2, com.hexhaki.piece.world.Seas.Sea.EAST_BLUE, r::nextInt)]++;
            if (TreasureRules.found(2, r::nextInt)) {
                found++;
            }
        }
        for (int k = 0; k < 5; k++) {
            Check.near(seen[k] / 1000.0, TreasureRules.WEIGHTS[2][k], 1.0, "tier 2 draws rank " + k + " at its weight");
        }
        Check.near(found / 1000.0, TreasureRules.CHANCE[2], 1.0, "tier 2 leaves a map at its chance");
        Check.that(TreasureRules.way(0, 0, 0, -10).equals("north") && TreasureRules.way(0, 0, 10, 0).equals("east")
            && TreasureRules.way(0, 0, -10, 10).equals("south-west") && TreasureRules.way(0, 0, 10, -10).equals("north-east"),
            "the compass: north is -z, east +x");
    }

    /** The X: always on an island about the wreck, inland, on dry ground clear of its rivers. */
    static void spots() {
        int placed = 0;
        int none = 0;
        for (long seed : new long[] {1L, 2L, 99L, -7L, 1234567L}) {
            SplittableRandom r = new SplittableRandom(seed);
            for (int i = 0; i < 60; i++) {
                double x = (r.nextDouble() - 0.5) * 60000.0;
                double z = (r.nextDouble() - 0.5) * 60000.0;
                double[][] at = TreasureRules.place(x, z, seed, r::nextInt);
                if (at == null) {
                    none++;
                    continue;
                }
                placed++;
                double[] is = at[0];
                double ax = at[1][0];
                double az = at[1][1];
                Check.that(TreasureRules.ground(ax, az, seed), "the X is on dry ground, clear of rivers");
                Check.that(IslandField.field(ax, az, seed) >= TreasureRules.DRY, "the X is land, well above the shore");
                double d = Math.hypot(ax - is[0], az - is[1]);
                double coast = IslandField.coast(is, Math.atan2(az - is[1], ax - is[0]));
                Check.that(d <= coast * TreasureRules.INLAND_MOST + 2.0, "the X is inland (" + Math.round(d) + " of " + Math.round(coast) + ")");
                Check.that(Math.abs(is[0] - x) < IslandField.CELL * 2.0 && Math.abs(is[1] - z) < IslandField.CELL * 2.0,
                    "the X's island is about the wreck");
            }
        }
        Check.that(placed > none * 10, "nearly every wreck has an island about it to bury in (" + placed + " of " + (placed + none) + ")");
    }

    /** The chart's frame: the whole island from afar, closing in round the X near it, the reader on it. */
    static void view() {
        double[] is = {1400.0, 1400.0, 260.0, 0.3, 1.2, 2.5};
        TreasureMapView.Data data = new TreasureMapView.Data(4, is, 1450, 1380);
        double[] far = TreasureMapView.frame(data, new TreasureMapView.Reader(9000.0, 9000.0, 0.0F));
        double[] near = TreasureMapView.frame(data, new TreasureMapView.Reader(1460.0, 1390.0, 0.0F));
        Check.that(far.length >= 3 && near.length >= 3, "a frame: its middle and its span");
        Check.that(near[2] < far[2], "near the X the chart closes in (" + Math.round(near[2]) + " < " + Math.round(far[2]) + " blocks)");
        Check.that(near[2] >= TreasureMapView.LEAST_SPAN, "never closer than its least span");
        // 5.4.8: from afar the chart holds the reader and the island both, up to its farthest
        TreasureMapView.Reader west = new TreasureMapView.Reader(1450.0 - 2738.0, 1380.0, 90.0F);
        double[] both = TreasureMapView.frame(data, west);
        Check.that(both[2] <= TreasureMapView.FARTHEST && Math.abs(west.x() - both[0]) < both[2] / 2.0
            && Math.abs(1400.0 - both[0]) + 260.0 < both[2] / 2.0 + 40.0, "2,738 blocks off, the reader and the island are both on the chart");
        Check.that(far[2] == TreasureMapView.FARTHEST, "past its farthest the chart stops opening");
        Check.that(TreasureMapView.side(west, 1450.5, 1380.5).equals("behind you"), "facing west, an X to the east is behind you");
        Check.that(TreasureMapView.side(new TreasureMapView.Reader(0.0, 0.0, -90.0F), 100.0, 0.0).equals("straight ahead of you"),
            "facing east, an X to the east is straight ahead");
        Check.that(TreasureMapView.side(new TreasureMapView.Reader(0.0, 0.0, 0.0F), 100.0, 0.0).equals("on your left"),
            "facing south, an X to the east is on your left");
        Check.that(TreasureMapView.side(new TreasureMapView.Reader(0.0, 0.0, 180.0F), 100.0, 0.0).equals("on your right"),
            "facing north, an X to the east is on your right");
        for (int[] wh : new int[][] {{320, 240}, {427, 240}, {854, 480}, {1920, 1080}}) {
            TreasureMapView.Layout lay = TreasureMapView.Layout.of(wh[0], wh[1]);
            Check.that(lay.x() >= 0 && lay.y() >= 0 && lay.x() + lay.w() <= wh[0] && lay.y() + lay.h() <= wh[1],
                "the map fits a " + wh[0] + " x " + wh[1] + " screen");
        }
    }

    /** The buried chest's lid: shut, then fast out of its latch, a small settle, open; the mesh takes it. */
    static void lid() {
        Check.that(ChestArt.swing(-1.0) == 0.0 && ChestArt.swing(0.0) == 0.0 && ChestArt.swing(1.0) == 1.0 && ChestArt.swing(3.0) == 1.0,
            "shut before, open after");
        double most = 0.0;
        for (int i = 1; i < 100; i++) {
            double s = i / 100.0;
            most = Math.max(most, ChestArt.swing(s));
            Check.that(ChestArt.swing(s) > 0.0 && ChestArt.swing(s) <= 1.06, "within its swing at " + s);
        }
        Check.that(most > 1.0, "it settles a little past its stop");
        Check.that(ChestArt.swing(0.25) > 0.5, "fast out of the latch");
        int[] quads = {0, 0};
        ChestArt.chest((xyz, argb) -> quads[0]++, ChestArt.LEGENDARY, ChestArt.still(), 0, 0, 0, 1.0, 0.0, 0.0);
        ChestArt.chest((xyz, argb) -> quads[1]++, ChestArt.LEGENDARY, ChestArt.still(), 0, 0, 0, 1.0, 0.0, 1.0);
        Check.that(quads[1] > quads[0], "open, its dark hold shows (" + quads[0] + " shut, " + quads[1] + " open)");
    }

    /** The game's own wiring, read from its sources. */
    static void wiring() throws Exception {
        String server = read("server/TreasureServer.java");
        Check.that(server.contains("LivingEntityUseItemEvent.Start") && server.contains("event.setCanceled(true)")
            && server.contains("FruitLedger.SEEN"), "a hollow bite is refused before it starts, on both sides");
        Check.that(server.contains("LivingEntityUseItemEvent.Finish") && server.contains("ledger.eaten(") && server.contains("ledger.release("),
            "a fruit eaten is its eater's; torn apart, it is free");
        Check.that(server.contains("EntityLeaveLevelEvent") && server.contains("RemovalReason.KILLED") && server.contains("RemovalReason.DISCARDED")
            && server.contains("stack == null || stack.m_41619_()"), "lost items free their fruit; picked up ones (emptied first) never");
        Check.that(server.contains("m_164861_(Saved::load, Saved::new, DATA)") && server.contains("m_129783_()"),
            "the ledger lives in the overworld's saved data");
        Check.that(server.contains("ledger.claim(") && server.contains("ledger.lost("), "the audit claims old fruits and frees lost ones");
        Check.that(server.contains("PLACE_NEAR") && server.contains("!Loaded.at(level, at)") && server.contains("BuriedChest.DEPTH"),
            "a chest is buried once a player is near and its ground loaded");
        String ship = read("fleet/FleetShip.java");
        Check.that(ship.contains("TreasureRules.found(this.type.tier") && ship.contains("TreasureServer.draw(") && ship.contains("ranks[mapIn] = Math.max(ranks[mapIn]"),
            "a sunk ship's chest may hold a map, and takes its rank");
        String crate = read("fleet/FloatingCrate.java");
        Check.that(crate.contains("TreasureServer.lost(server, stack)"), "a chest the sea takes frees its map's fruit");
        String net = read("network/PieceNetwork.java");
        Check.that(net.contains("registerMessage(59, S2CLedger.class") && net.contains("50 (5.4.4): the world's ledger"),
            "the ledger is sent to clients (message 59, from protocol 50)");
        String chest = read("treasure/BuriedChest.java");
        Check.that(chest.contains("ledger.dug(this.key, this.token)") && chest.contains("block.chest.open"),
            "a buried chest gives its fruit once, with Minecraft's chest's sound");
        Check.that(read("client/treasure/BuriedChestRenderer.java").contains("chest.open(t)"), "its lid is drawn swinging open");
        Check.that(read("client/FruitTooltip.java").contains("The world's one"), "a fruit's tooltip says if it is the world's one");
        Check.that(TreasureTests.class.getResource("/assets/hexhaki/textures/item/treasure/mythical.png") != null
            && TreasureTests.class.getResource("/assets/hexhaki/models/item/treasure_map_mythical.json") != null,
            "the maps' icons and models are in the jar");
    }

    /**
     * A fruit's whole round, for every fruit: free, under a map's X, dug up, eaten, lost, free again; its old token never works twice; and
     * its item is lost only when it is gone for good, never when a hopper, a cart or an allay takes it in.
     */
    static void round() throws Exception {
        java.util.UUID eater = new java.util.UUID(3, 3);
        for (String key : FruitLedger.keys()) {
            int rank = FruitLedger.rank(key);
            FruitLedger ledger = new FruitLedger();
            java.util.UUID first = new java.util.UUID(1, key.hashCode());
            java.util.UUID second = new java.util.UUID(2, key.hashCode());
            Check.that(ledger.free(rank).contains(key) && ledger.map(key, first, 5, 6), key + ": free, then under an X");
            Check.that(!ledger.free(rank).contains(key) && !ledger.map(key, second, 7, 8), key + ": under one X alone");
            // its map burned: free, and the chest under the old X empty
            Check.that(ledger.abandon(key, first) && ledger.free(rank).contains(key) && !ledger.dug(key, first), key + ": its map burned, it is free");
            // found, dug up, its item burned: free, the old item refused once another is out
            Check.that(ledger.map(key, first, 5, 6) && ledger.dug(key, first) && ledger.mayEat(key, first) == FruitLedger.ONE, key + ": dug up");
            Check.that(ledger.release(key, first) && ledger.free(rank).contains(key), key + ": its item gone, it is free");
            Check.that(ledger.map(key, second, 9, 9) && ledger.mayEat(key, first) == FruitLedger.REFUSE && !ledger.release(key, first),
                key + ": a stale item is hollow and frees nothing");
            // eaten, lost, found again
            Check.that(ledger.dug(key, second), key + ": dug up again");
            ledger.eaten(key, eater);
            Check.that(ledger.state(key) == FruitLedger.EATEN && !ledger.release(key, second) && ledger.lost(key, eater)
                && ledger.free(rank).contains(key), key + ": eaten, then torn out: free again");
            // written and read back at every step, a saved world keeps it
            FruitLedger again = new FruitLedger();
            ledger.map(key, first, 11, -12);
            again.replace(ledger.lines());
            Check.that(again.state(key) == FruitLedger.MAPPED && again.dug(key, first), key + ": kept through a save");
        }
        // an item: burned, blown up, lain its whole while, fallen out of the world, killed: gone; taken in whole: not
        int life = TreasureRules.ITEM_LIFE;
        Check.that(!TreasureRules.gone(false, 5, 40, life, 64.0, -64), "taken in by a hopper, a cart or an allay: not gone");
        Check.that(!TreasureRules.gone(false, 5, -32768, life, 64.0, -64), "one that never ages, taken in: not gone");
        Check.that(TreasureRules.gone(false, 0, 40, life, 64.0, -64) && TreasureRules.gone(false, -9, 40, life, 64.0, -64), "burned: gone");
        Check.that(TreasureRules.gone(false, 5, life, life, 64.0, -64), "lain its while: gone");
        Check.that(TreasureRules.gone(false, 5, 40, life, -129.0, -64) && TreasureRules.gone(true, 5, 40, life, 64.0, -64), "fallen out, killed: gone");
        String server = read("server/TreasureServer.java");
        Check.that(server.contains("tracked(stack) && destroyed(level, item, why == Entity.RemovalReason.KILLED)"), "an item's leaving asks how it left");
        // both fruits' items tell the ledger of a beast's bite (patch/PiecePatch.fruitBitten)
        for (String item : new String[] {"/com/hexhaki/fruit/FruitItem.class", "/com/hexhaki/devilfruit/NikaFruitItem.class"}) {
            try (java.io.InputStream in = TreasureTests.class.getResourceAsStream(item)) {
                String bytes = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.ISO_8859_1);
                Check.that(bytes.contains("com/hexhaki/piece/server/TreasureServer") && bytes.contains("bitten"), item + " tells of a beast's bite");
            }
        }
    }

    /** 6.9.0: the Magical Root: rare wherever it is found, and the fruit it tears out is a map's to find again. */
    static void root() throws Exception {
        java.util.Random r = new java.util.Random(690);
        int[] chances = {TreasureRules.rootCargo(0), TreasureRules.rootCargo(1), TreasureRules.rootCargo(2), TreasureRules.rootCargo(3),
            TreasureRules.rootCargo(4), TreasureRules.rootBuried(4), TreasureRules.ROOT_BEAST};
        for (int k = 0; k < chances.length; k++) {
            Check.that(chances[k] > 0 && (k == 0 || chances[k] > chances[k - 1]), "the better the chest, the likelier a root");
            Check.that(k > 4 || TreasureRules.rootBuried(k) > TreasureRules.rootCargo(k), "likelier beside a buried fruit than in a ship's chest");
            int found = 0;
            for (int i = 0; i < 200_000; i++) {
                found += TreasureRules.root(chances[k], r::nextInt) ? 1 : 0;
            }
            Check.near(found / 200_000.0, chances[k] / 1000.0, 0.004, "a root " + chances[k] + " times in a thousand");
        }
        // a flagship's whole cargo: its chests' ranks and theirs
        int held = 0;
        for (int i = 0; i < 100_000; i++) {
            for (int k = com.hexhaki.piece.fleet.CrateLoot.crates(3, r::nextInt); k > 0; k--) {
                held += TreasureRules.root(TreasureRules.rootCargo(com.hexhaki.piece.fleet.CrateLoot.rank(3, com.hexhaki.piece.world.Seas.Sea.EAST_BLUE, r::nextInt)), r::nextInt) ? 1 : 0;
            }
        }
        Check.that(held / 100_000.0 > 0.02 && held / 100_000.0 < 0.05, "a flagship's root is about as rare as a mythical map (" + held + ")");
        java.util.UUID eater = new java.util.UUID(6, 9);
        for (String key : FruitLedger.keys()) {
            FruitLedger ledger = new FruitLedger();
            ledger.eaten(key, eater);
            Check.that(!ledger.free(FruitLedger.rank(key)).contains(key), key + " eaten is in no chest");
            Check.that(!ledger.lost(key, new java.util.UUID(1, 1)) && ledger.lost(key, eater), key + " torn out of its eater, and of no one else");
            Check.that(ledger.free(FruitLedger.rank(key)).contains(key) && ledger.map(key, new java.util.UUID(2, 2), 10, 10),
                key + " torn out is buried under a new map's X");
        }
        String server = read("server/RootServer.java");
        Check.that(server.contains("FruitServer.removeFruit(player)") && server.contains("GearData.hasFruit(player, false)")
            && server.contains(".lost(key, player.m_20148_())"), "the root tears out an enum's fruit and the Nika fruit, and frees them");
        Check.that(read("fleet/CrateLoot.java").contains("TreasureRules.rootCargo(r)") && read("server/BossServer.java").contains("TreasureRules.ROOT_BEAST")
            && read("treasure/BuriedChest.java").contains("TreasureRules.rootBuried("), "found in the chests of ships, beasts and buried treasure");
        Check.that(TreasureTests.class.getResource("/assets/hexhaki/textures/item/magical_root.png") != null
            && TreasureTests.class.getResource("/assets/hexhaki/models/item/magical_root.json") != null, "the root's icon and model are in the jar");
    }

    static String read(String path) throws Exception {
        return java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/" + path));
    }
}
