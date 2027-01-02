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
package com.hexhaki.piece.sword;

/**
 * The first-person draw and sheathing, and the drawn blade held between cuts (pure: client/sword/HolsterHand plays it,
 * tools/preview/HiltEyes and tools/draw_preview.py render it from these same frames).
 *
 * <p>The draw (iai's nukitsuke, slow and deliberate): the left hand slides from the handle down to the saya's mouth as the right hand comes up from below and closes on the handle; the left thumb breaks the seal (koiguchi wo
 * kiru), the blade jumping a finger's width out with a glint; a held breath; then the long draw, the blade sliding out along the
 * saya's own curve (sword/SayaSlide) while the left hand draws the saya back (saya-biki); the point leaves the mouth and the blade
 * whips out across the view in one fast arc, edge leading, and settles with its weight into the hand. The sheathing (noto): the blade
 * flicked clean (chiburi), held a beat, swung back and its back laid on the left hand at the mouth, slid home slowly along the curve,
 * the guard clicking home; the right hand lets go and the left closes on the handle again.
 *
 * <p>Every part is a rigid frame (a place in the view, blocks; a turn, a quaternion x, y, z, w) keyed in time with an easing; the blade
 * in the saya is the saya's frame slid along its curve; the right hand gripping is the blade's frame times one fixed grip. The game
 * applies each frame as steps on the hand's pose ({@link HolsterView#MOVE}, {@link #ROTATE}): the arms through the game's own
 * {@code renderLeftHand}/{@code renderRightHand} (their part then moves to its pivot and sways), the katana through its renderer.
 */
public final class DrawView {
    /** A step: rotate by an angle (degrees) about an axis: {4, angle, x, y, z}. */
    public static final int ROTATE = 4;
    /** ... and one that draws what follows out along its own axes: {STRETCH, x, y, z}. */
    public static final int STRETCH = 5;

    /** What is drawn at a moment: the saya's steps, the blade's, the right arm's and the left arm's (null: not drawn), the blade's gleam. */
    public record Pose(float[][] saya, float[][] blade, float[][] right, float[][] left, float shine) {
    }

    /** A rigid frame: where (view, blocks) and its turn (unit quaternion x, y, z, w). */
    public record Frame(double[] p, double[] q) {
    }

    /** The draw's moments for a katana's 28 ticks, scaled to the blade's own length (Gryphon's 32), the blade free at {@link #FREE}. */
    static final float GRIP_AT = 6.0F;
    static final float PUSH_AT = 9.0F;
    static final float HOLD_AT = 11.0F;
    static final float CLEAR_AT = 19.5F;
    static final float FREE = 20.0F;
    static final float DRAW_END = 28.0F;
    /** 2.6.1: how long the empty saya takes to sink out of the view after the draw, or to rise into it before the sheathing (ticks). */
    static final float SINK_TICKS = 5.0F;
    /** Model px out of the saya: the seal broken. */
    static final float PUSH = 1.4F;
    /** The sheathing's moments for a katana's 24 ticks (the guard home at 21). */
    static final float FLICK_AT = 4.0F;
    static final float FLICK_HOLD = 7.0F;
    static final float LAY_AT = 10.0F;
    static final float REST_AT = 12.0F;
    static final float DEEP_AT = 18.0F;
    static final float HOME_AT = 21.0F;
    static final float SHEATHE_END = 24.0F;

    // ------------------------------------------------------------------------------------------------------- the poses, by intent

    /**
     * The drawn blade held between cuts: the grip, the blade's way, its edge (view). The fist low in the right corner, the blade sloped up
     * and away from it, so that the whole of it, point and all, stands in the view and nothing of it before the crosshair.
     */
    static final double[] HELD_WAY = {0.14, 0.16, -1.0};
    static final double[] HELD_THUMB = {-0.28, 1.0, 0.0};
    static final double HELD_COCK = 48.0;
    /**
     * The naginata held between cuts: the fist {@link #POLE_ALONG} model px up its shaft, the shaft sloped away ahead, so that its blade
     * stands in the view beside the crosshair (held upright by a sword's handle, the head would be over the top of the view). Coming off
     * the back it swings in from the right side, where the third person's draw brings it out ({@link #SIDE_GRIP}).
     */
    static final double POLE_ALONG = 1.0;
    static final double[] POLE_WAY = {0.12, 0.13, -1.0};
    static final double[] POLE_THUMB = {-0.36, 1.0, 0.0};
    static final double POLE_COCK = 31.0;
    static final double[] SIDE_GRIP = {1.05, -0.80, -0.62};
    static final double[] SIDE_BLADE = {0.35, 0.92, -0.18};
    static final double[] SIDE_EDGE = {0.4, 0.0, -0.9};
    /** Napoleon held between cuts: his guard is a whole hat, kept low at the right, his edge leading away from the eye and the hook of his blade
     * curving back toward his holder's face, his skull on the side they see. */
    static final double[] HAT_GRIP = {0.66, -0.62, -1.05};
    static final double[] HAT_BLADE = {-0.10, 0.80, -0.58};
    static final double[] HAT_EDGE = {-0.35, 0.0, -0.94};
    /**
     * The right arm as the eye sees it: it swings about {@link #SHOULDER}, below the lower right of the view, the fist {@link #ARM} blocks from
     * it, so that it always comes in from under the view and no end of it is ever seen. The hand is closed on the handle: the blade leaves
     * it over the thumb, turned {@link #ROLL} about its own line (its flat a little to the eye), and all the wrist does is to cock it, from
     * {@link #SQUARE} to the forearm to {@link #PAST} its line (degrees, tools/broad.py's). Only a blade its saya holds is gripped otherwise,
     * as it lies there, the arm up to {@link #ASIDE} out of its plane.
     */
    static final double[] SHOULDER = {0.46, -0.76, 0.08};
    static final double ARM = 1.26;
    static final double ROLL = 38.0;
    static final double SQUARE = 96.0;
    static final double PAST = -26.0;
    static final double ASIDE = 0.55;
    /** Where the right arm waits below the view (its fist), and the left arm's way out to the lower left. */
    static final double[] RIGHT_AWAY = {0.62, -1.15, -0.85};
    static final double[] LEFT_AWAY = {-0.62, -1.15, -0.8};
    /** The left fist at the saya's mouth (model px from the guard down the saya, and above it), the thumb on the guard. */
    static final double MOUTH_DOWN = 3.2;
    static final double MOUTH_OVER = 1.2;
    /** Saya-biki: how far the left hand turns the saya back as the blade comes out (degrees, about the mouth). */
    static final double SAYA_BIKI = 9.0;
    /** ... and how far it draws the saya back along its own line meanwhile (model px), so the right hand need not reach so far. */
    static final double SAYA_PULL = 7.0;
    /** ... and how far it turns it over about its own line (degrees). */
    static final double TURNED_OVER = 80.0;
    /**
     * 2.6.1 (the owner, on 2.6.0's draw: "wtf is this sequence", the blade flipping up, right, up again in a tick and a half): once the
     * point leaves the mouth the blade rises in ONE arc, its point turning one way only (clockwise in the view) from the saya's line to
     * the held blade, never pointing at the camera; this is what the arc is drawn toward (a curve, {@link #curve}), the hand pushing it
     * forward and up as the point clears. Its edge turns from up (as in the saya) to the held blade's in the fastest tick: the blade
     * edge-on for a moment, a glint along it.
     */
    static final double[] SPRING_GRIP = {0.50, -0.36, -1.24};
    static final double[] SPRING_BLADE = {-0.96, 0.22, -0.16};
    static final double[] SPRING_EDGE = {0.0, 0.25, -1.0};
    /**
     * 2.6.1: the sheathing's snap (chiburi), the same way the noto goes on: the blade brought down from the held blade to the left with a
     * snap, turned edge up as it comes (as it lies in the saya), held a beat with its flat to the eye; then laid at the mouth.
     */
    static final double[] FLICK_GRIP = {0.52, -0.44, -1.06};
    static final double[] FLICK_BLADE = {-0.994, -0.105, 0.05};
    static final double[] FLICK_EDGE = {0.0, 0.30, -1.0};
    /** What the snap's arc is drawn toward ({@link #curve}): round on the eye's side of the forearm, so that the blade never comes to lie along it. */
    static final double[] SNAP_GRIP = {0.58, -0.44, -1.22};
    static final double[] SNAP_BLADE = {-0.52, 0.72, 0.26};
    static final double[] SNAP_EDGE = {-0.75, 0.10, -0.65};
    /** 2.6.1: how far the empty saya sinks out of the view once the blade is out (and rises back before the sheathing), blocks. */
    static final double SAYA_SINK = 0.55;

    private DrawView() {
    }

    // ------------------------------------------------------------------------------------------------------------ the moments

    /** The sheathed view (the left hand closed on the handle): {@link HolsterView}. */
    public static Pose holster(Katana katana, boolean slim, float equip, float age) {
        return new Pose(HolsterView.katana(equip, age), HolsterView.katana(equip, age), null, HolsterView.arm(katana, slim, equip, age), 0.0F);
    }

    /** The drawn blade held between cuts, the right hand on its handle. */
    public static Pose held(Katana katana, boolean slim, float equip, float age) {
        double sz = katana.size();
        Frame blade = lifted(heldBlade(katana), equip, age);
        return new Pose(null, steps(blade), swordArm(katana, gripped(blade, sz, along(katana)), slim), null, katana.blackens() ? 1.0F : 0.45F);
    }

    /**
     * The draw, {@code t} ticks in, of a draw {@code length} ticks long whose blade the server counts out of the saya at {@code free}
     * (BladePaths.drawTick): the slide ends, the point at the mouth, exactly then.
     */
    public static Pose draw(Katana katana, boolean slim, float t, float length, float free, float equip, float age) {
        double sz = katana.size();
        float k = warp(t, length, free, CLEAR_AT, DRAW_END);
        Frame saya = saya(sayaBiki(k), over(k / GRIP_AT));
        Frame blade;
        float shine;
        if (k < CLEAR_AT) {
            blade = slid(katana, saya, slideOut(katana, k));
            shine = k < PUSH_AT - 1.5F ? 0.0F : 1.0F;
        } else {
            // 2.6.1: the point free, the blade springs out to the left and rises in one arc into the hand, fastest as it leaves the
            // mouth and settling slowly (the exit taken with the saya as it was at the mouth: the start never moves)
            Frame exit = slid(katana, saya(sayaBiki(CLEAR_AT), 1.0), clear(katana));
            blade = curve(ease("outquart", (k - CLEAR_AT) / (DRAW_END - CLEAR_AT)), exit, spring(sz), heldBlade(sz));
            shine = 1.0F;
        }
        blade = lifted(blade, equip, age);
        // the right hand: up from below to the handle, then on it
        Frame grip = gripped(k < GRIP_AT ? lifted(slid(katana, saya(0.0, 1.0), slideOut(katana, k)), equip, age) : blade, sz, along(katana));
        Frame right = k < GRIP_AT ? between(away(RIGHT_AWAY, grip), grip, ease("outcubic", k / GRIP_AT)) : grip;
        // the left hand: from the handle to the mouth; away once the point has left
        Frame rest = restLeft(katana);
        Frame mouth = lifted(mouth(saya), equip, age);
        Frame left;
        if (k < 4.0F) {
            left = between(lifted(rest, equip, age), mouth, ease("inoutsine", k / 4.0F));
        } else if (k < FREE) {
            left = mouth;
        } else {
            left = between(mouth, away(LEFT_AWAY, mouth), ease("insine", Math.min(1.0F, (k - FREE) / 4.0F)));
        }
        // 2.6.1: the empty saya sinks out of the view (until 2.6.0 it vanished at once four ticks after the point left)
        double sink = k < FREE ? 0.0 : SAYA_SINK * ease("insine", (k - FREE) / SINK_TICKS);
        boolean sayaShown = k < FREE + SINK_TICKS;
        return new Pose(sayaShown ? steps(lifted(sunk(saya, sink), equip, age)) : null, steps(blade), swordArm(katana, right, slim),
            k < FREE + 4.0F ? leftArm(left, slim) : null, shine);
    }

    /** The sheathing, {@code t} ticks in, of one {@code length} ticks long, the guard home at {@code home} (BladePaths.sheathTick). */
    public static Pose sheathe(Katana katana, boolean slim, float t, float length, float home, float equip, float age) {
        double sz = katana.size();
        float k = warp(t, length, home, HOME_AT, SHEATHE_END);
        Frame saya = saya(k < REST_AT ? SAYA_BIKI : k < HOME_AT ? SAYA_BIKI * (1.0 - ease("inoutsine", (k - REST_AT) / (HOME_AT - REST_AT)))
            : 0.0, k < HOME_AT ? 1.0 : 1.0 - over((k - HOME_AT) / 3.0F));
        Frame blade;
        if (k < LAY_AT) {
            // 2.6.1: the blade snapped down to the left (its point one way only) edge up, held a beat with its flat to the eye, then
            // carried to the mouth (until 2.6.0: flicked right, then swung back up and over to the left, the fist twisting)
            Frame laid = lean(slid(katana, saya(SAYA_BIKI, 1.0), clear(katana)), 0.35, sz);
            blade = k < FLICK_AT ? curve(ease("outquad", k / FLICK_AT), heldBlade(sz), byIntent(SNAP_GRIP, SNAP_BLADE, SNAP_EDGE, sz), flick(sz))
                : keyed(k, new float[] {FLICK_AT, FLICK_HOLD, LAY_AT}, new Frame[] {flick(sz), settled(flick(sz), sz), laid}, new String[] {"inoutsine", "inoutsine"});
        } else if (k < REST_AT) {
            blade = between(lean(slid(katana, saya, clear(katana)), 0.35, sz), slid(katana, saya, clear(katana)), ease("outsine", (k - LAY_AT) / (REST_AT - LAY_AT)));
        } else {
            blade = slid(katana, saya, sheatheOut(katana, k));
        }
        blade = lifted(blade, equip, age);
        Frame grip = gripped(k < HOME_AT ? blade : lifted(slid(katana, saya(0.0, 1.0), sheatheOut(katana, k)), equip, age), sz, along(katana));
        Frame right = k < HOME_AT ? grip : between(grip, away(RIGHT_AWAY, grip), ease("insine", Math.min(1.0F, (k - HOME_AT) / 3.0F)));
        Frame mouth = lifted(mouth(saya), equip, age);
        Frame rest = lifted(restLeft(katana), equip, age);
        Frame left;
        if (k < FLICK_HOLD) {
            left = null;
        } else if (k < LAY_AT) {
            left = between(away(LEFT_AWAY, mouth), mouth, ease("outsine", (k - FLICK_HOLD) / (LAY_AT - FLICK_HOLD)));
        } else if (k < HOME_AT) {
            left = mouth;
        } else {
            left = between(mouth, rest, ease("inoutsine", Math.min(1.0F, (k - HOME_AT) / 3.0F)));
        }
        // 2.6.1: the saya rises back into the view as the left hand comes to its mouth (until 2.6.0 it appeared at once)
        double sink = k >= LAY_AT ? 0.0 : SAYA_SINK * (1.0 - ease("outsine", (k - (LAY_AT - SINK_TICKS)) / SINK_TICKS));
        boolean sayaShown = k >= LAY_AT - SINK_TICKS;
        return new Pose(sayaShown ? steps(lifted(sunk(saya, sink), equip, age)) : null, steps(blade),
            k < SHEATHE_END ? swordArm(katana, right, slim) : null, left == null ? null : leftArm(left, slim),
            k >= REST_AT && k < HOME_AT ? 1.0F : 0.45F);
    }

    /**
     * 2.6.1: the right click's charge (the Haki slash held until
     * it is let go; third person: "the blade raised high behind the right shoulder, the body drawn back like a bow"), seen from the
     * eye: the fist up at the right of the view, the blade drawn back over the right shoulder (its point past the top of the view, behind
     * the eye), trembling harder as the charge builds. The release (a swing) is playerAnimator's, from this same place.
     */
    static final double[] CHARGE_GRIP = {0.62, 0.0, -0.86};
    static final double[] CHARGE_BLADE = {-0.24, 0.76, 0.60};
    static final double[] CHARGE_EDGE = {0.0, 0.3, -1.0};
    /**
     * A mace's charge: drawn back as a blade is, its head would be out of the view for as long as it is held, a bare stick in its place;
     * it is heaved up beside the head instead, tipped back a little, its weight in sight at the right of the view.
     */
    static final double[] HEAVY_WAY = {0.20, 0.06, -1.0};
    static final double[] HEAVY_THUMB = {0.10, 1.0, 0.0};
    static final double HEAVY_COCK = 70.0;
    /** How long the blade takes to be drawn back into the charge from the held blade (ticks; the third person's 5). */
    static final float CHARGE_RAISE = 5.0F;
    /** The charge's tremble: the least and most (degrees), how long it takes to reach the most (ticks), its two rates (per tick). */
    static final double TREMBLE_LEAST = 0.35;
    static final double TREMBLE_MOST = 1.6;
    static final float TREMBLE_BUILD = 40.0F;
    static final double TREMBLE_SLOW = 0.155;
    static final double TREMBLE_FAST = 0.37;
    /** The charge drawn straight from the saya (third person: out by its second tick, in the charge by its fifth): its moments. */
    static final float QUICK_GRIP = 1.0F;
    /** ... and the saya is turned over by the left hand. */
    static final float QUICK_OVER = 1.6F;
    static final float QUICK_CLEAR = 2.2F;
    static final float QUICK_UP = 6.5F;
    /** Where the blade springs to as it leaves the saya on its way up into the charge. */
    static final double[] QUICK_GRIP_AT = {0.56, -0.30, -1.10};
    static final double[] QUICK_BLADE = {-0.85, 0.50, -0.10};
    static final double[] QUICK_EDGE = {0.0, 0.25, -1.0};

    /** The charge from the blade held between cuts: drawn back over the shoulder, then held trembling ({@code t} ticks in). */
    public static Pose charge(Katana katana, boolean slim, float t, float equip, float age) {
        double sz = katana.size();
        double u = t < CHARGE_RAISE ? ease("inoutsine", t / CHARGE_RAISE) : 1.0;
        Frame blade = t < CHARGE_RAISE ? between(heldBlade(katana), chargeBlade(katana), u) : chargeBlade(katana);
        blade = lifted(trembled(blade, t - CHARGE_RAISE, sz), equip, age);
        // (up a shaft, the hand slides to where the charge holds it as it is drawn back)
        double along = along(katana) + (over(katana) - along(katana)) * u;
        return new Pose(null, steps(blade), swordArm(katana, gripped(blade, sz, along), slim), null, 1.0F);
    }

    /**
     * The charge drawn from the saya ({@code t} ticks in): the left hand to the mouth as the right closes on the handle, the blade
     * slid out fast and swept up and back over the shoulder in one arc, then held trembling; the empty saya sinks out of the view.
     */
    public static Pose chargeDraw(Katana katana, boolean slim, float t, float equip, float age) {
        double sz = katana.size();
        Frame saya = saya(0.0, over(t / QUICK_OVER));
        float out = t < 0.4F ? 0.0F : (float) (clear(katana) * ease("insine", Math.min(1.0F, (t - 0.4F) / (QUICK_CLEAR - 0.4F))));
        Frame blade;
        if (t < QUICK_CLEAR) {
            blade = slid(katana, saya, out);
        } else {
            Frame exit = slid(katana, saya, clear(katana));
            blade = curve(ease("outquad", (t - QUICK_CLEAR) / (QUICK_UP - QUICK_CLEAR)), exit, byIntent(QUICK_GRIP_AT, QUICK_BLADE, QUICK_EDGE, sz),
                chargeBlade(katana));
        }
        blade = lifted(trembled(blade, t - QUICK_UP, sz), equip, age);
        Frame grip = gripped(t < QUICK_OVER ? lifted(slid(katana, saya(0.0, 1.0), out), equip, age) : blade, sz, along(katana));
        Frame right = t < QUICK_GRIP ? between(away(RIGHT_AWAY, grip), grip, ease("outcubic", t / QUICK_GRIP)) : grip;
        Frame mouth = lifted(mouth(saya), equip, age);
        Frame left;
        if (t < QUICK_GRIP) {
            left = between(lifted(restLeft(katana), equip, age), mouth, ease("inoutsine", t / QUICK_GRIP));
        } else if (t < QUICK_CLEAR) {
            left = mouth;
        } else {
            left = between(mouth, away(LEFT_AWAY, mouth), ease("insine", Math.min(1.0F, (t - QUICK_CLEAR) / 3.0F)));
        }
        double sink = t < QUICK_CLEAR ? 0.0 : SAYA_SINK * ease("insine", (t - QUICK_CLEAR) / SINK_TICKS);
        return new Pose(t < QUICK_CLEAR + SINK_TICKS ? steps(lifted(sunk(saya, sink), equip, age)) : null, steps(blade),
            swordArm(katana, right, slim), t < QUICK_CLEAR + 3.0F ? leftArm(left, slim) : null, 1.0F);
    }

    /** Yoru's charge off its back ({@code t} ticks in, out of its ropes at {@code free}): down over the shoulder into the charge. */
    public static Pose backCharge(Katana katana, boolean slim, float t, float free, float equip, float age) {
        double sz = katana.size();
        if (t < free) {
            return new Pose(null, null, null, null, 0.0F);
        }
        Frame blade = keyed(t, new float[] {free, free + BACK_SWING}, new Frame[] {offBack(katana), chargeBlade(katana)}, new String[] {"inoutsine"});
        blade = lifted(trembled(blade, t - free - BACK_SWING, sz), equip, age);
        double along = along(katana) + (over(katana) - along(katana)) * ease("inoutsine", (t - free) / BACK_SWING);
        return new Pose(null, steps(blade), swordArm(katana, gripped(blade, sz, along), slim), null, 1.0F);
    }

    static Frame chargeBlade(Katana katana) {
        return SwingView.heavy(katana) ? inHand(armTo(HEAVY_WAY, HEAVY_THUMB), HEAVY_COCK, katana.size(), KatanaGrip.GRIP)
            : byIntent(CHARGE_GRIP, CHARGE_BLADE, CHARGE_EDGE, katana.size());
    }

    /**
     * {@code f} trembling {@code held} ticks into the hold (nothing before): two slow, smooth swayings about the grip (never a jolt
     * from one frame to the next), growing from {@link #TREMBLE_LEAST} to {@link #TREMBLE_MOST} degrees as the charge builds.
     */
    static Frame trembled(Frame f, float held, double sz) {
        if (held <= 0.0F) {
            return f;
        }
        double grow = Math.min(1.0, held / TREMBLE_BUILD);
        double in = Math.min(1.0, held / 3.0); // eased in over the first ticks of the hold
        double amount = in * (TREMBLE_LEAST + (TREMBLE_MOST - TREMBLE_LEAST) * grow);
        double a = amount * (Math.sin(2 * Math.PI * TREMBLE_SLOW * held) + 0.5 * Math.sin(2 * Math.PI * TREMBLE_FAST * held + 1.3)) / 1.5;
        double b = amount * 0.7 * Math.sin(2 * Math.PI * TREMBLE_FAST * 0.83 * held + 0.4);
        double[] grip = point(f, 0, KatanaGrip.GRIP * sz, 0);
        double[] q = mul(axisAngle(new double[] {0, 0, 1}, Math.toRadians(a)), mul(axisAngle(new double[] {1, 0, 0}, Math.toRadians(b)), f.q()));
        Frame turned = new Frame(f.p(), q);
        double[] moved = point(turned, 0, KatanaGrip.GRIP * sz, 0);
        return new Frame(HolsterView.add(f.p(), HolsterView.sub(grip, moved)), q);
    }

    /** Yoru's moves (off its back, onto it): above the view, over the right shoulder, the blade pointing back. */
    static final double[] OVER_GRIP = {0.62, 0.62, -0.55};
    static final double[] OVER_BLADE = {-0.25, 0.55, 0.80};
    static final double[] OVER_EDGE = {0.0, 1.0, 0.0};
    /** How long Yoru takes to come down into the hand once it is out of its ropes, and to rise out of the view going back (ticks). */
    static final float BACK_SWING = 6.0F;

    /**
     * Yoru's draw ({@code t} ticks in, out of its ropes at {@code free}): the hands empty while the right hand reaches back over the
     * shoulder (out of the view); then the great sword swung down over the right shoulder into the hand, settling with its weight.
     */
    public static Pose backDraw(Katana katana, boolean slim, float t, float free, float equip, float age) {
        double sz = katana.size();
        if (t < free) {
            return new Pose(null, null, null, null, 0.0F);
        }
        Frame blade = lifted(keyed(t, new float[] {free, free + BACK_SWING}, new Frame[] {offBack(katana), heldBlade(katana)},
            new String[] {"outback"}), equip, age);
        return new Pose(null, steps(blade), swordArm(katana, gripped(blade, sz, along(katana)), slim), null, 1.0F);
    }

    /** Yoru's sheathing: swung up and back over the right shoulder, out of the view by {@code home}; then the hands are empty. */
    public static Pose backSheathe(Katana katana, boolean slim, float t, float home, float equip, float age) {
        double sz = katana.size();
        float from = Math.max(0.0F, home - BACK_SWING);
        if (t >= home) {
            return new Pose(null, null, null, null, 0.0F);
        }
        Frame blade = lifted(keyed(t, new float[] {from, home}, new Frame[] {heldBlade(katana), offBack(katana)}, new String[] {"insine"}),
            equip, age);
        return new Pose(null, steps(blade), swordArm(katana, gripped(blade, sz, along(katana)), slim), null, 0.45F);
    }

    /**
     * A moment {@code t} of a move {@code length} ticks long, as the moment of the katana's own timeline (which ends at {@code end}) so
     * that its key moment {@code key} falls on the move's {@code at}: the draw's point at the mouth on the server's draw tick, the
     * sheathing's guard home on its sheath tick, whatever the blade's lengths.
     */
    static float warp(float t, float length, float at, float key, float end) {
        if (at <= 0.0F || at >= length) {
            return t * end / Math.max(1.0F, length);
        }
        return t <= at ? t * key / at : key + (t - at) * (end - key) / (length - at);
    }

    /** Model px out of the saya with the point at the mouth: the blade's own length past the guard, and a little more. */
    static float clear(Katana katana) {
        return katana.tip() + 0.6F;
    }

    /** How far out of the saya the blade is in the draw (model px), {@code k} ticks in (a katana's time). */
    static float slideOut(Katana katana, float k) {
        if (k < PUSH_AT - 1.5F) {
            return 0.0F;
        }
        if (k < PUSH_AT) {
            return (float) (PUSH * ease("outback", (k - (PUSH_AT - 1.5F)) / 1.5F));
        }
        if (k < HOLD_AT) {
            return PUSH;
        }
        return (float) (PUSH + (clear(katana) - PUSH) * ease("inoutsine", (k - HOLD_AT) / (CLEAR_AT - HOLD_AT)));
    }

    /** How far out the blade is in the sheathing (model px), from the point at the mouth to home. */
    static float sheatheOut(Katana katana, float k) {
        if (k < DEEP_AT) {
            return (float) (clear(katana) + (3.0 - clear(katana)) * ease("inoutsine", (k - REST_AT) / (DEEP_AT - REST_AT)));
        }
        if (k < HOME_AT) {
            return (float) (3.0 * (1.0 - ease("outsine", (k - DEEP_AT) / (HOME_AT - DEEP_AT))));
        }
        return 0.0F;
    }

    /** Saya-biki through the draw (degrees): drawn back with the blade, eased home as the blade swings free. */
    static double sayaBiki(float k) {
        if (k < HOLD_AT) {
            return 0.0;
        }
        if (k < CLEAR_AT) {
            return SAYA_BIKI * ease("inoutsine", (k - HOLD_AT) / (CLEAR_AT - HOLD_AT));
        }
        return SAYA_BIKI * (1.0 - ease("outsine", Math.min(1.0F, (k - CLEAR_AT) / 4.0F)));
    }

    // ------------------------------------------------------------------------------------------------------------ the frames

    /** How far the left hand has turned the saya over ({@code u} of the way through it): 0 to 1. */
    static double over(float u) {
        return ease("inoutsine", Math.max(0.0F, Math.min(1.0F, u)));
    }

    /**
     * The saya at the hip (the holster view's frame), turned back {@code biki} degrees about its mouth (the guard's place) and, by
     * {@code over} (0 to 1), turned over in the left hand, its edge away from the eye: the right hand then takes the handle as it will
     * hold the blade free, and never has to turn on it.
     */
    static Frame saya(double biki, double over) {
        double[][] r = HolsterView.katanaFrame();
        Frame base = new Frame(HolsterView.GUARD.clone(), quat(r));
        if (over != 0.0) {
            base = new Frame(base.p(), mul(axisAngle(rotate(base.q(), new double[] {0, 1, 0}), Math.toRadians(TURNED_OVER * over)), base.q()));
        }
        if (biki == 0.0) {
            return base;
        }
        // drawn back along its line, and turned about the view's up-ish axis through the mouth: the handle swung left and back
        double[] axis = HolsterView.norm(new double[] {0.15, 1.0, 0.25});
        double[] q = mul(axisAngle(axis, Math.toRadians(-biki)), base.q());
        double[] back = rotate(q, new double[] {0, SAYA_PULL * Katana.SIZE * (biki / SAYA_BIKI) / 16.0, 0});
        return new Frame(HolsterView.add(base.p(), back), q);
    }

    /** The blade slid {@code out} model px out of the saya along its curve ({@link SayaSlide}). */
    static Frame slid(Katana katana, Frame saya, float out) {
        float[] r = SayaSlide.at(katana, out);
        double[] local = {r[1] * katana.size() / 16.0, r[2] * katana.size() / 16.0, 0.0}; // 2.6.2: the blade's own size
        double[] q = mul(saya.q(), axisAngle(new double[] {0, 0, 1}, Math.toRadians(r[0])));
        return new Frame(HolsterView.add(saya.p(), rotate(saya.q(), local)), q);
    }

    /** {@code f} turned about its grip a little outward ({@code k} of a quarter turn about the view's up): the point leaving the line. */
    static Frame lean(Frame f, double k, double sz) {
        double[] grip = point(f, 0, KatanaGrip.GRIP * sz, 0);
        double[] q = mul(axisAngle(new double[] {0, 1, 0}, -k * Math.PI / 4.0), f.q());
        Frame turned = new Frame(f.p(), q);
        double[] moved = point(turned, 0, KatanaGrip.GRIP * sz, 0);
        return new Frame(HolsterView.add(f.p(), HolsterView.sub(grip, moved)), q);
    }

    static Frame heldBlade(double sz) {
        return inHand(armTo(HELD_WAY, HELD_THUMB), HELD_COCK, sz, KatanaGrip.GRIP);
    }

    /** The blade held between cuts, as {@code katana} is held: a naginata by its shaft. */
    static Frame heldBlade(Katana katana) {
        return pole(katana) ? inHand(armTo(POLE_WAY, POLE_THUMB), POLE_COCK, katana.size(), POLE_ALONG)
            : katana == Katana.NAPOLEON ? byIntent(HAT_GRIP, HAT_BLADE, HAT_EDGE, katana.size()) : heldBlade(katana.size());
    }

    /** Where a blade worn on the back comes into the view, and leaves it: over the right shoulder, a naginata out at the right side. */
    static Frame offBack(Katana katana) {
        return pole(katana) ? byIntent(SIDE_GRIP, SIDE_BLADE, SIDE_EDGE, katana.size(), POLE_ALONG)
            : byIntent(OVER_GRIP, OVER_BLADE, OVER_EDGE, katana.size());
    }

    static boolean pole(Katana katana) {
        return katana.category() == Katana.Category.NAGINATA;
    }

    /** Where it holds {@code katana} in the charge, drawn back over the shoulder: a naginata by a sword's length of its shaft. */
    static double over(Katana katana) {
        return pole(katana) ? KatanaGrip.GRIP : along(katana);
    }

    /** Where the right fist holds {@code katana} between cuts (model px along it from the guard). */
    static double along(Katana katana) {
        return pole(katana) ? POLE_ALONG : katana.category() == Katana.Category.SABER ? KatanaGrip.SABER : KatanaGrip.GRIP;
    }

    static Frame spring(double sz) {
        return byIntent(SPRING_GRIP, SPRING_BLADE, SPRING_EDGE, sz);
    }

    static Frame flick(double sz) {
        return byIntent(FLICK_GRIP, FLICK_BLADE, FLICK_EDGE, sz);
    }

    /** The snap's end held a beat: drifted a hair back toward the body and the point a hair lower (a held pose that still breathes). */
    static Frame settled(Frame f, double sz) {
        double[] grip = point(f, 0, KatanaGrip.GRIP * sz, 0);
        double[] q = mul(axisAngle(new double[] {0, 0, 1}, Math.toRadians(2.5)), f.q());
        Frame turned = new Frame(f.p(), q);
        double[] moved = point(turned, 0, KatanaGrip.GRIP * sz, 0);
        return new Frame(HolsterView.add(HolsterView.add(f.p(), HolsterView.sub(grip, moved)), new double[] {-0.02, -0.01, 0.03}), q);
    }

    /** {@code f} lowered {@code by} blocks (the view's down). */
    static Frame sunk(Frame f, double by) {
        return by == 0.0 ? f : new Frame(HolsterView.add(f.p(), new double[] {0, -by, 0}), f.q());
    }

    /** A blade's frame with its grip (the fist's centre on the handle) at {@code grip}, pointing {@code blade}, its edge toward {@code edge}. */
    static Frame byIntent(double[] grip, double[] blade, double[] edge, double sz) {
        return byIntent(grip, blade, edge, sz, KatanaGrip.GRIP);
    }

    /** {@link #byIntent(double[], double[], double[], double)} with the fist {@code along} model px up the blade's line. */
    static Frame byIntent(double[] grip, double[] blade, double[] edge, double sz, double along) {
        double[] y = HolsterView.norm(blade);
        double[] e = HolsterView.norm(HolsterView.sub(edge, HolsterView.scale(y, HolsterView.dot(edge, y))));
        double[] x = HolsterView.scale(e, -1);
        double[] z = HolsterView.cross(x, y);
        double[] q = quat(HolsterView.columns(x, y, z));
        double[] origin = HolsterView.sub(grip, rotate(q, new double[] {0, along * sz / 16.0, 0}));
        return new Frame(origin, q);
    }

    /**
     * The right arm's frame gripping the blade in {@code blade}: the fist's centre on the handle, {@code along} model px up the blade's line
     * ({@link #along}), the hand closed on it ({@link #ROLL}), the arm coming from {@link #SHOULDER} as nearly as such a hand lets it.
     */
    static Frame gripped(Frame blade, double sz, double along) {
        double[] fist = point(blade, 0, along * sz, 0);
        double[] want = HolsterView.norm(HolsterView.sub(fist, SHOULDER));
        double[] b = rotate(blade.q(), new double[] {0, 1, 0});
        double[] e = rotate(axisAngle(b, -Math.toRadians(ROLL)), rotate(blade.q(), new double[] {-1, 0, 0}));
        double[] n = HolsterView.cross(b, e);
        double middle = Math.toRadians((SQUARE + PAST) / 2.0);
        double c = Math.atan2(HolsterView.dot(want, e), HolsterView.dot(want, b)) - middle;
        c -= 2.0 * Math.PI * Math.round(c / (2.0 * Math.PI));
        double most = Math.toRadians((SQUARE - PAST) / 2.0);
        c = Math.max(-most, Math.min(most, c)) + middle;
        double out = Math.max(-ASIDE, Math.min(ASIDE, HolsterView.dot(want, n)));
        double[] in = HolsterView.add(HolsterView.scale(b, Math.cos(c)), HolsterView.scale(e, Math.sin(c)));
        double[] y = HolsterView.add(HolsterView.scale(in, Math.sqrt(1.0 - out * out)), HolsterView.scale(n, out));
        double[] x = HolsterView.norm(HolsterView.sub(n, HolsterView.scale(y, out)));
        return new Frame(fist, quat(HolsterView.columns(x, y, HolsterView.cross(x, y))));
    }

    /** Half the view's height at one block (the hand's own 70 degrees) and half its width on a wide screen (21:9). */
    static final double VIEW_UP = Math.tan(Math.toRadians(35.0));
    static final double VIEW_ASIDE = VIEW_UP * 21.0 / 9.0;
    /** The arm's end behind the fist's centre and half its breadth, blocks; how far past the view's edge the end is kept, at one block. */
    static final double ARM_END = 10.5 / 16.0;
    static final double ARM_HALF = 2.0 / 16.0;
    static final double PAST_EDGE = 0.03;
    /** The furthest its end is drawn back behind the fist, blocks (a cane sword whipped straight from its cane into the charge, for a tick). */
    static final double REACH_MOST = 1.8;

    /**
     * The right arm holding {@code katana}, its fist's centre at the frame. At the far end of a long slide the hand is further off than the
     * arm is long, and its open end would hang in the view: there the forearm is drawn out along its own line, the fist where it is, just
     * until that end is out of sight.
     */
    static float[][] swordArm(Katana katana, Frame f, boolean slim) {
        float[][] arm = rightArm(f, slim);
        double out = katana == Katana.NAPOLEON ? 1.0 : drawnOut(f);
        if (out <= 1.0) {
            return arm;
        }
        return new float[][] {arm[0], arm[1], {STRETCH, 1.0F, (float) out, 1.0F}, arm[2], arm[3], arm[4]};
    }

    /** How many times its own length the arm must be, from the fist's centre back, for its open end to be out of the view (1 or more). */
    static double drawnOut(Frame f) {
        if (endSeen(f, ARM_END) <= -PAST_EDGE) {
            return 1.0;
        }
        double from = ARM_END;
        double to = REACH_MOST;
        for (int i = 0; i < 14; i++) {
            double middle = (from + to) / 2.0;
            if (endSeen(f, middle) <= -PAST_EDGE) {
                to = middle;
            } else {
                from = middle;
            }
        }
        return to / ARM_END;
    }

    /**
     * How far an arm's open end, {@code reach} blocks behind its fist, still lies inside the view (at one block; below 0: none of it is seen).
     * It is out only when all of it is past one and the same edge: at a corner of the view its own corners may be out and its middle not.
     */
    static double endSeen(Frame f, double reach) {
        double under = -9.0;
        double over = -9.0;
        double right = -9.0;
        double left = -9.0;
        for (int i = 0; i < 4; i++) {
            double[] p = HolsterView.add(f.p(), rotate(f.q(), new double[] {(i & 1) == 0 ? -ARM_HALF : ARM_HALF, -reach, i < 2 ? -ARM_HALF : ARM_HALF}));
            if (p[2] < -0.05) {
                under = Math.max(under, VIEW_UP - p[1] / p[2]);
                over = Math.max(over, VIEW_UP + p[1] / p[2]);
                right = Math.max(right, VIEW_ASIDE + p[0] / p[2]);
                left = Math.max(left, VIEW_ASIDE - p[0] / p[2]);
            }
        }
        return Math.min(Math.min(under, over), Math.min(right, left));
    }

    /** The arm swung to point {@code way}, the back of its thumb toward {@code thumb}: the fist's frame. */
    static Frame armTo(double[] way, double[] thumb) {
        double[] y = HolsterView.norm(way);
        double[] z = HolsterView.scale(HolsterView.norm(HolsterView.sub(thumb, HolsterView.scale(y, HolsterView.dot(thumb, y)))), -1.0);
        return new Frame(HolsterView.add(SHOULDER, HolsterView.scale(y, ARM)), quat(HolsterView.columns(HolsterView.cross(y, z), y, z)));
    }

    /** The blade in the closed hand {@code fist}, cocked {@code cock} degrees from the forearm's line, the fist {@code along} model px up it. */
    static Frame inHand(Frame fist, double cock, double sz, double along) {
        double c = Math.toRadians(cock);
        double[] b = rotate(fist.q(), new double[] {0, Math.cos(c), -Math.sin(c)});
        double[] e = rotate(axisAngle(b, Math.toRadians(ROLL)), rotate(fist.q(), new double[] {0, Math.sin(c), Math.cos(c)}));
        return byIntent(fist.p(), b, e, sz, along);
    }

    /** The left fist at the saya's mouth: a little down the saya from the guard and over it, the forearm along the holster's. */
    static Frame mouth(Frame saya) {
        double[] at = point(saya, 0, MOUTH_DOWN * Katana.SIZE, 0); // 2.6.2: the saya drawn Katana.SIZE times its mesh
        double[] up = rotate(saya.q(), new double[] {-1, 0, 0});
        double[] fist = HolsterView.add(at, HolsterView.scale(up, MOUTH_OVER * Katana.SIZE / 16.0));
        return new Frame(fist, quat(HolsterView.armFrame()));
    }

    /** The left hand on the handle of {@code katana} (the holster view's). */
    static Frame restLeft(Katana katana) {
        return new Frame(HolsterView.fist(katana), quat(HolsterView.armFrame()));
    }

    /** {@code f} moved to {@code where} (its fist; the turn kept): off the view. */
    static Frame away(double[] where, Frame f) {
        return new Frame(where.clone(), f.q());
    }

    /** {@code f} sinking as the sword is taken up, and breathing. */
    public static Frame lifted(Frame f, float equip, float age) {
        if (f == null) {
            return null;
        }
        double[] up = HolsterView.lift(equip, age);
        return new Frame(HolsterView.add(f.p(), up), f.q());
    }

    // ------------------------------------------------------------------------------------------------------------ to steps

    /** A frame as steps: move, then rotate. */
    public static float[][] steps(Frame f) {
        double[] aa = axisAngleOf(f.q());
        return new float[][] {{HolsterView.MOVE, (float) f.p()[0], (float) f.p()[1], (float) f.p()[2]},
            {ROTATE, (float) Math.toDegrees(aa[0]), (float) aa[1], (float) aa[2], (float) aa[3]}};
    }

    /** The right arm's steps for renderRightHand: its fist's centre at the frame, the part's pivot and sway undone. */
    public static float[][] rightArm(Frame f, boolean slim) {
        float[] pivot = slim ? new float[] {-5.0F, 2.5F, 0.0F} : new float[] {-5.0F, 2.0F, 0.0F};
        float[] centre = slim ? new float[] {-0.5F, 8.5F, 0.0F} : new float[] {-1.0F, 8.5F, 0.0F};
        return arm(f, pivot, centre, 0.1F);
    }

    /** The left arm's steps for renderLeftHand (as {@link HolsterView#arm}). */
    public static float[][] leftArm(Frame f, boolean slim) {
        float[] pivot = slim ? HolsterView.PIVOT_SLIM : HolsterView.PIVOT_WIDE;
        float[] centre = slim ? HolsterView.FIST_SLIM : HolsterView.FIST_WIDE;
        return arm(f, pivot, centre, HolsterView.IDLE_ROLL);
    }

    static float[][] arm(Frame f, float[] pivot, float[] centre, float sway) {
        float[][] s = steps(f);
        return new float[][] {s[0], s[1], {HolsterView.MOVE, -centre[0] / 16.0F, -centre[1] / 16.0F, -centre[2] / 16.0F},
            {HolsterView.TURN_Z, (float) Math.toDegrees(-sway)}, {HolsterView.MOVE, -pivot[0] / 16.0F, -pivot[1] / 16.0F, -pivot[2] / 16.0F}};
    }

    // ------------------------------------------------------------------------------------------------------------ keys and easing

    /** The frame at {@code k} among keys at {@code times} (frames), each span eased its own way. */
    static Frame keyed(float k, float[] times, Frame[] frames, String[] easings) {
        if (k <= times[0]) {
            return frames[0];
        }
        for (int i = 0; i + 1 < times.length; i++) {
            if (k <= times[i + 1]) {
                double u = (k - times[i]) / Math.max(1.0E-6, times[i + 1] - times[i]);
                return between(frames[i], frames[i + 1], ease(easings[i], u));
            }
        }
        return frames[frames.length - 1];
    }

    /**
     * The frame {@code s} (0..1) of the way along a path through {@code frames}, each stretch as long as the blade turns over it
     * (plus how far its grip moves): an even pace through every key, never a stop.
     */
    static Frame along(double s, Frame[] frames) {
        double[] lengths = new double[frames.length - 1];
        double total = 0.0;
        for (int i = 0; i + 1 < frames.length; i++) {
            double dot = Math.abs(frames[i].q()[0] * frames[i + 1].q()[0] + frames[i].q()[1] * frames[i + 1].q()[1]
                + frames[i].q()[2] * frames[i + 1].q()[2] + frames[i].q()[3] * frames[i + 1].q()[3]);
            double turn = 2.0 * Math.acos(Math.min(1.0, dot));
            lengths[i] = turn + 2.0 * HolsterView.len(HolsterView.sub(frames[i + 1].p(), frames[i].p()));
            total += lengths[i];
        }
        double at = Math.max(0.0, Math.min(1.0, s)) * total;
        for (int i = 0; i < lengths.length; i++) {
            if (at <= lengths[i] || i == lengths.length - 1) {
                return between(frames[i], frames[i + 1], lengths[i] <= 0 ? 1.0 : Math.min(1.0, at / lengths[i]));
            }
            at -= lengths[i];
        }
        return frames[frames.length - 1];
    }

    /**
     * 2.6.1: the frame {@code s} (0..1) along a smooth curve from {@code a} to {@code c} drawn toward {@code b} (a quadratic Bezier, its
     * turns by slerp, de Casteljau): no corner at a middle key, so the blade's turn speeds and slows without a hitch.
     */
    static Frame curve(double s, Frame a, Frame b, Frame c) {
        double u = Math.max(0.0, Math.min(1.0, s));
        return between(between(a, b, u), between(b, c, u), u);
    }

    public static Frame between(Frame a, Frame b, double u) {
        double[] p = {a.p()[0] + (b.p()[0] - a.p()[0]) * u, a.p()[1] + (b.p()[1] - a.p()[1]) * u, a.p()[2] + (b.p()[2] - a.p()[2]) * u};
        return new Frame(p, slerp(a.q(), b.q(), u));
    }

    /** 0..1 eased (outback overshoots past 1 a little and comes back). */
    static double ease(String kind, double u) {
        double t = Math.max(0.0, Math.min(1.0, u));
        return switch (kind) {
            case "insine" -> 1 - Math.cos(t * Math.PI / 2);
            case "outsine" -> Math.sin(t * Math.PI / 2);
            case "inoutsine" -> -(Math.cos(Math.PI * t) - 1) / 2;
            case "outcubic" -> 1 - Math.pow(1 - t, 3);
            case "outquart" -> 1 - Math.pow(1 - t, 4);
            case "outquad" -> 1 - (1 - t) * (1 - t);
            case "outexpo" -> t >= 1 ? 1 : 1 - Math.pow(2, -10 * t);
            case "outback" -> {
                double c1 = 1.70158;
                double c3 = c1 + 1;
                yield 1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2);
            }
            default -> t;
        };
    }

    // ------------------------------------------------------------------------------------------------------------ quaternions

    static double[] point(Frame f, double x, double yPx, double z) {
        return HolsterView.add(f.p(), rotate(f.q(), new double[] {x, yPx / 16.0, z}));
    }

    /** {@code b} expressed in {@code a}'s frame. */
    static Frame relative(Frame a, Frame b) {
        double[] inv = conj(a.q());
        return new Frame(rotate(inv, HolsterView.sub(b.p(), a.p())), mul(inv, b.q()));
    }

    static Frame compose(Frame a, Frame b) {
        return new Frame(HolsterView.add(a.p(), rotate(a.q(), b.p())), mul(a.q(), b.q()));
    }

    public static double[] quat(double[][] m) {
        double tr = m[0][0] + m[1][1] + m[2][2];
        double x;
        double y;
        double z;
        double w;
        if (tr > 0) {
            double s = Math.sqrt(tr + 1.0) * 2;
            w = 0.25 * s;
            x = (m[2][1] - m[1][2]) / s;
            y = (m[0][2] - m[2][0]) / s;
            z = (m[1][0] - m[0][1]) / s;
        } else if (m[0][0] > m[1][1] && m[0][0] > m[2][2]) {
            double s = Math.sqrt(1.0 + m[0][0] - m[1][1] - m[2][2]) * 2;
            w = (m[2][1] - m[1][2]) / s;
            x = 0.25 * s;
            y = (m[0][1] + m[1][0]) / s;
            z = (m[0][2] + m[2][0]) / s;
        } else if (m[1][1] > m[2][2]) {
            double s = Math.sqrt(1.0 + m[1][1] - m[0][0] - m[2][2]) * 2;
            w = (m[0][2] - m[2][0]) / s;
            x = (m[0][1] + m[1][0]) / s;
            y = 0.25 * s;
            z = (m[1][2] + m[2][1]) / s;
        } else {
            double s = Math.sqrt(1.0 + m[2][2] - m[0][0] - m[1][1]) * 2;
            w = (m[1][0] - m[0][1]) / s;
            x = (m[0][2] + m[2][0]) / s;
            y = (m[1][2] + m[2][1]) / s;
            z = 0.25 * s;
        }
        double n = Math.sqrt(x * x + y * y + z * z + w * w);
        return new double[] {x / n, y / n, z / n, w / n};
    }

    public static double[] axisAngle(double[] axis, double angle) {
        double s = Math.sin(angle / 2);
        return new double[] {axis[0] * s, axis[1] * s, axis[2] * s, Math.cos(angle / 2)};
    }

    /** {angle (radians), x, y, z} of a unit quaternion. */
    static double[] axisAngleOf(double[] q) {
        double w = Math.max(-1.0, Math.min(1.0, q[3]));
        double angle = 2 * Math.acos(w);
        double s = Math.sqrt(Math.max(0.0, 1 - w * w));
        if (s < 1.0E-8) {
            return new double[] {0.0, 0.0, 1.0, 0.0};
        }
        return new double[] {angle, q[0] / s, q[1] / s, q[2] / s};
    }

    public static double[] mul(double[] a, double[] b) {
        return new double[] {
            a[3] * b[0] + a[0] * b[3] + a[1] * b[2] - a[2] * b[1],
            a[3] * b[1] - a[0] * b[2] + a[1] * b[3] + a[2] * b[0],
            a[3] * b[2] + a[0] * b[1] - a[1] * b[0] + a[2] * b[3],
            a[3] * b[3] - a[0] * b[0] - a[1] * b[1] - a[2] * b[2]};
    }

    static double[] conj(double[] q) {
        return new double[] {-q[0], -q[1], -q[2], q[3]};
    }

    public static double[] rotate(double[] q, double[] v) {
        double[] p = {v[0], v[1], v[2], 0};
        double[] r = mul(mul(q, p), conj(q));
        return new double[] {r[0], r[1], r[2]};
    }

    static double[] slerp(double[] a, double[] b, double u) {
        double d = a[0] * b[0] + a[1] * b[1] + a[2] * b[2] + a[3] * b[3];
        double[] bb = b;
        if (d < 0) {
            bb = new double[] {-b[0], -b[1], -b[2], -b[3]};
            d = -d;
        }
        if (d > 0.9995) {
            double[] r = new double[4];
            for (int i = 0; i < 4; i++) {
                r[i] = a[i] + (bb[i] - a[i]) * u;
            }
            double n = Math.sqrt(r[0] * r[0] + r[1] * r[1] + r[2] * r[2] + r[3] * r[3]);
            return new double[] {r[0] / n, r[1] / n, r[2] / n, r[3] / n};
        }
        double th = Math.acos(d);
        double s = Math.sin(th);
        double wa = Math.sin((1 - u) * th) / s;
        double wb = Math.sin(u * th) / s;
        return new double[] {a[0] * wa + bb[0] * wb, a[1] * wa + bb[1] * wb, a[2] * wa + bb[2] * wb, a[3] * wa + bb[3] * wb};
    }

    /** Where the right fist's centre grips a katana's handle (model px along it from the guard): KatanaRenderer.GRIP. */
    static final class KatanaGrip {
        /** The middle of the handle, as in the third person (tools/sword_anims.py HILT): the guard stands clear of the hand. */
        static final double GRIP = -3.5;
        /** The middle of a saber's shorter handle, inside its knuckle bow. */
        static final double SABER = -2.9;

        private KatanaGrip() {
        }
    }
}
