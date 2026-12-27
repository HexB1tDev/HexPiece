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
package com.hexhaki.piece;

import com.hexhaki.piece.fleet.Aboard;
import com.hexhaki.piece.fleet.DeckMover;
import com.hexhaki.piece.fleet.DeckSolver;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.MiniJson;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.fleet.Prism;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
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

    public static ShipType load(String id) throws Exception {
        // 5.0.4: as the game loads her (the built jar's data/hexpiece/ships: the pack's definition with what the build adds, her rails'
        // collision for the hulls whose definitions lack it); the pack's own file only where no built jar is at hand
        if (ShipTypes.class.getResource("/data/hexpiece/ships/" + id + ".json") != null) {
            return ShipTypes.get(id);
        }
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

    /** 5.0.4: a free spot of the floor next under height {@code y} near (x, z): a deck under her weather deck, or her hold. */
    static double[] below(ShipType t, double x, double y, double z, double w, double h) {
        // 5.1.4: the next floor down with room to stand (a partition wall's top under the deck has none: the floor under it, then)
        double from = y;
        while (true) {
            double floor = SOLVER.floorUnder(t, x, from, z, w, 20.0);
            if (Double.isNaN(floor)) {
                throw new AssertionError("FAILED: no floor of " + t.id + " with room to stand under (" + x + ", " + y + ", " + z + ")");
            }
            try {
                return free(t, x, floor, z, w, h);
            } catch (AssertionError none) {
                from = floor - 0.02;
            }
        }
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
        // 5.8.3: whoever is not aboard a ship her own move has run her solids into is pushed out of them (fleet/Decks.shove: her server
        // tick for mobs, client/fleet/FleetClient.shoveLocal for the player), as Entity.move moves it (the other ships' solids and the
        // dock hold it), what it stands on kept
        for (Body b : bodies) {
            for (int i = 0; i < ships.length; i++) {
                Ship s = ships[i];
                if (b.aboard == s.id || !moved(s.before, s.now)) {
                    continue;
                }
                DeckMover.Hull[] hulls = hulls(ships);
                if (MOVER.pushOut(hulls, hulls.length, i, b.x, b.y, b.z, b.w, b.h, P)) {
                    shove(b, ships, s.id, P[0], P[1], P[2]);
                    shoves++;
                }
            }
        }
    }

    static final double[] P = new double[3];
    /** 5.8.3: how many pushes out of a hull the ships' ticks have made (the tests' count that the case was met). */
    static long shoves;

    /** 5.8.3: whether a ship moved over a tick (her place, height or heading: her server tick pushes only when she moved). */
    static boolean moved(Frame a, Frame b) {
        return a.x != b.x || a.y != b.y || a.z != b.z || a.yaw != b.yaw;
    }

    /**
     * 5.8.3: Entity.move(SHULKER_BOX) of a push out of a hull (fleet/Decks.shove): the other ships' solids (hers, ship id {@code from},
     * left out: DeckState.shoveFrom) and the dock's, Minecraft's velocity after a held axis and the hook's after a wall of theirs; on the
     * ground and what it stands on as before the push (restored by the shove).
     */
    static void shove(Body b, Ship[] ships, int from, double mx, double my, double mz) {
        DeckMover.Hull[] all = hulls(ships);
        DeckMover.Hull[] hulls = new DeckMover.Hull[all.length];
        int n = 0;
        for (DeckMover.Hull hull : all) {
            if (hull.id() != from) {
                hulls[n++] = hull;
            }
        }
        MOVER.collide(hulls, n, b.x, b.y, b.z, b.w, b.h, mx, my, mz, b.onGround, b.step);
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
        if (MOVER.hits > 0) {
            MOVER.slideVelocity(b.vx, b.vz, A); // (the dock holds only a fall: across, her solids' move is the whole move)
            b.vx = A[0];
            b.vz = A[1];
        } else {
            if (Math.abs(mx - rx) > 1e-5) {
                b.vx = 0.0;
            }
            if (Math.abs(mz - rz) > 1e-5) {
                b.vz = 0.0;
            }
        }
        if (my != ry) {
            b.vy = 0.0;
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
                // 5.0.4: on every hull: the flagships' four (weather deck fore and aft, berth deck, hold), on the others two spots of her
                // deck and two below it
                double[][] spots = type.deckY > 5.0 && !type.design ? new double[][] {{0, type.deckY, -12}, {3.5, type.deckY, 5}, {-4, 2.28, -9}, {2, -0.95, 12}}
                    : new double[][] {free(type, 0.0, type.deckY, type.minZ * 0.5, 0.3, 1.8), free(type, type.maxX * 0.5, type.deckY, type.maxZ * 0.3, 0.3, 1.8),
                        below(type, -type.maxX * 0.4, type.deckY - 0.3, type.minZ * 0.3, 0.3, 1.8), below(type, -1.0, type.deckY - 0.3, type.maxZ * 0.35, 0.3, 1.8)};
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

    /**
     * 5.0.4: up and down every stair flight she has (found from her treads: each a step above the one before and next to it along her
     * length), while she sails and turns either way, in both tick orders: from its foot to the floor at its head, and back down.
     */
    static void flights(ShipType type) {
        List<Prism> treads = new ArrayList<>();
        for (Prism p : type.solids) {
            if (p.id.contains("tread")) {
                treads.add(p);
            }
        }
        treads.sort(Comparator.comparingDouble(p -> p.maxY));
        List<List<Prism>> flights = new ArrayList<>();
        for (Prism p : treads) {
            List<Prism> into = null;
            for (List<Prism> f : flights) {
                Prism last = f.get(f.size() - 1);
                double rise = p.maxY - last.maxY;
                if (rise > 0.2 && rise < 0.6 && Math.abs(p.cx - last.cx) < 0.1
                    && (Math.abs(p.minZ - last.maxZ) < 0.1 || Math.abs(p.maxZ - last.minZ) < 0.1)) {
                    into = f;
                    break;
                }
            }
            if (into == null) {
                into = new ArrayList<>();
                flights.add(into);
            }
            into.add(p);
        }
        flights.removeIf(f -> f.size() < 3);
        Check.that(!flights.isEmpty(), type.id + ": has a stair");
        for (List<Prism> f : flights) {
            Prism lo = f.get(0);
            Prism hi = f.get(f.size() - 1);
            double dir = Math.signum(hi.cz - lo.cz); // +1: it climbs aft (+Z)
            double x = lo.cx;
            double foot = dir > 0 ? lo.minZ : lo.maxZ;
            double head = dir > 0 ? hi.maxZ : hi.minZ;
            double top = hi.maxY; // (the floor at its head, once found)
            // its foot and head: a body's room off its first and last tread (a fitted chest may stand close before it: the room
            // between them is enough)
            double footZ = Double.NaN;
            double bottom = Double.NaN;
            double headZ = Double.NaN;
            for (double d : new double[] {0.9, 0.7, 0.5, 0.4, 0.35}) {
                double fz = foot - dir * d;
                double fy = SOLVER.floorUnder(type, x, lo.minY, fz, 0.3, 4.0);
                if (Double.isNaN(footZ) && !Double.isNaN(fy) && SOLVER.penetration(type, x, fy, fz, 0.3, 1.8) <= 1e-9) {
                    footZ = fz;
                    bottom = fy;
                }
                double hz = head + dir * d;
                double hy = SOLVER.floorUnder(type, x, top + 0.05, hz, 0.3, 0.1);
                if (Double.isNaN(headZ) && !Double.isNaN(hy) && Math.abs(hy - top) < 0.02 && SOLVER.penetration(type, x, hy, hz, 0.3, 1.8) <= 1e-9) {
                    headZ = hz;
                    top = hy;
                }
            }
            String flight = type.id + " stair " + lo.id + ".." + hi.id;
            Check.that(!Double.isNaN(footZ), flight + ": its foot is clear");
            Check.that(!Double.isNaN(headZ), flight + ": its head is clear");
            for (boolean shipFirst : new boolean[] {true, false}) {
                for (double turn : new double[] {0.0, 2.5, -2.5}) {
                    Ship s = new Ship(type, 1, 0.0, 62.9, 0.0, 10.0);
                    s.speed = 0.3;
                    s.turn = turn;
                    s.heave = 0.04;
                    String what = flight + " turn " + turn + (shipFirst ? " ship first" : " body first");
                    // 5.1.4: walking as a player walks a stair: forward, looking along the stair (kept on its line as she turns under
                    // them: the cabin collection's partitions leave a doorway just wide enough at its foot)
                    double upYaw = dir > 0 ? 180.0 : 0.0;
                    double downYaw = dir > 0 ? 0.0 : 180.0;
                    Input up = (t, body) -> steer(body, s, x, upYaw);
                    Input down = (t, body) -> steer(body, s, x, downYaw);
                    Body b = player();
                    place(b, s, x, bottom, footZ, dir > 0 ? 180.0 : 0.0); // local yaw 180 faces +Z (her forward is -Z)
                    boolean reached = false;
                    for (int t = 0; t < 90 && !reached; t++) {
                        run(new Ship[] {s}, new Body[] {b}, new Input[] {up}, 1, shipFirst, what + " up");
                        double[] l = local(b, s);
                        // off its head onto her floor there (or on up a stair that goes on from it: the brigs' quarterdeck stair
                        // starts at the companionway's head)
                        reached = l[1] > top - 1e-3 && b.onGround && dir * (l[2] - head) > 0.0;
                    }
                    Check.that(reached, what + ": did not climb to its head (at " + fmt(local(b, s)) + ")");
                    place(b, s, x, top, headZ, dir > 0 ? 0.0 : 180.0);
                    reached = false;
                    for (int t = 0; t < 90 && !reached; t++) {
                        run(new Ship[] {s}, new Body[] {b}, new Input[] {down}, 1, shipFirst, what + " down");
                        double[] l = local(b, s);
                        // (1.8.7: the Crownwake's foremast stands a step from her forecastle stair: onto its foot, off the stair)
                        reached = (Math.abs(l[1] - bottom) < 1e-3 || type.design && b.onGround && l[1] < bottom + 0.61) && dir * (l[2] - foot) < 0.0;
                    }
                    Check.that(reached, what + ": did not come down to its foot (at " + fmt(local(b, s)) + ")");
                }
            }
        }
    }

    /**
     * 5.1.4: a player's walk along a line of her frame (x = {@code lineX}, facing local yaw {@code localYaw}: 0 her bow, -Z; 180 aft): they
     * look along it as she turns under them and lean back onto it when carried off it (a strafe of at most half a step), forward always.
     */
    static double[] steer(Body body, Ship s, double lineX, double localYaw) {
        body.yaw = Math.toDegrees(s.now.yaw) + localYaw;
        double[] l = local(body, s);
        double off = l[0] - lineX;
        // her local +X is starboard; facing aft (180) a body's left is her starboard: the strafe's sign follows the facing
        double strafe = Math.max(-0.5, Math.min(0.5, off * 4.0)) * (localYaw > 90.0 ? -1.0 : 1.0);
        return new double[] {1, strafe, 0, 0};
    }

    /**
     * 1.8.7: through every door frame of a design (input/orchard/Fleet/Planning/door_frames), both ways, while she sails and turns: from a
     * step before it to a step past it, wherever a body has room on both sides of it. False if she has none, or if any cannot be passed.
     */
    @SuppressWarnings("unchecked")
    static boolean frames(ShipType type) throws Exception {
        java.util.Map<String, Object> plan = (java.util.Map<String, Object>) com.hexhaki.piece.fleet.MiniJson.parse(java.nio.file.Files.readString(
            java.nio.file.Path.of("input/orchard/Fleet/Planning/door_frames/" + type.decksOf + ".json")));
        int passed = 0;
        for (Object o : (List<Object>) plan.get("frames")) {
            java.util.Map<String, Object> frame = (java.util.Map<String, Object>) o;
            List<Object> at = (List<Object>) frame.get("center_sill");
            double x = ((Number) at.get(0)).doubleValue();
            double y = ((Number) at.get(1)).doubleValue();
            double z = ((Number) at.get(2)).doubleValue();
            for (int way = -1; way <= 1; way += 2) {
                double from = z - way * 0.9;
                double floor = SOLVER.floorUnder(type, x, y + 0.05, from, 0.3, 0.3);
                if (Double.isNaN(floor) || SOLVER.penetration(type, x, floor, from, 0.3, 1.8) > 1e-9) {
                    continue; // (furniture stands there)
                }
                Ship s = new Ship(type, 1, 50.0, 62.9, 50.0, 123.0);
                s.speed = 0.35;
                s.turn = 1.5;
                Body b = player();
                double yaw = way > 0 ? 180.0 : 0.0;
                place(b, s, x, floor, from, yaw);
                boolean through = false;
                for (int t = 0; t < 40 && !through; t++) {
                    run(new Ship[] {s}, new Body[] {b}, new Input[] {(q, body) -> steer(body, s, x, yaw)}, 1, true, type.id + " door " + frame.get("id"));
                    through = way * (local(b, s)[2] - z) > 0.35;
                }
                Check.that(through, type.id + ": through the door frame " + frame.get("id") + " (at " + fmt(local(b, s)) + ")");
                passed++;
            }
        }
        return passed > 0;
    }

    /**
     * Through her cabin's doorway (the flagships' 2.1 wide under a lintel, the brigs' between two jambs) while she sails and turns; a
     * jamb (or the wall beside the door) holds anyone off the door's line. 5.0.4: false if she has no cabin door (the starters).
     */
    static boolean doors(ShipType type) {
        double doorZ = Double.NaN;
        double doorX = 0.0;
        double wallX = 0.0;
        List<Prism> jambs = new ArrayList<>();
        for (Prism p : type.solids) {
            if (p.id.startsWith("captain_quarters/door lintel")) { // (the flagships' cabin door, not their bulkheads')
                doorZ = p.cz;
                doorX = p.cx;
                wallX = p.maxX + 0.95;
            } else if (p.id.contains("door jamb")) {
                jambs.add(p);
            }
        }
        if (Double.isNaN(doorZ) && jambs.size() == 2) {
            jambs.sort(Comparator.comparingDouble(p -> p.cx));
            doorZ = (jambs.get(0).cz + jambs.get(1).cz) / 2;
            doorX = (jambs.get(0).maxX + jambs.get(1).minX) / 2;
            wallX = jambs.get(0).cx;
        }
        if (Double.isNaN(doorZ)) {
            return false;
        }
        Ship s = new Ship(type, 1, 50.0, 62.9, 50.0, 123.0);
        s.speed = 0.35;
        s.turn = 1.5;
        Input aft = (t, body) -> new double[] {1, 0, 0, 0};
        Body b = player();
        // in on the door's line (beside the flagships' binnacle on her centre line before it)
        double startX = Double.NaN;
        for (double o : new double[] {0.0, 0.65, -0.65, 0.4, -0.4}) {
            if (Double.isNaN(startX) && SOLVER.penetration(type, doorX + o, type.deckY, doorZ - 1.0, 0.3, 1.8) <= 0.0) {
                startX = doorX + o;
            }
        }
        Check.that(!Double.isNaN(startX), type.id + ": the way to her cabin's door is clear");
        place(b, s, startX, type.deckY, doorZ - 1.0, 180.0);
        boolean in = false;
        for (int t = 0; t < 60 && !in; t++) {
            run(new Ship[] {s}, new Body[] {b}, new Input[] {aft}, 1, true, type.id + " into the cabin");
            in = local(b, s)[2] > doorZ + 1.5;
        }
        Check.that(in, type.id + ": did not walk through the cabin's doorway (at " + fmt(local(b, s)) + ")");
        // off the door's line, the jamb holds
        place(b, s, wallX, type.deckY, doorZ - 1.0, 180.0);
        for (int t = 0; t < 60; t++) {
            run(new Ship[] {s}, new Body[] {b}, new Input[] {aft}, 1, true, type.id + " into the jamb");
        }
        Check.that(local(b, s)[2] < doorZ, type.id + ": walked through the cabin's wall");
        return true;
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
            spot = type.design ? run(type, b.w, b.h) : free(type, -1.0, type.deckY, 2.0, b.w, b.h);
            place(b, s, spot[0], spot[1], spot[2], 0.0);
            run(new Ship[] {s}, new Body[] {b}, new Input[] {run}, 30, shipFirst, type.id + " sprint jump");
            Check.that(local(b, s)[2] < spot[2] - 4.0, type.id + ": a sprint jump forward went forward in her frame");
        }
    }

    /** 1.8.7: where a run of seven blocks toward her bow begins on a design's weather deck, clear of her hatch, her masts and her stairs. */
    static double[] run(ShipType type, double w, double h) {
        DeckSolver solver = new DeckSolver();
        for (double z = 6.0; z > -6.0; z -= 0.5) {
            for (double x = 0.5; x < type.maxX - 1.0; x += 0.25) {
                boolean clear = true;
                for (double k = 0.0; k <= 7.0 && clear; k += 0.25) {
                    clear = solver.penetration(type, x, type.deckY + 0.001, z - k, w, h) < 1e-6
                        && Math.abs(solver.floorUnder(type, x, type.deckY + 0.001, z - k, w, 0.01) - type.deckY) < 1e-6;
                }
                if (clear) {
                    return new double[] {x, type.deckY, z};
                }
            }
        }
        throw new AssertionError(type.id + ": nowhere to run on her weather deck");
    }

    /** Coming aboard through the air (a leap from a dock onto her deck as she passes) and landing; and falling from her rigging. */
    static void landing(ShipType type) {
        Ship s = new Ship(type, 1, 0.0, 62.9, 0.0, 90.0); // heading -X... yaw 90 faces -X
        s.speed = 0.3;
        s.turn = 0.0;
        Body b = player();
        // over her deck, three blocks up, still in the world (dropped from above): it comes aboard and lands
        double[] lands = {0.0, type.deckY, -6.0};
        if (type.design) { // (the far end of the run: under the open sky)
            lands = run(type, b.w, b.h);
            lands[2] -= 6.0;
        }
        s.now.toWorld(lands[0], type.deckY + 3.0, lands[2], A);
        b.x = A[0];
        b.y = A[1];
        b.z = A[2];
        b.onGround = false;
        run(new Ship[] {s}, new Body[] {b}, new Input[] {STILL}, 40, true, type.id + " dropped aboard");
        Check.that(b.onGround && Math.abs(local(b, s)[1] - type.deckY) < 1e-6, type.id + ": landed on her deck from above");
        // from her mainmast's lower yard height: lands on the deck, not in it
        double[] under = type.design ? lands : new double[] {1.2, type.deckY, 3.0};
        place(b, s, under[0], type.design ? 14.0 + type.deckY : 14.0, under[2], 0.0);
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
            // (1.8.7: a design's hatch, stairs and guns stand across her: there from a step inside her rail)
            double from = type.design ? byRail(type, z) : -2.0;
            if (SOLVER.penetration(type, from, type.deckY, z, 0.3, 1.8) > 0.0 || Double.isNaN(SOLVER.floorUnder(type, from, type.deckY, z, 0.3, 0.01))) {
                continue; // not a free spot of her deck
            }
            spots++;
            for (boolean jump : new boolean[] {false, true}) {
                Ship s = new Ship(type, 1, 0.0, 62.9, 0.0, 0.0);
                s.speed = 0.3;
                Body b = player();
                place(b, s, from, type.deckY, z, 90.0); // local yaw 90: facing her port (-X)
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

    /** 1.8.7: a step inside her rail on her deck at {@code z}. */
    static double byRail(ShipType type, double z) {
        for (double x = type.maxX; x > 0.0; x -= 0.05) {
            if (SOLVER.penetration(type, x, type.deckY, z, 0.3, 1.8) <= 0.0 && !Double.isNaN(SOLVER.floorUnder(type, x, type.deckY, z, 0.3, 0.01))) {
                return x - 0.8;
            }
        }
        return 0.0;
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

    /**
     * 5.8.0: Minecraft's push between two living bodies whose boxes meet (LivingEntity.pushEntities after its own move, Entity.push):
     * along the larger axis's root, at most 0.05 a tick, each pushed away from the other.
     */
    static void push(Body a, Body b) {
        double dx = b.x - a.x;
        double dz = b.z - a.z;
        double d = Math.max(Math.abs(dx), Math.abs(dz));
        if (d < (double) 0.01F) {
            return; // one on the other: Minecraft leaves them
        }
        d = Math.sqrt(d);
        dx /= d;
        dz /= d;
        double k = Math.min(1.0, 1.0 / d);
        dx = dx * k * (double) 0.05F;
        dz = dz * k * (double) 0.05F;
        a.vx -= dx;
        a.vz -= dz;
        b.vx += dx;
        b.vz += dz;
    }

    /** Whether two bodies' boxes meet (AABB.intersects: strictly). */
    static boolean meet(Body a, Body b) {
        return a.x - a.w < b.x + b.w && a.x + a.w > b.x - b.w && a.z - a.w < b.z + b.w && a.z + a.w > b.z - b.w && a.y < b.y + b.h
            && a.y + a.h > b.y;
    }

    /**
     * 5.8.0: {@link #run} with the bodies pushing one another as Minecraft pushes them: each after its own move pushes every body its
     * box meets, the bodies taken {@code reversed} or in order; every one aboard her ({@code ship}) all through.
     */
    static void crowd(Ship[] ships, Body[] bodies, Input[] inputs, int ticks, boolean shipFirst, boolean reversed, int ship, String what) {
        int n = bodies.length;
        for (int t = 0; t < ticks; t++) {
            if (shipFirst) {
                shipsTick(ships, bodies);
            }
            for (int k = 0; k < n; k++) {
                int i = reversed ? n - 1 - k : k;
                double[] in = inputs[i].at(bodies[i].age++, bodies[i]);
                bodyTick(bodies[i], ships, in[0], in[1], in[2] > 0.5, in[3] > 0.5);
                sound(bodies[i], ships, what + " body " + i + " tick " + t);
                for (int j = 0; j < n; j++) {
                    if (j != i && meet(bodies[i], bodies[j])) {
                        push(bodies[j], bodies[i]);
                    }
                }
            }
            if (!shipFirst) {
                shipsTick(ships, bodies);
                for (int i = 0; i < n; i++) {
                    sound(bodies[i], ships, what + " body " + i + " tick " + t + " (carried)", false);
                }
            }
            for (int i = 0; i < n; i++) {
                Check.that(bodies[i].aboard == ship, what + ": body " + i + " still aboard her at tick " + t + " (pushed over her rail?)");
            }
        }
    }

    /**
     * 5.8.0 (THE FLEET in multiplayer, its second part: "no glitches"): bodies pushing one another on her deck as Minecraft pushes them,
     * while she sails and turns, in both orders the game ticks her and them and both orders it ticks them among themselves: four players
     * and two mobs packed in her waist, one walking through the rest and one running to and fro; three players crushed against her rail,
     * the others walking into the one at it; two players set down overlapping. Every tick: no one in a wall, none on air, none sunk, none
     * shoved over her rail or out through her; the two set down overlapping end standing apart, as anywhere in Minecraft.
     */
    static void crowded(ShipType type) {
        for (boolean shipFirst : new boolean[] {true, false}) {
            for (boolean reversed : new boolean[] {false, true}) {
                String order = (shipFirst ? " ship first" : " body first") + (reversed ? ", reversed" : "");
                // four players and two mobs packed in her waist
                Ship s = new Ship(type, 1, 30.0, 62.9, 80.0, -20.0);
                s.speed = 0.4;
                s.turn = 1.3;
                s.heave = 0.04;
                double cz = type.deckY > 5.0 ? -2.0 : type.maxZ * 0.15;
                double[] c = free(type, 0.0, type.deckY, cz, 0.45, 1.95);
                double[][] packed = {{0, 0}, {0.1, 0.05}, {-0.2, 0.1}, {0.05, -0.25}, {0.3, 0.3}, {-0.35, -0.2}};
                double[][] sizes = {{0.3, 1.8}, {0.3, 1.8}, {0.3, 1.8}, {0.3, 1.8}, {0.3, 1.95}, {0.45, 1.4}};
                Body[] bodies = new Body[packed.length];
                for (int i = 0; i < bodies.length; i++) {
                    bodies[i] = new Body(sizes[i][0], sizes[i][1], 0.6);
                    place(bodies[i], s, c[0] + packed[i][0], c[1], c[2] + packed[i][1], i * 60.0);
                }
                Input walker = (t, b) -> new double[] {t < 60 ? 1 : 0, 0, 0, 0};
                Input runner = (t, b) -> new double[] {t % 40 < 20 ? 1 : -1, 0, 0, t % 40 < 20 ? 1 : 0};
                Input wander = (t, b) -> new double[] {t % 50 < 25 ? 0.7 : 0.0, t % 30 < 10 ? 0.5 : -0.3, 0, 0};
                Input[] inputs = {STILL, STILL, walker, runner, wander, wander};
                crowd(new Ship[] {s}, bodies, inputs, 200, shipFirst, reversed, 1, type.id + " packed" + order);
                // three players crushed against her starboard rail, the one at it pressing out, the others walking into it
                Ship r = new Ship(type, 1, -50.0, 62.9, 10.0, 140.0);
                r.speed = 0.4;
                r.turn = -1.3;
                r.heave = 0.04;
                double rz = type.deckY > 5.0 ? 4.0 : type.maxZ * 0.1;
                double edge = type.halfWidth(rz, type.deckY) - 1.0;
                double[] at = free(type, edge, type.deckY, rz, 0.3, 1.8);
                Body[] three = {player(), player(), player()};
                for (int i = 0; i < 3; i++) {
                    double[] spot = free(type, at[0] - i * 0.7, type.deckY, at[2], 0.3, 1.8);
                    place(three[i], r, spot[0], spot[1], spot[2], -90.0); // facing her side (local +X)
                }
                Input out = (t, b) -> new double[] {1, 0, 0, t % 50 < 25 ? 1 : 0}; // no jump: one over her low rail is meant (jumping)
                crowd(new Ship[] {r}, three, new Input[] {out, out, out}, 150, shipFirst, reversed, 1, type.id + " at her rail" + order);
                // two set down overlapping: pushed apart, as anywhere
                Ship q = new Ship(type, 1, 0.0, 62.9, 0.0, 75.0);
                q.speed = 0.3;
                q.turn = 0.8;
                double[] d = free(type, 0.0, type.deckY, cz, 0.6, 1.8);
                Body a = player();
                Body b = player();
                place(a, q, d[0], d[1], d[2], 0.0);
                place(b, q, d[0] + 0.1, d[1], d[2] + 0.05, 0.0);
                crowd(new Ship[] {q}, new Body[] {a, b}, new Input[] {STILL, STILL}, 100, shipFirst, reversed, 1, type.id + " overlapping" + order);
                Check.that(!meet(a, b), type.id + " overlapping" + order + ": pushed apart (" + Math.hypot(a.x - b.x, a.z - b.z) + " between)");
            }
        }
    }

    /** Logging out on board and in again later: put back at the same place in her frame, standing on her at once. */
    static void relog(ShipType type) {
        Ship s = new Ship(type, 1, 0.0, 62.9, 0.0, 0.0);
        s.speed = 0.4;
        s.turn = 1.0;
        Body b = player();
        // 5.0.4: below her weather deck (the flagships' berth deck, the others' hold)
        double[] spot = type.deckY > 5.0 && !type.design ? free(type, 3.0, 2.28, 10.0, b.w, b.h) : below(type, 1.0, type.deckY - 0.3, type.maxZ * 0.4, b.w, b.h);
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
        Check.that(b.onGround && Math.abs(local(b, s)[1] - spot[1]) < 1e-6, type.id + ": logged in standing where it left, below her deck");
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

    /** Her fully fitted (every outfit slot installed: their guns, berths and chests stand on her deck). */
    static ShipType fitted(ShipType bare) {
        return ShipTypes.fitted(bare, bare.slots.stream().map(ShipType.Slot::socket).toList());
    }

    /**
     * 5.1.6: her guns fitted and her furniture set: her bench and stove set by hand in the middle of her lowest floor (5.2.4: she comes
     * with none, her buyer sets them), or furnished as the cabin collection's showroom (set on her squares).
     */
    static ShipType furnished(ShipType bare, boolean showroom) {
        com.hexhaki.piece.fleet.Dockyard.Rooms rooms = com.hexhaki.piece.fleet.Dockyard.rooms(bare.id);
        java.util.Map<String, String> pieces = new java.util.TreeMap<>();
        if (showroom) {
            pieces.putAll(com.hexhaki.piece.fleet.Dockyard.showroom(bare.id, null));
        } else {
            com.hexhaki.piece.fleet.DeckGrid.Floor low = rooms.grid.floors.get(0);
            double x = low.x0 + low.w / (double) rooms.grid.res * 0.5;
            double z = low.z0 + low.h / (double) rooms.grid.res * 0.5;
            for (String piece : new String[] {com.hexhaki.piece.fleet.Dockyard.BENCH, com.hexhaki.piece.fleet.Dockyard.STOVE}) {
                String at = com.hexhaki.piece.fleet.Dockyard.nearest(rooms, pieces, piece, x, low.y, z, 0, low.name);
                if (at != null) {
                    pieces.put(at, piece);
                }
            }
        }
        ShipType t = ShipTypes.fitted(bare, bare.slots.stream().map(ShipType.Slot::socket).toList(), pieces);
        Check.that(t.furniture.size() == pieces.size() && pieces.size() >= 2, bare.id + ": furnished with " + pieces.size() + " pieces");
        return t;
    }

    public static void main(String[] args) throws Exception {
        ShipType wyrm = load("vermilion_wyrm");
        ShipType breakwater = load("g8_breakwater");
        definitions(fitted(wyrm), 12, 12);
        definitions(fitted(breakwater), 16, 20);
        // 5.0.4: every hull of the fleet, bare as bought and fully fitted
        for (String id : ShipTypes.IDS) {
            ShipType bare = load(id);
            // 5.1.6: and furnished: as she comes, and as the cabin collection's showroom (every room still reached, every door passed)
            for (ShipType t : new ShipType[] {bare, fitted(bare), furnished(bare, false), furnished(bare, true)}) {
                standing(t);
                walking(t);
                if (t.deckY > 5.0 && !t.design) {
                    stairs(t);
                }
                flights(t);
                Check.that(t.design ? frames(t) : doors(t) || t.bare.tier == 1, t.id + " (tier " + t.bare.tier + ") has a cabin door");
                jumping(t);
                landing(t);
                overboard(t);
                relog(t);
                mobs(t);
                crowded(t);
            }
        }
        // 5.5.4 (the owner's list: "the hull collection"): every hull shape of every ship (and fully fitted in it): she stands, is walked,
        // climbed, jumped on, landed on, left overboard and relogged on as in her own hull, and mobs keep off her
        for (String id : ShipTypes.IDS) {
            ShipType bare = load(id);
            if (bare.design) {
                Check.that(bare.shells.size() <= 1, id + ": a design has her own lines alone");
                continue;
            }
            Check.that(bare.shells.size() == 5 && bare.shells.get(0).id().equals(ShipType.STANDARD_SHELL),
                id + ": her standard hull and the collection's four (" + bare.shells.size() + ")");
            for (ShipType.Shell shell : bare.shells) {
                Check.that(shell.speed() >= 0.5 && shell.speed() <= 2 && shell.turn() >= 0.5 && shell.turn() <= 2 && shell.hull() >= 0.5
                    && shell.hull() <= 2, id + " " + shell.id() + ": its ways within a half and twice");
                if (shell.id().equals(ShipType.STANDARD_SHELL)) {
                    Check.that(ShipTypes.shelled(bare, shell.id()) == bare.bare || ShipTypes.shelled(bare, shell.id()).shell.equals(shell.id()),
                        id + ": the standard shape is her own hull");
                    continue;
                }
                ShipType in = ShipTypes.shelled(bare, shell.id());
                Check.that(in.shell.equals(shell.id()) && in != bare && ShipTypes.shelled(bare, shell.id()) == in,
                    id + " " + shell.id() + ": her type in that hull, made once");
                Check.near(in.hullStrength, bare.hullStrength * shell.hull(), 0.01, id + " " + shell.id() + ": her hull's strength by its");
                Check.that(!shell.remove().isEmpty() && !shell.add().isEmpty(), id + " " + shell.id() + ": its planks in place of her own");
                for (ShipType t : new ShipType[] {in, fitted(in)}) {
                    standing(t);
                    walking(t);
                    if (t.deckY > 5.0) {
                        stairs(t);
                    }
                    flights(t);
                    jumping(t);
                    landing(t);
                    overboard(t);
                    relog(t);
                    mobs(t);
                    crowded(t);
                }
            }
        }
        refits();
        sweeps();
        crossings();
        twoShips(wyrm, breakwater);
        twoShips(fitted(load("pirate_brig")), fitted(load("marine_patrol_brig")));
        twoShips(load("cinderfin_sloop"), fitted(load("tern_patrol_cutter")));
        Check.done("DeckTests");
    }

    /** 5.8.3: the fleet's fastest way (blocks a tick: ShipMotion's under its fastest hull's) and hardest turn (degrees a tick), with room. */
    static final double SWEEP_SPEED = 0.45;
    static final double SWEEP_TURN = 1.4;

    /**
     * 5.8.3, THE FLEET ("no glitches"): a ship's own move into someone not aboard her. Every ship, bare and fitted, sailing at the
     * fleet's fastest, straight and turning at its hardest either way, through swimmers all about her (along both her sides from bow to
     * stern a body's width off her planks, and ahead of her bow), held at the sea's face as she sails into them: at her waterline, and a
     * block and a half under it where her keel goes that deep (both under her bulwarks' foot, where one is aboard her only with one's
     * middle in her hull). Every tick: none inside her (pushed out of her solids as a shulker box pushes: fleet/DeckMover.pushOut,
     * Decks.shove), none ever taken into her (her side is no door: a swimmer her bow or her swinging stern sweeps goes along and off her
     * side, never through it nor dragged along in her space), never a push longer than her reach. And the case met: her sides swept into
     * them tens of thousands of times. Before 5.8.3 her planks were left in them, and one more than a touch inside her planks walks on
     * through them.
     */
    static void sweeps() throws Exception {
        long shovesBefore = shoves;
        int swept = 0;
        for (String id : ShipTypes.IDS) {
            ShipType bare = load(id);
            for (ShipType t : new ShipType[] {bare, fitted(bare)}) {
                for (double turn : new double[] {0.0, SWEEP_TURN, -SWEEP_TURN}) {
                    for (double ly : new double[] {-0.9, -2.4}) {
                        if (ly + 0.9 >= t.deckY - 0.5 || ly < t.minY - 1.0) {
                            continue;
                        }
                        Ship s = new Ship(t, 1, 10.0, 62.9, -30.0, 15.0);
                        s.speed = SWEEP_SPEED;
                        s.turn = turn;
                        java.util.List<Body> list = new java.util.ArrayList<>();
                        for (double z = t.minZ - 0.5; z <= t.maxZ + 0.5; z += 1.0) {
                            for (int side = -1; side <= 1; side += 2) {
                                double[] at = offSide(t, side, ly, z, 0.3, 1.8);
                                if (at != null) {
                                    list.add(swimmer(s, at));
                                }
                            }
                        }
                        for (double x = -1.5; x <= 1.5; x += 0.75) {
                            double[] at = offBow(t, x, ly, 0.3, 1.8);
                            if (at != null) {
                                list.add(swimmer(s, at));
                            }
                        }
                        Body[] bodies = list.toArray(new Body[0]);
                        double[] held = new double[bodies.length];
                        for (int i = 0; i < bodies.length; i++) {
                            held[i] = bodies[i].y;
                        }
                        Ship[] ships = {s};
                        String what = t.id + " sweeping swimmers at " + ly + " turning " + turn;
                        long before = shoves;
                        for (int tick = 0; tick < 70; tick++) {
                            double[][] was = new double[bodies.length][];
                            for (int i = 0; i < bodies.length; i++) {
                                was[i] = new double[] {bodies[i].x, bodies[i].y, bodies[i].z};
                            }
                            shipsTick(ships, bodies);
                            for (int i = 0; i < bodies.length; i++) {
                                Body b = bodies[i];
                                double moved = Math.hypot(Math.hypot(b.x - was[i][0], b.y - was[i][1]), b.z - was[i][2]);
                                Check.that(moved <= DeckSolver.PUSH_REACH + 1e-9, what + " tick " + tick + ": swimmer " + i + " pushed " + moved);
                                Check.that(b.aboard < 0, what + " tick " + tick + ": swimmer " + i + " taken into her at " + fmt(local(b, s)));
                                sound(b, ships, what + " tick " + tick + " swimmer " + i, false);
                                // its own tick: held at the sea's face, its way spent (a swimmer's still)
                                b.vx = 0.0;
                                b.vy = 0.0;
                                b.vz = 0.0;
                                move(b, ships, 0.0, held[i] - b.y, 0.0);
                                sound(b, ships, what + " tick " + tick + " swimmer " + i + " (its own move)", false);
                            }
                        }
                        Check.that(shoves - before > 20, what + ": her side swept into the swimmers (" + (shoves - before) + ")");
                        swept++;
                    }
                }
            }
        }
        Check.that(swept >= 40 && shoves - shovesBefore > 20000, "sweeps: " + swept + " runs, " + (shoves - shovesBefore) + " pushes out of a hull");
        System.out.println("DeckTests.sweeps: " + swept + " runs, " + (shoves - shovesBefore) + " pushes out of a hull");
    }

    /** 5.8.3: a swimmer at a spot of her frame (feet), still. */
    static Body swimmer(Ship s, double[] at) {
        Body b = player();
        s.now.toWorld(at[0], at[1], at[2], A);
        b.x = A[0];
        b.y = A[1];
        b.z = A[2];
        b.onGround = false;
        return b;
    }

    /** 5.8.3: the first spot out from her middle line on one side (sign) at feet height y and length z clear of her, 0.02 off her. */
    static double[] offSide(ShipType t, int sign, double y, double z, double w, double h) {
        for (double x = 0.0; x < 30.0; x += 0.02) {
            double px = sign * x;
            if (SOLVER.penetration(t, px, y, z, w, h) <= 0.0 && !t.inside(px, y + h * 0.5, z, 0.0)
                && SOLVER.penetration(t, sign * (x - 0.02), y, z, w, h) > 0.0) {
                return new double[] {sign * (x + 0.02), y, z};
            }
        }
        return null;
    }

    /** 5.8.3: the first spot ahead of her bow at across x and feet height y clear of her, 0.02 off her. */
    static double[] offBow(ShipType t, double x, double y, double w, double h) {
        for (double z = t.maxZ + 2.0; z > 0.0; z -= 0.02) {
            if (SOLVER.penetration(t, x, y, z - 0.02, w, h) > 0.0 || t.inside(x, y + h * 0.5, z - 0.02, 0.0)) {
                return SOLVER.penetration(t, x, y, z, w, h) <= 0.0 && !t.inside(x, y + h * 0.5, z, 0.0) ? new double[] {x, y, z + 0.02} : null;
            }
        }
        return null;
    }

    /**
     * 5.8.3, THE FLEET in multiplayer (two ships side by side in a boarding fight): a player sprint-jumping from one ship's rail to the
     * other's while both sail and one turns, in both orders the game ticks them, the gap a half to one and a half blocks, at three
     * places along her side; pairs of every kind (a sloop to a sloop, a brig to a cutter, a brig to a brig, the Wyrm to the Breakwater,
     * a cutter to the Wyrm, whose side stands over a jump). Every tick no one in a wall, none on air. Each jump ends standing aboard the
     * other, or, where her side is over a jump, fallen into the sea between them clear of both (pressed against her side as she turns,
     * pushed out of it, never inside it: before 5.8.3, her planks swept into the jumper and they hung in her side).
     */
    static void crossings() throws Exception {
        String[][] pairs = {{"cinderfin_sloop", "cinderfin_sloop"}, {"pirate_brig", "tern_patrol_cutter"}, {"marine_patrol_brig", "pirate_brig"},
            {"vermilion_wyrm", "g8_breakwater"}, {"tern_patrol_cutter", "vermilion_wyrm"}};
        int crossed = 0;
        int fell = 0;
        long before = shoves;
        for (String[] pr : pairs) {
            ShipType ta = load(pr[0]);
            ShipType tb = load(pr[1]);
            for (double gap : new double[] {0.5, 1.0, 1.5}) {
                for (boolean shipFirst : new boolean[] {true, false}) {
                    for (double z : new double[] {-3.0, 0.0, 3.0}) {
                        Ship s1 = new Ship(ta, 1, 0.0, 62.9, 0.0, 0.0);
                        Ship s2 = new Ship(tb, 2, -(ta.maxX - tb.minX + gap), 62.9, 0.0, 0.0);
                        s1.speed = 0.3;
                        s2.speed = 0.3;
                        s2.turn = 0.02;
                        Body b = player();
                        double[] spot = free(ta, ta.maxX - 1.5, ta.deckY, z, b.w, b.h);
                        place(b, s1, spot[0], spot[1], spot[2], 90.0);
                        if (SOLVER.penetration(tb, local(b, s2)[0], local(b, s2)[1], local(b, s2)[2], b.w, b.h) > 0.0) {
                            continue; // her side over the other's deck there (the Wyrm's tumblehome over a cutter's rail): no one stands there
                        }
                        Input go = (tick, body) -> new double[] {1, 0, 1, 1};
                        String what = pr[0] + " to " + pr[1] + " gap " + gap + " at " + z + (shipFirst ? " ship first" : " body first");
                        int t = 0;
                        for (; t < 120; t++) {
                            run(new Ship[] {s1, s2}, new Body[] {b}, new Input[] {go}, 1, shipFirst, what);
                            if ((b.aboard == 2 && b.onGround) || b.y < 62.9 - 4.0) {
                                break;
                            }
                        }
                        if (b.aboard == 2 && b.onGround) {
                            crossed++;
                        } else {
                            Check.that(b.aboard < 0 && b.y < 62.9 - 4.0, what + ": neither aboard her nor fallen clear (aboard " + b.aboard + " at "
                                + fmt(local(b, s2)) + ")");
                            Check.that(tb.deckY - ta.deckY > 1.0, what + ": fell short of a deck under a jump's height");
                            fell++;
                        }
                    }
                }
            }
        }
        Check.that(crossed >= 70 && shoves - before > 0, "crossings: " + crossed + " crossed, " + fell + " fell, " + (shoves - before) + " pushes");
        System.out.println("DeckTests.crossings: " + crossed + " crossed, " + fell + " fell into the sea between, " + (shoves - before)
            + " pushes out of a hull");
    }

    /** 5.8.2: every how many of her walking graph's spots one stands for {@link #refits} (all of those in the way). */
    static final int REFIT_EVERY = 16;
    /** The highest fall that does not hurt (blocks: Minecraft's LivingEntity.calculateFallDamage, past 3). */
    static final double SAFE_FALL = 3.0;

    /**
     * 5.8.2, THE FLEET: her hull refitted to another shape while people stand aboard her (server/ShipyardServer.shell). Every ship, bare
     * and fitted, from every shape to every other; one stands on every spot of her walking graph (fleet/DeckNav: inside her sides) in
     * the way of the change (fleet/Refit.inTheWay), and on every {@link #REFIT_EVERY}th of the rest. Who is not in the way stays where
     * they are; who is, is set where Refit.place puts them (as client/fleet/FleetClient and FleetShip.refit do). Then 8 ticks of
     * Minecraft's gravity on her new planks: never inside her, never on air, standing on her at the end, never a fall that hurts (where
     * her new floor lies lower, a drop as off a ledge: {@link #SAFE_FALL}).
     * And those in the way, left where they were, are hurt: sunk through a floor, inside her, or over the sea (the danger is real).
     */
    static void refits() throws Exception {
        int stood = 0;
        int moved = 0;
        int hurt = 0;
        int helm = 0;
        double farthest = 0.0;
        double[] out = new double[3];
        for (String id : ShipTypes.IDS) {
            ShipType bare = load(id);
            for (boolean fit : new boolean[] {false, true}) {
                for (ShipType.Shell fs : bare.shells) {
                    ShipType was = fit ? fitted(ShipTypes.shelled(bare, fs.id())) : ShipTypes.shelled(bare, fs.id());
                    com.hexhaki.piece.fleet.DeckNav nav = com.hexhaki.piece.fleet.DeckNav.build(was);
                    for (ShipType.Shell ts : bare.shells) {
                        if (ts == fs) {
                            continue;
                        }
                        ShipType now = fit ? fitted(ShipTypes.shelled(bare, ts.id())) : ShipTypes.shelled(bare, ts.id());
                        String change = id + (fit ? " fitted " : " bare ") + fs.id() + " to " + ts.id();
                        for (int i = 0; i < nav.size(); i++) {
                            double x = nav.nx[i];
                            double y = nav.ny[i];
                            double z = nav.nz[i];
                            double under = SOLVER.floorUnder(was, x, y + DeckSolver.FLOOR_EPS, z, 0.3, 0.01);
                            if (!was.inside(x, y, z, -com.hexhaki.piece.fleet.DeckNav.W) || Double.isNaN(under) || Math.abs(under - y) > 1e-4) {
                                continue; // (a spot one stands on)
                            }
                            boolean way = com.hexhaki.piece.fleet.Refit.inTheWay(SOLVER, was, now, x, y, z, 0.3, 1.8);
                            if (!way && i % REFIT_EVERY != 0) {
                                continue;
                            }
                            String what = change + String.format(" at (%.2f, %.2f, %.2f)", x, y, z);
                            double px = x;
                            double py = y;
                            double pz = z;
                            if (way) {
                                if (hurtLeft(now, x, y, z)) {
                                    hurt++;
                                }
                                if (com.hexhaki.piece.fleet.Refit.settle(SOLVER, now, x, y, z, 0.3, 1.8, out)) {
                                    farthest = Math.max(farthest, Math.hypot(out[0] - x, out[2] - z));
                                } else {
                                    helm++;
                                }
                                com.hexhaki.piece.fleet.Refit.place(SOLVER, now, x, y, z, 0.3, 1.8, out);
                                px = out[0];
                                py = out[1];
                                pz = out[2];
                                moved++;
                                Check.that(!com.hexhaki.piece.fleet.Refit.inTheWay(SOLVER, now, now, px, py, pz, 0.3, 1.8)
                                    && SOLVER.penetration(now, px, py, pz, 0.3, 1.8) <= DeckSolver.TOUCH, what + ": set clear of her new planks");
                            } else {
                                stood++;
                            }
                            Ship s = new Ship(now, 1, 40.0, 62.9, -15.0, 23.0);
                            Body b = player();
                            place(b, s, px, py, pz, 0.0);
                            run(new Ship[] {s}, new Body[] {b}, new Input[] {STILL}, 8, true, what);
                            double[] l = local(b, s);
                            double top = SOLVER.floorUnder(now, l[0], l[1] + DeckSolver.FLOOR_EPS, l[2], 0.3, 0.01);
                            Check.that(b.onGround && !Double.isNaN(top) && Math.abs(top - l[1]) < 1e-4, what + ": standing on her new planks at "
                                + fmt(l));
                            Check.that(py - l[1] <= SAFE_FALL, what + ": fell " + (py - l[1]));
                        }
                    }
                }
            }
        }
        // a fitting set where someone stands (server/ShipyardServer.place asks FleetShip.inTheWay): every slot of every ship, one standing
        // on her floor at the middle of each of its solids is in the way of it (and is refused)
        int fittings = 0;
        for (String id : ShipTypes.IDS) {
            ShipType bare = load(id);
            for (ShipType.Slot slot : bare.slots) {
                ShipType with = ShipTypes.fitted(bare, java.util.List.of(slot.socket()));
                for (com.hexhaki.piece.fleet.Prism p : slot.solids()) {
                    double top = SOLVER.floorUnder(bare, p.cx, p.maxY, p.cz, 0.3, p.maxY - p.minY + 2.0);
                    if (Double.isNaN(top) || top >= p.maxY || top + 1.8 <= p.minY || SOLVER.penetration(bare, p.cx, top, p.cz, 0.3, 1.8)
                        > DeckSolver.TOUCH) {
                        continue; // (no clear floor of hers under it to stand on)
                    }
                    Check.that(com.hexhaki.piece.fleet.Refit.inTheWay(SOLVER, bare, with, p.cx, top, p.cz, 0.3, 1.8),
                        id + " " + slot.socket() + ": one standing where it is fitted is in the way");
                    fittings++;
                }
            }
        }
        Check.that(fittings > 30, "fittings tried with someone standing there (" + fittings + ")");
        // logged out on her, back after she was furnished (the showroom set while they were away): a kept place her furniture took is
        // Refit.unsafe, set clear (client/fleet/FleetClient.placePending) and stood on; the rest stand where they were
        int kept = 0;
        int taken = 0;
        int clears = 0;
        for (String id : ShipTypes.IDS) {
            ShipType bare = load(id);
            ShipType now = furnished(bare, true);
            com.hexhaki.piece.fleet.DeckNav nav = com.hexhaki.piece.fleet.DeckNav.build(bare);
            for (int i = 0; i < nav.size(); i += 3) {
                double x = nav.nx[i];
                double y = nav.ny[i];
                double z = nav.nz[i];
                double under = SOLVER.floorUnder(bare, x, y + DeckSolver.FLOOR_EPS, z, 0.3, 0.01);
                if (!bare.inside(x, y, z, -com.hexhaki.piece.fleet.DeckNav.W) || Double.isNaN(under) || Math.abs(under - y) > 1e-4) {
                    continue;
                }
                int clear = nav.inboard(i);
                Check.that(Math.abs(nav.ny[clear] - y) < 0.06 && Math.hypot(nav.nx[clear] - x, nav.nz[clear] - z) < 2.0, id + ": a clear spot is near, on the same floor");
                Check.that(nav.inboard(clear) == clear, id + ": and is one to stay on");
                clears += clear != i ? 1 : 0;
                double[] at = {x, y, z};
                if (com.hexhaki.piece.fleet.Refit.unsafe(SOLVER, now, x, y, z, 0.3, 1.8)) {
                    com.hexhaki.piece.fleet.Refit.place(SOLVER, now, x, y, z, 0.3, 1.8, at);
                    taken++;
                }
                kept++;
                String what = id + String.format(" logged out at (%.2f, %.2f, %.2f), back furnished", x, y, z);
                Ship s = new Ship(now, 1, 40.0, 62.9, -15.0, 23.0);
                Body b = player();
                place(b, s, at[0], at[1], at[2], 0.0);
                run(new Ship[] {s}, new Body[] {b}, new Input[] {STILL}, 8, true, what);
                double[] l = local(b, s);
                double top = SOLVER.floorUnder(now, l[0], l[1] + DeckSolver.FLOOR_EPS, l[2], 0.3, 0.01);
                Check.that(b.onGround && !Double.isNaN(top) && Math.abs(top - l[1]) < 1e-4 && at[1] - l[1] <= SAFE_FALL, what
                    + ": standing on her at " + fmt(l));
            }
        }
        Check.that(clears > 500, "spots by a rail or a wall given up for clear ones (" + clears + ")");
        Check.that(kept > 5000 && taken > 100, "kept places tried: " + kept + ", " + taken + " taken by her furniture and set clear");
        Check.that(stood > 20000 && moved > 50000, "spots tried: " + stood + " left standing, " + moved + " in the way and moved");
        Check.that(hurt > moved / 4, "those in the way, left where they were, are hurt (" + hurt + " of " + moved + ")");
        Check.that(helm <= 4, "by her helm only where nothing nearer is clear (" + helm + ")");
        Check.that(farthest <= com.hexhaki.piece.fleet.Refit.REACH, "moved no further than " + com.hexhaki.piece.fleet.Refit.REACH + " (" + farthest
            + ")");
    }

    /**
     * Whether one left where they stood when her planks change under them comes to harm in 8 ticks: inside her, a fall that hurts
     * (through a floor), or not standing on her (the sea).
     */
    static boolean hurtLeft(ShipType now, double x, double y, double z) {
        Ship s = new Ship(now, 1, 40.0, 62.9, -15.0, 23.0);
        Body b = player();
        place(b, s, x, y, z, 0.0);
        for (int t = 0; t < 8; t++) {
            shipsTick(new Ship[] {s}, new Body[] {b});
            bodyTick(b, new Ship[] {s}, 0.0, 0.0, false, false);
            double[] l = local(b, s);
            if (SOLVER.penetration(now, l[0], l[1], l[2], b.w, b.h) > DeckSolver.TOUCH * 2 || y - l[1] > SAFE_FALL) {
                return true;
            }
        }
        double[] l = local(b, s);
        double top = SOLVER.floorUnder(now, l[0], l[1] + DeckSolver.FLOOR_EPS, l[2], 0.3, 0.01);
        return !b.onGround || Double.isNaN(top) || Math.abs(top - l[1]) > 1e-4;
    }
}
