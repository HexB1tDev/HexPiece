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
package com.hexhaki.piece.client.supa;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.piece.client.ClipPace;
import com.hexhaki.piece.client.LoopSound;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.npc.StylePoser;
import com.hexhaki.piece.client.sword.BladeCoatClient;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.SupaMoves;
import com.hexhaki.piece.style.StyleShow;
import com.hexhaki.piece.supa.SupaArt;
import com.hexhaki.piece.supa.SupaPace;
import com.hexhaki.piece.supa.SupaSounds;
import com.hexhaki.piece.supa.SupaSteel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The Supa Supa no Mi as every client sees it (server/SupaMoves sends S2CUoFx kinds 200 to 219; client/dragon/UoFx hands them here): how
 * far out each body's blades are ({@link Body}: they grow and slide back, never appear), the trails their edges leave, worked out from the
 * clip itself (supa/SupaArt.trail), the whirl and the great drill round a body, the cuts in the air, the sparks under the skates, the loops of
 * the skates, the drills and the whirl, and one's own body in the moves that carry it: a dash on supa/SupaPace's curve, over the ground with the
 * body's own weight, and Atomic Spurt's skating, which is steered here, on the skater's own client, so it answers at once.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class SupaFx {
    /** The blade masks (server/SupaMoves has the same), and their places in a body's list. */
    static final int ARMS = 1;
    static final int SKATES = 8;
    static final int STEEL = 16;
    static final int KINDS = 5;
    /** How much further out a blade is each tick, by kind, and how much further in (the steel skin climbs and falls slower). */
    static final float[] OUT = {0.27F, 0.30F, 0.22F, 0.27F, 0.115F};
    static final float[] IN = {0.22F, 0.22F, 0.20F, 0.20F, 0.14F};

    private static long clock;
    private static boolean kitAdded;

    /** A body's blades (arm blades, finger blades, drills, skates, steel skin): out until when, how far out now and a tick ago; its clip. */
    static final class Body {
        final long[] until = new long[KINDS];
        final float[] now = new float[KINDS];
        final float[] was = new float[KINDS];
        float stored;
        String clip = "";
        long begun;
        /** The held blade's extra length, eased back after it is let go. */
        float grown;
        float grownWas;

        boolean any() {
            for (int k = 0; k < KINDS; k++) {
                if (this.now[k] > 0.0F || this.was[k] > 0.0F) {
                    return true;
                }
            }
            return false;
        }

        boolean arms() {
            return this.now[0] + this.was[0] + this.now[1] + this.was[1] + this.now[2] + this.was[2] > 0.0F;
        }

        /** How far blade {@code kind} is out: springing out past its length, sliding straight back. */
        double out(int kind, float partial) {
            double t = this.was[kind] + (this.now[kind] - this.was[kind]) * partial;
            return this.now[kind] >= this.was[kind] ? SupaArt.spring(t) : t * t * (3.0 - 2.0 * t);
        }

        /** How much of the body is steel. */
        double steel(float partial) {
            return this.was[4] + (this.now[4] - this.was[4]) * partial;
        }

        /** How far into the held slash's charge (0 to 1), 0 when none is held. */
        double charge(float partial) {
            return this.clip.equals("supa_draw") ? Math.max(0.0, Math.min(1.0, (clock - this.begun + partial) / SupaMoves.CHARGE_FULL)) : 0.0;
        }

        /** The right arm blade's size: up to two thirds longer as the slash is held. */
        double grown(float partial) {
            return 1.0 + 0.66 * (this.grownWas + (this.grown - this.grownWas) * partial);
        }

        /** The light in the metal: gathering in a held blade, beating once it is full. */
        double heat(float partial) {
            double c = this.charge(partial);
            return c <= 0.0 ? 0.0 : 0.22 * c + (c >= 1.0 ? 0.12 * Math.sin((clock + partial) * 0.9) : 0.0);
        }
    }

    /** A cut flying: from, its step a tick, its flight, since when, an X or a crescent, its scale, its roll, its user's coat. */
    record Slash(Vec3 from, Vec3 step, int ticks, long born, boolean cross, double scale, double tilt, double coat) {
    }

    /** One short effect in the world; {@code on} the body it follows (-1 none). */
    record Spot(int kind, Vec3 at, Vec3 a, double bx, double by, double size, long born, int seed, double coat, int on, boolean cross, double life) {
    }

    /** Broken ground under a burst of blades: how it lies there. */
    record Broken(Vec3 at, double radius, com.hexhaki.piece.client.gura.GuraFx.Lie lie, long born, int seed) {
    }

    /** A dash's wake: whose, where it began and ends, how long it gathers and lasts, Spiral Hollow's or Sparkling Daisy's. */
    record Wake(int user, Vec3 from, Vec3 to, long born, int wind, int ticks, boolean drill, double coat) {
    }

    static final int MOST_SPOTS = 72;
    static final int MOST_SLASHES = 32;
    static final Map<Integer, Body> BODIES = new HashMap<>();
    static final Map<Integer, Slash> SLASHES = new HashMap<>();
    private static final List<Spot> SPOTS = new ArrayList<>();
    private static final List<Wake> WAKES = new ArrayList<>();
    private static final List<Broken> GROUND = new ArrayList<>();
    static final int MOST_GROUND = 8;
    /** A client's own effects among the spots: what a skate's edge throws up. */
    private static final int SPRAY = -1;
    static final double FAR = 160.0;
    /** Trails are drawn no further than this. */
    static final double TRAILS = 72.0;

    private SupaFx() {
    }

    static Entity entity(int id) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        return level == null ? null : level.m_6815_(id);
    }

    static double coatOf(int id) {
        return entity(id) instanceof AbstractClientPlayer p ? BladeCoatClient.progress(p) : 0.0;
    }

    static Body body(int id) {
        return BODIES.get(id);
    }

    static double time(float partial) {
        return clock % 24000L + partial;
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
        double coat = coatOf(m.user());
        switch (m.kind()) {
            case SupaMoves.PARTS -> parts(m.user(), (int) m.bx(), m.size(), m.ticks());
            case SupaMoves.CLIP -> clip(m.user(), m.id());
            case SupaMoves.SLASH -> {
                if (SLASHES.size() < MOST_SLASHES) {
                    SLASHES.put(m.id(), new Slash(at, a, m.ticks(), clock, m.bx() > 0.5, m.size(), m.by(), coat));
                }
            }
            case SupaMoves.SLASH_END -> {
                Slash s = SLASHES.remove(m.id());
                if (m.bx() < 1.5F) { // (stopped to saw where it is: it has not ended)
                    add(new Spot(m.kind(), at, a, m.bx(), m.by(), m.size(), clock, m.id(), coat, -1, s != null && s.cross, SupaArt.SPARK_LIFE));
                }
            }
            case SupaMoves.SAW -> add(new Spot(m.kind(), at, a, m.ticks(), 0, m.size(), clock, m.id(), coat, -1, true, m.ticks()));
            case SupaMoves.THRUST -> add(new Spot(m.kind(), at, a, 0, 0, m.size(), clock, m.id(), coat, -1, false, SupaArt.SPARK_LIFE));
            case SupaMoves.HIT -> add(new Spot(m.kind(), at, a, m.bx(), m.by(), m.size(), clock, m.id(), coat, -1, false, SupaArt.SPARK_LIFE));
            case SupaMoves.GLANCE -> add(new Spot(m.kind(), at, a, 0, 0, 0, clock, m.id(), 0.0, -1, false, SupaArt.SPARK_LIFE));
            case SupaMoves.BURST -> {
                add(new Spot(m.kind(), at, a, m.bx(), 0, m.size(), clock, m.id(), coat, -1, false, SupaArt.BURST_LIFE));
                if (m.by() > 0.5F) {
                    broken(at, 0.42 * m.size(), m.id());
                }
            }
            case SupaMoves.BRAND -> add(new Spot(m.kind(), at, a, m.ticks(), 0, m.size(), clock, m.id(), coat, m.id(), true, m.ticks() + SupaArt.SPARK_LIFE));
            case SupaMoves.BLOOM -> {
                SPOTS.removeIf(s -> s.kind == SupaMoves.BLOOM && s.on == m.id()); // passed again: the flower waits once more
                add(new Spot(m.kind(), at, a, m.ticks(), 0, m.size(), clock, m.id(), coat, m.id(), false, m.ticks() + SupaArt.BLOOM_LIFE - SupaArt.BREATH));
            }
            case SupaMoves.DASH -> {
                if (m.ticks() <= 0) {
                    // driven home: it ends here
                    WAKES.replaceAll(w -> w.user == m.user() ? new Wake(w.user, w.from, w.to, w.born, w.wind, (int) Math.min(w.ticks, clock - w.born), w.drill, w.coat) : w);
                    if (self(m.user()) && move != null) {
                        move.at = move.ticks;
                    }
                    return;
                }
                WAKES.removeIf(w -> w.user == m.user());
                WAKES.add(new Wake(m.user(), a, at, clock, (int) m.bx(), m.ticks(), m.by() < 0.5, coat));
                if (self(m.user())) {
                    move = new Move(a, at, (int) m.bx(), m.ticks(), m.size() > 0.5F);
                }
            }
            default -> {
            }
        }
    }

    /** The ground under {@code at} broken, if there is any close below. */
    private static void broken(Vec3 at, double radius, int seed) {
        double h = com.hexhaki.piece.client.mera.MeraFx.floor(at.m_82520_(0.0, -1.0, 0.0));
        if (Double.isNaN(h)) {
            return;
        }
        Vec3 on = at.m_82520_(0.0, h - 1.0, 0.0);
        if (GROUND.size() >= MOST_GROUND) {
            GROUND.remove(0);
        }
        GROUND.add(new Broken(on, radius, com.hexhaki.piece.client.gura.GuraFx.lie(on, com.hexhaki.piece.gura.QuakeArt::blowSlab,
            com.hexhaki.piece.gura.QuakeArt.BLOW_SLABS, radius, seed), clock, seed));
    }

    static void parts(int user, int mask, double stored, int ticks) {
        Body body = BODIES.computeIfAbsent(user, k -> new Body());
        if ((mask & 7) != 0) {
            // one move's blades take the place of the last one's
            for (int k = 0; k < 3; k++) {
                body.until[k] = (mask & 1 << k) != 0 ? clock + ticks : Math.min(body.until[k], clock);
            }
        }
        if ((mask & SKATES) != 0) {
            boolean fresh = clock >= body.until[3];
            body.until[3] = clock + ticks;
            if (fresh && ticks > 0) {
                LoopSound.play(SupaSounds.SKATE, entity(user), 0.9F, 1.0F, true, true, 1.0, () -> BODIES.get(user) == body && clock < body.until[3]);
            }
        }
        if ((mask & STEEL) != 0) {
            body.until[4] = clock + ticks;
            body.stored = (float) stored;
        }
    }

    static void clip(int user, int which) {
        Body body = BODIES.computeIfAbsent(user, k -> new Body());
        body.clip = which >= 0 && which < SupaArt.CLIPS.size() ? SupaArt.CLIPS.get(which) : "";
        long begun = body.begun = clock;
        if (body.clip.equals("supa_break")) {
            LoopSound.play(SupaSounds.SPIN, entity(user), 1.0F, 1.0F, true, true, 1.0,
                () -> BODIES.get(user) == body && body.begun == begun && clock - begun < SupaMoves.BREAK_TICKS);
        } else if (body.clip.equals("supa_drill")) {
            LoopSound.play(SupaSounds.DRILL, entity(user), 1.0F, 1.0F, true, true, 1.0,
                () -> BODIES.get(user) == body && body.begun == begun && clock < body.until[2] - 8);
        }
    }

    static boolean self(int id) {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self != null && self.m_19879_() == id;
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!kitAdded) {
            kitAdded = true;
            ClientKits.KITS.put(Fruit.SUPA, new SupaClient()); // the original has no client kit for it
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null || minecraft.m_91104_()) {
            return;
        }
        clock++;
        for (Body body : BODIES.values()) {
            for (int k = 0; k < KINDS; k++) {
                body.was[k] = body.now[k];
                body.now[k] = clock < body.until[k] ? Math.min(1.0F, body.now[k] + OUT[k]) : Math.max(0.0F, body.now[k] - IN[k]);
            }
            body.grownWas = body.grown;
            float charge = (float) body.charge(0.0F);
            body.grown = charge > 0.0F ? charge : Math.max(0.0F, body.grown - 0.14F);
        }
        BODIES.entrySet().removeIf(e -> entity(e.getKey()) == null || !e.getValue().any() && clock - e.getValue().begun > 60);
        LocalPlayer self = minecraft.f_91074_;
        if (self != null && move != null) {
            dash(self);
        } else if (self != null) {
            skate(self);
        }
        for (Map.Entry<Integer, Body> e : BODIES.entrySet()) {
            spray(e.getKey(), e.getValue());
        }
        GROUND.removeIf(g -> clock - g.born > com.hexhaki.piece.gura.QuakeArt.BLOW_LIFE);
        SPOTS.removeIf(s -> clock - s.born > s.life + 1);
        SLASHES.entrySet().removeIf(e -> clock - e.getValue().born > e.getValue().ticks + 2);
        WAKES.removeIf(w -> clock - w.born > w.ticks + 8);
    }

    /** Sparks off the skates' edges while they bite the ground at speed, one foot and then the other. */
    private static void spray(int id, Body body) {
        if (body.now[3] < 0.9F || clock % 2 != 0 || !(entity(id) instanceof LivingEntity user) || !user.m_20096_()) {
            return;
        }
        double vx = user.m_20185_() - user.f_19790_;
        double vz = user.m_20189_() - user.f_19792_;
        double speed = Math.hypot(vx, vz);
        if (speed < 0.2) {
            return;
        }
        double side = clock % 4 == 0 ? 0.16 : -0.16;
        Vec3 at = user.m_20182_().m_82520_(-vz / speed * side - vx / speed * 0.3, 0.0, vx / speed * side - vz / speed * 0.3);
        add(new Spot(SPRAY, at, new Vec3(vx / speed, 0, vz / speed), 0, 0, Math.min(0.6, speed * 0.7), clock, (int) (clock * 31 + id), 0.0, -1, false, SupaArt.SPRAY_LIFE));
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
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || SPOTS.isEmpty() && SLASHES.isEmpty() && WAKES.isEmpty()
            && BODIES.isEmpty() && GROUND.isEmpty()) {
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
            draw(minecraft, cam, partial);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "SupaFx.stage");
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

    static void draw(Minecraft minecraft, Vec3 cam, float partial) {
        double cx = cam.f_82479_;
        double cy = cam.f_82480_;
        double cz = cam.f_82481_;
        double now = clock + partial;
        for (Map.Entry<Integer, Body> e : BODIES.entrySet()) {
            trails(minecraft, e.getKey(), e.getValue(), cam, partial);
            whirl(minecraft, e.getKey(), e.getValue(), cam, partial);
        }
        for (Broken g : GROUND) {
            if (!far(g.at, cam)) {
                com.hexhaki.piece.gura.QuakeArt.blow(SINK, g.at.f_82479_ - cx, g.at.f_82480_ - cy, g.at.f_82481_ - cz, g.radius, 0.7, now - g.born, g.seed,
                    g.lie.heights(), g.lie.colours());
            }
        }
        for (Wake w : WAKES) {
            wake(minecraft, w, cam, partial);
        }
        for (Slash s : SLASHES.values()) {
            double age = now - s.born;
            Vec3 p = s.from.m_82549_(s.step.m_82490_(age));
            if (!far(p, cam)) {
                flying(p, s.step, s.cross, s.cross ? 0.08 * age : s.tilt, s.scale, age, 1.0, s.coat, cam);
            }
        }
        for (Spot s : SPOTS) {
            Vec3 at = s.at;
            if (s.on >= 0 && entity(s.on) instanceof LivingEntity on) {
                at = on.m_20318_(partial).m_82520_(0.0, on.m_20206_() * 0.5, 0.0);
            }
            if (far(at, cam)) {
                continue;
            }
            double age = now - s.born;
            double x = at.f_82479_ - cx;
            double y = at.f_82480_ - cy;
            double z = at.f_82481_ - cz;
            switch (s.kind) {
                case SupaMoves.HIT -> {
                    if (s.by > 0.0) {
                        SupaArt.gash(SINK, x, y, z, s.bx, s.by * 1.15, 0.055 + 0.05 * s.by, age, SupaArt.GASH_LIFE, s.coat);
                    }
                    SupaArt.sparks(SINK, x, y, z, s.a.f_82479_, s.a.f_82480_ + 0.2, s.a.f_82481_, s.size, age, s.seed);
                }
                case SupaMoves.GLANCE -> SupaArt.glance(SINK, x, y, z, s.a.f_82479_, s.a.f_82481_, age, s.seed);
                case SupaMoves.SLASH_END -> {
                    boolean wall = s.bx > 0.5;
                    double drift = wall ? 0.0 : age * 0.7;
                    flying(at.m_82549_(s.a.m_82490_(drift)), s.a, s.cross, s.by, s.size, age + 6.0, 1.0 - age / (wall ? SupaArt.FADE * 0.5 : SupaArt.FADE), s.coat, cam);
                    if (wall) {
                        SupaArt.sparks(SINK, x, y, z, -s.a.f_82479_, 0.4, -s.a.f_82481_, Math.min(1.0, 0.6 * s.size), age, s.seed);
                        SupaArt.gash(SINK, x, y, z, s.by, 1.1 * s.size, 0.09 * s.size, age, SupaArt.GASH_LIFE, s.coat);
                    }
                }
                case SupaMoves.SAW -> SupaArt.saw(SINK, x, y, z, s.a.f_82479_, s.a.f_82480_, s.a.f_82481_, s.size, Math.PI / 4 + age * 0.95,
                    Math.min(1.0, 0.6 + age * 0.15), s.coat, s.seed);
                case SupaMoves.THRUST -> SupaArt.thrust(SINK, x, y, z, s.a.f_82479_, s.a.f_82480_, s.a.f_82481_, s.size, age, s.coat, s.seed);
                case SPRAY -> SupaArt.spray(SINK, x, y, z, s.a.f_82479_, s.a.f_82481_, s.size, age, s.seed);
                case SupaMoves.BRAND -> SupaArt.brand(SINK, x, y, z, s.size, s.bx, age, s.coat, s.seed);
                case SupaMoves.BLOOM -> SupaArt.bloom(SINK, x, y, z, s.size, s.bx, age, s.coat, s.seed);
                case SupaMoves.BURST -> SupaArt.burst(SINK, x, y, z, s.size, (int) s.bx, age, s.coat, s.seed);
                default -> {
                }
            }
        }
    }

    private static void flying(Vec3 p, Vec3 step, boolean cross, double tilt, double scale, double age, double show, double coat, Vec3 cam) {
        double l = Math.max(1.0E-6, step.m_82553_());
        double x = p.f_82479_ - cam.f_82479_;
        double y = p.f_82480_ - cam.f_82480_;
        double z = p.f_82481_ - cam.f_82481_;
        if (cross) {
            SupaArt.crossed(SINK, x, y, z, step.f_82479_ / l, step.f_82480_ / l, step.f_82481_ / l, tilt, scale, age, show, coat);
        } else {
            SupaArt.crescent(SINK, x, y, z, step.f_82479_ / l, step.f_82480_ / l, step.f_82481_ / l, tilt, scale, age, show, coat);
        }
    }

    private static double wrap(double degrees) {
        double d = degrees % 360.0;
        return d >= 180.0 ? d - 360.0 : d < -180.0 ? d + 360.0 : d;
    }

    /** What {@code id}'s edges have just swept in the clip they are in. */
    private static void trails(Minecraft minecraft, int id, Body body, Vec3 cam, float partial) {
        SupaArt.Cut cut = SupaArt.cut(body.clip);
        if (cut == null || !(entity(id) instanceof LivingEntity user)) {
            return;
        }
        double age = clock - body.begun + partial - ClipPace.lag(user, partial);
        Vec3 feet = user.m_20318_(partial);
        if (age < cut.from() || age > cut.to() + 4.0 || feet.m_82557_(cam) > TRAILS * TRAILS) {
            return;
        }
        double yaw = user.f_20884_ + wrap(user.f_20883_ - user.f_20884_) * partial;
        StyleShow.Place place = new StyleShow.Place(feet.f_82479_ - cam.f_82479_, feet.f_82480_ - cam.f_82480_, feet.f_82481_ - cam.f_82481_,
            Math.toRadians(yaw));
        if (self(id) && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            return; // one's own arms are elsewhere in one's own eyes (style/OwnArms): the body's arcs would belong to nobody
        }
        String clip = body.clip;
        for (int side = 0; side < 2; side++) {
            if ((cut.sides() & 1 << side) != 0) {
                SupaArt.trail(SINK, t -> StylePoser.sample(clip, (float) t), cut, age, side == 0, place, coatOf(id), 1.0);
            }
        }
    }

    /** Spar Break round {@code id} while its clip whirls the body. */
    private static void whirl(Minecraft minecraft, int id, Body body, Vec3 cam, float partial) {
        if (!body.clip.equals("supa_break") || !(entity(id) instanceof LivingEntity user)) {
            return;
        }
        double age = clock - body.begun + partial - ClipPace.lag(user, partial);
        double power = SupaArt.whirling(age);
        Vec3 feet = user.m_20318_(partial);
        if (power <= 0.0 || feet.m_82557_(cam) > TRAILS * TRAILS) {
            return;
        }
        boolean own = self(id) && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON;
        SupaArt.whirl(SINK, feet.f_82479_ - cam.f_82479_, feet.f_82480_ + 1.15 - cam.f_82480_, feet.f_82481_ - cam.f_82481_, SupaMoves.BREAK_REACH, age * SupaArt.WHIRLS, power,
            age, coatOf(id), id, own ? 0.5 : 1.0);
    }

    private static void wake(Minecraft minecraft, Wake w, Vec3 cam, float partial) {
        Entity user = entity(w.user);
        double age = clock - w.born + partial;
        if (user == null || age < w.wind || far(w.from, cam)) {
            return;
        }
        boolean own = self(w.user) && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON;
        Vec3 way = w.to.m_82546_(w.from);
        way = way.m_82490_(1.0 / Math.max(1.0E-6, way.m_82553_()));
        Vec3 body = user.m_20318_(partial).m_82520_(0.0, 1.05, 0.0).m_82546_(cam);
        if (w.drill) {
            // its shoulder just ahead of the fists; one's own a little further and lower, under the crosshair
            double show = SupaArt.smooth(w.wind, w.wind + 2.5, age) * (1.0 - SupaArt.smooth(w.ticks, w.ticks + 4.0, age)) * (own ? 0.8 : 1.0);
            double ahead = SupaArt.POINT + (own ? 0.9 : 0.0);
            SupaArt.bore(SINK, body.f_82479_ + way.f_82479_ * ahead, body.f_82480_ + way.f_82480_ * ahead - (own ? 0.15 : 0.0), body.f_82481_ + way.f_82481_ * ahead,
                way.f_82479_, way.f_82480_, way.f_82481_, age, show, w.coat, w.user);
        } else {
            double show = SupaArt.smooth(w.wind, w.wind + 1.5, age) * (1.0 - SupaArt.smooth(w.ticks + 1.0, w.ticks + 7.0, age));
            Vec3 from = w.from.m_82520_(0.0, 1.05, 0.0).m_82546_(cam);
            SupaArt.pass(SINK, from.f_82479_, from.f_82480_, from.f_82481_, body.f_82479_, body.f_82480_, body.f_82481_, show, w.coat, w.user);
        }
    }

    // ------------------------------------------------------------------------------------------------------ one's own body

    /** One's own dash: from where to where, how long it gathers and takes, whether it is held to its line, how far in it is. */
    static final class Move {
        final Vec3 from;
        final Vec3 to;
        final int wind;
        final int ticks;
        final boolean held;
        int at;
        Vec3 last = Vec3.f_82478_;

        Move(Vec3 from, Vec3 to, int wind, int ticks, boolean held) {
            this.from = from;
            this.to = to;
            this.wind = wind;
            this.ticks = Math.max(1, ticks);
            this.held = held;
        }
    }

    static Move move;
    /** How long the body slides on after a dash (ticks). */
    static final int SETTLE = 4;

    static void dash(LocalPlayer self) {
        Move m = move;
        if (!self.m_6084_() || self.m_20159_()) {
            move = null;
            return;
        }
        m.at++;
        Vec3 step;
        if (m.at <= m.ticks) {
            Vec3 there = m.from.m_82549_(m.to.m_82546_(m.from).m_82490_(SupaPace.at(m.at, m.wind, m.ticks)));
            step = there.m_82546_(self.m_20182_());
            if (!m.held) {
                step = new Vec3(step.f_82479_, 0.0, step.f_82481_); // over the ground: up and down are the body's own
            }
            double l = step.m_82553_();
            if (l > 3.0) {
                step = step.m_82490_(3.0 / l);
            }
            m.last = step;
            if (!m.held) {
                step = step.m_82520_(0.0, Math.min(0.0, self.m_20184_().f_82480_), 0.0);
            }
        } else {
            m.last = m.last.m_82490_(0.45);
            step = new Vec3(m.last.f_82479_, Math.min(0.0, self.m_20184_().f_82480_), m.last.f_82481_);
            if (m.at > m.ticks + SETTLE) {
                move = null;
            }
        }
        self.m_20334_(step.f_82479_, step.f_82480_, step.f_82481_);
        self.f_19789_ = 0.0F;
    }

    /** The way the skater asks for (level, no longer than 1), and the speed the blades carry now. */
    private static double wishX;
    private static double wishZ;
    private static double skateX;
    private static double skateZ;
    private static boolean skating;

    static boolean skates(LocalPlayer self) {
        Body body = BODIES.get(self.m_19879_());
        return body != null && clock < body.until[3] && self.m_6084_() && !self.m_20159_() && !self.m_20069_();
    }

    static void skate(LocalPlayer self) {
        if (!skates(self)) {
            skating = false;
            return;
        }
        Vec3 v = self.m_20184_();
        if (!skating) {
            skating = true;
            skateX = v.f_82479_ * 1.6;
            skateZ = v.f_82481_ * 1.6;
        }
        if (self.f_19862_) {
            // against a wall: only what the wall let through is kept
            skateX = v.f_82479_;
            skateZ = v.f_82481_;
        }
        double given = Math.hypot(skateX, skateZ);
        double now = Math.hypot(v.f_82479_, v.f_82481_);
        if (now > given + 0.1 || now > 0.2 && v.f_82479_ * skateX + v.f_82481_ * skateZ < 0.0) {
            // thrown by a blow: the skater goes with it, and skates on from there
            skateX = v.f_82479_;
            skateZ = v.f_82481_;
        }
        double[] next = new double[2];
        SupaPace.skate(skateX, skateZ, wishX, wishZ, self.m_20096_(), next);
        skateX = next[0];
        skateZ = next[1];
        self.m_20334_(skateX, v.f_82480_, skateZ);
        self.f_19789_ = 0.0F;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void steer(MovementInputUpdateEvent event) {
        if (event.getEntity() != Minecraft.m_91087_().f_91074_ || !(event.getEntity() instanceof LocalPlayer self)) {
            return;
        }
        net.minecraft.client.player.Input input = event.getInput();
        if (move != null) {
            input.f_108566_ = 0.0F;
            input.f_108567_ = 0.0F;
            input.f_108572_ = false;
            input.f_108573_ = false;
            return;
        }
        if (!skates(self)) {
            return;
        }
        // the skates answer to the way asked for, not the legs: the game's own walking is taken out of it
        double yaw = Math.toRadians(self.m_146908_());
        double side = input.f_108566_;
        double ahead = input.f_108567_;
        double l = Math.max(1.0, Math.sqrt(side * side + ahead * ahead));
        wishX = (Math.cos(yaw) * side - Math.sin(yaw) * ahead) / l;
        wishZ = (Math.sin(yaw) * side + Math.cos(yaw) * ahead) / l;
        input.f_108566_ = 0.0F;
        input.f_108567_ = 0.0F;
    }

    /** Whatever arm is drawn in the first person carries its steel, whether another coat took its place or not. */
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void steelArm(net.minecraftforge.client.event.RenderArmEvent event) {
        if (event.getPlayer() == null || BODIES.isEmpty()) {
            return;
        }
        try {
            SupaClient.own(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), event.getPlayer(),
                event.getArm() == net.minecraft.world.entity.HumanoidArm.RIGHT, Minecraft.m_91087_().m_91296_());
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "SupaFx.steelArm");
        }
    }

    static void clear() {
        SPOTS.clear();
        SLASHES.clear();
        WAKES.clear();
        GROUND.clear();
        BODIES.clear();
        move = null;
        skating = false;
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }
}
