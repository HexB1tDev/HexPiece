package com.hexhaki.piece.npc;

import net.minecraft.server.level.ServerLevel;

/**
 * 4.9.0 (the owner: "when Npcs spot enemies on the coast (If the cannons are lined up they'll go up to it and fire). if the cannons
 * cannot hit, they'll each jump in the water, and instantly spawn a small minecraft boat and head to shore"): what a side's ship
 * (ship/NpcShips) has a fighter of her crew do: walk to her cannon and fire it, or leap overboard and row ashore. Driven from the
 * fighter's own brain each tick ({@link SeaFighter#orders}); while it returns true the brain rests.
 */
public interface CrewOrders {
    boolean drive(SeaFighter fighter, ServerLevel level, long now);
}
