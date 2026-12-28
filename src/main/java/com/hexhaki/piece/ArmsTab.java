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

import com.hexhaki.piece.sword.Katana;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** The weapons' and the armour's one creative tab: its icon is a blade, then a coat, and back, a moment each. */
final class ArmsTab extends CreativeModeTab {
    /** How long each is shown (milliseconds). */
    private static final long SHOWN = 1500L;
    private ItemStack[] icons;

    ArmsTab(CreativeModeTab.Builder builder) {
        super(builder);
    }

    @Override
    public ItemStack m_40787_() {
        if (this.icons == null) {
            this.icons = new ItemStack[] {PieceItems.stack(Katana.OBSIDIAN_ECLIPSE), new ItemStack(PieceItems.GRAND_FLEET.values().iterator().next().get(), 1)};
        }
        return this.icons[(int) (System.currentTimeMillis() / SHOWN % this.icons.length)];
    }
}
