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
package com.hexhaki.piece.client.gear;

import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gear.StarArt;
import com.hexhaki.piece.gear.StarClock;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The body Star Gun strikes, on every client (client/gomu/GomuFx says when): drawn folded round the fist (gear/StarClock.fold) through
 * {@link RubberBody}, whatever it is, a player with all they wear or any creature; then flung, drawn out along its way and springing
 * back (StarClock.wobble), a trail behind it. mixin/client/RubberBodyMixin asks {@link #open} as each living body is about to be drawn.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class StarBend {
    /** How long a flung body leaves its trail, and how many places of it are kept. */
    static final int TRAIL = 26;
    static final int KEPT = 14;

    private static final class Bent {
        long born;
        /** When it was flung, or -1. */
        long flung = -1;
        float yaw;
        double at;
        boolean shining;
        final double[] was = new double[KEPT * 3];
        int count;
    }

    private static final Map<Integer, Bent> BENT = new HashMap<>();
    private static final double[] LINE = new double[(KEPT + 1) * 3];
    /** The body {@link RubberBody} is open for because of this. */
    private static LivingEntity opened;

    private StarBend() {
    }

    static long now() {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        return level == null ? 0L : level.m_46467_();
    }

    /** The fist met body {@code id} at {@code where}, going along {@code way}. */
    public static void struck(int id, Vec3 where, Vec3 way) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        Entity body = level == null ? null : level.m_6815_(id);
        if (!(body instanceof LivingEntity living) || BossGuard.immovable(living)) {
            return;
        }
        Bent bent = new Bent();
        bent.born = now();
        bent.yaw = (float) Math.toDegrees(Math.atan2(-way.f_82479_, way.f_82481_));
        bent.at = Math.max(0.2, Math.min(body.m_20206_(), where.f_82480_ - body.m_20186_()));
        BENT.put(id, bent);
    }

    public static void flung(int id, boolean shining, Vec3 way) {
        Bent bent = BENT.get(id);
        if (bent != null) {
            bent.flung = now();
            bent.shining = shining;
        }
    }

    public static void free(int id) {
        BENT.remove(id);
    }

    /** {@code body} is about to be drawn at {@code pose}, its feet: bent, if it is one of these. */
    public static void open(LivingEntity body, PoseStack pose, float partial) {
        if (opened != null) {
            // the last one was never closed (its drawing was called off)
            opened = null;
            RubberBody.end();
        }
        if (BENT.isEmpty()) {
            return;
        }
        Bent bent = BENT.get(body.m_19879_());
        if (bent == null) {
            return;
        }
        double tall = body.m_20206_();
        double t = now() + (double) partial;
        if (bent.flung >= 0) {
            double since = t - bent.flung;
            if (since >= StarClock.WOBBLE) {
                return;
            }
            opened = body;
            RubberBody.begin(pose, bent.yaw, point -> StarClock.wobble(since, tall, point), 0.0);
        } else {
            double since = t - bent.born;
            double at = bent.at;
            opened = body;
            RubberBody.begin(pose, bent.yaw, point -> StarClock.fold(since, at, tall, point), 0.0);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void drawn(RenderLivingEvent.Post<?, ?> event) {
        if (opened != null && opened == event.getEntity()) {
            opened = null;
            RubberBody.end();
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || BENT.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            BENT.clear();
            return;
        }
        if (minecraft.m_91104_()) {
            return;
        }
        long now = level.m_46467_();
        Iterator<Map.Entry<Integer, Bent>> all = BENT.entrySet().iterator();
        while (all.hasNext()) {
            Map.Entry<Integer, Bent> e = all.next();
            Bent bent = e.getValue();
            Entity body = level.m_6815_(e.getKey());
            if (body == null || now < bent.born || bent.flung < 0 && now - bent.born > StarClock.BEND + 12 || bent.flung >= 0 && now - bent.flung > TRAIL) {
                all.remove();
                continue;
            }
            if (bent.flung >= 0) {
                System.arraycopy(bent.was, 0, bent.was, 3, (KEPT - 1) * 3);
                bent.was[0] = body.m_20185_();
                bent.was[1] = body.m_20186_() + body.m_20206_() * 0.5;
                bent.was[2] = body.m_20189_();
                bent.count = Math.min(KEPT, bent.count + 1);
            }
        }
    }

    /** The trails of the bodies flung, into the effects' pass. */
    public static void trails(FireMesh.Sink sink, ClientLevel level, Vec3 cam, float partial) {
        if (BENT.isEmpty()) {
            return;
        }
        for (Map.Entry<Integer, Bent> e : BENT.entrySet()) {
            Bent bent = e.getValue();
            Entity body = level.m_6815_(e.getKey());
            if (bent.flung < 0 || bent.count < 2 || body == null) {
                continue;
            }
            double since = level.m_46467_() + (double) partial - bent.flung;
            double fade = 1.0 - Math.max(0.0, (since - TRAIL + 10.0) / 10.0);
            if (fade <= 0.0) {
                continue;
            }
            Vec3 here = body.m_20318_(partial);
            LINE[0] = here.f_82479_ - cam.f_82479_;
            LINE[1] = here.f_82480_ + body.m_20206_() * 0.5 - cam.f_82480_;
            LINE[2] = here.f_82481_ - cam.f_82481_;
            int count = 1;
            for (int k = 1; k < bent.count; k++) { // the newest is where it is now
                LINE[count * 3] = bent.was[k * 3] - cam.f_82479_;
                LINE[count * 3 + 1] = bent.was[k * 3 + 1] - cam.f_82480_;
                LINE[count * 3 + 2] = bent.was[k * 3 + 2] - cam.f_82481_;
                count++;
            }
            if (LINE[0] * LINE[0] + LINE[1] * LINE[1] + LINE[2] * LINE[2] > 160.0 * 160.0) {
                continue;
            }
            StarArt.trail(sink, LINE, count, Math.min(1.2, body.m_20205_() * 0.6), fade, bent.shining, e.getKey() * 31);
        }
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        BENT.clear();
    }
}
