package com.hexhaki.piece;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;

/**
 * 5.6.6 (the owner's Progression list, "also for last": "Fruits / Movement is only disabled if the player is FULLY submerged in water not
 * just touching it"): the sea takes a fruit's eater only once they are under it, their eyes in the water (the game's own "under water"),
 * never while they only wade or swim on top. Every place the sea's weakness is decided asks here:
 * <ul>
 * <li>the original's FruitServer.inSea (PiecePatch's VIRTUAL_REDIRECTS: server/PikaMoves.inWater), and with it everything that asks it:
 * the original's sinking, slowness and weakness and its moves cancelled, and HexPiece's own fruits (the Phoenix, the Itsumade and the
 * Dragon forms taken by the sea, Soru, Napoleon, Ikoku, the Block Homie);</li>
 * <li>the fruits' own movement that refused water: the Ito Sky Road (its start and its end, server/ItoMoves and client/FruitKeyN), the
 * Phoenix taking wing (client/FruitKeyN) and Gear Five's air jumps (client/gear/NikaJumpClient).</li>
 * </ul>
 * Landing in water still ends a fall, a glide or a press as landing on the ground does (those are not the sea's weakness).
 */
public final class FruitSea {
    private FruitSea() {
    }

    /** True once {@code body} is fully under water (its eyes in it). */
    public static boolean under(Entity body) {
        return body.m_204029_(FluidTags.f_13131_);
    }
}
