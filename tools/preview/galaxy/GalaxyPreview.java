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
package com.hexhaki.piece.client.galaxy;

import com.hexhaki.piece.ironfist.GalaxyClock;
import com.hexhaki.piece.ironfist.IronMove;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Galaxy Impact's body and effects off-game, on the live move's timings: the body drawn from client/galaxy/Rig (the pose the clip and the
 * effects share), every quad of client/galaxy/Nova drawn with its texture as Photon draws it (blended over what is there in Nova's own
 * order, tested against the depth and not writing it, its bloom added), over a plain ground and sky, with GalaxyFx's screen tint.
 * The run: the keys hit at the given ticks, the run ended at {@code release}, the punch {@code windup} later, the ground 70 blocks under
 * the fist. The camera: GalaxyFx's own cutscene shots for that run, or a watcher's.
 *
 * <p>javac -cp CLASSES -d OUT src/main/java/com/hexhaki/piece/client/galaxy/{V,Cast,Rig,PoseTrack,Nova}.java
 * tools/preview/galaxy/GalaxyPreview.java; java -cp OUT:CLASSES com.hexhaki.piece.client.galaxy.GalaxyPreview TEXTURE OUT.png
 * [--size=WxH] [--slim] [--keys=N] [--release=T] shot ... (a shot: {@code t:camera}, camera one of cut (GalaxyFx's), watch, side, far)
 */
public final class GalaxyPreview {
    static int W = 640;
    static int H = 360;
    static boolean slim;
    static BufferedImage tex;
    static int keys = IronMove.IMPACT_KEYS;
    static double release = 150.0;
    static final double[] HITS = new double[64];

    // ---------------------------------------------------------------------------------------------------------------- the run

    static int hits(double t) {
        int n = 0;
        for (int k = 0; k < keys; k++) {
            if (HITS[k] <= t) {
                n++;
            }
        }
        return n;
    }

    static double power() {
        return IronMove.impactPower(keys);
    }

    static double punch() {
        return release + IronMove.impactWindup(power());
    }

    /** The feet's height over the ground {@code t} ticks in. */
    static double height(double t) {
        double p = punch();
        return t < p ? IronMove.impactRise(t) : IronMove.impactDescent(t - p, power());
    }

    static double drop() {
        return IronMove.IMPACT_HEIGHT + 1.4;
    }

    /** The charge shown {@code t} ticks in: eased tick by tick as GalaxyStage eases it frame by frame. */
    static double charge(double t) {
        double shown = -1.0;
        for (double s = 0.0; s <= t; s += 0.5) {
            double target = GalaxyClock.charge(s, s >= release ? release : Double.NaN, hits(Math.min(s, release)));
            shown = shown < 0.0 ? target : GalaxyClock.ease(shown, target, 0.5);
        }
        return shown;
    }

    static double lastHit(double t) {
        double last = -1.0;
        for (int k = 0; k < keys; k++) {
            if (HITS[k] <= t) {
                last = Math.max(last, HITS[k]);
            }
        }
        return last;
    }

    // ---------------------------------------------------------------------------------------------------------------- the frame

    static float[] cr;
    static float[] cg;
    static float[] cb;
    static float[] zb;
    static float[] br;
    static float[] bg;
    static float[] bb;
    static V eye;
    static V fwd;
    static V rgt;
    static V upv;
    static double focal;
    static final double NEAR = 0.05;

    static V cam(V p) {
        V d = p.sub(eye);
        return new V(d.dot(rgt), d.dot(upv), d.dot(fwd));
    }

    static void look(V from, V at) {
        eye = from;
        fwd = at.sub(from).unit();
        rgt = fwd.cross(V.Y).unit();
        if (rgt.len() < 0.5) {
            rgt = V.X;
        }
        upv = rgt.cross(fwd).unit();
        focal = (H / 2.0) / Math.tan(Math.toRadians(70.0) / 2.0);
    }

    /** A polygon (camera space, with u, v) clipped to the near plane, then drawn as a fan. */
    static void poly(double[][] in, Shade shade) {
        List<double[]> out = new ArrayList<>();
        for (int i = 0; i < in.length; i++) {
            double[] a = in[i];
            double[] b = in[(i + 1) % in.length];
            boolean ain = a[2] >= NEAR;
            boolean bin = b[2] >= NEAR;
            if (ain) {
                out.add(a);
            }
            if (ain != bin) {
                double k = (NEAR - a[2]) / (b[2] - a[2]);
                double[] c = new double[a.length];
                for (int j = 0; j < a.length; j++) {
                    c[j] = a[j] + (b[j] - a[j]) * k;
                }
                out.add(c);
            }
        }
        if (out.size() < 3) {
            return;
        }
        double[][] s = new double[out.size()][];
        for (int i = 0; i < s.length; i++) {
            double[] c = out.get(i);
            double iz = 1.0 / c[2];
            s[i] = new double[] {W / 2.0 + focal * c[0] * iz, H / 2.0 - focal * c[1] * iz, iz, c[3] * iz, c[4] * iz};
        }
        for (int i = 1; i + 1 < s.length; i++) {
            tri(s[0], s[i], s[i + 1], shade);
        }
    }

    interface Shade {
        void pixel(int i, double z, double u, double v);
    }

    static void tri(double[] a, double[] b, double[] c, Shade shade) {
        double area = (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0]);
        if (Math.abs(area) < 1.0E-9) {
            return;
        }
        int x0 = Math.max(0, (int) Math.floor(Math.min(a[0], Math.min(b[0], c[0]))));
        int x1 = Math.min(W - 1, (int) Math.ceil(Math.max(a[0], Math.max(b[0], c[0]))));
        int y0 = Math.max(0, (int) Math.floor(Math.min(a[1], Math.min(b[1], c[1]))));
        int y1 = Math.min(H - 1, (int) Math.ceil(Math.max(a[1], Math.max(b[1], c[1]))));
        for (int y = y0; y <= y1; y++) {
            double py = y + 0.5;
            for (int x = x0; x <= x1; x++) {
                double px = x + 0.5;
                double w0 = ((b[0] - px) * (c[1] - py) - (b[1] - py) * (c[0] - px)) / area;
                double w1 = ((c[0] - px) * (a[1] - py) - (c[1] - py) * (a[0] - px)) / area;
                double w2 = 1.0 - w0 - w1;
                if (w0 < 0 || w1 < 0 || w2 < 0) {
                    continue;
                }
                double iz = w0 * a[2] + w1 * b[2] + w2 * c[2];
                double z = 1.0 / iz;
                shade.pixel(y * W + x, z, (w0 * a[3] + w1 * b[3] + w2 * c[3]) * z, (w0 * a[4] + w1 * b[4] + w2 * c[4]) * z);
            }
        }
    }

    /** An opaque quad, flat shaded, written to the depth. */
    static void solid(V p0, V p1, V p2, V p3, int rgb) {
        V n = p1.sub(p0).cross(p3.sub(p0)).unit();
        double light = 0.55 + 0.45 * Math.max(0.0, n.dot(new V(0.35, 0.85, 0.4).unit())) + 0.1 * Math.abs(n.y());
        float r = (float) Math.min(1.0, ((rgb >> 16) & 255) / 255.0 * light);
        float g = (float) Math.min(1.0, ((rgb >> 8) & 255) / 255.0 * light);
        float b = (float) Math.min(1.0, (rgb & 255) / 255.0 * light);
        V[] ps = {p0, p1, p2, p3};
        double[][] in = new double[4][];
        for (int i = 0; i < 4; i++) {
            V c = cam(ps[i]);
            in[i] = new double[] {c.x(), c.y(), c.z(), 0, 0};
        }
        poly(in, (i, z, u, v) -> {
            if (z < zb[i]) {
                zb[i] = (float) z;
                double fog = Math.min(1.0, Math.max(0.0, (z - 90.0) / 260.0));
                cr[i] = (float) (r + (SKY_LOW[0] - r) * fog);
                cg[i] = (float) (g + (SKY_LOW[1] - g) * fog);
                cb[i] = (float) (b + (SKY_LOW[2] - b) * fog);
            }
        });
    }

    static final float[] SKY_LOW = {0.70F, 0.82F, 0.98F};
    static final float[] SKY_HIGH = {0.36F, 0.56F, 0.92F};

    /** One of Nova's quads: textured, blended over what is there, depth tested, not written; its light into the bloom. */
    static void glow(int tile, int rgb, double alpha, V a, V b, V c, V d) {
        double u = (tile & 1) * 0.5 + 0.002;
        double v = (tile >> 1) * 0.5 + 0.002;
        double[][] in = new double[4][];
        V[] ps = {a, b, c, d};
        double[][] uv = {{u, v + 0.496}, {u, v}, {u + 0.496, v}, {u + 0.496, v + 0.496}};
        for (int i = 0; i < 4; i++) {
            V q = cam(ps[i]);
            in[i] = new double[] {q.x(), q.y(), q.z(), uv[i][0], uv[i][1]};
        }
        float r = ((rgb >> 16) & 255) / 255.0F;
        float g = ((rgb >> 8) & 255) / 255.0F;
        float bl = (rgb & 255) / 255.0F;
        float o = (float) Math.round(255 * Math.min(1.0, alpha)) / 255.0F;
        poly(in, (i, z, uu, vv) -> {
            if (z >= zb[i]) {
                return;
            }
            int tx = Math.min(tex.getWidth() - 1, Math.max(0, (int) (uu * tex.getWidth())));
            int ty = Math.min(tex.getHeight() - 1, Math.max(0, (int) (vv * tex.getHeight())));
            float k = ((tex.getRGB(tx, ty) >>> 24) & 255) / 255.0F * o;
            if (k <= 0.0F) {
                return;
            }
            cr[i] += (r - cr[i]) * k;
            cg[i] += (g - cg[i]) * k;
            cb[i] += (bl - cb[i]) * k;
            br[i] += (r - br[i]) * k;
            bg[i] += (g - bg[i]) * k;
            bb[i] += (bl - bb[i]) * k;
        });
    }

    static void ground() {
        int cell = 8;
        for (int x = -320; x < 320; x += cell) {
            for (int z = -320; z < 320; z += cell) {
                boolean dark = ((x / cell + z / cell) & 1) == 0;
                solid(new V(x, 0, z + cell), new V(x + cell, 0, z + cell), new V(x + cell, 0, z), new V(x, 0, z), dark ? 0x5E9B3C : 0x67A543);
            }
        }
    }

    /** The body from the rig: every part a box cut in slices along its length, bent as the rig bends it. */
    static void body(Rig rig, V base) {
        double arm = slim ? 3 : 4;
        double[][] boxes = {
            {-4, -8, -4, 4, 0, 4},
            {-4, 0, -2, 4, 12, 2},
            {slim ? -2 : -3, -2, -2, 1, 10, 2},
            {-1, -2, -2, slim ? 2 : 3, 10, 2},
            {-2, 0, -2, 2, 12, 2},
            {-2, 0, -2, 2, 12, 2}};
        int[] colours = {0xC79B77, 0x2F9AA6, 0xC79B77, 0xC79B77, 0x3B3496, 0x3B3496};
        for (int part = 0; part < 6; part++) {
            double[] q = boxes[part];
            int slices = part == 0 ? 1 : 6;
            for (int s = 0; s < slices; s++) {
                double ya = q[1] + (q[4] - q[1]) * s / slices;
                double yb = q[1] + (q[4] - q[1]) * (s + 1) / slices;
                int colour = colours[part];
                if ((part == 2 || part == 3) && ya < q[1] + 4) {
                    colour = 0x2F9AA6;
                }
                V[] c = new V[8];
                for (int k = 0; k < 8; k++) {
                    V local = new V((k & 1) == 0 ? q[0] : q[3], (k & 2) == 0 ? ya : yb, (k & 4) == 0 ? q[2] : q[5]);
                    c[k] = base.add(rig.point(part, local));
                }
                int[][] faces = {{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}};
                for (int[] f : faces) {
                    solid(c[f[0]], c[f[1]], c[f[2]], c[f[3]], colour);
                }
            }
        }
        if (arm < 0) {
            throw new IllegalStateException();
        }
    }

    // ---------------------------------------------------------------------------------------------------------------- the camera

    /** GalaxyFx's own shot for this run ({@code body} the feet), or the player's own camera behind the eye. */
    static V[] cut(double t, V body) {
        V f = new V(0, 0, -1);
        V right = new V(-f.z(), 0, f.x());
        V feet0 = V.O;
        double look = IronMove.IMPACT_LOOK;
        if (t < look) {
            return open(body, t);
        }
        if (t < IronMove.IMPACT_JUMP) {
            double u = (t - look) / (IronMove.IMPACT_JUMP - look);
            double out = 4.0 - 0.6 * smooth(u);
            V cam = feet0.add(f.mul(out)).add(right.mul(-1.5)).add(0, 0.45, 0);
            V at = body.add(0, 0.9, 0);
            double back = smooth((t - look) / 5.0);
            V[] close = open(body, look);
            return new V[] {close[0].mix(cam, back), close[1].mix(at, back)};
        }
        if (t < IronMove.IMPACT_TOP) {
            double u = (t - IronMove.IMPACT_JUMP) / (IronMove.IMPACT_TOP - IronMove.IMPACT_JUMP);
            V cam = feet0.add(f.mul(9.0)).add(right.mul(-4.0)).add(0, 1.2 + 18.0 * smooth(u), 0);
            return new V[] {cam, body.add(0, 1.0, 0)};
        }
        double[] below = {Math.toRadians(60), 9.0, -7.0, 3.5};
        double[] keysShot = {Math.toRadians(180), 10.0, -3.5, 3.0};
        double[] gather = {Math.toRadians(55), 5.2, 0.0, 1.6};
        double drift = 0.004 * Math.max(0.0, t - IronMove.IMPACT_KEYS_FROM);
        if (t < release) {
            if (t < IronMove.IMPACT_KEYS_FROM - 6) {
                return new V[] {place(below, body, 0.006 * (t - IronMove.IMPACT_TOP)), body.add(0, below[3], 0)};
            }
            double u = (t - (IronMove.IMPACT_KEYS_FROM - 6)) / 12.0;
            if (u < 1.0) {
                return blend(below, keysShot, u, body, 0.006 * (t - IronMove.IMPACT_TOP), drift, 3.0);
            }
            return new V[] {place(keysShot, body, drift), body.add(0, keysShot[3], 0)};
        }
        double since = t - release;
        double keyDrift = 0.004 * Math.max(0.0, release - IronMove.IMPACT_KEYS_FROM);
        if (power() < 1.0) {
            V[] own = {body.add(0, 1.62, 4.0), body.add(0, 1.62, 0)};
            V[] from = {place(keysShot, body, keyDrift), body.add(0, keysShot[3], 0)};
            double u = smooth(since / 12.0);
            return new V[] {from[0].mix(own[0], u), from[1].mix(own[1], u)};
        }
        double windup = IronMove.impactWindup(power());
        if (since < windup) {
            return blend(keysShot, gather, since / windup, body, keyDrift, 0.0, 0.0);
        }
        double a = t - punch();
        double land = drop() / IronMove.IMPACT_FALL;
        V fist = body.add(0, 1.3, 0);
        if (a < land + 2.0) {
            double head = Math.min(drop(), a * IronMove.IMPACT_FALL);
            double catchUp = smooth(a / 4.0);
            V gathered = place(gather, body, 0.0);
            V follow = fist.add(right.mul(24.0)).add(f.mul(6.0)).add(0, -head + 6.0, 0);
            return new V[] {gathered.mix(follow, catchUp), fist.mix(fist.add(0, -head - 2.0, 0), catchUp)};
        }
        double hang = IronMove.impactHang(power());
        V ground = V.O;
        V near = ground.add(right.mul(24.0)).add(f.mul(6.0)).add(0, 8.0, 0);
        double turn = Math.atan2(right.z(), right.x()) + 0.004 * (a - land);
        V wide = ground.add(Math.cos(turn) * 78.0, 26.0, Math.sin(turn) * 78.0);
        double out = smooth((a - land - 2.0) / 22.0);
        V cam = near.mix(wide, out);
        V at = ground.add(0, 2.0 + 6.0 * out, 0);
        double back = (a - hang + 4.0) / 16.0;
        if (back > 0.0) {
            V[] own = {body.add(0, 1.62, 4.0), body.add(0, 1.62, 0)};
            double u = smooth(back);
            return new V[] {cam.mix(own[0], u), at.mix(own[1], u)};
        }
        return new V[] {cam, at};
    }

    /** The fist (world) at the frame being drawn, as GalaxyVisuals.fist gives it to GalaxyFx's opening shot. */
    static V fist;
    static double aimFist = 0.45;

    static V[] open(V body, double t) {
        V f = new V(0, 0, -1);
        V right = new V(-f.z(), 0, f.x());
        double turn = Math.toRadians(16.0);
        double out = 1.9 - 0.5 * smooth(t / IronMove.IMPACT_LOOK);
        V aim = body.add(right.mul(0.14)).add(f.mul(0.15)).add(0, 1.45, 0);
        if (fist != null) {
            aim = aim.mix(fist, aimFist);
        }
        V way = f.mul(Math.cos(turn)).add(right.mul(-Math.sin(turn)));
        return new V[] {aim.add(way.mul(out)).add(0, -0.08, 0), aim};
    }

    static V place(double[] s, V body, double drift) {
        double a = Math.atan2(-1, 0) + s[0] + drift;
        return body.add(Math.cos(a) * s[1], s[2], Math.sin(a) * s[1]);
    }

    static V[] blend(double[] a, double[] b, double u, V body, double driftA, double driftB, double swing) {
        double e = smooth(u);
        double turnA = a[0] + driftA;
        double turnB = b[0] + driftB;
        double d = Math.IEEEremainder(turnB - turnA, 2 * Math.PI);
        double turn = turnA + d * e;
        double out = a[1] + (b[1] - a[1]) * e + swing * Math.sin(Math.PI * e);
        double up = a[2] + (b[2] - a[2]) * e;
        double lk = a[3] + (b[3] - a[3]) * e;
        double base = Math.atan2(-1, 0);
        return new V[] {body.add(Math.cos(base + turn) * out, up, Math.sin(base + turn) * out), body.add(0, lk, 0)};
    }

    static double smooth(double t) {
        double u = Math.max(0.0, Math.min(1.0, t));
        return u * u * (3.0 - 2.0 * u);
    }

    // ---------------------------------------------------------------------------------------------------------------- a shot

    static BufferedImage render(double t, String camera) {
        int n = W * H;
        cr = new float[n];
        cg = new float[n];
        cb = new float[n];
        zb = new float[n];
        br = new float[n];
        bg = new float[n];
        bb = new float[n];
        java.util.Arrays.fill(zb, Float.MAX_VALUE);
        V feet = new V(0, height(t), 0);
        double rel = t >= release ? release : Double.NaN;
        double pun = t >= punch() ? punch() : Double.NaN;
        double clip = GalaxyClock.track(t, rel, pun, power(), drop());
        double lift = Cast.lift(clip);
        V base = feet.add(0, -lift, 0);
        V target = new V(0, 0, 0).sub(base);
        double pitch = Math.atan2(1.62 + lift - target.y(), Math.hypot(target.x(), target.z()));
        Rig rig = new Rig(clip, pitch, slim);
        fist = base.add(rig.hand());
        V[] shot = switch (camera) {
            case "watch" -> new V[] {new V(26, 1.7, 30), feet.add(0, 6, 0)};
            case "side" -> new V[] {feet.add(14, 1.0, 0), feet.add(0, 1.2, 0)};
            case "far" -> new V[] {new V(70, 30, 90), new V(0, Math.max(8.0, feet.y() * 0.6), 0)};
            case "v2" -> {
                Cast.Shot c = Cast.camera(clip, rig.hand(), target, pitch);
                yield new V[] {base.add(c.eye()), base.add(c.focus())};
            }
            default -> cut(t, feet);
        };
        look(shot[0], shot[1]);
        for (int y = 0; y < H; y++) {
            double up = cam(eye.add(fwd.mul(focal)).add(upv.mul(H / 2.0 - y))).y();
            double dir = fwd.mul(focal).add(upv.mul(H / 2.0 - y)).unit().y();
            double k = Math.max(0.0, Math.min(1.0, dir * 1.6));
            for (int x = 0; x < W; x++) {
                int i = y * W + x;
                cr[i] = SKY_LOW[0] + (SKY_HIGH[0] - SKY_LOW[0]) * (float) k;
                cg[i] = SKY_LOW[1] + (SKY_HIGH[1] - SKY_LOW[1]) * (float) k;
                cb[i] = SKY_LOW[2] + (SKY_HIGH[2] - SKY_LOW[2]) * (float) k;
            }
            if (up > 1.0E9) {
                throw new IllegalStateException();
            }
        }
        ground();
        body(rig, base);
        double last = lastHit(Math.min(t, release));
        double pulse = last < 0 ? 0.0 : GalaxyClock.pulse(t - last);
        V localEye = eye.sub(base);
        new Nova(charge(t), pulse, clip, 1.0, localEye, fwd, rig.hand(), target, V.O.sub(base),
            (tile, rgb, alpha, a, b, c, d) -> glow(tile, rgb, alpha, a.add(base), b.add(base), c.add(base), d.add(base))).draw();
        bloom();
        // GalaxyFx.screen: the world darkened round the charge, the white of the burst
        double dark = 0.0;
        if (t > IronMove.IMPACT_TOP && t < punch() + 2) {
            double charge = IronMove.impactCharge(Math.min(t, release), hits(Math.min(t, release)));
            double fade = t < release ? 1.0 : Math.max(0.0, 1.0 - (t - release) / 14.0);
            dark = (0.18 + 0.27 * charge) * smooth((t - IronMove.IMPACT_TOP) / 16.0) * Math.max(fade, power() >= 1.0 ? 1.0 : 0.0);
        }
        double white = 0.0;
        double wa = t - punch() - (drop() / IronMove.IMPACT_FALL + 4.0);
        if (wa >= 0.0 && wa < 14.0) {
            white = (power() >= 1.0 ? 0.9 : 0.4) * (1.0 - wa / 14.0) * Math.max(0.2, 1.0 - eye.len() / 600.0);
        }
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        for (int i = 0; i < n; i++) {
            double r = cr[i] * (1 - dark) + 0.04 * dark;
            double g = cg[i] * (1 - dark) + 0.008 * dark;
            double b = cb[i] * (1 - dark) + 0.016 * dark;
            r = r * (1 - white) + white;
            g = g * (1 - white) + 0.965 * white;
            b = b * (1 - white) + 0.86 * white;
            img.setRGB(i % W, i / W, (clamp(r) << 16) | (clamp(g) << 8) | clamp(b));
        }
        Graphics2D gr = img.createGraphics();
        gr.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        gr.setColor(Color.BLACK);
        String label = String.format("t %.0f  clip %.1f  charge %.2f  %s", t, clip, charge(t), camera);
        gr.drawString(label, 7, 17);
        gr.setColor(Color.WHITE);
        gr.drawString(label, 6, 16);
        gr.dispose();
        return img;
    }

    static int clamp(double v) {
        return (int) Math.round(255 * Math.max(0.0, Math.min(1.0, v)));
    }

    /** The bloom: the effects' own light blurred and added (Photon's bloom pass, roughly). */
    static void bloom() {
        int radius = Math.max(3, W / 90);
        float[][] chans = {br, bg, bb};
        float[][] outs = {cr, cg, cb};
        for (int c = 0; c < 3; c++) {
            float[] src = chans[c];
            float[] tmp = new float[src.length];
            for (int y = 0; y < H; y++) {
                double acc = 0;
                for (int x = -radius; x < W + radius; x++) {
                    if (x + radius < W) {
                        acc += src[y * W + x + radius];
                    }
                    if (x - radius - 1 >= 0) {
                        acc -= src[y * W + x - radius - 1];
                    }
                    if (x >= 0 && x < W) {
                        tmp[y * W + x] = (float) (acc / (2 * radius + 1));
                    }
                }
            }
            for (int x = 0; x < W; x++) {
                double acc = 0;
                for (int y = -radius; y < H + radius; y++) {
                    if (y + radius < H) {
                        acc += tmp[(y + radius) * W + x];
                    }
                    if (y - radius - 1 >= 0) {
                        acc -= tmp[(y - radius - 1) * W + x];
                    }
                    if (y >= 0 && y < H) {
                        outs[c][y * W + x] += (float) (0.55 * acc / (2 * radius + 1));
                    }
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        tex = ImageIO.read(new File(args[0]));
        List<String> shots = new ArrayList<>();
        for (int i = 2; i < args.length; i++) {
            String a = args[i];
            if (a.startsWith("--size=")) {
                String[] wh = a.substring(7).split("x");
                W = Integer.parseInt(wh[0]);
                H = Integer.parseInt(wh[1]);
            } else if (a.startsWith("--aim=")) {
                aimFist = Double.parseDouble(a.substring(6));
            } else if (a.equals("--slim")) {
                slim = true;
            } else if (a.startsWith("--keys=")) {
                keys = Integer.parseInt(a.substring(7));
            } else if (a.startsWith("--release=")) {
                release = Double.parseDouble(a.substring(10));
            } else {
                shots.add(a);
            }
        }
        // the keys hit in the run's time, one every eighth of it
        for (int k = 0; k < IronMove.IMPACT_KEYS; k++) {
            HITS[k] = IronMove.IMPACT_KEYS_FROM + (release - IronMove.IMPACT_KEYS_FROM) * (k + 1) / (IronMove.IMPACT_KEYS + 0.5);
        }
        int cols = Math.min(3, shots.size());
        int rows = (shots.size() + cols - 1) / cols;
        BufferedImage sheet = new BufferedImage(cols * W, rows * H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        for (int i = 0; i < shots.size(); i++) {
            String[] p = shots.get(i).split(":");
            g.drawImage(render(Double.parseDouble(p[0]), p.length > 1 ? p[1] : "cut"), (i % cols) * W, (i / cols) * H, null);
        }
        g.dispose();
        ImageIO.write(sheet, "png", new File(args[1]));
    }
}
