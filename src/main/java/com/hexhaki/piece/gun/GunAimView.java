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
package com.hexhaki.piece.gun;

import com.hexhaki.piece.sword.DrawView;
import com.hexhaki.piece.sword.HolsterView;

/**
 * A pistol in the first person (pure, tested; client/gun/GunHand draws it, tools/preview/GunEyes renders it), in the first-person hand's
 * view space (blocks: x right, y up, -z ahead). The hand is closed round the grip ({@link #GRASP}: the fist's centre is the grip's middle),
 * the lock and the barrel ahead of it and over it, the forearm coming in from under the lower right of the view. Relaxed, the whole gun is
 * in view at the lower right, level and pointing ahead, a little inward; aimed ({@code aim} 0 to 1, eased by the client) it comes to the
 * middle, its muzzle just under the crosshair and the barrel on the centre line far ahead ({@link #CONVERGE}). A shot kicks it: the
 * muzzle flicks up and the gun comes back toward the eye, settling. The reload (as the third person's, GunAnims): the barrel tips up and
 * left round the fist, the left forearm comes up from below with the lead ball, holds it over the muzzle, presses it in and goes; the
 * gun comes back into the aim. The first-person arm is a bare 12 px box: its cut-off shoulder end is kept under the bottom of the view
 * in every frame (GunTests). The gun's frame and the arms' are given as the steps the game's pose takes (HolsterView.MOVE,
 * DrawView.ROTATE); the arms' as renderRightHand / renderLeftHand draw them (DrawView.rightArm, leftArm).
 */
public final class GunAimView {
    /** Aimed: the trigger's place (blocks), and how far ahead the barrel meets the view's centre line. */
    public static final double[] AIM_TRIGGER = {0.08, -0.26, -1.0};
    public static final double CONVERGE = 30.0;
    /** The wrist's cant while aiming (degrees, the gun's top rolled to the left): the lock's side turned a little to the eye. */
    static final double CANT = 6.0;
    /** The relaxed hold: the whole gun and the hand on it in view at the lower right, the barrel level and ahead, a touch to the left (degrees). */
    static final double[] LOW_TRIGGER = {0.36, -0.348, -0.92};
    static final double LOW_DIP = 0.0;
    static final double LOW_LEFT = 5.0;
    /**
     * Where the right arm comes from, aimed and relaxed: the elbow, behind the hand and under the view's lower right corner, so that the
     * forearm runs straight back from the grip, in line with the barrel, toward the eye. (Out to the side of the gun, it would cross under the handle and carry it on the sleeve.)
     */
    static final double[] AIM_SHOULDER = {0.26, -0.92, 0.20};
    static final double[] LOW_SHOULDER = {0.56, -0.86, 0.35};
    /** The shot's kick: the muzzle up (degrees), the gun back toward the eye and up (blocks); how fast it settles (a tick). */
    static final double KICK_UP = 17.0;
    static final double KICK_BACK = 0.075;
    static final double KICK_RISE = 0.022;
    static final double SETTLE = 0.7;
    /**
     * The reload: the pistol held across before the body, the fist on its grip at the lower right, the barrel to the left and tipped up a
     * little (degrees), the whole gun and both hands in view; its ticks in and out.
     */
    static final double[] RELOAD_TRIGGER = {0.40, -0.36, -0.80};
    static final double RELOAD_UP = 15.0;
    static final double RELOAD_LEFT = 68.0;
    /** ... how far the forearm turns into the gun's line meanwhile. */
    static final double RELOAD_ALONG = 0.2;
    static final float RELOAD_IN = 5.0F;
    static final float RELOAD_OUT = 6.0F;
    /**
     * The left arm: the way its forearm runs into the fist (up from below, a little forward and in from the left), the way the back of its hand
     * faces (away from the eye: the ball in its fingertips is seen), where it waits below the lower left, the belt it takes the ball
     * from, how far it presses the ball into the muzzle (blocks).
     */
    static final double[] L_WAY = {0.10, 1.20, -0.90};
    static final double[] L_BACK = {0.0, -0.45, -1.0};
    static final double[] LEFT_AWAY = {-0.50, -0.80, -0.50};
    static final double[] BELT = {-0.30, -0.62, -0.48};
    static final double PUSH = 0.035;
    /** How far over the mouth the ball is held before it goes in (blocks, along the barrel). */
    static final double OVER = 0.09;
    /** When the left hand starts up, and is gone again (reload ticks; the ball's own moments are GunAnims'). */
    static final float LEFT_FROM = 1.5F;
    static final float LEFT_GONE = 20.0F;
    /**
     * Where the fist's centre is on a pistol's grip (the gun's px): its middle. A grip is hardly longer than the fist is broad: all of it is
     * in the hand, the trigger before the fingers and the barrel over them. The named pistols' grips reach a little lower.
     */
    static final double[] GRASP = {0.0, -1.1, 0.6};
    static final double[] LONG_GRASP = {0.0, -1.3, 0.8};
    /** The left fingertips (arm px, GunLayer FINGERTIP); a pistol's trigger and muzzle. */
    static final double[] FINGERTIP = {-2.0, 1.9, -1.9};
    public static final double[] TRIGGER = {0.0, -0.3, -2.8};
    public static final double[] MUZZLE = {0.0, 2.2, -15.1};
    static final double PX = 1.0 / 16.0;
    /** How much larger than in the third person a pistol is drawn beside the eye's own broad fist (a long gun: RifleAimView), and its blocks a model px so. */
    private static final float LARGER = 1.6F;
    static final float SIZE = Gun.SCALE * LARGER;

    private GunAimView() {
    }

    /** How much larger than in the third person {@code gun} is drawn in the first. */
    public static float larger(Gun gun) {
        return gun != null && gun.twoHanded() ? RifleAimView.LARGER : LARGER;
    }

    /**
     * The view: the steps to the gun's frame (its model px at its pivot, scaled by the renderer), to the right arm, to the left arm
     * and to the ball in its fingertips (null when not there), the muzzle and the barrel's way (view space), how far the ball is into
     * the muzzle (GunAnims.ballInMuzzle, -1 none), the kick (0 to 1).
     */
    public record View(float[][] gun, float[][] right, float[][] left, float[][] ball, double[] muzzle, double[] way, float ballIn, double kick) {
    }

    /**
     * The hand is drawn at its own field of view (70 degrees) and the world at the player's, closed by the aim: a point of the hand's
     * view space (x, y, z) shows on the screen where the world's point (x k, y k, z) of the view's space does, k this.
     */
    public static double fovScale(double worldFov, double handFov) {
        return Math.tan(Math.toRadians(worldFov) / 2.0) / Math.tan(Math.toRadians(handFov) / 2.0);
    }

    /** The shot's kick {@code ticks} into a fire clip: snapping up in a tick from the shot (GunRules.AIM), settling after. */
    public static double kick(int anim, float ticks) {
        if (!GunAnims.firing(anim) || ticks < GunRules.AIM) {
            return 0.0;
        }
        double t = ticks - GunRules.AIM;
        return t < 1.0 ? smooth(t) : Math.exp(-(t - 1.0) * SETTLE);
    }

    /** How far into the reload's lowered pose the gun is (0 aimed, 1 down with the muzzle up) {@code ticks} into it. */
    public static double reload(int anim, float ticks) {
        if (anim != GunAnims.RELOAD) {
            return 0.0;
        }
        return Math.min(smooth(ticks / RELOAD_IN), smooth((GunRules.RELOAD - ticks) / RELOAD_OUT));
    }

    /** 4.9.4: {@code gun}'s view: a long gun's its own ({@link RifleAimView}: shouldered, both hands), a pistol's as below. */
    public static View view(Gun gun, float aim, int anim, float ticks, boolean slim, float equip, float age) {
        return gun != null && gun.twoHanded() ? RifleAimView.view(aim, anim, ticks, slim, equip, age)
            : view(gun != null && gun.rank() >= 0 ? LONG_GRASP : GRASP, aim, anim, ticks, slim, equip, age);
    }

    public static View view(float aim, int anim, float ticks, boolean slim, float equip, float age) {
        return view(GRASP, aim, anim, ticks, slim, equip, age);
    }

    private static View view(double[] grasp, float aim, int anim, float ticks, boolean slim, float equip, float age) {
        double a = Math.max(0.0, Math.min(1.0, aim));
        double r = reload(anim, ticks);
        double k = kick(anim, ticks);
        // the aimed (or rising) trigger and way: on the far centre line, dipped when low
        double[] aimP = lerp(LOW_TRIGGER, AIM_TRIGGER, a);
        double[] aimWay = turn(norm(sub(new double[] {0.0, 0.0, -CONVERGE}, aimP)), LOW_LEFT * (1.0 - a), -LOW_DIP * (1.0 - a));
        // the reload's: the barrel tipped up round the fist
        double[] reloadWay = turn(new double[] {0.0, 0.0, -1.0}, RELOAD_LEFT, RELOAD_UP);
        double[] reloadP = RELOAD_TRIGGER;
        // between them, kicked back and up, breathing, lowered with the game's equip
        double[] p = lerp(aimP, reloadP, r);
        p = add(p, new double[] {0.0, KICK_RISE * k + 0.004 * Math.sin(age * 0.08), KICK_BACK * k});
        p = add(p, new double[] {0.0, -0.6 * equip, 0.0});
        double[] way = norm(lerp(aimWay, reloadWay, r));
        way = turn(way, 0.25 * Math.sin(age * 0.05), KICK_UP * k);
        double[][] gun = canted(gunFrame(way), CANT * a * (1.0 - r));
        double[] up = gun[1];
        double[] muzzle = add(p, rot(gun, scale(sub(MUZZLE, TRIGGER), SIZE)));
        float[][] gunSteps = {
            {HolsterView.MOVE, (float) p[0], (float) p[1], (float) p[2]},
            rotate(quat(gun)),
            {HolsterView.MOVE, (float) (-TRIGGER[0] * SIZE), (float) (-TRIGGER[1] * SIZE), (float) (-TRIGGER[2] * SIZE)}};
        // the right fist closed round the grip, the back of the hand to the gun's top; its forearm from the elbow
        double[] shoulder = lerp(LOW_SHOULDER, AIM_SHOULDER, a);
        double[] fist = add(p, rot(gun, scale(sub(grasp, TRIGGER), SIZE)));
        double[][] arm = armFrame(norm(lerp(norm(sub(fist, shoulder)), way, RELOAD_ALONG * r)), scale(up, -1.0));
        float[][] right = DrawView.rightArm(new DrawView.Frame(fist, quat(arm)), slim);
        // the left hand in the reload: up from the belt with the ball, to the muzzle, pressing it in, away
        float[][] left = null;
        float[][] ball = null;
        if (anim == GunAnims.RELOAD && ticks >= LEFT_FROM && ticks < LEFT_GONE) {
            double[] tip = leftTip(muzzle, way, ticks);
            double[][] larm = armFrame(norm(L_WAY), norm(L_BACK));
            double[] lfist = sub(tip, rot(larm, scale(FINGERTIP, PX)));
            left = DrawView.leftArm(new DrawView.Frame(lfist, quat(larm)), slim);
            if (GunAnims.ballInHand(anim, ticks)) {
                ball = new float[][] {{HolsterView.MOVE, (float) tip[0], (float) tip[1], (float) tip[2]}};
            }
        }
        return new View(gunSteps, right, left, ball, muzzle, way, GunAnims.ballInMuzzle(anim, ticks), k);
    }

    /** The left fingertips {@code ticks} into the reload: down to the belt, up with the ball to the muzzle's mouth, pressing, away. */
    static double[] leftTip(double[] muzzle, double[] way, float ticks) {
        double[] mouth = add(muzzle, scale(way, 0.045));
        if (ticks < GunAnims.BALL_FROM) {
            return lerp(LEFT_AWAY, BELT, smooth((ticks - LEFT_FROM) / (GunAnims.BALL_FROM - LEFT_FROM)));
        }
        if (ticks < GunAnims.BALL_AT) {
            double t = smooth((ticks - GunAnims.BALL_FROM) / (double) (GunAnims.BALL_AT - GunAnims.BALL_FROM));
            // over the mouth first, then straight down the barrel's line into it
            double[] over = add(mouth, scale(way, OVER));
            return t < 0.8 ? lerp(BELT, over, smooth(t / 0.8)) : lerp(over, mouth, smooth((t - 0.8) / 0.2));
        }
        if (ticks < GunAnims.BALL_HOME) {
            return add(mouth, scale(way, -PUSH * smooth((ticks - GunAnims.BALL_AT) / (double) (GunAnims.BALL_HOME - GunAnims.BALL_AT))));
        }
        double[] pressed = add(mouth, scale(way, -PUSH));
        return lerp(pressed, LEFT_AWAY, smooth((ticks - GunAnims.BALL_HOME) / (LEFT_GONE - GunAnims.BALL_HOME)));
    }

    /** The gun's frame rolled {@code degrees} about its barrel (its top to the left, seen from behind). */
    static double[][] canted(double[][] gun, double degrees) {
        double c = Math.cos(Math.toRadians(degrees));
        double s = Math.sin(Math.toRadians(degrees));
        double[] x = add(scale(gun[0], c), scale(gun[1], s));
        double[] y = add(scale(gun[1], c), scale(gun[0], -s));
        return new double[][] {x, y, gun[2]};
    }

    /** The gun's model axes (top +y, barrel -z) as columns, its barrel along {@code way} and its top as near the view's up as can be. */
    static double[][] gunFrame(double[] way) {
        double[] up = norm(sub(new double[] {0.0, 1.0, 0.0}, scale(way, way[1])));
        double[] gz = scale(way, -1.0);
        return new double[][] {cross(up, gz), up, gz};
    }

    /** An arm's frame (columns x, y, z): y along {@code along} (from the shoulder to the fist), z toward {@code back} across it. */
    static double[][] armFrame(double[] along, double[] back) {
        double[] y = norm(along);
        double[] z = sub(back, scale(y, dot(back, y)));
        if (dot(z, z) < 1.0E-8) {
            z = sub(new double[] {0.0, 0.0, 1.0}, scale(y, y[2]));
        }
        z = norm(z);
        double[] x = cross(y, z);
        return new double[][] {x, y, z};
    }

    /** {@code v} turned {@code yaw} degrees to the left and {@code pitch} up (about the view's up, then across it). */
    static double[] turn(double[] v, double yaw, double pitch) {
        double a = Math.toRadians(yaw);
        double[] y = {v[0] * Math.cos(a) + v[2] * Math.sin(a), v[1], -v[0] * Math.sin(a) + v[2] * Math.cos(a)};
        double flat = Math.hypot(y[0], y[2]);
        double now = Math.atan2(y[1], flat) + Math.toRadians(pitch);
        now = Math.max(-1.5, Math.min(1.5, now));
        double s = flat < 1.0E-9 ? 0.0 : 1.0 / flat;
        return new double[] {y[0] * s * Math.cos(now), Math.sin(now), y[2] * s * Math.cos(now)};
    }

    static float[] rotate(double[] q) {
        double w = Math.max(-1.0, Math.min(1.0, q[3]));
        double angle = 2.0 * Math.acos(w);
        double s = Math.sqrt(Math.max(0.0, 1.0 - w * w));
        double[] axis = s < 1.0E-8 ? new double[] {1.0, 0.0, 0.0} : new double[] {q[0] / s, q[1] / s, q[2] / s};
        return new float[] {DrawView.ROTATE, (float) Math.toDegrees(angle), (float) axis[0], (float) axis[1], (float) axis[2]};
    }

    /** The quaternion (x, y, z, w) of the rotation whose columns are {@code c}. */
    static double[] quat(double[][] c) {
        double m00 = c[0][0], m11 = c[1][1], m22 = c[2][2];
        double m01 = c[1][0], m02 = c[2][0], m10 = c[0][1], m12 = c[2][1], m20 = c[0][2], m21 = c[1][2];
        double tr = m00 + m11 + m22;
        double x;
        double y;
        double z;
        double w;
        if (tr > 0) {
            double s = Math.sqrt(tr + 1.0) * 2;
            w = 0.25 * s;
            x = (m21 - m12) / s;
            y = (m02 - m20) / s;
            z = (m10 - m01) / s;
        } else if (m00 > m11 && m00 > m22) {
            double s = Math.sqrt(1.0 + m00 - m11 - m22) * 2;
            w = (m21 - m12) / s;
            x = 0.25 * s;
            y = (m01 + m10) / s;
            z = (m02 + m20) / s;
        } else if (m11 > m22) {
            double s = Math.sqrt(1.0 + m11 - m00 - m22) * 2;
            w = (m02 - m20) / s;
            x = (m01 + m10) / s;
            y = 0.25 * s;
            z = (m12 + m21) / s;
        } else {
            double s = Math.sqrt(1.0 + m22 - m00 - m11) * 2;
            w = (m10 - m01) / s;
            x = (m02 + m20) / s;
            y = (m12 + m21) / s;
            z = 0.25 * s;
        }
        double n = Math.sqrt(x * x + y * y + z * z + w * w);
        return new double[] {x / n, y / n, z / n, w / n};
    }

    /** {@code v} by the rotation whose columns are {@code c}. */
    static double[] rot(double[][] c, double[] v) {
        return new double[] {c[0][0] * v[0] + c[1][0] * v[1] + c[2][0] * v[2], c[0][1] * v[0] + c[1][1] * v[1] + c[2][1] * v[2],
            c[0][2] * v[0] + c[1][2] * v[1] + c[2][2] * v[2]};
    }

    static double smooth(double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        return t * t * (3.0 - 2.0 * t);
    }

    static double[] lerp(double[] a, double[] b, double t) {
        return new double[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    static double[] add(double[] a, double[] b) {
        return new double[] {a[0] + b[0], a[1] + b[1], a[2] + b[2]};
    }

    static double[] sub(double[] a, double[] b) {
        return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
    }

    static double[] scale(double[] a, double s) {
        return new double[] {a[0] * s, a[1] * s, a[2] * s};
    }

    static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    static double[] cross(double[] a, double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    static double[] norm(double[] a) {
        double l = Math.sqrt(dot(a, a));
        return l < 1.0E-12 ? new double[] {0.0, 0.0, -1.0} : scale(a, 1.0 / l);
    }
}
