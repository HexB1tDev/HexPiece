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
package com.hexhaki.piece.npc;

import com.hexhaki.piece.cooking.Seafood;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

/**
 * What a sea beast gives up when it dies, of HexPiece's Sea Living food (cooking/Seafood): raw cuts of the sea's wildlife it swallowed
 * (the harvest of the sharks, the bluefin, the grouper, the manta and the giant fish) and a few ready dishes it took from ships. Pure: the
 * dice come in ({@code roll.applyAsInt(n)}: 0 to n-1).
 */
public final class BeastSpoils {
    /** Raw cuts: at least this many, up to this many more; dishes: at least this many, up to this many more (a Lord: twice each). */
    public static final int FISH = 5;
    public static final int FISH_MORE = 5;
    public static final int DISHES = 1;
    public static final int DISHES_MORE = 3;

    private BeastSpoils() {
    }

    /** The ids of the foods dropped (one item each), the Lord's twice as many; {@code looting} adds a fish a level. */
    public static List<String> pick(boolean lord, int looting, IntUnaryOperator roll) {
        List<Seafood.Food> fish = Seafood.seaHarvest();
        List<Seafood.Food> dishes = Seafood.dishes();
        int times = lord ? 2 : 1;
        int fishes = (FISH + roll.applyAsInt(FISH_MORE + 1)) * times + Math.max(0, looting);
        int plates = (DISHES + roll.applyAsInt(DISHES_MORE + 1)) * times;
        List<String> out = new ArrayList<>();
        for (int i = 0; i < fishes && !fish.isEmpty(); i++) {
            out.add(fish.get(roll.applyAsInt(fish.size())).id());
        }
        for (int i = 0; i < plates && !dishes.isEmpty(); i++) {
            out.add(dishes.get(roll.applyAsInt(dishes.size())).id());
        }
        return out;
    }
}
