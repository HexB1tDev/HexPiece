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

import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CBubble;
import com.hexhaki.piece.ui.SpeechBubble;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * An NPC says something out loud: a speech bubble over its head for everyone near (network/S2CBubble, client/npc/Bubbles), up long enough to
 * read it (ui/SpeechBubble.ticks). A player's own people are heard by that player only in sight of them ({@link Voice}).
 */
public final class Bubbles {
    /** How far off a voice is told of (blocks). */
    static final double HEARD = 48.0;

    private Bubbles() {
    }

    /** {@code speaker} says {@code text} (nothing for an empty line). */
    public static void say(LivingEntity speaker, String text) {
        say(speaker, text, null);
    }

    /** The same, for everyone near but {@code listener}, who reads it in the conversation itself (client/npc/SeaTalkScreen); null: for all. */
    static void say(LivingEntity speaker, String text, ServerPlayer listener) {
        if (Wreck.wrecked(speaker)) {
            return; // 5.6.7: a sunk ship's crew says nothing to anyone
        }
        if (speaker == null || text == null || text.isBlank()) {
            return;
        }
        if (speaker instanceof com.hexhaki.piece.npc.Child child && !child.age().talks()) {
            // a baby babbles, a toddler has a word or three, whatever they would have to say about it
            text = com.hexhaki.piece.family.ChildLines.own(child.age(), text, text.hashCode(), child.parentFemale() ? "Mom" : "Dad");
        }
        try {
            S2CBubble bubble = new S2CBubble(speaker.m_19879_(), text, SpeechBubble.ticks(text));
            if (!(speaker.m_9236_() instanceof net.minecraft.server.level.ServerLevel level)) {
                return;
            }
            for (ServerPlayer near : level.m_6907_()) {
                if (near != listener && near.m_20280_(speaker) < HEARD * HEARD && (!Voice.own(near, speaker) || Voice.sees(speaker, near))) {
                    PieceNetwork.sendTo(near, bubble);
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "Bubbles.say");
            // words never stop the game
        }
    }
}
