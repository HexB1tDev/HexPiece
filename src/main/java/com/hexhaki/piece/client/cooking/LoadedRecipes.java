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
package com.hexhaki.piece.client.cooking;

import com.hexhaki.piece.cooking.SeaBook;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;

/**
 * The Sea Living book's recipes against the ones this world loaded (the server's, synced to the client): each of the book's recipes is
 * looked up by its id as the book opens, and one a datapack removed, or changed in what it makes, how many, its station, its heat's time
 * or its ingredients, is handed to cooking/SeaBook to be flagged (a change shown as loaded). Also which of them the player's recipe book
 * holds, for the book's "Undiscovered" filter.
 */
final class LoadedRecipes {
    /** What the book's recipes take any of, as the game's tags ("#minecraft:planks": its tag). */
    static final Map<String, net.minecraft.tags.TagKey<net.minecraft.world.item.Item>> TAGS = tags();

    private static Map<String, net.minecraft.tags.TagKey<net.minecraft.world.item.Item>> tags() {
        Map<String, net.minecraft.tags.TagKey<net.minecraft.world.item.Item>> out = new java.util.LinkedHashMap<>();
        for (String group : SeaBook.groups().keySet()) {
            out.put(group, net.minecraft.tags.ItemTags.create(new ResourceLocation(group.substring(1))));
        }
        return out;
    }

    /** The book's recipe ids as resource locations, made once. */
    private static List<ResourceLocation> ids;

    private LoadedRecipes() {
    }

    static List<ResourceLocation> ids() {
        if (ids == null) {
            List<ResourceLocation> out = new ArrayList<>();
            for (SeaBook.Recipe r : SeaBook.recipes()) {
                out.add(new ResourceLocation("hexhaki", r.id()));
            }
            ids = out;
        }
        return ids;
    }

    /** Compares the book's recipes with the world's and hands the differences to the book. */
    static void read(Minecraft minecraft) {
        if (minecraft.f_91073_ == null) {
            return;
        }
        net.minecraft.world.item.crafting.RecipeManager manager = minecraft.f_91073_.m_7465_();
        net.minecraft.core.RegistryAccess access = minecraft.f_91073_.m_9598_();
        Map<String, SeaBook.Recipe> changed = new HashMap<>();
        Set<String> removed = new HashSet<>();
        Set<String> unreadable = new HashSet<>();
        List<SeaBook.Recipe> book = SeaBook.recipes();
        List<ResourceLocation> keys = ids();
        for (int n = 0; n < book.size(); n++) {
            SeaBook.Recipe r = book.get(n);
            try {
                Optional<? extends Recipe<?>> found = manager.m_44043_(keys.get(n));
                if (found.isEmpty()) {
                    removed.add(r.id());
                    continue;
                }
                Recipe<?> got = found.get();
                String station = got instanceof ShapedRecipe ? SeaBook.SHAPED : got instanceof ShapelessRecipe ? SeaBook.SHAPELESS
                    : got instanceof SmeltingRecipe ? SeaBook.FURNACE : got instanceof SmokingRecipe ? SeaBook.SMOKER
                    : got instanceof CampfireCookingRecipe ? SeaBook.CAMPFIRE : null;
                if (station == null) {
                    unreadable.add(r.id());
                    continue;
                }
                ItemStack result = got.m_8043_(access);
                String output = key(result);
                int count = result.m_41613_();
                int ticks = got instanceof AbstractCookingRecipe cooking ? cooking.m_43753_() : 0;
                int width = got instanceof ShapedRecipe shaped ? shaped.m_44220_() : 0;
                List<Ingredient> ingredients = got.m_7527_();
                List<List<String>> cells = new ArrayList<>();
                for (Ingredient ingredient : ingredients) {
                    List<String> accepts = new ArrayList<>();
                    for (ItemStack stack : ingredient.m_43908_()) {
                        String k = key(stack);
                        if (k != null && !accepts.contains(k)) {
                            accepts.add(k);
                        }
                    }
                    SeaBook.Group group = SeaBook.groupOf(accepts);
                    if (group != null) {
                        accepts.add(0, group.id());
                    }
                    cells.add(accepts);
                }
                if (output == null) {
                    unreadable.add(r.id());
                } else if (!SeaBook.matches(r, station, output, count, ticks, width, cells)) {
                    changed.put(r.id(), SeaBook.as(r.id(), station, output, count, ticks, width, cells));
                }
            } catch (RuntimeException failure) {
                unreadable.add(r.id()); // a recipe some other mod's code could not hand over: flagged rather than shown wrongly
            }
        }
        SeaBook.loaded(changed, removed, unreadable);
    }

    /** The book's recipes the player's recipe book holds (their ids, as the book keys them), or null with no player. */
    static Set<String> known(Minecraft minecraft) {
        if (minecraft.f_91074_ == null) {
            return null;
        }
        net.minecraft.stats.RecipeBook book = minecraft.f_91074_.m_108631_();
        Set<String> out = new HashSet<>();
        List<SeaBook.Recipe> all = SeaBook.recipes();
        List<ResourceLocation> keys = ids();
        for (int n = 0; n < all.size(); n++) {
            if (book.m_12711_(keys.get(n))) {
                out.add(all.get(n).id());
            }
        }
        return out;
    }

    /** An item as the book keys it (ours bare, any other mod's whole), or null for an empty stack. */
    static String key(ItemStack stack) {
        if (stack == null || stack.m_41619_()) {
            return null;
        }
        return SeaBook.key(String.valueOf(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.m_41720_())));
    }
}
