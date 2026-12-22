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
package com.hexhaki.piece.gear;

import com.hexhaki.piece.gomu.GomuClock;

/**
 * The storm's lightning in Gear 5's hands, its beats and its paths (pure: server/StormBolt, client/gear/BoltFx and the previews play
 * these very numbers). A bolt of the game's own falls beside the user and stays, frozen like rubber ({@link #HANG}). Taken hold of, the
 * user leaps to its middle ({@link #HIGH}), grabs it ({@link #GRAB}), is carried on past it so that it bends into two straight legs
 * meeting in his hands ({@link #PULLED}), is whipped across to its other side ({@link #SNAP}) and swings round on it, faster and faster
 * ({@link #SPIN} on). Let go of ({@link #READY} at the earliest), it slings him where he looks.
 * <p>The body as drawn flies round on the ring; the user's own place stays on the bolt's axis all the while ({@link #seat}), so no
 * server ever sees a body moving faster than it allows.
 */
public final class BoltClock {
    /**
     * Its beats as every client is told them (network/S2CUoFx's kinds, server/StormBolt to client/gear/BoltFx): fallen at ({@code x y z});
     * taken hold of (its foot, {@code a} where its user stood off it); let go of (the place it will strike, {@code size} the ticks since it
     * was taken); gone. The message's {@code id} is the bolt's seed.
     */
    public static final int FELL = GomuClock.FX + 15;
    public static final int TAKEN = FELL + 1;
    public static final int LET = FELL + 2;
    public static final int GONE = FELL + 3;
    /** How long a bolt stays in its place, untouched (ticks). */
    public static final int HANG = 400;
    /** How far before its user it falls, and how far off they may be to take hold of it (blocks). */
    public static final double AHEAD = 6.0;
    public static final double REACH = 9.0;
    /** How far up the look must be turned for the key to call it (degrees of pitch: straight up is -90). */
    public static final float SKYWARD = -78.0F;
    /** How high the bolt is grabbed (blocks over the ground), the middle of what is seen of it. */
    public static final double HIGH = 26.0;
    /** The beats, from the grab's click. */
    public static final int CROUCH = 5;
    public static final int GRAB = 21;
    public static final int PULLED = 50;
    public static final int SNAP = 55;
    public static final int SPIN = 62;
    public static final int READY = SPIN + 16;
    /** How long it takes to spin at full speed, and how long it may be held. */
    public static final int WHIRL = 80;
    public static final int MOST = SPIN + 240;
    /** How far to either side it is drawn, and how wide the ring grows. */
    public static final double PULL = 20.0;
    public static final double RADIUS = 12.5;
    public static final double RISE = 4.0;
    /** The turn at first and at full speed (radians a tick). */
    public static final double SLOW = 0.10;
    public static final double FAST = 1.05;
    /** Let go: the body coils this long, then flies at this speed (blocks a tick), this far at most. */
    public static final int COIL = 3;
    public static final double SPEED = 8.0;
    public static final double FAR = 100.0;
    /** After the blast the body hangs in it, the camera comes back, and it is over. */
    public static final int STAY = 8;
    public static final int AFTER = 40;
    /** How far behind the axis the camera stands while the user aims, and over it. */
    public static final double BEHIND = 28.0;
    /** From the hands on the bolt to the feet of the body straight out from them (blocks). */
    public static final double LENGTH = 1.92;
    /** How far from the bolt's middle the hands close on it: its own half width, until it is stretched thin. */
    static final double GRIP = 0.62;
    /** How far the feet hang below the hands with the body held straight out (radians). */
    static final double DROOP = Math.toRadians(5.0);
    public static final double BLAST_LIFE = 40.0;

    private BoltClock() {
    }

    /** How much of its full speed the ring has, {@code t} after the grab's click (0 to 1): the blow's strength too. */
    public static double power(double t) {
        return GomuClock.clamp((t - SPIN) / WHIRL, 0.0, 1.0);
    }

    /** How far the blast of a ring at {@code power} reaches (blocks). */
    public static double reach(double power) {
        return 9.0 + 9.0 * power;
    }

    /** Whether Rubber World's key calls a bolt down instead: the look ({@code pitch}) turned to the sky of a thunderstorm. */
    public static boolean calls(float pitch, boolean thunder) {
        return thunder && pitch <= SKYWARD;
    }

    /**
     * How well a body {@code along} the sight's line and {@code off} it ({@code wide} across) is aimed at, less being better, the line
     * ending at {@code reach}; {@link Double#MAX_VALUE} when it is not. The blow (server/StormBolt) and the mark shown for it (client/gear/
     * BoltFx) judge by the same.
     */
    public static double aimed(double along, double off, double wide, double reach) {
        return along < 4.0 || along > reach + 3.0 || off >= wide * 0.5 + 1.0 + along * 0.03 ? Double.MAX_VALUE : off + along * 0.02;
    }

    /** The turn that brings a body's own axes ({@link #axes}) out of the world's: its angle (radians) and the axis round which it goes. */
    public static double[] turn(double[] a) {
        double cos = Math.max(-1.0, Math.min(1.0, (a[0] + a[4] + a[8] - 1.0) * 0.5));
        double angle = Math.acos(cos);
        double x = a[5] - a[7];
        double y = a[6] - a[2];
        double z = a[1] - a[3];
        double l = Math.sqrt(x * x + y * y + z * z);
        if (l < 1.0E-3) {
            if (cos > 0.0) {
                return new double[] {0.0, 0.0, 1.0, 0.0};
            }
            // half a turn: the axis is what the turn leaves in its place, read off its largest part
            int k = a[0] >= a[4] && a[0] >= a[8] ? 0 : a[4] >= a[8] ? 1 : 2;
            x = a[k * 3] + (k == 0 ? 1.0 : 0.0);
            y = a[k * 3 + 1] + (k == 1 ? 1.0 : 0.0);
            z = a[k * 3 + 2] + (k == 2 ? 1.0 : 0.0);
            l = Math.sqrt(x * x + y * y + z * z);
        }
        return new double[] {angle, x / l, y / l, z / l};
    }

    /** How far the body has turned round the axis {@code s} after it began to. */
    public static double turned(double s) {
        if (s <= 0.0) {
            return 0.0;
        }
        double u = Math.min(1.0, s / WHIRL);
        double out = SLOW * Math.min(s, WHIRL) + (FAST - SLOW) * WHIRL * Math.pow(u, 2.5) / 2.5;
        return s > WHIRL ? out + FAST * (s - WHIRL) : out;
    }

    /** How fast it turns then (radians a tick). */
    public static double speed(double s) {
        return SLOW + (FAST - SLOW) * Math.pow(GomuClock.clamp(s / WHIRL, 0.0, 1.0), 1.5);
    }

    /** How wide the ring is then: drawn in for the first quick turns, then wider and wider. */
    public static double radius(double s) {
        double in = PULL + (3.2 - PULL) * GomuClock.smooth(s / 13.0);
        return in + (RADIUS - 3.2) * GomuClock.smooth((s - 11.0) / 62.0);
    }

    /**
     * A body's own axes as {@link Run#body} has it: its left (0 to 2), its up, along to its head (3 to 5), and the way its chest faces (6
     * to 8). Upright it faces as it is told; tipped forward its chest turns to the ground, tipped back to the sky.
     */
    public static double[] axes(double[] b) {
        double ux = b[3];
        double uy = b[4];
        double uz = b[5];
        // the facing carried along by the turn that takes straight up onto the way the head points
        double k = (uz * b[6] - ux * b[7]) / Math.max(1.0E-3, 1.0 + uy);
        double fx = b[6] * uy + uz * k;
        double fy = -(ux * b[6] + uz * b[7]);
        double fz = b[7] * uy - ux * k;
        return new double[] {uy * fz - uz * fy, uz * fx - ux * fz, ux * fy - uy * fx, ux, uy, uz, fx, fy, fz};
    }

    /** One bolt taken hold of: where it stands, who took it from where, and, let go of, where they fly. */
    public static final class Run {
        public final long seed;
        /** The bolt's foot. */
        public final double x;
        public final double y;
        public final double z;
        /** Where the user's feet were. */
        public final double fromX;
        public final double fromY;
        public final double fromZ;
        /** From the bolt toward the user, level. */
        public final double sideX;
        public final double sideZ;
        /** Where the bolt itself is at the height it is grabbed, off its foot. */
        public final double jagX;
        public final double jagZ;
        /** Let go of (ticks after the click), or -1; where to, and the way there. */
        public double release = -1.0;
        public double toX;
        public double toY;
        public double toZ;
        public double wayX;
        public double wayY;
        public double wayZ;
        public double far;

        public Run(long seed, double x, double y, double z, double fromX, double fromY, double fromZ) {
            this.seed = seed;
            this.x = x;
            this.y = y;
            this.z = z;
            this.fromX = fromX;
            this.fromY = fromY;
            this.fromZ = fromZ;
            double dx = fromX - x;
            double dz = fromZ - z;
            double d = Math.sqrt(dx * dx + dz * dz);
            this.sideX = d < 1.0E-3 ? 1.0 : dx / d;
            this.sideZ = d < 1.0E-3 ? 0.0 : dz / d;
            double[] at = new double[2];
            new BoltShape(seed).middle(HIGH, at);
            this.jagX = at[0];
            this.jagZ = at[1];
        }

        /** Let go of {@code t} after the click, to land at ({@code toX}, {@code toY}, {@code toZ}). */
        public void let(double t, double toX, double toY, double toZ) {
            double[] c = new double[3];
            axis(t, c);
            this.release = t;
            this.toX = toX;
            this.toY = toY;
            this.toZ = toZ;
            double dx = toX - c[0];
            double dy = toY - c[1];
            double dz = toZ - c[2];
            this.far = Math.max(1.0, Math.sqrt(dx * dx + dy * dy + dz * dz));
            this.wayX = dx / this.far;
            this.wayY = dy / this.far;
            this.wayZ = dz / this.far;
        }

        public boolean released() {
            return this.release >= 0.0;
        }

        /** When it lands (ticks after the click, whole), and when it is all over. */
        public int hit() {
            return (int) Math.ceil(this.release + COIL + Math.max(3.0, this.far / SPEED));
        }

        public int over() {
            return hit() + AFTER;
        }

        /** Whether the move still has the user's body {@code t} after the click. */
        public boolean holds(double t) {
            return t < (released() ? hit() + STAY : MOST + 60);
        }

        /** The middle of the ring: the bolt's axis, at the hands' height. */
        public void axis(double t, double[] out) {
            double s = Math.max(0.0, (released() ? Math.min(t, this.release) : t) - SPIN);
            out[0] = this.x;
            out[1] = this.y + HIGH + RISE * GomuClock.smooth(s / 70.0);
            out[2] = this.z;
        }

        /** Where the bolt is held (its two legs meet): on the bolt itself until it is grabbed. */
        public void vertex(double t, double[] out) {
            double at = released() ? Math.min(t, this.release) : t;
            axis(at, out);
            if (at <= GRAB) {
                out[0] += this.jagX;
                out[2] += this.jagZ;
            } else if (at < SPIN) {
                double k;
                if (at < PULLED) {
                    double u = (at - GRAB) / (PULLED - GRAB);
                    k = -(1.0 - Math.pow(1.0 - u, 2.6)); // thrown past it, slower and slower as it stretches
                    k += 0.012 * u * Math.sin(at * 3.1); // trembling
                } else if (at < SNAP) {
                    k = -1.0 + 2.0 * GomuClock.smooth((at - PULLED) / (SNAP - PULLED));
                } else {
                    double a = at - SNAP;
                    k = 1.0 + 0.10 * Math.exp(-a / 2.6) * Math.sin(a * 1.5);
                    k += (1.0 - k) * GomuClock.smooth((a - 4.0) / 3.0);
                }
                double jag = Math.max(0.0, 1.0 - (at - GRAB) / 6.0);
                out[0] += this.sideX * PULL * k + this.jagX * jag;
                out[2] += this.sideZ * PULL * k + this.jagZ * jag;
            } else {
                double a = turned(at - SPIN);
                double r = radius(at - SPIN);
                out[0] += (this.sideX * Math.cos(a) - this.sideZ * Math.sin(a)) * r;
                out[2] += (this.sideZ * Math.cos(a) + this.sideX * Math.sin(a)) * r;
            }
            if (released()) {
                // sprung back to its axis, quivering
                double a = t - this.release;
                double k = Math.exp(-a / 3.0) * Math.cos(a * 1.35);
                axis(t, SCRATCH);
                out[0] = SCRATCH[0] + (out[0] - SCRATCH[0]) * k;
                out[2] = SCRATCH[2] + (out[2] - SCRATCH[2]) * k;
            }
        }

        private final double[] SCRATCH = new double[3];
        private final double[] HAND = new double[3];
        private final double[] NEXT = new double[3];

        /** Where the user's own feet are: from the ground to the axis, there while it spins, and along the way once let go. */
        public void seat(double t, double[] out) {
            if (t <= CROUCH) {
                out[0] = this.fromX;
                out[1] = this.fromY;
                out[2] = this.fromZ;
                return;
            }
            if (released() && t > this.release) {
                axis(this.release, out);
                double u = GomuClock.clamp((t - this.release - COIL) / (hit() - this.release - COIL), 0.0, 1.0);
                double gone = Math.max(0.0, this.far - 1.6) * (0.12 * u * u + 0.88 * u);
                out[0] += this.wayX * gone;
                out[1] += this.wayY * gone - 0.9 * (1.0 - u);
                out[2] += this.wayZ * gone;
                return;
            }
            axis(t, out);
            out[1] -= 0.9;
            if (t < GRAB) {
                double u = (t - CROUCH) / (GRAB - CROUCH);
                double up = 1.0 - (1.0 - u) * (1.0 - u);
                double on = GomuClock.smooth(u);
                out[0] = this.fromX + (out[0] - this.fromX) * on;
                out[1] = this.fromY + (out[1] - this.fromY) * up;
                out[2] = this.fromZ + (out[2] - this.fromZ) * on;
            }
        }

        /**
         * The body as drawn: its feet ({@code out} 0 to 2), the way its head points from them (3 to 5, unit) and the way it faces as it
         * stands (6 and 7: level, x and z). Upright on the ground, straight out from the bolt from the grab
         * on, one hand over the other, the chest the way it is carried, and along its flight, chest down, once let go.
         */
        public void body(double t, double[] out) {
            if (t < GRAB) {
                double u = GomuClock.clamp((t - CROUCH) / (GRAB - CROUCH), 0.0, 1.0);
                seat(t, out);
                vertex(GRAB, this.HAND);
                this.HAND[0] += this.sideX * GRIP;
                this.HAND[2] += this.sideZ * GRIP;
                // rising upright, then laid out level behind the hands, the chest turned aside: one hand comes over the other
                double lay = GomuClock.smooth(u * 1.5 - 0.3);
                double lean = (Math.PI * 0.5 - DROOP) * lay;
                double hx = -this.sideX * Math.sin(lean);
                double hy = Math.cos(lean);
                double hz = -this.sideZ * Math.sin(lean);
                double round = Math.PI * (1.0 - 0.5 * lay);
                double on = GomuClock.smooth((u - 0.35) / 0.65);
                out[0] += (this.HAND[0] - hx * LENGTH - out[0]) * on;
                out[1] += (this.HAND[1] - hy * LENGTH - out[1]) * on;
                out[2] += (this.HAND[2] - hz * LENGTH - out[2]) * on;
                head(out, hx, hy, hz, aroundX(round), aroundZ(round));
                return;
            }
            double at = released() ? Math.min(t, this.release) : t;
            vertexHeld(at, this.HAND);
            // one hand over the other on the bolt, the body straight out from it like a flag off its pole, the chest ahead: level behind the
            // hands, its legs swung under them to the bolt's outer side by the pull and back by the snap, then out from the ring
            double fx = aroundX(Math.PI * 0.5);
            double fz = aroundZ(Math.PI * 0.5);
            double hx;
            double hy;
            double hz;
            if (at < SPIN) {
                double over = at < PULLED ? 1.0 - GomuClock.smooth((at - GRAB) / 9.0) : GomuClock.smooth((at - PULLED) / (SNAP - PULLED));
                double turn = DROOP + (Math.PI - 2.0 * DROOP) * over;
                hx = this.sideX * Math.cos(turn);
                hy = Math.sin(turn);
                hz = this.sideZ * Math.cos(turn);
            } else {
                double s = at - SPIN;
                double around = turned(s);
                double droop = DROOP + Math.toRadians(8.0) * GomuClock.smooth(s / 12.0) * (1.0 - power(at));
                hx = -aroundX(around) * Math.cos(droop);
                hy = Math.sin(droop);
                hz = -aroundZ(around) * Math.cos(droop);
                fx = aroundX(around + Math.PI * 0.5);
                fz = aroundZ(around + Math.PI * 0.5);
            }
            double l;
            double off = LENGTH + 0.12 + (GRIP - 0.12) * (1.0 - GomuClock.smooth((at - GRAB) / 7.0));
            out[0] = this.HAND[0] - hx * off;
            out[1] = this.HAND[1] - hy * off;
            out[2] = this.HAND[2] - hz * off;
            double beside = beside(at);
            out[0] -= this.sideZ * beside;
            out[2] += this.sideX * beside;
            if (released() && t > this.release) {
                // round toward its way, then onto its own flight
                double turn = GomuClock.smooth((t - this.release) / COIL);
                hx += (this.wayX - hx) * turn;
                hy += (this.wayY - hy) * turn;
                hz += (this.wayZ - hz) * turn;
                l = Math.sqrt(hx * hx + hy * hy + hz * hz);
                if (l < 0.05) {
                    hx = this.wayX;
                    hy = this.wayY;
                    hz = this.wayZ;
                    l = 1.0;
                }
                hx /= l;
                hy /= l;
                hz /= l;
                seat(t, this.NEXT);
                double on = GomuClock.smooth((t - this.release - 1.0) / 5.0);
                double nx = this.NEXT[0] - hx * 0.9;
                double ny = this.NEXT[1] + 0.9 - hy * 0.9;
                double nz = this.NEXT[2] - hz * 0.9;
                out[0] += (nx - out[0]) * on;
                out[1] += (ny - out[1]) * on;
                out[2] += (nz - out[2]) * on;
                double up = GomuClock.smooth((t - hit()) / STAY); // upright again after the blast
                if (up > 0.0) {
                    hx *= 1.0 - up;
                    hz *= 1.0 - up;
                    hy += (1.0 - hy) * up;
                    l = Math.max(1.0E-6, Math.sqrt(hx * hx + hy * hy + hz * hz));
                    hx /= l;
                    hy /= l;
                    hz /= l;
                    out[0] += (this.NEXT[0] - out[0]) * up;
                    out[1] += (this.NEXT[1] - out[1]) * up;
                    out[2] += (this.NEXT[2] - out[2]) * up;
                }
                double flat = Math.sqrt(this.wayX * this.wayX + this.wayZ * this.wayZ);
                if (flat > 0.05) {
                    // the chest round to its way too, the shorter side
                    double from = Math.atan2(fz, fx);
                    double by = from + turn * Math.IEEEremainder(Math.atan2(this.wayZ, this.wayX) - from, Math.PI * 2.0);
                    fx = Math.cos(by);
                    fz = Math.sin(by);
                }
                head(out, hx, hy, hz, fx, fz);
                return;
            }
            head(out, hx, hy, hz, fx, fz);
        }

        /** The level way {@code a} round from the side its user came from (x, z). */
        private double aroundX(double a) {
            return this.sideX * Math.cos(a) - this.sideZ * Math.sin(a);
        }

        private double aroundZ(double a) {
            return this.sideZ * Math.cos(a) + this.sideX * Math.sin(a);
        }

        /** How far to the camera's side of the bolt the body swings under it: it passes before it, never through it. */
        static double beside(double t) {
            return 0.8 * GomuClock.smooth((t - GRAB) / 2.5) * (1.0 - GomuClock.smooth((t - GRAB - 7.0) / 5.0))
                + 0.65 * GomuClock.smooth((t - PULLED + 4.0) / 4.0) * (1.0 - GomuClock.smooth((t - SNAP) / 4.0));
        }

        /** The place the hands hold, before it is let go of. */
        private void vertexHeld(double t, double[] out) {
            double let = this.release;
            this.release = -1.0;
            vertex(t, out);
            this.release = let;
        }

        private static void head(double[] out, double hx, double hy, double hz, double fx, double fz) {
            out[3] = hx;
            out[4] = hy;
            out[5] = hz;
            double l = Math.sqrt(fx * fx + fz * fz);
            out[6] = l < 1.0E-6 ? 1.0 : fx / l;
            out[7] = l < 1.0E-6 ? 0.0 : fz / l;
        }

        /**
         * The camera {@code t} in, the user looking along ({@code lx}, {@code ly}, {@code lz}): its place and what it looks at. The bolt
         * from its side, wide; close on the hands as they close on it; wide again as it is bent and whipped across; then behind the ring's
         * middle along the look, so the user aims; and after the body as it flies. Returns how much of it is the player's own camera again.
         */
        public double camera(double t, double lx, double ly, double lz, double[] cam, double[] aim) {
            double sx = -this.sideZ;
            double sz = this.sideX;
            if (t < GRAB - 5) {
                put(cam, this.x + sx * 31.0 + this.sideX * 5.0, this.y + HIGH - 13.0, this.z + sz * 31.0 + this.sideZ * 5.0);
                double u = GomuClock.smooth(t / (GRAB - 5.0));
                put(aim, this.x + this.sideX * 2.0, this.y + 8.0 + (HIGH - 9.0) * u, this.z + this.sideZ * 2.0);
                return 0.0;
            }
            if (t < GRAB + 7) {
                // beside the shoulder, the hands closing on it and the light breaking out between the fingers; then round to its side and
                // along with it, as the body swings under and out past it
                double u = GomuClock.smooth((t - GRAB) / 6.0);
                vertexHeld(t, this.HAND);
                double off = 2.5 + 3.6 * u;
                double by = 4.4 - 6.0 * u;
                put(cam, this.HAND[0] + sx * off + this.sideX * by, this.y + HIGH + 0.7 - 0.7 * u, this.HAND[2] + sz * off + this.sideZ * by);
                double on = 0.75 - 1.5 * u;
                put(aim, this.HAND[0] + this.sideX * on, this.y + HIGH - 0.1 - 0.7 * Math.sin(Math.PI * u), this.HAND[2] + this.sideZ * on);
                return 0.0;
            }
            // wide on the whole of it
            double wide = 37.0 - 3.0 * GomuClock.smooth((t - GRAB - 7.0) / 30.0);
            double wx = this.x + sx * wide;
            double wy = this.y + HIGH - 6.0;
            double wz = this.z + sz * wide;
            axis(t, this.SCRATCH);
            double on = GomuClock.smooth((t - SPIN - 4.0) / 11.0);
            if (on <= 0.0) {
                put(cam, wx, wy, wz);
                put(aim, this.x, this.y + HIGH, this.z);
                return 0.0;
            }
            double cx;
            double cy;
            double cz;
            double dx = lx;
            double dy = ly;
            double dz = lz;
            if (released() && t > this.release) {
                seat(t, this.NEXT);
                double near = BEHIND + (12.0 - BEHIND) * GomuClock.smooth((t - this.release) / 7.0);
                near += 36.0 * GomuClock.smooth((t - hit() + 1.0) / 6.0); // back out of the blast, the whole of it seen
                double turn = GomuClock.smooth((t - this.release) / 4.0);
                dx += (this.wayX - dx) * turn;
                dy += (this.wayY - dy) * turn;
                dz += (this.wayZ - dz) * turn;
                double l = Math.max(1.0E-6, Math.sqrt(dx * dx + dy * dy + dz * dz));
                dx /= l;
                dy /= l;
                dz /= l;
                cx = this.NEXT[0] - dx * near;
                cy = this.NEXT[1] + 0.9 - dy * near + 1.6;
                cz = this.NEXT[2] - dz * near;
            } else {
                cx = this.SCRATCH[0] - lx * BEHIND;
                cy = this.SCRATCH[1] - ly * BEHIND + 1.6;
                cz = this.SCRATCH[2] - lz * BEHIND;
            }
            if (on < 1.0) {
                // round the bolt from its side to behind it, the shorter way, never through it
                double from = Math.atan2(wz - this.z, wx - this.x);
                double to = Math.atan2(cz - this.z, cx - this.x);
                double turn = Math.IEEEremainder(to - from, Math.PI * 2.0);
                double wideOut = Math.hypot(wx - this.x, wz - this.z);
                double out = wideOut + (Math.hypot(cx - this.x, cz - this.z) - wideOut) * on;
                put(cam, this.x + Math.cos(from + turn * on) * out, wy + (cy - wy) * on, this.z + Math.sin(from + turn * on) * out);
            } else {
                put(cam, cx, cy, cz);
            }
            // the aim from the bolt's middle to straight along the look
            double way = GomuClock.smooth((on - 0.55) / 0.45);
            double mx = this.x - cam[0];
            double my = this.y + HIGH - cam[1];
            double mz = this.z - cam[2];
            double ml = Math.max(1.0E-6, Math.sqrt(mx * mx + my * my + mz * mz));
            put(aim, cam[0] + (mx / ml + (dx - mx / ml) * way) * 40.0, cam[1] + (my / ml + (dy - my / ml) * way) * 40.0,
                cam[2] + (mz / ml + (dz - mz / ml) * way) * 40.0);
            return released() ? GomuClock.smooth((t - hit() - 18.0) / (AFTER - 20.0)) : 0.0;
        }

        /** Where the aiming camera stands for a look, which is where the sight's line begins: on both sides the same. */
        public void sight(double t, double lx, double ly, double lz, double[] out) {
            axis(t, out);
            out[0] -= lx * BEHIND;
            out[1] -= ly * BEHIND - 1.6;
            out[2] -= lz * BEHIND;
        }

        private static void put(double[] out, double x, double y, double z) {
            out[0] = x;
            out[1] = y;
            out[2] = z;
        }
    }
}
