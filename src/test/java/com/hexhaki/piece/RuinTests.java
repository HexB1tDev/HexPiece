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

import com.hexhaki.piece.ruin.Bed;
import com.hexhaki.piece.ruin.Carving;
import com.hexhaki.piece.ruin.Find;
import com.hexhaki.piece.ruin.Groundwork;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.Plot;
import com.hexhaki.piece.ruin.RuinLoot;
import com.hexhaki.piece.ruin.Weather;
import com.hexhaki.piece.treasure.Strewn;
import com.hexhaki.piece.world.IslandField;
import com.hexhaki.piece.world.Strongholds;
import com.hexhaki.piece.world.VillageGround;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.IntStream;

/** The old world (ruin/): what its finds are built of, that they stand, that one gets to what lies in them, and where an island has them. */
public final class RuinTests {
    private static final Map<String, Map<String, Set<String>>> BLOCKS = new HashMap<>();
    /** What a player's feet or head pass through. */
    private static final String[] OPEN = {"#air", "carpet", "torch", "lever", "button", "flower_pot", "grass", "fern", "poppy", "dandelion", "cornflower", "bluet", "tulip", "daisy", "mushroom", "sapling", "sign", "banner", "rail", "vine", "lichen", "cobweb", "pressure_plate",
        "roots", "ladder", "_door", "tripwire", "redstone_wire", "dead_bush", "candle", "allium", "lilac", "peony", "rose_bush", "sunflower", "petals", "water", "lily_pad", "azalea_bush", "torchflower", "wither_rose", "orchid", "lily_of_the_valley"};

    private RuinTests() {
    }

    public static void main(String[] args) throws Exception {
        blocks();
        names();
        int seeds = Integer.getInteger("ruins", 3);
        List<String> wrong = java.util.Collections.synchronizedList(new ArrayList<>());
        Find[] all = Find.values();
        IntStream.range(0, all.length * seeds).parallel().forEach(k -> {
            Find f = all[k / seeds];
            long seed = 7919L * (k % seeds) + 11L;
            try {
                stands(f, seed, wrong);
            } catch (RuntimeException failure) {
                wrong.add(f + " " + seed + ": " + failure);
            }
        });
        java.util.Collections.sort(wrong);
        for (String one : wrong) {
            System.out.println("  " + one);
        }
        Check.that(wrong.isEmpty(), wrong.size() + " things wrong with the finds");
        turning();
        lands();
        islands();
        thinned();
        saved();
        loot();
        wiring();
        Check.done("RuinTests");
    }

    // ------------------------------------------------------------------------------------------------------------------ what they are of
    static void blocks() throws Exception {
        for (String line : Files.readAllLines(new File("verify/block-states.txt").toPath())) {
            if (line.startsWith("#")) {
                continue;
            }
            String[] w = line.split(" ");
            Map<String, Set<String>> states = new HashMap<>();
            for (int i = 1; i < w.length; i++) {
                int e = w[i].indexOf('=');
                states.put(w[i].substring(0, e), Set.of(w[i].substring(e + 1).split("\\|")));
            }
            BLOCKS.put(w[0], states);
        }
        Check.that(BLOCKS.size() == 1003, "every block of the game is known");
    }

    /** What is wrong with a state's text, or null. */
    static String wrong(String state) {
        int i = state.indexOf('[');
        String name = i < 0 ? state : state.substring(0, i);
        if (state.equals(com.hexhaki.piece.ruin.Gilt.LEAF) || state.equals(com.hexhaki.piece.ruin.Gilt.WORN)) {
            return null; // the mod's own
        }
        if (!name.startsWith("minecraft:") || !BLOCKS.containsKey(name.substring(10))) {
            return "no such block";
        }
        Map<String, Set<String>> states = BLOCKS.get(name.substring(10));
        Set<String> given = new HashSet<>();
        if (i > 0) {
            if (!state.endsWith("]")) {
                return "cut short";
            }
            for (String one : state.substring(i + 1, state.length() - 1).split(",")) {
                int e = one.indexOf('=');
                if (e < 0 || !states.getOrDefault(one.substring(0, e), Set.of()).contains(one.substring(e + 1)) || !given.add(one.substring(0, e))) {
                    return "no such state: " + one;
                }
            }
        }
        if (name.endsWith("_leaves") && !state.contains("persistent=true")) {
            return "leaves that fall";
        }
        if (name.endsWith("fire") && !name.endsWith("campfire") || name.endsWith("lava") || name.endsWith("tnt") || name.endsWith("spawner")) {
            return "a danger to what stands round it";
        }
        return null;
    }

    static void names() {
        Set<String> labels = new HashSet<>();
        Set<String> said = new HashSet<>();
        for (Find f : Find.values()) {
            Check.that(labels.add(f.label) && said.add(f.said), f + ": its own name and line");
            Check.that(f.label.startsWith("The ") || f == Find.SKULL, f + ": its name");
            Check.that(f.label.length() <= 32 && f.said.length() <= 60 && !f.said.endsWith("."), f + ": fits the notice");
            Check.that(Find.of(f.key()) == f && f.key().matches("[a-z_]+"), f + ": its key");
        }
        Check.that(Find.of("nothing") == null, "no find of another key");
    }

    // ------------------------------------------------------------------------------------------------------------------ one of them, on uneven ground
    /** A piece of land with a find set into it as the game sets it (ruin/Bed). */
    /** Whatever one walks through, by its blocks' names. */
    interface Cells {
        String get(int x, int y, int z);

        boolean in(int x, int y, int z);
    }

    private static final class Yard implements Cells {
        final Carving of;
        final int x0;
        final int z0;
        final int nx;
        final int nz;
        final int low;
        final int ny;
        final String[] at;

        Yard(Carving of, long seed, int rise) {
            this.of = of;
            int more = Carving.YARD + 6;
            this.x0 = of.x0 - more;
            this.z0 = of.z0 - more;
            this.nx = of.nx + 2 * more;
            this.nz = of.nz + 2 * more;
            this.low = Math.min(of.y0, -rise) - 8;
            this.ny = Math.max(of.y0 + of.ny, rise + 2) + 4 - this.low;
            this.at = new String[this.nx * this.nz * this.ny];
            for (int i = 0; i < this.nx; i++) {
                for (int k = 0; k < this.nz; k++) {
                    int x = this.x0 + i;
                    int z = this.z0 + k;
                    int ground = ground(seed, x, z, rise);
                    Bed bed = new Bed(of, x, z, ground);
                    for (int y = this.low; y < this.low + this.ny; y++) {
                        String s = y >= bed.least() && y <= bed.most(ground) ? bed.at(y) : "";
                        if (s.isEmpty()) {
                            s = y <= ground ? "#soil" : "#air";
                        }
                        this.at[this.index(x, y, z)] = s;
                    }
                }
            }
        }

        static int ground(long seed, int x, int z, int rise) {
            double a = (seed % 97) * 0.21;
            return (int) Math.round(-1.0 + rise * 0.5 * Math.sin(x * 0.051 + a) * Math.cos(z * 0.043 - a) + rise * 0.2 * Math.sin(x * 0.17 + z * 0.13 + a));
        }

        int index(int x, int y, int z) {
            return ((x - this.x0) * this.nz + z - this.z0) * this.ny + y - this.low;
        }

        @Override
        public boolean in(int x, int y, int z) {
            return x >= this.x0 && x < this.x0 + this.nx && z >= this.z0 && z < this.z0 + this.nz && y >= this.low && y < this.low + this.ny;
        }

        @Override
        public String get(int x, int y, int z) {
            return this.in(x, y, z) ? this.at[this.index(x, y, z)] : "#air";
        }
    }

    private static String name(String s) {
        int i = s.indexOf('[');
        return i < 0 ? s : s.substring(0, i);
    }

    private static boolean open(String s) {
        String n = name(s);
        if (n.equals("minecraft:grass_block") || n.endsWith("_mushroom_block")) {
            return false;
        }
        for (String o : OPEN) {
            if (n.endsWith(o)) {
                return true;
            }
        }
        return n.endsWith("fence_gate");
    }

    /** How high what one stands on there reaches, in halves (0: nothing to stand on; 3: a fence, too high to step on). */
    private static int top(String s) {
        String n = name(s);
        if (n.endsWith("trapdoor") && !s.contains("open=true")) {
            return s.contains("half=bottom") ? 1 : 2;
        }
        if (open(s)) {
            return 0;
        }
        if (n.endsWith("_slab")) {
            return s.contains("type=bottom") ? 1 : 2;
        }
        if (n.endsWith("_stairs")) {
            return s.contains("half=top") ? 2 : 1;
        }
        if (n.endsWith("_wall") && !n.endsWith("skull") || n.endsWith("_fence") || n.endsWith("_wall_fence")) {
            return 3;
        }
        if (n.endsWith("bed") || n.endsWith("skull") || n.endsWith("campfire") || n.endsWith("stonecutter")) {
            return 1;
        }
        return 2;
    }

    /** What is wrong with a building that is walked into: its blocks' names, whatever hangs in the air, a chest nobody gets to. */
    static void building(Carving of, long seed, String who, List<String> wrong) {
        Set<String> seen = new HashSet<>();
        for (int x = of.x0; x < of.x0 + of.nx; x++) {
            for (int z = of.z0; z < of.z0 + of.nz; z++) {
                for (int y = of.y0; y < of.y0 + of.ny; y++) {
                    String s = of.block(x, y, z);
                    if (!s.isEmpty() && !s.equals("#air") && !s.equals("#turf") && seen.add(s) && wrong(s) != null) {
                        wrong.add(who + s + ": " + wrong(s));
                    }
                }
            }
        }
        Yard yard = new Yard(of, seed, 0);
        floats(yard, who, wrong);
        walk(yard, who, wrong);
    }

    static void stands(Find f, long seed, List<String> wrong) {
        String who = f + " " + seed + ": ";
        Carving of = f.carve(seed);
        int blocks = 0;
        Set<String> seen = new HashSet<>();
        for (int x = of.x0; x < of.x0 + of.nx; x++) {
            for (int z = of.z0; z < of.z0 + of.nz; z++) {
                for (int y = of.y0; y < of.y0 + of.ny; y++) {
                    String s = of.block(x, y, z);
                    if (s.isEmpty() || s.startsWith("#")) {
                        if (!s.isEmpty() && !s.equals("#air") && !s.equals("#turf")) {
                            wrong.add(who + s);
                        }
                        continue;
                    }
                    blocks++;
                    if (seen.add(s) && wrong(s) != null) {
                        wrong.add(who + s + ": " + wrong(s));
                    }
                }
            }
        }
        for (int x = of.x0 - Carving.YARD; x < of.x0 + of.nx + Carving.YARD; x++) {
            for (int z = of.z0 - Carving.YARD; z < of.z0 + of.nz + Carving.YARD; z++) {
                Bed bed = new Bed(of, x, z, -1);
                for (String green : new String[] {bed.floor(), bed.plant()}) {
                    for (Weather sky : green.isEmpty() ? new Weather[0] : Weather.values()) {
                        String s = sky.of(green);
                        if (!s.isEmpty() && seen.add(s) && wrong(s) != null) {
                            wrong.add(who + s + ": " + wrong(s));
                        }
                    }
                }
            }
        }
        if (Math.abs(Math.max(of.nx, of.nz) - f.wide) > 34) {
            wrong.add(who + "is " + Math.max(of.nx, of.nz) + " wide, not " + f.wide);
        }
        if (blocks < 30) {
            wrong.add(who + "only " + blocks + " blocks");
        }
        Carving twice = f.carve(seed);
        for (int k = 0; k < 4000; k++) {
            int x = of.x0 + k * 31 % of.nx;
            int y = of.y0 + k * 17 % of.ny;
            int z = of.z0 + k * 7 % of.nz;
            if (!of.block(x, y, z).equals(twice.block(x, y, z))) {
                wrong.add(who + "not the same twice");
                break;
            }
        }
        for (int rise : new int[] {0, f.rise}) {
            Yard yard = new Yard(of, seed, rise);
            floats(yard, who + "rise " + rise + ": ", wrong);
            if (!f.vault()) {
                walk(yard, who + "rise " + rise + ": ", wrong); // a vault is shut: VaultTests goes through it door by door
            }
        }
    }

    /** Everything set holds to the ground, face to face, block after block. */
    private static void floats(Yard yard, String who, List<String> wrong) {
        boolean[] held = new boolean[yard.at.length];
        ArrayDeque<int[]> next = new ArrayDeque<>();
        for (int x = yard.x0; x < yard.x0 + yard.nx; x++) {
            for (int z = yard.z0; z < yard.z0 + yard.nz; z++) {
                held[yard.index(x, yard.low, z)] = true;
                next.add(new int[] {x, yard.low, z});
            }
        }
        int[][] ways = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
        while (!next.isEmpty()) {
            int[] c = next.poll();
            for (int[] w : ways) {
                int x = c[0] + w[0];
                int y = c[1] + w[1];
                int z = c[2] + w[2];
                if (yard.in(x, y, z) && !held[yard.index(x, y, z)] && !yard.get(x, y, z).equals("#air")) {
                    held[yard.index(x, y, z)] = true;
                    next.add(new int[] {x, y, z});
                }
            }
        }
        int loose = 0;
        String one = "";
        for (int x = yard.x0; x < yard.x0 + yard.nx; x++) {
            for (int z = yard.z0; z < yard.z0 + yard.nz; z++) {
                for (int y = yard.low; y < yard.low + yard.ny; y++) {
                    if (!held[yard.index(x, y, z)] && !yard.get(x, y, z).equals("#air")) {
                        loose++;
                        one = yard.get(x, y, z) + " at " + x + " " + y + " " + z;
                    }
                }
            }
        }
        if (loose > 0) {
            wrong.add(who + loose + " blocks hang in the air, " + one);
        }
    }

    /** From outside, on foot (a block up at a time, three down, ladders and vines): every chest within reach. */
    private static void walk(Yard yard, String who, List<String> wrong) {
        Set<Integer> been = new HashSet<>();
        ArrayDeque<int[]> next = new ArrayDeque<>();
        int sx = yard.x0 + 2;
        int sz = yard.z0 + yard.nz - 3;
        for (int y = yard.low + yard.ny - 3; y > yard.low; y--) {
            if (stand(yard, sx, y, sz)) {
                next.add(new int[] {sx, y, sz});
                been.add(yard.index(sx, y, sz));
                break;
            }
        }
        while (!next.isEmpty()) {
            int[] c = next.poll();
            for (int[] to : steps(yard, c)) {
                if (been.add(yard.index(to[0], to[1], to[2]))) {
                    next.add(to);
                }
            }
        }
        for (int x = yard.of.x0; x < yard.of.x0 + yard.of.nx; x++) {
            for (int z = yard.of.z0; z < yard.of.z0 + yard.of.nz; z++) {
                for (int y = yard.of.y0; y < yard.of.y0 + yard.of.ny; y++) {
                    if (!name(yard.of.block(x, y, z)).equals("minecraft:chest")) {
                        continue;
                    }
                    boolean near = false;
                    for (int dx = -3; dx <= 3 && !near; dx++) {
                        for (int dz = -3; dz <= 3 && !near; dz++) {
                            for (int dy = -3; dy <= 2 && !near; dy++) {
                                near = yard.in(x + dx, y + dy, z + dz) && been.contains(yard.index(x + dx, y + dy, z + dz)) && sees(yard, x + dx, y + dy + 1, z + dz, x, y, z);
                            }
                        }
                    }
                    if (!near && Boolean.getBoolean("ruins.why")) {
                        System.out.println(who + reached(yard, been, x, y, z));
                    }
                    if (!near) {
                        wrong.add(who + "nobody gets to the chest at " + x + " " + y + " " + z);
                    }
                    if (top(yard.get(x, y + 1, z)) == 2 && !name(yard.get(x, y + 1, z)).endsWith("_leaves")) {
                        wrong.add(who + "the chest at " + x + " " + y + " " + z + " cannot open under " + yard.get(x, y + 1, z));
                    }
                }
            }
        }
    }

    /** The reached places nearest to (x, y, z), for a look at what stops one. */
    private static String reached(Yard yard, Set<Integer> been, int x, int y, int z) {
        List<int[]> all = new ArrayList<>();
        for (int i : been) {
            int py = i % yard.ny + yard.low;
            int pz = i / yard.ny % yard.nz + yard.z0;
            int px = i / yard.ny / yard.nz + yard.x0;
            all.add(new int[] {px, py, pz, Math.abs(px - x) + 3 * Math.abs(py - y) + Math.abs(pz - z)});
        }
        if (System.getProperty("ruins.at") != null) {
            String[] w = System.getProperty("ruins.at").split(",");
            int[] n = java.util.Arrays.stream(w).mapToInt(Integer::parseInt).toArray();
            StringBuilder at = new StringBuilder();
            for (int[] a : all) {
                if (a[0] >= n[0] && a[0] <= n[1] && a[1] >= n[2] && a[1] <= n[3] && a[2] >= n[4] && a[2] <= n[5]) {
                    at.append(" ").append(a[0]).append(',').append(a[1]).append(',').append(a[2]);
                }
            }
            System.out.println("  there:" + at);
        }
        all.sort(java.util.Comparator.comparingInt(a -> a[3]));
        StringBuilder out = new StringBuilder("chest " + x + " " + y + " " + z + ", nearest reached:");
        for (int[] a : all.subList(0, Math.min(6, all.size()))) {
            out.append(" (").append(a[0]).append(' ').append(a[1]).append(' ').append(a[2]).append(")");
        }
        return out.toString();
    }

    private static boolean sees(Yard yard, double fx, double fy, double fz, int x, int y, int z) {
        double far = Math.sqrt((fx - x) * (fx - x) + (fy - y) * (fy - y) + (fz - z) * (fz - z));
        for (double t = 0.3; t < far - 0.8; t += 0.3) {
            String s = yard.get((int) Math.round(fx + (x - fx) * t / far), (int) Math.round(fy + (y - fy) * t / far), (int) Math.round(fz + (z - fz) * t / far));
            if (top(s) >= 2 && !name(s).endsWith("chest") && !name(s).endsWith("_leaves")) {
                return false;
            }
        }
        return true;
    }

    private static boolean climbs(String s) {
        String n = name(s);
        return n.endsWith("ladder") || n.endsWith("vine") || n.endsWith("vines") || n.endsWith("vines_plant") || n.endsWith("scaffolding") || n.endsWith("water");
    }

    /** Whether one stands with one's feet in (x, y, z). */
    private static boolean stand(Cells yard, int x, int y, int z) {
        if (!yard.in(x, y, z) || !yard.in(x, y + 1, z) || !yard.in(x, y - 1, z)) {
            return false;
        }
        String at = yard.get(x, y, z);
        boolean free = open(at) || top(at) == 1;
        if (!free || !open(yard.get(x, y + 1, z)) || top(at) == 1 && !open(yard.get(x, y + 2, z))) {
            return false;
        }
        int under = top(yard.get(x, y - 1, z));
        return top(at) == 1 || under == 2 || under == 1 || under == 3 || climbs(at);
    }

    static List<int[]> steps(Cells yard, int[] c) {
        List<int[]> out = new ArrayList<>();
        for (int[] w : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int x = c[0] + w[0];
            int z = c[2] + w[1];
            if (stand(yard, x, c[1], z)) {
                out.add(new int[] {x, c[1], z});
            } else if (stand(yard, x, c[1] + 1, z) && open(yard.get(c[0], c[1] + 2, c[2]))) {
                if (top(yard.get(x, c[1], z)) != 3 || top(yard.get(c[0], c[1], c[2])) == 1) {
                    out.add(new int[] {x, c[1] + 1, z});
                }
            } else if (open(yard.get(x, c[1], z)) && open(yard.get(x, c[1] + 1, z))) {
                for (int d = 1; d <= 24; d++) { // three down, or into water however deep
                    if (stand(yard, x, c[1] - d, z) && (d <= 3 || name(yard.get(x, c[1] - d, z)).endsWith("water"))) {
                        out.add(new int[] {x, c[1] - d, z});
                        break;
                    }
                    if (!open(yard.get(x, c[1] - d, z))) {
                        break;
                    }
                }
            }
        }
        if (climbs(yard.get(c[0], c[1], c[2])) || climbs(yard.get(c[0], c[1] + 1, c[2]))) {
            if (open(yard.get(c[0], c[1] + 1, c[2])) && open(yard.get(c[0], c[1] + 2, c[2]))) {
                out.add(new int[] {c[0], c[1] + 1, c[2]});
            }
        }
        if (yard.in(c[0], c[1] - 1, c[2]) && open(yard.get(c[0], c[1] - 1, c[2]))) {
            out.add(new int[] {c[0], c[1] - 1, c[2]});
        }
        out.removeIf(o -> !yard.in(o[0], o[1], o[2]));
        return out;
    }

    // ------------------------------------------------------------------------------------------------------------------ where they are
    static void turning() {
        for (int t = 0; t < 4; t++) {
            Check.that(OldWorld.backX(t, OldWorld.turnX(t, 3, 8), OldWorld.turnZ(t, 3, 8)) == 3 && OldWorld.backZ(t, OldWorld.turnX(t, 3, 8), OldWorld.turnZ(t, 3, 8)) == 8, "turned and back, " + t);
            int fx = OldWorld.turnX(t, 0, 1);
            int fz = OldWorld.turnZ(t, 0, 1);
            Check.that(OldWorld.facing(fx * 9.0 + 0.5, fz * 9.0 - 0.5) == t, "a front looks where it is turned, " + t);
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ in the land, and out of it again
    /** Every find set into hills, woods, sand and snow by the works the game does it with, and what the first releases left of one taken away again. */
    static void lands() {
        Find[] all = Find.values();
        List<String> wrong = java.util.Collections.synchronizedList(new ArrayList<>());
        IntStream.range(0, all.length).parallel().forEach(k -> {
            Find f = all[k];
            if (!System.getProperty("ruins.only", "").isEmpty() && !System.getProperty("ruins.only").contains(f.name())) {
                return;
            }
            try {
                Carving of = f.carve(23L + k);
                blended(f, of, 23L + k, Weather.values()[k % 3], wrong);
                cleared(f, of, 23L + k, Weather.values()[(k + k / 3) % 3], wrong);
            } catch (RuntimeException failure) {
                java.io.StringWriter trace = new java.io.StringWriter();
                failure.printStackTrace(new java.io.PrintWriter(trace));
                wrong.add(f + ": " + trace);
            }
        });
        java.util.Collections.sort(wrong);
        for (String one : wrong) {
            System.out.println("  " + one);
        }
        Check.that(wrong.isEmpty(), wrong.size() + " things wrong with the land about the finds");
    }

    private static int[] levels(MadeLand land, OldWorld.Site s, com.hexhaki.piece.ruin.Woods.Mine not) {
        int w = s.x1 - s.x0 + 1 + 2 * Carving.YARD + 4;
        int[] out = new int[w * (s.z1 - s.z0 + 1 + 2 * Carving.YARD + 4)];
        for (int i = 0; i < out.length; i++) {
            int x = s.x0 - Carving.YARD - 2 + i % w;
            int z = s.z0 - Carving.YARD - 2 + i / w;
            out[i] = land.ground(x, z, (y, b) -> not.test(x, y, z));
        }
        return out;
    }

    private static void blended(Find f, Carving of, long seed, Weather sky, List<String> wrong) {
        String who = f + " in the land, " + sky + ": ";
        double rise = Math.min(7.0, f.rise);
        double woods = sky == Weather.SAND ? 0.0 : 0.012;
        MadeLand land = MadeLand.under(of, seed, rise, sky, woods, Carving.YARD + 16);
        OldWorld.Site s = land.site(f, of);
        land.work(Groundwork.What.RAISED, of, s);
        com.hexhaki.piece.ruin.Woods.Mine mine = Groundwork.mine(land, of, s);
        // all of it stands, but for what does not grow in such weather
        int lost = 0;
        for (int x = of.x0; x < of.x0 + of.nx; x++) {
            for (int z = of.z0; z < of.z0 + of.nz; z++) {
                for (int y = of.y0; y < of.y0 + of.ny; y++) {
                    String own = of.block(x, y, z);
                    if (!own.isEmpty() && !own.startsWith("#") && !sky.of(own).isEmpty() && !mine.test(x, s.y + y, z)) {
                        lost++;
                    }
                }
            }
        }
        if (lost > 0) {
            wrong.add(who + lost + " of its blocks are missing");
        }
        int[] ground = levels(land, s, mine);
        int w = s.x1 - s.x0 + 1 + 2 * Carving.YARD + 4;
        int steep = 0;
        int most = 0;
        int seen = 0;
        int white = 0;
        int green = 0;
        int near = 0;
        int way = 0;
        for (int i = w + 1; i < ground.length - w - 1; i++) {
            int x = s.x0 - Carving.YARD - 2 + i % w;
            int z = s.z0 - Carving.YARD - 2 + i / w;
            double away = of.away(x, z);
            if (away < 2.0) {
                continue;
            }
            int step = Math.max(Math.abs(ground[i] - ground[i + 1]), Math.abs(ground[i] - ground[i + w]));
            if (i % w < w - 2 && of.away(x + 1, z) >= 2.0 && of.away(x, z + 1) >= 2.0) {
                steep += step > 1 ? 1 : 0;
                if (Boolean.getBoolean("ruins.why") && step > 2) {
                    System.out.println(who + "a step of " + step + " at " + x + " " + z + ", away " + away + ", " + land.at(x, ground[i], z) + ", " + land.at(x, Math.max(ground[i + 1], ground[i + w]), z));
                }
                most = Math.max(most, step);
            }
            int top = land.top(x, z);
            seen++;
            white += land.kind(land.at(x, top, z)) == Plot.SNOW ? 1 : 0;
            String over = land.name(land.at(x, ground[i] + 1, z));
            green += over.endsWith(":grass") || over.endsWith("fern") || over.endsWith("vine") ? 1 : 0;
            if (land.kind(over) == Plot.TRUNK && !mine.test(x, ground[i] + 1, z)) {
                near += away <= 10.0 ? 1 : 0;
                way += new Bed(of, x, z, -1).way() ? 1 : 0;
                if (away <= Bed.BARE) {
                    wrong.add(who + "a tree in its walls at " + x + " " + z);
                }
            }
        }
        if (most > 2 && !f.vault() || steep > seen / 40) {
            wrong.add(who + steep + " steps in the ground round it, the highest of " + most);
        }
        if (sky == Weather.SNOW && white < seen * 0.93 || sky == Weather.SAND && green > 0) {
            wrong.add(who + "white " + white + " and green " + green + " of " + seen);
        }
        if (woods > 0.0 && f.great() && (near < 3 || way > 1)) {
            wrong.add(who + near + " trees by its walls, " + way + " on its way");
        }
        hang(land, mine, who, wrong);
        // once done it stays as it is, and what was broken off goes on where it was
        String[] done = land.at.clone();
        MadeLand twice = MadeLand.under(of, seed, rise, sky, woods, Carving.YARD + 16);
        com.hexhaki.piece.ruin.Surroundings<String> about = twice.looked(Groundwork.What.RAISED, of, s);
        BitSet[] so = {new BitSet(), new BitSet()};
        for (int part = 0; part < 2; part++) {
            Groundwork<String> work = new Groundwork<>(Groundwork.What.RAISED, twice, of, s, about, null, part > 0, so[0], so[1]);
            for (int x = s.x0 - Carving.YARD; x <= (part == 0 ? 3 : s.x1 + Carving.YARD); x++) {
                for (int z = s.z0 - Carving.YARD; z <= s.z1 + Carving.YARD; z++) {
                    work.column(x, z);
                }
            }
            while (part > 0 && work.grow()) {
                continue;
            }
        }
        int other = 0;
        for (int i = 0; i < done.length; i++) {
            other += done[i].equals(twice.at[i]) ? 0 : 1;
        }
        if (other > 0) {
            wrong.add(who + other + " blocks are others when it was broken off and gone on with");
        }
        // put up once more, or its land worked when it stands: nothing of the land moves any farther
        land.work(Groundwork.What.OWN, of, s);
        if (!Arrays.equals(ground, levels(land, s, mine))) {
            wrong.add(who + "its land moves when it is put up once more");
        }
        int foreign = 0;
        for (int x = s.x0 - 13; x <= s.x1 + 13; x++) {
            for (int z = s.z0 - 13; z <= s.z1 + 13; z++) {
                int n = Groundwork.foreign(land, of, s, x, z);
                foreign += n;
                for (int y = land.top(x, z); n > 0 && Boolean.getBoolean("ruins.why") && y >= s.y + of.y0; y--) {
                    if (land.kind(land.at(x, y, z)) == Plot.MADE && !mine.test(x, y, z)) {
                        System.out.println(who + "somebody's at " + x + " " + y + " " + z + " of " + s.y + ", away " + of.away(x, z) + ": " + land.at(x, y, z) + ", own " + of.block(x, y - s.y, z));
                    }
                }
            }
        }
        if (foreign > 0) {
            wrong.add(who + foreign + " blocks of its own count as somebody's");
        }
    }

    /** No trunk, no leaf and nothing on them that has nothing to hold on to. */
    private static void hang(MadeLand land, com.hexhaki.piece.ruin.Woods.Mine mine, String who, List<String> wrong) {
        Map<Integer, Integer> held = new HashMap<>();
        ArrayDeque<int[]> next = new ArrayDeque<>();
        int trunks = 0;
        int leaves = 0;
        for (int x = land.x0; x < land.x0 + land.nx; x++) {
            for (int z = land.z0; z < land.z0 + land.nz; z++) {
                for (int y = land.y0 + 1; y < land.y0 + land.ny; y++) {
                    int kind = land.kind(land.at(x, y, z));
                    if (kind == Plot.TRUNK && !mine.test(x, y, z)) {
                        trunks++;
                        if (land.kind(land.at(x, y - 1, z)) == Plot.GROUND) {
                            next.add(new int[] {x, y, z, 0});
                            held.put(key(land, x, y, z), 0);
                        }
                    }
                    leaves += kind == Plot.LEAVES && !land.at(x, y, z).contains("persistent") && !mine.test(x, y, z) ? 1 : 0;
                }
            }
        }
        while (!next.isEmpty()) {
            int[] c = next.poll();
            boolean trunk = land.kind(land.at(c[0], c[1], c[2])) == Plot.TRUNK;
            trunks -= trunk ? 1 : 0;
            leaves -= trunk ? 0 : 1;
            for (int i = 0; i < 27; i++) {
                int x = c[0] + i % 3 - 1;
                int y = c[1] + i / 9 - 1;
                int z = c[2] + i / 3 % 3 - 1;
                if (!land.in(x, y, z) || held.containsKey(key(land, x, y, z)) || mine.test(x, y, z)) {
                    continue;
                }
                int kind = land.kind(land.at(x, y, z));
                boolean leaf = kind == Plot.LEAVES && !land.at(x, y, z).contains("persistent");
                if (trunk && kind == Plot.TRUNK || leaf && c[3] < 7) {
                    held.put(key(land, x, y, z), 0);
                    next.add(new int[] {x, y, z, leaf ? c[3] + 1 : 0});
                }
            }
        }
        for (int x = land.x0; trunks > 0 && Boolean.getBoolean("ruins.why") && x < land.x0 + land.nx; x++) {
            for (int z = land.z0; z < land.z0 + land.nz; z++) {
                for (int y = land.y0 + 1; y < land.y0 + land.ny; y++) {
                    if (land.kind(land.at(x, y, z)) == Plot.TRUNK && !mine.test(x, y, z) && !held.containsKey(key(land, x, y, z))) {
                        System.out.println(who + "a loose log at " + x + " " + y + " " + z + " over " + land.at(x, y - 1, z));
                    }
                }
            }
        }
        if (trunks > 0 || leaves > 30) {
            wrong.add(who + trunks + " logs and " + leaves + " leaves hang in the air");
        }
    }

    private static int key(MadeLand land, int x, int y, int z) {
        return y - land.y0 + land.ny * (z - land.z0 + land.nz * (x - land.x0));
    }

    private static void cleared(Find f, Carving of, long seed, Weather sky, List<String> wrong) {
        String who = f + " taken away, " + sky + ": ";
        double rise = Math.min(6.0, f.rise);
        double woods = sky == Weather.SAND ? 0.0 : 0.012;
        MadeLand land = MadeLand.under(of, seed, rise, sky, woods, Carving.YARD + 16);
        OldWorld.Site s = land.site(f, of);
        int[] before = levels(land, s, (x, y, z) -> false);
        land.once(of, s);
        land.withered();
        int foreign = 0;
        for (int x = s.x0 - 13; x <= s.x1 + 13; x++) {
            for (int z = s.z0 - 13; z <= s.z1 + 13; z++) {
                foreign += Groundwork.foreign(land, of, s, x, z);
            }
        }
        if (foreign > 0) {
            wrong.add(who + foreign + " blocks of its own count as somebody's");
        }
        if (land.looked(Groundwork.What.ROUND, of, s).made() > 0) {
            wrong.add(who + "the ground it was left on counts as somebody's");
        }
        // a road of plain cobblestone laid past it, as its own ground was strewn with: somebody's all the same
        Map<int[], String> road = new HashMap<>();
        for (int k = 0; k < 24; k++) {
            int x = s.x0 + 2 + k / 8;
            int z = s.z1 + 2 + k % 8;
            int y = land.ground(x, z);
            road.put(new int[] {x, y, z}, land.at(x, y, z));
            land.set(x, y, z, "minecraft:cobblestone");
        }
        int laid = 0;
        for (int[] c : road.keySet()) {
            laid += Groundwork.foreign(land, of, s, c[0], c[2]);
        }
        if (laid < 18 || land.looked(Groundwork.What.ROUND, of, s).made() < 12) {
            wrong.add(who + "a road somebody laid is not seen: " + laid);
        }
        road.forEach((c, was) -> land.set(c[0], c[1], c[2], was));
        // a torch is no building, and its ground is known
        int tx = s.x0 + 2;
        int tz = s.z1 + 9;
        int ty = land.ground(tx, tz) + 1;
        String over = land.at(tx, ty, tz);
        land.set(tx, ty, tz, "minecraft:torch");
        com.hexhaki.piece.ruin.Surroundings<String> lit = land.looked(Groundwork.What.ROUND, of, s);
        if (Groundwork.foreign(land, of, s, tx, tz) > 0 || lit.made() > 0 || lit.torches().size() != 1) {
            wrong.add(who + "a torch counts as a building");
        }
        land.set(tx, ty, tz, over);
        for (int k = 0; k < 9; k++) {
            land.set(s.x0 + 2, s.y + 6 + k, s.z0 + 2, "minecraft:cherry_planks");
        }
        if (Groundwork.foreign(land, of, s, s.x0 + 2, s.z0 + 2) != 9) {
            wrong.add(who + "what somebody built there is not seen");
        }
        for (int k = 0; k < 9; k++) {
            land.set(s.x0 + 2, s.y + 6 + k, s.z0 + 2, of.block(s.x0 + 2, 6 + k, s.z0 + 2).isEmpty() ? "minecraft:air" : land.of(of.block(s.x0 + 2, 6 + k, s.z0 + 2), 0));
        }
        s.state = OldWorld.GOES;
        land.work(Groundwork.What.CLEARED, of, s);
        int[] after = levels(land, s, (x, y, z) -> false);
        int off = 0;
        int most = 0;
        int seen = 0;
        int left = 0;
        int hollow = 0;
        for (int i = 0; i < after.length; i++) {
            int w = s.x1 - s.x0 + 1 + 2 * Carving.YARD + 4;
            int x = s.x0 - Carving.YARD - 2 + i % w;
            int z = s.z0 - Carving.YARD - 2 + i / w;
            if (of.away(x, z) > 13.0 && after[i] != before[i]) {
                wrong.add(who + "the ground far from it moved at " + x + " " + z);
                break;
            }
            if (of.away(x, z) <= 13.0) {
                seen++;
                off += Math.abs(after[i] - before[i]) > 1 ? 1 : 0;
                if (Boolean.getBoolean("ruins.why") && Math.abs(after[i] - before[i]) > 3) {
                    System.out.println(who + x + " " + z + ", away " + of.away(x, z) + ": " + after[i] + " for " + before[i] + ", " + land.at(x, after[i], z));
                }
                most = Math.max(most, Math.abs(after[i] - before[i]));
            }
            for (int y = s.y + of.y0; y < land.y0 + land.ny; y++) {
                int kind = land.kind(land.at(x, y, z));
                left += kind == Plot.MADE ? 1 : 0;
                if (Boolean.getBoolean("ruins.why") && kind == Plot.MADE) {
                    System.out.println(who + x + " " + y + " " + z + ", away " + of.away(x, z) + ", ground " + before[i] + ": " + land.at(x, y, z));
                }
                hollow += y < after[i] && kind == Plot.AIR ? 1 : 0;
                if (Boolean.getBoolean("ruins.why") && y < after[i] && kind == Plot.AIR) {
                    System.out.println(who + "hollow at " + x + " " + y + " " + z + ", away " + of.away(x, z) + ", ground " + before[i] + ", now " + after[i] + " " + land.at(x, after[i], z) + " " + land.at(x, y + 1, z));
                }
            }
        }
        if (off > seen / 50 || most > 3) {
            wrong.add(who + off + " of " + seen + " columns lie otherwise than before, by up to " + most);
        }
        if (left > 0 || hollow > 0) {
            wrong.add(who + left + " blocks of it are left, " + hollow + " hollows under the ground");
        }
        hang(land, (x, y, z) -> false, who, wrong);
    }

    /** The lie of a made-up world's islands. */
    private static OldWorld.Land land(long world) {
        double a = world * 1.7;
        return (x, z) -> 70 + (int) Math.round(7.0 * Math.sin(x * 0.021 + a) * Math.cos(z * 0.017 - a) + 2.0 * Math.sin(x * 0.09 + z * 0.07));
    }

    static void islands() {
        int[] n = new int[9];
        Map<Find, Integer> by = new EnumMap<>(Find.class);
        IntStream.range(0, 5 * 81).parallel().forEach(cell -> {
            long world = 1 + cell / 81;
            long seed = world * 104729L;
            int i = cell % 81 / 9 - 4;
            int j = cell % 9 - 4;
            double[] held = IslandField.held(i, j, seed);
            if (held == null) {
                return;
            }
            double[] is = {held[0], held[1], held[2], held[3], held[4], held[5], i, j};
            OldWorld.Land land = land(world);
            List<OldWorld.Site> sites = OldWorld.plan(is, seed, land);
            int[] village = VillageGround.chosen(is[0], is[1], seed);
            Strongholds.Site hold = Strongholds.on(is[0], is[1], seed);
            synchronized (n) {
                n[0]++;
                int great = 0;
                int villages = 0;
                for (OldWorld.Site s : sites) {
                    String who = "world " + world + ", island " + i + " " + j + ", " + s.find + ": ";
                    by.merge(s.find, 1, Integer::sum);
                    Check.that(village == null || s.away(village[0] * 16.0 + 8.0, village[1] * 16.0 + 8.0) >= (s.find.large() ? 160.0 : 120.0), who + "off the village");
                    Check.that(hold == null || !s.find.great() && s.away(hold.x(), hold.z()) >= 70.0, who + "off the stronghold, that is its island's great one");
                    int low = Integer.MAX_VALUE;
                    int high = Integer.MIN_VALUE;
                    for (int x = s.x0; x <= s.x1; x += 5) {
                        for (int z = s.z0; z <= s.z1; z += 5) {
                            Check.that(IslandField.field(x, z, seed) > IslandField.COAST, who + "on dry land");
                            low = Math.min(low, land.height(x, z));
                            high = Math.max(high, land.height(x, z));
                        }
                    }
                    Check.that(high - low <= s.find.rise + 6 && s.y >= low - 2 && s.y <= high + 2, who + "on level ground");
                    for (OldWorld.Site o : sites) {
                        Check.that(o == s || gap(o, s) >= OldWorld.LEAST_APART, who + "well away from " + o.find);
                    }
                    if (s.find.great()) {
                        great++;
                        double[] front = s.front(10.0);
                        Check.that(Math.hypot(front[0] - is[0], front[1] - is[1]) > Math.hypot(s.midX() - is[0], s.midZ() - is[1]), who + "looks out to sea");
                    } else if (s.find.hamlet()) {
                        villages++;
                    } else {
                        n[2]++;
                    }
                }
                n[5] += villages;
                n[6] += OldWorld.hamlets(is, seed);
                n[7] += is[2] >= OldWorld.WIDE_ISLE ? villages : 0;
                n[8] += is[2] >= OldWorld.WIDE_ISLE ? OldWorld.hamlets(is, seed) : 0;
                n[1] += great;
                n[3] += great == 0 && hold == null ? 1 : 0;
                Check.that(great <= 1 && sites.size() - villages <= 2 && villages <= 2, "one great find on an island and one small one, no more, and two ruined villages at most");
                Check.that(sites.stream().map(s -> s.find).distinct().count() == sites.size(), "nothing twice on one island");
                List<OldWorld.Site> before = new ArrayList<>(sites);
                before.removeIf(s -> s.find.hamlet());
                List<OldWorld.Site> later = OldWorld.hamlets(is, seed, land, before);
                Check.that(later.size() == villages && OldWorld.hamlets(is, seed, land, sites).isEmpty(), "an island of before gets the same ruined villages, once");
                for (OldWorld.Site s : later) {
                    Check.that(OldWorld.room(before, s) && !OldWorld.room(sites, s), "room for it before, none after");
                }
                Check.that(OldWorld.text(sites).equals(OldWorld.text(OldWorld.plan(is, seed, land))), "the same island twice");
                n[4] += sites.stream().anyMatch(s -> OldWorld.meant(is, seed, s.find)) ? 1 : 0;
                if (!sites.isEmpty()) {
                    OldWorld.Site gone = sites.get(0);
                    gone.state = OldWorld.NEVER;
                    OldWorld.Site other = OldWorld.anew(is, seed, land, sites, gone.find);
                    Check.that(other == null || other.find == gone.find && other.away(gone.midX(), gone.midZ()) > 5.0, "somebody's ground given up for other ground");
                    gone.state = OldWorld.STANDS;
                    Check.that(OldWorld.anew(is, seed, land, sites, gone.find) == null, "what stands does not move");
                }
            }
        });
        System.out.println("  " + n[0] + " islands: " + n[1] + " great finds, " + n[2] + " small ones, " + n[3] + " islands without a great one, " + n[4] + " with what they were meant to have, " + n[5] + " ruined villages of " + n[6] + ", " + by.size() + " kinds");
        if (Boolean.getBoolean("ruins.why")) {
            System.out.println("  " + by);
        }
        Check.that(n[0] >= 60 && n[3] <= n[0] / 12, "hardly an island without its great find");
        Check.that(n[2] > n[0] / 4 && n[2] < n[0] * 3 / 4, "a small find on some islands only");
        Check.that(n[7] >= n[8] * 0.9 && n[5] > n[0] / 3, "the ruined villages find their ground where an island has the room");
        by.keySet().removeIf(Find::vault); // three to a world (VaultTests)
        Check.that(by.size() == Arrays.stream(Find.values()).filter(f -> !f.vault()).count(), "every find is somewhere (" + by.size() + ")");
    }

    private static double gap(OldWorld.Site a, OldWorld.Site b) {
        return Math.hypot(Math.max(0, Math.max(a.x0 - b.x1, b.x0 - a.x1)), Math.max(0, Math.max(a.z0 - b.z1, b.z0 - a.z1)));
    }

    /** An island saved when it was given a dozen finds: what it keeps, what goes, what is forgotten. */
    static void thinned() {
        Random r = new Random(77);
        int taken = 0;
        Find[] kinds = Find.values();
        for (int k = 0; k < 4000; k++) {
            List<OldWorld.Site> all = new ArrayList<>();
            int many = 1 + r.nextInt(12);
            for (int i = 0; i < many; i++) {
                int x = r.nextInt(700) - 350;
                int z = r.nextInt(700) - 350;
                all.add(new OldWorld.Site(kinds[r.nextInt(kinds.length)], r.nextLong(), x, 70, z, 0, new int[] {x, z, x + 30, z + 30}, r.nextInt(4)));
            }
            double[] is = {0.0, 0.0, 400.0, 1.0, 1.0, 1.0, k % 60, k / 60};
            boolean hold = Strongholds.on(0.0, 0.0, 5L + k) != null;
            List<OldWorld.Site> left = OldWorld.thinned(is, 5L + k, all);
            int great = 0;
            int small = 0;
            for (OldWorld.Site s : left) {
                if (s.state == OldWorld.GOES) {
                    taken++;
                    Check.that(all.stream().anyMatch(o -> o.seed == s.seed && (o.state == OldWorld.STANDS || o.state == OldWorld.RISES)), "only what stands is taken away");
                } else if (s.state != OldWorld.NEVER) {
                    great += s.find.great() ? 1 : 0;
                    small += s.find.great() || s.find.hamlet() ? 0 : 1;
                }
            }
            Check.that(great <= (hold ? 0 : 1) && small <= 1, "one great one and one small one are left");
            for (OldWorld.Site s : all) {
                Check.that(s.state != OldWorld.STANDS || left.stream().anyMatch(o -> o.seed == s.seed), "what stands is never forgotten: kept or taken away");
            }
            boolean vault = all.stream().anyMatch(s -> s.find.vault() && s.state == OldWorld.STANDS);
            Check.that(!vault || hold || left.stream().anyMatch(s -> s.find.vault() && s.state == OldWorld.STANDS), "a vault that stands comes before anything");
            Check.that(OldWorld.read(OldWorld.text(left)).size() == left.size(), "saved as it is");
            List<OldWorld.Site> twice = OldWorld.thinned(is, 5L + k, left);
            Check.that(OldWorld.text(twice).equals(OldWorld.text(left)), "gone through once, nothing more goes");
        }
        Check.that(taken > 4000, "much is taken away (" + taken + ")");
    }

    static void saved() {
        String text = "skull 42 10 71 -20 3 -30 -60 40 20 2;lion -9 5 64 5 0 0 0 9 9 0;no_such 1 2 3 4 5 6 7 8 9 0;tower 1 2 3;";
        List<OldWorld.Site> read = OldWorld.read(text);
        Check.that(read.size() == 2 && read.get(0).find == Find.SKULL && read.get(0).state == OldWorld.STANDS && read.get(1).seed == -9L && read.get(1).y == 64, "read as they were saved");
        Check.that(text.startsWith(OldWorld.text(read)) && OldWorld.read("").isEmpty(), "saved as they were read");
    }

    static void loot() {
        Random r = new Random(5);
        int full = 0;
        Set<String> items = new HashSet<>();
        for (int k = 0; k < 4000; k++) {
            List<String[]> chest = RuinLoot.chest(k % 2 == 0 ? Find.SKULL : Find.CAMP, r::nextInt);
            Check.that(!chest.isEmpty() && chest.size() <= 27, "a chest is never empty");
            List<String[]> barrel = RuinLoot.barrel(r::nextInt);
            full += barrel.isEmpty() ? 0 : 1;
            strewn(chest.stream().mapToInt(one -> Integer.parseInt(one[1])).toArray(), 27, r);
            for (List<String[]> in : List.of(chest, barrel)) {
                for (String[] one : in) {
                    items.add(one[0]);
                    Check.that(Integer.parseInt(one[1]) > 0 && Integer.parseInt(one[1]) <= 64, one[0] + ": a count of it");
                }
            }
        }
        Check.that(full > 1500 && full < 2100, "about half the barrels hold something (" + full + ")");
        Check.that(items.size() > 15, "many things to find (" + items.size() + ")");
        // nothing tidy: the first thing drawn anywhere in the chest, before the others or after them, in one pile or in several
        int[] first = new int[27];
        int before = 0;
        int split = 0;
        for (int k = 0; k < 27000; k++) {
            List<Strewn.Pile> piles = strewn(new int[] {16, 9, 5, 1, 1}, 27, r);
            int a = piles.stream().filter(p -> p.of() == 0).mapToInt(Strewn.Pile::slot).min().orElseThrow();
            int e = piles.stream().filter(p -> p.of() == 4).mapToInt(Strewn.Pile::slot).min().orElseThrow();
            first[e]++;
            before += piles.stream().filter(p -> p.of() == 3).mapToInt(Strewn.Pile::slot).min().orElseThrow() < e ? 1 : 0;
            split += piles.stream().filter(p -> p.of() == 0).count() > 1 ? 1 : 0;
            Check.that(a >= 0, "all of them there");
        }
        for (int slot = 0; slot < 27; slot++) {
            Check.that(first[slot] > 800 && first[slot] < 1200, "every slot as likely as another: " + slot + " " + first[slot]);
        }
        Check.that(before > 13000 && before < 14000, "in no order: " + before);
        Check.that(split > 16000 && split < 24000, "often in more piles than one: " + split);
        strewn(new int[] {}, 27, r);
        strewn(new int[] {5, 5}, 0, r);
        strewn(new int[] {64, 64, 64}, 2, r);
    }

    /** {@code counts} strewn: nothing lost or made while there is a slot for each, no slot twice, a third of them left empty. */
    private static List<Strewn.Pile> strewn(int[] counts, int slots, Random r) {
        List<Strewn.Pile> piles = Strewn.over(counts, slots, r::nextInt);
        Set<Integer> taken = new HashSet<>();
        int[] there = new int[counts.length];
        for (Strewn.Pile p : piles) {
            Check.that(p.count() > 0 && p.slot() >= 0 && p.slot() < slots && taken.add(p.slot()), "each pile a slot of its own");
            there[p.of()] += p.count();
        }
        for (int k = 0; k < Math.min(counts.length, slots); k++) {
            Check.that(there[k] == counts[k], "nothing lost, nothing made: " + there[k] + " of " + counts[k]);
        }
        Check.that(piles.size() <= Math.max(Math.min(counts.length, slots), slots * 2 / 3), "not filled up: " + piles.size());
        return piles;
    }

    static void wiring() throws Exception {
        String server = Files.readString(new File("src/main/java/com/hexhaki/piece/server/RuinServer.java").toPath());
        Check.that(server.contains("System.nanoTime() + TownJob.spare(LEAST, MOST)") && server.contains("new PriorityBlockingQueue<>()") && !server.contains("MIN_PRIORITY"), "a share of a tick and no more, the rest on a thread of its own");
        Check.that(!server.contains("m_46749_"), "no chunk is waited for");
        // its ways through: an island gone through once, what goes, what lay in its chests, what somebody built
        for (String must : new String[] {"OldWorld.thinned(", "saved.thin.add(one.getKey())", "Groundwork.What.CLEARED", "Groundwork.foreign(", "work.theirs > 0", "stays(level, work)", "emptied(level, work, of)", "HangingEntity.class", "OldWorld.greatOne("}) {
            Check.that(server.contains(must), "the server does it: " + must);
        }
        String empties = server.substring(server.indexOf("private static boolean emptied("), server.indexOf("private static List<BlockPos> spots("));
        Check.that(empties.indexOf("chest.m_6836_(i, in.get(") > 0 && empties.indexOf("chest.m_6836_(i, in.get(") < empties.indexOf("ItemStack.f_41583_"), "nothing is taken out before it lies elsewhere");
        String plot = Files.readString(new File("src/main/java/com/hexhaki/piece/server/LandPlot.java").toPath());
        Check.that(plot.split("m_8055_\\(", -1).length == 3 && plot.split("this.known\\(x, z\\)", -1).length >= 4, "no block is asked for in a chunk that is not there");
        Check.that(Files.readString(new File("src/main/java/com/hexhaki/piece/server/TreasureServer.java").toPath()).contains("RuinServer.covers"), "no treasure under a find");
        Check.that(Files.readString(new File("src/main/java/com/hexhaki/piece/server/PieceCommands.java").toPath()).contains("RuinServer.go("), "a command goes to one");
        for (String tag : new String[] {"wild", "trunks", "grown", "under"}) {
            Check.that(new File("src/main/resources/data/hexhaki/tags/blocks/growth/" + tag + ".json").isFile(), "the tag " + tag);
        }
    }
}
