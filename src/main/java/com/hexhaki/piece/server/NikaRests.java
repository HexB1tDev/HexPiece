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

import com.hexhaki.devilfruit.data.GearData;
import com.hexhaki.devilfruit.data.GearUpgrade;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.gomu.GomuClock;
import com.hexhaki.piece.progress.MoveBook;
import net.minecraft.server.level.ServerPlayer;

/**
 * The rests of the Nika fruit's moves, as MoveRests keeps the other fruits': progress/MoveBook says how long, the fruit's Tempo shortens
 * it. They are kept where the original keeps its own ({@code cd_} and a name, GearData), so its own checks read them, and each is told to
 * its user's board as it begins and on coming back.
 */
public final class NikaRests {
    /** A rest: its name in GearData, its move in the book, its number on the board (gomu/GomuClock). */
    enum Rest {
        JET("gomuJet", "nika_pistol", GomuClock.JET), ROCKET("gomuRocket", "nika_rocket", GomuClock.ROCKET),
        FLURRY("gomuFlurry", "nika_gatling", GomuClock.FLURRY), ROPE("gomuRope", "nika_swing", GomuClock.ROPE),
        BALL("goofBall", "nika_ball", GomuClock.BALL), DAWN("dawnWhip", "nika_dawn", GomuClock.DAWN),
        GIANT("gigante", "nika_giant", GomuClock.GIANT), WORLD("rubberWorld", "nika_world", GomuClock.WORLD),
        BOLT("stormBolt", "nika_bolt", GomuClock.BOLT), STAR("starGun", "nika_star", GomuClock.STAR),
        BAJRANG("bajrang", "nika_bajrang", GomuClock.BAJRANG);

        final String name;
        final String move;
        final int number;

        Rest(String name, String move, int number) {
            this.name = name;
            this.move = move;
            this.number = number;
        }

        static Rest of(String name) {
            for (Rest r : values()) {
                if (r.name.equals(name)) {
                    return r;
                }
            }
            return null;
        }

        static Rest of(int number) {
            for (Rest r : values()) {
                if (r.number == number) {
                    return r;
                }
            }
            return null;
        }
    }

    private NikaRests() {
    }

    /** The original's {@code GearServerController.setCooldown}: {@code name} rests, {@code asked} ticks unless the book says how long. */
    public static void set(ServerPlayer player, String name, long asked) {
        Rest rest = Rest.of(name);
        long ticks = rest == null ? asked : MoveBook.rest(MoveBook.line(rest.move), (int) Math.min(Integer.MAX_VALUE, asked));
        ticks = Math.max(1L, Math.round(ticks * (1.0 - 0.32 * GearData.rank01(player, GearUpgrade.TEMPO))));
        GearData.longValue(player, "cd_" + name, GomuMoves.now(player) + ticks);
        if (rest != null) {
            GomuMoves.resting(player, rest.number, "cd_" + name);
        }
    }

    /** {@code rest} begins. */
    static void begin(ServerPlayer player, Rest rest, int asked) {
        set(player, rest.name, asked);
    }

    /** Whether {@code rest} is over (or its user knows no rests: op mode). */
    static boolean over(ServerPlayer player, Rest rest) {
        return GearData.longValue(player, "cd_" + rest.name) <= GomuMoves.now(player) || HakiServerController.noCooldowns(player);
    }

    /** Coming back: the board shows again how long each still rests. */
    static void told(ServerPlayer player) {
        for (Rest rest : Rest.values()) {
            GomuMoves.resting(player, rest.number, "cd_" + rest.name);
        }
    }
}
