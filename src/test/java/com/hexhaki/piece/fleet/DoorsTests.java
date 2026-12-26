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

import com.hexhaki.piece.Check;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The ships' doors (fleet/Doors) on every hull there is: each frame of hers is an opening one walks through, its door a wall while it is shut
 * and none while it stands open; it opens away from whoever opens it; whoever walks her decks finds the same ways through her doors as
 * without them, opening each and shutting it behind them, caught in none; nothing is set in a door's way, nor a door hung where something is;
 * a trade-up and a conversion carry them to her new frames.
 */
public final class DoorsTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");
    private static final String OAK = "grove_oak_door";
    private static final double HALF = 0.3;
    private static final double TALL = 1.8;
    private static final double STEP = 0.6;

    private DoorsTests() {
    }

    public static void main(String[] args) throws Exception {
        pieces();
        places();
        swings();
        frames();
        walks();
        people();
        ways();
        hangs();
        carried();
        wiring();
        Check.done("DoorsTests");
    }

    private static ShipType bare(String id) {
        return ShipTypes.get(id).bare;
    }

    /** Her type with a door in every frame. */
    private static ShipType hung(String id) {
        Map<String, String> all = new TreeMap<>();
        for (Doors.Frame f : Dockyard.rooms(id).grid.doors) {
            all.put(f.socket(), OAK);
        }
        return ShipTypes.fitted(bare(id), List.of(), all);
    }

    private static List<Dockyard.Piece> doors() {
        return Dockyard.pieces().stream().filter(Doors::is).toList();
    }

    static void pieces() {
        Check.that(doors().size() == 4, "four woods");
        for (Dockyard.Piece p : doors()) {
            Check.that(p.used() && p.litGeo() != null && !p.litGeo().equals(p.geo()) && p.rows() == 0, p.id() + " is opened and shut, and hangs as one leaf or two");
            Check.that(Dockyard.name(p.id()).startsWith("Ship's ") && Dockyard.verb(p).equals("Open the " + Dockyard.name(p.id()))
                && Doors.verb(p, true).equals("Close the " + Dockyard.name(p.id())), p.id() + ": its words");
            Check.that(Doors.sound(p, true).endsWith("_door.open") && Doors.sound(p, false).endsWith("_door.close"), p.id() + ": Minecraft's own sounds");
            Check.that(!Dockyard.materials(p.id()).isEmpty() && Dockyard.where(p.id()).contains("door frame"), p.id() + " is made at the shipwright's");
        }
    }

    static void places() {
        for (int i : new int[] {0, 4, 9, 10, 42}) {
            Dockyard.Place at = Dockyard.place(Doors.socket(i));
            Check.that(at != null && at.kind() == Dockyard.DOOR && at.x() == i && Dockyard.kind(at.id()) == Dockyard.DOOR, "frame " + i);
        }
        for (String no : new String[] {"d", "d-1", "d01", "d100", "dx", "d1_0", "d1.0", "d 1"}) {
            Check.that(Dockyard.place(no) == null, no + " is no frame");
        }
        Dockyard.Rooms pipit = Dockyard.rooms("pipit");
        Check.that(Doors.frame(pipit, "d1") != null && Doors.frame(pipit, "d2") == null && Doors.frame(pipit, "f0_0_0_0") == null && Doors.frame(null, "d0") == null,
            "a frame she has not is none");
        Check.that(Dockyard.valid(pipit, Map.of("d0", OAK, "d7", OAK, "d1", "salon_side_table", "f0_2_2_0", OAK)).equals(Map.of("d0", OAK)),
            "nothing but a door is kept in a frame, and no door out of one");
    }

    static void swings() {
        Check.that(Doors.turned(0.0, true) == 0.0 && Doors.turned(Doors.SWING, true) == 90.0 && Doors.turned(0.0, false) == 90.0 && Doors.turned(99.0, false) == 0.0, "shut to open");
        double last = -1.0;
        for (double t = 0.0; t <= Doors.SWING; t += 0.1) {
            double a = Doors.turned(t, true);
            Check.that(a >= last && Math.abs(a - Doors.turned(Doors.SWING - t, false)) < 1e-6, "it swings one way, and back as it came");
            last = a;
        }
        Check.that(Doors.SWING <= 8.0, "as quick as a door is");
        // the leaves as they are drawn fill the frame shut, and stand square to it open
        for (double wide : new double[] {1.0, 1.65, 2.0, 2.1}) {
            Doors.Frame f = new Doors.Frame(0, "", 0.0, 0.0, 0.0, wide, 2.31);
            Decor.Pose pose = new Decor.Pose();
            Doors.pose(f, 0.0, pose);
            Check.that(pose.bones.size() == (f.single() ? 1 : 2) && f.single() == (wide == 1.0), wide + ": its leaves");
            double kit = f.single() ? Doors.HINGE_ONE : Doors.HINGE_TWO;
            for (Map.Entry<String, double[]> e : pose.bones.entrySet()) {
                double way = e.getKey().equals("leaf_left") ? -1.0 : 1.0;
                double[] v = e.getValue();
                double hinge = way * kit + v[Decor.Pose.X] / 16.0;
                double end = hinge - way * (f.single() ? Doors.LEAF_ONE : Doors.LEAF_TWO) * v[Decor.Pose.SX];
                Check.that(Math.abs(Math.abs(hinge) - wide * 0.5) < 0.01 && Math.abs(end - (f.single() ? wide * 0.5 : 0.0)) < 0.01,
                    wide + ": " + e.getKey() + " from " + hinge + " to " + end);
                Check.that(Math.abs(v[Decor.Pose.SY] * 2.0 - 2.31) < 1e-9, "as high as its frame");
            }
        }
    }

    static void frames() {
        DeckSolver solver = new DeckSolver();
        int frames = 0;
        int one = 0;
        for (String id : ShipTypes.IDS) {
            ShipType t = bare(id);
            List<Doors.Frame> all = Dockyard.rooms(id).grid.doors;
            Check.that(!all.isEmpty(), id + " has doors to hang");
            for (Doors.Frame f : all) {
                String what = id + " " + f.socket() + " (" + f.room() + ")";
                frames++;
                one += f.single() ? 1 : 0;
                double floor = solver.floorUnder(t, f.x(), f.y() + 0.2, f.z(), HALF, 0.5);
                Check.that(Math.abs(floor - f.y()) < 0.02, what + ": its sill on her floor, " + floor + " for " + f.y());
                Check.that(solver.penetration(t, f.x(), f.y() + 0.01, f.z(), HALF, TALL) == 0.0, what + ": one stands in it");
                Check.that(solver.penetration(t, f.x(), f.y() + 0.01, f.z(), HALF, f.height() + 0.1) > 0.0, what + ": its lintel right over it");
                Check.that(solver.penetration(t, f.x() - f.width() * 0.5, f.y() + 0.01, f.z(), 0.03, 1.0) > 0.0
                    && solver.penetration(t, f.x() + f.width() * 0.5, f.y() + 0.01, f.z(), 0.03, 1.0) > 0.0, what + ": its posts right beside it");
                boolean[] free = Dockyard.rooms(id).swings(f.index());
                Check.that(free[0] || free[1], what + ": its door has room to open");
                if (t.design) {
                    Check.that(free[0] && free[1], what + ": both ways");
                }
                for (ShipType.Shell shell : t.shells) {
                    Dockyard.Rooms worn = Dockyard.rooms(id, shell.id());
                    Check.that(worn.grid.doors.equals(all), what + ": the same in her hull " + shell.id());
                }
            }
        }
        Check.that(frames >= 40 && one >= 8 && frames - one >= 20, frames + " frames, " + one + " of them narrow");
    }

    /** Whether one walks {@code far} blocks along her from (x, z) towards {@code way}: how far they get. */
    private static double walked(DeckSolver solver, ShipType t, double x, double y, double z, double dx, double dz, int ticks) {
        DeckSolver.Result r = new DeckSolver.Result();
        double x0 = x;
        double z0 = z;
        boolean ground = true;
        for (int i = 0; i < ticks; i++) {
            solver.move(t, x, y, z, HALF, TALL, dx, -0.08, dz, ground, STEP, r);
            x += r.dx;
            y += r.dy;
            z += r.dz;
            ground = r.landed;
        }
        return Math.hypot(x - x0, z - z0);
    }

    static void walks() {
        DeckSolver solver = new DeckSolver();
        long took = 0L;
        int opened = 0;
        for (String id : ShipTypes.IDS) {
            ShipType t = hung(id);
            Check.that(t.hung.size() == Dockyard.rooms(id).grid.doors.size() && t.solids.length == bare(id).solids.length, id + ": her doors hang, no solid of her own type");
            Check.that(bare(id).doored(Map.of("d0", 1)) == bare(id), id + ": without a door nothing changes");
            ShipType shut = t.doored(Map.of());
            for (Map.Entry<String, Doors.Frame> e : t.hung.entrySet()) {
                Doors.Frame f = e.getValue();
                String what = id + " " + e.getKey();
                Check.that(solver.penetration(shut, f.x(), f.y() + 0.01, f.z(), HALF, TALL) > 0.05, what + ": shut, it is in the way");
                for (int way : new int[] {Doors.AFT, Doors.FORE}) {
                    double from = f.z() - way * 0.45;
                    if (solver.penetration(t, f.x(), f.y() + 0.01, from, HALF, TALL) > 0.0) {
                        continue; // (her ladder or her mast there)
                    }
                    Check.that(walked(solver, shut, f.x(), f.y(), from, 0.0, way * 0.1, 20) < 0.1, what + ": nobody walks through it shut");
                    Check.that(t.wallMet(f.x(), f.y() + 1.2, f.z() - way, f.x(), f.y() + 1.2, f.z() + way, 0.0) < 0.0
                        && shut.wallMet(f.x(), f.y() + 1.2, f.z() - way, f.x(), f.y() + 1.2, f.z() + way, 0.0) > 0.0, what + ": nor sees through it");
                    Check.that(shut.shotMet(f.x(), f.y() + 1.2, f.z() - way * 0.3, f.x(), f.y() + 1.2, f.z() + way * 0.3) > 0.0, what + ": nor shoots through it");
                    Check.that(!Dockyard.clear(shut, new double[] {f.x(), f.y() + 1.2, f.z() - way * 0.5}, new double[] {0.0, 0.0, way}, 1.2, "")
                        && Dockyard.clear(shut, new double[] {f.x(), f.y() + 1.2, f.z() - way * 0.5}, new double[] {0.0, 0.0, way}, 1.2, e.getKey()), what + ": nor reaches through it");
                    int side = Doors.opens(t, f, from);
                    boolean[] free = Dockyard.rooms(id).swings(f.index());
                    Check.that(side == way || side == -way && !free[way > 0 ? 1 : 0], what + ": it opens away from them where it can");
                    long at = System.nanoTime();
                    ShipType open = t.doored(Map.of(e.getKey(), side));
                    took += System.nanoTime() - at;
                    opened++;
                    Check.that(open.doorSide(e.getKey()) == side && shut.doorSide(e.getKey()) == Doors.SHUT, what + ": as it stands");
                    double free0 = walked(solver, t, f.x(), f.y(), from, 0.0, way * 0.1, 9);
                    Check.that(Math.abs(walked(solver, open, f.x(), f.y(), from, 0.0, way * 0.1, 9) - free0) < 1e-6 && free0 > 0.8, what + ": open, one walks through as if there were none");
                    // whoever opened it stands clear of its leaves, and an open leaf is a wall from the side
                    if (side == way) {
                        Check.that(solver.penetration(open, f.x(), f.y() + 0.01, from, HALF, TALL) == 0.0, what + ": it swings into nobody");
                    }
                    Prism leaf = Doors.solids(f, e.getKey(), side).get(0);
                    Check.that(leaf.maxX - leaf.minX < 0.2 && leaf.maxZ - leaf.minZ > f.leaf() - 0.1 && Math.abs(leaf.maxY - f.y() - f.height()) < 1e-9, what + ": its leaf square to its wall");
                    Check.that(solver.penetration(open, leaf.cx, f.y() + 0.01, leaf.cz, 0.05, 1.0) > 0.0, what + ": the leaf is solid");
                }
            }
        }
        double each = took / 1e6 / opened;
        Check.that(each < 2.0, "a door opened costs " + each + " ms");
    }

    /** Whoever walks from one side of each door to the other: as DoorKeeper opens and shuts it for them. */
    static void people() {
        DeckSolver solver = new DeckSolver();
        DeckSolver.Result r = new DeckSolver.Result();
        int through = 0;
        for (String id : ShipTypes.IDS) {
            ShipType t = hung(id);
            DeckNav nav = DeckNav.build(t);
            for (Map.Entry<String, Doors.Frame> e : t.hung.entrySet()) {
                Doors.Frame f = e.getValue();
                String what = id + " " + e.getKey() + " (" + f.room() + ")";
                for (int way : new int[] {Doors.AFT, Doors.FORE}) {
                    int from = beside(nav, f, -way);
                    int to = beside(nav, f, way);
                    Check.that(from >= 0 && to >= 0, what + ": a place to stand on both sides");
                    int[] path = nav.path(from, to);
                    Check.that(path != null, what + ": a way from one side to the other");
                    boolean straight = false;
                    for (int i = 1; path != null && i < path.length; i++) {
                        straight |= Doors.through(f, nav.nx[path[i - 1]], nav.ny[path[i - 1]], nav.nz[path[i - 1]], nav.nx[path[i]], nav.ny[path[i]], nav.nz[path[i]]);
                    }
                    Check.that(straight, what + ": and it leads through the door");
                    double x = nav.nx[from];
                    double y = nav.ny[from];
                    double z = nav.nz[from];
                    Map<String, Integer> open = new HashMap<>();
                    long held = -1L;
                    int index = 0;
                    int opens = 0;
                    int arrived = -1;
                    boolean ground = true;
                    ShipType now = t.doored(open);
                    for (int tick = 0; tick < 400 && (arrived < 0 || tick < arrived + 40); tick++) {
                        boolean shut = !open.containsKey(e.getKey());
                        if (arrived < 0 && Doors.comes(f, nav, path, index, x, y, z)) {
                            if (shut) {
                                double[] at = {x, y, z};
                                int side = Doors.opens(t, f, z, s -> Doors.strikes(f, s, at[0], at[1], at[2], HALF, TALL));
                                Check.that(side != Doors.SHUT, what + ": it can be opened");
                                open.put(e.getKey(), side);
                                now = t.doored(open);
                                opens++;
                            }
                            held = tick + Doors.LINGERS;
                        } else if (!shut) {
                            if (Doors.by(f, x, y, z)) {
                                held = Math.max(held, tick + Doors.LINGERS);
                            } else if (tick >= held) {
                                open.clear();
                                now = t.doored(open);
                                Check.that(solver.penetration(now, x, y + 0.001, z, HALF, TALL) < 1e-4, what + ": it shuts on nobody");
                            }
                        }
                        index = nav.follow(path, index, x, y, z);
                        if (index >= path.length - 1 && Math.hypot(nav.nx[to] - x, nav.nz[to] - z) <= DeckNav.REACHED) {
                            arrived = arrived < 0 ? tick : arrived;
                            // on out of the doorway, as whoever went through goes on about their day
                        }
                        double mx = 0.0;
                        double mz = 0.0;
                        if (arrived < 0) {
                            int aim = nav.aim(path, index, x, y, z);
                            double dx = nav.nx[aim] - x;
                            double dz = nav.nz[aim] - z;
                            double d = Math.max(1e-6, Math.hypot(dx, dz));
                            mx = dx / d * Math.min(0.11, d);
                            mz = dz / d * Math.min(0.11, d);
                        }
                        solver.move(now, x, y, z, HALF, TALL, mx, -0.08, mz, ground, STEP, r);
                        x += r.dx;
                        y += r.dy;
                        z += r.dz;
                        ground = r.landed;
                    }
                    Check.that(arrived >= 0 && arrived < 120, what + " way " + way + ": through it in " + arrived + " ticks (stood at " + x + ", " + y + ", " + z + ")");
                    Check.that(opens == 1 && (open.isEmpty() || Doors.by(f, x, y, z)), what + ": opened once, and shut behind them");
                    through++;
                }
            }
        }
        Check.that(through >= 80, through + " ways walked");
    }

    /** The place to stand nearest a block and a half off the frame on one side of it, reachable on her own floor. */
    private static int beside(DeckNav nav, Doors.Frame f, int side) {
        int best = -1;
        double least = 1.4;
        for (int i = 0; i < nav.size(); i++) {
            double dz = (nav.nz[i] - f.z()) * side;
            double off = Math.abs(dz - 1.6) + Math.abs(nav.nx[i] - f.x());
            if (dz > 0.9 && Math.abs(nav.ny[i] - f.y()) < 0.9 && off < least) {
                best = i;
                least = off;
            }
        }
        return best;
    }

    /** Her decks walk as they do without a door in any frame: nothing cut off. */
    static void ways() {
        for (String id : ShipTypes.IDS) {
            DeckNav bare = DeckNav.build(bare(id));
            DeckNav doors = DeckNav.build(hung(id));
            boolean[] was = largest(bare);
            boolean[] now = largest(doors);
            int frames = Dockyard.rooms(id).grid.doors.size();
            int off = 0;
            int gone = 0;
            for (int i = 0; i < bare.size(); i++) {
                if (was[i]) {
                    int k = doors.nearest(bare.nx[i], bare.ny[i], bare.nz[i], 0.01);
                    gone += k < 0 ? 1 : 0;
                    off += k >= 0 && !now[k] ? 1 : 0;
                }
            }
            Check.that(gone <= 60 * frames && off <= 6 * frames, id + ": " + gone + " places under a leaf, " + off + " cut off by one, " + frames + " doors");
        }
    }

    /** The places of the largest part of her decks one walks all over. */
    private static boolean[] largest(DeckNav nav) {
        int[] group = new int[nav.size()];
        int most = 0;
        int best = 0;
        int next = 0;
        for (int i = 0; i < group.length; i++) {
            if (group[i] != 0) {
                continue;
            }
            next++;
            int count = 0;
            List<Integer> todo = new ArrayList<>(List.of(i));
            group[i] = next;
            while (!todo.isEmpty()) {
                int at = todo.remove(todo.size() - 1);
                count++;
                for (int to : nav.links(at)) {
                    if (group[to] == 0) {
                        group[to] = next;
                        todo.add(to);
                    }
                }
            }
            best = count > most ? next : best;
            most = Math.max(most, count);
        }
        boolean[] out = new boolean[group.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = group[i] == best;
        }
        return out;
    }

    static void hangs() {
        int stopped = 0;
        int kept = 0;
        int beside = 0;
        for (String id : ShipTypes.IDS) {
            Dockyard.Rooms rooms = Dockyard.rooms(id);
            for (Doors.Frame f : rooms.grid.doors) {
                String what = id + " " + f.socket();
                Check.that(Dockyard.refused(rooms, Map.of(), f.socket(), OAK) == null, what + ": a door hangs in it: " + Dockyard.refused(rooms, Map.of(), f.socket(), OAK));
                Check.that(Dockyard.refused(rooms, Map.of(f.socket(), OAK), f.socket(), OAK).startsWith("Taken"), what + ": one door");
                Check.that("Only a door hangs there".equals(Dockyard.refused(rooms, Map.of(), f.socket(), "salon_side_table")), what + ": a door and nothing else");
                // from either side the look finds the empty frame, then its door
                for (int side : new int[] {1, -1}) {
                    double[] eye = {f.x() + 0.05, f.y() + 1.6, f.z() - side * 1.3};
                    double[] look = {0.0, -0.1, side};
                    double d = Math.hypot(look[1], look[2]);
                    look[1] /= d;
                    look[2] /= d;
                    ShipType t = bare(id);
                    if (Dockyard.clear(t, eye, look, 1.2, "")) {
                        Check.that(f.socket().equals(Dockyard.aimTurned(t, rooms, Map.of(), OAK, 0, eye, look)), what + ": it is hung where one looks");
                        ShipType with = ShipTypes.fitted(t, List.of(), Map.of(f.socket(), OAK));
                        Dockyard.Aim aim = Dockyard.aimPiece(with.doored(Map.of()), rooms, with.furniture, eye, look);
                        Check.that(aim != null && aim.socket().socket().equals(f.socket()) && Math.abs(aim.distance() - 1.24) < 0.1, what + ": and opened where one looks");
                    }
                }
                // what stands on the squares about it: with the door hung first it is refused, and a door is refused where it stands
                for (DeckGrid.Floor floor : rooms.grid.floors) {
                    if (Math.abs(floor.y - f.y()) > 0.5) {
                        continue;
                    }
                    for (int qx = (int) Math.floor((f.x() - 2.0) * 4); qx <= (f.x() + 2.0) * 4; qx++) {
                        for (int qz = (int) Math.floor((f.z() - 2.0) * 4); qz <= (f.z() + 2.0) * 4; qz++) {
                            String at = Dockyard.floorSocket(floor.index, qx, qz, 0);
                            if (Dockyard.refused(rooms, Map.of(), at, "salon_side_table") != null) {
                                continue;
                            }
                            Dockyard.Socket s = rooms.socket(Map.of(), at, "salon_side_table");
                            double[] b = s.envelope();
                            double far = f.leaf() + 0.7 - 0.02;
                            boolean doorway = b[0] < f.x() + f.width() * 0.5 - 0.02 && b[3] > f.x() - f.width() * 0.5 + 0.02 && b[2] < f.z() + far && b[5] > f.z() - far;
                            String no = Dockyard.refused(rooms, Map.of(f.socket(), OAK), at, "salon_side_table");
                            Check.that(doorway || no == null, what + ": a table beside its way stays: " + no);
                            if (no != null) {
                                stopped++;
                                Check.that(no.contains("door"), what + ": " + no);
                            } else {
                                kept++;
                                beside += doorway ? 1 : 0;
                                Map<String, String> both = new TreeMap<>(Map.of(at, "salon_side_table", f.socket(), OAK));
                                Check.that(Doors.free(ShipTypes.fitted(bare(id), List.of(), both), f, Doors.FORE) || Doors.free(ShipTypes.fitted(bare(id), List.of(), both), f, Doors.AFT),
                                    what + ": the door still opens beside the table at " + at);
                            }
                        }
                    }
                }
            }
        }
        Check.that(stopped > 10 && kept > 200, stopped + " places in a door's way, " + kept + " beside one");
        Check.that(beside > 40, beside + " places before a door that opens the other way");
        // a door will not hang where something of hers is in its doorway or on both sides of it
        Dockyard.Rooms wyrm = Dockyard.rooms("vermilion_wyrm");
        int refused = 0;
        for (Doors.Frame f : wyrm.grid.doors) {
            for (DeckGrid.Floor floor : wyrm.grid.floors) {
                String at = Dockyard.floorSocket(floor.index, DeckGrid.snap(f.x(), 2), DeckGrid.snap(f.z(), 2), 0);
                if (Math.abs(floor.y - f.y()) < 0.5 && Dockyard.refused(wyrm, Map.of(), at, "salon_side_table") == null) {
                    String no = Dockyard.refused(wyrm, Map.of(at, "salon_side_table"), f.socket(), OAK);
                    Check.that(no != null && no.contains("Too near"), "a table in the doorway: " + no);
                    refused++;
                }
            }
        }
        Check.that(refused > 0, "a table in a doorway was tried");
    }

    static void carried() {
        for (String[] way : new String[][] {{"clover", "grand_clover"}, {"pipit", "clover"}, {"kestrel", "crownwake"}, {"cinderfin_sloop", "pirate_brig"}, {"pirate_brig", "vermilion_wyrm"},
            {"vermilion_wyrm", "crownwake"}, {"crownwake", "g8_breakwater"}}) {
            Dockyard.Rooms from = Dockyard.rooms(way[0]);
            Dockyard.Rooms to = Dockyard.rooms(way[1]);
            Map<String, String> had = new TreeMap<>();
            int i = 0;
            for (Doors.Frame f : from.grid.doors) {
                had.put(f.socket(), doors().get(i++ % 4).id());
            }
            Map<String, String> into = new TreeMap<>();
            Map<String, String> went = Dockyard.moved(from, had, to, into);
            int most = Math.min(from.grid.doors.size(), to.grid.doors.size());
            Check.that(into.size() == most && went.size() == most && into.keySet().stream().allMatch(s -> Doors.frame(to, s) != null), way[0] + " to " + way[1] + ": " + went);
            for (Map.Entry<String, String> e : went.entrySet()) {
                Check.that(into.get(e.getValue()).equals(had.get(e.getKey())), way[0] + " to " + way[1] + ": each its own wood");
                Check.that(!way[1].equals("grand_clover") || e.getKey().equals(e.getValue()), "the same decks, the same frames");
            }
        }
    }

    static void wiring() throws Exception {
        String keeper = Files.readString(SRC.resolve("fleet/DoorKeeper.java"));
        String ship = Files.readString(SRC.resolve("fleet/FleetShip.java"));
        Check.that(keeper.contains("Child") && keeper.contains("Civilian") && keeper.contains("SeaFighter"), "spouses, children and crew open doors");
        Check.that(keeper.contains("level.m_6907_()") && keeper.split("this.people\\(\\)").length == 3, "a door minds the players about her too");
        Check.that(ship.contains("if (this.doors.comes(level, mob, nav, path, st.navIndex, l)) {") && ship.contains("this.doors.tick(level)") && ship.contains("tag.m_128359_(\"doors\""),
            "her people open and shut them, and they are kept as they stand");
        Check.that(Files.readString(SRC.resolve("fleet/Decks.java")).contains("walked ? s.walked() : s.hull()"), "feet meet her with her doors");
        Check.that(Files.readString(SRC.resolve("fleet/ShipShots.java")).contains("ship.met().shotMet"), "shots do");
        Check.that(Files.readString(SRC.resolve("server/FurnitureServer.java")).contains("Dockyard.clear(ship.met()"), "hands do");
    }
}
