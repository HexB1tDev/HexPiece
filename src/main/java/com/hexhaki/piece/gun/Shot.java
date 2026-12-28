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

/**
 * What a gun fires beside the ball itself: what trails behind it, what bursts where it strikes ({@link ShotArt}) and what it does to the body
 * it strikes (server/GunShots.mark). Two guns of a kind hit equally hard whatever their rank: a shot of its own is a small perk and a style.
 */
public enum Shot {
    /** The plain lead ball of a pistol or a Marine's rifle. */
    LEAD(0, 0, 0.0, 0xD9B26F, null),
    /** Reef Ripper: drops of the sea, and the shark's teeth shut on what is struck. */
    DROPS(12, 16, 0.55, 0x4FE0D0, "Water shot: the shark's teeth hold on, the target is slowed"),
    /** Cloudburst: a road of cloud left hanging in the air. */
    CLOUD(20, 18, 0.5, 0xDDF1FF, "Cloud shot: throws the target up into the air, to drift down"),
    /** Oni's Grin: chunky flames. */
    FIRE(10, 16, 0.42, 0xFF9A3C, "Fire shot: sets the target alight"),
    /** Dead Reckoning: violet stars, left on the ball's way like a course on a chart. */
    STARS(20, 18, 1.7, 0xC48CFF, "Star shot: three times as fast, the target glows through walls"),
    /** Justice Tide: a breaking wave. */
    TIDE(12, 18, 1.1, 0x7CC0FF, "Tide shot: a wave throws the target back and puts out fires"),
    /** Sakura Storm: petals that cut. */
    PETALS(22, 22, 0.45, 0xFF9CC4, "Petal shot: five petals go on cutting the target");

    /** How long what trails behind hangs in the air, and what bursts where it strikes lasts (ticks); how far apart its pieces are (blocks). */
    public final int hangs;
    public final int bursts;
    public final double step;
    /** Its colour in a tooltip (0xRRGGBB), and what the tooltip says of it (null: nothing). */
    public final int colour;
    public final String says;

    Shot(int hangs, int bursts, double step, int colour, String says) {
        this.hangs = hangs;
        this.bursts = bursts;
        this.step = step;
        this.colour = colour;
        this.says = says;
    }

    /** How long after the ball is gone something of it is still to be seen (ticks). */
    public int after() {
        return Math.max(this.hangs, this.bursts);
    }

    /** The marks a shot leaves on whom it strikes: the slowing, the drifting down, the fire (seconds) and the glow; no boss is slowed or thrown. */
    public static final int SLOWED = 40;
    public static final int DRIFTS = 50;
    public static final int BURNS = 4;
    public static final int GLOWS = 120;
    /** How hard the cloud throws up, and the wave back (blocks a tick). */
    public static final double LIFT = 0.55;
    public static final double SURGE = 1.0;
    /** The petals' cuts: how many, how far apart (ticks) and what each takes. */
    public static final int CUTS = 5;
    public static final int CUT_EVERY = 10;
    public static final float CUT = 0.5F;
}
