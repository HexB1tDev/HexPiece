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
 * The Ushi Ushi no Mi, Model: Giraffe (Kaku's fruit), an Uncommon Zoan, in the original's fruit system (its enum's USHI,
 * PiecePatch.uoFruit). Its moves: as a human Z the hybrid, X Shigan, C Rankyaku, V Soru, B Heavy One-Two; as the hybrid Z back,
 * M1 its long-reach punches, X Bigan, C the neck sweep, V Sky Slicer, B the axe kick (server/UshiMoves, ushi/UshiRules). A key shared by
 * a human and a hybrid move is the form's; each move keeps its own cooldown through every change of form.
 */
public final class UshiKit extends FruitKit {
    public static final FruitMove FORM = new FruitMove("Giraffe Hybrid", "[Z]", 0, null,
        "Kaku's giraffe hybrid, a towering body with a long neck and hooves, out of the body in a puff of dust; Z again and it is the human"
            + " once more. The sea takes it away.");
    public static final FruitMove SHIGAN = new FruitMove("Shigan", "[X]", 0, "ushi_shigan",
        "A finger driven into the first foe within 3 blocks ahead like a bullet: a quick strike that barely moves them.");
    public static final FruitMove RANKYAKU = new FruitMove("Rankyaku", "[C]", 0, "ushi_rankyaku",
        "A standing kick so fast the air it cuts flies on: one thin, pale-blue crescent thrown 10 blocks where aimed, stopped by solid"
            + " ground.");
    public static final FruitMove SORU = new FruitMove("Soru", "[V]", 0, "ushi_soru",
        "The ground kicked ten times in a blink: a dash of 8 blocks the way the body moves (ahead when still), stopped by walls.");
    public static final FruitMove ONE_TWO = new FruitMove("Heavy One-Two", "[B]", 0, "ushi_one_two",
        "A short jab that keeps the foe in reach, then a heavier cross that throws them 2 blocks back.");
    public static final FruitMove PUNCHES = new FruitMove("Hybrid: Long-Reach Punches", "[LMB]", 0, null,
        "As the hybrid: a jab and then a cross with the long arms, each reaching 4.5 blocks. One click, one blow.");
    public static final FruitMove BIGAN = new FruitMove("Hybrid: Bigan", "[X]", 0, "ushi_bigan",
        "As the hybrid: the head drawn back and the square nose fired straight ahead, striking the first foe within 7 blocks hard and"
            + " throwing them 2 blocks.");
    public static final FruitMove SWEEP = new FruitMove("Hybrid: Giraffe Neck Sweep", "[C]", 0, "ushi_sweep",
        "As the hybrid: the long neck wound to one side and swung across the front, through a wide arc 6 blocks out, throwing every foe it"
            + " meets aside.");
    public static final FruitMove SKY = new FruitMove("Hybrid: Rankyaku Sky Slicer", "[V]", 0, "ushi_sky",
        "As the hybrid: a hoof kicked high throws a pale-blue blade of air 3 blocks wide that flies 16 blocks, cutting through every foe"
            + " once and stopped by terrain.");
    public static final FruitMove AXE = new FruitMove("Hybrid: Giraffe Axe Kick", "[B]", 0, "ushi_axe",
        "As the hybrid: one hoof raised high and the heel brought down 2 blocks ahead, striking everything within 3 blocks hard and"
            + " staggering those at its middle.");
    public static final List<FruitMove> HUMAN = List.of(FORM, SHIGAN, RANKYAKU, SORU, ONE_TWO);
    public static final List<FruitMove> HYBRID = List.of(FORM, PUNCHES, BIGAN, SWEEP, SKY, AXE);
    public static final List<FruitMove> MOVES = List.of(FORM, SHIGAN, RANKYAKU, SORU, ONE_TWO, PUNCHES, BIGAN, SWEEP, SKY, AXE);

    @Override
    public Fruit fruit() {
        return Fruit.USHI;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind}: 0 a quick key down, 1 up, 2 the attack button (each click), 3 and 4 the use button. */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        if (kind == 0 && ability == FORM.slot()) {
            UshiServer.toggle(player);
        } else if (kind == 0) {
            UshiMoves.press(player, ability);
        } else if (kind == 2) {
            UshiMoves.click(player);
        }
    }

    @Override
    public void cancel(ServerPlayer player) {
        UshiMoves.forget(player);
        UshiServer.restore(player, true);
    }

    @Override
    public void removed(ServerPlayer player) {
        UshiServer.restore(player, false);
    }

    @Override
    public void reset() {
        UshiMoves.clear();
    }
}
