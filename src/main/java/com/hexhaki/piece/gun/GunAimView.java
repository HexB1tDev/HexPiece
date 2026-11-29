package com.hexhaki.piece.gun;

import com.hexhaki.piece.sword.DrawView;
import com.hexhaki.piece.sword.HolsterView;

/**
 * 4.2.1 (the owner: "Holding right click with a gun now focuses in first person and zooms a bit"): the gun aimed in first person (pure,
 * tested; client/gun/GunHand draws it, tools/aim_preview.py renders it), in the first-person hand's view space (blocks: x right, y up,
 * -z ahead). Held up, the pistol is in the right hand straight out from a raised shoulder, its sights just under the crosshair, the
 * barrel on the centre line far ahead ({@link #CONVERGE}); before it is up it rises from below the lower right ({@code aim} 0 to 1,
 * eased by the client). A shot kicks it: the muzzle flicks up and the gun comes back toward the eye, settling. The reload (as the third
 * person's, GunAnims): the gun comes down and the muzzle tips up and left, the left hand comes up from the belt with the lead ball,
 * presses it into the muzzle and goes; the gun comes back up on aim. The gun's frame and the arms' are given as the steps the game's
 * pose takes (HolsterView.MOVE, DrawView.ROTATE); the arms' as renderRightHand / renderLeftHand draw them (DrawView.rightArm,
 * leftArm).
 */
public final class GunAimView {
    /** Aimed: the trigger's place, and how far ahead the barrel meets the view's centre line (blocks). */
    public static final double[] AIM_TRIGGER = {0.05, -0.185, -0.46};
    public static final double CONVERGE = 30.0;
    /** Not yet up: the trigger below the lower right, the muzzle dipped (degrees). */
    static final double[] LOW_TRIGGER = {0.34, -0.74, -0.40};
    static final double LOW_DIP = 38.0;
    /** The shoulder the right arm runs from: raised while aiming, the game's own (DrawView.R_SHOULDER) when lowered. */
    static final double[] AIM_SHOULDER = {0.21, -0.40, 0.16};
    static final double[] LOW_SHOULDER = {0.50, -1.0, -0.38};
    /** The shot's kick: the muzzle up (degrees), the gun back toward the eye and up (blocks); how fast it settles (a tick). */
    static final double KICK_UP = 17.0;
    static final double KICK_BACK = 0.075;
    static final double KICK_RISE = 0.022;
    static final double SETTLE = 0.55;
    /** The reload: the trigger's place, the muzzle tipped up and turned left (degrees); its ticks in and out. */
    static final double[] RELOAD_TRIGGER = {0.10, -0.31, -0.40};
    static final double RELOAD_UP = 62.0;
    static final double RELOAD_LEFT = 22.0;
    static final float RELOAD_IN = 5.0F;
    static final float RELOAD_OUT = 6.0F;
    /** The left arm: its shoulder, where it waits below the lower left, the belt it takes the ball from, its push into the muzzle. */
    static final double[] L_SHOULDER = {-0.46, -0.95, -0.30};
    static final double[] LEFT_AWAY = {-0.50, -1.05, -0.55};
    static final double[] BELT = {-0.26, -0.62, -0.40};
    static final double PUSH = 0.035;
    /** When the left hand starts up, and is gone again (reload ticks; the ball's own moments are GunAnims'). */
    static final float LEFT_FROM = 1.5F;
    static final float LEFT_GONE = 20.0F;
    /** Model px: the trigger finger and the left fingertips in their fists (GunLayer FINGER, FINGERTIP), the gun's trigger and muzzle. */
    static final double[] FINGER = {0.0, 1.96, 0.21};
    static final double[] FINGERTIP = {0.0, 2.2, -0.6};
    public static final double[] TRIGGER = {0.0, -0.3, -2.8};
    public static final double[] MUZZLE = {0.0, 2.2, -15.1};
    static final double PX = 1.0 / 16.0;

    private GunAimView() {
    }

    /**
     * The view: the steps to the gun's frame (its model px at its pivot, scaled by the renderer), to the right arm, to the left arm
     * and to the ball in its fingertips (null when not there), the muzzle and the barrel's way (view space), how far the ball is into
     * the muzzle (GunAnims.ballInMuzzle, -1 none), the kick (0 to 1).
     */
    public record View(float[][] gun, float[][] right, float[][] left, float[][] ball, double[] muzzle, double[] way, float ballIn, double kick) {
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

    public static View view(float aim, int anim, float ticks, boolean slim, float equip, float age) {
        double a = Math.max(0.0, Math.min(1.0, aim));
        double r = reload(anim, ticks);
        double k = kick(anim, ticks);
        // the trigger's place: up from below, down into the reload, kicked back and up, breathing, lowered with the game's equip
        double[] p = lerp(lerp(LOW_TRIGGER, AIM_TRIGGER, a), RELOAD_TRIGGER, r);
        p = add(p, new double[] {0.0, KICK_RISE * k + 0.004 * Math.sin(age * 0.08), KICK_BACK * k});
        p = add(p, new double[] {0.0, -0.6 * equip, 0.0});
        // the barrel's way: on the far centre line, dipped when low, up and left in the reload, flicked up by the kick
        double[] onLine = norm(sub(new double[] {0.0, 0.0, -CONVERGE}, p));
        double[] way = turn(onLine, 0.0, -LOW_DIP * (1.0 - a));
        way = norm(lerp(way, turn(onLine, RELOAD_LEFT, RELOAD_UP), r));
        way = turn(way, 0.25 * Math.sin(age * 0.05), KICK_UP * k);
        double[] up = norm(sub(new double[] {0.0, 1.0, 0.0}, scale(way, way[1])));
        // the gun's model axes (top +y, barrel -z) as columns
        double[] gz = scale(way, -1.0);
        double[] gx = cross(up, gz);
        double[][] gun = {gx, up, gz};
        double[] gq = quat(gun);
        double[] muzzle = add(p, rot(gun, scale(sub(MUZZLE, TRIGGER), Gun.SCALE)));
        float[][] gunSteps = {
            {HolsterView.MOVE, (float) p[0], (float) p[1], (float) p[2]},
            rotate(gq),
            {HolsterView.MOVE, (float) (-TRIGGER[0] * Gun.SCALE), (float) (-TRIGGER[1] * Gun.SCALE), (float) (-TRIGGER[2] * Gun.SCALE)}};
        // the right fist round the grip: its arm from the shoulder, the back of the hand to the gun's top
        double[] shoulder = lerp(LOW_SHOULDER, AIM_SHOULDER, a);
        double[] fist = p;
        double[][] arm = null;
        for (int i = 0; i < 3; i++) {
            arm = armFrame(fist, shoulder, scale(up, -1.0));
            fist = sub(p, rot(arm, scale(FINGER, PX)));
        }
        float[][] right = DrawView.rightArm(new DrawView.Frame(fist, quat(arm)), slim);
        // the left hand in the reload: up from the belt with the ball, to the muzzle, pressing it in, away
        float[][] left = null;
        float[][] ball = null;
        if (anim == GunAnims.RELOAD && ticks >= LEFT_FROM && ticks < LEFT_GONE) {
            double[] mouth = add(muzzle, scale(way, 0.045));
            double[] tip;
            if (ticks < GunAnims.BALL_FROM) {
                tip = lerp(LEFT_AWAY, BELT, smooth((ticks - LEFT_FROM) / (GunAnims.BALL_FROM - LEFT_FROM)));
            } else if (ticks < GunAnims.BALL_AT) {
                tip = lerp(BELT, mouth, smooth((ticks - GunAnims.BALL_FROM) / (double) (GunAnims.BALL_AT - GunAnims.BALL_FROM)));
            } else if (ticks < GunAnims.BALL_HOME) {
                tip = add(mouth, scale(way, -PUSH * smooth((ticks - GunAnims.BALL_AT) / (double) (GunAnims.BALL_HOME - GunAnims.BALL_AT))));
            } else {
                double[] pressed = add(mouth, scale(way, -PUSH));
                tip = lerp(pressed, LEFT_AWAY, smooth((ticks - GunAnims.BALL_HOME) / (LEFT_GONE - GunAnims.BALL_HOME)));
            }
            double[] lfist = tip;
            double[][] larm = null;
            for (int i = 0; i < 3; i++) {
                larm = armFrame(lfist, L_SHOULDER, new double[] {0.0, -1.0, 0.0});
                lfist = sub(tip, rot(larm, scale(FINGERTIP, PX)));
            }
            left = DrawView.leftArm(new DrawView.Frame(lfist, quat(larm)), slim);
            if (GunAnims.ballInHand(anim, ticks)) {
                ball = new float[][] {{HolsterView.MOVE, (float) tip[0], (float) tip[1], (float) tip[2]}};
            }
        }
        return new View(gunSteps, right, left, ball, muzzle, way, GunAnims.ballInMuzzle(anim, ticks), k);
    }

    /** An arm's frame (columns x, y, z): y from the shoulder to the fist, z toward {@code back} (the back of the hand) across it. */
    static double[][] armFrame(double[] fist, double[] shoulder, double[] back) {
        double[] y = norm(sub(fist, shoulder));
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
