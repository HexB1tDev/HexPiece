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
package com.hexhaki.piece.client.legend;

import com.hexhaki.piece.client.PieceClient;
import com.hexhaki.piece.client.boss.BossWatch;
import com.hexhaki.piece.client.fx.Glow;
import com.hexhaki.piece.client.fx.Shaders;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.legend.Aura;
import com.hexhaki.piece.legend.AuraArt;
import com.hexhaki.piece.network.S2CProfile;
import com.hexhaki.piece.npc.Kraken;
import com.hexhaki.piece.npc.KrakenTentacle;
import com.hexhaki.piece.npc.LegendBoss;
import com.hexhaki.piece.npc.Warlord;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The auras players wear (legend/Aura, told with their profile) and what burns round a great foe of the Dread (legend/AuraArt draws both).
 * No one's own aura is drawn in their first person, none of an unseen or sneaking player's at all; the farther off, the fewer its shapes, and
 * past {@link #FAR} none. Nothing is sent or kept: the time alone moves them.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class AuraFx {
    /** How far an aura is drawn, and from where on it has fewer shapes (blocks); a great foe's is seen farther. */
    static final double FAR = 48.0;
    static final double NEAR = 10.0;
    static final double BOSS_FAR = 96.0;
    /** The most auras drawn at once: those of the first players the game lists within reach. */
    static final int MOST = 24;
    private static final Writer SINK = new Writer();
    private static boolean broken;

    private AuraFx() {
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || broken || Shaders.shadowPass()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null || minecraft.f_91074_ == null) {
            return;
        }
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        double t = (level.m_46467_() % 24_000L + partial) / 20.0;
        SINK.buffer = null;
        SINK.buffers = minecraft.m_91269_().m_110104_();
        SINK.matrix = event.getPoseStack().m_85850_().m_252922_();
        try {
            int drawn = 0;
            for (Player p : level.m_6907_()) {
                S2CProfile seen = PieceClient.seen(p.m_19879_());
                if (seen == null || seen.aura().isEmpty() || drawn >= MOST || !p.m_6084_() || p.m_5833_() || p.m_20145_() || p.m_6047_()
                    || p == minecraft.m_91288_() && minecraft.f_91066_.m_92176_().m_90612_()) {
                    continue;
                }
                Aura aura = Aura.of(seen.aura());
                double d = p.m_20182_().m_82554_(cam);
                if (aura != null && d < FAR) {
                    drawn++;
                    Vec3 at = place(p, partial, cam);
                    double yaw = Math.toRadians(p.f_20884_ + Math.IEEEremainder(p.f_20883_ - p.f_20884_, 360.0) * partial);
                    AuraArt.draw(SINK, aura, at.f_82479_, at.f_82480_, at.f_82481_, p.m_20206_(), yaw, t + p.m_19879_() * 0.37, p.m_19879_() * 131, detail(d, FAR),
                        Math.min(1.0, (FAR - d) / 8.0));
                }
            }
            if (!BossWatch.none()) {
                foes(level, minecraft.f_91074_.m_20191_().m_82400_(BOSS_FAR), partial, cam, t);
            }
        } catch (RuntimeException failure) {
            broken = true;
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: an aura could not be drawn, none are drawn any more", failure);
        }
        if (SINK.buffer != null) {
            SINK.buffers.m_109912_(RenderType.m_269166_());
        }
        SINK.buffer = null;
        SINK.buffers = null;
    }

    /** What burns round the great foes of the Dread. */
    private static void foes(ClientLevel level, AABB about, float partial, Vec3 cam, double t) {
        for (LivingEntity e : level.m_6443_(LivingEntity.class, about, e -> e.m_6084_() && (e instanceof Warlord w && w.dread() > 0
            || e instanceof LegendBoss b && b.dread() > 0 && !(b instanceof KrakenTentacle) && !(b instanceof Kraken k && !k.risen())))) {
            int depth = e instanceof Warlord w ? w.dread() : ((LegendBoss) e).dread();
            Vec3 at = place(e, partial, cam);
            double wide = e instanceof Warlord ? 0.5 * e.m_20206_() : e.m_20205_();
            AuraArt.dread(SINK, at.f_82479_, at.f_82480_, at.f_82481_, e.m_20206_(), wide, depth, t, e.m_19879_() * 131, detail(e.m_20182_().m_82554_(cam), BOSS_FAR));
        }
    }

    private static Vec3 place(LivingEntity e, float partial, Vec3 cam) {
        return new Vec3(e.f_19790_ + (e.m_20185_() - e.f_19790_) * partial - cam.f_82479_, e.f_19791_ + (e.m_20186_() - e.f_19791_) * partial - cam.f_82480_,
            e.f_19792_ + (e.m_20189_() - e.f_19792_) * partial - cam.f_82481_);
    }

    /** How many of its shapes one {@code d} blocks off keeps. */
    static double detail(double d, double far) {
        return d < NEAR ? 1.0 : Math.max(0.25, 1.0 - 0.75 * (d - NEAR) / (far * 0.6));
    }

    private static final class Writer implements FireMesh.Sink {
        MultiBufferSource.BufferSource buffers;
        VertexConsumer buffer;
        Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            if (Glow.take(this.matrix, xyz, argb)) {
                return; // kept for the one sorted effect pass
            }
            if (this.buffer == null) {
                this.buffer = this.buffers.m_6299_(RenderType.m_269166_());
            }
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }
}
