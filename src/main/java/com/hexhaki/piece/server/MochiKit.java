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

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitKit;
import com.hexhaki.fruit.FruitMove;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;

/**
 * 3.5.5 (the owner: "Next research katakuris mochi fruit and add it ... Legendary fruit"): Charlotte Katakuri's Mochi Mochi no Mi, a
 * Special Paramecia. 3.6.3 (the owner: "I WANT THE OTHER MOVES, all of them, I want yours gone"; their answers: "Dough base + V2
 * awakened", keep the left-click punches): the moves are the reference's (docs/handoff/next-ai-3.6.0.md M and N), the art our own. The
 * moves are server/MochiMoves, the art mochi/MochiArt, MochiDraw and MochiV2. M turns on the Awakening: its own set, the reference's
 * DoughV2 (3.6.4), in the same keys.
 */
public final class MochiKit extends FruitKit {
    public static final FruitMove PUNCH = new FruitMove("Mochi Punch", "[LMB]", 0, null,
        "The arm stretches out as mochi and slams whoever is ahead, far further than a fist reaches.");
    public static final FruitMove GRILLED = new FruitMove("Grilled Mochi", "[Z] hold", 0, "mochi_yaki",
        "Held, the forearm swells into a great mass of mochi. Let go, the fist flies on a jet of fire, carries whoever it hits"
            + " along and explodes. Held longer, a bigger blast.");
    public static final FruitMove MUDDLE = new FruitMove("Mochi Muddle", "[X]", 0, "mochi_muddle",
        "A trail of mochi pours out ahead: whoever it reaches is stuck fast and hurt.");
    public static final FruitMove LOTUS = new FruitMove("Lotus Mochi Combo", "[C]", 0, "mochi_lotus",
        "A puddle of mochi up to 25 blocks off holds whoever is on it, and a massive spiked claw bursts up out of it. Bigger"
            + " with Armament.");
    public static final FruitMove CHESTNUT = new FruitMove("Chestnut Mochi", "[V]", 0, "mochi_chestnut",
        "A spiked donut of mochi rises over the shoulder for five seconds and shoots spikes at whoever is nearest.");
    public static final FruitMove ANEMONE = new FruitMove("Mochi Anemone", "[B] hold", 0, "mochi_anemone",
        "Held, donuts of mochi gather overhead and Haki fists punch down out of them, holding and battering whoever is caught.");
    public static final FruitMove BUZZ_CUT = new FruitMove("Buzz Cut Mochi", "[N]", 0, "mochi_buzzcut",
        "The body rolls forward as a giant donut of mochi: whoever it catches is stuck to the arm, now a giant spiked club, and"
            + " slammed into the ground.");
    public static final FruitMove AWAKEN = new FruitMove("Awakening", "[M]", 0, "mochi_awaken",
        "The Mochi Awakening, on and off: every key becomes one of its moves.");
    /** The owner: "I don't want the M1s. I just want default Minecraft M1s ... I don't want this trident": awakened, the game's own punch. */
    public static final FruitMove FIST = new FruitMove("Fist", "[LMB]", 0, null,
        "The Awakening's left click is the game's own punch (Power Mochi's fists while its donuts are out).");
    public static final FruitMove LANCE = new FruitMove("Grilled Lance", "[Z] hold", 0, "mochi_lance",
        "Held, the arm swells into a great ball of burning Haki mochi. Let go, it is driven into whoever is ahead, burns in"
            + " them and explodes twice.");
    public static final FruitMove LASSO = new FruitMove("Elastic Lasso", "[X]", 0, "mochi_lasso",
        "A lasso of mochi whirled and thrown: whoever it catches is yanked back.");
    public static final FruitMove OBLIVION = new FruitMove("Oblivion", "[C]", 0, "mochi_oblivion",
        "A stomp: mochi erupts round whoever is ahead, holds them in its walls, then bursts.");
    public static final FruitMove POWER = new FruitMove("Power Mochi", "[V]", 0, "mochi_power",
        "Two burning donuts of mochi stand at the shoulders for twenty seconds: the left click becomes their long Haki fists.");
    public static final FruitMove STORM = new FruitMove("Blazing Storm", "[B]", 0, "mochi_storm",
        "Six burning Haki arms batter the place in sight over and over and end in one great strike.");
    public static final FruitMove SCORCH = new FruitMove("Scorching Buzz Cut", "[N] hold", 0, "mochi_scorch",
        "Held, a burning spiked wheel of mochi rolls over everyone it meets. Let go, they are whirled round in a ring of fire"
            + " and slammed down in a far bigger blast.");
    /** The moves as the panel and the Ability Book list them. */
    public static final List<FruitMove> MOVES = List.of(PUNCH, GRILLED, MUDDLE, LOTUS, CHESTNUT, ANEMONE, BUZZ_CUT, AWAKEN);
    /** 3.6.4: the awakened set (the reference's DoughV2) in the base kit's places. */
    public static final List<FruitMove> AWAKENED = List.of(FIST, LANCE, LASSO, OBLIVION, POWER, STORM, SCORCH, AWAKEN);
    /** Every move (the energy list, the tests). */
    public static final List<FruitMove> ALL = List.of(PUNCH, GRILLED, MUDDLE, LOTUS, CHESTNUT, ANEMONE, BUZZ_CUT, AWAKEN, LANCE, LASSO,
        OBLIVION, POWER, STORM, SCORCH);

    @Override
    public Fruit fruit() {
        return Fruit.MOCHI;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind}: 0 a quick key down, 1 up, 2 the attack button, 3 the use button down, 4 up. */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        switch (kind) {
            case 0 -> MochiMoves.press(player, ability);
            case 1 -> MochiMoves.pressUp(player, ability);
            case 2 -> MochiMoves.punch(player);
            default -> {
            }
        }
    }

    @Override
    public void tick(ServerPlayer player) {
        MochiMoves.tick(player);
    }

    @Override
    public void removed(ServerPlayer player) {
        MochiMoves.forget(player);
    }

    @Override
    public void cancel(ServerPlayer player) {
        MochiMoves.forget(player);
    }

    @Override
    public void reset() {
        MochiMoves.clear();
    }
}
