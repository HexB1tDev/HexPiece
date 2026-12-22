// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package com.mojang.blaze3d.vertex;

public interface VertexConsumer {
    /** color(r, g, b, a) floats (2.1.3) */ default VertexConsumer m_85950_(float r, float g, float b, float a) { throw new UnsupportedOperationException(); }
    /** vertex(pose, x, y, z) */ default VertexConsumer m_252986_(org.joml.Matrix4f pose, float x, float y, float z) { throw new UnsupportedOperationException(); }
    /** color(r, g, b, a) */ VertexConsumer m_6122_(int red, int green, int blue, int alpha);
    /** uv */ VertexConsumer m_7421_(float u, float v);
    /** overlayCoords */ default VertexConsumer m_86008_(int overlay) { throw new UnsupportedOperationException(); }
    /** uv2 (light) */ default VertexConsumer m_85969_(int light) { throw new UnsupportedOperationException(); }
    /** normal(matrix, x, y, z) */ default VertexConsumer m_252939_(org.joml.Matrix3f normal, float x, float y, float z) { throw new UnsupportedOperationException(); }
    /** vertex(x, y, z) */ VertexConsumer m_5483_(double x, double y, double z);
    /** putBulkData(pose, quad, r, g, b, light, overlay) (4.4.5) */ default void m_85987_(PoseStack.Pose pose, net.minecraft.client.renderer.block.model.BakedQuad quad, float red, float green, float blue, int light, int overlay) { throw new UnsupportedOperationException(); }
    /** endVertex */ void m_5752_();
    /** overlayCoords(u, v) (6.9.2) */ VertexConsumer m_7122_(int u, int v);
    /** uv2(u, v) (6.9.2) */ VertexConsumer m_7120_(int u, int v);
    /** normal(x, y, z) (6.9.2) */ VertexConsumer m_5601_(float x, float y, float z);
    /** defaultColor (6.9.2) */ void m_7404_(int red, int green, int blue, int alpha);
    /** unsetDefaultColor (6.9.2) */ void m_141991_();
    /** vertex(x, y, z, r, g, b, a, u, v, overlay, light, nx, ny, nz): the whole vertex at once (2.7.0: the dragon) */
    void m_5954_(float x, float y, float z, float red, float green, float blue, float alpha, float u, float v, int overlay, int light,
                 float nx, float ny, float nz);
}
