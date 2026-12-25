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
package com.hexhaki.piece.client.gun;

import com.hexhaki.piece.aim.Butt;
import com.hexhaki.piece.aim.Lesson;
import com.hexhaki.piece.client.AbilityHud;
import com.hexhaki.piece.client.ChatLift;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.cosy.CosyLimb;
import com.hexhaki.piece.network.C2SAim;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CAim;
import com.hexhaki.piece.ui.AimHudView;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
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
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Shooting lessons on this screen (server/AimServer runs them): the straw target of every one near (aim/Butt), and one's own as a teacher: the
 * part of the stance under the sight, the learner's sight led by where one looks (aim/Lesson.Sight, played here), sneak to have them hold their
 * breath, a click for "now". Everything else a click does waits until the lesson is over.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class AimFx {
    static final String OVERLAY = "hexpiece_aim";
    static final ResourceLocation TEXTURE = ResourceLocation.m_214293_("hexhaki", Butt.TEXTURE);
    /** One not heard of for so long is over (ticks); the straw stands up and goes in so many; from how far off it is seen (blocks). */
    static final int SILENT = 240;
    static final double GROWS = 7.0;
    static final double SEEN = 72.0;
    /** The view closes on the straw by so much, looking within so many degrees of it. */
    static final double ZOOM = 0.52;
    static final double NEAR = 15.0;
    /** The body is touched so near its middle, from so far off (blocks). */
    static final double REACH = 6.0;
    static final double BESIDE = 0.95;
    static final int FULL_BRIGHT = 0xF000F0;

    private static final class Seen {
        S2CAim m;
        long heard;
        long since;
        double grown;
        double grownWas;
        boolean over;
        Lesson.Sight sight;
        int shot = -1;
        boolean told;
    }

    private static final Map<Integer, Seen> LESSONS = new HashMap<>();
    private static final AimHudView.State HUD = new AimHudView.State();
    private static final Ink INK = new Ink();
    private static long clock;
    private static double shown;
    private static double shownWas;
    private static double zoom;
    private static double zoomWas;
    private static boolean pressed;

    private AimFx() {
    }

    public static void accept(S2CAim m) {
        Seen seen = LESSONS.get(m.npc());
        if (!m.on()) {
            if (seen != null) {
                seen.over = true;
            }
            return;
        }
        if (seen == null || seen.over || seen.m.seed() != m.seed()) {
            double grown = seen == null ? 0.0 : seen.grown;
            LESSONS.put(m.npc(), seen = new Seen());
            seen.grown = grown;
            seen.since = clock;
        } else if (seen.m.phase() != m.phase() || seen.m.marks().length != m.marks().length) {
            seen.since = clock;
        }
        seen.m = m;
        seen.heard = clock;
    }

    /** One's own lesson as the teacher; null: none. */
    private static Seen own() {
        LocalPlayer player = LESSONS.isEmpty() ? null : Minecraft.m_91087_().f_91074_;
        if (player != null) {
            for (Seen seen : LESSONS.values()) {
                if (!seen.over && seen.m.teacher() == player.m_19879_()) {
                    return seen;
                }
            }
        }
        return null;
    }

    /** Whether one is in the middle of teaching. */
    public static boolean holds() {
        return own() != null;
    }

    /** Its height from the bottom of the screen (client/ChatLift). */
    public static int high() {
        return HUD.bars + AimHudView.HIGH;
    }

    private static Lesson.Phase phase(Seen seen) {
        return Lesson.Phase.byOrdinal(seen.m.phase());
    }

    /** The point (x, y) of the face in the world. */
    private static Vec3 point(S2CAim m, double x, double y) {
        double a = Math.toRadians(m.yaw());
        return new Vec3(m.x() - Math.cos(a) * x, m.y() + Butt.HIGH + y, m.z() - Math.sin(a) * x);
    }

    /** Where the one of entity id {@code npc} points their gun, at a lesson; null: they are at none. */
    public static Vec3 aimed(int npc, float partial) {
        Seen seen = LESSONS.isEmpty() ? null : LESSONS.get(npc);
        if (seen == null || seen.over) {
            return null;
        }
        boolean led = seen.sight != null && phase(seen) == Lesson.Phase.AIM;
        return point(seen.m, led ? seen.sight.x(partial) : 0.0, led ? seen.sight.y(partial) : 0.0);
    }

    /** How full of air they are. */
    public static float lungs(int npc, double time) {
        Seen seen = LESSONS.isEmpty() ? null : LESSONS.get(npc);
        return seen != null && seen.sight != null ? (float) seen.sight.lungs() : 0.5F - 0.5F * (float) Math.cos(time * Math.PI * 2.0 / 76.0);
    }

    /** Where one looks on the face's plane {right, up}, far off it if one looks elsewhere. */
    private static double[] looks(S2CAim m, LocalPlayer player) {
        Vec3 eye = player.m_146892_();
        Vec3 look = player.m_20154_();
        double a = Math.toRadians(m.yaw());
        double ax = -Math.sin(a);
        double az = Math.cos(a);
        double toward = look.f_82479_ * ax + look.f_82481_ * az;
        if (toward < 0.15) {
            return new double[] {Lesson.FARTHEST, -Lesson.FARTHEST};
        }
        double t = ((m.x() - eye.f_82479_) * ax + (m.z() - eye.f_82481_) * az) / toward;
        double x = eye.f_82479_ + look.f_82479_ * t - m.x();
        double z = eye.f_82481_ + look.f_82481_ * t - m.z();
        return new double[] {-(x * Math.cos(a) + z * Math.sin(a)), eye.f_82480_ + look.f_82480_ * t - m.y() - Butt.HIGH};
    }

    /** Which part of how they stand one looks at; null: none. */
    private static Lesson.Fault under(Seen seen, LocalPlayer player) {
        Entity body = player.m_9236_().m_6815_(seen.m.npc());
        if (body == null) {
            return null;
        }
        Vec3 eye = player.m_146892_();
        Vec3 look = player.m_20154_();
        double flat = look.f_82479_ * look.f_82479_ + look.f_82481_ * look.f_82481_;
        if (flat < 1.0E-4) {
            return null;
        }
        // where the look passes nearest to their middle
        double dx = body.m_20185_() - eye.f_82479_;
        double dz = body.m_20189_() - eye.f_82481_;
        double t = (dx * look.f_82479_ + dz * look.f_82481_) / flat;
        if (t < 0.2 || t > REACH || Math.hypot(look.f_82479_ * t - dx, look.f_82481_ * t - dz) > BESIDE) {
            return null;
        }
        double height = (eye.f_82480_ + look.f_82480_ * t - body.m_20186_()) / body.m_20206_();
        return height < -0.08 || height > 1.1 ? null : Lesson.Fault.at(height);
    }

    @SubscribeEvent
    public static void aimTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.m_91104_()) {
            return;
        }
        clock++;
        shownWas = shown;
        zoomWas = zoom;
        LESSONS.values().removeIf(seen -> {
            seen.over |= clock - seen.heard > SILENT;
            seen.grownWas = seen.grown;
            seen.grown = Math.max(0.0, Math.min(1.0, seen.grown + (seen.over ? -1.0 : 1.0) / GROWS));
            return seen.over && seen.grownWas <= 0.0;
        });
        LocalPlayer player = minecraft.f_91074_;
        Seen own = own();
        boolean near = false;
        if (own != null && player != null) {
            Lesson.Phase phase = phase(own);
            HUD.under = phase == Lesson.Phase.STANCE ? under(own, player) : null;
            double[] at = looks(own.m, player);
            near = (phase == Lesson.Phase.AIM || phase == Lesson.Phase.LOADS) && Math.hypot(at[0], at[1]) < Math.tan(Math.toRadians(NEAR)) * 9.0;
            if (phase == Lesson.Phase.AIM) {
                int shot = own.m.marks().length / 2;
                if (own.sight == null || own.shot != shot) {
                    own.sight = new Lesson.Sight(own.m.seed(), shot, own.m.skill());
                    own.shot = shot;
                    own.told = false;
                }
                boolean hold = minecraft.f_91080_ == null && minecraft.f_91066_.f_92090_.m_90857_();
                own.sight.tick(at[0], at[1], hold);
                HUD.holds = hold && !own.sight.spent();
                if (own.sight.spent() && !own.told) {
                    own.told = true;
                    PieceNetwork.toServer(new C2SAim(C2SAim.SPENT, 0.0F, 0.0F));
                }
            }
        }
        shown = own != null ? Math.min(1.0, shown + 0.2) : Math.max(0.0, shown - 0.2);
        zoom += ((near ? 1.0 : 0.0) - zoom) * 0.22;
        pressed = minecraft.f_91066_.f_92096_.m_90857_();
    }

    /** A click is a word to the learner for as long as it lasts, and nothing else. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void aimClick(InputEvent.InteractionKeyMappingTriggered event) {
        Seen own = own();
        if (own == null || Minecraft.m_91087_().f_91080_ != null) {
            return;
        }
        event.setCanceled(true);
        event.setSwingHand(false);
        if (!event.isAttack() || pressed) {
            return;
        }
        pressed = true;
        Lesson.Phase phase = phase(own);
        if (phase == Lesson.Phase.STANCE && HUD.under != null) {
            PieceNetwork.toServer(new C2SAim(C2SAim.TOUCH, HUD.under.ordinal(), 0.0F));
        } else if (phase == Lesson.Phase.AIM && own.sight != null) {
            PieceNetwork.toServer(new C2SAim(C2SAim.FIRE, (float) own.sight.x(), (float) own.sight.y()));
        }
    }

    /** Sneak is their breath for as long as they aim: the player's own eyes stay where they are, and the sight with them. */
    @SubscribeEvent
    public static void aimUpright(MovementInputUpdateEvent event) {
        if (event.getEntity() != Minecraft.m_91087_().f_91074_) {
            return;
        }
        Seen own = own();
        if (own != null && phase(own) != Lesson.Phase.DONE) {
            event.getInput().f_108573_ = false;
        }
    }

    @SubscribeEvent
    public static void aimZoom(ViewportEvent.ComputeFov event) {
        double by = zoomWas + (zoom - zoomWas) * event.getPartialTick();
        if (by > 0.002 && event.usedConfiguredFov()) {
            event.setFOV(event.getFOV() * (1.0 - ZOOM * by));
        }
    }

    @SubscribeEvent
    public static void aimOut(ClientPlayerNetworkEvent.LoggingOut event) {
        LESSONS.clear();
        shown = 0.0;
        zoom = 0.0;
    }

    // ------------------------------------------------------------------------------------------------------------------------ in the world

    /** The straw's faces in the world, lit as any body there. */
    private static final class Ink implements CosyLimb.Sink {
        VertexConsumer buffer;
        Matrix4f matrix;
        Matrix3f normal;
        double x;
        double y;
        double z;
        double sin;
        double cos;
        double size;
        int light;
        int alpha = 255;

        @Override
        public void quad(double[] at, double[] uv, double nx, double ny, double nz) {
            float mx = (float) (-nx * this.cos - ny * this.sin);
            float mz = (float) (-nx * this.sin + ny * this.cos);
            for (int i = 0; i < 4; i++) {
                double r = at[i * 3] * this.size;
                double u = at[i * 3 + 1] * this.size;
                this.buffer.m_252986_(this.matrix, (float) (this.x - r * this.cos - u * this.sin), (float) (this.y + at[i * 3 + 2] * this.size),
                    (float) (this.z - r * this.sin + u * this.cos)).m_85950_(1.0F, 1.0F, 1.0F, this.alpha / 255.0F).m_7421_((float) uv[i * 2], (float) uv[i * 2 + 1])
                    .m_86008_(OverlayTexture.f_118083_).m_85969_(this.light).m_252939_(this.normal, mx, (float) nz, mz).m_5752_();
            }
        }
    }

    @SubscribeEvent
    public static void aimStage(RenderLevelStageEvent event) {
        if (LESSONS.isEmpty() || event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        float partial = event.getPartialTick();
        Vec3 cam = event.getCamera().m_90583_();
        PoseStack.Pose pose = event.getPoseStack().m_85850_();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        Seen own = own();
        try {
            for (Seen seen : LESSONS.values()) {
                S2CAim m = seen.m;
                INK.x = m.x() - cam.f_82479_;
                INK.y = m.y() - cam.f_82480_;
                INK.z = m.z() - cam.f_82481_;
                double size = seen.grownWas + (seen.grown - seen.grownWas) * partial;
                if (size < 0.01 || INK.x * INK.x + INK.y * INK.y + INK.z * INK.z > SEEN * SEEN) {
                    continue;
                }
                INK.size = size * size * (3.0 - 2.0 * size);
                INK.sin = Math.sin(Math.toRadians(m.yaw()));
                INK.cos = Math.cos(Math.toRadians(m.yaw()));
                INK.matrix = pose.m_252922_();
                INK.normal = pose.m_252943_();
                INK.light = LevelRenderer.m_109541_(level, BlockPos.m_274561_(m.x(), m.y() + Butt.HIGH, m.z()));
                INK.alpha = 255;
                RenderType solid = RenderType.m_110458_(TEXTURE);
                INK.buffer = buffers.m_6299_(solid);
                Butt.draw(INK);
                float[] marks = m.marks();
                for (int i = 0; i + 1 < marks.length; i += 2) {
                    if (Math.hypot(marks[i], marks[i + 1]) < Lesson.FACE) {
                        Butt.hole(INK, marks[i], marks[i + 1], i / 2);
                    }
                }
                buffers.m_109912_(solid);
                if (seen == own && seen.sight != null && phase(seen) == Lesson.Phase.AIM) {
                    RenderType clear = RenderType.m_110473_(TEXTURE);
                    INK.buffer = buffers.m_6299_(clear);
                    INK.light = FULL_BRIGHT;
                    INK.alpha = (int) (Math.min(1.0, (clock - seen.since + partial) / 8.0) * 235.0);
                    Butt.sight(INK, seen.sight.x(partial), seen.sight.y(partial), 0.075 + 0.11 * Math.min(1.4, seen.sight.steady()));
                    buffers.m_109912_(clear);
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "AimFx.aimStage");
            LESSONS.clear(); // a lesson never stops the frame
        }
        INK.buffer = null;
    }

    // ----------------------------------------------------------------------------------------------------------------------- on the screen

    private static void draw(GuiGraphics graphics, int width, int height, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        HUD.shown = shownWas + (shown - shownWas) * partial;
        if (HUD.shown <= 0.0 || minecraft.f_91074_ == null) {
            return;
        }
        Seen own = own();
        if (own != null) {
            S2CAim m = own.m;
            Entity body = minecraft.f_91074_.m_9236_().m_6815_(m.npc());
            HUD.name = body == null ? HUD.name : body.m_5446_().getString();
            HUD.phase = phase(own);
            HUD.faults = m.faults();
            HUD.scores = new int[m.marks().length / 2];
            for (int i = 0; i < HUD.scores.length; i++) {
                HUD.scores[i] = Lesson.score(m.marks()[i * 2], m.marks()[i * 2 + 1]);
            }
            if (own.sight != null) {
                HUD.lungs = own.sight.lungs();
                HUD.left = own.sight.left();
                HUD.spent = own.sight.spent();
            }
            HUD.points = m.points();
            HUD.skill = m.skill();
            HUD.after = m.after();
            HUD.time = (clock - own.since + partial) / 20.0;
            HUD.hold = AbilityHud.name(minecraft.f_91066_.f_92090_);
            HUD.fire = AbilityHud.name(minecraft.f_91066_.f_92096_);
        }
        HUD.bars = ChatLift.rows(minecraft);
        AimHudView.draw(new GuiCanvas(graphics, minecraft.f_91062_, null), width, height, HUD);
    }

    /** Its place over the game's own bars. */
    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void aimOverlay(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll(OVERLAY, (gui, graphics, partialTick, width, height) -> draw(graphics, width, height, partialTick));
        }
    }
}
