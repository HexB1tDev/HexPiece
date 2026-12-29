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

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * What a move takes from a body for a moment and owes it back: its weight (held in ice, carried through a gate, a shot stopped in the air)
 * and its mind (a creature under a finisher). The game saves both with the body. A player who leaves in the middle of it, a creature whose
 * land is let go of, a world that closes: each would come back weightless, or never move again. So a body carries a mark for as long as
 * something is borrowed from it, a player gets it back as they leave, before they are saved, and any body that enters a world with the mark
 * gets back what it was owed. A body that had none to begin with is left as it was.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Borrowed {
    static final String WEIGHT = "hexhaki_owed_weight";
    static final String MIND = "hexhaki_owed_mind";

    private Borrowed() {
    }

    /** {@code body} hangs in the air until {@link #weightBack}. */
    public static void weight(Entity body) {
        if (!body.m_20068_()) {
            body.m_20242_(true);
            mark(body, WEIGHT, body.m_20068_());
        }
    }

    public static void weightBack(Entity body) {
        if (body.m_20068_() && owed(body, WEIGHT)) {
            body.m_20242_(false);
        }
    }

    /** {@code mob} does nothing of its own until {@link #mindBack}. */
    public static void mind(Mob mob) {
        if (!mob.m_21525_()) {
            mob.m_21557_(true);
            mark(mob, MIND, mob.m_21525_());
        }
    }

    public static void mindBack(Mob mob) {
        if (mob.m_21525_() && owed(mob, MIND)) {
            mob.m_21557_(false);
        }
    }

    /** A boss refuses (boss/BossGuard): nothing was {@code taken}, nothing is owed. */
    private static void mark(Entity body, String what, boolean taken) {
        if (taken) {
            body.getPersistentData().m_128379_(what, true);
        }
    }

    private static boolean owed(Entity body, String what) {
        CompoundTag tag = body.getPersistentData();
        boolean was = tag.m_128471_(what);
        tag.m_128473_(what);
        return was;
    }

    private static void all(Entity body) {
        weightBack(body);
        if (body instanceof Mob mob) {
            mindBack(mob);
        }
    }

    /** Whoever enters a world is held by nothing in it yet. A player is never weightless of their own: one saved so before falls again too. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void joins(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel)) {
            return;
        }
        Entity body = event.getEntity();
        all(body);
        if (body instanceof Player && body.m_20068_()) {
            body.m_20242_(false);
        }
    }

    /** Before the player is saved. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void leaves(PlayerEvent.PlayerLoggedOutEvent event) {
        all(event.getEntity());
    }
}
