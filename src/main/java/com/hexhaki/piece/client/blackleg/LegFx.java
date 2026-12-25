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
package com.hexhaki.piece.client.blackleg;

import com.hexhaki.piece.blackleg.LegFire;
import com.hexhaki.piece.client.FirstPersonLegs;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.haki.ArmBend;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.BlackLeg;
import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.style.StyleMove;
import com.hexhaki.piece.style.StyleRig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.kosmx.playerAnim.core.util.Pair;
import dev.kosmx.playerAnim.impl.IAnimatedPlayer;
import dev.kosmx.playerAnim.impl.animation.AnimationApplier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Black Leg's Diable Jambe on every client: the burning leg drawn on the leg the game draws (blackleg/LegFire's 3D fire). A layer on every
 * player skin reads where the right leg's knee and foot are as the model is posed (walking, a stance, a kick), in the camera's view;
 * after the particles they are turned back into the world and the fire is drawn round them, streaming back as the foot swings. In the
 * first person (where the game draws no legs) it burns on the kicking leg FirstPersonLegs draws. Each burning kick leaves fire along the
 * path its foot swept, and bursts into flame where it lands. With Armament Haki on it burns blue (Ifrit Jambe).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class LegFx {
    /** Ticks without the server's word that a leg still burns before it is taken for put out (it says so every BlackLeg.BEAT). */
    static final long STALE = BlackLeg.BEAT + 30;
    /** Blocks past which no leg fire is drawn. */
    static final double FAR = 64.0;
    /** The knee and the foot along the right leg, model blocks from its hip (12 px long). */
    static final float KNEE = 0.375F;
    static final float FOOT = 0.72F;

    static final class Burn {
        boolean lit;
        boolean blue;
        long litAt;
        long outAt = -1;
        long beat;
        final int seed;
        /** The knee and foot in the camera's view, as the game last drew the leg, and in which frame. */
        final float[] view = new float[6];
        long seen = -1;
        /** The foot where it was last drawn (world) and when (ticks), its speed (blocks a tick). */
        double fx;
        double fy;
        double fz;
        double at = -1.0;
        double vx;
        double vy;
        double vz;

        Burn(int seed) {
            this.seed = seed;
        }
    }

    record Scorch(Vec3 at, Vec3 a, boolean blue, long born, int seed) {
    }

    /** The fire a burning kick left along its swing: round the hip at {@code at}, facing (fx, fz), its arc (LegFire.arc). */
    record Swipe(Vec3 at, double fx, double fz, double[] arc, boolean blue, long born, int seed) {
    }

    static final Map<Integer, Burn> BURNS = new HashMap<>();
    static final List<Scorch> SCORCHES = new ArrayList<>();
    static final List<Swipe> SWIPES = new ArrayList<>();
    /** Per user: the move of its last burning swing, which blow that was and when (the next swing of the same move is the next blow). */
    static final Map<Integer, long[]> BLOWS = new HashMap<>();
    static long clock;
    static long frame;
    /** True from the sky to the particles of a frame: while the world's entities are drawn (not a shadow pass, not a menu). */
    static boolean framing;

    private LegFx() {
    }

    /** client/dragon/UoFx: Black Leg's own (700 to 719). */
    public static void accept(S2CUoFx m) {
        int user = m.user();
        switch (m.kind()) {
            case BlackLeg.LEG -> {
                Burn b = BURNS.computeIfAbsent(user, Burn::new);
                if (m.bx() > 0.5F) {
                    if (!b.lit) {
                        b.lit = true;
                        b.litAt = m.ticks() == 1 ? clock - (long) LegFire.CATCH : clock; // a reminder: burning already
                        b.outAt = -1;
                    }
                    b.blue = m.by() > 0.5F;
                    b.beat = clock;
                } else if (b.lit) {
                    b.lit = false;
                    b.outAt = clock;
                }
            }
            case BlackLeg.SCORCH -> {
                if (SCORCHES.size() < 48) {
                    Vec3 a = new Vec3(m.ax(), m.ay(), m.az());
                    double l = a.m_82553_();
                    a = l < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : a.m_82490_(1.0 / l);
                    SCORCHES.add(new Scorch(new Vec3(m.x(), m.y(), m.z()), a, m.by() > 0.5F, clock, (int) (clock * 31 + user)));
                }
            }
            default -> {
            }
        }
    }

    /**
     * client/StyleFx: a blow of {@code move} thrown by {@code user} from {@code feet} along {@code facing} ({@code code}: its weight, + 10
     * all round): a Black Leg kick of a burning leg leaves fire along the path the foot swept.
     */
    public static void swing(int user, StyleMove move, Vec3 feet, Vec3 facing, int code) {
        if (move.style() != FightingStyle.BLACK_LEG) {
            return;
        }
        Burn b = BURNS.get(user);
        if (b == null || !b.lit || SWIPES.size() >= 24) {
            return;
        }
        boolean round = code / 10 % 2 == 1;
        int seed = (int) (clock * 131 + user * 7 + SWIPES.size());
        // which blow of the move this is: the server sends one swing a blow, in order
        long[] last = BLOWS.get(user);
        int blow = last != null && last[0] == move.ordinal() && clock - last[2] <= move.duration() ? (int) last[1] + 1 : 0;
        BLOWS.put(user, new long[] {move.ordinal(), blow, clock});
        double[] arc = LegFire.arc(move, round, blow, com.hexhaki.piece.client.npc.StylePoser::sample);
        // the hip the foot swung round, from the player's frame (x to their left, z ahead) into the world
        double fx = facing.f_82479_;
        double fz = facing.f_82481_;
        Vec3 at = feet.m_82520_(arc[5] * fz + arc[6] * fx, arc[4], arc[6] * fz - arc[5] * fx);
        SWIPES.add(new Swipe(at, fx, fz, arc, b.blue, clock, seed));
    }

    /** How far alight {@code b} is now: 0 to 1. */
    static double power(Burn b, float partial) {
        return b.lit ? LegFire.power(clock - b.litAt + partial, false) : b.outAt < 0 ? 0.0 : LegFire.power(clock - b.outAt + partial, true);
    }

    // ------------------------------------------------------------------------------------------------------ where the leg is

    /** The layer on every player skin: where the right leg's knee and foot are drawn this frame, in the camera's view. */
    public static final class Layer extends RenderLayer<AbstractClientPlayer, EntityModel<AbstractClientPlayer>> {
        public Layer(RenderLayerParent<AbstractClientPlayer, EntityModel<AbstractClientPlayer>> parent) {
            super(parent);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
                            float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (!framing || BURNS.isEmpty()) {
                return;
            }
            Burn b = BURNS.get(player.m_19879_());
            if (b == null || !(this.m_117386_() instanceof PlayerModel<?> model)) {
                return;
            }
            try {
                if (!model.f_102813_.f_104207_) {
                    return;
                }
                pose.m_85836_();
                model.f_102813_.m_104299_(pose);
                Matrix4f m = pose.m_85850_().m_252922_();
                Vector3f knee = m.transformPosition(new Vector3f(0.0F, KNEE, 0.0F));
                float[] f = foot(player);
                Vector3f foot = m.transformPosition(new Vector3f(f[0], f[1], f[2]));
                pose.m_85849_();
                b.view[0] = knee.x;
                b.view[1] = knee.y;
                b.view[2] = knee.z;
                b.view[3] = foot.x;
                b.view[4] = foot.y;
                b.view[5] = foot.z;
                b.seen = frame;
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "LegFx.drawing");
                // a leg never stops the player from being drawn
            }
        }
    }

    /**
     * The foot in the leg's own frame (blocks from the hip), where the animation's knee bend puts it: bendy-lib bends the leg's box about
     * its middle, so the shin's fire follows a chambered or bent kick instead of a straight leg.
     */
    static float[] foot(AbstractClientPlayer player) {
        if (player instanceof IAnimatedPlayer animated) {
            AnimationApplier animation = animated.playerAnimator_getAnimation();
            if (animation != null && animation.isActive()) {
                Pair<Float, Float> bend = animation.getBend("rightLeg");
                if (bend != null) {
                    return ArmBend.bent(bend.getLeft(), bend.getRight(), -2.0F, 2.0F, 0.0F, 0.0F, FOOT, 0.0F);
                }
            }
        }
        return new float[] {0.0F, FOOT, 0.0F};
    }

    /** The layer on both player renderers (wide and slim arms) and any other player skin, as they are built. */
    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        @SuppressWarnings({"rawtypes", "unchecked"})
        public static void addLayers(EntityRenderersEvent.AddLayers event) {
            for (String skin : event.getSkins()) {
                LivingEntityRenderer renderer = event.getSkin(skin);
                if (renderer != null) {
                    renderer.m_115326_(new Layer(renderer));
                }
            }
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

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            frame++;
            framing = true;
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        framing = false;
        if (BURNS.isEmpty() && SCORCHES.isEmpty() && SWIPES.isEmpty()) {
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
            draw(minecraft, level, new Matrix4f(SINK.matrix).invert(), cam, partial);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "LegFx.stage");
            clear();
        }
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
    }

    static void draw(Minecraft minecraft, ClientLevel level, Matrix4f back, Vec3 cam, float partial) {
        double now = clock + partial;
        LocalPlayer self = minecraft.f_91074_;
        double[] leg = new double[6];
        for (Map.Entry<Integer, Burn> e : BURNS.entrySet()) {
            Burn b = e.getValue();
            double power = power(b, partial);
            if (power < 0.02) {
                continue;
            }
            Entity user = level.m_6815_(e.getKey());
            if (user == null || user.m_20145_() || user.m_20318_(partial).m_82557_(cam) > FAR * FAR) {
                continue;
            }
            if (b.seen == frame) {
                // the leg as the game drew it, turned back from the camera's view into the world (camera-relative)
                for (int k = 0; k < 2; k++) {
                    Vector3f p = back.transformPosition(new Vector3f(b.view[k * 3], b.view[k * 3 + 1], b.view[k * 3 + 2]));
                    leg[k * 3] = p.x;
                    leg[k * 3 + 1] = p.y;
                    leg[k * 3 + 2] = p.z;
                }
            } else if (user == self && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
                if (!firstPerson(self, cam, partial, leg)) {
                    continue; // the game draws no legs in the first person but a kick's
                }
            } else {
                continue;
            }
            // the foot's speed, from where it was drawn before (the flames stream back off a swung leg)
            double wx = leg[3] + cam.f_82479_;
            double wy = leg[4] + cam.f_82480_;
            double wz = leg[5] + cam.f_82481_;
            double dt = now - b.at;
            if (b.at >= 0.0 && dt > 0.02 && dt < 3.0) {
                double k = Math.min(1.0, dt * 0.9);
                b.vx += ((wx - b.fx) / dt - b.vx) * k;
                b.vy += ((wy - b.fy) / dt - b.vy) * k;
                b.vz += ((wz - b.fz) / dt - b.vz) * k;
            } else if (b.at < 0.0 || dt >= 3.0) {
                b.vx = 0.0;
                b.vy = 0.0;
                b.vz = 0.0;
            }
            if (dt > 0.02 || b.at < 0.0) {
                b.fx = wx;
                b.fy = wy;
                b.fz = wz;
                b.at = now;
            }
            LegFire.leg(SINK, leg[0], leg[1], leg[2], leg[3], leg[4], leg[5], b.vx, b.vy, b.vz, power, now, b.blue, b.seed);
        }
        for (Swipe w : SWIPES) {
            // the foot has already swept most of the arc when the blow is thrown
            double age = now - w.born() + LegFire.SWEEP * 0.75;
            if (age < LegFire.SWIPE_LIFE && w.at().m_82557_(cam) < FAR * FAR) {
                double[] a = w.arc();
                LegFire.swipe(SINK, w.at().f_82479_ - cam.f_82479_, w.at().f_82480_ - cam.f_82480_, w.at().f_82481_ - cam.f_82481_, w.fx(),
                    w.fz(), a[0], a[1], a[2], a[3], age, w.blue(), w.seed());
            }
        }
        for (Scorch s : SCORCHES) {
            double age = now - s.born();
            if (age < LegFire.SCORCH_LIFE && s.at().m_82557_(cam) < FAR * FAR) {
                LegFire.scorch(SINK, s.at().f_82479_ - cam.f_82479_, s.at().f_82480_ - cam.f_82480_, s.at().f_82481_ - cam.f_82481_,
                    s.a().f_82479_, s.a().f_82480_, s.a().f_82481_, age, s.blue(), s.seed());
            }
        }
    }

    /** The local player's right leg in the first person, in a kick FirstPersonLegs draws: knee and foot, camera-relative. */
    static boolean firstPerson(LocalPlayer self, Vec3 cam, float partial, double[] out) {
        float[][] pose = FirstPersonLegs.kicking(partial);
        if (pose == null) {
            return false;
        }
        Vec3 feet = self.m_20318_(partial);
        double yaw = Math.toRadians(self.f_20884_ + wrap(self.f_20883_ - self.f_20884_) * partial);
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        for (int k = 0; k < 2; k++) {
            double[] p = StyleRig.limb(pose, StyleRig.RIGHT_LEG, 0.0, k == 0 ? 0.5 : 0.95, 0.0);
            out[k * 3] = feet.f_82479_ + p[0] * cos - p[2] * sin - cam.f_82479_;
            out[k * 3 + 1] = feet.f_82480_ + p[1] - cam.f_82480_;
            out[k * 3 + 2] = feet.f_82481_ + p[0] * sin + p[2] * cos - cam.f_82481_;
        }
        return true;
    }

    static float wrap(float degrees) {
        float d = degrees % 360.0F;
        if (d >= 180.0F) {
            d -= 360.0F;
        }
        if (d < -180.0F) {
            d += 360.0F;
        }
        return d;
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
        ClientLevel level = minecraft.f_91073_;
        for (Burn b : BURNS.values()) {
            if (b.lit && clock - b.beat > STALE) {
                b.lit = false; // no word for too long (out of sight, or the word lost): taken for put out
                b.outAt = clock;
            }
        }
        BURNS.entrySet().removeIf(e -> !e.getValue().lit && clock - e.getValue().outAt > LegFire.CATCH + 1 || level.m_6815_(e.getKey()) == null);
        SCORCHES.removeIf(s -> clock - s.born() > LegFire.SCORCH_LIFE + 1);
        SWIPES.removeIf(w -> clock - w.born() > LegFire.SWIPE_LIFE + 1);
    }

    /** Whether the local player's leg burns now (the HUD's Diable Jambe line). */
    public static boolean burning() {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        Burn b = self == null ? null : BURNS.get(self.m_19879_());
        return b != null && b.lit;
    }

    static void clear() {
        BURNS.clear();
        SCORCHES.clear();
        SWIPES.clear();
        BLOWS.clear();
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }
}
