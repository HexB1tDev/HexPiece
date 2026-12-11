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

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;

/**
 * 5.1.5: the apothecary table of a ship's furniture (fleet/Dockyard, behaviour "brewing"), brewing as Minecraft's brewing stand does
 * (BrewingStandBlockEntity.serverTick, 1.20.1 Forge, its recipes Forge's BrewingRecipeRegistry): three bottles (slots 0 to 2), the
 * ingredient (3) and blaze powder for its fire (4); ticked by her, saved with her; Minecraft's brewing menu shows it.
 */
public final class Still {
    /** How long one brew takes (ticks) and how many brews a blaze powder fires. */
    static final int BREW_TIME = 400;
    static final int FUEL_USES = 20;
    static final int[] BOTTLES = {0, 1, 2};

    public final Locker items = new Locker(5);
    public int brewTime;
    public int fuel;
    private net.minecraft.world.item.Item ingredient;

    /** Minecraft's brewing menu's view (ContainerData: brew time, fuel). */
    public final net.minecraft.world.inventory.ContainerData data = new net.minecraft.world.inventory.ContainerData() {
        @Override
        public int m_6413_(int index) {
            return index == 0 ? Still.this.brewTime : index == 1 ? Still.this.fuel : 0;
        }

        @Override
        public void m_8050_(int index, int value) {
            if (index == 0) {
                Still.this.brewTime = value;
            } else if (index == 1) {
                Still.this.fuel = value;
            }
        }

        @Override
        public int m_6499_() {
            return 2;
        }
    };

    NonNullList<ItemStack> list() {
        NonNullList<ItemStack> out = NonNullList.m_122780_(5, ItemStack.f_41583_);
        java.util.List<ItemStack> l = out;
        for (int i = 0; i < 5; i++) {
            l.set(i, this.items.m_8020_(i));
        }
        return out;
    }

    boolean brewable(NonNullList<ItemStack> list) {
        ItemStack ingredient = ((java.util.List<ItemStack>) list).get(3);
        return !ingredient.m_41619_() && BrewingRecipeRegistry.canBrew(list, ingredient, BOTTLES);
    }

    /** One tick (the server): its fire taken from blaze powder, its brew counted down and done. */
    public void tick() {
        ItemStack powder = this.items.m_8020_(4);
        if (this.fuel <= 0 && com.hexhaki.piece.server.ShipyardServer.matches(powder, "minecraft:blaze_powder")) {
            this.fuel = FUEL_USES;
            powder.m_41774_(1);
        }
        NonNullList<ItemStack> list = this.list();
        boolean brewable = this.brewable(list);
        ItemStack ingredient = this.items.m_8020_(3);
        if (this.brewTime > 0) {
            this.brewTime--;
            if (this.brewTime == 0 && brewable) {
                this.brew(list);
            } else if (!brewable || !ingredient.m_150930_(this.ingredient)) {
                this.brewTime = 0;
            }
        } else if (brewable && this.fuel > 0) {
            this.fuel--;
            this.brewTime = BREW_TIME;
            this.ingredient = ingredient.m_41720_();
        }
    }

    void brew(NonNullList<ItemStack> list) {
        java.util.List<ItemStack> l = list;
        ItemStack ingredient = l.get(3);
        BrewingRecipeRegistry.brewPotions(list, ingredient, BOTTLES);
        for (int i : BOTTLES) {
            this.items.m_6836_(i, l.get(i));
        }
        if (ingredient.hasCraftingRemainingItem()) {
            ItemStack left = ingredient.getCraftingRemainingItem();
            ingredient.m_41774_(1);
            this.items.m_6836_(3, ingredient.m_41619_() ? left : ingredient);
        } else {
            ingredient.m_41774_(1);
        }
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.m_128405_("brew", this.brewTime);
        tag.m_128405_("fuel", this.fuel);
        tag.m_128365_("items", FleetShip.saveBox(this.items));
        return tag;
    }

    public void load(CompoundTag tag) {
        this.brewTime = Math.max(0, Math.min(BREW_TIME, tag.m_128451_("brew")));
        this.fuel = Math.max(0, Math.min(FUEL_USES, tag.m_128451_("fuel")));
        FleetShip.loadBox(tag.m_128469_("items"), this.items);
        this.ingredient = this.items.m_8020_(3).m_41720_();
    }
}
