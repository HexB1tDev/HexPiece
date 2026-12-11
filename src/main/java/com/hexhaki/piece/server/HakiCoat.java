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

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;

/**
 * 4.8.3 (the owner: "whenever [Haki] coating is activated and you're holding a weapon, no animation should be played ... Just the
 * movement ... shouldn't play. Just you're gonna be able to see the weapon turning into [Haki]"): HakiServerController.toggleArmament's
 * {@code animate(player, "armament_activate", 4)} comes here (patch/PiecePatch.armamentClip): with a weapon in the main hand (a katana,
 * Yoru, Gryphon or the mace, a gun, the game's swords and axes) no clip is played (the blade's own coat still shows as it blackens);
 * bare-handed the original's.
 */
public final class HakiCoat {
    private HakiCoat() {
    }

    public static void clip(ServerPlayer player, String name, int fade) {
        if (armed(player.m_21205_().m_41720_())) {
            return;
        }
        com.hexhaki.gameplay.HakiServerController.animate(player, name, fade);
    }

    /** True for an item the owner counts a weapon. */
    static boolean armed(Item item) {
        return item instanceof com.hexhaki.piece.sword.KatanaItem || item instanceof com.hexhaki.piece.gun.GunItem || item instanceof SwordItem
            || item instanceof AxeItem;
    }
}
