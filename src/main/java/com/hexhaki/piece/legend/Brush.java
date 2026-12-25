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
package com.hexhaki.piece.legend;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * What the auras and the head effects are drawn with (legend/AuraArt, legend/CrestArt): soft light, stars, tongues of flame, ribbons and
 * flat figures that turn to whoever looks, given in the wearer's own measure from a point of theirs. The eye is at the origin, as it is
 * for every mesh of dragon/FireMesh. A brush is made for one drawing: where, how large, when, for whom ({@code seed}), how much of its
 * shapes ({@code fine}: 1 near, less far off) and how solid. Pure.
 */
final class Brush {
    final FireMesh.Sink sink;
    final double x;
    final double y;
    final double z;
    final double s;
    final double t;
    final int seed;
    final double fine;
    final double alpha;
    /** The way across and the way up of the plane that faces the eye, where {@link #face} last looked. */
    private final double[] f = new double[6];
    private double fx;
    private double fy;
    private double fz;
    /** What the wearer's movement does to all that stands above their head ({@link #bend}). */
    private double lx;
    private double ly;
    private double lz;
    private double twist;
    private boolean bent;
    /** How far out a figure behind the back is there, and how large ({@link #manifest}). */
    private double edge = 99.0;
    private double grown = 1.0;
    /** Which of its lives the one asked for by {@link #life} is in. */
    private int gen;

    Brush(FireMesh.Sink sink, double x, double y, double z, double s, double t, int seed, double fine, double alpha) {
        this.sink = sink;
        this.x = x;
        this.y = y;
        this.z = z;
        this.s = s;
        this.t = t;
        this.seed = seed;
        this.fine = Math.max(0.2, Math.min(1.0, fine));
        this.alpha = alpha;
    }

    /** All that is drawn from now on leans with the wearer: nothing at the chin, the more the higher above it, {@code much} of it. */
    void bend(Sway way, double much) {
        this.lx = way.x * much;
        this.ly = way.y * much;
        this.lz = way.z * much;
        this.twist = way.twist * much;
        this.bent = Math.abs(this.lx) + Math.abs(this.ly) + Math.abs(this.lz) + Math.abs(this.twist) > 1.0E-3;
    }

    /** How far something {@code h} above the top of the head goes with a lean of one: nothing at the chin, a little round the brow, the more the higher. */
    static double give(double h) {
        double k = h + 0.45;
        return k <= 0.0 ? 0.0 : k * (0.22 + 0.62 * k);
    }

    /** The figure behind the back drawn from now on is {@code shown} (0 to 1) there: from its middle outward, its edge the brightest. */
    void manifest(double shown) {
        this.edge = shown >= 1.0 ? 99.0 : shown * (REACH + SOFT);
        this.grown = shown >= 1.0 ? 1.0 : 0.82 + 0.18 * (1.0 - (1.0 - shown) * (1.0 - shown));
    }

    /** How far such a figure reaches from its middle, and how wide the edge is along which it comes. */
    static final double REACH = 1.2;
    static final double SOFT = 0.4;

    /** {@code argb} at ({@code u}, {@code v}) of a figure that is not whole yet. */
    private int part(double u, double v, int argb) {
        double k = (this.edge - Math.sqrt(u * u + v * v)) / SOFT;
        if (k >= 1.0 || argb >>> 24 == 0) {
            return argb;
        }
        return k <= 0.0 ? argb & 0xFFFFFF : (int) ((argb >>> 24) * k) << 24 | FireMesh.mix(argb & 0xFFFFFF, 0xFFFFFF, 0.7 * (1.0 - k)) & 0xFFFFFF;
    }

    // ---------------------------------------------------------------------------------------------------------------- how many, how old

    /** How many of {@code n} there are at this detail. */
    int count(int n) {
        return Math.max(Math.min(3, n), (int) Math.round(n * this.fine));
    }

    double rand(int k) {
        return FireMesh.rand(this.seed, k);
    }

    /** How far (0 to 1) the {@code k}th of a swarm is through the life it is in, each {@code seconds} long; {@link #own} is this life's chance. */
    double life(int k, double seconds) {
        double at = this.t / seconds + this.rand(k * 7 + 1);
        double n = Math.floor(at);
        this.gen = this.seed + (int) n * 31 + k * 101;
        return at - n;
    }

    double own(int i) {
        return FireMesh.rand(this.gen, i);
    }

    /** In over the first {@code in} of a life, out over its last {@code out}. */
    static double fade(double u, double in, double out) {
        return Math.max(0.0, Math.min(1.0, Math.min(u / in, (1.0 - u) / out)));
    }

    /** The colour {@code u} (0 to 1) along {@code rgb}. */
    static int ramp(double u, int... rgb) {
        double at = Math.max(0.0, Math.min(1.0, u)) * (rgb.length - 1);
        int i = Math.min(rgb.length - 2, (int) at);
        return rgb.length == 1 ? rgb[0] : FireMesh.mix(rgb[i], rgb[i + 1], at - i);
    }

    int argb(double a, int rgb) {
        return FireMesh.argb(a * this.alpha, rgb);
    }

    // ---------------------------------------------------------------------------------------------------------------- shapes in space

    /** A quad of four of the wearer's points (x, y, z each), a colour (ARGB, {@link #argb}) for each. */
    void quad(double ax, double ay, double az, int ca, double bx, double by, double bz, int cb, double cx, double cy, double cz, int cc, double dx, double dy, double dz, int cd) {
        if ((ca | cb | cc | cd) >>> 24 == 0) {
            return;
        }
        if (this.bent) {
            double ha = give(ay);
            double hb = give(by);
            double hc = give(cy);
            double hd = give(dy);
            FireMesh.quad(this.sink, this.x + (ax + (this.lx - az * this.twist) * ha) * this.s, this.y + (ay + this.ly * ha) * this.s, this.z + (az + (this.lz + ax * this.twist) * ha) * this.s, ca,
                this.x + (bx + (this.lx - bz * this.twist) * hb) * this.s, this.y + (by + this.ly * hb) * this.s, this.z + (bz + (this.lz + bx * this.twist) * hb) * this.s, cb,
                this.x + (cx + (this.lx - cz * this.twist) * hc) * this.s, this.y + (cy + this.ly * hc) * this.s, this.z + (cz + (this.lz + cx * this.twist) * hc) * this.s, cc,
                this.x + (dx + (this.lx - dz * this.twist) * hd) * this.s, this.y + (dy + this.ly * hd) * this.s, this.z + (dz + (this.lz + dx * this.twist) * hd) * this.s, cd);
            return;
        }
        FireMesh.quad(this.sink, this.x + ax * this.s, this.y + ay * this.s, this.z + az * this.s, ca, this.x + bx * this.s, this.y + by * this.s, this.z + bz * this.s, cb,
            this.x + cx * this.s, this.y + cy * this.s, this.z + cz * this.s, cc, this.x + dx * this.s, this.y + dy * this.s, this.z + dz * this.s, cd);
    }

    /** A spark that flies: a thin spindle along its motion. */
    void streak(double px, double py, double pz, double vx, double vy, double vz, double length, double width, int rgb, double a) {
        double h = this.bent ? give(py) : 0.0;
        FireMesh.streak(this.sink, this.x + (px + (this.lx - pz * this.twist) * h) * this.s, this.y + (py + this.ly * h) * this.s, this.z + (pz + (this.lz + px * this.twist) * h) * this.s, vx, vy, vz, length * this.s, width * this.s, rgb, a * this.alpha);
    }

    /** A spark that flies, in one quad that faces the eye: bright at its head, gone at its tail. */
    void dash(double px, double py, double pz, double vx, double vy, double vz, double length, double width, int rgb, double a) {
        double l = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (l < 1.0E-6 || a * this.alpha < 0.02) {
            return;
        }
        vx /= l;
        vy /= l;
        vz /= l;
        double dx = this.x + px * this.s;
        double dy = this.y + py * this.s;
        double dz = this.z + pz * this.s;
        double rx = vy * dz - vz * dy;
        double ry = vz * dx - vx * dz;
        double rz = vx * dy - vy * dx;
        double k = width / Math.max(1.0E-6, Math.sqrt(rx * rx + ry * ry + rz * rz));
        rx *= k;
        ry *= k;
        rz *= k;
        double front = length * 0.3;
        double back = length * 0.7;
        double mx = px + vx * front * 0.5;
        double my = py + vy * front * 0.5;
        double mz = pz + vz * front * 0.5;
        int side = this.argb(a, rgb);
        this.quad(px + vx * front, py + vy * front, pz + vz * front, this.argb(a, FireMesh.mix(rgb, 0xFFFFFF, 0.7)), mx + rx, my + ry, mz + rz, side, px - vx * back, py - vy * back, pz - vz * back,
            this.argb(0.0, rgb), mx - rx, my - ry, mz - rz, side);
    }

    /** A cut stone, {@code wide} and {@code tall} each way from its middle along ({@code ux}, {@code uy}, {@code uz}) (unit), its sides lit apart. */
    void stone(double px, double py, double pz, double ux, double uy, double uz, double wide, double tall, double low, int light, int dark, double a) {
        double[] b = new double[6];
        FireMesh.basis(ux, uy, uz, b);
        for (int k = 0; k < 5; k++) {
            double p = 2 * Math.PI * k / 5;
            double q = 2 * Math.PI * (k + 1) / 5;
            double c0 = Math.cos(p) * wide;
            double s0 = Math.sin(p) * wide;
            double c1 = Math.cos(q) * wide;
            double s1 = Math.sin(q) * wide;
            int side = FireMesh.mix(dark, light, 0.5 + 0.5 * Math.sin(p * 2.0 + 0.8));
            int c = this.argb(a, side);
            int tip = this.argb(a, FireMesh.mix(side, 0xFFFFFF, 0.55));
            double ax = px + b[0] * c0 + b[3] * s0;
            double ay = py + b[1] * c0 + b[4] * s0;
            double az = pz + b[2] * c0 + b[5] * s0;
            double bx = px + b[0] * c1 + b[3] * s1;
            double by = py + b[1] * c1 + b[4] * s1;
            double bz = pz + b[2] * c1 + b[5] * s1;
            this.quad(px + ux * tall, py + uy * tall, pz + uz * tall, tip, ax, ay, az, c, px - ux * low, py - uy * low, pz - uz * low, c, bx, by, bz, c);
        }
    }

    // ---------------------------------------------------------------------------------------------------------------- shapes that face the eye

    /** Turns the flat shapes to come to the eye, about the wearer's point ({@code px}, {@code py}, {@code pz}). */
    void face(double px, double py, double pz) {
        this.fx = px;
        this.fy = py;
        this.fz = pz;
        double dx = this.x + px * this.s;
        double dy = this.y + py * this.s;
        double dz = this.z + pz * this.s;
        double flat = Math.sqrt(dx * dx + dz * dz);
        double l = Math.sqrt(flat * flat + dy * dy);
        if (l < 1.0E-6) {
            dx = 0.0;
            dz = 1.0;
            dy = 0.0;
            flat = l = 1.0;
        }
        double rx = flat < 1.0E-6 ? 1.0 : -dz / flat;
        double rz = flat < 1.0E-6 ? 0.0 : dx / flat;
        this.f[0] = rx;
        this.f[1] = 0.0;
        this.f[2] = rz;
        // up: square to the way across and to the way to the eye, never pointing down
        this.f[3] = -rz * dy / l;
        this.f[4] = flat / l;
        this.f[5] = rx * dy / l;
    }

    /**
     * Lays the flat shapes down about the wearer's point ({@code px}, {@code py}, {@code pz}), across along x and up along z, then raises
     * the plane {@code raise} (radians) about the way {@code toward} (radians, x = -sin, z = cos), which stays level.
     */
    void lay(double px, double py, double pz, double raise, double toward) {
        double c = Math.cos(raise);
        double n = Math.sin(raise);
        double kx = -Math.sin(toward);
        double kz = Math.cos(toward);
        this.fx = px;
        this.fy = py;
        this.fz = pz;
        // each axis turned about the level axis k: v cos + (k x v) sin + k (k . v)(1 - cos)
        this.f[0] = c + kx * kx * (1.0 - c);
        this.f[1] = kz * n;
        this.f[2] = kz * kx * (1.0 - c);
        this.f[3] = kx * kz * (1.0 - c);
        this.f[4] = -kx * n;
        this.f[5] = c + kz * kz * (1.0 - c);
    }

    /** The way (radians, as {@link #lay} asks for it) that is level and square to the eye's: a plane raised about it comes up to the eye. */
    double across() {
        return Math.atan2(this.z, this.x);
    }

    /** ... pushed {@code by} toward the eye (away from it below nothing). */
    void face(double px, double py, double pz, double by) {
        double dx = this.x + px * this.s;
        double dy = this.y + py * this.s;
        double dz = this.z + pz * this.s;
        double l = Math.max(1.0E-6, Math.sqrt(dx * dx + dy * dy + dz * dz));
        this.face(px - dx / l * by, py - dy / l * by, pz - dz / l * by);
    }

    /**
     * Turns the flat shapes to come square to a back that is toward {@code yaw}'s other side (radians: the way they face, x = -sin, z = cos),
     * about a point {@code out} behind the wearer's middle and {@code h} high; {@code layer} by {@code layer} one lies before the last, on
     * whichever side it is looked at from.
     */
    void back(double yaw, double out, double h, double layer) {
        double bx = Math.sin(yaw);
        double bz = -Math.cos(yaw);
        double side = (this.x + bx * out * this.s) * bx + (this.z + bz * out * this.s) * bz > 0.0 ? -1.0 : 1.0;
        double at = out + side * layer * 0.012;
        this.fx = bx * at;
        this.fy = h;
        this.fz = bz * at;
        this.f[0] = Math.cos(yaw);
        this.f[1] = 0.0;
        this.f[2] = Math.sin(yaw);
        this.f[3] = 0.0;
        this.f[4] = 1.0;
        this.f[5] = 0.0;
    }

    /** How solid what stands behind that back is to whoever looks: whole from before, faint from behind the wearer, who is seen through it. */
    double veil(double yaw, double out, double h) {
        double bx = Math.sin(yaw);
        double bz = -Math.cos(yaw);
        double dx = this.x + bx * out * this.s;
        double dy = this.y + h * this.s;
        double dz = this.z + bz * out * this.s;
        double from = -(dx * bx + dz * bz) / Math.max(1.0E-6, Math.sqrt(dx * dx + dy * dy + dz * dz)); // 1: looked at from straight behind them
        return 1.0 - 0.74 * Math.max(0.0, Math.min(1.0, from * 1.6 + 0.1));
    }

    private double px(double u, double v) {
        return this.fx + this.f[0] * u + this.f[3] * v;
    }

    private double py(double u, double v) {
        return this.fy + this.f[1] * u + this.f[4] * v;
    }

    private double pz(double u, double v) {
        return this.fz + this.f[2] * u + this.f[5] * v;
    }

    /** A quad in the plane {@link #face} chose: across and up of each corner, a colour (ARGB) for each. */
    void flat(double au, double av, int ca, double bu, double bv, int cb, double cu, double cv, int cc, double du, double dv, int cd) {
        if (this.edge < 90.0) {
            ca = this.part(au, av, ca);
            cb = this.part(bu, bv, cb);
            cc = this.part(cu, cv, cc);
            cd = this.part(du, dv, cd);
            if ((ca | cb | cc | cd) >>> 24 == 0) {
                return;
            }
            au *= this.grown;
            av *= this.grown;
            bu *= this.grown;
            bv *= this.grown;
            cu *= this.grown;
            cv *= this.grown;
            du *= this.grown;
            dv *= this.grown;
        }
        this.quad(this.px(au, av), this.py(au, av), this.pz(au, av), ca, this.px(bu, bv), this.py(bu, bv), this.pz(bu, bv), cb, this.px(cu, cv), this.py(cu, cv), this.pz(cu, cv), cc,
            this.px(du, dv), this.py(du, dv), this.pz(du, dv), cd);
    }

    /** A tongue of flame in the plane chosen, from ({@code u}, {@code v}) to ({@code du}, {@code dv}) further, as {@link #lick} is made. */
    void tongue(double u, double v, double du, double dv, double wide, int low, int high, double a, double phase) {
        double l = Math.hypot(du, dv);
        if (a * this.alpha < 0.02 || l < 0.005) {
            return;
        }
        double ru = dv / l;
        double rv = -du / l;
        boolean whole = this.fine > 0.5;
        int rows = whole ? 6 : 2;
        double[] at = FEW;
        for (int i = 0; i < rows; i++) {
            int i0 = whole ? i : i * 3;
            int i1 = whole ? i + 1 : i * 3 + 3;
            double u0 = UP[i0];
            double u1 = UP[i1];
            double s0 = u0 * u0 * 1.1 * Math.sin(phase - u0 * 2.7) * wide;
            double s1 = u1 * u1 * 1.1 * Math.sin(phase - u1 * 2.7) * wide;
            int c0 = this.argb(a * SEEN[i0], FireMesh.mix(low, high, u0));
            int c1 = this.argb(a * SEEN[i1], FireMesh.mix(low, high, u1));
            for (int k = 0; k + 1 < at.length; k++) {
                double a0 = s0 + at[k] * ACROSS[i0] * wide;
                double b0 = s0 + at[k + 1] * ACROSS[i0] * wide;
                double a1 = s1 + at[k] * ACROSS[i1] * wide;
                double b1 = s1 + at[k + 1] * ACROSS[i1] * wide;
                boolean pe = Math.abs(at[k]) > 0.9;
                boolean qe = Math.abs(at[k + 1]) > 0.9;
                this.flat(u + du * u0 + ru * a0, v + dv * u0 + rv * a0, pe ? c0 & 0xFFFFFF : c0, u + du * u1 + ru * a1, v + dv * u1 + rv * a1, pe ? c1 & 0xFFFFFF : c1,
                    u + du * u1 + ru * b1, v + dv * u1 + rv * b1, qe ? c1 & 0xFFFFFF : c1, u + du * u0 + ru * b0, v + dv * u0 + rv * b0, qe ? c0 & 0xFFFFFF : c0);
            }
        }
    }

    /** A bar in the plane chosen, {@code w0} half across at one end and {@code w1} at the other, a colour (ARGB) for each side of it. */
    void bar(double au, double av, double bu, double bv, double w0, double w1, int left, int right) {
        double l = Math.max(1.0E-6, Math.hypot(bu - au, bv - av));
        double ru = (bv - av) / l;
        double rv = -(bu - au) / l;
        this.flat(au - ru * w0, av - rv * w0, left, bu - ru * w1, bv - rv * w1, left, bu + ru * w1, bv + rv * w1, right, au + ru * w0, av + rv * w0, right);
    }

    /** Part of a ring in the plane chosen: {@code r} out, from {@code start} through {@code sweep}, {@code wide} at its middle and nothing at its ends. */
    void crescent(double u, double v, double r, double start, double sweep, double wide, int from, int to, double in, double out) {
        int n = Math.max(6, (int) Math.round(18 * this.fine));
        for (int i = 0; i < n; i++) {
            double p = (double) i / n;
            double q = (double) (i + 1) / n;
            double a0 = start + sweep * p;
            double a1 = start + sweep * q;
            double w0 = wide * Math.sin(Math.PI * p);
            double w1 = wide * Math.sin(Math.PI * q);
            int c0 = FireMesh.mix(from, to, p);
            int c1 = FireMesh.mix(from, to, q);
            this.flat(u + Math.cos(a0) * (r - w0), v + Math.sin(a0) * (r - w0), this.argb(in, c0), u + Math.cos(a0) * r, v + Math.sin(a0) * r, this.argb(out, c0), u + Math.cos(a1) * r,
                v + Math.sin(a1) * r, this.argb(out, c1), u + Math.cos(a1) * (r - w1), v + Math.sin(a1) * (r - w1), this.argb(in, c1));
        }
    }

    /** A star that twinkles, in the plane chosen. */
    void twinkle(double u, double v, double r, double turn, int rgb, double a) {
        if (this.fine > 0.45) {
            this.light(u, v, r * 0.75, rgb, a * 0.5);
        }
        int white = this.argb(a, FireMesh.mix(rgb, 0xFFFFFF, 0.8));
        int tip = this.argb(0.0, rgb);
        double w = r * 0.13;
        for (int k = 0; k < 4; k++) {
            double c = Math.cos(turn + k * Math.PI / 2);
            double n = Math.sin(turn + k * Math.PI / 2);
            double l = k % 2 == 0 ? r : r * 0.72;
            this.flat(u, v, white, u - n * w, v + c * w, white, u + c * l, v + n * l, tip, u + n * w, v - c * w, white);
        }
    }

    /** An outline (across and up of each corner, a star about its first point) filled from {@code mid} in its first point to {@code rim}. */
    void fan(double[] uv, int mid, int rim) {
        int n = uv.length / 2 - 1;
        for (int i = 0; i < n; i += 2) {
            int a = 1 + i;
            int b = 1 + (i + 1) % n;
            int c = i + 1 < n ? 1 + (i + 2) % n : b;
            this.flat(uv[0], uv[1], mid, uv[a * 2], uv[a * 2 + 1], rim, uv[b * 2], uv[b * 2 + 1], rim, uv[c * 2], uv[c * 2 + 1], rim);
        }
    }

    /** Light: solid in its middle, gone at {@code r}. */
    void glow(double px, double py, double pz, double r, int rgb, double a) {
        this.face(px, py, pz);
        this.light(0.0, 0.0, r, rgb, a);
    }

    /** A soft puff in four quads: a cloud is many of them. */
    void puff(double px, double py, double pz, double r, int rgb, double a) {
        if (a * this.alpha < 0.01 || r < 0.004) {
            return;
        }
        this.face(px, py, pz);
        this.haze(0.0, 0.0, r, rgb, a);
    }

    /** ... in the plane chosen. */
    void haze(double u, double v, double r, int rgb, double a) {
        int mid = this.argb(a, rgb);
        int clear = this.argb(0.0, rgb);
        int n = this.fine > 0.5 ? 8 : 6;
        for (int i = 0; i < n; i += 2) {
            double p = 2 * Math.PI * i / n;
            double q = 2 * Math.PI * (i + 1) / n;
            double w = 2 * Math.PI * (i + 2) / n;
            this.flat(u, v, mid, u + Math.cos(p) * r, v + Math.sin(p) * r, clear, u + Math.cos(q) * r, v + Math.sin(q) * r, clear, u + Math.cos(w) * r, v + Math.sin(w) * r, clear);
        }
    }

    /** ... in the plane chosen. */
    void light(double u, double v, double r, int rgb, double a) {
        if (a * this.alpha < 0.01 || r < 0.002) {
            return;
        }
        int n = this.fine > 0.6 && r > 0.07 ? 10 : 6;
        int mid = this.argb(a, rgb);
        int half = this.argb(a * 0.42, rgb);
        int clear = this.argb(0.0, rgb);
        if (n == 6) {
            for (int i = 0; i < n; i += 2) {
                double p = 2 * Math.PI * i / n;
                double q = 2 * Math.PI * (i + 1) / n;
                double w = 2 * Math.PI * (i + 2) / n;
                this.flat(u, v, mid, u + Math.cos(p) * r, v + Math.sin(p) * r, clear, u + Math.cos(q) * r, v + Math.sin(q) * r, clear, u + Math.cos(w) * r, v + Math.sin(w) * r, clear);
            }
            return;
        }
        double in = r * 0.45;
        for (int i = 0; i < n; i++) {
            double p = 2 * Math.PI * i / n;
            double q = 2 * Math.PI * (i + 1) / n;
            if (i % 2 == 0) {
                double w = 2 * Math.PI * (i + 2) / n;
                this.flat(u, v, mid, u + Math.cos(p) * in, v + Math.sin(p) * in, half, u + Math.cos(q) * in, v + Math.sin(q) * in, half, u + Math.cos(w) * in, v + Math.sin(w) * in, half);
            }
            this.flat(u + Math.cos(p) * in, v + Math.sin(p) * in, half, u + Math.cos(p) * r, v + Math.sin(p) * r, clear, u + Math.cos(q) * r, v + Math.sin(q) * r, clear,
                u + Math.cos(q) * in, v + Math.sin(q) * in, half);
        }
    }

    /** A disc in the plane chosen, {@code squash} as tall as it is wide, {@code in} its middle's alpha and {@code out} its edge's. */
    void disc(double u, double v, double r, double squash, int mid, int rim, double in, double out) {
        int n = Math.max(8, 2 * (int) Math.round(9 * this.fine));
        int c = this.argb(in, mid);
        int e = this.argb(out, rim);
        for (int i = 0; i < n; i += 2) {
            double p = 2 * Math.PI * i / n;
            double q = 2 * Math.PI * (i + 1) / n;
            double w = 2 * Math.PI * (i + 2) / n;
            this.flat(u, v, c, u + Math.cos(p) * r, v + Math.sin(p) * r * squash, e, u + Math.cos(q) * r, v + Math.sin(q) * r * squash, e, u + Math.cos(w) * r, v + Math.sin(w) * r * squash, e);
        }
    }

    /** A ring in the plane chosen, from {@code r0} to {@code r1}, {@code in} seen at its inner edge and {@code out} at its outer. */
    void ring(double u, double v, double r0, double r1, int rgb, double in, double out) {
        int n = Math.max(10, (int) Math.round((r1 > 0.2 ? 32 : 16) * Math.sqrt(this.fine)));
        int c = this.argb(in, rgb);
        int e = this.argb(out, rgb);
        for (int i = 0; i < n; i++) {
            double p = 2 * Math.PI * i / n;
            double q = 2 * Math.PI * (i + 1) / n;
            this.flat(u + Math.cos(p) * r0, v + Math.sin(p) * r0, c, u + Math.cos(p) * r1, v + Math.sin(p) * r1, e, u + Math.cos(q) * r1, v + Math.sin(q) * r1, e, u + Math.cos(q) * r0,
                v + Math.sin(q) * r0, c);
        }
    }

    /** A star that twinkles: four thin points about a small light. */
    void star(double px, double py, double pz, double r, double turn, int rgb, double a) {
        if (a * this.alpha < 0.02) {
            return;
        }
        this.face(px, py, pz);
        this.twinkle(0.0, 0.0, r, turn, rgb, a);
    }

    private static final double[] UP = {0.0, 0.12, 0.27, 0.45, 0.63, 0.82, 1.0};
    private static final double[] ACROSS = {0.45, 0.88, 1.0, 0.86, 0.61, 0.32, 0.0};
    private static final double[] SEEN = {0.0, 0.75, 1.0, 1.0, 0.9, 0.6, 0.0};

    /**
     * A tongue of flame that stands on a point and faces the eye: {@code tall} up and leaning ({@code lx}, {@code lz}), {@code wide} half
     * across its belly, soft along its sides, {@code low} at its foot and {@code high} at its tip, swaying with {@code phase}.
     */
    void lick(double px, double py, double pz, double lx, double tall, double lz, double wide, int low, int high, double a, double phase) {
        if (a * this.alpha < 0.02 || Math.abs(tall) < 0.01) {
            return;
        }
        double dx = this.x + (px + lx * 0.5) * this.s;
        double dy = this.y + (py + tall * 0.5) * this.s;
        double dz = this.z + (pz + lz * 0.5) * this.s;
        // across: square to the flame's own way and to the eye's
        double rx = tall * dz - lz * dy;
        double ry = lz * dx - lx * dz;
        double rz = lx * dy - tall * dx;
        double l = Math.sqrt(rx * rx + ry * ry + rz * rz);
        if (l < 1.0E-6) {
            return;
        }
        rx /= l;
        ry /= l;
        rz /= l;
        boolean whole = this.fine > 0.5;
        int rows = whole ? 6 : 2;
        for (int i = 0; i < rows; i++) {
            int i0 = whole ? i : i * 3;
            int i1 = whole ? i + 1 : i * 3 + 3;
            double u0 = UP[i0];
            double u1 = UP[i1];
            double s0 = u0 * u0 * 1.1 * Math.sin(phase - u0 * 2.7) * wide;
            double s1 = u1 * u1 * 1.1 * Math.sin(phase - u1 * 2.7) * wide;
            double w0 = ACROSS[i0] * wide;
            double w1 = ACROSS[i1] * wide;
            int c0 = this.argb(a * SEEN[i0], FireMesh.mix(low, high, u0));
            int c1 = this.argb(a * SEEN[i1], FireMesh.mix(low, high, u1));
            int e0 = this.argb(0.0, FireMesh.mix(low, high, u0));
            int e1 = this.argb(0.0, FireMesh.mix(low, high, u1));
            double x0 = px + lx * u0;
            double y0 = py + tall * u0;
            double z0 = pz + lz * u0;
            double x1 = px + lx * u1;
            double y1 = py + tall * u1;
            double z1 = pz + lz * u1;
            double[] at = FEW;
            for (int k = 0; k + 1 < at.length; k++) {
                double p = at[k];
                double q = at[k + 1];
                int p0 = Math.abs(p) > 0.9 ? e0 : c0;
                int p1 = Math.abs(p) > 0.9 ? e1 : c1;
                int q0 = Math.abs(q) > 0.9 ? e0 : c0;
                int q1 = Math.abs(q) > 0.9 ? e1 : c1;
                double a0 = s0 + p * w0;
                double b0 = s0 + q * w0;
                double a1 = s1 + p * w1;
                double b1 = s1 + q * w1;
                this.quad(x0 + rx * a0, y0 + ry * a0, z0 + rz * a0, p0, x1 + rx * a1, y1 + ry * a1, z1 + rz * a1, p1, x1 + rx * b1, y1 + ry * b1, z1 + rz * b1, q1, x0 + rx * b0,
                    y0 + ry * b0, z0 + rz * b0, q0);
            }
        }
    }

    // ---------------------------------------------------------------------------------------------------------------- one body of fire

    /**
     * How one fire burns: how high its foot is, how tall and how far to each side it stands (blocks), how fast it climbs, how torn it is
     * (0 a candle, 1 a blaze), how much it winds about itself, and its colours from its faintest edge to its heart.
     */
    record Blaze(double foot, double tall, double half, double speed, double torn, double wind, int... rgb) {
    }

    private double[] heat = new double[0];
    private double[] place = new double[0];

    /** How finely a sheet of fire is woven up close: a low one needs less. */
    int weave = 30;
    /** How small its tongues are: 1 a bonfire's, more for a little one. */
    double knit = 1.0;

    /**
     * A body of fire that stands upright and faces the eye, {@code push} toward it from the wearer's middle (away below nothing): one sheet
     * whose heat flows upward and tears off at its tips, its colour the heat's at every point. {@code clear} (0 to 1) of it is taken away
     * before the face of a wearer who looks at the eye. The same at the same time for everyone, whatever the frame.
     */
    void blaze(Blaze f, double push, double clear, double a) {
        int cols = Math.max(9, (int) Math.round(this.weave * this.fine));
        int rows = cols;
        int n = (cols + 1) * (rows + 1);
        if (this.heat.length < n) {
            this.heat = new double[n];
            this.place = new double[n * 2];
        }
        double l = Math.max(1.0E-6, Math.hypot(this.x, this.z));
        this.face(-this.x / l * push, f.foot, -this.z / l * push);
        // stands up: half way between square to the eye and upright
        this.f[4] += 1.0;
        double up = Math.sqrt(this.f[3] * this.f[3] + this.f[4] * this.f[4] + this.f[5] * this.f[5]);
        this.f[3] /= up;
        this.f[4] /= up;
        this.f[5] /= up;
        double t = this.t * f.speed;
        int salt = this.seed + (push < 0.0 ? 0 : 977);
        for (int j = 0; j <= rows; j++) {
            double v = (double) j / rows;
            double y = v * f.tall;
            double wide = (0.86 + 0.14 * soft(v / 0.2)) * Math.pow(Math.max(0.0, 1.0 - Math.pow(v, 1.6)), 0.85);
            double drift = (noise(1.7 * this.knit * y - t * 1.1, 3.1, salt) - 0.5) * 0.55 * v * f.half * (0.6 + f.torn);
            for (int i = 0; i <= cols; i++) {
                int k = j * (cols + 1) + i;
                double u = 2.0 * i / cols - 1.0;
                double x = u * f.half;
                double bend = noise(x * 3.2 * this.knit + 11.0, y * 3.0 * this.knit - t * 1.6, salt + 5) - 0.5;
                double nx = x * 6.4 * this.knit + bend * 1.5;
                double ny = y * 3.6 * this.knit - t * 2.4;
                double grain = this.knit > 1.0 ? 0.86 * noise(nx, ny, salt) + 0.14 * noise(nx * 2.1 + 5.0, ny * 1.9 - t, salt + 1)
                    : 0.58 * noise(nx, ny, salt) + 0.29 * noise(nx * 2.1 + 5.0, ny * 1.9 - t, salt + 1) + 0.13 * noise(nx * 4.3, ny * 3.6 - 2.0 * t, salt + 2);
                double d;
                if (f.wind > 0.0) { // two strands about each other
                    double turn = v * 7.5 * f.wind - t * 2.6;
                    double off = 0.5 * wide * Math.sin(turn);
                    double one = Math.abs(u - off) / Math.max(0.05, 0.62 * wide);
                    double two = Math.abs(u + off) / Math.max(0.05, 0.62 * wide);
                    d = Math.min(one, two) * 0.8 + 0.2 * Math.abs(u) / Math.max(0.05, wide);
                } else {
                    d = Math.abs(u) / Math.max(0.05, wide);
                }
                double h = 1.18 - 1.0 * Math.pow(d, 2.4) - 0.62 * v + (grain - 0.52) * (1.1 + 2.0 * v) * (0.55 + 0.75 * f.torn);
                h *= soft((v - 0.13 * noise(x * 7.0 * this.knit, t * 0.9, salt + 9)) / 0.11) * soft((1.0 - v) / 0.12);
                if (clear > 0.0) {
                    double fy = (f.foot + y + 0.31) / 0.2;
                    double fx = x / 0.29;
                    h -= 1.8 * clear * soft((1.4 - Math.sqrt(fx * fx + fy * fy)) / 0.55);
                }
                this.heat[k] = h;
                this.place[k * 2] = x + drift + bend * 0.1 * v / this.knit;
                this.place[k * 2 + 1] = y;
            }
        }
        for (int j = 0; j < rows; j++) {
            for (int i = 0; i < cols; i++) {
                int p = j * (cols + 1) + i;
                int q = p + cols + 1;
                if (this.heat[p] <= 0.0 && this.heat[p + 1] <= 0.0 && this.heat[q] <= 0.0 && this.heat[q + 1] <= 0.0) {
                    continue;
                }
                // cut along the diagonal its heat runs on, so that slanting tongues keep a smooth edge
                if (Math.abs(this.heat[p] - this.heat[q + 1]) <= Math.abs(this.heat[p + 1] - this.heat[q])) {
                    this.flat(this.place[p * 2], this.place[p * 2 + 1], this.lit(f, p, a), this.place[q * 2], this.place[q * 2 + 1], this.lit(f, q, a), this.place[q * 2 + 2], this.place[q * 2 + 3],
                        this.lit(f, q + 1, a), this.place[p * 2 + 2], this.place[p * 2 + 3], this.lit(f, p + 1, a));
                } else {
                    this.flat(this.place[q * 2], this.place[q * 2 + 1], this.lit(f, q, a), this.place[q * 2 + 2], this.place[q * 2 + 3], this.lit(f, q + 1, a), this.place[p * 2 + 2], this.place[p * 2 + 3],
                        this.lit(f, p + 1, a), this.place[p * 2], this.place[p * 2 + 1], this.lit(f, p, a));
                }
            }
        }
    }

    private int lit(Blaze f, int k, double a) {
        double h = this.heat[k];
        if (this.knit > 1.0) { // a little one is painted: a clean edge, a few flat colours one inside the other
            double band = h * f.rgb.length * 0.95;
            double at = Math.floor(band) + soft((band - Math.floor(band) - 0.62) / 0.38);
            return this.argb(a * soft(h / 0.12), ramp(at / f.rgb.length, f.rgb));
        }
        return this.argb(a * soft(h / 0.3), ramp(h * 0.95, f.rgb));
    }

    private static double soft(double u) {
        double k = Math.max(0.0, Math.min(1.0, u));
        return k * k * (3.0 - 2.0 * k);
    }

    /** Smooth chance (0 to 1) over the plane, a new one for every {@code salt}. */
    static double noise(double x, double y, int salt) {
        double fx = Math.floor(x);
        double fy = Math.floor(y);
        int ix = (int) fx;
        int iy = (int) fy;
        double u = soft(x - fx);
        double v = soft(y - fy);
        double a = chance(ix, iy, salt);
        double b = chance(ix + 1, iy, salt);
        double c = chance(ix, iy + 1, salt);
        double d = chance(ix + 1, iy + 1, salt);
        return a + (b - a) * u + (c - a) * v + (a - b - c + d) * u * v;
    }

    private static double chance(int x, int y, int salt) {
        int h = x * 374761393 + y * 668265263 + salt * 1274126177;
        h = (h ^ h >>> 13) * 1274126177;
        return ((h ^ h >>> 16) & 0xFFFFFF) / (double) 0x1000000;
    }

    private static final double[] FEW = {-1.0, 0.0, 1.0};

    /**
     * A fire: {@code n} tongues, each alive for about {@code seconds}, born between {@code r0} and {@code r1} out at {@code h} high, climbing
     * {@code rise}, {@code tall} and {@code wide} at their fullest, turning {@code swirl} about the middle and drawn {@code in} (0 to 1) toward
     * it as they climb; {@code rgb} from the newest and hottest to the last.
     */
    void fire(int first, int n, double seconds, double r0, double r1, double h, double rise, double tall, double wide, double swirl, double in, double a, int... rgb) {
        for (int k = 0; k < this.count(n); k++) {
            double u = this.life(first + k, seconds * (0.75 + 0.5 * this.rand(first + k + 300)));
            double turn = 2 * Math.PI * this.own(1) + swirl * u;
            double r = (r0 + (r1 - r0) * Math.sqrt(this.own(2))) * (1.0 - in * u);
            double full = Math.sin(Math.PI * Math.min(1.0, 0.18 + u * 0.82));
            double big = full * (0.7 + 0.6 * this.own(3)) * (this.fine < 0.5 ? 1.25 : 1.0);
            double cos = Math.cos(turn);
            double sin = Math.sin(turn);
            double lean = -in * r * 0.9 * tall;
            double side = swirl * 0.12 * tall;
            this.lick(cos * r, h + rise * u, sin * r, cos * lean - sin * side, tall * big, sin * lean + cos * side, wide * big, ramp(u * 0.85, rgb), ramp(u * 0.85 + 0.3, rgb),
                a * fade(u, 0.12, 0.4), this.t * 8.0 + (first + k) * 1.7);
        }
    }

    /** Sparks that climb from between two radii at {@code h}, {@code rise} high, weaving, thin and bright. */
    void sparks(int first, int n, double seconds, double r0, double r1, double h, double rise, double size, double a, int... rgb) {
        for (int k = 0; k < this.count(n); k++) {
            double u = this.life(first + k, seconds * (0.7 + 0.6 * this.rand(first + k + 300)));
            double turn = 2 * Math.PI * this.own(1) + 1.3 * u;
            double r = r0 + (r1 - r0) * this.own(2) + 0.05 * Math.sin(this.t * 4.0 + k);
            int c = ramp(u, rgb);
            double px = Math.cos(turn) * r;
            double pz = Math.sin(turn) * r;
            double py = h + rise * (0.35 + 0.65 * this.own(3)) * Math.pow(u, 0.8);
            this.dash(px, py, pz, 0.35 * Math.sin(this.t * 3.0 + k), 1.0, 0.35 * Math.cos(this.t * 3.4 + k), size * 4.5, size * 0.65, c, a * fade(u, 0.1, 0.5));
            if (k % 3 == 0 && this.fine > 0.6) {
                this.glow(px, py, pz, size * 2.6, c, 0.35 * a * fade(u, 0.1, 0.5));
            }
        }
    }

    /** Dust that hangs and drifts: small lights between two radii and two heights, each breathing by itself. */
    void dust(int first, int n, double r0, double r1, double h0, double h1, double size, double a, int... rgb) {
        for (int k = 0; k < this.count(n); k++) {
            int i = first + k;
            double turn = 2 * Math.PI * this.rand(i * 3) + this.t * (0.15 + 0.35 * this.rand(i * 3 + 1));
            double r = r0 + (r1 - r0) * this.rand(i * 3 + 2);
            double py = h0 + (h1 - h0) * this.rand(i * 3 + 900) + 0.05 * Math.sin(this.t * 0.9 + i * 2.1);
            double beat = 0.5 + 0.5 * Math.sin(this.t * (1.6 + this.rand(i + 950)) + i * 2.4);
            this.glow(Math.cos(turn) * r, py, Math.sin(turn) * r, size * (0.6 + 0.7 * beat), ramp(this.rand(i + 1000), rgb), a * (0.25 + 0.75 * beat));
        }
    }

    /**
     * A ribbon through {@code p} (x, y, z of each point) that faces the eye: {@code wide} half across, soft along both sides, its width and
     * its light by {@code how} at each point (0 to 1), {@code from} its first colour and {@code to} its last.
     */
    void ribbon(double[] p, double[] how, double wide, int from, int to, double a) {
        int n = p.length / 3;
        double[] side = new double[n * 3];
        for (int i = 0; i < n; i++) {
            int b = Math.max(0, i - 1) * 3;
            int c = Math.min(n - 1, i + 1) * 3;
            double vx = p[c] - p[b];
            double vy = p[c + 1] - p[b + 1];
            double vz = p[c + 2] - p[b + 2];
            double dx = this.x + p[i * 3] * this.s;
            double dy = this.y + p[i * 3 + 1] * this.s;
            double dz = this.z + p[i * 3 + 2] * this.s;
            double rx = vy * dz - vz * dy;
            double ry = vz * dx - vx * dz;
            double rz = vx * dy - vy * dx;
            double l = Math.max(1.0E-9, Math.sqrt(rx * rx + ry * ry + rz * rz));
            side[i * 3] = rx / l;
            side[i * 3 + 1] = ry / l;
            side[i * 3 + 2] = rz / l;
        }
        for (int i = 0; i + 1 < n; i++) {
            int j = i + 1;
            int rgb0 = FireMesh.mix(from, to, (double) i / (n - 1));
            int rgb1 = FireMesh.mix(from, to, (double) j / (n - 1));
            int c0 = this.argb(a * how[i], rgb0);
            int c1 = this.argb(a * how[j], rgb1);
            int e0 = this.argb(0.0, rgb0);
            int e1 = this.argb(0.0, rgb1);
            double w0 = wide * (0.35 + 0.65 * how[i]);
            double w1 = wide * (0.35 + 0.65 * how[j]);
            for (int k = -1; k <= 1; k += 2) {
                this.quad(p[i * 3], p[i * 3 + 1], p[i * 3 + 2], c0, p[j * 3], p[j * 3 + 1], p[j * 3 + 2], c1, p[j * 3] + k * side[j * 3] * w1, p[j * 3 + 1] + k * side[j * 3 + 1] * w1,
                    p[j * 3 + 2] + k * side[j * 3 + 2] * w1, e1, p[i * 3] + k * side[i * 3] * w0, p[i * 3 + 1] + k * side[i * 3 + 1] * w0, p[i * 3 + 2] + k * side[i * 3 + 2] * w0, e0);
            }
        }
    }
}
