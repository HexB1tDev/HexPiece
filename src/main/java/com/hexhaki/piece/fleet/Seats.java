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

/**
 * 5.1.8 (seats to sit on): where one sits aboard a ship, pure. Her own seats (the pack's seat points, kind "seat": the
 * starters' thwarts, the brigs' locker seats in the hold, the flagships' sea-chest seats) and the seats of her furniture (the cabin
 * collection's chairs, stools and benches, behaviour "seat": a bench seats two). A player sits by right-clicking one (a station of hers
 * after her guns, FleetShip), drawn sitting (FleetShip.shouldRiderSit for that rider alone), facing the way the seat faces (her own seats
 * face inboard, a piece's its front), free to look about but not behind; Shift stands up on the floor in front of it.
 *
 * <p>A seat point's height: her own seats' points stand a little over their seat (the pack's), so a seat's surface is the top of the
 * solid under its point; a piece's seat is its catalogue's seat height. A seat with a solid where a sitter's body would be (a piece set
 * over it, a wall) is no seat.
 */
public final class Seats {
    /** How far under a seat's surface the sitter's feet are (Minecraft's sitting pose: the thighs' underside 0.59 over the feet). */
    public static final double DROP = 0.59;
    /** How far in front of a seat one stands up (blocks), and how far from there the floor may be looked for. */
    public static final double STAND_OUT = 0.75;
    /** How far a sitter may look to either side of the seat's facing (degrees), as in a boat. */
    public static final float LOOK = 105.0F;
    /**
     * A chair's sitter sits back against its backrest: the hips this far in front of the piece's back edge (blocks: the collection's
     * backrests are 0.11 thick, a body's back 0.12 behind its hips, Minecraft's model at 0.9375).
     */
    static final double SIT_BACK = 0.23;
    /** Each sitter's width on a piece (a bench 1.32 wide seats two). */
    static final double PER_SITTER = 0.6;
    /** A sitter's body: its half width and how high over the seat it reaches. */
    static final double BODY_HALF = 0.2;
    static final double BODY_HIGH = 1.0;

    private Seats() {
    }

    /**
     * A seat: its name (her own point's, or its piece's place "#" its number), its piece's place (null for her own), its surface's middle
     * (her frame) and the way a sitter faces (degrees in her frame: 0 her bow, 90 her starboard).
     */
    public record Seat(String name, String socket, double x, double y, double z, double facing) {
    }

    /** Her seats, in a fixed order (her own as her points list them, then her pieces' as placed): the free ones only. */
    public static List<Seat> of(ShipType t) {
        List<Seat> out = new ArrayList<>();
        for (ShipType.Point p : t.points.values()) {
            if (!"seat".equals(p.kind())) {
                continue;
            }
            Seat s = p.parent() != null && p.parent().startsWith(FURNITURE) ? new Seat(p.name(), p.parent().substring(FURNITURE.length()),
                p.x(), p.y(), p.z(), p.facing()) : own(t, p);
            if (!blocked(t, s)) {
                out.add(s);
            }
        }
        return out;
    }

    /** A furniture seat's point's parent: this and its piece's place. */
    public static final String FURNITURE = "furniture:";

    /**
     * Her own seat at point {@code p}: its surface the top of the solid under it, facing inboard, the sitter's hips {@link #OWN_BACK} in
     * front of that seat's back edge (5.1.9: the starters' thwarts are 0.84 deep, their points at their middles; a sitter there sat
     * forward of the hull side at their back).
     */
    static Seat own(ShipType t, ShipType.Point p) {
        double top = Double.NaN;
        Prism seat = null;
        for (Prism s : t.solids) {
            if (s.overlap(p.x(), p.z(), 0.01) > 0.0 && s.maxY <= p.y() + 0.05 && s.maxY >= p.y() - 0.35 && !(top >= s.maxY)) {
                top = s.maxY;
                seat = s;
            }
        }
        double facing = Double.isFinite(p.facing()) ? p.facing() : p.x() < -0.3 ? 90.0 : p.x() > 0.3 ? 270.0 : 180.0;
        double x = p.x();
        double z = p.z();
        if (seat != null) {
            double f = Math.toRadians(facing);
            double dx = Math.sin(f);
            double dz = -Math.cos(f);
            // the seat's half depth along the facing, the point's place along it from the seat's middle, where the hips go
            double reach = seat.a * Math.abs(seat.ux * dx + seat.uz * dz) + seat.b * Math.abs(-seat.uz * dx + seat.ux * dz);
            double along = (x - seat.cx) * dx + (z - seat.cz) * dz;
            double want = -reach + OWN_BACK;
            if (want < along) {
                x += (want - along) * dx;
                z += (want - along) * dz;
            }
        }
        return new Seat(p.name(), null, x, Double.isNaN(top) ? p.y() - 0.12 : top, z, facing);
    }

    /** How far in front of her own seat's back edge its sitter's hips are (blocks: a body's back 0.12 behind its hips, a hair clear). */
    static final double OWN_BACK = 0.30;

    /** Whether something solid of hers stands where a sitter's body would be (over the seat, a body's height). */
    static boolean blocked(ShipType t, Seat s) {
        for (Prism p : t.solids) {
            if (p.maxY > s.y() + 0.05 && p.minY < s.y() + BODY_HIGH && p.overlap(s.x(), s.z(), BODY_HALF) > 0.0) {
                return true;
            }
        }
        return false;
    }

    /**
     * The seats of a piece at {@code socket} (fleet/Dockyard): one a {@link #PER_SITTER} of its width between its arms, side by side, at
     * its seat height, facing its front (the collection's models face -z: degrees -yaw in her frame); as points of kind "seat".
     */
    public static List<ShipType.Point> points(Dockyard.Socket socket, Dockyard.Piece piece) {
        List<ShipType.Point> out = new ArrayList<>();
        double[] b = piece.bounds();
        double[] across = Dockyard.cushions(piece);
        double width = across[1] - across[0];
        int n = Math.max(1, (int) Math.floor(width / PER_SITTER + 1e-9));
        // 5.1.9: a piece with a back (it stands over its seat) is sat in against it; a stool or a bench in its middle
        double cz = b[4] > piece.seatY() + 0.25 ? Math.max((b[2] + b[5]) * 0.5, b[5] - SIT_BACK) : (b[2] + b[5]) * 0.5;
        double facing = ((-socket.yaw()) % 360.0 + 360.0) % 360.0;
        double[] c = new double[3];
        for (int i = 0; i < n; i++) {
            double mx = across[0] + width * (i + 0.5) / n;
            Dockyard.toShip(socket, mx, cz, c);
            out.add(new ShipType.Point(socket.socket() + "#" + i, "seat", FURNITURE + socket.socket(), c[0], socket.y() + piece.seatY(), c[2],
                facing));
        }
        return out;
    }

    /** Where a sitter's feet are (her frame): under the seat's middle by {@link #DROP}. */
    public static void sit(Seat s, double[] out) {
        out[0] = s.x();
        out[1] = s.y() - DROP;
        out[2] = s.z();
    }

    /** The seat's facing as a direction in her frame (x, z). */
    public static void ahead(Seat s, double[] out) {
        double f = Math.toRadians(s.facing());
        out[0] = Math.sin(f);
        out[1] = -Math.cos(f);
    }

    /**
     * Where one stands up from seat {@code s} (her frame, feet): on her floor in front of it (then a little further, then beside it, then
     * behind it), the first place a body fits (nothing of hers from the floor to a head's height over it); else on the seat itself. Pure:
     * from her solids alone (her walking graph is built apart from the game and may not be there yet).
     */
    public static void stand(ShipType t, Seat s, double[] out) {
        double[] d = new double[2];
        ahead(s, d);
        // (a rug lies on its floor: one gets up from it onto that very floor)
        boolean rug = rug(t, s);
        double low = s.y() - (rug ? FLOOR_MIN : FLOOR_MAX);
        double high = s.y() + (rug ? 0.01 : -FLOOR_MIN);
        for (double[] at : TRIES) {
            double fx = s.x() + d[0] * at[0] - d[1] * at[1];
            double fz = s.z() + d[1] * at[0] + d[0] * at[1];
            double floor = floor(t, fx, fz, low, high);
            if (!Double.isNaN(floor) && fits(t, fx, floor, fz) && (Math.hypot(at[0], at[1]) < FAR || open(t, s, fx, fz))) {
                out[0] = fx;
                out[1] = floor + 0.001;
                out[2] = fz;
                return;
            }
        }
        out[0] = s.x();
        out[1] = s.y() + 0.01;
        out[2] = s.z();
    }

    /** Whether seat {@code s} is a rug: nothing solid of its own, the floor itself just under it. */
    static boolean rug(ShipType t, Seat s) {
        double under = floor(t, s.x(), s.z(), s.y() - FLOOR_MIN, s.y() + 0.01);
        return under < s.y() - 0.02; // (never for NaN)
    }

    /**
     * Where one stands up from a seat (ahead of it, across it), nearest first: before it, beside it, behind it; 5.2.4 (a seat set by
     * hand anywhere on her squares, in a corner too): then all about it, a little farther out.
     */
    static final double[][] TRIES = tries();

    /** From here on one climbs over the seat's own arms to get out (its front close to a wall): only where no wall stands between. */
    static final double FAR = 1.4;

    /** Whether nothing of hers stands between seat {@code s} and (x, z) at a sitter's shoulders, over a seat's arms and back. */
    static boolean open(ShipType t, Seat s, double x, double z) {
        for (int i = 1; i <= 8; i++) {
            double px = s.x() + (x - s.x()) * i / 8.0;
            double pz = s.z() + (z - s.z()) * i / 8.0;
            for (Prism p : t.solids) {
                if (p.maxY > s.y() + 0.85 && p.minY < s.y() + 1.2 && p.overlap(px, pz, 0.1) > 0.0) {
                    return false;
                }
            }
        }
        return true;
    }

    static double[][] tries() {
        java.util.List<double[]> out = new java.util.ArrayList<>(java.util.List.of(new double[] {STAND_OUT, 0.0}, new double[] {STAND_OUT + 0.35, 0.0},
            new double[] {0.0, STAND_OUT}, new double[] {0.0, -STAND_OUT}, new double[] {-STAND_OUT, 0.0}));
        for (double r : new double[] {STAND_OUT, STAND_OUT + 0.25, STAND_OUT + 0.45, FAR, FAR + 0.25, FAR + 0.5}) {
            for (int k = 0; k < 16; k++) {
                double a = Math.toRadians(k * 22.5);
                out.add(new double[] {Math.cos(a) * r, Math.sin(a) * r});
            }
        }
        return out.toArray(new double[0][]);
    }

    /** How far under a seat's surface the floor one stands up on may be (blocks): a seat is at least a little over its floor. */
    static final double FLOOR_MIN = 0.15;
    static final double FLOOR_MAX = 1.6;
    /** A standing body: its half width and its height (Minecraft's player: 0.6 wide, 1.8 tall). */
    static final double STAND_HALF = 0.3;
    static final double STAND_HIGH = 1.8;

    /** The top of her highest solid under (x, z) between {@code low} and {@code high}, NaN none. */
    static double floor(ShipType t, double x, double z, double low, double high) {
        double top = Double.NaN;
        for (Prism p : t.solids) {
            // (a hair of margin: a point on the seam between two of her planks stands on both, the brigs' locker seats' fronts)
            if (p.maxY >= low && p.maxY <= high && p.overlap(x, z, 0.01) > 0.0 && !(top >= p.maxY)) {
                top = p.maxY;
            }
        }
        return top;
    }

    /** Whether a standing body fits at (x, y, z): none of her solids from just over its feet to its head within its width. */
    static boolean fits(ShipType t, double x, double y, double z) {
        for (Prism p : t.solids) {
            if (p.maxY > y + 0.05 && p.minY < y + STAND_HIGH && p.overlap(x, z, STAND_HALF) > 0.0) {
                return false;
            }
        }
        return true;
    }

    /** A look of {@code yaw} kept within {@link #LOOK} degrees of {@code seatYaw} (Minecraft's degrees). */
    public static float clamp(float yaw, float seatYaw) {
        float d = wrap(yaw - seatYaw);
        float c = Math.max(-LOOK, Math.min(LOOK, d));
        return yaw + (c - d);
    }

    /** Degrees into [-180, 180). */
    public static float wrap(float a) {
        float w = a % 360.0F;
        if (w >= 180.0F) {
            w -= 360.0F;
        }
        if (w < -180.0F) {
            w += 360.0F;
        }
        return w;
    }
}
