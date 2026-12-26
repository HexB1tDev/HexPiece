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
import com.hexhaki.piece.fleet.DeckNav;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.FleetSounds;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.Prism;
import com.hexhaki.piece.fleet.SeaShips;
import com.hexhaki.piece.fleet.ShipMotion;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.landing.Berth;
import com.hexhaki.piece.landing.Column;
import com.hexhaki.piece.landing.Gangway;
import com.hexhaki.piece.landing.LandingRules;
import com.hexhaki.piece.landing.LandingRules.Phase;
import com.hexhaki.piece.mind.MindBudget;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.PathPace;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaRules;
import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.town.Town;
import com.hexhaki.piece.wanted.WantedRules;
import com.hexhaki.piece.world.VillageGround;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Navy comes ashore, the server's half (landing/LandingRules). The heat on an island (server/WantedServer) brings a Marine warship: a
 * berth is looked for along the shore, a bearing a tick (landing/Berth); she comes up along the coast under her own sails with her Marines
 * standing on her deck, lies to, and puts her gangway down (landing/Gangway); they file down it one behind the other, fall in on the beach
 * and march on the village in two files behind their leader (landing/Column). There they search, house by house, where the player was last
 * seen first. Whoever sees them breaks ranks and fights as any Marine does, and falls in again when the fight is lost sight of. When the
 * island has cooled, or they have stayed long enough, they march back, go aboard, and she sails.
 *
 * <p>Where no shore lies near enough for a ship, a squad marches in from a spot no player sees (server/Arrivals).
 *
 * <p>What it costs: one ship and at most fifteen Marines a landing, two landings at once in a world, one search for a way a squad at a time,
 * every search asked of the budget all thinking shares ({@link MindBudget}). Nothing of a landing is saved: a world closed in the middle of
 * one opens without her, and whoever was ashore is a Marine like any other.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class LandingServer {
    /** The landing a Marine belongs to (its saved data). */
    public static final String MARK = "HexPieceLanding";

    /** Where one of the party is: on her deck, on his way over the gangway (down or up), ashore, back aboard. */
    private enum Where { DECK, DOWN, ASHORE, UP, BACK }

    /** One of the party. */
    private static final class Man {
        final Landing landing;
        final SeaFighter body;
        final int squad;
        Where where = Where.DECK;
        /** His place on her deck (her frame) and the node of her walks nearest it. */
        final double[] slot;
        /** His way over the gangway (the world), how far along it he is, and its length. */
        List<double[]> way;
        double along;
        double length;
        /** Searching: where he goes next, and until when he stands there looking about. */
        double[] spot;
        long looks;
        /** A follower off his place: when he was last nearer to it, and how far he was. */
        double off = Double.MAX_VALUE;
        long nearer;
        final PathPace pace = new PathPace();

        Man(Landing landing, SeaFighter body, int squad, double[] slot) {
            this.landing = landing;
            this.body = body;
            this.squad = squad;
            this.slot = slot;
        }

        boolean lives() {
            return !this.body.m_213877_() && this.body.m_6084_();
        }

        /** Won over by a player since it came ashore: it goes with them, and out of the ranks. */
        boolean wonOver() {
            return this.where == Where.ASHORE && !this.body.leader().isEmpty();
        }
    }

    /** A squad ashore: its people, its column, where it is off to, and whether it is searching there. */
    private static final class Squad {
        final int number;
        final List<Man> men = new ArrayList<>();
        final Column column = new Column();
        double[] musters;
        double[] goal;
        final List<double[]> been = new ArrayList<>();
        boolean marching;
        boolean searching;
        long since;
        long legAt;
        /** How far its goal was when the leader set out on this leg, and how many legs in a row have brought it no nearer. */
        double left = Double.MAX_VALUE;
        int stalls;
        long seenAt;
        double lastX;
        double lastZ;
        double pace;

        Squad(int number) {
            this.number = number;
        }

        Man leader() {
            for (Man m : this.men) {
                if (m.where == Where.ASHORE && m.lives()) {
                    return m;
                }
            }
            return null;
        }
    }

    private static final class Landing {
        final long id;
        final UUID player;
        final long island;
        final int heat;
        Phase phase = Phase.LOOKING;
        long since;
        final long began;
        int tier;
        Berth berth;
        String hull;
        Berth.Place place;
        FleetShip ship;
        Gangway gangway;
        final List<Man> men = new ArrayList<>();
        final List<Squad> squads = new ArrayList<>();
        /** How many of the party have been called to her deck, and the spots taken there. */
        int called;
        final List<Integer> taken = new ArrayList<>();
        /** Where they came ashore. */
        double[] foot;
        long next;
        double nearest = Double.MAX_VALUE;
        long nearer;

        Landing(long id, UUID player, long island, int heat, long now) {
            this.id = id;
            this.player = player;
            this.island = island;
            this.heat = heat;
            this.since = now;
            this.began = now;
            this.tier = LandingRules.tier(heat);
        }

        void phase(Phase phase, long now) {
            this.phase = phase;
            this.since = now;
        }
    }

    private static final List<Landing> LANDINGS = WorldMemory.of(new ArrayList<>());
    /** Everybody of a landing's party, by his entity's number. */
    private static final Map<Integer, Man> MEN = WorldMemory.of(new HashMap<>());
    /** When the next ship may set out for each player. */
    private static final Map<UUID, Long> AGAIN = WorldMemory.of(new HashMap<>());
    private static long serial;

    private LandingServer() {
    }

    // ------------------------------------------------------------------------------------------------------ sent

    /** The heat of {@code island}, where {@code player} is, asks for a ship: now and then, the hotter the likelier, one sets out. */
    static void consider(ServerLevel level, ServerPlayer player, long island, int heat, long now) {
        if (level.m_213780_().m_188500_() >= LandingRules.chance(heat) || !free(level, player, now) || now < AGAIN.getOrDefault(player.m_20148_(), 0L)
            || !Activity.active(player)) {
            return;
        }
        LANDINGS.add(new Landing(++serial, player.m_20148_(), island, WantedRules.level(heat), now));
    }

    /** {@code /hp warship}: one sent now: what keeps her from it, or "". */
    static String order(ServerPlayer player) {
        if (!(player.m_9236_() instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return "No warship comes here.";
        }
        long island = WantedRules.island(player.m_20185_(), player.m_20189_());
        if (Realm.lord(player)) {
            return "The Marines have no business on your own island.";
        }
        if (!free(level, player, level.m_46467_())) {
            return "One is under way already, or you are at sea.";
        }
        if (WantedServer.heat(player, island) < LandingRules.LEAST) {
            WantedServer.set(player, 40);
        }
        LANDINGS.add(new Landing(++serial, player.m_20148_(), island, WantedRules.level(WantedServer.heat(player, island)), level.m_46467_()));
        return "";
    }

    private static boolean free(ServerLevel level, ServerPlayer player, long now) {
        if (LANDINGS.size() >= LandingRules.MOST || level.m_46472_() != Level.f_46428_ || !level.m_46469_().m_46207_(GameRules.f_46134_)
            || Decks.aboard(player) != null) {
            return false;
        }
        for (Landing l : LANDINGS) {
            if (l.player.equals(player.m_20148_())) {
                return false;
            }
        }
        return true;
    }

    /** What {@code player}'s gauge shows of the ship sent for them. */
    static int shown(ServerPlayer player) {
        for (Landing l : LANDINGS) {
            if (l.player.equals(player.m_20148_())) {
                return LandingRules.shown(l.phase);
            }
        }
        return LandingRules.NONE;
    }

    /** The ship that lies at the shore for {@code player}, her Marines off her, or null. */
    static FleetShip lying(ServerPlayer player) {
        for (Landing l : LANDINGS) {
            if (l.player.equals(player.m_20148_()) && l.phase == Phase.ASHORE && l.ship != null && !l.ship.m_213877_() && l.ship.solid()) {
                return l.ship;
            }
        }
        return null;
    }

    /** The ships are about to fire: whoever leads a squad ashore for {@code player} calls it out. */
    static void warns(ServerPlayer player, long now) {
        for (Landing l : LANDINGS) {
            if (l.player.equals(player.m_20148_())) {
                for (Squad q : l.squads) {
                    Man lead = q.leader();
                    if (lead != null) {
                        Minds.voice(lead.body, "shells", 1.0, now);
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ its course

    @SubscribeEvent
    public static void landingTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || LANDINGS.isEmpty() || !(event.level instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return;
        }
        long now = level.m_46467_();
        for (Landing l : new ArrayList<>(LANDINGS)) {
            if (l.phase == Phase.LOOKING) {
                look(level, l, now);
            } else if (l.phase == Phase.COMING) {
                comes(level, l, now);
            } else if (now % 5L == 0L) {
                step(level, l, now);
            }
            if (l.phase == Phase.OVER) {
                over(l, now);
            }
        }
    }

    private static void over(Landing l, long now) {
        LANDINGS.remove(l);
        AGAIN.put(l.player, now + LandingRules.again(l.heat * WantedRules.PER_LEVEL));
        for (Man m : l.men) {
            leave(m);
        }
    }

    /** {@code m} is of no landing any more: a Marine as any other. */
    private static void leave(Man m) {
        MEN.remove(m.body.m_19879_(), m);
        if (!m.body.m_213877_()) {
            m.body.getPersistentData().m_128473_(MARK);
            m.body.drill(SeaFighter.FREE);
            m.body.m_20242_(false);
        }
    }

    /** The player they come for, if they are at the game and in this world. */
    private static ServerPlayer wanted(ServerLevel level, Landing l) {
        return level.m_46003_(l.player) instanceof ServerPlayer p && p.m_6084_() ? p : null;
    }

    /** The search for a berth, one bearing a tick; then she sets out, or a smaller one is tried, or they come on foot. */
    private static void look(ServerLevel level, Landing l, long now) {
        ServerPlayer player = wanted(level, l);
        if (player == null) {
            l.phase(Phase.OVER, now);
            return;
        }
        if (l.berth == null) {
            l.hull = SeaShipsServer.hull(false, l.tier);
            ShipType bare = l.hull == null ? null : ShipTypes.get(l.hull);
            if (bare == null) {
                afoot(level, l, player, now);
                return;
            }
            ShipType t = ShipTypes.fitted(bare, bare.slots.stream().map(ShipType.Slot::socket).toList());
            l.berth = new Berth(new Ground(level), new Berth.Hull(Math.max(-t.minZ, t.maxZ), Math.max(-t.minX, t.maxX), (int) Math.ceil(-t.minY) + 1,
                t.deckY + 0.6), player.m_20185_(), player.m_20189_(), level.m_213780_().m_188500_() * Math.PI * 2.0);
        }
        if (!l.berth.step()) {
            return;
        }
        int[] town = town(level, l.island);
        int tried = 0;
        for (Berth.Place p : l.berth.found(p -> worth(level, p, town))) {
            if (++tried > 6) {
                break;
            }
            FleetShip ship = launch(level, l, p);
            if (ship != null) {
                l.ship = ship;
                l.place = p;
                l.foot = new double[] {p.footX(), p.footY(), p.footZ()};
                l.phase(Phase.COMING, now);
                l.nearer = now;
                return;
            }
        }
        l.berth = null;
        if (--l.tier < 1) {
            afoot(level, l, player, now);
        }
    }

    /** What a berth is worth: one she comes to unseen, by a long run, near the village. */
    private static double worth(ServerLevel level, Berth.Place p, int[] town) {
        double far = town == null ? 0.0 : Math.hypot(p.footX() - town[0], p.footZ() - town[1]);
        return (Arrivals.unseen(level, p.fromX(), p.fromZ(), 40.0) ? 2.0 : 0.0) + p.run() / 76.0 - far / 120.0;
    }

    /** She is put to sea where her run in begins, if nothing lies there nor in her berth; null where she cannot be. */
    private static FleetShip launch(ServerLevel level, Landing l, Berth.Place p) {
        for (ServerPlayer other : level.m_6907_()) {
            if (Math.hypot(other.m_20185_() - p.fromX(), other.m_20189_() - p.fromZ()) < 40.0) {
                return null; // never under anyone's nose
            }
        }
        double y = SeaShipsServer.surface(level, p.fromX(), p.fromZ());
        if (Double.isNaN(y)) {
            return null;
        }
        FleetShip ship = SeaShipsServer.launch(level, l.hull, p.fromX(), y, p.fromZ(), p.yaw(), false, SeaShips.HUNTING, level.m_213780_());
        if (ship == null) {
            return null;
        }
        for (double d = 0.0; d <= p.run() - 8.0; d += 8.0) {
            // (her bow along (-sin yaw, cos yaw): from her berth back out along her run)
            if (ship.blocked(level, new Frame(p.x() + Math.sin(p.yaw()) * d, y, p.z() - Math.cos(p.yaw()) * d, p.yaw())) > 0) {
                ship.vanish(level);
                return null;
            }
        }
        ship.pilot(p.yaw());
        return ship;
    }

    /** No shore for a ship near them: a squad marches in from where nobody looks. */
    private static void afoot(ServerLevel level, Landing l, ServerPlayer player, long now) {
        double[] spot = Arrivals.hidden(level, player, WantedRules.NEAR, WantedRules.FAR, level.m_213780_());
        if (spot == null) {
            l.phase(Phase.OVER, now);
            return;
        }
        RandomSource random = level.m_213780_();
        FightingStyle[] styles = SeaRules.styles(Faction.MARINE);
        for (int i = 0; i < Math.min(LandingRules.party(l.heat), LandingRules.SQUAD * 2); i++) {
            double x = spot[0] + (random.m_188500_() - 0.5) * 6.0;
            double z = spot[1] + (random.m_188500_() - 0.5) * 6.0;
            SeaFighter made = Arrivals.unseen(level, x, z, WantedRules.NEAR) ? SeaSpawner.place(level, Faction.MARINE, x, z,
                SeaRules.look(LandingRules.rank(l.heat, i), random.m_188503_(16)), styles[random.m_188503_(styles.length)], false) : null;
            if (made != null) {
                Man m = enlist(l, made, i / LandingRules.SQUAD, null);
                m.where = Where.ASHORE;
            }
        }
        l.foot = new double[] {spot[0], player.m_20186_(), spot[1]};
        l.phase(l.men.isEmpty() ? Phase.OVER : Phase.ASHORE, now);
    }

    private static Man enlist(Landing l, SeaFighter body, int squad, double[] slot) {
        while (l.squads.size() <= squad) {
            l.squads.add(new Squad(l.squads.size()));
        }
        Man m = new Man(l, body, squad, slot);
        l.men.add(m);
        l.squads.get(squad).men.add(m);
        MEN.put(body.m_19879_(), m);
        body.getPersistentData().m_128356_(MARK, l.id);
        return m;
    }

    /** She comes in: under sail along her run, her way taken off her in time, her anchor down in her berth. */
    private static void comes(ServerLevel level, Landing l, long now) {
        FleetShip s = l.ship;
        if (s.m_213877_() || !s.solid()) {
            l.phase(Phase.OVER, now);
            return;
        }
        if (!s.mustered) {
            l.nearer = now; // her crew is still going to its posts
        }
        boolean all = l.called >= LandingRules.party(l.heat);
        if (!all && s.mustered && now % LandingRules.MUSTER_EVERY == 0L) {
            musters(level, l);
        }
        double dx = l.place.x() - s.frame.x;
        double dz = l.place.z() - s.frame.z;
        double left = -Math.sin(l.place.yaw()) * dx + Math.cos(l.place.yaw()) * dz;
        if (left < l.nearest - 0.25) {
            l.nearest = left;
            l.nearer = now;
        }
        boolean stuck = now - l.nearer > 200L;
        if (left <= 0.6 && s.motion.speed < 0.04 || stuck && left < 4.0) {
            s.motion.sails = 0;
            s.motion.anchored = true;
            s.adrift = true;
            if (s.motion.still() && all) {
                l.gangway = gangway(level, s, l.place.side());
                if (l.gangway == null) {
                    castOff(l);
                    l.phase(Phase.LEAVING, now);
                    return;
                }
                FleetSounds.at(level, s.frame.x, s.frame.y, s.frame.z, FleetSounds.ANCHOR, 2.0F, 0.9F);
                s.gangway(l.gangway, true);
                l.phase(Phase.LOWERING, now);
            }
            return;
        }
        if (stuck || now - l.since > LandingRules.SAILS_IN) {
            castOff(l);
            l.phase(Phase.LEAVING, now); // something lies in her way, or nobody is left at her helm
            return;
        }
        if (!s.helmManned(level)) {
            s.motion.sails = 0;
            return;
        }
        double stops = s.motion.speed * s.motion.speed / (2.0 * ShipMotion.DECEL);
        int sails = left <= stops + 0.3 ? s.motion.speed < 0.02 ? 1 : 0 : ShipMotion.SAILS_MAX;
        if (s.motion.sails != sails) {
            s.motion.sails = sails;
            s.motion.anchored = false;
        }
    }

    /**
     * The next of her Marines stands to on the landward side of her deck, two rows of them along her rail, the first squad's leader by the
     * gangway. One at a time (LandingRules.MUSTER_EVERY): a party made in a single tick held up the world, and every game near it had to
     * dress all of them in one frame.
     */
    private static void musters(ServerLevel level, Landing l) {
        FleetShip s = l.ship;
        DeckNav nav = DeckNav.of(s.type);
        if (nav == null) {
            return;
        }
        RandomSource random = level.m_213780_();
        FightingStyle[] styles = SeaRules.styles(Faction.MARINE);
        int side = l.place.side();
        int i = l.called++;
        int node = -1;
        for (int k = 0; k < 40 && node < 0; k++) {
            int row = (i + k) % 2;
            double z = ((i + k) / 2 + 1) / 2 * 1.25 * (((i + k) / 2) % 2 == 0 ? 1 : -1);
            double x = side * (s.type.halfWidth(z, s.type.deckY) - 1.7 - row * 1.15);
            int at = nav.nearest(x, s.type.deckY, z, 0.5);
            node = at < 0 || !nav.firm[at] || Math.abs(nav.ny[at] - s.type.deckY) > 0.6 || crowded(nav, l.taken, at) ? -1 : at;
        }
        SeaFighter body = node < 0 ? null : com.hexhaki.piece.PieceEntities.MARINE.get().m_20615_(level);
        if (body == null) {
            return; // no room left on her deck for one more
        }
        double[] w = new double[3];
        s.frame.toWorld(nav.nx[node], nav.ny[node] + 0.01, nav.nz[node], w);
        double[] out = new double[3];
        s.frame.vecToWorld(side, 0.0, 0.0, out);
        float yaw = (float) Math.toDegrees(Math.atan2(-out[0], out[2]));
        body.m_7678_(w[0], w[1], w[2], yaw, 0.0F);
        body.m_5616_(yaw);
        body.setup(SeaRules.look(LandingRules.rank(l.heat, i), random.m_188503_(16)), styles[random.m_188503_(styles.length)]);
        body.getPersistentData().m_128359_(SeaShipsServer.CREW, s.m_20148_().toString());
        Man m = enlist(l, body, i / LandingRules.SQUAD, new double[] {nav.nx[node], nav.ny[node], nav.nz[node], yaw});
        level.m_7967_(body);
        MEN.put(body.m_19879_(), m);
        s.crew.add(body.m_20148_());
        s.officers.add(body.m_20148_()); // (none of them mans a gun: her own crew does)
        body.drill(SeaFighter.STANDS);
        l.taken.add(node);
    }

    private static boolean crowded(DeckNav nav, List<Integer> taken, int at) {
        for (int t : taken) {
            if (Math.hypot(nav.nx[t] - nav.nx[at], nav.nz[t] - nav.nz[at]) < 0.95) {
                return true;
            }
        }
        return false;
    }

    /**
     * Her gangway from where she lies now: over her rail on {@code side} as near amidships as there is a clear stretch of it between her
     * guns, straight out to the first ground it reaches; null where there is none.
     */
    static Gangway gangway(ServerLevel level, FleetShip s, int side) {
        Ground ground = new Ground(level);
        double[] w = new double[3];
        Gangway best = null;
        double least = Double.MAX_VALUE;
        for (double z = -7.0; z <= 7.0 + 1e-6; z += 0.5) {
            double rail = rail(s.type, side, z);
            if (Double.isNaN(rail)) {
                continue;
            }
            double x = side * s.type.halfWidth(z, s.type.deckY);
            double at = z;
            double[] foot = Gangway.footing(d -> {
                s.frame.toWorld(x + side * d, 0.0, at, w);
                int y = ground.ground((int) Math.floor(w[0]), (int) Math.floor(w[2]));
                return y == Integer.MIN_VALUE ? Double.NaN : y - s.frame.y;
            }, rail + Gangway.THICK, ground.sea() + 4 - s.frame.y, ground.sea() - s.frame.y);
            if (foot == null) {
                continue;
            }
            double cost = foot[0] + Math.abs(z) * 0.4 + Math.abs(foot[1]) * 0.5;
            if (cost < least) {
                least = cost;
                best = new Gangway(side, x, rail, z, x + side * foot[0], foot[1], z, s.type.deckY);
            }
        }
        return best;
    }

    /** The top of her bulwark on {@code side} at {@code z} (her frame), or NaN where a gun, a mast or a cabin stands in the way. */
    static double rail(ShipType t, int side, double z) {
        for (ShipType.Gun gun : t.guns) {
            ShipType.Point at = t.points.get(gun.operator());
            if (at != null && at.x() * side > 0.5 && Math.abs(at.z() - z) < 1.4) {
                return Double.NaN;
            }
        }
        double edge = t.halfWidth(z, t.deckY);
        double lo = Math.min(side * (edge - 2.0), side * (edge + 0.3));
        double hi = Math.max(side * (edge - 2.0), side * (edge + 0.3));
        double top = t.deckY + 0.1;
        for (Prism p : t.solids) {
            if (p.maxX < lo || p.minX > hi || p.maxZ < z - Gangway.WIDTH * 0.5 || p.minZ > z + Gangway.WIDTH * 0.5 || p.maxY <= t.deckY + 0.1
                || p.minY > t.deckY + 2.2) {
                continue;
            }
            top = Math.max(top, p.maxY);
        }
        return top > t.deckY + 1.6 ? Double.NaN : top;
    }

    /** The rest of it, every few ticks: the gangway down, one after another down it, their time ashore, and home again. */
    private static void step(ServerLevel level, Landing l, long now) {
        l.men.removeIf(m -> {
            if (m.lives() && !m.wonOver()) {
                return false;
            }
            leave(m);
            l.squads.get(m.squad).men.remove(m);
            return true;
        });
        FleetShip s = l.ship;
        boolean lies = s != null && !s.m_213877_() && s.solid();
        if (s != null && !lies) {
            // she is sunk, or let go of by the world: whoever is on the gangway or her deck is on his own; those ashore go on
            for (Man m : new ArrayList<>(l.men)) {
                if (m.where != Where.ASHORE) {
                    leave(m);
                    l.men.remove(m);
                    l.squads.get(m.squad).men.remove(m);
                }
            }
            l.ship = null;
            if (l.phase != Phase.RETURNING && l.phase != Phase.LEAVING) {
                l.phase(Phase.ASHORE, now);
            }
        }
        if (l.men.isEmpty() && l.phase != Phase.LEAVING) {
            castOff(l);
            l.phase(Phase.LEAVING, now); // nobody is left of them
        }
        ServerPlayer player = wanted(level, l);
        boolean done = player == null || WantedServer.heat(player, l.island) <= 0;
        switch (l.phase) {
            case LOWERING -> {
                if (now - l.since >= Gangway.LOWERS + 12) {
                    double[] w = new double[3];
                    s.frame.toWorld(l.gangway.footX, l.gangway.footY, l.gangway.footZ, w);
                    l.foot = w;
                    l.next = now;
                    lands(level, w[0], w[1], w[2]);
                    l.phase(Phase.FILING, now);
                }
            }
            case FILING -> files(level, l, now, done);
            case ASHORE -> {
                if (done || now - l.since > LandingRules.STAYS) {
                    for (Squad q : l.squads) {
                        q.searching = false;
                        q.marching = false;
                        q.goal = l.foot;
                        q.since = now;
                        Man lead = q.leader();
                        if (lead != null && lead.body.foeNow() == null) {
                            Minds.voice(lead.body, "aboard", 1.0, now);
                        }
                    }
                    l.phase(Phase.RETURNING, now);
                    return;
                }
                for (Squad q : l.squads) {
                    squad(level, l, q, player, now);
                }
            }
            case RETURNING -> returns(level, l, now);
            case LEAVING -> {
                if (s == null || s.m_213877_() || now - l.since > 400L) {
                    l.phase(Phase.OVER, now);
                }
            }
            default -> {
            }
        }
    }

    /** They file off her, one every Gangway.APART ticks; all ashore, she lies there with her gangway down until they are back. */
    private static void files(ServerLevel level, Landing l, long now, boolean done) {
        for (Squad q : l.squads) {
            squad(level, l, q, wanted(level, l), now);
        }
        boolean over = now - l.since > LandingRules.FILES_OFF;
        Man next = null;
        boolean busy = false;
        for (Man m : l.men) {
            if (m.where == Where.DECK && next == null && m.body.foeNow() == null) {
                next = m;
            }
            busy |= m.where == Where.DOWN || m.where == Where.DECK;
        }
        if (!busy || over || done && next != null) {
            l.phase(Phase.ASHORE, now);
            return;
        }
        if (next == null || now < l.next || !Minds.take(MindBudget.Cost.PATH, now)) {
            return;
        }
        DeckNav nav = DeckNav.of(l.ship.type);
        if (nav == null) {
            return;
        }
        l.next = now + Gangway.APART;
        next.way = over(l, nav, next, false);
        next.length = Gangway.length(next.way);
        next.along = 0.0;
        next.where = Where.DOWN;
        next.body.m_20242_(true);
        next.body.drill(SeaFighter.MARCHES);
    }

    /** One's way from where he is on her deck over the gangway to the shore, in the world ({@code up}: back to his place there). */
    private static List<double[]> over(Landing l, DeckNav nav, Man m, boolean up) {
        List<double[]> way = new ArrayList<>();
        double[] head = l.gangway.way().get(0);
        double[] at = {m.slot[0], m.slot[1], m.slot[2]};
        if (!up) {
            l.ship.frame.toLocal(m.body.m_20185_(), m.body.m_20186_(), m.body.m_20189_(), at);
        }
        int from = nav.nearest(at[0], at[1], at[2], 1.0);
        int to = nav.nearest(head[0], head[1], head[2], 1.0);
        int[] path = nav.path(from, to);
        way.add(at);
        if (path != null) {
            for (int k = 2; k < path.length - 1; k += 3) {
                way.add(new double[] {nav.nx[path[k]], nav.ny[path[k]], nav.nz[path[k]]});
            }
        }
        way.addAll(l.gangway.way());
        if (up) {
            java.util.Collections.reverse(way);
        }
        double[] w = new double[3];
        for (int i = 0; i < way.size(); i++) {
            double[] p = way.get(i);
            l.ship.frame.toWorld(p[0], p[1], p[2], w);
            way.set(i, new double[] {w[0], w[1], w[2]});
        }
        return way;
    }

    /** Back at the gangway they go aboard one behind the other; all aboard, it goes up and she sails. */
    private static void returns(ServerLevel level, Landing l, long now) {
        boolean out = now - l.since > LandingRules.GOES_BACK;
        boolean lies = l.ship != null;
        int left = 0;
        Man next = null;
        for (Man m : new ArrayList<>(l.men)) {
            if (m.where == Where.ASHORE) {
                double off = Math.hypot(m.body.m_20185_() - l.foot[0], m.body.m_20189_() - l.foot[2]);
                if (!lies || out) {
                    if (off < 6.0 || out) {
                        leave(m); // no ship to go back to: a patrol from here on
                        l.men.remove(m);
                        l.squads.get(m.squad).men.remove(m);
                        continue;
                    }
                } else if (off < 5.0 && m.body.foeNow() == null && (next == null || off < Math.hypot(next.body.m_20185_() - l.foot[0],
                    next.body.m_20189_() - l.foot[2]))) {
                    next = m;
                }
                left++;
            } else if (m.where == Where.UP || m.where == Where.DOWN) {
                left++;
            }
        }
        if (left == 0) {
            castOff(l);
            l.phase(Phase.LEAVING, now);
            return;
        }
        if (next != null && now >= l.next && Minds.take(MindBudget.Cost.PATH, now)) {
            DeckNav nav = DeckNav.of(l.ship.type);
            if (nav != null) {
                l.next = now + Gangway.APART;
                next.way = over(l, nav, next, true);
                next.way.add(0, new double[] {next.body.m_20185_(), next.body.m_20186_(), next.body.m_20189_()});
                next.length = Gangway.length(next.way);
                next.along = 0.0;
                next.where = Where.UP;
                next.body.m_21573_().m_26573_();
                next.body.m_20242_(true);
                next.body.drill(SeaFighter.MARCHES);
            }
        }
        for (Squad q : l.squads) {
            squad(level, l, q, null, now);
        }
    }

    /** Her gangway up and her anchor with it: she is one of the sea's own ships again, and sails on along the shore. */
    private static void castOff(Landing l) {
        FleetShip s = l.ship;
        if (s == null || s.m_213877_() || !s.solid()) {
            return;
        }
        if (l.gangway != null) {
            s.gangway(l.gangway, false);
        }
        s.castOff(l.gangway == null ? 0 : Gangway.LOWERS + 10);
    }

    // ------------------------------------------------------------------------------------------------------ a squad ashore

    /** Where a squad is off to now, every few ticks: it falls in, marches, searches, falls in again. */
    private static void squad(ServerLevel level, Landing l, Squad q, ServerPlayer player, long now) {
        Man lead = q.leader();
        if (lead == null) {
            return;
        }
        q.pace = q.pace * 0.6 + Math.hypot(lead.body.m_20185_() - q.lastX, lead.body.m_20189_() - q.lastZ) / 5.0 * 0.4;
        q.lastX = lead.body.m_20185_();
        q.lastZ = lead.body.m_20189_();
        q.column.led(lead.body.m_20185_(), lead.body.m_20186_(), lead.body.m_20189_());
        if (l.phase == Phase.RETURNING) {
            q.marching = true;
            q.searching = false;
            q.goal = l.foot;
            return;
        }
        if (!q.marching && !q.searching) {
            if (q.goal == null) {
                q.goal = goal(level, l, q, player);
                q.since = now;
            }
            if (q.musters == null) {
                q.musters = musterAt(level, l, q);
                q.since = now;
            }
            boolean all = true;
            boolean near = true;
            for (Man m : q.men) {
                all &= m.where == Where.ASHORE;
                near &= m.where != Where.ASHORE || m.body.foeNow() != null || m.body.m_20280_(lead.body) < 64.0;
            }
            if (all && near && now - q.since > 30L || now - q.since > LandingRules.FALLS_IN && l.phase == Phase.ASHORE) {
                q.marching = true;
                q.since = now;
                if (lead.body.foeNow() == null) {
                    Minds.voice(lead.body, "march", 1.0, now);
                }
            }
            return;
        }
        if (q.marching && now >= q.seenAt) {
            q.seenAt = now + 160L;
            passes(level, lead.body, now);
        }
        if (q.marching && Math.hypot(lead.body.m_20185_() - q.goal[0], lead.body.m_20189_() - q.goal[2]) < 5.0 || q.marching && now - q.since > 2400L) {
            q.marching = false;
            q.searching = true;
            q.since = now;
            q.been.add(q.goal);
            for (Man m : q.men) {
                m.spot = null;
                m.looks = 0L;
            }
            if (lead.body.foeNow() == null) {
                Minds.voice(lead.body, "search", 1.0, now);
            }
        } else if (q.searching && now - q.since > LandingRules.SEARCHES) {
            q.searching = false;
            q.goal = null;
            q.musters = new double[] {lead.body.m_20185_(), lead.body.m_20186_(), lead.body.m_20189_()};
            q.since = now;
            if (lead.body.foeNow() == null) {
                Minds.voice(lead.body, "noone", 1.0, now);
            }
        }
    }

    /** Somebody of the town sees them march by, and says so. */
    private static void passes(ServerLevel level, SeaFighter lead, long now) {
        List<Civilian> near = level.m_6443_(Civilian.class, lead.m_20191_().m_82400_(12.0), c -> c.m_6084_() && !c.running() && !c.m_5803_());
        if (!near.isEmpty()) {
            Civilian one = near.get(lead.m_217043_().m_188503_(near.size()));
            one.m_21563_().m_24960_(lead, 30.0F, 30.0F);
            Minds.voice(one, "marines", 0.7, now);
        }
    }

    /** Where they fall in: a few steps up the beach from the gangway, each squad beside the last. */
    private static double[] musterAt(ServerLevel level, Landing l, Squad q) {
        if (l.ship == null || l.gangway == null) {
            Man lead = q.leader();
            return new double[] {lead.body.m_20185_(), lead.body.m_20186_(), lead.body.m_20189_()};
        }
        double[] w = new double[3];
        for (double inland = 7.5; inland >= 3.0; inland -= 1.5) {
            l.ship.frame.toWorld(l.gangway.footX + l.gangway.side * inland, 0.0, l.gangway.footZ + new double[] {0.0, 4.0, -4.0}[q.number % 3], w);
            int y = new Ground(level).ground((int) Math.floor(w[0]), (int) Math.floor(w[2]));
            if (y != Integer.MIN_VALUE && Math.abs(y - l.foot[1]) <= 3.0) {
                return new double[] {w[0], y, w[2]};
            }
        }
        return new double[] {l.foot[0], l.foot[1], l.foot[2]};
    }

    /**
     * Where a squad marches next: the first of them on the village, the others where the player was last seen; then wherever they have been
     * seen since, or somebody's house nobody has looked round yet.
     */
    private static double[] goal(ServerLevel level, Landing l, Squad q, ServerPlayer player) {
        int[] town = town(level, l.island);
        double[] seen = player == null ? null : WantedServer.seenAt(player, l.island);
        List<double[]> choices = new ArrayList<>();
        if (town != null && q.number == 0 && q.been.isEmpty() && Math.hypot(town[0] - l.foot[0], town[1] - l.foot[2]) < 260.0) {
            choices.add(new double[] {town[0], 0.0, town[1]});
        }
        if (seen != null) {
            choices.add(new double[] {seen[0], 0.0, seen[1]});
        }
        Town people = Towns.town(level, l.island);
        if (people != null) {
            List<Town.Home> homes = people.homes();
            java.util.Collections.shuffle(homes, new java.util.Random(l.id * 31L + q.number + q.been.size() * 7L));
            for (Town.Home h : homes.subList(0, Math.min(6, homes.size()))) {
                choices.add(new double[] {h.x() + 0.5, h.y(), h.z() + 0.5});
            }
        }
        for (double[] c : choices) {
            boolean been = false;
            for (double[] b : q.been) {
                been |= Math.hypot(b[0] - c[0], b[2] - c[2]) < 14.0;
            }
            if (!been && Math.hypot(c[0] - l.foot[0], c[2] - l.foot[2]) < 320.0) {
                return c;
            }
        }
        q.been.clear();
        RandomSource r = level.m_213780_();
        double[] about = seen == null ? new double[] {l.foot[0], l.foot[2]} : seen;
        return new double[] {about[0] + (r.m_188500_() - 0.5) * 48.0, 0.0, about[1] + (r.m_188500_() - 0.5) * 48.0};
    }

    /** The middle of the island's village (block x, z), or null. */
    static int[] town(ServerLevel level, long island) {
        double[] is = WantedServer.shape(level, island);
        int[] chunk = is == null ? null : VillageGround.chosen(is[0], is[1], level.m_7328_());
        return chunk == null ? null : new int[] {chunk[0] * 16 + 8, chunk[1] * 16 + 8};
    }

    // ------------------------------------------------------------------------------------------------------ one of them

    /** Whether {@code body} is one of a landing's party (npc/SeaFighter: it stands its ground, and nobody else calls it away). */
    public static boolean marked(SeaFighter body) {
        return body.getPersistentData().m_128441_(MARK);
    }

    /**
     * One of the party on his way over the gangway, whatever else is on his mind (true: he does nothing else this tick); everybody else of
     * them breaks ranks the moment he has a foe.
     */
    public static boolean drives(SeaFighter body, ServerLevel level, long now) {
        Man m = MEN.isEmpty() ? null : MEN.get(body.m_19879_());
        if (m == null || m.body != body) {
            return false;
        }
        if (m.where != Where.DOWN && m.where != Where.UP) {
            if (body.foeNow() != null) {
                body.drill(SeaFighter.FREE);
            }
            return false;
        }
        if (m.landing.ship == null || m.landing.ship.m_213877_() || !m.landing.ship.solid()) {
            body.m_20242_(false);
            return false;
        }
        double left = m.length - m.along;
        double gap = Double.MAX_VALUE;
        for (Man o : m.landing.men) {
            if (o != m && o.where == m.where && o.length - o.along < left) {
                gap = Math.min(gap, left - (o.length - o.along));
            }
        }
        double pace = Math.min(Gangway.PACE, Math.max(0.0, gap - 1.05));
        m.along += pace;
        double[] at = new double[5];
        Gangway.at(m.way, m.along, at);
        body.m_21573_().m_26573_();
        body.m_20334_(0.0, 0.0, 0.0);
        body.f_19789_ = 0.0F;
        body.m_6034_(at[0], at[1], at[2]);
        turn(body, Math.toDegrees(Math.atan2(-at[3], at[4])), 14.0F);
        body.drill(pace > 0.02 ? SeaFighter.MARCHES : SeaFighter.STANDS);
        if (m.along < m.length) {
            return true;
        }
        body.m_20242_(false);
        FleetShip ship = m.landing.ship;
        if (m.where == Where.DOWN) {
            m.where = Where.ASHORE;
            ship.signOff(body);
            body.getPersistentData().m_128473_(SeaShipsServer.CREW);
        } else {
            m.where = Where.BACK;
            ship.crew.add(body.m_20148_());
            ship.officers.add(body.m_20148_());
            body.getPersistentData().m_128359_(SeaShipsServer.CREW, ship.m_20148_().toString());
            body.drill(SeaFighter.STANDS);
        }
        return true;
    }

    /** With no foe: at attention on her deck, in his place in the column, or searching where it has marched to. True: he does nothing else. */
    public static boolean marches(SeaFighter body, ServerLevel level, long now) {
        Man m = MEN.isEmpty() ? null : MEN.get(body.m_19879_());
        if (m == null || m.body != body) {
            return false;
        }
        if (m.where == Where.DECK || m.where == Where.BACK) {
            body.drill(SeaFighter.STANDS);
            if (m.slot != null && m.landing.ship != null) {
                double[] out = new double[3];
                m.landing.ship.frame.vecToWorld(m.landing.place.side(), 0.0, 0.0, out);
                turn(body, Math.toDegrees(Math.atan2(-out[0], out[2])), 10.0F);
            }
            return true;
        }
        if (m.where != Where.ASHORE) {
            return true;
        }
        Squad q = m.landing.squads.get(m.squad);
        Man lead = q.leader();
        if (lead == null) {
            return false;
        }
        if (q.searching) {
            searches(level, q, m, now);
            return true;
        }
        if (m == lead) {
            leads(level, q, m, now);
        } else {
            follows(level, q, lead, m, now);
        }
        return true;
    }

    /** The leader: to where they fall in, and then on at a march, a leg at a time, no faster than his people keep up. */
    private static void leads(ServerLevel level, Squad q, Man m, long now) {
        SeaFighter body = m.body;
        double[] to = q.marching ? q.goal : q.musters;
        if (to == null) {
            stands(body);
            return;
        }
        double dx = to[0] - body.m_20185_();
        double dz = to[2] - body.m_20189_();
        double l = Math.hypot(dx, dz);
        double behind = 0.0;
        for (Man o : q.men) {
            if (o != m && o.where == Where.ASHORE && o.body.foeNow() == null) {
                behind = Math.max(behind, Math.sqrt(o.body.m_20280_(body)));
            }
        }
        if (l < 1.2 || q.marching && behind > 14.0 && behind < 40.0) {
            q.left = Double.MAX_VALUE;
            stands(body);
            return;
        }
        body.drill(SeaFighter.MARCHES);
        boolean idle = body.m_21573_().m_26571_();
        if ((idle ? now >= q.legAt - 15L : now >= q.legAt) && Minds.take(MindBudget.Cost.PATH, now)) {
            q.legAt = now + 40L;
            q.stalls = q.left - l < 0.8 ? q.stalls + 1 : 0;
            q.left = l;
            double step = Math.min(l, 24.0);
            double gx = body.m_20185_() + dx / l * step;
            double gz = body.m_20189_() + dz / l * step;
            if (q.stalls >= 2) {
                // no way straight on: round it, to one side or the other
                q.stalls = 0;
                q.left = Double.MAX_VALUE;
                q.legAt = now + 100L;
                double a = (level.m_213780_().m_188499_() ? 1.0 : -1.0) * (0.7 + level.m_213780_().m_188500_() * 0.8);
                gx = body.m_20185_() + (dx * Math.cos(a) - dz * Math.sin(a)) / l * 12.0;
                gz = body.m_20189_() + (dx * Math.sin(a) + dz * Math.cos(a)) / l * 12.0;
            }
            int gy = level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(gx), (int) Math.floor(gz));
            body.m_21573_().m_26519_(gx, gy, gz, speed(body, Column.PACE));
        }
    }

    /** One of the others: his place behind the leader, walked to as the leader walked it; a way of his own only when he has lost it. */
    private static void follows(ServerLevel level, Squad q, Man lead, Man m, long now) {
        SeaFighter body = m.body;
        double[] at = new double[5];
        int place = 0;
        for (Man o : q.men) {
            if (o == m) {
                break;
            }
            place += o != lead && o.where == Where.ASHORE ? 1 : 0;
        }
        q.column.place(place, lead.body.m_20185_(), lead.body.m_20186_(), lead.body.m_20189_(), at);
        double dx = at[0] - body.m_20185_();
        double dz = at[2] - body.m_20189_();
        double off = Math.hypot(dx, dz);
        if (off < m.off - 0.2 || off < 0.8) {
            m.off = off;
            m.nearer = now;
        }
        if (off > 5.0 || off > 1.4 && now - m.nearer > 40L) {
            body.drill(SeaFighter.MARCHES);
            if (now % 5L == Math.floorMod(body.m_19879_(), 5)) {
                m.pace.go(body, at[0], at[1], at[2], speed(body, Column.PACE * 1.7), now, 20);
                m.off = off;
            }
            return;
        }
        if (!body.m_21573_().m_26571_()) {
            body.m_21573_().m_26573_();
        }
        double ahead = dx * at[3] + dz * at[4];
        double pace = q.pace * Column.pace(ahead) + (q.pace < 0.03 && off > 0.35 ? 0.07 : 0.0);
        if (pace < 0.02) {
            stands(body);
            turn(body, Math.toDegrees(Math.atan2(-at[3], at[4])), 12.0F);
            return;
        }
        body.drill(SeaFighter.MARCHES);
        double reach = q.pace < 0.03 ? 0.0 : 1.2;
        body.m_21566_().m_6849_(at[0] + at[3] * reach, at[1], at[2] + at[4] * reach, speed(body, Math.min(0.24, pace)));
    }

    /** Searching: a corner of his own near where they stopped, a good look round it, and on to the next. */
    private static void searches(ServerLevel level, Squad q, Man m, long now) {
        SeaFighter body = m.body;
        body.drill(SeaFighter.FREE);
        if (m.spot != null && now < m.looks) {
            return; // looking about
        }
        if (m.spot != null && m.looks == 0L) {
            if (Math.hypot(m.spot[0] - body.m_20185_(), m.spot[2] - body.m_20189_()) < 2.0 || body.m_21573_().m_26571_()) {
                m.looks = now + 50L + level.m_213780_().m_188503_(40);
                body.m_21573_().m_26573_();
                body.looksAbout(true);
            }
            return;
        }
        if (!Minds.take(MindBudget.Cost.PATH, now)) {
            return;
        }
        body.looksAbout(false);
        RandomSource r = level.m_213780_();
        double a = r.m_188500_() * Math.PI * 2.0;
        double d = 5.0 + r.m_188500_() * 14.0;
        double x = q.goal[0] + Math.cos(a) * d;
        double z = q.goal[2] + Math.sin(a) * d;
        int y = level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
        m.spot = new double[] {x, y, z};
        m.looks = 0L;
        body.m_21573_().m_26519_(x, y, z, speed(body, 0.15));
    }

    private static void stands(SeaFighter body) {
        body.drill(SeaFighter.STANDS);
        body.m_21573_().m_26573_();
        body.m_21566_().m_24988_(0.0F, 0.0F);
    }

    /** The share of its own speed at which {@code body} goes {@code pace} blocks a tick over open ground (the game's walk: its square, over 0.454). */
    static double speed(SeaFighter body, double pace) {
        double own = body.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22279_);
        return Math.sqrt(Math.max(0.0, pace) * 0.454) / Math.max(0.05, own);
    }

    /** {@code degrees} as -180 to 180. */
    static double wrap(double degrees) {
        double d = degrees % 360.0;
        return d >= 180.0 ? d - 360.0 : d < -180.0 ? d + 360.0 : d;
    }

    private static void turn(SeaFighter body, double yaw, float most) {
        float d = (float) wrap(yaw - body.m_146908_());
        float next = body.m_146908_() + Math.max(-most, Math.min(most, d));
        body.m_146922_(next);
        body.f_20883_ = next;
        body.f_20885_ = next;
    }

    // ------------------------------------------------------------------------------------------------------ the ground

    /** The world as the search for a berth asks for it; nothing of it is ever loaded to look. */
    private record Ground(ServerLevel level) implements Berth.Shore {
        @Override
        public int depth(int x, int z) {
            return SeaShipsServer.depth(this.level, x + 0.5, z + 0.5);
        }

        @Override
        public int sea() {
            return this.level.m_5736_();
        }

        @Override
        public int ground(int x, int z) {
            if (!this.level.m_46749_(new BlockPos(x, this.sea(), z))) {
                return Integer.MIN_VALUE;
            }
            int y = this.level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockState under = this.level.m_8055_(new BlockPos(x, y - 1, z));
            if (under.m_60819_().m_205070_(FluidTags.f_13131_)) {
                int floor = this.level.m_6924_(Heightmap.Types.OCEAN_FLOOR, x, z);
                return y - floor <= 1 ? floor : Integer.MIN_VALUE; // knee deep: they wade
            }
            return under.m_60795_() || !under.m_60819_().m_76178_() ? Integer.MIN_VALUE : y;
        }
    }

    /** A Marine back from the world's save, of a landing long over: a Marine as any other. */
    @SubscribeEvent
    public static void landingJoins(EntityJoinLevelEvent event) {
        if (event.getLevel().f_46443_ || !(event.getEntity() instanceof SeaFighter body) || !marked(body)) {
            return;
        }
        long id = body.getPersistentData().m_128454_(MARK);
        for (Landing l : LANDINGS) {
            if (l.id == id) {
                for (Man m : l.men) {
                    if (m.body.m_20148_().equals(body.m_20148_()) && m.body == body) {
                        return;
                    }
                }
            }
        }
        body.getPersistentData().m_128473_(MARK);
        body.m_20242_(false);
    }

    /** A gangway's foot comes down: a knock of wood on the shore, water thrown up where it is wet. */
    private static void lands(ServerLevel level, double x, double y, double z) {
        level.m_6263_(null, x, y, z, net.minecraft.sounds.SoundEvent.m_262824_(new net.minecraft.resources.ResourceLocation("minecraft", "block.wood.place")), net.minecraft.sounds.SoundSource.NEUTRAL, 1.6F, 0.6F);
        boolean wet = level.m_8055_(BlockPos.m_274561_(x, y + 0.2, z)).m_60819_().m_205070_(FluidTags.f_13131_);
        level.m_8767_(wet ? ParticleTypes.f_123769_ : ParticleTypes.f_123796_, x, y + 0.2, z, wet ? 14 : 8, 0.6, 0.1, 0.6, 0.03);
    }
}
