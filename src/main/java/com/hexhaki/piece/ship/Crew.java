package com.hexhaki.piece.ship;

/**
 * 4.4.4: one of the sea's people who follows someone (an ally sailing with a player, a child with its parent): aboard a ship with them
 * it walks her deck after them (ship/ShipCrowd), and catching up with them while they are aboard it comes aboard beside them instead of
 * being put at their feet in the world (it fell through her: the owner, "bring animals and npcs without bugs/glitches like them falling
 * through the ship or being teleported").
 */
public interface Crew {
    /** Whom it follows now, if anyone (null: no one). */
    net.minecraft.world.entity.Entity crewLeader();

    /**
     * 4.5.8: whom it fights now, if anyone (null: no one): aboard a ship with them it closes on them across her deck (ship/ShipCrowd;
     * its own path-finding cannot walk a ship). The sea's fighters keep their foe their own way, not as Minecraft's target.
     */
    default net.minecraft.world.entity.LivingEntity crewFoe() {
        return null;
    }
}
