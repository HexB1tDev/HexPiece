// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.client.renderer;

public abstract class RenderType extends RenderStateShard {
    /** The render type's constructor (public in 1.20.1; the original's gore types and Forge's own types call it) */
    public RenderType(String name, com.mojang.blaze3d.vertex.VertexFormat format, com.mojang.blaze3d.vertex.VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, Runnable setup, Runnable clear) { super(name, setup, clear); }
    /** create(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, state) (6.6.8; public through Forge's access transformer) */ public static CompositeRenderType m_173215_(String name, com.mojang.blaze3d.vertex.VertexFormat format, com.mojang.blaze3d.vertex.VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, CompositeState state) { throw new UnsupportedOperationException(); }
    /** format() (6.9.2) */ public com.mojang.blaze3d.vertex.VertexFormat m_110508_() { throw new UnsupportedOperationException(); }
    /** mode() (6.9.2) */ public com.mojang.blaze3d.vertex.VertexFormat.Mode m_173186_() { throw new UnsupportedOperationException(); }
    /** debugQuads() (2.1.9): position and colour, unlit, alpha blended, both faces, depth tested: every glow and trail (no additive blending, which some setups draw opaque) */ public static RenderType m_269166_() { throw new UnsupportedOperationException(); }
    /** gui() (1.5.3): position and colour, unlit, alpha blended, back faces culled, drawn in the order given: the menus' own fills */ public static RenderType m_285907_() { throw new UnsupportedOperationException(); }
    /** textBackground() (2.1.5): position, colour, lightmap; unlit, alpha blended, depth tested and written, with the world's fog */ public static RenderType m_269058_() { throw new UnsupportedOperationException(); }
    /** eyes(texture): additive, full bright, no depth write (spider and enderman eyes) */ public static RenderType m_110488_(net.minecraft.resources.ResourceLocation texture) { throw new UnsupportedOperationException(); }
    /** entityTranslucentCull(texture) (2.1.3): alpha blended, back faces culled, depth tested and written */ public static RenderType m_110470_(net.minecraft.resources.ResourceLocation texture) { throw new UnsupportedOperationException(); }
    /** entityCutoutNoCull(texture) (2.1.4) */ public static RenderType m_110458_(net.minecraft.resources.ResourceLocation texture) { throw new UnsupportedOperationException(); }
    /** entityTranslucent(texture) */ public static RenderType m_110473_(net.minecraft.resources.ResourceLocation texture) { throw new UnsupportedOperationException(); }
    /** 4.5.2: text(texture): the map paper's type (position, colour, uv, light; no lighting) */ public static RenderType m_110497_(net.minecraft.resources.ResourceLocation texture) { throw new UnsupportedOperationException(); }
    /** armorCutoutNoCull (4.0.0: the mod's outfits and masks) */ public static RenderType m_110431_(net.minecraft.resources.ResourceLocation texture) { throw new UnsupportedOperationException(); }
    /** entityTranslucentEmissive(texture) (2.3.4): alpha blended, full bright and unshaded, both faces, depth tested, no depth written */ public static RenderType m_234338_(net.minecraft.resources.ResourceLocation texture) { throw new UnsupportedOperationException(); }
    /** entityShadow(texture) (2.5.3): the entity shadow's: alpha blended with no cut-off, depth tested, no depth written, unlit, back faces culled (Ryou's fist aura) */ public static RenderType m_110485_(net.minecraft.resources.ResourceLocation texture) { throw new UnsupportedOperationException(); }
    /** waterMask() (4.9.5): position only, depth written, no colour (a boat's: the sea kept out of its hull) */ public static RenderType m_110478_() { throw new UnsupportedOperationException(); }

    /** A composite render type's state (public through Forge's access transformer) */
    public static final class CompositeState {
        private CompositeState() { }
        /** builder() */ public static CompositeStateBuilder m_110628_() { throw new UnsupportedOperationException(); }

        public static class CompositeStateBuilder {
            private CompositeStateBuilder() { }
            /** setShaderState */ public CompositeStateBuilder m_173292_(ShaderStateShard shader) { throw new UnsupportedOperationException(); }
            /** setTextureState (7.1.7) */ public CompositeStateBuilder m_173290_(EmptyTextureStateShard texture) { throw new UnsupportedOperationException(); }
            /** setTransparencyState */ public CompositeStateBuilder m_110685_(TransparencyStateShard transparency) { throw new UnsupportedOperationException(); }
            /** setCullState */ public CompositeStateBuilder m_110661_(CullStateShard cull) { throw new UnsupportedOperationException(); }
            /** setOverlayState (2.5.7) */ public CompositeStateBuilder m_110677_(OverlayStateShard overlay) { throw new UnsupportedOperationException(); }
            /** setWriteMaskState */ public CompositeStateBuilder m_110687_(WriteMaskStateShard mask) { throw new UnsupportedOperationException(); }
            /** setOutputState (6.6.8) */ public CompositeStateBuilder m_110675_(OutputStateShard output) { throw new UnsupportedOperationException(); }
            /** createCompositeState(outline) */ public CompositeState m_110691_(boolean outline) { throw new UnsupportedOperationException(); }
        }
    }

    /** What create() returns (package private in the game; named here only as that return type) */
    public static final class CompositeRenderType extends RenderType {
        private CompositeRenderType() { super(null, null, null, 0, false, false, null, null); }
    }
}
