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
package com.hexhaki.piece.client.noro;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.noro.NoroMirror;
import com.hexhaki.piece.noro.NoroSounds;
import com.hexhaki.piece.noro.PhotonArt;
import com.hexhaki.piece.server.NoroMoves;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The Noro Noro no Mi's photons as every client sees them (server/NoroMoves sends S2CUoFx kinds 180 to 199; client/dragon/UoFx hands them
 * here), drawn once a frame after the particles (alpha blended, depth tested, never additive), eye-centred (noro/PhotonArt). The beam each
 * client traces itself from the user's own look, off the same mirrors (noro/NoroMirror) and up to the same blocks; a mirror sent off flies
 * by its own speed and a slowed shot's crawl each client keeps itself (no stream of positions); the blows held back on a body are kept
 * with it until they land; the beam's hum held through client/LoopSound (faded out the moment it ends); the attack button given back to
 * the game's punch.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class NoroFx {
    private static long clock;
    private static boolean kitAdded;

    /** One short effect in the world (a burst's end, a release, a strike on a mirror, a broken one, the snap). */
    record Spot(int kind, int id, int user, Vec3 at, Vec3 dir, double size, double bx, long born) {
    }

    /** A burst flying: from, its step a tick, its flight, since when. */
    record Shot(Vec3 from, Vec3 step, int ticks, long born) {
    }

    /** A blow held back on a body: the side it was struck on, since when. */
    record Held(double x, double z, long born) {
    }

    /** A slowed thing: until when, since when, a shot's crawl (null for a body), the blows it holds back. */
    static final class Slowed {
        long until;
        final long born;
        final Vec3 crawl;
        final List<Held> held = new ArrayList<>();
        int blows;

        Slowed(long until, long born, Vec3 crawl) {
            this.until = until;
            this.born = born;
            this.crawl = crawl;
        }
    }

    /** A mirror: its glass where it was made, since when, its life, since when it has been flying off (-1: it stands). */
    record Glass(NoroMirror glass, long born, int life, long sent) {
        /** Its glass where it is now. */
        NoroMirror now(double now) {
            double far = sent < 0 ? 0.0 : Math.max(0.0, now - sent) * NoroMoves.MIRROR_SPEED;
            return far == 0.0 ? glass : new NoroMirror(glass.cx - glass.nx * far, glass.cy - glass.ny * far, glass.cz - glass.nz * far, glass.nx, glass.ny, glass.nz);
        }
    }

    /** A dome: its foot, radius, since when, life, since when it has been falling in (-1: it stands). */
    record Dome(Vec3 at, double radius, long born, int life, long fold) {
    }

    /** Noroma Spread held, by user: its fixed way, reach, half angle, since when, until when at the latest. */
    record Cone(Vec3 way, double range, double degrees, long born, long until) {
    }

    /** A wave let go fades over this long. */
    static final double CONE_FADE = 6.0;
    static final int MOST_SPOTS = 64;
    static final int MOST_SLOWED = 96;
    private static final List<Spot> SPOTS = new ArrayList<>();
    static final Map<Integer, Shot> SHOTS = new HashMap<>();
    static final Map<Integer, Long> BEAMS = new HashMap<>();
    static final Map<Integer, Cone> CONES = new HashMap<>();
    static final Map<Integer, Slowed> SLOWED = new HashMap<>();
    static final Map<Integer, Glass> MIRRORS = new HashMap<>();
    static final Map<Integer, Dome> DOMES = new HashMap<>();
    static final double FAR = 160.0;

    private NoroFx() {
    }

    static Entity entity(int id) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        return level == null ? null : level.m_6815_(id);
    }

    static void add(Spot spot) {
        if (SPOTS.size() >= MOST_SPOTS) {
            SPOTS.remove(0);
        }
        SPOTS.add(spot);
    }

    public static void accept(S2CUoFx m) {
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 a = new Vec3(m.ax(), m.ay(), m.az());
        switch (m.kind()) {
            case NoroMoves.SHOT -> SHOTS.put(m.id(), new Shot(at, a, m.ticks(), clock));
            case NoroMoves.POP -> {
                SHOTS.remove(m.id());
                add(new Spot(m.kind(), m.id(), m.user(), at, a, m.size(), m.bx(), clock));
            }
            case NoroMoves.BEAM_ON -> {
                Long since = clock;
                BEAMS.put(m.user(), since);
                com.hexhaki.piece.client.LoopSound.play(NoroSounds.BEAM, entity(m.user()), 1.0F, 1.0F, true, true, 1.0,
                    () -> since.equals(BEAMS.get(m.user())));
            }
            case NoroMoves.BEAM_OFF -> BEAMS.remove(m.user());
            case NoroMoves.CONE_ON -> {
                double l = a.m_82553_();
                Cone cone = new Cone(l < 1.0E-6 ? new Vec3(0, 0, 1) : a.m_82490_(1.0 / l), m.size(), m.bx(), clock, clock + m.ticks() + 2);
                CONES.put(m.user(), cone);
                com.hexhaki.piece.client.LoopSound.play(NoroSounds.SPREAD, entity(m.user()), 1.0F, 1.0F, true, true, 1.0,
                    () -> CONES.get(m.user()) == cone && clock <= cone.until);
            }
            case NoroMoves.CONE_OFF -> CONES.computeIfPresent(m.user(), (k, c) -> new Cone(c.way, c.range, c.degrees, c.born, Math.min(c.until, clock)));
            case NoroMoves.SLOW -> {
                if (SLOWED.size() >= MOST_SLOWED && !SLOWED.containsKey(m.id())) {
                    return;
                }
                Slowed was = SLOWED.get(m.id());
                if (was != null) {
                    was.until = clock + m.ticks();
                } else {
                    SLOWED.put(m.id(), new Slowed(clock + m.ticks(), clock, m.bx() > 0.5 ? a : null));
                }
            }
            case NoroMoves.UNSLOW -> SLOWED.remove(m.id());
            case NoroMoves.STORE -> {
                Slowed s = SLOWED.get(m.id());
                if (s != null) {
                    s.blows = Math.max(s.blows + 1, (int) m.bx());
                    if (s.held.size() >= PhotonArt.PRINTS) {
                        s.held.remove(0);
                    }
                    s.held.add(new Held(-m.ax(), -m.az(), clock));
                }
            }
            case NoroMoves.MIRROR -> MIRRORS.put(m.id(), new Glass(new NoroMirror(m.x(), m.y(), m.z(), m.ax(), m.ay(), m.az()), clock,
                m.ticks(), -1));
            case NoroMoves.MIRROR_SENT -> MIRRORS.computeIfPresent(m.id(), (k, g) -> new Glass(new NoroMirror(m.x(), m.y(), m.z(), m.ax(), m.ay(), m.az()),
                g.born, (int) (clock - g.born) + m.ticks() + 20, clock));
            case NoroMoves.MIRROR_OFF -> {
                MIRRORS.remove(m.id());
                if (m.bx() > 0.5) {
                    add(new Spot(m.kind(), m.id(), m.user(), at, a, m.size(), m.bx(), clock));
                }
            }
            case NoroMoves.FIELD -> DOMES.put(m.id(), new Dome(at, m.size(), clock, m.ticks(), -1));
            case NoroMoves.FOLD -> DOMES.computeIfPresent(m.id(), (k, d) -> new Dome(d.at, d.radius, d.born, (int) (clock - d.born) + 40, clock));
            case NoroMoves.RELEASE, NoroMoves.REFLECT, NoroMoves.SNAP -> add(new Spot(m.kind(), m.id(), m.user(), at, a, m.size(), m.bx(), clock));
            default -> {
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        if (!kitAdded) {
            kitAdded = true;
            ClientKits.KITS.put(Fruit.NORO, new NoroClient()); // the original has no client kit for it
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null || minecraft.m_91104_()) {
            return;
        }
        SPOTS.removeIf(s -> clock - s.born > life(s) + 1);
        SHOTS.entrySet().removeIf(e -> clock - e.getValue().born > e.getValue().ticks + 2);
        BEAMS.entrySet().removeIf(e -> clock - e.getValue() > NoroMoves.BEAM_MOST + 20 || entity(e.getKey()) == null);
        CONES.entrySet().removeIf(e -> clock > e.getValue().until + CONE_FADE || entity(e.getKey()) == null);
        MIRRORS.entrySet().removeIf(e -> clock - e.getValue().born > e.getValue().life + 1);
        DOMES.entrySet().removeIf(e -> clock - e.getValue().born > e.getValue().life + 1 || e.getValue().fold >= 0 && clock - e.getValue().fold > PhotonArt.FOLD);
        SLOWED.entrySet().removeIf(e -> clock > e.getValue().until + 20);
        // a slowed shot crawls on every client as on the server (its gravity is off, its speed kept down to the crawl)
        for (Map.Entry<Integer, Slowed> e : SLOWED.entrySet()) {
            Vec3 crawl = e.getValue().crawl;
            if (crawl != null) {
                Entity shot = level.m_6815_(e.getKey());
                if (shot != null) {
                    shot.m_20256_(crawl);
                }
            }
        }
    }

    static double life(Spot s) {
        return switch (s.kind) {
            case NoroMoves.POP -> PhotonArt.POP_LIFE;
            case NoroMoves.REFLECT -> PhotonArt.STRIKE_LIFE;
            case NoroMoves.RELEASE -> PhotonArt.releaseLife(s.size);
            case NoroMoves.MIRROR_OFF -> PhotonArt.SHATTER_LIFE;
            case NoroMoves.SNAP -> PhotonArt.SNAP_LIFE;
            default -> 20;
        };
    }

    /** The attack button the game's own punch with the Noro fruit (the original's fruit keys take it). */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST, receiveCanceled = true)
    public static void punch(net.minecraftforge.client.event.InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack() || !event.isCanceled()) {
            return;
        }
        net.minecraft.client.player.LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (self == null || BEAMS.containsKey(self.m_19879_()) || CONES.containsKey(self.m_19879_()) && CONES.get(self.m_19879_()).until > clock || !com.hexhaki.fruit.client.FruitClient.active()
            || com.hexhaki.fruit.client.FruitClient.fruit(self.m_19879_()) != Fruit.NORO || !self.m_21205_().m_41619_()) {
            return;
        }
        event.setCanceled(false);
        event.setSwingHand(true);
    }

    // ------------------------------------------------------------------------------------------------------ the drawing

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

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || SPOTS.isEmpty() && SHOTS.isEmpty() && BEAMS.isEmpty()
            && SLOWED.isEmpty() && MIRRORS.isEmpty() && DOMES.isEmpty() && CONES.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.matrix = pose.m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        try {
            SINK.buffer = buffers.m_6299_(type);
            draw(level, cam, partial);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "NoroFx.stage");
            clear();
        }
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
    }

    static boolean far(Vec3 at, Vec3 cam) {
        return at.m_82557_(cam) > FAR * FAR;
    }

    /** Whether {@code id} is the local player seen from their own eyes. */
    static boolean own(int id) {
        Minecraft minecraft = Minecraft.m_91087_();
        return minecraft.f_91074_ != null && minecraft.f_91074_.m_19879_() == id && minecraft.f_91066_.m_92176_() == net.minecraft.client.CameraType.FIRST_PERSON;
    }

    private static final double[] WAY = new double[3];

    static void draw(ClientLevel level, Vec3 cam, float partial) {
        double cx = cam.f_82479_;
        double cy = cam.f_82480_;
        double cz = cam.f_82481_;
        double now = clock + partial;
        for (Map.Entry<Integer, Dome> e : DOMES.entrySet()) {
            Dome d = e.getValue();
            if (!far(d.at, cam)) {
                PhotonArt.field(SINK, d.at.f_82479_ - cx, d.at.f_82480_ - cy, d.at.f_82481_ - cz, d.radius, now - d.born, d.life, d.fold < 0 ? -1.0 : now - d.fold, e.getKey());
            }
        }
        for (Map.Entry<Integer, Glass> e : MIRRORS.entrySet()) {
            Glass g = e.getValue();
            NoroMirror m = g.now(now);
            PhotonArt.mirror(SINK, m.cx - cx, m.cy - cy, m.cz - cz, m, now - g.born, g.life, g.sent < 0 ? -1.0 : now - g.sent, e.getKey());
        }
        for (Map.Entry<Integer, Slowed> e : SLOWED.entrySet()) {
            Entity body = level.m_6815_(e.getKey());
            if (body != null) {
                slowed(body, e.getKey(), e.getValue(), cam, partial, now);
            }
        }
        for (Map.Entry<Integer, Shot> e : SHOTS.entrySet()) {
            Shot s = e.getValue();
            double age = now - s.born;
            Vec3 p = s.from.m_82549_(s.step.m_82490_(age));
            if (far(p, cam)) {
                continue;
            }
            double l = Math.max(1.0E-6, s.step.m_82553_());
            PhotonArt.shot(SINK, p.f_82479_ - cx, p.f_82480_ - cy, p.f_82481_ - cz, s.step.f_82479_ / l, s.step.f_82480_ / l, s.step.f_82481_ / l, l * age, age, e.getKey());
        }
        for (Map.Entry<Integer, Long> e : BEAMS.entrySet()) {
            Entity user = level.m_6815_(e.getKey());
            if (user != null) {
                beam(level, user, cam, partial, now - e.getValue(), now);
            }
        }
        for (Map.Entry<Integer, Cone> e : CONES.entrySet()) {
            Entity user = level.m_6815_(e.getKey());
            if (user == null) {
                continue;
            }
            Cone c = e.getValue();
            // from between the hands, along the way fixed when it was pressed (it never turns while held)
            Vec3 from = user.m_20299_(partial).m_82549_(c.way.m_82490_(0.7)).m_82520_(0.0, -0.35, 0.0);
            double left = 1.0 - Math.max(0.0, now - c.until) / CONE_FADE;
            if (!far(from, cam) && left > 0.0) {
                PhotonArt.spread(SINK, from.f_82479_ - cx, from.f_82480_ - cy, from.f_82481_ - cz, c.way.f_82479_, c.way.f_82480_, c.way.f_82481_, c.range, c.degrees, left,
                    own(e.getKey()), now - c.born, e.getKey());
            }
        }
        for (Spot s : SPOTS) {
            double age = now - s.born;
            double x = s.at.f_82479_ - cx;
            double y = s.at.f_82480_ - cy;
            double z = s.at.f_82481_ - cz;
            if (far(s.at, cam)) {
                continue;
            }
            switch (s.kind) {
                case NoroMoves.POP -> {
                    if (s.size > 1.0) {
                        PhotonArt.release(SINK, x, y, z, 0.35, age + 1.5, s.id); // the field shut on its middle
                    } else {
                        PhotonArt.pop(SINK, x, y, z, age, s.bx > 0.5, s.id);
                    }
                }
                case NoroMoves.REFLECT -> PhotonArt.strike(SINK, x, y, z, s.dir.f_82479_, s.dir.f_82480_, s.dir.f_82481_, age, (int) s.born);
                case NoroMoves.RELEASE -> PhotonArt.release(SINK, x, y, z, s.size, age, s.id);
                case NoroMoves.MIRROR_OFF -> PhotonArt.shatter(SINK, x, y, z, new NoroMirror(x, y, z, s.dir.f_82479_, s.dir.f_82480_, s.dir.f_82481_), s.bx > 1.5, age, s.id);
                case NoroMoves.SNAP -> PhotonArt.snap(SINK, x, y, z, s.dir.f_82479_, s.dir.f_82481_, own(s.user), age, s.id);
                default -> {
                }
            }
        }
    }

    /** One slowed body or shot this frame: a shot's bubble; a body's dial, the photons about it, the blows it holds back. */
    static void slowed(Entity body, int id, Slowed s, Vec3 cam, float partial, double now) {
        double x = body.f_19790_ + (body.m_20185_() - body.f_19790_) * partial - cam.f_82479_;
        double y = body.f_19791_ + (body.m_20186_() - body.f_19791_) * partial - cam.f_82480_;
        double z = body.f_19792_ + (body.m_20189_() - body.f_19792_) * partial - cam.f_82481_;
        if (x * x + y * y + z * z > FAR * FAR) {
            return;
        }
        double age = now - s.born;
        if (s.crawl != null) {
            double l = Math.max(1.0E-6, s.crawl.m_82553_());
            PhotonArt.slowShot(SINK, x, y + body.m_20206_() * 0.5, z, s.crawl.f_82479_ / l, s.crawl.f_82480_ / l, s.crawl.f_82481_ / l, age, id);
            return;
        }
        if (!(body instanceof LivingEntity) || own(id)) {
            return;
        }
        double left = Math.max(0.0, Math.min(1.0, (s.until - now) / (double) com.hexhaki.piece.server.NoroSlow.LENGTH));
        PhotonArt.slowed(SINK, x, y, z, body.m_20205_(), body.m_20206_(), left, age, id);
        for (int i = 0; i < s.held.size(); i++) {
            Held h = s.held.get(i);
            PhotonArt.held(SINK, x, y, z, h.x, h.z, i, s.blows, body.m_20205_(), body.m_20206_(), now - h.born, now);
        }
    }

    /** One user's beam this frame: from the hands along the look, up to the blocks, off the mirrors (as the server traces it). */
    static void beam(ClientLevel level, Entity user, Vec3 cam, float partial, double age, double now) {
        Vec3 look = user.m_20252_(partial);
        Vec3 from = user.m_20299_(partial).m_82549_(look.m_82490_(0.7)).m_82520_(0.0, -0.35, 0.0);
        WAY[0] = look.f_82479_;
        WAY[1] = look.f_82480_;
        WAY[2] = look.f_82481_;
        boolean own = own(user.m_19879_());
        double left = NoroMoves.BEAM_RANGE;
        for (int bounce = 0; bounce < 3 && left > 0.1; bounce++) {
            Vec3 way = new Vec3(WAY[0], WAY[1], WAY[2]);
            Vec3 to = from.m_82549_(way.m_82490_(left));
            BlockHitResult block = Hulls.clip(level, from, to, user);
            double at = block.m_6662_() == HitResult.Type.BLOCK ? block.m_82450_().m_82554_(from) : left;
            NoroMirror hit = null;
            for (Glass g : MIRRORS.values()) {
                NoroMirror glass = g.now(now);
                double t = glass.hit(from.f_82479_, from.f_82480_, from.f_82481_, WAY[0], WAY[1], WAY[2], at);
                if (t > 0) {
                    at = t;
                    hit = glass;
                }
            }
            Vec3 end = from.m_82549_(way.m_82490_(at));
            PhotonArt.beam(SINK, from.f_82479_ - cam.f_82479_, from.f_82480_ - cam.f_82480_, from.f_82481_ - cam.f_82481_, end.f_82479_ - cam.f_82479_,
                end.f_82480_ - cam.f_82480_, end.f_82481_ - cam.f_82481_, NoroMoves.BEAM_RANGE - left, own, age, user.m_19879_());
            if (hit == null) {
                return;
            }
            hit.reflect(WAY);
            left -= at;
            from = end;
        }
    }

    static void clear() {
        SPOTS.clear();
        SHOTS.clear();
        BEAMS.clear();
        CONES.clear();
        SLOWED.clear();
        MIRRORS.clear();
        DOMES.clear();
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }
}
