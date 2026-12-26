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

import com.hexhaki.data.HakiData;
import com.hexhaki.piece.Guard;
import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.ProgressRules;
import com.hexhaki.piece.progress.RecoveryRules;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A player's health coming back between fights (progress/RecoveryRules), and kept from one visit to the world to the next: the health Vitality adds
 * is not on a player yet as the game reads their save, so it would cut them down to the first twenty points each time. What they had is
 * written down with their progress every second and given back once their bar is whole again ({@link #back}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Recovery {
    private static final String KEPT = "Health";
    /** When each player last gave or took a blow, and when anything last wounded them. */
    private static final Map<UUID, Long> FOUGHT = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> WOUNDED = WorldMemory.of(new HashMap<>());

    private Recovery() {
    }

    /** Back in the world, the bar at its full length: the health they left with. */
    static void back(ServerPlayer player) {
        float saved = player.m_21223_();
        float health = (float) RecoveryRules.returns(ProgressServer.tag(player).m_128457_(KEPT), saved, player.m_21233_());
        if (health > saved) {
            player.m_21153_(health);
        }
    }

    private static void keeps(ServerPlayer player) {
        if (player.m_6084_()) {
            ProgressServer.tag(player).m_128350_(KEPT, player.m_21223_());
        }
    }

    /** Whether {@code player} gave or took a blow in the last {@code ticks}. */
    public static boolean fought(ServerPlayer player, int ticks) {
        return since(FOUGHT, player) < ticks;
    }

    private static long since(Map<UUID, Long> of, ServerPlayer player) {
        Long at = of.get(player.m_20148_());
        long now = player.m_9236_().m_46467_();
        return at == null || at > now ? Long.MAX_VALUE : now - at;
    }

    @SubscribeEvent
    public static void recoveryTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.f_19797_ % RecoveryRules.EVERY != 11) {
            return;
        }
        try {
            if (player.m_6084_() && !player.m_7500_() && !player.m_5833_() && player.m_21223_() < player.m_21233_()
                && player.m_36324_().m_38702_() >= RecoveryRules.FED && player.m_9236_().m_46469_().m_46207_(GameRules.f_46139_)
                && !NikaAwakening.on(player) && HakiData.longValue(player, "lastStandUntil") <= 0L) {
                double mends = RecoveryRules.mends(player.m_21223_(), player.m_21233_(),
                    ProgressRules.toughness(ProgressServer.points(player, Attribute.VITALITY)), since(FOUGHT, player), since(WOUNDED, player));
                if (mends > 0.0) {
                    player.m_5634_((float) mends);
                }
            }
            keeps(player);
        } catch (RuntimeException failure) {
            Guard.failed(failure, "Recovery.recoveryTick");
        }
    }

    /** A blow aimed at somebody, whether it lands, is blocked or is dodged: both of them are in a fight (hunting an animal for its meat is none). */
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void attacked(LivingAttackEvent event) {
        LivingEntity target = event.getEntity();
        if (target.m_9236_().f_46443_ || !(event.getSource().m_7639_() instanceof LivingEntity by) || by == target) {
            return;
        }
        long now = target.m_9236_().m_46467_();
        if (target instanceof ServerPlayer player) {
            FOUGHT.put(player.m_20148_(), now);
        }
        if (by instanceof ServerPlayer player && !(target instanceof Animal)) {
            FOUGHT.put(player.m_20148_(), now);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void wounded(LivingHurtEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getAmount() > 0.0F) {
            WOUNDED.put(player.m_20148_(), player.m_9236_().m_46467_());
        }
    }

    @SubscribeEvent
    public static void left(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            keeps(player);
        }
    }

    @SubscribeEvent
    public static void respawned(PlayerEvent.PlayerRespawnEvent event) {
        FOUGHT.remove(event.getEntity().m_20148_());
        WOUNDED.remove(event.getEntity().m_20148_());
    }
}
