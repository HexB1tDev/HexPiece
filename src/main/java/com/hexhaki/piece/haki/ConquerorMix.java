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
package com.hexhaki.piece.haki;

/**
 * How loud the Conqueror's Haki sounds (pure, tested in {@code LightningTests}).
 * <ul>
 *   <li>A held release is heard as one explosion ({@link #EXPLOSION}) the moment G is let go: a blast with its low end, and the Conqueror's
 *       thunder rolling out of it, in one clip (tools/fruit_sounds.py, "release"). A full charge's is at full loudness, a partial one's
 *       by its charge ({@link #loudness}, {@link #pitch}).</li>
 *   <li>The original's own Conqueror sounds (its {@code conqueror_*} events), played a second late through its {@code delayedSound}, are
 *       not heard at all ({@code server/ConquerorSounds.pos}).</li>
 * </ul>
 */
public final class ConquerorMix {
    /** The release's explosion: four of them (sounds/piece/release/boom1 to 4). */
    public static final String EXPLOSION = "piece.conqueror.explosion";
    /**
     * The charge, held. The original plays its charge sound five times a charge, each a second late, which rang on long after G was let
     * go: its event is silent (sounds.json) and each client holds one sound of its own instead (client/haki/ConquerorChargeSound): the
     * build-up from the press, a loop of its crackling tail once that is spent, both fading out the moment G is let go.
     */
    public static final String CHARGE = "piece.conqueror.charge";
    public static final String CHARGE_HOLD = "piece.conqueror.charge_hold";
    /** The clash's own: the wills' impact (and the bubble's explosion), a lightning bang
     * through the struggle, and the struggle's two loops (the raging wind, the arcs crackling under it). */
    public static final String CLASH_IMPACT = "piece.conqueror.clash_impact";
    /**
     * The clash's opening, played by each client the moment the wills collide (client/haki/ConquerorClashFx), at the meeting point; after
     * it, if the clash goes on,
     * {@link #CLASH_IMPACT} then {@link #CLASH_WIND} as before (haki/LightningGate.OPENING ranks it above every Haki sound).
     */
    public static final String CLASH_OPEN = "piece.conqueror.clash_open";
    /**
     * How loud each client plays the opening and the first collision: full (a volume over 1 only carries further: their 64 blocks half
     * again, 96, as far as the server let the first collision be heard).
     */
    public static final float CLASH_OPEN_VOLUME = 1.5F;
    public static final String CLASH_BANG = "piece.conqueror.clash_bang";
    public static final String CLASH_WIND = "piece.conqueror.clash_wind";
    public static final String CLASH_CRACKLE = "piece.conqueror.clash_crackle";
    public static final String[] CLASH = {CLASH_OPEN, CLASH_IMPACT, CLASH_BANG, CLASH_WIND, CLASH_CRACKLE};

    /**
     * The explosion's sounds.json volume is 1 / SCALE: it is sent at SCALE times its loudness, so the server sends it as far as a sound
     * that loud (16 blocks times the volume sent: 64 for a full release) while the game plays it at its loudness (a volume over 1 is
     * only reach, never louder).
     */
    public static final float SCALE = 4.0F;
    /** A tap's explosion, and a partial charge's from its least to its most (a full charge: 1). */
    public static final float TAP = 0.4F;
    public static final float PARTIAL_LEAST = 0.5F;
    public static final float PARTIAL_MOST = 0.85F;

    private ConquerorMix() {
    }

    /** How loud the explosion of a release of {@code power} (0..1) is (0..1). */
    public static float loudness(float power, boolean tap) {
        if (tap) {
            return TAP;
        }
        if (power >= 0.999F) {
            return 1.0F;
        }
        float p = Math.max(0.0F, Math.min(1.0F, power));
        return PARTIAL_LEAST + (PARTIAL_MOST - PARTIAL_LEAST) * p;
    }

    /** The volume the explosion is sent at (its loudness times {@link #SCALE}). */
    public static float volume(float power, boolean tap) {
        return loudness(power, tap) * SCALE;
    }

    /** Its pitch: a full charge's the deepest, a tap's the highest (smaller sounds higher). */
    public static float pitch(float power, boolean tap) {
        if (tap) {
            return 1.15F;
        }
        float p = Math.max(0.0F, Math.min(1.0F, power));
        return 1.06F - 0.14F * p;
    }
}
