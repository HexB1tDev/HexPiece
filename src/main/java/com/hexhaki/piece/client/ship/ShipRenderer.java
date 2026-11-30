package com.hexhaki.piece.client.ship;

import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.ship.ShipEntity;
import com.hexhaki.piece.ship.ShipGrid;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.3.8: a ship drawn as its blocks, each with its own model (any block), in the ship's frame: turned by its yaw, pitch and roll about
 * its centre of mass (between its last two states: smooth between ticks, as everything else), each lit as the world is at its place
 * now; a block hidden on all six sides by blocks that hide what is behind them is not drawn.
 */
public class ShipRenderer extends EntityRenderer<ShipEntity> {
    public ShipRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void m_7392_(ShipEntity ship, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        ShipGrid g = ship.grid;
        if (g == null || ship.palette == null) {
            return;
        }
        double[] st = new double[6];
        ship.between(partial, st);
        BlockRenderDispatcher blocks = Minecraft.m_91087_().m_91289_();
        pose.m_85836_();
        pose.m_252781_(Axis.f_252436_.m_252961_((float) st[3]));
        pose.m_252781_(Axis.f_252529_.m_252961_((float) st[4]));
        pose.m_252781_(Axis.f_252403_.m_252961_((float) st[5]));
        pose.m_85837_(-g.comX, -g.comY, -g.comZ);
        for (int y = 0; y < g.sy; y++) {
            for (int z = 0; z < g.sz; z++) {
                for (int x = 0; x < g.sx; x++) {
                    int i = g.index(x, y, z);
                    int p = g.cells[i];
                    if (p == 0 || hidden(ship, g, x, y, z)) {
                        continue;
                    }
                    pose.m_85836_();
                    pose.m_85837_(x, y, z);
                    int lit = ship.light.length == g.cells.length && ship.light[i] != 0 ? ship.light[i] : light;
                    blocks.m_110912_(ship.palette[p], pose, buffers, lit, OverlayTexture.f_118083_);
                    pose.m_85849_();
                }
            }
        }
        // 4.4.0: the cracks of her blocks being broken (the game's own, laid over the block's faces)
        for (java.util.Map.Entry<Integer, Integer> crack : ship.cracks.entrySet()) {
            int cell = crack.getKey();
            if (cell < 0 || cell >= g.cells.length || g.cells[cell] == 0) {
                continue;
            }
            int stage = Math.max(0, Math.min(9, crack.getValue()));
            pose.m_85836_();
            pose.m_85837_(cell % g.sx, cell / (g.sx * g.sz), (cell / g.sx) % g.sz);
            PoseStack.Pose last = pose.m_85850_();
            com.mojang.blaze3d.vertex.VertexConsumer cracks = new com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator(
                buffers.m_6299_(net.minecraft.client.resources.model.ModelBakery.f_119229_.get(stage)), last.m_252922_(), last.m_252943_(), 1.0F);
            blocks.m_110918_(ship.palette[g.cells[cell]], ship.cellBlock(cell), Minecraft.m_91087_().f_91073_, pose, cracks);
            pose.m_85849_();
        }
        pose.m_85849_();
    }

    /** Whether every side of a cell is against a block that hides what is behind it. */
    static boolean hidden(ShipEntity ship, ShipGrid g, int x, int y, int z) {
        return occludes(ship, g, x + 1, y, z) && occludes(ship, g, x - 1, y, z) && occludes(ship, g, x, y + 1, z) && occludes(ship, g, x, y - 1, z)
            && occludes(ship, g, x, y, z + 1) && occludes(ship, g, x, y, z - 1);
    }

    static boolean occludes(ShipEntity ship, ShipGrid g, int x, int y, int z) {
        int p = g.at(x, y, z);
        return p != 0 && p < ship.occludes.length && ship.occludes[p];
    }

    @Override
    public ResourceLocation m_5478_(ShipEntity ship) {
        return net.minecraft.world.inventory.InventoryMenu.f_39692_;
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        public static void shipRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(PieceEntities.SHIP.get(), ShipRenderer::new);
            event.registerEntityRenderer(PieceEntities.CANNONBALL.get(), CannonballRenderer::new); // 4.4.3
        }
    }
}
