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

import com.hexhaki.piece.client.FirstPersonLight;
import com.hexhaki.piece.client.dragon.DragonCamera;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.style.StyleRig;
import com.hexhaki.piece.yami.Blanket;
import com.hexhaki.piece.yami.DarkMoves;
import com.hexhaki.piece.yami.Ink;
import com.hexhaki.piece.yami.TremorArt;
import com.hexhaki.piece.yami.TremorClock;
import com.hexhaki.piece.yami.TremorScenes;
import com.hexhaki.piece.yami.TremorSky;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The three scenes of the stolen tremor on every client ({@link TremorScenes} has their beats and cameras): the theft under the cloth, the full
 * charge of Black Quake, and World's End ({@link TremorSky}), which takes whoever does it up into the sky and down again. Everybody near sees the scene where it happens; whoever is in it (the thief and the robbed; the one who strikes,
 * and until the blow is through those it holds) sees it filmed, in the third person, with their keys and their look held and their own bars
 * put away.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class TremorFilm {
    private static final ResourceLocation WEAVE = ResourceLocation.m_214293_("hexhaki", Blanket.PICTURE);
    /** Whoever the blow holds sees the film until it has thrown them this long. */
    private static final int THROWN = 20;
    private static final double SEEN = 160.0;
    /** How high each black bar is (of the screen), and how long they take. */
    private static final double BAR = 0.105;
    private static final double BARS = 8.0;
    private static final String OVERLAY = "hexpiece_film";

    private static final class Run {
        final boolean theft;
        /** World's End: how far ahead the place is, how far over where it began, and how high it goes. */
        final boolean sky;
        final double far;
        final double deep;
        final double high;
        /** The ship whose deck they leave (0: none), and whether they are back at it; where they come down: the place, or the spot on a ship's deck. */
        final int deck;
        boolean back;
        Vec3 home;
        int homeShip;
        final double[] spot = new double[3];
        final boolean grounded;
        /** How far off where it began they were as they left the ground. */
        Vec3 slip;
        final int user;
        final int other;
        final int seed;
        final float yaw;
        final Vec3 way;
        /** The full charge: where the fist meets the air. World's End: the place it falls on. */
        final Vec3 hit;
        final long born;
        /** The place of the scene, as it was last seen: a deck carries it. */
        Vec3 at;
        long ended = -1;
        Blanket cloth;
        com.hexhaki.piece.yami.Underfoot ground;

        Run(S2CUoFx m, boolean theft, Vec3 at, Vec3 way) {
            this.theft = theft;
            this.sky = m.kind() == TremorClock.SKY;
            this.far = this.sky ? Math.hypot(m.ax(), m.az()) : 0.0;
            this.deep = this.sky ? m.ay() : 0.0;
            this.high = m.size();
            this.deck = this.sky ? m.ticks() : 0;
            this.grounded = this.sky && YamiFx.floor(at.m_82520_(0.0, 0.2, 0.0), 1.5) > at.f_82480_ - 1.0;
            this.user = m.user();
            this.other = theft ? m.id() : 0;
            this.seed = theft ? m.user() * 7 + 11 : m.id();
            this.way = way;
            this.yaw = theft ? m.bx() : (float) Math.toDegrees(Math.atan2(-way.f_82479_, way.f_82481_));
            this.hit = this.sky ? at.m_82520_(m.ax(), m.ay(), m.az()) : at.m_82520_(m.bx(), m.by(), m.bz());
            this.at = at;
            this.born = YamiFx.clock() - (theft ? m.ticks() : 0);
        }

        double age(double partial) {
            return YamiFx.clock() - this.born + partial;
        }

        int over() {
            return this.theft ? TremorScenes.OVER : this.sky ? Math.max(TremorScenes.END_OVER, TremorScenes.END_BREAKS + TremorSky.FALLS) : TremorScenes.BREAK + TremorArt.RUINS;
        }

        /** How long whoever does it is in it, and on which tick all of it breaks. */
        int lasts() {
            return this.theft ? TremorScenes.OVER : this.sky ? TremorScenes.END_OVER : TremorScenes.RUIN_OVER;
        }

        int breaks() {
            return this.sky ? TremorScenes.END_BREAKS : TremorScenes.BREAK;
        }
    }

    private static final Map<Integer, Run> RUNS = new HashMap<>();
    /** Who is held by whose blow. */
    private static final Map<Integer, Integer> HELD = new HashMap<>();
    private static CameraType saved;
    private static final double[] SHOT = new double[7];
    private static final double[] TURNED = new double[3];

    private TremorFilm() {
    }

    static boolean idle() {
        return RUNS.isEmpty();
    }

    static void clear() {
        RUNS.clear();
        HELD.clear();
        restore();
    }

    // ------------------------------------------------------------------------------------------------------ what the server says

    static void accept(S2CUoFx m, Vec3 at, Vec3 way) {
        switch (m.kind()) {
            case TremorClock.THEFT -> {
                Run run = new Run(m, true, at, way);
                run.cloth = new Blanket(lies(run));
                run.ground = DarkGround.round(YamiFx.level(), at, 4.5);
                RUNS.put(run.user, run);
            }
            case TremorClock.RUIN -> RUNS.put(m.user(), new Run(m, false, at, way));
            case TremorClock.SKY -> RUNS.put(m.user(), new Run(m, false, at, new Vec3(m.bx(), 0.0, m.bz())));
            case TremorClock.SKY_HOME -> {
                Run run = RUNS.get(m.user());
                if (run != null && run.sky) {
                    run.home = at;
                    run.homeShip = m.ticks();
                    run.spot[0] = m.ax();
                    run.spot[1] = m.ay();
                    run.spot[2] = m.az();
                }
            }
            case TremorClock.RUIN_IN -> HELD.put(m.id(), m.user());
            case TremorClock.THEFT_OFF, TremorClock.RUIN_OFF -> {
                Run run = RUNS.get(m.user());
                if (run == null) {
                    return;
                }
                if (run.theft || run.age(0.0) < run.breaks()) {
                    RUNS.remove(m.user());
                } else {
                    run.ended = YamiFx.clock(); // the air goes on breaking; nobody is held by it
                }
                HELD.values().removeIf(by -> by == m.user());
            }
            default -> {
            }
        }
    }

    /** How high the ground is about the scene, off its middle: a deck is flat. */
    private static Blanket.Ground lies(Run run) {
        ClientLevel level = YamiFx.level();
        Entity robbed = YamiFx.entity(run.other);
        if (level == null || robbed != null && Decks.onShip(robbed)) {
            return (x, z) -> 0.0;
        }
        Vec3 at = run.at;
        float yaw = run.yaw;
        return (x, z) -> {
            double[] out = new double[3];
            TremorScenes.turned(yaw, x, 0.0, z, out);
            Vec3 from = at.m_82520_(out[0], 1.4, out[2]);
            BlockHitResult down = level.m_45547_(new ClipContext(from, from.m_82520_(0.0, -5.0, 0.0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null));
            return down.m_6662_() == HitResult.Type.BLOCK ? down.m_82450_().f_82480_ - at.f_82480_ : -3.5;
        };
    }

    // ------------------------------------------------------------------------------------------------------ who is in it

    /** The scene {@code id}'s own view is in now, or null. */
    private static Run of(int id, double partial) {
        if (RUNS.isEmpty()) {
            return null;
        }
        for (Run run : RUNS.values()) {
            double t = run.age(partial);
            if (run.theft ? run.user == id || run.other == id : run.user == id && run.ended < 0 && t < run.lasts()) {
                return t < run.lasts() ? run : null;
            }
        }
        Integer by = HELD.get(id);
        Run run = by == null ? null : RUNS.get(by);
        return run != null && !run.theft && run.ended < 0 && run.age(partial) < run.breaks() + THROWN ? run : null;
    }

    private static Run own(double partial) {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        Run run = self == null ? null : of(self.m_19879_(), partial);
        if (run != null && run.theft && self.m_19879_() == run.other && run.age(partial) > TremorScenes.DIES && self.m_6084_() && self.m_20182_().m_82557_(run.at) > 36.0) {
            return null; // back from the dead already, somewhere else
        }
        return run;
    }

    /** Whether the local player's own body is in a scene (its keys and its look held: client/BodyLock). */
    public static boolean holds() {
        return own(0.0) != null;
    }

    /** Where the full charge has the local player hanging in the air; null once the air has broken, and in every other scene. */
    static Vec3 holdsAt() {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        Run run = self == null ? null : RUNS.get(self.m_19879_());
        double age = run == null ? 0.0 : run.age(0.0);
        return run == null || run.theft || run.sky || run.ended >= 0 || age >= TremorScenes.BREAK + 8 ? null : run.at.m_82520_(0.0, TremorClock.bobs(age), 0.0);
    }

    /** Whether World's End has {@code id} up in the sky, or on the way there or back. */
    static boolean flying(int id) {
        Run run = RUNS.isEmpty() ? null : RUNS.get(id);
        return run != null && run.sky && run.ended < 0;
    }

    /**
     * Where World's End has the local player after the tick to come ({@link TremorScenes#fallen}), from where they really left the ground (a deck
     * goes on under them while they crouch); once the ground has given under the blow, down to the bottom of it; null: where they are.
     */
    static Vec3 flies(LocalPlayer self) {
        if (!flying(self.m_19879_())) {
            return null;
        }
        Run run = RUNS.get(self.m_19879_());
        double t = run.age(0.0) + 1.0;
        if (t <= TremorScenes.END_LEAPS) {
            return null;
        }
        if (t > TremorScenes.END_LANDS) { // (whatever is under them by now, they come down on it as gently)
            return self.m_20096_() || self.m_20069_() ? null : self.m_20182_().m_82520_(0.0, -0.3, 0.0);
        }
        if (run.slip == null) {
            run.slip = self.m_20182_().m_82546_(run.at);
        }
        double[] at = new double[3];
        TremorScenes.fallen(t, run.far, run.high, run.deep, home(run), at);
        double left = Math.max(0.0, 1.0 - (t - TremorScenes.END_LEAPS) / (TremorScenes.END_TOP - TremorScenes.END_LEAPS));
        return place(run, at[0], at[1], at[2], 0.0F).m_82549_(run.slip.m_82490_(left));
    }

    /** Where {@code run}'s user comes down, in the scene's own frame: on a deck, as the ship lies now; null: nobody knows yet. */
    private static double[] home(Run run) {
        if (run.home == null) {
            return null;
        }
        com.hexhaki.piece.fleet.FleetShip ship = run.homeShip == 0 ? null : Decks.ship(YamiFx.level(), run.homeShip);
        if (ship != null && ship.solid()) {
            double[] w = new double[3];
            ship.frame.toWorld(run.spot[0], run.spot[1], run.spot[2], w);
            run.home = new Vec3(w[0], w[1], w[2]);
        }
        double[] out = new double[3];
        Vec3 off = run.home.m_82546_(run.at);
        TremorScenes.turned(-run.yaw, off.f_82479_, off.f_82480_, off.f_82481_, out);
        return out;
    }

    /** The ship World's End takes the local player through (server/TremorMoves.End has the same rule): up from her deck, and down until it is right under them; -1: none. */
    static int passes(LocalPlayer self) {
        Run run = flying(self.m_19879_()) ? RUNS.get(self.m_19879_()) : null;
        if (run == null || run.deck == 0 || run.back || run.age(0.0) + 1.0 < TremorScenes.END_LEAPS) {
            return -1;
        }
        if (run.age(0.0) > TremorScenes.END_FLOATS && run.home != null) {
            home(run);
            run.back = self.m_20186_() < run.home.f_82480_ + TremorClock.ALIGHTS || run.age(0.0) >= TremorScenes.END_LANDS;
        }
        return run.back ? -1 : run.deck;
    }

    /** Where {@code run}'s user is now, in the scene's own frame. */
    private static double[] body(Run run, float partial) {
        Entity user = YamiFx.entity(run.user);
        double[] out = new double[3];
        if (user == null) {
            TremorScenes.fallen(run.age(partial), run.far, run.high, run.deep, home(run), out);
        } else {
            Vec3 off = user.m_20318_(partial).m_82546_(run.at);
            TremorScenes.turned(-run.yaw, off.f_82479_, off.f_82480_, off.f_82481_, out);
        }
        return out;
    }

    /** How {@code body}, one of the sea's people, stands while the tremor is taken out of it; null: it is not. */
    public static float[][] robbed(LivingEntity body, float partial) {
        Run run = of(body.m_19879_(), partial);
        return run == null || !run.theft || run.other != body.m_19879_() ? null : com.hexhaki.piece.client.npc.StylePoser.sample("yami_robbed", (float) Math.max(0.0, run.age(partial)));
    }

    /** Whether {@code id} is under the cloth now. */
    static boolean hidden(int id, double partial) {
        for (Run run : RUNS.values()) {
            if (run.theft && (run.user == id || run.other == id) && TremorScenes.covered(run.age(partial))) {
                return true;
            }
        }
        return false;
    }

    /** How far from where it stands a scene has the body {@code id}: the thief comes up further off, and steps in under the cloth. */
    static Vec3 off(int id, float partial) {
        Run run = RUNS.isEmpty() ? null : RUNS.get(id);
        if (run == null || !run.theft || !(YamiFx.entity(id) instanceof LivingEntity thief)) {
            return Vec3.f_82478_;
        }
        return place(run, 0.0, 0.0, TremorScenes.thief(run.age(partial)), partial).m_82546_(thief.m_20318_(partial));
    }

    /** A place of the scene's own frame in the world. */
    private static Vec3 place(Run run, double x, double y, double z, float partial) {
        Vec3 at = run.at;
        if (run.theft && YamiFx.entity(run.other) instanceof LivingEntity robbed && robbed.m_20182_().m_82557_(run.at) < 9.0) {
            at = robbed.m_20318_(partial);
        }
        TremorScenes.turned(run.yaw, x, y, z, TURNED);
        return at.m_82520_(TURNED[0], TURNED[1], TURNED[2]);
    }

    /** How brightly the eyes of {@code id} burn in a scene (0 to 1); below 0: it is in none. */
    static double eyes(int id, float partial) {
        Run run = RUNS.isEmpty() ? null : RUNS.get(id);
        if (run == null || run.ended >= 0) {
            return -1.0;
        }
        double t = run.age(partial);
        if (run.theft) {
            return t < 24.0 ? 0.7 * Math.min(1.0, t / 8.0) : t < TremorScenes.OFF ? 0.0 : Math.min(1.0, (t - TremorScenes.OFF) / 5.0) * Math.max(0.0, Math.min(1.0, (TremorScenes.OVER - t) / 10.0));
        }
        if (t >= run.lasts()) {
            return -1.0;
        }
        if (run.sky) {
            return Math.min(1.0, 0.45 + Math.max(0.0, t - TremorScenes.END_TOP) * 0.05) * Math.min(1.0, t / 6.0) * Math.max(0.0, Math.min(1.0, (TremorScenes.END_OVER - t) / 8.0));
        }
        return t < TremorScenes.FACE ? 0.35 * Math.min(1.0, t / 6.0) : Math.min(1.0, 0.35 + (t - TremorScenes.FACE) * 0.22) * Math.max(0.0, Math.min(1.0, (TremorScenes.RUIN_OVER - t) / 8.0));
    }

    /** How dark the theft makes the day for somebody at {@code eye} (0 to 1). */
    static double dark(Vec3 eye, double partial) {
        double dark = 0.0;
        for (Run run : RUNS.values()) {
            if (run.theft) { // (a blow of the quake leaves the day as it is)
                dark = Math.max(dark, Math.max(0.0, Math.min(1.0, (70.0 - run.at.m_82554_(eye)) / 40.0)) * TremorScenes.dusk(run.age(partial)));
            }
        }
        return dark;
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    static void tick() {
        Minecraft minecraft = Minecraft.m_91087_();
        if (!RUNS.isEmpty()) {
            RUNS.values().removeIf(run -> run.age(0.0) > run.over());
            HELD.values().removeIf(by -> !RUNS.containsKey(by));
            for (Run run : RUNS.values()) {
                step(run);
            }
        }
        LocalPlayer self = minecraft.f_91074_;
        Run own = own(0.0);
        if (own == null || self == null) {
            restore();
            return;
        }
        if (own.theft || self.m_19879_() == own.user) {
            self.m_20334_(0.0, Math.min(0.0, self.m_20184_().f_82480_), 0.0);
        }
        if (saved == null) {
            saved = minecraft.f_91066_.m_92176_();
        }
        if (minecraft.f_91066_.m_92176_() != CameraType.THIRD_PERSON_BACK) {
            minecraft.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK);
        }
    }

    private static void restore() {
        if (saved != null) {
            Minecraft.m_91087_().f_91066_.m_92157_(saved);
            saved = null;
        }
    }

    private static void step(Run run) {
        double t = run.age(0.0);
        if (!run.theft) {
            if (run.ended < 0 && t < run.lasts() - 6 && YamiFx.entity(run.user) instanceof LivingEntity user) {
                square(user, run.yaw);
            }
            return;
        }
        if (YamiFx.entity(run.other) instanceof LivingEntity robbed) {
            if (robbed.m_20182_().m_82557_(run.at) < 9.0) {
                run.at = robbed.m_20182_();
            }
            if (robbed.m_6084_()) {
                square(robbed, run.yaw);
            }
        }
        if (YamiFx.entity(run.user) instanceof LivingEntity thief) {
            square(thief, run.yaw + (float) TremorScenes.facing(t));
        }
        run.cloth.to((int) t);
    }

    /** The whole body turned one way at once, its look level. */
    private static void square(LivingEntity body, float way) {
        float yaw = body.f_20885_ + (float) Math.IEEEremainder(way - body.f_20885_, 360.0);
        body.f_20883_ = yaw;
        body.f_20884_ = yaw;
        if (!(body instanceof LocalPlayer)) {
            body.f_20885_ = yaw;
            body.f_20886_ = yaw;
            body.m_146926_(0.0F);
            body.f_19860_ = 0.0F;
        }
    }

    /** One's own look, held the way the scene has the body. */
    @SubscribeEvent
    public static void frame(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START || RUNS.isEmpty()) {
            return;
        }
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        Run own = own(event.renderTickTime);
        if (own == null || !own.theft && self.m_19879_() != own.user) {
            return;
        }
        float way = own.yaw + (own.theft && self.m_19879_() == own.user ? (float) TremorScenes.facing(own.age(event.renderTickTime)) : 0.0F);
        float yaw = self.m_146908_() + (float) Math.IEEEremainder(way - self.m_146908_(), 360.0);
        self.m_146922_(yaw);
        self.f_19859_ = yaw;
        self.f_20885_ = yaw;
        self.f_20886_ = yaw;
        self.m_146926_(0.0F);
        self.f_19860_ = 0.0F;
    }

    // ------------------------------------------------------------------------------------------------------ the camera

    /** One's own camera now: where it is, and what it looks at; null for the player's own. */
    private static Vec3[] film(Entity entity, float partial) {
        Run own = own(partial);
        if (own == null || entity == null || entity != Minecraft.m_91087_().f_91074_) {
            return null;
        }
        double t = own.age(partial);
        if (own.theft) {
            TremorScenes.theft(t, SHOT);
        } else if (own.sky) {
            TremorScenes.end(t, body(own, partial), own.far, own.high, own.deep, home(own), SHOT);
        } else {
            TremorScenes.ruin(t, SHOT);
        }
        Vec3 cam = place(own, SHOT[0], SHOT[1], SHOT[2], partial);
        Vec3 aim = place(own, SHOT[3], SHOT[4], SHOT[5], partial);
        return new Vec3[] {DragonCamera.shot(entity, aim, cam), aim};
    }

    /** client/dragon/DragonCamera: one's own camera through the scene, or null. */
    public static Vec3 camera(Entity entity, float partial) {
        Vec3[] shot = RUNS.isEmpty() ? null : film(entity, partial);
        return shot == null ? null : shot[0];
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void angles(ViewportEvent.ComputeCameraAngles event) {
        float partial = (float) event.getPartialTick();
        Vec3[] shot = RUNS.isEmpty() ? null : film(Minecraft.m_91087_().f_91074_, partial);
        if (shot == null) {
            return;
        }
        Vec3 way = shot[1].m_82546_(event.getCamera().m_90583_());
        double flat = Math.sqrt(way.f_82479_ * way.f_82479_ + way.f_82481_ * way.f_82481_);
        Run own = own(partial);
        double t = own.age(partial);
        double shake = own.theft ? TremorScenes.shake(t) : own.sky ? TremorScenes.endShake(t) : TremorScenes.ruinShake(t);
        if (flat > 1.0E-4) {
            event.setYaw((float) (Math.toDegrees(Math.atan2(-way.f_82479_, way.f_82481_)) + shake * Math.sin(t * 2.3)));
        }
        event.setPitch((float) Math.max(-89.0, Math.min(89.0, -Math.toDegrees(Math.atan2(way.f_82480_, flat)) + shake * Math.cos(t * 2.9))));
        event.setRoll((float) (shake * 0.6 * Math.sin(t * 1.9 + 1.0)));
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void fov(ViewportEvent.ComputeFov event) {
        if (!RUNS.isEmpty() && event.usedConfiguredFov() && film(Minecraft.m_91087_().f_91074_, (float) event.getPartialTick()) != null) {
            event.setFOV(SHOT[6]);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hand(RenderHandEvent event) {
        if (!RUNS.isEmpty() && holds()) {
            event.setCanceled(true);
        }
    }

    /** The bars are out of the way; the chat stays. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void bars(RenderGuiOverlayEvent.Pre event) {
        if (!RUNS.isEmpty() && holds() && event.getOverlay() != VanillaGuiOverlay.CHAT_PANEL.type() && !event.getOverlay().id().m_135815_().equals(OVERLAY)) {
            event.setCanceled(true);
        }
    }

    /** The picture of a film: black over and under it. */
    private static void frame(GuiGraphics graphics, int wide, int high, float partial) {
        Run own = RUNS.isEmpty() ? null : own(partial);
        if (own == null) {
            return;
        }
        double t = own.age(partial);
        double over = own.lasts();
        double k = Math.max(0.0, Math.min(1.0, Math.min(t, over - t) / BARS));
        int bar = (int) Math.round(high * BAR * k * (2.0 - k));
        graphics.m_280509_(0, 0, wide, bar, 0xFF000000);
        graphics.m_280509_(0, high - bar, wide, high, 0xFF000000);
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class FilmFrame {
        private FilmFrame() {
        }

        @SubscribeEvent
        public static void registerFilmOverlay(RegisterGuiOverlaysEvent event) {
            event.registerBelowAll(OVERLAY, (gui, graphics, partialTick, width, height) -> frame(graphics, width, height, partialTick));
        }
    }

    // ------------------------------------------------------------------------------------------------------ the two bodies

    /** Nobody is seen under the cloth; the thief is drawn where the scene has them. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void bodies(RenderLivingEvent.Pre<?, ?> event) {
        if (RUNS.isEmpty()) {
            return;
        }
        int id = event.getEntity().m_19879_();
        float partial = event.getPartialTick();
        if (hidden(id, partial)) {
            event.setCanceled(true);
            return;
        }
        Vec3 off = off(id, partial);
        if (off.m_82556_() > 1.0E-6) {
            event.getPoseStack().m_85837_(off.f_82479_, off.f_82480_, off.f_82481_);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the drawing

    static void draw(ClientLevel level, Ink ink, TremorPass glass, Vec3 cam, float partial, double time) {
        for (Run run : RUNS.values()) {
            if (run.at.m_82557_(cam) > SEEN * SEEN || !(level.m_6815_(run.user) instanceof Player user)) {
                continue;
            }
            double t = run.age(partial);
            TremorFx.HAKI.whose(TremorFx.rim(run.user));
            if (run.theft) {
                theft(ink, glass, run, user, cam, partial, t, time);
            } else if (run.sky) {
                sky(glass, run, user, cam, partial, t, time);
            } else {
                ruin(glass, run, user, cam, partial, t, time);
            }
        }
    }

    private static void theft(Ink ink, TremorPass glass, Run run, Player thief, Vec3 cam, float partial, double t, double time) {
        Vec3 middle = place(run, 0.0, 0.0, 0.5, partial).m_82546_(cam);
        TremorArt.beneath(ink, TremorFx.HAKI, glass, middle.f_82479_, middle.f_82480_, middle.f_82481_, run.way.f_82479_, run.way.f_82481_, t, time, run.seed);
        if (t < DarkMoves.RISE_LIFE) {
            Vec3 up = place(run, 0.0, 0.0, TremorScenes.THIEF, partial);
            DarkMoves.rise(ink, up.f_82479_ - cam.f_82479_, up.f_82480_ - cam.f_82480_, up.f_82481_ - cam.f_82481_, 2.4, t, time, run.seed,
                run.ground == null ? null : run.ground.about(up.f_82479_, up.f_82480_, up.f_82481_));
        }
        double k = TremorScenes.shown(t);
        if (t < TremorScenes.OFF || k <= 0.01) {
            return;
        }
        Vec3 off = off(run.user, partial).m_82546_(cam);
        Vec3 elbow = FirstPersonLight.arm(thief, StyleRig.RIGHT_ARM, 0.5, YamiFx.CLIPS, partial);
        Vec3 right = FirstPersonLight.arm(thief, StyleRig.RIGHT_ARM, 0.96, YamiFx.CLIPS, partial);
        Vec3 left = FirstPersonLight.arm(thief, StyleRig.LEFT_ARM, TremorClock.FIST, YamiFx.CLIPS, partial);
        if (elbow != null && right != null && left != null) {
            TremorArt.plume(ink, elbow.f_82479_ + off.f_82479_, elbow.f_82480_ + off.f_82480_, elbow.f_82481_ + off.f_82481_, right.f_82479_ + off.f_82479_,
                right.f_82480_ + off.f_82480_, right.f_82481_ + off.f_82481_, 0.95 * k, time, run.seed);
            TremorArt.bubble(TremorFx.HAKI, glass, left.f_82479_ + off.f_82479_, left.f_82480_ + off.f_82480_, left.f_82481_ + off.f_82481_, TremorClock.OWNED * k, 0.55, time, run.seed);
        }
        Vec3 stands = place(run, 0.0, 1.1, TremorScenes.STANDS, partial).m_82546_(cam);
        TremorArt.sweep(glass, stands.f_82479_, stands.f_82480_, stands.f_82481_, 0.6 + (t - TremorScenes.OFF) * 0.55, 6.0, run.seed);
    }

    private static void sky(TremorPass glass, Run run, Player user, Vec3 cam, float partial, double t, double time) {
        double[] fist = TremorFx.fist(user, 1, cam, partial);
        if (fist == null) {
            Vec3 chest = user.m_20318_(partial).m_82546_(cam);
            fist = new double[] {chest.f_82479_, chest.f_82480_ + 0.7, chest.f_82481_};
        } else if (TremorScenes.taken(t) > 0.01) {
            TremorArt.bubble(TremorFx.HAKI, glass, fist[0], fist[1], fist[2], TremorScenes.taken(t), TremorScenes.cracked(t), time, run.seed);
        }
        TremorSky.draw(TremorFx.HAKI, glass, off(run.at, cam), off(run.hit, cam), fist, run.high, run.grounded, t, time, run.seed);
    }

    private static double[] off(Vec3 at, Vec3 cam) {
        return new double[] {at.f_82479_ - cam.f_82479_, at.f_82480_ - cam.f_82480_, at.f_82481_ - cam.f_82481_};
    }

    private static void ruin(TremorPass glass, Run run, Player user, Vec3 cam, float partial, double t, double time) {
        if (t < TremorScenes.PUNCH) {
            double[] left = TremorFx.fist(user, 1, cam, partial);
            if (left != null) {
                TremorArt.bubble(TremorFx.HAKI, glass, left[0], left[1], left[2], TremorScenes.pressed(t), 1.0, time, run.seed);
            }
            return;
        }
        TremorArt.ruin(TremorFx.HAKI, glass, run.hit.f_82479_ - cam.f_82479_, run.hit.f_82480_ - cam.f_82480_, run.hit.f_82481_ - cam.f_82481_, run.way.f_82479_, run.way.f_82480_,
            run.way.f_82481_, TremorScenes.CRACKED, TremorScenes.RUIN_REACH, TremorScenes.RUIN_SPEED, TremorScenes.BREAK - TremorScenes.PUNCH, t - TremorScenes.PUNCH,
            run.at.f_82480_ - cam.f_82480_, time, run.seed);
    }

    /** The cloth of every theft, in the light of where it lies and whatever breaks out beneath it. */
    static void cloth(Matrix4f matrix, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        for (Run run : RUNS.values()) {
            double t = run.age(partial);
            if (!run.theft || !run.cloth.there(t) || run.at.m_82557_(cam) > SEEN * SEEN) {
                continue;
            }
            Vec3 at = place(run, 0.0, 0.0, 0.0, partial);
            int light = LevelRenderer.m_109541_(Minecraft.m_91087_().f_91073_, BlockPos.m_274561_(at.f_82479_, at.f_82480_ + 1.0, at.f_82481_));
            int sky = light >> 20 & 15;
            int block = light >> 4 & 15;
            double c = Math.cos(Math.toRadians(run.yaw));
            double s = Math.sin(Math.toRadians(run.yaw));
            double ox = at.f_82479_ - cam.f_82479_;
            double oy = at.f_82480_ - cam.f_82480_;
            double oz = at.f_82481_ - cam.f_82481_;
            double dusk = TremorScenes.dusk(t);
            RenderType type = RenderType.m_110473_(WEAVE);
            VertexConsumer out = buffers.m_6299_(type);
            run.cloth.draw((xyz, uv, rgb, lit, alpha) -> {
                for (int k = 0; k < 4; k++) {
                    double x = xyz[k * 3];
                    double z = xyz[k * 3 + 2];
                    double night = (1.0 - 0.35 * dusk * (1.0 - lit[k])) / 255.0;
                    int here = Math.max(block, (int) Math.round(15.0 * Math.min(1.0, lit[k] * 1.4)));
                    out.m_252986_(matrix, (float) (ox + x * c - z * s), (float) (oy + xyz[k * 3 + 1]), (float) (oz + x * s + z * c))
                        .m_85950_((float) ((rgb[k] >> 16 & 255) * night), (float) ((rgb[k] >> 8 & 255) * night), (float) ((rgb[k] & 255) * night), (float) alpha)
                        .m_7421_(uv[k * 2], uv[k * 2 + 1]).m_86008_(OverlayTexture.f_118083_).m_85969_(sky << 20 | here << 4).m_5601_(0.0F, 1.0F, 0.0F).m_5752_();
                }
            }, partial, TremorScenes.light(t), Blanket.left(t));
            buffers.m_109912_(type);
        }
    }
}
