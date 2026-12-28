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

import com.hexhaki.piece.server.FindsTold;
import com.hexhaki.piece.FruitRanks.Rank;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * One of the sea's few: found in a hoard, never made. Its name stands in its rank's colour, and the whole sea hears of a legendary one or a
 * greater the first time it is in somebody's pack.
 */
public abstract class FoundItem extends Item {
    /** On a stack somebody has already been told of. */
    static final String TOLD = "found";
    /** How rare it is, or null for one that has no rank among the five. */
    public final Rank rank;

    /** Whether the whole sea hears of it: only of the legendary and the mythical, and of what stands outside the ranks. */
    public boolean heard() {
        return this.rank == null || this.rank.ordinal() >= Rank.LEGENDARY.ordinal();
    }

    protected FoundItem(Rank rank) {
        super(new Item.Properties().m_41487_(1));
        this.rank = rank;
    }

    /** What it is, over what it is called, when the sea hears of it. */
    protected abstract String kind();

    protected abstract String label();

    /** What is read under its name. */
    protected abstract List<String> says();

    @Override
    public Component m_7626_(ItemStack stack) {
        return Component.m_237113_(this.rank == null ? "" : this.rank.code).m_7220_(Component.m_237115_(this.m_5671_(stack)));
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        for (String line : this.says()) {
            lines.add(Component.m_237113_(line));
        }
    }

    @Override
    public void m_6883_(ItemStack stack, Level level, Entity holder, int slot, boolean held) {
        if (!level.f_46443_ && holder instanceof ServerPlayer p && !(stack.m_41783_() != null && stack.m_41783_().m_128471_(TOLD))) {
            told(stack);
            if (!p.m_150110_().f_35937_ && this.heard()) {
                FindsTold.found(p, this.kind(), this.label());
            }
        }
    }

    /** {@code stack}, which nobody is told of again. */
    public static ItemStack told(ItemStack stack) {
        CompoundTag tag = stack.m_41783_() == null ? new CompoundTag() : stack.m_41783_();
        tag.m_128379_(TOLD, true);
        stack.m_41751_(tag);
        return stack;
    }
}
