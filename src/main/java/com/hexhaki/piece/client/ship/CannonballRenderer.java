package com.hexhaki.piece.client.ship;

import com.hexhaki.piece.ship.Cannonball;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

/** 4.4.3: a cannon's shot in flight (ship/Cannonball): a small ball of black iron (the game's coal block, shrunk), spinning a little. */
public class CannonballRenderer extends EntityRenderer<Cannonball> {
    static final float SIZE = 0.32F;
    static BlockState look;

    public CannonballRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void m_7392_(Cannonball ball, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (look == null) {
            Block coal = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("minecraft", "coal_block"));
            if (coal == null) {
                return;
            }
            look = coal.m_49966_();
        }
        pose.m_85836_();
        pose.m_85837_(0.0, SIZE * 0.5, 0.0);
        pose.m_252781_(com.mojang.math.Axis.f_252436_.m_252961_((ball.f_19797_ + partial) * 0.4F));
        pose.m_252781_(com.mojang.math.Axis.f_252529_.m_252961_((ball.f_19797_ + partial) * 0.3F));
        pose.m_85841_(SIZE, SIZE, SIZE);
        pose.m_85837_(-0.5, -0.5, -0.5);
        Minecraft.m_91087_().m_91289_().m_110912_(look, pose, buffers, light, OverlayTexture.f_118083_);
        pose.m_85849_();
    }

    @Override
    public ResourceLocation m_5478_(Cannonball ball) {
        return net.minecraft.world.inventory.InventoryMenu.f_39692_;
    }
}
