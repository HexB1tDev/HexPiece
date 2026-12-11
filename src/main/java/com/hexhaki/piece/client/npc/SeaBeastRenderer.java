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

import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.beast.BeastKind;
import com.hexhaki.piece.npc.SeaBeast;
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
 * 5.4.6: a giant sea beast drawn: the owner's GeckoLib model (client/npc/SeaBeastModel) at the pack's own size (Integration.txt:
 * "Geometry and pivots are enlarged at renderer scale 1 ... Disable any earlier custom render multiplier"), about its feet, turned to its
 * heading (180 - yaw about up, as GeckoLib turns an entity) and tilted by its pitch, GeckoLib's own block-centring undone; cut out (its fin
 * membranes and teeth: the pack's "cutout-capable renderer"), never culled by its small box (npc/SeaBeast draws its whole body), and
 * flashing red when hurt and as it dies (the owner, 4.9.2: "they are not flashing red when hit": client/FormHurt).
 */
public class SeaBeastRenderer extends EntityRenderer<SeaBeast> {
    private final Geo geo;
    private final ResourceLocation texture;

    public SeaBeastRenderer(EntityRendererProvider.Context context, String id) {
        super(context);
        this.geo = new Geo(new SeaBeastModel(id));
        this.texture = new ResourceLocation("hexpiece", "textures/entity/" + id + ".png");
        this.f_114477_ = 0.0F;
    }

    @Override
    public void m_7392_(SeaBeast beast, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        beast.renderPartial = partial;
        com.hexhaki.piece.client.FormHurt.of(beast);
        float heading = beast.f_19859_ + (float) wrap(beast.m_146908_() - beast.f_19859_) * partial;
        float pitch = beast.f_19860_ + (beast.m_146909_() - beast.f_19860_) * partial;
        pose.m_85836_();
        pose.m_252781_(Axis.f_252436_.m_252977_(180.0F - heading));
        if (pitch != 0.0F) {
            pose.m_252781_(Axis.f_252529_.m_252977_(-pitch));
        }
        float size = (float) BeastKind.SIZE; // 5.4.8: bigger than the pack's size, about its feet
        pose.m_85841_(size, size, size);
        pose.m_85837_(-0.5, -0.51, -0.5);
        this.geo.render(pose, beast, buffers, null, null, light);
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
    public ResourceLocation m_5478_(SeaBeast beast) {
        return this.texture;
    }

    /** GeckoLib's object renderer with the body's red hurt flash on every vertex (it draws none of its own). */
    static final class Geo extends GeoObjectRenderer<SeaBeast> {
        private final Vector3f point = new Vector3f();

        Geo(SeaBeastModel model) {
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

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        public static void beastRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(PieceEntities.LORD.get(), c -> new SeaBeastRenderer(c, "lord_of_the_coast"));
            event.registerEntityRenderer(PieceEntities.SEA_COW.get(), c -> new SeaBeastRenderer(c, "sea_cow"));
            event.registerEntityRenderer(PieceEntities.SEA_LION.get(), c -> new SeaBeastRenderer(c, "sea_lion"));
            event.registerEntityRenderer(PieceEntities.SEA_ZEBRA.get(), c -> new SeaBeastRenderer(c, "sea_zebra"));
        }
    }
}
