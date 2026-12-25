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
package com.hexhaki.piece.legend;

/**
 * How one wearer's movement is felt by what they wear for show. The head effect's foot never leaves the head; what stands above it leans
 * back from the way they go, swings past and settles as they stop, stretches as they fall and presses down as they land, and turns after
 * the head ({@link #x}, {@link #y}, {@link #z}, {@link #twist}: a weak spring). What stands behind their back closes as soon as they walk
 * and comes back slowly once they stand still ({@link #shown}). Read from where they are drawn, frame by frame, on the client that draws
 * them: nothing is sent, a few sums a frame. Pure.
 */
public final class Sway {
    /** The way walked in a second (blocks) from which a figure behind the back closes, and the one below which it may come back. */
    static final double WALKS = 0.7;
    static final double STANDS = 0.35;
    /** The rest before it begins to come back, how long it takes to be whole, and how long to close (seconds). */
    static final double REST = 0.5;
    static final double MANIFEST = 2.8;
    static final double CLOSE = 0.4;
    /** The most anything leans (blocks at a block's height). */
    static final double MOST = 0.85;
    /** The most a fall lifts it: what is tall already is stretched the most. */
    static final double RISE = 0.28;
    /** A way this long in one frame is a jump to another place, not a movement (blocks). */
    private static final double JUMP = 6.0;
    private static final double PULL = 13.0;
    private static final double DAMP = 0.42;

    /** How far what stands a block above the head is from where it would stand, and how far (radians) it is turned from it. */
    public double x;
    public double y;
    public double z;
    public double twist;
    /** How fast they go: 0 standing, 1 at a run. */
    public double pace;
    /** The shock of a landing, a blow or a sudden stop, dying away. */
    public double jolt;
    /** How far the figure behind the back is there: 0 gone, 1 whole. */
    public double shown;
    /** The seconds a head effect is ahead of the clock: it burns faster the faster they go, without ever skipping. */
    public double ahead;

    private boolean known;
    private double px;
    private double py;
    private double pz;
    private double yaw;
    private int deck;
    private double ox;
    private double oy;
    private double oz;
    private double vx;
    private double vy;
    private double vz;
    private double sx;
    private double sy;
    private double sz;
    private double st;
    private double walk;
    private double rest;

    /** What stands behind the back begins anew (another one was put on). */
    public void again() {
        this.shown = 0.0;
        this.rest = REST * 0.5;
    }

    /**
     * {@code dt} seconds on: they are at ({@code x}, {@code y}, {@code z}), facing {@code yaw} (radians), and at ({@code ox}, {@code oy},
     * {@code oz}) of the deck {@code deck} they stand on (the same point and 0 ashore): a ship under way carries whoever stands still, and
     * they still stand.
     */
    public void step(double dt, double x, double y, double z, double yaw, int deck, double ox, double oy, double oz) {
        double far = Math.abs(x - this.px) + Math.abs(y - this.py) + Math.abs(z - this.pz);
        if (!this.known || dt > 0.5 || far > JUMP) {
            this.known = true;
            this.keep(x, y, z, yaw, deck, ox, oy, oz);
            this.vx = this.vy = this.vz = 0.0;
            this.sx = this.sy = this.sz = this.st = 0.0;
            this.x = this.y = this.z = this.twist = this.pace = this.jolt = 0.0;
            return;
        }
        if (dt <= 0.0) {
            return; // the game stands still
        }
        double nx = (x - this.px) / dt;
        double ny = (y - this.py) / dt;
        double nz = (z - this.pz) / dt;
        double spin = Math.IEEEremainder(yaw - this.yaw, 2 * Math.PI) / dt;
        double own = deck == this.deck ? Math.sqrt((ox - this.ox) * (ox - this.ox) + (oz - this.oz) * (oz - this.oz)) / dt + Math.max(0.0, Math.abs(oy - this.oy) / dt - 1.2) : 0.0;
        this.keep(x, y, z, yaw, deck, ox, oy, oz);

        double soft = 1.0 - Math.exp(-dt * 14.0);
        double shock = Math.sqrt((nx - this.vx) * (nx - this.vx) + (ny - this.vy) * (ny - this.vy) + (nz - this.vz) * (nz - this.vz));
        this.vx += (nx - this.vx) * soft;
        this.vy += (ny - this.vy) * soft;
        this.vz += (nz - this.vz) * soft;
        this.jolt = Math.max(this.jolt * Math.exp(-dt * 3.2), Math.min(1.0, Math.max(0.0, shock - 4.0) / 6.0));
        double speed = Math.sqrt(this.vx * this.vx + this.vz * this.vz);
        this.pace += (Math.min(1.0, speed / 5.6) - this.pace) * (1.0 - Math.exp(-dt * 6.0));
        this.ahead = (this.ahead + dt * 0.7 * this.pace) % 7200.0;

        double tx = -this.vx * 0.11;
        double tz = -this.vz * 0.11;
        double flat = Math.sqrt(tx * tx + tz * tz);
        double cut = flat > MOST ? MOST / flat : 1.0;
        this.spring(dt, tx * cut, Math.max(-0.25, Math.min(RISE, -this.vy * 0.06)), tz * cut, Math.max(-1.1, Math.min(1.1, -spin * 0.12)));

        this.walk += (own - this.walk) * (1.0 - Math.exp(-dt * 18.0));
        if (this.walk > WALKS || this.walk > STANDS && this.rest <= 0.0) {
            this.rest = 0.0;
            this.shown = Math.max(0.0, this.shown - dt / CLOSE);
        } else {
            this.rest += dt;
            if (this.rest > REST) {
                this.shown = Math.min(1.0, this.shown + dt / MANIFEST);
            }
        }
    }

    private void keep(double x, double y, double z, double yaw, int deck, double ox, double oy, double oz) {
        this.px = x;
        this.py = y;
        this.pz = z;
        this.yaw = yaw;
        this.deck = deck;
        this.ox = ox;
        this.oy = oy;
        this.oz = oz;
    }

    private void spring(double dt, double tx, double ty, double tz, double tt) {
        int n = Math.max(1, (int) Math.ceil(dt * 90.0));
        double h = dt / n;
        for (int i = 0; i < n; i++) {
            this.sx += ((tx - this.x) * PULL * PULL - 2 * DAMP * PULL * this.sx) * h;
            this.sy += ((ty - this.y) * PULL * PULL - 2 * DAMP * PULL * this.sy) * h;
            this.sz += ((tz - this.z) * PULL * PULL - 2 * DAMP * PULL * this.sz) * h;
            this.st += ((tt - this.twist) * PULL * PULL - 2 * DAMP * PULL * this.st) * h;
            this.x += this.sx * h;
            this.y += this.sy * h;
            this.z += this.sz * h;
            this.twist += this.st * h;
        }
    }
}
