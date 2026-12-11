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

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.npc.SeaNpc;
import net.minecraft.world.entity.LivingEntity;

/** 2.1.1: which side an NPC sails for, for renown: its rank (0 grunt, 1 officer, 2 captain) if it is of {@code side}'s enemy, else -1. */
public final class NpcSides {
    private NpcSides() {
    }

    public static int rankIfEnemy(LivingEntity entity, Faction side) {
        if (entity instanceof SeaNpc npc && npc.faction() == side.enemy()) {
            return npc.seaRank(); // 4.5.3: its rank in the players' tables
        }
        return -1;
    }
}
