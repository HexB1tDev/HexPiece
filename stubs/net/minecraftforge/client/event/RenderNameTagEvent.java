// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.client.event;

/** 4.5.7: an entity's name tag about to be drawn (its result: DENY never draws it); the original's GoreClient uses it. */
public class RenderNameTagEvent extends net.minecraftforge.event.entity.EntityEvent {
    public com.mojang.blaze3d.vertex.PoseStack getPoseStack() { throw new UnsupportedOperationException(); }
    public net.minecraft.client.renderer.MultiBufferSource getMultiBufferSource() { throw new UnsupportedOperationException(); }
    public int getPackedLight() { throw new UnsupportedOperationException(); }
}
