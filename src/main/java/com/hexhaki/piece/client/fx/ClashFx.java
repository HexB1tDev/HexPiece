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

import com.hexhaki.HexHaki;
import com.hexhaki.piece.clash.Attack;
import com.hexhaki.piece.clash.ClashMesh;
import com.hexhaki.piece.clash.ClashOutcome;
import com.hexhaki.piece.dragon.FireMesh;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import com.hexhaki.piece.clash.ClashRules;
import com.hexhaki.piece.clash.ImpactFrame;
import com.hexhaki.piece.clash.ImpactSprite;
import com.hexhaki.piece.client.haki.HakiBolts;
import com.hexhaki.piece.network.S2CClash;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * 2.3.6: a clash seen ({@code server/Clashes}, {@code server/ClashFlights} send {@link S2CClash}). 6.2.6 (THE WILL OF BATTLE): where the
 * attacks met, the clash in 3D ({@link ClashMesh}, drawn after the particles for its life): the flash, the pressure rings standing on the
 * line they met on (pushed toward the loser of a dominant or overwhelming one), sparks, dust and stones under a hard one, Armament's
 * denser impact and distortion, each power's own burst on its side; two Ryou users' colours tearing out in a sphere of lightning
 * ({@link HakiBolts#clash}). A hit's burst that is no clash keeps its particles ({@link #burst}). 6.8.2: an ordinary clash (fists,
 * blades, powers, a player's or an NPC's) is that air burst alone; only a Conqueror's clash ({@link S2CClash#conqueror}) puts the blue
 * impact frame ({@link ImpactSprite}) on the screens of the two who clashed (the Gura ultimate keeps its classic {@link ImpactFrame}),
 * drawn under the HUD, its veil and size times the player's own camera setting ({@link ClashCamera}; at 0 it is not drawn).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ClashFx {
    static final ResourceLocation VIEW = HexHaki.id("piece_clash_view");
    private static final Random RANDOM = new Random();
    /** The last clashes played (a viewer near both fighters is sent each twice). */
    private static final Deque<Integer> SEEN = new ArrayDeque<>();
    private static Shown shown;
    private static TextureTarget copy;
    private static boolean registered;
    /** The field of view of the last frame drawn (degrees). */
    private static double fov = 70.0;

    /** The clash on screen: where, how hard, both Ryou colours, its seed, and when it began (client level ticks). */
    record Shown(double x, double y, double z, float power, int colorA, int colorB, long seed, long start, boolean classic) {
    }

    /** 3.5.8: HexPiece's own impact frame (clash/ImpactSprite, tools/impact_texture.py). */
    static final ResourceLocation SPRITE = HexHaki.id("textures/piece/impact/impact_frame.png");

    private ClashFx() {
    }

    public static void accept(S2CClash message) {
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null || SEEN.contains(message.id())) {
            return;
        }
        SEEN.addLast(message.id());
        while (SEEN.size() > 16) {
            SEEN.removeFirst();
        }
        Vec3 at = new Vec3(message.x(), message.y(), message.z());
        Vec3 line = new Vec3(message.dx(), 0.0, message.dz());
        long seed = message.id() * 0x9E3779B97F4A7C15L ^ level.m_46467_();
        try {
            if (message.clash()) {
                // 6.2.6: the clash in 3D at the point they met (clash/ClashMesh): flash, pressure rings, sparks, debris, each power's own
                mesh(level, message, seed);
            } else {
                burst(at, line, message.power(), message.steel());
            }
            if (message.ryouA() != 0 && message.ryouB() != 0) {
                HakiBolts.clash(level, at.f_82479_, at.f_82480_, at.f_82481_, floor(level, message), message.power() * (1.0F + 0.25F * message.might()),
                    message.ryouA() & 0xFFFFFF,
                    message.ryouB() & 0xFFFFFF, seed);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ClashFx.accept");
            // effects never stop the game
        }
        // the screen's impact frame only for a Conqueror's clash (6.8.2), and only on the two who clashed (the Gura ultimate's own kept)
        int self = minecraft.f_91074_ == null ? -1 : minecraft.f_91074_.m_19879_();
        if (!message.framed(self)) {
            return;
        }
        if (ClashCamera.intensity() <= 0.0 && !message.classic()) {
            return; // 6.2.6: the player's own camera setting turns the clash's impact frame off
        }
        Camera camera = minecraft.f_91063_ == null ? null : minecraft.f_91063_.m_109153_();
        if (!message.classic() || camera == null || camera.m_90583_().m_82554_(at) <= ClashRules.frameReach(message.power())) {
            shown = new Shown(at.f_82479_, at.f_82480_, at.f_82481_, message.power(), message.ryouA(), message.ryouB(), seed, level.m_46467_(),
                message.classic());
        }
    }

    /** How far under the point the fighters stand (blocks; the lower of the two, about a chest down if neither is known). */
    static double floor(ClientLevel level, S2CClash message) {
        double below = 1.1;
        var a = level.m_6815_(message.a());
        var b = level.m_6815_(message.b());
        if (a != null) {
            below = message.y() - a.m_20186_();
        }
        if (b != null) {
            below = Math.max(below, message.y() - b.m_20186_());
        }
        return Math.max(0.2, Math.min(3.0, below));
    }

    static double r(double spread) {
        return (RANDOM.nextDouble() - 0.5) * 2.0 * spread;
    }

    /** Where the blows met: the flash, the ring, the sparks or the burst of light, the dust thrown off the ground under a hard one. */
    static void burst(Vec3 at, Vec3 line, float power, boolean steel) {
        Vec3 across = new Vec3(-line.f_82481_, 0.0, line.f_82479_);
        PieceFx.at(PieceFx.SPARK, true, 5, at).colors(0xFFFFFFFF, 0x00FFFFFF).size(1.1 + 0.45 * power, 0.1).bloom(0).spawn();
        PieceFx.at(PieceFx.RING, true, 6, at).colors(0xC0FFFFFF, 0x00FFFFFF).size(0.3, 2.2 + 0.9 * power).bloom(0).spawn();
        PieceFx.at(PieceFx.RING, true, 9, at).colors(0x70FFFFFF, 0x00FFFFFF).size(0.2, 3.4 + 1.4 * power).bloom(0).spawn();
        int tint = steel ? 0xFFFFC870 : 0xFFF4F4FF;
        int fade = steel ? 0x00FF7020 : 0x00B0C0FF;
        int n = PieceFx.count(14 + 8 * power);
        for (int i = 0; i < n; i++) {
            // fanned out square to the line the blows met on, and up: a spray off the point of contact
            Vec3 out = across.m_82490_(r(1.0)).m_82520_(0.0, r(0.8) + 0.15, 0.0).m_82549_(line.m_82490_(r(0.35)));
            double length = Math.max(1.0E-3, out.m_82553_());
            Vec3 velocity = out.m_82490_((0.35 + RANDOM.nextDouble() * 0.45) * (0.8 + 0.25 * power) / length);
            PieceFx.at(PieceFx.SPARK, true, 6 + RANDOM.nextInt(6), at.m_82520_(r(0.15), r(0.15), r(0.15))).velocity(velocity)
                .colors(tint, fade).size(steel ? 0.16 : 0.22, 0.03).drag(0.84).fall(steel ? 0.03 : 0.0).spawn();
        }
        if (ClashRules.quakes(power)) {
            Vec3 ground = at.m_82520_(0.0, -1.1, 0.0);
            int dust = PieceFx.count(10 + 6 * power);
            for (int i = 0; i < dust; i++) {
                double angle = Math.PI * 2.0 * i / dust + r(0.2);
                Vec3 out = new Vec3(Math.cos(angle), 0.0, Math.sin(angle));
                PieceFx.at(PieceFx.PUFF, false, 16 + RANDOM.nextInt(8), ground.m_82549_(out.m_82490_(0.6)))
                    .velocity(out.m_82490_(0.25 + 0.1 * power).m_82520_(0.0, 0.04, 0.0)).colors(0xC8D2C6B4, 0x00B4A894).size(0.5, 1.6)
                    .drag(0.86).spawn();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------- the clash in 3D

    /**
     * A clash drawn in the world: its geometry's description, when it began (client level ticks), and the ground it heaves up under it
     * ({@code floor}, {@code lie}: where, its heights and colours; null: none), {@code heaved} blocks round.
     */
    record Mesh(ClashMesh.Clash clash, double x, double y, double z, long start, double heaved, Vec3 floor, com.hexhaki.piece.client.gura.GuraFx.Lie lie) {
        double life() {
            return this.lie == null ? ClashMesh.life(this.clash) : Math.max(ClashMesh.life(this.clash), com.hexhaki.piece.gura.QuakeArt.BLOW_LIFE);
        }
    }

    private static final java.util.List<Mesh> MESHES = new java.util.ArrayList<>();
    /** Clashes further than this (blocks) are not drawn; at most this many at once. */
    static final double FAR = 96.0;
    static final int MOST = 24;

    /** Whether slabs already stand round {@code at}: a duel of quick blows heaves the ground once, not slab upon slab. */
    static boolean standing(Vec3 at, long now) {
        for (Mesh m : MESHES) {
            if (m.lie() != null && now - m.start() < STANDING && m.floor().m_82557_(at) < 16.0) {
                return true;
            }
        }
        return false;
    }

    /** How long (ticks) a clash's slabs keep another from heaving the same ground. */
    static final long STANDING = 34;

    /** The ground heaved up by something bigger than one clash (a bubble of wills bursting): where, how far round, how hard. */
    record Heaved(Vec3 at, double radius, double strength, int seed, com.hexhaki.piece.client.gura.GuraFx.Lie lie, long start) {
    }

    private static final java.util.List<Heaved> HEAVED = new java.util.ArrayList<>();

    /** Heaves up the ground at {@code at} (on it), {@code radius} blocks round. */
    public static void heave(Vec3 at, double radius, double strength, int seed) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level != null && HEAVED.size() < 8) {
            HEAVED.add(new Heaved(at, radius, strength, seed, com.hexhaki.piece.client.gura.GuraFx.lie(at, com.hexhaki.piece.gura.QuakeArt::blowSlab,
                com.hexhaki.piece.gura.QuakeArt.BLOW_SLABS, radius, seed), level.m_46467_()));
        }
    }

    /** 6.2.6: a clash to draw in 3D where it happened (clash/ClashMesh). */
    static void mesh(ClientLevel level, S2CClash m, long seed) {
        if (MESHES.size() >= MOST) {
            MESHES.remove(0);
        }
        ClashOutcome.Kind kind = ClashOutcome.Kind.values()[Math.max(0, Math.min(2, m.outcome()))];
        int number = (int) (seed ^ seed >>> 32);
        double high = floor(level, m);
        double heaved = com.hexhaki.piece.clash.ClashMight.heaved(m.might());
        Vec3 floor = null;
        com.hexhaki.piece.client.gura.GuraFx.Lie lie = null;
        int[] ground = null;
        if (com.hexhaki.piece.clash.ClashMight.shakes(m.might()) || ClashRules.quakes(m.power())) {
            // the ground as it lies there: its stones fly in its own colours, its slabs stand where it does
            floor = com.hexhaki.piece.client.gura.GuraFx.ground(new Vec3(m.x(), m.y(), m.z()), 0.2, 2.6 + 2.0 * m.might());
            if (floor != null) {
                com.hexhaki.piece.client.gura.GuraFx.Lie found = com.hexhaki.piece.client.gura.GuraFx.lie(floor, com.hexhaki.piece.gura.QuakeArt::blowSlab,
                    com.hexhaki.piece.gura.QuakeArt.BLOW_SLABS, Math.max(2.0, heaved), number);
                ground = found.colours();
                lie = heaved > 0.0 && !standing(floor, level.m_46467_()) ? found : null;
                high = m.y() - floor.f_82480_;
            }
        }
        ClashMesh.Clash clash = new ClashMesh.Clash(0.0, 0.0, 0.0, m.dx(), m.dy(), m.dz(), m.power(), kind, m.winner(), m.armedA(),
            m.armedB(), m.steel(), m.ryouA(), m.ryouB(), Attack.Look.byCode(m.lookA()), Attack.Look.byCode(m.lookB()), high, number, m.might(), ground);
        MESHES.add(new Mesh(clash, m.x(), m.y(), m.z(), level.m_46467_(), heaved, floor, lie));
    }

    /** Writes FireMesh's quads straight into the game's buffer, through the view. */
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
    public static void clashStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES
            || MESHES.isEmpty() && HEAVED.isEmpty() && !com.hexhaki.piece.client.haki.ConquerorClashFx.any()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            MESHES.clear();
            HEAVED.clear();
            return;
        }
        long now = level.m_46467_();
        MESHES.removeIf(m -> now - m.start() > m.life() + 1);
        HEAVED.removeIf(h -> now - h.start() > com.hexhaki.piece.gura.QuakeArt.BLOW_LIFE);
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.buffer = buffers.m_6299_(type);
        SINK.matrix = pose.m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        try {
            com.hexhaki.piece.client.haki.ConquerorClashFx.stones(SINK, cam, now, partial);
            for (Heaved h : HEAVED) {
                if (cam.m_82557_(h.at()) <= FAR * FAR) {
                    com.hexhaki.piece.gura.QuakeArt.blow(SINK, h.at().f_82479_ - cam.f_82479_, h.at().f_82480_ - cam.f_82480_, h.at().f_82481_ - cam.f_82481_,
                        h.radius(), h.strength(), now - h.start() + partial, h.seed(), h.lie().heights(), h.lie().colours());
                }
            }
            for (Mesh m : MESHES) {
                if (cam.m_82557_(new Vec3(m.x(), m.y(), m.z())) > FAR * FAR) {
                    continue;
                }
                double age = now - m.start() + partial;
                if (m.lie() != null) {
                    com.hexhaki.piece.gura.QuakeArt.blow(SINK, m.floor().f_82479_ - cam.f_82479_, m.floor().f_82480_ - cam.f_82480_,
                        m.floor().f_82481_ - cam.f_82481_, m.heaved(), Math.min(1.0, m.clash().might()), age, m.clash().seed(), m.lie().heights(),
                        m.lie().colours());
                }
                ClashMesh.draw(SINK, m.clash().at(m.x() - cam.f_82479_, m.y() - cam.f_82480_, m.z() - cam.f_82481_), age);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ClashFx.clashStage");
            MESHES.clear(); // a look never stops the game
            HEAVED.clear();
        }
        buffers.m_109912_(type);
        SINK.buffer = null;
    }

    // ------------------------------------------------------------------------------------------------------------- the impact frame

    /** The view's colour, copied, as a texture the GUI can draw. */
    static final class View extends AbstractTexture {
        @Override
        public void m_6704_(ResourceManager manager) {
            // nothing to load: the texture is the copy's colour attachment
        }

        @Override
        public int m_117963_() {
            return copy == null ? 0 : copy.m_83975_();
        }
    }

    static void screen(GuiGraphics graphics, int width, int height, float partial) {
        Shown clash = shown;
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (clash == null || level == null || minecraft.f_91063_ == null) {
            return;
        }
        double age = level.m_46467_() - clash.start() + partial;
        if (age >= (clash.classic() ? ImpactFrame.length(clash.power()) : ImpactSprite.length()) || age < -1.0) {
            shown = null;
            return;
        }
        Camera camera = minecraft.f_91063_.m_109153_();
        Vec3 eye = camera.m_90583_();
        Vector3f look = camera.m_253058_();
        Vector3f up = camera.m_253028_();
        Vector3f left = camera.m_252775_();
        double[] point = ImpactFrame.onScreen(new double[] {clash.x(), clash.y(), clash.z()}, new double[] {eye.f_82479_, eye.f_82480_, eye.f_82481_},
            new double[] {look.x, look.y, look.z}, new double[] {up.x, up.y, up.z}, new double[] {left.x, left.y, left.z}, fov, width, height);
        if (!clash.classic()) {
            sprite(graphics, width, height, clash, age, point);
            return;
        }
        List<ImpactFrame.Batch> batches = ImpactFrame.at(age, width, height, point[0], point[1], clash.power(), clash.colorA(), clash.colorB(),
            clash.seed());
        if (batches.isEmpty()) {
            return;
        }
        Matrix4f matrix = graphics.m_280168_().m_85850_().m_252922_();
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        try {
            for (ImpactFrame.Batch batch : batches) {
                if (batch.mode() == ImpactFrame.CONTRAST) {
                    contrast(graphics, width, height);
                    continue;
                }
                if (batch.mode() == ImpactFrame.INVERT) {
                    // white, one minus what is there: the view turned over where it stands
                    RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR, GlStateManager.DestFactor.ZERO,
                        GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
                } else {
                    RenderSystem.defaultBlendFunc();
                }
                RenderSystem.setShader(GameRenderer::m_172811_);
                BufferBuilder buffer = Tesselator.m_85913_().m_85915_();
                buffer.m_166779_(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.f_85815_);
                float[] xy = batch.xy();
                int[] argb = batch.argb();
                for (int i = 0; i < argb.length; i++) {
                    int c = argb[i];
                    buffer.m_252986_(matrix, xy[i * 2], xy[i * 2 + 1], 0.0F).m_6122_((c >> 16) & 255, (c >> 8) & 255, c & 255, (c >>> 24) & 255)
                        .m_5752_();
                }
                BufferUploader.m_231202_(buffer.m_231175_());
            }
        } finally {
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            RenderSystem.enableDepthTest();
        }
    }

    /**
     * 3.5.8: HexPiece's own impact frame: a dark veil falling over the view with the flash and lifting again, the burst drawn over it at
     * the art's own pixels (alpha blended: its black is clear), centred where the blow landed, bigger for a harder one.
     */
    static void sprite(GuiGraphics graphics, int width, int height, Shown clash, double age, double[] point) {
        int f = ImpactSprite.frame(age);
        if (f < 0) {
            return;
        }
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            double intensity = Math.min(1.0, ClashCamera.intensity());
            double veil = ImpactSprite.veil(age, clash.power()) * intensity;
            if (veil > 0.01) {
                graphics.m_280509_(0, 0, width, height, (int) Math.round(veil * 255) << 24 | 0x02030A);
            }
            int side = (int) Math.round(ImpactSprite.side(clash.power(), width, height) * (0.6 + 0.4 * intensity));
            double px = Math.max(0.0, Math.min(width, point[0]));
            double py = Math.max(0.0, Math.min(height, point[1]));
            graphics.m_280411_(SPRITE, (int) Math.round(px - side / 2.0), (int) Math.round(py - side / 2.0), side, side, ImpactSprite.u(f),
                ImpactSprite.v(f), ImpactSprite.CELL, ImpactSprite.CELL, ImpactSprite.SHEET, ImpactSprite.SHEET);
        } finally {
            RenderSystem.disableBlend();
            RenderSystem.enableDepthTest();
        }
    }

    /** The view's contrast pushed: a copy of it drawn over it multiplied both ways (each colour c becomes 2c times c, clamped). */
    static void contrast(GuiGraphics graphics, int width, int height) {
        Minecraft minecraft = Minecraft.m_91087_();
        RenderTarget main = minecraft.m_91385_();
        int w = main.f_83915_;
        int h = main.f_83916_;
        if (w <= 0 || h <= 0) {
            return;
        }
        if (copy == null) {
            copy = new TextureTarget(w, h, false, Minecraft.f_91002_);
        } else if (copy.f_83915_ != w || copy.f_83916_ != h) {
            copy.m_83941_(w, h, Minecraft.f_91002_);
        }
        if (!registered) {
            minecraft.m_91097_().m_118495_(VIEW, new View());
            registered = true;
        }
        // the frame so far into the copy (GL_READ_FRAMEBUFFER, GL_DRAW_FRAMEBUFFER, GL_COLOR_BUFFER_BIT, GL_NEAREST), then back
        GlStateManager._glBindFramebuffer(0x8CA8, main.f_83920_);
        GlStateManager._glBindFramebuffer(0x8CA9, copy.f_83920_);
        GlStateManager._glBlitFrameBuffer(0, 0, w, h, 0, 0, w, h, 0x4000, 0x2600);
        main.m_83947_(false);
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.SRC_COLOR, GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO);
        // the framebuffer's rows run bottom up: v from its height down to 0
        graphics.m_280411_(VIEW, 0, 0, width, height, 0, h, w, -h, w, h);
    }

    /** The world's field of view (the hand's is asked for too, at a fixed 70: left out). */
    @SubscribeEvent
    public static void clashFov(ViewportEvent.ComputeFov event) {
        if (!event.usedConfiguredFov()) {
            return;
        }
        double value = event.getFOV();
        if (value > 1.0 && value < 179.0) {
            fov = value;
        }
    }

    @SubscribeEvent
    public static void clashLoggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        shown = null;
        MESHES.clear();
        HEAVED.clear();
        SEEN.clear();
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        /** Under the HUD: the view itself flashes, the hotbar and the bars stay readable. */
        @SubscribeEvent
        public static void registerClashOverlay(RegisterGuiOverlaysEvent event) {
            event.registerBelowAll("hexpiece_clash", (gui, graphics, partialTick, width, height) -> screen(graphics, width, height, partialTick));
        }
    }
}
