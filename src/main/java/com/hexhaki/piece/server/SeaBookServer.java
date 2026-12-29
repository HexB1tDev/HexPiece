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
package com.hexhaki.piece.server;

import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CSeaBook;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Sea Living's bookmarks, recent pages and the shopping list pinned to the HUD (6.5.6), kept with each player in this world (PlayerPersisted.HexPiece, so death keeps them): saved
 * as the book closes (network/C2SSeaBook, each page key checked: an animal's, an item's or an outfit's, at most {@link #MOST_MARKS}
 * bookmarks and {@link #MOST_RECENT} recent pages), sent back at login (network/S2CSeaBook).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class SeaBookServer {
    public static final int MOST_MARKS = 200;
    public static final int MOST_RECENT = 12;
    static final String MARKS = "SeaLivingMarks";
    static final String RECENT = "SeaLivingRecent";
    static final String PIN = "SeaLivingPin";

    private SeaBookServer() {
    }

    /** Whether {@code key} names a page of the book ("animal:", "item:" or "outfit:" and a plain id). */
    public static boolean page(String key) {
        return key != null && key.matches("(animal|item|outfit):[a-z0-9_:]{1,64}");
    }

    static List<String> clean(List<String> keys, int most) {
        LinkedHashSet<String> out = new LinkedHashSet<>();
        for (String k : keys) {
            if (page(k) && out.size() < most) {
                out.add(k);
            }
        }
        return new ArrayList<>(out);
    }

    public static void save(ServerPlayer player, List<String> marks, List<String> recent, List<String> pin) {
        CompoundTag root = ProfileServer.root(player);
        root.m_128359_(MARKS, String.join("\n", clean(marks, MOST_MARKS)));
        root.m_128359_(RECENT, String.join("\n", clean(recent, MOST_RECENT)));
        root.m_128359_(PIN, pin.isEmpty() || !pinned(pin.get(0)) ? "" : pin.get(0));
    }

    /** Whether {@code value} is a pinned shopping list: a dish's, a piece's or an outfit's page, "*" and how many (1 to 64). */
    public static boolean pinned(String value) {
        if (value == null || !value.matches("(item|outfit):[a-z0-9_:]{1,64}\\*[0-9]{1,2}")) {
            return false;
        }
        int count = Integer.parseInt(value.substring(value.indexOf('*') + 1));
        return count >= 1 && count <= 64;
    }

    static List<String> read(CompoundTag root, String key, int most) {
        String s = root.m_128461_(key);
        return s.isEmpty() ? List.of() : clean(List.of(s.split("\n")), most);
    }

    /** Set once a player has been given their Sea Living: one each, at the start of the journey. */
    static final String GIVEN = "SeaLivingGiven";

    /**
     * Every player's own Sea Living, once: as they set sail for the first time, or, for those already at sea, the next time they come
     * aboard. Whoever carries one already keeps that one.
     */
    static void give(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        if (root.m_128471_(GIVEN)) {
            return;
        }
        root.m_128379_(GIVEN, true);
        net.minecraft.world.item.Item book = com.hexhaki.piece.PieceItems.COOKBOOK.get();
        net.minecraft.world.entity.player.Inventory inv = player.m_150109_();
        for (int i = 0; i < inv.m_6643_(); i++) {
            if (inv.m_8020_(i).m_150930_(book)) {
                return;
            }
        }
        WorkshopServer.give(player, new net.minecraft.world.item.ItemStack(book));
        Say.to(player, Say.Look.NOTE, "Sea Living", "in your pack: every ship, dish and outfit, and how each is made \u00a77(right-click to read it)");
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CompoundTag root = ProfileServer.root(player);
            String pin = root.m_128461_(PIN);
            PieceNetwork.sendTo(player, new S2CSeaBook(read(root, MARKS, MOST_MARKS), read(root, RECENT, MOST_RECENT),
                pinned(pin) ? List.of(pin) : List.of()));
            if (ProfileServer.of(player).chosen()) {
                give(player);
            }
        }
    }
}
