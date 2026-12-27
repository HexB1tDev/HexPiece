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

import com.hexhaki.piece.ruin.Carving;
import com.hexhaki.piece.ruin.Find;
import com.hexhaki.piece.town.House;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

/** The towns' houses (town/House): of the game's own blocks, nothing in the air, every room walked to from the street, no two alike. */
public final class HouseTests {
    private HouseTests() {
    }

    static final int EACH = 100;

    public static void main(String[] args) throws Exception {
        RuinTests.blocks();
        List<String> wrong = Collections.synchronizedList(new ArrayList<>());
        Set<Integer> looks = Collections.synchronizedSet(new HashSet<>());
        IntStream.range(0, EACH * House.Look.values().length).parallel().forEach(i -> {
            House.Look look = House.Look.values()[i % House.Look.values().length];
            long seed = i * 7919L + 3;
            String who = look + " " + seed + ": ";
            try {
                Carving of = Carving.of(House.of(look, seed), Find.DEEP);
                RuinTests.building(of, seed, who, wrong);
                int all = 17;
                int chests = 0;
                for (int k = 0; k < of.nx * of.ny * of.nz; k++) {
                    String s = of.block(of.x0 + k % of.nx, of.y0 + k / of.nx / of.nz, of.z0 + k / of.nx % of.nz);
                    all = all * 31 + s.hashCode();
                    chests += s.startsWith("minecraft:chest") ? 1 : 0;
                }
                looks.add(all);
                if (chests < 1) {
                    wrong.add(who + "nothing is kept in it");
                }
            } catch (RuntimeException failure) {
                wrong.add(who + failure);
            }
        });
        Collections.sort(wrong);
        for (String one : wrong.subList(0, Math.min(40, wrong.size()))) {
            System.out.println("  " + one);
        }
        Check.that(wrong.isEmpty(), wrong.size() + " things wrong with the houses");
        Check.that(looks.size() == EACH * House.Look.values().length, "no two houses are alike: " + looks.size());
        Check.done("HouseTests");
    }
}
