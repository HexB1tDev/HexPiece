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
import java.util.List;
import java.util.Map;

/**
 * The doors hung in a ship's door frames (pure). Every hull's frames are written with her floors (tools/doors.py: DeckGrid.doors); a door is
 * a piece of furniture whose place is a frame ({@code d<frame>}) in place of squares of her floor, so it is hung, taken down, kept and
 * carried to another hull as every other piece is. A narrow frame takes it as one leaf, a wide one as two.
 *
 * <p>Shut, a door is a wall: nobody walks, reaches, looks or shoots through it. It opens away from whoever opens it, so its leaves never
 * swing into them, or toward them where something stands in the way there; open, its leaves stand square to their wall, each a thin wall of
 * its own. What is solid changes at once, as Minecraft's own doors do; what is seen swings in the kits' {@link #SWING} ticks.
 */
public final class Doors {
    /** How a door stands: shut, or open with its leaves toward her stern or her bow (the way they point along her length). */
    public static final int SHUT = 0;
    public static final int AFT = 1;
    public static final int FORE = -1;
    /** A leaf's thickness, and how far its hinge is in from the frame's side (blocks). */
    public static final double THICK = 0.14;
    public static final double INSET = 0.008;
    /** A frame narrower than this takes one leaf. */
    static final double WIDE = 1.3;
    /** The kits' models: how high they are and where their hinges are off their middle, one leaf and two (blocks). */
    static final double HIGH = 2.0;
    static final double HINGE_ONE = 7.87 / 16.0;
    static final double HINGE_TWO = 15.87 / 16.0;
    /** How far their leaves reach from their hinges: one, and each of two (blocks). */
    static final double LEAF_ONE = 15.71 / 16.0;
    static final double LEAF_TWO = 15.72 / 16.0;
    /** The kits' clips: how long a door swings (0.36 s, in ticks), and how far it is by when (parts of that time, degrees). */
    public static final double SWING = 7.2;
    private static final double[] WHEN = {0.0, 0.25, 0.75, 1.0};
    private static final double[] TURNED = {0.0, 14.0, 78.0, 90.0};
    /** How near her side of the frame a body is in a door's way as it shuts (blocks past the leaf's own thickness). */
    static final double ROOM = 0.02;
    /** From how near one who walks her decks opens the door before them, and how far off all have to be for it to be shut behind them. */
    public static final double OPENS = 1.25;
    public static final double SHUTS = 1.15;
    /** How long a door someone walked through stands open once nobody is by it (ticks). */
    public static final int LINGERS = 8;

    /** One of her door frames: its number, the room behind it, the middle of its sill (her frame), its width and height (blocks). */
    public record Frame(int index, String room, double x, double y, double z, double width, double height) {
        /** Whether it takes one leaf. */
        public boolean single() {
            return this.width < WIDE;
        }

        /** How long a leaf is in it. */
        public double leaf() {
            return this.single() ? this.width : this.width * 0.5;
        }

        /** The door's box in it (her frame), shut. */
        double[] box() {
            return new double[] {this.x - this.width * 0.5, this.y, this.z - THICK * 0.5, this.x + this.width * 0.5, this.y + this.height, this.z + THICK * 0.5};
        }

        /** Where a door in it is hung (Dockyard's place). */
        public String socket() {
            return Doors.socket(this.index);
        }
    }

    private Doors() {
    }

    /** The place of a door in frame {@code index}. */
    public static String socket(int index) {
        return Dockyard.DOOR + Integer.toString(index);
    }

    /** Whether {@code p} is a door. */
    public static boolean is(Dockyard.Piece p) {
        return p != null && Dockyard.DOORS.equals(p.behavior());
    }

    /** The frame a door hung at {@code socket} stands in, or null. */
    public static Frame frame(Dockyard.Rooms rooms, String socket) {
        Dockyard.Place at = rooms == null ? null : Dockyard.place(socket);
        return at == null || at.kind() != Dockyard.DOOR || at.x() >= rooms.grid.doors.size() ? null : rooms.grid.doors.get(at.x());
    }

    /** Her hung doors, place to frame. */
    public static Map<String, Frame> hung(Dockyard.Rooms rooms, Map<String, String> furniture) {
        Map<String, Frame> out = new java.util.LinkedHashMap<>();
        for (Map.Entry<String, String> e : furniture.entrySet()) {
            if (is(Dockyard.piece(e.getValue()))) {
                Frame f = frame(rooms, e.getKey());
                if (f != null) {
                    out.put(e.getKey(), f);
                }
            }
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------------------ its leaves

    /** What of a door is solid as it stands ({@link #SHUT}, {@link #AFT}, {@link #FORE}), named as furniture's solids are. */
    public static List<Prism> solids(Frame f, String socket, int side) {
        String id = "furniture/" + socket;
        List<Prism> out = new ArrayList<>();
        if (side == SHUT) {
            double[] b = f.box();
            out.add(Prism.box(id, b[0], b[1], b[2], b[3], b[4], b[5]));
            return out;
        }
        for (int k = 0; k < (f.single() ? 1 : 2); k++) {
            double x = hinge(f, k);
            double end = f.z + side * (f.leaf() - INSET);
            out.add(Prism.box(id + (k == 0 ? "" : "_" + k), x - THICK * 0.5, f.y, Math.min(f.z, end), x + THICK * 0.5, f.y + f.height, Math.max(f.z, end)));
        }
        return out;
    }

    /** Where leaf {@code k}'s hinge is across her: the first to port, the second to starboard. */
    static double hinge(Frame f, int k) {
        return f.x + (k == 0 ? -1.0 : 1.0) * (f.width * 0.5 - INSET);
    }

    /** How far a door is open (0 to 90 degrees) {@code ticks} after it was shut or fully open, on its way ({@code opening}) or back. */
    public static double turned(double ticks, boolean opening) {
        double t = Math.max(0.0, Math.min(1.0, ticks / SWING));
        double u = opening ? t : 1.0 - t;
        for (int i = 1; i < WHEN.length; i++) {
            if (u <= WHEN[i]) {
                return TURNED[i - 1] + (TURNED[i] - TURNED[i - 1]) * (u - WHEN[i - 1]) / (WHEN[i] - WHEN[i - 1]);
            }
        }
        return TURNED[TURNED.length - 1];
    }

    /** The model a door hangs in {@code f} as: the kit's of one leaf or of two. */
    public static String geo(Dockyard.Piece p, Frame f) {
        return f.single() ? p.litGeo() : p.geo();
    }

    /**
     * Its leaves as they stand {@code angle} degrees open (below 0: toward her bow), fitted to the frame: each leaf as wide and as high as the
     * frame asks for, hung on its own side of it.
     */
    public static void pose(Frame f, double angle, Decor.Pose pose) {
        double kit = f.single() ? HINGE_ONE : HINGE_TWO;
        double wide = f.single() ? (f.width - 2.0 * INSET) / LEAF_ONE : (f.leaf() - INSET) / LEAF_TWO; // (two leaves meet with no light between)
        for (int k = 0; k < (f.single() ? 1 : 2); k++) {
            double way = k == 0 ? -1.0 : 1.0;
            double[] v = pose.at(k == 0 ? "leaf_left" : "leaf_right");
            v[Decor.Pose.RY] = way * angle;
            v[Decor.Pose.X] = way * (f.width * 0.5 - INSET - kit) * 16.0;
            v[Decor.Pose.SX] = wide;
            v[Decor.Pose.SY] = f.height / HIGH;
        }
    }

    // ------------------------------------------------------------------------------------------------------------ hanging one

    /**
     * Why no door is hung in {@code f} with her furniture as it is, or null: something of hers in the doorway, or in the way of its leaves on
     * both sides.
     */
    static String refused(Dockyard.Rooms rooms, Map<String, String> furniture, Frame f) {
        String near = null;
        for (Map.Entry<String, String> e : furniture.entrySet()) {
            Dockyard.Piece p = Dockyard.piece(e.getValue());
            Dockyard.Socket at = p == null || is(p) || Dockyard.flat(p) ? null : rooms.socket(furniture, e.getKey());
            if (at == null) {
                continue;
            }
            if (Dockyard.meets(at, p, f.x, f.z, sill(f))) {
                return "Too near the " + Dockyard.name(p.id());
            }
            near = near == null && (Dockyard.meets(at, p, f.x, f.z, swings(f, FORE)) || Dockyard.meets(at, p, f.x, f.z, swings(f, AFT))) ? p.id() : near;
        }
        return opens(rooms, furniture, f) ? null : near == null ? "It would not open there" : "The " + Dockyard.name(near) + " is in its way";
    }

    /** Whether a piece at {@code at} ({@code furniture} without it) would stand in the doorway of a hung door, or leave it no side to open to. */
    static boolean inWay(Dockyard.Rooms rooms, Map<String, String> furniture, Dockyard.Socket at, Dockyard.Piece p) {
        if (at == null || p == null || is(p) || Dockyard.flat(p)) {
            return false;
        }
        Map<String, String> with = null;
        for (Frame f : hung(rooms, furniture).values()) {
            if (Dockyard.meets(at, p, f.x, f.z, sill(f))) {
                return true;
            }
            if (Dockyard.meets(at, p, f.x, f.z, swings(f, FORE)) || Dockyard.meets(at, p, f.x, f.z, swings(f, AFT))) {
                if (with == null) {
                    with = new java.util.TreeMap<>(furniture);
                    with.put(at.socket(), p.id());
                }
                if (!opens(rooms, with, f) && opens(rooms, furniture, f)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Whether a door in {@code f} opens to either side in her hull with {@code furniture} standing there. */
    static boolean opens(Dockyard.Rooms rooms, Map<String, String> furniture, Frame f) {
        ShipType t = ShipTypes.get(rooms.ship);
        if (t == null) {
            return true;
        }
        List<Prism> more = new ArrayList<>();
        for (Map.Entry<String, String> e : furniture.entrySet()) {
            Dockyard.Piece p = Dockyard.piece(e.getValue());
            Dockyard.Socket at = p == null || is(p) ? null : rooms.socket(furniture, e.getKey());
            if (at != null && Math.abs(at.x() - f.x) < 6.0 && Math.abs(at.z() - f.z) < 6.0) {
                more.addAll(Dockyard.solids(at, p));
            }
        }
        boolean[] free = rooms.swings(f.index);
        return free[0] && (more.isEmpty() || free(t.bare, f, FORE, more)) || free[1] && (more.isEmpty() || free(t.bare, f, AFT, more));
    }

    /** The doorway itself, and the room its leaves and whoever walks past them need on one side (boxes about the sill's middle, y in her frame). */
    private static double[] sill(Frame f) {
        return new double[] {-f.width * 0.5, f.y, -0.3, f.width * 0.5, f.y + f.height, 0.3};
    }

    private static double[] swings(Frame f, int side) {
        double far = f.leaf() + PAST;
        return new double[] {-f.width * 0.5, f.y, side > 0 ? 0.0 : -far, f.width * 0.5, f.y + f.height, side > 0 ? far : 0.0};
    }

    /** The frame of {@code to} (another hull's) nearest to where the door at {@code socket} hung: on the same height, then along her; null: none free. */
    static String match(Dockyard.Rooms from, String socket, Dockyard.Rooms to, Map<String, String> into, String piece) {
        Frame was = frame(from, socket);
        String best = null;
        double least = Double.MAX_VALUE;
        for (Frame f : to.grid.doors) {
            double off = was == null ? f.index : Math.abs(f.y - was.y) * 8.0 + Math.abs(f.z - was.z) + (f.single() == was.single() ? 0.0 : 0.5);
            if (off < least && Dockyard.refused(to, into, f.socket(), piece) == null) {
                best = f.socket();
                least = off;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------------------------ opening one

    /** How finely a leaf's way is looked over (blocks), and in how many turns of its swing. */
    private static final double STEP = 0.14;
    private static final int TURNS = 6;

    /** How wide a way has to be left straight out of the doorway between its open leaves, and how far past their ends (blocks). */
    private static final double WAY = 0.7;
    private static final double PAST = 0.7;
    private static final double HALF_WAY = 0.1;

    /**
     * Whether a door in {@code f} can open to {@code side}: nothing solid of {@code t} where its leaves swing (what lies flat on the floor
     * apart), and a way left to walk out between them and past their ends.
     */
    static boolean free(ShipType t, Frame f, int side) {
        return free(t, f, side, List.of());
    }

    /** ... with {@code more} solids aboard her (furniture not in {@code t}). */
    private static boolean free(ShipType t, Frame f, int side, List<Prism> more) {
        double far = f.leaf();
        double out = f.z + side * (far + PAST);
        int[] at = new int[256];
        int n = t.near(f.x - f.width * 0.5, Math.min(f.z, out), f.x + f.width * 0.5, Math.max(f.z, out), at, new boolean[t.solids.length]);
        List<Prism> near = new ArrayList<>(more);
        for (int i = 0; i < n; i++) {
            near.add(t.solids[at[i]]);
        }
        double lo = f.y + 0.2;
        double hi = f.y + f.height - 0.1;
        if (!leads(t, f, side, near)) {
            return false;
        }
        for (Prism p : near) {
            if (p.maxY <= lo || p.minY >= hi) {
                continue;
            }
            for (int k = 0; k < (f.single() ? 1 : 2); k++) {
                double x = hinge(f, k);
                for (int a = 1; a <= TURNS; a++) {
                    double turn = Math.PI * 0.5 * a / TURNS;
                    for (double r = 0.2; r <= far; r += STEP) {
                        if (Dockyard.inside(p, x + (k == 0 ? 1.0 : -1.0) * r * Math.cos(turn), f.z + side * r * Math.sin(turn))) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    /** Whether a way as wide as {@link #WAY}, on her floor or her stairs, leads straight from the sill to {@link #PAST} the ends of its leaves. */
    private static boolean leads(ShipType t, Frame f, int side, List<Prism> near) {
        double lo = f.y + 0.65; // (a stair up or down from the doorway is walked)
        double hi = f.y + 1.8;
        double open = f.width * 0.5 - THICK;
        double run = 0.0;
        for (double x = -open; x <= open; x += 0.05) {
            boolean clear = true;
            for (Prism p : near) {
                for (double d = 0.1; d <= f.leaf() + PAST && clear && p.maxY > lo && p.minY < hi; d += 0.1) {
                    clear = !Dockyard.inside(p, f.x + x, f.z + side * d);
                }
            }
            run = clear ? run + 0.05 : 0.0;
            if (run >= WAY && walked(t, f, side, f.x + x - WAY * 0.5)) {
                return true;
            }
        }
        return false;
    }

    /** Whether there is floor all the way from the sill at {@code x} to {@link #PAST} the ends of its leaves, no step of it too high or deep. */
    private static boolean walked(ShipType t, Frame f, int side, double x) {
        DeckSolver solver = new DeckSolver();
        double y = f.y;
        for (double d = 0.0; d <= f.leaf() + PAST - HALF_WAY; d += 0.2) {
            double floor = solver.floorUnder(t, x, y + 0.62, f.z + side * d, HALF_WAY, 1.3);
            if (Double.isNaN(floor)) {
                return false;
            }
            y = floor;
        }
        return true;
    }

    /** Whether a body (feet's middle, half width, height; her frame) is where a leaf of the door stands once it is open to {@code side}. */
    public static boolean strikes(Frame f, int side, double x, double y, double z, double half, double height) {
        for (Prism p : solids(f, "", side)) {
            if (x + half > p.minX && x - half < p.maxX && z + half > p.minZ && z - half < p.maxZ && y + height > p.minY && y < p.maxY) {
                return true;
            }
        }
        return false;
    }

    /** Which way a door in {@code f} opens for someone at {@code z}: away from them, toward them if it cannot, {@link #SHUT} if neither. */
    public static int opens(ShipType t, Frame f, double z) {
        return opens(t, f, z, side -> false);
    }

    /** ... never to a side that is {@code taken} (someone stands where a leaf would). */
    public static int opens(ShipType t, Frame f, double z, java.util.function.IntPredicate taken) {
        int away = z < f.z ? AFT : FORE;
        return free(t, f, away) && !taken.test(away) ? away : free(t, f, -away) && !taken.test(-away) ? -away : SHUT;
    }

    /** Whether a body (feet's middle, half width, height; her frame) stands where the shut door is. */
    public static boolean within(Frame f, double x, double y, double z, double half, double height) {
        return Math.abs(x - f.x) < f.width * 0.5 + half && Math.abs(z - f.z) < THICK * 0.5 + half + ROOM && y < f.y + f.height && y + height > f.y + 0.05;
    }

    /** Whether someone at (x, y, z) is by the doorway, near enough that the door is held for them. */
    public static boolean by(Frame f, double x, double y, double z) {
        return Math.abs(x - f.x) < f.width * 0.5 + 0.4 && Math.abs(z - f.z) < SHUTS && Math.abs(y - f.y) < 1.0;
    }

    /** Whether the way from (ax, az) to (bx, bz) on the frame's own floor goes through its doorway. */
    public static boolean through(Frame f, double ax, double ay, double az, double bx, double by, double bz) {
        if (Math.min(ay, by) > f.y + 0.7 || Math.max(ay, by) < f.y - 0.7 || (az - f.z) * (bz - f.z) > 0.0 || az == bz) {
            return false;
        }
        double x = ax + (bx - ax) * (f.z - az) / (bz - az);
        return Math.abs(x - f.x) < f.width * 0.5;
    }

    /**
     * Whether one at ({@code x}, {@code y}, {@code z}) who walks {@code path} (places of {@code nav}, from its {@code from}th on) is about to
     * go through {@code f}: near it, and their way leads through it.
     */
    public static boolean comes(Frame f, DeckNav nav, int[] path, int from, double x, double y, double z) {
        if (Math.abs(z - f.z) > OPENS || Math.abs(x - f.x) > f.width * 0.5 + 0.8 || Math.abs(y - f.y) > 1.0) {
            return false;
        }
        double ax = x;
        double ay = y;
        double az = z;
        for (int i = Math.max(0, from); i < path.length; i++) {
            double bx = nav.nx[path[i]];
            double by = nav.ny[path[i]];
            double bz = nav.nz[path[i]];
            if (through(f, ax, ay, az, bx, by, bz)) {
                return true;
            }
            if (Math.abs(bz - f.z) > OPENS + 0.5) {
                return false;
            }
            ax = bx;
            ay = by;
            az = bz;
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------------------ in its words

    /** What a right-click does with it. */
    public static String verb(Dockyard.Piece p, boolean open) {
        return (open ? "Close the " : "Open the ") + Dockyard.name(p.id());
    }

    /** Minecraft's own door sounds: each wood its own. */
    public static String sound(Dockyard.Piece p, boolean open) {
        String wood = p.id().contains("shoji") ? "bamboo_wood_door" : p.id().contains("rosewood") ? "cherry_wood_door" : "wooden_door";
        return "block." + wood + (open ? ".open" : ".close");
    }
}
