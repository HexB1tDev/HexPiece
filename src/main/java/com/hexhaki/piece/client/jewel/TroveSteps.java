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
package com.hexhaki.piece.client.jewel;

import com.hexhaki.piece.jewel.Trove;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The quick sneak of whoever wears the Wings of the Night Queen (jewel/Trove): a player's own steps are their client's, so it is lent here, on what
 * the keys ask for; never faster than Trove.SNEAK of a walk, with an enchantment's help or without.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class TroveSteps {
    private TroveSteps() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void quiet(MovementInputUpdateEvent event) {
        if (event.getEntity() instanceof AbstractClientPlayer player && player.m_6047_() && Trove.coded(JewelLayer.trove(player) & Trove.OPEN - 1) == Trove.WINGS) {
            event.getInput().f_108566_ = Trove.quick(event.getInput().f_108566_);
            event.getInput().f_108567_ = Trove.quick(event.getInput().f_108567_);
        }
    }
}
