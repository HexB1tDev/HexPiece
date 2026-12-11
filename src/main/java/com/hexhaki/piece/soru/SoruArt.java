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
package com.hexhaki.piece.soru;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * 5.2.8 (the owner: "I'm going to put tons of emphasis on the designs. I want this for it to be the most beautiful one out of all of them
 * and more animated than all the rest"): Big Mom's homies drawn from the owner's own models (soru/HomieModel) and brought to life here, in
 * the anime's flat cel look: each part lit in two or three flat bands (the suns never darkened, the fire unshaded), and moving by what it
 * is. Prometheus's disc ripples and his rays turn and pulse round him; enraged, his fireball boils, every tongue of his corona licks and
 * sways on its own, his fire brows flare and embers are cast off and drift away. Zeus's cloud wobbles like a soft pillow and his cap rides
 * it; enraged, the thundercloud heaves and shudders and his lightning crackles on and off round him, deep purple (the owner: no blue, yellow,
 * pink or white). The faces blink and look about; the grins are the owner's own and stay so. The soul pulled out of a body (Soul Pocus) is
 * here too: Big Mom's elastic, cloudy, pinkish-white soul stretched between the body and the hand. Pure: quads with a colour per corner
 * into a {@link FireMesh.Sink} (eye-centred, as every fruit's effects), the game draws them (client/soru/SoruFx), tools/preview renders
 * them off-game, the tests check them.
 */
public final class SoruArt {
    private SoruArt() {
    }

    /** Where and how a homie is this frame (filled by its caller). */
    public static final class Pose {
        /** Its middle, eye-centred (blocks). */
        public double x;
        public double y;
        public double z;
        /** Which way its face looks (Minecraft's yaw and pitch, degrees) and its roll (degrees, its tilt). */
        public double yaw;
        public double pitch;
        public double roll;
        /** Blocks per unit of the owner's model. */
        public double scale = 0.2;
        /** Its own clock (ticks): every motion runs on it. */
        public double age;
        /** Where its eyes look, -1 to 1 (its own right and up). */
        public double gazeX;
        public double gazeY;
        /** How violent it is, 0 to 1 (the enraged forms': the boil, the shudder, the crackle). */
        public double fury;
        /** The world's light where it is, 0 to 1 (the shaded parts: Zeus at night is a grey cloud). */
        public double light = 1.0;
        /** Napoleon's dye (RGB; -1 the owner's pink). */
        public int dye = -1;
        /** 5.3.2: how far Napoleon's blade is out of his crown (0 in, 1 out, a little past while it snaps out: NapoleonRules.shoot), and
         * how far the Armament coat has run up it (0 none, 1 all: sword/BladeCoat, from the crown to the point). */
        public double blade = 1.0;
        public double coat;
        /** Its pop when it changes form (0 none, 1 just changed): it swells and settles. */
        public double pop;
        /** Its acting ({@link #idle}, {@link #act}): squashed (-) or stretched (+), the fire flaring (Prometheus), the cloud jiggling
         * (Zeus). The faces only blink (the owner: "revert the smile and just make them blink"): the grins stay the owner's own. */
        public double squash;
        public double flare;
        public double jiggle;
        /** How visible, 0 to 1 (the arcs and embers fade with it). */
        public double alpha = 1.0;
        public int seed;
        /** 5.3.3: Napoleon worn: the height of his crown's lining in his units (NapoleonRules.liningY; NaN, none), half its width and
         * where its sides end; his crown fitted round the head then too (NapoleonRules.conform), all of it {@link #fit} of the way (1
         * on the head, easing to 0 as he is lifted off it). */
        public double lining = Double.NaN;
        public double liningHalf;
        public double liningFoot;
        public double fit = 1.0;
    }

    private static final double[] FIT = new double[3];

    /** The light (world direction, toward it): high, from the front left as a stage light. */
    static final double LX = -0.38;
    static final double LY = 0.82;
    static final double LZ = 0.43;
    /** The cel bands: lit, half, shadow. */
    static final double LIT = 1.0;
    static final double HALF = 0.83;
    static final double SHADE = 0.64;

    /** Zeus's lightning, deep saturated purple: its body and its hot core (never white, never pink). */
    public static final int STORM = 0x6A12D8;
    public static final int STORM_CORE = 0x9B3BFF;
    /** 5.3.2: the Armament coat on Napoleon's steel: the katanas' very dark purple (client/sword/KatanaRenderer COAT_R/G/B). */
    static final int COAT_R = 62;
    static final int COAT_G = 34;
    static final int COAT_B = 88;
    /** The soul: pale pink-white, glowing (Big Mom's, the owner's reference). */
    public static final int[] SOUL = {0xB98AC4, 0xCE9FD3, 0xDDB3DF, 0xE9C6E8, 0xF2D7EF, 0xF8E5F4, 0xFCF0F9, 0xFFF8FD};

    private static final float[] PX = new float[3 * 20000];
    private static final int[] PC = new int[20000];
    private static final double[] XYZ = new double[12];
    private static final int[] ARGB = new int[4];
    private static final double[] M = new double[9];

    /** The rotation of a face looking along {@code yaw}, {@code pitch} (Minecraft's), tilted by {@code roll} (degrees): model to world. */
    public static void rotation(double yaw, double pitch, double roll, double[] m) {
        double y = Math.toRadians(yaw);
        double p = Math.toRadians(pitch);
        double r = Math.toRadians(roll);
        double cy = Math.cos(y);
        double sy = Math.sin(y);
        double cp = Math.cos(p);
        double sp = Math.sin(p);
        double cr = Math.cos(r);
        double sr = Math.sin(r);
        // the model's +x (its own left), +y and +z (its face) under roll, then pitch (the face down for pitch > 0), then yaw
        double[] ax = {cr, sr, 0};
        double[] ay = {-sr, cr, 0};
        double[] az = {0, 0, 1};
        double[][] axes = {ax, ay, az};
        for (int k = 0; k < 3; k++) {
            double[] a = axes[k];
            // pitch about x: y' = y cos p - z sin p... the face (z) dips down (-y) for positive pitch
            double ty = a[1] * cp - a[2] * sp;
            double tz = a[1] * sp + a[2] * cp;
            a[1] = ty;
            a[2] = tz;
            // yaw: x to (cos y, 0, sin y), z to (-sin y, 0, cos y)
            double wx = a[0] * cy - a[2] * sy;
            double wz = a[0] * sy + a[2] * cy;
            a[0] = wx;
            a[2] = wz;
            m[k] = a[0];
            m[3 + k] = a[1];
            m[6 + k] = a[2];
        }
    }

    /** A smooth wobble, -1 to 1, of a point and a time. */
    static double wobble(double x, double y, double z, double t, int seed) {
        return FireMesh.noise(x * 1.3 + t * 0.9, y * 1.3 - t * 0.6, z * 1.3 + t * 0.4, seed);
    }

    /** How shut the eyes are now, 0 open to 1 shut: a blink every three to five seconds, now and then twice. */
    public static double blink(double age, int seed) {
        double period = 70.0 + 30.0 * FireMesh.rand(seed, 3);
        double t = (age + seed * 13.0) % period;
        double one = t < 5.0 ? Math.sin(Math.PI * t / 5.0) : 0.0;
        int cycle = (int) Math.floor((age + seed * 13.0) / period);
        if (FireMesh.rand(seed, cycle) > 0.7 && t >= 7.0 && t < 12.0) {
            one = Math.sin(Math.PI * (t - 7.0) / 5.0);
        }
        return one;
    }

    /** Where idle eyes look now (into {@code out}: x, y, -1 to 1): resting a while, then darting somewhere else. */
    public static void idleGaze(double age, int seed, double[] out) {
        double hold = 45.0;
        int cycle = (int) Math.floor((age + seed * 31.0) / hold);
        double t = ((age + seed * 31.0) % hold) / 4.0;
        double s = Math.min(1.0, t);
        s = s * s * (3 - 2 * s);
        double px = FireMesh.rand(seed + 7, cycle - 1) * 2 - 1;
        double py = (FireMesh.rand(seed + 9, cycle - 1) * 2 - 1) * 0.6;
        double nx = FireMesh.rand(seed + 7, cycle) * 2 - 1;
        double ny = (FireMesh.rand(seed + 9, cycle) * 2 - 1) * 0.6;
        out[0] = px + (nx - px) * s;
        out[1] = py + (ny - py) * s;
    }

    /**
     * The homie {@code form} as {@code pose} has it. Draws every part (triangles as quads, their last corner twice), each moved and lit by
     * what it is.
     */
    public static void homie(FireMesh.Sink sink, HomieModel.Form form, Pose pose) {
        if (form == null || pose.alpha <= 0.01) {
            return;
        }
        rotation(pose.yaw, pose.pitch, pose.roll, M);
        double t = pose.age;
        int seed = pose.seed;
        boolean prometheus = form.name.startsWith("prometheus");
        boolean enraged = form.name.endsWith("enraged");
        double fury = enraged ? Math.max(0.35, pose.fury) : pose.fury;
        // the switch's pop: a quick swell and settle; and every form breathes
        double pop = pose.pop > 0.0 ? 0.22 * Math.sin(Math.PI * Math.min(1.0, 1.0 - pose.pop)) * pose.pop * 2.0 : 0.0;
        double breathe = 1.0 + 0.025 * Math.sin(t * 0.11 + seed) + 0.06 * fury * Math.sin(t * 0.9 + seed);
        double s = pose.scale * (breathe + pop);
        double blinked = blink(t, seed);
        // the cloud's wobble where the cap sits (it rides it)
        HomieModel.Part cap = null;
        for (HomieModel.Part p : form.parts) {
            if (p.motion == HomieModel.CAP) {
                cap = p;
                break;
            }
        }
        double amp = prometheus ? (enraged ? 0.07 : 0.018) : (enraged ? 0.14 : 0.06);
        double speed = prometheus ? (enraged ? 0.16 : 0.035) : (enraged ? 0.1 : 0.03);
        double jig = clamp01(pose.jiggle) * (prometheus ? 0.05 : 0.13);
        double capLift = cap == null ? 0.0 : amp * wobble(cap.cx * 0.6, cap.cy * 0.6 - 1.0, cap.cz * 0.6, t * speed, seed)
            + jig * wobble(cap.cx * 1.1, cap.cy * 1.1, cap.cz * 1.1, t * 0.35, seed + 7);
        double capTilt = cap == null ? 0.0 : 0.05 * Math.sin(t * 0.07 + seed) + (enraged ? 0.06 * Math.sin(t * 0.6) : 0.0);
        double jx = enraged && !prometheus ? 0.03 * (FireMesh.rand(seed, (int) (t * 1.5)) - 0.5) : 0.0;
        double jy = enraged && !prometheus ? 0.03 * (FireMesh.rand(seed + 1, (int) (t * 1.5)) - 0.5) : 0.0;
        double ex = 0.075 * Math.max(-1, Math.min(1, pose.gazeX));
        double ey = 0.055 * Math.max(-1, Math.min(1, pose.gazeY));
        double flare = clamp01(pose.flare);
        // squash and stretch (the whole body: taller and thinner, or shorter and wider, its volume kept)
        double q = Math.max(-0.35, Math.min(0.35, pose.squash));
        double qy = 1.0 + q;
        double qxz = 1.0 - 0.5 * q;
        for (HomieModel.Part p : form.parts) {
            int n = p.vertices();
            if (n > PC.length) {
                continue;
            }
            int motion = p.motion;
            // an arc of lightning is there or not, by turns (more often the angrier he is)
            if (motion == HomieModel.ARC) {
                int slot = (int) Math.floor(t / 2.0);
                if (FireMesh.rand(seed * 31 + p.index, slot) > 0.35 + 0.45 * fury) {
                    continue;
                }
            }
            // an ember: cast off, drifting out and shrinking, then cast off again
            double emberOut = 0.0;
            double emberScale = 1.0;
            if (motion == HomieModel.EMBER) {
                double life = 26.0 + 10.0 * FireMesh.rand(seed, p.index);
                double u = ((t * (1.0 + 0.8 * flare) + p.index * 7.3) % life) / life;
                emberOut = (0.9 + 0.5 * flare) * u;
                emberScale = Math.sin(Math.PI * Math.min(1.0, u * 1.2));
                if (emberScale < 0.05) {
                    continue;
                }
            }
            // 5.3.2: Napoleon's blade out of his crown as far as it is (a switchblade's: from its foot, thin until it is out)
            double bladeOut = 1.0;
            if (motion == HomieModel.BLADE) {
                bladeOut = pose.blade;
                if (bladeOut < 0.02) {
                    continue;
                }
            }
            double pr = Math.sqrt(p.cx * p.cx + p.cy * p.cy + p.cz * p.cz);
            double dux = pr > 1e-6 ? p.cx / pr : 0;
            double duy = pr > 1e-6 ? p.cy / pr : 1;
            double duz = pr > 1e-6 ? p.cz / pr : 0;
            // a flame's base and tip (how far out each vertex is, for its lick)
            double rMin = Double.MAX_VALUE;
            double rMax = 0.0;
            if (motion == HomieModel.FLAME || motion == HomieModel.BROW && prometheus && enraged) {
                for (int v = 0; v < n; v++) {
                    double r = Math.sqrt(sq(p.pos[v * 3]) + sq(p.pos[v * 3 + 1]) + sq(p.pos[v * 3 + 2]));
                    rMin = Math.min(rMin, r);
                    rMax = Math.max(rMax, r);
                }
            }
            double phase = p.index * 1.618;
            double lick = 1.0 + (0.18 + 0.22 * fury + 0.3 * flare) * Math.sin(t * (0.35 + 0.4 * fury + 0.4 * flare) + phase)
                + (0.08 + 0.1 * flare) * Math.sin(t * 1.1 + phase * 2.3);
            double sway = (0.12 + 0.1 * fury + 0.1 * flare) * Math.sin(t * 0.27 + phase * 1.7);
            double rayTurn = Math.toRadians(t * 0.55);
            double rayPulse = 1.0 + 0.1 * Math.sin(t * 0.14 + p.index) + flare * (0.16 + 0.12 * Math.sin(t * 0.9 + p.index * 2.1));
            double eyeSquash = 1.0 - 0.92 * blinked;
            for (int v = 0; v < n; v++) {
                double x = p.pos[v * 3];
                double y = p.pos[v * 3 + 1];
                double z = p.pos[v * 3 + 2];
                double nx = p.nrm[v * 3];
                double ny = p.nrm[v * 3 + 1];
                double nz = p.nrm[v * 3 + 2];
                switch (motion) {
                    case HomieModel.SURFACE -> {
                        double w = amp * wobble(x * 0.6, y * 0.6, z * 0.6, t * speed, seed)
                            + jig * wobble(x * 1.1, y * 1.1, z * 1.1, t * 0.35, seed + 7);
                        x += nx * w + jx;
                        y += ny * w + jy;
                        z += nz * w;
                    }
                    case HomieModel.FLAME -> {
                        double r = Math.sqrt(x * x + y * y + z * z);
                        double k = rMax > rMin ? (r - rMin) / (rMax - rMin) : 0.0;
                        double out = (lick - 1.0) * k * (rMax - rMin) * 1.6;
                        double ux = r > 1e-6 ? x / r : 0;
                        double uy = r > 1e-6 ? y / r : 0;
                        double uz = r > 1e-6 ? z / r : 0;
                        // sideways: round the face's axis (the corona's own turn)
                        double sx = -uy;
                        double sy = ux;
                        x += ux * out + sx * sway * k * k;
                        y += uy * out + sy * sway * k * k;
                        z += uz * out;
                    }
                    case HomieModel.RAY -> {
                        double c = Math.cos(rayTurn);
                        double sn = Math.sin(rayTurn);
                        double rx = x * c - y * sn;
                        double ry = x * sn + y * c;
                        x = rx * rayPulse;
                        y = ry * rayPulse;
                        double nrx = nx * c - ny * sn;
                        ny = nx * sn + ny * c;
                        nx = nrx;
                    }
                    case HomieModel.EYE -> y = p.cy + (y - p.cy) * eyeSquash;
                    case HomieModel.PUPIL -> {
                        y = p.cy + (y - p.cy) * eyeSquash + ey * (1.0 - blinked);
                        x += -ex * (1.0 - blinked);
                        z += 0.01;
                    }
                    case HomieModel.EMBER -> {
                        x = p.cx + (x - p.cx) * emberScale + dux * emberOut;
                        y = p.cy + (y - p.cy) * emberScale + duy * emberOut + 0.25 * emberOut;
                        z = p.cz + (z - p.cz) * emberScale + duz * emberOut;
                    }
                    case HomieModel.ARC -> {
                        double j = 0.06 * (FireMesh.rand(seed + v, (int) (t * 2)) - 0.5);
                        x += j;
                        y -= j;
                    }
                    case HomieModel.BROW -> {
                        // Prometheus's fire brows lick as his flames do (the calm brows hold still)
                        if (prometheus && enraged) {
                            double r = Math.sqrt(x * x + y * y + z * z);
                            double k = rMax > rMin ? (r - rMin) / (rMax - rMin) : 0.0;
                            y += k * 0.12 * (lick - 1.0) * 3.0;
                        }
                    }
                    case HomieModel.CAP -> {
                        y += capLift + jy;
                        x += jx + capTilt * (y - cap.cy) * 0.5;
                    }
                    case HomieModel.BLADE -> {
                        if (bladeOut != 1.0) {
                            double thin = 0.55 + 0.45 * Math.min(1.0, bladeOut);
                            y = NapoleonRules.BLADE_FOOT + (y - NapoleonRules.BLADE_FOOT) * bladeOut;
                            x *= thin;
                            z *= thin;
                        }
                    }
                    default -> {
                    }
                }
                if (!Double.isNaN(pose.lining)) {
                    // 5.3.3: worn, his crown fitted round the head (the owner: "around the head and not on top of it")
                    FIT[0] = x;
                    FIT[1] = y;
                    FIT[2] = z;
                    NapoleonRules.conform(FIT);
                    x += (FIT[0] - x) * pose.fit;
                    y += (FIT[1] - y) * pose.fit;
                    z += (FIT[2] - z) * pose.fit;
                }
                x *= qxz;
                y *= qy;
                z *= qxz;
                // to the world: scaled, turned, placed
                double wx = M[0] * x + M[1] * y + M[2] * z;
                double wy = M[3] * x + M[4] * y + M[5] * z;
                double wz = M[6] * x + M[7] * y + M[8] * z;
                PX[v * 3] = (float) (pose.x + wx * s);
                PX[v * 3 + 1] = (float) (pose.y + wy * s);
                PX[v * 3 + 2] = (float) (pose.z + wz * s);
                PC[v] = shade(p, v, nx, ny, nz, pose);
            }
            int alpha = (int) Math.round(255.0 * Math.max(0.0, Math.min(1.0, pose.alpha)));
            for (int i = 0; i < p.tri.length; i += 3) {
                int a = p.tri[i];
                int b = p.tri[i + 1];
                int c = p.tri[i + 2];
                put(0, a);
                put(1, b);
                put(2, c);
                put(3, c);
                for (int k = 0; k < 4; k++) {
                    ARGB[k] = alpha << 24 | ARGB[k] & 0xFFFFFF;
                }
                sink.quad(XYZ, ARGB);
            }
        }
        if (!Double.isNaN(pose.lining)) {
            lining(sink, form, pose, s);
        }
    }

    /** The part and vertex of a form's crown nearest its middle over the head (its lining's cloth), found once per form. */
    private static HomieModel.Form liningForm;
    private static HomieModel.Part liningPart;
    private static int liningVertex = -1;

    /**
     * 5.3.3 (the owner: the hat "around the head and not on top of it"): Napoleon worn, his crown is open round its dome, and the top of
     * the head showed in it from above. A square of his crown's own cloth (dyed and lit as it is, facing up) just over the head's top
     * covers it: it shows only where the bare head showed.
     */
    static void lining(FireMesh.Sink sink, HomieModel.Form form, Pose pose, double s) {
        if (liningForm != form) {
            liningForm = form;
            liningPart = null;
            liningVertex = -1;
            // the darkest of his cloth over the head: the velvet of his crown's inside, as it is seen there
            double best = Double.MAX_VALUE;
            for (HomieModel.Part p : form.parts) {
                if (p.motion != HomieModel.DYE) {
                    continue;
                }
                for (int v = 0; v < p.vertices(); v++) {
                    double x = p.pos[v * 3];
                    double z = p.pos[v * 3 + 2];
                    int c = p.col[v];
                    double lum = (c >> 16 & 255) * 0.3 + (c >> 8 & 255) * 0.59 + (c & 255) * 0.11;
                    if (Math.abs(x) < pose.liningHalf && Math.abs(z) < pose.liningHalf && lum < best) {
                        best = lum;
                        liningPart = p;
                        liningVertex = v;
                    }
                }
            }
        }
        if (liningPart == null) {
            return;
        }
        int v = liningVertex;
        int rgb = shade(liningPart, v, liningPart.nrm[v * 3], liningPart.nrm[v * 3 + 1], liningPart.nrm[v * 3 + 2], pose);
        int alpha = (int) Math.round(255.0 * Math.max(0.0, Math.min(1.0, pose.alpha)));
        // lifted off the head (fit under 1), the cap draws up into his crown and closes
        double w = Math.max(0.0, Math.min(1.0, pose.fit));
        if (w < 0.02) {
            return;
        }
        double h = pose.liningHalf * w;
        double y = pose.lining;
        double f = y + (Math.min(y, pose.liningFoot) - y) * w;
        // the cap: its top over the head, its four sides down round it (each both ways round)
        liningQuad(sink, pose, s, alpha << 24 | rgb, -h, y, -h, -h, y, h, h, y, h, h, y, -h);
        int side = alpha << 24 | scale(rgb, 0.85);
        liningQuad(sink, pose, s, side, -h, y, h, h, y, h, h, f, h, -h, f, h);
        liningQuad(sink, pose, s, side, h, y, -h, -h, y, -h, -h, f, -h, h, f, -h);
        liningQuad(sink, pose, s, side, h, y, h, h, y, -h, h, f, -h, h, f, h);
        liningQuad(sink, pose, s, side, -h, y, -h, -h, y, h, -h, f, h, -h, f, -h);
    }

    private static final double[] CORNERS = new double[12];

    /** One face of the lining (his units: four corners), both ways round, through the pose. */
    private static void liningQuad(FireMesh.Sink sink, Pose pose, double s, int argb, double... c) {
        System.arraycopy(c, 0, CORNERS, 0, 12);
        for (int way = 0; way < 2; way++) {
            for (int k = 0; k < 4; k++) {
                int i = (way == 0 ? k : 3 - k) * 3;
                double x = CORNERS[i];
                double y = CORNERS[i + 1];
                double z = CORNERS[i + 2];
                XYZ[k * 3] = pose.x + (M[0] * x + M[1] * y + M[2] * z) * s;
                XYZ[k * 3 + 1] = pose.y + (M[3] * x + M[4] * y + M[5] * z) * s;
                XYZ[k * 3 + 2] = pose.z + (M[6] * x + M[7] * y + M[8] * z) * s;
                ARGB[k] = argb;
            }
            sink.quad(XYZ, ARGB);
        }
    }

    private static void put(int corner, int v) {
        XYZ[corner * 3] = PX[v * 3];
        XYZ[corner * 3 + 1] = PX[v * 3 + 1];
        XYZ[corner * 3 + 2] = PX[v * 3 + 2];
        ARGB[corner] = PC[v];
    }

    static double sq(double v) {
        return v * v;
    }

    static double clamp01(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    /** A vertex's colour: its own, dyed, recoloured (the lightning) and lit in the cel bands by what its part is. */
    static int shade(HomieModel.Part p, int v, double nx, double ny, double nz, Pose pose) {
        int rgb = p.col[v];
        if (p.motion == HomieModel.ARC) {
            // the owner's lavender arcs and pearl cores, deep purple (the owner: "no blue, yellow, pink or white")
            int lum = ((rgb >> 16 & 255) + (rgb >> 8 & 255) + (rgb & 255)) / 3;
            return lum > 200 ? STORM_CORE : STORM;
        }
        if (p.motion == HomieModel.DYE && pose.dye >= 0) {
            // the dye's colour, as light or dark as the owner's pink was there (the wool and its darker velvet backing)
            double lum = ((rgb >> 16 & 255) * 0.3 + (rgb >> 8 & 255) * 0.59 + (rgb & 255) * 0.11) / 255.0;
            double k = Math.min(1.3, lum / 0.42);
            rgb = scale(pose.dye, k);
        }
        if (p.motion == HomieModel.BLADE && pose.coat > 0.0) {
            // 5.3.2 (the owner: "blade gets also coated with haki"): the steel multiplied toward the katanas' very dark purple
            // (client/sword/KatanaRenderer's coat), the black running up from his crown to the point as every blade's does
            float along = (float) ((p.pos[v * 3 + 1] - NapoleonRules.BLADE_FOOT) / (NapoleonRules.BLADE_POINT - NapoleonRules.BLADE_FOOT));
            double b = com.hexhaki.piece.sword.BladeCoat.at(along, v, (float) pose.coat);
            rgb = (int) Math.round((rgb >> 16 & 255) * (1.0 - (1.0 - COAT_R / 255.0) * b)) << 16
                | (int) Math.round((rgb >> 8 & 255) * (1.0 - (1.0 - COAT_G / 255.0) * b)) << 8
                | (int) Math.round((rgb & 255) * (1.0 - (1.0 - COAT_B / 255.0) * b));
        }
        if (p.light == HomieModel.FLAT) {
            return rgb;
        }
        double wx = M[0] * nx + M[1] * ny + M[2] * nz;
        double wy = M[3] * nx + M[4] * ny + M[5] * nz;
        double wz = M[6] * nx + M[7] * ny + M[8] * nz;
        double d = wx * LX + wy * LY + wz * LZ;
        double band = d > 0.28 ? LIT : d > -0.22 ? HALF : SHADE;
        if (p.light == HomieModel.BRIGHT) {
            band = Math.max(band, 0.88);
        } else {
            band *= 0.3 + 0.7 * Math.max(0.0, Math.min(1.0, pose.light));
        }
        return scale(rgb, band);
    }

    static int scale(int rgb, double k) {
        int r = (int) Math.min(255, Math.round((rgb >> 16 & 255) * k));
        int g = (int) Math.min(255, Math.round((rgb >> 8 & 255) * k));
        int b = (int) Math.min(255, Math.round((rgb & 255) * k));
        return r << 16 | g << 8 | b;
    }

    /**
     * Where {@code form}'s mouth is as {@code pose} has it (eye-centred, into {@code out}: x, y, z, then the way the face looks: x, y, z):
     * fire and lightning come out of it (the owner: "fire comes from his mouth", "lightning comes from his mouth").
     */
    public static void mouth(HomieModel.Form form, Pose pose, double[] out) {
        double mx = 0;
        double my = 0;
        double mz = 0;
        int mn = 0;
        for (HomieModel.Part p : form.parts) {
            if (p.motion == HomieModel.MOUTH || p.motion == HomieModel.JAW || p.motion == HomieModel.CAVITY) {
                mx += p.cx;
                my += p.cy;
                mz += p.cz;
                mn++;
            }
        }
        if (mn > 0) {
            mx /= mn;
            my /= mn;
            mz /= mn;
        }
        rotation(pose.yaw, pose.pitch, pose.roll, M);
        double s = pose.scale;
        out[0] = pose.x + (M[0] * mx + M[1] * my + M[2] * mz) * s;
        out[1] = pose.y + (M[3] * mx + M[4] * my + M[5] * mz) * s;
        out[2] = pose.z + (M[6] * mx + M[7] * my + M[8] * mz) * s;
        out[3] = M[2];
        out[4] = M[5];
        out[5] = M[8];
    }


    // ------------------------------------------------------------------------------------------------------ their acting

    /*
     * The owner: "they have to be much bigger and way more animated, make them laugh etc", then "revert the smile and just make them
     * blink": their grins stay the owner's own and their faces only blink; everything else acts. Under everything they always float and
     * live ({@link #idle}); and every eight seconds the pair plays a scene together ({@link #scene}, {@link #act}): shaking with laughter,
     * one telling the other something and both cracking up, a cartwheel or a pirouette, both turning to their owner with a hop, a little
     * dance. Pure and by the clock: every client sees the same show, the preview renders it.
     */

    public static final int REST = 0;
    public static final int LAUGH = 1;
    public static final int P_JOKE = 2;
    public static final int Z_JOKE = 3;
    public static final int P_SPIN = 4;
    public static final int Z_SPIN = 5;
    public static final int LOOK = 6;
    public static final int DANCE = 7;
    /** How long each scene lasts (ticks). */
    public static final int[] SCENE_LENGTH = {0, 72, 104, 104, 64, 64, 64, 88};
    /** How often the pair plays one (ticks: a scene every eight seconds). */
    public static final int CYCLE = 160;
    /** How likely each scene is (REST: a quiet spell now and then). */
    static final double[] WEIGHT = {0.1, 0.22, 0.12, 0.12, 0.1, 0.1, 0.12, 0.12};

    /** The scene a cycle plays (never the same twice running). */
    static int pick(int seed, int cycle) {
        int a = draw(seed, cycle);
        if (a != REST && a == draw(seed, cycle - 1)) {
            a = a % (WEIGHT.length - 1) + 1;
        }
        return a;
    }

    private static int draw(int seed, int cycle) {
        double r = FireMesh.rand(seed * 7 + 41, cycle);
        double sum = 0;
        for (int k = 0; k < WEIGHT.length; k++) {
            sum += WEIGHT[k];
            if (r < sum) {
                return k;
            }
        }
        return LAUGH;
    }

    /**
     * Which scene the pair plays at {@code age} (their owner's clock, the same for both), into {@code out}: its own time and its length;
     * {@link #REST} between scenes.
     */
    public static int scene(double age, int seed, double[] out) {
        int cycle = (int) Math.floor(age / CYCLE);
        int sc = pick(seed, cycle);
        int len = SCENE_LENGTH[sc];
        double start = 12.0 + (CYCLE - len - 20.0) * FireMesh.rand(seed + 3, cycle);
        double t = age - cycle * (double) CYCLE - start;
        out[0] = t;
        out[1] = len;
        return sc == REST || t < 0.0 || t > len ? REST : sc;
    }

    static double ramp(double t, double a, double b) {
        if (t <= a) {
            return 0.0;
        }
        if (t >= b) {
            return 1.0;
        }
        double u = (t - a) / (b - a);
        return u * u * (3 - 2 * u);
    }

    /** 1 between {@code a} and {@code b}, eased in and out over {@code e} ticks at each end. */
    static double during(double t, double a, double b, double e) {
        return ramp(t, a, a + e) * (1.0 - ramp(t, b - e, b));
    }

    /** Moves a pose by {@code right}, {@code up}, {@code ahead} (blocks) in its own frame (its yaw's). */
    static void shift(Pose pose, double right, double up, double ahead) {
        double r = Math.toRadians(pose.yaw);
        double fx = -Math.sin(r);
        double fz = Math.cos(r);
        pose.x += -fz * right + fx * ahead;
        pose.y += up;
        pose.z += fx * right + fz * ahead;
    }

    /**
     * Their life under everything (always): a bob and a slow drift round where they float, a sway, a look about, breathing, the eyes
     * wandering. {@code pose} already has its place and its owner's yaw; {@code age} its clock.
     */
    public static void idle(Pose pose, boolean prometheus, double age) {
        double ph = prometheus ? 0.0 : 2.3;
        shift(pose, 0.12 * Math.sin(age * 0.043 + ph), 0.11 * Math.sin(age * 0.085 + ph) + 0.035 * Math.sin(age * 0.21 + ph * 2),
            0.1 * Math.sin(age * 0.031 + ph * 1.7));
        pose.roll += 5.0 * Math.sin(age * 0.055 + ph);
        pose.yaw += 10.0 * Math.sin(age * 0.027 + ph);
        pose.pitch += 4.0 * Math.sin(age * 0.04 + ph);
        // a little squash at the bottom of each bob, a stretch rising
        pose.squash += 0.03 * Math.cos(age * 0.085 + ph);
        double[] gaze = new double[2];
        idleGaze(age, pose.seed, gaze);
        pose.gazeX = gaze[0];
        pose.gazeY = gaze[1];
    }

    /**
     * Shaking with laughter at {@code t} of {@code len} ticks, {@code strength} 0 to 1: the head thrown back and nodding with each "ha"
     * (Prometheus's quick, Zeus's deep and slower, both slowing as it dies away), the body bouncing and shaking, rocking side to side,
     * the fire flaring, the cloud wobbling like a belly.
     */
    static void laugh(Pose pose, boolean prometheus, double t, double len, double strength) {
        if (t < 0.0 || t > len) {
            return;
        }
        double e = strength * ramp(t, 0, 5) * (1.0 - ramp(t, len - 14, len));
        double period = prometheus ? 5.2 : 6.8;
        double u = t / len;
        double phi = 2.0 * Math.PI * t / period * (1.0 - 0.22 * u * u);
        double ha = 0.5 + 0.5 * Math.sin(phi);
        pose.pitch -= e * (16.0 + 7.0 * Math.sin(phi));
        pose.roll += e * 8.0 * Math.sin(phi * 0.5);
        pose.squash += e * 0.1 * Math.sin(phi);
        shift(pose, e * 0.04 * Math.sin(phi * 0.5), e * 0.11 * ha, 0);
        pose.flare = Math.max(pose.flare, e);
        pose.jiggle = Math.max(pose.jiggle, e);
    }

    /** Telling the other something: nodding and bobbing along, leaning in. */
    static void talk(Pose pose, boolean prometheus, double t, double a, double b, double strength, int seed) {
        double e = strength * during(t, a, b, 4);
        if (e <= 0.0) {
            return;
        }
        double beat = Math.max(0.0, Math.sin(t * 0.9 + 1.4 * Math.sin(t * 0.23 + seed)));
        pose.pitch += e * (8.0 * beat - 3.0);
        pose.roll += e * 6.0 * Math.sin(t * 0.37 + seed);
        pose.squash += e * 0.05 * beat;
        shift(pose, (prometheus ? 0.12 : -0.12) * e, 0.04 * e * beat, 0);
    }

    /** Turns toward the other homie ({@code e} 0 to 1): Prometheus (on its owner's right) to its left, Zeus to its right. */
    static void face(Pose pose, boolean prometheus, double e, double degrees) {
        pose.yaw += (prometheus ? -degrees : degrees) * e;
        pose.gazeX += ((prometheus ? -1.0 : 1.0) - pose.gazeX) * e;
        pose.gazeY -= pose.gazeY * e;
    }

    /**
     * The scene {@code scene} at its own time {@code t} (of {@code len} ticks) on one homie ({@code prometheus}: the sun, else the cloud),
     * on top of {@link #idle}.
     */
    public static void act(Pose pose, boolean prometheus, int scene, double t, double len) {
        boolean p = prometheus;
        switch (scene) {
            case LAUGH -> laugh(pose, p, p ? t : t - 7, len - 7, 1.0);
            case P_JOKE, Z_JOKE -> {
                boolean teller = scene == P_JOKE == p;
                face(pose, p, during(t, 0, len - 6, 10) * (teller ? 1.0 : 0.8), teller ? 55 : 40);
                if (teller) {
                    talk(pose, p, t, 6, 56, 1.0, pose.seed + (p ? 0 : 5));
                    // the punchline: a little hop, then laughing along
                    double hop = during(t, 54, 64, 3);
                    pose.squash += 0.1 * hop * Math.sin((t - 54) * 0.6);
                    shift(pose, 0, 0.12 * hop, 0);
                    laugh(pose, p, t - 64, len - 64, 0.75);
                } else {
                    // listening: a tilt of the head, then cracking up
                    pose.roll += (p ? 10.0 : -10.0) * during(t, 16, 56, 8);
                    pose.pitch += 5.0 * during(t, 16, 56, 8) * Math.sin(t * 0.2);
                    laugh(pose, p, t - 58, len - 58, 1.0);
                }
            }
            case P_SPIN, Z_SPIN -> {
                boolean spinner = scene == P_SPIN == p;
                if (spinner) {
                    // wind up (squashed, dipping), the turn (stretched, rising), a bounce to land
                    double wind = during(t, 0, 12, 5);
                    pose.squash -= 0.14 * wind;
                    shift(pose, 0, -0.08 * wind, 0);
                    double turn = ramp(t, 9, 34);
                    if (p) {
                        pose.roll += 360.0 * turn;
                    } else {
                        pose.yaw += 360.0 * turn;
                    }
                    double spin = during(t, 9, 34, 6);
                    pose.squash += 0.12 * spin;
                    shift(pose, 0, 0.22 * Math.sin(Math.PI * Math.min(1.0, Math.max(0.0, (t - 9) / 25.0))), 0);
                    double land = during(t, 33, 44, 3);
                    pose.squash -= 0.1 * land * Math.cos((t - 33) * 0.9);
                    pose.flare = Math.max(pose.flare, spin);
                    pose.jiggle = Math.max(pose.jiggle, spin);
                } else {
                    // watching it, then a chuckle
                    face(pose, p, during(t, 4, 40, 6), 30);
                    laugh(pose, p, t - 36, len - 36, 0.7);
                }
            }
            case LOOK -> {
                // both turn to their owner, a little hop
                double look = during(t, 0, len, 10);
                pose.yaw += (p ? -72.0 : 72.0) * look;
                pose.pitch += 18.0 * look;
                pose.gazeX -= pose.gazeX * look;
                pose.gazeY -= pose.gazeY * look;
                double hop = during(t, 14, 30, 3);
                shift(pose, 0, 0.16 * Math.sin(Math.PI * Math.min(1.0, Math.max(0.0, (t - 14) / 16.0))), 0);
                pose.squash += 0.08 * hop * Math.sin((t - 14) * 0.4);
            }
            case DANCE -> {
                // bobbing to a beat, swaying side to side out of step with each other
                double e = during(t, 0, len, 10);
                double beat = t * Math.PI / 10.0;
                double off = p ? 0.0 : Math.PI / 2;
                shift(pose, 0.1 * e * Math.sin(beat * 0.5 + off), 0.2 * e * Math.abs(Math.sin(beat + off)), 0);
                pose.roll += 14.0 * e * Math.sin(beat * 0.5 + off);
                pose.squash += 0.1 * e * Math.cos(2 * (beat + off));
                pose.flare = Math.max(pose.flare, 0.6 * e);
                pose.jiggle = Math.max(pose.jiggle, 0.6 * e);
            }
            default -> {
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the sun (Heavenly Fire)

    private static final double[] SUN = new double[9];

    /**
     * 5.3.0, Thundercloud Rider: the wisps Zeus sheds carrying his rider fast: little puffs of his own cloud torn off his rim and left
     * behind in the air as he flies on (Zeus's middle at ({@code x}, {@code y}, {@code z}), flying ({@code vx}, {@code vy}, {@code vz})
     * blocks a tick, {@code scale} blocks per unit of his model), thinning as they fall back; none when he is slow.
     */
    public static void cloudWake(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double scale, double age,
                                 int seed) {
        double v = Math.sqrt(vx * vx + vy * vy + vz * vz);
        double strength = clamp01((v - 0.08) / 0.45);
        if (strength <= 0.01) {
            return;
        }
        double ux = vx / v;
        double uy = vy / v;
        double uz = vz / v;
        double[] b = new double[6];
        FireMesh.basis(ux, uy, uz, b);
        int puffs = 9;
        double life = 9.0;
        FireMesh.palette(FireMesh.AIR);
        for (int j = 0; j < puffs; j++) {
            double clock = age + j * life / puffs;
            double t = (clock % life) / life;
            int s = seed * 31 + j * 7 + (int) Math.floor(clock / life) * 131; // each puff a new one every life
            double a = FireMesh.rand(s, 0) * Math.PI * 2.0;
            double out = scale * (0.9 + 0.6 * FireMesh.rand(s, 1));
            double back = scale * 1.7 + t * life * v; // born at his back, left where it was as he flies on
            double px = x - ux * back + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * out;
            double py = y - uy * back + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * out * 0.5 - scale * 0.6;
            double pz = z - uz * back + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * out;
            double size = scale * (0.5 - 0.32 * t) * (0.8 + 0.4 * FireMesh.rand(s, 2));
            // round and soft as his own cloud: no tongues, no rim band, white
            FireMesh.puff(sink, px, py, pz, size, ux, uy, uz, 0.25, 0.0, 0.99 - 0.15 * t, 0.0, false, 0.8 * (1.0 - t) * strength, age + j,
                s);
        }
        FireMesh.palette(FireMesh.BAND);
    }

    /**
     * 5.3.1, Heavenly Feuer Blitz (the owner: "a devastating elemental storm consisting of swirling flames, repeated deep-purple lightning
     * strikes and powerful wind ... Fire and lightning must interact visually rather than appearing as unrelated particle effects"): the
     * storm on the ground at ({@code x}, {@code y}, {@code z}), {@code radius} blocks round, its funnel {@code tall} high (Zeus's cloud
     * over its top), {@code age} ticks old, {@code strength} 0 to 1: the Dragon's fire whirled up a funnel from the ground into the
     * thundercloud (its flames rising and turning, hot gold at the foot, deep red under the cloud, lit purple there by the lightning
     * living in it), a faint core of heat, white wind streaks whipping round the whole storm low over the ground, dust and embers carried
     * round, a ring of dust and fire thrown round its foot, and the purple light of the cloud over it all. Zeus's bolts (drawn as his
     * own, client/soru/SoruFx) strike down through it and burst into fire where they land.
     */
    public static void firestorm(FireMesh.Sink sink, double x, double y, double z, double radius, double tall, double age, double strength,
                                 int seed) {
        double st = clamp01(strength);
        if (st <= 0.01) {
            return;
        }
        // 5.3.7 (the owner: "a bigger tornado ... overall just bigger things"): the funnel wider, and its flames, wind and dust as big
        // as the storm is (k: its size against 5.3.1's 8 blocks)
        double k = Math.max(1.0, radius / 8.0);
        double foot = radius * 0.18;
        double top = radius * 0.58;
        double h0 = (tall + 0.6) * (0.5 + 0.5 * st); // up into the underside of Zeus's cloud
        // the light: warm at the foot, purple under the cloud
        com.hexhaki.piece.dragon.UoFire.glow(sink, x, y + 1.0, z, radius * 1.3, 0xFF9A3A, 0.3 * st);
        com.hexhaki.piece.dragon.UoFire.glow(sink, x, y + h0, z, radius * 1.0, 0x7A1CE8, 0.24 * st);
        // the core of heat up the middle
        FireMesh.tube(sink, x, y, z, x, y + h0, z, foot * 0.6 * st, top * 0.45 * st, 0xFFC860, 0xFF7A2A, 0xFFE8B0, 0.3, 0.18 * st, 0.2, age, seed);
        // the funnel's shape: four ribbons of fire wound up it (as Wind Force's tornado's wind, in the Dragon's fire), turning
        int arms = 3;
        for (int arm = 0; arm < arms; arm++) {
            int steps = 24;
            double pix = 0;
            double piy = 0;
            double piz = 0;
            double pox = 0;
            double poy = 0;
            double poz = 0;
            for (int i = 0; i <= steps; i++) {
                double u = i / (double) steps;
                double h = h0 * u;
                double a = age * 0.24 + arm * Math.PI * 2.0 / arms + u * 5.0;
                double rad = (foot + (top - foot) * u * u) * st * (1.0 + 0.07 * Math.sin(age * 0.3 + arm));
                double band = (0.7 + 1.3 * u) * k;
                double ix = x + Math.cos(a) * rad;
                double iy = y + h;
                double iz = z + Math.sin(a) * rad;
                double ox = x + Math.cos(a - 0.4) * rad * 1.05;
                double oy = y + h + band;
                double oz = z + Math.sin(a - 0.4) * rad * 1.05;
                if (i > 0) {
                    double fade = Math.sin(Math.PI * Math.min(1.0, u * 1.08));
                    int hot = u < 0.5 ? 0xFFD060 : u < 0.8 ? 0xFF8A2A : 0xE0402A; // gold at the foot, red under the cloud
                    int edge = FireMesh.argb(0.12 * st * fade, 0xFFE8A0);
                    int mid = FireMesh.argb(0.85 * st * fade, hot);
                    FireMesh.quad(sink, pix, piy, piz, mid, pox, poy, poz, edge, ox, oy, oz, edge, ix, iy, iz, mid);
                }
                pix = ix;
                piy = iy;
                piz = iz;
                pox = ox;
                poy = oy;
                poz = oz;
            }
        }
        // flames streaming up each ribbon in a chain, born small at the foot, swelling as they climb, licked into the cloud: the funnel's
        // spiral read at once
        int chain = (int) Math.round(20 * k);
        for (int arm = 0; arm < arms; arm++) {
            for (int j = 0; j < chain; j++) {
                double u = ((j + age * 0.4) / chain) % 1.0;
                double h = h0 * u;
                double a = age * 0.24 + arm * Math.PI * 2.0 / arms + u * 5.0;
                double rad = (foot + (top - foot) * u * u) * st;
                double px = x + Math.cos(a) * rad;
                double py = y + h + 0.3;
                double pz = z + Math.sin(a) * rad;
                // along its way: round the funnel and up it
                double dx = -Math.sin(a) * rad * 5.0 * 0.04 + Math.cos(a) * (top - foot) * 2.0 * u * 0.04;
                double dy = h0 * 0.04;
                double dz = Math.cos(a) * rad * 5.0 * 0.04 + Math.sin(a) * (top - foot) * 2.0 * u * 0.04;
                double size = (0.34 + 0.62 * u) * Math.sin(Math.PI * Math.min(1.0, u * 1.06 + 0.05)) * st * k;
                FireMesh.puff(sink, px, py, pz, size, dx, dy, dz, 2.2, 0.5, 0.96 - 0.56 * u, 0.68, u > 0.6, 1.0, age * 1.7 + j,
                    seed * 7 + arm * 31 + j);
            }
        }
        // the wind: white streaks whipping round the whole storm, low over the ground, and the dust it carries
        int streaks = (int) Math.round(16 * k);
        for (int i = 0; i < streaks; i++) {
            double h = (0.3 + 3.2 * FireMesh.rand(seed + 5, i)) * k;
            double rad = radius * (0.35 + 0.6 * FireMesh.rand(seed + 6, i)) * st;
            double a = age * (0.32 + 0.12 * FireMesh.rand(seed + 7, i)) / k + i * 1.7;
            FireMesh.streak(sink, x + Math.cos(a) * rad, y + h, z + Math.sin(a) * rad, -Math.sin(a), 0.08, Math.cos(a), (2.4 + 1.6 * st) * k,
                0.05 * k, 0xFFFFFF, 0.7 * st);
        }
        FireMesh.palette(FireMesh.SMOKE);
        for (int i = 0; i < 10; i++) {
            double h = (0.4 + 1.6 * FireMesh.rand(seed + 8, i)) * k;
            double rad = radius * (0.5 + 0.45 * FireMesh.rand(seed + 9, i)) * st;
            double a = age * 0.28 / k + i * 0.63;
            FireMesh.puff(sink, x + Math.cos(a) * rad, y + h, z + Math.sin(a) * rad, (0.6 + 0.4 * FireMesh.rand(seed + 10, i)) * k, -Math.sin(a),
                0.1, Math.cos(a), 2.2, 0.1, 0.92, 0.3, false, 0.35 * st, age * 1.3 + i, seed * 9 + i);
        }
        FireMesh.palette(FireMesh.BAND);
        // embers carried round and up
        for (int i = 0; i < (int) Math.round(14 * k); i++) {
            double u = ((age * 0.03 + FireMesh.rand(seed + 11, i)) % 1.0);
            double a = age * 0.3 + i * 0.9 + u * 5.0;
            double rad = (foot + (top - foot) * u) * 1.15 * st;
            FireMesh.streak(sink, x + Math.cos(a) * rad, y + h0 * u, z + Math.sin(a) * rad, -Math.sin(a), 0.5, Math.cos(a), 0.5 * k, 0.06 * k,
                0xFFC040, 0.95 * st);
        }
        // a ring of dust and fire thrown round its foot
        FireMesh.ring(sink, x, y + 0.15, z, 0.0, 1.0, 0.0, radius * (0.85 + 0.05 * Math.sin(age * 0.4)) * st, 1.3 * k, 0.5 * k, 0xFFB060,
            0.35 * st);
    }

    /** 5.2.9: how many fires burn on the ground Heavenly Fire leaves (see {@link #groundFlame}). */
    public static final int GROUND_FLAMES = 18;

    /**
     * Where ground fire {@code i} of {@link #GROUND_FLAMES} burns round the heart of the blast, for a burning ground {@code radius}
     * blocks round: {@code out} gets its x and z from the heart (spread evenly over the whole disc, never in rings: a sunflower's
     * seeds, jittered), the same every time for one {@code seed}, so where the client finds the ground stays where it draws the fire.
     */
    public static void groundFlame(int i, int seed, double radius, double[] out) {
        double a = i * 2.399963 + FireMesh.rand(seed + 21, i) * 0.9;
        double d = radius * Math.sqrt((i + 0.5) / GROUND_FLAMES) * (0.82 + 0.3 * FireMesh.rand(seed + 22, i));
        out[0] = Math.cos(a) * Math.min(radius, d);
        out[1] = Math.sin(a) * Math.min(radius, d);
    }

    /**
     * 5.2.9, Heavenly Fire (the owner: "leaving the ground on fire for a while"): the fires burning on the ground round the heart of the
     * blast at ({@code x}, {@code y}, {@code z}), {@code radius} blocks round, {@code age} ticks after it out of {@code life}: each of
     * {@link #GROUND_FLAMES} a column of the Dragon's fire licking up and dying, smoke off its tip, embers rising; they catch as the
     * blast's flash fades, burn their whole time and die down at its end. {@code floor}: each fire's ground height over {@code y}
     * (NaN: no ground there, no fire), or null for flat ground.
     */
    public static void burningGround(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int seed,
                                     double[] floor) {
        burningGround(sink, x, y, z, radius, age, life, seed, floor, 1.0);
    }

    /** As the other, all of it {@code fade} (0 to 1) of its strength (5.3.1: under the Heavenly Feuer Blitz, as the storm rises and dies). */
    public static void burningGround(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int seed,
                                     double[] floor, double fade) {
        if (age < 3.0 || age > life) {
            return;
        }
        double env = Math.min(1.0, (age - 3.0) / 9.0) * Math.min(1.0, (life - age) / 30.0) * clamp01(fade);
        if (env <= 0.01) {
            return;
        }
        com.hexhaki.piece.dragon.UoFire.glow(sink, x, y + 0.6, z, radius * 1.3, 0xFF8A2A, 0.22 * env);
        double[] at = new double[2];
        for (int i = 0; i < GROUND_FLAMES; i++) {
            double lift = floor == null ? 0.0 : floor[i];
            if (Double.isNaN(lift)) {
                continue;
            }
            groundFlame(i, seed, radius, at);
            double gx = x + at[0];
            double gy = y + lift;
            double gz = z + at[1];
            // the nearer the heart, the taller it burns: knee high at the rim, over a man's head in the middle
            double tall = (0.9 + 0.6 * FireMesh.rand(seed + 23, i)) * (1.35 - 0.55 * Math.hypot(at[0], at[1]) / radius) * env;
            int licks = 4;
            for (int k = 0; k < licks; k++) {
                double period = 10.0 + 6.0 * FireMesh.rand(seed + 24, i * 4 + k);
                double t = ((age + k * period / licks + FireMesh.rand(seed + 25, i) * period) % period) / period;
                double sway = 0.18 * Math.sin(age * 0.35 + i * 1.7 + k);
                double size = 0.62 * tall * Math.sin(Math.PI * Math.min(1.0, 0.2 + t * 0.9)) * (1.0 - 0.4 * t);
                FireMesh.puff(sink, gx + sway * t, gy + 0.25 + t * 1.9 * tall, gz + sway * 0.6 * t, size, 0.0, 1.0, 0.0, 2.0, 0.55,
                    0.84 - 0.52 * t, 0.68, t > 0.45, 1.0, age * 2.0 + i * 7 + k, seed * 17 + i * 5 + k);
            }
            // smoke off the taller fires' tips, rising and thinning
            if (i % 3 == 0) {
                double st = ((age * 0.5 + FireMesh.rand(seed + 26, i) * 24.0) % 24.0) / 24.0;
                FireMesh.palette(FireMesh.SMOKE);
                FireMesh.puff(sink, gx + 0.4 * st, gy + 1.6 * tall + st * 2.6, gz + 0.2 * st, (0.55 + 0.6 * st) * tall, 0.0, 1.0, 0.0, 0.4,
                    0.2, 0.75 - 0.25 * st, 0.45, false, 0.55 * (1.0 - st) * env, age + i * 11, seed * 19 + i);
                FireMesh.palette(FireMesh.BAND);
            }
        }
    }

    /**
     * 5.2.9: the comet's tail Prometheus drags behind him when he is hurled (Heavenly Fire): the Dragon's fire streaming back from the
     * rim of the sun at ({@code x}, {@code y}, {@code z}), flying along ({@code ux}, {@code uy}, {@code uz}) (a unit vector), his body
     * {@code radius} blocks round, {@code travelled} blocks out so far (the tail is never longer than his way). No head of its own:
     * the sun itself is the head, so he reads as one burning body, not a fireball beside him.
     */
    public static void sunTrail(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double radius,
                                double travelled, double age, int seed) {
        double[] b = new double[6];
        FireMesh.basis(ux, uy, uz, b);
        // many small licks, never so big they poke back through his face: hot gold at his rim, deepening to red and smoke behind
        int puffs = 22;
        double spacing = radius * 0.32;
        for (int j = 0; j < puffs; j++) {
            double t = j / (double) (puffs - 1);
            double size = radius * (0.5 - 0.34 * t) * (0.85 + 0.3 * FireMesh.rand(seed * 7 + j, 1));
            double back = radius * 0.95 + j * spacing;
            if (back > travelled + radius) {
                break;
            }
            int s = seed * 7 + j;
            double jit = radius * (0.25 + 0.35 * t);
            double a = FireMesh.rand(s, 0) * Math.PI * 2.0 + age * 0.35;
            double px = x - ux * back + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * jit;
            double py = y - uy * back + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * jit + t * radius * 0.3;
            double pz = z - uz * back + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * jit;
            FireMesh.puff(sink, px, py, pz, size, ux, uy, uz, 1.6, 0.3, 0.78 - 0.5 * t, 0.7, t > 0.55, 1.0, age * 1.8 + j, s);
        }
    }

    /**
     * 5.2.9, Heavenly Fire (the owner: "grows into a massive, furious sun. His entire body becomes surrounded by violently animated
     * flames"): the fire round Prometheus swollen into the sun, at ({@code x}, {@code y}, {@code z}) facing {@code yaw}, {@code pitch},
     * his body {@code radius} blocks round: big slow licks of the Dragon's fire leaning round his rim and quick tongues racing round it
     * the other way, all in his disc's own plane (his face and his back kept clear, whichever way he is seen), sparks thrown off, and its
     * warm light;
     * {@code fury} 0 to 1 (how far into the swell), {@code age} ticks rolling it.
     */
    public static void sunAura(FireMesh.Sink sink, double x, double y, double z, double yaw, double pitch, double radius, double fury,
                               double age, int seed) {
        double f = clamp01(fury);
        if (f <= 0.01 || radius <= 0.0) {
            return;
        }
        rotation(yaw, pitch, 0.0, SUN);
        double rx = SUN[0];
        double ry = SUN[3];
        double rz = SUN[6];
        double ux = SUN[1];
        double uy = SUN[4];
        double uz = SUN[7];
        double fx = SUN[2];
        double fy = SUN[5];
        double fz = SUN[8];
        com.hexhaki.piece.dragon.UoFire.glow(sink, x, y, z, radius * (2.4 + 0.3 * Math.sin(age * 0.7)), 0xFFB848, 0.4 * f);
        // every flame burns in the disc's own plane, out of its rim (nothing in front of his face or behind his back: from wherever he
        // is seen he stays a sun with a face, ringed in fire)
        // the big licks: slow, long, orange to red, leaning round as the sun turns
        int licks = 9;
        for (int k = 0; k < licks; k++) {
            double life = 14.0 + 6.0 * FireMesh.rand(seed + 3, k);
            double t = ((age * (1.0 + 0.5 * f) + k * life / licks) % life) / life;
            double a = k * Math.PI * 2.0 / licks + age * 0.03 + FireMesh.rand(seed + 4, k) * 0.5;
            double dx = rx * Math.cos(a) + ux * Math.sin(a);
            double dy = ry * Math.cos(a) + uy * Math.sin(a);
            double dz = rz * Math.cos(a) + uz * Math.sin(a);
            // leaning: each lick sweeps round the rim as it rises (the sun's own turn)
            double sx = -rx * Math.sin(a) + ux * Math.cos(a);
            double sy = -ry * Math.sin(a) + uy * Math.cos(a);
            double sz = -rz * Math.sin(a) + uz * Math.cos(a);
            double reach = radius * (0.55 + 0.35 * FireMesh.rand(seed + 5, k)) * (0.5 + 0.5 * f);
            double out = radius * 0.95 + reach * t;
            double lean = 0.35 * t;
            double size = radius * 0.26 * Math.sin(Math.PI * Math.min(1.0, t * 1.1)) * (0.6 + 0.4 * f);
            if (size <= 0.02) {
                continue;
            }
            FireMesh.puff(sink, x + dx * out + sx * reach * lean, y + dy * out + sy * reach * lean, z + dz * out + sz * reach * lean, size,
                dx + sx * lean, dy + sy * lean, dz + sz * lean, 2.0, 0.42, 0.82 - 0.42 * t, 0.68, t > 0.45, 1.0, age * 1.8 + k, seed * 11 + k);
        }
        // the tongues: quick, many, racing round the other way (the violence the owner asked for), each licked out and gone
        int tongues = 22;
        for (int k = 0; k < tongues; k++) {
            double life = 6.0 + 4.0 * FireMesh.rand(seed + 6, k);
            double t = ((age * (1.2 + 0.8 * f) + k * life / tongues) % life) / life;
            double a = k * Math.PI * 2.0 / tongues - age * 0.07 + FireMesh.rand(seed + 7, k) * 0.3;
            double dx = rx * Math.cos(a) + ux * Math.sin(a);
            double dy = ry * Math.cos(a) + uy * Math.sin(a);
            double dz = rz * Math.cos(a) + uz * Math.sin(a);
            double reach = radius * (0.3 + 0.3 * FireMesh.rand(seed + 8, k)) * (0.6 + 0.4 * f);
            double out = radius * 0.92 + reach * t;
            double size = radius * 0.14 * Math.sin(Math.PI * t) * (0.7 + 0.3 * f);
            if (size <= 0.02) {
                continue;
            }
            FireMesh.puff(sink, x + dx * out, y + dy * out, z + dz * out, size, dx, dy, dz, 2.2, 0.35, 0.95 - 0.45 * t, 0.7, t > 0.6, 1.0,
                age * 2.4 + k, seed * 13 + k);
        }
        // sparks thrown off the sun
        for (int k = 0; k < 12; k++) {
            double life = 9.0;
            double t = ((age + k * 0.75) % life) / life;
            double a = FireMesh.rand(seed + 9, k + (int) ((age + k * 0.75) / life) * 12) * Math.PI * 2.0;
            double dx = rx * Math.cos(a) + ux * Math.sin(a);
            double dy = ry * Math.cos(a) + uy * Math.sin(a);
            double dz = rz * Math.cos(a) + uz * Math.sin(a);
            double out = radius * (1.0 + 1.6 * t);
            FireMesh.streak(sink, x + dx * out, y + dy * out + t * radius * 0.4, z + dz * out, dx, dy + 0.3, dz, radius * 0.35, 0.05 + 0.02 * radius,
                0xFFB43A, (1.0 - t) * f);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the soul (Soul Pocus)

    /**
     * A soul pulled from a body toward a hand (the owner's reference: Big Mom pulling a soul, "elastic and cloudy"): from {@code (ax, ay,
     * az)} (the body's chest) to {@code (bx, by, bz)} (the fingers), {@code pull} 0 (the hand just closed on it) to 1 (out): a cloudy,
     * pinkish-white strand, thick and lumpy where it still clings to the body, stretched thin and wavering toward the hand, the hand's
     * end swelling into the soul's own ball as more of it comes out. {@code age} (ticks) rolls its cloud and its waver.
     */
    public static void soulStrand(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double pull,
                                  double age, int seed) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-3) {
            return;
        }
        double[] side = new double[6];
        FireMesh.basis(dx / len, dy / len, dz / len, side);
        FireMesh.palette(SOUL);
        try {
            int puffs = 9 + (int) Math.round(len * 3.0);
            for (int i = 0; i <= puffs; i++) {
                double u = i / (double) puffs;
                // thick at the body, a waist in the middle (stretched), the soul's ball growing at the hand
                double body = 0.42 * (1.0 - u) * (1.0 - u);
                double ball = (0.18 + 0.3 * pull) * Math.exp(-sq((1.0 - u) / 0.22));
                double waist = 0.07 + 0.05 * Math.sin(age * 0.4 + u * 9.0 + seed);
                double r = Math.max(waist, body + ball);
                // the elastic waver: a standing wave along the strand, strongest in the middle
                double wave = Math.sin(Math.PI * u) * (0.12 + 0.12 * (1.0 - pull)) * Math.sin(age * 0.55 - u * 7.0 + seed);
                double wave2 = Math.sin(Math.PI * u) * 0.07 * Math.cos(age * 0.43 - u * 5.0 + seed * 3);
                double x = ax + dx * u + side[0] * wave + side[3] * wave2;
                double y = ay + dy * u + side[1] * wave + side[4] * wave2;
                double z = az + dz * u + side[2] * wave + side[5] * wave2;
                double heat = 0.45 + 0.5 * u;
                FireMesh.puff(sink, x, y, z, r, dx, dy, dz, 0.12 + 0.18 * (1.0 - u), 0.08, heat, 0.2, false, 0.78, age, seed * 97 + i);
            }
            // its glow, round the ball at the hand
            double ux = dx / len;
            double uy = dy / len;
            double uz = dz / len;
            double fr = 0.18 + 0.3 * pull;
            double cx = bx - ux * fr * 0.6;
            double cy = by - uy * fr * 0.6;
            double cz = bz - uz * fr * 0.6;
            com.hexhaki.piece.dragon.UoFire.glow(sink, cx, cy, cz, fr * 2.4, 0xF7DDF5, 0.35);
        } finally {
            FireMesh.palette(FireMesh.BAND);
        }
    }

    /**
     * A soul taken (Soul Pocus's end): a ball of the soul's cloud {@code u} 0 to 1 of the way from where it was torn out {@code (ax, ay,
     * az)} to its taker's chest {@code (bx, by, bz)}, flying on a rising arc, its tail streaming behind it; at the end it bursts into the
     * taker in a small flash.
     */
    public static void soulFlight(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double u, double age,
                                  int seed) {
        if (u < 0.0 || u > 1.15) {
            return;
        }
        FireMesh.palette(SOUL);
        try {
            if (u <= 1.0) {
                double e = u * u * (3 - 2 * u);
                double lift = Math.sin(Math.PI * u) * 0.9;
                double x = ax + (bx - ax) * e;
                double y = ay + (by - ay) * e + lift;
                double z = az + (bz - az) * e;
                double vx = bx - ax;
                double vy = by - ay + Math.cos(Math.PI * u) * 2.0;
                double vz = bz - az;
                for (int i = 0; i < 6; i++) {
                    double back = i * 0.045;
                    double ub = Math.max(0.0, u - back);
                    double eb = ub * ub * (3 - 2 * ub);
                    double px = ax + (bx - ax) * eb;
                    double py = ay + (by - ay) * eb + Math.sin(Math.PI * ub) * 0.9;
                    double pz = az + (bz - az) * eb;
                    FireMesh.puff(sink, px, py, pz, 0.32 * (1.0 - i / 7.0), vx, vy, vz, 0.5, 0.3, 0.9 - i * 0.08, 0.2, false,
                        0.85 - i * 0.1, age, seed * 13 + i);
                }
                com.hexhaki.piece.dragon.UoFire.glow(sink, x, y, z, 1.0, 0xF7DDF5, 0.4);
            } else {
                double f = (u - 1.0) / 0.15;
                com.hexhaki.piece.dragon.UoFire.glow(sink, bx, by, bz, 0.6 + 1.2 * f, 0xF7DDF5, 0.6 * (1.0 - f));
            }
        } finally {
            FireMesh.palette(FireMesh.BAND);
        }
    }
}
