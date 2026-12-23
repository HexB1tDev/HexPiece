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
 * 3.3.6 (the owner: "Horo Horo No Mi (common) ... Negative Hollow ... Mini Hollow / Ghost Bomb ... Toku Hollow ... Ghost Doppelgänger &
 * Astral Projection ... Ghost Network"; the keys asked and accepted as proposed, docs/handoff 8zw): Perona's Horo Horo no Mi, a
 * Paramecia. The attack button is the game's own punch (client/horo/HoroFx); the moves are server/HoroMoves, the ghosts horo/HoroArt.
 */
public final class HoroKit extends FruitKit {
    public static final FruitMove NEGATIVE = new FruitMove("Negative Hollow", "[RMB]", 0, "horo_negative",
        "A ghost that floats through walls and bodies. Whoever it passes through falls into despair, then Gloom for eight"
            + " seconds: blind, slow and mostly missing. Held, up to five.");
    public static final FruitMove MINI = new FruitMove("Mini Hollow", "[Z]", 0, "horo_mini",
        "Four little ghosts fly to the nearest foes and cling to them. Press again to burst them all (they burst by themselves after six"
            + " seconds).");
    public static final FruitMove TOKU = new FruitMove("Toku Hollow", "[X]", 0, "horo_toku",
        "A giant grinning ghost floats out ahead. Pressed again, or on touching someone or a wall, it explodes.");
    public static final FruitMove ASTRAL = new FruitMove("Astral Projection", "[C]", 0, "horo_astral",
        "The spirit leaves the body for up to twenty seconds, unseen by mobs and beyond harm, and still strikes, mines and uses"
            + " the fruit. The body left behind can be struck. Again: back in it.");
    public static final FruitMove NETWORK = new FruitMove("Ghost Network", "[V]", 0, "horo_network",
        "Six ghosts keep watch for thirty seconds: every living thing within 48 blocks glows, seen through walls.");
    public static final List<FruitMove> MOVES = List.of(NEGATIVE, MINI, TOKU, ASTRAL, NETWORK);

    @Override
    public Fruit fruit() {
        return Fruit.HORO;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind}: 0 a quick key down, 1 up, 2 the attack button, 3 the use button down, 4 up. */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        switch (kind) {
            case 0 -> HoroMoves.press(player, ability);
            case 3 -> HoroMoves.use(player);
            case 4 -> HoroMoves.useUp(player);
            default -> {
            }
        }
    }

    @Override
    public void tick(ServerPlayer player) {
        HoroMoves.tick(player);
    }

    @Override
    public void removed(ServerPlayer player) {
        HoroMoves.forget(player);
    }

    @Override
    public void cancel(ServerPlayer player) {
        HoroMoves.forget(player);
    }

    @Override
    public void reset() {
        HoroMoves.clear();
    }
}
