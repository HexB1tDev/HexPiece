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
 * 4.9.5: where a ship is at one moment: her origin (amidships at the waterline, world blocks) and her heading {@code yaw} (radians,
 * Minecraft's own sense: 0 faces world +Z, as an entity's yRot). docs/Coordinates.md's basis: starboard = (-cos h, 0, -sin h),
 * up = (0, 1, 0), aft = (sin h, 0, -cos h), forward = (-sin h, 0, cos h); world = origin + starboard x + up y + aft z. Pure.
 */
public final class Frame {
    public double x;
    public double y;
    public double z;
    public double yaw;

    public Frame() {
    }

    public Frame(double x, double y, double z, double yaw) {
        this.set(x, y, z, yaw);
    }

    public Frame set(double x, double y, double z, double yaw) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        return this;
    }

    public Frame set(Frame f) {
        return this.set(f.x, f.y, f.z, f.yaw);
    }

    /** A local point (blocks) in the world, into out[0..2]. */
    public void toWorld(double lx, double ly, double lz, double[] out) {
        double c = Math.cos(this.yaw);
        double s = Math.sin(this.yaw);
        out[0] = this.x - c * lx + s * lz;
        out[1] = this.y + ly;
        out[2] = this.z - s * lx - c * lz;
    }

    /** A world point in her frame, into out[0..2]. */
    public void toLocal(double wx, double wy, double wz, double[] out) {
        double c = Math.cos(this.yaw);
        double s = Math.sin(this.yaw);
        double dx = wx - this.x;
        double dz = wz - this.z;
        out[0] = -c * dx - s * dz;
        out[1] = wy - this.y;
        out[2] = s * dx - c * dz;
    }

    /** A local direction in the world (no origin), into out[0..2]. */
    public void vecToWorld(double lx, double ly, double lz, double[] out) {
        double c = Math.cos(this.yaw);
        double s = Math.sin(this.yaw);
        out[0] = -c * lx + s * lz;
        out[1] = ly;
        out[2] = -s * lx - c * lz;
    }

    /** A world direction in her frame, into out[0..2]. */
    public void vecToLocal(double wx, double wy, double wz, double[] out) {
        double c = Math.cos(this.yaw);
        double s = Math.sin(this.yaw);
        out[0] = -c * wx - s * wz;
        out[1] = wy;
        out[2] = s * wx - c * wz;
    }

    /**
     * Where a world point riding with her goes when she moves from {@code from} to {@code to} (its place in her frame kept), into
     * out[0..2]. {@code scratch} holds three doubles.
     */
    public static void carry(Frame from, Frame to, double wx, double wy, double wz, double[] scratch, double[] out) {
        from.toLocal(wx, wy, wz, scratch);
        to.toWorld(scratch[0], scratch[1], scratch[2], out);
    }

    /** Her turn from {@code from} to {@code to} in degrees (Minecraft's yRot sense), the short way round. */
    public static double turnDegrees(Frame from, Frame to) {
        double d = Math.toDegrees(to.yaw - from.yaw);
        d = d % 360.0;
        if (d > 180.0) {
            d -= 360.0;
        } else if (d < -180.0) {
            d += 360.0;
        }
        return d;
    }

    /**
     * 5.8.1: {@code from}'s heading moved by whole turns to the one nearest {@code to}'s (nothing else about it changes: every place in
     * her frame stays where it was). A ship's heading counts her turns (fleet/ShipMotion), but Minecraft adds her entity to a client with
     * it to a 256th of one turn: the tick her first state is played, her heading went from that to the server's, and anything drawn
     * between the two (client/fleet/FleetRenderer, her furniture's aim) spun her round as many whole turns as she had made since she was
     * launched. FleetShip.clientTick unwinds her last frame onto her new one every tick.
     */
    public static void unwind(Frame from, Frame to) {
        double turns = Math.rint((to.yaw - from.yaw) / (2.0 * Math.PI));
        if (turns != 0.0) {
            from.yaw += turns * 2.0 * Math.PI;
        }
    }
}
