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
package com.hexhaki.piece.client.vault;

import com.hexhaki.piece.npc.Guardian;
import com.hexhaki.piece.vault.Colossus;
import com.hexhaki.piece.vault.Show;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;

/** A vault's guardian (npc/Guardian) drawn: its parts of stone where vault/Colossus has them, and the light of its moves. */
public final class GuardianRenderer extends EntityRenderer<Guardian> {
    private final VaultArt art = new VaultArt();

    public GuardianRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void m_7392_(Guardian who, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        int look = who.kind();
        Colossus.Now now = who.now(partial);
        double[][] at = Colossus.places(now);
        // struck: the stone flares up for a moment, it does not redden
        int white = who.f_20916_ > 0 && who.m_6084_() ? 5 : 0;
        // its head is far over the lamps, in the dark once the eye in the ceiling is open: it is as light as the hall about it
        this.art.begin(stack, buffers, VaultPieceRenderer.brightest(who, Colossus.LAMPS, light), white | 10 << 16);
        float turn = who.f_20884_ + (float) Math.IEEEremainder(who.f_20883_ - who.f_20884_, 360.0) * partial;
        this.art.whole = Show.yaw(-turn);
        double glow = at[at.length - 1][0];
        this.art.glow = 0.6 * glow;
        for (Colossus.Part p : Colossus.Part.values()) {
            this.art.mesh(p.key(look), at[p.ordinal()], false);
        }
        this.art.glow = 0.0;
        Colossus.light(now, look, who.far(), who.drop(), this.gaze(who, now), this.art);
        this.art.end(stack, buffers);
    }

    /** How far its gaze runs before stone stops it (across the floor), at each tick of it; null while it does not look. */
    private double[] gaze(Guardian who, Colossus.Now now) {
        double q = now.ticks() - Colossus.Move.GAZE.strikes;
        if (now.move() != Colossus.Move.GAZE || q < 0.0 || q >= Colossus.GAZES) {
            return null;
        }
        Vec3 to = who.gazes(q);
        return new double[] {Math.hypot(to.f_82479_ - who.m_20185_(), to.f_82481_ - who.m_20189_())};
    }

    @Override
    public ResourceLocation m_5478_(Guardian who) {
        return InventoryMenu.f_39692_;
    }
}
