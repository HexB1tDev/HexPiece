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
 * Foxy's Noro Noro no Mi, a Common Paramecia: Noroma photon beams that slow down whatever they hit for 30 seconds. Keys as every fruit's (the attack button the game's own punch: client/noro/NoroFx); the moves are
 * server/NoroMoves, the slowdown and its stored blows server/NoroSlow.
 */
public final class NoroKit extends FruitKit {
    public static final FruitMove PHOTON = new FruitMove("Noroma Photon", "[RMB]", 0, "noro_photon",
        "A burst of pink photons; held, a steady beam. Whatever they touch, even an arrow, moves in extreme slow motion for 30"
            + " seconds.");
    public static final FruitMove SPREAD = new FruitMove("Noroma Spread", "[Z] hold", 0, "noro_spread",
        "Held, a large cone of photons pours out ahead: everything caught in it is slowed.");
    public static final FruitMove MIRROR = new FruitMove("Noroma Mirror", "[X]", 0, "noro_mirror",
        "A mirror stands in the air for a few seconds: shots that hit it are turned back, slowed, and the fruit's own photons"
            + " bounce off it. [X] again sends it flying ahead: it slows whoever it passes over and breaks on what stops it.");
    public static final FruitMove TIMES_UP = new FruitMove("Time's Up", "[C]", 0, "noro_timesup",
        "A snap of the fingers: every slowdown ends, the nearest first, and every blow it held back lands at once, shaking whoever"
            + " stands close.");
    public static final FruitMove FIELD = new FruitMove("Slow Field", "[V]", 0, "noro_field",
        "A dome of photons for 8 seconds: whatever comes into it is slowed, and shots stop in the air. [V] again calls it back: it"
            + " falls in on its middle and drags everybody in it along.");
    public static final FruitMove KINETIC = new FruitMove("Delayed Kinetic Force", "passive", 0, null,
        "Blows on a slowed body do nothing yet: their damage and their push add up, and all land at once when its slowdown ends.");
    public static final List<FruitMove> MOVES = List.of(PHOTON, SPREAD, MIRROR, TIMES_UP, FIELD, KINETIC);

    @Override
    public Fruit fruit() {
        return Fruit.NORO;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind}: 0 a quick key down, 1 up, 2 the attack button, 3 the use button down, 4 up. */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        switch (kind) {
            case 0 -> NoroMoves.press(player, ability);
            case 1 -> NoroMoves.pressUp(player, ability); // Noroma Spread is held
            case 3 -> NoroMoves.use(player);
            case 4 -> NoroMoves.useUp(player);
            default -> {
            }
        }
    }

    @Override
    public void tick(ServerPlayer player) {
        NoroMoves.tick(player);
    }

    @Override
    public void removed(ServerPlayer player) {
        NoroMoves.forget(player);
    }

    @Override
    public void cancel(ServerPlayer player) {
        NoroMoves.forget(player);
    }

    @Override
    public void reset() {
        NoroMoves.clear();
        NoroSlow.clear();
    }
}
