// Compile-only API stub (Minecraft 1.20.1 / Forge 47). Never packaged; see verify/api-allowlist.txt.
package com.mojang.blaze3d.vertex;

public abstract class BufferBuilder implements VertexConsumer {
    /** begin(mode, format) */ public void m_166779_(VertexFormat.Mode mode, VertexFormat format) { throw new UnsupportedOperationException(); }
    /** end() */ public RenderedBuffer m_231175_() { throw new UnsupportedOperationException(); }

    /** building */ public boolean m_85732_() { throw new UnsupportedOperationException(); }
    /** endOrDiscardIfEmpty */ public RenderedBuffer m_231168_() { throw new UnsupportedOperationException(); }
    /** currentElement */ public VertexFormatElement m_6297_() { throw new UnsupportedOperationException(); }
    /** nextElement */ public void m_5751_() { throw new UnsupportedOperationException(); }
    public static final class RenderedBuffer {
        /** release */ public void m_231200_() { throw new UnsupportedOperationException(); }
    }
}
