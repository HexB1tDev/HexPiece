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
import com.hexhaki.piece.ui.ChatPlace;
import com.hexhaki.piece.ui.CosyHudView;
import com.hexhaki.piece.ui.DanceHudView;
import com.hexhaki.piece.ui.StareHudView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The chat over the HUD's rows and never across them (ui/ChatPlace): its lines are drawn that much higher, the abilities' board on the left
 * goes up with them (client/AbilityHud), a scene's own screen is kept clear as well, and what is pointed at in the open chat is looked for where it is drawn (mixin/client/ChatPlaceMixin).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ChatLift {
    private static final ChatPlace PLACE = new ChatPlace();
    private static int up;

    private ChatLift() {
    }

    /** How far up the chat was drawn last (GUI pixels). */
    public static int up() {
        return up;
    }

    /** How high the player's own bars stand, from the bottom of the screen. */
    public static int rows(Minecraft mc) {
        LocalPlayer player = mc.f_91074_;
        boolean bars = !player.m_7500_() && !player.m_5833_();
        boolean powers = !CombatMode.powersOff() || com.hexhaki.piece.client.cosy.CarryFx.ready();
        return Math.max(24, ChatPlace.top(bars, powers, player.m_20069_(), player.m_21230_() > 0,
            powers && FruitClient.fruit(player.m_19879_()) == Fruit.SORU));
    }

    @SubscribeEvent
    public static void chat(CustomizeGuiOverlayEvent.Chat event) {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer player = mc.f_91074_;
        if (player == null) {
            up = 0;
            return;
        }
        ChatComponent chat = mc.f_91065_.m_93076_();
        int top = rows(mc);
        int right = (int) Math.ceil(chat.m_93813_() + 12 * chat.m_93815_());
        int width = event.getWindow().m_85445_();
        int lift = com.hexhaki.piece.client.cosy.DanceFx.holds() ? ChatPlace.lift(width, right, DanceHudView.HIGH, DanceHudView.WIDE)
            : com.hexhaki.piece.client.cosy.DuoFx.holds() ? ChatPlace.lift(width, right, com.hexhaki.piece.ui.DuoHudView.HIGH, com.hexhaki.piece.ui.DuoHudView.HALF)
            : com.hexhaki.piece.client.cosy.StareFx.holds() ? ChatPlace.lift(width, right, StareHudView.HIGH, StareHudView.HALF)
            : com.hexhaki.piece.client.cosy.CosyFx.holds() ? ChatPlace.lift(width, right, CosyHudView.HIGH, CosyHudView.HALF)
            : com.hexhaki.piece.client.gun.AimFx.holds() ? ChatPlace.lift(width, right, com.hexhaki.piece.client.gun.AimFx.high(), com.hexhaki.piece.ui.AimHudView.HALF)
            : com.hexhaki.piece.client.gun.HoldupFx.holds() ? ChatPlace.lift(width, right, com.hexhaki.piece.client.gun.HoldupFx.high(), com.hexhaki.piece.ui.HoldupView.HALF)
            : ChatPlace.lift(width, right, top);
        up = PLACE.step(lift, System.currentTimeMillis());
        event.setPosY(event.getPosY() - up);
    }
}
