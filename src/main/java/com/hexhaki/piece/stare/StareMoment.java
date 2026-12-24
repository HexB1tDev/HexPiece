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
package com.hexhaki.piece.stare;

/**
 * How a staring contest stands, for whoever draws it (pure): the player's own from the game itself ({@link StareGame#moment}), everybody
 * else's as the server last said it, its ages running on by themselves.
 */
public final class StareMoment {
    public StareGame.Phase phase = StareGame.Phase.READY;
    /** Ticks into the phase. */
    public int since;
    /** The partner's trick, how far it is (ticks), and how the player answered: 1 right, -1 wrong or not at all, 0 not yet. */
    public StareTrick theirs = StareTrick.NONE;
    public int theirsAge;
    public int answer;
    /** The player's own last one, and how far it is. */
    public StareTrick mine = StareTrick.NONE;
    public int mineAge;
    /** Ticks since they began to waver (negative: they do not). */
    public int waver = -1;
    /** Who blinked last in the round just done, or lost the match: the player (true) or the partner. */
    public boolean blinked;
    public StareGame.Prize prize = StareGame.Prize.KISS;
    /** The two nerves, 1 to 0. */
    public double nerve = 1.0;
    public double theirNerve = 1.0;

    /** Another tick of it, until the next word of it. */
    public void tick() {
        this.since++;
        if (this.theirs != StareTrick.NONE && ++this.theirsAge >= StareGame.TRICK) {
            this.theirs = StareTrick.NONE;
        }
        if (this.mine != StareTrick.NONE && ++this.mineAge >= StareGame.MINE) {
            this.mine = StareTrick.NONE;
        }
        if (this.waver >= 0 && ++this.waver >= StareGame.WAVER) {
            this.waver = -1;
        }
    }
}
