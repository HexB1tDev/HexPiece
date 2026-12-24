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
package com.hexhaki.piece.client.npc;

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.npc.Build;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.CivilianRules;
import com.hexhaki.piece.npc.FaceTable;
import com.hexhaki.piece.npc.SeaFighter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/** What one of the sea's people looks like to whoever draws them other than their own renderer does (client/cosy/CosyFx): never in swimwear. */
public final class CosyLook {
    private CosyLook() {
    }

    /** Their skin, in clothes of their own; null for anyone else. */
    public static ResourceLocation skin(LivingEntity body) {
        if (body instanceof Civilian civilian) {
            int look = Math.floorMod(civilian.look(), CivilianRules.LOOKS.length);
            return CivilianRenderer.OWN[look] != null && civilian.plain() ? CivilianRenderer.OWN[look] : CivilianRenderer.SKINS[look];
        }
        return body instanceof SeaFighter fighter ? SeaFighterRenderer.SKINS[side(fighter)][Math.floorMod(fighter.look(), SeaFighterRenderer.SKINS[0].length)] : null;
    }

    /** The same face, its eyes shut. */
    public static ResourceLocation shut(LivingEntity body) {
        if (body instanceof Civilian civilian) {
            return CivilianRenderer.CLOSED[Math.floorMod(civilian.look(), CivilianRenderer.CLOSED.length)];
        }
        return body instanceof SeaFighter fighter ? SeaFighterRenderer.CLOSED[side(fighter)][Math.floorMod(fighter.look(), SeaFighterRenderer.CLOSED[0].length)] : null;
    }

    /** Where their cheeks are (npc/FaceTable). */
    public static float[] cheeks(LivingEntity body) {
        if (body instanceof Civilian civilian) {
            return FaceTable.civilian(Math.floorMod(civilian.look(), CivilianRules.LOOKS.length));
        }
        return body instanceof SeaFighter fighter ? FaceTable.fighter(fighter.faction() == Faction.MARINE, fighter.look()) : FaceTable.PLAIN;
    }

    private static int side(SeaFighter fighter) {
        return fighter.faction() == Faction.MARINE ? 1 : 0;
    }

    public static Build build(LivingEntity body) {
        return OwnBody.of(body).build();
    }
}
