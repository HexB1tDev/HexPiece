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
package com.hexhaki.piece.find;

import com.hexhaki.piece.FruitRanks.Rank;
import com.hexhaki.piece.server.FindsServer;
import com.hexhaki.piece.treasure.FoundItem;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** The Eternal Pose: its needle takes to the first island it is used on and never lets go of it again (server/FindsServer.sets). */
public final class EternalPoseItem extends FoundItem {
    public static final String ISLAND = "island";
    public static final String X = "x";
    public static final String Z = "z";

    public EternalPoseItem() {
        super(Rank.RARE);
    }

    @Override
    protected String kind() {
        return "Eternal Pose";
    }

    @Override
    protected String label() {
        return "a needle that never lets go";
    }

    /** Whether {@code stack} holds on to an island. */
    public static boolean set(ItemStack stack) {
        return stack.m_41783_() != null && stack.m_41783_().m_128441_(ISLAND);
    }

    @Override
    protected List<String> says() {
        return unset();
    }

    static List<String> unset() {
        return List.of("\u00a77Use it on an island: its needle points there for good", "\u00a77Steering for that island, the trade wind rises twice as fast");
    }

    static List<String> holds(String island) {
        return List.of("\u00a77It points to \u00a7f" + island + "\u00a77, for good", "\u00a77At your helm, steering for it, the trade wind rises twice as fast");
    }

    @Override
    public Component m_7626_(ItemStack stack) {
        Component name = super.m_7626_(stack);
        return set(stack) ? Component.m_237113_("").m_7220_(name).m_7220_(Component.m_237113_(this.rank.code + ": " + stack.m_41783_().m_128461_(ISLAND))) : name;
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        CompoundTag tag = stack.m_41783_();
        for (String line : set(stack) ? holds(tag.m_128461_(ISLAND)) : unset()) {
            lines.add(Component.m_237113_(line));
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack old, ItemStack now, boolean slotChanged) {
        return slotChanged;
    }

    @Override
    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (set(stack)) {
            return InteractionResultHolder.m_19098_(stack);
        }
        if (player instanceof ServerPlayer p) {
            FindsServer.sets(p, stack);
        }
        return InteractionResultHolder.m_19096_(stack);
    }
}
