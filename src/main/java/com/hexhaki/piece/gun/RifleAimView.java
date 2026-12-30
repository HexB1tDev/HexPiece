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
 * A long gun in the first person (pure, tested; client/gun/GunHand draws it as it draws the pistol's, tools/preview/GunEyes renders it),
 * in the first-person hand's view space (blocks: x right, y up, -z ahead). Relaxed, it is carried ready across the lower right of the view
 * in both hands: the right closed round the wrist of the stock, the left under the fore-end, its forearm coming in from the lower left,
 * the barrel ahead and a little across. Aimed, its butt is in the shoulder, the barrel running up to just under the crosshair and on the
 * centre line far ahead ({@link GunAimView#CONVERGE}). A shot kicks the whole rifle back into the shoulder and the muzzle up, slower to
 * settle than the pistol's. The reload (the third person's, GunAnims): the rifle stood up before the body on its butt, the muzzle up to
 * the left; the left hand takes a ball from the belt, holds it over the muzzle and presses it in; it takes the barrel and the rifle is
 * knocked down once on its butt to seat the ball; the rifle comes half up, the left thumb draws the hammer back, the left hand goes back
 * under the fore-end and the rifle back into the shoulder. The arms are the game's 12 px boxes: their cut-off shoulder ends are kept off
 * the screen (GunTests).
 */
public final class RifleAimView {
    static final Gun GUN = Gun.LONGARM;
    /** Aimed: the trigger's place (blocks), the butt behind it in the shoulder. */
    public static final double[] AIM_TRIGGER = {0.11, -0.20, -0.78};
    /** The wrist's cant while aiming (degrees): a touch, the lock's side to the eye. */
    static final double CANT = 5.0;
    /** The relaxed hold: ready in both hands, the trigger at the lower right, the muzzle ahead and to the left, a little down (degrees). */
    static final double[] LOW_TRIGGER = {0.40, -0.30, -0.84};
    static final double LOW_DIP = 2.0;
    static final double LOW_LEFT = 17.0;
    /** Where the arms come from: the right elbow behind and below its hand, the left under the lower left of the view. */
    static final double[] AIM_SHOULDER = {0.46, -1.15, -0.05};
    static final double[] LOW_SHOULDER = {0.80, -1.10, 0.05};
    static final double[] LEFT_SHOULDER = {-0.24, -1.25, -0.50};
    /** Where the left forearm comes from while it loads (from the lower left, behind the hand): its cut end always under the view. */
    static final double[] LOAD_SHOULDER = {-0.36, -0.90, 0.04};
    /** The shot's kick: the muzzle up (degrees), the rifle back into the shoulder and up (blocks); how fast it settles (a tick). */
    static final double KICK_UP = 9.0;
    static final double KICK_BACK = 0.06;
    static final double KICK_RISE = 0.03;
    static final double SETTLE = 0.42;
    /** The reload: the rifle stood up before the body (its trigger low in the middle, the barrel tipped up and to the left). */
    static final double[] STAND_TRIGGER = {0.50, -1.39, 0.04};
    static final double STAND_UP = 50.0;
    static final double STAND_LEFT = 40.0;
    /** Half up for the cocking: the lock before the eye, low at the right. */
    static final double[] COCK_TRIGGER = {0.15, -0.32, -0.42};
    static final double COCK_UP = 10.0;
    static final double COCK_LEFT = 18.0;
    /** The knock on the butt: how far the rifle drops (blocks). */
    static final double THUMP = 0.11;
    /** Reload ticks: the rifle up, the cocking pose from and to, back into the aim. */
    static final float STAND_IN = 7.0F;
    static final float COCK_FROM = 36.0F;
    static final float COCK_IN = 42.0F;
    static final float AIM_FROM = 50.0F;
    /** The left hand's places off the rifle: below the lower left, the belt (the pouch of balls). */
    static final double[] LEFT_AWAY = {-0.52, -0.95, -0.42};
    static final double[] BELT = {-0.32, -0.74, -0.46};
    /** How far over the mouth the ball is held before it goes in, and how far it is pressed (blocks along the barrel). */
    static final double OVER = 0.08;
    static final double PUSH = 0.035;
    /** How far the thumb draws the hammer back (blocks along the barrel). */
    static final double DRAW = 0.035;
    /** Where the right fist's centre is (the rifle's px), under the wrist of the stock and to its right, which lies in it: the stock is seen whole; the left fingertips (arm px: the ball's and the thumb's place). */
    static final double[] GRASP = {0.6, -2.6, 0.9};
    static final double[] FINGERTIP = {-2.0, 1.9, -1.9};
    /** Where the left hand holds the fore-end (the rifle's px): a little nearer than the third person's, whose arm is the longer. */
    static final float[] FORE = {0.0F, 0.3F, -8.5F};
    /** The left fist under the fore-end (arm px from its middle to the rifle's underside): the rifle lies in the open palm. */
    static final double[] REST = {0.0, 0.4, -1.1};
    static final double PX = 1.0 / 16.0;
    /** How much larger than in the third person a long gun is drawn, and its blocks a model px so. */
    static final float LARGER = 1.45F;
    static final float SIZE = Gun.SCALE * LARGER;

    private RifleAimView() {
    }

    /** The shot's kick {@code ticks} into a fire clip: up in a tick from the shot, settling after (0 to 1). */
    public static double kick(int anim, float ticks) {
        int aim = GUN.spec().aim();
        if (!GunAnims.firing(anim) || ticks < aim) {
            return 0.0;
        }
        double t = ticks - aim;
        return t < 1.0 ? GunAimView.smooth(t) : Math.exp(-(t - 1.0) * SETTLE);
    }

    /** A pose of the rifle: its trigger's place and the barrel's way (view space). */
    record Pose(double[] p, double[] way, double cant) {
    }

    static Pose aimed(double a, double age) {
        double[] p = GunAimView.lerp(LOW_TRIGGER, AIM_TRIGGER, a);
        double[] way = GunAimView.norm(GunAimView.sub(new double[] {0.0, 0.0, -GunAimView.CONVERGE}, p));
        way = GunAimView.turn(way, LOW_LEFT * (1.0 - a), -LOW_DIP * (1.0 - a));
        p = GunAimView.add(p, new double[] {0.0, 0.003 * Math.sin(age * 0.07), 0.0});
        way = GunAimView.turn(way, 0.18 * Math.sin(age * 0.045), 0.12 * Math.sin(age * 0.06));
        return new Pose(p, way, CANT * a);
    }

    static Pose stand() {
        return new Pose(STAND_TRIGGER, GunAimView.turn(new double[] {0.0, 0.0, -1.0}, STAND_LEFT, STAND_UP), 0.0);
    }

    static Pose cock() {
        return new Pose(COCK_TRIGGER, GunAimView.turn(new double[] {0.0, 0.0, -1.0}, COCK_LEFT, COCK_UP), 0.0);
    }

    static Pose mix(Pose a, Pose b, double t) {
        return new Pose(GunAimView.lerp(a.p, b.p, t), GunAimView.norm(GunAimView.lerp(a.way, b.way, t)), a.cant + (b.cant - a.cant) * t);
    }

    /** The rifle's pose {@code ticks} into the reload (from and back to {@code aim}). */
    static Pose reloadPose(Pose aim, float ticks) {
        Pose stand = stand();
        if (ticks < STAND_IN) {
            return mix(aim, stand, GunAimView.smooth(ticks / STAND_IN));
        }
        GunRules.Spec spec = GUN.spec();
        if (ticks < COCK_FROM) {
            // the knock: down hard in two ticks, back up in three
            double drop = 0.0;
            float k = ticks - (spec.thumpAt() - 2);
            if (k >= 0.0F && k < 2.0F) {
                drop = THUMP * GunAimView.smooth(k / 2.0F) * GunAimView.smooth(k / 2.0F);
            } else if (k >= 2.0F && k < 5.0F) {
                drop = THUMP * (1.0 - GunAimView.smooth((k - 2.0F) / 3.0F));
            }
            return new Pose(GunAimView.add(stand.p, new double[] {0.0, -drop, 0.0}), stand.way, 0.0);
        }
        Pose cock = cock();
        if (ticks < COCK_IN) {
            return mix(stand, cock, GunAimView.smooth((ticks - COCK_FROM) / (COCK_IN - COCK_FROM)));
        }
        if (ticks < AIM_FROM) {
            return cock;
        }
        return mix(cock, aim, GunAimView.smooth((ticks - AIM_FROM) / (spec.reload() - AIM_FROM)));
    }

    /** A point of the rifle (model px) in view space, the rifle at {@code gun} (its frame's columns) with its trigger at {@code p}. */
    static double[] at(double[] p, double[][] gun, float[] model) {
        float[] trigger = GUN.trigger();
        double[] d = {(model[0] - trigger[0]) * SIZE, (model[1] - trigger[1]) * SIZE, (model[2] - trigger[2]) * SIZE};
        return GunAimView.add(p, GunAimView.rot(gun, d));
    }

    public static GunAimView.View view(float aim, int anim, float ticks, boolean slim, float equip, float age) {
        double a = Math.max(0.0, Math.min(1.0, aim));
        Pose pose = aimed(a, age);
        boolean reloading = anim == GunAnims.RELOAD;
        if (reloading) {
            pose = reloadPose(pose, ticks);
        }
        double k = kick(anim, ticks);
        double[] p = GunAimView.add(pose.p, new double[] {0.0, KICK_RISE * k, KICK_BACK * k});
        p = GunAimView.add(p, new double[] {0.0, -0.6 * equip, 0.0});
        double[] way = GunAimView.turn(pose.way, 0.0, KICK_UP * k);
        double[][] gun = GunAimView.canted(GunAimView.gunFrame(way), pose.cant);
        double[] up = gun[1];
        float[] trigger = GUN.trigger();
        double[] muzzle = at(p, gun, GUN.muzzle());
        float[][] gunSteps = {
            {HolsterView.MOVE, (float) p[0], (float) p[1], (float) p[2]},
            GunAimView.rotate(GunAimView.quat(gun)),
            {HolsterView.MOVE, -trigger[0] * SIZE, -trigger[1] * SIZE, -trigger[2] * SIZE}};
        // the right fist round the wrist of the stock; its forearm from the shoulder (in the reload's stand along the rifle, below it)
        double stood = reloading ? standing(ticks) : 0.0;
        double[] shoulder = GunAimView.lerp(LOW_SHOULDER, AIM_SHOULDER, a);
        double[] fist = at(p, gun, new float[] {(float) GRASP[0], (float) GRASP[1], (float) GRASP[2]});
        double[][] arm = GunAimView.armFrame(GunAimView.norm(GunAimView.lerp(GunAimView.norm(GunAimView.sub(fist, shoulder)), way, 0.55 * stood)),
            GunAimView.scale(up, -1.0));
        float[][] right = DrawView.rightArm(new DrawView.Frame(fist, GunAimView.quat(arm)), slim);
        // the left hand: under the fore-end, or (reloading) with the ball, on the barrel, at the hammer
        double[] fore = at(p, gun, FORE);
        double[] mouth = GunAimView.add(muzzle, GunAimView.scale(way, 0.045));
        Left hand = reloading ? left(ticks, p, gun, way, fore, mouth) : new Left(fore, false, 0.0);
        double[] lShoulder = GunAimView.lerp(LEFT_SHOULDER, LOAD_SHOULDER, reloading ? loading(ticks) : 0.0);
        double[] lAlong = GunAimView.norm(GunAimView.sub(hand.at, lShoulder));
        // holding the rifle the back of the hand is down (the palm up under it); with the ball or the hammer, the back to the front
        double[] lBack = GunAimView.norm(GunAimView.lerp(new double[] {0.25, -1.0, 0.15}, new double[] {0.0, -0.45, -1.0}, hand.tip));
        double[][] larm = GunAimView.armFrame(lAlong, lBack);
        double[] offset = GunAimView.scale(GunAimView.lerp(REST, FINGERTIP, hand.tip), PX);
        double[] lfist = GunAimView.sub(hand.at, GunAimView.rot(larm, offset));
        float[][] left = DrawView.leftArm(new DrawView.Frame(lfist, GunAimView.quat(larm)), slim);
        float[][] ball = hand.ball ? new float[][] {{HolsterView.MOVE, (float) hand.at[0], (float) hand.at[1], (float) hand.at[2]}} : null;
        return new GunAimView.View(gunSteps, right, left, ball, muzzle, way, GunAnims.ballInMuzzle(GUN, anim, ticks), k);
    }

    /** How far the rifle is stood up in the reload (0 aimed, 1 on its butt) {@code ticks} into it. */
    static double standing(float ticks) {
        double in = GunAimView.smooth(ticks / STAND_IN);
        double out = 1.0 - GunAimView.smooth((ticks - COCK_FROM) / (COCK_IN - COCK_FROM));
        return Math.min(in, out);
    }

    /** How far the left forearm has gone over to coming from the lower left (the loading's) {@code ticks} into the reload. */
    static double loading(float ticks) {
        double in = GunAimView.smooth((ticks - 1.0F) / 5.0F);
        double out = 1.0 - GunAimView.smooth((ticks - GUN.spec().cockAt()) / (AIM_FROM - GUN.spec().cockAt()));
        return Math.min(in, out);
    }

    /** The left hand: where its fingertips (tip 1) or its knuckles under the fore-end (tip 0) are, and whether the ball is in them. */
    record Left(double[] at, boolean ball, double tip) {
    }

    /** The left hand {@code ticks} into the reload. */
    static Left left(float ticks, double[] p, double[][] gun, double[] way, double[] fore, double[] mouth) {
        GunRules.Spec spec = GUN.spec();
        float from = spec.ballFrom();
        float atMouth = spec.ballAt();
        float home = spec.ballHome();
        double[] barrel = at(p, gun, new float[] {0.0F, 0.4F, -14.7F});
        double[] hammer = at(p, gun, GUN.hammer());
        if (ticks < 2.0F) {
            return new Left(fore, false, 0.0);
        }
        if (ticks < from) {
            // off the fore-end and down to the belt
            double t = GunAimView.smooth((ticks - 2.0F) / (from - 2.0F));
            return new Left(GunAimView.lerp(fore, BELT, t), false, t);
        }
        if (ticks < atMouth) {
            // up with the ball before the body to just over the mouth, then straight down the barrel's line into it
            double t = GunAimView.smooth((ticks - from) / (double) (atMouth - from));
            double[] over = GunAimView.add(mouth, GunAimView.scale(way, OVER));
            double[] tip = t < 0.8 ? GunAimView.lerp(BELT, over, GunAimView.smooth(t / 0.8)) : GunAimView.lerp(over, mouth,
                GunAimView.smooth((t - 0.8) / 0.2));
            return new Left(tip, true, 1.0);
        }
        if (ticks < home) {
            double t = GunAimView.smooth((ticks - atMouth) / (double) (home - atMouth));
            return new Left(GunAimView.add(mouth, GunAimView.scale(way, -PUSH * t)), false, 1.0);
        }
        double[] pressed = GunAimView.add(mouth, GunAimView.scale(way, -PUSH));
        float take = spec.thumpAt() - 3.0F;
        if (ticks < take) {
            // down the barrel to take it for the knock
            double t = GunAimView.smooth((ticks - home) / (take - home));
            return new Left(GunAimView.lerp(pressed, barrel, t), false, 1.0 - t);
        }
        if (ticks < COCK_IN) {
            return new Left(barrel, false, 0.0);
        }
        float cockAt = spec.cockAt();
        if (ticks < cockAt - 2.0F) {
            // off the barrel to the hammer
            double t = GunAimView.smooth((ticks - COCK_IN) / (cockAt - 2.0F - COCK_IN));
            return new Left(GunAimView.lerp(barrel, hammer, t), false, t);
        }
        double[] drawn = GunAimView.add(hammer, GunAimView.scale(way, -DRAW));
        if (ticks < cockAt) {
            return new Left(GunAimView.lerp(hammer, drawn, GunAimView.smooth((ticks - (cockAt - 2.0F)) / 2.0F)), false, 1.0);
        }
        // back under the fore-end
        double t = GunAimView.smooth((ticks - cockAt) / (AIM_FROM - cockAt));
        return new Left(GunAimView.lerp(drawn, fore, t), false, 1.0 - t);
    }
}
