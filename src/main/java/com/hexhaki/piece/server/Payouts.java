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

import com.hexhaki.piece.treasure.Shares;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;

/**
 * When each player was last paid by each great thing of the world (a warlord, a vault, a relic's stone), kept with the overworld: what rests
 * for one is there for the next (treasure/Shares). A thing's name stays once it has paid, so that it is known who has had it before.
 */
final class Payouts {
    private static final String DATA = "hexpiece_payouts";

    static final class Saved extends WorldData {
        final Map<UUID, Map<String, Long>> paid = new HashMap<>();

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            for (String who : tag.m_128431_()) {
                try {
                    Map<String, Long> had = saved.paid.computeIfAbsent(UUID.fromString(who), id -> new HashMap<>());
                    CompoundTag all = tag.m_128469_(who);
                    for (String what : all.m_128431_()) {
                        had.put(what, all.m_128454_(what));
                    }
                } catch (IllegalArgumentException other) {
                    // no player's name
                }
            }
            return saved;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            this.paid.forEach((who, had) -> {
                CompoundTag all = new CompoundTag();
                had.forEach(all::m_128356_);
                tag.m_128365_(who.toString(), all);
            });
            return tag;
        }
    }

    private Payouts() {
    }

    private static ServerLevel world(ServerLevel any) {
        return any.m_7654_().m_129783_();
    }

    private static Saved saved(ServerLevel any) {
        return world(any).m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    /** Whether {@code what} has ever paid {@code who}. */
    static boolean had(ServerLevel any, UUID who, String what) {
        return saved(any).paid.getOrDefault(who, Map.of()).containsKey(what);
    }

    /** How long yet until {@code what} pays {@code who} again (ticks; 0: it does). */
    static long left(ServerLevel any, UUID who, String what) {
        return Shares.left(saved(any).paid.getOrDefault(who, Map.of()).get(what), world(any).m_46467_(), Shares.REST);
    }

    /** {@code what} pays {@code who} now. */
    static void pay(ServerLevel any, UUID who, String what) {
        Saved saved = saved(any);
        saved.paid.computeIfAbsent(who, id -> new HashMap<>()).put(what, world(any).m_46467_());
        saved.m_77762_();
    }

    /** How many things whose name begins with {@code prefix} rest for {@code who} now. */
    static int lately(ServerLevel any, UUID who, String prefix) {
        long now = world(any).m_46467_();
        int n = 0;
        for (Map.Entry<String, Long> one : saved(any).paid.getOrDefault(who, Map.of()).entrySet()) {
            n += one.getKey().startsWith(prefix) && Shares.left(one.getValue(), now, Shares.REST) > 0L ? 1 : 0;
        }
        return n;
    }

    /** When {@code what} last paid {@code who} (0: never). */
    static long at(ServerLevel any, UUID who, String what) {
        return saved(any).paid.getOrDefault(who, Map.of()).getOrDefault(what, 0L);
    }

    /** {@code what} pays {@code who} now, and never twice at one time: when that is. */
    static long mark(ServerLevel any, UUID who, String what) {
        long last = at(any, who, what);
        pay(any, who, what);
        if (at(any, who, what) == last) {
            saved(any).paid.get(who).put(what, last + 1L);
        }
        return at(any, who, what);
    }

    /** {@code what} pays everyone again from now on (an operator's word); it is still known who has had it. */
    static void again(ServerLevel any, String what) {
        Saved saved = saved(any);
        saved.paid.values().forEach(had -> had.computeIfPresent(what, (k, at) -> Long.MIN_VALUE / 2));
        saved.m_77762_();
    }
}
