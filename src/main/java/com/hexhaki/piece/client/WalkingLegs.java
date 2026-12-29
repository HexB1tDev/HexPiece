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
import com.hexhaki.piece.style.WalkLegs;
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
 * The legs walk on under a blow (style/WalkLegs). PlayerAnimator hands each part's pose up through its layers, from the game's own at the bottom:
 * {@link #under}, below them all, keeps the legs as the game had them, and {@link #over}, above the moves' layers, gives them back as far as the
 * player is on the move. Dodges and scenes lie above both and are not touched.
 */
public final class WalkingLegs implements IAnimation {
    private static final ResourceLocation KEY = HexHaki.id("walking_legs");
    /** The original's own layer for the fruits' clips (its FruitAnimations). */
    private static final ResourceLocation FRUIT = HexHaki.id("fruit_layer");
    static final int UNDER = -100_000;
    /** Over the fists', the blades' and the fruits' layers (900, 920, 1100), under the dodges' and Rage's (3000, 4200). */
    static final int OVER = 1150;

    private final AbstractClientPlayer player;
    /** What plays on the moves' layer and on the blade's; a blade's stays until its layer has faded out. */
    private String move;
    private String blade;
    private float share;
    private Vec3f walked = Vec3f.ZERO;

    private final IAnimation under = new IAnimation() {
        @Override
        public boolean isActive() {
            return WalkingLegs.this.isActive();
        }

        @Override
        public Vec3f get3DTransform(String part, TransformType type, float partial, Vec3f value0) {
            if (leg(part)) {
                WalkingLegs.this.walked = value0;
            }
            return value0;
        }

        @Override
        public void setupAnim(float partial) {
        }

        @Override
        public FirstPersonMode getFirstPersonMode(float partial) {
            return FirstPersonMode.NONE;
        }
    };

    private WalkingLegs(AbstractClientPlayer player) {
        this.player = player;
    }

    /** A clip begins on the moves' layer of player {@code id}. */
    public static void move(int id, String clip) {
        if (Minecraft.m_91087_().f_91073_ != null && Minecraft.m_91087_().f_91073_.m_6815_(id) instanceof AbstractClientPlayer player) {
            WalkingLegs legs = of(player, WalkLegs.yields(clip));
            if (legs != null && clip != null && !clip.startsWith("__")) { // (told to stop, the move goes on until its layer has faded out)
                legs.move = clip;
            }
        }
    }

    /** A clip begins on the blade's layer of {@code player}. */
    public static void blade(AbstractClientPlayer player, String clip) {
        WalkingLegs legs = of(player, WalkLegs.yields(clip));
        if (legs != null && clip != null) {
            legs.blade = clip;
        }
    }

    private static WalkingLegs of(AbstractClientPlayer player, boolean make) {
        PlayerAnimationAccess.PlayerAssociatedAnimationData data = PlayerAnimationAccess.getPlayerAssociatedData(player);
        if (data.get(KEY) instanceof WalkingLegs legs) {
            return legs;
        }
        if (!make) {
            return null;
        }
        WalkingLegs legs = new WalkingLegs(player);
        PlayerAnimationAccess.getPlayerAnimLayer(player).addAnimLayer(UNDER, legs.under);
        PlayerAnimationAccess.getPlayerAnimLayer(player).addAnimLayer(OVER, legs);
        data.set(KEY, legs);
        return legs;
    }

    static boolean leg(String part) {
        return "rightLeg".equals(part) || "leftLeg".equals(part);
    }

    private boolean playing(ResourceLocation layer) {
        return PlayerAnimationAccess.getPlayerAssociatedData(this.player).get(layer) instanceof ModifierLayer<?> any && any.isActive();
    }

    /** A blow of the arms plays, and no kick, dodge or flight with it. */
    @Override
    public boolean isActive() {
        boolean moves = this.move != null && (playing(ClipPace.LAYER) || playing(FRUIT));
        if (moves && WalkLegs.keeps(this.move)) {
            return false;
        }
        return moves && WalkLegs.yields(this.move) || WalkLegs.yields(this.blade) && playing(com.hexhaki.piece.client.sword.SwordClient.LAYER);
    }

    @Override
    public void setupAnim(float partial) {
        this.share = this.player.m_20159_() ? 1.0F : WalkLegs.share(this.player.f_267362_.m_267711_(partial));
    }

    @Override
    public Vec3f get3DTransform(String part, TransformType type, float partial, Vec3f value0) {
        if (this.share <= 0.0F) {
            return value0;
        }
        if (leg(part)) {
            Vec3f walk = this.walked;
            return new Vec3f(WalkLegs.mix(value0.getX(), walk.getX(), this.share), WalkLegs.mix(value0.getY(), walk.getY(), this.share),
                WalkLegs.mix(value0.getZ(), walk.getZ(), this.share));
        }
        if (type == TransformType.POSITION && "body".equals(part) && value0.getY() < 0.0F) {
            return new Vec3f(value0.getX(), value0.getY() * (1.0F - this.share), value0.getZ()); // it sank into a stance the feet no longer take
        }
        return value0;
    }

    @Override
    public FirstPersonMode getFirstPersonMode(float partial) {
        return FirstPersonMode.NONE;
    }
}
