package com.hexhaki.piece.soru;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * 5.3.4, Conquest of the Sea (the owner: "the right click of Napoleon upon unlocking Conqueror's Haki and Rio should become Conquest
 * of the Sea, the move that she did with Kaido. Becomes like a horizontal tornado, like that pushes and drags everything along with it
 * and explodes at the end, like a really thick, like mass of energy with lightning of the conquerors like crackling all along it. It's a
 * slow move that is a huge blast, causes knockback and just an explosion at the end. But it's full of colors and it's really
 * beautiful"), its look, pure (the game's client/soru/SoruFx and the preview draw the same quads; coordinates relative to the eye).
 *
 * <p>The owner's gif (input/soru/one-piece-hakai-kaido-big-mom.zip), head on: from the middle out, a red core swirled with dark red, a
 * magenta band, a bright green ring, a black ring, a magenta-purple haze; white wind streaks spiralling round it all; at the end a
 * blast of orange-yellow fire. Here the tornado lies along its flight: a stack of those rings, spinning (each band its own way and
 * pace, cut into spiral arms), from a wide round head to a narrow tail, wrapped in the haze, white wind spiralling down its length,
 * its red heart glowing in the head. The Conqueror's lightning along it is the server's (ConquerorStorm, the player's will's colour).</p>
 */
public final class ConquestMesh {
    /** Its length behind the head, in radii (the server drags along the same: ConquestRules); segments round a ring. */
    static final double LENGTH = ConquestRules.LENGTH;
    static final int AROUND = 30;
    /** The gif's colours, from the middle out (RGB): the red core, its dark swirl, magenta, green, black, the haze. */
    public static final int RED = 0xE8201A;
    public static final int DARK_RED = 0x5A0410;
    public static final int MAGENTA = 0xE22CC8;
    public static final int GREEN = 0x3DFF6E;
    public static final int BLACK = 0x0A0412;
    public static final int HAZE = 0xB43CE0;
    public static final int WIND = 0xF4FBFF;
    /** The bands of a ring: inner and outer radius (of the ring's own), colour, alpha, spiral arms, spin (radians a tick). */
    static final double[][] BANDS = {
        {0.00, 0.32, RED, 1.00, 3, 0.55},
        {0.32, 0.56, MAGENTA, 0.92, 4, -0.38},
        {0.56, 0.76, GREEN, 0.95, 3, 0.42},
        {0.76, 0.92, BLACK, 0.95, 2, -0.30},
        {0.92, 1.22, HAZE, 0.55, 3, 0.22},
    };

    private ConquestMesh() {
    }

    static double clamp(double x) {
        return Math.max(0.0, Math.min(1.0, x));
    }

    static double smooth(double x) {
        x = clamp(x);
        return x * x * (3.0 - 2.0 * x);
    }

    /** How wide the tornado is {@code s} of the way from its head (0) to its tail (1), in radii: a round head, a long taper. */
    public static double envelope(double s) {
        double head = s < 0.12 ? Math.sqrt(Math.max(0.0, 1.0 - Math.pow((0.12 - s) / 0.12, 2.0))) : 1.0;
        return head * (1.0 - 0.72 * Math.pow(clamp(s), 1.2));
    }

    /**
     * The tornado: its head at ({@code hx}, {@code hy}, {@code hz}) (relative to the eye), flying along ({@code dx}, {@code dy},
     * {@code dz}) (unit), {@code radius} round its head, {@code age} ticks old, {@code fade} 0 to 1 (its birth and its end), its own
     * {@code seed}.
     */
    public static void vortex(FireMesh.Sink sink, double hx, double hy, double hz, double dx, double dy, double dz, double radius, double age,
                              double fade, int seed) {
        if (fade <= 0.01 || radius < 0.05) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(dx, dy, dz, b);
        double length = LENGTH * radius;
        // its body: twisted tubes, the gif's bands spiralling round and down it as it spins (inside out: the red and magenta heart, the
        // green and black, then the haze), its front a dome of the gif's rings head on
        stripes(sink, hx, hy, hz, dx, dy, dz, b, radius, length, 0.62, RED, MAGENTA, 3, 0.8, 0.45, 0.95 * fade, age, seed);
        stripes(sink, hx, hy, hz, dx, dy, dz, b, radius, length, 0.92, GREEN, BLACK, 3, 0.6, -0.32, 0.9 * fade, age, seed + 1);
        ringSlice(sink, hx, hy, hz, dx, dy, dz, b, radius, age, 0.0, fade, true);
        haze(sink, hx, hy, hz, dx, dy, dz, b, radius, length, age, fade, seed);
        wind(sink, hx, hy, hz, dx, dy, dz, b, radius, length, age, fade, seed);
        // its red heart, glowing through the head
        FireMesh.shell(sink, hx - dx * radius * 0.15, hy - dy * radius * 0.15, hz - dz * radius * 0.15, radius * 0.5, RED, 0.7 * fade, 0.0);
        FireMesh.shell(sink, hx - dx * radius * 0.1, hy - dy * radius * 0.1, hz - dz * radius * 0.1, radius * 0.24, 0xFFD8C8, 0.85 * fade,
            0.0);
    }

    /** Where the tornado's axis is {@code s} of the way down it: it sways, its tail swinging round slowly (alive, never a rod). */
    static void axis(double hx, double hy, double hz, double dx, double dy, double dz, double[] b, double radius, double length, double s,
                     double age, double[] out) {
        double sway = radius * 0.22 * s * s;
        double a = age * 0.16 + s * 2.6;
        out[0] = hx - dx * length * s + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * sway;
        out[1] = hy - dy * length * s + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * sway;
        out[2] = hz - dz * length * s + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * sway;
    }

    /**
     * A twisted tube {@code reach} of the envelope round the axis: {@code from} and {@code to} in stripes ({@code arms} of each)
     * spiralling {@code twist} turns down its length, spinning {@code spin} radians a tick; see-through at its outline, solid face on.
     */
    static void stripes(FireMesh.Sink sink, double hx, double hy, double hz, double dx, double dy, double dz, double[] b, double radius,
                        double length, double reach, int from, int to, int arms, double twist, double spin, double alpha, double age, int seed) {
        int along = 16;
        int around = 40;
        double[] prev = new double[around * 3];
        int[] prevC = new int[around];
        double[] cur = new double[around * 3];
        int[] curC = new int[around];
        double[] c = new double[3];
        for (int j = 0; j <= along; j++) {
            double s = Math.max(0.035, j / (double) along);
            axis(hx, hy, hz, dx, dy, dz, b, radius, length, s, age, c);
            double r = radius * reach * envelope(s);
            for (int i = 0; i < around; i++) {
                // the grid itself spirals (each column a helix down the tube), so the stripes run along its edges, crisp, never zigzag
                double own = i * Math.PI * 2.0 / around;
                double t = own + s * twist * Math.PI * 2.0 + spin * age;
                double ox = b[0] * Math.cos(t) + b[3] * Math.sin(t);
                double oy = b[1] * Math.cos(t) + b[4] * Math.sin(t);
                double oz = b[2] * Math.cos(t) + b[5] * Math.sin(t);
                double phase = own * arms;
                double stripe = smooth((0.5 + 0.5 * Math.cos(phase) - 0.25) / 0.5);
                double wob = 1.0 + 0.07 * stripe + 0.05 * FireMesh.noise(Math.cos(t) * 1.2, Math.sin(t) * 1.2, s * 4.0 - age * 0.3, seed);
                double px = c[0] + ox * r * wob;
                double py = c[1] + oy * r * wob;
                double pz = c[2] + oz * r * wob;
                cur[i * 3] = px;
                cur[i * 3 + 1] = py;
                cur[i * 3 + 2] = pz;
                double el = Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
                double facing = Math.min(1.0, Math.abs((ox * px + oy * py + oz * pz) / el));
                double tail = 1.0 - smooth((s - 0.7) / 0.3) * 0.85;
                // the second colour's stripes thinner in alpha: what is inside glows through them
                curC[i] = FireMesh.argb(alpha * tail * (0.55 + 0.45 * facing) * (0.55 + 0.45 * stripe), FireMesh.mix(to, from, stripe));
            }
            if (j > 0) {
                for (int i = 0; i < around; i++) {
                    int k = (i + 1) % around;
                    FireMesh.quad(sink, prev[i * 3], prev[i * 3 + 1], prev[i * 3 + 2], prevC[i], prev[k * 3], prev[k * 3 + 1], prev[k * 3 + 2],
                        prevC[k], cur[k * 3], cur[k * 3 + 1], cur[k * 3 + 2], curC[k], cur[i * 3], cur[i * 3 + 1], cur[i * 3 + 2], curC[i]);
                }
            }
            double[] swap = prev;
            prev = cur;
            cur = swap;
            int[] swapC = prevC;
            prevC = curC;
            curC = swapC;
        }
    }

    /** One ring of the stack, square to the flight: the gif's bands, each cut into spinning spiral arms. */
    static void ringSlice(FireMesh.Sink sink, double cx, double cy, double cz, double dx, double dy, double dz, double[] b, double r,
                          double age, double twist, double alpha, boolean front) {
        for (double[] band : BANDS) {
            double r0 = band[0] * r;
            double r1 = band[1] * r;
            int rgb = (int) band[2];
            double a = band[3] * alpha;
            int arms = (int) band[4];
            double spin = band[5] * age + twist;
            // the dome: the front ring bulges forward at its middle, the rest lean back a little (a cone of rings, never flat cards)
            double bulge0 = front ? (1.0 - band[0] * band[0]) * r * 0.25 : -band[0] * r * 0.12;
            double bulge1 = front ? (1.0 - band[1] * band[1]) * r * 0.25 : -band[1] * r * 0.12;
            for (int i = 0; i < AROUND; i++) {
                double t0 = i * Math.PI * 2.0 / AROUND;
                double t1 = (i + 1) * Math.PI * 2.0 / AROUND;
                // the spiral arms: thick where the arm runs, thin between (never gone: a band is a band)
                double w0 = arm(t0 + spin, arms, band[0]);
                double w1 = arm(t1 + spin, arms, band[0]);
                double c0 = Math.cos(t0);
                double s0 = Math.sin(t0);
                double c1 = Math.cos(t1);
                double s1 = Math.sin(t1);
                double ax = b[0] * c0 + b[3] * s0;
                double ay = b[1] * c0 + b[4] * s0;
                double az = b[2] * c0 + b[5] * s0;
                double bx = b[0] * c1 + b[3] * s1;
                double by = b[1] * c1 + b[4] * s1;
                double bz = b[2] * c1 + b[5] * s1;
                int ci0 = FireMesh.argb(a * w0 * (band[0] == 0.0 ? 1.0 : 0.6), rgb == RED ? FireMesh.mix(RED, DARK_RED, 1.0 - w0) : rgb);
                int co0 = FireMesh.argb(a * w0 * (rgb == HAZE ? 0.0 : 1.0), rgb);
                int ci1 = FireMesh.argb(a * w1 * (band[0] == 0.0 ? 1.0 : 0.6), rgb == RED ? FireMesh.mix(RED, DARK_RED, 1.0 - w1) : rgb);
                int co1 = FireMesh.argb(a * w1 * (rgb == HAZE ? 0.0 : 1.0), rgb);
                FireMesh.quad(sink,
                    cx + ax * r0 + dx * bulge0, cy + ay * r0 + dy * bulge0, cz + az * r0 + dz * bulge0, ci0,
                    cx + ax * r1 + dx * bulge1, cy + ay * r1 + dy * bulge1, cz + az * r1 + dz * bulge1, co0,
                    cx + bx * r1 + dx * bulge1, cy + by * r1 + dy * bulge1, cz + bz * r1 + dz * bulge1, co1,
                    cx + bx * r0 + dx * bulge0, cy + by * r0 + dy * bulge0, cz + bz * r0 + dz * bulge0, ci1);
            }
        }
    }

    /** How strong a band is at angle {@code t} (its spin added): its spiral arms (the inner bands' tighter), 0.25 to 1. */
    static double arm(double t, int arms, double inner) {
        double wave = 0.5 + 0.5 * Math.cos(t * arms);
        return 0.25 + 0.75 * Math.pow(wave, 1.6 + inner * 2.0);
    }

    /** The magenta-purple haze round the tornado's length, its rim lit, slowly turning. */
    static void haze(FireMesh.Sink sink, double hx, double hy, double hz, double dx, double dy, double dz, double[] b, double radius,
                     double length, double age, double fade, int seed) {
        int along = 10;
        int around = 24;
        double[] prev = new double[around * 3];
        int[] prevC = new int[around];
        double[] cur = new double[around * 3];
        int[] curC = new int[around];
        for (int j = 0; j <= along; j++) {
            double s = j / (double) along;
            double r = radius * 1.22 * envelope(Math.max(0.02, s)) + radius * 0.05;
            double[] at = new double[3];
            axis(hx, hy, hz, dx, dy, dz, b, radius, length, s, age, at);
            double cx = at[0] + dx * radius * 0.1;
            double cy = at[1] + dy * radius * 0.1;
            double cz = at[2] + dz * radius * 0.1;
            for (int i = 0; i < around; i++) {
                double t = i * Math.PI * 2.0 / around + age * 0.12 + s * 1.8;
                double ox = b[0] * Math.cos(t) + b[3] * Math.sin(t);
                double oy = b[1] * Math.cos(t) + b[4] * Math.sin(t);
                double oz = b[2] * Math.cos(t) + b[5] * Math.sin(t);
                double wob = 1.0 + 0.08 * FireMesh.noise(Math.cos(t) * 1.4, Math.sin(t) * 1.4, s * 3.0 - age * 0.2, seed);
                double px = cx + ox * r * wob;
                double py = cy + oy * r * wob;
                double pz = cz + oz * r * wob;
                cur[i * 3] = px;
                cur[i * 3 + 1] = py;
                cur[i * 3 + 2] = pz;
                double el = Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
                double facing = Math.min(1.0, Math.abs((ox * px + oy * py + oz * pz) / el));
                double edge = 1.0 - facing;
                // see-through face on, lit at its outline (a glowing aura, never a solid tube); fading out toward the tail
                curC[i] = FireMesh.argb(fade * (0.08 + 0.42 * edge * edge) * (1.0 - 0.7 * s), HAZE);
            }
            if (j > 0) {
                for (int i = 0; i < around; i++) {
                    int k = (i + 1) % around;
                    FireMesh.quad(sink, prev[i * 3], prev[i * 3 + 1], prev[i * 3 + 2], prevC[i], prev[k * 3], prev[k * 3 + 1], prev[k * 3 + 2],
                        prevC[k], cur[k * 3], cur[k * 3 + 1], cur[k * 3 + 2], curC[k], cur[i * 3], cur[i * 3 + 1], cur[i * 3 + 2], curC[i]);
                }
            }
            double[] swap = prev;
            prev = cur;
            cur = swap;
            int[] swapC = prevC;
            prevC = curC;
            curC = swapC;
        }
    }

    /** White wind streaks spiralling down the tornado from its head to its tail, racing round it. */
    static void wind(FireMesh.Sink sink, double hx, double hy, double hz, double dx, double dy, double dz, double[] b, double radius,
                     double length, double age, double fade, int seed) {
        int streaks = 6;
        int steps = 18;
        for (int k = 0; k < streaks; k++) {
            double phase = k * Math.PI * 2.0 / streaks + age * 0.5 + FireMesh.rand(seed, 40 + k);
            double from = 0.05 + 0.25 * FireMesh.rand(seed, 50 + k);
            double span = 0.45 + 0.3 * FireMesh.rand(seed, 60 + k);
            double width = radius * (0.07 + 0.05 * FireMesh.rand(seed, 70 + k));
            double[] px = new double[(steps + 1) * 6];
            for (int i = 0; i <= steps; i++) {
                double u = i / (double) steps;
                double s = from + span * u;
                double t = phase + u * 4.2;
                double r = radius * (1.02 + 0.08 * Math.sin(u * 7.0 + k)) * envelope(Math.max(0.02, s));
                double ox = b[0] * Math.cos(t) + b[3] * Math.sin(t);
                double oy = b[1] * Math.cos(t) + b[4] * Math.sin(t);
                double oz = b[2] * Math.cos(t) + b[5] * Math.sin(t);
                double[] at = new double[3];
                axis(hx, hy, hz, dx, dy, dz, b, radius, length, s, age, at);
                double cx = at[0] + ox * r;
                double cy = at[1] + oy * r;
                double cz = at[2] + oz * r;
                double w = width * Math.sin(Math.PI * u);
                px[i * 6] = cx - dx * w;
                px[i * 6 + 1] = cy - dy * w;
                px[i * 6 + 2] = cz - dz * w;
                px[i * 6 + 3] = cx + dx * w;
                px[i * 6 + 4] = cy + dy * w;
                px[i * 6 + 5] = cz + dz * w;
            }
            for (int i = 0; i < steps; i++) {
                double u0 = i / (double) steps;
                double u1 = (i + 1) / (double) steps;
                int c0 = FireMesh.argb(fade * 0.85 * Math.sin(Math.PI * u0), WIND);
                int c1 = FireMesh.argb(fade * 0.85 * Math.sin(Math.PI * u1), WIND);
                int j = i + 1;
                FireMesh.quad(sink, px[i * 6], px[i * 6 + 1], px[i * 6 + 2], c0, px[i * 6 + 3], px[i * 6 + 4], px[i * 6 + 5], c0,
                    px[j * 6 + 3], px[j * 6 + 4], px[j * 6 + 5], c1, px[j * 6], px[j * 6 + 1], px[j * 6 + 2], c1);
            }
        }
    }

    /** How long the end's blast is drawn (ticks). */
    public static final double BLAST_LIFE = 36.0;

    /**
     * The end: at ({@code x}, {@code y}, {@code z}) (relative to the eye), {@code radius} the blast's reach, {@code age} ticks in. A white
     * flash, the gif's orange-yellow fire bursting out in a ball of puffs, its colour rings (green, magenta, black) racing out, then
     * smoke rolling up.
     */
    public static void blast(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        if (age < 0.0 || age > BLAST_LIFE) {
            return;
        }
        double u = age / BLAST_LIFE;
        if (age < 5.0) {
            double f = age / 5.0;
            FireMesh.shell(sink, x, y, z, radius * (0.3 + 0.7 * smooth(f)), 0xFFFFFF, 0.95 * (1.0 - f), 0.0);
        }
        // the fire: puffs flung out from the middle, cooling as they go
        int puffs = (int) Math.max(6, 14 * FireMesh.quality);
        for (int i = 0; i < puffs; i++) {
            double a = Math.PI * 2.0 * FireMesh.rand(seed, i);
            double e = Math.acos(2.0 * FireMesh.rand(seed, 100 + i) - 1.0);
            double ox = Math.sin(e) * Math.cos(a);
            double oy = Math.abs(Math.cos(e)) * 0.7 + 0.1;
            double oz = Math.sin(e) * Math.sin(a);
            double out = radius * (0.25 + 0.55 * smooth(age / 10.0)) * (0.6 + 0.4 * FireMesh.rand(seed, 200 + i));
            double size = radius * (0.32 + 0.12 * FireMesh.rand(seed, 300 + i)) * (1.0 - 0.45 * u);
            double heat = 0.95 - 0.75 * smooth(age / 22.0);
            double alpha = 1.0 - smooth((age - 16.0) / 14.0);
            FireMesh.puff(sink, x + ox * out, y + oy * out, z + oz * out, size, ox, oy, oz, 0.3, 0.6, heat, 0.6, true, alpha,
                age * 1.5, seed + i);
        }
        // the gif's colour rings racing out round the blast, bold: green, magenta inside it, black outside, the haze beyond (each a
        // shockwave lying flat; rings standing up read as a wire globe, judged and left out)
        double ringAlpha = 1.0 - smooth((age - 3.0) / 15.0);
        if (ringAlpha > 0.004) {
            double grow = smooth(age / 14.0);
            FireMesh.ring(sink, x, y, z, 0, 1, 0, radius * (0.5 + 1.7 * grow), radius * 0.42, radius * 0.08, HAZE, 0.55 * ringAlpha);
            FireMesh.ring(sink, x, y, z, 0, 1, 0, radius * (0.45 + 1.5 * grow), radius * 0.2, radius * 0.06, BLACK, 0.9 * ringAlpha);
            FireMesh.ring(sink, x, y, z, 0, 1, 0, radius * (0.4 + 1.3 * grow), radius * 0.26, radius * 0.07, GREEN, 1.0 * ringAlpha);
            FireMesh.ring(sink, x, y, z, 0, 1, 0, radius * (0.3 + 1.05 * grow), radius * 0.2, radius * 0.05, MAGENTA, 0.95 * ringAlpha);
        }
        // the smoke rolling up and spreading once the fire cools
        if (age > 10.0) {
            FireMesh.palette(FireMesh.SMOKE);
            double v = (age - 10.0) / (BLAST_LIFE - 10.0);
            for (int i = 0; i < 6; i++) {
                double a = Math.PI * 2.0 * (i + FireMesh.rand(seed, 400 + i)) / 6.0;
                double out = radius * (0.5 + 0.5 * v);
                FireMesh.puff(sink, x + Math.cos(a) * out, y + radius * (0.3 + 0.9 * v), z + Math.sin(a) * out, radius * (0.35 + 0.25 * v), 0,
                    1, 0, 0.2, 0.5, 0.4, 0.3, false, 0.7 * (1.0 - smooth(v)), age, seed + 500 + i);
            }
            FireMesh.palette(FireMesh.BAND);
        }
    }
}
