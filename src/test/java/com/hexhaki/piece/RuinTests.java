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
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.RuinLoot;
import com.hexhaki.piece.world.IslandField;
import com.hexhaki.piece.world.Strongholds;
import com.hexhaki.piece.world.VillageGround;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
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
        islands();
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
    private static final class Yard {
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

        boolean in(int x, int y, int z) {
            return x >= this.x0 && x < this.x0 + this.nx && z >= this.z0 && z < this.z0 + this.nz && y >= this.low && y < this.low + this.ny;
        }

        String get(int x, int y, int z) {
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
                for (String s : new String[] {of.floor(x, z), of.plant(x, z)}) {
                    if (!s.isEmpty() && !s.startsWith("#") && seen.add(s) && wrong(s) != null) {
                        wrong.add(who + s + ": " + wrong(s));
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
    private static boolean stand(Yard yard, int x, int y, int z) {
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

    private static List<int[]> steps(Yard yard, int[] c) {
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

    static void islands() {
        int islands = 0;
        int bare = 0;
        int great = 0;
        int out = 0;
        Map<Find, Integer> by = new EnumMap<>(Find.class);
        for (long world = 1; world <= 3; world++) {
            long seed = world * 104729L;
            for (int i = -2; i <= 2; i++) {
                for (int j = -2; j <= 2; j++) {
                    double[] held = IslandField.held(i, j, seed);
                    if (held == null) {
                        continue;
                    }
                    double[] is = {held[0], held[1], held[2], held[3], held[4], held[5], i, j};
                    double a = world * 1.7;
                    OldWorld.Land land = (x, z) -> 70 + (int) Math.round(7.0 * Math.sin(x * 0.021 + a) * Math.cos(z * 0.017 - a) + 2.0 * Math.sin(x * 0.09 + z * 0.07));
                    List<OldWorld.Site> sites = OldWorld.plan(is, seed, land);
                    islands++;
                    bare += sites.size() < 4 ? 1 : 0;
                    Set<Find> once = new HashSet<>();
                    Set<String> kin = new HashSet<>();
                    int[] village = VillageGround.chosen(is[0], is[1], seed);
                    Strongholds.Site hold = Strongholds.on(is[0], is[1], seed);
                    for (OldWorld.Site s : sites) {
                        String who = "world " + world + ", island " + i + " " + j + ", " + s.find + ": ";
                        by.merge(s.find, 1, Integer::sum);
                        Check.that(once.add(s.find) && (s.find.kin.isEmpty() || kin.add(s.find.kin)), who + "only once on its island");
                        Check.that(village == null || s.away(village[0] * 16.0 + 8.0, village[1] * 16.0 + 8.0) >= (s.find.great() ? 160.0 : 120.0), who + "off the village");
                        Check.that(hold == null || s.away(hold.x(), hold.z()) >= 70.0, who + "off the stronghold");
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
                            Check.that(o == s || o.x0 > s.x1 + 20 || o.x1 < s.x0 - 20 || o.z0 > s.z1 + 20 || o.z1 < s.z0 - 20 || Math.hypot(Math.max(0, Math.max(o.x0 - s.x1, s.x0 - o.x1)), Math.max(0, Math.max(o.z0 - s.z1, s.z0 - o.z1))) >= 24.0, who + "clear of " + o.find);
                        }
                        if (s.find.great()) {
                            great++;
                            double[] front = s.front(10.0);
                            out += Math.hypot(front[0] - is[0], front[1] - is[1]) > Math.hypot(s.midX() - is[0], s.midZ() - is[1]) ? 1 : 0;
                        }
                    }
                    Check.that(OldWorld.text(sites).equals(OldWorld.text(OldWorld.plan(is, seed, land))), "the same island twice");
                    if (!sites.isEmpty()) {
                        OldWorld.Site gone = sites.get(0);
                        gone.state = OldWorld.NEVER;
                        OldWorld.Site other = OldWorld.anew(is, seed, land, sites, gone.find);
                        Check.that(other == null || other.find == gone.find && other.away(gone.midX(), gone.midZ()) > 5.0, "somebody's ground given up for other ground");
                        gone.state = OldWorld.STANDS;
                        Check.that(OldWorld.anew(is, seed, land, sites, gone.find) == null, "what stands does not move");
                    }
                }
            }
        }
        System.out.println("  " + islands + " islands, " + by.values().stream().mapToInt(n -> n).sum() + " finds, " + great + " great, " + bare + " islands with less than four");
        if (Boolean.getBoolean("ruins.why")) {
            System.out.println("  " + by);
        }
        Check.that(islands >= 12 && bare <= islands / 12, "hardly an island without its finds");
        Check.that(out == great, "every great find looks out to sea (" + out + " of " + great + ")");
        Check.that(by.size() == Find.values().length, "every find is somewhere (" + by.size() + ")");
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
            List<Integer> slots = RuinLoot.slots(chest.size(), 27, r::nextInt);
            Check.that(slots.size() == chest.size() && new HashSet<>(slots).size() == slots.size() && slots.stream().allMatch(s -> s >= 0 && s < 27), "each thing a slot of its own");
            for (List<String[]> in : List.of(chest, barrel)) {
                for (String[] one : in) {
                    items.add(one[0]);
                    Check.that(Integer.parseInt(one[1]) > 0 && Integer.parseInt(one[1]) <= 64, one[0] + ": a count of it");
                }
            }
        }
        Check.that(full > 1500 && full < 2100, "about half the barrels hold something (" + full + ")");
        Check.that(items.size() > 15, "many things to find (" + items.size() + ")");
    }

    static void wiring() throws Exception {
        String server = Files.readString(new File("src/main/java/com/hexhaki/piece/server/RuinServer.java").toPath());
        Check.that(server.contains("System.nanoTime() + A_TICK") && server.contains("Thread.MIN_PRIORITY"), "a share of a tick and no more, the rest on a thread of its own");
        Check.that(!server.contains("m_46749_"), "no chunk is waited for");
        Check.that(Files.readString(new File("src/main/java/com/hexhaki/piece/server/TreasureServer.java").toPath()).contains("RuinServer.covers"), "no treasure under a find");
        Check.that(Files.readString(new File("src/main/java/com/hexhaki/piece/server/PieceCommands.java").toPath()).contains("RuinServer.go("), "a command goes to one");
        for (String tag : new String[] {"wild", "trunks", "grown", "under"}) {
            Check.that(new File("src/main/resources/data/hexhaki/tags/blocks/growth/" + tag + ".json").isFile(), "the tag " + tag);
        }
    }
}
