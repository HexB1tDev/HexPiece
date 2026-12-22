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

import com.hexhaki.piece.family.ChildRules;
import com.hexhaki.piece.family.ShipLife;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetServer;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.ShipLines;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Who lives aboard a player's ship, and what the voyage has them say. One asked aboard (a partner, a child, a friend) keeps the player's
 * id ({@link #ABOARD}): home is that player's ship, whichever it is, so a new hull needs nothing told. They are brought back aboard when
 * they are off her and near, never fall to a blow while aboard, and when she goes down they are kept with the world ({@link Kept}) until
 * the player stands on the deck of another ship.
 */
public final class ShipFamily {
    /** On one who lives aboard: whose ship; that they asked to go ashore, and wait for the player to stand on land. */
    static final String ABOARD = "HexPieceAboardOf";
    static final String LEAVING = "HexPieceGoesAshore";
    static final String DATA = "hexhaki_ship_family";
    /** How often a ship looks after those who live aboard, and looks at her voyage (her ticks). */
    static final int LOOK_EVERY = 20;
    /** The least time between two words of theirs aboard one ship, and between two of the everyday kind (ticks). */
    static final int WORD_GAP = 160;
    static final int IDLE_GAP = 1500;
    static final double HEARD = 24.0;
    /** How near a kiss another of them must be to see it (blocks). */
    static final double SEEN = 14.0;
    /** How far land is looked for round her (blocks). */
    static final int LAND = 72;

    /** One ship's voyage as last looked at, and when its people last spoke. */
    static final class Voyage {
        ShipLife.Watch watch;
        long spokeAt = Long.MIN_VALUE / 2;
        long idleAt;
        LivingEntity answers;
        ShipLife.Word answered;
        long answerAt;
    }

    private static final Map<UUID, Voyage> VOYAGES = WorldMemory.of(new HashMap<>());

    private ShipFamily() {
    }

    // ------------------------------------------------------------------------------------------------------ who they are

    /** Whether {@code npc} is of the kinds that can live aboard. */
    static boolean kind(LivingEntity npc) {
        return npc instanceof Civilian || npc instanceof Child || npc instanceof SeaFighter && !(npc instanceof com.hexhaki.piece.npc.Shanks);
    }

    /** The id of the player on whose ship {@code npc} lives ("" none). */
    public static String homeOf(LivingEntity npc) {
        return npc.getPersistentData().m_128461_(ABOARD);
    }

    /** Whether {@code npc} lives aboard {@code ship}. */
    public static boolean livesAboard(LivingEntity npc, FleetShip ship) {
        return ship.owner != null && !ship.natural && kind(npc) && ship.owner.toString().equals(homeOf(npc));
    }

    /** Whether {@code mob} is a child still (to bed early, seldom sitting). */
    public static boolean young(Mob mob) {
        return mob instanceof Child child && child.age() != ChildRules.Age.GROWN;
    }

    /** Whether it stands talking with a player now. */
    public static boolean talking(Mob mob, long now) {
        return mob instanceof Civilian civilian ? civilian.inTalk(now) : mob instanceof Child child ? child.inTalk(now)
            : mob instanceof SeaFighter fighter && fighter.inTalk(now);
    }

    /** How {@code npc} stands to the player as talk/aboard.txt has it. */
    static String who(LivingEntity npc) {
        return npc instanceof Child ? young((Mob) npc) ? "child" : "grown" : FamilyServer.couple(npc).m_128441_("Partner") ? "partner" : "friend";
    }

    /** {@code blow} on {@code npc}: aboard the ship they live on it is never their last (but what nothing survives: the void, a command). */
    public static float spared(LivingEntity npc, net.minecraft.world.damagesource.DamageSource source, float blow) {
        if (homeOf(npc).isEmpty() || npc.m_9236_().f_46443_ || source.m_269533_(net.minecraft.tags.DamageTypeTags.f_268738_)) {
            return blow;
        }
        FleetShip ship = npc.m_20202_() instanceof FleetShip seat ? seat : Decks.aboard(npc);
        return ship == null || !livesAboard(npc, ship) ? blow : ShipLife.spared(blow, npc.m_21223_());
    }

    // ------------------------------------------------------------------------------------------------------ coming and going

    /** What the talk may offer: 0 nothing, 1 to come and live aboard, 2 to live ashore again. */
    static int offered(ServerPlayer player, LivingEntity npc, int regard) {
        if (!kind(npc)) {
            return 0;
        }
        String home = homeOf(npc);
        if (home.equals(player.m_20148_().toString())) {
            return 2;
        }
        boolean mine = FamilyServer.stage(player, npc) > 0 || npc instanceof Child;
        boolean friend = npc instanceof Civilian && regard >= ShipLife.TRUST && !FamilyServer.taken(npc, player);
        return home.isEmpty() && (mine || friend) && shipNear(player) != null ? 1 : 0;
    }

    /** The player's own ship afloat within reach of them, or null. */
    static FleetShip shipNear(ServerPlayer player) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return null;
        }
        FleetShip ship = ShipBoard.loaded(level.m_7654_(), player.m_20148_(), level, player.m_20185_(), player.m_20189_());
        return ship != null && ship.m_9236_() == level && ship.m_20280_(player) <= ShipLife.ASK_REACH * ShipLife.ASK_REACH ? ship : null;
    }

    /** {@code npc} asked to live aboard {@code player}'s ship: brought to her deck if there is room; its answer. */
    static String moveIn(ServerPlayer player, LivingEntity npc) {
        FleetShip ship = shipNear(player);
        if (ship == null || !(npc instanceof Mob mob)) {
            return line(npc, player, ShipLife.Word.FULL);
        }
        if (who(npc).equals("friend")) {
            int friends = 0;
            for (Mob other : hers(ship, (ServerLevel) ship.m_9236_())) {
                friends += who(other).equals("friend") ? 1 : 0;
            }
            if (friends >= ShipLife.friends(ship.type.tier)) {
                return line(npc, player, ShipLife.Word.FULL);
            }
        }
        CompoundTag data = npc.getPersistentData();
        data.m_128359_(ABOARD, player.m_20148_().toString());
        data.m_128473_(LEAVING);
        data.m_128379_("HexPieceStays", true);
        if (npc instanceof SeaFighter fighter && fighter.leader().equals(player.m_20148_().toString())) {
            fighter.sail(fighter.leader(), false); // she has a home to go about in: no longer at their heels
        }
        return line(npc, player, ShipLife.Word.MOVEIN);
    }

    /** {@code child} of the player of UUID {@code parent} (as text), born where {@code mother} is: aboard that player's own ship, it lives there. */
    static void born(LivingEntity mother, Child child, String parent) {
        FleetShip ship = mother.m_20202_() instanceof FleetShip seat ? seat : Decks.aboard(mother);
        if (ship != null && ship.owner != null && !ship.natural && ship.owner.toString().equals(parent)) {
            child.getPersistentData().m_128359_(ABOARD, parent);
        }
    }

    /** {@code npc} asked to live ashore again: the next time the player stands on land near the ship, it is set down beside them. */
    static String moveOut(ServerPlayer player, LivingEntity npc) {
        if (Decks.aboard(npc) == null && !(npc.m_20202_() instanceof FleetShip)) {
            settled(npc);
        } else {
            npc.getPersistentData().m_128379_(LEAVING, true);
        }
        return line(npc, player, ShipLife.Word.ASHORE);
    }

    private static void settled(LivingEntity npc) {
        npc.getPersistentData().m_128473_(ABOARD);
        npc.getPersistentData().m_128473_(LEAVING);
    }

    /** Those who live aboard {@code ship}, on her or near her. */
    static List<Mob> hers(FleetShip ship, ServerLevel level) {
        return level.m_6443_(Mob.class, ship.m_20191_().m_82400_(ShipLife.FETCH), m -> m.m_6084_() && livesAboard(m, ship));
    }

    // ------------------------------------------------------------------------------------------------------ aboard

    /** A player's ship's own tick (fleet/FleetShip): those off her brought back, those going ashore set down, the voyage spoken of. */
    public static void tick(FleetShip ship, ServerLevel level) {
        if (ship.owner == null || ship.natural || !ship.solid()) {
            return;
        }
        long now = level.m_46467_();
        Voyage v = VOYAGES.computeIfAbsent(ship.m_20148_(), id -> new Voyage());
        if (v.answers != null && now >= v.answerAt) {
            LivingEntity other = v.answers;
            v.answers = null;
            if (other.m_6084_() && !other.m_5803_()) {
                Bubbles.say(other, line(other, level.m_7654_().m_6846_().m_11259_(ship.owner), v.answered));
            }
        }
        if ((now + ship.m_19879_()) % LOOK_EVERY != 0) {
            return;
        }
        ServerPlayer owner = level.m_7654_().m_6846_().m_11259_(ship.owner);
        boolean ownerAboard = owner != null && owner.m_9236_() == level && Decks.state(owner).saidShip == ship.m_19879_();
        if (ownerAboard || owner != null && owner.m_20202_() == ship) {
            back(ship, level, owner);
        }
        List<Mob> hers = hers(ship, level);
        for (Mob mob : hers) {
            if (mob.getPersistentData().m_128471_(LEAVING) && owner != null && !ownerAboard && owner.m_9236_() == level && owner.m_20096_()
                && owner.m_20202_() == null && Decks.aboard(owner) == null && owner.m_20280_(mob) <= ShipLife.ASHORE * ShipLife.ASHORE) {
                ship.rise(mob);
                settled(mob);
                mob.m_6021_(owner.m_20185_(), owner.m_20186_(), owner.m_20189_());
                continue;
            }
            if (Decks.aboard(mob) != ship && mob.m_20202_() != ship && !talking(mob, now) && !RomanceActs.holds(mob)) {
                ship.bringAboard(mob);
            }
        }
        if (!hers.isEmpty()) {
            speak(ship, level, v, hers, now);
        }
    }

    /** What has changed about the voyage said by one of them near a player, another answering; else an everyday word now and then. */
    private static void speak(FleetShip ship, ServerLevel level, Voyage v, List<Mob> hers, long now) {
        long time = Math.floorMod(level.m_46468_(), 24000L);
        ShipLife.Watch watch = new ShipLife.Watch(Math.abs(ship.motion.speed) > 0.03, ship.motion.sails >= com.hexhaki.piece.fleet.ShipMotion.SAILS_MAX
            && ship.motion.speed > 0.1, now % 100 < LOOK_EVERY || v.watch == null ? land(ship, level) : v.watch.land(), level.m_46470_(),
            ship.hitAt != Long.MIN_VALUE && now - ship.hitAt < ShipLife.CALM_AFTER, time < 13000L);
        ShipLife.Word word = ShipLife.noticed(v.watch, watch);
        v.watch = watch;
        if (word == null && now >= v.idleAt && !watch.battle()) {
            word = v.idleAt == 0L ? null : ShipLife.Word.IDLE;
            v.idleAt = now + IDLE_GAP + level.m_213780_().m_188503_(IDLE_GAP);
        }
        if (word == null || now - v.spokeAt < WORD_GAP) {
            return;
        }
        List<Mob> awake = new ArrayList<>();
        for (Mob mob : hers) {
            if (!mob.m_5803_() && heard(mob, level)) {
                awake.add(mob);
            }
        }
        if (awake.isEmpty()) {
            return;
        }
        ServerPlayer owner = level.m_7654_().m_6846_().m_11259_(ship.owner);
        Mob first = awake.remove(level.m_213780_().m_188503_(awake.size()));
        Bubbles.say(first, line(first, owner, word));
        v.spokeAt = now;
        if (!awake.isEmpty()) {
            v.answers = awake.get(level.m_213780_().m_188503_(awake.size()));
            v.answered = word;
            v.answerAt = now + 60;
        }
    }

    /**
     * What {@code npc}, just kissed by {@code player}, says ({@code said} anywhere else): aboard the ship they live on it is of the sea as
     * often as not, and another of hers who sees it has something to say.
     */
    static String kissed(LivingEntity npc, ServerPlayer player, String said) {
        FleetShip ship = Decks.aboard(npc);
        if (ship == null || !livesAboard(npc, ship) || !(npc.m_9236_() instanceof ServerLevel level)) {
            return said;
        }
        List<Mob> near = new ArrayList<>();
        for (Mob mob : hers(ship, level)) {
            if (mob != npc && !mob.m_5803_() && mob.m_20280_(npc) <= SEEN * SEEN) {
                near.add(mob);
            }
        }
        if (!near.isEmpty()) {
            Voyage v = VOYAGES.computeIfAbsent(ship.m_20148_(), id -> new Voyage());
            v.answers = near.get(level.m_213780_().m_188503_(near.size()));
            v.answered = ShipLife.Word.KISSED;
            v.answerAt = level.m_46467_() + 30;
        }
        return who(npc).equals("partner") && level.m_213780_().m_188503_(2) == 0 ? line(npc, player, ShipLife.Word.KISSED) : said;
    }

    private static boolean heard(Mob mob, ServerLevel level) {
        for (ServerPlayer player : level.m_6907_()) {
            if (player.m_20280_(mob) <= HEARD * HEARD) {
                return true;
            }
        }
        return false;
    }

    /** Whether land stands over the sea within {@link #LAND} of her, where the world is loaded. */
    private static boolean land(FleetShip ship, ServerLevel level) {
        int sea = level.m_5736_();
        for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2.0 * i / 16.0;
            for (int r = LAND / 3; r <= LAND; r += LAND / 3) {
                int x = (int) Math.floor(ship.m_20185_() + Math.cos(a) * r);
                int z = (int) Math.floor(ship.m_20189_() + Math.sin(a) * r);
                if (level.m_46749_(new BlockPos(x, sea, z))
                    && level.m_6924_(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z) > sea + 1) {
                    return true;
                }
            }
        }
        return false;
    }

    /** One of {@code npc}'s lines for {@code word} (talk/aboard.txt), the player's name in it. */
    static String line(LivingEntity npc, ServerPlayer player, ShipLife.Word word) {
        String temper = NpcBarks.temper(npc, NpcBarks.speaker(npc));
        String called = player == null ? "Captain" : npc instanceof Child child ? child.parentFemale() ? "Mom" : "Dad" : player.m_36316_().getName();
        return ShipLines.get().pick(who(npc), word, temper, npc.m_217043_().m_188503_(1 << 20), called);
    }

    // ------------------------------------------------------------------------------------------------------ lost and found

    /** {@code ship} goes down: everyone who lives aboard is kept with the world until her owner has another. */
    public static void sunk(FleetShip ship) {
        if (ship.owner == null || ship.natural || !(ship.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        VOYAGES.remove(ship.m_20148_());
        Kept kept = kept(level);
        ServerPlayer owner = level.m_7654_().m_6846_().m_11259_(ship.owner);
        String word = "";
        int n = 0;
        for (Mob mob : hers(ship, level)) {
            ship.rise(mob);
            if (word.isEmpty() || who(mob).equals("partner")) {
                word = "<" + (mob instanceof Child child ? child.given() : FamilyServer.name(mob)) + "> " + line(mob, owner, ShipLife.Word.SUNK);
            }
            CompoundTag tag = new CompoundTag();
            if (mob.m_20223_(tag)) {
                kept.people.computeIfAbsent(ship.owner, id -> new ArrayList<>()).add(tag);
                mob.m_146870_();
                n++;
            }
        }
        if (n == 0) {
            return;
        }
        kept.m_77762_();
        if (owner != null) {
            owner.m_5661_(Component.m_237113_(word), false);
            owner.m_5661_(Component.m_237113_("\u00a7bEveryone who lived aboard made it to the longboat. They will be back on the next ship."), false);
        }
    }

    /** Those kept since her owner's last ship went down come aboard {@code ship}. */
    private static void back(FleetShip ship, ServerLevel level, ServerPlayer owner) {
        Kept kept = kept(level);
        List<CompoundTag> people = kept.people.get(ship.owner);
        if (people == null || people.isEmpty() || !ship.walkable()) {
            return;
        }
        List<CompoundTag> still = new ArrayList<>();
        LivingEntity last = null;
        for (CompoundTag tag : people) {
            net.minecraft.world.entity.Entity made = net.minecraft.world.entity.EntityType.m_20642_(tag, level).orElse(null);
            if (made instanceof Mob mob) {
                double[] spot = FleetServer.deckSpot(ship.type);
                double[] w = new double[3];
                ship.frame.toWorld(spot[0], spot[1], spot[2], w);
                mob.m_7678_(w[0], w[1], w[2], owner.m_146908_(), 0.0F);
                if (level.m_7967_(mob)) {
                    ship.bringAboard(mob);
                    last = mob;
                    continue;
                }
            }
            still.add(tag); // it could not come now: kept for the next look
        }
        if (still.isEmpty()) {
            kept.people.remove(ship.owner);
        } else {
            kept.people.put(ship.owner, still);
        }
        kept.m_77762_();
        if (last != null) {
            Bubbles.say(last, line(last, owner, ShipLife.Word.BACK));
        }
    }

    static Kept kept(ServerLevel any) {
        return any.m_7654_().m_129783_().m_8895_().m_164861_(Kept::load, Kept::new, DATA);
    }

    /** The people of ships gone down, by their player, saved with the overworld. */
    static final class Kept extends SavedData {
        final Map<UUID, List<CompoundTag>> people = new HashMap<>();

        static Kept load(CompoundTag tag) {
            Kept kept = new Kept();
            int n = tag.m_128451_("n");
            for (int i = 0; i < n; i++) {
                CompoundTag one = tag.m_128469_("p" + i);
                if (one.m_128403_("owner")) {
                    kept.people.computeIfAbsent(one.m_128342_("owner"), id -> new ArrayList<>()).add(one.m_128469_("body"));
                }
            }
            return kept;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            int n = 0;
            for (Map.Entry<UUID, List<CompoundTag>> e : this.people.entrySet()) {
                for (CompoundTag body : e.getValue()) {
                    CompoundTag one = new CompoundTag();
                    one.m_128362_("owner", e.getKey());
                    one.m_128365_("body", body);
                    tag.m_128365_("p" + n++, one);
                }
            }
            tag.m_128405_("n", n);
            return tag;
        }
    }
}
