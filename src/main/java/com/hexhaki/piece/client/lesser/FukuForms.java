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
package com.hexhaki.piece.client.lesser;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.0.9: the Fuku Fuku no Mi's Quick Change on every client (server/FukuKit, network/S2CFukuForm): a player who has become something
 * is not drawn; in their place, at their feet, turned as they turn, stands a stand-in made here: a creature of the looked-at kind
 * (a client-side entity of that type, its legs swinging as the player walks), another player (their own look, from their profile), or
 * the looked-at block. One's own hand is hidden while one is changed. A form not told again for {@link #STALE} ticks lapses.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class FukuForms {
    static final int STALE = 120;

    static final class Form {
        final String form;
        long seen;
        Entity stand;
        BlockState block;
        boolean failed;
        double lastX;
        double lastZ;

        Form(String form, long seen) {
            this.form = form;
            this.seen = seen;
        }
    }

    private static final Map<Integer, Form> FORMS = new HashMap<>();
    private static long clock;

    private FukuForms() {
    }

    public static void accept(int user, String form) {
        if (form == null || form.isEmpty()) {
            FORMS.remove(user);
            return;
        }
        Form f = FORMS.get(user);
        if (f != null && f.form.equals(form)) {
            f.seen = clock;
            return;
        }
        FORMS.put(user, new Form(form, clock));
    }

    static ResourceLocation id(String text) {
        int colon = text.indexOf(':');
        return colon < 0 ? new ResourceLocation("minecraft", text) : new ResourceLocation(text.substring(0, colon), text.substring(colon + 1));
    }

    /** The stand-in made the first time it is drawn (null and failed if it cannot be). */
    static void make(Form f, ClientLevel level) {
        if (f.stand != null || f.block != null || f.failed) {
            return;
        }
        try {
            if (f.form.startsWith("block:")) {
                Block block = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(id(f.form.substring(6)));
                if (block != null) {
                    f.block = block.m_49966_();
                }
            } else if (f.form.startsWith("entity:")) {
                EntityType<?> type = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(id(f.form.substring(7)));
                if (type != null) {
                    f.stand = type.m_20615_(level);
                }
            } else if (f.form.startsWith("player:")) {
                Player other = level.m_46003_(UUID.fromString(f.form.substring(7)));
                if (other != null) {
                    f.stand = new RemotePlayer(level, other.m_36316_());
                }
            }
        } catch (RuntimeException | LinkageError e) {
            com.hexhaki.piece.Guard.failed(e, "FukuForms.make");
            f.stand = null;
            f.block = null;
        }
        f.failed = f.stand == null && f.block == null;
    }

    /** Whether {@code id} is drawn as something else now. */
    static boolean changed(int id) {
        Form f = FORMS.isEmpty() ? null : FORMS.get(id);
        return f != null && !f.failed;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void draw(RenderPlayerEvent.Pre event) {
        if (FORMS.isEmpty()) {
            return;
        }
        Player player = event.getEntity();
        Form f = FORMS.get(player.m_19879_());
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (f == null || level == null) {
            return;
        }
        make(f, level);
        if (f.failed) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        float partial = event.getPartialTick();
        try {
            if (f.block != null) {
                pose.m_85836_();
                pose.m_85837_(-0.5, 0.0, -0.5);
                Minecraft.m_91087_().m_91289_().m_110912_(f.block, pose, event.getMultiBufferSource(), event.getPackedLight(), OverlayTexture.f_118083_);
                pose.m_85849_();
            } else {
                Entity stand = f.stand;
                stand.m_6034_(player.m_20185_(), player.m_20186_(), player.m_20189_());
                stand.f_19790_ = player.f_19790_;
                stand.f_19791_ = player.f_19791_;
                stand.f_19792_ = player.f_19792_;
                stand.m_146922_(player.m_146908_());
                stand.f_19859_ = player.f_19859_;
                stand.m_146926_(player.m_146909_());
                stand.f_19860_ = player.f_19860_;
                stand.f_19797_ = player.f_19797_;
                if (stand instanceof LivingEntity living) {
                    living.f_20883_ = player.f_20883_;
                    living.f_20884_ = player.f_20884_;
                    living.f_20885_ = player.f_20885_;
                    living.f_20886_ = player.f_20886_;
                }
                float yaw = player.f_20884_ + (player.f_20883_ - player.f_20884_) * partial;
                EntityRenderer<? super Entity> renderer = Minecraft.m_91087_().m_91290_().m_114382_(stand);
                renderer.m_7392_(stand, yaw, partial, pose, event.getMultiBufferSource(), event.getPackedLight());
            }
            event.setCanceled(true);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a Quick Change form could not be drawn ({})", f.form, failure);
            f.failed = true;
        }
    }

    /** No hand while it is a thing: asked before anybody draws one (client/FirstPersonHand). */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hand(RenderHandEvent event) {
        net.minecraft.client.player.LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (self != null && changed(self.m_19879_())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            FORMS.clear();
            return;
        }
        FORMS.values().removeIf(f -> clock - f.seen > STALE);
        for (Map.Entry<Integer, Form> e : FORMS.entrySet()) {
            Form f = e.getValue();
            Entity player = level.m_6815_(e.getKey());
            if (player == null || !(f.stand instanceof LivingEntity living)) {
                continue;
            }
            // its legs swing as the player walks (as LivingEntity's own walk animation is fed)
            double dx = player.m_20185_() - f.lastX;
            double dz = player.m_20189_() - f.lastZ;
            f.lastX = player.m_20185_();
            f.lastZ = player.m_20189_();
            float speed = (float) Math.min(1.0, Math.sqrt(dx * dx + dz * dz) * 4.0);
            living.f_267362_.m_267566_(speed, 0.4F);
            living.f_19797_ = player.f_19797_;
        }
    }
}
