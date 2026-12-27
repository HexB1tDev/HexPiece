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

import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.CivilianRules;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.town.Folk;
import com.hexhaki.piece.town.Town;
import com.hexhaki.piece.world.Islands;
import com.hexhaki.piece.world.VillageGround;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The islands' towns on the server (town/Town, kept with the world). Townsfolk who stay are written down where they live the first time
 * they are about, keep near home, and are home again if they strayed out of everyone's sight. A town of enough people gets a mayor, a
 * noble and whichever tradespeople it was built without; one who dies or moves aboard a ship is followed by another a day later. Those
 * who come never appear before anyone's eyes (server/Arrivals), always at street level by someone's door.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Towns {
    static final String DATA = "hexhaki_towns";
    /** How often a town is looked over for each player near it, and how near (blocks). */
    static final long EVERY = 200L;
    static final double ROUND = 90.0;
    /** How near a player may be to where someone moves in, unseen. */
    static final double UNSEEN = 16.0;
    static final int TRIES = 10;
    /** A resident farther from home than this is home again when no one sees. */
    static final double STRAYED = 72.0;
    /** As far as that for the mayor and the noble, who keep to their houses (and cannot open its doors from outside). */
    static final double STRAYED_POST = 14.0;

    static final class Saved extends SavedData {
        final Map<Long, Town> towns = new HashMap<>();

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            int n = tag.m_128451_("Count");
            for (int i = 0; i < n; i++) {
                Town t = Town.read(tag.m_128461_("Town" + i));
                if (t != null) {
                    saved.towns.put(tag.m_128454_("Island" + i), t);
                }
            }
            return saved;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            int i = 0;
            for (Map.Entry<Long, Town> one : this.towns.entrySet()) {
                tag.m_128356_("Island" + i, one.getKey());
                tag.m_128359_("Town" + i, one.getValue().text());
                i++;
            }
            tag.m_128405_("Count", i);
            return tag;
        }
    }

    private Towns() {
    }

    private static Saved saved(ServerLevel any) {
        return any.m_7654_().m_129783_().m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    /** The town of {@code island}, or null. */
    public static Town town(ServerLevel any, long island) {
        return saved(any).towns.get(island);
    }

    /** Whether {@code c} is a town's: it stays, is no one's partner, lives on no ship and came with no event. */
    private static boolean resident(Civilian c) {
        CompoundTag data = c.getPersistentData();
        return data.m_128471_("HexPieceStays") && ShipFamily.homeOf(c).isEmpty() && !data.m_128441_(WorldEvents.TAG)
            && FamilyServer.couple(c).m_128461_("Partner").isEmpty();
    }

    /** {@code c}'s now and then (npc/Civilian): written down where it lives, and home again if it strayed unseen. */
    public static void beat(Civilian c, ServerLevel level, long now) {
        if (level.m_46472_() != Level.f_46428_) {
            return;
        }
        if (!resident(c)) {
            if (c.wedTo().isEmpty() ? c.home() != null && !ShipFamily.homeOf(c).isEmpty() : !c.released) {
                gone(c, level, now); // gone to sea, or married: someone else takes up the trade
                c.released = true;
            }
            c.home(null);
            if (stray(c, level, now)) {
                c.m_146870_();
            }
            return;
        }
        if (c.home() == null) {
            long seed = level.m_7328_();
            for (Map.Entry<Long, Town> one : saved(level).towns.entrySet()) {
                Town.Home known = one.getValue().home(c.m_20148_());
                if (known != null && known.lost() < 0) {
                    if (one.getValue().turned(c.m_20148_(), c.townLook())) {
                        saved(level).m_77762_();
                    }
                    c.home(new int[] {known.x(), known.y(), known.z()});
                    return;
                }
            }
            if (VillageGround.island(c.m_20185_(), c.m_20189_(), seed) == null) {
                return;
            }
            Saved saved = saved(level);
            if (VillageGround.chosen(c.m_20185_(), c.m_20189_(), seed) == null && saved.towns.get(Islands.id(c.m_20185_(), c.m_20189_(), seed)) == null) {
                // no village on this island: a friend of a player's set ashore lives here alone, and founds no town
                c.home(new int[] {(int) Math.floor(c.m_20185_()), (int) Math.floor(c.m_20186_()), (int) Math.floor(c.m_20189_())});
                return;
            }
            Town.Home h = saved.towns.computeIfAbsent(Islands.id(c.m_20185_(), c.m_20189_(), seed), id -> new Town()).settle(c.m_20148_(), c.townLook(),
                (int) Math.floor(c.m_20185_()), (int) Math.floor(c.m_20186_()), (int) Math.floor(c.m_20189_()), now);
            saved.m_77762_();
            c.home(new int[] {h.x(), h.y(), h.z()});
            return;
        }
        int[] h = c.home();
        double dx = h[0] + 0.5 - c.m_20185_();
        double dz = h[2] + 0.5 - c.m_20189_();
        double strayed = c.trade() == SeaTalk.Trade.MAYOR || c.trade() == SeaTalk.Trade.NOBLE ? STRAYED_POST : STRAYED;
        if (dx * dx + dz * dz > strayed * strayed && !c.inTalk(now) && !c.running()
            && Arrivals.unseen(level, c.m_20185_(), c.m_20189_(), UNSEEN) && Arrivals.unseen(level, h[0] + 0.5, h[2] + 0.5, UNSEEN)) {
            c.m_21573_().m_26573_();
            c.m_6021_(h[0] + 0.5, h[1], h[2] + 0.5);
        }
    }

    /**
     * Whether {@code c} has no place here (npc/CivilianRules.stray: a passer-by from before, a passenger whose ship is gone, a merchant
     * after dark) and may go now: no one talks to them, holds them or sees them.
     */
    private static boolean stray(Civilian c, ServerLevel level, long now) {
        CompoundTag data = c.getPersistentData();
        boolean stays = data.m_128471_("HexPieceStays") || !ShipFamily.homeOf(c).isEmpty()
            || !FamilyServer.couple(c).m_128461_("Partner").isEmpty();
        return CivilianRules.stray(stays, data.m_128441_(SeaShipsServer.CREW), data.m_128441_(WorldEvents.TAG), village(c, level),
            c.trade() == SeaTalk.Trade.TRAVELER, level.m_46461_())
            && !c.inTalk(now) && !Hearts.out(c) && !RomanceActs.holds(c) && Arrivals.unseen(level, c.m_20185_(), c.m_20189_(), CivilianRules.GOES);
    }

    /** Whether {@code c} stands in a village: near one of its homes. */
    private static boolean village(Civilian c, ServerLevel level) {
        Town town = saved(level).towns.get(Islands.id(c.m_20185_(), c.m_20189_(), level.m_7328_()));
        if (town == null) {
            return false;
        }
        for (Town.Home h : town.homes()) {
            double dx = h.x() + 0.5 - c.m_20185_();
            double dz = h.z() + 0.5 - c.m_20189_();
            if (dx * dx + dz * dz < CivilianRules.VILLAGE * CivilianRules.VILLAGE) {
                return true;
            }
        }
        return false;
    }

    /** A new home for someone of {@code look} on {@code island} (server/TownGrowth). */
    static void open(ServerLevel level, long island, int look, int x, int y, int z) {
        Saved saved = saved(level);
        saved.towns.computeIfAbsent(island, id -> new Town()).open(look, x, y, z);
        saved.m_77762_();
    }

    /** The house of {@code island}'s mayor or noble is built: they live at (x, y, z) now, or whoever comes to be it will. */
    static void house(ServerLevel level, long island, SeaTalk.Trade trade, int x, int y, int z) {
        Saved saved = saved(level);
        Town town = saved.towns.computeIfAbsent(island, id -> new Town());
        java.util.UUID who = town.house(trade, x, y, z);
        saved.m_77762_();
        if (who == null) {
            town.open(CivilianRules.lookOf(trade, level.m_213780_().m_188503_(16)), x, y, z);
        } else if (level.m_8791_(who) instanceof Civilian c) {
            c.home(new int[] {x, y, z});
        }
    }

    /** The town of {@code island} stands, its homes are {@code people}'s (town/Town.anew); those who are about go home. */
    static void settled(ServerLevel level, long island, List<Folk.One> people, long now) {
        Saved saved = saved(level);
        Town town = saved.towns.computeIfAbsent(island, id -> new Town());
        town.anew(people);
        saved.m_77762_();
        for (Town.Home h : town.homes()) {
            if (h.lost() < 0 && level.m_8791_(h.who()) instanceof Civilian c) {
                c.home(new int[] {h.x(), h.y(), h.z()});
                if (c.following() || c.m_20159_() || Math.hypot(c.m_20185_() - h.x(), c.m_20189_() - h.z()) > ABOUT) {
                    continue; // out with somebody, or at sea: they find the way home by themselves
                }
                c.m_21573_().m_26573_();
                c.m_6021_(h.x() + 0.5, h.y(), h.z() + 0.5);
            }
        }
    }

    /** Whoever is this near to their new home stands before its door as the town does. */
    private static final double ABOUT = 180.0;

    /** How far off a player may see somebody of a new town step out of nowhere: beyond this, nobody makes out who stands there. */
    private static final double FAR_OFF = 44.0;

    /** One more of those who live in the town of {@code island} and have not been seen yet stands before their door, where nobody sees them come. */
    static void comes(ServerLevel level, long island) {
        Town town = saved(level).towns.get(island);
        Town.Home h = town == null ? null : town.fresh(level.m_213780_().m_188503_(64));
        if (h == null || !RuinServer.ready(level, h.x() >> 4, h.z() >> 4)) {
            return;
        }
        for (ServerPlayer p : level.m_6907_()) {
            if (Math.hypot(h.x() + 0.5 - p.m_20185_(), h.z() + 0.5 - p.m_20189_()) < FAR_OFF && !Arrivals.unseen(level, h.x() + 0.5, h.z() + 0.5, UNSEEN)) {
                return;
            }
        }
        Civilian made = CivilianSpawner.stand(level, h.x(), h.y(), h.z(), h.look(), true);
        if (made != null) {
            town.take(h, made.m_20148_(), h.look());
            saved(level).m_77762_();
        }
    }

    /** {@code c} is lost to its town. */
    private static void gone(Civilian c, ServerLevel level, long now) {
        Saved saved = saved(level);
        for (Town t : saved.towns.values()) {
            if (t.lose(c.m_20148_(), now)) {
                saved.m_77762_();
                return;
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void townDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Civilian c && c.m_9236_() instanceof ServerLevel level) {
            gone(c, level, level.m_46467_());
        }
    }

    @SubscribeEvent
    public static void townTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || !(player.m_9236_() instanceof ServerLevel level)
            || level.m_46472_() != Level.f_46428_ || (level.m_46467_() + player.m_19879_() * 29L) % EVERY != 0) {
            return;
        }
        long now = level.m_46467_();
        Saved saved = saved(level);
        Town town = saved.towns.get(Islands.id(player.m_20185_(), player.m_20189_(), level.m_7328_()));
        Town.Owed owed = town == null ? null : town.owed(now);
        if (owed == null) {
            return;
        }
        RandomSource random = level.m_213780_();
        int look = CivilianRules.lookOf(owed.trade(), random.m_188503_(16));
        Civilian made = null;
        if (owed.open() != null) {
            Town.Home h = owed.open();
            if (near(player, h) && Arrivals.unseen(level, h.x() + 0.5, h.z() + 0.5, UNSEEN)) {
                made = CivilianSpawner.stand(level, h.x(), h.y(), h.z(), look, true);
            }
            if (made == null) {
                made = beside(level, h, look, random);
            }
            if (made != null) {
                town.take(h, made.m_20148_(), look);
            } else {
                town.last(h);
                saved.m_77762_();
            }
        } else {
            // by the shipwright's, the cook's and the innkeeper's doors first: the square is where a town meets
            List<Town.Home> doors = new ArrayList<>(town.homes());
            doors.removeIf(h -> !near(player, h));
            doors.sort(Comparator.comparingInt(h -> h.trade() == SeaTalk.Trade.SHIPWRIGHT ? 0 : h.trade() == SeaTalk.Trade.INNKEEPER ? 1 : 2));
            for (int i = 0; i < Math.min(6, doors.size()) && made == null; i++) {
                made = beside(level, doors.get(i), look, random);
            }
            if (made != null) {
                town.settle(made.m_20148_(), look, (int) Math.floor(made.m_20185_()), (int) Math.floor(made.m_20186_()),
                    (int) Math.floor(made.m_20189_()), now);
            }
        }
        if (made != null) {
            saved.m_77762_();
        }
    }

    private static boolean near(ServerPlayer player, Town.Home h) {
        double dx = h.x() + 0.5 - player.m_20185_();
        double dz = h.z() + 0.5 - player.m_20189_();
        return dx * dx + dz * dz < ROUND * ROUND;
    }

    /** Someone dressed as {@code look} by {@code h}'s door, on the street and unseen; null if there is no such spot now. */
    private static Civilian beside(ServerLevel level, Town.Home h, int look, RandomSource random) {
        for (int i = 0; i < TRIES; i++) {
            double a = random.m_188500_() * Math.PI * 2.0;
            double r = 2.0 + random.m_188500_() * 8.0;
            double x = h.x() + 0.5 + Math.cos(a) * r;
            double z = h.z() + 0.5 + Math.sin(a) * r;
            if (!Arrivals.unseen(level, x, z, UNSEEN)) {
                continue;
            }
            int y = level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
            if (Math.abs(y - h.y()) <= 1) { // the street, never a roof or a cellar
                Civilian made = CivilianSpawner.stand(level, (int) Math.floor(x), y, (int) Math.floor(z), look, true);
                if (made != null) {
                    return made;
                }
            }
        }
        return null;
    }
}
