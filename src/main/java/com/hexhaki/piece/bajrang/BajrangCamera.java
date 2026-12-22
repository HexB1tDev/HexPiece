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
 * client/bajrang/BajrangFx films with it), all in the third person and all from one bearing, in front on the right of the way the user
 * faced ({@link #BEARING}): the camera draws back, closes in and follows up and down, but never turns round the body or the fist. A low
 * shot of the coiled body, the leap filmed from under it, the fist ballooning overhead and growing in the frame with every key. A
 * perfect run: the fist at its fullest, then falling forward over the front and down, the camera drawn back so the user in the sky and
 * the fist sinking in underneath are both in the frame until it lands, a wide shot of the blast as it drives into the ground, then, as
 * it is hauled back out, a shot from above into the shape it has left there, held while the user floats down to its edge, and back to
 * the player's own camera as they land. A broken run goes straight back to the player's own camera.
 */
public final class BajrangCamera {
    /** How long the blends between the shots last (ticks). */
    public static final double BLEND = 10.0;
    public static final double BLEND_BACK = 12.0;
    /** How much faster the aim comes back to the player's own than the camera's place does. */
    public static final double AIM_BACK = 1.6;
    /** The wide shot of the blast: how long it takes to pull out (ticks). */
    public static final double WIDE_TICKS = 22.0;
    /** How long before the end the player's own camera starts to come back (ticks). */
    public static final double LANDING = 22.0;
    /** How long the camera takes to rise over the hole as the fist leaves it (ticks). */
    public static final double OVER_TICKS = 20.0;
    /** How long the blend from the tipping fist's shot into the descent's lasts (ticks). */
    public static final double SINKING = 20.0;

    /**
     * The one bearing every shot is taken from (from the facing toward the right): in front on the right. The camera never turns round
     * the fist, so all it is seen to do is tip forward and fall.
     */
    static final double BEARING = Math.toRadians(48.0);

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
        return new Shot(BEARING, 13.0 + 2.2 * r, -4.0, 0.62);
    }

    /** The keys' shot: the body and the fist, the fist filling more of the frame with every key. */
    static Shot keys(double r, double t) {
        return new Shot(BEARING, 14.0 + 1.75 * r, -2.0 - 0.2 * r, 0.56);
    }

    /** A perfect run: low on the fist as it swells to its fullest. */
    static Shot gather(double r) {
        return new Shot(BEARING, 14.0 + 1.8 * r, -2.0 - 0.3 * r, 0.56);
    }

    /** The fist tipping forward over the front. */
    static Shot swing(double r) {
        return new Shot(BEARING, 24.0 + 2.9 * r, 1.0, 0.45);
    }

    /**
     * The descent, {@code down} of the way through it, from the right: the user hanging in the sky at the arm's one end and the fist
     * sinking in underneath at the other, both in the frame all the way down.
     */
    static Shot sink(double r, double down) {
        return new Shot(BEARING, 26.0 + (2.7 + 1.0 * down) * r, -8.0 - 0.5 * r - 36.0 * down, 0.55 + 0.03 * down);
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
        double bx = p.fx * Math.cos(BEARING) - p.fz * Math.sin(BEARING);
        double bz = p.fz * Math.cos(BEARING) + p.fx * Math.sin(BEARING);
        double body = p.feetY(t);
        if (t < BajrangClock.CROUCH) {
            // the crouch: low beside the front, pushing in on the coiled body
            double out = 4.8 - 0.6 * BajrangClock.smooth(t / BajrangClock.CROUCH);
            set(cam, p.x + bx * out, p.y + 0.45, p.z + bz * out);
            set(aim, p.x, body + 0.9, p.z);
            return 0.0;
        }
        if (t < BajrangClock.TOP) {
            // the leap, filmed from under it: the camera rising after the body as it shoots up, the ground falling away beneath
            double u = (t - BajrangClock.CROUCH) / (BajrangClock.TOP - BajrangClock.CROUCH);
            double lag = (body - p.y) * 0.85 * BajrangClock.smooth((t - BajrangClock.CROUCH) / 6.0);
            double out = 9.0 + 3.0 * u;
            set(cam, p.x + bx * out, p.y + 1.2 + lag, p.z + bz * out);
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
            place(gather(radius).mix(swing(radius), s / 14.0), p, t, p.hits, cam, aim);
            return 0.0;
        }
        double landed = p.landed();
        double gx = p.landX();
        double gz = p.landZ();
        double dive = Math.max(1.0, landed - p.release - windup - BajrangClock.TURN);
        if (t < landed) {
            double u = (s - BajrangClock.TURN) / dive;
            place(swing(radius).mix(sink(radius, BajrangClock.smooth(u)), (s - BajrangClock.TURN) / Math.min(SINKING, dive)), p, t, p.hits, cam, aim);
            return 0.0;
        }
        double[] near = new double[3];
        double[] look = new double[3];
        place(sink(radius, 1.0), p, landed, p.hits, near, look);
        double a = t - landed;
        double blast = BajrangClock.blast(BajrangClock.size(p.hits, p.power), p.power);
        double turn = Math.atan2(near[2] - gz, near[0] - gx);
        double wide = blast * 1.5 + 24.0;
        double[] far = {gx + Math.cos(turn) * wide, p.ground + blast * 0.5 + 34.0, gz + Math.sin(turn) * wide};
        double out = BajrangClock.smooth((a - 2.0) / WIDE_TICKS);
        lerp(near, far, out, cam);
        double r = p.size();
        lerp(look, new double[] {gx, p.ground + 2.4 * r, gz}, out, aim);
        // up over the hole as the fist is hauled out of it, looking down into its shape
        double over = BajrangClock.smooth((a - BajrangClock.hang(p.power) + 6.0) / OVER_TICKS);
        if (over > 0.0) {
            // sinking slowly closer while the user comes down
            double high = r * (1.6 - 0.35 * BajrangClock.smooth((t - p.lets()) / Math.max(1.0, p.over() - p.lets()))) + 9.0;
            lerp(cam, new double[] {gx + Math.cos(turn) * high * 0.55, p.ground + high, gz + Math.sin(turn) * high * 0.55}, over, cam);
            lerp(aim, new double[] {gx, p.ground - 0.4 * p.deep, gz}, over, aim);
        }
        // back to the player's own camera as the body comes into the frame and lands
        return BajrangClock.smooth((t - p.over() + LANDING) / (LANDING - 3.0));
    }
}
