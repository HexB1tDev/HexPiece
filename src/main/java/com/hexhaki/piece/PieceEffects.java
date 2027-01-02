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
package com.hexhaki.piece;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 2.7.3 (the owner: "plus you gain a new universal effect called Transformed, doubles your HP and you get resistance as well. This effect
 * will also apply to Nika (the fruit)"): the Transformed effect, while the Uo Uo no Mi's dragon is out and while Gear 5 is on
 * (server/Transformed): its own modifier doubles the maximum health; Resistance II comes with it.
 */
public final class PieceEffects {
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, HexPiece.MODID);
    /** The modifier's fixed id (so the game finds and removes the same one). */
    static final String HEALTH_ID = "6f2b1d34-6c5e-4f1a-9a3e-7b1f0d2c7e41";
    public static final RegistryObject<MobEffect> TRANSFORMED = EFFECTS.register("transformed", Transformed::new);
    /** 3.3.6: Gloom (server/Gloom), what a Negative Hollow leaves in whoever it passes through. */
    public static final RegistryObject<MobEffect> GLOOM = EFFECTS.register("gloom", com.hexhaki.piece.server.Gloom::new);
    /** 3.4.5: Broken Bones, the Gura ultimate's (server/BrokenBones: slowed, the legs giving way at random). */
    public static final RegistryObject<MobEffect> BROKEN_BONES = EFFECTS.register("broken_bones", com.hexhaki.piece.server.BrokenBones::new);

    /** 6.9.9: Rage, what the death of one of a player's family leaves in them (server/Rage). */
    public static final RegistryObject<MobEffect> RAGE = EFFECTS.register("rage", com.hexhaki.piece.server.Rage::new);

    /** Bound with the Seastone Cuffs: a fruit asleep (server/Seastone, server/FindsServer). */
    public static final RegistryObject<MobEffect> SEASTONE = EFFECTS.register("seastone", com.hexhaki.piece.server.Seastone::new);

    /** Held by the darkness of the Yami Yami no Mi: no Devil Fruit (server/DarkHeld, server/YamiSeal). */
    public static final RegistryObject<MobEffect> DARK_HELD = EFFECTS.register("darkness_held", com.hexhaki.piece.server.DarkHeld::new);

    private PieceEffects() {
    }

    public static void register(IEventBus bus) {
        EFFECTS.register(bus);
    }

    /** Max health x 2: the base and its additions doubled (MULTIPLY_BASE 1). */
    static final class Transformed extends MobEffect {
        Transformed() {
            super(MobEffectCategory.BENEFICIAL, 0x4FB7E8);
            this.m_19472_(Attributes.f_22276_, HEALTH_ID, 1.0, AttributeModifier.Operation.MULTIPLY_BASE);
        }
    }
}
