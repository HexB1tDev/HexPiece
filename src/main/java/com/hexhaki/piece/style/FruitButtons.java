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
package com.hexhaki.piece.style;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Which mouse button a Devil Fruit takes from an empty hand (pure; client/PieceHooks asks it for the button pressed). A button is the
 * fruit's only while the form its eater is in has a move on it that is open to them; any other time it is the game's own: the attack
 * button punches and mines, the use button opens doors and chests and uses what it is aimed at.
 */
public final class FruitButtons {
    /** What a move's key begins with when it is on the attack button, and on the use button. */
    static final String ATTACK = "[LMB]";
    static final String USE = "[RMB]";

    /**
     * The fruits with no move on the attack button that still take it, to hand it back as the game's own punch unless one of their moves
     * has the hand just then (a fist that gathers a quake, an arm iced over, a body turned to light): the {@code punch} handlers of
     * PikaFx, GuraFx, NoroFx, HieFx, MaguFx and HoroFx.
     */
    static final Set<Fruit> HANDS_BACK = EnumSet.of(Fruit.PIKA, Fruit.GURA, Fruit.NORO, Fruit.HIE, Fruit.MAGU, Fruit.HORO);

    private FruitButtons() {
    }

    /** Whether {@code move} is on the attack button ({@code attack}) or the use button. */
    public static boolean on(FruitMove move, boolean attack) {
        return move.key().startsWith(attack ? ATTACK : USE);
    }

    /** Whether {@code fruit} takes the button: {@code moves} are those of the form its eater is in, {@code open} which of them they have. */
    public static boolean takes(Fruit fruit, List<FruitMove> moves, Predicate<FruitMove> open, boolean attack) {
        if (attack && HANDS_BACK.contains(fruit)) {
            return true;
        }
        for (FruitMove move : moves) {
            if (on(move, attack) && open.test(move)) {
                return true;
            }
        }
        return false;
    }
}
