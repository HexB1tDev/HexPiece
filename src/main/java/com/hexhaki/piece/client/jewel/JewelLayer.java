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
package com.hexhaki.piece.client.jewel;

import com.hexhaki.piece.FemaleBody;
import com.hexhaki.piece.PlateChest;
import com.hexhaki.piece.armor.ClothDrape;
import com.hexhaki.piece.armor.ClothGeo;
import com.hexhaki.piece.armor.GrandFleetItem;
import com.hexhaki.piece.client.PieceClient;
import com.hexhaki.piece.client.armor.PlateBuffers;
import com.hexhaki.piece.client.family.FamilyClient;
import com.hexhaki.piece.client.find.FindFx;
import com.hexhaki.piece.client.haki.ClashPortrait;
import com.hexhaki.piece.client.render.Bulk;
import com.hexhaki.piece.client.render.CurvedBody;
import com.hexhaki.piece.client.render.FemaleFigure;
import com.hexhaki.piece.client.sword.SwordClient;
import com.hexhaki.piece.client.sword.SwordLayer;
import com.hexhaki.piece.jewel.JewelMesh;
import com.hexhaki.piece.jewel.Trove;
import com.hexhaki.piece.jewel.TroveArt;
import com.hexhaki.piece.jewel.Wear;
import com.hexhaki.piece.jewel.Worn;
import com.hexhaki.piece.jewel.WornArt;
import com.hexhaki.piece.network.S2CProfile;
import com.hexhaki.piece.npc.Bathes;
import com.hexhaki.piece.npc.Build;
import com.hexhaki.piece.sword.Katana;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderArmEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The jewels somebody wears, drawn on them (jewel/Worn), on every player and on the people of the sea ({@link People}). They are laid on the pose of
 * this very frame as PlayerAnimator and bendy-lib give it to the body under them: the chest's fold and the way a woman's bust rises and falls, the
 * elbows, the head turned with the upper body. The layer is of the one kind PlayerAnimator's first-person pass draws, so that a ring is on the fist one
 * sees there too.
 */
public final class JewelLayer extends PlayerItemInHandLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation WHITE = ResourceLocation.m_214293_("hexhaki", "textures/piece/white.png");
    private static final float PX = 1.0F / 16.0F;
    /** Further off than this nobody sees a ring (blocks, squared); nor anything of it at all. */
    private static final double FINE = 26.0 * 26.0;
    private static final double FAR = 64.0 * 64.0;
    private static final String[] BENDS = {"rightArm", "leftArm", "rightLeg", "leftLeg"};

    /** The frame's own, on the one thread that draws. */
    private static final ClothDrape.Pose POSE = new ClothDrape.Pose();
    private static final float[] HEAD = new float[9];
    private static final float[] M = new float[12];
    private static final float[] N = new float[9];

    public JewelLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent, null);
    }

    @Override
    public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                        float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        int worn = worn(player);
        int trove = trove(player);
        if ((worn != 0 || trove != 0) && !player.m_20145_() && !ClashPortrait.hiding()) {
            draw(pose, buffers, light, player, this.m_117386_(), worn, trove, partialTick);
        }
    }

    /** The named treasure {@code player} wears as this client was told (server/TroveServer.told); 0: none. */
    public static int trove(AbstractClientPlayer player) {
        S2CProfile told = PieceClient.seen(player.m_19879_());
        return told == null ? 0 : told.trove();
    }

    /** What {@code player} wears as this client was told (Wear.pack). */
    public static int worn(AbstractClientPlayer player) {
        S2CProfile told = PieceClient.seen(player.m_19879_());
        return told == null ? 0 : told.jewels();
    }

    /** {@code worn} and {@code trove} on {@code body} as {@code model} is posed for it now. */
    static void draw(PoseStack stack, MultiBufferSource buffers, int light, LivingEntity body, PlayerModel<?> model, int worn, int trove, float partial) {
        stack.m_85836_();
        try {
            Entity eye = Minecraft.m_91087_().m_91288_();
            double away = eye == null ? 0.0 : eye.m_20280_(body);
            if (away > FAR) {
                return;
            }
            AbstractClientPlayer player = body instanceof AbstractClientPlayer p ? p : null;
            boolean arms = player != null && FirstPersonMode.isFirstPersonPass();
            int but = but(body, player, arms, away);
            ClothDrape.Pose pose = pose(body, player, model, partial);
            if (player != null) {
                // the layer was given the upper body's hunch already; each part takes its own share of it (armor/ClothDrape)
                SwordLayer.bendAbout(stack, 0.375F, pose.bodyAxis, -pose.bodyBend);
            }
            read(model.f_102808_, HEAD);
            boolean skull = model.f_102808_.f_104207_ && !model.f_102808_.f_233556_;
            VertexConsumer out = buffers.m_6299_(RenderType.m_110458_(WHITE));
            Bulk.read(stack.m_85850_(), M, N);
            Trove one = arms ? null : Trove.coded(trove & Trove.OPEN - 1);
            if (one != null && ((but & (one.spot.over == null ? 0 : Worn.bit(one.spot.over))) != 0
                || one == Trove.WINGS && body.m_6844_(EquipmentSlot.CHEST).m_41720_() instanceof net.minecraft.world.item.ElytraItem)) {
                one = null; // (another power's head, a pumpkin, other wings)
            }
            if (one != null && one.spot.over != null) {
                but |= Worn.bit(one.spot.over);
            }
            double hat = body.m_6844_(EquipmentSlot.HEAD).m_41619_() ? 0.0 : Worn.HELMET;
            WornArt.Chest chest = chest(body, pose);
            JewelMesh.Sink sink = into(out, light);
            if (worn != 0) {
                Worn.lay(worn, but, pose, skull ? HEAD : null, hat, chest, down(body, partial), sink);
            }
            if (one != null) {
                double time = (body.f_19797_ + partial) / 20.0 + body.m_19879_() * 0.37;
                double back = Math.max(pose.part[ClothGeo.RIGHT_ARM][3], pose.part[ClothGeo.LEFT_ARM][3]);
                TroveArt.lay(one, new TroveArt.Now(time, open(body, (trove & Trove.OPEN) != 0, time), back > 2.4 ? 0.0 : back), away > FINE, pose, skull ? HEAD : null, hat, chest, sink);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "JewelLayer.drawing");
        } finally {
            stack.m_85849_();
        }
    }

    /** How far each wearer's dragon's eye is open now, and when that was: it takes a moment to. */
    private static final java.util.Map<LivingEntity, double[]> LIDS = new java.util.WeakHashMap<>();

    private static double open(LivingEntity body, boolean awake, double time) {
        double[] lid = LIDS.computeIfAbsent(body, b -> new double[] {0.0, time});
        double gone = Math.max(0.0, Math.min(0.2, time - lid[1]));
        lid[0] = Math.max(0.0, Math.min(1.0, lid[0] + (awake ? 4.0 : -1.5) * gone));
        lid[1] = time;
        return lid[0];
    }

    /** Faces of one colour into {@code out} through {@link #M}, lit as the body is. */
    private static JewelMesh.Sink into(VertexConsumer out, int light) {
        return (at, nx, ny, nz, rgb) -> {
            float r = (rgb >> 16 & 255) / 255.0F;
            float g = (rgb >> 8 & 255) / 255.0F;
            float b = (rgb & 255) / 255.0F;
            int lit = (rgb & JewelMesh.LIT) != 0 ? 0xF000F0 : light;
            for (int i = 0; i < 12; i += 3) {
                Bulk.vertex(out, M, N, at[i] * PX, at[i + 1] * PX, at[i + 2] * PX, r, g, b, 1.0F, 0.5F, 0.5F, OverlayTexture.f_118083_, lit, nx, ny, nz);
            }
        };
    }

    /** The places that are not drawn now ({@code arms}: in the first person, where only the arms are). */
    private static int but(LivingEntity body, AbstractClientPlayer player, boolean arms, double away) {
        int but = 0;
        ItemStack hat = body.m_6844_(EquipmentSlot.HEAD);
        if (!hat.m_41619_() && !(hat.m_41720_() instanceof ArmorItem)) {
            but |= Worn.bit(Wear.HEAD) | Worn.bit(Wear.EARS); // a pumpkin or a skull over the whole head
        }
        if (arms) {
            but |= Worn.bit(Wear.HEAD) | Worn.bit(Wear.EARS) | Worn.bit(Wear.NECK);
        }
        if (away > FINE) {
            but |= Worn.bit(Wear.RIGHT_HAND) | Worn.bit(Wear.LEFT_HAND) | Worn.bit(Wear.EARS);
        }
        if (player != null) {
            if (gear(player) || SwordClient.katana(player.m_19879_()) == Katana.NAPOLEON) {
                but |= Worn.bit(Wear.HEAD); // Gear 5's own hair, and the sword that is a hat
            }
            if (FindFx.cuffs(body, 1.0F) != null) {
                but |= Worn.bit(Wear.WRIST);
            }
        }
        return but;
    }

    private static boolean gear(AbstractClientPlayer player) {
        com.hexhaki.client.devilfruit.RemoteGearStates.State state = com.hexhaki.client.devilfruit.RemoteGearStates.get(player.m_19879_());
        return state != null && state.presence(1.0F) > 0.02F;
    }

    /** How {@code model} is posed for {@code body} this frame, with the bends of the player's animation. */
    private static ClothDrape.Pose pose(LivingEntity body, AbstractClientPlayer player, HumanoidModel<?> model, float partial) {
        ClothDrape.Pose p = POSE;
        boolean slim = player == null || "slim".equals(player.m_108564_());
        p.rest(slim);
        part(p, ClothGeo.BODY, model.f_102810_);
        part(p, ClothGeo.RIGHT_ARM, model.f_102811_);
        part(p, ClothGeo.LEFT_ARM, model.f_102812_);
        if (player != null) {
            float[] whole = SwordLayer.bend(player, "body");
            float[] torso = SwordLayer.bend(player, "torso");
            p.bodyAxis = whole[0];
            p.bodyBend = whole[1];
            p.torsoAxis = torso[0];
            p.torsoBend = torso[1];
            for (int i = 0; i < 2; i++) {
                float[] bend = SwordLayer.bend(player, BENDS[i]);
                p.limb[i][0] = bend[0];
                p.limb[i][1] = bend[1];
            }
        }
        p.female = player != null ? PieceClient.gender(player.m_19879_()).female() : body instanceof Bathes one && one.female();
        p.full = player != null ? FemaleBody.PLAYER : Build.of(body.m_20148_(), p.female).chest() * CurvedBody.near(body);
        if (p.female) {
            float[] sway = FemaleFigure.sway(body, p.full, partial);
            p.bounce = sway[0];
            p.aside = sway[1];
        }
        p.swell = p.female ? FamilyClient.swell(body.m_20148_()) : 0.0F;
        return p;
    }

    private static void part(ClothDrape.Pose pose, int part, ModelPart from) {
        read(from, pose.part[part]);
        pose.hidden[part] = !from.f_104207_ || from.f_233556_;
    }

    private static void read(ModelPart part, float[] into) {
        into[0] = part.f_104200_;
        into[1] = part.f_104201_;
        into[2] = part.f_104202_;
        into[3] = part.f_104203_;
        into[4] = part.f_104204_;
        into[5] = part.f_104205_;
        into[6] = part.f_233553_;
        into[7] = part.f_233554_;
        into[8] = part.f_233555_;
    }

    /** What a necklace lies on: the shirt, the Grand Fleet's cloth, or the plate of an armour, in her shape or flat. */
    private static WornArt.Chest chest(LivingEntity body, ClothDrape.Pose pose) {
        ItemStack on = body.m_6844_(EquipmentSlot.CHEST);
        boolean bare = !(on.m_41720_() instanceof ArmorItem) || body instanceof Bathes one && one.swimwear() != 0;
        if (!bare && !(on.m_41720_() instanceof GrandFleetItem)) {
            return pose.female && body instanceof AbstractClientPlayer && PlateBuffers.shaped(on)
                ? new WornArt.Chest(WornArt.Chest.PLATE.over(), pose.full * PlateChest.FULL, 0.0, 0.0, 0.0) : WornArt.Chest.PLATE;
        }
        boolean cloth = !bare && on.m_41720_() instanceof GrandFleetItem;
        boolean shape = pose.female && (bare || cloth);
        return new WornArt.Chest(cloth ? Worn.CLOTH : WornArt.Chest.SHIRT.over(), shape ? pose.full : 0.0, pose.bounce, pose.aside, shape ? pose.swell : 0.0);
    }

    /** Which way an earring hangs, in the model's frame: straight down, and swung a little as its wearer walks and turns. */
    private static double[] down(LivingEntity body, float partial) {
        double swing = body.f_267362_.m_267590_(partial) * 0.6662;
        double go = Math.min(1.0, body.f_267362_.m_267711_(partial));
        double turn = Math.toRadians(Math.IEEEremainder(body.f_20885_ - body.f_20886_, 360.0));
        return new double[] {0.16 * go * Math.sin(swing) + Math.max(-0.5, Math.min(0.5, turn * 1.6)), 1.0, 0.22 * go * Math.sin(swing * 2.0) + 0.1 * go};
    }

    // ------------------------------------------------------------------------------------------------------------- the people of the sea

    /** ... on one of them, for as long as they wear any (server/JewelGifts). */
    public static final class People<T extends LivingEntity & Bathes> extends RenderLayer<T, PlayerModel<T>> {
        public People(RenderLayerParent<T, PlayerModel<T>> parent) {
            super(parent);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, T body, float limbSwing, float limbSwingAmount, float partialTick,
                            float ageInTicks, float netHeadYaw, float headPitch) {
            if (body.jewels() != 0 && !body.m_20145_()) {
                draw(pose, buffers, light, body, this.m_117386_(), body.jewels(), 0, partialTick);
            }
        }
    }

    // --------------------------------------------------------------------------------------------------------------- one's own hand

    /** The own hand in the first person: the bracelet and the ring on it, where the game turns that arm. */
    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
    public static final class Hand {
        private Hand() {
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void jewelledHand(RenderArmEvent event) {
            AbstractClientPlayer player = event.getPlayer();
            int worn = player == null ? 0 : worn(player);
            if (worn == 0) {
                return;
            }
            boolean right = event.getArm().ordinal() == 1;
            boolean slim = "slim".equals(player.m_108564_());
            PoseStack stack = event.getPoseStack();
            stack.m_85836_();
            try {
                stack.m_252880_((right ? -5.0F : 5.0F) * PX, (slim ? 2.5F : 2.0F) * PX, 0.0F);
                stack.m_252781_(Axis.f_252403_.m_252977_((float) Math.toDegrees(right ? 0.1 : -0.1)));
                Bulk.read(stack.m_85850_(), M, N);
                JewelMesh.Sink out = into(event.getMultiBufferSource().m_6299_(RenderType.m_110458_(WHITE)), event.getPackedLight());
                for (Wear place : Wear.values()) {
                    boolean here = place == Wear.WRIST ? right && FindFx.cuffs(player, 1.0F) == null : place == (right ? Wear.RIGHT_HAND : Wear.LEFT_HAND);
                    if (here && Wear.at(worn, place) != null) {
                        JewelMesh.arm(Wear.at(worn, place), place, right, slim).plain(out);
                    }
                }
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "JewelLayer.hand");
            } finally {
                stack.m_85849_();
            }
        }
    }

    /** The layer on both player renderers, as they are built (client/npc's renderers add their own). */
    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        @SuppressWarnings({"rawtypes", "unchecked"})
        public static void addLayers(EntityRenderersEvent.AddLayers event) {
            for (String skin : event.getSkins()) {
                LivingEntityRenderer renderer = event.getSkin(skin);
                if (renderer != null) {
                    renderer.m_115326_(new JewelLayer(renderer));
                }
            }
        }
    }
}
