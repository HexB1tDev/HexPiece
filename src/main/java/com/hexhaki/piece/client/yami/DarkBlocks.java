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

import com.hexhaki.piece.Guard;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * The blocks the darkness tears out and swallows, drawn into it and gone, and those thrown back out of the Hoard: each with the world's own
 * model, tumbling. The land itself is the server's (server/YamiHole): these are only seen.
 */
final class DarkBlocks {
    /** One block on its way: {@code in}: from {@code from} into {@code way} (a place), smaller and smaller; else thrown along it. */
    record Piece(BlockState state, Vec3 from, Vec3 way, boolean in, double size, int ticks, long born, int light, int seed) {
    }

    private static final int MOST = 160;
    private static final double FAR = 112.0;
    private static final List<Piece> PIECES = new ArrayList<>();
    private static final Quaternionf TURN = new Quaternionf();

    private DarkBlocks() {
    }

    static void add(ClientLevel level, int state, Vec3 from, Vec3 way, boolean in, double size, int ticks, long now) {
        BlockState block = Block.m_49803_(state);
        if (block == null || block.m_60795_() || PIECES.size() >= MOST) {
            return;
        }
        int light = LevelRenderer.m_109541_(level, new BlockPos((int) Math.floor(from.f_82479_), (int) Math.floor(from.f_82480_) + 1, (int) Math.floor(from.f_82481_)));
        PIECES.add(new Piece(block, from, way, in, size, Math.max(1, ticks), now, light, PIECES.size() * 31 + (int) now));
    }

    static boolean empty() {
        return PIECES.isEmpty();
    }

    static void clear() {
        PIECES.clear();
    }

    static void tick(long now) {
        PIECES.removeIf(p -> now - p.born > p.ticks);
    }

    static void draw(PoseStack pose, MultiBufferSource buffers, BlockRenderDispatcher blocks, Vec3 cam, long now, float partial) {
        Piece cannot = null;
        for (Piece p : PIECES) {
            double age = now - p.born + partial;
            double k = Math.min(1.0, age / p.ticks);
            Vec3 at;
            double size;
            if (p.in) {
                double gone = k * k * (1.6 - 0.6 * k); // slowly off its place, then faster and faster into the dark
                at = p.from.m_82549_(p.way.m_82546_(p.from).m_82490_(gone)).m_82520_(0.0, Math.sin(Math.PI * Math.min(1.0, k * 1.15)) * 0.7, 0.0);
                size = p.size * (1.0 - 0.85 * k * k);
            } else {
                at = p.from.m_82549_(p.way.m_82490_(age));
                size = p.size * Math.min(1.0, (p.ticks - age) / 3.0);
            }
            if (size < 0.03 || at.m_82557_(cam) > FAR * FAR) {
                continue;
            }
            float ax = (float) Math.sin(p.seed * 1.7);
            float ay = (float) Math.cos(p.seed * 2.3);
            float az = (float) Math.sin(p.seed * 3.1 + 1.0);
            float l = Math.max(0.01F, (float) Math.sqrt(ax * ax + ay * ay + az * az));
            pose.m_85836_();
            pose.m_85837_(at.f_82479_ - cam.f_82479_, at.f_82480_ - cam.f_82480_, at.f_82481_ - cam.f_82481_);
            pose.m_252781_(TURN.rotationAxis((float) (age * (0.16 + 0.05 * (p.seed & 3))), ax / l, ay / l, az / l));
            pose.m_85841_((float) size, (float) size, (float) size);
            pose.m_85837_(-0.5, -0.5, -0.5);
            try {
                blocks.m_110912_(p.state, pose, buffers, p.light, OverlayTexture.f_118083_);
            } catch (RuntimeException failure) { // one block that cannot be drawn like this takes nothing else with it
                Guard.failed(failure, "DarkBlocks.draw");
                cannot = p;
            }
            pose.m_85849_();
        }
        PIECES.remove(cannot);
    }
}
