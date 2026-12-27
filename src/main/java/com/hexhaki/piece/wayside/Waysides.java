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
package com.hexhaki.piece.wayside;

import com.hexhaki.piece.ruin.Carving;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.treasure.TreasureRules;
import com.hexhaki.piece.world.IslandField;
import com.hexhaki.piece.world.RiverField;
import com.hexhaki.piece.world.Strongholds;
import com.hexhaki.piece.world.VillageGround;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Where the tiny things by the way ({@link Wayside}) lie on an island, and what is buried near them (pure). Each kind comes once on an island at
 * most, well apart from the others and off everything great: the town, a stronghold, the old world's finds. Of some of them somebody knew more: a
 * chest lies so many paces from one, and the scrap of paper that says so in the stores of another not far off.
 */
public final class Waysides {
    public static final int WAITS = 0;
    public static final int STANDS = 1;
    public static final int NEVER = 2;

    /** Blocks between two of them, and between one and a find's land, the middle of a town, a stronghold. */
    public static final double APART = 46.0;
    /** Nothing of one, wherever it is set in the end, may lie on the ground a find works round itself: a barrel there would count as somebody's. */
    public static final double FINDS = Carving.YARD + Placing.ASIDE * 1.2 + 2.0;
    public static final double TOWN = 132.0;
    public static final double STRONGHOLD = 84.0;
    /** How far a paper lies from the thing it speaks of: both are there to be seen at once. */
    public static final double KNOWN_LEAST = 40.0;
    public static final double KNOWN_MOST = 190.0;
    /** The paces from a thing to what is buried near it. */
    public static final int PACES_LEAST = 7;
    public static final int PACES_MOST = 14;
    /** How deep under the top of the ground the chest is: two blocks to dig, then it. */
    public static final int SPADES = 2;

    private static final double SHORE_LEAST = IslandField.COAST + 0.02;
    private static final double SHORE_MOST = IslandField.COAST + 0.16;
    private static final int SEA = 63;
    private static final int TRIES = 34;
    private static final long SALT = 0x5EA_0B0_77L;

    private static final String[] NUMBERS = {"No", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen"};
    private static final String[] WAYS = {"to the north", "towards the sunrise", "to the south", "towards the sunset"};
    private static final String[] SIGNED = {"I'll be back for it before the winter.", "Tell nobody. Least of all my brother.", "Half of it is yours, Maro, if I don't come back.", "Mark it, then burn this.",
        "Not a word to the captain.", "If you are not me: shame on you.", "My knees won't have the hill again. You dig.", "It was never about the gold. But dig anyway.", "Bring a shovel. I had to use a pan."};

    private Waysides() {
    }

    /** One of them: what, from which seed, where (its middle, the first level over the ground, turned by quarters); what is buried near it, and whose paper it keeps. */
    public static final class Spot {
        public final Wayside what;
        public final long seed;
        public int x;
        public final int y;
        public int z;
        public final int turn;
        public int state;
        /** The way (north, east, south, west) and the paces to the chest near it; 0 paces: none. */
        public int way;
        public int paces;
        /** Whether that chest lies in the ground. */
        public boolean buried;
        /** The one of the island's list its paper speaks of, or -1. */
        public int knows = -1;

        Spot(Wayside what, long seed, int x, int y, int z, int turn) {
            this.what = what;
            this.seed = seed;
            this.x = x;
            this.y = y;
            this.z = z;
            this.turn = turn;
        }

        public int chestX() {
            return this.x + (this.way == 1 ? this.paces : this.way == 3 ? -this.paces : 0);
        }

        public int chestZ() {
            return this.z + (this.way == 0 ? -this.paces : this.way == 2 ? this.paces : 0);
        }
    }

    /** What the paper about {@code spot}'s chest says, line by line. */
    public static List<String> paper(Spot spot) {
        return List.of(NUMBERS[spot.paces] + " paces from " + spot.what.label + ",", WAYS[spot.way] + ". " + NUMBERS[SPADES] + " spades deep.",
            SIGNED[(int) Math.floorMod(spot.seed >> 7, (long) SIGNED.length)]);
    }

    /** The things of the island {@code is} (its field's numbers, then its cell) between the lands ({x0, z0, x1, z1}) that are {@code taken}. */
    public static List<Spot> plan(double[] is, long seed, OldWorld.Land land, List<int[]> taken) {
        Random r = new Random(seed ^ SALT + (long) is[6] * 0x9E3779B97F4A7C15L + (long) is[7] * 0xC2B2AE3D27D4EB4FL);
        List<Wayside> shore = new ArrayList<>(Arrays.stream(Wayside.values()).filter(w -> w.beach).toList());
        List<Wayside> inland = new ArrayList<>(Arrays.stream(Wayside.values()).filter(w -> !w.beach).toList());
        Collections.shuffle(shore, r);
        Collections.shuffle(inland, r);
        List<Spot> out = new ArrayList<>();
        int onShore = Math.min(5, 1 + (int) (is[2] / 90.0) + r.nextInt(2));
        int more = Math.min(8, 1 + (int) (is[2] / 62.0) + r.nextInt(2));
        for (int k = 0; k < onShore + more; k++) {
            Spot s = place(k < onShore ? shore.get(k) : inland.get(k - onShore), is, seed, r, land, taken, out);
            if (s != null) {
                out.add(s);
            }
        }
        int chests = is[2] < 170.0 ? 1 : is[2] < 280.0 ? 2 : 3;
        List<Integer> order = new ArrayList<>(java.util.stream.IntStream.range(0, out.size()).boxed().toList());
        Collections.shuffle(order, r);
        for (int k : order) {
            if (chests > 0 && bury(out, k, seed, r, land, taken)) {
                chests--;
            }
        }
        return out;
    }

    private static Spot place(Wayside what, double[] is, long seed, Random r, OldWorld.Land land, List<int[]> taken, List<Spot> others) {
        int[] village = VillageGround.chosen(is[0], is[1], seed);
        Strongholds.Site hold = Strongholds.on(is[0], is[1], seed);
        for (int k = 0; k < TRIES; k++) {
            double a = r.nextDouble() * Math.PI * 2.0;
            double coast = IslandField.coast(is, a);
            double d = coast * (0.12 + 0.74 * Math.sqrt(r.nextDouble()));
            if (what.beach) {
                // in from the sea until the ground is dry
                d = coast * 1.08;
                while (d > coast * 0.6 && IslandField.field(is[0] + Math.cos(a) * d, is[1] + Math.sin(a) * d, seed) < SHORE_LEAST) {
                    d -= 2.0;
                }
                d -= Wayside.WIDE + 1.0 + r.nextInt(5);
            }
            int x = (int) Math.floor(is[0] + Math.cos(a) * d);
            int z = (int) Math.floor(is[1] + Math.sin(a) * d);
            if (!free(what, x, z, seed, village, hold, taken, others)) {
                continue;
            }
            int y = level(land, x, z, Wayside.WIDE - 1, what.beach ? 1 : 2);
            if (y == Integer.MIN_VALUE || what.beach && y > SEA + 5) {
                continue;
            }
            return new Spot(what, r.nextLong(), x, y, z, what.beach ? OldWorld.facing(Math.cos(a), Math.sin(a)) : r.nextInt(4));
        }
        return null;
    }

    private static boolean free(Wayside what, int x, int z, long seed, int[] village, Strongholds.Site hold, List<int[]> taken, List<Spot> others) {
        if (village != null && Math.hypot(village[0] * 16.0 + 8.0 - x, village[1] * 16.0 + 8.0 - z) < TOWN || hold != null && Math.hypot(hold.x() - x, hold.z() - z) < STRONGHOLD) {
            return false;
        }
        for (Spot s : others) {
            if (Math.hypot(s.x - x, s.z - z) < APART) {
                return false;
            }
        }
        if (away(taken, x, z) < FINDS + Wayside.WIDE) {
            return false;
        }
        for (int k = 0; k < 4; k++) {
            double cx = x + (k & 1) * 8.0 - 4.0;
            double cz = z + (k >> 1) * 8.0 - 4.0;
            double field = IslandField.field(cx, cz, seed);
            if (what.beach ? field < IslandField.COAST || field > SHORE_MOST || RiverField.field(cx, cz, seed) < TreasureRules.CLEAR_OF_RIVER : !TreasureRules.ground(cx, cz, seed)) {
                return false;
            }
        }
        return true;
    }

    private static double away(List<int[]> taken, double x, double z) {
        double least = Double.MAX_VALUE;
        for (int[] t : taken) {
            least = Math.min(least, Math.hypot(Math.max(0.0, Math.max(t[0] - x, x - t[2])), Math.max(0.0, Math.max(t[1] - z, z - t[3]))));
        }
        return least;
    }

    /** The first level over dry ground that hardly rises within {@code wide} of (x, z); MIN_VALUE where there is none. */
    private static int level(OldWorld.Land land, int x, int z, int wide, int rise) {
        int mid = land.height(x, z);
        int low = mid;
        int high = mid;
        for (int k = 0; k < 4 && high - low <= rise; k++) {
            int h = land.height(x + ((k & 1) * 2 - 1) * wide, z + ((k >> 1) * 2 - 1) * wide);
            low = Math.min(low, h);
            high = Math.max(high, h);
        }
        return low <= SEA || high - low > rise ? Integer.MIN_VALUE : mid;
    }

    /** Whether a chest found its ground near the {@code k}th, and another thing that can keep the paper about it. */
    private static boolean bury(List<Spot> all, int k, long seed, Random r, OldWorld.Land land, List<int[]> taken) {
        Spot of = all.get(k);
        int keeper = -1;
        double least = KNOWN_MOST;
        for (int i = 0; i < all.size(); i++) {
            Spot s = all.get(i);
            double d = Math.hypot(s.x - of.x, s.z - of.z);
            if (i != k && s.what.stores && s.knows < 0 && s.paces == 0 && d >= KNOWN_LEAST && d < least) {
                least = d;
                keeper = i;
            }
        }
        if (keeper < 0 || of.knows >= 0) {
            return false;
        }
        int first = r.nextInt(4);
        for (int w = 0; w < 4; w++) {
            of.way = first + w & 3;
            of.paces = PACES_LEAST + r.nextInt(PACES_MOST - PACES_LEAST + 1);
            int x = of.chestX();
            int z = of.chestZ();
            boolean dry = of.what.beach ? IslandField.field(x, z, seed) > SHORE_LEAST : TreasureRules.ground(x, z, seed);
            if (dry && away(taken, x, z) > FINDS && level(land, x, z, 2, 1) != Integer.MIN_VALUE) {
                all.get(keeper).knows = k;
                return true;
            }
        }
        of.way = 0;
        of.paces = 0;
        return false;
    }

    // ------------------------------------------------------------------------------------------------------------------ kept
    public static String text(List<Spot> spots) {
        StringBuilder out = new StringBuilder();
        for (Spot s : spots) {
            out.append(out.isEmpty() ? "" : ";").append(s.what.name()).append(' ').append(s.seed).append(' ').append(s.x).append(' ').append(s.y).append(' ').append(s.z).append(' ').append(s.turn).append(' ').append(s.state)
                .append(' ').append(s.way).append(' ').append(s.paces).append(' ').append(s.buried ? 1 : 0).append(' ').append(s.knows);
        }
        return out.toString();
    }

    public static List<Spot> read(String text) {
        List<Spot> out = new ArrayList<>();
        for (String one : text.split(";")) {
            String[] w = one.split(" ");
            if (w.length == 11) {
                Spot s = new Spot(Wayside.valueOf(w[0]), Long.parseLong(w[1]), Integer.parseInt(w[2]), Integer.parseInt(w[3]), Integer.parseInt(w[4]), Integer.parseInt(w[5]));
                s.state = Integer.parseInt(w[6]);
                s.way = Integer.parseInt(w[7]);
                s.paces = Integer.parseInt(w[8]);
                s.buried = w[9].equals("1");
                s.knows = Integer.parseInt(w[10]);
                out.add(s);
            }
        }
        return out;
    }
}
