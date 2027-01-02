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
package com.hexhaki.piece.client.yami;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.piece.Guard;
import com.hexhaki.piece.client.ArmsPass;
import com.hexhaki.piece.client.FirstPersonLight;
import com.hexhaki.piece.client.npc.StylePoser;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.pika.LightArt;
import com.hexhaki.piece.style.OwnArms;
import com.hexhaki.piece.style.StyleRig;
import com.hexhaki.piece.yami.DarkArt;
import com.hexhaki.piece.yami.DarkMoves;
import com.hexhaki.piece.yami.Hoard;
import com.hexhaki.piece.yami.Ink;
import com.hexhaki.piece.yami.Mouths;
import com.hexhaki.piece.yami.OwnView;
import com.hexhaki.piece.yami.Underfoot;
import com.hexhaki.piece.yami.YamiClock;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The Yami Yami no Mi's darkness as every client sees it (server/YamiMoves sends S2CUoFx kinds {@link YamiClock#FX} to
 * {@link YamiClock#LAST}; client/dragon/UoFx hands them here). It is drawn once a frame after the particles, out of one picture of black
 * ink ({@link Ink#PICTURE}) through the game's own translucent type, which sorts it far to near and writes no depth; the blocks it
 * swallows are drawn before it. The hand that wields it is black as long as a move of the fruit is played, and the black climbs the
 * forearm as the Hoard fills; the rest of the body is left alone. Whoever hangs in that hand is drawn where the hand is, limp, its eyes
 * shut.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class YamiFx {
    private static final ResourceLocation PICTURE = new ResourceLocation("hexhaki", Ink.PICTURE);
    static final String CLIPS = "yami_";
    /** What those in the darkness play, whose own hands are clean. */
    private static final String CHOKED = "yami_choked";
    private static final Set<String> CLEAN = Set.of(CHOKED, "yami_freed", "yami_robbed");
    /** How thick the black lies on a hand, and how thin it has gone as a move ends. */
    private static final double GLOVE = 0.142;
    private static final double BARE = 0.118;
    private static final double FAR = 200.0;
    private static final int MOST_SPOTS = 96;
    /** An eater nobody has heard of for this long is forgotten (their state comes every 40 ticks). */
    private static final int FORGOTTEN = 120;

    /** One effect at a place of its own. */
    static final class Spot {
        final int kind;
        final int id;
        final int user;
        final Vec3 at;
        final Vec3 way;
        final double size;
        int ticks;
        final long born;
        final double floor;
        Underfoot ground;
        /** When it was told to end (a torrent's end, a sea shutting, a ball gone silent, the fist closing), and where. */
        long ended = -1;
        Vec3 end;

        Spot(S2CUoFx m, Vec3 at, Vec3 way, double floor) {
            this.kind = m.kind();
            this.id = m.id();
            this.user = m.user();
            this.at = at;
            this.way = way;
            this.size = m.size();
            this.ticks = m.ticks();
            this.born = clock;
            this.floor = floor;
        }

        double since(double now) {
            return this.ended < 0 ? 0.0 : now - this.ended;
        }
    }

    /** One eater: what they have swallowed and what they are doing (from when; -1: not). */
    static final class Eater {
        double held;
        double seen;
        long awakeUntil = -1;
        long told = clock;
        long awake = -1;
        long slept = -1;
        long vortex = -1;
        long shut = -1;
        boolean caught;
        long call = -1;
        double called;
        long under = -1;
        /** How far the vortex is swollen with what it has swallowed (0 to 1). */
        double swell;
        long press = -1;
        int pressed;
        /** How far off the ground is under them, and how much of the pool round their feet there is. */
        double floor;
        /** The ground under that pool, read again as they walk. */
        Underfoot ground;
        double stands;
        double stood;
        /** Whether the tremor is theirs as well (server/Tremor). */
        boolean tremor;

        boolean awake() {
            return this.awake >= 0 && this.slept < 0;
        }
    }

    /** One body in somebody's darkness: pulled along ({@code neck} false) or hung there, the {@code first} of them by the neck. */
    record Held(int user, boolean neck, boolean first, long since, long until) {
    }

    private static long clock;
    private static boolean kitAdded;
    private static final List<Spot> SPOTS = new ArrayList<>();
    static final Map<Integer, Eater> EATERS = new HashMap<>();
    private static final Map<Integer, Held> HELD = new HashMap<>();

    private YamiFx() {
    }

    static long clock() {
        return clock;
    }

    static List<Spot> spots() {
        return SPOTS;
    }

    static ClientLevel level() {
        return Minecraft.m_91087_().f_91073_;
    }

    static Entity entity(int id) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        return level == null ? null : level.m_6815_(id);
    }

    static boolean firstPerson(int id) {
        Minecraft minecraft = Minecraft.m_91087_();
        return minecraft.f_91074_ != null && minecraft.f_91074_.m_19879_() == id && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON;
    }

    /** The height of the ground under {@code at}, no further than {@code most} down. */
    static double floor(Vec3 at, double most) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        BlockHitResult hit = level == null ? null : level.m_45547_(new ClipContext(at.m_82520_(0.0, 0.3, 0.0), at.m_82520_(0.0, -most, 0.0),
            ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, null));
        return hit == null || hit.m_6662_() != HitResult.Type.BLOCK ? at.f_82480_ - most : hit.m_82450_().f_82480_;
    }

    private static Eater eater(int id) {
        Eater e = EATERS.computeIfAbsent(id, k -> new Eater());
        e.told = clock;
        return e;
    }

    // ------------------------------------------------------------------------------------------------------ what the server says

    private static Spot add(S2CUoFx m, Vec3 at, Vec3 way, double floor) {
        for (int i = 0; SPOTS.size() >= MOST_SPOTS && i < SPOTS.size(); i++) {
            if (SPOTS.get(i).ground == null) { // (the oldest of the small things: never a sea that still lies there)
                SPOTS.remove(i);
                break;
            }
        }
        Spot spot = new Spot(m, at, way, floor);
        SPOTS.add(spot);
        return spot;
    }

    private static Spot find(int kind, int id) {
        for (Spot s : SPOTS) {
            if (s.kind == kind && s.id == id && s.ended < 0) {
                return s;
            }
        }
        return null;
    }

    public static void accept(S2CUoFx m) {
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 a = new Vec3(m.ax(), m.ay(), m.az());
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return;
        }
        Eater e = eater(m.user());
        switch (m.kind()) {
            case YamiClock.MOOD -> {
                e.held = m.size();
                e.tremor = m.id() == 1;
                e.awakeUntil = m.ticks() > 0 ? clock + m.ticks() : -1;
                if (m.ticks() > 0 && !e.awake()) {
                    e.awake = clock - 40; // come upon awake already
                    e.slept = -1;
                } else if (m.ticks() <= 0 && e.awake()) {
                    e.slept = clock;
                }
            }
            case YamiClock.HOLD -> {
                if (m.id() != 0) {
                    HELD.put(m.id(), new Held(m.user(), false, true, clock, clock + m.ticks()));
                } else {
                    add(m, at, a, floor(at, 6.0));
                }
            }
            case YamiClock.NECKED -> HELD.put(m.id(), new Held(m.user(), true, m.size() > 0.5F, clock, clock + m.ticks()));
            case YamiClock.LOOSE -> HELD.entrySet().removeIf(h -> h.getValue().user == m.user() && (m.id() == 0 || h.getKey() == m.id()));
            case YamiClock.KICKED -> add(m, at, a, floor(at, 5.0));
            case YamiClock.VORTEX -> {
                e.vortex = clock;
                e.shut = -1;
                e.caught = false;
            }
            case YamiClock.VORTEX_OFF -> {
                e.shut = e.vortex >= 0 && e.shut < 0 ? clock : e.shut;
                e.caught = m.size() > 0.5F;
            }
            case YamiClock.EAT, YamiClock.GULP -> {
                add(m, at, a, floor(at, 6.0));
                e.swell = e.vortex < 0 ? 0.0 : Math.min(1.0, e.swell + (m.kind() == YamiClock.GULP ? 0.25 + 0.2 * m.size() : 0.15));
            }
            case YamiClock.BURST -> add(m, at, a, floor(at, m.size() + 4.0));
            case YamiClock.PIT -> add(m, at, a, at.f_82480_).ground = DarkGround.round(level, at, m.size() * 1.3);
            case YamiClock.SPREAD -> add(m, at, a, at.f_82480_).ground = DarkGround.round(level, at, m.size() * 1.1);
            case YamiClock.PIT_OFF -> {
                for (Spot pit : SPOTS) {
                    if (pit.kind == YamiClock.PIT && pit.user == m.user() && pit.at.m_82557_(at) < 0.25) {
                        pit.ticks = (int) Math.min(pit.ticks, clock - pit.born + m.ticks());
                    }
                }
            }
            case YamiClock.SPREAD_OFF -> end(find(YamiClock.SPREAD, m.id()), at);
            case YamiClock.BLOCK -> DarkBlocks.add(level, m.id(), at, a, true, m.size(), m.ticks(), clock);
            case YamiClock.DEBRIS -> DarkBlocks.add(level, m.id(), at, a, false, m.size(), m.ticks(), clock);
            case YamiClock.TORRENT -> add(m, at, a, floor(at, 8.0));
            case YamiClock.TORRENT_END -> end(find(YamiClock.TORRENT, m.id()), at);
            case YamiClock.CALL -> {
                e.call = clock;
                e.called = m.size();
            }
            case YamiClock.CALL_OFF -> e.call = -1;
            case YamiClock.MASS -> add(m, at, a, at.f_82480_);
            case YamiClock.UNDER -> e.under = clock;
            case YamiClock.RISE -> {
                e.under = -1;
                Spot up = add(m, at, a, floor(at, 4.0));
                up.ground = DarkGround.round(level, new Vec3(at.f_82479_, up.floor, at.f_82481_), m.size() + 1.0);
            }
            case YamiClock.BALL -> {
                e.press = clock;
                e.pressed = Math.max(1, m.ticks());
            }
            case YamiClock.SPHERE -> {
                e.press = -1;
                add(m, at, a, floor(at, 8.0));
            }
            case YamiClock.HANG -> {
                SPOTS.removeIf(s -> s.kind == YamiClock.SPHERE && s.id == m.id());
                add(m, at, a, floor(at, 12.0));
            }
            case YamiClock.SILENCE -> end(find(YamiClock.HANG, m.id()), at);
            case YamiClock.NOVA -> {
                e.press = -1;
                SPOTS.removeIf(s -> (s.kind == YamiClock.SPHERE || s.kind == YamiClock.HANG) && s.id == m.id());
                if (m.size() > 0.0F) {
                    add(m, at, a, floor(at, 16.0));
                }
            }
            case YamiClock.AWAKE -> {
                e.awake = clock;
                e.slept = -1;
                e.awakeUntil = clock + m.ticks();
            }
            case YamiClock.AWAKE_OFF -> {
                e.slept = e.awake() ? clock : e.slept;
                e.awakeUntil = -1;
            }
            case YamiClock.WORLD -> add(m, at, a, at.f_82480_).ground = DarkGround.round(level, at, m.size() + 2.0);
            case YamiClock.FIST -> end(find(YamiClock.WORLD, m.id()), at);
            case YamiClock.WORLD_OFF -> SPOTS.removeIf(s -> s.kind == YamiClock.WORLD && s.id == m.id() && s.ended < 0);
            default -> {
            }
        }
    }

    /** The stolen tremor's ({@link TremorFx}). */
    public static void tremor(S2CUoFx m) {
        TremorFx.accept(m);
    }

    private static void end(Spot spot, Vec3 at) {
        if (spot != null) {
            spot.ended = clock;
            spot.end = at;
        }
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    private static double life(Spot s) {
        return switch (s.kind) {
            case YamiClock.HOLD -> DarkMoves.REACH_LIFE;
            case YamiClock.KICKED -> Math.max(DarkMoves.THROUGH_LIFE, s.ticks);
            case YamiClock.BURST -> DarkMoves.burstLife(s.size);
            case YamiClock.PIT, YamiClock.SPHERE -> s.ticks + 3.0;
            case YamiClock.SPREAD -> YamiClock.SPREAD_MOST + YamiClock.SPREAD_SHUTS + 20.0;
            case YamiClock.TORRENT -> s.ticks + 8.0;
            case YamiClock.MASS -> s.ticks + 2.0 + DarkMoves.burstLife(s.size);
            case YamiClock.RISE -> DarkMoves.RISE_LIFE;
            case YamiClock.GULP, YamiClock.EAT -> DarkMoves.GULP_LIFE;
            case YamiClock.HANG -> s.ticks + YamiClock.SILENT + 4.0;
            case YamiClock.NOVA -> DarkMoves.novaLife(s.size);
            case YamiClock.WORLD -> YamiClock.WORLD_LIFT + YamiClock.WORLD_FIST + YamiClock.WORLD_FADES + 10.0;
            default -> 20.0;
        };
    }

    /** How long it goes on once it was told to end (-1: as long as it lives). */
    private static double ends(Spot s) {
        return switch (s.kind) {
            case YamiClock.SPREAD -> YamiClock.SPREAD_SHUTS;
            case YamiClock.TORRENT -> 6.0;
            case YamiClock.WORLD -> YamiClock.WORLD_FIST + YamiClock.WORLD_FADES;
            default -> -1.0;
        };
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            LocalPlayer self = Minecraft.m_91087_().f_91074_;
            if (self != null && !Minecraft.m_91087_().m_91104_()) {
                TremorFx.carry(self);
            }
            return;
        }
        if (!kitAdded) {
            kitAdded = true;
            ClientKits.KITS.put(Fruit.YAMI, new YamiClient()); // the original has no client kit for it
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ == null || minecraft.m_91104_()) {
            return;
        }
        clock++;
        SPOTS.removeIf(s -> clock - s.born > life(s) + 1.0 || s.ended >= 0 && ends(s) >= 0.0 && clock - s.ended > ends(s));
        Underfoot.World land = null;
        for (Spot s : SPOTS) {
            if (s.ground != null) { // what the dark lies on goes under piece by piece: it lies on what is there now
                land = land == null ? DarkGround.of(minecraft.f_91073_) : land;
                s.ground.tick(land);
            }
        }
        DarkBlocks.tick(clock);
        TremorFx.tick();
        HELD.entrySet().removeIf(h -> clock > h.getValue().until || entity(h.getKey()) == null || entity(h.getValue().user) == null);
        EATERS.entrySet().removeIf(e -> clock - e.getValue().told > FORGOTTEN);
        for (Map.Entry<Integer, Eater> e : EATERS.entrySet()) {
            step(e.getKey(), e.getValue());
        }
        for (Map.Entry<Integer, Held> h : HELD.entrySet()) {
            face(h.getKey(), h.getValue());
        }
    }

    private static void step(int id, Eater e) {
        e.vortex = e.vortex >= 0 && (clock - e.vortex > YamiClock.OPEN + 12 || e.shut >= 0 && clock - e.shut > 5) ? -1 : e.vortex;
        e.call = e.call >= 0 && clock - e.call > YamiClock.CALL_MOST + 20 ? -1 : e.call;
        e.under = e.under >= 0 && clock - e.under > YamiClock.UNDER_MOST + 20 ? -1 : e.under;
        e.swell *= 0.9;
        e.press = e.press >= 0 && clock - e.press > e.pressed + 6 ? -1 : e.press;
        e.awake = e.slept >= 0 && clock - e.slept > 14 ? -1 : e.awake;
        e.slept = e.awake < 0 ? -1 : e.slept;
        if (e.vortex >= 0 && e.shut < 0 && entity(id) instanceof Player user) { // what others burn and throw is seen to go into it
            Vec3 look = user.m_20154_();
            Mouths.open(user.m_9236_(), id, user.m_146892_().m_82549_(look.m_82490_(YamiClock.MOUTH)).m_82520_(0.0, -0.15, 0.0), look, by -> true);
        }
        e.seen += Math.max(-4.0, Math.min(4.0, e.held - e.seen));
        e.stood = e.stands;
        if (e.awake >= 0 || e.under >= 0 || e.vortex >= 0 || e.call >= 0 || e.press >= 0) {
            Entity body = entity(id);
            if (body != null) {
                double was = e.floor;
                e.floor = floor(body.m_20182_(), 6.0);
                if (e.awake < 0 && e.under < 0) {
                    e.ground = null;
                } else if (e.ground == null || was != e.floor || clock % 10 == 0 || !e.ground.round(body.m_20185_(), body.m_20189_())) {
                    e.ground = DarkGround.round(body.m_9236_() instanceof ClientLevel here ? here : Minecraft.m_91087_().f_91073_,
                        new Vec3(body.m_20185_(), e.floor, body.m_20189_()), 3.2);
                }
                e.stands += (body.m_20186_() - e.floor < 0.9 ? 1.0 - e.stands : -e.stands) * 0.35;
            }
        }
    }

    /** Whoever holds somebody is turned the way they look, and whoever hangs there has their face to them. */
    private static void face(int id, Held h) {
        if (!h.neck || !(entity(h.user) instanceof LivingEntity user)) {
            return;
        }
        if (h.first) {
            user.f_20883_ = user.f_20885_;
        }
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (entity(id) instanceof LivingEntity body) {
            Vec3 to = user.m_20182_().m_82546_(body.m_20182_());
            float yaw = (float) Math.toDegrees(Math.atan2(-to.f_82479_, to.f_82481_));
            body.f_20883_ = yaw;
            body.f_20884_ = yaw;
            if (body != self) {
                body.f_20885_ = yaw;
                body.f_20886_ = yaw;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ those who hang in it

    /** Whether {@code id} hangs by the neck now: its eyes are shut. */
    public static boolean choked(int id) {
        Held h = HELD.isEmpty() ? null : HELD.get(id);
        return h != null && h.neck;
    }

    /** How the limbs of {@code body}, one of the sea's people, hang while it is held; null: it is not. */
    public static float[][] hanging(LivingEntity body, float partial) {
        Held h = HELD.isEmpty() ? null : HELD.get(body.m_19879_());
        return h == null || !h.neck ? null : StylePoser.sample(CHOKED, clock - h.since + partial);
    }

    private static float turned(float from, float to, float partial) {
        return from + (float) Math.IEEEremainder(to - from, 360.0) * partial;
    }

    /** The first of them is drawn where the hand that has its neck is drawn, whatever the way its own place took to get here. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void hang(RenderLivingEvent.Pre<?, ?> event) {
        if (HELD.isEmpty()) {
            return;
        }
        LivingEntity body = event.getEntity();
        Held h = HELD.get(body.m_19879_());
        if (h == null || !h.neck || !h.first || !(entity(h.user) instanceof Player user)) {
            return;
        }
        float partial = event.getPartialTick();
        double age = clock - h.since + partial;
        boolean kicking = "yami_kick".equals(FirstPersonLight.playing(user));
        double high = kicking ? YamiClock.lowered(FirstPersonLight.into(user, partial)) : YamiClock.neck(age);
        double yaw = Math.toRadians(turned(user.f_20884_, user.f_20883_, partial));
        Vec3 ahead = new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
        boolean own = firstPerson(h.user);
        double out = (own ? OwnView.ARM : YamiClock.ARM) + Math.max(0.0, body.m_20205_() - 0.6) * 0.5;
        double side = own ? OwnView.SIDE : YamiClock.SIDE;
        Vec3 want = user.m_20318_(partial).m_82549_(ahead.m_82490_(out))
            .m_82520_(-ahead.f_82481_ * side, own ? -OwnView.LOWER : 0.0, ahead.f_82479_ * side) // before the shoulder of the arm that holds them
            .m_82520_(0.0, Math.max(0.0, high - YamiClock.NECK * body.m_20206_()), 0.0);
        Vec3 off = want.m_82546_(body.m_20318_(partial)).m_82490_(Math.min(1.0, age / 3.0));
        if (off.m_82556_() < 9.0) {
            event.getPoseStack().m_85837_(off.f_82479_, off.f_82480_, off.f_82481_);
        }
    }

    // ------------------------------------------------------------------------------------------------------ sunk into it

    private static boolean sunk(int id, float partial) {
        Eater e = EATERS.isEmpty() ? null : EATERS.get(id);
        return e != null && e.under >= 0 && clock - e.under + partial >= YamiClock.SINKS;
    }

    @SubscribeEvent
    public static void hide(RenderPlayerEvent.Pre event) {
        if (sunk(event.getEntity().m_19879_(), event.getPartialTick())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void hideHand(RenderHandEvent event) {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (self != null && sunk(self.m_19879_(), event.getPartialTick())) {
            event.setCanceled(true);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the black hand

    /** The stolen tremor's clips the darkness has a part in: the arm that hauls somebody in, and both hands shown. */
    private static final Set<String> BOTH = Set.of("yami_quake_haul", "yami_quake_idle", "yami_quake_shown");

    /** Whether {@code clip} is a blow of the tremor, or the making of one: nothing of the darkness is seen in it. */
    private static boolean quakes(String clip) {
        return clip.startsWith("yami_quake_") && !BOTH.contains(clip);
    }

    /** How thick the black lies on {@code player}'s hand now (0: none): through each of the fruit's clips, thinning away as it ends. */
    private static double black(Player player, float partial) {
        String clip = FirstPersonLight.playing(player);
        if (clip == null || !clip.startsWith(CLIPS) || CLEAN.contains(clip) || quakes(clip) || sunk(player.m_19879_(), partial) || TremorFilm.hidden(player.m_19879_(), partial)) {
            return 0.0;
        }
        double left = StylePoser.length(clip) - FirstPersonLight.into(player, partial);
        return left <= 0.0 ? 0.0 : BARE + (GLOVE - BARE) * Math.min(1.0, left / 4.0);
    }

    /** How far up the forearm it has climbed: as far as the Hoard is full, all the way awake. */
    private static double climbs(Eater e) {
        return e == null ? 0.0 : e.awake() ? 1.0 : Math.min(1.0, e.seen / Hoard.FULL);
    }

    private static void gloves(Player player, Eater e, Vec3 cam, float partial, double time) {
        double thick = black(player, partial);
        if (thick <= 0.0 || firstPerson(player.m_19879_())) {
            return;
        }
        for (int part = StyleRig.RIGHT_ARM; part <= (e.awake() && !e.tremor ? StyleRig.LEFT_ARM : StyleRig.RIGHT_ARM); part++) {
            Vec3 elbow = FirstPersonLight.arm(player, part, 0.5, CLIPS, partial);
            Vec3 fist = FirstPersonLight.arm(player, part, 0.96, CLIPS, partial);
            Vec3 over = FirstPersonLight.arm(player, part, 4.0, 0.96, CLIPS, partial);
            if (elbow == null || fist == null || over == null) {
                return;
            }
            Vec3 off = TremorFilm.off(player.m_19879_(), partial); // (in a scene a body is drawn where the scene has it)
            elbow = elbow.m_82549_(off);
            fist = fist.m_82549_(off);
            over = over.m_82549_(off);
            DarkArt.glove(SINK, elbow.f_82479_ - cam.f_82479_, elbow.f_82480_ - cam.f_82480_, elbow.f_82481_ - cam.f_82481_, fist.f_82479_ - cam.f_82479_,
                fist.f_82480_ - cam.f_82480_, fist.f_82481_ - cam.f_82481_, over.f_82479_ - fist.f_82479_, over.f_82480_ - fist.f_82480_,
                over.f_82481_ - fist.f_82481_, thick, climbs(e), time, player.m_19879_() * 7 + part);
        }
    }

    /** client/HandPass: whether the local player's own hand is black. */
    public static boolean handWanted(int id) {
        return !EATERS.isEmpty() && EATERS.containsKey(id) && entity(id) instanceof Player player
            && (black(player, 0.0F) > 0.0 || TremorFx.held(id, 0.0F) != null);
    }

    /** The side of the game's own first-person hand, in the view (LightArt.FIRST_PERSON_GRIP's turns up to the fist). */
    private static final double[] ACROSS = across();

    private static double[] across() {
        double[] m = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
        for (int i = 0; i < LightArt.FIRST_PERSON_GRIP.length - 2; i++) {
            m = LightArt.step(m, LightArt.FIRST_PERSON_GRIP[i]);
        }
        return new double[] {m[0], m[4], m[8]};
    }

    /** client/HandPass: the black on one's own hand, in the hand's own pass, after the arm. */
    public static void handPass(Matrix4f matrix, MultiBufferSource.BufferSource buffers, int id, float partial) {
        if (!handWanted(id) || !(entity(id) instanceof Player player)) {
            return;
        }
        Eater e = EATERS.get(id);
        RenderType type = RenderType.m_234338_(PICTURE);
        SINK.matrix = matrix;
        SINK.buffer = buffers.m_6299_(type);
        try {
            double time = clock + partial;
            double black = black(player, partial);
            double thick = Math.max(BARE, black);
            OwnArms.Seen arms = ArmsPass.shown();
            if (arms != null) { // both arms are drawn: the black on the one, the quake on the other
                TremorFx.own(SINK, arms, id, black > 0.0 ? thick : 0.0, climbs(e), partial, time);
            } else if (black > 0.0) {
                double[] fist = LightArt.firstPersonFingertip(-0.05);
                double[] elbow = LightArt.firstPersonFingertip(-0.4);
                DarkArt.glove(SINK, elbow[0], elbow[1], elbow[2], fist[0], fist[1], fist[2], ACROSS[0], ACROSS[1], ACROSS[2], thick, climbs(e), false, time, id * 7 + 2);
            }
        } finally {
            SINK.buffer = null;
            buffers.m_109912_(type);
            TremorFx.haki(null, matrix, buffers, partial);
            DarkPass.shades(matrix, buffers, false);
            TremorPass.SINK.lay(matrix, buffers, false);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the drawing

    static final class Writer implements Ink {
        VertexConsumer buffer;
        Matrix4f matrix;

        @Override
        public void soft(double[] xyz, float[] uv, double alpha) {
            DarkPass.keep(xyz, uv, alpha);
        }

        @Override
        public void quad(double[] xyz, float[] uv, double alpha) {
            float there = (float) Math.max(0.0, Math.min(1.0, alpha));
            if (there < 0.004F) {
                return;
            }
            for (int k = 0; k < 4; k++) {
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2]).m_85950_(1.0F, 1.0F, 1.0F, there)
                    .m_7421_(uv[k * 2], uv[k * 2 + 1]).m_86008_(OverlayTexture.f_118083_).m_85969_(0xF000F0).m_5601_(0.0F, 1.0F, 0.0F).m_5752_();
            }
        }
    }

    private static final Writer SINK = new Writer();

    private static boolean idle() {
        return SPOTS.isEmpty() && EATERS.isEmpty() && HELD.isEmpty() && DarkBlocks.empty() && TremorFx.idle();
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || idle()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        if (!DarkBlocks.empty()) {
            try {
                DarkBlocks.draw(event.getPoseStack(), buffers, minecraft.m_91289_(), cam, clock, partial);
            } catch (RuntimeException failure) {
                Guard.failed(failure, "YamiFx.blocks");
                DarkBlocks.clear();
            }
            buffers.m_109911_();
        }
        try {
            TremorFx.ground(event.getPoseStack(), buffers, minecraft.m_91289_(), cam, partial);
        } catch (RuntimeException failure) {
            Guard.failed(failure, "YamiFx.ground");
            TremorFx.clear();
        }
        try {
            TremorFilm.cloth(event.getPoseStack().m_85850_().m_252922_(), buffers, cam, partial);
        } catch (RuntimeException failure) {
            Guard.failed(failure, "YamiFx.cloth");
            TremorFilm.clear();
        }
        RenderType type = DarkPass.INK;
        SINK.matrix = event.getPoseStack().m_85850_().m_252922_();
        SINK.buffer = buffers.m_6299_(type);
        try {
            draw(level, cam, partial);
        } catch (RuntimeException failure) {
            Guard.failed(failure, "YamiFx.stage");
            DarkPass.forget();
            clear();
        }
        SINK.buffer = null;
        buffers.m_109912_(type);
        TremorFx.haki(event.getPoseStack(), SINK.matrix, buffers, partial);
        DarkPass.shades(SINK.matrix, buffers, true);
        TremorPass.SINK.lay(SINK.matrix, buffers, true);
    }

    private static void draw(ClientLevel level, Vec3 cam, float partial) {
        double time = clock + partial;
        for (Spot s : SPOTS) {
            if (s.at.m_82557_(cam) < FAR * FAR) {
                spot(level, s, cam, partial, time);
            }
        }
        for (Map.Entry<Integer, Held> h : HELD.entrySet()) {
            held(h.getKey(), h.getValue(), cam, partial, time);
        }
        for (Map.Entry<Integer, Eater> e : EATERS.entrySet()) {
            if (level.m_6815_(e.getKey()) instanceof Player player && player.m_20182_().m_82557_(cam) < FAR * FAR) {
                eater(player, e.getValue(), cam, partial, time);
            }
        }
        TremorFx.draw(level, SINK, SINK.matrix, cam, partial, time);
    }

    private static void spot(ClientLevel level, Spot s, Vec3 cam, float partial, double time) {
        double age = clock - s.born + partial;
        double x = s.at.f_82479_ - cam.f_82479_;
        double y = s.at.f_82480_ - cam.f_82480_;
        double z = s.at.f_82481_ - cam.f_82481_;
        double floor = s.floor - cam.f_82480_;
        int seed = s.id * 97 + s.user;
        if (s.ground != null) {
            s.ground.shown(partial);
        }
        switch (s.kind) {
            case YamiClock.HOLD -> {
                Vec3 hand = entity(s.user) instanceof Player user ? hand(user, partial) : s.at;
                DarkMoves.reach(SINK, hand.f_82479_ - cam.f_82479_, hand.f_82480_ - cam.f_82480_, hand.f_82481_ - cam.f_82481_, s.way.f_82479_ - cam.f_82479_,
                    s.way.f_82480_ - cam.f_82480_, s.way.f_82481_ - cam.f_82481_, age, time, seed);
            }
            case YamiClock.KICKED -> {
                double l = Math.max(1.0E-6, s.way.m_82553_());
                if (age < DarkMoves.THROUGH_LIFE) {
                    DarkMoves.through(SINK, x, y, z, s.way.f_82479_ / l, s.way.f_82480_ / l, s.way.f_82481_ / l, 1.9 * s.size, age + 1.0, floor, time, seed);
                }
                Entity body = s.id == 0 ? null : level.m_6815_(s.id);
                if (body != null && !firstPerson(s.id)) {
                    Vec3 p = body.m_20318_(partial);
                    Vec3 v = body.m_20318_(1.0F).m_82546_(body.m_20318_(0.0F));
                    DarkMoves.kicked(SINK, p.f_82479_ - cam.f_82479_, p.f_82480_ + body.m_20206_() * 0.45 - cam.f_82480_, p.f_82481_ - cam.f_82481_, v.f_82479_, v.f_82480_,
                        v.f_82481_, body.m_20205_(), age, Math.max(1, s.ticks), time, seed + 9);
                }
            }
            case YamiClock.EAT, YamiClock.GULP -> {
                Eater e = EATERS.get(s.user);
                Vec3 to = e != null && e.vortex >= 0 && entity(s.user) instanceof Player user ? hand(user, partial) : s.way;
                double size = s.kind == YamiClock.GULP ? Math.max(0.5, Math.min(2.8, s.size)) : 0.35 + 0.15 * Math.min(1.0, s.size);
                DarkMoves.gulp(SINK, x, y, z, to.f_82479_ - cam.f_82479_, to.f_82480_ - cam.f_82480_, to.f_82481_ - cam.f_82481_, size, age, time, seed);
            }
            case YamiClock.BURST -> DarkMoves.burst(SINK, x, y, z, s.way.f_82479_, s.way.f_82480_, s.way.f_82481_, s.size, age, floor, time, seed);
            case YamiClock.PIT -> DarkMoves.pit(SINK, x, y, z, s.size, age, s.ticks, time, seed, s.ground);
            case YamiClock.SPREAD -> {
                double shut = Math.min(1.0, s.since(clock + partial) / YamiClock.SPREAD_SHUTS);
                double grown = s.ended < 0 ? age : s.ended - s.born;
                DarkMoves.spread(SINK, x, y, z, YamiClock.spread(grown, s.size), shut, time, seed, s.ground);
            }
            case YamiClock.TORRENT -> {
                double flown = Math.min(age, s.ended < 0 ? s.ticks + 1.0 : s.ended - s.born);
                Vec3 head = s.ended >= 0 && s.end != null ? s.end : s.at.m_82549_(s.way.m_82490_(flown));
                double speed = Math.max(1.0E-6, s.way.m_82553_());
                double gone = s.at.m_82554_(head);
                double body = Math.min(gone, DarkMoves.TORRENT_BODY) * (1.0 - Math.min(1.0, s.since(clock + partial) / 6.0));
                body = firstPerson(s.user) ? OwnView.trails(body, head.m_82554_(cam)) : body;
                DarkMoves.torrent(SINK, head.f_82479_ - cam.f_82479_, head.f_82480_ - cam.f_82480_, head.f_82481_ - cam.f_82481_, s.way.f_82479_ / speed,
                    s.way.f_82480_ / speed, s.way.f_82481_ / speed, s.size, body, floor, time, seed);
            }
            case YamiClock.MASS -> {
                DarkMoves.mass(SINK, x, y, z, s.way.f_82479_, s.way.f_82480_, s.way.f_82481_, s.size, age, s.ticks, time, seed);
                if (age >= s.ticks) {
                    DarkMoves.burst(SINK, x, y + 0.5, z, 0.0, 1.0, 0.0, s.size, age - s.ticks, floor, time, seed + 50);
                }
            }
            case YamiClock.RISE -> DarkMoves.rise(SINK, x, floor, z, s.size, age, time, seed, s.ground);
            case YamiClock.SPHERE -> {
                double speed = Math.max(1.0E-6, s.way.m_82553_());
                double gone = Math.min(age, s.ticks);
                DarkMoves.ball(SINK, x + s.way.f_82479_ * gone, y + s.way.f_82480_ * gone, z + s.way.f_82481_ * gone, s.way.f_82479_ / speed, s.way.f_82480_ / speed,
                    s.way.f_82481_ / speed, s.size, gone * speed, floor, time, seed);
            }
            case YamiClock.HANG -> DarkMoves.hang(SINK, x, y, z, s.ended < 0 ? Math.min(age, s.ticks - 1.0) : s.ticks + s.since(clock + partial), s.ticks, s.size, floor,
                time, seed);
            case YamiClock.NOVA -> DarkMoves.nova(SINK, x, y, z, s.size, age, floor, time, seed);
            case YamiClock.WORLD -> DarkMoves.world(SINK, x, y, z, s.size, age, s.ended < 0 ? -1.0 : s.ended - s.born, time, seed, s.ground);
            default -> {
            }
        }
    }

    /** Where {@code player}'s right hand is: on the clip's own pose, before the eye in their own first person. */
    static Vec3 hand(Player player, float partial) {
        if (firstPerson(player.m_19879_())) {
            return before(player, partial, OwnView.HAND);
        }
        Vec3 hand = FirstPersonLight.arm(player, StyleRig.RIGHT_ARM, 0.96, CLIPS, partial);
        return hand != null ? hand : player.m_20318_(partial).m_82520_(0.0, player.m_20206_() * 0.65, 0.0).m_82549_(player.m_20252_(partial).m_82490_(0.6));
    }

    /** A place before {@code player}'s eye: so far ahead, to its right and up. */
    static Vec3 before(Player player, float partial, double[] place) {
        Vec3 look = player.m_20252_(partial);
        Vec3 side = look.m_82537_(new Vec3(0.0, 1.0, 0.0));
        side = side.m_82556_() < 1.0E-6 ? new Vec3(-1.0, 0.0, 0.0) : side.m_82541_();
        Vec3 over = side.m_82537_(look);
        return player.m_20299_(partial).m_82549_(look.m_82490_(place[0])).m_82549_(side.m_82490_(place[1])).m_82549_(over.m_82490_(place[2]));
    }

    private static void held(int id, Held h, Vec3 cam, float partial, double time) {
        if (!(entity(id) instanceof LivingEntity body) || !(entity(h.user) instanceof Player user)) {
            return;
        }
        double age = clock - h.since + partial;
        int seed = id * 31 + h.user;
        Vec3 feet = body.m_20318_(partial);
        double bx = feet.f_82479_ - cam.f_82479_;
        double by = feet.f_82480_ - cam.f_82480_;
        double bz = feet.f_82481_ - cam.f_82481_;
        if (!h.neck) {
            Vec3 hand = hand(user, partial);
            double hx = hand.f_82479_ - cam.f_82479_;
            double hy = hand.f_82480_ - cam.f_82480_;
            double hz = hand.f_82481_ - cam.f_82481_;
            if (age < 2.0) {
                DarkMoves.reach(SINK, hx, hy, hz, bx, by + body.m_20206_() * 0.6, bz, age, time, seed);
            } else if (!firstPerson(id)) {
                DarkMoves.held(SINK, hx, hy, hz, bx, by, bz, body.m_20206_(), body.m_20205_(), Math.min(1.0, (age - 1.0) / 8.0), time, seed);
            }
            return;
        }
        if (!h.first) {
            if (!firstPerson(id)) {
                DarkMoves.wound(SINK, bx, by, bz, body.m_20206_(), body.m_20205_(), Math.min(1.0, age / 6.0), time, seed);
            }
            return;
        }
        if (firstPerson(h.user)) {
            return; // in the eater's own eyes the hand alone: smoke so near would hide the face
        }
        Vec3 elbow = FirstPersonLight.arm(user, StyleRig.RIGHT_ARM, 0.5, CLIPS, partial);
        Vec3 fist = FirstPersonLight.arm(user, StyleRig.RIGHT_ARM, 0.96, CLIPS, partial);
        if (elbow != null && fist != null) {
            DarkMoves.necked(SINK, elbow.f_82479_ - cam.f_82479_, elbow.f_82480_ - cam.f_82480_, elbow.f_82481_ - cam.f_82481_, fist.f_82479_ - cam.f_82479_,
                fist.f_82480_ - cam.f_82480_, fist.f_82481_ - cam.f_82481_, Math.min(1.0, (age + 1.0) / 5.0), time, seed);
        }
    }

    private static void eater(Player player, Eater e, Vec3 cam, float partial, double time) {
        int id = player.m_19879_();
        boolean own = firstPerson(id);
        gloves(player, e, cam, partial, time);
        Vec3 feet = player.m_20318_(partial);
        double x = feet.f_82479_ - cam.f_82479_;
        double y = feet.f_82480_ - cam.f_82480_;
        double z = feet.f_82481_ - cam.f_82481_;
        double floor = e.floor - cam.f_82480_;
        int seed = id * 13 + 5;
        Underfoot under = e.ground == null ? null : e.ground.about(feet.f_82479_, e.floor, feet.f_82481_);
        if (e.awake >= 0) {
            double rise = Math.max(0.0, Math.min(1.0, (clock - e.awake + partial - 13.0) / 11.0));
            double left = e.slept < 0 ? 1.0 : Math.max(0.0, 1.0 - (clock - e.slept + partial) / 14.0);
            double stands = e.stood + (e.stands - e.stood) * partial;
            if (!sunk(id, partial)) {
                DarkMoves.awake(SINK, x, floor, z, rise * rise * (3.0 - 2.0 * rise) * left * stands, time, seed, under);
            }
        }
        if (e.under >= 0) {
            DarkMoves.under(SINK, x, floor, z, clock - e.under + partial, time, seed + 1, under);
        }
        if (e.vortex >= 0) {
            double t = clock - e.vortex + partial;
            double open = Math.min(1.0, t / 9.0) * (e.shut < 0 ? 1.0 : Math.max(0.0, 1.0 - (clock - e.shut + partial) / 4.0));
            Vec3 look = player.m_20252_(partial);
            Vec3 at = own ? before(player, partial, OwnView.VORTEX) : hand(player, partial).m_82549_(look.m_82490_(0.25));
            DarkMoves.vortex(SINK, at.f_82479_ - cam.f_82479_, at.f_82480_ - cam.f_82480_, at.f_82481_ - cam.f_82481_, look.f_82479_, look.f_82480_, look.f_82481_,
                (own ? OwnView.VORTEX_SIZE : YamiClock.MOUTH_SIZE) * (1.0 + 0.45 * e.swell), open, 9.0, floor, time, seed + 2);
        }
        if (e.call >= 0) {
            Vec3 at = own ? feet.m_82520_(0.0, OwnView.CALL_HIGH, 0.0) : hand(player, partial);
            DarkMoves.call(SINK, at.f_82479_ - cam.f_82479_, at.f_82480_ - cam.f_82480_, at.f_82481_ - cam.f_82481_, e.called, clock - e.call + partial, floor, time, seed + 3);
        }
        if (e.press >= 0) {
            Vec3 right = own ? null : FirstPersonLight.arm(player, StyleRig.RIGHT_ARM, 0.96, CLIPS, partial);
            Vec3 left = own ? null : FirstPersonLight.arm(player, StyleRig.LEFT_ARM, 0.96, CLIPS, partial);
            Vec3 at = right == null || left == null ? before(player, partial, OwnView.BALL)
                : right.m_82549_(left).m_82490_(0.5).m_82549_(player.m_20252_(partial).m_82490_(0.3)).m_82520_(0.0, 0.1, 0.0);
            DarkMoves.pressed(SINK, at.f_82479_ - cam.f_82479_, at.f_82480_ - cam.f_82480_, at.f_82481_ - cam.f_82481_, clock - e.press + partial, e.pressed, floor, time,
                seed + 6);
        }
    }

    // ------------------------------------------------------------------------------------------------------ gone

    static void clear() {
        SPOTS.clear();
        EATERS.clear();
        HELD.clear();
        DarkBlocks.clear();
        TremorFx.clear();
        MireFx.clear();
        Mouths.clear(true);
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }
}
