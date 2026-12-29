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
import com.hexhaki.piece.ruin.Door;
import com.hexhaki.piece.ruin.Find;
import com.hexhaki.piece.ruin.Joints;
import com.hexhaki.piece.ruin.Mesh;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.VaultIsles;
import com.hexhaki.piece.ruin.VaultPlan;
import com.hexhaki.piece.ruin.VaultPlan.Trial;
import com.hexhaki.piece.vault.Colossus;
import com.hexhaki.piece.vault.Held;
import com.hexhaki.piece.vault.Hints;
import com.hexhaki.piece.vault.Nook;
import com.hexhaki.piece.vault.Relic;
import com.hexhaki.piece.vault.Renewal;
import com.hexhaki.piece.vault.Scene;
import com.hexhaki.piece.vault.Show;
import com.hexhaki.piece.vault.Trials;
import com.hexhaki.piece.vault.VaultSounds;
import com.hexhaki.piece.vault.VaultState;
import com.hexhaki.piece.ui.VaultClockView;
import com.hexhaki.piece.world.IslandField;
import com.hexhaki.piece.world.Seas;
import com.hexhaki.piece.world.Strongholds;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** The vaults of the old world: their halls can be walked from the door to the hoard, door by door and no sooner; their trials can always be done; their relics come over the sea. */
public final class VaultTests {
    private static final Find[] VAULTS = {Find.VAULT_SUN, Find.VAULT_DRAGON, Find.VAULT_DEEP};

    private VaultTests() {
    }

    public static void main(String[] args) throws Exception {
        Thread[] all = new Thread[3];
        Throwable[] failed = new Throwable[3];
        for (int i = 0; i < 3; i++) {
            int k = i;
            all[i] = new Thread(() -> halls(VAULTS[k], 11L + k * 7L));
            all[i].setUncaughtExceptionHandler((t, e) -> failed[k] = e);
            all[i].start();
        }
        trials();
        held();
        solved();
        door();
        relics();
        state();
        clock();
        renewed();
        placed();
        handed();
        scene();
        moves();
        nooks();
        assets();
        for (int i = 0; i < 3; i++) {
            try {
                all[i].join();
            } catch (InterruptedException stop) {
                throw new IllegalStateException(stop);
            }
            if (failed[i] != null) {
                throw new AssertionError(VAULTS[i] + ": " + failed[i], failed[i]);
            }
        }
        seal();
        Check.done("VaultTests");
    }

    // ------------------------------------------------------------------------------------------------- walked
    /** The vault as blocks one can stand on, stand in, or neither. */
    private static final class Walk {
        final Carving c;
        final Set<Long> gone = new HashSet<>();

        Walk(Carving c) {
            this.c = c;
        }

        static long key(int x, int y, int z) {
            return (long) (x + 512) << 40 | (long) (y + 512) << 20 | z + 512;
        }

        String at(int x, int y, int z) {
            String s = this.gone.contains(key(x, y, z)) ? "" : this.c.block(x, y, z);
            return s.equals("#air") ? "" : s;
        }

        void open(List<int[]> blocks) {
            blocks.forEach(b -> this.gone.add(key(b[0], b[1], b[2])));
        }

        /** 0 nothing in the way, 1 half a block, 2 a whole one, 3 a ladder. */
        int fills(int x, int y, int z) {
            String s = this.at(x, y, z);
            if (s.isEmpty() && y < 0 && x > this.c.x0 && x < this.c.x0 + this.c.nx - 1 && z > this.c.z0 && z < this.c.z0 + this.c.nz - 1) {
                return this.gone.contains(key(x, y, z)) || !this.c.block(x, y, z).isEmpty() ? 0 : 2; // earth
            }
            if (s.isEmpty()) {
                return y < 0 ? 2 : 0;
            }
            if (s.contains("ladder")) {
                return 3;
            }
            for (String thin : new String[] {"carpet", "candle", "vine", "fern", "grass[", "azure", "poppy", "cobweb", "chain", "skull"}) {
                if (s.contains(thin)) {
                    return 0;
                }
            }
            return s.contains("slab") && s.contains("bottom") || s.contains("stairs") && s.contains("half=bottom") || s.contains("campfire") || s.contains("lantern") && !s.contains("sea") ? 1 : 2;
        }

        /** Everywhere one gets to on foot from the front, a step of a block up and any fall down. */
        Set<Long> walk() {
            Set<Long> seen = new HashSet<>();
            ArrayDeque<int[]> next = new ArrayDeque<>();
            int[] from = {0, 0, 7};
            while (this.fills(from[0], from[1], from[2]) > 1) {
                from[1]++;
            }
            next.add(from);
            seen.add(key(from[0], from[1], from[2]));
            while (!next.isEmpty()) {
                int[] a = next.poll();
                for (int k = 0; k < 4; k++) {
                    int x = a[0] + (k == 0 ? 1 : k == 1 ? -1 : 0);
                    int z = a[2] + (k == 2 ? 1 : k == 3 ? -1 : 0);
                    if (Math.abs(x) > 40 || z > 26 || z < -70) {
                        continue;
                    }
                    for (int up = 1; up >= 0; up--) {
                        int y = a[1] + up;
                        if (this.fills(x, y, z) == 2 || this.fills(x, y + 1, z) != 0 && this.fills(x, y + 1, z) != 3 || up == 1 && this.fills(a[0], a[1] + 2, a[2]) == 2) {
                            continue;
                        }
                        while (y > this.c.y0 && this.fills(x, y, z) == 0 && this.fills(x, y - 1, z) == 0) {
                            y--;
                        }
                        if (seen.add(key(x, y, z))) {
                            next.add(new int[] {x, y, z});
                        }
                    }
                }
                if (this.fills(a[0], a[1], a[2]) == 3 && this.fills(a[0], a[1] + 1, a[2]) != 2 && seen.add(key(a[0], a[1] + 1, a[2]))) {
                    next.add(new int[] {a[0], a[1] + 1, a[2]});
                }
            }
            return seen;
        }
    }

    private static boolean reached(Set<Long> seen, int x, int y, int z) {
        return seen.contains(Walk.key(x, y, z)) || seen.contains(Walk.key(x, y + 1, z));
    }

    private static String where = "";

    private static int deepest(Set<Long> seen) {
        int part = VaultPlan.OUTSIDE;
        for (long k : seen) {
            int[] at = {(int) (k >> 40) - 512, (int) (k >> 20 & 0xFFFFF) - 512, (int) (k & 0xFFFFF) - 512};
            int p = VaultPlan.part(at[0], at[1], at[2]);
            if (p > part) {
                part = p;
                where = p + " at " + Arrays.toString(at);
            }
        }
        return part;
    }

    /** Whatever moves in it is lit by the open air before it: the light in stone is none, and what is drawn with it is black. */
    private static void lamps(Walk w, int stage, long seed, Find f) {
        VaultState v = new VaultState(seed);
        v.stage = stage;
        for (Scene.Thing t : Scene.things(v, 0, new int[4])) {
            if (t.kind() == Show.Kind.RAY) {
                continue; // light itself
            }
            int open = 0;
            double[][] lamps = Show.lamps(t.kind(), t.quarters());
            for (double[] at : lamps) {
                open += w.fills((int) Math.floor(t.at()[0] + 0.5 + at[0]), (int) Math.floor(t.at()[1] + at[1]), (int) Math.floor(t.at()[2] + 0.5 + at[2])) == 2 ? 0 : 1;
            }
            Check.that(open > 0 && open * 2 >= lamps.length, f + ": light falls on " + t.name() + ", " + open + " of its " + lamps.length + " places lie open");
        }
    }

    /** A click held down is one touch: the game sends it again every four ticks, and a fire touched twice is as it was. */
    private static void held() throws java.io.IOException {
        UUID who = new UUID(1L, 2L);
        for (long seed = 0; seed < 200; seed++) {
            for (int every = 4; every <= Held.GAP; every++) {
                Held held = new Held();
                int[] fires = Trials.start(Trial.FIRES, seed);
                int was = fires[0];
                int touched = 0;
                long now = 100L + seed;
                // each fire in turn, held for a while, the hand going from one to the next at once
                for (int k = 0; k < 9; k++) {
                    for (int t = 0; t < 4 + seed % 30; t += every) {
                        if (!held.still(who, "fire " + k, now + t)) {
                            Trials.Fires.touch(fires, k);
                            touched++;
                        }
                    }
                    now += 4 + seed % 30;
                    was ^= Trials.Fires.cross(k);
                }
                Check.that(touched == 9 && fires[0] == was, "a held click touches once, every " + every + " ticks: " + touched);
            }
            Held held = new Held();
            Check.that(!held.still(who, "a", 10) && !held.still(who, "a", 11 + Held.GAP) && !held.still(new UUID(3L, 4L), "a", 12 + Held.GAP) && !held.still(who, "b", 12 + Held.GAP) && !held.still(who, "a", 13 + Held.GAP),
                "a second tap, another's hand and another thing are touches of their own");
        }
        String server = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/VaultServer.java"));
        Check.that(server.split("v\\.held\\.still\\(p\\.m_20148_\\(\\)", -1).length == 3 && server.split("trial\\(level, v, i, ", -1).length == 3, "each of the two ways to touch a trial's things counts a held click once");
    }

    /** An operator's word does every puzzle of a vault, from the sealed door to the guardian's gate and no further, whatever has been done to them before. */
    private static void solved() {
        for (long seed = 0; seed < 150; seed++) {
            VaultState v = new VaultState(seed);
            java.util.Random r = new java.util.Random(seed);
            Check.that(v.puzzles() == 4, "a door and three trials");
            for (int left = 4; left > 0; left--) {
                int i = v.trial();
                for (int k = 0; i >= 0 && k < seed % 9 && v.trial() == i; k++) {
                    v.touch(i, r.nextInt(4));
                }
                if (i >= 0 && v.trial() != i) {
                    continue; // done by chance
                }
                Check.that(v.puzzles() == left && v.solve() && v.puzzles() == left - 1, "seed " + seed + ": one more is done, " + (left - 1) + " left");
                Check.that(i < 0 || Hints.left(v.of(i), seed, v.done[i]) == 0 || v.of(i) == Trial.BELLS, "and it lies there done");
            }
            Check.that(v.stage == VaultState.GUARDIAN && !v.solve() && v.stage == VaultState.GUARDIAN, "the guardian is nobody's puzzle");
        }
    }

    /** The round door: all of it in front of the stone behind it, no part level with another that shows through, its signs whole and in their panels. */
    private static void door() throws java.io.IOException {
        for (int look = 0; look < 3; look++) {
            int faces = 0;
            for (int i = 0; i < 3; i++) {
                Mesh m = Door.ring(i, look);
                faces += m.faces;
                for (int k = 0; k < m.faces; k++) {
                    Check.that(m.way[k] != 2 && (m.way[k] != 3 || m.box[k * 6 + 5] > 0.05), "nothing of the door lies level with the stone behind it, or in it");
                    for (int a = 0; a < 3; a++) {
                        Check.that(Math.floor(m.box[k * 6 + a]) + 1.0 >= m.box[k * 6 + 3 + a], "a face of the door keeps to one stone's texture");
                    }
                }
            }
            for (int k = 0; k <= Door.SIGNS; k++) {
                int sign = k == Door.SIGNS ? k + look : k;
                Mesh m = Door.sign(sign, look);
                faces += m.faces * (k == Door.SIGNS ? 3 : 1);
                double[] size = Door.size(sign);
                Check.that(m.faces > 0 && size[1] <= 0.75 && size[0] <= (k == Door.SIGNS ? 1.6 : 0.95), "sign " + sign + " fits its panel");
            }
            Check.that(faces < 11_000, "the door is drawn in few enough faces: " + faces);
        }
        for (Show.Kind kind : Show.Kind.values()) {
            for (int turn = 0; turn < 4; turn++) {
                double[][] straight = Show.lamps(kind, 0);
                double[][] turned = Show.lamps(kind, turn);
                for (int k = 0; k < straight.length; k++) {
                    double[] to = Scene.turn(turn, straight[k][0], straight[k][2]);
                    Check.that(Math.hypot(to[0] - turned[k][0], to[1] - turned[k][2]) < 1.0E-9 && turned[k][1] == straight[k][1], "the light is looked for where a turned " + kind + " looks");
                }
            }
        }
        String drawn = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/vault/VaultPieceRenderer.java"));
        Check.that(drawn.contains("this.art.begin(stack, buffers, light(piece, light),") && drawn.contains("Show.lamps(piece.kind(), piece.quarters())"), "what moves is drawn with the light before it, not with what its eyes see");
    }

    private static void halls(Find f, long seed) {
        VaultPlan plan = new VaultPlan(seed);
        Carving c = f.carve(seed);
        Walk w = new Walk(c);
        lamps(w, VaultState.SEALED, seed, f);
        String of = f + " " + Arrays.toString(plan.trials) + ": ";
        Check.that(deepest(w.walk()) == VaultPlan.OUTSIDE, of + "the seal lets nobody in: " + where);
        w.open(VaultPlan.seal());
        for (int i = 0; i < 3; i++) {
            Set<Long> seen = w.walk();
            Check.that(deepest(seen) == i, of + "eye " + i + " shuts off what lies under it, and nothing over it: " + where);
            int[] in = VaultPlan.of(i, 0, 0, -2);
            Check.that(reached(seen, in[0], in[1], in[2]), of + "the chamber of eye " + i + " is walked into");
            waits(w, seen, i, of);
            pieces(w, seen, plan, i, of);
            // back up again from the lowest floor of what is open
            VaultPlan.opening(i).forEach(w::open);
            if (i == 2) {
                VaultPlan.gate().forEach(w::open);
            }
        }
        lamps(w, VaultState.OPEN, seed, f);
        Set<Long> seen = w.walk();
        Check.that(deepest(seen) == 3, of + "the gate leads to the guardian, and no farther: " + where);
        Check.that(reached(seen, 0, VaultPlan.HALL, VaultPlan.CZ + 8), of + "his hall is walked into");
        waits(w, seen, 3, of);
        VaultPlan.hoard().forEach(w::open);
        seen = w.walk();
        Check.that(deepest(seen) == 4 && reached(seen, 0, VaultPlan.HALL, VaultPlan.CZ + VaultPlan.HALF + 8), of + "what he guards is walked into");
        int chests = 0;
        for (int x = c.x0; x < c.x0 + c.nx; x++) {
            for (int z = c.z0; z < c.z0 + c.nz; z++) {
                for (int y = c.y0; y < c.y0 + c.ny; y++) {
                    if (c.block(x, y, z).startsWith("minecraft:chest")) {
                        chests++;
                        boolean near = false;
                        for (int dx = -2; dx <= 2; dx++) {
                            for (int dz = -2; dz <= 2; dz++) {
                                near |= reached(seen, x + dx, y, z + dz) || reached(seen, x + dx, y - 1, z + dz);
                            }
                        }
                        Check.that(near, of + "one gets to the chest at " + x + " " + y + " " + z);
                    }
                }
            }
        }
        Check.that(chests >= 6, of + "chests worth the way: " + chests);
        for (int stage = 0; stage <= VaultState.OPEN; stage++) {
            double[] b = VaultPlan.back(stage);
            int x = (int) Math.floor(b[0]);
            int y = (int) b[1];
            int z = (int) Math.floor(b[2]);
            Check.that(w.fills(x, y + 1, z) == 0 && w.fills(x, y, z) < 2 && w.fills(x, y - 1, z) == 2, of + "one is set back on firm ground at stage " + stage + ": " + w.at(x, y, z) + " on " + w.at(x, y - 1, z));
            Check.that(VaultPlan.part(b[0], b[1], b[2]) <= VaultPlan.open(stage), of + "one is set back where one may be at stage " + stage);
        }
        // every hollow of it is some part's, and light reaches all of them: nothing hatches in the dark
        light(c, of);
        guardianLit(c, f.look(), seed, of);
    }

    /** What a trial is done with stands free, where one can come up to it. */
    private static void pieces(Walk w, Set<Long> seen, VaultPlan plan, int i, String of) {
        List<int[]> at = new ArrayList<>();
        switch (plan.trials[i]) {
            case KINGS -> at.addAll(Arrays.asList(Trials.Kings.AT));
            case BELLS -> {
                at.addAll(Arrays.asList(Trials.Bells.AT));
                at.add(Trials.Bells.DRUM);
            }
            case STONES -> {
                for (int p = 0; p < Trials.Stones.COLUMNS * Trials.Stones.ROWS; p++) {
                    int[] c = Trials.Stones.corner(p);
                    at.add(new int[] {c[0] + 1, c[1] - 1});
                }
            }
            case FIRES -> {
                for (int k = 0; k < 9; k++) {
                    at.add(Trials.Fires.at(k));
                }
            }
            case MIRRORS -> {
                Trials.Mirrors m = Trials.Mirrors.of(plan.seed);
                for (int node : m.mirrors) {
                    at.add(Trials.Mirrors.at(node % Trials.Mirrors.N, node / Trials.Mirrors.N));
                }
            }
        }
        for (int[] a : at) {
            boolean near = false;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    int[] p = VaultPlan.of(i, a[0] + dx, 0, a[1] + dz);
                    near |= reached(seen, p[0], p[1], p[2]);
                }
            }
            Check.that(near, of + plan.trials[i] + " at " + Arrays.toString(a) + " can be come up to");
        }
        int[] far = VaultPlan.of(i, 0, 0, -VaultPlan.DEEP + 1);
        Check.that(reached(seen, far[0], far[1], far[2]), of + "the far wall of chamber " + i + " is reached");
    }

    /** Where those who came along wait: on firm ground that is walked to, by the door of a chamber, out of the guardian's hall, nobody in another's place. */
    private static void waits(Walk w, Set<Long> seen, int part, String of) {
        List<double[]> all = new ArrayList<>();
        for (int k = 0; k < 6; k++) {
            double[] p = Scene.waits(part, k);
            int x = (int) Math.round(p[0]);
            int y = (int) Math.round(p[1]);
            int z = (int) Math.round(p[2]);
            Check.that(reached(seen, x, y, z) && w.fills(x, y, z) < 2 && w.fills(x, y + 1, z) == 0 && w.fills(x, y - 1, z) == 2, of + "one waits on firm ground in part " + part + ", place " + k + ": "
                + w.at(x, y, z) + " on " + w.at(x, y - 1, z));
            Check.that(VaultPlan.part(p[0], p[1] + 0.2, p[2]) == part, of + "and in the part they are in: " + part + ", place " + k);
            Check.that(part < 3 || p[2] < VaultPlan.CZ - VaultPlan.HALF - 1, of + "out of the hall itself");
            for (double[] o : all) {
                Check.that(Math.hypot(o[0] - p[0], o[2] - p[2]) > 1.5, of + "nobody waits in another's place");
            }
            all.add(p);
        }
    }

    /** The guardian is as light as its hall: with the trials over, the eye over it is open and gives no light any more, and it was drawn black. */
    private static void guardianLit(Carving c, int look, long seed, String of) {
        VaultState v = new VaultState(seed);
        v.stage = VaultState.GUARDIAN;
        Map<String, String> now = new HashMap<>();
        for (Scene.Block b : Scene.blocks(v, look)) {
            now.put(b.x() + " " + b.y() + " " + b.z(), b.state().isEmpty() ? "#air" : b.state());
        }
        int ny = Math.min(c.ny, 26 - c.y0);
        byte[] lit = lit(c, ny, new BitSet(), now);
        // on its dais and wherever it goes in its hall
        for (double[] at : new double[][] {{0, 0}, {6, 0}, {-6, 0}, {0, 6}, {0, -6}, {6.5, 6.5}, {-6.5, -6.5}}) {
            int most = 0;
            for (double[] lamp : Colossus.LAMPS) {
                int x = (int) Math.floor(at[0] + 0.5 + lamp[0]) - c.x0;
                int y = (int) Math.floor(VaultPlan.HALL + 1.0 + lamp[1]) - c.y0;
                int z = VaultPlan.CZ + (int) Math.floor(at[1] + 0.5 + lamp[2]) - c.z0;
                most = Math.max(most, lit[x + c.nx * (z + c.nz * y)]);
            }
            Check.that(most >= 10, of + "its guardian stands in the light at " + Arrays.toString(at) + ": " + most);
        }
    }

    private static void light(Carving c, String of) {
        int nx = c.nx;
        int ny = Math.min(c.ny, 26 - c.y0);
        int nz = c.nz;
        BitSet open = new BitSet(nx * ny * nz);
        byte[] lit = lit(c, ny, open, Map.of());
        dark(c, ny, open, lit, of);
    }

    /** How light each place of {@code c} is (its lamps' light, as the game spreads it), with {@code now} in place of what was carved; {@code open}: what lets it through. */
    private static byte[] lit(Carving c, int ny, BitSet open, Map<String, String> now) {
        int nx = c.nx;
        int nz = c.nz;
        byte[] lit = new byte[nx * ny * nz];
        List<ArrayDeque<Integer>> at = new ArrayList<>();
        for (int i = 0; i <= 15; i++) {
            at.add(new ArrayDeque<>());
        }
        for (int y = 0; y < ny; y++) {
            for (int z = 0; z < nz; z++) {
                for (int x = 0; x < nx; x++) {
                    int i = x + nx * (z + nz * y);
                    String s = c.block(x + c.x0, y + c.y0, z + c.z0);
                    s = now.isEmpty() ? s : now.getOrDefault((x + c.x0) + " " + (y + c.y0) + " " + (z + c.z0), s);
                    boolean solid = !s.equals("#air") && (s.isEmpty() ? y + c.y0 < 0 : s.indexOf('[') < 0 && Joints.whole(s) && !s.endsWith("glass"));
                    if (!solid) {
                        open.set(i);
                    }
                    int gives = gives(s);
                    if (gives > 0) {
                        lit[i] = (byte) gives;
                        at.get(gives).add(i);
                    }
                }
            }
        }
        int[] step = {1, -1, nx, -nx, nx * nz, -nx * nz};
        for (int l = 15; l > 1; l--) {
            for (int i : at.get(l)) {
                if (lit[i] != l) {
                    continue;
                }
                int x = i % nx;
                int z = i / nx % nz;
                int y = i / (nx * nz);
                for (int k = 0; k < 6; k++) {
                    if (k == 0 && x == nx - 1 || k == 1 && x == 0 || k == 2 && z == nz - 1 || k == 3 && z == 0 || k == 4 && y == ny - 1 || k == 5 && y == 0) {
                        continue;
                    }
                    int to = i + step[k];
                    if (open.get(to) && lit[to] < l - 1) {
                        lit[to] = (byte) (l - 1);
                        at.get(l - 1).add(to);
                    }
                }
            }
        }
        return lit;
    }

    private static void dark(Carving c, int ny, BitSet open, byte[] lit, String of) {
        int nx = c.nx;
        int nz = c.nz;
        int hollow = 0;
        String dark = "";
        int n = 0;
        for (int y = 1; y < -c.y0; y++) {
            for (int z = 0; z < nz; z++) {
                for (int x = 0; x < nx; x++) {
                    if (!c.block(x + c.x0, y + c.y0, z + c.z0).equals("#air")) {
                        continue;
                    }
                    hollow++;
                    if (VaultPlan.part(x + c.x0, y + c.y0, z + c.z0) == VaultPlan.OUTSIDE) {
                        Check.that(false, of + "a hollow that is no part's at " + (x + c.x0) + " " + (y + c.y0) + " " + (z + c.z0));
                    }
                    // where something could stand
                    if (!open.get(x + nx * (z + nz * (y - 1))) && c.block(x + c.x0, y + 1 + c.y0, z + c.z0).equals("#air") && lit[x + nx * (z + nz * y)] < 1) {
                        n++;
                        if (Boolean.getBoolean("dark")) {
                            System.out.println("dark " + (x + c.x0) + " " + (y + c.y0) + " " + (z + c.z0));
                        }
                        dark = (x + c.x0) + " " + (y + c.y0) + " " + (z + c.z0);
                    }
                }
            }
        }
        Check.that(hollow > 20_000, of + "it is a hall, not a hole: " + hollow);
        Check.that(n == 0, of + n + " places in the dark, one at " + dark);
    }

    private static int gives(String s) {
        return s.contains("shroomlight") || s.contains("sea_lantern") || s.contains("froglight") ? 15 : s.contains("campfire") && s.contains("lit=true") ? 15 : s.contains("soul_lantern") ? 10 : s.contains("lantern") ? 15 : s.contains("candle") && s.contains("lit=true") ? 9 : 0;
    }

    // ------------------------------------------------------------------------------------------------- the trials
    private static void trials() {
        Set<Trial> all = EnumSet.noneOf(Trial.class);
        for (long seed = 0; seed < 400; seed++) {
            for (Trial t : Trial.values()) {
                int[] s = Trials.start(t, seed);
                Check.that(Arrays.equals(s, Trials.start(t, seed)), t + " begins the same for a seed");
            }
            VaultState v = new VaultState(seed);
            Check.that(new HashSet<>(Arrays.asList(v.plan.trials)).size() == 3, "three trials, no two alike");
            all.addAll(Arrays.asList(v.plan.trials));
            Check.that(v.touch(0, 0) == Trials.Did.NOTHING, "a sealed vault's trials are not on");
            for (Relic r : Relic.asked(seed)) {
                Check.that(v.hollow(r) >= 0, "a relic it asks for has its hollow");
                v.set(r);
                Check.that(v.hollow(r) < 0, "and has it once");
            }
            for (int i = 0; i < 3; i++) {
                Check.that(v.trial() == i && !v.over(i), "trial " + i + " is on");
                solve(v, i);
                Check.that(v.over(i), v.of(i) + " is done, seed " + seed);
            }
            Check.that(v.stage == VaultState.GUARDIAN && v.trial() == -1, "the guardian is awake");
            VaultState again = VaultState.read(seed, v.text());
            Check.that(again.text().equals(v.text()), "a vault is read as it was kept");
        }
        Check.that(all.size() == Trial.values().length, "every trial comes");
        kings();
    }

    /** A trial done as somebody would who had understood it. */
    private static void solve(VaultState v, int i) {
        Trials.Did last = Trials.Did.NOTHING;
        switch (v.of(i)) {
            case KINGS -> {
                int[] to = read(Trials.Kings.words(v.seed, VaultPlan.quarter(i)), VaultPlan.quarter(i));
                for (int k = 0; k < 4 && last != Trials.Did.DONE; k++) {
                    for (int q = 0; q < 4 && v.done[i][k] != to[k]; q++) {
                        last = v.touch(i, k);
                    }
                }
            }
            case BELLS -> {
                Check.that(v.touch(i, (Trials.Bells.melody(v.seed, 0)[0] + 1) % 4) == Trials.Did.WRONG, "a wrong note is heard");
                for (int round = 0; round < Trials.Bells.ROUND.length; round++) {
                    int[] m = Trials.Bells.melody(v.seed, round);
                    Check.that(m.length == Trials.Bells.ROUND[round], "a melody as long as its round asks");
                    for (int n : m) {
                        last = v.touch(i, n);
                    }
                    Check.that(last == (round == Trials.Bells.ROUND.length - 1 ? Trials.Did.DONE : Trials.Did.MORE), "round after round");
                }
            }
            case STONES -> {
                int[] way = Trials.Stones.path(v.seed);
                Check.that(way.length >= 8 && way.length <= 13 && way[0] < Trials.Stones.COLUMNS && way[way.length - 1] / Trials.Stones.COLUMNS == Trials.Stones.ROWS - 1, "the way leads over");
                for (int k = 1; k < way.length; k++) {
                    int a = way[k - 1];
                    int b = way[k];
                    Check.that(Math.abs(a % 5 - b % 5) + Math.abs(a / 5 - b / 5) == 1, "plate beside plate");
                }
                v.touch(i, way[0]);
                Check.that(v.touch(i, way[2]) == Trials.Did.WRONG && v.done[i][0] == 0, "a plate too far falls, and all go dark");
                for (int p : way) {
                    last = v.touch(i, p);
                }
            }
            case FIRES -> {
                // every set of touches tried: some of them lights all nine
                int begun = v.done[i][0];
                Check.that(Integer.bitCount(begun) <= 4, "most of the fires are out");
                int found = -1;
                for (int set = 0; set < 512 && found < 0; set++) {
                    int bits = begun;
                    for (int k = 0; k < 9; k++) {
                        bits ^= (set >> k & 1) != 0 ? Trials.Fires.cross(k) : 0;
                    }
                    found = bits == Trials.Fires.ALL ? set : -1;
                }
                Check.that(Integer.bitCount(found) >= 3, "the fires can be lit, and not by luck");
                for (int k = 0; k < 9; k++) {
                    if ((found >> k & 1) != 0) {
                        last = v.touch(i, k);
                    }
                }
            }
            case MIRRORS -> {
                Trials.Mirrors m = Trials.Mirrors.of(v.seed);
                Check.that(!m.ray(v.done[i][0]).out() && m.mirrors.length >= 7, "the ray does not get out by itself");
                int found = -1;
                for (int bits = 0; bits < 1 << m.mirrors.length && found < 0; bits++) {
                    found = m.ray(bits).out() ? bits : -1;
                }
                Check.that(found >= 0, "the ray can be led out");
                List<int[]> points = m.ray(found).points();
                Check.that(points.size() >= 7, "and not straight");
                for (int k = 0; k < m.mirrors.length && last != Trials.Did.DONE; k++) {
                    if (((found ^ v.done[i][0]) >> k & 1) != 0) {
                        last = v.touch(i, k);
                    }
                }
            }
        }
        Check.that(last == Trials.Did.DONE, v.of(i) + " ends, seed " + v.seed);
    }

    // ------------------------------------------------------------------------------------------------- the kings' words read as a player reads them
    private static final String[] KING = {"crowned king", "blind king", "drowned king", "young king"};

    private static int king(String text, int from) {
        int best = -1;
        int at = Integer.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            int k = text.indexOf(KING[i], from);
            if (k >= 0 && k < at) {
                at = k;
                best = i;
            }
        }
        return best;
    }

    /** How the kings are to stand, from the words alone. */
    /**
     * An emptied vault seals itself: other trials, all else as at first; whoever has had no share yet is owed it, over a restart too; the halls it
     * puts back are, block for block, those the new round is carved with, whatever had been opened in them, and its chests stay in their places.
     */
    private static void renewed() throws java.io.IOException {
        UUID had = new UUID(3L, 4L);
        UUID not = new UUID(5L, 6L);
        int other = 0;
        for (long seed = 1; seed <= 200; seed++) {
            VaultState v = new VaultState(seed);
            Trial[] was = v.plan.trials.clone();
            Relic[] asked = Relic.asked(v.seed);
            v.stage = VaultState.OPEN;
            v.helped.addAll(List.of(had, not));
            v.paid.add(had);
            v.renew();
            Check.that(v.stage == VaultState.SEALED && v.relics == 0 && v.helped.isEmpty() && v.paid.isEmpty() && v.mending && v.round == 1, "sealed as at first");
            Check.that(v.owed.equals(Set.of(not)), "who had no share yet is owed it, nobody else");
            Check.that(Arrays.equals(asked, Relic.asked(v.seed)), "its door asks for the relics it always asked for");
            other += Arrays.equals(was, v.plan.trials) ? 0 : 1;
            VaultState back = VaultState.read(seed, v.text());
            Check.that(back.text().equals(v.text()) && back.roll == v.roll && back.mending && back.owed.equals(v.owed), "read as it was kept, in its later rounds");
            for (int i = 0; i < Relic.ASKED; i++) {
                v.set(asked[i]);
            }
            for (int i = 0; i < 4 && v.stage < VaultState.GUARDIAN; i++) {
                Check.that(v.solve(), "every round of it can be solved: " + seed);
            }
            Check.that(v.stage == VaultState.GUARDIAN, "down to its guardian again: " + seed);
            v.renew();
            Check.that(v.round == 2 && v.owed.equals(Set.of(not)), "nobody is owed a share of a guardian that stands");
        }
        Check.that(other > 180, "its trials are other ones: " + other + " of 200");
        String old = "7 5 100 " + String.join(" ", new VaultState(9L).text().split(" ")).substring(6, new VaultState(9L).text().indexOf(" -")) + " - -";
        Check.that(VaultState.read(9L, old).stage == VaultState.OPEN && VaultState.read(9L, old).round == 0, "one kept by an earlier version is read: " + old);
        for (Find f : VAULTS) {
            long seed = 31L + f.ordinal();
            Map<String, String> world = new HashMap<>();
            VaultState v = new VaultState(seed);
            v.renew();
            v.stage = VaultState.OPEN;
            Scene.blocks(v, f.look()).forEach(b -> world.put(b.x() + " " + b.y() + " " + b.z(), b.state().isEmpty() ? "#air" : b.state()));
            List<Scene.Block> all = Renewal.of(f, seed, 2);
            all.forEach(b -> world.put(b.x() + " " + b.y() + " " + b.z(), b.state().isEmpty() ? "#air" : b.state()));
            Carving was = f.carve(seed, VaultState.roll(seed, 1));
            Carving now = f.carve(seed, VaultState.roll(seed, 2));
            int left = 0;
            String where = "";
            for (int x = now.x0; x < now.x0 + now.nx; x++) {
                for (int y = now.y0; y < now.y0 + now.ny; y++) {
                    for (int z = now.z0; z < now.z0 + now.nz; z++) {
                        String is = world.getOrDefault(x + " " + y + " " + z, was.block(x, y, z));
                        String to = now.block(x, y, z);
                        if (!is.equals(to) && !(to.isEmpty() && is.equals("minecraft:stone"))) {
                            left++;
                            where = x + " " + y + " " + z + ": " + is + ", not " + to;
                        }
                        Check.that(was.block(x, y, z).startsWith("minecraft:chest") == to.startsWith("minecraft:chest"), "its chests stay in their places");
                    }
                }
            }
            Check.that(left == 0, f + " is put back whole: " + left + " blocks are not, one at " + where);
            Check.that(all.size() < 16_000 && VaultPlan.seal().stream().allMatch(at -> all.subList(0, VaultPlan.seal().size()).stream().anyMatch(b -> b.x() == at[0] && b.y() == at[1] && b.z() == at[2] && !b.state().isEmpty())),
                f + ": its door is shut first, " + all.size() + " blocks in all");
        }
        for (int stage = 0; stage <= VaultState.OPEN; stage++) {
            Check.that(Scene.dims("day 0", stage) == (stage >= VaultState.GUARDIAN) && Scene.dims("crystal 1", stage) == (stage >= VaultState.GUARDIAN) && !Scene.dims("room 1 ray", stage)
                && !Scene.dims("crown", stage) && Scene.dims("day 3", stage) == (stage == VaultState.GUARDIAN), "the light goes out with the last trial, at stage " + stage);
        }
        String server = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/VaultServer.java"));
        for (String must : new String[] {"v.dims = eye - 6L", "RuinChests.wiped(", "Payouts.left(level, p.m_20148_(), paid(v))", "if (v.state.mending || !v.blocks.isEmpty()) {", "Renewal.of(site.find, site.seed, round)"}) {
            Check.that(server.contains(must), "the server does it: " + must);
        }
    }

    private static int[] read(List<String> words, int quarters) {
        int[] found = null;
        for (int k = 0; k < 256; k++) {
            int[] at = {k & 3, k >> 2 & 3, k >> 4 & 3, k >> 6 & 3};
            boolean so = true;
            for (String w : words) {
                String s = w.toLowerCase(java.util.Locale.ROOT);
                int a = king(s, 0);
                int b = king(s, s.indexOf(KING[a]) + 5);
                int door = 2 + quarters & 3;
                if (s.contains("cold wind")) {
                    so &= at[a] == 0;
                } else if (s.contains("sun rises")) {
                    so &= at[a] == 1;
                } else if (s.contains("noon")) {
                    so &= at[a] == 2;
                } else if (s.contains("goes down")) {
                    so &= at[a] == 3;
                } else if (s.contains("neither")) {
                    so &= at[a] != door && at[a] != (door ^ 2);
                } else if (s.contains("watches the door")) {
                    so &= at[a] == door;
                } else if (s.contains("his back on the door")) {
                    so &= at[a] == (door ^ 2);
                } else if (s.contains("same way")) {
                    so &= at[a] == at[b];
                } else if (s.contains("very other")) {
                    so &= at[a] == (at[b] ^ 2);
                } else {
                    int[] pa = turn(Trials.Kings.AT[a], quarters);
                    int[] pb = turn(Trials.Kings.AT[b], quarters);
                    int dx = Integer.signum(pb[0] - pa[0]);
                    int dz = Integer.signum(pb[1] - pa[1]);
                    int way = dz < 0 ? 0 : dx > 0 ? 1 : dz > 0 ? 2 : 3;
                    so &= at[a] == (s.contains("will not") ? way ^ 2 : way);
                }
            }
            if (so) {
                Check.that(found == null, "the words mean one thing: " + words);
                found = at;
            }
        }
        Check.that(found != null, "the words can all be so: " + words);
        return found;
    }

    private static int[] turn(int[] at, int quarters) {
        return new int[] {OldWorld.turnX(quarters, at[0], at[1]), OldWorld.turnZ(quarters, at[0], at[1])};
    }

    private static void kings() {
        for (long seed = 0; seed < 300; seed++) {
            for (int q = 0; q < 4; q++) {
                List<String> words = Trials.Kings.words(seed, q);
                Check.that(words.size() >= 3 && words.size() <= 5, "a few lines, not a page");
                VaultState v = new VaultState(seed);
                int[] to = read(words, q);
                int[] at = Trials.start(Trial.KINGS, seed);
                Trials.Did did = Trials.Did.GOOD;
                for (int k = 0; k < 4; k++) {
                    while (at[k] != to[k]) {
                        did = Trials.Kings.turn(at, seed, k);
                    }
                }
                Check.that(did == Trials.Did.DONE, "the words tell the truth, seed " + v.seed);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------- the relics
    private static void relics() {
        Set<Find> homes = EnumSet.noneOf(Find.class);
        for (Relic r : Relic.values()) {
            Check.that(Relic.of(r.id) == r && r.homes().size() >= 5, r + " has places it lies at");
            for (Find f : r.homes()) {
                Check.that(homes.add(f) && Relic.of(f) == r && !f.vault(), f + " is one relic's place");
            }
        }
        Map<Relic, Integer> asked = new EnumMap<>(Relic.class);
        for (long seed = 0; seed < 600; seed++) {
            Relic[] a = Relic.asked(seed);
            Check.that(a.length == Relic.ASKED && EnumSet.copyOf(Arrays.asList(a)).size() == Relic.ASKED, "three relics, no two alike");
            for (Relic r : a) {
                asked.merge(r, 1, Integer::sum);
            }
        }
        for (Relic r : Relic.values()) {
            Check.that(asked.getOrDefault(r, 0) > 200, r + " is asked for as often as any");
        }
    }

    /**
     * The time a vault gives: twenty minutes from its door's opening to its guardian's fall. A vault whose time is up is sealed anew with nobody
     * owed a share of it, and its door rests three hours; one that is emptied in time does not rest. The clock lives through a restart, and a
     * world's own time set back or forward never makes it longer than it is.
     */
    private static void clock() {
        Check.that(VaultState.TIME == 20L * 60L * 20L && VaultState.REST == 3L * 60L * 60L * 20L, "twenty minutes for it, three hours of rest");
        long now = 5_000_000L;
        VaultState v = new VaultState(5L);
        Check.that(!v.runs() && v.left(now) < 0L && v.resting(now) == 0L, "no clock runs before its door is open");
        for (Relic r : Relic.asked(5L)) {
            v.set(r);
        }
        v.begun = now;
        v.helped.add(new UUID(3L, 9L));
        Check.that(v.runs() && v.left(now) == VaultState.TIME && v.left(now + 1_000L) == VaultState.TIME - 1_000L, "it runs from there");
        VaultState kept = VaultState.read(5L, v.text());
        Check.that(kept.begun == now && kept.left(now + 1_000L) == VaultState.TIME - 1_000L, "through a restart");
        Check.that(v.left(now + VaultState.TIME) == 0L && v.left(now + 10L * VaultState.TIME) == 0L, "and is up after twenty minutes, however long nobody was there");
        for (int stage = 1; stage <= VaultState.GUARDIAN; stage++) {
            VaultState w = new VaultState(5L);
            w.stage = stage;
            w.begun = now;
            w.helped.add(new UUID(3L, 9L));
            long end = now + VaultState.TIME;
            Check.that(w.left(end) == 0L, "at every stage");
            w.late(end);
            Check.that(w.stage == VaultState.SEALED && w.relics == 0 && w.owed.isEmpty() && w.helped.isEmpty() && w.mending && w.begun == 0L, "sealed anew, nobody owed anything");
            Check.that(w.resting(end) == VaultState.REST && w.resting(end + VaultState.REST) == 0L && w.resting(end + VaultState.REST - 20L) == 20L, "its door rests three hours");
            Check.that(VaultState.read(5L, w.text()).resting(end + 100L) == VaultState.REST - 100L, "over a restart too");
            Check.that(w.resting(end - 100_000L) == 0L, "a world's time set back never shuts it for longer");
            VaultState left = new VaultState(5L);
            left.stage = stage;
            left.begun = now;
            left.late(end + 50_000L);
            Check.that(left.resting(end + 50_000L) == VaultState.REST - 50_000L, "left alone, it rests from when its time was up, not from when somebody comes by");
            left = new VaultState(5L);
            left.stage = stage;
            left.begun = now;
            left.late(end + 2L * VaultState.REST);
            Check.that(left.resting(end + 2L * VaultState.REST) == 0L, "and has rested long since after half a day");
        }
        VaultState o = new VaultState(5L);
        o.stage = VaultState.OPEN;
        o.begun = now;
        Check.that(!o.runs() && o.left(now + VaultState.TIME) < 0L, "no clock once its guardian is down");
        o.renew();
        Check.that(o.resting(now) == 0L, "emptied in time, its door takes the relics again at once");
        VaultState u = new VaultState(5L);
        u.stage = 2;
        Check.that(u.left(now) == VaultState.TIME && u.begun == now, "one opened by an earlier version has its full time from now on");
        u.begun = now + 1_000_000L;
        Check.that(u.left(now) == VaultState.TIME, "nor does a start yet to come lengthen it");
        VaultState early = VaultState.read(5L, String.join(" ", java.util.Arrays.copyOf(v.text().split(" "), 11)));
        Check.that(early.stage == v.stage && early.begun == 0L && early.rests == 0L, "what an earlier version kept is read");
        // the card on the screen
        Check.that(VaultClockView.read(24_000).equals("20:00") && VaultClockView.read(1_199).equals("1:00") && VaultClockView.read(139).equals("0:07") && VaultClockView.read(-5).equals("0:00"),
            "minutes and seconds");
        for (int width : new int[] {320, 427, 640, 960}) {
            for (double ticks : new double[] {24_000, 12_345, 1_100, 3}) {
                ProgressTests.Measure m = new ProgressTests.Measure();
                int tall = VaultClockView.draw(m, width, 20, 1, ticks, 1_234_567L);
                Check.that(m.minX >= 0 && m.maxX <= width && m.minY >= 19 && m.maxY <= 20 + tall, "the clock on a " + width + " wide screen");
            }
        }
        VaultClockView.told(1, 200, 10_000L);
        Check.that(VaultClockView.shown(12_000L) && !VaultClockView.shown(20_000L) && !VaultClockView.shown(9_000L), "shown while the server speaks of it");
        VaultClockView.told(1, 0, 13_000L);
        Check.that(!VaultClockView.shown(13_000L), "and gone at its word");
    }

    private static void state() {
        VaultState v = new VaultState(5L);
        Relic wrong = Arrays.stream(Relic.values()).filter(r -> v.hollow(r) < 0).findFirst().orElseThrow();
        Check.that(!v.set(wrong) && v.relics == 0, "the door takes only what it asks for");
        Relic[] a = Relic.asked(5L);
        Check.that(!v.set(a[0]) && !v.set(a[0]) && !v.set(a[1]) && v.stage == VaultState.SEALED && v.set(a[2]) && v.stage == 1, "it opens with the third");
        UUID one = new UUID(3L, 9L);
        v.helped.add(one);
        v.fell = 77L;
        VaultState r = VaultState.read(5L, v.text());
        Check.that(r.stage == 1 && r.relics == 7 && r.helped.contains(one) && r.paid.isEmpty() && r.fell == 77L, "kept whole");
        for (String broken : new String[] {"", "7 1", "x y z a b c - -", "7 1 0 1,2,3 0 0 - -", v.text() + " more"}) {
            Check.that(VaultState.read(5L, broken).stage == VaultState.SEALED, "what makes no sense is a sealed vault: " + broken);
        }
        r = new VaultState(5L);
        Check.that(r.text().equals(new VaultState(5L).text()), "sealed again, it is as it was");
    }

    /** Three vaults to a world, one of each, each in a sea of its own; what opens them never lies on their own island, and not far off. */
    private static void placed() {
        for (long seed = 1; seed <= 24; seed++) {
            Map<Find, Long> of = VaultIsles.of(seed);
            Check.that(of.keySet().equals(EnumSet.copyOf(VaultIsles.KINDS)) && new java.util.HashSet<>(of.values()).size() == 3, "one of each, each on its own island: " + of);
            for (Find f : VaultIsles.KINDS) {
                long at = of.get(f);
                double[] is = IslandField.held((int) (at >> 32), (int) at, seed);
                Check.that(is[2] >= 200.0 && Seas.at(is[0], is[1]).ordinal() == VaultIsles.KINDS.indexOf(f), f + " has a large island in its own sea");
                Check.that(!Strongholds.held(at >> 32, (int) at, seed) && VaultIsles.on(at >> 32, (int) at, seed) == f, "and no stronghold beside it");
            }
            // an island without ground is passed over, a vault that stands stays where it is
            long sun = of.get(Find.VAULT_SUN);
            VaultIsles.settle(seed, Map.of(), Set.of(sun));
            Check.that(VaultIsles.of(seed).get(Find.VAULT_SUN) != sun && VaultIsles.of(seed).size() == 3, "the next island has it");
            long elsewhere = com.hexhaki.piece.world.Islands.of(3, -2);
            VaultIsles.settle(seed, Map.of(Find.VAULT_DEEP, elsewhere), Set.of(sun));
            Check.that(VaultIsles.of(seed).get(Find.VAULT_DEEP) == elsewhere && VaultIsles.of(seed).get(Find.VAULT_SUN) != elsewhere, "one that stands is the one there is");
            VaultIsles.settle(seed, Map.of(), Set.of());
            Check.that(VaultIsles.of(seed).equals(of), "the same world twice");
        }
        long seed = 21L;
        OldWorld.Land land = (x, z) -> 72;
        Map<List<Integer>, List<OldWorld.Site>> sea = new java.util.concurrent.ConcurrentHashMap<>();
        java.util.stream.IntStream.range(0, 21 * 21).parallel().forEach(k -> {
            int i = k / 21 - 10;
            int j = k % 21 - 10;
            double[] h = IslandField.held(i, j, seed);
            if (h != null) {
                sea.put(List.of(i, j), OldWorld.plan(new double[] {h[0], h[1], h[2], h[3], h[4], h[5], i, j}, seed, land));
            }
        });
        int relics = 0;
        List<Find> kinds = new ArrayList<>();
        for (Map.Entry<List<Integer>, List<OldWorld.Site>> one : sea.entrySet()) {
            int i = one.getKey().get(0);
            int j = one.getKey().get(1);
            List<OldWorld.Site> all = one.getValue();
            double[] h = IslandField.held(i, j, seed);
            double[] is = {h[0], h[1], h[2], h[3], h[4], h[5], i, j};
            Map<OldWorld.Site, Relic> on = Relic.on(all);
            relics += on.size();
            Check.that(on.size() <= Relic.HELD && EnumSet.copyOf(on.isEmpty() ? EnumSet.allOf(Relic.class) : on.values()).size() == (on.isEmpty() ? 6 : on.size()), "an island holds two at most, no two alike");
            for (OldWorld.Site s : all) {
                if (!s.find.vault()) {
                    continue;
                }
                kinds.add(s.find);
                for (Relic r : Relic.asked(s.seed)) {
                    Check.that(!on.containsValue(r), "a vault's relics come over the sea");
                    boolean near = false;
                    for (int k = 0; k < 49 && !near; k++) {
                        List<OldWorld.Site> isle = sea.get(List.of(i + k % 7 - 3, j + k / 7 - 3));
                        near = isle != null && Relic.on(isle).containsValue(r);
                    }
                    Check.that(near, "and from no farther than three islands off: " + r);
                }
                List<OldWorld.Site> old = new ArrayList<>(all);
                old.remove(s);
                OldWorld.Site later = OldWorld.vault(is, seed, land, old);
                Check.that(later == null || later.find == s.find, "an island explored long ago gets the same vault");
                Check.that(OldWorld.vault(is, seed, land, all) == null, "and never a second");
            }
        }
        Check.that(kinds.size() == 3 && EnumSet.copyOf(kinds).size() == 3, "three vaults in the world and no more, one of each: " + kinds);
        Check.that(relics * 10 > sea.size() * 9, "relics enough for all of them: " + relics + " on " + sea.size());
        // an older world with more of them: what stands goes, what was only meant to is forgotten
        OldWorld.Site stands = new OldWorld.Site(Find.VAULT_SUN, 5L, 100, 70, -40, 0, new int[4], OldWorld.STANDS);
        OldWorld.Site meant = new OldWorld.Site(Find.VAULT_DEEP, 6L, 300, 70, -40, 0, new int[4], OldWorld.WAITS);
        OldWorld.Site other = new OldWorld.Site(Find.LION, 7L, 500, 70, -40, 0, new int[4], OldWorld.STANDS);
        List<OldWorld.Site> few = OldWorld.without(List.of(stands, meant, other), s -> s.find.vault());
        Check.that(few.size() == 2 && few.get(0).find == Find.VAULT_SUN && few.get(0).state == OldWorld.GOES && few.get(1) == other && stands.state == OldWorld.STANDS, "one too many goes, the rest stays");
        List<OldWorld.Site> same = List.of(other);
        Check.that(OldWorld.without(same, s -> s.find.vault()) == same, "nothing to take away");
    }

    /** The door takes the relic held up to it and no other; a world is gone through once for vaults it has too many of. */
    private static void handed() throws Exception {
        String server = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/VaultServer.java"));
        String seal = server.substring(server.indexOf("private static void seal("), server.indexOf("private static void opens("));
        Check.that(seal.contains("p.m_21120_(hand)") && !seal.contains("m_150109_()") && seal.contains("v.state.hollow(relic.relic) < 0"), "only what is in the hand goes into the door, never the pack");
        String ruins = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/RuinServer.java"));
        Check.that(ruins.contains("if (!saved.three)") && ruins.contains("saved.three = tag.") && ruins.contains("VaultServer.begun(level, s.seed)"), "gone through once, what somebody has begun on kept");
    }

    /** What is to be seen of a vault, at every stage of it and whichever way it is turned, lies where it was built to. */
    private static void scene() {
        for (int turn = 0; turn < 4; turn++) {
            OldWorld.Site s = new OldWorld.Site(Find.VAULT_SUN, 5L, 100, 70, -40, turn, new int[4], OldWorld.STANDS);
            for (int[] at : new int[][] {{0, 0, 0}, {3, -14, -27}, {-9, 4, 6}}) {
                double[] is = Scene.back(s, 100 + 0.5 + OldWorld.turnX(turn, at[0], at[2]), 70 + at[1], -40 + 0.5 + OldWorld.turnZ(turn, at[0], at[2]));
                Check.that(Math.abs(is[0] - at[0]) < 1.0E-9 && is[1] == at[1] && Math.abs(is[2] - at[2]) < 1.0E-9, "a place of the world is found in the vault's own, turned " + turn);
            }
        }
        for (int i = 0; i < 3; i++) {
            for (int x = -VaultPlan.ROOM; x <= VaultPlan.ROOM; x += 4) {
                int[] at = VaultPlan.of(i, x, 2, -5);
                double[] r = Scene.room(i, x, 2, -5);
                double[] b = Scene.inRoom(i, r[0], r[1], r[2]);
                Check.that(r[0] == at[0] && r[1] == at[1] && r[2] == at[2] && b[0] == x && b[1] == 2 && b[2] == -5, "a chamber's places agree");
            }
            // a pit of plates is its chamber's to its very floor: whoever falls is not thrown out of the vault for it
            for (int p = 0; p < Trials.Stones.COLUMNS * Trials.Stones.ROWS; p++) {
                int[] c = Trials.Stones.corner(p);
                for (int dx = 0; dx < 3; dx++) {
                    for (int dz = 0; dz < 3; dz++) {
                        for (int y = 0; y >= -Trials.Stones.PIT; y--) {
                            int[] at = VaultPlan.of(i, c[0] + dx, y, c[1] - dz);
                            Check.that(VaultPlan.part(at[0], at[1], at[2]) == i, "the pit of chamber " + i + " is its own at " + Arrays.toString(at));
                        }
                    }
                }
            }
        }
        for (long seed = 0; seed < 24; seed++) {
            VaultState v = new VaultState(seed);
            Check.that(Scene.blocks(v, 0).isEmpty() && Scene.things(v, 0, new int[4]).size() == 1, "sealed there is the round door and nothing else");
            for (int stage = 1; stage <= VaultState.OPEN; stage++) {
                v.stage = stage;
                Set<String> gone = new HashSet<>();
                for (Scene.Block b : Scene.blocks(v, (int) (seed % 3))) {
                    Check.that(VaultPlan.holds(b.x(), b.y(), b.z()), "what changes in it is in it: " + b);
                    if (b.state().isEmpty()) {
                        gone.add(b.x() + " " + b.y() + " " + b.z());
                    }
                }
                int must = VaultPlan.seal().size();
                for (int i = 0; i < stage - 1 && i < 3; i++) {
                    must += VaultPlan.opening(i).stream().mapToInt(List::size).sum();
                }
                must += stage >= VaultState.GUARDIAN ? VaultPlan.gate().stream().mapToInt(List::size).sum() : 0;
                must += stage == VaultState.OPEN ? VaultPlan.hoard().stream().mapToInt(List::size).sum() : 0;
                Check.that(gone.size() == must, "at stage " + stage + " just what was opened is open: " + gone.size() + " of " + must);
                Set<String> names = new HashSet<>();
                for (Scene.Thing t : Scene.things(v, 1, new int[4])) {
                    Check.that(names.add(t.name()), "one name to each thing: " + t.name());
                    Check.that(t.kind() == com.hexhaki.piece.vault.Show.Kind.RAY || VaultPlan.part(t.at()[0], t.at()[1], t.at()[2]) != VaultPlan.OUTSIDE, "it stands in the vault: " + t.name());
                }
                Check.that(names.contains("crown") == (stage == VaultState.OPEN) && names.contains("crystal 0") == stage > 1, "what the stage shows");
            }
        }
    }

    /** The guardian's moves: every part of it whole at every moment, and nothing jumps from one to the next. */
    private static void moves() {
        for (Colossus.Move m : Colossus.Move.values()) {
            int end = m.ticks > 0 ? m.ticks : 120;
            Check.that(m.strikes < end, m + " strikes before it is over");
            double[][] was = null;
            for (int t = 0; t <= end; t++) {
                double[][] now = Colossus.places(new Colossus.Now(m, t, t, m == Colossus.Move.STANDS ? 1.0 : 0.0, t * 0.02));
                for (int k = 0; k < now.length; k++) {
                    for (double v : now[k]) {
                        Check.that(Double.isFinite(v), m + " at " + t + ": part " + k + " has a place");
                    }
                    if (was != null && now[k].length == 12) {
                        double far = Math.sqrt(sq(now[k][3] - was[k][3]) + sq(now[k][7] - was[k][7]) + sq(now[k][11] - was[k][11]));
                        Check.that(far < (k == Colossus.Part.WEAPON.ordinal() ? 6.5 : 4.5), m + " at " + t + ": part " + k + " goes there, it does not jump: " + far);
                    }
                }
                was = now;
            }
        }
        for (int look = 0; look < 3; look++) {
            Map<Colossus.Part, List<int[]>> cells = new java.util.EnumMap<>(Colossus.Part.class);
            for (Colossus.Part p : Colossus.Part.values()) {
                cells.put(p, cells(p, look));
            }
            Set<List<Integer>> head = new java.util.HashSet<>();
            cells.get(Colossus.Part.HEAD).forEach(c -> head.add(List.of(c[0], c[1], c[2])));
            for (Colossus.Move m : Colossus.Move.values()) {
                for (int t = 0; t <= 2 * m.ticks && m != Colossus.Move.FALLS; t++) {
                    double[][] now = Colossus.places(new Colossus.Now(m, t / 2.0, 10.0, 0.0, 0.0));
                    for (Colossus.Part p : new Colossus.Part[] {Colossus.Part.ARM_R, Colossus.Part.FORE_R, Colossus.Part.ARM_L, Colossus.Part.FORE_L, Colossus.Part.WEAPON}) {
                        int in = 0;
                        for (int[] c : cells.get(p)) {
                            in += head.contains(within(now[Colossus.Part.HEAD.ordinal()], Show.put(now[p.ordinal()], c[0] + 0.5, c[1] + 0.5, c[2] + 0.5))) ? 1 : 0;
                        }
                        Check.that(in <= 14, "guardian " + look + ": its " + p + " stays out of its head in " + m + " at " + t / 2.0 + ": " + in + " blocks of it");
                    }
                }
            }
            for (int[] c : cells.get(Colossus.Part.HIPS)) {
                Check.that(c[1] >= -4, "guardian " + look + ": nothing hangs down between its legs: " + c[0] + " " + c[1] + " " + c[2]);
            }
        }
    }

    /** The small blocks a part of the guardian is made of. */
    private static List<int[]> cells(Colossus.Part p, int look) {
        Carving c = Carving.of(com.hexhaki.piece.ruin.ColossusParts.part(p.word, p.side, look), -40, false);
        List<int[]> out = new ArrayList<>();
        for (int x = c.x0; x < c.x0 + c.nx; x++) {
            for (int y = c.y0; y < c.y0 + c.ny; y++) {
                for (int z = c.z0; z < c.z0 + c.nz; z++) {
                    if (!c.block(x, y, z).isEmpty() && !c.block(x, y, z).startsWith("#")) {
                        out.add(new int[] {x, y, z});
                    }
                }
            }
        }
        return out;
    }

    /** The small block of the part placed by {@code m} that {@code at} lies in. */
    private static List<Integer> within(double[] m, double[] at) {
        double u = Colossus.UNIT * Colossus.UNIT;
        double x = at[0] - m[3];
        double y = at[1] - m[7];
        double z = at[2] - m[11];
        return List.of((int) Math.floor((m[0] * x + m[4] * y + m[8] * z) / u), (int) Math.floor((m[1] * x + m[5] * y + m[9] * z) / u), (int) Math.floor((m[2] * x + m[6] * y + m[10] * z) / u));
    }

    private static double sq(double v) {
        return v * v;
    }

    /** Every kind of place a relic may lie at has room for its stone. */
    private static void nooks() {
        List<Find> homes = new ArrayList<>();
        for (Relic r : Relic.values()) {
            homes.addAll(r.homes());
        }
        List<Find> bare = java.util.Collections.synchronizedList(new ArrayList<>());
        homes.parallelStream().forEach(f -> {
            for (long seed = 3; seed < 5; seed++) {
                if (Nook.of(f.carve(seed)).isEmpty()) {
                    bare.add(f);
                }
            }
        });
        Check.that(bare.isEmpty(), "a relic's stone finds room at each: none at " + bare);
    }

    /** What the vaults are heard and seen with is in the jar. */
    private static void assets() {
        try {
            java.nio.file.Path at = java.nio.file.Path.of("src/main/resources/assets/hexhaki");
            String lang = java.nio.file.Files.readString(at.resolve("lang/en_us.json"));
            String sounds = java.nio.file.Files.readString(at.resolve("sounds.json"));
            String server = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/VaultServer.java"));
            for (Relic r : Relic.values()) {
                Check.that(lang.contains("\"item.hexhaki.relic_" + r.id + "\"") && java.nio.file.Files.exists(at.resolve("models/item/relic_" + r.id + ".json"))
                    && java.nio.file.Files.exists(at.resolve("textures/item/relic_" + r.id + ".png")), r + " is an item with a name and a picture");
            }
            for (String[] e : VaultSounds.EVENTS) {
                Check.that(lang.contains("\"subtitles.hexhaki." + e[0] + "\"") && sounds.contains("\"" + e[0] + "\": {"), e[0] + " is there and has its words");
                for (int i = 1; i < e.length; i++) {
                    String clip = e[i].contains("/") ? e[i] : "vault/" + e[i];
                    Check.that(sounds.contains("\"hexhaki:piece/" + clip + "\"") && java.nio.file.Files.exists(at.resolve("sounds/piece/" + clip + ".ogg")), e[0] + " plays " + clip);
                }
                Check.that(server.contains("VaultSounds." + e[0].substring("piece.vault.".length()).toUpperCase(java.util.Locale.ROOT)), e[0] + " is heard somewhere");
            }
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Nothing but its door leads into a vault: every change of a block passes one place, and there its precinct holds against all of it. */
    static void seal() throws java.io.IOException {
        java.nio.file.Path src = java.nio.file.Path.of("src/main/java/com/hexhaki/piece");
        String mixin = java.nio.file.Files.readString(src.resolve("mixin/LevelMixin.java"));
        Check.that(mixin.contains("m_6933_(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z") && mixin.contains("m_7740_(")
            && java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/hexpiece.mixins.json")).contains("\"LevelMixin\""), "the seal lies on every change of a block");
        String vault = java.nio.file.Files.readString(src.resolve("server/VaultServer.java"));
        Check.that(vault.split("m_7731_\\(", -1).length == 2 && vault.contains("Seals.within(() -> level.m_7731_("), "only the vault's own works move its stone");
        for (String by : new String[] {"BlockEvent.BreakEvent event", "BlockEvent.EntityPlaceEvent event", "ExplosionEvent.Detonate event", "PlayerInteractEvent.RightClickItem event"}) {
            String how = vault.substring(vault.indexOf(by), vault.indexOf("    }\n\n", vault.indexOf(by)));
            Check.that(how.contains("Seals.") && !how.contains("m_7500_") && !how.contains("AWAKE"), "nobody is above it, near or far, in creative or not: " + by);
        }
        String ruin = java.nio.file.Files.readString(src.resolve("server/RuinServer.java"));
        Check.that(ruin.split("Seals.stale\\(\\)", -1).length >= 5 && ruin.contains("Seals.within(() -> more[0] = share("), "the seal hears of a vault that stands, and of one put up again, and lets the works in its land by");
        String seals = java.nio.file.Files.readString(src.resolve("server/Seals.java"));
        Check.that(seals.contains("ROUND = 4;") && seals.contains("x >= s.x0 - ROUND"), "the precinct is wider than what stands on it");
        // the precinct holds all of a vault: every room and wall of it lies in the land its place keeps
        for (com.hexhaki.piece.ruin.Find f : com.hexhaki.piece.ruin.Find.values()) {
            if (f.vault()) {
                int[] r = f.make(5L).reach();
                for (int x = r[0] - 6; x <= r[3] + 6; x++) {
                    for (int z = r[2] - 6; z <= r[5] + 6; z++) {
                        for (int y = VaultPlan.BOTTOM - 4; y < 24; y += 2) {
                            Check.that(!VaultPlan.holds(x, y, z) || x >= r[0] - 3 && x <= r[3] + 3 && z >= r[2] - 3 && z <= r[5] + 3, f + ": sealed whole, at " + x + " " + y + " " + z);
                        }
                    }
                }
            }
        }
    }
}
