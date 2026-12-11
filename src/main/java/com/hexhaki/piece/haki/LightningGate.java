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
 * 3.6.0 (the owner: "Full COnqueror on releasing should not play all the lightning sounds at once, just one"), 5.1.5 (the owner: "don't
 * you dare do the same shit as you did with the Conqueror's Haki that is still bugged, mind you, that, like, there's multiple sounds
 * playing at once. Every time there's a thunder, there's one fucking sound ... So, if a sound is playing, none other will play until this
 * one finishes. So to avoid interruptions and like super low volumes"): ONE Haki sound at a time, whoever plays it (the server's release
 * and clash, the original's Armament zaps and Last Stand thunder, the expansion's storms, landings, crackles and Thunder Bagua).
 *
 * <p>Pure: client/haki/LightningSounds asks it for every sound about to start, with the rank of the one still playing (the sound engine
 * says whether it still plays: no lengths kept here). While one plays, every Haki sound of its rank or below is not played at all, never
 * laid over it; a greater one (the owner's Conqueror's over a thunder or a zap) takes its place: the one playing is stopped and the new
 * one plays, so the release's boom is never lost under a crackle and two never sound together. The clash's struggle (its loop) waits
 * for the clash's opening to finish before it starts (client/haki/ClashStormSound). 5.1.8: the clash's opening is the owner's own
 * recording ({@link #OPENING}, above all); its first collision and its struggle wait for it.
 */
public final class LightningGate {
    public static final int NONE = 0;
    /** The Haki zap: the original's {@code armament_ambient_zap} (piece/lightning/web/zap1..3). */
    public static final int ZAP = 1;
    /** The storm's thunder: the original's {@code last_stand_lightning} (piece/lightning/web/thunder). */
    public static final int THUNDER = 2;
    /** The clash's struggle, round and round while the wills clash (the owner's two clash recordings). */
    public static final int BED = 3;
    /** The owner's Conqueror's (the release, the full release, every path's explosion), the clash's opening, Thunder Bagua. */
    public static final int CONQUEROR = 4;
    /**
     * 5.1.8: the clash's opening, the owner's own recording the moment the wills collide: above all (what plays is stopped for it, and
     * nothing starts until it has finished: if the clash ends first, it is the last sound of it).
     */
    public static final int OPENING = 5;

    /** What becomes of a Haki sound about to start. */
    public enum Verdict {
        /** It plays (and is the one playing now). */
        PLAY,
        /** It is not played: one of its rank or greater still plays. */
        SKIP,
        /** The one playing (a lesser one) is stopped, and this one plays in its place. */
        REPLACE
    }

    private LightningGate() {
    }

    /** The rank of the sound event {@code namespace:path}, {@link #NONE} for any sound that is not a Haki sound. */
    public static int rank(String namespace, String path) {
        if (!"hexhaki".equals(namespace) || path == null) {
            return NONE;
        }
        return switch (path) {
            case "armament_ambient_zap" -> ZAP;
            case "last_stand_lightning" -> THUNDER;
            case "piece.conqueror.clash_wind" -> BED;
            case "piece.conqueror.clash_open" -> OPENING;
            case "conqueror_release", "conqueror_supreme_blast", "piece.conqueror.explosion", "piece.conqueror.explosion_good",
                 "piece.conqueror.explosion_evil", "piece.conqueror.clash_impact", "piece.mace.thunder_bagua" -> CONQUEROR;
            default -> NONE;
        };
    }

    /** What becomes of a sound of {@code rank} about to start while one of {@code playing} still plays ({@link #NONE}: none). */
    public static Verdict decide(int rank, int playing) {
        if (rank <= NONE || playing <= NONE) {
            return Verdict.PLAY;
        }
        return rank > playing ? Verdict.REPLACE : Verdict.SKIP;
    }
}
