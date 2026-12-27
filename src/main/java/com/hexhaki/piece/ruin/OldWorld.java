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
package com.hexhaki.piece.ruin;

import com.hexhaki.piece.treasure.TreasureRules;
import com.hexhaki.piece.world.IslandField;
import com.hexhaki.piece.world.Strongholds;
import com.hexhaki.piece.world.VillageGround;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Which of the old world's finds an island has and where each stands (pure: from the world's seed and the lie of its land). The great ones face
 * the sea, so that a ship sees their faces, and stand well apart; the small ones lie between them. All stand on dry and nearly level ground, off
 * the village and all it may grow to, off a warlord's stronghold; no find comes twice on one island. An island is worked out whole, at once, and
 * kept with the world from then on ({@link #text}, {@link #read}).
 */
public final class OldWorld {
    /** The ground's height: the first free level over (x, z) as the land was made. */
    public interface Land {
        int height(int x, int z);
    }

    /** Not begun, begun, standing, given up (a player's ground, or something else's). */
    public static final int WAITS = 0;
    public static final int RISES = 1;
    public static final int STANDS = 2;
    public static final int NEVER = 3;

    /** One find in its place: its own origin on (x, y, z), its first level over the ground {@code y}, turned by quarters from the south. */
    public static final class Site {
        public final Find find;
        public final long seed;
        public final int x;
        public final int y;
        public final int z;
        public final int turn;
        /** The land it takes up: least x, z, most x, z. */
        public final int x0;
        public final int z0;
        public final int x1;
        public final int z1;
        public int state;

        public Site(Find find, long seed, int x, int y, int z, int turn, int[] land, int state) {
            this.find = find;
            this.seed = seed;
            this.x = x;
            this.y = y;
            this.z = z;
            this.turn = turn;
            this.x0 = land[0];
            this.z0 = land[1];
            this.x1 = land[2];
            this.z1 = land[3];
            this.state = state;
        }

        /** How far (px, pz) is from its land (0: on it). */
        public double away(double px, double pz) {
            return gap(this.x0, this.z0, this.x1 + 1.0, this.z1 + 1.0, px, pz, px, pz);
        }

        public double midX() {
            return (this.x0 + this.x1 + 1) * 0.5;
        }

        public double midZ() {
            return (this.z0 + this.z1 + 1) * 0.5;
        }

        /** The place {@code before} blocks before its front, in the middle of it. */
        public double[] front(double before) {
            double hx = (this.x1 - this.x0 + 1) * 0.5;
            double hz = (this.z1 - this.z0 + 1) * 0.5;
            int fx = turnX(this.turn, 0, 1);
            int fz = turnZ(this.turn, 0, 1);
            return new double[] {this.midX() + fx * (hx + before), this.midZ() + fz * (hz + before)};
        }

        /** The same at another height. */
        public Site at(int y) {
            return new Site(this.find, this.seed, this.x, y, this.z, this.turn, new int[] {this.x0, this.z0, this.x1, this.z1}, this.state);
        }
    }

    /** How many finds an island is given for its size: one great one to so many square blocks, one small one to so many; the least and the most. */
    static final double GREAT_LAND = 62_000.0;
    static final double SMALL_LAND = 24_000.0;
    static final int[] GREAT = {2, 9};
    static final int[] SMALL = {4, 13};
    /** The room between two great finds' land and between any other two (blocks). */
    public static final double GREAT_APART = 64.0;
    public static final double APART = 26.0;
    /** How far from the middle of a village a great find's and a small one's land begins; how far from a stronghold's any. */
    public static final double VILLAGE_GREAT = 168.0;
    public static final double VILLAGE_SMALL = 128.0;
    public static final double STRONGHOLD = 78.0;
    /** The field's least on the ground of those looked for by the sea: closer to it than a treasure lies. */
    static final double SHORE = IslandField.COAST + 0.12;
    /** The first level over the sea: every column of a find's ground reaches it. */
    static final int SEA = 64;
    /** The places tried for one find, and those of them whose ground is measured. */
    private static final int TRIES = 90;
    private static final int MEASURED = 16;
    /** A vault, of which an island has one and most have none, is looked for longer. */
    private static final int VAULT_TRIES = 700;
    private static final int VAULT_MEASURED = 90;
    /** The ground is measured every so many blocks. */
    private static final int STEP = 8;
    private static final long SALT = 0x01D_3012_1DL;

    private OldWorld() {
    }

    // ------------------------------------------------------------------------------------------------------------- turning
    /** Where (x, z) of a sculpture's own place comes to, turned by quarters (the south to the west first), and back again. */
    public static int turnX(int turn, int x, int z) {
        return turn == 0 ? x : turn == 1 ? -z : turn == 2 ? -x : z;
    }

    public static int turnZ(int turn, int x, int z) {
        return turn == 0 ? z : turn == 1 ? x : turn == 2 ? -z : -x;
    }

    public static int backX(int turn, int x, int z) {
        return turnX(4 - turn & 3, x, z);
    }

    public static int backZ(int turn, int x, int z) {
        return turnZ(4 - turn & 3, x, z);
    }

    /** How a front to the south is turned to look towards (dx, dz). */
    public static int facing(double dx, double dz) {
        return Math.abs(dx) > Math.abs(dz) ? dx > 0 ? 3 : 1 : dz > 0 ? 0 : 2;
    }

    private static int[] land(int[] reach, int turn, int x, int z) {
        int ax = turnX(turn, reach[0], reach[2]);
        int az = turnZ(turn, reach[0], reach[2]);
        int bx = turnX(turn, reach[3], reach[5]);
        int bz = turnZ(turn, reach[3], reach[5]);
        return new int[] {x + Math.min(ax, bx), z + Math.min(az, bz), x + Math.max(ax, bx), z + Math.max(az, bz)};
    }

    /** How far apart two pieces of land are. */
    static double gap(double ax0, double az0, double ax1, double az1, double bx0, double bz0, double bx1, double bz1) {
        return Math.hypot(Math.max(0.0, Math.max(bx0 - ax1, ax0 - bx1)), Math.max(0.0, Math.max(bz0 - az1, az0 - bz1)));
    }

    // ------------------------------------------------------------------------------------------------------------- an island worked out
    /** The finds of the island {@code is} (world/VillageGround.island: its middle, its radius, its lobes, its cell) in the world of {@code seed}. */
    public static List<Site> plan(double[] is, long seed, Land land) {
        long own = seed ^ SALT + (long) is[6] * 0x9E3779B97F4A7C15L + (long) is[7] * 0xC2B2AE3D27D4EB4FL;
        Random r = new Random(own ^ own >>> 29);
        double area = Math.PI * is[2] * is[2];
        int great = (int) Math.max(GREAT[0], Math.min(GREAT[1], Math.round(area / GREAT_LAND)));
        int small = (int) Math.max(SMALL[0], Math.min(SMALL[1], Math.round(area / SMALL_LAND)));
        List<Find> deck = new ArrayList<>(Arrays.asList(Find.values()));
        deck.removeIf(Find::vault);
        Collections.shuffle(deck, r);
        int[] village = VillageGround.chosen(is[0], is[1], seed);
        Strongholds.Site hold = Strongholds.on(is[0], is[1], seed);
        Heights heights = new Heights(land);
        List<Site> out = new ArrayList<>();
        Set<String> kin = new HashSet<>();
        // the vault first: it asks for the most room of all
        Site vault = vault(is, seed, land, out);
        if (vault != null) {
            out.add(vault);
        }
        for (int pass = 0; pass < 2; pass++) {
            int left = pass == 0 ? great : small;
            List<Find> drawn = new ArrayList<>();
            for (Find f : deck) {
                if (f.great() == (pass == 0)) {
                    drawn.add(f);
                }
            }
            // as many as are wanted, the widest of them first, while there is room for it; then whichever else fits
            List<Find> first = drawn.subList(0, Math.min(left, drawn.size()));
            first.sort(java.util.Comparator.comparingInt(f -> -f.wide));
            for (Find f : drawn) {
                if (left == 0) {
                    break;
                }
                if (!f.kin.isEmpty() && kin.contains(f.kin)) {
                    continue;
                }
                Site site = place(f, is, seed, r, village, hold, out, heights);
                if (site != null) {
                    out.add(site);
                    kin.add(f.kin);
                    left--;
                }
            }
        }
        return out;
    }

    /** One island in how many has a vault, of those {@link #VAULT_ISLE} across from the middle and more. */
    static final int VAULTS = 3;
    static final double VAULT_ISLE = 200.0;

    /** The vault the island {@code is} is to have, or null: most have none. */
    static Find vaulted(double[] is, long seed) {
        long k = seed * 0x9E3779B97F4A7C15L ^ (long) is[6] * 0xD6E8FEB86659FD93L ^ (long) is[7] * 0xA0761D6478BD642FL;
        k ^= k >>> 32;
        k *= 0xE7037ED1A0B428DBL;
        k ^= k >>> 29;
        return is[2] < VAULT_ISLE || Math.floorMod(k, VAULTS) != 0 || Strongholds.on(is[0], is[1], seed) != null ? null : Find.values()[Find.VAULT_SUN.ordinal() + (int) Math.floorMod(k >>> 20, 3L)];
    }

    /** The island's vault in its place among {@code others}; null when it is to have none, has one, or has no ground for it. */
    public static Site vault(double[] is, long seed, Land land, List<Site> others) {
        Find f = vaulted(is, seed);
        if (f == null || others.stream().anyMatch(s -> s.find.vault())) {
            return null;
        }
        Random r = new Random(seed ^ SALT + (long) is[6] * 0x9E3779B97F4A7C15L + (long) is[7] * 0xC2B2AE3D27D4EB4FL + 0x7A17L);
        Heights heights = new Heights(land);
        int[] village = VillageGround.chosen(is[0], is[1], seed);
        return place(f, is, seed, r, village, null, others, heights);
    }

    /** How often one find looks for other ground on its island. */
    static final int MOVES = 4;

    /** Other ground on its island for {@code f}, whose own turned out to be somebody's ({@link #NEVER} in {@code all}); null if there is none. */
    public static Site anew(double[] is, long seed, Land land, List<Site> all, Find f) {
        long refused = all.stream().filter(s -> s.find == f && s.state == NEVER).count();
        if (refused == 0L || refused > MOVES || all.stream().anyMatch(s -> s.find == f && s.state != NEVER)) {
            return null;
        }
        Random r = new Random(seed ^ SALT + (long) is[6] * 0x9E3779B97F4A7C15L + (long) is[7] * 0xC2B2AE3D27D4EB4FL + f.ordinal() * 7919L + refused);
        return place(f, is, seed, r, VillageGround.chosen(is[0], is[1], seed), Strongholds.on(is[0], is[1], seed), all, new Heights(land));
    }

    private static Site place(Find f, double[] is, long seed, Random r, int[] village, Strongholds.Site hold, List<Site> others, Heights heights) {
        long own = r.nextLong();
        int[] reach = f.make(own).reach();
        double hx = (reach[3] - reach[0]) * 0.5;
        double hz = (reach[5] - reach[2]) * 0.5;
        int measured = 0;
        double most = f.size == Find.Size.SMALL ? 0.95 : 0.98;
        double least = f.size == Find.Size.SHORE ? 0.68 : f.size == Find.Size.GREAT ? 0.45 : 0.1;
        int tries = f.vault() ? VAULT_TRIES : TRIES;
        int measures = f.vault() ? VAULT_MEASURED : MEASURED;
        for (int k = 0; k < tries && measured < measures; k++) {
            double a = r.nextDouble() * Math.PI * 2.0;
            double slack = (double) k / tries;
            double from = least * (1.0 - 0.7 * slack);
            // its front, not its middle, is brought towards the shore
            double d = IslandField.coast(is, a) * Math.sqrt(from * from + (most * most - from * from) * r.nextDouble()) - 0.4 * Math.min(hx, hz);
            double mx = is[0] + Math.cos(a) * d;
            double mz = is[1] + Math.sin(a) * d;
            int turn = f.great() || r.nextInt(3) > 0 ? facing(Math.cos(a), Math.sin(a)) : r.nextInt(4);
            // the middle of its land there: its origin where that puts it
            double cx = (reach[0] + reach[3] + 1) * 0.5;
            double cz = (reach[2] + reach[5] + 1) * 0.5;
            int x = (int) Math.round(mx - (turn == 0 ? cx : turn == 1 ? -cz : turn == 2 ? -cx : cz));
            int z = (int) Math.round(mz - (turn == 0 ? cz : turn == 1 ? cx : turn == 2 ? -cz : -cx));
            int[] land = land(reach, turn, x, z);
            if (!free(f, land, is, seed, village, hold, others)) {
                continue;
            }
            measured++;
            int y = heights.level(land, f.rise + (measured > measures / 2 ? 3 : 0));
            if (y != Integer.MIN_VALUE) {
                return new Site(f, own, x, y, z, turn, land, WAITS);
            }
        }
        return null;
    }

    /** Whether {@code land} is dry, this island's own, and nobody else's. */
    static boolean free(Find f, int[] land, double[] is, long seed, int[] village, Strongholds.Site hold, List<Site> others) {
        if (village != null) {
            double vx = village[0] * 16.0 + 8.0;
            double vz = village[1] * 16.0 + 8.0;
            if (gap(land[0], land[1], land[2], land[3], vx, vz, vx, vz) < (f.great() ? VILLAGE_GREAT : VILLAGE_SMALL)) {
                return false;
            }
        }
        if (hold != null && gap(land[0], land[1], land[2], land[3], hold.x(), hold.z(), hold.x(), hold.z()) < STRONGHOLD) {
            return false;
        }
        for (Site o : others) {
            if (gap(land[0], land[1], land[2], land[3], o.x0, o.z0, o.x1, o.z1) < (f.great() && o.find.great() && !f.vault() ? GREAT_APART : APART)) {
                return false;
            }
        }
        int nx = Math.max(2, (land[2] - land[0]) / 14 + 1);
        int nz = Math.max(2, (land[3] - land[1]) / 14 + 1);
        for (int i = 0; i <= nx; i++) {
            for (int k = 0; k <= nz; k++) {
                double x = land[0] + (land[2] - land[0]) * (double) i / nx;
                double z = land[1] + (land[3] - land[1]) * (double) k / nz;
                if (f.size == Find.Size.SHORE ? IslandField.field(x, z, seed) < SHORE || !river(x, z, seed) : !TreasureRules.ground(x, z, seed)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean river(double x, double z, long seed) {
        return com.hexhaki.piece.world.RiverField.field(x, z, seed) >= TreasureRules.CLEAR_OF_RIVER;
    }

    /** The land's heights where they have been asked for: each is dear to work out, and wanted by many. */
    private static final class Heights {
        private final Land land;
        private final java.util.Map<Long, Integer> known = new java.util.HashMap<>();

        Heights(Land land) {
            this.land = land;
        }

        private int at(int i, int k) {
            return this.known.computeIfAbsent((long) i << 32 ^ k & 0xFFFFFFFFL, at -> this.land.height(i * STEP, k * STEP));
        }

        /** The level that suits {@code land}, its ground rising and falling no more than {@code rise}; MIN_VALUE when it does not. */
        int level(int[] land, int rise) {
            int i0 = Math.floorDiv(land[0], STEP);
            int k0 = Math.floorDiv(land[1], STEP);
            int i1 = Math.floorDiv(land[2] + STEP - 1, STEP);
            int k1 = Math.floorDiv(land[3] + STEP - 1, STEP);
            // its corners and its middle first: most of what is too steep is told by them
            int[][] first = {{(i0 + i1) / 2, (k0 + k1) / 2}, {i0, k0}, {i1, k1}, {i0, k1}, {i1, k0}};
            int low = Integer.MAX_VALUE;
            int high = Integer.MIN_VALUE;
            for (int[] c : first) {
                int h = this.at(c[0], c[1]);
                low = Math.min(low, h);
                high = Math.max(high, h);
                if (low < SEA || high - low > rise) {
                    return Integer.MIN_VALUE;
                }
            }
            List<Integer> all = new ArrayList<>();
            for (int i = i0; i <= i1; i++) {
                for (int k = k0; k <= k1; k++) {
                    int h = this.at(i, k);
                    low = Math.min(low, h);
                    high = Math.max(high, h);
                    if (low < SEA || high - low > rise) {
                        return Integer.MIN_VALUE;
                    }
                    all.add(h);
                }
            }
            Collections.sort(all);
            return all.get(all.size() / 2);
        }
    }

    // ------------------------------------------------------------------------------------------------------------- kept with the world
    /** An island's finds as they are saved. */
    public static String text(List<Site> sites) {
        StringBuilder out = new StringBuilder();
        for (Site s : sites) {
            out.append(s.find.key()).append(' ').append(s.seed).append(' ').append(s.x).append(' ').append(s.y).append(' ').append(s.z).append(' ').append(s.turn).append(' ').append(s.x0).append(' ').append(s.z0).append(' ').append(s.x1).append(' ')
                .append(s.z1).append(' ').append(s.state).append(';');
        }
        return out.toString();
    }

    /** What {@link #text} says; a find this version does not know is left out. */
    public static List<Site> read(String text) {
        List<Site> out = new ArrayList<>();
        for (String one : text.split(";")) {
            String[] w = one.split(" ");
            Find f = w.length == 11 ? Find.of(w[0]) : null;
            if (f == null) {
                continue;
            }
            try {
                int[] n = new int[9];
                for (int i = 0; i < 9; i++) {
                    n[i] = Integer.parseInt(w[i + 2]);
                }
                out.add(new Site(f, Long.parseLong(w[1]), n[0], n[1], n[2], n[3] & 3, new int[] {n[4], n[5], n[6], n[7]}, n[8]));
            } catch (NumberFormatException other) {
                // a line cut short: not a find
            }
        }
        return out;
    }
}
