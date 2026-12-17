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
package com.hexhaki.piece.cooking;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * One of HexPiece's Sea Living items (hexhaki:sl_&lt;id&gt;, its icon the pack's own: textures/item/sea_living/sl_&lt;id&gt;.png), as its table
 * says (cooking/Seafood): a food eaten for its hunger and saturation (a rice ball or a piece of sushi eaten quickly, as dried kelp is;
 * a bowl's dish gives its bowl back, as a stew does, and stacks to {@link #BOWLS}), or a kitchen or tailoring material that is no food.
 * Its tooltip names its chapter and where it comes from.
 */
public final class SeafoodItem extends Item {
    /** How many bowl foods stack (Minecraft's stews: one; a sixteen saves the inventory and still gives every bowl back). */
    public static final int BOWLS = 16;
    /** A pufferfish's poison and hunger (ticks, strength), as Minecraft's own pufferfish. */
    static final int POISON_TICKS = 1200;
    static final int POISON_LEVEL = 1;
    static final int HUNGER_TICKS = 300;
    static final int HUNGER_LEVEL = 2;

    public final Seafood.Food food;

    public SeafoodItem(Seafood.Food food) {
        super(properties(food));
        this.food = food;
    }

    static Item.Properties properties(Seafood.Food food) {
        if (!food.edible()) {
            return new Item.Properties().m_41487_(Math.max(1, Math.min(64, food.stack())));
        }
        FoodProperties.Builder builder = new FoodProperties.Builder().m_38760_(food.hunger()).m_38758_(food.saturation());
        if (food.snack()) {
            builder = builder.m_38766_();
        }
        if (food.poison()) {
            builder = builder.m_38762_(new MobEffectInstance(MobEffects.f_19614_, POISON_TICKS, POISON_LEVEL, false, true, true), 1.0F)
                .m_38762_(new MobEffectInstance(MobEffects.f_19612_, HUNGER_TICKS, HUNGER_LEVEL, false, true, true), 1.0F);
        }
        Item.Properties properties = new Item.Properties().m_41489_(builder.m_38767_());
        return properties.m_41487_(food.bowl() ? BOWLS : Math.max(1, Math.min(64, food.stack())));
    }

    /** Eaten: as any food; a bowl food's bowl back in the hand (the last one) or the inventory (dropped if it is full). */
    @Override
    public ItemStack m_5922_(ItemStack stack, Level level, LivingEntity eater) {
        ItemStack rest = super.m_5922_(stack, level, eater);
        if (!this.food.bowl() || !(eater instanceof Player player) || player.m_150110_().f_35937_) {
            return rest;
        }
        Item bowl = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft", "bowl"));
        if (bowl == null) {
            return rest;
        }
        if (rest.m_41619_()) {
            return new ItemStack(bowl, 1);
        }
        if (!level.f_46443_) {
            ItemStack back = new ItemStack(bowl, 1);
            if (!player.m_150109_().m_36054_(back)) {
                player.m_36176_(back, false);
            }
        }
        return rest;
    }

    /** Its chapter of the cookbook, and how it is had. */
    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        int chapter = this.food.chapterIndex();
        if (chapter >= 0) {
            lines.add(Component.m_237113_("§7" + Seafood.CHAPTER_TITLES[chapter]));
        }
        String from = Seafood.sourceName(this.food.source());
        if (from != null) {
            lines.add(Component.m_237113_("§8" + (Seafood.CATCH.equals(this.food.method()) ? "Dropped by the " : "For the ") + from));
        }
        if (this.food.poison()) {
            lines.add(Component.m_237113_("§cPoisonous raw"));
        }
    }
}
