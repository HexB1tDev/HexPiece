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
package com.hexhaki.piece.jewel;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * One of the ten named treasures (jewel/Trove): its name in a colour of its own, what it does, whom it was taken from and who found it. Used, it goes
 * on (server/TroveServer). Lying about it cannot burn or be blown up, and it lies there for an hour.
 */
public final class TroveItem extends Item {
    /** In its tag: nobody has found it yet (it lies in the chest of whoever won it); and whoever did. */
    public static final String FRESH = "Fresh";
    public static final String FINDER = "Finder";
    private static final int LIES = 72_000;

    public final Trove trove;

    public TroveItem(Trove trove) {
        super(new Item.Properties().m_41487_(1).m_41486_());
        this.trove = trove;
    }

    /** The treasure {@code stack} is, or null. */
    public static Trove of(ItemStack stack) {
        return stack.m_41720_() instanceof TroveItem item ? item.trove : null;
    }

    @Override
    public Component m_7626_(ItemStack stack) {
        return Component.m_237115_(this.m_5671_(stack)).m_130938_(style -> style.m_178520_(this.trove.colour));
    }

    @Override
    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (player instanceof ServerPlayer p) {
            com.hexhaki.piece.server.TroveServer.wear(p, stack);
            return InteractionResultHolder.m_19096_(p.m_21120_(hand));
        }
        return InteractionResultHolder.m_19096_(stack);
    }

    @Override
    public void m_6883_(ItemStack stack, Level level, Entity holder, int slot, boolean held) {
        CompoundTag tag = stack.m_41783_();
        if (tag != null && tag.m_128471_(FRESH) && holder instanceof ServerPlayer p) {
            com.hexhaki.piece.server.TroveServer.finds(p, stack);
        }
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.m_237113_("\u00a77Taken from " + this.trove.from));
        lines.add(Component.m_237113_("\u00a7e" + this.trove.perk));
        CompoundTag tag = stack.m_41783_();
        String finder = tag == null ? "" : tag.m_128461_(FINDER);
        if (!finder.isEmpty()) {
            lines.add(Component.m_237113_("\u00a77Found by \u00a7f" + finder));
        }
        lines.add(Component.m_237113_("\u00a78Use it to wear it, one treasure at a time. Worn, it stays on you when you fall."));
        lines.add(Component.m_237113_("\u00a78A town's jeweler gives \u00a76" + com.hexhaki.piece.hexes.HexRules.say(Trove.WORTH) + "\u00a78 for it."));
    }

    @Override
    public boolean m_41386_(DamageSource source) {
        return false;
    }

    @Override
    public int getEntityLifespan(ItemStack stack, Level level) {
        return LIES;
    }
}
