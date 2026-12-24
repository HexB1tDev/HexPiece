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

import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.cosy.StareScene;
import com.hexhaki.piece.family.Longing;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetServer;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CStare;
import com.hexhaki.piece.network.S2CStareWord;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.stare.StareGame;
import com.hexhaki.piece.stare.StareLines;
import com.hexhaki.piece.stare.StareMoment;
import com.hexhaki.piece.stare.StareTrick;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A staring contest with one's partner, asked for in the talk's romance page or by the partner: cross-legged on the ground face to face,
 * the best of three ({@link StareGame}), on land or on a deck. The player's own screen plays it and says tick by tick what they did
 * (network/C2SStare); this one plays the same game from the same, so that both come to the same end, and gives what it was worth. No power
 * works meanwhile ({@link Powers}, {@link #staring}). It ends when they have had enough, and when anything hurts or moves either of them.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class StareServer {
    /** Everyone near is told how it stands at least so often (ticks). */
    static final int KEYFRAME = 20;
    /** The player's own game may be so far ahead of the clock (ticks), so much of it may wait here (two to a tick), and so long nothing be heard of it. */
    static final int AHEAD = 12;
    static final int WAITING = 2_400;
    static final int LOST = 120;
    /** After any word, before the next that can wait (ticks). */
    static final int QUIET = 60;
    /** How far they may be moved. */
    static final double MOVED = 1.6;
    /** The ways tried for the partner's seat, from the player's own look (degrees), and how uneven the ground may be. */
    static final int[] WAYS = {0, 25, -25, 50, -50, 80, -80, 120, -120, 160, -160};
    static final double UNEVEN = 0.13;
    /** The trust a match brings, once a day. */
    static final int REGARD = 6;
    /** In a player's own data while their powers are held off: put right at their next login if the game stopped in the middle of it. */
    private static final String HELD = "HexPieceStares";
    private static final String DAY = "Stared";
    private static final String WON = "StareWon";
    private static final String LOSSES = "StareLost";

    /** One contest. */
    static final class Contest {
        final UUID player;
        final UUID partner;
        final int npc;
        final SeaTalk.Temper temper;
        final long seed;
        final StareGame game;
        final float start;
        final Vec3 from;
        final long began;
        /** ... by the clock on the wall: a slow server does not hold up a game that the player's own screen plays at full speed. */
        final long clock = System.nanoTime();
        /** What the player did, not yet played here: off and key by turns. */
        final ArrayDeque<Byte> played = new ArrayDeque<>();
        long heard;
        long told;
        long spoke;

        Contest(ServerPlayer player, LivingEntity npc, float start, long now) {
            this.player = player.m_20148_();
            this.partner = npc.m_20148_();
            this.npc = npc.m_19879_();
            this.temper = RomanceActs.temper(npc);
            this.seed = player.m_217043_().m_188505_();
            this.game = new StareGame(this.temper, this.seed);
            this.start = start;
            this.from = player.m_20182_();
            this.began = now;
            this.heard = now;
            this.spoke = now;
        }
    }

    private static final Map<UUID, Contest> CONTESTS = WorldMemory.of(new HashMap<>());
    /** Those stared at, each with the same. */
    private static final Map<UUID, Contest> PARTNERS = WorldMemory.of(new HashMap<>());
    /** The players who stare, for any thread to ask. */
    private static final Set<UUID> STARING = WorldMemory.of(ConcurrentHashMap.newKeySet());

    private StareServer() {
    }

    /** Whether {@code player} is in the middle of one: none of their powers' keys is heard (network/PieceNetwork.power). */
    public static boolean staring(Player player) {
        return player != null && STARING.contains(player.m_20148_());
    }

    /** Whether {@code npc} is in the middle of one: nothing else moves it. */
    public static boolean stares(LivingEntity npc) {
        return !PARTNERS.isEmpty() && PARTNERS.containsKey(npc.m_20148_());
    }

    // ------------------------------------------------------------------------------------------------------ sitting down, and up again

    /** Whether there is likely room to sit face to face before {@code player} (a partner asks for it only then: server/LongingServer). */
    static boolean room(ServerPlayer player) {
        double a = Math.toRadians(player.m_146908_());
        double x = player.m_20185_() - Math.sin(a) * StareScene.APART;
        double y = player.m_20186_();
        double z = player.m_20189_() + Math.cos(a) * StareScene.APART;
        return player.m_20096_() && !player.m_20069_() && player.m_9236_().m_45756_(player, new AABB(x - 0.4, y + 0.1, z - 0.4, x + 0.4, y + 1.4, z + 0.4))
            && (Decks.aboard(player) != null || !player.m_9236_().m_45756_(player, new AABB(x - 0.2, y - 0.12, z - 0.2, x + 0.2, y - 0.02, z + 0.2)));
    }

    /** The way from the player to a level seat for {@code mob} (a yaw, degrees), the nearest to their own look; NaN for none. */
    private static float seat(ServerPlayer player, Mob mob) {
        Vec3 back = mob.m_20182_();
        Vec3 own = player.m_20182_();
        float found = Float.NaN;
        for (int way : WAYS) {
            float yaw = player.m_146908_() + way;
            double a = Math.toRadians(yaw);
            double dx = -Math.sin(a) * StareScene.APART;
            double dz = Math.cos(a) * StareScene.APART;
            mob.m_6034_(own.f_82479_, own.f_82480_, own.f_82481_);
            mob.m_6478_(MoverType.SELF, new Vec3(dx, 0.0, dz));
            mob.m_6478_(MoverType.SELF, new Vec3(0.0, -UNEVEN * 2.0, 0.0));
            Vec3 there = mob.m_20182_();
            if (Math.hypot(there.f_82479_ - own.f_82479_ - dx, there.f_82481_ - own.f_82481_ - dz) < 0.12 && Math.abs(there.f_82480_ - own.f_82480_) < UNEVEN) {
                found = yaw;
                break;
            }
        }
        mob.m_6034_(back.f_82479_, back.f_82480_, back.f_82481_);
        mob.m_20334_(0.0, 0.0, 0.0);
        mob.f_19789_ = 0.0F;
        return found;
    }

    /** {@code player} and {@code npc} sit down to it; null once they do, else what the partner has to say about it (stare/StareLines' word). */
    public static String start(ServerPlayer player, LivingEntity npc) {
        if (!(npc instanceof Mob mob) || !(player.m_9236_() instanceof ServerLevel level) || !npc.m_6084_() || FamilyServer.stage(player, npc) < FamilyServer.PARTNER
            || staring(player) || stares(npc) || DanceServer.dancing(player) || DanceServer.dances(npc) || DuoServer.busy(player) || DuoServer.with(npc) || CarryServer.carrying(player) || CarryServer.taken(player)
            || RomanceActs.held(player) || CosyServer.abed(player) || CosyServer.lies(npc) || npc.f_20916_ > 0 || player.f_20916_ > 0 || npc instanceof SeaFighter fighter && fighter.fighting() || Transformed.zoan(player)) {
            return "notnow";
        }
        if (!player.m_20096_() || player.m_20069_()) {
            return "noroom";
        }
        long now = level.m_46467_();
        FleetShip ship = Decks.aboard(mob);
        if (ship != null) {
            FleetServer.rises(mob, ship);
        }
        if (mob.m_5803_()) {
            mob.m_5796_();
        }
        mob.m_8127_();
        float way = seat(player, mob);
        if (Float.isNaN(way)) {
            return "noroom";
        }
        Bedtime.ends(npc);
        RomanceActs.end(npc, player, now);
        Contest d = new Contest(player, npc, way, now);
        CONTESTS.put(d.player, d);
        PARTNERS.put(d.partner, d);
        STARING.add(d.player);
        if (!Powers.off(player)) {
            player.getPersistentData().m_128379_(HELD, true);
            Powers.set(player, true);
        }
        RomanceActs.gesture(npc, Gesture.CARRIED, now); // (with the player: nobody pushes them)
        tell(d, player, now);
        say(d, player, npc, "start", now);
        LongingServer.teach(player, "stare", "Keep your look on their eyes, and answer what they try with the key that lights up.");
        return null;
    }

    /** Over, however it came to be: the partner on their feet before the player, the powers the player's own again. */
    private static void end(Contest d, ServerPlayer player, Mob npc, String word) {
        CONTESTS.remove(d.player, d);
        PARTNERS.remove(d.partner, d);
        STARING.remove(d.player);
        if (npc != null) {
            RomanceActs.gesture(npc, Gesture.NONE, npc.m_9236_().m_46467_());
        }
        if (player == null) {
            return;
        }
        if (npc != null) {
            CarryServer.place(player, npc);
        }
        PieceNetwork.around(player, S2CStare.over(player.m_19879_(), d.npc));
        free(player);
        if (word != null && npc != null && npc.m_6084_()) {
            Bubbles.say(npc, line(npc, player, word));
        }
    }

    /** The powers it held off given back. */
    private static void free(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (data.m_128471_(HELD)) {
            data.m_128473_(HELD);
            Powers.set(player, false);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the contest

    /** What the player did, a tick after the other. */
    public static void played(ServerPlayer player, byte[] off, byte[] key) {
        Contest d = CONTESTS.get(player.m_20148_());
        if (d == null || d.played.size() > WAITING) {
            return;
        }
        d.heard = player.m_9236_().m_46467_();
        for (int i = 0; i < off.length; i++) {
            d.played.add(off[i]);
            d.played.add(key[i]);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || CONTESTS.isEmpty() || !(event.player instanceof ServerPlayer player)
            || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        Contest d = CONTESTS.get(player.m_20148_());
        if (d == null) {
            return;
        }
        long now = level.m_46467_();
        Mob mob = level.m_6815_(d.npc) instanceof Mob body && body.m_20148_().equals(d.partner) ? body : null;
        if (mob == null || !mob.m_6084_() || !player.m_6084_() || CarryServer.taken(player) || mob.f_20916_ > 0 || player.f_20916_ > 0 || now - d.heard > LOST
            || Decks.aboard(player) == null && player.m_20182_().m_82557_(d.from) > MOVED * MOVED) {
            end(d, player, mob, null);
            return;
        }
        mob.m_21573_().m_26573_();
        mob.m_6034_(player.m_20185_(), player.m_20186_(), player.m_20189_());
        mob.m_20334_(0.0, 0.0, 0.0);
        mob.f_19789_ = 0.0F;
        if ((now - d.began) % (Gesture.CARRIED.ticks / 2) == Gesture.CARRIED.ticks / 2 - 1) {
            RomanceActs.gesture(mob, Gesture.CARRIED, now); // (it never runs out)
        }
        while (d.played.size() >= 2 && d.game.at() < (System.nanoTime() - d.clock) / 50_000_000L + AHEAD) {
            int off = d.played.poll();
            int key = d.played.poll();
            d.game.tick(off, key);
            if (came(d, player, mob, now)) {
                return;
            }
        }
        if (now - d.told >= KEYFRAME) {
            tell(d, player, now);
        }
    }

    /** What has come of it: a word, a sound, a prize; true if it is over. */
    private static boolean came(Contest d, ServerPlayer player, Mob npc, long now) {
        for (StareGame.Event what : d.game.events()) {
            boolean quiet = now - d.spoke > QUIET;
            int roll = npc.m_217043_().m_188503_(4);
            switch (what) {
                case TRIES -> {
                    StareTrick trick = d.game.theirs();
                    if (quiet || trick == StareTrick.SWEET) {
                        say(d, player, npc, trick.name().toLowerCase(java.util.Locale.ROOT), now);
                    }
                }
                case HELD, SHARP -> {
                    if (quiet && roll == 0) {
                        say(d, player, npc, "held", now);
                    }
                }
                case SOFT -> {
                    if (quiet) {
                        say(d, player, npc, "soft", now);
                    }
                }
                case GOTCHA -> {
                    if (quiet || roll == 0) {
                        say(d, player, npc, "gotcha", now);
                    }
                }
                case THEY_BLINK -> say(d, player, npc, "blinked", now);
                case I_BLINK -> say(d, player, npc, "won", now);
                case WON, LOST -> match(d, player, npc, what == StareGame.Event.WON, now);
                case PRIZE -> prize(d, player, npc, now);
                case AGAIN -> say(d, player, npc, d.game.prize() == StareGame.Prize.KISS ? "kissed" : "again", now);
                case REMATCH -> {
                    CompoundTag mine = FamilyServer.family(player);
                    int won = mine.m_128451_(WON);
                    int lost = mine.m_128451_(LOSSES);
                    say(d, player, npc, won > lost ? "ahead" : won < lost ? "behind" : "start", now);
                }
                case LEFT -> {
                    // (one who has their prize already has not given in)
                    end(d, player, npc, d.game.matches() > 0 ? null : "left");
                    return true;
                }
                case OVER -> {
                    end(d, player, npc, null);
                    return true;
                }
                default -> {
                }
            }
            tell(d, player, now);
        }
        return false;
    }

    /** A match done: counted, and what an evening like that is worth. */
    private static void match(Contest d, ServerPlayer player, Mob npc, boolean won, long now) {
        CompoundTag mine = FamilyServer.family(player);
        mine.m_128405_(won ? WON : LOSSES, mine.m_128451_(won ? WON : LOSSES) + 1);
        say(d, player, npc, won ? "loses" : "wins", now);
        LongingServer.eases(player, npc, (int) (Longing.EVENING * 0.4));
        long day = SeaTalkServer.day(player);
        if (!mine.m_128441_(DAY) || mine.m_128454_(DAY) != day) {
            mine.m_128356_(DAY, day);
            Hearts.regard(player, npc, REGARD);
        }
        if (!won) {
            kiss(player, npc);
        }
    }

    private static void prize(Contest d, ServerPlayer player, Mob npc, long now) {
        switch (d.game.prize()) {
            case SECRET -> say(d, player, npc, "secret", now);
            case PRAISE -> say(d, player, npc, "praise", now);
            default -> kiss(player, npc);
        }
    }

    private static void kiss(ServerPlayer player, Mob npc) {
        PieceSounds.play(npc, "piece.kibble.love", 0.6F, 1.0F);
        LongingServer.eases(player, npc, Longing.Ask.KISS.eases / 2);
    }

    static String line(LivingEntity npc, ServerPlayer player, String word) {
        CompoundTag mine = FamilyServer.family(player);
        int won = mine.m_128451_(WON);
        int lost = mine.m_128451_(LOSSES);
        return StareLines.get().pick(word, RomanceActs.temper(npc).name(), npc.m_217043_().m_188503_(1 << 20), player.m_36316_().getName(), 0)
            .replace("{score}", Math.max(won, lost) + " to " + Math.min(won, lost));
    }

    private static void say(Contest d, ServerPlayer player, LivingEntity npc, String word, long now) {
        d.spoke = now;
        PieceNetwork.sendTo(player, new S2CStareWord(line(npc, player, word)));
    }

    private static void tell(Contest d, ServerPlayer player, long now) {
        d.told = now;
        PieceNetwork.around(player, new S2CStare(player.m_19879_(), d.npc, true, d.start, d.temper.ordinal(), d.seed, d.game.moment(new StareMoment())));
    }

    // ------------------------------------------------------------------------------------------------------ the world's comings and goings

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void left(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            stops(player);
        }
    }

    @SubscribeEvent
    public static void came(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            free(player);
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        for (Contest d : new ArrayList<>(CONTESTS.values())) {
            ServerPlayer player = event.getServer().m_6846_().m_11259_(d.player);
            if (player != null) {
                stops(player);
            }
        }
        CONTESTS.clear();
        PARTNERS.clear();
        STARING.clear();
    }

    private static void stops(ServerPlayer player) {
        Contest d = CONTESTS.get(player.m_20148_());
        if (d != null) {
            end(d, player, player.m_9236_().m_6815_(d.npc) instanceof Mob mob ? mob : null, null);
        }
    }
}
