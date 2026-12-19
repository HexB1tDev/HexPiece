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

import com.hexhaki.HexHaki;
import com.hexhaki.piece.style.BlowFeel;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonConfiguration;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.core.util.Vec3f;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/**
 * 6.0.6: a fighting style's clip held on contact (style/BlowFeel.Pace): the clip playing on the player's move layer (the original's
 * {@code haki_layer}) is wrapped, the first time one of its blows lands, in a pace that holds it for the blow's weight and then plays it
 * a little faster until it is back on its own beats; the next clip played replaces it, wrapper and all. Its first-person arms are the
 * clip's own. {@link #lag} tells the effects drawn along a clip (StyleVfx, the first-person legs and hand) how far it is behind.
 */
public final class ClipPace implements IAnimation {
    static final ResourceLocation LAYER = HexHaki.id("haki_layer");

    private final IAnimation clip;
    private final BlowFeel.Pace pace = new BlowFeel.Pace();
    /** Ticks since this wrapper began, the clip's ticks it has been given, and how far into the tick the last frame was drawn. */
    private int real;
    private int given;
    private float lastPartial;

    ClipPace(IAnimation clip) {
        this.clip = clip;
    }

    /** {@code player}'s move clip held for {@code ticks} (nothing if no clip plays). */
    @SuppressWarnings("unchecked")
    public static void hold(AbstractClientPlayer player, int ticks) {
        IAnimation existing = PlayerAnimationAccess.getPlayerAssociatedData(player).get(LAYER);
        if (!(existing instanceof ModifierLayer<?> any)) {
            return;
        }
        ModifierLayer<IAnimation> layer = (ModifierLayer<IAnimation>) any;
        IAnimation playing = layer.getAnimation();
        if (playing == null || !playing.isActive()) {
            return;
        }
        ClipPace paced = playing instanceof ClipPace already ? already : new ClipPace(playing);
        if (paced != playing) {
            layer.setAnimation(paced);
        }
        paced.pace.hold(paced.real + paced.lastPartial, ticks);
    }

    /** How far behind its own beats the move clip {@code user} plays is ({@code partial} into the tick; 0 if not held). */
    public static double lag(Entity user, float partial) {
        if (!(user instanceof AbstractClientPlayer player)) {
            return 0.0;
        }
        IAnimation existing = PlayerAnimationAccess.getPlayerAssociatedData(player).get(LAYER);
        if (existing instanceof ModifierLayer<?> layer && layer.getAnimation() instanceof ClipPace paced) {
            return paced.pace.lag(paced.real + partial);
        }
        return 0.0;
    }

    /** The animation a pace wraps ({@code playing} itself when it is no pace). */
    public static IAnimation inner(IAnimation playing) {
        return playing instanceof ClipPace paced ? paced.clip : playing;
    }

    /** The clip moved on to the tick its pace shows at {@code shown} (never back). */
    private void reach(double shown) {
        int whole = (int) Math.floor(shown);
        while (this.given < whole && this.clip.isActive()) {
            this.clip.tick();
            this.given++;
        }
    }

    @Override
    public void tick() {
        this.real++;
        reach(this.pace.shown(0.0, this.real));
    }

    @Override
    public boolean isActive() {
        return this.clip.isActive();
    }

    @Override
    public Vec3f get3DTransform(String modelName, TransformType type, float tickDelta, Vec3f value0) {
        return this.clip.get3DTransform(modelName, type, tickDelta, value0);
    }

    @Override
    public void setupAnim(float tickDelta) {
        this.lastPartial = tickDelta;
        double shown = this.pace.shown(0.0, this.real + tickDelta);
        reach(shown);
        float within = (float) Math.max(0.0, Math.min(0.999, shown - this.given));
        this.clip.setupAnim(within);
    }

    @Override
    public FirstPersonMode getFirstPersonMode(float tickDelta) {
        return this.clip.getFirstPersonMode(tickDelta);
    }

    @Override
    public FirstPersonConfiguration getFirstPersonConfiguration(float tickDelta) {
        return this.clip.getFirstPersonConfiguration(tickDelta);
    }
}
