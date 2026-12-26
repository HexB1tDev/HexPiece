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

import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.HullRay;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/**
 * Who hears a player's own people (their partner, their children, whoever sails with them): only whom they see. Nothing between them, neither
 * blocks nor a ship's planks. A partner who has something to say and knows the player is about without seeing them (the same ship, the next
 * room) calls their name first ({@link #calls}): that is said to the player alone, and the rest once they stand in sight of each other.
 */
public final class Voice {
    /** This near (blocks) they need no sight of each other: carried, dancing, side by side in bed. */
    static final double CLOSE = 3.0;
    /** How far across a ship they still know the player is aboard, and the least time between two calls (ticks). */
    static final double ABOARD = 40.0;
    static final int CALL_AGAIN = 2400;

    private Voice() {
    }

    /** Whether {@code body} is one of {@code player}'s own. */
    static boolean own(ServerPlayer player, LivingEntity body) {
        return FamilyServer.stage(player, body) > 0 || Kin.of(player, body);
    }

    /** Whether {@code body} and {@code player} see each other (or are in each other's arms). */
    static boolean sees(LivingEntity body, ServerPlayer player) {
        if (body.m_9236_() != player.m_9236_()) {
            return false;
        }
        return body.m_20280_(player) <= CLOSE * CLOSE
            || body.m_142582_(player) && !HullRay.blocks(body.m_9236_(), body.m_146892_(), player.m_146892_());
    }

    /** Whether they are aboard the same ship, no further than across her. */
    static boolean shipmates(LivingEntity body, ServerPlayer player) {
        FleetShip ship = Decks.aboard(player);
        return ship != null && ship == Decks.aboard(body) && body.m_20280_(player) <= ABOARD * ABOARD;
    }

    /** {@code partner} calls {@code player} by name: in the player's own chat, nobody else's. */
    static void calls(Mob partner, ServerPlayer player) {
        String name = player.m_36316_().getName();
        String[] ways = {name + "?", name + "!", name + "...?"};
        Say.raw(player, Say.speech(FamilyServer.name(partner), Say.Look.LOVE.colour, ways[partner.m_217043_().m_188503_(ways.length)]));
    }
}
