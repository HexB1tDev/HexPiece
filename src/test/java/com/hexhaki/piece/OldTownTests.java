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

import com.hexhaki.piece.ruin.Grain;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.Surroundings;
import com.hexhaki.piece.ruin.Weather;
import com.hexhaki.piece.town.OldTown;
import com.hexhaki.piece.town.TownPlan;
import com.hexhaki.piece.town.TownWork;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * The first towns known again (town/OldTown): one set down from its own pieces, in every turn, counts as untouched as it stands, with grass
 * grown, snow fallen and a field run over; one block set in it or taken from it tells, wherever that is; and where it goes nothing is left.
 */
public final class OldTownTests {
    private static final Path DATA = Path.of("src/main/resources/data/hexhaki");
    static final OldTown.Store STORE = name -> {
        InputStream in = Files.newInputStream(name.isEmpty() ? DATA.resolve("old_towns.txt") : DATA.resolve("structures/" + name + ".nbt"));
        return in;
    };

    private OldTownTests() {
    }

    public static void main(String[] args) throws Exception {
        List<String> all;
        try (Stream<Path> files = Files.walk(DATA.resolve("structures/village3"))) {
            all = files.filter(f -> f.toString().endsWith(".nbt")).map(f -> DATA.resolve("structures").relativize(f).toString().replace(".nbt", "").replace('\\', '/')).sorted().toList();
        }
        List<String> lines = Files.readAllLines(DATA.resolve("old_towns.txt"));
        Check.that(all.size() == lines.size() && lines.stream().allMatch(l -> all.contains(l.split(" ")[0])), "every piece of the first towns is known: " + lines.size() + " of " + all.size());
        // every piece there is, a town of forty of them at a time
        java.util.stream.IntStream.range(0, all.size() / 40 + 1).parallel().forEach(k -> {
            try {
                town(all.subList(k * 40, Math.min(all.size(), k * 40 + 40)), k * 31L + 3, k % 4);
            } catch (java.io.IOException unreadable) {
                throw new java.io.UncheckedIOException(unreadable);
            }
        });
        gone(all);
        Check.done("OldTownTests");
    }

    /** Pieces set down in rows on {@code w} as the game sets them. */
    static List<OldTown.Piece> set(MadeLand w, List<String> names, int x0, int z0, int wide, int turn, long seed, java.util.Map<String, String> how) throws java.io.IOException {
        List<OldTown.Piece> out = new ArrayList<>();
        int x = x0;
        int z = z0;
        int deep = 0;
        for (String name : names) {
            OldTown.Template t = OldTown.template(STORE, name);
            int nx = turn % 2 == 0 ? t.size[0] : t.size[2];
            int nz = turn % 2 == 0 ? t.size[2] : t.size[0];
            if (x + nx > x0 + wide) {
                x = x0;
                z += deep + 2;
                deep = 0;
            }
            // the block its corner (0, 0) comes to, of the land from (x, z) on
            int cx = turn == 1 || turn == 2 ? x + nx - 1 : x;
            int cz = turn == 2 || turn == 3 ? z + nz - 1 : z;
            int y = w.ground(x + nx / 2, z + nz / 2) - 2;
            OldTown.Piece p = new OldTown.Piece(name, cx, y, cz, turn);
            String[] line = how.get(name).split(" ");
            int[] top = new int[nx * nz];
            for (int k = 0; k < top.length; k++) {
                top[k] = w.ground(x + k % nx, z + k / nx);
            }
            for (int k = 0; k < t.at.length; k += 4) {
                String is = t.names[t.at[k + 3]];
                int px = cx + (turn == 1 ? -t.at[k + 2] : turn == 2 ? -t.at[k] : turn == 3 ? t.at[k + 2] : t.at[k]);
                int pz = cz + (turn == 1 ? t.at[k] : turn == 2 ? -t.at[k + 2] : turn == 3 ? -t.at[k] : t.at[k + 2]);
                int py = line[1].contains("t") ? top[px - x + (pz - z) * nx] + t.at[k + 1] : y + t.at[k + 1];
                for (String one : line[2].split(",")) {
                    String[] to = one.split(">", 2);
                    if (to.length == 2 && to[0].equals(is) && Grain.at(seed, px, py, pz) < 0.5) {
                        is = to[1].isEmpty() ? "structure_void" : to[1];
                        break;
                    }
                }
                if (!is.equals("structure_void") && !is.equals("barrier") && !(is.equals("air") && !line[1].contains("a"))) {
                    w.set(px, py, pz, "minecraft:" + is);
                }
            }
            out.add(p);
            x += nx + 2;
            deep = Math.max(deep, nz);
        }
        return out;
    }

    static java.util.Map<String, String> how() throws java.io.IOException {
        java.util.Map<String, String> out = new java.util.HashMap<>();
        for (String line : Files.readAllLines(DATA.resolve("old_towns.txt"))) {
            out.put(line.split(" ")[0], line);
        }
        return out;
    }

    private static OldTown.Found look(MadeLand w, OldTown old) {
        OldTown.Found found = new OldTown.Found();
        for (int x = old.x0; x < old.x0 + old.nx; x++) {
            for (int z = old.z0; z < old.z0 + old.nz; z++) {
                old.compare(w, x, z, found);
            }
        }
        return found;
    }

    private static void town(List<String> names, long seed, int turn) throws java.io.IOException {
        OldWorld.Land shape = TownPlanTests.island(seed, 3.0, 400.0);
        MadeLand w = new MadeLand(seed, -110, 40, -110, 221, 80, 300, 0, Weather.GREEN, 0.0, shape);
        List<OldTown.Piece> pieces = set(w, names, -96, -96, 192, turn, seed, how());
        OldTown old = new OldTown(pieces, List.of(), STORE, shape);
        OldTown.Found found = look(w, old);
        Check.that(found.untouched(), "town " + seed + " stands as it was made: set " + found.set + ", taken " + found.taken + ", loose " + found.loose + " " + found.some);
        // one block of somebody's, one block gone: ten times over, each put right again
        int told = 0;
        int tried = 0;
        for (int k = 0; k < 400 && tried < 20; k++) {
            int x = old.x0 + 8 + (int) (Grain.at(seed, k, 1, 0) * (old.nx - 16));
            int z = old.z0 + 8 + (int) (Grain.at(seed, k, 2, 0) * (old.nz - 16));
            int y = w.top(x, z);
            if (old.off(x, z) > 0) {
                continue;
            }
            String was = w.at(x, y, z);
            boolean take = k % 2 == 0;
            if (take && (w.kind(was) != com.hexhaki.piece.ruin.Plot.MADE || soft(was))) {
                continue;
            }
            tried++;
            w.set(x, take ? y : y + 1, z, take ? MadeLand.AIR : "minecraft:crafting_table");
            OldTown.Found one = new OldTown.Found();
            old.compare(w, x, z, one);
            told += one.untouched() ? 0 : 1;
            if (one.untouched()) {
                System.out.println("  not told: " + (take ? "taken " + was : "set over " + was) + " at " + x + " " + y + " " + z);
            }
            w.set(x, take ? y : y + 1, z, take ? was : MadeLand.AIR);
        }
        Check.that(tried > 9 && told == tried, "town " + seed + ": " + told + " of " + tried + " single blocks set or taken are told");
        // what the years do to it is nobody's doing
        for (int x = old.x0; x < old.x0 + old.nx; x++) {
            for (int z = old.z0; z < old.z0 + old.nz; z++) {
                int y = w.top(x, z);
                String on = w.at(x, y, z);
                if (on.equals("minecraft:grass_block") && Grain.at(seed, x, 5, z) < 0.2) {
                    w.set(x, y + 1, z, "minecraft:fern");
                } else if (on.equals("minecraft:wheat") && Grain.at(seed, x, 6, z) < 0.3) {
                    w.set(x, y, z, MadeLand.AIR);
                    w.set(x, y - 1, z, "minecraft:dirt");
                } else if (w.bears(x, y, z) && Grain.at(seed, x, 7, z) < 0.3) {
                    w.set(x, y + 1, z, "minecraft:snow[layers=1]");
                }
            }
        }
        OldTown.Found aged = look(w, old);
        Check.that(aged.untouched(), "town " + seed + " a winter later: set " + aged.set + ", taken " + aged.taken + ", loose " + aged.loose + " " + aged.some);
    }

    private static boolean soft(String s) {
        return s.contains("torch") || s.contains("carpet") || s.contains("button") || s.contains("plate") || s.contains("door") || s.contains("potted") || s.contains("candle") || s.contains("banner") || s.contains("sign") || s.contains("ladder") || s.contains("powder")
            || s.contains("sapling") || s.contains("flower") || s.contains("tulip") || s.contains("scaffolding");
    }

    /** One of them goes for a new one: nothing it had that no new town has is left, and the ground lies as it was made. */
    private static void gone(List<String> all) throws java.io.IOException {
        long seed = 77L;
        OldWorld.Land shape = TownPlanTests.island(seed, 6.0, 190.0);
        TownPlan p = new TownPlan(seed, 0, 0, shape);
        MadeLand w = new MadeLand(seed, p.midX - 112, 34, p.midZ - 112, 225, 110, 225, 0, Weather.GREEN, 0.006, shape);
        List<OldTown.Piece> pieces = set(w, all.stream().filter(n -> n.contains("europe") && !n.contains("people")).limit(60).toList(), p.midX - 92, p.midZ - 92, 184, 1, seed, how());
        OldTown old = new OldTown(pieces, List.of(), STORE, shape);
        for (int x = w.x0; x < w.x0 + w.nx; x++) {
            for (int z = w.z0; z < w.z0 + w.nz; z++) {
                if (old.within(x, z) && old.off(x, z) > 0) {
                    old.today(x, z, w.ground(x, z));
                }
            }
        }
        Surroundings<String> about = new Surroundings<>(w, (x, y, z) -> false, (x, z, name) -> false, seed);
        for (int x = w.x0; x < w.x0 + w.nx; x += 2) {
            for (int z = w.z0; z < w.z0 + w.nz; z += 2) {
                if (!old.within(x, z)) {
                    about.look(x, z);
                }
            }
        }
        TownWork<String> work = new TownWork<>(w, p, old, about);
        for (int x = w.x0; x < w.x0 + w.nx; x++) {
            for (int z = w.z0; z < w.z0 + w.nz; z++) {
                work.column(x, z);
            }
        }
        int left = 0;
        String one = "";
        for (int x = w.x0; x < w.x0 + w.nx; x++) {
            for (int z = w.z0; z < w.z0 + w.nz; z++) {
                if (!old.within(x, z) || p.what(x, z) != TownPlan.WILD || !p.over(x, z).isEmpty()) {
                    continue;
                }
                int y = w.ground(x, z);
                if (w.kind(w.at(x, y, z)) != com.hexhaki.piece.ruin.Plot.GROUND || y != p.bank(x, z, old.lies(x, z))) {
                    left++;
                    one = w.at(x, y, z) + " at " + x + " " + y + " " + z + ", the land lies at " + old.lies(x, z);
                }
            }
        }
        Check.that(left == 0, left + " columns where the old town stood are not the land's own again: " + one);
    }
}
