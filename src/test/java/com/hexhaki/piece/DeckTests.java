package com.hexhaki.piece;

import com.hexhaki.piece.fleet.Aboard;
import com.hexhaki.piece.fleet.DeckMover;
import com.hexhaki.piece.fleet.DeckSolver;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.MiniJson;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipFile;

/**
 * 4.9.5: walking on the owner's ships (the fleet plan's deck tests, all of which must hold before anything else: "No glitches, no mobs
 * flying on top of the ship. No, normal walking on top of the ship at all times"). Every test drives a simulated body exactly as
 * Minecraft 1.20.1 moves a living entity (LivingEntity.travel: its input along its heading, 0.1 a tick on the ground and 0.13
 * sprinting, 0.02 in the air; the move through Entity.collide, here through fleet/DeckMover as the game's hook does; a held axis
 * zeroed, a fall held zeroed; gravity 0.08 and x0.98; friction x0.546 on the ground and x0.91 in the air; a jump 0.42, +0.2 ahead
 * sprinting) on both ships as they sail and turn, carried with her each tick as fleet/Decks carries everyone aboard, in both orders the
 * game can tick them (the ship first or the body first). Each tick it checks: nobody inside a wall (deeper than a touch), nobody on
 * the ground over nothing of hers (standing on air above the hull), nobody sunk into a deck; standing still, no drift in her frame.
 */
public final class DeckTests {
    private DeckTests() {
    }

    static final String ZIP = "input/fleet/HexPiece_Modular_Fleet.zip";

    static ShipType load(String id) throws Exception {
        try (ZipFile zip = new ZipFile(ZIP)) {
            String json = new String(zip.getInputStream(zip.getEntry("HexPiece_Fleet/definitions/" + id + ".json")).readAllBytes(),
                StandardCharsets.UTF_8);
            return ShipTypes.parse(id, json);
        }
    }

    /** A ship's motion over the test: sailing ahead at {@code speed} blocks a tick and turning {@code turn} degrees a tick. */
    static final class Ship {
        final ShipType type;
        final Frame now = new Frame();
        final Frame before = new Frame();
        final int id;
        double speed;
        double turn;
        double heave;
        int tick;

        Ship(ShipType type, int id, double x, double y, double z, double yawDeg) {
            this.type = type;
            this.id = id;
            this.now.set(x, y, z, Math.toRadians(yawDeg));
            this.before.set(this.now);
        }

        void advance() {
            this.before.set(this.now);
            this.tick++;
            double h = this.now.yaw;
            this.now.x += -Math.sin(h) * this.speed;
            this.now.z += Math.cos(h) * this.speed;
            this.now.yaw += Math.toRadians(this.turn);
            // a gentle bob (her buoyancy's), so the carry's up and down is tested too
            this.now.y = this.before.y + this.heave * (Math.sin(this.tick * 0.2) - Math.sin((this.tick - 1) * 0.2));
        }

        DeckMover.Hull hull() {
            return new DeckMover.Hull(this.type, this.now, this.id);
        }
    }

    /** A living entity as Minecraft moves it. */
    static final class Body {
        double x;
        double y;
        double z;
        double vx;
        double vy;
        double vz;
        double yaw;
        boolean onGround;
        final double w;
        final double h;
        final double step;
        int aboard = -1;
        int standingOn = -1;
        /** Ticks in a row it has been on the ground over nothing. */
        int overNothing;
        /** Its own ticks since placed (the inputs' clock). */
        int age;

        Body(double w, double h, double step) {
            this.w = w;
            this.h = h;
            this.step = step;
        }
    }

    static final DeckMover MOVER = new DeckMover();
    static final DeckSolver SOLVER = new DeckSolver();
    static final double[] A = new double[3];
    static final double[] B = new double[3];

    /** The world under the ships: open sea (water is no solid); a dock of blocks can be added as a box. */
    static double dockTop = Double.NaN;
    static double dockX0;
    static double dockX1;
    static double dockZ0;
    static double dockZ1;

    static void place(Body b, Ship s, double lx, double ly, double lz, double localYawDeg) {
        s.now.toWorld(lx, ly, lz, A);
        b.x = A[0];
        b.y = A[1];
        b.z = A[2];
        b.yaw = Math.toDegrees(s.now.yaw) + localYawDeg;
        b.vx = 0.0;
        b.vy = -0.0784; // a resting body's: (0 - 0.08) x 0.98 each tick, held by the ground
        b.vz = 0.0;
        b.onGround = true;
        b.aboard = s.id;
        b.standingOn = s.id;
        b.age = 0;
    }

    /** The nearest free spot of her floor at height {@code y} to (x, z) for a box (half w, height h): nothing in it, her floor under. */
    static double[] free(ShipType t, double x, double y, double z, double w, double h) {
        for (double r = 0.0; r <= 4.0; r += 0.25) {
            int n = r == 0.0 ? 1 : (int) Math.ceil(2 * Math.PI * r / 0.25);
            for (int k = 0; k < n; k++) {
                double px = x + r * Math.cos(2 * Math.PI * k / n);
                double pz = z + r * Math.sin(2 * Math.PI * k / n);
                if (SOLVER.penetration(t, px, y, pz, w, h) <= 0.0 && Math.abs(SOLVER.floorUnder(t, px, y, pz, w, 0.01) - y) < 1e-9) {
                    return new double[] {px, y, pz};
                }
            }
        }
        throw new AssertionError("FAILED: no free spot of " + t.id + "'s floor near (" + x + ", " + y + ", " + z + ")");
    }

    static double[] local(Body b, Ship s) {
        double[] l = new double[3];
        s.now.toLocal(b.x, b.y, b.z, l);
        return l;
    }

    static DeckMover.Hull[] hulls(Ship[] ships) {
        DeckMover.Hull[] h = new DeckMover.Hull[ships.length];
        for (int i = 0; i < ships.length; i++) {
            h[i] = ships[i].hull();
        }
        return h;
    }

    /** The ships' tick: each moves, and carries whoever is aboard (fleet/Decks.carry), handing over its motion as one comes or goes. */
    static void shipsTick(Ship[] ships, Body[] bodies) {
        for (Ship s : ships) {
            s.advance();
        }
        DeckMover.Hull[] before = new DeckMover.Hull[ships.length];
        for (int i = 0; i < ships.length; i++) {
            before[i] = new DeckMover.Hull(ships[i].type, ships[i].before, ships[i].id);
        }
        for (Body b : bodies) {
            int i = Aboard.find(before, ships.length, b.x, b.y, b.z, b.w, b.standingOn, A);
            int was = b.aboard;
            if (i >= 0) {
                Ship s = ships[i];
                if (was != s.id) {
                    // comes aboard: her deck's motion off its own
                    Aboard.deckVelocity(s.before, s.now, b.x, b.y, b.z, A, B);
                    b.vx -= B[0];
                    b.vz -= B[2];
                }
                Frame.carry(s.before, s.now, b.x, b.y, b.z, A, B);
                b.x = B[0];
                b.y = B[1];
                b.z = B[2];
                b.yaw += Frame.turnDegrees(s.before, s.now);
                b.aboard = s.id;
            } else if (was >= 0) {
                for (Ship s : ships) {
                    if (s.id == was) {
                        Aboard.deckVelocity(s.before, s.now, b.x, b.y, b.z, A, B);
                        b.vx += B[0];
                        b.vz += B[2];
                    }
                }
                b.aboard = -1;
            }
        }
    }

    /** One tick of a body's own movement (LivingEntity.travel and Entity.move, with the hook). */
    static void bodyTick(Body b, Ship[] ships, double forward, double strafe, boolean jump, boolean sprint) {
        if (jump && b.onGround) {
            b.vy = 0.42;
            if (sprint) {
                double r = Math.toRadians(b.yaw);
                b.vx += -Math.sin(r) * 0.2;
                b.vz += Math.cos(r) * 0.2;
            }
        }
        double speed = b.onGround ? (sprint ? 0.13 : 0.1) : (sprint ? 0.026 : 0.02);
        double f = forward * 0.98;
        double s = strafe * 0.98;
        double len = f * f + s * s;
        if (len >= 1e-7) {
            if (len > 1.0) {
                len = Math.sqrt(len);
                f /= len;
                s /= len;
            }
            f *= speed;
            s *= speed;
            double r = Math.toRadians(b.yaw);
            double sin = Math.sin(r);
            double cos = Math.cos(r);
            b.vx += s * cos - f * sin;
            b.vz += f * cos + s * sin;
        }
        move(b, ships, b.vx, b.vy, b.vz);
        b.vy = (b.vy - 0.08) * 0.98;
        double fr = b.onGround ? 0.6 * 0.91 : 0.91;
        b.vx *= fr;
        b.vz *= fr;
    }

    /** Entity.move with the hook: her solids (DeckMover), then the world's (the dock, if any), the flags and the velocity after. */
    static void move(Body b, Ship[] ships, double mx, double my, double mz) {
        DeckMover.Hull[] hulls = hulls(ships);
        MOVER.collide(hulls, hulls.length, b.x, b.y, b.z, b.w, b.h, mx, my, mz, b.onGround, b.step);
        double rx = MOVER.mx;
        double ry = MOVER.my;
        double rz = MOVER.mz;
        if (!Double.isNaN(dockTop) && ry < 0 && b.x + b.w > dockX0 && b.x - b.w < dockX1 && b.z + b.w > dockZ0 && b.z - b.w < dockZ1
            && b.y >= dockTop - 1e-7 && b.y + ry < dockTop) {
            ry = dockTop - b.y;
        }
        b.x += rx;
        b.y += ry;
        b.z += rz;
        boolean hx = Math.abs(mx - rx) > 1e-5;
        boolean hz = Math.abs(mz - rz) > 1e-5;
        boolean vertical = my != ry;
        b.onGround = vertical && my < 0.0;
        b.standingOn = b.onGround && MOVER.landed ? MOVER.landedOn : -1;
        if (MOVER.hits > 0) {
            // the hook's velocity after a wall of hers (Decks, at Entity.move's end): only the part into the wall taken out
            MOVER.slideVelocity(mx, mz, A);
            b.vx = A[0];
            b.vz = A[1];
        } else {
            if (hx) {
                b.vx = 0.0;
            }
            if (hz) {
                b.vz = 0.0;
            }
        }
        if (vertical) {
            b.vy = 0.0;
        }
    }

    /** The checks every tick: no one in a wall, on the ground only on something of hers (or the dock), not sunk into a deck. */
    static void sound(Body b, Ship[] ships, String what) {
        sound(b, ships, what, true);
    }

    static void sound(Body b, Ship[] ships, String what, boolean ground) {
        for (Ship s : ships) {
            double[] l = local(b, s);
            double pen = SOLVER.penetration(s.type, l[0], l[1], l[2], b.w, b.h);
            Check.that(pen <= DeckSolver.TOUCH * 2, what + ": inside " + s.type.id + "'s solid by " + pen + " at " + fmt(l));
        }
        if (!ground) {
            return;
        }
        if (b.onGround) {
            boolean on = false;
            for (Ship s : ships) {
                double[] l = local(b, s);
                double top = SOLVER.floorUnder(s.type, l[0], l[1], l[2], b.w, 0.01);
                on |= !Double.isNaN(top) && Math.abs(top - l[1]) < 0.01;
            }
            on |= !Double.isNaN(dockTop) && Math.abs(b.y - dockTop) < 1e-6;
            // the tick it walks off an edge it is still on the ground, as in Minecraft (the fall is met before the step across); a second
            // tick would be standing on air
            b.overNothing = on ? 0 : b.overNothing + 1;
            if (b.overNothing > 1) {
                double[] l = local(b, ships[0]);
                Check.that(false, what + ": on the ground over nothing (standing on air) at " + fmt(l));
            }
        } else {
            b.overNothing = 0;
        }
    }

    static String fmt(double[] l) {
        return String.format("(%.3f, %.3f, %.3f)", l[0], l[1], l[2]);
    }

    interface Input {
        /** forward, strafe, jump (1 or 0), sprint (1 or 0) at a body's own tick (since placed). */
        double[] at(int tick, Body b);
    }

    /** Runs {@code ticks} ticks of ships and bodies, the ships first if {@code shipFirst}, checking each tick. */
    static void run(Ship[] ships, Body[] bodies, Input[] inputs, int ticks, boolean shipFirst, String what) {
        for (int t = 0; t < ticks; t++) {
            if (shipFirst) {
                shipsTick(ships, bodies);
            }
            for (int i = 0; i < bodies.length; i++) {
                double[] in = inputs[i].at(bodies[i].age++, bodies[i]);
                bodyTick(bodies[i], ships, in[0], in[1], in[2] > 0.5, in[3] > 0.5);
                sound(bodies[i], ships, what + " tick " + t);
            }
            if (!shipFirst) {
                shipsTick(ships, bodies);
                for (Body b : bodies) {
                    sound(b, ships, what + " tick " + t + " (carried)", false);
                }
            }
        }
    }

    static Body player() {
        return new Body(0.3, 1.8, 0.6);
    }

    static final Input STILL = (t, b) -> new double[] {0, 0, 0, 0};

    /** Standing still on her deck: at anchor, sailing straight, and turning at full rate while sailing: no drift, always standing. */
    static void standing(ShipType type) {
        double[][] motions = {{0, 0, 0}, {0.45, 0, 0.05}, {0.35, 2.5, 0.05}, {0.0, -3.0, 0.0}};
        for (double[] m : motions) {
            for (boolean shipFirst : new boolean[] {true, false}) {
                Ship s = new Ship(type, 1, 100.0, 62.9, -40.0, 37.0);
                s.speed = m[0];
                s.turn = m[1];
                s.heave = m[2];
                double[][] spots = {{0, type.deckY, -12}, {3.5, type.deckY, 5}, {-4, 2.28, -9}, {2, -0.95, 12}};
                for (double[] spot : spots) {
                    Body b = player();
                    place(b, s, spot[0], spot[1], spot[2], 20.0);
                    // settle a tick, then watch
                    run(new Ship[] {s}, new Body[] {b}, new Input[] {STILL}, 1, shipFirst, "settle");
                    double[] start = local(b, s);
                    String what = type.id + " standing at " + fmt(spot) + " speed " + m[0] + " turn " + m[1] + (shipFirst ? " ship first" : " body first");
                    for (int t = 0; t < 200; t++) {
                        run(new Ship[] {s}, new Body[] {b}, new Input[] {STILL}, 1, shipFirst, what);
                        Check.that(b.onGround, what + ": off the ground at tick " + t);
                    }
                    double[] end = local(b, s);
                    double drift = Math.hypot(Math.hypot(end[0] - start[0], end[1] - start[1]), end[2] - start[2]);
                    Check.that(drift < 1e-6, what + ": drifted " + drift + " in her frame");
                }
            }
        }
    }

    /** Walking and sprinting every way across her weather deck while she turns: never in a wall, never on air, always on her deck. */
    static void walking(ShipType type) {
        int[] overboard = {0};
        for (boolean sprint : new boolean[] {false, true}) {
            for (int dir = 0; dir < 8; dir++) {
                for (boolean shipFirst : new boolean[] {true, false}) {
                    Ship s = new Ship(type, 1, -20.0, 62.9, 300.0, -71.0);
                    s.speed = 0.4;
                    s.turn = 2.0;
                    s.heave = 0.04;
                    Body b = player();
                    place(b, s, 0.0, type.deckY, 6.0, dir * 45.0);
                    final boolean sp = sprint;
                    int[] offGround = {0};
                    Input in = (t, body) -> new double[] {1, 0, 0, sp ? 1 : 0};
                    String what = type.id + " walking dir " + dir + (sprint ? " sprinting" : "") + (shipFirst ? " ship first" : " body first");
                    for (int t = 0; t < 120 && b.aboard == s.id; t++) {
                        run(new Ship[] {s}, new Body[] {b}, new Input[] {in}, 1, shipFirst, what);
                        double[] l = local(b, s);
                        // her lowest floor holds anyone in her (no move can pass a floor: the fall is swept against every top)
                        Check.that(b.aboard != s.id || l[1] > -0.95 - 1e-6, what + ": below her hold's floor at " + fmt(l));
                        if (!b.onGround && Math.abs(l[1] - type.deckY) < 1e-6) {
                            offGround[0]++;
                        }
                    }
                    if (b.aboard != s.id) {
                        overboard[0]++;
                    }
                    Check.that(offGround[0] == 0, what + ": lost the ground walking on her flat deck " + offGround[0] + " times (jitter)");
                }
            }
        }
        // 5.0.1: her rails hold every walk (never stepped onto; the owner's new rails are under a step: they went over 18 of 64 ways)
        Check.that(overboard[0] == 0, type.id + ": her rails held every walk (" + overboard[0] + " of 32 went over)");
    }

    /** Up and down her two central stairs while she turns at full rate: from the hold to the berth deck and on to the weather deck. */
    static void stairs(ShipType type) {
        for (boolean shipFirst : new boolean[] {true, false}) {
            for (double turn : new double[] {0.0, 2.5, -2.5}) {
                Ship s = new Ship(type, 1, 0.0, 62.9, 0.0, 10.0);
                s.speed = 0.3;
                s.turn = turn;
                s.heave = 0.04;
                String what = type.id + " stairs turn " + turn + (shipFirst ? " ship first" : " body first");
                // up: the hold's stair (aft, +Z) from the hold to the berth deck, then the next stair up to the weather deck
                Body b = player();
                place(b, s, 0.0, -0.95, 1.2, 180.0); // facing aft: local yaw 180 faces +Z (her forward is -Z)
                Input aft = (t, body) -> new double[] {1, 0, 0, 0};
                int reached = -1;
                for (int t = 0; t < 80 && reached < 0; t++) {
                    run(new Ship[] {s}, new Body[] {b}, new Input[] {aft}, 1, shipFirst, what + " up the hold stair");
                    double[] l = local(b, s);
                    if (l[1] > 2.27 && l[2] > 8.0) {
                        reached = t;
                    }
                }
                Check.that(reached >= 0, what + ": did not climb from the hold to the berth deck (at " + fmt(local(b, s)) + ")");
                // the upper stair starts at z -4 on the berth deck and climbs aft to the weather deck
                place(b, s, 0.0, 2.28, -5.0, 180.0);
                reached = -1;
                for (int t = 0; t < 80 && reached < 0; t++) {
                    run(new Ship[] {s}, new Body[] {b}, new Input[] {aft}, 1, shipFirst, what + " up the berth stair");
                    double[] l = local(b, s);
                    if (Math.abs(l[1] - type.deckY) < 1e-3 && l[2] > 2.5) {
                        reached = t;
                    }
                }
                Check.that(reached >= 0, what + ": did not climb from the berth deck to the weather deck (at " + fmt(local(b, s)) + ")");
                // down: from the weather deck aft of the hatch, walking forward (-Z) down into the companionway to the berth deck
                place(b, s, 0.0, type.deckY, 3.0, 0.0);
                Input fwd = (t, body) -> new double[] {1, 0, 0, 0};
                reached = -1;
                for (int t = 0; t < 90 && reached < 0; t++) {
                    run(new Ship[] {s}, new Body[] {b}, new Input[] {fwd}, 1, shipFirst, what + " down the stair");
                    double[] l = local(b, s);
                    if (Math.abs(l[1] - 2.28) < 1e-3 && l[2] < -4.5) {
                        reached = t;
                    }
                }
                Check.that(reached >= 0, what + ": did not come down to the berth deck (at " + fmt(local(b, s)) + ")");
            }
        }
    }

    /** Through the cabin's doorway (2.1 wide, 2.72 high) and the bulkheads' doors; a jamb holds anyone off the door's line. */
    static void doors(ShipType type) {
        Ship s = new Ship(type, 1, 50.0, 62.9, 50.0, 123.0);
        s.speed = 0.35;
        s.turn = 1.5;
        Input aft = (t, body) -> new double[] {1, 0, 0, 0};
        Body b = player();
        double doorZ = 0;
        for (var p : type.solids) {
            if (p.id.startsWith("captain_quarters/door lintel")) {
                doorZ = p.cz;
            }
        }
        Check.that(doorZ > 0, type.id + ": has a cabin door lintel");
        // in beside her helm's binnacle (on her centre line before the door): the doorway is 2.1 wide
        place(b, s, 0.65, type.deckY, doorZ - 1.0, 180.0);
        boolean in = false;
        for (int t = 0; t < 60 && !in; t++) {
            run(new Ship[] {s}, new Body[] {b}, new Input[] {aft}, 1, true, type.id + " into the cabin");
            in = local(b, s)[2] > doorZ + 1.5;
        }
        Check.that(in, type.id + ": did not walk through the cabin's doorway (at " + fmt(local(b, s)) + ")");
        // off the door's line, the jamb holds
        place(b, s, 2.0, type.deckY, doorZ - 1.0, 180.0);
        for (int t = 0; t < 60; t++) {
            run(new Ship[] {s}, new Body[] {b}, new Input[] {aft}, 1, true, type.id + " into the jamb");
        }
        Check.that(local(b, s)[2] < doorZ, type.id + ": walked through the cabin's wall");
    }

    /** Jumping on her deck: straight up lands where it rose (in her frame) while she sails and turns; a sprint jump lands ahead. */
    static void jumping(ShipType type) {
        for (boolean shipFirst : new boolean[] {true, false}) {
            Ship s = new Ship(type, 1, 0.0, 62.9, 0.0, 0.0);
            s.speed = 0.45;
            s.turn = 2.0;
            s.heave = 0.04;
            Body b = player();
            double[] spot = free(type, 1.0, type.deckY, -10.0, b.w, b.h);
            place(b, s, spot[0], spot[1], spot[2], 90.0);
            run(new Ship[] {s}, new Body[] {b}, new Input[] {STILL}, 2, shipFirst, "settle");
            double[] start = local(b, s);
            b.age = 0;
            Input hop = (t, body) -> new double[] {0, 0, t == 0 ? 1 : 0, 0};
            boolean left = false;
            for (int t = 0; t < 30; t++) {
                run(new Ship[] {s}, new Body[] {b}, new Input[] {hop}, 1, shipFirst, type.id + " jump");
                left |= !b.onGround;
            }
            double[] end = local(b, s);
            Check.that(left && b.onGround, type.id + ": jumped and landed");
            Check.near(Math.hypot(end[0] - start[0], end[2] - start[2]), 0.0, 1e-6, type.id + " lands where it jumped (her frame)");
            Check.near(end[1], type.deckY, 1e-6, type.id + " lands on the deck");
            Input run = (t, body) -> new double[] {1, 0, t == 10 ? 1 : 0, 1};
            // forward along her deck from amidships, clear of her fittings
            spot = free(type, -1.0, type.deckY, 2.0, b.w, b.h);
            place(b, s, spot[0], spot[1], spot[2], 0.0);
            run(new Ship[] {s}, new Body[] {b}, new Input[] {run}, 30, shipFirst, type.id + " sprint jump");
            Check.that(local(b, s)[2] < spot[2] - 4.0, type.id + ": a sprint jump forward went forward in her frame");
        }
    }

    /** Coming aboard through the air (a leap from a dock onto her deck as she passes) and landing; and falling from her rigging. */
    static void landing(ShipType type) {
        Ship s = new Ship(type, 1, 0.0, 62.9, 0.0, 90.0); // heading -X... yaw 90 faces -X
        s.speed = 0.3;
        s.turn = 0.0;
        Body b = player();
        // over her deck, three blocks up, still in the world (dropped from above): it comes aboard and lands
        s.now.toWorld(0.0, type.deckY + 3.0, -6.0, A);
        b.x = A[0];
        b.y = A[1];
        b.z = A[2];
        b.onGround = false;
        run(new Ship[] {s}, new Body[] {b}, new Input[] {STILL}, 40, true, type.id + " dropped aboard");
        Check.that(b.onGround && Math.abs(local(b, s)[1] - type.deckY) < 1e-6, type.id + ": landed on her deck from above");
        // from her mainmast's lower yard height: lands on the deck, not in it
        place(b, s, 1.2, 14.0, 3.0, 0.0);
        b.onGround = false;
        run(new Ship[] {s}, new Body[] {b}, new Input[] {STILL}, 60, false, type.id + " fall from the rigging");
        Check.that(b.onGround && Math.abs(local(b, s)[1] - type.deckY) < 1e-6, type.id + ": fell from aloft onto her deck");
    }

    /** Walking off her side through a gap in the rail (where her guns stand): it leaves her and falls clear, keeping her way. */
    static void overboard(ShipType type) {
        // 5.0.1: her rails are never stepped onto (Prism.rail): walking into her side stops at her rail all along her; a jump at it
        // goes over (leaving her on purpose), keeping her way
        int spots = 0;
        int jumped = 0;
        for (double z = type.minZ + 3; z < type.maxZ - 3; z += 0.5) {
            if (SOLVER.penetration(type, -2.0, type.deckY, z, 0.3, 1.8) > 0.0 || Double.isNaN(SOLVER.floorUnder(type, -2.0, type.deckY, z, 0.3, 0.01))) {
                continue; // not a free spot of her deck
            }
            spots++;
            for (boolean jump : new boolean[] {false, true}) {
                Ship s = new Ship(type, 1, 0.0, 62.9, 0.0, 0.0);
                s.speed = 0.3;
                Body b = player();
                place(b, s, -2.0, type.deckY, z, 90.0); // local yaw 90: facing her port (-X)
                Input port = (t, body) -> new double[] {1, 0, jump ? 1 : 0, 0};
                boolean out = false;
                String what = type.id + (jump ? " jumping" : " walking") + " overboard at z " + z;
                for (int t = 0; t < 80 && !out; t++) {
                    run(new Ship[] {s}, new Body[] {b}, new Input[] {port}, 1, true, what);
                    out = b.aboard < 0;
                }
                Check.that(jump || !out, type.id + ": walking into her port side at z " + z + " went over her rail");
                if (out) {
                    jumped++;
                    // it keeps going the way her deck was (no dead stop in the air): its speed along her course near hers
                    double along = -Math.sin(s.now.yaw) * b.vx + Math.cos(s.now.yaw) * b.vz;
                    Check.that(along > 0.15, type.id + ": leaving her it kept her way (" + along + ")");
                }
            }
        }
        // her rail is under a jump most of her length (only her cabins' walls and her bow and stern rise higher)
        Check.that(jumped * 2 > spots, type.id + ": a jump took one over her side at " + jumped + " of " + spots + " spots");
    }

    /** Two ships side by side (one turning against the other): standing and walking on one near the other, no one in either's walls. */
    static void twoShips(ShipType a, ShipType b2) {
        // her starboard (local +X) faces world -X at heading 0; the other lies there, her beam and a block and a half off, closing
        // and opening a little as she yaws (ships never meet: they are held apart by their own collision)
        Ship s1 = new Ship(a, 1, 0.0, 62.9, 0.0, 0.0);
        double beam = a.maxX - b2.minX + 1.5;
        Ship s2 = new Ship(b2, 2, -beam, 62.9, 0.0, 0.0);
        s1.speed = 0.3;
        s2.speed = 0.3;
        s2.turn = 0.02;
        for (boolean shipFirst : new boolean[] {true, false}) {
            Body b = player();
            double[] spot = free(a, a.maxX - 2.5, a.deckY, -2.0, b.w, b.h);
            place(b, s1, spot[0], spot[1], spot[2], 90.0);
            Input walk = (t, body) -> new double[] {t % 40 < 20 ? 1 : -1, 0, t % 40 == 19 ? 1 : 0, 0};
            run(new Ship[] {s1, s2}, new Body[] {b}, new Input[] {walk}, 100, shipFirst, "two ships");
            Check.that(b.aboard == 1, "two ships: still aboard hers");
            // and one on the other, walking to her rail facing the first
            Body c = player();
            spot = free(b2, b2.minX + 2.5, b2.deckY, 3.0, c.w, c.h);
            place(c, s2, spot[0], spot[1], spot[2], -90.0);
            run(new Ship[] {s1, s2}, new Body[] {c}, new Input[] {walk}, 100, shipFirst, "two ships, the other");
            Check.that(c.aboard == 2, "two ships: the other still aboard hers");
        }
    }

    /** Logging out on board and in again later: put back at the same place in her frame, standing on her at once. */
    static void relog(ShipType type) {
        Ship s = new Ship(type, 1, 0.0, 62.9, 0.0, 0.0);
        s.speed = 0.4;
        s.turn = 1.0;
        Body b = player();
        double[] spot = free(type, 3.0, 2.28, 10.0, b.w, b.h);
        place(b, s, spot[0], spot[1], spot[2], 0.0);
        run(new Ship[] {s}, new Body[] {b}, new Input[] {STILL}, 5, true, "before logout");
        double[] saved = local(b, s);
        for (int t = 0; t < 300; t++) {
            s.advance(); // she sails on without it
        }
        s.now.toWorld(saved[0], saved[1], saved[2], A);
        b.x = A[0];
        b.y = A[1];
        b.z = A[2];
        b.vx = 0;
        b.vy = 0;
        b.vz = 0;
        run(new Ship[] {s}, new Body[] {b}, new Input[] {STILL}, 3, true, "after login");
        Check.that(b.onGround && Math.abs(local(b, s)[1] - 2.28) < 1e-6, type.id + ": logged in standing where it left, on her berth deck");
    }

    /** Mobs of every size standing, walking and pushed about on her deck: carried, never in a wall, never flying over her. */
    static void mobs(ShipType type) {
        double[][] sizes = {{0.3, 1.95}, {0.45, 1.4}, {0.7, 0.9}, {0.2, 0.7}, {0.6995, 2.9}};
        for (double[] size : sizes) {
            Ship s = new Ship(type, 1, 0.0, 62.9, 0.0, 45.0);
            s.speed = 0.4;
            s.turn = 2.0;
            s.heave = 0.04;
            Body m = new Body(size[0], size[1], 0.6);
            double[] spot = free(type, -1.5, type.deckY, -6.0, m.w, m.h);
            place(m, s, spot[0], spot[1], spot[2], 0.0);
            Input wander = (t, body) -> {
                if (t == 30 || t == 70) {
                    body.vx += 0.6; // knocked aside
                    body.vy += 0.3;
                }
                return new double[] {t % 50 < 25 ? 0.7 : 0.0, t % 30 < 10 ? 0.5 : -0.3, 0, 0};
            };
            String what = type.id + " mob " + size[0] * 2 + "x" + size[1];
            run(new Ship[] {s}, new Body[] {m}, new Input[] {wander}, 150, true, what);
            Check.that(m.aboard == 1, what + ": still aboard");
            double[] l = local(m, s);
            Check.that(l[1] > -1.0, what + ": not under her decks");
        }
    }

    /** The definitions as the pack's own validation counts them, and every solid upright (an axis along her up). */
    static void definitions(ShipType type, int guns, int muzzles) throws Exception {
        Check.that(type.guns.size() == guns, type.id + " has " + guns + " guns");
        int m = 0;
        for (ShipType.Gun g : type.guns) {
            m += g.muzzles().size();
        }
        Check.that(m == muzzles, type.id + " has " + muzzles + " muzzles");
        try (ZipFile zip = new ZipFile(ZIP)) {
            String json = new String(zip.getInputStream(zip.getEntry("HexPiece_Fleet/docs/validation.json")).readAllBytes(),
                StandardCharsets.UTF_8);
            @SuppressWarnings("unchecked")
            Map<String, Object> v = (Map<String, Object>) ((Map<String, Object>) MiniJson.parse(json)).get(type.id);
            @SuppressWarnings("unchecked")
            Map<String, Object> bounds = (Map<String, Object>) v.get("rest_bounds_blocks");
            List<?> lo = (List<?>) bounds.get("min");
            List<?> hi = (List<?>) bounds.get("max");
            Check.that(type.minX >= (Double) lo.get(0) - 0.01 && type.maxX <= (Double) hi.get(0) + 0.01
                && type.minY >= (Double) lo.get(1) - 0.01 && type.maxY <= (Double) hi.get(1) + 0.01
                && type.minZ >= (Double) lo.get(2) - 0.01 && type.maxZ <= (Double) hi.get(2) + 0.01,
                type.id + "'s solids lie within the model's measured bounds");
            Check.that(((Double) v.get("guns")).intValue() == guns, type.id + " guns as validated");
        }
        Check.near(type.deckY, 5.58, 1e-3, type.id + "'s weather deck at 5.58 (Coordinates.md)");
        Check.that(type.inside(0, type.deckY, 0, 0) && !type.inside(type.maxX + 2, 0, 0, 0), type.id + ": aboard inside, not beside");
        // beside her at the waterline (in the sea) is not aboard; in her hold is
        Check.that(type.inside(0, -0.5, 0, 0) && !type.inside(type.halfWidth(0, 0) + 0.5, 0, 0, 0), type.id + ": her hold is hers, the sea beside not");
    }

    public static void main(String[] args) throws Exception {
        ShipType wyrm = load("vermilion_wyrm");
        ShipType breakwater = load("g8_breakwater");
        definitions(wyrm, 12, 12);
        definitions(breakwater, 16, 20);
        for (ShipType t : new ShipType[] {wyrm, breakwater}) {
            standing(t);
            walking(t);
            stairs(t);
            doors(t);
            jumping(t);
            landing(t);
            overboard(t);
            relog(t);
            mobs(t);
        }
        twoShips(wyrm, breakwater);
        Check.done("DeckTests");
    }
}
