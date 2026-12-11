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
package com.hexhaki.piece.mixin;

import com.hexhaki.piece.fleet.DeckBody;
import com.hexhaki.piece.fleet.DeckState;
import com.hexhaki.piece.fleet.Decks;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import java.util.Set;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 4.9.5: every entity's dealings with the fleet's ships (fleet/Decks), both sides: its own move meets the ships' solids before
 * Minecraft's blocks (Entity.collide), a wall of hers slides it and her planks are heard (after Entity.move); her hold is dry though the
 * sea's blocks are there (no water about the body, none over the eyes); a ship places someone aboard by her own word, not Minecraft's
 * position updates (Entity.lerpTo, lerpHeadTo, on the client). Its state for the ships lives here (fleet/DeckBody). Names are SRG
 * (no refmap): Entity.collide m_20272_, move m_6478_, updateInWaterStateAndDoFluidPushing m_20073_, updateFluidOnEyes m_20323_, lerpTo
 * m_6453_, lerpHeadTo m_6541_; fluidHeight f_19799_, wasTouchingWater f_19798_, wasEyeInWater f_19800_, fluidOnEyes f_19801_, and Forge's
 * own forgeFluidTypeHeight and forgeFluidTypeOnEyes (proved in verify/srg-shapes.txt and verify/api-allowlist.txt).
 */
@Mixin(value = Entity.class, remap = false)
public abstract class EntityMixin implements DeckBody {
    @Shadow(remap = false)
    protected Object2DoubleMap<?> f_19799_;
    @Shadow(remap = false)
    protected boolean f_19798_;
    @Shadow(remap = false)
    protected boolean f_19800_;
    @Shadow(remap = false)
    @Final
    private Set<?> f_19801_;
    @Shadow(remap = false)
    protected Object2DoubleMap<?> forgeFluidTypeHeight;
    @Shadow(remap = false)
    private net.minecraftforge.fluids.FluidType forgeFluidTypeOnEyes;

    @Unique
    private DeckState hexpiece$state;
    /** What Entity.collide made of the move now under way (ships and blocks), for after the move. */
    @Unique
    private Vec3 hexpiece$done;

    @Override
    public DeckState hexpiece$deck() {
        DeckState st = this.hexpiece$state;
        if (st == null) {
            st = new DeckState();
            this.hexpiece$state = st;
        }
        return st;
    }

    @ModifyVariable(method = "m_20272_(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;", at = @At("HEAD"), argsOnly = true,
        remap = false)
    private Vec3 hexpiece$collide(Vec3 move) {
        this.hexpiece$done = null;
        return Decks.collide((Entity) (Object) this, move);
    }

    @Inject(method = "m_20272_(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;", at = @At("RETURN"), remap = false)
    private void hexpiece$collided(Vec3 move, CallbackInfoReturnable<Vec3> cir) {
        this.hexpiece$done = cir.getReturnValue();
    }

    @Inject(method = "m_6478_(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V", at = @At("RETURN"), remap = false)
    private void hexpiece$moved(net.minecraft.world.entity.MoverType type, Vec3 move, CallbackInfo ci) {
        Vec3 done = this.hexpiece$done;
        if (done != null) {
            this.hexpiece$done = null;
            Decks.afterMove((Entity) (Object) this, done);
        }
    }

    @Inject(method = "m_20073_()Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void hexpiece$dryBody(CallbackInfoReturnable<Boolean> cir) {
        // 5.1.8: and anyone standing on a ship's floor (Decks.standing): no swimming on her planks, whatever the sea under her does
        if (Decks.dry((Entity) (Object) this) || Decks.standing((Entity) (Object) this)) {
            ((java.util.Map<?, ?>) this.f_19799_).clear();
            ((java.util.Map<?, ?>) this.forgeFluidTypeHeight).clear();
            this.f_19798_ = false;
            cir.setReturnValue(false);
        }
    }

    /**
     * 5.1.4 (the owner: "When you're at the lowest floor of the ships, there's water particles all around you non-stop"): no splash of
     * bubbles and droplets (Entity.doWaterSplashEffect, m_5841_) for a body aboard a ship or in her hold: the sea under her deck is not
     * entered.
     */
    @Inject(method = "m_5841_()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void hexpiece$noSplashAboard(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (Decks.state(self).aboard >= 0 || Decks.dry(self)) {
            ci.cancel();
        }
    }

    /**
     * 5.1.8 (the owner: "it still sounds like water when you're walking, like in the lowest part ... Your feet still are still playing like
     * a watery sound"): a body walking on a ship's floor makes no step of the world's block under her (the sea under her hold, a beach's
     * sand, ice: Entity.playStepSound m_7355_ and, over a carpet or a snow layer, Forge's playCombinationStepSounds (5.2.2), both by the
     * world's block), and no swimming sound (Entity.playSwimSound m_5625_) aboard or in her hold: her planks' own step plays
     * (Decks.afterMove).
     */
    @Inject(method = "m_7355_(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V", at = @At("HEAD"),
        cancellable = true, remap = false)
    private void hexpiece$noWorldStep(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, CallbackInfo ci) {
        if (Decks.standing((Entity) (Object) this)) {
            ci.cancel();
        }
    }

    /**
     * 5.2.2 (the owner's crash on start, every version from 5.1.8: Mixin's critical injection failure as Entity loaded): vanilla's
     * playMuffledStepSound m_280568_ (BlockState)V is gone under Forge, whose Entity patch (patches/minecraft/.../Entity.java.patch:129-140)
     * replaces it and its caller with playCombinationStepSounds(BlockState, BlockState, BlockPos, BlockPos) and playMuffledStepSound(BlockState,
     * BlockPos), Forge's own names (never obfuscated). The step over a carpet or snow layer is the combination's: both its sounds stopped
     * here at its head. Not required: were Forge ever to rename it, the game starts the same and only that step sounds aboard.
     */
    @Inject(method = "playCombinationStepSounds(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;"
        + "Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;)V", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void hexpiece$noWorldStepCombined(net.minecraft.world.level.block.state.BlockState primary,
                                              net.minecraft.world.level.block.state.BlockState secondary, net.minecraft.core.BlockPos primaryPos,
                                              net.minecraft.core.BlockPos secondaryPos, CallbackInfo ci) {
        if (Decks.standing((Entity) (Object) this)) {
            ci.cancel();
        }
    }

    @Inject(method = "m_5625_(F)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void hexpiece$noSwimAboard(float volume, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (Decks.standing(self) || Decks.state(self).aboard >= 0 || Decks.dry(self)) {
            ci.cancel();
        }
    }

    @Inject(method = "m_20323_()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void hexpiece$dryEyes(CallbackInfo ci) {
        if (Decks.dryEyes((Entity) (Object) this)) {
            this.f_19800_ = false;
            this.f_19801_.clear();
            this.forgeFluidTypeOnEyes = net.minecraftforge.common.ForgeMod.EMPTY_TYPE.get();
            ci.cancel();
        }
    }

    @Inject(method = "m_6453_(DDDFFIZ)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void hexpiece$lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport, CallbackInfo ci) {
        if (Decks.placed((Entity) (Object) this)) {
            ci.cancel();
        }
    }

    @Inject(method = "m_6541_(FI)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void hexpiece$lerpHeadTo(float yaw, int steps, CallbackInfo ci) {
        if (Decks.placed((Entity) (Object) this)) {
            ci.cancel();
        }
    }
}
