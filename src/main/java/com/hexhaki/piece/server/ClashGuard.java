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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 6.2.6 (THE WILL OF BATTLE, stages 5 and 6): the narrow safeguards round a clash's aftermath ({@code clash/ClashHooks} calls them):
 * <ul>
 *   <li>a clash's residual damage is never lethal: while it is dealt, the last word on the hit (after the PvP damage layer and every
 *       other handler, {@link EventPriority#LOWEST}) leaves its body {@code ClashHooks.FLOOR} health;</li>
 *   <li>recovery protection: a clash's loser, for a few ticks, takes only {@code ClashHooks.PROTECTED_DAMAGE} of its own winner's damage
 *       (no one else's), and the winner's hard control is refused ({@code ClashHooks.control}). It is no general invulnerability: it ends
 *       the moment the protected body hurts anyone, and it never covers a third party's attacks.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ClashGuard {
    /** A protected body (entity id): from whom (entity id) and until which game tick. */
    record Shield(int from, long until) {
    }

    static final Map<Integer, Shield> SHIELDS = WorldMemory.of(new HashMap<>());
    /** The body a residual hit is being dealt to right now (the hit's handlers run inside the call), else -1. */
    private static int residualTo = -1;

    private ClashGuard() {
    }

    /** Runs {@code hit} (the residual damage into {@code to}), its outcome held to a non-lethal amount by {@link #hurt}. */
    public static void residual(LivingEntity to, Runnable hit) {
        int was = residualTo;
        residualTo = to.m_19879_();
        try {
            hit.run();
        } finally {
            residualTo = was;
        }
    }

    public static void protect(LivingEntity loser, LivingEntity winner, long until) {
        if (SHIELDS.size() > 128) {
            long now = loser.m_9236_().m_46467_();
            SHIELDS.values().removeIf(s -> s.until() < now);
        }
        SHIELDS.put(loser.m_19879_(), new Shield(winner.m_19879_(), until));
    }

    public static boolean shielded(LivingEntity body, LivingEntity attacker) {
        Shield s = SHIELDS.get(body.m_19879_());
        return s != null && s.from() == attacker.m_19879_() && body.m_9236_().m_46467_() <= s.until();
    }

    /** The last word on a hit: a residual one never lethal; a protected loser's winner's scaled; a protected body that strikes, unprotected. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void clashGuardHurt(LivingHurtEvent event) {
        LivingEntity body = event.getEntity();
        if (body == null || body.m_9236_().f_46443_) {
            return;
        }
        Entity by = event.getSource().m_7639_();
        if (by != null && !SHIELDS.isEmpty()) {
            SHIELDS.remove(by.m_19879_()); // striking ends one's own protection
            if (by instanceof LivingEntity attacker && shielded(body, attacker)) {
                event.setAmount(event.getAmount() * com.hexhaki.piece.clash.ClashHooks.PROTECTED_DAMAGE);
            }
        }
        if (residualTo == body.m_19879_()) {
            float room = Math.max(0.0F, body.m_21223_() - com.hexhaki.piece.clash.ClashHooks.FLOOR);
            event.setAmount(Math.min(event.getAmount(), room));
        }
    }

    @SubscribeEvent
    public static void clashGuardStopping(ServerStoppingEvent event) {
        SHIELDS.clear();
        residualTo = -1;
    }
}
