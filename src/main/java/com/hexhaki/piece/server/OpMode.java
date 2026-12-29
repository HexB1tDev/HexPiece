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

import com.hexhaki.data.HakiData;
import com.hexhaki.devilfruit.data.GearData;
import com.hexhaki.devilfruit.data.GearUpgrade;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.quest.QuestBook;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Op mode ({@code /hp op}): everything HexPiece has to unlock reads as unlocked, as if it always had been, and no move costs Energy or
 * rests. Nothing is granted and nothing is announced: the player's own progress is never written while it is on, only read as complete by
 * the ones that keep it, so turning it off is all it takes to have it back exactly as it was.
 * <ul>
 * <li>Read as complete: the level and every point ({@link ProgressServer}), each Haki a Legend ({@link #LEGEND}), the fruit's moves ({@link FruitPoints}), every quest, power
 * and title ({@link Quests}, {@link HakiGates}), the blades ({@link BladeServer}), the auras and the Dread ({@link LegendServer}).</li>
 * <li>Never counted meanwhile: XP, quests, a blade's experience, a great foe's mark.</li>
 * <li>Kept as it is turned on and put back as it is turned off ({@link #KEPT}): the title and the aura worn, the Dread chosen, the Nika
 * fruit's upgrades.</li>
 * </ul>
 * The switch is the original's own (its HakiData "opMode" flag, which its cooldowns, Energy and fruits ask themselves).
 */
public final class OpMode {
    /** What the player had chosen before it was turned on (in their profile). */
    static final String KEPT = "OpKept";
    private static final String FLAG = "opMode";
    /** The original's count of the points in the Nika fruit's upgrades (GearData). */
    private static final String SPENT = "df_spent";

    /** The Legend rank of each Haki while it is on, one more than it is (none kept: {@link #LEGEND}), in the player's profile. */
    static final String RANKS = "OpLegend";
    /** The Legend rank every Haki has in op mode until /hp legend says another. */
    static final int LEGEND = 100;

    private OpMode() {
    }

    /** The points op mode reads: every attribute at its cap, every Haki at its Legend rank. */
    static int[] points(ServerPlayer player) {
        int[] out = com.hexhaki.piece.progress.ProgressRules.full();
        int[] ranks = ProfileServer.root(player).m_128465_(RANKS);
        for (com.hexhaki.piece.progress.Attribute a : com.hexhaki.piece.progress.Attribute.HAKI) {
            int kept = a.ordinal() < ranks.length ? ranks[a.ordinal()] : 0;
            out[a.ordinal()] = com.hexhaki.piece.progress.ProgressRules.ranked(a, kept > 0 ? kept - 1 : LEGEND);
        }
        return out;
    }

    /** {@code a}'s Legend rank while op mode is on. */
    static void legend(ServerPlayer player, com.hexhaki.piece.progress.Attribute a, int rank) {
        int[] ranks = java.util.Arrays.copyOf(ProfileServer.root(player).m_128465_(RANKS), com.hexhaki.piece.progress.Attribute.values().length);
        ranks[a.ordinal()] = rank + 1;
        ProfileServer.root(player).m_128385_(RANKS, ranks);
    }

    /** True while {@code player} has op mode on. */
    public static boolean on(Player player) {
        try {
            return player != null && HakiData.op(player);
        } catch (RuntimeException failure) {
            return false;
        }
    }

    /** Op mode turned on or off for {@code player}; false if it already was. */
    static boolean set(ServerPlayer player, boolean on) {
        if (on(player) == on) {
            return false;
        }
        float health = player.m_21223_() / Math.max(1.0F, player.m_21233_());
        if (on) {
            keep(player);
        }
        HakiData.flag(player, FLAG, on);
        if (on) {
            upgrades(player);
        } else {
            restore(player);
            shut(player);
        }
        ProgressServer.apply(player);
        if (player.m_6084_()) {
            player.m_21153_(Math.max(1.0F, health * player.m_21233_())); // the same share of a longer or a shorter bar
        }
        tell(player);
        return true;
    }

    /** The choices op mode opens more of, as they are now. */
    private static void keep(ServerPlayer player) {
        CompoundTag kept = new CompoundTag();
        kept.m_128359_("Title", Quests.tag(player).m_128461_("Title"));
        kept.m_128359_("Aura", LegendServer.tag(player).m_128461_("Aura"));
        kept.m_128359_("Head", LegendServer.tag(player).m_128461_("Head"));
        kept.m_128405_("Depth", LegendServer.tag(player).m_128451_("Depth"));
        for (GearUpgrade u : GearUpgrade.values()) {
            kept.m_128405_(u.nbtKey(), HakiData.root(player).m_128451_(u.nbtKey()));
        }
        kept.m_128405_(SPENT, HakiData.root(player).m_128451_(SPENT));
        ProfileServer.root(player).m_128365_(KEPT, kept);
    }

    private static void restore(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        if (!root.m_128441_(KEPT)) {
            return;
        }
        CompoundTag kept = root.m_128469_(KEPT);
        Quests.tag(player).m_128359_("Title", kept.m_128461_("Title"));
        LegendServer.tag(player).m_128359_("Aura", kept.m_128461_("Aura"));
        LegendServer.tag(player).m_128359_("Head", kept.m_128461_("Head"));
        LegendServer.tag(player).m_128405_("Depth", kept.m_128451_("Depth"));
        for (GearUpgrade u : GearUpgrade.values()) {
            HakiData.root(player).m_128405_(u.nbtKey(), kept.m_128451_(u.nbtKey()));
        }
        HakiData.root(player).m_128405_(SPENT, kept.m_128451_(SPENT));
        root.m_128473_(KEPT);
        root.m_128473_(RANKS);
    }

    /** The Nika fruit's upgrades, each at its top. */
    private static void upgrades(ServerPlayer player) {
        for (GearUpgrade u : GearUpgrade.values()) {
            HakiData.root(player).m_128405_(u.nbtKey(), u.maxRank);
        }
    }

    /** A Haki op mode alone had opened is let go of. */
    private static void shut(ServerPlayer player) {
        if (!HakiGates.open(player, QuestBook.ARMAMENT)) {
            HakiData.flag(player, "armamentOn", false);
        }
        if (!HakiGates.open(player, QuestBook.RYOU)) {
            HakiData.flag(player, "acocOn", false);
        }
        if (!HakiGates.open(player, QuestBook.OBSERVATION)) {
            ObservationServer.turn(player, false);
        }
        HakiServerController.cancelAll(player);
    }

    /** Everything that changed, told to the player's log and to everyone who sees them. */
    private static void tell(ServerPlayer player) {
        ProgressServer.sync(player);
        Quests.sync(player);
        BladeServer.sync(player);
        ProfileServer.sync(player);
        if (com.hexhaki.fruit.FruitData.owns(player)) {
            com.hexhaki.fruit.FruitServer.sync(player);
        }
        if (GearData.hasFruit(player)) {
            com.hexhaki.devilfruit.gameplay.GearServerController.sync(player);
        }
        HakiServerController.sync(player);
    }

    /** Every five seconds (ProgressServer.tick): what was kept is put back if the switch was lost without {@link #set} (a wiped Haki). */
    static void check(ServerPlayer player) {
        if (!on(player) && ProfileServer.root(player).m_128441_(KEPT)) {
            restore(player);
            shut(player);
            ProgressServer.apply(player);
            tell(player);
        }
    }
}
