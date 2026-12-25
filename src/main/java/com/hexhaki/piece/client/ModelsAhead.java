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

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.FruitClient;
import com.hexhaki.piece.client.gun.GunRenderer;
import com.hexhaki.piece.client.lucci.LucciFx;
import com.hexhaki.piece.client.soru.SoruFx;
import com.hexhaki.piece.client.sword.KatanaRenderer;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The large models read before they are seen: a fruit's forms as soon as a player about has that fruit, the blades' and guns' far meshes as
 * a world is entered. Read as they are first drawn, they would hold that very frame up for as long as a tenth of a second.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ModelsAhead {
    /** How often the players about are looked over (ticks). */
    private static final int EVERY = 20;
    private static final Set<Fruit> READ = EnumSet.noneOf(Fruit.class);
    private static boolean arms;
    private static int age;

    private ModelsAhead() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ++age % EVERY != 0) {
            return;
        }
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return;
        }
        if (!arms) {
            arms = true;
            KatanaRenderer.ahead();
            GunRenderer.ahead();
        }
        for (AbstractClientPlayer player : level.m_6907_()) {
            Fruit fruit = FruitClient.fruit(player.m_19879_());
            if (fruit != null && READ.add(fruit)) {
                read(fruit);
            }
        }
    }

    private static void read(Fruit fruit) {
        if (fruit == Fruit.NEKO) {
            LucciFx.ahead();
            com.hexhaki.piece.lucci.DemiseScene.ahead();
        } else if (fruit == Fruit.RYU) {
            com.hexhaki.piece.allo.AlloScene.ahead();
        } else if (fruit == Fruit.UO) {
            com.hexhaki.piece.client.dragon.DragonClient.ahead();
        } else if (fruit == Fruit.SORU) {
            SoruFx.ahead();
        } else if (fruit == Fruit.JIKI) {
            com.hexhaki.piece.jiki.ScrapArt.ahead();
        }
    }
}
