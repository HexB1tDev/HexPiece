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
package com.hexhaki.piece.client.sword;

import com.hexhaki.piece.client.fx.Glow;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.network.S2CSwordFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.sword.BladeSparks;
import com.hexhaki.piece.sword.NamedArt;
import com.hexhaki.piece.sword.NamedEdge;
import com.hexhaki.piece.sword.SwordAnims;
import com.hexhaki.piece.sword.SwordMove;
import com.hexhaki.piece.sword.SwordRules;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * What a sword fight looks like besides the blade (no fire nor any unrelated element). Nothing is drawn after a swung blade:
 * <ul>
 *   <li>a katana's or a saber's cut that lands ({@link S2CSwordFx#CUT}): sparks and a ring where it hit, in the blade's own colours, or
 *       with Ryou up in the colour of the will ({@link BladeSparks});</li>
 *   <li>the iai: air drawn in to the saya's mouth as it is held, the air burst where the dash starts ({@link S2CSwordFx#RUSH});</li>
 *   <li>a mace's and a naginata's blow that lands: a glint and sparks ({@link S2CSwordFx#HIT}); the charged cut's release: dust and a
 *       wave of cut air.</li>
 * </ul>
 * Napoleon alone keeps the thin ribbon it was finished with ({@link #record}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class SwordFx {
    public static final ResourceLocation WHITE_TEXTURE = ResourceLocation.m_214293_("hexhaki", "textures/piece/white.png");
    static final double TRAIL_LIFE = 0.16;
    static final int STEEL = 0xFFE6EEF8;
    private static final Random RANDOM = new Random();
    private static final Map<Integer, ArrayDeque<double[]>> TRAILS = new HashMap<>();
    /** The view rotation of this frame (columns of the camera's turn, from the level's first stage), to take a layer's points to the world. */
    private static final float[][] VIEW = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};

    private SwordFx() {
    }

    public static void accept(S2CSwordFx message) {
        Vec3 at = new Vec3(message.x(), message.y(), message.z());
        if (!PieceFx.near(at, 64.0)) {
            return;
        }
        Vec3 dir = new Vec3(message.dx(), 0.0, message.dz());
        dir = dir.m_82556_() < 1.0E-6 ? new Vec3(0, 0, 1) : dir.m_82541_();
        switch (message.kind()) {
            case S2CSwordFx.HIT -> hit(at, dir, (int) message.dy(), message.color());
            case S2CSwordFx.RELEASE -> release(at, dir, message.dy());
            case S2CSwordFx.QUICK -> quick(at, dir, message.dy() > 0.0 ? message.dy() : 5.0, message.color() == 1);
            case S2CSwordFx.CUT -> mark(new Mark(CUT, at, dir, (int) message.dy(), light(message.color()), born(), RANDOM.nextInt(1 << 20)));
            case S2CSwordFx.RUSH -> mark(new Mark(RUSH, at, dir, 0, light(message.color()), born(), RANDOM.nextInt(1 << 20)));
            case S2CSwordFx.NAMED -> {
                Katana[] all = Katana.values();
                NamedEdge edge = NamedEdge.of(all[Math.floorMod((int) message.dy(), all.length)]);
                if (edge != null) {
                    while (NAMED.size() >= MOST_NAMED) {
                        NAMED.poll();
                    }
                    NAMED.add(new Named(edge, at, dir, message.color(), born(), RANDOM.nextInt(1 << 20)));
                }
            }
            case S2CSwordFx.DUST -> com.hexhaki.piece.client.mochi.MochiFx.dust(at);
            default -> {
            }
        }
    }

    // --- what the katanas and the sabers throw ---------------------------------------------------------------------------------------

    static final int CUT = 0;
    static final int RUSH = 1;
    /** One effect standing in the world: what, where, which way, how heavy a cut, its colours, since when. */
    record Mark(int kind, Vec3 at, Vec3 dir, int weight, BladeSparks.Look look, double born, int seed) {
        double life() {
            return this.kind == CUT ? BladeSparks.landed(this.weight) : BladeSparks.BURST;
        }
    }

    /** The most of them at once: the oldest goes first. */
    static final int MOST_MARKS = 64;
    static final double FAR = 64.0;
    private static final ArrayDeque<Mark> MARKS = new ArrayDeque<>();

    static void mark(Mark mark) {
        while (MARKS.size() >= MOST_MARKS) {
            MARKS.poll();
        }
        MARKS.add(mark);
    }

    static double born() {
        Minecraft minecraft = Minecraft.m_91087_();
        return minecraft.f_91073_ == null ? 0.0 : minecraft.f_91073_.m_46467_() + (double) minecraft.m_91296_();
    }

    /** The colours a packet's colour stands for (0: plain steel's). */
    static BladeSparks.Look light(int colour) {
        return colour == 0 ? BladeSparks.look(null, 0) : BladeSparks.lit(colour);
    }

    /** A named edge seen (sword/NamedArt): whose blade's, where, which way it was cut, whom it is for, since when. */
    record Named(NamedEdge edge, Vec3 at, Vec3 dir, int who, double born, int seed) {
    }

    /** The most of them at once, over all fights near: the oldest goes first. */
    static final int MOST_NAMED = 6;
    private static final ArrayDeque<Named> NAMED = new ArrayDeque<>();

    /** Every named edge in its place: with whoever it is for as long as they are there, where it was set free once they are gone. */
    private static void drawNamed(ClientLevel level, Vec3 cam, float partial, double now) {
        NAMED.removeIf(n -> now - n.born >= NamedEdge.SEEN || now < n.born - 20.0);
        for (Named n : NAMED) {
            net.minecraft.world.entity.Entity who = level.m_6815_(n.who);
            Vec3 at = who == null ? n.at : who.m_20318_(partial);
            double x = at.f_82479_ - cam.f_82479_;
            double y = at.f_82480_ - cam.f_82480_;
            double z = at.f_82481_ - cam.f_82481_;
            if (x * x + y * y + z * z > FAR * FAR) {
                continue;
            }
            double half = who == null ? 0.3 : Math.min(1.6, who.m_20205_() * 0.5);
            double high = who == null ? 1.8 : Math.min(4.5, who.m_20206_());
            NamedArt.draw(SINK, n.edge, new NamedArt.Body(x, y, z, half, high, n.dir.f_82479_, n.dir.f_82481_), Math.max(0.0, now - n.born), n.seed);
        }
    }

    private static final class Writer implements FireMesh.Sink {
        VertexConsumer buffer;
        Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            if (Glow.take(this.matrix, xyz, argb)) {
                return; // kept for the one sorted effect pass
            }
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }

    private static final Writer SINK = new Writer();

    static void drawSparks(PoseStack pose, Vec3 cam, float partial) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return;
        }
        MultiBufferSource.BufferSource buffers = Minecraft.m_91087_().m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.buffer = buffers.m_6299_(type);
        SINK.matrix = pose.m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        double now = level.m_46467_() + (double) partial;
        MARKS.removeIf(m -> now - m.born >= m.life() || now < m.born - 20.0);
        for (Mark m : MARKS) {
            double x = m.at.f_82479_ - cam.f_82479_;
            double y = m.at.f_82480_ - cam.f_82480_;
            double z = m.at.f_82481_ - cam.f_82481_;
            double age = Math.max(0.0, now - m.born);
            switch (m.kind) {
                case CUT -> BladeSparks.landed(SINK, x, y, z, m.dir.f_82479_, m.dir.f_82481_, m.weight, age, m.look, m.seed);
                default -> BladeSparks.burst(SINK, x, y, z, m.dir.f_82479_, m.dir.f_82481_, age, m.look, m.seed);
            }
        }
        drawNamed(level, cam, partial, now);
        for (int id : SwordClient.seen()) {
            int anim = SwordClient.anim(id);
            if (anim != SwordAnims.IAI && anim != SwordAnims.IAI_DRAWN || !(level.m_6815_(id) instanceof AbstractClientPlayer player) || player.m_20145_()) {
                continue;
            }
            Vec3 at = player.m_20318_(partial);
            double x = at.f_82479_ - cam.f_82479_;
            double y = at.f_82480_ - cam.f_82480_;
            double z = at.f_82481_ - cam.f_82481_;
            if (x * x + y * y + z * z > FAR * FAR) {
                continue;
            }
            Katana katana = SwordClient.katana(id);
            float ticks = SwordClient.ticks(player, partial);
            double turned = player.f_20885_ - player.f_20886_;
            double yaw = Math.toRadians(player.f_20886_ + partial * (turned - 360.0 * Math.round(turned / 360.0)));
            double[] mouth = BladeSparks.mouth(SwordAnims.name(anim, katana), SwordAnims.frame(anim, ticks), anim == SwordAnims.IAI ? 0.0 : 0.55,
                new BladeSparks.Stand(x, y, z, yaw));
            if (mouth != null) {
                int haki = HakiDraw.haki(player) == 2 ? HakiDraw.color(player, 2) : 0;
                BladeSparks.gather(SINK, mouth[0], mouth[1], mouth[2], ticks, SwordRules.CHARGE_MAX, BladeSparks.look(katana, haki), id);
            }
        }
        buffers.m_109912_(type);
        SINK.buffer = null;
    }

    static double r(double spread) {
        return (RANDOM.nextDouble() - 0.5) * 2.0 * spread;
    }

    /** A cut landed: an edge glint, sparks fanned along the cut, a ring. */
    static void hit(Vec3 at, Vec3 dir, int weight, int color) {
        int tint = color == 0 ? 0xFFFFF6E0 : color | 0xFF000000;
        Vec3 side = new Vec3(-dir.f_82481_, 0, dir.f_82479_);
        PieceFx.at(PieceFx.SPARK, true, 4, at).colors(0xFFFFFFFF, tint & 0x00FFFFFF).size(0.7 + weight * 0.12, 0.05).bloom(0).spawn();
        int n = PieceFx.count(8 + weight * 4);
        for (int i = 0; i < n; i++) {
            Vec3 velocity = dir.m_82490_(0.25 + RANDOM.nextDouble() * 0.35).m_82549_(side.m_82490_(r(0.35))).m_82520_(0, r(0.25) + 0.05, 0);
            PieceFx.at(PieceFx.SPARK, true, 5 + RANDOM.nextInt(4), at.m_82520_(r(0.2), r(0.3), r(0.2))).velocity(velocity)
                .colors(tint, 0x00FF9040).size(0.14, 0.03).drag(0.82).fall(0.02).spawn();
        }
        PieceFx.at(PieceFx.RING, true, 5, at).colors(0x80FFFFFF, 0x00FFFFFF).size(0.2, 1.2 + 0.3 * weight).bloom(0).spawn();
    }

    /** The charged cut released without Haki: the ground's dust thrown forward and a wide cut of air. */
    static void release(Vec3 feet, Vec3 dir, double charge) {
        Vec3 point = feet.m_82549_(dir.m_82490_(1.6)).m_82520_(0, 1.0, 0);
        PieceFx.at(PieceFx.SLASH, false, 6, point).velocity(dir.m_82490_(0.25)).colors(0xB0FFFFFF, 0x00FFFFFF)
            .size(1.6 + charge, 2.8 + charge * 1.5).drag(0.8).bloom(0).spawn();
        int n = PieceFx.count(10 + (int) (charge * 10));
        for (int i = 0; i < n; i++) {
            PieceFx.at(PieceFx.PUFF, false, 14 + RANDOM.nextInt(8), feet.m_82549_(dir.m_82490_(0.8 + RANDOM.nextDouble() * 1.5))
                .m_82520_(r(0.6), 0.1, r(0.6))).velocity(dir.m_82490_(0.12).m_82520_(0, 0.03, 0)).colors(0x90B8AC98, 0x00B8AC98)
                .size(0.5, 1.4).drag(0.86).spawn();
        }
    }

    /** The quick draw: a line of cut air down the dash. */
    /**
     * The quick draw's dash: white streaks rushing down the {@code length} blocks run (4.8.8: the iai's, as long as it was held).
     * {@code cut}: 4.8.8, the iai's cut at the sheathing's click: the line that was run flashes again, thin and bright, the air itself
     * cut along it.
     */
    static void quick(Vec3 feet, Vec3 dir, double length, boolean cut) {
        int count = PieceFx.count((int) Math.round(14 * Math.max(1.0, length / 5.0) * (cut ? 1.4 : 1.0)));
        for (int i = 0; i < count; i++) {
            double along = RANDOM.nextDouble() * length;
            Vec3 at = feet.m_82549_(dir.m_82490_(along)).m_82520_(r(cut ? 0.12 : 0.3), (cut ? 1.1 : 0.9) + r(cut ? 0.25 : 0.5), r(cut ? 0.12 : 0.3));
            if (cut) {
                PieceFx.at(PieceFx.STREAK, false, 6 + RANDOM.nextInt(5), at).velocity(dir.m_82490_(0.15)).colors(0xF0FFFFFF, 0x00E8F4FF)
                    .size(0.9, 0.04).drag(0.6).bloom(1).spawn();
            } else {
                PieceFx.at(PieceFx.STREAK, false, 5 + RANDOM.nextInt(4), at).velocity(dir.m_82490_(0.6)).colors(0xD0FFFFFF, 0x00FFFFFF)
                    .size(0.5, 0.06).drag(0.8).bloom(0).spawn();
            }
        }
    }

    // --- Napoleon's ribbon -----------------------------------------------------------------------------------------------------------------

    /** Is a cut's window open {@code ticks} into {@code anim} (or about to: the trail leads the hit by a tick)? */
    static boolean cutting(int anim, float ticks) {
        if (anim >= SwordAnims.MOVES) {
            SwordMove move = SwordMove.byOrdinal(anim - SwordAnims.MOVES);
            if (move != null) {
                for (SwordMove.Cut cut : move.cuts()) {
                    if (ticks >= cut.from() - 1.5F && ticks <= cut.to() + 0.5F) {
                        return true;
                    }
                }
            }
            return false;
        }
        return anim == SwordAnims.RELEASE && ticks >= 0.5F && ticks <= 3.5F
            || (anim == SwordAnims.QUICK_DRAW || anim == SwordAnims.QUICK_CUT) && ticks >= 3.0F && ticks <= 7.0F;
    }

    /** From the sword layer, Napoleon drawn now: its middle and its point in the pose's frame (model px along the blade). */
    static void record(AbstractClientPlayer player, PoseStack pose, float ticks) {
        if (SwordClient.katana(player.m_19879_()) != Katana.NAPOLEON || !cutting(SwordClient.anim(player.m_19879_()), ticks)) {
            return;
        }
        Matrix4f matrix = pose.m_85850_().m_252922_();
        float px = KatanaRenderer.px(SwordClient.katana(player.m_19879_())); // 2.6.2: the blade's own size
        double[] a = world(matrix, 0.0F, 9.0F * px, 0.0F);
        double[] b = world(matrix, 0.0F, 21.0F * px, 0.0F);
        ArrayDeque<double[]> trail = TRAILS.computeIfAbsent(player.m_19879_(), id -> new ArrayDeque<>());
        trail.add(new double[] {System.nanoTime() / 1.0E9, a[0], a[1], a[2], b[0], b[1], b[2]});
        while (trail.size() > 48) {
            trail.poll();
        }
    }

    /** A point of the pose's frame in the world (the camera's position and turn undone). */
    public static double[] world(Matrix4f matrix, float x, float y, float z) {
        Vector3f v = new Vector3f(x, y, z);
        matrix.transformPosition(v);
        return fromView(v.x, v.y, v.z);
    }

    /** 4.2.1: a point of the view's own space (blocks: x right, y up, -z ahead of the camera) in the world. */
    public static double[] fromView(double x, double y, double z) {
        Camera camera = Minecraft.m_91087_().f_91063_.m_109153_();
        Vec3 cam = camera.m_90583_();
        double wx = VIEW[0][0] * x + VIEW[0][1] * y + VIEW[0][2] * z;
        double wy = VIEW[1][0] * x + VIEW[1][1] * y + VIEW[1][2] * z;
        double wz = VIEW[2][0] * x + VIEW[2][1] * y + VIEW[2][2] * z;
        return new double[] {cam.f_82479_ + wx, cam.f_82480_ + wy, cam.f_82481_ + wz};
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            // the view's turn this frame: each world axis as the level's pose stack turns it; its transpose takes view to world
            Matrix4f matrix = event.getPoseStack().m_85850_().m_252922_();
            for (int i = 0; i < 3; i++) {
                Vector3f axis = new Vector3f(i == 0 ? 1 : 0, i == 1 ? 1 : 0, i == 2 ? 1 : 0);
                matrix.transformPosition(axis);
                VIEW[i][0] = axis.x;
                VIEW[i][1] = axis.y;
                VIEW[i][2] = axis.z;
            }
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            try {
                if (!TRAILS.isEmpty()) {
                    drawTrails(event.getPoseStack(), event.getCamera().m_90583_());
                }
                if (!MARKS.isEmpty() || !NAMED.isEmpty() || SwordClient.busy()) {
                    drawSparks(event.getPoseStack(), event.getCamera().m_90583_(), event.getPartialTick());
                }
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "SwordFx.stage");
                clear();
            }
        }
    }

    static void drawTrails(PoseStack pose, Vec3 cam) {
        double now = System.nanoTime() / 1.0E9;
        MultiBufferSource.BufferSource buffers = Minecraft.m_91087_().m_91269_().m_110104_();
        // 2.1.9: sword swings came out black, so alpha blended, not additive: some setups draw additive "eyes" geometry opaque,
        // and the trail's dim additive steel came out as a dark sheet; a pale streak whose opacity is its strength reads the same anywhere
        RenderType type = RenderType.m_269166_();
        VertexConsumer buffer = buffers.m_6299_(type);
        pose.m_85836_();
        pose.m_252880_((float) -cam.f_82479_, (float) -cam.f_82480_, (float) -cam.f_82481_);
        Matrix4f matrix = pose.m_85850_().m_252922_();
        Matrix3f normal = pose.m_85850_().m_252943_();
        Iterator<Map.Entry<Integer, ArrayDeque<double[]>>> it = TRAILS.entrySet().iterator();
        while (it.hasNext()) {
            ArrayDeque<double[]> trail = it.next().getValue();
            while (!trail.isEmpty() && now - trail.peek()[0] > TRAIL_LIFE) {
                trail.poll();
            }
            if (trail.size() < 2) {
                if (trail.isEmpty()) {
                    it.remove();
                }
                continue;
            }
            double[] previous = null;
            for (double[] s : trail) {
                if (previous != null) {
                    float a0 = (float) Math.max(0.0, 1.0 - (now - previous[0]) / TRAIL_LIFE) * 0.42F;
                    float a1 = (float) Math.max(0.0, 1.0 - (now - s[0]) / TRAIL_LIFE) * 0.42F;
                    ribbon(buffer, matrix, normal, previous, s, a0, a1);
                }
                previous = s;
            }
        }
        pose.m_85849_();
        buffers.m_109912_(type);
    }


    /** One stretch of the ribbon, both faces: pale steel, as opaque as its strength (strongest along the edge, fading behind). */
    static void ribbon(VertexConsumer buffer, Matrix4f matrix, Matrix3f normal, double[] p, double[] q, float a0, float a1) {
        float r = ((STEEL >> 16) & 255) / 255.0F;
        float g = ((STEEL >> 8) & 255) / 255.0F;
        float bl = (STEEL & 255) / 255.0F;
        double[][] corners = {{p[1], p[2], p[3], a0 * 0.35}, {p[4], p[5], p[6], a0}, {q[4], q[5], q[6], a1}, {q[1], q[2], q[3], a1 * 0.35}};
        for (int side = 0; side < 2; side++) {
            for (int k = 0; k < 4; k++) {
                double[] c = corners[side == 0 ? k : 3 - k];
                float a = (float) Math.min(0.8, c[3] * 1.3);
                if (!Glow.vertex(matrix, (float) c[0], (float) c[1], (float) c[2], r, g, bl, a)) { // kept for the one sorted effect pass
                    buffer.m_252986_(matrix, (float) c[0], (float) c[1], (float) c[2]).m_85950_(r, g, bl, a).m_5752_();
                }
            }
        }
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }

    private static void clear() {
        TRAILS.clear();
        MARKS.clear();
        NAMED.clear();
    }
}
