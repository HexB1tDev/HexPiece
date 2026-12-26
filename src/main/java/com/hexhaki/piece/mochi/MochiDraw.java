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
package com.hexhaki.piece.mochi;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * 3.5.5: the Mochi Mochi no Mi's moves drawn (pure; MochiArt's pieces put together, eye-centred; client/mochi/MochiFx and
 * tools/preview/MochiShots draw the very same quads): the stretched white arm ending in a big fist (black
 * with Armament), Mochi Tsuki's drill of mochi, Yanagi Mochi's tendrils stamping, Kaku Mochi's square
 * fists, Yaki Mochi's swelling forearm and its fist flying on a jet of fire, Zan Giri Mochi's wheel and spiked club, the Anemone's
 * floating rings, the sticky mochi, and the Awakening's mochi ground, wave, walls, rain, Muso Donuts and dome.
 */
public final class MochiDraw {
    private MochiDraw() {
    }

    // ------------------------------------------------------------------------------------------------------ timing (shared with the server)

    /**
     * A punch: drawn back over {@link #PUNCH_WIND} ticks (the dough bunching), shot out to land on {@link #PUNCH_OUT}, quivering a beat,
     * then hauled back in by {@link #PUNCH_LIFE}.
     */
    public static final double PUNCH_WIND = 3.0;
    public static final double PUNCH_OUT = 7.0;
    public static final double PUNCH_LIFE = 17.0;
    /** 3.5.5: a punch's arm, half its width (a bar), and its fist's half width (4.8.2: a heavy rope of dough, a big soft fist). */
    public static final double PUNCH_ARM = 0.21;
    public static final double PUNCH_FIST = 0.36;
    /** 3.6.3: the punch's arm at rest, an arm's own length (the arm itself is the mochi: client/mochi/MochiFx.mochiArms hides the real one). */
    public static final double PUNCH_REST = 0.6;
    /** 4.8.2: how much of {@link #armAt}'s wave and thinning is drawn (1 everywhere but the punch's own heavy arm). */
    static double wave = 1.0;
    static double thinning = 1.0;
    static double sagging = 1.0;
    /** 4.8.2: one's own punch in first person: the arm a little slimmer, the fist hand-sized (never a box filling the view). */
    public static final double OWN_ARM = 0.75;
    public static final double OWN_FIST = 0.6;
    /** A splat of mochi (an impact), a boom of fire. */
    public static final double SPLAT_LIFE = 14.0;
    public static final double BOOM_LIFE = 50.0;
    /** The Anemone's punch: out and back. */
    public static final double ANEMONE_PUNCH = 7.0;

    static double clamp(double t) {
        return Math.max(0.0, Math.min(1.0, t));
    }

    static double ease(double t) {
        t = clamp(t);
        return 1.0 - (1.0 - t) * (1.0 - t);
    }

    static double smooth(double t) {
        t = clamp(t);
        return t * t * (3.0 - 2.0 * t);
    }

    // ------------------------------------------------------------------------------------------------------ the arm and fist

    /**
     * A stretched mochi arm from the shoulder (sx, sy, sz) to the fist at (fx, fy, fz): a straight bar of rounded square section {@code r}
     * half wide all along (one flat face up), ending in a block of a fist ({@code size} its half width, a little wider than the bar,
     * punching along it; {@code left} a left fist). It sags a little in the middle as mochi does ({@code sag} blocks).
     */
    public static void arm(FireMesh.Sink sink, double sx, double sy, double sz, double fx, double fy, double fz, double r, double size,
                           double sag, boolean coat, double time, int seed, boolean left) {
        double dx = fx - sx;
        double dy = fy - sy;
        double dz = fz - sz;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-4) {
            return;
        }
        double ux = dx / len;
        double uy = dy / len;
        double uz = dz / len;
        double[] at = ARM_AT;
        MochiArt.tubeBegin();
        int n = len > 1.2 ? 10 : 3;
        for (int k = 0; k <= n; k++) {
            armAt(sx, sy, sz, fx, fy, fz, r, size, sag, coat, time, seed, k / (double) n, at);
            MochiArt.tubePoint(at[0], at[1], at[2], at[3]);
        }
        // white without Haki; with it on, the fist and the whole arm it ends are black
        MochiArt.bar(sink, coat ? MochiArt.HAKI : MochiArt.MOCHI, 1.0);
        // the fist, its knuckles across the bar (level across the way: the bar's own side)
        double kx = -uz;
        double kz = ux;
        double kl = Math.sqrt(kx * kx + kz * kz);
        if (kl < 1.0E-4) {
            kx = 1;
            kz = 0;
            kl = 1;
        }
        MochiArt.fist(sink, fx, fy, fz, ux, uy, uz, kx / kl, 0, kz / kl, size, coat, time, seed, left);
    }

    private static final double[] ARM_AT = new double[4];

    /**
     * 3.6.6: the point of {@link #arm}'s bar {@code t} of the way from the shoulder (0) to the back of the fist (1), as it is drawn (its
     * wobble, its sag, its thinning) into out (x, y, z, its half width): what rides on the bar (Power Mochi's seams of fire) sits on it.
     */
    public static double[] armAt(double sx, double sy, double sz, double fx, double fy, double fz, double r, double size, double sag, boolean coat,
                                 double time, int seed, double t, double[] out) {
        double dx = fx - sx;
        double dy = fy - sy;
        double dz = fz - sz;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-4) {
            out[0] = sx;
            out[1] = sy;
            out[2] = sz;
            out[3] = r;
            return out;
        }
        double ux = dx / len;
        double uy = dy / len;
        double uz = dz / len;
        // the bar runs into the back of the hand (the fist is its very end)
        double reach = Math.max(0.05, len - size * 0.5);
        // drawn out, the bar thins in its middle the further it stretches (dough keeps its volume), a wave of wobble runs along it side to
        // side and up and down, and it sags a little under its own weight; hardened by Haki it wobbles less
        double stretch = clamp((len - 1.0) / 5.0);
        double thin = (coat ? 0.18 : 0.34) * stretch * thinning;
        double amp = Math.min(0.32, 0.04 + 0.035 * len) * (coat ? 0.4 : 1.0) * Math.min(1.0, len / 1.2) * wave;
        double hang = (sag + 0.025 * len) * sagging;
        // across the way, level, and the up square to both
        double ax = -uz;
        double az = ux;
        double al = Math.sqrt(ax * ax + az * az);
        if (al < 1.0E-4) {
            ax = 1;
            az = 0;
            al = 1;
        }
        ax /= al;
        az /= al;
        double vx = -az * uy;
        double vy = az * ux - ax * uz;
        double vz = ax * uy;
        double phase = seed * 1.7;
        double belly = Math.sin(Math.PI * t);
        // the wobble and the sag eased in and out at both ends: the bar leaves the shoulder and enters the fist square on its way
        double held = smooth((t - 0.1) / 0.2) * smooth((0.9 - t) / 0.2);
        double drop = hang * 4.0 * t * (1.0 - t) * held;
        double side = amp * belly * held * Math.sin(2 * Math.PI * 1.3 * t - time * 1.1 + phase);
        double rise = 0.6 * amp * belly * held * Math.cos(2 * Math.PI * 0.9 * t - time * 0.8 + phase * 0.6);
        out[0] = sx + ux * reach * t + ax * side + vx * rise;
        out[1] = sy + uy * reach * t + vy * rise - drop;
        out[2] = sz + uz * reach * t + az * side + vz * rise;
        out[3] = r * (1.0 - thin * belly);
        return out;
    }

    /** As {@link #arm} with a right fist. */
    public static void arm(FireMesh.Sink sink, double sx, double sy, double sz, double fx, double fy, double fz, double r, double size,
                           double sag, boolean coat, double time, int seed) {
        arm(sink, sx, sy, sz, fx, fy, fz, r, size, sag, coat, time, seed, false);
    }

    /**
     * The attack button's mochi punch (LMB): from the shoulder (x, y, z) along (wx, wy, wz) (unit), {@code reach} out at its furthest,
     * {@code age} ticks in: shot out in {@link #PUNCH_OUT}, a beat held, snapped back by {@link #PUNCH_LIFE}.
     */
    public static void punch(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double reach, double age,
                             boolean coat, int seed) {
        punch(sink, x, y, z, wx, wy, wz, reach, age, coat, seed, false);
    }

    /** As {@link #punch}, {@code left} the left arm's (its fist a left fist). */
    public static void punch(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double reach, double age,
                             boolean coat, int seed, boolean left) {
        punch(sink, x, y, z, wx, wy, wz, reach, age, coat, seed, left, false);
    }

    /** As {@link #punch}; {@code own}: one's own in first person (from off the view's corner, {@link #OWN_ARM}, {@link #OWN_FIST}). */
    public static void punch(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double reach, double age,
                             boolean coat, int seed, boolean left, boolean own) {
        if (age < 0 || age > PUNCH_LIFE) {
            return;
        }
        double out = punchOut(age);
        double d = PUNCH_REST + (reach - PUNCH_REST) * Math.max(0.0, out);
        // drawn back, the fist bunches up with the dough pulled into it; as it lands it squashes out, then settles
        double land = age - PUNCH_OUT;
        double squash = 1.0 + 0.16 * smooth(age / PUNCH_WIND) * (age < PUNCH_OUT ? 1.0 - smooth((age - PUNCH_WIND) / 2.0) : 0.0)
            + 0.2 * Math.exp(-land * land * 0.6);
        // 4.8.2: a heavy rope of dough, never a snake: barely a wave while it flies, a ripple running through it as it lands, its middle
        // hardly thinned (dough keeps its body)
        wave = 0.08 + (age >= PUNCH_OUT ? 0.2 * Math.exp(-land * 0.6) : 0.0);
        thinning = 0.4;
        sagging = 0.25; // taut while it is out
        try {
            arm(sink, x, y, z, x + wx * d, y + wy * d, z + wz * d, PUNCH_ARM * (own ? OWN_ARM : 1.0), PUNCH_FIST * squash * (own ? OWN_FIST : 1.0),
                0.0, coat, age, seed, left);
        } finally {
            wave = 1.0;
            thinning = 1.0;
            sagging = 1.0;
        }
    }

    /**
     * 4.8.2: how far out a punch is {@code age} ticks in (0 at rest, 1 its reach): drawn back a little, shot out past its reach and
     * springing back onto it as it lands on {@link #PUNCH_OUT}, a quiver, then hauled back in, slowly at first.
     */
    public static double punchOut(double age) {
        if (age < PUNCH_WIND) {
            return -0.12 * smooth(age / PUNCH_WIND);
        }
        if (age < PUNCH_OUT) {
            double t = (age - PUNCH_WIND) / (PUNCH_OUT - PUNCH_WIND);
            return elastic(t) - 0.12 * (1.0 - t);
        }
        if (age < PUNCH_OUT + 3.0) {
            return 1.0 + 0.05 * Math.sin((age - PUNCH_OUT) * 2.5) * Math.exp(-(age - PUNCH_OUT) * 0.8);
        }
        double t = (age - PUNCH_OUT - 3.0) / (PUNCH_LIFE - PUNCH_OUT - 3.0);
        return 1.0 - smooth(t);
    }

    // ------------------------------------------------------------------------------------------------------ splats and booms

    /**
     * Mochi landing at (x, y, z): the crown it throws up along (wx, wy, wz), drops flying off it on strings, a ring of air ({@link Dough#slap});
     * {@code size} its scale, {@code age} ticks in.
     */
    public static void splat(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double size, double age, int seed) {
        if (age < 0 || age > SPLAT_LIFE) {
            return;
        }
        double wl = Math.sqrt(wx * wx + wy * wy + wz * wz);
        if (wl < 1.0E-6) {
            wy = 1.0;
            wl = 1.0;
        }
        Dough.slap(sink, x, y, z, wx / wl, wy / wl, wz / wl, size, Double.NaN, age, SPLAT_LIFE, MochiArt.MOCHI, seed);
    }

    /** Grilled Mochi's blast where the burning fist lands (x, y, z), {@code size} its scale, {@code age} ticks in ({@link Dough#blast}). */
    public static void boom(FireMesh.Sink sink, double x, double y, double z, double size, double age, int seed) {
        Dough.blast(sink, x, y, z, size, age, seed);
    }


    // ------------------------------------------------------------------------------------------------------ Yaki Mochi

    /**
     * Yaki Mochi (C) held: the forearm from the elbow (x, y, z) along (wx, wy, wz) swelling with pressure, {@code charge} 0 to 1: a ball of
     * mochi growing round the forearm, trembling as it fills, the fist at its end.
     */
    public static void swell(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double charge, double age,
                             boolean coat, int seed) {
        swell(sink, x, y, z, wx, wy, wz, charge, age, coat, seed, Double.NaN);
    }

    /**
     * 3.6.3 (the reference's Grilled Dough, frames 6 to 33: next-ai-3.6.3.md G): held, the pointed arm bursts into a huge white puff of
     * dough round it (bigger than the user, splattering: {@link #SWELL_BURST} ticks), which settles into a long thick arm of lumpy
     * dough (as thick as the body) out from the elbow (x, y, z) along (wx, wy, wz), a block of a fist at its end (black with Armament:
     * the dough itself stays white, as the reference's), drips hanging off its underside and dropping onto the ground ({@code ground}
     * high; NaN: none) where they splat; longer, thicker and trembling the fuller {@code charge} (0 to 1) is.
     */
    public static void swell(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double charge, double age,
                             boolean coat, int seed, double ground) {
        swell(sink, x, y, z, wx, wy, wz, charge, age, coat, seed, ground, 1.0);
    }

    /** As {@link #swell}, {@code scale} its size (one's own in first person: {@link #OWN_FIST}, the game's own hand's). */
    public static void swell(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double charge, double age,
                             boolean coat, int seed, double ground, double scale) {
        swell(sink, x, y, z, wx, wy, wz, charge, age, coat, seed, ground, scale, 0.0);
    }

    /**
     * The owner (after 4.8.2: "It actually isn't turning the arm into [dough]. It's just creating a projectile in front of it again"; "the
     * awakened Z move also turns the fist into mochi like the normal Z move. It can create the same sphere and all, but it needs to be the
     * arm"): the whole arm is the mochi, the body's own arm hidden (client/mochi/MochiFx.mochiArms): the swollen arm from (x, y, z) the
     * shoulder, {@code upper} blocks longer than the forearm alone ({@link #UPPER_ARM}), the fist at its end.
     */
    public static void swell(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double charge, double age,
                             boolean coat, int seed, double ground, double scale, double upper) {
        // the forearm turns to mochi, a little thicker than an arm and growing a little as it is held, the fist
        // at its end, trembling once full
        double shake = charge > 0.85 ? 0.012 * Math.sin(age * 3.1) : 0.0;
        // its side (across the way, level)
        double sx = -wz;
        double sz = wx;
        double sl = Math.max(1.0E-6, Math.hypot(sx, sz));
        sx /= sl;
        sz /= sl;
        double grow = ease(charge);
        // the first ticks: it pops into mochi (a small squish past its size, settling)
        double pop = 1.0 + 0.22 * Math.sin(Math.PI * clamp(age / SWELL_BURST)) * (1.0 - clamp(age / SWELL_BURST));
        double form = smooth(age / 3.0);
        double length = (SWELL_LENGTH + 0.12 * grow) * scale + upper;
        double thick = ((SWELL_THICK + 0.07 * grow) * pop * form + 0.01) * scale;
        MochiArt.tubeBegin();
        int n = 8;
        for (int k = 0; k <= n; k++) {
            double t = k / (double) n;
            // a soft lump of dough breathing along it, rounded off at the elbow, a little narrower into the wrist
            double lump = 1.0 + 0.08 * Math.sin(t * 9.0 + age * 0.25 + seed) * Math.sin(Math.PI * t);
            double r = thick * lump * (0.55 + 0.45 * Math.sqrt(Math.sin(Math.PI * Math.min(1.0, t * 1.6 + 0.08)))) * (1.0 - 0.12 * t);
            MochiArt.tubePoint(x + wx * length * t + sx * shake, y + wy * length * t, z + wz * length * t + sz * shake, r);
        }
        MochiArt.tube(sink, 12, coat ? MochiArt.HAKI : MochiArt.MOCHI, 0.0, 0.0);
        // a drip or two hanging off its underside once it is full, falling onto the ground and splatting there
        if (charge > 0.5 && form > 0.9) {
            for (int k = 0; k < 2; k++) {
                double on = (0.35 + 0.35 * k) * length;
                double hx = x + wx * on;
                double hy = y + wy * on - thick * 0.8;
                double hz = z + wz * on;
                double len = thick * (0.4 + 0.2 * Math.sin(age * 0.13 + k));
                MochiArt.tubeBegin();
                for (int q = 0; q <= 3; q++) {
                    double f = q / 3.0;
                    MochiArt.tubePoint(hx, hy - len * f, hz, thick * 0.2 * (1.0 - 0.6 * f));
                }
                MochiArt.tube(sink, 8, MochiArt.MOCHI, 0.0, 0.0);
                double bottom = Double.isNaN(ground) ? hy - len - 1.4 : ground;
                double fall = (age * 0.07 + k * 0.37) % 1.0;
                double dy = hy - len - (hy - len - bottom) * fall * fall;
                MochiArt.ball(sink, hx, dy, hz, thick * 0.1, 0, 1, 0, 1.3, 0.0, age, seed + 20 + k, MochiArt.MOCHI);
            }
        }
        double fist = ((SWELL_FIST + 0.06 * grow) * pop * form + 0.02) * scale;
        double tip = length + fist * 0.4;
        MochiArt.fist(sink, x + wx * tip + sx * shake, y + wy * tip, z + wz * tip + sz * shake, wx, wy, wz, sx, 0, sz, fist, coat, age, seed + 3);
    }

    /** How far from the shoulder (x, y, z) the swollen arm's fist ends ({@link #swell} with {@code upper}): where a ball is held at it. */
    public static double swellReach(double charge, double age, double scale, double upper) {
        double grow = ease(charge);
        double pop = 1.0 + 0.22 * Math.sin(Math.PI * clamp(age / SWELL_BURST)) * (1.0 - clamp(age / SWELL_BURST));
        double form = smooth(age / 3.0);
        double fist = ((SWELL_FIST + 0.06 * grow) * pop * form + 0.02) * scale;
        return (SWELL_LENGTH + 0.12 * grow) * scale + upper + fist * 0.4;
    }

    /** The upper arm's length (blocks), the shoulder to the elbow: the swollen arm is the whole arm in the third person. */
    public static final double UPPER_ARM = 0.3;

    /** 4.8.2: the swollen forearm's length from the elbow, its half thickness, its fist (a little more each as it fills). */
    public static final double SWELL_LENGTH = 0.62;
    public static final double SWELL_THICK = 0.17;
    public static final double SWELL_FIST = 0.27;

    /** 3.6.3: the swell's pop (ticks): 4.8.2 a small squish past its size as the forearm turns to mochi, settling. */
    public static final double SWELL_BURST = 8.0;

    /**
     * Yaki Mochi fired: the burning fist at (x, y, z) flying along (wx, wy, wz) (unit), {@code age} ticks into its flight: a big fist
     * (black with Armament) on a jet of the house's banded fire trailing behind it.
     */
    public static void yaki(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double age, boolean coat, int seed) {
        yaki(sink, x, y, z, wx, wy, wz, age, coat, seed, 1.0);
    }

    /** As above, {@code charge} (0 to 1) how long it was held: the fist and the fire it drags the bigger, its knuckles grilled the browner. */
    public static void yaki(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double age, boolean coat, int seed,
                            double charge) {
        double kx = -wz;
        double kz = wx;
        double kl = Math.max(1.0E-6, Math.hypot(kx, kz));
        double s = 0.55 + 0.45 * charge;
        double size = 0.7 * s;
        MochiArt.fist(sink, x, y, z, wx, wy, wz, kx / kl, 0, kz / kl, size, coat, age, seed);
        // the wrist drawn out behind it, still glowing where it was torn off the arm
        Dough.toast(sink, x - wx * size * 0.95, y - wy * size * 0.95, z - wz * size * 0.95, size * 0.62, wx, wy, wz, 1.25, 0.75, 0.9, age, seed + 5);
        // the fire it flies on: round the fist it streams back tight, behind it the flames run together into one long tail
        double drag = 1.5 + 0.5 * smooth(age / 4.0);
        Dough.wreath(sink, x - wx * size * 0.25, y - wy * size * 0.25, z - wz * size * 0.25, size * 0.95, -wx * drag, -wy * drag, -wz * drag, size * 2.0, 9, 1.0, age, seed);
        double tail = s * (1.6 + 1.9 * smooth(age / 5.0));
        for (int k = 0; k < 4; k++) {
            double a = k * 2.4 + age * 0.35;
            double off = k == 0 ? 0.0 : size * 0.42;
            com.hexhaki.piece.mera.FlameArt.lick(sink, x - wx * size * 0.9 + kx / kl * Math.cos(a) * off, y - wy * size * 0.9 + Math.sin(a) * off, z - wz * size * 0.9 + kz / kl * Math.cos(a) * off,
                -wx, -wy + 0.05, -wz, tail * (k == 0 ? 1.25 : 0.9), size * (k == 0 ? 1.9 : 1.2), 1.0, 0.9 - 0.12 * k, age, seed + 30 + k);
        }
        // the air it breaks as it leaves
        double f = age / 7.0;
        if (f < 1.0) {
            Dough.CREAM.front(sink, x - wx * age * 0.6, y - wy * age * 0.6, z - wz * age * 0.6, wx, wy, wz, size * (1.1 + 1.6 * ease(f)), size * 0.3, 1.2, 0.8 * (1.0 - f), age, seed + 8);
        }
    }

    /**
     * The fist leaving its arm at (x, y, z) along (wx, wy, wz): the dough snaps back off it in a crown and strings, fire licking out of the
     * tear; {@code age} ticks in.
     */
    public static void yakiPuff(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double age, int seed) {
        if (age < 0 || age > YAKI_PUFF) {
            return;
        }
        double f = age / YAKI_PUFF;
        Dough.slap(sink, x, y, z, wx, wy, wz, 1.0, Double.NaN, age, YAKI_PUFF, MochiArt.MOCHI, seed + 3);
        double left = 1.0 - smooth((f - 0.35) / 0.65);
        for (int k = 0; k < 5; k++) {
            double a = k * 2.4 + seed;
            com.hexhaki.piece.mera.FlameArt.lick(sink, x, y, z, wx * 1.4 + Math.cos(a) * 0.9, wy * 1.4 + Math.sin(a) * 0.9 + 0.2, wz * 1.4 + Math.sin(a * 1.7) * 0.9,
                1.5 * ease(f * 2.5) * left, 0.5 * left, 1.0, 1.0 - 0.6 * f, smooth(f * 2.0), age, seed + 20 + k);
        }
    }

    /** 3.6.3: how long the throw's puff lasts (ticks). */
    public static final double YAKI_PUFF = 13.0;

    // ------------------------------------------------------------------------------------------------------ the donut

    /** 3.6.3: a donut's tube (its radius) to the donut's outer radius (the awakened Muso Donuts': every donut of the fruit is one of those). */
    public static final double DONUT_THICK = 0.28;
    /** 3.6.3: how lumpy a donut is (a share of its tube). */
    public static final double DONUT_LUMP = 0.34;

    /** 3.6.5: an elastic shot out (0 to 1): fast, past its end by about a seventh, springing back onto it. */
    public static double elastic(double t) {
        double u = clamp(t);
        return 1.0 - Math.pow(1.0 - u, 3.0) + 0.3 * Math.sin(Math.PI * u) * u * u;
    }

    /** 3.6.3: soft dough's ease: up past its size a little and settling back (0 to 1). */
    public static double springy(double t) {
        double u = Math.max(0.0, Math.min(1.0, t));
        return 1.0 - Math.pow(1.0 - u, 3.0) + 0.12 * Math.sin(Math.PI * u) * u;
    }

    /** 3.6.3: a donut's hole, its radius ({@code big} the donut's outer radius): what a fist out of it fills. */
    public static double hole(double big) {
        return big * (1.0 - 2.0 * DONUT_THICK);
    }

    /**
     * One donut of the fruit at (x, y, z) facing (ax, ay, az) (unit), {@code big} its radius; its fist resting in its hole (filling it,
     * knuckles out) unless {@code punch} is over 0: then the arm (as wide as the hole) is out of the hole to (fx, fy, fz). Black with
     * Armament ({@code coat}), as every fist and arm of the fruit; the ring always white. {@code turn}: the ring turned round its axis (a
     * rolling wheel's).
     */
    public static void donut(FireMesh.Sink sink, double x, double y, double z, double ax, double ay, double az, double big, double turn, int drips,
                             double punch, double fx, double fy, double fz, boolean coat, double age, int seed, boolean left) {
        donut(sink, x, y, z, ax, ay, az, big, 1.0, turn, drips, punch, fx, fy, fz, coat, age, seed, left);
    }

    /**
     * As above, {@code form} (0 to 1) how far it has formed: a lump of dough puffing up (overshooting a little, as soft dough does) whose
     * hole opens as it swells into the ring; going, the same backward: the hole closes, the ring slumps into a lump that shrinks away.
     */
    public static void donut(FireMesh.Sink sink, double x, double y, double z, double ax, double ay, double az, double big, double form, double turn,
                             int drips, double punch, double fx, double fy, double fz, boolean coat, double age, int seed, boolean left) {
        if (big < 0.02 || form < 0.02) {
            return;
        }
        double f = Math.min(1.0, form);
        // the dough breathes (the ring and its tube swelling and easing, out of step), and the tube swells as its arm pushes out of the
        // hole
        double breathe = 1.0 + 0.04 * Math.sin(age * 0.42 + seed * 1.3);
        double puff = 1.0 + 0.06 * Math.sin(age * 0.57 + seed * 0.7) + (punch > 0.0 ? 0.14 * Math.min(1.0, punch) : 0.0);
        double s = springy(f);
        double thick = big * DONUT_THICK * s * (1.0 + 0.8 * (1.0 - f)) * puff;
        double ring = (big - big * DONUT_THICK) * s * Math.pow(f, 0.7) * breathe;
        // a forming lump slumps a little (it is soft until it has its shape)
        y -= (1.0 - f) * big * 0.25;
        MochiArt.donut(sink, x, y, z, ax, ay, az, ring, thick, DONUT_LUMP, turn, f > 0.8 ? drips : 0, age, seed, MochiArt.MOCHI);
        big *= s * f;
        double hole = hole(big);
        if (punch > 0.0) {
            // the arm out of the hole, as wide as it (its square bar's corners touching the dough round it)
            arm(sink, x, y, z, fx, fy, fz, hole * 0.66, hole * 0.88, 0.0, coat, age, seed, left);
        } else {
            // the fist resting in the hole, its knuckles just out of it, filling it
            double kx = -az;
            double kz = ax;
            double kl = Math.sqrt(kx * kx + kz * kz);
            if (kl < 1.0E-4) {
                kx = 1;
                kz = 0;
                kl = 1;
            }
            kx /= kl;
            kz /= kl;
            // its knuckles' row turned with the ring (k across the way, u = a x k)
            double ux = ay * kz;
            double uy = az * kx - ax * kz;
            double uz = -ay * kx;
            double ul = Math.max(1.0E-9, Math.sqrt(ux * ux + uy * uy + uz * uz));
            double ct = Math.cos(turn);
            double st = Math.sin(turn);
            double rx = kx * ct + ux / ul * st;
            double ry = uy / ul * st;
            double rz = kz * ct + uz / ul * st;
            MochiArt.fist(sink, x + ax * thick * 0.15, y + ay * thick * 0.15, z + az * thick * 0.15, ax, ay, az, rx, ry, rz, hole * 0.98, coat,
                age, seed, left);
        }
    }

    // ------------------------------------------------------------------------------------------------------ 3.6.3: the reference's moves

    // ------------------------------------------------------------------------------------------------------ Mochi Muddle
    // In ticks from the press: a charge with the
    // arms out (to MUDDLE_START - 6), a dive, the user engulfed in a block of dough, a splash bursting up out of it (MUDDLE_START), a
    // thick pool round them (sunk to the legs) that flattens, and from MUDDLE_RUN the puddle running out ahead past the one aimed at,
    // spreading wider, splats round it; it lies draped over the ground, then sinks away.

    /** The splash (ticks from the press), when the puddle starts to run out ahead (from the splash), how long it lies (from the splash). */
    public static final int MUDDLE_START = 28;
    public static final double MUDDLE_RUN = 14.0;
    public static final double MUDDLE_LIE = 100.0;
    /** The pool round the user, the puddle's length ahead of it, how fast it runs (blocks a tick), its width near and far. */
    public static final double MUDDLE_POOL = 2.3;
    public static final double MUDDLE_LENGTH = 10.0;
    public static final double MUDDLE_SPEED = 0.6;
    public static final double MUDDLE_NEAR = 3.0;
    public static final double MUDDLE_FAR = 4.6;

    /** How far ahead of the splash the Muddle puddle has run {@code age} ticks after the splash. */
    public static double muddleReach(double age) {
        return Math.max(0.0, Math.min(MUDDLE_LENGTH, (age - MUDDLE_RUN) * MUDDLE_SPEED));
    }

    /** The Muddle puddle's width {@code along} blocks ahead of the splash. */
    public static double muddleWidth(double along) {
        return MUDDLE_NEAR + (MUDDLE_FAR - MUDDLE_NEAR) * clamp(along / MUDDLE_LENGTH);
    }

    // ------------------------------------------------------------------------------------------------------ the claw
    // A puddle of dough spreads on the ground where the user looks and a great claw of mochi bursts up out of it: a tall horn in its middle,
    // one hooked over it like a talon, smaller ones round its foot. With Armament it is bigger and its points are coated in Haki.

    /** The puddle spreads (to CLAW_FORM), the claw bursts up out of it (CLAW_RISE to CLAW_UP), stands, sinks back (CLAW_HOLD on), gone. */
    public static final double CLAW_FORM = 7.0;
    public static final int CLAW_RISE = 8;
    public static final double CLAW_UP = 12.0;
    public static final double CLAW_HOLD = 52.0;
    public static final double CLAW_LIFE = 74.0;
    /** The puddle's radius and the claw's height (both bigger by CLAW_HAKI with Armament). */
    public static final double CLAW_RADIUS = 4.4;
    public static final double CLAW_HIGH = 9.6;
    public static final double CLAW_HAKI = 1.3;
    /** How much of each horn is coated in Haki, from its point down. */
    static final double CLAW_BLACK = 0.42;

    /** The claw at (x, y, z) (the ground), {@code age} ticks from the press, {@code coat} Armament (bigger, its points black with Haki). */
    public static void claw(FireMesh.Sink sink, double x, double y, double z, double age, boolean coat, int seed) {
        claw(sink, x, y, z, 0.0, 1.0, age, coat, seed, Dough.Lie.FLAT);
    }

    /**
     * As above, (fx, fz) the way from the user to it (flat, unit): the claw faces back at the user, its hook over the one it caught;
     * {@code lie} the ground its puddle lies on.
     */
    public static void claw(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, double age, boolean coat, int seed, Dough.Lie lie) {
        if (age < 0 || age > CLAW_LIFE) {
            return;
        }
        double big = coat ? CLAW_HAKI : 1.0;
        double gone = 1.0 - smooth((age - CLAW_LIFE + 14.0) / 14.0);
        double form = ease(age / CLAW_FORM) * gone;
        double broken = age - CLAW_RISE;
        // the dough heaves up in the middle just before the claw breaks out of it
        double heave = 1.0 + 1.6 * smooth((age - 3.0) / 4.0) * (1.0 - smooth(broken / 3.0));
        Dough.puddle(sink, x, y, z, CLAW_RADIUS * big * form, 0.42 * big * form * heave + 0.02, lie, broken, age, seed);
        double rise = broken < 0.0 ? 0.0 : elastic(broken / (CLAW_UP - CLAW_RISE));
        double left = 1.0 - smooth((age - CLAW_HOLD) / (CLAW_LIFE - 16.0 - CLAW_HOLD));
        double v = rise * left;
        double h = CLAW_HIGH * big;
        if (v > 0.02) {
            // (risen out from under the ground, never grown from nothing)
            clawShape(sink, x, y - h * (1.0 - v), z, fx, fz, h, coat ? CLAW_BLACK : 0.0, age, seed);
        }
        if (broken >= 0.0 && broken < 22.0) {
            Dough.crown(sink, x, y + 0.1, z, 0, 1, 0, 3.9 * big, broken * 0.7, MochiArt.MOCHI, seed + 90);
            Dough.splash(sink, x, y + 0.6, z, 0, 1, 0, 3.0 * big, 12, y, broken, 22.0, MochiArt.MOCHI, seed + 91);
            double f = broken / 12.0;
            if (f < 1.0) {
                Dough.CREAM.front(sink, x, y + 0.9, z, 0, 1, 0, CLAW_RADIUS * big * (0.5 + 1.1 * ease(f)), 0.7 * big, 0.9, 0.85 * (1.0 - f) * (1.0 - f), age, seed + 92);
            }
        }
        // strings of dough drawn out of the puddle by the horns, thinning until they snap
        if (broken > 0.5 && broken < 16.0) {
            double ox = -fx;
            double oz = -fz;
            double[] ends = STRINGS;
            int count = 0;
            for (int k = 1; k < CLAW_HORNS.length && count < 6; k++) {
                double[] g = CLAW_HORNS[k];
                double t = 0.55;
                double a0 = (1.0 - t) * (1.0 - t);
                double a1 = 2.0 * t * (1.0 - t);
                double a2 = t * t;
                double u = (g[0] * a0 + g[3] * a1 + g[6] * a2) * h;
                double w = (g[2] * a0 + g[5] * a1 + g[8] * a2) * h;
                double up = (g[1] * a0 + g[4] * a1 + g[7] * a2) * h - h * (1.0 - v);
                if (up < 0.4) {
                    continue;
                }
                double away = CLAW_RADIUS * big * 0.72 / Math.max(0.3, Math.hypot(u, w));
                int o = count++ * 6;
                ends[o] = oz * u + ox * w;
                ends[o + 1] = up;
                ends[o + 2] = -ox * u + oz * w;
                ends[o + 3] = ends[o] * away;
                ends[o + 5] = ends[o + 2] * away;
                ends[o + 4] = lie.at(ends[o + 3], ends[o + 5]) + 0.1;
            }
            Dough.strings(sink, x, y, z, ends, count, 0.2 * big, smooth((broken - 1.0) / 14.0));
        }
    }

    private static final double[] STRINGS = new double[36];

    /**
     * The claw's horns: a tall one to the top, a great one up its left that hooks over like a talon, a smaller one out on its right, one out low
     * on its left, a small one curling up at the front of its foot, two more round its back so it is a mass from every side. Each: its foot,
     * its bend, its point (across to the right as the user sees it, up, toward the user; in heights), its half width and half thickness at
     * its foot.
     */
    static final double[][] CLAW_HORNS = {
        {0.0, -0.06, 0.0, 0.07, 0.6, 0.0, 0.05, 1.0, 0.0, 0.2, 0.16},
        {-0.09, -0.06, 0.03, -0.1, 1.36, 0.03, -0.42, 0.6, 0.05, 0.13, 0.1},
        {0.1, -0.05, 0.02, 0.36, 0.2, 0.0, 0.39, 0.6, 0.0, 0.12, 0.08},
        {-0.12, -0.05, 0.02, -0.34, 0.16, 0.03, -0.36, 0.42, 0.02, 0.11, 0.08},
        {0.05, -0.04, 0.1, 0.2, 0.05, 0.17, 0.23, 0.3, 0.17, 0.09, 0.06},
        {0.08, -0.05, -0.1, 0.25, 0.42, -0.17, 0.2, 0.76, -0.2, 0.12, 0.08},
        {-0.07, -0.05, -0.1, -0.24, 0.45, -0.17, -0.15, 0.84, -0.18, 0.12, 0.08},
    };
    private static final double[] HORN = new double[9];

    /** The claw at (x, y, z) (its foot), facing back along -(fx, fz), {@code h} high ({@link #CLAW_HORNS}), {@code black} of each horn coated. */
    static void clawShape(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, double h, double black, double age, int seed) {
        double ox = -fx;
        double oz = -fz;
        for (int k = 0; k < CLAW_HORNS.length; k++) {
            double[] g = CLAW_HORNS[k];
            for (int e = 0; e < 3; e++) {
                double u = g[e * 3];
                double w = g[e * 3 + 2];
                HORN[e * 3] = x + (oz * u + ox * w) * h;
                HORN[e * 3 + 1] = y + g[e * 3 + 1] * h;
                HORN[e * 3 + 2] = z + (-ox * u + oz * w) * h;
            }
            Dough.talon(sink, HORN, g[9] * h, g[10] * h, oz, 0.0, -ox, black, age, seed + k);
        }
    }

    /**
     * Mochi Muddle's sheet of dough over the ground at (x, y, z) (the user's feet), flowing out along (wx, wz) (flat, unit), {@code age} ticks
     * from the splash: a pool round the user, a mound at first that flattens; from MUDDLE_RUN a tongue of it flowing out ahead at
     * MUDDLE_SPEED, its front rounded with a thicker lip rolling ahead of it, its sides softly wavy, widening a little after the front has
     * passed; draped over the ground's own steps ({@code lie}).
     */
    static void muddleSheet(FireMesh.Sink sink, double x, double y, double z, double wx, double wz, double age, int seed, double fade, Dough.Lie lie) {
        double pool = ease(age / 5.0);
        if (pool < 0.02 || fade < 0.02) {
            return;
        }
        double px = -wz;
        double pz = wx;
        double reach = muddleReach(age);
        double back = -MUDDLE_POOL * pool;
        double end = Math.max(reach, MUDDLE_POOL * pool);
        int nu = Math.max(8, Math.min(48, (int) Math.ceil((end - back) / 0.28) + 1));
        int nv = 16;
        double[] at = new double[2];
        for (int j = 0; j <= nu; j++) {
            double u = back + (end - back) * j / nu;
            for (int i = 0; i <= nv; i++) {
                sheetPoint(u, Math.sin(Math.PI * 0.5 * (-1.0 + 2.0 * i / nv)), age, seed, pool, reach, fade, at);
                double dx = wx * u + px * at[0];
                double dz = wz * u + pz * at[0];
                Dough.put(nv, j, i, x + dx, y + lie.at(dx, dz) + 0.015 + at[1], z + dz);
            }
        }
        Dough.skin(sink, nu, nv, false, MochiArt.MOCHI, (row, col, rgb) -> Dough.soft(rgb, (row * (nv + 1) + col) * 3, x, z, seed), 2.6);
    }

    /** The Muddle sheet's point {@code u} along and {@code s} across (-1 to 1, edge to edge): into out (its offset across, its height over the ground). */
    static double[] sheetPoint(double u, double s, double age, int seed, double pool, double reach, double fade, double[] out) {
        out[0] = s * sheetHalf(u, age, seed, pool, reach);
        out[1] = sheetHeight(u, s, age, pool, reach, fade);
        return out;
    }

    /** The Muddle sheet's half width {@code u} along: the round pool, the tongue flowing out, its rounded front. */
    static double sheetHalf(double u, double age, int seed, double pool, double reach) {
        double r = MUDDLE_POOL * pool;
        double round = u * u < r * r ? Math.sqrt(r * r - u * u) : 0.0;
        double run = 0.0;
        if (u >= 0.0 && u <= reach) {
            // widening a little once the front has passed
            double since = age - MUDDLE_RUN - u / MUDDLE_SPEED;
            run = muddleWidth(u) * 0.5 * (0.6 + 0.4 * smooth(since / 14.0));
            double front = Math.min(1.4, run);
            if (u > reach - front) {
                double f = (u - (reach - front)) / front;
                run *= Math.sqrt(Math.max(0.0, 1.0 - f * f));
            }
        }
        double half = Math.max(round, run);
        // its sides softly wavy, as a liquid's edge
        return half * (1.0 + 0.08 * Math.sin(u * 1.9 + seed) + 0.05 * Math.sin(u * 4.3 + seed * 1.7));
    }

    /** The Muddle sheet's height {@code u} along, {@code s} across (thinning to nothing at its edges). */
    static double sheetHeight(double u, double s, double age, double pool, double reach, double fade) {
        double lens = Math.sqrt(Math.max(0.0, 1.0 - s * s * s * s));
        // a mound round the user's legs at first, flattening; the lip rolling ahead at the front while it flows; a faint ripple
        double mound = 0.42 * (1.0 - smooth((age - 12.0) / 10.0)) * Math.exp(-u * u / 1.2);
        double flowing = reach > 0.0 && reach < MUDDLE_LENGTH ? 1.0 : 0.45;
        double lip = reach > 0.0 ? 0.12 * flowing * Math.exp(-(reach - 0.45 - u) * (reach - 0.45 - u) / 0.25) : 0.0;
        double ripple = 0.012 * Math.sin(u * 4.0 - age * 0.35);
        // (a full rounded lip down both its sides, as anything thick has)
        double sides = 0.05 * Math.exp(-Math.pow((Math.abs(s) - 0.84) / 0.12, 2.0));
        return (0.1 + mound + lip + ripple + sides) * lens * fade * pool;
    }

    /** As below, on level ground. */
    public static void muddle(FireMesh.Sink sink, double x, double y, double z, double wx, double wz, double age, int seed) {
        muddle(sink, x, y, z, wx, wz, age, seed, Dough.Lie.FLAT);
    }

    /**
     * Mochi Muddle: its splash at (x, y, z) (the ground at the user's feet) and the puddle running from it along (wx, wz) (flat, unit) over
     * the ground ({@code lie}); {@code age} ticks from the splash (from -4: the dough engulfing the user just before it).
     */
    public static void muddle(FireMesh.Sink sink, double x, double y, double z, double wx, double wz, double age, int seed, Dough.Lie lie) {
        if (age < -4.0 || age > MUDDLE_LIE) {
            return;
        }
        double px = -wz;
        double pz = wx;
        double fade = 1.0 - smooth((age - MUDDLE_LIE + 14.0) / 14.0);
        // the user engulfed in a block of dough, bursting into the splash
        if (age < 3.0) {
            double g = smooth((age + 4.0) / 3.0) * (1.0 - smooth((age - 0.5) / 2.5));
            if (g > 0.03) {
                MochiArt.blob(sink, x, y + 1.0, z, wx, 0, wz, 0, 1, 0, 0.85 * g + 0.1, 1.15 * g + 0.1, 0.85 * g + 0.1, 0.45, 0.25, age, seed,
                    MochiArt.MOCHI, 1.0);
            }
        }
        if (age < 0) {
            return;
        }
        // the splash: a column of dough thrown up out of a crown and falling back, drops flung off it on their strings
        if (age < 24.0) {
            double up = Math.sin(Math.PI * Math.min(1.0, age / 14.0));
            double top = 3.8 * up;
            if (top > 0.2 && age < 14.0) {
                MochiArt.tubeBegin();
                for (int k = 0; k <= 12; k++) {
                    double t = k / 12.0;
                    double wob = 0.18 * Math.sin(t * 5.0 + age * 0.6) * t;
                    // (a waist under the drop at its top, as a splash's jet has)
                    double neck = 1.0 - 0.45 * Math.exp(-Math.pow((t - 0.72) / 0.13, 2.0));
                    MochiArt.tubePoint(x + px * wob - wx * 0.4 * t * t, y + top * t, z + pz * wob - wz * 0.4 * t * t, (0.8 - 0.42 * t) * neck * (0.5 + 0.5 * up) * (k == 12 ? 0.4 : 1.0));
                }
                MochiArt.tube(sink, 14, MochiArt.MOCHI, 0.0, 0.0);
            }
            Dough.crown(sink, x, y + 0.05, z, 0, 1, 0, 2.5, age * 0.8, MochiArt.MOCHI, seed + 40);
            Dough.splash(sink, x, y + 0.9, z, 0, 1, 0, 2.2, 14, y, age, 24.0, MochiArt.MOCHI, seed + 41);
            double f = age / 11.0;
            if (f < 1.0) {
                Dough.CREAM.front(sink, x, y + 0.7, z, 0, 1, 0, 0.8 + 3.4 * ease(f), 0.5, 0.8, 0.8 * (1.0 - f) * (1.0 - f), age, seed + 42);
            }
        }
        // the sheet flowing out over the ground, splats of it thrown round
        double spread = smooth((age - 4.0) / 10.0) * fade;
        double reach = muddleReach(age);
        muddleSheet(sink, x, y, z, wx, wz, age, seed, fade, lie);
        for (int k = 0; k < 8 && spread > 0.02; k++) {
            double a = 2 * Math.PI * FireMesh.rand(seed, k + 300);
            double d = 2.6 + 2.2 * FireMesh.rand(seed, k + 310);
            double r = (0.22 + 0.26 * FireMesh.rand(seed, k + 320)) * spread;
            double dx = Math.cos(a) * d + wx * reach * 0.4;
            double dz = Math.sin(a) * d + wz * reach * 0.4;
            Dough.puddle(sink, x + dx, y + lie.at(dx, dz), z + dz, r, 0.09 * spread, Dough.Lie.FLAT, -1.0, age, seed + 330 + k);
        }
    }

    // ------------------------------------------------------------------------------------------------------ Lotus Mochi Combo
    // the reference's Lotus Dough Combo read frame by frame and timed in ticks (next-ai-3.6.3.md G): a ribbon of dough swoops out of the
    // user and curls into a swirl beside them (tick 0 to 4), the swirl balls up (to 12) and flashes white in rings (12), a big donut stands
    // out of the flash (15) ringed in thin shock rings, dough dripping off it, a second flash (31) and its fist punches out into the one
    // aimed at (34), who is thrown high (39), struck in the air three times (57, 67, 78), driven down by a giant fist out of a donut above
    // (87, falling from 96) into the ground (106): a white flash, a flat splat of dough, rocks thrown, a ring rising.

    /** The ribbon lands and curls; the swirl is a ball and flashes; the donut is out of the flash; the flash before the punch. */
    public static final double LOTUS_CURL = 4.0;
    public static final double LOTUS_BALL = 12.0;
    public static final double LOTUS_OPEN = 15.0;
    public static final double LOTUS_CHARGE = 31.0;
    /** The fist out of the donut (the server's blow lands then), the one hit thrown up, the donut gone. */
    public static final int LOTUS_PUNCH = 34;
    public static final int LOTUS_LAUNCH = 39;
    public static final double LOTUS_LIFE = 48.0;
    /**
     * The blows in the air, the giant fist over the body, the fall, the ground: a blow every 6 ticks, each carrying the body {@link
     * #LOTUS_CARRY} ticks across to the next donut.
     */
    public static final int[] LOTUS_AIR = {50, 56, 62, 68};
    public static final int LOTUS_DROP = 69;
    public static final int LOTUS_FALL = 73;
    public static final int LOTUS_GROUND = 82;
    /** How long a blow in the air carries the body, glued to its fist, across to the next donut (ticks). */
    public static final double LOTUS_CARRY = 3.0;
    /**
     * Where the body is after the launch and after each blow in the air (knocked from donut to donut, side to side):
     * across to the user's right, up, ahead, from the ground it stood on (blocks).
     */
    public static final double[][] LOTUS_STATIONS = {
        {0.0, 13.0, 0.0},
        {-3.4, 11.2, 0.5},
        {0.5, 14.4, 0.1},
        {-3.1, 13.6, 0.7},
        {0.4, 14.8, 0.0},
    };
    /** How high the one hit is thrown (blocks over the ground it stood on), how long the rise takes. */
    public static final double LOTUS_HIGH = 13.0;
    public static final double LOTUS_RISE = 10.0;
    /** The donut's outer radius (the reference's is about twice the user's height across) and where it stands from the user. */
    public static final double LOTUS_DONUT = 1.95;
    public static final double LOTUS_LEFT = 2.8;
    public static final double LOTUS_AHEAD = 0.9;
    /** An air blow's donut, how long before its blow it forms and how long after it it goes; the giant fist's donut and its life (from the
     * drop), the ground's life. */
    public static final double LOTUS_AIR_DONUT = 1.15;
    public static final double LOTUS_AIR_EARLY = 6.0;
    public static final double LOTUS_AIR_LIFE = 11.0;
    public static final double LOTUS_SLAM_DONUT = 2.3;
    public static final double LOTUS_SLAM_LIFE = 30.0;
    public static final double LOTUS_GROUND_LIFE = 40.0;

    /**
     * Where the one the Lotus combo hit is {@code age} ticks into the combo, from the ground it stood on, the user having faced (wx, wz)
     * (flat, unit) (the server moves the body so: server/MochiMoves.Juggled): on the ground to the launch, thrown up to the first station
     * in {@link #LOTUS_RISE} ticks; each blow in the air carries it, glued to the fist, fast across to the next station
     * ({@link #LOTUS_STATIONS}, in {@link #LOTUS_CARRY} ticks), where it hangs, sinking a little, until the next; driven down from
     * {@link #LOTUS_FALL} into the ground at {@link #LOTUS_GROUND} (faster and faster); into out (x, y, z).
     */
    public static double[] lotusBody(double age, double wx, double wz, double[] out) {
        double a;
        double y;
        double f;
        if (age <= LOTUS_LAUNCH || age >= LOTUS_GROUND) {
            a = 0.0;
            y = 0.0;
            f = 0.0;
        } else if (age < LOTUS_AIR[0]) {
            double[] s0 = LOTUS_STATIONS[0];
            double u = ease((age - LOTUS_LAUNCH) / LOTUS_RISE);
            a = s0[0] * u;
            y = s0[1] * u;
            f = s0[2] * u;
        } else {
            int i = LOTUS_AIR.length - 1;
            while (i > 0 && age < LOTUS_AIR[i]) {
                i--;
            }
            double[] from = LOTUS_STATIONS[i];
            double[] to = LOTUS_STATIONS[i + 1];
            double u = ease((age - LOTUS_AIR[i]) / LOTUS_CARRY);
            double hang = Math.max(0.0, age - LOTUS_AIR[i] - LOTUS_CARRY);
            a = from[0] + (to[0] - from[0]) * u;
            y = from[1] + (to[1] - from[1]) * u - 0.04 * hang * hang;
            f = from[2] + (to[2] - from[2]) * u;
            if (age > LOTUS_FALL) {
                double fall = (age - LOTUS_FALL) / (LOTUS_GROUND - LOTUS_FALL);
                y = y * (1.0 - fall * fall);
            }
        }
        // across (the right of the way faced: (-wz, wx)), up, ahead
        out[0] = -wz * a + wx * f;
        out[1] = y;
        out[2] = wx * a + wz * f;
        return out;
    }

    /** How high over the ground it stood on the one the Lotus combo hit is at {@code age} ticks in (as {@link #lotusBody}). */
    public static double lotusHeight(double age) {
        return lotusBody(age, 0, 1, new double[3])[1];
    }

    /**
     * Where the donut of the Lotus combo's blow {@code i} in the air stands, from the ground the body stood on, the user having faced
     * (wx, wz): beyond the body's station, on the side it is struck from (its fist drives the body on to the next station); into out (x,
     * y, z, then the way its fist strikes, unit).
     */
    public static double[] lotusDonut(int i, double wx, double wz, double[] out) {
        double[] from = LOTUS_STATIONS[i];
        double[] to = LOTUS_STATIONS[i + 1];
        double da = to[0] - from[0];
        double dy = to[1] - from[1];
        double df = to[2] - from[2];
        double dl = Math.max(1.0E-6, Math.sqrt(da * da + dy * dy + df * df));
        da /= dl;
        dy /= dl;
        df /= dl;
        double back = 2.3;
        double a = from[0] - da * back;
        double y = from[1] + 0.9 - dy * back;
        double f = from[2] - df * back;
        out[0] = -wz * a + wx * f;
        out[1] = y;
        out[2] = wx * a + wz * f;
        out[3] = -wz * da + wx * df;
        out[4] = dy;
        out[5] = wx * da + wz * df;
        return out;
    }

    /**
     * Where the Lotus donut stands from its user's feet, the user facing (wx, wz) (flat, unit): to their left, a little ahead, its
     * bottom on the ground; into out (x, y, z).
     */
    public static double[] lotusAt(double wx, double wz, double[] out) {
        // the left of (wx, wz) seen from above: (wz, -wx)
        out[0] = wz * LOTUS_LEFT + wx * LOTUS_AHEAD;
        out[1] = LOTUS_DONUT + 0.05;
        out[2] = -wx * LOTUS_LEFT + wz * LOTUS_AHEAD;
        return out;
    }

    /**
     * Lotus Mochi Combo (C), the user's part: from the user's hand (hx, hy, hz) the ribbon, the swirl, the flashes and the donut at
     * (dx, dy, dz) facing (wx, wz) (flat, unit; the user's look), its fist punching onto (tx, ty, tz) at {@link #LOTUS_PUNCH};
     * {@code ground} the height of the ground under the donut; {@code age} ticks in.
     */
    public static void lotus(FireMesh.Sink sink, double hx, double hy, double hz, double dx, double dy, double dz, double wx, double wz,
                             double tx, double ty, double tz, double ground, double age, boolean coat, int seed) {
        if (age < 0 || age > LOTUS_LIFE) {
            return;
        }
        // the plane the donut stands in: across (sx, 0, sz) and up
        double sx = -wz;
        double sz = wx;
        // ---- the ribbon: out of the hand in an arc over to the donut's place, its head racing ahead of its tail, then winding round
        // that place into a swirl that tightens and fattens into a ball (the reference's frames 18 to 28)
        if (age < LOTUS_BALL + 1) {
            ribbon(sink, hx, hy, hz, dx, dy, dz, sx, sz, wx, wz, age, seed);
        }
        // ---- the flash out of the ball: a white burst, thin rings of shock round it (frame 30)
        if (age >= LOTUS_BALL - 1 && age < LOTUS_OPEN + 5) {
            double f = (age - LOTUS_BALL + 1) / 9.0;
            double fade = 1.0 - smooth(f);
            MochiArt.glow(sink, dx, dy, dz, LOTUS_DONUT * (1.1 + 0.6 * ease(f * 2.0)), 0xFFFFFF, 0.95 * fade);
            shockRings(sink, dx, dy, dz, wx, wz, LOTUS_DONUT * (1.0 + 1.6 * ease(f)), 0.75 * fade, seed);
        }
        // ---- the donut (frames 33 to 57): out of the flash with a spring, dripping, rings of shock pulsing out round it; it slumps
        // away after the punch
        double form = smooth((age - LOTUS_OPEN + 2.0) / 3.0) * (1.0 - smooth((age - LOTUS_LIFE + 6.0) / 6.0));
        if (form > 0.02) {
            double out = 0.0;
            double fx = dx;
            double fy = dy;
            double fz = dz;
            if (age >= LOTUS_PUNCH - 1.0 && age < LOTUS_LIFE - 4.0) {
                // the punch: out in a tick and a half, held, drawn back (frames 53 to 58)
                double pa = age - (LOTUS_PUNCH - 1.0);
                out = pa < 1.5 ? ease(pa / 1.5) : pa < 5.0 ? 1.0 : 1.0 - smooth((pa - 5.0) / 4.0);
                fx = dx + (tx - dx) * out;
                fy = dy + (ty - dy) * out;
                fz = dz + (tz - dz) * out;
            }
            double ax = wx;
            double ay = 0.0;
            double az = wz;
            if (out > 0.02) {
                // the donut turns to throw the punch where it goes
                double ux = tx - dx;
                double uy = ty - dy;
                double uz = tz - dz;
                double ul = Math.max(1.0E-6, Math.sqrt(ux * ux + uy * uy + uz * uz));
                double turn = Math.min(1.0, out * 1.5);
                ax = wx + (ux / ul - wx) * turn;
                ay = uy / ul * turn;
                az = wz + (uz / ul - wz) * turn;
                double al = Math.max(1.0E-6, Math.sqrt(ax * ax + ay * ay + az * az));
                ax /= al;
                ay /= al;
                az /= al;
            }
            donut(sink, dx, dy, dz, ax, ay, az, LOTUS_DONUT, form, 0.0, 3, out > 0.02 ? out : 0.0, fx, fy, fz, coat, age, seed, false);
            // dough dripping off its underside and splatting on the ground under it (frames 36 to 48)
            drops(sink, dx, dy, dz, sx, sz, ground, form, age, seed);
            if (age > LOTUS_OPEN && age < LOTUS_CHARGE + 2) {
                // rings of shock pulsing out of it, one every five ticks
                for (int k = 0; k < 3; k++) {
                    double ra = (age - LOTUS_OPEN + k * 5.0) % 15.0 / 15.0;
                    shockRings(sink, dx, dy, dz, wx, wz, LOTUS_DONUT * (1.15 + 1.1 * ra), 0.5 * (1.0 - ra) * form, seed + k * 17);
                }
            }
        }
        // ---- the flash before the punch, the blow's own burst at the fist (frames 51 and 53)
        if (age >= LOTUS_CHARGE && age < LOTUS_PUNCH + 4) {
            double f = (age - LOTUS_CHARGE) / (LOTUS_PUNCH + 4 - LOTUS_CHARGE);
            double fade = Math.sin(Math.PI * Math.min(1.0, f * 1.4));
            MochiArt.glow(sink, dx, dy, dz, LOTUS_DONUT * (1.5 + 0.8 * f), 0xFFFFFF, 0.9 * fade);
            shockRings(sink, dx, dy, dz, wx, wz, LOTUS_DONUT * (1.3 + 1.4 * f), 0.7 * fade, seed + 91);
        }
        if (age >= LOTUS_PUNCH && age < LOTUS_PUNCH + 6) {
            double f = (age - LOTUS_PUNCH) / 6.0;
            MochiArt.glow(sink, tx, ty, tz, 1.1 + 1.2 * ease(f), 0xFFFFFF, 0.9 * (1.0 - f));
            shockRings(sink, tx, ty, tz, wx, wz, 0.8 + 2.2 * ease(f), 0.6 * (1.0 - f), seed + 7);
        }
    }

    /**
     * The Lotus ribbon (the reference's frames 18 to 28): a comet of dough out of the hand, thrown high and swooping down onto the donut's
     * place (its head thick, its tail thinning out behind), then winding round that place into a swirl that tightens and fattens into a
     * ball.
     */
    static void ribbon(FireMesh.Sink sink, double hx, double hy, double hz, double dx, double dy, double dz, double sx, double sz, double wx,
                       double wz, double age, int seed) {
        int n = 26;
        double fly = ease(age / LOTUS_CURL);
        double wind = clamp((age - LOTUS_CURL * 0.6) / (LOTUS_BALL - LOTUS_CURL * 0.6));
        // the throw's curve: up out of the hand, high over, down onto the place
        double p1x = hx + (dx - hx) * 0.15;
        double p1y = hy + 3.6;
        double p1z = hz + (dz - hz) * 0.15;
        double p2x = dx + (dx - hx) * 0.25;
        double p2y = dy + 3.2;
        double p2z = dz + (dz - hz) * 0.25;
        MochiArt.tubeBegin();
        for (int k = 0; k <= n; k++) {
            double t = k / (double) n;
            double u = clamp(fly - (1.0 - t) * 0.5 * (1.0 - wind));
            double a = 1.0 - u;
            double ax = a * a * a * hx + 3 * a * a * u * p1x + 3 * a * u * u * p2x + u * u * u * dx;
            double ay = a * a * a * hy + 3 * a * a * u * p1y + 3 * a * u * u * p2y + u * u * u * dy;
            double az = a * a * a * hz + 3 * a * a * u * p1z + 3 * a * u * u * p2z + u * u * u * dz;
            // round the donut's place in its plane: the swirl tightening as it winds (the head the innermost)
            double turn = 2 * Math.PI * (1.4 * t + 1.3 * wind) + 0.3 * FireMesh.rand(seed, 3);
            double r = LOTUS_DONUT * (1.25 - 0.6 * t) * (1.0 - 0.5 * wind);
            double cx = dx + sx * Math.cos(turn) * r + wx * 0.15 * Math.sin(turn * 1.3);
            double cy = dy + Math.sin(turn) * r;
            double cz = dz + sz * Math.cos(turn) * r + wz * 0.15 * Math.sin(turn * 1.3);
            double curl = smooth((fly - 0.7) / 0.3) * smooth(t * 1.4 + wind);
            double thick = (0.035 + 0.27 * Math.pow(t, 1.3)) * (1.0 + 1.4 * wind);
            MochiArt.tubePoint(ax + (cx - ax) * curl, ay + (cy - ay) * curl, az + (cz - az) * curl, thick);
        }
        MochiArt.tube(sink, 12, MochiArt.MOCHI, 0.0, 0.0);
        // the ball swelling in the swirl's heart as it winds tight
        double ball = smooth((age - LOTUS_CURL) / (LOTUS_BALL - LOTUS_CURL));
        if (ball > 0.02) {
            MochiArt.blob(sink, dx, dy, dz, wx, 0, wz, 0, 1, 0, LOTUS_DONUT * 0.85 * ball, LOTUS_DONUT * 0.8 * ball, LOTUS_DONUT * 0.85 * ball,
                0.9, 0.2, age, seed, MochiArt.MOCHI, 1.0);
        }
        // spatters flung off the ribbon's head as it whips round
        if (age > 2 && age < LOTUS_BALL) {
            for (int k = 0; k < 4; k++) {
                double t = (age * 0.3 + k * 0.25) % 1.0;
                double a = 2 * Math.PI * FireMesh.rand(seed + (int) age, k);
                double d = LOTUS_DONUT * (1.0 + 1.4 * t);
                MochiArt.ball(sink, dx + sx * Math.cos(a) * d, dy + Math.sin(a) * d - 1.2 * t * t, dz + sz * Math.cos(a) * d, 0.09 * (1.0 - t) + 0.03,
                    sx * Math.cos(a), Math.sin(a), sz * Math.cos(a), 1.5, 0.0, age, seed + k, MochiArt.MOCHI);
            }
        }
    }

    /**
     * The one the Lotus fist hit thrown up (the reference's frames 59 to 75): a white burst and splat where they left the ground
     * ({@code ground}), white streaks under them as they rise from (x, y, z) (their feet now); {@code age} ticks from the launch.
     */
    public static void lotusRise(FireMesh.Sink sink, double x, double y, double z, double ground, double age, int seed) {
        if (age < 0 || age > LOTUS_RISE + 8) {
            return;
        }
        if (age < 7) {
            double f = age / 7.0;
            MochiArt.glow(sink, x, ground + 0.6, z, 1.2 + 1.6 * f, 0xFFFFFF, 0.8 * (1.0 - f));
            FireMesh.ring(sink, x, ground + 0.15, z, 0, 1, 0, 0.8 + 3.0 * ease(f), 0.15, 0.1, 0xFFFFFF, 0.7 * (1.0 - f));
        }
        if (age < LOTUS_RISE + 2) {
            double fade = 1.0 - smooth((age - LOTUS_RISE + 2.0) / 4.0);
            for (int k = 0; k < 6; k++) {
                double a = 2 * Math.PI * (k + FireMesh.rand(seed, k + 80)) / 6.0;
                double r = 0.45 + 0.35 * FireMesh.rand(seed, k + 90);
                double len = Math.min(y - ground + 0.5, 3.0 + 2.5 * FireMesh.rand(seed, k + 100));
                FireMesh.streak(sink, x + Math.cos(a) * r, y - 0.2, z + Math.sin(a) * r, 0, -1, 0, len, 0.05, 0xFFFFFF, 0.75 * fade);
            }
        }
        // dough left on the ground where they stood, and a few rocks
        double stay = 1.0 - smooth((age - LOTUS_RISE - 2.0) / 6.0);
        MochiArt.blob(sink, x, ground + 0.05, z, 1, 0, 0, 0, 1, 0, 1.1 * ease(age / 3.0), 0.08 * stay, 0.9 * ease(age / 3.0), 0.8, 0.35, age, seed,
            MochiArt.MOCHI, 1.0);
        double[] t = new double[4];
        for (int k = 0; k < 6; k++) {
            com.hexhaki.piece.ironfist.IronArt.thrown(k, seed + 500, 3.0, 0.35, age, t);
            if (t[1] < -0.2) {
                continue;
            }
            com.hexhaki.piece.ironfist.IronArt.chunk(sink, x + t[0], ground + 0.2 + t[1], z + t[2], 0.25 + 0.25 * FireMesh.rand(seed, k + 260), t[3],
                seed + k, stay);
        }
    }

    /**
     * Thin translucent rings of shock round (x, y, z) at {@code radius} (the reference's spherical arcs of light round its donut): three
     * great circles at their own tilts, facing about the way (wx, wz).
     */
    static void shockRings(FireMesh.Sink sink, double x, double y, double z, double wx, double wz, double radius, double alpha, int seed) {
        if (alpha < 0.02) {
            return;
        }
        for (int k = 0; k < 3; k++) {
            double a = 2 * Math.PI * FireMesh.rand(seed, k + 40);
            double tilt = 0.35 + 0.5 * FireMesh.rand(seed, k + 50);
            double nx = wx + Math.cos(a) * tilt;
            double ny = Math.sin(a) * tilt;
            double nz = wz + Math.sin(a) * tilt * 0.6;
            double nl = Math.max(1.0E-6, Math.sqrt(nx * nx + ny * ny + nz * nz));
            FireMesh.ring(sink, x, y, z, nx / nl, ny / nl, nz / nl, radius * (0.92 + 0.12 * k), 0.035 * radius, 0.0, 0xFFFFFF, alpha * (1.0 - 0.2 * k));
        }
    }

    /** Dough dripping off a donut at (x, y, z) and splatting on the ground ({@code ground} high) under it. */
    static void drops(FireMesh.Sink sink, double x, double y, double z, double sx, double sz, double ground, double form, double age, int seed) {
        if (form < 0.6) {
            return;
        }
        for (int k = 0; k < 3; k++) {
            double side = (FireMesh.rand(seed, k + 70) - 0.5) * LOTUS_DONUT * 1.2;
            double t = (age * 0.09 + k * 0.33) % 1.0;
            double top = y - LOTUS_DONUT * 0.8;
            double h = top - (top - ground) * t * t;
            MochiArt.ball(sink, x + sx * side, h, z + sz * side, 0.11, 0, 1, 0, 1.0 + 1.2 * t, 0.0, age, seed + k, MochiArt.MOCHI);
            // its splat below, flattened, spreading a little
            double spread = 0.35 + 0.15 * k;
            MochiArt.blob(sink, x + sx * side * 1.2, ground + 0.03, z + sz * side * 1.2, 1, 0, 0, 0, 1, 0, spread, 0.04, spread * 0.8, 0.7, 0.3, age,
                seed + 20 + k, MochiArt.MOCHI, 1.0);
        }
    }

    /**
     * A Lotus blow in the air: a donut puffing up at (x, y, z) beyond the body, its hole to the way its fist strikes (wx, wy, wz)
     * (unit); its fist punches out onto the body's middle (bx, by, bz) at the blow ({@code age} 0) and stays glued to it as it carries it
     * on, its arm stretching, then snaps back; a white burst and shock rings where it strikes; {@code age} ticks from the blow (from
     * -{@link #LOTUS_AIR_EARLY}).
     */
    public static void lotusChain(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double bx, double by, double bz,
                                  double age, boolean coat, int seed) {
        if (age < -LOTUS_AIR_EARLY || age > LOTUS_AIR_LIFE) {
            return;
        }
        double form = smooth((age + LOTUS_AIR_EARLY) / 3.0) * (1.0 - smooth((age - LOTUS_AIR_LIFE + 4.0) / 4.0));
        // out of the hole onto the body in the tick before the blow, glued to it through the carry, back into the hole after
        double out = age < -1.0 ? 0.0 : age < 0.0 ? ease(age + 1.0) : age < LOTUS_CARRY + 0.5 ? 1.0 : 1.0 - smooth((age - LOTUS_CARRY - 0.5) / 2.5);
        donut(sink, x, y, z, wx, wy, wz, LOTUS_AIR_DONUT, form, 0.0, 0, out > 0.02 ? out : 0.0, x + (bx - x) * out, y + (by - y) * out, z + (bz - z) * out,
            coat, age, seed, false);
        if (age >= 0.0 && age < 7.0) {
            double f = age / 7.0;
            MochiArt.glow(sink, bx, by, bz, 0.9 + 1.0 * ease(f), 0xFFFFFF, 0.85 * (1.0 - f));
            shockRings(sink, bx, by, bz, wx, wz, 0.7 + 1.6 * ease(f), 0.6 * (1.0 - f), seed + 3);
        }
        // white streaks of the body's flight behind it while it is carried
        if (age >= 0.0 && age < LOTUS_CARRY + 1.0) {
            double fade = 1.0 - age / (LOTUS_CARRY + 1.0);
            for (int k = 0; k < 4; k++) {
                double ox = (FireMesh.rand(seed, k + 30) - 0.5) * 0.8;
                double oy = (FireMesh.rand(seed, k + 40) - 0.5) * 1.0;
                FireMesh.streak(sink, bx + ox, by + oy, bz + ox * 0.5, -wx, -wy, -wz, 1.6 + 1.2 * FireMesh.rand(seed, k + 50), 0.04, 0xFFFFFF, 0.7 * fade);
            }
        }
    }

    /**
     * The Lotus slam (the reference's frames 111 to 128): a big donut forming {@code top} over the body (fixed where it formed: (x, top,
     * z)), its giant fist driving down onto the body at (bx, by, bz) as it falls, white streaks of the fall; {@code age} ticks from the
     * drop ({@link #LOTUS_DROP}); {@code ground} the ground's height under it.
     */
    public static void lotusSlam(FireMesh.Sink sink, double x, double top, double z, double bx, double by, double bz, double ground, double age,
                                 boolean coat, int seed) {
        if (age < 0 || age > LOTUS_SLAM_LIFE) {
            return;
        }
        double form = smooth((age + 1.0) / 4.0) * (1.0 - smooth((age - LOTUS_SLAM_LIFE + 6.0) / 6.0));
        double fall = LOTUS_FALL - LOTUS_DROP;
        double hit = LOTUS_GROUND - LOTUS_DROP;
        // the fist: down onto the body's head before the fall, riding it down, buried in the ground at the slam, drawn back after
        double reach;
        double headY = by + 1.9;
        if (age < 4.0) {
            reach = (top - headY) * ease(age / 4.0);
        } else if (age < hit + 1.0) {
            reach = top - Math.max(ground + 0.2, headY);
        } else {
            // the reference shows no arm once the ground is struck: drawn back up fast
            reach = (top - ground - 0.2) * (1.0 - smooth((age - hit - 1.0) / 4.0));
        }
        double end = top - Math.max(0.3, reach);
        donut(sink, x, top, z, 0, -1, 0, LOTUS_SLAM_DONUT, form, 0.0, 2, reach > 0.3 ? 1.0 : 0.0, x + (bx - x) * Math.min(1.0, age / 4.0), end,
            z + (bz - z) * Math.min(1.0, age / 4.0), coat, age, seed, false);
        // the fall's white streaks, up from the body (the reference's frames 126 to 128)
        if (age >= fall && age < hit + 1.0) {
            for (int k = 0; k < 6; k++) {
                double a = 2 * Math.PI * (k + FireMesh.rand(seed, k + 80)) / 6.0;
                double r = 0.5 + 0.4 * FireMesh.rand(seed, k + 90);
                FireMesh.streak(sink, bx + Math.cos(a) * r, by + 2.0, bz + Math.sin(a) * r, 0, 1, 0, 2.5 + 2.0 * FireMesh.rand(seed, k + 100), 0.04,
                    0xFFFFFF, 0.7);
            }
        }
    }

    /**
     * The Lotus slam's ground (the reference's frames 130 to 161): where the body lands (x, y, z) (on the ground): a white flash, a flat
     * splat of dough spreading, rocks of the ground thrown up and falling round it, a white ring rising and widening; {@code age} ticks in.
     */
    public static void lotusGround(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0 || age > LOTUS_GROUND_LIFE) {
            return;
        }
        if (age < 5.0) {
            double f = age / 5.0;
            MochiArt.glow(sink, x, y + 0.8, z, 2.6 + 2.0 * f, 0xFFFFFF, 0.95 * (1.0 - f));
        }
        // the splat: flat, wide, lumpy, spreading fast and sinking away at its end
        double spread = ease(age / 4.0);
        double sink0 = 1.0 - smooth((age - LOTUS_GROUND_LIFE + 10.0) / 10.0);
        if (sink0 > 0.02) {
            MochiArt.blob(sink, x, y + 0.08, z, 1, 0, 0, 0, 1, 0, 2.3 * spread, 0.28 * sink0, 2.0 * spread, 0.85, 0.35, age, seed, MochiArt.MOCHI, 1.0);
            for (int k = 0; k < 7; k++) {
                double a = 2 * Math.PI * (k + FireMesh.rand(seed, k)) / 7.0;
                double d = (2.0 + 1.2 * FireMesh.rand(seed, k + 10)) * spread;
                double r = (0.35 + 0.3 * FireMesh.rand(seed, k + 20)) * sink0;
                MochiArt.blob(sink, x + Math.cos(a) * d, y + 0.05, z + Math.sin(a) * d, Math.cos(a), 0, Math.sin(a), 0, 1, 0, r * 1.6, 0.1 * sink0, r, 0.8,
                    0.3, age, seed + k, MochiArt.MOCHI, 1.0);
            }
        }
        // rocks of the ground thrown up round it, tumbling and falling back
        double alpha = Math.min(1.0, (LOTUS_GROUND_LIFE - age) / 8.0);
        double[] t = new double[4];
        for (int k = 0; k < 14; k++) {
            com.hexhaki.piece.ironfist.IronArt.thrown(k, seed + 300, 5.5, 0.45, age, t);
            if (t[1] < -0.2) {
                continue;
            }
            com.hexhaki.piece.ironfist.IronArt.chunk(sink, x + t[0] * 1.0 + Math.cos(k) * 1.6, y + 0.3 + t[1], z + t[2] + Math.sin(k) * 1.6,
                0.35 + 0.45 * FireMesh.rand(seed, k + 240), t[3], seed + k, alpha);
        }
        // the ring rising and widening over it (frames 138 to 146)
        if (age >= 2.0 && age < 18.0) {
            double f = (age - 2.0) / 16.0;
            FireMesh.ring(sink, x, y + 0.4 + 2.2 * ease(f), z, 0, 1, 0, 2.4 + 3.4 * ease(f), 0.18, 0.12, 0xFFFFFF, 0.75 * (1.0 - f));
        }
    }

    // ------------------------------------------------------------------------------------------------------ Chestnut Mochi
    // A comet of dough flung straight up out of the hand curls into a swirl high over the user, balls up and flashes (to CHESTNUT_FORM), and
    // a spiked disc (Haki black with Armament, white without) hangs there tilted toward the aim, kicking back as it fires a spike at the
    // nearest foe every CHESTNUT_EVERY ticks for CHESTNUT_FIRE ticks; then it turns white, falls flat onto the user and splats into a
    // puddle round their feet (CHESTNUT_FALL).

    /** The forming, the firing, the fall and splat (ticks). */
    public static final double CHESTNUT_FORM = 15.0;
    public static final double CHESTNUT_FIRE = 120.0;
    public static final double CHESTNUT_FALL = 30.0;
    /** How high over the user's head the disc hangs. */
    public static final double CHESTNUT_HIGH = 4.2;

    /**
     * Chestnut Mochi (V): the disc at (x, y, z) over its user, the hand (hx, hy, hz) the comet leaves from, the aim (ax, az) (flat) it
     * tilts toward, {@code ground} the height of the ground under the user; {@code age} ticks from the cast, {@code ended} ticks since it
     * stopped firing (negative: still firing), {@code fired} ticks since its last spike.
     */
    public static void chestnut(FireMesh.Sink sink, double x, double y, double z, double hx, double hy, double hz, double ax, double az,
                                double ground, double age, double ended, double fired, boolean coat, int seed) {
        if (age < 0) {
            return;
        }
        double al = Math.max(1.0E-6, Math.hypot(ax, az));
        ax /= al;
        az /= al;
        double px = -az;
        double pz = ax;
        // ---- the comet up out of the hand (frames 17 to 21), curling into a swirl at the top, balling up (24 to 28)
        // (not on its very first frame: its points all at the hand, a tube with no length)
        if (age < CHESTNUT_FORM - 2.0 && age > 0.2) {
            double fly = ease(age / 5.0);
            double wind = clamp((age - 3.0) / 7.0);
            MochiArt.tubeBegin();
            int n = 20;
            for (int k = 0; k <= n; k++) {
                double t = k / (double) n;
                double u = clamp(fly - (1.0 - t) * 0.5 * (1.0 - wind));
                double cx = hx + (x - hx) * u + px * Math.sin(Math.PI * u) * 0.8;
                double cy = hy + (y - hy) * u;
                double cz = hz + (z - hz) * u + pz * Math.sin(Math.PI * u) * 0.8;
                double turn = 2 * Math.PI * (1.3 * t + 1.4 * wind);
                double r = 1.0 * (1.2 - 0.6 * t) * (1.0 - 0.6 * wind);
                double sx = x + Math.cos(turn) * r * px + Math.sin(turn) * r * ax * 0.4;
                double sy = y + Math.sin(turn) * r * 0.8;
                double sz = z + Math.cos(turn) * r * pz + Math.sin(turn) * r * az * 0.4;
                double curl = smooth((fly - 0.75) / 0.25) * smooth(t * 1.5 + wind);
                MochiArt.tubePoint(cx + (sx - cx) * curl, cy + (sy - cy) * curl, cz + (sz - cz) * curl, (0.03 + 0.22 * Math.pow(t, 1.3)) * (1.0 + wind));
            }
            MochiArt.tube(sink, 10, MochiArt.MOCHI, 0.0, 0.0);
            double ball = smooth((age - 5.0) / 6.0);
            if (ball > 0.02) {
                Dough.toast(sink, x, y, z, 0.85 * ball, 0, 1, 0, 0.96, 0.0, 0.0, age, seed);
            }
        }
        // ---- the flash out of the ball as the spikes break out of it, a wave of air off it
        if (age >= CHESTNUT_FORM - 4.0 && age < CHESTNUT_FORM + 6.0) {
            double f = (age - CHESTNUT_FORM + 4.0) / 10.0;
            Dough.CREAM.flare(sink, x, y, z, 1.4 + 1.2 * ease(f), 7.5, 0.95 * (1.0 - smooth(f)));
            Dough.CREAM.front(sink, x, y, z, ax * 0.7, 0.7, az * 0.7, 0.8 + 2.4 * ease(f), 0.3, 0.8, 0.9 * (1.0 - f) * (1.0 - f), age, seed + 5);
            Dough.splash(sink, x, y, z, 0, 1, 0, 1.3, 8, Double.NaN, age - CHESTNUT_FORM + 4.0, 10.0, MochiArt.MOCHI, seed + 6);
        }
        // ---- the disc (frames 36 to 186) and its end (190 to 212)
        double form = smooth((age - CHESTNUT_FORM + 3.0) / 3.0);
        if (form < 0.02) {
            return;
        }
        boolean over = ended >= 0;
        double white = over ? smooth(ended / 4.0) : 0.0;
        double flat = over ? smooth((ended - 2.0) / 4.0) : 0.0;
        double fall = over ? clamp((ended - 4.0) / 8.0) : 0.0;
        double cy = y - (y - ground - 0.3) * fall * fall;
        if (fall >= 1.0) {
            // ---- splatted round the user's feet: a puddle, droplets, a faint ring; sinking away
            double sp = ended - 12.0;
            double stay = 1.0 - smooth((sp - CHESTNUT_FALL + 22.0) / 10.0);
            if (stay > 0.02) {
                Dough.puddle(sink, x, ground, z, 1.9 * ease(sp / 3.0) * (0.6 + 0.4 * stay), 0.2 * stay, Dough.Lie.FLAT, sp, age, seed + 7);
            }
            if (sp < SPLAT_LIFE) {
                Dough.slap(sink, x, ground + 0.15, z, 0, 1, 0, 1.7, ground, sp, SPLAT_LIFE, MochiArt.MOCHI, seed + 9);
            }
            return;
        }
        // its axis: tilted half way between the aim and straight down (the reference's disc, seen tilted), laid flat as it falls
        double tx = ax * 0.7 * (1.0 - flat);
        double ty = -0.7 - 0.3 * flat;
        double tz = az * 0.7 * (1.0 - flat);
        double tl = Math.sqrt(tx * tx + ty * ty + tz * tz);
        tx /= tl;
        ty /= tl;
        tz /= tl;
        double kick = !over && fired < 3 ? 0.12 * (1.0 - fired / 3.0) : 0.0;
        double dx = x - tx * kick;
        double dy = cy - ty * kick;
        double dz = z - tz * kick;
        int[] bands = coat && white < 0.5 ? MochiArt.HAKI : MochiArt.MOCHI;
        double s = springy(form) * form;
        double big = CHESTNUT_DONUT * s;
        double ring = big * (1.0 - DONUT_THICK);
        double thick = big * DONUT_THICK;
        double spin = age * 0.05;
        MochiArt.donut(sink, dx, dy, dz, tx, ty, tz, ring, thick, DONUT_LUMP * 0.6, spin, 0, age, seed, bands);
        // the spikes: all round its rim and out of both its faces, turning with it
        double[] b = B;
        FireMesh.basis(tx, ty, tz, b);
        for (int k = 0; k < CHESTNUT_SPIKES; k++) {
            double a = spin + 2 * Math.PI * k / CHESTNUT_SPIKES;
            double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a);
            double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
            double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
            double rb = ring + thick * 0.7;
            double len = thick * (1.2 + 0.5 * FireMesh.rand(seed, k)) * s;
            MochiArt.cone(sink, dx + ox * rb, dy + oy * rb, dz + oz * rb, dx + ox * (rb + len), dy + oy * (rb + len), dz + oz * (rb + len), thick * 0.3,
                bands);
            if (k % 2 == 0) {
                for (int f = -1; f <= 1; f += 2) {
                    double fx = dx + ox * ring + tx * thick * 0.6 * f;
                    double fy = dy + oy * ring + ty * thick * 0.6 * f;
                    double fz = dz + oz * ring + tz * thick * 0.6 * f;
                    double l = thick * 0.95 * s;
                    MochiArt.cone(sink, fx, fy, fz, fx + (tx * f + ox * 0.35) * l, fy + (ty * f + oy * 0.35) * l, fz + (tz * f + oz * 0.35) * l,
                        thick * 0.24, bands);
                }
            }
        }
        // each shot: the air it breaks out of the disc's middle
        if (!over && fired < 5.0) {
            double f = fired / 5.0;
            Dough.CREAM.front(sink, dx + tx * big * (0.3 + f), dy + ty * big * (0.3 + f), dz + tz * big * (0.3 + f), tx, ty, tz, big * (0.35 + 0.9 * ease(f)), 0.16, 1.0, 0.9 * (1.0 - f) * (1.0 - f),
                age, seed + 12);
            Dough.CREAM.flare(sink, dx + tx * big * 0.3, dy + ty * big * 0.3, dz + tz * big * 0.3, 0.7, 7.5, 0.8 * (1.0 - f) * (1.0 - f));
        }
    }

    /**
     * Where Chestnut Mochi's disc hangs from its user's feet, facing {@code yawDegrees} (the game's yaw), {@code height} tall: high over
     * their head, a little behind; into out (x, y, z).
     */
    public static double[] chestnutOffset(double yawDegrees, double height, double[] out) {
        double y = Math.toRadians(yawDegrees);
        double fx = -Math.sin(y);
        double fz = Math.cos(y);
        out[0] = -fx * 0.4;
        out[1] = height + CHESTNUT_HIGH;
        out[2] = -fz * 0.4;
        return out;
    }

    /** Chestnut Mochi's disc and its spikes round the rim. */
    public static final double CHESTNUT_DONUT = 1.15;
    static final int CHESTNUT_SPIKES = 14;

    /** A Chestnut spike's flight (ticks), then its strike. */
    public static final double SPIKE_LIFE = 8.0;

    /**
     * A spike shot from (fx, fy, fz) onto (tx, ty, tz), {@code age} ticks in: there in two ticks, the air it cut closing behind it; where it
     * strikes, sparks thrown back the way it came and a splash of dough.
     */
    public static void spike(FireMesh.Sink sink, double fx, double fy, double fz, double tx, double ty, double tz, double age) {
        if (age < 0 || age > SPIKE_LIFE) {
            return;
        }
        double dx = tx - fx;
        double dy = ty - fy;
        double dz = tz - fz;
        double dl = Math.max(1.0E-6, Math.sqrt(dx * dx + dy * dy + dz * dz));
        double ux = dx / dl;
        double uy = dy / dl;
        double uz = dz / dl;
        double t = Math.min(1.0, age / 2.0);
        // the cut in the air: from behind the spike back toward the disc, its tail running after it
        double back = smooth((age - 1.0) / 4.0);
        if (back < 1.0) {
            Dough.CREAM.streak(sink, fx + dx * t * back, fy + dy * t * back, fz + dz * t * back, fx + dx * t, fy + dy * t, fz + dz * t, 0.09 * (1.0 - back), 7.0, 0.8 * (1.0 - back));
        }
        if (age < 2.5) {
            double hx = fx + dx * t;
            double hy = fy + dy * t;
            double hz = fz + dz * t;
            double len = 0.9;
            MochiArt.cone(sink, hx - ux * len, hy - uy * len, hz - uz * len, hx, hy, hz, 0.13, MochiArt.HAKI);
        }
        if (age >= 1.8) {
            double f = (age - 1.8) / (SPIKE_LIFE - 1.8);
            double since = age - 1.8;
            Dough.CREAM.flare(sink, tx, ty, tz, 0.9 + 0.5 * f, 7.8, 0.9 * (1.0 - f) * (1.0 - f));
            Dough.CREAM.front(sink, tx, ty, tz, ux, uy, uz, 0.25 + 0.9 * ease(f), 0.14, 0.6, 0.8 * (1.0 - f) * (1.0 - f), age, 3);
            Dough.CREAM.sparks(sink, tx, ty, tz, 10, 1.1, 0.8, since, SPIKE_LIFE - 1.8, 0.05, (int) (tx * 31.0 + tz * 17.0) & 0xFF);
            Dough.crown(sink, tx, ty, tz, -ux, -uy, -uz, 0.7, since * 1.8, MochiArt.MOCHI, 5);
        }
    }

    // ------------------------------------------------------------------------------------------------------ Mochi Anemone
    // Small donuts pop up scattered over the area at every height, more stand half sunk in the ground round it like arches; long bars shoot
    // out of them into the area, several at once, the air breaking where each leaves its donut and dough splashing where it lands, under a
    // clear dome of air; let go, the dome bursts, the donuts splash away and splats of dough lie over the ground fading (ANEMONE_LINGER).

    /** Mochi Anemone: how many donuts hang over its area (and how many stand in the ground round it), the highest, how long it lingers. */
    public static final int ANEMONE_DONUTS = 26;
    /** The donuts gather one by one over this many ticks before the first fist (MochiMoves.anemone waits for it): time to get away. */
    public static final int ANEMONE_WINDUP = 30;
    static final double ANEMONE_STEP = (ANEMONE_WINDUP - 4.0) / ANEMONE_DONUTS;
    public static final int ANEMONE_ARCHES = 8;
    public static final double ANEMONE_HIGH = 5.5;
    public static final double ANEMONE_LINGER = 50.0;
    /** Its donuts' outer radius. */
    public static final double ANEMONE_SMALL = 0.6;

    /** Where Anemone donut {@code k} hangs from the area's middle on the ground, {@code radius} round: into out (x, y, z). */
    public static double[] anemoneDonut(int k, double radius, int seed, double[] out) {
        double a = 2 * Math.PI * (k * 0.618 + 0.25 * FireMesh.rand(seed, k));
        double r = radius * (0.25 + 0.8 * FireMesh.rand(seed, k + 20)); // within the (wider, 4.8.2) area, never over the user
        out[0] = Math.cos(a) * r;
        out[1] = 1.4 + (ANEMONE_HIGH - 1.4) * FireMesh.rand(seed, k + 40);
        out[2] = Math.sin(a) * r;
        return out;
    }

    /**
     * Mochi Anemone (B) held: its donuts over the area round (x, y, z) (the ground in its middle), {@code radius} round, {@code form} 0
     * to 1 as it comes; {@code strikes} (donut, x, y, z, the punch's age: 5 a strike) the Haki bars shooting out of them;
     * {@code ended} ticks since it was let go (negative: still held).
     */
    public static void anemoneArea(FireMesh.Sink sink, double x, double y, double z, double radius, double form, double[] strikes, int count,
                                   boolean coat, double age, int seed, double ended) {
        anemoneArea(sink, x, y, z, radius, form, strikes, count, coat, age, seed, ended, Dough.Lie.FLAT);
    }

    /** As above, over the ground {@code lie}. */
    public static void anemoneArea(FireMesh.Sink sink, double x, double y, double z, double radius, double form, double[] strikes, int count,
                                   boolean coat, double age, int seed, double ended, Dough.Lie lie) {
        boolean over = ended >= 0;
        double going = over ? smooth(ended / 6.0) : 0.0;
        double[] d = new double[3];
        // its many small donuts drawn coarse (the budget: about 16k quads at most)
        boolean wasLow = MochiArt.low;
        MochiArt.low = true;
        // ---- the donuts in the air, popping up one after another (frames 12 to 18), each facing the area's middle
        for (int k = 0; k < ANEMONE_DONUTS; k++) {
            anemoneDonut(k, radius, seed, d);
            double cx = x + d[0];
            double cy = y + d[1] + 0.15 * Math.sin(age * 0.2 + k);
            double cz = z + d[2];
            double f = smooth((age - k * ANEMONE_STEP) / 3.0) * form * (1.0 - going);
            if (f < 0.02) {
                if (over && ended < 8.0 && smooth((age - k * ANEMONE_STEP) / 3.0) > 0.5) {
                    splat(sink, cx, cy, cz, 0, -1, 0, 0.6, ended * 1.6, seed + k);
                }
                continue;
            }
            double out = 0.0;
            double tx = x;
            double ty = y + 0.4;
            double tz = z;
            double pa = -1.0;
            for (int s = 0; s < count; s++) {
                double sa = strikes[s * 5 + 4];
                if ((int) strikes[s * 5] != k || sa < 0 || sa > ANEMONE_PUNCH) {
                    continue;
                }
                double o = sa < 2.0 ? ease(sa / 2.0) : 1.0 - smooth((sa - 3.5) / (ANEMONE_PUNCH - 3.5));
                if (o > out) {
                    out = o;
                    pa = sa;
                    tx = strikes[s * 5 + 1];
                    ty = strikes[s * 5 + 2];
                    tz = strikes[s * 5 + 3];
                }
            }
            double dx = tx - cx;
            double dy = ty - cy;
            double dz = tz - cz;
            double dl = Math.max(1.0E-6, Math.sqrt(dx * dx + dy * dy + dz * dz));
            double big = ANEMONE_SMALL * (0.8 + 0.4 * FireMesh.rand(seed, k + 60));
            donut(sink, cx, cy, cz, dx / dl, dy / dl, dz / dl, big, f, 0.0, 1, out > 0.02 ? out : 0.0, cx + dx * out, cy + dy * out, cz + dz * out,
                coat, age, seed + k, k % 2 == 1);
            if (pa >= 0 && pa < 2.5) {
                // the air breaking as the bar leaves its donut
                double g = pa / 2.5;
                Dough.CREAM.front(sink, cx + dx / dl * g, cy + dy / dl * g, cz + dz / dl * g, dx / dl, dy / dl, dz / dl, big * (0.9 + 0.9 * ease(g)), 0.16, 1.0, 0.8 * (1.0 - g), age, seed + k);
            }
            if (pa >= 1.5 && pa < 6.5) {
                // and dough splashing back off whatever it lands on
                double g = (pa - 1.5) / 5.0;
                Dough.CREAM.flare(sink, tx, ty, tz, 0.9 + 0.7 * g, 7.4, 0.8 * (1.0 - g) * (1.0 - g));
                Dough.crown(sink, tx, ty, tz, -dx / dl, -dy / dl, -dz / dl, 1.0, (pa - 1.5) * 2.0, MochiArt.MOCHI, seed + k);
            }
        }
        // ---- the donuts standing half sunk in the ground round the area, like arches (frame 14 on)
        for (int k = 0; k < ANEMONE_ARCHES; k++) {
            double a = 2 * Math.PI * (k + 0.4 * FireMesh.rand(seed, k + 80)) / ANEMONE_ARCHES;
            double r = radius * (1.25 + 0.35 * FireMesh.rand(seed, k + 90));
            double ax = Math.cos(a);
            double az = Math.sin(a);
            double f = smooth((age - 2.0 - k * 0.3) / 3.0) * form * (1.0 - going);
            if (f > 0.02) {
                donut(sink, x + ax * r, y + 0.05 + lie.at(ax * r, az * r), z + az * r, -az, 0, ax, 0.55, f, 0.0, 0, 0.0, 0, 0, 0, coat, age, seed + 100 + k, false);
            }
        }
        MochiArt.low = wasLow;
        // ---- the dome of air over it, struck brighter by every bar that lands, bursting outward once let go
        double dome = smooth((age - 6.0) / 6.0) * form;
        int live = 0;
        for (int s = 0; s < count; s++) {
            if (strikes[s * 5 + 4] >= 1.5 && strikes[s * 5 + 4] < 4.0) {
                live++;
            }
        }
        double burst = over ? smooth(ended / 6.0) : 0.0;
        if (dome > 0.02 && burst < 1.0) {
            double r = radius * (1.1 + 0.35 * burst) * (0.75 + 0.25 * dome);
            Dough.CREAM.bubble(sink, x, y + 0.1, z, r, 0.04 * dome * (1.0 - burst), Math.min(0.85, 0.42 + 0.06 * live) * dome * (1.0 - burst), y, burst * 0.8, age, seed + 140);
            // winds bent round it, each on its own lean, turning slowly
            for (int k = 0; k < 4; k++) {
                double spin = age * (0.05 + 0.015 * k) + k * 1.9;
                double tilt = 0.35 + 0.22 * k;
                double ux = Math.cos(k * 2.4 + age * 0.012) * tilt;
                double uz = Math.sin(k * 2.4 + age * 0.012) * tilt;
                double ul = Math.sqrt(ux * ux + 1.0 + uz * uz);
                Dough.CREAM.front(sink, x, y + 0.6 + 0.7 * k, z, ux / ul, 1.0 / ul, uz / ul, r * (1.04 - 0.09 * k), 0.34, 0.5, 0.36 * dome * (1.0 - burst), spin, spin + 2.2, age, seed + 150 + k);
            }
        }
        // ---- the ground under it covered in dough, heaving with the blows
        double lies = smooth((age - 5.0) / 9.0) * form * (over ? 1.0 - smooth((ended - ANEMONE_LINGER + 16.0) / 16.0) : 1.0);
        if (lies > 0.02) {
            Dough.puddle(sink, x, y, z, radius * 0.8 * lies, 0.16 * lies, lie, over ? ended : age % 13.0, age, seed + 160);
        }
        // ---- let go: the dome bursts, a crown of dough leaps out of the middle, then splats of it lie over the ground fading
        if (over) {
            if (ended < 22.0) {
                double f = ended / 14.0;
                Dough.crown(sink, x, y + 0.1, z, 0, 1, 0, radius * 0.95, ended * 0.75, MochiArt.MOCHI, seed + 220);
                Dough.splash(sink, x, y + 0.6, z, 0, 1, 0, radius * 0.7, 16, y, ended, 22.0, MochiArt.MOCHI, seed + 221);
                if (f < 1.0) {
                    Dough.CREAM.front(sink, x, y + 0.8, z, 0, 1, 0, radius * (0.7 + 1.1 * ease(f)), 0.7, 0.9, 0.85 * (1.0 - f) * (1.0 - f), age, seed + 222);
                }
            }
            double lie0 = smooth(ended / 4.0) * (1.0 - smooth((ended - ANEMONE_LINGER + 18.0) / 18.0));
            if (lie0 > 0.02) {
                for (int k = 0; k < 14; k++) {
                    double a = 2 * Math.PI * FireMesh.rand(seed, k + 240);
                    double r = radius * 1.6 * Math.sqrt(FireMesh.rand(seed, k + 250));
                    double sp = (0.3 + 0.5 * FireMesh.rand(seed, k + 260)) * lie0;
                    double dx = Math.cos(a) * r;
                    double dz = Math.sin(a) * r;
                    Dough.puddle(sink, x + dx, y + lie.at(dx, dz), z + dz, sp * 1.2, 0.1 * lie0, Dough.Lie.FLAT, -1.0, 0.0, seed + 270 + k);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ Buzz Cut Mochi
    // The user becomes an upright wheel of white dough rolling where they look; meeting a foe it unrolls fluidly into the user, whose right
    // forearm swells into a long spiked mace of glossy Haki black flickering red; a heavy horizontal swing sticks whoever it meets to it
    // (anyone near too), they are whirled round the user, the wind of it bent behind the ball, lifted overhead, a beat, slammed down under
    // it; the arm shrinks back. Ticks from the catch: BUZZ_*.

    /** The wheel's radius, the longest roll (ticks), its top speed (blocks a tick). */
    public static final double BUZZ_WHEEL = 1.3;
    public static final int BUZZ_ROLL = 60;
    public static final double BUZZ_SPEED = 0.95;
    /** From the catch: unrolled, the swing's blow, the whirl's end, overhead, the slam begins, the ground, the arm back, all done. */
    public static final double BUZZ_UNROLL = 4.0;
    // the whirl over 113 ticks from a crawl to a blur, raised over 10, hung overhead 40 (2 s), slammed in 3
    public static final int BUZZ_HIT = 7;
    public static final double BUZZ_WHIRL = 120.0;
    public static final double BUZZ_RAISED = 130.0;
    public static final double BUZZ_DOWN = 170.0;
    public static final int BUZZ_SLAM = 173;
    public static final double BUZZ_BACK = 183.0;
    public static final double BUZZ_END = 193.0;
    public static final double BUZZ_CRATER_LIFE = 100.0;
    /** The whirl's turns (4.8.2: 8, were 5), the mace's reach: unrolled, whirling at its longest. */
    public static final double BUZZ_TURNS = 8.0;
    /** Scorching Buzz Cut whirls two more times. */
    public static final double SCORCH_TURNS = BUZZ_TURNS + 2.0;
    /** 4.8.2: the whirl's share of its turns that grows as the time does (the rest speeding up: a crawl at first, a blur at its end). */
    static final double WHIRL_EVEN = 0.12;
    static final double WHIRL_POWER = 2.4;
    /** How much bigger Scorching Buzz Cut's crater is than Buzz Cut's (every piece of it scaled about its middle). */
    public static final double SCORCH_CRATER_SCALE = 1.9;
    /** 4.8.7: Scorching Buzz Cut's slam's explosion (Grilled Mochi's, {@link #boom}) this big: about its blast's 13 blocks round. */
    public static final double SCORCH_BOOM_SIZE = 11.0;
    public static final double BUZZ_REACH = 3.4;
    /** The more it whirls, the wider: this far by the end. */
    public static final double BUZZ_REACH_MOST = 14.0;
    /** Raised overhead, then slammed this far. */
    public static final double BUZZ_REACH_UP = 16.0;
    public static final double BUZZ_REACH_SLAM = 13.0;

    /** The mace arm's swing round the user, radians from the way they faced when they caught (counter-clockwise seen from above). */
    public static double buzzTurn(double t) {
        return buzzTurn(t, BUZZ_TURNS);
    }

    /** As {@link #buzzTurn(double)}, whirled round {@code turns} times (Scorching: {@link #SCORCH_TURNS}). */
    public static double buzzTurn(double t, double turns) {
        if (t < BUZZ_UNROLL) {
            return -1.75;
        }
        if (t < BUZZ_HIT) {
            // the heavy swing: from back over the right shoulder round into the one caught ahead
            double u = (t - BUZZ_UNROLL) / (BUZZ_HIT - BUZZ_UNROLL);
            return -1.75 * (1.0 - u * u);
        }
        if (t < BUZZ_WHIRL) {
            // 4.8.2: whirled round BUZZ_TURNS times from a slow drag speeding up the whole way to a blur, ending facing the way it began
            double u = (t - BUZZ_HIT) / (BUZZ_WHIRL - BUZZ_HIT);
            return 2 * Math.PI * turns * (WHIRL_EVEN * u + (1.0 - WHIRL_EVEN) * Math.pow(u, WHIRL_POWER));
        }
        return 2 * Math.PI * turns;
    }

    /**
     * The mace arm's lift (radians over level): level in the whirl, raised straight up overhead, a beat, slammed down until its ball
     * lies on the ground {@link #BUZZ_REACH_SLAM} ahead (the shoulder 1.4 over it).
     */
    public static double buzzLift(double t) {
        // its giant ball half buried in the ground at the slam (the shoulder 1.4 over the ground)
        double down = Math.asin(Math.max(-0.9, Math.min(0.9, (buzzBall(BUZZ_SLAM) * 0.5 - 1.4) / BUZZ_REACH_SLAM)));
        if (t < BUZZ_HIT) {
            return 0.12;
        }
        if (t < BUZZ_WHIRL) {
            // just high enough that the giant ball skims over the ground as it whirls, however far out the spiral has swung it
            double r = buzzReach(t);
            // 4.8.2: from the raised hand (the shoulder's height and an arm over it)
            return Math.max(0.04, Math.asin(Math.max(-0.9, Math.min(0.9, (buzzBall(t) * 1.05 + 0.2 - 1.4 - BUZZ_HAND) / Math.max(1.0, r)))));
        }
        if (t < BUZZ_RAISED) {
            return 0.3 + (1.62 - 0.3) * smooth((t - BUZZ_WHIRL) / (BUZZ_RAISED - BUZZ_WHIRL));
        }
        if (t < BUZZ_DOWN) {
            return 1.62 + 0.03 * Math.sin((t - BUZZ_RAISED) * 3.0);
        }
        if (t < BUZZ_SLAM) {
            double u = (t - BUZZ_DOWN) / (BUZZ_SLAM - BUZZ_DOWN);
            return 1.62 - (1.62 - down) * u * u;
        }
        return down;
    }

    /**
     * The mace arm's reach from the shoulder: out of the hand as it unrolls, stretching in the whirl, shot up to an insane length as it is
     * raised ({@link #BUZZ_REACH_UP}), slammed down {@link #BUZZ_REACH_SLAM} ahead, drawn back at the end.
     */
    public static double buzzReach(double t) {
        if (t < BUZZ_UNROLL + 2) {
            return 0.7 + (BUZZ_REACH - 0.7) * ease(t / (BUZZ_UNROLL + 2));
        }
        double r;
        if (t < BUZZ_WHIRL) {
            // a spiral widening from the user outward: the further round it has whirled, the further out the arm has stretched
            double turned = t < BUZZ_HIT ? 0.0 : buzzTurn(t) / (2 * Math.PI * BUZZ_TURNS);
            r = BUZZ_REACH + (BUZZ_REACH_MOST - BUZZ_REACH) * Math.pow(clamp(turned), 0.9);
        } else if (t < BUZZ_DOWN) {
            r = BUZZ_REACH_MOST + (BUZZ_REACH_UP - BUZZ_REACH_MOST) * ease((t - BUZZ_WHIRL) / (BUZZ_RAISED - BUZZ_WHIRL));
        } else if (t < BUZZ_SLAM) {
            r = BUZZ_REACH_UP + (BUZZ_REACH_SLAM - BUZZ_REACH_UP) * (t - BUZZ_DOWN) / (BUZZ_SLAM - BUZZ_DOWN);
        } else {
            r = BUZZ_REACH_SLAM;
        }
        return 0.7 + (r - 0.7) * (1.0 - smooth((t - BUZZ_BACK) / (BUZZ_END - BUZZ_BACK)));
    }

    /**
     * The spiked ball's radius (enormous: the one caught is a tiny figure among its spikes)
     * {@code t} ticks after the catch: growing with the arm's reach to {@link #BUZZ_BALL} at the top of the raise.
     */
    public static double buzzBall(double t) {
        return 0.25 + (BUZZ_BALL - 0.25) * buzzSwell(t) * Math.min(1.0, 0.45 + buzzReach(t) * 0.06);
    }

    /**
     * Where the {@code k}-th one caught by Buzz Cut Mochi has their feet {@code t} ticks after the catch, for a user standing at (fx, fy,
     * fz) who faced {@code yaw0} (the game's yaw): stuck on the giant ball's surface (on its top as it whirls and is raised, side by side),
     * crushed under it on the ground from the slam; into out (x, y, z).
     */
    public static double[] buzzStuck(double t, int k, double fx, double fy, double fz, double yaw0, double[] out) {
        return buzzStuck(t, k, fx, fy, fz, yaw0, out, BUZZ_TURNS);
    }

    /** As {@link #buzzStuck(double, int, double, double, double, double, double[])}, whirled round {@code turns} times. */
    public static double[] buzzStuck(double t, int k, double fx, double fy, double fz, double yaw0, double[] out, double turns) {
        return buzzStuck(t, k, fx, fy, fz, yaw0, out, turns, 1.0);
    }

    /**
     * As above, the head {@code girth} as thick as the round ball across (4.8.7: Scorching's lean head, {@link #LEAN_GIRTH}): the one
     * caught pressed on its side as close as on the ball's.
     */
    public static double[] buzzStuck(double t, int k, double fx, double fy, double fz, double yaw0, double[] out, double turns, double girth) {
        // pressed onto the ball's leading face, the side it is driven toward: round the whirl the way it turns, over the raise and the slam
        // the way it comes down (forward at the top, under it at the ground)
        double tt = Math.min(t, BUZZ_SLAM);
        double[] arm = buzzArm(tt, fx, fy, fz, yaw0, new double[8], turns);
        double ball = buzzBall(tt);
        double cx = arm[0] + arm[3] * arm[6];
        double cy = arm[1] + arm[4] * arm[6];
        double cz = arm[2] + arm[5] * arm[6];
        // round the whirl: level, square to the arm, the way the turn drives it (the whirl turns the yaw down, so the
        // ball goes the way (arm z, -arm x)): the leading face, never the trailing one
        double hl = Math.max(1.0E-6, Math.hypot(arm[3], arm[5]));
        double wx = arm[5] / hl;
        double wz = -arm[3] / hl;
        double wy = 0.0;
        // over the raise and the slam: square to the arm, down the way the arm swings down
        double lift = buzzLift(tt);
        double vx = Math.sin(lift) * arm[3] / hl;
        double vy = -Math.cos(lift);
        double vz = Math.sin(lift) * arm[5] / hl;
        double m = smooth((tt - BUZZ_WHIRL) / (BUZZ_RAISED - BUZZ_WHIRL));
        double lx = wx + (vx - wx) * m;
        double ly = wy + (vy - wy) * m;
        double lz = wz + (vz - wz) * m;
        double ll = Math.max(1.0E-6, Math.sqrt(lx * lx + ly * ly + lz * lz));
        lx /= ll;
        ly /= ll;
        lz /= ll;
        // more than one: side by side over the face (along the arm), the first in its middle
        double along = (k % 2 == 0 ? 1 : -1) * ((k + 1) / 2) * 0.7;
        double ax = arm[3];
        double ay = arm[4];
        double az = arm[5];
        // the body's middle just off the face (half a body's width), its feet a body's half height under that
        double off = ball * girth + 0.35;
        double mx = cx + lx * off + ax * along;
        double my = cy + ly * off + ay * along;
        double mz = cz + lz * off + az * along;
        if (t >= BUZZ_SLAM) {
            out[0] = mx;
            out[1] = fy;
            out[2] = mz;
            return out;
        }
        out[0] = mx;
        out[1] = my - 0.9;
        out[2] = mz;
        return out;
    }

    /**
     * The raised right arm itself is mochi (the real one hidden): from the shoulder up to where the mace's band goes on out of it
     * (buzzArm's start, (hx, hy, hz)), one with the band (as thick where they meet), a user standing at (fx, fy, fz) who faced {@code yaw0}
     * at the catch; (dx, dy, dz) the band's way on out of it.
     */
    public static void buzzUpperArm(FireMesh.Sink sink, double fx, double fy, double fz, double yaw0, double hx, double hy, double hz, double dx,
                                    double dy, double dz, double swell) {
        double r0 = Math.toRadians(yaw0);
        double sx = fx - Math.cos(r0) * 0.36;
        double sy = fy + 1.4;
        double sz = fz - Math.sin(r0) * 0.36;
        double grow = 0.2 + 0.02 * swell;
        MochiArt.tubeBegin();
        MochiArt.tubePoint(sx, sy - 0.12, sz, grow);
        MochiArt.tubePoint(sx + (hx - sx) * 0.5, sy + (hy - sy) * 0.5, sz + (hz - sz) * 0.5, grow * 0.98);
        MochiArt.tubePoint(hx, hy, hz, 0.19);
        // on a little into the band, so the two are one piece of dough
        MochiArt.tubePoint(hx + dx * 0.2, hy + dy * 0.2, hz + dz * 0.2, 0.185);
        MochiArt.tube(sink, 10, MochiArt.MOCHI, 0.0, 0.0);
    }

    /** How far the whirling hand leans out after the mace (the arm's tilt: about 18 degrees). */
    public static final double BUZZ_ARM_LEAN = 0.32;

    /**
     * The owner (after 4.8.2: "Your body should be more like adaptive to the movement. It doesn't have any of that. It's just a stick"):
     * the body's turn {@code t} ticks after the catch (the game's yaw, degrees): twisting after the heavy mace as it goes round (up to
     * {@link #BUZZ_BODY_SWAY} either way), square again for the raise and the slam.
     */
    public static float buzzBodyYaw(double t, float yaw0, double turns) {
        double m = smooth((t - BUZZ_WHIRL) / (BUZZ_RAISED - BUZZ_WHIRL));
        double in = smooth(t / 6.0);
        return (float) (yaw0 - BUZZ_BODY_SWAY * Math.sin(buzzTurn(t, turns)) * in * (1.0 - m));
    }

    public static final double BUZZ_BODY_SWAY = 18.0;

    /**
     * As {@link #buzzUpperArm(FireMesh.Sink, double, double, double, double, double, double, double, double, double, double, double)}, a
     * living arm of dough: from the shoulder of a body turned {@code bodyYaw}, bowing back behind the hand as it is swung round (the hand's
     * way over the last tick and a half: buzzArm with {@code yaw0}, {@code t}, {@code turns}) with a wave running up it, never a straight
     * stick.
     */
    public static void buzzUpperArm(FireMesh.Sink sink, double fx, double fy, double fz, double bodyYaw, double yaw0, double hx, double hy,
                                    double hz, double dx, double dy, double dz, double swell, double t, double turns) {
        double r0 = Math.toRadians(bodyYaw);
        double sx = fx - Math.cos(r0) * 0.36;
        double sy = fy + 1.4;
        double sz = fz - Math.sin(r0) * 0.36;
        double[] now = buzzArm(t, 0, 0, 0, yaw0, ARM_NOW, turns);
        double[] was = buzzArm(Math.max(0.0, t - 1.5), 0, 0, 0, yaw0, ARM_WAS, turns);
        double vx = now[0] - was[0];
        double vy = now[1] - was[1];
        double vz = now[2] - was[2];
        double vl = Math.sqrt(vx * vx + vy * vy + vz * vz);
        double bow = Math.min(0.3, vl * 1.6);
        double tx = vl > 1.0E-6 ? -vx / vl * bow : 0.0;
        double ty = vl > 1.0E-6 ? -vy / vl * bow : 0.0;
        double tz = vl > 1.0E-6 ? -vz / vl * bow : 0.0;
        // across the arm, level: where the wave sways it
        double ax = hx - sx;
        double az = hz - sz;
        double al = Math.max(1.0E-6, Math.hypot(ax, az));
        double wx = al > 0.05 ? -az / al : -Math.sin(r0);
        double wz = al > 0.05 ? ax / al : Math.cos(r0);
        double grow = 0.2 + 0.02 * swell;
        MochiArt.tubeBegin();
        int n = 6;
        for (int k = 0; k <= n; k++) {
            double u = k / (double) n;
            double belly = Math.sin(Math.PI * u);
            double wave = 0.06 * Math.sin(2.0 * Math.PI * u - t * 0.7) * belly;
            MochiArt.tubePoint(sx + (hx - sx) * u + tx * belly + wx * wave, sy - 0.12 * (1.0 - u) + (hy - sy) * u + ty * belly,
                sz + (hz - sz) * u + tz * belly + wz * wave, grow + (0.19 - grow) * u);
        }
        // on a little into the band, so the two are one piece of dough
        MochiArt.tubePoint(hx + dx * 0.2, hy + dy * 0.2, hz + dz * 0.2, 0.185);
        MochiArt.tube(sink, 10, MochiArt.MOCHI, 0.0, 0.0);
    }

    /** buzzUpperArm's scratch (the render thread only). */
    private static final double[] ARM_NOW = new double[8];
    private static final double[] ARM_WAS = new double[8];

    /** 4.8.2: how far the hand is from the shoulder (the mace comes out of the raised hand). */
    public static final double BUZZ_HAND = 0.7;

    /** 3.6.3: the spiked ball's biggest radius. */
    public static final double BUZZ_BALL = 2.5;

    /** How swollen the forearm is (0 an arm, 1 the mace): swelling as it unrolls, shrinking back at the end. */
    public static double buzzSwell(double t) {
        return smooth(t / (BUZZ_UNROLL + 2)) * (1.0 - smooth((t - BUZZ_BACK) / (BUZZ_END - BUZZ_BACK)));
    }

    /**
     * Where the mace arm's shoulder is and which way it reaches {@code t} ticks after the catch, for a user standing at (fx, fy, fz) who
     * faced {@code yaw0} degrees (the game's yaw) when they caught: into out (shoulder x, y, z, the arm's way x, y, z (unit), its reach,
     * the user's body's yaw: 3.6.9, always {@code yaw0}: the body never turns, only the arm).
     */
    public static double[] buzzArm(double t, double fx, double fy, double fz, double yaw0, double[] out) {
        return buzzArm(t, fx, fy, fz, yaw0, out, BUZZ_TURNS);
    }

    /** As {@link #buzzArm(double, double, double, double, double, double[])}, whirled round {@code turns} times. */
    public static double[] buzzArm(double t, double fx, double fy, double fz, double yaw0, double[] out, double turns) {
        double yaw = yaw0 - Math.toDegrees(buzzTurn(t, turns));
        double r = Math.toRadians(yaw);
        double fwx = -Math.sin(r);
        double fwz = Math.cos(r);
        // the shoulder stays where it was at the catch (the user's right: (-cos, -sin) of the yaw they faced), only the arm swings round
        // from it
        double r0 = Math.toRadians(yaw0);
        double rx = -Math.cos(r0);
        double rz = -Math.sin(r0);
        double lift = buzzLift(t);
        double mx = fwx * Math.cos(lift);
        double my = Math.sin(lift);
        double mz = fwz * Math.cos(lift);
        // the mace comes out of the raised right hand (the arm itself drawn, raised straight up in the whirl: tools/mochi_anims.buzz), and
        // for the raise and the slam the arm lies along the mace
        double hold = smooth(t / 5.0);
        double m = smooth((t - BUZZ_WHIRL) / (BUZZ_RAISED - BUZZ_WHIRL));
        // through the whirl the raised hand leans out after the mace, so the arm circles round with it instead of standing straight up like a stick
        double lean = BUZZ_ARM_LEAN * (1.0 - m);
        double ax = mx * m + fwx * lean;
        double ay = (1.0 - m) + my * m;
        double az = mz * m + fwz * lean;
        double al = Math.max(1.0E-6, Math.sqrt(ax * ax + ay * ay + az * az));
        out[0] = fx + rx * 0.36 + ax / al * BUZZ_HAND * hold;
        out[1] = fy + 1.4 + ay / al * BUZZ_HAND * hold;
        out[2] = fz + rz * 0.36 + az / al * BUZZ_HAND * hold;
        out[3] = mx;
        out[4] = my;
        out[5] = mz;
        out[6] = buzzReach(t);
        out[7] = yaw0;
        return out;
    }

    /**
     * How the mace's elastic band bows {@code t} ticks after the catch: into out (the way it bows x, y, z (unit), how far in blocks). The
     * band leads the motion and the heavy ball trails after it, so it bows toward where the arm is going (the faster and longer, the more),
     * and it always sags a little under the ball's weight; never back against its swing (3.6.3 bowed it backward: an arch over the slam
     * where it should hang under).
     */
    public static double[] buzzBend(double t, double yaw0, double[] out) {
        return buzzBend(t, yaw0, out, BUZZ_TURNS);
    }

    /** As {@link #buzzBend(double, double, double[])}, whirled round {@code turns} times. */
    public static double[] buzzBend(double t, double yaw0, double[] out, double turns) {
        double[] now = buzzArm(t, 0, 0, 0, yaw0, BEND_NOW, turns);
        double[] before = buzzArm(Math.max(0.0, t - 1.5), 0, 0, 0, yaw0, BEND_BEFORE, turns);
        double mx = now[3] - before[3];
        double my = now[4] - before[4];
        double mz = now[5] - before[5];
        double ml = Math.sqrt(mx * mx + my * my + mz * mz);
        double lead = Math.min(3.0, ml * now[6] * 0.9);
        double sag = BUZZ_SAG * now[6];
        double vx = (ml > 1.0E-6 ? mx / ml * lead : 0.0);
        double vy = (ml > 1.0E-6 ? my / ml * lead : 0.0) - sag;
        double vz = (ml > 1.0E-6 ? mz / ml * lead : 0.0);
        // only across the arm (along it, a bow would only slide its points)
        double d = vx * now[3] + vy * now[4] + vz * now[5];
        vx -= d * now[3];
        vy -= d * now[4];
        vz -= d * now[5];
        double l = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (l < 1.0E-6) {
            out[0] = 0;
            out[1] = -1;
            out[2] = 0;
            out[3] = 0.0;
            return out;
        }
        out[0] = vx / l;
        out[1] = vy / l;
        out[2] = vz / l;
        // its middle kept over the ground (the shoulder 1.4 over the feet: buzzArm)
        double middle = 1.4 + now[4] * now[6] * 0.5 - 0.35;
        out[3] = out[1] < -1.0E-6 ? Math.min(l, Math.max(0.0, middle) / -out[1]) : l;
        return out;
    }

    /** 3.6.4: how far the band sags under the ball's weight, a share of its length. */
    public static final double BUZZ_SAG = 0.07;

    /** buzzBend's scratch (the render thread only). */
    private static final double[] BEND_NOW = new double[8];
    private static final double[] BEND_BEFORE = new double[8];

    /**
     * The wheel the user has become, its middle at (x, y, z) rolling along (wx, wz) (flat, unit), {@code rolled} blocks so far at
     * {@code speed} (0 to 1 of its top), {@code form} (0 to 1: forming out of the body, or unrolling back into it); {@code age} ticks. Pressed a
     * little against the ground, its rim blurred by its turning, the air parting round it, drops of dough flung off it backward.
     */
    public static void buzzWheel(FireMesh.Sink sink, double x, double y, double z, double wx, double wz, double rolled, double speed, double form,
                                 double age, int seed) {
        if (form < 0.02) {
            return;
        }
        double ax = -wz;
        double az = wx;
        double r = BUZZ_WHEEL;
        double press = 0.07 * speed * form;
        donut(sink, x, y - press, z, ax, 0, az, r, form, -rolled / r, 0, 0.0, 0, 0, 0, false, age, seed, false);
        MochiArt.blob(sink, x, y - r * form + 0.12, z, wx, 0, wz, 0, 1, 0, r * 0.5 * form, 0.14 * form, r * 0.32 * form, 0.8, 0.2, age, seed + 1,
            MochiArt.MOCHI, 1.0);
        if (speed < 0.05) {
            return;
        }
        // its rim blurred: bands of light bent round it, trailing its turning, three across its width
        for (int k = 0; k < 6; k++) {
            double side = (k % 3 - 1) * r * DONUT_THICK * 0.8;
            double from = -rolled / r - k * 1.05 - 0.4;
            Dough.CREAM.front(sink, x + ax * side, y - press, z + az * side, ax, 0, az, r * (k % 3 == 1 ? 1.06 : 0.98), 0.2, 0.0, 0.75 * speed * form, from, from + 0.8 + 0.5 * speed, age, seed + k);
        }
        // the air parting before it
        for (int k = 0; k < 2; k++) {
            double ph = (age * 0.16 + 0.5 * k) % 1.0;
            double d = r * (0.95 - 1.7 * ph);
            Dough.CREAM.front(sink, x + wx * d, y, z + wz * d, wx, 0, wz, r * (0.85 + 0.75 * ph), 0.4, 1.2, 0.55 * speed * form * Math.sin(Math.PI * Math.min(1.0, ph * 1.15)), age, seed + 20 + k);
        }
        // drops of dough flung off its rim backward and up, again and again, each on its own arc
        for (int k = 0; k < 7; k++) {
            double beat = age + k * 1.3;
            double t = beat % 9.0;
            int s = seed + 7 * (int) (beat / 9.0) + 31 * k;
            double up = 0.16 + 0.2 * FireMesh.rand(s, 1);
            double side = (FireMesh.rand(s, 2) - 0.5) * 0.26;
            double back = 0.1 + 0.3 * FireMesh.rand(s, 3);
            double vx = -wx * back + ax * side;
            double vz = -wz * back + az * side;
            double vy = up - Dough.FALL * t;
            Dough.drop(sink, x - wx * r * 0.55 + vx * t, y + r * 0.55 + up * t - 0.5 * Dough.FALL * t * t, z - wz * r * 0.55 + vz * t, vx, vy, vz,
                (0.13 + 0.1 * FireMesh.rand(s, 4)) * (1.0 - smooth((t - 5.0) / 4.0)) * speed * form, 1.3, MochiArt.MOCHI);
        }
        // the dough torn off the ground under it at each turn, stretched thin behind before it lets go
        for (int k = 0; k < 3; k++) {
            double ph = (rolled / r + k * 0.33 * Math.PI * 2.0) % (Math.PI * 2.0) / (Math.PI * 2.0);
            if (ph < 0.3) {
                double a = ph * Math.PI * 1.6;
                double off = (k - 1) * r * 0.2;
                STRINGS[0] = -wx * Math.sin(a) * r + ax * off;
                STRINGS[1] = -Math.cos(a) * r;
                STRINGS[2] = -wz * Math.sin(a) * r + az * off;
                STRINGS[3] = -wx * ph * r * 5.0 + ax * off;
                STRINGS[4] = -r;
                STRINGS[5] = -wz * ph * r * 5.0 + az * off;
                Dough.strings(sink, x, y, z, STRINGS, 1, 0.12 * speed * form, ph / 0.3);
            }
        }
    }


    /**
     * The user's right arm become the mace: from the shoulder (sx, sy, sz) along (dx, dy, dz) (unit) {@code reach} long, bowed {@code bow}
     * blocks toward (bx, by, bz) (unit: the way it lags behind its swing), {@code swell} 0 (an arm) to 1; {@code age} ticks.
     */
    public static void buzzMace(FireMesh.Sink sink, double sx, double sy, double sz, double dx, double dy, double dz, double reach, double swell,
                                double bx, double by, double bz, double bow, double age, int seed) {
        buzzMace(sink, sx, sy, sz, dx, dy, dz, reach, swell, bx, by, bz, bow, age, seed, false);
    }

    /**
     * As above; {@code lean}: its head a long spiked cone along the arm (narrow where the band meets it, widest a third of the way,
     * tapering to a point: {@link #leanHead}) in place of the great round ball.
     */
    public static void buzzMace(FireMesh.Sink sink, double sx, double sy, double sz, double dx, double dy, double dz, double reach, double swell,
                                double bx, double by, double bz, double bow, double age, int seed, boolean lean) {
        if (reach < 0.1) {
            return;
        }
        // the band: thin white dough, a little thicker at the shoulder, bowed in the middle, flaring into a splash round the ball (the
        // ball enormous: buzzBall, from the reach and the swell)
        double ball = 0.25 + (BUZZ_BALL - 0.25) * swell * Math.min(1.0, 0.45 + reach * 0.06);
        double end = Math.max(0.2, reach - ball * 0.6);
        // a wave of wobble runs along the band across its bow, and it thins in its middle the longer it is drawn out
        double[] wb = new double[6];
        FireMesh.basis(dx, dy, dz, wb);
        double wave = Math.min(0.5, 0.05 + 0.03 * reach);
        double thin = 0.3 * clamp((reach - 2.0) / 10.0);
        MochiArt.tubeBegin();
        int n = Math.min(16, 6 + (int) (reach * 0.8));
        for (int k = 0; k <= n; k++) {
            double t = k / (double) n;
            double along = end * t;
            double sag = bow * 4.0 * t * (1.0 - t);
            double w = wave * Math.sin(Math.PI * t) * Math.sin(2 * Math.PI * 1.2 * t - age * 1.0 + seed);
            double r = (0.19 - 0.06 * t) * (1.0 - thin * Math.sin(Math.PI * t)) + (0.1 + 0.5 * swell) * Math.pow(t, 6.0);
            MochiArt.tubePoint(sx + dx * along + bx * sag + wb[3] * w, sy + dy * along + by * sag + wb[4] * w, sz + dz * along + bz * sag + wb[5] * w, r);
        }
        MochiArt.tube(sink, 10, MochiArt.MOCHI, 0.0, 0.0);
        double cx = sx + dx * reach;
        double cy = sy + dy * reach;
        double cz = sz + dz * reach;
        // the arm runs straight into the ball: glossy Haki black lit crimson, spikes all round it (shrinking away into the arm as it
        // contracts back)
        if (swell < 0.1) {
            return;
        }
        ball *= smooth((swell - 0.1) / 0.4);
        if (lean) {
            leanHead(sink, cx, cy, cz, dx, dy, dz, ball, swell, age, seed);
            return;
        }
        MochiArt.ball(sink, cx, cy, cz, ball, dx, dy, dz, 1.0, 0.04, age, seed, MochiArt.HAKI_CRIMSON);
        for (int k = 0; k < SPIKES.length / 3; k++) {
            double ox = SPIKES[k * 3];
            double oy = SPIKES[k * 3 + 1];
            double oz = SPIKES[k * 3 + 2];
            MochiArt.cone(sink, cx + ox * ball * 0.85, cy + oy * ball * 0.85, cz + oz * ball * 0.85, cx + ox * ball * 1.6, cy + oy * ball * 1.6,
                cz + oz * ball * 1.6, ball * 0.22, MochiArt.HAKI_CRIMSON);
        }
        // crimson Haki flickering over it
        for (int k = 0; k < 5; k++) {
            double a = 2 * Math.PI * FireMesh.rand(seed + (int) age, k + 20);
            double up = FireMesh.rand(seed + (int) age, k + 30) * 2.0 - 1.0;
            double ul = Math.sqrt(1.0 + up * up);
            double ox = Math.cos(a) / ul;
            double oy = up / ul;
            double oz = Math.sin(a) / ul;
            FireMesh.streak(sink, cx + ox * ball * 1.02, cy + oy * ball * 1.02, cz + oz * ball * 1.02, -oz, 0, ox, 0.5 * ball, 0.04, 0xFF1E2E, 0.85 * swell);
        }
    }

    /** 4.8.7: the lean head's girth (of the round ball's radius), how far it starts behind the ball's middle and reaches past it. */
    public static final double LEAN_GIRTH = 0.62;
    static final double LEAN_BACK = 0.7;
    static final double LEAN_TIP = 2.1;

    /**
     * 4.8.7: Scorching Buzz Cut's head: a long cone of glossy Haki black lit crimson along the arm (d) round the ball's middle (cx, cy,
     * cz), {@code ball} the round ball's radius: narrow where the band runs in, swelling to {@link #LEAN_GIRTH} a third of the way along,
     * then tapering straight to a point {@link #LEAN_TIP} balls past the middle; three rings of spikes jutting out square to it, a spike
     * on its point; crimson Haki flickering over it.
     */
    static void leanHead(FireMesh.Sink sink, double cx, double cy, double cz, double dx, double dy, double dz, double ball, double swell, double age,
                         int seed) {
        double from = -LEAN_BACK * ball;
        double to = LEAN_TIP * ball;
        MochiArt.tubeBegin();
        int n = 10;
        for (int k = 0; k <= n; k++) {
            double t = k / (double) n;
            double along = from + (to - from) * t;
            double shape = t < 0.32 ? 0.38 + 0.62 * smooth(t / 0.32) : 1.0 - (t - 0.32) / 0.68;
            double r = ball * LEAN_GIRTH * Math.max(0.0, shape) * (k == n ? 0.0 : 1.0);
            MochiArt.tubePoint(cx + dx * along, cy + dy * along, cz + dz * along, r);
        }
        MochiArt.tube(sink, 12, MochiArt.HAKI_CRIMSON, 0.0, 0.0);
        double[] wb = new double[6];
        FireMesh.basis(dx, dy, dz, wb);
        double[] rings = {0.22, 0.42, 0.62};
        for (int ring = 0; ring < rings.length; ring++) {
            double t = rings[ring];
            double along = from + (to - from) * t;
            double shape = t < 0.32 ? 0.38 + 0.62 * smooth(t / 0.32) : 1.0 - (t - 0.32) / 0.68;
            double r = ball * LEAN_GIRTH * shape;
            int spikes = 6;
            for (int k = 0; k < spikes; k++) {
                double a = 2 * Math.PI * (k + 0.5 * ring) / spikes;
                double ox = Math.cos(a) * wb[0] + Math.sin(a) * wb[3];
                double oy = Math.cos(a) * wb[1] + Math.sin(a) * wb[4];
                double oz = Math.cos(a) * wb[2] + Math.sin(a) * wb[5];
                double bx = cx + dx * along + ox * r * 0.85;
                double by = cy + dy * along + oy * r * 0.85;
                double bz = cz + dz * along + oz * r * 0.85;
                double len = ball * (0.55 - 0.1 * ring);
                // each spike swept a little back along the head (toward the band), as a mace's are
                MochiArt.cone(sink, bx, by, bz, bx + (ox - dx * 0.25) * len, by + (oy - dy * 0.25) * len, bz + (oz - dz * 0.25) * len, ball * 0.13,
                    MochiArt.HAKI_CRIMSON);
            }
        }
        MochiArt.cone(sink, cx + dx * (to - 0.3 * ball), cy + dy * (to - 0.3 * ball), cz + dz * (to - 0.3 * ball), cx + dx * (to + 0.5 * ball),
            cy + dy * (to + 0.5 * ball), cz + dz * (to + 0.5 * ball), ball * 0.12, MochiArt.HAKI_CRIMSON);
        for (int k = 0; k < 5; k++) {
            double t = FireMesh.rand(seed + (int) age, k + 20);
            double along = from + (to - from) * t;
            double shape = t < 0.32 ? 0.38 + 0.62 * smooth(t / 0.32) : 1.0 - (t - 0.32) / 0.68;
            double a = 2 * Math.PI * FireMesh.rand(seed + (int) age, k + 30);
            double ox = Math.cos(a) * wb[0] + Math.sin(a) * wb[3];
            double oy = Math.cos(a) * wb[1] + Math.sin(a) * wb[4];
            double oz = Math.cos(a) * wb[2] + Math.sin(a) * wb[5];
            double r = ball * LEAN_GIRTH * shape * 1.04;
            FireMesh.streak(sink, cx + dx * along + ox * r, cy + dy * along + oy * r, cz + dz * along + oz * r, dx, dy, dz, 0.6 * ball, 0.04, 0xFF1E2E,
                0.85 * swell);
        }
    }

    /**
     * The whirl's wind round the user at (x, y, z) (their feet), {@code turn} radians (the arm's way round from +x toward +z), the arm
     * {@code reach} long, {@code alpha} its strength: a thick bent trail behind the ball at the arm's height, thinner ones behind the arm
     * along its length, each on its own level, all of it in the air.
     */
    public static void buzzVortex(FireMesh.Sink sink, double x, double y, double z, double turn, double reach, double alpha) {
        if (alpha < 0.02) {
            return;
        }
        double high = y + 1.35;
        Dough.wake(Dough.CREAM, sink, x, high, z, turn, reach, 2.7, 3.4, 6.2, 0.75 * alpha);
        Dough.wake(Dough.CREAM, sink, x, high, z, turn, reach + 1.5, 2.0, 0.5, 7.4, 0.8 * alpha);
        Dough.wake(Dough.CREAM, sink, x, high, z, turn, Math.max(0.6, reach - 1.6), 2.2, 0.5, 7.4, 0.8 * alpha);
        for (int k = 0; k < 6; k++) {
            double f = (k + 0.5) / 6.0;
            double r = 1.0 + (reach - 1.4) * f;
            double level = high + 0.55 * Math.sin(k * 2.4) * (0.5 + 0.5 * f);
            Dough.wake(Dough.CREAM, sink, x, level, z, turn - 0.12 * k, r, 1.4 + 0.9 * FireMesh.rand(41, k), 0.16 + 0.22 * f, 7.2, 0.7 * alpha);
        }
    }

    /**
     * The slam's blow on the ground at (x, y, z), {@code scale} times as big (Scorching Buzz Cut's: {@link #SCORCH_CRATER_SCALE}), {@code age}
     * ticks in: a flash, a crown of dough thrown up round the ball with drops of it flung out on their strings, two waves of air and one of
     * crimson Haki with its sparks, then a great cloud of dust. The ground itself is broken by the server (server/Craters) and mends itself:
     * nothing is drawn on it.
     */
    public static void buzzCrater(FireMesh.Sink sink, double x, double y, double z, double age, int seed, double scale) {
        if (age < 0 || age > BUZZ_CRATER_LIFE) {
            return;
        }
        double s = BUZZ_BALL * scale;
        if (age < 7.0) {
            Dough.CREAM.flare(sink, x, y + s * 0.6, z, s * (2.6 + 0.35 * age), 7.8, Math.pow(1.0 - age / 7.0, 1.5));
        }
        if (age < 26.0) {
            Dough.crown(sink, x, y + 0.1, z, 0, 1, 0, s * 2.1, age * 0.6, MochiArt.MOCHI, seed + 1);
            Dough.splash(sink, x, y + s * 0.5, z, 0, 1, 0, s * 1.3, 18, y, age, 26.0, MochiArt.MOCHI, seed + 2);
        }
        for (int k = 0; k < 3; k++) {
            double f = (age - 1.5 * k) / (15.0 + 3.0 * k);
            if (f > 0.0 && f < 1.0) {
                double left = (1.0 - f) * (1.0 - f);
                if (k == 1) {
                    Dough.CRIMSON.front(sink, x, y + s * 0.45, z, 0, 1, 0, s * (0.8 + 3.0 * ease(f)), s * 0.34, 0.8, left, age, seed + 3);
                } else {
                    Dough.CREAM.front(sink, x, y + s * 0.3, z, 0, 1, 0, s * (0.9 + (3.6 - 0.5 * k) * ease(f)), s * 0.42, 1.0, 0.95 * left, age, seed + 4 + k);
                }
            }
        }
        if (age < 24.0) {
            Dough.CRIMSON.sparks(sink, x, y + s * 0.5, z, 40, s * 3.0, 0.45, age, 24.0, 0.16 * scale, seed + 7);
        }
        Dough.dust(sink, x, y, z, BUZZ_BALL * (3.0 + 1.2 * scale), age, BUZZ_CRATER_LIFE * 0.9, seed + 9);
    }

    public static void buzzCrater(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        buzzCrater(sink, x, y, z, age, seed, 1.0);
    }

    /** A sink drawing what it is given scaled about a point (the render thread only: reused). */
    public static final class Scaled implements FireMesh.Sink {
        public FireMesh.Sink target;
        public double cx;
        public double cy;
        public double cz;
        public double scale = 1.0;
        private final double[] xyz = new double[12];

        @Override
        public void quad(double[] p, int[] argb) {
            for (int k = 0; k < 4; k++) {
                this.xyz[k * 3] = this.cx + (p[k * 3] - this.cx) * this.scale;
                this.xyz[k * 3 + 1] = this.cy + (p[k * 3 + 1] - this.cy) * this.scale;
                this.xyz[k * 3 + 2] = this.cz + (p[k * 3 + 2] - this.cz) * this.scale;
            }
            this.target.quad(this.xyz, argb);
        }
    }

    /** The swing's blow where the ball meets somebody (x, y, z), {@code age} ticks in: dough splashing off it, two waves of air, crimson sparks. */
    public static void buzzBlow(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        double f = age / 12.0;
        if (f < 0.0 || f >= 1.0) {
            return;
        }
        Dough.slap(sink, x, y, z, 0, 1, 0, 2.6, Double.NaN, age, 12.0, MochiArt.MOCHI, seed);
        Dough.CREAM.flare(sink, x, y, z, 3.0, 7.8, (1.0 - f) * (1.0 - f));
        Dough.CREAM.front(sink, x, y, z, 0.35, 0.9, 0.25, 1.0 + 4.6 * ease(f), 0.6, 0.8, 0.85 * (1.0 - f) * (1.0 - f), age, seed + 2);
        Dough.CRIMSON.sparks(sink, x, y, z, 16, 3.6, 0.7, age, 12.0, 0.12, seed + 3);
    }

    /** The slam's great cloud of dust on its own at (x, y, z) (the ground), {@code age} ticks in ({@link Dough#dust}). */
    public static void dust(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        Dough.dust(sink, x, y, z, BUZZ_BALL * 4.2, age, BUZZ_CRATER_LIFE * 0.9, seed);
    }

    // ------------------------------------------------------------------------------------------------------ spikes

    /** Fourteen ways round a ball (a cube's six faces and eight corners). */
    static final double[] SPIKES;

    static {
        double c = 1.0 / Math.sqrt(3.0);
        SPIKES = new double[] {1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1, c, c, c, -c, c, c, c, -c, c, -c, -c, c, c, c, -c, -c, c,
            -c, c, -c, -c, -c, -c, -c};
    }

    // ------------------------------------------------------------------------------------------------------ a body stuck in mochi

    /**
     * A body stuck in mochi at (x, y, z) (its feet), {@code height} the body's: dough climbing its legs ({@link Dough#cling}); {@code fade} 0 to 1
     * how much is there (it shrinks away when it lets go).
     */
    public static void stuck(FireMesh.Sink sink, double x, double y, double z, double height, double fade, double age, int seed) {
        if (fade >= 0.02) {
            Dough.cling(sink, x, y, z, height, fade, age, seed);
        }
    }

    static final double[] B = new double[6];
}
