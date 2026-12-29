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
package com.hexhaki.piece;

import com.hexhaki.piece.hexes.HexRules;
import com.hexhaki.piece.quest.Board;
import com.hexhaki.piece.treasure.Shares;
import com.hexhaki.piece.ui.AlertView;
import com.hexhaki.piece.ui.BoardView;
import com.hexhaki.piece.ui.QuestsView;
import com.hexhaki.piece.wanted.BountyClaim;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * What a player's bounty pays the player who brings them down (wanted/BountyClaim, server/PlayerBounty): more for a greater name, never a
 * fortune, next to nothing for friends who take turns, and nothing off the bounty of the one who fell.
 */
public final class BountyTests {
    private BountyTests() {
    }

    public static void main(String[] args) throws Exception {
        worth();
        farmed();
        server();
        Check.done("BountyTests");
    }

    /** Every bounty there can be pays, from a first one up, more for more, within its bounds. */
    static void worth() {
        Check.that(BountyClaim.hexes(BountyClaim.LEAST - 1, 0) == 0L && BountyClaim.rise(BountyClaim.LEAST - 1, 0) == 0L, "nobody has heard of them");
        long hexes = 0L;
        long rise = 0L;
        for (double b = BountyClaim.LEAST; b < 9.0e18; b *= 1.07) {
            long h = BountyClaim.hexes((long) b, 0);
            long r = BountyClaim.rise((long) b, 0);
            Check.that(h >= hexes && r >= rise && h > 0L && r > 0L, "a greater name pays no less: " + (long) b);
            Check.that(h <= 20_000L && r <= 100_000_000L && r <= b / 10.0 + 1.0, "never a fortune: " + h + " and " + r);
            hexes = h;
            rise = r;
        }
        Check.that(hexes == 20_000L && rise == 100_000_000L, "the greatest pay the most");
        long ten = BountyClaim.hexes(10_000_000L, 0);
        long billion = BountyClaim.hexes(1_000_000_000L, 0);
        Check.that(ten > 700L && ten < 1_200L && billion > 8_000L && billion < 12_000L, "a newcomer's worth some fights, an emperor's a chest: " + ten + ", " + billion);
        String said = BountyClaim.said(ten, 1_000_000L);
        Check.that(said.startsWith(HexRules.say(ten)) && said.contains("on your own bounty") && !BountyClaim.said(5L, 0L).contains("bounty"), "told in a line: " + said);
    }

    /** Five friends who bring each other down in turns, all day: each earns less than two heads' worth in the time a head rests. */
    static void farmed() {
        for (long bounty : new long[] {100_000L, 50_000_000L, 5_000_000_000L}) {
            long all = 0L;
            for (int k = 0; k < 40; k++) {
                all += BountyClaim.hexes(bounty, k);
                Check.that(BountyClaim.hexes(bounty, k + 1) <= BountyClaim.hexes(bounty, k), "each after the first is worth less");
            }
            Check.that(all <= 2L * BountyClaim.hexes(bounty, 0) + 40L, "all of them together less than two: " + all);
        }
        Check.that(BountyClaim.hexes(1_000_000_000L, -3) == BountyClaim.hexes(1_000_000_000L, 0), "never more than the first");
        Check.that(Shares.REST == 3L * 60L * 60L * 20L, "the same head pays again after three hours");
    }

    /** The server: nobody of the crew, nobody in op mode, once a head; the one who fell keeps their bounty; both are told. The quests' messages. */
    static void server() throws Exception {
        String code = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/PlayerBounty.java"));
        for (String must : new String[] {"CrewServer.mates(by, fallen)", "OpMode.on(by)", "OpMode.on(fallen)", "Payouts.pay(level, by.m_20148_(), head);", "Payouts.lately(level, by.m_20148_(), HEAD)",
            "AlertView.Kind.BOUNTY", "Say.to(fallen", "Deed.HEAD"}) {
            Check.that(code.contains(must), "the claim: " + must);
        }
        Check.that(code.indexOf("Payouts.left(") < code.indexOf("Payouts.pay(") && code.indexOf("Payouts.pay(") < code.indexOf("HexServer.earn("), "a head is written down before it is paid");
        Check.that(!code.contains("addRenown(fallen") && !code.contains("addBounty(fallen") && !code.contains("lose"), "nothing off the bounty of the one who fell");
        Check.that(AlertView.Kind.valueOf("BOUNTY") != null && AlertView.Kind.valueOf("QUEST") != null, "both have their banner");
        String net = Files.readString(Path.of("src/main/java/com/hexhaki/piece/network/PieceNetwork.java"));
        Check.that(net.contains("registerMessage(128, S2CBoard.class"), "the board's message");
        // an answer that comes after the board was put away opens nothing: only a touch does
        String quests = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/Quests.java"));
        String boards = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/QuestBoards.java"));
        Check.that(Files.readString(Path.of("src/main/java/com/hexhaki/piece/client/BoardScreen.java")).contains("} else if (m.opens()) {")
            && !quests.contains("town, true)") && boards.contains("show(p, board.island, true)") && boards.indexOf(", true)") == boards.lastIndexOf(", true)"), "a board opens by a touch alone");
        // what a board tells is no more than its message holds, whatever a reader's level and side
        List<Board.Paper> papers = BoardView.sample().papers();
        Check.that(papers.size() <= 64 && papers.stream().allMatch(p -> p.quest() != null), "every paper is a quest");
        Check.that(QuestsView.TRACKED >= 3, "room on the screen for what is carried");
    }
}
