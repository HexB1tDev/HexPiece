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
package com.hexhaki.piece.client.npc;

import com.hexhaki.piece.client.cosy.LoveFx;
import com.hexhaki.piece.client.dragon.DragonCamera;
import com.hexhaki.piece.client.fx.Glow;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.cosy.LoveSounds;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.fleet.DecorCues;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.Kiss;
import com.hexhaki.piece.npc.KissCamera;
import com.hexhaki.piece.npc.NearGame;
import com.hexhaki.piece.npc.KissArt;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * A kiss or a hug as every client sees it (server/RomanceActs tells when it begins and how it ends, S2CUoFx kinds {@link Kiss#FX} on). On
 * every screen the partner is kept at its place in front of the player, tick for tick (on a moving deck, too), both bodies square to one
 * another, so that the two halves of the scene (npc/KissTable, the player's clip) meet; and its hearts ({@link KissArt}). On the player's
 * own: the camera sweeps out to the side of the two of them, drifts about them and comes back, the keys, the look and the bars held.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class KissFx {
    /** One scene: who, which, the way the player faces, when it began and (a kiss on the lips let go) ended, on {@link #clock}. */
    static final class Run {
        final int npc;
        final int player;
        final Kiss kiss;
        final float yaw;
        final long born;
        /** The partner's way off as it began; the player's look then. */
        Vec3 from;
        float look;
        float pitch;
        long parted = -1;
        /** Which side the camera takes (0: not yet chosen). */
        int side;
        /** Hand in hand (npc/NearGame): one scene after another, this one come out of the last; what has come of it, how warm they are, their wish. */
        boolean near;
        boolean goesOn;
        NearGame.Event came = NearGame.Event.NONE;
        double warmth;
        Kiss wish;
        /** How many of its sounds were heard (cosy/LoveSounds). */
        int cue;
        /** The scene's camera, from where the one before had it, turned by the mouse. */
        final KissCamera film;

        Run(int npc, int player, Kiss kiss, float yaw, long born) {
            this.npc = npc;
            this.player = player;
            this.kiss = kiss;
            this.yaw = yaw;
            this.born = born;
            this.film = new KissCamera(kiss);
        }

        /** The tick it is over at (from its birth); hand in hand, another follows. */
        double over() {
            if (this.near && this.kiss != Kiss.LETGO) {
                return 1.0E5;
            }
            return this.parted >= 0 ? this.parted - this.born + Gesture.PARTED.ticks : this.kiss.ticks();
        }

        /** The tick the lips part at. */
        double apart() {
            return this.kiss == Kiss.LIPS ? this.parted >= 0 ? this.parted - this.born + 3.0 : 1.0E6 : this.kiss.apart;
        }
    }

    /** By the players' ids. */
    private static final Map<Integer, Run> RUNS = new HashMap<>();
    private static long clock;
    /** The player's own camera type before the scene took it over; whether one's own body is held upright. */
    private static CameraType saved;
    private static boolean upright;
    static final double SEEN = 64.0;
    /** The view narrows this much (degrees) while the camera is out. */
    static final double CLOSER = 8.0;

    private KissFx() {
    }

    static Run own() {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self == null || RUNS.isEmpty() ? null : RUNS.get(self.m_19879_());
    }

    /** Whether one's own body is in a scene (its keys and its look held: client/BodyLock). */
    public static boolean holds() {
        return own() != null;
    }

    /** Whether the eyes of the one in {@code gesture} are shut {@code age} ticks into it. */
    static boolean shut(Gesture gesture, double age) {
        return Kiss.shut(gesture, age);
    }

    // ------------------------------------------------------------------------------------------------------ the server's word

    public static void accept(S2CUoFx m) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return;
        }
        switch (m.kind()) {
            case Kiss.ON -> {
                Run run = new Run(m.id(), m.user(), Kiss.byOrdinal(Math.round(m.bx())), m.ax(), clock);
                Run before = RUNS.get(m.user());
                news(run, m);
                if (run.near && before != null && before.near && before.npc == run.npc) {
                    run.goesOn = true;
                    run.side = before.side;
                    run.film.after(before.film, clock - before.born);
                }
                if (level.m_6815_(run.npc) instanceof LivingEntity npc && level.m_6815_(run.player) instanceof Player player) {
                    run.from = npc.m_20182_().m_82546_(player.m_20182_());
                    run.look = player.m_146908_();
                    run.pitch = player.m_146909_();
                    RUNS.put(run.player, run);
                }
            }
            case Kiss.NEWS -> {
                Run run = RUNS.get(m.user());
                if (run != null) {
                    news(run, m);
                }
            }
            case Kiss.PART -> {
                Run run = RUNS.get(m.user());
                if (run != null) {
                    run.parted = clock;
                    run.film.let(clock - run.born);
                }
            }
            default -> RUNS.remove(m.user());
        }
    }

    private static void news(Run run, S2CUoFx m) {
        run.near = m.by() > 0.5F;
        run.came = NearGame.Event.byOrdinal(Math.round(m.ay()));
        run.warmth = m.az();
        int wish = Math.round(m.bz()) - 1;
        run.wish = wish < 0 ? null : Kiss.byOrdinal(wish);
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (run.near && self != null && self.m_19879_() == run.player) {
            NearFx.news(run, clock);
        }
    }

    /** The clock the scenes go by. */
    static long now() {
        return clock;
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level != null && minecraft.m_91104_()) {
            return;
        }
        clock++;
        if (level == null) {
            RUNS.clear();
        } else if (!RUNS.isEmpty()) {
            RUNS.values().removeIf(run -> clock - run.born >= run.over() || !(level.m_6815_(run.player) instanceof Player player) || !player.m_6084_()
                || !(level.m_6815_(run.npc) instanceof LivingEntity npc) || !npc.m_6084_());
            for (Run run : RUNS.values()) {
                beside((Player) level.m_6815_(run.player), (LivingEntity) level.m_6815_(run.npc), run);
                sounds(level, run);
            }
        }
        cinema(minecraft);
        NearFx.tick(own());
    }

    /** What is heard of it this tick, from the one it is done with. */
    private static void sounds(ClientLevel level, Run run) {
        int age = (int) (clock - run.born);
        Entity npc = level.m_6815_(run.npc);
        List<DecorCues.Cue> cues = LoveSounds.of(run.kiss);
        while (run.cue < cues.size() && cues.get(run.cue).tick() <= age) {
            LoveFx.play(level, npc, cues.get(run.cue++));
        }
        if (run.parted < 0) {
            LoveFx.play(level, npc, LoveSounds.again(run.kiss, age));
        } else if (run.kiss == Kiss.LIPS && clock - run.parted == LoveSounds.parted().tick()) {
            LoveFx.play(level, npc, LoveSounds.parted());
        }
    }

    /** Both at their places: the partner carried along with the player, a last step nearer over the first ticks, both turned to one another. */
    static void beside(Player player, LivingEntity npc, Run run) {
        double t = clock - run.born;
        square(player, run.yaw);
        square(npc, run.yaw + 180.0F);
        if (t > run.over() - 3.0) {
            return; // the last ticks: it eases to where the server has it
        }
        Vec3 now = way(run, t);
        Vec3 before = way(run, t - 1.0);
        double y = npc.m_20186_();
        npc.f_19854_ = player.f_19854_ + before.f_82479_;
        npc.f_19856_ = player.f_19856_ + before.f_82481_;
        npc.f_19790_ = player.f_19790_ + before.f_82479_;
        npc.f_19792_ = player.f_19792_ + before.f_82481_;
        npc.m_6034_(player.m_20185_() + now.f_82479_, y, player.m_20189_() + now.f_82481_);
    }

    /** From the player to the partner, {@code t} ticks in. */
    static Vec3 way(Run run, double t) {
        double k = Math.max(0.0, Math.min(1.0, t / Kiss.STEP));
        double a = Math.toRadians(run.yaw);
        Vec3 to = new Vec3(-Math.sin(a) * Kiss.FACE, 0.0, Math.cos(a) * Kiss.FACE);
        return run.from.m_82549_(to.m_82546_(run.from).m_82490_(k * k * (3.0 - 2.0 * k)));
    }

    /** The whole body turned one way, its walk stilled: counted on from where its head is, so that no whole turn comes between the two. */
    static void square(LivingEntity body, float way) {
        float yaw = body.f_20885_ + (float) Math.IEEEremainder(way - body.f_20885_, 360.0);
        body.f_20883_ = yaw;
        body.f_20884_ = yaw;
        if (!(body instanceof LocalPlayer)) {
            body.f_20885_ = yaw;
            body.f_20886_ = yaw;
        }
    }

    // ------------------------------------------------------------------------------------------------------ one's own body and camera

    static void cinema(Minecraft minecraft) {
        Run own = own();
        LocalPlayer self = minecraft.f_91074_;
        boolean stands = own != null && (own.parted < 0 || own.near);
        if (self != null && stands != upright) {
            // the sneak key holds the kiss and does not crouch the body
            self.setForcedPose(stands ? Pose.STANDING : null);
        }
        upright = self != null && stands;
        if (own == null) {
            restore();
            return;
        }
        Vec3 motion = self.m_20184_();
        self.m_20334_(0.0, motion.f_82480_, 0.0);
        if (saved == null) {
            saved = minecraft.f_91066_.m_92176_();
        }
        if (minecraft.f_91066_.m_92176_() != CameraType.THIRD_PERSON_BACK) {
            minecraft.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK);
        }
    }

    static void restore() {
        if (saved != null) {
            Minecraft.m_91087_().f_91066_.m_92157_(saved);
            saved = null;
        }
    }

    /** The look turned to the partner over the first ticks, and held there. */
    @SubscribeEvent
    public static void frame(TickEvent.RenderTickEvent event) {
        Run own = own();
        if (event.phase != TickEvent.Phase.START || own == null) {
            return;
        }
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (own.near && (own.goesOn || clock - own.born > 7)) {
            // hand in hand the mouse turns the camera about the two of them
            own.film.turn(Math.IEEEremainder(self.m_146908_() - own.yaw, 360.0), self.m_146909_());
            own.look = own.yaw;
            own.pitch = 0.0F;
        }
        double k = own.goesOn ? 1.0 : Math.max(0.0, Math.min(1.0, (clock - own.born + event.renderTickTime) / 6.0));
        k = k * k * (3.0 - 2.0 * k);
        float yaw = own.look + (float) (Math.IEEEremainder(own.yaw - own.look, 360.0) * k);
        float pitch = own.pitch * (float) (1.0 - k);
        self.m_146922_(yaw);
        self.f_19859_ = yaw;
        self.m_146926_(pitch);
        self.f_19860_ = pitch;
    }

    private static final double[] CAM = new double[3];
    private static final double[] AIM = new double[3];

    /** A place in the player's frame (right, up, ahead) as the world has it. */
    static Vec3 place(Vec3 feet, float yaw, double[] at) {
        double a = Math.toRadians(yaw);
        return feet.m_82520_(-Math.cos(a) * at[0] - Math.sin(a) * at[2], at[1], -Math.sin(a) * at[0] + Math.cos(a) * at[2]);
    }

    /** One's own camera now: its place and the way it looks; null for the player's own. */
    static Vec3[] current(Entity entity, float partial) {
        Run own = own();
        if (own == null || entity == null || entity.m_19879_() != own.player || Minecraft.m_91087_().f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            return null;
        }
        double t = clock - own.born + partial;
        double out = Kiss.out(own.goesOn ? Kiss.SWEEP : t, own.over() - t);
        Vec3 feet = entity.m_20318_(partial);
        if (own.side == 0) {
            // the side with more room about it
            double best = -1.0;
            for (int i = 0; i < 2; i++) {
                int side = i == 0 ? own.kiss.sided() : -own.kiss.sided();
                own.kiss.camera(Kiss.SWEEP, side, CAM, AIM);
                Vec3 look = place(feet, own.yaw, AIM);
                double room = DragonCamera.shot(entity, look, place(feet, own.yaw, CAM)).m_82554_(look);
                if (room > best + (own.kiss.refused() ? Kiss.SIDED : 0.05)) { // (one turned down is staged for its own side)
                    best = room;
                    own.side = side;
                }
            }
        }
        own.film.side(own.side);
        own.film.at(t, CAM, AIM);
        Vec3 aim = place(feet, own.yaw, AIM);
        Vec3 cam = place(feet, own.yaw, CAM);
        if (out < 1.0) {
            // swept round from behind the player's own shoulder, at one distance, never through them
            Vec3 behind = entity.m_20252_(partial).m_82490_(-1.0);
            Vec3 way = cam.m_82546_(aim);
            double far = 3.2 + (way.m_82553_() - 3.2) * out;
            double from = Math.atan2(behind.f_82479_, behind.f_82481_);
            double to = Math.atan2(way.f_82479_, way.f_82481_);
            double turn = Math.IEEEremainder(to - from, Math.PI * 2.0);
            double a = from + turn * out;
            Vec3 eye = entity.m_20299_(partial);
            aim = eye.m_82549_(aim.m_82546_(eye).m_82490_(out));
            cam = aim.m_82520_(Math.sin(a) * far, 0.1 + (way.f_82480_ - 0.1) * out, Math.cos(a) * far);
        }
        return new Vec3[] {DragonCamera.shot(entity, aim, cam), aim.m_82546_(cam).m_82541_()};
    }

    /** client/dragon/DragonCamera: one's own camera through the scene, or null. */
    public static Vec3 camera(Entity entity, float partial) {
        Vec3[] s = current(entity, partial);
        return s == null ? null : s[0];
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void angles(ViewportEvent.ComputeCameraAngles event) {
        Vec3[] s = current(Minecraft.m_91087_().f_91074_, (float) event.getPartialTick());
        if (s == null) {
            return;
        }
        double flat = Math.sqrt(s[1].f_82479_ * s[1].f_82479_ + s[1].f_82481_ * s[1].f_82481_);
        if (flat > 1.0E-4) {
            event.setYaw((float) Math.toDegrees(Math.atan2(-s[1].f_82479_, s[1].f_82481_)));
        }
        event.setPitch((float) Math.max(-89.0, Math.min(89.0, -Math.toDegrees(Math.atan2(s[1].f_82480_, flat)))));
    }

    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        Run own = own();
        if (own != null && event.usedConfiguredFov()) {
            double t = clock - own.born + event.getPartialTick();
            double closer = CLOSER + (own.kiss == Kiss.LIPS ? CLOSER * 0.5 * Kiss.heat((own.parted < 0 ? t : own.parted - own.born) - own.kiss.touch) : 0.0);
            event.setFOV(event.getFOV() - closer * Kiss.out(own.goesOn ? Kiss.SWEEP : t, own.over() - t));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hand(RenderHandEvent event) {
        if (holds()) {
            event.setCanceled(true);
        }
    }

    /** The bars are out of the way, but for what the keys do hand in hand ({@link NearFx}); the chat stays. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void bars(RenderGuiOverlayEvent.Pre event) {
        if (holds() && event.getOverlay() != VanillaGuiOverlay.CHAT_PANEL.type() && !event.getOverlay().id().m_135815_().equals(NearFx.OVERLAY)) {
            event.setCanceled(true);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the hearts

    static final class Writer implements FireMesh.Sink {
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
    private static final double[] LIPS = new double[3];

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || RUNS.isEmpty() || minecraft.f_91073_ == null) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.matrix = pose.m_85850_().m_252922_();
        SINK.buffer = buffers.m_6299_(type);
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        try {
            for (Run run : RUNS.values()) {
                Entity player = minecraft.f_91073_.m_6815_(run.player);
                if (player == null || player.m_20238_(cam) > SEEN * SEEN || !run.kiss.hearts()) {
                    continue;
                }
                double t = clock - run.born + partial;
                run.kiss.lips(run.parted < 0 ? t : run.parted - run.born, minecraft.f_91073_.m_6815_(run.npc) instanceof LivingEntity npc && com.hexhaki.piece.server.FamilyServer.female(npc), LIPS);
                Vec3 at = place(player.m_20318_(partial), run.yaw, LIPS).m_82546_(cam);
                KissArt.draw(SINK, at.f_82479_, at.f_82480_, at.f_82481_, run.yaw, t, run.kiss.touch, run.apart(), run.kiss == Kiss.HUG ? 0.6 : 1.0,
                    run.kiss == Kiss.LIPS, run.npc * 31 + (int) run.born);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "KissFx.stage");
            RUNS.clear();
        }
        buffers.m_109912_(type);
        SINK.buffer = null;
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        RUNS.clear();
        restore();
        upright = false;
    }
}
