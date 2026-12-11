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

/**
 * 4.9.5: a ship's gun posed and aimed (pure; docs/Coordinates.md "Gun pose and projectile sockets"). A muzzle m at rest goes to
 * {@code m1 = p + rot(a, beta, m - p - r f)}, then {@code m2 = q + rotY(alpha, m1 - q)}; the bore to
 * {@code rotY(alpha, rot(a, beta, f))}: p the pitch bone's pivot, q the yaw bone's, a the gun's lateral axis, f its rest bore, alpha its
 * traverse (positive turns a forward gun to port), beta its elevation (positive skyward), r its recoil (blocks toward the breech). The
 * same angles drive the model's bones (client/fleet/FleetModel: yaw bone Y = alpha, pitch bone = beta a, slide = -r f).
 */
public final class GunAim {
    /** The slide's full recoil (blocks): 5 model pixels. */
    public static final double RECOIL = 5.0 / 16.0;
    /** The fire clip's slide (fraction of full recoil) at 0, 0.1125, 0.225, 0.3375 and 0.45 seconds (the pack's own clip). */
    static final double[] FIRE_T = {0.0, 0.1125, 0.225, 0.3375, 0.45};
    static final double[] FIRE_R = {0.0, 1.0, 0.6, 0.2, 0.0};

    private GunAim() {
    }

    /** Rotates v about the unit axis a by an angle (radians, right-handed), into out (may be v). */
    public static void rotate(double ax, double ay, double az, double angle, double vx, double vy, double vz, double[] out) {
        double c = Math.cos(angle);
        double s = Math.sin(angle);
        double dot = ax * vx + ay * vy + az * vz;
        double cx = ay * vz - az * vy;
        double cy = az * vx - ax * vz;
        double cz = ax * vy - ay * vx;
        out[0] = vx * c + cx * s + ax * dot * (1 - c);
        out[1] = vy * c + cy * s + ay * dot * (1 - c);
        out[2] = vz * c + cz * s + az * dot * (1 - c);
    }

    /**
     * A muzzle's place and the bore's direction in her frame (blocks), {@code alpha} and {@code beta} in radians, {@code r} the recoil
     * in blocks, into pos[0..2] and dir[0..2].
     */
    public static void muzzle(ShipType t, ShipType.Gun g, String muzzle, double alpha, double beta, double r, double[] pos, double[] dir) {
        ShipType.Point m = t.points.get(muzzle);
        double[] p = t.pivots.get(g.pitchBone());
        double[] q = t.pivots.get(g.yawBone());
        double[] f = g.forward();
        double[] a = g.lateral();
        double[] v = new double[3];
        rotate(a[0], a[1], a[2], beta, m.x() - p[0] - r * f[0], m.y() - p[1] - r * f[1], m.z() - p[2] - r * f[2], v);
        double x1 = p[0] + v[0] - q[0];
        double y1 = p[1] + v[1];
        double z1 = p[2] + v[2] - q[2];
        rotate(0, 1, 0, alpha, x1, y1, z1, v);
        pos[0] = q[0] + v[0];
        pos[1] = v[1];
        pos[2] = q[2] + v[2];
        rotate(a[0], a[1], a[2], beta, f[0], f[1], f[2], v);
        rotate(0, 1, 0, alpha, v[0], v[1], v[2], dir);
    }

    /**
     * The traverse and elevation (degrees, within the gun's limits) that point its bore along a direction in her frame (dx, dy, dz),
     * into out[0] (traverse) and out[1] (elevation).
     */
    public static void aim(ShipType.Gun g, double dx, double dy, double dz, double[] out) {
        double[] f = g.forward();
        double h = Math.hypot(dx, dz);
        double fh = Math.hypot(f[0], f[2]);
        double alpha = 0.0;
        if (h > 1e-6 && fh > 1e-6) {
            double fx = f[0] / fh;
            double fz = f[2] / fh;
            double ux = dx / h;
            double uz = dz / h;
            // rotY(alpha) takes (fx, fz) to (ux, uz): alpha = atan2(fz ux - fx uz, fx ux + fz uz)
            alpha = Math.toDegrees(Math.atan2(fz * ux - fx * uz, fx * ux + fz * uz));
        }
        double beta = Math.toDegrees(Math.atan2(dy, h));
        out[0] = Math.max(g.yawMin(), Math.min(g.yawMax(), alpha));
        out[1] = Math.max(g.pitchMin(), Math.min(g.pitchMax(), beta));
    }

    /** The slide's recoil (blocks) {@code seconds} after a shot: the pack's fire clip (back in a ninth of a second, home by 0.45). */
    public static double recoil(double seconds) {
        if (seconds <= 0.0 || seconds >= FIRE_T[FIRE_T.length - 1]) {
            return 0.0;
        }
        for (int i = 1; i < FIRE_T.length; i++) {
            if (seconds <= FIRE_T[i]) {
                double u = (seconds - FIRE_T[i - 1]) / (FIRE_T[i] - FIRE_T[i - 1]);
                return RECOIL * (FIRE_R[i - 1] + (FIRE_R[i] - FIRE_R[i - 1]) * u);
            }
        }
        return 0.0;
    }
}
