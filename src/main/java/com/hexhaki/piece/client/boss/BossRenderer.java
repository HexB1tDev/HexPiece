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
package com.hexhaki.piece.client.boss;

import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.npc.LegendBoss;
import com.hexhaki.piece.npc.RedDragon;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.renderer.GeoObjectRenderer;

/**
 * A legendary boss drawn: its GeckoLib model (client/boss/BossModel) at the pack's own size, about its feet, turned to its
 * heading (GeckoLib's block-centring undone, as the sea beasts'), flashing red when hurt (client/FormHurt); a beaten dragon rolled
 * over on its side as it falls. (Pyrrhax's fire is the dragon fruit's own breath: client/dragon/UoFx.)
 */
public class BossRenderer extends EntityRenderer<LegendBoss> {
    private final Geo geo;
    private final ResourceLocation texture;

    public BossRenderer(EntityRendererProvider.Context context, String model, String texture) {
        super(context);
        this.geo = new Geo(new BossModel(model, texture));
        this.texture = new ResourceLocation("hexpiece", "textures/entity/" + texture + ".png");
        this.f_114477_ = 0.0F;
    }

    @Override
    public void m_7392_(LegendBoss boss, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (boss instanceof com.hexhaki.piece.npc.Kraken kraken && !kraken.risen()) {
            return; // 5.6.7: unseen until its eight tentacles are down
        }
        boss.renderPartial = partial;
        com.hexhaki.piece.client.FormHurt.of(boss);
        float heading = boss.f_19859_ + (float) wrap(boss.m_146908_() - boss.f_19859_) * partial;
        pose.m_85836_();
        pose.m_252781_(Axis.f_252436_.m_252977_(180.0F - heading));
        if (boss instanceof RedDragon && boss.f_20919_ > 0) {
            pose.m_252781_(Axis.f_252403_.m_252977_(Math.min(80.0F, (boss.f_20919_ + partial) * 4.0F)));
        }
        pose.m_85836_();
        pose.m_85837_(-0.5, -0.51, -0.5);
        this.geo.render(pose, boss, buffers, null, null, light);
        pose.m_85849_();
        pose.m_85849_();
    }

    static double wrap(double degrees) {
        double d = degrees % 360.0;
        if (d >= 180.0) {
            d -= 360.0;
        }
        if (d < -180.0) {
            d += 360.0;
        }
        return d;
    }

    @Override
    public ResourceLocation m_5478_(LegendBoss boss) {
        return this.texture;
    }

    /** GeckoLib's object renderer with the body's red hurt flash on every vertex. */
    static final class Geo extends GeoObjectRenderer<LegendBoss> {
        private final Vector3f point = new Vector3f();

        Geo(BossModel model) {
            super(model);
        }

        @Override
        public void createVerticesOfQuad(GeoQuad quad, Matrix4f pose, Vector3f normal, VertexConsumer buffer, int packedLight, int packedOverlay,
                                         float red, float green, float blue, float alpha) {
            int overlay = com.hexhaki.piece.client.FormHurt.overlay();
            for (GeoVertex vertex : quad.vertices()) {
                Vector3f v = vertex.position();
                Vector3f q = pose.transformPosition(this.point.set(v.x, v.y, v.z));
                buffer.m_5954_(q.x, q.y, q.z, red, green, blue, alpha, vertex.texU(), vertex.texV(), overlay, packedLight, normal.x, normal.y,
                    normal.z);
            }
        }
    }

    /**
     * A body that draws nothing itself: the Kraken's bubble (client/boss/KrakenFx draws every bubble in one pass) and Pyrrhax's charged
     * fireball (client/mera/MeraFx draws it from its dragon's pose).
     */
    static final class Unseen<T extends net.minecraft.world.entity.Entity> extends EntityRenderer<T> {
        Unseen(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public ResourceLocation m_5478_(T body) {
            return new ResourceLocation("hexpiece", "textures/entity/kraken.png");
        }
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        public static void bossRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(PieceEntities.KRAKEN.get(), c -> new BossRenderer(c, "kraken", "kraken"));
            event.registerEntityRenderer(PieceEntities.KRAKEN_TENTACLE.get(), c -> new BossRenderer(c, "kraken_tentacle", "kraken"));
            event.registerEntityRenderer(PieceEntities.RED_DRAGON.get(), c -> new BossRenderer(c, "red_dragon", "red_dragon"));
            event.registerEntityRenderer(PieceEntities.KRAKEN_BUBBLE.get(), Unseen::new);
            event.registerEntityRenderer(PieceEntities.CHARGED_FIREBALL.get(), Unseen::new);
        }
    }
}
