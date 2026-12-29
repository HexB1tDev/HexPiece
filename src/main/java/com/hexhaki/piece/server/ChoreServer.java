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

import com.hexhaki.piece.Guard;
import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.chore.ChoreLines;
import com.hexhaki.piece.chore.Larder;
import com.hexhaki.piece.cooking.Seafood;
import com.hexhaki.piece.duo.Solo;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.Locker;
import com.hexhaki.piece.mind.MindBudget;
import com.hexhaki.piece.npc.Acts;
import com.hexhaki.piece.npc.Dialogue;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.PathPace;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.npc.Wed;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A player's husband or wife lending a hand, for the asking: the family's chests put in order (chore/Sorting), a dish cooked and a thing made of what lies in them
 * (server/Bench: real recipes, real ingredients), a bag of theirs for the walk (server/Satchels). Unasked, they bring a hungry player something to eat and point
 * at a chest they can see that nobody has opened yet. They go from chest to chest on their feet, ashore here and aboard in fleet/DeckHome, and bring what
 * they made; what happens in the chests happens in one moment at the last of them, so that nothing is ever in their hands to be lost or doubled. It goes on only
 * while the player is in the world and near.
 */
public final class ChoreServer {
    /** What a player can ask for. */
    private enum Do {
        SORT("Could you sort our chests?"), COOK("Would you cook us something?"), MAKE("Could you make me something?"), BAG("Show me your bag."), STOP("Leave it. That's enough for now.");

        final String text;

        Do(String text) {
            this.text = text;
        }
    }

    private enum Kind {
        SORT, COOK, MAKE, FEED
    }

    /** How many chests they go to in one round at the most (all of them are seen to), and for a dish or a thing. */
    static final int ROUND = 5;
    static final int FETCH = 2;
    /** Longer than this it is given up (ticks), and a chest one does not get to is passed by; further from the player than this too (blocks). */
    static final long LASTS = 3000L;
    static final long STUCK = 160L;
    static final double FAR = 48.0;
    static final long WAITS = 700L;
    /** How near they stand to hand something over (blocks across). */
    static final double HANDS = 1.6;
    /** A chest in sight worth pointing at: so near (blocks), and how many are remembered. */
    static final double SIGHT = 14.0;
    static final int REMEMBERED = 256;
    static final int BATCH = 16;
    /** What is offered to be made besides what the player holds, in this order. */
    private static final List<String> USEFUL = List.of("hexhaki:fleet_cannonball", "minecraft:arrow", "minecraft:torch", "minecraft:oak_planks", "minecraft:spruce_planks", "minecraft:birch_planks",
        "minecraft:jungle_planks", "minecraft:acacia_planks", "minecraft:dark_oak_planks", "minecraft:mangrove_planks", "minecraft:cherry_planks", "minecraft:iron_ingot", "minecraft:chest",
        "minecraft:ladder", "minecraft:barrel", "minecraft:bucket", "minecraft:shield");

    /** Something they are at. */
    private static final class Job {
        final UUID player;
        final Kind kind;
        final long since;
        final List<Stores.Box> stops;
        /** What is to be made or brought, and how much of it. */
        Bench.Thing thing;
        ItemStack what = ItemStack.f_41583_;
        int many;
        int at;
        boolean worked;
        /** Something of it is in the bag for the player. */
        boolean hands;
        /** The hands at it since; -1 on the way. */
        long begun = -1L;
        long set = -1L;
        double[] stand;

        Job(UUID player, Kind kind, List<Stores.Box> stops, long since) {
            this.player = player;
            this.kind = kind;
            this.stops = stops;
            this.since = since;
        }

        Stores.Box stop() {
            return this.at < this.stops.size() ? this.stops.get(this.at) : null;
        }
    }

    /** A talk about it: with whom, and what the answers on the page stand for. */
    private record Talk(int npc, List<Object> answers) {
    }

    private static final Map<UUID, Job> JOBS = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Talk> TALKS = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> FED = WorldMemory.times(new HashMap<>());
    private static final Map<UUID, Set<BlockPos>> SEEN = WorldMemory.of(new HashMap<>());

    private ChoreServer() {
    }

    // ------------------------------------------------------------------------------------------------------ the talk

    private static String line(LivingEntity npc, ServerPlayer player, String word, String thing) {
        return ChoreLines.pick(word, RomanceActs.temper(npc).name(), npc.m_217043_().m_188503_(1 << 20), player.m_36316_().getName(), thing);
    }

    private static void says(LivingEntity npc, ServerPlayer player, String word, String thing) {
        String line = line(npc, player, word, thing);
        if (!line.isEmpty()) {
            NpcBarks.quiet(npc);
            Bubbles.say(npc, line);
        }
    }

    private static boolean ours(ServerPlayer player, LivingEntity npc) {
        return npc instanceof Mob && npc instanceof Acts && npc instanceof Wed && FamilyServer.stage(player, npc) >= FamilyServer.MARRIED;
    }

    /** The player asks for a hand. */
    static void asked(ServerPlayer player, LivingEntity npc, SeaTalk.Context c) {
        if (!ours(player, npc)) {
            SeaTalkServer.close(player, npc);
            return;
        }
        List<Object> can = new ArrayList<>(List.of(Do.SORT, Do.COOK, Do.MAKE, Do.BAG));
        boolean busy = JOBS.containsKey(npc.m_20148_());
        if (busy) {
            can.add(Do.STOP);
        }
        List<String> labels = new ArrayList<>();
        for (Object one : can) {
            labels.add(((Do) one).text);
        }
        page(player, npc, c, line(npc, player, busy ? "busy" : "asks", ""), Dialogue.Mood.GLAD, can, labels);
    }

    static boolean talks(ServerPlayer player, LivingEntity npc) {
        Talk going = TALKS.get(player.m_20148_());
        return going != null && going.npc == npc.m_19879_();
    }

    static void silent(ServerPlayer player) {
        TALKS.remove(player.m_20148_());
    }

    private static void page(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, String line, Dialogue.Mood mood, List<Object> answers, List<String> labels) {
        TALKS.put(player.m_20148_(), new Talk(npc.m_19879_(), answers));
        List<SeaTalk.Choice> choices = new ArrayList<>();
        List<String> all = new ArrayList<>(labels);
        for (int i = 0; i < labels.size(); i++) {
            choices.add(SeaTalk.Choice.values()[SeaTalk.Choice.ANSWER_1.ordinal() + i]);
        }
        choices.add(SeaTalk.Choice.LEAVE);
        all.add("");
        SeaTalkServer.send(player, npc, c, new SeaTalk.Page(line, choices, all), SeaTalkServer.Mode.SCENE, new SeaTalkServer.Tone("A helping hand", mood.ordinal(), new int[0]));
    }

    /** The player's {@code at}-th answer. */
    static void heard(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, int at) {
        Talk going = TALKS.get(player.m_20148_());
        if (going == null || at >= going.answers.size() || !ours(player, npc) || !(player.m_9236_() instanceof ServerLevel level)) {
            silent(player);
            SeaTalkServer.close(player, npc);
            return;
        }
        Object answer = going.answers.get(at);
        if (answer instanceof Bench.Thing thing) {
            orders(player, (Mob) npc, level, thing);
        } else if (answer == Do.BAG) {
            silent(player);
            SeaTalkServer.close(player, npc);
            says(npc, player, "bag", "");
            Satchels.open(player, npc, FamilyServer.name(npc));
        } else if (answer == Do.STOP) {
            drop((Mob) npc, level);
            ends(player, npc, "stopped", "");
        } else if (answer == Do.SORT) {
            sorts(player, (Mob) npc, level, c);
        } else {
            offers(player, (Mob) npc, level, c, answer == Do.COOK);
        }
    }

    /** They say it and go about it: the talk is over. */
    private static void ends(ServerPlayer player, LivingEntity npc, String word, String thing) {
        silent(player);
        SeaTalkServer.close(player, npc);
        says(npc, player, word, thing);
    }

    private static void sorts(ServerPlayer player, Mob npc, ServerLevel level, SeaTalk.Context c) {
        List<Stores.Box> all = Stores.near(npc, player, level);
        if (all.isEmpty()) {
            page(player, npc, c, line(npc, player, "nochest", ""), Dialogue.Mood.THINKING, List.of(), List.of());
            return;
        }
        begins(npc, new Job(player.m_20148_(), Kind.SORT, new ArrayList<>(all.subList(0, Math.min(ROUND, all.size()))), level.m_46467_()));
        ends(player, npc, "sort", "");
    }

    /** What they could cook, or make, of what there is: as many as a page has room for. */
    private static void offers(ServerPlayer player, Mob npc, ServerLevel level, SeaTalk.Context c, boolean food) {
        List<Stores.Box> all = Stores.near(npc, player, level);
        Bench bench = new Bench(all, Satchels.of(npc, level));
        List<Object> can = new ArrayList<>();
        if (food) {
            can.addAll(bench.dishes(level, SeaTalk.Choice.ANSWERS));
        } else {
            Set<Item> had = new HashSet<>();
            ItemStack held = player.m_21205_();
            if (Bench.plain(held)) {
                had.add(held.m_41720_());
                add(can, bench.thing(level, held.m_41720_(), BATCH, held.m_41741_() == 1));
            }
            boolean planks = false;
            for (String id : USEFUL) {
                Item item = GalleyServer.item(id);
                if (can.size() >= SeaTalk.Choice.ANSWERS || item == null || new ItemStack(item).m_41619_() || !had.add(item) || planks && id.endsWith("_planks")) {
                    continue;
                }
                planks |= add(can, bench.thing(level, item, BATCH, new ItemStack(item).m_41741_() == 1)) && id.endsWith("_planks");
            }
        }
        if (can.isEmpty()) {
            page(player, npc, c, line(npc, player, !food ? "nothing" : bench.raw(level) ? "nofuel" : "nofood", ""), Dialogue.Mood.THINKING, List.of(), List.of());
            return;
        }
        List<String> labels = new ArrayList<>();
        for (Object one : can) {
            Bench.Thing thing = (Bench.Thing) one;
            labels.add((thing.many() > 1 ? thing.many() + " " : "") + name(thing.gives()) + (food ? ", please." : "."));
        }
        page(player, npc, c, line(npc, player, food ? "dishes" : "things", ""), Dialogue.Mood.GLAD, can, labels);
    }

    private static boolean add(List<Object> to, Bench.Thing thing) {
        return thing != null && to.add(thing);
    }

    private static String name(ItemStack stack) {
        String id = Bench.id(stack);
        return id.startsWith("minecraft:") || Seafood.of(id) != null ? Seafood.title(id) : stack.m_41786_().getString();
    }

    private static void orders(ServerPlayer player, Mob npc, ServerLevel level, Bench.Thing thing) {
        List<Stores.Box> all = Stores.near(npc, player, level);
        boolean food = Larder.worth(Bench.id(thing.gives())) > 0;
        Job job = new Job(player.m_20148_(), food ? Kind.COOK : Kind.MAKE, new ArrayList<>(all.subList(0, Math.min(FETCH, all.size()))), level.m_46467_());
        job.thing = thing;
        job.what = one(thing.gives());
        job.many = thing.many();
        begins(npc, job);
        ends(player, npc, food ? "cook" : "make", name(thing.gives()));
    }

    private static ItemStack one(ItemStack of) {
        ItemStack out = of.m_41777_();
        out.m_41764_(1);
        return out;
    }

    // ------------------------------------------------------------------------------------------------------ at it

    private static void begins(Mob npc, Job job) {
        JOBS.put(npc.m_20148_(), job);
    }

    /** Whatever they are at is left: what is made already stays in the bag. */
    private static void drop(Mob npc, ServerLevel level) {
        Job job = JOBS.remove(npc.m_20148_());
        if (job != null) {
            lid(level, job.stop(), job, false);
            if (((Acts) npc).gesture() == Gesture.TIDY || ((Acts) npc).gesture() == Gesture.OFFER) {
                ((Acts) npc).act(Gesture.NONE, level.m_46467_());
            }
        }
    }

    /** What they are at, if it goes on: the player near, and not for ever. */
    private static Job job(Mob npc, ServerLevel level, long now) {
        Job job = JOBS.get(npc.m_20148_());
        if (job == null) {
            return null;
        }
        if (now - job.since > LASTS || now < job.since || !(level.m_46003_(job.player) instanceof ServerPlayer player) || !player.m_6084_() || player.m_20280_(npc) > FAR * FAR
            || !ours(player, npc)) {
            drop(npc, level);
            return null;
        }
        return job;
    }

    private static ServerPlayer player(Mob npc, ServerLevel level) {
        String id = FamilyServer.partnerOf(npc);
        return !id.isEmpty() && level.m_46003_(UUID.fromString(id)) instanceof ServerPlayer player && player.m_6084_() && !player.m_5833_() ? player : null;
    }

    /** One tick of a husband's or wife's help (npc/Civilian, npc/SeaFighter), after all that comes before it: true while it has them. */
    public static boolean drives(Mob npc, ServerLevel level, long now) {
        if (((Wed) npc).wedTo().isEmpty()) {
            return false;
        }
        Job job = JOBS.isEmpty() ? null : job(npc, level, now);
        if (job == null) {
            looks(npc, level, now);
            return false;
        }
        if (Decks.aboard(npc) != null) {
            return true; // (fleet/DeckHome walks them)
        }
        Acts acts = (Acts) npc;
        Stores.Box box = job.stop();
        if (box != null) {
            if (box.at() == null) {
                job.at = job.stops.size(); // (a chest of a ship they have left)
                work(npc, job, level);
                return true;
            }
            chest(npc, job, box, acts, level, now);
            return true;
        }
        if (!job.worked) {
            work(npc, job, level);
        }
        if (!job.hands) {
            JOBS.remove(npc.m_20148_());
            return false;
        }
        gives(npc, job, acts, level, now);
        return true;
    }

    /** To the chest {@code box}, and at it. */
    private static void chest(Mob npc, Job job, Stores.Box box, Acts acts, ServerLevel level, long now) {
        if (job.begun >= 0L) {
            long t = now - job.begun;
            npc.m_21573_().m_26573_();
            turn(npc, box.at().m_123341_() + 0.5, box.at().m_123343_() + 0.5);
            if (t > 2 && t < Solo.TIDY.ticks() - 2 && acts.gesture() != Gesture.TIDY) {
                job.begun = -1L; // (something else came between: once more)
                lid(level, box, job, false);
                return;
            }
            if (t == 12L) {
                lid(level, box, job, true);
            } else if (t == Solo.TIDIED) {
                if (job.at == job.stops.size() - 1) {
                    work(npc, job, level);
                }
            } else if (t == 81L) { // (under their hands)
                lid(level, box, job, false);
            } else if (t >= Solo.TIDY.ticks()) {
                next(job);
            }
            return;
        }
        if (job.set < 0L) {
            job.set = now;
            job.stand = stand(npc, level, box.at());
        }
        if (job.stand == null || now - job.set > STUCK) {
            next(job); // no way to stand at it: it is seen to with the others
            return;
        }
        double off = Math.hypot(job.stand[0] - npc.m_20185_(), job.stand[2] - npc.m_20189_());
        boolean level1 = Math.abs(job.stand[1] - npc.m_20186_()) < 1.1;
        if (level1 && (off < 0.35 || off < 0.8 && npc.m_21573_().m_26571_())) {
            npc.m_21573_().m_26573_();
            if (turn(npc, box.at().m_123341_() + 0.5, box.at().m_123343_() + 0.5)) {
                acts.act(Gesture.TIDY, now);
                job.begun = now;
            }
            return;
        }
        if (npc.m_21573_().m_26571_() && PathPace.beat(now, npc, 10) && Minds.take(MindBudget.Cost.PATH, now)) {
            npc.m_21573_().m_26519_(job.stand[0], job.stand[1], job.stand[2], 1.0);
        }
    }

    private static void next(Job job) {
        job.at++;
        job.begun = -1L;
        job.set = -1L;
        job.stand = null;
    }

    /** Where one stands to reach into the chest at {@code at}: the free side of it nearest to them, null if there is none. */
    private static double[] stand(Mob npc, ServerLevel level, BlockPos at) {
        double[] best = null;
        double least = Double.MAX_VALUE;
        for (int[] way : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            for (int down = 0; down <= 1; down++) {
                BlockPos foot = at.m_7918_(way[0], -down, way[1]);
                if (!free(level, foot) || !free(level, foot.m_7918_(0, 1, 0)) || free(level, foot.m_7495_())) {
                    continue;
                }
                double[] to = {at.m_123341_() + 0.5 + way[0] * 0.94, foot.m_123342_(), at.m_123343_() + 0.5 + way[1] * 0.94};
                double off = npc.m_20275_(to[0], to[1], to[2]);
                if (off < least) {
                    least = off;
                    best = to;
                }
            }
        }
        return best;
    }

    private static boolean free(ServerLevel level, BlockPos at) {
        return Loaded.at(level, at) && level.m_8055_(at).m_60812_(level, at).m_83281_();
    }

    private static void lid(ServerLevel level, Stores.Box box, Job job, boolean up) {
        if (box != null && box.at() != null && (up || job.begun >= 0L)) {
            RuinChests.lid(level, box.at(), up);
        }
    }

    /** {@code npc} turned a little further toward (x, z), body and head; whether they face it. */
    private static boolean turn(Mob npc, double x, double z) {
        float to = (float) Math.toDegrees(Math.atan2(npc.m_20185_() - x, z - npc.m_20189_()));
        float off = ((to - npc.f_20883_) % 360.0F + 540.0F) % 360.0F - 180.0F;
        float yaw = npc.f_20883_ + Math.max(-14.0F, Math.min(14.0F, off));
        npc.m_146922_(yaw);
        npc.f_20883_ = yaw;
        npc.m_5616_(yaw);
        return Math.abs(off) <= 14.0F;
    }

    /** What the job is for, in one moment: the chests in order, the dish or the thing out of what is in them and in the bag, the food in the bag. */
    private static void work(Mob npc, Job job, ServerLevel level) {
        if (job.worked) {
            return;
        }
        job.worked = true;
        ServerPlayer player = player(npc, level);
        if (player == null) {
            return;
        }
        try {
            List<Stores.Box> all = Stores.near(npc, player, level);
            Locker bag = Satchels.of(npc, level);
            switch (job.kind) {
                case SORT -> says(npc, player, all.isEmpty() ? "nochest" : new Bench(all, null).tidy(all) == Bench.Tidied.DONE ? "sorted" : "tidy", "");
                case COOK, MAKE -> {
                    job.hands = new Bench(all, bag).make(level, job.thing);
                    if (!job.hands) {
                        says(npc, player, "gone", name(job.what));
                    } else if (job.kind == Kind.COOK) {
                        FED.put(npc.m_20148_(), level.m_46467_() + Larder.AGAIN);
                    }
                }
                case FEED -> job.hands = new Bench(List.of(), bag).count(job.what) >= job.many || new Bench(all, bag).fetch(job.what, job.many);
            }
        } catch (RuntimeException failure) {
            job.hands = false;
            Guard.failed(failure, "ChoreServer: a hand lent");
        }
    }

    /** To the player with it, and into their hands. */
    private static void gives(Mob npc, Job job, Acts acts, ServerLevel level, long now) {
        ServerPlayer player = player(npc, level);
        if (player == null) {
            return;
        }
        if (job.set < 0L) {
            job.set = now;
        }
        if (job.begun >= 0L) {
            long t = now - job.begun;
            npc.m_21573_().m_26573_();
            turn(npc, player.m_20185_(), player.m_20189_());
            if (t == Solo.GIVEN) {
                hand(npc, level);
            } else if (t >= Solo.OFFER.ticks()) {
                JOBS.remove(npc.m_20148_());
            }
            return;
        }
        if (now - job.set > WAITS) {
            says(npc, player, "keeps", name(job.what));
            JOBS.remove(npc.m_20148_());
            return;
        }
        double off = Math.hypot(player.m_20185_() - npc.m_20185_(), player.m_20189_() - npc.m_20189_());
        if (off <= HANDS && Math.abs(player.m_20186_() - npc.m_20186_()) < 1.3) {
            npc.m_21573_().m_26573_();
            if (turn(npc, player.m_20185_(), player.m_20189_()) && waits(player)) {
                acts.act(Gesture.OFFER, now);
                job.begun = now;
                says(npc, player, job.kind == Kind.FEED ? "hungry" : job.kind == Kind.COOK ? "cooked" : "made", name(job.what));
            }
        } else if (PathPace.beat(now, npc, 10) && Minds.take(MindBudget.Cost.PATH, now)) {
            npc.m_21573_().m_26519_(player.m_20185_(), player.m_20186_(), player.m_20189_(), off > 8.0 ? 1.25 : 1.0);
        }
    }

    /** Whether {@code player} can be handed something now: awake, on their feet, their hands free. */
    private static boolean waits(ServerPlayer player) {
        return player.m_6084_() && !player.m_5803_() && !player.m_20159_() && !CarryServer.carrying(player) && !Recovery.fought(player, 60);
    }

    // ------------------------------------------------------------------------------------------------------ aboard (fleet/DeckHome)

    /** Whether {@code npc} has something to see to aboard. */
    public static boolean on(Mob npc, ServerLevel level) {
        return !JOBS.isEmpty() && job(npc, level, level.m_46467_()) != null;
    }

    /** The piece of hers they are to go to next; null: the round is done, and what it was for as well. */
    public static String stop(Mob npc, ServerLevel level) {
        Job job = JOBS.get(npc.m_20148_());
        if (job == null) {
            return null;
        }
        Stores.Box box = job.stop();
        if (box != null && box.socket() != null) {
            return box.socket();
        }
        job.at = job.stops.size();
        work(npc, job, level);
        return null;
    }

    /** At the tick everything lies where it belongs. */
    public static void tidied(Mob npc, ServerLevel level) {
        Job job = JOBS.get(npc.m_20148_());
        if (job != null && job.at == job.stops.size() - 1) {
            work(npc, job, level);
        }
    }

    /** Done with that chest, or no way to it: the next. */
    public static void passed(Mob npc) {
        Job job = JOBS.get(npc.m_20148_());
        if (job != null) {
            next(job);
        }
    }

    /** Whom they bring something, if they have it and that one can be handed it. */
    public static ServerPlayer taker(Mob npc, ServerLevel level) {
        Job job = JOBS.get(npc.m_20148_());
        ServerPlayer player = job == null || !job.hands ? null : player(npc, level);
        return player != null && waits(player) ? player : null;
    }

    /** They hold it out. */
    public static void offers(Mob npc, ServerLevel level) {
        Job job = JOBS.get(npc.m_20148_());
        ServerPlayer player = job == null ? null : player(npc, level);
        if (player != null) {
            says(npc, player, job.kind == Kind.FEED ? "hungry" : job.kind == Kind.COOK ? "cooked" : "made", name(job.what));
        }
    }

    /** Over: what nobody was there to take stays in the bag, and they say so. */
    public static void over(Mob npc, ServerLevel level) {
        Job job = JOBS.remove(npc.m_20148_());
        ServerPlayer player = job == null || !job.hands ? null : player(npc, level);
        if (player != null) {
            says(npc, player, "keeps", name(job.what));
        }
    }

    /** What they brought out of the bag into the player's pack; what finds no room there stays in it. */
    public static void hand(Mob npc, ServerLevel level) {
        Job job = JOBS.get(npc.m_20148_());
        ServerPlayer player = job == null || !job.hands ? null : player(npc, level);
        if (player == null) {
            return;
        }
        job.hands = false;
        Locker bag = Satchels.of(npc, level);
        int left = job.many;
        boolean full = false;
        for (int k = bag.m_6643_() - 1; k >= 0 && left > 0 && !full; k--) {
            ItemStack there = bag.m_8020_(k);
            if (there.m_41619_() || !ItemStack.m_150942_(there, job.what)) {
                continue;
            }
            ItemStack some = there.m_41777_();
            int take = Math.min(left, there.m_41613_());
            some.m_41764_(take);
            player.m_150109_().m_36054_(some);
            int went = take - some.m_41613_();
            full = went < take;
            ItemStack rest = there.m_41777_();
            rest.m_41774_(went);
            bag.m_6836_(k, rest.m_41619_() ? ItemStack.f_41583_ : rest);
            left -= went;
        }
        if (full) {
            says(npc, player, "noroom", name(job.what));
        }
    }

    // ------------------------------------------------------------------------------------------------------ unasked

    /** With nothing to do: is the player hungry, does anything lie about on a walk, is there a chest to be seen? */
    private static void looks(Mob npc, ServerLevel level, long now) {
        if (!PathPace.beat(now, npc, 10)) {
            return;
        }
        ServerPlayer player = player(npc, level);
        if (player == null || player.m_20280_(npc) > FAR * FAR) {
            return;
        }
        try {
            if (PathPace.beat(now, npc, 100)) {
                feeds(npc, player, level, now);
            }
            if (ShipFamily.heels(npc) && Decks.aboard(npc) == null) {
                Satchels.picks(npc, player, level, now);
                if (PathPace.beat(now, npc, 40)) {
                    spots(npc, player, level, now);
                }
            }
        } catch (RuntimeException failure) {
            Guard.failed(failure, "ChoreServer: a look about");
        }
    }

    /** The player is hungry and nothing is the matter: something ready out of the bag or the chests, else something cooked. */
    private static void feeds(Mob npc, ServerPlayer player, ServerLevel level, long now) {
        int food = player.m_36324_().m_38702_();
        Long next = FED.get(npc.m_20148_());
        if (food > Larder.HUNGRY || next != null && now < next && next - now <= Larder.AGAIN || player.m_7500_() || !waits(player) || Recovery.fought(player, Larder.CALM)
            || player.m_20280_(npc) > 24.0 * 24.0 || Hearts.hurt(npc) || !ours(player, npc) || SeaTalkServer.talking(player)) {
            return;
        }
        FED.put(npc.m_20148_(), now + 600L); // (asked again in half a minute if there is nothing)
        Locker bag = Satchels.of(npc, level);
        List<Stores.Box> all = List.of();
        ItemStack ready = new Bench(all, bag).ready();
        Job job = null;
        if (!ready.m_41619_()) {
            job = new Job(player.m_20148_(), Kind.FEED, new ArrayList<>(), now);
            job.many = Math.min(new Bench(all, bag).count(ready), Larder.brings(food, Larder.worth(Bench.id(ready))));
        } else {
            all = Stores.near(npc, player, level);
            if (all.isEmpty()) {
                return;
            }
            Bench bench = new Bench(all, bag);
            ready = bench.ready();
            if (!ready.m_41619_()) {
                job = new Job(player.m_20148_(), Kind.FEED, new ArrayList<>(all.subList(0, 1)), now);
                job.many = Math.min(bench.count(ready), Larder.brings(food, Larder.worth(Bench.id(ready))));
            } else {
                List<Bench.Thing> dishes = bench.dishes(level, 1);
                if (dishes.isEmpty()) {
                    return;
                }
                job = new Job(player.m_20148_(), Kind.COOK, new ArrayList<>(all.subList(0, Math.min(FETCH, all.size()))), now);
                job.thing = dishes.get(0);
                job.many = job.thing.many();
                ready = one(job.thing.gives());
            }
        }
        job.what = ready;
        FED.put(npc.m_20148_(), now + Larder.AGAIN);
        begins(npc, job);
    }

    /** On a walk: a chest that nobody has opened yet, in plain sight; pointed at once. */
    private static void spots(Mob npc, ServerPlayer player, ServerLevel level, long now) {
        BlockPos here = npc.m_20183_();
        int reach = (int) SIGHT;
        Set<BlockPos> seen = SEEN.computeIfAbsent(npc.m_20148_(), k -> new HashSet<>());
        if (seen.size() > REMEMBERED) {
            seen.clear();
        }
        for (int cx = here.m_123341_() - reach >> 4; cx <= here.m_123341_() + reach >> 4; cx++) {
            for (int cz = here.m_123343_() - reach >> 4; cz <= here.m_123343_() + reach >> 4; cz++) {
                LevelChunk chunk = level.m_7726_().m_7131_(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (Map.Entry<BlockPos, BlockEntity> e : chunk.m_62954_().entrySet()) {
                    BlockPos at = e.getKey();
                    if (seen.contains(at) || npc.m_20275_(at.m_123341_() + 0.5, at.m_123342_() + 0.5, at.m_123343_() + 0.5) > SIGHT * SIGHT ) {
                        continue;
                    }
                    if (!RuinChests.waits(e.getValue(), player, now)) {
                        if (!(e.getValue() instanceof Container) || !RuinChests.everyones(e.getValue())) {
                            seen.add(at); // (opened once, it stays so)
                        }
                        continue;
                    }
                    if (!Minds.take(MindBudget.Cost.LOOK, now)) {
                        return;
                    }
                    Vec3 mid = new Vec3(at.m_123341_() + 0.5, at.m_123342_() + 0.6, at.m_123343_() + 0.5);
                    BlockHitResult met = level.m_45547_(new ClipContext(npc.m_146892_(), mid, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, npc));
                    if (met.m_6662_() != HitResult.Type.MISS && !met.m_82425_().equals(at)) {
                        continue; // something is before it
                    }
                    if (Ashore.hints(player, line(npc, player, "chest", ""), mid)) {
                        seen.add(at);
                    }
                    return;
                }
            }
        }
    }
}
