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
package com.hexhaki.piece.bajrang;

/**
 * The Bajrang Gun's cutscene camera on the user's own screen (pure, previewable: tools/preview/BajrangShots renders its shots;
 * client/bajrang/BajrangFx films with it), all in the third person and placed by the way the user faced: a low shot in front of the
 * coiled body, the leap filmed from the ground, the fist ballooning overhead seen from below, then a slow turn round the body and the fist
 * while the keys run. A perfect run: pushed in on the fist as it swells to its fullest and is drawn back, the arm's turn over the front
 * filmed from the side, then down low by where it will land, looking up at the fist as it sinks slowly and level out of the sky, a wide
 * turn round the blast, and back to the player's own camera for the way down. A broken run goes straight back to the player's own camera.
 */
public final class BajrangCamera {
    /** How long the blends between the shots last (ticks). */
    public static final double BLEND = 10.0;
    public static final double BLEND_BACK = 12.0;
    /** How much faster the aim comes back to the player's own than the camera's place does. */
    public static final double AIM_BACK = 1.6;
    /** The wide turn round the blast: how long it takes to pull out (ticks). */
    public static final double WIDE_TICKS = 22.0;
    /** How long the camera takes to come down from the turn's shot to the low one by where the fist lands (ticks). */
    public static final double CRANE = 14.0;
    /** The low shot by where the fist lands: its height over the ground, and how far over the landed fist's middle it looks (fist radii). */
    static final double LOW = 0.6;
    static final double UP = 0.35;

    private BajrangCamera() {
    }

    /**
     * A shot about the body: turned {@code turn} from the facing (toward the right), {@code out} blocks off the aim, {@code up} blocks
     * over the feet, looking at the point {@code k} of the way from the chest to the fist.
     */
    record Shot(double turn, double out, double up, double k) {
        Shot mix(Shot b, double u) {
            double e = BajrangClock.smooth(u);
            double d = Math.IEEEremainder(b.turn - this.turn, 2 * Math.PI);
            return new Shot(this.turn + d * e, this.out + (b.out - this.out) * e, this.up + (b.up - this.up) * e, this.k + (b.k - this.k) * e);
        }
    }

    /** Below in front and to the right, looking up past the body at the fist ballooning overhead. */
    static Shot swell(double r, double t) {
        return new Shot(Math.toRadians(55.0) + 0.006 * (t - BajrangClock.TOP), 12.0 + 2.4 * r, -4.0, 0.7);
    }

    /** The keys' slow turn round the body and the fist. */
    static Shot keys(double r, double t) {
        return new Shot(Math.toRadians(70.0) + 0.006 * (t - BajrangClock.TOP), 14.0 + 2.6 * r, -2.0 - 0.2 * r, 0.64);
    }

    /** A perfect run: pushed in low on the fist as it swells to its fullest and is drawn back. */
    static Shot gather(double r) {
        return new Shot(Math.toRadians(35.0), 13.0 + 2.8 * r, -3.0, 0.64);
    }

    /** The swing over the front, from the right side. */
    static Shot swing(double r) {
        return new Shot(Math.toRadians(90.0), 15.0 + 3.8 * r, 1.0, 0.45);
    }

    /** Before the throw, the shot {@code t} ticks in: the swell's, blended into the keys'. */
    static Shot holding(BajrangPath p, double t, double shown) {
        double radius = p.radius(t, shown);
        double from = BajrangClock.KEYS_FROM - BLEND / 2.0;
        if (t < from) {
            return swell(radius, t);
        }
        return swell(radius, t).mix(keys(radius, t), (t - from) / BLEND);
    }

    /** A shot's camera place and aim {@code t} ticks in. */
    static void place(Shot s, BajrangPath p, double t, double shown, double[] cam, double[] aim) {
        double base = Math.atan2(p.fz, p.fx);
        double[] fist = new double[3];
        p.fist(t, p.radius(t, shown), fist);
        double feet = p.feetY(t);
        double cx = p.x;
        double cy = feet + 1.3;
        double cz = p.z;
        aim[0] = cx + (fist[0] - cx) * s.k;
        aim[1] = cy + (fist[1] - cy) * s.k;
        aim[2] = cz + (fist[2] - cz) * s.k;
        cam[0] = aim[0] + Math.cos(base + s.turn) * s.out;
        cam[1] = feet + s.up;
        cam[2] = aim[2] + Math.sin(base + s.turn) * s.out;
    }

    static void set(double[] out, double x, double y, double z) {
        out[0] = x;
        out[1] = y;
        out[2] = z;
    }

    static void lerp(double[] a, double[] b, double u, double[] out) {
        for (int i = 0; i < 3; i++) {
            out[i] = a[i] + (b[i] - a[i]) * u;
        }
    }

    /**
     * The camera's place ({@code cam}) and aim ({@code aim}) {@code t} ticks into one's own run ({@code shown}: the keys hit, eased).
     * Returns how much of the player's own camera is blended in over it: 0 the shot alone, 1 the player's own camera alone.
     */
    public static double shot(BajrangPath p, double t, double shown, double[] cam, double[] aim) {
        double fx = p.fx;
        double fz = p.fz;
        double rx = -p.fz;
        double rz = p.fx;
        double body = p.feetY(t);
        if (t < BajrangClock.CROUCH) {
            // the crouch: low in front and to the left, pushing in on the coiled body
            double out = 4.6 - 0.6 * BajrangClock.smooth(t / BajrangClock.CROUCH);
            set(cam, p.x + fx * out - rx * 1.5, p.y + 0.45, p.z + fz * out - rz * 1.5);
            set(aim, p.x, body + 0.9, p.z);
            return 0.0;
        }
        if (t < BajrangClock.TOP) {
            // the leap, filmed from under it: the camera rising after the body as it shoots up, the ground falling away beneath
            double u = (t - BajrangClock.CROUCH) / (BajrangClock.TOP - BajrangClock.CROUCH);
            double lag = (body - p.y) * 0.85 * BajrangClock.smooth((t - BajrangClock.CROUCH) / 6.0);
            double out = 9.0 + 3.0 * u;
            set(cam, p.x + fx * out - rx * 4.0, p.y + 1.2 + lag, p.z + fz * out - rz * 4.0);
            set(aim, p.x, body + 1.0, p.z);
            if (t > BajrangClock.TOP - BLEND) {
                // blended into the swell's shot under the body
                double[] c = new double[3];
                double[] a = new double[3];
                place(swell(p.radius(t, 0.0), t), p, t, 0.0, c, a);
                double k = BajrangClock.smooth((t - (BajrangClock.TOP - BLEND)) / BLEND);
                lerp(cam, c, k, cam);
                lerp(aim, a, k, aim);
            }
            return 0.0;
        }
        if (!p.released() || t < p.release) {
            place(holding(p, t, shown), p, t, shown, cam, aim);
            return 0.0;
        }
        double since = t - p.release;
        Shot held = holding(p, p.release, p.hits);
        if (!BajrangClock.perfect(p.power)) {
            // a broken run: straight back to the player's own camera
            place(held, p, t, p.hits, cam, aim);
            return BajrangClock.smooth(since / BLEND_BACK);
        }
        double windup = BajrangClock.windup(p.power);
        double radius = p.radius(t, p.hits);
        if (since < windup) {
            place(held.mix(gather(radius), since / BLEND), p, t, p.hits, cam, aim);
            return 0.0;
        }
        double s = since - windup;
        if (s < BajrangClock.TURN) {
            place(gather(radius).mix(swing(radius), s / 10.0), p, t, p.hits, cam, aim);
            return 0.0;
        }
        double landed = p.landed();
        double gx = p.landX();
        double gz = p.landZ();
        double side = 3.8 * radius + 15.0;
        // low, off to the side of where the fist will land: the same place films the landing
        double[] near = {gx + rx * side + fx * 4.0, p.ground + radius * LOW, gz + rz * side + fz * 4.0};
        if (t < landed) {
            // the camera comes down from the turn's shot and holds still, looking up at the fist sinking slowly and level out of the sky
            // the aim follows only a fifth of the fist's way down, so the fist is seen sinking through the frame to where it lands
            double[] fist = new double[3];
            p.fist(t, radius, fist);
            double low = p.ground + radius * (BajrangClock.SINK + UP);
            double[] look = {gx, low + (fist[1] - low) * 0.2, gz};
            place(swing(radius), p, t, p.hits, cam, aim);
            double crane = Math.min(CRANE, Math.max(1.0, BajrangClock.dive(p.drop) - 2.0));
            double down = BajrangClock.smooth((s - BajrangClock.TURN) / crane);
            lerp(cam, near, down, cam);
            lerp(aim, look, down, aim);
            return 0.0;
        }
        double a = t - landed;
        double blast = BajrangClock.blast(BajrangClock.size(p.hits, p.power), p.power);
        double turn = Math.atan2(rz, rx) + 0.004 * a;
        double wide = blast * 1.5 + 20.0;
        double[] far = {gx + Math.cos(turn) * wide, p.ground + blast * 0.45 + 10.0, gz + Math.sin(turn) * wide};
        double out = BajrangClock.smooth((a - 2.0) / WIDE_TICKS);
        lerp(near, far, out, cam);
        set(aim, gx, p.ground + radius * (BajrangClock.SINK + UP * (1.0 - out)) + (2.0 - radius * 0.35) * out, gz);
        // the way down: back to the player's own camera
        return BajrangClock.smooth((a - BajrangClock.hang(p.power) + 4.0) / 16.0);
    }
}
