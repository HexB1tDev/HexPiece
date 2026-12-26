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
package com.hexhaki.piece.client.kuku;

import com.hexhaki.piece.client.ClientMemory;
import com.hexhaki.piece.client.FirstPersonLight;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.kuku.KukuArt;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.KukuKit;
import com.hexhaki.piece.style.StyleRig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The Kuku Kuku no Mi on every client: its messages (S2CUoFx kinds {@link KukuKit#COOK_FX} to {@link KukuKit#POP_FX}, handed on by
 * client/lesser/LesserFx) kept for their lives and drawn with {@link KukuArt}; the dishes themselves, on their way out of the pan and in the
 * hand as they are eaten, are the game's own items, drawn as items are.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class KukuFx {
    record Show(int kind, int id, int user, Vec3 at, Vec3 way, ItemStack food, double size, long born, int life, int seed) {
    }

    private static final List<Show> SHOWS = ClientMemory.of(new ArrayList<>());
    private static final int MOST = 64;
    private static final double FAR = 80.0;
    /** The flares a sweep leaves, from the hip round to the shoulder: when each lights up, and how far round it is (radians, right positive). */
    private static final int FLARES = 7;
    private static long clock;

    private KukuFx() {
    }

    /** One of the fruit's messages. */
    public static void accept(S2CUoFx m) {
        if (SHOWS.size() >= MOST) {
            SHOWS.remove(0);
        }
        int data = (int) m.bx();
        boolean dish = m.kind() == KukuKit.DISH_FX || m.kind() == KukuKit.MEAL_FX;
        ItemStack food = dish ? new ItemStack(Item.m_41445_(data), 1) : ItemStack.f_41583_;
        int life = switch (m.kind()) {
            case KukuKit.COOK_FX -> KukuKit.TOSS - 3 + KukuArt.FLAMBE_LIFE;
            case KukuKit.SWEEP_FX -> KukuKit.FLARE_UNTIL + KukuArt.FLAMBE_LIFE;
            default -> m.ticks();
        };
        SHOWS.add(new Show(m.kind(), m.id(), m.user(), new Vec3(m.x(), m.y(), m.z()), new Vec3(m.ax(), m.ay(), m.az()), food, m.size(), clock, life,
            (int) (clock * 31L + m.user() * 17L + m.id() * 5L)));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            clock++;
            if (!SHOWS.isEmpty()) {
                SHOWS.removeIf(s -> clock > s.born + s.life);
            }
        }
    }

    private static final class Writer implements FireMesh.Sink {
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

    private static final Writer SINK = new Writer();

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        boolean items = event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES;
        if (SHOWS.isEmpty() || !items && event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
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
        PoseStack pose = event.getPoseStack();
        if (items) {
            boolean drawn = false;
            for (Show s : SHOWS) {
                if (!s.food.m_41619_() && s.at.m_82557_(cam) < FAR * FAR) {
                    drawn |= food(minecraft, level, s, pose, buffers, cam, partial);
                }
            }
            if (drawn) {
                buffers.m_109911_();
            }
            return;
        }
        RenderType type = RenderType.m_269166_();
        SINK.matrix = pose.m_85850_().m_252922_();
        SINK.buffer = buffers.m_6299_(type);
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        try {
            for (Show s : SHOWS) {
                if (s.at.m_82557_(cam) < FAR * FAR) {
                    draw(minecraft, level, s, cam, partial);
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "KukuFx.stage");
            SHOWS.clear();
        }
        FireMesh.palette(FireMesh.BAND);
        buffers.m_109912_(type);
        SINK.buffer = null;
    }

    private static boolean own(Minecraft minecraft, Player player) {
        return player == minecraft.f_91074_ && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON;
    }

    /** A point in front of {@code player}'s eye: {@code right}, {@code up} and {@code ahead} of it. */
    private static Vec3 view(Player player, double right, double up, double ahead, float partial) {
        Vec3 f = player.m_20252_(partial);
        Vec3 r = f.m_82537_(new Vec3(0, 1, 0));
        r = r.m_82556_() < 1.0E-6 ? new Vec3(-1, 0, 0) : r.m_82541_();
        Vec3 u = r.m_82537_(f);
        return player.m_20299_(partial).m_82549_(r.m_82490_(right)).m_82549_(u.m_82490_(up)).m_82549_(f.m_82490_(ahead));
    }

    /** Where {@code player}'s right or left hand is, as its clip poses it; in first person where that hand would be seen. */
    private static Vec3 hand(Minecraft minecraft, Player player, boolean right, float partial) {
        if (own(minecraft, player)) {
            Vec3 fist = right ? FirstPersonLight.fist(player, partial) : null;
            return fist != null ? fist : view(player, right ? 0.34 : -0.2, -0.3, 0.8, partial);
        }
        Vec3 at = FirstPersonLight.arm(player, right ? StyleRig.RIGHT_ARM : StyleRig.LEFT_ARM, 1.12, "kuku_", partial);
        return at != null ? at : player.m_20318_(partial).m_82520_(0.0, 1.1, 0.0);
    }

    private static void draw(Minecraft minecraft, ClientLevel level, Show s, Vec3 cam, float partial) {
        double age = clock - s.born + partial;
        Vec3 p = s.at.m_82546_(cam);
        Player user = level.m_6815_(s.user) instanceof Player player ? player : null;
        switch (s.kind) {
            case KukuKit.COOK_FX -> {
                if (user != null && age >= KukuKit.TOSS - 3) {
                    Vec3 h = hand(minecraft, user, true, partial).m_82546_(cam);
                    double size = own(minecraft, user) ? 0.36 : 0.46;
                    KukuArt.flambe(SINK, h.f_82479_, h.f_82480_ + 0.1, h.f_82481_, size, age - (KukuKit.TOSS - 3), s.seed);
                }
            }
            case KukuKit.SWEEP_FX -> {
                // (it goes where its user goes and looks, as the server's does)
                Vec3 from = user == null ? p : user.m_20318_(partial).m_82520_(0.0, user.m_20192_() - 0.35, 0.0).m_82546_(cam);
                Vec3 look = user == null ? s.way : user.m_20252_(partial);
                KukuArt.sweep(SINK, from.f_82479_, from.f_82480_, from.f_82481_, look.f_82479_, look.f_82480_, look.f_82481_, s.size, FLARES, age - KukuKit.FLARE_FROM, s.seed);
            }
            case KukuKit.MEAL_FX -> {
                if (user == null) {
                    return;
                }
                Vec3 h = hold(minecraft, user, age, partial).m_82546_(cam);
                KukuArt.pop(SINK, h.f_82479_, h.f_82480_, h.f_82481_, own(minecraft, user) ? 0.3 : 0.5, age - 1.0, s.seed);
                Vec3 look = user.m_20252_(partial);
                for (int k = 0; k < KukuKit.BITES.length; k++) {
                    KukuArt.crumbs(SINK, h.f_82479_, h.f_82480_ + 0.05, h.f_82481_, look.f_82479_, look.f_82481_, age - KukuKit.BITES[k], 0xD9A05A, s.seed + k * 11);
                }
            }
            case KukuKit.FEAST_FX -> KukuArt.serve(SINK, p.f_82479_, p.f_82480_, p.f_82481_, s.way.f_82479_, s.way.f_82481_, age, s.seed);
            case KukuKit.POP_FX -> KukuArt.pop(SINK, p.f_82479_, p.f_82480_, p.f_82481_, s.size, age, s.seed);
            case KukuKit.DISH_FX -> {
                if (s.id == 0) {
                    KukuArt.pop(SINK, p.f_82479_, p.f_82480_ + 0.3, p.f_82481_, 0.7, age, s.seed);
                }
            }
            default -> {
            }
        }
    }

    /** Where the meal is held: in the left hand; through one's own eyes just under the view's middle, closer at each bite. */
    private static Vec3 hold(Minecraft minecraft, Player user, double age, float partial) {
        if (!own(minecraft, user)) {
            return hand(minecraft, user, false, partial);
        }
        double near = KukuArt.bitten(age, KukuKit.BITES);
        return view(user, -0.13 + 0.07 * near, -0.34 + 0.17 * near - 0.4 * KukuArt.lifted(age), 0.72 - 0.16 * near, partial);
    }

    private static final double[] AT = new double[4];

    /** The dish of {@code s} where it is now; whether anything of it was drawn. */
    private static boolean food(Minecraft minecraft, ClientLevel level, Show s, PoseStack pose, MultiBufferSource buffers, Vec3 cam, float partial) {
        double age = clock - s.born + partial;
        if (!(level.m_6815_(s.user) instanceof Player user)) {
            return false;
        }
        boolean own = own(minecraft, user);
        Vec3 at;
        double size;
        double turn;
        double yaw = Math.toRadians(user.f_20884_ + wrap(user.f_20883_ - user.f_20884_) * partial);
        if (s.kind == KukuKit.MEAL_FX) {
            size = KukuArt.left(age, KukuKit.BITES) * (own ? 0.3 : 0.58);
            at = hold(minecraft, user, age, partial);
            turn = own ? user.m_146908_() : Math.toDegrees(yaw);
        } else {
            Vec3 to = user.m_20318_(partial).m_82520_(0.0, own ? user.m_20192_() - 0.55 : 1.0, 0.0);
            int n = Math.max(1, (int) Math.round(s.way.f_82479_));
            KukuArt.dish(new double[] {s.at.f_82479_, s.at.f_82480_, s.at.f_82481_}, new double[] {to.f_82479_, to.f_82480_, to.f_82481_}, -Math.cos(yaw), -Math.sin(yaw), s.id, n, age, AT);
            at = new Vec3(AT[0], AT[1], AT[2]);
            size = 0.55 * AT[3];
            turn = Math.toDegrees(yaw) + age * 24.0 + s.id * 50.0;
        }
        if (size < 0.02) {
            return false;
        }
        pose.m_85836_();
        pose.m_85837_(at.f_82479_ - cam.f_82479_, at.f_82480_ - cam.f_82480_, at.f_82481_ - cam.f_82481_);
        pose.m_252781_(Axis.f_252436_.m_252977_((float) -turn));
        pose.m_85841_((float) size, (float) size, (float) size);
        minecraft.m_91291_().m_269128_(s.food, ItemDisplayContext.FIXED, LevelRenderer.m_109541_(level, BlockPos.m_274561_(at.f_82479_, at.f_82480_, at.f_82481_)), OverlayTexture.f_118083_, pose,
            buffers, level, s.seed);
        pose.m_85849_();
        return true;
    }

    private static float wrap(float degrees) {
        float d = degrees % 360.0F;
        return d >= 180.0F ? d - 360.0F : d < -180.0F ? d + 360.0F : d;
    }
}
