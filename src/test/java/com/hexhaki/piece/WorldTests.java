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

import com.hexhaki.piece.world.RiverField;
import java.util.SplittableRandom;

/**
 * 3.8.3: the archipelago's rivers (world/RiverField; 4.0.0 each island's own): every river crosses its island from sea to sea (the
 * owner: "every single river IS CONNECTED TO THE SEA no matter what").
 */
public final class WorldTests {
    private WorldTests() {
    }

    public static void main(String[] args) {
        rivers();
        islands();
        remembered();
        wanted();
        events();
        villages();
        posters();
        Check.done("WorldTests");
    }

    /**
     * The placed islands (world/IslandField) are never closer, coast to coast, than twice the gap (each island's furthest reach, lobes and
     * shelf included, held off its neighbours); the sea between is open sea; some cells have none; the land is a small share; the field
     * stays within its bounds.
     */
    static void islands() {
        double reach = 1.0 + 0.2 + 0.13 + 0.07;
        for (long seed : new long[] {0L, 2L, 7L, -42L, 123456789L}) {
            int empty = 0;
            int cells = 0;
            double closest = Double.MAX_VALUE;
            for (int i = -15; i <= 15; i++) {
                for (int j = -15; j <= 15; j++) {
                    cells++;
                    double[] a = com.hexhaki.piece.world.IslandField.held(i, j, seed);
                    if (a == null) {
                        empty++;
                        continue;
                    }
                    for (int di = -2; di <= 2; di++) {
                        for (int dj = -2; dj <= 2; dj++) {
                            if (di == 0 && dj == 0) {
                                continue;
                            }
                            double[] b = com.hexhaki.piece.world.IslandField.held(i + di, j + dj, seed);
                            if (b != null) {
                                double d = Math.hypot(a[0] - b[0], a[1] - b[1]);
                                closest = Math.min(closest, d - (a[2] + b[2]) * reach - 2.0 * com.hexhaki.piece.world.IslandField.SHELF);
                            }
                        }
                    }
                }
            }
            Check.that(closest >= 2.0 * com.hexhaki.piece.world.IslandField.GAP - 1.0, "seed " + seed + ": islands never close: the nearest two "
                + Math.round(closest) + " blocks of open sea apart, shelves and all");
            Check.that(empty > cells / 10 && empty < cells / 2, "seed " + seed + ": some cells open sea (" + empty + " of " + cells + ")");
            int land = 0;
            int n = 0;
            for (double x = -20000; x < 20000; x += 97) {
                for (double z = -20000; z < 20000; z += 101) {
                    double f = com.hexhaki.piece.world.IslandField.field(x, z, seed);
                    Check.that(f >= com.hexhaki.piece.world.IslandField.SEA - 1e-9 && f <= com.hexhaki.piece.world.IslandField.PEAK + 1e-9, "within bounds");
                    land += f > com.hexhaki.piece.world.IslandField.COAST ? 1 : 0;
                    n++;
                }
            }
            Check.that(land > n * 0.015 && land < n * 0.1, "seed " + seed + ": the land a small share (" + (100.0 * land / n) + "%)");
        }
    }

    /**
     * The islands and the rivers world generation remembers from column to column (IslandField, RiverField) are the ones it would work
     * out anew: asked for by four threads at once, in two worlds, over cells that share a place in memory, every answer is the same.
     */
    static void remembered() {
        int n = 6000;
        double[][] at = new double[n][];
        SplittableRandom random = new SplittableRandom(11);
        for (int i = 0; i < n; i++) {
            double wide = i % 3 == 0 ? 4.0e6 : 3.0e4;
            at[i] = new double[] {(random.nextDouble() - 0.5) * wide, (random.nextDouble() - 0.5) * wide, i % 2 == 0 ? 5L : -77L};
        }
        double[] alone = new double[n * 2];
        for (int i = 0; i < n; i++) {
            alone[i * 2] = com.hexhaki.piece.world.IslandField.field(at[i][0], at[i][1], (long) at[i][2]);
            alone[i * 2 + 1] = RiverField.field(at[i][0], at[i][1], (long) at[i][2]);
        }
        java.util.concurrent.atomic.AtomicInteger other = new java.util.concurrent.atomic.AtomicInteger();
        java.util.stream.IntStream.range(0, n * 4).parallel().forEach(k -> {
            int i = (int) ((k * 7919L) % n);
            if (com.hexhaki.piece.world.IslandField.field(at[i][0], at[i][1], (long) at[i][2]) != alone[i * 2]
                || RiverField.field(at[i][0], at[i][1], (long) at[i][2]) != alone[i * 2 + 1]) {
                other.incrementAndGet();
            }
        });
        Check.that(other.get() == 0, "every thread is told the same land (" + other.get() + " answers differ)");
        for (int i = -4; i <= 4; i++) {
            double[] is = com.hexhaki.piece.world.IslandField.held(i, 1, 5L);
            if (is != null) {
                double r = is[2];
                is[2] = -1.0;
                Check.that(com.hexhaki.piece.world.IslandField.held(i, 1, 5L)[2] == r, "an island handed out is a copy: no one changes the land");
            }
        }
    }

    /**
     * 4.0.0: each island's own rivers (world/RiverField): every river's two ends are out at sea; along its line it crosses its island's
     * coast exactly twice (in and out: it never runs along a coast, never makes a ring or a lake); two rivers of one island cross at 60 to
     * 120 degrees; the field is 0 on a river and within 0..1 everywhere.
     */
    static void rivers() {
        SplittableRandom random = new SplittableRandom(7);
        int rivers = 0;
        int twos = 0;
        for (long seed : new long[] {0L, 1L, 2L, -42L, 123456789L, Long.MAX_VALUE}) {
            for (int i = -6; i <= 6; i++) {
                for (int j = -6; j <= 6; j++) {
                    RiverField.River[] all = RiverField.rivers(i, j, seed);
                    double[] is = com.hexhaki.piece.world.IslandField.held(i, j, seed);
                    Check.that(is == null ? all.length == 0 : all.length >= 1 && all.length <= 2, "an island has one or two rivers, the sea none");
                    for (RiverField.River river : all) {
                        rivers++;
                        int last = river.count() - 1;
                        Check.that(com.hexhaki.piece.world.IslandField.field(river.x(0), river.z(0), seed) < com.hexhaki.piece.world.IslandField.COAST
                            && com.hexhaki.piece.world.IslandField.field(river.x(last), river.z(last), seed) < com.hexhaki.piece.world.IslandField.COAST,
                            "seed " + seed + ": a river's two ends are at sea");
                        // walked along its line a block at a time: it goes onto land once and off it once
                        int crossings = 0;
                        boolean wasLand = false;
                        for (int k = 0; k < last; k++) {
                            double dx = river.x(k + 1) - river.x(k);
                            double dz = river.z(k + 1) - river.z(k);
                            int steps = (int) Math.ceil(Math.hypot(dx, dz));
                            for (int s = 0; s < steps; s++) {
                                double t = (double) s / steps;
                                boolean land = com.hexhaki.piece.world.IslandField.field(river.x(k) + dx * t, river.z(k) + dz * t, seed)
                                    > com.hexhaki.piece.world.IslandField.COAST;
                                if (land != wasLand) {
                                    crossings++;
                                    wasLand = land;
                                }
                            }
                        }
                        Check.that(crossings == 2, "seed " + seed + " cell " + i + "," + j + ": a river crosses its island's coast twice (" + crossings + ")");
                        Check.near(RiverField.field(river.x(last / 2), river.z(last / 2), seed), 0.0, 1e-9, "the field is 0 on a river's line");
                    }
                    if (all.length == 2) {
                        twos++;
                        double ax = all[0].x(all[0].count() - 1) - all[0].x(0);
                        double az = all[0].z(all[0].count() - 1) - all[0].z(0);
                        double bx = all[1].x(all[1].count() - 1) - all[1].x(0);
                        double bz = all[1].z(all[1].count() - 1) - all[1].z(0);
                        double angle = Math.toDegrees(Math.acos(Math.abs(ax * bx + az * bz) / (Math.hypot(ax, az) * Math.hypot(bx, bz))));
                        Check.that(angle >= Math.min(RiverField.CROSS_LEAST, 180.0 - RiverField.CROSS_MOST) - 1e-6,
                            "two rivers of an island cross at a wide angle (" + angle + ")");
                    }
                }
            }
            for (int k = 0; k < 3000; k++) {
                double v = RiverField.field((random.nextDouble() - 0.5) * 1.0e5, (random.nextDouble() - 0.5) * 1.0e5, seed);
                Check.that(v >= 0.0 && v <= 1.0, "the field stays within 0..1");
            }
        }
        Check.that(rivers > 200 && twos > 20, "rivers laid (" + rivers + ", " + twos + " islands with two)");
        boolean differ = false;
        for (int i = -3; i <= 3 && !differ; i++) {
            for (int j = -3; j <= 3 && !differ; j++) {
                RiverField.River[] one = RiverField.rivers(i, j, 1L);
                RiverField.River[] two = RiverField.rivers(i, j, 2L);
                differ = one.length != two.length || one.length > 0 && !java.util.Arrays.equals(one[0].points(), two[0].points());
            }
        }
        Check.that(differ, "another world, other rivers");
    }

    /**
     * The heat's levels and its gauge, the islands, the cooling (on them, unseen, and away), the Marines called on: never in front of the
     * player, more of them the hotter it is.
     */
    static void wanted() {
        Check.that(com.hexhaki.piece.wanted.WantedRules.level(0) == 0 && com.hexhaki.piece.wanted.WantedRules.percent(0) == 0, "no crime, no heat");
        int heat = 0;
        heat = com.hexhaki.piece.wanted.WantedRules.add(heat, com.hexhaki.piece.wanted.WantedRules.Crime.STRUCK_MARINE);
        Check.that(com.hexhaki.piece.wanted.WantedRules.level(heat) == 1 && com.hexhaki.piece.wanted.WantedRules.percent(heat) > 0, "the first crime: some");
        heat = com.hexhaki.piece.wanted.WantedRules.add(heat, com.hexhaki.piece.wanted.WantedRules.Crime.KILLED_MARINE);
        Check.that(com.hexhaki.piece.wanted.WantedRules.level(heat) == 1 && com.hexhaki.piece.wanted.WantedRules.percent(heat) >= 10, "a Marine killed: more");
        // one of the town struck down: a tenth of the gauge, and no warship for it
        int one = com.hexhaki.piece.wanted.WantedRules.add(com.hexhaki.piece.wanted.WantedRules.add(0,
            com.hexhaki.piece.wanted.WantedRules.Crime.STRUCK_TOWNSFOLK), com.hexhaki.piece.wanted.WantedRules.Crime.KILLED_TOWNSFOLK);
        Check.that(com.hexhaki.piece.wanted.WantedRules.percent(one) <= 10 && com.hexhaki.piece.wanted.WantedRules.level(one) == 1
            && one < com.hexhaki.piece.landing.LandingRules.LEAST, "one villager: " + com.hexhaki.piece.wanted.WantedRules.percent(one) + "% of the gauge");
        // whoever stands their ground against those sent for them is no worse off for it than one part of the gauge, a whole landing beaten
        for (int level = 1; level <= com.hexhaki.piece.wanted.WantedRules.LEVELS; level++) {
            int beaten = 0;
            for (int i = 0; i < com.hexhaki.piece.landing.LandingRules.party(level); i++) {
                beaten += com.hexhaki.piece.wanted.WantedRules.Crime.beatHunter(com.hexhaki.piece.landing.LandingRules.rank(level, i)).heat;
            }
            Check.that(beaten <= com.hexhaki.piece.wanted.WantedRules.PER_LEVEL, "a landing beaten, and the next no hotter than a level: " + level + ", " + beaten);
            Check.that(com.hexhaki.piece.wanted.WantedRules.warships(level) >= com.hexhaki.piece.wanted.WantedRules.warships(level - 1) && com.hexhaki.piece.wanted.WantedRules.warships(level) <= 3, "warships at once: " + level);
            Check.that(com.hexhaki.piece.landing.BlockadeRules.ships(level) + 1 <= com.hexhaki.piece.wanted.WantedRules.warships(level), "room for the blockade and the one that lands: " + level);
        }
        Check.that(com.hexhaki.piece.wanted.WantedRules.warships(3) == 1, "one at a time as long as the gauge is not three parts full");
        for (int i = 0; i < 20; i++) {
            heat = com.hexhaki.piece.wanted.WantedRules.add(heat, com.hexhaki.piece.wanted.WantedRules.Crime.KILLED_CHILD);
        }
        Check.that(heat == com.hexhaki.piece.wanted.WantedRules.MOST && com.hexhaki.piece.wanted.WantedRules.level(heat) == 5
            && com.hexhaki.piece.wanted.WantedRules.percent(heat) == 100, "a full gauge at most");
        Check.that(com.hexhaki.piece.wanted.WantedRules.Crime.killedMarine(2).heat > com.hexhaki.piece.wanted.WantedRules.Crime.killedMarine(0).heat,
            "a captain killed weighs more");
        for (int p = 0; p <= 100; p++) {
            Check.that(com.hexhaki.piece.wanted.WantedRules.percent(com.hexhaki.piece.wanted.WantedRules.heatOf(p)) == p, "the command's heat: " + p);
        }
        // on the island: none of it goes while they are hunted, all of it within a quarter of an hour once nobody sees them
        int cooling = com.hexhaki.piece.wanted.WantedRules.MOST;
        long quiet = 0;
        for (; cooling > 0 && quiet < 40000; quiet += 20) {
            int next = com.hexhaki.piece.wanted.WantedRules.cooler(cooling, quiet);
            Check.that(quiet >= com.hexhaki.piece.wanted.WantedRules.QUIET || next == cooling, "seen a moment ago: as hot as it was");
            Check.that(next == cooling || next == cooling - 1, "a little at a time");
            cooling = next;
        }
        Check.that(cooling == 0 && quiet > 8000 && quiet < 12000, "it cools: " + quiet);
        Check.near((quiet - com.hexhaki.piece.wanted.WantedRules.QUIET) / (double) com.hexhaki.piece.wanted.WantedRules.MOST,
            com.hexhaki.piece.wanted.WantedRules.COOL_EVERY, 1.0, "one every COOL_EVERY");
        // the islands: one cell, one island; on it within its reach, off it beyond
        long seed = 7L;
        int found = 0;
        for (int i = -3; i <= 3 && found < 6; i++) {
            for (int j = -3; j <= 3 && found < 6; j++) {
                double[] shape = com.hexhaki.piece.world.IslandField.held(i, j, seed);
                if (shape == null) {
                    continue;
                }
                found++;
                long island = com.hexhaki.piece.wanted.WantedRules.island(shape[0], shape[1]);
                int[] cell = com.hexhaki.piece.wanted.WantedRules.cell(island);
                Check.that(cell[0] == i && cell[1] == j, "an island's number is its cell");
                Check.that(com.hexhaki.piece.wanted.WantedRules.on(shape[0], shape[1], island, shape), "its middle is on it");
                Check.that(com.hexhaki.piece.wanted.WantedRules.on(shape[0] + shape[2], shape[1], island, shape), "its shore is on it");
                double past = shape[2] * com.hexhaki.piece.wanted.WantedRules.REACH + com.hexhaki.piece.wanted.WantedRules.MARGIN + 30;
                boolean inCell = com.hexhaki.piece.wanted.WantedRules.island(shape[0] + past, shape[1]) == island;
                Check.that(!com.hexhaki.piece.wanted.WantedRules.on(shape[0] + past, shape[1], island, shape), "well out at sea is off it"
                    + (inCell ? "" : " (another cell)"));
                long other = com.hexhaki.piece.wanted.WantedRules.island(shape[0] + com.hexhaki.piece.wanted.WantedRules.CELL, shape[1]);
                Check.that(other != island && !com.hexhaki.piece.wanted.WantedRules.on(shape[0] + com.hexhaki.piece.wanted.WantedRules.CELL, shape[1],
                    island, shape), "another island is off it");
            }
        }
        Check.that(found > 0, "islands to test on");
        Check.that(com.hexhaki.piece.wanted.WantedRules.island(-1, -1) != com.hexhaki.piece.wanted.WantedRules.island(1, 1), "cells either side of 0");
        // away: cooling, cleared after a while
        Check.that(com.hexhaki.piece.wanted.WantedRules.cooled(0) == 0.0 && com.hexhaki.piece.wanted.WantedRules.cooled(
            com.hexhaki.piece.wanted.WantedRules.CLEARS_AFTER) == 1.0, "away a while: cleared");
        Check.that(com.hexhaki.piece.wanted.WantedRules.CLEARS_AFTER >= 1200 && com.hexhaki.piece.wanted.WantedRules.CLEARS_AFTER <= 12000,
            "a while: minutes, not seconds, not hours");
        // those called on: never in front, more and sooner the hotter
        for (double yaw = -360; yaw <= 360; yaw += 7.5) {
            for (double roll = 0; roll <= 1.0; roll += 0.05) {
                double bearing = com.hexhaki.piece.wanted.WantedRules.bearing(yaw, roll);
                Check.that(com.hexhaki.piece.wanted.WantedRules.off(yaw, bearing) >= com.hexhaki.piece.wanted.WantedRules.BEHIND - 1e-6,
                    "never in front of the player (" + yaw + ", " + roll + ")");
            }
        }
        Check.that(com.hexhaki.piece.wanted.WantedRules.NEAR >= 24, "never right on top of them either");
        // 6.0.7: newcomers come from out of sight, far enough to walk in, near enough to be kept (the game lets a mob go past 128 blocks)
        Check.that(com.hexhaki.piece.wanted.WantedRules.NEAR >= 48 && com.hexhaki.piece.npc.SeaRules.PATROL_NEAR >= 48
            && com.hexhaki.piece.npc.CivilianRules.NEAR >= 32 && com.hexhaki.piece.server.Arrivals.NEAR >= 48,
            "newcomers: never placed where a player stands about");
        Check.that(com.hexhaki.piece.wanted.WantedRules.FAR < 128 && com.hexhaki.piece.npc.SeaRules.PATROL_FAR < 128
            && com.hexhaki.piece.npc.CivilianRules.FAR < 128 && com.hexhaki.piece.server.Arrivals.FAR < 128,
            "newcomers: never so far the game lets them go before they arrive");
        Check.that(com.hexhaki.piece.wanted.WantedRules.HUNTERS_RANGE >= com.hexhaki.piece.wanted.WantedRules.FAR,
            "the Marines walking in count among those hunting the player");
        Check.that(com.hexhaki.piece.server.Arrivals.VIEW >= 60.0 && com.hexhaki.piece.server.Arrivals.VIEW < 90.0,
            "out of view: wider than the game's widest view, short of behind");
        for (int s = 1; s <= 5; s++) {
            Check.that(com.hexhaki.piece.wanted.WantedRules.squad(s) >= com.hexhaki.piece.wanted.WantedRules.squad(s - 1)
                && com.hexhaki.piece.wanted.WantedRules.hunters(s) > com.hexhaki.piece.wanted.WantedRules.hunters(s - 1)
                && (s == 1 || com.hexhaki.piece.wanted.WantedRules.every(s) < com.hexhaki.piece.wanted.WantedRules.every(s - 1)), "more, sooner: " + s);
            Check.that(com.hexhaki.piece.wanted.WantedRules.hunters(s) >= com.hexhaki.piece.wanted.WantedRules.squad(s), "room for a squad");
        }
    }

    /**
     * Every kind has someone set upon and someone after them, its shouts and answers; it is put in the player's sight, not on top of them.
     */
    static void events() {
        for (com.hexhaki.piece.world.IslandEvents.Kind kind : com.hexhaki.piece.world.IslandEvents.Kind.values()) {
            int people = kind.pirates + kind.marines + kind.townsfolk;
            Check.that(people >= 2 && kind.pirates >= 1, kind + ": a pirate in it, and someone else");
            Check.that(com.hexhaki.piece.world.IslandEvents.shouts(kind).length >= 3 && com.hexhaki.piece.world.IslandEvents.answers(kind).length >= 3,
                kind + ": shouts and answers");
            for (String line : com.hexhaki.piece.world.IslandEvents.shouts(kind)) {
                Check.that(line.length() > 5 && line.length() < 90, kind + ": a shout fits a chat line");
            }
        }
        Check.that(com.hexhaki.piece.world.IslandEvents.Kind.AMBUSH.marines >= 1 && com.hexhaki.piece.world.IslandEvents.Kind.AMBUSH.pirates == 1,
            "an ambush: Marines on a pirate walking by");
        java.util.Set<com.hexhaki.piece.world.IslandEvents.Kind> seen = java.util.EnumSet.noneOf(com.hexhaki.piece.world.IslandEvents.Kind.class);
        for (double roll = 0; roll < 1.0; roll += 0.01) {
            seen.add(com.hexhaki.piece.world.IslandEvents.Kind.of(roll));
            String pick = com.hexhaki.piece.world.IslandEvents.pick(com.hexhaki.piece.world.IslandEvents.shouts(
                com.hexhaki.piece.world.IslandEvents.Kind.RIVALS), roll);
            Check.that(pick != null, "a shout for every roll");
            for (double yaw = -180; yaw <= 180; yaw += 15) {
                double bearing = com.hexhaki.piece.world.IslandEvents.bearing(yaw, roll);
                Check.that(com.hexhaki.piece.wanted.WantedRules.off(yaw, bearing) <= com.hexhaki.piece.world.IslandEvents.SIDE + 1e-6,
                    "in the player's sight");
            }
        }
        Check.that(seen.size() == com.hexhaki.piece.world.IslandEvents.Kind.values().length, "every kind comes");
        Check.that(com.hexhaki.piece.world.IslandEvents.NEAR >= 12 && com.hexhaki.piece.world.IslandEvents.FAR > com.hexhaki.piece.world.IslandEvents.NEAR
            && com.hexhaki.piece.world.IslandEvents.HEARD > com.hexhaki.piece.world.IslandEvents.FAR, "near enough to see and hear, not on top of them");
    }

    /**
     * The villages (tools/village3_build.py, from kogtyv-Towny and Village, MIT): a European town (hexhaki:sea_village) on any biome and
     * a Greek village (hexhaki:sea_village_greece) on the warm ones, the warm ones taking the Greek village first; both jigsaws of the
     * pack's squares, grown deep enough for the houses' frames and kept to an island's size; every pool names pieces, pools and processor
     * lists that are there; every piece is a structure as the game saves one, with no villager, no dropped item and nothing left in the
     * pack's old names; every square has its shipwright, cook and innkeeper, every shop with a smoker its cook; HexPiece's people stand
     * on the villagers' spots and stay; the pack's licence ships with it and the home page and the credits name it and its author.
     * VillageGround: open sea, a coast and a river's valley are refused; an island's heart is taken.
     */
    static void villages() {
        String data = "src/main/resources/data/hexhaki/";
        String ns = "hexhaki:village3/";
        try {
            String europe = read(data + "worldgen/structure/sea_village.json");
            Check.that(europe.contains("\"minecraft:jigsaw\"") && europe.contains("\"" + ns + "europe/europe_small/centers\"")
                && europe.contains("\"#hexhaki:has_structure/sea_village\"") && europe.contains("\"size\": 7")
                && europe.contains("\"max_distance_from_center\": 96") && europe.contains("\"absolute\": -8"),
                "the European town: its squares, seven deep, reaching 96 (its houses' frames are 120 tall from 33 under the street)");
            String greece = read(data + "worldgen/structure/sea_village_greece.json");
            Check.that(greece.contains("\"minecraft:jigsaw\"") && greece.contains("\"" + ns + "greece/village/centers\"")
                && greece.contains("\"#hexhaki:has_structure/sea_village_greece\"") && greece.contains("\"size\": 6")
                && greece.contains("\"max_distance_from_center\": 64"), "the Greek village: its squares, six deep, an island's size");
            Check.that(read(data + "tags/worldgen/biome/has_structure/sea_village.json").contains("#minecraft:is_overworld"),
                "the European town: any biome of the overworld (the ground decides)");
            String warm = read(data + "tags/worldgen/biome/has_structure/sea_village_greece.json");
            Check.that(warm.contains("minecraft:desert") && warm.contains("minecraft:savanna") && warm.contains("minecraft:beach")
                && warm.contains("\"required\": false"), "the Greek village: the warm biomes (a biome mod's hot ones if Forge names them)");
            String set = read(data + "worldgen/structure_set/sea_villages.json");
            java.util.regex.Matcher w = java.util.regex.Pattern.compile("\"hexhaki:sea_village_greece\",\\s*\"weight\": (\\d+)").matcher(set);
            java.util.regex.Matcher w2 = java.util.regex.Pattern.compile("\"hexhaki:sea_village\",\\s*\"weight\": (\\d+)").matcher(set);
            Check.that(set.contains("minecraft:random_spread") && w.find() && w2.find()
                && Integer.parseInt(w.group(1)) >= 50 * Integer.parseInt(w2.group(1)), "placed by chance, the Greek village first where it may be");
            Check.that(com.hexhaki.piece.world.VillageGround.VILLAGES.contains("hexhaki:sea_village")
                && com.hexhaki.piece.world.VillageGround.VILLAGES.contains("hexhaki:sea_village_greece"), "both kept off the sea");
            java.util.Set<String> poolNames = new java.util.HashSet<>();
            java.util.List<java.io.File> poolFiles = files(new java.io.File(data + "worldgen/template_pool/village3"));
            java.nio.file.Path poolRoot = java.nio.file.Path.of(data + "worldgen/template_pool/village3");
            for (java.io.File f : poolFiles) {
                poolNames.add(ns + poolRoot.relativize(f.toPath()).toString().replace('\\', '/').replace(".json", ""));
            }
            for (String need : new String[] {"europe/europe_small/centers", "greece/village/centers", "people"}) {
                Check.that(poolNames.contains(ns + need), "the pool " + need + " is there");
            }
            java.util.regex.Pattern ref = java.util.regex.Pattern.compile("\"(hexhaki:village3/[a-z0-9_/]+)\"");
            int named = 0;
            for (java.io.File f : poolFiles) {
                String text = read(f.getPath());
                Check.that(!text.contains("minecraft:village/"), f.getName() + ": nothing in the pack's old names");
                java.util.regex.Matcher m = ref.matcher(text);
                while (m.find()) {
                    String name = m.group(1).substring(ns.length());
                    boolean piece = new java.io.File(data + "structures/village3/" + name + ".nbt").isFile();
                    boolean processor = new java.io.File(data + "worldgen/processor_list/village3/" + name + ".json").isFile();
                    Check.that(piece || processor || poolNames.contains(m.group(1)), f.getName() + " names what is there: " + m.group(1));
                    named += piece ? 1 : 0;
                }
            }
            Check.that(named >= 600, "the villages' pieces named by their pools (" + named + ")");
            String people = read(data + "worldgen/template_pool/village3/people.json");
            Check.that(people.contains("minecraft:empty_pool_element") && people.contains(ns + "people/pirate")
                && people.contains(ns + "people/townsperson_0"), "the villagers' spots: townsfolk, pirates, some left empty");
            java.io.File root = new java.io.File(data + "structures/village3");
            java.util.regex.Pattern villager = java.util.regex.Pattern.compile("minecraft:(villager|item)(?![_a-z])");
            java.util.regex.Pattern jigsawPool = java.util.regex.Pattern.compile("hexhaki:village3/[a-z0-9_/]+");
            int squares = 0;
            int shops = 0;
            for (java.io.File f : files(root)) {
                String inside = gunzip(f);
                String rel = root.toPath().relativize(f.toPath()).toString().replace('\\', '/');
                Check.that(inside.contains("DataVersion") && inside.contains("palette") && inside.contains("blocks"), rel + ": a structure file");
                Check.that(!villager.matcher(inside).find(), rel + ": no villager, no dropped item");
                Check.that(!inside.contains("minecraft:village/"), rel + ": nothing in the pack's old names");
                java.util.regex.Matcher pools = jigsawPool.matcher(inside);
                while (pools.find()) {
                    Check.that(poolNames.contains(pools.group()), rel + "'s jigsaw names a pool that is there: " + pools.group());
                }
                if (inside.contains("hexhaki:civilian") || inside.contains("hexhaki:pirate")) {
                    Check.that(inside.contains("HexPieceStays"), rel + ": its people stay");
                }
                if (rel.contains("/center/") || rel.contains("/centers/")) {
                    squares++;
                    int n = inside.split("hexhaki:civilian", -1).length - 1;
                    Check.that(n >= 3, rel + ": its shipwright, its cook and its innkeeper (" + n + ")");
                }
                if (rel.contains("/shop") && inside.contains("minecraft:smoker")) {
                    shops++;
                    Check.that(inside.contains("hexhaki:civilian"), rel + ": its cook by the smokers");
                }
            }
            Check.that(squares == 7 && shops >= 10, "the squares (" + squares + ") and the cooks' shops (" + shops + ")");
            for (String l : new String[] {"k_tav_LICENSE.txt", "k_tav_SOURCE.txt", "k_tav_README.txt", "CHANGES.txt"}) {
                Check.that(new java.io.File(data + "licenses/village3/" + l).isFile(), "the pack's licence ships: " + l);
            }
            Check.that(read(data + "licenses/village3/k_tav_LICENSE.txt").contains("MIT License")
                && read(data + "licenses/village3/k_tav_LICENSE.txt").contains("kogtyv"), "its MIT licence and its copyright");
            for (String page : new String[] {"README.md", "CREDITS.md"}) {
                String text = read(page);
                Check.that(text.contains("kogtyv") && text.contains("https://modrinth.com/mod/kogtyv-tav") && text.contains("MIT"),
                    page + " names the villages' source, its author and its licence");
            }
        } catch (java.io.IOException failure) {
            Check.that(false, "the villages' files read: " + failure);
        }
        // the structure set's spread as VillageGround works it out
        try {
            String set = read(data + "worldgen/structure_set/sea_villages.json");
            Check.that(set.contains("\"spacing\": " + com.hexhaki.piece.world.VillageGround.SPACING)
                && set.contains("\"separation\": " + com.hexhaki.piece.world.VillageGround.SEPARATION)
                && set.contains("\"salt\": " + com.hexhaki.piece.world.VillageGround.SALT), "VillageGround's spread is the structure set's");
        } catch (java.io.IOException failure) {
            Check.that(false, "the structure set reads: " + failure);
        }
        for (int rx = -40; rx <= 40; rx += 7) {
            for (int rz = -40; rz <= 40; rz += 9) {
                int[] c = com.hexhaki.piece.world.VillageGround.tried(rx, rz, 5L);
                int s0 = com.hexhaki.piece.world.VillageGround.SPACING;
                int span = s0 - com.hexhaki.piece.world.VillageGround.SEPARATION;
                Check.that(c[0] >= rx * s0 && c[0] < rx * s0 + span && c[1] >= rz * s0 && c[1] < rz * s0 + span,
                    "a region's tried chunk lies in its region, clear of the next");
            }
        }
        // one village to an island, at its heart: of worlds of seeds 1 to 3, every island's chosen start dry all round and on that
        // island, the only start of the island allowed, a good share of the islands holding one; never at sea
        int islands = 0;
        int held = 0;
        for (long seed = 1L; seed <= 3L; seed++) {
            for (int ci = -2; ci <= 2; ci++) {
                for (int cj = -2; cj <= 2; cj++) {
                    double[] is = com.hexhaki.piece.world.IslandField.held(ci, cj, seed);
                    if (is == null) {
                        continue;
                    }
                    islands++;
                    int[] c = com.hexhaki.piece.world.VillageGround.chosen(is[0], is[1], seed);
                    if (c == null) {
                        continue;
                    }
                    held++;
                    Check.that(com.hexhaki.piece.world.VillageGround.dry(c[0] * 16.0, c[1] * 16.0, seed), "its start dry all round");
                    for (double r : com.hexhaki.piece.world.VillageGround.RINGS) {
                        Check.that(com.hexhaki.piece.treasure.TreasureRules.ground(c[0] * 16.0 - r, c[1] * 16.0, seed), "dry out to its rings");
                    }
                    double[] on = com.hexhaki.piece.world.VillageGround.island(c[0] * 16.0, c[1] * 16.0, seed);
                    Check.that(on != null && on[6] == ci && on[7] == cj, "its start on its own island");
                    Check.that(com.hexhaki.piece.world.VillageGround.allowed(c[0], c[1], seed), "its start allowed");
                    int[] again = com.hexhaki.piece.world.VillageGround.chosen(c[0] * 16.0 + 40.0, c[1] * 16.0 - 30.0, seed);
                    Check.that(again != null && again[0] == c[0] && again[1] == c[1], "the island's start the same from anywhere on it");
                    int s0 = com.hexhaki.piece.world.VillageGround.SPACING;
                    for (int dx = -3; dx <= 3; dx++) {
                        for (int dz = -3; dz <= 3; dz++) {
                            int[] other = com.hexhaki.piece.world.VillageGround.tried(Math.floorDiv(c[0], s0) + dx, Math.floorDiv(c[1], s0) + dz, seed);
                            if (other[0] != c[0] || other[1] != c[1]) {
                                Check.that(!com.hexhaki.piece.world.VillageGround.allowed(other[0], other[1], seed)
                                    || com.hexhaki.piece.world.VillageGround.island(other[0] * 16.0, other[1] * 16.0, seed)[6] != ci
                                    || com.hexhaki.piece.world.VillageGround.island(other[0] * 16.0, other[1] * 16.0, seed)[7] != cj,
                                    "no second village on the island");
                            }
                        }
                    }
                }
            }
        }
        int sea = 0;
        for (int i = 0; i < 400; i++) {
            double x = (i % 20) * 431.0 - 4000.0;
            double z = (i / 20) * 433.0 - 4000.0;
            if (com.hexhaki.piece.world.IslandField.field(x, z, 1L) < com.hexhaki.piece.world.IslandField.COAST) {
                sea++;
                Check.that(com.hexhaki.piece.world.VillageGround.island(x, z, 1L) == null && !com.hexhaki.piece.world.VillageGround.dry(x, z, 1L)
                    && !com.hexhaki.piece.world.VillageGround.allowed((int) Math.floor(x / 16.0), (int) Math.floor(z / 16.0), 1L), "never on the sea");
            }
        }
        Check.that(islands > 30 && held * 100 > islands * 35 && held < islands && sea > 300,
            "villages on the islands, one to an island (" + held + " of " + islands + " islands), none at sea");
    }

    /** Every file under a directory (none if it is not there). */
    static java.util.List<java.io.File> files(java.io.File root) {
        java.util.List<java.io.File> out = new java.util.ArrayList<>();
        java.util.ArrayDeque<java.io.File> walk = new java.util.ArrayDeque<>(java.util.List.of(root));
        while (!walk.isEmpty()) {
            java.io.File[] inside = walk.pop().listFiles();
            for (java.io.File f : inside == null ? new java.io.File[0] : inside) {
                if (f.isDirectory()) {
                    walk.push(f);
                } else {
                    out.add(f);
                }
            }
        }
        out.sort(null);
        return out;
    }

    static String gunzip(java.io.File f) throws java.io.IOException {
        try (java.util.zip.GZIPInputStream in = new java.util.zip.GZIPInputStream(new java.io.FileInputStream(f))) {
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.ISO_8859_1);
        }
    }

    static String read(String path) throws java.io.IOException {
        return new String(java.nio.file.Files.readAllBytes(java.nio.file.Path.of(path)), java.nio.charset.StandardCharsets.UTF_8);
    }

    /**
     * The poster's days, the seagull's flight, the poster's sheet.
     */
    static void posters() {
        Check.that(com.hexhaki.piece.wanted.BountyPosting.day(0) == 0 && com.hexhaki.piece.wanted.BountyPosting.day(23_999) == 0
            && com.hexhaki.piece.wanted.BountyPosting.day(24_000) == 1, "a day is 24,000 ticks");
        Check.that(!com.hexhaki.piece.wanted.BountyPosting.due(4, 0, 9, 1) && com.hexhaki.piece.wanted.BountyPosting.due(5, 0, 9, 1)
            && !com.hexhaki.piece.wanted.BountyPosting.due(9, 0, 9, 9), "a poster every five days, and only when the bounty changed");
        Check.that(com.hexhaki.piece.wanted.BountyPosting.due(0, 0, 2_500_000L, 0) && !com.hexhaki.piece.wanted.BountyPosting.due(9, 0, 0, 0),
            "the first bounty is published at once, never saved up for days");
        java.util.Map<String, com.hexhaki.piece.wanted.BountyTally.Sum> tally = new java.util.HashMap<>();
        Check.that(com.hexhaki.piece.wanted.BountyTally.told(tally, 0L).isEmpty(), "nothing done, nothing said");
        Check.that(com.hexhaki.piece.wanted.BountyTally.told(tally, 5L).equals("for older deeds"), "a rise nobody counted is older deeds'");
        tally.put(com.hexhaki.piece.wanted.BountyTally.rank(0), new com.hexhaki.piece.wanted.BountyTally.Sum(30, 75_000_000L));
        tally.put(com.hexhaki.piece.wanted.BountyTally.rank(5), new com.hexhaki.piece.wanted.BountyTally.Sum(1, 120_000_000L));
        tally.put(com.hexhaki.piece.wanted.BountyTally.rank(1), new com.hexhaki.piece.wanted.BountyTally.Sum(2, 10_000_000L));
        Check.that(com.hexhaki.piece.wanted.BountyTally.told(tally, 0L).equals("for a vice admiral, 30 recruits and 2 seamen"),
            "a poster says what it is for, the greatest first: " + com.hexhaki.piece.wanted.BountyTally.told(tally, 0L));
        Check.that(com.hexhaki.piece.wanted.BountyTally.told(tally, 205_000_000L).equals("for a vice admiral, 30 recruits and 2 seamen")
            && com.hexhaki.piece.wanted.BountyTally.told(tally, 205_000_001L).equals("for a vice admiral, 30 recruits, 2 seamen and older deeds"),
            "what the counted deeds do not explain is older deeds'");
        tally.put(com.hexhaki.piece.wanted.BountyTally.ADMIRAL, new com.hexhaki.piece.wanted.BountyTally.Sum(1, 400_000_000L));
        tally.put(com.hexhaki.piece.wanted.BountyTally.FOLK, new com.hexhaki.piece.wanted.BountyTally.Sum(3, 3_000_000L));
        Check.that(com.hexhaki.piece.wanted.BountyTally.told(tally, 0L).equals("for an admiral beaten back, a vice admiral, 30 recruits, 2 seamen and more"),
            "and no more than four kinds: " + com.hexhaki.piece.wanted.BountyTally.told(tally, 0L));
        Check.that(com.hexhaki.piece.wanted.BountyPosting.daysLeft(3, 0) == 2 && com.hexhaki.piece.wanted.BountyPosting.daysLeft(8, 0) == 0,
            "the days left");
        for (long seed : new long[] {1L, 77L, -5L, 123456789L}) {
            double[] over = com.hexhaki.piece.wanted.GullFlight.at(com.hexhaki.piece.wanted.GullFlight.DROP, seed);
            Check.that(Math.hypot(over[0], over[2]) < 1.0 && Math.abs(over[1] - com.hexhaki.piece.wanted.GullFlight.OVER) < 1.0e-9,
                "it passes right over the player at the drop (" + seed + ")");
            double[] start = com.hexhaki.piece.wanted.GullFlight.at(0, seed);
            double[] end = com.hexhaki.piece.wanted.GullFlight.at(com.hexhaki.piece.wanted.GullFlight.FLIGHT, seed);
            Check.that(Math.hypot(start[0], start[2]) > 25 && Math.hypot(end[0], end[2]) > 25 && start[1] > over[1] && end[1] > start[1],
                "it comes from far off and high, and flies on, climbing");
            Check.that(start[0] * end[0] + start[2] * end[2] < 0, "it crosses: in on one side, out on the other");
        }
        Check.that(com.hexhaki.piece.wanted.GullFlight.alpha(com.hexhaki.piece.wanted.GullFlight.FLIGHT) == 0.0
            && com.hexhaki.piece.wanted.GullFlight.alpha(com.hexhaki.piece.wanted.GullFlight.DROP) == 1.0, "solid over the player, gone at the end");
        Check.that(com.hexhaki.piece.wanted.GullFlight.holding(10) && !com.hexhaki.piece.wanted.GullFlight.holding(60), "the poster let go at the drop");
        // The layout: WANTED, the name in capitals, the bounty with its dash, the rank, MARINE; everything on the paper
        for (String[] c : new String[][] {{"HexB1t", "152000000", "Super-Nova"}, {"Monkey_D_Explorer", "5564800000", "King Of The Pirates"},
            {"Al", "0", "Grunt"}}) {
            com.hexhaki.piece.wanted.PosterSheet.Sheet sheet = com.hexhaki.piece.wanted.PosterSheet.of(c[0], Long.parseLong(c[1]), c[2], false);
            String all = sheet.texts().stream().map(com.hexhaki.piece.wanted.PosterSheet.Text::text).reduce("", (a, b) -> a + "|" + b);
            Check.that(sheet.texts().get(0).text().equals("WANTED") && all.contains(c[0].toUpperCase(java.util.Locale.ROOT))
                && all.contains(com.hexhaki.piece.PieceRules.berries(Long.parseLong(c[1])) + "-") && all.contains("MARINE")
                && all.replace("|", " ").contains(c[2].toUpperCase(java.util.Locale.ROOT)), "the poster's words: " + all);
            for (com.hexhaki.piece.wanted.PosterSheet.Rect r : sheet.rects()) {
                Check.that(r.x0() >= com.hexhaki.piece.wanted.PosterSheet.LEFT && r.x1() <= com.hexhaki.piece.wanted.PosterSheet.RIGHT
                    && r.y0() >= com.hexhaki.piece.wanted.PosterSheet.LOW - 2 && r.y1() <= com.hexhaki.piece.wanted.PosterSheet.HIGH, "on the paper");
            }
            for (com.hexhaki.piece.wanted.PosterSheet.Text t : sheet.texts()) {
                float w = com.hexhaki.piece.wanted.PosterSheet.width(t.text()) * t.sx();
                Check.that(t.left() >= com.hexhaki.piece.wanted.PosterSheet.LEFT + 2 && t.left() + w <= com.hexhaki.piece.wanted.PosterSheet.RIGHT - 2,
                    "a line within the paper: " + t.text());
            }
        }
        Check.that(com.hexhaki.piece.wanted.BountyPosting.rankUp(9_000_000L, 12_000_000L, com.hexhaki.piece.career.CareerRules.Deeds.NONE)
            && !com.hexhaki.piece.wanted.BountyPosting.rankUp(12_000_000L, 18_000_000L, com.hexhaki.piece.career.CareerRules.Deeds.NONE)
            && !com.hexhaki.piece.wanted.BountyPosting.rankUp(90_000_000L, 3_000_000_000L, com.hexhaki.piece.career.CareerRules.Deeds.NONE),
            "a poster only on a rank up, and a sum without the deeds is none");
    }
}
