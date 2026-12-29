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
package com.hexhaki.piece.client.npc;

import com.hexhaki.piece.client.ClientMemory;
import com.hexhaki.piece.landing.Column;
import com.hexhaki.piece.npc.SeaFighter;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;

/**
 * Marines marching in step (server/LandingServer): the stride of everybody in the ranks is the world's clock's (landing/Column.stride),
 * eased into from their own as they fall in, and back to it as they break ranks.
 */
final class Ranks {
    /** A whole cycle of the legs along the game's limb swing. */
    private static final float CYCLE = (float) (Math.PI * 2.0 / 0.6662);
    /** Ticks to fall into step, or out of it. */
    private static final float EASE = 9.0F;
    /** By entity: its own age when last drawn, and how far in step it was. */
    private static final Map<Integer, float[]> IN = ClientMemory.of(new HashMap<>());

    private Ranks() {
    }

    static boolean marching(LivingEntity body) {
        return body instanceof SeaFighter fighter && fighter.drill() == SeaFighter.MARCHES;
    }

    /** The limb swing {@code body} is drawn at, {@code own} its own by the game, {@code age} ticks old. */
    static float swing(LivingEntity body, float own, float age) {
        float[] in = IN.get(body.m_19879_());
        boolean marching = marching(body);
        if (in == null) {
            if (!marching) {
                return own;
            }
            if (IN.size() > 256) {
                IN.clear(); // (of worlds long left)
            }
            IN.put(body.m_19879_(), in = new float[] {age, 0.0F});
        }
        float past = age < in[0] || age - in[0] > 40.0F ? 40.0F : age - in[0];
        in[0] = age;
        in[1] = Math.max(0.0F, Math.min(1.0F, in[1] + (marching ? past : -past) / EASE));
        if (in[1] <= 0.0F) {
            IN.remove(body.m_19879_());
            return own;
        }
        double time = body.m_9236_().m_46467_() + (double) (age - (float) Math.floor(age));
        return shared(own, Column.stride(time), in[1]);
    }

    /** From {@code own} towards {@code one} the shorter way round the cycle, {@code into} (0 to 1) of it. */
    static float shared(float own, float one, float into) {
        float off = (one - own) % CYCLE;
        off = off > CYCLE * 0.5F ? off - CYCLE : off < -CYCLE * 0.5F ? off + CYCLE : off;
        return own + off * into * into * (3.0F - 2.0F * into);
    }
}
