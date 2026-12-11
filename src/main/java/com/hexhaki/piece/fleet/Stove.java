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

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * 5.1.5 (the owner: "We also need the item to be like furnaces to be placeable and craftable as well"): a stove of a ship's furniture
 * (fleet/Dockyard: the cast iron stove and the bread oven a furnace, the galley range a smoker, the brass foundry a blast furnace),
 * cooking as Minecraft's own furnaces do (AbstractFurnaceBlockEntity.serverTick, 1.20.1 Forge): its input, fuel and result (slots 0, 1,
 * 2), its fire and its work, ticked by her (FleetShip), saved with her; Minecraft's furnace menu shows it (server/FurnitureServer). The
 * experience of what it cooked is given out as it is taken from it.
 */
public final class Stove {
    public final String behavior;
    /** Its input, fuel and result, and who may still use them (FleetShip: aboard and near it). */
    public final Locker items = new Locker(3);
    public int litTime;
    public int litDuration;
    public int cookingProgress;
    /**
     * 5.5.7 (the owner's Progression list: Expertise's "Cooking"): how many times as fast it cooks (her captain's Expertise, set by
     * FleetShip each second while they are on the server; 1 otherwise), and the part of a tick's work carried over. Never saved.
     */
    public double speed = 1.0;
    private double work;
    public int cookingTotalTime;
    /** The experience its cooking has earned and not yet given out, and how many results there were when it was last looked at. */
    public float experience;
    private int resultsSeen;
    private boolean changed = true;

    /** Minecraft's furnace menu's view of its fire and work (ContainerData: lit time, lit duration, progress, total). */
    public final net.minecraft.world.inventory.ContainerData data = new net.minecraft.world.inventory.ContainerData() {
        @Override
        public int m_6413_(int index) {
            return switch (index) {
                case 0 -> Stove.this.litTime;
                case 1 -> Stove.this.litDuration;
                case 2 -> Stove.this.cookingProgress;
                case 3 -> Stove.this.cookingTotalTime;
                default -> 0;
            };
        }

        @Override
        public void m_8050_(int index, int value) {
            switch (index) {
                case 0 -> Stove.this.litTime = value;
                case 1 -> Stove.this.litDuration = value;
                case 2 -> Stove.this.cookingProgress = value;
                case 3 -> Stove.this.cookingTotalTime = value;
                default -> {
                }
            }
        }

        @Override
        public int m_6499_() {
            return 4;
        }
    };

    public Stove(String behavior) {
        this.behavior = behavior;
        this.items.onInput = () -> {
            this.cookingProgress = 0; // a new input starts its work afresh, as a furnace's does
            this.changed = true;
        };
    }

    public RecipeType<? extends AbstractCookingRecipe> recipeType() {
        return Dockyard.SMOKER.equals(this.behavior) ? RecipeType.f_44110_ : Dockyard.BLAST.equals(this.behavior) ? RecipeType.f_44109_
            : RecipeType.f_44108_;
    }

    public boolean lit() {
        return this.litTime > 0;
    }

    /** How long a fuel burns here (a smoker's and a blast furnace's fire burns twice as fast). */
    int burnDuration(ItemStack fuel) {
        if (fuel.m_41619_()) {
            return 0;
        }
        int t = net.minecraftforge.common.ForgeHooks.getBurnTime(fuel, this.recipeType());
        return Dockyard.FURNACE.equals(this.behavior) ? t : t / 2;
    }

    AbstractCookingRecipe recipe(Level level) {
        if (this.items.m_8020_(0).m_41619_()) {
            return null;
        }
        return level.m_7465_().m_44015_(this.recipeType(), this.items, level).orElse(null);
    }

    boolean canBurn(Level level, AbstractCookingRecipe recipe) {
        if (this.items.m_8020_(0).m_41619_() || recipe == null) {
            return false;
        }
        ItemStack result = recipe.m_5874_(this.items, level.m_9598_());
        if (result.m_41619_()) {
            return false;
        }
        ItemStack out = this.items.m_8020_(2);
        if (out.m_41619_()) {
            return true;
        }
        if (!ItemStack.m_41656_(out, result)) {
            return false;
        }
        int n = out.m_41613_() + result.m_41613_();
        return n <= Math.min(64, out.m_41741_()); // a furnace's slots hold 64 (Container.getMaxStackSize)
    }

    void burn(Level level, AbstractCookingRecipe recipe) {
        ItemStack input = this.items.m_8020_(0);
        ItemStack result = recipe.m_5874_(this.items, level.m_9598_());
        ItemStack out = this.items.m_8020_(2);
        if (out.m_41619_()) {
            this.items.m_6836_(2, result.m_41777_());
        } else if (ItemStack.m_41656_(out, result)) {
            out.m_41769_(result.m_41613_());
        }
        input.m_41774_(1);
        this.experience += recipe.m_43750_();
    }

    /** One tick of its fire and work (the server); true if it was lit or put out (her look changes). */
    public boolean tick(Level level) {
        boolean wasLit = this.lit();
        if (this.lit()) {
            this.litTime--;
        }
        ItemStack fuel = this.items.m_8020_(1);
        boolean input = !this.items.m_8020_(0).m_41619_();
        boolean hasFuel = !fuel.m_41619_();
        if (this.changed) {
            this.changed = false;
            AbstractCookingRecipe r = this.recipe(level);
            this.cookingTotalTime = r == null ? 200 : r.m_43753_();
        }
        if (this.lit() || hasFuel && input) {
            AbstractCookingRecipe recipe = input ? this.recipe(level) : null;
            if (!this.lit() && this.canBurn(level, recipe)) {
                this.litTime = this.burnDuration(fuel);
                this.litDuration = this.litTime;
                if (this.lit()) {
                    if (fuel.hasCraftingRemainingItem()) {
                        this.items.m_6836_(1, fuel.getCraftingRemainingItem());
                    } else if (hasFuel) {
                        ItemStack left = fuel.getCraftingRemainingItem();
                        fuel.m_41774_(1);
                        if (fuel.m_41619_()) {
                            this.items.m_6836_(1, left);
                        }
                    }
                }
            }
            if (this.lit() && this.canBurn(level, recipe)) {
                this.work += Math.max(1.0, this.speed);
                int steps = (int) this.work;
                this.work -= steps;
                this.cookingProgress += steps;
                if (this.cookingProgress >= this.cookingTotalTime) {
                    this.cookingProgress = 0;
                    this.burn(level, recipe);
                    AbstractCookingRecipe next = this.recipe(level);
                    this.cookingTotalTime = next == null ? 200 : next.m_43753_();
                }
            } else {
                this.cookingProgress = 0;
            }
        } else if (this.cookingProgress > 0) {
            this.cookingProgress = Math.max(0, Math.min(this.cookingTotalTime, this.cookingProgress - 2));
        }
        return wasLit != this.lit();
    }

    /**
     * The experience for the results taken since it was last looked at (their share of what it has earned, whole points, a part by
     * chance as a furnace gives it), or 0.
     */
    public int taken(java.util.Random random) {
        int now = this.items.m_8020_(2).m_41613_();
        int was = this.resultsSeen;
        this.resultsSeen = now;
        if (now >= was || was <= 0 || this.experience <= 0.0F) {
            return 0;
        }
        float share = this.experience * (was - now) / was;
        this.experience -= share;
        int whole = (int) Math.floor(share);
        float part = share - whole;
        return whole + (part > 0.0F && random.nextFloat() < part ? 1 : 0);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.m_128405_("lit", this.litTime);
        tag.m_128405_("lit_for", this.litDuration);
        tag.m_128405_("cooking", this.cookingProgress);
        tag.m_128405_("cook_time", this.cookingTotalTime);
        tag.m_128350_("xp", this.experience);
        tag.m_128365_("items", FleetShip.saveBox(this.items));
        return tag;
    }

    public void load(CompoundTag tag) {
        this.litTime = Math.max(0, tag.m_128451_("lit"));
        this.litDuration = Math.max(0, tag.m_128451_("lit_for"));
        this.cookingProgress = Math.max(0, tag.m_128451_("cooking"));
        this.cookingTotalTime = Math.max(0, tag.m_128451_("cook_time"));
        this.experience = Math.max(0.0F, tag.m_128457_("xp"));
        FleetShip.loadBox(tag.m_128469_("items"), this.items);
        this.resultsSeen = this.items.m_8020_(2).m_41613_();
        this.changed = true;
    }
}
