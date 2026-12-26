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
import com.hexhaki.piece.cosy.KneelScene;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;

/**
 * Hand in hand (npc/NearGame) one scene follows another at any moment: the partner's body goes over from the pose it was last drawn in to
 * the next one's, as the player's does between two clips, in place of a jump.
 */
final class GestureFade {
    private static final class Shown {
        Gesture gesture = Gesture.NONE;
        int start;
        float[][] last;
        float[][] from;
        double since;
        double seen;
        /** It has been at one of the things two do hand in hand since. */
        boolean two;
    }

    /** Not drawn for so long (ticks), it is another time. */
    private static final double LONG = 20.0;

    private static final Map<Integer, Shown> SHOWN = ClientMemory.of(new HashMap<>());
    private static final float[][] NOTHING = GesturePose.pose(Gesture.NONE, 0.0F);

    private GestureFade() {
    }

    /** Whether {@code body} is hand in hand with somebody, {@code gesture} one of the things they do. */
    static boolean goesOn(LivingEntity body, Gesture gesture) {
        Shown shown = SHOWN.get(body.m_19879_());
        return shown != null && shown.two && gesture != Gesture.NONE && Math.abs(body.m_9236_().m_46467_() - shown.seen) < LONG;
    }

    /** One that is left as slowly as it is gone into, whatever comes next. */
    private static boolean flows(Gesture gesture) {
        return gesture.flows() || KneelScene.is(gesture);
    }

    /** {@code pose} (null: none) of {@code gesture}, begun at {@code start}, as {@code body} is drawn in it now. */
    static float[][] of(LivingEntity body, Gesture gesture, int start, float[][] pose, float partial) {
        Shown shown = SHOWN.get(body.m_19879_());
        if (shown == null && !gesture.near() && !flows(gesture) && gesture != Gesture.LIPS) {
            return pose;
        }
        if (shown == null) {
            if (SHOWN.size() > 64) {
                SHOWN.clear(); // (of worlds long left)
            }
            shown = new Shown();
            SHOWN.put(body.m_19879_(), shown);
        }
        double now = body.m_9236_().m_46467_() + (double) partial;
        if (Math.abs(now - shown.seen) > LONG) {
            shown.last = null;
            shown.gesture = Gesture.NONE;
            shown.two = false;
        }
        shown.seen = now;
        shown.two |= gesture.near() || gesture == Gesture.LIPS;
        if (shown.gesture != gesture || shown.start != start) {
            // (a kiss on the lips is let go wherever it has got to, and may have got far)
            shown.from = shown.gesture.near() || flows(shown.gesture) || (gesture.near() || gesture == Gesture.PARTED) && shown.last != null
                ? shown.last : null;
            shown.since = now;
            shown.gesture = gesture;
            shown.start = start;
        }
        float t = (float) (now - shown.since);
        float[][] out = pose;
        if (shown.from != null && t >= 0.0F && t < GesturePose.CROSS) {
            out = GesturePose.cross(shown.from, pose == null ? NOTHING : pose, t);
        } else if (pose == null) {
            SHOWN.remove(body.m_19879_());
            return null;
        }
        if (out != null) {
            float[][] kept = new float[out.length][];
            for (int part = 0; part < out.length; part++) {
                kept[part] = out[part].clone();
            }
            shown.last = kept;
        }
        return out;
    }
}
