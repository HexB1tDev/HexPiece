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
package com.hexhaki.piece.fleet;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * 4.10.0: how a mob finds its way about a ship's decks (Minecraft's own pathfinder sees only the sea under her). Her walking graph, built
 * once a type from her own solids (pure, the tests build it too): a node on every floor top a mob stands on and fits over (a 0.25 block
 * grid, its feet's middle there, half width {@link #W}, height {@link #H}), a link to each neighbour only where her deck solver itself
 * walks a mob from the one to the other (fleet/DeckSolver, Minecraft's steps of {@link #STEP}, drops of at most {@link #DROP}; no corner
 * cut across a diagonal), so a path over it is one the game's own collision walks. Paths are A* over it, in her frame.
 */
public final class DeckNav {
    /** The grid (blocks), the mob's box (half width, height), its step up and the drop it takes down (blocks). */
    public static final double CELL = 0.25;
    public static final double W = 0.3;
    /** The width her graph keeps clear (half, blocks): a mob's and a margin, so a path never runs touching a wall (a hair of drift would catch it). */
    public static final double CLEAR = W + 0.02;
    public static final double H = 1.8;
    public static final double STEP = 0.6;
    public static final double DROP = 1.5;
    /**
     * 5.0.1: a node is firm when her floor is under its middle (within {@link #FIRM} of it): a mob there can drift that far and still
     * stand. Paths keep to firm nodes where they can: an edge node costs {@link #EDGE_COST} times its length (a path along a hatch's edge,
     * held by its last five hundredths, walked a mob into her hold); a stair's open treads are edge nodes, and still walked.
     */
    public static final double FIRM = 0.1;
    public static final double EDGE_COST = 6.0;
    /** How many nodes a search may open (a path is given up beyond it). */
    static final int SEARCH = 40000;

    final ShipType type;
    /** The nodes: feet's middle, her frame. */
    public final float[] nx;
    public final float[] ny;
    public final float[] nz;
    /** Each node's links (node ids). */
    final int[][] links;
    /** Whether each node is firm ({@link #FIRM}). */
    public final boolean[] firm;
    /** Nodes by column (ix, iz). */
    private final Map<Long, int[]> columns;
    /**
     * 5.9.2: each node's walk (her strongly linked parts: two nodes share one when each is walked to from the other), and how many
     * nodes each walk has.
     */
    private final int[] walk;
    private final int[] walkSize;
    private final double x0;
    private final double z0;

    private DeckNav(ShipType type, float[] nx, float[] ny, float[] nz, int[][] links, boolean[] firm, Map<Long, int[]> columns, double x0,
                    double z0) {
        this.type = type;
        this.firm = firm;
        this.nx = nx;
        this.ny = ny;
        this.nz = nz;
        this.links = links;
        this.columns = columns;
        this.x0 = x0;
        this.z0 = z0;
        this.walk = walks(links);
        int most = 0;
        for (int w : this.walk) {
            most = Math.max(most, w + 1);
        }
        this.walkSize = new int[most];
        for (int w : this.walk) {
            this.walkSize[w]++;
        }
    }

    /**
     * 5.9.2: her walks (Tarjan's strongly connected components, without recursion: her graph is tens of thousands of nodes deep): a
     * label a node, shared by the nodes each walked to from the other.
     */
    static int[] walks(int[][] links) {
        int n = links.length;
        int[] index = new int[n];
        int[] low = new int[n];
        int[] label = new int[n];
        Arrays.fill(index, -1);
        Arrays.fill(label, -1);
        boolean[] stacked = new boolean[n];
        int[] stack = new int[n];
        int sp = 0;
        int[] callNode = new int[n];
        int[] callLink = new int[n];
        int cp = 0;
        int counter = 0;
        int labels = 0;
        for (int s = 0; s < n; s++) {
            if (index[s] >= 0) {
                continue;
            }
            index[s] = counter;
            low[s] = counter++;
            stack[sp++] = s;
            stacked[s] = true;
            callNode[cp] = s;
            callLink[cp++] = 0;
            while (cp > 0) {
                int v = callNode[cp - 1];
                if (callLink[cp - 1] < links[v].length) {
                    int w = links[v][callLink[cp - 1]++];
                    if (index[w] < 0) {
                        index[w] = counter;
                        low[w] = counter++;
                        stack[sp++] = w;
                        stacked[w] = true;
                        callNode[cp] = w;
                        callLink[cp++] = 0;
                    } else if (stacked[w]) {
                        low[v] = Math.min(low[v], index[w]);
                    }
                    continue;
                }
                if (low[v] == index[v]) {
                    int w;
                    do {
                        w = stack[--sp];
                        stacked[w] = false;
                        label[w] = labels;
                    } while (w != v);
                    labels++;
                }
                cp--;
                if (cp > 0) {
                    int u = callNode[cp - 1];
                    low[u] = Math.min(low[u], low[v]);
                }
            }
        }
        return label;
    }

    /** 5.9.2: a node's walk ({@link #walks}), and how many nodes it has. */
    public int walk(int node) {
        return this.walk[node];
    }

    public int walkSize(int node) {
        return this.walkSize[this.walk[node]];
    }

    public int size() {
        return this.nx.length;
    }

    public int[] links(int node) {
        return this.links[node];
    }

    // ------------------------------------------------------------------------------------------------------------- the graph

    private static final Map<String, DeckNav> BUILT = new HashMap<>();
    private static final java.util.Set<String> BUILDING = new java.util.HashSet<>();

    /** Her type's graph, or null while it is being built (it is built once, apart from the game's ticks, on first need). */
    public static DeckNav of(ShipType type) {
        // 5.0.4: a fitted ship's paths are her own (her installed berths, chests and guns stand on her decks)
        String key = type.key; // 5.1.5: and her furniture
        synchronized (BUILT) {
            if (BUILT.size() > 64 && !BUILT.containsKey(key)) {
                BUILT.clear(); // (a ship's furniture makes many: the ones in use are built again)
            }
        }
        synchronized (BUILT) {
            DeckNav nav = BUILT.get(key);
            if (nav != null || BUILDING.contains(key)) {
                return nav;
            }
            BUILDING.add(key);
        }
        Thread worker = new Thread(() -> {
            DeckNav built = build(type);
            synchronized (BUILT) {
                BUILT.put(key, built);
                BUILDING.remove(key);
            }
        }, "HexPiece deck paths " + key);
        worker.setDaemon(true);
        worker.start();
        return null;
    }

    static long key(int ix, int iz) {
        return ((long) ix << 32) ^ (iz & 0xffffffffL);
    }

    /** Builds a type's graph (a second or so; pure): through her doors, which whoever walks there opens (ShipType.ajar). */
    public static DeckNav build(ShipType type) {
        ShipType t = type.ajar();
        DeckSolver solver = new DeckSolver();
        int[] cand = new int[1024];
        boolean[] seen = new boolean[Math.max(4096, t.solids.length)];
        double x0 = Math.floor(t.minX / CELL) * CELL;
        double z0 = Math.floor(t.minZ / CELL) * CELL;
        int sx = (int) Math.ceil((t.maxX - x0) / CELL) + 1;
        int sz = (int) Math.ceil((t.maxZ - z0) / CELL) + 1;
        List<float[]> nodes = new ArrayList<>();
        Map<Long, List<Integer>> byColumn = new HashMap<>();
        for (int ix = 0; ix < sx; ix++) {
            for (int iz = 0; iz < sz; iz++) {
                double x = x0 + ix * CELL;
                double z = z0 + iz * CELL;
                // what holds the mob's whole footprint there, as the game's collision does (an open stair's gap is straddled)
                int n = t.near(x - CLEAR, z - CLEAR, x + CLEAR, z + CLEAR, cand, seen);
                List<Double> tops = new ArrayList<>();
                List<Double> railTops = new ArrayList<>();
                for (int k = 0; k < n; k++) {
                    Prism p = t.solids[cand[k]];
                    seen[cand[k]] = false;
                    if (p.overlap(x, z, W) > 1e-7) {
                        (p.rail ? railTops : tops).add(p.maxY);
                    }
                    // (held by what is under the mob's own footprint; kept clear by the wider one)
                }
                // 5.0.1: her rails are no one's walk (never stepped onto, Prism.rail): no mob strolls along them, nor is led over her
                // side by them; what stands on a rail's top alone is no node
                for (double top : railTops) {
                    if (!tops.contains(top)) {
                        tops.add(top);
                    }
                }
                tops.sort(null);
                double last = Double.NEGATIVE_INFINITY;
                for (double top : tops) {
                    if (top - last < 0.05) {
                        continue;
                    }
                    last = top;
                    // no room to stand: the mob's own box in something, or the margin's in a wall (5.0.1: not the next tread of an open
                    // stair, stepped onto; the margin in its riser left the Breakwater's bridge stair without nodes)
                    if (solver.penetration(t, x, top + 0.001, z, W, H) > DeckSolver.TOUCH
                        || solver.penetrationAbove(t, x, top + 0.001, z, CLEAR, H, top + STEP) > DeckSolver.TOUCH) {
                        continue; // no room to stand
                    }
                    if (Math.abs(solver.floorUnder(t, x, top + 0.001, z, W, 0.01) - top) > 1e-6) {
                        continue; // something higher holds it here: that top is its floor
                    }
                    if (railTops.contains(top) && !heldBy(t, cand, n, x, z, top)) {
                        continue; // only her rail holds it there
                    }
                    byColumn.computeIfAbsent(key(ix, iz), k -> new ArrayList<>()).add(nodes.size());
                    nodes.add(new float[] {(float) x, (float) top, (float) z});
                }
            }
        }
        int count = nodes.size();
        float[] nx = new float[count];
        float[] ny = new float[count];
        float[] nz = new float[count];
        for (int i = 0; i < count; i++) {
            nx[i] = nodes.get(i)[0];
            ny[i] = nodes.get(i)[1];
            nz[i] = nodes.get(i)[2];
        }
        Map<Long, int[]> columns = new HashMap<>();
        for (Map.Entry<Long, List<Integer>> e : byColumn.entrySet()) {
            columns.put(e.getKey(), e.getValue().stream().mapToInt(Integer::intValue).toArray());
        }
        // links: the orthogonal ones walked first, then the diagonals whose two sides are both walked (no corner cut)
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
        List<List<Integer>> out = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            out.add(new ArrayList<>());
        }
        DeckSolver.Result r = new DeckSolver.Result();
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < count; i++) {
                int ix = (int) Math.round((nx[i] - x0) / CELL);
                int iz = (int) Math.round((nz[i] - z0) / CELL);
                for (int d = pass == 0 ? 0 : 4; d < (pass == 0 ? 4 : 8); d++) {
                    int[] there = columns.get(key(ix + dirs[d][0], iz + dirs[d][1]));
                    if (there == null) {
                        continue;
                    }
                    for (int j : there) {
                        double rise = ny[j] - ny[i];
                        if (rise > STEP + 1e-6 || rise < -DROP - 1e-6) {
                            continue;
                        }
                        if (d >= 4 && !(sideLinked(out, columns, i, ix + dirs[d][0], iz, ny) && sideLinked(out, columns, i, ix, iz + dirs[d][1], ny))) {
                            continue;
                        }
                        if (walks(solver, r, t, nx[i], ny[i], nz[i], nx[j], ny[j], nz[j])) {
                            out.get(i).add(j);
                        }
                    }
                }
            }
        }
        int[][] links = new int[count][];
        for (int i = 0; i < count; i++) {
            links[i] = out.get(i).stream().mapToInt(Integer::intValue).toArray();
        }
        boolean[] firm = new boolean[count];
        for (int i = 0; i < count; i++) {
            firm[i] = Math.abs(solver.floorUnder(t, nx[i], ny[i] + 0.001, nz[i], FIRM, 0.01) - ny[i]) < 1e-5;
        }
        return new DeckNav(t, nx, ny, nz, links, firm, columns, x0, z0);
    }

    /** Whether a solid other than a rail, its top at {@code top}, is under a mob's footprint at (x, z). */
    private static boolean heldBy(ShipType t, int[] cand, int n, double x, double z, double top) {
        for (int k = 0; k < n; k++) {
            Prism p = t.solids[cand[k]];
            if (!p.rail && Math.abs(p.maxY - top) <= 1e-9 && p.overlap(x, z, W) > 1e-7) {
                return true;
            }
        }
        return false;
    }

    /** Whether node i links to a node in column (cx, cz) within a step of its height (a diagonal's side). */
    private static boolean sideLinked(List<List<Integer>> out, Map<Long, int[]> columns, int i, int cx, int cz, float[] ny) {
        int[] there = columns.get(key(cx, cz));
        if (there == null) {
            return false;
        }
        for (int j : there) {
            if (out.get(i).contains(j)) {
                return true;
            }
        }
        return false;
    }

    /** Whether her solver walks a mob from (ax, ay, az) to (bx, by, bz): across in small steps (stepping up as Minecraft does), then down. */
    static boolean walks(DeckSolver solver, DeckSolver.Result r, ShipType t, double ax, double ay, double az, double bx, double by,
                         double bz) {
        double x = ax;
        double y = ay + 0.001;
        double z = az;
        int steps = 6;
        double dx = (bx - ax) / steps;
        double dz = (bz - az) / steps;
        for (int s = 0; s < steps; s++) {
            solver.move(t, x, y, z, W, H, dx, -0.08, dz, true, STEP, r); // the mob's own box (its nodes keep the margin from walls)
            x += r.dx;
            y += r.dy;
            z += r.dz;
        }
        for (int s = 0; s < 8; s++) {
            solver.move(t, x, y, z, W, H, 0.0, -0.4, 0.0, false, 0.0, r);
            y += r.dy;
            if (r.landed) {
                break;
            }
        }
        return Math.abs(x - bx) < 0.02 && Math.abs(z - bz) < 0.02 && Math.abs(y - by) < 0.02;
    }

    // ------------------------------------------------------------------------------------------------------------- finding

    /** The node nearest a point (her frame, feet) within {@code reach} across and a step and a half up or down, -1 none. */
    public int nearest(double x, double y, double z, double reach) {
        int r = (int) Math.ceil(reach / CELL);
        int cx = (int) Math.round((x - this.x0) / CELL);
        int cz = (int) Math.round((z - this.z0) / CELL);
        int best = -1;
        double bestD = Double.MAX_VALUE;
        for (int ix = cx - r; ix <= cx + r; ix++) {
            for (int iz = cz - r; iz <= cz + r; iz++) {
                int[] there = this.columns.get(key(ix, iz));
                if (there == null) {
                    continue;
                }
                for (int j : there) {
                    double dy = this.ny[j] - y;
                    if (dy > 1.0 || dy < -1.6) {
                        continue;
                    }
                    double d = (this.nx[j] - x) * (this.nx[j] - x) + (this.nz[j] - z) * (this.nz[j] - z) + dy * dy * 4.0;
                    if (d < bestD && (this.nx[j] - x) * (this.nx[j] - x) + (this.nz[j] - z) * (this.nz[j] - z) <= reach * reach) {
                        bestD = d;
                        best = j;
                    }
                }
            }
        }
        return best;
    }

    /** How far from her helm the floor one is set on by it may be (blocks). */
    static final double HELM_REACH = 4.0;

    /** Where one is set on {@code type}'s deck by her helm (her frame): the floor nearest her helm, her helmsman's own footing. */
    public double[] byHelm(ShipType type) {
        ShipType.Point helm = type.points.get("helm_control");
        // the helm's point lies on the floor itself (looked for a block lower, a small hull's quarterdeck was missed for the deck below)
        int node = helm == null ? this.nearest(0.0, type.deckY, 0.0, HELM_REACH) : this.nearest(helm.x(), helm.y(), helm.z(), HELM_REACH);
        return node < 0 ? atHelm(type) : new double[] {this.nx[node], this.ny[node] + 0.001, this.nz[node]};
    }

    /** {@link #byHelm} while her walking graph is still being built: just aft of her helm. */
    public static double[] atHelm(ShipType type) {
        ShipType.Point helm = type.points.get("helm_control");
        return helm == null ? new double[] {0.0, type.deckY + 0.05, 0.0} : new double[] {helm.x(), helm.y() + 0.05, helm.z() + 1.0};
    }

    /** 5.9.2: a walk of hers this small is a perch (a gun's carriage, a ledge) one gets down from: {@link #toward} looks past it. */
    static final int PERCH = 64;

    /**
     * 5.9.2: the firm node of the walk a mob at {@code from} is on ({@link #walks}: one it walks to and back from) that comes nearest a
     * point off her decks (her frame, feet: a foe on another ship's deck, on a quay, in the sea): the least of the reach across squared
     * and, four times over, the height between squared. A mob on a perch ({@link #PERCH}) looks over every firm node it walks to, down
     * from it too. -1 if {@code from} is none or nothing firm is found.
     */
    public int toward(int from, double x, double y, double z) {
        return this.toward(from, x, y, z, FREE);
    }

    private static final java.util.function.IntPredicate FREE = i -> true;

    /** {@link #toward(int, double, double, double)}, of the nodes {@code free} leaves (those nobody else stands by: fleet/Rail). */
    public int toward(int from, double x, double y, double z, java.util.function.IntPredicate free) {
        if (from < 0) {
            return -1;
        }
        int n = this.nx.length;
        int best = -1;
        double bestD = Double.MAX_VALUE;
        if (this.walkSize(from) >= PERCH) {
            int own = this.walk[from];
            for (int i = 0; i < n; i++) {
                if (this.walk[i] == own && this.firm[i]) {
                    double d = sq(this.nx[i] - x) + sq(this.nz[i] - z) + 4.0 * sq(this.ny[i] - y);
                    if (d < bestD && free.test(i)) {
                        bestD = d;
                        best = i;
                    }
                }
            }
            return best;
        }
        boolean[] seen = new boolean[n];
        int[] queue = new int[n];
        int head = 0;
        int tail = 0;
        queue[tail++] = from;
        seen[from] = true;
        while (head < tail) {
            int i = queue[head++];
            if (this.firm[i]) {
                double d = sq(this.nx[i] - x) + sq(this.nz[i] - z) + 4.0 * sq(this.ny[i] - y);
                if (d < bestD && free.test(i)) {
                    bestD = d;
                    best = i;
                }
            }
            for (int j : this.links[i]) {
                if (!seen[j]) {
                    seen[j] = true;
                    queue[tail++] = j;
                }
            }
        }
        return best;
    }

    /**
     * The node nearest a point (her frame, feet) within {@code reach} across and a step and a half up or down that one at {@code from} can
     * walk to, -1 none. {@link #nearest} may be the top of a mattress or a table, which no walk leads up onto.
     */
    public int by(int from, double x, double y, double z, double reach) {
        if (from < 0) {
            return -1;
        }
        boolean[] seen = new boolean[this.nx.length];
        int[] queue = new int[this.nx.length];
        int head = 0;
        int tail = 0;
        queue[tail++] = from;
        seen[from] = true;
        int best = -1;
        double bestD = Double.MAX_VALUE;
        while (head < tail) {
            int i = queue[head++];
            double dy = this.ny[i] - y;
            double across = sq(this.nx[i] - x) + sq(this.nz[i] - z);
            if (dy <= 1.0 && dy >= -1.6 && across <= reach * reach && across + dy * dy * 4.0 < bestD) {
                bestD = across + dy * dy * 4.0;
                best = i;
            }
            for (int j : this.links[i]) {
                if (!seen[j]) {
                    seen[j] = true;
                    queue[tail++] = j;
                }
            }
        }
        return best;
    }

    /** 5.9.2: how far across from someone a body set down beside them on her decks stands (blocks), and how far it may stand. */
    public static final double BESIDE_NEAR = 1.5;
    public static final double BESIDE_FAR = 3.5;
    /**
     * 5.9.2: how long a walk from someone {@link #beside} takes for one beside them, by her paths' own reckoning (blocks, an edge node's
     * {@link #EDGE_COST} times over): at most this many times the way across, and this much more. A spot round a wall from them, or
     * round a hatch only over its edge, is not beside them.
     */
    public static final double BESIDE_WINDING = 1.5;
    public static final double BESIDE_SLACK = 1.0;
    /** 5.9.2: how many of the spots found {@link #beside} tries for a walk back to them. */
    static final int BESIDE_TRIES = 6;

    /**
     * 5.9.2: where a body is set down beside someone standing on her decks (her frame, feet; a pet brought aboard to its owner): a firm
     * node on their level ({@link #STEP} up or down), {@link #BESIDE_NEAR} to {@link #BESIDE_FAR} across from them, with a short walk
     * there from their own node as her paths reckon it ({@link #BESIDE_WINDING}, {@link #BESIDE_SLACK}) and a walk back to it, one of
     * those at random; their own node if there is no such spot; -1 if they stand on no node of hers.
     */
    public int beside(double x, double y, double z, java.util.Random random) {
        int at = this.nearest(x, y, z, 1.5);
        if (at < 0) {
            return -1;
        }
        double most = BESIDE_FAR * BESIDE_WINDING + BESIDE_SLACK;
        Map<Integer, Double> cost = new HashMap<>();
        PriorityQueue<double[]> open = new PriorityQueue<>((p, q) -> Double.compare(p[0], q[0]));
        cost.put(at, 0.0);
        open.add(new double[] {0.0, at});
        List<Integer> spots = new ArrayList<>();
        java.util.Set<Integer> done = new java.util.HashSet<>();
        while (!open.isEmpty()) {
            double[] top = open.poll();
            int i = (int) top[1];
            if (!done.add(i)) {
                continue;
            }
            double across = Math.sqrt(sq(this.nx[i] - x) + sq(this.nz[i] - z));
            if (this.firm[i] && Math.abs(this.ny[i] - this.ny[at]) <= STEP && across >= BESIDE_NEAR && across <= BESIDE_FAR
                && top[0] <= across * BESIDE_WINDING + BESIDE_SLACK) {
                spots.add(i);
            }
            for (int j : this.links[i]) {
                double c = top[0] + Math.sqrt(sq(this.nx[j] - this.nx[i]) + sq(this.ny[j] - this.ny[i]) + sq(this.nz[j] - this.nz[i]))
                    * (this.firm[j] ? 1.0 : EDGE_COST);
                if (c <= most && c < cost.getOrDefault(j, Double.MAX_VALUE)) {
                    cost.put(j, c);
                    open.add(new double[] {c, j});
                }
            }
        }
        for (int t = 0; t < BESIDE_TRIES && !spots.isEmpty(); t++) {
            int spot = spots.remove(random.nextInt(spots.size()));
            if (this.path(spot, at) != null) {
                return spot;
            }
        }
        return at;
    }

    /**
     * The shortest walk from {@code from} down into her hold and up again, as it is walked up: its first node lies at {@code y} or lower,
     * {@code in} blocks and more from where the walk first came down to that height; null where no such walk leads below.
     */
    public int[] below(int from, double y, double in) {
        if (from < 0) {
            return null;
        }
        double[] walked = new double[this.nx.length];
        Arrays.fill(walked, Double.MAX_VALUE);
        java.util.PriorityQueue<double[]> open = new java.util.PriorityQueue<>((a, b) -> Double.compare(a[0], b[0]));
        walked[from] = 0.0;
        open.add(new double[] {0.0, from});
        int foot = -1;
        while (!open.isEmpty()) {
            double[] next = open.poll();
            int i = (int) next[1];
            if (next[0] > walked[i]) {
                continue;
            }
            if (this.firm[i] && this.ny[i] <= y) {
                foot = foot < 0 ? i : foot;
                if (sq(this.nx[i] - this.nx[foot]) + sq(this.nz[i] - this.nz[foot]) >= in * in && this.walk[i] >= this.walk[from]) {
                    return this.path(i, from);
                }
            }
            for (int j : this.links[i]) {
                double way = next[0] + this.h(i, j) * (this.firm[j] ? 1.0 : EDGE_COST);
                if (way < walked[j]) {
                    walked[j] = way;
                    open.add(new double[] {way, j});
                }
            }
        }
        return null;
    }

    /** The nodes of the shortest walk from one node to another (both included), or null if there is none. */
    public int[] path(int from, int to) {
        if (from < 0 || to < 0) {
            return null;
        }
        if (from == to) {
            return new int[] {from};
        }
        if (this.walk[from] < this.walk[to]) {
            return null; // (walks are numbered from the far end: no link leads to a higher number, so no way there)
        }
        return SEARCHES.get().path(this, from, to);
    }

    private static final ThreadLocal<Search> SEARCHES = ThreadLocal.withInitial(Search::new);

    /** One thread's search over any ship's graph: its lists are kept from path to path and hold only what this one's mark is on. */
    private static final class Search {
        private int[] marked = new int[0];
        private int mark;
        private boolean[] closed;
        private double[] walked;
        private double[] left;
        private int[] came;
        /** The open nodes, a heap by their reckoned length (a node may be in it more than once), those of the same length as put in. */
        private double[] keys = new double[256];
        private int[] nodes = new int[256];
        private int size;

        int[] path(DeckNav nav, int from, int to) {
            int n = nav.nx.length;
            if (this.marked.length < n) {
                this.marked = new int[n];
                this.closed = new boolean[n];
                this.walked = new double[n];
                this.left = new double[n];
                this.came = new int[n];
                this.mark = 0;
            }
            if (++this.mark <= 0) {
                Arrays.fill(this.marked, 0);
                this.mark = 1;
            }
            this.size = 0;
            this.meet(nav, from, to);
            this.walked[from] = 0.0;
            this.put(this.left[from], from);
            int opened = 0;
            while (this.size > 0 && opened < SEARCH) {
                int i = this.take();
                if (this.closed[i]) {
                    continue;
                }
                if (i == to) {
                    return this.back(from, to);
                }
                this.closed[i] = true;
                opened++;
                for (int j : nav.links[i]) {
                    if (this.marked[j] != this.mark) {
                        this.meet(nav, j, to);
                    } else if (this.closed[j]) {
                        continue;
                    }
                    double step = Math.sqrt(sq(nav.nx[j] - nav.nx[i]) + sq(nav.ny[j] - nav.ny[i]) + sq(nav.nz[j] - nav.nz[i]))
                        * (nav.firm[j] ? 1.0 : EDGE_COST);
                    double way = this.walked[i] + step;
                    if (way < this.walked[j]) {
                        this.walked[j] = way;
                        this.came[j] = i;
                        this.put(way + this.left[j], j);
                    }
                }
            }
            return null;
        }

        private void meet(DeckNav nav, int node, int to) {
            this.marked[node] = this.mark;
            this.closed[node] = false;
            this.walked[node] = Double.MAX_VALUE;
            this.came[node] = -1;
            this.left[node] = nav.h(node, to);
        }

        private int[] back(int from, int to) {
            int n = 1;
            for (int k = to; k != from; k = this.came[k]) {
                n++;
            }
            int[] path = new int[n];
            for (int k = to; n > 0; k = this.came[k]) {
                path[--n] = k;
            }
            return path;
        }

        private void put(double key, int node) {
            if (this.size == this.keys.length) {
                this.keys = Arrays.copyOf(this.keys, this.size * 2);
                this.nodes = Arrays.copyOf(this.nodes, this.size * 2);
            }
            int k = this.size++;
            while (k > 0) {
                int up = (k - 1) >>> 1;
                if (key >= this.keys[up]) {
                    break;
                }
                this.keys[k] = this.keys[up];
                this.nodes[k] = this.nodes[up];
                k = up;
            }
            this.keys[k] = key;
            this.nodes[k] = node;
        }

        private int take() {
            int first = this.nodes[0];
            int n = --this.size;
            double key = this.keys[n];
            int node = this.nodes[n];
            int k = 0;
            int half = n >>> 1;
            while (k < half) {
                int child = 2 * k + 1;
                if (child + 1 < n && this.keys[child] > this.keys[child + 1]) {
                    child++;
                }
                if (key <= this.keys[child]) {
                    break;
                }
                this.keys[k] = this.keys[child];
                this.nodes[k] = this.nodes[child];
                k = child;
            }
            this.keys[k] = key;
            this.nodes[k] = node;
            return first;
        }
    }

    private double h(int a, int b) {
        return Math.sqrt(sq(this.nx[a] - this.nx[b]) + sq(this.ny[a] - this.ny[b]) + sq(this.nz[a] - this.nz[b]));
    }

    private static double sq(double v) {
        return v * v;
    }

    /** How close (blocks across) a mob comes to a path node before it heads for the next, and how far ahead it aims. */
    public static final double REACHED = 0.35;
    /** A node is reached standing at its height (blocks, up or down): not walking past below a stair's tread. */
    public static final double LEVEL = 0.2;
    public static final int AHEAD = 2;

    /**
     * Following a path: the index of the node the mob (feet at x, y, z, her frame) is to come to next (from {@code index} on: a node within
     * {@link #REACHED} across and at its height ({@link #LEVEL}) is passed, and every one before it).
     */
    public int follow(int[] path, int index, double x, double y, double z) {
        int last = path.length - 1;
        boolean moved = true;
        while (moved && index < last) {
            moved = false;
            // the furthest of the next few it stands at (aiming ahead, it may pass by one without coming close to it)
            for (int k = Math.min(last - 1, index + AHEAD + 2); k >= index; k--) {
                int node = path[k];
                double dx = this.nx[node] - x;
                double dz = this.nz[node] - z;
                if (dx * dx + dz * dz <= REACHED * REACHED && Math.abs(this.ny[node] - y) <= LEVEL) {
                    index = k + 1;
                    moved = true;
                    break;
                }
            }
        }
        return index;
    }

    /**
     * The node a mob following a path heads for from {@code index} (its feet at x, y, z, her frame): a little ahead along it
     * ({@link #AHEAD} nodes) on the level where the straight way there is floored all along, the very next where the path steps up or
     * down (one tread at a time) or the way ahead would cut a corner over a hole (5.0.1: a path along a hatch's edge, cut short, walked a
     * mob off it into her hold), its end at most.
     */
    public int aim(int[] path, int index, double x, double y, double z) {
        if (Math.abs(this.ny[path[index]] - y) > LEVEL) {
            return path[index]; // the tread (or the floor below) it is to come to next, first
        }
        int last = path.length - 1;
        int next = Math.min(last, index + 1);
        int ahead = Math.min(last, index + AHEAD);
        for (int k = index; k < ahead; k++) {
            if (Math.abs(this.ny[path[k + 1]] - this.ny[path[k]]) > LEVEL) {
                return path[next];
            }
        }
        for (int k = ahead; k > next; k--) {
            if (this.floored(x, z, this.nx[path[k]], this.nz[path[k]], y)) {
                return path[k];
            }
        }
        return path[next];
    }

    /** Spacing (blocks) of the samples of a straight way across her floor. */
    static final double SAMPLE = 0.1;

    private final DeckSolver probe = new DeckSolver();

    /**
     * Whether a mob's footprint is on her floor (within a step of its feet at y) all along the straight way from (ax, az) to (bx, bz), and
     * its body has room there: 5.1.6 (the cabin collection's room partitions: the floor runs on under a wall, so a way floored all
     * along cut a doorway's corner through its frame and held a mob against it) nothing of hers but a step rises into it on the way.
     */
    boolean floored(double ax, double az, double bx, double bz, double y) {
        double length = Math.hypot(bx - ax, bz - az);
        int samples = Math.max(1, (int) Math.ceil(length / SAMPLE));
        for (int s = 1; s <= samples; s++) {
            double f = (double) s / samples;
            double px = ax + (bx - ax) * f;
            double pz = az + (bz - az) * f;
            double floor = this.probe.floorUnder(this.type, px, y + LEVEL, pz, W, 2.0 * LEVEL);
            if (Double.isNaN(floor) || this.probe.penetrationAbove(this.type, px, floor, pz, W, H, floor + LEVEL) > ROOM) {
                return false;
            }
        }
        return true;
    }

    /** How far a wall may reach into a mob's footprint on a straight way (blocks): a graze, never a frame it would stop against. */
    static final double ROOM = 0.005;

    /** A node a short walk from {@code from} (at most {@code most} links, at random), for an idle mob's stroll; -1 if none. */
    public int stroll(int from, int most, java.util.Random random) {
        if (from < 0 || this.links[from].length == 0) {
            return -1;
        }
        int at = from;
        int length = 3 + random.nextInt(Math.max(1, most - 2));
        for (int s = 0; s < length; s++) {
            int[] l = this.links[at];
            if (l.length == 0) {
                break;
            }
            at = l[random.nextInt(l.length)];
        }
        at = this.inboard(at);
        return at == from ? -1 : at;
    }

    /** How many places {@link #anywhere} thinks of, and the way it wants between where one is and where one goes (blocks). */
    static final int THOUGHTS = 3;
    static final double AWAY = 4.0;

    /**
     * Somewhere else aboard her for one at {@code from}, wherever its walk leads: the farthest of a few clear spots at random, so that who
     * goes about her sees the whole of her, her cabins and hold too; -1 if there is nowhere.
     */
    public int anywhere(int from, java.util.Random random) {
        if (from < 0) {
            return -1;
        }
        int best = -1;
        double bestD = 1.0;
        for (int t = 0, found = 0; t < 60 && found < THOUGHTS; t++) {
            int node = random.nextInt(this.nx.length);
            if (this.walk[node] != this.walk[from] || !this.firm[node]) {
                continue;
            }
            node = this.inboard(node);
            if (!this.open(node)) {
                continue;
            }
            double d = sq(this.nx[node] - this.nx[from]) + sq(this.nz[node] - this.nz[from]) + 4.0 * sq(this.ny[node] - this.ny[from]);
            found += d >= AWAY * AWAY ? 1 : 0; // (a spot nearer by is taken only where there is none farther off: a small boat)
            if (d > bestD) {
                bestD = d;
                best = node;
            }
        }
        return best;
    }

    /** Whether there is floor on {@code node}'s own level {@code away} blocks from it towards (dx, dz) (a unit vector, her frame). */
    public boolean ahead(int node, double dx, double dz, double away) {
        int there = this.nearest(this.nx[node] + dx * away, this.ny[node], this.nz[node] + dz * away, CELL);
        return there >= 0 && Math.abs(this.ny[there] - this.ny[node]) < 0.05;
    }

    /** How far {@link #inboard} looks for a clear spot (links). */
    static final int CLEAR_LINKS = 4;

    /** Whether {@code node} is clear of everything: firm floor to walk to on every side of it. */
    boolean open(int node) {
        if (!this.firm[node] || this.links[node].length < 8) {
            return false;
        }
        for (int j : this.links[node]) {
            if (!this.firm[j] || Math.abs(this.ny[j] - this.ny[node]) > 0.05) {
                return false;
            }
        }
        return true;
    }

    /**
     * Where one stands who means to stay about {@code node}: the clear spot ({@link #open}) nearest it on its own floor, so that nobody
     * waits pressed against a rail, a wall or a hatch's edge; {@code node} itself where there is none (a narrow stair, a small boat).
     */
    public int inboard(int node) {
        if (node < 0 || this.open(node)) {
            return node;
        }
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        seen.add(node);
        List<Integer> ring = List.of(node);
        for (int s = 0; s < CLEAR_LINKS; s++) {
            List<Integer> next = new ArrayList<>();
            int best = -1;
            double bestD = Double.MAX_VALUE;
            for (int i : ring) {
                for (int j : this.links[i]) {
                    if (Math.abs(this.ny[j] - this.ny[node]) > 0.05 || !seen.add(j)) {
                        continue;
                    }
                    next.add(j);
                    double d = sq(this.nx[j] - this.nx[node]) + sq(this.nz[j] - this.nz[node]);
                    if (d < bestD && this.walk[j] == this.walk[node] && this.open(j)) {
                        bestD = d;
                        best = j;
                    }
                }
            }
            if (best >= 0) {
                return best;
            }
            ring = next;
        }
        return node;
    }
}
