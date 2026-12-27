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
package com.hexhaki.piece.bajrang;

import static com.hexhaki.piece.bajrang.BajrangClock.*;

/**
 * One Bajrang Gun's body, arm and fist through time: where the feet are, where the right shoulder is, which way the stretched arm points
 * and how big the fist is, {@code t} ticks after it began. Built from what the server and every client both know (the feet and facing
 * at the start, the run's end, its hits and power, the ground under the shoulder), so all of them see the same move. Pure.
 * <p>The arm hangs at the start and is thrown up through the front as the body leaps, and held still, straight overhead, while the keys
 * run. Then the fist falls: it tips forward over the front and sinks in one movement, never rolling on its wrist, past the body's front
 * and in underneath it, the arm bowed over the front and running down to it ({@link #curve}), until it meets the ground directly below,
 * drives on into it ({@link #deep}) and rests there. The body stays in the sky all the while; then the arm snaps back up as the fist
 * shrinks to a hand, and the body floats down behind the hole the fist has left ({@link #bodyX}), onto solid ground.
 */
public final class BajrangPath {
    /** The feet where it began. */
    public final double x;
    public final double y;
    public final double z;
    /** The way the body faced (flat, unit). */
    public final double fx;
    public final double fz;
    /** Ticks after the start when the keys' run ended (-1 while it runs), its hits and power. */
    public double release = -1.0;
    public int hits;
    public double power = 1.0;
    /** The ground's height where the fist lands, and how far the fist sinks to it (known from the run's end). */
    public double ground = Double.NaN;
    public double drop;
    /** How deep the fist drives into the ground, and the ground's height behind the hole, where the body comes down. */
    public double deep;
    public double rest;
    /** It lands on a sea, a lake or a river (bajrang/BajrangWater): on the water's surface, no hole made. */
    public boolean sea;

    public BajrangPath(double x, double y, double z, double fx, double fz) {
        double l = Math.sqrt(fx * fx + fz * fz);
        this.x = x;
        this.y = y;
        this.z = z;
        this.fx = l < 1.0E-9 ? 0.0 : fx / l;
        this.fz = l < 1.0E-9 ? 1.0 : fz / l;
    }

    /** The run's end over flat ground: {@code at} ticks in, {@code hits} hit, the ground at {@code ground}. */
    public void thrown(double at, int hits, double ground) {
        this.thrown(at, hits, ground, BajrangClock.deep(BajrangClock.size(hits, BajrangClock.power(hits))), ground);
    }

    /**
     * The run's end: {@code at} ticks in, {@code hits} hit, the ground at {@code ground} where the fist lands, driven {@code deep} blocks
     * into it, and at {@code rest} where the body comes down.
     */
    public void thrown(double at, int hits, double ground, double deep, double rest) {
        this.release = at;
        this.hits = hits;
        this.power = BajrangClock.power(hits);
        this.ground = ground;
        this.deep = Math.max(0.0, deep);
        this.rest = rest;
        this.drop = BajrangClock.drop(this.y + HEIGHT + SHOULDER, ground, this.size());
    }

    /** The fist's radius as it lands. */
    public double size() {
        return BajrangClock.size(this.hits, this.power);
    }

    public boolean released() {
        return this.release >= 0.0;
    }

    /** Ticks after the start of the blast (or a long way off before the run's end). */
    public double landed() {
        return this.release < 0.0 ? 1.0E9 : this.release + BajrangClock.strikes(this.power, this.drop);
    }

    /** Ticks after the start when the body starts down (or a long way off before the run's end). */
    public double lets() {
        return this.release < 0.0 ? 1.0E9 : this.landed() + hang(this.power) + RECALL + look(this.power);
    }

    /** Ticks after the start of the move's end. */
    public double over() {
        return this.release < 0.0 ? KEYS_MOST + 200.0 : this.lets() + downTicks(this.y + HEIGHT - this.rest);
    }

    /** How far down again the body is {@code t} ticks in (0 in the sky, 1 on the ground). */
    double down(double t) {
        double down = this.release < 0.0 ? -1.0 : t - this.lets();
        return down <= 0.0 ? 0.0 : smooth(down / downTicks(this.y + HEIGHT - this.rest));
    }

    /** The feet's height {@code t} ticks in. */
    public double feetY(double t) {
        double k = this.down(t);
        return k <= 0.0 ? this.y + rise(t) : this.y + HEIGHT + (this.rest - this.y - HEIGHT) * k;
    }

    /** The feet's x and z {@code t} ticks in: where the leap began until the way down, which leads back behind the hole. */
    public double bodyX(double t) {
        double k = this.down(t);
        return k <= 0.0 ? this.x : this.x + (this.restX() - this.x) * k;
    }

    public double bodyZ(double t) {
        double k = this.down(t);
        return k <= 0.0 ? this.z : this.z + (this.restZ() - this.z) * k;
    }

    /** Where the body comes down. */
    public double restX() {
        return this.x - this.fx * clear(this.size());
    }

    public double restZ() {
        return this.z - this.fz * clear(this.size());
    }

    /** How far into the ground the fist's knuckles are {@code t} ticks in (blocks). */
    public double dugIn(double t) {
        double since = t - this.landed();
        return this.release < 0.0 || since <= 0.0 ? 0.0 : this.deep * dug(since, this.deep);
    }

    /** How far the arm has snapped back {@code t} ticks in: 0 until the blast has played, 1 a hand at the shoulder's side again. */
    public double recall(double t) {
        return this.release < 0.0 ? 0.0 : smooth((t - this.landed() - hang(this.power)) / RECALL);
    }

    /** How far through its descent the fist is {@code t} ticks in (0 before it, 1 once it has landed). */
    public double sinking(double t) {
        if (this.release < 0.0) {
            return 0.0;
        }
        double from = this.release + windup(this.power) + TURN * FALLS_FROM;
        return Math.max(0.0, Math.min(1.0, (t - from) / (this.landed() - from)));
    }

    /** The fist's radius {@code t} ticks in ({@code hitsNow}: the keys hit so far, eased, while they run). */
    public double radius(double t, double hitsNow) {
        if (this.release < 0.0 || t < this.release) {
            return charging(t, hitsNow);
        }
        double r = BajrangClock.thrown(this.hits, this.power, t - this.release);
        double h = t - this.landed() - hang(this.power);
        if (h > 0.0) {
            // let go: the fist shrinks back to a hand as the arm snaps back up
            r = HAND + (r - HAND) * (1.0 - smooth(h / RECALL));
        }
        return Math.max(HAND, r);
    }

    /** How far the arm has arched {@code t} ticks in: 0 straight, 1 arched over with the fist pointing straight down (eased). */
    public double bend(double t) {
        if (this.release < 0.0) {
            return 0.0;
        }
        double s = t - this.release - windup(this.power);
        return s <= 0.0 ? 0.0 : turned(s / TURN);
    }

    /**
     * The arm's curve {@code t} ticks in for a fist of radius {@code r}, into {@code out} (8): four points (a cubic Bezier curve's), each how
     * far forward of the shoulder and how far up, the first the shoulder itself and the last the wrist, the third straight behind it along
     * the fist's way. Straight while the fist is held, bent into the arch as it turns over the front; as the fist sinks and comes in
     * underneath, the arm stays bowed out over the front and runs down to it; at the end it is a hanging arm again.
     */
    public void curve(double t, double r, double[] out) {
        double e = this.bend(t);
        double a1 = this.angle(t);
        double a0 = e <= 0.0 ? a1 : HOLD + (ARCH_START - HOLD) * e;
        double straight = arm(r);
        double length = straight + (arched(r) - straight) * e;
        double turn = a1 - a0;
        BajrangClock.arc(a0, turn, length, 1.0, out);
        double wristOut = out[0];
        double wristUp = out[1];
        // the handles of a curve that follows the arc
        double handle = Math.abs(turn) < 1.0E-6 ? length / 3.0 : 4.0 / 3.0 * Math.tan(turn / 4.0) * length / turn;
        double h0 = handle;
        double h1 = handle;
        double u = this.sinking(t);
        if (u > 0.0) {
            double in = under(u);
            double down = this.drop * sunk(u) + this.dugIn(t);
            wristOut *= 1.0 - in;
            wristUp -= down;
            a0 += (LOOP_START - a0) * in;
            // a wide round bow over the front, then the long run down
            h0 = h0 * (1.0 + 0.6 * in) + 0.35 * down * in;
            h1 += 0.03 * down;
        }
        out[0] = 0.0;
        out[1] = 0.0;
        out[2] = h0 * Math.sin(a0);
        out[3] = h0 * Math.cos(a0);
        out[4] = wristOut - h1 * Math.sin(a1);
        out[5] = wristUp - h1 * Math.cos(a1);
        out[6] = wristOut;
        out[7] = wristUp;
        double k = this.recall(t);
        if (k > 0.0) {
            // hauled back up into an arm hanging at the side
            double hang = arm(HAND);
            for (int i = 1; i < 4; i++) {
                out[i * 2] *= 1.0 - k;
                out[i * 2 + 1] += (-hang * i / 3.0 - out[i * 2 + 1]) * k;
            }
        }
    }

    /** The fist's way, at the arm's end, {@code t} ticks in (radians from straight up toward the facing; above pi it hangs back behind). */
    public double angle(double t) {
        if (t < TOP) {
            // hanging, swung back behind on the crouch, thrown up through the front as the body leaps
            if (t < CROUCH) {
                return Math.PI + 0.45 * smooth(t / CROUCH);
            }
            double u = (t - CROUCH) / (TOP - 6 - CROUCH);
            return Math.PI + 0.45 + (HOLD - Math.PI - 0.45) * smooth(u);
        }
        if (this.release < 0.0 || t < this.release) {
            return HOLD;
        }
        return HOLD + (Math.PI - HOLD) * this.bend(t);
    }

    /** The right shoulder {@code t} ticks in, into {@code out} (3). */
    public void shoulder(double t, double[] out) {
        out[0] = this.bodyX(t) - this.fz * SHOULDER_SIDE;
        out[1] = this.feetY(t) + SHOULDER;
        out[2] = this.bodyZ(t) + this.fx * SHOULDER_SIDE;
    }

    /** The arm's way (unit) at angle {@code a} into {@code out} (3): up turned toward the facing. */
    public void way(double a, double[] out) {
        out[0] = this.fx * Math.sin(a);
        out[1] = Math.cos(a);
        out[2] = this.fz * Math.sin(a);
    }

    /**
     * The back of the hand's way (unit) at angle {@code a} into {@code out} (3), square to {@link #way}: a punch thrown with the palm
     * down, as an arm carries it round the shoulder. Held overhead, the curled fingers face forward and the back of the hand behind;
     * straight ahead, the back of the hand is up; pointing down, it faces forward and the thumb is on the inside.
     */
    public void back(double a, double[] out) {
        out[0] = -this.fx * Math.cos(a);
        out[1] = Math.sin(a);
        out[2] = -this.fz * Math.cos(a);
    }

    /** The wrist {@code t} ticks in into {@code out} (3), for a fist of radius {@code r}: the end of the arm's curve. */
    public void wrist(double t, double r, double[] out) {
        this.shoulder(t, out);
        double[] p = new double[8];
        this.curve(t, r, p);
        out[0] += this.fx * p[6];
        out[1] += p[7];
        out[2] += this.fz * p[6];
    }

    /** The fist's middle {@code t} ticks in into {@code out} (3), for a fist of radius {@code r}: past the wrist along the fist's way. */
    public void fist(double t, double r, double[] out) {
        this.wrist(t, r, out);
        double a = this.angle(t);
        double back = WRIST_BACK * r;
        out[0] += this.fx * Math.sin(a) * back;
        out[1] += Math.cos(a) * back;
        out[2] += this.fz * Math.sin(a) * back;
    }

    /** The shoulder's x and z until the body comes down. */
    public double shoulderX() {
        return this.x - this.fz * SHOULDER_SIDE;
    }

    public double shoulderZ() {
        return this.z + this.fx * SHOULDER_SIDE;
    }

    /** Where the fist lands: directly below the user (under the right shoulder). */
    public double landX() {
        return this.shoulderX();
    }

    public double landZ() {
        return this.shoulderZ();
    }

    /** A column of the ground ({@code wx}, {@code wz}) in the landed fist's frame, in its radii: toward the back of its hand. */
    public double across(double wx, double wz) {
        return ((wx - this.landX()) * this.fx + (wz - this.landZ()) * this.fz) / this.size();
    }

    /** As {@link #across}, toward its thumb's side. */
    public double aside(double wx, double wz) {
        return ((wx - this.landX()) * this.fz - (wz - this.landZ()) * this.fx) / this.size();
    }

    /** The height of the fist's lowest skin over a column whose {@link BajrangImprint#low} is {@code low}, once it rests. */
    public double bottom(double low) {
        return this.ground - this.deep + (BajrangHand.FRONT - low) * this.size();
    }
}
