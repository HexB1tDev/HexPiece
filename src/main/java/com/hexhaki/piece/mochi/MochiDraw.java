package com.hexhaki.piece.mochi;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * 3.5.5: the Mochi Mochi no Mi's moves drawn (pure; MochiArt's pieces put together, eye-centred; client/mochi/MochiFx and
 * tools/preview/MochiShots draw the very same quads), after the owner's references: the stretched white arm ending in a big fist (black
 * with Armament), Mochi Tsuki's drill of mochi spiralling round the trident Mogura, Yanagi Mochi's tendrils stamping, Kaku Mochi's square
 * fists, Yaki Mochi's swelling forearm and its fist flying on a jet of fire, Zan Giri Mochi's wheel and spiked club, the Anemone's
 * floating rings, the sticky mochi, and the Awakening's mochi ground, wave, walls, rain, Muso Donuts and dome.
 */
public final class MochiDraw {
    private MochiDraw() {
    }

    // ------------------------------------------------------------------------------------------------------ timing (shared with the server)

    /**
     * A punch (4.8.2, the owner: "It should be a slower M1 that reaches like further ... the arms aren't like, actually made of Mochi"):
     * drawn back over {@link #PUNCH_WIND} ticks (the dough bunching), shot out to land on {@link #PUNCH_OUT}, quivering a beat, then
     * hauled back in by {@link #PUNCH_LIFE}.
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
    public static final double SPLAT_LIFE = 12.0;
    public static final double BOOM_LIFE = 70.0;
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
     * A stretched mochi arm from the shoulder (sx, sy, sz) to the fist at (fx, fy, fz): 3.5.5 (the owner: "the arms are like squares.
     * They're like basically rectangles that with the fist at the very edge"): a straight bar of rounded square section {@code r} half
     * wide all along (one flat face up), ending in a block of a fist ({@code size} its half width, a little wider than the bar, punching
     * along it; {@code left} a left fist). It sags a little in the middle as mochi does ({@code sag} blocks).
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
        // the owner: "The black fist is only with haki on, without haki on its fully white, and with haki on the entire fist and arm
        // (thing connecting to the fist) as well are black"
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
        // 3.6.5 (the owner: "feels like mochi is dead, it should be more stretchy, more animated, more squishy ... the arms should have
        // more elasticity"): drawn out, the bar thins in its middle the further it stretches (dough keeps its volume), a wave of wobble
        // runs along it side to side and up and down, and it sags a little under its own weight; hardened by Haki it wobbles less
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

    /**
     * Mogura, Katakuri's trident: its shaft from (bx, by, bz) to its head at (hx, hy, hz), the head's prongs spread along the side
     * (sx, sy, sz) (unit): a long dark iron shaft, a crossbar, three prongs, the middle one longest.
     */
    public static void trident(FireMesh.Sink sink, double bx, double by, double bz, double hx, double hy, double hz, double sx, double sy,
                               double sz) {
        double dx = hx - bx;
        double dy = hy - by;
        double dz = hz - bz;
        double len = Math.max(1.0E-4, Math.sqrt(dx * dx + dy * dy + dz * dz));
        double ux = dx / len;
        double uy = dy / len;
        double uz = dz / len;
        MochiArt.tubeBegin();
        MochiArt.tubePoint(bx, by, bz, 0.07);
        MochiArt.tubePoint(hx, hy, hz, 0.07);
        MochiArt.tube(sink, 6, MochiArt.IRON, 0.0, 0.0);
        // the crossbar and the prongs
        double w = 0.42;
        MochiArt.tubeBegin();
        MochiArt.tubePoint(hx - sx * w, hy - sy * w, hz - sz * w, 0.06);
        MochiArt.tubePoint(hx + sx * w, hy + sy * w, hz + sz * w, 0.06);
        MochiArt.tube(sink, 6, MochiArt.IRON, 0.0, 0.0);
        for (int k = -1; k <= 1; k++) {
            double ox = hx + sx * w * k;
            double oy = hy + sy * w * k;
            double oz = hz + sz * w * k;
            double l = k == 0 ? 0.95 : 0.7;
            MochiArt.cone(sink, ox, oy, oz, ox + ux * l, oy + uy * l, oz + uz * l, 0.08, MochiArt.IRON);
        }
    }

    // ------------------------------------------------------------------------------------------------------ splats and booms

    /**
     * A splat of mochi where something lands at (x, y, z): blobs of mochi flung out (they shrink away, never fade: they stay solid),
     * {@code size} its scale, {@code age} ticks in; facing (wx, wy, wz) (the way the blow went).
     */
    public static void splat(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double size, double age, int seed) {
        if (age < 0 || age > SPLAT_LIFE) {
            return;
        }
        double t = age / SPLAT_LIFE;
        double shrink = 1.0 - t * t;
        int n = 7;
        for (int k = 0; k < n; k++) {
            double a = 2 * Math.PI * (k + FireMesh.rand(seed, k)) / n;
            double up = 0.3 + 0.7 * FireMesh.rand(seed, k + 20);
            double ox = Math.cos(a) + wx * 0.6;
            double oy = up + wy * 0.6;
            double oz = Math.sin(a) + wz * 0.6;
            double ol = Math.max(1.0E-6, Math.sqrt(ox * ox + oy * oy + oz * oz));
            double d = size * (0.4 + 1.4 * ease(t * 1.6)) * (0.7 + 0.5 * FireMesh.rand(seed, k + 40));
            double fall = 1.8 * size * t * t;
            double r = size * 0.22 * (0.6 + 0.6 * FireMesh.rand(seed, k + 60)) * shrink;
            if (r > 0.02) {
                MochiArt.ball(sink, x + ox / ol * d, y + oy / ol * d - fall, z + oz / ol * d, r, ox, oy, oz, 1.0 + 0.8 * (1.0 - t), 0.1, age, seed + k,
                    MochiArt.MOCHI);
            }
        }
        // the middle: a soft puff of mochi squashing out
        double c = size * 0.45 * (1.0 - smooth(t * 1.5));
        if (c > 0.03) {
            MochiArt.blob(sink, x, y, z, 1, 0, 0, 0, 1, 0, c * 1.4, c * 0.8, c * 1.4, 0.9, 0.15, age, seed, MochiArt.MOCHI, 1.0);
        }
    }

    /**
     * Grilled Mochi's explosion where the burning fist lands (x, y, z), {@code size} its scale, {@code age} ticks in. 3.6.3, after the
     * reference's frames 36 to 110 (next-ai-3.6.3.md G): a white-hot flash, a ball of the house's banded fire filling a dome, and round
     * it CONCENTRIC RINGS turned to the eye (bright orange fire rings with dark scorched rings between them: from any side the dome reads
     * as the reference's tunnel of rings, the ground hiding its lower half), black smoke puffs thrown off its rim, white dough flung; the
     * rings fade into a pale grey dome of smoke that lingers while the fire in it dies (about three seconds in all).
     */
    public static void boom(FireMesh.Sink sink, double x, double y, double z, double size, double age, int seed) {
        if (age < 0 || age > BOOM_LIFE) {
            return;
        }
        double t = age / BOOM_LIFE;
        // toward the eye (every point here is eye-relative): the rings face the one looking
        double el = Math.max(1.0E-6, Math.sqrt(x * x + y * y + z * z));
        double nx = -x / el;
        double ny = -y / el;
        double nz = -z / el;
        if (age < 4.0) {
            double f = age / 4.0;
            MochiArt.glow(sink, x, y + size * 0.3, z, size * (1.0 + 0.5 * ease(f)), 0xFFF6DC, 0.95 * (1.0 - f));
        }
        // the fire filling the dome: hot and swelling, then dying down inside the smoke
        double burn = 1.0 - smooth((age - 22.0) / 30.0);
        if (burn > 0.02) {
            int n = 9;
            for (int k = 0; k < n; k++) {
                double a = 2 * Math.PI * (k + FireMesh.rand(seed, k)) / n;
                double up = 0.2 + 0.7 * FireMesh.rand(seed, k + 30);
                double d = size * (0.1 + 0.32 * ease(age / 6.0)) * (0.6 + 0.6 * FireMesh.rand(seed, k + 50));
                double r = size * (0.34 - 0.1 * t) * (0.7 + 0.5 * FireMesh.rand(seed, k + 70));
                double heat = Math.max(0.0, 1.0 - age / 30.0);
                FireMesh.puff(sink, x + Math.cos(a) * d, y + up * d * 0.8 + size * 0.1, z + Math.sin(a) * d, r, Math.cos(a), up, Math.sin(a), 0.4, 0.5,
                    heat, 0.6, true, 0.95 * burn, age, seed + k);
            }
        }
        // the rings: bright fire and dark scorch by turns, nested, spreading a little as they fade
        double rings = 1.0 - smooth((age - 16.0) / 24.0);
        if (rings > 0.02) {
            for (int k = 0; k < BOOM_RINGS; k++) {
                double r = size * (0.5 + 0.24 * k) * (0.55 + 0.45 * ease(age / 5.0)) * (1.0 + 0.12 * t);
                double w = size * (k % 2 == 0 ? 0.3 : 0.14);
                if (k % 2 == 0) {
                    // a fire ring: orange, its inner edge yellow-white hot
                    FireMesh.ring(sink, x, y, z, nx, ny, nz, r, w, 0.0, 0xFF6A12, 0.92 * rings);
                    FireMesh.ring(sink, x, y, z, nx, ny, nz, r - w * 0.28, w * 0.4, 0.0, 0xFFD25A, 0.95 * rings);
                    FireMesh.ring(sink, x, y, z, nx, ny, nz, r - w * 0.42, w * 0.14, 0.0, 0xFFF6D6, 0.9 * rings);
                } else {
                    // the scorched ring between
                    FireMesh.ring(sink, x, y, z, nx, ny, nz, r, w, 0.0, 0x2B1408, 0.85 * rings);
                }
            }
            // the outermost: a white-hot edge
            double ro = size * (0.5 + 0.24 * BOOM_RINGS) * (0.55 + 0.45 * ease(age / 5.0)) * (1.0 + 0.12 * t);
            FireMesh.ring(sink, x, y, z, nx, ny, nz, ro, size * 0.06, 0.0, 0xFFF4D8, 0.7 * rings);
        }
        // black smoke thrown off its rim, rising
        double smoke = 1.0 - smooth((age - 10.0) / 30.0);
        if (age > 2.0 && smoke > 0.02) {
            for (int k = 0; k < 4; k++) {
                double a = 2 * Math.PI * (k + 0.5 * FireMesh.rand(seed, k + 200)) / 4.0;
                double d = size * (1.1 + 0.35 * ease((age - 2.0) / 10.0));
                double up = 0.2 + 0.5 * FireMesh.rand(seed, k + 210);
                // the house's smoke (the Magma fruit's black-brown puffs: FireMesh.SMOKE, its dark end)
                FireMesh.palette(FireMesh.SMOKE);
                FireMesh.puff(sink, x + Math.cos(a) * d, y + up * d + 0.04 * age, z + Math.sin(a) * d, size * 0.12 * (1.0 + 0.03 * age), 0, 1, 0, 0.2,
                    0.12, 0.08 + 0.16 * FireMesh.rand(seed, k + 230), 0.0, false, 0.85 * smoke, age, seed + 220 + k);
                FireMesh.palette(FireMesh.BAND);
            }
        }
        // the dome of smoke left: pale grey, see-through, lingering
        double dome = smooth((age - 12.0) / 10.0) * (1.0 - smooth((age - BOOM_LIFE + 20.0) / 20.0));
        if (dome > 0.02) {
            double r = size * (1.25 + 0.15 * t);
            MochiArt.glow(sink, x, y, z, r, 0xC9C6C2, 0.28 * dome);
            FireMesh.ring(sink, x, y, z, nx, ny, nz, r * 0.92, r * 0.22, 0.0, 0xDCDAD6, 0.38 * dome);
            FireMesh.ring(sink, x, y, z, nx, ny, nz, r * 0.7, r * 0.12, 0.0, 0xBDB9B4, 0.22 * dome);
        }
        // embers
        if (age < 20.0) {
            for (int k = 0; k < 8; k++) {
                double a = 2 * Math.PI * FireMesh.rand(seed, k + 300);
                double up = FireMesh.rand(seed, k + 310) * 1.2 - 0.2;
                double ul = Math.sqrt(1.0 + up * up);
                double d = size * (0.4 + 1.4 * ease(age / 12.0));
                FireMesh.ray(sink, x + Math.cos(a) / ul * d, y + up / ul * d - 0.004 * age * age, z + Math.sin(a) / ul * d, Math.cos(a) / ul, up / ul,
                    Math.sin(a) / ul, 0.25, 0.05, 0, 0.0, 0xFFB347, 0.9 * (1.0 - age / 20.0));
            }
        }
        // white droplets of dough flung out of it
        splat(sink, x, y + size * 0.3, z, 0, 1, 0, Math.min(1.4, size * 0.45), age * 0.9, seed + 9);
    }

    /** 3.6.3: how many nested rings the explosion's dome shows (bright and dark by turns). */
    static final int BOOM_RINGS = 4;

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
        // 4.8.2 (the owner: "I don't understand why the fist gets so big and into the player's face. Like it is horrible. Like it's just
        // meant to make your arm like slightly bigger, made with mochi, and then fire a fist"): no burst of dough any more: the forearm
        // turns to mochi, a little thicker than an arm and growing a little as it is held, the fist at its end, trembling once full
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

    /** 3.6.3: as above, {@code charge} (0 to 1) how long it was held: the fist and its jet of fire the bigger. */
    public static void yaki(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double age, boolean coat, int seed,
                            double charge) {
        double kx = -wz;
        double kz = wx;
        double kl = Math.max(1.0E-6, Math.hypot(kx, kz));
        double s = 0.55 + 0.45 * charge;
        MochiArt.fist(sink, x, y, z, wx, wy, wz, kx / kl, 0, kz / kl, 0.7 * s, coat, age, seed);
        for (int k = 0; k < 7; k++) {
            double d = (0.7 + k * 0.6) * s;
            double r = (0.55 - k * 0.055) * s;
            double wob = 0.12 * Math.sin(age * 1.7 + k * 1.3);
            FireMesh.puff(sink, x - wx * d + kx / kl * wob, y - wy * d + wob * 0.6, z - wz * d + kz / kl * wob, r, -wx, -wy, -wz, 0.8, 0.6,
                Math.max(0.15, 1.0 - k * 0.14), 0.55, true, 1.0 - k * 0.1, age, seed + k);
        }
    }

    /**
     * 3.6.3 (the reference's Grilled Dough, frames 31 to 36): the swollen arm of dough bursting into a big white puff the moment its fist
     * is thrown from (x, y, z) along (wx, wy, wz): the puff swelling and blowing apart, dough flung, a spark of fire; {@code age} ticks in.
     */
    public static void yakiPuff(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double age, int seed) {
        if (age < 0 || age > YAKI_PUFF) {
            return;
        }
        double f = age / YAKI_PUFF;
        double r = 1.1 * Math.sin(Math.PI * Math.min(1.0, f * 1.6)) + 0.05;
        double cx = x - wx * 0.8;
        double cy = y - wy * 0.8 + 0.2;
        double cz = z - wz * 0.8;
        if (r > 0.06) {
            MochiArt.blob(sink, cx, cy, cz, 1, 0, 0, 0, 1, 0, r * 1.2, r, r * 1.1, 0.9, 0.3, age, seed, MochiArt.MOCHI, 1.0);
        }
        splat(sink, cx, cy, cz, wx, wy + 0.3, wz, 1.3, age * 1.3, seed + 3);
        if (age < 4.0) {
            MochiArt.glow(sink, x, y, z, 0.6 + 0.6 * age / 4.0, 0xFFB347, 0.8 * (1.0 - age / 4.0));
        }
    }

    /** 3.6.3: how long the throw's puff lasts (ticks). */
    public static final double YAKI_PUFF = 8.0;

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
     * 3.6.3 (the owner: "Mochi anemoni, the fists should fill the entire hole and adapt to the size of the donuts, just like the V move in
     * the awakening"; the references: puffy lumpy rings of dough with drips, a fist in each hole): one donut of the fruit at (x, y, z)
     * facing (ax, ay, az) (unit), {@code big} its radius; its fist resting in its hole (filling it, knuckles out) unless {@code punch} is
     * over 0: then the arm (as wide as the hole) is out of the hole to (fx, fy, fz). Black with Armament ({@code coat}), as every fist and
     * arm of the fruit; the ring always white. {@code turn}: the ring turned round its axis (a rolling wheel's).
     */
    public static void donut(FireMesh.Sink sink, double x, double y, double z, double ax, double ay, double az, double big, double turn, int drips,
                             double punch, double fx, double fy, double fz, boolean coat, double age, int seed, boolean left) {
        donut(sink, x, y, z, ax, ay, az, big, 1.0, turn, drips, punch, fx, fy, fz, coat, age, seed, left);
    }

    /**
     * 3.6.3 (the owner: "Mochi appearing and disappearing should have more realism not just vanish"): as above, {@code form} (0 to 1)
     * how far it has formed: a lump of dough puffing up (overshooting a little, as soft dough does) whose hole opens as it swells into
     * the ring; going, the same backward: the hole closes, the ring slumps into a lump that shrinks away.
     */
    public static void donut(FireMesh.Sink sink, double x, double y, double z, double ax, double ay, double az, double big, double form, double turn,
                             int drips, double punch, double fx, double fy, double fz, boolean coat, double age, int seed, boolean left) {
        if (big < 0.02 || form < 0.02) {
            return;
        }
        double f = Math.min(1.0, form);
        // 3.6.5 (the owner: "more animated, more squishy"): the dough breathes (the ring and its tube swelling and easing, out of
        // step), and the tube swells as its arm pushes out of the hole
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
    // 3.6.3, after the reference's Dough Muddle read frame by frame (next-ai-3.6.3.md G), in ticks from the press: a charge with the
    // arms out (to MUDDLE_START - 6), a dive, the user engulfed in a block of dough, a splash bursting up out of it (MUDDLE_START), a
    // thick pool round them (sunk to the legs) that flattens, and from MUDDLE_RUN the puddle running out ahead past the one aimed at,
    // spreading wider with spiky splashed edges, splats round it and faint swirls of wind over it; it lies, then sinks away.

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

    // ------------------------------------------------------------------------------------------------------ X: the claw
    // 4.8.2 (the owner, with a picture: a great grey-white spike of mochi with dark claws bursting out of a white splash on the ground):
    // "Wherever the player is looking ... Up to like, let's say 25 blocks ... It has to be on the floor. This like dough puddle starts
    // emerging, and out from under it, like a massive spiky claw ... made of ... mochi. Like emerges from the ground, and if it has haki on
    // it, it's bigger, and the tips are coated with haki." Ticks from the press: CLAW_*.

    /** The puddle spreads (to CLAW_FORM), the claw bursts up out of it (CLAW_RISE to CLAW_UP), stands, sinks back (CLAW_HOLD on), gone. */
    public static final double CLAW_FORM = 7.0;
    public static final int CLAW_RISE = 8;
    public static final double CLAW_UP = 12.0;
    public static final double CLAW_HOLD = 52.0;
    public static final double CLAW_LIFE = 74.0;
    /** The puddle's radius, the claw's height (both bigger by CLAW_HAKI with Armament). */
    /** 4.8.2 (the owner: "this shit is meant to be big. I mean big"): about twice what it first was (2.4 and 4.8), its mass with it. */
    public static final double CLAW_RADIUS = 4.4;
    public static final double CLAW_HIGH = 9.6;
    static final double CLAW_MASS = 2.0;
    public static final double CLAW_HAKI = 1.3;
    static final int CLAW_SPIKES = 7;

    /** The claw at (x, y, z) (the ground), {@code age} ticks from the press, {@code coat} Armament (bigger, its tips Haki black). */
    public static void claw(FireMesh.Sink sink, double x, double y, double z, double age, boolean coat, int seed) {
        claw(sink, x, y, z, 0.0, 1.0, age, coat, seed);
    }

    /** As above, (fx, fz) the way from the user to it (flat, unit): the claw faces back at the user, its hook over the one it caught. */
    public static void claw(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, double age, boolean coat, int seed) {
        if (age < 0 || age > CLAW_LIFE) {
            return;
        }
        double big = coat ? CLAW_HAKI : 1.0;
        double gone = 1.0 - smooth((age - CLAW_LIFE + 14.0) / 14.0);
        // ---- the puddle: a round sheet of mochi spreading over the ground, thickest in its middle, soft wavy edge
        double form = ease(age / CLAW_FORM) * gone;
        clawPuddle(sink, x, y, z, CLAW_RADIUS * big * form, 0.24 * big * form + 0.02, age, seed);
        // ---- the claw: bursting up out of it (past its height a little, settling), sinking back into it at the end
        double rise = age < CLAW_RISE ? 0.0 : elastic((age - CLAW_RISE) / (CLAW_UP - CLAW_RISE));
        double sink0 = 1.0 - smooth((age - CLAW_HOLD) / (CLAW_LIFE - 16.0 - CLAW_HOLD));
        double v = rise * sink0;
        if (v > 0.02) {
            // risen up out of the ground (from under it, never scaled up from nothing)
            double h = CLAW_HIGH * big;
            clawShape(sink, x, y - h * (1.0 - v), z, fx, fz, h, coat);
        }
        // ---- white foam swirling round its foot while it stands (the reference's)
        double foam = smooth((age - CLAW_RISE) / 4.0) * (1.0 - smooth((age - CLAW_HOLD) / 10.0));
        for (int k = 0; k < 3 && foam > 0.02; k++) {
            FireMesh.arc(sink, x, y + 0.12 + 0.1 * k, z, 0, 1, 0, CLAW_RADIUS * big * (0.5 + 0.2 * k), 0.45 * big, age * (0.22 - 0.04 * k) + k * 2.1,
                3.4, 0.12, 0xFFFFFF, 0.85 * foam);
        }
        // ---- the burst as it breaks out: dough flung out round it, a splash ring
        double burst = age - CLAW_RISE;
        if (burst >= 0.0 && burst < SPLAT_LIFE) {
            splat(sink, x, y + 0.3, z, 0, 1, 0, 3.6 * big, burst, seed + 90);
            for (int k = 0; k < 10; k++) {
                double a = 2 * Math.PI * (k + 0.5 * FireMesh.rand(seed, k + 100)) / 10.0;
                double t = burst / SPLAT_LIFE;
                double d = CLAW_RADIUS * big * (0.8 + 0.6 * ease(t * 1.5));
                double up = 1.6 * t - 2.4 * t * t;
                double r = 0.45 * big * (1.0 - t) + 0.05;
                MochiArt.ball(sink, x + Math.cos(a) * d, y + 0.2 + Math.max(0.0, up), z + Math.sin(a) * d, r, Math.cos(a), 0.6, Math.sin(a), 1.4, 0.15,
                    age, seed + 110 + k, MochiArt.MOCHI);
            }
        }
    }

    /**
     * 4.8.2, the owner's drawing (a flame-like claw: a tall middle tongue to the top, a great tongue up its left that hooks over like a
     * talon, a smaller one out on its right, one out low on its left, a small one curling up at the front of its foot) and the reference
     * (sharp, flat-shaded grey, its points black): every tongue a flat blade with sharp edges (a rhombus in section, wide across the claw,
     * thin through it), tapering to a point along a smooth curve; two more round its back so it is a mass from every side. Each: its foot,
     * its bend, its point (across to the right as the user sees it, up, toward the user; in heights), its half width and half thickness
     * at its foot.
     */
    static final double[][] CLAW_TONGUES = {
        {0.0, -0.06, 0.0, 0.07, 0.6, 0.0, 0.05, 1.0, 0.0, 0.2, 0.16},
        {-0.17, 0.3, 0.01, -0.13, 1.02, 0.02, -0.26, 0.72, 0.03, 0.15, 0.1},
        {0.15, 0.24, 0.0, 0.33, 0.36, 0.0, 0.39, 0.6, 0.0, 0.12, 0.08},
        {-0.12, 0.1, 0.02, -0.31, 0.27, 0.03, -0.33, 0.52, 0.02, 0.12, 0.08},
        {0.05, 0.0, 0.12, 0.19, 0.07, 0.15, 0.22, 0.28, 0.15, 0.09, 0.06},
        {0.1, 0.12, -0.12, 0.25, 0.45, -0.16, 0.19, 0.76, -0.18, 0.12, 0.08},
        {-0.08, 0.16, -0.12, -0.24, 0.5, -0.16, -0.15, 0.84, -0.18, 0.12, 0.08},
    };

    /** 4.8.2: the claw at (x, y, z) (its foot), facing back along -(fx, fz), {@code h} high (CLAW_TONGUES). */
    static void clawShape(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, double h, boolean coat) {
        // its frame: across (to the right as the user sees it), up, out (toward the user)
        double ox = -fx;
        double oz = -fz;
        double ax = oz;
        double az = -ox;
        int n = 12;
        double[][] ring = new double[n + 1][12];
        double[] xyz = new double[12];
        int[] argb = new int[4];
        for (double[] g : CLAW_TONGUES) {
            for (int k = 0; k <= n; k++) {
                double t = k / (double) n;
                double a0 = (1.0 - t) * (1.0 - t);
                double a1 = 2.0 * t * (1.0 - t);
                double a2 = t * t;
                double u = g[0] * a0 + g[3] * a1 + g[6] * a2;
                double up = g[1] * a0 + g[4] * a1 + g[7] * a2;
                double w = g[2] * a0 + g[5] * a1 + g[8] * a2;
                // its way along the curve (the derivative), in the claw's frame
                double du = 2.0 * ((1.0 - t) * (g[3] - g[0]) + t * (g[6] - g[3]));
                double dy = 2.0 * ((1.0 - t) * (g[4] - g[1]) + t * (g[7] - g[4]));
                double dw = 2.0 * ((1.0 - t) * (g[5] - g[2]) + t * (g[8] - g[5]));
                double cx = x + (ax * u + ox * w) * h;
                double cy = y + up * h;
                double cz = z + (az * u + oz * w) * h;
                double tx = ax * du + ox * dw;
                double ty = dy;
                double tz = az * du + oz * dw;
                double tl = Math.max(1.0E-6, Math.sqrt(tx * tx + ty * ty + tz * tz));
                tx /= tl;
                ty /= tl;
                tz /= tl;
                // across the blade: square to its way and to the claw's out (in the claw's own plane); through it: square to both
                double wx = ty * oz;
                double wy = tz * ox - tx * oz;
                double wz = -ty * ox;
                double wl = Math.max(1.0E-6, Math.sqrt(wx * wx + wy * wy + wz * wz));
                wx /= wl;
                wy /= wl;
                wz /= wl;
                double nx = wy * tz - wz * ty;
                double ny = wz * tx - wx * tz;
                double nz = wx * ty - wy * tx;
                double half = g[9] * h * Math.pow(1.0 - t, 0.75) + 0.02;
                double thick = g[10] * h * Math.pow(1.0 - t, 0.9) + 0.02;
                double[] r = ring[k];
                r[0] = cx + wx * half;
                r[1] = cy + wy * half;
                r[2] = cz + wz * half;
                r[3] = cx + nx * thick;
                r[4] = cy + ny * thick;
                r[5] = cz + nz * thick;
                r[6] = cx - wx * half;
                r[7] = cy - wy * half;
                r[8] = cz - wz * half;
                r[9] = cx - nx * thick;
                r[10] = cy - ny * thick;
                r[11] = cz - nz * thick;
            }
            int tip = coat ? n - 3 : n + 1;
            for (int k = 0; k < n; k++) {
                int[] bands = k >= tip ? MochiArt.HAKI : CLAW_GREY;
                for (int f = 0; f < 4; f++) {
                    int q = (f + 1) % 4;
                    double[] a = ring[k];
                    double[] b = ring[k + 1];
                    xyz[0] = a[f * 3];
                    xyz[1] = a[f * 3 + 1];
                    xyz[2] = a[f * 3 + 2];
                    xyz[3] = a[q * 3];
                    xyz[4] = a[q * 3 + 1];
                    xyz[5] = a[q * 3 + 2];
                    xyz[6] = b[q * 3];
                    xyz[7] = b[q * 3 + 1];
                    xyz[8] = b[q * 3 + 2];
                    xyz[9] = b[f * 3];
                    xyz[10] = b[f * 3 + 1];
                    xyz[11] = b[f * 3 + 2];
                    double e1x = xyz[3] - xyz[0];
                    double e1y = xyz[4] - xyz[1];
                    double e1z = xyz[5] - xyz[2];
                    double e2x = xyz[9] - xyz[0];
                    double e2y = xyz[10] - xyz[1];
                    double e2z = xyz[11] - xyz[2];
                    double fnx = e1y * e2z - e1z * e2y;
                    double fny = e1z * e2x - e1x * e2z;
                    double fnz = e1x * e2y - e1y * e2x;
                    double fl = Math.sqrt(fnx * fnx + fny * fny + fnz * fnz);
                    if (fl < 1.0E-9) {
                        continue;
                    }
                    // one flat shade a face (the reference's cel look)
                    int c = MochiArt.shade((xyz[0] + xyz[6]) * 0.5, (xyz[1] + xyz[7]) * 0.5, (xyz[2] + xyz[8]) * 0.5, fnx / fl, fny / fl, fnz / fl, bands,
                        1.0);
                    argb[0] = c;
                    argb[1] = c;
                    argb[2] = c;
                    argb[3] = c;
                    sink.quad(xyz, argb);
                }
            }
        }
    }

    /** 4.8.2: the claw's grey (the reference's: a pale cool grey mochi, cut in flat bands of shade). */
    static final int[] CLAW_GREY = {0xEEF0F4, 0xD3D6DE, 0xB8BCC7, 0x9DA2AF, 0x7F8494};

    /**
     * 4.8.2 (after the owner's picture, "HOW DOES THAT LOOK LIKE THE REFERENCE"): the claw as one mass like a tall flame: a broad trunk
     * tapering to a sharp top spike, and up its sides layer on layer of broad curved blades sweeping out and up to sharp points, smaller
     * the higher (the lowest the widest), all of a flat-shaded grey; with Armament their points and the top spike Haki black. At (x, y,
     * z) (the ground), {@code high} tall, {@code big} its scale, {@code v} 0 to 1 how far it has come up.
     */
    static void clawMass(FireMesh.Sink sink, double x, double y, double z, double high, double big, double v, boolean coat, int seed) {
        double h = high * v;
        double la = 2 * Math.PI * FireMesh.rand(seed, 1);
        double lean = 0.3 * big;
        double lx = Math.cos(la) * lean;
        double lz = Math.sin(la) * lean;
        // the trunk: broad at its foot (sunk a little into the puddle), tapering to the top spike
        int n = 10;
        int cut = coat ? 8 : n;
        MochiArt.tubeBegin();
        for (int k = 0; k <= cut; k++) {
            double t = k / (double) n;
            MochiArt.tubePoint(x + lx * t * t, y - 0.3 + h * t, z + lz * t * t, (1.5 * big * Math.pow(1.0 - t, 1.25) + 0.03) * (coat && k == cut ? 0.9 : 1.0));
        }
        MochiArt.tube(sink, 12, CLAW_GREY, 0.0, 0.0);
        if (coat) {
            MochiArt.tubeBegin();
            for (int k = cut; k <= n; k++) {
                double t = k / (double) n;
                MochiArt.tubePoint(x + lx * t * t, y - 0.3 + h * t, z + lz * t * t, (1.5 * big * Math.pow(1.0 - t, 1.25) + 0.03) * (k == cut ? 1.08 : 1.0));
            }
            MochiArt.tube(sink, 12, MochiArt.HAKI, 0.0, 0.0);
        }
        // the blades up its sides: four layers, five, five, four, three round, each turned from the last
        // broad lobes hugging the trunk and sweeping up it, overlapping into one solid flame (never splayed out with gaps)
        int[] count = {6, 6, 5, 4};
        double[] at = {0.04, 0.22, 0.42, 0.6};
        double[] len = {0.56, 0.48, 0.4, 0.33};
        double[] out = {0.95, 0.8, 0.62, 0.45};
        for (int layer = 0; layer < count.length; layer++) {
            for (int k = 0; k < count[layer]; k++) {
                double a = 2 * Math.PI * (k + 0.5 * layer + 0.3 * FireMesh.rand(seed, layer * 10 + k)) / count[layer];
                double hb = h * at[layer];
                double tb = hb / Math.max(0.1, h);
                double rb = 1.5 * big * Math.pow(1.0 - tb, 1.25) * 0.7;
                double bx = x + lx * tb * tb + Math.cos(a) * rb;
                double by = y - 0.3 + hb;
                double bz = z + lz * tb * tb + Math.sin(a) * rb;
                double size = 0.85 + 0.3 * FireMesh.rand(seed, layer * 10 + k + 5);
                clawBlade(sink, bx, by, bz, Math.cos(a), Math.sin(a), out[layer] * big * size * v, high * len[layer] * size * v,
                    1.05 * big * size * (1.0 - 0.13 * layer), coat, seed + layer * 10 + k);
            }
        }
    }

    /**
     * 4.8.2: one blade of the claw from its foot (x, y, z) on the trunk, facing out along (ox, 0, oz) (unit, level): sweeping out
     * {@code reach} and up {@code tall}, turning upright toward its sharp point, {@code wide} across at its foot, thin edge to edge (a
     * rhombus in section), flat-shaded grey; its point (its last third) Haki black with Armament.
     */
    static void clawBlade(FireMesh.Sink sink, double x, double y, double z, double ox, double oz, double reach, double tall, double wide, boolean coat,
                          int seed) {
        int n = 7;
        // across the blade (level, square to its way out) and its thickness
        double wx = -oz;
        double wz = ox;
        double[][] ring = new double[n + 1][12];
        for (int k = 0; k <= n; k++) {
            double t = k / (double) n;
            // out fast at first, then up: a flame's tongue
            double o = reach * (1.0 - (1.0 - t) * (1.0 - t));
            double cx = x + ox * o;
            double cy = y + tall * Math.pow(t, 1.15);
            double cz = z + oz * o;
            double w = wide * Math.pow(1.0 - t, 0.7) + 0.01;
            double th = 0.22 * wide * (1.0 - t) + 0.01;
            // the blade's own facing: out and up along its way (its thickness across that)
            double ux = ox * (1.0 - t) * 0.8;
            double uy = 0.6 + 0.4 * t;
            double uz = oz * (1.0 - t) * 0.8;
            double ul = Math.sqrt(ux * ux + uy * uy + uz * uz);
            // its face's normal: square to across and to its way: out and down-ish (across x way)
            double nx = wz * uy / ul;
            double ny = (wx * uz - wz * ux) / ul;
            double nz = -wx * uy / ul;
            double[] r = ring[k];
            r[0] = cx + wx * w;
            r[1] = cy;
            r[2] = cz + wz * w;
            r[3] = cx + nx * th;
            r[4] = cy + ny * th;
            r[5] = cz + nz * th;
            r[6] = cx - wx * w;
            r[7] = cy;
            r[8] = cz - wz * w;
            r[9] = cx - nx * th;
            r[10] = cy - ny * th;
            r[11] = cz - nz * th;
        }
        double[] xyz = new double[12];
        int[] argb = new int[4];
        int tip = coat ? n - 2 : n + 1; // only the points black (the reference's thin black tips)
        for (int k = 0; k < n; k++) {
            int[] bands = k >= tip ? MochiArt.HAKI : CLAW_GREY;
            for (int f = 0; f < 4; f++) {
                int g = (f + 1) % 4;
                double[] a = ring[k];
                double[] b = ring[k + 1];
                xyz[0] = a[f * 3];
                xyz[1] = a[f * 3 + 1];
                xyz[2] = a[f * 3 + 2];
                xyz[3] = a[g * 3];
                xyz[4] = a[g * 3 + 1];
                xyz[5] = a[g * 3 + 2];
                xyz[6] = b[g * 3];
                xyz[7] = b[g * 3 + 1];
                xyz[8] = b[g * 3 + 2];
                xyz[9] = b[f * 3];
                xyz[10] = b[f * 3 + 1];
                xyz[11] = b[f * 3 + 2];
                // one flat shade a face (the reference's cel look)
                double e1x = xyz[3] - xyz[0];
                double e1y = xyz[4] - xyz[1];
                double e1z = xyz[5] - xyz[2];
                double e2x = xyz[9] - xyz[0];
                double e2y = xyz[10] - xyz[1];
                double e2z = xyz[11] - xyz[2];
                double fx = e1y * e2z - e1z * e2y;
                double fy = e1z * e2x - e1x * e2z;
                double fz = e1x * e2y - e1y * e2x;
                double fl = Math.sqrt(fx * fx + fy * fy + fz * fz);
                if (fl < 1.0E-9) {
                    continue;
                }
                int c = MochiArt.shade((xyz[0] + xyz[6]) * 0.5, (xyz[1] + xyz[7]) * 0.5, (xyz[2] + xyz[8]) * 0.5, fx / fl, fy / fl, fz / fl, bands, 1.0);
                argb[0] = c;
                argb[1] = c;
                argb[2] = c;
                argb[3] = c;
                sink.quad(xyz, argb);
            }
        }
    }

    /**
     * One spike of the claw from its foot (x, y, z) to its tip (x + ox, y + up, z + oz), curling back in at its tip by {@code curl} (the
     * claws: out and back in, as a talon), {@code r} its foot's half width: a lumpy tapering tube of mochi, its last third Haki black
     * with Armament.
     */
    static void clawSpike(FireMesh.Sink sink, double x, double y, double z, double ox, double up, double oz, double curl, double r, boolean coat,
                          double age, int seed) {
        int n = 10;
        double ol = Math.max(1.0E-6, Math.hypot(ox, oz));
        double[] px = new double[n + 1];
        double[] py = new double[n + 1];
        double[] pz = new double[n + 1];
        double[] pr = new double[n + 1];
        for (int k = 0; k <= n; k++) {
            double t = k / (double) n;
            // out along a curve (most of it low), up the whole way, the tip curled back in toward the middle
            double o = Math.pow(t, 0.65) - curl / Math.max(0.3, ol) * t * t * t;
            px[k] = x + ox * o;
            py[k] = y + up * t;
            pz[k] = z + oz * o;
            double lump = 1.0 + 0.1 * Math.sin(t * 8.0 + seed + age * 0.05);
            pr[k] = r * Math.pow(1.0 - t, 1.05) * lump + 0.015;
        }
        int cut = coat ? (int) Math.round(n * 0.62) : n;
        MochiArt.tubeBegin();
        for (int k = 0; k <= cut; k++) {
            MochiArt.tubePoint(px[k], py[k], pz[k], pr[k] * (coat && k == cut ? 0.9 : 1.0));
        }
        MochiArt.tube(sink, 10, MochiArt.MOCHI, 0.0, 0.0);
        if (coat) {
            // the tip coated in Haki: a sleeve a little wider than the mochi where it begins, so its edge covers the seam cleanly
            MochiArt.tubeBegin();
            for (int k = cut; k <= n; k++) {
                MochiArt.tubePoint(px[k], py[k], pz[k], pr[k] * (k == cut ? 1.08 : 1.0));
            }
            MochiArt.tube(sink, 10, MochiArt.HAKI, 0.0, 0.0);
        }
    }

    /** 4.8.2: a round puddle of mochi on the ground at (x, y, z), {@code radius} round, {@code thick} high in its middle (a lens). */
    static void clawPuddle(FireMesh.Sink sink, double x, double y, double z, double radius, double thick, double age, int seed) {
        if (radius < 0.05) {
            return;
        }
        int rings = 6;
        int around = 24;
        double[] xyz = new double[12];
        int[] argb = new int[4];
        for (int i = 0; i < rings; i++) {
            for (int j = 0; j < around; j++) {
                for (int c = 0; c < 4; c++) {
                    int ii = i + (c == 1 || c == 2 ? 1 : 0);
                    int jj = j + (c >= 2 ? 1 : 0);
                    double a = 2 * Math.PI * jj / around;
                    double edge = radius * (1.0 + 0.09 * Math.sin(3 * a + seed) + 0.05 * Math.sin(7 * a + seed * 1.3 + age * 0.03));
                    double f = ii / (double) rings;
                    double rr = edge * f;
                    double h = thick * Math.sqrt(Math.max(0.0, 1.0 - f * f));
                    xyz[c * 3] = x + Math.cos(a) * rr;
                    xyz[c * 3 + 1] = y + 0.02 + h;
                    xyz[c * 3 + 2] = z + Math.sin(a) * rr;
                    // its slope outward: steeper toward the rim
                    double slope = f < 0.999 ? thick * f / (edge * Math.sqrt(Math.max(1.0E-4, 1.0 - f * f))) : 2.0;
                    double nx = Math.cos(a) * slope;
                    double nz = Math.sin(a) * slope;
                    double nl = Math.sqrt(nx * nx + 1.0 + nz * nz);
                    argb[c] = MochiArt.shade(xyz[c * 3], xyz[c * 3 + 1], xyz[c * 3 + 2], nx / nl, 1.0 / nl, nz / nl, MochiArt.MOCHI, 1.0);
                }
                sink.quad(xyz, argb);
            }
        }
    }

    /**
     * 4.8.2: Mochi Muddle's sheet of dough on the ground at (x, y, z) (the user's feet), flowing out along (wx, wz) (flat, unit),
     * {@code age} ticks from the splash: one smooth surface lying on the ground (thickest down its middle, thinning to nothing at its
     * edges): a pool round the user, a mound at first that flattens; from MUDDLE_RUN a tongue of it flowing out ahead at MUDDLE_SPEED, its
     * front rounded with a thicker lip rolling ahead of it, its sides softly wavy, widening a little after the front has passed.
     */
    static void muddleSheet(FireMesh.Sink sink, double x, double y, double z, double wx, double wz, double age, int seed, double fade) {
        double pool = ease(age / 5.0);
        if (pool < 0.02 || fade < 0.02) {
            return;
        }
        double px = -wz;
        double pz = wx;
        double reach = muddleReach(age);
        double back = -MUDDLE_POOL * pool;
        double end = Math.max(reach, MUDDLE_POOL * pool);
        int nu = Math.min(48, (int) Math.ceil((end - back) / 0.3) + 1);
        int nv = 12;
        double[] xyz = new double[12];
        int[] argb = new int[4];
        double[] at = new double[4];
        for (int i = 0; i < nu; i++) {
            for (int j = 0; j < nv; j++) {
                for (int c = 0; c < 4; c++) {
                    int ii = i + (c == 1 || c == 2 ? 1 : 0);
                    int jj = j + (c >= 2 ? 1 : 0);
                    double u = back + (end - back) * ii / nu;
                    double t = -1.0 + 2.0 * jj / nv;
                    sheetPoint(u, Math.sin(Math.PI * 0.5 * t), age, seed, pool, reach, fade, at);
                    double v = at[0];
                    xyz[c * 3] = x + wx * u + px * v;
                    xyz[c * 3 + 1] = y + 0.02 + at[1];
                    xyz[c * 3 + 2] = z + wz * u + pz * v;
                    // its slope across (at[2]) and along (at[3]) make its normal
                    double nx = -(wx * at[3] + px * at[2]);
                    double nz = -(wz * at[3] + pz * at[2]);
                    double nl = Math.sqrt(nx * nx + 1.0 + nz * nz);
                    argb[c] = MochiArt.shade(xyz[c * 3], xyz[c * 3 + 1], xyz[c * 3 + 2], nx / nl, 1.0 / nl, nz / nl, MochiArt.MOCHI, 1.0);
                }
                sink.quad(xyz, argb);
            }
        }
    }

    /**
     * 4.8.2: the Muddle sheet's point {@code u} along and {@code s} across (-1 to 1, edge to edge): into out (its offset across, its
     * height over the ground, its slope across, its slope along).
     */
    static double[] sheetPoint(double u, double s, double age, int seed, double pool, double reach, double fade, double[] out) {
        double h0 = sheetHalf(u, age, seed, pool, reach);
        double h = sheetHeight(u, s, age, pool, reach, fade);
        out[0] = s * h0;
        out[1] = h;
        double e = 0.05;
        double hw = Math.max(0.05, h0);
        // across: the height's change per block sideways; along: per block forward (the edge moving with it)
        out[2] = (sheetHeight(u, Math.min(1.0, s + e), age, pool, reach, fade) - sheetHeight(u, Math.max(-1.0, s - e), age, pool, reach, fade))
            / (2.0 * e * hw);
        out[3] = (sheetHeight(u + e, s, age, pool, reach, fade) - sheetHeight(u - e, s, age, pool, reach, fade)) / (2.0 * e);
        return out;
    }

    /** 4.8.2: the Muddle sheet's half width {@code u} along: the round pool, the tongue flowing out, its rounded front. */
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

    /** 4.8.2: the Muddle sheet's height {@code u} along, {@code s} across (thinning to nothing at its edges). */
    static double sheetHeight(double u, double s, double age, double pool, double reach, double fade) {
        double lens = Math.sqrt(Math.max(0.0, 1.0 - s * s));
        // a mound round the user's legs at first, flattening; the lip rolling ahead at the front while it flows; a faint ripple
        double mound = 0.42 * (1.0 - smooth((age - 12.0) / 10.0)) * Math.exp(-u * u / 1.2);
        double flowing = reach > 0.0 && reach < MUDDLE_LENGTH ? 1.0 : 0.45;
        double lip = reach > 0.0 ? 0.12 * flowing * Math.exp(-(reach - 0.45 - u) * (reach - 0.45 - u) / 0.25) : 0.0;
        double ripple = 0.012 * Math.sin(u * 4.0 - age * 0.35);
        return (0.07 + mound + lip + ripple) * lens * fade * pool;
    }

    /**
     * Mochi Muddle (X): its splash at (x, y, z) (the ground at the user's feet) and the puddle running from it along (wx, wz) (flat,
     * unit); {@code age} ticks from the splash (from -4: the dough engulfing the user just before it).
     */
    public static void muddle(FireMesh.Sink sink, double x, double y, double z, double wx, double wz, double age, int seed) {
        if (age < -4.0 || age > MUDDLE_LIE) {
            return;
        }
        double px = -wz;
        double pz = wx;
        double fade = 1.0 - smooth((age - MUDDLE_LIE + 14.0) / 14.0);
        // ---- the user engulfed in a block of dough (frame 48), bursting into the splash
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
        // ---- the splash (frames 50 to 58): a column of dough thrown up and falling back, a crown of splashes, droplets flung everywhere
        if (age < 16.0) {
            double up = Math.sin(Math.PI * Math.min(1.0, age / 14.0));
            double top = 3.8 * up;
            if (top > 0.2) {
                MochiArt.tubeBegin();
                for (int k = 0; k <= 8; k++) {
                    double t = k / 8.0;
                    double wob = 0.18 * Math.sin(t * 5.0 + age * 0.6) * t;
                    MochiArt.tubePoint(x + px * wob - wx * 0.4 * t * t, y + top * t, z + pz * wob - wz * 0.4 * t * t, (0.75 - 0.45 * t) * (0.5 + 0.5 * up));
                }
                MochiArt.tube(sink, 12, MochiArt.MOCHI, 0.0, 0.0);
                MochiArt.ball(sink, x - wx * 0.4, y + top, z - wz * 0.4, 0.45 * up + 0.1, 0, 1, 0, 1.1, 0.25, age, seed + 3, MochiArt.MOCHI);
            }
            for (int k = 0; k < 12; k++) {
                double a = 2 * Math.PI * (k + FireMesh.rand(seed, k + 10)) / 12.0;
                double t = age / 16.0;
                double sp = 2.0 + 3.0 * FireMesh.rand(seed, k + 20);
                double h = (1.5 + 2.5 * FireMesh.rand(seed, k + 30)) * t * 4.0 - 7.0 * t * t * 4.0 * 0.6;
                if (h < -0.1 && t > 0.3) {
                    continue;
                }
                MochiArt.ball(sink, x + Math.cos(a) * sp * t * 1.6, y + 0.3 + Math.max(0.0, h), z + Math.sin(a) * sp * t * 1.6,
                    0.18 * (1.0 - 0.5 * t) + 0.05, Math.cos(a), 0.5, Math.sin(a), 1.5, 0.1, age, seed + 40 + k, MochiArt.MOCHI);
            }
            // the crown: splashes standing up round the column's foot, leaning out
            double crown = Math.sin(Math.PI * Math.min(1.0, age / 10.0));
            for (int k = 0; k < 9 && crown > 0.05; k++) {
                double a = 2 * Math.PI * (k + 0.4 * FireMesh.rand(seed, k + 60)) / 9.0;
                double r = 0.9 + 0.5 * crown;
                double bx = x + Math.cos(a) * r;
                double bz = z + Math.sin(a) * r;
                double h = (0.7 + 0.6 * FireMesh.rand(seed, k + 70)) * crown;
                MochiArt.cone(sink, bx, y + 0.05, bz, bx + Math.cos(a) * h * 0.6, y + h, bz + Math.sin(a) * h * 0.6, 0.16, MochiArt.MOCHI);
            }
        }
        // ---- 4.8.2 (the owner: "The mat that it leaves on the floor, it's very unrealistic the way it spreads ... The mats should spread
        // more realistically, like on the floor"): no separate lumps nor spikes any more: one sheet of dough flowing out over the ground
        // as a thick liquid does (muddleSheet)
        double spread = smooth((age - 4.0) / 10.0) * fade;
        double reach = muddleReach(age);
        muddleSheet(sink, x, y, z, wx, wz, age, seed, fade);
        // ---- splats thrown round it
        for (int k = 0; k < 8 && spread > 0.02; k++) {
            double a = 2 * Math.PI * FireMesh.rand(seed, k + 300);
            double d = 2.4 + 2.4 * FireMesh.rand(seed, k + 310);
            double r = (0.18 + 0.22 * FireMesh.rand(seed, k + 320)) * spread;
            MochiArt.blob(sink, x + Math.cos(a) * d + wx * reach * 0.4, y + 0.04, z + Math.sin(a) * d + wz * reach * 0.4, Math.cos(a), 0, Math.sin(a), 0, 1,
                0, r * 1.5, 0.04, r, 0.8, 0.3, age, seed + 330 + k, MochiArt.MOCHI, 1.0);
        }
        // ---- faint swirls of wind over the pool (frames 60 to 96)
        if (age > 2.0 && age < 50.0) {
            double sw = Math.sin(Math.PI * (age - 2.0) / 48.0);
            for (int k = 0; k < 3; k++) {
                double r = 2.4 + 0.9 * k + 0.03 * age;
                FireMesh.ring(sink, x, y + 0.25 + 0.15 * k, z, 0, 1, 0, r, 0.06, 0.04, 0xFFFFFF, 0.22 * sw);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ Lotus Mochi Combo
    // 3.6.3 (the owner: "do not give up until the moves look exactly like the reference GIFs ... to very minute detail"): the
    // reference's Lotus Dough Combo read frame by frame and timed in ticks (next-ai-3.6.3.md G): a ribbon of dough swoops out of the
    // user and curls into a swirl beside them (tick 0 to 4), the swirl balls up (to 12) and flashes white in rings (12), a big donut
    // stands out of the flash (15) ringed in thin shock rings, dough dripping off it, a second flash (31) and its fist punches out into
    // the one aimed at (34), who is thrown high (39), struck in the air three times (57, 67, 78), driven down by a giant fist out of a
    // donut above (87, falling from 96) into the ground (106): a white flash, a flat splat of dough, rocks thrown, a ring rising.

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
     * The blows in the air, the giant fist over the body, the fall, the ground. 3.6.4 (the owner: "pushed in ragdoll from side to side
     * depending where he was punched from basically from donut to donut carrying basically being glued with each punch to the next,
     * fast"): a blow every 6 ticks, each carrying the body {@link #LOTUS_CARRY} ticks across to the next donut.
     */
    public static final int[] LOTUS_AIR = {50, 56, 62, 68};
    public static final int LOTUS_DROP = 69;
    public static final int LOTUS_FALL = 73;
    public static final int LOTUS_GROUND = 82;
    /** How long a blow in the air carries the body, glued to its fist, across to the next donut (ticks). */
    public static final double LOTUS_CARRY = 3.0;
    /**
     * Where the body is after the launch and after each blow in the air (the owner's sketch: knocked from donut to donut, side to side):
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
     * 3.6.4: a Lotus blow in the air (the owner: "from donut to donut carrying basically being glued with each punch to the next, fast"):
     * a donut puffing up at (x, y, z) beyond the body, its hole to the way its fist strikes (wx, wy, wz) (unit); its fist punches out
     * onto the body's middle (bx, by, bz) at the blow ({@code age} 0) and stays glued to it as it carries it on, its arm stretching,
     * then snaps back; a white burst and shock rings where it strikes; {@code age} ticks from the blow (from -{@link #LOTUS_AIR_EARLY}).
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
    // 3.6.3, after the reference's Chestnut read frame by frame (next-ai-3.6.3.md G): a comet of dough flung straight up out of the
    // hand curls into a swirl high over the user, balls up and flashes (to CHESTNUT_FORM), and a dark spiked disc (Haki black with
    // Armament, white without) hangs there tilted toward the aim, ringed in thin white light, firing a spike down a white tracer at the
    // nearest foe every CHESTNUT_EVERY ticks (a white-blue spark star where it strikes) for CHESTNUT_FIRE ticks; then it turns white,
    // falls flat onto the user and splats into a puddle round their feet (CHESTNUT_FALL).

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
                MochiArt.blob(sink, x, y, z, ax, 0, az, 0, 1, 0, 0.85 * ball, 0.8 * ball, 0.85 * ball, 0.9, 0.2, age, seed, MochiArt.MOCHI, 1.0);
            }
        }
        // ---- the flash out of the ball (frame 32)
        if (age >= CHESTNUT_FORM - 4.0 && age < CHESTNUT_FORM + 5.0) {
            double f = (age - CHESTNUT_FORM + 4.0) / 9.0;
            MochiArt.glow(sink, x, y, z, 1.2 + 1.0 * ease(f), 0xFFFFFF, 0.95 * (1.0 - smooth(f)));
            shockRings(sink, x, y, z, ax, az, 1.0 + 1.6 * ease(f), 0.7 * (1.0 - smooth(f)), seed + 5);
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
                MochiArt.blob(sink, x, ground + 0.05, z, 1, 0, 0, 0, 1, 0, 1.6 * ease(sp / 3.0), 0.12 * stay, 1.4 * ease(sp / 3.0), 0.85, 0.35, age,
                    seed + 7, MochiArt.MOCHI, 1.0);
                for (int k = 0; k < 10; k++) {
                    double a = 2 * Math.PI * (k + FireMesh.rand(seed, k + 400)) / 10.0;
                    double d = (1.6 + 0.9 * FireMesh.rand(seed, k + 410)) * ease(sp / 3.0);
                    MochiArt.blob(sink, x + Math.cos(a) * d, ground + 0.04, z + Math.sin(a) * d, Math.cos(a), 0, Math.sin(a), 0, 1, 0,
                        0.45 * stay, 0.035, 0.1, 0.9, 0.1, age, seed + 420 + k, MochiArt.MOCHI, 1.0);
                }
            }
            splat(sink, x, ground + 0.3, z, 0, 1, 0, 1.1, sp, seed + 9);
            if (sp < 10.0) {
                FireMesh.ring(sink, x, ground + 0.1, z, 0, 1, 0, 1.2 + 1.8 * ease(sp / 10.0), 0.08, 0.05, 0xFFFFFF, 0.5 * (1.0 - sp / 10.0));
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
        // the thin white ring of light round it (frames 36 to 50), turning, fainter later
        double glowRing = (0.55 - 0.3 * clamp((age - CHESTNUT_FORM) / 30.0)) * form * (1.0 - white);
        FireMesh.ring(sink, dx, dy, dz, tx, ty, tz, big * (1.45 + 0.08 * Math.sin(age * 0.3)), 0.05, 0.0, 0xFFFFFF, glowRing);
        FireMesh.ring(sink, dx, dy, dz, tx * 0.8 + px * 0.6, ty, tz * 0.8 + pz * 0.6, big * 1.7, 0.035, 0.0, 0xFFFFFF, glowRing * 0.6);
        if (!over && fired < 2.5) {
            MochiArt.glow(sink, dx + tx * big * 0.2, dy + ty * big * 0.2, dz + tz * big * 0.2, 0.6, 0xFFFFFF, 0.5 * (1.0 - fired / 2.5));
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

    /** A Chestnut spike's flight (ticks), then its spark. */
    public static final double SPIKE_LIFE = 7.0;

    /**
     * A spike shot from (fx, fy, fz) onto (tx, ty, tz) (the reference's frames 46 to 62): a thin white tracer drawn the whole way at
     * once, a small black spike racing down it in two ticks, a white-blue star of sparks where it strikes; {@code age} ticks in.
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
        // the tracer: the whole way, thin, fading
        if (age < 4.0) {
            FireMesh.ray(sink, fx, fy, fz, ux, uy, uz, dl, 0.03, 0, 0.0, 0xFFFFFF, 0.7 * (1.0 - age / 4.0));
        }
        // the spike racing down it
        double t = Math.min(1.0, age / 2.0);
        if (age < 2.5) {
            double hx = fx + dx * t;
            double hy = fy + dy * t;
            double hz = fz + dz * t;
            double len = 0.5;
            MochiArt.cone(sink, hx - ux * len, hy - uy * len, hz - uz * len, hx, hy, hz, 0.08, MochiArt.HAKI);
        }
        // the strike: a white-blue star of sparks
        if (age >= 1.8) {
            double f = (age - 1.8) / (SPIKE_LIFE - 1.8);
            MochiArt.glow(sink, tx, ty, tz, 0.45 + 0.4 * f, 0xDDEBFF, 0.85 * (1.0 - f));
            for (int k = 0; k < 8; k++) {
                double a = 2 * Math.PI * k / 8.0 + 0.4;
                double up = (k % 3 - 1) * 0.6;
                double ul = Math.sqrt(1.0 + up * up);
                FireMesh.ray(sink, tx, ty, tz, Math.cos(a) / ul, up / ul, Math.sin(a) / ul, 0.5 + 0.6 * ease(f * 2.0), 0.03, 0, 0.0,
                    k % 2 == 0 ? 0xFFFFFF : 0x9CC8FF, 0.9 * (1.0 - f));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ Mochi Anemone
    // 3.6.3, after the reference's Anemone read frame by frame (next-ai-3.6.3.md G): about twenty small donuts pop up scattered over
    // the area at every height, more stand half sunk in the ground round it like arches; long Haki bars shoot out of them into the area,
    // several at once, a white burst where each leaves its donut and where it lands; a see-through white dome glows over it, swirls of
    // white and pale blue wind round it, rocks lie torn up round a dark crater; let go, a last flash and the dome bursts into splashes,
    // the donuts puff away, and white splats lie over the ground fading (ANEMONE_LINGER).

    /** Mochi Anemone: how many donuts hang over its area (and how many stand in the ground round it), the highest, how long it lingers. */
    public static final int ANEMONE_DONUTS = 26;
    /**
     * The owner: "should take a little longer for it to start actually throwing the punches. So the enemy has a chance to get away":
     * the donuts gather one by one over this many ticks before the first fist (MochiMoves.anemone waits for it).
     */
    public static final int ANEMONE_WINDUP = 30;
    static final double ANEMONE_STEP = (ANEMONE_WINDUP - 4.0) / ANEMONE_DONUTS;
    public static final int ANEMONE_ARCHES = 8;
    public static final double ANEMONE_HIGH = 5.5;
    public static final double ANEMONE_LINGER = 50.0;
    /** 3.6.3: the reference's Anemone donuts are small (their outer radius). */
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
                // the white burst as the bar leaves its donut (frame 22)
                MochiArt.glow(sink, cx, cy, cz, big * 1.6, 0xFFFFFF, 0.7 * (1.0 - pa / 2.5));
                FireMesh.ring(sink, cx, cy, cz, dx / dl, dy / dl, dz / dl, big * (1.3 + 0.8 * pa / 2.5), 0.05, 0.0, 0xFFFFFF, 0.6 * (1.0 - pa / 2.5));
            }
            if (pa >= 1.5 && pa < 5.0) {
                // and where it lands
                double g = (pa - 1.5) / 3.5;
                MochiArt.glow(sink, tx, ty, tz, 0.6 + 0.8 * g, 0xFFFFFF, 0.75 * (1.0 - g));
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
                donut(sink, x + ax * r, y + 0.05, z + az * r, -az, 0, ax, 0.55, f, 0.0, 0, 0.0, 0, 0, 0, coat, age, seed + 100 + k, false);
            }
        }
        MochiArt.low = wasLow;
        // toward the eye (eye-relative points): the dome's rim faces the one looking
        double el = Math.max(1.0E-6, Math.sqrt(x * x + (y + 1.0) * (y + 1.0) + z * z));
        double nx = -x / el;
        double ny = -(y + 1.0) / el;
        double nz = -z / el;
        // ---- the see-through white dome over it (frames 30 to 196), brighter as the bars strike, its last flash at the end
        double dome = smooth((age - 6.0) / 6.0) * form * (over ? 1.0 - smooth((ended - 2.0) / 5.0) : 1.0);
        int live = 0;
        for (int s = 0; s < count; s++) {
            if (strikes[s * 5 + 4] >= 1.5 && strikes[s * 5 + 4] < 4.0) {
                live++;
            }
        }
        double flash = over ? Math.max(0.0, 1.0 - ended / 4.0) : 0.0;
        if (dome > 0.02) {
            double r = radius * 1.05;
            // the reference's dome glows bright white (frames 30 to 196)
            MochiArt.glow(sink, x, y + 0.4, z, r * (1.1 + 0.15 * flash), 0xFFFFFF, Math.min(0.9, (0.5 + 0.07 * live + 0.4 * flash) * dome));
            MochiArt.glow(sink, x, y + 0.6, z, r * 0.6, 0xFFFFFF, Math.min(0.9, (0.35 + 0.08 * live) * dome));
            FireMesh.ring(sink, x, y + 0.2, z, nx, ny, nz, r, 0.12, 0.0, 0xFFFFFF, 0.55 * dome);
            FireMesh.ring(sink, x, y + 0.2, z, nx, ny, nz, r * 0.82, 0.06, 0.0, 0xFFFFFF, 0.3 * dome);
            // swirls of wind round it, white low and pale blue high (frames 30 to 196)
            for (int k = 0; k < 3; k++) {
                double spin = age * (0.05 + 0.02 * k) + k * 2.1;
                double tilt = 0.5 + 0.25 * k;
                double ux = Math.cos(spin) * tilt;
                double uz = Math.sin(spin) * tilt;
                double ul = Math.sqrt(ux * ux + 1.0 + uz * uz);
                FireMesh.ring(sink, x, y + 1.0 + 0.6 * k, z, ux / ul, 1.0 / ul, uz / ul, radius * (1.15 + 0.2 * k), 0.07, 0.0, 0xFFFFFF, 0.28 * dome);
            }
            for (int k = 0; k < 2; k++) {
                double a = 2 * Math.PI * FireMesh.rand(seed, k + 140) + age * 0.04;
                FireMesh.ring(sink, x + Math.cos(a) * radius * 0.6, y + ANEMONE_HIGH + 1.0, z + Math.sin(a) * radius * 0.6, Math.cos(a) * 0.4, 1.0,
                    Math.sin(a) * 0.4, radius * 0.9, 0.08, 0.0, 0x9FE9FF, 0.3 * dome);
            }
        }
        // ---- the ground torn: a dark crater in the middle, rocks round it (frames 48 on)
        double torn = smooth((age - 8.0) / 8.0) * (over ? 1.0 - smooth((ended - ANEMONE_LINGER + 10.0) / 10.0) : 1.0);
        if (torn > 0.02) {
            MochiArt.blob(sink, x, y + 0.02, z, 1, 0, 0, 0, 1, 0, radius * 0.4 * torn, 0.015, radius * 0.34 * torn, 0.8, 0.3, 0, seed + 160, MochiArt.HAKI,
                1.0);
            for (int k = 0; k < 10; k++) {
                double a = 2 * Math.PI * FireMesh.rand(seed, k + 170);
                double r = radius * (0.45 + 0.8 * FireMesh.rand(seed, k + 180));
                com.hexhaki.piece.ironfist.IronArt.chunk(sink, x + Math.cos(a) * r, y + 0.12, z + Math.sin(a) * r, 0.25 + 0.25 * FireMesh.rand(seed, k + 190),
                    k * 1.7, seed + 200 + k, torn);
            }
        }
        // ---- let go: the dome bursts into splashes (frame 204), then white splats lie over the ground fading (to 270)
        if (over) {
            if (ended < 12.0) {
                for (int k = 0; k < 5; k++) {
                    double a = 2 * Math.PI * k / 5.0 + 0.3;
                    splat(sink, x + Math.cos(a) * radius * 0.5, y + 0.6, z + Math.sin(a) * radius * 0.5, Math.cos(a), 0.6, Math.sin(a), 1.2, ended * 1.2,
                        seed + 220 + k);
                }
            }
            double lie = smooth(ended / 4.0) * (1.0 - smooth((ended - ANEMONE_LINGER + 18.0) / 18.0));
            if (lie > 0.02) {
                for (int k = 0; k < 14; k++) {
                    double a = 2 * Math.PI * FireMesh.rand(seed, k + 240);
                    double r = radius * 1.6 * Math.sqrt(FireMesh.rand(seed, k + 250));
                    double sp = (0.3 + 0.5 * FireMesh.rand(seed, k + 260)) * lie;
                    MochiArt.blob(sink, x + Math.cos(a) * r, y + 0.03, z + Math.sin(a) * r, Math.cos(a), 0, Math.sin(a), 0, 1, 0, sp * 1.6, 0.03, sp,
                        0.85, 0.3, 0, seed + 270 + k, MochiArt.MOCHI, 1.0);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ Buzz Cut Mochi
    // 3.6.3, after the reference's Buzzcut read frame by frame (next-ai-3.6.3.md G) and the owner's own cinematic (next-ai-3.2.2.md 8zzv
    // 10; the owner chose the GIF's horizontal whirl: next-ai-3.6.3.md F 8): the user becomes an upright wheel of white dough rolling
    // where they look (a double row of the ground torn up behind it); meeting a foe it unrolls fluidly into the user, whose right forearm
    // swells into a long spiked mace of glossy Haki black flickering red; a heavy horizontal swing sticks whoever it meets to it (anyone
    // near too), they are whirled round the user (a white vortex of motion on the ground), lifted overhead, a beat, slammed down under it
    // into a black star of a crater; the arm shrinks back. Ticks from the catch: BUZZ_*.

    /** The wheel's radius, the longest roll (ticks), its top speed (blocks a tick). */
    public static final double BUZZ_WHEEL = 1.3;
    public static final int BUZZ_ROLL = 60;
    public static final double BUZZ_SPEED = 0.95;
    /** From the catch: unrolled, the swing's blow, the whirl's end, overhead, the slam begins, the ground, the arm back, all done. */
    public static final double BUZZ_UNROLL = 4.0;
    // 4.8.2 (the owner: "it's too fast, and there's not enough swings. Like it should be like starting with a slow spin around, like
    // dragging anything that it catches, like a slow spin. Okay, like really slow, and then increasing speed in the thing getting wider
    // ... and then hanging up in like it just hangs up in the air a little bit for like 2 seconds, and then it's slammed down hard"):
    // the whirl over 113 ticks from a crawl to a blur, raised over 10, hung overhead 40 (2 s), slammed in 3
    public static final int BUZZ_HIT = 7;
    public static final double BUZZ_WHIRL = 120.0;
    public static final double BUZZ_RAISED = 130.0;
    public static final double BUZZ_DOWN = 170.0;
    public static final int BUZZ_SLAM = 173;
    public static final double BUZZ_BACK = 183.0;
    public static final double BUZZ_END = 193.0;
    public static final double BUZZ_CRATER_LIFE = 110.0;
    /** The whirl's turns (4.8.2: 8, were 5), the mace's reach: unrolled, whirling at its longest. */
    public static final double BUZZ_TURNS = 8.0;
    /** 3.6.8 (the owner: "the awakened version of Buzz Cut should create a much bigger crater and spin 2 more times"): Scorching's. */
    public static final double SCORCH_TURNS = BUZZ_TURNS + 2.0;
    /** 4.8.2: the whirl's share of its turns that grows as the time does (the rest speeding up: a crawl at first, a blur at its end). */
    static final double WHIRL_EVEN = 0.12;
    static final double WHIRL_POWER = 2.4;
    /** How much bigger Scorching Buzz Cut's crater is than Buzz Cut's (every piece of it scaled about its middle). */
    public static final double SCORCH_CRATER_SCALE = 1.9;
    /** 4.8.7: Scorching Buzz Cut's slam's explosion (Grilled Mochi's, {@link #boom}) this big: about its blast's 13 blocks round. */
    public static final double SCORCH_BOOM_SIZE = 11.0;
    public static final double BUZZ_REACH = 3.4;
    /** 3.6.8 (the owner: "with the more it spins the wider it should get ... I just want the thing to be wider"): 6.5 before. */
    public static final double BUZZ_REACH_MOST = 14.0;
    /** 3.6.3 (the owner: "the arm increases to insane ammounts and then slams into the ground"): raised overhead, then slammed this far. */
    public static final double BUZZ_REACH_UP = 16.0;
    public static final double BUZZ_REACH_SLAM = 13.0;
    /** How long a slab torn up behind the wheel lies (ticks), and how far apart they are torn along its way (blocks). */
    public static final double BUZZ_TILES = 100.0;
    public static final double BUZZ_TILE_GAP = 0.6;
    /** The most points of the wheel's way kept (its longest roll at its top speed, a slab pair each). */
    public static final int BUZZ_PATH_MOST = 112;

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
            // 3.6.8: a spiral: the further round it has whirled, the further out the arm has stretched (the owner's sketch: a spiral
            // widening from the user outward)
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
     * 3.6.3 (the owner's clip from the show: the mace ball ENORMOUS, the one caught a tiny figure stuck among its spikes): the spiked
     * ball's radius {@code t} ticks after the catch: growing with the arm's reach to {@link #BUZZ_BALL} at the top of the raise.
     */
    public static double buzzBall(double t) {
        return 0.25 + (BUZZ_BALL - 0.25) * buzzSwell(t) * Math.min(1.0, 0.45 + buzzReach(t) * 0.06);
    }

    /**
     * Where the {@code k}-th one caught by Buzz Cut Mochi has their feet {@code t} ticks after the catch, for a user standing at (fx, fy,
     * fz) who faced {@code yaw0} (the game's yaw): stuck on the giant ball's surface (on its top as it whirls and is raised, side by
     * side), crushed under it on the ground from the slam (the owner: "The opponent must be underneath the forearm when it connects with
     * the ground"); into out (x, y, z).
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
        // 4.8.2 (the owner: "They're being dragged on top of the massive mace instead of being like along with it ... They should be in
        // front of the hammer at all times, like as if they're stuck to it ... in the face they got caught on"): pressed onto the ball's
        // leading face, the side it is driven toward: round the whirl the way it turns, over the raise and the slam the way it comes
        // down (forward at the top, under it at the ground)
        double tt = Math.min(t, BUZZ_SLAM);
        double[] arm = buzzArm(tt, fx, fy, fz, yaw0, new double[8], turns);
        double ball = buzzBall(tt);
        double cx = arm[0] + arm[3] * arm[6];
        double cy = arm[1] + arm[4] * arm[6];
        double cz = arm[2] + arm[5] * arm[6];
        // round the whirl: level, square to the arm, the way the turn drives it. 4.8.7 (the owner: "the entity is not being stuck in
        // front of the mace. It's being stuck behind it"): this had the sign the wrong way round (the whirl turns the yaw down, so the
        // ball goes the way (arm z, -arm x)): the body sat on the trailing face the whole whirl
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
     * 4.8.2 (the owner: "the arm is not turning into the mochi when it's meant to ... the body is always turning into the mochi. That's
     * the point of this fruit"): the raised right arm itself is mochi (the real one hidden): from the shoulder up to where the mace's band
     * goes on out of it (buzzArm's start, (hx, hy, hz)), one with the band (as thick where they meet), a user standing at (fx, fy, fz) who
     * faced {@code yaw0} at the catch; (dx, dy, dz) the band's way on out of it.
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
        // 3.6.9 (the owner: "the body of the player is not meant to move at all, its only the right arm"): the shoulder stays where it
        // was at the catch (the user's right: (-cos, -sin) of the yaw they faced), only the arm swings round from it
        double r0 = Math.toRadians(yaw0);
        double rx = -Math.cos(r0);
        double rz = -Math.sin(r0);
        double lift = buzzLift(t);
        double mx = fwx * Math.cos(lift);
        double my = Math.sin(lift);
        double mz = fwz * Math.cos(lift);
        // 4.8.2 (the owner: "the buzzcut mochi needed an animation as well while the thing is spinning ... one arm to the side and then one
        // arm in the air spinning that thing"): the mace comes out of the raised right hand (the arm itself drawn, raised straight up in
        // the whirl: tools/mochi_anims.buzz), and for the raise and the slam the arm lies along the mace
        double hold = smooth(t / 5.0);
        double m = smooth((t - BUZZ_WHIRL) / (BUZZ_RAISED - BUZZ_WHIRL));
        // the owner (after 4.8.2: "there's no swinging animation. Your arm should be like waving around"): through the whirl the raised
        // hand leans out after the mace, so the arm circles round with it instead of standing straight up like a stick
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
     * How the mace's elastic band bows {@code t} ticks after the catch: into out (the way it bows x, y, z (unit), how far in blocks).
     * 3.6.4 (the owner: "the end of the arm is heavier so ... the heavy end should always be after the mochi elastic part"): the band
     * leads the motion and the heavy ball trails after it, so it bows toward where the arm is going (the faster and longer, the more),
     * and it always sags a little under the ball's weight; never back against its swing (3.6.3 bowed it backward: an arch over the
     * slam where the owner drew it hanging under).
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
     * {@code speed} (0 to 1 of its top), {@code form} (0 to 1: forming out of the body, or unrolling back into it); {@code age} ticks.
     */
    public static void buzzWheel(FireMesh.Sink sink, double x, double y, double z, double wx, double wz, double rolled, double speed, double form,
                                 double age, int seed) {
        if (form < 0.02) {
            return;
        }
        double ax = -wz;
        double az = wx;
        double r = BUZZ_WHEEL;
        // pressed against the ground as it rolls (the owner: "slightly deform and compress against the ground")
        double press = 0.07 * speed * form;
        donut(sink, x, y - press, z, ax, 0, az, r, form, -rolled / r, 0, 0.0, 0, 0, 0, false, age, seed, false);
        MochiArt.blob(sink, x, y - r * form + 0.12, z, wx, 0, wz, 0, 1, 0, r * 0.5 * form, 0.14 * form, r * 0.32 * form, 0.8, 0.2, age, seed + 1,
            MochiArt.MOCHI, 1.0);
        if (speed < 0.05) {
            return;
        }
        // the reference's wheel at speed is a bright white blur: a glow over it and blurred copies of its ring trailing behind
        MochiArt.glow(sink, x, y, z, r * 1.2, 0xFFFFFF, 0.6 * speed * form);
        for (int k = 1; k <= 2; k++) {
            FireMesh.ring(sink, x - wx * 0.35 * k * speed, y, z - wz * 0.35 * k * speed, ax, 0, az, r * (1.0 - DONUT_THICK), r * DONUT_THICK * 1.8, 0.0,
                0xFFFFFF, (0.45 - 0.15 * k) * speed * form);
        }
        // white arcs of motion round its rim, trailing the turn (the reference's motion blur)
        for (int k = 0; k < 3; k++) {
            arc(sink, x, y, z, ax, 0, az, wx, 0, wz, r * (1.02 + 0.08 * k), -rolled / r - 0.6 - k * 0.9, 1.6 + 0.5 * speed, 0.07, 0xFFFFFF,
                0.55 * speed * form);
        }
        // black lines of wind streaking past it (frames 20 to 80)
        for (int k = 0; k < 4; k++) {
            double h = (FireMesh.rand(seed + (int) age, k) - 0.3) * r * 1.6;
            double side = (FireMesh.rand(seed + (int) age, k + 9) - 0.5) * r * 1.4;
            FireMesh.streak(sink, x - wx * r * 0.5 + ax * side, y + h, z - wz * r * 0.5 + az * side, -wx, 0, -wz, 1.2 + 1.8 * speed, 0.025, 0x141414,
                0.6 * speed);
        }
        // white droplets of dough flung off its rim backward and up, again and again (frames 55 to 70: white ovals flying off it), and long
        // white slashes of wind past it
        for (int k = 0; k < 5; k++) {
            double clockK = age + k * 2.3;
            double ph = (clockK % 6.0) / 6.0;
            int s = seed + 7 * (int) (clockK / 6.0) + 31 * k;
            double up = 0.5 + 0.9 * FireMesh.rand(s, 1);
            double side = (FireMesh.rand(s, 2) - 0.5) * 1.8;
            double back = 0.8 + 1.8 * FireMesh.rand(s, 3);
            double vx = -wx * back + ax * side;
            double vy = up;
            double vz = -wz * back + az * side;
            double px = x - wx * r * 0.4 + vx * ph * 2.2;
            double py = y + r * 0.6 + vy * ph * 2.2 - 2.4 * ph * ph;
            double pz = z - wz * r * 0.4 + vz * ph * 2.2;
            MochiArt.ball(sink, px, py, pz, (0.1 + 0.07 * FireMesh.rand(s, 4)) * (1.0 - 0.5 * ph) * speed * form, vx, vy - 4.8 * ph, vz, 1.9, 0.0, age,
                s, MochiArt.MOCHI);
        }
        for (int k = 0; k < 3; k++) {
            double h = (FireMesh.rand(seed + (int) age, k + 20) - 0.2) * r * 1.4;
            double side = (FireMesh.rand(seed + (int) age, k + 29) - 0.5) * r * 2.4;
            FireMesh.streak(sink, x + wx * r * 0.3 + ax * side, y + h, z + wz * r * 0.3 + az * side, -wx, 0.15, -wz, 2.2 + 1.6 * speed, 0.05, 0xFFFFFF,
                0.75 * speed * form);
        }
        // white smoke puffed behind it
        for (int k = 0; k < 3; k++) {
            double d = r * (0.6 + 0.8 * k);
            FireMesh.shell(sink, x - wx * d, y - r + 0.35 + 0.2 * k, z - wz * d, r * (0.35 + 0.18 * k) * speed, 0xEDEAE4, (0.4 - 0.1 * k) * speed, 0.0);
        }
    }

    /**
     * An arc of light round (cx, cy, cz) in the plane across (nx, ny, nz) (unit), from (ux, uy, uz) (unit, in the plane) at {@code from}
     * radians on for {@code sweep}, {@code radius} round, {@code width} wide, fading to nothing at its start.
     */
    static void arc(FireMesh.Sink sink, double cx, double cy, double cz, double nx, double ny, double nz, double ux, double uy, double uz,
                    double radius, double from, double sweep, double width, int rgb, double alpha) {
        if (alpha < 0.01 || sweep <= 0.0) {
            return;
        }
        // v = n x u
        double vx = ny * uz - nz * uy;
        double vy = nz * ux - nx * uz;
        double vz = nx * uy - ny * ux;
        int n = Math.max(4, (int) (sweep * 6.0));
        for (int k = 0; k < n; k++) {
            double[] q = new double[12];
            for (int e = 0; e < 2; e++) {
                double a = from + sweep * (k + e) / n;
                double ca = Math.cos(a);
                double sa = Math.sin(a);
                double ox = ux * ca + vx * sa;
                double oy = uy * ca + vy * sa;
                double oz = uz * ca + vz * sa;
                double ri = radius - width * 0.5;
                double ro = radius + width * 0.5;
                int i0 = e == 0 ? 0 : 3;
                int i1 = e == 0 ? 1 : 2;
                q[i0 * 3] = cx + ox * ri;
                q[i0 * 3 + 1] = cy + oy * ri;
                q[i0 * 3 + 2] = cz + oz * ri;
                q[i1 * 3] = cx + ox * ro;
                q[i1 * 3 + 1] = cy + oy * ro;
                q[i1 * 3 + 2] = cz + oz * ro;
            }
            int c0 = FireMesh.argb(alpha * k / n, rgb);
            int c1 = FireMesh.argb(alpha * (k + 1) / n, rgb);
            sink.quad(q, new int[] {c0, c0, c1, c1});
        }
    }

    /** The torn slabs' colours (sampled from the reference's frames 55 to 70: a pale khaki, lit and shaded). */
    static final int[] SLAB = {0xC9C79F, 0xB9B98C, 0xD3CFA6, 0xAFAE84};

    /**
     * The ground torn up behind the wheel (frames 20 to 140): at each point of its way (x, y, z triples in {@code path}, {@code count}
     * of them, {@link #BUZZ_TILE_GAP} apart, the ground there), a square slab of the ground either side flipped up as it passes and
     * dropped back tipped at its own angle: the reference's long winding DOUBLE ROW of pale khaki tiles lying close together, side by
     * side, for seconds; {@code ages} ticks since the wheel passed each.
     */
    public static void buzzTiles(FireMesh.Sink sink, double[] path, double[] ages, int count, int seed) {
        for (int i = 0; i < count; i++) {
            double age = ages[i];
            if (age < 0 || age > BUZZ_TILES) {
                continue;
            }
            int a = Math.max(0, i - 1);
            int b = Math.min(count - 1, i + 1);
            double dx = path[b * 3] - path[a * 3];
            double dz = path[b * 3 + 2] - path[a * 3 + 2];
            double dl = Math.max(1.0E-6, Math.hypot(dx, dz));
            double ux = dx / dl;
            double uz = dz / dl;
            double sx = -uz;
            double sz = ux;
            // sinking back into the ground at the end rather than fading out
            double sink0 = smooth((age - BUZZ_TILES + 18.0) / 18.0);
            for (int side = -1; side <= 1; side += 2) {
                int key = i * 2 + (side + 1) / 2;
                double r1 = FireMesh.rand(seed, key + 5);
                double r2 = FireMesh.rand(seed, key + 40);
                double r3 = FireMesh.rand(seed, key + 90);
                double size = 0.22 + 0.08 * r1;
                // thrown up out of the ground as the wheel passes, falling back by 6 ticks
                double hop = age < 6.0 ? Math.sin(Math.PI * age / 6.0) * (0.35 + 0.3 * r2) : 0.0;
                double off = 0.62 + 0.22 * r2;
                // tipped up on its outer edge (some almost upright), turned a little about the up; tumbling while in the air
                double tip = age < 6.0 ? (0.4 + 0.9 * r3) * Math.min(1.0, age / 2.0) + 0.6 * Math.sin(age * 1.3) * (1.0 - age / 6.0)
                    : 0.4 + 0.9 * r3;
                double turn = (r1 - 0.5) * 1.4;
                double tx = ux * Math.cos(turn) + sx * Math.sin(turn);
                double tz = uz * Math.cos(turn) + sz * Math.sin(turn);
                // across the slab, level: (-tz, tx) toward the outside
                double ox = -tz * side;
                double oz = tx * side;
                double ct = Math.cos(tip);
                double st = Math.sin(tip);
                double nx = ox * st;
                double ny = ct;
                double nz = oz * st;
                // resting on its lower edge: its middle as high as half its tipped width, plus the hop, less what has sunk
                double rest = size * st + 0.06 * ct;
                double y = path[i * 3 + 1] + rest + hop - sink0 * (rest + 0.2);
                int rgb = SLAB[(int) (r3 * SLAB.length) % SLAB.length];
                plank(sink, path[i * 3] + sx * side * off, y, path[i * 3 + 2] + sz * side * off, tx, 0, tz, nx, ny, nz, size, size, 0.06, rgb,
                    1.0);
            }
        }
    }

    /**
     * A flat plank of the ground (a box): its middle (x, y, z), its length along (ux, uy, uz) and its face toward (nx, ny, nz) (both
     * unit, square to each other), {@code length} and {@code width} half sizes, {@code thick} half thick; its top {@code rgb}, its sides
     * darker, lit from above.
     */
    static void plank(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double nx, double ny, double nz,
                      double length, double width, double thick, int rgb, double alpha) {
        // w = n x u (across)
        double wx = ny * uz - nz * uy;
        double wy = nz * ux - nx * uz;
        double wz = nx * uy - ny * ux;
        double[][] axes = {{ux, uy, uz, length}, {wx, wy, wz, width}, {nx, ny, nz, thick}};
        for (int a = 0; a < 3; a++) {
            for (int sgn = -1; sgn <= 1; sgn += 2) {
                double[] f = axes[a];
                double[] p = axes[(a + 1) % 3];
                double[] q = axes[(a + 2) % 3];
                double cx = x + f[0] * f[3] * sgn;
                double cy = y + f[1] * f[3] * sgn;
                double cz = z + f[2] * f[3] * sgn;
                double light = Math.max(0.35, 0.55 + 0.45 * f[1] * sgn);
                int c = FireMesh.argb(alpha, FireMesh.mix(0x2A2218, rgb, light));
                double[] v = new double[12];
                double[][] corner = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};
                for (int k = 0; k < 4; k++) {
                    double a1 = corner[k][0] * p[3];
                    double a2 = corner[k][1] * q[3];
                    v[k * 3] = cx + p[0] * a1 + q[0] * a2;
                    v[k * 3 + 1] = cy + p[1] * a1 + q[1] * a2;
                    v[k * 3 + 2] = cz + p[2] * a1 + q[2] * a2;
                }
                sink.quad(v, new int[] {c, c, c, c});
            }
        }
    }

    /**
     * The user's right arm become the mace (the owner's anime frame: the arm a long thin WHITE band of stretched mochi, bowed like
     * elastic, flaring at its end into a splash of dough that holds a dark spiked ball; and "coated in glossy, jet-black Armament Haki,
     * with deep crimson highlights and violent red Haki energy flickering across its surface"): from the shoulder (sx, sy, sz) along
     * (dx, dy, dz) (unit) {@code reach} long, bowed {@code bow} blocks toward (bx, by, bz) (unit: the way it lags behind its swing),
     * {@code swell} 0 (an arm) to 1; {@code age} ticks.
     */
    public static void buzzMace(FireMesh.Sink sink, double sx, double sy, double sz, double dx, double dy, double dz, double reach, double swell,
                                double bx, double by, double bz, double bow, double age, int seed) {
        buzzMace(sink, sx, sy, sz, dx, dy, dz, reach, swell, bx, by, bz, bow, age, seed, false);
    }

    /**
     * As above; {@code lean}: 4.8.7 (the owner, of the awakened Buzz Cut: "The mace should be leaner and less bulky in the awakening
     * state. Should be like more, you know, just less spherical, more [conical]"): its head a long spiked cone along the arm (narrow where
     * the band meets it, widest a third of the way, tapering to a point: {@link #leanHead}) in place of the great round ball.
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
        // 3.6.5 (the owner: "more stretchy, more animated ... the arms should have more elasticity"): a wave of wobble runs along the
        // band across its bow, and it thins in its middle the longer it is drawn out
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
        // 4.8.2 (the owner, of the white tongues that cupped the ball: "Are you not seeing like the branch? ... what the fuck is that?"):
        // gone; the arm runs straight into the ball
        // the ball: glossy Haki black lit crimson, spikes all round it (shrinking away into the arm as it contracts back)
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
     * The whirl's vortex round the user at (x, y, z) (their feet) (frames 98 to 142): white rings of motion on the ground spiralling out
     * behind the arm, at {@code turn} radians (its way round from +x toward +z), {@code reach} long; and a thick curved trail behind the
     * mace's end; {@code alpha} its strength.
     */
    public static void buzzVortex(FireMesh.Sink sink, double x, double y, double z, double turn, double reach, double alpha) {
        if (alpha < 0.02) {
            return;
        }
        // the reference's frames 125 to 140: a whole disc of soft white swirl streaks on the ground, as wide as the arm reaches and more,
        // spiralling in toward the user and whirling with the arm (each streak trails behind its bright head), densest in a ring round
        // the middle, a bright white core round the user's feet
        double outer = reach + 1.8;
        for (int k = 0; k < BUZZ_SWIRLS; k++) {
            double r1 = FireMesh.rand(BUZZ_SWIRLS, k);
            double r2 = FireMesh.rand(BUZZ_SWIRLS, k + 40);
            double r3 = FireMesh.rand(BUZZ_SWIRLS, k + 80);
            double rad = 0.9 + (outer - 0.9) * Math.sqrt((k + r1) / BUZZ_SWIRLS);
            // the inner ones run faster round (they are whirled by the same arm, closer in)
            double head = turn * (1.0 + 0.6 * (1.0 - rad / outer)) - 2 * Math.PI * r2;
            double sweep = 1.3 + 2.2 * r3;
            double ring = Math.exp(-Math.pow((rad - outer * 0.55) / (outer * 0.4), 2.0));
            spiral(sink, x, y + 0.06 + 0.004 * k, z, rad * 1.18, rad, head - sweep, sweep, 0.14 + 0.45 * r1 * (rad / outer), 0xFFFFFF,
                (0.3 + 0.45 * ring) * alpha);
        }
        // the bright core: tight fast rings round the feet
        for (int k = 0; k < 3; k++) {
            spiral(sink, x, y + 0.2 + 0.03 * k, z, 1.1 + 0.25 * k, 0.6 + 0.25 * k, turn * 1.8 - 2.6 - 2.1 * k, 2.6, 0.32, 0xFFFFFF, 0.75 * alpha);
        }
        MochiArt.glow(sink, x, y + 0.3, z, 1.9, 0xFFFFFF, 0.6 * alpha);
        // the thick curved trail of the mace's end, at its height (the owner: "thick curved motion trails")
        spiral(sink, x, y + 1.6, z, reach + 0.4, reach + 0.4, turn - 2.4, 2.4, 1.6, 0xFFFFFF, 0.45 * alpha);
        spiral(sink, x, y + 1.6, z, reach + 0.4, reach + 0.4, turn - 1.2, 1.2, 0.7, 0xFFFFFF, 0.65 * alpha);
    }

    /** The whirl's swirl streaks on the ground. */
    static final int BUZZ_SWIRLS = 40;

    /**
     * A flat streak of light on the level round (cx, cy, cz): from {@code from} radians (x toward z) on for {@code sweep}, its radius
     * going from {@code r0} at its tail to {@code r1} at its head, {@code width} wide (thinning at both ends), clear at its tail,
     * brightest just behind its head.
     */
    static void spiral(FireMesh.Sink sink, double cx, double cy, double cz, double r0, double r1, double from, double sweep, double width, int rgb,
                       double alpha) {
        if (alpha < 0.01 || sweep <= 0.0) {
            return;
        }
        int n = Math.max(4, Math.min(20, (int) (sweep * 6.0)));
        double[] q = SPIRAL_Q;
        int[] c = SPIRAL_C;
        for (int k = 0; k < n; k++) {
            for (int e = 0; e < 2; e++) {
                double f = (k + e) / (double) n;
                double a = from + sweep * f;
                double r = r0 + (r1 - r0) * f;
                double w = width * 0.5 * Math.sin(Math.PI * Math.min(1.0, f * 0.85 + 0.08));
                double ca = Math.cos(a);
                double sa = Math.sin(a);
                int i0 = e == 0 ? 0 : 3;
                int i1 = e == 0 ? 1 : 2;
                q[i0 * 3] = cx + ca * (r - w);
                q[i0 * 3 + 1] = cy;
                q[i0 * 3 + 2] = cz + sa * (r - w);
                q[i1 * 3] = cx + ca * (r + w);
                q[i1 * 3 + 1] = cy;
                q[i1 * 3 + 2] = cz + sa * (r + w);
                double strength = f < 0.8 ? f / 0.8 : 1.0 - (f - 0.8) / 0.2 * 0.6;
                int col = FireMesh.argb(alpha * strength, rgb);
                c[i0] = col;
                c[i1] = col;
            }
            sink.quad(q, c);
        }
    }

    static final double[] SPIRAL_Q = new double[12];
    static final int[] SPIRAL_C = new int[4];

    /**
     * The slam's ground (frames 166 to 195; the owner: "an expanding circular shockwave, violent crimson Haki lightning, massive ground
     * fractures, flying block debris, dense dust clouds and a large impact crater"): a white flash, a black star of splattered dough
     * and cracks spreading out of it, red sparks, a ring of shock, dust, rocks thrown; it lies, then fades; {@code age} ticks in.
     */
    /**
     * 3.6.8: the crater {@code scale} times as big (Scorching Buzz Cut's: {@link #SCORCH_CRATER_SCALE}): every piece of it scaled about
     * its middle (no more quads).
     */
    public static void buzzCrater(FireMesh.Sink sink, double x, double y, double z, double age, int seed, double scale) {
        if (scale == 1.0) {
            buzzCrater(sink, x, y, z, age, seed);
            return;
        }
        SCALED.target = sink;
        SCALED.cx = x;
        SCALED.cy = y;
        SCALED.cz = z;
        SCALED.scale = scale;
        buzzCrater(SCALED, x, y, z, age, seed);
        SCALED.target = null;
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

    static final Scaled SCALED = new Scaled();

    public static void buzzCrater(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0 || age > BUZZ_CRATER_LIFE) {
            return;
        }
        if (age < 5.0) {
            MochiArt.glow(sink, x, y + 1.0, z, 3.0 + 2.5 * age / 5.0, 0xFFFFFF, 0.95 * (1.0 - age / 5.0));
        }
        // 4.8.2 (the owner: "a big explosion of dust and clouds should like appear ... There shouldn't be any craters or anything in terms
        // of like draws on the floor. It should actually be just block destruction that then self-repairs" (server/Craters)): nothing
        // drawn on the ground any more (no black star, cracks, specks nor rubble); the blow's flash, its red streaks, rocks thrown, and
        // a great cloud of dust bursting out, rolling along the ground and billowing up, lingering
        dust(sink, x, y, z, age, seed);
        haki(sink, x, y, z, age, seed);
    }

    /** 4.8.2: the slam's red streaks of Haki and the rocks it throws (all in the air: nothing lies on the ground). */
    static void haki(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 16.0) {
            double f = age / 16.0;
            for (int k = 0; k < 32; k++) {
                double a = 2 * Math.PI * FireMesh.rand(seed, k + 70);
                double up = 0.6 + 2.6 * FireMesh.rand(seed, k + 80);
                double ul = Math.sqrt(1.0 + up * up);
                double len = (2.0 + 4.5 * FireMesh.rand(seed, k + 90)) * ease(Math.min(1.0, f * 3.0));
                double rim = BUZZ_BALL * (1.0 + 0.15 * FireMesh.rand(seed, k + 99));
                double h = 0.2 + 1.6 * FireMesh.rand(seed, k + 98);
                FireMesh.ray(sink, x + Math.cos(a) * rim, y + h, z + Math.sin(a) * rim, Math.cos(a) / ul, up / ul, Math.sin(a) / ul, len,
                    0.14 + 0.12 * FireMesh.rand(seed, k + 95), 0, 0.0, k % 5 == 0 ? 0xFFFFFF : k % 2 == 0 ? 0xE0101E : 0xB00818, 1.0 - f * f);
            }
            FireMesh.ring(sink, x, y + 0.2, z, 0, 1, 0, 1.0 + 8.0 * ease(f), 0.35, 0.15, 0xFFFFFF, 0.75 * (1.0 - f));
        }
        double[] t = new double[4];
        for (int k = 0; k < 24; k++) {
            com.hexhaki.piece.ironfist.IronArt.thrown(k, seed + 600, 9.0, 0.75, age, t);
            if (t[1] < -0.3) {
                continue;
            }
            com.hexhaki.piece.ironfist.IronArt.chunk(sink, x + t[0], y + 0.3 + t[1], z + t[2], 0.4 + 0.6 * FireMesh.rand(seed, k + 120), t[3], seed + k,
                1.0);
        }
    }

    /** 4.8.2: the slam's dust: the colours of a cloud of earth (light to shaded). */
    static final int[] DUST = {0xE6DFD3, 0xD6CDBE, 0xC4BAAA, 0xAEA493};

    /**
     * 4.8.2: the slam's great cloud of dust at (x, y, z) (the ground), {@code age} ticks in: a burst rolling out along the ground in a
     * ring far round the blow, a column of cloud billowing up out of its middle and spreading, both swelling and thinning slowly away
     * over {@link #BUZZ_CRATER_LIFE}.
     */
    public static void dust(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0 || age > BUZZ_CRATER_LIFE) {
            return;
        }
        double life = age / BUZZ_CRATER_LIFE;
        double fade = Math.pow(1.0 - life, 1.4);
        if (fade < 0.08) {
            return; // too faint to see: never drawn (the budget)
        }
        double grown = Math.min(age, 70.0);
        // the burst along the ground: two rings of rolling clouds, the outer one faster and further
        for (int ring = 0; ring < 2; ring++) {
            int n = ring == 0 ? 9 : 11;
            double far = ring == 0 ? 6.5 : 11.0;
            double out = ease(Math.min(1.0, age / (ring == 0 ? 14.0 : 22.0)));
            for (int k = 0; k < n; k++) {
                double a = 2 * Math.PI * (k + 0.5 * FireMesh.rand(seed, k + 900 + ring * 40)) / n;
                double d = 1.2 + (far - 1.2) * out * (0.8 + 0.3 * FireMesh.rand(seed, k + 910 + ring * 40));
                double r = (1.7 + 0.8 * ring + 0.045 * grown) * (0.8 + 0.4 * FireMesh.rand(seed, k + 920 + ring * 40)) * (0.5 + 0.5 * out);
                double rise = 0.35 * r + 0.012 * age;
                FireMesh.shell(sink, x + Math.cos(a) * d, y + rise, z + Math.sin(a) * d, r, DUST[(k + ring) % DUST.length],
                    0.62 * fade * Math.min(1.0, age / 2.0), 0.0);
            }
        }
        // the column billowing up out of the middle, spreading as it climbs
        for (int k = 0; k < 7; k++) {
            double a = 2 * Math.PI * FireMesh.rand(seed, k + 960);
            double h = (1.0 + 7.0 * FireMesh.rand(seed, k + 970)) * ease(Math.min(1.0, age / 30.0));
            double d = (0.5 + 2.2 * FireMesh.rand(seed, k + 980)) * (0.6 + 0.4 * ease(age / 30.0));
            double r = (1.8 + 0.05 * grown) * (0.75 + 0.5 * FireMesh.rand(seed, k + 990));
            FireMesh.shell(sink, x + Math.cos(a) * d, y + 0.6 + h, z + Math.sin(a) * d, r, DUST[k % DUST.length], 0.55 * fade * Math.min(1.0, age / 3.0),
                0.0);
        }
    }

    /** The rubble field's greys (the show's slam: grey blocks, lighter and darker). */
    static final int[] RUBBLE = {0x9C9A9E, 0x8A888F, 0xA9A7AA, 0x7D7B83};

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
     * A body stuck in mochi: a mass of it round the feet (x, y, z) up to the knees and over the hips ({@code height} the body's), its
     * surface heaving a little; {@code fade} 0 to 1 how much is there (it shrinks away when it lets go).
     */
    public static void stuck(FireMesh.Sink sink, double x, double y, double z, double height, double fade, double age, int seed) {
        if (fade < 0.02) {
            return;
        }
        double h = height * 0.55 * fade;
        MochiArt.blob(sink, x, y + h * 0.35, z, 1, 0, 0, 0, 1, 0, 0.75 * fade + 0.1, h * 0.55, 0.75 * fade + 0.1, 0.9, 0.12, age, seed,
            MochiArt.MOCHI, 1.0);
        MochiArt.blob(sink, x, y + h * 0.85, z, 1, 0, 0, 0, 1, 0, 0.5 * fade + 0.05, h * 0.35, 0.5 * fade + 0.05, 0.9, 0.15, age, seed + 1,
            MochiArt.MOCHI, 1.0);
    }

    static final double[] B = new double[6];
}
