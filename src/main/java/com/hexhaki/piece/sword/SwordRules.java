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
 * The Swordsman's numbers (pure, tested): charge, sizes, reaches, damage, costs, cooldowns and the timing of draws and sheathings. Each value
 * here is the default; the server's config ({@code PieceConfig}, {@code hexpiece-server.toml}) may change it, and {@link #lerp} scales a
 * charged value between its minimum and maximum.
 */
public final class SwordRules {
    /** Ticks of charge that make a full charge, and the charge under which a release counts as the minimum. */
    /**
     * How many times slower a mace's cuts are than a blade's (its clips are written this many times longer by tools/sword_anims.py MACE_SLOW;
     * server/SwordServer reads its cuts on a clock this many times slower).
     */
    public static final int MACE_SLOW = 2;
    /**
     * A naginata's cuts: swung with both hands, this many times slower than a katana's (tools/naginata_cuts.py writes them that long;
     * always, with Armament Haki too), each landing {@link #NAGINATA_HEFT} times as hard and leaving a bleeding wound
     * ({@link #NAGINATA_BLEED} deep, for {@link #NAGINATA_BLEED_TICKS} ticks; a finisher's {@link #NAGINATA_BLEED_DEEP}), the next one
     * {@link #NAGINATA_CHAIN} ticks later than a katana's would follow, once the shaft is back up at the shoulder.
     */
    public static final int NAGINATA_SLOW = 2;
    public static final float NAGINATA_HEFT = 2.5F;
    public static final int NAGINATA_CHAIN = 5;
    public static final int NAGINATA_BLEED = 3;
    public static final int NAGINATA_BLEED_DEEP = 5;
    public static final int NAGINATA_BLEED_TICKS = 120;
    public static final int CHARGE_MAX = 40;
    public static final int CHARGE_MIN = 4;
    /** The physical (no Haki) charged cut: damage and how far past the blade's tip it reaches, at the least and the full charge. */
    public static final double CUT_DAMAGE_MIN = 9.0;
    public static final double CUT_DAMAGE_MAX = 20.0;
    public static final double CUT_REACH_MIN = 1.2;
    public static final double CUT_REACH_MAX = 2.6;
    public static final int CUT_COOLDOWN = 24;
    /**
     * The Haki slash: its height (the vertical cutting plane), travel distance, damage and Haki energy cost, least to full charge: at full
     * charge a plane 64 blocks tall that flies 220 blocks.
     */
    public static final double SLASH_HEIGHT_MIN = 2.0;
    public static final double SLASH_HEIGHT_MAX = 64.0;
    public static final double SLASH_RANGE_MIN = 16.0;
    public static final double SLASH_RANGE_MAX = 220.0;
    public static final double SLASH_DAMAGE_MIN = 8.0;
    public static final double SLASH_DAMAGE_MAX = 40.0;
    public static final double SLASH_COST_MIN = 10.0;
    public static final double SLASH_COST_MAX = 35.0;
    /** Blocks a tick, least to full charge. */
    public static final double SLASH_SPEED = 1.8;
    public static final double SLASH_SPEED_MAX = 4.0;
    /**
     * The slash's thickness across its flight (blocks), one block at every charge: it hits what a wall {@link #SLASH_WIDTH} thick passes
     * through, cuts a trench one block wide and is drawn no wider: its body {@link #SLASH_BODY} across in the ground, thinning to its peak
     * ({@link #slashThicknessAt}), its glow and tongues squeezed into the rest ({@code SlashMesh.squeeze}). The hit, the cut and the wave
     * are alike.
     */
    public static final double SLASH_WIDTH = 1.0;
    public static final double SLASH_BODY = 0.7;
    /** The wave's shape, in its height: how far its leading edge stands ahead of the cutting line and its back slope runs behind it. */
    public static final double SLASH_FRONT = 0.18;
    public static final double SLASH_BACK = 0.48;
    /** Ticks before the next Haki slash: 30 seconds; while it cools, the charged cut is steel alone (its own cooldown). */
    public static final int SLASH_COOLDOWN = 600;
    /**
     * 6.8.5: the naginata's flying slash, sent off from its Haki slam (server/SwordServer.naginataSlash): Yoru's upright wave much
     * shorter in range and height, and {@link #NAGINATA_SLASH_WIDE} times as wide (the wall it hits with, the channel it cuts and the
     * wave drawn alike). It never cuts anyone in half.
     */
    public static final double NAGINATA_SLASH_HEIGHT_MIN = 3.0;
    public static final double NAGINATA_SLASH_HEIGHT_MAX = 14.0;
    public static final double NAGINATA_SLASH_RANGE_MIN = 8.0;
    public static final double NAGINATA_SLASH_RANGE_MAX = 36.0;
    public static final double NAGINATA_SLASH_WIDE = 3.0;
    /** A captain's slash stays the size it was (a pirate captain is not to carve the world). */
    public static final double NPC_SLASH_HEIGHT_MAX = 6.0;
    public static final double NPC_SLASH_RANGE_MAX = 36.0;
    /** The terrain cut's budget: block positions looked at and blocks removed, per slash per tick (four times that for all slashes). */
    public static final int CUT_CHECKS_PER_TICK = 2400;
    public static final int CUT_BREAKS_PER_TICK = 240;
    /**
     * Ticks at rest before a katana or a saber goes back in its saya (ten seconds), and how long the sheathing and the draw take. From the
     * saya, a cut or the right click waits for the whole draw; the quick draw does not.
     */
    public static final int SHEATHE_DELAY = 200;
    public static final int SHEATHE_TICKS = 24;
    public static final int DRAW_TICKS = 28;
    /**
     * A katana's draw takes 28 ticks and its sheathing 24, Gryphon's the same (every blade shares the katanas' animations); Yoru, the
     * great sword pulled off the back, 44 and 36.
     */
    public static final int YORU_DRAW_TICKS = 44;
    public static final int YORU_SHEATHE_TICKS = 36;
    /**
     * The saber's right click, the flurry: broad cuts crossing one another for as long as it is held ({@link #FLURRY_LEAST} ticks of them for a tap,
     * {@link #FLURRY_MOST} at the most), one every {@link #FLURRY_STEP} ticks after the {@link #FLURRY_IN} the blade takes to come up,
     * then one last wide cut ({@code sword_flurry_end}). A slash holds nobody: whoever is in it can step out of it.
     */
    public static final int FLURRY_IN = 4;
    public static final int FLURRY_STEP = 4;
    public static final int FLURRY_LOOP = 16;
    public static final int FLURRY_LEAST = 8;
    public static final int FLURRY_MOST = 24;
    public static final int FLURRY_END = 13;
    public static final int FLURRY_END_FROM = 3;
    public static final int FLURRY_END_TO = 4;
    public static final float FLURRY_DAMAGE = 2.4F;
    public static final float FLURRY_LAST = 8.0F;
    public static final int FLURRY_COOLDOWN = 50;
    /** Past the blade's tip, the cut's swept volume reaches this far (blocks): the air the cut moves. And the volume's radius. */
    public static final double EXTEND = 0.8;
    /** The same for a katana, a saber or Yoru: the arm goes round at its whole length, and the body does not step into the cut for it. */
    public static final double EXTEND_LONG = 1.2;

    /** How far past its point (blocks) {@code katana} cuts, its own length aside ({@link Katana#reach}). */
    public static double extend(Katana katana) {
        return katana == null || katana.category() == Katana.Category.MACE || katana.category() == Katana.Category.NAGINATA ? EXTEND : EXTEND_LONG;
    }
    public static final double RADIUS = 0.35;
    /**
     * 2.4.5: model px from the guard to the point of the blade every cut's path is written with (tools/sword_rig.py BLADE_TIP), of its
     * mesh (2.6.2: drawn, and its path written, {@link Katana#SIZE} times as long).
     */
    public static final float PATH_TIP = 21.0F;
    /** 2.4.5: blocks a model px of a blade in a player's hand comes to (a pixel, at the player model's 0.9375 scale). */
    public static final double PX = 0.9375 / 16.0;

    private SwordRules() {
    }

    /** 2.3.2: how long {@code katana}'s draw takes (null: a katana's). */
    public static int drawTicks(Katana katana) {
        if (katana != null && katana.carry() == Katana.Carry.BACK) {
            return YORU_DRAW_TICKS; // 3.8.7: every weapon off the back (the mace's pull-out is slow too)
        }
        return DRAW_TICKS;
    }

    /** 2.3.2: how long {@code katana}'s sheathing takes (null: a katana's). */
    public static int sheatheTicks(Katana katana) {
        if (katana != null && katana.carry() == Katana.Carry.BACK) {
            return YORU_SHEATHE_TICKS;
        }
        return SHEATHE_TICKS;
    }

    /**
     * Where the slash's plane is centred, above the point it flies from (the eye): it stands up from a little below the feet (a trench as
     * deep as a tenth of its height, at most two and a half blocks) instead of being centred on the eye, so a tall one towers over the
     * land rather than digging a canyon under its owner.
     */
    public static double slashCentre(double height) {
        return height / 2.0 - 1.6 - Math.min(2.5, height * 0.1);
    }

    /** How thick across its flight the wall a slash hits with is: {@link #SLASH_WIDTH}, whatever its height (2.4.9). */
    public static double slashThickness(double height) {
        return SLASH_WIDTH;
    }

    /** The share of that thickness the wave has {@code v} of the way up (0 the trench, 1 the peak). */
    public static double slashProfile(double v) {
        return Math.pow(Math.max(0.0, 1.0 - Math.max(0.0, v)), 0.6);
    }

    /** How thick the wave's body is {@code v} of the way up: {@link #SLASH_BODY} in the ground, thinning, never under a block's tenth. */
    public static double slashThicknessAt(double height, double v) {
        return Math.max(0.1, SLASH_BODY * slashProfile(v));
    }

    /**
     * The trench the slash cuts is at most this wide (blocks: one cell a row, on the slash's line), however wide the wave's body is drawn;
     * what it cuts drops nothing and grows back (server/Scars).
     */
    public static final double TRENCH_MAX = 1.0;

    /** How wide the trench is {@code v} of the way up the slash: the body's width there, never over {@link #TRENCH_MAX}. */
    public static double trenchAt(double height, double v) {
        return Math.min(TRENCH_MAX, slashThicknessAt(height, v));
    }

    /** How charged (0 at the least, 1 at the full charge) a release after {@code ticks} of charging is. */
    public static double charge(long ticks, int max) {
        long clamped = Math.max(CHARGE_MIN, Math.min(max, ticks));
        return max <= CHARGE_MIN ? 1.0 : (clamped - CHARGE_MIN) / (double) (max - CHARGE_MIN);
    }

    public static double lerp(double min, double max, double charge) {
        return min + (max - min) * Math.max(0.0, Math.min(1.0, charge));
    }
}
