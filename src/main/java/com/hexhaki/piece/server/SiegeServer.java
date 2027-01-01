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
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.boss.BossRules;
import com.hexhaki.piece.career.CareerRules;
import com.hexhaki.piece.fleet.SeaFlags;
import com.hexhaki.piece.hexes.HexRules;
import com.hexhaki.piece.island.Deeds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CAlert;
import com.hexhaki.piece.network.S2CSiege;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaRules;
import com.hexhaki.piece.npc.Warlord;
import com.hexhaki.piece.npc.WarlordRules;
import com.hexhaki.piece.npc.WarlordRules.Who;
import com.hexhaki.piece.siege.IslandFlag;
import com.hexhaki.piece.siege.SiegeRules;
import com.hexhaki.piece.style.FightSounds;
import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.ui.AlertView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Islands taken by force (siege/SiegeRules): a flag is raised by the town's mayor (server/Realm), whoever raised it and their crew hold the
 * ground round it against three waves of the other side while it climbs, then against the commander who comes down on it
 * (npc/WarlordRules.Who.commanders). He falls, and the island is theirs. A siege lives only while the game runs: a world closed in the
 * middle of one opens with the island as it was, its flag struck and its foes gone.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class SiegeServer {
    /** Which island's siege a foe came for (its saved data). */
    static final String FOE = "HexPieceSiege";
    /** What the commanders' prizes are written down as (Payouts): one rest for all of them. */
    static final String PRIZE = "siege";
    /** How often a siege goes on a step (ticks), and how often those in it are told of it though nothing changed (steps). */
    static final int STEP = 10;
    static final int TOLD = 6;
    /** How far from the flag those of the siege see its state, and the foes see them (blocks). */
    static final double SEEN = 128.0;
    static final double HUNTED = 56.0;
    /** The ground a flag is planted on: how far from the mayor it is looked for (blocks) and how far its height may lie from theirs. */
    static final int LOOKED = 32;
    static final int LEVEL = 4;

    private static final class Siege {
        final long island;
        final String name;
        final UUID owner;
        final Faction by;
        final Faction foes;
        final int held;
        final Vec3 at;
        IslandFlag flag;
        final long from;
        final List<SeaFighter> about = new ArrayList<>();
        final Set<UUID> told = new HashSet<>();
        double up;
        int waves;
        long alone = -1L;
        /** When the flag reached the top (-1: not yet); then its commander, once he is on his way. */
        long omen = -1L;
        Who who;
        Warlord commander;
        S2CSiege last;
        int steps;

        Siege(long island, String name, UUID owner, Faction by, Faction foes, int held, Vec3 at, IslandFlag flag, long from) {
            this.island = island;
            this.name = name;
            this.owner = owner;
            this.by = by;
            this.foes = foes;
            this.held = held;
            this.at = at;
            this.flag = flag;
            this.from = from;
        }
    }

    private static final Map<Long, Siege> WARS = WorldMemory.of(new HashMap<>());
    /** Until when each island someone failed to take, or has just taken, is on its guard. */
    private static final Map<Long, Long> GUARDED = WorldMemory.of(new HashMap<>());

    private SiegeServer() {
    }

    // ------------------------------------------------------------------------------------------------------ the flag raised

    /** What keeps {@code player} from raising a flag over {@code island}, or "" for nothing. */
    static String refused(ServerPlayer player, ServerLevel level, long island) {
        Deeds.Deed deed = Realm.deed(level, island);
        CrewStore crews = CrewServer.store(level.m_7654_());
        boolean war = WARS.containsKey(island);
        for (Siege s : WARS.values()) {
            war |= s.owner.equals(player.m_20148_()) || crews.mates(s.owner, player.m_20148_());
        }
        String no = SiegeRules.refused(ProfileServer.of(player).faction(), deed == null ? null : side(level, deed.owner()),
            deed != null && crews.mates(deed.owner(), player.m_20148_()), deed == null || defended(level, deed.owner()), war,
            (int) Math.max(0L, GUARDED.getOrDefault(island, 0L) - level.m_46467_()));
        return no.isEmpty() ? missing(player, Realm.price(player, level, island)) : no;
    }

    /** Whether a flag is being fought over on {@code island}. */
    static boolean fought(long island) {
        return WARS.containsKey(island);
    }

    /** What {@code player} is short of {@code price}, the bank counted, or "" for nothing. */
    private static String missing(ServerPlayer player, long price) {
        long lacks = price - HexServer.total(player);
        return player.m_150110_().f_35937_ || lacks <= 0L ? "" : HexRules.say(lacks) + " short of the war chest";
    }

    /** Who comes for {@code island} if {@code player} raises a flag over it. */
    static Faction foes(ServerPlayer player, ServerLevel level, long island) {
        Deeds.Deed deed = Realm.deed(level, island);
        return SiegeRules.foes(deed == null ? null : side(level, deed.owner()));
    }

    /** The side of {@code who}, by their crew's or their own word while they are on; a pirate if nothing is known. */
    private static Faction side(ServerLevel level, UUID who) {
        ServerPlayer on = level.m_7654_().m_6846_().m_11259_(who);
        if (on != null) {
            return ProfileServer.of(on).faction();
        }
        CrewStore.Crew crew = CrewServer.store(level.m_7654_()).of(who);
        return crew == null ? Faction.PIRATE : crew.side;
    }

    /** Whether {@code owner} or one of their crew is on the server. */
    private static boolean defended(ServerLevel level, UUID owner) {
        CrewStore crews = CrewServer.store(level.m_7654_());
        for (ServerPlayer p : level.m_7654_().m_6846_().m_11314_()) {
            if (p.m_20148_().equals(owner) || crews.mates(owner, p.m_20148_())) {
                return true;
            }
        }
        return false;
    }

    /** {@code player}'s flag raised over {@code island} by its mayor at {@code by}; what keeps it from it, or "" once it is planted. */
    static String raise(ServerPlayer player, ServerLevel level, long island, Vec3 by) {
        String no = refused(player, level, island);
        if (!no.isEmpty()) {
            return no;
        }
        Vec3 at = ground(level, by);
        if (at == null) {
            return "There is no open ground for a flag near the mayor";
        }
        long price = Realm.price(player, level, island);
        Faction side = ProfileServer.of(player).faction();
        IslandFlag flag = IslandFlag.plant(level, player.m_20148_(), island, cells(player, side), at.f_82479_, at.f_82480_, at.f_82481_,
            level.m_213780_().m_188501_() * 360.0F);
        if (flag == null) {
            return "The flag would not stand";
        }
        if (!Realm.chest(player, level, island, price)) {
            flag.strike(level);
            return missing(player, price);
        }
        Siege s = new Siege(island, IslandServer.name(level, island), player.m_20148_(), side, foes(player, level, island), Realm.count(player), at, flag,
            level.m_46467_());
        WARS.put(island, s);
        String foes = s.foes == Faction.MARINE ? "The Marines are" : "Pirates are";
        for (ServerPlayer p : holders(level, s, SEEN)) {
            PieceNetwork.sendTo(p, S2CAlert.of(AlertView.Kind.OWNED, "HOLD THE FLAG", s.name, foes + " coming for it", "Stay within "
                + (int) SiegeRules.RING + " blocks of the flag until it is up"));
        }
        PieceSounds.playAt(player, at.f_82479_, at.f_82480_ + 1.0, at.f_82481_, FightSounds.SHAVE, 1.2F, 0.7F);
        Deeds.Deed deed = Realm.deed(level, island);
        if (deed != null) {
            for (ServerPlayer p : level.m_7654_().m_6846_().m_11314_()) {
                if (p.m_20148_().equals(deed.owner()) || CrewServer.store(level.m_7654_()).mates(deed.owner(), p.m_20148_())) {
                    PieceNetwork.sendTo(p, S2CAlert.of(AlertView.Kind.LEGEND, "UNDER ATTACK", s.name, player.m_36316_().getName() + " has raised a flag over it",
                        "Drive them off the ground round it and it stays yours"));
                }
            }
        }
        step(level, s, level.m_46467_());
        return "";
    }

    /** The flag {@code player} flies: their crew's, or one of their side's that is always theirs. */
    private static byte[] cells(ServerPlayer player, Faction side) {
        CrewStore.Crew crew = CrewServer.store(player.m_284548_().m_7654_()).of(player.m_20148_());
        if (crew != null && crew.banner != null && crew.banner.length == com.hexhaki.piece.fleet.ShipLook.blankFlag().length
            && !com.hexhaki.piece.fleet.ShipLook.plain(null, crew.banner)) {
            return crew.banner;
        }
        long seed = player.m_20148_().getMostSignificantBits() ^ player.m_20148_().getLeastSignificantBits();
        return side == Faction.MARINE ? SeaFlags.marine(seed) : SeaFlags.pirate(seed);
    }

    /** Level, open, dry ground for a flag near {@code by}: the nearest of the flattest (null: none). */
    private static Vec3 ground(ServerLevel level, Vec3 by) {
        Vec3 best = null;
        double least = Double.MAX_VALUE;
        for (int r = 4; r <= LOOKED; r += 2) {
            for (int k = 0; k < 16; k++) {
                double a = Math.PI * 2.0 * k / 16.0;
                int x = (int) Math.floor(by.f_82479_ + Math.cos(a) * r);
                int z = (int) Math.floor(by.f_82481_ + Math.sin(a) * r);
                int y = open(level, x, z);
                if (y == Integer.MIN_VALUE || Math.abs(y - by.f_82480_) > LEVEL) {
                    continue;
                }
                int rough = 0;
                for (int[] d : new int[][] {{3, 0}, {-3, 0}, {0, 3}, {0, -3}, {2, 2}, {-2, 2}, {2, -2}, {-2, -2}}) {
                    int at = open(level, x + d[0], z + d[1]);
                    rough += at == Integer.MIN_VALUE ? 4 : Math.min(4, Math.abs(at - y));
                }
                double score = rough * 4.0 + r;
                if (score < least) {
                    least = score;
                    best = new Vec3(x + 0.5, y, z + 0.5);
                }
            }
        }
        return best;
    }

    /** The height one stands at in the column (x, z) under the open sky on dry ground; Integer.MIN_VALUE where one cannot. */
    private static int open(ServerLevel level, int x, int z) {
        int y = Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockState ground = level.m_8055_(new BlockPos(x, y - 1, z));
        return ground.m_60795_() || !ground.m_60819_().m_76178_() || Loaded.height(level, Heightmap.Types.MOTION_BLOCKING, x, z) != y ? Integer.MIN_VALUE : y;
    }

    /** Whether {@code body} came ashore to fight for an island. */
    public static boolean foe(Entity body) {
        return body instanceof SeaFighter && body.getPersistentData().m_128441_(FOE);
    }

    /** Whether {@code flag} has a place where it stands: a siege's own, or over an island of the one's who raised it. */
    public static boolean stands(ServerLevel level, IslandFlag flag) {
        Siege s = WARS.get(flag.island());
        if (s != null && s.owner.equals(flag.owner())) {
            if (s.flag != flag && s.flag.m_213877_()) {
                s.flag = flag; // its ground was unloaded and is back: the same flag, read from the world's save
            }
            if (s.flag == flag) {
                return true;
            }
        }
        Deeds.Deed deed = Realm.deed(level, flag.island());
        return deed != null && deed.owner().equals(flag.owner()) && flag.up() >= 1.0;
    }

    // ------------------------------------------------------------------------------------------------------ the siege

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || WARS.isEmpty() || !(event.level instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return;
        }
        long now = level.m_46467_();
        if (now % STEP != 0L) {
            return;
        }
        for (Siege s : new ArrayList<>(WARS.values())) {
            step(level, s, now);
        }
    }

    /** Those who hold the ground for {@code s}, alive within {@code reach} of its flag (SiegeRules.RING's own height at that). */
    private static List<ServerPlayer> holders(ServerLevel level, Siege s, double reach) {
        List<ServerPlayer> out = new ArrayList<>();
        CrewStore crews = CrewServer.store(level.m_7654_());
        for (ServerPlayer p : level.m_6907_()) {
            if (p.m_6084_() && !p.m_5833_() && (p.m_20148_().equals(s.owner) || crews.mates(s.owner, p.m_20148_()))) {
                double dx = p.m_20185_() - s.at.f_82479_;
                double dz = p.m_20189_() - s.at.f_82481_;
                if (reach > SiegeRules.RING ? dx * dx + dz * dz < reach * reach : SiegeRules.holds(dx, p.m_20186_() - s.at.f_82480_, dz)) {
                    out.add(p);
                }
            }
        }
        return out;
    }

    /** How many foes stand at the flag's foot: the siege's own, and the island's owner and their crew. */
    private static int foot(ServerLevel level, Siege s) {
        int n = 0;
        double near = SiegeRules.FOOT * SiegeRules.FOOT;
        for (SeaFighter f : s.about) {
            n += f.m_20238_(s.at) < near ? 1 : 0;
        }
        Deeds.Deed deed = Realm.deed(level, s.island);
        if (deed != null) {
            CrewStore crews = CrewServer.store(level.m_7654_());
            for (ServerPlayer p : level.m_6907_()) {
                n += p.m_6084_() && !p.m_5833_() && p.m_20238_(s.at) < near && (p.m_20148_().equals(deed.owner()) || crews.mates(deed.owner(), p.m_20148_()))
                    ? 1 : 0;
            }
        }
        return n;
    }

    private static void step(ServerLevel level, Siege s, long now) {
        List<ServerPlayer> holding = holders(level, s, SiegeRules.RING);
        s.about.removeIf(f -> f.m_213877_() || !f.m_6084_());
        if (holding.isEmpty()) {
            s.alone = s.alone < 0L ? now : s.alone;
            if (now - s.alone >= SiegeRules.AWAY) {
                lose(level, s, now);
                return;
            }
        } else {
            s.alone = -1L;
        }
        int foot = foot(level, s);
        if (s.omen < 0L && now - s.from >= SiegeRules.READY) {
            s.up = Math.min(1.0, s.up + SiegeRules.climbs(STEP, !holding.isEmpty(), foot));
            while (s.waves < SiegeRules.due(s.up) && !holding.isEmpty()) {
                wave(level, s, holding.size());
                s.waves++;
            }
            if (s.up >= 1.0) {
                s.omen = now;
                s.who = SiegeRules.commander(s.foes, level.m_213780_().m_188503_(2));
            }
        }
        s.flag.up(s.up);
        if (s.omen >= 0L && s.commander != null && s.commander.m_213877_()) {
            s.commander = null; // his ground was left and unloaded: he comes again to whoever returns to it
            s.omen = now;
        }
        if (s.omen >= 0L && s.commander == null && now - s.omen >= SiegeRules.OMEN && !holding.isEmpty()) {
            s.commander = send(level, s);
            s.omen = now;
        }
        List<ServerPlayer> hunted = holders(level, s, HUNTED);
        for (SeaFighter f : s.about) {
            ServerPlayer nearest = null;
            for (ServerPlayer p : hunted) {
                nearest = nearest == null || p.m_20280_(f) < nearest.m_20280_(f) ? p : nearest;
            }
            if (nearest != null) {
                f.grudge(nearest, now + 200L);
            }
        }
        tell(level, s, now, holding, foot);
    }

    /** The next wave comes ashore round the flag. */
    private static void wave(ServerLevel level, Siege s, int attackers) {
        RandomSource r = level.m_213780_();
        FightingStyle[] styles = SeaRules.styles(s.foes);
        double from = r.m_188500_() * Math.PI * 2.0; // a wave comes from one quarter, the next from another
        for (int rank : SiegeRules.wave(s.waves, attackers, s.held)) {
            if (s.about.size() >= SiegeRules.MOST) {
                return;
            }
            for (int tries = 0; tries < 14; tries++) {
                double a = from + (r.m_188500_() - 0.5) * (tries < 8 ? 2.2 : 6.28);
                double far = SiegeRules.NEAR + r.m_188500_() * (SiegeRules.FAR - SiegeRules.NEAR);
                int x = (int) Math.floor(s.at.f_82479_ + Math.cos(a) * far);
                int z = (int) Math.floor(s.at.f_82481_ + Math.sin(a) * far);
                int y = open(level, x, z);
                if (y == Integer.MIN_VALUE || Math.abs(y - s.at.f_82480_) > (tries < 8 ? LEVEL : LEVEL * 3)) {
                    continue;
                }
                SeaFighter f = SeaSpawner.place(level, s.foes, x + 0.5, z + 0.5, SeaRules.look(rank, r.m_188503_(16)), styles[r.m_188503_(styles.length)], true);
                if (f != null) {
                    f.getPersistentData().m_128356_(FOE, s.island);
                    puff(level, f);
                    s.about.add(f);
                    break;
                }
            }
        }
        if (!s.about.isEmpty()) {
            PieceSounds.play(s.about.get(s.about.size() - 1), FightSounds.SHAVE, 1.6F, 0.9F);
        }
    }

    private static void puff(ServerLevel level, Entity e) {
        level.m_8767_(ParticleTypes.f_123759_, e.m_20185_(), e.m_20186_() + 0.9, e.m_20189_(), 10, 0.3, 0.6, 0.3, 0.02);
    }

    /** The other side's commander on his way down from the sky, a few steps from the flag. */
    private static Warlord send(ServerLevel level, Siege s) {
        RandomSource r = level.m_213780_();
        Vec3 at = s.at;
        for (int tries = 0; tries < 24; tries++) {
            double a = r.m_188500_() * Math.PI * 2.0;
            double far = 6.0 + r.m_188500_() * 6.0;
            int x = (int) Math.floor(s.at.f_82479_ + Math.cos(a) * far);
            int z = (int) Math.floor(s.at.f_82481_ + Math.sin(a) * far);
            int y = open(level, x, z);
            if (y != Integer.MIN_VALUE && Math.abs(y - s.at.f_82480_) <= 2.0) {
                at = new Vec3(x + 0.5, y, z + 0.5);
                break;
            }
        }
        Warlord w = com.hexhaki.piece.PieceEntities.WARLORD.get().m_20615_(level);
        if (w == null) {
            return null;
        }
        float yaw = (float) Math.toDegrees(Math.atan2(-(s.at.f_82479_ - at.f_82479_), s.at.f_82481_ - at.f_82481_));
        w.sent(s.who, at, yaw, s.island, SiegeRules.might(s.held));
        level.m_7967_(w);
        return w;
    }

    /** The commander has come down: as tough as those who hold the flag are many, and introduced to everyone near. */
    static void landed(ServerLevel level, Warlord w) {
        Siege s = WARS.get(w.island());
        int players = s == null ? 1 : Math.max(1, holders(level, s, SEEN).size());
        w.health(w.who().health * w.might() * BossRules.toughness(players));
        BossServer.intro(level, w, w.who().label.toUpperCase(java.util.Locale.ROOT), w.who().title, WarlordRules.INTRO);
        String[] hello = WarlordRules.hello(w.who());
        Bubbles.say(w, hello[w.m_217043_().m_188503_(hello.length)]);
    }

    /** The commander is beaten: the island is taken. */
    static void beaten(ServerLevel level, Warlord w) {
        Siege s = WARS.get(w.island());
        if (s == null || s.commander != w) {
            return;
        }
        WARS.remove(s.island);
        withdraw(level, s);
        s.up = 1.0;
        s.flag.up(1.0);
        List<UUID> fought = w.shares().fought();
        for (ServerPlayer p : level.m_6907_()) {
            if (!fought.contains(p.m_20148_())) {
                continue;
            }
            // a commander's prize is whole once in a while, whatever island he came down on: two crews that take one another's in turn
            // have an island for it, not a wage
            long left = Payouts.left(level, p.m_20148_(), PRIZE);
            double part = left > 0L ? com.hexhaki.piece.treasure.Shares.AGAIN : 1.0;
            if (left == 0L) {
                Payouts.pay(level, p.m_20148_(), PRIZE);
            }
            Faction side = ProfileServer.of(p).faction();
            if (side.choice() && (side != Faction.MARINE || s.foes != Faction.MARINE)) {
                ProfileServer.addRenown(p, Math.round(CareerRules.ADMIRAL_WORTH * part), com.hexhaki.piece.wanted.BountyTally.ADMIRAL);
            }
            HexServer.earn(p, Math.round(w.who().hexes * part), s.name + " taken");
            ProgressServer.award(p, com.hexhaki.piece.progress.ProgressConfig.get().xp("legend") * w.who().worth * part, "a siege won");
            Quests.post(p, com.hexhaki.piece.quest.Deed.SIEGE, s.foes.name().toLowerCase(java.util.Locale.ROOT), 1);
        }
        ServerPlayer owner = level.m_7654_().m_6846_().m_11259_(s.owner);
        if (owner == null) {
            s.flag.strike(level); // gone from the server in the very moment: the island stays as it was
            Realm.spent(level, s.island, false, false);
        } else {
            GUARDED.put(s.island, level.m_46467_() + SiegeRules.TAKEN);
            Realm.own(owner, level, s.island, Realm.spent(level, s.island, true, true));
            if (owner.m_9236_() == level && owner.m_20238_(s.at) < SEEN * SEEN) {
                Realm.hail(owner, level, s.at.f_82479_, s.at.f_82480_, s.at.f_82481_);
            }
        }
        over(level, s);
    }

    /** The flag comes down: the ground was left, and the island is on its guard a while. */
    private static void lose(ServerLevel level, Siege s, long now) {
        WARS.remove(s.island);
        GUARDED.put(s.island, now + SiegeRules.GUARD);
        long chest = Realm.spent(level, s.island, false, true);
        withdraw(level, s);
        if (s.commander != null && !s.commander.m_213877_()) {
            puff(level, s.commander);
            s.commander.m_146870_();
        }
        s.flag.strike(level);
        for (ServerPlayer p : level.m_7654_().m_6846_().m_11314_()) {
            Deeds.Deed deed = Realm.deed(level, s.island);
            if (p.m_20148_().equals(s.owner)) {
                Say.to(p, Say.Look.REALM, s.name, "stays as it was: no one was left to hold the flag"
                    + (chest > 0L ? ". " + HexRules.say(chest - com.hexhaki.piece.island.DeedRules.saved(chest)) + " of the war chest are spent, the rest is in the bank" : ""));
            } else if (deed != null && p.m_20148_().equals(deed.owner())) {
                Say.to(p, Say.Look.REALM, s.name, "is still yours: their flag is down");
            }
        }
        over(level, s);
    }

    private static void withdraw(ServerLevel level, Siege s) {
        for (SeaFighter f : s.about) {
            if (!f.m_213877_() && f.m_6084_()) {
                puff(level, f);
                f.m_146870_();
            }
        }
        s.about.clear();
    }

    /** Everyone who was told of {@code s} puts its card away. */
    private static void over(ServerLevel level, Siege s) {
        for (ServerPlayer p : level.m_7654_().m_6846_().m_11314_()) {
            if (s.told.contains(p.m_20148_())) {
                PieceNetwork.sendTo(p, S2CSiege.OVER);
            }
        }
    }

    /** How the siege stands, to those who hold it and to those it would be taken from, when it has changed. */
    private static void tell(ServerLevel level, Siege s, long now, List<ServerPlayer> holding, int foot) {
        int left = s.alone >= 0L ? (int) (SiegeRules.AWAY - (now - s.alone)) : now - s.from < SiegeRules.READY ? (int) (SiegeRules.READY - (now - s.from)) : 0;
        int state = s.alone >= 0L ? S2CSiege.LEFT : s.commander != null ? S2CSiege.COMMANDER : s.omen >= 0L ? S2CSiege.OMEN
            : now - s.from < SiegeRules.READY ? S2CSiege.READY : foot > 0 ? S2CSiege.SLOWED : S2CSiege.CLIMBING;
        S2CSiege m = new S2CSiege(state, s.name, (int) Math.round(s.up * 1000.0), s.waves, s.about.size(), (left + 19) / 20,
            s.foes == Faction.MARINE, (int) Math.round(s.at.f_82479_), (int) Math.round(s.at.f_82481_));
        boolean changed = !m.equals(s.last) || ++s.steps % TOLD == 0;
        s.last = m;
        Deeds.Deed deed = Realm.deed(level, s.island);
        CrewStore crews = CrewServer.store(level.m_7654_());
        for (ServerPlayer p : level.m_6907_()) {
            UUID id = p.m_20148_();
            boolean theirs = id.equals(s.owner) || crews.mates(s.owner, id) || deed != null && (id.equals(deed.owner()) || crews.mates(deed.owner(), id));
            boolean sees = theirs && p.m_20238_(s.at) < SEEN * SEEN;
            if (sees && (changed || !s.told.contains(id))) {
                PieceNetwork.sendTo(p, m);
                s.told.add(id);
            } else if (!sees && s.told.remove(id)) {
                PieceNetwork.sendTo(p, S2CSiege.OVER);
            }
        }
    }

    /** A foe back from the world's save: of a siege still on, it is one of its foes again; of one long over, it is gone. */
    @SubscribeEvent
    public static void joins(EntityJoinLevelEvent event) {
        if (event.getLevel().f_46443_) {
            return;
        }
        if (event.getEntity() instanceof SeaFighter f && f.getPersistentData().m_128441_(FOE)) {
            Siege s = WARS.get(f.getPersistentData().m_128454_(FOE));
            if (s == null) {
                event.setCanceled(true);
            } else if (!s.about.contains(f)) {
                s.about.add(f);
            }
        } else if (event.getEntity() instanceof Warlord w && w.who().commander()) {
            Siege s = WARS.get(w.island());
            if (s != null && s.omen >= 0L && (s.commander == null || s.commander.m_213877_())) {
                s.commander = w;
            } else if (s == null || s.commander != w) {
                event.setCanceled(true); // another has come in his place, or the fight is over
            }
        }
    }
}
