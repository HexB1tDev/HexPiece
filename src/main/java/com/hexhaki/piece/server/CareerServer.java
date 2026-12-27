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

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.PieceRules;
import com.hexhaki.piece.career.CareerRules;
import com.hexhaki.piece.hexes.HexRules;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CAlert;
import com.hexhaki.piece.npc.WarlordRules.Who;
import com.hexhaki.piece.ui.AlertView;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A player's career on the sea (career/CareerRules): the deeds their rank asks for, the rank they stand at, and what comes of a new one. The
 * captains they have beaten are counted here; the warlords are those their quests have (server/Quests), the islands those whose deeds are
 * in their name (server/Realm), so a rank an island gave is gone with the island. A rank risen to is shown once and pays its purse once,
 * however often it is lost and won back.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class CareerServer {
    static final String KEY = "Career";
    /** Captains of the other side beaten; the rank last told and the highest rank paid for, each with its career's letter ({@link #P}). */
    private static final String CAPTAINS = "Captains";
    private static final String TOLD = "Told";
    private static final String PAID = "Paid";
    /** The pirates' career, the players' only one, and the Marines', which some had before. */
    private static final String P = "P";
    private static final String M = "M";

    private CareerServer() {
    }

    private static CompoundTag tag(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        if (!root.m_128441_(KEY)) {
            CompoundTag tag = new CompoundTag();
            // a name made before the ranks asked for captains keeps the ones it must have beaten
            tag.m_128405_(CAPTAINS, root.m_128454_("Renown") >= PieceRules.from(Faction.PIRATE, CareerRules.CAPTAIN_RANK) ? CareerRules.CAPTAINS : 0);
            root.m_128365_(KEY, tag);
        }
        return root.m_128469_(KEY);
    }

    /** A Marine's career made a pirate's (ProfileServer.discharge): what was told and paid of it counts as told and paid. */
    static void discharge(CompoundTag root) {
        if (!root.m_128441_(KEY)) {
            return;
        }
        CompoundTag tag = root.m_128469_(KEY);
        for (String key : new String[] {TOLD, PAID}) {
            if (tag.m_128441_(key + M)) {
                tag.m_128405_(key + P, Math.max(tag.m_128451_(key + P), tag.m_128451_(key + M)));
                tag.m_128473_(key + M);
            }
        }
    }

    /** What {@code player} has done and holds. */
    public static CareerRules.Deeds deeds(ServerPlayer player) {
        if (OpMode.on(player)) {
            return CareerRules.Deeds.ALL;
        }
        Set<String> done = Quests.done(player);
        int warlords = 0;
        for (Who who : Who.lords()) {
            warlords += done.contains("lt_warlord_" + who.key) ? 1 : 0;
        }
        return new CareerRules.Deeds(tag(player).m_128451_(CAPTAINS), warlords, Realm.count(player));
    }

    /** {@code player} beat a captain of the other side, or someone greater ({@code rank} by their side's table). */
    static void beaten(ServerPlayer player, int rank) {
        if (rank < CareerRules.COUNTS_FROM || OpMode.on(player)) {
            return;
        }
        CompoundTag tag = tag(player);
        int now = tag.m_128451_(CAPTAINS);
        if (now < CareerRules.Deeds.ALL.captains()) {
            tag.m_128405_(CAPTAINS, now + 1);
        }
        check(player);
    }

    /** {@code player}'s rank looked at again after something it may hang on: told and paid if it rose, told if it fell. */
    static void check(ServerPlayer player) {
        PieceProfile profile = ProfileServer.of(player);
        CompoundTag tag = tag(player);
        if (!profile.faction().choice() || OpMode.on(player)) {
            return;
        }
        int rank = profile.rank();
        if (!tag.m_128441_(TOLD + P)) {
            // the first look at this career: where it stands is where it starts, its purses with it
            tag.m_128405_(TOLD + P, rank);
            tag.m_128405_(PAID + P, rank);
            ProfileServer.sync(player);
            return;
        }
        int told = tag.m_128451_(TOLD + P);
        if (rank == told) {
            return;
        }
        tag.m_128405_(TOLD + P, rank);
        if (rank > told) {
            risen(player, profile, tag);
        } else {
            Say.to(player, Say.Look.BOUNTY, "", "Only a " + profile.title()
                + " again, until " + (CareerRules.needs(profile.faction(), rank + 1).stream().anyMatch(n -> n.kind() == CareerRules.Kind.ISLANDS)
                    ? "another island is yours" : "the name is earned back"));
        }
        ProfileServer.sync(player);
    }

    private static void risen(ServerPlayer player, PieceProfile profile, CompoundTag tag) {
        int rank = profile.rank();
        DialogueServer.count(player, "ranks", 1);
        long purse = 0L;
        for (int r = tag.m_128451_(PAID + P) + 1; r <= rank; r++) {
            purse += CareerRules.purse(r);
        }
        if (purse > 0L) {
            tag.m_128405_(PAID + P, rank);
            HexServer.credit(player.m_284548_().m_7654_().m_129783_(), player.m_20148_(), purse, profile.title());
        }
        PieceNetwork.sendTo(player, S2CAlert.of(AlertView.Kind.RANK, "A NAME ON THE SEA", profile.title(),
            CareerRules.word(rank), purse > 0L ? HexRules.say(purse) + " in the bank" : ""));
        if (rank >= CareerRules.YONKO) {
            String name = player.m_36316_().getName();
            for (ServerPlayer p : player.m_284548_().m_7654_().m_6846_().m_11314_()) {
                if (p != player) {
                    Say.to(p, Say.Look.BOUNTY, name, "is " + CareerRules.called(profile.faction(), rank) + " now");
                }
            }
        }
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            check(player);
        }
    }
}
