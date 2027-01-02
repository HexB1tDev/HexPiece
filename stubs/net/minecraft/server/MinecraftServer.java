// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.server;

public abstract class MinecraftServer {
    /** isDedicatedServer */ public boolean m_6982_() { throw new UnsupportedOperationException(); }
    /** getStructureManager */ public net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager m_236738_() { throw new UnsupportedOperationException(); }
    /** getPlayerList */ public net.minecraft.server.players.PlayerList m_6846_() { throw new UnsupportedOperationException(); }
    /** getAdvancements */ public ServerAdvancementManager m_129889_() { throw new UnsupportedOperationException(); }
    /** getWorldPath */ public java.nio.file.Path m_129843_(net.minecraft.world.level.storage.LevelResource resource) { throw new UnsupportedOperationException(); }
    /** overworld (5.4.4: the world's ledger of its devil fruits is kept in its saved data) */ public net.minecraft.server.level.ServerLevel m_129783_() { throw new UnsupportedOperationException(); }
    /** getAllLevels */ public Iterable<net.minecraft.server.level.ServerLevel> m_129785_() { throw new UnsupportedOperationException(); }
    /** isFlightAllowed */ public boolean m_129915_() { throw new UnsupportedOperationException(); }
    /** setFlightAllowed */ public void m_129999_(boolean allowed) { throw new UnsupportedOperationException(); }
    /** isSameThread (BlockableEventLoop) */ public boolean m_18695_() { throw new UnsupportedOperationException(); }
}
