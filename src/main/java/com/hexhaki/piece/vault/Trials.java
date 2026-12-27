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
package com.hexhaki.piece.vault;

import com.hexhaki.piece.ruin.VaultPlan.Trial;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The trials of a vault's chambers (pure): how each is laid out for its seed, what a touch or a step does to it, and when it is done. What
 * has been done to a trial is a few whole numbers, kept with the world. Places are the chamber's own (ruin/VaultPlan.of): its door on z 0,
 * its far wall to the north.
 */
public final class Trials {
    /** What a touch came to. */
    public enum Did {
        /** Nothing of the trial's. */
        NOTHING,
        /** As it should be, or simply changed. */
        GOOD,
        /** A part of it is done: a longer one follows. */
        MORE,
        /** Wrong: it begins again. */
        WRONG,
        /** The trial is done. */
        DONE
    }

    private Trials() {
    }

    private static Random random(long seed, Trial trial) {
        return new Random(seed * 0x9E3779B97F4A7C15L + 7919L * trial.ordinal() + 13L);
    }

    /** A trial as it stands before anyone has touched it. */
    public static int[] start(Trial trial, long seed) {
        Random r = random(seed, trial);
        switch (trial) {
            case KINGS -> {
                int[] to = Kings.solution(seed);
                int[] at = new int[4];
                boolean done;
                do {
                    done = true;
                    for (int i = 0; i < 4; i++) {
                        at[i] = r.nextInt(4);
                        done &= at[i] == to[i];
                    }
                } while (done);
                return at;
            }
            case BELLS -> {
                return new int[] {0, 0};
            }
            case STONES -> {
                return new int[] {0};
            }
            case FIRES -> {
                return new int[] {Fires.begun(seed)};
            }
            default -> {
                return new int[] {Mirrors.of(seed).begun};
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------- the kings
    /** Four kings, each to be turned the way the words say. Ways are the world's: 0 north, 1 east, 2 south, 3 west. */
    public static final class Kings {
        /** Where each stands in the chamber. */
        public static final int[][] AT = {{-4, -13}, {4, -13}, {4, -5}, {-4, -5}};
        public static final String[] NAME = {"the Crowned King", "the Blind King", "the Drowned King", "the Young King"};
        private static final String[] SUN = {"the cold wind comes from", "the sun rises", "the sun stands at noon", "the sun goes down"};

        /** One thing said of them: whether it is so of the ways {@code at}. */
        private interface Said {
            boolean so(int[] at);
        }

        private record Line(String words, Said said, boolean plain) {
        }

        private Kings() {
        }

        /** What lies the way {@code to}, as the words have it. */
        static String sun(int to) {
            return SUN[to];
        }

        static int[] solution(long seed) {
            Random r = new Random(seed * 31L + 5L);
            int[] at = new int[4];
            for (int i = 0; i < 4; i++) {
                at[i] = r.nextInt(4);
            }
            return at;
        }

        /** The way from king {@code a} to king {@code b} as the chamber lies, turned {@code quarters} in the world; -1 when they stand corner to corner. */
        static int way(int a, int b, int quarters) {
            int dx = Integer.signum(AT[b][0] - AT[a][0]);
            int dz = Integer.signum(AT[b][1] - AT[a][1]);
            if (dx != 0 && dz != 0) {
                return -1;
            }
            return (dz < 0 ? 0 : dx > 0 ? 1 : dz > 0 ? 2 : 3) + quarters & 3;
        }

        /** The words on the table: enough of them to know how all four are to stand, and no more. {@code quarters}: how the chamber is turned in the world. */
        public static List<String> words(long seed, int quarters) {
            int[] to = solution(seed);
            Random r = new Random(seed * 131L + quarters);
            List<Line> all = new ArrayList<>();
            int door = 2 + quarters & 3;
            for (int i = 0; i < 4; i++) {
                int a = i;
                String who = upper(NAME[a]);
                all.add(new Line(who + " looks to where " + SUN[to[a]] + ".", at -> at[a] == to[a], true));
                if (to[a] == door) {
                    all.add(new Line(who + " watches the door.", at -> at[a] == door, false));
                } else if (to[a] == (door ^ 2)) {
                    all.add(new Line(who + " has turned his back on the door.", at -> at[a] == (door ^ 2), false));
                } else {
                    all.add(new Line(who + " neither watches the door nor turns his back on it.", at -> (at[a] & 1) != (door & 1), false));
                }
                for (int k = 0; k < 4; k++) {
                    int b = k;
                    if (a == b) {
                        continue;
                    }
                    int way = way(a, b, quarters);
                    if (way >= 0) {
                        if (to[a] == way) {
                            all.add(new Line(who + " looks at " + NAME[b] + ".", at -> at[a] == way, false));
                        } else if (to[a] == (way ^ 2)) {
                            all.add(new Line(who + " will not look at " + NAME[b] + ": his back is turned.", at -> at[a] == (way ^ 2), false));
                        }
                    }
                    if (a < b) {
                        if (to[a] == to[b]) {
                            all.add(new Line(who + " and " + NAME[b] + " look the same way.", at -> at[a] == at[b], false));
                        } else if (to[a] == (to[b] ^ 2)) {
                            all.add(new Line(who + " looks one way, " + NAME[b] + " the very other.", at -> at[a] == (at[b] ^ 2), false));
                        }
                    }
                }
            }
            Collections.shuffle(all, r);
            all.sort(java.util.Comparator.comparing(Line::plain)); // the plain ones only where nothing else will do
            List<Line> said = new ArrayList<>();
            int left = 256;
            for (Line l : all) {
                said.add(l);
                int now = ways(said);
                if (now == left) {
                    said.remove(said.size() - 1);
                    continue;
                }
                left = now;
                if (left == 1) {
                    break;
                }
            }
            // whatever the later ones have made needless
            for (int i = said.size() - 1; i >= 0; i--) {
                Line l = said.remove(i);
                if (ways(said) != 1) {
                    said.add(i, l);
                }
            }
            Collections.shuffle(said, r);
            List<String> out = new ArrayList<>();
            said.forEach(l -> out.add(l.words));
            return out;
        }

        /** In how many ways the four can stand so that all of {@code said} is so. */
        private static int ways(List<Line> said) {
            int n = 0;
            int[] at = new int[4];
            for (int k = 0; k < 256; k++) {
                for (int i = 0; i < 4; i++) {
                    at[i] = k >> 2 * i & 3;
                }
                boolean so = true;
                for (Line l : said) {
                    so &= l.said.so(at);
                }
                n += so ? 1 : 0;
            }
            return n;
        }

        private static String upper(String s) {
            return Character.toUpperCase(s.charAt(0)) + s.substring(1);
        }

        /** King {@code i} turned a quarter. */
        public static Did turn(int[] state, long seed, int i) {
            state[i] = state[i] + 1 & 3;
            return java.util.Arrays.equals(state, solution(seed)) ? Did.DONE : Did.GOOD;
        }
    }

    // ------------------------------------------------------------------------------------------------------------- the bells
    /** Four bells and a drum that says what is to be played on them: longer every time. State: the round, how much of it has been played. */
    public static final class Bells {
        public static final int[][] AT = {{-6, -12}, {-3, -13}, {3, -13}, {6, -12}};
        /** The drum that plays the melody. */
        public static final int[] DRUM = {0, -6};
        /** How many notes each round asks for. */
        public static final int[] ROUND = {3, 4, 5, 7};
        /** Each bell's pitch, as the game counts it. */
        public static final float[] PITCH = {0.6F, 0.8F, 1.0F, 1.2F};
        /** The ticks between two notes of it as the drum has it played. */
        public static final int BEAT = 12;

        private Bells() {
        }

        /** The melody of {@code round}. Each round is a new one, no bell more than twice running. */
        public static int[] melody(long seed, int round) {
            Random r = new Random(seed * 17L + round * 7907L + 3L);
            int[] out = new int[ROUND[Math.min(round, ROUND.length - 1)]];
            for (int i = 0; i < out.length; i++) {
                do {
                    out[i] = r.nextInt(4);
                } while (i > 1 && out[i] == out[i - 1] && out[i] == out[i - 2]);
            }
            return out;
        }

        public static Did ring(int[] state, long seed, int bell) {
            int[] m = melody(seed, state[0]);
            if (m[state[1]] != bell) {
                state[1] = 0;
                return Did.WRONG;
            }
            if (++state[1] < m.length) {
                return Did.GOOD;
            }
            state[1] = 0;
            return ++state[0] == ROUND.length ? Did.DONE : Did.MORE;
        }
    }

    // ------------------------------------------------------------------------------------------------------------- the stepping stones
    /** A floor of plates over a pit: only one way over them holds. State: how many of that way's plates bear already. */
    public static final class Stones {
        public static final int COLUMNS = 5;
        public static final int ROWS = 4;
        /** A plate's side (blocks), the least x of the first column and the greatest z of the first row. */
        public static final int SIDE = 3;
        public static final int X0 = -7;
        public static final int Z0 = -4;
        /** How deep the pit under them is. */
        public static final int PIT = 5;

        private Stones() {
        }

        /** The one way over: plate after plate, each beside the last, from the first row to the last; at least eight of them. */
        public static int[] path(long seed) {
            Random r = new Random(seed * 23L + 11L);
            while (true) {
                List<Integer> way = new ArrayList<>();
                int at = r.nextInt(COLUMNS);
                way.add(at);
                while (at / COLUMNS < ROWS - 1 || way.size() < 8) {
                    int c = at % COLUMNS;
                    int w = at / COLUMNS;
                    List<Integer> next = new ArrayList<>();
                    for (int k = 0; k < 4; k++) {
                        int cc = c + (k == 0 ? 1 : k == 1 ? -1 : 0);
                        int ww = w + (k == 2 ? 1 : k == 3 ? -1 : 0);
                        int to = ww * COLUMNS + cc;
                        if (cc >= 0 && cc < COLUMNS && ww >= 0 && ww < ROWS && !way.contains(to)) {
                            next.add(to);
                        }
                    }
                    if (next.isEmpty()) {
                        way.clear();
                        break;
                    }
                    at = next.get(r.nextInt(next.size()));
                    way.add(at);
                }
                if (way.size() >= 8 && way.size() <= 13) {
                    return way.stream().mapToInt(Integer::intValue).toArray();
                }
            }
        }

        /** The plate at (x, z) of the chamber, or -1. */
        public static int plate(int x, int z) {
            int c = Math.floorDiv(x - X0, SIDE);
            int w = Math.floorDiv(Z0 - z, SIDE);
            return c < 0 || c >= COLUMNS || w < 0 || w >= ROWS ? -1 : w * COLUMNS + c;
        }

        /** The least x and the greatest z of plate {@code p}. */
        public static int[] corner(int p) {
            return new int[] {X0 + p % COLUMNS * SIDE, Z0 - p / COLUMNS * SIDE};
        }

        public static Did step(int[] state, long seed, int plate) {
            int[] way = path(seed);
            for (int i = 0; i < state[0]; i++) {
                if (way[i] == plate) {
                    return Did.NOTHING;
                }
            }
            if (state[0] < way.length && way[state[0]] == plate) {
                return ++state[0] == way.length ? Did.DONE : Did.GOOD;
            }
            state[0] = 0;
            return Did.WRONG;
        }
    }

    // ------------------------------------------------------------------------------------------------------------- the fires
    /** Nine fires in three rows: a touch lights or quenches one and those beside it. State: the bits of those that burn. */
    public static final class Fires {
        public static final int ALL = 511;

        private Fires() {
        }

        /** Where fire {@code i} stands. */
        public static int[] at(int i) {
            return new int[] {-5 + 5 * (i % 3), -4 - 5 * (i / 3)};
        }

        /** What a touch of {@code i} changes. */
        public static int cross(int i) {
            int x = i % 3;
            int z = i / 3;
            int bits = 1 << i;
            bits |= x > 0 ? 1 << i - 1 : 0;
            bits |= x < 2 ? 1 << i + 1 : 0;
            bits |= z > 0 ? 1 << i - 3 : 0;
            bits |= z < 2 ? 1 << i + 3 : 0;
            return bits;
        }

        /** Put out from all burning by four to six touches, so that as many light them all again; no more than four burn yet. */
        static int begun(long seed) {
            Random r = new Random(seed * 41L + 29L);
            while (true) {
                List<Integer> all = new ArrayList<>(List.of(0, 1, 2, 3, 4, 5, 6, 7, 8));
                Collections.shuffle(all, r);
                int bits = ALL;
                int n = 4 + r.nextInt(3);
                for (int i = 0; i < n; i++) {
                    bits ^= cross(all.get(i));
                }
                if (Integer.bitCount(bits) <= 4) {
                    return bits;
                }
            }
        }

        public static Did touch(int[] state, int i) {
            state[0] ^= cross(i);
            return state[0] == ALL ? Did.DONE : Did.GOOD;
        }
    }

    // ------------------------------------------------------------------------------------------------------------- the mirrors
    /**
     * A ray that comes in through the west wall and must leave by the north one, over the middle: mirrors on stands, each turned one of two
     * ways, and pillars that stop it. State: the bits of the mirrors that stand like a backslash seen from above.
     */
    public static final class Mirrors {
        public static final int N = 7;
        /** The column the ray must go out by. */
        public static final int OUT = 3;
        /** No way out meets fewer mirrors. */
        static final int LEAST = 5;
        public static final int NONE = 0;
        public static final int MIRROR = 1;
        public static final int PILLAR = 2;

        /** What stands on each node, by {@code column + N * row}, rows from the door. */
        public final int[] node = new int[N * N];
        /** Every mirror's node. */
        public int[] mirrors = {};
        /** The row the ray comes in by. */
        public int row;
        int begun;

        /** Where the ray goes: the nodes it turns at or ends at, first the one it comes in before (-1, row); whether it leaves where it should. */
        public record Ray(List<int[]> points, boolean out) {
        }

        private static final java.util.Map<Long, Mirrors> KNOWN = Collections.synchronizedMap(new java.util.LinkedHashMap<>(16, 0.75F, true) {
            @Override
            protected boolean removeEldestEntry(java.util.Map.Entry<Long, Mirrors> eldest) {
                return this.size() > 32;
            }
        });

        public static Mirrors of(long seed) {
            return KNOWN.computeIfAbsent(seed, Mirrors::new);
        }

        /** Where a node lies in the chamber. */
        public static int[] at(int column, int row) {
            return new int[] {-6 + 2 * column, -3 - 2 * row};
        }

        private Mirrors(long seed) {
            Random r = new Random(seed * 67L + 19L);
            while (true) {
                java.util.Arrays.fill(this.node, NONE);
                java.util.Map<Integer, Integer> turns = new java.util.LinkedHashMap<>();
                java.util.Set<Integer> crossed = new java.util.HashSet<>();
                int from = 1 + r.nextInt(N - 2);
                int c = -1;
                int w = from;
                int dx = 1;
                int dw = 0;
                boolean ok = true;
                boolean out = false;
                while (ok && !out) {
                    int run = 1 + r.nextInt(4);
                    if (turns.size() >= 5 && c == OUT && dw == 1) {
                        for (int q = w + 1; q < N; q++) {
                            ok &= !turns.containsKey(q * N + c);
                            crossed.add(q * N + c);
                        }
                        out = true;
                        break;
                    }
                    for (int k = 0; k < run && ok; k++) {
                        c += dx;
                        w += dw;
                        ok = c >= 0 && c < N && w >= 0 && w < N && !turns.containsKey(w * N + c);
                        if (ok && k < run - 1) {
                            crossed.add(w * N + c);
                        }
                    }
                    ok &= !crossed.contains(w * N + c) && turns.size() < 9;
                    if (!ok) {
                        break;
                    }
                    // rows grow to the north: "/" sends the east-going north, "\\" sends it south
                    boolean back = r.nextBoolean();
                    if (turns.size() >= 4 && c == OUT && dw == 0) {
                        back = dx < 0; // up and out
                    }
                    turns.put(w * N + c, back ? 1 : 0);
                    int nx = back ? -dw : dw;
                    int nw = back ? -dx : dx;
                    dx = nx;
                    dw = nw;
                }
                if (!out || !ok || turns.size() < 5) {
                    continue;
                }
                this.row = from;
                List<Integer> free = new ArrayList<>();
                for (int i = 0; i < N * N; i++) {
                    if (!turns.containsKey(i) && !crossed.contains(i)) {
                        free.add(i);
                    }
                }
                Collections.shuffle(free, r);
                List<Integer> all = new ArrayList<>(turns.keySet());
                int more = 3;
                int stone = 5;
                for (int i : free) {
                    if (more > 0) {
                        all.add(i);
                        more--;
                    } else if (stone > 0 && i % N != OUT) {
                        this.node[i] = PILLAR;
                        stone--;
                    }
                }
                Collections.sort(all);
                this.mirrors = all.stream().mapToInt(Integer::intValue).toArray();
                int bits = 0;
                for (int i = 0; i < this.mirrors.length; i++) {
                    this.node[this.mirrors[i]] = MIRROR;
                    bits |= turns.getOrDefault(this.mirrors[i], 0) << i;
                }
                int start = this.farFrom(this.ways(), r);
                if (start < 0) {
                    continue; // a short way out: laid out anew
                }
                this.begun = start;
                return;
            }
        }

        /** Every way out: the mirrors the ray meets on it (bits), and how they stand; none if it can get out by fewer than {@link #LEAST} of them. */
        private List<int[]> ways() {
            List<int[]> out = new ArrayList<>();
            for (int bits = 0; bits < 1 << this.mirrors.length; bits++) {
                Ray ray = this.ray(bits);
                if (!ray.out) {
                    continue;
                }
                int met = 0;
                for (int[] p : ray.points) {
                    int i = p[0] < 0 || p[1] >= N ? -1 : this.mirror(p[1] * N + p[0]);
                    met |= i < 0 ? 0 : 1 << i;
                }
                if (Integer.bitCount(met) < LEAST) {
                    return List.of();
                }
                out.add(new int[] {met, bits & met});
            }
            return out;
        }

        /** A way for all of them to stand that is three turns and more from every way out; -1 if there is none. */
        private int farFrom(List<int[]> ways, Random r) {
            for (int k = 0; k < 40 && !ways.isEmpty(); k++) {
                int start = r.nextInt(1 << this.mirrors.length);
                if (ways.stream().allMatch(w -> Integer.bitCount((start ^ w[1]) & w[0]) >= 3)) {
                    return start;
                }
            }
            return -1;
        }

        private int mirror(int node) {
            return java.util.Arrays.binarySearch(this.mirrors, node);
        }

        public Ray ray(int bits) {
            List<int[]> points = new ArrayList<>();
            points.add(new int[] {-1, this.row});
            int c = -1;
            int w = this.row;
            int dx = 1;
            int dw = 0;
            for (int k = 0; k < 400; k++) {
                c += dx;
                w += dw;
                if (c < 0 || c >= N || w < 0 || w >= N) {
                    points.add(new int[] {c, w});
                    return new Ray(points, w == N && c == OUT);
                }
                int what = this.node[w * N + c];
                if (what == PILLAR) {
                    points.add(new int[] {c, w});
                    return new Ray(points, false);
                }
                if (what == MIRROR) {
                    points.add(new int[] {c, w});
                    boolean back = (bits >> this.mirror(w * N + c) & 1) != 0;
                    int nx = back ? -dw : dw;
                    int nw = back ? -dx : dx;
                    dx = nx;
                    dw = nw;
                }
            }
            return new Ray(points, false);
        }

        public Did turn(int[] state, int i) {
            state[0] ^= 1 << i;
            return this.ray(state[0]).out ? Did.DONE : Did.GOOD;
        }
    }
}
