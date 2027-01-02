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
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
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
 * <p>
 * While their player is not on the server ({@link #alone}) nobody and nothing gets at them, whoever it comes from: no blow, no push, no pull of
 * a rod or a lead, no hold, no harmful effect, no boat they are taken off in. A move may no more move or hold them than a boss
 * (boss/BossGuard.immovable asks here). Nor do they strike anybody meanwhile: whoever cannot be fought does not fight.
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

    /** Whether {@code body} is {@code player}'s family (false for anyone but a player). */
    public static boolean of(Entity player, Entity body) {
        return player instanceof ServerPlayer && of(player.m_20148_(), body);
    }

    /**
     * Whether what {@code player} does passes {@code body} by: their own family, and anybody's whose player is away; a crewmate, and whoever
     * they may not hurt ({@link #truce}). The original's FruitUtil.foe asks this first.
     */
    public static boolean spares(Entity player, Entity body) {
        return of(player, body) || alone(body) || truce(player, body);
    }

    /**
     * Whether two players cannot hurt each other: crewmates, one team without friendly fire, or any two where the server has fights between
     * players off. A move whose blow would not land does not take hold of them either: no grab, no stun, no ice, no pull.
     */
    public static boolean truce(Entity player, Entity body) {
        return player instanceof ServerPlayer one && body instanceof ServerPlayer other && one != other
            && (!one.m_7099_(other) || CrewServer.mates(one, other));
    }

    /**
     * Whether {@code body} is one of a player's who is not on the server now: their partner, their child, one who lives aboard their ship or
     * sails in their crew. Never so on a client, which follows its server.
     */
    public static boolean alone(Entity body) {
        if (!(body instanceof Mob mob) || !ShipFamily.kind(mob) || !(body.m_9236_() instanceof ServerLevel level)) {
            return false;
        }
        UUID player = FamilyRoll.owner(mob);
        if (player == null && mob instanceof com.hexhaki.piece.npc.SeaFighter fighter) {
            player = FamilyRoll.id(fighter.leader());
        }
        return player != null && level.m_7654_().m_6846_().m_11259_(player) == null;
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

    /** Whether a blow has just been kept from {@code body}, or their player is away: what comes with it does not land either. */
    public static boolean shielded(LivingEntity body) {
        Shield shield = SHIELDED.isEmpty() ? null : SHIELDED.get(body.m_19879_());
        return shield != null && body.m_9236_().m_46467_() - shield.at <= WITH_IT || alone(body);
    }

    /** What comes with a blow that did not land is taken back; of several in one moment, to the way it moved before the first of them. */
    private static void shield(ServerLevel level, Mob body) {
        Shield before = SHIELDED.get(body.m_19879_());
        long now = level.m_46467_();
        SHIELDED.put(body.m_19879_(), new Shield(now, before != null && now - before.at <= WITH_IT ? before.motion : body.m_20184_()));
    }

    /** The player behind {@code blow}: the one who struck, or who made what struck. */
    static ServerPlayer behind(DamageSource blow) {
        ServerPlayer player = CrewServer.player(blow.m_7639_());
        return player != null ? player : CrewServer.player(blow.m_7640_());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void attacked(LivingAttackEvent event) {
        if (event.getSource().m_269533_(DamageTypeTags.f_268738_)) {
            return;
        }
        Entity striker = event.getSource().m_7639_();
        if (striker != null && striker != event.getEntity() && alone(striker)) {
            event.setCanceled(true); // whoever cannot be struck does not strike
            return;
        }
        if (!(event.getEntity() instanceof Mob body) || !(body.m_9236_() instanceof ServerLevel level) || !ShipFamily.kind(body)) {
            return;
        }
        if (alone(body)) {
            event.setCanceled(true);
            shield(level, body);
            if (striker instanceof Mob foe && foe.m_5448_() == body) {
                foe.m_6710_(null); // it leaves them be
            }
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
                shield(level, body);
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

    /** The push of a blow that did not land taken back before the body moves by it; whoever is alone stays where they are, whatever pulls. */
    @SubscribeEvent
    public static void moved(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob body) || body.m_9236_().f_46443_ || !ShipFamily.kind(body)) {
            return;
        }
        Shield shield = SHIELDED.isEmpty() ? null : SHIELDED.get(body.m_19879_());
        if (shield != null) {
            body.m_20256_(shield.motion);
            body.f_19789_ = 0.0F;
            if (body.m_9236_().m_46467_() - shield.at >= WITH_IT) {
                SHIELDED.remove(body.m_19879_());
            }
        }
        Vec3 way = body.m_20184_();
        boolean thrown = KinMotion.thrown(way.f_82479_, way.f_82480_, way.f_82481_);
        boolean led = body.m_21523_();
        boolean taken = foreign(body.m_20202_());
        if ((thrown || led || taken) && alone(body)) {
            if (thrown) {
                body.m_20256_(new Vec3(0.0, Math.min(0.0, way.f_82480_), 0.0));
                body.f_19789_ = 0.0F;
            }
            if (led) {
                body.m_21455_(true, true);
            }
            if (taken) {
                body.m_8127_();
            }
        }
    }

    /** Whether {@code seat} is something to be taken off in: a boat, a cart, a horse, anything but the mod's own ships and seats. */
    private static boolean foreign(Entity seat) {
        return seat != null && !seat.getClass().getName().startsWith("com.hexhaki.");
    }

    /** A rod's hook, an arrow, a ball: whatever flies goes past whoever is alone. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void flies(ProjectileImpactEvent event) {
        if (event.getRayTraceResult() instanceof EntityHitResult hit && alone(hit.m_82443_())) {
            event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void mounted(EntityMountEvent event) {
        if (event.isMounting() && foreign(event.getEntityBeingMounted()) && alone(event.getEntityMounting())) {
            event.setCanceled(true);
        }
    }

    /** Nothing goes after whoever is alone, and they go after nobody. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hunted(LivingChangeTargetEvent event) {
        if (event.getNewTarget() != null && (alone(event.getNewTarget()) || alone(event.getEntity()))) {
            event.setCanceled(true);
        }
    }

    /** A power that takes a life without a blow does not take theirs. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void falls(LivingDeathEvent event) {
        if (!event.getSource().m_269533_(DamageTypeTags.f_268738_) && alone(event.getEntity())) {
            event.setCanceled(true);
            event.getEntity().m_21153_(Math.max(1.0F, event.getEntity().m_21233_() * 0.5F));
        }
    }

    /** Nor does the harmful effect that comes with it take hold. */
    @SubscribeEvent
    public static void affected(MobEffectEvent.Applicable event) {
        if (!event.getEntity().m_9236_().f_46443_ && event.getEffectInstance().m_19544_().m_19483_() == MobEffectCategory.HARMFUL
            && shielded(event.getEntity())) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        SHIELDED.clear();
    }
}
