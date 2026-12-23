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

import com.hexhaki.fruit.FruitData;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.piece.progress.MoveBook;
import net.minecraft.server.level.ServerPlayer;

/**
 * The rests of the fruits' moves, the one thing that holds a move back: each move is ready once its last use has rested
 * (progress/MoveBook says how long, the stronger the longer), and every kit begins a rest here. The rests are the original's own cooldowns
 * (FruitData), so its board and its op mode read them as ever. A transformation rests a while after it is let go ({@link #let}).
 */
public final class MoveRests {
    /** How long a form rests after it is let go, and an awakening (ticks). */
    static final int FORM = 200;
    static final int AWAKENING = 1200;

    private MoveRests() {
    }

    /** Whether {@code move} has rested. */
    public static boolean ready(ServerPlayer player, FruitMove move) {
        return move.cooldown() == null || FruitData.ready(player, move.cooldown());
    }

    /**
     * {@code move} thrown: it rests, {@code asked} what the move itself asks for (its share of a full charge is read from it), and
     * whoever sees it has a word to say. The sand's moves rest a quarter less on sand.
     */
    public static void start(ServerPlayer player, FruitMove move, int asked) {
        if (move == null || move.cooldown() == null) {
            return;
        }
        PowerTalk.used(player, com.hexhaki.piece.npc.PowerLines.power(move.cooldown()), MoveBook.weight(move).might);
        rest(player, move, asked);
    }

    /** The same with nothing said (a held move's rest, counted from its end). */
    public static void rest(ServerPlayer player, FruitMove move, int asked) {
        FruitData.cooldown(player, move.cooldown(), (int) Math.round(MoveBook.rest(move, asked) * SunaMoves.haste(player, move)));
    }

    /** A move that came to nothing (a grab that closed on air, a whirl let go as it rose): a short wait of {@code ticks}, not its rest. */
    public static void brief(ServerPlayer player, FruitMove move, int ticks) {
        FruitData.cooldown(player, move.cooldown(), ticks);
    }

    /** Whether a transformation ({@code awakening}: the fruit's last) has rested since it was last let go. */
    public static boolean formReady(ServerPlayer player, boolean awakening) {
        return FruitData.ready(player, awakening ? MoveBook.AWAKENING_REST : MoveBook.FORM_REST);
    }

    /** A transformation let go: it rests. */
    public static void let(ServerPlayer player, boolean awakening) {
        FruitData.cooldown(player, awakening ? MoveBook.AWAKENING_REST : MoveBook.FORM_REST,
            (int) Math.round((awakening ? AWAKENING : FORM) * com.hexhaki.piece.progress.ProgressConfig.get().cooldowns));
        com.hexhaki.fruit.FruitServer.sync(player);
    }
}
