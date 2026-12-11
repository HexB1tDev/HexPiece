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
 * 5.0.2 (the owner: "Whenever ... the ship is traveling, just make sure, like, when it starts to travel, the sound gently appears, not
 * just pops out of nowhere ... It has to be really smooth"): how loud her sailing sound is (pure; client/fleet/SailingSound plays it,
 * FleetTests). Its loudness wants her way: none at a standstill, {@link #LEAST} as soon as she moves, all of it at full sail; and it
 * only ever eases toward that, {@link #RISE} a tick up (from nothing to all of it in {@link #RISE_TICKS} ticks) and {@link #FALL} a tick
 * down, so it swells in as she gathers way and dies away as she loses it, never a jump.
 */
public final class Sailing {
    /** Her way under which she is still (blocks a tick), and her full sail's (ShipMotion.SAIL_SPEED's last). */
    public static final double STILL = 0.004;
    public static final double FULL = 0.36;
    /**
     * Its loudness once she moves at all, of all of it. 5.1.5 (the owner: "super low volumes, which is currently happening still"):
     * 0.6 (was 0.35: a third of an already quiet loop at a crawl), the loop itself evened and raised (tools/owner_sounds.py SEA).
     */
    public static final double LEAST = 0.6;
    /** Up from nothing to all of it in so many ticks; down from all of it to nothing in so many. */
    public static final int RISE_TICKS = 80;
    public static final int FALL_TICKS = 50;
    public static final double RISE = 1.0 / RISE_TICKS;
    public static final double FALL = 1.0 / FALL_TICKS;
    /** Its loudness at the most (sounds.json's levels it; 5.1.5: all of it, was 0.9), and its pitch from a crawl to full sail. */
    public static final float VOLUME = 1.0F;
    public static final float PITCH_LOW = 0.94F;
    public static final float PITCH_HIGH = 1.04F;

    private Sailing() {
    }

    /** How loud it wants to be (0..1) for her way {@code speed} (blocks a tick, signed), none while she sinks. */
    public static double target(double speed, boolean sinking) {
        double way = Math.abs(speed);
        if (sinking || way < STILL) {
            return 0.0;
        }
        return LEAST + (1.0 - LEAST) * Math.min(1.0, way / FULL);
    }

    /** One tick of its loudness {@code level} easing toward {@code target}. */
    public static double step(double level, double target) {
        if (target > level) {
            return Math.min(target, level + RISE);
        }
        return Math.max(target, level - FALL);
    }

    /** How far she is heard (blocks: sounds.json's attenuation distance for piece.fleet.sailing; it falls off evenly to there). */
    public static final double REACH = 48.0;

    /** How much of her way's sound ({@code target}, 0..1) reaches a listener {@code distance} blocks from where she is heard. */
    public static double heard(double target, double distance) {
        return target * Math.max(0.0, 1.0 - distance / REACH);
    }

    /**
     * 5.1.5 (the owner: "if a sound is playing, none other will play until this one finishes"): ONE ship's sound at a time on a
     * client, however many sail about it. Of the ships each heard {@code heard[i]} (0: still or out of hearing): the one this client is
     * aboard ({@code aboard}, -1 none) while she is heard; else the one already heard ({@code current}, -1 none) while she still is (it
     * never hops between two ships under way); else the loudest; -1 for none. client/fleet/SailingSound follows it, dying away from one
     * ship before it swells in on the next.
     */
    public static int pick(double[] heard, int aboard, int current) {
        if (aboard >= 0 && aboard < heard.length && heard[aboard] > 0.0) {
            return aboard;
        }
        if (current >= 0 && current < heard.length && heard[current] > 0.0) {
            return current;
        }
        int best = -1;
        for (int i = 0; i < heard.length; i++) {
            if (heard[i] > 0.0 && (best < 0 || heard[i] > heard[best])) {
                best = i;
            }
        }
        return best;
    }

    /** Its pitch for her way. */
    public static float pitch(double speed) {
        return (float) (PITCH_LOW + (PITCH_HIGH - PITCH_LOW) * Math.min(1.0, Math.abs(speed) / FULL));
    }

    /**
     * Where it comes from for a listener at (lx, lz) in her frame: the nearest point of her keel line (her length, amidships), so she is
     * heard from her near side, not from her middle 20 blocks off; into out[0..2], her frame, at her waterline.
     */
    public static void source(ShipType t, double lx, double lz, double[] out) {
        out[0] = 0.0;
        out[1] = 0.0;
        out[2] = Math.max(t.minZ, Math.min(t.maxZ, lz));
    }
}
