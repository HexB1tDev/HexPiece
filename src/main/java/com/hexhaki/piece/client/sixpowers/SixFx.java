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
package com.hexhaki.piece.client.sixpowers;

import com.hexhaki.client.devilfruit.GearClientState;
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.blackleg.LegFire;
import com.hexhaki.piece.client.FirstPersonLegs;
import com.hexhaki.piece.client.PieceClient;
import com.hexhaki.piece.client.PieceHooks;
import com.hexhaki.piece.client.blackleg.LegFx;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.npc.StylePoser;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.network.C2SStyleAction;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.SixPowers;
import com.hexhaki.piece.sixpowers.Geppo;
import com.hexhaki.piece.sixpowers.Rankyaku;
import com.hexhaki.piece.sixpowers.SixArt;
import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.style.StyleRig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * The Six Powers' own moves as every client sees them (server/SixPowers sends S2CUoFx kinds 680 to 684; client/dragon/UoFx hands them
 * here), drawn once a frame after the particles in 3D (sixpowers/SixArt), eye-centred. One's own Moon Walk is made here, the moment jump
 * is pressed in the air (the body is the client's to move, as every jump is): the kick, its clip, its ring of air, then a word to the
 * server, which counts the steps, clears the fall and shows the step to everyone else. The float after an air step is held until that
 * player's feet land, then ended ({@link #land}), for every player in view. While one's own Storm Leg is charged the body
 * holds still on its spot (the spin on its hand turns it, not the keys).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class SixFx {
    record Step(Vec3 at, int step, boolean haki, long born, int seed, boolean fire) {
    }

    record Charge(long born, boolean haki, int seed) {
    }

    /** An air step's clip a player is in: its float is held until the feet land. */
    record Floating(String clip, long began) {
    }

    static final class Blade {
        final Vec3 from;
        final Vec3 d;
        final double[] frame;
        final double width;
        final boolean haki;
        final long born;
        final int flight;
        final int seed;
        /** How fast it flies (blocks a tick: a charged Storm Leg's by its charge, Rankyaku.speed). */
        final double speed;
        long endAt = -1;

        Blade(Vec3 from, Vec3 d, double width, boolean haki, long born, int flight, int seed) {
            this(from, d, width, haki, born, flight, seed, Rankyaku.SPEED);
        }

        Blade(Vec3 from, Vec3 d, double width, boolean haki, long born, int flight, int seed, double speed) {
            this.speed = speed;
            this.from = from;
            this.d = d;
            this.frame = Rankyaku.frame(d.f_82479_, d.f_82480_, d.f_82481_);
            this.width = width;
            this.haki = haki;
            this.born = born;
            this.flight = flight;
            this.seed = seed;
        }
    }

    record Cut(Vec3 at, Vec3 d, double[] frame, boolean haki, long born, int seed) {
    }

    /** Ticks a blade takes to fade, at its range's end or once spent. */
    static final double BLADE_FADE = 3.0;
    static final double CUT_LIFE = 8.0;
    static final double FAR = 160.0;

    static long clock;
    private static final List<Step> STEPS = new ArrayList<>();
    private static final Map<Integer, Charge> CHARGES = new HashMap<>();
    private static final Map<Integer, Blade> BLADES = new HashMap<>();
    private static final List<Cut> CUTS = new ArrayList<>();
    /** Entity id -> the air step's clip that player last began, while it is still the last clip they were told to play. */
    private static final Map<Integer, Floating> FLOATING = new HashMap<>();
    private static int localSeeds;

    /** One's own Moon Walk: the jump key last tick, the kicks used since the ground, the last kick's tick. */
    private static boolean jumpWas;
    private static int used;
    private static long lastKick = Long.MIN_VALUE / 2;
    /** One's own Storm Leg: charging, and the sweep of the leg held still until this tick. */
    private static boolean charging;
    private static long stillUntil;

    private SixFx() {
    }

    static Vec3 unit(Vec3 v) {
        double l = v.m_82553_();
        return l < 1.0E-6 ? new Vec3(0, 0, 1) : v.m_82490_(1.0 / l);
    }

    static int self() {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self == null ? Integer.MIN_VALUE : self.m_19879_();
    }

    public static void accept(S2CUoFx m) {
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        boolean haki = m.bz() > 0.5F;
        int user = m.user();
        switch (m.kind()) {
            case SixPowers.GEPPO -> {
                if (user != self()) { // one's own was drawn and played the moment it was made
                    int step = Math.max(0, Math.round(m.bx()));
                    // b.y: a burning Black Leg kicked it (fire under the sole instead of air)
                    add(STEPS, new Step(at, step, haki, clock, user * 31 + step, m.by() > 0.5F));
                    com.hexhaki.client.anim.HakiAnimations.playRemote(user, Geppo.CLIPS[step % 2], 2);
                }
            }
            case SixPowers.CHARGE -> {
                if (m.bx() > 0.5F) {
                    CHARGES.put(user, new Charge(clock, haki, user));
                    if (user == self()) {
                        charging = true;
                    }
                } else {
                    CHARGES.remove(user);
                    if (user == self()) {
                        charging = false;
                    }
                }
            }
            case SixPowers.BLADE -> {
                CHARGES.remove(user);
                if (user == self()) {
                    charging = false;
                    stillUntil = clock + Rankyaku.RELEASE - Rankyaku.KICK;
                }
                if (BLADES.size() < 32) {
                    BLADES.put(m.id(), new Blade(at, unit(new Vec3(m.ax(), m.ay(), m.az())), m.size(), haki, clock, Math.max(1, m.ticks()),
                        m.id(), Rankyaku.speed(m.bx())));
                }
            }
            case SixPowers.BLADE_END -> {
                Blade b = BLADES.get(m.id());
                if (b != null && b.endAt < 0) {
                    b.endAt = clock;
                }
            }
            case SixPowers.CUT -> {
                Vec3 d = unit(new Vec3(m.ax(), m.ay(), m.az()));
                add(CUTS, new Cut(at, d, Rankyaku.frame(d.f_82479_, d.f_82480_, d.f_82481_), haki, clock, m.id()));
            }
            default -> {
            }
        }
    }

    /** The charge a blade thrown through the shared path is drawn at (a marine's Storm Leg: StyleMove.SP_BLADE's line). */
    static final double THROWN_CHARGE = 0.45;

    /**
     * client/StyleFx: Storm Leg thrown through the styles' shared path (the marines who fight with Six Powers), from the eye {@code eye} to
     * where its line ends {@code to}: the same blade, at a middling charge, from the sweeping foot's height.
     */
    public static void thrown(Vec3 eye, Vec3 to) {
        Vec3 path = to.m_82546_(eye);
        double distance = Math.max(1.0, path.m_82553_());
        Vec3 d = unit(path);
        Vec3 from = eye.m_82520_(0, Rankyaku.LAUNCH - 1.62, 0).m_82549_(d.m_82490_(1.0));
        if (BLADES.size() < 32) {
            int id = -(++localSeeds);
            BLADES.put(id, new Blade(from, d, Rankyaku.width(THROWN_CHARGE, false), false, clock, Rankyaku.flight(distance), id));
        }
    }

    /**
     * 6.0.2: the close Storm Leg (the string's kick, client/fx/AirFx): a small blade of the same cut air off the foot at {@code foot},
     * flying along {@code facing} for {@code flight} ticks.
     */
    public static void small(Vec3 foot, Vec3 facing, double width, int flight) {
        if (BLADES.size() < 32) {
            int id = -(++localSeeds);
            BLADES.put(id, new Blade(foot, unit(facing), width, false, clock, Math.max(1, flight) + (int) BLADE_FADE, id));
        }
    }

    static <T> void add(List<T> list, T value) {
        if (list.size() < 96) {
            list.add(value);
        }
    }

    // ------------------------------------------------------------------------------------------------------ one's own Moon Walk

    /**
     * Whether one's own body may kick off the air now (Six Powers' Moon Walk or Black Leg's Sky Walk, and nothing else holding the jump
     * key in the air).
     */
    static boolean mayKick(Minecraft minecraft, LocalPlayer self) {
        PieceProfile profile = PieceClient.self();
        if (!profile.chosen() || !airStyle(profile.style()) || minecraft.f_91080_ != null) {
            return false;
        }
        if (!com.hexhaki.piece.client.SecondaryPreset.styleNow()) {
            return false; // 6.2.9: only while the style is the active preset (or reached with the secondary-preset key), never passively
        }
        if (self.m_20096_() || self.m_20069_() || self.m_20159_() || self.m_6147_() || self.m_21255_()
            || self.m_150110_().f_35935_ || self.m_5833_() || !self.m_6084_()) {
            return false;
        }
        if (charging || clock < stillUntil) {
            return false;
        }
        // the jump key in the air is already another power's: the Ito fruit's Sky Road, Gear Fifth's bounds, an elytra worn
        if (PieceHooks.fruitKeysActive() && com.hexhaki.fruit.client.FruitClient.fruit(self.m_19879_()) == com.hexhaki.fruit.Fruit.ITO) {
            return false;
        }
        if (GearClientState.gearFive || com.hexhaki.piece.client.ito.SkyRoad.active(self.m_19879_())) {
            return false;
        }
        return !self.m_6844_(EquipmentSlot.CHEST).canElytraFly(self);
    }

    /** Every tick, once the keys are read and before the body moves: a fresh press of jump in the air kicks off it. */
    @SubscribeEvent
    public static void input(MovementInputUpdateEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer self = minecraft.f_91074_;
        if (self == null || event.getEntity() != self) {
            return;
        }
        net.minecraft.client.player.Input input = event.getInput();
        if (charging || clock < stillUntil) {
            // the spin on the hand and the sweep turn the body on its spot: the keys do not walk it away
            input.f_108566_ = 0.0F;
            input.f_108567_ = 0.0F;
            input.f_108572_ = false;
            input.f_108573_ = false;
            jumpWas = true;
            return;
        }
        if (self.m_20096_() || self.m_20069_() || self.m_20159_() || self.m_6147_()) {
            used = 0;
        }
        boolean jump = input.f_108572_;
        boolean fresh = jump && !jumpWas;
        jumpWas = jump;
        if (!fresh) {
            return;
        }
        // 6.2.9: Black Leg kicks off the air as the Six Powers do (one air step), its burning leg leaving fire under the sole
        boolean fire = PieceClient.self().style() == FightingStyle.BLACK_LEG && LegFx.burning();
        if (!Geppo.ready(self.m_20096_(), used, clock - lastKick) || !mayKick(minecraft, self)) {
            return;
        }
        int step = used;
        Vec3 v = self.m_20184_();
        double[] way = Geppo.way(input.f_108567_, input.f_108566_, self.m_146908_());
        double[] kick = Geppo.kick(v.f_82479_, v.f_82480_, v.f_82481_, way[0], way[1], self.m_20142_(), step);
        self.m_20334_(kick[0], kick[1], kick[2]);
        self.f_19789_ = 0.0F;
        used++;
        lastKick = clock;
        String clip = Geppo.CLIPS[step % 2];
        com.hexhaki.client.anim.HakiAnimations.playRemote(self.m_19879_(), clip, 2);
        if (minecraft.f_91073_ != null) {
            FirstPersonLegs.clip(clip, minecraft.f_91073_.m_46467_(), Geppo.FLOAT); // the legs seen through the float, gone on landing
        }
        add(STEPS, new Step(self.m_20182_(), step, armament(), clock, ++localSeeds * 7 + step, fire));
        PieceNetwork.toServer(new C2SStyleAction(SixPowers.GEPPO_KEY + step));
    }

    /**
     * A player ({@code id}) was told to play the clip {@code name} (client/PieceHooks.played, for every clip): an air step's clip is
     * followed until the feet land; any other clip (a move thrown in mid-air) takes over from it and is never cut off.
     */
    public static void played(int id, String name) {
        if (airClip(name)) {
            FLOATING.put(id, new Floating(name, clock));
        } else {
            FLOATING.remove(id);
        }
    }

    static boolean airClip(String name) {
        return name != null && (name.equals(Geppo.CLIPS[0]) || name.equals(Geppo.CLIPS[1]));
    }

    /** Whether a body has come down out of its float: on the ground, in water, riding or on a ladder. */
    static boolean landed(Entity body) {
        return body.m_20096_() || body.m_20069_() || body.m_20159_() || body instanceof LivingEntity living && living.m_6147_();
    }

    /** Every tick: the floats of those who have landed are ended (a short fade into what the body does next). */
    static void land(ClientLevel level) {
        if (FLOATING.isEmpty()) {
            return;
        }
        List<Integer> down = new ArrayList<>();
        java.util.Iterator<Map.Entry<Integer, Floating>> it = FLOATING.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Floating> e = it.next();
            Entity body = level.m_6815_(e.getKey());
            long held = clock - e.getValue().began();
            if (body == null || held > Geppo.FLOAT) {
                it.remove(); // gone from view, or the clip has ended on its own
            } else if (held >= 3 && landed(body)) {
                down.add(e.getKey());
            }
        }
        for (int id : down) {
            Floating f = FLOATING.remove(id);
            if (id == self() && f != null) {
                FirstPersonLegs.ended(f.clip());
            }
            com.hexhaki.client.anim.HakiAnimations.playRemote(id, "__clear__", 3);
        }
    }

    /** The styles that kick off the air: Six Powers and Black Leg, both with Moon Walk. */
    static boolean airStyle(FightingStyle style) {
        return style == FightingStyle.SIX_POWERS || style == FightingStyle.BLACK_LEG;
    }

    static boolean armament() {
        try {
            return com.hexhaki.client.HakiClientState.armamentOn;
        } catch (RuntimeException e) {
            com.hexhaki.piece.Guard.failed(e, "SixFx.armament");
            return false;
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

    static boolean empty() {
        return STEPS.isEmpty() && CHARGES.isEmpty() && BLADES.isEmpty() && CUTS.isEmpty();
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || empty()) {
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
            com.hexhaki.piece.Guard.failed(failure, "SixFx.stage");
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

    static void draw(ClientLevel level, Vec3 cam, float partial) {
        double cx = cam.f_82479_;
        double cy = cam.f_82480_;
        double cz = cam.f_82481_;
        for (Step s : STEPS) {
            double age = clock - s.born() + partial;
            if (age <= Geppo.LIFE && !far(s.at(), cam)) {
                if (s.fire()) {
                    LegFire.stride(SINK, s.at().f_82479_ - cx, s.at().f_82480_ - cy, s.at().f_82481_ - cz, age, s.step(), s.haki(), s.seed());
                } else {
                    SixArt.geppo(SINK, s.at().f_82479_ - cx, s.at().f_82480_ - cy, s.at().f_82481_ - cz, age, s.step(), s.haki(), s.seed());
                }
            }
        }
        for (Map.Entry<Integer, Charge> e : CHARGES.entrySet()) {
            Entity user = level.m_6815_(e.getKey());
            if (user == null) {
                continue;
            }
            Vec3 p = user.m_20318_(partial);
            if (far(p, cam)) {
                continue;
            }
            Charge c = e.getValue();
            double held = clock - c.born() + partial;
            // the wind goes round at the height the legs sweep at this moment of the routine
            float[][] pose = StylePoser.sample(Rankyaku.CHARGE_CLIP, (float) held);
            double legs = 0.5 * (StyleRig.limb(pose, StyleRig.RIGHT_LEG, 0.0, 1.0, 0.0)[1]
                + StyleRig.limb(pose, StyleRig.LEFT_LEG, 0.0, 1.0, 0.0)[1]);
            SixArt.charge(SINK, p.f_82479_ - cx, p.f_82480_ - cy, p.f_82481_ - cz, Rankyaku.charge((long) held), held, c.haki(), c.seed(),
                legs);
        }
        for (Blade b : BLADES.values()) {
            double age = clock - b.born + partial;
            Vec3 at = b.from.m_82549_(b.d.m_82490_(b.speed * age));
            double fade = b.endAt >= 0 ? (clock - b.endAt + partial) / BLADE_FADE : (age - (b.flight - BLADE_FADE)) / BLADE_FADE;
            if (fade >= 1.0 || far(at, cam)) {
                continue;
            }
            double[] f = b.frame;
            SixArt.yoru(SINK, at.f_82479_ - cx, at.f_82480_ - cy, at.f_82481_ - cz, b.d.f_82479_, b.d.f_82480_, b.d.f_82481_, f[0], f[1], f[2],
                b.width, age, Math.max(0.0, fade), b.haki, b.seed);
        }
        for (Cut c : CUTS) {
            double age = clock - c.born() + partial;
            if (age <= CUT_LIFE && !far(c.at(), cam)) {
                double[] f = c.frame();
                SixArt.cut(SINK, c.at().f_82479_ - cx, c.at().f_82480_ - cy, c.at().f_82481_ - cz, c.d().f_82479_, c.d().f_82480_, c.d().f_82481_,
                    f[0], f[1], f[2], age, c.haki(), c.seed());
            }
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ == null || minecraft.m_91104_()) {
            return;
        }
        clock++;
        STEPS.removeIf(s -> clock - s.born() > Geppo.LIFE + 1);
        land(minecraft.f_91073_);
        CUTS.removeIf(c -> clock - c.born() > CUT_LIFE + 1);
        BLADES.values().removeIf(b -> b.endAt >= 0 ? clock - b.endAt > BLADE_FADE + 1 : clock - b.born > b.flight + 1);
        CHARGES.entrySet().removeIf(e -> clock - e.getValue().born() > Rankyaku.MOST + 40 || minecraft.f_91073_.m_6815_(e.getKey()) == null);
        if (charging && !CHARGES.containsKey(self())) {
            charging = false;
        }
        // one's own Storm Leg spin: it stays where it spins on its hand (its own client moves its body); caught in the air, its hand
        // is set on the air itself and it sinks slowly at most
        Charge own = CHARGES.get(self());
        LocalPlayer me = minecraft.f_91074_;
        if (own != null && me != null && clock - own.born() >= Rankyaku.SPRING_TICKS && !me.m_20069_()) {
            net.minecraft.world.phys.Vec3 v = me.m_20184_();
            me.m_20334_(v.f_82479_ * 0.5, Math.max(-Rankyaku.SINK, Math.min(0.0, v.f_82480_)), v.f_82481_ * 0.5);
            me.f_19789_ = 0.0F;
        }
    }

    /** The bodies turned on their hands this frame, each put back once it is drawn. */
    private static final java.util.Set<LivingEntity> SPUN = new java.util.HashSet<>();

    /**
     * Storm Leg's spin on the hand. The charge clip holds the body's pose on its hand, the hand on the body's own upright axis; every
     * body charging it is turned here round that axis by Rankyaku.spin, a frame at a time, so the spin is as smooth at ten turns a second
     * as at its first and the hand stays on its spot. The turn is put on before the body's own facing, so it is round the world's upright
     * whichever way the body faces, the same way the wind round it turns (sixpowers/SixArt).
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void spinBefore(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity entity = event.getEntity();
        Charge c = CHARGES.get(entity.m_19879_());
        if (c == null || SPUN.contains(entity)) {
            return;
        }
        double held = clock - c.born() + event.getPartialTick();
        if (held <= Rankyaku.FLIP) {
            return;
        }
        PoseStack stack = event.getPoseStack();
        stack.m_85836_();
        stack.m_252781_(new Quaternionf().rotateAxis((float) Math.toRadians(Rankyaku.spin(held) % 360.0), 0.0F, 1.0F, 0.0F));
        SPUN.add(entity);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void spinAfter(RenderLivingEvent.Post<?, ?> event) {
        if (SPUN.remove(event.getEntity())) {
            event.getPoseStack().m_85849_();
        }
    }

    static void clear() {
        SPUN.clear();
        STEPS.clear();
        CHARGES.clear();
        BLADES.clear();
        CUTS.clear();
        FLOATING.clear();
        charging = false;
        stillUntil = 0;
        used = 0;
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }
}
