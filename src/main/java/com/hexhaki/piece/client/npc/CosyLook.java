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
import com.hexhaki.piece.npc.Bathes;
import com.hexhaki.piece.npc.Build;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.CivilianRules;
import com.hexhaki.piece.npc.FaceTable;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.Swim;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/**
 * What one of the sea's people looks like to whoever draws them other than their own renderer does (client/cosy): in bed in clothes of their own
 * ({@link #skin}), anywhere else in what they go in now ({@link #worn}, {@link #swimwear}), carried off a towel as they lay on it.
 */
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

    /** Their skin in what they go in now: {@link #skin}, or the same person's under swimwear; null for anyone else. */
    public static ResourceLocation worn(LivingEntity body) {
        ResourceLocation clothed = skin(body);
        if (clothed == null || !(body instanceof Bathes bathes) || bathes.swimwear() == 0) {
            return clothed;
        }
        return body instanceof Civilian civilian ? SwimWear.skin(bathes, clothed, "civilian", Math.floorMod(civilian.look(), CivilianRules.LOOKS.length))
            : SwimWear.skin(bathes, clothed, side((SeaFighter) body) == 1 ? "marine" : "pirate",
                Math.floorMod(((SeaFighter) body).look(), SeaFighterRenderer.SKINS[0].length));
    }

    /** The swimwear they have on, to be drawn over {@link #worn} in {@link #swimColour}; null: none. */
    public static ResourceLocation swimwear(LivingEntity body) {
        return body instanceof Bathes bathes && bathes.swimwear() != 0 ? SwimWear.sheet(bathes.swimwear()) : null;
    }

    public static int swimColour(LivingEntity body) {
        return body instanceof Bathes bathes ? Swim.colour(bathes.swimwear()) : 0xFFFFFF;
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

    /** Whether they are a woman, by the look they were born with. */
    public static boolean woman(LivingEntity body) {
        return OwnBody.of(body).woman();
    }

    public static Build build(LivingEntity body) {
        return OwnBody.of(body).build();
    }
}
