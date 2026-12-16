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
package com.hexhaki.piece.clash;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * 6.2.6 (THE WILL OF BATTLE, stages 5 and 6): the one place the clash system reaches the PvP damage layer and the shared crowd-control
 * resistance (stages 3 and 4), so the clashes never keep a pipeline of their own. Every call the clashes make into damage, hard control
 * or an offensive Conqueror's infusion comes through here:
 * <ul>
 *   <li>{@link #residual}: a clash's residual damage, dealt as an ordinary hit by the winner (so the PvP damage layer scales it as any
 *       other hit), never lethal (the clash guard keeps {@link #FLOOR} health after every layer has had its say);</li>
 *   <li>{@link #control}: the length of hard control a clash imposes (a knockdown, a Conqueror's clash loser's stun), after the shared
 *       resistance; nothing at all on a body its own clash protects;</li>
 *   <li>{@link #conquerorInfused}: whether an attack carries a legitimate offensive Conqueror's infusion (the visual lightning alone never
 *       counts);</li>
 *   <li>{@link #protect}, {@link #shielded}: the brief recovery protection of a clash's loser against its winner's follow-ups.</li>
 * </ul>
 * {@link #control} takes the shared crowd-control ladder (server/CrowdControl), {@link #conquerorInfused} the PvP damage layer's Haki tier
 * (server/PvpDamage); the ladder asks {@link #shielded} before any player's hard control lands on a loser its own clash protects.
 */
public final class ClashHooks {
    /** The least health a clash's residual damage ever leaves (a clash alone never kills). */
    public static final float FLOOR = 1.0F;
    /** What a protected loser takes of its winner's damage while protected. */
    public static final float PROTECTED_DAMAGE = 0.4F;

    private ClashHooks() {
    }

    /** {@code by}'s attack carries {@code amount} residual damage into {@code to} through a clash it won: dealt once, never lethal. */
    public static void residual(LivingEntity by, LivingEntity to, float amount) {
        if (amount <= 0.0F || to == null || !to.m_6084_()) {
            return;
        }
        float room = to.m_21223_() - FLOOR;
        if (room <= 0.0F) {
            return;
        }
        DamageSource source = by instanceof ServerPlayer player ? player.m_269291_().m_269075_(player) : by.m_269291_().m_269333_(by);
        to.f_19802_ = 0;
        com.hexhaki.piece.server.ClashGuard.residual(to, () -> to.m_6469_(source, Math.min(amount, room)));
    }

    /** The ticks of hard control a clash by {@code by} puts on {@code to} ({@code ticks} asked), after the shared resistance. */
    public static int control(LivingEntity by, LivingEntity to, int ticks) {
        if (ticks <= 0 || to == null || com.hexhaki.piece.boss.BossGuard.immovable(to) || shielded(to, by)) {
            return 0; // a boss is never held; a protected loser is never chained by its winner
        }
        return com.hexhaki.piece.server.CrowdControl.hard(to, by, ticks); // the shared ladder (PvP only; anything else keeps its length)
    }

    /**
     * Whether {@code body}'s attack now carries a legitimate offensive Conqueror's infusion: a player whose highest Haki is the PvP damage
     * layer's Conqueror tier (Ryou on with the Conqueror's mastery behind it: server/PvpDamage.conquerorInfused). The visual lightning
     * alone never counts.
     */
    public static boolean conquerorInfused(LivingEntity body) {
        return body instanceof ServerPlayer player && com.hexhaki.piece.server.PvpDamage.conquerorInfused(player);
    }

    /** {@code loser} is protected from {@code winner}'s follow-ups for {@code ticks} (its damage scaled, its hard control refused). */
    public static void protect(LivingEntity loser, LivingEntity winner, int ticks) {
        if (loser != null && winner != null && loser.m_9236_() instanceof ServerLevel level) {
            com.hexhaki.piece.server.ClashGuard.protect(loser, winner, level.m_46467_() + ticks);
        }
    }

    /** Whether {@code body} is protected from {@code attacker} now (a protected loser against its own clash's winner only). */
    public static boolean shielded(LivingEntity body, LivingEntity attacker) {
        return body != null && attacker != null && com.hexhaki.piece.server.ClashGuard.shielded(body, attacker);
    }
}
