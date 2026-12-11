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
package com.hexhaki.piece.fleet;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

/**
 * 4.9.5: a ship's deed ({@code hexhaki:fleet_vermilion_wyrm}, {@code hexhaki:fleet_g8_breakwater}): used looking at open water, the ship
 * is launched there, her stern a little beyond the water looked at and her bow the way the player looks, her waterline on the water's
 * surface; refused where her hull would meet the ground, a dock or another ship (fleet/FleetShip.blocked: every probe of her skin in the
 * open). The deed is spent unless in creative. A ship is taken out of the world with /kill.
 */
public final class FleetItem extends Item {
    /** How far the water may be looked for (blocks) and in what steps. */
    static final double REACH = 24.0;
    static final double STEP = 0.2;
    /** Her stern this far beyond the water looked at (blocks). */
    static final double CLEAR = 1.5;

    private final String ship;
    private final java.util.function.Supplier<EntityType<FleetShip>> type;

    public FleetItem(String ship, java.util.function.Supplier<EntityType<FleetShip>> type) {
        super(new Item.Properties().m_41487_(1).m_41497_(Rarity.EPIC));
        this.ship = ship;
        this.type = type;
    }

    @Override
    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        Vec3 water = water(level, player);
        if (water == null) {
            if (!level.f_46443_) {
            }
            return InteractionResultHolder.m_19100_(stack);
        }
        if (level.f_46443_) {
            return InteractionResultHolder.m_19090_(stack);
        }
        String oneShip = com.hexhaki.piece.server.ShipBoard.oneShipBlocked((net.minecraft.server.level.ServerPlayer) player); // 5.4.9
        if (oneShip != null) {
            return InteractionResultHolder.m_19100_(stack);
        }
        ShipType t = ShipTypes.get(this.ship);
        double h = Math.toRadians(player.m_146908_());
        double fx = -Math.sin(h);
        double fz = Math.cos(h);
        double back = t.maxZ + CLEAR;
        FleetShip s = this.type.get().m_20615_(level);
        if (s == null) {
            return InteractionResultHolder.m_19100_(stack);
        }
        s.place(water.f_82479_ + fx * back, water.f_82480_, water.f_82481_ + fz * back, h);
        if (s.blocked(level, s.frame) > 0) {
            return InteractionResultHolder.m_19100_(stack);
        }
        s.owner = player.m_20148_(); // 5.0.4: hers who launched her (the shipwright's hammer refits her for them)
        s.refit();
        ((ServerLevel) level).m_7967_(s);
        FleetShip.starterFurniture(player); // 5.2.4: her bench and stove, to set anywhere aboard her
        FleetSounds.launch(s);
        if (!player.m_150110_().f_35937_) {
            stack.m_41774_(1);
        }
        return InteractionResultHolder.m_19090_(stack);
    }

    /** The water's surface the player looks at (the first water along the look, from the eyes), or null within reach. */
    static Vec3 water(Level level, Player player) {
        Vec3 eye = player.m_146892_();
        Vec3 look = player.m_20154_();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (double d = 0.0; d <= REACH; d += STEP) {
            double x = eye.f_82479_ + look.f_82479_ * d;
            double y = eye.f_82480_ + look.f_82480_ * d;
            double z = eye.f_82481_ + look.f_82481_ * d;
            pos.m_122169_(x, y, z);
            FluidState fluid = level.m_6425_(pos);
            if (fluid.m_205070_(FluidTags.f_13131_)) {
                return new Vec3(x, pos.m_123342_() + fluid.m_76182_(), z);
            }
            if (!level.m_8055_(pos).m_60795_()) {
                return null; // the ground or a block first
            }
        }
        return null;
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.m_237113_("Use looking at open water to launch her."));
        lines.add(Component.m_237113_("At her helm: W/S sails, A/D steer, Space anchor."));
        lines.add(Component.m_237113_("At a gun: look to aim, attack to fire."));
        lines.add(Component.m_237113_("Aboard, sneak and use wooden planks to mend her hull."));
    }
}
