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
package com.hexhaki.piece.client.render;

import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.layered.AnimationStack;
import dev.kosmx.playerAnim.core.util.Vec3f;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/**
 * Keeps each player's skin outer layer (the jacket, the sleeves, the trouser legs) in step with the body under it.
 *
 * <p>A move that turns a limb into something else (sand, scrap, a wing, mochi) hides the limb's model part and its outer-layer part
 * for the frame. A renderer that draws the outer layer itself, as 3D Skin Layers draws it in voxels, decides from the player's own
 * skin settings (which outer parts the player shows), not from the model's parts, so the sleeve or trouser leg of a limb that was
 * gone kept being drawn in the air. Each frame therefore draws the players with the outer parts of their hidden limbs switched off in
 * those settings too, and gives every player's own settings back as the frame ends. Which limbs a player had hidden is read from the
 * model as it is drawn ({@link Probe}, after every move has hidden what it hides) and applied from the next frame on.
 *
 * <p>The voxel layer also does not bend with the body: a torso bent forward by an animation pushed its upper half out through the
 * straight 3D jacket, so the shirt under the jacket showed across the chest. While 3D Skin Layers is loaded and a player's torso is
 * bent past {@link #MOST_BEND}, the 3D jacket is switched off for the frame and the game's own flat jacket, which bends with the torso,
 * is drawn in its place.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class OuterLayers {
    /** The outer parts' bits in a player's skin settings (in the game's own order): the jacket, the left and right sleeve, the left and right trouser leg. */
    static final int JACKET = 1 << 1;
    static final int LEFT_SLEEVE = 1 << 2;
    static final int RIGHT_SLEEVE = 1 << 3;
    static final int LEFT_PANTS = 1 << 4;
    static final int RIGHT_PANTS = 1 << 5;
    /** The torso bend (radians) past which the straight voxel jacket no longer covers the bent torso. */
    static final double MOST_BEND = Math.toRadians(8.0);

    private static EntityDataAccessor<Byte> key;
    private static boolean looked;
    private static Boolean voxels;
    /** The outer parts whose limb was hidden in the frame being drawn, by player id. */
    private static Map<Integer, Integer> seen = new HashMap<>();
    /** Each player's own skin settings, held while a frame is drawn with some of their outer parts off. */
    private static final Map<AbstractClientPlayer, Byte> kept = new HashMap<>();
    /** The players drawn with the flat jacket this frame. */
    private static final Set<Integer> flat = new HashSet<>();

    private OuterLayers() {
    }

    /** The outer parts that go with the model's hidden limbs: the jacket with the torso, each sleeve with its arm, each trouser leg with its leg. */
    static int hidden(PlayerModel<?> model) {
        int mask = 0;
        if (!model.f_102810_.f_104207_) {
            mask |= JACKET;
        }
        if (!model.f_102812_.f_104207_) {
            mask |= LEFT_SLEEVE;
        }
        if (!model.f_102811_.f_104207_) {
            mask |= RIGHT_SLEEVE;
        }
        if (!model.f_102814_.f_104207_) {
            mask |= LEFT_PANTS;
        }
        if (!model.f_102813_.f_104207_) {
            mask |= RIGHT_PANTS;
        }
        return mask;
    }

    @SubscribeEvent
    public static void frame(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            open(event.renderTickTime);
        } else {
            close();
        }
    }

    /** At the frame's start: every player's outer parts of the limbs hidden last frame (and a deeply bent torso's 3D jacket) off. */
    static void open(float partial) {
        close(); // a frame that never reached its end gives the settings back first
        Map<Integer, Integer> last = seen;
        seen = new HashMap<>();
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null || accessor() == null) {
            return;
        }
        boolean deep = voxels();
        for (AbstractClientPlayer player : level.m_6907_()) {
            int gone = last.getOrDefault(player.m_19879_(), 0);
            boolean bent = deep && (gone & JACKET) == 0 && bent(player, partial);
            int taken = off(player, bent ? gone | JACKET : gone);
            if (bent && (taken & JACKET) != 0) {
                flat.add(player.m_19879_());
            }
        }
    }

    /** At the frame's end: every player's own settings back. */
    static void close() {
        for (Map.Entry<AbstractClientPlayer, Byte> held : kept.entrySet()) {
            try {
                held.getKey().m_20088_().m_135381_(key, held.getValue());
            } catch (RuntimeException failure) {
                // a player gone from the level keeps nothing to give back
            }
        }
        kept.clear();
        flat.clear();
    }

    /** Switches {@code mask}'s outer parts off in the player's settings for this frame; the parts that were on and are now off. */
    static int off(AbstractClientPlayer player, int mask) {
        if (mask == 0) {
            return 0;
        }
        try {
            SynchedEntityData data = player.m_20088_();
            byte own = data.m_135370_(key);
            int taken = own & mask;
            if (taken != 0) {
                kept.putIfAbsent(player, own);
                data.m_135381_(key, (byte) (own & ~mask));
            }
            return taken;
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "OuterLayers.off");
            return 0;
        }
    }

    /** Whether the player's animations bend the torso past {@link #MOST_BEND} now. */
    static boolean bent(AbstractClientPlayer player, float partial) {
        try {
            AnimationStack stack = PlayerAnimationAccess.getPlayerAnimLayer(player);
            if (stack == null || !stack.isActive()) {
                return false;
            }
            // (the torso's box takes both bends: PlayerAnimator adds the torso's own to the whole body's)
            Vec3f body = stack.get3DTransform("body", TransformType.BEND, partial, new Vec3f(0.0F, 0.0F, 0.0F));
            Vec3f torso = stack.get3DTransform("torso", TransformType.BEND, partial, new Vec3f(0.0F, 0.0F, 0.0F));
            return Math.abs(body.getY() + torso.getY()) > MOST_BEND;
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "OuterLayers.bent");
            return false;
        }
    }

    /** The synced key of the player's skin settings (the outer parts shown), read once by its name; null if it cannot be read. */
    static EntityDataAccessor<Byte> accessor() {
        if (!looked) {
            looked = true;
            try {
                key = ObfuscationReflectionHelper.getPrivateValue(Player.class, null, "f_36089_");
            } catch (RuntimeException missing) {
                key = null;
            }
        }
        return key;
    }

    /** Whether 3D Skin Layers is loaded (its voxel layer does not bend with the body). */
    static boolean voxels() {
        if (voxels == null) {
            boolean loaded;
            try {
                loaded = ModList.get() != null && ModList.get().isLoaded("skinlayers3d");
            } catch (RuntimeException unknown) {
                loaded = false;
            }
            voxels = loaded;
        }
        return voxels;
    }

    /** The flat jacket drawn where the 3D one was switched off for a bent torso (the settings hid both; the torso itself still shows). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void flatJacket(RenderLivingEvent.Pre<?, ?> event) {
        if (!flat.isEmpty() && flat.contains(event.getEntity().m_19879_()) && event.getRenderer().m_7200_() instanceof PlayerModel<?> model
            && model.f_102810_.f_104207_) {
            model.f_103378_.f_104207_ = true;
        }
    }

    /** Reads which limbs each player is drawn without, after every move has hidden what it hides. Draws nothing. */
    public static final class Probe extends RenderLayer<AbstractClientPlayer, EntityModel<AbstractClientPlayer>> {
        public Probe(RenderLayerParent<AbstractClientPlayer, EntityModel<AbstractClientPlayer>> parent) {
            super(parent);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (this.m_117386_() instanceof PlayerModel<?> model) {
                int mask = hidden(model);
                if (mask != 0) {
                    seen.merge(player.m_19879_(), mask, (a, b) -> a | b);
                }
            }
        }
    }

    /** The probe on both player renderers (wide and slim arms) and any other player skin, as they are built (its own handler name: Forge names the
     * handler it generates by package, class and method, and FigureLayer.Registration.addLayers is in this package). */
    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        @SuppressWarnings({"rawtypes", "unchecked"})
        public static void addProbe(EntityRenderersEvent.AddLayers event) {
            for (String skin : event.getSkins()) {
                LivingEntityRenderer renderer = event.getSkin(skin);
                if (renderer != null) {
                    renderer.m_115326_(new Probe(renderer));
                }
            }
        }
    }
}
