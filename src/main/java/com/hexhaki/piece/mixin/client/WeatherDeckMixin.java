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

import com.hexhaki.piece.fleet.Decks;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 4.9.5: rain and snow stop on a ship's weather deck (LevelRenderer.renderSnowAndRain m_109703_ draws each column down to the world's
 * height there, Level.getHeight m_6924_; over a hull it is her deck's): none falls through her deck into her hold. Not required (require
 * = 0): were the call ever not there, the game starts the same and only the rain falls through.
 */
@Mixin(value = LevelRenderer.class, remap = false)
public abstract class WeatherDeckMixin {
    @Redirect(method = "m_109703_(Lnet/minecraft/client/renderer/LightTexture;FDDD)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;m_6924_(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I",
            remap = false),
        remap = false, require = 0)
    private int hexpiece$deckOverRain(Level level, Heightmap.Types type, int x, int z) {
        return Math.max(level.m_6924_(type, x, z), Decks.deckTop(level, x + 0.5, z + 0.5));
    }
}
