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
package com.hexhaki.piece.client.ancient;

import com.hexhaki.piece.ancient.AncientArt;
import com.hexhaki.piece.ancient.AncientFit;
import com.hexhaki.piece.ancient.AncientGun;
import com.hexhaki.piece.ancient.AncientMount;
import com.hexhaki.piece.ancient.Bore;
import com.hexhaki.piece.client.fx.Glow;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.fleet.ShipType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The ancient cannons on every client: the collar of old light on the gun that carries one, and its shot (ancient/AncientArt), out of the
 * gun's mouth as this client draws the ship. What each is doing follows from when its trigger was pulled (ancient/AncientFit), which comes
 * with the ship: nothing is sent while a shot lasts.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class AncientFx {
    /** A collar is drawn this near, a shot this near its own reach (blocks). */
    static final double COLLAR = 56.0;
    static final double SHOT = 160.0;

    /** How far each shot under way goes, this tick and the last (by its ship's id and its gun's key); measured once a tick. */
    private static final Map<String, double[]> LONG = new HashMap<>();
    private static final double[] POS = new double[3];
    private static final double[] DIR = new double[3];

    private AncientFx() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            LONG.clear();
            return;
        }
        try {
            boolean any = false;
            long now = level.m_46467_();
            for (FleetShip ship : Decks.ships(level)) {
                if (ship.ancients.isEmpty() || !ship.ready()) {
                    continue;
                }
                for (Map.Entry<String, AncientFit> e : ship.ancients.entrySet()) {
                    int g = ship.gunAt(e.getKey());
                    if (g < 0 || !e.getValue().working(now)) {
                        continue;
                    }
                    any = true;
                    Bore.at(ship.type, ship.type.guns.get(g), e.getValue().gun, ship.frame, ship.gunYaw[g], ship.gunPitch[g], ship.gunSlid[g], null, POS, DIR);
                    AncientGun gun = e.getValue().gun;
                    Vec3 from = new Vec3(POS[0], POS[1], POS[2]);
                    double len = Hulls.past(level, ship, from, from.m_82520_(DIR[0] * gun.reach, DIR[1] * gun.reach, DIR[2] * gun.reach), gun != AncientGun.GAON).m_82554_(from);
                    double[] was = LONG.computeIfAbsent(ship.m_19879_() + "/" + e.getKey(), k -> new double[] {len, len});
                    was[0] = was[1];
                    was[1] = len;
                }
            }
            if (!any && !LONG.isEmpty()) {
                LONG.clear();
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "AncientFx.tick");
            LONG.clear();
        }
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || level == null || Decks.ships(level).isEmpty()) {
            return;
        }
        try {
            draw(level, event.getPoseStack(), event.getCamera().m_90583_(), event.getPartialTick());
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "AncientFx.stage");
        }
    }

    private static void draw(ClientLevel level, PoseStack pose, Vec3 cam, float partial) {
        RenderType type = null;
        MultiBufferSource.BufferSource buffers = null;
        long tick = level.m_46467_();
        try {
            for (FleetShip ship : Decks.ships(level)) {
                if (ship.ancients.isEmpty() || !ship.ready() || ship.sinkTicks > 0) {
                    continue;
                }
                if (type == null) {
                    type = RenderType.m_269166_();
                    buffers = Minecraft.m_91087_().m_91269_().m_110104_();
                    SINK.matrix = pose.m_85850_().m_252922_();
                    SINK.buffer = buffers.m_6299_(type);
                    FireMesh.quality = Math.max(0.35, PieceFx.density());
                }
                Frame frame = lying(ship, partial);
                for (Map.Entry<String, AncientFit> e : ship.ancients.entrySet()) {
                    int g = ship.gunAt(e.getKey());
                    if (g < 0) {
                        continue;
                    }
                    ShipType.Gun gun = ship.type.guns.get(g);
                    Bore.at(ship.type, gun, e.getValue().gun, frame, ship.gunYawO[g] + (ship.gunYaw[g] - ship.gunYawO[g]) * partial, ship.gunPitchO[g] + (ship.gunPitch[g] - ship.gunPitchO[g]) * partial,
                        ship.gunSlid[g], ship.hullShown, POS, DIR);
                    one(e.getValue(), AncientMount.size(ship.type, gun), LONG.get(ship.m_19879_() + "/" + e.getKey()), POS[0] - cam.f_82479_, POS[1] - cam.f_82480_, POS[2] - cam.f_82481_, tick, partial,
                        ship.m_19879_() * 31 + g);
                }
            }
        } finally {
            if (type != null) {
                buffers.m_109912_(type);
                SINK.buffer = null;
            }
        }
    }

    private static void one(AncientFit fit, double size, double[] length, double x, double y, double z, long tick, float partial, int seed) {
        AncientGun gun = fit.gun;
        double far = Math.sqrt(x * x + y * y + z * z);
        long whole = fit.into(tick);
        double into = whole < 0L ? -1.0 : whole + partial;
        double time = tick % 24000L + partial;
        if (far < COLLAR) {
            AncientArt.collar(SINK, gun, x, y, z, DIR[0], DIR[1], DIR[2], size, fit.full(into), time, seed);
        }
        if (into < 0.0 || into >= gun.gather + gun.lasts || far > SHOT + gun.reach) {
            return;
        }
        if (into < gun.gather) {
            AncientArt.gather(SINK, gun, x, y, z, DIR[0], DIR[1], DIR[2], into / gun.gather, time, seed);
        } else if (length != null) {
            double len = length[0] + (length[1] - length[0]) * partial;
            AncientArt.shot(SINK, gun, x, y, z, DIR[0], DIR[1], DIR[2], len, len < gun.reach - 0.5, into - gun.gather, time, seed);
        }
    }

    /** Where {@code ship} is drawn: between her last two ticks (client/fleet/FleetRenderer's own way). */
    private static Frame lying(FleetShip ship, float partial) {
        Frame at = new Frame();
        at.set(ship.before);
        at.x += (ship.frame.x - ship.before.x) * partial;
        at.y += (ship.frame.y - ship.before.y) * partial;
        at.z += (ship.frame.z - ship.before.z) * partial;
        at.yaw += (ship.frame.yaw - ship.before.yaw) * partial;
        return at;
    }

    /** The meshes' faces, kept for the one sorted pass of effects. */
    private static final class Writer implements FireMesh.Sink {
        VertexConsumer buffer;
        Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            if (Glow.take(this.matrix, xyz, argb)) {
                return;
            }
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }

    private static final Writer SINK = new Writer();
}
