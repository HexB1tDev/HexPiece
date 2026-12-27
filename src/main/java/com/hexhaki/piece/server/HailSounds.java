/*
 * HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
 * Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
 *
 * HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
 * characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
 * material and claims no rights to it.
 * NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
 * See LICENSE, LEGAL.md and CREDITS.md.
 */
package com.hexhaki.piece.server;

import com.hexhaki.piece.fleet.FleetSounds;
import com.hexhaki.piece.npc.Child;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;

/** What is heard as somebody calls out land from a ship's deck, a woman, a man or a child: all over her. */
final class HailSounds {
    /** Three times a voice's sixteen blocks: from her stern to her bow, and down into her hold. */
    private static final float LOUD = 3.0F;

    private HailSounds() {
    }

    static void shout(Mob mob, ServerLevel level) {
        boolean small = mob instanceof Child && ShipFamily.young(mob);
        String name = small ? FleetSounds.LAND_CHILD : FamilyServer.female(mob) ? FleetSounds.LAND_WOMAN : FleetSounds.LAND_MAN;
        FleetSounds.at(level, mob.m_20185_(), mob.m_20188_(), mob.m_20189_(), name, LOUD, 0.96F + level.m_213780_().m_188501_() * 0.08F);
    }
}
