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
package com.hexhaki.piece.client.npc;

import com.hexhaki.piece.client.AbilityHud;
import com.hexhaki.piece.client.PieceKeys;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.network.C2SCosy;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.npc.Kiss;
import com.hexhaki.piece.npc.NearGame;
import com.hexhaki.piece.npc.SeaNames;
import com.hexhaki.piece.server.FamilyServer;
import com.hexhaki.piece.ui.NearHudView;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Hand in hand on the player's own screen (npc/NearGame; {@link KissFx} has the bodies and the camera): the ability keys are what they do
 * next, shown along the foot of the screen ({@link NearHudView}); the jump key lets go; the sneak key, which the server sees for itself,
 * is a kiss.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class NearFx {
    static final String OVERLAY = "hexpiece_near";
    private static final NearHudView.State HUD = new NearHudView.State();
    /** On KissFx's clock: when it began, when the patches were turned over, when something came of it. */
    private static long began;
    private static long turned;
    private static long popAt;
    private static long asked;
    private static double before;
    private static double target;
    private static boolean on;

    private NearFx() {
    }

    /** The server's word of one's own scene. */
    static void news(KissFx.Run run, long clock) {
        target = run.warmth;
        HUD.wish = run.wish;
        String pop = switch (run.came) {
            case LOVED -> "They love that!";
            case GRANTED -> "Wish granted!";
            case FULL -> "Closer than ever";
            default -> "";
        };
        if (!pop.isEmpty()) {
            HUD.pop = pop;
            popAt = clock + run.kiss.touch; // (as it happens, not as the key goes down)
        }
    }

    /** A tick; {@code own}: one's own scene, or null. */
    static void tick(KissFx.Run own) {
        boolean now = own != null && own.near;
        if (now && !on) {
            Minecraft minecraft = Minecraft.m_91087_();
            began = KissFx.now();
            turned = began - 1000;
            popAt = began - 1000;
            HUD.row = 0;
            HUD.next = null;
            HUD.leaving = false;
            HUD.warmth = target;
            before = target;
            LivingEntity npc = minecraft.f_91073_.m_6815_(own.npc) instanceof LivingEntity body ? body : null;
            HUD.name = npc == null ? "" : SeaNames.given(npc.m_20148_().hashCode(), FamilyServer.female(npc));
        }
        on = now;
        if (now) {
            before = HUD.warmth;
            HUD.warmth += (target - HUD.warmth) * 0.12;
        }
    }

    private static KeyMapping[] keys() {
        return new KeyMapping[] {PieceKeys.SPECIAL_A, PieceKeys.SPECIAL_B, PieceKeys.EXTRA_C, PieceKeys.EXTRA_V, PieceKeys.EXTRA_B, PieceKeys.FRUIT_N, PieceKeys.FRUIT_M};
    }

    @SubscribeEvent
    public static void key(InputEvent.Key event) {
        KissFx.Run own = KissFx.own();
        Minecraft minecraft = Minecraft.m_91087_();
        if (own == null || !own.near || own.kiss == Kiss.LETGO || event.getAction() != 1 || minecraft.f_91080_ != null) {
            return;
        }
        if (minecraft.f_91066_.f_92089_.m_90832_(event.getKey(), event.getScanCode())) {
            HUD.leaving = true;
            PieceNetwork.toServer(new C2SCosy(C2SCosy.NEAR, -1));
            return;
        }
        KeyMapping[] keys = keys();
        for (int i = 0; i < keys.length; i++) {
            if (!keys[i].m_90832_(event.getKey(), event.getScanCode())) {
                continue;
            }
            Kiss kiss = NearGame.KEYS[HUD.row][i];
            if (kiss == null) {
                HUD.row = 1 - HUD.row;
                turned = KissFx.now();
            } else {
                HUD.next = kiss;
                asked = KissFx.now();
                PieceNetwork.toServer(new C2SCosy(C2SCosy.NEAR, kiss.ordinal()));
            }
            return;
        }
    }

    static void draw(GuiGraphics graphics, int width, int height, float partial) {
        KissFx.Run own = KissFx.own();
        if (own == null || !own.near || !on) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        KeyMapping[] keys = keys();
        for (int i = 0; i < keys.length; i++) {
            HUD.keys[i] = AbilityHud.name(keys[i]);
        }
        HUD.kissKey = AbilityHud.name(minecraft.f_91066_.f_92090_);
        HUD.leaveKey = AbilityHud.name(minecraft.f_91066_.f_92089_);
        double t = KissFx.now() - own.born + partial;
        HUD.now = own.kiss;
        if (own.kiss == HUD.next && own.born >= asked || own.kiss == Kiss.LETGO) {
            HUD.next = null;
        }
        HUD.leaving &= own.kiss != Kiss.LETGO;
        HUD.time = KissFx.now() - began + partial;
        HUD.turned = Math.min(1.0, (KissFx.now() - turned + partial) / 9.0);
        HUD.popFor = KissFx.now() - popAt + partial;
        HUD.shownWarmth = before + (HUD.warmth - before) * partial;
        HUD.done = own.kiss.holding() || own.kiss == Kiss.LIPS ? 0.0 : Math.min(1.0, t / own.kiss.ticks());
        HUD.shown = Math.max(0.0, Math.min(1.0, own.kiss == Kiss.LETGO ? 1.0 - t / 14.0 : (HUD.time - 12.0) / 12.0));
        NearHudView.draw(new GuiCanvas(graphics, minecraft.f_91062_, null), width, height, HUD);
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
