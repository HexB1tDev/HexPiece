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

import com.hexhaki.piece.client.sword.HolsterHand;
import com.hexhaki.piece.wanted.PosterSheet;
import com.hexhaki.piece.wanted.WantedPosterItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * 4.5.2 (the owner: "When holding this item, it should basically be like a Minecraft map, but like with the player's wanted poster"):
 * a wanted poster held in first person is drawn where and as Minecraft draws a held map (ItemInHandRenderer's renderTwoHandedMap when
 * it is in the main hand and the other hand is empty: both arms holding it up, tilting toward the eye as one looks down; else
 * renderOneHandedMap: small, at the side, in its arm's hand; their very numbers), the poster on its paper (wanted/PosterSheet): WANTED,
 * the face of the one it is for (from their skin, when this client sees them), DEAD OR ALIVE, their name and the bounty.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class PosterHand {
    private static int failures;
    private static long restUntil;

    private PosterHand() {
    }

    @SubscribeEvent
    public static void hand(RenderHandEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.m_41720_() instanceof WantedPosterItem) || failures >= 3 && System.nanoTime() < restUntil) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        if (player == null) {
            return;
        }
        event.setCanceled(true);
        PoseStack pose = event.getPoseStack();
        pose.m_85836_();
        try {
            MultiBufferSource buffers = event.getMultiBufferSource();
            int light = event.getPackedLight();
            boolean main = event.getHand() == InteractionHand.MAIN_HAND;
            boolean right = (player.m_5737_() == HumanoidArm.RIGHT) == main;
            EntityRenderer<?> renderer = minecraft.m_91290_().m_114382_(player);
            PlayerRenderer arms = renderer instanceof PlayerRenderer p ? p : null;
            if (main && player.m_21206_().m_41619_()) {
                twoHanded(pose, buffers, light, event.getInterpolatedPitch(), event.getEquipProgress(), event.getSwingProgress(), player, arms,
                    stack);
            } else {
                oneHanded(pose, buffers, light, event.getEquipProgress(), right, event.getSwingProgress(), player, arms, stack);
            }
            failures = 0;
        } catch (RuntimeException | LinkageError failure) {
            com.hexhaki.piece.Guard.failed(failure, "PosterHand.hand");
            failures++;
            restUntil = System.nanoTime() + 10_000_000_000L;
        }
        pose.m_85849_();
    }

    static float sqrt(float f) {
        return (float) Math.sqrt(f);
    }

    static float sin(float f) {
        return (float) Math.sin(f);
    }

    /** ItemInHandRenderer.calculateMapTilt: 0 looking ahead or up, to 1 looking well down. */
    static float tilt(float pitch) {
        float f = Math.max(0.0F, Math.min(1.0F, 1.0F - pitch / 45.0F + 0.1F));
        return -(float) Math.cos(f * Math.PI) * 0.5F + 0.5F;
    }

    /** ItemInHandRenderer.renderTwoHandedMap. */
    static void twoHanded(PoseStack pose, MultiBufferSource buffers, int light, float pitch, float equip, float swing, LocalPlayer player,
                          PlayerRenderer arms, ItemStack stack) {
        float f = sqrt(swing);
        float f1 = -0.2F * sin(swing * (float) Math.PI);
        float f2 = -0.4F * sin(f * (float) Math.PI);
        pose.m_252880_(0.0F, -f1 / 2.0F, f2);
        float f3 = tilt(pitch);
        pose.m_252880_(0.0F, 0.04F + equip * -1.2F + f3 * -0.5F, -0.72F);
        pose.m_252781_(Axis.f_252529_.m_252977_(f3 * -85.0F));
        if (arms != null && !player.m_20145_()) {
            pose.m_85836_();
            pose.m_252781_(Axis.f_252436_.m_252977_(90.0F));
            mapHand(pose, buffers, light, player, arms, true);
            mapHand(pose, buffers, light, player, arms, false);
            pose.m_85849_();
        }
        float f4 = sin(f * (float) Math.PI);
        pose.m_252781_(Axis.f_252529_.m_252977_(f4 * 20.0F));
        pose.m_85841_(2.0F, 2.0F, 2.0F);
        sheet(pose, buffers, light, player, stack);
    }

    /** ItemInHandRenderer.renderMapHand: an arm holding the map's side. */
    static void mapHand(PoseStack pose, MultiBufferSource buffers, int light, LocalPlayer player, PlayerRenderer arms, boolean right) {
        pose.m_85836_();
        float f = right ? 1.0F : -1.0F;
        pose.m_252781_(Axis.f_252436_.m_252977_(92.0F));
        pose.m_252781_(Axis.f_252529_.m_252977_(45.0F));
        pose.m_252781_(Axis.f_252403_.m_252977_(f * -41.0F));
        pose.m_252880_(f * 0.3F, -1.1F, 0.45F);
        HolsterHand.arm(arms, pose, buffers, light, player, right);
        pose.m_85849_();
    }

    /** ItemInHandRenderer.renderOneHandedMap. */
    static void oneHanded(PoseStack pose, MultiBufferSource buffers, int light, float equip, boolean right, float swing, LocalPlayer player,
                          PlayerRenderer arms, ItemStack stack) {
        float f = right ? 1.0F : -1.0F;
        pose.m_252880_(f * 0.125F, -0.125F, 0.0F);
        if (arms != null && !player.m_20145_()) {
            pose.m_85836_();
            pose.m_252781_(Axis.f_252403_.m_252977_(f * 10.0F));
            playerArm(pose, buffers, light, equip, swing, right, player, arms);
            pose.m_85849_();
        }
        pose.m_85836_();
        pose.m_252880_(f * 0.51F, -0.08F + equip * -1.2F, -0.75F);
        float f1 = sqrt(swing);
        float f2 = sin(f1 * (float) Math.PI);
        float f3 = -0.5F * f2;
        float f4 = 0.4F * sin(f1 * ((float) Math.PI * 2.0F));
        float f5 = -0.3F * sin(swing * (float) Math.PI);
        pose.m_252880_(f * f3, f4 - 0.3F * f2, f5);
        pose.m_252781_(Axis.f_252529_.m_252977_(f2 * -45.0F));
        pose.m_252781_(Axis.f_252436_.m_252977_(f * f2 * -30.0F));
        sheet(pose, buffers, light, player, stack);
        pose.m_85849_();
    }

    /** ItemInHandRenderer.renderPlayerArm: the arm under a one-handed map. */
    static void playerArm(PoseStack pose, MultiBufferSource buffers, int light, float equip, float swing, boolean right, LocalPlayer player,
                          PlayerRenderer arms) {
        float f = right ? 1.0F : -1.0F;
        float f1 = sqrt(swing);
        float f2 = -0.3F * sin(f1 * (float) Math.PI);
        float f3 = 0.4F * sin(f1 * ((float) Math.PI * 2.0F));
        float f4 = -0.4F * sin(swing * (float) Math.PI);
        pose.m_252880_(f * (f2 + 0.64000005F), f3 - 0.6F + equip * -0.6F, f4 - 0.71999997F);
        pose.m_252781_(Axis.f_252436_.m_252977_(f * 45.0F));
        float f5 = sin(swing * swing * (float) Math.PI);
        float f6 = sin(f1 * (float) Math.PI);
        pose.m_252781_(Axis.f_252436_.m_252977_(f * f6 * 70.0F));
        pose.m_252781_(Axis.f_252403_.m_252977_(f * f5 * -20.0F));
        pose.m_252880_(f * -1.0F, 3.6F, 3.5F);
        pose.m_252781_(Axis.f_252403_.m_252977_(f * 120.0F));
        pose.m_252781_(Axis.f_252529_.m_252977_(200.0F));
        pose.m_252781_(Axis.f_252436_.m_252977_(f * -135.0F));
        pose.m_252880_(f * 5.6F, 0.0F, 0.0F);
        HolsterHand.arm(arms, pose, buffers, light, player, right);
    }

    /** ItemInHandRenderer.renderMap's frame, then the poster on it in the map's units (wanted/PosterSheet). */
    static void sheet(PoseStack pose, MultiBufferSource buffers, int light, LocalPlayer player, ItemStack stack) {
        pose.m_252781_(Axis.f_252436_.m_252977_(180.0F));
        pose.m_252781_(Axis.f_252403_.m_252977_(180.0F));
        pose.m_85841_(0.38F, 0.38F, 0.38F);
        pose.m_252880_(-0.5F, -0.5F, 0.0F);
        pose.m_85841_(0.0078125F, 0.0078125F, 0.0078125F);
        String name = WantedPosterItem.name(stack);
        // 4.6.2: the owner's layout (wanted/PosterSheet): their rank where the fine print stands
        PosterSheet.Sheet sheet = PosterSheet.of(name, WantedPosterItem.bounty(stack), WantedPosterItem.title(stack), false);
        Matrix4f m = pose.m_85850_().m_252922_();
        VertexConsumer paper = buffers.m_6299_(RenderType.m_110497_(com.hexhaki.piece.client.sword.SwordFx.WHITE_TEXTURE));
        float z = 0.0F;
        for (PosterSheet.Rect r : sheet.rects()) {
            quad(paper, m, r.x0(), r.y0(), r.x1(), r.y1(), z, r.argb(), light, 0.0F, 0.0F, 1.0F, 1.0F);
            z -= 0.001F;
        }
        // the photograph: the head and shoulders from the skin of the one it is for (when this client sees them), its outer layers over
        ResourceLocation skin = skin(player, name);
        if (skin != null) {
            VertexConsumer body = buffers.m_6299_(RenderType.m_110497_(skin));
            float depth = -0.035F;
            for (PosterSheet.Skin k : sheet.bust()) {
                quad(body, m, k.x0(), k.y0(), k.x1(), k.y1(), depth, 0xFFFFFFFF, light, k.u0() / 64.0F, k.v0() / 64.0F, k.u1() / 64.0F,
                    k.v1() / 64.0F);
                depth -= 0.001F;
            }
        } else {
            for (PosterSheet.Rect r : sheet.noSkin()) {
                quad(paper, m, r.x0(), r.y0(), r.x1(), r.y1(), -0.035F, r.argb(), light, 0, 0, 1, 1);
            }
        }
        Font font = Minecraft.m_91087_().f_91062_;
        for (PosterSheet.Text t : sheet.texts()) {
            pose.m_85836_();
            pose.m_252880_(t.left(), t.y(), -0.05F);
            pose.m_85841_(t.sx(), t.sy(), 1.0F);
            font.m_271703_(t.text(), 0.0F, 0.0F, t.argb(), false, pose.m_85850_().m_252922_(), buffers, Font.DisplayMode.NORMAL, 0, light);
            if (t.bold()) {
                // heavy: once more, half a font pixel over (Minecraft's own bold is a whole pixel: too heavy at these sizes)
                font.m_271703_(t.text(), 0.5F, 0.0F, t.argb(), false, pose.m_85850_().m_252922_(), buffers, Font.DisplayMode.NORMAL, 0, light);
            }
            pose.m_85849_();
        }
    }

    /** The skin of the player named {@code name} as this client sees them (the holder's own first), or null. */
    static ResourceLocation skin(LocalPlayer self, String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        if (name.equals(self.m_36316_().getName())) {
            return self.m_108560_();
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ != null) {
            for (Player other : minecraft.f_91073_.m_6907_()) {
                if (other instanceof AbstractClientPlayer seen && name.equals(seen.m_36316_().getName())) {
                    return seen.m_108560_();
                }
            }
        }
        return null;
    }

    /** A quad from ({@code x0}, {@code y0}) to ({@code x1}, {@code y1}) at depth {@code z}, as the map's paper is drawn (text's format). */
    static void quad(VertexConsumer out, Matrix4f m, float x0, float y0, float x1, float y1, float z, int argb, int light, float u0, float v0,
                     float u1, float v1) {
        int r = (argb >> 16) & 255;
        int g = (argb >> 8) & 255;
        int b = argb & 255;
        int a = argb >>> 24;
        out.m_252986_(m, x0, y1, z).m_6122_(r, g, b, a).m_7421_(u0, v1).m_85969_(light).m_5752_();
        out.m_252986_(m, x1, y1, z).m_6122_(r, g, b, a).m_7421_(u1, v1).m_85969_(light).m_5752_();
        out.m_252986_(m, x1, y0, z).m_6122_(r, g, b, a).m_7421_(u1, v0).m_85969_(light).m_5752_();
        out.m_252986_(m, x0, y0, z).m_6122_(r, g, b, a).m_7421_(u0, v0).m_85969_(light).m_5752_();
    }
}
