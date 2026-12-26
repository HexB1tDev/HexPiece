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
package com.hexhaki.piece.noro;

import static com.hexhaki.piece.noro.PhotonMatter.GOLDEN;
import static com.hexhaki.piece.noro.PhotonMatter.TURN;
import static com.hexhaki.piece.noro.PhotonMatter.billow;
import static com.hexhaki.piece.noro.PhotonMatter.bubble;
import static com.hexhaki.piece.noro.PhotonMatter.clamp;
import static com.hexhaki.piece.noro.PhotonMatter.count;
import static com.hexhaki.piece.noro.PhotonMatter.ease;
import static com.hexhaki.piece.noro.PhotonMatter.flare;
import static com.hexhaki.piece.noro.PhotonMatter.front;
import static com.hexhaki.piece.noro.PhotonMatter.hang;
import static com.hexhaki.piece.noro.PhotonMatter.light;
import static com.hexhaki.piece.noro.PhotonMatter.mote;
import static com.hexhaki.piece.noro.PhotonMatter.rnd;
import static com.hexhaki.piece.noro.PhotonMatter.smooth;
import static com.hexhaki.piece.noro.PhotonMatter.streak;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The Noro Noro no Mi's moves in photons (noro/PhotonMatter is what they are made of). Every place is relative to the eye; ages and times
 * are in ticks, sizes in blocks. What the photons do to time is seen in all of it: whatever is thrown out flies off at full speed and
 * then hangs in the air.
 */
public final class PhotonArt {
    private PhotonArt() {
    }

    private static final double[] AX = new double[6];

    /** Something thrown out from (x, y, z) every way ({@code flat} squeezes it toward the ground's plane), hanging where it stops. */
    private static void sparks(FireMesh.Sink sink, double x, double y, double z, int most, double reach, double flat, double age, double life, double size, int seed) {
        double u = age / life;
        if (u >= 1.0) {
            return;
        }
        int n = count(most, most / 3);
        double fade = 1.0 - smooth((u - 0.62) / 0.38);
        for (int i = 0; i < n; i++) {
            double b = Math.asin(2.0 * (i + 0.5) / n - 1.0);
            double a = i * GOLDEN + seed;
            double cb = Math.cos(b);
            double dx = Math.cos(a) * cb;
            double dy = Math.sin(b) * flat;
            double dz = Math.sin(a) * cb;
            double far = reach * (0.35 + 0.65 * rnd(seed, i));
            double now = far * hang(u);
            double was = far * hang(Math.max(0.0, u - 1.6 / life));
            double hx = x + dx * now;
            double hy = y + dy * now;
            double hz = z + dz * now;
            if (now - was > size * 0.8) {
                streak(sink, x + dx * was, y + dy * was, z + dz * was, hx, hy, hz, size * 0.55, 6.0, fade);
            }
            double twinkle = 0.75 + 0.25 * Math.sin(age * 0.5 + i * 2.1);
            mote(sink, hx, hy, hz, size * (0.8 + 0.9 * rnd(seed, 200 + i)), i % 3 == 0 ? 7.0 : 5.0, fade * twinkle);
        }
    }

    // ------------------------------------------------------------------------------------------------------ Noroma Photon: the tap

    /**
     * A burst of photons at (x, y, z) flying along the unit way (ux, uy, uz), {@code flown} blocks from the hands: a dark violet heart in a
     * skin of light, wavefronts swelling out behind it, no further back than it has come.
     */
    public static void shot(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double flown, double age, int seed) {
        double grown = clamp(0.35 + age * 0.3);
        flare(sink, x, y, z, 0.95 * grown, 4.4, 0.7);
        billow(sink, x, y, z, 0.27 * grown, 0.4, 0.0, 1.6, 0.0, age * 3.0, seed);
        bubble(sink, x, y, z, 0.42 * grown, 0.12, 0.95, -1.0, 0.0, age * 4.0, seed);
        double slide = age * 0.55 % 1.0;
        for (int k = 0; k < 6; k++) {
            double t = k + slide;
            double back = 0.1 + t * 0.6;
            if (back > flown) {
                break;
            }
            front(sink, x - ux * back, y - uy * back, z - uz * back, ux, uy, uz, (0.4 + t * 0.17) * grown, 0.46, 1.0, (1.0 - t / 6.0) * clamp(t * 2.0), age * 2.0, seed + k);
        }
        FireMesh.basis(ux, uy, uz, AX);
        double tail = Math.min(flown, 4.2);
        for (int k = 0; k < 5; k++) {
            double a = k * GOLDEN + seed;
            double r = 0.12 + 0.3 * rnd(seed, k);
            double ox = (AX[0] * Math.cos(a) + AX[3] * Math.sin(a)) * r;
            double oy = (AX[1] * Math.cos(a) + AX[4] * Math.sin(a)) * r;
            double oz = (AX[2] * Math.cos(a) + AX[5] * Math.sin(a)) * r;
            double from = tail * (0.55 + 0.45 * rnd(seed, 20 + k));
            streak(sink, x + ox - ux * from, y + oy - uy * from, z + oz - uz * from, x + ox * 0.5 - ux * 0.2, y + oy * 0.5 - uy * 0.2, z + oz * 0.5 - uz * 0.2, 0.13, 5.4, 0.9);
        }
    }

    /** How long a burst's end shows. */
    public static final double POP_LIFE = 18.0;

    /** A burst ending at (x, y, z): a flash, two wavefronts, sparks that fly off and stop in the air ({@code caught}: larger). */
    public static void pop(FireMesh.Sink sink, double x, double y, double z, double age, boolean caught, int seed) {
        if (age < 0.0 || age >= POP_LIFE) {
            return;
        }
        double size = caught ? 1.0 : 0.62;
        double flash = 1.0 - smooth(age / 4.0);
        flare(sink, x, y, z, size * (0.8 + 0.5 * ease(age / 3.0)), 6.5, flash);
        double open = ease(age / 9.0);
        double fade = 1.0 - smooth(age / 9.0);
        front(sink, x, y, z, 0.35, 0.92, 0.17, 0.2 + 1.35 * size * open, 0.42 * size, 0.4, fade, age, seed);
        front(sink, x, y, z, -0.62, 0.55, 0.56, 0.2 + 1.0 * size * open, 0.34 * size, 0.4, 0.8 * fade, age, seed + 3);
        if (caught) {
            bubble(sink, x, y, z, 0.35 + 1.05 * open, 0.05, 0.7 * fade, -1.0, clamp(age / 9.0), age * 3.0, seed);
        }
        sparks(sink, x, y, z, caught ? 18 : 9, 1.7 * size, 1.0, age, POP_LIFE, 0.2 * size, seed);
    }

    // ------------------------------------------------------------------------------------------------------ Noroma Photon: the beam

    /** How far apart the beam's wavefronts are, and how fast they run along it (blocks a tick). */
    private static final double BEAM_STEP = 1.25;
    private static final double BEAM_FLOW = 0.62;

    /**
     * The steady beam from (ax, ay, az) to (bx, by, bz): a core of white light in a violet sheath, wavefronts running along it and swelling
     * as they go, photons racing beside it. {@code start} is how far the light has already come along the way (off a mirror: not 0, and
     * then there are no hands to open it), {@code own} the user's own view: what is right before the eye is thinner.
     */
    public static void beam(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double start, boolean own, double age, int seed) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 0.05) {
            return;
        }
        double ux = dx / length;
        double uy = dy / length;
        double uz = dz / length;
        double reach = Math.min(length, Math.max(0.0, age * 6.0 - start) + 0.4);
        double grow = clamp(age / 3.0);
        FireMesh.basis(ux, uy, uz, AX);
        sheath(sink, ax, ay, az, ux, uy, uz, reach, start, 0.11, 7.4, 0.95 * grow, own, age, seed);
        sheath(sink, ax, ay, az, ux, uy, uz, reach, start, 0.27, 3.4, 0.5 * grow, own, age, seed + 9);
        double slide = age * BEAM_FLOW % BEAM_STEP;
        for (double s = BEAM_STEP * Math.ceil((start - slide) / BEAM_STEP) + slide - start; s < reach; s += BEAM_STEP) {
            if (s < 0.05) {
                continue;
            }
            double way = start + s;
            double px = ax + ux * s;
            double py = ay + uy * s;
            double pz = az + uz * s;
            double near = own ? 0.3 + 0.7 * smooth((way - 1.5) / 6.0) : 1.0;
            double end = clamp((reach - s) / 0.8 + 0.25);
            double beat = 0.5 + 0.5 * Math.sin(way * 1.7 - age * 0.5 + seed);
            front(sink, px, py, pz, ux, uy, uz, 0.3 + 0.024 * Math.min(way, 24.0) + 0.09 * beat, 0.34 + 0.012 * Math.min(way, 24.0), 1.0, grow * near * end * (0.72 + 0.28 * beat), age * 2.0,
                seed + (int) (way * 3.0));
        }
        int racing = count((int) (reach * 0.8) + 3, 3);
        for (int i = 0; i < racing; i++) {
            double s = (rnd(seed, i) * reach + age * (1.3 + rnd(seed, 60 + i))) % reach;
            double a = i * GOLDEN + age * 0.02;
            double r = 0.2 + 0.36 * rnd(seed, 120 + i);
            double ox = (AX[0] * Math.cos(a) + AX[3] * Math.sin(a)) * r;
            double oy = (AX[1] * Math.cos(a) + AX[4] * Math.sin(a)) * r;
            double oz = (AX[2] * Math.cos(a) + AX[5] * Math.sin(a)) * r;
            double long_ = Math.min(s, 1.1);
            if (own && start + s < 2.5) {
                continue;
            }
            streak(sink, ax + ox + ux * (s - long_), ay + oy + uy * (s - long_), az + oz + uz * (s - long_), ax + ox + ux * s, ay + oy + uy * s, az + oz + uz * s, 0.07, 6.0, 0.9 * grow);
        }
        if (start < 0.01) {
            palms(sink, ax, ay, az, ux, uy, uz, own ? 0.3 : 1.0, own ? 0.7 * grow : grow, age, seed);
        }
        if (reach > length - 0.01) {
            splash(sink, bx - ux * 0.05, by - uy * 0.05, bz - uz * 0.05, -ux, -uy, -uz, age, seed);
        }
    }

    /** The light between the hands that a beam or a wave leaves. */
    private static void palms(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double alpha, double age, int seed) {
        double beat = 0.9 + 0.1 * Math.sin(age * 1.3);
        flare(sink, x, y, z, 0.75 * size * beat, 5.6, 0.85 * alpha);
        front(sink, x, y, z, ux, uy, uz, 0.34 * size * beat, 0.3 * size, 1.0, alpha, age * 2.0, seed);
        double in = age * 0.12 % 1.0;
        front(sink, x + ux * 0.1, y + uy * 0.1, z + uz * 0.1, ux, uy, uz, size * (0.62 - 0.3 * in), 0.2 * size, -0.6, alpha * smooth(in * 3.0) * (1.0 - in), age, seed + 2);
    }

    /** Where the beam lands: light spreading over what it hits, facing back the way it came. */
    private static void splash(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double age, int seed) {
        flare(sink, x + nx * 0.12, y + ny * 0.12, z + nz * 0.12, 0.85 + 0.1 * Math.sin(age * 1.7), 6.0, 0.9);
        for (int k = 0; k < 3; k++) {
            double t = (age * 0.09 + k / 3.0) % 1.0;
            front(sink, x + nx * 0.06, y + ny * 0.06, z + nz * 0.06, nx, ny, nz, 0.15 + 1.15 * Math.sqrt(t), 0.3, 0.35, (1.0 - t) * smooth(t * 6.0), age, seed + k);
        }
        FireMesh.basis(nx, ny, nz, AX);
        int n = count(12, 5);
        for (int i = 0; i < n; i++) {
            double t = (age * 0.05 + rnd(seed, 300 + i)) % 1.0;
            int turn = (int) (age * 0.05 + rnd(seed, 300 + i));
            double a = TURN * rnd(seed + turn * 7, 340 + i);
            double up = 0.25 + 0.9 * rnd(seed + turn * 7, 380 + i);
            double r = 1.5 * hang(t) * (0.5 + 0.5 * rnd(seed + turn, 420 + i));
            mote(sink, x + (AX[0] * Math.cos(a) + AX[3] * Math.sin(a) + nx * up) * r, y + (AX[1] * Math.cos(a) + AX[4] * Math.sin(a) + ny * up) * r,
                z + (AX[2] * Math.cos(a) + AX[5] * Math.sin(a) + nz * up) * r, 0.18, 6.0, 1.0 - smooth((t - 0.5) / 0.5));
        }
    }

    private static final double[] SA = new double[3 * 9];
    private static final double[] SB = new double[3 * 9];
    private static final int[] TA = new int[9];
    private static final int[] TB = new int[9];

    /** A tube of light along the frame {@link #AX}, brighter and dimmer in pulses that run along it, its outline softer than its middle. */
    private static void sheath(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double length, double start, double radius, double tone, double alpha,
        boolean own, double age, int seed) {
        double middle = Math.max(1.0, Math.sqrt(x * x + y * y + z * z));
        int sides = 8;
        int steps = Math.max(2, Math.min(count(26, 10), (int) Math.ceil(length / (middle > 30.0 ? 2.4 : 1.1))));
        for (int j = 0; j <= steps; j++) {
            double s = length * j / steps;
            double way = start + s;
            double pulse = 0.5 + 0.5 * Math.sin(way * 2.1 - age * 1.5 + seed);
            double r = radius * (0.8 + 0.3 * pulse) * (start < 0.01 ? 0.45 + 0.55 * smooth(s / 1.2) : 1.0);
            double solid = alpha * (own ? 0.5 + 0.5 * smooth((way - 0.8) / 4.0) : 1.0) * (j == steps ? 0.4 : 1.0);
            for (int i = 0; i <= sides; i++) {
                double a = TURN * i / sides;
                double nx = AX[0] * Math.cos(a) + AX[3] * Math.sin(a);
                double ny = AX[1] * Math.cos(a) + AX[4] * Math.sin(a);
                double nz = AX[2] * Math.cos(a) + AX[5] * Math.sin(a);
                double px = x + ux * s + nx * r;
                double py = y + uy * s + ny * r;
                double pz = z + uz * s + nz * r;
                double facing = -(nx * px + ny * py + nz * pz) / Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
                SB[i * 3] = px;
                SB[i * 3 + 1] = py;
                SB[i * 3 + 2] = pz;
                TB[i] = light(tone + 0.9 * pulse + 0.6 * facing, solid * smooth((facing + 0.1) / 0.9) * (0.7 + 0.3 * pulse));
            }
            if (j > 0) {
                for (int i = 0; i < sides; i++) {
                    if ((TA[i] | TA[i + 1] | TB[i] | TB[i + 1]) >>> 24 < 3) {
                        continue;
                    }
                    int p = i * 3;
                    FireMesh.quad(sink, SA[p], SA[p + 1], SA[p + 2], TA[i], SB[p], SB[p + 1], SB[p + 2], TB[i], SB[p + 3], SB[p + 4], SB[p + 5], TB[i + 1], SA[p + 3], SA[p + 4], SA[p + 5],
                        TA[i + 1]);
                }
            }
            System.arraycopy(SB, 0, SA, 0, SB.length);
            System.arraycopy(TB, 0, TA, 0, TB.length);
        }
    }

    // ------------------------------------------------------------------------------------------------------ Noroma Spread

    /** How far apart the great waves of Noroma Spread are, and how fast they run (blocks a tick). */
    private static final double WAVE_STEP = 3.1;
    private static final double WAVE_FLOW = 0.55;

    /**
     * Noroma Spread, held: waves of photons pouring from the hands at (x, y, z) along the unit way (ux, uy, uz), {@code range} long and
     * {@code degrees} to each side. Each wave is part of a ball round the hands and carries three wavefronts, one inside the other, that
     * widen with it; rays of light and photons run out between them. {@code alpha} of it is left when it is let go.
     */
    public static void spread(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double range, double degrees, double alpha, boolean own, double age,
        int seed) {
        double grow = clamp(age / 4.0) * alpha;
        if (grow < 0.02) {
            return;
        }
        double wide = Math.toRadians(degrees);
        double reach = range * clamp(0.1 + age / 9.0);
        double slide = age * WAVE_FLOW % WAVE_STEP;
        for (double s = slide; s < reach; s += WAVE_STEP) {
            if (s < 0.35) {
                continue;
            }
            double solid = grow * clamp((range - s) / 5.0) * clamp(s / 1.4) * (own ? 0.35 + 0.65 * smooth((s - 1.0) / 6.0) : 1.0);
            int born = (int) Math.floor((age * WAVE_FLOW - s) / WAVE_STEP + 0.5);
            for (int k = 0; k < 3; k++) {
                double a = wide * (0.96 - 0.33 * k);
                double ahead = s * Math.cos(a);
                front(sink, x + ux * ahead, y + uy * ahead, z + uz * ahead, ux, uy, uz, s * Math.sin(a), 0.44 + 0.07 * s, 0.9, solid * (1.0 - 0.16 * k), age * 1.4, seed + born * 5 + k);
            }
        }
        FireMesh.basis(ux, uy, uz, AX);
        int rays = count(20, 8);
        for (int i = 0; i < rays; i++) {
            double t = (age * 0.075 + rnd(seed, i)) % 1.0;
            int turn = (int) (age * 0.075 + rnd(seed, i));
            double a = TURN * rnd(seed + turn, 40 + i);
            double off = wide * Math.sqrt(rnd(seed + turn, 80 + i)) * 0.95;
            double c = Math.cos(off);
            double sn = Math.sin(off);
            double dx = ux * c + (AX[0] * Math.cos(a) + AX[3] * Math.sin(a)) * sn;
            double dy = uy * c + (AX[1] * Math.cos(a) + AX[4] * Math.sin(a)) * sn;
            double dz = uz * c + (AX[2] * Math.cos(a) + AX[5] * Math.sin(a)) * sn;
            // each photon shoots out, slows down and hangs where it stops
            double far = reach * (0.35 + 0.6 * rnd(seed + turn, 120 + i));
            double now = far * hang(t);
            double was = far * hang(Math.max(0.0, t - 0.07));
            double fade = grow * (1.0 - smooth((t - 0.7) / 0.3));
            if (now - was > 0.25) {
                streak(sink, x + dx * was, y + dy * was, z + dz * was, x + dx * now, y + dy * now, z + dz * now, 0.12, 5.6, fade);
            }
            mote(sink, x + dx * now, y + dy * now, z + dz * now, 0.3, 6.2, fade);
        }
        palms(sink, x, y, z, ux, uy, uz, own ? 0.32 : 1.15, own ? 0.7 * grow : grow, age, seed);
    }

    // ------------------------------------------------------------------------------------------------------ a slowed body

    /**
     * A slowed body standing at (x, y, z), {@code wide} across and {@code tall}: a dial of light at its feet whose lit part is the time it has
     * left ({@code left}, 1 to 0), and photons hanging still in the air about it.
     */
    public static void slowed(FireMesh.Sink sink, double x, double y, double z, double wide, double tall, double left, double age, int seed) {
        double el = Math.sqrt(x * x + y * y + z * z);
        double solid = clamp(age / 5.0) * clamp(left * 25.0);
        if (solid < 0.03 || el > 70.0) {
            return;
        }
        double r = wide * 0.75 + 0.38;
        double low = y + 0.09;
        front(sink, x, low, z, 0, 1, 0, r, 0.2, 0.25, 0.9 * solid, 0.0, Math.max(0.02, left), age, seed);
        if (el < 34.0) {
            front(sink, x, low, z, 0, 1, 0, r, 0.1, 0.25, 0.28 * solid, Math.max(0.02, left), 1.0, age, seed);
            // the hand of the dial, at the end of what is left
            double a = left * TURN;
            FireMesh.basis(0, 1, 0, AX);
            double dx = AX[0] * Math.cos(a) + AX[3] * Math.sin(a);
            double dz = AX[2] * Math.cos(a) + AX[5] * Math.sin(a);
            mote(sink, x + dx * r, low + 0.05, z + dz * r, 0.34, 7.5, solid);
        }
        if (el < 26.0) {
            int n = count(9, 3);
            for (int i = 0; i < n; i++) {
                double a = i * GOLDEN + seed;
                double out = wide * 0.5 + 0.22 + 0.3 * rnd(seed, i);
                double up = tall * (0.12 + 0.86 * (i + 0.5) / n) + 0.03 * Math.sin(age * 0.05 + i * 1.7);
                mote(sink, x + Math.cos(a) * out, y + up, z + Math.sin(a) * out, 0.11 + 0.09 * rnd(seed, 40 + i), i % 3 == 0 ? 7.0 : 5.0, solid * (0.55 + 0.45 * Math.sin(age * 0.11 + i * 2.3)));
            }
        }
    }

    /** As many held blows are drawn on a body, however many there are. */
    public static final int PRINTS = 12;

    /** Where on a body the held blow {@code i} hangs: from its middle toward (wx, wz), the side it was struck on; into {@code out}. */
    static void print(double wx, double wz, int i, double wide, double tall, double[] out) {
        double turned = Math.atan2(wz, wx) + 1.05 * Math.sin(i * 2.3);
        double r = wide * 0.5 + 0.08;
        out[0] = Math.cos(turned) * r;
        out[1] = tall * (0.52 + 0.21 * Math.sin(i * 1.9 + 0.6));
        out[2] = Math.sin(turned) * r;
    }

    private static final double[] AT = new double[3];

    /**
     * A blow held back on a slowed body standing at (x, y, z): dented light where it landed, struck from the side (wx, wz), waiting. The
     * body's {@code held} blows beat faster the more there are.
     */
    public static void held(FireMesh.Sink sink, double x, double y, double z, double wx, double wz, int i, int held, double wide, double tall, double age, double time) {
        double el = Math.sqrt(x * x + y * y + z * z);
        if (el > 48.0) {
            return;
        }
        print(wx, wz, i, wide, tall, AT);
        double l = Math.max(1.0E-4, Math.sqrt(AT[0] * AT[0] + AT[2] * AT[2]));
        double nx = AT[0] / l;
        double nz = AT[2] / l;
        double px = x + AT[0];
        double py = y + AT[1];
        double pz = z + AT[2];
        double rate = 0.12 + 0.03 * Math.min(held, 12);
        double beat = 0.5 + 0.5 * Math.sin(time * rate * 3.0 + i);
        double struck = 1.0 - smooth(age / 6.0);
        if (struck < 0.05 && nx * px + nz * pz > 0.25 * Math.sqrt(px * px + pz * pz)) {
            return; // (behind the body)
        }
        double size = 0.8 + 0.04 * Math.min(held, 12);
        front(sink, px, py, pz, nx, 0.0, nz, size * (0.075 + 0.012 * beat + 0.2 * struck), 0.065, -0.6, 0.95, time, i);
        if (el < 9.0 || struck > 0.05) {
            front(sink, px + nx * 0.03, py, pz + nz * 0.03, nx, 0.0, nz, size * (0.15 + 0.02 * beat + 0.34 * struck), 0.05, -0.5, 0.7, time, i + 4);
        }
        flare(sink, px + nx * 0.05, py, pz + nz * 0.05, size * (0.1 + 0.05 * beat + 0.3 * struck), 6.6, 0.8 + 0.2 * struck);
        if (age < 12.0) {
            sparks(sink, px, py, pz, 6, 0.6, 1.0, age, 12.0, 0.1, i * 31 + 5);
        }
    }

    /** A slowed shot at (x, y, z), its way (ux, uy, uz): a small bubble of slow time round it, light piled up before it. */
    public static void slowShot(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double age, int seed) {
        double grown = ease(age / 5.0);
        bubble(sink, x, y, z, 0.42 * grown, 0.06, 0.6, -1.0, 0.0, age, seed);
        for (int k = 0; k < 2; k++) {
            double t = (age * 0.035 + k * 0.5) % 1.0;
            front(sink, x + ux * (0.1 + 0.4 * t), y + uy * (0.1 + 0.4 * t), z + uz * (0.1 + 0.4 * t), ux, uy, uz, 0.14 + 0.24 * t, 0.12, 0.8, (1.0 - t) * smooth(t * 5.0), age, seed + k);
        }
    }

    // ------------------------------------------------------------------------------------------------------ every held blow at once

    /** How far a release of {@code size} (0 to 1) reaches, and how long it shows. */
    public static double releaseReach(double size) {
        return 1.5 + 3.0 * size;
    }

    public static double releaseLife(double size) {
        return 20.0 + 12.0 * size;
    }

    /**
     * Every held blow landing at once at (x, y, z), {@code size} 0 to 1: the light is drawn in, goes off white, rolls out in pink clouds that
     * darken to violet, throws wavefronts and a bubble of shock, and leaves its sparks hanging in the air.
     */
    public static void release(FireMesh.Sink sink, double x, double y, double z, double size, double age, int seed) {
        double life = releaseLife(size);
        if (age < 0.0 || age >= life) {
            return;
        }
        double reach = releaseReach(size);
        double gather = 2.0;
        if (age < gather) {
            double in = age / gather;
            front(sink, x, y, z, 0.2, 0.97, 0.13, reach * (0.55 - 0.5 * in) + 0.05, 0.3, -0.8, smooth(in * 3.0), age, seed);
            front(sink, x, y, z, 0.8, 0.4, -0.45, reach * (0.42 - 0.38 * in) + 0.05, 0.25, -0.8, smooth(in * 3.0), age, seed + 1);
            flare(sink, x, y, z, 0.3 + 0.5 * in, 7.0, in);
            return;
        }
        double t = age - gather;
        double rest = life - gather;
        flare(sink, x, y, z, reach * (0.75 + 0.55 * ease(t / 2.0)), 7.2, 1.0 - smooth(t / 4.5));
        // the clouds: they swell at once, roll up a little and go dark from the outside in
        int clouds = count(6 + (int) (5 * size), 4);
        double swell = 0.35 + 0.65 * ease(t / 7.0);
        double torn = clamp((t - rest * 0.16) / (rest * 0.5));
        for (int i = 0; i < clouds; i++) {
            double b = Math.asin(1.5 * (i + 0.5) / clouds - 0.6);
            double a = i * GOLDEN + seed * 0.7;
            double far = reach * 0.42 * swell * (0.6 + 0.5 * rnd(seed, i));
            billow(sink, x + Math.cos(a) * Math.cos(b) * far, y + Math.sin(b) * far + 0.03 * t * reach * 0.3, z + Math.sin(a) * Math.cos(b) * far, reach * (0.27 + 0.13 * rnd(seed, 20 + i)) * swell,
                2.6 + 1.4 * rnd(seed, 80 + i), clamp(1.0 - t / (6.0 + 6.0 * rnd(seed, 40 + i))), 0.95, clamp(torn + 0.2 * rnd(seed, 60 + i) * torn), t * 1.4, seed + i * 7);
        }
        // spikes of light through them
        int spikes = count(10 + (int) (10 * size), 7);
        double gone = 1.0 - smooth((t - 1.0) / 7.0);
        for (int i = 0; i < spikes && gone > 0.03; i++) {
            double b = Math.asin(1.8 * (i + 0.5) / spikes - 0.8);
            double a = i * GOLDEN + seed + 0.4;
            double far = reach * (0.8 + 0.75 * rnd(seed, 100 + i)) * hang(clamp(t / 9.0));
            double from = far * (0.25 + 0.5 * clamp(t / 7.0));
            double dx = Math.cos(a) * Math.cos(b);
            double dy = Math.sin(b);
            double dz = Math.sin(a) * Math.cos(b);
            streak(sink, x + dx * from, y + dy * from, z + dz * from, x + dx * far, y + dy * far, z + dz * far, reach * (0.07 + 0.05 * rnd(seed, 130 + i)), 6.4, gone);
        }
        double wide = ease(t / 11.0);
        double fade = 1.0 - smooth(t / 11.0);
        front(sink, x, y, z, 0.12, 0.98, -0.15, reach * (0.3 + 1.15 * wide), 0.35 + 0.35 * reach * 0.4, 0.4, fade, t, seed + 2);
        front(sink, x, y, z, 0.74, 0.55, 0.39, reach * (0.25 + 0.9 * wide), 0.3 + 0.25 * reach * 0.4, 0.4, 0.85 * fade, t, seed + 3);
        front(sink, x, y, z, -0.6, 0.5, 0.62, reach * (0.2 + 0.72 * wide), 0.3 + 0.2 * reach * 0.4, 0.4, 0.75 * fade, t, seed + 4);
        double shock = 1.0 - smooth(t / 7.0);
        bubble(sink, x, y, z, reach * (0.35 + 1.05 * ease(t / 7.0)), 0.02, 0.6 * shock, -1.0, 0.0, t * 2.0, seed);
        sparks(sink, x, y, z, 26 + (int) (22 * size), reach * 1.45, 1.0, t, rest, 0.2 + 0.1 * size, seed + 9);
    }

    // ------------------------------------------------------------------------------------------------------ Noroma Mirror

    /** A place on the mirror's face, {@code r} across, {@code u} up and {@code n} out of it, into {@link #P} at {@code i}. */
    private static final double[] P = new double[8 * 3];

    private static void on(int i, double x, double y, double z, NoroMirror g, double r, double u, double n) {
        P[i * 3] = x + g.rx * r + g.ux * u + g.nx * n;
        P[i * 3 + 1] = y + g.ry * r + g.uy * u + g.ny * n;
        P[i * 3 + 2] = z + g.rz * r + g.uz * u + g.nz * n;
    }

    private static void face(FireMesh.Sink sink, int a, int ca, int b, int cb, int c, int cc, int d, int cd) {
        FireMesh.quad(sink, P[a * 3], P[a * 3 + 1], P[a * 3 + 2], ca, P[b * 3], P[b * 3 + 1], P[b * 3 + 2], cb, P[c * 3], P[c * 3 + 1], P[c * 3 + 2], cc, P[d * 3], P[d * 3 + 1], P[d * 3 + 2],
            cd);
    }

    /** Half the thickness of the mirror's frame, and how wide its bars are. */
    private static final double DEEP = 0.085;
    private static final double BAR = 0.13;
    /** How far the glass reaches past what the mirror catches, under its frame. */
    private static final double HALF = NoroMirror.HALF;

    /**
     * The Noroma Mirror about (x, y, z): glass of light with streaks sliding over it, in a cut frame with a crystal at every corner. It opens
     * from a slit in its first ticks. {@code sent}: how long it has been flying off (under 0: it stands), light streaming off its edges.
     */
    public static void mirror(FireMesh.Sink sink, double x, double y, double z, NoroMirror g, double age, double life, double sent, int seed) {
        double open = ease(age / 5.0);
        double fade = clamp((life - age) / 8.0);
        if (fade <= 0.0) {
            return;
        }
        double hr = HALF * ease(age / 6.0);
        double hu = HALF * smooth((age - 1.5) / 4.5) + 0.03;
        double side = g.nx * x + g.ny * y + g.nz * z > 0.0 ? -1.0 : 1.0; // the face turned to the eye
        int cells = count(10, 5);
        double glint = age * 0.05;
        for (int i = 0; i < cells; i++) {
            for (int j = 0; j < cells; j++) {
                for (int k = 0; k < 4; k++) {
                    double r = 2.0 * (i + (k == 1 || k == 2 ? 1 : 0)) / cells - 1.0;
                    double u = 2.0 * (j + (k >= 2 ? 1 : 0)) / cells - 1.0;
                    on(k, x, y, z, g, r * hr, u * hu, 0.02 * side);
                    // (the shine runs along the cells' own diagonals, and so straight however few they are)
                    double across = r + u - glint;
                    double streak = Math.pow(0.5 + 0.5 * Math.sin(across * 2.7 + 0.8 * Math.sin(across * 1.3)), 6.0);
                    double edge = Math.max(Math.abs(r), Math.abs(u));
                    double shimmer = 0.5 + 0.5 * Math.sin(6.0 * (r * r + u * u) - age * 0.22);
                    double solid = (0.3 + 0.24 * edge * edge * edge + 0.45 * streak + 0.09 * shimmer) * fade * open;
                    CELL[k] = light(2.9 + 4.3 * streak + 1.3 * edge + 1.0 * shimmer, solid + (1.0 - open) * 0.7 * fade);
                }
                face(sink, 1, CELL[1], 2, CELL[2], 3, CELL[3], 0, CELL[0]);
            }
        }
        bar(sink, x, y, z, g, -hr, hu, hr, hu, fade, side, age);
        bar(sink, x, y, z, g, hr, -hu, -hr, -hu, fade, side, age + 7);
        bar(sink, x, y, z, g, hr, hu, hr, -hu, fade, side, age + 3);
        bar(sink, x, y, z, g, -hr, -hu, -hr, hu, fade, side, age + 11);
        for (int c = 0; c < 4; c++) {
            double cr = (c & 1) == 0 ? -hr : hr;
            double cu = (c & 2) == 0 ? -hu : hu;
            crystal(sink, x + g.rx * cr + g.ux * cu, y + g.ry * cr + g.uy * cu, z + g.rz * cr + g.uz * cu, g, Math.signum(cr), Math.signum(cu), 0.27 * open, fade);
        }
        if (age < 9.0) {
            front(sink, x, y, z, g.nx, g.ny, g.nz, 0.2 + 2.0 * ease(age / 9.0), 0.4, 0.4, 1.0 - smooth(age / 9.0), age, seed);
            flare(sink, x, y, z, 1.4, 6.5, 1.0 - smooth(age / 4.0));
        }
        if (sent >= 0.0) {
            // it flies away from its face (it looks at whoever made it): light streams off its edges behind it
            double back = Math.min(3.4, sent * 0.9);
            int n = count(20, 8);
            for (int i = 0; i < n; i++) {
                double e = (i + 0.5) / n * 4.0;
                int s = (int) e;
                double v = (e - s) * 2.0 - 1.0;
                double r = s == 0 ? v : s == 1 ? 1.0 : s == 2 ? -v : -1.0;
                double u = s == 0 ? 1.0 : s == 1 ? -v : s == 2 ? -1.0 : v;
                double far = back * (0.4 + 0.6 * ((rnd(seed, i) + sent * 0.13) % 1.0));
                on(0, x, y, z, g, r * hr, u * hu, 0.0);
                on(1, x, y, z, g, r * hr * 0.93, u * hu * 0.93, far);
                streak(sink, P[3], P[4], P[5], P[0], P[1], P[2], 0.13, 6.0, 0.85 * fade);
            }
            double beat = sent * 0.16 % 1.0;
            front(sink, x - g.nx * 0.2, y - g.ny * 0.2, z - g.nz * 0.2, -g.nx, -g.ny, -g.nz, HALF * (0.5 + 0.9 * beat), 0.42, 1.2, (1.0 - beat) * smooth(beat * 4.0) * fade, age, seed + 3);
        }
    }

    private static final int[] CELL = new int[4];

    /** A bar of the frame from (r0, u0) to (r1, u1) on the mirror's plane: a cut edge, bright on its ridge. */
    private static void bar(FireMesh.Sink sink, double x, double y, double z, NoroMirror g, double r0, double u0, double r1, double u1, double fade, double side, double age) {
        double dr = r1 - r0;
        double du = u1 - u0;
        double l = Math.max(1.0E-6, Math.sqrt(dr * dr + du * du));
        double or = -du / l * BAR; // (out of the glass: the bars run round it with the glass on their right)
        double ou = dr / l * BAR;
        int pieces = 3;
        for (int i = 0; i < pieces; i++) {
            double a = (double) i / pieces;
            double b = (i + 1.0) / pieces;
            for (int e = 0; e < 2; e++) {
                double t = e == 0 ? a : b;
                double r = r0 + dr * t;
                double u = u0 + du * t;
                on(e, x, y, z, g, r - or * 0.4, u - ou * 0.4, 0.02 * side);
                on(2 + e, x, y, z, g, r + or * 0.3, u + ou * 0.3, DEEP * side);
                on(4 + e, x, y, z, g, r + or, u + ou, 0.0);
                double run = 0.5 + 0.5 * Math.sin(t * 5.0 + age * 0.17);
                CELL[e] = light(6.6 + 1.2 * run, fade);
                CELL[2 + e] = light(2.6 + 1.6 * run, fade);
            }
            int ridge0 = light(7.8, fade);
            face(sink, 0, CELL[0], 1, CELL[1], 3, ridge0, 2, ridge0);
            face(sink, 2, CELL[0], 3, CELL[1], 5, CELL[3], 4, CELL[2]);
        }
    }

    /** The crystal at a corner of the frame at (x, y, z), its long point outward. */
    private static void crystal(FireMesh.Sink sink, double x, double y, double z, NoroMirror g, double sr, double su, double size, double fade) {
        double k = Math.sqrt(0.5);
        for (int side = -1; side <= 1; side += 2) {
            if (side * (g.nx * x + g.ny * y + g.nz * z) > 0.0) {
                continue;
            }
            on(0, x, y, z, g, sr * k * size * 1.35, su * k * size * 1.35, 0.0);
            on(1, x, y, z, g, sr * k * size * 0.55, -su * k * size * 0.55, 0.0);
            on(2, x, y, z, g, -sr * k * size * 0.8, -su * k * size * 0.8, 0.0);
            on(3, x, y, z, g, -sr * k * size * 0.55, su * k * size * 0.55, 0.0);
            on(4, x, y, z, g, 0.0, 0.0, side * size * 0.55);
            int peak = light(8.0, fade);
            int[] tone = {light(6.6, fade), light(4.6, fade), light(3.2, fade), light(5.4, fade)};
            for (int i = 0; i < 4; i++) {
                int j = (i + 1) % 4;
                face(sink, 4, peak, i, tone[i], j, tone[i], j, tone[i]);
            }
        }
    }

    /** How long a strike on the mirror shows. */
    public static final double STRIKE_LIFE = 14.0;

    /** Something thrown back off a mirror at (x, y, z), its face looking along (nx, ny, nz): rings running over the glass, sparks off it. */
    public static void strike(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double age, int seed) {
        if (age < 0.0 || age >= STRIKE_LIFE) {
            return;
        }
        flare(sink, x + nx * 0.1, y + ny * 0.1, z + nz * 0.1, 0.9, 7.2, 1.0 - smooth(age / 4.0));
        for (int k = 0; k < 3; k++) {
            double t = clamp((age - k * 1.8) / 9.0);
            if (t > 0.0) {
                front(sink, x + nx * 0.05, y + ny * 0.05, z + nz * 0.05, nx, ny, nz, 0.08 + 1.1 * ease(t), 0.26, 0.2, 1.0 - smooth(t), age, seed + k);
            }
        }
        FireMesh.basis(nx, ny, nz, AX);
        int n = count(12, 5);
        double u = age / STRIKE_LIFE;
        for (int i = 0; i < n; i++) {
            double a = i * GOLDEN + seed;
            double r = 1.4 * hang(u) * (0.4 + 0.6 * rnd(seed, i));
            double off = 0.9 * rnd(seed, 30 + i);
            mote(sink, x + (nx + (AX[0] * Math.cos(a) + AX[3] * Math.sin(a)) * off) * r, y + (ny + (AX[1] * Math.cos(a) + AX[4] * Math.sin(a)) * off) * r,
                z + (nz + (AX[2] * Math.cos(a) + AX[5] * Math.sin(a)) * off) * r, 0.2, 6.5, 1.0 - smooth((u - 0.5) / 0.5));
        }
    }

    /** How long a broken mirror shows. */
    public static final double SHATTER_LIFE = 26.0;

    /**
     * The mirror broken about (x, y, z), facing g's way: its glass comes apart in thin panes that fly on the way it went ({@code wall}:
     * back off what stopped it), stop in the air and go out, with a flash and wavefronts.
     */
    public static void shatter(FireMesh.Sink sink, double x, double y, double z, NoroMirror g, boolean wall, double age, int seed) {
        if (age < 0.0 || age >= SHATTER_LIFE) {
            return;
        }
        double u = age / SHATTER_LIFE;
        double fade = 1.0 - smooth((u - 0.45) / 0.55);
        flare(sink, x, y, z, 1.8 + ease(age / 3.0), 7.4, 1.0 - smooth(age / 5.0));
        double open = ease(age / 10.0);
        front(sink, x, y, z, -g.nx, -g.ny, -g.nz, 0.5 + 2.7 * open, 0.55, 0.6, 1.0 - smooth(age / 10.0), age, seed);
        bubble(sink, x, y, z, 0.6 + 2.6 * open, 0.02, 0.6 * (1.0 - smooth(age / 8.0)), -1.0, 0.0, age * 2.0, seed);
        int across = 4;
        double go = hang(u);
        for (int i = 0; i < across * across * 2; i++) {
            int cell = i / 2;
            double cr = ((cell % across + 0.5 + 0.3 * (rnd(seed, i) - 0.5)) / across * 2.0 - 1.0) * HALF;
            double cu = ((cell / across + 0.5 + 0.3 * (rnd(seed, 50 + i) - 0.5)) / across * 2.0 - 1.0) * HALF;
            double ahead = (wall ? 0.7 : -1.0) * (0.5 + 2.6 * rnd(seed, 100 + i)) * go;
            double wide = 1.0 + (0.5 + 0.7 * rnd(seed, 150 + i)) * go;
            on(0, x, y, z, g, cr * wide, cu * wide + 0.4 * go * (rnd(seed, 200 + i) - 0.4), ahead);
            double px = P[0];
            double py = P[1];
            double pz = P[2];
            double spin = rnd(seed, 250 + i) * 6.0 + 3.0 * go * (rnd(seed, 300 + i) - 0.5);
            double tilt = 2.4 * go * (rnd(seed, 350 + i) - 0.5);
            double size = 0.2 + 0.16 * rnd(seed, 400 + i);
            for (int k = 0; k < 3; k++) {
                double a = spin + k * 2.1 + 0.5 * rnd(seed, 450 + i * 3 + k);
                double q = size * (0.75 + 0.5 * rnd(seed, 500 + i * 3 + k));
                double r = Math.cos(a) * q;
                double v = Math.sin(a) * q;
                on(1 + k, px, py, pz, g, r * Math.cos(tilt), v, r * Math.sin(tilt));
            }
            double flash = 0.5 + 0.5 * Math.sin(spin * 2.0 + age * 0.3);
            int c0 = light(7.9, fade * 0.95);
            int c1 = light(4.4 + 2.5 * flash, fade * 0.55);
            face(sink, 1, c0, 2, c1, 3, light(5.4, fade * 0.7), 3, light(5.4, fade * 0.7));
        }
        sparks(sink, x, y, z, 24, 3.2, 1.0, age, SHATTER_LIFE, 0.24, seed + 3);
    }

    // ------------------------------------------------------------------------------------------------------ Slow Field

    /** How long the field takes to fall in on its middle when it is called back (ticks). */
    public static final double FOLD = 9.0;

    /**
     * The Slow Field round (x, y, z), {@code radius} wide: a bubble of slow time over the ground with photons hanging in it, wavefronts
     * climbing its inside slowly. {@code fold}: how long it has been falling in (under 0: it stands).
     */
    public static void field(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, double fold, int seed) {
        double rise = ease(age / 9.0);
        double fade = clamp((life - age) / 14.0);
        double in = fold < 0.0 ? 0.0 : smooth(fold / FOLD);
        if (fade <= 0.0 || in >= 1.0) {
            return;
        }
        double r = radius * (0.12 + 0.88 * rise) * (1.0 - 0.93 * in);
        double solid = fade * (1.0 + 1.2 * in);
        bubble(sink, x, y, z, r, 0.05 * solid, 0.62 * Math.min(1.4, solid), -0.12, 0.0, age, seed);
        if (age < 12.0) {
            front(sink, x, y + 0.12, z, 0, 1, 0, r * (1.0 + 0.14 * ease(age / 12.0)), 0.9, 0.5, 1.0 - smooth(age / 12.0), age, seed);
            flare(sink, x, y + 0.6, z, 2.6, 6.4, 1.0 - smooth(age / 5.0));
        }
        front(sink, x, y + 0.1, z, 0, 1, 0, r, 0.42, 0.4, 0.8 * solid, age * 0.6, seed + 1);
        for (int k = 0; k < 3; k++) {
            double f = (age * 0.006 + k / 3.0) % 1.0;
            double h = f * 0.96;
            front(sink, x, y + h * r, z, 0, 1, 0, 0.985 * r * Math.sqrt(1.0 - h * h), 0.3, 0.5, 0.55 * solid * smooth(f * 6.0) * (1.0 - f * f) * rise, age * 0.5, seed + 2 + k);
        }
        int n = count(46, 16);
        for (int i = 0; i < n; i++) {
            double a = i * GOLDEN;
            double q = Math.sqrt(rnd(seed, i)) * 0.93;
            double top = Math.sqrt(1.0 - q * q);
            double h = 0.06 + 0.86 * top * rnd(seed, 60 + i);
            double drift = 0.05 * Math.sin(age * 0.03 + i);
            double twinkle = 0.5 + 0.5 * Math.sin(age * 0.09 + i * 2.7);
            double ox = Math.cos(a) * q * r;
            double oz = Math.sin(a) * q * r;
            if (in > 0.0) {
                double k = 1.0 + 0.5 * (1.0 - in);
                streak(sink, x + ox * k, y + h * r * k, z + oz * k, x + ox, y + h * r, z + oz, 0.12, 6.0, solid);
            }
            mote(sink, x + ox, y + h * r + drift, z + oz, 0.16 + 0.14 * rnd(seed, 120 + i), i % 4 == 0 ? 7.2 : 5.2, solid * rise * (0.45 + 0.55 * twinkle));
        }
    }

    // ------------------------------------------------------------------------------------------------------ Time's Up

    /** How fast the snap's shell of light goes out (blocks a tick), how far, and how long the dial over the hand shows. */
    public static final double SNAP_SPEED = 2.4;
    public static final double SNAP_REACH = 36.0;
    public static final double SNAP_LIFE = 18.0;

    /**
     * Time's Up at the snapping fingers (x, y, z), facing (fx, fz): a dial of light whose hands race round to twelve and burst, and a shell of
     * light going out to everyone it calls. {@code own}: the user's own view, where the dial stands smaller.
     */
    public static void snap(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, boolean own, double age, int seed) {
        if (age < 0.0) {
            return;
        }
        double shell = age * SNAP_SPEED;
        if (shell < SNAP_REACH) {
            double fade = 1.0 - shell / SNAP_REACH;
            bubble(sink, x, y, z, 0.3 + shell, 0.0, 0.5 * fade * smooth(shell / 3.0), -1.0, 0.0, age, seed);
        }
        if (age >= SNAP_LIFE) {
            return;
        }
        double size = own ? 0.36 : 0.78;
        double broke = 9.0;
        double l = Math.max(1.0E-4, Math.sqrt(fx * fx + fz * fz));
        double nx = fx / l;
        double nz = fz / l;
        if (own) { // (the hand is at the edge of one's own view: the dial stands out beyond it, where it can be read)
            x = 2.3 * nx - 1.0 * nz;
            y = 0.42;
            z = 2.3 * nz + 1.0 * nx;
        }
        flare(sink, x, y, z, size * 1.6, 7.6, 1.0 - smooth(age / 3.5));
        double rx = -nz;
        double rz = nx;
        double r = size * ease(age / 3.0);
        double gone = smooth((age - broke) / (SNAP_LIFE - broke));
        double solid = 1.0 - gone;
        double wide = r * (1.0 + 1.4 * ease((age - broke) / 7.0));
        front(sink, x, y, z, nx, 0.0, nz, wide, 0.16 * size / 0.7, 0.25, solid, age * 2.0, seed);
        for (int i = 0; i < 12; i++) {
            double a = i * TURN / 12.0;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double in = wide * (i % 3 == 0 ? 0.7 : 0.8);
            double out = wide * 0.92;
            streak(sink, x + rx * s * in, y + c * in, z + rz * s * in, x + rx * s * out, y + c * out, z + rz * s * out, size * (i % 3 == 0 ? 0.11 : 0.06), 6.6, solid);
        }
        if (age < broke) {
            double run = 1.0 - ease(age / broke);
            for (int h = 0; h < 2; h++) {
                double a = -run * TURN * (h == 0 ? 3.0 : 0.8);
                double far = r * (h == 0 ? 0.66 : 0.44);
                streak(sink, x - rx * Math.sin(a) * far * 0.14, y - Math.cos(a) * far * 0.14, z - rz * Math.sin(a) * far * 0.14, x + rx * Math.sin(a) * far, y + Math.cos(a) * far,
                    z + rz * Math.sin(a) * far, size * 0.12, 7.6, 1.0);
            }
        } else {
            flare(sink, x, y, z, size * 1.2, 7.4, 1.0 - smooth((age - broke) / 4.0));
            sparks(sink, x, y, z, 16, size * 2.4, 1.0, age - broke, SNAP_LIFE - broke, 0.16, seed);
        }
    }
}
