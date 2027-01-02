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

import java.util.List;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;

/**
 * Held by the darkness of the Yami Yami no Mi (server/YamiSeal): whoever has it has no Devil Fruit while it lasts
 * ({@link com.hexhaki.piece.FruitSea#bound}): no power of it, no form, no body that blows pass through. Their strength, their weapons and
 * their Haki stay theirs. Milk does not wash it off.
 */
public final class DarkHeld extends MobEffect {
    public DarkHeld() {
        super(MobEffectCategory.HARMFUL, 0x1B1226);
    }

    /** Nothing cures it (Forge asks every effect; milk by default). */
    public List<ItemStack> getCurativeItems() {
        return new java.util.ArrayList<>();
    }
}
