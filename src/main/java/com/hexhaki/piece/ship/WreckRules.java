package com.hexhaki.piece.ship;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 4.9.0 (the owner: "If the ship structure is cut in half, takes major structural damage or whatever, the ship will either A) Explode
 * (if shot by like a dragon, itsumade, Gura gura no mi (Really destructive things). B) Sink to the bottom of the sea floor (turns into
 * debris at the bottom of the sea) if cut or has substancial damage"): when a side's ship lying as the world's blocks is done for (pure,
 * tested in ShipTests). Her blocks left are split into the pieces still joined face to face ({@link #pieces}); she is done for when
 * fewer than {@link #INTEGRITY} of her plan's blocks are left, or when she is cut in two: a second piece of at least {@link #CUT} of her
 * plan's blocks apart from the first.
 */
public final class WreckRules {
    /** Under this share of her plan's blocks left she goes (as 4.5.5's sinking). */
    public static final double INTEGRITY = 0.6;
    /** A second piece this big (a share of her plan's blocks) cut off from the first: she is cut in two. */
    public static final double CUT = 0.15;
    /** Pieces smaller than this (blocks) are splinters: they go with her, never sunk on their own. */
    public static final int SPLINTER = 12;

    private WreckRules() {
    }

    static long key(int x, int y, int z) {
        return ((long) (x & 0x3FFFFFF) << 38) | ((long) (y & 0xFFF) << 26) | (z & 0x3FFFFFF);
    }

    /**
     * Her blocks left (xyz[i] = {x, y, z}) split into the pieces joined face to face: each piece the indices of its blocks, the biggest
     * first.
     */
    public static List<int[]> pieces(int[][] xyz) {
        Map<Long, Integer> at = new HashMap<>();
        for (int i = 0; i < xyz.length; i++) {
            at.put(key(xyz[i][0], xyz[i][1], xyz[i][2]), i);
        }
        boolean[] seen = new boolean[xyz.length];
        List<int[]> out = new ArrayList<>();
        int[][] steps = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
        for (int i = 0; i < xyz.length; i++) {
            if (seen[i]) {
                continue;
            }
            List<Integer> piece = new ArrayList<>();
            ArrayDeque<Integer> queue = new ArrayDeque<>();
            queue.add(i);
            seen[i] = true;
            while (!queue.isEmpty()) {
                int k = queue.poll();
                piece.add(k);
                for (int[] d : steps) {
                    Integer j = at.get(key(xyz[k][0] + d[0], xyz[k][1] + d[1], xyz[k][2] + d[2]));
                    if (j != null && !seen[j]) {
                        seen[j] = true;
                        queue.add(j);
                    }
                }
            }
            out.add(piece.stream().mapToInt(Integer::intValue).toArray());
        }
        out.sort((a, b) -> Integer.compare(b.length, a.length));
        return out;
    }

    /** Whether she is done for: {@code left} of her plan's {@code hull} blocks left, her second piece {@code second} blocks. */
    public static boolean done(int left, int hull, int second) {
        return left < INTEGRITY * hull || cut(hull, second);
    }

    /**
     * 4.9.1 (the owner: "the ships should blow up in different spots ... takes about 10 seconds for the ship to fully explode"): when
     * each of {@code count} bursts goes off within {@code span} ticks: the first at once, then quicker and quicker (a chain going off:
     * each gap shorter than the one before), never two on one tick.
     */
    public static int[] burstTicks(int count, int span) {
        int[] out = new int[Math.max(0, count)];
        for (int k = 0; k < out.length; k++) {
            double u = out.length <= 1 ? 0.0 : k / (out.length - 1.0);
            out[k] = (int) Math.round(span * (1.0 - (1.0 - u) * (1.0 - u)));
            if (k > 0 && out[k] <= out[k - 1]) {
                out[k] = out[k - 1] + 1;
            }
        }
        return out;
    }

    /** Whether a second piece of {@code second} blocks is her cut in two (of her plan's {@code hull}). */
    public static boolean cut(int hull, int second) {
        return second >= CUT * hull;
    }
}
