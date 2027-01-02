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
import com.hexhaki.piece.style.Gaze;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.core.util.Vec3f;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;

/**
 * The head looks ahead over a body turned aside ({@link Gaze}). PlayerAnimator asks for the body's turn first and for the head's after it: this layer,
 * over the moves' own, keeps the one and takes it back out of the other, as far as the clip is faded in.
 */
public final class GazeAhead implements IAnimation {
    private static final ResourceLocation KEY = HexHaki.id("gaze_ahead");
    private static final ResourceLocation FRUIT = HexHaki.id("fruit_layer");
    /** Over the walk's legs (WalkingLegs.OVER), under the dodges' layers. */
    private static final int OVER = WalkingLegs.OVER + 10;

    private final AbstractClientPlayer player;
    private String clip;
    private float turned;

    private GazeAhead(AbstractClientPlayer player) {
        this.player = player;
    }

    /** A clip begins on the moves' layer of player {@code id}. */
    public static void move(int id, String clip) {
        if (clip == null || clip.startsWith("__") || Minecraft.m_91087_().f_91073_ == null
            || !(Minecraft.m_91087_().f_91073_.m_6815_(id) instanceof AbstractClientPlayer player)) {
            return; // (told to stop, the move goes on until its layer has faded out)
        }
        PlayerAnimationAccess.PlayerAssociatedAnimationData data = PlayerAnimationAccess.getPlayerAssociatedData(player);
        if (data.get(KEY) instanceof GazeAhead gaze) {
            gaze.clip = clip;
        } else if (Gaze.ahead(clip)) {
            GazeAhead gaze = new GazeAhead(player);
            gaze.clip = clip;
            PlayerAnimationAccess.getPlayerAnimLayer(player).addAnimLayer(OVER, gaze);
            data.set(KEY, gaze);
        }
    }

    private boolean playing(ResourceLocation layer) {
        return PlayerAnimationAccess.getPlayerAssociatedData(this.player).get(layer) instanceof ModifierLayer<?> any && any.isActive();
    }

    @Override
    public boolean isActive() {
        return Gaze.ahead(this.clip) && (playing(ClipPace.LAYER) || playing(FRUIT));
    }

    @Override
    public void setupAnim(float partial) {
    }

    @Override
    public Vec3f get3DTransform(String part, TransformType type, float partial, Vec3f value0) {
        if (type == TransformType.ROTATION) {
            if ("body".equals(part)) {
                this.turned = value0.getY();
            } else if ("head".equals(part)) {
                return new Vec3f(value0.getX(), Gaze.over(value0.getY(), this.turned), value0.getZ());
            }
        }
        return value0;
    }

    @Override
    public FirstPersonMode getFirstPersonMode(float partial) {
        return FirstPersonMode.NONE;
    }
}
