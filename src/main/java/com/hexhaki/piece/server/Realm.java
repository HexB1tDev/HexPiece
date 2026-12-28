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
import com.hexhaki.piece.career.CareerRules;
import com.hexhaki.piece.cooking.Galley;
import com.hexhaki.piece.hexes.HexRules;
import com.hexhaki.piece.island.DeedRules;
import com.hexhaki.piece.island.Deeds;
import com.hexhaki.piece.island.Isle;
import com.hexhaki.piece.market.Pack;
import com.hexhaki.piece.network.C2SDeed;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CAlert;
import com.hexhaki.piece.network.S2CDeed;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.RoyalLines;
import com.hexhaki.piece.npc.SeaBonds;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.town.Town;
import com.hexhaki.piece.ui.AlertView;
import com.hexhaki.piece.world.Islands;
import com.hexhaki.piece.world.Seas;
import com.hexhaki.piece.world.VillageGround;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Islands that are someone's own (island/Deeds, kept with the world). No island is sold: the mayor of its town raises a player's flag over
 * it for a war chest (kept here until the siege is over), and once it has been held against all who come for it (server/SiegeServer) it is
 * theirs; everyone hears of it. From then on its people pay their owner tax every day of the world, into the bank; they bow,
 * greet them as their lord or lady and bring them something small once a day; no Marine and no pirate comes to it, and those about it
 * leave; and neither its owner nor their crew is ever wanted there.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Realm {
    static final String DATA = "hexhaki_deeds";
    /** How long a mayor stands by an open deed (ticks). */
    static final long HOLD = 2400L;
    /** How near its owner is greeted (blocks); the quiet between two greetings, and before the same one greets them again (ticks). */
    static final double REACH = 9.0;
    static final int GAP = 170;
    static final int MORE = 260;
    static final long AGAIN = 6000L;
    /** How far about their owner the fighters still on an island are sent away, never before anyone's eyes nearer than this. */
    static final double CLEARED = 96.0;
    static final double UNSEEN = 20.0;
    /** What the people bring: an item and how many. */
    static final Object[][] GIFTS = {{"minecraft:bread", 3}, {"minecraft:apple", 4}, {"minecraft:cooked_cod", 3}, {"minecraft:pumpkin_pie", 2},
        {"minecraft:sweet_berries", 8}, {"minecraft:honey_bottle", 1}, {"minecraft:cooked_chicken", 2}, {"minecraft:cookie", 6}};

    /** What {@code who} laid out for a flag. */
    record Chest(UUID who, long price) {
    }

    static final class Saved extends SavedData {
        Deeds deeds = new Deeds();
        /** The war chests of the sieges under way, by island. */
        final Map<Long, Chest> chests = new HashMap<>();

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            StringBuilder text = new StringBuilder();
            int n = tag.m_128451_("Pages");
            for (int i = 0; i < n; i++) {
                text.append(tag.m_128461_("Page" + i));
            }
            saved.deeds = Deeds.read(text.toString());
            int m = tag.m_128451_("Chests");
            for (int i = 0; i < m; i++) {
                UUID who = WorldEvents.uuid(tag.m_128461_("ChestOf" + i));
                if (who != null) {
                    saved.chests.put(tag.m_128454_("ChestAt" + i), new Chest(who, tag.m_128454_("ChestIn" + i)));
                }
            }
            return saved;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            String text = this.deeds.text();
            int page = 16_000;
            int n = (text.length() + page - 1) / page;
            for (int i = 0; i < n; i++) {
                tag.m_128359_("Page" + i, text.substring(i * page, Math.min(text.length(), (i + 1) * page)));
            }
            tag.m_128405_("Pages", n);
            int m = 0;
            for (Map.Entry<Long, Chest> one : this.chests.entrySet()) {
                tag.m_128356_("ChestAt" + m, one.getKey());
                tag.m_128359_("ChestOf" + m, one.getValue().who.toString());
                tag.m_128356_("ChestIn" + m, one.getValue().price);
                m++;
            }
            tag.m_128405_("Chests", m);
            return tag;
        }
    }

    /** When each owner is next greeted, and when each of their people last did. */
    private static final Map<UUID, Long> NEXT = WorldMemory.of(new HashMap<>());
    private static final Map<Integer, Long> GREETED = WorldMemory.of(new HashMap<>());

    private Realm() {
    }

    private static Saved saved(ServerLevel any) {
        return any.m_7654_().m_129783_().m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    // ------------------------------------------------------------------------------------------------------ whose it is

    /** {@code island}'s deed, or null while it is no one's. */
    public static Deeds.Deed deed(ServerLevel any, long island) {
        return saved(any).deeds.of(island);
    }

    /** The islands of {@code owner}. */
    public static List<Long> of(ServerLevel any, UUID owner) {
        return saved(any).deeds.of(owner);
    }

    /** How many islands {@code player} holds. */
    static int count(ServerPlayer player) {
        return of(player.m_284548_(), player.m_20148_()).size();
    }

    /** The deed of the island {@code body} stands on, or null. */
    private static Deeds.Deed under(LivingEntity body) {
        if (!(body.m_9236_() instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_
            || VillageGround.island(body.m_20185_(), body.m_20189_(), level.m_7328_()) == null) {
            return null;
        }
        return deed(level, Islands.id(body.m_20185_(), body.m_20189_(), level.m_7328_()));
    }

    /** Whether {@code player} stands on their own island, or on a crewmate's. */
    public static boolean lord(ServerPlayer player) {
        Deeds.Deed d = under(player);
        return d != null && (d.owner().equals(player.m_20148_())
            || CrewServer.store(((ServerLevel) player.m_9236_()).m_7654_()).mates(d.owner(), player.m_20148_()));
    }

    /** Whether {@code npc} is one of {@code player}'s own people: at home on an island of theirs, and no one of their family. */
    public static boolean king(ServerPlayer player, LivingEntity npc) {
        if (!(npc instanceof Civilian) && !(npc instanceof Child) || Kin.of(player, npc)) {
            return false;
        }
        Deeds.Deed d = under(npc);
        return d != null && d.owner().equals(player.m_20148_());
    }

    /** What {@code island}'s people pay a day, more in the farther seas. */
    public static int tax(ServerLevel any, long island) {
        return tax(any, island, false);
    }

    /** {@code whole}: as if nobody had been lost, so that a town laid waste is no cheaper to take. */
    private static int tax(ServerLevel any, long island, boolean whole) {
        Town town = Towns.town(any, island);
        int sum = 0;
        if (town != null) {
            for (Town.Home h : town.homes()) {
                sum += whole || h.lost() < 0 ? DeedRules.tax(h.trade()) : 0;
            }
        }
        double[] is = WantedServer.shape(any.m_7654_().m_129783_(), island);
        return is == null ? sum : (int) Math.round(sum * Seas.worth(Math.hypot(is[0], is[1])));
    }

    /** What a flag over {@code island} costs {@code player} (island/DeedRules.price). */
    static long price(ServerPlayer player, ServerLevel any, long island) {
        return DeedRules.price(tax(any, island, true), count(player));
    }

    // ------------------------------------------------------------------------------------------------------ the war chests

    /** {@code player}'s war chest for {@code island}, out of the bank first, kept until its siege is over; false if it is not all there. */
    static boolean chest(ServerPlayer player, ServerLevel level, long island, long price) {
        unspent(level); // one left from before the server stopped goes back first, never under this one
        if (!HexServer.draft(player, price, "A flag over " + IslandServer.name(level, island))) {
            return false;
        }
        if (!player.m_150110_().f_35937_) {
            Saved saved = saved(level);
            saved.chests.put(island, new Chest(player.m_20148_(), price));
            saved.m_77762_();
        }
        return true;
    }

    /**
     * The siege of {@code island} is over: its war chest is spent if it was {@code won}, else what is left of it goes back to the bank (all of
     * it if it was never {@code fought} out). What it held.
     */
    static long spent(ServerLevel level, long island, boolean won, boolean fought) {
        Saved saved = saved(level);
        Chest c = saved.chests.remove(island);
        if (c == null) {
            return 0L;
        }
        saved.m_77762_();
        if (!won) {
            HexServer.credit(level, c.who, fought ? DeedRules.saved(c.price) : c.price, "War chest: " + IslandServer.name(level, island));
        }
        return c.price;
    }

    /** War chests of sieges that never ended, the server having stopped in the middle of them, go back whole. */
    private static void unspent(ServerLevel level) {
        for (long island : new java.util.ArrayList<>(saved(level).chests.keySet())) {
            if (!SiegeServer.fought(island)) {
                spent(level, island, false, false);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the deed

    /** {@code mayor}'s island's deed laid out for {@code player}. */
    public static void open(ServerPlayer player, Civilian mayor) {
        if (!(player.m_9236_() instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return;
        }
        long island = Islands.id(mayor.m_20185_(), mayor.m_20189_(), level.m_7328_());
        IslandServer.known(level, island, player);
        Isle isle = IslandServer.isle(player, level, island);
        if (isle == null) {
            ShipyardServer.tell(player, "There is no island here to own");
            return;
        }
        Deeds.Deed d = deed(level, island);
        PieceNetwork.sendTo(player, new S2CDeed(mayor.m_19879_(), isle, isle.mine() ? Faction.UNSET : SiegeServer.foes(player, level, island),
            isle.mine() ? "" : SiegeServer.refused(player, level, island), of(level, player.m_20148_()).size(), d != null && isle.mine() ? d.earned() : 0L,
            isle.mine() ? 0L : price(player, level, island)));
    }

    /** {@code player}'s word over the deed. */
    public static void asked(ServerPlayer player, C2SDeed m) {
        if (!(player.m_9236_() instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_
            || !(level.m_6815_(m.mayor()) instanceof Civilian mayor) || mayor.trade() != SeaTalk.Trade.MAYOR) {
            return;
        }
        if (m.op() != C2SDeed.RAISE) {
            mayor.letGo(player);
            return;
        }
        if (!mayor.m_6084_() || !player.m_6084_() || player.m_5833_() || mayor.m_20280_(player) > Galley.REACH * Galley.REACH) {
            ShipyardServer.tell(player, "Stand by the mayor");
            return;
        }
        long island = Islands.id(mayor.m_20185_(), mayor.m_20189_(), level.m_7328_());
        Isle isle = IslandServer.isle(player, level, island);
        if (isle == null || isle.mine()) {
            open(player, mayor);
            return;
        }
        String no = SiegeServer.raise(player, level, island, mayor.m_20182_());
        if (!no.isEmpty()) {
            ShipyardServer.tell(player, no);
            open(player, mayor); // as it stands now
            return;
        }
        PieceNetwork.sendTo(player, S2CDeed.AWAY);
        mayor.letGo(player);
    }

    /** {@code island} is {@code player}'s from now on: everyone hears of it. */
    static void own(ServerPlayer player, ServerLevel level, long island, long price) {
        Saved saved = saved(level);
        int today = HexServer.day(level);
        String name = player.m_36316_().getName();
        Deeds.Deed before = saved.deeds.of(island);
        saved.deeds.put(island, new Deeds.Deed(player.m_20148_(), name, today, price, today, 0L, -1));
        saved.m_77762_();
        if (before != null && price > 0L && !before.owner().equals(player.m_20148_())) {
            HexServer.credit(level, before.owner(), DeedRules.consoled(price), "Lost: " + IslandServer.name(level, island));
            ServerPlayer lost = level.m_7654_().m_6846_().m_11259_(before.owner());
            if (lost != null) {
                Say.to(lost, Say.Look.REALM, IslandServer.name(level, island), "is lost. Half of their war chest is yours: " + HexRules.say(DeedRules.consoled(price)));
            }
        }
        DialogueServer.count(player, "isles", 1);
        IslandServer.known(level, island, player);
        String isle = IslandServer.name(level, island);
        for (ServerPlayer p : level.m_7654_().m_6846_().m_11314_()) {
            if (p != player) {
                Say.to(p, Say.Look.REALM, isle, "belongs to " + name + " now");
            }
        }
        int tax = tax(level, island);
        PieceNetwork.sendTo(player, S2CAlert.of(AlertView.Kind.OWNED, "TERRITORY CLAIMED", isle, "The whole island, shore to shore",
            tax > 0 ? HexRules.say(tax) + " of tax a day" : ""));
        IslandServer.told(level, island);
        CareerServer.check(player);
        ServerPlayer lost = before == null ? null : level.m_7654_().m_6846_().m_11259_(before.owner());
        if (lost != null && lost != player) {
            CareerServer.check(lost); // a rank an island gave goes with the island
        }
    }

    /** The mayor by the flag at ({@code x}, {@code y}, {@code z}), once the island is {@code player}'s: a bow, or a partner's own words. */
    static void hail(ServerPlayer player, ServerLevel level, double x, double y, double z) {
        for (Civilian mayor : level.m_45976_(Civilian.class, new net.minecraft.world.phys.AABB(x, y, z, x, y, z).m_82400_(SiegeServer.LOOKED + 16.0))) {
            if (mayor.trade() != SeaTalk.Trade.MAYOR || !mayor.m_6084_()) {
                continue;
            }
            if (FamilyServer.partnerOf(mayor).equals(player.m_20148_().toString())) {
                Hearts.say(mayor, player, "realm", 0L); // the player's own partner: no bow, no "my lord"
                return;
            }
            mayor.marvel(player, Gesture.BOW, level.m_46467_());
            Bubbles.say(mayor, RoyalLines.hello(level.m_213780_().m_188503_(1000), player.m_36316_().getName(), lady(player)));
            return;
        }
    }

    /** {@code /hp island claim}: the island {@code player} stands on is theirs, for nothing; false if there is none. */
    static boolean claim(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        if (level.m_46472_() != Level.f_46428_ || VillageGround.island(player.m_20185_(), player.m_20189_(), level.m_7328_()) == null) {
            return false;
        }
        own(player, level, Islands.id(player.m_20185_(), player.m_20189_(), level.m_7328_()), 0L);
        return true;
    }

    /** {@code /hp island free}: the island {@code player} stands on is no one's again; false if it was no one's. */
    static boolean free(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        long island = Islands.id(player.m_20185_(), player.m_20189_(), level.m_7328_());
        Deeds.Deed before = saved(level).deeds.of(island);
        if (level.m_46472_() != Level.f_46428_ || !saved(level).deeds.free(island)) {
            return false;
        }
        saved(level).m_77762_();
        IslandServer.told(level, island);
        ServerPlayer lost = before == null ? null : level.m_7654_().m_6846_().m_11259_(before.owner());
        if (lost != null) {
            CareerServer.check(lost);
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------------ its tax

    /** Every day of the world an owner on the server is paid what their islands owe them, straight into the bank (its statement says so). */
    private static void paid(ServerPlayer p, ServerLevel over) {
        Saved saved = saved(over);
        int today = HexServer.day(over);
        for (long island : saved.deeds.of(p.m_20148_())) {
            Deeds.Deed d = saved.deeds.of(island);
            int due = DeedRules.due(d.paid(), today);
            if (due <= 0) {
                continue;
            }
            long amount = Math.round(due * tax(over, island) * CareerRules.tribute(ProfileServer.of(p).rank()));
            saved.deeds.put(island, d.taxed(today, amount));
            saved.m_77762_();
            if (amount > 0) {
                HexServer.credit(over, p.m_20148_(), amount, "Tax: " + IslandServer.name(over, island));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ its people

    static boolean lady(ServerPlayer player) {
        return ProfileServer.of(player).gender().female();
    }

    /** How one of their people opens a talk with {@code player}, or null where their own words are better (a friend, one who is hurt). */
    static String hello(ServerPlayer player, LivingEntity npc, SeaTalk.Context c) {
        if (!(npc instanceof Civilian) || c.family().partner() || c.regard() <= SeaBonds.SOURED || !king(player, npc)) {
            return null;
        }
        return RoyalLines.hello(npc.m_217043_().m_188503_(1000), player.m_36316_().getName(), lady(player));
    }

    @SubscribeEvent
    public static void realmTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.f_19797_ % 20 != 13
            || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        if (player.f_19797_ % 100 == 13) {
            if (Activity.active(player)) {
                paid(player, level.m_7654_().m_129783_()); // (someone who has left their body standing is away: a week waits for them, no more)
            }
            unspent(level.m_7654_().m_129783_());
        }
        if (!player.m_6084_() || player.m_5833_()) {
            return;
        }
        Deeds.Deed d = under(player);
        if (d == null) {
            return;
        }
        long now = level.m_46467_();
        if (player.f_19797_ % 100 == 13) {
            clear(level, player);
        }
        if (d.owner().equals(player.m_20148_()) && now >= NEXT.getOrDefault(player.m_20148_(), 0L)) {
            greet(level, player, d, now);
        }
    }

    /** Whoever is by and has not lately bows to {@code player}, and one of them says something; the first of the day brings a gift. */
    private static void greet(ServerLevel level, ServerPlayer player, Deeds.Deed d, long now) {
        List<LivingEntity> near = PowerTalk.watching(level, player, REACH);
        near.removeIf(e -> !king(player, e) || now - GREETED.getOrDefault(e.m_19879_(), Long.MIN_VALUE / 2) < AGAIN);
        if (near.isEmpty()) {
            return;
        }
        Collections.shuffle(near);
        NEXT.put(player.m_20148_(), now + GAP + player.m_217043_().m_188503_(MORE));
        String name = player.m_36316_().getName();
        boolean lady = lady(player);
        LivingEntity first = near.get(0);
        for (int i = 0; i < Math.min(3, near.size()); i++) {
            GREETED.put(near.get(i).m_19879_(), now);
            PowerTalk.act(near.get(i), player, Gesture.BOW, now);
        }
        NpcBarks.quiet(first);
        int roll = player.m_217043_().m_188503_(1 << 20);
        int today = HexServer.day(level);
        if (first instanceof Civilian && d.gift() != today) {
            long island = Islands.id(player.m_20185_(), player.m_20189_(), level.m_7328_());
            Object[] gift = GIFTS[roll % GIFTS.length];
            Item item = Pack.item((String) gift[0]);
            if (item != null) {
                saved(level).deeds.put(island, d.gifted(today));
                saved(level).m_77762_();
                ItemStack stack = new ItemStack(item, (Integer) gift[1]);
                Bubbles.say(first, RoyalLines.gift(roll, name, lady));
                if (!player.m_150109_().m_36054_(stack)) {
                    player.m_36176_(stack, false);
                }
                return;
            }
        }
        boolean night = Math.floorMod(level.m_46468_(), 24000L) > 13000L;
        Bubbles.say(first, RoyalLines.passing(first instanceof Civilian c ? c.trade() : null, first instanceof Civilian
            ? SeaTalk.Temper.of(SeaTalk.Speaker.CIVILIAN, first.m_20148_().hashCode()) : null, night, roll, name, lady));
    }

    /** The Marines and the pirates still about on an island that is someone's own go, once no one sees them. */
    private static void clear(ServerLevel level, ServerPlayer player) {
        for (SeaFighter f : level.m_6443_(SeaFighter.class, player.m_20191_().m_82400_(CLEARED), f -> f.m_6084_() && f.free())) {
            CompoundTag data = f.getPersistentData();
            if (!f.leader().isEmpty() || data.m_128471_("HexPieceStays") || data.m_128441_(SiegeServer.FOE) || data.m_128441_(SeaShipsServer.CREW) || data.m_128441_(WorldEvents.TAG)
                || !ShipFamily.homeOf(f).isEmpty() || !FamilyServer.couple(f).m_128461_("Partner").isEmpty() || under(f) == null
                || !Arrivals.unseen(level, f.m_20185_(), f.m_20189_(), UNSEEN)) {
                continue;
            }
            f.m_146870_();
        }
    }

    /** An owner's name as it is now. */
    @SubscribeEvent
    public static void realmLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        Saved saved = saved(level);
        String name = player.m_36316_().getName();
        for (long island : saved.deeds.of(player.m_20148_())) {
            Deeds.Deed d = saved.deeds.of(island);
            if (!d.name().equals(name)) {
                saved.deeds.put(island, d.called(name));
                saved.m_77762_();
                IslandServer.told(level, island);
            }
        }
    }
}
