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
package com.hexhaki.piece.ruin;

/**
 * A piece of the world as the works of the old world see it and change it (ruin/Groundwork, ruin/Clearing), its blocks in whatever form it has
 * them: the game's own states on a server, their names in a test or a picture. Whatever is worked out on it is the same in all of them.
 */
public interface Plot<S> {
    /** What a block is to them. Of the ground: earth, sand, natural stone. Wild: a boulder, ice, what no ground nor plant is and no hand made. */
    int AIR = 0;
    int WATER = 1;
    int GROUND = 2;
    int PLANT = 3;
    int TRUNK = 4;
    int LEAVES = 5;
    int SNOW = 6;
    int WILD = 7;
    int MADE = 8;

    S at(int x, int y, int z);

    /** Whether the column is there at all to be asked and changed. */
    default boolean known(int x, int z) {
        return true;
    }

    void set(int x, int y, int z, S to);

    /** The highest level of the column with anything in it. */
    int top(int x, int z);

    int kind(S state);

    /** Whether these are leaves that never fall, as those a hand has set. */
    default boolean placed(S state) {
        return false;
    }

    /** Its name without its states, "minecraft:stone". */
    String name(S state);

    /** The state a text says ("#air" too), turned by quarters. */
    S of(String text, int turn);

    S turned(S state, int turn);

    /** Whether snow lies on the block there. */
    boolean bears(int x, int y, int z);

    /** The level of the top block of the ground, under whatever grows there and whatever water stands on it. */
    default int ground(int x, int z) {
        return this.ground(x, z, (y, state) -> false);
    }

    /** The same, what is {@code not} the ground's passed over too. */
    default int ground(int x, int z, Not<S> not) {
        int y = this.top(x, z);
        for (int k = 0; k < 110; k++, y--) {
            S s = this.at(x, y, z);
            int kind = this.kind(s);
            if ((kind == GROUND || kind == WILD || kind == MADE) && !not.test(y, s)) {
                break;
            }
        }
        return y;
    }

    /** What is passed over on the way down to the ground. */
    interface Not<S> {
        boolean test(int y, S state);
    }

    /** One key for a column. */
    static long key(int x, int z) {
        return (long) x << 32 | z & 0xFFFFFFFFL;
    }
}
