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
package com.hexhaki.piece.client.itsumade;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.FruitClient;
import com.hexhaki.piece.HexPiece;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.itsumade.ItsuSash;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.8.5 (the owner: "While in fruit mode the player a black flame ribbon appears around the player exactly like gear 5 (nika fruit) but
 * made of flames and black. it slowly manifests when fruit mode is triggered and vanishes when switching to another mode."): the
 * Itsumade eater's black flame ribbon (itsumade/ItsuSash) round every Itsumade eater in fruit mode this client sees: one who owns the
 * Itsumade's fruit with its powers on (FruitClient.active: the server's word, not while every power is held off), not in combat mode
 * (R: the style's stance, which the server tells every client near, client/StanceLayer; one's own from client/CombatMode at once),
 * not in the Itsumade's form (the creature has its own arch: client/itsumade/ItsuFx), alive, seen, not asleep. It comes in slowly and
 * goes ({@link ItsuSash#step}); its trail behind the body's turns and its drift against the body's move follow Gear 5's own rules
 * (the original's RemoteGearStates: a spring 0.22 of the way, kept 0.62 a tick; the drift eased 0.18). Not one's own in first person
 * (it arches over the head). Drawn after the particles, alpha blended, as the Itsumade's fire is.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ItsuSashFx {
    /** Bodies further than this from the camera wear none (blocks). */
    static final double RANGE = 64.0;
    /** The trail's spring (Gear 5's): how much of the way to the body a tick, how much of its speed kept. */
    static final float SPRING = 0.22F;
    static final float KEEP = 0.62F;

    /** One body's ribbon: its presence, clock, trail and drift (this tick and the last, for the frame between). */
    static final class Worn {
        float presence;
        float lastPresence;
        float flow;
        float trail;
        float lastTrail;
        float trailSpeed;
        final double[] drift = new double[3];
        final double[] lastDrift = new double[3];
        double x;
        double y;
        double z;
    }

    private static final Map<Integer, Worn> WORN = new HashMap<>();
    private static final ItsuFx.Writer SINK = new ItsuFx.Writer();
    private static final double[] DRIFT = new double[3];

    private ItsuSashFx() {
    }

    /** Whether {@code player} wears it now (see the class). */
    static boolean wears(AbstractClientPlayer player, Minecraft minecraft) {
        int id = player.m_19879_();
        Fruit fruit = FruitClient.fruit(id);
        if (fruit != Fruit.ITSU && fruit != Fruit.BAKO || !FruitClient.active(id) || !player.m_6084_() || player.m_5833_()
            || player.m_5803_()) {
            return false;
        }
        boolean combat = player == minecraft.f_91074_ ? com.hexhaki.piece.client.CombatMode.on()
            : com.hexhaki.piece.client.StanceLayer.combat(id);
        // 5.8.8: the Bakotsu eater wears it too as a human (its form has none)
        return !combat && !ItsuFx.transformed(id) && !com.hexhaki.piece.client.bakotsu.BakoFx.transformed(id);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            WORN.clear();
            return;
        }
        if (minecraft.m_91104_()) {
            return;
        }
        for (AbstractClientPlayer player : level.m_6907_()) {
            int id = player.m_19879_();
            boolean on = wears(player, minecraft);
            Worn worn = WORN.get(id);
            if (worn == null) {
                if (!on) {
                    continue;
                }
                worn = new Worn();
                worn.trail = worn.lastTrail = player.f_20883_;
                worn.x = player.m_20185_();
                worn.y = player.m_20186_();
                worn.z = player.m_20189_();
                WORN.put(id, worn);
            }
            worn.lastPresence = worn.presence;
            worn.presence = ItsuSash.step(worn.presence, on);
            worn.flow += 1.0F;
            // the trail: a spring after the body's turn, as Gear 5's
            worn.lastTrail = worn.trail;
            float behind = wrap(player.f_20883_ - worn.trail);
            worn.trailSpeed = (worn.trailSpeed + behind * SPRING) * KEEP;
            worn.trail = wrap(worn.trail + worn.trailSpeed);
            // the drift: against the body's own move
            System.arraycopy(worn.drift, 0, worn.lastDrift, 0, 3);
            ItsuSash.drift(worn.drift, player.m_20185_() - worn.x, player.m_20186_() - worn.y, player.m_20189_() - worn.z, player.f_20883_);
            worn.x = player.m_20185_();
            worn.y = player.m_20186_();
            worn.z = player.m_20189_();
        }
        Iterator<Map.Entry<Integer, Worn>> it = WORN.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Worn> e = it.next();
            Entity body = level.m_6815_(e.getKey());
            if (!(body instanceof AbstractClientPlayer) || e.getValue().presence <= 0.0F && e.getValue().lastPresence <= 0.0F) {
                it.remove();
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || WORN.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        float partial = event.getPartialTick();
        Vec3 camera = event.getCamera().m_90583_();
        boolean firstPerson = minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON;
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.matrix = event.getPoseStack().m_85850_().m_252922_();
        try {
            for (Map.Entry<Integer, Worn> e : WORN.entrySet()) {
                Worn worn = e.getValue();
                float presence = worn.lastPresence + (worn.presence - worn.lastPresence) * partial;
                if (presence <= 0.01F || !(level.m_6815_(e.getKey()) instanceof AbstractClientPlayer player) || player.m_20145_()
                    || player.m_5803_() || firstPerson && player == minecraft.f_91074_) {
                    continue;
                }
                double x = player.f_19790_ + (player.m_20185_() - player.f_19790_) * partial;
                double y = player.f_19791_ + (player.m_20186_() - player.f_19791_) * partial;
                double z = player.f_19792_ + (player.m_20189_() - player.f_19792_) * partial;
                double dx = x - camera.f_82479_;
                double dy = y - camera.f_82480_;
                double dz = z - camera.f_82481_;
                if (dx * dx + dy * dy + dz * dz > RANGE * RANGE) {
                    continue;
                }
                float body = player.f_20884_ + wrap(player.f_20883_ - player.f_20884_) * partial;
                float trail = worn.lastTrail + wrap(worn.trail - worn.lastTrail) * partial;
                // it lags the body's turn as Gear 5's does: TRAIL of the way back toward where its trail still is
                float yaw = body + ItsuSash.TRAIL * wrap(trail - body);
                for (int i = 0; i < 3; i++) {
                    DRIFT[i] = worn.lastDrift[i] + (worn.drift[i] - worn.lastDrift[i]) * partial;
                }
                if (SINK.buffer == null) {
                    SINK.buffer = buffers.m_6299_(type);
                }
                ItsuSash.draw(SINK, dx, dy, dz, yaw, presence, worn.flow + partial, DRIFT,
                    1.0, pitch(player, partial), player.m_6067_(), player.m_6047_(), e.getKey());
            }
        } catch (RuntimeException failure) {
            HexPiece.LOGGER.error("HexPiece: an Itsumade's ribbon could not be drawn", failure);
        } finally {
            FireMesh.palette(FireMesh.BAND);
        }
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
    }

    /** The turn PlayerRenderer.setupRotations gives a gliding or swimming body's model about its left-right axis (degrees). */
    static float pitch(AbstractClientPlayer player, float partial) {
        if (player.m_21255_()) {
            float ticks = player.m_21256_() + partial;
            float f = Math.max(0.0F, Math.min(1.0F, ticks * ticks / 100.0F));
            return f * (-90.0F - player.m_146909_());
        }
        float swim = player.m_20998_(partial);
        if (swim > 0.0F) {
            float to = player.m_20069_() ? -90.0F - player.m_146909_() : -90.0F;
            return swim * to;
        }
        return 0.0F;
    }

    private static float wrap(float degrees) {
        float d = degrees % 360.0F;
        if (d >= 180.0F) {
            d -= 360.0F;
        }
        if (d < -180.0F) {
            d += 360.0F;
        }
        return d;
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        WORN.clear();
    }
}
