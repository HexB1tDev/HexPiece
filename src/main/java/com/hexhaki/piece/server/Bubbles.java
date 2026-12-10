package com.hexhaki.piece.server;

import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CBubble;
import com.hexhaki.piece.ui.SpeechBubble;
import net.minecraft.world.entity.LivingEntity;

/**
 * 4.7.2 (the owner: "the speech bubbles showing up for everyone, like when they say something ... I want this to be the most immersive
 * fucking mod in the entire world"): an NPC says something out loud: a speech bubble over its head for everyone near (network/S2CBubble,
 * client/npc/Bubbles), up long enough to read it (ui/SpeechBubble.ticks).
 */
public final class Bubbles {
    private Bubbles() {
    }

    /** {@code speaker} says {@code text} (nothing for an empty line). */
    public static void say(LivingEntity speaker, String text) {
        if (Wreck.wrecked(speaker)) {
            return; // 5.6.7: a sunk ship's crew says nothing to anyone
        }
        if (speaker == null || text == null || text.isBlank()) {
            return;
        }
        try {
            PieceNetwork.around(speaker, new S2CBubble(speaker.m_19879_(), text, SpeechBubble.ticks(text)));
        } catch (RuntimeException failure) {
            // words never stop the game
        }
    }
}
