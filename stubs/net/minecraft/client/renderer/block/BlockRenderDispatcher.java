// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.client.renderer.block;

/** 3.1.6: joined.tsrg fko (C_4183_); the Gura ultimate's heaving ground drawn with the world's own block models. */
public class BlockRenderDispatcher {
    /** renderSingleBlock(state, pose, buffers, light, overlay): joined.tsrg fko a (Ldcb;Leij;Lfjx;II)V m_110912_ */
    public void m_110912_(net.minecraft.world.level.block.state.BlockState state, com.mojang.blaze3d.vertex.PoseStack pose,
                          net.minecraft.client.renderer.MultiBufferSource buffers, int light, int overlay) { throw new UnsupportedOperationException(); }
    /** renderBreakingTexture(state, pos, level, pose, consumer) (4.4.0) */ public void m_110918_(net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.BlockPos pos, net.minecraft.world.level.BlockAndTintGetter level, com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer) { throw new UnsupportedOperationException(); }
    /** getBlockModel(state) (4.4.5) */ public net.minecraft.client.resources.model.BakedModel m_110910_(net.minecraft.world.level.block.state.BlockState state) { throw new UnsupportedOperationException(); }
}
