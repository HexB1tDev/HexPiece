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
package com.hexhaki.piece.client.fist;

import com.hexhaki.piece.clash.Attack;
import com.hexhaki.piece.clash.ClashMesh;
import com.hexhaki.piece.clash.ClashMight;
import com.hexhaki.piece.clash.ClashOutcome;
import com.hexhaki.piece.clash.WillStones;
import com.hexhaki.piece.client.LoopSound;
import com.hexhaki.piece.client.dragon.DragonCamera;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.gura.GuraFx;
import com.hexhaki.piece.client.haki.ConquerorClashFx;
import com.hexhaki.piece.client.haki.GustFx;
import com.hexhaki.piece.client.haki.HakiBolts;
import com.hexhaki.piece.client.npc.StylePoser;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.clash.ClashShake;
import com.hexhaki.piece.fist.KingArt;
import com.hexhaki.piece.fist.KingRules.Coat;
import com.hexhaki.piece.fist.MeetArt;
import com.hexhaki.piece.fist.MeetCamera;
import com.hexhaki.piece.fist.MeetPath;
import com.hexhaki.piece.fist.MeetRules;
import com.hexhaki.piece.gura.QuakeArt;
import com.hexhaki.piece.haki.HakiColour;
import com.hexhaki.piece.ironfist.IronSounds;
import com.hexhaki.piece.network.C2SConquerorTap;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CFistClash;
import com.hexhaki.piece.npc.Warlord;
import com.hexhaki.piece.npc.WarlordWill;
import com.hexhaki.piece.style.StyleRig;
import com.hexhaki.piece.ui.ClashBarView;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Two fists meeting, on the clients (server/FistClash sends it, fist/MeetRules has the clock). Both bodies are placed by the path the server
 * laid and the clock alone, each tick after the game has moved them, their legs running as they run; what is seen is fist/MeetArt's, the
 * ground's slabs, the stones (clash/WillStones) and the lightning (client/haki/HakiBolts). For the two it is filmed (fist/MeetCamera), in the
 * third person and back to their own camera after it, with the bar of a clash over it (ui/ClashBarView) and every M1 a tap of the tug.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class MeetFx {
    private static final double FAR = 128.0;
    /** The fists are this high over the feet (blocks). */
    private static final double FISTS = 1.27;

    /** One of them as this client knows it. */
    private static final class Meet {
        S2CFistClash last;
        MeetPath path;
        long born;
        double v;
        double was;
        double shown;
        int won;
        /** The clock's tick the bar was won (or the time ran out: {@code draw}) and the fist went through, -1 not yet. */
        long decided = -1;
        long ended = -1;
        boolean draw;
        double might;
        Vec3 floor;
        GuraFx.Lie slabs;
        GuraFx.Lie stones;
        /** Each side's legs: where the game's walk was as it began, how far the leap back takes it, how wide they stood last tick. */
        final double[] began = {Double.NaN, Double.NaN};
        final double[] falls = new double[2];
        final float[] stride = new float[2];
        boolean touched;

        double age(float partial) {
            return clock - this.born + partial;
        }

        double shown(float partial) {
            return this.was + (this.shown - this.was) * partial;
        }
    }

    private static final Map<Integer, Meet> MEETS = new HashMap<>();
    private static final GustFx.Writer SINK = new GustFx.Writer();
    private static long clock;
    private static double tapLight;
    private static int seq;
    /** The player's own camera type before the scene took it. */
    private static CameraType saved;

    private MeetFx() {
    }

    public static void accept(S2CFistClash m) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return;
        }
        Meet e = MEETS.get(m.id());
        if (m.phase() == S2CFistClash.GONE) {
            MEETS.remove(m.id());
            return;
        }
        if (e == null) {
            if (m.path() == null || m.phase() == S2CFistClash.END) {
                return; // come near in the middle of it: the path is on its way
            }
            e = new Meet();
            e.path = m.path();
            e.born = clock - m.age();
            e.v = e.was = e.shown = m.v();
            e.might = MeetRules.might(m.strengthA(), m.strengthB());
            MEETS.put(m.id(), e);
            ground(e, m.id());
        }
        e.last = m;
        e.v = m.v();
        if ((m.phase() == S2CFistClash.WON || m.phase() == S2CFistClash.DRAW) && e.decided < 0) {
            e.decided = clock;
            e.draw = m.phase() == S2CFistClash.DRAW;
            e.won = e.draw ? 0 : m.v() >= 0.0F ? 1 : -1;
        }
        if (m.phase() == S2CFistClash.END && e.ended < 0) {
            e.ended = clock;
            if (e.decided < 0) {
                e.decided = clock;
                e.won = m.v() >= 1.0F ? 1 : m.v() <= -1.0F ? -1 : 0;
                e.draw = e.won == 0;
            }
            Vec3 at = fists(e, 0.0F);
            int a = m.colorA();
            int b = m.colorB();
            if (m.tierA() >= MeetRules.CONQUEROR || m.tierB() >= MeetRules.CONQUEROR) {
                HakiBolts.clash(level, at.f_82479_, at.f_82480_, at.f_82481_, FISTS, (float) (2.4 * (1.0 + 0.3 * e.might)), e.won < 0 ? b : a, e.won > 0 ? a : b,
                    m.id() * 31L + clock);
            }
        }
    }

    /** How the ground lies under them: its slabs and its stones, looked up once. */
    private static void ground(Meet e, int seed) {
        Vec3 middle = new Vec3(e.path.mx(), e.path.height(0.0), e.path.mz());
        e.floor = GuraFx.ground(middle, 1.0, 3.0);
        if (e.floor == null) {
            return;
        }
        e.slabs = GuraFx.lie(e.floor, QuakeArt::blowSlab, QuakeArt.BLOW_SLABS, MeetArt.broken(e.might), seed);
        int stones = WillStones.count(e.might);
        if (stones > 0) {
            e.stones = GuraFx.lie(e.floor, WillStones::place, stones, MeetArt.round(e.path.backA() + e.path.backB()), seed);
        }
    }

    /** The middle of the two fists. */
    private static Vec3 fists(Meet e, float partial) {
        double along = e.age(partial) < e.path.meets() ? 0.0 : MeetRules.given(e.shown(partial));
        return new Vec3(e.path.mx() + e.path.ux() * along, e.path.height(along) + FISTS, e.path.mz() + e.path.uz() * along);
    }

    // ------------------------------------------------------------------------------------------------------ for the two of it

    /** One's own (null: none). */
    private static Meet mine() {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (self == null || MEETS.isEmpty()) {
            return null;
        }
        for (Meet e : MEETS.values()) {
            if (e.last.a() == self.m_19879_() || e.last.b() == self.m_19879_()) {
                return e;
            }
        }
        return null;
    }

    private static boolean isA(Meet e) {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self != null && e.last.a() == self.m_19879_();
    }

    /** Whether one's own side won it. */
    private static boolean won(Meet e) {
        return e.won != 0 && e.won > 0 == isA(e);
    }

    /** Whether one is in it: the body is its own, every M1 a tap (client/BodyLock). The winner stands a moment longer. */
    public static boolean inIt() {
        Meet e = mine();
        return e != null && (e.ended < 0 || won(e) && clock - e.ended < MeetRules.AFTER);
    }

    public static void tap() {
        Meet e = mine();
        if (e == null || e.decided >= 0 || e.age(0.0F) < e.path.meets() + MeetRules.TELLS) {
            return;
        }
        PieceNetwork.toServer(new C2SConquerorTap(++seq));
        tapLight = 1.0;
    }

    /** Whether one's own scene is still filmed: a beaten one is let go of as the fist goes through. */
    private static Meet filmed() {
        Meet e = mine();
        return e != null && (e.ended < 0 || won(e) && clock - e.ended <= MeetRules.AFTER + MeetCamera.OUT) ? e : null;
    }

    // ------------------------------------------------------------------------------------------------------ each tick

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        tapLight = Math.max(0.0, tapLight - 0.2);
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ == null) {
            MEETS.clear();
            restore(minecraft);
            return;
        }
        if (MEETS.isEmpty()) {
            restore(minecraft);
            return;
        }
        MEETS.values().removeIf(e -> e.ended >= 0 ? clock - e.ended > 40 : e.age(0.0F) > e.path.meets() + MeetRules.TELLS + MeetRules.GAME_MOST + 100);
        for (Meet e : MEETS.values()) {
            try {
                step(minecraft.f_91073_, e);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "MeetFx.tick");
            }
        }
        Meet own = filmed();
        if (own != null) {
            if (saved == null) {
                saved = minecraft.f_91066_.m_92176_();
            }
            if (minecraft.f_91066_.m_92176_() != CameraType.THIRD_PERSON_BACK) {
                minecraft.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK);
            }
        } else {
            restore(minecraft);
        }
    }

    private static void restore(Minecraft minecraft) {
        if (saved != null) {
            minecraft.f_91066_.m_92157_(saved);
            saved = null;
        }
    }

    /** The player's own camera type, the scene's hold on it let go of (client/BodyLock, as the beaten one is knocked down): {@code now} without a scene. */
    public static CameraType own(CameraType now) {
        CameraType mine = saved == null ? now : saved;
        saved = null;
        return mine;
    }

    private static void step(ClientLevel level, Meet e) {
        e.was = e.shown;
        e.shown += (e.v - e.shown) * (e.decided >= 0 ? 0.6 : 0.35);
        double age = e.age(0.0F);
        if (e.ended >= 0) {
            if (e.won != 0 && clock - e.ended < MeetRules.AFTER && level.m_6815_(e.won > 0 ? e.last.a() : e.last.b()) instanceof LivingEntity winner) {
                legs(winner, e, e.won > 0 ? 0 : 1, age); // he stands into his blow until he lets the fist down
                turned(winner, e, e.won > 0, age);
            }
            return;
        }
        carry(level.m_6815_(e.last.a()), e, true, age);
        carry(level.m_6815_(e.last.b()), e, false, age);
        double since = age - e.path.meets();
        if (since < 0.0) {
            return;
        }
        Vec3 at = fists(e, 1.0F);
        if (!e.touched) {
            e.touched = true;
            Meet held = e;
            Entity near = level.m_6815_(e.last.a());
            LoopSound.play(IronSounds.RUMBLE, near, (float) (0.5 + 0.3 * e.might), 0.8F, true, true, 1.0, () -> MEETS.containsValue(held) && held.ended < 0);
        }
        boolean lightning = e.last.tierA() >= MeetRules.CONQUEROR || e.last.tierB() >= MeetRules.CONQUEROR;
        if (lightning && (long) since % 13L == 0L) {
            int a = e.won < 0 ? e.last.colorB() : e.last.tierA() >= MeetRules.CONQUEROR ? e.last.colorA() : e.last.colorB();
            int b = e.won > 0 ? e.last.colorA() : e.last.tierB() >= MeetRules.CONQUEROR ? e.last.colorB() : e.last.colorA();
            HakiBolts.clash(level, at.f_82479_, at.f_82480_, at.f_82481_, FISTS, (float) (0.3 + 0.35 * e.might), a, b, e.last.id() * 71L + (long) since);
        }
    }

    /** A body set where it is at this tick, turned to the other, its legs running as fast as it goes. */
    private static void carry(Entity entity, Meet e, boolean a, double age) {
        if (!(entity instanceof LivingEntity body)) {
            return;
        }
        double[] at = new double[3];
        double[] was = new double[3];
        e.path.feet(a, age, e.shown, at);
        e.path.feet(a, age - 1.0, e.was, was);
        body.m_6034_(at[0], at[1], at[2]);
        body.f_19854_ = body.f_19790_ = was[0];
        body.f_19855_ = body.f_19791_ = was[1];
        body.f_19856_ = body.f_19792_ = was[2];
        body.m_20256_(Vec3.f_82478_);
        turned(body, e, a, age);
        legs(body, e, a ? 0 : 1, age);
    }

    /** The game's own walk set to where fist/MeetRules has it: the leap's steps, the wide stance, the charge's strides, the stance again. */
    private static void legs(LivingEntity body, Meet e, int side, double age) {
        // (a warlord's legs swing the slower the taller he is: client/npc/WarlordRenderer)
        double tall = body instanceof Warlord w ? w.who().size : 1.0;
        double ran = body.f_267362_.m_267590_(1.0F) / tall;
        if (Double.isNaN(e.began[side])) {
            e.falls[side] = MeetRules.falls(ran);
            e.began[side] = ran - MeetRules.walked(age, e.path.meets(), e.falls[side]);
        }
        float stride = (float) (e.ended < 0 ? MeetRules.stride(age, e.path.meets(), e.falls[side]) : MeetRules.stands(clock - e.decided));
        // the game has let the legs run down this tick (the body did not move by itself): the steps they are short of are added, then both
        // ends of the tick are given their strides
        float short_ = (float) ((e.began[side] + MeetRules.walked(age, e.path.meets(), e.falls[side]) - ran) * tall);
        body.f_267362_.m_267771_(short_);
        body.f_267362_.m_267566_(short_, 0.0F);
        body.f_267362_.m_267771_(e.stride[side]);
        body.f_267362_.m_267566_(0.0F, 1.0F);
        body.f_267362_.m_267771_(stride);
        e.stride[side] = stride;
    }

    private static final double[] EYES = new double[2];

    /** A body turned to the other at tick {@code age}, its eyes on them however a player's clip leans and turns it. */
    private static void turned(LivingEntity body, Meet e, boolean a, double age) {
        float yaw = e.path.yaw(a);
        eyes(body, e, a, age - 1.0);
        float upWas = (float) EYES[0];
        float sideWas = (float) EYES[1];
        eyes(body, e, a, age);
        body.m_146922_(yaw);
        body.f_19859_ = yaw;
        body.m_146926_((float) EYES[0]);
        body.f_19860_ = upWas;
        body.f_20883_ = yaw;
        body.f_20884_ = yaw;
        body.f_20885_ = yaw + (float) EYES[1];
        body.f_20886_ = yaw + sideWas;
    }

    private static void eyes(LivingEntity body, Meet e, boolean a, double age) {
        EYES[0] = 0.0;
        EYES[1] = 0.0;
        double over = e.decided < 0 ? -1.0 : age - (e.decided - e.born);
        if (body instanceof Player) {
            MeetRules.Beat beat = MeetRules.beat(age, e.path.meets(), e.draw ? -1.0 : over, e.won > 0 == a);
            float[] trunk = StylePoser.sample(beat.clip(), (float) beat.tick())[StyleRig.BODY];
            MeetRules.eyes(trunk[3], trunk[4], trunk[6], age, over, EYES);
        } else if (body instanceof Warlord w && WarlordWill.fist(w.act())) {
            float[] trunk = StylePoser.warlord(WarlordWill.clip(w.who(), w.act()), w.actTicks(0.0F))[StyleRig.BODY];
            MeetRules.eyes(trunk[3], trunk[4], trunk[6] * 0.5, age, over, EYES); // (his body leans by half its bend)
        }
    }

    // ------------------------------------------------------------------------------------------------------ the camera

    /** Its place, what it looks at and the field of view (in {@code wide}) this frame, or null for the player's own. */
    private static Vec3[] shot(Entity self, float partial, double[] wide) {
        Meet e = filmed();
        if (e == null || self != Minecraft.m_91087_().f_91074_) {
            return null;
        }
        boolean a = isA(e);
        double age = e.age(partial);
        double side = a ? 1.0 : -1.0;
        Vec3 fists = fists(e, partial);
        double[] eye = new double[3];
        double[] look = new double[3];
        double won = e.decided < 0 ? Double.NaN : e.decided - e.born;
        wide[0] = MeetCamera.at(age, e.path.meets(), won, new double[] {fists.f_82479_, fists.f_82480_, fists.f_82481_}, new double[] {e.path.ux() * side, 0.0, e.path.uz() * side},
            e.path.backA() + e.path.backB(), e.might, eye, look);
        Vec3 from = new Vec3(eye[0], eye[1], eye[2]);
        Vec3 to = new Vec3(look[0], look[1], look[2]);
        double out = e.ended < 0 ? 0.0 : (clock - e.ended + partial - MeetRules.AFTER) / MeetCamera.OUT;
        double own = Math.max(1.0 - smooth(age / MeetCamera.IN), smooth(out));
        if (own > 0.0) {
            Vec3 head = self.m_20299_(partial);
            Vec3 behind = head.m_82546_(self.m_20252_(partial).m_82490_(4.0));
            from = from.m_82549_(behind.m_82546_(from).m_82490_(own));
            to = to.m_82549_(head.m_82546_(to).m_82490_(own));
        }
        wide[1] = own;
        return new Vec3[] {DragonCamera.shot(self, to, from), to};
    }

    private static final double[] WIDE = new double[2];

    /** client/dragon/DragonCamera: one's own camera through it, or null. */
    public static Vec3 camera(Entity entity, float partial) {
        if (MEETS.isEmpty() || Minecraft.m_91087_().f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            return null;
        }
        Vec3[] s = shot(entity, partial, WIDE);
        return s == null ? null : s[0];
    }

    @SubscribeEvent
    public static void angles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (MEETS.isEmpty() || minecraft.f_91074_ == null || minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            return;
        }
        Meet e = mine();
        if (e != null && inIt()) {
            turned(minecraft.f_91074_, e, isA(e), e.age(0.0F)); // (whatever the mouse did since the tick)
        }
        Vec3[] s = shot(minecraft.f_91074_, (float) event.getPartialTick(), WIDE);
        if (s == null) {
            return;
        }
        Vec3 to = s[1].m_82546_(s[0]);
        double flat = Math.sqrt(to.f_82479_ * to.f_82479_ + to.f_82481_ * to.f_82481_);
        if (flat < 1.0E-4) {
            return;
        }
        event.setYaw((float) Math.toDegrees(Math.atan2(-to.f_82479_, to.f_82481_)));
        event.setPitch((float) Math.max(-89.0, Math.min(89.0, -Math.toDegrees(Math.atan2(to.f_82480_, flat)))));
    }

    /** The view of the two and of whoever is near shaken (clash/ClashShake), whatever camera they see it with, after the scene's own has set it. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void shake(ViewportEvent.ComputeCameraAngles event) {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (MEETS.isEmpty() || self == null) {
            return;
        }
        float partial = (float) event.getPartialTick();
        double amp = 0.0;
        for (Meet e : MEETS.values()) {
            boolean in = e.last.a() == self.m_19879_() || e.last.b() == self.m_19879_();
            double felt = in ? 1.0 : ClashShake.felt(self.m_20182_().m_82554_(fists(e, partial)));
            amp = Math.max(amp, felt * ClashShake.size(e.age(partial) - e.path.meets(), e.ended < 0 ? -1.0 : clock - e.ended + partial, e.might));
        }
        com.hexhaki.piece.client.haki.ConquerorClashFx.shaken(event, amp, clock + partial);
    }

    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (MEETS.isEmpty() || self == null || !event.usedConfiguredFov() || Minecraft.m_91087_().f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            return;
        }
        if (shot(self, (float) event.getPartialTick(), WIDE) != null) {
            event.setFOV(WIDE[0] + (event.getFOV() - WIDE[0]) * WIDE[1]);
        }
    }

    private static double smooth(double v) {
        double t = Math.max(0.0, Math.min(1.0, v));
        return t * t * (3.0 - 2.0 * t);
    }

    // ------------------------------------------------------------------------------------------------------ what is seen

    private static Coat coat(int tier) {
        return tier >= MeetRules.RYOU ? Coat.RYOU : tier == MeetRules.ARMAMENT ? Coat.ARMAMENT : Coat.BARE;
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || MEETS.isEmpty()) {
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
        SINK.buffer = buffers.m_6299_(type);
        SINK.matrix = pose.m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        try {
            for (Meet e : MEETS.values()) {
                Vec3 at = fists(e, partial);
                if (at.m_82557_(cam) < FAR * FAR) {
                    draw(level, e, at, cam, partial);
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "MeetFx.stage"); // a look never stops the game
        }
        buffers.m_109912_(type);
        SINK.buffer = null;
    }

    private static void draw(ClientLevel level, Meet e, Vec3 at, Vec3 cam, float partial) {
        S2CFistClash m = e.last;
        double age = e.age(partial);
        double since = age - e.path.meets();
        int coreA = KingFx.core(coat(m.tierA()), m.colorA());
        int coreB = KingFx.core(coat(m.tierB()), m.colorB());
        double burst = e.ended < 0 ? -1.0 : clock - e.ended + partial;
        boolean filmed = filmed() == e;
        if (since < 0.0) {
            double charge = Math.min(1.0, age / MeetRules.GATHER);
            fist(level.m_6815_(m.a()), e, true, cam, charge, age, coat(m.tierA()), m.colorA(), coreA, m.id(), partial);
            fist(level.m_6815_(m.b()), e, false, cam, charge, age + 3.0, coat(m.tierB()), m.colorB(), coreB, m.id() + 1, partial);
        }
        for (int side = 0; side < 2 && since < MeetArt.KICKS; side++) {
            boolean a = side == 0;
            charge(e, a, cam, age, a ? m.colorA() : m.colorB(), a ? coreA : coreB, m.id() + side);
        }
        if (e.floor != null) {
            double x = e.floor.f_82479_ - cam.f_82479_;
            double y = e.floor.f_82480_ - cam.f_82480_;
            double z = e.floor.f_82481_ - cam.f_82481_;
            if (since >= 0.0) {
                double[] heights = e.slabs.heights();
                if (filmed) {
                    // none of them stands up between the camera and the two of them
                    heights = heights.clone();
                    for (int k = 0; k < heights.length; k++) {
                        double[] slab = QuakeArt.blowSlab(m.id(), k, MeetArt.broken(e.might));
                        double l = Math.max(1.0E-6, Math.hypot(x, z));
                        if (Math.cos(slab[0]) * -x / l + Math.sin(slab[0]) * -z / l > 0.2) {
                            heights[k] = Double.NaN;
                        }
                    }
                }
                MeetArt.floor(SINK, x, y, z, e.might, since, burst, m.id(), heights, e.slabs.colours());
            }
            if (e.stones != null) {
                WillStones.draw(SINK, x, y, z, MeetArt.round(e.path.backA() + e.path.backB()), e.might, age * 1.6, burst, m.id(), e.stones.heights(), e.stones.colours(), filmed ? FISTS : Double.NaN);
            }
        }
        if (since < 0.0) {
            return;
        }
        double x = at.f_82479_ - cam.f_82479_;
        double y = at.f_82480_ - cam.f_82480_;
        double z = at.f_82481_ - cam.f_82481_;
        if (burst < 0.0) {
            double over = e.decided < 0 ? 0.0 : Math.min(1.0, (clock - e.decided + partial) / MeetRules.BREAKS);
            MeetArt.held(SINK, x, y, z, e.path.ux(), 0.0, e.path.uz(), since, e.shown(partial), over, e.might, m.colorA(), coreA, m.colorB(), coreB, m.id());
            return;
        }
        double way = e.won < 0 ? -1.0 : 1.0;
        int rgb = e.won < 0 ? m.colorB() : m.colorA();
        if (!e.draw) {
            KingArt.punch(SINK, x, y, z, e.path.ux() * way, 0.0, e.path.uz() * way, 18.0, 32.0, burst, 1.0, rgb, e.won < 0 ? coreB : coreA, m.id() + 9);
        }
        ClashMesh.draw(SINK, new ClashMesh.Clash(x, y, z, e.path.ux() * way, 0.0, e.path.uz() * way, 2.4F, ClashOutcome.Kind.OVERWHELMING, 0, m.tierA() >= MeetRules.RYOU,
            m.tierB() >= MeetRules.RYOU, false, 0xFF000000 | rgb, 0xFF000000 | (e.draw ? m.colorB() : rgb), Attack.Look.PLAIN, Attack.Look.PLAIN, FISTS, m.id() + 4,
            ClashMight.MOST, e.slabs == null ? null : e.slabs.colours()), burst);
    }

    /** What one side's leap, launch and charge do to the ground and the air: each where it happens, nothing along the way. */
    private static void charge(Meet e, boolean a, Vec3 cam, double age, int rgb, int core, int seed) {
        double way = a ? 1.0 : -1.0;
        double ux = e.path.ux() * way;
        double uz = e.path.uz() * way;
        double[] feet = new double[3];
        e.path.feet(a, MeetRules.GATHER, 0.0, feet);
        MeetArt.kick(SINK, feet[0] - cam.f_82479_, feet[1] - cam.f_82480_, feet[2] - cam.f_82481_, ux, uz, age - MeetRules.BACK, 0.35, e.might, rgb, core, seed + 40);
        MeetArt.kick(SINK, feet[0] - cam.f_82479_, feet[1] - cam.f_82480_, feet[2] - cam.f_82481_, ux, uz, age - MeetRules.GATHER, 1.0, e.might, rgb, core, seed + 50);
        if (age > MeetRules.GATHER && age < e.path.meets()) {
            e.path.feet(a, age, 0.0, feet);
            MeetArt.wave(SINK, feet[0] - cam.f_82479_, feet[1] - cam.f_82480_, feet[2] - cam.f_82481_, ux, uz, (age - MeetRules.GATHER) / e.path.run(), age, e.might, rgb, core, seed);
        }
    }

    /** The force gathering on a drawn-back fist: where a player's clip has it, a warlord's about where his is. */
    private static void fist(Entity entity, Meet e, boolean a, Vec3 cam, double charge, double time, Coat coat, int rgb, int core, int seed, float partial) {
        Vec3 at;
        Vec3 way;
        if (entity instanceof Player player) {
            KingFx.hold(SINK, player, cam, charge, time, coat, rgb, core, seed, partial);
            return;
        } else if (entity != null) {
            double side = a ? 1.0 : -1.0;
            double k = entity.m_20206_() / 1.8;
            way = new Vec3(e.path.ux() * side, 0.0, e.path.uz() * side);
            at = entity.m_20318_(partial).m_82549_(new Vec3(-way.f_82481_, 0.0, way.f_82479_).m_82490_(0.45 * k)).m_82549_(way.m_82490_(-0.4 * k)).m_82520_(0.0, 0.95 * k, 0.0);
        } else {
            return;
        }
        KingArt.hold(SINK, at.f_82479_ - cam.f_82479_, at.f_82480_ - cam.f_82480_, at.f_82481_ - cam.f_82481_, way.f_82479_, way.f_82480_, way.f_82481_, charge, time, coat, rgb, core, seed);
    }

    // ------------------------------------------------------------------------------------------------------ the bar

    private static final ClashBarView.State BAR = new ClashBarView.State();

    private static void hud(net.minecraft.client.gui.GuiGraphics graphics, int width, int height, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        Meet e = mine();
        if (e == null || minecraft.f_91074_ == null || minecraft.f_91073_ == null) {
            return;
        }
        double since = e.age(partial) - e.path.meets();
        double over = e.decided < 0 ? -1.0 : clock - e.decided + partial;
        if (since < 0.0 || over > 40.0) {
            return;
        }
        boolean a = isA(e);
        S2CFistClash m = e.last;
        ClashBarView.State s = BAR;
        s.mine = a ? e.shown(partial) : -e.shown(partial);
        s.myColor = (a ? m.colorA() : m.colorB()) | 0xFF000000;
        s.foeColor = (a ? m.colorB() : m.colorA()) | 0xFF000000;
        s.myName = minecraft.f_91074_.m_36316_().getName();
        s.foeName = ConquerorClashFx.name(minecraft.f_91073_.m_6815_(a ? m.b() : m.a()));
        s.shown = Math.min(1.0, since / MeetRules.TELLS);
        s.age = since;
        s.tap = tapLight;
        s.left = (int) Math.max(0, Math.ceil((MeetRules.TELLS + MeetRules.GAME_MOST - since) / 20.0));
        s.won = e.won == 0 ? 0 : won(e) ? 1 : -1;
        s.since = e.won == 0 ? -1.0 : over;
        s.draw = e.draw;
        ClashBarView.draw(new GuiCanvas(graphics, minecraft.f_91062_, null), width, height, s);
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        MEETS.clear();
        restore(Minecraft.m_91087_());
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerFistClashOverlay(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("hexpiece_fist_clash", (gui, graphics, partialTick, width, height) -> hud(graphics, width, height, partialTick));
        }
    }
}
