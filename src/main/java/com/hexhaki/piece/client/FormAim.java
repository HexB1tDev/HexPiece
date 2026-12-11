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
package com.hexhaki.piece.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * 5.8.5 (the owner: "ALL FRUITS transformed force the player into third person, and the camera adapts to it, it also aids the player
 * when aiming certain moves that require precision like beams, blasts, etc."): in a form the view is third person (client/FormView), its
 * camera far behind and over the creature (client/dragon/DragonCamera) while every move still leaves along one's own look, so the middle
 * of the screen is not where a beam or a blast goes (and the game draws no crosshair in third person at all). This shows where it goes:
 * a reticle on the screen where the look really falls, the first block or body on it within {@link #RANGE} blocks (the moves' own aim:
 * the look from the eye), found each frame and put on the screen through the frame's own view and projection; tinted red over a foe's
 * body. Only for one's own form, from behind (not the front view, which looks back at the body).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class FormAim {
    /** How far along the look the aim is found (blocks): as far as the longest beam reaches. */
    static final double RANGE = 100.0;
    /** How far from the middle its ticks start and end (GUI pixels). */
    static final int NEAR = 3;
    static final int FAR = 8;

    /** Where the aim fell this frame on the screen (-1 to 1 each way), whether it is on it, whether on a body. */
    private static float screenX;
    private static float screenY;
    private static boolean shown;
    private static boolean onBody;

    private FormAim() {
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        shown = false;
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        if (player == null || minecraft.f_91073_ == null || minecraft.f_91066_.m_92176_() != CameraType.THIRD_PERSON_BACK
            || !FormView.transformed()) {
            return;
        }
        try {
            float partial = event.getPartialTick();
            Vec3 eye = player.m_20299_(partial);
            Vec3 look = player.m_20252_(partial);
            Vec3 end = eye.m_82549_(look.m_82490_(RANGE));
            BlockHitResult block = minecraft.f_91073_.m_45547_(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
                player));
            Vec3 at = block.m_6662_() == HitResult.Type.BLOCK ? block.m_82450_() : end;
            double nearest = at.m_82554_(eye);
            boolean body = false;
            AABB around = new AABB(eye.f_82479_, eye.f_82480_, eye.f_82481_, at.f_82479_, at.f_82480_, at.f_82481_).m_82400_(1.0);
            for (LivingEntity e : minecraft.f_91073_.m_6443_(LivingEntity.class, around, e -> e != player && e.m_6084_() && !e.m_5833_()
                && !e.m_20145_())) {
                java.util.Optional<Vec3> hit = e.m_20191_().m_82400_(0.3).m_82371_(eye, at);
                if (hit.isPresent() && hit.get().m_82554_(eye) < nearest) {
                    nearest = hit.get().m_82554_(eye);
                    at = hit.get();
                    body = true;
                }
            }
            // on the screen through the frame's own projection (RenderSystem's, as the level is drawn with it) and the camera's turn
            // (the event's pose); not if it is behind the camera
            Vec3 camera = event.getCamera().m_90583_();
            float rx = (float) (at.f_82479_ - camera.f_82479_);
            float ry = (float) (at.f_82480_ - camera.f_82480_);
            float rz = (float) (at.f_82481_ - camera.f_82481_);
            Vector3f ahead = event.getCamera().m_253058_();
            if (rx * ahead.x + ry * ahead.y + rz * ahead.z <= 0.05F) {
                return;
            }
            Matrix4f frame = new Matrix4f(RenderSystem.getProjectionMatrix()).mul(event.getPoseStack().m_85850_().m_252922_());
            Vector3f point = frame.transformProject(new Vector3f(rx, ry, rz));
            screenX = point.x;
            screenY = point.y;
            shown = Math.abs(screenX) <= 1.0F && Math.abs(screenY) <= 1.0F;
            onBody = body;
        } catch (RuntimeException failure) {
            shown = false;
        }
    }

    /**
     * The reticle: four short ticks pointing in at a dot, each with a thin dark edge so it reads on snow and on night alike; red and
     * drawn in closer over a foe's body.
     */
    static void draw(GuiGraphics graphics, int width, int height) {
        if (!shown) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ == null || minecraft.f_91066_.m_92176_() != CameraType.THIRD_PERSON_BACK || !FormView.transformed()) {
            return;
        }
        int cx = Math.round((screenX + 1.0F) * 0.5F * width);
        int cy = Math.round((1.0F - screenY) * 0.5F * height);
        int[][] marks = marks(cx, cy, onBody);
        for (int[] m : marks) {
            graphics.m_280509_(m[0] - 1, m[1] - 1, m[2] + 1, m[3] + 1, EDGE);
        }
        int colour = onBody ? FOE : CLEAR;
        for (int[] m : marks) {
            graphics.m_280509_(m[0], m[1], m[2], m[3], colour);
        }
    }

    /** The reticle's colours: clear ground, a foe's body, the dark edge round each mark. */
    static final int CLEAR = 0xFFF4F0E6;
    static final int FOE = 0xFFFF5A4A;
    static final int EDGE = 0x90101010;

    /**
     * The reticle's marks round ({@code cx, cy}) (GUI pixels, each {x0, y0, x1, y1}): the ticks over, under, left and right of the
     * middle ({@link #NEAR} to {@link #FAR} from it, closer in over a body), and the dot.
     */
    static int[][] marks(int cx, int cy, boolean body) {
        int near = body ? NEAR - 1 : NEAR;
        int far = body ? FAR - 2 : FAR;
        return new int[][] {
            {cx, cy - far, cx + 1, cy - near + 1},
            {cx, cy + near, cx + 1, cy + far + 1},
            {cx - far, cy, cx - near + 1, cy + 1},
            {cx + near, cy, cx + far + 1, cy + 1},
            {cx, cy, cx + 1, cy + 1}};
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerFormAimOverlay(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("hexpiece_form_aim", (gui, graphics, partialTick, width, height) -> draw(graphics, width, height));
        }
    }
}
