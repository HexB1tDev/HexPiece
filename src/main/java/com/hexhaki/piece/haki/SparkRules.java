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

import java.util.regex.Pattern;

/**
 * Which of the clips a player is set playing are moves, for the Conqueror's lightning that sparks off the body with one (server/ConquerorAura).
 * It belongs to what the player does to others: never to standing, walking, riding or flying, to a pose, a dodge, a fall or a blow taken, to
 * a moment with a partner, nor to the Haki itself coming on. Pure.
 */
public final class SparkRules {
    /** Whole families of clips that are no move: Haki coming on, dodges, two people together, a warlord's own, grief. */
    private static final Pattern KINDS = Pattern.compile(
        "(armament|acoc|will|observation|kiss|carry|cradle|warlord|visual|rage|haki_knockdown|haki_pain|thragg_victim|gear5_dodge)_.*");
    /** A weapon in hand but not used (a blade drawn has its own burst: ConquerorAura.drew). */
    private static final Pattern IN_HAND = Pattern.compile(
        "(gun|rifle)_(draw|idle|reload|run|spin|walk)|sword_(quick_draw|(draw|idle|guard|sheathe)(_(yoru|naginata|mace|napoleon|saber))?|iai_drawn(_saber)?)|light_sword_(draw|guard)");
    /** A body changing, hopping, landing or worn out. */
    private static final Pattern BODY = Pattern.compile(
        "gear5_(bounce|jump|land|gigante_laugh|goof_dizzy|dawn_pop)|nika_(turn|wake|fallen|bolt_land)|conqueror_(gear5_charge|tap_stare)");
    /** On the way somewhere, one clip giving way to the next as they go: Ito's strings after the leap, the Phoenix's wings. */
    private static final Pattern TRAVEL = Pattern.compile("ito_sky_(?!leap$).*|phoenix_semi_.*");
    /** What goes on while nothing is done, and the way back from a move. */
    private static final Pattern AT_REST = Pattern.compile(".*_(idle|walk|run|stance|float|fly|ride|stride|ready|end|off)");

    private SparkRules() {
    }

    /** Whether {@code clip} is a move, so that lightning may spark off the body with it. */
    public static boolean strikes(String clip) {
        return clip != null && !clip.isEmpty() && !clip.startsWith("__") && !KINDS.matcher(clip).matches() && !IN_HAND.matcher(clip).matches()
            && !BODY.matcher(clip).matches() && !TRAVEL.matcher(clip).matches() && !AT_REST.matcher(clip).matches();
    }
}
