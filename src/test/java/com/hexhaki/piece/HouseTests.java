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
import com.hexhaki.piece.town.Works;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

/** The towns' houses and works (town/House, town/Works): of the game's own blocks, nothing in the air, every room walked to from the street, no two alike. */
public final class HouseTests {
    private HouseTests() {
    }

    static final int EACH = 100;
    /** So many of each trade's house, and of each of the town's works, in each look. */
    static final int TRADES = 4;

    public static void main(String[] args) throws Exception {
        RuinTests.blocks();
        List<String> wrong = Collections.synchronizedList(new ArrayList<>());
        Set<Integer> looks = Collections.synchronizedSet(new HashSet<>());
        House.Look[] all3 = House.Look.values();
        House.Kind[] kinds = House.Kind.values();
        int homes = EACH * all3.length;
        IntStream.range(0, homes + kinds.length * all3.length * TRADES).parallel().forEach(i -> {
            House.Look look = all3[i % all3.length];
            House.Kind kind = i < homes ? House.Kind.HOME : kinds[(i - homes) / all3.length % kinds.length];
            long seed = i * 7919L + 3;
            String who = kind + " " + look + " " + seed + ": ";
            try {
                Carving of = Carving.of(House.of(kind, look, seed), Find.DEEP);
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
        // the rest of a town: the pier alone has no dry ground round it to walk in from
        IntStream.range(0, Works.values().length * all3.length * TRADES).parallel().forEach(i -> {
            Works what = Works.values()[i / all3.length % Works.values().length];
            House.Look look = all3[i % all3.length];
            long seed = i * 104729L + 11;
            String who = what + " " + look + " " + seed + ": ";
            try {
                RuinTests.building(Carving.of(Works.of(what, look, seed), Find.DEEP), seed, who, wrong);
            } catch (RuntimeException failure) {
                wrong.add(who + failure);
            }
        });
        Collections.sort(wrong);
        for (String one : wrong.subList(0, Math.min(40, wrong.size()))) {
            System.out.println("  " + one);
        }
        Check.that(wrong.isEmpty(), wrong.size() + " things wrong with the houses");
        Check.that(looks.size() == homes + kinds.length * all3.length * TRADES, "no two houses are alike: " + looks.size());
        Check.done("HouseTests");
    }
}
