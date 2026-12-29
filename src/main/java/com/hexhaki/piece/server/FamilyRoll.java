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

import com.hexhaki.piece.Guard;
import com.hexhaki.piece.family.Sought;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.CivilianRules;
import com.hexhaki.piece.npc.SeaNames;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Who a player's family are and where each of them is, saved with the world: their partner, their children and whoever lives aboard their
 * ship. Each writes themselves down now and then and whenever the part of the world they stand in is put away, so that they can always be
 * found, called and sent home (server/Homefront), wherever they are; and with it how they were, whole, so that nobody can be lost. Whoever
 * is brought back from that is a newer self ({@link #BODY}): the older one, still standing somewhere in a part of the world that was put
 * away, does not come in again.
 *
 * <p>A family from before this was written down is looked for once in the world's own files (family/Sought), on a thread of its own.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class FamilyRoll {
    static final String DATA = "hexpiece_families";
    /** On a body: which of its owner's selves it is. */
    static final String BODY = "HexPieceBody";
    /** What the game calls the part of a saved body that mods write in. */
    static final String OWN = "ForgeData";
    /** Between two times somebody is written down whole while they are about (ticks). */
    static final long WHOLE = 2400L;

    enum Kind { PARTNER, SON, DAUGHTER, FRIEND }

    /** Where they are: out in the world where they were last seen; kept with the world until their home is there; until the ship is. */
    enum Where { ABOUT, HOME, ABOARD }

    /** The family's home as the player set it. */
    record House(String level, int x, int y, int z) {
    }

    static final class One {
        final UUID id;
        String name = "";
        Kind kind = Kind.FRIEND;
        Where where = Where.ABOUT;
        String level = "";
        double x;
        double y;
        double z;
        /** Aboard a ship when last seen. */
        boolean deck;
        int body;
        /** How they were when last written down whole; null: never yet. */
        CompoundTag tag;
        private long whole = Long.MIN_VALUE / 2;

        One(UUID id) {
            this.id = id;
        }
    }

    static final class Clan {
        final Map<UUID, One> people = new LinkedHashMap<>();
        House house;
        /** The world's files were looked through for those from before. */
        boolean searched;
        /** Those who died or are nobody's any more: older selves of theirs (below this number) do not come in again. */
        final Map<UUID, Integer> gone = new HashMap<>();
    }

    static final class Saved extends WorldData {
        final Map<UUID, Clan> clans = new HashMap<>();

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            for (int i = 0; i < many(tag, "n"); i++) {
                CompoundTag c = tag.m_128469_("c" + i);
                if (!c.m_128403_("Owner")) {
                    continue; // no one's: left out
                }
                Clan clan = new Clan();
                clan.searched = c.m_128471_("Searched");
                if (c.m_128441_("House")) {
                    CompoundTag h = c.m_128469_("House");
                    clan.house = new House(h.m_128461_("Level"), h.m_128451_("X"), h.m_128451_("Y"), h.m_128451_("Z"));
                }
                for (int k = 0; k < many(c, "n"); k++) {
                    CompoundTag p = c.m_128469_("p" + k);
                    if (!p.m_128403_("Id")) {
                        continue;
                    }
                    One one = new One(p.m_128342_("Id"));
                    one.name = p.m_128461_("Name");
                    one.kind = of(Kind.values(), p.m_128451_("Kind"));
                    one.where = of(Where.values(), p.m_128451_("Where"));
                    one.level = p.m_128461_("Level");
                    one.x = p.m_128459_("X");
                    one.y = p.m_128459_("Y");
                    one.z = p.m_128459_("Z");
                    one.deck = p.m_128471_("Deck");
                    one.body = p.m_128451_("Body");
                    one.tag = p.m_128441_("Whole") ? p.m_128469_("Whole") : null;
                    clan.people.put(one.id, one);
                }
                for (int k = 0; k < many(c, "g"); k++) {
                    CompoundTag g = c.m_128469_("g" + k);
                    if (g.m_128403_("Id")) {
                        clan.gone.put(g.m_128342_("Id"), g.m_128451_("Body"));
                    }
                }
                saved.clans.put(c.m_128342_("Owner"), clan);
            }
            return saved;
        }

        private static <T> T of(T[] all, int i) {
            return all[Math.max(0, Math.min(all.length - 1, i))];
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            int n = 0;
            for (Map.Entry<UUID, Clan> e : this.clans.entrySet()) {
                Clan clan = e.getValue();
                CompoundTag c = new CompoundTag();
                c.m_128362_("Owner", e.getKey());
                c.m_128379_("Searched", clan.searched);
                if (clan.house != null) {
                    CompoundTag h = new CompoundTag();
                    h.m_128359_("Level", clan.house.level());
                    h.m_128405_("X", clan.house.x());
                    h.m_128405_("Y", clan.house.y());
                    h.m_128405_("Z", clan.house.z());
                    c.m_128365_("House", h);
                }
                int k = 0;
                for (One one : clan.people.values()) {
                    CompoundTag p = new CompoundTag();
                    p.m_128362_("Id", one.id);
                    p.m_128359_("Name", one.name);
                    p.m_128405_("Kind", one.kind.ordinal());
                    p.m_128405_("Where", one.where.ordinal());
                    p.m_128359_("Level", one.level);
                    p.m_128347_("X", one.x);
                    p.m_128347_("Y", one.y);
                    p.m_128347_("Z", one.z);
                    p.m_128379_("Deck", one.deck);
                    p.m_128405_("Body", one.body);
                    if (one.tag != null) {
                        p.m_128365_("Whole", one.tag);
                    }
                    c.m_128365_("p" + k++, p);
                }
                c.m_128405_("n", k);
                int g = 0;
                for (Map.Entry<UUID, Integer> gone : clan.gone.entrySet()) {
                    CompoundTag one = new CompoundTag();
                    one.m_128362_("Id", gone.getKey());
                    one.m_128405_("Body", gone.getValue());
                    c.m_128365_("g" + g++, one);
                }
                c.m_128405_("g", g);
                tag.m_128365_("c" + n++, c);
            }
            tag.m_128405_("n", n);
            return tag;
        }
    }

    private FamilyRoll() {
    }

    static Saved saved(MinecraftServer server) {
        return server.m_129783_().m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    static Clan clan(MinecraftServer server, UUID owner) {
        return saved(server).clans.computeIfAbsent(owner, id -> new Clan());
    }

    static void changed(MinecraftServer server) {
        saved(server).m_77762_();
    }

    // ------------------------------------------------------------------------------------------------------ whose they are

    /** The player {@code body} is family of (their partner, their child, one who lives aboard their ship); null: nobody's. */
    static UUID owner(Entity body) {
        if (!(body instanceof Mob mob) || !ShipFamily.kind(mob)) {
            return null;
        }
        String id = mob instanceof Child child ? child.parent() : FamilyServer.partnerOf(mob);
        return id(id.isEmpty() ? ShipFamily.homeOf(mob) : id);
    }

    /** {@code text} as an id; null if it is none. */
    static UUID id(String text) {
        if (text.length() != 36) {
            return null;
        }
        try {
            return UUID.fromString(text);
        } catch (IllegalArgumentException none) {
            return null;
        }
    }

    static Kind kind(Mob mob) {
        return mob instanceof Child child ? child.female() ? Kind.DAUGHTER : Kind.SON : FamilyServer.partnerOf(mob).isEmpty() ? Kind.FRIEND : Kind.PARTNER;
    }

    static String name(LivingEntity mob) {
        return mob instanceof Child child ? child.given() : FamilyServer.name(mob);
    }

    // ------------------------------------------------------------------------------------------------------ written down

    /** {@code mob} is here, now (each of them every five seconds; nothing for one who is nobody's). */
    public static void note(Mob mob, ServerLevel level, long now) {
        UUID owner = owner(mob);
        if (owner == null || !mob.m_6084_()) {
            return;
        }
        Saved saved = saved(level.m_7654_());
        Clan clan = saved.clans.computeIfAbsent(owner, id -> new Clan());
        One one = clan.people.get(mob.m_20148_());
        if (one == null) {
            for (Clan other : saved.clans.values()) {
                other.people.remove(mob.m_20148_()); // (somebody else's until now)
            }
            clan.people.put(mob.m_20148_(), one = new One(mob.m_20148_()));
        }
        if (mob.getPersistentData().m_128451_(BODY) < one.body) {
            mob.m_146870_(); // an older self that was still about as the newer one was brought back
            return;
        }
        one.name = name(mob);
        one.kind = kind(mob);
        one.where = Where.ABOUT;
        one.level = ShipBerths.name(level);
        one.x = mob.m_20185_();
        one.y = mob.m_20186_();
        one.z = mob.m_20189_();
        one.deck = ShipFamily.stands(mob);
        one.body = Math.max(one.body, mob.getPersistentData().m_128451_(BODY));
        if (one.tag == null || now - one.whole > WHOLE || now < one.whole) {
            whole(one, mob, now);
        }
        saved.m_77762_();
    }

    private static boolean whole(One one, Mob mob, long now) {
        CompoundTag tag = new CompoundTag();
        if (!mob.m_20223_(tag)) {
            return false; // (seated: another time)
        }
        one.tag = tag;
        one.whole = now;
        return true;
    }

    /** The one of UUID {@code id} in {@code owner}'s family, or null. */
    static One one(MinecraftServer server, UUID owner, UUID id) {
        Clan clan = owner == null ? null : saved(server).clans.get(owner);
        return clan == null ? null : clan.people.get(id);
    }

    /** The body of UUID {@code id}, wherever it is loaded; null: nowhere. */
    static Mob body(MinecraftServer server, UUID id) {
        for (ServerLevel level : server.m_129785_()) {
            if (level.m_8791_(id) instanceof Mob mob && mob.m_6084_() && !mob.m_213877_()) {
                return mob;
            }
        }
        return null;
    }

    /** The part of the world somebody stands in is put away: written down as they are. */
    @SubscribeEvent
    public static void putAway(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Mob mob) || !ShipFamily.kind(mob)) {
            return;
        }
        Entity.RemovalReason why = mob.m_146911_();
        UUID owner = why == null || why == Entity.RemovalReason.UNLOADED_TO_CHUNK ? owner(mob) : null;
        if (owner == null || !mob.m_6084_()) {
            return;
        }
        One one = one(level.m_7654_(), owner, mob.m_20148_());
        if (one != null) {
            one.whole = Long.MIN_VALUE / 2;
        }
        note(mob, level, level.m_46467_());
    }

    /** An older self of somebody who was brought back since does not come in again. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void comesIn(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        UUID owner = owner(event.getEntity());
        Clan clan = owner == null ? null : saved(level.m_7654_()).clans.get(owner);
        if (clan == null) {
            return;
        }
        UUID id = event.getEntity().m_20148_();
        One one = clan.people.get(id);
        if (event.getEntity().getPersistentData().m_128451_(BODY) < (one != null ? one.body : clan.gone.getOrDefault(id, 0))) {
            event.setCanceled(true);
        }
    }

    /** One who dies is written off. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void dies(LivingDeathEvent event) {
        UUID owner = event.getEntity().m_9236_() instanceof ServerLevel ? owner(event.getEntity()) : null;
        if (owner != null && event.getEntity().m_9236_() instanceof ServerLevel level) {
            Saved saved = saved(level.m_7654_());
            Clan clan = saved.clans.get(owner);
            One dead = clan == null ? null : clan.people.remove(event.getEntity().m_20148_());
            if (dead != null) {
                if (dead.body > 0) {
                    clan.gone.put(dead.id, Integer.MAX_VALUE);
                }
                saved.m_77762_();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ out of the world, and back

    /** {@code mob} taken out of the world until {@code where} is there; false if it cannot be now. */
    static boolean keeps(Mob mob, Where where, ServerLevel level, long now) {
        UUID owner = owner(mob);
        if (owner == null) {
            return false;
        }
        mob.m_8127_();
        note(mob, level, now);
        One one = one(level.m_7654_(), owner, mob.m_20148_());
        int body = one.body + 1;
        mob.getPersistentData().m_128405_(BODY, body);
        if (!whole(one, mob, now)) {
            mob.getPersistentData().m_128405_(BODY, one.body);
            return false;
        }
        one.body = body;
        one.where = where;
        changed(level.m_7654_());
        mob.m_146870_();
        return true;
    }

    /**
     * {@code one} set down at (x, y, z) of {@code level} from how they were last written down: their newest self ({@code anew}: the one before
     * may still stand somewhere). Null if there is nothing to bring back, or no room for it now.
     */
    static Mob back(One one, ServerLevel level, double x, double y, double z, boolean anew) {
        if (one.tag == null) {
            return null;
        }
        CompoundTag tag = one.tag.m_6426_();
        int body = one.body + (anew ? 1 : 0);
        CompoundTag own = tag.m_128469_(OWN);
        own.m_128405_(BODY, body);
        tag.m_128365_(OWN, own);
        if (!(EntityType.m_20642_(tag, level).orElse(null) instanceof Mob mob)) {
            return null;
        }
        mob.m_7678_(x, y, z, mob.m_146908_(), 0.0F);
        mob.m_20334_(0.0, 0.0, 0.0);
        mob.f_19789_ = 0.0F;
        if (!level.m_7967_(mob)) {
            return null;
        }
        one.body = body;
        one.where = Where.ABOUT;
        note(mob, level, level.m_46467_());
        return mob;
    }

    /**
     * {@code player}'s partner as they are remembered, when they are nowhere: the same person (their UUID is their name, their temper and
     * their voice), in clothes of their own.
     */
    static Mob anew(ServerPlayer player, One one, ServerLevel level, double x, double y, double z) {
        Civilian made = com.hexhaki.piece.PieceEntities.CIVILIAN.get().m_20615_(level);
        if (made == null || one.kind != Kind.PARTNER) {
            return null;
        }
        CompoundTag mine = FamilyServer.family(player);
        made.m_20084_(one.id);
        CompoundTag theirs = FamilyServer.couple(made);
        theirs.m_128359_("Partner", player.m_20148_().toString());
        theirs.m_128359_("PartnerName", player.m_36316_().getName());
        theirs.m_128405_("Stage", mine.m_128451_("Stage"));
        made.getPersistentData().m_128379_("HexPieceStays", true);
        made.getPersistentData().m_128405_(BODY, ++one.body);
        int seed = one.id.hashCode();
        boolean she = SeaNames.given(seed, true).equals(one.name) || !SeaNames.given(seed, false).equals(one.name) && !ProfileServer.of(player).gender().female();
        made.setup(CivilianRules.plainLook(she));
        made.m_7678_(x, y, z, player.m_146908_(), 0.0F);
        if (!level.m_7967_(made)) {
            return null;
        }
        note(made, level, level.m_46467_());
        return made;
    }

    /** Whether {@code one} lives aboard its player's ship. */
    static boolean aboard(One one, UUID owner) {
        return one.tag != null && owner.toString().equals(one.tag.m_128469_(OWN).m_128461_(ShipFamily.ABOARD));
    }

    /** {@code player}'s one of UUID {@code id}, loaded nowhere, set down at {@code at} of {@code level}; null: not now, or not at all ({@link #remembered}). */
    static Mob called(ServerPlayer player, UUID id, ServerLevel level, double[] at) {
        MinecraftServer server = level.m_7654_();
        Clan clan = clan(server, player.m_20148_());
        One one = clan.people.get(id);
        CompoundTag boat = ShipFamily.fetch(level, player.m_20148_(), id);
        if (boat != null) {
            if (one == null) {
                clan.people.put(id, one = known(new Hit(player.m_20148_(), ShipBerths.name(level), boat), id));
            }
            one.tag = boat;
            one.body = Math.max(one.body, boat.m_128469_(OWN).m_128451_(BODY));
            one.where = Where.HOME; // (theirs to bring back from now on, if it cannot be done at once)
            changed(server);
        }
        if (one == null) {
            return null;
        }
        if (one.tag == null) {
            if (!clan.searched) {
                seek(player);
                return null;
            }
            return anew(player, one, level, at[0], at[1], at[2]);
        }
        Mob mob = back(one, level, at[0], at[1], at[2], one.where == Where.ABOUT);
        ServerLevel there = mob == null && one.where == Where.ABOUT ? ShipBerths.level(server, one.level) : null;
        if (there != null) {
            there.m_6325_((int) Math.floor(one.x) >> 4, (int) Math.floor(one.z) >> 4); // still half there: looked for in their own place
        }
        return mob;
    }

    /** Whether there is anything of {@code id}'s to bring them back from. */
    static boolean remembered(MinecraftServer server, UUID owner, UUID id) {
        One one = one(server, owner, id);
        return one != null && (one.tag != null || one.kind == Kind.PARTNER);
    }

    /** {@code player}'s one of UUID {@code id}, loaded nowhere, sent home from there; what is said of it. */
    static String sent(ServerPlayer player, UUID id) {
        MinecraftServer server = player.m_284548_().m_7654_();
        UUID owner = player.m_20148_();
        One one = one(server, owner, id);
        if (one == null) {
            return "";
        }
        if (longboat(server, owner).contains(id)) {
            return one.name + " is safe in the longboat, and comes with your next ship";
        }
        if (one.where != Where.ABOUT) {
            return one.name + " is at home already";
        }
        if (one.tag == null) {
            return one.name + " has not been found yet: call them to you";
        }
        if (Homefront.home(player, aboard(one, owner)).home() == com.hexhaki.piece.family.Homeward.Home.NONE) {
            return Homefront.NO_HOME;
        }
        away(one, server, Where.HOME);
        return one.name + " is on the way home";
    }

    /** {@code one}, loaded nowhere, is out of the world from now on and at home as soon as {@code where} is there. */
    static void away(One one, MinecraftServer server, Where where) {
        CompoundTag own = one.tag.m_128469_(OWN);
        own.m_128405_(BODY, ++one.body);
        own.m_128405_(Homefront.SENT, Homefront.THERE);
        one.where = where;
        changed(server);
    }

    /** Once a second for each player: their partner is on the roll, and whoever is kept comes home as soon as home is there. */
    static void settles(ServerPlayer player, long now) {
        MinecraftServer server = player.m_284548_().m_7654_();
        UUID owner = player.m_20148_();
        Clan clan = clan(server, owner);
        String partner = FamilyServer.family(player).m_128461_("Partner");
        UUID loved = id(partner);
        if (loved != null && !clan.people.containsKey(loved)) {
            One one = new One(loved);
            one.name = FamilyServer.family(player).m_128461_("PartnerName");
            one.kind = Kind.PARTNER;
            clan.people.put(loved, one);
            changed(server);
        }
        if (!clan.searched && SEEKING.isEmpty() && player.f_19797_ > 200) {
            seek(player);
        }
        if (clan.people.isEmpty()) {
            return;
        }
        List<One> off = new ArrayList<>();
        for (One one : new ArrayList<>(clan.people.values())) {
            Mob here = body(server, one.id);
            if (one.kind == Kind.PARTNER && !one.id.equals(loved) && (here == null || !owner.equals(owner(here))) || here != null && !owner.equals(owner(here))) {
                off.add(one); // nobody of theirs any more
            } else if (here == null && one.where != Where.ABOUT) {
                settles(player, one, server);
            }
        }
        for (One one : off) {
            clan.people.remove(one.id);
            if (one.body > 0) {
                clan.gone.put(one.id, one.body);
            }
            changed(server);
        }
    }

    private static void settles(ServerPlayer player, One one, MinecraftServer server) {
        Homefront.Place home = Homefront.home(player, aboard(one, player.m_20148_()));
        ServerLevel level = home.home() == com.hexhaki.piece.family.Homeward.Home.NONE ? null : ShipBerths.level(server, home.level());
        if (level == null) {
            return;
        }
        if (home.home().ship()) {
            FleetShip ship = FamilyShip.loaded(server, player.m_20148_());
            if (ship == null || ship.m_9236_() != level || !ship.ready() || !ship.walkable()) {
                return;
            }
            double[] w = new double[3];
            double[] spot = com.hexhaki.piece.fleet.FleetServer.deckSpot(ship.type);
            ship.frame.toWorld(spot[0], spot[1], spot[2], w);
            Mob mob = back(one, level, w[0], w[1], w[2], false);
            if (mob != null) {
                ship.bringAboard(mob);
            }
            return;
        }
        if (level.m_143340_(net.minecraft.core.BlockPos.m_274561_(home.x(), home.y(), home.z()))) {
            Mob mob = back(one, level, home.x(), home.y(), home.z(), false);
            if (mob != null) {
                Homefront.settled(mob, level, home);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ those from before

    /** Something found in the world's files for {@code owner}: a body as it was saved in {@code level}; null: the search is over. */
    private record Hit(UUID owner, String level, CompoundTag body) {
    }

    private static final Set<UUID> SEEKING = WorldMemory.of(ConcurrentHashMap.newKeySet());
    private static final Queue<Hit> HITS = WorldMemory.of(new ConcurrentLinkedQueue<>());

    /** Whether {@code owner}'s family is being looked for now. */
    static boolean seeking(UUID owner) {
        return SEEKING.contains(owner);
    }

    /** The world's files looked through for {@code player}'s family, beside the game; what is found comes in by itself. */
    static void seek(ServerPlayer player) {
        MinecraftServer server = player.m_284548_().m_7654_();
        UUID owner = player.m_20148_();
        if (!SEEKING.add(owner)) {
            return;
        }
        Path root = server.m_129843_(LevelResource.f_78182_);
        Map<String, Path> places = new LinkedHashMap<>();
        for (ServerLevel level : server.m_129785_()) {
            String name = ShipBerths.name(level);
            places.put(name, folder(root, name).resolve("entities"));
        }
        String id = owner.toString();
        List<byte[]> marks = List.of(Sought.text("Partner", id), Sought.text("Parent", id), Sought.text(ShipFamily.ABOARD, id));
        Thread search = new Thread(() -> {
            for (Map.Entry<String, Path> place : places.entrySet()) {
                Sought.through(place.getValue(), marks, chunk -> reads(owner, place.getKey(), chunk), () -> !SEEKING.contains(owner));
            }
            HITS.add(new Hit(owner, "", null));
        }, "HexPiece family search");
        search.setDaemon(true);
        search.setPriority(Thread.MIN_PRIORITY);
        search.start();
    }

    /** The folder of the level called {@code name} in the world's. */
    static Path folder(Path root, String name) {
        int colon = name.indexOf(':');
        return switch (name) {
            case "minecraft:overworld" -> root;
            case "minecraft:the_nether" -> root.resolve("DIM-1");
            case "minecraft:the_end" -> root.resolve("DIM1");
            default -> root.resolve("dimensions").resolve(name.substring(0, Math.max(0, colon))).resolve(name.substring(colon + 1));
        };
    }

    private static void reads(UUID owner, String level, byte[] chunk) {
        try {
            CompoundTag tag = NbtIo.m_128928_(new DataInputStream(new ByteArrayInputStream(chunk)));
            reads(owner, level, tag.m_128437_("Entities", 10));
        } catch (IOException | RuntimeException failure) {
            Guard.failed(failure, "FamilyRoll.reads");
        }
    }

    private static void reads(UUID owner, String level, ListTag people) {
        for (int i = 0; i < people.size(); i++) {
            CompoundTag body = people.m_128728_(i);
            CompoundTag own = body.m_128469_(OWN);
            String id = owner.toString();
            if (body.m_128403_("UUID") && (id.equals(own.m_128469_(FamilyServer.COUPLE).m_128461_("Partner")) || id.equals(own.m_128469_(Child.SAVED).m_128461_("Parent"))
                || id.equals(own.m_128461_(ShipFamily.ABOARD)))) {
                HITS.add(new Hit(owner, level, body));
            }
            if (body.m_128441_("Passengers")) {
                reads(owner, level, body.m_128437_("Passengers", 10));
            }
        }
    }

    @SubscribeEvent
    public static void found(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || HITS.isEmpty() || !(event.level instanceof ServerLevel level) || level != level.m_7654_().m_129783_()) {
            return;
        }
        MinecraftServer server = level.m_7654_();
        for (Hit hit = HITS.poll(); hit != null; hit = HITS.poll()) {
            Clan clan = clan(server, hit.owner());
            if (hit.body() == null) {
                clan.searched = true;
                SEEKING.remove(hit.owner());
            } else {
                UUID id = hit.body().m_128342_("UUID");
                One known = clan.people.get(id);
                if ((known == null || known.tag == null) && !clan.gone.containsKey(id)) {
                    clan.people.put(id, known(hit, id));
                }
            }
            changed(server);
        }
    }

    /** One found in the world's files, as they were saved there. */
    private static One known(Hit hit, UUID id) {
        CompoundTag own = hit.body().m_128469_(OWN);
        One one = new One(id);
        if (own.m_128441_(Child.SAVED)) {
            CompoundTag child = own.m_128469_(Child.SAVED);
            one.name = child.m_128461_("Given");
            one.kind = Child.female(child.m_128451_("Look")) ? Kind.DAUGHTER : Kind.SON;
        } else {
            boolean partner = !own.m_128469_(FamilyServer.COUPLE).m_128461_("Partner").isEmpty();
            one.kind = partner ? Kind.PARTNER : Kind.FRIEND;
            one.name = SeaNames.given(id.hashCode(), CivilianRules.female(own.m_128469_(Civilian.SAVED).m_128451_("Look")));
        }
        ListTag at = hit.body().m_128437_("Pos", 6);
        if (at.size() == 3) {
            one.x = at.m_128772_(0);
            one.y = at.m_128772_(1);
            one.z = at.m_128772_(2);
        }
        one.level = hit.level();
        one.body = own.m_128451_(BODY);
        one.tag = hit.body();
        return one;
    }

    /** The names of those of {@code owner}'s who are kept until their next ship (server/ShipFamily), by their id. */
    static Set<UUID> longboat(MinecraftServer server, UUID owner) {
        Set<UUID> out = new java.util.HashSet<>();
        for (CompoundTag body : ShipFamily.kept(server.m_129783_()).people.getOrDefault(owner, new ArrayList<>())) {
            if (body.m_128403_("UUID")) {
                out.add(body.m_128342_("UUID"));
            }
        }
        return out;
    }

    /** The world is put away: everybody about is written down as they are. */
    @SubscribeEvent
    public static void stopping(net.minecraftforge.event.server.ServerStoppingEvent event) {
        MinecraftServer server = event.getServer();
        for (Clan clan : new ArrayList<>(saved(server).clans.values())) {
            for (One one : new ArrayList<>(clan.people.values())) {
                Mob mob = body(server, one.id);
                if (mob != null && mob.m_9236_() instanceof ServerLevel level) {
                    one.whole = Long.MIN_VALUE / 2;
                    note(mob, level, level.m_46467_());
                }
            }
        }
    }
}
