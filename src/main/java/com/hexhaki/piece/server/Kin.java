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

import com.hexhaki.piece.npc.Child;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A player's family is out of harm's way: their partner, their children and everyone who lives aboard their ship ({@link #of}).
 * <ul>
 *   <li>Nothing a player does takes hold of them: every fruit, style and blade passes them by where it chooses whom it strikes (the one
 *       rule nearly all of them ask, {@code FruitUtil.foe}, asks here first: patch/PiecePatch.kin), and so does the Conqueror's Haki
 *       (ConquerorRelease.felled: its release, its lightning, its gust), a clash's wind, a knock-down, ice and a gun's ball.</li>
 *   <li>Whatever strikes without asking (the original's own gear moves among them) does not hurt them, and what comes with the blow is
 *       taken back: no push, no stun, no harmful effect ({@link #SHIELDED}).</li>
 *   <li>Beside their player, what a power leaves behind does not hurt them either: fire, lava, a blast, lightning, a fall
 *       ({@link #SAFE}), nor anything else that has no one behind it.</li>
 * </ul>
 * On their way home (server/Homefront) nothing harms them at all. What nothing survives (the void, a command) still does what it does.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Kin {
    /** How near their player they are safe from what has no one behind it (blocks). */
    static final double SAFE = 96.0;
    /** How long after a blow that did not land what comes with it is still taken back (ticks). */
    static final long WITH_IT = 2;

    /** A blow of their player's that did not land: when, and how the body was moving. */
    record Shield(long at, Vec3 motion) {
    }

    /** By the bodies' ids. */
    private static final Map<Integer, Shield> SHIELDED = WorldMemory.of(new HashMap<>());

    private Kin() {
    }

    /** Whether {@code body} is family of the player of id {@code player}: their partner, their child, or one who lives aboard their ship. */
    public static boolean of(UUID player, Entity body) {
        if (player == null || !(body instanceof Mob mob) || !ShipFamily.kind(mob)) {
            return false;
        }
        String id = player.toString();
        return mob instanceof Child child && id.equals(child.parent()) || id.equals(ShipFamily.homeOf(mob)) || id.equals(FamilyServer.partnerOf(mob));
    }

    /** Whether {@code body} is {@code player}'s family (false for anyone but a player). The original's FruitUtil.foe asks this first. */
    public static boolean of(Entity player, Entity body) {
        return player instanceof ServerPlayer && of(player.m_20148_(), body);
    }

    /**
     * Whether {@code shooter} and {@code body} belong together, one of a player's family and that player, another of it, or one who fights for
     * them: a ball of theirs passes them by.
     */
    static boolean ours(Entity shooter, Entity body) {
        if (!(shooter instanceof Mob mob) || !ShipFamily.kind(mob) || !(shooter.m_9236_() instanceof ServerLevel level)) {
            return false;
        }
        for (ServerPlayer player : level.m_6907_()) {
            if (of(player.m_20148_(), shooter) && (body == player || of(player.m_20148_(), body)
                || body instanceof com.hexhaki.piece.npc.SeaFighter fighter && fighter.leader().equals(player.m_20148_().toString()))) {
                return true;
            }
        }
        return false;
    }

    /** Whether a blow of their player's has just been kept from {@code body}: what comes with it does not land either. */
    public static boolean shielded(LivingEntity body) {
        if (SHIELDED.isEmpty()) {
            return false;
        }
        Shield shield = SHIELDED.get(body.m_19879_());
        return shield != null && body.m_9236_().m_46467_() - shield.at <= WITH_IT;
    }

    /** The player behind {@code blow}: the one who struck, or who made what struck. */
    static ServerPlayer behind(DamageSource blow) {
        ServerPlayer player = CrewServer.player(blow.m_7639_());
        return player != null ? player : CrewServer.player(blow.m_7640_());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void attacked(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof Mob body) || !(body.m_9236_() instanceof ServerLevel level) || !ShipFamily.kind(body)
            || event.getSource().m_269533_(DamageTypeTags.f_268738_)) {
            return;
        }
        if (Homefront.away(body)) {
            event.setCanceled(true); // on its way home nothing harms it
            return;
        }
        DamageSource blow = event.getSource();
        ServerPlayer player = behind(blow);
        if (player != null) {
            if (of(player, body)) {
                event.setCanceled(true);
                // several blows in one moment: the way it moved before the first of them
                Shield before = SHIELDED.get(body.m_19879_());
                long now = level.m_46467_();
                SHIELDED.put(body.m_19879_(), new Shield(now, before != null && now - before.at <= WITH_IT ? before.motion : body.m_20184_()));
            }
        } else if (blow.m_7639_() == null && beside(level, body)) {
            event.setCanceled(true);
        }
    }

    /** Whether the player whose family {@code body} is stands near it. */
    static boolean beside(ServerLevel level, Mob body) {
        for (ServerPlayer player : level.m_6907_()) {
            if (player.m_20280_(body) <= SAFE * SAFE && of(player, body)) {
                return true;
            }
        }
        return false;
    }

    /** The push of a blow that did not land taken back before the body moves by it. */
    @SubscribeEvent
    public static void moved(LivingEvent.LivingTickEvent event) {
        if (SHIELDED.isEmpty() || !(event.getEntity() instanceof Mob body) || body.m_9236_().f_46443_) {
            return;
        }
        Shield shield = SHIELDED.get(body.m_19879_());
        if (shield == null) {
            return;
        }
        body.m_20256_(shield.motion);
        body.f_19789_ = 0.0F;
        if (body.m_9236_().m_46467_() - shield.at >= WITH_IT) {
            SHIELDED.remove(body.m_19879_());
        }
    }

    /** Nor does the harmful effect that comes with it take hold. */
    @SubscribeEvent
    public static void affected(MobEffectEvent.Applicable event) {
        if (!SHIELDED.isEmpty() && !event.getEntity().m_9236_().f_46443_ && shielded(event.getEntity())
            && event.getEffectInstance().m_19544_().m_19483_() == MobEffectCategory.HARMFUL) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        SHIELDED.clear();
    }
}
