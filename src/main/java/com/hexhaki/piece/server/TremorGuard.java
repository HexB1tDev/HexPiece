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

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Whoever is in one of the stolen tremor's scenes ({@link TremorTheft}, {@link TremorMoves}' full charge and World's End): nothing harms, pushes, hunts or
 * seats them, they touch nothing, and round the theft nothing is built or dug. The void and an operator's word still reach them.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class TremorGuard {
    /** Nothing is built or dug this near a theft (blocks). */
    private static final double NEAR = 5.0;
    /** By entity, until which game tick; and round whom the ground is left as it is. */
    private static final Map<Integer, Long> HELD = WorldMemory.of(new HashMap<>());
    private static final Map<Integer, LivingEntity> ROUND = WorldMemory.of(new HashMap<>());

    private TremorGuard() {
    }

    static void hold(LivingEntity body, int ticks, boolean round) {
        HELD.put(body.m_19879_(), body.m_9236_().m_46467_() + ticks);
        if (round) {
            ROUND.put(body.m_19879_(), body);
        }
    }

    static void free(LivingEntity body) {
        HELD.remove(body.m_19879_());
        ROUND.remove(body.m_19879_());
    }

    /** Whether {@code body} is in a scene now. */
    public static boolean on(Entity body) {
        if (HELD.isEmpty() || body == null) {
            return false;
        }
        Long until = HELD.get(body.m_19879_());
        if (until == null) {
            return false;
        }
        if (body.m_9236_().m_46467_() >= until) {
            HELD.remove(body.m_19879_());
            ROUND.remove(body.m_19879_());
            return false;
        }
        return true;
    }

    /** {@code player} kept where they are for a tick: nothing carries them but the deck they stand on. */
    static void still(ServerPlayer player) {
        player.m_20256_(Vec3.f_82478_);
        player.f_19789_ = 0.0F;
        player.m_20260_(false);
        player.m_6858_(false);
        if (player.m_6060_()) {
            player.m_20095_();
        }
        if (player.m_20159_()) {
            player.m_8127_();
        }
        if (player.f_36096_ != player.f_36095_) {
            player.m_6915_();
        }
    }

    private static boolean beside(net.minecraft.world.level.LevelAccessor level, BlockPos pos) {
        for (LivingEntity body : ROUND.values()) {
            if (body.m_9236_() == level && body.m_20182_().m_82557_(new Vec3(pos.m_123341_() + 0.5, pos.m_123342_() + 0.5, pos.m_123343_() + 0.5)) < NEAR * NEAR) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------------ nothing reaches them

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void sceneAttacked(LivingAttackEvent event) {
        if (!HELD.isEmpty() && !event.getSource().m_269533_(DamageTypeTags.f_268738_) && on(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void scenePushed(LivingKnockBackEvent event) {
        if (on(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void sceneHunted(LivingChangeTargetEvent event) {
        if (on(event.getNewTarget())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void sceneMounted(EntityMountEvent event) {
        if (event.isMounting() && (on(event.getEntityMounting()) || on(event.getEntityBeingMounted()))) {
            event.setCanceled(true);
        }
    }

    // ------------------------------------------------------------------------------------------------------ and they touch nothing

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void scenePlaced(BlockEvent.EntityPlaceEvent event) {
        if (!ROUND.isEmpty() && beside(event.getLevel(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void sceneDug(BlockEvent.BreakEvent event) {
        if (on(event.getPlayer()) || !ROUND.isEmpty() && beside(event.getLevel(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void sceneTouches(PlayerInteractEvent.RightClickBlock event) {
        if (on(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void sceneUses(PlayerInteractEvent.RightClickItem event) {
        if (on(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void sceneMeets(PlayerInteractEvent.EntityInteract event) {
        if (on(event.getEntity()) || on(event.getTarget())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void sceneStrikes(AttackEntityEvent event) {
        if (on(event.getEntity()) || on(event.getTarget())) {
            event.setCanceled(true);
        }
    }

    /** Nothing is thrown out of the pack: it is back in it at once, and what has no room in it falls. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void sceneTossed(ItemTossEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || event.isCanceled() || !on(player)) {
            return;
        }
        ItemStack stack = event.getEntity().m_32055_().m_41777_();
        player.m_150109_().m_36054_(stack);
        if (stack.m_41619_()) {
            event.setCanceled(true);
        } else {
            event.getEntity().m_32045_(stack);
        }
        player.f_36095_.m_38946_();
    }
}
