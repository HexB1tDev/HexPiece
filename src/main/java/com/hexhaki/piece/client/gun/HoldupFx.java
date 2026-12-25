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
package com.hexhaki.piece.client.gun;

import com.hexhaki.piece.client.AbilityHud;
import com.hexhaki.piece.client.ChatLift;
import com.hexhaki.piece.client.PieceKeys;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.mind.Holdup;
import com.hexhaki.piece.network.C2SHoldup;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CHoldup;
import com.hexhaki.piece.ui.HoldupView;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The gun's side of a hold-up (server/HoldupServer): the server is told when the gun is up (client/gun/GunAim) and when it is down, what it
 * answers is shown (ui/HoldupView), and a key says a word to whoever stands before it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class HoldupFx {
    static final String OVERLAY = "hexpiece_holdup";
    /** The server hears that it is still up every so often (ticks). */
    private static final int BEAT = 30;
    private static final HoldupView.State HUD = new HoldupView.State();
    private static boolean up;
    private static int beat;
    private static boolean on;
    private static double shown;
    private static double shownWas;
    private static long said;
    private static long began;
    private static long picked;

    private HoldupFx() {
    }

    /** Whether it is on the screen (client/ChatLift keeps the chat clear of it). */
    public static boolean holds() {
        return on;
    }

    /** Whether the keys are words now: somebody stands before the gun, and it is up. */
    public static boolean speaks() {
        return on && up && !HUD.words.isEmpty();
    }

    /** Its height from the bottom of the screen. */
    public static int high() {
        return HUD.bars + HoldupView.HIGH;
    }

    public static void accept(S2CHoldup m) {
        if (m.npc() < 0) {
            on = false;
            return;
        }
        long now = System.nanoTime();
        if (!on) {
            began = now;
            HUD.said = "";
            HUD.pick = null;
        }
        if (!m.said().equals(HUD.said)) {
            said = now;
        }
        List<Holdup.Word> words = new ArrayList<>();
        for (byte word : m.words()) {
            Holdup.Word one = Holdup.Word.byOrdinal(word);
            if (one != null) {
                words.add(one);
            }
        }
        HUD.name = m.name();
        HUD.said = m.said();
        HUD.words = words;
        on = true;
    }

    private static KeyMapping[] keys() {
        return new KeyMapping[] {PieceKeys.SPECIAL_A, PieceKeys.SPECIAL_B, PieceKeys.EXTRA_C, PieceKeys.EXTRA_V, PieceKeys.EXTRA_B};
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        shownWas = shown;
        shown = on ? Math.min(1.0, shown + 0.2) : Math.max(0.0, shown - 0.2);
        boolean now = minecraft.f_91074_ != null && GunAim.aiming() && GunAim.wanted(minecraft, minecraft.f_91074_);
        if (now != up || now && --beat <= 0) {
            up = now;
            beat = BEAT;
            if (minecraft.f_91074_ != null) {
                PieceNetwork.toServer(new C2SHoldup(now ? C2SHoldup.UP : C2SHoldup.DOWN));
            }
        }
    }

    @SubscribeEvent
    public static void key(InputEvent.Key event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (!on || !up || event.getAction() != 1 || minecraft.f_91080_ != null) {
            return;
        }
        KeyMapping[] keys = keys();
        for (int i = 0; i < keys.length && i < HUD.words.size(); i++) {
            if (keys[i].m_90832_(event.getKey(), event.getScanCode())) {
                HUD.pick = HUD.words.get(i);
                picked = System.nanoTime();
                PieceNetwork.toServer(new C2SHoldup(C2SHoldup.WORD + HUD.pick.ordinal()));
                return;
            }
        }
    }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) {
        on = false;
        up = false;
        shown = 0.0;
    }

    private static void draw(GuiGraphics graphics, int width, int height, float partial) {
        HUD.shown = shownWas + (shown - shownWas) * partial;
        if (HUD.shown <= 0.0) {
            return;
        }
        KeyMapping[] keys = keys();
        for (int i = 0; i < keys.length; i++) {
            HUD.keys[i] = AbilityHud.name(keys[i]);
        }
        long now = System.nanoTime();
        HUD.time = (now - said) / 1.0E9;
        HUD.all = (now - began) / 1.0E9;
        HUD.picked = HUD.pick == null ? -1.0 : (now - picked) / 1.0E9;
        HUD.bars = ChatLift.rows(Minecraft.m_91087_());
        HoldupView.draw(new GuiCanvas(graphics, Minecraft.m_91087_().f_91062_, null), width, height, HUD);
    }

    /** Its place over the game's own bars. */
    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void overlay(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll(OVERLAY, (gui, graphics, partialTick, width, height) -> draw(graphics, width, height, partialTick));
        }
    }
}
