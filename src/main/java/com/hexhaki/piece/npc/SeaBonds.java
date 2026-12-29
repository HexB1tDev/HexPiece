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

/**
 * 4.1.9: how a pirate, a marine or a civilian stands with a player (pure, tested): its trust, -100 to 100, in five bands from enemy to
 * friend (HexGhoul's NpcBonds, made HexPiece's), where it starts (a fighter of the player's own side trusts them a little, a civilian
 * trusts a Marine more than a pirate), and what each kind of talk does to it.
 */
public final class SeaBonds {
    public static final int LEAST = -100;
    public static final int MOST = 100;
    /** At or under: an enemy (it will not talk); under 0: cold; from FRIENDLY: friendly; from FRIEND: a friend (it will sail with them). */
    public static final int ENEMY = -40;
    public static final int FRIENDLY = 20;
    public static final int FRIEND = 40;
    /** At or under: soured on the player (the cold greeting), past where any side starts. */
    public static final int SOURED = -15;
    /** 4.2.0: how much trust to be courted (a partner) and to be married; what each does to the trust. */
    public static final int ROMANCE = 55;
    public static final int MARRY = 75;
    public static final int PARTNERED = 5;
    public static final int MARRIED = 10;
    /** 4.2.0: where a child's love for its parent starts. */
    public static final int CHILD = 60;
    /** What each kind of talk does (the first time: its name, each topic; once a day: a chat, the news, a kind word), and an insult. */
    public static final int WHO = 3;
    public static final int CHAT = 4;
    public static final int TOPIC = 3;
    public static final int NEWS = 2;
    public static final int KIND = 4;
    public static final int INSULT = -25;
    /** What a day does to a townsperson's grudge, which mends no further than {@link #SOURED}: the rest is up to the player's words. */
    public static final int MENDS = 8;
    /** Where it starts: a fighter of the player's own side, a civilian with a Marine, with a pirate, with neither. */
    public static final int SAME_SIDE = 10;
    public static final int CIVILIAN_MARINE = 8;
    public static final int CIVILIAN_PIRATE = -8;

    /** The bands, enemy to friend (their names on the talk's trust rope). */
    public enum Band {
        ENEMY("Enemy"), COLD("Cold"), STRANGER("Stranger"), FRIENDLY("Friendly"), FRIEND("Friend");

        private final String label;

        Band(String label) {
            this.label = label;
        }

        public String label() {
            return this.label;
        }
    }

    private SeaBonds() {
    }

    public static Band band(int regard) {
        if (regard <= ENEMY) {
            return Band.ENEMY;
        }
        if (regard < 0) {
            return Band.COLD;
        }
        if (regard < FRIENDLY) {
            return Band.STRANGER;
        }
        return regard < FRIEND ? Band.FRIENDLY : Band.FRIEND;
    }

    /** A grudge ({@link #ENEMY} or worse) after {@code days} days without another cause for it; any other trust as it is. */
    public static int mended(int regard, long days) {
        return regard > ENEMY || days <= 0 ? regard : (int) Math.min(SOURED, regard + MENDS * Math.min(days, MOST));
    }

    public static int clamp(int regard) {
        return Math.max(LEAST, Math.min(MOST, regard));
    }

    /** Where its trust starts for a player under {@code player}'s flag. */
    public static int start(SeaTalk.Speaker speaker, com.hexhaki.piece.Faction player) {
        if (speaker == SeaTalk.Speaker.CHILD) {
            return CHILD; // 4.2.0: a child loves its parent from the first day
        }
        if (speaker == SeaTalk.Speaker.CIVILIAN) {
            return player == com.hexhaki.piece.Faction.MARINE ? CIVILIAN_MARINE : player == com.hexhaki.piece.Faction.PIRATE ? CIVILIAN_PIRATE : 0;
        }
        boolean same = speaker == SeaTalk.Speaker.PIRATE && player == com.hexhaki.piece.Faction.PIRATE
            || speaker == SeaTalk.Speaker.MARINE && player == com.hexhaki.piece.Faction.MARINE;
        return same ? SAME_SIDE : 0;
    }
}
