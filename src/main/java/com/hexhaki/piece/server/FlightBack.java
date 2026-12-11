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
package com.hexhaki.piece.server;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;

/**
 * 5.3.3 (the owner: "After you ... disable the Thundercloud rider on B ... the player even in survival keeps flying ... instead of
 * stopping the flying, just dropping to the floor"): how a fruit's flight (Zeus ridden, the Phoenix, the Dragon, the Itsumade) is
 * given back. Until 5.3.2 each remembered whether the player could fly when it began and kept the flight on after it if so: a flight
 * begun in creative (or after another such flight) and ended in survival left the player flying, and the flying itself was never turned
 * off. Now only a flight of the player's own in survival (another mod's) is remembered; creative and spectator keep theirs by their game
 * mode; anyone else drops.
 */
final class FlightBack {
    private FlightBack() {
    }

    /** Whether the player's flight now is their own to give back after a fruit's: a survival player's (another mod's), never creative's
     * or spectator's (their game mode gives it back whatever it was). */
    static boolean own(ServerPlayer player) {
        return player.m_150110_().f_35936_ && !player.m_7500_() && !player.m_5833_();
    }

    /** The fruit's flight over: flight allowed only to creative, spectator or a flight of the player's own ({@code own}, {@link #own} at
     * the start), the flying itself off for everyone but creative and spectator, the old speed back, no fall counted. */
    static void giveBack(ServerPlayer player, boolean own, float oldSpeed) {
        Abilities abilities = player.m_150110_();
        boolean free = player.m_7500_() || player.m_5833_();
        abilities.f_35936_ = free || own;
        if (!free) {
            abilities.f_35935_ = false;
        }
        abilities.m_35943_(oldSpeed);
        player.m_6885_();
        player.f_19789_ = 0.0F;
    }
}
