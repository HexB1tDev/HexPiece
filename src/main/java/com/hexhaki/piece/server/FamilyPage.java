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

import com.hexhaki.piece.family.Homeward;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CFamily;
import com.hexhaki.piece.ui.FamilyView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

/** The Captain's Log's Family page, the server's side: who a player's family are and where (server/FamilyRoll), and what the player asks of them (server/Homefront). */
public final class FamilyPage {
    /** What the last press came to, shown for a while: by player. */
    private record Said(String words, long until) {
    }

    private static final Map<UUID, Said> SAID = WorldMemory.of(new HashMap<>());
    static final long SAYS = 160L;
    /** One player's presses that move somebody come no faster than this (ticks). */
    static final long LEAST = 4L;
    private static final Map<UUID, Long> PRESSED = WorldMemory.of(new HashMap<>());

    private FamilyPage() {
    }

    /** {@code player} pressed {@code act} (ui/FamilyView) for {@code id}; the page as it is then goes back to them. */
    public static void act(ServerPlayer player, int act, String id) {
        long now = player.m_9236_().m_46467_();
        if (act != FamilyView.REFRESH) {
            Long last = PRESSED.put(player.m_20148_(), now);
            if (last != null && now - last < LEAST && now >= last) {
                return;
            }
            String said = does(player, act, FamilyRoll.id(id), now);
            if (!said.isEmpty()) {
                SAID.put(player.m_20148_(), new Said(said, now + SAYS));
            }
        }
        PieceNetwork.sendTo(player, new S2CFamily(page(player, now)));
    }

    private static String does(ServerPlayer player, int act, UUID id, long now) {
        MinecraftServer server = player.m_284548_().m_7654_();
        if (!player.m_6084_()) {
            return "";
        }
        switch (act) {
            case FamilyView.ALL_COME -> {
                return Homefront.everyone(player, true) > 0 ? "On their way to you" : "";
            }
            case FamilyView.ALL_HOME -> {
                if (Homefront.home(player, false).home() == Homeward.Home.NONE) {
                    return Homefront.NO_HOME;
                }
                return Homefront.everyone(player, false) > 0 ? "They are on their way home" : "They are all at home already";
            }
            case FamilyView.SET -> {
                String set = Homefront.settles(player);
                return set == null ? "Not here: stand on the ground, where home should be" : set;
            }
            default -> {
            }
        }
        FamilyRoll.One one = id == null ? null : FamilyRoll.one(server, player.m_20148_(), id);
        if (one == null) {
            return "";
        }
        return switch (act) {
            case FamilyView.COME -> Homefront.calls(player, id, now) ? one.name + " is on the way to you" : "";
            case FamilyView.HOME -> Homefront.sendsFar(player, id, now);
            case FamilyView.SHOW -> Homefront.shows(player, id) ? one.name + " glows for a while: look " + whither(player, FamilyRoll.body(server, id)) : one.name + " is too far off to be shown";
            default -> "";
        };
    }

    private static String whither(ServerPlayer player, Mob mob) {
        return mob == null ? "about you" : Homeward.off(mob.m_20185_() - player.m_20185_(), mob.m_20189_() - player.m_20189_());
    }

    /** The page as it is now. */
    static FamilyView.Data page(ServerPlayer player, long now) {
        MinecraftServer server = player.m_284548_().m_7654_();
        UUID owner = player.m_20148_();
        FamilyRoll.settles(player, now);
        FamilyRoll.Clan clan = FamilyRoll.clan(server, owner);
        Set<UUID> boat = FamilyRoll.longboat(server, owner);
        List<FamilyView.Member> members = new ArrayList<>();
        for (FamilyRoll.One one : clan.people.values()) {
            members.add(member(player, one, boat.contains(one.id), server));
        }
        members.sort(java.util.Comparator.comparingInt(FamilyView.Member::kind).thenComparing(FamilyView.Member::name));
        Homefront.Place home = Homefront.home(player, false);
        String place = switch (home.home()) {
            case HOUSE -> "Where you set it";
            case BED -> "By your bed: set it where you like";
            case SHIP, BERTH -> "Aboard your ship: set it where you like";
            case NONE -> "";
        };
        if (home.home() != Homeward.Home.NONE) {
            place += ", " + off(player, home.level(), home.x(), home.z());
        }
        Said said = SAID.get(owner);
        return new FamilyView.Data(members, place, home.home() == Homeward.Home.HOUSE, FamilyRoll.seeking(owner), said != null && now < said.until() ? said.words() : "");
    }

    private static FamilyView.Member member(ServerPlayer player, FamilyRoll.One one, boolean boat, MinecraftServer server) {
        Mob body = FamilyRoll.body(server, one.id);
        int kind = switch (one.kind) {
            case PARTNER -> FamilyView.PARTNER;
            case SON -> FamilyView.SON;
            case DAUGHTER -> FamilyView.DAUGHTER;
            case FRIEND -> FamilyView.FRIEND;
        };
        boolean wed = one.kind == FamilyRoll.Kind.PARTNER && FamilyServer.family(player).m_128451_("Stage") == FamilyServer.MARRIED;
        String level = one.level;
        double x = one.x;
        double y = one.y;
        double z = one.z;
        String where;
        boolean near = false;
        boolean beside = false;
        boolean home = false;
        boolean known = true;
        if (body != null) {
            level = ShipBerths.name((ServerLevel) body.m_9236_());
            x = body.m_20185_();
            y = body.m_20186_();
            z = body.m_20189_();
            near = body.m_9236_() == player.m_9236_();
            double off = near ? Math.sqrt(body.m_20280_(player)) : 1.0e6;
            home = Homefront.athome(body, player);
            beside = off < 10.0;
            where = CarryServer.carried(body) ? "in your arms" : Homefront.away(body) ? "running home" : ShipFamily.stands(body) || Decks.aboard(body) != null
                ? "aboard " + (Decks.aboard(body) != null && !player.m_20148_().equals(Decks.aboard(body).owner) ? "a ship" : "your ship") : beside ? "by your side" : home ? "at home" : "";
            if (!beside) {
                where = (where.isEmpty() ? "" : where + ", ") + off(player, level, x, z);
            }
        } else if (boat) {
            where = "safe in the longboat, waiting for your next ship";
            known = false;
        } else if (one.where != FamilyRoll.Where.ABOUT) {
            Homefront.Place place = Homefront.home(player, FamilyRoll.aboard(one, player.m_20148_()));
            where = place.home() == Homeward.Home.NONE ? "safe, waiting for a home to come to" : place.home().place + ", " + off(player, place.level(), place.x(), place.z());
            level = place.level();
            x = place.x();
            y = place.y();
            z = place.z();
            home = known = place.home() != Homeward.Home.NONE;
        } else if (one.tag == null) {
            known = false;
            where = FamilyRoll.seeking(player.m_20148_()) ? "being looked for..." : "not seen for a while: call them to you";
        } else {
            home = Homefront.home(player, FamilyRoll.aboard(one, player.m_20148_())).near(level, x, y, z, Homeward.AT_HOME);
            where = (one.deck ? "aboard your ship, " : home ? "at home, " : "") + off(player, level, x, z);
        }
        return new FamilyView.Member(one.id.toString(), one.name, kind, wed, where, known, (int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z),
            level.equals("minecraft:overworld"), near, beside, home);
    }

    /** How far from {@code player} (x, z) of {@code level} is, in words. */
    private static String off(ServerPlayer player, String level, double x, double z) {
        return level.equals(ShipBerths.name(player.m_284548_())) ? Homeward.off(x - player.m_20185_(), z - player.m_20189_()) : Homeward.world(level);
    }
}
