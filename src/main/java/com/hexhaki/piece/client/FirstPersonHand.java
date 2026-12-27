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

import com.hexhaki.piece.style.HandMoves;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 3.1.4 (the owner: "We need to give them better first-person simple animations ... for every move ... Quick"; "All three": the Light,
 * Gura and Magma fruits): while the local player plays one of their moves in first person, the game's own right hand (and what is in it)
 * is moved by style/HandMoves before the game draws it: shifted and turned about the hand, eased from wherever it was when the move began.
 * Nothing is drawn here (a hand of its own did not show on the owner's device in 3.0.5): only the pose the game draws its hand in. The
 * main hand is drawn first and the off hand after it on the same stack, so the off hand gets the move taken back off.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class FirstPersonHand {
    private static final double[] NOW = new double[6];
    private static final double[] TARGET = new double[6];
    private static final double[] FROM = new double[6];
    private static final double[] APPLIED = new double[6];
    private static final double[] REST = new double[6];
    private static boolean applied;
    private static String clip;
    private static long start;
    /** Whether Napoleon was called into the hand for the move playing. */
    private static boolean called;
    /** When the last move left the hand to go back to its place (the game's clock). */
    private static double left = Double.NEGATIVE_INFINITY;
    /** How long a move eases in from the hand's last pose (ticks). */
    static final double BLEND = 2.0;

    private FirstPersonHand() {
    }

    /**
     * Whether {@code name} is a move whose clip plays on the original's Haki layer and whose first person is the game's own hand: the Soul
     * fruit's. The layer would hide both arms in the first person (PieceHooks.ownFirstPerson leaves it out of it).
     */
    static boolean haki(String name) {
        return name.startsWith("soru_") && HandMoves.moves(name);
    }

    /** Whether the clip {@code player} was last told to play still plays: on the Haki layer the Soul fruit's, on the fruits' layer the rest. */
    private static boolean plays(LocalPlayer player, String name) {
        if (!haki(name)) {
            return name.equals(com.hexhaki.fruit.client.FruitAnimations.clip(player));
        }
        return dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess.getPlayerAssociatedData(player).get(ClipPace.LAYER)
            instanceof dev.kosmx.playerAnim.api.layered.ModifierLayer<?> layer && layer.getAnimation() != null && layer.getAnimation().isActive();
    }

    /**
     * The hand's move this frame for the local player (into {@link #NOW}); false when none (not first person, or no fruit move playing). Once a
     * move is over the hand goes back to its place over {@link HandMoves#BACK} ticks from wherever the move left it.
     */
    static boolean current(float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        if (player == null || minecraft.f_91066_.m_92176_() != CameraType.FIRST_PERSON) {
            java.util.Arrays.fill(NOW, 0.0);
            clip = null;
            left = Double.NEGATIVE_INFINITY;
            return false;
        }
        String name = FirstPersonLight.current(player.m_19879_());
        double clock = FirstPersonLight.now() + (double) partial;
        boolean hops = hops(name, clock);
        if (hops) {
            name = clip;
        }
        if (!hops && (name == null || !HandMoves.moves(name) || !plays(player, name))) {
            if (clip != null) {
                leaves();
                clip = null;
                left = clock;
            }
            double back = (clock - left) / HandMoves.BACK;
            if (!(back >= 0.0 && back < 1.0)) {
                java.util.Arrays.fill(NOW, 0.0);
                return false;
            }
            HandMoves.blend(FROM, REST, back, NOW);
            return true;
        }
        long began = hops ? start : FirstPersonLight.started(player.m_19879_());
        if (!name.equals(clip) || began != start) {
            // a new move: ease in from where the hand was
            leaves();
            clip = name;
            start = began;
            called = false;
        }
        double ticks = FirstPersonLight.now() - began + partial - ClipPace.lag(player, partial); // 6.0.6: held with the clip on contact
        // Napoleon called off the head (or out of the pack) for his move comes into the hand another way than already the blade in it
        called |= com.hexhaki.piece.client.soru.IkokuFx.from(player.m_19879_()) != com.hexhaki.piece.soru.IkokuRules.FROM_BLADE;
        HandMoves.at(called && HandMoves.moves(name + "_hat") ? name + "_hat" : name, ticks, TARGET);
        HandMoves.blend(FROM, TARGET, ticks / BLEND, NOW);
        return true;
    }

    /**
     * Whether Napoleon is on his way back to the head at the end of his move: the body's clip is let go as he starts (server/IkokuServer), the
     * hand's track goes on to its end with him in it.
     */
    private static boolean hops(String name, double clock) {
        if (!called || clip == null || !"__clear__".equals(name)) {
            return false;
        }
        boolean maser = clip.equals("soru_maser");
        double ticks = clock - start;
        return (maser || clip.equals("soru_ikoku")) && ticks >= (maser ? com.hexhaki.piece.soru.MaserRules.BACK : com.hexhaki.piece.soru.IkokuRules.BACK) - 1.5
            && ticks < HandMoves.length(clip + "_hat");
    }

    /** The hand leaves the pose it is in for another: each of its angles written the short way round, so it never spins on its way. */
    private static void leaves() {
        System.arraycopy(NOW, 0, FROM, 0, 6);
        com.hexhaki.piece.sword.HatGrip.near(FROM, new double[7]);
    }

    /** How many ticks into {@code name} the local player's clip is, or -1 (another clip, or none). */
    public static double ticks(LocalPlayer player, String name, float partial) {
        int id = player.m_19879_();
        return name.equals(FirstPersonLight.current(id)) && plays(player, name)
            ? FirstPersonLight.now() - FirstPersonLight.started(id) + partial - ClipPace.lag(player, partial) : -1.0;
    }

    /** The move the hand is drawn with this frame (style/HandMoves' six), nothing if it has none. */
    public static double[] moved() {
        return applied ? APPLIED : REST;
    }

    /** A point of the hand's view space moved as the hand is this frame (the fist's effects follow the hand): into {@code out}. */
    public static void move(double[] v, float partial, double[] out) {
        if (current(partial)) {
            HandMoves.apply(NOW, v, out);
        } else {
            System.arraycopy(v, 0, out, 0, 3);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void hand(RenderHandEvent event) {
        PoseStack pose = event.getPoseStack();
        if (event.getHand() == InteractionHand.MAIN_HAND) {
            applied = false;
            double away = com.hexhaki.piece.client.beri.BeriFx.handAway(event.getPartialTick());
            if (away >= 1.0) {
                event.setCanceled(true); // the hand is one of the balls the body came apart into
                return;
            }
            if (!current(event.getPartialTick()) && away <= 0.0) {
                return;
            }
            System.arraycopy(NOW, 0, APPLIED, 0, 6);
            APPLIED[1] -= 0.9 * away * away;
            push(pose, APPLIED);
            applied = true;
        } else if (applied) {
            pop(pose, APPLIED);
            applied = false;
        }
    }

    /**
     * The hand the game draws in first person hangs in the game's own pose, straight at the elbow, whatever clip plays on the body: the
     * model is told so right before it is posed for the hand (PlayerAnimator would lay the clip's arm over it).
     */
    public static void straight(net.minecraft.client.player.AbstractClientPlayer player) {
        if (Minecraft.m_91087_().m_91290_().m_114382_(player) instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer renderer
            && renderer.m_7200_() instanceof dev.kosmx.playerAnim.impl.IPlayerModel model) {
            model.playerAnimator_prepForFirstPersonRender();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void arm(net.minecraftforge.client.event.RenderArmEvent event) {
        if (!event.isCanceled()) {
            straight(event.getPlayer());
        }
    }

    /** The move put on the stack: shifted, then turned about the hand (yaw, pitch, roll). */
    static void push(PoseStack pose, double[] m) {
        double[] p = HandMoves.PIVOT;
        pose.m_85837_(p[0] + m[0], p[1] + m[1], p[2] + m[2]);
        pose.m_252781_(Axis.f_252436_.m_252977_((float) m[4]));
        pose.m_252781_(Axis.f_252529_.m_252977_((float) m[3]));
        pose.m_252781_(Axis.f_252403_.m_252977_((float) m[5]));
        pose.m_85837_(-p[0], -p[1], -p[2]);
    }

    /** The move taken back off the stack, step by step in the other order. */
    static void pop(PoseStack pose, double[] m) {
        double[] p = HandMoves.PIVOT;
        pose.m_85837_(p[0], p[1], p[2]);
        pose.m_252781_(Axis.f_252403_.m_252977_((float) -m[5]));
        pose.m_252781_(Axis.f_252529_.m_252977_((float) -m[3]));
        pose.m_252781_(Axis.f_252436_.m_252977_((float) -m[4]));
        pose.m_85837_(-p[0] - m[0], -p[1] - m[1], -p[2] - m[2]);
    }
}
