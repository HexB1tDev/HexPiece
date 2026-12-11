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

import com.hexhaki.piece.fleet.DeckState;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetServer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 4.9.5: a player aboard a ship moves by her own word in the ship's frame (network/C2SFleetMove): Minecraft's move packet of hers is
 * read in the server's frame of that ship (handleMovePlayer m_7185_: the packet's getX m_134129_, getY m_134140_, getZ m_134146_ and
 * getYRot m_134131_ give her word's place and heading there, fleet/FleetServer.word), so her deck is under her on both sides however far
 * the ship sailed between; standing on a ship is not flying (noBlocksAround m_9793_); a teleport off her ship ends her word for it
 * (teleport m_9780_).
 */
@Mixin(value = ServerGamePacketListenerImpl.class, remap = false)
public abstract class ServerPacketMixin {
    @Shadow(remap = false)
    public ServerPlayer f_9743_;

    @Redirect(method = "m_7185_(Lnet/minecraft/network/protocol/game/ServerboundMovePlayerPacket;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ServerboundMovePlayerPacket;m_134129_(D)D", remap = false),
        remap = false)
    private double hexpiece$x(ServerboundMovePlayerPacket packet, double fallback) {
        DeckState st = packet.m_179683_() ? FleetServer.word(this.f_9743_, packet) : null;
        return st != null ? st.usedX : packet.m_134129_(fallback);
    }

    @Redirect(method = "m_7185_(Lnet/minecraft/network/protocol/game/ServerboundMovePlayerPacket;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ServerboundMovePlayerPacket;m_134140_(D)D", remap = false),
        remap = false)
    private double hexpiece$y(ServerboundMovePlayerPacket packet, double fallback) {
        DeckState st = packet.m_179683_() ? FleetServer.word(this.f_9743_, packet) : null;
        return st != null ? st.usedY : packet.m_134140_(fallback);
    }

    @Redirect(method = "m_7185_(Lnet/minecraft/network/protocol/game/ServerboundMovePlayerPacket;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ServerboundMovePlayerPacket;m_134146_(D)D", remap = false),
        remap = false)
    private double hexpiece$z(ServerboundMovePlayerPacket packet, double fallback) {
        DeckState st = packet.m_179683_() ? FleetServer.word(this.f_9743_, packet) : null;
        return st != null ? st.usedZ : packet.m_134146_(fallback);
    }

    @Redirect(method = "m_7185_(Lnet/minecraft/network/protocol/game/ServerboundMovePlayerPacket;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ServerboundMovePlayerPacket;m_134131_(F)F", remap = false),
        remap = false)
    private float hexpiece$yaw(ServerboundMovePlayerPacket packet, float fallback) {
        DeckState st = packet.m_179684_() ? FleetServer.word(this.f_9743_, packet) : null;
        return st != null ? st.usedYaw : packet.m_134131_(fallback);
    }

    @Inject(method = "m_9793_(Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void hexpiece$notFlying(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (Decks.onShip(entity)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "m_9780_(DDDFFLjava/util/Set;)V", at = @At("HEAD"), remap = false)
    private void hexpiece$teleport(double x, double y, double z, float yaw, float pitch, java.util.Set<?> relative, CallbackInfo ci) {
        if (this.f_9743_ != null) {
            FleetServer.teleported(this.f_9743_, x, y, z, yaw);
        }
    }
}
