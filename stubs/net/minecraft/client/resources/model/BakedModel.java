// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.client.resources.model;

/** 4.4.5: a block's model (a ship's blocks' faces cached: client/ship/ShipMesh). */
public interface BakedModel extends net.minecraftforge.client.extensions.IForgeBakedModel {
    /** getQuads(state, side, random) */ java.util.List<net.minecraft.client.renderer.block.model.BakedQuad> m_213637_(net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.Direction side, net.minecraft.util.RandomSource random);
    /** getParticleIcon (5.3.7: a Block Homie's limbs cut from its block's own texture) */ net.minecraft.client.renderer.texture.TextureAtlasSprite m_6160_();
}
