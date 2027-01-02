// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package com.mojang.blaze3d.systems;

public final class RenderSystem {
    public static void enableBlend() { throw new UnsupportedOperationException(); }
    /** 2.4.7 */ public static org.joml.Matrix4f getProjectionMatrix() { throw new UnsupportedOperationException(); }
    /** 2.4.7 */ public static org.joml.Matrix4f getModelViewMatrix() { throw new UnsupportedOperationException(); }
    public static void disableBlend() { throw new UnsupportedOperationException(); }
    public static void defaultBlendFunc() { throw new UnsupportedOperationException(); }
    public static void blendFuncSeparate(com.mojang.blaze3d.platform.GlStateManager.SourceFactor srcColor,
        com.mojang.blaze3d.platform.GlStateManager.DestFactor dstColor, com.mojang.blaze3d.platform.GlStateManager.SourceFactor srcAlpha,
        com.mojang.blaze3d.platform.GlStateManager.DestFactor dstAlpha) { throw new UnsupportedOperationException(); }
    public static void setShaderColor(float red, float green, float blue, float alpha) { throw new UnsupportedOperationException(); }
    public static void depthMask(boolean mask) { throw new UnsupportedOperationException(); }
    public static void disableDepthTest() { throw new UnsupportedOperationException(); }
    public static void enableDepthTest() { throw new UnsupportedOperationException(); }
    public static void bindTexture(int texture) { throw new UnsupportedOperationException(); }
    public static void disableCull() { throw new UnsupportedOperationException(); }
    public static void enableCull() { throw new UnsupportedOperationException(); }
    public static void colorMask(boolean red, boolean green, boolean blue, boolean alpha) { throw new UnsupportedOperationException(); }
    /** 2.3.4 */ public static boolean isOnRenderThread() { throw new UnsupportedOperationException(); }
    public static void depthFunc(int function) { throw new UnsupportedOperationException(); }
    public static void setShader(java.util.function.Supplier<net.minecraft.client.renderer.ShaderInstance> shader) { throw new UnsupportedOperationException(); }
    public static com.mojang.blaze3d.vertex.PoseStack getModelViewStack() { throw new UnsupportedOperationException(); }
    public static void applyModelViewMatrix() { throw new UnsupportedOperationException(); }
    /** 2.5.9 */ public static float getShaderFogStart() { throw new UnsupportedOperationException(); }
    /** 2.5.9 */ public static void setShaderFogStart(float start) { throw new UnsupportedOperationException(); }
    public static void disableScissor() { throw new UnsupportedOperationException(); }
}
