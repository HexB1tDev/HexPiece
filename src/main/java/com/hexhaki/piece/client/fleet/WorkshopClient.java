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
package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.fleet.Workshop;
import java.util.ArrayList;
import java.util.List;

/**
 * 6.6.3: the player's workshop queue as last sent (network/S2CWorkshop), and the piece being worked on counted down since, a tick every
 * twentieth of a second, so the shipwright's menu's bars fill smoothly between the server's words.
 */
public final class WorkshopClient {
    private WorkshopClient() {
    }

    private static List<Workshop.Job> latest = List.of();
    private static long at = System.nanoTime();

    public static void accept(List<Workshop.Job> jobs) {
        latest = List.copyOf(jobs);
        at = System.nanoTime();
    }

    /** The queue now: the first piece worked on for the time since the server's word (never past done: it says when it is). */
    public static List<Workshop.Job> now() {
        List<Workshop.Job> out = new ArrayList<>(latest);
        if (!out.isEmpty()) {
            int ticks = (int) ((System.nanoTime() - at) / 50_000_000L);
            Workshop.Job head = out.get(0);
            out.set(0, new Workshop.Job(head.kind(), head.id(), head.total(), Math.max(1, head.left() - ticks)));
        }
        return out;
    }
}
