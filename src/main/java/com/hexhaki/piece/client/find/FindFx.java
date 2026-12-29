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
package com.hexhaki.piece.client.find;

import com.hexhaki.piece.client.ClientMemory;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.haki.GustFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.find.CuffArt;
import com.hexhaki.piece.find.DialArt;
import com.hexhaki.piece.find.FindRules;
import com.hexhaki.piece.network.S2CFind;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** What the sea's small finds do as it is seen: who wears the Seastone Cuffs and since when ({@link CuffLayer} draws them), and the Impact Dial's work (find/DialArt). */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class FindFx {
    private static final int MOST = 12;
    private static final double SEEN = 96.0;

    private record Shown(S2CFind what, long at) {
    }

    /** By body: when the cuffs shut, and when they fall. */
    private static final Map<Integer, long[]> BOUND = ClientMemory.of(new HashMap<>());
    private static final List<Shown> SHOWN = ClientMemory.of(new ArrayList<>());
    private static final GustFx.Writer SINK = new GustFx.Writer();

    private FindFx() {
    }

    public static void told(S2CFind m) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return;
        }
        long now = level.m_46467_();
        if (m.kind() == S2CFind.BOUND) {
            int left = Math.max(0, Math.min(FindRules.BOUND, (int) m.amount()));
            BOUND.put(m.id(), new long[] {now + left - FindRules.BOUND, now + left});
            Entity body = level.m_6815_(m.id());
            if (left < FindRules.BOUND || body == null) {
                return; // they were on before it came into sight
            }
            m = new S2CFind(S2CFind.BOUND, m.id(), body.m_20185_(), body.m_20186_() + body.m_20206_() * 0.42, body.m_20189_(), 0.0F, 0.0F, 0.0F, m.amount(), m.id() * 31);
        }
        if (SHOWN.size() >= MOST) {
            SHOWN.remove(0);
        }
        SHOWN.add(new Shown(m, now));
    }

    /** How the cuffs on {@code body} are at {@code partial} of this tick: {ticks on, ticks left}, or null without them. */
    public static double[] cuffs(Entity body, float partial) {
        long[] on = BOUND.isEmpty() ? null : BOUND.get(body.m_19879_());
        if (on == null || body.m_9236_() == null) {
            return null;
        }
        double now = body.m_9236_().m_46467_() + (double) partial;
        return now - on[1] >= CuffArt.FALLS ? null : new double[] {now - on[0], on[1] - now};
    }

    private static double lasts(int kind) {
        return kind == S2CFind.BLAST ? DialArt.LASTS : kind == S2CFind.SWALLOW ? DialArt.SWALLOWS : DialArt.SNAPS;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (event.phase != TickEvent.Phase.END || level == null || BOUND.isEmpty() && SHOWN.isEmpty()) {
            return;
        }
        long now = level.m_46467_();
        BOUND.values().removeIf(on -> now - on[1] > CuffArt.FALLS || on[0] > now + 1L);
        SHOWN.removeIf(s -> now - s.at >= lasts(s.what.kind()) || now < s.at);
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || SHOWN.isEmpty() || level == null) {
            return;
        }
        RenderType type = RenderType.m_269166_();
        MultiBufferSource.BufferSource buffers = Minecraft.m_91087_().m_91269_().m_110104_();
        SINK.buffer = buffers.m_6299_(type);
        SINK.matrix = event.getPoseStack().m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        Vec3 cam = event.getCamera().m_90583_();
        double now = level.m_46467_() + (double) event.getPartialTick();
        try {
            for (Shown s : SHOWN) {
                S2CFind m = s.what;
                double x = m.x() - cam.f_82479_;
                double y = m.y() - cam.f_82480_;
                double z = m.z() - cam.f_82481_;
                if (x * x + y * y + z * z > SEEN * SEEN) {
                    continue;
                }
                double power = m.amount() / FindRules.MOST;
                switch (m.kind()) {
                    case S2CFind.SWALLOW -> DialArt.swallow(SINK, x, y, z, m.ax(), m.ay(), m.az(), power, now - s.at, now % 24000.0, m.seed());
                    case S2CFind.BLAST -> DialArt.blast(SINK, x, y, z, m.ax(), m.ay(), m.az(), power, now - s.at, now % 24000.0, m.seed());
                    default -> DialArt.snap(SINK, x, y, z, now - s.at, m.seed());
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "FindFx.stage");
        } finally {
            buffers.m_109912_(type);
            SINK.buffer = null;
        }
    }
}
