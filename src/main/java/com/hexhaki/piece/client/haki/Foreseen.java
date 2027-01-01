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

import com.hexhaki.piece.haki.Foresight;
import com.hexhaki.piece.network.S2CPerceive;
import com.hexhaki.registry.ModSounds;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * What the player's Visual Haki sees now (S2CPerceive, told ten times a second), kept between two of its messages and eased from one to
 * the next, so that what is drawn of it (ForesightFx, Echoes) moves every frame: a ring closes evenly, an echo glides instead of jumping.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class Foreseen {
    /** How much of the way to what was last told is gone in a tick. */
    private static final float EASE = 0.3F;
    /** Ticks a thing takes to come in and to go. */
    private static final float COMES = 3.0F;
    private static final float GOES = 5.0F;
    /** Ticks without a word of a body before what is known of it goes. */
    private static final int STALE = 8;
    /** Ticks between two sounds of a blow from behind, how near it is then (ticks), and how loud. */
    private static final int CUE_EVERY = 30;
    private static final double CUE_AT = 16.0;
    private static final float CUE = 0.16F;

    /** One body that means harm. */
    static final class Body {
        /** The blow on its way: whether there is one, when it lands on this clock, what it is, and how far it has come in (0 to 1). */
        boolean strikes;
        double lands;
        boolean held;
        boolean flies;
        boolean before;
        double reach;
        float shown;
        float shownWas;
        /** How surely it reaches the player as things go (0 to 1), eased. */
        float danger;
        float dangerWas;
        /** Since when its two rings have met (-1: they have not), and whether its blow was heard. */
        double landed = -100.0;
        boolean heard;
        /** Where it will stand, halfway and at the end, from where it is: as told, as drawn now and as drawn a tick ago. */
        final float[] told = new float[6];
        final float[] echo = new float[6];
        final float[] was = new float[6];
        boolean moves;
        float ghost;
        float ghostWas;
        int age;
        double distance = -1.0;
        double closing;
    }

    /** One shot in the air: where it was as it was told of, and when that was. */
    static final class Shot {
        S2CPerceive.Flight flight;
        double since;
        float shown;
        int age;
    }

    static final Map<Integer, Body> BODIES = new HashMap<>();
    static final Map<Integer, Shot> SHOTS = new HashMap<>();
    /** Ticks of play seen so far: nothing closes in while the game is paused. */
    static int clock;
    private static int cued;

    private Foreseen() {
    }

    public static void accept(S2CPerceive message) {
        ObservationClient.told(message.on());
        for (Body body : BODIES.values()) {
            body.age = Math.max(body.age, 1);
        }
        if (!message.on()) {
            BODIES.values().forEach(Foreseen::drop);
            SHOTS.clear();
            return;
        }
        Map<Integer, Boolean> named = new HashMap<>();
        for (S2CPerceive.Mark mark : message.marks()) {
            named.put(mark.id(), true);
            Body body = BODIES.computeIfAbsent(mark.id(), id -> new Body());
            body.age = 0;
            strike(body, mark);
            boolean echo = mark.has(S2CPerceive.ECHO) && mark.echo() != null;
            if (echo) {
                System.arraycopy(mark.echo(), 0, body.told, 0, 6);
                if (!body.moves && body.ghost <= 0.01F) {
                    // a new echo steps out of its body
                    java.util.Arrays.fill(body.echo, 0.0F);
                    java.util.Arrays.fill(body.was, 0.0F);
                }
            }
            body.moves = echo;
        }
        for (Map.Entry<Integer, Body> e : BODIES.entrySet()) {
            if (!named.containsKey(e.getKey())) {
                drop(e.getValue());
            }
        }
        Map<Integer, Shot> was = new HashMap<>(SHOTS);
        SHOTS.clear();
        for (S2CPerceive.Flight flight : message.flights()) {
            Shot shot = was.getOrDefault(flight.id(), new Shot());
            shot.flight = flight;
            shot.since = clock;
            shot.age = 0;
            SHOTS.put(flight.id(), shot);
        }
    }

    private static void strike(Body body, S2CPerceive.Mark mark) {
        boolean strikes = mark.has(S2CPerceive.STRIKE);
        if (!strikes) {
            if (body.strikes) {
                over(body);
            }
            return;
        }
        double lands = clock + mark.lands();
        boolean held = mark.has(S2CPerceive.HELD);
        if (!body.strikes || held != body.held || Math.abs(lands - body.lands) > 4.0) {
            if (body.strikes && !held && body.lands - clock < 2.0 && lands - clock > 4.0) {
                body.landed = clock; // its next blow already: the one before it has landed
            }
            body.lands = lands;
            body.heard = false;
        } else {
            body.lands += (lands - body.lands) * 0.35;
        }
        body.strikes = true;
        body.held = held;
        body.flies = mark.has(S2CPerceive.FLIES);
        body.before = mark.has(S2CPerceive.AHEAD);
        body.reach = mark.reach();
    }

    /** Its blow is over: landed, if its time had come, or else called off. */
    private static void over(Body body) {
        if (!body.held && body.lands - clock < 2.5) {
            body.landed = clock;
            body.shown = 0.0F;
            body.shownWas = 0.0F;
        }
        body.strikes = false;
    }

    private static void drop(Body body) {
        if (body.strikes) {
            over(body);
        }
        body.moves = false;
    }

    static void clear() {
        BODIES.clear();
        SHOTS.clear();
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || BODIES.isEmpty() && SHOTS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        if (player == null || minecraft.f_91073_ == null) {
            clear();
            return;
        }
        if (minecraft.m_91104_()) {
            return;
        }
        clock++;
        for (Iterator<Map.Entry<Integer, Body>> it = BODIES.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Integer, Body> e = it.next();
            Body body = e.getValue();
            Entity at = minecraft.f_91073_.m_6815_(e.getKey());
            if (++body.age > STALE) {
                drop(body);
            }
            if (body.strikes && !body.held && clock >= body.lands) {
                over(body);
            }
            body.shownWas = body.shown;
            body.dangerWas = body.danger;
            body.ghostWas = body.ghost;
            body.shown = toward(body.shown, body.strikes);
            body.ghost = toward(body.ghost, body.moves);
            System.arraycopy(body.echo, 0, body.was, 0, 6);
            for (int k = 0; k < 6; k++) {
                body.echo[k] += (body.told[k] - body.echo[k]) * EASE;
            }
            if (at == null || body.shown <= 0.0F && body.ghost <= 0.0F && clock - body.landed > 6.0) {
                it.remove();
                continue;
            }
            double distance = at.m_20182_().m_82554_(player.m_20182_());
            body.closing = body.distance < 0.0 ? 0.0 : body.closing * 0.6 + (body.distance - distance) * 0.4;
            body.distance = distance;
            boolean reaches = reaches(body, at, player, distance);
            body.danger += ((reaches ? 1.0F : 0.0F) - body.danger) * (body.shown < 0.2F ? 1.0F : 0.4F);
            if (reaches && body.strikes && !body.heard && !body.held && body.lands - clock < CUE_AT) {
                body.heard = true;
                cue(minecraft.f_91073_, player, at);
            }
        }
        SHOTS.values().removeIf(shot -> ++shot.age > 3);
        for (Shot shot : SHOTS.values()) {
            shot.shown = Math.min(1.0F, shot.shown + 1.0F / COMES);
        }
    }

    private static float toward(float shown, boolean on) {
        return on ? Math.min(1.0F, shown + 1.0F / COMES) : Math.max(0.0F, shown - 1.0F / GOES);
    }

    /** Whether the blow reaches the player if the two go on as they do: read off both every tick, so a step out of it shows at once. */
    private static boolean reaches(Body body, Entity at, LocalPlayer player, double distance) {
        if (body.flies) {
            return true;
        }
        double then = distance - Math.max(0.0, body.closing) * Math.max(0.0, Math.min(12.0, body.lands - clock));
        if (!Foresight.caught(then, body.reach)) {
            return false;
        }
        if (!body.before || distance < 1.0) {
            return true;
        }
        Vec3 to = player.m_20182_().m_82546_(at.m_20182_());
        Vec3 look = at.m_20252_(1.0F);
        return to.f_82479_ * look.f_82479_ + to.f_82481_ * look.f_82481_ > 0.0;
    }

    /** How far {@code at} is from the middle of the player's look, to either side (degrees, right is above 0). */
    static double bearing(LocalPlayer player, Vec3 at, float yaw) {
        double dx = at.f_82479_ - player.m_20185_();
        double dz = at.f_82481_ - player.m_20189_();
        double to = Math.toDegrees(Math.atan2(-dx, dz)) - yaw;
        return ((to + 180.0) % 360.0 + 360.0) % 360.0 - 180.0;
    }

    /** A breath of Visual Haki's own sound, for a blow coming from where the player does not look. */
    private static void cue(ClientLevel level, LocalPlayer player, Entity by) {
        if (clock - cued < CUE_EVERY && clock >= cued || ModSounds.OBSERVATION_ON.get() == null
            || Math.abs(bearing(player, by.m_20182_(), player.m_146908_())) < com.hexhaki.piece.ui.ForesightView.UNSEEN) {
            return;
        }
        cued = clock;
        level.m_7785_(by.m_20185_(), by.m_20186_() + by.m_20206_() * 0.5, by.m_20189_(), ModSounds.OBSERVATION_ON.get(), SoundSource.PLAYERS,
            CUE, 1.9F, false);
    }
}
