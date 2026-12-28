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
package com.hexhaki.piece.npc;

import com.hexhaki.piece.haki.ConquerorClashRules;
import com.hexhaki.piece.haki.ConquerorWill;
import com.hexhaki.piece.npc.WarlordRules.Who;

/**
 * The warlords' Conqueror's Haki, pure (server/WarlordHaki follows it). A player who charges a Conqueror's release near one of them is
 * answered with a charge of his own; let go together, the two collide (server/ConquerorClash). In the second part of his fight he
 * gathers his own as well: met by a player's charge it is a clash, left alone it breaks over everyone near.
 *
 * <p>His side of a clash (haki/ConquerorClashRules) is a player's of {@link #mastery} (of 1000), tapping {@link #rate} times a tick:
 * steady, harder when the bar comes against him, easier when he is ahead. Beaten, his will is broken: he goes down on a knee for
 * {@link #BROKEN} ticks and every blow counts {@link #OPEN} times.
 */
public final class WarlordWill {
    /** A player charging this near (blocks) is answered; his charge is let go once the one he answers is this far. */
    public static final double REACH = 24.0;
    public static final double LETS_GO = 40.0;
    /** His taps a tick, how much the bar's place moves them, within LEAST..MOST. */
    public static final double TAPS = 0.30;
    public static final double PRESS = 0.06;
    public static final double LEAST = 0.26;
    public static final double MOST = 0.36;
    /** How long his will stays broken, counted from the bubble's burst, and what a blow then counts. */
    public static final int BROKEN = 110;
    public static final double OPEN = 1.5;
    /** How long he waits on the one he beat (ticks from the burst): their flight, their fall and a breath, so that no one is cut down where they lie. */
    public static final int PROUD = ConquerorClashRules.PLOUGH_MOST + ConquerorClashRules.PVP_STUN + 20;
    /** The ticks between two clashes with him, and after a charge that came to nothing. */
    public static final int REST = 500;
    public static final int REST_SHORT = 80;
    /** Kept waiting this long (ticks) by a charge that is never let go, he lets his own go. */
    public static final int PATIENCE = 160;
    /** The charge he gathers of his own accord: how long it takes, how often it comes, and how near his foe must be. */
    public static final int GATHERS = 90;
    public static final int GATHERS_EVERY = 900;
    public static final double GATHERS_NEAR = 16.0;
    /** What his release does to those it reaches (of his plain cut's damage) and how far it goes (blocks, before his size). */
    public static final double POWER = 0.9;
    public static final double BURST = 11.0;

    private WarlordWill() {
    }

    /** His will: his colours and his lines in a clash. */
    public static ConquerorWill will(Who who) {
        return ConquerorWill.valueOf(who.name());
    }

    /** His Conqueror's mastery (of 1000). */
    public static int mastery(Who who) {
        return switch (who) {
            case SOJIN -> 250;
            case SERAPHINE -> 400;
            case HALVARD -> 500;
            case RASHOMARU -> 620;
            case VALERIA -> 700;
            case HALE -> 420;
            case STEELE, BLACKMAW -> 480;
        };
    }

    /** The name on the clash's bar and on his picture. */
    public static String name(Who who) {
        return who.name().charAt(0) + who.name().substring(1).toLowerCase(java.util.Locale.ROOT);
    }

    /** What he shouts as he answers a charge. */
    public static String[] answers(Who who) {
        return switch (who) {
            case SOJIN -> new String[] {"So. A will, not only a blade.", "Show me what burns in you."};
            case SERAPHINE -> new String[] {"You would weigh your will against mine?", "Very well. Under this sky, then."};
            case HALVARD -> new String[] {"HA! You bring a storm to MY hall?", "Louder! Let the north hear you!"};
            case RASHOMARU -> new String[] {"Oh? The little one growls!", "Push! Push until something breaks!"};
            case VALERIA -> new String[] {"How bold. Do look at me while you try.", "Careful, darling. The night looks back."};
            case STEELE -> new String[] {"Then we settle it here.", "Your will against the law's. Come."};
            case HALE -> new String[] {"Oh, you have one too. Let me see it.", "Try to blow harder than I do."};
            case BLACKMAW -> new String[] {"Now THAT is a proper greeting!", "Come on then! Push!"};
        };
    }

    /** His will broken in a clash. */
    public static String broken(Who who) {
        return switch (who) {
            case SOJIN -> "...Well struck.";
            case SERAPHINE -> "Impossible... my stars...";
            case HALVARD -> "HA... by the north... what a will!";
            case RASHOMARU -> "Grrh... who ARE you?!";
            case VALERIA -> "You... dare...";
            case STEELE -> "Impossible. I do not... bend.";
            case HALE -> "The wind... stopped?";
            case BLACKMAW -> "Grh... what ARE you made of?!";
        };
    }

    /** His tap rate a tick with the bar at {@code his} (1: at his foe's side, he is winning; -1: at his own, he is losing). */
    public static double rate(double his) {
        return Math.max(LEAST, Math.min(MOST, TAPS - PRESS * his));
    }

    /** {@code carry} (his taps not yet whole, 0..1) plus a tick at {@code rate}: the whole taps this tick and the new carry. */
    public static int taps(double[] carry, double rate) {
        carry[0] += Math.max(0.0, Math.min(1.0, rate));
        int whole = (int) Math.floor(carry[0]);
        carry[0] -= whole;
        return whole;
    }

    /** His charge a tick (of 100): a player's of his mastery (server/ConquerorAura.speed). */
    public static double chargeRate(Who who) {
        double t = Math.max(0.0, Math.min(1.0, mastery(who) / 1000.0));
        return 0.625 * (1.0 + 2.2 * Math.pow(t, 0.85));
    }

    /** His charge (0..100) {@code ticks} after he began. */
    public static int charge(Who who, long ticks) {
        return (int) Math.max(0, Math.min(100, Math.floor(ticks * chargeRate(who))));
    }

    /** How often his charge's lightning goes out (ticks), as a player's. */
    public static int visualGap(int charge) {
        return charge >= 95 ? 36 : 24;
    }

    /** What his body does for the clash's clip {@code name} (server/ConquerorClash): one of npc/Warlord's states, or 0. */
    public static int state(String name) {
        return switch (name) {
            case "conqueror_clash" -> Warlord.CLASHING;
            case "conqueror_will_friendly", "conqueror_will_dark" -> Warlord.PROUD;
            case "conqueror_clash_overwhelmed" -> Warlord.BROKEN;
            default -> 0;
        };
    }

    /** Whether he answers a punch with his own: his hands are free, or his weapon has a place to go and he is not twice a player's size. */
    public static boolean fists(Who who) {
        return who.blade == null || !WarlordShow.carried(who.blade);
    }

    /** Whether {@code state} is one of his fist against another's (npc/Warlord). */
    public static boolean fist(int state) {
        return state <= Warlord.FISTED && state >= Warlord.SWINGING;
    }

    /** The clip of one of the states of his Haki (tools/warlord_anims.py), or null; a polearm is held in its own way. */
    public static String clip(Who who, int state) {
        String name = switch (state) {
            case Warlord.CHARGING -> "warlord_charge";
            case Warlord.CLASHING -> "warlord_clash";
            case Warlord.PROUD -> "warlord_proud";
            case Warlord.BROKEN -> "warlord_broken";
            case Warlord.FISTED -> "warlord_fist";
            case Warlord.PRESSING -> "warlord_press";
            case Warlord.RUSHING -> "warlord_rush";
            case Warlord.SWINGING -> "warlord_swing";
            default -> null;
        };
        if (fist(state)) {
            return who.size > 1.3 ? name + "_tall" : name; // (a commander punches down at a player's fist)
        }
        return name != null && who.blade != null && who.blade.category() == com.hexhaki.piece.sword.Katana.Category.NAGINATA ? name + "_naginata" : name;
    }
}
