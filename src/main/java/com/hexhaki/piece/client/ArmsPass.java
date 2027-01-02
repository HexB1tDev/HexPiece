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

import com.hexhaki.piece.client.sword.HolsterHand;
import com.hexhaki.piece.style.OwnArms;
import com.hexhaki.piece.sword.DrawView;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RenderHandEvent;

/**
 * Both of the local player's arms in the first person for the moves whose arms are the weapon (style/OwnArms), in place of the game's one hand:
 * the player's own arms, drawn by the game's renderer, so whatever answers Forge's arm event is on them as on any hand (the Supa Supa no Mi's
 * steel, the Magu Magu no Mi's magma, Armament's coat, Ryou). Asked by {@link FirstPersonHand} before the game's hand is moved or drawn. With
 * something in the main hand the game's own hand stays; something in the off hand keeps the left.
 */
public final class ArmsPass {
    /** The arms as they were last drawn, and when (nanoseconds). */
    private static OwnArms.Seen last;
    private static long lastAt;
    /** The move being drawn: which, since when, and what it was taken up from. */
    private static String clip;
    private static long began;
    private static OwnArms.Seen from;
    /** Since when (game ticks) the arms are on their way back, and from where. */
    private static double left = Double.NaN;
    private static OwnArms.Seen leaving;
    private static final long FRESH = 200_000_000L;

    private ArmsPass() {
    }

    /** Both arms as they are drawn this frame, for what is drawn on them after ({@link HandPass}); null while the hand is the game's. */
    public static OwnArms.Seen shown() {
        return System.nanoTime() - lastAt < FRESH ? last : null;
    }

    /** The arms this frame; null while the hand is the game's. */
    private static OwnArms.Seen seen(LocalPlayer player, float partial) {
        String name = FirstPersonLight.current(player.m_19879_());
        double now = FirstPersonLight.now() + partial;
        OwnArms.Seen was = System.nanoTime() - lastAt < FRESH ? last : null;
        if (name != null && name.equals(com.hexhaki.fruit.client.FruitAnimations.clip(player)) && OwnArms.track(name) != null) {
            return playing(name, FirstPersonLight.started(player.m_19879_()), now - FirstPersonLight.started(player.m_19879_()) - ClipPace.lag(player, partial), was);
        }
        clip = null;
        if (was == null) {
            return null;
        }
        if (Double.isNaN(left)) {
            left = now;
            leaving = was;
        }
        double since = now - left;
        return since < 0.0 || since >= OwnArms.LEAVES ? null : OwnArms.leaving(leaving, since);
    }

    private static OwnArms.Seen playing(String name, long start, double ticks, OwnArms.Seen was) {
        if (!name.equals(clip) || start != began) {
            clip = name;
            began = start;
            from = was;
        }
        left = Double.NaN;
        return OwnArms.at(name, ticks, from);
    }

    /** The main hand's turn to be drawn: true, and the game's own hand put away, when the arms are drawn here. */
    static boolean draw(RenderHandEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        ItemStack held = event.getItemStack();
        if (player == null || player.m_20145_() || held != null && !held.m_41619_()
            || !(minecraft.m_91290_().m_114382_(player) instanceof PlayerRenderer renderer)) {
            last = null;
            return false;
        }
        OwnArms.Seen seen = seen(player, event.getPartialTick());
        if (seen == null) {
            last = null;
            return false;
        }
        last = seen;
        lastAt = System.nanoTime();
        event.setCanceled(true);
        boolean slim = "slim".equals(player.m_108564_());
        PoseStack stack = event.getPoseStack();
        MultiBufferSource buffers = event.getMultiBufferSource();
        int light = event.getPackedLight();
        float equip = event.getEquipProgress();
        arm(stack, DrawView.rightArm(lowered(seen.right(), equip), slim), () -> renderer.m_117770_(stack, buffers, light, player));
        if (seen.leftSeen() && player.m_21206_().m_41619_()) {
            arm(stack, DrawView.leftArm(lowered(seen.left(), equip), slim), () -> renderer.m_117813_(stack, buffers, light, player));
        }
        return true;
    }

    /** Sunk as the game's own hand is while it is changed. */
    private static DrawView.Frame lowered(DrawView.Frame f, float equip) {
        double[] p = f.p();
        return equip <= 0.0F ? f : new DrawView.Frame(new double[] {p[0], p[1] - 0.6 * equip, p[2]}, f.q());
    }

    private static void arm(PoseStack stack, float[][] steps, Runnable draws) {
        stack.m_85836_();
        try {
            HolsterHand.apply(stack, steps);
            draws.run();
        } finally {
            stack.m_85849_();
        }
    }
}
