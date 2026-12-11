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
package com.hexhaki.piece.fleet;

/**
 * 4.9.5: an entity's own move against every ship near it, in the world (pure: fleet/Decks hands it what the game's Entity.collide is
 * given, the tests what their simulated bodies do). Each ship near the box clips the move in her own frame (fleet/DeckSolver), one
 * after another in a fixed order (by her id), so two ships side by side both hold it. What comes out goes on to Minecraft's own
 * collision with the world's blocks.
 */
public final class DeckMover {
    /** A ship as a mover meets her: her type, where she is now, and a stable id (her entity id) for the order. */
    public record Hull(ShipType type, Frame frame, int id) {
    }

    private final DeckSolver solver = new DeckSolver();
    private final DeckSolver.Result result = new DeckSolver.Result();
    private final double[] a = new double[3];
    private final double[] b = new double[3];
    /** The move after her solids (world blocks a tick). */
    public double mx;
    public double my;
    public double mz;
    /** It came down on one of her floors. */
    public boolean landed;
    /** Its head met one of her solids. */
    public boolean ceiling;
    /** It stepped up something of hers. */
    public boolean stepped;
    /** The id of the ship it landed on, or -1. */
    public int landedOn;
    /** The walls of hers that held it across: world normals (horizontal, unit). */
    public int hits;
    public final double[] hx = new double[16];
    public final double[] hz = new double[16];

    /**
     * The move (mx, my, mz) of a box (feet's middle x, y, z; half width w; height h) against the ships in {@code hulls} (sorted by id),
     * {@code count} of them.
     */
    public void collide(Hull[] hulls, int count, double x, double y, double z, double w, double h, double mx, double my, double mz,
                        boolean onGround, double step) {
        this.mx = mx;
        this.my = my;
        this.mz = mz;
        this.landed = false;
        this.ceiling = false;
        this.stepped = false;
        this.landedOn = -1;
        this.hits = 0;
        for (int i = 0; i < count; i++) {
            Hull hull = hulls[i];
            ShipType t = hull.type();
            Frame f = hull.frame();
            f.toLocal(x, y, z, this.a);
            double lx = this.a[0];
            double ly = this.a[1];
            double lz = this.a[2];
            double reach = w + Math.abs(this.mx) + Math.abs(this.mz) + step + 1.5;
            if (lx < t.minX - reach || lx > t.maxX + reach || lz < t.minZ - reach || lz > t.maxZ + reach
                || ly > t.maxY + reach || ly + h < t.minY - reach) {
                continue;
            }
            f.vecToLocal(this.mx, this.my, this.mz, this.b);
            this.solver.move(t, lx, ly, lz, w, h, this.b[0], this.b[1], this.b[2], onGround || this.landed, step, this.result);
            if (!this.result.changed) {
                continue; // untouched by her: the move as given, to the last bit
            }
            f.vecToWorld(this.result.dx, this.result.dy, this.result.dz, this.a);
            if (this.result.hits > 0 || this.result.stepped) {
                this.mx = this.a[0];
                this.mz = this.a[2];
            }
            if (this.result.dy != this.b[1]) {
                this.my = this.a[1];
            }
            if (this.result.landed) {
                this.landed = true;
                this.landedOn = hull.id();
            }
            this.ceiling |= this.result.ceiling;
            this.stepped |= this.result.stepped;
            for (int k = 0; k < this.result.hits && this.hits < this.hx.length; k++) {
                f.vecToWorld(this.result.nx[k], 0.0, this.result.nz[k], this.a);
                this.hx[this.hits] = this.a[0];
                this.hz[this.hits] = this.a[2];
                this.hits++;
            }
        }
    }

    /**
     * A velocity after a move held by her walls: its part into each wall taken out (Minecraft zeroes a whole axis when a block holds it;
     * a slanted wall would zero both and stop it dead, so here only the part into the wall goes, as along a straight wall of blocks).
     * Into out[0], out[1] (x, z).
     */
    public void slideVelocity(double vx, double vz, double[] out) {
        for (int k = 0; k < this.hits; k++) {
            double into = vx * this.hx[k] + vz * this.hz[k];
            if (into < 0.0) {
                vx -= into * this.hx[k];
                vz -= into * this.hz[k];
            }
        }
        out[0] = vx;
        out[1] = vz;
    }

    /** The solver (for checks in the tests and the hook's recovery). */
    private final DeckSolver other = new DeckSolver();
    private final double[] c = new double[3];
    private final double[] r = new double[3];
    private double[] depths = new double[8];

    /**
     * 5.8.3: the push (world, into out[0..2]) out of {@code hulls[index]}'s solids of a body (feet's middle x, y, z, world; half width
     * w; height h) not aboard her that her own move has run into (DeckSolver.pushOut): never deeper into another of the hulls than it is
     * now, so one squeezed between two hulls goes out the way they leave it room (else up or down along them where the gap is wider).
     * False when she is not in it, or nothing gets it clear.
     */
    public boolean pushOut(Hull[] hulls, int count, int index, double x, double y, double z, double w, double h, double[] out) {
        Hull hull = hulls[index];
        Frame f = hull.frame();
        f.toLocal(x, y, z, this.a);
        double lx = this.a[0];
        double ly = this.a[1];
        double lz = this.a[2];
        if (this.solver.penetration(hull.type(), lx, ly, lz, w, h) <= DeckSolver.TOUCH) {
            return false;
        }
        if (this.depths.length < count) {
            this.depths = new double[count];
        }
        for (int j = 0; j < count; j++) {
            if (j != index) {
                hulls[j].frame().toLocal(x, y, z, this.b);
                this.depths[j] = Math.max(DeckSolver.TOUCH, this.other.penetration(hulls[j].type(), this.b[0], this.b[1], this.b[2], w, h));
            }
        }
        DeckSolver.Room room = count < 2 ? null : (px, py, pz) -> {
            f.toWorld(px, py, pz, this.b);
            for (int j = 0; j < count; j++) {
                if (j != index) {
                    hulls[j].frame().toLocal(this.b[0], this.b[1], this.b[2], this.c);
                    if (this.other.penetration(hulls[j].type(), this.c[0], this.c[1], this.c[2], w, h) > this.depths[j]) {
                        return false;
                    }
                }
            }
            return true;
        };
        if (!this.solver.pushOut(hull.type(), lx, ly, lz, w, h, room, this.r)) {
            return false;
        }
        f.vecToWorld(this.r[0], this.r[1], this.r[2], out);
        return true;
    }

    public DeckSolver solver() {
        return this.solver;
    }
}
