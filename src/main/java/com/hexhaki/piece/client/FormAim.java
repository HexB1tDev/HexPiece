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

import com.hexhaki.piece.fleet.Hulls;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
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
            || !wanted(player)) {
            return;
        }
        try {
            float partial = event.getPartialTick();
            Vec3 eye = player.m_20299_(partial);
            Vec3 look = player.m_20252_(partial);
            double least = 0.0;
            if (com.hexhaki.piece.client.dragon.DragonClient.selfDragon()) {
                // the dragon aims along its camera's own line (dragon/DragonSight): the reticle stands still in the middle of the view
                com.hexhaki.piece.dragon.DragonSight.Line sight = com.hexhaki.piece.dragon.DragonSight.line(player, eye, look);
                eye = sight.from();
                least = sight.head();
            }
            Vec3 end = eye.m_82549_(look.m_82490_(least + RANGE));
            BlockHitResult block = Hulls.clip(minecraft.f_91073_, eye, end, player);
            Vec3 at = block.m_6662_() == HitResult.Type.BLOCK ? block.m_82450_() : end;
            Found on = body(minecraft.f_91073_, player, eye, at, least);
            boolean body = on != null;
            if (body) {
                at = on.at();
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
            com.hexhaki.piece.Guard.failed(failure, "FormAim.render");
            shown = false;
        }
    }

    /** Whether the reticle is one's own to see: a form out, or the Soru fruit's homies (a gun in the hand has a sight of its own). */
    private static boolean wanted(LocalPlayer player) {
        return FormView.transformed() || com.hexhaki.piece.client.sword.SwordCamera.soul()
            && com.hexhaki.piece.client.gun.GunClient.gun(player.m_19879_()) == null;
    }

    /** A body on a line, and where the line meets it. */
    public record Found(LivingEntity body, Vec3 at) {
    }

    /** The first body on the line {@code from} to {@code to}, no nearer along it than {@code least}, or null. */
    public static Found body(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, Vec3 from, Vec3 to, double least) {
        double nearest = to.m_82554_(from);
        Found found = null;
        AABB around = new AABB(from.f_82479_, from.f_82480_, from.f_82481_, to.f_82479_, to.f_82480_, to.f_82481_).m_82400_(1.0);
        for (LivingEntity e : level.m_6443_(LivingEntity.class, around, e -> e != player && e.m_6084_() && !e.m_5833_() && !e.m_20145_())) {
            java.util.Optional<Vec3> hit = e.m_20191_().m_82400_(0.3).m_82371_(from, to);
            if (hit.isPresent()) {
                double far = hit.get().m_82554_(from);
                if (far < nearest && far >= least) {
                    nearest = far;
                    found = new Found(e, hit.get());
                }
            }
        }
        return found;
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
        if (minecraft.f_91074_ == null || minecraft.f_91066_.m_92176_() != CameraType.THIRD_PERSON_BACK || !wanted(minecraft.f_91074_)) {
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
