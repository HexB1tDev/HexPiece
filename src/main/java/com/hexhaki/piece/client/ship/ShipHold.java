package com.hexhaki.piece.client.ship;

import com.hexhaki.piece.ship.ShipDry;
import com.hexhaki.piece.ship.ShipEntity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 4.3.9: her hold dry on this client (ship/ShipDry: the owner, of 4.3.8's underwater view in a hold: "fucking fix it"). The world's sea
 * stands where she floats (she is not in the world), so on this client only, every water block her hull keeps dry is taken out while
 * she is there and put back when she has gone: from her hold no sea surface cuts through it, no underwater fog, overlay, bubbles or
 * sounds (the game sees air at one's eyes). The server's world is never touched (her riders' breath there: ship/ShipServer.breathe).
 */
public final class ShipHold {
    private ShipHold() {
    }

    /** How far from one's self ships keep their holds dry on this client (blocks). */
    static final double NEAR = 96.0;
    /** The water taken out on this client, by place: what was there (put back when she has gone). */
    static final Map<Long, BlockState> TAKEN = new HashMap<>();
    static ClientLevel takenIn;

    /**
     * Every block of sea this client took out put back now (where it is still the air this client made): a ship is docking, and the world's
     * own changes come right after (her blocks, her drained hold); ships still sailing take theirs out again at the next tick.
     */
    static void putBack() {
        if (takenIn == null) {
            return;
        }
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (Map.Entry<Long, BlockState> t : TAKEN.entrySet()) {
            at.m_122188_(t.getKey());
            if (takenIn.m_8055_(at).m_60795_()) {
                takenIn.m_7731_(at, t.getValue(), 2 | 16);
            }
        }
        TAKEN.clear();
    }

    /** Each tick, after the ships' states are taken: the water under every near ship's hull out, the water she has left put back. */
    static void tick(LocalPlayer player, ClientLevel level) {
        if (takenIn != level) {
            TAKEN.clear(); // a new world: nothing of the old one to put back
            takenIn = level;
        }
        double seaY = level.m_5736_() - 1 + 8.0 / 9.0;
        Set<Long> wanted = new HashSet<>();
        for (Entity e : level.m_45976_(ShipEntity.class, player.m_20191_().m_82400_(NEAR))) {
            ShipEntity ship = (ShipEntity) e;
            if (ship.grid == null || ship.physics == null || !ship.stateKnown || ship.docking) {
                continue;
            }
            // 4.5.7: a closed hold no one sees into keeps the world's sea (no rebuilt world and light each tick as she sails), unless
            // one's own eyes are in it
            boolean[] hidden = ShipMesh.of(ship).hidden;
            double[] eye = new double[3];
            ship.physics.toLocal(player.m_20185_(), player.m_20186_() + player.m_20192_(), player.m_20189_(), eye);
            int ex = (int) Math.floor(eye[0]);
            int ey = (int) Math.floor(eye[1]);
            int ez = (int) Math.floor(eye[2]);
            if (ship.grid.inside(ex, ey, ez) && ship.grid.index(ex, ey, ez) < hidden.length && hidden[ship.grid.index(ex, ey, ez)]) {
                hidden = null;
            }
            ShipDry.cover(ship.physics, seaY, hidden, (x, y, z) -> wanted.add(BlockPos.m_121882_(x, y, z)));
        }
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        // put back what she has left (only where it is still the air this client made)
        TAKEN.entrySet().removeIf(t -> {
            if (wanted.contains(t.getKey())) {
                return false;
            }
            at.m_122188_(t.getKey());
            if (level.m_8055_(at).m_60795_()) {
                level.m_7731_(at, t.getValue(), 2 | 16);
            }
            return true;
        });
        // take out the water she now holds dry
        for (long p : wanted) {
            at.m_122188_(p);
            BlockState there = level.m_8055_(at);
            if (there.m_60734_() == Blocks.f_49990_) {
                if (!TAKEN.containsKey(p)) {
                    TAKEN.put(p, there);
                }
                level.m_7731_(at, Blocks.f_50016_.m_49966_(), 2 | 16);
            }
        }
    }
}
