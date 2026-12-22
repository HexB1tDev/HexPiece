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

import java.util.Set;

/** What Gear 5's own clips leave to the game. */
public final class GearClips {
    /**
     * Gear 5's clips of the whole body, no arm of their own to show in first person: how it stands, runs, bounds, lands, dodges, laughs
     * and winds up. PlayerAnimator puts the game's own hands away for as long as a clip it draws in first person plays, and the stance and
     * the run play for as long as Gear 5 stands or runs, so these leave the first person to the game: the hands, and what they hold, stay
     * where they are (client/PieceHooks.ownFirstPerson).
     */
    public static final Set<String> BODY_ONLY = Set.of("gear5_stance", "gear5_run", "gear5_jump", "gear5_land", "gear5_bounce",
        "gear5_dodge_backflip", "gear5_dodge_jumpback", "gear5_dodge_jumpover", "gear5_dodge_sideflip", "gear5_gigante_laugh",
        "gear5_giant_charge", "gear5_coil_charge", "gear5_goof_dizzy", "gear5_dawn_pop", "nika_bolt_land");

    private GearClips() {
    }
}
