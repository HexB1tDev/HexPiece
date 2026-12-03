package com.hexhaki.piece;

import com.hexhaki.piece.ship.CannonAim;
import com.hexhaki.piece.ship.RiderLegs;
import com.hexhaki.piece.ship.ShipBlocks;
import com.hexhaki.piece.ship.ShipDry;
import com.hexhaki.piece.ship.ShipGrid;
import com.hexhaki.piece.ship.ShipPhysics;
import com.hexhaki.piece.ship.ShipRider;
import com.hexhaki.piece.ship.Wind;

/**
 * 4.3.8 (the owner: "buildable ships like theirs, but smoother, and only boats"): the ships' core (ship/ShipGrid, ShipPhysics,
 * ShipRider) without Minecraft: the hull keeps the sea out where it should, a boat floats at its draft and rights itself, lists when
 * loaded to one side, makes way to its top speed in a straight line, turns the way the rudder says, runs aground and stops, never goes
 * into land, a hull too heavy sinks to the seabed and rests on it; nothing ever jumps (no step moves it further than its speed allows);
 * and walking aboard is vanilla's walking on its blocks.
 */
public final class ShipTests {
    static final int AIR = 0;
    static final int PLANKS = 1;
    static final int SLAB = 2;
    static final int STONE = 3;
    static final int IRON = 4;

    /** The palette: air, oak planks (0.5 of water), a bottom slab, stone (2.5), iron (7.8). */
    static final int[] BLOCK = {0, 1, 2, 3, 4};
    static final float[] MASS = {0.0F, 0.5F, 0.25F, 2.5F, 7.8F};
    static final float[] FULL = {0, 0, 0, 1, 1, 1};
    static final float[][] BOXES = {null, FULL, {0, 0, 0, 1, 0.5F, 1}, FULL, FULL};
    static final boolean[] TIGHT = {false, true, false, true, true};

    /** An open boat of planks: a floor w by l, sides h high round it. */
    static ShipGrid openBoat(int w, int l, int h, int material) {
        int[] cells = new int[w * (h + 1) * l];
        for (int y = 0; y <= h; y++) {
            for (int z = 0; z < l; z++) {
                for (int x = 0; x < w; x++) {
                    boolean edge = x == 0 || z == 0 || x == w - 1 || z == l - 1;
                    if (y == 0 || edge) {
                        cells[x + w * (z + l * y)] = material;
                    }
                }
            }
        }
        return new ShipGrid(w, h + 1, l, cells, BLOCK, MASS, BOXES, TIGHT);
    }

    /** The sea: water to height 63 everywhere over a seabed at 40 (solid at y < 40); land where {@code wall} says. */
    static ShipPhysics.World sea(java.util.function.IntBinaryOperator wall) {
        return new ShipPhysics.World() {
            @Override
            public double water(double x, double y, double z) {
                int ix = (int) Math.floor(x);
                int iz = (int) Math.floor(z);
                return wall.applyAsInt(ix, iz) != 0 ? Double.NaN : 63.0;
            }

            @Override
            public boolean solid(int x, int y, int z) {
                return y < 40 || wall.applyAsInt(x, z) != 0 && y < 70;
            }
        };
    }

    public static void main(String[] args) {
        plans();
        upright();
        crewSpots();
        footing();
        hidden();
        duels();
        anchoring();
        steers();
        frames();
        flood();
        floats();
        rights();
        lists();
        way();
        turns();
        aground();
        sinks();
        rider();
        ray();
        legs();
        dry();
        regrid();
        meet();
        sails();
        cannons();
        ramming();
        faces();
        structures();
        sizes();
        Check.done("ShipTests");
    }

    /**
     * 4.9.1 (the owner: "I want ships to vary in size, 1 of them in specific should be massive 1 for pirates and 1 for Marines, both of
     * these special ships have to be really really really big"; "the ships should blow up in different spots, and the final one should
     * be massive in the middle (takes about 10 seconds"): four sizes each side, every one a whole ship (one helm aft, guns out over her
     * sides, a keel and a deck all along her, room on her deck for her crew); the flagships far the biggest and one a side at a time;
     * the bursts quicker and quicker within the ten seconds.
     */
    static void sizes() {
        int brig = com.hexhaki.piece.ship.ShipPlans.pirate().blocks();
        for (com.hexhaki.piece.ship.ShipPlans.Size size : com.hexhaki.piece.ship.ShipPlans.Size.values()) {
            for (boolean pirate : new boolean[] {true, false}) {
                com.hexhaki.piece.ship.ShipPlans.Plan p = com.hexhaki.piece.ship.ShipPlans.of(pirate, size);
                String what = (pirate ? "pirate " : "marine ") + size;
                int helm = 0;
                int guns = 0;
                for (int i = 0; i < p.cells().length; i++) {
                    String id = p.cells()[i] == 0 ? "" : p.palette()[p.cells()[i]];
                    helm += id.startsWith("hexhaki:ship_helm") ? 1 : 0;
                    if (id.startsWith("hexhaki:ship_cannon")) {
                        guns++;
                        int z = (i / p.sx()) % p.sz();
                        Check.that(id.endsWith("[facing=south]") == z > p.sz() / 2, what + ": a gun at z " + z + " points out over her side");
                    }
                }
                Check.that(helm == 1 && p.palette()[p.cells()[p.helm()]].endsWith("[facing=west]"), what + ": one helm, its wheel aft");
                Check.that(guns >= 2, what + ": guns (" + guns + ")");
                int mid = p.sz() / 2;
                for (int x = 1; x < p.length() - 1; x++) {
                    Check.that(p.at(x, 0, mid) != 0 && p.at(x, p.deck(), mid) != 0, what + ": a keel and a deck all along her (x " + x + ")");
                }
                int[] crew = com.hexhaki.piece.ship.NpcShips.crewCount(size);
                Check.that(com.hexhaki.piece.ship.ShipPlans.crewSpots(p, crew[1]).length == crew[1], what + ": room on her deck for all her crew");
                Check.that(p.sx() * p.sy() * p.sz() <= com.hexhaki.piece.ship.ShipBlocks.MOST_CELLS, what + ": her box within a ship's");
                if (size == com.hexhaki.piece.ship.ShipPlans.Size.FLAGSHIP) {
                    Check.that(p.length() >= 80 && p.blocks() >= 10 * brig, what + ": really big (" + p.length() + " long, " + p.blocks() + " blocks)");
                    Check.that(guns >= 40, what + ": a battery of guns (" + guns + ")");
                }
            }
        }
        // the sizes by the odds; a flagship only while her side has none at sea
        int[] seen = new int[4];
        for (int i = 0; i < 1000; i++) {
            seen[com.hexhaki.piece.ship.NpcShips.pick(i / 1000.0, false).ordinal()]++;
            Check.that(com.hexhaki.piece.ship.NpcShips.pick(i / 1000.0, true) != com.hexhaki.piece.ship.ShipPlans.Size.FLAGSHIP,
                "never a second flagship of a side at sea");
        }
        Check.that(seen[3] > 50 && seen[3] < 150 && seen[0] > 200 && seen[1] > 250 && seen[2] > 150, "every size comes, the flagship rarely");
        // the bursts: at once, then quicker and quicker, all within the span (the great one at ten seconds)
        int[] t = com.hexhaki.piece.ship.WreckRules.burstTicks(14, 172);
        Check.that(t[0] == 0 && t[t.length - 1] <= 172 && t[t.length - 1] < 200, "the bursts within the ten seconds, before the great one");
        for (int k = 2; k < t.length; k++) {
            Check.that(t[k] > t[k - 1] && t[k] - t[k - 1] <= t[k - 1] - t[k - 2], "each burst sooner after the last than the one before");
        }
    }

    /**
     * 4.9.0 (the owner: "Ships will no longer spawn as entities, they will spawn as a structures ... If the ship structure is cut in half,
     * takes major structural damage or whatever, the ship will either A) Explode ... B) Sink"): her grid laid in the world turned by
     * quarters and found again; laid broadside to whoever is that way; done for under 60% of her blocks or cut in two; she never sails.
     */
    static void structures() {
        for (int q = 0; q < 4; q++) {
            com.hexhaki.piece.ship.ShipAssembly.Docked d = new com.hexhaki.piece.ship.ShipAssembly.Docked(java.util.List.of(), null, 100, 60, -40, q);
            for (double[] p : new double[][] {{0.5, 5.0, 0.5}, {13.5, 5.0, 4.5}, {26.0, 1.0, 8.0}}) {
                double[] w = d.world(p[0], p[1], p[2]);
                double[] back = d.local(w[0], w[1], w[2]);
                Check.near(back[0], p[0], 1.0E-9, "quarter " + q + ": her grid's x found again");
                Check.near(back[1], p[1], 1.0E-9, "quarter " + q + ": her grid's y found again");
                Check.near(back[2], p[2], 1.0E-9, "quarter " + q + ": her grid's z found again");
            }
            // her length (her grid's x) along the world's x for an even quarter, z for an odd one
            double[] a = d.world(0.0, 0.0, 0.0);
            double[] b = d.world(10.0, 0.0, 0.0);
            Check.that((q % 2 == 0) == (Math.abs(b[0] - a[0]) > Math.abs(b[2] - a[2])), "quarter " + q + ": her length lies as it should");
        }
        // laid broadside: whoever is off along the world's x has her length across them (along z), and the other way round
        Check.that(com.hexhaki.piece.ship.NpcShips.broadside(30.0, 4.0) % 2 == 1 && com.hexhaki.piece.ship.NpcShips.broadside(-3.0, 40.0) % 2 == 0,
            "laid broadside to the one she is laid near (her cannons, over her sides, bear on them)");
        // cut in two: a hull 30 long, 3 wide, 3 high, its middle slice gone: two pieces
        java.util.List<int[]> cells = new java.util.ArrayList<>();
        for (int x = 0; x < 30; x++) {
            for (int y = 0; y < 3; y++) {
                for (int z = 0; z < 3; z++) {
                    if (x != 15) {
                        cells.add(new int[] {x, y, z});
                    }
                }
            }
        }
        java.util.List<int[]> pieces = com.hexhaki.piece.ship.WreckRules.pieces(cells.toArray(new int[0][]));
        Check.that(pieces.size() == 2 && pieces.get(0).length == 135 && pieces.get(1).length == 126, "a hull cut through its middle: two pieces");
        int hull = 270;
        Check.that(com.hexhaki.piece.ship.WreckRules.done(cells.size(), hull, pieces.get(1).length), "cut in two: she is done for");
        Check.that(!com.hexhaki.piece.ship.WreckRules.done(hull - 20, hull, 4), "a few blocks shot off: she floats on");
        Check.that(com.hexhaki.piece.ship.WreckRules.done((int) (hull * 0.55), hull, 0), "under 60% of her blocks: she is done for");
        Check.that(!com.hexhaki.piece.ship.WreckRules.done((int) (hull * 0.7), hull, (int) (hull * 0.1)), "a mast shot away (a tenth of her): she floats on");
        java.util.List<int[]> whole = com.hexhaki.piece.ship.WreckRules.pieces(new int[][] {{0, 0, 0}, {1, 0, 0}, {1, 1, 0}, {5, 5, 5}});
        Check.that(whole.size() == 2 && whole.get(0).length == 3, "blocks joined face to face are one piece; one apart is another");
        // she never sails: her helm turns nothing, and she never weighs anchor
        try {
            String src = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/ship/NpcShips.java"));
            int helm = src.indexOf("public static boolean helmUsed(");
            Check.that(helm > 0 && !src.substring(helm, src.indexOf("\n    }\n", helm)).contains("weigh("), "her helm weighs no anchor");
            Check.that(src.contains("if (n.sinking >= 0 || n.ship == null) {\n            return; // 4.9.0"), "laid as the world's blocks she never weighs anchor");
            Check.that(src.contains("ShipAssembly.Docked docked = ShipAssembly.dockAt(ship, null); // never added to the world: only laid"),
                "she spawns laid as the world's blocks, never as a ship sailing");
        } catch (java.io.IOException e) {
            Check.that(false, "NpcShips.java read");
        }
    }

    /** The frame: to the world and back is the same point, for any turn. */
    static void frames() {
        ShipPhysics s = new ShipPhysics(openBoat(5, 12, 2, PLANKS), 0, -1);
        java.util.Random r = new java.util.Random(7);
        double[] w = new double[3];
        double[] back = new double[3];
        for (int i = 0; i < 200; i++) {
            s.x = r.nextDouble() * 100;
            s.y = 60 + r.nextDouble() * 5;
            s.z = r.nextDouble() * 100;
            s.yaw = r.nextDouble() * 7 - 3.5;
            s.pitch = r.nextDouble() * 0.8 - 0.4;
            s.roll = r.nextDouble() * 0.8 - 0.4;
            double lx = r.nextDouble() * 5;
            double ly = r.nextDouble() * 3;
            double lz = r.nextDouble() * 12;
            s.toWorld(lx, ly, lz, w);
            s.toLocal(w[0], w[1], w[2], back);
            Check.near(back[0], lx, 1.0E-9, "the frame there and back (x)");
            Check.near(back[1], ly, 1.0E-9, "the frame there and back (y)");
            Check.near(back[2], lz, 1.0E-9, "the frame there and back (z)");
        }
        // + yaw turns +Z toward +X (right-handed about +Y)
        s.yaw = 0.3;
        s.pitch = 0;
        s.roll = 0;
        s.turn(0, 0, 1, w);
        Check.that(w[0] > 0.0 && w[2] > 0.0, "+ yaw turns +Z toward +X");
    }

    /** The hull's water: an open boat's inside dry until the sea is over its sides; a hole in its floor floods it at once. */
    static void flood() {
        ShipGrid g = openBoat(5, 12, 2, PLANKS);
        int inside = g.index(2, 1, 6);
        Check.that(g.floodLevel[inside] >= 3.0F, "an open boat's inside floods only over its sides (" + g.floodLevel[inside] + ")");
        Check.that(g.floodLevel[g.index(0, 1, 0)] == ShipGrid.SOLID, "a plank keeps the water out");
        int[] cells = g.cells.clone();
        cells[g.index(2, 0, 6)] = AIR;
        ShipGrid holed = new ShipGrid(g.sx, g.sy, g.sz, cells, BLOCK, MASS, BOXES, TIGHT);
        Check.that(holed.floodLevel[holed.index(2, 1, 5)] <= 1.0F, "a hole in the floor floods the inside (" + holed.floodLevel[holed.index(2, 1, 5)] + ")");
        // a slab is not watertight: a floor of slabs leaks
        int[] slabs = g.cells.clone();
        slabs[g.index(1, 0, 3)] = SLAB;
        ShipGrid leaky = new ShipGrid(g.sx, g.sy, g.sz, slabs, BLOCK, MASS, BOXES, TIGHT);
        Check.that(leaky.floodLevel[leaky.index(2, 1, 6)] <= 1.0F, "a slab in the floor lets the water in");
        // what it keeps out: the floor, then the dry inside, under the waterline
        Check.near(g.displaced(0, 0.5, null), 0.5, 1.0E-9, "an edge column keeps out what is under the waterline");
        int middle = -1;
        for (int c = 0; c < g.columnX.length; c++) {
            if (g.columnX[c] == 2 && g.columnZ[c] == 6) {
                middle = c;
            }
        }
        Check.near(g.displaced(middle, 1.5, null), 1.5, 1.0E-9, "the dry inside keeps the sea out too");
        int beside = -1;
        for (int c = 0; c < holed.columnX.length; c++) {
            if (holed.columnX[c] == 2 && holed.columnZ[c] == 5) {
                beside = c;
            }
        }
        Check.near(holed.displaced(beside, 1.5, null), 1.0, 1.0E-9, "a flooded inside keeps nothing out (only its floor)");
    }

    /** An open boat settles at its draft (the sea carries its weight), stays afloat, and holds still on a flat sea. */
    static void floats() {
        ShipPhysics.SWELL = 0.0;
        ShipGrid g = openBoat(5, 12, 2, PLANKS);
        ShipPhysics s = new ShipPhysics(g, 0, -1);
        ShipPhysics.World w = sea((x, z) -> 0);
        s.settle(w, 100, 63, 100);
        Check.near(s.afloat, 1.0, 0.01, "settled, the sea carries its weight");
        double[] bottom = new double[3];
        s.toWorld(2.5, 0.0, 6.0, bottom);
        // 60 blocks of planks' weight (120 x 0.5) on a 5 x 12 floor: the floor's bottom one block under the sea
        Check.near(63.0 - bottom[1], 1.0, 0.05, "its draft: the floor's bottom " + (63.0 - bottom[1]) + " under the sea");
        double y0 = s.y;
        for (int t = 0; t < 400; t++) {
            s.step(w, 0.05);
            check(s);
        }
        Check.near(s.y, y0, 0.05, "it holds its height on a flat sea");
        Check.that(Math.abs(s.pitch) < 0.01 && Math.abs(s.roll) < 0.01, "and lies level");
        ShipPhysics.SWELL = 0.12;
    }

    /** Heeled over and let go, it rights itself and settles (the water's drag), never past its tilt, never a jump. */
    static void rights() {
        ShipPhysics.SWELL = 0.0;
        ShipGrid g = openBoat(5, 12, 2, PLANKS);
        ShipPhysics s = new ShipPhysics(g, 0, -1);
        ShipPhysics.World w = sea((x, z) -> 0);
        s.settle(w, 100, 63, 100);
        s.roll = 0.3;
        s.pitch = -0.15;
        double most = 0.0;
        for (int t = 0; t < 600; t++) {
            double r0 = s.roll;
            s.step(w, 0.05);
            check(s);
            most = Math.max(most, Math.abs(s.roll - r0));
        }
        Check.that(Math.abs(s.roll) < 0.02 && Math.abs(s.pitch) < 0.02, "heeled and let go it rights itself (roll " + s.roll + ", pitch "
            + s.pitch + ")");
        Check.that(most < 0.06, "its roll moves smoothly (at most " + most + " radians a tick)");
        ShipPhysics.SWELL = 0.12;
    }

    /** Loaded on one side (iron on its +X side), it lists toward it and stays there. */
    static void lists() {
        ShipPhysics.SWELL = 0.0;
        ShipGrid g = openBoat(7, 12, 2, PLANKS);
        int[] cells = g.cells.clone();
        for (int z = 3; z < 9; z++) {
            cells[g.index(5, 1, z)] = IRON;
        }
        ShipGrid loaded = new ShipGrid(g.sx, g.sy, g.sz, cells, BLOCK, MASS, BOXES, TIGHT);
        ShipPhysics s = new ShipPhysics(loaded, 0, -1);
        ShipPhysics.World w = sea((x, z) -> 0);
        s.settle(w, 100, 63, 100);
        for (int t = 0; t < 800; t++) {
            s.step(w, 0.05);
            check(s);
        }
        // + roll lifts +X: loaded on +X it lists the other way (its +X side down)
        Check.that(s.roll < -0.02, "loaded on one side it lists toward it (roll " + s.roll + ")");
        Check.that(s.roll > -ShipPhysics.MOST_TILT + 0.05, "but does not capsize (roll " + s.roll + ")");
        ShipPhysics.SWELL = 0.12;
    }

    /** Full ahead it makes way to its top speed along its bow, in a straight line, smoothly. */
    static void way() {
        ShipGrid g = openBoat(5, 12, 2, PLANKS);
        ShipPhysics s = new ShipPhysics(g, 0, -1);
        ShipPhysics.World w = sea((x, z) -> 0);
        s.settle(w, 100, 63, 100);
        s.throttle = 1.0;
        double lastSpeed = 0.0;
        double most = 0.0;
        for (int t = 0; t < 600; t++) {
            s.step(w, 0.05);
            check(s);
            double speed = Math.sqrt(s.vx * s.vx + s.vz * s.vz);
            most = Math.max(most, Math.abs(speed - lastSpeed));
            lastSpeed = speed;
        }
        double speed = Math.sqrt(s.vx * s.vx + s.vz * s.vz);
        Check.near(speed, s.topSpeed(), 0.4, "full ahead it makes its top speed (" + speed + " of " + s.topSpeed() + ")");
        Check.that(s.z < 100 - 150 && Math.abs(s.x - 100) < 2.0, "along its bow, in a straight line (x " + s.x + ", z " + s.z + ")");
        Check.that(most < 0.2, "speeding up smoothly (at most " + most + " blocks a second a tick)");
    }

    /** The rudder to starboard turns it to starboard (clockwise seen from above), and a long boat turns more slowly than a short one. */
    static void turns() {
        ShipPhysics.World w = sea((x, z) -> 0);
        ShipPhysics s = new ShipPhysics(openBoat(5, 12, 2, PLANKS), 0, -1);
        s.settle(w, 100, 63, 100);
        s.throttle = 1.0;
        for (int t = 0; t < 100; t++) {
            s.step(w, 0.05);
        }
        s.rudder = 1.0;
        double yaw0 = s.yaw;
        for (int t = 0; t < 40; t++) {
            s.step(w, 0.05);
            check(s);
        }
        // its bow along -Z; starboard of -Z (north) is +X (east): a clockwise turn, a negative yaw here
        Check.that(s.yaw < yaw0 - 0.2, "the rudder to starboard turns it clockwise (yaw " + yaw0 + " -> " + s.yaw + ")");
        Check.that(s.vx > 0.5, "and it heads to starboard (vx " + s.vx + ")");
        ShipPhysics big = new ShipPhysics(openBoat(9, 40, 3, PLANKS), 0, -1);
        Check.that(big.turnRate() < new ShipPhysics(openBoat(5, 12, 2, PLANKS), 0, -1).turnRate(), "a long ship turns more slowly");
    }

    /** Full ahead at a shore it runs aground and stops: no cell of its hull ever inside the land. */
    static void aground() {
        // land from z < 40 (north of it), the boat heading north from z 100
        ShipPhysics.World w = sea((x, z) -> z < 40 ? 1 : 0);
        ShipGrid g = openBoat(5, 12, 2, PLANKS);
        ShipPhysics s = new ShipPhysics(g, 0, -1);
        s.settle(w, 100, 63, 100);
        s.throttle = 1.0;
        double[] p = new double[3];
        for (int t = 0; t < 900; t++) {
            s.step(w, 0.05);
            check(s);
            for (int i = 0; i < g.shell.length; i += 3) {
                s.toWorld(g.shell[i] + 0.5, g.shell[i + 1] + 0.5, g.shell[i + 2] + 0.5, p);
                Check.that(!w.solid((int) Math.floor(p[0]), (int) Math.floor(p[1]), (int) Math.floor(p[2])), "never inside the land");
            }
        }
        Check.that(s.aground, "it runs aground");
        Check.that(s.z - g.comZ < 41.0 && s.z > 40.0, "and stops at the shore (z " + s.z + ")");
    }

    /** A hull too heavy for what it keeps out (stone, open) sinks to the seabed and rests on it, never through it. */
    static void sinks() {
        ShipPhysics.World w = sea((x, z) -> 0);
        ShipGrid g = openBoat(5, 8, 1, STONE);
        ShipPhysics s = new ShipPhysics(g, 0, -1);
        s.settle(w, 100, 63, 100);
        s.y = 62.0;
        for (int t = 0; t < 2400; t++) {
            s.step(w, 0.05);
            check(s);
        }
        double[] bottom = new double[3];
        s.toWorld(2.5, 0.0, 4.0, bottom);
        Check.that(bottom[1] >= 40.0 - 1.0E-6 && bottom[1] < 41.0, "too heavy it sinks and rests on the seabed (its keel at " + bottom[1] + ")");
    }

    /** Walking aboard: vanilla's speeds, its blocks stop it, it steps up a slab, never walks off an edge sneaking, falls overboard. */
    static void rider() {
        // a deck: a 9 x 20 floor, a wall across at z 15 (two high), a slab at z 8, open at its +X edge
        int sx = 9;
        int sy = 4;
        int sz = 20;
        int[] cells = new int[sx * sy * sz];
        ShipGrid probe = new ShipGrid(sx, sy, sz, cells.clone(), BLOCK, MASS, BOXES, TIGHT);
        for (int z = 0; z < sz; z++) {
            for (int x = 0; x < sx; x++) {
                cells[probe.index(x, 0, z)] = PLANKS;
                if (z == 15) {
                    cells[probe.index(x, 1, z)] = PLANKS;
                    cells[probe.index(x, 2, z)] = PLANKS;
                }
            }
        }
        for (int x = 0; x < sx; x++) {
            cells[probe.index(x, 1, 8)] = SLAB;
        }
        ShipGrid g = new ShipGrid(sx, sy, sz, cells, BLOCK, MASS, BOXES, TIGHT);
        ShipRider r = new ShipRider(4.5, 1.0, 2.0);
        for (int t = 0; t < 5; t++) {
            r.step(g, 0, 0, 0, false, false, false);
        }
        Check.that(r.onGround && Math.abs(r.y - 1.0) < 1.0E-6, "standing on the deck (y " + r.y + ")");
        // walking ahead (+Z: heading 0) for 2 s: about 4.3 blocks a second (vanilla's), up the slab
        double z0 = r.z;
        for (int t = 0; t < 20; t++) {
            r.step(g, 1, 0, 0, false, false, false);
        }
        double speed = (r.z - z0) / 1.0;
        Check.that(speed > 3.6 && speed < 4.5, "walking at vanilla's pace (" + speed + " blocks a second)");
        double highest = r.y;
        for (int t = 0; t < 60; t++) {
            r.step(g, 1, 0, 0, false, false, false);
            highest = Math.max(highest, r.y);
        }
        Check.that(Math.abs(highest - 1.5) < 1.0E-6, "it steps up onto the slab on its way (highest y " + highest + ")");
        Check.that(r.z + 0.3 <= 15.0 + 1.0E-6 && r.z > 14.0, "the wall stops it (z " + r.z + ")");
        // sneaking to the open +X edge: it never goes over
        r = new ShipRider(4.5, 1.0, 3.0);
        r.step(g, 0, 0, 0, false, false, false);
        for (int t = 0; t < 80; t++) {
            // strafe + is left: heading 0 looks along +Z, its left is +X; sneaking, the game's Input hands it over x0.3
            r.step(g, 0, 0.3, 0, false, true, false);
        }
        Check.that(r.x - 0.3 < sx && r.onGround, "sneaking it never walks off the edge (x " + r.x + ")");
        // walking off: it falls and goes overboard
        for (int t = 0; t < 80; t++) {
            r.step(g, 0, 1, 0, false, false, false);
        }
        Check.that(r.overboard(g), "walking off the edge it falls overboard (" + r.x + ", " + r.y + ")");
        // a jump from the deck: 1.25 blocks high
        r = new ShipRider(4.5, 1.0, 3.0);
        r.step(g, 0, 0, 0, false, false, false);
        double top = 0.0;
        r.step(g, 0, 0, 0, true, false, false);
        for (int t = 0; t < 20; t++) {
            top = Math.max(top, r.y - 1.0);
            r.step(g, 0, 0, 0, false, false, false);
        }
        Check.that(top > 1.15 && top < 1.3, "a jump is vanilla's (" + top + " blocks)");
        Check.that(r.onGround, "and lands on the deck");
    }

    /** A look along the deck finds the first block in its way, its face, and nothing when it looks over the side. */
    static void ray() {
        ShipGrid g = openBoat(5, 12, 2, PLANKS);
        double[] hit = new double[7];
        // from above the middle looking down: the floor's top (the inside is open)
        int c = g.ray(2.5, 5.0, 6.5, 0, -1, 0, 10, hit);
        Check.that(c == g.index(2, 0, 6) && Math.abs(hit[1] - 1.0) < 1.0E-9 && hit[5] == 1, "looking down into the boat: the floor's top");
        // from inside looking along +X: the side
        c = g.ray(2.5, 1.5, 6.5, 1, 0, 0, 10, hit);
        Check.that(c == g.index(4, 1, 6) && Math.abs(hit[0] - 4.0) < 1.0E-9 && hit[4] == -1, "looking at the side from inside: its inner face");
        // over the side and away
        c = g.ray(2.5, 4.0, 6.5, 1, 0, 0, 20, hit);
        Check.that(c == -1, "looking over the side: nothing");
        // from outside, looking in at the stern
        double l = Math.sqrt(0.04 + 0.96);
        c = g.ray(2.5, 2.5, 14.0, 0, -0.2 / l, -Math.sqrt(0.96) / l, 30, hit);
        Check.that(c == g.index(2, 2, 11) && Math.abs(hit[2] - 12.0) < 1.0E-9 && hit[6] == 1, "from outside it meets the stern's outer face");
    }

    /** Everything finite, never past its tilt. */
    static void check(ShipPhysics s) {
        Check.that(Double.isFinite(s.x + s.y + s.z + s.vx + s.vy + s.vz + s.yaw + s.pitch + s.roll), "the ship finite");
        Check.that(Math.abs(s.pitch) <= ShipPhysics.MOST_TILT + 1.0E-9 && Math.abs(s.roll) <= ShipPhysics.MOST_TILT + 1.0E-9, "never past its tilt");
    }

    /**
     * A rider's legs (ship/RiderLegs, as client/ship/ShipClient drives them round the game's own walk update): whatever v the game's own
     * update takes each tick (a walker's tiny world move, nothing, or a wandering value), the walk moves as one update toward the deck's
     * target a tick: its speed eases to the target, and the drawn swing (position(partial)) never jumps at a tick.
     */
    static void legs() {
        java.util.Random rnd = new java.util.Random(11);
        for (int run = 0; run < 3; run++) {
            // the game's WalkAnimationState: speedOld, speed, position; ours, the reference, one update(target, 0.4) a tick
            float old = 0;
            float speed = 0;
            float pos = 0;
            float refSpeed = 0;
            float refPos = 0;
            float guess = 0;
            float lastDrawn = 0;
            float worstJump = 0;
            for (int t = 0; t < 400; t++) {
                float target = t < 200 ? 0.86F : t < 300 ? 0.3F : 0.0F;
                float v = run == 0 ? 0.078F : run == 1 ? 0.0F : 0.2F * rnd.nextFloat();
                // the tick's start: led, its speed put back
                float began = speed;
                float lead = RiderLegs.lead(target, guess);
                old = speed;
                speed = lead;
                pos += speed;
                speed = began;
                // the game's own update
                old = speed;
                speed += (v - speed) * RiderLegs.FACTOR;
                pos += speed;
                // the tick's end
                guess = RiderLegs.measured(began, speed);
                speed = RiderLegs.end(began, target);
                Check.that(Math.abs(guess - v) < 1.0E-4, "the game's v is read back (" + guess + " vs " + v + ")");
                // the reference walker
                refSpeed += (target - refSpeed) * RiderLegs.FACTOR;
                refPos += refSpeed;
                Check.that(Math.abs(pos - refPos) < 0.1F, "the legs swing as far as one update a tick swings them (" + (pos - refPos) + ")");
                Check.that(Math.abs(speed - refSpeed) < 1.0E-4 && Math.abs(old - began) < 1.0E-6, "the speed eases as one update a tick");
                // the drawn swing at the tick's start against where the last tick's ended
                float start = pos - speed;
                if (t > 0) {
                    worstJump = Math.max(worstJump, Math.abs(start - lastDrawn));
                }
                lastDrawn = pos;
            }
            // a jump is 0.4 of how much the game's v changed from one tick to the next (its first tick, or a wandering v)
            float allowed = run == 2 ? 0.09F : 0.035F;
            Check.that(worstJump <= allowed, "the legs' swing never jumps at a tick (run " + run + ": " + worstJump + ")");
        }
        Check.that(RiderLegs.target(0.2158) > 0.85F && RiderLegs.target(5) == 1.0F && RiderLegs.target(-1) == 0.0F, "the walk's target");
    }

    /**
     * Her hold kept dry on the clients (ship/ShipDry): however she is turned, every world block whose middle lies in her dry inside
     * under the waterline is found (no sea left standing in her hold), nothing is found outside her, and a hull holed under the waterline
     * keeps nothing of its inside dry.
     */
    static void dry() {
        double seaY = 62.0 + 8.0 / 9.0;
        for (int holed = 0; holed < 2; holed++) {
            ShipGrid open = openBoat(6, 14, 3, PLANKS);
            int[] cells = open.cells.clone();
            if (holed == 1) {
                cells[open.index(0, 1, 6)] = AIR; // a hole in her side, a block above her floor
            }
            ShipGrid g = new ShipGrid(6, 4, 14, cells, BLOCK, MASS, BOXES, TIGHT);
            ShipPhysics s = new ShipPhysics(g, 0, -1);
            for (double yaw : new double[] {0.0, 0.31, Math.PI / 4, 2.2, -1.3}) {
                s.yaw = yaw;
                s.x = 100.37;
                s.z = -40.81;
                // her waterline 2.6 blocks up her side (the sea over her floor's top)
                s.y = seaY - (2.6 - g.comY);
                java.util.Set<Long> found = new java.util.HashSet<>();
                ShipDry.cover(s, seaY, (x, y, z) -> found.add(((long) x << 40) ^ ((long) (y & 0xFFFFF) << 20) ^ (z & 0xFFFFF)));
                double[] w = new double[3];
                double[] l = new double[3];
                int inside = 0;
                int dryLeft = 0;
                for (int y = 1; y <= 2; y++) {
                    for (int z = 1; z < 13; z++) {
                        for (int x = 1; x < 5; x++) {
                            // a point of her hold under the waterline (to the very wall): the world block holding it is out of the sea
                            for (double[] at : new double[][] {{0.5, 0.5}, {0.15, 0.85}, {0.85, 0.15}, {0.03, 0.03}, {0.97, 0.5}}) {
                                s.toWorld(x + at[0], y + 0.5, z + at[1], w);
                                if (w[1] >= seaY - 0.5) {
                                    continue;
                                }
                                int bx = (int) Math.floor(w[0]);
                                int by = (int) Math.floor(w[1]);
                                int bz = (int) Math.floor(w[2]);
                                inside++;
                                if (!found.contains(((long) bx << 40) ^ ((long) (by & 0xFFFFF) << 20) ^ (bz & 0xFFFFF))) {
                                    dryLeft++;
                                }
                            }
                        }
                    }
                }
                if (holed == 0) {
                    Check.that(inside > 40 && dryLeft == 0, "her hold has no sea left in it at yaw " + yaw + " (" + dryLeft + " of " + inside + ")");
                }
                int keptInside = 0;
                // nothing found outside her
                for (long p : found) {
                    int bx = (int) (p >> 40);
                    int by = (int) ((p >> 20) & 0xFFFFF);
                    int bz = (int) (p & 0xFFFFF);
                    if ((bz & 0x80000) != 0) {
                        bz -= 0x100000;
                    }
                    if ((by & 0x80000) != 0) {
                        by -= 0x100000;
                    }
                    s.toLocal(bx + 0.5, by + 0.5, bz + 0.5, l);
                    int cx = (int) Math.floor(l[0]);
                    int cy = (int) Math.floor(l[1]);
                    int cz = (int) Math.floor(l[2]);
                    // in her or straddling her inside wall (its middle at most a block from her hold), and under the sea
                    Check.that(l[0] > -1 && l[0] < 7 && l[2] > -1 && l[2] < 15 && l[1] > -1 && by + 0.5 < seaY,
                        "a block kept dry is in her and under the sea");
                    if (g.inside(cx, cy, cz) && g.cells[g.index(cx, cy, cz)] == AIR) {
                        keptInside++;
                    }
                }
                if (holed == 1) {
                    Check.that(keptInside == 0, "holed, her hold floods: nothing of her inside kept dry at yaw " + yaw + " (" + keptInside + ")");
                }
            }
        }
    }

    /**
     * Building at sea (4.4.0): a block set beyond her box grows it (below, behind, beside) and nothing of her moves in the world: every
     * old block where it was, at any heading, her new centre of mass where her blocks now put it; a block taken out moves nothing either.
     */
    static void regrid() {
        ShipGrid g = openBoat(5, 9, 2, PLANKS);
        ShipPhysics s = new ShipPhysics(g, 0, -1);
        s.x = 31.2;
        s.y = 63.4;
        s.z = -7.7;
        s.yaw = 0.83;
        s.pitch = 0.04;
        s.roll = -0.03;
        int[][] places = {{-1, 0, 4}, {2, -1, 4}, {2, 3, 4}, {6, 1, 2}, {1, 1, -2}, {2, 1, 11}, {2, 0, 4}};
        for (int[] at : places) {
            int[] size = new int[6];
            int[] cells = g.grownTo(at[0], at[1], at[2], size);
            int nx = size[0];
            int ny = size[1];
            int nz = size[2];
            int ox = size[3];
            int oy = size[4];
            int oz = size[5];
            boolean clear = at[0] == 2 && at[1] == 0 && at[2] == 4;
            cells[(at[0] + ox) + nx * ((at[2] + oz) + nz * (at[1] + oy))] = clear ? AIR : STONE;
            ShipGrid ng = new ShipGrid(nx, ny, nz, cells, BLOCK, MASS, BOXES, TIGHT);
            ShipPhysics ns = s.regrid(ng, ox, oy, oz);
            double[] a = new double[3];
            double[] b = new double[3];
            double worst = 0.0;
            for (int y = 0; y < g.sy; y++) {
                for (int z = 0; z < g.sz; z++) {
                    for (int x = 0; x < g.sx; x++) {
                        Check.that(ng.cells[ng.index(x + ox, y + oy, z + oz)] == g.cells[g.index(x, y, z)]
                            || x == at[0] && y == at[1] && z == at[2], "an old block is in its moved cell");
                        Check.that(g.moved(g.index(x, y, z), nx, nz, ox, oy, oz) == ng.index(x + ox, y + oy, z + oz), "moved() agrees");
                        s.toWorld(x + 0.5, y + 0.5, z + 0.5, a);
                        ns.toWorld(x + ox + 0.5, y + oy + 0.5, z + oz + 0.5, b);
                        worst = Math.max(worst, Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]) + Math.abs(a[2] - b[2]));
                    }
                }
            }
            Check.that(worst < 1.0E-9, "nothing of her moves in the world when a block is set at " + java.util.Arrays.toString(at) + " (" + worst + ")");
            Check.that(ns.yaw == s.yaw && ns.pitch == s.pitch && ns.roll == s.roll, "her heading and tilt kept");
        }
    }

    /**
     * Bodies meeting her (4.4.1): one against her side is pushed out across by the least way, never through her; one whose feet are
     * at her deck's top stands on her (the top found); one clear of her touches nothing.
     */
    static void meet() {
        ShipGrid g = openBoat(6, 12, 2, PLANKS);
        // into her side wall from outside (-x), at mid height: out the way it came
        double[] side = ShipRider.meet(g, 0.2, 1.0, 5.5, 0.3, 1.8);
        Check.that(side != null && side[0] < -0.45 && side[0] > -0.55 && Math.abs(side[1]) < 1.0E-9 && Double.isNaN(side[2]),
            "into her side: pushed out across, not on her (" + java.util.Arrays.toString(side) + ")");
        // a cow's feet a little into her floor inside: standing on her floor's top
        double[] on = ShipRider.meet(g, 3.0, 0.9, 6.0, 0.45, 1.4);
        Check.that(on != null && Math.abs(on[2] - 1.0) < 1.0E-9, "feet in her floor: it stands on its top (" + java.util.Arrays.toString(on) + ")");
        // on her rail's top (the side wall's top at y 3)
        double[] rail = ShipRider.meet(g, 0.5, 2.95, 6.0, 0.25, 0.25);
        Check.that(rail != null && Math.abs(rail[2] - 3.0) < 1.0E-9, "an item on her rail stands on it");
        // a fish under her keel: pushed down out of her bottom, never up into her
        double[] fish = ShipRider.meet(g, 3.0, -0.3, 6.0, 0.3, 0.4);
        Check.that(fish != null && fish[3] < -0.09 && fish[3] > -0.11 && Math.abs(fish[0]) + Math.abs(fish[1]) < 1.0E-9,
            "under her keel: pushed down (" + java.util.Arrays.toString(fish) + ")");
        // clear of her
        Check.that(ShipRider.meet(g, -3.0, 1.0, 5.0, 0.3, 1.8) == null && ShipRider.meet(g, 3.0, 1.2, 6.0, 0.3, 1.8) == null,
            "clear of her (outside, or standing in her hold): nothing");
        // every push takes a body against her walls (from outside or inside her hold, over her floor) out of her blocks
        java.util.Random r = new java.util.Random(5);
        for (int i = 0; i < 2000; i++) {
            double x = -1 + r.nextDouble() * 8;
            double y = 1.05 + r.nextDouble() * 1.4;
            double z = -1 + r.nextDouble() * 14;
            double[] m = ShipRider.meet(g, x, y, z, 0.3, 1.8);
            if (m == null || !Double.isNaN(m[2])) {
                continue;
            }
            Check.that(ShipRider.meet(g, x + m[0], y + m[3], z + m[1], 0.3, 1.8) == null
                || !Double.isNaN(ShipRider.meet(g, x + m[0], y + m[3], z + m[1], 0.3, 1.8)[2]),
                "pushed out, it touches her no more");
        }
    }

    /**
     * Sails and wind (4.4.2): full sail with the wind on her beam she makes her top speed; running before it a little less; close-hauled
     * less; straight into it (in irons) or with no sail she is only rowed; a lighter wind, less; furled, she is rowed; the wind backs and
     * veers and rises and falls smoothly, the same for the same world.
     */
    static void sails() {
        ShipPhysics.World w = sea((x, z) -> 0);
        double[][] cases = {
            // {wind's angle off her bow (degrees), sail cover, strength, least share of top speed, most share}
            {95, 1.0, 1.0, 0.93, 1.02}, {0, 1.0, 1.0, 0.7, 0.85}, {135, 1.0, 1.0, 0.58, 0.66}, {175, 1.0, 1.0, 0.27, 0.33},
            {95, 0.0, 1.0, 0.27, 0.33}, {95, 1.0, 0.4, 0.52, 0.62}, {95, 0.5, 1.0, 0.6, 0.7}};
        for (double[] c : cases) {
            ShipPhysics s = new ShipPhysics(openBoat(5, 12, 2, PLANKS), 0, -1);
            s.settle(w, 0, 63, 0);
            // her bow is -Z (yaw 0); the wind blows toward her bow's way turned by the angle off it
            s.windAngle = Math.PI + Math.toRadians(c[0]);
            s.sailCover = c[1];
            s.windStrength = c[2];
            s.throttle = 1.0;
            for (int t = 0; t < 800; t++) {
                s.step(w, 0.05);
            }
            double share = Math.sqrt(s.vx * s.vx + s.vz * s.vz) / s.topSpeed();
            Check.that(share >= c[3] && share <= c[4], "sailing " + java.util.Arrays.toString(c) + ": " + share + " of her top speed");
        }
        // furled: rowed (astern too)
        Check.near(Wind.drive(-1.0 / 3.0, 1.0, 1.0, 1.6), -Wind.ROW / 3.0, 1.0E-9, "astern she is rowed");
        Check.that(Wind.drive(0.0, 1.0, 1.0, 1.6) == 0.0, "furled and still: nothing");
        // the wind changes smoothly, a world's the same twice
        double worst = 0.0;
        for (long t = 0; t < 200000; t += 20) {
            worst = Math.max(worst, Math.abs(Wind.angle(42, t + 20) - Wind.angle(42, t)) + Math.abs(Wind.strength(42, t + 20) - Wind.strength(42, t)));
            Check.that(Wind.strength(42, t) >= 0.15 && Wind.strength(42, t) <= 1.0, "a breeze to a gale");
        }
        Check.that(worst < 0.1, "the wind changes smoothly second to second (" + worst + ")");
        Check.that(Wind.angle(42, 999) == Wind.angle(42, 999) && Wind.angle(42, 999) != Wind.angle(43000, 999), "a world's wind its own");
        Check.that(Wind.from(0.0).equals("north") && Wind.from(Math.PI / 2).equals("west") && Wind.from(Math.PI).equals("south"),
            "the compass: blowing south it comes from the north, blowing east (+X) from the west");
        Check.that(Wind.point(0.0).startsWith("running") && Wind.point(Math.PI).equals("in irons") && Wind.point(Math.toRadians(95)).equals("on the beam"),
            "the points of sail");
    }

    /**
     * Cannons (4.4.3): the shot goes along the barrel turned toward the gunner's look by at most 40 degrees, raised by the look between
     * -10 and 35 degrees, always a unit way; a burst breaks wood near it and less far, iron only close, obsidian never.
     */
    static void cannons() {
        double[] straight = CannonAim.aim(0, -1, 0, 0, -1);
        Check.that(Math.abs(straight[0]) < 1.0E-9 && Math.abs(straight[1]) < 1.0E-9 && Math.abs(straight[2] + 1) < 1.0E-9, "looking down the barrel: along it");
        double[] wide = CannonAim.aim(0, -1, 1, 0, 0);
        double turned = Math.toDegrees(Math.acos(-wide[2]));
        Check.near(turned, 40.0, 1.0E-6, "looking square to the side: swung to its 40 degrees (" + turned + ")");
        double[] up = CannonAim.aim(0, -1, 0, 1, -0.2);
        Check.near(Math.toDegrees(Math.asin(up[1])), 35.0, 1.0E-6, "looking up: raised to its highest 35");
        double[] down = CannonAim.aim(0, -1, 0, -1, -0.2);
        Check.near(Math.toDegrees(Math.asin(down[1])), -10.0, 1.0E-6, "looking down: lowered to its lowest -10");
        java.util.Random r = new java.util.Random(3);
        for (int i = 0; i < 1000; i++) {
            double[] a = CannonAim.aim(r.nextGaussian(), r.nextGaussian(), r.nextGaussian(), r.nextGaussian(), r.nextGaussian());
            Check.near(a[0] * a[0] + a[1] * a[1] + a[2] * a[2], 1.0, 1.0E-9, "a unit way");
        }
        // 4.4.4: the shot goes straight out of the barrel (whatever the gunner looks at)
        double[] out = CannonAim.barrel(3, 4);
        Check.that(Math.abs(out[0] - 0.6 * Math.cos(CannonAim.RISE)) < 1.0E-9 && Math.abs(out[2] - 0.8 * Math.cos(CannonAim.RISE)) < 1.0E-9
            && Math.abs(out[1] - Math.sin(CannonAim.RISE)) < 1.0E-9, "straight out of the barrel, a little up");
        // planks 3, iron 6, obsidian 1200: a shot's burst (2.2) breaks planks within about a block and a half, iron within half a block
        Check.that(ShipBlocks.breaks(2.2, 1.0, 1.0, 3.0) && !ShipBlocks.breaks(2.2, 1.0, 2.0, 3.0), "a shot breaks the planks it hits, not two blocks off");
        Check.that(ShipBlocks.breaks(2.2, 1.0, 0.3, 6.0) && !ShipBlocks.breaks(2.2, 1.0, 1.0, 6.0), "iron only where it strikes");
        Check.that(!ShipBlocks.breaks(4.0, 1.3, 0.0, 1200.0), "obsidian never");
        Check.that(ShipBlocks.breaks(4.0, 1.0, 3.5, 3.0) && !ShipBlocks.breaks(4.0, 1.0, 5.0, 3.0), "TNT breaks planks within about four blocks");
    }

    /**
     * Ramming (4.4.4): sailing into the land she is stopped and knows how hard she struck and with which of her cells (her bow's);
     * two ships that meet are found, and bumped apart: their momentum kept along the line between them, closing turned to parting,
     * their speed of meeting told; parting ships are not slowed.
     */
    static void ramming() {
        ShipPhysics.World w = sea((x, z) -> z < 40 ? 1 : 0);
        ShipGrid g = openBoat(5, 12, 2, PLANKS);
        ShipPhysics s = new ShipPhysics(g, 0, -1);
        s.settle(w, 100, 63, 60);
        s.throttle = 1.0;
        double hardest = 0.0;
        boolean bowStruck = false;
        for (int t = 0; t < 600; t++) {
            s.step(w, 0.05);
            if (s.impact > hardest) {
                hardest = s.impact;
                for (int k = 0; k < s.contacts; k++) {
                    int z = (s.contact[k] / g.sx) % g.sz;
                    bowStruck |= z == 0;
                }
            }
        }
        Check.that(hardest > 3.0, "she strikes the shore with her way on (" + hardest + " blocks a second)");
        Check.that(bowStruck, "and it is her bow (z 0, her bow -Z) that struck");
        // two ships: one sailing into the other's side
        ShipGrid ga = openBoat(5, 12, 2, PLANKS);
        ShipGrid gb = openBoat(5, 12, 2, PLANKS);
        ShipPhysics a = new ShipPhysics(ga, 0, -1);
        ShipPhysics b = new ShipPhysics(gb, 0, -1);
        a.x = 0.0;
        a.y = 63.0;
        a.z = 0.0;
        b.x = 4.0;
        b.y = 63.0;
        b.z = 0.0;
        a.vx = 4.0;
        b.vx = -1.0;
        int[] out = new int[64];
        Check.that(ShipPhysics.meeting(a, b, out) > 0 && ShipPhysics.meeting(b, a, out) > 0, "overlapping ships meet");
        double before = a.vx * ga.totalMass + b.vx * gb.totalMass;
        double met = ShipPhysics.bump(a, b, 0.2, 0.05);
        double after = a.vx * ga.totalMass + b.vx * gb.totalMass;
        Check.near(met, 5.0, 1.0E-9, "they met at their closing speed");
        Check.near(after, before, 1.0E-6, "their momentum kept");
        Check.that(b.vx - a.vx > 0.0, "closing turned to parting (" + a.vx + ", " + b.vx + ")");
        Check.that(b.x - a.x > 4.0, "stepped apart");
        a.x = 0.0;
        b.x = 30.0;
        Check.that(ShipPhysics.meeting(a, b, out) == 0, "ships apart do not meet");
        double av = a.vx;
        a.x = 0.0;
        b.x = 4.0;
        a.vx = -2.0;
        b.vx = 2.0;
        Check.that(ShipPhysics.bump(a, b, 0.2, 0.0) == 0.0 && a.vx == -2.0, "parting ships are not slowed (" + av + ")");
    }

    /**
     * 4.4.5: her faces drawn (ShipGrid.exposed): none between two whole opaque cubes, every one against air, a slab or her grid's edge;
     * a hull draws a small part of its blocks' sides.
     */
    static void faces() {
        boolean[] occludes = {false, true, false, true, true}; // air, planks, a slab (not whole), stone, iron
        int[] cells = new int[27];
        java.util.Arrays.fill(cells, PLANKS);
        ShipGrid cube = new ShipGrid(3, 3, 3, cells, BLOCK, MASS, BOXES, TIGHT);
        Check.that(cube.exposed(1, 1, 1, occludes) == 0, "the middle of a solid cube draws no face");
        Check.that(Integer.bitCount(cube.exposed(0, 0, 0, occludes)) == 3, "a corner draws its three outer faces");
        Check.that(cube.exposed(1, 0, 1, occludes) == 1, "the middle of its bottom draws its down face only (bit 0: down)");
        Check.that(cube.exposed(1, 2, 1, occludes) == 2, "the middle of its top draws its up face only (bit 1: up)");
        cells[1 + 3 * (1 + 3 * 2)] = SLAB; // the top's middle a slab
        ShipGrid slabbed = new ShipGrid(3, 3, 3, cells, BLOCK, MASS, BOXES, TIGHT);
        Check.that(slabbed.exposed(1, 1, 1, occludes) == 2, "the face under a slab is drawn (the slab hides only half of it)");
        cells[1 + 3 * (1 + 3 * 2)] = AIR;
        ShipGrid holed = new ShipGrid(3, 3, 3, cells, BLOCK, MASS, BOXES, TIGHT);
        Check.that(holed.exposed(1, 1, 1, occludes) == 2, "the face under a hole is drawn");
        Check.that(holed.exposed(0, 2, 1, occludes) == (1 << 1 | 1 << 4 | 1 << 5), "beside the hole: up, west (the edge) and east (the hole)");
        // a hull: every block's faces against her own whole blocks left out
        ShipGrid hull = openBoat(9, 24, 4, PLANKS);
        int blocks = 0;
        int drawn = 0;
        for (int y = 0; y < hull.sy; y++) {
            for (int z = 0; z < hull.sz; z++) {
                for (int x = 0; x < hull.sx; x++) {
                    if (hull.cells[hull.index(x, y, z)] != 0) {
                        blocks++;
                        drawn += Integer.bitCount(hull.exposed(x, y, z, occludes));
                    }
                }
            }
        }
        Check.that(drawn < blocks * 6 * 0.45, "a hull draws under half its blocks' faces: " + drawn + " of " + blocks * 6);
    }

    /** 4.5.4: the sides' ships (ship/ShipPlans): a closed hull, a helm on her deck, four cannons, two masts with sails, her flag. */
    static void plans() {
        for (com.hexhaki.piece.ship.ShipPlans.Plan p : new com.hexhaki.piece.ship.ShipPlans.Plan[] {com.hexhaki.piece.ship.ShipPlans.pirate(),
            com.hexhaki.piece.ship.ShipPlans.marine()}) {
            Check.that(p.blocks() > 500 && p.blocks() < 1500, "a big ship, still cheap (" + p.blocks() + " blocks)");
            int helm = 0;
            int cannons = 0;
            int sails = 0;
            for (int c : p.cells()) {
                String id = c == 0 ? "" : p.palette()[c];
                helm += id.startsWith("hexhaki:ship_helm") ? 1 : 0;
                cannons += id.startsWith("hexhaki:ship_cannon") ? 1 : 0;
                sails += id.endsWith("_wool") ? 1 : 0;
            }
            Check.that(helm == 1 && p.palette()[p.cells()[p.helm()]].startsWith("hexhaki:ship_helm"), "one helm, where the plan says");
            // 4.6.0: her wheel faces aft (west), so her bow (away from its face: ShipHelmBlock.bow) is her +X
            Check.that(p.palette()[p.cells()[p.helm()]].endsWith("[facing=west]"), "her helm's wheel faces aft, her bow +X");
            Check.that(cannons == 4 && sails > 60, "four cannons and her sails (" + cannons + ", " + sails + ")");
            // 4.5.8: every cannon's barrel out over her side (a cannon faces north, -Z, unless "[facing=south]")
            for (int i = 0; i < p.cells().length; i++) {
                String id = p.cells()[i] == 0 ? "" : p.palette()[p.cells()[i]];
                if (id.startsWith("hexhaki:ship_cannon")) {
                    int z = (i / p.sx()) % p.sz();
                    Check.that(id.endsWith("[facing=south]") == z > p.sz() / 2, "a cannon at z " + z + " points out over her side");
                }
            }
            int mid = p.sz() / 2;
            for (int x = 1; x < com.hexhaki.piece.ship.ShipPlans.LENGTH - 1; x++) {
                Check.that(p.at(x, 0, mid) != 0 && p.at(x, com.hexhaki.piece.ship.ShipPlans.DECK, mid) != 0, "a keel and a deck all along her");
            }
            // her hold closed: no way from inside to outside under her deck
            Check.that(p.at(13, 2, mid) == 0 && p.at(13, 1, mid) != 0, "a hold under her deck over its floor");
        }
    }

    /**
     * A plan's grid as the server makes it (ShipAssembly.grid): each block's mass by ShipBlocks.mass, a fence's post box (1.5 high, not
     * watertight), the helm and cannons not watertight either, every other block a whole cube.
     */
    static ShipGrid planGrid(com.hexhaki.piece.ship.ShipPlans.Plan p) {
        String[] pal = p.palette();
        int[] ids = new int[pal.length];
        float[] mass = new float[pal.length];
        float[][] boxes = new float[pal.length][];
        boolean[] tight = new boolean[pal.length];
        for (int i = 1; i < pal.length; i++) {
            String path = pal[i].substring(pal[i].indexOf(':') + 1);
            ids[i] = i;
            mass[i] = com.hexhaki.piece.ship.ShipBlocks.mass(path);
            boolean fence = path.contains("fence");
            boxes[i] = fence ? new float[] {0.375F, 0, 0.375F, 0.625F, 1.5F, 0.625F} : FULL;
            tight[i] = !fence && !path.contains("helm") && !path.contains("cannon");
        }
        return new ShipGrid(p.sx(), p.sy(), p.sz(), p.cells().clone(), ids, mass, boxes, tight);
    }

    /**
     * 4.5.7 (the owner: "they're going sideways", the frigate lying over in their picture): the sides' ships float upright: laid over
     * 0.3 rad (by her length's axis: her bow is +X, so ShipPhysics' pitch) she rights herself within 30 seconds, sailing or not; from
     * upright the swell never lays her over (4.5.6's lay over about 0.25 and stayed); her deck stays more than a block over the sea.
     */
    static void upright() {
        ShipPhysics.World w = sea((x, z) -> 0);
        for (com.hexhaki.piece.ship.ShipPlans.Plan p : new com.hexhaki.piece.ship.ShipPlans.Plan[] {com.hexhaki.piece.ship.ShipPlans.pirate(),
            com.hexhaki.piece.ship.ShipPlans.marine()}) {
            ShipGrid g = planGrid(p);
            for (double heel : new double[] {0.3, -0.3, 0.0}) {
                for (double throttle : new double[] {0.0, 0.45}) {
                    ShipPhysics s = new ShipPhysics(g, 1, 0);
                    s.settle(w, 100, 63, 100);
                    double waterline = g.comY + (63.0 - s.y);
                    Check.that(waterline < com.hexhaki.piece.ship.ShipPlans.DECK - 0.5, "her deck well over the sea (waterline " + waterline + ")");
                    s.pitch = heel;
                    s.throttle = throttle;
                    double most = 0.0;
                    for (int t = 0; t < 1800; t++) {
                        s.step(w, 0.05);
                        if (t > 600) {
                            most = Math.max(most, Math.abs(s.pitch));
                        }
                    }
                    Check.that(most < 0.05, "upright after 30 s from " + heel + " (" + throttle + "): " + most);
                    Check.that(Math.abs(s.roll) < 0.05, "not down by the head or stern: " + s.roll);
                }
            }
        }
    }

    /**
     * 4.6.0 (the owner: "walking in boats is still ridiculously buggy"): a rider standing on her deck is on the ground (ShipRider.grounded),
     * a hand over it or in the air over her side is not.
     */
    static void footing() {
        com.hexhaki.piece.ship.ShipPlans.Plan p = com.hexhaki.piece.ship.ShipPlans.pirate();
        ShipGrid g = planGrid(p);
        double deck = com.hexhaki.piece.ship.ShipPlans.DECK + 1;
        double[][] spots = com.hexhaki.piece.ship.ShipPlans.crewSpots(p, 8);
        for (double[] spot : spots) {
            com.hexhaki.piece.ship.ShipRider r = new com.hexhaki.piece.ship.ShipRider(spot[0], deck, spot[1]);
            Check.that(r.grounded(g), "standing on her deck: on the ground");
            r.y = deck + 0.2;
            Check.that(!r.grounded(g), "a hand over it: in the air");
        }
        com.hexhaki.piece.ship.ShipRider over = new com.hexhaki.piece.ship.ShipRider(13.5, deck, -1.5);
        Check.that(!over.grounded(g), "over her side: in the air");
    }

    /** 4.5.7: her crew's places: on her deck, nothing of hers in the two cells over them (never a mast: 4.5.4 put two in one), apart. */
    static void crewSpots() {
        for (com.hexhaki.piece.ship.ShipPlans.Plan p : new com.hexhaki.piece.ship.ShipPlans.Plan[] {com.hexhaki.piece.ship.ShipPlans.pirate(),
            com.hexhaki.piece.ship.ShipPlans.marine()}) {
            int deck = com.hexhaki.piece.ship.ShipPlans.DECK;
            for (int n = 2; n <= 8; n++) {
                double[][] spots = com.hexhaki.piece.ship.ShipPlans.crewSpots(p, n);
                Check.that(spots.length == n, "a place for each of " + n);
                for (int i = 0; i < n; i++) {
                    int x = (int) Math.floor(spots[i][0]);
                    int z = (int) Math.floor(spots[i][1]);
                    Check.that(p.at(x, deck, z) != 0 && p.at(x, deck + 1, z) == 0 && p.at(x, deck + 2, z) == 0,
                        "on her deck, clear over it (" + x + ", " + z + ")");
                    for (int j = 0; j < i; j++) {
                        double d = Math.hypot(spots[i][0] - spots[j][0], spots[i][1] - spots[j][1]);
                        Check.that(d >= 2.0, "her crew apart (" + d + ")");
                    }
                }
            }
            // 4.5.4's places for the crew of eight: two inside her aft mast
            int mid = p.sz() / 2;
            Check.that(p.at(8, deck + 1, mid) != 0, "her aft mast stands at (8, " + mid + ")");
        }
    }

    /**
     * 4.5.7 (the owner: "very laggy to be on top"): a closed hold is hidden (ShipGrid.hidden), so no client changes the world's sea
     * under it as she sails (ShipDry.cover with it left out: nothing); her deck's open air is not; an open boat hides nothing; a hatch in
     * her deck (one plank taken out) or a pane of glass in her side shows her hold again.
     */
    static void hidden() {
        com.hexhaki.piece.ship.ShipPlans.Plan p = com.hexhaki.piece.ship.ShipPlans.pirate();
        ShipGrid g = planGrid(p);
        boolean[] opaque = new boolean[p.palette().length];
        for (int i = 1; i < opaque.length; i++) {
            opaque[i] = g.tight[i];
        }
        boolean[] hid = g.hidden(opaque);
        int mid = p.sz() / 2;
        int deck = com.hexhaki.piece.ship.ShipPlans.DECK;
        Check.that(hid[g.index(13, 2, mid)] && hid[g.index(13, 3, mid)], "her closed hold hidden");
        Check.that(!hid[g.index(13, deck + 1, mid + 2)] && !hid[g.index(13, deck, mid)], "her deck's air not, nor a block");
        ShipPhysics.World w = sea((x, z) -> 0);
        ShipPhysics s = new ShipPhysics(g, 1, 0);
        s.settle(w, 100, 63, 100);
        int[] all = {0};
        int[] left = {0};
        com.hexhaki.piece.ship.ShipDry.cover(s, 63.0, (x, y, z) -> all[0]++);
        com.hexhaki.piece.ship.ShipDry.cover(s, 63.0, hid, (x, y, z) -> left[0]++);
        Check.that(all[0] > 50 && left[0] == 0, "her hold's sea left as it is (" + all[0] + " blocks, " + left[0] + " changed)");
        ShipGrid boat = openBoat(5, 12, 2, PLANKS);
        boolean[] none = boat.hidden(new boolean[] {false, true, false, true, true});
        for (boolean h : none) {
            Check.that(!h, "an open boat hides nothing");
        }
        int[] hatch = p.cells().clone();
        hatch[g.index(13, deck, mid)] = 0;
        ShipGrid hatched = new ShipGrid(g.sx, g.sy, g.sz, hatch, g.block, g.mass, g.boxes, g.tight);
        Check.that(!hatched.hidden(opaque)[g.index(13, 2, mid)], "a hatch in her deck shows her hold");
        int[] paned = p.cells().clone();
        int side = 0;
        while (p.at(13, 2, side) == 0) {
            side++;
        }
        paned[g.index(13, 2, side)] = opaque.length; // a palette entry past the plan's: glass (not opaque)
        String[] pal = java.util.Arrays.copyOf(p.palette(), p.palette().length + 1);
        pal[pal.length - 1] = "minecraft:glass";
        ShipGrid windowed = planGrid(new com.hexhaki.piece.ship.ShipPlans.Plan(p.sx(), p.sy(), p.sz(), paned, pal, p.helm()));
        boolean[] glassOpaque = java.util.Arrays.copyOf(opaque, pal.length);
        Check.that(!windowed.hidden(glassOpaque)[g.index(13, 2, mid)], "a pane of glass in her side shows her hold");
    }

    /**
     * 4.5.8 (the owner: "Pirates and Marines will fight eachother if 2 ships cross paths"): ShipDuel's sums. Her course: within the band
     * abeam of her foe and a little in; farther, toward it; nearer, a little away; on the side that runs her foe's way. A shot laid by
     * ShipDuel.elevation passes where it was laid, near or far, over or under the muzzle; out of reach is NaN. A leap starts and ends
     * where asked, its top LEAP_HEIGHT over the middle. Two ships of the plans dueling for three minutes by these sums (ShipPhysics,
     * NpcShips.rudder): their hulls never meet, and they end near enough to board.
     */
    static void duels() {
        double bearing = 0.4;
        double[] to = {Math.cos(bearing), -Math.sin(bearing)};
        for (double yaw : new double[] {-2.0, 0.0, 1.0, 3.0}) {
            for (double[] dc : new double[][] {{25.0, Math.sin(com.hexhaki.piece.ship.ShipDuel.CLOSING)}, {50.0, Math.cos(Math.PI / 4.0)},
                {10.0, -Math.sin(com.hexhaki.piece.ship.ShipDuel.CLOSING)}}) {
                double c = com.hexhaki.piece.ship.ShipDuel.course(bearing, yaw, dc[0], Double.NaN);
                double dot = Math.cos(c) * to[0] + -Math.sin(c) * to[1];
                Check.near(dot, dc[1], 1.0E-9, "her course against her foe at " + dc[0]);
            }
        }
        for (double foeWay : new double[] {bearing + Math.PI / 2.0, bearing - Math.PI / 2.0}) {
            double c = com.hexhaki.piece.ship.ShipDuel.course(bearing, foeWay + Math.PI, 25.0, foeWay);
            Check.that(Math.abs(Math.IEEEremainder(c - foeWay, Math.PI * 2.0)) < Math.PI / 2.0, "she runs her foe's way, not her own");
        }
        Check.that(Double.isNaN(com.hexhaki.piece.ship.ShipDuel.way(0.2, 0.1)), "a still foe has no way");
        Check.near(com.hexhaki.piece.ship.ShipDuel.way(3.0, 0.0), 0.0, 1.0E-9, "a foe going +X: yaw 0");
        for (double d = 6.0; d <= 60.0; d += 3.0) {
            for (double rise : new double[] {-4.0, -1.0, 0.0, 2.0}) {
                double e = com.hexhaki.piece.ship.ShipDuel.elevation(d, rise);
                Check.that(!Double.isNaN(e) && e >= com.hexhaki.piece.ship.CannonAim.LOW - 1.0E-9 && e <= com.hexhaki.piece.ship.CannonAim.HIGH,
                    "laid within the barrel's elevation at " + d);
                double h = com.hexhaki.piece.ship.ShipDuel.heightAt(e, d);
                Check.that(Math.abs(h - rise) < 0.05 || e <= com.hexhaki.piece.ship.CannonAim.LOW + 1.0E-9 && h > rise,
                    "the shot passes where laid (" + d + ", " + rise + "): " + h);
            }
            Check.that(com.hexhaki.piece.ship.ShipDuel.flight(0.05, d + 3.0) >= com.hexhaki.piece.ship.ShipDuel.flight(0.05, d),
                "farther takes longer");
        }
        Check.that(Double.isNaN(com.hexhaki.piece.ship.ShipDuel.elevation(400.0, 0.0)), "out of reach");
        double[] a = {0, 64, 0};
        double[] b = {12, 66, 4};
        double[] mid = com.hexhaki.piece.ship.ShipDuel.leap(a, b, 0.5);
        Check.near(com.hexhaki.piece.ship.ShipDuel.leap(a, b, 0.0)[1], 64.0, 1.0E-9, "a leap starts where it starts");
        Check.near(com.hexhaki.piece.ship.ShipDuel.leap(a, b, 1.0)[0], 12.0, 1.0E-9, "and ends where it ends");
        Check.near(mid[1], 65.0 + com.hexhaki.piece.ship.ShipDuel.LEAP_HEIGHT, 1.0E-9, "its top over the middle");
        // the two plans dueling
        ShipPhysics.World w = sea((x, z) -> 0);
        ShipPhysics p = new ShipPhysics(planGrid(com.hexhaki.piece.ship.ShipPlans.pirate()), 1, 0);
        ShipPhysics m = new ShipPhysics(planGrid(com.hexhaki.piece.ship.ShipPlans.marine()), 1, 0);
        p.settle(w, 100, 63, 100);
        m.settle(w, 150, 63, 130);
        p.yaw = 0.3;
        m.yaw = 2.6;
        int[] met = new int[4];
        ShipPhysics[] two = {p, m};
        for (int t = 0; t < 3600; t++) {
            for (int k = 0; k < 2; k++) {
                ShipPhysics me = two[k];
                ShipPhysics foe = two[1 - k];
                if (t % 20 == 0) {
                    double c = com.hexhaki.piece.ship.ShipDuel.course(com.hexhaki.piece.ship.ShipDuel.bearing(foe.x - me.x, foe.z - me.z), me.yaw,
                        Math.hypot(foe.x - me.x, foe.z - me.z), com.hexhaki.piece.ship.ShipDuel.way(foe.vx, foe.vz));
                    me.rudder = com.hexhaki.piece.ship.NpcShips.rudder(c, me.yaw);
                    me.throttle = 0.45;
                }
                me.step(w, 0.05);
            }
            if (t % 5 == 0 && Math.hypot(p.x - m.x, p.z - m.z) < 32.0) {
                Check.that(ShipPhysics.meeting(p, m, met) == 0, "dueling, their hulls never meet (tick " + t + ")");
            }
        }
        Check.that(Math.hypot(p.x - m.x, p.z - m.z) <= com.hexhaki.piece.ship.ShipDuel.BOARD, "near enough to board in the end");
    }

    /**
     * 4.6.1 (the owner's choice, "Real blocks when anchored"): coming to anchor she swings to the nearest quarter (ship/Mooring) without
     * passing it, within 66 ticks from anywhere, and lies square then; her heading (NpcShips.heading) is where her bow points whatever
     * axis of her grid it lies along (a ship weighed from anchor: her helm's); a free deck spot (NpcShips.deckSpot) is a deck block with
     * room over it, on her as built and on her grid turned a quarter (as weighed from anchor).
     */
    static void anchoring() {
        java.util.Random rnd = new java.util.Random(3);
        for (int i = 0; i < 200; i++) {
            double yaw = rnd.nextDouble() * 12.0 - 6.0;
            double q = com.hexhaki.piece.ship.Mooring.quarter(yaw);
            int ticks = 0;
            while (!com.hexhaki.piece.ship.Mooring.square(yaw) && ticks < 200) {
                double before = Math.abs(Math.IEEEremainder(q - yaw, Math.PI * 2.0));
                yaw = com.hexhaki.piece.ship.Mooring.swing(yaw);
                Check.that(Math.abs(Math.IEEEremainder(q - yaw, Math.PI * 2.0)) <= before + 1.0E-12, "she swings toward her quarter, never past it");
                ticks++;
            }
            Check.that(ticks <= 66, "square within 66 ticks (" + ticks + ")");
        }
        ShipGrid g = planGrid(com.hexhaki.piece.ship.ShipPlans.pirate());
        for (double[] bow : new double[][] {{1, 0}, {0, -1}, {-1, 0}, {0, 1}}) {
            ShipPhysics p = new ShipPhysics(g, bow[0], bow[1]);
            for (double yaw : new double[] {0.0, 0.7, -2.0, 3.0}) {
                p.yaw = yaw;
                double h = com.hexhaki.piece.ship.NpcShips.heading(p);
                double[] b = p.bow();
                Check.near(Math.cos(h), b[0], 1.0E-9, "her heading is her bow's way (x)");
                Check.near(-Math.sin(h), b[1], 1.0E-9, "her heading is her bow's way (z)");
            }
        }
        // her grid as built, and turned a quarter (x and z swapped: a ship weighed from anchor lies along the other axis)
        int[] turned = new int[g.cells.length];
        for (int y = 0; y < g.sy; y++) {
            for (int z = 0; z < g.sz; z++) {
                for (int x = 0; x < g.sx; x++) {
                    turned[z + g.sz * (x + g.sx * y)] = g.cells[g.index(x, y, z)];
                }
            }
        }
        ShipGrid t = new ShipGrid(g.sz, g.sy, g.sx, turned, g.block, g.mass, g.boxes, g.tight);
        for (ShipGrid grid : new ShipGrid[] {g, t}) {
            for (int pick = 0; pick < 40; pick++) {
                double[] spot = com.hexhaki.piece.ship.NpcShips.deckSpot(grid, pick * 7);
                Check.that(spot != null, "a free place on her deck");
                int x = (int) Math.floor(spot[0]);
                int y = (int) Math.floor(spot[1]);
                int z = (int) Math.floor(spot[2]);
                Check.that(grid.solid(x, y - 1, z) && !grid.solid(x, y, z) && !grid.solid(x, y + 1, z), "on a block of her deck, room over it");
            }
        }
    }

    /** 4.5.6: a side's ship steered by NpcShips.rudder comes round to her course (either way, across the half turn) and holds it. */
    static void steers() {
        ShipPhysics.SWELL = 0.0;
        for (double turn : new double[] {1.2, -1.2, 3.0, -3.0}) {
            ShipGrid g = openBoat(5, 12, 2, PLANKS);
            ShipPhysics s = new ShipPhysics(g, 1, 0);
            ShipPhysics.World w = sea((x, z) -> 0);
            s.settle(w, 100, 63, 100);
            double course = Math.IEEEremainder(s.yaw + turn, Math.PI * 2.0);
            for (int t = 0; t < 1600; t++) {
                s.rudder = com.hexhaki.piece.ship.NpcShips.rudder(course, s.yaw);
                s.throttle = 0.45;
                s.step(w, 0.05);
            }
            double err = Math.abs(Math.IEEEremainder(course - s.yaw, Math.PI * 2.0));
            Check.that(err < 0.15, "steered round " + turn + " to her course (" + err + " off)");
        }
        ShipPhysics.SWELL = 0.12;
    }
}
