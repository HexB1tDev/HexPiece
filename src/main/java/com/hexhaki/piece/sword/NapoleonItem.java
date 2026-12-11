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
package com.hexhaki.piece.sword;

import com.hexhaki.piece.soru.NapoleonRules;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.fml.DistExecutor;

/**
 * 5.3.2: Napoleon, the living hat (the Soru Soru no Mi; the owner's spec: "Napoleon must function as an actual wearable headpiece
 * ... Can be dyed using all 16 vanilla Minecraft dyes. Only the originally pink sections change color ... Preserve Napoleon's item
 * identity and dye information when switching between forms. Prevent item duplication through transformations or equipment
 * manipulation"). One item, one stack, whatever he is: his form ({@link NapoleonRules}: the hat, the X's transformation, the blade, the
 * X again) is written on the stack with when it began, so the same stack moves between the head and the hand and nothing is ever made
 * or lost by turning him. Written on him too: whose he is and which Napoleon of theirs he is (server/NapoleonServer: a fruit eater has
 * one; a copy left behind when X calls a new one is dead and goes wherever it is next found).
 * <ul>
 *   <li>Worn: Forge asks every item where it is worn ({@link #getEquipmentSlot}): the hat goes in the head slot (shift-click, the armour
 *       slot or X); his blade and the forms between never.</li>
 *   <li>Dyed: the game's own armour-dye recipe dyes anything that is a {@link DyeableLeatherItem}, writing the colour as it does a
 *       leather cap's (display.color), the stack copied whole (his form, owner and number kept). Only his pink takes it
 *       (soru/SoruArt's dye parts); without a colour he is the owner's raspberry.</li>
 *   <li>A blade only while his blade is out ({@link #blade}): the Kanabo's whole system (server/SwordServer) fights with him then and
 *       never sees the hat.</li>
 * </ul>
 * Drawn everywhere by client/sword/NapoleonItemRenderer (on the head, in the hand, in the inventory, on the ground): the owner's 3D
 * models, never a flat icon.
 */
public final class NapoleonItem extends KatanaItem implements DyeableLeatherItem {
    /** The stack's own data: whose he is, which of theirs, his form and since when (the server's clock). */
    public static final String TAG = "HexPieceNapoleon";
    static final String OWNER = "Owner";
    static final String ID = "Id";
    static final String FORM = "Form";
    static final String AT = "At";

    public NapoleonItem() {
        super(Katana.NAPOLEON, new Item.Properties().m_41487_(1).m_41497_(Rarity.EPIC));
    }

    /** Whether {@code stack} is a Napoleon. */
    public static boolean is(ItemStack stack) {
        return stack != null && !stack.m_41619_() && stack.m_41720_() instanceof NapoleonItem;
    }

    static CompoundTag data(ItemStack stack) {
        CompoundTag tag = stack.m_41783_();
        return tag == null || !tag.m_128441_(TAG) ? null : tag.m_128469_(TAG);
    }

    /** His form ({@link NapoleonRules#HAT} for a stack with nothing written on it). */
    public static int form(ItemStack stack) {
        CompoundTag data = is(stack) ? data(stack) : null;
        return data == null ? NapoleonRules.HAT : data.m_128451_(FORM);
    }

    /** When his form began (the server's game time). */
    public static long at(ItemStack stack) {
        CompoundTag data = is(stack) ? data(stack) : null;
        return data == null ? 0L : data.m_128454_(AT);
    }

    /** Whose he is, or null. */
    public static UUID owner(ItemStack stack) {
        CompoundTag data = is(stack) ? data(stack) : null;
        return data != null && data.m_128403_(OWNER) ? data.m_128342_(OWNER) : null;
    }

    /** Which of his owner's Napoleons he is (0 for none). */
    public static long id(ItemStack stack) {
        CompoundTag data = is(stack) ? data(stack) : null;
        return data == null ? 0L : data.m_128454_(ID);
    }

    /** His dye (RGB), or -1 for the owner's own raspberry: the colour the armour-dye recipe wrote, where it writes a leather cap's. */
    public static int dye(ItemStack stack) {
        CompoundTag tag = is(stack) ? stack.m_41783_() : null;
        if (tag == null || !tag.m_128441_("display")) {
            return -1;
        }
        CompoundTag display = tag.m_128469_("display");
        return display.m_128441_("color") ? display.m_128451_("color") & 0xFFFFFF : -1;
    }

    /** {@code stack} turned into {@code form} at {@code at} (the same stack: nothing made, nothing lost). */
    public static void form(ItemStack stack, int form, long at) {
        CompoundTag data = data(stack);
        if (data == null) {
            return;
        }
        data.m_128405_(FORM, form);
        data.m_128356_(AT, at);
        commit(stack, data);
    }

    /** A new Napoleon of {@code owner}'s: their {@code id}th, a hat, dyed {@code dye} (-1 none). */
    public static void stamp(ItemStack stack, UUID owner, long id, int dye) {
        CompoundTag data = new CompoundTag();
        data.m_128362_(OWNER, owner);
        data.m_128356_(ID, id);
        data.m_128405_(FORM, NapoleonRules.HAT);
        data.m_128356_(AT, 0L);
        commit(stack, data);
        if (dye >= 0) {
            CompoundTag display = new CompoundTag();
            display.m_128405_("color", dye & 0xFFFFFF);
            stack.m_41783_().m_128365_("display", display);
        }
    }

    static void commit(ItemStack stack, CompoundTag data) {
        CompoundTag tag = stack.m_41783_();
        if (tag == null) {
            tag = new CompoundTag();
            stack.m_41751_(tag);
        }
        tag.m_128365_(TAG, data);
    }

    /** A blade only while his blade is out: the hat, and the X's forms between, are no weapon. */
    @Override
    protected Katana blade(ItemStack stack) {
        return form(stack) == NapoleonRules.BLADE ? Katana.NAPOLEON : null;
    }

    /** Forge's (IForgeItem): Q never throws him (the owner: "it is NOT a droppable item"; server/NapoleonServer keeps him from the
     *  ground and from every container). */
    @Override
    public boolean onDroppedByPlayer(ItemStack item, Player player) {
        return false;
    }

    /** A shulker box's slots and a bundle never take him (the owner: "or storeable"). */
    @Override
    public boolean m_142095_() {
        return false;
    }

    /** Forge's (IForgeItem): his form changing in the hand (the X writes it on him) is no new item: the first-person hand never dips as
     *  if he were put away and taken out; another slot or another item still does. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !is(oldStack) || !is(newStack) || id(oldStack) != id(newStack);
    }

    /** Forge's (IForgeItem): worn on the head as a hat, nowhere as anything else. */
    @Override
    public EquipmentSlot getEquipmentSlot(ItemStack stack) {
        return form(stack) == NapoleonRules.HAT ? EquipmentSlot.HEAD : null;
    }

    /** 5.3.7 (the owner: "a better name, better looking name"): his name in his own gold. */
    @Override
    public Component m_7626_(ItemStack stack) {
        return Component.m_237115_(this.m_5671_(stack)).m_130938_(style -> style.m_178520_(GOLD));
    }

    /** 5.3.7 (the owner: "describe as a sentient hat ... It doesn't need any explanation of the abilities ... The player will already know
     *  what to do"): who he is, his blade's numbers when it is out, nothing about what to press. */
    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.m_237113_("Sentient Bicorne  ·  Soru Soru no Mi").m_130938_(style -> style.m_178520_(GOLD)));
        if (form(stack) == NapoleonRules.BLADE) {
            lines.add(Component.m_237113_(Katana.NAPOLEON.kindLine()).m_130938_(style -> style.m_178520_(GOLD)));
            lines.add(Component.m_237113_(String.format(java.util.Locale.ROOT, "Edge x%.2f  ·  Reach %+.1f", Katana.NAPOLEON.edge(),
                Katana.NAPOLEON.reach())).m_130940_(ChatFormatting.GRAY));
        }
        for (String line : wrap(Katana.NAPOLEON.description(), WRAP)) {
            lines.add(Component.m_237113_(line).m_130944_(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
    }

    /** His gold (his name, his first lines). */
    static final int GOLD = 0xE0B860;

    /** His renderer, on a client only (Forge calls this from the constructor there). */
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.sword.NapoleonItemRenderer.register(consumer));
    }
}
