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
package com.hexhaki.piece.client.gomu;

import com.hexhaki.piece.client.render.Bulk;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gomu.GomuArm;
import com.hexhaki.piece.gomu.GomuArt;
import com.hexhaki.piece.gomu.GomuClock;
import com.hexhaki.piece.gomu.GomuScene;
import com.hexhaki.piece.gomu.GomuSwing;
import com.hexhaki.piece.client.gear.StarBend;
import com.hexhaki.piece.client.radiance.PrismPass;
import com.hexhaki.piece.gear.StarArt;
import com.hexhaki.piece.gear.StarClock;
import com.hexhaki.piece.network.C2SGomu;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The Nika fruit's base form as every client sees it (server/GomuMoves tells what runs, S2CUoFx kinds {@link GomuClock#FX} and on): the
 * rubber arms in the user's own skin, stretched from the shoulders its body is posed with ({@link Shoulders}) to where the move has them
 * (gomu/GomuScene, gomu/GomuClock), the model's own arms not drawn meanwhile; in the first person from beside the camera. The skin is
 * drawn with the entities; what glows of Armament's black hands, the bursts, smoke and stars (gomu/GomuArt) with the effects.
 *
 * <p>The user's own client also moves its own body: still while a punch is out, along the arms in the Rocket, on the arm in the Swing and
 * flung on when it lets go ({@link GomuSwing}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class GomuFx {
    static final int WIND = 0;
    static final int JET = 1;
    static final int GRAB = 2;
    static final int FLY = 3;
    static final int STORM = 4;
    static final int SWING = 5;
    /** The arms on their way back from where they held on. */
    static final int BACK = 6;
    /** Star Gun (Gear 5): drawn back, thrown, pressing into a body, gone through and on its way back. */
    static final int STAR_WIND = 7;
    static final int STAR = 8;
    static final int STAR_PRESS = 9;
    static final int STAR_BACK = 10;

    /** How far a user is drawn. */
    static final double SEEN = 160.0;
    static final int BURSTS_MOST = 160;

    /** One user's move as this client knows it (clock ticks). */
    static final class Run {
        final int user;
        final int seed;
        int what;
        long born;
        boolean left;
        boolean both;
        boolean haki;
        double charge;
        double reach;
        Vec3 to;
        Vec3 way;
        int target;
        long ended = -1;
        /** Where the hands hold on now (one's right and left), for the arms' way back. */
        final Vec3[] grips = new Vec3[2];
        /** The way the body's top leans, and how much (0 to 1), eased. */
        Vec3 lean;
        double leaned;
        double leanedWas;
        double facing = Double.NaN;
        Vec3 last;
        /** Star Gun: when the fist was thrown and how far then, and how far past its last place it goes through. */
        long thrown;
        double flown;
        double past;

        Run(int user, int seed) {
            this.user = user;
            this.seed = seed;
        }

        void become(int what, long now) {
            this.what = what;
            this.born = now;
            this.ended = -1;
        }

        double over() {
            return switch (this.what) {
                case WIND -> 260.0;
                case JET -> GomuClock.jet(this.reach);
                case GRAB -> 60.0;
                case FLY -> GomuClock.ROCKET_MOST + 12.0;
                case STORM -> this.ended < 0 ? GomuClock.GATLING_MOST + 20.0 : this.ended - this.born + GomuClock.GATLING_BACK;
                case BACK -> GomuClock.ROCKET_BACK + GomuClock.JET_SETTLE;
                case STAR_WIND -> StarClock.WIND + 20.0;
                case STAR -> StarClock.out(this.reach) + 10.0;
                case STAR_PRESS -> StarClock.BEND + 12.0;
                case STAR_BACK -> StarClock.off(this.reach);
                default -> 1.0E9;
            };
        }

        /** Whether it is Star Gun, the awakened body's own. */
        boolean star() {
            return this.what >= STAR_WIND;
        }

        boolean arm(boolean left) {
            return this.both || this.left == left;
        }
    }

    /** Something burst: a fist landing, a small one, a bullet bouncing off. */
    record Burst(int kind, Vec3 at, Vec3 way, double born, double size, int rim, int seed, double life) {
    }

    static final int BANG = 0;
    static final int JAB = 1;
    static final int BOUNCE = 2;
    /** Star Gun gone through a body, or landed on nothing (its rim: whether it shines). */
    static final int THROUGH = 3;
    static final int SPENT = 4;
    /** Gear 5 bursting out of a body. */
    static final int TURN = 5;

    static final Map<Integer, Run> RUNS = new HashMap<>();
    static final List<Burst> BURSTS = new ArrayList<>();
    static long clock;
    static int frame;
    /** One's own moves recharging: until when (clock), and of how long. */
    static final long[] COOL = new long[GomuClock.MOVES];
    static final long[] COOL_OF = new long[GomuClock.MOVES];

    private GomuFx() {
    }

    static boolean self(int id) {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self != null && self.m_19879_() == id;
    }

    static Run own() {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self == null || RUNS.isEmpty() ? null : RUNS.get(self.m_19879_());
    }

    /** Gear 5 bursts out of {@code user}'s body as it flings itself open (client/gear/NikaWakeFx): where that body is by then. */
    public static void turned(int user, Vec3 feet, int seed) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        Entity body = level == null ? null : level.m_6815_(user);
        Vec3 at = body == null ? feet : body.m_20182_().m_82549_(body.m_20184_().m_82490_(com.hexhaki.piece.gear.NikaWake.OPEN));
        burst(new Burst(TURN, at, new Vec3(0.0, 1.0, 0.0), clock + com.hexhaki.piece.gear.NikaWake.OPEN, 1.0, 0, seed, GomuArt.TURN_LIFE));
    }

    /** What is left of {@code move}'s rest (ticks), and how long it was. */
    public static long cooldown(int move) {
        return Math.max(0L, COOL[move] - clock);
    }

    public static long cooldownOf(int move) {
        return Math.max(1L, COOL_OF[move]);
    }

    // ------------------------------------------------------------------------------------------------------ the server's word

    public static void accept(S2CUoFx m) {
        int user = m.user();
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 way = new Vec3(m.ax(), m.ay(), m.az());
        boolean haki = m.by() > 0.5F;
        Run run = RUNS.get(user);
        switch (m.kind()) {
            case GomuClock.COOL -> {
                if (m.id() >= 0 && m.id() < COOL.length) {
                    COOL[m.id()] = clock + m.ticks();
                    COOL_OF[m.id()] = m.ticks();
                }
                return;
            }
            case GomuClock.HIT -> {
                int rim = haki ? rim(user) : 0;
                if (haki && rim == 0) {
                    rim = COATED;
                }
                boolean small = Math.round(m.bz()) == GomuClock.HIT_GATLING;
                burst(new Burst(small ? JAB : BANG, at, way, clock, m.size(), rim, m.user() * 31 + (int) (clock * 7919) + BURSTS.size(),
                    small ? GomuArt.JAB_LIFE : GomuArt.BANG_LIFE));
                return;
            }
            case GomuClock.REFLECT -> {
                burst(new Burst(BOUNCE, at, way, clock, 1.0, 0, user + (int) clock, GomuArt.BOUNCE_LIFE));
                return;
            }
            case GomuClock.STAR_OFF -> {
                boolean body = m.id() == 1;
                burst(new Burst(body ? THROUGH : SPENT, at, way, clock, 1.0, haki ? 1 : 0, user * 31 + (int) clock, StarArt.BURST_LIFE));
                if (body && run != null) {
                    StarBend.flung(run.target, haki, way);
                }
            }
            default -> {
            }
        }
        if (m.kind() == GomuClock.END) {
            if (run == null) {
                return;
            }
            if (self(user) && run.what == SWING) {
                fling(run, false);
            }
            if (run.what == STAR_PRESS) {
                StarBend.free(run.target);
            }
            if (m.id() == 1 || run.what == WIND || run.what == JET) {
                RUNS.remove(user);
            } else if (run.what == STORM) {
                run.ended = run.ended < 0 ? clock : run.ended;
            } else if (run.what != BACK) {
                run.become(BACK, clock);
            }
            return;
        }
        if (run == null || run.what == BACK || run.what == STORM && run.ended >= 0) {
            if (m.kind() == GomuClock.LAND || m.kind() == GomuClock.STAR_HOLD || m.kind() == GomuClock.STAR_OFF) {
                return;
            }
            run = new Run(user, user * 7919 + (int) clock);
            RUNS.put(user, run);
        }
        run.haki = haki;
        switch (m.kind()) {
            case GomuClock.CHARGE -> {
                run.become(WIND, clock);
                run.both = false;
                run.left = m.id() == 1;
            }
            case GomuClock.FIRE -> {
                run.become(JET, clock);
                run.both = false;
                run.left = m.id() == 1;
                run.charge = m.bx();
                run.reach = Math.max(1.0, m.size());
                run.way = way;
                run.to = at.m_82549_(way.m_82490_(run.reach));
            }
            case GomuClock.GRAB -> {
                run.become(GRAB, clock);
                run.both = true;
                run.target = m.id();
                run.reach = m.size();
            }
            case GomuClock.FLY -> {
                run.become(FLY, clock);
                run.both = true;
                run.target = m.id();
                run.reach = m.size();
            }
            case GomuClock.LAND -> {
                run.become(BACK, clock);
                int rim = haki ? rim(user) : 0;
                burst(new Burst(BANG, at, way, clock, m.size(), haki && rim == 0 ? COATED : rim, run.seed, GomuArt.BANG_LIFE));
                if (self(user)) {
                    landed(way);
                }
            }
            case GomuClock.GATLING -> {
                if (run.what != STORM || run.born == 0) {
                    run.become(STORM, clock);
                }
                run.both = true;
                run.reach = m.size();
            }
            case GomuClock.STAR_WIND -> {
                run.become(STAR_WIND, clock);
                run.both = false;
                run.left = m.id() == 1;
            }
            case GomuClock.STAR_FIRE -> {
                run.become(STAR, clock);
                run.both = false;
                run.left = m.id() == 1;
                run.way = way;
                run.reach = Math.max(0.5, m.size());
                run.to = at.m_82549_(way.m_82490_(run.reach));
                run.thrown = clock;
                run.flown = run.reach;
            }
            case GomuClock.STAR_HOLD -> {
                run.become(STAR_PRESS, clock);
                run.target = m.id();
                run.way = way;
                run.reach = Math.max(0.5, m.size());
                run.to = at;
                if (m.bz() < 0.5F) {
                    StarBend.struck(m.id(), at, way);
                }
            }
            case GomuClock.STAR_OFF -> {
                boolean body = m.id() == 1;
                run.become(STAR_BACK, clock);
                run.way = way;
                // where the fist was, pressed in: it goes through from there
                run.reach = Math.max(0.5, m.size()) + (body ? StarClock.DEEP : 0.0);
                run.past = body ? StarClock.PAST : m.bx() > 0.5F ? 0.25 : 0.8;
            }
            case GomuClock.SWING -> {
                run.become(SWING, clock);
                run.both = false;
                run.left = m.id() == 1;
                run.to = at;
                run.reach = m.size();
                if (self(user)) {
                    roped = false;
                    flung = false;
                    zipping = 0;
                }
            }
            default -> {
            }
        }
    }

    /** The bursts' colour for a coated fist without the Ryou: steel's own cold light. */
    static final int COATED = 0x8FA3C8;

    static void burst(Burst b) {
        if (BURSTS.size() >= BURSTS_MOST) {
            BURSTS.remove(0);
        }
        BURSTS.add(b);
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null || minecraft.m_91104_()) {
            return;
        }
        clock++;
        if (!BURSTS.isEmpty()) {
            BURSTS.removeIf(b -> clock - b.born() > b.life());
        }
        if (flung) {
            flungTick(minecraft.f_91074_);
        }
        if (RUNS.isEmpty()) {
            return;
        }
        RUNS.values().removeIf(r -> clock - r.born > r.over() || !(level.m_6815_(r.user) instanceof Player body) || !body.m_6084_());
        for (Run r : RUNS.values()) {
            lean(level, r);
        }
        Run own = own();
        if (own != null) {
            ride(minecraft, level, minecraft.f_91074_, own);
        }
    }

    /** Which way the body leans in the move, and how much, a tick on: along the arms in the Rocket, along the arm in the Swing. */
    static void lean(ClientLevel level, Run r) {
        r.leanedWas = r.leaned;
        double want = 0.0;
        Entity body = level.m_6815_(r.user);
        Vec3 pos = body.m_20182_();
        Vec3 moved = r.last == null ? Vec3.f_82478_ : pos.m_82546_(r.last);
        r.last = pos;
        if (r.what == FLY) {
            Vec3 grip = grip(level, r, 0, 1.0F);
            if (grip != null) {
                r.lean = unit(grip.m_82546_(pos.m_82520_(0, 1.0, 0)), r.lean);
                want = 0.86;
            }
        } else if (r.what == SWING && clock - r.born > GomuClock.rope(r.reach)) {
            r.lean = unit(r.to.m_82546_(pos.m_82520_(0, GomuSwing.SHOULDER, 0)), r.lean);
            want = body.m_20096_() ? 0.0 : 0.72 * GomuClock.smooth(r.lean.f_82480_ + 0.35);
        }
        r.leaned += (want - r.leaned) * 0.4;
        double flat = Math.sqrt(moved.f_82479_ * moved.f_82479_ + moved.f_82481_ * moved.f_82481_);
        if (r.what == SWING && flat > 0.12) {
            double yaw = Math.toDegrees(Math.atan2(-moved.f_82479_, moved.f_82481_));
            r.facing = Double.isNaN(r.facing) ? yaw : r.facing + wrap(yaw - r.facing) * 0.35;
        }
    }

    static double wrap(double degrees) {
        double d = degrees % 360.0;
        return d >= 180.0 ? d - 360.0 : d < -180.0 ? d + 360.0 : d;
    }

    static Vec3 unit(Vec3 v, Vec3 or) {
        double l = v.m_82553_();
        return l < 1.0E-4 ? or == null ? new Vec3(0, 1, 0) : or : v.m_82490_(1.0 / l);
    }

    // ------------------------------------------------------------------------------------------------------ one's own body

    /** The Swing: whether the hand holds yet, the arm's length and what it wants to be, its body's speed. */
    static boolean roped;
    static double length;
    static double want;
    static final double[] V = new double[3];
    static final double[] H = new double[3];
    static final double[] G = new double[3];
    static final double[] AT = {Double.NaN, 0.0, 0.0};
    /** Straight to the grip: asked for by a tap, and how many ticks of it so far (0: not). */
    static boolean zip;
    static int zipping;
    static int stalled;
    /** Flying on after letting go, since when. */
    static boolean flung;
    static long flungAt;
    /** The keys the move took from the walk. */
    static float forward;
    static float aside;
    static boolean up;

    static boolean rooted(Run r) {
        return r != null && (r.what == JET || r.what == GRAB || r.what == FLY || r.what == SWING && roped || r.what >= STAR);
    }

    @SubscribeEvent
    public static void steps(MovementInputUpdateEvent event) {
        if (event.getEntity() != Minecraft.m_91087_().f_91074_) {
            return;
        }
        Run r = own();
        if (r == null && !flung) {
            return;
        }
        net.minecraft.client.player.Input input = event.getInput();
        forward = input.f_108567_;
        aside = input.f_108566_;
        up = input.f_108572_;
        if (flung || rooted(r)) {
            input.f_108566_ = 0.0F;
            input.f_108567_ = 0.0F;
            input.f_108572_ = false;
            input.f_108573_ = false;
        } else if (r.what == WIND || r.what == STAR_WIND || r.what == STORM && r.ended < 0) {
            input.f_108566_ *= 0.35F;
            input.f_108567_ *= 0.35F;
            input.f_108572_ = false;
        }
    }

    static void ride(Minecraft minecraft, ClientLevel level, LocalPlayer self, Run r) {
        if (self.m_20159_()) {
            return;
        }
        long t = clock - r.born;
        switch (r.what) {
            case JET, GRAB, STAR, STAR_PRESS, STAR_BACK -> {
                self.m_20334_(0.0, 0.0, 0.0);
                self.f_19789_ = 0.0F;
            }
            case FLY -> {
                Vec3 grip = grip(level, r, 2, 1.0F);
                if (grip == null) {
                    return;
                }
                Vec3 go = grip.m_82546_(self.m_20182_().m_82520_(0, 1.0, 0));
                double d = go.m_82553_();
                double speed = Math.min(GomuClock.ROCKET_SPEED * Math.min(1.0, 0.45 + 0.25 * t), Math.max(0.0, d - GomuClock.ROCKET_MEET * 0.8));
                go = d < 1.0E-4 ? Vec3.f_82478_ : go.m_82490_(speed / d);
                self.m_20334_(go.f_82479_, go.f_82480_, go.f_82481_);
                self.f_19789_ = 0.0F;
            }
            case SWING -> swing(minecraft, level, self, r, t);
            default -> {
            }
        }
    }

    /** The Rocket's blow landed: the user thrown a little back and up off it. */
    static void landed(Vec3 way) {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        self.m_20334_(-way.f_82479_ * 0.3, 0.46, -way.f_82481_ * 0.3);
    }

    /** What a wall took of the body's own speed since the last tick. */
    static void walls(LocalPlayer self) {
        Vec3 pos = self.m_20182_();
        if (!Double.isNaN(AT[0])) {
            if (self.f_19862_) {
                V[0] = com.hexhaki.piece.ito.SkyPhysics.slide(V[0], pos.f_82479_ - AT[0]);
                V[2] = com.hexhaki.piece.ito.SkyPhysics.slide(V[2], pos.f_82481_ - AT[2]);
            }
            if (self.f_19863_) {
                V[1] = 0.0;
            }
        }
        AT[0] = pos.f_82479_;
        AT[1] = pos.f_82480_;
        AT[2] = pos.f_82481_;
    }

    static final double[] WAY = new double[2];

    /** The keys' flat way in the world, a unit or nothing (into {@link #WAY}). */
    static void way(LocalPlayer self) {
        double yaw = Math.toRadians(self.m_146908_());
        double x = -Math.sin(yaw) * forward + Math.cos(yaw) * aside;
        double z = Math.cos(yaw) * forward + Math.sin(yaw) * aside;
        double l = Math.sqrt(x * x + z * z);
        WAY[0] = l < 0.01 ? 0.0 : x / l;
        WAY[1] = l < 0.01 ? 0.0 : z / l;
    }

    static void swing(Minecraft minecraft, ClientLevel level, LocalPlayer self, Run r, long t) {
        if (t < GomuClock.rope(r.reach)) {
            return; // the hand is still on its way: the body falls or runs as it was
        }
        Vec3 pos = self.m_20182_();
        H[0] = pos.f_82479_;
        H[1] = pos.f_82480_ + GomuSwing.SHOULDER;
        H[2] = pos.f_82481_;
        G[0] = r.to.f_82479_;
        G[1] = r.to.f_82480_;
        G[2] = r.to.f_82481_;
        double gap = Math.sqrt((G[0] - H[0]) * (G[0] - H[0]) + (G[1] - H[1]) * (G[1] - H[1]) + (G[2] - H[2]) * (G[2] - H[2]));
        if (!roped) {
            roped = true;
            AT[0] = Double.NaN;
            Vec3 v = self.m_20184_();
            V[0] = v.f_82479_;
            V[1] = v.f_82480_;
            V[2] = v.f_82481_;
            GomuSwing.caught(H, V, G, self.m_20096_());
            BlockHitResult under = level.m_45547_(new ClipContext(pos.m_82520_(0, 0.5, 0), pos.m_82520_(0, -24.0, 0), ClipContext.Block.COLLIDER,
                ClipContext.Fluid.ANY, self));
            length = gap;
            want = GomuSwing.wanted(gap, G[1], under.m_6662_() == HitResult.Type.BLOCK ? under.m_82450_().f_82480_ : Double.NaN);
            stalled = 0;
            if (!GomuSwing.swings(H[1], G[1])) {
                zip = true;
            }
        }
        walls(self);
        self.f_19789_ = 0.0F;
        if (zip) {
            zipping++;
            stalled = self.f_19862_ || self.f_19863_ && !self.m_20096_() ? stalled + 1 : 0;
            if (GomuSwing.zip(H, V, G, zipping) || stalled > 5 || zipping > 60) {
                GomuSwing.arrive(V);
                fling(r, true);
                PieceNetwork.toServer(new C2SGomu(GomuClock.ROPE, false));
                return;
            }
        } else {
            way(self);
            length = GomuSwing.tighten(length, want, up);
            GomuSwing.swing(H, V, G, length, WAY[0], WAY[1], self.m_20142_() || minecraft.f_91066_.f_92091_.m_90857_());
        }
        self.m_20334_(V[0], V[1], V[2]);
    }

    /** One's own hand lets go: flying on with the speed the swing had ({@code arrived}: already at the grip). */
    static void fling(Run r, boolean arrived) {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (self != null && roped) {
            if (!arrived) {
                GomuSwing.fling(V);
            }
            flung = true;
            flungAt = clock;
            AT[0] = Double.NaN;
            self.m_20334_(V[0], V[1], V[2]);
        }
        roped = false;
        zip = false;
        zipping = 0;
        r.become(BACK, clock);
    }

    static void flungTick(LocalPlayer self) {
        if (self == null || !self.m_6084_() || self.m_20159_() || self.m_20069_() || self.m_21255_() || self.m_150110_().f_35935_
            || clock - flungAt > 3 && self.m_20096_() || clock - flungAt > 160 || rooted(own())) {
            flung = false;
            return;
        }
        walls(self);
        way(self);
        GomuSwing.fly(V, WAY[0], WAY[1]);
        self.m_20334_(V[0], V[1], V[2]);
        self.f_19789_ = 0.0F;
    }

    /** B pressed: the block looked at, or the nearest one round the look (none within reach: said, nothing sent). */
    public static void rope(LocalPlayer self) {
        Run r = own();
        if (r != null && r.what == SWING) {
            ropeOff();
            return;
        }
        Vec3 grip = reachFor(self);
        if (grip == null) {
            self.m_5661_(Component.m_237113_("\u00a77Nothing to hold on to within " + (int) GomuClock.SWING_RANGE + " blocks."), true);
            return;
        }
        zip = false;
        PieceNetwork.toServer(new C2SGomu(GomuClock.ROPE, true, grip.f_82479_, grip.f_82480_, grip.f_82481_));
    }

    /** B let go after a tap: the arm pulls its user to the grip instead. */
    public static void ropeTapped() {
        zip = true;
    }

    /** B let go: the hand with it. */
    public static void ropeOff() {
        Run r = own();
        if (r != null && r.what == SWING) {
            fling(r, false);
        }
        PieceNetwork.toServer(new C2SGomu(GomuClock.ROPE, false));
    }

    static final double[][] ROUND = {{0, 0}, {-6, 0}, {-12, 0}, {0, 7}, {0, -7}, {-9, 9}, {-9, -9}, {-20, 0}, {-18, 14}, {-18, -14}, {-30, 0}, {6, 0}};

    static Vec3 reachFor(LocalPlayer self) {
        Vec3 eye = self.m_146892_();
        for (double[] turn : ROUND) {
            double pitch = Math.toRadians(Math.max(-89.0, Math.min(89.0, self.m_146909_() + turn[0])));
            double yaw = Math.toRadians(self.m_146908_() + turn[1]);
            Vec3 look = new Vec3(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
            BlockHitResult hit = self.m_9236_().m_45547_(new ClipContext(eye, eye.m_82549_(look.m_82490_(GomuClock.SWING_RANGE)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, self));
            if (hit.m_6662_() == HitResult.Type.BLOCK) {
                return hit.m_82450_();
            }
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------------ one's own view

    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        if (!event.usedConfiguredFov() || RUNS.isEmpty() && !flung) {
            return;
        }
        Run r = own();
        double kick = 0.0;
        if (r != null) {
            double t = clock - r.born + event.getPartialTick();
            if (r.what == WIND) {
                kick = -5.0 * GomuClock.smooth(t / GomuClock.JET_FULL);
            } else if (r.what == JET && t < 7.0) {
                kick = (5.0 + 7.0 * r.charge) * Math.sin(Math.PI * t / 7.0);
            } else if (r.what == STAR_WIND) {
                kick = -9.0 * GomuClock.smooth(t / StarClock.WIND);
            } else if (r.what == STAR) {
                kick = 14.0 * Math.sin(Math.PI * Math.min(1.0, t / 7.0));
            } else if (r.what == STAR_PRESS) {
                kick = -8.0 * GomuClock.smooth(t / StarClock.BEND) + 0.9 * StarClock.trembling(t) * Math.sin(t * 5.3);
            } else if (r.what == STAR_BACK && t < 9.0) {
                kick = 15.0 * Math.sin(Math.PI * Math.sqrt(t / 9.0));
            } else if (r.what == FLY) {
                kick = 16.0 * GomuClock.smooth(t / 3.0);
            } else if (r.what == BACK && t < 6.0 && r.both) {
                kick = 16.0 * (1.0 - t / 6.0);
            }
        }
        if (r != null && r.what == SWING && roped || flung) {
            kick += 9.0 * Math.min(1.0, Math.sqrt(V[0] * V[0] + V[1] * V[1] + V[2] * V[2]) / 1.6);
        }
        eased += (kick - eased) * 0.25;
        if (Math.abs(eased) > 0.05) {
            event.setFOV(event.getFOV() + eased);
        }
    }

    static double eased;

    /** The hands the move has are drawn stretched instead. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hands(RenderHandEvent event) {
        Run r = own();
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (r == null || self == null) {
            return;
        }
        boolean left = event.getHand() == InteractionHand.MAIN_HAND == (self.m_5737_() == HumanoidArm.LEFT);
        if (r.arm(left)) {
            event.setCanceled(true);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the body

    private static ModelPart[] hidden;
    private static final Set<Integer> LEANED = new HashSet<>();

    /** The user's body without the arms the move stretches, turned the way it throws them, leaning as it flies or swings. */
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
        boolean right = r.arm(false);
        boolean left = r.arm(true);
        hidden = new ModelPart[] {right ? model.f_102811_ : null, right ? model.f_103375_ : null, left ? model.f_102812_ : null,
            left ? model.f_103374_ : null};
        for (int k = 0; k < hidden.length; k++) {
            if (hidden[k] != null && hidden[k].f_104207_) {
                hidden[k].f_104207_ = false;
            } else {
                hidden[k] = null;
            }
        }
        // what those hands hold goes with them: an arm of no size carries nothing
        ModelPart[] arms = {right ? model.f_102811_ : null, left ? model.f_102812_ : null};
        for (int k = 0; k < 2; k++) {
            if (arms[k] != null) {
                SIZES[k * 3] = arms[k].f_233553_;
                SIZES[k * 3 + 1] = arms[k].f_233554_;
                SIZES[k * 3 + 2] = arms[k].f_233555_;
                arms[k].f_233553_ = 0.0F;
                arms[k].f_233554_ = 0.0F;
                arms[k].f_233555_ = 0.0F;
            }
        }
        shrunk = arms;
        float partial = event.getPartialTick();
        float yaw = facing(r, player, partial);
        turned = player;
        TURNS[0] = player.f_20883_;
        TURNS[1] = player.f_20884_;
        player.f_20883_ = yaw;
        player.f_20884_ = yaw;
        double lean = r.leanedWas + (r.leaned - r.leanedWas) * partial;
        if (r.lean != null && lean > 0.01) {
            double angle = Math.acos(Math.max(-1.0, Math.min(1.0, r.lean.f_82480_))) * lean;
            float to = (float) Math.toDegrees(Math.atan2(-r.lean.f_82479_, r.lean.f_82481_));
            float pivot = r.what == SWING ? (float) GomuSwing.SHOULDER : 0.95F;
            PoseStack pose = event.getPoseStack();
            pose.m_85836_();
            pose.m_252880_(0.0F, pivot, 0.0F);
            pose.m_252781_(Axis.f_252436_.m_252977_(-to));
            pose.m_252781_(Axis.f_252529_.m_252977_((float) Math.toDegrees(angle)));
            pose.m_252781_(Axis.f_252436_.m_252977_(to));
            pose.m_252880_(0.0F, -pivot, 0.0F);
            LEANED.add(player.m_19879_());
        }
    }

    private static ModelPart[] shrunk;
    private static final float[] SIZES = new float[6];
    private static Player turned;
    private static final float[] TURNS = new float[2];

    /** Which way the body faces in the move (degrees). */
    static float facing(Run r, Player player, float partial) {
        if ((r.what == JET || r.what >= STAR) && r.way != null && r.way.f_82479_ * r.way.f_82479_ + r.way.f_82481_ * r.way.f_82481_ > 0.01) {
            return (float) Math.toDegrees(Math.atan2(-r.way.f_82479_, r.way.f_82481_));
        }
        if (r.what == SWING && !Double.isNaN(r.facing)) {
            return (float) r.facing;
        }
        if ((r.what == GRAB || r.what == FLY) && r.grips[0] != null) {
            Vec3 to = r.grips[0].m_82546_(player.m_20182_());
            if (to.f_82479_ * to.f_82479_ + to.f_82481_ * to.f_82481_ > 0.25) {
                return (float) Math.toDegrees(Math.atan2(-to.f_82479_, to.f_82481_));
            }
        }
        return player.f_20886_ + (float) wrap(player.f_20885_ - player.f_20886_) * partial;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void bodyAfter(RenderPlayerEvent.Post event) {
        if (hidden != null) {
            for (ModelPart part : hidden) {
                if (part != null) {
                    part.f_104207_ = true;
                }
            }
            hidden = null;
        }
        if (shrunk != null) {
            for (int k = 0; k < 2; k++) {
                if (shrunk[k] != null) {
                    shrunk[k].f_233553_ = SIZES[k * 3];
                    shrunk[k].f_233554_ = SIZES[k * 3 + 1];
                    shrunk[k].f_233555_ = SIZES[k * 3 + 2];
                }
            }
            shrunk = null;
        }
        if (turned == event.getEntity()) {
            turned.f_20883_ = TURNS[0];
            turned.f_20884_ = TURNS[1];
            turned = null;
        }
        if (!LEANED.isEmpty() && LEANED.remove(event.getEntity().m_19879_())) {
            event.getPoseStack().m_85849_();
        }
    }

    /** Where each user's shoulders were drawn this frame, in the view's own space: right x y z, left x y z. */
    static final Map<Integer, float[]> SHOULDERS = new HashMap<>();
    static final Map<Integer, Integer> SHOULDERS_AT = new HashMap<>();

    /** Reads where the posed body's shoulders are, for the arms drawn after it. Draws nothing. */
    public static final class Shoulders extends RenderLayer<AbstractClientPlayer, EntityModel<AbstractClientPlayer>> {
        public Shoulders(RenderLayerParent<AbstractClientPlayer, EntityModel<AbstractClientPlayer>> parent) {
            super(parent);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (RUNS.isEmpty() || !RUNS.containsKey(player.m_19879_()) || !(this.m_117386_() instanceof PlayerModel<?> model)) {
                return;
            }
            Matrix4f m = pose.m_85850_().m_252922_();
            float[] at = SHOULDERS.computeIfAbsent(player.m_19879_(), k -> new float[6]);
            for (int side = 0; side < 2; side++) {
                ModelPart arm = side == 0 ? model.f_102811_ : model.f_102812_;
                Vector3f v = m.transformPosition(new Vector3f(arm.f_104200_ / 16.0F, arm.f_104201_ / 16.0F, arm.f_104202_ / 16.0F));
                at[side * 3] = v.x;
                at[side * 3 + 1] = v.y;
                at[side * 3 + 2] = v.z;
            }
            SHOULDERS_AT.put(player.m_19879_(), frame);
        }
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        @SuppressWarnings({"rawtypes", "unchecked"})
        public static void addShoulders(EntityRenderersEvent.AddLayers event) {
            for (String skin : event.getSkins()) {
                LivingEntityRenderer renderer = event.getSkin(skin);
                if (renderer != null) {
                    renderer.m_115326_(new Shoulders(renderer));
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the drawing

    /** The skin's quads: into the player's own skin, lit as the player is. */
    public static final class SkinWriter implements GomuArm.Skin {
        public VertexConsumer buffer;
        public final float[] m = new float[12];
        public final float[] n = new float[9];
        public int light;

        @Override
        public void quad(double[] xyz, double[] normals, float[] uv, int[] rgb) {
            for (int k = 0; k < 4; k++) {
                int c = rgb[k];
                Bulk.vertex(this.buffer, this.m, this.n, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2],
                    ((c >> 16) & 255) / 255.0F, ((c >> 8) & 255) / 255.0F, (c & 255) / 255.0F, 1.0F, uv[k * 2] / 64.0F, uv[k * 2 + 1] / 64.0F,
                    OverlayTexture.f_118083_, this.light, (float) normals[k * 3], (float) normals[k * 3 + 1], (float) normals[k * 3 + 2]);
            }
        }
    }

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

    static final SkinWriter SKIN = new SkinWriter();
    static final Writer SINK = new Writer();

    /** The one pass's outs: the skin with the entities, what glows of the coat with the effects. */
    static final class Pass implements GomuScene.Out {
        boolean skin;
        boolean outer;

        @Override
        public GomuArm.Skin arm() {
            return this.skin ? SKIN : null;
        }

        @Override
        public GomuArm.Skin sleeve() {
            return this.skin && this.outer ? SKIN : null;
        }

        @Override
        public FireMesh.Sink coat() {
            return this.skin ? null : SINK;
        }
    }

    static final Pass PASS = new Pass();

    /** {@code user}'s Ryou colour round the coat when Ryou is on, else 0 (the Armament's black alone). */
    public static int rim(int user) {
        com.hexhaki.client.RemoteHakiStates.State state = com.hexhaki.client.RemoteHakiStates.get(user);
        return state != null && state.ryuo() ? com.hexhaki.piece.client.haki.RyouColors.aura(user) & 0xFFFFFF : 0;
    }

    /** Whether {@code user} has Armament or Ryou on, as this client knows it. */
    public static boolean coated(int user) {
        com.hexhaki.client.RemoteHakiStates.State state = com.hexhaki.client.RemoteHakiStates.get(user);
        return state != null && (state.armament() || state.ryuo());
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            frame++;
            return;
        }
        boolean skin = event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES;
        if (!skin && event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || RUNS.isEmpty() && (skin || BURSTS.isEmpty())) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        Camera camera = event.getCamera();
        Vec3 cam = camera.m_90583_();
        float partial = event.getPartialTick();
        double now = clock + partial;
        FireMesh.quality = Math.max(0.35, com.hexhaki.piece.client.fx.PieceFx.density());
        RenderType type = RenderType.m_269166_();
        try {
            if (skin) {
                Bulk.read(pose.m_85850_(), SKIN.m, SKIN.n);
                view = new Matrix4f(pose.m_85850_().m_252922_()).invert();
            } else {
                SINK.matrix = pose.m_85850_().m_252922_();
                SINK.buffer = buffers.m_6299_(type);
                PrismPass.begin(FireMesh.quality); // Star Gun's soft glows
            }
            for (Run r : RUNS.values()) {
                if (!(level.m_6815_(r.user) instanceof AbstractClientPlayer body) || body.m_20145_() || body.m_5833_()
                    || body.m_20238_(cam) > SEEN * SEEN && !self(r.user)) {
                    continue;
                }
                boolean slim = "slim".equals(body.m_108564_());
                PASS.skin = skin;
                RenderType own = null;
                if (skin) {
                    own = RenderType.m_110473_(r.star() ? com.hexhaki.piece.client.gear.NikaWhipClient.gearSkin(body) : body.m_108560_());
                    SKIN.buffer = buffers.m_6299_(own);
                    SKIN.light = LevelRenderer.m_109541_(level, BlockPos.m_274446_(body.m_20299_(partial)));
                }
                draw(minecraft, level, camera, cam, r, body, slim, now, partial);
                if (own != null) {
                    buffers.m_109912_(own);
                }
            }
            if (!skin) {
                bursts(cam, now);
                StarBend.trails(SINK, level, cam, partial);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: the Nika fruit's arms could not be drawn", failure);
            RUNS.clear();
            BURSTS.clear();
        }
        if (!skin && SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        if (!skin) {
            PrismPass.finish(buffers, pose);
        }
        SINK.buffer = null;
        SKIN.buffer = null;
    }

    /** From the view's own space back to the world beside the camera, this frame. */
    static Matrix4f view;

    static void bursts(Vec3 cam, double now) {
        for (Burst b : BURSTS) {
            double age = now - b.born();
            Vec3 at = b.at().m_82546_(cam);
            if (age < 0.0 || at.m_82556_() > SEEN * SEEN) {
                continue;
            }
            Vec3 w = b.way();
            switch (b.kind()) {
                case BANG -> GomuArt.bang(SINK, at.f_82479_, at.f_82480_, at.f_82481_, w.f_82479_, w.f_82480_, w.f_82481_, age, b.size(), b.rim(), b.seed());
                case JAB -> GomuArt.jab(SINK, at.f_82479_, at.f_82480_, at.f_82481_, w.f_82479_, w.f_82480_, w.f_82481_, age, b.size(), b.rim(), b.seed());
                case TURN -> GomuArt.turned(at.m_82553_() < 6.0 ? NEAR : SINK, at.f_82479_, at.f_82480_, at.f_82481_, age, b.seed());
                case THROUGH, SPENT -> StarArt.burst(at.m_82553_() < 5.0 ? NEAR : SINK, at.f_82479_, at.f_82480_, at.f_82481_, w.f_82479_, w.f_82480_, w.f_82481_, age,
                    b.kind() == THROUGH, b.rim() == 1, b.seed());
                default -> GomuArt.bounce(SINK, at.f_82479_, at.f_82480_, at.f_82481_, w.f_82479_, w.f_82480_, w.f_82481_, age, b.seed());
            }
        }
    }

    static final double[] S = new double[3];
    static final double[] L = new double[3];
    static final double[] M = new double[3];
    static final double[] UP = {0.0, 1.0, 0.0};
    static final double[] LOOK = new double[3];
    static final double[] SIDE = new double[3];
    static final double[] EYE = new double[3];
    static final double[] D = new double[3];
    static final GomuArm.Shape SHAPE = new GomuArm.Shape();

    /** Whether {@code r}'s user is this client's own, seen in the first person. */
    static boolean inside(Minecraft minecraft, Camera camera, Run r) {
        return self(r.user) && minecraft.f_91066_.m_92176_().m_90612_() && camera.m_90592_() == minecraft.f_91074_;
    }

    /** The shoulder the arm grows from, beside the camera ({@code out}): where the body was drawn, else where it stands. */
    static void shoulder(Camera camera, Vec3 cam, Run r, AbstractClientPlayer body, boolean left, boolean inside, float partial, double[] out) {
        if (inside) {
            Vector3f look = camera.m_253058_();
            Vector3f above = camera.m_253028_();
            Vector3f aside = camera.m_252775_(); // to the left of the view
            double side = left ? 0.34 : -0.34;
            out[0] = aside.x * side - above.x * 0.3 + look.x * 0.12;
            out[1] = aside.y * side - above.y * 0.3 + look.y * 0.12;
            out[2] = aside.z * side - above.z * 0.3 + look.z * 0.12;
            return;
        }
        float[] at = SHOULDERS.get(r.user);
        Integer when = SHOULDERS_AT.get(r.user);
        if (at != null && when != null && when == frame) {
            if (PASS.skin) {
                int k = left ? 3 : 0;
                Vector3f v = view.transformPosition(new Vector3f(at[k], at[k + 1], at[k + 2]));
                out[0] = v.x;
                out[1] = v.y;
                out[2] = v.z;
                double[] keep = KEPT.computeIfAbsent(r.user, id -> new double[6]);
                System.arraycopy(out, 0, keep, k, 3);
            } else {
                double[] keep = KEPT.get(r.user);
                if (keep != null) {
                    System.arraycopy(keep, left ? 3 : 0, out, 0, 3);
                    return;
                }
            }
            if (PASS.skin) {
                return;
            }
        }
        Vec3 pos = body.m_20318_(partial).m_82546_(cam);
        double yaw = Math.toRadians(facing(r, body, partial));
        double side = left ? 0.29 : -0.29;
        out[0] = pos.f_82479_ + Math.cos(yaw) * side;
        out[1] = pos.f_82480_ + 1.29;
        out[2] = pos.f_82481_ + Math.sin(yaw) * side;
    }

    /** The shoulders as the skin's pass found them this frame, for the effects' pass after it (its matrix may be another). */
    static final Map<Integer, double[]> KEPT = new HashMap<>();

    static void draw(Minecraft minecraft, ClientLevel level, Camera camera, Vec3 cam, Run r, AbstractClientPlayer body, boolean slim, double now,
                     float partial) {
        double t = now - r.born;
        if (t < 0.0 || t > r.over()) {
            return;
        }
        boolean inside = inside(minecraft, camera, r);
        double coat = !r.haki ? 0.0 : r.what == JET || r.what == FLY || r.what == BACK ? 1.0 : GomuClock.smooth(t / 5.0);
        if (r.star()) {
            coat = !r.haki ? 0.0 : r.what == STAR_WIND ? GomuClock.smooth(t / 14.0) : 1.0;
        }
        if (!PASS.skin && coat <= 0.0 && r.what != WIND && r.what != JET && r.what != FLY && r.what != STORM && !r.star()) {
            return; // nothing of it glows
        }
        int rim = coat > 0.0 ? rim(r.user) : 0;
        Vec3 look = body.m_20252_(partial);
        Vec3 eye = body.m_20299_(partial).m_82546_(cam);
        int detail = inside || eye.m_82556_() < 24 * 24 ? 2 : 1;
        LOOK[0] = look.f_82479_;
        LOOK[1] = look.f_82480_;
        LOOK[2] = look.f_82481_;
        if (r.what == STORM) {
            EYE[0] = eye.f_82479_;
            EYE[1] = eye.f_82480_;
            EYE[2] = eye.f_82481_;
            across(look, body.f_20885_);
            PASS.outer = false;
            double ending = r.ended < 0 ? -1.0 : now - r.ended;
            if (inside) {
                GomuScene.gatlingNear(PASS, EYE, LOOK, SIDE, TOP, t, Math.max(1.2, r.reach), r.seed, ending, slim, coat, rim, PASS.skin ? null : SINK);
                return;
            }
            shoulder(camera, cam, r, body, false, false, partial, S);
            shoulder(camera, cam, r, body, true, false, partial, L);
            GomuScene.gatling(PASS, S, L, EYE, LOOK, SIDE, TOP, t, Math.max(1.2, r.reach), r.seed, ending, slim, coat, rim, PASS.skin ? null : SINK);
            return;
        }
        GomuArm.thickness = inside ? GomuArm.NEAR : 1.0;
        try {
            arms(level, camera, cam, r, body, slim, inside, look, eye, t, coat, rim, detail, partial);
        } finally {
            GomuArm.thickness = 1.0;
        }
        if (r.what == FLY && !PASS.skin && r.lean != null && !inside) {
            Vec3 mid = body.m_20318_(partial).m_82520_(0, 0.95, 0).m_82546_(cam);
            GomuArt.dash(SINK, mid.f_82479_, mid.f_82480_, mid.f_82481_, r.lean.f_82479_, r.lean.f_82480_, r.lean.f_82481_, t, 0.9, r.seed);
        }
    }

    /** What is right beside the eye, clearer than the rest: the air's rings and streaks never fill the view of whoever throws the punch. */
    static final FireMesh.Sink NEAR = new FireMesh.Sink() {
        private final int[] c = new int[4];

        @Override
        public void quad(double[] xyz, int[] argb) {
            for (int k = 0; k < 4; k++) {
                double d = Math.sqrt(xyz[k * 3] * xyz[k * 3] + xyz[k * 3 + 1] * xyz[k * 3 + 1] + xyz[k * 3 + 2] * xyz[k * 3 + 2]);
                int a = (int) ((argb[k] >>> 24) * GomuClock.clamp(0.2 + 0.8 * (d - 0.8) / 6.0, 0.2, 1.0));
                this.c[k] = a << 24 | argb[k] & 0xFFFFFF;
            }
            SINK.quad(xyz, this.c);
        }
    };

    /** The one or two arms of every move but the Gatling. */
    static void arms(ClientLevel level, Camera camera, Vec3 cam, Run r, AbstractClientPlayer body, boolean slim, boolean inside, Vec3 look, Vec3 eye,
                     double t, double coat, int rim, int detail, float partial) {
        FireMesh.Sink air = inside ? NEAR : SINK;
        for (int side = 0; side < 2; side++) {
            boolean left = side == 1;
            if (!r.arm(left)) {
                continue;
            }
            shoulder(camera, cam, r, body, left, inside, partial, S);
            PASS.outer = body.m_36170_(left ? PlayerModelPart.LEFT_SLEEVE : PlayerModelPart.RIGHT_SLEEVE);
            if (inside) {
                Vector3f above = camera.m_253028_();
                TOP[0] = above.x;
                TOP[1] = above.y;
                TOP[2] = above.z;
            } else {
                TOP[0] = 0.0;
                TOP[1] = 1.0;
                TOP[2] = 0.0;
            }
            SHAPE.clear();
            if (r.star()) {
                star(level, cam, r, body, slim, inside, look, eye, t, coat, rim, detail, partial, left, air);
                continue;
            }
            switch (r.what) {
                case WIND -> {
                    to(eye.m_82549_(look.m_82490_(40.0)));
                    hold(GomuClock.pulled(t));
                    GomuScene.limb(PASS, S, M, D[0], D[1], D[2], TOP, -1.4, GomuClock.woundRadius(t), SHAPE, left, slim, coat, rim, detail);
                    if (!PASS.skin) {
                        GomuArt.wound(air, M[0], M[1], M[2], D[0], D[1], D[2], t, inside ? 0.6 : 0.8, r.seed);
                    }
                }
                case JET -> {
                    double far = to(r.to.m_82546_(cam));
                    double out = GomuClock.fist(t, r.reach);
                    if (out > GomuClock.REST) {
                        out = GomuClock.REST + (out - GomuClock.REST) * Math.max(0.0, far - GomuClock.REST) / Math.max(0.05, r.reach - GomuClock.REST);
                    }
                    hold(out);
                    GomuClock.shape(t, r.reach, SHAPE);
                    double size = GomuClock.radius(t, r.reach, r.charge);
                    GomuScene.limb(PASS, S, M, D[0], D[1], D[2], TOP, GomuClock.twist(t, r.reach), size, SHAPE, left, slim, coat, rim, detail);
                    if (!PASS.skin) {
                        if (!inside) {
                            GomuArt.pop(SINK, S[0], S[1], S[2], D[0], D[1], D[2], t, 0.42, r.seed);
                        }
                        GomuArt.torn(air, S[0], S[1], S[2], D[0], D[1], D[2], t, far, GomuClock.size(r.charge));
                    }
                }
                case GRAB, FLY -> {
                    Vec3 grip = grip(level, r, left ? 1 : 0, partial);
                    if (grip == null) {
                        return;
                    }
                    r.grips[side] = grip;
                    double far = to(grip.m_82546_(cam));
                    double k = r.what == FLY ? 1.0 : GomuClock.reached(t, r.reach);
                    hold(Math.max(GomuClock.PULLED, far * k));
                    if (r.what == GRAB) {
                        double held = t - GomuClock.grab(r.reach);
                        SHAPE.wave = held < 0.0 ? 0.12 * (1.0 - k) : 0.07 * Math.exp(-0.5 * held) * Math.cos(held * 2.4);
                        SHAPE.phase = t * 2.2;
                        SHAPE.by = -0.02 * far * k * GomuClock.clamp(1.0 - held / 3.0, 0.0, 1.0);
                    }
                    GomuScene.limb(PASS, S, M, D[0], D[1], D[2], TOP, left ? 0.35 : -0.35,
                        GomuClock.HAND + (GomuClock.ROCKET_FIST - GomuClock.HAND) * k, SHAPE, left, slim, coat, rim, detail);
                }
                case SWING -> {
                    r.grips[side] = r.to;
                    double far = to(r.to.m_82546_(cam));
                    double k = Math.min(1.0, t / GomuClock.rope(r.reach));
                    hold(Math.max(GomuClock.PULLED, (far - 0.12) * k));
                    double held = t - GomuClock.rope(r.reach);
                    SHAPE.wave = held < 0.0 ? 0.25 * (1.0 - k) : 0.1 * Math.exp(-0.35 * held) * Math.cos(held * 2.2);
                    SHAPE.phase = t * 2.0;
                    GomuScene.limb(PASS, S, M, D[0], D[1], D[2], TOP, 0.0, GomuClock.HAND + 0.05 * k, SHAPE, left, slim, coat, rim, detail);
                }
                default -> {
                    // on the way back from where it held on
                    double u = t / GomuClock.ROCKET_BACK;
                    if (r.grips[side] != null && u < 1.0) {
                        double far = to(r.grips[side].m_82546_(cam));
                        hold(Math.max(GomuClock.PULLED, far * (1.0 - Math.pow(u, 2.2))));
                        SHAPE.wave = 0.35 * Math.sin(Math.PI * u) * Math.min(1.0, far / 12.0);
                        SHAPE.phase = t * 2.4;
                        SHAPE.waves = Math.max(1.0, Math.min(4.0, far / 6.0));
                    } else {
                        to(eye.m_82549_(look.m_82490_(40.0)));
                        hold(GomuClock.settle(Math.max(0.0, t - GomuClock.ROCKET_BACK)));
                    }
                    GomuScene.limb(PASS, S, M, D[0], D[1], D[2], TOP, 0.0, GomuClock.HAND + 0.07 * Math.max(0.0, 1.0 - u), SHAPE, left, slim, coat, rim,
                        detail);
                }
            }
        }
    }

    static final double[] TOP = new double[3];
    private static final double[] PLACE = new double[3];

    /** Star Gun's arm, its fist and its light (gear/StarClock, gear/StarArt); the shoulder already in {@link #S}. */
    static void star(ClientLevel level, Vec3 cam, Run r, AbstractClientPlayer body, boolean slim, boolean inside, Vec3 look, Vec3 eye, double t,
                     double coat, int rim, int detail, float partial, boolean left, FireMesh.Sink air) {
        double fx;
        double fy;
        double fz;
        double size;
        double twist = 0.4;
        double turn = 0.0;
        if (r.what == STAR_WIND) {
            to(eye.m_82549_(look.m_82490_(40.0)));
            turn = 1.0;
            size = StarClock.swelling(t);
            twist = -0.6;
        } else if (r.what == STAR) {
            to(r.to.m_82546_(cam));
            turn = StarClock.turning(t);
            size = StarClock.thrown(t, r.reach);
            twist = -0.6 + 0.6 * Math.min(1.0, t / StarClock.out(r.reach));
        } else if (r.what == STAR_PRESS) {
            to(r.to.m_82546_(cam));
            size = StarClock.FULL * (1.0 + 0.03 * Math.sin(t * 2.6));
            twist = 0.4 * Math.min(1.0, t / StarClock.BEND);
        } else {
            D[0] = r.way.f_82479_;
            D[1] = r.way.f_82480_;
            D[2] = r.way.f_82481_;
            size = StarClock.shrinking(t, r.reach);
        }
        fx = D[0];
        fy = D[1];
        fz = D[2];
        if (inside) {
            // beside the eye the fist is held where it can be seen, small, and goes out from there
            if (r.what == STAR_WIND) {
                hold(0.64 + 0.02 * Math.sin(t * 2.7));
                size *= 0.42;
            } else if (r.what == STAR) {
                hold(Math.max(0.64, StarClock.fist(t, r.reach)));
            }
        } else if (r.what == STAR_WIND || r.what == STAR) {
            StarClock.drawn(r.what == STAR_WIND ? t : StarClock.WIND, PLACE);
            hold(r.what == STAR_WIND ? -PLACE[0] : StarClock.fist(t, r.reach));
            // away from the body, and up
            double flat = Math.max(1.0E-4, Math.sqrt(D[0] * D[0] + D[2] * D[2]));
            double ax = -D[2] / flat * (left ? -1.0 : 1.0);
            double az = D[0] / flat * (left ? -1.0 : 1.0);
            M[0] += ax * PLACE[1] * turn;
            M[1] += PLACE[2] * turn;
            M[2] += az * PLACE[1] * turn;
            if (r.what == STAR_WIND) {
                // the fist trails at the end of the arm flung back
                double x = M[0] - S[0];
                double y = M[1] - S[1];
                double z = M[2] - S[2];
                double l = Math.max(1.0E-4, Math.sqrt(x * x + y * y + z * z));
                fx = x / l;
                fy = y / l;
                fz = z / l;
            } else if (turn > 0.0) {
                double a = Math.PI * turn;
                fx = D[0] * Math.cos(a) + ax * Math.sin(a);
                fy = D[1] * Math.cos(a);
                fz = D[2] * Math.cos(a) + az * Math.sin(a);
                double l = Math.max(1.0E-4, Math.sqrt(fx * fx + fy * fy + fz * fz));
                fx /= l;
                fy /= l;
                fz /= l;
            }
        }
        if (r.what == STAR_PRESS) {
            hold(r.reach + StarClock.pressed(t));
            StarClock.taut(t, r.reach, SHAPE);
        } else if (r.what == STAR_BACK) {
            hold(StarClock.gone(t, r.reach, r.past));
            StarClock.slack(t, r.reach, r.past, SHAPE);
        }
        GomuScene.limb(PASS, S, M, fx, fy, fz, TOP, twist, size, SHAPE, left, slim, coat, rim, detail);
        if (PASS.skin) {
            return;
        }
        if (r.what == STAR_WIND) {
            StarArt.gather(air, M[0], M[1], M[2], fx, fy, fz, t, size, inside ? 0.45 : 1.0, r.haki, r.seed);
            return;
        }
        if (r.what == STAR_PRESS) {
            Vec3 at = r.to.m_82546_(cam);
            StarArt.press(SINK, at.f_82479_, at.f_82480_, at.f_82481_, D[0], D[1], D[2], t, r.haki, r.seed);
        }
        double since = clock + partial - r.thrown;
        if (since < StarClock.out(r.flown) + 12.0) {
            StarArt.flight(air, S[0], S[1], S[2], D[0], D[1], D[2], since, r.what == STAR ? r.reach : r.flown, r.haki, r.seed);
        }
    }

    /** The unit way from the shoulder ({@link #S}) to {@code at} (beside the camera), into {@link #D}; how far it is. */
    static double to(Vec3 at) {
        double x = at.f_82479_ - S[0];
        double y = at.f_82480_ - S[1];
        double z = at.f_82481_ - S[2];
        double l = Math.max(1.0E-4, Math.sqrt(x * x + y * y + z * z));
        D[0] = x / l;
        D[1] = y / l;
        D[2] = z / l;
        return l;
    }

    /** The fist's middle {@code d} along the way. */
    static void hold(double d) {
        for (int k = 0; k < 3; k++) {
            M[k] = S[k] + D[k] * d;
        }
    }

    /** Square to the look: the way to the user's right ({@link #SIDE}) and up ({@link #TOP}), {@code yaw} its head's (degrees). */
    static void across(Vec3 look, float yaw) {
        double flat = Math.sqrt(look.f_82479_ * look.f_82479_ + look.f_82481_ * look.f_82481_);
        double y = Math.toRadians(yaw);
        SIDE[0] = flat < 1.0E-3 ? -Math.cos(y) : -look.f_82481_ / flat;
        SIDE[1] = 0.0;
        SIDE[2] = flat < 1.0E-3 ? -Math.sin(y) : look.f_82479_ / flat;
        // right x look = up
        TOP[0] = SIDE[1] * look.f_82481_ - SIDE[2] * look.f_82480_;
        TOP[1] = SIDE[2] * look.f_82479_ - SIDE[0] * look.f_82481_;
        TOP[2] = SIDE[0] * look.f_82480_ - SIDE[1] * look.f_82479_;
    }

    /** Where a hand holds the Rocket's body in the world: {@code side} 0 its right hand, 1 its left, 2 the middle between them. */
    static Vec3 grip(ClientLevel level, Run r, int side, float partial) {
        Entity target = level.m_6815_(r.target);
        Entity user = level.m_6815_(r.user);
        if (target == null || user == null) {
            return null;
        }
        Vec3 mid = target.m_20318_(partial).m_82520_(0, target.m_20206_() * (side == 2 ? 0.5 : 0.66), 0);
        if (side == 2) {
            return mid;
        }
        Vec3 way = mid.m_82546_(user.m_20318_(partial).m_82520_(0, 1.0, 0));
        double l = Math.sqrt(way.f_82479_ * way.f_82479_ + way.f_82481_ * way.f_82481_);
        double wx = l < 1.0E-3 ? 0.0 : way.f_82479_ / l;
        double wz = l < 1.0E-3 ? 1.0 : way.f_82481_ / l;
        double out = Math.min(1.2, target.m_20205_() * 0.5) + 0.04;
        double s = side == 1 ? 1.0 : -1.0;
        // to the user's left: (wz, 0, -wx)
        return mid.m_82520_(wz * out * s - wx * out * 0.5, 0, -wx * out * s - wz * out * 0.5);
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        RUNS.clear();
        BURSTS.clear();
        SHOULDERS.clear();
        SHOULDERS_AT.clear();
        KEPT.clear();
        java.util.Arrays.fill(COOL, 0L);
        roped = false;
        flung = false;
        zip = false;
    }
}
