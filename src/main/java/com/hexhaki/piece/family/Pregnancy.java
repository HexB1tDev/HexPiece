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
package com.hexhaki.piece.family;

/**
 * 4.2.0 (the owner: "We're gonna also have the pregnancy system from ... the Hex Ghoul mod ... the same belly model whenever you get
 * pregnant. Female players being able to be pregnant, npcs as well"): a pregnancy (pure, tested; HexGhoul's family/Pregnancy), for any
 * woman: a female player or a female NPC. Two Minecraft days from the night she conceived to the birth ({@link #TERM}); her belly shows
 * from a fifth of the way and swells gently to its fullest at the end ({@link #belly}); how far along she is ({@link Stage}) colours what
 * she says; the father is told at {@link #ALERTS}.
 */
public final class Pregnancy {
    /** Conception to birth (game ticks): two Minecraft days, the nights slept through counted ({@link #slept}). */
    public static final long TERM = 48000L;
    /** How far along before her belly starts to show. */
    public static final double SHOWS = 0.2;
    /** How far out (model pixels) her belly is at its fullest, in front of the torso. */
    public static final float BELLY_OUT = 1.7F;
    /** How far along the parents are told something (the first kick, the weight of it, her time close). */
    public static final double[] ALERTS = {0.35, 0.7, 0.93};

    /** Early (nothing shows), along (it shows), late (heavy, tired), due. */
    public enum Stage {
        EARLY, ALONG, LATE, DUE
    }

    private Pregnancy() {
    }

    /** How far along (0..1) at {@code now}, conceived at {@code conceived} (game ticks). */
    public static double progress(long conceived, long now) {
        return Math.max(0.0, Math.min(1.0, (now - conceived) / (double) TERM));
    }

    /**
     * The time slept through: how much further the day has gone ({@code day} ticks) than the game itself ({@code game}) since both were
     * looked at. A night skipped in a bed counts for a pregnancy and a childhood as any night does.
     */
    public static long slept(long game, long day) {
        return Math.max(0L, Math.min(TERM, day - game));
    }

    public static boolean due(long conceived, long now) {
        return now - conceived >= TERM;
    }

    /** How much of her belly's fullest swell shows (0..1): none before {@link #SHOWS}, then easing in to all of it at the end. */
    public static float belly(double progress) {
        double t = Math.max(0.0, Math.min(1.0, (progress - SHOWS) / (1.0 - SHOWS)));
        return (float) (t * t * (3.0 - 2.0 * t));
    }

    public static Stage stage(double progress) {
        if (progress >= 1.0) {
            return Stage.DUE;
        }
        return progress < SHOWS ? Stage.EARLY : progress < 0.75 ? Stage.ALONG : Stage.LATE;
    }

    /** Which alerts ({@link #ALERTS} by index, as bits) going from {@code before} to {@code after} crosses. */
    public static int crossed(double before, double after) {
        int bits = 0;
        for (int i = 0; i < ALERTS.length; i++) {
            if (before < ALERTS[i] && after >= ALERTS[i]) {
                bits |= 1 << i;
            }
        }
        return bits;
    }

    /** What the mother feels at alert {@code i} (said to her, a player), and what the father is told ({@code name}: hers). */
    public static String felt(int i) {
        return switch (i) {
            case 0 -> "You feel the baby move for the first time.";
            case 1 -> "The baby kicks hard. It won't be long now.";
            default -> "Your time is close. The baby will come any moment now.";
        };
    }

    /** What she tells the father herself, as each comes. */
    public static String told(int i) {
        return switch (i) {
            case 0 -> "Come here, quick, give me your hand. Feel that? The baby moved!";
            case 1 -> "Oof. I'm getting heavy, and this one kicks like a pirate.";
            default -> "It's close now, I can feel it. Stay near me, okay?";
        };
    }
}
