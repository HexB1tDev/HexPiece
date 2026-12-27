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
package com.hexhaki.piece.client.haki;

import com.hexhaki.piece.client.ClientMemory;
import com.hexhaki.piece.client.fx.GroundTone;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.fx.Tumbles;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.haki.CrashArt;
import com.hexhaki.piece.matter.Matter;
import com.hexhaki.piece.network.S2CUoFx;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Bodies thrown into walls on the clients (server/Crashes sends them): the cloud and the rubble (haki/CrashArt), and how the body comes down. */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class CrashFx {
    private static final double FAR = 96.0;
    private static final int MOST = 12;
    /** Where the wall's colours are taken, round where it was struck (blocks along it, up). */
    private static final int[][] ROUND = {{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private record Crash(Vec3 at, double nx, double nz, double foot, double size, Matter dust, int[] wall, int seed, long born) {
    }

    private static final List<Crash> CRASHES = ClientMemory.of(new ArrayList<>());
    private static final GustFx.Writer SINK = new GustFx.Writer();
    private static long clock;

    private CrashFx() {
    }

    public static void accept(S2CUoFx m) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        double l = Math.hypot(m.ax(), m.az());
        if (level == null || l < 1.0E-4) {
            return;
        }
        double nx = m.ax() / l;
        double nz = m.az() / l;
        Tumbles.slammed(m.user(), nx, nz);
        if (m.size() <= 0.0F) {
            return;
        }
        if (CRASHES.size() >= MOST) {
            CRASHES.remove(0);
        }
        int[] wall = new int[ROUND.length];
        int n = 0;
        BlockPos lit = BlockPos.m_274561_(m.x() + nx * 0.6, m.y() - 1.0, m.z() + nz * 0.6); // (the light over it: before the wall)
        for (int[] o : ROUND) {
            int c = GroundTone.of(level, BlockPos.m_274561_(m.x() - nx * 0.4 - nz * o[0], m.y() + o[1], m.z() - nz * 0.4 + nx * o[0]), lit);
            if (c != 0) {
                wall[n++] = c;
            }
        }
        wall = java.util.Arrays.copyOf(wall, n);
        CRASHES.add(new Crash(new Vec3(m.x(), m.y(), m.z()), nx, nz, m.by(), m.size(), CrashArt.dust(n == 0 ? 0 : wall[0]), wall, m.id(), clock));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            clock++;
            CRASHES.removeIf(c -> clock - c.born() > CrashArt.life(c.size()));
        }
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || CRASHES.isEmpty()) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = Minecraft.m_91087_().m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.buffer = buffers.m_6299_(type);
        SINK.matrix = pose.m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        Vec3 cam = event.getCamera().m_90583_();
        try {
            for (Crash c : CRASHES) {
                if (c.at().m_82557_(cam) < FAR * FAR) {
                    CrashArt.crash(SINK, c.at().f_82479_ - cam.f_82479_, c.at().f_82480_ - cam.f_82480_, c.at().f_82481_ - cam.f_82481_, c.nx(), c.nz(), c.foot(),
                        c.size(), clock - c.born() + event.getPartialTick(), c.dust(), c.wall(), c.seed());
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "CrashFx.stage");
            CRASHES.clear(); // a look never stops the game
        }
        buffers.m_109912_(type);
        SINK.buffer = null;
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        CRASHES.clear();
    }
}
