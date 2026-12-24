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
package com.hexhaki.piece.duo;

/**
 * Where two stand at a decoration (pure): their places about it with floor under both, as near as can be to where they are already. Seen
 * from above in blocks, x and z the world's; a yaw is the game's (0 toward +z, 90 toward -x).
 */
public final class DuoSpot {
    /** The place itself. */
    public interface Floor {
        /** Whether somebody can stand at (x, z), on the player's floor. */
        boolean at(double x, double z);

        /** Whether the piece is seen from there: no wall between. */
        boolean sees(double x, double z);
    }

    /** Whether one walks straight from (x0, z0) to (x1, z1). */
    static boolean free(Floor floor, double x0, double z0, double x1, double z1) {
        int n = (int) Math.ceil(Math.hypot(x1 - x0, z1 - z0) / 0.25);
        for (int i = 1; i < n; i++) {
            if (!floor.at(x0 + (x1 - x0) * i / n, z0 + (z1 - z0) * i / n)) {
                return false;
            }
        }
        return true;
    }

    /** What it costs a place that one has to go round something to it. */
    static final double ROUND = 1.5;

    /** The player's feet (on a rug: the middle between the two), the way they face (degrees), the side the partner has the piece on. */
    public final double x;
    public final double z;
    public final double yaw;
    public final int side;

    public DuoSpot(double x, double z, double yaw, int side) {
        this.x = x;
        this.z = z;
        this.yaw = yaw;
        this.side = side;
    }

    /** From this far off the piece to so far, the way they like best: face to face beside it, and before it. */
    static final double[] BESIDE = {0.55, 1.20, 0.75};
    static final double[] BEFORE = {0.70, 1.45, 0.95};
    static final int WAYS = 24;
    /** The farthest either of them goes (blocks). */
    public static final double GOES = 2.4;

    /** Ahead, and to the right, of a yaw. */
    public static double[] ahead(double yaw) {
        double a = Math.toRadians(yaw);
        return new double[] {-Math.sin(a), Math.cos(a)};
    }

    public static double[] right(double yaw) {
        double a = Math.toRadians(yaw);
        return new double[] {-Math.cos(a), -Math.sin(a)};
    }

    /** The partner's feet, {@code off} (to the right, ahead: cosy/DuoScene.partner) from here. */
    public double[] partner(double[] off) {
        double[] u = ahead(this.yaw);
        double[] r = right(this.yaw);
        double across = off[0] * this.side;
        return new double[] {this.x + r[0] * across + u[0] * off[1], this.z + r[1] * across + u[1] * off[1]};
    }

    /**
     * The best place for {@code scene} at the piece (px, pz), the player at (x, z) looking {@code looks}, the partner at (nx, nz);
     * {@code off}: from the player to the partner. Null if there is no room anywhere about it.
     */
    public static DuoSpot find(Duo scene, double px, double pz, double x, double z, double looks, double nx, double nz, double[] off, Floor floor) {
        DuoSpot best = null;
        double least = Double.MAX_VALUE;
        for (int i = 0; i < WAYS; i++) {
            double a = i * Math.PI * 2.0 / WAYS;
            double ox = Math.cos(a);
            double oz = Math.sin(a);
            if (scene.stance == Duo.Stance.SEATED) {
                // on the rug's middle, the legs out over it; any way there is floor
                double yaw = Math.toDegrees(Math.atan2(-ox, oz));
                double cx = px - ox * 0.30;
                double cz = pz - oz * 0.30;
                for (int side = -1; side <= 1; side += 2) {
                    DuoSpot s = new DuoSpot(cx, cz, yaw, side);
                    double[] r = right(yaw);
                    double[] mine = {cx - r[0] * 0.3 * side, cz - r[1] * 0.3 * side};
                    double[] theirs = {cx + r[0] * 0.3 * side, cz + r[1] * 0.3 * side};
                    if (!floor.at(mine[0], mine[1]) || !floor.at(theirs[0], theirs[1])) {
                        continue;
                    }
                    double[] look = ahead(looks);
                    double cost = 0.5 * Math.hypot(mine[0] - x, mine[1] - z) + 0.4 * Math.hypot(theirs[0] - nx, theirs[1] - nz) - 0.5 * (look[0] * ox + look[1] * oz)
                        + (floor.at(px + ox * 0.4, pz + oz * 0.4) ? 0.0 : 1.2);
                    if (cost < least) {
                        least = cost;
                        best = s;
                    }
                }
                continue;
            }
            boolean face = scene.stance == Duo.Stance.FACE;
            double[] far = face ? BESIDE : BEFORE;
            for (double d = far[0]; d <= far[1] + 1.0E-6; d += 0.10) {
                double mx = px + ox * d;
                double mz = pz + oz * d;
                for (int side = face ? -1 : 1; side <= 1; side += 2) {
                    DuoSpot s;
                    if (face) {
                        // the piece to the player's left (side 1), or their right
                        double rx = ox * side;
                        double rz = oz * side;
                        double yaw = Math.toDegrees(Math.atan2(-rz, -rx));
                        double[] u = ahead(yaw);
                        s = new DuoSpot(mx - u[0] * off[1] * 0.5, mz - u[1] * off[1] * 0.5, yaw, side);
                    } else {
                        s = new DuoSpot(mx + ox * off[1], mz + oz * off[1], Math.toDegrees(Math.atan2(ox, -oz)), side);
                    }
                    double[] q = s.partner(off);
                    double goes = Math.hypot(s.x - x, s.z - z);
                    if (goes > GOES || !floor.at(s.x, s.z) || !floor.at(q[0], q[1]) || !floor.at((s.x + q[0]) * 0.5, (s.z + q[1]) * 0.5)
                        || !floor.sees(mx, mz)) {
                        continue;
                    }
                    double cost = goes + 0.5 * Math.hypot(q[0] - nx, q[1] - nz) + 1.2 * Math.abs(d - far[2])
                        + (free(floor, x, z, s.x, s.z) ? 0.0 : ROUND) + (free(floor, nx, nz, q[0], q[1]) ? 0.0 : ROUND * 0.3);
                    if (cost < least) {
                        least = cost;
                        best = s;
                    }
                }
            }
        }
        return best;
    }
}
