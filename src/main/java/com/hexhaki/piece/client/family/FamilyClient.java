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
package com.hexhaki.piece.client.family;

import com.hexhaki.piece.client.ClientMemory;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.family.Pregnancy;
import com.hexhaki.piece.network.S2CBelly;
import com.hexhaki.piece.ui.FamilyScene;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.2.0: a family on this client (server/FamilyServer tells it): every woman it was told is carrying, by her UUID, since when (S2CBelly;
 * her belly drawn from it, client/render/FemaleFigure.belly), and a family's moment on the screen (S2CScene: the night together, a
 * birth), drawn over everything by ui/FamilyScene.
 */
public final class FamilyClient {
    public static final String OVERLAY = "hexpiece_family_scene";
    static final Map<UUID, Long> BELLIES = ClientMemory.of(new HashMap<>());
    static int sceneKind;
    static String sceneTitle = "";
    static String sceneLine = "";
    static long sceneAt = -1L;

    private FamilyClient() {
    }

    public static void belly(UUID body, long conceived) {
        if (conceived == S2CBelly.NONE) {
            BELLIES.remove(body);
        } else {
            if (BELLIES.size() > 256) {
                BELLIES.clear();
            }
            BELLIES.put(body, conceived);
        }
    }

    /** How much of the belly of {@code body} shows (0..1): none if she is not carrying. */
    public static float swell(UUID body) {
        Long conceived = BELLIES.get(body);
        Minecraft minecraft = Minecraft.m_91087_();
        if (conceived == null || minecraft.f_91073_ == null) {
            return 0.0F;
        }
        return Pregnancy.belly(Pregnancy.progress(conceived, minecraft.f_91073_.m_46467_()));
    }

    public static void scene(int kind, String title, String line) {
        sceneKind = kind;
        sceneTitle = title == null ? "" : title;
        sceneLine = line == null ? "" : line;
        sceneAt = System.currentTimeMillis();
    }

    /** Whether one is on the screen now: nothing else of the HUD is meanwhile (client/Curtain). */
    public static boolean shows() {
        return sceneAt >= 0L && (System.currentTimeMillis() - sceneAt) / 1000.0 <= FamilyScene.length(sceneKind);
    }

    static void draw(GuiGraphics graphics, int width, int height) {
        if (sceneAt < 0L) {
            return;
        }
        double seconds = (System.currentTimeMillis() - sceneAt) / 1000.0;
        if (seconds > FamilyScene.length(sceneKind)) {
            sceneAt = -1L;
            return;
        }
        FamilyScene.draw(new GuiCanvas(graphics, Minecraft.m_91087_().f_91062_, null), width, height, sceneKind, sceneTitle, sceneLine, seconds);
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class SceneOverlay {
        private SceneOverlay() {
        }

        @SubscribeEvent
        public static void familyScene(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll(OVERLAY, (gui, graphics, partialTick, width, height) -> draw(graphics, width, height));
        }
    }
}
