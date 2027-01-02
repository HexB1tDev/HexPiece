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
package com.hexhaki.piece.style;

import com.hexhaki.piece.haki.WillClips;
import java.util.regex.Pattern;

/**
 * Where a clip the server plays on a player is seen, and what holds it there. Pure. Two layers take such clips: the fruits' own, over
 * everything, whose clips move the first-person hand ({@link #fruit}), and the Haki layer beneath it, which takes every other. A clip that
 * goes round never ends by itself: each has a {@link Keeper}, the state of the server's that must still be on for it to stay
 * (server/PoseGuard), so that no pose can outlive its move.
 */
public final class ClipLayers {
    private static final String[] FRUIT_CLIPS = {"pika_", "uo_", "gura_", "magu_", "hie_", "ito_", "mochi_", "mera_", "yami_", "suna_", "scrap_", "jiki_", "horo_",
        "noro_", "beri_", "supa_", "phoenix_", "bane_", "bomu_", "shari_", "lucci_", "ushi_", "kuku_", "fist_", "find_"};
    /** The clips that go round while a player merely stands, walks or flies: no move, and what the body goes back to under any other clip. */
    private static final Pattern AT_EASE = Pattern.compile(
        ".*(idle|walk|run|sprint|stance|float|fly|hover|hang|ready|fast|quick|speed|climb|drop|swinging|jump|lips|lips_her|ride|dizzy)$");

    /** What a clip that goes round is played by, and is over with. */
    public enum Keeper {
        /** The Conqueror's Haki held (G). */
        WILL,
        /** A clash of two wills. */
        CLASH,
        /** The Haki leap wound up, or a weight carried in its pose. */
        LEAP,
        /** The Conqueror's Haki held on one body from afar. */
        REACH,
        /** Haki Projection gathered. */
        PROJECTION,
        /** Knocked down. */
        DOWN,
        /** A kiss. */
        KISS,
        /** The rubber fruit's moves in its base form. */
        RUBBER,
        /** The Nika fruit's stance, run and jump. */
        GEAR,
        /** The Nika fruit's moves. */
        GEAR_MOVE,
        /** Ridden thunderclouds. */
        CLOUD,
        /** Asked for afresh every tick by the client that draws it (a stance, a flight, a blade's or a gun's hold, a body carried): it ends by itself. */
        ASKED,
        /** Another creature's body, not a player's. */
        OTHERS,
        /** Played by nothing any more. */
        NOTHING
    }

    private ClipLayers() {
    }

    /**
     * Whether {@code name} plays on the fruits' own layer, above their stance and standing it down while it plays. In the first person the
     * game's own hand is drawn with it, moved by {@link HandMoves}. The wills' clips of the Conqueror's Haki ({@link WillClips}) play there too.
     */
    public static boolean fruit(String name) {
        if (name == null) {
            return false;
        }
        for (String fruit : FRUIT_CLIPS) {
            if (name.startsWith(fruit)) {
                return true;
            }
        }
        return WillClips.own(name);
    }

    /** Whether {@code clip} is what a body stands, walks or flies in, not a move. */
    public static boolean atEase(String clip) {
        return AT_EASE.matcher(clip).matches();
    }

    /**
     * Whether {@code beneath}, on the Haki layer, is let go of as a clip of the fruits' layer begins: a body does one thing at a time, and
     * what the new move took the place of would show again once it is over. A stance stays, to be gone back to.
     */
    public static boolean replaced(String beneath) {
        return beneath != null && !atEase(beneath);
    }

    /** What keeps {@code clip}, one that goes round, playing; null for one nobody has said it of (PoseGuardTests looks for those). */
    public static Keeper keeper(String clip) {
        if (clip.equals(WillClips.CHARGE) || clip.startsWith("will_") && clip.endsWith("_charge")) {
            return Keeper.WILL;
        }
        if (clip.startsWith("conqueror_charge") || clip.equals("dominion_charge")
            || clip.equals("galaxy_charge_max") || clip.equals("galaxy_ready")) {
            return Keeper.NOTHING;
        }
        if (clip.startsWith("galaxy_")) {
            return Keeper.PROJECTION;
        }
        if (clip.startsWith("kiss_")) {
            return Keeper.KISS;
        }
        if (clip.startsWith("warlord_")) {
            return Keeper.OTHERS;
        }
        if (clip.startsWith("gomu_")) {
            return Keeper.RUBBER;
        }
        if (clip.equals("gear5_stance") || clip.equals("gear5_run") || clip.equals("gear5_jump")) {
            return Keeper.GEAR;
        }
        if (clip.startsWith("gear5_") || clip.startsWith("nika_") || clip.startsWith("bajrang_")) {
            return Keeper.GEAR_MOVE;
        }
        for (String asked : new String[] {"carry_", "cradle_", "gun_", "rifle_", "sword_", "style_", "pika_", "ito_sky_", "phoenix_semi_", "light_"}) {
            if (clip.startsWith(asked)) {
                return Keeper.ASKED;
            }
        }
        return switch (clip) {
            case "conqueror_clash", "conqueror_clash_armed" -> Keeper.CLASH;
            case "haki_leap_charge" -> Keeper.LEAP;
            case "haki_knockdown_twitch" -> Keeper.DOWN;
            case "wifi_haki" -> Keeper.REACH;
            case "soru_ride" -> Keeper.CLOUD;
            case "yami_quake_idle" -> Keeper.ASKED; // (client/yami/TremorIdle, every tick)
            default -> null;
        };
    }
}
