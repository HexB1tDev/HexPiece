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
package com.hexhaki.piece.client.soru;

import com.hexhaki.HexHaki;
import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.soru.BlockHomie;
import com.hexhaki.piece.soru.BlockHomieMesh;
import com.hexhaki.piece.soru.BlockHomieRules;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * 5.3.7: a Block Homie drawn (the owner's spec: "Retain the original Minecraft block appearance and texture. Generate simple arms and legs
 * matching the block's material. Give the block a simple expressive face ... Use a reusable Block Homie model with dynamically assigned
 * block textures"). Its body is its block drawn by the game itself (renderSingleBlock: every block's own model, its sides, its tint),
 * moved as soru/BlockHomieMesh.body poses it; its arms and legs are boxes cut from its block's own texture (the model's particle sprite:
 * dirt for dirt and grass, bark for logs, stone for stone), tinted as the block is when its texture is; its face a frame of the face sheet
 * (the pale-ink frames on a dark block). Its pose is soru/BlockHomieRules.pose: its wake, walk, idle, laughs, punches, flinches and its
 * sitting back down, all from its synced age and punch and the game's own walk cycle. Hurt, it flashes red as every creature does.
 */
public final class BlockHomieRenderer extends EntityRenderer<BlockHomie> {
    static final ResourceLocation FACE = HexHaki.id("textures/piece/soru/block_homie_face.png");
    private static final Map<BlockState, Boolean> TINTED = new HashMap<>();
    private static final Map<BlockState, Boolean> DARK = new HashMap<>();
    private final BlockHomieRules.Pose pose = new BlockHomieRules.Pose();
    private final List<double[]> limbs = new ArrayList<>();
    private final List<double[]> faces = new ArrayList<>();

    public BlockHomieRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.f_114477_ = 0.45F; // its shadow, a block's
    }

    @Override
    public ResourceLocation m_5478_(BlockHomie homie) {
        return InventoryMenu.f_39692_;
    }

    @Override
    public void m_7392_(BlockHomie homie, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        BlockState state = homie.state();
        if (state.m_60795_() || homie.m_9236_() == null) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        long now = homie.m_9236_().m_46467_();
        double hurt = homie.f_20916_ > 0 ? Math.max(0.0, (homie.f_20916_ - partial) / 10.0) : 0.0;
        BlockHomieRules.Pose p = BlockHomieRules.pose(homie.age(now, partial), homie.f_267362_.m_267590_(partial),
            homie.f_267362_.m_267711_(partial), homie.punch(now, partial), homie.leftFist(), hurt, homie.m_19879_(), this.pose);
        int overlay = (homie.f_20916_ > 0 || homie.f_20919_ > 0 ? 3 : 10) << 16;
        float bodyYaw = BlockHomieRules.turn(homie.f_20884_, homie.f_20883_, partial);
        stack.m_85836_();
        stack.m_252781_(Axis.f_252436_.m_252977_(-bodyYaw));
        // the body: its block, drawn by the game, posed as BlockHomieMesh.body does it
        stack.m_85836_();
        stack.m_252880_(0.0F, (float) (p.bodyY / 16.0), 0.0F);
        stack.m_252781_(Axis.f_252436_.m_252977_((float) p.yaw));
        stack.m_252781_(Axis.f_252529_.m_252977_((float) p.pitch));
        stack.m_252781_(Axis.f_252403_.m_252977_((float) p.roll));
        stack.m_85841_((float) (p.size * p.sx), (float) (p.size * p.sy), (float) (p.size * p.sx));
        stack.m_252880_(-0.5F, 0.0F, -0.5F);
        minecraft.m_91289_().m_110912_(state, stack, buffers, light, overlay);
        stack.m_85849_();
        // its limbs and face (BlockHomieMesh's quads, in this turned frame)
        BakedModel model = minecraft.m_91289_().m_110910_(state);
        TextureAtlasSprite sprite = model.m_6160_();
        int tint = TINTED.computeIfAbsent(state, s -> tinted(model, sprite, s)) ? minecraft.m_91298_().m_92577_(state, null, null, 0) : -1;
        if (p.face >= 0 && DARK.computeIfAbsent(state, s -> BlockHomieRules.dark(s.m_284242_(homie.m_9236_(), homie.m_20183_()).f_283871_))) {
            p.face += BlockHomieRules.PALE;
        }
        this.limbs.clear();
        this.faces.clear();
        BlockHomieMesh.build(p, false, (xyz, uv, nx, ny, nz, part) -> {
            double[] q = new double[23];
            System.arraycopy(xyz, 0, q, 0, 12);
            System.arraycopy(uv, 0, q, 12, 8);
            q[20] = nx;
            q[21] = ny;
            q[22] = nz;
            (part == BlockHomieMesh.FACE ? this.faces : this.limbs).add(q);
        });
        Matrix4f matrix = stack.m_85850_().m_252922_();
        Matrix3f normal = stack.m_85850_().m_252943_();
        float shade = BlockHomieMesh.LIMB_SHADE;
        int r = (int) (255 * shade * (tint == -1 ? 1.0F : (tint >> 16 & 255) / 255.0F));
        int g = (int) (255 * shade * (tint == -1 ? 1.0F : (tint >> 8 & 255) / 255.0F));
        int b = (int) (255 * shade * (tint == -1 ? 1.0F : (tint & 255) / 255.0F));
        if (!this.limbs.isEmpty()) {
            VertexConsumer out = buffers.m_6299_(RenderType.m_110458_(InventoryMenu.f_39692_));
            float u0 = sprite.m_118409_();
            float du = sprite.m_118410_() - u0;
            float v0 = sprite.m_118411_();
            float dv = sprite.m_118412_() - v0;
            for (double[] q : this.limbs) {
                for (int i = 0; i < 4; i++) {
                    out.m_252986_(matrix, (float) q[i * 3], (float) q[i * 3 + 1], (float) q[i * 3 + 2]).m_6122_(r, g, b, 255)
                        .m_7421_(u0 + du * (float) (q[12 + i * 2] / 16.0), v0 + dv * (float) (q[13 + i * 2] / 16.0)).m_86008_(overlay)
                        .m_85969_(light).m_252939_(normal, (float) q[20], (float) q[21], (float) q[22]).m_5752_();
                }
            }
        }
        if (!this.faces.isEmpty()) {
            VertexConsumer out = buffers.m_6299_(RenderType.m_110458_(FACE));
            for (double[] q : this.faces) {
                for (int i = 0; i < 4; i++) {
                    out.m_252986_(matrix, (float) q[i * 3], (float) q[i * 3 + 1], (float) q[i * 3 + 2]).m_6122_(255, 255, 255, 255)
                        .m_7421_((float) q[12 + i * 2], (float) q[13 + i * 2]).m_86008_(overlay).m_85969_(light)
                        .m_252939_(normal, (float) q[20], (float) q[21], (float) q[22]).m_5752_();
                }
            }
        }
        stack.m_85849_();
        super.m_7392_(homie, yaw, partial, stack, buffers, light);
    }

    /** Whether its block's texture (the particle sprite its limbs are cut from) is drawn tinted on the block (leaves: yes; grass: no). */
    static boolean tinted(BakedModel model, TextureAtlasSprite sprite, BlockState state) {
        RandomSource random = RandomSource.m_216335_(42L);
        for (Direction side : new Direction[] {Direction.NORTH, Direction.UP, null}) {
            for (BakedQuad quad : model.getQuads(state, side, random, ModelData.EMPTY, null)) {
                if (quad.m_173410_() == sprite && quad.m_111304_()) {
                    return true;
                }
            }
        }
        return false;
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(PieceEntities.BLOCK_HOMIE.get(), BlockHomieRenderer::new);
        }
    }
}
