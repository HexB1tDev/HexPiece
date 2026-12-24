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
package com.hexhaki.piece.npc;

import com.hexhaki.piece.family.ChildRules;
import com.hexhaki.piece.fleet.Decks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

/** Keeping by a player's side: a child after its parent, a partner after theirs, told to follow. Aboard a ship her own graph walks them (fleet). */
final class Heels {
    private Heels() {
    }

    /** One tick of it: after them, faster the further off; far behind, straight to them (once they stand somewhere one can stand). */
    static void step(Mob mob, PathPace pace, ServerPlayer player, long now) {
        double distance = Math.sqrt(player.m_20280_(mob));
        if (distance > ChildRules.CATCH_UP) {
            if (player.m_20096_() || Decks.aboard(player) != null) {
                mob.m_6021_(player.m_20185_() + (mob.m_217043_().m_188500_() - 0.5) * 2.0, player.m_20186_(),
                    player.m_20189_() + (mob.m_217043_().m_188500_() - 0.5) * 2.0);
            }
            mob.m_21573_().m_26573_();
        } else if (distance > ChildRules.NEAR) {
            pace.chase(mob, player, distance > 8.0 ? 1.3 : 1.0, now, 10);
        } else {
            mob.m_21573_().m_26573_();
        }
    }
}
