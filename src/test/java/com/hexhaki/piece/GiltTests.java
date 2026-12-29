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

import com.hexhaki.piece.ruin.Carving;
import com.hexhaki.piece.ruin.Find;
import com.hexhaki.piece.ruin.Gilt;
import com.hexhaki.piece.ruin.Groundwork;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.town.House;
import com.hexhaki.piece.town.OldTown;
import com.hexhaki.piece.town.Works;
import com.hexhaki.piece.wayside.Wayside;
import com.hexhaki.piece.world.KeepGilt;
import com.hexhaki.piece.world.Strongholds;
import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

/** Nobody grows rich on a statue: nothing dear stands open in the world, and what was put up in gold itself is gone through without touching a player's own. */
public final class GiltTests {
    private static final String RES = "src/main/resources/";

    public static void main(String[] args) throws Exception {
        states();
        finds();
        others();
        keeps();
        files();
        server();
        Check.done("GiltTests");
    }

    private static String name(String state) {
        int cut = state.indexOf('[');
        return cut < 0 ? state : state.substring(0, cut);
    }

    private static void states() {
        for (String dear : new String[] {"minecraft:gold_block", "minecraft:raw_gold_block", "minecraft:copper_block", "minecraft:waxed_oxidized_copper", "minecraft:weathered_copper", "minecraft:coal_block"}) {
            Check.that(Gilt.dear(dear) && !Gilt.dear(Gilt.of(dear)) && Gilt.of(Gilt.of(dear)).equals(Gilt.of(dear)), dear + " becomes " + Gilt.of(dear));
        }
        Check.that(Gilt.dear("minecraft:diamond_block") && Gilt.dear("minecraft:deepslate_gold_ore") && !Gilt.dear("minecraft:stone") && !Gilt.dear("minecraft:waxed_oxidized_cut_copper"), "what is dear");
        Check.that(Gilt.LEAF.equals(Gilt.instead("minecraft:gold_block", "minecraft:gold_block")) && Gilt.WORN.equals(Gilt.instead("minecraft:raw_gold_block", "minecraft:gold_block")), "gold in its own place");
        Check.that(Gilt.instead("minecraft:gold_block", "minecraft:stone") == null && Gilt.instead("minecraft:gold_block", "minecraft:coal_block") == null, "somebody's gold stays gold");
        Check.that(Gilt.instead("minecraft:stone", "minecraft:gold_block") == null && Gilt.instead(Gilt.LEAF, "minecraft:gold_block") == null && Gilt.instead("minecraft:diamond_block", "minecraft:gold_block") == null,
            "what was taken, done or built there since stays as it is");
    }

    /** What of {@code c} is dear, as it is set into the world. */
    private static Set<String> dear(Carving c) {
        Set<String> out = new HashSet<>();
        for (int x = c.x0; x < c.x0 + c.nx; x++) {
            for (int y = c.y0; y < c.y0 + c.ny; y++) {
                for (int z = c.z0; z < c.z0 + c.nz; z++) {
                    String s = c.block(x, y, z);
                    if (!s.isEmpty() && !s.startsWith("#") && Gilt.dear(name(s))) {
                        out.add(name(s));
                    }
                }
            }
        }
        return out;
    }

    private static void finds() {
        List<String> bad = java.util.Collections.synchronizedList(new ArrayList<>());
        int[] gold = new int[Find.values().length];
        IntStream.range(0, Find.values().length).parallel().forEach(k -> {
            Find f = Find.values()[k];
            for (long seed : f.vault() ? new long[] {5} : new long[] {5, 77}) {
                Carving c = f.carve(seed);
                if (!f.vault() && !dear(c).isEmpty()) {
                    bad.add(f + " " + dear(c));
                }
                // as it was put up in gold itself, then gone through: block for block what it is put up as now
                OldWorld.Site site = new OldWorld.Site(f, seed, 100, 70, -40, k & 3, new int[] {0, 0, 1, 1}, OldWorld.STANDS);
                Map<String, String> world = new HashMap<>();
                List<String> places = new ArrayList<>();
                for (int x = c.x0; x < c.x0 + c.nx; x++) {
                    for (int y = c.y0; y < c.y0 + c.ny; y++) {
                        for (int z = c.z0; z < c.z0 + c.nz; z++) {
                            String meant = c.meant(x, y, z);
                            if (!meant.isEmpty() && !Gilt.of(meant).equals(meant)) {
                                gold[k]++;
                                String at = (site.x + OldWorld.turnX(site.turn, x, z)) + " " + (site.y + y) + " " + (site.z + OldWorld.turnZ(site.turn, x, z));
                                places.add(at);
                                world.put(at, places.size() == 1 ? "minecraft:oak_planks" : meant);
                                if (!f.vault() && !Gilt.of(meant).equals(c.block(x, y, z))) {
                                    bad.add(f + ": " + meant + " and " + c.block(x, y, z));
                                }
                            }
                        }
                    }
                }
                if (f.vault()) {
                    if (places.isEmpty()) {
                        bad.add(f + ": a vault without its gold");
                    }
                    continue;
                }
                List<Gilt.Cell> cells = Gilt.cells(site);
                Set<String> gone = new HashSet<>();
                for (Gilt.Cell cell : cells) {
                    String at = cell.x() + " " + cell.y() + " " + cell.z();
                    String to = Gilt.instead(world.getOrDefault(at, ""), cell.state());
                    gone.add(at);
                    if (to != null) {
                        world.put(at, to);
                    }
                }
                if (!gone.equals(new HashSet<>(places))) {
                    bad.add(f + ": other places gone through than hold gold");
                }
                for (int i = 0; i < places.size(); i++) {
                    if (i == 0 ? !world.get(places.get(i)).equals("minecraft:oak_planks") : Gilt.dear(world.get(places.get(i)))) {
                        bad.add(f + " at " + places.get(i) + ": " + world.get(places.get(i)));
                    }
                }
            }
        });
        bad.stream().limit(8).forEach(System.out::println);
        Check.that(bad.isEmpty(), "no find holds anything dear, and those that stand are gone through right: " + bad.size() + " faults");
        Check.that(gold[Find.of("sun").ordinal()] > 2000, "the sun's gold is counted");
        // one that stands in gold itself is still its own, so that it can be worked round and taken down; other gold is somebody's
        Find f = Find.of("sun");
        Carving c = f.carve(5);
        OldWorld.Site site = new OldWorld.Site(f, 5, 0, 70, 0, 0, new int[] {c.x0, c.z0, c.x0 + c.nx, c.z0 + c.nz}, OldWorld.STANDS);
        String[] is = {""};
        com.hexhaki.piece.ruin.Plot<String> plot = one(is);
        com.hexhaki.piece.ruin.Woods.Mine mine = Groundwork.mine(plot, c, site);
        int own = 0;
        for (Gilt.Cell cell : Gilt.cells(site)) {
            is[0] = cell.state();
            own += mine.test(cell.x(), cell.y(), cell.z()) ? 0 : 1;
            is[0] = Gilt.of(cell.state());
            own += mine.test(cell.x(), cell.y(), cell.z()) ? 0 : 1;
            is[0] = "minecraft:oak_planks";
            own += mine.test(cell.x(), cell.y(), cell.z()) ? 1 : 0;
        }
        Check.that(own == 0, "the find's own, in gold and gilded: " + own);
    }

    /** A land of one block, {@code is[0]} everywhere. */
    private static com.hexhaki.piece.ruin.Plot<String> one(String[] is) {
        return new com.hexhaki.piece.ruin.Plot<>() {
            @Override
            public String at(int x, int y, int z) {
                return is[0];
            }

            @Override
            public void set(int x, int y, int z, String to) {
                throw new UnsupportedOperationException();
            }

            @Override
            public int top(int x, int z) {
                return 200;
            }

            @Override
            public int kind(String state) {
                return MADE;
            }

            @Override
            public String name(String state) {
                return GiltTests.name(state);
            }

            @Override
            public String of(String text, int turn) {
                return text;
            }

            @Override
            public String turned(String state, int turn) {
                return state;
            }

            @Override
            public boolean bears(int x, int y, int z) {
                return true;
            }
        };
    }

    private static void others() {
        List<String> bad = java.util.Collections.synchronizedList(new ArrayList<>());
        IntStream.range(0, House.Look.values().length).parallel().forEach(k -> {
            House.Look look = House.Look.values()[k];
            for (House.Kind kind : House.Kind.values()) {
                Set<String> dear = dear(Carving.of(House.of(kind, look, 9), Find.DEEP).plain());
                if (!dear.isEmpty()) {
                    bad.add(look + " " + kind + " " + dear);
                }
            }
            for (Works what : Works.values()) {
                Set<String> dear = dear(Carving.of(Works.of(what, look, 9), Find.DEEP).plain());
                if (!dear.isEmpty()) {
                    bad.add(look + " " + what + " " + dear);
                }
            }
        });
        for (Wayside w : Wayside.values()) {
            for (long seed = 1; seed < 5; seed++) {
                Set<String> dear = dear(w.carve(seed));
                if (!dear.isEmpty()) {
                    bad.add(w + " " + dear);
                }
            }
        }
        bad.stream().limit(12).forEach(System.out::println);
        Check.that(bad.isEmpty(), "no house, no town's work and no small thing by the way holds anything dear: " + bad.size());
    }

    private static void keeps() throws Exception {
        Check.that(KeepGilt.keeps().contains(Strongholds.Keep.ONI) && KeepGilt.keeps().contains(Strongholds.Keep.DOJO), "the strongholds with gold are known");
        for (Strongholds.Keep keep : Strongholds.Keep.values()) {
            OldTown.Template t = OldTown.template(n -> new FileInputStream(RES + "data/hexhaki/structures/" + n + ".nbt"), "stronghold/" + keep.key);
            Set<String> there = new HashSet<>();
            for (int k = 0; k < t.at.length; k += 4) {
                String n = t.names[t.at[k + 3]];
                Check.that(!n.endsWith("gold_block") && !n.equals("diamond_block") && !n.equals("emerald_block"), keep + " holds " + n);
                if (n.contains("gilded_stone")) {
                    there.add(t.at[k] + " " + t.at[k + 1] + " " + t.at[k + 2]);
                }
            }
            Set<String> known = new HashSet<>();
            for (Gilt.Cell c : KeepGilt.of(new Strongholds.Site(keep, 0, 0, 0, 0, 0, 0, 0), 0)) {
                known.add(c.x() + " " + c.y() + " " + c.z());
            }
            Check.that(there.equals(known), keep + ": its gilded stones are where they are looked for: " + there.size() + " and " + known.size());
        }
        // turned as the stronghold's own middle is
        for (int turn = 0; turn < 4; turn++) {
            boolean ax = turn == 0 || turn == 3;
            boolean az = turn == 0 || turn == 1;
            double mx = 5 * 16 + (ax ? Strongholds.MIDDLE : -Strongholds.MIDDLE);
            double mz = -7 * 16 + (az ? Strongholds.MIDDLE : -Strongholds.MIDDLE);
            for (Gilt.Cell c : KeepGilt.of(new Strongholds.Site(Strongholds.Keep.ONI, 5, -7, turn, mx + 0.5, mz + 0.5, 0, 0), 60)) {
                Check.that(Math.abs(c.x() - mx) <= Strongholds.MIDDLE && Math.abs(c.z() - mz) <= Strongholds.MIDDLE && c.y() >= 60, "in its walls, turned " + turn);
            }
        }
    }

    private static void files() throws Exception {
        String lang = Files.readString(Path.of(RES + "assets/hexhaki/lang/en_us.json"));
        String pick = Files.readString(Path.of(RES + "data/minecraft/tags/blocks/mineable/pickaxe.json"));
        for (String id : new String[] {Gilt.LEAF, Gilt.WORN}) {
            String n = id.substring(8);
            Check.that(lang.contains("\"block.hexhaki." + n + "\"") && pick.contains("\"" + id + "\"") && pick.contains("\"replace\": false"), n + " has a name and is mined with a pickaxe");
            String look = Files.readString(Path.of(RES + "assets/hexhaki/blockstates/" + n + ".json"));
            for (int k = 0; k < 4; k++) {
                java.awt.image.BufferedImage face = javax.imageio.ImageIO.read(new File(RES + "assets/hexhaki/textures/block/" + n + "_" + k + ".png"));
                Check.that(face.getWidth() == 16 && face.getHeight() == 16 && look.contains("hexhaki:block/" + n + "_" + k)
                    && Files.readString(Path.of(RES + "assets/hexhaki/models/block/" + n + "_" + k + ".json")).contains("hexhaki:block/" + n + "_" + k), n + "'s face " + k);
            }
            Check.that(Files.exists(Path.of(RES + "assets/hexhaki/models/item/" + n + ".json")), n + " in the hand");
            String loot = Files.readString(Path.of(RES + "data/hexhaki/loot_tables/blocks/" + n + ".json"));
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"chance\": ([0-9.]+)").matcher(loot);
            Check.that(m.find() && Double.parseDouble(m.group(1)) * 2000 / 9 < 20 && !loot.contains("gold_ingot") && !loot.contains("gold_block"), "a whole statue of " + n + " is worth no more than a handful of ingots");
            Check.that(loot.indexOf("silk_touch") > 0 && loot.contains("minecraft:cobblestone"), n + " gives stone");
        }
    }

    private static void server() throws Exception {
        String s = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/Gilding.java"));
        for (String must : new String[] {"Gilt.instead(", "!s.site().find.vault()", "A_TICK", "plot.known(", "RuinServer.gilded(level, job.key)", "WorldMemory.of", "Guard.failed("}) {
            Check.that(s.contains(must), "the server goes through what stands: " + must);
        }
        String r = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/RuinServer.java"));
        Check.that(r.contains("unpaged(tag, \"Gilt\")") && r.contains("paged(tag, \"Gilt\""), "what has been gone through is kept with the world");
    }
}
