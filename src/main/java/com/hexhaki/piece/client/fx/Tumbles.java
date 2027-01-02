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
package com.hexhaki.piece.client.fx;

import com.hexhaki.piece.haki.StunFall;
import com.hexhaki.piece.network.S2CFall;
import com.hexhaki.piece.style.Tumble;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;

/**
 * 2.3.9: bodies knocked off their feet, drawn as rag dolls ({@link Tumble}; HexGhoul 6.2.0's {@code PaleReactions}, the owner's): the
 * head snapped round the way it was driven (its own head turn, so every model's head goes), the whole body twisted about its own length
 * and tipped over the way it flies, about its middle in the air and, lying, so that it lies on the ground; down from the tick it
 * touches the ground (as the server finds it) and done once it is up again; 6.0.6: it lands in a burst of dust ({@link #thud}).
 * <p>2.4.4: and every body a Haki stun knocks down ({@link #fall}, {@link StunFall}; any model, players, mobs, modded ones: the whole of
 * it is turned): tipped over from its feet the way it falls, slid back a little, lifted by half its width as it lies so it lies on the
 * ground and not in it, its head lolled; up again when the stun is over.
 * <p>2.5.1: and a player's own first-person view goes over with them ({@link #fallView}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class Tumbles {
    /** A rag doll's head is never pitched further than this (degrees) up or down. */
    static final float HEAD_PITCH_MAX = 70.0F;

    /** A knocked body: which way it flies (level, unit), when it was struck and when it came down (game ticks; NaN: in the air). */
    static final class Knocked {
        final double x;
        final double z;
        final double at;
        double landed = Double.NaN;
        /** Which way round it goes (+1: to its right), fixed on the first frame it is drawn. */
        float side;

        Knocked(double x, double z, double at) {
            this.x = x;
            this.z = z;
            this.at = at;
        }
    }

    private static final Map<Integer, Knocked> KNOCKED = new HashMap<>();

    /** 2.4.4: a body a Haki stun knocked down: the way it falls (unit, on the ground), when (game tick), how long it is down, its seed. */
    record Fallen(double x, double z, double at, int down, long seed, double met, double outX, double outZ) {
        Fallen(double x, double z, double at, int down, long seed) {
            this(x, z, at, down, seed, Double.POSITIVE_INFINITY, 0.0, 0.0);
        }

        /** How it lies at {@code now} (game ticks): against or off the wall it met, if it did. */
        StunFall.Frame frame(double now) {
            return StunFall.slammed(now - this.at, now - this.met, this.down, this.seed);
        }

        /** Which way it is over at {@code now} (x, z). */
        double wayX(double now) {
            return StunFall.off(now - this.met) ? this.outX : this.x;
        }

        double wayZ(double now) {
            return StunFall.off(now - this.met) ? this.outZ : this.z;
        }
    }

    private static final Map<Integer, Fallen> FALLEN = new HashMap<>();
    /** 2.5.1: the way this client's own player faced (yaw, degrees) when they were knocked down. */
    private static float ownYaw;
    /** The heads turned this frame (each body's own head turn and pitch, put back after it is drawn), the bodies turned. */
    private static final Map<LivingEntity, float[]> HEADS = new IdentityHashMap<>();
    private static final Set<LivingEntity> TURNED = Collections.newSetFromMap(new IdentityHashMap<>());

    private Tumbles() {
    }

    /** The body {@code id} was knocked off its feet, launched along {@code launch}. */
    public static void knocked(int id, Vec3 launch) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        double length = Math.sqrt(launch.f_82479_ * launch.f_82479_ + launch.f_82481_ * launch.f_82481_);
        if (level == null || length < 1.0E-4) {
            return;
        }
        KNOCKED.put(id, new Knocked(launch.f_82479_ / length, launch.f_82481_ / length, level.m_46467_()));
    }

    /** The body {@code id} neither tumbles nor lies stunned any more: something else shows it from here. */
    public static void stand(int id) {
        KNOCKED.remove(id);
        FALLEN.remove(id);
    }

    /** 6.0.6: true while the body {@code id} is drawn knocked off its feet or down from a stun (client/fx/BlowFx leaves it to this). */
    public static boolean tumbling(int id) {
        return KNOCKED.containsKey(id) || FALLEN.containsKey(id);
    }

    /** 2.4.4: a Haki stun knocked a body down (or keeps one down longer: its fall is not started over). */
    public static void fall(S2CFall message) {
        if (message.down() < 0) {
            FALLEN.remove(message.id()); // 4.8.2: lifted out of its fall at once (server/HakiFalls.lift)
            return;
        }
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        // the owner (after 4.8.2): one's own body stunned by the Conqueror's Haki: the view dazed (heavy lids, slow blinks)
        if (Minecraft.m_91087_().f_91074_ != null && message.id() == Minecraft.m_91087_().f_91074_.m_19879_()) {
            com.hexhaki.piece.client.haki.DazeBlink.stunned(message.down());
        }
        double length = Math.hypot(message.dx(), message.dz());
        if (level == null || length < 1.0E-4) {
            return;
        }
        Fallen was = FALLEN.get(message.id());
        double now = level.m_46467_();
        if (was != null && now - was.at() < was.down() + StunFall.GETUP_TICKS) {
            FALLEN.put(message.id(), new Fallen(was.x(), was.z(), was.at(), Math.max(was.down(), message.down()), was.seed(), was.met(),
                was.outX(), was.outZ()));
            return;
        }
        // a fall puts any tumble still going to rest (the stun's fall is what shows now)
        KNOCKED.remove(message.id());
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ != null && minecraft.f_91074_.m_19879_() == message.id()) {
            ownYaw = minecraft.f_91074_.m_146908_();
        }
        FALLEN.put(message.id(), new Fallen(message.dx() / length, message.dz() / length, now, message.down(), message.seed()));
    }

    /** The body {@code id}, thrown, met a wall: flat against it, then down the way ({@code x}, {@code z}) out of it (server/Crashes). */
    public static void slammed(int id, double x, double z) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level != null) {
            FALLEN.computeIfPresent(id, (i, was) -> new Fallen(was.x(), was.z(), was.at(), was.down(), was.seed(), level.m_46467_(), x, z));
        }
    }

    /**
     * 3.3.6: how far over the body {@code id} is from a Haki stun's fall this frame (radians from upright, as {@link #fallBefore} turns
     * it; 0 when it is not down), the way it fell into {@code way} (x, z, unit), how far it slid that way and how far it is lifted (blocks,
     * way[2] and way[3]): client/horo/HoroFx hangs despair's cloud over a body lying down.
     */
    public static double lying(int id, float partial, double[] way) {
        Fallen fallen = FALLEN.get(id);
        if (fallen == null) {
            return 0.0;
        }
        double now = clock(partial);
        StunFall.Frame frame = fallen.frame(now);
        way[0] = fallen.wayX(now);
        way[1] = fallen.wayZ(now);
        way[2] = frame.slide();
        way[3] = frame.flat();
        return frame.angle();
    }

    /** Whether the body {@code id} lies stunned now, from the moment its legs go until it gets up: its eyes are shut. */
    public static boolean out(int id, float partial) {
        if (com.hexhaki.piece.client.yami.YamiFx.choked(id)) {
            return true; // hung by the neck out of a hand of darkness
        }
        Fallen fallen = FALLEN.isEmpty() ? null : FALLEN.get(id);
        double since = fallen == null ? 0.0 : clock(partial) - fallen.at();
        return fallen != null && since >= 1.0 && since < fallen.down() + StunFall.GETUP_TICKS * 0.5;
    }

    /** How the limbs of {@code body}, one of the sea's people, lie while it is down ({@link StunFall#limp}); null: it is on its feet. */
    public static float[][] limp(LivingEntity body, float partial) {
        float[][] held = com.hexhaki.piece.client.yami.YamiFx.hanging(body, partial);
        if (held == null) {
            held = com.hexhaki.piece.client.yami.TremorFilm.robbed(body, partial);
        }
        if (held != null) {
            return held;
        }
        Fallen fallen = FALLEN.isEmpty() ? null : FALLEN.get(body.m_19879_());
        if (fallen == null) {
            return null;
        }
        double now = clock(partial);
        double since = now - fallen.at();
        if (since < 0.0 || StunFall.over(since, fallen.down())) {
            return null;
        }
        double yaw = Math.toRadians(body.f_20883_);
        double aside = -fallen.wayX(now) * Math.cos(yaw) - fallen.wayZ(now) * Math.sin(yaw); // over to its right
        return StunFall.limp(fallen.seed(), fallen.frame(now).flat(), aside);
    }

    /** Nothing moves of a body that is down: no step of its legs, no swing of its arm. */
    private static void quiet(LivingEntity body) {
        body.f_267362_.m_267771_(0.0F);
        body.f_20911_ = false;
    }

    static double clock(float partial) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        return level == null ? 0.0 : level.m_46467_() + (double) partial;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void tumbleBefore(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity entity = event.getEntity();
        if (TURNED.contains(entity)) {
            return;
        }
        Fallen fallen = FALLEN.get(entity.m_19879_());
        if (fallen != null) {
            fallBefore(event, entity, fallen);
            return;
        }
        Knocked knocked = KNOCKED.get(entity.m_19879_());
        if (knocked == null) {
            return;
        }
        double t = clock(event.getPartialTick()) - knocked.at;
        double landed = Double.isNaN(knocked.landed) ? Double.NaN : knocked.landed - knocked.at;
        Tumble.Frame frame = Tumble.at(t, landed);
        float bodyYaw = entity.f_20884_ + wrap(entity.f_20883_ - entity.f_20884_) * event.getPartialTick();
        if (knocked.side == 0.0F) {
            float flying = (float) Math.toDegrees(Math.atan2(-knocked.x, knocked.z));
            knocked.side = wrap(flying - bodyYaw) >= 0.0F ? 1.0F : -1.0F;
        }
        float side = knocked.side;
        if (!HEADS.containsKey(entity)) {
            HEADS.put(entity, new float[] {entity.f_20885_, entity.f_20886_, entity.m_146909_(), entity.f_19860_});
        }
        // a rag doll's head is its body's: square on it, turned and thrown only by the blow
        float yaw = bodyYaw + side * (float) Math.toDegrees(frame.head());
        float pitch = Math.max(-HEAD_PITCH_MAX, Math.min(HEAD_PITCH_MAX, -(float) Math.toDegrees(frame.pitch())));
        entity.f_20885_ = yaw;
        entity.f_20886_ = yaw;
        entity.f_19860_ = pitch;
        entity.m_146926_(pitch);
        float pivot = (float) (entity.m_20206_() * 0.5 * (1.0 - frame.flat()) + entity.m_20205_() * 0.5 * frame.flat());
        PoseStack stack = event.getPoseStack();
        stack.m_85836_();
        stack.m_252880_(0.0F, pivot, 0.0F);
        stack.m_252781_(new Quaternionf().rotateAxis((float) frame.tumble(), (float) knocked.z, 0.0F, (float) -knocked.x));
        // (the model's own turn to its facing comes after this: a turn here turns it the opposite way to its yaw)
        stack.m_252781_(new Quaternionf().rotateAxis((float) (-side * frame.twist()), 0.0F, 1.0F, 0.0F));
        stack.m_252880_(0.0F, -pivot, 0.0F);
        TURNED.add(entity);
    }

    /**
     * 2.4.4: a body down from a Haki stun, turned from its feet: slid back the way it falls, lifted by half its width the flatter it lies,
     * tipped over the way it falls; its head square on its body, lolled to one side.
     */
    static void fallBefore(RenderLivingEvent.Pre<?, ?> event, LivingEntity entity, Fallen fallen) {
        double now = clock(event.getPartialTick());
        StunFall.Frame frame = fallen.frame(now);
        if (frame.angle() <= 1.0E-4 && now - fallen.at() > StunFall.FALL_TICKS) {
            return;
        }
        float bodyYaw = entity.f_20884_ + wrap(entity.f_20883_ - entity.f_20884_) * event.getPartialTick();
        if (!HEADS.containsKey(entity)) {
            HEADS.put(entity, new float[] {entity.f_20885_, entity.f_20886_, entity.m_146909_(), entity.f_19860_});
        }
        float yaw = bodyYaw + (float) Math.toDegrees(frame.head());
        entity.f_20885_ = yaw;
        entity.f_20886_ = yaw;
        entity.f_19860_ = 0.0F;
        entity.m_146926_(0.0F);
        float lift = (float) (entity.m_20205_() * 0.5 * frame.flat());
        PoseStack stack = event.getPoseStack();
        stack.m_85836_();
        double wayX = fallen.wayX(now);
        double wayZ = fallen.wayZ(now);
        stack.m_252880_((float) (wayX * frame.slide()), lift, (float) (wayZ * frame.slide()));
        stack.m_252781_(new Quaternionf().rotateAxis((float) frame.angle(), (float) wayZ, 0.0F, (float) -wayX));
        TURNED.add(entity);
    }

    /**
     * 2.5.1: this client's own player knocked down, seen in first person: the view goes over with them ({@link StunFall#view}: rolled
     * the way they fall, tipped to the sky or the ground), lies there, and comes back up as they get up. In third person their body is
     * drawn falling as everyone else's is ({@link #fallBefore}).
     */
    @SubscribeEvent
    public static void fallView(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ == null || minecraft.f_91066_ == null || !minecraft.f_91066_.m_92176_().m_90612_()) {
            return;
        }
        Fallen fallen = FALLEN.get(minecraft.f_91074_.m_19879_());
        if (fallen == null) {
            return;
        }
        double now = clock((float) event.getPartialTick());
        StunFall.Frame frame = fallen.frame(now);
        if (frame.angle() <= 1.0E-4) {
            return;
        }
        double[] view = StunFall.view(frame.angle(), fallen.wayX(now), fallen.wayZ(now), ownYaw);
        event.setRoll(event.getRoll() + (float) view[0]);
        event.setPitch(Math.max(-90.0F, Math.min(90.0F, event.getPitch() + (float) view[1])));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void tumbleAfter(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity entity = event.getEntity();
        restore(entity, HEADS.remove(entity));
        if (TURNED.remove(entity)) {
            event.getPoseStack().m_85849_();
        }
    }

    /** A body's own head turn and pitch put back as they were before it was drawn turned. */
    static void restore(LivingEntity entity, float[] head) {
        if (head != null) {
            entity.f_20885_ = head[0];
            entity.f_20886_ = head[1];
            entity.m_146926_(head[2]);
            entity.f_19860_ = head[3];
        }
    }

    static float wrap(float degrees) {
        return degrees - 360.0F * (float) Math.floor((degrees + 180.0F) / 360.0F);
    }

    @SubscribeEvent
    public static void tumbleFrame(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            TURNED.clear();
            // (a body whose drawing was cut short last frame gets its own head back)
            HEADS.forEach(Tumbles::restore);
            HEADS.clear();
        }
    }

    @SubscribeEvent
    public static void tumbleTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || KNOCKED.isEmpty() && FALLEN.isEmpty()) {
            return;
        }
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        double now = clock(0.0F);
        // 2.4.4: the bodies down from a Haki stun, gone once they are up (or gone, or the clock went back)
        FALLEN.entrySet().removeIf(entry -> {
            Fallen fallen = entry.getValue();
            Entity body = level == null ? null : level.m_6815_(entry.getKey());
            double since = now - fallen.at();
            if (!(body instanceof LivingEntity living) || !living.m_6084_() || since < -40.0 || StunFall.over(since, fallen.down())) {
                return true;
            }
            if (since >= 0.0) {
                quiet(living);
            }
            return false;
        });
        KNOCKED.entrySet().removeIf(entry -> {
            Knocked knocked = entry.getValue();
            Entity body = level == null ? null : level.m_6815_(entry.getKey());
            if (!(body instanceof LivingEntity living) || !living.m_6084_() || now < knocked.at - 40.0) {
                return true;
            }
            double since = now - knocked.at;
            if (Double.isNaN(knocked.landed) && ((since >= 3.0 && living.m_20096_()) || since >= Tumble.AIRBORNE_MAX)) {
                knocked.landed = now;
                thud(living, knocked);
            }
            return Tumble.over(since, Double.isNaN(knocked.landed) ? Double.NaN : knocked.landed - knocked.at);
        });
    }

    /** 6.0.6: a body thrown down hits the ground: a burst of dust out from under it, mostly the way it was flying. */
    static void thud(LivingEntity body, Knocked knocked) {
        Vec3 feet = body.m_20182_();
        java.util.Random random = new java.util.Random(body.m_19879_() * 31L + (long) knocked.at);
        int n = PieceFx.count(14);
        for (int i = 0; i < n; i++) {
            double a = random.nextDouble() * Math.PI * 2.0;
            double ox = Math.cos(a) + knocked.x * 0.8;
            double oz = Math.sin(a) + knocked.z * 0.8;
            double l = Math.max(1.0E-4, Math.sqrt(ox * ox + oz * oz));
            Vec3 out = new Vec3(ox / l, 0.0, oz / l);
            PieceFx.at(PieceFx.PUFF, false, 14 + random.nextInt(10), feet.m_82549_(out.m_82490_(0.4)).m_82520_(0.0, 0.15, 0.0))
                .velocity(out.m_82490_(0.16 + random.nextDouble() * 0.14).m_82520_(0.0, 0.04 + random.nextDouble() * 0.04, 0.0))
                .colors(0x78D8CFC0, 0x00D8CFC0).size(0.4, 1.3).drag(0.86).spawn();
        }
    }

    @SubscribeEvent
    public static void tumbleLoggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        KNOCKED.clear();
        FALLEN.clear();
        HEADS.clear();
        TURNED.clear();
    }
}
