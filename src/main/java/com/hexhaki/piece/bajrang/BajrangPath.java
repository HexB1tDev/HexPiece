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
 * <p>The arm hangs at the start and is thrown up through the front as the body leaps, held straight overhead while the keys run, drawn
 * back (a perfect run), then arched up and over the front ({@link BajrangClock#arc}) while the fist at its end rotates slowly to point
 * straight down; the body sinks with the fist, slowly and level, until it meets the ground out in front, rests there, and floats down as
 * the fist shrinks back to a hand.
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
    /** The ground's height under the shoulder, and how far the shoulder dives (known from the run's end). */
    public double ground = Double.NaN;
    public double drop;

    public BajrangPath(double x, double y, double z, double fx, double fz) {
        double l = Math.sqrt(fx * fx + fz * fz);
        this.x = x;
        this.y = y;
        this.z = z;
        this.fx = l < 1.0E-9 ? 0.0 : fx / l;
        this.fz = l < 1.0E-9 ? 1.0 : fz / l;
    }

    /** The run's end: {@code at} ticks in, {@code hits} hit, the ground at {@code ground} under the shoulder. */
    public void thrown(double at, int hits, double ground) {
        this.release = at;
        this.hits = hits;
        this.power = BajrangClock.power(hits);
        this.ground = ground;
        this.drop = BajrangClock.drop(this.y + HEIGHT + SHOULDER, ground, BajrangClock.size(hits, this.power));
    }

    public boolean released() {
        return this.release >= 0.0;
    }

    /** Ticks after the start of the blast (or a long way off before the run's end). */
    public double landed() {
        return this.release < 0.0 ? 1.0E9 : this.release + BajrangClock.strikes(this.power, this.drop);
    }

    /** Ticks after the start of the move's end. */
    public double over() {
        return this.release < 0.0 ? KEYS_MOST + 200.0 : this.landed() + hang(this.power) + DOWN;
    }

    /** The feet's height {@code t} ticks in. */
    public double feetY(double t) {
        if (this.release < 0.0 || t < this.release + windup(this.power) + TURN) {
            return this.y + rise(t);
        }
        double s = t - this.release - windup(this.power) - TURN;
        double top = this.y + HEIGHT;
        int dive = dive(this.drop);
        if (s < dive) {
            // straight down, slowly, gathering a little speed, the last tick landing exactly
            return top - this.drop * sunk(s / dive);
        }
        double low = top - this.drop;
        double h = s - dive - hang(this.power);
        if (h <= 0.0) {
            return low;
        }
        return low + (this.ground - low) * smooth(h / DOWN);
    }

    /** The fist's radius {@code t} ticks in ({@code hitsNow}: the keys hit so far, eased, while they run). */
    public double radius(double t, double hitsNow) {
        if (this.release < 0.0 || t < this.release) {
            return charging(t, hitsNow);
        }
        double r = BajrangClock.thrown(this.hits, this.power, t - this.release);
        double h = t - this.landed() - hang(this.power);
        if (h > 0.0) {
            // let go: the fist shrinks back to a hand, quickly, with a little rubber pop at the end
            double u = Math.min(1.0, h / (DOWN * 0.6));
            r = HAND + (r - HAND) * (1.0 - rubber(u));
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

    double back() {
        return perfect(this.power) ? BACK : HOLD;
    }

    /** The arm's way where it leaves the shoulder {@code t} ticks in (the same as {@link #angle} while it is straight). */
    public double start(double t) {
        double e = this.bend(t);
        if (e <= 0.0) {
            return this.angle(t);
        }
        return this.back() + (ARCH_START - this.back()) * e;
    }

    /** The arm's length from the shoulder to the wrist {@code t} ticks in, for a fist of radius {@code r}: longer as it arches. */
    public double length(double t, double r) {
        return arm(r) * (1.0 + (STRETCH - 1.0) * this.bend(t));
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
            return HOLD + 0.05 * Math.sin((t - TOP) * 0.21);
        }
        double s = t - this.release;
        int w = windup(this.power);
        double back = this.back();
        if (s < w) {
            return HOLD + (back - HOLD) * smooth(s / w);
        }
        return back + (Math.PI - back) * this.bend(t);
    }

    /** The right shoulder {@code t} ticks in, into {@code out} (3). */
    public void shoulder(double t, double[] out) {
        out[0] = this.x - this.fz * SHOULDER_SIDE;
        out[1] = this.feetY(t) + SHOULDER;
        out[2] = this.z + this.fx * SHOULDER_SIDE;
    }

    /** The arm's way (unit) at angle {@code a} into {@code out} (3): up turned toward the facing. */
    public void way(double a, double[] out) {
        out[0] = this.fx * Math.sin(a);
        out[1] = Math.cos(a);
        out[2] = this.fz * Math.sin(a);
    }

    /**
     * The back of the hand's way (unit) at angle {@code a} into {@code out} (3), square to {@link #way}: the outside of the arm's
     * swing, as an arm raised overhead carries it (held up, the back of the hand faces forward and the thumb points out to the right;
     * coming down, the back of the hand leads round the top of the swing and faces forward as the knuckles strike).
     */
    public void back(double a, double[] out) {
        out[0] = this.fx * Math.cos(a);
        out[1] = -Math.sin(a);
        out[2] = this.fz * Math.cos(a);
    }

    /** The wrist {@code t} ticks in into {@code out} (3), for a fist of radius {@code r}: the arm's end, straight or arched. */
    public void wrist(double t, double r, double[] out) {
        this.shoulder(t, out);
        double a0 = this.start(t);
        double[] p = new double[3];
        BajrangClock.arc(a0, this.angle(t) - a0, this.length(t, r), 1.0, p);
        out[0] += this.fx * p[0];
        out[1] += p[1];
        out[2] += this.fz * p[0];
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

    /** The shoulder's x and z (they never move). */
    public double shoulderX() {
        return this.x - this.fz * SHOULDER_SIDE;
    }

    public double shoulderZ() {
        return this.z + this.fx * SHOULDER_SIDE;
    }

    /** Where the fist lands, out in front of the shoulder under the arched arm's wrist, after a run that hit {@code hits} keys. */
    public double landX(int hits) {
        return this.shoulderX() + this.fx * archOut(size(hits, BajrangClock.power(hits)));
    }

    public double landZ(int hits) {
        return this.shoulderZ() + this.fz * archOut(size(hits, BajrangClock.power(hits)));
    }

    /** Where the fist lands (once thrown). */
    public double landX() {
        return this.landX(this.hits);
    }

    public double landZ() {
        return this.landZ(this.hits);
    }
}
