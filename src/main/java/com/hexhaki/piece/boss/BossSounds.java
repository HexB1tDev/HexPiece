package com.hexhaki.piece.boss;

/**
 * The legendary bosses' sounds: {name, the Minecraft sound it plays ("" none yet), volume, pitch, subtitle}. The roars are the owner's
 * (2026-12-10: "I'm gonna give you the sound for the roars, so don't make them up, or just keep an empty space for them"): their events
 * are registered and played, silent until the owner's files are put in (sounds.json: an empty list). The rest are Minecraft's own.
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
    };

    private BossSounds() {
    }
}
