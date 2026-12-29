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
package com.hexhaki.piece.client.fx;

import com.hexhaki.piece.client.ClipPace;
import com.hexhaki.piece.network.S2CBlow;
import com.hexhaki.piece.style.BlowFeel;
import com.hexhaki.piece.style.Hit;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;

/**
 * 6.0.6: a fighting style's blow felt, on every client near (S2CBlow, style/BlowFeel): the striker's clip held on contact
 * (client/ClipPace) and the struck body thrown back from the blow: any model, players, mobs and modded ones alike, tipped over from
 * its feet the way it was driven and pushed back a little, trembling while the blow's hit-stop holds it, then sprung back upright. A
 * tall body reels less; a body knocked off its feet is left to its rag doll (client/fx/Tumbles).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class BlowFx {
    /** A struck body: the way it was driven (level, unit), the blow's weight, when (game ticks) and how far it reels (1 at a person's size). */
    record Struck(double x, double z, Hit.Weight weight, double at, double reel) {
    }

    /** A striker this far from what it struck (blocks) threw a shot, not a blow: its clip is not held. */
    static final double HELD_WITHIN = 6.0;

    private static final Map<Integer, Struck> STRUCK = new HashMap<>();
    private static final Set<LivingEntity> TURNED = Collections.newSetFromMap(new IdentityHashMap<>());

    private BlowFx() {
    }

    public static void felt(S2CBlow message) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return;
        }
        Hit.Weight weight = Hit.Weight.values()[Math.max(0, Math.min(Hit.Weight.values().length - 1, message.weight()))];
        Entity target = level.m_6815_(message.target());
        Entity user = level.m_6815_(message.user());
        if (target instanceof LivingEntity living && !com.hexhaki.piece.boss.BossGuard.immovable(living)) { // a boss never reels
            double reel = Math.min(1.0, 2.0 / Math.max(0.5, living.m_20206_()));
            STRUCK.put(message.target(), new Struck(message.dx(), message.dz(), weight, level.m_46467_(), reel));
        }
        if (user instanceof AbstractClientPlayer player && target != null && user.m_20280_(target) < HELD_WITHIN * HELD_WITHIN) {
            try {
                ClipPace.hold(player, BlowFeel.pause(weight));
            } catch (RuntimeException failure) {
                com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a blow's clip could not be held", failure);
            }
        }
    }

    static double clock(float partial) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        return level == null ? 0.0 : level.m_46467_() + (double) partial;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void flinchBefore(RenderLivingEvent.Pre<?, ?> event) {
        if (STRUCK.isEmpty()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        Struck struck = STRUCK.get(entity.m_19879_());
        if (struck == null || TURNED.contains(entity) || Tumbles.tumbling(entity.m_19879_())) {
            return;
        }
        BlowFeel.Flinch flinch = BlowFeel.flinch(clock(event.getPartialTick()) - struck.at(), struck.weight());
        if (flinch.lean() == 0.0 && flinch.back() == 0.0 && flinch.shake() == 0.0) {
            return;
        }
        PoseStack stack = event.getPoseStack();
        stack.m_85836_();
        // pushed back the way it was driven, trembling side to side, then tipped over from its feet: its top goes the way it was driven
        double reel = struck.reel();
        stack.m_252880_((float) ((struck.x() * flinch.back() - struck.z() * flinch.shake()) * reel), 0.0F,
            (float) ((struck.z() * flinch.back() + struck.x() * flinch.shake()) * reel));
        stack.m_252781_(new Quaternionf().rotateAxis((float) Math.toRadians(flinch.lean() * reel), (float) struck.z(), 0.0F,
            (float) -struck.x()));
        TURNED.add(entity);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void flinchAfter(RenderLivingEvent.Post<?, ?> event) {
        if (TURNED.remove(event.getEntity())) {
            event.getPoseStack().m_85849_();
        }
    }

    @SubscribeEvent
    public static void flinchFrame(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            TURNED.clear();
        }
    }

    @SubscribeEvent
    public static void flinchTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || STRUCK.isEmpty()) {
            return;
        }
        double now = clock(0.0F);
        STRUCK.values().removeIf(s -> now - s.at() > BlowFeel.flinchLife(s.weight()) || now < s.at() - 40.0);
    }

    @SubscribeEvent
    public static void flinchLoggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        STRUCK.clear();
        TURNED.clear();
    }
}
