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
 * 2.6.0: how loud the Conqueror's Haki sounds (pure, tested in {@code LightningTests}). The owner, testing 2.5.9: "Conqueror sounds
 * reduced by 35% but the line evil voice line increased by a ton, its barely audible, after the key is let go, add a proper explosion
 * sound (FROM THE WEB)".
 * <ul>
 *   <li>The original's Conqueror sounds (its {@code conqueror_*} events: the charge, the release, the full release's blast, the
 *       awakening's snap and rumble), played through its {@code delayedSound}, at {@link #QUIETER} of their loudness
 *       ({@code server/ConquerorSounds.pos}); the evil roar too (its sounds.json volume, 0.65 of 2.4.8's, its reach kept).</li>
 *   <li>The evil voice line is not lowered: remade far louder and only the voice (tools/evil_conqueror_sounds.py).</li>
 *   <li>The explosion ({@link #EXPLOSION}: since 5.0.2 the owner's own recordings, tools/owner_sounds.py) the moment G is let go: a full
 *       charge's at full loudness, a partial one's by its charge, a tap's small ({@link #loudness}, {@link #pitch}).</li>
 * </ul>
 */
public final class ConquerorMix {
    /** The original's Conqueror sounds: 35 % quieter. */
    public static final float QUIETER = 0.65F;
    /**
     * The release's boom, by the releaser's path. 2.9.4 (the owner: "Give Conqueror's Haiku release a new proper sound, like even on like
     * all paths, good, bad, normal ... Go search around the web"): each was a CC0 recording from Freesound.org. Since 5.0.2 all three
     * play the owner's own four Conqueror's recordings (sounds/piece/owner/conqueror_1 to 4, tools/owner_sounds.py), as the original's
     * release event does; 5.7.7 removed the last of 2.9.4's web clips, which nothing played.
     */
    public static final String EXPLOSION = "piece.conqueror.explosion";
    public static final String EXPLOSION_GOOD = "piece.conqueror.explosion_good";
    public static final String EXPLOSION_EVIL = "piece.conqueror.explosion_evil";
    /**
     * 2.9.5 (the owner: "There's one sound ... that is way too long, and it keeps playing like way long after you let go of the key ...
     * I think it's a charge sound"): the charge, held. The original plays its charge sound when G is pressed and again at 38, 58, 78 and
     * 100 % (each a second late, as all its Haki sounds), made for its own 1.85 s clip: with 2.9.4's 9 s recording, five of them stacked
     * and the last started a second after a full charge, so it played on for up to 10 s after G was let go. Now its event is silent
     * (sounds.json) and each client holds one sound of its own instead (client/haki/ConquerorChargeSound): the build-up from the press,
     * a loop of its crackling tail once that is spent, both fading out the moment G is let go.
     */
    public static final String CHARGE = "piece.conqueror.charge";
    public static final String CHARGE_HOLD = "piece.conqueror.charge_hold";
    /** 4.4.6: the clash's own (tools/clash_sounds.py, CC0 from the web): the wills' impact (and the bubble's explosion), a lightning bang
     * through the struggle, and the struggle's two loops (the raging wind, the arcs crackling under it). */
    public static final String CLASH_IMPACT = "piece.conqueror.clash_impact";
    /**
     * 5.1.8 (the owner: "The sound is to be played exactly at the same time as the clash between wheels happens, aka the clash between
     * hotkeys. This sound, as soon as the fucking thing starts, is to play. And if it goes on for long enough, then the current one that
     * is already in place is the one that plays after. If not, then this is the final one"): the owner's clash recording, played by each
     * client the moment the wills collide (client/haki/ConquerorClashFx), at the meeting point; after it, if the clash goes on,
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

    /** The boom for an alignment (Alignment's: at or under -25 evil, at or over 25 good). */
    public static String explosion(int alignment) {
        return alignment <= -25 ? EXPLOSION_EVIL : alignment >= 25 ? EXPLOSION_GOOD : EXPLOSION;
    }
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
