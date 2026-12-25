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

import com.hexhaki.devilfruit.data.GearData;
import com.hexhaki.piece.PieceEffects;
import com.hexhaki.piece.dragon.DragonForm;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.7.3: the Transformed effect (PieceEffects) on whoever is transformed: the Uo Uo no Mi's dragon (from the transformation to the way
 * back) and Nika's Gear 5. Coming on, the health is doubled with the maximum (the same share of it); going, it is kept within the
 * maximum again. Resistance II with it, a few seconds at a time renewed while it lasts (so it never takes away a Resistance the player
 * has from elsewhere).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Transformed {
    static final int EVERY = 10;
    static final int RESISTANCE = 1;

    private Transformed() {
    }

    /** Whether {@code player} is transformed now. */
    public static boolean transformed(ServerPlayer player) {
        if (DragonServer.phase(player) != DragonForm.HUMAN) {
            return true;
        }
        try {
            return GearData.hasFruit(player) && GearData.flag(player, "gear5");
        } catch (RuntimeException e) {
            com.hexhaki.piece.Guard.failed(e, "Transformed.transformed");
            return false;
        }
    }

    /**
     * Whether {@code player} is in a Zoan form (the dragon, Gear 5, the phoenix's half form and its full form, the giraffe hybrid, the
     * leopard's forms, the allosaurus's: from the change to the way back): no fighting style, no mode but the fruit's, while it lasts.
     */
    public static boolean zoan(ServerPlayer player) {
        return transformed(player) || PhoenixServer.out(player)
            || UshiServer.hybrid(player) // 6.2.7: the giraffe hybrid
            || LucciServer.out(player) // 6.2.8: the leopard's forms
            || AlloServer.out(player); // 6.6.7: the allosaurus's forms
    }

    /**
     * The original's switch between Devil Fruit mode and Haki mode (GearServerController.onAction's switchMode, redirected here by the
     * patch): there is none. The Nika fruit's moves are on the keys as every other fruit's.
     */
    public static void switchMode(ServerPlayer player) {
        fruitKeys(player);
    }

    /**
     * Whoever has the Nika fruit is in what the original calls its Devil Fruit mode (its moves, its rubber and its passives ask for it),
     * from the bite on and without a word, a sound or a pose of it: a player saved out of it is put back the same way.
     */
    static void fruitKeys(ServerPlayer player) {
        if (GearData.hasFruit(player) && GearData.mode(player) != com.hexhaki.devilfruit.data.AbilityMode.DEVIL_FRUIT) {
            GearData.mode(player, com.hexhaki.devilfruit.data.AbilityMode.DEVIL_FRUIT);
            com.hexhaki.devilfruit.gameplay.GearServerController.broadcast(player);
            com.hexhaki.devilfruit.gameplay.GearServerController.sync(player);
        }
    }

    @SubscribeEvent
    public static void transformedTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.f_19797_ % EVERY != 0) {
            return;
        }
        fruitKeys(player);
        // 3.7.7: never the fighting style's stance in a Zoan form (however it came about)
        if (StyleServer.inCombat(player) && zoan(player)) {
            StyleServer.combat(player, false);
        }
        MobEffect effect = PieceEffects.TRANSFORMED.get();
        boolean want = player.m_6084_() && transformed(player);
        boolean has = player.m_21023_(effect);
        if (want) {
            if (!has) {
                float share = player.m_21223_() / Math.max(1.0F, player.m_21233_());
                player.m_7292_(new MobEffectInstance(effect, -1, 0, false, false, true));
                player.m_21153_(Math.min(player.m_21233_(), share * player.m_21233_()));
            }
            player.m_7292_(new MobEffectInstance(MobEffects.f_19606_, 40, RESISTANCE, false, false, true));
        } else if (has) {
            player.m_21195_(effect);
            if (player.m_21223_() > player.m_21233_()) {
                player.m_21153_(player.m_21233_());
            }
        }
    }
}
