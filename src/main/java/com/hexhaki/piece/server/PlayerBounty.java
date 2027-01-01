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

import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.PieceRules;
import com.hexhaki.piece.hexes.HexRules;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CAlert;
import com.hexhaki.piece.quest.Deed;
import com.hexhaki.piece.treasure.Shares;
import com.hexhaki.piece.ui.AlertView;
import com.hexhaki.piece.wanted.BountyClaim;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * A player brought down by a player who is not of their crew: the winner is paid a share of the bounty on them (wanted/BountyClaim) and told
 * so on their screen. The bounty itself stays with the one who fell. Called as their purse falls (server/HexServer), so that whoever is
 * behind a fall, or behind somebody leaving the game in the middle of a fight, is paid just the same.
 */
final class PlayerBounty {
    private static final String HEAD = "bounty:";

    private PlayerBounty() {
    }

    /** {@code fallen} brought down by {@code by} (null: by nobody). */
    static void claimed(ServerLevel level, ServerPlayer by, ServerPlayer fallen) {
        if (by == null || by == fallen || by.m_213877_() || CrewServer.mates(by, fallen) || OpMode.on(by) || OpMode.on(fallen)) {
            return;
        }
        PieceProfile them = ProfileServer.of(fallen);
        if (!them.chosen()) {
            return;
        }
        long bounty = BountyPosters.posted(ProfileServer.root(fallen));
        if (bounty < BountyClaim.LEAST) {
            return;
        }
        String name = fallen.m_36316_().getName();
        String head = HEAD + fallen.m_20148_();
        long left = Payouts.left(level, by.m_20148_(), head);
        if (left > 0L) {
            Say.hint(by, Say.Look.BOUNTY, "You collected on " + name + " not long ago. Their bounty pays you again in " + Shares.told(left) + ".");
            return;
        }
        int before = Payouts.lately(level, by.m_20148_(), HEAD);
        Payouts.pay(level, by.m_20148_(), head);
        long hexes = BountyClaim.hexes(bounty, before);
        long rise = BountyClaim.rise(bounty, before);
        HexServer.earn(by, hexes, "The bounty on " + name);
        ProfileServer.addRenown(by, rise, com.hexhaki.piece.wanted.BountyTally.HEAD);
        PieceNetwork.sendTo(by, S2CAlert.of(AlertView.Kind.BOUNTY, "BOUNTY COLLECTED", name, HexRules.say(hexes),
            rise > 0L ? "Your own bounty rises by " + PieceRules.berries(rise) : ""));
        Say.to(by, Say.Look.BOUNTY, name, "brought down, worth " + PieceRules.berries(bounty) + " \u00a77(" + BountyClaim.said(hexes, rise) + ")");
        Say.to(fallen, Say.Look.BOUNTY, by.m_36316_().getName(), "collected on your bounty \u00a77(it stays yours, every berry)");
        Quests.post(by, Deed.HEAD, "", 1);
    }
}
