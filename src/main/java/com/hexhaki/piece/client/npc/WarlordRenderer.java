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
import com.hexhaki.piece.client.ClientMemory;
import com.hexhaki.piece.client.haki.ClashPortrait;
import com.hexhaki.piece.client.render.Bulk;
import com.hexhaki.piece.client.render.FemaleFigure;
import com.hexhaki.piece.client.sword.KatanaRenderer;
import com.hexhaki.piece.npc.Blinks;
import com.hexhaki.piece.npc.Warlord;
import com.hexhaki.piece.npc.WarlordGear;
import com.hexhaki.piece.npc.WarlordRules.Who;
import com.hexhaki.piece.npc.WarlordShow;
import com.hexhaki.piece.sword.BackCarry;
import com.hexhaki.piece.sword.Katana;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A warlord (npc/Warlord) on the player's body at his own size: his skin, the boxes that stand off it (npc/WarlordGear: hats, horns,
 * mantles, capes), his weapon in the hand, at the hip or on the back, and the clip of what he does (npc/WarlordShow, client/npc/WarlordPoses),
 * each clip run into the next over a few ticks so that he never snaps from one to another.
 */
public final class WarlordRenderer extends HumanoidMobRenderer<Warlord, PlayerModel<Warlord>> {
    static final float PX = 1.0F / 16.0F;
    /** The game draws a player at this share of the model's size. */
    static final float PLAYER = 0.9375F;
    private static final int COUNT = Who.values().length;
    private static final ResourceLocation[] SKINS = new ResourceLocation[COUNT];
    private static final ResourceLocation[] CLOSED = new ResourceLocation[COUNT];
    private static final ResourceLocation[] GEAR = new ResourceLocation[COUNT];

    static {
        for (Who who : Who.values()) {
            String path = "textures/piece/npc/warlord_" + who.key;
            SKINS[who.ordinal()] = ResourceLocation.m_214293_("hexhaki", path + ".png");
            CLOSED[who.ordinal()] = ResourceLocation.m_214293_("hexhaki", path + "_closed.png");
            GEAR[who.ordinal()] = ResourceLocation.m_214293_("hexhaki", path + "_gear.png");
        }
    }

    /** What each one showed last, for the next clip to set out from. */
    private static final class Mix {
        String clip;
        double tick;
        double at = Double.NEGATIVE_INFINITY;
        double since = Double.NEGATIVE_INFINITY;
        float[][] from;
        float[][] shown;
    }

    private static final Map<Integer, Mix> MIXES = ClientMemory.of(new HashMap<>());

    private final Model slim;
    private final Model wide;

    public WarlordRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context.m_174023_(ModelLayers.f_171166_), true), 0.5F);
        this.slim = (Model) this.f_115290_;
        this.wide = new Model(context.m_174023_(ModelLayers.f_171162_), false);
        this.m_115326_(new Face(this));
        this.m_115326_(new Gear(this));
        this.m_115326_(new Weapon(this));
    }

    @Override
    public ResourceLocation m_5478_(Warlord w) {
        return SKINS[w.who().ordinal()];
    }

    @Override
    protected void m_7546_(Warlord w, PoseStack pose, float partial) {
        float k = PLAYER * (float) w.who().size;
        pose.m_85841_(k, k, k);
    }

    static boolean woman(Who who) {
        return who == Who.SERAPHINE || who == Who.VALERIA;
    }

    /** What he shows at this moment: his clip's pose, run in from the one before it. */
    private static float[][] posed(Warlord w, WarlordShow show, float partial) {
        double now = w.m_9236_().m_46467_() + (double) partial;
        if (MIXES.size() > 64) {
            MIXES.values().removeIf(m -> now - m.at > 200.0 || now < m.at - 200.0);
        }
        Mix m = MIXES.computeIfAbsent(w.m_19879_(), id -> new Mix());
        float[][] to = StylePoser.warlord(show.clip(), show.tick());
        double passed = now - m.at;
        if (passed < -1.0 || passed > 20.0) {
            m.from = null; // unseen a while: he stands as he stands
            m.since = Double.NEGATIVE_INFINITY;
        } else {
            boolean same = java.util.Objects.equals(m.clip, show.clip());
            if (!same || show.clip() != null && (show.tick() < m.tick - 0.6 || show.tick() > m.tick + passed * 2.5 + 2.5)) {
                m.from = m.shown;
                m.since = now;
            }
        }
        float u = m.from == null ? 1.0F : (float) Math.max(0.0, Math.min(1.0, (now - m.since) / WarlordShow.BLENDS));
        float[][] shown = u >= 1.0F ? to : WarlordShow.mix(m.from, to, u * u * (3.0F - 2.0F * u));
        m.clip = show.clip();
        m.tick = show.tick();
        m.at = now;
        m.shown = shown;
        return shown;
    }

    @Override
    public void m_7392_(Warlord w, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        Who who = w.who();
        this.f_115290_ = WarlordGear.WIDE[who.ordinal()] ? this.wide : this.slim;
        float k = (float) who.size;
        this.f_114477_ = 0.5F * k;
        WarlordShow show = WarlordShow.of(who, w.act(), w.actTicks(partial));
        float[][] p = posed(w, show, partial);
        float weight = p[0][StylePoser.WEIGHT];
        float facing = w.f_20884_ + (w.f_20883_ - w.f_20884_) * partial;
        pose.m_85836_();
        // the whole body in his own facing: its step, then its turn and lean about the hips (client/npc/SeaFighterRenderer.drawn, at his size)
        pose.m_252781_(Axis.f_252436_.m_252977_(-facing));
        pose.m_252880_(-p[0][0] * weight * k, p[0][1] * weight * k, -p[0][2] * weight * k);
        pose.m_252880_(0.0F, 0.7F * k, 0.0F);
        pose.m_252781_(Axis.f_252403_.m_252977_(-p[0][5] * weight));
        pose.m_252781_(Axis.f_252436_.m_252977_(p[0][4] * weight));
        pose.m_252781_(Axis.f_252529_.m_252977_((-p[0][3] + p[0][6] * 0.5F) * weight));
        pose.m_252880_(0.0F, -0.7F * k, 0.0F);
        pose.m_252781_(Axis.f_252436_.m_252977_(facing));
        Model.pose = p;
        Model.blade = show.clip() != null && show.clip().startsWith("sword_");
        Model.show = show;
        Model.size = k;
        try {
            super.m_7392_(w, yaw, partial, pose, buffers, light);
        } finally {
            Model.pose = null;
            Model.blade = false;
            Model.show = null;
            pose.m_85849_();
        }
        Bubbles.draw(w, partial, pose, buffers, light);
    }

    /** The vanilla red of a body just struck, for what is drawn over it. */
    static int overlay(Warlord w) {
        return w.f_20916_ > 0 || w.f_20919_ > 0 ? 3 << 16 : OverlayTexture.f_118083_;
    }

    static final class Model extends PlayerModel<Warlord> {
        /** What the one drawn now shows (the render thread's alone), or null. */
        static float[][] pose;
        /** Whether that pose is a blade's: the head then looks at the foe, however the hips turn. */
        static boolean blade;
        static WarlordShow show;
        static float size = 1.0F;

        Model(ModelPart root, boolean slim) {
            super(root, slim);
        }

        @Override
        public void m_6973_(Warlord w, float limbSwing, float limbSwingAmount, float ageInTicks, float gameYaw, float headPitch) {
            float netHeadYaw = com.hexhaki.piece.npc.GesturePose.turned(gameYaw);
            // a giant's stride covers more ground, so his legs swing slower
            super.m_6973_(w, limbSwing / size, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float[][] p = pose;
            if (p == null) {
                return;
            }
            float rad = (float) (Math.PI / 180.0);
            float head = p[1][StylePoser.WEIGHT];
            this.f_102808_.f_104203_ += (p[1][3] * rad + headPitch * rad * 0.3F - this.f_102808_.f_104203_) * head;
            this.f_102808_.f_104204_ += (p[1][4] * rad + netHeadYaw * rad * 0.5F - this.f_102808_.f_104204_) * head;
            this.f_102808_.f_104205_ += (p[1][5] * rad - this.f_102808_.f_104205_) * head;
            if (blade && head == 0.0F) {
                this.f_102808_.f_104204_ = com.hexhaki.piece.client.sword.SteadyHead.steady(this.f_102808_.f_104204_, p[0][4] * p[0][StylePoser.WEIGHT] * rad);
            }
            SeaFighterRenderer.Model.apply(this.f_102811_, p[2], 0.45F);
            SeaFighterRenderer.Model.apply(this.f_102812_, p[3], 0.45F);
            SeaFighterRenderer.Model.apply(this.f_102813_, p[4], 0.45F);
            SeaFighterRenderer.Model.apply(this.f_102814_, p[5], 0.45F);
            this.f_102809_.m_104315_(this.f_102808_);
            this.f_103378_.m_104315_(this.f_102810_);
            this.f_103375_.m_104315_(this.f_102811_);
            this.f_103374_.m_104315_(this.f_102812_);
            this.f_103377_.m_104315_(this.f_102813_);
            this.f_103376_.m_104315_(this.f_102814_);
        }
    }

    /** His shut eyes as he blinks, and a woman's bust. */
    static final class Face extends RenderLayer<Warlord, PlayerModel<Warlord>> {
        Face(RenderLayerParent<Warlord, PlayerModel<Warlord>> parent) {
            super(parent);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, Warlord w, float limbSwing, float limbSwingAmount,
                            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (w.m_20145_()) {
                return;
            }
            try {
                Who who = w.who();
                if (woman(who)) {
                    float[] sway = FemaleFigure.sway(w, 1.0F, partialTick);
                    VertexConsumer skin = buffers.m_6299_(RenderType.m_110473_(SKINS[who.ordinal()]));
                    FemaleFigure.bust(this.m_117386_().f_102810_, pose, skin, light, sway, 1.0F, false);
                    FemaleFigure.bust(this.m_117386_().f_102810_, pose, skin, light, sway, 1.0F, true);
                }
                if (w.act() == Warlord.BROKEN || Blinks.shut(w.m_19879_() * 31 + 7, ageInTicks)) {
                    this.m_117386_().m_7695_(pose, buffers.m_6299_(RenderType.m_110473_(CLOSED[who.ordinal()])), light, overlay(w), 1.0F, 1.0F, 1.0F, 1.0F);
                }
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "WarlordRenderer.drawing");
                // a broken layer never stops him from being drawn
            }
        }
    }

    /** The boxes that stand off his body, each with the part it hangs from; the cape from the shoulders, swinging as he goes. */
    static final class Gear extends RenderLayer<Warlord, PlayerModel<Warlord>> {
        private final float[] m = new float[12];
        private final float[] n = new float[9];

        Gear(RenderLayerParent<Warlord, PlayerModel<Warlord>> parent) {
            super(parent);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, Warlord w, float limbSwing, float limbSwingAmount,
                            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (w.m_20145_()) {
                return;
            }
            try {
                Who who = w.who();
                PlayerModel<Warlord> model = this.m_117386_();
                VertexConsumer out = buffers.m_6299_(RenderType.m_110458_(GEAR[who.ordinal()]));
                int overlay = overlay(w);
                for (float[] box : WarlordGear.of(who)) {
                    int part = (int) box[0];
                    pose.m_85836_();
                    if (part == WarlordGear.CAPE) {
                        model.f_102810_.m_104299_(pose);
                        pose.m_252880_(0.0F, 0.0F, 2.2F * PX);
                        pose.m_252781_(Axis.f_252529_.m_252977_(cape(Model.pose, limbSwingAmount, ageInTicks)));
                    } else {
                        part(model, part).m_104299_(pose);
                    }
                    pose.m_252880_(box[10] * PX, box[11] * PX, box[12] * PX);
                    pose.m_252781_(Axis.f_252403_.m_252977_(box[15]));
                    pose.m_252781_(Axis.f_252436_.m_252977_(box[14]));
                    pose.m_252781_(Axis.f_252529_.m_252977_(box[13]));
                    Bulk.read(pose.m_85850_(), this.m, this.n);
                    this.box(out, box, light, overlay);
                    pose.m_85849_();
                }
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "WarlordRenderer.drawing");
                // a broken layer never stops him from being drawn
            }
        }

        static ModelPart part(PlayerModel<Warlord> model, int part) {
            return switch (part) {
                case 0 -> model.f_102808_;
                case 2 -> model.f_102811_;
                case 3 -> model.f_102812_;
                case 4 -> model.f_102813_;
                case 5 -> model.f_102814_;
                default -> model.f_102810_;
            };
        }

        /** The game's own box (six faces, its texture folded out from its corner), grown on every side. */
        private void box(VertexConsumer out, float[] b, int light, int overlay) {
            float g = b[7];
            float x0 = (b[1] - g) * PX;
            float y0 = (b[2] - g) * PX;
            float z0 = (b[3] - g) * PX;
            float x1 = (b[1] + b[4] + g) * PX;
            float y1 = (b[2] + b[5] + g) * PX;
            float z1 = (b[3] + b[6] + g) * PX;
            float w = b[4];
            float h = b[5];
            float d = b[6];
            float u = b[8];
            float v = b[9];
            this.face(out, light, overlay, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0, u + d, v + d, u + d + w, v + d + h, 0, 0, -1);
            this.face(out, light, overlay, x1, y0, z1, x0, y0, z1, x0, y1, z1, x1, y1, z1, u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h, 0, 0, 1);
            this.face(out, light, overlay, x0, y0, z1, x0, y0, z0, x0, y1, z0, x0, y1, z1, u, v + d, u + d, v + d + h, -1, 0, 0);
            this.face(out, light, overlay, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0, u + d + w, v + d, u + 2 * d + w, v + d + h, 1, 0, 0);
            this.face(out, light, overlay, x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0, u + d, v, u + d + w, v + d, 0, -1, 0);
            this.face(out, light, overlay, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, u + d + w, v, u + d + 2 * w, v + d, 0, 1, 0);
        }

        private void face(VertexConsumer out, int light, int overlay, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy,
                          float cz, float dx, float dy, float dz, float u0, float v0, float u1, float v1, float nx, float ny, float nz) {
            float s = 1.0F / WarlordGear.SHEET;
            Bulk.vertex(out, this.m, this.n, ax, ay, az, 1.0F, 1.0F, 1.0F, 1.0F, u0 * s, v0 * s, overlay, light, nx, ny, nz);
            Bulk.vertex(out, this.m, this.n, bx, by, bz, 1.0F, 1.0F, 1.0F, 1.0F, u1 * s, v0 * s, overlay, light, nx, ny, nz);
            Bulk.vertex(out, this.m, this.n, cx, cy, cz, 1.0F, 1.0F, 1.0F, 1.0F, u1 * s, v1 * s, overlay, light, nx, ny, nz);
            Bulk.vertex(out, this.m, this.n, dx, dy, dz, 1.0F, 1.0F, 1.0F, 1.0F, u0 * s, v1 * s, overlay, light, nx, ny, nz);
        }
    }

    /** How far his cape hangs from his back (degrees): with his pace, never into a back that leans, and laid out behind him as he kneels. */
    static float cape(float[][] p, float pace, float age) {
        float lean = 0.0F;
        float down = 0.0F;
        if (p != null) {
            float w = p[0][StylePoser.WEIGHT];
            lean = (p[0][6] * 0.5F - p[0][3]) * w;
            down = Math.max(0.0F, -p[0][1] * w);
        }
        float swing = 7.0F + Math.min(1.0F, pace) * 32.0F + (float) Math.sin(age * 0.07F) * 1.8F;
        return Math.max(5.0F, swing - lean * 0.6F) + Math.min(40.0F, down * 105.0F);
    }

    /** His weapon: in his hand; put away, at the hip in its saya or, too long for one, roped to his back. */
    static final class Weapon extends RenderLayer<Warlord, PlayerModel<Warlord>> {
        Weapon(RenderLayerParent<Warlord, PlayerModel<Warlord>> parent) {
            super(parent);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, Warlord w, float limbSwing, float limbSwingAmount,
                            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            WarlordShow show = Model.show;
            float[][] p = Model.pose;
            if (show == null || p == null || w.m_20145_() || ClashPortrait.hiding()) {
                return;
            }
            try {
                Who who = w.who();
                Katana blade = who.blade;
                if (blade == null) {
                    return; // his fists are all he brings
                }
                PlayerModel<Warlord> model = this.m_117386_();
                float px = KatanaRenderer.px(blade);
                if (!WarlordShow.carried(blade)) {
                    pose.m_85836_();
                    model.f_102810_.m_104299_(pose);
                    if (blade.carry() == Katana.Carry.BACK) {
                        KatanaRenderer.ropes(pose, buffers, light);
                        if (!show.drawn()) {
                            pose.m_252880_((float) BackCarry.GUARD[0] * PX, (float) BackCarry.GUARD[1] * PX, (float) BackCarry.GUARD[2] * PX);
                            pose.m_252781_(Axis.f_252403_.m_252977_((float) -BackCarry.TILT));
                            pose.m_252781_(Axis.f_252529_.m_252977_((float) -BackCarry.LEAN));
                            KatanaRenderer.draw(pose, buffers, blade, true, false, light, 0.0F);
                        }
                    } else {
                        // the hip and the saya's own working in a draw, as client/npc/SeaFighterRenderer.KatanaLayer
                        pose.m_252880_(3.4F * PX, 10.0F * PX, -4.2F * PX);
                        float[] saya = p[7];
                        float own = saya[StylePoser.WEIGHT];
                        pose.m_252880_(saya[0] * own * PX, saya[1] * own * PX, saya[2] * own * PX);
                        pose.m_252781_(Axis.f_252403_.m_252977_(saya[5] * own));
                        pose.m_252781_(Axis.f_252436_.m_252977_(saya[4] * own));
                        pose.m_252781_(Axis.f_252529_.m_252977_(saya[3] * own));
                        pose.m_252781_(Axis.f_252403_.m_252977_(95.6825F));
                        pose.m_252781_(Axis.f_252436_.m_252977_(22.4011F));
                        pose.m_252781_(Axis.f_252529_.m_252977_(114.953F));
                        KatanaRenderer.draw(pose, buffers, blade, !show.drawn(), true, light, 0.0F);
                    }
                    pose.m_85849_();
                }
                if (show.drawn()) {
                    float[] wrist = p[6];
                    pose.m_85836_();
                    model.f_102811_.m_104299_(pose);
                    pose.m_252880_((WarlordGear.WIDE[who.ordinal()] ? -1.0F : -0.5F) * PX, 8.5F * PX, 0.0F);
                    pose.m_252781_(Axis.f_252403_.m_252977_(wrist[5]));
                    pose.m_252781_(Axis.f_252436_.m_252977_(wrist[4]));
                    pose.m_252781_(Axis.f_252529_.m_252977_(wrist[3]));
                    pose.m_252781_(Axis.f_252403_.m_252977_(-90.0F));
                    pose.m_252781_(Axis.f_252529_.m_252977_(-90.0F));
                    pose.m_252880_(0.0F, -(KatanaRenderer.GRIP - wrist[1]) * px, 0.0F);
                    KatanaRenderer.draw(pose, buffers, blade, true, false, light, blade.blackens() ? 1.0F : 0.45F);
                    if (WarlordShow.cutting(who, w.act(), w.actTicks(partialTick))) {
                        WarlordFx.record(w, pose, blade);
                    }
                    pose.m_85849_();
                }
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "WarlordRenderer.drawing");
                // a broken layer never stops him from being drawn
            }
        }
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        public static void warlord(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(PieceEntities.WARLORD.get(), WarlordRenderer::new);
        }
    }
}
