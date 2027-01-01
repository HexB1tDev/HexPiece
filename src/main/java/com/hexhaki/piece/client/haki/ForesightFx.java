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

import com.hexhaki.piece.Guard;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.haki.ForesightArt;
import com.hexhaki.piece.network.S2CPerceive;
import com.hexhaki.piece.ui.ForesightView;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Visual Haki's foresight drawn into the level (haki/ForesightArt): the ring closing in on whoever is about to strike, and the line a shot
 * in the air will fly along; and, round the crosshair, the blows coming from outside the view (ui/ForesightView). All that stands in the level is
 * drawn behind what is in front of it: nothing of it is ever seen through a wall.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ForesightFx {
    /** How far out of a body's middle its ring stands toward the eye (its own widths), so that the body does not cut it. */
    private static final double OUT = 0.75;
    private static boolean broken;

    private ForesightFx() {
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || broken || Foreseen.BODIES.isEmpty() && Foreseen.SHOTS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        LocalPlayer player = minecraft.f_91074_;
        if (level == null || player == null) {
            return;
        }
        Camera camera = event.getCamera();
        Vec3 cam = camera.m_90583_();
        Vector3f left = camera.m_252775_();
        Vector3f above = camera.m_253028_();
        double[] right = {-left.x, -left.y, -left.z};
        double[] up = {above.x, above.y, above.z};
        float partial = event.getPartialTick();
        double now = Foreseen.clock + partial;
        Matrix4f matrix = event.getPoseStack().m_85850_().m_252922_();
        BufferBuilder buffer = Tesselator.m_85913_().m_85915_();
        buffer.m_166779_(VertexFormat.Mode.QUADS, DefaultVertexFormat.f_85815_);
        FireMesh.Sink sink = (xyz, argb) -> {
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                buffer.m_252986_(matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_6122_(c >> 16 & 255, c >> 8 & 255, c & 255, c >>> 24 & 255).m_5752_();
            }
        };
        try {
            for (Map.Entry<Integer, Foreseen.Body> e : Foreseen.BODIES.entrySet()) {
                Entity by = level.m_6815_(e.getKey());
                if (by != null) {
                    body(sink, e.getValue(), by, cam, right, up, now, partial);
                }
            }
            for (Foreseen.Shot shot : Foreseen.SHOTS.values()) {
                shot(sink, shot, cam, right, up, now);
            }
        } catch (RuntimeException | LinkageError failure) {
            broken = true;
            Guard.failed(failure, "ForesightFx.render");
        }
        // what stands before it in the level hides it (the depth test on), and it hides nothing itself
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::m_172811_);
        try {
            BufferUploader.m_231202_(buffer.m_231175_());
        } finally {
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        }
    }

    private static void body(FireMesh.Sink sink, Foreseen.Body b, Entity by, Vec3 cam, double[] right, double[] up, double now, float partial) {
        double shown = b.shownWas + (b.shown - b.shownWas) * partial;
        double danger = b.dangerWas + (b.danger - b.dangerWas) * partial;
        double since = now - b.landed;
        if (shown <= 0.0 && since >= ForesightArt.FLASH) {
            return;
        }
        Vec3 feet = by.m_20318_(partial);
        double[] at = {feet.f_82479_ - cam.f_82479_, feet.f_82480_ + by.m_20206_() * 0.58 - cam.f_82480_, feet.f_82481_ - cam.f_82481_};
        double distance = Math.sqrt(at[0] * at[0] + at[1] * at[1] + at[2] * at[2]);
        double wide = by.m_20205_();
        double radius = ForesightArt.radius(wide, by.m_20206_());
        // between the body and the eye, never nearer the eye than a step
        double out = Math.max(0.0, Math.min(wide * OUT + 0.15, distance - 1.2));
        double k = distance < 1.0E-4 ? 1.0 : (distance - out) / distance;
        double[] ring = {at[0] * k, at[1] * k, at[2] * k};
        if (shown > 0.0) {
            ForesightArt.blow(sink, ring, right, up, radius * k, b.lands - now, danger, b.held, shown, now / 20.0);
        }
        ForesightArt.landed(sink, ring, right, up, radius * k, since, danger);
    }

    /** A shot in the air: its way from where it is now to where it will meet the player, and a ring closing in there. */
    private static void shot(FireMesh.Sink sink, Foreseen.Shot s, Vec3 cam, double[] right, double[] up, double now) {
        S2CPerceive.Flight f = s.flight;
        double flown = Math.max(0.0, now - s.since);
        double left = f.lands() - flown;
        if (left <= 0.0) {
            return;
        }
        int n = 16;
        double[][] points = new double[n + 1][];
        for (int i = 0; i <= n; i++) {
            double t = flown + left * i / n;
            points[i] = new double[] {f.x() + f.vx() * t - cam.f_82479_, f.y() + f.vy() * t - 0.5 * f.falls() * t * t - cam.f_82480_,
                f.z() + f.vz() * t - cam.f_82481_};
        }
        int rgb = ForesightArt.tint(left, 1.0);
        ForesightArt.line(sink, points, rgb, 0.85 * s.shown);
        double[] end = points[n];
        double distance = Math.sqrt(end[0] * end[0] + end[1] * end[1] + end[2] * end[2]);
        if (distance > 1.2) {
            ForesightArt.blow(sink, end, right, up, ForesightArt.met(distance), left, 1.0, false, 0.8 * s.shown, now / 20.0);
        }
    }

    /** The blows from outside the view, round the crosshair. */
    private static void arcs(GuiGraphics graphics, int width, int height, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        if (player == null || minecraft.f_91073_ == null || Foreseen.BODIES.isEmpty() && Foreseen.SHOTS.isEmpty()) {
            return;
        }
        float yaw = player.m_146908_();
        double now = Foreseen.clock + partial;
        GuiCanvas canvas = new GuiCanvas(graphics, minecraft.f_91062_, null);
        for (Map.Entry<Integer, Foreseen.Body> e : Foreseen.BODIES.entrySet()) {
            Foreseen.Body b = e.getValue();
            Entity by = b.shown > 0.0F ? minecraft.f_91073_.m_6815_(e.getKey()) : null;
            if (by != null) {
                arc(canvas, width, height, Foreseen.bearing(player, by.m_20318_(partial), yaw), b.lands - now, b.held,
                    (b.shownWas + (b.shown - b.shownWas) * partial) * (b.dangerWas + (b.danger - b.dangerWas) * partial));
            }
        }
        for (Foreseen.Shot s : Foreseen.SHOTS.values()) {
            S2CPerceive.Flight f = s.flight;
            arc(canvas, width, height, Foreseen.bearing(player, new Vec3(f.x(), f.y(), f.z()), yaw), f.lands() - (now - s.since), false, s.shown);
        }
    }

    private static void arc(GuiCanvas canvas, int width, int height, double bearing, double left, boolean held, double shown) {
        // it comes in as its thrower leaves the view
        double out = Math.max(0.0, Math.min(1.0, (Math.abs(bearing) - ForesightView.UNSEEN) / 8.0));
        if (out * shown > 0.02 && (held || left > -1.0)) {
            ForesightView.arc(canvas, width, height, bearing, left, held, out * shown);
        }
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void overlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("hexpiece_foresight", (gui, graphics, partialTick, width, height) -> arcs(graphics, width, height, partialTick));
        }
    }
}
