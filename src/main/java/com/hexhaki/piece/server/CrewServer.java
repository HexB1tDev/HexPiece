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
import com.hexhaki.piece.crew.CrewRules;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.ShipLook;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CCrew;
import com.hexhaki.piece.ui.CrewView;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.5.5: the crews on the server, run from the log's Crew page (network/C2SCrew), every press checked here whatever the page showed
 * (crew/CrewRules.may). The crews are kept with the world (server/CrewStore). Each member on the server is sent their crew
 * (network/S2CCrew) as they log in and on every change, and the page asks again every two seconds while open (its candidates'
 * distances).
 *
 * <p>What a crew does: crewmates never hurt one another ({@link #attacked}: a blow, a shot, a fruit's move), nor each other's ships
 * (FleetShip.damage, {@link #spares}: their blows and balls pass through them, {@link #passes}), and the Conqueror's Haki passes them
 * by (ConquerorRelease.felled); the captain's ship is the crew's official ship, where every member builds, sails, mans the guns and
 * sleeps, and on a member's own ship the crew sails and the captain and officers build ({@link #refusedAboard}, crew/CrewRules.aboard,
 * 6.0.9); anyone outside the crew may do none of it aboard, though they may fight her; every ship a member owns carries
 * the crew's name over her hull bar (FleetShip.crewName, {@link #crewName}) and, 7.1.8, flies the crew's one banner in place of her own
 * flag: its captain's to choose, on any of the crew's ships, from the hammer's Flag tab ({@link #hoist}), closed to every other member
 * ({@link #bannerRefused}). Every member may own a ship: one each, whatever the crew (server/ShipBoard.oneShipBlocked).</p>
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class CrewServer {
    /** The fewest ticks between two refreshes a player asks for. */
    static final int REFRESH_GAP = 10;
    private static final Map<UUID, Long> ASKED = WorldMemory.of(new HashMap<>());

    private CrewServer() {
    }

    public static CrewStore store(MinecraftServer server) {
        return server.m_129783_().m_8895_().m_164861_(CrewStore::load, CrewStore::new, CrewStore.FILE);
    }

    static MinecraftServer server(ServerPlayer player) {
        return ((ServerLevel) player.m_9236_()).m_7654_();
    }

    static long now(MinecraftServer server) {
        return server.m_129783_().m_46467_();
    }

    /** The crew's name of {@code owner} ("" for none). */
    public static String crewName(ServerLevel level, UUID owner) {
        if (owner == null) {
            return "";
        }
        CrewStore.Crew c = store(level.m_7654_()).of(owner);
        return c == null ? "" : c.name;
    }

    /** The player behind {@code e}: itself, or a projectile's owner (null for none). */
    static ServerPlayer player(Entity e) {
        if (e instanceof ServerPlayer p) {
            return p;
        }
        if (e instanceof Projectile shot && shot.m_19749_() instanceof ServerPlayer p) {
            return p;
        }
        return null;
    }

    /** Whether {@code a} and {@code b} are (behind) two players of one crew. */
    public static boolean mates(Entity a, Entity b) {
        ServerPlayer pa = player(a);
        ServerPlayer pb = player(b);
        return pa != null && pb != null && pa != pb && store(server(pa)).mates(pa.m_20148_(), pb.m_20148_());
    }

    /** Whether ship {@code ship} is spared a blow of {@code by}'s: the player behind it is her owner or one of her owner's crew. */
    public static boolean spares(FleetShip ship, Entity by) {
        ServerPlayer p = player(by);
        return p != null && passes(ship, p.m_20148_());
    }

    /**
     * Whether {@code ship} takes no harm of {@code who}'s: she is theirs, or her owner is one of their crew (the captain's official ship
     * and every member's own alike). Their balls pass through her; their moves stop at her hull and leave her be (fleet/Hulls). Anyone
     * else's strike her (crew/CrewRules.aboard).
     */
    public static boolean passes(FleetShip ship, UUID who) {
        if (who == null || ship.owner == null) {
            return false;
        }
        if (who.equals(ship.owner)) {
            return true;
        }
        return ship.m_9236_() instanceof ServerLevel level && store(level.m_7654_()).mates(who, ship.owner);
    }

    /**
     * 6.0.9: why {@code player} may not do {@code right} aboard {@code ship} (null: they may), by crew/CrewRules.aboard: her owner and,
     * on a crew captain's ship, every member of the crew do everything; an operator too. The sea's own ship has no owner and her own
     * rules (FleetShip.takeStation, ShipyardServer.refused).
     */
    public static String refusedAboard(ServerPlayer player, FleetShip ship, CrewRules.Right right) {
        if (ship.owner == null || player.m_20310_(2)) {
            return null;
        }
        UUID me = player.m_20148_();
        if (me.equals(ship.owner)) {
            return null;
        }
        CrewStore store = store(server(player));
        boolean mate = store.mates(me, ship.owner);
        CrewStore.Crew c = mate ? store.of(me) : null;
        CrewRules.Role mine = c == null ? null : c.role(me);
        CrewRules.Role owners = c == null ? null : c.role(ship.owner);
        return CrewRules.aboard(false, mine, owners, right) ? null : CrewRules.refusal(right, mate);
    }

    /** 6.0.9: whether {@code player} may do {@code right} aboard {@code ship} ({@link #refusedAboard}). */
    public static boolean mayAboard(ServerPlayer player, FleetShip ship, CrewRules.Right right) {
        return refusedAboard(player, ship, right) == null;
    }

    // ------------------------------------------------------------------------------------------------------ the banner

    /**
     * 7.1.8: {@code ship} marked with her owner's crew as it is now: its name over her hull bar and its banner on her (no crew, or none
     * chosen yet: her own flag). A crew with no banner yet takes the flag its captain's ship flies, once she flies one.
     */
    public static void stamp(FleetShip ship, ServerLevel level) {
        CrewStore store = store(level.m_7654_());
        CrewStore.Crew c = store.of(ship.owner);
        if (c != null && c.banner == null && !ship.natural && ship.owner.equals(c.captain()) && ShipLook.drawn(ship.flag)) {
            raise(level.m_7654_(), c, ship.flag);
        }
        ship.crewStamp(c == null ? "" : c.name, c == null ? null : c.banner);
    }

    /** {@code flag} from now on the banner of crew {@code c}: on every ship of its members' at once (one far off as she loads: {@link #stamp}). */
    private static void raise(MinecraftServer server, CrewStore.Crew c, byte[] flag) {
        c.banner = flag.clone();
        store(server).m_77762_();
        tellCrew(server, c, "a new banner, flown by every ship of the crew");
        changed(server, c.members.keySet());
    }

    /** 7.1.8: why {@code player} may not choose the flag {@code ship} flies (null: they may): crew/CrewRules.bannerRefused. */
    public static String bannerRefused(ServerPlayer player, FleetShip ship) {
        CrewStore.Crew c = store(server(player)).of(ship.owner);
        return c == null ? null : CrewRules.bannerRefused(c.name, c.role(player.m_20148_()));
    }

    /**
     * 7.1.8: {@code flag} hoisted on {@code ship} from the hammer's Flag tab: a crew's ship, by its captain ({@link #bannerRefused}): the
     * crew's banner, on all its ships; the captain's own ship keeps it as her own flag too. A ship of no crew: her own flag.
     */
    public static void hoist(ServerPlayer player, FleetShip ship, byte[] flag) {
        MinecraftServer server = server(player);
        CrewStore.Crew c = store(server).of(ship.owner);
        if (c == null || player.m_20148_().equals(ship.owner)) {
            ship.flag = flag.clone();
        }
        if (c != null && !java.util.Arrays.equals(flag, c.banner) && (c.banner != null || ShipLook.drawn(flag))) {
            raise(server, c, flag);
        }
    }

    /** What came of a press on the Crew page, written at its foot: why it could not be done, or whom it reached. */
    static void say(ServerPlayer player, String text, boolean refused) {
        if (refused) {
            ShipyardServer.refuse(player, text);
        } else {
            ShipyardServer.tell(player, text);
        }
    }

    static void chat(ServerPlayer player, String text) {
        Say.to(player, Say.Look.CREW, "", text);
    }

    static void tellCrew(MinecraftServer server, CrewStore.Crew c, String text) {
        for (UUID who : c.members.keySet()) {
            ServerPlayer p = server.m_6846_().m_11259_(who);
            if (p != null) {
                Say.to(p, Say.Look.CREW, c.name, text);
            }
        }
    }

    static UUID uuid(String text) {
        try {
            return UUID.fromString(text);
        } catch (IllegalArgumentException bad) {
            return null;
        }
    }

    static String nameOf(ServerPlayer player) {
        return player.m_36316_().getName();
    }

    static Faction side(ServerPlayer player) {
        return ProfileServer.of(player).faction();
    }

    /** A press of {@code player}'s on the Crew page (network/C2SCrew): checked, done, told. */
    public static void act(ServerPlayer player, int op, String text) {
        MinecraftServer server = server(player);
        CrewStore store = store(server);
        long now = now(server);
        UUID me = player.m_20148_();
        CrewStore.Crew c = store.of(me);
        CrewRules.Role role = c == null ? null : c.role(me);
        String why = null;
        switch (op) {
            case CrewRules.Op.REFRESH -> {
                Long last = ASKED.get(me);
                if (last != null && now - last < REFRESH_GAP && now >= last) {
                    return;
                }
                ASKED.put(me, now);
                sync(player, null);
                return;
            }
            case CrewRules.Op.FOUND -> {
                String name = CrewRules.cleanName(text);
                why = c != null ? "Already in a crew: leave it first" : CrewRules.sideProblem(side(player));
                if (why == null) {
                    why = CrewRules.nameProblem(name, store.names(null));
                }
                if (why == null) {
                    CrewStore.Crew made = store.found(name, side(player), me, nameOf(player));
                    Say.to(player, Say.Look.CREW, made.name, "founded, and in need of hands \u00a77(invite them from this page)");
                    changed(server, List.of(me));
                    return;
                }
            }
            case CrewRules.Op.RENAME -> {
                String name = CrewRules.cleanName(text);
                why = !CrewRules.may(role, CrewRules.Act.RENAME, null) ? "Only the captain renames the crew" : CrewRules.nameProblem(name, store.names(c));
                if (why == null) {
                    String old = c.name;
                    c.name = name;
                    store.m_77762_();
                    tellCrew(server, c, "the new name of the " + old);
                    changed(server, c.members.keySet());
                    return;
                }
            }
            case CrewRules.Op.INVITE -> {
                UUID whoId = uuid(text);
                ServerPlayer who = whoId == null ? null : server.m_6846_().m_11259_(whoId);
                if (!CrewRules.may(role, CrewRules.Act.INVITE, null)) {
                    why = "Only the captain and officers invite";
                } else if (c.members.size() >= CrewRules.MEMBERS_MAX) {
                    why = "The crew is full";
                } else if (who == null || who == player) {
                    why = "They are not on the server";
                } else if (store.of(whoId) != null) {
                    why = nameOf(who) + " sails with a crew already";
                } else {
                    why = CrewRules.joinProblem(c.side, side(who));
                    if (why != null) {
                        why = nameOf(who) + ": " + why.toLowerCase(java.util.Locale.ROOT);
                    }
                }
                if (why == null) {
                    store.invite(whoId, c, nameOf(player), now + CrewRules.INVITE_TICKS);
                    say(player, nameOf(who) + " is invited aboard", false);
                    Say.to(who, Say.Look.CREW, c.name, nameOf(player) + " offers a place aboard \u00a77(log P, the Crew page)");
                    sync(who, null);
                    sync(player, null);
                    return;
                }
            }
            case CrewRules.Op.ACCEPT -> {
                CrewStore.Invite invite = store.invitation(me, text, now);
                CrewStore.Crew to = invite == null ? null : store.byId(invite.crew());
                if (c != null) {
                    why = "Already in a crew: leave it first";
                } else if (to == null) {
                    why = "That invitation has lapsed";
                } else if (to.members.size() >= CrewRules.MEMBERS_MAX) {
                    why = "The " + to.name + " is full";
                } else {
                    why = CrewRules.joinProblem(to.side, side(player));
                }
                if (why == null) {
                    store.join(to, me, nameOf(player));
                    tellCrew(server, to, nameOf(player) + " joined");
                    changed(server, to.members.keySet());
                    return;
                }
                if (invite != null && to != null && to.members.size() < CrewRules.MEMBERS_MAX && c == null) {
                    store.drop(me, text); // a side that no longer fits: the invitation goes
                }
            }
            case CrewRules.Op.DECLINE -> {
                store.drop(me, text);
                sync(player, null);
                return;
            }
            case CrewRules.Op.LEAVE -> {
                if (c == null) {
                    why = "In no crew";
                } else {
                    Set<UUID> told = new LinkedHashSet<>(c.members.keySet());
                    store.leave(c, me);
                    Say.to(player, Say.Look.CREW, c.name, "left behind");
                    if (store.byId(c.id) != null) {
                        tellCrew(server, c, nameOf(player) + " left the crew."
                            + (role == CrewRules.Role.CAPTAIN ? " " + c.nameOf(c.captain()) + " is its captain now." : ""));
                    }
                    changed(server, told);
                    return;
                }
            }
            case CrewRules.Op.KICK, CrewRules.Op.PROMOTE, CrewRules.Op.DEMOTE, CrewRules.Op.CAPTAINCY -> {
                UUID whoId = uuid(text);
                CrewRules.Role theirs = c == null || whoId == null ? null : c.role(whoId);
                CrewRules.Act act = op == CrewRules.Op.KICK ? CrewRules.Act.KICK : op == CrewRules.Op.PROMOTE ? CrewRules.Act.PROMOTE
                    : op == CrewRules.Op.DEMOTE ? CrewRules.Act.DEMOTE : CrewRules.Act.CAPTAINCY;
                if (theirs == null || whoId.equals(me)) {
                    why = "Not one of this crew";
                } else if (!CrewRules.may(role, act, theirs)) {
                    why = "Only a higher rank may do that";
                }
                if (why == null) {
                    String name = c.nameOf(whoId);
                    Set<UUID> told = new LinkedHashSet<>(c.members.keySet());
                    switch (op) {
                        case CrewRules.Op.KICK -> {
                            store.leave(c, whoId);
                            tellCrew(server, c, nameOf(player) + " put " + name + " ashore");
                            ServerPlayer gone = server.m_6846_().m_11259_(whoId);
                            if (gone != null) {
                                Say.to(gone, Say.Look.CREW, c.name, nameOf(player) + " took the place aboard away");
                            }
                        }
                        case CrewRules.Op.PROMOTE -> {
                            store.place(c, whoId, CrewRules.Role.OFFICER);
                            tellCrew(server, c, name + " is an officer now");
                        }
                        case CrewRules.Op.DEMOTE -> {
                            store.place(c, whoId, CrewRules.Role.HAND);
                            tellCrew(server, c, name + " is a deckhand now");
                        }
                        default -> {
                            store.place(c, whoId, CrewRules.Role.CAPTAIN);
                            tellCrew(server, c, name + " is captain now, by " + nameOf(player) + "'s hand");
                        }
                    }
                    changed(server, told);
                    return;
                }
            }
            case CrewRules.Op.DISBAND -> {
                if (!CrewRules.may(role, CrewRules.Act.DISBAND, null)) {
                    why = "Only the captain disbands the crew";
                } else {
                    Set<UUID> told = new LinkedHashSet<>(c.members.keySet());
                    tellCrew(server, c, "disbanded by " + nameOf(player));
                    store.disband(c);
                    changed(server, told);
                    return;
                }
            }
            default -> {
                return;
            }
        }
        if (why != null) {
            say(player, why, true);
        }
        sync(player, null);
    }

    /** After a change: everyone in {@code who} on the server told their crew again, and every ship they own stamped with it. */
    static void changed(MinecraftServer server, Collection<UUID> who) {
        Set<UUID> set = new HashSet<>(who);
        for (UUID id : set) {
            ServerPlayer p = server.m_6846_().m_11259_(id);
            if (p != null) {
                sync(p, null);
            }
        }
        for (ServerLevel level : server.m_129785_()) {
            for (FleetShip ship : Decks.ships(level)) {
                if (ship.owner != null && set.contains(ship.owner)) {
                    stamp(ship, level);
                }
            }
        }
    }

    /** {@code player}'s Crew page as it is now ({@code gone}: one leaving the server, shown away), sent to them. */
    public static void sync(ServerPlayer player, UUID gone) {
        PieceNetwork.sendTo(player, new S2CCrew(page(player, gone)));
    }

    static CrewView.Data page(ServerPlayer player, UUID gone) {
        MinecraftServer server = server(player);
        CrewStore store = store(server);
        long now = now(server);
        UUID me = player.m_20148_();
        int mySide = side(player).ordinal();
        List<CrewView.Invite> invites = new ArrayList<>();
        for (CrewStore.Invite i : store.invites(me, now)) {
            CrewStore.Crew to = store.byId(i.crew());
            invites.add(new CrewView.Invite(i.crew(), to.name, i.from(), (int) Math.min(Integer.MAX_VALUE, i.until() - now)));
        }
        CrewStore.Crew c = store.of(me);
        if (c == null) {
            return new CrewView.Data(me.toString(), "", "", 0, mySide, -1, List.of(), invites, List.of(), null);
        }
        List<CrewView.Member> members = new ArrayList<>();
        for (Map.Entry<UUID, CrewRules.Role> e : c.members.entrySet()) {
            boolean online = !e.getKey().equals(gone) && server.m_6846_().m_11259_(e.getKey()) != null;
            members.add(new CrewView.Member(e.getKey().toString(), c.nameOf(e.getKey()), e.getValue().ordinal(), online));
        }
        List<CrewView.Candidate> candidates = new ArrayList<>();
        if (CrewRules.may(c.role(me), CrewRules.Act.INVITE, null) && c.members.size() < CrewRules.MEMBERS_MAX) {
            List<ServerPlayer> free = new ArrayList<>();
            for (ServerPlayer p : server.m_6846_().m_11314_()) {
                if (p != player && !p.m_20148_().equals(gone) && store.of(p.m_20148_()) == null && side(p) == c.side) {
                    free.add(p);
                }
            }
            free.sort(Comparator.comparingDouble(p -> p.m_9236_() == player.m_9236_() ? p.m_20280_(player) : Double.MAX_VALUE));
            for (int i = 0; i < free.size() && i < CrewRules.CANDIDATES_MAX; i++) {
                ServerPlayer p = free.get(i);
                int distance = p.m_9236_() == player.m_9236_() ? (int) Math.min(Integer.MAX_VALUE, Math.round(Math.sqrt(p.m_20280_(player)))) : -1;
                candidates.add(new CrewView.Candidate(p.m_20148_().toString(), nameOf(p), distance, store.invited(p.m_20148_(), c, now)));
            }
        }
        return new CrewView.Data(me.toString(), c.id, c.name, c.side.ordinal(), mySide, c.role(me).ordinal(), members, invites,
            candidates, c.banner == null ? null : c.banner.clone());
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            MinecraftServer server = server(player);
            CrewStore store = store(server);
            CrewStore.Crew c = store.of(player.m_20148_());
            if (c != null && !nameOf(player).equals(c.names.get(player.m_20148_()))) {
                c.names.put(player.m_20148_(), nameOf(player)); // their name as it is now
                store.m_77762_();
            }
            sync(player, null);
            if (c != null) {
                for (UUID id : c.members.keySet()) {
                    ServerPlayer mate = server.m_6846_().m_11259_(id);
                    if (mate != null && mate != player) {
                        sync(mate, null); // they are on now
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ASKED.remove(player.m_20148_());
            MinecraftServer server = server(player);
            CrewStore.Crew c = store(server).of(player.m_20148_());
            if (c != null) {
                for (UUID id : c.members.keySet()) {
                    ServerPlayer mate = server.m_6846_().m_11259_(id);
                    if (mate != null && mate != player) {
                        sync(mate, player.m_20148_()); // they are away now
                    }
                }
            }
        }
    }

    /** Crewmates never hurt one another: a blow, a shot or a fruit's move of one's on another is stopped. */
    @SubscribeEvent
    public static void attacked(LivingAttackEvent event) {
        if (event.getEntity() instanceof ServerPlayer target && mates(event.getSource().m_7639_(), target)) {
            event.setCanceled(true);
        }
    }
}
