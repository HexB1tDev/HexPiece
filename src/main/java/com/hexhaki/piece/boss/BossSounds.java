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
package com.hexhaki.piece.boss;

/**
 * The legendary bosses' sounds: {name, the Minecraft sound it plays ("" a file of the mod's own), volume, pitch, subtitle}. The roars and
 * the themes are HexB1tDev's own recordings, cut and levelled by tools/boss_sounds.py; the rest are Minecraft's own.
 */
public final class BossSounds {
    public static final String KRAKEN_ROAR = "piece.kraken.roar";
    public static final String DRAGON_ROAR = "piece.dragon.roar";
    public static final String SLAM = "piece.kraken.slam";
    public static final String EMERGE = "piece.kraken.emerge";
    public static final String BEAK = "piece.kraken.beak";
    public static final String BITE = "piece.dragon.bite";
    public static final String BREATH = "piece.dragon.breath";
    public static final String WINGS = "piece.dragon.wings";
    public static final String INTRO = "piece.boss.intro";
    /** 5.6.7: the Kraken's bubbles bursting and blown, its ink, a tentacle's sweep; Pyrrhax thrashing out of the sea. */
    public static final String BUBBLE = "piece.kraken.bubble";
    public static final String VOLLEY = "piece.kraken.volley";
    public static final String INK = "piece.kraken.ink";
    public static final String SWEEP = "piece.kraken.sweep";
    public static final String WATER = "piece.dragon.water";
    /**
     * The bosses' themes, HexB1tDev's own music, looped while they live (boss/ThemeRules; client/boss/BossTheme): each as a stream and, its
     * name with {@link #WHOLE} after it, as a whole recording, for an engine with no channel left for a stream.
     */
    public static final String THEME_PYRRHAX = "piece.boss.theme_pyrrhax";
    public static final String THEME_KRAKEN = "piece.boss.theme_kraken";
    public static final String WHOLE = "_whole";

    public static final String[][] EVENTS = {
        {KRAKEN_ROAR, "", "4.0", "1.0", "The Kraken roars"},
        {DRAGON_ROAR, "", "4.0", "1.0", "Pyrrhax roars"},
        {SLAM, "entity.generic.explode", "2.0", "0.6", "A tentacle slams down"},
        {EMERGE, "entity.player.splash.high_speed", "3.0", "0.5", "Something rises from the deep"},
        {BEAK, "entity.ravager.attack", "3.0", "0.5", "The Kraken's beak snaps"},
        {BITE, "entity.ravager.attack", "3.0", "0.7", "Pyrrhax bites"},
        {BREATH, "entity.blaze.shoot", "3.0", "0.5", "Pyrrhax breathes fire"},
        {WINGS, "entity.ender_dragon.flap", "3.0", "0.8", "Great wings beat"},
        {INTRO, "ui.toast.challenge_complete", "1.0", "0.6", "A legend appears"},
        {BUBBLE, "block.bubble_column.bubble_pop", "3.0", "0.45", "A great bubble bursts"},
        {VOLLEY, "block.bubble_column.upwards_inside", "3.0", "0.5", "The Kraken blows bubbles"},
        {INK, "entity.squid.squirt", "4.0", "0.45", "The Kraken spews ink"},
        {SWEEP, "entity.player.attack.sweep", "3.0", "0.4", "A tentacle sweeps"},
        {WATER, "entity.generic.splash", "3.0", "0.5", "Pyrrhax thrashes out of the water"},
        {THEME_PYRRHAX, "", "1.0", "1.0", "Pyrrhax's theme"},
        {THEME_KRAKEN, "", "1.0", "1.0", "The Kraken's theme"},
        {THEME_PYRRHAX + WHOLE, "", "1.0", "1.0", "Pyrrhax's theme"},
        {THEME_KRAKEN + WHOLE, "", "1.0", "1.0", "The Kraken's theme"},
    };

    private BossSounds() {
    }
}
