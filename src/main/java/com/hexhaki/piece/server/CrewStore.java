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
import com.hexhaki.piece.fleet.FleetShip;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * 5.5.5: the world's crews (kept with the overworld's saved data, server/CrewServer): each crew's id, name, side, members in order of
 * joining (with their places and last known names) and banner; who is in which (one crew a player). Invitations are not saved: they
 * last {@link CrewRules#INVITE_TICKS}.
 */
public class CrewStore extends SavedData {
    /** One crew. */
    public static final class Crew {
        public final String id;
        public String name;
        public final Faction side;
        public final LinkedHashMap<UUID, CrewRules.Role> members = new LinkedHashMap<>();
        public final Map<UUID, String> names = new LinkedHashMap<>();
        /** Its banner, flown by every ship of its members' (ShipLook's flag cells; its captain's choice), or null for none yet. */
        public byte[] banner;

        Crew(String id, String name, Faction side) {
            this.id = id;
            this.name = name;
            this.side = side;
        }

        public UUID captain() {
            for (Map.Entry<UUID, CrewRules.Role> e : this.members.entrySet()) {
                if (e.getValue() == CrewRules.Role.CAPTAIN) {
                    return e.getKey();
                }
            }
            return null;
        }

        public CrewRules.Role role(UUID who) {
            return who == null ? null : this.members.get(who);
        }

        public String nameOf(UUID who) {
            return this.names.getOrDefault(who, "?");
        }
    }

    /** An invitation: to crew {@code crew}, from {@code from}, standing until {@code until} (game ticks). */
    public record Invite(String crew, String from, long until) {
    }

    static final String FILE = "hexpiece_crews";

    final Map<String, Crew> crews = new LinkedHashMap<>();
    final Map<UUID, String> memberOf = new LinkedHashMap<>();
    /** Each invited player's invitations, oldest first (by crew id). */
    final Map<UUID, LinkedHashMap<String, Invite>> invites = new LinkedHashMap<>();

    public CrewStore() {
    }

    public Crew of(UUID who) {
        String id = who == null ? null : this.memberOf.get(who);
        return id == null ? null : this.crews.get(id);
    }

    public Crew byId(String id) {
        return id == null ? null : this.crews.get(id);
    }

    /** Whether {@code a} and {@code b} are two players of one crew. */
    public boolean mates(UUID a, UUID b) {
        if (a == null || b == null || a.equals(b)) {
            return false;
        }
        String ca = this.memberOf.get(a);
        return ca != null && ca.equals(this.memberOf.get(b));
    }

    /** Every crew's name but {@code except}'s. */
    public List<String> names(Crew except) {
        List<String> out = new ArrayList<>();
        for (Crew c : this.crews.values()) {
            if (c != except) {
                out.add(c.name);
            }
        }
        return out;
    }

    public Crew found(String name, Faction side, UUID captain, String captainName) {
        Crew c = new Crew(UUID.randomUUID().toString(), name, side);
        c.members.put(captain, CrewRules.Role.CAPTAIN);
        c.names.put(captain, captainName);
        this.crews.put(c.id, c);
        this.memberOf.put(captain, c.id);
        this.invites.remove(captain);
        this.m_77762_();
        return c;
    }

    public void join(Crew c, UUID who, String name) {
        c.members.put(who, CrewRules.Role.HAND);
        c.names.put(who, name);
        this.memberOf.put(who, c.id);
        this.invites.remove(who);
        this.m_77762_();
    }

    /** {@code who} out of crew {@code c}: a captain's place goes to the successor; an empty crew is gone. */
    public void leave(Crew c, UUID who) {
        boolean captain = c.members.get(who) == CrewRules.Role.CAPTAIN;
        c.members.remove(who);
        c.names.remove(who);
        this.memberOf.remove(who);
        if (c.members.isEmpty()) {
            this.disband(c);
            return;
        }
        if (captain) {
            c.members.put(CrewRules.successor(c.members), CrewRules.Role.CAPTAIN);
        }
        this.m_77762_();
    }

    public void disband(Crew c) {
        for (UUID who : c.members.keySet()) {
            this.memberOf.remove(who);
        }
        this.crews.remove(c.id);
        for (LinkedHashMap<String, Invite> mine : this.invites.values()) {
            mine.remove(c.id);
        }
        this.m_77762_();
    }

    public void place(Crew c, UUID who, CrewRules.Role role) {
        if (role == CrewRules.Role.CAPTAIN) {
            UUID old = c.captain();
            if (old != null) {
                c.members.put(old, CrewRules.Role.OFFICER);
            }
        }
        c.members.put(who, role);
        this.m_77762_();
    }

    public void invite(UUID who, Crew c, String from, long until) {
        LinkedHashMap<String, Invite> mine = this.invites.computeIfAbsent(who, k -> new LinkedHashMap<>());
        mine.remove(c.id);
        mine.put(c.id, new Invite(c.id, from, until));
        while (mine.size() > CrewRules.INVITES_MAX) {
            Iterator<String> it = mine.keySet().iterator();
            it.next();
            it.remove();
        }
    }

    /** {@code who}'s standing invitations at {@code now} (the lapsed and the vanished crews' dropped). */
    public List<Invite> invites(UUID who, long now) {
        LinkedHashMap<String, Invite> mine = this.invites.get(who);
        if (mine == null) {
            return List.of();
        }
        mine.values().removeIf(i -> i.until() <= now || !this.crews.containsKey(i.crew()));
        if (mine.isEmpty()) {
            this.invites.remove(who);
            return List.of();
        }
        return new ArrayList<>(mine.values());
    }

    public Invite invitation(UUID who, String crew, long now) {
        for (Invite i : this.invites(who, now)) {
            if (i.crew().equals(crew)) {
                return i;
            }
        }
        return null;
    }

    public void drop(UUID who, String crew) {
        LinkedHashMap<String, Invite> mine = this.invites.get(who);
        if (mine != null) {
            mine.remove(crew);
        }
    }

    /** Whether {@code who} has a standing invitation to {@code c}. */
    public boolean invited(UUID who, Crew c, long now) {
        return this.invitation(who, c.id, now) != null;
    }

    @Override
    public CompoundTag m_7176_(CompoundTag tag) {
        tag.m_128359_("Ids", String.join(",", this.crews.keySet()));
        for (Crew c : this.crews.values()) {
            CompoundTag t = new CompoundTag();
            t.m_128359_("Name", c.name);
            t.m_128359_("Side", c.side.name());
            StringBuilder members = new StringBuilder();
            for (Map.Entry<UUID, CrewRules.Role> e : c.members.entrySet()) {
                members.append(members.length() == 0 ? "" : ",").append(e.getKey()).append(':').append(e.getValue().name()).append(':')
                    .append(c.names.getOrDefault(e.getKey(), "").replace(",", "").replace(":", ""));
            }
            t.m_128359_("Members", members.toString());
            if (c.banner != null) {
                t.m_128385_("Banner", FleetShip.packFlag(c.banner));
            }
            tag.m_128365_("Crew_" + c.id, t);
        }
        return tag;
    }

    public static CrewStore load(CompoundTag tag) {
        CrewStore store = new CrewStore();
        for (String id : tag.m_128461_("Ids").split(",")) {
            if (id.isEmpty() || !tag.m_128441_("Crew_" + id)) {
                continue;
            }
            CompoundTag t = tag.m_128469_("Crew_" + id);
            Faction side;
            try {
                side = Faction.valueOf(t.m_128461_("Side"));
            } catch (IllegalArgumentException bad) {
                side = Faction.PIRATE;
            }
            Crew c = new Crew(id, CrewRules.cleanName(t.m_128461_("Name")), side);
            for (String m : t.m_128461_("Members").split(",")) {
                String[] p = m.split(":", 3);
                if (p.length < 2) {
                    continue;
                }
                try {
                    UUID who = UUID.fromString(p[0]);
                    if (store.memberOf.containsKey(who) || c.members.size() >= CrewRules.MEMBERS_MAX) {
                        continue; // one crew a player, and never more than a crew holds
                    }
                    c.members.put(who, CrewRules.Role.byName(p[1]));
                    c.names.put(who, p.length > 2 && !p[2].isEmpty() ? p[2] : "?");
                    store.memberOf.put(who, id);
                } catch (IllegalArgumentException bad) {
                    // a malformed member is left out
                }
            }
            if (t.m_128441_("Banner")) {
                c.banner = FleetShip.unpackFlag(t.m_128465_("Banner"));
            }
            if (c.members.isEmpty()) {
                continue;
            }
            // exactly one captain: the first named one, else the successor
            UUID captain = null;
            for (Map.Entry<UUID, CrewRules.Role> e : c.members.entrySet()) {
                if (e.getValue() == CrewRules.Role.CAPTAIN) {
                    if (captain == null) {
                        captain = e.getKey();
                    } else {
                        e.setValue(CrewRules.Role.OFFICER);
                    }
                }
            }
            if (captain == null) {
                c.members.put(CrewRules.successor(c.members), CrewRules.Role.CAPTAIN);
            }
            store.crews.put(id, c);
        }
        return store;
    }
}
