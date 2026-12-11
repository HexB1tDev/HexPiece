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
 * 5.4.9 (the owner's item 9: "a ladder or something to climb into the ship ... if he's a fruit user, like getting into the ship is going
 * to be really frustrating ... a rope that it serves as the grappling hook only for the ship ... like the harpoon for the catching
 * crates"): the boarding hook (hexhaki:fleet_boarding_hook), a forged iron grapnel on a hemp rope. A right-click throws it at a ship
 * (fleet/BoardingHook); biting into her, it draws its thrower up over her rail onto her deck (fleet/Boarding); a right-click with it out
 * draws it back. Only ships hold it. Each boarding wears it by one ({@link Boarding#USES} in all). Crafted from four iron ingots and a
 * string (data/hexhaki/recipes/fleet_boarding_hook.json).
 */
public final class BoardingHookItem extends Item {
    public static final String ID = "fleet_boarding_hook";

    public BoardingHookItem() {
        super(new Item.Properties().m_41503_(Boarding.USES));
    }

    @Override
    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (level instanceof ServerLevel server) {
            BoardingHook out = BoardingHook.of(player);
            if (out != null) {
                out.drawBack(player);
            } else {
                BoardingHook.cast(server, player);
            }
        }
        return InteractionResultHolder.m_19092_(stack, level.f_46443_);
    }

    /** The hook {@code player} holds wears by one boarding (it breaks at its last). */
    static void wear(Player player) {
        InteractionHand hand = BoardingHook.hand(player);
        if (hand != null && !player.m_150110_().f_35937_) {
            player.m_21120_(hand).m_41622_(1, player, p -> p.m_21190_(hand));
        }
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.m_237113_("§7Right-click to throw it at a ship's side or deck."));
        lines.add(Component.m_237113_("§7It bites and draws you up over her rail onto her deck."));
        lines.add(Component.m_237113_("§8Only a ship holds it. Right-click again to draw it back."));
    }
}
