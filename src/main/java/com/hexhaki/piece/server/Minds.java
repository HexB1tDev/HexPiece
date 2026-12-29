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

import com.hexhaki.devilfruit.data.GearData;
import com.hexhaki.fruit.FruitData;
import com.hexhaki.piece.Faction;
import com.hexhaki.piece.FruitRanks;
import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.mind.Danger;
import com.hexhaki.piece.mind.Dread;
import com.hexhaki.piece.mind.Fright;
import com.hexhaki.piece.mind.MindBudget;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.LegendBoss;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.Warlord;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * What the sea's people see, hear and remember of what goes on about them (the rules: package mind), on the server.
 * <ul>
 *   <li>Somebody is killed, or struck, or a fight breaks out: whoever truly sees it, or is near enough to hear it, takes fright of whoever
 *       did it, each by their own nature ({@link Fear}); one of them may run for a Marine. The people of the one who did it are not
 *       afraid of them.</li>
 *   <li>Whoever saw a player do harm remembers it for days ({@link Dread}): they will not talk to them and keep away from them.</li>
 *   <li>How dangerous somebody is, as the pirates and the Marines weigh it before they fight ({@link #danger}).</li>
 * </ul>
 * Nothing here looks about by itself: a town in peace costs nothing. What a scare costs is held to so much a tick, however many it takes
 * hold of ({@link MindBudget}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Minds {
    /** How far off a killing is seen, a blow; how near it is heard with nothing seen (blocks). */
    static final double SEES = 30.0;
    static final double SEES_BLOW = 18.0;
    static final double HEARS = 12.0;
    /** The most who take fright of one thing. */
    static final int CROWD = 40;
    /** The most who go to the place afterwards. */
    static final int MOURNERS = 3;
    /** How far off a Marine is fetched from. */
    static final double MARINE = 48.0;
    /** A killing is remembered by half after so long by those who weigh a foe (ticks). */
    static final double HEAT_HALF = 1600.0;
    /** A fruit seen in use is known for so long. */
    static final long SHOWN = 12000L;
    /** One voice in a street for so long (ticks); a street's size (blocks, a power of two's exponent). */
    static final long VOICE_GAP = 34L;
    static final int STREET = 5;
    private static final String DREAD = "HexPieceDread";

    static final MindBudget BUDGET = new MindBudget();

    private record Heat(double killed, long at) {
    }

    private static final Map<UUID, Heat> HEAT = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> POWERS = WorldMemory.of(new HashMap<>());
    /** When a fight, a blow or a word is next noticed: by the place, by who did it. */
    private static final Map<Long, Long> FIGHTS = WorldMemory.of(new HashMap<>());
    private static final Map<Integer, Long> BLOWS = WorldMemory.of(new HashMap<>());
    private static final Map<Long, Long> VOICES = WorldMemory.times(new HashMap<>());
    /** Who hides by which bed, and where each of them keeps down. */
    private static final Map<Long, Set<Integer>> HIDING = WorldMemory.of(new HashMap<>());
    private static final Map<Integer, double[]> SPOTS = WorldMemory.of(new HashMap<>());

    /** A door somebody peeks out of: who, until when. */
    private record Watch(int who, long until) {
    }

    private static final Map<Long, Watch> DOORS = WorldMemory.of(new HashMap<>());

    private Minds() {
    }

    // --------------------------------------------------------------------------------------------------------------- what it costs

    /** Whether one more of {@code cost} may be paid this tick. */
    public static boolean take(MindBudget.Cost cost, long now) {
        return BUDGET.take(cost, now);
    }

    /** Whether one after somebody, who has waited {@code waited} ticks for it, may search for their way this tick (npc/PathPace). */
    public static boolean chase(int waited, long now) {
        BUDGET.waited(waited, now);
        return BUDGET.take(MindBudget.Cost.CHASE, now);
    }

    /** How long after their turn they leave the others theirs ({@link MindBudget#delay}). */
    public static int delay(long now) {
        return BUDGET.delay(now);
    }

    /** A search for a way of the game's own pathfinder begins, or has ended (mixin/PathNavigationMixin), or one over a ship's
     * decks (fleet/FleetShip.plan): timed for {@link MindBudget}. */
    public static void searches(boolean begins) {
        if (begins) {
            BUDGET.begins(System.nanoTime());
        } else {
            BUDGET.ends(System.nanoTime());
        }
    }

    /** Whether {@code body} sees {@code other} (nothing solid between their eyes); {@code was} where there is no looking this tick. */
    public static boolean sees(LivingEntity body, LivingEntity other, boolean was, long now) {
        return take(MindBudget.Cost.LOOK, now) ? body.m_142582_(other) : was;
    }

    /** {@code body} says its {@code event} word, by {@code chance}, unless somebody in its street has just spoken. */
    public static void voice(LivingEntity body, String event, double chance, long now) {
        long street = BlockPos.m_121882_(body.m_20183_().m_123341_() >> STREET, 0, body.m_20183_().m_123343_() >> STREET);
        Long next = VOICES.get(street);
        if (next != null && now < next || body.m_217043_().m_188500_() >= chance || !take(MindBudget.Cost.VOICE, now)) {
            return;
        }
        VOICES.put(street, now + VOICE_GAP);
        NpcBarks.event(body, event, 1.0);
    }

    static int hiding(long bed) {
        Set<Integer> who = HIDING.get(bed);
        return who == null ? 0 : who.size();
    }

    /** {@code id} hides by {@code bed}, at {@code spot}: nobody else does. */
    static void hides(long bed, int id, double[] spot) {
        HIDING.computeIfAbsent(bed, b -> new HashSet<>()).add(id);
        SPOTS.put(id, spot);
    }

    /** Where everybody who hides now keeps down. */
    static java.util.Collection<double[]> spots() {
        return SPOTS.values();
    }

    /** Whether somebody other than {@code id} is at {@code door}, peeking: one at a time. */
    static boolean watched(long door, int id, long now) {
        Watch watch = DOORS.get(door);
        return watch != null && watch.who != id && now < watch.until;
    }

    /** {@code id} peeks out of {@code door}, or is on the way to it. */
    static void watches(long door, int id, long now) {
        DOORS.put(door, new Watch(id, now + 40));
    }

    /** {@code id} is gone from {@code door}. */
    static void passes(long door, int id) {
        Watch watch = DOORS.get(door);
        if (watch != null && watch.who == id) {
            DOORS.remove(door);
        }
    }

    /** {@code body} went out by {@code door} and calls that it is over: the others behind it come out too, one after another. */
    static void clear(LivingEntity body, ServerLevel level, long door, long now) {
        int after = 30;
        for (PathfinderMob other : people(level, body, 14.0)) {
            Fear fear = fear(other);
            if (fear.behind(door)) {
                fear.called(now, after);
                after += 45;
            }
        }
    }

    static void leaves(long bed, int id) {
        SPOTS.remove(id);
        Set<Integer> who = HIDING.get(bed);
        if (who != null && who.remove(id) && who.isEmpty()) {
            HIDING.remove(bed);
        }
    }

    /** Whoever is gone from the world while hiding (dead, or out of everybody's sight) leaves their spot to the next one. */
    @SubscribeEvent
    public static void gone(EntityLeaveLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel) {
            Shields.gone(event.getEntity());
        }
        if (event.getLevel() instanceof ServerLevel && SPOTS.remove(event.getEntity().m_19879_()) != null) {
            int id = event.getEntity().m_19879_();
            HIDING.values().removeIf(who -> who.remove(id) && who.isEmpty());
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ who they are

    /** Whether {@code body} runs for its life from a Buster Call (server/BusterServer): nothing else holds it then. */
    static boolean doomed(LivingEntity body, long now) {
        Fear fear = fear(body);
        return fear != null ? fear.doomed(now) : body instanceof SeaFighter fighter && fighter.doomed(now);
    }

    /** The fright of {@code body}, or null: only the town's people and the children have one. */
    static Fear fear(LivingEntity body) {
        return body instanceof Civilian c ? c.fear() : body instanceof Child child ? child.fear() : null;
    }

    /** Whether it is a person: one whose death is a killing. */
    static boolean person(LivingEntity e) {
        return e instanceof Player || e instanceof Civilian || e instanceof Child || e instanceof SeaFighter
            || e instanceof net.minecraft.world.entity.npc.AbstractVillager;
    }

    /** Whether {@code body} has nothing to fear of {@code who}: it is that player's own. */
    static boolean own(LivingEntity body, LivingEntity who) {
        return who instanceof ServerPlayer player && Kin.of(player, body);
    }

    // --------------------------------------------------------------------------------------------------------------- how dangerous

    /** {@code player} used a power of their fruit where it could be seen (server/PowerTalk). */
    static void power(ServerPlayer player, long now) {
        POWERS.put(player.m_20148_(), now);
    }

    static double killed(LivingEntity who, long now) {
        Heat heat = HEAT.get(who.m_20148_());
        return heat == null ? 0.0 : heat.killed * Math.pow(0.5, Math.max(0L, now - heat.at) / HEAT_HALF);
    }

    /** How dangerous {@code who} is (mind/Danger's scale). */
    public static double danger(LivingEntity who, long now) {
        double health = who.m_21223_() / Math.max(1.0F, who.m_21233_());
        if (who instanceof ServerPlayer player) {
            FruitRanks.Rank fruit = GearData.hasFruit(player) ? FruitRanks.NIKA : FruitRanks.of(FruitData.fruit(player));
            Long used = POWERS.get(player.m_20148_());
            return Danger.player(ProfileServer.of(player).standing(), fruit, used != null && now - used < SHOWN, !PowerTalk.form(player).isEmpty(),
                killed(player, now), health);
        }
        if (who instanceof LegendBoss) {
            return Danger.LEGEND;
        }
        if (who instanceof Warlord || who instanceof com.hexhaki.piece.npc.Guardian) {
            return Danger.WARLORD;
        }
        if (who instanceof SeaFighter fighter) {
            return Danger.fighter(fighter.seaRank(), fighter.might(), fighter.gun() != null, health);
        }
        return Math.min(Danger.WARLORD, Vigors.worth(who) / 9.0) * (0.4 + 0.6 * health);
    }

    // ------------------------------------------------------------------------------------------------------------------ what happens

    /** How bad it is to those who see it that {@code killer} (null: nobody) killed {@code victim}; 0: they are glad of it. */
    static int judged(LivingEntity victim, LivingEntity killer) {
        if (victim instanceof SeaFighter fighter) {
            boolean raider = fighter.getPersistentData().m_128441_(WorldEvents.TAG) || SiegeServer.foe(fighter)
                || fighter.foeNow() instanceof Civilian || fighter.foeNow() instanceof Child;
            if (raider && fighter.faction() == Faction.PIRATE && !(killer instanceof SeaFighter other && other.faction() == Faction.PIRATE)) {
                return 0; // one of those who came to rob them
            }
            // a fight between those who live by it, or a man cut down
            return killer instanceof SeaFighter || fighter.foeNow() == killer && fighter.faction() == Faction.PIRATE ? Fright.BLOWS : Fright.DEATH;
        }
        return Fright.DEATH;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void died(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim.m_9236_() instanceof ServerLevel level) || !person(victim)) {
            return;
        }
        long now = level.m_46467_();
        LivingEntity killer = event.getSource().m_7639_() instanceof LivingEntity by && by != victim ? by : null;
        if (killer != null) {
            HEAT.put(killer.m_20148_(), new Heat(killed(killer, now) + 1.0, now));
            if (HEAT.size() > 256) {
                HEAT.values().removeIf(h -> now - h.at > 8 * HEAT_HALF);
            }
        }
        if (killer == null) {
            return; // (an accident: nobody to run from)
        }
        int how = judged(victim, killer);
        if (how == 0) {
            return;
        }
        List<PathfinderMob> saw = scare(level, victim, killer, how, SEES, now);
        if (how >= Fright.DEATH) {
            fetch(level, saw, killer, now);
        }
    }

    /** Somebody of the town struck in front of the others; and a player remembered for it. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void hurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim instanceof Civilian) && !(victim instanceof Child) || !(victim.m_9236_() instanceof ServerLevel level)
            || !(event.getSource().m_7639_() instanceof LivingEntity by) || by == victim || own(victim, by)) {
            return;
        }
        long now = level.m_46467_();
        if (by instanceof ServerPlayer player) {
            dread(victim, player, Dread.ME, now);
        }
        Long next = BLOWS.get(by.m_19879_());
        if (next != null && now < next) {
            return;
        }
        BLOWS.put(by.m_19879_(), now + 40);
        if (BLOWS.size() > 256) {
            BLOWS.values().removeIf(t -> t < now);
        }
        scare(level, victim, by, Fright.BLOWS, SEES_BLOW, now);
    }

    /** A fight with {@code foe} goes on where {@code fighter} stands (npc/SeaFighter, now and then as it lasts): those by it get out of its way. */
    public static void fight(SeaFighter fighter, LivingEntity foe, ServerLevel level, long now) {
        Bonds.fights(fighter, foe, level, now);
        long place = BlockPos.m_121882_(fighter.m_20183_().m_123341_() >> 4, 0, fighter.m_20183_().m_123343_() >> 4);
        Long next = FIGHTS.get(place);
        if (next != null && now < next) {
            return;
        }
        FIGHTS.put(place, now + 30);
        if (FIGHTS.size() > 256) {
            FIGHTS.values().removeIf(t -> t < now);
        }
        double near = com.hexhaki.piece.npc.CivilianRules.FIGHT_NEAR;
        for (PathfinderMob body : people(level, fighter, near)) {
            LivingEntity from = own(body, foe) ? fighter : foe instanceof Player || body.m_217043_().m_188499_() ? foe : fighter;
            fear(body).hear(from, Fright.NOISE, null, false, now + 2 + body.m_217043_().m_188503_(10));
        }
    }

    /** The people of the town and the children about {@code middle}, who stand somewhere they can run. */
    static List<PathfinderMob> people(ServerLevel level, LivingEntity middle, double reach) {
        List<PathfinderMob> out = new ArrayList<>(level.m_6443_(PathfinderMob.class, middle.m_20191_().m_82377_(reach, 10.0, reach),
            e -> e != middle && e.m_6084_() && fear(e) != null && e.m_20280_(middle) < reach * reach));
        out.sort(Comparator.comparingDouble(e -> e.m_20280_(middle)));
        return out.size() > CROWD ? out.subList(0, CROWD) : out;
    }

    /** Whoever sees or hears what {@code by} did to {@code victim} takes fright; those who saw it. */
    private static List<PathfinderMob> scare(ServerLevel level, LivingEntity victim, LivingEntity by, int how, double sight, long now) {
        List<PathfinderMob> saw = new ArrayList<>();
        double[] where = {victim.m_20185_(), victim.m_20186_(), victim.m_20189_()};
        int mourners = 0;
        for (PathfinderMob body : people(level, victim, sight)) {
            double off = Math.sqrt(body.m_20280_(victim));
            boolean sees = sees(body, victim, off < HEARS, now) || off < 4.0;
            if (!sees && off > HEARS || own(body, by) || body == by) {
                continue;
            }
            boolean mourned = sees && how >= Fright.DEATH && !(victim instanceof SeaFighter fighter && fighter.faction() == Faction.PIRATE)
                && mourners < MOURNERS;
            Fear fear = fear(body);
            if (mourned && fear.nature().mourns()) {
                mourners++;
            }
            // nobody moves on the same tick as the next: the nearer, the sooner it sinks in
            int late = 1 + (int) (off * 0.35) + body.m_217043_().m_188503_(7) + (sees ? 0 : 9);
            fear.hear(by, sees ? how : Math.min(how, Fright.BLOWS), where, mourned, now + late);
            if (sees) {
                saw.add(body);
                if (by instanceof ServerPlayer player) {
                    dread(body, player, how >= Fright.DEATH ? Dread.KILLED : Dread.STRUCK, now);
                }
            }
        }
        return saw;
    }

    /** One of those who saw it runs for the nearest Marine, by nature; the Marine goes after {@code killer}. */
    static void fetch(ServerLevel level, List<PathfinderMob> saw, LivingEntity killer, long now) {
        if (killer instanceof SeaFighter marine && marine.faction() == Faction.MARINE) {
            return;
        }
        for (PathfinderMob body : saw) {
            if (!(body instanceof Civilian c) || Kin.of(killer, c) || !FamilyServer.partnerOf(c).isEmpty()
                || c.m_217043_().m_188500_() >= c.fear().nature().fetches() || c.m_20280_(killer) < 36.0) {
                continue;
            }
            SeaFighter best = null;
            for (SeaFighter marine : level.m_6443_(SeaFighter.class, c.m_20191_().m_82377_(MARINE, 16.0, MARINE), m -> m.free()
                && m.faction() == Faction.MARINE)) {
                if (best == null || marine.m_20280_(c) < best.m_20280_(c)) {
                    best = marine;
                }
            }
            if (best != null) {
                c.fetch(best, killer, now);
            }
            return;
        }
    }

    // ------------------------------------------------------------------------------------------------------------- what they remember

    /** {@code body} saw {@code player} do harm: {@code more} on top of what it remembers of them. */
    static void dread(LivingEntity body, ServerPlayer player, double more, long now) {
        CompoundTag data = body.getPersistentData();
        CompoundTag all = data.m_128469_(DREAD);
        String id = player.m_20148_().toString();
        CompoundTag of = new CompoundTag();
        of.m_128347_("Of", Dread.more(dreads(body, player, now), more));
        of.m_128356_("At", now);
        if (all.m_128431_().size() >= 6 && !all.m_128441_(id)) {
            all = new CompoundTag(); // (it has seen too much to tell one from another)
        }
        all.m_128365_(id, of);
        data.m_128365_(DREAD, all);
    }

    /** How much of what it saw of {@code player} is still with {@code body}. */
    static double dreads(LivingEntity body, ServerPlayer player, long now) {
        CompoundTag data = body.getPersistentData();
        if (!data.m_128441_(DREAD)) {
            return 0.0;
        }
        CompoundTag of = data.m_128469_(DREAD).m_128469_(player.m_20148_().toString());
        return of.m_128441_("Of") ? Dread.left(of.m_128459_("Of"), now - of.m_128454_("At")) : 0.0;
    }

    /** Whether {@code body} will have nothing to do with {@code player}: it saw them kill. Never so of their own people. */
    static boolean shuns(LivingEntity body, ServerPlayer player, long now) {
        return body.getPersistentData().m_128441_(DREAD) && dreads(body, player, now) >= Dread.SHUNS && !Kin.of(player, body);
    }

    /** The player near {@code body} that it shuns and sees, or null. */
    static ServerPlayer shunned(LivingEntity body, ServerLevel level, double near, long now) {
        if (!body.getPersistentData().m_128441_(DREAD)) {
            return null;
        }
        for (ServerPlayer player : level.m_6907_()) {
            if (player.m_20280_(body) < near * near && player.m_6084_() && !player.m_5833_() && shuns(body, player, now)
                && sees(body, player, false, now)) {
                return player;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------------------------- where to run

    /**
     * A spot about {@code leg} blocks off to run to from (fx, fz), for {@code body} who stands anywhere: away from it first, on dry open
     * ground it can walk to, a little to one side or the other by who it is. Null: none.
     */
    public static double[] away(LivingEntity body, double fx, double fz, double leg, ServerLevel level) {
        double x = body.m_20185_();
        double z = body.m_20189_();
        double back = Math.atan2(z - fz, x - fx);
        double lean = (Math.floorMod(body.m_20148_().hashCode(), 7) - 3) * 0.12;
        double[] best = null;
        double most = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < 9; i++) {
            double turn = (i + 1) / 2 * 0.55 * (i % 2 == 0 ? -1 : 1);
            double a = back + lean + turn;
            double tx = x + Math.cos(a) * leg;
            double tz = z + Math.sin(a) * leg;
            BlockPos at = BlockPos.m_274561_(tx, body.m_20186_(), tz);
            if (!Loaded.at(level, at)) {
                continue;
            }
            int top = Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.m_123341_(), at.m_123343_());
            double climbs = Math.abs(top - body.m_20186_());
            boolean wet = !level.m_8055_(new BlockPos(at.m_123341_(), top - 1, at.m_123343_())).m_60819_().m_76178_();
            double score = Math.cos(turn + lean) * 4.0 - Math.max(0.0, climbs - 1.0) * 0.9 - (wet ? 12.0 : 0.0);
            if (score > most) {
                most = score;
                best = new double[] {tx, climbs > 4.0 ? body.m_20186_() : top, tz};
            }
        }
        return best;
    }

    /** Whether there is a roof over (or a floor above) {@code at}. */
    static boolean covered(ServerLevel level, BlockPos at) {
        return Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.m_123341_(), at.m_123343_()) > at.m_123342_() + 2;
    }
}
