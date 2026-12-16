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
package com.hexhaki.piece.lucci;

import java.util.HashMap;
import java.util.Map;

/**
 * Which players a client sees in which of the Neko Neko no Mi's forms (told by server/LucciServer, kept by client/lucci/LucciFx), for
 * the size event server/LucciServer answers on both sides: in this common package so the server's class names no client class.
 */
public final class LucciBodies {
    private static final Map<Integer, Integer> CLIENT = new HashMap<>();

    private LucciBodies() {
    }

    /** The form a client sees the player {@code id} in ({@link LucciForm#HUMAN} if none). */
    public static synchronized int client(int id) {
        Integer phase = CLIENT.get(id);
        return phase == null ? LucciForm.HUMAN : phase;
    }

    public static synchronized void client(int id, int phase) {
        if (phase == LucciForm.HUMAN) {
            CLIENT.remove(id);
        } else {
            CLIENT.put(id, phase);
        }
    }

    public static synchronized void clear() {
        CLIENT.clear();
    }

    /** The body a form needs: the awakened form's from the awakening on, the hybrid's otherwise (0 width: the human's own). */
    public static float[] size(int phase) {
        return switch (phase) {
            case LucciForm.SHIFT, LucciForm.HYBRID, LucciForm.REVERT_HYBRID -> new float[] {LucciRules.HYBRID_WIDTH, LucciRules.HYBRID_HEIGHT,
                LucciRules.HYBRID_EYE};
            case LucciForm.AWAKENING, LucciForm.AWAKENED, LucciForm.REVERT_AWAKENED -> new float[] {LucciRules.AWAKENED_WIDTH,
                LucciRules.AWAKENED_HEIGHT, LucciRules.AWAKENED_EYE};
            default -> new float[] {0.0F, 0.0F, 0.0F};
        };
    }
}
