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
package com.hexhaki.piece.ushi;

import java.util.HashSet;
import java.util.Set;

/**
 * The players a client knows to be the giraffe hybrid (by entity id), kept here, outside the client package, so the size event
 * (server/UshiServer.size, which runs on both sides) can read the client's own list without naming a client class. Written only by
 * client/ushi/UshiFx as the server tells it.
 */
public final class UshiBodies {
    private static final Set<Integer> CLIENT = new HashSet<>();

    private UshiBodies() {
    }

    public static synchronized boolean client(int id) {
        return CLIENT.contains(id);
    }

    public static synchronized void client(int id, boolean hybrid) {
        if (hybrid) {
            CLIENT.add(id);
        } else {
            CLIENT.remove(id);
        }
    }

    public static synchronized void clear() {
        CLIENT.clear();
    }
}
