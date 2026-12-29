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

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The last line before a failure reaches the game. Every event handler, creature tick and item tick of the mod, all it draws
 * (client/DrawGuard) and whatever else the game calls it by runs inside a catch that the build writes round it (patch/Guarded), and every
 * command inside one of its own (server/PieceCommands): what fails is reported here with its cause and left undone, and the server and
 * everyone on it go on. An exception out of a tick stops a Minecraft server, and out of
 * a creature's tick it stops it again at every restart.
 */
public final class Guard {
    /** The same place failing again is reported once in so many times (a minute of ticks): the log stays readable. */
    static final int AGAIN = 1200;
    private static final Map<String, Integer> FAILED = new ConcurrentHashMap<>();
    /** Where a report goes: the mod's log. */
    static BiConsumer<String, Throwable> report = (text, failure) -> HexPiece.LOGGER.error(text, failure);

    private Guard() {
    }

    /** {@code where} failed with {@code failure}: reported, not thrown on. An error the machine cannot go on from is thrown on. */
    public static void failed(Throwable failure, String where) {
        if (fatal(failure)) {
            throw (Error) failure;
        }
        int times = FAILED.merge(where, 1, Integer::sum);
        if (reported(times)) {
            report.accept("HexPiece: " + where + " failed (" + times + " so far) and was left undone; the game goes on", failure);
        }
    }

    /** Out of memory and the like: nothing can go on after it. A call without end and a class that cannot be linked can be left undone. */
    public static boolean fatal(Throwable failure) {
        return failure instanceof VirtualMachineError && !(failure instanceof StackOverflowError);
    }

    /** Whether the {@code times}-th failure of one place is written to the log. */
    public static boolean reported(int times) {
        return times == 1 || times % AGAIN == 0;
    }

    /** What comes of using a thing whose use failed: nothing, the hand as it was. */
    public static InteractionResultHolder<ItemStack> passed(Player player, InteractionHand hand) {
        return InteractionResultHolder.m_19098_(player.m_21120_(hand));
    }
}
