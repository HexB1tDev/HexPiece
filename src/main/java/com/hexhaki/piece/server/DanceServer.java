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

import com.hexhaki.piece.cosy.DanceScene;
import com.hexhaki.piece.cosy.LoveSounds;
import com.hexhaki.piece.dance.DanceGame;
import com.hexhaki.piece.dance.DanceLines;
import com.hexhaki.piece.dance.DanceMove;
import com.hexhaki.piece.dance.DanceSong;
import com.hexhaki.piece.family.Longing;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetServer;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.network.C2SDance;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CDance;
import com.hexhaki.piece.network.S2CDanceWord;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.SeaFighter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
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
 * A slow dance with one's partner, asked for in the talk's romance page or by the partner: a whole song in each other's arms, on land or on
 * a deck. What they dance is a game of the player's keys ({@link DanceGame}), told to everyone near (S2CDance) and drawn and played by
 * client/cosy/DanceFx. The player's own screen runs the same game so that a key answers at once; this one, a little behind so as to hear
 * of every key in time, decides what it was worth. No power works meanwhile ({@link Powers}, {@link #dancing}). It ends with the song,
 * when the player stops, and when anything hurts or moves either of them.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class DanceServer {
    /** Everyone near is told how it stands at least so often (ticks). */
    static final int KEYFRAME = 20;
    /** How late the word of a key may come (ticks), and how far its time may be from the server's own. */
    static final int SLACK = 12;
    static final double APART = 20.0;
    /** After any word, before the next that can wait (ticks); so many beats before the player's own lead they say what they would love. */
    static final int QUIET = 80;
    static final int LEAD = 5;
    /** The room it takes about the two of them (blocks to each side), and how far they may be moved in it. */
    static final double ROOM = 0.95;
    static final double MOVED = 1.6;
    /** A spring in the step after a dance to remember, once a day (ticks). */
    static final int SPRING = 20 * 60 * 5;
    static final int REGARD = 8;
    static final int REGARD_LOVELY = 5;
    /** In a player's own data while their powers are held off: put right at their next login if the game stopped in the middle of it. */
    private static final String HELD = "HexPieceDances";
    private static final String DAY = "Danced";
    private static final String SONG = "Song";

    /** One dance. */
    static final class Dance {
        final UUID player;
        final UUID partner;
        final int npc;
        final int seed;
        final DanceGame game;
        final float start;
        final Vec3 from;
        final long began;
        double turn;
        long told;
        long spoke;
        int led = -1;

        Dance(ServerPlayer player, LivingEntity npc, DanceSong song, long now) {
            this.player = player.m_20148_();
            this.partner = npc.m_20148_();
            this.npc = npc.m_19879_();
            this.seed = this.partner.hashCode();
            this.game = new DanceGame(song, DanceMove.favourite(RomanceActs.temper(npc)), SLACK);
            this.start = player.m_146908_();
            this.from = player.m_20182_();
            this.began = now;
            this.spoke = now;
        }
    }

    private static final Map<UUID, Dance> DANCES = WorldMemory.of(new HashMap<>());
    /** Those danced with, each with the same. */
    private static final Map<UUID, Dance> PARTNERS = WorldMemory.of(new HashMap<>());
    /** The players who dance, for any thread to ask. */
    private static final Set<UUID> DANCING = WorldMemory.of(ConcurrentHashMap.newKeySet());

    private DanceServer() {
    }

    /** Whether {@code player} is in the middle of a dance: none of their powers' keys is heard (network/PieceNetwork.power). */
    public static boolean dancing(Player player) {
        return player != null && DANCING.contains(player.m_20148_());
    }

    /** Whether {@code npc} is in the middle of one: nothing else moves it. */
    public static boolean dances(LivingEntity npc) {
        return !PARTNERS.isEmpty() && PARTNERS.containsKey(npc.m_20148_());
    }

    // ------------------------------------------------------------------------------------------------------ the first step, and the last

    /** Whether there is room to dance where {@code player} stands. */
    static boolean room(ServerPlayer player) {
        double a = Math.toRadians(player.m_146908_());
        double x = player.m_20185_() - Math.sin(a) * DanceScene.MIDDLE;
        double z = player.m_20189_() + Math.cos(a) * DanceScene.MIDDLE;
        double y = player.m_20186_();
        return player.m_20096_() && !player.m_20069_() && player.m_9236_().m_45756_(player, new AABB(x - ROOM, y + 0.55, z - ROOM, x + ROOM, y + 2.1, z + ROOM));
    }

    /** {@code player} and {@code npc} begin to dance; null once they do, else what the partner has to say about it (dance/DanceLines' word). */
    public static String start(ServerPlayer player, LivingEntity npc) {
        if (!(npc instanceof Mob mob) || !(player.m_9236_() instanceof ServerLevel level) || !npc.m_6084_() || FamilyServer.stage(player, npc) < FamilyServer.PARTNER
            || dancing(player) || dances(npc) || StareServer.staring(player) || DuoServer.busy(player) || StareServer.stares(npc) || DuoServer.with(npc) || CarryServer.carrying(player) || CarryServer.taken(player) || RomanceActs.held(player) || CosyServer.lies(npc)
            || npc.f_20916_ > 0 || npc instanceof SeaFighter fighter && fighter.fighting() || Transformed.zoan(player)) {
            return "notnow";
        }
        if (!room(player)) {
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
        Bedtime.ends(npc);
        RomanceActs.end(npc, player, now);
        CompoundTag mine = FamilyServer.family(player);
        // never the same song twice running
        DanceSong[] songs = DanceSong.values();
        int last = mine.m_128441_(SONG) ? mine.m_128451_(SONG) : -1;
        int next = last < 0 ? player.m_217043_().m_188503_(songs.length) : (last + 1 + player.m_217043_().m_188503_(songs.length - 1)) % songs.length;
        mine.m_128405_(SONG, next);
        Dance d = new Dance(player, npc, songs[next], now);
        DANCES.put(d.player, d);
        PARTNERS.put(d.partner, d);
        DANCING.add(d.player);
        if (!Powers.off(player)) {
            player.getPersistentData().m_128379_(HELD, true);
            Powers.set(player, true);
        }
        RomanceActs.gesture(npc, Gesture.CARRIED, now); // (in the player's arms: nobody pushes them)
        tell(d, player, now);
        say(d, player, npc, "start", now);
        LongingServer.teach(player, "dance", "Press each key as it reaches the ring. Hold the long ones and let go at the end.");
        return null;
    }

    /** Over, however it came to be: the partner on their feet before the player, the powers the player's own again. */
    private static void end(Dance d, ServerPlayer player, Mob npc, String word) {
        DANCES.remove(d.player, d);
        PARTNERS.remove(d.partner, d);
        DANCING.remove(d.player);
        if (npc != null) {
            RomanceActs.gesture(npc, Gesture.NONE, npc.m_9236_().m_46467_());
        }
        if (player == null) {
            return;
        }
        if (npc != null) {
            CarryServer.place(player, npc);
        }
        PieceNetwork.around(player, S2CDance.over(player.m_19879_(), d.npc));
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

    // ------------------------------------------------------------------------------------------------------ the song

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || DANCES.isEmpty() || !(event.player instanceof ServerPlayer player)
            || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        Dance d = DANCES.get(player.m_20148_());
        if (d == null) {
            return;
        }
        Mob mob = level.m_6815_(d.npc) instanceof Mob body && body.m_20148_().equals(d.partner) ? body : null;
        if (mob == null || !mob.m_6084_() || !player.m_6084_() || CarryServer.taken(player) || mob.f_20916_ > 0
            || Decks.aboard(player) == null && player.m_20182_().m_82557_(d.from) > MOVED * MOVED) {
            end(d, player, mob, null);
            return;
        }
        long now = level.m_46467_();
        mob.m_21573_().m_26573_();
        mob.m_6034_(player.m_20185_(), player.m_20186_(), player.m_20189_());
        mob.m_20334_(0.0, 0.0, 0.0);
        mob.f_19789_ = 0.0F;
        if ((now - d.began) % (Gesture.CARRIED.ticks / 2) == Gesture.CARRIED.ticks / 2 - 1) {
            RomanceActs.gesture(mob, Gesture.CARRIED, now); // (it never runs out)
        }
        DanceGame game = d.game;
        d.turn += DanceScene.turning(game.song.beat, game.move(), game.age(), game.end());
        game.tick();
        leads(d, player, mob, now);
        if (came(d, player, mob, now)) {
            return;
        }
        if (now - d.told >= KEYFRAME) {
            tell(d, player, now);
        }
    }

    /** The player's own lead is near: they say what they would love. */
    private static void leads(Dance d, ServerPlayer player, Mob npc, long now) {
        DanceGame game = d.game;
        int next = game.next();
        if (next < game.song.cues.size() && next != d.led && game.song.cues.get(next).move() == null
            && game.at() >= (game.song.cues.get(next).beat() - LEAD) * game.song.beat) {
            d.led = next;
            say(d, player, npc, "lead", now);
        }
    }

    /** What has come of it: a word, a sound; true if it is over. */
    private static boolean came(Dance d, ServerPlayer player, Mob npc, long now) {
        for (DanceGame.Event what : d.game.events()) {
            boolean quiet = now - d.spoke > QUIET;
            switch (what) {
                case FAVOURITE -> {
                    LoveTunes.voice(npc, LoveSounds.GIGGLE, 0.45F, 1.1F); // (no notes of its own over the music)
                    LongingServer.eases(player, npc, Longing.EVENING / 6);
                    say(d, player, npc, "favourite", now);
                }
                case MISSED -> {
                    if (quiet) {
                        say(d, player, npc, "missed", now);
                    }
                }
                case LANDED -> {
                    if (quiet && npc.m_217043_().m_188503_(2) == 0) {
                        say(d, player, npc, "landed", now);
                    }
                }
                case WHISPER -> {
                    LongingServer.eases(player, npc, Longing.Ask.WORDS.eases / 2);
                    say(d, player, npc, "whisper", now);
                }
                case FINALE -> {
                    LoveTunes.play(npc, LoveSounds.Tune.FULL);
                    say(d, player, npc, "finale", now);
                }
                case OVER -> {
                    over(d, player, npc);
                    return true;
                }
                default -> {
                }
            }
            tell(d, player, now);
        }
        return false;
    }

    /** The whole song danced: how it was, and what it was worth. */
    private static void over(Dance d, ServerPlayer player, Mob npc) {
        double how = d.game.soFar();
        boolean grand = how >= DanceGame.GRAND;
        boolean lovely = how >= DanceGame.LOVELY;
        PieceNetwork.sendTo(player, new S2CDanceWord((int) Math.round(how * 100.0), Math.min(100, d.game.best()), ""));
        LongingServer.eases(player, npc, (int) (Longing.EVENING * (0.35 + 0.55 * how)));
        CompoundTag mine = FamilyServer.family(player);
        long day = SeaTalkServer.day(player);
        if (lovely && (!mine.m_128441_(DAY) || mine.m_128454_(DAY) != day)) {
            mine.m_128356_(DAY, day);
            Hearts.regard(player, npc, grand ? REGARD : REGARD_LOVELY);
            if (grand) {
                player.m_7292_(new MobEffectInstance(MobEffects.f_19596_, SPRING, 0, false, false, true));
            }
        }
        end(d, player, npc, grand ? "grand" : lovely ? "lovely" : "clumsy");
    }

    /** A key of the player's, {@code at} ticks into the song as they heard it. */
    public static void key(ServerPlayer player, int what, int value, float at) {
        Dance d = DANCES.get(player.m_20148_());
        if (d == null || !(player.m_9236_() instanceof ServerLevel level) || !(level.m_6815_(d.npc) instanceof Mob npc) || !Float.isFinite(at)) {
            return;
        }
        double when = Math.max(d.game.at() - APART, Math.min(d.game.at() + APART, at));
        switch (what) {
            case C2SDance.PRESS -> d.game.press(DanceMove.byOrdinal(value), when);
            case C2SDance.LET -> d.game.let(when);
            case C2SDance.WHISPER -> d.game.whisper();
            case C2SDance.STOP -> {
                end(d, player, npc, "left");
                return;
            }
            default -> {
                return;
            }
        }
        came(d, player, npc, level.m_46467_());
    }

    static String line(LivingEntity npc, ServerPlayer player, String word) {
        return DanceLines.get().pick(word, RomanceActs.temper(npc).name(), npc.m_217043_().m_188503_(1 << 20), player.m_36316_().getName(), 0);
    }

    private static void say(Dance d, ServerPlayer player, LivingEntity npc, String word, long now) {
        d.spoke = now;
        PieceNetwork.sendTo(player, new S2CDanceWord(-1, 0, line(npc, player, word)));
    }

    private static void tell(Dance d, ServerPlayer player, long now) {
        d.told = now;
        DanceGame g = d.game;
        PieceNetwork.around(player, new S2CDance(player.m_19879_(), d.npc, true, g.song.ordinal(), g.at(), d.start, (float) d.turn, g.move().ordinal(), g.age(), g.end(),
            g.favourite.ordinal(), d.seed));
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
        for (Dance d : new ArrayList<>(DANCES.values())) {
            ServerPlayer player = event.getServer().m_6846_().m_11259_(d.player);
            if (player != null) {
                stops(player);
            }
        }
        DANCES.clear();
        PARTNERS.clear();
        DANCING.clear();
    }

    private static void stops(ServerPlayer player) {
        Dance d = DANCES.get(player.m_20148_());
        if (d != null) {
            end(d, player, player.m_9236_().m_6815_(d.npc) instanceof Mob mob ? mob : null, null);
        }
    }
}
