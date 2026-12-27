// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.server.level;

public class ServerChunkCache {
    /** addRegionTicket (7.1.0) */ public <T> void m_8387_(TicketType<T> type, net.minecraft.world.level.ChunkPos pos, int distance, T key) { throw new UnsupportedOperationException(); }
    /** getGenerator (4.1.94) */ public net.minecraft.world.level.chunk.ChunkGenerator m_8481_() { throw new UnsupportedOperationException(); }
    /** randomState (2.0.6: the lie of the land where no chunk is made yet) */ public net.minecraft.world.level.levelgen.RandomState m_214994_() { throw new UnsupportedOperationException(); }
    /** getChunkNow(x, z): the chunk if it is there in full, null without waiting for it (2.0.6) */ public net.minecraft.world.level.chunk.LevelChunk m_7131_(int x, int z) { throw new UnsupportedOperationException(); }
    /** chunkMap (2.1.2) */ public final ChunkMap f_8325_ = null;
}
