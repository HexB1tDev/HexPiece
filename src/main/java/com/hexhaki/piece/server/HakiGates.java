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

import com.hexhaki.data.HakiData;
import com.hexhaki.piece.quest.QuestBook;
import com.hexhaki.piece.quest.QuestDef;
import net.minecraft.server.level.ServerPlayer;

/**
 * The owner's Progression list, phase 4 (the owner: "Level 25 — Normal Armament. Level 50 — Visual Haki. Level 100 — Conqueror's Haki.
 * Level 175 — Ryou. Level 250 — Advanced Visual. Level 350 — Advanced Conqueror's Haki ... Reaching the required level does not
 * automatically unlock the power"): each power shut until its quest chain's last stage is done (quest/QuestBook.chain). Armament's switch
 * and the Conqueror's charge refused at the original's own start (PiecePatch's gates: HakiServerController.toggleArmament and
 * beginConqueror), Observation's hold (ObservationServer.hold), the Conqueror's tap (ConquerorGust.begin), Ryou with Armament
 * (RyouServer.afterArmament), the Conqueror's full-power release (ConquerorRelease), Future Sight's extra dodge (ObservationServer.chance);
 * each refusal says which quest opens it. An operator's op mode opens every one.
 */
public final class HakiGates {
    private HakiGates() {
    }

    /** Whether {@code power} (QuestBook's) is open to {@code player}. */
    public static boolean open(ServerPlayer player, String power) {
        if (OpMode.on(player)) {
            return true;
        }
        QuestDef q = QuestBook.unlocking(power);
        return q == null || Quests.done(player).contains(q.id());
    }

    /**
     * True if {@code power} is shut to {@code player}. Nothing is said (5.7.0, the owner: "why the fuck are hotbar messages a thing?"):
     * the log's Masteries and Quests pages show the power in chains and the quests that open it.
     */
    public static boolean refuse(ServerPlayer player, String power) {
        return !open(player, power);
    }

    /** PiecePatch, the head of the original's toggleArmament: true stops it (switching Armament off is always allowed). */
    public static boolean armamentLocked(ServerPlayer player) {
        return !HakiData.flag(player, "armamentOn") && refuse(player, QuestBook.ARMAMENT);
    }

    /** PiecePatch, the head of the original's beginConqueror: true stops the charge (its quest not done, or a Nika move under way). */
    public static boolean conquerorLocked(ServerPlayer player) {
        return refuse(player, QuestBook.CONQUEROR) || GomuMoves.moving(player);
    }
}
