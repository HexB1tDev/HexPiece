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
package com.hexhaki.piece.client.haki;

import com.hexhaki.network.msg.S2CPerception;
import net.minecraft.client.Minecraft;

/**
 * 5.5.2 (the owner: "sometimes a hud appears with nothing on it but a bit of text"): the original drew Observation as a letterbox (two
 * dark bands across the screen) with the words FUTURE SIGHT on it while Future Sight lasted; that overlay is silenced (PiecePatch
 * HUDS_REPLACED) and the abilities panel's Visual Haki key reads "Future Sight", lit, instead. The original's {@code
 * PerceptionRenderer.update} asks here whether the report it got has Future Sight on (the same answer it always read), and the time it
 * lasts is noted.
 */
public final class FutureSight {
    private static long until = Long.MIN_VALUE;

    private FutureSight() {
    }

    /** The report's own answer, its end noted (in the level's ticks) for the panel. */
    public static boolean active(S2CPerception message) {
        // 5.5.9 (the owner: "Level 250 — Advanced Visual"): Future Sight shown only once its quest is done
        boolean on = message.futureSightActive() && com.hexhaki.piece.ui.QuestsView.unlocked(com.hexhaki.piece.quest.QuestBook.FUTURE_SIGHT);
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ == null) {
            return on;
        }
        long now = minecraft.f_91073_.m_46467_();
        until = on ? Math.max(until, now + Math.max(1, message.futureSightTicks())) : Long.MIN_VALUE;
        return on;
    }

    /** Future Sight lasts now. */
    public static boolean on() {
        Minecraft minecraft = Minecraft.m_91087_();
        return minecraft.f_91073_ != null && minecraft.f_91073_.m_46467_() < until;
    }

    /** A new world: nothing carried over. */
    public static void reset() {
        until = Long.MIN_VALUE;
    }
}
