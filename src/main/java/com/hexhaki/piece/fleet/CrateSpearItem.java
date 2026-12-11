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

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 5.4.3 (the owner's sea exploration list, item 8: "an item that is like a spear ... that acts like a fishing rod, sort of. But like you
 * can grab these crates and they are transferred to your inventory"): the crate spear (hexhaki:fleet_crate_spear), cast and reeled like a
 * fishing rod. A right-click throws it on its line (fleet/CrateHook); it bites into a floating chest it strikes or lands beside
 * ({@link CrateHook#SNAG}); a right-click then reels the chest in to its thrower's inventory (fleet/FloatingCrate), or, with nothing
 * hooked, draws the spear back. Within reach a chest is speared at once. Each chest caught wears it by one ({@link #USES} in all).
 * Crafted from an iron ingot, two sticks and two string (data/hexhaki/recipes/fleet_crate_spear.json).
 */
public final class CrateSpearItem extends Item {
    public static final String ID = "fleet_crate_spear";
    /** The chests it brings in before it breaks. */
    public static final int USES = 64;

    public CrateSpearItem() {
        super(new Item.Properties().m_41503_(USES));
    }

    @Override
    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (level instanceof ServerLevel server) {
            CrateHook out = CrateHook.of(player);
            if (out != null) {
                out.pull(player, stack, hand);
            } else {
                CrateHook.cast(server, player);
            }
        }
        return InteractionResultHolder.m_19092_(stack, level.f_46443_);
    }

    /** The spear in {@code hand} wears by one chest (it breaks at its last): whether it broke. */
    static boolean wear(ItemStack spear, Player player, InteractionHand hand) {
        spear.m_41622_(1, player, p -> p.m_21190_(hand));
        return spear.m_41619_();
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.m_237113_("§7Right-click to throw it on its line at a sunk ship's floating chest."));
        lines.add(Component.m_237113_("§7Hooked: right-click to reel the chest into your inventory."));
        lines.add(Component.m_237113_("§8Within reach, right-click the chest to spear it at once."));
    }
}
