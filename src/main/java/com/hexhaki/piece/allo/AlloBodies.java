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
package com.hexhaki.piece.allo;

import java.util.HashMap;
import java.util.Map;

/**
 * Which players a client sees in which of the Ryu Ryu no Mi's forms (told by server/AlloServer, kept by client/allo/AlloFx), for the
 * size event server/AlloServer answers on both sides: in this common package so the server's class names no client class.
 */
public final class AlloBodies {
    private static final Map<Integer, Integer> CLIENT = new HashMap<>();

    private AlloBodies() {
    }

    /** The form a client sees the player {@code id} in ({@link AlloForm#HUMAN} if none). */
    public static synchronized int client(int id) {
        Integer phase = CLIENT.get(id);
        return phase == null ? AlloForm.HUMAN : phase;
    }

    public static synchronized void client(int id, int phase) {
        if (phase == AlloForm.HUMAN) {
            CLIENT.remove(id);
        } else {
            CLIENT.put(id, phase);
        }
    }

    public static synchronized void clear() {
        CLIENT.clear();
    }

    /** The body a phase needs (width, height, eyes): the beast's while it is big, the hybrid's otherwise (0 width: the human's own). */
    public static float[] size(int phase) {
        if (phase == AlloForm.HUMAN) {
            return new float[] {0.0F, 0.0F, 0.0F};
        }
        boolean beast = AlloForm.big(phase);
        return new float[] {AlloRules.width(beast), AlloRules.height(beast), AlloRules.eye(beast)};
    }
}
