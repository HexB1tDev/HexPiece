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
package com.hexhaki.piece;

/**
 * 5.0.2 (the owner: "move on to the new sounds that I currently just made"): the owner's own recordings (input/sounds/NewSounds.zip,
 * cut, faded and levelled by tools/owner_sounds.py into sounds/piece/owner). Most play on events that were there (the Conqueror's
 * release, the clash, the swords' and the mace's swings, the Light fruit's explosion, travel and bounce, the String, Magma and Quake
 * fruits' moves, the original's Armament and Haki punch); these are the new events they needed. Pure: names only (PieceSounds
 * registers them).
 */
public final class OwnerSounds {
    /** A fighting style's blow landing: bare (a punch or a kick), with Armament Haki; and missing. */
    public static final String FIST_HIT = "piece.fist.hit";
    public static final String FIST_HAKI_HIT = "piece.fist.haki_hit";
    public static final String FIST_MISS = "piece.fist.miss";
    /** A blade's cut landing (katanas, sabers, Yoru), a mace's blow landing. */
    public static final String SWORD_HIT = "piece.sword.hit";
    public static final String MACE_HIT = "piece.mace.hit";
    /** Armament Haki spreading over a drawn blade (Armament turned on with a blade out, or a blade drawn with it on). */
    public static final String SWORD_ARMAMENT = "piece.sword.armament";
    /**
     * 5.0.3 (the owner: "sometimes the [Haki] turn on sound is also not showing whenever you turn it on ... for the arms ... Most times it
     * doesn't"): Armament Haki turned on and off, played by us the moment it changes (server/SwordServer.playerTick). The original played
     * its own a second late and never with Ryou on (and Ryou's own sound is silenced, the owner's wish): mostly nothing was heard.
     */
    public static final String ARMAMENT_ON = "piece.haki.armament_on";
    public static final String ARMAMENT_OFF = "piece.haki.armament_off";
    /** Thunder Bagua's blow landing (the mace's M2 with Armament Haki). */
    public static final String THUNDER_BAGUA = "piece.mace.thunder_bagua";
    /** 5.3.4: Conquest of the Sea let go (Napoleon's right click with the Conqueror's Haki and Ryou: input/soru/conquest-release.mp3). */
    public static final String CONQUEST = "piece.napoleon.conquest";
    /** Overheat's charge (once, as the rope winds; it fades out when the key is let go) and the Birdcage's (a loop while it pours). */
    public static final String ITO_CHARGE = "piece.ito.charge";
    public static final String ITO_CAGE_CHARGE = "piece.ito.cage_charge";
    /** The phoenix forming and going back. */
    public static final String TORI_TRANSFORM = "piece.tori.transform";
    public static final String TORI_DETRANSFORM = "piece.tori.detransform";

    public static final String[] ALL = {FIST_HIT, FIST_HAKI_HIT, FIST_MISS, SWORD_HIT, MACE_HIT, SWORD_ARMAMENT, ARMAMENT_ON, ARMAMENT_OFF,
        THUNDER_BAGUA, CONQUEST, ITO_CHARGE, ITO_CAGE_CHARGE, TORI_TRANSFORM, TORI_DETRANSFORM};

    private OwnerSounds() {
    }
}
