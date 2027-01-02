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
package com.hexhaki.piece.client.yami;

import com.hexhaki.piece.client.AbilityHud;
import com.hexhaki.piece.client.BodyLock;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.network.C2SPull;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CMire;
import com.hexhaki.piece.ui.MireView;
import com.hexhaki.piece.yami.Mire;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Those who sink into a Black Hole as every client sees them (server/YamiMire tells how deep each is): drawn that much lower, jerking up
 * as they pull at it. For oneself the eyes go down as well (mixin/client/CameraMireMixin), the black climbs the screen ({@link MireView}),
 * and the jump key pulls instead of jumping: every press is counted and told to the server.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class MireFx {
    /** Not told of for so long (ticks): out of it. */
    private static final int FORGOTTEN = 12;
    /** One's own eyes stay this far over the ground. */
    private static final double OVER = 0.3;
    /** One's own pulls are told this often. */
    private static final int TELLS = 2;

    private static final class Deep {
        double told;
        boolean under;
        double was;
        double shown;
        double jolt;
        long heard;
    }

    private static final Map<Integer, Deep> DEEP = new HashMap<>();
    private static long clock;
    /** Whether the presses are one's own pulls: those from before it had one are not. */
    private static boolean counts;
    private static int pulls;
    private static double pressed;

    private MireFx() {
    }

    /** network/S2CMire. */
    public static void told(S2CMire m) {
        for (int i = 0; i < m.bodies().length; i++) {
            int depth = m.depths()[i];
            Deep d = DEEP.get(m.bodies()[i]);
            if (d == null) {
                if (depth <= 0) {
                    continue;
                }
                d = new Deep();
                DEEP.put(m.bodies()[i], d);
            }
            double now = Math.min(1.0, depth / (double) S2CMire.FULL);
            if (now < d.told && depth > 0) {
                d.jolt = 1.0;
            }
            d.told = now;
            d.under = depth >= S2CMire.UNDER;
            d.heard = clock;
        }
    }

    private static Deep own() {
        LocalPlayer self = DEEP.isEmpty() ? null : Minecraft.m_91087_().f_91074_;
        Deep d = self == null ? null : DEEP.get(self.m_19879_());
        return d != null && d.told > 0.0 ? d : null;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (event.phase != TickEvent.Phase.END || DEEP.isEmpty() || minecraft.m_91104_()) {
            return;
        }
        if (minecraft.f_91073_ == null) {
            clear();
            return;
        }
        clock++;
        Deep own = own();
        KeyMapping jump = minecraft.f_91066_.f_92089_;
        pressed *= 0.6;
        while (jump.m_90859_()) {
            if (own != null && counts && !own.under && !BodyLock.locked()) {
                pulls++;
                pressed = 1.0;
                own.jolt = 1.0;
            }
        }
        counts = own != null;
        if (own == null) {
            pulls = 0;
        } else if (pulls > 0 && clock % TELLS == 0) {
            PieceNetwork.toServer(new C2SPull(Math.min(100, pulls)));
            pulls = 0;
        }
        DEEP.values().removeIf(d -> {
            if (clock - d.heard > FORGOTTEN) {
                d.told = 0.0;
                d.under = false;
            }
            d.was = d.shown;
            d.shown += (d.told - d.shown) * (d.told <= 0.0 ? 0.5 : 0.3);
            d.jolt *= 0.75;
            return d.told <= 0.0 && d.shown < 0.01;
        });
    }

    private static double shown(Deep d, float partial) {
        return d.under ? 1.0 : d.was + (d.shown - d.was) * partial;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void lower(RenderLivingEvent.Pre<?, ?> event) {
        Deep d = DEEP.isEmpty() ? null : DEEP.get(event.getEntity().m_19879_());
        if (d == null) {
            return;
        }
        float partial = event.getPartialTick();
        double depth = shown(d, partial);
        if (d.under || depth > 0.97) {
            event.setCanceled(true); // not there to be seen
            return;
        }
        LivingEntity body = event.getEntity();
        double time = clock + partial;
        double up = d.jolt * 0.06 * Math.sin(time * 1.9);
        event.getPoseStack().m_85837_(d.jolt * 0.05 * Math.sin(time * 2.6), up - Mire.down(depth, body.m_20206_()), d.jolt * 0.05 * Math.cos(time * 2.3));
    }

    /** How far down {@code entity}'s eyes are (mixin/client/CameraMireMixin). */
    public static double eyes(Entity entity, float partial) {
        Deep d = DEEP.isEmpty() ? null : DEEP.get(entity.m_19879_());
        if (d == null) {
            return 0.0;
        }
        double high = entity.m_20192_();
        return Math.max(0.0, Math.min(high - OVER, Mire.down(shown(d, partial), entity.m_20206_()) - d.jolt * 0.05 * Math.sin((clock + partial) * 1.9)));
    }

    /** No jumping out of it: the key pulls. */
    @SubscribeEvent
    public static void noJump(MovementInputUpdateEvent event) {
        if (event.getEntity() == Minecraft.m_91087_().f_91074_ && own() != null) {
            event.getInput().f_108572_ = false;
        }
    }

    static void clear() {
        DEEP.clear();
        counts = false;
        pulls = 0;
        pressed = 0.0;
    }

    private static void draw(GuiGraphics graphics, int width, int height, float partial) {
        Deep own = own();
        if (own == null) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        MireView.draw(new GuiCanvas(graphics, minecraft.f_91062_, null), width, height, own.under ? 1.0 : Math.min(0.999, shown(own, partial)),
            minecraft.f_91066_.m_92176_().m_90612_(), AbilityHud.name(minecraft.f_91066_.f_92089_), pressed, clock + partial);
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerMireOverlay(RegisterGuiOverlaysEvent event) {
            event.registerBelowAll("hexpiece_mire", (gui, graphics, partialTick, width, height) -> draw(graphics, width, height, partialTick));
        }
    }
}
