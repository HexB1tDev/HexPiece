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
package com.hexhaki.piece.ancient;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** An ancient cannon (ancient/AncientGun) in the hand: used on a gun of a ship it is set into it (server/AncientServer). It is found, never made. */
public final class AncientCannonItem extends Item {
    /** On a stack somebody has already been told of. */
    static final String TOLD = "found";
    public final AncientGun gun;

    public AncientCannonItem(AncientGun gun) {
        super(new Item.Properties().m_41487_(1));
        this.gun = gun;
    }

    @Override
    public Component m_7626_(ItemStack stack) {
        return Component.m_237113_(this.gun.rank.code).m_7220_(Component.m_237115_(this.m_5671_(stack)));
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        for (String line : lines(this.gun)) {
            lines.add(Component.m_237113_(line));
        }
    }

    /** What is read under its name. */
    static List<String> lines(AncientGun gun) {
        String what = switch (gun) {
            case PLUTON -> "\u00a77A beam that follows the gun and burns through all in its way";
            case GAON -> "\u00a77One roar of pressed air that throws whole ships back";
            case FROST -> "\u00a77A beam of cold that holds a ship where she lies";
        };
        return List.of(what, "\u00a77Reaches \u00a7f" + (int) gun.reach + "\u00a77 blocks, ready again after \u00a7f" + Math.round(gun.recharge / 20.0) + "\u00a77 seconds",
            "\u00a78Use it on a gun of your ship to set it in; it needs no cannonballs.", "\u00a78Sneak and use the gun with empty hands to take it off.",
            "\u00a78Nobody alive can make one.");
    }

    /** In a pack for the first time: the whole sea hears of it, once. */
    @Override
    public void m_6883_(ItemStack stack, Level level, Entity holder, int slot, boolean held) {
        if (!level.f_46443_ && holder instanceof net.minecraft.server.level.ServerPlayer p && !(stack.m_41783_() != null && stack.m_41783_().m_128471_(TOLD))) {
            told(stack);
            if (!p.m_150110_().f_35937_) {
                com.hexhaki.piece.server.AncientServer.found(p, this.gun);
            }
        }
    }

    /** One taken off a ship again: nobody is told of it twice. */
    public static ItemStack back(Item item) {
        ItemStack stack = new ItemStack(item, 1);
        told(stack);
        return stack;
    }

    private static void told(ItemStack stack) {
        net.minecraft.nbt.CompoundTag tag = stack.m_41783_() == null ? new net.minecraft.nbt.CompoundTag() : stack.m_41783_();
        tag.m_128379_(TOLD, true);
        stack.m_41751_(tag);
    }
}
