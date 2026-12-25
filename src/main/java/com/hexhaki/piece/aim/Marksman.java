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
package com.hexhaki.piece.aim;

import com.hexhaki.piece.gun.Gun;

/**
 * How well somebody shoots who has been taught to, pure: from 0 (has never held one) to 100. A lesson brings the more the better it went and
 * the less they knew, and the third one of a day hardly anything. What it is worth: how far off true a ball of theirs goes, how long they take
 * to aim and to load, and from when they trust themselves to shoot past the one they love.
 */
public final class Marksman {
    public static final int BEST = 100;
    /** Under this they have not finished a single lesson: they do not fire at anything alive. */
    public static final int FIRES = 8;
    /** Where each name of it begins. */
    static final int[] FROM = {0, FIRES, 30, 55, 80, 96};
    static final String[] NAMES = {"Has never fired one", "Learning", "Steady hands", "A good shot", "A sharpshooter", "A deadeye"};
    /** What a perfect lesson brings one who knows nothing, and what is left of it the second and third time in a day. */
    static final double LESSON = 16.0;
    static final double[] TODAY = {1.0, 0.6, 0.25};

    private Marksman() {
    }

    public static int rank(int skill) {
        int at = 0;
        for (int i = 0; i < FROM.length; i++) {
            at = skill >= FROM[i] ? i : at;
        }
        return at;
    }

    public static String name(int skill) {
        return NAMES[rank(skill)];
    }

    /** {@code skill} after a lesson that went {@code well} (0 to 1), the {@code today}-th of the day (0 the first). */
    public static int taught(int skill, double well, int today) {
        double part = today < TODAY.length ? TODAY[Math.max(0, today)] : 0.0;
        double by = LESSON * (0.25 + 0.75 * Math.max(0.0, Math.min(1.0, well))) * (1.0 - 0.72 * skill / BEST) * part;
        int after = skill + (int) Math.round(by);
        return Math.min(BEST, today == 0 ? Math.max(after, FIRES) : after); // (whoever has had one whole lesson has fired a gun)
    }

    /** How far off true a ball goes at {@code distance} blocks (degrees either way): a novice's wild, a deadeye's a hand's breadth. */
    public static double spread(int skill, double distance) {
        double s = Math.max(0.0, Math.min(1.0, skill / (double) BEST));
        return 0.7 + 7.3 * Math.pow(1.0 - s, 1.4) + (0.16 - 0.13 * s) * Math.max(0.0, distance);
    }

    /** From how far off they fire at all (blocks). */
    public static double range(Gun gun, int skill) {
        return (gun.twoHanded() ? 18.0 : 12.0) + (gun.twoHanded() ? 18.0 : 12.0) * skill / BEST;
    }

    /** Ticks from the gun coming up to the shot. */
    public static int aim(int skill) {
        return 40 - 26 * Math.max(0, Math.min(BEST, skill)) / BEST;
    }

    /** Ticks to load again. */
    public static int reload(Gun gun, int skill) {
        int best = gun.twoHanded() ? 64 : 42;
        return best + 48 * (BEST - Math.max(0, Math.min(BEST, skill))) / BEST;
    }

    /** How near the player may stand to the line of a shot of theirs (blocks): a novice leaves a wide berth. */
    public static double berth(int skill) {
        return 2.4 - 1.5 * Math.max(0, Math.min(BEST, skill)) / BEST;
    }
}
