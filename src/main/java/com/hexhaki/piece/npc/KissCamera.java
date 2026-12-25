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
package com.hexhaki.piece.npc;

/**
 * The camera of a scene for two (pure; client/npc/KissFx looks through it): {@link Kiss}'s own path; hand in hand, where one scene follows
 * another, it goes on from where the one before had it, and the mouse turns it about the two of them.
 */
public final class KissCamera {
    /** How far down and up the mouse takes it (degrees). */
    static final double DOWN = -18.0;
    static final double UP = 52.0;
    /** How fast it comes over from the scene before. */
    private static final double OVER = 0.8;

    private final Kiss kiss;
    private int side = 1;
    /** When a kiss on the lips was let go (ticks in). */
    private double let = 1.0E9;
    /** As the scene before had it: its way round (radians), how far off and how high above what it looks at, and that. */
    private double[] last;
    private double round;
    private double up;

    public KissCamera(Kiss kiss) {
        this.kiss = kiss;
    }

    /** Which side of the two of them it is on (1, -1). */
    public void side(int side) {
        this.side = side < 0 ? -1 : 1;
    }

    /** The kiss was let go {@code t} ticks in. */
    public void let(double t) {
        this.let = t;
    }

    /** It goes on from {@code before}, {@code t} ticks into that one's scene. */
    public void after(KissCamera before, double t) {
        this.side = before.side;
        this.round = before.round;
        this.up = before.up;
        this.last = before.seen(t);
    }

    /** The mouse turned by so many degrees. */
    public void turn(double yaw, double pitch) {
        this.round += yaw;
        this.up = Math.max(DOWN, Math.min(UP, this.up + pitch));
    }

    double[] seen(double t) {
        double[] cam = new double[3];
        double[] aim = new double[3];
        this.kiss.camera(t, this.let, this.side, cam, aim);
        double x = cam[0] - aim[0];
        double z = cam[2] - aim[2];
        double[] now = {Math.atan2(x, z), Math.hypot(x, z), cam[1] - aim[1], aim[0], aim[1], aim[2]};
        double k = this.last == null ? 1.0 : Kiss.out(t * OVER, 100.0);
        if (k < 1.0) {
            now[0] = this.last[0] + Math.IEEEremainder(now[0] - this.last[0], Math.PI * 2.0) * k;
            for (int i = 1; i < now.length; i++) {
                now[i] = this.last[i] + (now[i] - this.last[i]) * k;
            }
        }
        return now;
    }

    /** Its place and what it looks at (the player's frame, as {@link Kiss#camera}), {@code t} ticks in. */
    public void at(double t, double[] cam, double[] aim) {
        double[] now = this.seen(t);
        double a = now[0] + Math.toRadians(this.round);
        double tilt = Math.max(-1.0, Math.min(1.35, Math.atan2(now[2], now[1]) + Math.toRadians(this.up)));
        double far = Math.hypot(now[1], now[2]);
        System.arraycopy(now, 3, aim, 0, 3);
        cam[0] = aim[0] + Math.sin(a) * Math.cos(tilt) * far;
        cam[1] = Math.max(0.25, aim[1] + Math.sin(tilt) * far);
        cam[2] = aim[2] + Math.cos(a) * Math.cos(tilt) * far;
    }
}
