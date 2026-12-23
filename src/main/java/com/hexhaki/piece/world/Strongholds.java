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
package com.hexhaki.piece.world;

import com.hexhaki.piece.treasure.TreasureRules;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Where the warlords' strongholds stand (npc/WarlordRules has who lives in each; tools/strongholds.py builds them): one of each to a
 * world, each on an island of its own so far out as its lord is strong, spread round the compass so that no two lie on the same course.
 * Worked out from the world's seed alone, so that the map can show them before anyone has been there. An island a warlord holds has no
 * village (world/VillageGround) and cannot be claimed.
 *
 * <p>The strongholds' structure set tries a chunk in every {@link #SPACING} by {@link #SPACING}; every start is refused but the five
 * chosen here ({@link #refused}). A jigsaw structure turns its one piece about the corner of its chunk, so where its middle falls is
 * worked out as the game turns it ({@link #turn}).
 */
public final class Strongholds {
    /** A stronghold: its structure, how far from the middle of the world its island may lie, and how far is best. */
    public enum Keep {
        DOJO("dojo", 4_500.0, 9_000.0), BASTION("bastion", 11_000.0, 18_000.0), HALL("hall", 18_000.0, 24_000.0),
        ONI("oni", 26_000.0, 30_000.0), GOTHIC("gothic", 29_000.0, 34_000.0);

        public final String key;
        public final double least;
        public final double most;

        Keep(String key, double least, double most) {
            this.key = key;
            this.least = least;
            this.most = most;
        }

        /** Its structure's id. */
        public String structure() {
            return "hexhaki:stronghold_" + this.key;
        }
    }

    /**
     * Where a stronghold stands: the chunk it starts in, how the game turns it (0 to 3: quarter turns clockwise), the middle of its
     * arena (blocks), its island's cell.
     */
    public record Site(Keep keep, int chunkX, int chunkZ, int turn, double x, double z, long i, long j) {
    }

    /** The structure set's spread (worldgen/structure_set/strongholds.json; chunks, and its salt). */
    public static final int SPACING = 6;
    public static final int SEPARATION = 3;
    public static final int SALT = 1429874327;
    /** A stronghold is square, this many blocks a side, its middle this many in (tools/strongholds.py SIZE, MID). */
    public static final int SIZE = 61;
    public static final int MIDDLE = 30;
    /** The rings round its middle that must be dry ground (blocks), and the spokes of each. */
    static final double[] RINGS = {24.0, 44.0, 58.0};
    static final int SPOKES = 8;
    /** The least radius of an island that holds one. */
    static final double ISLAND = 300.0;

    private static final Map<Long, Map<Keep, Site>> KNOWN = new ConcurrentHashMap<>();

    private Strongholds() {
    }

    /** The world of {@code seed}'s strongholds; one that has found no island is missing. */
    public static Map<Keep, Site> of(long seed) {
        Map<Keep, Site> known = KNOWN.get(seed);
        if (known == null) {
            if (KNOWN.size() > 64) {
                KNOWN.clear();
            }
            known = choose(seed);
            KNOWN.put(seed, known);
        }
        return known;
    }

    /** The stronghold on the island (x, z) lies on, or null. */
    public static Site on(double x, double z, long seed) {
        double[] is = VillageGround.island(x, z, seed);
        if (is != null) {
            for (Site site : of(seed).values()) {
                if (site.i == (long) is[6] && site.j == (long) is[7]) {
                    return site;
                }
            }
        }
        return null;
    }

    /** Whether a warlord holds the island of cell (i, j). */
    public static boolean held(long i, long j, long seed) {
        for (Site site : of(seed).values()) {
            if (site.i == i && site.j == j) {
                return true;
            }
        }
        return false;
    }

    private static Map<Keep, Site> choose(long seed) {
        Map<Keep, Site> out = new java.util.EnumMap<>(Keep.class);
        Set<Long> taken = new HashSet<>();
        double turn = new Random(seed ^ SALT).nextDouble() * Math.PI * 2.0;
        for (Keep keep : Keep.values()) {
            // two fifths of the compass from one to the next: neither neighbour in distance is a neighbour in direction
            double want = turn + keep.ordinal() * Math.PI * 0.8;
            for (double[] is : islands(keep, want, seed)) {
                long id = Islands.of((long) is[6], (long) is[7]);
                Site site = taken.contains(id) ? null : site(keep, is, seed);
                if (site != null) {
                    taken.add(id);
                    out.put(keep, site);
                    break;
                }
            }
        }
        return java.util.Collections.unmodifiableMap(out);
    }

    /** The islands {@code keep} may stand on, best first: the nearest its place on the compass and the middle of its range. */
    private static List<double[]> islands(Keep keep, double want, long seed) {
        int reach = (int) Math.ceil(keep.most / IslandField.CELL) + 1;
        double middle = (keep.least + keep.most) / 2.0;
        List<double[]> found = new ArrayList<>();
        for (int i = -reach; i <= reach; i++) {
            for (int j = -reach; j <= reach; j++) {
                double[] is = IslandField.held(i, j, seed);
                if (is == null || is[2] < ISLAND) {
                    continue;
                }
                double far = Math.hypot(is[0], is[1]);
                if (far < keep.least || far > keep.most) {
                    continue;
                }
                double off = Math.abs(Math.IEEEremainder(Math.atan2(is[1], is[0]) - want, Math.PI * 2.0));
                double score = off + Math.abs(far - middle) / (keep.most - keep.least);
                found.add(new double[] {is[0], is[1], is[2], is[3], is[4], is[5], i, j, score});
            }
        }
        found.sort(Comparator.comparingDouble(is -> is[8]));
        return found;
    }

    /** The start on the island {@code is} nearest its middle with dry ground all round, or null. */
    private static Site site(Keep keep, double[] is, long seed) {
        double reach = is[2] * 1.4 + 16.0;
        int region = SPACING * 16;
        Site best = null;
        double nearest = Double.MAX_VALUE;
        for (int rx = Math.floorDiv((int) Math.floor(is[0] - reach), region); rx <= Math.floorDiv((int) Math.ceil(is[0] + reach), region); rx++) {
            for (int rz = Math.floorDiv((int) Math.floor(is[1] - reach), region); rz <= Math.floorDiv((int) Math.ceil(is[1] + reach), region); rz++) {
                int[] c = tried(rx, rz, seed);
                int turn = turn(c[0], c[1], seed);
                double x = c[0] * 16 + (turn == 0 || turn == 3 ? MIDDLE : -MIDDLE) + 0.5;
                double z = c[1] * 16 + (turn == 0 || turn == 1 ? MIDDLE : -MIDDLE) + 0.5;
                double d = Math.hypot(x - is[0], z - is[1]);
                if (d >= nearest || d > reach || !dry(x, z, seed) || !TreasureRules.ground(c[0] * 16.0, c[1] * 16.0, seed)) {
                    continue;
                }
                double[] on = VillageGround.island(x, z, seed);
                if (on != null && on[6] == is[6] && on[7] == is[7]) {
                    nearest = d;
                    best = new Site(keep, c[0], c[1], turn, x, z, (long) is[6], (long) is[7]);
                }
            }
        }
        return best;
    }

    static boolean dry(double x, double z, long seed) {
        if (!TreasureRules.ground(x, z, seed)) {
            return false;
        }
        for (double r : RINGS) {
            for (int k = 0; k < SPOKES; k++) {
                double a = Math.PI * 2.0 * (k + 0.5) / SPOKES;
                if (!TreasureRules.ground(x + Math.cos(a) * r, z + Math.sin(a) * r, seed)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** The chunk the structure set tries in its region (rx, rz) (as VillageGround.tried). */
    static int[] tried(int rx, int rz, long seed) {
        Random r = new Random(rx * 341873128712L + rz * 132897987541L + seed + SALT);
        int k = SPACING - SEPARATION;
        int dx = r.nextInt(k);
        int dz = r.nextInt(k);
        return new int[] {rx * SPACING + dx, rz * SPACING + dz};
    }

    /**
     * How the game turns a structure that starts in the chunk (cx, cz): the first number of the random it makes for that start
     * (WorldgenRandom.setLargeFeatureSeed; the start's height is fixed and draws none), one of Rotation's four.
     */
    static int turn(int cx, int cz, long seed) {
        Random r = new Random(seed);
        long a = r.nextLong();
        long b = r.nextLong();
        return new Random((long) cx * a ^ (long) cz * b ^ seed).nextInt(4);
    }

    /** Whether {@code structure} is a stronghold that must not start in the chunk (cx, cz) of the world of {@code seed}. */
    public static boolean refused(String structure, int cx, int cz, long seed) {
        for (Keep keep : Keep.values()) {
            if (keep.structure().equals(structure)) {
                Site site = of(seed).get(keep);
                return site == null || site.chunkX != cx || site.chunkZ != cz;
            }
        }
        return false;
    }
}
