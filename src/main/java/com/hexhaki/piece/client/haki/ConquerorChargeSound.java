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
package com.hexhaki.piece.client.haki;

import com.hexhaki.piece.client.LoopSound;
import com.hexhaki.piece.haki.ConquerorMix;
import com.hexhaki.piece.server.ConquerorAura;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.9.5 (the owner: "There's one sound in particular when you release Conqueror's ... that is way too long, and it keeps playing like
 * way long after you let go of the key. I think it's a charge sound"): a Conqueror's charge, heard as one sound held from the moment G
 * is pressed to the moment it is let go ({@link ConquerorMix#CHARGE}; server/ConquerorAura sends {@link ConquerorAura#CHARGE} and
 * {@link ConquerorAura#CHARGE_END}). The build-up (a web recording's power charge) plays from the press; once it is nearly spent
 * ({@link #HOLD_AT}) a loop of its own crackling tail fades in under it and goes round for as long as G is held; when G is let go both
 * fade out within {@link LoopSound}'s fade (0.4 s), never cut off and never left playing. 5.1.8: the owner's own charge recording
 * (input/sounds/conqueror_charge_owner.mp3), for players and warlords alike (server/ConquerorAura.npcCharge), only while G is held: a tap
 * or a release is never the charge (a tap's charge ends the tick it begins, its sound faded at once).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ConquerorChargeSound {
    /**
     * How loud the charge is held. 5.1.8 (the owner: "this here is the charging conquers hockey new sound while you're holding G. Not
     * when you release, not when you tap G. No, it's when you hold G ... And this applies for anything that can use hockey, including
     * NPCs, players"): the owner's own recording, levelled as their moves are (tools/owner_sounds.py), played as it is.
     */
    static final float VOLUME = 1.0F;
    /**
     * Ticks from the press when the held loop takes over: 5.1.8, the owner's charge runs 12 s, its last 0.8 s fading out; the loop (its
     * rumble and swell, as loud as in the charge) fades in over LoopSound's 0.4 s from 11.3 s.
     */
    public static final int HOLD_AT = 226;
    /**
     * 5.1.8 (the owner: "Not when you release, not when you tap G. No, it's when you hold G"): ticks from the press before the charge is
     * heard: G held past a tap (haki/ConquerorStun.TAP_TICKS, the original's own: up to 10 ticks is a tap, the stare), so a tap is
     * never heard as the charge.
     */
    public static final int BEGIN = com.hexhaki.piece.haki.ConquerorStun.TAP_TICKS + 1;
    /** The longest a charge is held without word that it ended (a message lost): a minute. */
    static final int MOST = 1200;
    /** Over the body's feet (blocks): the chest. */
    static final double UP = 1.0;
    private static final Map<Integer, Charge> CHARGES = new HashMap<>();
    private static long clock;

    /** One charge being held: when it began, whether it is heard yet (G held past a tap) and whether its loop has taken over. */
    static final class Charge {
        final long since;
        boolean heard;
        boolean held;

        Charge(long since) {
            this.since = since;
        }
    }

    private ConquerorChargeSound() {
    }

    /** ConquerorSparksClient: a charge of the entity {@code user} began or ended. */
    public static void accept(int kind, int user) {
        if (kind == ConquerorAura.CHARGE) {
            start(user);
        } else {
            CHARGES.remove(user); // its sounds see it gone and fade out
        }
    }

    static void start(int id) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        Entity entity = level == null ? null : level.m_6815_(id);
        if (entity == null) {
            return;
        }
        CHARGES.put(id, new Charge(clock)); // a charge still held from before ends here: its sounds fade; this one heard past a tap
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.m_91104_()) {
            return; // paused: the sounds are too
        }
        clock++;
        if (CHARGES.isEmpty()) {
            return;
        }
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            CHARGES.clear();
            return;
        }
        for (Iterator<Map.Entry<Integer, Charge>> it = CHARGES.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Integer, Charge> e = it.next();
            int id = e.getKey();
            Charge charge = e.getValue();
            long age = clock - charge.since;
            if (age > MOST) {
                it.remove();
            } else if (!charge.heard && age >= BEGIN) {
                charge.heard = true;
                Entity entity = level.m_6815_(id);
                if (entity != null) {
                    LoopSound.play(ConquerorMix.CHARGE, entity, VOLUME, 1.0F, false, false, UP, () -> CHARGES.get(id) == charge);
                }
            } else if (charge.heard && !charge.held && age >= BEGIN + HOLD_AT) {
                charge.held = true;
                Entity entity = level.m_6815_(id);
                if (entity != null) {
                    LoopSound.play(ConquerorMix.CHARGE_HOLD, entity, VOLUME, 1.0F, true, true, UP, () -> CHARGES.get(id) == charge);
                }
            }
        }
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        CHARGES.clear();
    }
}
