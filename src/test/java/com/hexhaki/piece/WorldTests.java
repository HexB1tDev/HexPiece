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
        wanted();
        events();
        villages();
        posters();
        Check.done("WorldTests");
    }

    /**
     * 3.9.5 (the owner: "the islands are way too fucking close, sometimes merged together"): the placed islands (world/IslandField) are
     * never closer, coast to coast, than twice the gap (each island's furthest reach, lobes and shelf included, held off its neighbours);
     * the sea between is open sea; some cells have none; the land is a small share; the field stays within its bounds.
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
     * 4.2.9 (the owner: "a wanted system like in GTA with like the stars ... if you get away from the island that you're currently hunted
     * on, like leave for a while and then come back, it's fine. If not, the marine just appear, not directly in front of the player"): the
     * stars by heat, the islands, the cooling away, the reinforcements never in front of the player and more the more stars.
     */
    static void wanted() {
        Check.that(com.hexhaki.piece.wanted.WantedRules.stars(0) == 0, "no crime, no star");
        int heat = 0;
        heat = com.hexhaki.piece.wanted.WantedRules.add(heat, com.hexhaki.piece.wanted.WantedRules.Crime.STRUCK_MARINE);
        Check.that(com.hexhaki.piece.wanted.WantedRules.stars(heat) == 1, "the first crime: a star");
        heat = com.hexhaki.piece.wanted.WantedRules.add(heat, com.hexhaki.piece.wanted.WantedRules.Crime.KILLED_MARINE);
        Check.that(com.hexhaki.piece.wanted.WantedRules.stars(heat) == 2, "a Marine killed: another");
        for (int i = 0; i < 20; i++) {
            heat = com.hexhaki.piece.wanted.WantedRules.add(heat, com.hexhaki.piece.wanted.WantedRules.Crime.KILLED_CHILD);
        }
        Check.that(heat == com.hexhaki.piece.wanted.WantedRules.MOST && com.hexhaki.piece.wanted.WantedRules.stars(heat) == 5, "five stars at most");
        Check.that(com.hexhaki.piece.wanted.WantedRules.Crime.killedMarine(2).heat > com.hexhaki.piece.wanted.WantedRules.Crime.killedMarine(0).heat,
            "a captain killed weighs more");
        for (int s = 0; s <= 5; s++) {
            Check.that(com.hexhaki.piece.wanted.WantedRules.stars(com.hexhaki.piece.wanted.WantedRules.heatOf(s)) == s, "the command's stars: " + s);
        }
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
        // reinforcements: never in front, more and sooner the more stars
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
        Check.that(com.hexhaki.piece.wanted.WantedRules.rank(1, 0) == 0 && com.hexhaki.piece.wanted.WantedRules.rank(2, 0) == 1
            && com.hexhaki.piece.wanted.WantedRules.rank(4, 0) == 2 && com.hexhaki.piece.wanted.WantedRules.rank(5, 5) == 0, "captains lead at four stars");
    }

    /**
     * 4.3.0 (the owner: "random events in the island ... a pirate or a marine can be like killing a pirate that was like walking by"): every
     * kind has someone set upon and someone after them, its shouts and answers; it is put in the player's sight, not on top of them.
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
            "the owner's own: Marines on a pirate walking by");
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
     * 5.5.0, Village 2.0 (the owner: "get a proper fishing village, multiple of them from the internet, and place them on the islands.
     * Never on the water, always on islands. Doesn't matter the biome ... NPCs will inhabit these villages. There should be bars ... They
     * should be booming"): tools/village2_build.py's villages. The structure is a jigsaw of our town centres, deep enough to grow (6), on
     * every overworld biome (the ground, not the biome, keeps it off the sea: world/VillageGround); every pool names pieces and processors
     * that are there; every piece is a structure as the game saves one, naming no other mod; every town centre has its shipwright and
     * its main street; the main street has its tavern and its kitchen; the tavern has its bar and its innkeeper and pirates; the kitchen
     * its range and its cook; people are only ours, and stay; the packs' licences ship with them. VillageGround: open sea, a coast and a
     * river's valley are refused; an island's heart is taken.
     */
    static void villages() {
        String data = "src/main/resources/data/hexhaki/";
        try {
            String structure = read(data + "worldgen/structure/sea_village.json");
            Check.that(structure.contains("\"minecraft:jigsaw\"") && structure.contains("\"hexhaki:village2/town_centers\"")
                && structure.contains("\"#hexhaki:has_structure/sea_village\"") && structure.contains("\"size\": 6"),
                "the village structure: our town centres, grown six deep, on our biomes");
            Check.that(read(data + "tags/worldgen/biome/has_structure/sea_village.json").contains("#minecraft:is_overworld"),
                "any biome of the overworld (the ground decides)");
            String set = read(data + "worldgen/structure_set/sea_villages.json");
            Check.that(set.contains("\"hexhaki:sea_village\"") && set.contains("minecraft:random_spread"), "placed by chance");
            java.io.File pools = new java.io.File(data + "worldgen/template_pool/village2");
            java.util.Set<String> poolNames = new java.util.HashSet<>();
            for (java.io.File f : java.util.Objects.requireNonNull(pools.listFiles())) {
                poolNames.add("hexhaki:village2/" + f.getName().replace(".json", ""));
            }
            for (String need : new String[] {"town_centers", "streets", "houses", "terminators", "decor", "people", "shipwright",
                "main_street", "tavern", "kitchen"}) {
                Check.that(poolNames.contains("hexhaki:village2/" + need), "the pool " + need + " is there");
            }
            java.util.regex.Pattern ref = java.util.regex.Pattern.compile("\"(hexhaki:village2/[a-z0-9_/]+)\"");
            int pieces = 0;
            for (java.io.File f : java.util.Objects.requireNonNull(pools.listFiles())) {
                String text = read(f.getPath());
                Check.that(!text.contains("repurposed_structures") && !text.contains("fisherman_house"), f.getName() + ": no other mod named");
                java.util.regex.Matcher m = ref.matcher(text);
                while (m.find()) {
                    String name = m.group(1).substring("hexhaki:village2/".length());
                    boolean piece = new java.io.File(data + "structures/village2/" + name + ".nbt").isFile();
                    boolean processor = new java.io.File(data + "worldgen/processor_list/village2/" + name + ".json").isFile();
                    Check.that(piece || processor || poolNames.contains(m.group(1)), f.getName() + " names what is there: " + m.group(1));
                    pieces += piece ? 1 : 0;
                }
            }
            Check.that(pieces >= 60, "the villages' pieces (" + pieces + ")");
            java.io.File root = new java.io.File(data + "structures/village2");
            int townCentres = 0;
            java.util.List<java.io.File> files = new java.util.ArrayList<>();
            java.util.ArrayDeque<java.io.File> walk = new java.util.ArrayDeque<>(java.util.List.of(root));
            while (!walk.isEmpty()) {
                for (java.io.File f : java.util.Objects.requireNonNull(walk.pop().listFiles())) {
                    if (f.isDirectory()) {
                        walk.push(f);
                    } else {
                        files.add(f);
                    }
                }
            }
            for (java.io.File f : files) {
                String inside = gunzip(f);
                String rel = root.toPath().relativize(f.toPath()).toString();
                Check.that(inside.contains("DataVersion") && inside.contains("palette") && inside.contains("blocks"), rel + ": a structure file");
                Check.that(!inside.contains("repurposed_structures") && !inside.contains("fisherman_house"), rel + ": no other mod named");
                Check.that(!inside.contains("minecraft:villager") && !inside.contains("minecraft:item_frame"), rel + ": no villagers, no frames");
                java.util.regex.Matcher pools2 = java.util.regex.Pattern.compile("hexhaki:village2/[a-z0-9_]+").matcher(inside);
                while (pools2.find()) {
                    Check.that(poolNames.contains(pools2.group()) || new java.io.File(data + "structures/village2/"
                        + pools2.group().substring("hexhaki:village2/".length()) + ".nbt").isFile(), rel + "'s jigsaw names a pool: " + pools2.group());
                }
                if (rel.startsWith("town_centers")) {
                    townCentres++;
                    Check.that(inside.contains("hexhaki:village2/shipwright") && inside.contains("hexhaki:village2/main_street"),
                        rel + ": its shipwright and its main street");
                }
                if (inside.contains("hexhaki:civilian") || inside.contains("hexhaki:pirate")) {
                    Check.that(inside.contains("HexPieceStays"), rel + ": its people stay");
                }
            }
            Check.that(townCentres >= 3, "town centres (" + townCentres + ")");
            String main = gunzip(new java.io.File(data + "structures/village2/streets/main_street.nbt"));
            Check.that(main.contains("hexhaki:village2/tavern") && main.contains("hexhaki:village2/kitchen"), "the main street: a tavern, a kitchen");
            String tavern = gunzip(new java.io.File(data + "structures/village2/houses/tavern.nbt"));
            Check.that(tavern.contains("minecraft:barrel") && tavern.contains("minecraft:brewing_stand") && tavern.contains("hexhaki:pirate")
                && tavern.contains("hexhaki:civilian") && tavern.contains("minecraft:building_entrance"), "the tavern: its bar, its innkeeper, pirates");
            String kitchen = gunzip(new java.io.File(data + "structures/village2/houses/kitchen.nbt"));
            Check.that(kitchen.contains("minecraft:smoker") && kitchen.contains("minecraft:furnace") && kitchen.contains("hexhaki:civilian")
                && kitchen.contains("minecraft:building_entrance"), "the kitchen: its range, its cook");
            for (String l : new String[] {"repurposed_structures_LICENSE.txt", "fishermans_coast_LICENSE.txt", "fishermans_coast_NOTICE.txt",
                "CHANGES.txt"}) {
                Check.that(new java.io.File(data + "licenses/village2/" + l).isFile(), "the packs' licences ship: " + l);
            }
        } catch (java.io.IOException failure) {
            Check.that(false, "the villages' files read: " + failure);
        }
        // the ground: open sea, a coast and a river's valley refused; an island's heart taken (a world of seed 1)
        long seed = 1L;
        int taken = 0;
        int sea = 0;
        for (int i = 0; i < 400; i++) {
            double x = (i % 20) * 431.0 - 4000.0;
            double z = (i / 20) * 433.0 - 4000.0;
            boolean dry = com.hexhaki.piece.world.VillageGround.dry(x, z, seed);
            if (dry) {
                taken++;
                for (double r : com.hexhaki.piece.world.VillageGround.RINGS) {
                    Check.that(com.hexhaki.piece.treasure.TreasureRules.ground(x + r, z, seed), "a village's heart is dry out to its rings");
                }
            }
            if (com.hexhaki.piece.world.IslandField.field(x, z, seed) < com.hexhaki.piece.world.IslandField.COAST) {
                sea++;
                Check.that(!dry, "never on the sea");
            }
        }
        Check.that(taken > 5 && sea > 100, "villages on the islands, none at sea (" + taken + " taken, " + sea + " at sea)");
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
     * 4.5.2 (the owner: "it only gets updated every 5 minecraft day cycles, when it does a wanted poster is dropped from a seagull that
     * flies over the player then disappears"): the poster's days, the seagull's flight, the poster's sheet.
     */
    static void posters() {
        Check.that(com.hexhaki.piece.wanted.BountyPosting.day(0) == 0 && com.hexhaki.piece.wanted.BountyPosting.day(23_999) == 0
            && com.hexhaki.piece.wanted.BountyPosting.day(24_000) == 1, "a day is 24,000 ticks");
        Check.that(!com.hexhaki.piece.wanted.BountyPosting.due(4, 0, 9, 1) && com.hexhaki.piece.wanted.BountyPosting.due(5, 0, 9, 1)
            && !com.hexhaki.piece.wanted.BountyPosting.due(9, 0, 9, 9), "a poster every five days, and only when the bounty changed");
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
        // 4.6.2: the owner's layout: WANTED, the name in capitals, the bounty with its dash, the rank, MARINE; everything on the paper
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
        Check.that(com.hexhaki.piece.wanted.BountyPosting.rankUp(9_000_000L, 12_000_000L)
            && !com.hexhaki.piece.wanted.BountyPosting.rankUp(12_000_000L, 18_000_000L), "a poster only on a rank up");
    }
}
