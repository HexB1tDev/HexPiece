// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.client.renderer.entity;

public class EntityRenderDispatcher {
    /** cameraOrientation (1.0.5) */ public org.joml.Quaternionf m_253208_() { throw new UnsupportedOperationException(); }
    /** getRenderer(entity) (1.2.1) */ public <T extends net.minecraft.world.entity.Entity> EntityRenderer<? super T> m_114382_(T entity) { throw new UnsupportedOperationException(); }
    /** onResourceManagerReload (1.2.1): every entity renderer made again from the registered providers */ public void m_6213_(net.minecraft.server.packs.resources.ResourceManager manager) { throw new UnsupportedOperationException(); }
    /** getPackedLightCoords (1.1.8) */ public <E extends net.minecraft.world.entity.Entity> int m_114394_(E entity, float partialTick) { throw new UnsupportedOperationException(); }
    /** shouldRender (6.9.1): mixin/client/FarBodyMixin's target */ public <E extends net.minecraft.world.entity.Entity> boolean m_114397_(E entity, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) { throw new UnsupportedOperationException(); }
}
