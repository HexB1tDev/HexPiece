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
package com.hexhaki.piece.style;

import com.hexhaki.piece.soru.MaserRules;

/**
 * How the camera frames a player whose homies are out (the Soru Soru no Mi) in the third person: from behind and over them, each move in a frame
 * of its own, so that what the move draws round the player never stands between them and what they aim at. Every move is played through the
 * player's own eyes ({@link com.hexhaki.piece.soru.SoulArms}) but Maser Cannon ({@link #behind}) and whatever Napoleon does as a sword
 * (client/SoulCamera.blade); whoever plays in the third person has these frames for all of them. Pure: client/sword/SwordCamera glides
 * from one frame to the next, tools/preview/SoulShots draws through the same ones, SoruTests holds the middle of the view clear.
 */
public final class SoulView {
    /** Blocks to the right of the eye (left: below 0), over it, and behind it along the look. */
    public record Frame(double side, double up, double back) {
    }

    /** The homies by the shoulders, at rest or at work beside their owner. */
    public static final Frame REST = new Frame(0.0, 2.4, 4.7);
    /** Prometheus breathing, over the right shoulder and ahead: seen from the left of the player. */
    public static final Frame BEAM = new Frame(-0.5, 2.5, 4.8);
    /** The sun swelling high overhead, then flying off: far enough back that he and what he is thrown at are both seen. */
    public static final Frame HEAVEN = new Frame(0.0, 3.0, 9.5);
    /** The same looking down {@link #HEAVEN_DOWN} degrees or more: under him, or he would hang between the camera and the ground aimed at. */
    public static final Frame HEAVEN_UNDER = new Frame(0.0, 2.5, 4.4);
    static final double HEAVEN_DOWN = 25.0;
    /** The storm, twelve blocks round and as high. */
    public static final Frame BLITZ = new Frame(0.0, 4.5, 11.0);
    /** Riding Zeus. */
    public static final Frame RIDE = new Frame(0.0, 3.6, 7.0);
    /** Napoleon's wave, nine blocks wide. */
    public static final Frame IKOKU = new Frame(0.0, 3.2, 6.2);
    /** Napoleon held out level between the two who blast him: from over the left shoulder, his whole length and both of them in view. */
    public static final Frame MASER = new Frame(-1.5, 2.0, 5.2);
    /** His beam once it has swollen: drawn back and up, all of it in view down to where it strikes. */
    public static final Frame MASER_BEAM = new Frame(-3.2, 3.4, 7.4);
    /** A soul pulled out of somebody: near, over the left shoulder, the hand and the soul between them in view. */
    public static final Frame POCUS = new Frame(-0.4, 2.0, 4.2);

    /** Napoleon's blade in the hand with no homies about: over the shoulder as every drawn blade is seen (client/sword/SwordCamera), but the left one; over
     * the right he would stand before whatever is aimed at. */
    public static final Frame BLADE = new Frame(-0.85, 0.35, 3.7);

    /** How far off the camera and the player's own look meet (blocks): what is aimed at lies near the middle of the view from there on. */
    public static final double FOCUS = 20.0;

    /** How much of the way to a new frame the camera glides each tick. */
    public static final double GLIDE = 0.2;

    private SoulView() {
    }

    /** How long the view stays behind the player after such a move (ticks) before their own eyes are given back. */
    public static final int LINGER = 6;

    /** Whether {@code clip} by itself turns the view to the one from behind, {@code ticks} into it (null: none): Maser Cannon alone, whose blade, homies and beam fill the view of whoever holds them. */
    public static boolean behind(String clip, double ticks) {
        return "soru_maser".equals(clip) && ticks < MaserRules.STANCE_END;
    }

    /** The frame for the clip the player is in ({@code ticks} into it; null: none), looking down {@code down} degrees, riding Zeus or not. */
    public static Frame of(String clip, double ticks, double down, boolean riding) {
        Frame move = clip == null ? null : move(clip, ticks, down);
        if (move == null) {
            return riding ? RIDE : REST;
        }
        // on Zeus's back he is under the feet: as far off as he needs, whatever else is done on him
        return riding ? new Frame(move.side, Math.max(move.up, RIDE.up), Math.max(move.back, RIDE.back)) : move;
    }

    /** Whether {@code clip} has a frame of its own {@code ticks} into it. */
    public static boolean framed(String clip, double ticks) {
        return clip != null && move(clip, ticks, 0.0) != null;
    }

    /** The frame of {@code clip}'s own, or null when it has none or is over. */
    private static Frame move(String clip, double ticks, double down) {
        return switch (clip) {
            case "soru_beam" -> ticks < 124 ? BEAM : null;
            case "soru_heaven" -> ticks < 60 ? heaven(down) : null;
            case "soru_blitz" -> ticks < 156 ? BLITZ : null;
            case "soru_ikoku" -> ticks < 26 ? IKOKU : null;
            case "soru_maser" -> ticks >= MaserRules.STANCE_END ? null : swollen(ticks) ? MASER_BEAM : MASER;
            case "soru_grab" -> ticks < 8 ? POCUS : null;
            case "soru_pull" -> ticks < 404 ? POCUS : null;
            default -> null;
        };
    }

    private static boolean swollen(double ticks) {
        return ticks >= MaserRules.CHARGE + MaserRules.NEEDLE - 1 && ticks < MaserRules.CHARGE + MaserRules.FIRE;
    }

    private static Frame heaven(double down) {
        double k = Math.max(0.0, Math.min(1.0, down / HEAVEN_DOWN));
        k = k * k * (3.0 - 2.0 * k);
        return new Frame(0.0, HEAVEN.up + (HEAVEN_UNDER.up - HEAVEN.up) * k, HEAVEN.back + (HEAVEN_UNDER.back - HEAVEN.back) * k);
    }

    /**
     * Which way "over the eye" is for a look ({@code lx, ly, lz}, a unit; {@code yaw} in degrees for one straight down): up, and leaning
     * ahead as the look goes down, so the player's own head never comes between the camera and what lies at their feet. A unit into
     * {@code out}.
     */
    public static void over(double lx, double ly, double lz, double yaw, double[] out) {
        double flat = Math.sqrt(lx * lx + lz * lz);
        double r = Math.toRadians(yaw);
        double fx = flat < 1.0E-4 ? -Math.sin(r) : lx / flat;
        double fz = flat < 1.0E-4 ? Math.cos(r) : lz / flat;
        double sin = Math.max(0.0, Math.min(1.0, -ly));
        out[0] = fx * sin;
        out[1] = Math.sqrt(1.0 - sin * sin);
        out[2] = fz * sin;
    }

    /**
     * How the camera's view turns to meet the player's own look {@link #FOCUS} blocks off, from ({@code x, y, z}) off the eye, for a look as
     * {@link #over} takes it: degrees to the right and down into {@code out}.
     */
    public static void turn(double lx, double ly, double lz, double yaw, double x, double y, double z, double[] out) {
        double flat = Math.sqrt(lx * lx + lz * lz);
        double r = Math.toRadians(yaw);
        double fx = flat < 1.0E-4 ? -Math.sin(r) : lx / flat;
        double fz = flat < 1.0E-4 ? Math.cos(r) : lz / flat;
        double right = -x * fz + z * fx;
        double up = -x * fx * ly + y * flat - z * fz * ly;
        double on = Math.max(1.0, FOCUS - (x * lx + y * ly + z * lz));
        out[0] = -Math.toDegrees(Math.atan2(right, on)) / Math.max(0.35, flat);
        out[1] = Math.toDegrees(Math.atan2(up, on));
    }

    /** The camera's place off the eye for a frame, no wall near (0 to 2), and its view's turn (3, 4), into {@code out}. */
    public static void place(double lx, double ly, double lz, double yaw, Frame frame, double[] out) {
        double[] t = new double[3];
        over(lx, ly, lz, yaw, t);
        double flat = Math.sqrt(lx * lx + lz * lz);
        double r = Math.toRadians(yaw);
        double fx = flat < 1.0E-4 ? -Math.sin(r) : lx / flat;
        double fz = flat < 1.0E-4 ? Math.cos(r) : lz / flat;
        out[0] = -fz * frame.side + t[0] * frame.up - lx * frame.back;
        out[1] = t[1] * frame.up - ly * frame.back;
        out[2] = fx * frame.side + t[2] * frame.up - lz * frame.back;
        turn(lx, ly, lz, yaw, out[0], out[1], out[2], t);
        out[3] = t[0];
        out[4] = t[1];
    }
}
