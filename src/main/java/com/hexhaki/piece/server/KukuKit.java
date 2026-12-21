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
package com.hexhaki.piece.server;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitKit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.piece.LesserSounds;
import com.hexhaki.piece.lesser.KukuMenu;
import com.hexhaki.piece.lesser.LesserBursts;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * 5.0.8: the Kuku Kuku no Mi (Cook-Cook Fruit, Common), objects cooked into food. Food Conversion (Z: what is held, if it is a block or
 * one of a few plain materials, a few of it turned to food), Emergency Meal (X: a quick meal made and eaten: hunger and saturation back),
 * Quick Feast (C: a small spread of cooked food dropped for everyone near). 5.9.3: every dish is drawn at random from both kitchens,
 * Minecraft's own foods and HexPiece's seafood (lesser/KukuMenu), by their ids through Forge's item registry; Minecraft's own sounds.
 */
public final class KukuKit extends FruitKit {
    public static final FruitMove CONVERT = new FruitMove("Food Conversion", "[Z]", 0, "kuku_convert",
        "Turn what you hold into food: up to 4 blocks or plain materials (sticks, string, bones, paper, leather, feathers) become random"
            + " dishes, Minecraft's own or HexPiece's seafood.");
    public static final FruitMove MEAL = new FruitMove("Emergency Meal", "[X]", 0, "kuku_meal",
        "Cook up a quick meal and eat it on the spot: your hunger and saturation come back.");
    public static final FruitMove FEAST = new FruitMove("Quick Feast", "[C]", 0, "kuku_feast",
        "Lay out a small feast in front of you for you and those near you: a random spread of Minecraft's foods and HexPiece's seafood"
            + " dishes.");
    public static final List<FruitMove> MOVES = List.of(CONVERT, MEAL, FEAST);

    /** Food Conversion: the most turned at once, and the plain materials (besides any block) it takes. */
    public static final int CONVERT_MOST = 4;
    public static final List<String> MATERIALS = List.of("minecraft:stick", "minecraft:string", "minecraft:bone", "minecraft:paper",
        "minecraft:leather", "minecraft:feather", "minecraft:wheat", "minecraft:sugar_cane", "minecraft:kelp");
    /** Emergency Meal: what it gives back (a steak's). */
    public static final int MEAL_FOOD = 8;
    public static final float MEAL_SATURATION = 0.8F;
    /** Quick Feast: how many dishes it lays out (lesser/KukuMenu.spread: the two kitchens by turns) and the most of each. */
    public static final int FEAST_DISHES = 6;
    public static final int FEAST_EACH = 2;

    @Override
    public Fruit fruit() {
        return Fruit.KUKU;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        if (kind != 0 || Lesser.busy(player)) {
            return;
        }
        if (ability == CONVERT.slot()) {
            convert(player);
        } else if (ability == MEAL.slot()) {
            meal(player);
        } else if (ability == FEAST.slot()) {
            feast(player);
        }
    }

    static Item item(String id) {
        return net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(ShipyardServer.id(id));
    }

    /** Whether {@code stack} is something Food Conversion takes (a block, or one of the plain materials; never food already). */
    static boolean convertible(ItemStack stack) {
        if (stack.m_41619_()) {
            return false;
        }
        Item held = stack.m_41720_();
        if (held instanceof BlockItem) {
            return true;
        }
        for (String id : MATERIALS) {
            if (held == item(id)) {
                return true;
            }
        }
        return false;
    }

    /** {@code count} of the dish {@code id} into the player's inventory (dropped if it is full); bread if the dish is not there. */
    static void give(ServerPlayer player, String id, int count) {
        Item item = item(id);
        if (item == null || new ItemStack(item, 1).m_41619_()) {
            item = item("minecraft:bread");
            if (item == null) {
                return;
            }
        }
        ItemStack food = new ItemStack(item, count);
        if (!player.m_150109_().m_36054_(food)) {
            player.m_36176_(food, false);
        }
    }

    static void convert(ServerPlayer player) {
        if (!Lesser.ready(player, CONVERT)) {
            return;
        }
        ItemStack held = player.m_21205_();
        if (!convertible(held)) {
            return;
        }
        int n = Math.min(CONVERT_MOST, held.m_41613_());
        held.m_41774_(n);
        java.util.Random random = java.util.concurrent.ThreadLocalRandom.current();
        for (int i = 0; i < n; i++) {
            give(player, KukuMenu.pick(random), 1); // each one its own random dish
        }
        Lesser.animate(player, "hie_partisan_raise", 20); // one arm raised while it cooks
        Lesser.sound(player, player.m_20182_(), LesserSounds.KUKU_COOK, 1.0F, 1.0F);
        Lesser.puff(player, ParticleTypes.f_123762_, NoroMoves.hands(player), 6, 0.15, 0.02);
        Lesser.puff(player, ParticleTypes.f_123748_, NoroMoves.hands(player), 4, 0.2, 0.0);
        Lesser.puff(player, ParticleTypes.f_175834_, NoroMoves.hands(player), 5, 0.12, 0.01); // 5.8.6: the heat it cooks with
        Lesser.burst(player, LesserBursts.KUKU_STEAM, NoroMoves.hands(player), Vec3.f_82478_, 0.8);
        Lesser.cool(player, CONVERT, 60);
    }

    static void meal(ServerPlayer player) {
        if (!Lesser.ready(player, MEAL)) {
            return;
        }
        player.m_36324_().m_38707_(MEAL_FOOD, MEAL_SATURATION);
        Lesser.state(player).busyUntil = Lesser.now(player) + 12;
        Lesser.animate(player, "hie_partisan_raise", 24); // the meal raised to the mouth
        Lesser.sound(player, player.m_20182_(), LesserSounds.KUKU_EAT, 1.0F, 1.0F);
        Lesser.puff(player, ParticleTypes.f_123748_, player.m_146892_(), 6, 0.25, 0.0);
        Lesser.burst(player, LesserBursts.KUKU_STEAM, NoroMoves.hands(player), Vec3.f_82478_, 0.7);
        Lesser.cool(player, MEAL, 600);
    }

    static void feast(ServerPlayer player) {
        if (!Lesser.ready(player, FEAST)) {
            return;
        }
        java.util.Random random = java.util.concurrent.ThreadLocalRandom.current();
        for (String dish : KukuMenu.spread(random, FEAST_DISHES)) {
            Item item = item(dish);
            if (item != null && !new ItemStack(item, 1).m_41619_()) {
                player.m_36176_(new ItemStack(item, 1 + random.nextInt(FEAST_EACH)), false);
            }
        }
        Lesser.state(player).busyUntil = Lesser.now(player) + 12;
        Lesser.animate(player, "light_laser"); // both arms out in front
        Lesser.sound(player, player.m_20182_(), LesserSounds.KUKU_COOK, 1.0F, 0.85F);
        Lesser.puff(player, ParticleTypes.f_123748_, player.m_20182_().m_82549_(Lesser.flat(player).m_82490_(1.2)).m_82520_(0, 0.6, 0), 10,
            0.5, 0.0);
        Lesser.burst(player, LesserBursts.KUKU_FEAST, player.m_20182_().m_82549_(Lesser.flat(player).m_82490_(1.2)), Vec3.f_82478_, 1.0);
        Lesser.cool(player, FEAST, 900);
    }

    @Override
    public void tick(ServerPlayer player) {
        Lesser.tick(player);
    }

    @Override
    public void removed(ServerPlayer player) {
        Lesser.forget(player);
    }

    @Override
    public void reset() {
        Lesser.clear();
    }
}
