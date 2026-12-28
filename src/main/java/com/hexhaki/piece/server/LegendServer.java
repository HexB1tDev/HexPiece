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

import com.hexhaki.piece.legend.Aura;
import com.hexhaki.piece.legend.Crest;
import com.hexhaki.piece.legend.Dread;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CLegend;
import com.hexhaki.piece.quest.Deed;
import java.util.List;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/**
 * What a player has to show for themselves (the log's Legend page): the Dread they chose and what they have beaten at each depth
 * (legend/Dread), the auras they bought and the one they wear (legend/Aura), the head effects they found and the one they wear
 * (legend/Crest). Kept with the player; the titles are the quests' own (server/Quests). What others see of it, the title, the aura and the
 * head effect, goes out with their profile (server/ProfileServer).
 */
public final class LegendServer {
    static final String KEY = "Legend";

    private LegendServer() {
    }

    static CompoundTag tag(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        if (!root.m_128441_(KEY)) {
            root.m_128365_(KEY, new CompoundTag());
        }
        return root.m_128469_(KEY);
    }

    // ---------------------------------------------------------------------------------------------------------------- the Dread

    /** The seven {@code player} has beaten once: a bit each. */
    static int first(ServerPlayer player) {
        Set<String> done = Quests.done(player);
        int out = 0;
        for (int i = 0; i < Dread.all().size(); i++) {
            out |= done.contains(Dread.all().get(i).quest()) ? 1 << i : 0;
        }
        return out;
    }

    static int[] marks(ServerPlayer player) {
        return java.util.Arrays.copyOf(tag(player).m_128465_("Beaten"), Dread.DEEPEST);
    }

    /** The deepest open to them (an operator in op mode: all of it). */
    static int open(ServerPlayer player) {
        return OpMode.on(player) ? Dread.DEEPEST : Dread.open(first(player), marks(player));
    }

    /** How deep the great foes come that {@code player} wakes. */
    public static int depth(ServerPlayer player) {
        return Math.min(Dread.clamp(tag(player).m_128451_("Depth")), open(player));
    }

    /** One of the seven beaten by {@code player} among others, woken at {@code depth}. */
    public static void beaten(ServerPlayer player, String foe, int depth) {
        if (OpMode.on(player)) {
            return; // op mode: no mark earned
        }
        int open = open(player);
        int counts = Math.min(Dread.clamp(depth), open);
        if (counts > 0) {
            tag(player).m_128385_("Beaten", Dread.mark(marks(player), Dread.place(foe), depth, open));
            for (int d = 1; d <= counts; d++) {
                Quests.post(player, Deed.KILL, "dread:" + d + ":" + foe, 1);
            }
            if (open(player) > open) {
                Say.to(player, Say.BOSS, Dread.label(open + 1), "open: three different great foes fell at " + Dread.label(open) + ". Set it on the log's Legend page (P)");
            }
        }
        if (open > 0 && !tag(player).m_128471_("DreadTold")) { // the seventh of them fell, once
            tag(player).m_128379_("DreadTold", true);
            Say.to(player, Say.BOSS, "The Dread is open", Dread.OPENED);
        }
        seek(player, depth);
        sync(player);
    }

    // ---------------------------------------------------------------------------------------------------------------- the auras

    static int bought(ServerPlayer player) {
        return OpMode.on(player) ? auras(player) : tag(player).m_128451_("Bought");
    }

    /** The skill points in them. */
    static int spent(ServerPlayer player) {
        return Aura.spent(bought(player));
    }

    /** Those open to {@code player}: a bit each. */
    static int auras(ServerPlayer player) {
        return OpMode.on(player) ? (1 << Aura.values().length) - 1 : Aura.open(Quests.done(player), bought(player));
    }

    /** The one {@code player} wears ("" none). */
    public static String worn(ServerPlayer player) {
        Aura a = Aura.of(tag(player).m_128461_("Aura"));
        return a != null && (auras(player) & a.bit()) != 0 ? a.key : "";
    }

    /** The bought ones given back (a level set lower than their price). */
    static void clear(ServerPlayer player) {
        tag(player).m_128405_("Bought", 0);
        tell(player);
    }

    // ---------------------------------------------------------------------------------------------------------------- the head effects

    /** The keys of those {@code player} has found. */
    static List<String> found(ServerPlayer player) {
        String kept = tag(player).m_128461_("Crests");
        return kept.isEmpty() ? List.of() : List.of(kept.split(","));
    }

    /** Those open to {@code player}: a bit each. */
    static int crests(ServerPlayer player) {
        return OpMode.on(player) ? (1 << Crest.values().length) - 1 : Crest.open(Quests.done(player), found(player));
    }

    /** The one {@code player} wears ("" none). */
    public static String head(ServerPlayer player) {
        Crest c = Crest.of(tag(player).m_128461_("Head"));
        return c != null && (crests(player) & c.bit()) != 0 ? c.key : "";
    }

    /**
     * A great foe beaten at {@code depth}, or a buried treasure dug up ({@code depth} below nothing): it may hold a head effect not found
     * yet, the likelier the more often it did not. The first one is put on at once; the player alone is told.
     */
    static void seek(ServerPlayer player, int depth) {
        CompoundTag tag = tag(player);
        List<String> found = found(player);
        if (OpMode.on(player) || Crest.find(found, 0.0) == null) {
            return;
        }
        int missed = tag.m_128451_("Missed");
        if (player.m_217043_().m_188500_() >= Crest.chance(depth, missed)) {
            tag.m_128405_("Missed", missed + 1);
            return;
        }
        Crest c = Crest.find(found, player.m_217043_().m_188500_());
        tag.m_128405_("Missed", 0);
        tag.m_128359_("Crests", found.isEmpty() ? c.key : String.join(",", found) + "," + c.key);
        won(player, c, "found");
    }

    /** A quest done: the aura and the head effect it wins, if any, told to the player alone. */
    static void done(ServerPlayer player, String quest) {
        for (Aura a : Aura.values()) {
            if (a.quest.equals(quest)) {
                Say.to(player, Say.Look.REALM, a.label, "an aura won, worn from the log's Legend page (P)");
            }
        }
        for (Crest c : Crest.values()) {
            if (c.quest.equals(quest)) {
                won(player, c, "won");
            }
        }
    }

    private static void won(ServerPlayer player, Crest c, String how) {
        boolean bare = head(player).isEmpty();
        if (bare) {
            tag(player).m_128359_("Head", c.key);
        }
        Say.to(player, Say.Look.REALM, c.label, "a head effect " + how + (bare ? ", on you now" : "") + " (the log's Legend page, P)");
        com.hexhaki.piece.PieceSounds.play(player, com.hexhaki.piece.progress.ProgressRules.SOUND, 0.8F, 1.4F);
        tell(player);
    }

    // ---------------------------------------------------------------------------------------------------------------- what the log asks

    /** The Legend page's presses, with the quests' own (network/C2SQuest): "dread:N", "aura:KEY" and "head:KEY" ("" none),
     * "buy:KEY"; false for others. */
    static boolean asked(ServerPlayer player, String what) {
        int cut = what.indexOf(':');
        String about = cut < 0 ? "" : what.substring(cut + 1);
        switch (cut < 0 ? "" : what.substring(0, cut)) {
            case "dread" -> {
                int depth;
                try {
                    depth = Integer.parseInt(about);
                } catch (NumberFormatException not) {
                    return true;
                }
                tag(player).m_128405_("Depth", Math.min(Dread.clamp(depth), open(player)));
                sync(player);
            }
            case "aura" -> {
                Aura a = Aura.of(about);
                if (a == null || (auras(player) & a.bit()) != 0) {
                    tag(player).m_128359_("Aura", a == null ? "" : a.key);
                }
                tell(player);
            }
            case "head" -> {
                Crest c = Crest.of(about);
                if (c == null || (crests(player) & c.bit()) != 0) {
                    tag(player).m_128359_("Head", c == null ? "" : c.key);
                }
                tell(player);
            }
            case "jewel" -> JewelServer.off(player, about);
            case "wear" -> JewelServer.wear(player, about);
            case "trove" -> TroveServer.off(player);
            case "hoard" -> TroveServer.wear(player, about);
            case "buy" -> {
                Aura a = Aura.of(about);
                if (a != null && a.sold() && (bought(player) & a.bit()) == 0 && ProgressServer.free(player) >= a.points) {
                    tag(player).m_128405_("Bought", bought(player) | a.bit());
                    tag(player).m_128359_("Aura", a.key);
                    com.hexhaki.piece.PieceSounds.play(player, com.hexhaki.piece.progress.ProgressRules.SOUND, 0.6F, 1.25F);
                }
                tell(player);
                ProgressServer.sync(player);
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    /** What {@code player} wears changed: told to them and to everyone who sees them. */
    static void tell(ServerPlayer player) {
        sync(player);
        ProfileServer.sync(player);
    }

    public static void sync(ServerPlayer player) {
        PieceNetwork.sendTo(player, new S2CLegend(depth(player), open(player), first(player), marks(player), auras(player), bought(player), worn(player),
            crests(player), head(player)));
    }
}
