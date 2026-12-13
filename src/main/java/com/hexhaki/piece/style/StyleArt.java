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
package com.hexhaki.piece.style;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.water.WaterMesh;

/**
 * 2.8.3: the fighting styles' blows in 3D (pure; the game's client/fx/StyleVfx and tools/preview/StylePreview draw the very same
 * quads; the owner: "better VFX on the M1s (m1 vfx on water kungfu suck ass), add variatations with the haki on/off"). Drawn as the
 * dragon's fire is (FireMesh): flat cel bands laid one inside another, alpha blended, never additive, right without culling.
 * <ul>
 *   <li>{@link #smear}: the sheet a striking fist or foot sweeps through the air, cut from the animation itself (StyleRig): widest and
 *       faintest outside, a hot narrow core along the tip's path, the newest edge at the limb, its tail fading;</li>
 *   <li>{@link #thrust}: a straight blow's push: rings of shocked air thrown off the fist (a low cone, as a sonic boom) and speed lines
 *       racing ahead of it;</li>
 *   <li>{@link #impact}: where a blow lands: the anime's impact star (sharp spikes), a ring blown open, a flash at the heart;</li>
 *   <li>{@link #splash}: Fishman Karate's water where it strikes: a crown of water thrown open, drops flung out and falling, ripples
 *       racing through the air one after another;</li>
 *   <li>{@link #helix}: water wound round the striking arm, spiralling out past the hand;</li>
 *   <li>{@link #crackle}: Armament Haki in a blow: black bolts edged in red crackling off it, new every tick.</li>
 * </ul>
 * Every look has a Haki twin ({@link #haki}): the same blow in hardened black, its edges red.
 */
public final class StyleArt {
    private StyleArt() {
    }

    /** A material: four cel bands, outermost (widest, faintest) first, each its own opacity. */
    public record Look(int[] bands, double[] alpha) {
        public int band(int i) {
            return this.bands[Math.max(0, Math.min(3, i))];
        }
    }

    /** Black Leg: kicks hot from the air they cut (orange to white). */
    public static final Look KICK = new Look(new int[] {0xE0571C, 0xFF9A3C, 0xFFDDA6, 0xFFFFFF}, new double[] {0.6, 0.75, 0.88, 1.0});
    /** Six Powers: pressed air (grey-blue to white, nearly clear). */
    public static final Look AIR = new Look(new int[] {0x9FB4C8, 0xD3DFE8, 0xEEF4F8, 0xFFFFFF}, new double[] {0.35, 0.5, 0.7, 0.95});
    /** Fishman Karate: water (deep blue, sea blue, pale, foam white). */
    public static final Look WATER = new Look(new int[] {0x1458A8, 0x2F8FDA, 0x8CD2F8, 0xF2FCFF}, new double[] {0.72, 0.8, 0.88, 1.0});
    /** Iron Fist: shocked air and dust (tan to white). */
    public static final Look SHOCK = new Look(new int[] {0xB08850, 0xEBD3A0, 0xFFF4DC, 0xFFFFFF}, new double[] {0.5, 0.65, 0.82, 1.0});
    /** The Flame Leg: fire, cut as the dragon's (FireMesh.BAND). */
    public static final Look FIRE = new Look(new int[] {0xD8301A, 0xF5651A, 0xFFD52B, 0xFFFDF2}, new double[] {0.75, 0.85, 0.92, 1.0});
    /** Armament Haki: hardened black, its edge red. */
    public static final Look HAKI = new Look(new int[] {0xD0122E, 0x3A0A16, 0x0E0A12, 0x020203}, new double[] {0.7, 0.88, 0.94, 1.0});
    /** Armament Haki in Fishman Karate's water: black water, its edge red, a dark sea blue between. */
    public static final Look HAKI_WATER = new Look(new int[] {0xD0122E, 0x0E2240, 0x0A0E1C, 0x020306}, new double[] {0.72, 0.88, 0.94, 1.0});

    /** The Haki twin of a look. */
    public static Look haki(Look look) {
        return look == WATER ? HAKI_WATER : HAKI;
    }

    /** A style's look. */
    public static Look of(FightingStyle style, boolean haki) {
        Look look = switch (style) {
            case BLACK_LEG -> KICK;
            case SIX_POWERS -> AIR;
            default -> SHOCK;
        };
        return haki ? haki(look) : look;
    }

    /** How bright a colour is (0 black to 1 white). */
    static double luminance(int rgb) {
        return (0.2126 * ((rgb >> 16) & 0xFF) + 0.7152 * ((rgb >> 8) & 0xFF) + 0.0722 * (rgb & 0xFF)) / 255.0;
    }

    static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    static double smooth(double t) {
        double u = clamp(t);
        return u * u * (3.0 - 2.0 * u);
    }

    /** {@code 1 - (1 - t)^3}: fast out, settling. */
    static double out(double t) {
        double u = 1.0 - clamp(t);
        return 1.0 - u * u * u;
    }

    /**
     * A ring round {@code dir} as FireMesh.ring draws one (a band, clear at both edges, its outer edge {@code rise} along the axis), cut
     * finer: a big ripple near the eye stays round.
     */
    public static void ring(FireMesh.Sink sink, double x, double y, double z, double[] dir, double radius, double width, double rise, int rgb,
                            double alpha) {
        if (alpha < 0.004 || radius < 0.02) {
            return;
        }
        double dist = Math.sqrt(x * x + y * y + z * z);
        int steps = (int) Math.max(16, Math.min(72, radius * 48.0 / (0.6 + dist * 0.25)));
        double[] b = new double[6];
        FireMesh.basis(dir[0], dir[1], dir[2], b);
        int mid = FireMesh.argb(alpha, rgb);
        int clear = FireMesh.argb(0.0, rgb);
        double r0 = Math.max(0.0, radius - width * 0.5);
        double r2 = radius + width * 0.5;
        double h1 = rise * 0.5;
        for (int i = 0; i < steps; i++) {
            double a0 = i * Math.PI * 2.0 / steps;
            double a1 = (i + 1) * Math.PI * 2.0 / steps;
            double ax = b[0] * Math.cos(a0) + b[3] * Math.sin(a0);
            double ay = b[1] * Math.cos(a0) + b[4] * Math.sin(a0);
            double az = b[2] * Math.cos(a0) + b[5] * Math.sin(a0);
            double bx = b[0] * Math.cos(a1) + b[3] * Math.sin(a1);
            double by = b[1] * Math.cos(a1) + b[4] * Math.sin(a1);
            double bz = b[2] * Math.cos(a1) + b[5] * Math.sin(a1);
            double mx0 = x + ax * radius + dir[0] * h1;
            double my0 = y + ay * radius + dir[1] * h1;
            double mz0 = z + az * radius + dir[2] * h1;
            double mx1 = x + bx * radius + dir[0] * h1;
            double my1 = y + by * radius + dir[1] * h1;
            double mz1 = z + bz * radius + dir[2] * h1;
            FireMesh.quad(sink, x + ax * r0, y + ay * r0, z + az * r0, clear, mx0, my0, mz0, mid, mx1, my1, mz1, mid, x + bx * r0, y + by * r0,
                z + bz * r0, clear);
            FireMesh.quad(sink, mx0, my0, mz0, mid, x + ax * r2 + dir[0] * rise, y + ay * r2 + dir[1] * rise, z + az * r2 + dir[2] * rise, clear,
                x + bx * r2 + dir[0] * rise, y + by * r2 + dir[1] * rise, z + bz * r2 + dir[2] * rise, clear, mx1, my1, mz1, mid);
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the smear

    /**
     * The sheet a limb sweeps: {@code n} moments, oldest first, each its inner point (toward the joint) and outer point (the fist or
     * foot, a little past it) in {@code inner} and {@code outer} (x, y, z each, eye-relative), and how fast the limb went there
     * ({@code strength}, 0 to 1: a slow wind-up leaves nothing). Four bands laid one in another: the outer faint and wide, the inner
     * hot, narrow, short and hugging the tip's path.
     */
    public static void smear(FireMesh.Sink sink, double[] inner, double[] outer, double[] strength, int n, Look look) {
        if (n < 2) {
            return;
        }
        for (int layer = 0; layer < 4; layer++) {
            double keep = 1.0 - 0.17 * layer;
            double v0 = 0.1 + 0.16 * layer;
            double v1 = 1.0 + 0.1 * (3 - layer) / 3.0;
            double first = (n - 1) * (1.0 - keep);
            int k0 = (int) Math.floor(first);
            int rgb = look.bands[layer];
            double a = look.alpha[layer];
            double[] pa = new double[3];
            double[] pb = new double[3];
            double[] qa = new double[3];
            double[] qb = new double[3];
            double lastAlpha = -1;
            for (int k = k0; k < n; k++) {
                double t = Math.max(first, k);
                double tail = smooth((t - first) / Math.max(1.0e-6, (n - 1 - first) * 0.6));
                double s = sample(strength, t, n);
                double alpha = a * s * tail;
                point(inner, outer, t, n, v0, qa);
                point(inner, outer, t, n, v1, qb);
                if (lastAlpha >= 0 && (alpha > 0.004 || lastAlpha > 0.004)) {
                    FireMesh.quad(sink, pa[0], pa[1], pa[2], FireMesh.argb(lastAlpha * 0.3, rgb), pb[0], pb[1], pb[2],
                        FireMesh.argb(lastAlpha, rgb), qb[0], qb[1], qb[2], FireMesh.argb(alpha, rgb), qa[0], qa[1], qa[2],
                        FireMesh.argb(alpha * 0.3, rgb));
                }
                System.arraycopy(qa, 0, pa, 0, 3);
                System.arraycopy(qb, 0, pb, 0, 3);
                lastAlpha = alpha;
            }
        }
    }

    static double sample(double[] values, double t, int n) {
        int i = (int) Math.floor(t);
        if (i >= n - 1) {
            return values[n - 1];
        }
        double f = t - i;
        return values[i] * (1 - f) + values[i + 1] * f;
    }

    /** The sheet at moment {@code t} (fractional), {@code v} of the way from inner (0) to outer (1, and past it). */
    static void point(double[] inner, double[] outer, double t, int n, double v, double[] out) {
        int i = Math.min(n - 2, (int) Math.floor(t));
        double f = Math.min(1.0, t - i);
        for (int c = 0; c < 3; c++) {
            double in = inner[i * 3 + c] * (1 - f) + inner[(i + 1) * 3 + c] * f;
            double ou = outer[i * 3 + c] * (1 - f) + outer[(i + 1) * 3 + c] * f;
            out[c] = in + (ou - in) * v;
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the thrust

    /** How long a straight blow's push lasts (ticks). */
    public static final double THRUST_LIFE = 6.0;

    /**
     * A straight blow's push from the fist at {@code at} along {@code dir} (unit), {@code age} ticks after it lands its full length,
     * {@code size} its weight (0.8 a jab to 1.6 a finisher): two rings of shocked air opening off the fist (cones flared back toward the
     * arm), speed lines racing ahead.
     */
    public static void thrust(FireMesh.Sink sink, double[] at, double[] dir, double age, double size, Look look, int seed) {
        double life = age / THRUST_LIFE;
        if (life >= 1.0 || life < 0.0) {
            return;
        }
        for (int r = 0; r < 2; r++) {
            double t = (life - r * 0.22) / (1.0 - r * 0.22);
            if (t <= 0.0) {
                continue;
            }
            double e = out(t);
            double d = 0.15 + (0.75 + 0.35 * r) * e * size;
            double radius = size * (0.2 + (0.62 - 0.14 * r) * e);
            double fade = Math.pow(1.0 - t, 1.4);
            double cx = at[0] + dir[0] * d;
            double cy = at[1] + dir[1] * d;
            double cz = at[2] + dir[2] * d;
            ring(sink, cx, cy, cz, dir, radius, size * 0.26 * (1.0 - 0.5 * t), -size * 0.4, look.band(1),
                Math.min(1.0, look.alpha[1] * 1.3) * fade);
            ring(sink, cx, cy, cz, dir, radius * 0.96, size * 0.1, -size * 0.34, look.band(3),
                look.alpha[3] * fade);
        }
        if (look == WATER || look == HAKI_WATER) {
            return; // water is pushed by its rings alone (its speed lines read as ice)
        }
        double[] b = new double[6];
        FireMesh.basis(dir[0], dir[1], dir[2], b);
        int lines = 7;
        double e = out(life);
        for (int i = 0; i < lines; i++) {
            double angle = (i + FireMesh.rand(seed, i) * 0.6) * Math.PI * 2.0 / lines;
            double radial = size * (0.16 + 0.22 * FireMesh.rand(seed, i + 17));
            double lead = -0.3 + (1.4 + 0.8 * FireMesh.rand(seed, i + 31)) * e * size;
            double ox = (b[0] * Math.cos(angle) + b[3] * Math.sin(angle)) * radial;
            double oy = (b[1] * Math.cos(angle) + b[4] * Math.sin(angle)) * radial;
            double oz = (b[2] * Math.cos(angle) + b[5] * Math.sin(angle)) * radial;
            double length = size * (0.45 + 0.4 * FireMesh.rand(seed, i + 47)) * (1.0 - 0.5 * life);
            FireMesh.streak(sink, at[0] + ox + dir[0] * lead, at[1] + oy + dir[1] * lead, at[2] + oz + dir[2] * lead, dir[0], dir[1],
                dir[2], length, size * 0.04, look.band(2), (1.0 - life));
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the impact

    /** How long a landed blow's burst lasts (ticks). */
    public static final double IMPACT_LIFE = 10.0;

    /**
     * 6.0.6: where a blow lands, {@code at} (eye-relative), struck along {@code dir} (unit), {@code age} ticks on, {@code size} its weight
     * (0.8 a jab to 1.6 a finisher). A hit reads through light and shock, never lines drawn round it:
     * <ol>
     *   <li>a white-hot heart that pops on the first tick inside a glow of the style's colour, gone by the third;</li>
     *   <li>a ring of shock blown open across the blow, flared forward, its heart white;</li>
     *   <li>from a medium blow on, a second ring driven out of the body's far side along the blow: the force going through;</li>
     *   <li>that force bursting out behind it, a cone of streaks round the blow;</li>
     *   <li>sparks flung out across the blow, arcing down;</li>
     *   <li>from a heavy blow on, grit and chips torn loose, tumbling down.</li>
     * </ol>
     * Right by the eye (one's own blow in the first person) the rings are drawn smaller, so the view is never filled with one.
     */
    public static void impact(FireMesh.Sink sink, double[] at, double[] dir, double age, double size, Look look, int seed) {
        double life = age / IMPACT_LIFE;
        if (life >= 1.0 || life < 0.0) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(dir[0], dir[1], dir[2], b);
        double heavy = clamp((size - 0.8) / 0.8);
        double dist = Math.sqrt(at[0] * at[0] + at[1] * at[1] + at[2] * at[2]);
        double near = Math.max(0.35, Math.min(1.0, dist / 3.0));
        // Armament's look is black at heart: its flash keeps the black, every ring, streak and spark is drawn in its red (no black line)
        boolean dark = luminance(look.band(3)) < 0.25;
        int glow = dark ? look.band(0) : look.band(1);
        int edge = dark ? look.band(0) : look.band(1);
        int heart = dark ? 0xFF8A96 : look.band(3);
        int burst = dark ? look.band(0) : look.band(2);
        double edgeAlpha = dark ? look.alpha[0] : look.alpha[1];
        // 1. the flash, and the air round it blown out in a ball (a shell lit at its rim)
        if (age < 3.5) {
            double f = 1.0 - age / 3.5;
            double pop = smooth(age / 0.6);
            FireMesh.shell(sink, at[0], at[1], at[2], size * near * (0.55 + 0.35 * pop) * (0.6 + 0.4 * f), glow, 0.38 * f, 0.0);
            FireMesh.shell(sink, at[0], at[1], at[2], size * near * (0.22 + 0.16 * pop) * f, look.band(3), 1.0 * f, 0.0);
        }
        double tb = age / 4.0;
        if (tb < 1.0) {
            double e = out(tb);
            FireMesh.shell(sink, at[0], at[1], at[2], size * near * (0.3 + 0.5 * e), burst, 0.0, Math.min(0.75, look.alpha[2]) * (1.0 - smooth(tb)));
        }
        // 2. the shock across the blow
        double t1 = age / 6.0;
        if (t1 < 1.0) {
            double e = out(t1);
            double fade = 1.0 - smooth((t1 - 0.2) / 0.8);
            double push = size * 0.14 * e;
            double cx = at[0] + dir[0] * push;
            double cy = at[1] + dir[1] * push;
            double cz = at[2] + dir[2] * push;
            double radius = size * near * (0.2 + 1.0 * e);
            ring(sink, cx, cy, cz, dir, radius, size * near * 0.3 * (1.0 - 0.75 * t1), -size * near * 0.24 * e, edge,
                Math.min(1.0, edgeAlpha * 1.25) * fade);
            ring(sink, cx, cy, cz, dir, radius, size * near * 0.1 * (1.0 - 0.6 * t1), -size * near * 0.24 * e, heart, look.alpha[3] * fade);
        }
        // 3. through the body
        if (size >= 0.95) {
            double t2 = (age - 0.8) / 7.0;
            if (t2 > 0.0 && t2 < 1.0) {
                double e = out(t2);
                double d = size * (0.25 + 1.3 * e);
                ring(sink, at[0] + dir[0] * d, at[1] + dir[1] * d, at[2] + dir[2] * d, dir, size * near * (0.3 + 0.55 * e),
                    size * near * 0.16 * (1.0 - 0.7 * t2), -size * near * 0.1, burst, look.alpha[2] * 0.85 * (1.0 - smooth(t2)));
            }
        }
        // 4. the force bursting out behind
        double t3 = age / 5.0;
        if (t3 < 1.0) {
            double e = out(t3);
            double fade = 1.0 - smooth((t3 - 0.3) / 0.7);
            int rays = 7 + (int) Math.round(5.0 * heavy);
            for (int i = 0; i < rays; i++) {
                double angle = (i + 0.6 * FireMesh.rand(seed, i)) * Math.PI * 2.0 / rays;
                double spread = 0.35 + 0.55 * FireMesh.rand(seed, i + 40);
                double ux = dir[0] + (b[0] * Math.cos(angle) + b[3] * Math.sin(angle)) * spread;
                double uy = dir[1] + (b[1] * Math.cos(angle) + b[4] * Math.sin(angle)) * spread;
                double uz = dir[2] + (b[2] * Math.cos(angle) + b[5] * Math.sin(angle)) * spread;
                double ul = Math.sqrt(ux * ux + uy * uy + uz * uz);
                ux /= ul;
                uy /= ul;
                uz /= ul;
                double reach = size * (0.25 + (1.5 + 0.9 * FireMesh.rand(seed, i + 60)) * e);
                FireMesh.streak(sink, at[0] + ux * reach, at[1] + uy * reach, at[2] + uz * reach, ux, uy, uz,
                    size * (0.8 + 0.6 * FireMesh.rand(seed, i + 80)) * (1.0 - 0.5 * t3), size * 0.06 * (1.0 - 0.5 * t3), edge,
                    Math.min(1.0, edgeAlpha * 1.3) * fade);
            }
        }
        // 5. sparks
        double t4 = age / 9.0;
        if (t4 < 1.0) {
            double fade = 1.0 - smooth((t4 - 0.45) / 0.55);
            int sparks = 8 + (int) Math.round(7.0 * heavy);
            for (int i = 0; i < sparks; i++) {
                double angle = FireMesh.rand(seed, i + 100) * Math.PI * 2.0;
                double speed = size * (0.12 + 0.17 * FireMesh.rand(seed, i + 120));
                double vx = (b[0] * Math.cos(angle) + b[3] * Math.sin(angle)) * speed + dir[0] * size * 0.07;
                double vy = (b[1] * Math.cos(angle) + b[4] * Math.sin(angle)) * speed + dir[1] * size * 0.07 + 0.05 * size;
                double vz = (b[2] * Math.cos(angle) + b[5] * Math.sin(angle)) * speed + dir[2] * size * 0.07;
                double drag = 1.0 - Math.exp(-0.25 * age);
                double travel = drag / 0.25;
                double fall = 0.02 * age * age;
                FireMesh.streak(sink, at[0] + vx * travel, at[1] + vy * travel - fall, at[2] + vz * travel, vx * (1.0 - drag),
                    vy * (1.0 - drag) - 0.04 * age, vz * (1.0 - drag), size * 0.34 * (1.0 - 0.5 * t4), size * 0.03, edge, fade);
            }
        }
        // 6. grit and chips
        if (heavy > 0.3) {
            double fade = 1.0 - smooth((life - 0.6) / 0.4);
            int chips = 4 + (int) Math.round(5.0 * heavy);
            for (int i = 0; i < chips; i++) {
                double angle = FireMesh.rand(seed, i + 140) * Math.PI * 2.0;
                double speed = size * (0.07 + 0.09 * FireMesh.rand(seed, i + 160));
                double vx = (b[0] * Math.cos(angle) + b[3] * Math.sin(angle)) * speed + dir[0] * size * 0.05;
                double vy = (b[1] * Math.cos(angle) + b[4] * Math.sin(angle)) * speed + 0.1 * size;
                double vz = (b[2] * Math.cos(angle) + b[5] * Math.sin(angle)) * speed + dir[2] * size * 0.05;
                FireMesh.shard(sink, at[0] + vx * age, at[1] + vy * age - 0.022 * age * age, at[2] + vz * age,
                    size * 0.075 * (0.6 + 0.8 * FireMesh.rand(seed, i + 180)), age * 0.55 + i, seed + i * 7, 0x7A6E60, fade);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the water

    /** How long Fishman Karate's splash lasts (ticks). */
    public static final double SPLASH_LIFE = 16.0;
    /** How hard the drops fall (blocks a tick, each tick). */
    static final double FALL = 0.035;

    /**
     * Water where a Fishman Karate blow strikes ({@code at}, along {@code dir}), {@code age} ticks on: a crown thrown open along the
     * blow (a cone of water, its lip white), drops flung out round it that arc and fall, three ripples racing out through the air one
     * after another. {@code look}: {@link #WATER} or its Haki twin.
     */
    public static void splash(FireMesh.Sink sink, double[] at, double[] dir, double age, double size, Look look, int seed) {
        double life = age / SPLASH_LIFE;
        if (life >= 1.0 || life < 0.0) {
            return;
        }
        // the crown: quick, a cone of water flared out along the blow
        double crown = age / 7.0;
        if (crown < 1.0) {
            double e = out(crown);
            double fade = 1.0 - smooth((crown - 0.35) / 0.65);
            double cx = at[0] + dir[0] * 0.1;
            double cy = at[1] + dir[1] * 0.1;
            double cz = at[2] + dir[2] * 0.1;
            ring(sink, cx, cy, cz, dir, size * (0.15 + 0.6 * e), size * 0.42 * (1.0 - 0.6 * crown),
                size * (0.25 + 0.55 * e), look.band(1), look.alpha[1] * fade);
            ring(sink, cx, cy, cz, dir, size * (0.15 + 0.62 * e), size * 0.2 * (1.0 - 0.6 * crown),
                size * (0.3 + 0.6 * e), look.band(2), look.alpha[2] * fade);
            ring(sink, cx + dir[0] * size * 0.3 * e, cy + dir[1] * size * 0.3 * e, cz + dir[2] * size * 0.3 * e, dir, size * (0.2 + 0.78 * e), size * 0.08, size * 0.15, look.band(3), look.alpha[3] * fade);
        }
        // the ripples: two rings racing out through the air, one after the other (a crest of foam on a band of sea)
        for (int r = 0; r < 2; r++) {
            double t = (age - r * 2.5) / 8.0;
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double e = out(t);
            double d = 0.15 + 0.55 * e * size;
            double radius = size * (0.25 + 0.75 * e);
            double fade = 1.0 - smooth((t - 0.3) / 0.7);
            double cx = at[0] + dir[0] * d;
            double cy = at[1] + dir[1] * d;
            double cz = at[2] + dir[2] * d;
            ring(sink, cx, cy, cz, dir, radius, size * 0.22 * (1.0 - 0.5 * t), -size * 0.1, look.band(1), look.alpha[1] * 0.8 * fade);
            ring(sink, cx, cy, cz, dir, radius * 1.02, size * 0.07 * (1.0 - 0.4 * t), -size * 0.08, look.band(3), look.alpha[3] * fade);
        }
        // the drops: flung out across and along the blow, arcing down
        double[] b = new double[6];
        FireMesh.basis(dir[0], dir[1], dir[2], b);
        int drops = 16;
        WaterMesh.Look water = look == WATER ? WaterMesh.WATER : WaterMesh.HAKI;
        for (int i = 0; i < drops; i++) {
            double angle = (i + 0.8 * FireMesh.rand(seed, i)) * Math.PI * 2.0 / drops;
            double across = 0.12 + 0.16 * FireMesh.rand(seed, i + 5);
            double along = 0.08 + 0.2 * FireMesh.rand(seed, i + 9);
            double vx = (b[0] * Math.cos(angle) + b[3] * Math.sin(angle)) * across + dir[0] * along;
            double vy = (b[1] * Math.cos(angle) + b[4] * Math.sin(angle)) * across + dir[1] * along + 0.07;
            double vz = (b[2] * Math.cos(angle) + b[5] * Math.sin(angle)) * across + dir[2] * along;
            double drag = Math.pow(0.9, age);
            double travelled = (1.0 - drag) / 0.1;
            double x = at[0] + vx * travelled * size;
            double y = at[1] + vy * travelled * size - FALL * age * age * 0.5;
            double z = at[2] + vz * travelled * size;
            double fy = vy * drag - FALL * age;
            double radius = size * (0.045 + 0.045 * FireMesh.rand(seed, i + 41)) * (1.0 - 0.5 * life);
            drop(sink, x, y, z, radius, new double[] {vx * drag, fy, vz * drag}, water, age, seed + i, 1.0 - smooth((life - 0.6) / 0.4));
        }
    }

    /** One drop of water, drawn out along its flight. */
    static void drop(FireMesh.Sink sink, double x, double y, double z, double radius, double[] velocity, WaterMesh.Look look, double time,
                     int seed, double opacity) {
        if (radius < 0.008 || opacity < 0.01) {
            return;
        }
        double speed = Math.sqrt(velocity[0] * velocity[0] + velocity[1] * velocity[1] + velocity[2] * velocity[2]);
        double[] along = speed < 1.0e-6 ? new double[] {0, -1, 0} : new double[] {velocity[0] / speed, velocity[1] / speed, velocity[2] / speed};
        WaterMesh.Body body = new WaterMesh.Body(x, y, z, radius, along, Math.min(2.0, speed * 9.0), 0.1, time, seed, opacity);
        int[] res = WaterMesh.resolution(radius, Math.sqrt(x * x + y * y + z * z));
        WaterMesh.body(body, Math.max(4, res[0] / 2), Math.max(6, res[1] / 2), look, (xyz, argb) -> {
            double[] q = {xyz[0], xyz[1], xyz[2], xyz[3], xyz[4], xyz[5], xyz[6], xyz[7], xyz[8], xyz[6], xyz[7], xyz[8]};
            sink.quad(q, new int[] {argb[0], argb[1], argb[2], argb[2]});
        });
    }

    /**
     * Water wound round a striking arm, from {@code from} (the elbow) to {@code to} (the hand) and on past it along the blow: two strands
     * spiralling round it, turning with {@code age}, opening as they leave the hand, {@code strength} of the way in (0 to 1).
     */
    public static void helix(FireMesh.Sink sink, double[] from, double[] to, double age, double strength, Look look) {
        if (strength < 0.01) {
            return;
        }
        double ax = to[0] - from[0];
        double ay = to[1] - from[1];
        double az = to[2] - from[2];
        double length = Math.sqrt(ax * ax + ay * ay + az * az);
        if (length < 1.0e-4) {
            return;
        }
        ax /= length;
        ay /= length;
        az /= length;
        double[] b = new double[6];
        FireMesh.basis(ax, ay, az, b);
        double reach = length + 0.9 * strength;
        int steps = 18;
        for (int strand = 0; strand < 2; strand++) {
            double phase = strand * Math.PI + age * 0.9;
            for (int layer = 0; layer < 2; layer++) {
                int rgb = layer == 0 ? look.band(1) : look.band(3);
                double alpha = (layer == 0 ? look.alpha[1] : look.alpha[3]) * strength;
                double width = layer == 0 ? 0.1 : 0.045;
                double[] last = null;
                double lastW = 0;
                double lastA = 0;
                for (int i = 0; i <= steps; i++) {
                    double t = i / (double) steps;
                    double d = reach * t;
                    double open = d > length ? (d - length) / Math.max(0.1, reach - length) : 0.0;
                    double radius = 0.13 + 0.25 * open * open;
                    double turn = phase + t * Math.PI * 3.0;
                    double ox = (b[0] * Math.cos(turn) + b[3] * Math.sin(turn)) * radius;
                    double oy = (b[1] * Math.cos(turn) + b[4] * Math.sin(turn)) * radius;
                    double oz = (b[2] * Math.cos(turn) + b[5] * Math.sin(turn)) * radius;
                    double[] p = {from[0] + ax * d + ox, from[1] + ay * d + oy, from[2] + az * d + oz};
                    double w = width * (0.4 + 0.6 * Math.sin(Math.PI * Math.min(1.0, t * 1.15)));
                    double a = alpha * smooth(t * 4.0) * (1.0 - smooth((t - 0.75) / 0.25));
                    if (last != null) {
                        // a flat strip facing out from the axis: across it, the axis's own side direction
                        double sx = ox / radius;
                        double sy = oy / radius;
                        double sz = oz / radius;
                        double nx = ay * sz - az * sy;
                        double ny = az * sx - ax * sz;
                        double nz = ax * sy - ay * sx;
                        FireMesh.quad(sink, last[0] - nx * lastW, last[1] - ny * lastW, last[2] - nz * lastW, FireMesh.argb(lastA, rgb),
                            last[0] + nx * lastW, last[1] + ny * lastW, last[2] + nz * lastW, FireMesh.argb(lastA, rgb), p[0] + nx * w,
                            p[1] + ny * w, p[2] + nz * w, FireMesh.argb(a, rgb), p[0] - nx * w, p[1] - ny * w, p[2] - nz * w,
                            FireMesh.argb(a, rgb));
                    }
                    last = p;
                    lastW = w;
                    lastA = a;
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ Haki

    /**
     * 3.6.3: the rim colour (RGB) of the next {@link #crackle}: the blow's thrower's Haki colour (client/fx/StyleVfx sets it before it
     * draws each one's blows); the release's own red when nobody set it.
     */
    public static int crackleRim = com.hexhaki.piece.haki.ConquerorStorm.EDGE & 0xFFFFFF;

    /** 3.6.3: a pixel one block from the eye (client/haki/HakiBolts.PIXEL): the floor of the lightning's ink. */
    static final double PIXEL = 2.0 * Math.tan(Math.toRadians(35.0)) / 1080.0;

    /**
     * Armament Haki crackling off a blow at {@code at}: {@code bolts} jagged bolts out every way (a little along {@code dir}), new shapes
     * every tick ({@code tick}), {@code reach} long, thinning by {@code fade}. 3.6.3 (the owner: "the conquerors haki is the 3d
     * lightning ... make the lightning 3d once it for all, all of it"): each bolt is the one Haki
     * lightning (the release's crooked strike, haki/ConquerorStorm.strike) drawn as it is everywhere else (haki/BoltMesh: a round black
     * tube lit in the thrower's Haki colour, inked, glowing), no longer two flat crossed strips in a fixed red.
     */
    public static void crackle(FireMesh.Sink sink, double[] at, double[] dir, int tick, int bolts, double reach, double fade, int seed) {
        if (fade < 0.01) {
            return;
        }
        java.util.List<com.hexhaki.piece.haki.Bolt> strokes = new java.util.ArrayList<>(bolts * 2);
        for (int i = 0; i < bolts; i++) {
            int s = seed * 31 + tick * 7 + i * 131;
            double ux = FireMesh.rand(s, 1) * 2 - 1 + dir[0] * 0.6;
            double uy = FireMesh.rand(s, 2) * 2 - 1 + dir[1] * 0.6;
            double uz = FireMesh.rand(s, 3) * 2 - 1 + dir[2] * 0.6;
            double ul = Math.sqrt(ux * ux + uy * uy + uz * uz);
            if (ul < 1.0e-6) {
                continue;
            }
            double length = reach * (0.55 + 0.45 * FireMesh.rand(s, 4));
            double[] end = {at[0] + ux / ul * length, at[1] + uy / ul * length, at[2] + uz / ul * length};
            // as wide for its length as a release bolt near its root, thinning as the crackle fades
            float width = (float) (Math.max(0.05, length * 0.22) * Math.sqrt(fade));
            strokes.addAll(com.hexhaki.piece.haki.ConquerorStorm.strike(at, end, width, 0.3F, crackleRim, 0.0F, 4, 0.0F, s));
        }
        // the points are already eye-relative: drawn whole (aged into the middle of their short life), the glow made blended
        com.hexhaki.piece.haki.BoltMesh.Frame frame = com.hexhaki.piece.haki.BoltMesh.Frame.at(0.0, 0.0, 0.0);
        com.hexhaki.piece.haki.BoltMesh.Sink into = (glow, xyz, argb) -> sink.quad(xyz, glow ? com.hexhaki.piece.haki.BoltMesh.glowed(argb) : argb);
        for (com.hexhaki.piece.haki.Bolt bolt : strokes) {
            com.hexhaki.piece.haki.BoltMesh.build(bolt, frame, 1.0, PIXEL, into);
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ 2.8.4

    /**
     * Paper Art: sheets of paper drifting round the body at {@code at} (eye-relative feet), {@code ticks} into it, {@code life} long:
     * each turning on its own as it flutters, faded in and out.
     */
    public static void papers(FireMesh.Sink sink, double[] at, double ticks, double life, boolean haki, int seed) {
        double fade = smooth(ticks / 4.0) * (1.0 - smooth((ticks - life + 6.0) / 6.0));
        if (fade < 0.01) {
            return;
        }
        int sheets = 7;
        for (int i = 0; i < sheets; i++) {
            double r0 = FireMesh.rand(seed, i);
            double angle = i * Math.PI * 2.0 / sheets + ticks * (0.06 + 0.04 * r0) * (i % 2 == 0 ? 1 : -1);
            double radius = 0.55 + 0.3 * FireMesh.rand(seed, i + 7);
            double height = 0.35 + 1.3 * FireMesh.rand(seed, i + 13) + 0.12 * Math.sin(ticks * 0.3 + i);
            double cx = at[0] + Math.cos(angle) * radius;
            double cy = at[1] + height;
            double cz = at[2] + Math.sin(angle) * radius;
            double spin = ticks * (0.25 + 0.2 * r0) + i;
            double tilt = Math.sin(ticks * 0.2 + i * 1.7) * 0.9;
            // the sheet's two edges: one round the vertical by its spin, the other tipped by its flutter
            double ux = Math.cos(spin) * 0.11;
            double uz = Math.sin(spin) * 0.11;
            double vx = -Math.sin(spin) * Math.sin(tilt) * 0.14;
            double vy = Math.cos(tilt) * 0.14;
            double vz = Math.cos(spin) * Math.sin(tilt) * 0.14;
            double light = 0.75 + 0.25 * Math.abs(Math.cos(spin));
            int rgb = haki ? FireMesh.mix(0x101014, 0x3A1018, 1.0 - light) : FireMesh.mix(0xD8D4C8, 0xFFFFFF, light);
            int c = FireMesh.argb(0.92 * fade, rgb);
            FireMesh.quad(sink, cx - ux - vx, cy - vy, cz - uz - vz, c, cx + ux - vx, cy - vy, cz + uz - vz, c, cx + ux + vx, cy + vy, cz + uz + vz,
                c, cx - ux + vx, cy + vy, cz - uz + vz, c);
        }
    }

    /** How long a ground wave lasts (ticks). */
    public static final double WAVE_LIFE = 12.0;

    /**
     * A wave along the ground from {@code at} (eye-relative, on the ground), {@code age} ticks on, out to {@code reach}: a low wall
     * rushing out (a cone of water or shocked dust, its crest white), a band behind it, a second, weaker one after.
     */
    public static void wave(FireMesh.Sink sink, double[] at, double age, double reach, Look look) {
        double[] up = {0.0, 1.0, 0.0};
        for (int w = 0; w < 2; w++) {
            double t = (age - w * 2.5) / (WAVE_LIFE - w * 2.5);
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double e = out(t);
            double radius = 0.3 + reach * e;
            double fade = (1.0 - smooth((t - 0.45) / 0.55)) * (w == 0 ? 1.0 : 0.6);
            double wall = (0.55 - 0.25 * t) * (w == 0 ? 1.0 : 0.6);
            ring(sink, at[0], at[1] + 0.05, at[2], up, radius, 0.9 * (1.0 - 0.4 * t), wall, look.band(1), look.alpha[1] * fade);
            ring(sink, at[0], at[1] + 0.05, at[2], up, radius * 1.03, 0.3, wall * 1.2, look.band(3), look.alpha[3] * fade);
            ring(sink, at[0], at[1] + 0.03, at[2], up, radius * 0.7, 0.8, 0.05, look.band(0), look.alpha[0] * 0.6 * fade);
        }
    }

    /** A shock sphere blown out of {@code at}: a shell bright at its rim, {@code age} ticks on, out to {@code radius}. */
    public static void sphere(FireMesh.Sink sink, double[] at, double age, double radius, Look look) {
        double t = age / 7.0;
        if (t <= 0.0 || t >= 1.0) {
            return;
        }
        double e = out(t);
        FireMesh.shell(sink, at[0], at[1], at[2], 0.3 + radius * e, look.band(2), 0.0, 0.85 * (1.0 - t));
        FireMesh.shell(sink, at[0], at[1], at[2], (0.3 + radius * e) * 0.92, look.band(3), 0.0, 0.5 * (1.0 - t));
    }

    /** How fast a thrown shot flies (blocks a tick): the spear of water, the cannonball, the drill and the punch's shock. */
    public static double speed(String kind) {
        return switch (kind) {
            case "spear" -> 2.2;
            case "ball" -> 2.6;
            case "drill" -> 2.2;
            default -> 3.0;
        };
    }

    /**
     * A shot thrown from {@code from} to {@code to} (eye-relative), {@code age} ticks on: {@code kind} "spear" (a long body of water
     * flying head first, drops shed behind it), "ball" (a black iron cannonball, smoke streaming off it), "drill" (a whirlpool bored
     * along the line), "tunnel" (a punch's shock: rings racing down the line, opening as they go).
     */
    public static void shot(FireMesh.Sink sink, String kind, double[] from, double[] to, double age, Look look, int seed) {
        double dx = to[0] - from[0];
        double dy = to[1] - from[1];
        double dz = to[2] - from[2];
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 0.1) {
            return;
        }
        double[] dir = {dx / length, dy / length, dz / length};
        double speed = speed(kind);
        double flight = length / speed;
        double travelled = Math.min(length, age * speed);
        double[] head = {from[0] + dir[0] * travelled, from[1] + dir[1] * travelled, from[2] + dir[2] * travelled};
        switch (kind) {
            case "spear" -> {
                if (age <= flight) {
                    WaterMesh.Look water = look == WATER ? WaterMesh.WATER : WaterMesh.HAKI;
                    // the spear: a long body of water, head first, a thin point (WaterMesh drawn out to seven times its width)
                    double[] mid = {head[0] - dir[0] * 0.8, head[1] - dir[1] * 0.8, head[2] - dir[2] * 0.8};
                    WaterMesh.Body spear = new WaterMesh.Body(mid[0], mid[1], mid[2], 0.15, dir, 6.0, 0.08, age, seed, 1.0);
                    int[] res = WaterMesh.resolution(0.4, Math.sqrt(mid[0] * mid[0] + mid[1] * mid[1] + mid[2] * mid[2]));
                    WaterMesh.body(spear, res[0], res[1], water, (xyz, argb) -> sink.quad(new double[] {xyz[0], xyz[1], xyz[2], xyz[3], xyz[4],
                        xyz[5], xyz[6], xyz[7], xyz[8], xyz[6], xyz[7], xyz[8]}, new int[] {argb[0], argb[1], argb[2], argb[2]}));
                    double[] b = new double[6];
                    FireMesh.basis(dir[0], dir[1], dir[2], b);
                    for (int i = 0; i < 6; i++) {
                        double back = 1.0 + i * 0.45 + FireMesh.rand(seed, i) * 0.3;
                        if (back > travelled) {
                            continue;
                        }
                        double a = FireMesh.rand(seed, i + 9) * Math.PI * 2;
                        double r = 0.12 + 0.1 * FireMesh.rand(seed, i + 19);
                        drop(sink, head[0] - dir[0] * back + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * r,
                            head[1] - dir[1] * back + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * r - 0.02 * i,
                            head[2] - dir[2] * back + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * r, 0.045, new double[] {0, -0.1, 0}, water, age,
                            seed + i, 1.0 - i / 7.0);
                    }
                    ring(sink, head[0] - dir[0] * 1.4, head[1] - dir[1] * 1.4, head[2] - dir[2] * 1.4, dir, 0.32, 0.08, -0.2, look.band(3),
                        look.alpha[3] * 0.8);
                } else {
                    splash(sink, to, dir, age - flight, 1.0, look, seed + 3);
                }
            }
            case "ball" -> {
                if (age <= flight) {
                    WaterMesh.Body ball = new WaterMesh.Body(head[0], head[1], head[2], 0.3, dir, 0.0, 0.0, age, seed, 1.0);
                    int[] res = WaterMesh.resolution(0.3, Math.sqrt(head[0] * head[0] + head[1] * head[1] + head[2] * head[2]));
                    WaterMesh.body(ball, res[0], res[1], WaterMesh.HAKI, (xyz, argb) -> sink.quad(new double[] {xyz[0], xyz[1], xyz[2], xyz[3],
                        xyz[4], xyz[5], xyz[6], xyz[7], xyz[8], xyz[6], xyz[7], xyz[8]}, new int[] {argb[0], argb[1], argb[2], argb[2]}));
                    FireMesh.palette(FireMesh.SMOKE);
                    for (int i = 1; i <= 7; i++) {
                        double back = i * 0.55;
                        if (back > travelled) {
                            break;
                        }
                        double fade = 1.0 - i / 8.0;
                        FireMesh.puff(sink, head[0] - dir[0] * back, head[1] - dir[1] * back + 0.03 * i, head[2] - dir[2] * back, 0.16 + 0.05 * i,
                            -dir[0], -dir[1], -dir[2], 0.6, 0.4, 0.5 + 0.3 * fade, 0.3, false, 0.75 * fade, age + i, seed + i);
                    }
                    FireMesh.palette(FireMesh.BAND);
                    if (look == HAKI) {
                        crackle(sink, head, dir, (int) Math.floor(age), 2, 0.5, 1.0, seed);
                    }
                } else {
                    impact(sink, to, dir, age - flight, 1.4, look == HAKI ? HAKI : SHOCK, seed + 5);
                }
            }
            case "drill" -> {
                double grow = smooth(age / 3.0);
                double fade = 1.0 - smooth((age - flight - 3.0) / 5.0);
                if (fade <= 0.0) {
                    return;
                }
                double reach = travelled * grow;
                double[] end = {from[0] + dir[0] * reach, from[1] + dir[1] * reach, from[2] + dir[2] * reach};
                vortex(sink, from, end, age, fade, look);
                if (age > flight) {
                    splash(sink, to, dir, age - flight, 1.2, look, seed + 3);
                }
            }
            default -> {
                // the tunnel: rings racing down the line, each a little behind the one before
                for (int r = 0; r < 6; r++) {
                    double t = age - r * 0.8;
                    if (t <= 0.0) {
                        continue;
                    }
                    double d = Math.min(length, t * speed);
                    double life = t / (flight + 4.0);
                    if (life >= 1.0) {
                        continue;
                    }
                    double radius = 0.4 + 0.9 * (d / length) + 0.25 * r * 0.2;
                    double fade = 1.0 - smooth((life - 0.4) / 0.6);
                    double cx = from[0] + dir[0] * d;
                    double cy = from[1] + dir[1] * d;
                    double cz = from[2] + dir[2] * d;
                    ring(sink, cx, cy, cz, dir, radius, 0.3, -0.5, look.band(1), Math.min(1.0, look.alpha[1] * 1.2) * fade);
                    ring(sink, cx, cy, cz, dir, radius * 0.97, 0.1, -0.45, look.band(3), look.alpha[3] * fade);
                }
                double[] b = new double[6];
                FireMesh.basis(dir[0], dir[1], dir[2], b);
                for (int i = 0; i < 10; i++) {
                    double a = (i + FireMesh.rand(seed, i)) * Math.PI * 2 / 10;
                    double r = 0.4 + 0.6 * FireMesh.rand(seed, i + 3);
                    double lead = Math.min(length, age * speed * (0.8 + 0.3 * FireMesh.rand(seed, i + 7)));
                    double fade = 1.0 - smooth((age - flight) / 4.0);
                    FireMesh.streak(sink, from[0] + dir[0] * lead + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * r,
                        from[1] + dir[1] * lead + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * r,
                        from[2] + dir[2] * lead + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * r, dir[0], dir[1], dir[2], 1.4, 0.05, look.band(2),
                        fade);
                }
            }
        }
    }

    /** A whirlpool bored from {@code from} to {@code to}: three strands spiralling fast, wide at the hands, narrowing to its point. */
    static void vortex(FireMesh.Sink sink, double[] from, double[] to, double age, double fade, Look look) {
        double ax = to[0] - from[0];
        double ay = to[1] - from[1];
        double az = to[2] - from[2];
        double length = Math.sqrt(ax * ax + ay * ay + az * az);
        if (length < 0.05) {
            return;
        }
        ax /= length;
        ay /= length;
        az /= length;
        double[] b = new double[6];
        FireMesh.basis(ax, ay, az, b);
        int steps = Math.max(8, Math.min(48, (int) (length * 4)));
        for (int strand = 0; strand < 3; strand++) {
            for (int layer = 0; layer < 2; layer++) {
                int rgb = layer == 0 ? look.band(1) : look.band(3);
                double alpha = (layer == 0 ? look.alpha[1] : look.alpha[3]) * fade;
                double width = layer == 0 ? 0.13 : 0.05;
                double[] last = null;
                double lastW = 0;
                for (int i = 0; i <= steps; i++) {
                    double t = i / (double) steps;
                    double radius = 0.55 * (1.0 - t) + 0.08;
                    double turn = strand * Math.PI * 2.0 / 3.0 + age * 1.4 + t * length * 2.2;
                    double ox = (b[0] * Math.cos(turn) + b[3] * Math.sin(turn)) * radius;
                    double oy = (b[1] * Math.cos(turn) + b[4] * Math.sin(turn)) * radius;
                    double oz = (b[2] * Math.cos(turn) + b[5] * Math.sin(turn)) * radius;
                    double[] p = {from[0] + ax * length * t + ox, from[1] + ay * length * t + oy, from[2] + az * length * t + oz};
                    double w = width * (1.0 - 0.6 * t);
                    if (last != null) {
                        double sx = ox / radius;
                        double sy = oy / radius;
                        double sz = oz / radius;
                        double nx = ay * sz - az * sy;
                        double ny = az * sx - ax * sz;
                        double nz = ax * sy - ay * sx;
                        int c = FireMesh.argb(alpha * (0.4 + 0.6 * (1.0 - t)), rgb);
                        FireMesh.quad(sink, last[0] - nx * lastW, last[1] - ny * lastW, last[2] - nz * lastW, c, last[0] + nx * lastW,
                            last[1] + ny * lastW, last[2] + nz * lastW, c, p[0] + nx * w, p[1] + ny * w, p[2] + nz * w, c, p[0] - nx * w,
                            p[1] - ny * w, p[2] - nz * w, c);
                    }
                    last = p;
                    lastW = w;
                }
            }
        }
    }
}
