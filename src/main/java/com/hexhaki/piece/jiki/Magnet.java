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
package com.hexhaki.piece.jiki;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.jiki.ScrapArt.V;
import com.hexhaki.piece.matter.Matter;
import com.hexhaki.piece.mera.FlameArt;

/**
 * What the Magnet fruit's moves are made of besides the scrap itself: magnetism seen as iron filings show it, lying along the field's own
 * lines, with a violet light running through them; short arcs between pieces of metal; saws, the ball of scrap and the dynamo it unfolds
 * into, the fist on its rocket, the cannon's charge, its beam and its blast; hot sparks where metal bites. Everything is relative to the eye
 * and drawn into the sink of the {@link ScrapArt} it is given, whose loose parts are the metal.
 */
public final class Magnet {
    private Magnet() {
    }

    /** Magnetism's light. */
    public static final Matter FLUX = new Matter(0x160A2E, 0x32126E, 0x5F20C8, 0x8E38F6, 0xB658FF, 0xDA80FF, 0xF3B2FF, 0xFFE4FF, 0xFFFFFF);
    /** Metal cut, ground and burnt; the rocket's flame. */
    public static final Matter HOT = new Matter(0x2A0A05, 0x6E1D08, 0xBC3B10, 0xF26A1C, 0xFF9A32, 0xFFC65A, 0xFFE49A, 0xFFF6DC, 0xFFFFFF);

    static final double TURN = Matter.TURN;
    static final double GOLDEN = Matter.GOLDEN;

    static double rnd(int seed, int i) {
        return Matter.rnd(seed, i);
    }

    // ------------------------------------------------------------------------------------------------------ filings, field lines, arcs

    /** A splinter of iron at (x, y, z) lying along the unit way (dx, dy, dz): dark, one edge of it catching the field's light. */
    static void filing(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double length, double width, double lit, double alpha) {
        double el = Math.sqrt(x * x + y * y + z * z);
        double sx = dy * z - dz * y;
        double sy = dz * x - dx * z;
        double sz = dx * y - dy * x;
        double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (alpha < 0.05 || el < 0.35 || sl < 1.0E-6 || length < el * 0.0035) {
            return;
        }
        double w = Math.max(width, el * 0.0012) / sl;
        double h = length * 0.5;
        int dark = FireMesh.argb(alpha, 0x221C30);
        int steel = FireMesh.argb(alpha, FireMesh.mix(0x4A4460, 0xD9C8FF, Matter.clamp(lit)));
        FireMesh.quad(sink, x - dx * h, y - dy * h, z - dz * h, dark, x + sx * w, y + sy * w, z + sz * w, dark, x + dx * h, y + dy * h, z + dz * h, steel, x - sx * w, y - sy * w, z - sz * w, steel);
    }

    private static final double[] AXES = new double[6];

    /**
     * The field of a magnet at (x, y, z) whose poles lie along (ux, uy, uz): {@code loops} lines, each out of one pole, {@code r} away at its
     * widest and back into the other, light running along them from pole to pole and filings lying in them. {@code alpha} of it all; right
     * before the eye it thins out, its filings first, so a field on the viewer's own arm never covers the view.
     */
    public static void field(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double r, int loops, double time, double alpha, int seed) {
        if (alpha < 0.03 || r < 0.05) {
            return;
        }
        double el = Math.sqrt(x * x + y * y + z * z);
        FireMesh.basis(ux, uy, uz, AXES);
        double ax = AXES[0], ay = AXES[1], az = AXES[2], bx = AXES[3], by = AXES[4], bz = AXES[5];
        int seg = r > el * 0.25 ? 14 : r > el * 0.08 ? 10 : 7;
        int n = Matter.count(loops, Math.max(4, loops / 2));
        double wide = Math.max(0.024 * Math.sqrt(r), el * 0.0026);
        for (int k = 0; k < n; k++) {
            double phi = TURN * k / n + time * 0.012;
            double c = Math.cos(phi);
            double s = Math.sin(phi);
            double ex = ax * c + bx * s, ey = ay * c + by * s, ez = az * c + bz * s;
            double reach = r * (0.72 + 0.28 * rnd(seed, k));
            double px = 0, py = 0, pz = 0, pa = 0;
            for (int i = 0; i <= seg; i++) {
                double th = 0.22 + (Math.PI - 0.44) * i / seg;
                double sn = Math.sin(th);
                double far = reach * sn * sn;
                double out = far * sn, along = far * Math.cos(th);
                double qx = x + ex * out + ux * along, qy = y + ey * out + uy * along, qz = z + ez * out + uz * along;
                double pulse = 0.5 + 0.5 * Math.sin(th * 2.0 - time * 0.34 + k * 2.4);
                double clear = Matter.smooth((Math.sqrt(qx * qx + qy * qy + qz * qz) - 0.7) / 1.8);
                double qa = alpha * (0.16 + 0.84 * pulse * pulse * pulse) * Matter.smooth(sn * 2.2) * (0.3 + 0.7 * clear);
                if (i > 0) {
                    ribbon(sink, FLUX, px, py, pz, qx, qy, qz, wide, 2.4 + 2.8 * pulse, pa, qa);
                    if ((i + k) % 2 == 0 && clear > 0.05) {
                        double lx = qx - px, ly = qy - py, lz = qz - pz;
                        double ll = Math.max(1.0E-6, Math.sqrt(lx * lx + ly * ly + lz * lz));
                        double off = 0.05 * r * (rnd(seed + k, i) - 0.5);
                        filing(sink, qx + ex * off, qy + ey * off + 0.02, qz + ez * off, lx / ll, ly / ll, lz / ll, 0.1 + 0.05 * Math.sqrt(r), 0.016 + 0.004 * r, pulse, Math.min(1.0, alpha * 1.5) * clear);
                    }
                }
                px = qx;
                py = qy;
                pz = qz;
                pa = qa;
            }
        }
    }

    /** A ribbon of light turned to the eye, bright along its middle. */
    static void ribbon(FireMesh.Sink sink, Matter of, double ax, double ay, double az, double bx, double by, double bz, double width, double tone, double from, double to) {
        double dx = bx - ax, dy = by - ay, dz = bz - az;
        double sx = dy * bz - dz * by, sy = dz * bx - dx * bz, sz = dx * by - dy * bx;
        double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (sl < 1.0E-7 || Math.max(from, to) < 0.03) {
            return;
        }
        double w = width / sl;
        int ha = of.light(tone + 1.6, from), hb = of.light(tone + 1.6, to), ea = of.light(tone - 1.4, 0.0), eb = of.light(tone - 1.4, 0.0);
        FireMesh.quad(sink, ax, ay, az, ha, bx, by, bz, hb, bx + sx * w, by + sy * w, bz + sz * w, eb, ax + sx * w, ay + sy * w, az + sz * w, ea);
        FireMesh.quad(sink, ax, ay, az, ha, bx, by, bz, hb, bx - sx * w, by - sy * w, bz - sz * w, eb, ax - sx * w, ay - sy * w, az - sz * w, ea);
    }

    /** A spark jumping from (ax, ay, az) to (bx, by, bz), another path every other tick; {@code jag} how far it strays. */
    public static void arc(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double width, double jag, double time, int seed, double alpha) {
        double dx = bx - ax, dy = by - ay, dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double el = Math.sqrt(bx * bx + by * by + bz * bz);
        if (alpha < 0.04 || len < 1.0E-4 || len < el * 0.01) {
            return;
        }
        int now = seed * 31 + (int) Math.floor(time * 0.5) * 7919;
        int seg = len > el * 0.2 ? 7 : 4;
        double flick = alpha * (0.55 + 0.45 * rnd(now, 40));
        double w = Math.max(width, el * 0.0011);
        double px = ax, py = ay, pz = az;
        for (int i = 1; i <= seg; i++) {
            double u = i / (double) seg;
            double stray = i == seg ? 0.0 : jag * Math.sin(Math.PI * u);
            double qx = ax + dx * u + (rnd(now, i) - 0.5) * stray * 2.0;
            double qy = ay + dy * u + (rnd(now, i + 11) - 0.5) * stray * 2.0;
            double qz = az + dz * u + (rnd(now, i + 23) - 0.5) * stray * 2.0;
            ribbon(sink, FLUX, px, py, pz, qx, qy, qz, w * 3.4, 3.4, flick * 0.4, flick * 0.4);
            ribbon(sink, FLUX, px, py, pz, qx, qy, qz, w, 6.6, flick, flick);
            px = qx;
            py = qy;
            pz = qz;
        }
    }

    /** Hot splinters thrown from (x, y, z) about the unit way (dx, dy, dz), {@code wide} (0 to 1) off it, falling as they cool. */
    public static void grind(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double wide, int most, double speed, double time, double alpha, int seed) {
        FireMesh.basis(dx, dy, dz, AXES);
        int n = Matter.count(most, most / 3);
        for (int i = 0; i < n; i++) {
            double u = (rnd(seed, i) + time * (0.09 + 0.05 * rnd(seed, i + 50))) % 1.0;
            int turn = (int) Math.floor(rnd(seed, i) + time * (0.09 + 0.05 * rnd(seed, i + 50)));
            double a = TURN * rnd(seed + turn * 13, i + 100);
            double off = wide * Math.sqrt(rnd(seed + turn * 17, i + 150));
            double c = Math.cos(a) * off, s = Math.sin(a) * off;
            double wx = dx + AXES[0] * c + AXES[3] * s, wy = dy + AXES[1] * c + AXES[4] * s, wz = dz + AXES[2] * c + AXES[5] * s;
            double go = speed * (0.6 + 0.8 * rnd(seed, i + 200));
            double t0 = Math.max(0.0, u - 0.16), fall = 0.55 * speed;
            HOT.streak(sink, x + wx * go * t0, y + wy * go * t0 - fall * t0 * t0, z + wz * go * t0, x + wx * go * u, y + wy * go * u - fall * u * u, z + wz * go * u, 0.045 * (1.0 - 0.5 * u),
                7.0 - 3.4 * u, alpha * (1.0 - u * u));
        }
    }

    // ------------------------------------------------------------------------------------------------------ Saw Barrage

    /**
     * A saw at {@code at} flying along {@code f} ({@code speed} blocks a tick), its disc banked by {@code bank} radians: spinning too fast for
     * its teeth to be told, the air it has cut closing behind it, a line of filings drawn after it.
     */
    public static void saw(ScrapArt metal, V at, V f, double speed, double bank, double time, double age, double alpha, int seed) {
        FireMesh.Sink sink = metal.sink();
        V side = f.cross(ScrapArt.UP);
        side = side.dot(side) < 1.0E-6 ? ScrapArt.X : side.unit();
        V up = side.cross(f).unit();
        V flat = side.mul(Math.cos(bank)).add(up, Math.sin(bank));
        V axis = f.cross(flat).unit();
        double a = time * 1.9 + seed;
        metal.part(0, at, ScrapArt.circ(flat, f, a), ScrapArt.circ(flat, f, a + Math.PI / 2.0), axis, 0.5);
        HOT.front(sink, at.x(), at.y(), at.z(), axis.x(), axis.y(), axis.z(), 0.5, 0.11, 0.0, 0.62 * alpha, time * 2.0, seed);
        FLUX.flare(sink, at.x(), at.y(), at.z(), 0.62, 4.0, 0.5 * alpha);
        double tail = Math.min(age, 2.4) * speed;
        for (int k = -1; k <= 1; k += 2) {
            double sx = at.x() + flat.x() * 0.46 * k, sy = at.y() + flat.y() * 0.46 * k, sz = at.z() + flat.z() * 0.46 * k;
            FLUX.streak(sink, sx - f.x() * tail, sy - f.y() * tail, sz - f.z() * tail, sx, sy, sz, 0.09, 5.4, 0.85 * alpha);
        }
        for (int i = 0; i < 6; i++) {
            double back = 0.7 + tail * (i + rnd(seed, i)) / 6.0;
            if (back > tail) {
                break;
            }
            double w = 0.3 * (rnd(seed + i, 7) - 0.5) + 0.12 * Math.sin(time * 0.9 + i * 2.0);
            filing(sink, at.x() - f.x() * back + flat.x() * w, at.y() - f.y() * back + flat.y() * w, at.z() - f.z() * back + flat.z() * w, f.x(), f.y(), f.z(), 0.24, 0.025, 1.0 - back / 5.0, alpha);
        }
    }

    /** A saw biting into what stopped it: hot sparks thrown back out along {@code out}. */
    public static void bite(ScrapArt metal, V at, V out, double time, int seed) {
        grind(metal.sink(), at.x(), at.y(), at.z(), out.x(), out.y() + 0.25, out.z(), 0.8, 22, 1.7, time, 0.95, seed);
        HOT.flare(metal.sink(), at.x(), at.y(), at.z(), 0.5 + 0.14 * Math.sin(time * 2.7), 5.0, 0.7);
    }

    public static final int CUT_LIFE = 11;

    /** Somebody cut by a saw going along {@code f}: the edge's own arc of light across them, gone at once, and hot sparks after it. */
    public static void cut(FireMesh.Sink sink, V o, V f, double age, int seed) {
        double u = age / CUT_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        V side = f.cross(ScrapArt.UP);
        side = side.dot(side) < 1.0E-6 ? ScrapArt.X : side.unit();
        double lean = 0.5 * (rnd(seed, 1) - 0.5);
        V over = side.add(ScrapArt.UP, lean).unit();
        double open = Matter.ease(u * 2.2), gone = 1.0 - Matter.smooth((u - 0.2) / 0.55);
        V last = null;
        for (int i = 0; i <= 10; i++) {
            double a = (i / 10.0 - 0.5) * 2.5 * open;
            V p = o.add(over, 0.95 * Math.sin(a)).add(f, 0.62 * (Math.cos(a) - 0.6));
            if (last != null) {
                double thin = 1.0 - Math.abs(i - 5.5) / 5.5;
                ribbon(sink, FLUX, last.x(), last.y(), last.z(), p.x(), p.y(), p.z(), 0.03 + 0.12 * thin, 6.4, gone, gone);
            }
            last = p;
        }
        HOT.sparks(sink, o.x() + f.x() * 0.2, o.y(), o.z() + f.z() * 0.2, 12, 1.0, 0.7, age, CUT_LIFE, 0.12, seed);
        FLUX.flare(sink, o.x(), o.y(), o.z(), 0.8, 5.0, 0.65 * (1.0 - Matter.smooth(u * 2.4)));
    }

    // ------------------------------------------------------------------------------------------------------ Scrap Dynamo

    /** The ball of scrap in the air, {@code way} its step: its pieces hugging the core, arcs between them, filings streaming after it. */
    public static void ball(ScrapArt metal, V at, V way, double time, double age, int seed) {
        FireMesh.Sink sink = metal.sink();
        V x = ScrapArt.circ(ScrapArt.X, ScrapArt.Z, time * 0.4);
        V y = ScrapArt.circ(ScrapArt.UP, ScrapArt.circ(ScrapArt.X, ScrapArt.Z, time * 0.4 + Math.PI / 2.0), time * 0.31);
        V z = x.cross(y);
        FLUX.flare(sink, at.x(), at.y(), at.z(), 1.5, 3.6, 0.6);
        metal.part(1, at, x, y, z, 0.7);
        V before = null;
        for (int i = 0; i < 5; i++) {
            V p = at.add(ScrapArt.circ(x, i % 2 == 0 ? y : z, i * 1.26 + time * 0.2), 0.7);
            metal.part(2 + i, p, y, x, z, 0.16);
            if (before != null) {
                arc(sink, before.x(), before.y(), before.z(), p.x(), p.y(), p.z(), 0.016, 0.2, time, seed + i, 0.9);
            }
            before = p;
        }
        double tail = Math.min(age, 3.0);
        for (int i = 0; i < 9; i++) {
            double back = tail * (i + 0.6) / 9.0;
            double a = i * GOLDEN + time * 0.25;
            V p = at.add(way, -back).add(ScrapArt.circ(x, z, a), 0.35 * (1.0 - 0.6 * back / 3.0));
            V l = way.unit();
            filing(sink, p.x(), p.y(), p.z(), l.x(), l.y(), l.z(), 0.3, 0.03, 0.8 - 0.2 * back, 1.0 - back / 3.4);
        }
        FLUX.streak(sink, at.x() - way.x() * tail, at.y() - way.y() * tail, at.z() - way.z() * tail, at.x(), at.y(), at.z(), 0.5, 4.6, 0.5);
    }

    /** How many splinters stand up on the dynamo's floor; {@link #stand} has the place of each. */
    public static final int STAND = 72;

    /** Where splinter {@code i} stands about the dynamo: {x, z}, its field {@code r} across (rows closing on the rim, as filings lie). */
    public static double[] stand(int i, double r) {
        double far = r * (i < 30 ? 0.985 : 0.3 + 0.6 * Math.sqrt(rnd(5, i)));
        double a = i < 30 ? TURN * i / 30.0 : i * GOLDEN;
        return new double[] {Math.cos(a) * far, Math.sin(a) * far};
    }

    /** How high the dynamo's core hangs over the ground. */
    public static final double CORE = 1.35;

    /**
     * The dynamo {@code t} ticks after the scrap came down at {@code foot}: its core turning in the air, scrap riding three tilted rings
     * round it, the field standing out {@code r} blocks round, the splinters of iron on the ground on end ({@code floors}: how high the ground is
     * under each of {@link #STAND}, from {@code foot}; NaN none). A pulse runs out every {@link ForgeClock#PULSE} ticks. {@code left} (1 to 0) lets it all fall;
     * {@code drawn} (0 to 1) is how far it has all been drawn in to the core.
     */
    public static void dynamo(ScrapArt metal, V foot, double r, double t, double left, double drawn, double[] floors, int seed) {
        FireMesh.Sink sink = metal.sink();
        double open = Matter.ease((t + 1.0) / 9.0) * left, ball = 0.65 + 0.35 * open; // (its core is the ball that came down)
        if (open < 0.02) {
            return;
        }
        double in = 1.0 - drawn * drawn;
        double shake = 0.09 * drawn;
        V core = foot.add(ScrapArt.UP, (0.3 + (CORE - 0.3) * Matter.ease(t / 7.0)) * (0.35 + 0.65 * left) + 0.07 * Math.sin(t * 0.21)).add(new V(Math.sin(t * 5.1), Math.sin(t * 6.3), Math.cos(t * 4.7)), shake);
        double beat = t % ForgeClock.PULSE;
        double hit = Math.exp(-beat * 0.45);
        double a = t * (0.13 + 0.5 * drawn);
        V x = ScrapArt.circ(ScrapArt.X, ScrapArt.Z, a), z = ScrapArt.circ(ScrapArt.X, ScrapArt.Z, a + Math.PI / 2.0);
        V tip = ScrapArt.UP.add(x, 0.22).unit();
        V tx = tip.cross(z).unit();
        FLUX.flare(sink, core.x(), core.y(), core.z(), (1.5 + 0.5 * hit + 1.2 * drawn) * open, 3.8 + 1.4 * drawn, 0.7 * open);
        metal.part(1, core, tx, tip, tx.cross(tip), (0.72 + 0.05 * hit) * ball);
        // the field standing out round the core
        field(sink, core.x(), core.y(), core.z(), tip.x(), tip.y(), tip.z(), r * open * (0.12 + 0.88 * in) * (1.0 + 0.03 * hit), 16, t, (0.6 + 0.35 * hit) * open, seed);
        // the scrap on its three rings, sparks jumping between them and the core
        int n = Matter.count(18, 9);
        double jump = 0.5 + 0.5 * hit;
        for (int i = 0; i < n; i++) {
            int ring = i % 3;
            double far = r * (0.34 + 0.22 * ring) * open * in + 0.5 * (1.0 - in);
            double b = i * TURN / n * 1.0 + t * (0.11 - 0.025 * ring) * (ring == 1 ? -1.0 : 1.0) * (1.0 + 2.0 * drawn);
            double tilt = 0.34 * Math.sin(b + ring * 2.1 + seed);
            V p = core.add(new V(Math.cos(b) * far, far * tilt * 0.8 + 0.12 * Math.sin(t * 0.3 + i), Math.sin(b) * far));
            V px = ScrapArt.circ(ScrapArt.X, ScrapArt.Z, b + t * 0.1), py = ScrapArt.circ(ScrapArt.UP, px, t * 0.16 + i);
            metal.part(2 + i % 9, p, px, py, px.cross(py), (0.17 + 0.17 * rnd(seed, i)) * open);
            if (i % 3 == 0) {
                arc(sink, core.x(), core.y(), core.z(), p.x(), p.y(), p.z(), 0.022, 0.5, t, seed + i, jump * open);
            } else if (i % 3 == 1 && beat < 5.0) {
                double down = foot.y() - p.y();
                arc(sink, p.x(), p.y(), p.z(), p.x() + 0.3 * Math.sin(i), p.y() + down, p.z() + 0.3 * Math.cos(i), 0.016, 0.3, t, seed + i, hit * open);
            }
        }
        // a pulse running out through the air to the field's edge
        double run = beat / 8.0;
        if (run < 1.0 && t > ForgeClock.PULSE * 0.5 && drawn <= 0.0) {
            FLUX.front(sink, core.x(), core.y(), core.z(), tip.x(), tip.y(), tip.z(), 0.5 + (r - 0.5) * Matter.ease(run), 0.55, 0.3, 0.7 * (1.0 - run) * open, t, seed);
        }
        // the iron in the ground on end, leaning to the core
        for (int i = 0; floors != null && i < STAND; i++) {
            if (Double.isNaN(floors[i]) || i % 2 == 1 && FireMesh.quality < 0.6) {
                continue;
            }
            double[] at = stand(i, r);
            double far = Math.sqrt(at[0] * at[0] + at[1] * at[1]);
            double rise = Matter.smooth((open * (r + 1.0) - far) / 1.0) * in;
            double wave = Math.max(0.0, 1.0 - Math.abs(far - r * Matter.ease(run)) / 0.9);
            double tall = (0.2 + 0.2 * rnd(seed, i) + 0.16 * wave) * rise;
            if (tall < 0.03) {
                continue;
            }
            double lean = -0.34 - 0.5 * drawn + 0.1 * Math.sin(t * 0.7 + i);
            double dx = at[0] / far * lean, dz = at[1] / far * lean, dl = Math.sqrt(1.0 + lean * lean);
            filing(sink, foot.x() + at[0] + dx * tall * 0.5, foot.y() + floors[i] + tall * 0.5, foot.z() + at[1] + dz * tall * 0.5, dx / dl, 1.0 / dl, dz / dl, tall, 0.034, 0.25 + 0.75 * wave, 1.0);
        }
    }

    /** The dynamo striking somebody: sparks jumping from its core at {@code o} into them at {@code to}. */
    public static void zap(FireMesh.Sink sink, V o, V to, double age, double life, int seed) {
        double u = age / life;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        for (int k = 0; k < 2; k++) {
            arc(sink, o.x(), o.y(), o.z(), to.x(), to.y(), to.z(), 0.045 - 0.02 * k, 0.45 + 0.3 * k, age * 1.4 + k, seed + k * 5, 1.0 - u);
        }
        FLUX.flare(sink, to.x(), to.y(), to.z(), 0.9, 5.6, 0.9 * (1.0 - Matter.smooth(u * 1.6)));
        FLUX.sparks(sink, to.x(), to.y(), to.z(), 8, 0.9, 0.9, age, life, 0.1, seed);
    }

    // ------------------------------------------------------------------------------------------------------ Rocket Fist

    /** The rocket's flame out of {@code o} along {@code out}: tongues of fire streaming off the nozzle's rim round a white-hot spike, its shocks standing in it. */
    public static void jet(FireMesh.Sink sink, V o, V out, double width, double length, double time, int seed, double alpha) {
        double el = Math.sqrt(o.dot(o));
        double len = length * (1.0 + 0.1 * Math.sin(time * 2.3 + seed) + 0.07 * Math.sin(time * 4.9 + seed * 2.0));
        FireMesh.basis(out.x(), out.y(), out.z(), AXES);
        double ax = AXES[0], ay = AXES[1], az = AXES[2], bx = AXES[3], by = AXES[4], bz = AXES[5];
        int n = el > length * 14.0 ? 2 : Matter.count(length > 1.5 ? 6 : 4, 3);
        for (int i = 0; i < n; i++) {
            double a = TURN * i / n + seed + time * 0.21;
            double c = Math.cos(a), s = Math.sin(a), r = width * 0.5;
            double dx = ax * c + bx * s, dy = ay * c + by * s, dz = az * c + bz * s;
            FlameArt.lick(sink, o.x() + dx * r, o.y() + dy * r, o.z() + dz * r, out.x() + dx * 0.13, out.y() + dy * 0.13, out.z() + dz * 0.13, len * (0.72 + 0.4 * rnd(seed, i)), width * 1.7,
                0.92 * alpha, 0.9, 0.0, time * 3.1 + i * 2.0, seed + i);
        }
        FlameArt.lick(sink, o.x(), o.y(), o.z(), out.x(), out.y(), out.z(), len * 1.12, width * 2.1, alpha, 1.0, 0.0, time * 3.4, seed + 17);
        // the spike of it, white-hot
        int sides = length > el * 0.12 ? 8 : 5;
        int base = HOT.light(8.0, alpha), waist = HOT.light(7.2, 0.9 * alpha), end = HOT.light(5.4, 0.0);
        double w = width * 0.62, k = len * 0.14, l = len * 0.62, m = w * 1.12;
        double mx = o.x() + out.x() * k, my = o.y() + out.y() * k, mz = o.z() + out.z() * k;
        double ex = o.x() + out.x() * l, ey = o.y() + out.y() * l, ez = o.z() + out.z() * l;
        double px = 0, py = 0, pz = 0;
        for (int i = 0; i <= sides; i++) {
            double a = TURN * i / sides;
            double c = Math.cos(a), s = Math.sin(a);
            double qx = ax * c + bx * s, qy = ay * c + by * s, qz = az * c + bz * s;
            if (i > 0) {
                FireMesh.quad(sink, o.x() + px * w, o.y() + py * w, o.z() + pz * w, base, o.x() + qx * w, o.y() + qy * w, o.z() + qz * w, base, mx + qx * m, my + qy * m, mz + qz * m, waist,
                    mx + px * m, my + py * m, mz + pz * m, waist);
                FireMesh.quad(sink, mx + px * m, my + py * m, mz + pz * m, waist, mx + qx * m, my + qy * m, mz + qz * m, waist, ex, ey, ez, end, ex, ey, ez, end);
            }
            px = qx;
            py = qy;
            pz = qz;
        }
        for (int i = 0; i < 3; i++) {
            double at = len * (0.12 + 0.17 * i);
            HOT.flare(sink, o.x() + out.x() * at, o.y() + out.y() * at, o.z() + out.z() * at, width * (1.5 - 0.35 * i), 6.6, 0.7 * alpha);
        }
        int most = Matter.count(9, 3);
        for (int i = 0; i < most; i++) {
            double u = (rnd(seed, i) + time * 0.13) % 1.0, a = i * GOLDEN + seed;
            double c = Math.cos(a) * width * (0.5 + 1.6 * u), s = Math.sin(a) * width * (0.5 + 1.6 * u);
            double k0 = len * (0.35 + 1.1 * u), k1 = k0 + 0.16 * len;
            double sx = o.x() + ax * c + bx * s, sy = o.y() + ay * c + by * s, sz = o.z() + az * c + bz * s;
            HOT.streak(sink, sx + out.x() * k0, sy + out.y() * k0, sz + out.z() * k0, sx + out.x() * k1, sy + out.y() * k1, sz + out.z() * k1, width * 0.2, 5.4, alpha * (1.0 - u));
        }
    }

    /**
     * The scrap fist in the air at {@code at}, its knuckles along {@code f}: on its rocket ({@code home} false), the air bowed before it; or
     * drawn home by the wrist ({@code home}), the field pulling at it, wide about it when it has shut on somebody ({@code held}). {@code hand}: where the arm it belongs to ends; bits of scrap hang between the two.
     */
    public static void fist(ScrapArt metal, V at, V f, V hand, boolean home, boolean held, double time, double age, int seed) {
        FireMesh.Sink sink = metal.sink();
        V side = f.cross(ScrapArt.UP);
        side = side.dot(side) < 1.0E-6 ? ScrapArt.X : side.unit();
        V up = side.cross(f).unit();
        double roll = home ? 0.25 * Math.sin(time * 0.6) : time * 0.38;
        V x = ScrapArt.circ(side, up, roll), y = ScrapArt.circ(side, up, roll + Math.PI / 2.0);
        metal.arm(at, x, y, f, false, 5, 10, 0, 0, 2.3, true);
        V wrist = at.add(f, -0.75);
        if (home) {
            FLUX.flare(sink, wrist.x(), wrist.y(), wrist.z(), 1.1, 4.6, 0.8);
            field(sink, wrist.x(), wrist.y(), wrist.z(), f.x(), f.y(), f.z(), held ? 2.4 : 1.5, held ? 14 : 9, time, 0.85, seed);
        } else {
            double run = Math.min(1.0, (age + 0.35) / 3.0); // (no longer than the way it has flown, so it never burns back through its user)
            jet(sink, wrist, f.mul(-1.0), 0.34, 3.2 * run, time, seed, 1.0);
            FLUX.front(sink, at.x() + f.x() * 0.75, at.y() + f.y() * 0.75, at.z() + f.z() * 0.75, f.x(), f.y(), f.z(), 0.95, 0.5, 1.5 * run, 0.75, time, seed);
            FLUX.front(sink, at.x() + f.x() * 0.1, at.y() + f.y() * 0.1, at.z() + f.z() * 0.1, f.x(), f.y(), f.z(), 1.35, 0.42, 2.2 * run, 0.4 * run, time, seed + 3);
        }
        // the magnetism that holds it to its arm: scrap strung out between them, sparks jumping from piece to piece
        V line = hand.add(at, -1.0);
        double far = Math.sqrt(line.dot(line));
        int n = (int) Math.max(0, Math.min(9, far / 2.6));
        V last = wrist;
        for (int i = 1; i <= n; i++) {
            double u = (i - 0.25 + 0.2 * Math.sin(time * 0.5 + i)) / (n + 0.5);
            V p = wrist.add(line, u).add(ScrapArt.circ(side, up, i * GOLDEN + time * 0.17), 0.22);
            V px = ScrapArt.circ(side, f, time * 0.3 + i), py = ScrapArt.circ(up, px, time * 0.21 + i);
            metal.part(2 + (i + seed & 7), p, px, py, px.cross(py), 0.15 + 0.07 * rnd(seed, i));
            if (i % 2 == 1 || far < 9.0) {
                arc(sink, last.x(), last.y(), last.z(), p.x(), p.y(), p.z(), 0.014, 0.25, time, seed + i, 0.75);
            }
            last = p;
        }
    }

    public static final int SLAM_LIFE = 14;

    /** Iron driven into somebody at {@code o} along {@code f}, {@code size} blocks of it: two waves of shock one behind the other, light, hot sparks thrown on. */
    public static void slam(FireMesh.Sink sink, V o, V f, double size, double age, int seed) {
        double u = age / SLAM_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        for (int k = 0; k < 2; k++) {
            double v = Matter.clamp((age - 1.6 * k) / (SLAM_LIFE - 2.0 - 2.0 * k));
            if (v > 0.0 && v < 1.0) {
                double back = k == 0 ? 0.15 : -0.35;
                (k == 0 ? FLUX : HOT).front(sink, o.x() + f.x() * back, o.y() + f.y() * back, o.z() + f.z() * back, f.x(), f.y(), f.z(), size * (0.4 + (1.9 - 0.7 * k) * Matter.ease(v)),
                    size * 0.42 * (1.0 - 0.6 * v), k == 0 ? 1.1 : -0.9, 1.0 - v * v, age, seed + k);
            }
        }
        double flash = 1.0 - Matter.smooth(u * 2.6);
        FLUX.flare(sink, o.x(), o.y(), o.z(), size * 1.7, 5.6, flash);
        HOT.billow(sink, o.x(), o.y(), o.z(), size * (0.3 + 0.55 * Matter.ease(u * 1.6)), 2.0, 1.0 - 0.9 * u, 0.95 * (1.0 - u), u * 1.1, age, seed);
        HOT.sparks(sink, o.x(), o.y(), o.z(), 18, 2.2 * size, 0.8, age, SLAM_LIFE, 0.15, seed);
    }

    public static final int TURNED_LIFE = 10;

    /** A shot turned back, or a blade pushed off, at {@code o}: the field buckling round it ({@code f} the way it is sent). */
    public static void turned(FireMesh.Sink sink, V o, V f, double age, int seed) {
        double u = age / TURNED_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        double open = Matter.ease(u);
        field(sink, o.x(), o.y(), o.z(), f.x(), f.y(), f.z(), 0.4 + 1.0 * open, 8, age * 2.0, 1.0 - u, seed);
        FLUX.front(sink, o.x(), o.y(), o.z(), f.x(), f.y(), f.z(), 0.2 + 0.9 * open, 0.26, 0.8, 0.9 * (1.0 - u), age, seed);
        FLUX.flare(sink, o.x(), o.y(), o.z(), 0.6, 6.0, 1.0 - Matter.smooth(u * 2.0));
    }

    // ------------------------------------------------------------------------------------------------------ Damned Punk

    /**
     * The charge in the cannon's mouth at {@code o}, {@code r} across, the barrel along {@code f}, {@code full} (0 to 1) of its strength: a knot of light
     * with the field standing round it, iron and light drawn in from ahead, a wave closing on it again and again.
     */
    public static void charge(FireMesh.Sink sink, V o, V f, double r, double time, double full, int seed) {
        if (r < 0.01) {
            return;
        }
        FLUX.flare(sink, o.x(), o.y(), o.z(), r * (3.6 + 0.4 * Math.sin(time * 1.1)), 4.4, 0.75);
        FLUX.billow(sink, o.x(), o.y(), o.z(), r, 3.6, 0.65 + 0.35 * full, 1.0, 0.0, time * 2.0, seed);
        field(sink, o.x(), o.y(), o.z(), f.x(), f.y(), f.z(), r * (2.4 + 0.8 * full), 8, time * 1.6, 0.75, seed);
        FireMesh.basis(f.x(), f.y(), f.z(), AXES);
        double ax = AXES[0], ay = AXES[1], az = AXES[2], bx = AXES[3], by = AXES[4], bz = AXES[5];
        int n = Matter.count(16, 7);
        for (int i = 0; i < n; i++) {
            double u = 1.0 - (rnd(seed, i) + time * (0.05 + 0.03 * full)) % 1.0;
            double a = i * GOLDEN, wide = 0.25 + 0.75 * rnd(seed, i + 40);
            double c = Math.cos(a) * wide, s = Math.sin(a) * wide;
            double wx = f.x() + ax * c + bx * s, wy = f.y() + ay * c + by * s, wz = f.z() + az * c + bz * s;
            double wl = Math.sqrt(wx * wx + wy * wy + wz * wz);
            double far = r * (1.0 + 7.0 * u * u), tail = far + r * 1.5 * u;
            double shine = Matter.smooth((1.0 - u) * 4.0) * Matter.smooth(u * 6.0);
            if (i % 2 == 0) {
                FLUX.streak(sink, o.x() + wx / wl * tail, o.y() + wy / wl * tail, o.z() + wz / wl * tail, o.x() + wx / wl * far, o.y() + wy / wl * far, o.z() + wz / wl * far, r * 0.16, 6.0, shine);
            } else {
                filing(sink, o.x() + wx / wl * far, o.y() + wy / wl * far, o.z() + wz / wl * far, wx / wl, wy / wl, wz / wl, r * 0.6, r * 0.07, 1.0 - u, shine);
            }
        }
        double close = 1.0 - time * 0.09 % 1.0;
        FLUX.front(sink, o.x() + f.x() * r * 1.6 * close, o.y() + f.y() * r * 1.6 * close, o.z() + f.z() * r * 1.6 * close, f.x(), f.y(), f.z(), r * (0.7 + 2.6 * close), r * 0.4, 0.4, 0.7 * (1.0 - close), time, seed);
    }

    private static final double[] TUBE = new double[3 * 13];
    private static final int[] TUBE_LIT = new int[13];

    /** One skin of the beam from {@code o} along {@code f}: {@code w} across; {@code heart}: solid where it is looked through, else bright at its outline. */
    private static void skin(FireMesh.Sink sink, V o, V f, double len, double w, boolean heart, boolean blunt, double time, double alpha, int seed) {
        FireMesh.basis(f.x(), f.y(), f.z(), AXES);
        double ax = AXES[0], ay = AXES[1], az = AXES[2], bx = AXES[3], by = AXES[4], bz = AXES[5];
        int rings = Math.max(5, Math.min(26, (int) Math.ceil(len / (w * 1.5))));
        double[] now = new double[TUBE.length];
        int[] lit = new int[TUBE_LIT.length];
        for (int j = 0; j <= rings; j++) {
            double u = j / (double) rings;
            double k = len * u * (0.35 + 0.65 * u); // (closer rings near the muzzle, where it is seen from close by)
            double x = o.x() + f.x() * k, y = o.y() + f.y() * k, z = o.z() + f.z() * k;
            double el = Math.max(0.5, Math.sqrt(x * x + y * y + z * z));
            double open = 0.55 + 0.45 * Matter.smooth(k / (w * 2.5));
            double end = blunt ? 1.0 : Matter.smooth((len - k) / (w * 3.0 + 1.0E-3));
            double throb = 1.0 + 0.06 * Math.sin(k * 1.3 - time * 1.9);
            for (int i = 0; i <= 12; i++) {
                double a = TURN * (i % 12) / 12.0;
                double c = Math.cos(a), s = Math.sin(a);
                double nx = ax * c + bx * s, ny = ay * c + by * s, nz = az * c + bz * s;
                double rough = FireMesh.noise(c * 1.4 + seed, s * 1.4, k * 0.55 - time * 0.85, seed);
                double r = w * open * throb * (0.05 + 0.95 * end) * (1.0 + (heart ? 0.12 : 0.2) * rough);
                double px = x + nx * r, py = y + ny * r, pz = z + nz * r;
                double pl = Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
                double face = Math.abs(nx * px + ny * py + nz * pz) / pl;
                double edge = 1.0 - Math.min(1.0, face);
                now[i * 3] = px;
                now[i * 3 + 1] = py;
                now[i * 3 + 2] = pz;
                double near = Matter.smooth((el - 0.6) / 1.6); // (never a wall of light before the eye that fires it)
                lit[i] = heart ? FLUX.light(7.9 - 1.8 * edge + 0.5 * rough, alpha * Matter.smooth(face * 2.6)) : FLUX.light(3.4 + 2.2 * edge + 1.2 * rough, alpha * (0.1 + 0.62 * edge * edge + 0.24 * Math.max(0.0, rough)) * near);
            }
            if (j > 0) {
                for (int i = 0; i < 12; i++) {
                    int p = i * 3;
                    FireMesh.quad(sink, TUBE[p], TUBE[p + 1], TUBE[p + 2], TUBE_LIT[i], TUBE[p + 3], TUBE[p + 4], TUBE[p + 5], TUBE_LIT[i + 1], now[p + 3], now[p + 4], now[p + 5], lit[i + 1], now[p], now[p + 1],
                        now[p + 2], lit[i]);
                }
            }
            System.arraycopy(now, 0, TUBE, 0, now.length);
            System.arraycopy(lit, 0, TUBE_LIT, 0, lit.length);
        }
    }

    /**
     * The beam {@code t} ticks into it, from the cannon's mouth {@code o} along {@code f}, {@code len} long and {@code w} across, {@code stopped} by something
     * there or not: a white heart in a violet skin, the field's waves running down it one after another as down a rail, arcs crawling over it,
     * scrap and filings torn along; where it is stopped, it splashes back in light and hot sparks. {@code left} (1 to 0) as it ends.
     */
    public static void beam(ScrapArt metal, V o, V f, double len, double w, boolean stopped, double t, double left, int seed) {
        FireMesh.Sink sink = metal.sink();
        double thick = w * (0.4 + 0.6 * Matter.ease(t / 5.0)) * (0.25 + 0.75 * left);
        double alpha = Matter.smooth(left * 2.0);
        if (len < 0.1 || alpha < 0.03) {
            return;
        }
        skin(sink, o, f, len, thick * 0.46, true, stopped, t, alpha, seed);
        skin(sink, o, f, len, thick, false, stopped, t, alpha, seed + 5);
        // (its glare dimmed for an eye right by it: the wearer sees down the barrel, not a wall of light)
        FLUX.flare(sink, o.x(), o.y(), o.z(), thick * 2.3 * (1.0 + 0.1 * Math.sin(t * 2.1)), 5.4, alpha * (0.25 + 0.6 * Matter.clamp((Math.sqrt(o.dot(o)) - 1.5) / 3.0)));
        int waves = Matter.count(9, 5);
        for (int i = 0; i < waves; i++) {
            double u = ((i + 0.5) / waves + t * 0.055) % 1.0;
            double k = len * u;
            FLUX.front(sink, o.x() + f.x() * k, o.y() + f.y() * k, o.z() + f.z() * k, f.x(), f.y(), f.z(), thick * (1.12 + 0.35 * u), thick * 0.4, 0.9, 0.7 * alpha * Matter.smooth(k / 2.0) * Matter.smooth((1.0 - u) * 6.0),
                t, seed + i);
        }
        FireMesh.basis(f.x(), f.y(), f.z(), AXES);
        V side = new V(AXES[0], AXES[1], AXES[2]), up = new V(AXES[3], AXES[4], AXES[5]);
        int arcs = Matter.count(7, 3);
        for (int i = 0; i < arcs; i++) {
            int now = seed + i * 57 + (int) Math.floor(t * 0.5) * 131;
            double k = len * rnd(now, 1), a = TURN * rnd(now, 2), b = a + 1.6 * (rnd(now, 3) - 0.5), k1 = Math.min(len, k + 1.5 + 3.0 * rnd(now, 4));
            V p = o.add(f, k).add(ScrapArt.circ(side, up, a), thick * 1.1), q = o.add(f, k1).add(ScrapArt.circ(side, up, b), thick * 1.25);
            arc(sink, p.x(), p.y(), p.z(), q.x(), q.y(), q.z(), 0.03, 0.55 * thick, t, now, alpha);
        }
        int bits = Matter.count(16, 6);
        for (int i = 0; i < bits; i++) {
            double u = (rnd(seed, i) + t * (0.035 + 0.03 * rnd(seed, i + 60))) % 1.0;
            double a = i * GOLDEN + 0.6 * Math.sin(t * 0.1 + i);
            V p = o.add(f, len * u).add(ScrapArt.circ(side, up, a), thick * (1.1 + 0.6 * rnd(seed, i + 90)) * Matter.smooth(u * 7.0));
            V x = ScrapArt.circ(side, f, t * 0.4 + i), y = ScrapArt.circ(up, x, t * 0.3 + i);
            if (i % 2 == 0) {
                metal.part(2 + i / 2 % 9, p, x, y, x.cross(y), 0.17 * Math.sin(Math.PI * u) * alpha);
            }
            double back = 0.9 + thick;
            filing(sink, p.x() - f.x() * back, p.y() - f.y() * back, p.z() - f.z() * back, f.x(), f.y(), f.z(), 0.7, 0.03, 0.9, alpha * Math.sin(Math.PI * u));
        }
        if (stopped) {
            V hit = o.add(f, len);
            V back = f.mul(-1.0);
            FLUX.flare(sink, hit.x(), hit.y(), hit.z(), thick * (2.6 + 0.3 * Math.sin(t * 1.7)), 6.2, 0.95 * alpha);
            FLUX.front(sink, hit.x() + back.x() * 0.2, hit.y() + back.y() * 0.2, hit.z() + back.z() * 0.2, back.x(), back.y(), back.z(), thick * (1.2 + 1.6 * (t * 0.16 % 1.0)), thick * 0.5, 0.8,
                alpha * (1.0 - t * 0.16 % 1.0), t, seed);
            grind(sink, hit.x(), hit.y(), hit.z(), back.x(), back.y() + 0.2, back.z(), 1.3, 26, 2.4 + 1.6 * thick, t, alpha, seed);
        }
    }

    /** How long a blast of the field's lasts: the dynamo's, and Damned Punk's. */
    public static final int CRUSH_LIFE = 26, BLAST_LIFE = 48;

    /**
     * A blast of the field's, {@code r} blocks out from {@code o}: everything drawn in for the blink of an eye, then a white knot of light that swells
     * into rolling violet, its shock running out ahead of it round and along the ground, the field's own lines standing through it and falling away, and the
     * scrap thrown out of it hanging in the air before it drops.
     */
    public static void blast(ScrapArt metal, V o, double r, double age, double life, int seed) {
        if (age < 0.0 || age >= life) {
            return;
        }
        FireMesh.Sink sink = metal.sink();
        double x = o.x(), y = o.y(), z = o.z();
        double t = age - 1.5;
        if (t < 0.0) {
            double k = 1.0 - age / 1.5;
            FLUX.flare(sink, x, y, z, r * (0.5 + 0.6 * k), 7.0, 0.95);
            for (int i = 0; i < 26; i++) {
                double b = Math.asin(2.0 * (i + 0.5) / 26.0 - 1.0), a = i * GOLDEN + seed, cb = Math.cos(b);
                double far = r * (0.3 + 1.1 * k) * (0.7 + 0.5 * rnd(seed, i));
                double wx = Math.cos(a) * cb, wy = Math.sin(b), wz = Math.sin(a) * cb;
                FLUX.streak(sink, x + wx * far * 1.5, y + wy * far * 1.5, z + wz * far * 1.5, x + wx * far, y + wy * far, z + wz * far, 0.03 * r, 6.0, 0.9);
            }
            return;
        }
        double u = t / (life - 1.5);
        double out = Matter.ease(u * 2.1);
        FLUX.flare(sink, x, y, z, r * (2.0 - 0.8 * Matter.clamp(t / 6.0)), 6.4, 1.0 - Matter.smooth(t / 7.0));
        // the shock ahead of it: a shell that clears at once, a wave lying flat and one on edge
        double shell = Matter.clamp(t / (life * 0.34));
        FLUX.bubble(sink, x, y, z, r * (0.7 + 1.0 * Matter.ease(shell)), 0.05 * (1.0 - shell), 0.85 * (1.0 - shell), -1.0, 0.75 * shell, t * 3.0, seed);
        for (int k = 0; k < 3; k++) {
            double v = Matter.clamp((t - 1.5 * k) / (life * (0.46 + 0.1 * k)));
            if (v > 0.0 && v < 1.0) {
                double lean = k == 0 ? 0.0 : k == 1 ? 1.1 : -0.8;
                FLUX.front(sink, x, y, z, Math.sin(lean) * Math.cos(seed), Math.cos(lean), Math.sin(lean) * Math.sin(seed), r * (0.5 + (2.3 - 0.35 * k) * Matter.ease(v)), r * 0.24 * (1.0 - 0.5 * v), 0.25,
                    0.95 * (1.0 - v) * (1.0 - v), t, seed + k);
            }
        }
        // the rolling light
        double heat = 1.0 - Matter.smooth(u * 1.7);
        FLUX.billow(sink, x, y + 0.12 * r * u, z, r * (0.3 + 0.52 * out), 1.4, heat, 0.97, Matter.smooth((u - 0.34) / 0.5), t, seed);
        int lobes = life > 30 ? 9 : 6;
        for (int i = 0; i < lobes; i++) {
            double a = i * TURN / lobes + seed + 0.4 * rnd(seed, i), lift = -0.15 + 0.75 * rnd(seed, i + 9), flat = Math.sqrt(1.0 - lift * lift * 0.7);
            double far = r * (0.2 + 0.52 * Matter.ease(u * 1.6)) * (0.85 + 0.3 * rnd(seed, i + 30));
            FLUX.billow(sink, x + Math.cos(a) * flat * far, y + lift * far + 0.35 * r * u * u, z + Math.sin(a) * flat * far, r * (0.16 + 0.27 * out) * (0.8 + 0.4 * rnd(seed, i + 50)), i % 2 == 0 ? 1.0 : 2.0,
                heat * (0.7 + 0.3 * rnd(seed, i + 70)), 0.92, Matter.smooth((u - 0.22 - 0.1 * rnd(seed, i + 90)) / 0.5), t, seed + i * 3);
        }
        // the field standing through it, let go and falling away
        double lines = Matter.smooth(t / 2.0) * (1.0 - Matter.smooth(u * 1.5));
        field(sink, x, y, z, Math.sin(0.35) * Math.cos(seed), Math.cos(0.35), Math.sin(0.35) * Math.sin(seed), r * (0.9 + 1.0 * Matter.ease(u * 1.4)), 14, t * 1.6, 0.95 * lines, seed);
        int arcs = Matter.count(life > 30 ? 9 : 6, 4);
        for (int i = 0; i < arcs && u < 0.5; i++) {
            double b = Math.asin(2.0 * (i + 0.5) / arcs - 1.0) * 0.8, a = i * GOLDEN + Math.floor(t * 0.5), cb = Math.cos(b);
            double from = r * 0.55 * out, to = r * (0.9 + 0.9 * rnd(seed + (int) (t * 0.5), i));
            arc(sink, x + Math.cos(a) * cb * from, y + Math.sin(b) * from, z + Math.sin(a) * cb * from, x + Math.cos(a + 0.3) * cb * to, y + Math.sin(b) * to, z + Math.sin(a + 0.3) * cb * to, 0.012 * r, 0.2 * r, t,
                seed + i, 1.0 - 2.0 * u);
        }
        FLUX.sparks(sink, x, y, z, life > 30 ? 36 : 22, 1.9 * r, 0.8, t, life * 0.85, 0.045 * r + 0.05, seed);
        // the scrap: out, hanging, down
        int bits = Matter.count(life > 30 ? 20 : 13, 7);
        for (int i = 0; i < bits; i++) {
            double b = Math.asin(1.7 * (i + 0.5) / bits - 0.7), a = i * GOLDEN + seed * 0.7, cb = Math.cos(b);
            double far = r * (0.65 + 0.85 * rnd(seed, i + 120)) * Matter.hang(u * 0.9), drop = 0.9 * r * Math.pow(Math.max(0.0, u - 0.35), 2.0) * 2.2;
            V p = new V(x + Math.cos(a) * cb * far, y + Math.sin(b) * far - drop, z + Math.sin(a) * cb * far);
            double spin = t * (0.5 - 0.35 * Matter.clamp(u * 2.0)) + i;
            V px = ScrapArt.circ(ScrapArt.X, ScrapArt.Z, spin), py = ScrapArt.circ(ScrapArt.UP, px, spin * 0.7);
            metal.part(2 + i % 9, p, px, py, px.cross(py), (0.1 + 0.05 * r) * (0.6 + 0.6 * rnd(seed, i + 160)) * (1.0 - Matter.smooth((u - 0.6) / 0.4)));
        }
    }

    public static final int LAUNCH_LIFE = 12;

    /** The fist off its arm, or the saws' palm sprung open, at {@code o} along {@code f}: a wave thrown back round the wrist and hot breath with it. */
    public static void launch(FireMesh.Sink sink, V o, V f, double size, double age, int seed) {
        double u = age / LAUNCH_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        FLUX.front(sink, o.x(), o.y(), o.z(), f.x(), f.y(), f.z(), size * (0.3 + 1.5 * Matter.ease(u)), size * 0.4 * (1.0 - 0.5 * u), -0.8, 0.95 * (1.0 - u), age, seed);
        HOT.flare(sink, o.x(), o.y(), o.z(), size * 1.3, 5.6, 1.0 - Matter.smooth(u * 2.2));
        HOT.sparks(sink, o.x(), o.y(), o.z(), 14, 1.5 * size, 0.8, age, LAUNCH_LIFE, 0.1 * size + 0.04, seed);
    }

    public static final int JOIN_LIFE = 12;

    /** Iron home on the arm at {@code o}, {@code size} of the fist's: the field snapping shut on it. */
    public static void join(FireMesh.Sink sink, V o, V f, double size, double age, int seed) {
        double u = age / JOIN_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        double close = 1.0 - Matter.ease(u);
        field(sink, o.x(), o.y(), o.z(), f.x(), f.y(), f.z(), (0.4 + 1.3 * close) * size, size < 0.8 ? 6 : 9, age * 2.0, 1.0 - u, seed);
        FLUX.front(sink, o.x(), o.y(), o.z(), f.x(), f.y(), f.z(), (0.25 + 0.9 * close) * size, 0.25 * size, 0.3 * size, 0.9 * Matter.smooth(u * 4.0) * (1.0 - u), age, seed);
        double near = Math.min(1.0, 0.25 + 0.3 * Math.sqrt(o.x() * o.x() + o.y() * o.y() + o.z() * o.z())); // small on the viewer's own hand
        HOT.sparks(sink, o.x(), o.y(), o.z(), 10, 0.9 * size, 0.8, age, JOIN_LIFE, 0.1 * near, seed);
    }
}
