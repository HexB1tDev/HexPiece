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

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.ui.QuestHudView;
import com.hexhaki.piece.ui.QuestsView;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The owner's Progression list, phase 2: the tracked quests on the HUD (ui/QuestHudView), from the server's last word (QuestsView.latest). */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class QuestHud {
    private QuestHud() {
    }

    @SubscribeEvent
    public static void register(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("hexpiece_quests", (gui, graphics, partialTick, width, height) -> {
            Minecraft mc = Minecraft.m_91087_();
            if (mc.f_91074_ == null || mc.f_91080_ != null) {
                return; // not over a menu
            }
            com.hexhaki.piece.ui.EventInfo.hereX = mc.f_91074_.m_20185_();
            com.hexhaki.piece.ui.EventInfo.hereZ = mc.f_91074_.m_20189_();
            if (Alerts.up() && width < 570) {
                return; // an alert lies over their place on a narrow screen: they are back when it has gone
            }
            QuestHudView.draw(new GuiCanvas(graphics, mc.f_91062_, null), width, height, QuestsView.latest,
                com.hexhaki.piece.ui.EventInfo.latest, System.currentTimeMillis(), com.hexhaki.piece.ui.EventInfo.hereX,
                com.hexhaki.piece.ui.EventInfo.hereZ);
        });
    }
}
