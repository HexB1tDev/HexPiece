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

    /**
     * A plan: its size, its cells (palette indices, x fastest, then z, then y, as ShipGrid), its palette (block ids; 0 air). 4.9.1: and
     * her hull's length (the grid's x past it is her bowsprit) and her deck's height (cells under it: her hull and her hold).
     */
    public record Plan(int sx, int sy, int sz, int[] cells, String[] palette, int helm, int length, int deck) {
        public Plan(int sx, int sy, int sz, int[] cells, String[] palette, int helm) {
            this(sx, sy, sz, cells, palette, helm, LENGTH, DECK);
        }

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
        return new Plan(sx, sy, sz, cells, palette, helm, LENGTH, DECK);
    }

    /**
     * 4.5.7: where her crew of {@code n} stand at sea (ship-local x and z of each, on her deck between the quarterdeck and the
     * forecastle): only on a plank of her deck with nothing of hers in the two cells over it (never in a mast, as two of 4.5.4's crew
     * were, nor a cannon or a rail), spread out (each the free place farthest from those already chosen, the first amidships).
     */
    public static double[][] crewSpots(Plan plan, int n) {
        java.util.List<int[]> free = new java.util.ArrayList<>();
        int deck = plan.deck();
        int from = Math.max(3, plan.length() / 5);
        for (int x = from; x < plan.length() - from; x++) {
            for (int z = 1; z < plan.sz() - 1; z++) {
                if (plan.at(x, deck, z) != 0 && plan.at(x, deck + 1, z) == 0 && plan.at(x, deck + 2, z) == 0) {
                    free.add(new int[] {x, z});
                }
            }
        }
        double[][] out = new double[Math.min(n, free.size())][];
        double cx = plan.length() / 2.0;
        double cz = plan.sz() / 2.0;
        boolean[] taken = new boolean[free.size()];
        for (int k = 0; k < out.length; k++) {
            int best = -1;
            double far = -Double.MAX_VALUE; // 4.9.1: the first pick is the free place nearest her middle, however far (a sloop's mast stands there)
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

    // ------------------------------------------------------------------------------------------------------------------ 4.9.1: sizes

    /**
     * 4.9.1 (the owner: "I want ships to vary in size, 1 of them in specific should be massive 1 for pirates and 1 for Marines, both of
     * these special ships have to be really really really big"): a sloop (one mast, two guns), the brig ({@link #pirate()} and {@link
     * #marine()}, as they were), a frigate (three masts, eight guns) and each side's flagship: a pirate galleon and a Marine battleship,
     * ninety blocks long, four masts with four courses of sail, a castle of two storeys over her stern, twenty-six guns, a figurehead.
     */
    public enum Size {
        SLOOP, BRIG, FRIGATE, FLAGSHIP
    }

    /** A side's ship of {@code size}. */
    public static Plan of(boolean pirate, Size size) {
        return switch (size) {
            case BRIG -> pirate ? pirate() : marine();
            case SLOOP -> build(SLOOP, pirate);
            case FRIGATE -> build(FRIGATE, pirate);
            case FLAGSHIP -> build(FLAGSHIP, pirate);
        };
    }

    /**
     * How a ship of a size is laid down: her hull's length and beam (odd), her deck's height, her grid's height; her masts (x along her,
     * height over her deck) and each one's sails (from, to: heights over her deck; half its width); her guns (x along her, one each
     * side); her quarterdeck's length and the storeys of a castle over it; her forecastle's length; her bowsprit's; a figurehead.
     */
    record Spec(int length, int beam, int deck, int height, int[] masts, int[] tops, int[][][] sails, int[] guns, int quarter, int castle,
                int fore, int sprit, boolean figurehead) {
    }

    static final Spec SLOOP = new Spec(19, 7, 3, 17, new int[] {9}, new int[] {12},
        new int[][][] {{{3, 7, 2}, {9, 11, 1}}}, new int[] {11}, 3, 0, 3, 3, false);
    static final Spec FRIGATE = new Spec(37, 11, 5, 27, new int[] {9, 18, 27}, new int[] {15, 19, 15},
        new int[][][] {{{3, 7, 3}, {9, 13, 2}}, {{3, 8, 4}, {10, 14, 3}, {16, 18, 2}}, {{3, 7, 3}, {9, 13, 2}}},
        new int[] {11, 15, 21, 25}, 6, 0, 5, 5, false);
    static final Spec FLAGSHIP = new Spec(91, 23, 12, 72, new int[] {19, 39, 59, 78}, new int[] {38, 52, 54, 40},
        new int[][][] {
            {{4, 11, 6}, {13, 20, 5}, {22, 28, 4}, {30, 34, 3}},
            {{4, 13, 9}, {15, 24, 8}, {26, 34, 6}, {36, 43, 4}, {45, 49, 3}},
            {{4, 13, 9}, {15, 24, 8}, {26, 35, 6}, {37, 44, 4}, {46, 51, 3}},
            {{4, 11, 7}, {13, 20, 6}, {22, 28, 4}, {30, 36, 3}}},
        new int[] {24, 29, 34, 44, 49, 54, 64, 69, 73, 82, 86, 14, 47}, 18, 2, 12, 12, true);

    /** A side's colours: her hull, keel, deck, rail, mast, sails, the sails' band, the flag's ground and mark, her castle's trim. */
    record Look(String hull, String keel, String deck, String rail, String mast, String sail, String band, String flag, String mark,
                String trim) {
    }

    static Look look(boolean pirate, Spec spec) {
        if (spec == FLAGSHIP) {
            return pirate
                ? new Look("minecraft:dark_oak_planks", "minecraft:dark_oak_planks", "minecraft:spruce_planks", "minecraft:dark_oak_fence",
                    "minecraft:dark_oak_log", "minecraft:black_wool", "minecraft:black_wool", "minecraft:black_wool", "minecraft:white_wool",
                    "minecraft:mangrove_planks")
                : new Look("minecraft:spruce_planks", "minecraft:dark_oak_planks", "minecraft:oak_planks", "minecraft:birch_fence",
                    "minecraft:spruce_log", "minecraft:white_wool", "minecraft:blue_wool", "minecraft:blue_wool", "minecraft:white_wool",
                    "minecraft:birch_planks");
        }
        return pirate
            ? new Look(HULL, KEEL, DECKING, RAIL, MAST, "minecraft:black_wool", "minecraft:black_wool", "minecraft:black_wool",
                "minecraft:white_wool", HULL)
            : new Look(HULL, KEEL, DECKING, RAIL, MAST, "minecraft:white_wool", "minecraft:blue_wool", "minecraft:blue_wool",
                "minecraft:white_wool", HULL);
    }

    /** A hull's half width at {@code x} along a hull {@code length} long and {@code beam} wide (as {@link #half} for the brig). */
    static double half(int x, int length, int beam) {
        double t = x / (double) (length - 1);
        double bow = t > 0.7 ? 1.0 - (t - 0.7) / 0.3 : 1.0;
        double stern = t < 0.12 ? 0.85 + 0.15 * t / 0.12 : 1.0;
        return (beam - 1) / 2.0 * Math.max(0.25, Math.sqrt(Math.max(0.0, bow))) * stern;
    }

    /** The cells being laid down: set and get within the grid (outside it, nothing). */
    static final class Lay {
        final int sx;
        final int sy;
        final int sz;
        final int[] cells;

        Lay(int sx, int sy, int sz) {
            this.sx = sx;
            this.sy = sy;
            this.sz = sz;
            this.cells = new int[sx * sy * sz];
        }

        void set(int x, int y, int z, int v) {
            if (x >= 0 && x < this.sx && y >= 0 && y < this.sy && z >= 0 && z < this.sz) {
                this.cells[x + this.sx * (z + this.sz * y)] = v;
            }
        }

        int get(int x, int y, int z) {
            return x >= 0 && x < this.sx && y >= 0 && y < this.sy && z >= 0 && z < this.sz ? this.cells[x + this.sx * (z + this.sz * y)] : 0;
        }
    }

    static Plan build(Spec spec, boolean pirate) {
        Look c = look(pirate, spec);
        int length = spec.length();
        int beam = spec.beam();
        int deck = spec.deck();
        int sx = length + spec.sprit();
        Lay g = new Lay(sx, spec.height(), beam);
        String[] palette = {null, c.hull(), c.keel(), c.deck(), c.rail(), c.mast(), c.sail(), c.band(), c.flag(), HELM, CANNON, c.mark(),
            BALLAST, CANNON_SOUTH, c.trim(), "minecraft:glass_pane"};
        final int hull = 1;
        final int keel = 2;
        final int floor = 3;
        final int rail = 4;
        final int mast = 5;
        final int sail = 6;
        final int band = 7;
        final int flag = 8;
        final int helmV = 9;
        final int gun = 10;
        final int mark = 11;
        final int ballast = 12;
        final int gunSouth = 13;
        final int trim = 14;
        final int window = 15;
        int mid = beam / 2;
        // the hull: a shell, rounder low down, a hold floor at y 1, the deck at `deck`; the keel along her bottom; for a deep hull a
        // deck between (her orlop) closing the hold
        for (int x = 0; x < length; x++) {
            double w = half(x, length, beam);
            for (int y = 0; y <= deck; y++) {
                double round = Math.min(1.0, 0.5 + 0.5 * y / Math.max(1.0, deck * 0.6));
                double wy = y == 0 ? Math.min(1.0, w) : w * round;
                double below = x > 0 ? half(x - 1, length, beam) * round : 0.0;
                for (int z = 0; z < beam; z++) {
                    double d = Math.abs(z - mid);
                    if (d > wy + 0.01) {
                        continue;
                    }
                    boolean shell = d > wy - 1.0 || y == 0 || y == 1 || y == deck || x == 0 || x == length - 1
                        || half(x + 1, length, beam) < d || x > 0 && d > below || deck >= 7 && y == deck - 4;
                    if (shell) {
                        // a band of trim along her side just under her deck (the flagship's colours)
                        int v = y == 0 ? keel : y == deck ? floor : spec == FLAGSHIP && y >= deck - 2 && d > wy - 1.0 ? trim : hull;
                        g.set(x, y, z, v);
                    }
                }
            }
            for (int z = 0; z < beam; z++) {
                double d = Math.abs(z - mid);
                if (d <= w + 0.01 && d > w - 1.0 && g.get(x, deck, z) != 0) {
                    g.set(x, deck + 1, z, rail);
                }
            }
        }
        // her ballast on the hold's floor amidships
        int bw = beam >= 15 ? 2 : beam >= 9 ? 1 : 0;
        for (int x = length / 6; x <= length * 4 / 5; x++) {
            for (int z = mid - bw; z <= mid + bw; z++) {
                g.set(x, 1, z, ballast);
            }
        }
        // the quarterdeck over her stern (railed), a castle of storeys over it for the flagship (walls with windows), the helm on top
        int top = deck + 1;
        for (int x = 0; x <= spec.quarter(); x++) {
            for (int z = 0; z < beam; z++) {
                if (g.get(x, deck, z) == 0) {
                    continue;
                }
                boolean edge = Math.abs(z - mid) > half(x, length, beam) - 1.0;
                g.set(x, deck + 1, z, edge ? hull : floor);
                for (int s = 0; s < spec.castle(); s++) {
                    int base = deck + 2 + s * 4;
                    boolean wall = edge || x == spec.quarter() || x == 0;
                    for (int y = base; y < base + 3; y++) {
                        boolean door = x == spec.quarter() && Math.abs(z - mid) <= 1 && y < base + 2 && s == 0;
                        boolean glass = wall && !door && (y == base + 1) && (x % 3 == 1 || z % 3 == 1) && !(x == 0 && z == mid);
                        g.set(x, y, z, !wall || door ? 0 : glass ? window : trim);
                    }
                    g.set(x, base + 3, z, edge ? trim : floor);
                }
                int railY = deck + 2 + spec.castle() * 4;
                if (edge || x == spec.quarter() && Math.abs(z - mid) > 1) {
                    g.set(x, railY, z, rail);
                }
            }
        }
        top = deck + 1 + spec.castle() * 4;
        // the forecastle: her bow raised a deck, railed
        for (int x = length - spec.fore(); x < length; x++) {
            for (int z = 0; z < beam; z++) {
                if (g.get(x, deck, z) != 0) {
                    boolean edge = Math.abs(z - mid) > half(x, length, beam) - 1.0 || x == length - 1;
                    g.set(x, deck + 1, z, edge ? hull : floor);
                    if (edge) {
                        g.set(x, deck + 2, z, rail);
                    }
                }
            }
        }
        // the bowsprit, up and out over her stem
        for (int x = length - 1; x < sx; x++) {
            g.set(x, deck + 2 + (x - (length - 1)) / 2, mid, mast);
        }
        // the figurehead under it (the flagship's): a skull for the pirates, the Marines' white and blue
        if (spec.figurehead()) {
            for (int y = deck - 2; y <= deck; y++) {
                for (int z = mid - 1; z <= mid + 1; z++) {
                    boolean eye = y == deck - 1 && z != mid;
                    g.set(length, y, z, pirate ? (eye ? flag : mark) : (z == mid && y == deck - 1 ? band : mark));
                }
            }
        }
        int helm = index(sx, beam, 2, top + 1, mid);
        g.cells[helm] = helmV;
        // guns at her rail, one each side
        for (int x : spec.guns()) {
            for (int side = 0; side < 2; side++) {
                int z = side == 0 ? 0 : beam - 1;
                while (g.get(x, deck + 1, z) != rail && z != mid) {
                    z += side == 0 ? 1 : -1;
                }
                if (z != mid) {
                    g.set(x, deck + 1, z, side == 0 ? gun : gunSouth);
                }
            }
        }
        // the flagship's lower guns: a row of ports along each side of her hull, under her deck (her gunners man those on deck)
        if (spec == FLAGSHIP) {
            int y = deck - 3;
            for (int x : spec.guns()) {
                for (int side = 0; side < 2; side++) {
                    int z = side == 0 ? 0 : beam - 1;
                    while (g.get(x, y, z) == 0 && z != mid) {
                        z += side == 0 ? 1 : -1;
                    }
                    if (z != mid) {
                        g.set(x, y, z, side == 0 ? gun : gunSouth);
                    }
                }
            }
        }
        // masts, square-rigged: each course a sail across her just aft of its mast (the Marines' with a blue band), a crow's nest
        int last = 0;
        for (int m = 0; m < spec.masts().length; m++) {
            int mx = spec.masts()[m];
            int mastTop = deck + spec.tops()[m];
            last = Math.max(last, mastTop);
            for (int y = deck + 1; y <= mastTop && y < spec.height(); y++) {
                g.set(mx, y, mid, mast);
            }
            for (int[] s : spec.sails()[m]) {
                for (int y = deck + s[0]; y <= deck + s[1]; y++) {
                    for (int z = mid - s[2]; z <= mid + s[2]; z++) {
                        if (z != mid) {
                            boolean stripe = !pirate && y == deck + (s[0] + s[1]) / 2;
                            g.set(mx + 1, y, z, stripe ? band : sail);
                        }
                    }
                }
            }
            if (spec == FLAGSHIP) {
                int nest = mastTop - 3;
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx != 0 || dz != 0) {
                            g.set(mx + dx, nest, mid + dz, floor);
                            g.set(mx + dx, nest + 1, mid + dz, rail);
                        }
                    }
                }
            }
        }
        // the flag at the aftmost masthead, flying aft: the Jolly Roger (a skull over crossed bones' ends) or the Marines' pennant
        int fm = spec.masts()[0];
        int fy = deck + spec.tops()[0];
        int fw = spec == FLAGSHIP ? 7 : 4;
        int fh = spec == FLAGSHIP ? 6 : 4;
        for (int y = fy - fh + 1; y <= fy; y++) {
            for (int i = 1; i <= fw; i++) {
                int x = fm - i;
                int row = fy - y;
                if (pirate) {
                    boolean white;
                    if (fw == 7) {
                        int col = fw - i;
                        white = row == 1 && col >= 2 && col <= 4 || row == 2 && (col == 2 || col == 4) || row == 3 && col >= 2 && col <= 4
                            || row == 4 && (col == 0 || col == 3 || col == 6) || row == 5 && (col == 1 || col == 5);
                    } else {
                        white = (i == 2 || i == 3) && row == 1 || (i == 1 || i == 4) && row == 3;
                    }
                    g.set(x, y, mid, white ? mark : flag);
                } else if (row <= fh - 2 && (i <= fw - row || row == 1)) {
                    g.set(x, y, mid, flag);
                }
            }
        }
        return new Plan(sx, spec.height(), beam, g.cells, palette, helm, length, deck);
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
