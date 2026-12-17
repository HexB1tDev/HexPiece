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
package com.hexhaki.piece.armor;

import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.fml.DistExecutor;

/**
 * One Grand Fleet piece ({@code hexhaki:sl_<outfit>_<slot>}), worn in its slot: drawn by Forge's armour-model hook
 * ({@code client/armor/GrandFleetClient}) in the wearer's fit, from its outfit's atlas for that fit.
 */
public final class GrandFleetItem extends ArmorItem {
    /** Which fit a wearer is drawn in: the client's answer (a slim skin's is Alex's), Steve's until the client gives one. */
    private static volatile Function<Entity, GrandFleet.Fit> fitOf = entity -> GrandFleet.Fit.STEVE;
    private final GrandFleet.Piece piece;

    public GrandFleetItem(GrandFleet.Piece piece) {
        super(new GrandFleetMaterial(piece), type(piece.slot()), new Item.Properties());
        this.piece = piece;
    }

    public GrandFleet.Piece piece() {
        return this.piece;
    }

    static ArmorItem.Type type(GrandFleet.Slot slot) {
        return switch (slot) {
            case CHEST -> ArmorItem.Type.CHESTPLATE;
            case LEGS -> ArmorItem.Type.LEGGINGS;
            case FEET -> ArmorItem.Type.BOOTS;
        };
    }

    /** The client's rule for a wearer's fit (set once, on a client, as the first piece's hook is made). */
    public static void fits(Function<Entity, GrandFleet.Fit> rule) {
        fitOf = rule;
    }

    /**
     * Forge calls this from Item's constructor (on a client only), before {@link #piece} is set: the hook asks for the piece when it
     * first draws it.
     */
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            fits(com.hexhaki.piece.client.armor.GrandFleetClient::fit);
            consumer.accept(new com.hexhaki.piece.client.armor.GrandFleetClient(this::piece));
        });
    }

    /** The outfit's atlas for the wearer's fit (the pack's own namespace: {@code hexpiece:textures/grand_fleet/<outfit>/<fit>/cloth.png}). */
    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return this.piece.outfit().texture(entity == null ? GrandFleet.Fit.STEVE : fitOf.apply(entity));
    }
}
