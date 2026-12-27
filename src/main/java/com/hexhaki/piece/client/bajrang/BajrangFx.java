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
package com.hexhaki.piece.client.bajrang;

import com.hexhaki.piece.bajrang.BajrangCamera;
import com.hexhaki.piece.bajrang.BajrangClock;
import com.hexhaki.piece.bajrang.BajrangGround;
import com.hexhaki.piece.bajrang.BajrangPath;
import com.hexhaki.piece.bajrang.BajrangScene;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.gomu.GomuFx;
import com.hexhaki.piece.client.render.Bulk;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gear.GearSounds;
import com.hexhaki.piece.ironfist.GalaxyKeys;
import com.hexhaki.piece.ironfist.IronSounds;
import com.hexhaki.piece.network.C2SBajrang;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.ui.GalaxyKeysView;
import com.hexhaki.registry.ModSounds;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The Bajrang Gun as every client sees it, and its cutscene on the user's own screen (server/BajrangGun sends its phases as S2CUoFx kind
 * {@link BajrangClock#FX}; client/dragon/UoFx hands them here). Every screen plays the same path (bajrang/BajrangPath) from the phases:
 * the body carried along it (its own body here, everyone else's drawn on it), its right arm drawn stretched from the shoulder with the
 * ballooned fist ({@link BajrangScene}) in place of the model's own arm, the Haki coat spreading over the fist with every key hit (the
 * Ryou's colour round it when Ryou is on), the air torn round the fist on its way down and the blast where it lands.
 * <p>The cutscene is bajrang/BajrangCamera's, all in the third person, while the keys run ({@link GalaxyKeys}, drawn by {@link
 * GalaxyKeysView}: ten arrows, the arrow keys or W, A, S and D, each pressed in time). Every hit is a drum of liberation, the fist a step
 * bigger and blacker. A perfect run plays the whole cinematic; a wrong key or a slow one throws a smaller fist at once, filmed from the
 * player's own camera.
 * <p>Every shot is kept clear of blocks (client/dragon/DragonCamera) and blended into the next where it would otherwise jump; the
 * player's own camera type comes back exactly as it was.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class BajrangFx {
    /** One user's Bajrang Gun as this client knows it (clock ticks). */
    static final class Run {
        final int user;
        final long born;
        final int seed;
        final BajrangPath path;
        final int longest;
        int hits;
        double easedFrom;
        double hitAt = -1.0;

        Run(int user, long born, int seed, BajrangPath path, int longest) {
            this.user = user;
            this.born = born;
            this.seed = seed;
            this.path = path;
            this.longest = longest;
        }

        /** The keys hit, eased in over a few ticks after each (the fist swelling and the coat spreading smoothly). */
        double shown(double now) {
            if (this.hitAt < 0.0) {
                return this.hits;
            }
            double u = BajrangClock.smooth((now - this.hitAt) / EASE_HIT);
            return this.easedFrom + (this.hits - this.easedFrom) * u;
        }

        void hit(int n, double now) {
            if (n <= this.hits) {
                return;
            }
            this.easedFrom = this.shown(now);
            this.hits = n;
            this.hitAt = now;
        }

        /** When the move is over for the body (clock). */
        double over() {
            return this.born + (this.path.released() ? this.path.over() : this.longest + 40.0);
        }
    }

    static final Map<Integer, Run> RUNS = new HashMap<>();
    /** How long a key hit's swelling takes (ticks). */
    static final double EASE_HIT = 5.0;
    static long clock;
    /** One's own keys (null until they come up) and what has been told to the server. */
    static GalaxyKeys keys;
    static boolean sent;
    static int told;
    /** The player's own camera type before the cutscene took it over. */
    static CameraType saved;
    /** How far the blast's white is seen, and how long it stays. */
    static final double SEEN = 600.0;
    /** How far the fog stands off while the cutscene films (blocks). */
    static final float CLEAR = 520.0F;
    static final double WHITE_TICKS = 14.0;
    /** Past this the body is not drawn on the path (it is somewhere else altogether). */
    static final double FAR_FROM_PATH = 30.0;

    private BajrangFx() {
    }

    static boolean self(int id) {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self != null && self.m_19879_() == id;
    }

    static Run own() {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self == null ? null : RUNS.get(self.m_19879_());
    }

    // ------------------------------------------------------------------------------------------------------ the server's word

    public static void accept(S2CUoFx m) {
        int phase = Math.round(m.bx());
        int user = m.user();
        boolean self = self(user);
        Run run = RUNS.get(user);
        switch (phase) {
            case BajrangClock.BEGUN -> {
                RUNS.put(user, new Run(user, clock, m.id(), new BajrangPath(m.x(), m.y(), m.z(), m.ax(), m.az()), m.ticks()));
                if (self) {
                    keys = null;
                    sent = false;
                    told = 0;
                }
            }
            case BajrangClock.HIT -> {
                if (run != null && !self) {
                    run.hit(Math.round(m.by()), clock);
                }
            }
            case BajrangClock.THROWN -> {
                if (run == null) {
                    return;
                }
                int hits = Math.round(m.by());
                double release;
                if (self && run.path.released()) {
                    release = run.path.release; // thrown here as the keys ended: only the ground is the server's
                } else if (self) {
                    release = clock - run.born; // the server threw it by itself (the keys never reached it in time)
                    keys = null;
                    sent = true;
                } else {
                    release = Math.min(clock - run.born, Math.max(0.0, m.az()));
                }
                run.hits = hits;
                run.hitAt = -1.0;
                run.path.sea = m.bz() > 0.5F;
                run.path.thrown(release, hits, m.y(), m.ax(), m.y() + m.ay());
            }
            default -> {
                RUNS.remove(user);
                if (self) {
                    keys = null;
                }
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
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null || minecraft.m_91104_()) {
            return;
        }
        if (RUNS.isEmpty()) {
            restore();
            return;
        }
        Run own = own();
        if (own != null && !own.path.released()) {
            double t = clock - own.born;
            if (keys == null && t >= BajrangClock.KEYS_FROM) {
                keys = new GalaxyKeys(own.seed, clock);
            }
            if (keys != null && keys.tick(clock)) {
                missed(minecraft);
            }
            if (keys != null && keys.ended()) {
                release(own, minecraft);
            }
        }
        if (own != null) {
            hear(own, clock - own.born);
        }
        ride(minecraft.f_91074_);
        RUNS.values().removeIf(r -> clock > r.over() + 5 || level.m_6815_(r.user) == null);
        cinema(minecraft);
    }

    /** One's own run over: told to the server, the fist on its way (the ground found here as the server finds it, whose word then counts). */
    static void release(Run own, Minecraft minecraft) {
        if (own.path.released()) {
            return;
        }
        int hits = keys.hits();
        if (!sent) {
            sent = true;
            PieceNetwork.toServer(new C2SBajrang(hits, true));
        }
        own.hits = hits;
        own.hitAt = -1.0;
        double r = BajrangClock.size(hits, BajrangClock.power(hits));
        com.hexhaki.piece.bajrang.BajrangWater.Landing lands = BajrangGround.landing(minecraft.f_91073_, own.path, hits);
        own.path.sea = lands.sea();
        own.path.thrown(clock - own.born, hits, lands.ground(), lands.deep(), BajrangGround.beside(minecraft.f_91073_, own.path, r, own.path.y));
    }

    /** One of the cutscene's own sounds, on one's own screen (the server plays them to everyone else where they happen). */
    static void heard(String name, float volume, float pitch) {
        heard(com.hexhaki.piece.PieceSounds.event(name), volume, pitch);
    }

    static void heard(SoundEvent event, float volume, float pitch) {
        com.hexhaki.piece.client.LoopSound.scene(event, Minecraft.m_91087_().f_91074_, volume, pitch);
    }

    /**
     * What is heard of one's own Bajrang Gun {@code t} ticks in, from its top on (server/BajrangGun plays the crouch and the leap to all):
     * the camera stands far off from the body and from the blast, so each is played as loud wherever it is.
     */
    static void hear(Run own, long t) {
        if (t == BajrangClock.TOP) {
            heard(ModSounds.GEAR5_BAJRANG_CHARGE.get(), 1.0F, 0.9F);
        }
        BajrangPath p = own.path;
        if (!p.released()) {
            return;
        }
        boolean perfect = BajrangClock.perfect(p.power);
        long since = t - Math.round(p.release);
        long falls = BajrangClock.windup(p.power);
        long lands = BajrangClock.strikes(p.power, p.drop);
        if (since == 1) {
            if (perfect) {
                heard(IronSounds.CHARGE, 1.0F, 0.5F);
            } else {
                heard(IronSounds.IRON, 1.0F, 0.8F);
            }
        }
        if (since == falls) {
            heard(ModSounds.GEAR5_BAJRANG_SLAM.get(), 1.0F, 0.8F);
            heard(IronSounds.HEAVY, 0.9F, 0.6F);
        }
        if (since == falls + BajrangClock.TURN) {
            heard(IronSounds.RUMBLE, 1.0F, 0.5F);
        }
        if (since == lands) {
            heard(ModSounds.GEAR5_BAJRANG_IMPACT.get(), 1.0F, perfect ? 0.8F : 1.0F);
            heard(IronSounds.BOOM, 1.0F, perfect ? 0.5F : 0.7F);
            heard(IronSounds.RUMBLE, 1.0F, 0.45F);
            heard(IronSounds.SMASH, 0.8F, 0.5F);
        }
        if (since == lands + BajrangClock.digging(p.deep)) {
            heard(IronSounds.SMASH, 1.0F, 0.4F);
        }
        if (since == lands + BajrangClock.hang(p.power)) {
            heard(GearSounds.CRACK, 1.0F, 0.7F);
        }
    }

    static void missed(Minecraft minecraft) {
heard(IronSounds.SLAM, 1.0F, 0.55F);
    }

    /** The keys pressed while they run: the arrow keys or W, A, S and D (and nothing else is done with them meanwhile). */
    @SubscribeEvent
    public static void key(InputEvent.Key event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (keys == null || keys.ended() || event.getAction() != 1 || minecraft.f_91080_ != null || minecraft.f_91074_ == null) {
            return;
        }
        int arrow = GalaxyKeys.arrow(event.getKey());
        if (arrow < 0) {
            return;
        }
        int result = keys.press(arrow, clock);
        Run own = own();
        if (result == GalaxyKeys.HIT) {
            int hits = keys.hits();
            if (own != null) {
                own.hit(hits, clock);
            }
            // a drum of liberation on every key (the server has everyone else hear it)
            heard(hits >= GalaxyKeys.COUNT ? GearSounds.DRUM_BIG : GearSounds.DRUM, 1.0F, 0.8F + 0.04F * hits);
            if (hits < GalaxyKeys.COUNT && hits > told) {
                told = hits;
                PieceNetwork.toServer(new C2SBajrang(hits, false));
            }
        } else if (result == GalaxyKeys.MISS) {
            missed(minecraft);
        }
        if (own != null && keys.ended()) {
            release(own, minecraft);
        }
    }

    // ------------------------------------------------------------------------------------------------------ one's own body

    /** Whether one's own body is carried by the Bajrang Gun now. */
    public static boolean riding() {
        Run own = own();
        return own != null && clock < own.over();
    }

    /** One's own body this tick: still through the crouch, shot up, held in the sky, diving on the fist, brought down after. */
    static void ride(LocalPlayer self) {
        Run own = own();
        if (own == null || self == null || !self.m_6084_() || self.m_20159_() || clock >= own.over()) {
            return;
        }
        double t = clock - own.born;
        Vec3 want = new Vec3(own.path.bodyX(t + 1.0), own.path.feetY(t + 1.0), own.path.bodyZ(t + 1.0));
        Vec3 step = want.m_82546_(self.m_20182_());
        self.m_20334_(step.f_82479_, step.f_82480_, step.f_82481_);
        self.f_19789_ = 0.0F;
    }

    @SubscribeEvent
    public static void steady(MovementInputUpdateEvent event) {
        if (event.getEntity() != Minecraft.m_91087_().f_91074_ || !riding()) {
            return;
        }
        net.minecraft.client.player.Input input = event.getInput();
        input.f_108566_ = 0.0F;
        input.f_108567_ = 0.0F;
        input.f_108572_ = false;
        input.f_108573_ = false;
    }

    // ------------------------------------------------------------------------------------------------------ the cutscene's camera

    /** The player's own third-person camera (4 blocks behind the eye along the look). */
    static Vec3[] plain(Entity self, float partial) {
        Vec3 eye = self.m_20299_(partial);
        Vec3 look = self.m_20252_(partial);
        return new Vec3[] {eye.m_82546_(look.m_82490_(4.0)), eye};
    }

    private static final double[] CAM = new double[3];
    private static final double[] AIM = new double[3];

    /** The camera's place and aim {@code t} ticks into one's own run (bajrang/BajrangCamera), or null for the player's own camera. */
    static Vec3[] shot(Entity self, Run r, double t, float partial) {
        double own = BajrangCamera.shot(r.path, t, r.shown(r.born + t), CAM, AIM);
        if (own >= 1.0) {
            return null;
        }
        Vec3 cam = new Vec3(CAM[0], CAM[1], CAM[2]);
        Vec3 aim = new Vec3(AIM[0], AIM[1], AIM[2]);
        if (own <= 0.0) {
            return new Vec3[] {cam, aim};
        }
        // the aim comes back faster than the place, so the body is in the frame all the way
        Vec3[] plain = plain(self, partial);
        double look = Math.min(1.0, own * BajrangCamera.AIM_BACK);
        return new Vec3[] {cam.m_82549_(plain[0].m_82546_(cam).m_82490_(own)), aim.m_82549_(plain[1].m_82546_(aim).m_82490_(look))};
    }

    /** Whether one's own cutscene is on (third person, the camera filmed). */
    public static boolean filming() {
        Run own = own();
        return own != null && clock < own.over() + 1;
    }

    /** The third person through the whole cutscene, the player's own camera type back at the end. */
    static void cinema(Minecraft minecraft) {
        if (filming()) {
            if (saved == null) {
                saved = minecraft.f_91066_.m_92176_();
            }
            if (minecraft.f_91066_.m_92176_() != CameraType.THIRD_PERSON_BACK) {
                minecraft.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK);
            }
        } else {
            restore();
        }
    }

    static void restore() {
        if (saved != null) {
            Minecraft.m_91087_().f_91066_.m_92157_(saved);
            saved = null;
        }
    }

    static Vec3[] current(Entity entity, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        Run own = own();
        if (entity == null || entity != minecraft.f_91074_ || own == null || minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            return null;
        }
        return shot(entity, own, clock - own.born + partial, partial);
    }

    /** client/dragon/DragonCamera: one's own camera through the cutscene, or null. */
    public static Vec3 camera(Entity entity, float partial) {
        Vec3[] s = current(entity, partial);
        return s == null ? null : com.hexhaki.piece.client.dragon.DragonCamera.shot(entity, s[1], s[0]);
    }

    /** Before the original's shaking, so the blast shakes the cutscene too. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void angles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.m_91087_();
        float partial = (float) event.getPartialTick();
        Vec3[] s = current(minecraft.f_91074_, partial);
        if (s == null) {
            return;
        }
        Vec3 cam = com.hexhaki.piece.client.dragon.DragonCamera.shot(minecraft.f_91074_, s[1], s[0]);
        Vec3 to = s[1].m_82546_(cam);
        double flat = Math.sqrt(to.f_82479_ * to.f_82479_ + to.f_82481_ * to.f_82481_);
        if (flat < 1.0E-4 && Math.abs(to.f_82480_) < 1.0E-4) {
            return;
        }
        event.setYaw((float) Math.toDegrees(Math.atan2(-to.f_82479_, to.f_82481_)));
        event.setPitch((float) Math.max(-89.0, Math.min(89.0, -Math.toDegrees(Math.atan2(to.f_82480_, flat)))));
    }

    /** Whether {@code entity} is in a Bajrang Gun: drawn however far off it is (mixin/client/FarBodyMixin). */
    public static boolean inOne(Entity entity) {
        return !RUNS.isEmpty() && RUNS.containsKey(entity.m_19879_());
    }

    /** The cutscene's camera stands far off, past the fog of a short view distance: pushed back while it films. */
    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog event) {
        if (filming() && event.getType() == FogType.NONE && event.getFarPlaneDistance() < CLEAR) {
            event.setFarPlaneDistance(CLEAR);
            event.setCanceled(true);
        }
    }

    /** The leap widens the view as the body shoots up, and the blast does for a moment. */
    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        Run own = own();
        if (own == null || !event.usedConfiguredFov()) {
            return;
        }
        double t = clock - own.born + event.getPartialTick();
        double kick = 0.0;
        if (t > BajrangClock.CROUCH && t < BajrangClock.TOP + 10) {
            double u = (t - BajrangClock.CROUCH) / (BajrangClock.TOP + 10 - BajrangClock.CROUCH);
            kick = 14.0 * Math.sin(Math.PI * u) * (1.0 - u * 0.5);
        }
        if (own.path.released()) {
            double a = t - own.path.landed();
            if (a >= 0.0 && a < 10.0) {
                kick = Math.max(kick, (BajrangClock.perfect(own.path.power) ? 12.0 : 6.0) * (1.0 - a / 10.0));
            }
        }
        if (Math.abs(kick) > 0.01) {
            event.setFOV(event.getFOV() + kick);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the screen

    /** How dark the world goes round a Bajrang Gun charging near, and how white its blast lights it (0 to 1 each). */
    static void screen(Minecraft minecraft, float partial, double[] out) {
        out[0] = 0.0;
        out[1] = 0.0;
        if (minecraft.f_91074_ == null) {
            return;
        }
        Vec3 eye = minecraft.f_91074_.m_20299_(partial);
        double now = clock + partial;
        for (Run r : RUNS.values()) {
            BajrangPath p = r.path;
            double t = now - r.born;
            double d = Math.sqrt(eye.m_82557_(new Vec3(p.x, p.y, p.z)));
            if (d < 200.0 && t > BajrangClock.TOP && (!p.released() || t < p.landed() + 2.0)) {
                double charge = Math.min(1.0, r.shown(now) / BajrangClock.KEYS);
                double fade = !p.released() || BajrangClock.perfect(p.power) ? 1.0 : Math.max(0.0, 1.0 - (t - p.release) / 14.0);
                out[0] = Math.max(out[0], (0.12 + 0.22 * charge) * BajrangClock.smooth((t - BajrangClock.TOP) / 16.0) * fade);
            }
            if (p.released()) {
                double a = t - p.landed();
                double far = Math.sqrt(eye.m_82557_(new Vec3(p.landX(), p.ground, p.landZ())));
                if (a >= 0.0 && a < WHITE_TICKS && far < SEEN) {
                    double strength = BajrangClock.perfect(p.power) ? 0.85 : 0.4;
                    out[1] = Math.max(out[1], strength * (1.0 - a / WHITE_TICKS) * Math.max(0.2, 1.0 - far / SEEN));
                }
            }
        }
    }

    private static final double[] SCREEN = new double[2];

    static void overlay(net.minecraft.client.gui.GuiGraphics graphics, int width, int height, float partial) {
        if (RUNS.isEmpty()) {
            return;
        }
        screen(Minecraft.m_91087_(), partial, SCREEN);
        if (SCREEN[0] > 0.01) {
            graphics.m_280509_(0, 0, width, height, (int) (SCREEN[0] * 255) << 24 | 0x0A0204);
        }
        if (SCREEN[1] > 0.01) {
            graphics.m_280509_(0, 0, width, height, (int) (SCREEN[1] * 255) << 24 | 0xFFF6DC);
        }
    }

    private static final GalaxyKeysView.State VIEW = new GalaxyKeysView.State();

    static {
        VIEW.title = "BAJRANG GUN";
    }

    /** The keys over everything else while they run, and a moment after (its verdict). */
    static void keysOverlay(net.minecraft.client.gui.GuiGraphics graphics, int width, int height, float partial) {
        GalaxyKeys k = keys;
        Run own = own();
        if (k == null || own == null) {
            return;
        }
        double now = clock + partial;
        double since = k.ended() ? now - k.endedAt() : -1.0;
        if (since > GalaxyKeysView.FADE) {
            return;
        }
        GalaxyKeysView.State s = VIEW;
        s.keys = k.keys();
        s.hits = k.hits();
        s.missed = k.missed();
        s.left = k.left(now);
        s.sinceHit = k.sinceHit(now);
        s.age = now - own.born - BajrangClock.KEYS_FROM;
        s.shown = BajrangClock.smooth(s.age / 8.0);
        s.since = since;
        s.perfect = k.perfect();
        Minecraft minecraft = Minecraft.m_91087_();
        GalaxyKeysView.draw(new GuiCanvas(graphics, minecraft.f_91062_, null), width, height, s);
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerBajrang(RegisterGuiOverlaysEvent event) {
            // the fist's meshes built while the game loads, off its threads
            com.hexhaki.piece.bajrang.BajrangHand.warm();
            event.registerBelowAll("hexpiece_bajrang", (gui, graphics, partialTick, width, height) -> overlay(graphics, width, height, partialTick));
            event.registerAboveAll("hexpiece_bajrang_keys", (gui, graphics, partialTick, width, height) -> keysOverlay(graphics, width, height,
                partialTick));
        }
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
    static final BajrangScene.Out EFFECTS = new BajrangScene.Out(null, null, false, SINK);

    /** {@code user}'s Ryou colour round the coat when Ryou is on, else 0 (the Armament's black alone). */
    static int rim(int user) {
        com.hexhaki.client.RemoteHakiStates.State state = com.hexhaki.client.RemoteHakiStates.get(user);
        return state != null && state.ryuo() ? com.hexhaki.piece.client.haki.RyouColors.aura(user) & 0xFFFFFF : 0;
    }

    static final GomuFx.SkinWriter SKIN = new GomuFx.SkinWriter();

    /** The arm and the fist in the user's own skin with the entities, then the coat over them, the air and the blast with the effects. */
    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        boolean skin = event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES;
        if (!skin && event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || RUNS.isEmpty()) {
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
        if (skin) {
            Bulk.read(pose.m_85850_(), SKIN.m, SKIN.n);
        } else {
            SINK.matrix = pose.m_85850_().m_252922_();
        }
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        Vec3 cam = event.getCamera().m_90583_();
        double now = clock + event.getPartialTick();
        try {
            SINK.buffer = skin ? null : buffers.m_6299_(type);
            for (Run r : RUNS.values()) {
                double t = now - r.born;
                if (t < 0.0 || now > r.over() || cam.m_82557_(new Vec3(r.path.x, r.path.feetY(t), r.path.z)) > SEEN * SEEN) {
                    continue;
                }
                if (!skin) {
                    BajrangScene.draw(EFFECTS, r.path, t, r.shown(now), rim(r.user), r.seed, cam.f_82479_, cam.f_82480_, cam.f_82481_);
                } else if (level.m_6815_(r.user) instanceof AbstractClientPlayer body && !body.m_20145_() && !body.m_5833_()) {
                    RenderType own = RenderType.m_110473_(body.m_108560_());
                    SKIN.buffer = buffers.m_6299_(own);
                    SKIN.light = LevelRenderer.m_109541_(level, BlockPos.m_274446_(body.m_20299_(event.getPartialTick())));
                    BajrangScene.draw(new BajrangScene.Out(SKIN, body.m_36170_(PlayerModelPart.RIGHT_SLEEVE) ? SKIN : null,
                        "slim".equals(body.m_108564_()), null), r.path, t, r.shown(now), 0, r.seed, cam.f_82479_, cam.f_82480_, cam.f_82481_);
                    buffers.m_109912_(own);
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "BajrangFx.stage");
            RUNS.clear();
            keys = null;
        }
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
        SKIN.buffer = null;
    }

    // ------------------------------------------------------------------------------------------------------ the body

    /** What the body's drawing changed, put back after it: the arm's parts hidden, the turns, the shift onto the path. */
    static final class Changed {
        ModelPart[] hidden;
        float[] turns;
        double dx;
        double dy;
        double dz;
    }

    private static final Map<Player, Changed> CHANGED = new IdentityHashMap<>();

    /**
     * The user's body as drawn through the move: on the path (every screen plays the same one, so the stretched arm meets its shoulder
     * however late the body's own place arrives), turned to the way it faced, its own right arm and sleeve not drawn (the stretched arm
     * and the fist are drawn in their place).
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void body(RenderPlayerEvent.Pre event) {
        if (RUNS.isEmpty() || event.isCanceled() || !(event.getRenderer().m_7200_() instanceof PlayerModel<?> model)) {
            return;
        }
        Player player = event.getEntity();
        Run r = RUNS.get(player.m_19879_());
        if (r == null) {
            return;
        }
        float partial = event.getPartialTick();
        double now = clock + partial;
        double t = now - r.born;
        if (t < 0.0 || now > r.over()) {
            return;
        }
        Changed c = new Changed();
        Vec3 at = player.m_20318_(partial);
        double dx = r.path.bodyX(t) - at.f_82479_;
        double dy = r.path.feetY(t) - at.f_82480_;
        double dz = r.path.bodyZ(t) - at.f_82481_;
        if (dx * dx + dy * dy + dz * dz < FAR_FROM_PATH * FAR_FROM_PATH) {
            c.dx = dx;
            c.dy = dy;
            c.dz = dz;
            event.getPoseStack().m_85837_(dx, dy, dz);
        }
        c.hidden = new ModelPart[] {model.f_102811_, model.f_103375_};
        for (int k = 0; k < c.hidden.length; k++) {
            if (c.hidden[k].f_104207_) {
                c.hidden[k].f_104207_ = false;
            } else {
                c.hidden[k] = null;
            }
        }
        float yaw = (float) Math.toDegrees(Math.atan2(-r.path.fx, r.path.fz));
        c.turns = new float[] {player.f_20883_, player.f_20884_, player.f_20885_, player.f_20886_, player.m_146909_(), player.f_19860_};
        player.f_20883_ = yaw;
        player.f_20884_ = yaw;
        player.f_20885_ = yaw;
        player.f_20886_ = yaw;
        // looking down at the world below while the fist is held and thrown
        float pitch = t > BajrangClock.TOP ? 18.0F : 0.0F;
        player.m_146926_(pitch);
        player.f_19860_ = pitch;
        CHANGED.put(player, c);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void bodyAfter(RenderPlayerEvent.Post event) {
        if (CHANGED.isEmpty()) {
            return;
        }
        Player player = event.getEntity();
        Changed c = CHANGED.remove(player);
        if (c == null) {
            return;
        }
        if (c.dx != 0.0 || c.dy != 0.0 || c.dz != 0.0) {
            event.getPoseStack().m_85837_(-c.dx, -c.dy, -c.dz);
        }
        for (ModelPart part : c.hidden) {
            if (part != null) {
                part.f_104207_ = true;
            }
        }
        player.f_20883_ = c.turns[0];
        player.f_20884_ = c.turns[1];
        player.f_20885_ = c.turns[2];
        player.f_20886_ = c.turns[3];
        player.m_146926_(c.turns[4]);
        player.f_19860_ = c.turns[5];
    }

    // ------------------------------------------------------------------------------------------------------ the runs

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        RUNS.clear();
        CHANGED.clear();
        keys = null;
        restore();
    }
}
