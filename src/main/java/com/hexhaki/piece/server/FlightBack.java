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
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * How a flight a move lends is given back (Zeus ridden, the Phoenix, the Dragon, a blow that hangs in the air): creative and spectator keep
 * theirs by their game mode, a survival player's own (another mod's) is remembered as it was, anyone else drops.
 * <p>
 * The game saves whether a player may fly with the player. A server that goes down while a move has lent it would leave them flying for
 * good, so a lent flight is marked in the player's saved data from its start to its end: whoever comes back with the mark has it taken away.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class FlightBack {
    /** The mark of a lent flight: by a move that asks here, or ({@link #WATCHED}) by one that keeps its own account. */
    private static final String LENT = "hexpiece.lent_flight";
    private static final int ASKED = 1;
    private static final int WATCHED = 2;
    /** How often the moves with their own account are looked at (ticks). */
    private static final int LOOKS = 20;
    /** The game's own flying speed. */
    private static final float PLAIN_SPEED = 0.05F;

    private FlightBack() {
    }

    /**
     * A move is about to lend {@code player} its flight: whether they have one of their own to give back after it, a survival player's
     * (another mod's). Never creative's or spectator's (their game mode gives it back whatever it was), nor one another move has lent.
     */
    static boolean own(ServerPlayer player) {
        boolean lent = player.getPersistentData().m_128451_(LENT) != 0;
        player.getPersistentData().m_128405_(LENT, ASKED);
        return player.m_150110_().f_35936_ && !lent && !free(player);
    }

    private static boolean free(ServerPlayer player) {
        return player.m_7500_() || player.m_5833_();
    }

    /** The fruit's flight over: flight allowed only to creative, spectator or a flight of the player's own ({@code own}, {@link #own} at
     * the start), the flying itself off for everyone but creative and spectator, the old speed back, no fall counted. */
    static void giveBack(ServerPlayer player, boolean own, float oldSpeed) {
        Abilities abilities = player.m_150110_();
        boolean free = free(player);
        abilities.f_35936_ = free || own;
        if (!free) {
            abilities.f_35935_ = false;
        }
        abilities.m_35943_(oldSpeed);
        player.getPersistentData().m_128473_(LENT);
        player.m_6885_();
        player.f_19789_ = 0.0F;
    }

    /** A blow's hold in the air over: flight allowed as in {@link #giveBack}, its speed and the fall left as they are. */
    static void drop(ServerPlayer player, boolean own) {
        Abilities abilities = player.m_150110_();
        abilities.f_35936_ = free(player) || own;
        if (!abilities.f_35936_) {
            abilities.f_35935_ = false;
        }
        player.getPersistentData().m_128473_(LENT);
        player.m_6885_();
    }

    /** The moves that lend a flight on their own account are marked while they last. */
    @SubscribeEvent
    public static void flightLent(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.f_19797_ % LOOKS != 0) {
            return;
        }
        int mark = player.getPersistentData().m_128451_(LENT);
        boolean lent = player.m_150110_().f_35936_ && !free(player) && (BajrangGun.active(player) || GomuMoves.busy(player));
        if (lent && mark == 0) {
            player.getPersistentData().m_128405_(LENT, WATCHED);
        } else if (!lent && mark == WATCHED) {
            player.getPersistentData().m_128473_(LENT);
        }
    }

    /** Back on the server with a flight that was only lent: it is taken away. */
    @SubscribeEvent
    public static void flightOver(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.getPersistentData().m_128451_(LENT) != 0) {
            giveBack(player, false, PLAIN_SPEED);
        }
    }
}
