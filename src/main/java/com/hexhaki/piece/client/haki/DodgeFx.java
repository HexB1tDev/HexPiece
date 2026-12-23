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
package com.hexhaki.piece.client.haki;

import com.hexhaki.HexHaki;
import com.hexhaki.piece.client.fx.Glow;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.haki.Dodge;
import com.hexhaki.piece.haki.DodgeArt;
import com.hexhaki.piece.haki.DodgeRules;
import com.hexhaki.piece.network.S2CDodge;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Ease;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * Visual Haki's dodges as they are seen and travelled (S2CDodge). The clip plays on a layer of its own over every other, keying only the
 * parts it moves, so whatever else the body was doing goes on under it. One's own body is carried along the dodge's path a tick at a time
 * (haki/DodgeRules.along, up, bow), the view tilting with it and coming round to whoever struck after a flip over them or a spin past them.
 * The air it leaves behind closes with a ring and thin streaks at the height of the body, and fading images of it hang along its way
 * (DodgeGhosts); a shot let by leaves a small ring where it passed.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class DodgeFx {
    static final ResourceLocation LAYER = HexHaki.id("piece_dodge");
    /** Over every clip's layer, under Rage's twitch of the head. */
    static final int PRIORITY = 3000;
    /** How long a shot's dodge holds the body to the look (ticks). */
    static final int LET_BY = 9;

    static final class Run {
        final Dodge dodge;
        final Vec3 go;
        final double rise;
        final float turn;
        /** Where it began (one's own feet, the world), and the shot's flight. */
        final Vec3 from;
        /** Ticks since it began. */
        int age;
        /** How far of its turn the view has come. */
        float turned;
        /** The last image left (DodgeGhosts). */
        double ghost = -9.0;

        Run(Dodge dodge, S2CDodge m, Vec3 from) {
            this.dodge = dodge;
            this.go = new Vec3(m.x(), 0.0, m.z());
            this.rise = m.y();
            this.turn = m.turn();
            this.from = from;
        }

        /** How long it holds the body. */
        int held() {
            return this.dodge.part() ? LET_BY : this.dodge.ticks + 4;
        }

        /** Where it is at {@code t} ticks, from where it began. */
        Vec3 at(double t) {
            double part = t / this.dodge.ticks;
            double along = DodgeRules.along(this.dodge, part);
            double bow = DodgeRules.bow(this.dodge, part) * (this.dodge.left() ? -1.0 : 1.0);
            return new Vec3(this.go.f_82479_ * along - this.go.f_82481_ * bow, this.rise * DodgeRules.up(part),
                this.go.f_82481_ * along + this.go.f_82479_ * bow);
        }
    }

    static final Map<Integer, Run> RUNS = new HashMap<>();

    private DodgeFx() {
    }

    public static void accept(S2CDodge message) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null || !(level.m_6815_(message.entity()) instanceof AbstractClientPlayer player)) {
            return;
        }
        Dodge dodge = Dodge.byCode(message.dodge());
        boolean again = RUNS.containsKey(message.entity());
        RUNS.put(message.entity(), new Run(dodge, message, player.m_20182_()));
        KeyframeAnimation data = PlayerAnimationRegistry.getAnimation(HexHaki.id(dodge.clip()));
        if (data == null) {
            return;
        }
        ModifierLayer<IAnimation> layer = layer(player);
        KeyframeAnimationPlayer clip = new KeyframeAnimationPlayer(data);
        if (again) {
            layer.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(1, Ease.INOUTQUAD), clip);
        } else {
            layer.setAnimation(clip); // its first key is a tick in: it eases out of whatever the body was doing by itself
        }
    }

    @SuppressWarnings("unchecked")
    private static ModifierLayer<IAnimation> layer(AbstractClientPlayer player) {
        PlayerAnimationAccess.PlayerAssociatedAnimationData data = PlayerAnimationAccess.getPlayerAssociatedData(player);
        if (data.get(LAYER) instanceof ModifierLayer<?> layer) {
            return (ModifierLayer<IAnimation>) layer;
        }
        ModifierLayer<IAnimation> layer = new ModifierLayer<>();
        PlayerAnimationAccess.getPlayerAnimLayer(player).addAnimLayer(PRIORITY, layer);
        data.set(LAYER, layer);
        return layer;
    }

    /** One's own dodge under way, or null. */
    private static Run own() {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self == null || RUNS.isEmpty() ? null : RUNS.get(self.m_19879_());
    }

    /** One's own body carried on its way, before the game moves it this tick. */
    @SubscribeEvent
    public static void travel(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START || event.player != Minecraft.m_91087_().f_91074_) {
            return;
        }
        Run run = own();
        if (run == null || run.dodge.part() || run.age > run.dodge.ticks || event.player.m_20159_()) {
            return;
        }
        Vec3 now = event.player.m_20184_();
        if (run.age == run.dodge.ticks) {
            Vec3 last = run.at(run.age).m_82546_(run.at(run.age - 1.0));
            event.player.m_20334_(last.f_82479_ * 0.4, now.f_82480_, last.f_82481_ * 0.4); // come to a stop, not a wall
            return;
        }
        Vec3 step = run.at(run.age + 1.0).m_82546_(run.at(run.age));
        event.player.m_20334_(step.f_82479_, run.rise > 0.0 ? step.f_82480_ : now.f_82480_, step.f_82481_);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        DodgeGhosts.tick();
        if (RUNS.isEmpty() || Minecraft.m_91087_().m_91104_()) {
            return;
        }
        for (Iterator<Map.Entry<Integer, Run>> each = RUNS.entrySet().iterator(); each.hasNext();) {
            Map.Entry<Integer, Run> e = each.next();
            Run run = e.getValue();
            if (level == null || ++run.age > Math.max(run.held(), 14) || !(level.m_6815_(e.getKey()) instanceof AbstractClientPlayer player)) {
                each.remove();
                continue;
            }
            if (run.age <= run.held()) {
                // left and right are the look's: the body, which otherwise lags it, turns to it
                player.f_20883_ = player.f_20885_;
                player.f_20884_ = player.f_20886_;
            }
        }
    }

    /** The view coming round with the body, a frame at a time (one's own look is not eased between ticks by the game). */
    @SubscribeEvent
    public static void frame(TickEvent.RenderTickEvent event) {
        Run run = own();
        if (event.phase != TickEvent.Phase.START || run == null || run.dodge.part() || run.turn == 0.0F || Minecraft.m_91087_().m_91104_()) {
            return;
        }
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        double t = Math.max(0.0, Math.min(1.0, ((run.age + event.renderTickTime) / run.dodge.ticks - 0.2) / 0.75));
        float to = (float) (run.turn * t * t * (3.0 - 2.0 * t));
        float by = to - run.turned;
        run.turned = to;
        self.m_146922_(self.m_146908_() + by);
        self.f_19859_ += by;
    }

    /** How far the view tips over with a dodge, {left-right, up-down} in degrees at {@code t} ticks: quickly there, gently back. */
    static double[] tip(Dodge dodge, double t) {
        double length = dodge.part() ? LET_BY : dodge.ticks + 3.0;
        double x = Math.max(0.0, Math.min(1.0, t / length));
        double in = Math.min(1.0, t / 1.5);
        double swell = in * (1.0 - x) * (1.0 - x) * (1.0 + 2.0 * x);
        double side = dodge.left() ? -1.0 : dodge.name().endsWith("_RIGHT") ? 1.0 : 0.0;
        double roll = switch (dodge.kind()) {
            case "HEAD" -> 15.0;
            case "CHEST", "STEP", "SPIN" -> 7.0;
            case "LEG" -> 3.0;
            default -> 12.0;
        };
        double pitch = switch (dodge) {
            case LEAN -> -16.0;
            case HEAD_BACK -> -8.0;
            case BACKFLIP, BACKSPRING -> -12.0;
            case BOW, DUCK, OVER -> 11.0;
            default -> 0.0;
        };
        return new double[] {side * roll * swell, pitch * swell};
    }

    /** One's own eyes go with the head, in the first person. */
    @SubscribeEvent
    public static void view(ViewportEvent.ComputeCameraAngles event) {
        Run run = own();
        if (run == null || !Minecraft.m_91087_().f_91066_.m_92176_().m_90612_()) {
            return;
        }
        double[] tip = tip(run.dodge, run.age + event.getPartialTick());
        event.setRoll(event.getRoll() + (float) tip[0]);
        event.setPitch((float) Math.max(-90.0, Math.min(90.0, event.getPitch() + tip[1])));
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        RUNS.clear();
        DodgeGhosts.clear();
    }

    // ------------------------------------------------------------------------------------------------------- the air it moves

    private static final class Writer implements FireMesh.Sink {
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

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || RUNS.isEmpty() || level == null) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        SINK.matrix = pose.m_85850_().m_252922_();
        RenderType type = RenderType.m_269166_();
        SINK.buffer = buffers.m_6299_(type);
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        boolean first = minecraft.f_91066_.m_92176_().m_90612_();
        for (Map.Entry<Integer, Run> e : RUNS.entrySet()) {
            Run run = e.getValue();
            Entity body = level.m_6815_(e.getKey());
            if (body == null || body.m_20238_(cam) > 96.0 * 96.0) {
                continue;
            }
            double t = run.age + partial;
            boolean own = first && body == minecraft.f_91074_;
            if (run.dodge.part()) {
                if (run.rise >= 0.0 && !own) {
                    Vec3 at = run.from.m_82546_(cam);
                    DodgeArt.passed(SINK, at.f_82479_ + run.go.f_82479_, at.f_82480_ + run.rise, at.f_82481_ + run.go.f_82481_, run.turn, t);
                }
            } else {
                Vec3 from = run.from.m_82546_(cam);
                Vec3 at = body.m_20318_(partial).m_82546_(cam);
                DodgeArt.left(SINK, from.f_82479_, from.f_82480_, from.f_82481_, at.f_82479_, at.f_82480_, at.f_82481_, run.go.f_82479_,
                    run.go.f_82481_, t, run.dodge.ticks, e.getKey() * 31 + run.dodge.ordinal(), own);
            }
        }
        buffers.m_109912_(type);
        SINK.buffer = null;
    }
}
