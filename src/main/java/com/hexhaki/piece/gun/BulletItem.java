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
package com.hexhaki.piece.gun;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * What every gun fires ({@code hexhaki:bullet}), a small lead ball: an iron ingot and gunpowder make eight. A shot takes one from anywhere in its owner's pack
 * (server/GunServer); with none left the gun only clicks. A creative player's guns need none, nor do those the sea's own people carry.
 */
public final class BulletItem extends Item {
    public static final String ID = "bullet";
    /** Its full name in a chest's list and in the shops. */
    public static final String ITEM = "hexhaki:" + ID;
    /** How many an ingot and its powder make (data/hexhaki/recipes/bullet.json). */
    public static final int MADE = 8;

    public BulletItem() {
        super(new Item.Properties());
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.m_237113_("\u00a77Every pistol and rifle fires them, one a shot."));
        lines.add(Component.m_237113_("\u00a78Made of an iron ingot and gunpowder, " + MADE + " at a time."));
    }

    /** How many {@code player} carries. */
    public static int carried(Player player) {
        Inventory pack = player.m_150109_();
        int n = 0;
        for (int i = 0; i < pack.m_6643_(); i++) {
            ItemStack stack = pack.m_8020_(i);
            n += stack.m_41720_() instanceof BulletItem ? stack.m_41613_() : 0;
        }
        return n;
    }

    /** One out of {@code player}'s pack; false if they carry none. */
    public static boolean spend(Player player) {
        Inventory pack = player.m_150109_();
        for (int i = 0; i < pack.m_6643_(); i++) {
            ItemStack stack = pack.m_8020_(i);
            if (!stack.m_41619_() && stack.m_41720_() instanceof BulletItem) {
                stack.m_41764_(stack.m_41613_() - 1);
                return true;
            }
        }
        return false;
    }
}
