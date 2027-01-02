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
package com.hexhaki.piece;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;

/**
 * 5.6.6 (the owner's Progression list, "also for last": "Fruits / Movement is only disabled if the player is FULLY submerged in water not
 * just touching it"): the sea takes a fruit's eater only once they are under it, their eyes in the water (the game's own "under water"),
 * never while they only wade or swim on top. Every place the sea's weakness is decided asks here:
 * <ul>
 * <li>the original's FruitServer.inSea (PiecePatch's VIRTUAL_REDIRECTS: server/PikaMoves.inWater), and with it everything that asks it:
 * the original's sinking, slowness and weakness and its moves cancelled, and HexPiece's own fruits (the Phoenix and the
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

    /** Whether {@code body} wears the sea's own stone on its wrists (server/Seastone: the Seastone Cuffs). */
    public static boolean cuffed(Entity body) {
        return body instanceof net.minecraft.world.entity.LivingEntity living && living.m_21023_(PieceEffects.SEASTONE.get());
    }

    /** Whether the darkness of the Yami Yami no Mi holds {@code body} (server/DarkHeld). */
    public static boolean dark(Entity body) {
        return body instanceof net.minecraft.world.entity.LivingEntity living && living.m_21023_(PieceEffects.DARK_HELD.get());
    }

    /** Whether {@code body}'s fruit is taken from it on dry land: by the sea's own stone, or by the darkness. */
    public static boolean bound(Entity body) {
        return cuffed(body) || dark(body);
    }

    /** Whether {@code body}'s fruit is taken from it: under water, in the sea's own stone, or in the darkness. */
    public static boolean taken(Entity body) {
        return under(body) || bound(body);
    }
}
