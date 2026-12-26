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
package com.hexhaki.piece.noro;

/**
 * The Noro Noro no Mi's own sound events ({@code hexhaki:piece.noro.*}): their clips in sounds/piece/noro (tools/fruit_sounds.py). Pure:
 * names only (PieceSounds registers them; the beam and the wave are loops the client plays while they pour).
 */
public final class NoroSounds {
    private NoroSounds() {
    }

    /** A burst of Noroma photons let go, a push on a mirror, a field shut. */
    public static final String PHOTON = "piece.noro.photon";
    /** The steady beam: a loop while RMB is held. */
    public static final String BEAM = "piece.noro.beam";
    /** Noroma Spread: a loop while Z is held. */
    public static final String SPREAD = "piece.noro.spread";
    /** Something caught by the photons, slowing down. */
    public static final String SLOW = "piece.noro.slow";
    /** A blow held back on a slowed body. */
    public static final String STORE = "piece.noro.store";
    /** The held blows landing all at once. */
    public static final String RELEASE = "piece.noro.release";
    /** The Noroma Mirror opening. */
    public static final String MIRROR = "piece.noro.mirror";
    /** Something thrown back off it. */
    public static final String STRIKE = "piece.noro.strike";
    /** Its glass breaking. */
    public static final String SHATTER = "piece.noro.shatter";
    /** The Slow Field opening. */
    public static final String FIELD = "piece.noro.field";
    /** The Slow Field called back. */
    public static final String FOLD = "piece.noro.fold";
    /** Time's Up: the fingers. */
    public static final String SNAP = "piece.noro.snap";

    /** Every event and its clips (assets/hexhaki/sounds/piece/noro/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {PHOTON, "photon1", "photon2"}, {BEAM, "beam"}, {SPREAD, "spread"}, {SLOW, "slow1", "slow2"}, {STORE, "store1", "store2", "store3"},
        {RELEASE, "release1", "release2"}, {MIRROR, "mirror"}, {STRIKE, "strike1", "strike2"}, {SHATTER, "shatter"}, {FIELD, "field"}, {FOLD, "fold"},
        {SNAP, "snap"},
    };
}
