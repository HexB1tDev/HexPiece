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
package com.hexhaki.piece.client.bakotsu;

import com.hexhaki.piece.bakotsu.BakoArt;
import com.hexhaki.piece.client.haki.HakiBolts;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.BakoMoves;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The Bakotsu's moves on every client (server/BakoMoves' messages, 602 to 611): each one kept for its life and drawn after the particles
 * as bakotsu/BakoArt builds it (the summoning circles, Phantom Rush's trail, the ice erupting, Underworld Pulse gathering and its
 * shockwave, Absolute Zero's frost breath from the jaws, the frost left where it runs, Hell's Stomp, the Frozen Underworld), and the
 * underworld's lightning thrown as the house's 3D bolts in its violet. The ice its moves freeze (blocks, sheets, shatters) is the Ice
 * fruit's, drawn by client/hie/HieFx.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class BakoMoveFx {
    /** One effect: its kind, where (x, y, z), its other point (a), its numbers (b, size), when it began, its life, its seed. */
    record Effect(int kind, double x, double y, double z, double ax, double ay, double az, double bx, double by, double size, long start,
                  int life, int seed) {
    }

    /** Absolute Zero breathed: when it began and how long it lasts (client ticks), and how strong it was when told to stop. */
    static final class Breath {
        long start;
        int life;
        long stop = -1;
    }

    static final List<Effect> EFFECTS = new ArrayList<>();
    static final Map<Integer, Breath> BREATHS = new HashMap<>();
    private static final int MOST = 160;
    static long clock;

    private BakoMoveFx() {
    }

    static void accept(S2CUoFx m, long now) {
        clock = now;
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        switch (m.kind()) {
            case BakoMoves.BOLT -> {
                // the underworld's lightning: the release's own 3D bolts, falling from over its mark onto it, in the underworld's violet
                double[] to = {m.ax() - m.x(), m.ay() - m.y(), m.az() - m.z()};
                HakiBolts.sparks(level, BakoMoves.BOLT_COLOUR, m.x(), m.y(), m.z(),
                    com.hexhaki.piece.haki.ConquerorStorm.strike(new double[3], to, 1.0, 0.0F, level.m_46467_() * 31L + m.user()), 0.0, 0.0F);
                HakiBolts.zap(level, m.ax(), m.ay(), m.az(), 0.6F);
            }
            case BakoMoves.STREAM -> {
                if (m.id() == 1) {
                    Breath b = new Breath();
                    b.start = now;
                    b.life = Math.max(1, m.ticks());
                    BREATHS.put(m.user(), b);
                } else {
                    Breath b = BREATHS.get(m.user());
                    if (b != null && b.stop < 0) {
                        b.stop = now;
                    }
                }
            }
            default -> {
                if (EFFECTS.size() >= MOST) {
                    EFFECTS.remove(0);
                }
                int life = switch (m.kind()) {
                    case BakoMoves.ERUPT -> m.ticks() + (int) com.hexhaki.piece.hie.HieArt.SHATTER_LIFE;
                    case BakoMoves.WAVE -> m.ticks();
                    default -> Math.max(1, m.ticks());
                };
                EFFECTS.add(new Effect(m.kind(), m.x(), m.y(), m.z(), m.ax(), m.ay(), m.az(), m.bx(), m.by(), m.size(), now, life,
                    m.id() * 31 + m.user()));
            }
        }
    }

    static void tick(ClientLevel level, long now) {
        clock = now;
        if (!EFFECTS.isEmpty()) {
            EFFECTS.removeIf(e -> now - e.start() > e.life() + 2);
        }
        if (!BREATHS.isEmpty()) {
            BREATHS.entrySet().removeIf(e -> {
                Breath b = e.getValue();
                return now - b.start > b.life + 12 || b.stop >= 0 && now - b.stop > 12 || !(level.m_6815_(e.getKey()) instanceof Player);
            });
        }
    }

    /** How strong a breath is now (0 to 1): in over 4 ticks, out over 8 once it ends or is stopped. */
    static double strength(Breath b, float now) {
        double in = Math.min(1.0, (now - b.start) / 4.0);
        double end = b.stop >= 0 ? b.stop : b.start + b.life;
        double out = Math.max(0.0, Math.min(1.0, 1.0 - (now - end) / 8.0));
        return Math.max(0.0, in * out);
    }

    static void clear() {
        EFFECTS.clear();
        BREATHS.clear();
    }

    /** The house's quads (alpha blended, depth tested), camera-relative, through the game's own debugQuads type. */
    static final class Writer implements FireMesh.Sink {
        VertexConsumer buffer;
        Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }

    static final Writer SINK = new Writer();
    static final double[] MOUTH = new double[6];

    @SubscribeEvent
    public static void effects(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || EFFECTS.isEmpty() && BREATHS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        float partial = event.getPartialTick();
        float now = clock + partial;
        Vec3 cam = event.getCamera().m_90583_();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.matrix = event.getPoseStack().m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, com.hexhaki.piece.client.fx.PieceFx.density());
        try {
            SINK.buffer = buffers.m_6299_(type);
            for (Effect e : EFFECTS) {
                draw(e, now, cam);
            }
            for (Map.Entry<Integer, Breath> e : BREATHS.entrySet()) {
                Entity user = level.m_6815_(e.getKey());
                if (!(user instanceof Player player)) {
                    continue;
                }
                double on = strength(e.getValue(), now);
                if (on <= 0.0 || !BakoFx.mouth(player, partial, MOUTH)) {
                    continue;
                }
                BakoArt.breath(SINK, MOUTH[0] - cam.f_82479_, MOUTH[1] - cam.f_82480_, MOUTH[2] - cam.f_82481_, MOUTH[3], MOUTH[4], MOUTH[5],
                    20.0, 8.0, now - e.getValue().start, on, e.getKey());
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a Bakotsu move could not be drawn", failure);
            clear();
        }
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
    }

    static void draw(Effect e, float now, Vec3 cam) {
        double age = now - e.start();
        if (age < 0.0) {
            return;
        }
        double x = e.x() - cam.f_82479_;
        double y = e.y() - cam.f_82480_;
        double z = e.z() - cam.f_82481_;
        if (x * x + y * y + z * z > 160.0 * 160.0) {
            return;
        }
        switch (e.kind()) {
            case BakoMoves.CIRCLE -> BakoArt.circle(SINK, x, y, z, e.size(), age, e.life(), e.seed());
            case BakoMoves.RUSH -> BakoArt.rush(SINK, e.ax() - cam.f_82479_, e.ay() - cam.f_82480_, e.az() - cam.f_82481_, x, y, z, age,
                Math.max(1, e.life()), e.seed());
            case BakoMoves.ERUPT -> BakoArt.erupt(SINK, x, y, z, e.ax(), e.az(), e.bx(), e.size(), age, e.life() - com.hexhaki.piece.hie.HieArt.SHATTER_LIFE,
                e.seed());
            case BakoMoves.GATHER -> BakoArt.gather(SINK, x, y, z, age, e.life(), e.seed());
            case BakoMoves.WAVE -> BakoArt.wave(SINK, x, y, z, e.size(), Math.max(1.0, e.bx()), age, e.life(), e.by() > 0.5, e.seed());
            case BakoMoves.FROST -> BakoArt.frost(SINK, x, y, z, e.size(), age, e.life(), e.seed());
            case BakoMoves.DOMAIN -> BakoArt.domain(SINK, x, y, z, e.size(), age, e.life(), e.seed());
            default -> {
            }
        }
    }
}
