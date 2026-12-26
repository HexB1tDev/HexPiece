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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 1.8.8: a ship's guns wherever her captain wants them on her open deck (pure: client/fleet/KitAim aims and shows them, server/ShipGunServer
 * sets them). Every hull still carries as many guns as she has gun slots; a slot's gun stands at the slot's own place, its home, until it
 * is given another: a spot of any deck under the open sky, on an eighth of a block, its barrel to any of 24 points.
 *
 * <p>A place is good when the gun's carriage stands level on her planks with no roof over it, clear of her walls, masts, rails, furniture and
 * other guns; its barrel swings free from one end of its traverse to the other; its shot leaves her without meeting a cabin or a mast of her
 * own; its gunner has room behind it; and nobody's way to a stair, a door or the helm is shut by it ({@link Passage}).
 *
 * <p>{@link ShipTypes#fitted} lays a placed gun's solids, muzzles, gunner and pivots out at its place ({@link #moved}); {@link ShipPose} turns
 * its bones there. A place belongs to one hull: made into another, her guns go to that hull's homes.
 */
public final class GunPlaces {
    /** A place's step on her deck (blocks) and round (degrees). */
    public static final double CELL = 0.125;
    public static final int STEP = 15;
    /** A roof this near over the planks covers a gun (blocks). */
    static final double SKY = 5.0;
    /** How uneven her planks may be under a carriage (her deck's own sheer toward her ends). */
    static final double UNEVEN = 0.13;
    /** How far a carriage's rim may lean over her rail or her deck's edge, as her guns do at their homes; never so far that its middle is off her planks. */
    static final double RIM = 0.4;
    static final double LEAN = 0.7;
    /** The finest the carriage's footing and its barrel's sweep are looked at (blocks). */
    static final double FINE = 0.125;
    /** The barrel's half thickness, as it swings past her timbers. */
    static final double BARREL = 0.08;
    /** The shot is followed this far (blocks), its ball this thick, laid level and raised. */
    static final double SHOT = 60.0;
    static final double BALL = 0.15;
    static final double[] LAID = {0.0, 6.0};
    /** How near a home one must look for the gun to go home. */
    static final double HOME = 0.7;
    /** How far a gunner stands behind the middle of a gun whose own gunner stands on another deck. */
    static final double BEHIND = 2.35;

    /** A gun's place: x and z in {@link #CELL}s, her floor's index (fleet/DeckGrid), its barrel's heading in {@link #STEP}s from her bow to starboard. */
    public record Place(int x, int z, int floor, int heading) {
        public double atX() {
            return this.x * CELL;
        }

        public double atZ() {
            return this.z * CELL;
        }

        @Override
        public String toString() {
            return this.x + "," + this.z + "," + this.floor + "," + this.heading;
        }

        /** As written by {@link #toString}, or null. */
        public static Place parse(String text) {
            String[] n = text == null ? new String[0] : text.split(",");
            if (n.length != 4) {
                return null;
            }
            try {
                return new Place(Integer.parseInt(n[0]), Integer.parseInt(n[1]), Integer.parseInt(n[2]), Integer.parseInt(n[3]));
            } catch (NumberFormatException bad) {
                return null;
            }
        }
    }

    /** A gun laid out at its place: its slot, itself, its points and pivots there, and how far each of its bones' roots is moved: {turn, x, y, z}. */
    record Moved(ShipType.Slot slot, ShipType.Gun gun, Map<String, ShipType.Point> points, Map<String, double[]> pivots, Map<String, double[]> roots) {
    }

    /** What a kit in hand is aimed at: the slot it would fill, its place (null: the slot's home), where that is, and why not (null: it fits). */
    public record Aim(String socket, Place place, int heading, double x, double y, double z, String why) {
    }

    private GunPlaces() {
    }

    // ------------------------------------------------------------------------------------------------------------ her guns

    public static boolean holds(ShipType.Slot slot) {
        return slot != null && gunKind(slot.kind());
    }

    public static boolean gunKind(String kind) {
        return kind.equals("deck_cannon_kit") || kind.equals("triple_turret_kit");
    }

    /** The gun of {@code slot}, or null. */
    static ShipType.Gun gun(ShipType bare, ShipType.Slot slot) {
        for (ShipType.Gun g : bare.allGuns) {
            if (slot.socket().equals(g.socket())) {
                return g;
            }
        }
        return null;
    }

    /** The way a bore points, in degrees from her bow to starboard. */
    static double heading(double[] forward) {
        return Math.floorMod(Math.round(Math.toDegrees(Math.atan2(forward[0], -forward[2])) * 1000.0), 360000L) / 1000.0;
    }

    /** {@link #heading} as the nearest {@link #STEP}. */
    static int step(double degrees) {
        return Math.floorMod((int) Math.round(degrees / STEP), 360 / STEP);
    }

    public static int more(int heading, int way) {
        return Math.floorMod(heading + way, 360 / STEP);
    }

    /** The heading of whoever looks along {@code look} (her frame). */
    public static int along(double[] look) {
        return step(Math.toDegrees(Math.atan2(look[0], -look[2])));
    }

    /** Where a gun stands now, its heading in steps (its home's nearest). */
    public static int headingOf(ShipType now, String socket) {
        Place p = now.gunPlaces.get(socket);
        ShipType.Slot slot = now.bare.slot(socket);
        ShipType.Gun g = slot == null ? null : gun(now.bare, slot);
        return p != null ? p.heading() : g == null ? 0 : step(heading(g.forward()));
    }

    // ------------------------------------------------------------------------------------------------------------ her deck

    /** Her deck's height at a place, or NaN: her highest planks there no more than a third of a block off the floor it names. */
    public static double deck(ShipType bare, Place p) {
        Dockyard.Rooms rooms = Dockyard.rooms(bare.id, bare.shell);
        DeckGrid.Floor f = rooms == null ? null : rooms.grid.floor(p.floor());
        return f == null ? Double.NaN : top(bare, p.atX(), p.atZ(), f.y);
    }

    /** The top of her planks about the height {@code y} at (x, z), or NaN. */
    private static double top(ShipType bare, double x, double z, double y) {
        double top = Double.NaN;
        for (int i : bare.grid[bare.cellX(x) * bare.gridZ + bare.cellZ(z)]) {
            Prism s = bare.solids[i];
            if (Math.abs(s.maxY - y) < 0.34 && !s.rail && Dockyard.inside(s, x, z) && !(s.maxY <= top)) {
                top = s.maxY;
            }
        }
        return top;
    }

    /** Only the places that may be read: a gun slot's, on her deck. The rest go home. */
    public static Map<String, Place> valid(ShipType bare, java.util.Collection<String> installed, Map<String, Place> places) {
        Map<String, Place> out = new TreeMap<>();
        for (Map.Entry<String, Place> e : places.entrySet()) {
            Place p = e.getValue();
            if (p != null && installed.contains(e.getKey()) && holds(bare.slot(e.getKey())) && p.heading() >= 0 && p.heading() < 360 / STEP
                && p.atX() > bare.minX && p.atX() < bare.maxX && p.atZ() > bare.minZ && p.atZ() < bare.maxZ && !Double.isNaN(deck(bare, p))) {
                out.put(e.getKey(), p);
            }
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------------------ a gun moved

    /** The gun of {@code socket} laid out at {@code p} (on her deck: {@link #deck}). */
    static Moved moved(ShipType bare, String socket, Place p) {
        ShipType.Slot slot = bare.slot(socket);
        ShipType.Gun g = gun(bare, slot);
        double[] a = slot.anchor();
        double y = deck(bare, p);
        // rotY(turn) takes its bore from its home's heading to the place's
        double turn = Math.toRadians(heading(g.forward()) - p.heading() * STEP);
        double[] to = {p.atX(), y, p.atZ()};
        Map<String, ShipType.Point> points = new LinkedHashMap<>();
        double[] v = new double[3];
        for (String name : g.muzzles()) {
            ShipType.Point m = bare.points.get(name);
            put(a, to, turn, m.x(), m.y(), m.z(), v);
            points.put(name, new ShipType.Point(name, m.kind(), m.parent(), v[0], v[1], v[2], m.facing()));
        }
        double[] forward = turned(g.forward(), turn);
        ShipType.Point o = bare.points.get(g.operator());
        if (Math.abs(o.y() - a[1]) < 0.5) {
            put(a, to, turn, o.x(), o.y(), o.z(), v);
        } else {
            v[0] = to[0] - forward[0] * BEHIND; // (a turret worked from the deck below)
            v[2] = to[2] - forward[2] * BEHIND;
        }
        double floor = top(bare, v[0], v[2], y);
        points.put(o.name(), new ShipType.Point(o.name(), o.kind(), o.parent(), v[0], Double.isNaN(floor) ? y : floor, v[2], o.facing()));
        Map<String, double[]> pivots = new LinkedHashMap<>();
        for (String bone : new String[] {g.yawBone(), g.pitchBone(), g.recoilBone()}) {
            double[] q = bare.pivots.get(bone);
            if (q != null) {
                pivots.put(bone, put(a, to, turn, q[0], q[1], q[2], new double[3]));
            }
        }
        Map<String, double[]> roots = new LinkedHashMap<>();
        for (String root : roots(bare, slot)) {
            double[] q = bare.pivots.getOrDefault(root, a);
            put(a, to, turn, q[0], q[1], q[2], v);
            roots.put(root, new double[] {turn, v[0] - q[0], v[1] - q[1], v[2] - q[2]});
        }
        List<Prism> solids = new ArrayList<>();
        for (Prism s : slot.solids()) {
            put(a, to, turn, s.cx, 0.0, s.cz, v);
            double[] u = turned(new double[] {s.ux, 0.0, s.uz}, turn);
            solids.add(new Prism(s.id, s.minY + y - a[1], s.maxY + y - a[1], v[0], v[2], u[0], u[2], s.a, s.b));
        }
        ShipType.Slot there = new ShipType.Slot(slot.socket(), slot.kind(), to, slot.items(), List.copyOf(solids), slot.bones());
        ShipType.Gun gun = new ShipType.Gun(g.id(), g.yawBone(), g.pitchBone(), g.recoilBone(), g.restYaw() + Math.toDegrees(turn), forward,
            turned(g.lateral(), turn), g.muzzles(), g.operator(), g.yawMin(), g.yawMax(), g.pitchMin(), g.pitchMax(), g.socket());
        return new Moved(there, gun, points, pivots, roots);
    }

    private static double[] put(double[] from, double[] to, double turn, double x, double y, double z, double[] out) {
        GunAim.rotate(0.0, 1.0, 0.0, turn, x - from[0], y - from[1], z - from[2], out);
        out[0] += to[0];
        out[1] += to[1];
        out[2] += to[2];
        return out;
    }

    private static double[] turned(double[] way, double turn) {
        double[] out = new double[3];
        GunAim.rotate(0.0, 1.0, 0.0, turn, way[0], way[1], way[2], out);
        return out;
    }

    /** The bones the gun aimed at hangs from, and how far each is moved from its home: {turn, x, y, z}. */
    public static Map<String, double[]> roots(ShipType bare, Aim aim) {
        if (aim.place() != null) {
            return moved(bare, aim.socket(), aim.place()).roots();
        }
        Map<String, double[]> out = new LinkedHashMap<>();
        for (String root : roots(bare, bare.slot(aim.socket()))) {
            out.put(root, new double[4]);
        }
        return out;
    }

    /** Every bone of a slot's gun: its roots and all that hangs under them. */
    public static java.util.Set<String> bones(ShipType bare, String socket) {
        java.util.Set<String> roots = roots(bare, bare.slot(socket));
        java.util.Set<String> out = new java.util.HashSet<>(roots);
        for (String bone : bare.parents.keySet()) {
            for (String up = bone; up != null; up = bare.parents.get(up)) {
                if (roots.contains(up)) {
                    out.add(bone);
                    break;
                }
            }
        }
        return out;
    }

    /** The bones a slot's gun hangs from: each of its bones' topmost bone that is its alone (what a carriage stands on may hang beside the gun). */
    static java.util.Set<String> roots(ShipType bare, ShipType.Slot slot) {
        ShipType.Gun g = gun(bare, slot);
        java.util.Set<String> out = new java.util.TreeSet<>();
        for (String bone : slot.bones()) {
            String at = bone;
            for (String up = bare.parents.get(at); up != null && (up.equals(g.id()) || up.startsWith(g.id() + "_")); up = bare.parents.get(at)) {
                at = up;
            }
            out.add(at);
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------------------ whether it may stand there

    /** The carriage's footing: the rectangle about its solids, along its bore. */
    static Prism footing(ShipType.Slot slot, ShipType.Gun g) {
        double fx = g.forward()[0];
        double fz = g.forward()[2];
        double len = Math.hypot(fx, fz);
        fx /= len;
        fz /= len;
        double[] a = slot.anchor();
        double u0 = -0.3;
        double u1 = 0.3;
        double v0 = -0.3;
        double v1 = 0.3;
        double high = a[1] + 0.6;
        for (Prism s : slot.solids()) {
            double[] c = s.corners();
            for (int k = 0; k < 8; k += 2) {
                double u = (c[k] - a[0]) * fx + (c[k + 1] - a[2]) * fz;
                double v = -(c[k] - a[0]) * fz + (c[k + 1] - a[2]) * fx;
                u0 = Math.min(u0, u);
                u1 = Math.max(u1, u);
                v0 = Math.min(v0, v);
                v1 = Math.max(v1, v);
            }
            high = Math.max(high, s.maxY);
        }
        double u = (u0 + u1) * 0.5;
        double v = (v0 + v1) * 0.5;
        return new Prism(g.id() + "/footing", a[1], high, a[0] + fx * u - fz * v, a[2] + fz * u + fx * v, fx, fz, (u1 - u0) * 0.5, (v1 - v0) * 0.5);
    }

    /**
     * Why the gun of {@code socket} may not stand at {@code p} (null: it may; {@code p} null: its home, laid out for it, where only another
     * gun or a piece of furniture may be in its way). {@code now}: her type with all she carries but this gun.
     */
    public static String refused(ShipType now, String socket, Place p) {
        ShipType bare = now.bare;
        ShipType.Slot slot = bare.slot(socket);
        ShipType.Gun gun = holds(slot) ? gun(bare, slot) : null;
        if (gun == null) {
            return "No gun goes there";
        }
        Map<String, ShipType.Point> points = bare.points;
        if (p != null) {
            if (valid(bare, List.of(socket), Map.of(socket, p)).isEmpty()) {
                return "No deck to set it on there";
            }
            Moved m = moved(bare, socket, p);
            slot = m.slot();
            gun = m.gun();
            points = m.points();
        }
        Prism foot = footing(slot, gun);
        double y = slot.anchor()[1];
        for (ShipType.Slot other : now.slots) {
            if (!holds(other) || !now.installed.contains(other.socket()) || other.socket().equals(socket)) {
                continue;
            }
            if (Math.abs(other.anchor()[1] - y) < 2.0 && meet(foot, footing(other, live(now, other)), 0.02)) {
                return "Too near another gun";
            }
        }
        String near = furniture(now, foot);
        if (near != null) {
            return "Too near the " + near;
        }
        // (her guns' homes are laid out clear of each other's fire)
        Prism[] own = slot.solids().toArray(new Prism[0]);
        for (ShipType.Gun other : now.guns) {
            if (other.socket() != null && holds(now.slot(other.socket())) && (p != null || now.gunPlaces.containsKey(other.socket()))
                && sweep(bare, own, other, now.points, now.slot(other.socket())) != null) {
                return "It would be in another gun's line of fire";
            }
        }
        if (p == null) {
            return null;
        }
        String deck = deck(bare, foot, y);
        if (deck != null) {
            return deck;
        }
        for (ShipType.Point at : now.points.values()) {
            boolean helm = at.kind().equals("steer");
            boolean gunner = at.kind().equals("gunner");
            boolean winch = at.kind().equals("anchor");
            boolean rest = at.kind().equals("seat") || at.kind().equals("bed");
            if ((helm || gunner && works(now, at.name()) || winch || rest) && Math.abs(at.y() - y) < 1.5
                && foot.overlap(at.x(), at.z(), helm ? 0.6 : 0.3) > 0.0) {
                return helm ? "It would be in the helmsman's way" : gunner ? "It would be in another gunner's way"
                    : winch ? "It would be in the way of the anchor" : "Too near a seat or a bed";
            }
        }
        String sweep = sweep(bare, now.solids, gun, points, slot);
        if (sweep != null) {
            return sweep;
        }
        ShipType.Point o = points.get(gun.operator());
        DeckSolver solver = new DeckSolver();
        if (Double.isNaN(top(bare, o.x(), o.z(), y)) || Math.abs(o.y() - y) > 0.3 || solver.penetration(now, o.x(), o.y(), o.z(), 0.3, 1.8) > 0.01) {
            return "No room behind it for a gunner";
        }
        return ways(now).lets(p.floor(), foot) ? null : "It would block the way through";
    }

    /** Whether every gun of {@code places} may stand where it is on {@code bare} with all she carries. */
    public static boolean stand(ShipType bare, java.util.Collection<String> installed, Map<String, String> furniture, Map<String, Place> places) {
        if (valid(bare, installed, places).size() != places.size()) {
            return false;
        }
        for (Map.Entry<String, Place> e : places.entrySet()) {
            if (refused(without(bare, installed, furniture, places, e.getKey()), e.getKey(), e.getValue()) != null) {
                return false;
            }
        }
        return true;
    }

    /** Her type as she is but for the gun of {@code socket}. */
    public static ShipType without(ShipType bare, java.util.Collection<String> installed, Map<String, String> furniture, Map<String, Place> places, String socket) {
        List<String> rest = new ArrayList<>(installed);
        rest.remove(socket);
        Map<String, Place> others = new TreeMap<>(places);
        others.remove(socket);
        return ShipTypes.fitted(bare, rest, furniture, others);
    }

    /** The gun of a fitted slot as it stands now. */
    private static ShipType.Gun live(ShipType now, ShipType.Slot slot) {
        for (ShipType.Gun g : now.guns) {
            if (slot.socket().equals(g.socket())) {
                return g;
            }
        }
        return gun(now.bare, slot);
    }

    /** Whether the gunner's spot {@code name} is one of a gun she carries. */
    private static boolean works(ShipType now, String name) {
        for (ShipType.Gun g : now.guns) {
            if (g.operator().equals(name)) {
                return true;
            }
        }
        return false;
    }

    /** The name of her piece of furniture that stands in {@code foot}, or null (a rug is stood on). */
    private static String furniture(ShipType now, Prism foot) {
        Dockyard.Rooms rooms = now.furniture.isEmpty() ? null : Dockyard.rooms(now.id, now.shell);
        for (Map.Entry<String, String> e : rooms == null ? Map.<String, String>of().entrySet() : now.furniture.entrySet()) {
            Dockyard.Socket s = rooms.socket(now.furniture, e.getKey());
            Dockyard.Piece piece = Dockyard.piece(e.getValue());
            for (Prism q : s == null ? List.<Prism>of() : Dockyard.solids(s, piece)) {
                if (q.maxY > foot.minY + 0.05 && q.minY < foot.maxY && meet(foot, q, 0.02)) {
                    return Dockyard.name(e.getValue());
                }
            }
        }
        return null;
    }

    /** Whether {@code piece} set at {@code id} would stand in one of her guns or where its gunner does (her grid has only her hull in it). */
    public static boolean inWay(ShipType now, Dockyard.Rooms rooms, String id, String piece) {
        return inWay(now, rooms, now.furniture, id, piece);
    }

    /** As above, {@code furniture} aboard her with it. */
    static boolean inWay(ShipType now, Dockyard.Rooms rooms, Map<String, String> furniture, String id, String piece) {
        if (now.installed.isEmpty() || rooms == null) {
            return false;
        }
        Dockyard.Socket s = rooms.socket(furniture, id, piece);
        for (Prism q : s == null ? List.<Prism>of() : Dockyard.solids(s, Dockyard.piece(piece))) {
            for (String socket : now.installed) {
                ShipType.Slot slot = now.slot(socket);
                if (!holds(slot)) {
                    continue;
                }
                ShipType.Gun g = live(now, slot);
                Prism foot = footing(slot, g);
                ShipType.Point o = now.points.get(g.operator());
                if (q.maxY > foot.minY + 0.05 && q.minY < foot.maxY && meet(foot, q, 0.02)
                    || q.maxY > o.y() + 0.05 && q.minY < o.y() + 1.8 && q.overlap(o.x(), o.z(), 0.3) > 0.0) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Whether the planks under {@code foot} are level, hers, and under the open sky (null), or what is wrong with them. Its {@link #RIM} may
     * lean over a rail or an edge; never into a wall or a mast.
     */
    private static String deck(ShipType bare, Prism foot, double y) {
        int nu = (int) Math.ceil(2.0 * foot.a / FINE);
        int nv = (int) Math.ceil(2.0 * foot.b / FINE);
        double lean = Math.min(RIM, Math.min(foot.a, foot.b) * LEAN);
        for (int i = 0; i <= nu; i++) {
            for (int j = 0; j <= nv; j++) {
                double u = -foot.a + 2.0 * foot.a * i / nu;
                double v = -foot.b + 2.0 * foot.b * j / nv;
                double x = foot.cx + foot.ux * u - foot.uz * v;
                double z = foot.cz + foot.uz * u + foot.ux * v;
                boolean rim = foot.a - Math.abs(u) < lean || foot.b - Math.abs(v) < lean;
                double top = rim ? y : top(bare, x, z, y);
                if (Double.isNaN(top)) {
                    return "It would hang over the edge there";
                }
                if (Math.abs(top - y) > UNEVEN) {
                    return "The deck is not level enough there";
                }
                for (int k : bare.grid[bare.cellX(x) * bare.gridZ + bare.cellZ(z)]) {
                    Prism s = bare.solids[k];
                    if (s.maxY <= y + (rim ? 0.34 : UNEVEN) || s.minY > y + SKY || rim && s.rail || !Dockyard.inside(s, x, z)) {
                        continue;
                    }
                    return s.minY > foot.maxY + 0.2 ? "It needs open sky above it" : "Something is in the way there";
                }
            }
        }
        return null;
    }

    /** Whether the barrel of {@code gun}, standing at {@code slot}, swings and shoots free of {@code solids} (null), or why not. */
    private static String sweep(ShipType bare, Prism[] solids, ShipType.Gun gun, Map<String, ShipType.Point> points, ShipType.Slot slot) {
        double[] a = slot.anchor();
        ShipType.Slot home = bare.slot(slot.socket());
        double[] pivot = bare.pivots.get(gun.pitchBone());
        double turn = Math.toRadians(heading(gun(bare, home).forward()) - heading(gun.forward()));
        double[] p = put(home.anchor(), a, turn, pivot[0], pivot[1], pivot[2], new double[3]);
        double[] way = new double[3];
        double[] v = new double[3];
        for (String name : gun.muzzles()) {
            ShipType.Point m = points.get(name);
            for (int k = -2; k <= 2; k++) {
                double yaw = Math.toRadians((k < 0 ? -gun.yawMin() : gun.yawMax()) * k * 0.5);
                GunAim.rotate(0.0, 1.0, 0.0, yaw, m.x() - a[0], m.y() - p[1], m.z() - a[2], v);
                GunAim.rotate(0.0, 1.0, 0.0, yaw, p[0] - a[0], 0.0, p[2] - a[2], way);
                if (hit(solids, a[0] + way[0], p[1], a[2] + way[2], v[0] - way[0], v[1], v[2] - way[2], BARREL, true)) {
                    return "No room for its barrel to swing";
                }
            }
            double[] f = gun.forward();
            for (double laid : LAID) {
                double up = Math.tan(Math.toRadians(laid)) * SHOT;
                if (hit(solids, m.x(), m.y(), m.z(), f[0] * SHOT, up, f[2] * SHOT, BALL, false)) {
                    return "The ship is in the way of its shot";
                }
            }
        }
        return null;
    }

    /** Whether the way from (x, y, z) by (dx, dy, dz) meets a solid of hers; {@code rails}: her rails too. */
    private static boolean hit(Prism[] solids, double x, double y, double z, double dx, double dy, double dz, double thick, boolean rails) {
        for (Prism s : solids) {
            if ((rails || !s.rail) && s.met(x, y, z, dx, dy, dz, thick) >= 0.0) {
                return true;
            }
        }
        return false;
    }

    /** Whether two upright solids' rectangles overlap by more than {@code slack} on every axis. */
    static boolean meet(Prism p, Prism q, double slack) {
        double[] axes = {p.ux, p.uz, -p.uz, p.ux, q.ux, q.uz, -q.uz, q.ux};
        for (int k = 0; k < 8; k += 2) {
            double ax = axes[k];
            double az = axes[k + 1];
            double gap = Math.abs((p.cx - q.cx) * ax + (p.cz - q.cz) * az);
            if (gap >= half(p, ax, az) + half(q, ax, az) - slack) {
                return false;
            }
        }
        return true;
    }

    private static double half(Prism p, double ax, double az) {
        return p.a * Math.abs(p.ux * ax + p.uz * az) + p.b * Math.abs(-p.uz * ax + p.ux * az);
    }

    /** Her ways as she is furnished and armed now, kept for the ship last asked about. */
    private static String waysOf = "";
    private static Passage ways;

    private static synchronized Passage ways(ShipType now) {
        if (!now.key.equals(waysOf) || ways == null) {
            Dockyard.Rooms rooms = Dockyard.rooms(now.id, now.shell);
            Passage p = new Passage(rooms, now.bare, true);
            for (Map.Entry<String, String> e : now.furniture.entrySet()) {
                p.take(now.furniture, e.getKey(), e.getValue());
            }
            for (String socket : now.installed) {
                ShipType.Slot slot = now.slot(socket);
                Place at = now.gunPlaces.get(socket);
                int floor = at != null ? at.floor() : holds(slot) ? floor(rooms, slot.anchor()) : -1;
                if (floor >= 0) {
                    p.take(floor, footing(slot, live(now, slot)));
                }
            }
            ways = p;
            waysOf = now.key;
        }
        return ways;
    }

    /** The floor of hers a home at {@code at} stands on (-1: none of them). */
    private static int floor(Dockyard.Rooms rooms, double[] at) {
        int best = -1;
        double off = 1.0;
        for (DeckGrid.Floor f : rooms.grid.floors) {
            double d = Math.abs(f.y - at[1]);
            if (d < off && at[0] >= f.x0 && at[2] >= f.z0 && at[0] <= f.x0 + (double) f.w / rooms.grid.res && at[2] <= f.z0 + (double) f.h / rooms.grid.res) {
                off = d;
                best = f.index;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------------------------ aiming

    /**
     * Where a kit of {@code kind} in hand would stand its gun: the spot of her deck looked at, or the empty home looked at. {@code heading}: how it
     * is turned ({@link #STEP}s; -1: along the look, a home's as built). Null when no deck of hers is looked at.
     */
    public static Aim aim(ShipType now, String kind, int heading, double[] eye, double[] look) {
        ShipType bare = now.bare;
        double t = Dockyard.wallHit(now, eye, look, KitPick.REACH);
        if (t < 0.0) {
            return null;
        }
        double x = eye[0] + look[0] * t;
        double y = eye[1] + look[1] * t;
        double z = eye[2] + look[2] * t;
        ShipType.Slot into = null;
        double nearest = Double.MAX_VALUE;
        ShipType.Slot home = null;
        double at = HOME;
        boolean any = false;
        for (ShipType.Slot slot : bare.slots) {
            if (!slot.kind().equals(kind)) {
                continue;
            }
            any = true;
            if (now.installed.contains(slot.socket())) {
                continue;
            }
            double[] a = slot.anchor();
            double d = Math.hypot(a[0] - x, a[2] - z) + Math.abs(a[1] - y) * 0.5;
            if (d < nearest) {
                nearest = d;
                into = slot;
            }
            if (d < at && (heading < 0 || heading == step(heading(gun(bare, slot).forward())))) {
                at = d;
                home = slot;
            }
        }
        Dockyard.Rooms rooms = Dockyard.rooms(bare.id, bare.shell);
        if (rooms == null) {
            return null;
        }
        if (home != null) {
            double[] a = home.anchor();
            return new Aim(home.socket(), null, step(heading(gun(bare, home).forward())), a[0], a[1], a[2], refused(now, home.socket(), null));
        }
        int points = heading < 0 ? along(look) : heading;
        if (into == null) {
            return new Aim("", null, points, x, y, z, any ? "All her mounts for this gun are taken" : "She has no mount for this gun");
        }
        int floor = -1;
        double off = 0.6;
        for (DeckGrid.Floor f : rooms.grid.floors) {
            if (Math.abs(f.y - y) < off && !Double.isNaN(top(bare, x, z, f.y))) {
                off = Math.abs(f.y - y);
                floor = f.index;
            }
        }
        if (floor < 0) {
            return null;
        }
        Place p = new Place((int) Math.round(x / CELL), (int) Math.round(z / CELL), floor, points);
        double top = deck(bare, p);
        return Double.isNaN(top) ? null : new Aim(into.socket(), p, points, p.atX(), top, p.atZ(), refused(now, into.socket(), p));
    }

    /** The slot of the gun of hers looked at within reach and in sight, or null. */
    public static String looked(ShipType now, double[] eye, double[] look) {
        String best = null;
        double near = 1.0;
        double reach = KitPick.REACH;
        for (ShipType.Slot slot : now.slots) {
            if (!holds(slot) || !now.installed.contains(slot.socket())) {
                continue;
            }
            Prism f = footing(slot, live(now, slot));
            Prism body = new Prism(f.id, f.minY, f.maxY + 0.5, f.cx, f.cz, f.ux, f.uz, f.a, f.b);
            double t = body.met(eye[0], eye[1], eye[2], look[0] * reach, look[1] * reach, look[2] * reach, 0.05);
            if (t >= 0.0 && t < near && Dockyard.clear(now, eye, look, t * reach, "")) {
                near = t;
                best = slot.socket();
            }
        }
        return best;
    }

    /** Where the gun of {@code socket} stands turned {@code way} (1: to starboard, -1) from how it stands now, the next heading it fits at; null if none. */
    public static Place turned(ShipType without, String socket, Place now, int way) {
        ShipType bare = without.bare;
        ShipType.Slot slot = bare.slot(socket);
        Place from = now;
        if (from == null) {
            Dockyard.Rooms rooms = Dockyard.rooms(bare.id, bare.shell);
            double[] a = slot.anchor();
            for (DeckGrid.Floor f : rooms == null ? List.<DeckGrid.Floor>of() : rooms.grid.floors) {
                if (from == null && Math.abs(f.y - a[1]) < 0.35 && !Double.isNaN(top(bare, a[0], a[2], f.y))) {
                    from = new Place((int) Math.round(a[0] / CELL), (int) Math.round(a[2] / CELL), f.index, step(heading(gun(bare, slot).forward())));
                }
            }
        }
        for (int k = 1; from != null && k < 360 / STEP; k++) {
            Place to = new Place(from.x(), from.z(), from.floor(), more(from.heading(), way * k));
            if (refused(without, socket, to) == null) {
                return to;
            }
        }
        return null;
    }

    /** Where a gun stands, in words: its slot's name at home, else which way it faces. */
    public static String words(ShipType now, String socket) {
        Place p = now.gunPlaces.get(socket);
        return p == null ? Shipwright.slotName(socket) : "Facing " + side(p.heading());
    }

    /** The side of hers a heading looks to, in words. */
    public static String side(int heading) {
        return SIDES[Math.floorMod((int) Math.round(heading * STEP / 45.0), 8)];
    }

    private static final String[] SIDES = {"the bow", "the starboard bow", "starboard", "the starboard quarter", "aft", "the port quarter", "port", "the port bow"};

    /** Places as her outfit is saved: "gun__port_1=x,z,floor,heading;...". */
    public static String pack(Map<String, Place> places) {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, Place> e : places.entrySet()) {
            out.append(out.length() == 0 ? "" : ";").append(e.getKey()).append('=').append(e.getValue());
        }
        return out.toString();
    }

    public static Map<String, Place> unpack(String text) {
        Map<String, Place> out = new TreeMap<>();
        for (String one : text.split(";")) {
            int eq = one.indexOf('=');
            Place p = eq > 0 ? Place.parse(one.substring(eq + 1)) : null;
            if (p != null) {
                out.put(one.substring(0, eq), p);
            }
        }
        return out;
    }
}
