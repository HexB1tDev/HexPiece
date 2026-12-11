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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.6.7 (the owner: "npcs that were on that ship should not be able to dialog with the player in any way and not be able to swim (drown
 * if they fall in the water)"): the crew of one of the sea's own ships (server/SeaShipsServer.CREW) when she goes down is wrecked: it
 * never talks, trades, is robbed or takes a gift again (no line of theirs is said: server/Bubbles), and in the sea it cannot swim: it
 * sinks, and the sea takes it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Wreck {
    public static final String TAG = "HexPieceWrecked";
    /** How fast a wrecked body goes down (blocks a tick) and what the sea takes of it each second under. */
    static final double SINK = 0.09;
    static final float DROWN = 3.0F;

    private Wreck() {
    }

    /** The sea's own {@code ship} went down: every one of her crew still about her is wrecked. */
    public static void sunk(FleetShip ship) {
        if (!ship.natural || !(ship.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        String id = ship.m_20148_().toString();
        for (Mob m : level.m_6443_(Mob.class, ship.box(ship.frame, 16.0), e -> id.equals(e.getPersistentData().m_128461_(SeaShipsServer.CREW)))) {
            m.getPersistentData().m_128379_(TAG, true);
        }
    }

    /** Whether {@code body} is one of a sunk ship's crew. */
    public static boolean wrecked(Entity body) {
        return body != null && body.getPersistentData().m_128471_(TAG);
    }

    /** No word with a wrecked body, of any kind. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void interact(PlayerInteractEvent.EntityInteract event) {
        if (wrecked(event.getTarget())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void interactAt(PlayerInteractEvent.EntityInteractSpecific event) {
        if (wrecked(event.getTarget())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
        }
    }

    /** In the sea a wrecked body cannot swim: it goes down, and the sea takes it. */
    @SubscribeEvent
    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity body = event.getEntity();
        if (!(body instanceof Mob) || body.m_9236_().f_46443_ || !body.m_6084_() || !wrecked(body) || !body.m_20069_()) {
            return;
        }
        Vec3 v = body.m_20184_();
        body.m_20256_(new Vec3(v.f_82479_ * 0.6, Math.min(v.f_82480_, 0.0) - SINK, v.f_82481_ * 0.6));
        if (body.f_19797_ % 20 == 0 && com.hexhaki.piece.FruitSea.under(body)) {
            body.m_6469_(body.m_269291_().m_287172_(), DROWN);
        }
    }
}
