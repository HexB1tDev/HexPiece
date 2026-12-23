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
package com.hexhaki.piece.treasure;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * The Magical Root ({@code hexhaki:magical_root}): eaten, it tears the Devil Fruit out of its eater (server/RootServer), and the fruit is
 * the world's to find again (treasure/FruitLedger). Rare: found in the chests of sunk ships, of buried treasure and of the legendary
 * beasts ({@link TreasureRules#root}). Eaten at any hunger, but only by someone with a fruit to lose.
 */
public final class MagicalRootItem extends Item {
    public static final String ID = "magical_root";
    /** How many are carried in one slot. */
    static final int STACK = 16;

    public MagicalRootItem() {
        super(new Item.Properties().m_41487_(STACK).m_41497_(Rarity.EPIC)
            .m_41489_(new FoodProperties.Builder().m_38760_(4).m_38758_(0.3F).m_38765_().m_38767_()));
    }

    /** A bite: refused, the root kept, by someone with no Devil Fruit in them. */
    @Override
    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        if (!com.hexhaki.piece.server.RootServer.rooted(player)) {
            if (player instanceof ServerPlayer server) {
                com.hexhaki.piece.server.RootServer.nothing(server);
            }
            return InteractionResultHolder.m_19100_(player.m_21120_(hand));
        }
        return super.m_7203_(level, player, hand);
    }

    @Override
    public ItemStack m_5922_(ItemStack stack, Level level, LivingEntity eater) {
        ItemStack rest = super.m_5922_(stack, level, eater);
        if (eater instanceof ServerPlayer player) {
            com.hexhaki.piece.server.RootServer.uproot(player);
        }
        return rest;
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        for (String line : TOOLTIP) {
            lines.add(Component.m_237113_(line));
        }
    }

    static final String[] TOOLTIP = {"§7Eaten, it tears the Devil Fruit out of the body.", "§7The fruit returns to the world, for a treasure map to find.",
        "§8Rare: in the chests of sunk ships, buried treasure", "§8and legendary beasts, likelier the finer the chest"};
}
