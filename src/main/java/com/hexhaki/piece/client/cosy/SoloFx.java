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
package com.hexhaki.piece.client.cosy;

import com.hexhaki.piece.client.npc.CosyLook;
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyStand;
import com.hexhaki.piece.cosy.DuoProps;
import com.hexhaki.piece.cosy.SoloScene;
import com.hexhaki.piece.duo.DuoCues;
import com.hexhaki.piece.duo.Solo;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.Decor;
import com.hexhaki.piece.fleet.Dockyard;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.Orchard;
import com.hexhaki.piece.npc.Acts;
import com.hexhaki.piece.npc.Build;
import com.hexhaki.piece.npc.Gesture;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * One of the sea's people at a ship's decoration by themselves (duo/Solo): their own renderer asks for them to be drawn from
 * cosy/SoloScene, whole and with what they hold, where they stand; and what is heard of it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class SoloFx {
    private static final ResourceLocation WHITE = ResourceLocation.m_214293_("hexhaki", "textures/piece/white.png");
    private static final SceneInk INK = new SceneInk();
    private static final double[] C = new double[CosyScene.CHANNELS];
    private static final double[] LEGS = new double[CosyStand.LEGS];
    private static final double[] AXES = new double[9];
    /** How far ahead of them the piece is, and how high its middle, when it is not found. */
    static final double FAR = 0.72;
    static final double HIGH = 0.92;
    static final double HEARD = 14.0;
    /** Put down before its time, it eases out over so many ticks. */
    static final double DOWN = 8.0;
    private static long clock;

    /** One at it. */
    private static final class At {
        final int start;
        final Solo what;
        double far = FAR;
        double high = HIGH;
        int cue;
        /** The clock's tick it was put down at, before its time; -1 it goes on. */
        long down = -1L;

        At(Solo what, int start) {
            this.what = what;
            this.start = start;
        }
    }

    private static final Map<Integer, At> ALL = new HashMap<>();
    /** The colour of the fruit in each one's basket, by their entity id: of the tree they last picked from. */
    private static final Map<Integer, Integer> BASKETS = com.hexhaki.piece.client.ClientMemory.of(new HashMap<>());

    private SoloFx() {
    }

    private static int age(LivingEntity npc, int start) {
        int age = (int) (npc.m_9236_().m_46467_() - start) & 0x3FFFFFFF;
        return age > 0x20000000 ? 0 : age;
    }

    /** {@code npc} drawn at what they do; false if they do nothing of the kind, and their own renderer draws them. */
    public static boolean draws(LivingEntity npc, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (!(npc instanceof Acts body) || !(buffers instanceof MultiBufferSource.BufferSource source)) {
            return false;
        }
        At at = ALL.get(npc.m_19879_());
        boolean puts = at != null && at.down >= 0L && body.gesture() == Gesture.NONE && clock - at.down < DOWN;
        Solo what = puts ? at.what : Solo.of(body.gesture());
        int age = what == null ? 0 : age(npc, puts ? at.start : body.gestureStart());
        if (what == null || age >= what.ticks() || npc.m_5803_() || npc.m_20159_() || CosyLook.skin(npc) == null) {
            return false;
        }
        if (!puts && (at == null || at.what != what || at.start != body.gestureStart())) {
            at = new At(what, body.gestureStart());
            place(npc, at);
            ALL.put(npc.m_19879_(), at);
        }
        double weight = puts ? 1.0 - CosyScene.smooth((clock - at.down + partial) / DOWN) : 1.0;
        double way = Math.toRadians(npc.f_20884_ + Math.IEEEremainder(npc.f_20883_ - npc.f_20884_, 360.0) * partial);
        AXES[0] = -Math.cos(way);
        AXES[2] = -Math.sin(way);
        AXES[3] = -Math.sin(way);
        AXES[5] = Math.cos(way);
        AXES[7] = 1.0;
        int seed = npc.m_20148_().hashCode();
        Build build = CosyLook.build(npc);
        double t = age + partial;
        SoloScene.at(what, t, weight, seed, at.far, at.high, build.easedWidth(0.0F), build.eased(0.0F), C, LEGS);
        INK.x = 0.0;
        INK.y = 0.0;
        INK.z = 0.0;
        INK.world = true;
        INK.axes = AXES;
        INK.matrix = pose.m_85850_().m_252922_();
        INK.normal = pose.m_85850_().m_252943_();
        INK.light = light;
        DuoFx.partner(INK, npc, C, LEGS, seed, npc.m_9236_().m_46467_() % 100_000 + partial, source);
        RenderType type = RenderType.m_110458_(WHITE);
        INK.on(source, type, 0xFFFFFF);
        if (weight > 0.6) {
            DuoProps.draw(what, t, seed, at.far, at.high, C, BASKETS.getOrDefault(npc.m_19879_(), Orchard.ink(null)), DuoFx.paint(INK));
        }
        source.m_109912_(type);
        DuoFx.blush(INK, npc, C, source);
        INK.buffer = null;
        INK.axes = null;
        return true;
    }

    /** Where the piece is from where they stand: the nearest of its kind aboard. */
    private static void place(LivingEntity npc, At at) {
        if (at.what == Solo.OFFER) {
            return; // (before them stands the captain)
        }
        if (at.what == Solo.PICK) {
            branch(npc, at);
            return;
        }
        double best = 2.4;
        if (at.what == Solo.TIDY && Decks.aboard(npc) == null) {
            at.high = 0.62; // (a chest ashore, reached into from over it)
            at.far = Solo.farthest(at.high);
            return;
        }
        for (FleetShip ship : Decks.ships(npc.m_9236_())) {
            if (ship.m_20280_(npc) > 128.0 * 128.0) {
                continue;
            }
            for (Map.Entry<String, String> piece : ship.furniture.entrySet()) {
                Dockyard.Piece there = Dockyard.piece(piece.getValue());
                boolean chest = at.what == Solo.STORE || at.what == Solo.TIDY;
                if (there == null || (chest ? !there.behavior().endsWith("_storage") : Decor.of(piece.getValue()) != at.what.at)) {
                    continue;
                }
                double[] w = ship.pieceWorld(piece.getKey());
                if (w == null) {
                    continue;
                }
                double off = Math.hypot(w[0] - npc.m_20185_(), w[2] - npc.m_20189_());
                // (a chest is reached into from over it)
                double up = w[1] - npc.m_20186_() + (chest ? there.height() * 0.5 : 0.0);
                if (off < best && up > 0.0 && up < 2.2) {
                    best = off;
                    at.high = Math.max(0.55, Math.min(1.30, up));
                    at.far = Math.max(Solo.nearest(at.high), Math.min(Solo.farthest(at.high), off));
                }
            }
        }
    }

    /** The fruit before them: the nearest to where their hand goes of all those of the trees about. */
    private static void branch(LivingEntity npc, At at) {
        double way = Math.toRadians(npc.f_20883_);
        double best = 0.8;
        double[] w = new double[3];
        at.far = Solo.UNDER;
        at.high = 1.8;
        for (FleetShip ship : Decks.ships(npc.m_9236_())) {
            Dockyard.Rooms rooms = ship.m_20280_(npc) > 128.0 * 128.0 ? null : ship.rooms();
            if (rooms == null) {
                continue;
            }
            for (Map.Entry<String, String> piece : ship.furniture.entrySet()) {
                double[][] fruits = Dockyard.fruits(piece.getValue());
                Dockyard.Socket s = fruits == null ? null : rooms.socket(ship.furniture, piece.getKey());
                if (s == null) {
                    continue;
                }
                for (double[] f : fruits) {
                    Dockyard.toShip(s, f[0], f[2], w);
                    ship.frame.toWorld(w[0], s.y() + f[1], w[2], w);
                    double dx = w[0] - npc.m_20185_();
                    double dz = w[2] - npc.m_20189_();
                    double ahead = -Math.sin(way) * dx + Math.cos(way) * dz;
                    double off = Math.hypot(ahead - Solo.UNDER, Math.cos(way) * dx + Math.sin(way) * dz);
                    if (off < best) {
                        best = off;
                        at.far = Math.max(0.36, Math.min(0.54, ahead));
                        at.high = w[1] - npc.m_20186_();
                        BASKETS.put(npc.m_19879_(), Orchard.ink(piece.getValue()));
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        if (ALL.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null || minecraft.f_91074_ == null) {
            ALL.clear();
            return;
        }
        for (Iterator<Map.Entry<Integer, At>> it = ALL.entrySet().iterator(); it.hasNext();) {
            Map.Entry<Integer, At> e = it.next();
            At at = e.getValue();
            if (!(level.m_6815_(e.getKey()) instanceof LivingEntity npc) || !(npc instanceof Acts body) || at.down >= 0L && clock - at.down > DOWN) {
                it.remove();
                continue;
            }
            if (body.gesture() != at.what.gesture || body.gestureStart() != at.start) {
                at.down = at.down < 0L ? clock : at.down;
                continue;
            }
            int age = age(npc, at.start);
            boolean heard = npc.m_20280_(minecraft.f_91074_) < HEARD * HEARD;
            var cues = DuoCues.of(at.what);
            while (at.cue < cues.size() && cues.get(at.cue).tick() <= age) {
                var cue = cues.get(at.cue++);
                if (heard && age - cue.tick() < 5) {
                    DuoFx.play(level, new double[] {npc.m_20185_(), npc.m_20186_(), npc.m_20189_()}, cue);
                }
            }
        }
    }
}
