package com.hexhaki.piece.ship;

/**
 * 4.5.4 (the owner: "Pirates and Marines now spawn in their own big boats in the sea"): the ships the sea's two sides sail, made in
 * code (pure, previewed by tools/preview/ShipPlanShots, tested in ShipTests): a pirate brig and a marine frigate, the same hull (27
 * long, 9 wide, a closed hold under her deck, a raised quarterdeck with the helm, bulwarks with four gun ports and their cannons) and
 * two square-rigged masts; the pirate's sails black with a Jolly Roger at the masthead, the marine's white with a blue band and a blue
 * pennant. Her blocks are block ids (the server turns them into blocks); +X is her bow, +Y up, +Z her starboard side (her right).
 */
public final class ShipPlans {
    private ShipPlans() {
    }

    /** A plan: its size, its cells (palette indices, x fastest, then z, then y, as ShipGrid), its palette (block ids; 0 air). */
    public record Plan(int sx, int sy, int sz, int[] cells, String[] palette, int helm) {
        public int at(int x, int y, int z) {
            return this.cells[x + this.sx * (z + this.sz * y)];
        }

        /** How many blocks she has. */
        public int blocks() {
            int n = 0;
            for (int c : this.cells) {
                if (c != 0) {
                    n++;
                }
            }
            return n;
        }
    }

    public static final int LENGTH = 27;
    public static final int BEAM = 9;
    public static final int HEIGHT = 20;
    /** The deck's height (cells under it: the hull and her hold). */
    public static final int DECK = 4;

    static final String HULL = "minecraft:spruce_planks";
    static final String KEEL = "minecraft:dark_oak_planks";
    static final String DECKING = "minecraft:oak_planks";
    static final String RAIL = "minecraft:spruce_fence";
    static final String MAST = "minecraft:spruce_log";
    /**
     * 4.6.0 (the owner: "the helm is spawning side ways"): her helm's wheel faces aft, toward whoever stands at it, so that her bow (+X,
     * east: ShipHelmBlock.bow, away from the wheel's face) is ahead of them: a helm's own state faces north (its wheel across her).
     * NpcShips reads the "[facing=west]".
     */
    static final String HELM = "hexhaki:ship_helm[facing=west]";
    static final String CANNON = "hexhaki:ship_cannon";
    /**
     * 4.5.8: the cannons on her +Z side, their barrels out over that side (a cannon's own state faces north, -Z: 4.5.4's port guns
     * pointed in across her deck). NpcShips reads the "[facing=south]".
     */
    static final String CANNON_SOUTH = CANNON + "[facing=south]";
    /**
     * 4.5.7 (the owner: "they're going sideways", the frigate in their picture lying over on her side): her ballast, stone laid on her
     * hold's floor amidships, three wide (the hold is closed: never seen). Without it her weight stood at her deck's height over a
     * hull nine wide, she was top-heavy and the swell laid her over about 15 degrees, where she stayed; with it she floats upright and
     * rights herself (ShipTests.upright).
     */
    static final String BALLAST = "minecraft:cobblestone";
    static final int BALLAST_FROM = 4;
    static final int BALLAST_TO = 21;

    /** The pirate brig. */
    public static Plan pirate() {
        return plan("minecraft:black_wool", "minecraft:black_wool", "minecraft:white_wool", true);
    }

    /** The marine frigate. */
    public static Plan marine() {
        return plan("minecraft:white_wool", "minecraft:blue_wool", "minecraft:blue_wool", false);
    }

    /** The hull's half width at {@code x} along her (its widest amidships, narrowing to the bow, a little to the stern). */
    static double half(int x) {
        double t = x / (double) (LENGTH - 1);
        double bow = t > 0.7 ? 1.0 - (t - 0.7) / 0.3 : 1.0;
        double stern = t < 0.12 ? 0.85 + 0.15 * t / 0.12 : 1.0;
        return 4.0 * Math.max(0.25, Math.sqrt(Math.max(0.0, bow))) * stern;
    }

    /** The grid's length: her hull and the bowsprit reaching out over her bow. */
    public static final int GRID = LENGTH + 4;

    static Plan plan(String sail, String band, String flag, boolean pirate) {
        int sx = GRID;
        int sy = HEIGHT;
        int sz = BEAM;
        int[] cells = new int[sx * sy * sz];
        String[] palette = {null, HULL, KEEL, DECKING, RAIL, MAST, sail, band, flag, HELM, CANNON, "minecraft:white_wool", BALLAST,
            CANNON_SOUTH};
        int mid = BEAM / 2;
        // the hull: a shell, rounder low down, a hold floor at y 1, the deck at DECK; the keel along her bottom
        for (int x = 0; x < LENGTH; x++) {
            double w = half(x);
            for (int y = 0; y <= DECK; y++) {
                double wy = y == 0 ? Math.min(1.0, w) : w * Math.min(1.0, 0.55 + 0.15 * y);
                for (int z = 0; z < sz; z++) {
                    double d = Math.abs(z - mid);
                    if (d > wy + 0.01) {
                        continue;
                    }
                    boolean shell = d > wy - 1.0 || y == 0 || y == 1 || y == DECK || x == 0 || x == LENGTH - 1 || half(x + 1) < d || x > 0
                        && Math.abs(z - mid) > half(x - 1) * Math.min(1.0, 0.55 + 0.15 * y);
                    if (shell) {
                        set(cells, sx, sz, x, y, z, y == 0 ? 2 : y == DECK ? 3 : 1);
                    }
                }
            }
            // the bulwarks: a rail along the deck's edge
            for (int z = 0; z < sz; z++) {
                double d = Math.abs(z - mid);
                if (d <= w + 0.01 && d > w - 1.0 && get(cells, sx, sz, x, DECK, z) != 0) {
                    set(cells, sx, sz, x, DECK + 1, z, 4);
                }
            }
        }
        // 4.5.7: her ballast on the hold's floor
        for (int x = BALLAST_FROM; x <= BALLAST_TO; x++) {
            for (int z = mid - 1; z <= mid + 1; z++) {
                set(cells, sx, sz, x, 1, z, 12);
            }
        }
        // the quarterdeck: raised over her stern, the helm on it
        for (int x = 0; x <= 4; x++) {
            for (int z = 0; z < sz; z++) {
                if (get(cells, sx, sz, x, DECK, z) != 0) {
                    set(cells, sx, sz, x, DECK + 1, z, Math.abs(z - mid) > half(x) - 1.0 ? 1 : 3);
                    if (Math.abs(z - mid) > half(x) - 1.0) {
                        set(cells, sx, sz, x, DECK + 2, z, 4);
                    }
                }
            }
        }
        // the forecastle: her bow raised a deck, railed; the bowsprit reaching up and out over her stem
        for (int x = LENGTH - 5; x < LENGTH; x++) {
            for (int z = 0; z < sz; z++) {
                if (get(cells, sx, sz, x, DECK, z) != 0) {
                    boolean edge = Math.abs(z - mid) > half(x) - 1.0 || x == LENGTH - 1;
                    set(cells, sx, sz, x, DECK + 1, z, edge ? 1 : 3);
                    if (edge) {
                        set(cells, sx, sz, x, DECK + 2, z, 4);
                    }
                }
            }
        }
        for (int x = LENGTH - 1; x < sx; x++) {
            set(cells, sx, sz, x, DECK + 2 + (x - (LENGTH - 1)) / 2, mid, 5);
        }
        int helm = index(sx, sz, 2, DECK + 2, mid);
        cells[helm] = 9;
        // four gun ports, their cannons behind them
        for (int x : new int[] {9, 15}) {
            for (int z : new int[] {0, sz - 1}) {
                int zz = z == 0 ? 0 : sz - 1;
                while (get(cells, sx, sz, x, DECK + 1, zz) == 0 && zz != mid) {
                    zz += z == 0 ? 1 : -1;
                }
                set(cells, sx, sz, x, DECK + 1, zz, z == 0 ? 10 : 13);
            }
        }
        // two masts, square-rigged: a course and a topsail on each, across her
        for (int mx : new int[] {8, 17}) {
            for (int y = DECK + 1; y < HEIGHT - 1; y++) {
                set(cells, sx, sz, mx, y, mid, 5);
            }
            for (int[] s : new int[][] {{DECK + 4, DECK + 8, 3}, {DECK + 10, DECK + 13, 2}}) {
                for (int y = s[0]; y <= s[1]; y++) {
                    for (int z = mid - s[2]; z <= mid + s[2]; z++) {
                        if (z != mid) {
                            boolean stripe = !pirate && y == (s[0] + s[1]) / 2;
                            set(cells, sx, sz, mx + 1, y, z, stripe ? 7 : 6);
                        }
                    }
                }
            }
        }
        // the flag at the aft masthead, flying aft: the Jolly Roger (black, a white skull over two crossed bones' ends) or the Marines'
        // blue pennant (narrowing to a point)
        int fy = HEIGHT - 2;
        for (int y = fy - 3; y <= fy; y++) {
            for (int x = 4; x <= 7; x++) {
                if (pirate) {
                    boolean skull = (x == 5 || x == 6) && y == fy - 1;
                    boolean bones = (x == 4 || x == 7) && y == fy - 3;
                    set(cells, sx, sz, x, y, mid, skull || bones ? 11 : 6);
                } else if (y >= fy - 2 && (x >= 6 || y == fy - 1)) {
                    set(cells, sx, sz, x, y, mid, 8);
                }
            }
        }
        return new Plan(sx, sy, sz, cells, palette, helm);
    }

    /**
     * 4.5.7: where her crew of {@code n} stand at sea (ship-local x and z of each, on her deck between the quarterdeck and the
     * forecastle): only on a plank of her deck with nothing of hers in the two cells over it (never in a mast, as two of 4.5.4's crew
     * were, nor a cannon or a rail), spread out (each the free place farthest from those already chosen, the first amidships).
     */
    public static double[][] crewSpots(Plan plan, int n) {
        java.util.List<int[]> free = new java.util.ArrayList<>();
        for (int x = 5; x < LENGTH - 5; x++) {
            for (int z = 1; z < plan.sz() - 1; z++) {
                if (plan.at(x, DECK, z) != 0 && plan.at(x, DECK + 1, z) == 0 && plan.at(x, DECK + 2, z) == 0) {
                    free.add(new int[] {x, z});
                }
            }
        }
        double[][] out = new double[Math.min(n, free.size())][];
        double cx = LENGTH / 2.0;
        double cz = plan.sz() / 2.0;
        boolean[] taken = new boolean[free.size()];
        for (int k = 0; k < out.length; k++) {
            int best = -1;
            double far = -1.0;
            for (int i = 0; i < free.size(); i++) {
                if (taken[i]) {
                    continue;
                }
                double px = free.get(i)[0] + 0.5;
                double pz = free.get(i)[1] + 0.5;
                double d;
                if (k == 0) {
                    d = -((px - cx) * (px - cx) + (pz - cz) * (pz - cz));
                } else {
                    d = Double.MAX_VALUE;
                    for (int j = 0; j < k; j++) {
                        d = Math.min(d, (px - out[j][0]) * (px - out[j][0]) + (pz - out[j][1]) * (pz - out[j][1]));
                    }
                }
                if (d > far) {
                    far = d;
                    best = i;
                }
            }
            taken[best] = true;
            out[k] = new double[] {free.get(best)[0] + 0.5, free.get(best)[1] + 0.5};
        }
        return out;
    }

    static int index(int sx, int sz, int x, int y, int z) {
        return x + sx * (z + sz * y);
    }

    static void set(int[] cells, int sx, int sz, int x, int y, int z, int v) {
        if (x >= 0 && x < sx && z >= 0 && z < sz && y >= 0 && y < HEIGHT) {
            cells[index(sx, sz, x, y, z)] = v;
        }
    }

    static int get(int[] cells, int sx, int sz, int x, int y, int z) {
        return x >= 0 && x < sx && z >= 0 && z < sz && y >= 0 && y < HEIGHT ? cells[index(sx, sz, x, y, z)] : 0;
    }
}
