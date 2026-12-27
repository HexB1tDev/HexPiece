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
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Dialogue;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.HeartTalk;
import com.hexhaki.piece.npc.SeaBonds;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.quest.Deed;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Conversations that go somewhere (npc/Dialogue has them), the server's half. What a player does is counted ({@link #deed}): who fell to
 * them, what they sank and robbed, the times they died, the names they made. Everybody who knows them remembers how much of it they had
 * heard when the two last spoke of it, and what the player gave their word on. When there is something to say about it, the player's partner,
 * their child, a shipmate or a friend comes over in a quiet moment and opens the talk themselves ({@link #comes}); otherwise the player asks
 * them about whatever there is that day. Each answer stands for something, and what they make of it is their own creed's.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class DialogueServer {
    /** The most trust a day's conversations bring. */
    static final int A_DAY = 9;
    /** How far off they come from (blocks): the player's own people, and a friend ashore. */
    static final double OWN = 24.0;
    static final double FRIENDS = 12.0;
    /** How close they come before they speak, how far off they give it up. */
    static final double NEAR = 2.3;
    static final double GONE = 40.0;
    /** How long the walk over may take, how often there is a look round, and how long the player has been at peace and standing about by then (ticks). */
    static final int WALK = 500;
    static final int EVERY = 40;
    static final int PEACE = 300;
    static final int STILL = 40;
    /** From one of them coming over to the next at the earliest: half a day. After joining the world: a minute. */
    static final int BETWEEN = 12_000;
    static final int FIRST = 1200;
    /** The days before the same thing is brought up again, and before a promise is spoken of as kept. */
    static final int AGAIN = 8;
    static final int KEPT = 5;
    /** Left standing there unanswered: what it costs, and how soon a leave is one (ticks: after that the words were only never read). */
    static final int SNUB = -2;
    static final int READ = 280;

    /** One under way: with whom, which, the life it is filled in with, what was said last, its answers as they stand, whether anything was answered. */
    private static final class Going {
        final UUID npc;
        final Dialogue.Scene scene;
        final Dialogue.Life life;
        final long began;
        Dialogue.Node node;
        List<Dialogue.Answer> answers = List.of();
        boolean answered;
        /** How the wish for a child stood before this was begun (null: it is about something else). */
        com.hexhaki.piece.family.BabyWish.State wished;
        /** It ended in anger; it ended with a yes to a child. */
        boolean mad;
        boolean agreed;

        Going(UUID npc, Dialogue.Scene scene, Dialogue.Life life, long began) {
            this.npc = npc;
            this.scene = scene;
            this.life = life;
            this.began = began;
            this.node = scene.first();
        }
    }

    /** Somebody on the way over: to whom, about what, since when. */
    private record Coming(UUID player, Dialogue.Scene scene, long began) {
    }

    /** One player's quiet: at peace since, standing about since, where, when somebody may come next. */
    private static final class Quiet {
        long peaceFrom;
        long stillFrom;
        Vec3 at = Vec3.f_82478_;
        long next;
    }

    private static final Map<UUID, Going> GOING = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, List<Dialogue.Scene>> ASKS = WorldMemory.of(new HashMap<>());
    private static final Map<Integer, Coming> COMING = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Quiet> QUIET = WorldMemory.of(new HashMap<>());

    private DialogueServer() {
    }

    // ------------------------------------------------------------------------------------------------------ what the player did

    private static final String DEEDS = "Deeds";

    private static CompoundTag deeds(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        if (!root.m_128441_(DEEDS)) {
            root.m_128365_(DEEDS, new CompoundTag());
        }
        return root.m_128469_(DEEDS);
    }

    /** {@code n} more of {@code what} (npc/Dialogue.COUNTS). */
    static void count(ServerPlayer player, String what, int n) {
        CompoundTag deeds = deeds(player);
        deeds.m_128405_(what, deeds.m_128451_(what) + n);
    }

    /** A deed of {@code player}'s (every one the quests hear of: server/Quests.post): what people talk about is counted. */
    static void deed(ServerPlayer player, Deed deed, String detail, int n) {
        String of = detail == null ? "" : detail;
        switch (deed) {
            case KILL -> {
                String who = of.startsWith("npc:pirate") ? "pirates" : of.startsWith("npc:marine") ? "marines" : of.equals("civilian") ? "folk"
                    : of.equals("player") ? "players" : "";
                if (!who.isEmpty()) {
                    count(player, who, n);
                    count(player, "blood", n);
                } else if (of.startsWith("beast:")) {
                    count(player, "beasts", n);
                } else if (of.startsWith("boss:") || of.startsWith("warlord:")) {
                    count(player, "feats", n);
                }
            }
            case SINK -> count(player, "sunk", n);
            case ROB -> count(player, "robbed", n);
            case TREASURE -> count(player, "treasure", n);
            case FAMILY_GIFT -> {
                if (of.startsWith("partner:")) {
                    count(player, "gifts", n);
                }
            }
            default -> {
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void died(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            count(player, "deaths", 1);
            dropped(player);
        }
    }

    // ------------------------------------------------------------------------------------------------------ what they know of it

    /** Whose conversations {@code npc} has with the player. */
    static Dialogue.Who who(SeaTalk.Context c) {
        return c.speaker() == SeaTalk.Speaker.CHILD ? Dialogue.Who.CHILD : c.family().partner() ? Dialogue.Who.PARTNER : c.ally() ? Dialogue.Who.CREW
            : own(c);
    }

    private static Dialogue.Who own(SeaTalk.Context c) {
        return switch (c.speaker()) {
            case PIRATE -> Dialogue.Who.PIRATE;
            case MARINE -> Dialogue.Who.MARINE;
            case CHILD -> Dialogue.Who.CHILD;
            default -> Dialogue.Who.FOLK;
        };
    }

    private static CompoundTag bond(ServerPlayer player, LivingEntity npc, SeaTalk.Context c) {
        return SeaTalkServer.bond(npc, player, c.speaker(), c.player());
    }

    private static void keep(ServerPlayer player, LivingEntity npc, CompoundTag bond) {
        SeaTalkServer.talks(npc).m_128365_(player.m_20148_().toString(), bond);
    }

    /** What {@code npc} believes in, if the player has found it out: npc/Dialogue.Word's number, else -1. */
    static int creed(ServerPlayer player, LivingEntity npc, SeaTalk.Context c) {
        return bond(player, npc, c).m_128471_("Creed") ? Dialogue.Creed.of(c.temper(), c.seed()).most().ordinal() : -1;
    }

    /** The player's life as {@code npc} knows it: npc/HeartTalk's facts, what was done since the two last spoke of it, the promises. */
    private static Dialogue.Life life(ServerPlayer player, LivingEntity npc, SeaTalk.Context c) {
        HeartTalk.Facts facts = HeartServer.facts(player, npc, c);
        Dialogue.Life life = new Dialogue.Life(facts);
        CompoundTag bond = bond(player, npc, c);
        CompoundTag deeds = deeds(player);
        int day = (int) SeaTalkServer.day(player);
        for (String what : Dialogue.COUNTS) {
            String at = "At_" + what;
            int all = deeds.m_128451_(what);
            if (what.equals("away")) {
                life.count(what, bond.m_128451_("AwayWas"));
            } else {
                if (!bond.m_128441_(at)) {
                    bond.m_128405_(at, all); // what happened before they knew each other is not theirs to speak of
                }
                life.count(what, Math.max(0, all - bond.m_128451_(at)));
            }
        }
        for (String promise : Dialogue.PROMISES) {
            if (!bond.m_128441_("P_" + promise)) {
                continue;
            }
            facts.is("gave." + promise, true);
            boolean broken = promise.equals("home") ? bond.m_128451_("AwayWas") >= 3 : deeds.m_128451_(counted(promise)) > bond.m_128451_("PAt_" + promise);
            facts.is("broke." + promise, broken);
            facts.is("kept." + promise, !broken && !bond.m_128471_("PK_" + promise) && day - bond.m_128451_("P_" + promise) >= KEPT);
        }
        SeaTalk.Family family = c.family();
        int level = c.standing().level();
        facts.is("friend", c.ally() || family.partner() || c.speaker() == SeaTalk.Speaker.CHILD || c.regard() >= SeaBonds.FRIEND);
        facts.is("woman", c.female()).is("man", !c.female());
        WishServer.facts(player, npc, c, facts);
        facts.is("known", level >= 1).is("feared", level >= 2).is("bounty", c.standing().side() == Faction.PIRATE && c.standing().renown() > 0);
        keep(player, npc, bond);
        return life;
    }

    /** What is counted against a promise. */
    private static String counted(String promise) {
        return switch (promise) {
            case "blood" -> "blood";
            case "folk" -> "folk";
            case "rob" -> "robbed";
            default -> "deaths";
        };
    }

    /** Every conversation {@code bond} remembers, the one told longest ago first; only those of the last {@code days} days. */
    private static List<String> told(CompoundTag bond, int today, int days) {
        CompoundTag had = bond.m_128469_("Scenes");
        List<String> out = new ArrayList<>();
        for (String id : had.m_128431_()) {
            if (today - had.m_128451_(id) < days) {
                out.add(id);
            }
        }
        out.sort(Comparator.<String>comparingInt(had::m_128451_).thenComparing(Comparator.naturalOrder()));
        return out;
    }

    /** {@code scene} is told: remembered, and what it was about is spoken of. */
    private static void remember(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, Dialogue.Scene scene) {
        CompoundTag bond = bond(player, npc, c);
        CompoundTag deeds = deeds(player);
        int day = (int) SeaTalkServer.day(player);
        CompoundTag had = bond.m_128469_("Scenes");
        had.m_128405_(scene.id(), day);
        bond.m_128365_("Scenes", had);
        List<String> counts = new ArrayList<>(scene.counts());
        for (String term : scene.when()) {
            if (term.startsWith("broke.")) {
                String promise = term.substring(6);
                bond.m_128473_("P_" + promise); // it is broken: there is nothing more to keep, until it is given again
                counts.add(promise.equals("home") ? "away" : counted(promise));
            } else if (term.startsWith("kept.")) {
                bond.m_128379_("PK_" + term.substring(5), true);
            }
        }
        if (counts.contains("folk") || counts.contains("marines") || counts.contains("pirates") || counts.contains("players")) {
            counts.add("blood"); // (they are counted in it too)
        } else if (counts.contains("blood")) {
            counts.addAll(List.of("marines", "pirates", "players"));
        }
        for (String what : counts) {
            if (what.equals("away")) {
                bond.m_128473_("AwayWas");
            } else {
                bond.m_128405_("At_" + what, deeds.m_128451_(what));
            }
        }
        if (scene.theirs()) {
            bond.m_128405_("TheirsDay", day);
        }
        keep(player, npc, bond);
    }

    /** What {@code npc} has on their mind about the player now; null if there is nothing (or it was today already). */
    private static Dialogue.Scene theirs(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, Dialogue.Life life) {
        CompoundTag bond = bond(player, npc, c);
        int day = (int) SeaTalkServer.day(player);
        if (bond.m_128441_("TheirsDay") && bond.m_128451_("TheirsDay") == day || npc instanceof Child child && !child.age().talks()) {
            return null;
        }
        return Dialogue.get().theirs(who(c), c.temper(), life, told(bond, day, AGAIN));
    }

    // ------------------------------------------------------------------------------------------------------ the talk itself

    /** The player's {@code choice} on the way to a conversation or in one. */
    static void heard(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, SeaTalk.Choice choice) {
        if (choice.ask() >= 0) {
            List<Dialogue.Scene> asks = ASKS.getOrDefault(player.m_20148_(), List.of());
            if (choice.ask() < asks.size()) {
                begin(player, npc, c, asks.get(choice.ask()), life(player, npc, c));
                return;
            }
        } else if (choice.answer() >= 0) {
            Going going = GOING.get(player.m_20148_());
            if (going != null && going.npc.equals(npc.m_20148_()) && choice.answer() < going.answers.size()) {
                said(player, npc, c, going, going.answers.get(choice.answer()));
                return;
            }
        }
        subjects(player, npc, c);
    }

    /** What there is to talk about today. */
    private static void subjects(ServerPlayer player, LivingEntity npc, SeaTalk.Context c) {
        GOING.remove(player.m_20148_());
        Dialogue.Life life = life(player, npc, c);
        int day = (int) SeaTalkServer.day(player);
        List<String> told = told(bond(player, npc, c), day, Integer.MAX_VALUE);
        int seed = day * 31 + c.seed();
        List<Dialogue.Scene> asks = new ArrayList<>(Dialogue.get().subjects(who(c), c.temper(), life, told, seed, SeaTalk.Choice.ASKS));
        List<String> words = new ArrayList<>();
        for (Dialogue.Scene scene : asks) {
            words.add(HeartTalk.fill(scene.ask(), life.facts));
        }
        ASKS.put(player.m_20148_(), asks);
        SeaTalkServer.send(player, npc, c, SeaTalk.talk(c, words), SeaTalkServer.Mode.TALK);
    }

    private static void begin(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, Dialogue.Scene scene, Dialogue.Life life) {
        Going going = new Going(npc.m_20148_(), scene, life, npc.m_9236_().m_46467_());
        GOING.put(player.m_20148_(), going);
        remember(player, npc, c, scene);
        com.hexhaki.piece.family.BabyWish.Word wish = WishServer.word(scene.when());
        if (wish != com.hexhaki.piece.family.BabyWish.Word.NOTHING) {
            going.wished = WishServer.state(player);
            WishServer.spoken(player, wish);
        }
        show(player, npc, c, going);
    }

    /** The player gave {@code answer}: the trust it brings, the word given with it, and what comes back. */
    private static void said(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, Going going, Dialogue.Answer answer) {
        Dialogue.Creed creed = Dialogue.Creed.of(c.temper(), c.seed());
        int fit = creed.fit(answer.word());
        CompoundTag bond = bond(player, npc, c);
        int day = (int) SeaTalkServer.day(player);
        int got = bond.m_128441_("TalkDay") && bond.m_128451_("TalkDay") == day ? bond.m_128451_("TalkGot") : 0;
        int trust = answer.trust(c.temper(), fit);
        if (trust > 0) {
            trust = Math.max(0, Math.min(trust, A_DAY - got));
            bond.m_128405_("TalkDay", day);
            bond.m_128405_("TalkGot", got + trust);
        }
        bond.m_128405_("Regard", SeaBonds.clamp(bond.m_128451_("Regard") + trust));
        if (fit == 2) {
            bond.m_128379_("Creed", true); // that is what they believe in themselves
        }
        if (answer.promise() != null) {
            bond.m_128405_("P_" + answer.promise(), day);
            bond.m_128405_("PAt_" + answer.promise(), deeds(player).m_128451_(counted(answer.promise())));
            bond.m_128473_("PK_" + answer.promise());
        }
        keep(player, npc, bond);
        going.answered = true;
        going.node = answer.said(fit);
        if (answer.wish() != 0) {
            going.mad = answer.wish() < 0 && (going.node.mood() == Dialogue.Mood.ANGRY || going.node.mood() == Dialogue.Mood.HURT);
            WishServer.answered(player, npc, answer.wish() > 0, going.mad);
            going.agreed = answer.wish() > 0;
        }
        if (c.family().partner()) {
            LongingServer.eases(player, npc, com.hexhaki.piece.family.Longing.TALKED);
        }
        show(player, npc, SeaTalkServer.context(player, npc), going);
    }

    /** What they say now, how, and what can be answered: at a talk's end, where to go from there. */
    private static void show(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, Going going) {
        Dialogue.Node node = going.node;
        List<Dialogue.Answer> answers = new ArrayList<>(node.answers());
        Collections.shuffle(answers, new Random(node.text().hashCode() * 31L + going.began));
        going.answers = answers.subList(0, Math.min(answers.size(), SeaTalk.Choice.ANSWERS));
        List<SeaTalk.Choice> choices = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int[] stands = new int[going.answers.size()];
        for (int i = 0; i < going.answers.size(); i++) {
            choices.add(SeaTalk.Choice.values()[SeaTalk.Choice.ANSWER_1.ordinal() + i]);
            labels.add(HeartTalk.fill(going.answers.get(i).text(), going.life.facts));
            stands[i] = going.answers.get(i).word().ordinal();
        }
        if (going.answers.isEmpty()) {
            if (going.agreed && npc instanceof Mob spouse && CosyServer.near(player, spouse)) {
                choices.add(SeaTalk.Choice.BED);
                labels.add("");
            }
            if (c.family().partner() && !Hearts.hurt(npc)) {
                choices.add(SeaTalk.Choice.HUG);
                labels.add("");
            }
            choices.add(SeaTalk.Choice.TALK);
            labels.add("There's something else.");
            choices.add(SeaTalk.Choice.BACK);
            labels.add("Never mind.");
        }
        choices.add(SeaTalk.Choice.LEAVE);
        labels.add("");
        moves(npc, node.mood());
        SeaTalkServer.send(player, npc, c, new SeaTalk.Page(HeartTalk.fill(node.text(), going.life.facts), choices, labels), SeaTalkServer.Mode.SCENE,
            new SeaTalkServer.Tone(going.scene.subject().isEmpty() ? "" : HeartTalk.fill(going.scene.subject(), going.life.facts), node.mood().ordinal(), stands));
        if (going.answers.isEmpty() && !going.mad) {
            GOING.remove(player.m_20148_()); // said and done
        }
    }

    /** Their body says it too. */
    private static void moves(LivingEntity npc, Dialogue.Mood mood) {
        Gesture gesture = switch (mood) {
            case GLAD, PROUD -> mood == Dialogue.Mood.PROUD ? Gesture.CHEER : Gesture.NONE;
            case TENDER, SHY -> Gesture.BLUSH;
            case AMUSED -> Gesture.LAUGH;
            case THINKING -> Gesture.CHIN;
            case WORRIED -> Gesture.FIDGET;
            case SAD -> Gesture.SCUFF;
            case HURT, ANGRY -> Gesture.CROSS;
            case AFRAID -> Gesture.GASP;
            default -> Gesture.NONE;
        };
        RomanceActs.gesture(npc, gesture, npc.m_9236_().m_46467_());
    }

    /** The player came to {@code npc} themselves: if there is something they have to say, they say it first. */
    static boolean answered(ServerPlayer player, LivingEntity npc, SeaTalk.Context c) {
        Coming coming = COMING.remove(npc.m_19879_());
        if (c.family().partner() && Hearts.hurt(npc)) {
            return false;
        }
        Dialogue.Life life = life(player, npc, c);
        Dialogue.Scene scene = coming != null && coming.player().equals(player.m_20148_()) ? coming.scene() : theirs(player, npc, c, life);
        if (scene == null || !Dialogue.fits(scene, c.temper(), life)) {
            return false;
        }
        begin(player, npc, c, scene, life);
        Quiet quiet = QUIET.get(player.m_20148_());
        if (quiet != null) {
            quiet.next = npc.m_9236_().m_46467_() + BETWEEN;
        }
        return true;
    }

    /** The player left the talk with {@code npc}: walking off from something they came to say, without a word, is noticed. */
    static void left(ServerPlayer player, LivingEntity npc) {
        Going going = GOING.remove(player.m_20148_());
        ASKS.remove(player.m_20148_());
        if (going == null || !going.npc.equals(npc.m_20148_())) {
            return;
        }
        RomanceActs.gesture(npc, Gesture.NONE, npc.m_9236_().m_46467_());
        if (going.mad) {
            if (npc instanceof Mob one && Hearts.free(one, npc.m_9236_().m_46467_())) {
                RomanceActs.sulks(player, npc); // arms folded, and not a word more
            }
            return;
        }
        unheard(player, npc, going);
        if (npc instanceof Child child && going.scene.theirs() && !going.answered) {
            Bubbles.say(child, "Okay... later, then?"); // (a child holds nothing against them)
        } else if (going.scene.theirs() && !going.answered && !going.node.answers().isEmpty() && npc.m_9236_().m_46467_() - going.began < READ) {
            Hearts.regard(player, npc, SNUB);
            Bubbles.say(npc, SNUBBED[Math.floorMod(going.scene.id().hashCode() + (int) SeaTalkServer.day(player), SNUBBED.length)]);
        }
    }

    static final String[] SNUBBED = {"...Right. Walk away, then.", "I wasn't finished.", "We'll talk about this. We will.", "Fine. Not now."};

    /** A wish for a child that was not answered at all is as it was before, and may be spoken of again another day. */
    private static void unheard(ServerPlayer player, LivingEntity npc, Going going) {
        if (going.wished == null || going.answered) {
            return;
        }
        WishServer.unheard(player, going.wished);
        if (npc != null) {
            SeaTalkServer.talks(npc).m_128469_(player.m_20148_().toString()).m_128469_("Scenes").m_128473_(going.scene.id());
        }
    }

    /** Something else has the player's attention (a blow, a death): no harm done. */
    static void dropped(ServerPlayer player) {
        Going going = GOING.remove(player.m_20148_());
        if (going != null) {
            unheard(player, player.m_284548_().m_8791_(going.npc) instanceof LivingEntity npc ? npc : null, going);
        }
        ASKS.remove(player.m_20148_());
        COMING.values().removeIf(one -> one.player().equals(player.m_20148_()));
    }

    // ------------------------------------------------------------------------------------------------------ coming over

    /** Whether {@code npc} is on the way over to a player to talk. */
    static boolean coming(LivingEntity npc) {
        return COMING.containsKey(npc.m_19879_());
    }

    /** Each tick of its brain: true while it is on the way over; there, it opens the talk itself. */
    public static boolean comes(LivingEntity npc, ServerLevel level, long now) {
        Coming coming = COMING.isEmpty() ? null : COMING.get(npc.m_19879_());
        if (coming == null) {
            return false;
        }
        ServerPlayer player = Hearts.find(level, coming.player());
        double off = player == null ? Double.MAX_VALUE : Math.sqrt(npc.m_20280_(player));
        if (player == null || !player.m_6084_() || off > GONE || now - coming.began() > WALK || player.f_20916_ > 0 || npc.f_20916_ > 0
            || npc instanceof SeaFighter fighter && fighter.fighting()) {
            COMING.remove(npc.m_19879_());
            return false;
        }
        Mob mob = (Mob) npc;
        mob.m_21563_().m_24960_(player, 30.0F, 30.0F);
        if (off > NEAR) {
            if (now % 5 == 0) {
                Vec3 to = player.m_20182_();
                mob.m_21573_().m_26519_(to.f_82479_, to.f_82480_, to.f_82481_, 1.0);
            }
            return true;
        }
        mob.m_21573_().m_26573_();
        if (occupied(player) || player.m_20142_()) {
            return true; // it waits until they have a moment
        }
        SeaTalk.Context c = SeaTalkServer.context(player, npc);
        if (c == null || !answered(player, npc, c)) {
            COMING.remove(npc.m_19879_());
        }
        return true;
    }

    /** Whether something else has the player now: a scene, a fall, another talk, a chest open, a seat, sleep. */
    private static boolean occupied(ServerPlayer player) {
        return SeaTalkServer.talking(player) || RomanceActs.busy(player) || RomanceActs.held(player) || player.m_20159_() || player.m_5803_()
            || player.f_36096_ != player.f_36095_ || CosyServer.abed(player) || CarryServer.taken(player) || CarryServer.carrying(player) || DanceServer.dancing(player) || StareServer.staring(player)
            || DuoServer.busy(player) || player.m_6117_();
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || (player.f_19797_ + player.m_19879_()) % EVERY != 0
            || !(player.m_9236_() instanceof ServerLevel level) || !player.m_6084_() || player.m_5833_()) {
            return;
        }
        try {
            look(player, level, level.m_46467_());
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: somebody's own word with a player failed", failure);
            QUIET.remove(player.m_20148_());
        }
    }

    /** One look round: who is near, since when it is quiet, and whether somebody has something to say. */
    private static void look(ServerPlayer player, ServerLevel level, long now) {
        Quiet quiet = QUIET.computeIfAbsent(player.m_20148_(), id -> {
            Quiet fresh = new Quiet();
            fresh.peaceFrom = now;
            fresh.stillFrom = now;
            fresh.next = now + FIRST;
            return fresh;
        });
        Mob partner = Hearts.partner(player, OWN);
        if (partner != null) {
            together(player, partner);
        }
        if (player.f_20916_ > 0 || Rage.grieving(player) || Hearts.hunted(player, level)) {
            quiet.peaceFrom = now;
        }
        Vec3 at = player.m_20182_();
        if (at.m_82557_(quiet.at) > 4.0 && !Decks.onShip(player)) {
            quiet.stillFrom = now;
        }
        quiet.at = at;
        if (now < quiet.next || now - quiet.peaceFrom < PEACE || now - quiet.stillFrom < STILL || occupied(player)) {
            return;
        }
        COMING.values().removeIf(one -> now - one.began() > WALK * 2L); // (gone from the world on the way)
        for (Mob npc : own(player, level, partner)) {
            CompoundTag talks = SeaTalkServer.talks(npc);
            if (!talks.m_128441_(player.m_20148_().toString()) || npc instanceof Civilian && npc != partner
                && talks.m_128469_(player.m_20148_().toString()).m_128451_("Regard") < SeaBonds.FRIEND) {
                continue; // they have never spoken, or are not close enough for it
            }
            SeaTalk.Context c = SeaTalkServer.context(player, npc);
            if (c == null || c.family().partner() && Hearts.hurt(npc)) {
                continue;
            }
            Dialogue.Scene scene = theirs(player, npc, c, life(player, npc, c));
            if (scene != null) {
                quiet.next = now + BETWEEN;
                COMING.put(npc.m_19879_(), new Coming(player.m_20148_(), scene, now));
                NpcBarks.quiet(npc);
                Bubbles.say(npc, calls(scene, c, player));
                return;
            }
        }
        quiet.next = now + EVERY * 5L; // nobody has anything to say: another look in ten seconds
    }

    /** Who might come over, the nearest to their heart first: the partner, their children, their crew, a friend about. */
    private static List<Mob> own(ServerPlayer player, ServerLevel level, Mob partner) {
        long now = level.m_46467_();
        List<Mob> out = new ArrayList<>();
        if (partner != null && Hearts.free(partner, now)) {
            out.add(partner);
        }
        String me = player.m_20148_().toString();
        for (Child child : level.m_6443_(Child.class, player.m_20191_().m_82400_(OWN), one -> one.m_6084_() && one.age().talks() && one.parent().equals(me))) {
            if (!child.m_5803_() && !child.m_20159_() && !child.running()) {
                out.add(child);
            }
        }
        for (SeaFighter mate : level.m_6443_(SeaFighter.class, player.m_20191_().m_82400_(OWN), one -> one.m_6084_() && me.equals(one.leader()))) {
            if (mate != partner && Hearts.free(mate, now)) {
                out.add(mate);
            }
        }
        for (Civilian friend : level.m_6443_(Civilian.class, player.m_20191_().m_82400_(FRIENDS), Civilian::m_6084_)) {
            if (friend != partner && Hearts.free(friend, now) && !WorldEvents.merchant(friend) && friend.m_142582_(player)) {
                out.add(friend);
            }
        }
        return out;
    }

    /** The player and their partner are together now: the days since they last were, kept until they are spoken of. */
    private static void together(ServerPlayer player, Mob partner) {
        int day = (int) SeaTalkServer.day(player);
        CompoundTag known = SeaTalkServer.talks(partner).m_128469_(player.m_20148_().toString());
        SeaTalk.Context c = known.m_128441_("Seen") && known.m_128451_("Seen") == day ? null : SeaTalkServer.context(player, partner);
        if (c == null) {
            return; // seen today already
        }
        CompoundTag bond = bond(player, partner, c);
        int seen = bond.m_128441_("Seen") ? bond.m_128451_("Seen") : day;
        if (day - seen >= 3) {
            bond.m_128405_("AwayWas", day - seen);
        }
        if (seen != day || !bond.m_128441_("Seen")) {
            bond.m_128405_("Seen", day);
            keep(player, partner, bond);
        }
    }

    /** What they call out as they set off. */
    static String calls(Dialogue.Scene scene, SeaTalk.Context c, ServerPlayer player) {
        boolean grave = false;
        boolean glad = false;
        boolean wish = false;
        for (String term : scene.when()) {
            grave |= term.startsWith("broke.") || term.startsWith("folk") || term.startsWith("blood") || term.startsWith("marines") || term.startsWith("pirates")
                || term.startsWith("robbed") || term.startsWith("sunk");
            grave |= term.equals("wish.late");
            wish |= term.equals("wish.first") || term.equals("wish.again");
            glad |= term.startsWith("ranks") || term.startsWith("isles") || term.startsWith("feats") || term.startsWith("treasure") || term.startsWith("gifts")
                || term.startsWith("kept.");
        }
        String name = player.m_36316_().getName();
        String[] words = c.speaker() == SeaTalk.Speaker.CHILD ? new String[] {"{Parent}! Wait!", "{Parent}? Can I ask you something?", "{Parent}! {Parent}!"}
            : grave ? new String[] {"{Player}. We need to talk.", "Can I have a word? Now?", "{Player}. Stop a moment.", "There you are. I've heard things."}
            : wish ? new String[] {"{Player}? Have you got a moment? Just us?", "Hey. Can I sit with you a second?", "{Player}... there's something I want to ask you."}
            : glad ? new String[] {"{Player}! There you are!", "Is it true?!", "{Player}! I just heard!"}
            : new String[] {"There you are!", "{Player}, wait.", "Hey. Come here a second."};
        HeartTalk.Facts facts = new HeartTalk.Facts().name("player", name).name("parent", c.family().kid() == null ? "" : c.family().kid().parentWord());
        return HeartTalk.fill(words[Math.floorMod(scene.id().hashCode() + c.seed(), words.length)], facts);
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            dropped(player);
            QUIET.remove(player.m_20148_());
        }
    }
}
