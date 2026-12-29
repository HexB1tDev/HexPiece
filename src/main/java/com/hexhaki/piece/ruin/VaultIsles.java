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

import com.hexhaki.piece.world.IslandField;
import com.hexhaki.piece.world.Islands;
import com.hexhaki.piece.world.Seas;
import com.hexhaki.piece.world.Strongholds;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Where the three vaults lie: one of each to a world and no more, the Vault of the Sun in the East Blue, that of the Dragon in the Grand
 * Line and that of the Deep in the New World, each on an island of its own, spread round the compass. Worked out from the world's seed
 * alone. In a world that is older than this rule the vaults that stand are kept, one of each ({@link #settle}); an island that turns out
 * to have no ground for its vault is barred, and the next best has it.
 */
public final class VaultIsles {
    /** The three, in the order of their seas. */
    public static final List<Find> KINDS = List.of(Find.VAULT_SUN, Find.VAULT_DRAGON, Find.VAULT_DEEP);
    /** How far from the middle of the world the island of each may lie (blocks). */
    static final double[][] FAR = {{2_500.0, 8_500.0}, {Seas.Sea.GRAND_LINE.from + 800.0, 16_500.0}, {Seas.Sea.NEW_WORLD.from + 800.0, 25_000.0}};
    /** Where every island of that range is barred: anywhere from here to here. */
    static final double[] ANYWHERE = {1_500.0, 30_000.0};
    /** The least radius of an island that has one. */
    static final double ISLE = 200.0;
    private static final long SALT = 0x3A175L;

    /** What a world has settled: the islands its vaults stand on already, and those that have no ground for one. */
    private record Settled(Map<Find, Long> stand, Set<Long> barred) {
        static final Settled NOTHING = new Settled(Map.of(), Set.of());
    }

    private static final Map<Long, Settled> SETTLED = new ConcurrentHashMap<>();
    private static final Map<Long, Map<Find, Long>> KNOWN = new ConcurrentHashMap<>();

    private VaultIsles() {
    }

    /** The island (world/Islands.of) of each vault of the world of {@code seed}. */
    public static Map<Find, Long> of(long seed) {
        Map<Find, Long> known = KNOWN.get(seed);
        if (known == null) {
            if (KNOWN.size() > 64) {
                KNOWN.clear();
            }
            known = Collections.unmodifiableMap(choose(seed, SETTLED.getOrDefault(seed, Settled.NOTHING)));
            KNOWN.put(seed, known);
        }
        return known;
    }

    /** The vault of the island of cell (i, j), or null. */
    public static Find on(long i, long j, long seed) {
        long island = Islands.of(i, j);
        for (Map.Entry<Find, Long> one : of(seed).entrySet()) {
            if (one.getValue() == island) {
                return one.getKey();
            }
        }
        return null;
    }

    /** In the world of {@code seed} the vaults of {@code stand} are where they are, and none is set on an island of {@code barred}. */
    public static void settle(long seed, Map<Find, Long> stand, Set<Long> barred) {
        Settled settled = new Settled(Map.copyOf(stand), Set.copyOf(barred));
        if (!settled.equals(SETTLED.getOrDefault(seed, Settled.NOTHING))) {
            SETTLED.put(seed, settled);
            KNOWN.remove(seed);
        }
    }

    private static Map<Find, Long> choose(long seed, Settled settled) {
        Map<Find, Long> out = new EnumMap<>(Find.class);
        out.putAll(settled.stand);
        Set<Long> taken = new HashSet<>(settled.barred);
        taken.addAll(settled.stand.values());
        double turn = new Random(seed ^ SALT).nextDouble() * Math.PI * 2.0;
        for (int k = 0; k < KINDS.size(); k++) {
            if (out.containsKey(KINDS.get(k))) {
                continue;
            }
            double want = turn + k * Math.PI * 2.0 / 3.0;
            long island = best(FAR[k], want, seed, taken);
            if (island == Long.MIN_VALUE) {
                island = best(ANYWHERE, want, seed, taken);
            }
            if (island != Long.MIN_VALUE) {
                taken.add(island);
                out.put(KINDS.get(k), island);
            }
        }
        return out;
    }

    /** The island from {@code far[0]} to {@code far[1]} out nearest its place on the compass and the middle of that range, none of {@code taken}. */
    private static long best(double[] far, double want, long seed, Set<Long> taken) {
        int reach = (int) Math.ceil(far[1] / IslandField.CELL) + 1;
        double middle = (far[0] + far[1]) / 2.0;
        List<double[]> found = new ArrayList<>();
        for (int i = -reach; i <= reach; i++) {
            for (int j = -reach; j <= reach; j++) {
                double[] is = IslandField.held(i, j, seed);
                double out = is == null ? 0.0 : Math.hypot(is[0], is[1]);
                if (is == null || is[2] < ISLE || out < far[0] || out > far[1] || taken.contains(Islands.of(i, j))) {
                    continue;
                }
                double off = Math.abs(Math.IEEEremainder(Math.atan2(is[1], is[0]) - want, Math.PI * 2.0));
                found.add(new double[] {i, j, off + Math.abs(out - middle) / (far[1] - far[0])});
            }
        }
        found.sort(Comparator.comparingDouble(one -> one[2]));
        for (double[] one : found) {
            if (!Strongholds.held((long) one[0], (long) one[1], seed)) {
                return Islands.of((long) one[0], (long) one[1]);
            }
        }
        return Long.MIN_VALUE;
    }
}
