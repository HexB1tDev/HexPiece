// Compile-only API stub (Minecraft 1.20.1 / Forge 47). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.client.renderer;

public abstract class RenderStateShard {
    /** POSITION_COLOR_SHADER (6.6.8): the position_color shader, unlit and untextured (the game's debug quads use it) */ protected static final ShaderStateShard f_173104_ = null;
    /** TRANSLUCENT_TRANSPARENCY: alpha blending; alpha itself added as one plus one minus */ protected static final TransparencyStateShard f_110139_ = null;
    /** NO_CULL: both faces drawn */ protected static final CullStateShard f_110110_ = null;
    /** COLOR_WRITE: colour written, no depth (the original's gore glow) */ protected static final WriteMaskStateShard f_110115_ = null;
    /** COLOR_DEPTH_WRITE (1.5.3): colour and depth both written, what a type does unless told */ protected static final WriteMaskStateShard f_110114_ = null;
    /** DEPTH_WRITE (1.5.3): depth written, no colour */ protected static final WriteMaskStateShard f_110116_ = null;
    /** PARTICLES_TARGET (6.6.8): with Fabulous graphics the particles' own target (composited by depth against water, glass and clouds); else nothing changes */ protected static final OutputStateShard f_110126_ = null;

    /** TRANSLUCENT_TARGET (2.5.7): with Fabulous graphics the picture the water and glass are kept in until the frame is put together; else nothing changes */ protected static final OutputStateShard f_110125_ = null;
    /** RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER (2.5.7): entities, unlit, with the fog; nothing fainter than a tenth */ protected static final ShaderStateShard f_234323_ = null;
    /** RENDERTYPE_ENTITY_SHADOW_SHADER (2.5.9): a texture by its tint and the world's fog, nothing left out however faint (RenderType.entityShadow's) */ protected static final ShaderStateShard f_173071_ = null;
    /** OVERLAY (2.5.7): the hurt and flash colours an entity's shader reads */ protected static final OverlayStateShard f_110154_ = null;

    public RenderStateShard(String name, Runnable setup, Runnable clear) {
    }

    public static class ShaderStateShard extends RenderStateShard {
        private ShaderStateShard() { super(null, null, null); }
        public ShaderStateShard(java.util.function.Supplier<ShaderInstance> shader) { super(null, null, null); }
    }

    public static class EmptyTextureStateShard extends RenderStateShard {
        public EmptyTextureStateShard(Runnable setup, Runnable clear) { super(null, setup, clear); }
    }

    public static class TextureStateShard extends EmptyTextureStateShard {
        public TextureStateShard(net.minecraft.resources.ResourceLocation texture, boolean blur, boolean mipmap) { super(null, null); }
    }

    public static class TransparencyStateShard extends RenderStateShard {
        public TransparencyStateShard(String name, Runnable setup, Runnable clear) { super(name, setup, clear); }
    }

    public static class CullStateShard extends RenderStateShard {
        private CullStateShard() { super(null, null, null); }
    }

    public static class OverlayStateShard extends RenderStateShard {
        private OverlayStateShard() { super(null, null, null); }
    }

    public static class WriteMaskStateShard extends RenderStateShard {
        private WriteMaskStateShard() { super(null, null, null); }
    }

    public static class OutputStateShard extends RenderStateShard {
        private OutputStateShard() { super(null, null, null); }
    }
}
