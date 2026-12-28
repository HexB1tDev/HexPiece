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
package com.hexhaki.piece.client.npc;

import com.hexhaki.piece.network.S2CBubble;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.7.2: what each NPC near is saying out loud (network/S2CBubble), drawn over its head by its renderer (SeaFighterRenderer,
 * CivilianRenderer, ChildRenderer: {@link #draw}) as a speech bubble (BubbleDraw), for as long as the server gave it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class Bubbles {
    record Said(String text, long start, int ticks) {
    }

    private static final Map<Integer, Said> SAID = new HashMap<>();
    private static long clock;

    private Bubbles() {
    }

    public static void accept(S2CBubble message) {
        SAID.put(message.entity(), new Said(message.text(), clock, message.ticks()));
    }

    /** Whether {@code entity} is saying something now. */
    public static boolean saying(Entity entity) {
        Said s = SAID.get(entity.m_19879_());
        return s != null && clock - s.start() < s.ticks();
    }

    /** {@code entity}'s bubble, if it is saying something (its renderer calls this with the pose at its feet). */
    static void draw(Entity entity, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        Said s = SAID.get(entity.m_19879_());
        if (s == null || com.hexhaki.piece.client.cosy.CarryFx.carried(entity)) { // (in somebody's arms: drawn over their head there)
            return;
        }
        if (Minecraft.m_91087_().f_91080_ instanceof SeaTalkScreen talk && talk.npc == entity.m_19879_()) {
            return; // what they say to the player is in the conversation's own box
        }
        float age = clock - s.start() + partial;
        if (age > s.ticks()) {
            return;
        }
        // (over a crown, and not across it)
        boolean crowned = entity instanceof com.hexhaki.piece.npc.Bathes one && com.hexhaki.piece.jewel.Wear.at(one.jewels(), com.hexhaki.piece.jewel.Wear.HEAD) != null;
        pose.m_85836_();
        pose.m_85837_(0.0, crowned ? 0.42 : 0.0, 0.0);
        BubbleDraw.draw(entity, s.text(), age, s.ticks(), partial, pose, buffers, light);
        pose.m_85849_();
    }

    /** The same, its point at {@code at} in the world, {@code size} times as big (one drawn elsewhere than by its renderer; {@code pose}: the camera's). */
    public static void over(Entity entity, net.minecraft.world.phys.Vec3 at, float size, float partial, net.minecraft.world.phys.Vec3 camera, PoseStack pose,
                            MultiBufferSource buffers, int light) {
        Said s = SAID.get(entity.m_19879_());
        float age = s == null ? 0.0F : clock - s.start() + partial;
        if (s == null || age > s.ticks()) {
            return;
        }
        pose.m_85836_();
        pose.m_85837_(at.f_82479_ - camera.f_82479_, at.f_82480_ - camera.f_82480_, at.f_82481_ - camera.f_82481_);
        BubbleDraw.draw(at.f_82479_, at.f_82481_, 0.0F, size, s.text(), age, s.ticks(), pose, buffers, light);
        pose.m_85849_();
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (Minecraft.m_91087_().m_91104_()) {
            return; // paused
        }
        clock++;
        if (!SAID.isEmpty() && clock % 100 == 0) {
            SAID.values().removeIf(s -> clock - s.start() > s.ticks() + 20);
        }
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        SAID.clear();
    }
}
