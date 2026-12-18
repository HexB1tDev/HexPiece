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
package com.hexhaki.piece.anim;

/**
 * One body's walking and running cycles, advanced a tick at a time: its speed smoothed (so a body's speed wobbling from tick to tick,
 * as a remote body's always does, never flickers the pose between its idle and its walk) and each cycle's place in its clip carried on
 * by how fast it goes (so a change of pace only quickens or slows the stride, and never throws the cycle to another place in its clip, as
 * a clip played at its lifetime times its pace does whenever the pace changes). Pure; one per body; ticked however often it is drawn.
 */
public final class Gait {
    /** How much of the way to the body's speed this tick the smoothed speed goes each tick. */
    public static final double FOLLOW = 0.35;

    double speed;
    double speedO;
    double walk;
    double walkO;
    double run;
    double runO;
    long last = Long.MIN_VALUE;
    double turn;
    double turnO;
    double pitch;
    double pitchO;
    long steered = Long.MIN_VALUE;

    /** How much of the way to the body's turn and pitch this tick the followed ones go each tick (a swimmer's bank and nose). */
    public static final double STEER = 0.2;

    /**
     * On to {@code tick} (the body's own tick count; once per tick, however often it is drawn) with the body's speed this tick
     * ({@code raw}, blocks a tick): each cycle carried on by the pace its clip is played at ({@code speed / pace}, held within its
     * {@code lo} and {@code hi}).
     */
    public void advance(long tick, double raw, double walkPace, double walkLo, double walkHi, double runPace, double runLo, double runHi) {
        if (tick == this.last) {
            return;
        }
        long steps = this.last == Long.MIN_VALUE || tick < this.last ? 1 : Math.min(10, tick - this.last);
        this.last = tick;
        for (long k = 0; k < steps; k++) {
            this.speedO = this.speed;
            this.walkO = this.walk;
            this.runO = this.run;
            this.speed += (raw - this.speed) * FOLLOW;
            this.walk += 0.05 * clamp(this.speed / walkPace, walkLo, walkHi);
            this.run += 0.05 * clamp(this.speed / runPace, runLo, runHi);
        }
    }

    /**
     * On to {@code tick} with the body's turn this tick ({@code rawTurn}, degrees) and the pitch its motion asks for ({@code rawPitch},
     * degrees), each followed a share of the way a tick: a remote body's turn and motion arrive in steps (its heading in whole steps of
     * the network's angle, its motion every other tick), and a lean or a nose set straight from them jumps from tick to tick.
     */
    public void steer(long tick, double rawTurn, double rawPitch) {
        if (tick == this.steered) {
            return;
        }
        long steps = this.steered == Long.MIN_VALUE || tick < this.steered ? 1 : Math.min(10, tick - this.steered);
        this.steered = tick;
        for (long k = 0; k < steps; k++) {
            this.turnO = this.turn;
            this.pitchO = this.pitch;
            this.turn += (rawTurn - this.turn) * STEER;
            this.pitch += (rawPitch - this.pitch) * STEER;
        }
    }

    /** The followed turn (degrees a tick) this frame. */
    public double turn(float partial) {
        return this.turnO + (this.turn - this.turnO) * partial;
    }

    /** The followed pitch (degrees) this frame. */
    public double pitch(float partial) {
        return this.pitchO + (this.pitch - this.pitchO) * partial;
    }

    static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : v > hi ? hi : v;
    }

    /** The smoothed speed this frame. */
    public double speed(float partial) {
        return this.speedO + (this.speed - this.speedO) * partial;
    }

    /** The walking clip's time (seconds) this frame. */
    public double walk(float partial) {
        return this.walkO + (this.walk - this.walkO) * partial;
    }

    /** The running clip's time (seconds) this frame. */
    public double run(float partial) {
        return this.runO + (this.run - this.runO) * partial;
    }
}
