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
package com.hexhaki.piece.fleet;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 5.1.5: what a piece of a ship's furniture holds (a chest's, a locker's or a bookshelf's slots, a stove's input, fuel and result, a
 * brewing table's bottles), saved with her: usable only while its piece stands and one is aboard her near it ({@link #near}, set by
 * FleetShip), so a menu on it closes as soon as one walks off, she sinks or it is taken up.
 */
public class Locker extends SimpleContainer {
    /** Who may use it now (null: no one: its piece is gone). */
    public java.util.function.Predicate<Player> near;
    /** Told when its first slot takes a different thing (a stove starts its work afresh), or null. */
    public Runnable onInput;

    public Locker(int size) {
        super(size);
    }

    @Override
    public void m_6836_(int slot, ItemStack stack) {
        ItemStack was = this.m_8020_(slot);
        boolean same = !stack.m_41619_() && ItemStack.m_150942_(stack, was);
        super.m_6836_(slot, stack);
        if (slot == 0 && !same && this.onInput != null) {
            this.onInput.run();
        }
    }

    @Override
    public boolean m_6542_(Player player) {
        return this.near != null && this.near.test(player);
    }
}
