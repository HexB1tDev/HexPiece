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
package com.hexhaki.piece.clash;

/**
 * How a clash of wills or of fists shakes the view (degrees), for the two in it and for whoever is near alike: a tremble that never lets go
 * while the two push against each other, a jolt as they meet and a harder one as it breaks. Added to the view after every camera of the
 * clash has had its say (client/haki/ConquerorClashFx, client/fist/MeetFx), times the player's own setting (client/fx/ClashCamera). Pure.
 */
public final class ClashShake {
    /** The tremble while two push, the jolt as they meet, and as it breaks. */
    public static final double HELD = 1.5;
    public static final double MEETS = 3.4;
    public static final double BREAKS = 4.6;
    /** How long each jolt lasts (ticks), how far off it is felt (blocks), and the most there ever is. */
    public static final double MEETS_FOR = 16.0;
    public static final double BREAKS_FOR = 28.0;
    public static final double REACH = 96.0;
    public static final double MOST = 5.5;

    private ClashShake() {
    }

    /** The share of it felt {@code far} blocks off: all of it by the two in it and close by, none past {@link #REACH}. */
    public static double felt(double far) {
        return far >= REACH ? 0.0 : far <= 12.0 ? 1.0 : 1.0 - 0.85 * (far - 12.0) / (REACH - 12.0);
    }

    /** A jolt of {@code size} that began {@code since} ticks ago and dies away in {@code lasts}. */
    public static double jolt(double size, double since, double lasts) {
        double left = 1.0 - since / lasts;
        return since < 0.0 || left <= 0.0 ? 0.0 : size * left * left;
    }

    /** How hard it shakes: {@code met} ticks after the two met (negative: not yet), {@code broke} after it broke (negative: not yet), of {@code might}. */
    public static double size(double met, double broke, double might) {
        double held = met < 0.0 ? 0.0 : broke < 0.0 ? HELD * (0.7 + 0.3 * Math.min(1.0, met / 60.0)) : 0.0;
        double strong = 0.75 + 0.35 * Math.max(0.0, Math.min(1.5, might));
        return Math.min(MOST, (held + jolt(MEETS, met, MEETS_FOR) + jolt(BREAKS, broke, BREAKS_FOR)) * strong);
    }

    /** What {@code size} degrees of it turn the view by at {@code t} (ticks): {roll, pitch, yaw}. */
    public static double[] turn(double size, double t) {
        return new double[] {
            size * (0.62 * Math.sin(t * 2.9) + 0.38 * Math.sin(t * 6.7 + 1.1)),
            size * 0.6 * (0.65 * Math.sin(t * 3.7 + 0.4) + 0.35 * Math.sin(t * 8.3)),
            size * 0.45 * (0.65 * Math.sin(t * 3.1 + 2.0) + 0.35 * Math.sin(t * 7.4 + 0.7))};
    }
}
