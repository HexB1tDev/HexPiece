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
package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.ShipMotion;
import com.hexhaki.piece.fleet.StormRules;
import com.hexhaki.piece.fleet.Whirlpool;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The view aboard a ship at sea rolled by the weather and by whirlpools (fleet/StormRules.roll and pitch): a slow swell in rain, a
 * heavier one in a thunderstorm, more with her way on; in a whirlpool a quicker, harder roll the deeper she is. Each eases in and out,
 * never a jump. The ship's own frame, where everyone aboard walks, never moves for it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class SeaSway {
    /** The weather aboard (0 fair, 0.5 rain, 1 thunder), how deep in a whirlpool, her share of her full way: each eased. */
    static double storm;
    static double whirl;
    static double way;
    static long ticks;

    private SeaSway() {
    }

    @SubscribeEvent
    public static void swell(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        ClientLevel level = minecraft.f_91073_;
        if (player == null || level == null) {
            storm = 0.0;
            whirl = 0.0;
            way = 0.0;
            return;
        }
        ticks++;
        FleetShip ship = player.m_20202_() instanceof FleetShip riding ? riding : player.m_5833_() ? null : Decks.aboard(player);
        double wantStorm = ship == null ? 0.0 : level.m_46470_() ? 1.0 : level.m_46471_() ? 0.5 : 0.0;
        double wantWhirl = 0.0;
        double wantWay = 0.0;
        if (ship != null) {
            double r = com.hexhaki.piece.fleet.WhirlRules.RADIUS + 2.0;
            AABB box = new AABB(ship.frame.x - r, ship.frame.y - 24.0, ship.frame.z - r, ship.frame.x + r, ship.frame.y + 24.0, ship.frame.z + r);
            for (Whirlpool w : level.m_6443_(Whirlpool.class, box, Entity::m_6084_)) {
                wantWhirl = Math.max(wantWhirl, w.depth(ship.frame.x, ship.frame.z) * w.strength());
            }
            double moved = Math.hypot(ship.frame.x - ship.before.x, ship.frame.z - ship.before.z);
            wantWay = Math.min(1.0, moved / ShipMotion.SAIL_SPEED[ShipMotion.SAIL_SPEED.length - 1]);
        }
        storm += Math.max(-0.004, Math.min(0.004, wantStorm - storm));
        whirl += Math.max(-0.02, Math.min(0.02, wantWhirl - whirl));
        way += (wantWay - way) * 0.05;
    }

    @SubscribeEvent
    public static void rock(ViewportEvent.ComputeCameraAngles event) {
        if (storm < 1.0E-3 && whirl < 1.0E-3) {
            return;
        }
        double t = ticks + event.getPartialTick();
        event.setRoll(event.getRoll() + (float) StormRules.roll(t, storm, way, whirl));
        event.setPitch(event.getPitch() + (float) StormRules.pitch(t, storm, way, whirl));
    }
}
