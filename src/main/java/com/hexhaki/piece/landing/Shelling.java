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
package com.hexhaki.piece.landing;

/**
 * One shelling: the place it is meant for, how many shells are left of it, and where each comes down; shared by every gun that fires in it
 * (server/BlockadeServer gives it to the ships in reach, FleetShip's gunners take their shells from it).
 */
public final class Shelling {
    /** The place, and the ground's height there. */
    public double x;
    public double y;
    public double z;
    /** Not before this (game ticks), and never after that. */
    public final long opens;
    public final long ends;
    public final int of;
    private int fired;
    /** One of their own is too near: no gun fires. */
    public boolean held;

    public Shelling(double x, double y, double z, int of, long now) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.of = of;
        this.opens = now + BlockadeRules.ALARM;
        this.ends = now + BlockadeRules.LASTS;
    }

    public boolean open(long now) {
        return now >= this.opens && !this.held && !this.over(now);
    }

    public boolean over(long now) {
        return this.fired >= this.of || now >= this.ends;
    }

    public int fired() {
        return this.fired;
    }

    /** Where the next shell is to come down (x, z), by two rolls in [0, 1). */
    public double[] next(double way, double far) {
        double r = BlockadeRules.wide(this.fired, this.of) * (0.45 + 0.55 * Math.sqrt(far));
        double a = way * Math.PI * 2.0;
        return new double[] {this.x + Math.cos(a) * r, this.z + Math.sin(a) * r};
    }

    /** One is on its way. */
    public void fires() {
        this.fired++;
    }
}
