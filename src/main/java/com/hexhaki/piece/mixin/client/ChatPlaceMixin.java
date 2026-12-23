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
package com.hexhaki.piece.mixin.client;

import com.hexhaki.piece.client.ChatLift;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** The open chat's line under the pointer (ChatComponent.screenToChatY m_240485_), looked for as far up as the chat is drawn (client/ChatLift). */
@Mixin(value = ChatComponent.class, remap = false)
public abstract class ChatPlaceMixin {
    @ModifyVariable(method = "m_240485_(D)D", at = @At("HEAD"), argsOnly = true, remap = false, require = 0)
    private double hexpiece$whereDrawn(double y) {
        return y + ChatLift.up();
    }
}
