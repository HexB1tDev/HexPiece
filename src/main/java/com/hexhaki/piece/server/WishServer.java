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

import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.family.BabyWish;
import com.hexhaki.piece.family.Homeward;
import com.hexhaki.piece.npc.HeartTalk;
import com.hexhaki.piece.npc.SeaTalk;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/**
 * A spouse's wish for a child (family/BabyWish), kept with the player's family. server/DialogueServer has it as one more thing they may have
 * to say: they come over with it in a quiet moment, at home or aboard, and what the player answers is written here.
 */
final class WishServer {
    private static final String WISH = "Wish";

    private WishServer() {
    }

    static BabyWish.State state(ServerPlayer player) {
        CompoundTag mine = FamilyServer.family(player);
        if (!mine.m_128441_(WISH)) {
            return BabyWish.State.FRESH;
        }
        CompoundTag tag = mine.m_128469_(WISH);
        return new BabyWish.State(BabyWish.Stage.byOrdinal(tag.m_128451_("Stage")), tag.m_128454_("At"), tag.m_128451_("Asked"), tag.m_128471_("Scolded"),
            tag.m_128454_("Rests"));
    }

    static void keep(ServerPlayer player, BabyWish.State s) {
        CompoundTag tag = new CompoundTag();
        tag.m_128405_("Stage", s.stage().ordinal());
        tag.m_128356_("At", s.at());
        tag.m_128405_("Asked", s.asked());
        tag.m_128379_("Scolded", s.scolded());
        tag.m_128356_("Rests", s.rests());
        FamilyServer.family(player).m_128365_(WISH, tag);
    }

    /** The world's time, the nights slept through counted. */
    static long time(ServerPlayer player) {
        return player.m_9236_().m_46468_();
    }

    /** What of it can be spoken of now, told to a conversation ({@code facts}); nothing with anybody but the player's spouse. */
    static void facts(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, HeartTalk.Facts facts) {
        if (!c.family().married() || !(npc instanceof Mob mob)) {
            return;
        }
        BabyWish.State s = state(player);
        if (s.stage() == BabyWish.Stage.DONE) {
            return;
        }
        long now = time(player);
        s = BabyWish.now(s, now);
        boolean can = FamilyServer.canExpect(player, npc);
        boolean child = can && children(player);
        long wed = SeaTalkServer.day(player) - Hearts.since(player, "Wed");
        // (where they are is looked at last, and only with something to say there)
        BabyWish.Word word = BabyWish.due(s, now, wed, can, child, true);
        if (word != BabyWish.Word.NOTHING && (word == BabyWish.Word.LATE || home(player, mob))) {
            facts.is(word.term(), true);
        }
        facts.is(BabyWish.OPEN, BabyWish.open(s, can, child));
    }

    /** Whether {@code player} has a child that lives. */
    private static boolean children(ServerPlayer player) {
        for (FamilyRoll.One one : FamilyRoll.clan(player.m_284548_().m_7654_(), player.m_20148_()).people.values()) {
            if (one.kind == FamilyRoll.Kind.SON || one.kind == FamilyRoll.Kind.DAUGHTER) {
                return true;
            }
        }
        return false;
    }

    /** The two of them at home: on the player's own deck together, where the family lives, or by a bed for two; anywhere, for those with no home. */
    private static boolean home(ServerPlayer player, Mob spouse) {
        FleetShip ship = Decks.aboard(player);
        if (ship != null) {
            return player.m_20148_().equals(ship.owner) && Decks.aboard(spouse) == ship;
        }
        return Homefront.athome(spouse, player) || Homefront.home(player, Homefront.aboard(spouse, player.m_20148_())).home() == Homeward.Home.NONE
            || CosyServer.near(player, spouse);
    }

    /** Which word of it {@code terms} (a conversation's {@code when}) is about; nothing: another matter. */
    static BabyWish.Word word(java.util.Set<String> terms) {
        for (BabyWish.Word word : BabyWish.Word.values()) {
            if (word != BabyWish.Word.NOTHING && terms.contains(word.term())) {
                return word;
            }
        }
        return BabyWish.Word.NOTHING;
    }

    /** They speak of it. */
    static void spoken(ServerPlayer player, BabyWish.Word word) {
        long now = time(player);
        keep(player, BabyWish.spoken(BabyWish.now(state(player), now), word, now));
    }

    /** The player's answer: {@code mad}: they take the no badly, and stay cross until it is made up. */
    static void answered(ServerPlayer player, LivingEntity npc, boolean yes, boolean mad) {
        keep(player, BabyWish.answered(state(player), yes, time(player)));
        if (yes) {
            LongingServer.teach(player, "wish", "In bed together, choose \"Have a baby\"");
        } else if (mad) {
            Hearts.crosses(npc, Hearts.OVER_WISH);
        }
    }

    /** Cut short before an answer: as it was {@code before}. */
    static void unheard(ServerPlayer player, BabyWish.State before) {
        keep(player, BabyWish.unheard(before, time(player)));
    }

    /** Another partner: nothing was spoken of with them. */
    static void forget(ServerPlayer player) {
        FamilyServer.family(player).m_128473_(WISH);
    }

    /** A child is on the way: it is never asked for again. */
    static void done(ServerPlayer player) {
        keep(player, BabyWish.done(state(player)));
    }
}
