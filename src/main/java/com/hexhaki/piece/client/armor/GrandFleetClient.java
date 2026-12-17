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
package com.hexhaki.piece.client.armor;

import com.hexhaki.piece.armor.GrandFleet;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/**
 * A Grand Fleet piece's client hook: its model for each fit, made the first time it is drawn (Forge hands an item its hook from inside
 * Item's constructor, before the item knows its piece), the wearer's pose handed over each frame. The fit is the wearer's: a player's
 * skin model picks it (a slim skin wears Alex's, whatever its art), a sea fighter is drawn on the slim model (Shanks on the wide one),
 * anything else wears Steve's.
 */
public final class GrandFleetClient implements IClientItemExtensions {
    private final Supplier<GrandFleet.Piece> piece;
    private final Map<GrandFleet.Fit, GrandFleetModel> models = new EnumMap<>(GrandFleet.Fit.class);

    public GrandFleetClient(Supplier<GrandFleet.Piece> piece) {
        this.piece = piece;
    }

    /** The fit {@code entity} is drawn in. */
    public static GrandFleet.Fit fit(Entity entity) {
        if (entity instanceof AbstractClientPlayer player) {
            return GrandFleet.Fit.of(player.m_108564_());
        }
        if (entity instanceof com.hexhaki.piece.npc.SeaFighter) {
            return entity instanceof com.hexhaki.piece.npc.Shanks ? GrandFleet.Fit.STEVE : GrandFleet.Fit.ALEX;
        }
        return GrandFleet.Fit.STEVE;
    }

    @Override
    public Model getGenericArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
        GrandFleet.Fit fit = fit(entity);
        GrandFleetModel model = this.models.computeIfAbsent(fit, f -> new GrandFleetModel(this.piece.get(), f));
        model.prepare(original, entity);
        return model;
    }
}
