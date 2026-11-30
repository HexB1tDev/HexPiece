// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.client.extensions;

/** 4.4.5: Forge's half of a block's model (BakedModel extends it): its render types, its quads for one of them. */
public interface IForgeBakedModel {
    default net.minecraftforge.client.ChunkRenderTypeSet getRenderTypes(net.minecraft.world.level.block.state.BlockState state, net.minecraft.util.RandomSource rand, net.minecraftforge.client.model.data.ModelData data) { throw new UnsupportedOperationException(); }
    default java.util.List<net.minecraft.client.renderer.block.model.BakedQuad> getQuads(net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.Direction side, net.minecraft.util.RandomSource rand, net.minecraftforge.client.model.data.ModelData data, net.minecraft.client.renderer.RenderType renderType) { throw new UnsupportedOperationException(); }
}
