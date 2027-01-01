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
import com.hexhaki.piece.Gender;
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.PieceRules;
import com.hexhaki.piece.career.CareerRules;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2COpenCreation;
import com.hexhaki.piece.network.S2CProfile;
import com.hexhaki.piece.style.FightingStyle;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.1.1: every player's HexPiece profile ({@link PieceProfile}), kept in Forge's persisted player data (it goes with them through death),
 * sent to them in full and to everyone who sees them in part (their gender changes how they are drawn, their side and style how NPCs
 * and the menus treat them). A player who has not been through the start menu is asked to on every login until they have.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ProfileServer {
    /** Forge's persisted player data (copied over on respawn) and HexPiece's tag in it. */
    static final String PERSISTED = "PlayerPersisted";
    static final String ROOT = "HexPiece";

    private ProfileServer() {
    }

    static CompoundTag root(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (!data.m_128441_(PERSISTED)) {
            data.m_128365_(PERSISTED, new CompoundTag());
        }
        CompoundTag persisted = data.m_128469_(PERSISTED);
        if (!persisted.m_128441_(ROOT)) {
            persisted.m_128365_(ROOT, new CompoundTag());
        }
        return persisted.m_128469_(ROOT);
    }

    /** Set on a player the Marines have let go, until they have been told ({@link #loggedIn}). */
    static final String DISCHARGED = "Discharged";

    /**
     * No player is a Marine: one who sailed as one before is a pirate from now on, their honor the bounty on their head (as high as it stood,
     * published already) and their rank the pirates' beside it, its purses paid as far as the Marines had paid theirs.
     */
    static void discharge(CompoundTag root) {
        if (root.m_128451_("Faction") != Faction.MARINE.ordinal()) {
            return;
        }
        root.m_128405_("Faction", Faction.PIRATE.ordinal());
        root.m_128356_(BountyPosters.POSTED, root.m_128454_("Renown"));
        CareerServer.discharge(root);
        root.m_128379_(DISCHARGED, true);
    }

    public static PieceProfile of(ServerPlayer player) {
        CompoundTag root = root(player);
        discharge(root);
        // every plain ability's mastery is the player's Strength (100 points: the full 1000), never trained
        int combat = 10 * ProgressServer.points(player, com.hexhaki.piece.progress.Attribute.STRENGTH);
        int[] mastery = new int[FightingStyle.values().length];
        java.util.Arrays.fill(mastery, PieceRules.clampMastery(combat));
        Faction faction = Faction.byOrdinal(root.m_128451_("Faction"));
        // 4.5.2: a pirate's bounty as the world knows it: their last poster's (server/BountyPosters)
        long renown = faction == Faction.PIRATE ? BountyPosters.posted(root) : root.m_128454_("Renown");
        CareerRules.Deeds deeds = CareerServer.deeds(player);
        // 6.7.1: players fight with no style (the fists are the game's own, a sword is anyone's): a saved style is read as none
        return new PieceProfile(Gender.byOrdinal(root.m_128451_("Gender")), faction, FightingStyle.NONE,
            root.m_128471_("Chosen"), mastery, renown, CareerRules.rank(faction, renown, deeds), deeds);
    }

    /**
     * The start menu's pick: kept, the player a pirate from then on and told so, everyone who sees them told. Refused once set sail (an
     * operator can reset).
     */
    public static void create(ServerPlayer player, Gender gender) {
        CompoundTag root = root(player);
        if (root.m_128471_("Chosen")) {
            Say.to(player, Say.Look.NOTE, "", "Already at sea. \u00a77An operator can open the choice again with /hp reset.");
            return;
        }
        if (!gender.choice()) {
            PieceNetwork.sendTo(player, new S2COpenCreation(true));
            return;
        }
        root.m_128405_("Gender", gender.ordinal());
        root.m_128405_("Faction", Faction.PIRATE.ordinal());
        root.m_128405_("Style", FightingStyle.NONE.code());
        root.m_128379_("Chosen", true);
        RyouServer.ensure(player);
        hakiOn(player); // 5.5.2: Haki is on the moment the start menu is finished (no /hp haki on)
        sync(player);
        Say.to(player, Say.Look.BOUNTY, "Set sail", "a pirate, with the whole sea ahead");
        SeaBookServer.give(player);
    }

    /**
     * 5.5.2: Haki is on the moment the start menu is finished, with no command to turn it on: the original's Haki switch
     * (HakiData "enabled", once only /hp haki on) set on, and told to their client, if it was off.
     */
    static void hakiOn(ServerPlayer player) {
        if (!com.hexhaki.data.HakiData.enabled(player)) {
            com.hexhaki.data.HakiData.enabled(player, true);
            com.hexhaki.gameplay.HakiServerController.sync(player);
        }
    }

    public static void reset(ServerPlayer player) {
        StyleServer.combat(player, false); // 2.1.2: no style, no combat stance
        CompoundTag root = root(player);
        root.m_128379_("Chosen", false);
        sync(player);
        PieceNetwork.sendTo(player, new S2COpenCreation(true));
    }

    /**
     * Bounty for beating someone of the other side. It is published with the next poster (server/BountyPosters): what is earned waits for
     * it, and a new title is announced then.
     */
    public static void addRenown(ServerPlayer player, long amount, String deed) {
        PieceProfile profile = of(player);
        if (!profile.faction().choice() || amount <= 0) {
            return;
        }
        // the progression design: bounty or honor earned, in thousands (A Name on the Sea ... One Billion)
        Quests.post(player, com.hexhaki.piece.quest.Deed.RENOWN, profile.faction().name().toLowerCase(java.util.Locale.ROOT),
            (int) Math.min(Integer.MAX_VALUE, Math.max(1L, amount / 1000L)));
        CompoundTag root = root(player);
        root.m_128356_("Renown", root.m_128454_("Renown") + amount);
        BountyPosters.count(root, deed, amount);
    }

    /** {@code player}'s bounty set to {@code value} berries, published at once with its poster; returns it (0 for a drifter, who has none). */
    public static long setRenown(ServerPlayer player, long value) {
        PieceProfile profile = of(player);
        if (!profile.faction().choice()) {
            return 0L;
        }
        long after = Math.max(0L, value);
        root(player).m_128356_("Renown", after);
        root(player).m_128356_(BountyPosters.POSTED, after); // set, not earned: its poster has no deeds to name
        BountyPosters.forget(root(player));
        BountyPosters.post(player);
        return after;
    }

    static S2CProfile full(ServerPlayer player, PieceProfile profile) {
        return new S2CProfile(player.m_19879_(), profile.gender().ordinal(), profile.faction().ordinal(), profile.style().ordinal(), true,
            profile.chosen(), profile.mastery().clone(), profile.renown(), Quests.title(player), LegendServer.worn(player),
            LegendServer.head(player), JewelServer.packed(player), TroveServer.told(player), profile.rank(), profile.deeds(),
            BountyPosters.waiting(player), BountyPosters.days(player));
    }

    static S2CProfile seen(ServerPlayer player, PieceProfile profile) {
        // 4.5.1: the renown too (the title before their name is everyone's to see, as a bounty is)
        return new S2CProfile(player.m_19879_(), profile.gender().ordinal(), profile.faction().ordinal(), profile.style().ordinal(), false,
            false, new int[0], profile.renown(), Quests.title(player), LegendServer.worn(player), LegendServer.head(player), JewelServer.packed(player), TroveServer.told(player), profile.rank(),
            CareerRules.Deeds.NONE, 0L, 0);
    }

    /** The player told everything, everyone who sees them what shows. */
    public static void sync(ServerPlayer player) {
        PieceProfile profile = of(player);
        PieceNetwork.sendTo(player, full(player, profile));
        PieceNetwork.around(player, seen(player, profile));
        HakiQuick.styleChanged(player); // 3.5.9: WiFi Haki on a Swordsman's quick slots alone
        player.refreshDisplayName(); // 4.5.1: the title before their name (server/NameTitles)
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
            if (!of(player).chosen()) {
                PieceNetwork.sendTo(player, new S2COpenCreation(false));
            }
            CompoundTag root = root(player);
            if (root.m_128471_(DISCHARGED)) {
                root.m_128473_(DISCHARGED);
                Say.to(player, Say.Look.BOUNTY, "Struck from the rolls", "the Marines take back the coat and put a price on the head that wore it: "
                    + PieceRules.berries(of(player).renown()) + " \u00a77(a pirate now, every deed kept)");
            }
        }
    }

    @SubscribeEvent
    public static void respawned(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
        }
    }

    @SubscribeEvent
    public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
        }
    }

    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof ServerPlayer subject) {
            PieceNetwork.sendTo(viewer, seen(subject, of(subject)));
        }
    }
}
