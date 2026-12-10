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
 * A legendary boss drawn: the owner's GeckoLib model (client/boss/BossModel) at the pack's own size, about its feet, turned to its
 * heading (GeckoLib's block-centring undone, as the sea beasts'), flashing red when hurt (client/FormHurt); Pyrrhax's flame (the owner's
 * red_dragon_flame, its spit clip) from its jaws while it breathes, aimed from its head through its fire socket, never dimmed by the
 * dark; a beaten dragon rolled over on its side as it falls.
 */
public class BossRenderer extends EntityRenderer<LegendBoss> {
    private final Geo geo;
    private final ResourceLocation texture;
    private final FlameJet.Geo flame;
    private final FlameJet jet = new FlameJet();

    public BossRenderer(EntityRendererProvider.Context context, String model, String texture, boolean flame) {
        super(context);
        this.geo = new Geo(new BossModel(model, texture));
        this.texture = new ResourceLocation("hexpiece", "textures/entity/" + texture + ".png");
        this.flame = flame ? new FlameJet.Geo() : null;
        this.f_114477_ = 0.0F;
    }

    @Override
    public void m_7392_(LegendBoss boss, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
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
        if (this.flame != null && boss instanceof RedDragon dragon) {
            double t = dragon.flameSeconds(partial);
            if (t >= 0.0) {
                double[] socket = dragon.boneNow("fire_socket", partial);
                double[] head = dragon.boneNow("head", partial);
                double dx = socket[0] - head[0];
                double dy = socket[1] - head[1];
                double dz = socket[2] - head[2];
                pose.m_85836_();
                pose.m_85837_(socket[0], socket[1], socket[2]);
                pose.m_252781_(Axis.f_252436_.m_252977_((float) Math.toDegrees(Math.atan2(-dx, -dz))));
                pose.m_252781_(Axis.f_252529_.m_252977_((float) Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)))));
                pose.m_85837_(-0.5, -0.51, -0.5);
                this.jet.seconds = t;
                this.jet.tick = boss.f_19797_ + partial;
                this.flame.render(pose, this.jet, buffers, null, null, 0xF000F0);
                pose.m_85849_();
            }
        }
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

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        public static void bossRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(PieceEntities.KRAKEN.get(), c -> new BossRenderer(c, "kraken", "kraken", false));
            event.registerEntityRenderer(PieceEntities.KRAKEN_TENTACLE.get(), c -> new BossRenderer(c, "kraken_tentacle", "kraken", false));
            event.registerEntityRenderer(PieceEntities.RED_DRAGON.get(), c -> new BossRenderer(c, "red_dragon", "red_dragon", true));
        }
    }
}
