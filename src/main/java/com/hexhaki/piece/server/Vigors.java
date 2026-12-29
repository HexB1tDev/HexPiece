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

import com.hexhaki.piece.family.Vigor;
import com.hexhaki.piece.npc.PathPace;
import com.hexhaki.piece.npc.Wed;
import com.hexhaki.piece.progress.RecoveryRules;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The health of a player's husband or wife (family/Vigor): the length of their bar, and their wounds closing between fights as a player's do. */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Vigors {
    /** When each of them last gave or took a blow, and when anything last wounded them. */
    private static final Map<UUID, Long> FOUGHT = WorldMemory.times(new HashMap<>());
    private static final Map<UUID, Long> WOUNDED = WorldMemory.times(new HashMap<>());

    private Vigors() {
    }

    private static boolean wed(LivingEntity one) {
        return one instanceof Wed body && !body.wedTo().isEmpty();
    }

    /** {@code npc}'s bar as long as it is to be, married or not: the same share of it full as before. */
    public static void set(LivingEntity npc, boolean wed) {
        AttributeInstance bar = npc.m_21051_(Attributes.f_22276_);
        if (bar == null || !(npc instanceof Wed body)) {
            return;
        }
        double most = Vigor.most(body.born(), wed);
        double was = bar.m_22115_();
        if (Math.abs(was - most) > 1.0E-3) {
            float health = npc.m_21223_();
            bar.m_22100_(most);
            npc.m_21153_(Vigor.share(health, was, most));
        }
    }

    /** What {@code one} is worth to whoever strikes them down, and what others take them for: a whole bar, the married one's as they were born. */
    public static double worth(LivingEntity one) {
        return wed(one) ? Math.min(one.m_21233_(), ((Wed) one).born()) : one.m_21233_();
    }

    /** Once a second: what comes back of {@code npc}'s health. */
    public static void tick(LivingEntity npc, long now) {
        if (npc.m_21223_() >= npc.m_21233_() || !PathPace.beat(now, npc, RecoveryRules.EVERY) || !wed(npc) || !npc.m_6084_()) {
            return;
        }
        double mends = RecoveryRules.mends(npc.m_21223_(), npc.m_21233_(), 1.0, since(FOUGHT, npc, now), since(WOUNDED, npc, now));
        if (mends > 0.0) {
            npc.m_5634_((float) mends);
        }
    }

    private static long since(Map<UUID, Long> of, LivingEntity npc, long now) {
        Long at = of.get(npc.m_20148_());
        return at == null || at > now ? Long.MAX_VALUE : now - at;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void attacked(LivingAttackEvent event) {
        LivingEntity target = event.getEntity();
        if (target.m_9236_().f_46443_) {
            return;
        }
        if (wed(target)) {
            FOUGHT.put(target.m_20148_(), target.m_9236_().m_46467_());
        }
        if (event.getSource().m_7639_() instanceof LivingEntity by && by != target && wed(by)) {
            FOUGHT.put(by.m_20148_(), target.m_9236_().m_46467_());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void wounded(LivingHurtEvent event) {
        if (event.getAmount() > 0.0F && !event.getEntity().m_9236_().f_46443_ && wed(event.getEntity())) {
            WOUNDED.put(event.getEntity().m_20148_(), event.getEntity().m_9236_().m_46467_());
        }
    }
}
