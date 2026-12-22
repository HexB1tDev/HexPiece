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
package com.hexhaki.piece.lesser;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * 5.9.3: the lesser fruits' moves as real 3D geometry, built the way the big fruits' are (dragon/FireMesh, as magu/MaguArt builds
 * its own): banded puffs of fire, smoke, dust and steam, rings and shells of shock, rays and streaks, thrown
 * rocks, ribbons and coils. One message kind ({@link #KIND}) carries every burst: its style in the message's id, its place, its way,
 * its size, a tint and its life. Pure: every point relative to the eye (at the origin, as the game's level pass and
 * tools/preview/FxPreview both have it), every quad into a {@link FireMesh.Sink}; client/lesser/LesserFx keeps the bursts and draws them.
 */
public final class LesserBursts {
    private LesserBursts() {
    }

    /** The S2CUoFx kind of every lesser burst (the lesser fruits own 480 to 499). */
    public static final int KIND = 487;

    /** Lightweight: a ring of air under the feet, ribbons of wind spiralling up round the body, feathers drifting up. */
    public static final int KIRO_LIGHT = 1;
    /** Heavy Body: bands of weight pressing down over the body, a shock ring, cracks and dust at the feet. */
    public static final int KIRO_HEAVY = 2;
    /** 10,000 Kilo Press, the spring up: a ring of wind and rays of air off the ground. */
    public static final int KIRO_LEAP = 3;
    /** 10,000 Kilo Press, the landing: a crater, a wall of shock racing out, cracks, thrown rocks and rolling dust. */
    public static final int KIRO_CRUSH = 4;
    /** Every Bomu blast: a flash, a fireball burning down to soot, a shock ring and shell, sparks and debris. */
    public static final int BOMU_BLAST = 5;
    /** Bomb Shot in flight: a small dark bomb, its fuse spitting sparks, a thread of smoke behind it. */
    public static final int BOMU_BOMB = 6;
    /** Slippery Defense: crescents of gloss sliding down the body, glints flashing on the skin. */
    public static final int SUBE_SHEEN = 7;
    /** Slipstream and Sliding Kick: a slick of gloss laid along the ground, wisps of wind behind the slider. */
    public static final int SUBE_SLIDE = 8;
    /** A blow sliding off the Smooth Skin: a crescent of gloss, glints and streaks flicked away. */
    public static final int SUBE_GLANCE = 9;
    /** A blow landing (tinted): a flash, rings of shock along the blow, short rays. */
    public static final int IMPACT = 10;
    /** Food Conversion and Emergency Meal: curls of steam, a warm glow, golden sparkles. */
    public static final int KUKU_STEAM = 11;
    /** Quick Feast: a golden ring laid on the ground, steam rising off the food, sparkles. */
    public static final int KUKU_FEAST = 12;
    /** A spring's launch: a shock ring off the ground, a coil of wind along the launch, rays of air, dust. */
    public static final int BANE_LAUNCH = 13;
    /** A wheel grinding: a fan of sparks, a hot glow at the contact, grit. */
    public static final int SHARI_SPARKS = 14;
    /** Wheel Drive and Wheel Charge under way (nothing drawn of its own: the client leaves {@link #SHARI_DUST} behind the wheels). */
    public static final int SHARI_TRAIL = 15;
    /** Dust kicked up behind the wheels. */
    public static final int SHARI_DUST = 16;
    /** The Beri body bursting apart or hitting: berries flying out, a blue ring, glints. */
    public static final int BERI_POP = 17;
    /** Protective Clothing and Disguise: ribbons of cloth spiralling in round the body and sewn on. */
    public static final int FUKU_CLOTH = 18;
    /** A Fuku change: a poof of smoke with scraps of cloth tumbling out of it. */
    public static final int FUKU_POOF = 19;
    /**
     * The Magical Root eaten (treasure/MagicalRootItem): roots climb the body, draw the fruit's power (its colour the tint) out of the
     * chest, out before the eyes along its way, and tear it free there: it flies away into the sky.
     */
    public static final int UPROOT = 20;

    /** The air's whites. */
    public static final int AIR_WHITE = 0xF4F8FC;
    public static final int AIR_BLUE = 0xBFD3E6;
    /** Stone and its dust, darkest first (FireMesh.puff's palette while a cloud of dust is drawn). */
    public static final int[] STONE = {0x2F2A26, 0x423B35, 0x564E46, 0x6B6259, 0x81776D, 0x978D82, 0xAEA498, 0xC6BDB1};
    public static final int ROCK = 0x6A625A;
    public static final int ROCK_DARK = 0x3E3833;
    public static final int CRACK = 0x16120F;
    /** The weight's grey. */
    public static final int WEIGHT = 0x9A9AA8;
    /** The Sube gloss: pearl and white. */
    public static final int PEARL = 0xFFE4F0;
    /** The kitchen's gold and warmth. */
    public static final int GOLD = 0xFFD36A;
    public static final int WARM = 0xFFB347;
    /** A spark's orange and yellow. */
    public static final int SPARK = 0xFF8A1A;
    public static final int SPARK_HOT = 0xFFE070;
    /** The bomb's shell. */
    public static final int BOMB = 0x2B2A30;
    /** The spring's steel. */
    public static final int STEEL = 0xC9D3DD;
    /** The cloths a Fuku user sews. */
    public static final int[] CLOTH = {0xC8303C, 0x2E4FB8, 0xE8B53A, 0x2F9E6B};
    /** The berry's lighter blue (rings and glints). */
    public static final int BERRY_LIGHT = 0x8FA8FF;

    /** A thrown rock's fall (blocks a tick, each tick). */
    static final double GRAVITY = 0.045;
    /** The bomb's fall each tick (as server/BomuKit throws it). */
    public static final double BOMB_FALL = 0.035;

    static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    static double smooth(double t) {
        double u = clamp(t);
        return u * u * (3.0 - 2.0 * u);
    }

    /** Fast out, slow in (0 to 1). */
    static double ease(double t) {
        double u = clamp(t);
        return 1.0 - (1.0 - u) * (1.0 - u);
    }

    static double r(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    /** How long a burst of {@code style} and {@code size} lasts (ticks), for the styles whose life is their own. */
    public static int life(int style, double size) {
        return switch (style) {
            case KIRO_LIGHT -> 26;
            case KIRO_HEAVY -> 30;
            case KIRO_LEAP -> 16;
            case KIRO_CRUSH -> 46;
            case BOMU_BLAST -> (int) Math.round(26.0 + 8.0 * size);
            case SUBE_SHEEN -> 26;
            case SUBE_GLANCE -> 10;
            case IMPACT -> 10;
            case KUKU_STEAM -> 30;
            case KUKU_FEAST -> 40;
            case BANE_LAUNCH -> 16;
            case SHARI_SPARKS -> 12;
            case SHARI_DUST -> 18;
            case BERI_POP -> 12;
            case FUKU_CLOTH -> 28;
            case FUKU_POOF -> 26;
            case UPROOT -> 52;
            default -> 20;
        };
    }

    /** Whether a burst of {@code style} is drawn round its user where they are now (it moves with them). */
    public static boolean follows(int style) {
        return style == SUBE_SHEEN || style == FUKU_CLOTH || style == UPROOT;
    }

    /**
     * The user's own bursts seen from their own eye (the origin): a quad whose middle is within {@link #near} of the eye is left out,
     * and every corner fades in over the next {@link #BAND} out (smoothstep on its own distance), so a ring, coil or shell passing by
     * the eye thins away toward it instead of crossing the view as a flat slab or ending at a hard-edged hole.
     */
    public static final class EyeClip implements FireMesh.Sink {
        /** Round a burst that starts away from the eye. */
        public static final double NEAR = 0.55;
        /** Round a burst drawn about the body ({@link #follows}). */
        public static final double WRAPPED = 1.2;
        /** How far past {@link #near} a corner is drawn whole. */
        public static final double BAND = 0.6;
        public FireMesh.Sink to;
        public double near = NEAR;
        private final int[] faded = new int[4];

        public EyeClip(FireMesh.Sink to) {
            this.to = to;
        }

        /** Set for a burst of {@code style}; this clip, for chaining. */
        public EyeClip of(int style) {
            this.near = follows(style) ? WRAPPED : NEAR;
            return this;
        }

        /** How much of a corner {@code d} from the eye is drawn (0 to 1). */
        public static double keep(double d, double near) {
            return smooth((d - near) / BAND);
        }

        @Override
        public void quad(double[] xyz, int[] argb) {
            double mx = (xyz[0] + xyz[3] + xyz[6] + xyz[9]) * 0.25;
            double my = (xyz[1] + xyz[4] + xyz[7] + xyz[10]) * 0.25;
            double mz = (xyz[2] + xyz[5] + xyz[8] + xyz[11]) * 0.25;
            if (mx * mx + my * my + mz * mz < this.near * this.near) {
                return;
            }
            for (int k = 0; k < 4; k++) {
                double px = xyz[k * 3];
                double py = xyz[k * 3 + 1];
                double pz = xyz[k * 3 + 2];
                double f = keep(Math.sqrt(px * px + py * py + pz * pz), this.near);
                int c = argb[k];
                int a = (int) Math.round((c >>> 24) * f);
                this.faded[k] = (c & 0xFFFFFF) | a << 24;
            }
            this.to.quad(xyz, this.faded);
        }
    }

    /**
     * One burst: {@code style} at ({@code x}, {@code y}, {@code z}) along ({@code wx}, {@code wy}, {@code wz}) (unit, or nothing),
     * {@code size} its scale (a Bomu blast's power, the Press's radius), {@code rgb} its tint (an {@link #IMPACT}'s), {@code age} ticks
     * into {@code life}; ({@code ux}, {@code uy}, {@code uz}) its user's feet now (a slide's slick runs from where it began to them).
     */
    public static void draw(FireMesh.Sink sink, int style, double x, double y, double z, double wx, double wy, double wz, double size, int rgb,
                            double age, double life, double ux, double uy, double uz, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        switch (style) {
            case KIRO_LIGHT -> kiroLight(sink, x, y, z, age, life, seed);
            case KIRO_HEAVY -> kiroHeavy(sink, x, y, z, age, life, seed);
            case KIRO_LEAP -> kiroLeap(sink, x, y, z, age, life, seed);
            case KIRO_CRUSH -> kiroCrush(sink, x, y, z, size, age, life, seed);
            case BOMU_BLAST -> bomuBlast(sink, x, y, z, wx, wy, wz, size, age, life, seed);
            case BOMU_BOMB -> bomuBomb(sink, x, y, z, wx, wy, wz, age, seed);
            case SUBE_SHEEN -> subeSheen(sink, x, y, z, age, life, seed);
            case SUBE_SLIDE -> subeSlide(sink, x, y, z, wx, wz, age, life, ux, uy, uz, seed);
            case SUBE_GLANCE -> subeGlance(sink, x, y, z, wx, wy, wz, age, life, seed);
            case IMPACT -> impact(sink, x, y, z, wx, wy, wz, size, rgb, age, life, seed);
            case KUKU_STEAM -> kukuSteam(sink, x, y, z, size, age, life, seed);
            case KUKU_FEAST -> kukuFeast(sink, x, y, z, age, life, seed);
            case BANE_LAUNCH -> baneLaunch(sink, x, y, z, wx, wy, wz, size, age, life, seed);
            case SHARI_SPARKS -> shariSparks(sink, x, y, z, wx, wy, wz, size, age, life, seed);
            case SHARI_DUST -> shariDust(sink, x, y, z, wx, wz, size, age, life, seed);
            case BERI_POP -> beriPop(sink, x, y, z, size, age, life, seed);
            case FUKU_CLOTH -> fukuCloth(sink, x, y, z, age, life, seed);
            case FUKU_POOF -> fukuPoof(sink, x, y, z, age, life, seed);
            case UPROOT -> uproot(sink, x, y, z, wx, wz, rgb, age, life, seed);
            default -> {
            }
        }
    }

    /** Where a Bomb Shot's bomb is {@code age} ticks after it left ({@code x}, {@code y}, {@code z}) at ({@code vx}, {@code vy}, {@code vz}). */
    public static double[] bombAt(double x, double y, double z, double vx, double vy, double vz, double age) {
        return new double[] {x + vx * age, y + vy * age - BOMB_FALL * age * (age - 1.0) * 0.5, z + vz * age};
    }

    // ------------------------------------------------------------------------------------------------------------ pieces

    private static final double[] B = new double[6];
    private static final double[] G = new double[6];

    /** A cloud of stone dust at ({@code x}, {@code y}, {@code z}), {@code r} round, {@code light} its band (0 dark to 1 pale). */
    static void dust(FireMesh.Sink sink, double x, double y, double z, double r, double light, double alpha, double time, int seed) {
        if (alpha < 0.004 || r < 0.03) {
            return;
        }
        FireMesh.palette(STONE);
        FireMesh.puff(sink, x, y, z, r, 0.0, 1.0, 0.0, 0.25, 0.14, 0.15 + 0.7 * clamp(light), 0.2, false, alpha, time, seed);
        FireMesh.palette(FireMesh.BAND);
    }

    /** A puff of smoke ({@link FireMesh#SMOKE}: {@code light} 0 soot to 1 ash) or of steam ({@link FireMesh#AIR}) when {@code steam}. */
    static void smoke(FireMesh.Sink sink, double x, double y, double z, double r, double light, boolean steam, double alpha, double time,
                      int seed) {
        if (alpha < 0.004 || r < 0.03) {
            return;
        }
        FireMesh.palette(steam ? FireMesh.AIR : FireMesh.SMOKE);
        FireMesh.puff(sink, x, y, z, r, 0.0, 1.0, 0.0, 0.3, 0.16, clamp(light), 0.15, false, alpha, time, seed);
        FireMesh.palette(FireMesh.BAND);
    }

    /** A rock thrown from ({@code x}, {@code y}, {@code z}) at ({@code vx}, {@code vy}, {@code vz}) a tick, {@code age} ticks into its flight. */
    static void rock(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double size, double age, int seed,
                     int rgb, double alpha) {
        double py = y + vy * age - 0.5 * GRAVITY * age * age;
        if (py < y - 0.5) {
            return; // back on the ground
        }
        FireMesh.shard(sink, x + vx * age, py, z + vz * age, size, age * 0.3 + seed % 7, seed, rgb, alpha);
    }

    /** A flat disc on the ground at ({@code x}, {@code y}, {@code z}), {@code r} round, {@code centre} alpha in its middle, {@code edge} at its rim. */
    static void disc(FireMesh.Sink sink, double x, double y, double z, double r, int rgb, double centre, double edge) {
        if (Math.max(centre, edge) < 0.004 || r < 0.02) {
            return;
        }
        int n = 18;
        int cc = FireMesh.argb(centre, rgb);
        int ce = FireMesh.argb(edge, rgb);
        for (int i = 0; i < n; i++) {
            double a0 = Math.PI * 2.0 * i / n;
            double a1 = Math.PI * 2.0 * (i + 1) / n;
            FireMesh.quad(sink, x, y, z, cc, x + Math.cos(a0) * r, y, z + Math.sin(a0) * r, ce, x + Math.cos(a1) * r, y, z + Math.sin(a1) * r, ce,
                x, y, z, cc);
        }
    }

    /**
     * A crack in the ground from ({@code x}, {@code y}, {@code z}) out along {@code angle} (radians round the up axis), {@code length}
     * long and {@code width} wide at its root, tapering to nothing, its turns jagged; {@code open} 0 to 1 how far it has run.
     */
    static void crack(FireMesh.Sink sink, double x, double y, double z, double angle, double length, double width, double open, double alpha,
                      int seed) {
        if (alpha < 0.004 || open <= 0.0) {
            return;
        }
        int n = 5;
        double px = x;
        double pz = z;
        double a = angle;
        double step = length * open / n;
        int dark = FireMesh.argb(alpha * 0.9, CRACK);
        int fade = FireMesh.argb(alpha * 0.25, CRACK);
        for (int i = 0; i < n; i++) {
            a = angle + (r(seed, i) - 0.5) * 0.9;
            double nx = px + Math.cos(a) * step;
            double nz = pz + Math.sin(a) * step;
            double w0 = width * (1.0 - (double) i / n) * 0.5;
            double w1 = width * (1.0 - (double) (i + 1) / n) * 0.5;
            double sx = -Math.sin(a);
            double sz = Math.cos(a);
            FireMesh.quad(sink, px + sx * w0, y, pz + sz * w0, dark, nx + sx * w1, y, nz + sz * w1, i == n - 1 ? fade : dark, nx - sx * w1, y,
                nz - sz * w1, i == n - 1 ? fade : dark, px - sx * w0, y, pz - sz * w0, dark);
            px = nx;
            pz = nz;
        }
    }

    /**
     * A coil (a spring of ribbon) round the axis ({@code ax}, {@code ay}, {@code az}) (unit) from ({@code x}, {@code y}, {@code z}),
     * {@code length} along it, its radius {@code r0} at its start to {@code r1} at its end, {@code turns} turns from {@code start}
     * radians, its band {@code width} wide along the axis; drawn from {@code from} to {@code to} of its length (0 to 1), clear at both
     * ends of what is drawn.
     */
    static void coil(FireMesh.Sink sink, double x, double y, double z, double ax, double ay, double az, double length, double r0, double r1,
                     double turns, double start, double width, double from, double to, int rgb, double alpha) {
        if (alpha < 0.004 || to <= from) {
            return;
        }
        FireMesh.basis(ax, ay, az, G);
        int n = Math.max(6, (int) Math.ceil(turns * 18 * (to - from) * Math.max(0.5, FireMesh.quality)));
        double hw = width * 0.5;
        double px = 0;
        double py = 0;
        double pz = 0;
        int pc = 0;
        for (int i = 0; i <= n; i++) {
            double t = from + (to - from) * i / n;
            double a = start + turns * Math.PI * 2.0 * t;
            double rr = r0 + (r1 - r0) * t;
            double cx = x + ax * length * t + (G[0] * Math.cos(a) + G[3] * Math.sin(a)) * rr;
            double cy = y + ay * length * t + (G[1] * Math.cos(a) + G[4] * Math.sin(a)) * rr;
            double cz = z + az * length * t + (G[2] * Math.cos(a) + G[5] * Math.sin(a)) * rr;
            double k = (double) i / n;
            // lit as a ribbon turning: brighter where it faces up
            double lit = 0.82 + 0.18 * (G[1] * Math.cos(a) + G[4] * Math.sin(a));
            int c = FireMesh.argb(alpha * Math.sin(Math.PI * k), FireMesh.mix(0x000000, rgb, Math.min(1.0, lit)));
            if (i > 0) {
                FireMesh.quad(sink, px - ax * hw, py - ay * hw, pz - az * hw, pc, cx - ax * hw, cy - ay * hw, cz - az * hw, c, cx + ax * hw,
                    cy + ay * hw, cz + az * hw, c, px + ax * hw, py + ay * hw, pz + az * hw, pc);
            }
            px = cx;
            py = cy;
            pz = cz;
            pc = c;
        }
    }

    /** A four-pointed glint at ({@code x}, {@code y}, {@code z}) facing the eye, {@code size} from its middle to a point. */
    static void glint(FireMesh.Sink sink, double x, double y, double z, double size, int rgb, double alpha) {
        if (alpha < 0.004 || size < 0.01) {
            return;
        }
        double l = Math.sqrt(x * x + y * y + z * z);
        if (l < 1.0E-6) {
            return;
        }
        FireMesh.basis(x / l, y / l, z / l, B);
        int tip = FireMesh.argb(0.0, rgb);
        int mid = FireMesh.argb(alpha, FireMesh.mix(rgb, 0xFFFFFF, 0.6));
        for (int k = 0; k < 2; k++) {
            int e = k == 0 ? 0 : 3;
            int f = k == 0 ? 3 : 0;
            double t = size * 0.13;
            FireMesh.quad(sink, x + B[e] * size, y + B[e + 1] * size, z + B[e + 2] * size, tip, x + B[f] * t, y + B[f + 1] * t, z + B[f + 2] * t,
                mid, x - B[e] * size, y - B[e + 1] * size, z - B[e + 2] * size, tip, x - B[f] * t, y - B[f + 1] * t, z - B[f + 2] * t, mid);
        }
        FireMesh.shell(sink, x, y, z, size * 0.22, 0xFFFFFF, alpha * 0.9, alpha * 0.2);
    }

    /**
     * A feather at ({@code x}, {@code y}, {@code z}), {@code size} long, lying along {@code yaw} (radians round the up axis), tipped by
     * {@code pitch} and rolled by {@code roll}: a curved vane, white at its tip, grey-blue at its root, its shaft a thin dark line.
     */
    static void feather(FireMesh.Sink sink, double x, double y, double z, double size, double yaw, double pitch, double roll, double alpha) {
        if (alpha < 0.004) {
            return;
        }
        double dx = Math.cos(yaw) * Math.cos(pitch);
        double dy = Math.sin(pitch);
        double dz = Math.sin(yaw) * Math.cos(pitch);
        double wx = -Math.sin(yaw) * Math.cos(roll);
        double wy = Math.sin(roll);
        double wz = Math.cos(yaw) * Math.cos(roll);
        double h = size * 0.5;
        double bx = x - dx * h;
        double by = y - dy * h;
        double bz = z - dz * h;
        int root = FireMesh.argb(alpha * 0.85, AIR_BLUE);
        int body = FireMesh.argb(alpha, 0xEEF3F8);
        int tip = FireMesh.argb(alpha * 0.9, 0xFFFFFF);
        // the shaft from root to tip, bent a little to one side; the vane's two halves round it (the wider to the left), rounded by
        // their edge points at a third and two thirds of the way
        double bend = size * 0.05;
        double[] t = {0.0, 0.3, 0.68, 1.0};
        double[] left = {0.0, 0.17, 0.14, 0.0};
        double[] right = {0.0, 0.11, 0.09, 0.0};
        double[] sx = new double[4];
        double[] sy = new double[4];
        double[] sz = new double[4];
        for (int i = 0; i < 4; i++) {
            double b = Math.sin(Math.PI * t[i]) * bend;
            sx[i] = bx + dx * size * t[i] + wx * b;
            sy[i] = by + dy * size * t[i] + wy * b;
            sz[i] = bz + dz * size * t[i] + wz * b;
        }
        for (int side = -1; side <= 1; side += 2) {
            double[] wide = side < 0 ? left : right;
            for (int i = 0; i < 3; i++) {
                double w0 = wide[i] * size * -side;
                double w1 = wide[i + 1] * size * -side;
                int c0 = i == 0 ? root : body;
                int c1 = i == 2 ? tip : body;
                FireMesh.quad(sink, sx[i], sy[i], sz[i], c0, sx[i] + wx * w0, sy[i] + wy * w0, sz[i] + wz * w0, c0, sx[i + 1] + wx * w1,
                    sy[i + 1] + wy * w1, sz[i + 1] + wz * w1, c1, sx[i + 1], sy[i + 1], sz[i + 1], c1);
            }
        }
        int shaft = FireMesh.argb(alpha * 0.7, 0x8A95A3);
        double s = size * 0.012;
        FireMesh.quad(sink, bx - dx * h * 0.25 + wx * s, by - dy * h * 0.25 + wy * s, bz - dz * h * 0.25 + wz * s, shaft, sx[3] + wx * s,
            sy[3] + wy * s, sz[3] + wz * s, shaft, sx[3] - wx * s, sy[3] - wy * s, sz[3] - wz * s, shaft, bx - dx * h * 0.25 - wx * s,
            by - dy * h * 0.25 - wy * s, bz - dz * h * 0.25 - wz * s, shaft);
    }

    // ------------------------------------------------------------------------------------------------------------ Kiro Kiro no Mi

    static void kiroLight(FireMesh.Sink sink, double x, double y, double z, double age, double life, int seed) {
        double fade = clamp((life - age) / 9.0);
        // the ground ring of air the body lifts off
        if (age < 10.0) {
            double u = age / 10.0;
            FireMesh.ring(sink, x, y + 0.05, z, 0, 1, 0, 0.4 + 1.5 * ease(u), 0.35, 0.14, AIR_WHITE, 0.55 * (1.0 - u));
            FireMesh.ring(sink, x, y + 0.05, z, 0, 1, 0, 0.3 + 0.9 * ease(u), 0.2, 0.08, AIR_BLUE, 0.4 * (1.0 - u));
        }
        // three ribbons of wind spiralling up round the body, rising and narrowing
        for (int k = 0; k < 3; k++) {
            double rise = age * 0.11 - k * 0.25;
            double from = clamp(rise - 0.95);
            double to = clamp(rise);
            coil(sink, x, y + 0.05, z, 0, 1, 0, 2.3, 0.8, 0.44, 1.25, k * 2.094 + age * 0.22, 0.17, from, to, AIR_WHITE,
                0.75 * fade);
            coil(sink, x, y + 0.05, z, 0, 1, 0, 2.3, 0.86, 0.5, 1.25, k * 2.094 + age * 0.22 + 0.2, 0.05, from, to, AIR_BLUE,
                0.6 * fade);
        }
        // feathers drifting up and fluttering
        int n = (int) Math.max(6, 11 * FireMesh.quality);
        for (int i = 0; i < n; i++) {
            int s = seed * 31 + i;
            double a = r(s, 1) * 6.283 + age * (0.03 + 0.03 * r(s, 2));
            double rad = 0.45 + 0.55 * r(s, 3) + age * 0.012;
            double h = 0.25 + r(s, 4) * 1.3 + age * (0.025 + 0.03 * r(s, 5));
            double sway = Math.sin(age * 0.22 + i * 1.7) * 0.14;
            double px = x + Math.cos(a) * rad + Math.cos(a + 1.57) * sway;
            double pz = z + Math.sin(a) * rad + Math.sin(a + 1.57) * sway;
            double flutter = Math.sin(age * 0.31 + i * 1.3) * 0.55;
            double appear = clamp((age - r(s, 6) * 4.0) / 3.0);
            feather(sink, px, y + h, pz, 0.34 + 0.14 * r(s, 7), a + 1.2 + r(s, 8), flutter * 0.6, flutter, 0.95 * fade * appear);
        }
    }

    static void kiroHeavy(FireMesh.Sink sink, double x, double y, double z, double age, double life, int seed) {
        double fade = clamp((life - age) / 10.0);
        // two bands of weight pressing down over the body to the ground
        for (int k = 0; k < 2; k++) {
            double t = age - k * 2.5;
            double u = clamp(t / 6.0);
            if (t >= 0.0 && u < 1.0) {
                double h = 2.25 * (1.0 - u * u);
                FireMesh.ring(sink, x, y + h + 0.05, z, 0, 1, 0, 0.72 - 0.1 * k + 0.12 * u, 0.32, -0.22, k == 0 ? AIR_WHITE : WEIGHT,
                    0.8 * (1.0 - 0.35 * u));
            }
        }
        // lines of weight bearing down round the body
        if (age < 8.0) {
            double u = age / 8.0;
            for (int k = 0; k < 8; k++) {
                double a = k * 0.785 + r(seed, 200 + k) * 0.4;
                double rad = 0.55 + 0.15 * r(seed, 210 + k);
                FireMesh.ray(sink, x + Math.cos(a) * rad, y + 2.6 - 1.4 * ease(u), z + Math.sin(a) * rad, 0, -1, 0, 1.2 + 0.6 * r(seed, 220 + k),
                    0.06, 0, 0.0, k % 2 == 0 ? AIR_WHITE : WEIGHT, 0.7 * (1.0 - u));
            }
        }
        double hit = age - 6.0;
        if (hit < 0.0) {
            return;
        }
        double v = clamp(hit / 11.0);
        // the shock off the ground, the ground cracking under the feet, the dust pushed out
        FireMesh.ring(sink, x, y + 0.05, z, 0, 1, 0, 0.6 + 2.0 * ease(v), 0.42, 0.12, AIR_WHITE, 0.55 * (1.0 - v));
        disc(sink, x, y + 0.025, z, 0.75, CRACK, 0.32 * fade, 0.0);
        for (int k = 0; k < 6; k++) {
            double a = k * 1.047 + r(seed, 10 + k) * 0.6;
            crack(sink, x + Math.cos(a) * 0.25, y + 0.03, z + Math.sin(a) * 0.25, a, 0.8 + 0.7 * r(seed, 20 + k), 0.13, smooth(hit / 3.0), fade,
                seed + k * 7);
        }
        int puffs = (int) Math.max(5, 9 * FireMesh.quality);
        for (int k = 0; k < puffs; k++) {
            double a = Math.PI * 2.0 * (k + r(seed, 30 + k) * 0.6) / puffs;
            double out = 0.5 + 1.5 * ease(v);
            dust(sink, x + Math.cos(a) * out, y + 0.18 + 0.25 * v, z + Math.sin(a) * out, 0.22 + 0.28 * v, 0.55, 0.5 * fade * (1.0 - 0.5 * v),
                age, seed + 40 + k);
        }
        for (int k = 0; k < 5; k++) {
            double a = r(seed, 60 + k) * 6.283;
            double sp = 0.05 + 0.05 * r(seed, 70 + k);
            rock(sink, x + Math.cos(a) * 0.4, y + 0.1, z + Math.sin(a) * 0.4, Math.cos(a) * sp, 0.16 + 0.1 * r(seed, 80 + k), Math.sin(a) * sp,
                0.07 + 0.06 * r(seed, 90 + k), hit, seed + 100 + k, k % 2 == 0 ? ROCK : ROCK_DARK, fade);
        }
    }

    static void kiroLeap(FireMesh.Sink sink, double x, double y, double z, double age, double life, int seed) {
        double u = age / life;
        double v = clamp(age / 8.0);
        FireMesh.ring(sink, x, y + 0.05, z, 0, 1, 0, 0.3 + 2.0 * ease(v), 0.4, 0.2, AIR_WHITE, 0.65 * (1.0 - v));
        if (age >= 2.0) {
            double w = clamp((age - 2.0) / 8.0);
            FireMesh.ring(sink, x, y + 0.05, z, 0, 1, 0, 0.25 + 1.2 * ease(w), 0.25, 0.1, AIR_BLUE, 0.5 * (1.0 - w));
        }
        // rays of air thrown up off the ground round the body
        for (int k = 0; k < 8; k++) {
            double a = k * 0.785 + r(seed, k) * 0.5;
            double ox = Math.cos(a);
            double oz = Math.sin(a);
            double rad = 0.45 + 0.4 * ease(v);
            double dx = ox * 0.3;
            double dy = 1.0;
            double dz = oz * 0.3;
            double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
            FireMesh.ray(sink, x + ox * rad, y + 0.1 + 0.9 * ease(v), z + oz * rad, dx / dl, dy / dl, dz / dl, 1.6 * (1.0 - u) + 0.3, 0.07, 0,
                0.0, AIR_WHITE, 0.6 * (1.0 - u));
        }
        int puffs = (int) Math.max(4, 7 * FireMesh.quality);
        for (int k = 0; k < puffs; k++) {
            double a = Math.PI * 2.0 * (k + r(seed, 20 + k)) / puffs;
            double out = 0.4 + 1.1 * ease(v);
            dust(sink, x + Math.cos(a) * out, y + 0.15, z + Math.sin(a) * out, 0.2 + 0.22 * v, 0.7, 0.55 * (1.0 - u), age, seed + 30 + k);
        }
    }

    static void kiroCrush(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int seed) {
        double rr = Math.max(1.5, radius);
        double u = age / life;
        double fade = clamp((life - age) / 14.0);
        if (age < 5.0) {
            double f = 1.0 - age / 5.0;
            if (sink instanceof EyeClip) {
                // from the user's own eye, inside it, the flash's shell would cross the view in facets: the ground flashes instead
                disc(sink, x, y + 0.04, z, 1.0 + age * 0.9, 0xFFFFFF, 0.75 * f, 0.0);
            } else {
                FireMesh.shell(sink, x, y + 0.6, z, 0.8 + age * 0.55, 0xFFFFFF, 0.7 * f, 0.0);
            }
        }
        // the dome of shock and the wall of it racing out along the ground
        if (age < 10.0) {
            double f = age / 10.0;
            FireMesh.shell(sink, x, y, z, 0.5 + rr * 1.25 * ease(f), AIR_WHITE, 0.0, 0.42 * (1.0 - f));
        }
        for (int k = 0; k < 2; k++) {
            double a = age - k * 3.0;
            if (a >= 0.0 && a < 14.0) {
                double v = a / 14.0;
                FireMesh.ring(sink, x, y + 0.05, z, 0, 1, 0, 0.6 + rr * 1.55 * ease(v), 0.45 + 0.12 * rr * (1.0 - v), 0.95 * (1.0 - v) + 0.2,
                    k == 0 ? AIR_WHITE : STONE[6], 0.72 * (1.0 - v));
            }
        }
        // the crater and the cracks running out of it
        disc(sink, x, y + 0.025, z, rr * 0.6, CRACK, 0.6 * fade, 0.0);
        disc(sink, x, y + 0.03, z, rr * 0.3, 0x000000, 0.35 * fade, 0.0);
        int cracks = 9;
        for (int k = 0; k < cracks; k++) {
            double a = Math.PI * 2.0 * (k + r(seed, 10 + k) * 0.7) / cracks;
            crack(sink, x + Math.cos(a) * rr * 0.2, y + 0.035, z + Math.sin(a) * rr * 0.2, a, rr * (0.75 + 0.55 * r(seed, 20 + k)), 0.22,
                smooth(age / 3.0), fade, seed + k * 13);
        }
        // rocks hurled up and falling back
        int rocks = (int) Math.max(6, 12 * FireMesh.quality);
        for (int k = 0; k < rocks; k++) {
            double a = r(seed, 40 + k) * 6.283;
            double sp = 0.08 + 0.14 * r(seed, 50 + k);
            rock(sink, x + Math.cos(a) * rr * 0.3, y + 0.15, z + Math.sin(a) * rr * 0.3, Math.cos(a) * sp, 0.28 + 0.2 * r(seed, 60 + k),
                Math.sin(a) * sp, 0.12 + 0.2 * r(seed, 70 + k), age, seed + 80 + k, k % 3 == 0 ? ROCK_DARK : ROCK, fade);
        }
        // dust rolling out and rising
        int clouds = (int) Math.max(6, 11 * FireMesh.quality);
        for (int k = 0; k < clouds; k++) {
            double a = Math.PI * 2.0 * (k + r(seed, 90 + k) * 0.8) / clouds;
            double out = rr * (0.35 + 0.85 * ease(age / 16.0)) * (0.85 + 0.3 * r(seed, 100 + k));
            double rise = 0.25 + 1.1 * u * (0.6 + 0.6 * r(seed, 110 + k));
            double size = rr * 0.22 * (0.55 + 0.85 * ease(age / 14.0)) * (0.8 + 0.4 * r(seed, 120 + k));
            dust(sink, x + Math.cos(a) * out, y + rise, z + Math.sin(a) * out, Math.min(size, 1.6), 0.35 + 0.4 * r(seed, 130 + k),
                0.62 * (1.0 - u * u), age, seed + 140 + k);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Bomu Bomu no Mi

    static void bomuBlast(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double power, double age,
                          double life, int seed) {
        double rr = 0.9 + 0.85 * Math.max(0.5, power);
        double u = age / life;
        double bx = wx * rr * 0.28;
        double by = wy * rr * 0.28;
        double bz = wz * rr * 0.28;
        if (age < 4.0) {
            FireMesh.shell(sink, x, y, z, rr * (0.45 + 0.3 * age), 0xFFF6D8, 0.85 * (1.0 - age / 4.0), 0.0);
        }
        // the shock: a ring along the ground and a shell
        if (age < 8.0) {
            double f = age / 8.0;
            FireMesh.ring(sink, x, y - rr * 0.25, z, 0, 1, 0, rr * (0.6 + 1.5 * ease(f)), 0.35 + 0.1 * rr, rr * 0.16, AIR_WHITE, 0.62 * (1.0 - f));
            FireMesh.shell(sink, x, y, z, rr * (0.55 + 1.15 * ease(f)), AIR_WHITE, 0.0, 0.38 * (1.0 - f));
        }
        // the fireball: tongues of fire thrown out of the middle, burning down
        if (age < 13.0) {
            int n = (int) Math.max(5, 8 * FireMesh.quality);
            for (int i = 0; i < n; i++) {
                int s = seed * 17 + i;
                double a = r(s, 1) * 6.283;
                double e = (r(s, 2) - 0.3) * 1.4;
                double dx = Math.cos(a) * Math.cos(e);
                double dy = Math.sin(e);
                double dz = Math.sin(a) * Math.cos(e);
                double out = rr * (0.25 + 0.35 * r(s, 3)) * ease(age / 6.0);
                double size = rr * (0.32 + 0.16 * r(s, 4)) * (0.7 + 0.5 * ease(age / 5.0)) * (1.0 - 0.55 * clamp((age - 6.0) / 7.0));
                double heat = Math.max(0.2, 0.97 - 0.065 * age - 0.1 * r(s, 5));
                double alpha = 1.0 - clamp((age - 8.0) / 5.0);
                FireMesh.puff(sink, x + bx * ease(age / 6.0) + dx * out, y + by * ease(age / 6.0) + dy * out + age * 0.03,
                    z + bz * ease(age / 6.0) + dz * out, size, dx, dy + 0.3, dz, 0.25, 0.28, heat, 0.35, true, alpha, age * 2.0, s);
            }
            FireMesh.puff(sink, x, y + age * 0.03, z, rr * 0.5 * (1.0 - 0.5 * clamp(age / 13.0)), 0, 1, 0, 0.1, 0.2,
                Math.max(0.3, 1.0 - 0.06 * age), 0.3, false, 1.0 - clamp((age - 7.0) / 6.0), age * 2.0, seed);
            if (sink instanceof EyeClip && x * x + y * y + z * z < rr * rr * 1.44) {
                fireRing(sink, x, y, z, rr, age, seed);
            }
        }
        // sparks flung out and falling
        if (age < 13.0) {
            int n = (int) Math.max(6, 12 * FireMesh.quality);
            for (int i = 0; i < n; i++) {
                int s = seed * 29 + i;
                double a = r(s, 1) * 6.283;
                double e = (r(s, 2) - 0.25) * 1.6;
                double dx = Math.cos(a) * Math.cos(e) + wx * 0.4;
                double dy = Math.sin(e) + wy * 0.4;
                double dz = Math.sin(a) * Math.cos(e) + wz * 0.4;
                double sp = rr * (0.18 + 0.16 * r(s, 3));
                double t = age;
                double px = x + dx * sp * t;
                double py = y + dy * sp * t - 0.02 * t * t;
                double pz = z + dz * sp * t;
                FireMesh.streak(sink, px, py, pz, dx * sp, dy * sp - 0.04 * t, dz * sp, 0.3 + sp, 0.035, r(s, 4) < 0.5 ? SPARK : SPARK_HOT,
                    1.0 - age / 13.0);
            }
        }
        // the soot billowing up and spreading
        int clouds = (int) Math.max(4, 7 * FireMesh.quality);
        for (int i = 0; i < clouds; i++) {
            int s = seed * 7 + i;
            double a = Math.PI * 2.0 * (i + r(s, 1)) / clouds;
            double e = r(s, 2) * 0.9;
            double out = rr * (0.3 + 0.5 * ease((age - 2.0) / 14.0));
            double px = x + bx + Math.cos(a) * Math.cos(e) * out;
            double py = y + by + Math.sin(e) * out * 0.7 + rr * 0.15 + age * 0.045;
            double pz = z + bz + Math.sin(a) * Math.cos(e) * out;
            double size = rr * (0.3 + 0.12 * r(s, 3)) * (0.55 + 0.75 * ease((age - 2.0) / 16.0));
            double alpha = 0.78 * clamp((age - 2.5) / 3.0) * Math.pow(1.0 - u, 1.3);
            smoke(sink, px, py, pz, Math.min(size, 2.4), 0.12 + 0.3 * r(s, 4) + 0.2 * u, false, alpha, age, s);
        }
        // debris
        for (int i = 0; i < 5; i++) {
            int s = seed * 41 + i;
            double a = r(s, 1) * 6.283;
            double sp = 0.1 + 0.12 * r(s, 2);
            rock(sink, x, y, z, Math.cos(a) * sp + wx * 0.1, 0.2 + 0.18 * r(s, 3), Math.sin(a) * sp + wz * 0.1, 0.06 + 0.07 * r(s, 4), age, s,
                ROCK_DARK, clamp((life - age) / 8.0));
        }
    }

    /**
     * A blast round the user's own body seen from their own eye: the fireball is all round the eye, and FireMesh.puff never draws a
     * puff the eye is in (nor one wider than a sixth of its distance), so the fire rolls out from under them along the ground instead,
     * a ring of tongues spreading to {@code rr} × 1.7 and burning down. The ground is taken 0.8 under the blast, never more than 1.5
     * under the eye (where a standing user's feet are).
     */
    static void fireRing(FireMesh.Sink sink, double x, double y, double z, double rr, double age, int seed) {
        double gy = Math.max(y - 0.8, -1.5);
        double v = ease(age / 9.0);
        int n = (int) Math.max(9, 16 * FireMesh.quality);
        for (int i = 0; i < n; i++) {
            int s = seed * 53 + i;
            double a = Math.PI * 2.0 * (i + r(s, 1) * 0.6) / n;
            double out = rr * (0.45 + 1.25 * v) * (0.88 + 0.24 * r(s, 2));
            double size = rr * (0.2 + 0.1 * r(s, 3)) * (0.75 + 0.5 * v) * (1.0 - 0.5 * clamp((age - 7.0) / 6.0));
            double heat = Math.max(0.2, 0.95 - 0.06 * age - 0.1 * r(s, 4));
            double ox = Math.cos(a);
            double oz = Math.sin(a);
            FireMesh.puff(sink, x + ox * out, gy + size * 0.55 + age * 0.02, z + oz * out, size, ox, 0.35, oz, 0.45, 0.32, heat, 0.4,
                true, 1.0 - clamp((age - 8.0) / 5.0), age * 2.0, s);
        }
    }

    static void bomuBomb(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double age, int seed) {
        double[] p = bombAt(x, y, z, vx, vy, vz, age);
        double dvy = vy - BOMB_FALL * (age - 0.5);
        // a thread of smoke behind it
        for (int k = 1; k <= 6; k++) {
            double t = age - k * 0.9;
            if (t < 0.0) {
                break;
            }
            double[] q = bombAt(x, y, z, vx, vy, vz, t);
            smoke(sink, q[0], q[1] + k * 0.03, q[2], 0.07 + 0.035 * k, 0.45 + 0.05 * k, false, 0.5 * (1.0 - k / 7.0), age + k, seed + k);
        }
        LesserArt.berry(sink, p[0], p[1], p[2], 0.15, BOMB, 1.0);
        // its cap and fuse, the fuse spitting sparks
        double sl = Math.max(1.0E-6, Math.sqrt(vx * vx + dvy * dvy + vz * vz));
        double fx = p[0] - vx / sl * 0.05;
        double fy = p[1] + 0.17;
        double fz = p[2] - vz / sl * 0.05;
        FireMesh.tube(sink, p[0], p[1] + 0.12, p[2], fx, fy + 0.07, fz, 0.035, 0.012, 0x5A4630, 0x8A6A40, 0x3A2A18, 0.3, 1.0, 0.0, age, seed);
        double flick = 0.75 + 0.25 * Math.sin(age * 3.1 + seed);
        FireMesh.shell(sink, fx, fy + 0.08, fz, 0.09 * flick, SPARK_HOT, 0.9, 0.3);
        FireMesh.shell(sink, fx, fy + 0.08, fz, 0.2 * flick, SPARK, 0.35, 0.0);
        for (int k = 0; k < 4; k++) {
            int s = seed * 5 + k + (int) age * 4;
            double a = r(s, 1) * 6.283;
            double dx = Math.cos(a) * 0.6;
            double dz = Math.sin(a) * 0.6;
            double dy = 0.5 + 0.5 * r(s, 2);
            double t = (age * 3.0 + k * 0.7) % 2.0;
            FireMesh.streak(sink, fx + dx * 0.08 * t, fy + 0.08 + dy * 0.08 * t, fz + dz * 0.08 * t, dx, dy, dz, 0.12, 0.015, SPARK_HOT,
                1.0 - t / 2.0);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Sube Sube no Mi

    static void subeSheen(FireMesh.Sink sink, double x, double y, double z, double age, double life, int seed) {
        double fade = clamp((life - age) / 8.0);
        double in = clamp(age / 3.0);
        // crescents of gloss sliding down the body
        for (int k = 0; k < 6; k++) {
            double t = (age * 0.06 + k / 6.0) % 1.0;
            double h = 2.0 - 1.85 * t;
            double rad = 0.42 + 0.14 * Math.sin(Math.PI * clamp(h / 1.9));
            FireMesh.arc(sink, x, y + h, z, 0, 1, 0, rad, 0.16, k * 2.4 + age * 0.16, 2.6, -0.16, FireMesh.mix(PEARL, 0xFFFFFF, 0.35),
                0.85 * fade * in * Math.sin(Math.PI * t));
        }
        // runs of slick down the body
        for (int k = 0; k < 5; k++) {
            int s = seed * 7 + k;
            double a = r(s, 1) * 6.283;
            double t = (age * 0.09 + r(s, 2)) % 1.0;
            double rad = 0.4;
            FireMesh.ray(sink, x + Math.cos(a) * rad, y + 1.9 - 1.3 * t, z + Math.sin(a) * rad, 0, -1, 0, 0.6, 0.05, 0, 0.0, 0xFFFFFF,
                0.7 * fade * in * Math.sin(Math.PI * t));
        }
        // a shell of shine round the whole body, brightest at its edge
        FireMesh.shell(sink, x, y + 1.0, z, 0.95 + 0.1 * Math.sin(age * 0.3), PEARL, 0.0, 0.2 * fade * in);
        // glints flashing on the skin
        for (int k = 0; k < 7; k++) {
            int s = seed * 11 + k;
            double g = age * 0.21 + r(s, 1) * 6.283;
            double flash = Math.pow(Math.max(0.0, Math.sin(g)), 6);
            double a = r(s, 2) * 6.283 + age * 0.02;
            double h = 0.25 + 1.6 * r(s, 3);
            double rad = 0.3 + 0.08 * Math.sin(Math.PI * h / 1.9);
            glint(sink, x + Math.cos(a) * rad, y + h, z + Math.sin(a) * rad, 0.3 * flash, PEARL, fade * flash);
        }
    }

    static void subeSlide(FireMesh.Sink sink, double x, double y, double z, double wx, double wz, double age, double life, double ux, double uy,
                          double uz, int seed) {
        double wl = Math.sqrt(wx * wx + wz * wz);
        if (wl < 1.0E-6) {
            return;
        }
        double fx = wx / wl;
        double fz = wz / wl;
        double sx = -fz;
        double sz = fx;
        double fade = clamp((life - age) / 12.0);
        double along = (ux - x) * fx + (uz - z) * fz;
        double length = Math.max(0.0, Math.min(14.0, along));
        if (length < 0.1) {
            return;
        }
        // the slick laid along the ground: a sheen fading toward where it began, a bright streak of shine down its middle
        int n = Math.max(2, (int) Math.ceil(length * 2.0));
        double gy = y + 0.03;
        for (int i = 0; i < n; i++) {
            double t0 = (double) i / n;
            double t1 = (double) (i + 1) / n;
            double a0 = fade * (0.25 + 0.75 * t0);
            double a1 = fade * (0.25 + 0.75 * t1);
            double d0 = length * t0;
            double d1 = length * t1;
            double half = 0.34;
            int c0 = FireMesh.argb(0.55 * a0, FireMesh.mix(PEARL, 0xFFFFFF, 0.4));
            int c1 = FireMesh.argb(0.55 * a1, FireMesh.mix(PEARL, 0xFFFFFF, 0.4));
            int e0 = FireMesh.argb(0.0, PEARL);
            FireMesh.quad(sink, x + fx * d0 + sx * half, gy, z + fz * d0 + sz * half, e0, x + fx * d1 + sx * half, gy, z + fz * d1 + sz * half, e0,
                x + fx * d1, gy, z + fz * d1, c1, x + fx * d0, gy, z + fz * d0, c0);
            FireMesh.quad(sink, x + fx * d0, gy, z + fz * d0, c0, x + fx * d1, gy, z + fz * d1, c1, x + fx * d1 - sx * half, gy,
                z + fz * d1 - sz * half, e0, x + fx * d0 - sx * half, gy, z + fz * d0 - sz * half, e0);
            // the streak of shine, broken where the light catches it
            double shine = 0.5 + 0.5 * Math.sin(d0 * 2.3 - age * 0.9);
            int h0 = FireMesh.argb(0.75 * a0 * shine, 0xFFFFFF);
            int h1 = FireMesh.argb(0.75 * a1 * shine, 0xFFFFFF);
            double w = 0.05;
            FireMesh.quad(sink, x + fx * d0 + sx * w, gy + 0.005, z + fz * d0 + sz * w, h0, x + fx * d1 + sx * w, gy + 0.005, z + fz * d1 + sz * w,
                h1, x + fx * d1 - sx * w, gy + 0.005, z + fz * d1 - sz * w, h1, x + fx * d0 - sx * w, gy + 0.005, z + fz * d0 - sz * w, h0);
        }
        // glints sparkling on the slick
        for (int k = 0; k < 8; k++) {
            int s = seed * 13 + k;
            double flash = Math.pow(Math.max(0.0, Math.sin(age * 0.35 + r(s, 1) * 6.283)), 5);
            double d = length * r(s, 2);
            double side = (r(s, 3) - 0.5) * 0.5;
            glint(sink, x + fx * d + sx * side, gy + 0.08, z + fz * d + sz * side, 0.26 * flash, PEARL, fade * flash);
        }
        // wisps of wind behind the slider
        double wisp = clamp((life - 12.0 - age) / 4.0 + 1.0) * fade;
        for (int k = 0; k < 3; k++) {
            double h = 0.35 + 0.45 * k + 0.08 * Math.sin(age * 0.5 + k);
            double off = (k - 1) * 0.28;
            FireMesh.ray(sink, ux - fx * 0.4 + sx * off, uy + h, uz - fz * 0.4 + sz * off, -fx, 0.0, -fz, Math.min(length, 2.6), 0.06, 3,
                age * 0.12 + k * 0.3, AIR_WHITE, 0.55 * wisp);
        }
    }

    static void subeGlance(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double age, double life, int seed) {
        double u = age / life;
        double wl = Math.sqrt(wx * wx + wy * wy + wz * wz);
        double fx = wl < 1.0E-6 ? 0.0 : wx / wl;
        double fy = wl < 1.0E-6 ? 0.0 : wy / wl;
        double fz = wl < 1.0E-6 ? 1.0 : wz / wl;
        // the side the blow slid off along (any side for a blow straight up or down)
        double sx = -fz;
        double sz = fx;
        double sl = Math.sqrt(sx * sx + sz * sz);
        sx = sl < 1.0E-6 ? 1.0 : sx / sl;
        sz = sl < 1.0E-6 ? 0.0 : sz / sl;
        FireMesh.arc(sink, x, y, z, sx, 0.0, sz, 0.45 + 0.35 * ease(u), 0.14, Math.atan2(fy, 1.0) - 1.2 + u * 0.8, 1.9, 0.15,
            FireMesh.mix(PEARL, 0xFFFFFF, 0.6), 0.85 * (1.0 - u));
        FireMesh.arc(sink, x, y, z, 0, 1, 0, 0.5 + 0.3 * ease(u), 0.08, Math.atan2(fz, fx) - 1.0 + u, 2.0, -0.1, PEARL, 0.55 * (1.0 - u));
        for (int k = 0; k < 4; k++) {
            int s = seed * 3 + k;
            double a = r(s, 1) * 6.283;
            double rad = 0.25 + 0.35 * ease(u);
            glint(sink, x + Math.cos(a) * rad, y + (r(s, 2) - 0.5) * 0.8, z + Math.sin(a) * rad, 0.22 * (1.0 - u) * (0.6 + 0.4 * r(s, 3)), PEARL,
                1.0 - u);
        }
        for (int k = 0; k < 3; k++) {
            double side = k - 1.0;
            double dx = fx * 0.2 + sx * side * 0.9;
            double dy = 0.7;
            double dz = fz * 0.2 + sz * side * 0.9;
            double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
            double d = 0.2 + 0.9 * ease(u);
            FireMesh.streak(sink, x + dx / dl * d, y + dy / dl * d, z + dz / dl * d, dx, dy, dz, 0.35, 0.025, PEARL, 0.9 * (1.0 - u));
        }
    }

    // ------------------------------------------------------------------------------------------------------------ a blow landing

    static void impact(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double size, int rgb, double age,
                       double life, int seed) {
        double s = Math.max(0.4, size);
        double u = age / life;
        double wl = Math.sqrt(wx * wx + wy * wy + wz * wz);
        double fx = wl < 1.0E-6 ? 0.0 : wx / wl;
        double fy = wl < 1.0E-6 ? 1.0 : wy / wl;
        double fz = wl < 1.0E-6 ? 0.0 : wz / wl;
        if (age < 3.0) {
            FireMesh.shell(sink, x, y, z, 0.25 + 0.3 * age * s, 0xFFFFFF, 0.75 * (1.0 - age / 3.0), 0.0);
        }
        int light = FireMesh.mix(rgb, 0xFFFFFF, 0.55);
        FireMesh.ring(sink, x, y, z, fx, fy, fz, (0.3 + 1.1 * ease(u)) * s, 0.2 * s, 0.3 * s, light, 0.8 * (1.0 - u));
        if (age >= 1.5) {
            double v = clamp((age - 1.5) / (life - 1.5));
            FireMesh.ring(sink, x + fx * 0.3 * s * v, y + fy * 0.3 * s * v, z + fz * 0.3 * s * v, fx, fy, fz, (0.2 + 0.7 * ease(v)) * s, 0.13 * s,
                0.2 * s, 0xFFFFFF, 0.6 * (1.0 - v));
        }
        FireMesh.basis(fx, fy, fz, B);
        for (int k = 0; k < 8; k++) {
            double a = k * 0.785 + r(seed, k) * 0.5;
            double dx = fx * 0.55 + (B[0] * Math.cos(a) + B[3] * Math.sin(a)) * 0.85;
            double dy = fy * 0.55 + (B[1] * Math.cos(a) + B[4] * Math.sin(a)) * 0.85;
            double dz = fz * 0.55 + (B[2] * Math.cos(a) + B[5] * Math.sin(a)) * 0.85;
            double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
            double from = s * (0.2 + 0.5 * ease(u));
            FireMesh.ray(sink, x + dx / dl * from, y + dy / dl * from, z + dz / dl * from, dx / dl, dy / dl, dz / dl,
                s * (0.45 + 0.5 * r(seed, 10 + k)) * (1.0 - u), 0.05 * s, 0, 0.0, k % 2 == 0 ? rgb : light, 0.85 * (1.0 - u));
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Kuku Kuku no Mi

    static void kukuSteam(FireMesh.Sink sink, double x, double y, double z, double size, double age, double life, int seed) {
        double s = Math.max(0.4, size);
        double u = age / life;
        double fade = clamp((life - age) / 10.0);
        if (age < 8.0) {
            FireMesh.shell(sink, x, y, z, 0.28 * s, WARM, 0.4 * (1.0 - age / 8.0), 0.1 * (1.0 - age / 8.0));
        }
        // curls of steam rising
        for (int k = 0; k < 6; k++) {
            int sd = seed * 19 + k;
            double t = age - k * 2.5;
            if (t < 0.0) {
                continue;
            }
            double h = t * 0.045 * s;
            double sway = Math.sin(t * 0.25 + k * 1.9) * 0.12 * s * (0.5 + h);
            double a = r(sd, 1) * 6.283;
            double px = x + Math.cos(a) * 0.12 * s + sway;
            double pz = z + Math.sin(a) * 0.12 * s;
            double rr = (0.08 + 0.09 * h / s + 0.03 * r(sd, 2)) * s;
            smoke(sink, px, y + h, pz, rr, 0.75 + 0.2 * r(sd, 3), true, 0.5 * fade * clamp(t / 3.0) * (1.0 - clamp(h / (1.3 * s))), age, sd);
        }
        coil(sink, x, y, z, 0, 1, 0, 0.9 * s, 0.1 * s, 0.26 * s, 1.5, age * 0.25, 0.05 * s, clamp(age / 10.0 - 0.6), clamp(age / 10.0),
            0xFFFFFF, 0.45 * fade);
        // warm sparkles twinkling round it
        for (int k = 0; k < 6; k++) {
            int sd = seed * 23 + k;
            double flash = Math.pow(Math.max(0.0, Math.sin(age * 0.4 + r(sd, 1) * 6.283)), 4);
            double a = r(sd, 2) * 6.283 + age * 0.05;
            double rad = (0.2 + 0.3 * r(sd, 3)) * s;
            glint(sink, x + Math.cos(a) * rad, y + (r(sd, 4) - 0.2) * 0.6 * s + u * 0.3, z + Math.sin(a) * rad, 0.13 * s * flash, GOLD,
                fade * flash);
        }
    }

    static void kukuFeast(FireMesh.Sink sink, double x, double y, double z, double age, double life, int seed) {
        double fade = clamp((life - age) / 12.0);
        double open = ease(age / 7.0);
        // the golden ring the feast is laid out in, and its warm glow
        FireMesh.ring(sink, x, y + 0.05, z, 0, 1, 0, 0.35 + 0.9 * open, 0.16, 0.06, GOLD, 0.7 * fade);
        if (age < 9.0) {
            FireMesh.ring(sink, x, y + 0.05, z, 0, 1, 0, 0.5 + 2.0 * ease(age / 9.0), 0.3, 0.1, 0xFFFFFF, 0.5 * (1.0 - age / 9.0));
        }
        disc(sink, x, y + 0.03, z, 1.3 * open, WARM, 0.22 * fade, 0.0);
        // steam rising off the food in three columns
        for (int c = 0; c < 3; c++) {
            double a = c * 2.094 + 0.4;
            double cx = x + Math.cos(a) * 0.5;
            double cz = z + Math.sin(a) * 0.5;
            for (int k = 0; k < 4; k++) {
                int sd = seed * 37 + c * 5 + k;
                double t = age - 3.0 - k * 3.0;
                if (t < 0.0) {
                    continue;
                }
                double h = 0.3 + t * 0.05;
                double sway = Math.sin(t * 0.22 + c * 2.0 + k) * 0.1 * h;
                smoke(sink, cx + sway, y + h, cz, 0.12 + 0.07 * h, 0.8, true, 0.5 * fade * clamp(t / 3.0) * (1.0 - clamp(h / 2.0)), age, sd);
            }
        }
        // sparkles popping over it
        for (int k = 0; k < 10; k++) {
            int sd = seed * 43 + k;
            double flash = Math.pow(Math.max(0.0, Math.sin(age * 0.33 + r(sd, 1) * 6.283)), 4);
            double a = r(sd, 2) * 6.283;
            double rad = 0.3 + 1.0 * r(sd, 3);
            glint(sink, x + Math.cos(a) * rad, y + 0.3 + 1.2 * r(sd, 4) + age * 0.01, z + Math.sin(a) * rad, 0.15 * flash, GOLD, fade * flash);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Bane Bane no Mi

    static void baneLaunch(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double size, double age,
                           double life, int seed) {
        double s = Math.max(0.4, size);
        double u = age / life;
        double wl = Math.sqrt(wx * wx + wy * wy + wz * wz);
        double fx = wl < 1.0E-6 ? 0.0 : wx / wl;
        double fy = wl < 1.0E-6 ? 1.0 : wy / wl;
        double fz = wl < 1.0E-6 ? 0.0 : wz / wl;
        double v = clamp(age / 7.0);
        FireMesh.ring(sink, x, y + 0.05, z, 0, 1, 0, (0.3 + 1.6 * ease(v)) * s, 0.3 * s, 0.15 * s, AIR_WHITE, 0.62 * (1.0 - v));
        // a coil of wind left along the launch, unwinding as it fades
        double drawn = clamp(age / 3.0);
        coil(sink, x, y + 0.25, z, fx, fy, fz, 2.6 * s, 0.32 * s * (1.0 + 0.6 * u), 0.22 * s * (1.0 + 0.9 * u), 3.0, age * 0.3, 0.11 * s, 0.0,
            drawn, STEEL, 0.9 * (1.0 - u));
        coil(sink, x, y + 0.25, z, fx, fy, fz, 2.6 * s, 0.4 * s * (1.0 + 0.8 * u), 0.3 * s * (1.0 + 1.0 * u), 3.0, age * 0.3 + Math.PI, 0.05 * s,
            0.0, drawn, AIR_WHITE, 0.45 * (1.0 - u));
        // rays of air off the ground
        for (int k = 0; k < 6; k++) {
            double a = k * 1.047 + r(seed, k) * 0.5;
            double dx = Math.cos(a) * 0.95 - fx * 0.3;
            double dz = Math.sin(a) * 0.95 - fz * 0.3;
            double dl = Math.sqrt(dx * dx + 0.01 + dz * dz);
            FireMesh.ray(sink, x + dx / dl * 0.3 * s, y + 0.08, z + dz / dl * 0.3 * s, dx / dl, 0.1 / dl, dz / dl, 1.3 * s * ease(v + 0.2) * (1.0 - u),
                0.06 * s, 0, 0.0, AIR_WHITE, 0.6 * (1.0 - u));
        }
        int puffs = (int) Math.max(3, 6 * FireMesh.quality);
        for (int k = 0; k < puffs; k++) {
            double a = Math.PI * 2.0 * (k + r(seed, 20 + k)) / puffs;
            double out = (0.35 + 0.9 * ease(v)) * s;
            dust(sink, x + Math.cos(a) * out, y + 0.15, z + Math.sin(a) * out, (0.15 + 0.15 * v) * s, 0.65, 0.4 * (1.0 - u), age, seed + 30 + k);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Shari Shari no Mi

    static void shariSparks(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double size, double age,
                            double life, int seed) {
        double s = Math.max(0.5, size);
        double u = age / life;
        double wl = Math.sqrt(wx * wx + wy * wy + wz * wz);
        double fx = wl < 1.0E-6 ? 0.0 : wx / wl;
        double fz = wl < 1.0E-6 ? 1.0 : wz / wl;
        double sx = -fz;
        double sz = fx;
        if (age < 5.0) {
            FireMesh.shell(sink, x, y, z, 0.32 * s, SPARK, 0.6 * (1.0 - age / 5.0), 0.15);
            FireMesh.shell(sink, x, y, z, 0.14 * s, SPARK_HOT, 0.9 * (1.0 - age / 5.0), 0.3);
        }
        // the fan of sparks thrown off the grinding tread: back off the blow, up and out to both sides
        int n = (int) Math.max(8, 16 * FireMesh.quality);
        for (int i = 0; i < n; i++) {
            int sd = seed * 31 + i;
            double side = r(sd, 1) * 2.0 - 1.0;
            double dx = -fx * 0.5 + sx * side * 0.95;
            double dy = 0.2 + 0.8 * r(sd, 2);
            double dz = -fz * 0.5 + sz * side * 0.95;
            double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
            double sp = (0.22 + 0.22 * r(sd, 3)) * s;
            double t = age;
            double vx = dx / dl * sp;
            double vy = dy / dl * sp;
            double vz = dz / dl * sp;
            FireMesh.streak(sink, x + vx * t, y + vy * t - 0.015 * t * t, z + vz * t, vx, vy - 0.03 * t, vz, 0.25 + sp * 1.3, 0.025,
                r(sd, 4) < 0.5 ? SPARK : SPARK_HOT, 1.0 - u);
        }
        for (int k = 0; k < 4; k++) {
            int sd = seed * 7 + k;
            double a = r(sd, 1) * 6.283;
            rock(sink, x, y, z, Math.cos(a) * 0.08 - fx * 0.05, 0.15 + 0.1 * r(sd, 2), Math.sin(a) * 0.08 - fz * 0.05, 0.04 + 0.04 * r(sd, 3), age,
                sd, ROCK_DARK, 1.0 - u);
        }
    }

    static void shariDust(FireMesh.Sink sink, double x, double y, double z, double wx, double wz, double size, double age, double life,
                          int seed) {
        double u = age / life;
        double s = Math.max(0.3, size);
        dust(sink, x - wx * 0.6 * ease(u), y + 0.15 + 0.35 * u, z - wz * 0.6 * ease(u), (0.18 + 0.32 * ease(u)) * s, 0.62,
            0.45 * Math.min(1.0, age / 2.0) * (1.0 - u), age, seed);
    }

    // ------------------------------------------------------------------------------------------------------------ Beri Beri no Mi

    static void beriPop(FireMesh.Sink sink, double x, double y, double z, double size, double age, double life, int seed) {
        double s = Math.max(0.4, size);
        double u = age / life;
        if (age < 3.0) {
            FireMesh.shell(sink, x, y, z, 0.35 * s, BERRY_LIGHT, 0.55 * (1.0 - age / 3.0), 0.0);
        }
        FireMesh.ring(sink, x, y, z, 0, 1, 0, (0.3 + 1.1 * ease(u)) * s, 0.14 * s, 0.1 * s, BERRY_LIGHT, 0.7 * (1.0 - u));
        // little berries popping out and shrinking away
        int n = 8;
        for (int k = 0; k < n; k++) {
            int sd = seed * 13 + k;
            double a = Math.PI * 2.0 * (k + r(sd, 1) * 0.5) / n;
            double e = (r(sd, 2) - 0.4) * 1.2;
            double d = (0.25 + 0.9 * ease(u)) * s;
            LesserArt.berry(sink, x + Math.cos(a) * Math.cos(e) * d, y + Math.sin(e) * d, z + Math.sin(a) * Math.cos(e) * d,
                0.09 * s * (1.0 - u * u), LesserArt.BERRY, 1.0);
        }
        for (int k = 0; k < 4; k++) {
            int sd = seed * 17 + k;
            double a = r(sd, 1) * 6.283;
            double d = (0.2 + 0.6 * ease(u)) * s;
            glint(sink, x + Math.cos(a) * d, y + (r(sd, 2) - 0.5) * 0.6 * s, z + Math.sin(a) * d, 0.18 * s * (1.0 - u), BERRY_LIGHT, 1.0 - u);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Fuku Fuku no Mi

    static void fukuCloth(FireMesh.Sink sink, double x, double y, double z, double age, double life, int seed) {
        double u = age / life;
        double fade = clamp((life - age) / 6.0);
        // three ribbons of cloth spiralling in round the body and drawn tight onto it
        for (int k = 0; k < 3; k++) {
            int rgb = CLOTH[(seed + k) & 3];
            double head = clamp(age / (life * 0.6) - k * 0.12);
            double tight = smooth((age - life * 0.55) / (life * 0.45));
            double r0 = 1.05 - 0.6 * tight;
            double r1 = 0.75 - 0.35 * tight;
            ribbon(sink, x, y, z, k * 2.094 + age * 0.35, r0, r1, 0.1, 1.95, head, 0.2, rgb, fade, age, seed + k);
        }
        // a few glints of new thread
        for (int k = 0; k < 4; k++) {
            int sd = seed * 29 + k;
            double flash = Math.pow(Math.max(0.0, Math.sin(age * 0.5 + r(sd, 1) * 6.283)), 6);
            double a = r(sd, 2) * 6.283;
            glint(sink, x + Math.cos(a) * 0.4, y + 0.4 + 1.3 * r(sd, 3), z + Math.sin(a) * 0.4, 0.16 * flash, 0xFFFFFF, fade * flash * (1.0 - u));
        }
    }

    /**
     * A ribbon of cloth wound round the up axis through ({@code x}, {@code z}) from {@code y0} to {@code y1} over the feet ({@code y}), its
     * radius {@code r0} to {@code r1}, 1.3 turns from {@code start}; drawn up to {@code head} (0 to 1) of its length, {@code width} wide,
     * twisting as it goes (lit by how it faces up and out), a dashed seam of white thread down its middle.
     */
    static void ribbon(FireMesh.Sink sink, double x, double y, double z, double start, double r0, double r1, double y0, double y1, double head,
                       double width, int rgb, double alpha, double time, int seed) {
        if (alpha < 0.004 || head <= 0.0) {
            return;
        }
        int n = Math.max(8, (int) (34 * head * Math.max(0.5, FireMesh.quality)));
        double turns = 1.3;
        double tail = Math.max(0.0, head - 0.75);
        double[] prev = new double[9];
        int[] pc = new int[2];
        for (int i = 0; i <= n; i++) {
            double t = tail + (head - tail) * i / n;
            double a = start + turns * Math.PI * 2.0 * t;
            double rr = r0 + (r1 - r0) * t;
            double cx = x + Math.cos(a) * rr;
            double cy = y + y0 + (y1 - y0) * t;
            double cz = z + Math.sin(a) * rr;
            // the band's width: mostly up the body, twisting round the tangent as it winds
            double twist = Math.sin(t * 9.0 + time * 0.3 + seed) * 0.9;
            double ox = Math.cos(a);
            double oz = Math.sin(a);
            double wx = ox * Math.sin(twist);
            double wy = Math.cos(twist);
            double wz = oz * Math.sin(twist);
            double k = (double) i / n;
            double h = width * 0.5 * (0.55 + 0.45 * Math.sin(Math.PI * k));
            double lit = 0.62 + 0.38 * Math.abs(Math.cos(twist));
            double end = Math.min(1.0, Math.min(k * 4.0, (1.0 - k) * 6.0 + 0.25));
            int c = FireMesh.argb(alpha * end, FireMesh.mix(0x000000, rgb, lit));
            int seam = FireMesh.argb(alpha * end * ((i / 2) % 2 == 0 ? 0.95 : 0.0), 0xFFFFFF);
            double ax = cx + wx * h;
            double ay = cy + wy * h;
            double az = cz + wz * h;
            double bx = cx - wx * h;
            double by = cy - wy * h;
            double bz = cz - wz * h;
            if (i > 0) {
                FireMesh.quad(sink, prev[0], prev[1], prev[2], pc[0], ax, ay, az, c, bx, by, bz, c, prev[3], prev[4], prev[5], pc[0]);
                // the seam just off the cloth's outer face
                double sx = ox * 0.012;
                double sz = oz * 0.012;
                double sw = 0.012;
                FireMesh.quad(sink, prev[6] + sx, prev[7] + sw, prev[8] + sz, pc[1], cx + sx, cy + sw, cz + sz, seam, cx + sx, cy - sw, cz + sz,
                    seam, prev[6] + sx, prev[7] - sw, prev[8] + sz, pc[1]);
            }
            prev[0] = ax;
            prev[1] = ay;
            prev[2] = az;
            prev[3] = bx;
            prev[4] = by;
            prev[5] = bz;
            prev[6] = cx;
            prev[7] = cy;
            prev[8] = cz;
            pc[0] = c;
            pc[1] = seam;
        }
    }

    static void fukuPoof(FireMesh.Sink sink, double x, double y, double z, double age, double life, int seed) {
        double u = age / life;
        int n = (int) Math.max(5, 8 * FireMesh.quality);
        for (int k = 0; k < n; k++) {
            int sd = seed * 7 + k;
            double a = Math.PI * 2.0 * (k + r(sd, 1) * 0.6) / n;
            double e = (r(sd, 2) - 0.35) * 1.3;
            double d = 0.2 + 0.75 * ease(age / 8.0);
            double rr = (0.32 + 0.14 * r(sd, 3)) * (0.6 + 0.6 * ease(age / 6.0));
            smoke(sink, x + Math.cos(a) * Math.cos(e) * d, y + Math.sin(e) * d * 0.8 + u * 0.4, z + Math.sin(a) * Math.cos(e) * d, rr,
                0.7 + 0.25 * r(sd, 4), false, 0.8 * Math.pow(1.0 - u, 1.2), age, sd);
        }
        // scraps of cloth tumbling out of it
        for (int k = 0; k < 6; k++) {
            int sd = seed * 11 + k;
            double a = r(sd, 1) * 6.283;
            double sp = 0.07 + 0.05 * r(sd, 2);
            double t = age;
            double px = x + Math.cos(a) * sp * t;
            double py = y + (0.12 + 0.06 * r(sd, 3)) * t - 0.012 * t * t;
            double pz = z + Math.sin(a) * sp * t;
            double spin = t * 0.4 + k;
            double sz = 0.11;
            int c = FireMesh.argb(1.0 - u, CLOTH[k & 3]);
            int c2 = FireMesh.argb(1.0 - u, FireMesh.mix(0x000000, CLOTH[k & 3], 0.7));
            double cx = Math.cos(spin) * sz;
            double cs = Math.sin(spin) * sz;
            FireMesh.quad(sink, px - cx, py - sz * 0.6, pz - cs, c, px + cs, py + sz * 0.3, pz - cx, c, px + cx, py + sz * 0.6, pz + cs, c2,
                px - cs, py - sz * 0.3, pz + cx, c2);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ the Magical Root

    /** The root's bark (its dark side and its light), and the light in its grooves. */
    static final int BARK = 0x5A2E22;
    static final int BARK_LIGHT = 0xB87A3E;
    static final int SAP = 0x46EC96;
    /** When the power is torn free (ticks), and where: how high over the feet and how far before the body (the eater's own eyes see it). */
    static final double TORN = 26.0;
    static final double TORN_HIGH = 2.05;
    static final double TORN_AHEAD = 1.75;

    /** How far the power is out of the chest (0 to 1): a slow pull, then all at once. */
    static double power(double age) {
        return smooth((age - 6.0) / (TORN - 8.0));
    }

    static void uproot(FireMesh.Sink sink, double x, double y, double z, double wx, double wz, int rgb, double age, double life, int seed) {
        double pull = power(age);
        double high = 1.15 + (TORN_HIGH - 1.15) * pull;
        double wl = Math.sqrt(wx * wx + wz * wz);
        double fx = wl < 1.0E-6 ? 0.0 : wx / wl;
        double fz = wl < 1.0E-6 ? 1.0 : wz / wl;
        // the power now, less the feet
        double ox = fx * TORN_AHEAD * pull;
        double oz = fz * TORN_AHEAD * pull;
        double after = age - TORN;
        int roots = 4;
        // the roots: up round the legs and the body, then out from it, closing in on the power they hold; let go, they whip back and wither
        double grown = ease(age / 15.0);
        double wither = after <= 0.0 ? 0.0 : clamp(after / 13.0);
        if (wither < 1.0) {
            int n = (int) Math.max(12, 26 * Math.min(1.0, FireMesh.quality + 0.2));
            for (int k = 0; k < roots; k++) {
                double start = Math.PI * 2.0 * k / roots + r(seed, k) * 0.6;
                double px = 0.0;
                double py = 0.0;
                double pz = 0.0;
                double pr = 0.0;
                int pc = 0;
                double top = 1.75 * grown;
                for (int i = 0; i <= n; i++) {
                    double t = (double) i / n;
                    double h = top * t;
                    double a = start + h * 2.1 + Math.sin(age * 0.16 + k) * 0.10;
                    // clear of the legs and the body
                    double wide = 0.52 + 0.05 * Math.sin(h * 5.0 + k) + 0.35 * ease(wither) * t;
                    double cx = Math.cos(a) * wide;
                    double cy = h + 0.02 - 0.35 * ease(wither) * t;
                    double cz = Math.sin(a) * wide;
                    // from the shoulders on out to the power, each to its own side of it, the tips curled round it
                    double reach = smooth((t - 0.52) / 0.44) * grown * (1.0 - ease(after / 5.0));
                    double grip = age * 0.10 + k * Math.PI * 2.0 / roots + (t - 0.8) * 5.0;
                    double hold = 0.17 + 0.25 * (1.0 - t);
                    double gx = ox - fz * Math.cos(grip) * hold;
                    double gy = high + Math.sin(grip) * hold;
                    double gz = oz + fx * Math.cos(grip) * hold;
                    double back = 0.9 * (1.0 - t);
                    cx = x + cx + (gx - fx * back - cx) * reach;
                    cy = y + cy + (gy - cy) * reach;
                    cz = z + cz + (gz - fz * back - cz) * reach;
                    double thick = (0.062 * (1.0 - 0.72 * t) + 0.008) * (1.0 - 0.75 * wither) * (1.0 + 0.16 * Math.sin(h * 17.0 + k * 2.0));
                    // bark, lit as it turns, the sap's light running up it
                    double lit = 0.5 + 0.5 * Math.sin(a * 2.0 + 0.8);
                    double run = Math.pow(Math.max(0.0, Math.sin((t * 1.6 - age * 0.07 + k * 0.25) * Math.PI * 2.0)), 2.0);
                    int c = FireMesh.mix(FireMesh.mix(BARK, BARK_LIGHT, 0.15 + 0.75 * lit), FireMesh.mix(SAP, 0xFFFFFF, 0.35 * run), 0.9 * run);
                    c = FireMesh.argb(1.0 - wither, c);
                    if (i > 0) {
                        FireMesh.tube(sink, px, py, pz, cx, cy, cz, pr, thick, pc, c, BARK, 0.18, 1.0 - wither, 0.0, 0.0, seed + i);
                    }
                    pc = c;
                    px = cx;
                    py = cy;
                    pz = cz;
                    pr = thick;
                }
            }
        }
        // the ground they broke out of: a low ring of their light
        if (age < 16.0) {
            FireMesh.ring(sink, x, y + 0.05, z, 0, 1, 0, 0.35 + 0.95 * ease(age / 16.0), 0.35, 0.08, SAP, 0.6 * (1.0 - age / 16.0));
        }
        int pale = FireMesh.mix(rgb, 0xFFFFFF, 0.45);
        if (after <= 0.0) {
            // the power drawn out: small and dim in the chest, whole and trembling overhead
            double out = smooth((age - 4.0) / 14.0);
            double strain = 1.0 + 0.07 * Math.sin(age * 2.3) * out;
            double size = (0.10 + 0.17 * out) * strain;
            FireMesh.shell(sink, x + ox, y + high, z + oz, size * 2.3, rgb, 0.42 * out, 0.0);
            orb(sink, x + ox, y + high, z + oz, size, rgb, out, age);
            // threads of it still holding on to the chest, thinner the farther it is drawn
            double thread = clamp(pull * 3.0) * clamp((TORN - age) / 5.0);
            for (int k = 0; k < 3 && thread > 0.02; k++) {
                double bow = 0.10 * Math.sin(age * 0.7 + k * 2.1);
                double a = k * 2.094 + age * 0.12;
                double mx = x + ox * 0.5 - fz * Math.cos(a) * bow;
                double my = y + 1.2 + (high - 1.2) * 0.5 + Math.sin(a) * bow;
                double mz = z + oz * 0.5 + fx * Math.cos(a) * bow;
                int c = FireMesh.argb(1.0, pale);
                FireMesh.tube(sink, x, y + 1.2, z, mx, my, mz, 0.035, 0.018, c, c, rgb, 0.5, 0.8 * thread, 0.0, 0.0, seed + k);
                FireMesh.tube(sink, mx, my, mz, x + ox, y + high, z + oz, 0.018, 0.045, c, c, rgb, 0.5, 0.8 * thread, 0.0, 0.0, seed + k + 9);
            }
            // light gathering in from the body
            for (int k = 0; k < 9; k++) {
                int sd = seed * 19 + k;
                double cycle = (age * 0.075 + r(sd, 1)) % 1.0;
                double a = r(sd, 2) * 6.283 + age * 0.05;
                double d = 0.75 * (1.0 - cycle);
                double from = 0.3 + 1.5 * r(sd, 3);
                double dy = y + from + (high - from) * cycle;
                FireMesh.streak(sink, x + ox * cycle + Math.cos(a) * d, dy, z + oz * cycle + Math.sin(a) * d, ox - Math.cos(a) * 0.5, high - from,
                    oz - Math.sin(a) * 0.5, 0.30, 0.018,
                    pale, out * Math.sin(cycle * Math.PI));
            }
            return;
        }
        // torn free: a flash and a ring of its light, sparks off it, and the power itself away into the sky, faster and faster
        double u = clamp(after / (life - TORN));
        double cx = x + ox;
        double cy = y + TORN_HIGH;
        double cz = z + oz;
        if (after < 6.0) {
            FireMesh.shell(sink, cx, cy, cz, 0.35 + 0.75 * ease(after / 6.0), pale, 0.9 * (1.0 - after / 6.0), 0.0);
        }
        FireMesh.ring(sink, cx, cy, cz, 0, 1, 0, 0.25 + 1.5 * ease(after / 11.0), 0.20, 0.10, pale, 0.8 * Math.pow(clamp(1.0 - after / 11.0), 1.3));
        double gone = clamp((after - 12.0) / 10.0);
        double side = Math.atan2(fz, fx) + (r(seed, 40) - 0.5) * 0.7;
        double[] last = null;
        for (int k = 0; k <= 7; k++) {
            double[] at = away(after - k * 0.9, side);
            if (last != null) {
                double near = 1.0 - (k - 1) / 7.0;
                double far = 1.0 - k / 7.0;
                FireMesh.tube(sink, cx + last[0], cy + last[1], cz + last[2], cx + at[0], cy + at[1], cz + at[2], 0.19 * near, 0.19 * far,
                    FireMesh.argb(1.0, FireMesh.mix(rgb, 0xFFFFFF, 0.5 * near)), FireMesh.argb(1.0, FireMesh.mix(rgb, 0xFFFFFF, 0.5 * far)), rgb, 0.4,
                    0.75 * near * near * (1.0 - gone), 0.0, 0.0, seed + k);
            }
            last = at;
        }
        double[] head = away(after, side);
        double size = 0.27 * (1.0 - 0.35 * u);
        FireMesh.shell(sink, cx + head[0], cy + head[1], cz + head[2], size * 2.3, rgb, 0.45 * (1.0 - gone), 0.0);
        orb(sink, cx + head[0], cy + head[1], cz + head[2], size, rgb, 1.0 - gone, age);
        for (int k = 0; k < 16; k++) {
            int sd = seed * 23 + k;
            double a = Math.PI * 2.0 * (k + r(sd, 1) * 0.8) / 16.0;
            double e = -0.2 + 1.1 * r(sd, 2);
            double sp = 0.13 + 0.10 * r(sd, 3);
            double w = clamp(after / 15.0);
            double way = sp * after * (1.0 - 0.4 * w);
            FireMesh.streak(sink, cx + Math.cos(a) * Math.cos(e) * way, cy + Math.sin(e) * way - 0.0035 * after * after, cz + Math.sin(a) * Math.cos(e) * way,
                Math.cos(a) * Math.cos(e) * sp, Math.sin(e) * sp - 0.007 * after, Math.sin(a) * Math.cos(e) * sp, 0.42 * (1.0 - 0.6 * w), 0.022,
                k % 3 == 0 ? SAP : rgb, 1.0 - w);
        }
        for (int k = 0; k < 10; k++) {
            int sd = seed * 31 + k;
            double a = r(sd, 1) * 6.283;
            double d = 0.3 + 0.6 * r(sd, 2);
            double twinkle = 0.5 + 0.5 * Math.sin(after * 0.9 + k * 1.7);
            glint(sink, x + Math.cos(a) * d, y + 0.3 + 2.2 * r(sd, 3) + 0.03 * after, z + Math.sin(a) * d, 0.15 * (1.0 - u), k % 2 == 0 ? SAP : pale,
                (1.0 - u) * twinkle);
        }
    }

    /** The power itself at a point: a white-hot heart in a skin of its colour, a thin bright turning ring round it. */
    static void orb(FireMesh.Sink sink, double x, double y, double z, double size, int rgb, double alpha, double age) {
        FireMesh.shell(sink, x, y, z, size, rgb, 0.30 * alpha, 0.85 * alpha);
        FireMesh.shell(sink, x, y, z, size * 0.78, 0xFFFFFF, 0.95 * alpha, 0.15 * alpha);
        double tilt = 0.5 + 0.2 * Math.sin(age * 0.11);
        double a = age * 0.23;
        FireMesh.ring(sink, x, y, z, Math.cos(a) * Math.sin(tilt), Math.cos(tilt), Math.sin(a) * Math.sin(tilt), size * 1.45, size * 0.22, 0.0,
            FireMesh.mix(rgb, 0xFFFFFF, 0.55), 0.8 * alpha);
    }

    /** Where the power is {@code t} ticks after it was torn free, from where it was: a breath still, then away along {@code side} and up. */
    static double[] away(double t, double side) {
        double f = Math.max(0.0, t - 2.0);
        double up = 0.019 * f * f;
        double out = 0.026 * f * f;
        double curl = 0.22 * Math.sin(f * 0.45) * clamp(f / 6.0);
        return new double[] {Math.cos(side) * out - Math.sin(side) * curl, up, Math.sin(side) * out + Math.cos(side) * curl};
    }
}
