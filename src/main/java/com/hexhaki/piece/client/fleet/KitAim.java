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
package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FittingKitItem;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.KitPick;
import com.hexhaki.piece.fleet.Prism;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.Shipwright;
import com.hexhaki.piece.network.C2SShipyard;
import com.hexhaki.piece.network.PieceNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * 5.1.1: a thin green outline and a translucent preview on the closest compatible, empty, visible socket within reach, with one
 * focused placement prompt ("Right-click · Install deck cannon"); occupied, incompatible and locked sockets get their own feedback and a
 * reason; the ghost hides the moment the item, ship, permission, line of sight or target changes, and no player's placement overlay is
 * ever shown to another. Holding a fitting's kit near one's ship, the slot it points at
 * (fleet/KitPick) drawn for this player alone: green where it fits, amber where the slot is taken, red where it is for another kind;
 * the prompt over the hotbar; a right-click fits it (server/ShipyardServer.place checks it all again).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class KitAim {
    /** The slot pointed at now (ship entity id, slot index, its state) or none. */
    private static int ship = -1;
    private static int slot = -1;
    private static int state;
    private static String kind;
    private static long clock;

    private KitAim() {
    }

    /** The kit in either hand (null: none). */
    static FittingKitItem held(LocalPlayer p) {
        if (p.m_21205_().m_41720_() instanceof FittingKitItem kit) {
            return kit;
        }
        return p.m_21206_().m_41720_() instanceof FittingKitItem kit ? kit : null;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        ship = -1;
        slot = -1;
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer p = mc.f_91074_;
        ClientLevel level = mc.f_91073_;
        if (p == null || level == null || p.m_20159_() || mc.f_91080_ != null) {
            return;
        }
        FittingKitItem kit = held(p);
        if (kit == null) {
            return;
        }
        double[] eye = new double[3];
        double[] look = new double[3];
        double[] end = new double[3];
        Vec3 e = p.m_146892_();
        Vec3 l = p.m_20154_();
        double best = Double.MAX_VALUE;
        for (FleetShip s : Decks.ships(level)) {
            if (!s.solid() || !s.near(p.m_20191_(), KitPick.REACH)) {
                continue;
            }
            s.frame.toLocal(e.f_82479_, e.f_82480_, e.f_82481_, eye);
            s.frame.toLocal(e.f_82479_ + l.f_82479_, e.f_82480_ + l.f_82480_, e.f_82481_ + l.f_82481_, end);
            look[0] = end[0] - eye[0];
            look[1] = end[1] - eye[1];
            look[2] = end[2] - eye[2];
            KitPick.Pick pick = KitPick.pick(s.type.bare, s.type.installed, kit.kind, eye, look);
            double d = s.m_20280_(p);
            if (pick != null && d < best) {
                best = d;
                ship = s.m_19879_();
                slot = pick.slot();
                state = pick.state();
                kind = kit.kind;
            }
        }
        if (clock % 5 == 0) {
            FleetShip s = target(level);
            if (s != null) {
                ShipType.Slot sl = s.type.bare.slots.get(slot);
                String what = Shipwright.kindName(sl.kind()).toLowerCase(java.util.Locale.ROOT);
                String where = Shipwright.slotName(sl.socket());
                String text = state == KitPick.FITS ? "[Right-click] Install " + Shipwright.kindName(kind).toLowerCase(java.util.Locale.ROOT) + " (" + where + ")"
                    : state == KitPick.TAKEN ? "Taken: a " + what + " is fitted there (" + where + ")"
                    : "That is a " + what + " slot: this kit fits a " + Shipwright.kindName(kind).toLowerCase(java.util.Locale.ROOT) + " slot";
            }
        }
    }

    static FleetShip target(ClientLevel level) {
        if (ship < 0 || slot < 0) {
            return null;
        }
        return level.m_6815_(ship) instanceof FleetShip s && slot < s.type.bare.slots.size() ? s : null;
    }

    /** A right-click with a kit at a slot it fits: fitted (true: the click is taken). Called first by FleetClient.interact. */
    static boolean use(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.m_91087_();
        if (!event.isUseItem() || mc.f_91073_ == null || mc.f_91074_ == null || held(mc.f_91074_) == null) {
            return false;
        }
        FleetShip s = target(mc.f_91073_);
        if (s == null) {
            return false;
        }
        if (state == KitPick.FITS) {
            PieceNetwork.toServer(new C2SShipyard(s.m_19879_(), Shipwright.PLACE, slot, 0));
            event.setSwingHand(true);
        }
        event.setCanceled(true);
        return true;
    }

    // ------------------------------------------------------------------------------------------------------------ the ghost

    static final class Writer implements FireMesh.Sink {
        VertexConsumer buffer;
        Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            if (com.hexhaki.piece.client.fx.Glow.take(this.matrix, xyz, argb)) {
                return; // kept for the one sorted effect pass
            }
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }

    static final Writer SINK = new Writer();
    private static final double[] Q = new double[12];
    private static final int[] C = new int[4];

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || ship < 0) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel level = mc.f_91073_;
        FleetShip s = level == null ? null : target(level);
        if (s == null) {
            return;
        }
        float partial = event.getPartialTick();
        Frame f = new Frame();
        f.set(s.before.x + (s.frame.x - s.before.x) * partial, s.before.y + (s.frame.y - s.before.y) * partial,
            s.before.z + (s.frame.z - s.before.z) * partial, s.before.yaw + (s.frame.yaw - s.before.yaw) * partial);
        Vec3 cam = event.getCamera().m_90583_();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.matrix = pose.m_85850_().m_252922_();
        int rgb = state == KitPick.FITS ? 0x40FF60 : state == KitPick.TAKEN ? 0xFFB030 : 0xFF4040;
        double pulse = 0.5 + 0.5 * Math.sin((clock + partial) * 0.25);
        try {
            SINK.buffer = buffers.m_6299_(type);
            ShipType.Slot sl = s.type.bare.slots.get(slot);
            if (sl.solids().isEmpty()) {
                double[] m = sl.anchor();
                box(f, s.hullShown, cam, m[0], m[2], 1.0, 0.0, 0.3, 0.3, m[1], m[1] + 0.6, rgb, pulse);
            }
            for (Prism p : sl.solids()) {
                box(f, s.hullShown, cam, p.cx, p.cz, p.ux, p.uz, p.a, p.b, p.minY, p.maxY, rgb, pulse);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "KitAim.stage");
            ship = -1;
        }
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
    }

    /** One of the slot's shapes: translucent faces and a thin bright outline, in her frame {@code f}, less the camera. */
    static void box(Frame f, Vec3 cam, double cx, double cz, double ux, double uz, double a, double b, double y0, double y1, int rgb,
        double pulse) {
        box(f, null, cam, cx, cz, ux, uz, a, b, y0, y1, rgb, pulse);
    }

    /** As above, rocking with her hull ({@code hull}: her hull bone's pose, fleet/ShipPose.swayed; null: her frame as it is). */
    static void box(Frame f, double[] hull, Vec3 cam, double cx, double cz, double ux, double uz, double a, double b, double y0, double y1,
        int rgb, double pulse) {
        double grow = 0.03;
        a += grow;
        b += grow;
        y0 -= grow;
        y1 += grow;
        double vx = -uz;
        double vz = ux;
        double[][] corners = new double[8][3];
        double[] w = new double[3];
        for (int i = 0; i < 8; i++) {
            double su = (i & 1) == 0 ? -a : a;
            double sv = (i & 2) == 0 ? -b : b;
            double y = (i & 4) == 0 ? y0 : y1;
            if (hull != null) {
                com.hexhaki.piece.fleet.ShipPose.swayed(hull, cx + ux * su + vx * sv, y, cz + uz * su + vz * sv, w);
                f.toWorld(w[0], w[1], w[2], w);
            } else {
                f.toWorld(cx + ux * su + vx * sv, y, cz + uz * su + vz * sv, w);
            }
            corners[i][0] = w[0] - cam.f_82479_;
            corners[i][1] = w[1] - cam.f_82480_;
            corners[i][2] = w[2] - cam.f_82481_;
        }
        int face = (int) Math.round(40 + 40 * pulse) << 24 | rgb;
        int[][] faces = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
        for (int[] q : faces) {
            for (int k = 0; k < 4; k++) {
                Q[k * 3] = corners[q[k]][0];
                Q[k * 3 + 1] = corners[q[k]][1];
                Q[k * 3 + 2] = corners[q[k]][2];
                C[k] = face;
            }
            SINK.quad(Q, C);
        }
        int edge = 0xE0000000 | rgb;
        int[][] edges = {{0, 1}, {2, 3}, {4, 5}, {6, 7}, {0, 2}, {1, 3}, {4, 6}, {5, 7}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
        for (int[] e : edges) {
            line(corners[e[0]], corners[e[1]], edge);
        }
    }

    /** A thin bar between two points (two crossed quads, so it shows from every side). */
    static void line(double[] p, double[] q, int argb) {
        double dx = q[0] - p[0];
        double dy = q[1] - p[1];
        double dz = q[2] - p[2];
        double len = Math.max(1e-6, Math.sqrt(dx * dx + dy * dy + dz * dz));
        double[] b = new double[6];
        FireMesh.basis(dx / len, dy / len, dz / len, b);
        double t = 0.018;
        for (int s = 0; s < 2; s++) {
            double ox = b[s * 3] * t;
            double oy = b[s * 3 + 1] * t;
            double oz = b[s * 3 + 2] * t;
            Q[0] = p[0] - ox;
            Q[1] = p[1] - oy;
            Q[2] = p[2] - oz;
            Q[3] = q[0] - ox;
            Q[4] = q[1] - oy;
            Q[5] = q[2] - oz;
            Q[6] = q[0] + ox;
            Q[7] = q[1] + oy;
            Q[8] = q[2] + oz;
            Q[9] = p[0] + ox;
            Q[10] = p[1] + oy;
            Q[11] = p[2] + oz;
            for (int k = 0; k < 4; k++) {
                C[k] = argb;
            }
            SINK.quad(Q, C);
        }
    }
}
