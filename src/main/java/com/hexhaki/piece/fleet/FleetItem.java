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
 * A ship as one carries her ({@code hexhaki:fleet_vermilion_wyrm}, ...), put together at a crafting table from her parts (fleet/ShipParts):
 * used looking at open water, she is launched there, her stern a little beyond the water looked at and her bow the way the player looks,
 * her waterline on the water's surface; where the shore, a dock or another ship is in her way (fleet/FleetShip.blocked: every probe of her
 * skin in the open) she is set further out along the look, to {@link #OUT} blocks. What keeps her from being launched is said once a try.
 * The item is spent unless in creative.
 */
public final class FleetItem extends Item {
    /** How far the water may be looked for (blocks) and in what steps. */
    static final double REACH = 24.0;
    static final double STEP = 0.2;
    /** Her stern this far beyond the water looked at (blocks). */
    static final double CLEAR = 1.5;
    /** How much further out a free place is looked for (blocks), and in what steps; the ticks between two tries. */
    static final double OUT = 32.0;
    static final double OUT_STEP = 2.0;
    static final int AGAIN = 20;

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
        if (level.f_46443_) {
            return water == null ? InteractionResultHolder.m_19100_(stack) : InteractionResultHolder.m_19090_(stack);
        }
        net.minecraft.server.level.ServerPlayer owner = (net.minecraft.server.level.ServerPlayer) player;
        ShipType t = ShipTypes.get(this.ship);
        owner.m_36335_().m_41524_(this, AGAIN); // the use key held: one try, one answer
        if (water == null) {
            return this.kept(owner, t, stack, "is launched by looking at open water, within " + (int) REACH + " blocks");
        }
        String oneShip = com.hexhaki.piece.server.ShipBoard.oneShipBlocked(owner); // 5.4.9
        if (oneShip != null) {
            return this.kept(owner, t, stack, oneShip);
        }
        double h = Math.toRadians(player.m_146908_());
        double fx = -Math.sin(h);
        double fz = Math.cos(h);
        FleetShip s = this.type.get().m_20615_(level);
        if (s == null) {
            return InteractionResultHolder.m_19100_(stack);
        }
        boolean free = false;
        for (double out = 0.0; out <= OUT && !free; out += OUT_STEP) {
            double back = t.maxZ + CLEAR + out;
            s.place(water.f_82479_ + fx * back, water.f_82480_, water.f_82481_ + fz * back, h);
            free = s.blocked(level, s.frame) == 0;
        }
        if (!free) {
            return this.kept(owner, t, stack, "needs more open water: she is " + (int) Math.ceil(t.maxZ - t.minZ) + " blocks long and "
                + (int) Math.ceil(t.maxX - t.minX) + " wide");
        }
        com.hexhaki.piece.server.ShipwrightServer.launch(owner, (ServerLevel) level, s);
        if (!player.m_150110_().f_35937_) {
            stack.m_41774_(1);
        }
        return InteractionResultHolder.m_19090_(stack);
    }

    /** Not launched: why, said in the chat; the item kept. */
    private InteractionResultHolder<ItemStack> kept(net.minecraft.server.level.ServerPlayer player, ShipType t, ItemStack stack, String why) {
        com.hexhaki.piece.server.Say.to(player, com.hexhaki.piece.server.Say.SEA, t.name, why);
        return InteractionResultHolder.m_19100_(stack);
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
