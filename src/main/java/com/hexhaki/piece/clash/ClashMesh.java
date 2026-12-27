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
package com.hexhaki.piece.clash;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * 6.2.6 (THE WILL OF BATTLE, stage 5): a clash in the world as 3D geometry, in the style every fruit's effects are built in (FireMesh's
 * shells, rings and streaks; the fruits' own bursts for their powers). Pure: the game draws it ({@code client/fx/ClashFx}),
 * tools/preview/FxPreview renders it to judge it, ClashTests checks it. Eye-centred coordinates; the line the attacks met on runs from A
 * to B ({@code lx, ly, lz}), and every shape stands on it in 3D (an aerial clash rings across its own line, never laid on the ground).
 * <ul>
 *   <li>an ordinary clash: a brief white-hot flash at the point they met, a pressure ring standing square to the line racing out, small
 *       sparks sprayed out round it, dust and stones off the ground under a hard one (a burst round the point, never a trail);</li>
 *   <li>a dominant or overwhelming one: a second, wider ring, the rings pushed off toward the loser and cupped away from the winner (the
 *       recoil's way), more sparks and debris;</li>
 *   <li>Armament on both sides: a smaller, denser flash sheathed in a blue-grey steel sheen and a clear shell of pressure distortion
 *       bursting round it, the sparks hard and blue-white;</li>
 *   <li>Ryou on both sides: each side's ring and sparks in its own Ryou colour on its own side of the point, neither replacing the
 *       other (the spherical lightning of both colours is the Haki lightning's: client/haki/HakiBolts.clash);</li>
 *   <li>a fruit's attack: its own power's burst on its side of the point (magma's molten lumps, ice's shards, the quake's shattered air,
 *       light's flare, fire, air's crescents), so a magma attack meeting an ice one shows both.</li>
 * </ul>
 * <p>The mightier the two ({@link ClashMight}), the bigger it all is: wider rings, a dome of pressure even between equals, an explosion
 * of light and torn air, more and bigger stones in the ground's own colours, and, from {@link ClashMight#HEAVES} on, the
 * ground itself heaved up round the point ({@code client/fx/ClashFx} draws gura/QuakeArt.blow there).
 *
 * <p>No black lines anywhere: a hit reads through light, rings of shock, sparks and debris.
 */
public final class ClashMesh {
    /** How long a clash is drawn (ticks): its rings and sparks, and a fruit's burst. */
    public static final double LIFE = 22.0;
    public static final double FRUIT_LIFE = 34.0;
    /** A clash this high over the ground (blocks) throws up no dust. */
    public static final double DUSTY = 2.6;
    static final int WHITE = 0xFFFFFF;
    static final int AIR_RING = 0xEEF4FF;
    static final int STEEL_RING = 0xFFF1D8;
    static final int STEEL_SPARK = 0xFFB347;
    static final int BARE_SPARK = 0xCFE0FF;
    static final int SHEEN = 0x3A4458;
    static final int STEEL_EDGE = 0x9FB4E0;
    static final int DISTORT = 0xDDE6FF;
    static final int DUST = 0xB4A894;
    static final int STONE = 0x7A7064;

    /**
     * One clash to draw: where (eye-centred), the line A to B (unit), how big, its outcome and who won, each side's Haki, look, how high it
     * is over the ground, how mighty the two are and the colours of the ground under it (null: plain stone and dust).
     */
    public record Clash(double x, double y, double z, double lx, double ly, double lz, float power, ClashOutcome.Kind outcome, int winner,
                        boolean armedA, boolean armedB, boolean steel, int ryouA, int ryouB, Attack.Look lookA, Attack.Look lookB,
                        double floor, int seed, double might, int[] ground) {
        /** A clash of two of no account, over plain stone. */
        public Clash(double x, double y, double z, double lx, double ly, double lz, float power, ClashOutcome.Kind outcome, int winner,
                     boolean armedA, boolean armedB, boolean steel, int ryouA, int ryouB, Attack.Look lookA, Attack.Look lookB,
                     double floor, int seed) {
            this(x, y, z, lx, ly, lz, power, outcome, winner, armedA, armedB, steel, ryouA, ryouB, lookA, lookB, floor, seed, 0.0, null);
        }

        /** The same clash seen from elsewhere. */
        public Clash at(double x, double y, double z) {
            return new Clash(x, y, z, this.lx, this.ly, this.lz, this.power, this.outcome, this.winner, this.armedA, this.armedB, this.steel,
                this.ryouA, this.ryouB, this.lookA, this.lookB, this.floor, this.seed, this.might, this.ground);
        }

        public boolean ryou() {
            return this.ryouA != 0 && this.ryouB != 0;
        }

        public boolean armament() {
            return this.armedA && this.armedB;
        }

        public boolean fruit() {
            return ClashMesh.fruit(this.lookA) || ClashMesh.fruit(this.lookB);
        }
    }

    private ClashMesh() {
    }

    /** Whether a look is a power's own (drawn with its own burst), not a body's or a blade's. */
    public static boolean fruit(Attack.Look look) {
        return look != null && look != Attack.Look.PLAIN && look != Attack.Look.STEEL;
    }

    /** How long {@code c} is drawn (ticks). */
    public static double life(Clash c) {
        return Math.max(c.fruit() ? FRUIT_LIFE : LIFE, c.might() < BURSTS ? 0.0 : LIFE + 10.0 * Math.min(1.0, c.might()));
    }

    /** From this might on a clash explodes: a dome of pressure whatever its outcome, the air torn open round it. */
    static final double BURSTS = 0.25;

    /** The ring's span (ticks) by outcome. */
    static double ringTicks(ClashOutcome.Kind kind) {
        return kind == ClashOutcome.Kind.OVERWHELMING ? 11.0 : kind == ClashOutcome.Kind.DOMINANT ? 9.0 : 7.0;
    }

    /** The ring's widest radius (blocks): grows with the clash's power, a third more when overwhelming. */
    public static double ringReach(float power, ClashOutcome.Kind kind) {
        return (1.2 + 0.55 * power) * (kind == ClashOutcome.Kind.OVERWHELMING ? 1.3 : 1.0);
    }

    /** {@code c} drawn {@code age} ticks after it happened. */
    public static void draw(FireMesh.Sink sink, Clash c, double age) {
        if (age < 0.0 || age > life(c)) {
            return;
        }
        double[] u = unit(c.lx(), c.ly(), c.lz());
        // the way the recoil goes: toward the loser; nowhere for an equal clash
        double side = c.winner() > 0 ? 1.0 : c.winner() < 0 ? -1.0 : 0.0;
        flash(sink, c, age);
        rings(sink, c, u, side, age);
        sparks(sink, c, u, side, age);
        if (c.might() >= BURSTS) {
            burst(sink, c, u, age);
        }
        if (c.floor() < DUSTY * ClashMight.size(c.might()) && (ClashRules.quakes(c.power()) || c.outcome() != ClashOutcome.Kind.EQUAL
            || ClashMight.shakes(c.might()))) {
            debris(sink, c, age);
        }
        power(sink, c, c.lookA(), -1.0, u, age, c.seed());
        power(sink, c, c.lookB(), 1.0, u, age, c.seed() + 7);
    }

    /** The flash where they met: white-hot, for a few ticks; Armament's smaller and denser, sheathed in a dark steel sheen. */
    static void flash(FireMesh.Sink sink, Clash c, double age) {
        double span = 4.0 + 0.6 * c.power() + 2.0 * c.might();
        if (age > span) {
            return;
        }
        double k = 1.0 - age / span;
        double grow = Math.min(1.0, (age + 0.6) / 1.6);
        double r = (0.42 + 0.2 * c.power()) * (c.armament() ? 0.72 : 1.0) * (0.6 + 0.4 * grow) * (1.0 + 0.7 * c.might());
        FireMesh.shell(sink, c.x(), c.y(), c.z(), r * 1.9, WHITE, 0.55 * k * k, 0.0);
        FireMesh.shell(sink, c.x(), c.y(), c.z(), r, WHITE, 0.95 * k, 0.35 * k);
        if (c.armament() && age < span * 0.8) {
            double s = 1.0 - age / (span * 0.8);
            FireMesh.shell(sink, c.x(), c.y(), c.z(), r * 1.25, SHEEN, 0.1 * s, 0.55 * s);
        }
        if (c.ryou()) {
            // each Ryou colour's glow on its own side of the point
            double off = r * 0.6;
            FireMesh.shell(sink, c.x() - c.lx() * off, c.y() - c.ly() * off, c.z() - c.lz() * off, r * 1.3, c.ryouA() & 0xFFFFFF, 0.5 * k, 0.0);
            FireMesh.shell(sink, c.x() + c.lx() * off, c.y() + c.ly() * off, c.z() + c.lz() * off, r * 1.3, c.ryouB() & 0xFFFFFF, 0.5 * k, 0.0);
        }
    }

    /**
     * The pressure rings: standing square to the line, racing out and fading; a second wider one for a dominant or overwhelming clash;
     * pushed toward the loser and cupped away from the winner; Ryou's in each side's colour on its own side; Armament's with a clear
     * shell of distortion bursting with it.
     */
    static void rings(FireMesh.Sink sink, Clash c, double[] u, double side, double age) {
        double span = ringTicks(c.outcome()) + 3.0 * c.might();
        double full = ringReach(c.power(), c.outcome()) * ClashMight.size(c.might());
        // an upright ring near the ground stays out of it (its foot at most a hand under the surface); the rest of a hard clash's shock
        // is the pressure dome below
        double level = Math.sqrt(Math.max(0.0, 1.0 - u[1] * u[1]));
        double reach = c.floor() < DUSTY + 2.0 ? Math.min(full, Math.max(0.9, (c.floor() + 0.15) / Math.max(0.35, level))) : full;
        int count = (c.outcome() == ClashOutcome.Kind.EQUAL ? 1 : 2) + (c.might() >= BURSTS ? 1 : 0);
        if (c.outcome() != ClashOutcome.Kind.EQUAL || c.might() >= BURSTS) {
            // the pressure dome: a clear shell, bright at its outline, swelling to the full reach (the ground cuts it to a dome)
            double t = age / (span + 3.0);
            if (t <= 1.0) {
                double r = full * 1.15 * (1.0 - Math.pow(1.0 - t, 2.5));
                FireMesh.shell(sink, c.x() + u[0] * side * 0.3 * t, c.y() + u[1] * side * 0.3 * t, c.z() + u[2] * side * 0.3 * t, r,
                    c.ryou() ? 0xFFFFFF : c.steel() ? STEEL_RING : AIR_RING, 0.0, 0.5 * Math.pow(1.0 - t, 1.5));
            }
        }
        for (int n = 0; n < count; n++) {
            double t = (age - n * 1.6) / (span + n * 2.0);
            if (t < 0.0 || t > 1.0) {
                continue;
            }
            double r = reach * (1.0 + 0.45 * n) * (1.0 - Math.pow(1.0 - t, 3.0));
            double fade = Math.pow(1.0 - t, 1.2);
            double width = (0.4 + 0.1 * c.power()) * (n == 0 ? 1.0 : 0.7) * (c.armament() ? 0.8 : 1.0) * (1.0 + 0.5 * c.might());
            double shove = side * 0.55 * t;
            double cx = c.x() + u[0] * shove;
            double cy = c.y() + u[1] * shove;
            double cz = c.z() + u[2] * shove;
            // cupped toward the loser (its outer edge further along the recoil's way); level for an equal clash
            double ax = side == 0.0 ? u[0] : u[0] * side;
            double ay = side == 0.0 ? u[1] : u[1] * side;
            double az = side == 0.0 ? u[2] : u[2] * side;
            double rise = side == 0.0 ? 0.04 * r : 0.22 * r;
            if (c.ryou()) {
                double off = 0.22 + 0.12 * r;
                FireMesh.ring(sink, cx - u[0] * off, cy - u[1] * off, cz - u[2] * off, ax, ay, az, r, width, rise, c.ryouA() & 0xFFFFFF,
                    0.9 * fade);
                FireMesh.ring(sink, cx + u[0] * off, cy + u[1] * off, cz + u[2] * off, ax, ay, az, r, width, rise, c.ryouB() & 0xFFFFFF,
                    0.9 * fade);
                FireMesh.ring(sink, cx, cy, cz, ax, ay, az, r * 0.96, width * 0.45, rise, WHITE, 0.8 * fade);
            } else {
                FireMesh.ring(sink, cx, cy, cz, ax, ay, az, r, width, rise, c.steel() ? STEEL_RING : AIR_RING, Math.min(1.0, 1.1 * fade));
            }
            if (c.armament() && n == 0) {
                FireMesh.ring(sink, cx, cy, cz, ax, ay, az, r * 0.82, width * 0.5, rise, STEEL_EDGE, 0.75 * fade);
                FireMesh.shell(sink, cx, cy, cz, r * 0.78, DISTORT, 0.0, 0.42 * fade);
            }
        }
    }

    /**
     * Small sparks sprayed out square to the line from the point (a little toward the loser): steel's orange and falling, bare blows'
     * blue-white, Armament's harder and more of them, Ryou's in each side's colour; a fruit side's in its power's colour.
     */
    static void sparks(FireMesh.Sink sink, Clash c, double[] u, double side, double age) {
        double[] b = new double[6];
        FireMesh.basis(u[0], u[1], u[2], b);
        int n = (int) Math.round((10 + 7 * c.power()) * (c.armament() ? 1.3 : 1.0) * (c.outcome() == ClashOutcome.Kind.OVERWHELMING ? 1.4 : 1.0)
            * ClashMight.debris(c.might()) * Math.max(0.35, FireMesh.quality));
        for (int i = 0; i < n; i++) {
            int seed = c.seed() * 31 + i;
            double life = (6.0 + 7.0 * FireMesh.rand(seed, 1)) * (1.0 + 0.4 * c.might());
            if (age > life) {
                continue;
            }
            double a = Math.PI * 2.0 * FireMesh.rand(seed, 2);
            double along = (FireMesh.rand(seed, 3) - 0.5) * 0.5 + side * 0.35;
            double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a) + u[0] * along;
            double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a) + u[1] * along + 0.25;
            double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a) + u[2] * along;
            double ol = Math.max(1.0E-6, Math.sqrt(ox * ox + oy * oy + oz * oz));
            double speed = (0.35 + 0.45 * FireMesh.rand(seed, 4)) * (0.8 + 0.25 * c.power()) * (c.armament() ? 1.25 : 1.0) * (1.0 + 0.6 * c.might());
            double drag = 0.84;
            double went = speed * (1.0 - Math.pow(drag, age)) / (1.0 - drag);
            double now = speed * Math.pow(drag, age);
            double fall = c.steel() ? 0.03 * age * age * 0.5 : 0.0;
            double px = c.x() + ox / ol * went;
            double py = c.y() + oy / ol * went - fall;
            double pz = c.z() + oz / ol * went;
            boolean aSide = (ox * u[0] + oy * u[1] + oz * u[2]) < 0.0 ? true : (i % 2 == 0);
            int rgb = sparkColour(c, aSide);
            double fade = 1.0 - age / life;
            FireMesh.streak(sink, px, py, pz, ox / ol * now, oy / ol * now - (c.steel() ? 0.03 * age : 0.0), oz / ol * now,
                Math.max(0.15, now * 2.6), (c.steel() ? 0.022 : 0.03) * (1.0 + 0.8 * c.might()), rgb, fade);
        }
    }

    static int sparkColour(Clash c, boolean aSide) {
        Attack.Look look = aSide ? c.lookA() : c.lookB();
        if (fruit(look)) {
            return lookColour(look);
        }
        if (c.ryou()) {
            return (aSide ? c.ryouA() : c.ryouB()) & 0xFFFFFF;
        }
        if (c.steel()) {
            return STEEL_SPARK;
        }
        return c.armament() ? 0xB8C8FF : BARE_SPARK;
    }

    /** A power's own colour (its sparks, its fallback ring). */
    public static int lookColour(Attack.Look look) {
        return switch (look) {
            case MAGMA -> 0xFF6A1A;
            case ICE -> 0xBFEFFF;
            case QUAKE -> 0xF2F6FF;
            case LIGHT -> 0xFFE05E;
            case FIRE -> 0xFFA215;
            case AIR -> 0xE2EBF2;
            case STRING -> 0xF4F0FF;
            case MOCHI -> 0xFFF6E8;
            case STEEL -> STEEL_SPARK;
            case PLAIN -> BARE_SPARK;
        };
    }

    /** Dust and stones off the ground under a hard clash: a burst round the point below it, never a line along the floor. */
    static void debris(FireMesh.Sink sink, Clash c, double age) {
        double gx = c.x();
        double gy = c.y() - c.floor();
        double gz = c.z();
        int puffs = c.might() >= ClashMight.HEAVES ? 0 : c.outcome() == ClashOutcome.Kind.OVERWHELMING ? 9 : 6; // (the heaved ground has its own dust)
        double dustLife = 20.0;
        if (age < dustLife) {
            double t = age / dustLife;
            for (int i = 0; i < puffs; i++) {
                double a = Math.PI * 2.0 * (i + FireMesh.rand(c.seed(), 40 + i) * 0.6) / puffs;
                double out = (0.4 + 1.6 * (1.0 - Math.pow(1.0 - t, 2.0))) * (0.8 + 0.3 * c.power());
                double r = 0.35 + 0.55 * t;
                FireMesh.shell(sink, gx + Math.cos(a) * out, gy + 0.25 + 0.3 * t, gz + Math.sin(a) * out, r, DUST, 0.42 * (1.0 - t) * (1.0 - t),
                    0.0);
            }
        }
        double grow = 1.0 + 0.9 * c.might();
        int stones = (int) Math.round((c.outcome() == ClashOutcome.Kind.OVERWHELMING ? 7 : 4) * ClashMight.debris(c.might()) * (1.0 + 0.5 * c.might()));
        for (int i = 0; i < stones; i++) {
            double life = Math.min(life(c), (12.0 + 6.0 * FireMesh.rand(c.seed(), 60 + i)) * (1.0 + 0.6 * c.might()));
            if (age > life) {
                continue;
            }
            double a = Math.PI * 2.0 * FireMesh.rand(c.seed(), 70 + i);
            double v = (0.18 + 0.14 * FireMesh.rand(c.seed(), 80 + i)) * (1.0 + 0.5 * c.might());
            double up = (0.32 + 0.18 * FireMesh.rand(c.seed(), 90 + i)) * (1.0 + 0.45 * c.might());
            double y = gy + 0.2 + up * age - 0.04 * age * age;
            if (y < gy) {
                continue;
            }
            FireMesh.shard(sink, gx + Math.cos(a) * v * age, y, gz + Math.sin(a) * v * age, (0.12 + 0.1 * FireMesh.rand(c.seed(), 100 + i)) * grow,
                age * 0.4, c.seed() + i, stone(c.ground(), i), 1.0 - Math.max(0.0, (age - life * 0.7) / (life * 0.3)));
        }
    }

    /** The colour of the ground's {@code i}th stone. */
    static int stone(int[] ground, int i) {
        return ground == null || ground.length == 0 ? STONE : ground[i % ground.length] & 0xFFFFFF;
    }

    /**
     * The explosion of two great fighters' clash: beams of its light bursting from the point for its first ticks, and the air torn open
     * round it, crescents of pressure racing out through each other (each Ryou's in its own colour).
     */
    static void burst(FireMesh.Sink sink, Clash c, double[] u, double age) {
        double k = Math.min(1.0, (c.might() - BURSTS) / 0.75 + 0.2);
        double size = (0.55 + 0.22 * c.power()) * ClashMight.size(c.might());
        double[] b = new double[6];
        FireMesh.basis(u[0], u[1], u[2], b);
        double beams = 8.0 + 4.0 * k;
        if (age < beams) {
            double f = 1.0 - age / beams;
            int n = 6 + (int) Math.round(8.0 * k);
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2.0 * (i + 0.6 * FireMesh.rand(c.seed(), 200 + i)) / n;
                double lean = (FireMesh.rand(c.seed(), 220 + i) - 0.5) * 0.9;
                double dx = b[0] * Math.cos(a) + b[3] * Math.sin(a) + u[0] * lean;
                double dy = b[1] * Math.cos(a) + b[4] * Math.sin(a) + u[1] * lean;
                double dz = b[2] * Math.cos(a) + b[5] * Math.sin(a) + u[2] * lean;
                double l = Math.max(1.0E-6, Math.sqrt(dx * dx + dy * dy + dz * dz));
                double reach = size * (2.0 + 2.2 * FireMesh.rand(c.seed(), 240 + i)) * Math.min(1.0, (age + 1.0) / 3.0);
                if (dy / l * reach < -0.6 * c.floor()) {
                    continue; // none along the ground nor into it
                }
                int rgb = c.ryou() ? (i % 2 == 0 ? c.ryouA() : c.ryouB()) & 0xFFFFFF : c.steel() ? STEEL_RING : AIR_RING;
                FireMesh.ray(sink, c.x(), c.y(), c.z(), dx / l, dy / l, dz / l, reach, 0.17 * size * f, 0, 0.0, FireMesh.mix(rgb, WHITE, 0.45), 0.85 * f);
            }
        }
        // the air torn open: crescents of pressure racing out through each other, each round its own axis near the line's
        double life = 9.0 + 5.0 * k;
        int crescents = 5 + (int) Math.round(5.0 * k);
        for (int i = 0; i < crescents; i++) {
            double t = (age - 2.2 * FireMesh.rand(c.seed(), 300 + i)) / life;
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double a = Math.PI * 2.0 * FireMesh.rand(c.seed(), 320 + i);
            double lean = 0.25 + 0.55 * FireMesh.rand(c.seed(), 340 + i);
            double ax = u[0] + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * lean;
            double ay = u[1] + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * lean;
            double az = u[2] + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * lean;
            double l = Math.sqrt(ax * ax + ay * ay + az * az);
            double out = 1.0 - Math.pow(1.0 - t, 2.6);
            double r = size * (0.8 + 2.1 * out) * (0.8 + 0.4 * FireMesh.rand(c.seed(), 360 + i));
            // over the ground only: a crescent is centred up and away from it
            double sweep = 1.1 + 1.1 * FireMesh.rand(c.seed(), 380 + i);
            int rgb = c.ryou() && i % 3 != 0 ? FireMesh.mix((i % 2 == 0 ? c.ryouA() : c.ryouB()) & 0xFFFFFF, WHITE, 0.35) : c.steel() ? STEEL_RING : AIR_RING;
            FireMesh.arc(sink, c.x(), c.y(), c.z(), ax / l, ay / l, az / l, r, size * (0.34 - 0.2 * t), up(ax / l, ay / l, az / l) - sweep / 2.0
                + (FireMesh.rand(c.seed(), 400 + i) - 0.5) * 3.0, sweep, 0.12 * r, rgb, 0.95 * Math.pow(1.0 - t, 1.3));
        }
    }

    /** The angle at which {@link FireMesh#arc} round the unit axis ({@code ux}, {@code uy}, {@code uz}) stands highest. */
    static double up(double ux, double uy, double uz) {
        double[] b = new double[6];
        FireMesh.basis(ux, uy, uz, b);
        return Math.atan2(b[4], b[1]);
    }

    /**
     * A fruit side's own power at the clash, on its side of the point ({@code way} -1 A's, 1 B's): its own burst, smaller than the move's
     * own explosion; a body's or a blade's side draws nothing here (the rings and sparks are theirs).
     */
    static void power(FireMesh.Sink sink, Clash c, Attack.Look look, double way, double[] u, double age, int seed) {
        if (!fruit(look)) {
            return;
        }
        double off = 0.35 + 0.08 * c.power();
        double px = c.x() + u[0] * off * way;
        double py = c.y() + u[1] * off * way;
        double pz = c.z() + u[2] * off * way;
        double radius = (0.8 + 0.25 * c.power()) * (1.0 + 0.6 * c.might());
        switch (look) {
            case MAGMA -> magma(sink, px, py, pz, u, way, radius, age, seed);
            case ICE -> com.hexhaki.piece.hie.GlacierArt.blow(sink, px, py, pz, u[0] * way, u[1] * way, u[2] * way, radius * 1.3, 0.6,
                age, seed);
            case QUAKE -> com.hexhaki.piece.gura.QuakeArt.glass(sink, px, py, pz, u[0] * way, u[1] * way, u[2] * way, radius * 1.4, age, seed);
            case LIGHT -> com.hexhaki.piece.pika.LightArt.impact(sink, px, py, pz, radius * 0.9, age, seed);
            case FIRE -> fire(sink, px, py, pz, radius, age, seed);
            case AIR -> air(sink, px, py, pz, u, way, radius, age);
            default -> {
                double t = Math.min(1.0, age / 10.0);
                FireMesh.ring(sink, px, py, pz, u[0], u[1], u[2], radius * (0.4 + 0.8 * t), 0.25, 0.1, lookColour(look), 0.8 * (1.0 - t));
            }
        }
    }

    /** Magma's own: molten lumps flung out on its side, glowing white-hot to red as they cool and fall. */
    static void magma(FireMesh.Sink sink, double x, double y, double z, double[] u, double way, double radius, double age, int seed) {
        double life = 22.0;
        if (age > life) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(u[0], u[1], u[2], b);
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2.0 * FireMesh.rand(seed, 20 + i);
            double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a) + u[0] * way * 0.7;
            double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a) + u[1] * way * 0.7 + 0.5;
            double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a) + u[2] * way * 0.7;
            double ol = Math.sqrt(ox * ox + oy * oy + oz * oz);
            double speed = (0.18 + 0.14 * FireMesh.rand(seed, 30 + i)) * radius;
            double went = speed * (1.0 - Math.pow(0.88, age)) / 0.12;
            double drop = 0.012 * age * age;
            double r = radius * (0.16 + 0.1 * FireMesh.rand(seed, 40 + i)) * (1.0 - 0.4 * age / life);
            double heat = Math.max(0.15, 1.0 - age / (life * 0.8));
            com.hexhaki.piece.magu.MaguArt.lump(sink, x + ox / ol * went, y + oy / ol * went - drop, z + oz / ol * went, r, ox / ol, oy / ol - 0.02 * age,
                oz / ol, 0.5, heat, 1.0 - Math.max(0.0, (age - life * 0.7) / (life * 0.3)), age, seed + i);
        }
        if (age < 8.0) {
            FireMesh.puff(sink, x, y, z, radius * (0.5 + 0.05 * age), u[0] * way, u[1] * way + 0.3, u[2] * way, 0.6, 0.3, 0.9 - age * 0.06, 0.6,
                true, 1.0 - age / 8.0, age, seed);
        }
    }

    /** Fire's own: tongues of flame in the anime's cel bands, flaring out on its side and burning down. */
    static void fire(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        double life = 16.0;
        if (age > life) {
            return;
        }
        double t = age / life;
        for (int i = 0; i < 6; i++) {
            double a = Math.PI * 2.0 * FireMesh.rand(seed, i);
            double e = (FireMesh.rand(seed, 10 + i) - 0.3) * 1.2;
            double vx = Math.cos(a) * Math.cos(e);
            double vy = Math.sin(e) + 0.4;
            double vz = Math.sin(a) * Math.cos(e);
            double out = radius * (0.25 + 0.8 * Math.sqrt(t));
            FireMesh.puff(sink, x + vx * out, y + vy * out, z + vz * out, radius * (0.4 + 0.2 * t), vx, vy, vz, 0.8, 0.35, 0.95 - 0.7 * t, 0.6, true,
                1.0 - t * t, age + i * 3.1, seed + i);
        }
    }

    /** Air's own: crescents of pale wind curling out round its side of the line. */
    static void air(FireMesh.Sink sink, double x, double y, double z, double[] u, double way, double radius, double age) {
        double life = 12.0;
        if (age > life) {
            return;
        }
        double t = age / life;
        for (int i = 0; i < 3; i++) {
            double r = radius * (0.5 + 0.8 * t) * (1.0 + 0.25 * i);
            FireMesh.arc(sink, x + u[0] * way * 0.2 * i, y + u[1] * way * 0.2 * i, z + u[2] * way * 0.2 * i, u[0], u[1], u[2], r, 0.26,
                i * 2.1 + age * 0.3, 2.4, 0.3 * way, FireMesh.AIR[6 - i], 0.95 * (1.0 - t));
        }
    }

    static double[] unit(double x, double y, double z) {
        double l = Math.sqrt(x * x + y * y + z * z);
        return l < 1.0E-6 ? new double[] {1.0, 0.0, 0.0} : new double[] {x / l, y / l, z / l};
    }
}
