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
package com.hexhaki.piece.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.1.1: the fighting style's special keys. 2.7.1 (the owner: "All keys of the mod (but haki) will now be the following Z, X, C, V, B,
 * N, M. R For switching modes / Haki"). 5.5.2 (the owner: "All keys for the options menu ONLY these: General Fruit/Style usable keys:
 * z,x,c,v,b,n,m (ONLY) Haki: g- Conqueror h- Visual j- Armement / Ryou ... Change Preset key: R Toggle powers: hold R"): Controls lists
 * these seven move keys (one set for the Fruit and the Style preset), the Conqueror's Haki (G, the original's), Visual Haki (H, the
 * original's), Armament and Ryou (J, {@link #ARMAMENT}), the preset key (R, the original's) and the Captain's Log (P). The original's other
 * keys are not registered any more (PiecePatch.hiddenKeys): those its fruit slots read follow these (client/KeyLayout), the rest are
 * unbound. In the Fruit preset the move keys are the fruit's quick slots, which only answer there (PieceHooks.fruitKeysActive), so one
 * press is never both.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PieceKeys {
    public static final String CATEGORY = "key.categories.hexpiece";
    public static final KeyMapping SPECIAL_A = new KeyMapping("key.hexpiece.special_a", InputConstants.Type.KEYSYM, 90, CATEGORY);
    public static final KeyMapping SPECIAL_B = new KeyMapping("key.hexpiece.special_b", InputConstants.Type.KEYSYM, 88, CATEGORY);
    /** 2.8.4: the three extra style moves (the show's own), C, V and B in combat mode. */
    public static final KeyMapping EXTRA_C = new KeyMapping("key.hexpiece.extra_c", InputConstants.Type.KEYSYM, 67, CATEGORY);
    public static final KeyMapping EXTRA_V = new KeyMapping("key.hexpiece.extra_v", InputConstants.Type.KEYSYM, 86, CATEGORY);
    public static final KeyMapping EXTRA_B = new KeyMapping("key.hexpiece.extra_b", InputConstants.Type.KEYSYM, 66, CATEGORY);
    /**
     * 3.1.7 (the owner: "It's just another extra key for the moves ... adding N to one"): N, one more fruit move key beside Z X C V B
     * (client/FruitKeyN; GLFW 78, free since 2.7.1 moved the original's slot 8 from N to V). 3.1.6's End key is gone.
     */
    public static final KeyMapping FRUIT_N = new KeyMapping("key.hexpiece.fruit_n", InputConstants.Type.KEYSYM, 78, CATEGORY);
    /** 3.2.3 (the owner, on the Nika fruit's keys: "X, C, V, B, N, M"): M, the last fruit move key (client/gear/NikaKeys: Rubber World). */
    public static final KeyMapping FRUIT_M = new KeyMapping("key.hexpiece.fruit_m", InputConstants.Type.KEYSYM, 77, CATEGORY);

    /** 5.5.2: J, Armament Haki (and Ryou with it), in the Haki keys' category (the original's {@code key.categories.hexhaki}). */
    public static final KeyMapping ARMAMENT = new KeyMapping("key.hexpiece.armament", InputConstants.Type.KEYSYM, 74, "key.categories.hexhaki");

    /**
     * The secondary preset (client/SecondaryPreset): held, the move keys reach the other preset (the fruit's from the Style preset, the
     * style's from the Fruit one) without changing it. Left Alt by default (no key of the game's own); any key or mouse button in Controls.
     */
    public static final KeyMapping SECONDARY = new KeyMapping("key.hexpiece.secondary", InputConstants.Type.KEYSYM, 342, CATEGORY);
    /**
     * The Gates of Control (server/WillGates): the menu of a player whose Conqueror's will is Control. U by default (no key of the game's
     * own nor of the original's: its Conqueror's Dominion holds K, and two keys on one letter share its presses), in the Haki keys'
     * category; rebound in the Controls menu like any other (client/KeyLayout moves a K left from before once).
     */
    public static final KeyMapping WILL_GATES = new KeyMapping("key.hexpiece.will_gates", InputConstants.Type.KEYSYM, 85, "key.categories.hexhaki");

    /**
     * At the helm of a ship: the list of one's own islands to sail to (client/island/VoyageClient). Y by default, a letter no other key of
     * the mod, the original or the game uses; it does nothing anywhere else.
     */
    public static final KeyMapping COURSE = new KeyMapping("key.hexpiece.course", InputConstants.Type.KEYSYM, 89, CATEGORY);

    private PieceKeys() {
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(SPECIAL_A);
        event.register(SPECIAL_B);
        event.register(EXTRA_C);
        event.register(EXTRA_V);
        event.register(EXTRA_B);
        event.register(FRUIT_N);
        event.register(FRUIT_M);
        event.register(ARMAMENT);
        event.register(WILL_GATES);
        event.register(SECONDARY);
        event.register(COURSE);
    }
}
