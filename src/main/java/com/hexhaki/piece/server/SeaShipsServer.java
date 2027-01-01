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
import com.hexhaki.piece.fleet.CrewPosts;
import com.hexhaki.piece.fleet.DeckNav;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.Figureheads;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.SeaFlags;
import com.hexhaki.piece.fleet.SeaShips;
import com.hexhaki.piece.fleet.ShipLook;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaRules;
import com.hexhaki.piece.style.FightingStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.3.8, the sea's own ships, the server's half (fleet/SeaShips: the numbers): now and then, round each player out at sea, a pirate crew
 * or a Marine ship comes up over the horizon. Her hull is one of her side's three (the smallest most often, the biggest the rarest),
 * fitted with every gun and fitting she takes, her rig, livery, sail cloth and figurehead picked at random, her flag her crew's own
 * (fleet/SeaFlags), her name too; her crew (npc/SeaFighter, her side's) stands about her decks. She sails on her own (FleetShip.natural:
 * she cruises, turning away from land and other hulls), and no player may ever take her helm, her guns, her chests, her beds or her
 * fittings. She goes with her crew once no player has been near her a while, and neither she nor they are ever saved: the world
 * letting go of her waters, they are gone.
 *
 * <p>6.0.7: a ship comes only to a player sailing (server/Activity.sailing: aboard a ship under way and at the game), and the clock that
 * brings her runs only while they sail: a ship at anchor, at rest or left by a player away from the game draws none.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class SeaShipsServer {
    private static final Map<UUID, Long> NEXT = WorldMemory.of(new HashMap<>());

    private SeaShipsServer() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return;
        }
        long now = level.m_46467_();
        if (now % 20L != 0L) {
            return;
        }
        clear(level);
        if (!level.m_46469_().m_46207_(GameRules.f_46134_)) {
            return;
        }
        RandomSource random = level.m_213780_();
        for (ServerPlayer p : level.m_6907_()) {
            if (p.m_5833_()) {
                continue;
            }
            if (!Activity.sailing(p)) {
                NEXT.put(p.m_20148_(), now + SeaShips.TRY_EVERY); // 6.0.7: the clock runs only under sail: none comes to a ship at rest
                continue;
            }
            Long next = NEXT.get(p.m_20148_());
            if (next == null || now >= next + SeaShips.TRY_EVERY * 2L) {
                NEXT.put(p.m_20148_(), now + SeaShips.TRY_EVERY);
                continue;
            }
            if (now < next) {
                continue;
            }
            NEXT.put(p.m_20148_(), now + SeaShips.TRY_EVERY);
            // 5.4.2: the likelier the hotter it is for them there; 5.5.1: the open sea too, less often than by an island
            int heat = WantedServer.level(p);
            double chance = SeaShips.chance(heat);
            if (random.m_188500_() < chance && (random.m_188500_() < SeaShips.OPEN_SEA || nearLand(level, p.m_20185_(), p.m_20189_()))) {
                near(level, p, random, heat);
            }
        }
    }

    /**
     * The sea's own ships whose time here is over taken off it, each with her crew (fleet/SeaShips.over): the ones on their way out once
     * they are far enough off with nobody looking, and the ones, wrecks too, that lie where the world moves nothing any more. Asked here,
     * not by the ship herself: out there nothing of hers runs.
     */
    private static void clear(ServerLevel level) {
        for (FleetShip s : List.copyOf(Decks.ships(level))) {
            if (!s.natural || s.m_213877_()) {
                continue;
            }
            int still = s.still();
            if (still < SeaShips.FROZEN && s.leaving() < 0 || s.errand() && !s.sinking()) {
                continue;
            }
            double off = Double.MAX_VALUE;
            boolean seen = false;
            for (ServerPlayer p : level.m_6907_()) {
                if (!p.m_5833_()) {
                    double dx = s.frame.x - p.m_20185_();
                    double dz = s.frame.z - p.m_20189_();
                    off = Math.min(off, Math.hypot(dx, dz));
                    seen |= Arrivals.inView(p.m_20154_(), dx, s.frame.y + 4.0 - p.m_20188_(), dz);
                }
            }
            if (SeaShips.over(off, still, seen, s.sinking() ? -1 : s.leaving())) {
                s.vanish(level);
            }
        }
    }

    /** One is sent here on an errand of the Navy's: the passers-by about (x, z) in no fight make room, and stand out to sea. */
    static void makeRoom(ServerLevel level, double x, double z) {
        for (FleetShip s : Decks.ships(level)) {
            if (s.natural && s.solid() && !s.errand() && !s.fights() && Math.hypot(s.frame.x - x, s.frame.z - z) < SeaShips.AROUND) {
                s.leave();
            }
        }
    }

    /**
     * A player leaving: their timer forgotten; sitting aboard one of the sea's own ships, stood up first (the game would otherwise keep the
     * ship a player leaves riding in their own save, and she would come back with them: she is never saved).
     */
    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        NEXT.remove(event.getEntity().m_20148_());
        if (event.getEntity().m_20202_() instanceof FleetShip s && s.natural) {
            event.getEntity().m_8127_();
        }
    }

    /**
     * A ship for the sea round {@code p}, if they are out at sea and the sea round them has room for one; the ship, or null. 5.4.2: a
     * Marine one the likelier the hotter ({@code heat}: its level) it is for them (SeaShips.marine).
     */
    public static FleetShip near(ServerLevel level, ServerPlayer p, RandomSource random, int heat) {
        if (!atSea(level, p.m_20185_(), p.m_20189_()) && Decks.aboard(p) == null) {
            return null;
        }
        BlockPos home = level.m_220360_();
        if (Math.hypot(p.m_20185_() - home.m_123341_(), p.m_20189_() - home.m_123343_()) < SeaShips.HOME) {
            return null;
        }
        int all = 0;
        int around = 0;
        for (FleetShip s : Decks.ships(level)) {
            if (s.natural && s.m_6084_() && s.solid()) { // (a wreck is no ship any more)
                all++;
                if (Math.hypot(s.frame.x - p.m_20185_(), s.frame.z - p.m_20189_()) < SeaShips.AROUND) {
                    around++;
                }
            }
        }
        if (all >= SeaShips.MOST || around >= SeaShips.MOST_AROUND) {
            return null;
        }
        boolean pirate = SeaShips.pirate(random.m_188500_(), heat);
        int kind = SeaShips.kind(random.m_188500_(), random.m_188500_(), heat);
        if (!pirate && kind == SeaShips.HUNTING && warships(level, p) >= com.hexhaki.piece.wanted.WantedRules.warships(heat)) {
            kind = SeaShips.PASSING; // enough are after them already: this one has other business
        }
        int tier = SeaShips.tier(SeasServer.sea(level, p.m_20185_(), p.m_20189_()), random.m_188500_());
        if (kind == SeaShips.CIVILIAN) {
            tier = Math.min(tier, 2); // 5.5.1: a passenger ship is a sloop or a brig, never a flagship
        }
        String id = hull(pirate, tier);
        if (id == null) {
            return null;
        }
        ShipType bare = ShipTypes.get(id);
        for (int attempt = 0; attempt < 8; attempt++) {
            double angle = random.m_188500_() * Math.PI * 2.0;
            double d = SeaShips.NEAR + random.m_188500_() * (SeaShips.FAR - SeaShips.NEAR);
            double x = p.m_20185_() + Math.cos(angle) * d;
            double z = p.m_20189_() + Math.sin(angle) * d;
            if (seen(level, x, z) || !open(level, bare, x, z)) {
                continue;
            }
            double y = surface(level, x, z);
            if (Double.isNaN(y)) {
                continue;
            }
            FleetShip ship = launch(level, id, x, y, z, random.m_188500_() * Math.PI * 2.0, pirate, kind, random);
            if (ship != null) {
                return ship;
            }
        }
        return null;
    }

    /** How many Marine warships about {@code p} are out for whoever the Navy hunts, whatever sent them (WantedRules.warships). */
    static int warships(ServerLevel level, ServerPlayer p) {
        int n = 0;
        for (FleetShip s : Decks.ships(level)) {
            if (s.natural && s.type != null && !"pirate".equals(s.type.side) && s.seaKind == SeaShips.HUNTING && s.solid()
                && Math.hypot(s.frame.x - p.m_20185_(), s.frame.z - p.m_20189_()) < SeaShips.AROUND) {
                n++;
            }
        }
        return n;
    }

    /** Whether {@code body} sails with one of the sea's ships that is out for whoever her side hunts. */
    static boolean hunts(net.minecraft.world.entity.Entity body, ServerLevel level) {
        String of = sails(body) ? body.getPersistentData().m_128461_(CREW) : "";
        if (!of.isEmpty()) {
            for (FleetShip s : Decks.ships(level)) {
                if (of.equals(s.m_20148_().toString())) {
                    return s.seaKind == SeaShips.HUNTING;
                }
            }
        }
        return false;
    }

    /** Her side's hull of that tier (fleet/SeaShips.hull: never a captains' design), or null. */
    static String hull(boolean pirate, int tier) {
        return SeaShips.hull(pirate, tier);
    }

    /**
     * Whether an island lies near (x, z): of the columns looked at round it (16 bearings, every 24 blocks out to SeaShips.ISLAND_NEAR, only
     * where the world is loaded), at least SeaShips.LAND_SEEN stand on dry ground (their floor at the sea's surface or above it).
     */
    static boolean nearLand(ServerLevel level, double x, double z) {
        int sea = level.m_5736_();
        int seen = 0;
        for (double d = 24.0; d <= SeaShips.ISLAND_NEAR + 1e-6; d += 24.0) {
            for (int b = 0; b < 16; b++) {
                double a = b * Math.PI / 8.0;
                BlockPos column = BlockPos.m_274561_(x + Math.cos(a) * d, sea, z + Math.sin(a) * d);
                if (!Loaded.at(level, column)) {
                    continue; // never loads the world to look
                }
                if (Loaded.height(level, Heightmap.Types.OCEAN_FLOOR, column.m_123341_(), column.m_123343_()) > sea && ++seen >= SeaShips.LAND_SEEN) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Whether (x, z) is out at sea: at least {@link SeaShips#SEA_UNDER} blocks of water under the sea's surface there. */
    static boolean atSea(ServerLevel level, double x, double z) {
        return depth(level, x, z) >= SeaShips.SEA_UNDER;
    }

    /** The water's depth under the sea's surface at (x, z) (0: land, or not loaded). */
    public static int depth(ServerLevel level, double x, double z) {
        BlockPos column = BlockPos.m_274561_(x, level.m_5736_() - 1, z);
        if (!Loaded.at(level, column)) {
            return 0;
        }
        if (!level.m_6425_(column).m_205070_(FluidTags.f_13131_)) {
            return 0;
        }
        int floor = Loaded.height(level, Heightmap.Types.OCEAN_FLOOR, column.m_123341_(), column.m_123343_());
        return Math.max(0, level.m_5736_() - floor);
    }

    /** The sea's surface at (x, z) (the water's own height, as a deed launches her), or NaN. */
    static double surface(ServerLevel level, double x, double z) {
        BlockPos column = BlockPos.m_274561_(x, level.m_5736_() - 1, z);
        FluidState fluid = level.m_6425_(column);
        return fluid.m_205070_(FluidTags.f_13131_) ? column.m_123342_() + fluid.m_76182_() : Double.NaN;
    }

    /** Whether a player stands within {@link SeaShips#NEAR} less a margin of (x, z) (she never comes up under anyone's nose). */
    static boolean seen(ServerLevel level, double x, double z) {
        for (ServerPlayer p : level.m_6907_()) {
            if (Math.hypot(p.m_20185_() - x, p.m_20189_() - z) < SeaShips.NEAR - 16.0) {
                return true;
            }
        }
        return false;
    }

    /** Whether open sea at least {@link SeaShips#DEPTH} deep lies under her whole length and beam round (x, z), with room round her. */
    static boolean open(ServerLevel level, ShipType t, double x, double z) {
        double half = Math.max(Math.abs(t.minZ), Math.abs(t.maxZ)) + SeaShips.ROOM;
        for (double dz = -half; dz <= half; dz += 4.0) {
            for (double dx = -half; dx <= half; dx += 4.0) {
                if (depth(level, x + dx, z + dz) < SeaShips.DEPTH) {
                    return false;
                }
            }
        }
        return true;
    }

    /** She is put to sea at (x, y, z) heading {@code yaw}: fitted, looked, named and crewed; null where she does not fit after all. */
    static FleetShip launch(ServerLevel level, String id, double x, double y, double z, double yaw, boolean pirate, RandomSource random) {
        return launch(level, id, x, y, z, yaw, pirate, SeaShips.HUNTING, random);
    }

    /**
     * As above, a ship of {@code kind} (SeaShips.HUNTING, PASSING, CIVILIAN). 5.5.1: a passenger ship has every slot of hers but her guns,
     * plain canvas where her hull has it, a merchant's flag (SeaFlags.civilian), a merchant's name, and her passengers for a crew ({@link #crew}: townsfolk on her deck).
     */
    static FleetShip launch(ServerLevel level, String id, double x, double y, double z, double yaw, boolean pirate, int kind,
        RandomSource random) {
        EntityType<FleetShip> type = PieceEntities.FLEET.get(id).get();
        FleetShip s = type.m_20615_(level);
        if (s == null) {
            return null;
        }
        s.place(x, y, z, yaw);
        ShipType bare = ShipTypes.get(id);
        // fully decked out: every outfit slot she has (a passenger ship: but her guns)
        for (ShipType.Slot slot : bare.slots) {
            if (kind != SeaShips.CIVILIAN || !(slot.kind().contains("cannon") || slot.kind().contains("turret"))) {
                s.installed.add(slot.socket());
            }
        }
        if (!bare.rigs.isEmpty()) {
            s.rig = bare.rigs.get(random.m_188503_(bare.rigs.size())).id();
        }
        s.livery = random.m_188503_(Math.max(1, bare.liveries.size()));
        // her crew's flag on her sails seven times in ten; plain canvas otherwise, where her hull has the plain cloth
        s.sails = random.m_188501_() < 0.3F && ShipLook.validCloth(bare, s.livery, ShipLook.PLAIN) ? ShipLook.PLAIN : ShipLook.HERALDIC;
        long seed = random.m_188505_();
        s.flag = SeaFlags.of(pirate, seed);
        s.name = SeaShips.name(pirate, seed);
        s.seaKind = kind;
        if (kind == SeaShips.CIVILIAN) {
            s.flag = SeaFlags.civilian(seed); // a merchant's flag, on her ensign and her sails: no crew's colours
            s.name = SeaShips.civilianName(seed);
            if (ShipLook.validCloth(bare, s.livery, ShipLook.PLAIN)) {
                s.sails = ShipLook.PLAIN;
            }
        }
        // a carving on her bow, one time in two (every carving fits every hull); a colossal one only on the biggest
        List<String> carvings = new ArrayList<>();
        for (Figureheads.Carving c : Figureheads.all()) {
            if (!c.colossal() || bare.tier >= 3) {
                carvings.add(c.id());
            }
        }
        if (!carvings.isEmpty() && random.m_188501_() < 0.5F) {
            s.figurehead = carvings.get(random.m_188503_(carvings.size()));
        }
        s.paint = ShipLook.originalPaint(bare);
        s.owner = null;
        s.natural = true;
        s.refit();
        if (s.blocked(level, s.frame) > 0) {
            return null;
        }
        s.crewWanted = kind == SeaShips.CIVILIAN ? SeaShips.passengers(bare.tier) : SeaShips.crew(bare.tier) + SeaShips.officers(bare.tier);
        s.crewAll = s.crewWanted;
        level.m_7967_(s);
        return s; // her crew comes aboard once her walking graph is ready (FleetShip.naturalTick: crew)
    }

    /**
     * The next of her crew, her side's, about her main deck, {@link FleetShip#crewWanted} of them still to come (FleetShip.naturalTick calls
     * it every SeaShips.BOARD_EVERY ticks: a whole crew made in one tick held the world up); nobody yet while her walking graph is not
     * ready. Their posts (fleet/CrewPosts): the first is her helmsman, put at her helm (she sails only while he is there); her officers
     * next; the rest her deckhands, who man her guns when she has a foe. She is mustered once all are aboard.
     */
    public static void crew(ServerLevel level, FleetShip s) {
        DeckNav nav = DeckNav.of(s.type);
        if (nav == null) {
            return;
        }
        RandomSource random = level.m_213780_();
        int node = deckNode(nav, s.type, random);
        if (node < 0) {
            s.crewWanted = 0;
        } else {
            double[] w = new double[3];
            s.frame.toWorld(nav.nx[node], nav.ny[node], nav.nz[node], w);
            if (s.seaKind == SeaShips.CIVILIAN) {
                passenger(level, s, w, random);
            } else {
                sailor(level, s, w, random);
            }
            s.crewWanted--;
        }
        if (s.crewWanted <= 0) {
            s.mustered = !s.crew.isEmpty();
        }
    }

    /** A firm spot of her main deck at random, -1 where she has none. */
    private static int deckNode(DeckNav nav, ShipType type, RandomSource random) {
        int n = nav.nx.length;
        int first = n == 0 ? 0 : random.m_188503_(n);
        for (int k = 0; k < 32 && n > 0; k++) {
            int i = random.m_188503_(n);
            if (nav.firm[i] && Math.abs(nav.ny[i] - type.deckY) < 0.6) {
                return i;
            }
        }
        for (int k = 0; k < n; k++) {
            int i = (first + k) % n;
            if (nav.firm[i] && Math.abs(nav.ny[i] - type.deckY) < 0.6) {
                return i;
            }
        }
        return -1;
    }

    /** One of her passengers, townsfolk of every trade about her deck (no posts: she sails on); they go with her (her crew list). */
    private static void passenger(ServerLevel level, FleetShip s, double[] w, RandomSource random) {
        com.hexhaki.piece.npc.Civilian passenger = PieceEntities.CIVILIAN.get().m_20615_(level);
        if (passenger == null) {
            return;
        }
        passenger.m_7678_(w[0], w[1], w[2], (float) (random.m_188500_() * 360.0), 0.0F);
        passenger.setup(PASSENGER_LOOKS[random.m_188503_(PASSENGER_LOOKS.length)]);
        passenger.getPersistentData().m_128359_(CREW, s.m_20148_().toString());
        level.m_7967_(passenger);
        s.crew.add(passenger.m_20148_());
    }

    /** One of her sailors, in his order: her helmsman, her officers, her deckhands. */
    private static void sailor(ServerLevel level, FleetShip s, double[] w, RandomSource random) {
        boolean pirate = "pirate".equals(s.type.side);
        int officers = s.called ? 0 : SeaShips.officers(s.type.tier); // (a Buster Call's few: one at the helm, the rest at the guns)
        FightingStyle[] styles = SeaRules.styles(pirate ? Faction.PIRATE : Faction.MARINE);
        int role = CrewPosts.role(Math.max(0, s.crewAll - s.crewWanted), officers);
        ShipType.Point helm = s.stationPoint(0);
        if (role == CrewPosts.HELMSMAN && helm != null) {
            s.frame.toWorld(helm.x(), helm.y() + 0.01, helm.z(), w);
        }
        SeaFighter fighter = (pirate ? PieceEntities.PIRATE : PieceEntities.MARINE).get().m_20615_(level);
        if (fighter == null) {
            return;
        }
        fighter.m_7678_(w[0], w[1], w[2], (float) (random.m_188500_() * 360.0), 0.0F);
        int rank = role == CrewPosts.OFFICER ? (s.type.tier >= 3 ? 2 : 1) : 0;
        fighter.setup(SeaRules.look(rank, random.m_188503_(16)), styles[random.m_188503_(styles.length)]);
        fighter.getPersistentData().m_128359_(CREW, s.m_20148_().toString());
        level.m_7967_(fighter);
        s.crew.add(fighter.m_20148_());
        if (role == CrewPosts.HELMSMAN) {
            s.helmsman = fighter.m_20148_();
            s.posts.put(fighter.m_20148_(), 0);
            s.takePost(fighter, 0);
        } else if (role == CrewPosts.OFFICER) {
            s.officers.add(fighter.m_20148_());
        }
    }

    /** A passenger's looks (npc/CivilianRules.LOOKS: every trade's but the shipwright's and the cooks', and those with none). */
    static final int[] PASSENGER_LOOKS = {0, 1, 2, 3, 4, 5, 7, 8, 9, 10, 11, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31};

    /** A crew member's mark: the ship it sails with (her UUID). */
    public static final String CREW = "HexPieceCrewOf";
    static final String CREW_MISSED = "HexPieceCrewMissed";

    /**
     * Whether {@code body} sails with one of the sea's own ships: her crew or a passenger, gone with her and never saved. One a player has
     * won over (a friend aboard the player's ship, a partner, one who follows them: they stay) is hers no longer.
     */
    public static boolean sails(net.minecraft.world.entity.Entity body) {
        net.minecraft.nbt.CompoundTag data = body.getPersistentData();
        return data.m_128441_(CREW) && !data.m_128471_("HexPieceStays");
    }

    /**
     * One of a ship's crew or passengers, every five seconds: its ship still in the world, it stays hers; missed twice running (left behind
     * ashore, or its ship gone and it not with her), or won over by a player ({@link #sails}), it is its own again (it goes as any patrol
     * does).
     */
    public static void crewCheck(net.minecraft.world.entity.Mob fighter, ServerLevel level) {
        net.minecraft.nbt.CompoundTag data = fighter.getPersistentData();
        String of = data.m_128461_(CREW);
        if (of.isEmpty()) {
            return;
        }
        if (!sails(fighter)) {
            for (FleetShip s : Decks.ships(level)) {
                if (of.equals(s.m_20148_().toString())) {
                    s.signOff(fighter);
                }
            }
            data.m_128473_(CREW);
            data.m_128473_(CREW_MISSED);
            return;
        }
        for (FleetShip s : Decks.ships(level)) {
            if (s.m_6084_() && of.equals(s.m_20148_().toString())) {
                data.m_128473_(CREW_MISSED);
                return;
            }
        }
        if (data.m_128471_(CREW_MISSED)) {
            data.m_128473_(CREW);
            data.m_128473_(CREW_MISSED);
        } else {
            data.m_128379_(CREW_MISSED, true);
        }
    }

    /**
     * 5.3.9 (the sea exploration's item 4: "pirates usually fight marines, just like they do"): whether the sea's own {@code ship} takes
     * {@code other} for her foe on sight. Another of the sea's own: when they sail under the two sides. A player's: when its owner is
     * aboard or about her (within 32 blocks), not in creative or a spectator, and her side's foe as her crews judge one
     * (npc/SeaFighter.foe): a Marine ship hunts the ship of a pirate with a bounty and one whose owner is wanted where they are.
     * 6.0.7: a player's ship only while its owner is at the game (server/Activity); and two of the sea's own ships of the two sides fight
     * only now and then (SeaShips.atWar), an event's fleets always.
     */
    public static boolean hostile(FleetShip ship, FleetShip other) {
        if (!ship.natural || other == ship || other.type == null || ship.type == null) {
            return false;
        }
        if (ship.seaKind == SeaShips.CIVILIAN || other.natural && other.seaKind == SeaShips.CIVILIAN) {
            return false; // 5.5.1: a passenger ship is no one's foe, and fights no one
        }
        boolean pirate = "pirate".equals(ship.type.side);
        if (other.natural) {
            // 6.0.7: an event's fleets fight one another; two of the sea's own ships of the two sides only now and then (SeaShips.atWar)
            if (pirate == "pirate".equals(other.type.side)) {
                return false;
            }
            return ship.event >= 0 && ship.event == other.event || SeaShips.atWar(ship.m_20148_().getLeastSignificantBits()
                ^ ship.m_20148_().getMostSignificantBits(), other.m_20148_().getLeastSignificantBits() ^ other.m_20148_().getMostSignificantBits());
        }
        if (ship.sent()) {
            return !pirate && BlockadeServer.carries(other); // whoever's ship it is; never one at her moorings, or hove to
        }
        if (ship.seaKind == SeaShips.PASSING) {
            return false; // 5.5.1: a warship passing by: only a ship that fires on her (FleetShip.provokedBy) is her foe
        }
        if (other.owner == null || !(ship.m_9236_().m_46003_(other.owner) instanceof ServerPlayer owner) || owner.m_5833_()
            || owner.m_7500_() || Math.hypot(owner.m_20185_() - other.frame.x, owner.m_20189_() - other.frame.z) > 32.0) {
            return false;
        }
        if (!Activity.active(owner)) {
            return false; // 6.0.7: a ship whose owner is away from the game is no one's quarry (unless she fires: FleetShip.provokedBy)
        }
        Faction side = pirate ? Faction.PIRATE : Faction.MARINE;
        if (side == Faction.MARINE && WantedServer.hunted(owner)) {
            return true;
        }
        com.hexhaki.piece.PieceProfile profile = ProfileServer.of(owner);
        return SeaRules.after(side, profile.faction(), profile.renown());
    }

    /** Whether no player is within {@link SeaShips#GONE} of (x, z) (horizontally). */
    public static boolean unwatched(Level level, double x, double z) {
        if (!(level instanceof ServerLevel server)) {
            return false;
        }
        for (ServerPlayer p : server.m_6907_()) {
            if (!p.m_5833_() && Math.hypot(p.m_20185_() - x, p.m_20189_() - z) < SeaShips.GONE) {
                return false;
            }
        }
        return true;
    }
}
