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
package com.hexhaki.piece.gear;

/**
 * The Nika fruit's own sound events ({@code hexhaki:piece.gear.*}, sounds.json): the drums of its awakening (server/NikaAwakening), its
 * song, and its moves' own. Pure: names only (PieceSounds registers them).
 */
public final class GearSounds {
    private GearSounds() {
    }

    /** One beat of the drums of liberation (a deep tribal floor tom). */
    public static final String DRUM = "piece.gear.drum";
    /** The last, heaviest beat (a heavy cinematic drum hit). */
    public static final String DRUM_BIG = "piece.gear.drum_big";

    /** Dawn Pistol's cartoon punch where it lands (server/NikaPistol). */
    public static final String DAWN_PISTOL = "piece.gear.dawn_pistol";

    /** Goof Ball's ball of smoke whirling (a loop while it lasts: client/gear/NikaWhipClient), its punches landing, the ball popping. */
    public static final String GOOF = "piece.gear.goof";
    public static final String GOOF_PUNCH = "piece.gear.goof_punch";
    public static final String GOOF_POP = "piece.gear.goof_pop";
    /** A limb or a bolt swung through the air; Dawn Whip's unwinding whoosh; the whip's crack. */
    public static final String WIND = "piece.gear.whip_wind";
    public static final String SPIN = "piece.gear.whip_spin";
    public static final String CRACK = "piece.gear.whip_crack";
    /** Gear 5's song (HexB1tDev's own music: tools/nika_song.py; client/gear/NikaSong plays it). */
    public static final String SONG = "piece.gear.song";

    /**
     * The original's own Gear 5 events, played where the original plays them, on other sounds (sounds.json overrides each event, its
     * subtitle kept): everything that stretches (the punch thrown, the Gatling's fists, Rocket's haul, a limb thrown, Coil Spring, Gigante
     * swelling) on the mod's own recording of rubber (OwnerSounds.STRETCH, tools/owner_sounds.py), the blows that land and the Bajrang
     * Gun's impact on cartoon recordings (CC0, tools/gear_sounds.py, credited in sounds/piece/nika/SOURCES.txt), the rest on Minecraft's
     * own (tools/vanilla_sounds.py). Event, then its cartoon clips.
     */
    public static final String[][] REDONE = {
        {"gear5_pistol", "pistol1"}, {"gear5_impact", "impact1"}, {"gear5_gatling", "gatling1", "gatling2"}, {"gear5_rocket", "rocket1"},
        {"gear5_dodge", "dodge1"}, {"gear5_giant", "giant1"}, {"gear5_whip", "throw1"}, {"gear5_bajrang_charge", "charge1"},
        {"gear5_bajrang_slam", "slam1"}, {"gear5_bajrang_impact", "boom1"}, {"gear5_coil", "coil1"}, {"gear5_sky_bounce", "bounce1"},
        {"gear5_rubber_world", "world1"},
    };

    /** Every event and its clips (assets/hexhaki/sounds/piece/gear/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {DRUM, "drum1"}, {DRUM_BIG, "drum2"}, {DAWN_PISTOL, "dawn_pistol1"}, {GOOF, "goof_spin"}, {GOOF_PUNCH, "dawn_pistol1"},
        {GOOF_POP, "goof_pop1"}, {WIND, "whip_wind1"}, {SPIN, "whip_spin1"}, {CRACK, "whip_crack1"},
    };
}
