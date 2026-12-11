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
package com.hexhaki.piece.treasure;

import com.hexhaki.piece.ui.TreasureMapView;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/**
 * 5.4.4 (the owner's sea exploration list, item 9: "You're gonna get a map. It's a chance ... A custom map of ours ... it's gonna signal an
 * island with an X mark, exactly where the spot that it is ... there's going to be different tiers of maps ... Common, uncommon, rare,
 * legendary, and mythical"): a treasure map of one rank (hexhaki:treasure_map_&lt;rank&gt;), the way to a chest buried under an island's X
 * holding a devil fruit of that rank (which one, the chest tells: "a randomly picked mythical devil fruit"). Found now and then in a sunk
 * ship's chests (server/TreasureServer.draw, fleet/FleetShip.provisions); a blank one (the creative tab's) is inked the first time it is
 * read at sea, for a fruit still free. Right-clicked, it opens (client/treasure/TreasureMapScreen: ui/TreasureMapView, the island, the X
 * and its reader). It keeps its island's shape (world/IslandField.held's: a client knows no seed) and its X.
 */
public final class TreasureMapItem extends Item {
    /** Its ids by rank. */
    public static final String[] IDS = {"treasure_map_common", "treasure_map_uncommon", "treasure_map_rare", "treasure_map_legendary",
        "treasure_map_mythical"};
    /** Where its chart is kept in its tag. */
    static final String TAG = "hexhaki_treasure";
    /** Its name's colour by rank (the fruits' ranks' colours). */
    static final int[] NAME = {0xFFFFFF, 0x55FF55, 0x5555FF, 0xFFAA00, 0xFF55FF};

    public final int rank;

    public TreasureMapItem(int rank) {
        super(new Item.Properties().m_41487_(1));
        this.rank = rank;
    }

    /**
     * A map of {@code rank}: its island {@code island} (IslandField.held's six), its X at (x, z), the fruit {@code key} buried there with
     * {@code token} (kept to free it if the map is lost before its chest is found: server/TreasureServer.lost; never shown).
     */
    public static ItemStack marked(int rank, double[] island, int x, int z, String key, java.util.UUID token) {
        int r = Math.max(0, Math.min(4, rank));
        ItemStack stack = new ItemStack(com.hexhaki.piece.PieceItems.TREASURE_MAPS.get(r).get(), 1);
        CompoundTag chart = new CompoundTag();
        String[] names = {"ix", "iz", "ir", "p1", "p2", "p3"};
        for (int i = 0; i < names.length; i++) {
            chart.m_128347_(names[i], i < island.length ? island[i] : 0.0);
        }
        chart.m_128405_("x", x);
        chart.m_128405_("z", z);
        chart.m_128359_("fruit", key);
        chart.m_128362_("token", token);
        CompoundTag tag = new CompoundTag();
        tag.m_128365_(TAG, chart);
        stack.m_41751_(tag);
        return stack;
    }

    /** Its chart (its rank, island and X), or null for a blank map. */
    public static TreasureMapView.Data chart(ItemStack stack) {
        if (!(stack.m_41720_() instanceof TreasureMapItem map)) {
            return null;
        }
        CompoundTag tag = stack.m_41783_();
        if (tag == null || !tag.m_128441_(TAG)) {
            return null;
        }
        CompoundTag chart = tag.m_128469_(TAG);
        double[] island = {chart.m_128459_("ix"), chart.m_128459_("iz"), chart.m_128459_("ir"), chart.m_128459_("p1"),
            chart.m_128459_("p2"), chart.m_128459_("p3")};
        if (!(island[2] > 0.0)) {
            return null;
        }
        return new TreasureMapView.Data(map.rank, island, chart.m_128451_("x"), chart.m_128451_("z"));
    }

    /** The fruit its X holds and its token ({key, token}), or null for a blank map. */
    public static Object[] buried(ItemStack stack) {
        CompoundTag tag = stack.m_41720_() instanceof TreasureMapItem ? stack.m_41783_() : null;
        if (tag == null || !tag.m_128441_(TAG)) {
            return null;
        }
        CompoundTag chart = tag.m_128469_(TAG);
        return chart.m_128403_("token") ? new Object[] {chart.m_128461_("fruit"), chart.m_128342_("token")} : null;
    }

    @Override
    public String m_5524_() {
        return "item.hexhaki." + IDS[this.rank];
    }

    /** Its name, in its rank's colour. */
    @Override
    public Component m_7626_(ItemStack stack) {
        int colour = NAME[this.rank];
        return Component.m_237115_(this.m_5671_(stack)).m_130938_(style -> style.m_178520_(colour));
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.m_237113_(com.hexhaki.piece.FruitRanks.Rank.values()[this.rank].line()));
        if (chart(stack) == null) {
            lines.add(Component.m_237113_("§7Blank: read it at sea and its ink comes up."));
        } else {
            lines.add(Component.m_237113_("§7The way to a chest buried under an island's X."));
            lines.add(Component.m_237113_("§8It holds a " + TreasureMapView.RANK_NAME[this.rank].toLowerCase(java.util.Locale.ROOT)
                + " Devil Fruit. Right-click to read it."));
        }
    }

    /** Read: its chart opens (the client); a blank one is inked first (the server), for a free fruit of its rank about its reader. */
    @Override
    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        TreasureMapView.Data chart = chart(stack);
        if (level.f_46443_) {
            if (chart != null) {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.treasure.TreasureMapScreen.open(chart));
            }
            return InteractionResultHolder.m_19092_(stack, true);
        }
        if (chart == null && level instanceof ServerLevel server) {
            ItemStack inked = com.hexhaki.piece.server.TreasureServer.draw(server, player.m_20185_(), player.m_20189_(), this.rank,
                server.m_213780_());
            if (inked == null) {
                return InteractionResultHolder.m_19092_(stack, false);
            }
            player.m_21008_(hand, inked);
            return InteractionResultHolder.m_19092_(inked, false);
        }
        return InteractionResultHolder.m_19092_(stack, false);
    }
}
