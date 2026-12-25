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
package com.hexhaki.piece.client.pika;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.pika.LightArt;
import com.hexhaki.piece.pika.Daylight;
import com.hexhaki.piece.pika.SolarArt;
import com.hexhaki.piece.client.radiance.PrismPass;
import com.hexhaki.piece.server.PikaMoves;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * 2.7.8: the Pika Pika no Mi's moves as every client sees them (server/PikaMoves sends S2CUoFx kinds from 32; client/dragon/UoFx hands
 * them here): Kizaru's light in 3D (pika/LightArt), drawn once a frame after the particles through the game's own debugQuads type
 * (alpha blended, no culling; never additive, which some devices draw opaque), eye-centred, with Photon motes of light round it. Where a
 * bead or a clone is, a cut's crescent, the light-kicked one's trail: all worked out here from what the server sent.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class PikaFx {
    static final Random RANDOM = new Random();
    private static long clock;
    private static boolean kitAdded;

    /** 2.9.0: and whose (the laser's and the beam's leave from that player's fingertip as it is every frame). */
    record Line(Vec3 from, Vec3 to, double width, long born, int kind, int user) {
    }

    record Spot(Vec3 at, Vec3 dir, double size, int step, long born, int kind) {
    }

    record Bead(Vec3 from, Vec3 to, int flight, double size, long born, int seed) {
    }

    record Cut(Vec3 at, Vec3 axis, double start, double sweep, double radius, long born) {
    }

    record Wave(Vec3 start, Vec3 step, int life, double width, long born) {
    }

    record Clone(Vec3 origin, Vec3 spot, int target, int index, long born, int user) {
    }

    /** The one light-kicked across the field: who, its trail (newest first), when. */
    static final class Kicked {
        final int id;
        final long born;
        final Trail trail = new Trail(24);

        Kicked(int id, long born) {
            this.id = id;
            this.born = born;
        }
    }

    /**
     * The way a body goes as light, or is thrown by it: where it was each tick (newest first) and how far it has come. When it ends the
     * way stays where it was flown and goes out there ({@link #GONE} ticks).
     */
    static final class Trail {
        static final double GONE = 9.0;
        final double[] points;
        int count;
        /** Blocks flown up to the newest point. */
        double far;
        long last;

        Trail(int most) {
            this.points = new double[most * 3];
        }

        void add(Vec3 p) {
            if (this.count > 0) {
                double step = Math.sqrt(sq(p.f_82479_ - this.points[0]) + sq(p.f_82480_ - this.points[1]) + sq(p.f_82481_ - this.points[2]));
                if (step > 32.0) {
                    this.count = 0; // carried elsewhere: another way begins
                } else {
                    this.far += step;
                }
            }
            push(this.points, this.count, p);
            this.count = Math.min(this.points.length / 3, this.count + 1);
            this.last = clock;
        }

        /** The way as the eye at {@code cam} sees it, its newest point at {@code head} (null: where it ended). */
        double[] seen(Vec3 head, Vec3 cam) {
            double[] out = new double[this.count * 3];
            for (int i = 0; i < this.count; i++) {
                out[i * 3] = this.points[i * 3] - cam.f_82479_;
                out[i * 3 + 1] = this.points[i * 3 + 1] - cam.f_82480_;
                out[i * 3 + 2] = this.points[i * 3 + 2] - cam.f_82481_;
            }
            if (head != null) {
                out[0] = head.f_82479_ - cam.f_82479_;
                out[1] = head.f_82480_ - cam.f_82480_;
                out[2] = head.f_82481_ - cam.f_82481_;
            }
            return out;
        }

        /** Blocks flown up to the newest point of {@code seen}: the body is still on its way to where it is at the tick's end. */
        double travelled(double[] seen) {
            double to = Math.sqrt(sq(this.points[0] - this.points[3]) + sq(this.points[1] - this.points[4]) + sq(this.points[2] - this.points[5]));
            double now = Math.sqrt(sq(seen[0] - seen[3]) + sq(seen[1] - seen[4]) + sq(seen[2] - seen[5]));
            return this.far - to + now;
        }

        private static double sq(double v) {
            return v * v;
        }
    }

    private static final List<Line> LINES = new ArrayList<>();
    private static final List<Spot> SPOTS = new ArrayList<>();
    private static final List<Bead> BEADS = new ArrayList<>();
    private static final List<Cut> CUTS = new ArrayList<>();
    private static final List<Wave> WAVES = new ArrayList<>();
    private static final List<Clone> CLONES = new ArrayList<>();
    private static final List<Kicked> KICKED = new ArrayList<>();
    /** Per player: since when (charging, the kick's charge, the volley, Yata forming, streaming), the sword's end. */
    static final Map<Integer, Long> CHARGES = new HashMap<>();
    static final Map<Integer, Long> KICK_CHARGES = new HashMap<>();
    static final Map<Integer, Long> VOLLEYS = new HashMap<>();
    static final Map<Integer, Long> FORMS = new HashMap<>();
    /** 2.9.6: per player gone as light (Z held, or a dash): {since, until} (clock ticks). */
    static final Map<Integer, long[]> LIGHTS = new HashMap<>();
    /** 2.9.7: per player flying at them with Ama no Murakumo (a dash seen, not as light): until (clock ticks). */
    static final Map<Integer, Long> LUNGES = new HashMap<>();
    static final Map<Integer, Long> SWORDS = new HashMap<>();
    private static final Map<Integer, Trail> TRAILS = new HashMap<>();
    static final double FAR = 160.0;

    private PikaFx() {
    }

    public static void accept(S2CUoFx m) {
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 a = new Vec3(m.ax(), m.ay(), m.az());
        SolarPhoton.event(m, at, a, clock);
        switch (m.kind()) {
            case PikaMoves.LASER -> LINES.add(new Line(at, a, m.size(), clock, PikaMoves.LASER, m.user()));
            case PikaMoves.BEAM -> {
                LINES.add(new Line(at, a, m.size(), clock, PikaMoves.BEAM, m.id() == 1 ? -1 : m.user()));
                motes(a, 18, 0.5);
            }
            case PikaMoves.CHARGE_ON -> {
                CHARGES.put(m.user(), clock);
                held(m.user(), CHARGES, 1.0F, 1.4);
            }
            case PikaMoves.CHARGE_OFF -> CHARGES.remove(m.user());
            case PikaMoves.BURST -> {
                SPOTS.add(new Spot(at, a, m.size(), 0, clock, PikaMoves.BURST));
                motes(at, 14, 0.4);
            }
            case PikaMoves.KICK -> {
                SPOTS.add(new Spot(at, a, m.size(), m.ticks(), clock, PikaMoves.KICK));
                if (m.size() > 0) {
                    motes(at, 6, 0.25);
                }
            }
            case PikaMoves.YATA_FORM -> FORMS.put(m.user(), clock);
            case PikaMoves.YATA_PATH -> {
                LINES.add(new Line(at, a, 1.0, clock, PikaMoves.YATA_PATH, -1));
                FORMS.remove(m.user());
                motes(a.m_82520_(0, 1.0, 0), 10, 0.3);
            }
            case PikaMoves.VOLLEY_ON -> VOLLEYS.put(m.user(), clock);
            case PikaMoves.VOLLEY_OFF -> VOLLEYS.remove(m.user());
            case PikaMoves.BEAD -> BEADS.add(new Bead(at, a, Math.max(1, m.ticks()), m.size(), clock, m.id()));
            case PikaMoves.SWORD_ON -> {
                SWORDS.put(m.user(), clock + m.ticks());
                // 2.9.0: Ama no Murakumo hums while it is out (a web recording, round and round)
                int id = m.user();
                com.hexhaki.piece.client.LoopSound.play(com.hexhaki.piece.pika.PikaSounds.HUM, entity(id), 0.35F, 1.0F, true, true, 1.0,
                    () -> sword(id));
            }
            case PikaMoves.SWORD_OFF -> SWORDS.remove(m.user());
            case PikaMoves.SLASH -> CUTS.add(new Cut(at, a.m_82541_(), m.bx(), m.by(), m.bz(), clock));
            case PikaMoves.WAVE -> WAVES.add(new Wave(at, a, m.ticks(), m.size(), clock));
            case PikaMoves.KICK_CHARGE_ON -> {
                KICK_CHARGES.put(m.user(), clock);
                held(m.user(), KICK_CHARGES, 0.8F, 0.5);
            }
            case PikaMoves.KICK_CHARGE_OFF -> KICK_CHARGES.remove(m.user());
            case PikaMoves.LIGHT_KICK -> {
                // 2.9.6: sent as the kick lands (he came as light, a dash): the kicked one's trail and the blow's flash
                if (m.id() >= 0) {
                    KICKED.add(new Kicked(m.id(), clock));
                    // The KICK packet already supplies the contact point. LIGHT_KICK tracks only the launch.
                }
            }
            case PikaMoves.CLONE -> CLONES.add(new Clone(at, a, m.id(), m.ticks(), clock, m.user()));
            case PikaMoves.DODGE -> SPOTS.add(new Spot(at, Vec3.f_82478_, 1.2, 0, clock, PikaMoves.DODGE));
            case PikaMoves.DIVE -> {
                LINES.add(new Line(a, at, 1.2, clock, PikaMoves.YATA_PATH, -1));
                SPOTS.add(new Spot(at, Vec3.f_82478_, m.size(), 0, clock + 1, PikaMoves.BURST));
            }
            case PikaMoves.LIGHT_ON -> {
                // 2.9.6: the body gone as light (Z held): its flash, its sound for as long as it lasts, and one's own body moved as light
                LIGHTS.put(m.user(), new long[] {clock, clock + m.ticks() + 10});
                SPOTS.add(new Spot(at, a, 1.6, 0, clock, PikaMoves.LIGHT_ON));
                motes(at, 10, 0.35);
                int id = m.user();
                com.hexhaki.piece.client.LoopSound.play(com.hexhaki.piece.pika.PikaSounds.LIGHT_TRAVEL, entity(id), 0.8F, 1.0F, true, true, 0.9,
                    () -> LIGHTS.containsKey(id));
                if (self(id)) {
                    glide = Glide.free(a, m.size());
                }
            }
            case PikaMoves.LIGHT_OFF -> {
                LIGHTS.remove(m.user());
                SPOTS.add(new Spot(at, a, 1.4, 0, clock, PikaMoves.LIGHT_OFF));
                motes(at, 8, 0.3);
                if (self(m.user()) && m.id() >= 0) {
                    // 2.9.9: the light met someone: a body again, kicking them. 3.0.0: the player stops directly in front of the one
                    // met, facing it, never facing away: carried in by ticks to the spot in front of them the
                    // server worked out (x, y, z: its middle), following them, turned to them from there, and hung there while it lands
                    glide = Glide.dash(at.m_82520_(0, -0.9, 0), m.id(), Math.max(1, (int) m.by()), (int) m.bx());
                } else if (self(m.user()) && glide != null && glide.mode == Glide.FREE) {
                    // a body again where the light is, still going with some of its speed (off the sea: up into the sky)
                    Minecraft.m_91087_().f_91074_.m_20334_(glide.dx * PikaMoves.LIGHT_CARRY, glide.dy * PikaMoves.LIGHT_CARRY,
                        glide.dz * PikaMoves.LIGHT_CARRY);
                    glide = null;
                }
            }
            case PikaMoves.REFLECT -> {
                SPOTS.add(new Spot(at, a, m.size(), 0, clock, PikaMoves.REFLECT));
                motes(at, 6, 0.3);
            }
            case PikaMoves.DASH -> {
                // 2.9.6: across as light over a few ticks; one's own body carried there by the game's own movement. 2.9.7: or seen
                // (by 1: Ama no Murakumo's lunge, the body flying at them with the sword out ahead, a trail of light behind)
                if (m.by() > 0) {
                    LUNGES.put(m.user(), clock + m.ticks() + 1);
                } else {
                    LIGHTS.put(m.user(), new long[] {clock, clock + m.ticks() + 1});
                    Vec3 from = a.m_82520_(0, 0.9, 0);
                    SPOTS.add(new Spot(from, at.m_82546_(a), 1.2, 0, clock, PikaMoves.LIGHT_ON));
                }
                if (self(m.user())) {
                    glide = Glide.dash(at, m.id(), m.ticks(), (int) m.bx());
                }
            }
            default -> {
            }
        }
    }

    static Entity entity(int id) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        return level == null ? null : level.m_6815_(id);
    }

    /** 2.9.0: when the light held at the fingertip or in the leg goes from gathering to humming (ticks). */
    static final int HOLD_AT = 30;

    /**
     * 2.9.0: new sounds: light gathering ({@code in}: CHARGES or KICK_CHARGES) is heard as it gathers (a web
     * recording's rise), then held, humming, until it is let go (tick, HOLD_AT), fading out then, never cut off.
     */
    static void held(int id, Map<Integer, Long> in, float pitch, double up) {
        Long since = in.get(id);
        com.hexhaki.piece.client.LoopSound.play(com.hexhaki.piece.pika.PikaSounds.GATHER, entity(id), 0.9F, pitch, false, false, up,
            () -> since.equals(in.get(id)));
    }

    static void hum(Map<Integer, Long> in, float pitch, double up) {
        for (Map.Entry<Integer, Long> e : in.entrySet()) {
            if (clock - e.getValue() == HOLD_AT) {
                int id = e.getKey();
                Long since = e.getValue();
                com.hexhaki.piece.client.LoopSound.play(com.hexhaki.piece.pika.PikaSounds.CHARGE_HOLD, entity(id), 0.7F, pitch, true, true,
                    up, () -> since.equals(in.get(id)));
            }
        }
    }

    /** Whether {@code id}'s sword of light is out (PikaClient draws it in the hand). */
    public static boolean sword(int id) {
        Long until = SWORDS.get(id);
        return until != null && until > clock;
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
            ClientKits.KITS.put(Fruit.PIKA, new PikaClient()); // the rebuilt kit in place of the original's LightClient
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null || minecraft.m_91104_()) {
            return;
        }
        LINES.removeIf(l -> clock - l.born > (l.kind == PikaMoves.BEAM ? LightArt.BEAM_LIFE : LightArt.PATH_LIFE) + 1);
        SPOTS.removeIf(s -> clock - s.born > (s.kind == PikaMoves.BURST || s.kind == PikaMoves.BEAD ? Daylight.life(s.size) : s.kind == PikaMoves.REFLECT
            || s.kind == PikaMoves.LIGHT_ON || s.kind == PikaMoves.LIGHT_OFF ? LightArt.REFLECT_LIFE : (s.kind == PikaMoves.KICK && s.step == 8 ? 15 : 9)) + 1);
        LIGHTS.entrySet().removeIf(e -> e.getValue()[1] < clock);
        LUNGES.entrySet().removeIf(e -> e.getValue() < clock);
        CUTS.removeIf(c -> clock - c.born > LightArt.SLASH_LIFE + 1);
        WAVES.removeIf(w -> clock - w.born > w.life + 2);
        CLONES.removeIf(c -> clock - c.born > CLONE_LIFE + 1);
        FORMS.entrySet().removeIf(e -> clock - e.getValue() > 8);
        SWORDS.entrySet().removeIf(e -> e.getValue() < clock);
        for (Iterator<Bead> it = BEADS.iterator(); it.hasNext(); ) {
            Bead b = it.next();
            if (clock - b.born >= b.flight) {
                it.remove();
                // a slug landing is a small explosion of its own (its light, spears and sparks counted by its size)
                SPOTS.add(new Spot(b.to.m_82520_(0, 0.3, 0), Vec3.f_82478_, b.size * 2.6, 0, clock, PikaMoves.BEAD));
                SolarPhoton.cue("bead", b.to, 0.84, clock);
                if (RANDOM.nextInt(3) == 0) {
                    motes(b.to, 2, 0.3);
                }
            }
        }
        for (Iterator<Kicked> it = KICKED.iterator(); it.hasNext(); ) {
            Kicked k = it.next();
            Entity e = level.m_6815_(k.id);
            if (clock - k.born > 26 || e == null) {
                it.remove();
                continue;
            }
            k.trail.add(e.m_20182_().m_82520_(0, e.m_20206_() * 0.5, 0));
            if (clock % 2 == 0) {
                motes(e.m_20182_().m_82520_(0, e.m_20206_() * 0.5, 0), 2, 0.2);
            }
        }
        net.minecraft.client.player.LocalPlayer self = minecraft.f_91074_;
        wideBefore = wide;
        wide += ((self != null && LIGHTS.containsKey(self.m_19879_()) ? 1.0 : 0.0) - wide) * 0.34;
        // 2.9.9: the only flight is through Z: the light flight (sprinting while flying) is gone
        if (glide != null) {
            glide(self, level);
        }
        // trails: a player going as light (Z, a dash), or lunging
        for (Player player : level.m_6907_()) {
            if (lit(player) || LUNGES.containsKey(player.m_19879_())) {
                Trail trail = TRAILS.get(player.m_19879_());
                if (trail == null || clock - trail.last > 1) {
                    trail = new Trail(18);
                    TRAILS.put(player.m_19879_(), trail);
                }
                trail.add(player.m_20182_().m_82520_(0, 1.0, 0));
            }
        }
        TRAILS.values().removeIf(t -> clock - t.last > Trail.GONE);
        hum(CHARGES, 1.0F, 1.4);
        hum(KICK_CHARGES, 0.8F, 0.5);
        // light gathering in a leg or at a fingertip throws motes
        for (Map.Entry<Integer, Long> e : KICK_CHARGES.entrySet()) {
            if (level.m_6815_(e.getKey()) instanceof Player player) {
                Vec3 foot = foot(player, 1.0F);
                mote(foot.m_82520_(r(0.3), r(0.2), r(0.3)), new Vec3(r(0.03), 0.06 + RANDOM.nextDouble() * 0.05, r(0.03)), 14);
            }
        }
    }

    /** Whether {@code player} is going as light (Z held, or a dash as light). */
    static boolean lit(Player player) {
        return LIGHTS.containsKey(player.m_19879_()); // 2.9.6: Z held, or a dash (2.9.9: the light flight is gone)
    }

    /** 2.9.0: a player going as light is not seen: only the light (its streak and its glow, drawn with the trails). */
    @SubscribeEvent
    public static void asLight(net.minecraftforge.client.event.RenderPlayerEvent.Pre event) {
        if (lit(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    /** Whether {@code id} is the local player. */
    static boolean firstPerson(int id) {
        return self(id) && Minecraft.m_91087_().f_91066_.m_92176_() == net.minecraft.client.CameraType.FIRST_PERSON;
    }

    /** 3.1.8 (client/HandPass): whether {@code id} has the laser's light gathering to draw on the first-person fingertip. */
    public static boolean handWanted(int id) {
        return CHARGES.containsKey(id);
    }

    /** 3.1.8 (client/HandPass): one's own gathering laser light on the first-person fingertip, in the hand's pass. */
    public static void handPass(FireMesh.Sink sink, int id, float partial) {
        Long since = CHARGES.get(id);
        if (since == null) {
            return;
        }
        double age = clock - since + partial;
        double[] v = LightArt.firstPersonFingertip(0.1);
        SolarArt.charge(sink, v[0], v[1], v[2], age, Math.min(1.0, age / 40.0), id);
    }

    static boolean self(int id) {
        net.minecraft.client.player.LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self != null && self.m_19879_() == id;
    }

    /**
     * 2.9.6: the user turns into light itself and travels smoothly in a beam where they look, reflecting off any block or water:
     * one's own body moved as light, by the game's own movement (its velocity set a tick ahead, every movement key ignored),
     * so it glides on screen from frame to frame and meets blocks as the server's movement check does. FREE (Z held): straight on at its
     * speed; where a block cut the last tick's step short along an axis, that axis is turned back (a block's faces are square to the
     * axes, so that is the reflection off it), and water or lava met from above throws it back up. DASH: to a place in so many ticks
     * (following whom it was sent after), then HOLD: hung there, facing them, a few ticks.
     */
    static final class Glide {
        static final int FREE = 0;
        static final int DASH = 1;
        static final int HOLD = 2;
        int mode;
        double dx;
        double dy;
        double dz;
        double speed;
        Vec3 to;
        int target;
        Vec3 targetFrom;
        int left;
        int hold;
        Vec3 last;
        Vec3 step = Vec3.f_82478_;
        boolean flipY;
        /** Whether the way follows the view: until a reflection, and again once the view has been turned to the new way. */
        boolean steered = true;
        /** Ticks it still goes straight on after a reflection, wherever the view is. */
        int straight;

        static Glide free(Vec3 way, double speed) {
            Glide g = new Glide();
            Vec3 unit = way.m_82556_() < 1.0E-6 ? new Vec3(0, 0, 1) : way.m_82541_();
            g.mode = FREE;
            g.dx = unit.f_82479_;
            g.dy = unit.f_82480_;
            g.dz = unit.f_82481_;
            g.speed = speed;
            return g;
        }

        /** 2.9.9: hung where it is for {@code ticks} (Z's kick landing). */
        static Glide hold(int ticks) {
            Glide g = new Glide();
            g.mode = HOLD;
            g.hold = Math.max(1, ticks);
            return g;
        }

        static Glide dash(Vec3 to, int target, int ticks, int hold) {
            Glide g = new Glide();
            g.mode = DASH;
            g.to = to;
            g.target = target;
            Entity e = target >= 0 ? entity(target) : null;
            g.targetFrom = e != null ? e.m_20182_() : null;
            g.left = Math.max(1, ticks);
            g.hold = hold;
            return g;
        }
    }

    static Glide glide;

    /** A tick of one's own body as light (after the game has moved it): its next step. */
    static void glide(net.minecraft.client.player.LocalPlayer self, ClientLevel level) {
        Glide g = glide;
        if (self == null || !self.m_6084_() || self.m_20159_() || g.mode == Glide.FREE && !LIGHTS.containsKey(self.m_19879_())) {
            glide = null; // gone, riding, or its time up (should the server's word that it reformed never come)
            return;
        }
        Vec3 pos = self.m_20182_();
        Vec3 moved = g.last == null ? g.step : pos.m_82546_(g.last);
        Vec3 step;
        if (g.mode == Glide.FREE) {
            double wx = g.dx;
            double wy = g.dy;
            double wz = g.dz;
            if (g.flipY) {
                g.dy = -g.dy;
                g.flipY = false;
            } else {
                net.minecraft.world.entity.LivingEntity body = self; // the flags read as the original reads them (through LivingEntity)
                if (body.f_19862_) {
                    if (Math.abs(g.step.f_82479_) > 0.01 && Math.abs(moved.f_82479_) < Math.abs(g.step.f_82479_) - 0.001) {
                        g.dx = -g.dx;
                    }
                    if (Math.abs(g.step.f_82481_) > 0.01 && Math.abs(moved.f_82481_) < Math.abs(g.step.f_82481_) - 0.001) {
                        g.dz = -g.dz;
                    }
                }
                if (body.f_19863_ && Math.abs(g.step.f_82480_) > 0.01 && Math.abs(moved.f_82480_) < Math.abs(g.step.f_82480_) - 0.001) {
                    g.dy = -g.dy;
                }
            }
            if (wx != g.dx || wy != g.dy || wz != g.dz) {
                g.steered = false;
                g.straight = 8;
            }
            Vec3 look = self.m_20154_();
            double[] turned = --g.straight >= 0 ? null
                : Daylight.steer(g.dx, g.dy, g.dz, look.f_82479_, look.f_82480_, look.f_82481_, g.steered);
            g.steered = turned != null;
            if (g.steered) {
                g.dx = turned[0];
                g.dy = turned[1];
                g.dz = turned[2];
            }
            step = new Vec3(g.dx * g.speed, g.dy * g.speed, g.dz * g.speed);
            if (g.dy < -0.01) {
                // water (or lava) met from above: down onto its face this tick, back up off it the next
                Vec3 feet = pos.m_82520_(0, 0.05, 0);
                if (level.m_6425_(net.minecraft.core.BlockPos.m_274561_(feet.f_82479_, feet.f_82480_, feet.f_82481_)).m_76178_()) {
                    net.minecraft.world.phys.BlockHitResult hit = level.m_45547_(new net.minecraft.world.level.ClipContext(feet, feet.m_82549_(step),
                        net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.ANY, self));
                    if (hit.m_6662_() == net.minecraft.world.phys.HitResult.Type.BLOCK && !level.m_6425_(hit.m_82425_()).m_76178_()) {
                        // 3.0.9: the player no longer sinks while reflecting over water: turned back a little over the surface,
                        // so the feet never stand in the water's block
                        step = step.m_82490_(Math.max(0.0, hit.m_82450_().m_82554_(feet) / g.speed)).m_82520_(0, 0.15, 0);
                        g.flipY = true;
                    }
                }
            }
        } else if (g.mode == Glide.DASH) {
            Vec3 to = g.to;
            Entity e = g.target >= 0 ? level.m_6815_(g.target) : null;
            if (e != null && g.targetFrom != null) {
                to = to.m_82549_(e.m_20182_().m_82546_(g.targetFrom));
            }
            step = to.m_82546_(pos).m_82490_(1.0 / Math.max(1, g.left));
            if (--g.left <= 0) {
                g.mode = Glide.HOLD;
                if (e != null) {
                    face(self, to, e);
                }
            }
        } else {
            step = Vec3.f_82478_;
            if (--g.hold < 0) {
                glide = null;
            }
        }
        self.m_20334_(step.f_82479_, step.f_82480_, step.f_82481_);
        self.f_19789_ = 0.0F;
        g.last = pos;
        g.step = step;
    }

    /** Turned (body, head and view) toward {@code e} from feet at {@code feet}. */
    static void face(net.minecraft.client.player.LocalPlayer self, Vec3 feet, Entity e) {
        Vec3 d = e.m_20182_().m_82520_(0, e.m_20206_() * 0.6, 0).m_82546_(feet.m_82520_(0, self.m_20192_(), 0));
        float yaw = (float) Math.toDegrees(Math.atan2(-d.f_82479_, d.f_82481_));
        float pitch = (float) -Math.toDegrees(Math.atan2(d.f_82480_, Math.sqrt(d.f_82479_ * d.f_82479_ + d.f_82481_ * d.f_82481_)));
        self.m_146922_(yaw);
        self.m_146926_(pitch);
        self.f_19859_ = yaw;
        self.f_19860_ = pitch;
        self.f_20885_ = yaw;
        self.f_20886_ = yaw;
    }

    /**
     * 3.0.4: the attack button punches as usual rather than doing nothing: the original's fruit mode takes the attack button
     * from an empty hand (FruitKeys.interact cancels it and sends it to the kit, where the Light fruit does nothing with it since 2.9.7);
     * with the Light fruit it is given back to the game: its own punch, the hand swung (not while one's body is light).
     */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST, receiveCanceled = true)
    public static void punch(net.minecraftforge.client.event.InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack() || !event.isCanceled()) {
            return;
        }
        net.minecraft.client.player.LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (self == null || glide != null || !com.hexhaki.fruit.client.FruitClient.active()
            || com.hexhaki.fruit.client.FruitClient.fruit(self.m_19879_()) != Fruit.PIKA || !self.m_21205_().m_41619_()) {
            return;
        }
        event.setCanceled(false);
        event.setSwingHand(true);
    }

    /** 2.9.6: while one's own body is light, no movement key moves it (it goes as the light goes). */
    @SubscribeEvent
    public static void steady(net.minecraftforge.client.event.MovementInputUpdateEvent event) {
        if (glide == null || event.getEntity() != Minecraft.m_91087_().f_91074_) {
            return;
        }
        net.minecraft.client.player.Input input = event.getInput();
        input.f_108566_ = 0.0F;
        input.f_108567_ = 0.0F;
        input.f_108572_ = false;
        input.f_108573_ = false;
    }

    /** How far the view is widened by one's own body going as light: 0 to 1, eased in and out. */
    private static double wide;
    private static double wideBefore;

    /** Going as light opens the view a little (scaled by the game's own FOV Effects setting), and it settles again as the body is back. */
    @SubscribeEvent
    public static void fov(net.minecraftforge.client.event.ViewportEvent.ComputeFov event) {
        double now = wideBefore + (wide - wideBefore) * event.getPartialTick();
        if (now > 0.004 && event.usedConfiguredFov()) {
            event.setFOV(event.getFOV() + 16.0 * now * Minecraft.m_91087_().f_91066_.m_231925_().m_231551_());
        }
    }

    /** 2.9.6: light has no hands: in first person none is drawn while one's own body is light. */
    @SubscribeEvent
    public static void noHands(net.minecraftforge.client.event.RenderHandEvent event) {
        net.minecraft.client.player.LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (self != null && LIGHTS.containsKey(self.m_19879_())) {
            event.setCanceled(true);
        }
    }

    static void push(double[] points, int count, Vec3 p) {
        System.arraycopy(points, 0, points, 3, Math.min(count, points.length / 3 - 1) * 3);
        points[0] = p.f_82479_;
        points[1] = p.f_82480_;
        points[2] = p.f_82481_;
    }

    // ------------------------------------------------------------------------------------------------------ where things are on a body

    /**
     * The right fingertip at {@code partial}: 2.9.0, where the pose of the laser's clip puts it this frame (client/FirstPersonLight: in
     * first person the arm drawn in the view, in third person the model's), else where the server places it.
     */
    static Vec3 fingertip(Player player, float partial) {
        Vec3 posed = com.hexhaki.piece.client.FirstPersonLight.fingertip(player, partial);
        if (posed != null) {
            return posed;
        }
        return serverTip(player, partial);
    }

    static Vec3 serverTip(Player player, float partial) {
        Vec3 look = player.m_20252_(partial);
        Vec3 side = look.m_82537_(new Vec3(0, 1, 0));
        side = side.m_82556_() < 1.0E-6 ? new Vec3(1, 0, 0) : side.m_82541_();
        return player.m_20299_(partial).m_82549_(look.m_82490_(0.9)).m_82549_(side.m_82490_(0.36)).m_82520_(0.0, -0.22, 0.0);
    }

    /** Before the chest, where the hands meet (Yata no Kagami, the crossed arms of Yasakani no Magatama). */
    static Vec3 hands(Player player, float partial) {
        Vec3 look = player.m_20252_(partial);
        Vec3 flat = new Vec3(look.f_82479_, 0, look.f_82481_);
        flat = flat.m_82556_() < 1.0E-6 ? new Vec3(0, 0, 1) : flat.m_82541_();
        return player.m_20318_(partial).m_82520_(0, 1.25, 0).m_82549_(flat.m_82490_(0.55));
    }

    /** 2.9.7: an open palm thrust out toward the ground ahead (pika_yasakani's pose): {@code side} 1 the right hand, -1 the left. */
    static Vec3 palm(Player player, float partial, int side) {
        Vec3 look = player.m_20252_(partial);
        Vec3 flat = new Vec3(look.f_82479_, 0, look.f_82481_);
        flat = flat.m_82556_() < 1.0E-6 ? new Vec3(0, 0, 1) : flat.m_82541_();
        Vec3 right = new Vec3(-flat.f_82481_, 0, flat.f_82479_);
        return player.m_20318_(partial).m_82520_(0, 0.95, 0).m_82549_(flat.m_82490_(0.62)).m_82549_(right.m_82490_(0.42 * side));
    }

    /** The kicking foot, out in front (the speed-of-light kick's charge). */
    static Vec3 foot(Player player, float partial) {
        Vec3 look = player.m_20252_(partial);
        Vec3 flat = new Vec3(look.f_82479_, 0, look.f_82481_);
        flat = flat.m_82556_() < 1.0E-6 ? new Vec3(0, 0, 1) : flat.m_82541_();
        Vec3 side = flat.m_82537_(new Vec3(0, 1, 0)).m_82541_();
        return player.m_20318_(partial).m_82520_(0, 0.35, 0).m_82549_(side.m_82490_(0.15)).m_82549_(flat.m_82490_(0.1));
    }

    // ------------------------------------------------------------------------------------------------------ the drawing

    /** Clones: out of the body (4 ticks), across to their foe (6), two cuts (12), gone in light (4). */
    static final int CLONE_LIFE = 26;

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || LINES.isEmpty() && SPOTS.isEmpty() && BEADS.isEmpty()
            && CUTS.isEmpty() && WAVES.isEmpty() && CLONES.isEmpty() && KICKED.isEmpty() && CHARGES.isEmpty() && KICK_CHARGES.isEmpty()
            && VOLLEYS.isEmpty() && FORMS.isEmpty() && TRAILS.isEmpty()) {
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
        PrismPass.begin(FireMesh.quality);
        SKIN.buffers = buffers;
        com.hexhaki.piece.client.render.Bulk.read(pose.m_85850_(), SKIN.m, SKIN.n);
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        try {
            // 2.9.0: the clones did not show: the game's buffer source has one shared builder for every type it holds no
            // buffer of its own for; asking it for a clone's skin type ended the light's (debugQuads) batch and turned the builder to
            // the skin's vertex format under the light's writer, whose next quad threw (a vertex short of the format's elements) and
            // cleared every Light effect. So the clones' skins go first, each type ended before the next is asked for, their light kept
            // aside (CLONE_LIGHT) and written with everything else's once the light's own type is the only one open.
            CLONE_LIGHT.clear();
            for (Clone c : CLONES) {
                clone(level, c, cam, partial);
                SKIN.end();
            }
            SINK.buffer = buffers.m_6299_(type);
            CLONE_LIGHT.replay(SINK);
            draw(level, cam, partial);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "PikaFx.stage");
            clear();
        }
        SKIN.end();
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
        PrismPass.finish(buffers, pose);
    }

    /** 2.9.0: quads kept aside (a clone's light, drawn before the light's type is open) and written later in the order they came. */
    static final class Deferred implements FireMesh.Sink {
        double[] xyz = new double[12 * 256];
        int[] argb = new int[4 * 256];
        int quads;

        @Override
        public void quad(double[] q, int[] c) {
            if ((this.quads + 1) * 12 > this.xyz.length) {
                this.xyz = java.util.Arrays.copyOf(this.xyz, this.xyz.length * 2);
                this.argb = java.util.Arrays.copyOf(this.argb, this.argb.length * 2);
            }
            System.arraycopy(q, 0, this.xyz, this.quads * 12, 12);
            System.arraycopy(c, 0, this.argb, this.quads * 4, 4);
            this.quads++;
        }

        void replay(FireMesh.Sink to) {
            double[] q = new double[12];
            int[] c = new int[4];
            for (int i = 0; i < this.quads; i++) {
                System.arraycopy(this.xyz, i * 12, q, 0, 12);
                System.arraycopy(this.argb, i * 4, c, 0, 4);
                to.quad(q, c);
            }
        }

        void clear() {
            this.quads = 0;
        }
    }

    static final Deferred CLONE_LIGHT = new Deferred();

    /** FireMesh's quads straight into the game's buffer, through the view. */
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

    /**
     * 2.8.8: a clone's skin (LightClone): the user's own skin, washed in light (LightClone.WASH), full bright, through the game's
     * translucent entity type; every type used this frame ended together.
     */
    static final class SkinWriter implements com.hexhaki.piece.pika.LightClone.Skin {
        MultiBufferSource.BufferSource buffers;
        final float[] m = new float[12];
        final float[] n = new float[9];
        RenderType type;
        VertexConsumer out;
        final List<RenderType> used = new ArrayList<>();

        void use(net.minecraft.resources.ResourceLocation skin) {
            this.type = RenderType.m_110473_(skin);
            this.out = this.buffers.m_6299_(this.type);
            if (!this.used.contains(this.type)) {
                this.used.add(this.type);
            }
        }

        @Override
        public void quad(double[] xyz, float[] uv, int argb) {
            if (this.out == null) {
                return;
            }
            float r = ((argb >>> 16) & 255) / 255.0F;
            float g = ((argb >>> 8) & 255) / 255.0F;
            float b = (argb & 255) / 255.0F;
            float a = ((argb >>> 24) & 255) / 255.0F;
            for (int k = 0; k < 4; k++) {
                com.hexhaki.piece.client.render.Bulk.vertex(this.out, this.m, this.n, (float) xyz[k * 3], (float) xyz[k * 3 + 1],
                    (float) xyz[k * 3 + 2], r, g, b, a, uv[k * 2], uv[k * 2 + 1], net.minecraft.client.renderer.texture.OverlayTexture.f_118083_,
                    0xF000F0, 0.0F, 1.0F, 0.0F);
            }
        }

        void end() {
            for (RenderType t : this.used) {
                this.buffers.m_109912_(t);
            }
            this.used.clear();
            this.out = null;
        }
    }

    static final SkinWriter SKIN = new SkinWriter();

    static boolean far(Vec3 at, Vec3 cam) {
        return at.m_82557_(cam) > FAR * FAR;
    }

    static void draw(ClientLevel level, Vec3 cam, float partial) {
        double cx = cam.f_82479_;
        double cy = cam.f_82480_;
        double cz = cam.f_82481_;
        for (Line l : LINES) {
            if (far(l.from, cam) && far(l.to, cam)) {
                continue;
            }
            double age = clock - l.born + partial;
            Vec3 from = l.from;
            if (l.user >= 0 && (l.kind == PikaMoves.LASER || l.kind == PikaMoves.BEAM) && level.m_6815_(l.user) instanceof Player shooter) {
                // 2.9.0: held on the fingertip as the view moves rather than drifting round it: out of the fingertip as it is this frame,
                // not where the server last had it
                Vec3 tip = fingertip(shooter, partial);
                from = tip;
            }
            if (from != l.from) {
                l = new Line(from, l.to, l.width, l.born, l.kind, l.user);
            }
            switch (l.kind) {
                case PikaMoves.LASER -> SolarArt.laser(SINK, l.from.f_82479_ - cx, l.from.f_82480_ - cy, l.from.f_82481_ - cz, l.to.f_82479_ - cx,
                    l.to.f_82480_ - cy, l.to.f_82481_ - cz, l.width, age, (int) l.born);
                case PikaMoves.BEAM -> SolarArt.beam(SINK, l.from.f_82479_ - cx, l.from.f_82480_ - cy, l.from.f_82481_ - cz, l.to.f_82479_ - cx,
                    l.to.f_82480_ - cy, l.to.f_82481_ - cz, l.width, age, (int) l.born);
                default -> SolarArt.path(SINK, l.from.f_82479_ - cx, l.from.f_82480_ - cy + 1.0, l.from.f_82481_ - cz, l.to.f_82479_ - cx,
                    l.to.f_82480_ - cy + 1.0, l.to.f_82481_ - cz, age, (int) l.born);
            }
        }
        for (Spot s : SPOTS) {
            if (far(s.at, cam)) {
                continue;
            }
            double age = clock - s.born + partial;
            double x = s.at.f_82479_ - cx;
            double y = s.at.f_82480_ - cy;
            double z = s.at.f_82481_ - cz;
            switch (s.kind) {
                case PikaMoves.BURST -> SolarArt.burst(SINK, x, y, z, s.size, age, (int) s.born);
                case PikaMoves.DODGE -> SolarArt.dodge(SINK, x, y, z, s.size, age, (int) s.born);
                case PikaMoves.BEAD -> SolarArt.beadHit(SINK, x, y, z, s.size, age, (int) s.born);
                case PikaMoves.REFLECT -> SolarArt.reflect(SINK, x, y, z, s.dir.f_82479_, s.dir.f_82480_, s.dir.f_82481_, s.size, age, (int) s.born);
                case PikaMoves.LIGHT_ON, PikaMoves.LIGHT_OFF -> SolarArt.flare(SINK, x, y, z, s.size, age, (int) s.born);
                default -> kick(s, x, y, z, age);
            }
        }
        for (Bead b : BEADS) {
            double t = Math.min(1.0, (clock - b.born + partial) / b.flight);
            Vec3 p = b.from.m_82549_(b.to.m_82546_(b.from).m_82490_(t));
            if (far(p, cam)) {
                continue;
            }
            Vec3 v = b.to.m_82546_(b.from).m_82490_(1.0 / b.flight);
            SolarArt.bullet(SINK, p.f_82479_ - cx, p.f_82480_ - cy, p.f_82481_ - cz, v.f_82479_, v.f_82480_, v.f_82481_, b.size, clock - b.born + partial,
                b.seed);
        }
        for (Cut c : CUTS) {
            if (far(c.at, cam)) {
                continue;
            }
            SolarArt.slash(SINK, c.at.f_82479_ - cx, c.at.f_82480_ - cy, c.at.f_82481_ - cz, c.axis.f_82479_, c.axis.f_82480_, c.axis.f_82481_, c.radius,
                c.start, c.sweep, clock - c.born + partial);
        }
        for (Wave w : WAVES) {
            double age = clock - w.born + partial;
            Vec3 p = w.start.m_82549_(w.step.m_82490_(age));
            if (far(p, cam) || age > w.life) {
                continue;
            }
            Vec3 flat = new Vec3(w.step.f_82479_, 0, w.step.f_82481_);
            flat = flat.m_82556_() < 1.0E-6 ? new Vec3(0, 0, 1) : flat.m_82541_();
            double fade = 1.0 - age / w.life;
            // 3.0.6: a level crescent flying on (LightArt.wave), no longer an arch
            SolarArt.wave(SINK, p.f_82479_ - cx, p.f_82480_ - cy, p.f_82481_ - cz, flat.f_82479_, flat.f_82481_, w.width, fade);
        }
        for (Kicked k : KICKED) {
            if (k.trail.count < 2) {
                continue;
            }
            Entity launched = level.m_6815_(k.id);
            double[] pts = k.trail.seen(launched == null ? null : launched.m_20318_(partial).m_82520_(0, launched.m_20206_() * 0.5, 0), cam);
            double fade = Math.max(0.0, 1.0 - (clock - k.born + partial) / 26.0);
            Daylight.flight(SINK, pts, k.trail.count, k.trail.travelled(pts), 0.75, fade, k.id);
        }
        for (Map.Entry<Integer, Trail> e : TRAILS.entrySet()) {
            Trail t = e.getValue();
            if (t.count < 2 || !(level.m_6815_(e.getKey()) instanceof Player player)) {
                continue;
            }
            boolean streaming = lit(player);
            boolean going = clock - t.last <= 1 && (streaming || LUNGES.containsKey(e.getKey()));
            double[] pts = t.seen(going ? player.m_20318_(partial).m_82520_(0, 1.0, 0) : null, cam);
            double travelled = t.travelled(pts);
            boolean inside = player == Minecraft.m_91087_().f_91074_ && Minecraft.m_91087_().f_91066_.m_92176_().m_90612_();
            // one's own way is not drawn from inside it while it is flown (it starts at the eye and would fill the view); once ended it is
            // seen like anyone's
            double fade = going ? 1.0 : 1.0 - (clock - t.last - 1 + partial) / Trail.GONE;
            if (!(inside && going) && fade > 0.0) {
                Daylight.flight(SINK, pts, t.count, travelled, streaming || !going ? 0.75 : 0.5, fade, e.getKey());
            }
            if (!streaming || !going) {
                continue;
            }
            Vec3 way = new Vec3(pts[0] - pts[3], pts[1] - pts[4], pts[2] - pts[5]);
            if (inside && glide != null && glide.mode == Glide.FREE) {
                way = new Vec3(glide.dx, glide.dy, glide.dz);
            }
            way = way.m_82556_() < 1.0E-6 ? new Vec3(0, 1, 0) : way.m_82541_();
            com.hexhaki.piece.radiance.Prism.V d = new com.hexhaki.piece.radiance.Prism.V(way.f_82479_, way.f_82480_, way.f_82481_);
            if (inside) {
                Daylight.rush(SINK, d, travelled, e.getKey());
            } else {
                Daylight.comet(SINK, new com.hexhaki.piece.radiance.Prism.V(pts[0], pts[1], pts[2]), d, clock + partial);
            }
        }
        for (Map.Entry<Integer, Long> e : CHARGES.entrySet()) {
            // 3.1.8: one's own, in first person, is drawn on the fingertip in the hand's pass (client/HandPass)
            if (level.m_6815_(e.getKey()) instanceof Player player && !firstPerson(e.getKey())) {
                Vec3 tip = fingertip(player, partial);
                double age = clock - e.getValue() + partial;
                SolarArt.charge(SINK, tip.f_82479_ - cx, tip.f_82480_ - cy, tip.f_82481_ - cz, age, Math.min(1.0, age / 40.0), e.getKey());
            }
        }
        for (Map.Entry<Integer, Long> e : KICK_CHARGES.entrySet()) {
            if (level.m_6815_(e.getKey()) instanceof Player player) {
                Vec3 foot = foot(player, partial);
                double age = clock - e.getValue() + partial;
                double c = Math.min(1.0, age / 40.0);
                SolarArt.ankle(SINK, foot.f_82479_ - cx, foot.f_82480_ - cy, foot.f_82481_ - cz, age, c, e.getKey());
            }
        }
        for (Map.Entry<Integer, Long> e : VOLLEYS.entrySet()) {
            if (level.m_6815_(e.getKey()) instanceof Player player) {
                // 2.9.7: as at Egghead, the light pouring out of both open palms, a star of light on each
                double age = clock - e.getValue() + partial;
                for (int side = -1; side <= 1; side += 2) {
                    Vec3 h = palm(player, partial, side);
                    SolarArt.palm(SINK, h.f_82479_ - cx, h.f_82480_ - cy, h.f_82481_ - cz, age, e.getKey() * 2 + side);
                }
            }
        }
        for (Map.Entry<Integer, Long> e : FORMS.entrySet()) {
            if (level.m_6815_(e.getKey()) instanceof Player player) {
                Vec3 h = hands(player, partial);
                Vec3 look = player.m_20252_(partial);
                SolarArt.mirror(SINK, h.f_82479_ - cx, h.f_82480_ - cy, h.f_82481_ - cz, look.f_82479_, look.f_82480_, look.f_82481_,
                    clock - e.getValue() + partial, e.getKey());
            }
        }
    }

    /** A kick (or a cut, a parry, the light kick's blow) landing: a crescent of light at the foot's height, a flash where it struck. */
    static void kick(Spot s, double x, double y, double z, double age) {
        if (age < 0.0) {
            return;
        }
        Vec3 d = s.dir.m_82556_() < 1.0E-6 ? new Vec3(0, 0, 1) : s.dir.m_82541_();
        double yaw = Math.atan2(d.f_82479_, d.f_82481_);
        int step = s.step;
        // each kick its own swing: front kick rising, roundhouse across, back kick across the other way, rising kick up, barrage forward
        double ax = step == 1 || step == 4 || step == 7 ? Math.cos(yaw) : 0.15 * Math.cos(yaw);
        double ay = step == 1 || step == 4 || step == 7 ? 0.0 : step == 3 ? -1.0 : 1.0;
        double az = step == 1 || step == 4 || step == 7 ? -Math.sin(yaw) : -0.15 * Math.sin(yaw);
        double radius = step >= 6 ? 2.2 : 1.5;
        if (step != 8 && step != 9) {
            SolarArt.slash(SINK, x - d.f_82479_ * 0.9, y, z - d.f_82481_ * 0.9, ax, ay, az, radius, yaw - 1.4, 2.8, age);
        }
        if (s.size > 0) {
            if (step == 8) {
                SolarArt.kick(SINK, x, y, z, d.f_82479_, d.f_82480_, d.f_82481_, 3.2, age, (int) s.born + step);
            } else {
                SolarArt.impact(SINK, x, y, z, s.size >= 2 ? 3.2 : step == 9 ? 2.0 : 1.6, age, (int) s.born + step);
            }
        }
    }

    /** A clone of light: a bead out of the body, a man of light running at its foe, two cuts, a burst. */
    static void clone(ClientLevel level, Clone c, Vec3 cam, float partial) {
        double age = clock - c.born + partial;
        Vec3 target = c.spot;
        Entity e = c.target >= 0 ? level.m_6815_(c.target) : null;
        if (e != null) {
            target = e.m_20318_(partial);
        }
        double out = 0.0;
        Vec3 from = c.origin;
        double angle = (c.index - 3) * 0.55;
        Vec3 toward = target.m_82546_(from);
        Vec3 flat = new Vec3(toward.f_82479_, 0, toward.f_82481_);
        flat = flat.m_82556_() < 1.0E-6 ? new Vec3(0, 0, 1) : flat.m_82541_();
        Vec3 side = flat.m_82537_(new Vec3(0, 1, 0)).m_82541_();
        Vec3 rise = from.m_82549_(flat.m_82490_(1.5)).m_82549_(side.m_82490_(Math.sin(angle) * 2.5)).m_82520_(0, -0.6, 0);
        Vec3 stand = target.m_82549_(flat.m_82490_(-1.6)).m_82549_(side.m_82490_((c.index % 2 == 0 ? 1 : -1) * 0.6));
        if (age < 4.0) {
            double t = age / 4.0;
            Vec3 p = from.m_82549_(rise.m_82520_(0, 1.0, 0).m_82546_(from).m_82490_(t));
            if (!far(p, cam)) {
                Vec3 v = rise.m_82546_(from);
                SolarArt.bullet(CLONE_LIGHT, p.f_82479_ - cam.f_82479_, p.f_82480_ - cam.f_82480_, p.f_82481_ - cam.f_82481_, v.f_82479_ * 0.3, v.f_82480_ * 0.3,
                    v.f_82481_ * 0.3, 0.6, age, c.index);
            }
            return;
        }
        // 2.8.8: better light clones: the user's own body of light (pika/LightClone), running at the foe
        // with afterimages behind it, two cuts of Ama no Murakumo (the Light fruit's own sword cuts), then gone in a burst of light
        Entity owner = level.m_6815_(c.user);
        if (owner instanceof net.minecraft.client.player.AbstractClientPlayer player) {
            SKIN.use(player.m_108560_());
        } else {
            SKIN.out = null;
        }
        Vec3 face = target.m_82546_(stand);
        double yaw = Math.atan2(-face.f_82479_, face.f_82481_);
        double shimmer = age * 0.4 + c.index;
        if (age < 10.0) {
            // 2.9.7: as at Egghead, every clone flies at its foe through
            // the air, up and over in an arc, laid out with its sword of light thrust out ahead (Ama no Murakumo's lunge), afterimages
            // behind it
            double t = (age - 4.0) / 6.0;
            double over = 2.5 + 0.5 * (c.index % 3);
            for (int ghost = 2; ghost >= 0; ghost--) {
                double tg = Math.max(0.0, t - ghost * 0.14);
                double s = tg * tg * (3 - 2 * tg);
                Vec3 feet = rise.m_82549_(stand.m_82546_(rise).m_82490_(s)).m_82520_(0, over * Math.sin(Math.PI * s), 0);
                if (far(feet, cam)) {
                    continue;
                }
                float[][] pose = com.hexhaki.piece.client.npc.StylePoser.sample("pika_lunge", 9.0F);
                double alpha = Math.min(1.0, (age - 4.0) / 1.5) * (ghost == 0 ? 1.0 : ghost == 1 ? 0.35 : 0.15);
                if (ghost == 0) SolarArt.echo(CLONE_LIGHT, feet.f_82479_-cam.f_82479_, feet.f_82480_+1-cam.f_82480_,
                    feet.f_82481_-cam.f_82481_, age, c.index);
                com.hexhaki.piece.pika.LightClone.body(SKIN, CLONE_LIGHT, pose, place(feet, cam, yaw), alpha, ghost == 0, shimmer);
            }
            return;
        }
        if (far(stand, cam)) {
            return;
        }
        SolarArt.echo(CLONE_LIGHT, stand.f_82479_-cam.f_82479_, stand.f_82480_+1-cam.f_82480_,
            stand.f_82481_-cam.f_82481_, age, c.index);
        double alpha = 1.0;
        float[][] pose;
        if (age < 22.0) {
            int cut = (int) ((age - 10.0) / 6.0);
            double u = (age - 10.0) % 6.0;
            pose = com.hexhaki.piece.client.npc.StylePoser.sample(cut == 0 ? "pika_sword_1" : "pika_sword_2", (float) (u * 8.0 / 6.0));
            if (u < 3.0) {
                // the cut's arc round the clone's side axis (square to where it faces), as 2.7.8 swept it
                double fl = Math.max(1.0E-6, Math.sqrt(face.f_82479_ * face.f_82479_ + face.f_82481_ * face.f_82481_));
                double turn = Math.atan2(face.f_82479_, face.f_82481_);
                SolarArt.slash(CLONE_LIGHT, stand.f_82479_ - cam.f_82479_, stand.f_82480_ + 1.0 - cam.f_82480_, stand.f_82481_ - cam.f_82481_,
                    face.f_82481_ / fl, 0.0, -face.f_82479_ / fl, 1.8, turn - 1.3, 2.6, u);
            }
        } else {
            pose = com.hexhaki.piece.client.npc.StylePoser.sample("pika_sword_2", 8.0F);
            alpha = Math.max(0.0, 1.0 - (age - 22.0) / 4.0);

        }
        com.hexhaki.piece.pika.LightClone.body(SKIN, CLONE_LIGHT, pose, place(stand, cam, yaw), alpha, true, shimmer);
    }

    /** Feet at {@code feet}, facing {@code yaw} (radians, the game's way), eye-relative. */
    static com.hexhaki.piece.style.StyleShow.Place place(Vec3 feet, Vec3 cam, double yaw) {
        return new com.hexhaki.piece.style.StyleShow.Place(feet.f_82479_ - cam.f_82479_, feet.f_82480_ - cam.f_82480_, feet.f_82481_ - cam.f_82481_, yaw);
    }

    // ------------------------------------------------------------------------------------------------------ Photon

    /** Motes of light thrown out round {@code at} (Photon, bloomed). */
    static void motes(Vec3 at, int count, double speed) {
        for (int i = 0; i < PieceFx.count(count); i++) {
            Vec3 v = new Vec3(r(1), r(1) + 0.3, r(1)).m_82541_().m_82490_(speed * (0.4 + RANDOM.nextDouble()));
            mote(at, v, 12 + RANDOM.nextInt(12));
        }
    }

    static void mote(Vec3 at, Vec3 v, int life) {
        if (PieceFx.near(at, 64.0)) {
            PieceFx.at(SolarPhoton.GRAIN, true, life, at).velocity(v).colors(0xFFFFF4C0, 0x00FFC830).size(0.16, 0.03).drag(0.9).fall(-0.004)
                .bloom(life).spawn();
        }
    }

    static double r(double spread) {
        return (RANDOM.nextDouble() * 2.0 - 1.0) * spread;
    }

    static void clear() {
        LINES.clear();
        SPOTS.clear();
        BEADS.clear();
        CUTS.clear();
        WAVES.clear();
        CLONES.clear();
        KICKED.clear();
        CHARGES.clear();
        KICK_CHARGES.clear();
        VOLLEYS.clear();
        FORMS.clear();
        LIGHTS.clear();
        LUNGES.clear();
        glide = null;
        wide = 0.0;
        wideBefore = 0.0;
        SWORDS.clear();
        TRAILS.clear();
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }
}
