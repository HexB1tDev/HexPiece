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
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.haki.GustArt;
import com.hexhaki.piece.haki.GustRules;
import com.hexhaki.piece.haki.HakiColour;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.client.gura.GuraFx;
import com.hexhaki.piece.gura.QuakeArt;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * A tap of G: the Conqueror's gust (server/ConquerorGust sends it: ConquerorAura.GUST) as haki/GustArt makes it, in the colours of the will
 * that lets it out, drawn after the particles for its {@code GustRules.LIFE} ticks; and the air bursting past everybody it takes
 * (ConquerorAura.GUST_STRUCK) the moment it reaches them. Nothing is drawn far off ({@link #FAR}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class GustFx {
    /** Gusts further than this (blocks) are not drawn. */
    static final double FAR = 96.0;
    private static final List<Gust> GUSTS = ClientMemory.of(new ArrayList<>());
    private static long clock;

    private static final List<Struck> STRUCK = ClientMemory.of(new ArrayList<>());

    private record Gust(int user, Vec3 at, Vec3 dir, double range, double half, double strength, int life, int rgb, int seed, long born, double stop) {
        /** The same, stopped where another's meets it. */
        Gust stopped(double at) {
            return new Gust(this.user, this.at, this.dir, this.range, this.half, this.strength, this.life, this.rgb, this.seed, this.born, at);
        }
    }

    private record Struck(Vec3 at, Vec3 dir, double tall, double after, int rgb, int seed, long born) {
    }

    private static final List<Met> MET = ClientMemory.of(new ArrayList<>());

    /** Two gusts met; {@code floor}, {@code lie}: the ground they broke under them (its height, its slabs), null in the air. */
    private record Met(Vec3 at, Vec3 dir, double radius, int rgb, int rgb2, int seed, long born, Vec3 floor, GuraFx.Lie lie) {
    }

    private GustFx() {
    }

    /** Two of them against each other (ConquerorAura.GUST_MET). */
    static void met(ClientLevel level, S2CUoFx m) {
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        GUSTS.replaceAll(g -> (g.user() == m.user() || g.user() == (int) m.bx()) && clock - g.born() <= GustRules.BLOWN ? g.stopped(g.at().m_82554_(at)) : g);
        Vec3 floor = GuraFx.ground(at, 0.2, 3.5);
        GuraFx.Lie lie = floor == null ? null : GuraFx.lie(floor, QuakeArt::blowSlab, QuakeArt.BLOW_SLABS, m.size() * 0.95, m.id());
        MET.add(new Met(at, new Vec3(m.ax(), m.ay(), m.az()), m.size(), HakiBolts.colorOf(level.m_6815_(m.user())),
            HakiBolts.colorOf(level.m_6815_((int) m.bx())), m.id(), clock, floor, lie));
    }

    /** A gust from the server (ConquerorAura.GUST). */
    static void add(ClientLevel level, S2CUoFx m) {
        Vec3 dir = new Vec3(m.ax(), m.ay(), m.az());
        if (dir.m_82556_() < 1.0E-6) {
            return;
        }
        GUSTS.add(new Gust(m.user(), new Vec3(m.x(), m.y(), m.z()), dir.m_82541_(), m.bx(), m.by(), m.size(), Math.max(1, m.ticks()),
            HakiBolts.colorOf(level.m_6815_(m.user())), m.id(), clock, Double.POSITIVE_INFINITY));
    }

    /** Somebody it takes (ConquerorAura.GUST_STRUCK). */
    static void struck(ClientLevel level, S2CUoFx m) {
        STRUCK.add(new Struck(new Vec3(m.x(), m.y(), m.z()), new Vec3(m.ax(), m.ay(), m.az()), m.size(), m.bx(),
            HakiBolts.colorOf(level.m_6815_(m.user())), m.id(), clock));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        GUSTS.removeIf(g -> clock - g.born() > g.life());
        STRUCK.removeIf(s -> clock - s.born() > s.after() + GustRules.STRUCK);
        MET.removeIf(m -> clock - m.born() > (m.lie() == null ? GustRules.MET_LIFE : QuakeArt.BLOW_LIFE));
    }

    /** Writes FireMesh's quads straight into the game's buffer, through the view. */
    public static final class Writer implements FireMesh.Sink {
        public VertexConsumer buffer;
        public Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            if (com.hexhaki.piece.client.fx.Glow.take(this.matrix, xyz, argb)) {
                return; // kept for the one sorted effect pass
            }
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }

    static final Writer SINK = new Writer();

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || GUSTS.isEmpty() && STRUCK.isEmpty()
            && MET.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.buffer = buffers.m_6299_(type);
        SINK.matrix = pose.m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        try {
            for (Gust g : GUSTS) {
                if (g.at().m_82557_(cam) > FAR * FAR) {
                    continue;
                }
                double age = clock - g.born() + partial;
                GustArt.gust(SINK, g.at().f_82479_ - cam.f_82479_, g.at().f_82480_ - cam.f_82480_, g.at().f_82481_ - cam.f_82481_,
                    g.dir().f_82479_, g.dir().f_82480_, g.dir().f_82481_, g.range(), g.half(), age, g.strength(), g.rgb(), core(g.rgb()), g.seed(),
                    g.stop());
            }
            for (Met m : MET) {
                if (m.at().m_82557_(cam) > FAR * FAR) {
                    continue;
                }
                double age = clock - m.born() + partial;
                if (m.lie() != null) {
                    QuakeArt.blow(SINK, m.floor().f_82479_ - cam.f_82479_, m.floor().f_82480_ - cam.f_82480_, m.floor().f_82481_ - cam.f_82481_, m.radius() * 0.95,
                        0.3, age, m.seed(), m.lie().heights(), m.lie().colours());
                }
                GustArt.met(SINK, m.at().f_82479_ - cam.f_82479_, m.at().f_82480_ - cam.f_82480_, m.at().f_82481_ - cam.f_82481_, m.dir().f_82479_,
                    m.dir().f_82480_, m.dir().f_82481_, m.radius(), age, m.rgb(), core(m.rgb()), m.rgb2(), core(m.rgb2()), m.seed());
            }
            for (Struck s : STRUCK) {
                double age = clock - s.born() + partial - s.after();
                if (age >= 0.0 && s.at().m_82557_(cam) <= FAR * FAR) {
                    GustArt.struck(SINK, s.at().f_82479_ - cam.f_82479_, s.at().f_82480_ - cam.f_82480_, s.at().f_82481_ - cam.f_82481_, s.dir().f_82479_,
                        s.dir().f_82480_, s.dir().f_82481_, s.tall(), age, s.rgb(), core(s.rgb()), s.seed());
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "GustFx.stage");
            GUSTS.clear(); // a look never stops the game
            STRUCK.clear();
            MET.clear();
        }
        buffers.m_109912_(type);
        SINK.buffer = null;
    }

    /** The dark one of a will's colours, by its bright one: a black core is drawn as the release draws it. */
    private static int core(int rgb) {
        int core = HakiColour.bodyFor(rgb);
        return core == 0 ? BLACK : core;
    }

    private static final int BLACK = 0x0A0306;

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        GUSTS.clear();
        STRUCK.clear();
        MET.clear();
    }
}
