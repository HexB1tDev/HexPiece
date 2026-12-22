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

import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.StormRules;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CBossShake;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Thunderstorms at sea (fleet/StormRules), on the server: while it thunders, a ship a player is actively sailing (server/Activity.sailing)
 * draws lightning, Minecraft's own bolt (its flash, its thunder) made harmless to the world (no fire, no one struck by it): most come
 * down on the sea round her and throw those aboard about; some strike her deck, wringing her hull (FleetShip.damage, which spares a ship
 * whose owner is away from the game) and throwing everyone aboard hard.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class SeaStorms {
    /** Minecraft's lightning bolt. */
    static final ResourceLocation BOLT = new ResourceLocation("minecraft", "lightning_bolt");
    /** The last roll for each ship (her UUID: game time): one a ship, however many are aboard. */
    private static final Map<UUID, Long> ROLLED = WorldMemory.of(new HashMap<>());

    private SeaStorms() {
    }

    @SubscribeEvent
    public static void thunder(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
            || !(player.m_9236_() instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_ || player.m_5833_()) {
            return;
        }
        long now = level.m_46467_();
        if ((now + player.m_19879_()) % StormRules.EVERY != 0 || !level.m_46470_() || !Activity.sailing(player)) {
            return;
        }
        FleetShip ship = Activity.ship(player);
        if (ship == null || ship.sinking()) {
            return;
        }
        Long last = ROLLED.get(ship.m_20148_());
        if (last != null && now - last < StormRules.EVERY) {
            return;
        }
        ROLLED.put(ship.m_20148_(), now);
        RandomSource random = level.m_213780_();
        if (random.m_188500_() >= StormRules.BOLT) {
            return;
        }
        if (random.m_188500_() < StormRules.HIT) {
            // on her deck
            double a = random.m_188500_() * Math.PI * 2.0;
            double d = random.m_188500_() * ship.radius() * 0.35;
            bolt(level, ship.frame.x + Math.cos(a) * d, ship.frame.y + 1.5, ship.frame.z + Math.sin(a) * d);
            ship.damage((float) (ship.maxHealth * StormRules.HIT_HULL), null, true);
            shake(level, ship, StormRules.HIT_SHAKE);
            return;
        }
        double[] at = StormRules.near(random.m_188500_(), random.m_188500_());
        double x = ship.frame.x + at[0];
        double z = ship.frame.z + at[1];
        double surface = SeaShipsServer.surface(level, x, z);
        bolt(level, x, Double.isNaN(surface) ? ship.frame.y : surface, z);
        shake(level, ship, StormRules.nearShake(Math.hypot(at[0], at[1])));
    }

    /** Minecraft's own lightning bolt at (x, y, z), its flash and thunder only. */
    static void bolt(ServerLevel level, double x, double y, double z) {
        EntityType<?> type = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(BOLT);
        Entity made = type == null ? null : type.m_20615_(level);
        if (made instanceof LightningBolt bolt) {
            bolt.m_20874_(true);
            bolt.m_6034_(x, y, z);
            level.m_7967_(bolt);
        }
    }

    /** Everyone aboard {@code ship} thrown about by {@code degrees}. */
    static void shake(ServerLevel level, FleetShip ship, float degrees) {
        if (degrees <= 0.05F) {
            return;
        }
        for (ServerPlayer p : level.m_6907_()) {
            if (Activity.ship(p) == ship) {
                PieceNetwork.sendTo(p, new S2CBossShake(degrees, StormRules.HIT_SHAKE_TICKS));
            }
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (ROLLED.size() > 256) {
            ROLLED.clear();
        }
    }
}
