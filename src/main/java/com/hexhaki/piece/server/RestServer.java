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

import com.hexhaki.piece.fleet.DeckState;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.mixin.PlayerAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.SleepingTimeCheckEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Beds are lain in by day (family/Rest), a ship's and any other: Minecraft's own lying down, allowed while the sun is up, its count towards
 * the morning held at nothing meanwhile, so the day is never skipped by it. Night falling on someone at rest finds them asleep.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class RestServer {
    private RestServer() {
    }

    /** Whether it is too light to sleep in {@code level}. */
    public static boolean day(ServerLevel level) {
        return level.m_46461_() && !level.m_46470_();
    }

    @SubscribeEvent
    public static void may(SleepingTimeCheckEvent event) {
        Player player = event.getEntity();
        if (player.m_9236_() instanceof ServerLevel level && day(level)) {
            event.setResult(Event.Result.ALLOW);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        if (!player.m_5803_()) {
            return;
        }
        DeckState st = Decks.state(player);
        com.hexhaki.piece.fleet.FleetShip ship = st.bedShip < 0 || CosyServer.abed(player) ? null : Decks.ship(level, st.bedShip);
        if (ship != null && !com.hexhaki.piece.fleet.FleetServer.moored(ship)) {
            player.m_6145_(false, true);
            ShipBeds.tell(player, "The ship is under way: nobody sleeps till she lies at anchor again");
            return;
        }
        if (day(level) || CosyServer.awake(player)) {
            ((PlayerAccessor) (Object) player).hexpiece$setSleepCounter(0);
            st.rests = true;
        } else if (st.rests) {
            st.rests = false;
            level.m_8878_(); // from here on they sleep, and count among the sleepers
        }
    }

    /** {@code player} gets up from the bed they rest in (a step or a jump). */
    public static void rise(ServerPlayer player) {
        if (!CosyServer.abed(player) && player.m_5803_() && player.m_9236_() instanceof ServerLevel level && day(level)) {
            player.m_6145_(false, true);
        }
    }
}
