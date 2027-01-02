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
package com.hexhaki.piece.client.sword;

import com.hexhaki.piece.client.StanceLayer;
import com.hexhaki.piece.sword.BladePaths;
import com.hexhaki.piece.sword.DrawView;
import com.hexhaki.piece.sword.HolsterView;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.sword.KatanaItem;
import com.hexhaki.piece.sword.Koiguchi;
import com.hexhaki.piece.sword.WifiDraw;
import com.hexhaki.piece.sword.SwingView;
import com.hexhaki.piece.sword.SwordAnims;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;

/**
 * The local player's katana in first person, showing exactly what the player is doing, a swing with the rest ({@link SwingView}:
 * the blade swept across the view as the cut goes), from {@link DrawView} (the same frames tools/draw_preview.py renders):
 * <ul>
 *   <li>sheathed at the hip: the handle and guard rising from the bottom left, the left hand closed on the handle
 *       ({@link HolsterView}); standing ready, the thumb breaks the saya's seal now and then ({@link Koiguchi});</li>
 *   <li>the draw: the left hand to the saya's mouth, the right hand up to the handle, the seal broken with a glint, the long slide
 *       along the saya's curve as the saya is drawn back, the point leaving the mouth and the blade whipping across the view, settling
 *       into the hand;</li>
 *   <li>drawn between cuts: the blade up from the right hand, the right arm on its handle;</li>
 *   <li>the iai held with the blade already out: laid across the view, drawn in to the body and trembling as it builds, its cut running on
 *       from there (sword/SwingView.coil);</li>
 *   <li>the right click's charge: the blade drawn back over the right shoulder, trembling as it builds (from the saya, drawn
 *       straight up into it);</li>
 *   <li>the sheathing: the flick clean, the blade swung back and laid at the mouth, slid home slowly, the guard home, the hands back to
 *       rest;</li>
 *   <li>Yoru (on the back): the hands empty while it is there; drawn, it comes down over the right shoulder into the hand, and goes
 *       back up the same way.</li>
 * </ul>
 * The arms are the game's own, through Forge's arm event as the game draws its own ({@link #arm}: the player's skin, Armament's
 * coat and Ryou's aura with them), the blade's steel black under Armament as in third person (running up it, never its handle
 * or saya), everything swaying and bobbing
 * with the view and rising as the sword is taken up, as the game's hands do. Anything in the off hand keeps the left hand. All
 * of it with the hand empty too (the active katana at the hip); sheathed with the hand empty, the game's own right arm stays.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class HolsterHand {
    /** A failure costs only its frame; after a few in a row, a second's rest. */
    private static int failures;
    private static long restUntil;
    /** The blade and the hand as they were last drawn, and when: what the next swing begins from. */
    private static SwingView.Seen last;
    private static long lastAt;
    /** The swing being drawn: which, since when, of what blade, and what it began from. */
    private static int swingAnim = -1;
    private static int swingStart;
    private static Katana swingKatana;
    private static SwingView.Seen swingFrom;
    /** 2.6.8 diagnostics: when to write the next line to latest.log. */
    private static long nextNote;

    private HolsterHand() {
    }

    @SubscribeEvent
    public static void holsterHand(RenderHandEvent event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || failures >= 3 && System.nanoTime() < restUntil) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        ItemStack stack0 = event.getItemStack();
        boolean empty = stack0 == null || stack0.m_41619_();
        Katana held = KatanaItem.of(stack0);
        if (player == null) {
            return;
        }
        try {
            if (NapoleonHand.draw(event, player)) {
                last = null; // (the next swing comes from the held blade)
                return;
            }
            if (held == null && !empty) {
                return; // something else in the hand: the game's own
            }
            int id = player.m_19879_();
            // A blade worn at the hip is drawn here with the hand empty too (the active katana anywhere in the inventory:
            // SwordServer.scan).
            Katana katana = SwordClient.katana(id);
            if (katana == null || held != null && held != katana) {
                return;
            }
            if (katana == Katana.NAPOLEON && com.hexhaki.piece.sword.NapoleonItem.is(stack0)) {
                NapoleonDraw.use(stack0, event.getPartialTick()); // 5.3.2: his dye
            }
            int anim = SwordClient.anim(id);
            if (empty && anim == SwordAnims.NONE && !WifiPull.held(player)) {
                // the hand empty and the sword doing nothing: the game's own hand (4.2.2: the katana fights only selected, so an empty
                // hand is the game's own, not the hand on the hilt at the hip; its sheathing as it is put away still plays here)
                return;
            }
            float partial = event.getPartialTick();
            float ticks = SwordClient.ticks(player, partial);
            boolean slim = "slim".equals(player.m_108564_());
            float equip = event.getEquipProgress();
            float age = player.f_19797_ + partial;
            boolean back = katana.carry() == Katana.Carry.BACK;
            String name = SwordAnims.name(anim, katana);
            DrawView.Pose pose;
            float push = 0.0F;
            boolean rest = false;
            if (SwingView.shows(anim)) {
                // a swing takes the blade up from where it was last seen
                int start = SwordClient.start(id);
                if (anim != swingAnim || start != swingStart || katana != swingKatana) {
                    swingAnim = anim;
                    swingStart = start;
                    swingKatana = katana;
                    swingFrom = System.nanoTime() - lastAt < 250_000_000L ? last : null;
                }
                pose = SwingView.at(katana, anim, ticks, swingFrom, SwordClient.fast(id)).pose(katana, slim, equip, age);
            } else if (anim == SwordAnims.CHARGE || anim == SwordAnims.CHARGE_DRAW) {
                // The charge, drawn back over the shoulder and trembling (from the saya: drawn straight up into it; Yoru: off its back
                // into it); a blade that stays out has the drawn one.
                boolean fromSaya = anim == SwordAnims.CHARGE_DRAW && (!katana.stays() || back);
                if (!fromSaya) {
                    pose = DrawView.charge(katana, slim, ticks, equip, age);
                } else if (back) {
                    pose = DrawView.backCharge(katana, slim, ticks, Math.max(0, BladePaths.drawTick(name)), equip, age);
                } else {
                    pose = DrawView.chargeDraw(katana, slim, ticks, equip, age);
                }
            } else if (anim == SwordAnims.DRAW) {
                pose = back ? DrawView.backDraw(katana, slim, ticks, Math.max(0, BladePaths.drawTick(name)), equip, age)
                    : DrawView.draw(katana, slim, ticks, SwordAnims.duration(anim, katana), BladePaths.drawTick(name), equip, age);
            } else if (anim == SwordAnims.SHEATHE) {
                pose = back ? DrawView.backSheathe(katana, slim, ticks, Math.max(0, BladePaths.sheathTick(name)), equip, age)
                    : DrawView.sheathe(katana, slim, ticks, SwordAnims.duration(anim, katana), BladePaths.sheathTick(name), equip, age);
            } else if (anim == SwordAnims.IAI && !back) {
                // 4.8.8: the iai held from the saya: the right hand closes on the hilt and the thumb pushes the guard out, the draw's
                // own frames (its grip, then its push), held there until it is let go
                pose = DrawView.draw(katana, slim, iaiFrame(ticks), SwordAnims.duration(SwordAnims.DRAW, katana),
                    BladePaths.drawTick(SwordAnims.name(SwordAnims.DRAW, katana)), equip, age);
            } else if (anim == SwordAnims.IAI_DRAWN || anim == SwordAnims.IAI) {
                // the iai held with the blade already out (or off the back: no saya to hold it in): laid across the view, drawn in as it builds
                if (anim != swingAnim || SwordClient.start(id) != swingStart || katana != swingKatana) {
                    swingAnim = anim;
                    swingStart = SwordClient.start(id);
                    swingKatana = katana;
                    swingFrom = System.nanoTime() - lastAt < 250_000_000L ? last : null;
                }
                pose = SwingView.coil(katana, ticks, swingFrom).pose(katana, slim, equip, age, SwingView.gleam(katana, ticks));
            } else if (SwordAnims.drawn(anim, ticks, katana)) {
                pose = DrawView.held(katana, slim, equip, age);
            } else if (back) {
                pose = new DrawView.Pose(null, null, null, null, 0.0F); // Yoru on the back: the hands are free
                rest = true;
            } else if (!back && WifiPull.held(player)) {
                // 3.5.9: WiFi Haki held: the hands on the hilt and at the saya's mouth as the draw has them, the blade a little way out
                double wifi = WifiPull.ticks(player, partial);
                pose = DrawView.draw(katana, slim, (float) WifiDraw.drawTick(wifi), SwordAnims.duration(SwordAnims.DRAW, katana),
                    BladePaths.drawTick(SwordAnims.name(SwordAnims.DRAW, katana)), equip, age);
            } else {
                pose = DrawView.holster(katana, slim, equip, age);
                double ready = anim == SwordAnims.NONE ? StanceLayer.swordReady(player, partial) : -1.0;
                push = Math.max(ready < 0 ? 0.0F : Koiguchi.push(ready), WifiPull.push(player, partial));
                rest = true;
            }
            last = SwingView.of(pose);
            lastAt = System.nanoTime();
            // the sword sheathed and the hand empty: the right hand is free, and the game keeps drawing it (its punches, its digging)
            // beside the sheathed sword and the left hand on its hilt
            boolean free = empty && rest;
            if (!free) {
                event.setCanceled(true);
            }
            PoseStack stack = event.getPoseStack();
            MultiBufferSource buffers = event.getMultiBufferSource();
            int light = event.getPackedLight();
            if (pose.saya() != null) {
                stack.m_85836_();
                apply(stack, pose.saya());
                KatanaRenderer.draw(stack, buffers, katana, false, true, light, 0.0F);
                stack.m_85849_();
            }
            if (pose.blade() != null) {
                stack.m_85836_();
                apply(stack, katana == Katana.NAPOLEON ? com.hexhaki.piece.sword.NapoleonView.fighting(pose.blade()) : pose.blade());
                if (push > 0.0F) {
                    SwordLayer.slide(stack, katana, push);
                }
                // 2.6.1: the coat on the steel only, running up it as the hands blacken (BladeCoatClient)
                NapoleonDraw.own = katana == Katana.NAPOLEON; // (his skull on the side his owner sees)
                try {
                    KatanaRenderer.draw(stack, buffers, katana, true, false, light, pose.shine(), BladeCoatClient.progress(player));
                } finally {
                    NapoleonDraw.own = false;
                }
                if (SwingView.shows(anim) || SwordAnims.drawn(anim, ticks, katana)) {
                    HakiDraw.held(stack, buffers, player, anim, ticks, partial);
                }
                stack.m_85849_();
            }
            EntityRenderer<?> renderer = minecraft.m_91290_().m_114382_(player);
            if (renderer instanceof PlayerRenderer playerRenderer) {
                if (pose.right() != null && !free) {
                    stack.m_85836_();
                    apply(stack, pose.right());
                    arm(playerRenderer, stack, buffers, light, player, true);
                    stack.m_85849_();
                }
                if (pose.left() != null && player.m_21206_().m_41619_()) {
                    stack.m_85836_();
                    apply(stack, pose.left());
                    arm(playerRenderer, stack, buffers, light, player, false);
                    stack.m_85849_();
                }
            }
            failures = 0;
            // For latest.log, once a second while the sword draws or sheathes with Haki on: what is drawn.
            long now = System.nanoTime();
            if ((anim == SwordAnims.DRAW || anim == SwordAnims.SHEATHE) && SwordLayer.blackened(player) && now >= nextNote) {
                nextNote = now + 1_000_000_000L;
                com.hexhaki.piece.HexPiece.LOGGER.info("HexPiece first person: anim " + anim + " t " + ticks + " katana " + katana.key()
                    + " item " + (empty ? "empty" : "katana") + " saya " + (pose.saya() != null) + " blade " + (pose.blade() != null)
                    + " right " + (pose.right() != null) + " left " + (pose.left() != null) + " coat " + BladeCoatClient.progress(player)
                    + " haki skin " + com.hexhaki.piece.client.haki.HakiSkin.coated(player));
            }
        } catch (RuntimeException | LinkageError failure) {
            failures++;
            // (no logging here: an error logged from the render thread can fail itself)
            restUntil = System.nanoTime() + 10_000_000_000L; // 2.6.5: never strobing between this and the game's hand
        } finally {
            NapoleonDraw.reset();
        }
    }

    /**
     * 2.5.8: an arm as the game draws its own first-person arm: Forge's arm event first (the original's Armament answers it with the
     * Haki coat, Ryou's aura and the fist's glow, a Gear arm with its own), the plain arm if no one took it.
     */
    public static void arm(PlayerRenderer renderer, PoseStack stack, MultiBufferSource buffers, int light, LocalPlayer player, boolean right) {
        // With Haki on, the arms are the game's own hand (the skin itself is blackened by HakiSkin), never the original's Armament arm
        // hook, which can fail frame after frame.
        if (com.hexhaki.piece.client.haki.HakiSkin.coated(player)) {
            if (right) {
                renderer.m_117770_(stack, buffers, light, player);
            } else {
                renderer.m_117813_(stack, buffers, light, player);
            }
            return;
        }
        try {
            if (ForgeHooksClient.renderSpecificFirstPersonArm(stack, buffers, light, player, right ? HumanoidArm.RIGHT : HumanoidArm.LEFT)) {
                return;
            }
        } catch (RuntimeException failure) {
            // 2.6.3: another mod's (the original's Haki) arm failed: the plain arm, and the sword goes on
        }
        if (right) {
            renderer.m_117770_(stack, buffers, light, player);
        } else {
            renderer.m_117813_(stack, buffers, light, player);
        }
    }

    /** {@link HolsterView}'s and {@link DrawView}'s steps on the game's pose. */
    public static void apply(PoseStack pose, float[][] steps) {
        for (float[] s : steps) {
            switch ((int) s[0]) {
                case HolsterView.MOVE -> pose.m_252880_(s[1], s[2], s[3]);
                case HolsterView.TURN_X -> pose.m_252781_(Axis.f_252529_.m_252977_(s[1]));
                case HolsterView.TURN_Y -> pose.m_252781_(Axis.f_252436_.m_252977_(s[1]));
                case HolsterView.TURN_Z -> pose.m_252781_(Axis.f_252403_.m_252977_(s[1]));
                case DrawView.ROTATE -> pose.m_252781_(new Quaternionf().rotationAxis((float) Math.toRadians(s[1]), s[2], s[3], s[4]));
                case DrawView.STRETCH -> pose.m_85841_(s[1], s[2], s[3]);
                default -> {
                }
            }
        }
    }

    /**
     * 4.8.8: the sword draw's tick (tools/sword_anims.py: the hand on the hilt at 5, the thumb's push at 9, held to 11) shown {@code ticks}
     * into the iai's stance from the saya (its clip: the hand on the hilt at 3, the guard pushed out at 6).
     */
    static float iaiFrame(float ticks) {
        if (ticks < 3.0F) {
            return 5.0F * Math.max(0.0F, ticks) / 3.0F;
        }
        if (ticks < 6.0F) {
            return 5.0F + 4.5F * (ticks - 3.0F) / 3.0F;
        }
        return 9.5F;
    }
}
