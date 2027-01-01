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
import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.boss.BossRules;
import com.hexhaki.piece.career.CareerRules;
import com.hexhaki.piece.legend.Dread;
import com.hexhaki.piece.fleet.CrateLoot;
import com.hexhaki.piece.fleet.FloatingCrate;
import com.hexhaki.piece.hexes.HexItem;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CWarlords;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaRules;
import com.hexhaki.piece.npc.Warlord;
import com.hexhaki.piece.npc.WarlordRules;
import com.hexhaki.piece.npc.WarlordRules.Who;
import com.hexhaki.piece.progress.ProgressConfig;
import com.hexhaki.piece.quest.Deed;
import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.treasure.Shares;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.treasure.TreasureBlades;
import com.hexhaki.piece.world.Islands;
import com.hexhaki.piece.world.OlderLand;
import com.hexhaki.piece.world.Strongholds;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The warlords in their strongholds (npc/Warlord, npc/WarlordRules, world/Strongholds). As a player comes near a stronghold its warlord
 * stands at the middle of his ground and his guards before his gate; beaten, he leaves a chest with the blade he guarded, pays everyone who
 * fought him, and is gone {@link WarlordRules#BACK} ticks. He comes back once no one is near his ground. The strongholds are marked on
 * everyone's map, with how long the beaten are away yet (network/S2CWarlords to island/Chart). Their walls are not broken nor built on by
 * players at the game: whoever comes finds them whole.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class WarlordServer {
    static final String DATA = "hexhaki_warlords";
    /** How near a player brings a warlord to his place (blocks): well before he is seen. */
    static final double NEAR = 120.0;
    /** How far round a stronghold's middle no land may be older than it (blocks): its walls, its ground and a little of the way up. */
    static final double LAND = 96.0;
    /** The guards before the gate: right of the middle and ahead of it as the stronghold is drawn (its gate north), and how near an
     *  intruder is before they fight. */
    static final int[][] POSTS = {{-7, -34}, {7, -34}, {-11, -39}, {11, -39}, {-5, -43}, {5, -43}};
    static final double POST_SEES = 20.0;
    /** Whose guard a fighter is (its saved data). */
    static final String GUARD = "HexPieceGuard";
    /** How often in a player's time they are told that the walls hold (ticks). */
    static final long TOLD = 600L;

    private static final Map<Strongholds.Keep, Warlord> HERE = WorldMemory.of(new EnumMap<>(Strongholds.Keep.class));
    /** Those back only once everyone has left their ground, and where no warlord can stand (an old world's town, an owned island). */
    private static final Set<Strongholds.Keep> WAITING = WorldMemory.of(EnumSet.noneOf(Strongholds.Keep.class));
    private static final Map<UUID, Long> WARNED = WorldMemory.of(new java.util.HashMap<>());

    private WarlordServer() {
    }

    /**
     * What is kept with the world: when each is back, whose guards are posted, where each stronghold's floor lies; which stand where an
     * older version had them because people have found them there, which were left behind there by their lords, and the islands whose land
     * is older than the strongholds (Strongholds.settle).
     */
    static final class Saved extends WorldData {
        final Map<Strongholds.Keep, Long> back = new EnumMap<>(Strongholds.Keep.class);
        final Map<Strongholds.Keep, Integer> floor = new EnumMap<>(Strongholds.Keep.class);
        final Set<Strongholds.Keep> posted = EnumSet.noneOf(Strongholds.Keep.class);
        /** Those that stood as in Strongholds.FIRST while the rest had moved out (a world of Strongholds.GROWN). */
        final Set<Strongholds.Keep> first = EnumSet.noneOf(Strongholds.Keep.class);
        /** Where the found ones stand: the chunk each starts in and its island's cell. */
        final Map<Strongholds.Keep, long[]> found = new EnumMap<>(Strongholds.Keep.class);
        /** Where those left behind stand empty, and where the floor of each lies. */
        final Map<Strongholds.Keep, long[]> left = new EnumMap<>(Strongholds.Keep.class);
        final Map<Strongholds.Keep, Integer> leftFloor = new EnumMap<>(Strongholds.Keep.class);
        final Set<Long> barred = new java.util.TreeSet<>();
        /** Which strongholds' places the world was last kept with (Strongholds.NOW's); none yet: 0. */
        int era;

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            saved.era = tag.m_128441_("Seas") ? tag.m_128451_("Seas") : Strongholds.FIRST;
            for (Strongholds.Keep keep : Strongholds.Keep.values()) {
                if (tag.m_128441_("Back_" + keep.key)) {
                    saved.back.put(keep, tag.m_128454_("Back_" + keep.key));
                }
                if (tag.m_128441_("Floor_" + keep.key)) {
                    saved.floor.put(keep, tag.m_128451_("Floor_" + keep.key));
                }
                if (tag.m_128471_("Posted_" + keep.key)) {
                    saved.posted.add(keep);
                }
                if (tag.m_128471_("Stay_" + keep.key)) {
                    saved.first.add(keep);
                }
                stood(tag, "Found", keep, saved.found);
                stood(tag, "Left", keep, saved.left);
                if (tag.m_128441_("LeftFloor_" + keep.key)) {
                    saved.leftFloor.put(keep, tag.m_128451_("LeftFloor_" + keep.key));
                }
            }
            for (int n = 0; tag.m_128441_("Barred_" + n); n++) {
                saved.barred.add(tag.m_128454_("Barred_" + n));
            }
            return saved;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            this.back.forEach((keep, at) -> tag.m_128356_("Back_" + keep.key, at));
            this.floor.forEach((keep, y) -> tag.m_128405_("Floor_" + keep.key, y));
            this.posted.forEach(keep -> tag.m_128379_("Posted_" + keep.key, true));
            tag.m_128405_("Seas", this.era);
            this.first.forEach(keep -> tag.m_128379_("Stay_" + keep.key, true));
            keep(tag, "Found", this.found);
            keep(tag, "Left", this.left);
            this.leftFloor.forEach((keep, y) -> tag.m_128405_("LeftFloor_" + keep.key, y));
            int n = 0;
            for (long island : this.barred) {
                tag.m_128356_("Barred_" + n++, island);
            }
            return tag;
        }

        private static void stood(CompoundTag tag, String as, Strongholds.Keep keep, Map<Strongholds.Keep, long[]> into) {
            if (tag.m_128441_(as + "X_" + keep.key)) {
                into.put(keep, new long[] {tag.m_128451_(as + "X_" + keep.key), tag.m_128451_(as + "Z_" + keep.key),
                    tag.m_128454_(as + "I_" + keep.key), tag.m_128454_(as + "J_" + keep.key)});
            }
        }

        private static void keep(CompoundTag tag, String as, Map<Strongholds.Keep, long[]> which) {
            which.forEach((keep, at) -> {
                tag.m_128405_(as + "X_" + keep.key, (int) at[0]);
                tag.m_128405_(as + "Z_" + keep.key, (int) at[1]);
                tag.m_128356_(as + "I_" + keep.key, at[2]);
                tag.m_128356_(as + "J_" + keep.key, at[3]);
            });
        }

        /**
         * The strongholds given their places in the world of {@code seed}, its saved land {@code land}. The first time a world opens
         * with them as they are now, one that stands already stays where it is if that lies in its lord's sea; else it is left behind,
         * empty, and he moves out to a new one. An island with land already made is no place for that: nothing would be built on it, and he
         * would have no hall to stand in.
         */
        void settle(long seed, OlderLand land) {
            if (this.era < Strongholds.NOW) {
                if (this.era > 0) {
                    Set<Strongholds.Keep> been = EnumSet.copyOf(this.first);
                    been.addAll(this.posted);
                    been.addAll(this.floor.keySet());
                    boolean close = this.era == Strongholds.CLOSE;
                    Map<Strongholds.Keep, Strongholds.Site> then = close ? Strongholds.then(seed, this.era, sites(this.found, seed), this.barred)
                        : Strongholds.then(seed, this.era, this.first);
                    this.found.clear();
                    then.forEach((keep, site) -> {
                        long[] at = {site.chunkX(), site.chunkZ(), site.i(), site.j()};
                        if (!been.contains(keep) && !(close && land.made(site.chunkX(), site.chunkZ()))) {
                            return; // never built: nothing of it is anywhere
                        }
                        if (Strongholds.stays(site)) {
                            this.found.put(keep, at);
                            return;
                        }
                        this.left.put(keep, at);
                        Integer floor = this.floor.remove(keep);
                        if (floor != null) {
                            this.leftFloor.put(keep, floor);
                        }
                        this.posted.remove(keep); // his guards stand at his new gate too
                        this.back.remove(keep);
                    });
                }
                this.first.clear();
                this.apply(seed);
                for (int tries = 0; tries < 64; tries++) {
                    boolean older = false;
                    for (Strongholds.Site site : Strongholds.of(seed).values()) {
                        if (!this.found.containsKey(site.keep()) && land.about(site.x(), site.z(), LAND)) {
                            older |= this.barred.add(Islands.of(site.i(), site.j()));
                        }
                    }
                    if (!older) {
                        break;
                    }
                    this.apply(seed);
                }
                this.era = Strongholds.NOW;
                this.m_77762_();
            }
            this.apply(seed);
        }

        private void apply(long seed) {
            Strongholds.settle(seed, sites(this.found, seed), sites(this.left, seed), this.barred);
        }

        private static Map<Strongholds.Keep, Strongholds.Site> sites(Map<Strongholds.Keep, long[]> kept, long seed) {
            Map<Strongholds.Keep, Strongholds.Site> out = new EnumMap<>(Strongholds.Keep.class);
            kept.forEach((keep, at) -> out.put(keep, Strongholds.at(keep, (int) at[0], (int) at[1], at[2], at[3], seed)));
            return out;
        }
    }

    static Saved saved(ServerLevel level) {
        return level.m_7654_().m_129783_().m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    /** As a world opens, before any more of its ground is made: where its strongholds stand from here on. */
    @SubscribeEvent
    public static void opens(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level && level.m_46472_() == Level.f_46428_) {
            level.m_8895_().m_164861_(Saved::load, Saved::new, DATA).settle(level.m_7328_(),
                new OlderLand(level.m_7654_().m_129843_(LevelResource.f_78182_).resolve("region")));
        }
    }

    /** Who holds {@code keep}. */
    static Who lord(Strongholds.Keep keep) {
        for (Who who : Who.lords()) {
            if (who.keep == keep) {
                return who;
            }
        }
        throw new IllegalStateException("no one holds " + keep);
    }

    // ------------------------------------------------------------------------------------------------------ who stands where

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) {
            return;
        }
        long now = level.m_46467_();
        WarlordMoves.falling(level, now);
        if (now % 20L != 7L || level.m_46472_() != Level.f_46428_ || level.m_6907_().isEmpty()) {
            return;
        }
        for (Strongholds.Site site : Strongholds.of(level.m_7328_()).values()) {
            double near = nearest(level, site.x(), site.z());
            if (near < NEAR) {
                keep(level, site, near, now);
            }
        }
    }

    private static double nearest(ServerLevel level, double x, double z) {
        double best = Double.MAX_VALUE;
        for (ServerPlayer p : level.m_6907_()) {
            if (!p.m_5833_()) {
                best = Math.min(best, Math.hypot(p.m_20185_() - x, p.m_20189_() - z));
            }
        }
        return best;
    }

    /** A stronghold someone is near: its warlord in his place, its guards at their posts. */
    private static void keep(ServerLevel level, Strongholds.Site site, double near, long now) {
        Strongholds.Keep keep = site.keep();
        Warlord there = HERE.get(keep);
        if (there != null && there.m_213877_()) {
            HERE.remove(keep);
            there = null;
        }
        Saved saved = saved(level);
        if (there != null) {
            if (!saved.posted.contains(keep) && near < NEAR * 0.75) {
                post(level, site, lord(keep), saved);
            }
            guard(level, site, now);
            return;
        }
        Long back = saved.back.get(keep);
        if (back != null && now < back) {
            if (back - now > WarlordRules.BACK) {
                saved.back.put(keep, now + WarlordRules.BACK); // the clock was set back
                saved.m_77762_();
            }
            return;
        }
        if (WAITING.contains(keep)) {
            if (near < WarlordRules.UNSEEN) {
                return;
            }
            WAITING.remove(keep);
        }
        Vec3 at = place(level, site, saved);
        if (at != null) {
            HERE.put(keep, stand(level, lord(keep), at, 180.0F + 90.0F * site.turn()));
        }
    }

    /**
     * Where {@code site}'s warlord stands: his arena's floor. In a world whose land there is older than the strongholds he stands on the
     * open ground, unless people live there; null while his ground is not loaded.
     */
    private static Vec3 place(ServerLevel level, Strongholds.Site site, Saved saved) {
        if (!Loaded.at(level, BlockPos.m_274561_(site.x(), 64.0, site.z()))
            || !Loaded.at(level, BlockPos.m_274561_(site.chunkX() * 16.0 + 8.0, 64.0, site.chunkZ() * 16.0 + 8.0))) {
            return null;
        }
        Structure structure = level.m_9598_().m_175515_(Registries.f_256944_).m_7745_(new ResourceLocation(site.keep().structure()));
        StructureStart start = structure == null ? null : level.m_6325_(site.chunkX(), site.chunkZ()).m_213652_(structure);
        if (start != null && start.m_73603_()) {
            int floor = start.m_73602_().get(0).m_73547_().m_162396_(); // its one piece's: the start's own box is wider for its ground
            if (!Integer.valueOf(floor).equals(saved.floor.get(site.keep()))) {
                saved.floor.put(site.keep(), floor);
                saved.m_77762_();
            }
            Vec3 g = ItoMoves.ground(level, new Vec3(site.x(), floor + 1.0, site.z()), 2.5, 4.0);
            return g != null ? g : new Vec3(site.x(), floor + 1.0, site.z());
        }
        int y = Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(site.x()), (int) Math.floor(site.z()));
        Vec3 at = new Vec3(site.x(), y, site.z());
        boolean lived = Realm.deed(level, Islands.of(site.i(), site.j())) != null
            || !level.m_45976_(Civilian.class, new AABB(at.f_82479_, at.f_82480_, at.f_82481_, at.f_82479_, at.f_82480_, at.f_82481_).m_82400_(64.0)).isEmpty();
        if (lived) {
            WAITING.add(site.keep()); // not looked at again while anyone is about
            return null;
        }
        return at;
    }

    /** {@code who} set down at {@code at}, his face to {@code yaw}. */
    static Warlord stand(ServerLevel level, Who who, Vec3 at, float yaw) {
        Warlord w = PieceEntities.WARLORD.get().m_20615_(level);
        if (w == null) {
            return null;
        }
        w.m_7678_(at.f_82479_, at.f_82480_, at.f_82481_, yaw, 0.0F);
        w.setup(who, yaw);
        level.m_7967_(w);
        return w;
    }

    /** His guards before his gate, once for each time he stands there: people of the sea like any other from then on. */
    private static void post(ServerLevel level, Strongholds.Site site, Who who, Saved saved) {
        RandomSource r = level.m_213780_();
        for (int[] post : POSTS) {
            int[] p = turned(post[0], post[1], site.turn());
            if (!Loaded.at(level, BlockPos.m_274561_(site.x() + p[0], 64.0, site.z() + p[1]))) {
                return; // all of them or none: asked again a second later
            }
        }
        FightingStyle[] styles = SeaRules.styles(who.side);
        for (int i = 0; i < POSTS.length; i++) {
            int[] p = turned(POSTS[i][0], POSTS[i][1], site.turn());
            int look = SeaRules.look(i < 2 ? 2 : i < 4 ? 1 : 0, r.m_188503_(16));
            SeaFighter guard = SeaSpawner.place(level, who.side, site.x() + p[0], site.z() + p[1], look, styles[r.m_188503_(styles.length)], true);
            if (guard != null) {
                guard.getPersistentData().m_128359_(GUARD, site.keep().key);
            }
        }
        saved.posted.add(site.keep());
        saved.m_77762_();
    }

    /** (right, ahead) as the stronghold is drawn, turned as the game has set it. */
    static int[] turned(int x, int z, int turn) {
        return switch (turn) {
            case 1 -> new int[] {-z, x};
            case 2 -> new int[] {-x, -z};
            case 3 -> new int[] {z, -x};
            default -> new int[] {x, z};
        };
    }

    /** Those still in his service fight whoever comes to the gate, their flag or not. */
    private static void guard(ServerLevel level, Strongholds.Site site, long now) {
        int y = Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(site.x()), (int) Math.floor(site.z()));
        AABB about = new AABB(site.x() - 60.0, y - 40.0, site.z() - 60.0, site.x() + 60.0, y + 40.0, site.z() + 60.0);
        for (SeaFighter f : level.m_6443_(SeaFighter.class, about, f -> site.keep().key.equals(f.getPersistentData().m_128461_(GUARD))
            && f.m_6084_() && f.leader().isEmpty() && f.wedTo().isEmpty())) {
            for (ServerPlayer p : level.m_6907_()) {
                if (!p.m_7500_() && !p.m_5833_() && p.m_20280_(f) < POST_SEES * POST_SEES) {
                    f.grudge(p, now + 200L);
                    break;
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the fight

    /** He takes someone on: as tough as they are many, introduced to everyone near. */
    public static void taken(Warlord w, ServerLevel level) {
        if (w.who().commander()) {
            SiegeServer.landed(level, w);
            return;
        }
        int players = 0;
        for (ServerPlayer p : level.m_6907_()) {
            players += w.fair(p) && p.m_20280_(w) < WarlordRules.LEASH * WarlordRules.LEASH ? 1 : 0;
        }
        w.health(Dread.warlordHealth(w.who().health, w.dread()) * BossRules.toughness(players));
        BossServer.intro(level, w, w.who().label.toUpperCase(java.util.Locale.ROOT), Dread.title(w.dread(), w.who().title), WarlordRules.INTRO);
        String[] hello = WarlordRules.hello(w.who());
        Bubbles.say(w, hello[w.m_217043_().m_188503_(hello.length)]);
    }

    /** One of those who fought him has fallen to him. */
    public static void won(Warlord w) {
        String[] won = WarlordRules.won(w.who());
        Bubbles.say(w, won[w.m_217043_().m_188503_(won.length)]);
    }

    /** He is beaten: his chest where he fell, everyone who hurt him paid, his place empty a while. */
    public static void fallen(ServerLevel level, Warlord w) {
        Who who = w.who();
        Bubbles.say(w, WarlordRules.fell(who));
        if (who.commander()) {
            SiegeServer.beaten(level, w);
            return;
        }
        String as = "warlord:" + who.key;
        String how = w.dread() > 0 ? "beaten at " + Dread.label(w.dread()) : "beaten";
        List<UUID> fought = w.shares().fought();
        int rank = who == Who.SOJIN ? 3 : BossRules.CHEST_RANK;
        for (int k = 0; k < fought.size(); k++) {
            UUID id = fought.get(k);
            ServerPlayer p = level.m_7654_().m_6846_().m_11259_(id);
            boolean ever = Payouts.had(level, id, as);
            String depth = as + "@" + w.dread();
            // he pays each of them once in a while, and at a depth of the Dread they have never beaten him at before
            long left = w.dread() > 0 && !Payouts.had(level, id, depth) ? 0L : Payouts.left(level, id, as);
            boolean blade = left == 0L && Shares.blade(!ever, level.m_213780_()::m_188503_);
            if (left == 0L) {
                Payouts.pay(level, id, as);
                if (w.dread() > 0) {
                    Payouts.pay(level, id, depth);
                }
                List<ItemStack> stacks = share(w, rank, blade, level.m_213780_());
                ItemStack trove = TroveServer.seek(level, id, as, w.dread());
                if (!trove.m_41619_()) {
                    stacks.add(level.m_213780_().m_188503_(stacks.size() + 1), trove);
                }
                FloatingCrate.share(level, w.m_20185_(), w.m_20186_() + 2.0, w.m_20189_(), k, fought.size(), stacks, rank, id, w.shares().name(id));
            }
            if (p == null) {
                continue;
            }
            Say.to(p, Say.BOSS, who.label, how + (left > 0L ? ". There is a chest for you again in " + Shares.told(left) : blade ? ", the blade in a chest that is yours alone" : ", a chest that is yours alone where the fight ended"));
            Quests.post(p, Deed.KILL, as, 1);
            if (com.hexhaki.data.HakiData.flag(p, "armamentOn")) {
                Quests.post(p, Deed.KILL_COATED, as, 1);
            }
            double part = left > 0L ? Shares.AGAIN : 1.0;
            double worth = w.dread() > 0 ? Math.max(who.worth, com.hexhaki.piece.world.Seas.worth(com.hexhaki.piece.world.Seas.FARTHEST)) : who.worth;
            ProgressServer.award(p, (ProgressConfig.get().xp("legend") * worth + Dread.xp(w.dread(), ProgressServer.level(p))) * part, "a warlord beaten");
            LegendServer.beaten(p, as, w.dread());
            Faction side = ProfileServer.of(p).faction();
            if (side.choice() && (side != Faction.MARINE || who.side != Faction.MARINE)) {
                ProfileServer.addRenown(p, Math.round(CareerRules.WARLORD_WORTH * who.worth * part), com.hexhaki.piece.wanted.BountyTally.WARLORD); // a Marine earns nothing by a Marine's fall
            }
            CareerServer.check(p);
        }
        List<UUID> grazed = w.shares().grazed();
        for (ServerPlayer p : level.m_6907_()) {
            boolean little = grazed.contains(p.m_20148_());
            if (!fought.contains(p.m_20148_()) && (little || p.m_20280_(w) < 96.0 * 96.0)) {
                Say.to(p, Say.BOSS, who.label, how + (little ? ", too little of it by your hand for a chest" : ""));
            }
        }
        if (HERE.get(who.keep) == w) {
            HERE.remove(who.keep);
            WAITING.add(who.keep);
            Saved saved = saved(level);
            saved.back.put(who.keep, level.m_46467_() + WarlordRules.BACK);
            saved.posted.remove(who.keep);
            saved.m_77762_();
        }
        sync(level);
    }

    /** What is in the chest of one who beat him. */
    private static List<ItemStack> share(Warlord w, int rank, boolean blade, RandomSource r) {
        Who who = w.who();
        List<ItemStack> stacks = new ArrayList<>();
        if (blade) {
            stacks.addAll(FloatingCrate.stacks(List.<String[]>of(new String[] {TreasureBlades.item(who.blade), "1"})));
        } else {
            Katana other = TreasureBlades.draw(TreasureBlades.LORD, rank, r::m_188503_);
            if (other != null) {
                stacks.addAll(FloatingCrate.stacks(List.<String[]>of(new String[] {TreasureBlades.item(other), "1"})));
            }
        }
        stacks.add(HexItem.of(who.hexes + Dread.hexes(w.dread())));
        if (w.dread() >= Dread.ROOT) {
            stacks.add(new ItemStack(com.hexhaki.piece.PieceItems.MAGICAL_ROOT.get(), 1));
        }
        List<String[]> more = CrateLoot.stores(rank, who.side == Faction.MARINE ? "marine" : "pirate", r::m_188503_);
        CrateLoot.few(com.hexhaki.piece.ancient.AncientGun.Lair.WARLORD, more, r::m_188503_);
        stacks.addAll(FloatingCrate.stacks(more));
        return stacks;
    }

    // ------------------------------------------------------------------------------------------------------ his walls

    /** Whether (pos) is a stronghold's: its walls, its yard and what is over them. */
    static boolean walls(ServerLevel level, BlockPos pos) {
        if (level.m_46472_() != Level.f_46428_) {
            return false;
        }
        for (Strongholds.Site site : Strongholds.of(level.m_7328_()).values()) {
            if (Math.abs(pos.m_123341_() + 0.5 - site.x()) <= Strongholds.MIDDLE + 0.5 && Math.abs(pos.m_123343_() + 0.5 - site.z()) <= Strongholds.MIDDLE + 0.5) {
                Integer floor = saved(level).floor.get(site.keep());
                return floor != null && pos.m_123342_() >= floor - 3;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void broken(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel level && !event.getPlayer().m_7500_() && walls(level, event.getPos())) {
            event.setCanceled(true);
            told(event.getPlayer(), level.m_46467_());
        }
    }

    @SubscribeEvent
    public static void placed(BlockEvent.EntityPlaceEvent event) {
        Entity by = event.getEntity();
        if (event.getLevel() instanceof ServerLevel level && !(by instanceof Player p && p.m_7500_()) && walls(level, event.getPos())) {
            event.setCanceled(true);
            if (by instanceof Player p) {
                told(p, level.m_46467_());
            }
        }
    }

    private static void told(Player by, long now) {
        if (by instanceof ServerPlayer p) {
            Long last = WARNED.get(p.m_20148_());
            if (last == null || now - last > TOLD || now < last) {
                WARNED.put(p.m_20148_(), now);
                Say.to(p, Say.Look.NOTE, "", "A warlord's walls hold: nothing is broken or built here.");
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the map

    /** The strongholds as {@code player} is to see them: who is away, and whose chest rests for them alone. */
    private static S2CWarlords marks(ServerLevel level, ServerPlayer player) {
        long now = level.m_46467_();
        Saved saved = saved(level);
        List<S2CWarlords.Mark> marks = new ArrayList<>();
        for (Strongholds.Site site : Strongholds.of(level.m_7328_()).values()) {
            Long back = saved.back.get(site.keep());
            marks.add(new S2CWarlords.Mark(lord(site.keep()).ordinal(), (int) Math.round(site.x()), (int) Math.round(site.z()),
                back == null ? 0 : (int) Math.max(0L, Math.min(WarlordRules.BACK, back - now)),
                (int) Payouts.left(level, player.m_20148_(), "warlord:" + lord(site.keep()).key)));
        }
        return new S2CWarlords(marks);
    }

    private static void sync(ServerLevel level) {
        for (ServerPlayer p : level.m_7654_().m_6846_().m_11314_()) {
            PieceNetwork.sendTo(p, marks(level.m_7654_().m_129783_(), p));
        }
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && p.m_9236_() instanceof ServerLevel level) {
            PieceNetwork.sendTo(p, marks(level.m_7654_().m_129783_(), p));
        }
    }

    // ------------------------------------------------------------------------------------------------------ an operator's word (/hp warlord)

    /** {@code who} here, before {@code player}, apart from his stronghold and its rests. */
    public static boolean here(ServerPlayer player, Who who) {
        ServerLevel level = player.m_284548_();
        double yaw = Math.toRadians(player.m_146908_());
        double far = WarlordRules.WAKES + 3.0;
        Vec3 at = ItoMoves.ground(level, player.m_20182_().m_82520_(-Math.sin(yaw) * far, 0.0, Math.cos(yaw) * far), 6.0, 12.0);
        return at != null && stand(level, who, at, player.m_146908_() + 180.0F) != null;
    }

    /** {@code who} back in his stronghold now if he was beaten; where it stands (null: this world has none). */
    public static Strongholds.Site back(ServerLevel any, Who who) {
        ServerLevel level = any.m_7654_().m_129783_();
        Strongholds.Site site = Strongholds.of(level.m_7328_()).get(who.keep);
        Saved saved = saved(level);
        if (site != null) {
            saved.back.remove(who.keep);
            saved.m_77762_();
            Payouts.again(level, "warlord:" + who.key);
            sync(level);
        }
        return site;
    }

    /** {@code player} set down before the gate of {@code site}, once its land is there. */
    public static void go(ServerPlayer player, Strongholds.Site site) {
        ServerLevel level = player.m_284548_().m_7654_().m_129783_();
        int[] p = turned(0, -52, site.turn());
        double x = site.x() + p[0];
        double z = site.z() + p[1];
        Crossing.to(player, level, x, z, one -> {
            double y = Math.max(level.m_5736_(), Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z)));
            one.m_8999_(level, x, y + 0.5, z, 90.0F * site.turn(), 0.0F);
        });
    }
}
