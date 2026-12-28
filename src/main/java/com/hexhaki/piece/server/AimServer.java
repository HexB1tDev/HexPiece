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

import com.hexhaki.piece.PieceItems;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.aim.AimLines;
import com.hexhaki.piece.aim.Butt;
import com.hexhaki.piece.aim.Holding;
import com.hexhaki.piece.aim.Lesson;
import com.hexhaki.piece.aim.Marksman;
import com.hexhaki.piece.aim.Persuasion;
import com.hexhaki.piece.family.Longing;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.gun.Gun;
import com.hexhaki.piece.gun.GunItem;
import com.hexhaki.piece.gun.GunSounds;
import com.hexhaki.piece.mind.Bond;
import com.hexhaki.piece.mind.MindBudget;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CAim;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Dialogue;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A gun for the one a player loves (the rules: aim/Persuasion, aim/Lesson, aim/Marksman; the words: aim/AimLines): talked into one, taught to
 * shoot it at straw, and what they do with it when something is after them.
 * <ul>
 *   <li>The talk goes over the conversation's own screen ({@link #asked}, {@link #heard}): once a day, three answers, and what a talk that
 *       came to nothing leaves with them counts the next time. The gun is one of the player's, and it goes back to them for the asking.</li>
 *   <li>A lesson ({@link Course}) is where they stand: a straw target some way off, which is only seen (no block, no entity); something about
 *       how they stand put right; five shots, led by the player's own look (client/gun/AimFx), told here. Nobody and nothing is hit by its
 *       balls (GunShots.practice). It ends as soon as something is after either of them, or the player walks off.</li>
 *   <li>With one lesson learned they use it: beside the player in danger (server/Bonds), and alone if they have the nerve ({@link #drives}).
 *       They never fire past the player nearer than they trust themselves to, nor with anybody else who means no harm in the way.</li>
 * </ul>
 * What they have and know is kept on them ({@link #SAVED}), and dropped where they fall. BossGuard.immovable has no say here: none of the
 * bosses is anybody's partner.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class AimServer {
    /** On whoever has one: the gun, how well they shoot, the lessons of a day, the talks about it, the last day of danger. */
    static final String SAVED = "HexPieceAim";
    /** On a player whose powers a lesson holds off. */
    private static final String HELD = "HexPieceAimHeld";
    /** What a lesson is worth to the two of them, once a day; how many of a day they are up to. */
    static final int REGARD = 4;
    static final int LESSONS = 3;
    /** The most guns to choose from in one talk. */
    static final int OFFERED = 6;
    /** Danger counts for so many days in a talk. */
    static final int LATELY = 3;
    /** The player stays within so many blocks, and is not waited for longer than this (ticks). */
    static final double WITH = 7.0;
    static final long WAITS = 1500;
    /** From the shot to the next one, and how long the end of it is shown (ticks). */
    static final int LOADS = 46;
    static final int SHOWN = 110;
    static final int SOON = 12;
    /** Where the straw stands: the nearest of these ways to the player's look (degrees), the furthest of these (blocks). */
    static final double[] FAR = {9.5, 8.0, 6.5};
    static final int TURN = 15;
    static final double UNEVEN = 1.3;
    /** Alone they stand up to what struck them so near and so lately, for as long as they have this much life. */
    static final double ALONE = 18.0;
    static final int STRUCK = 200;
    static final float NERVE = 0.35F;

    /** A talk about it under way. */
    private static final class Talk {
        final int npc;
        /** Null: it is about the gun they have, or the one they are to have. */
        final Persuasion persuasion;
        /** What each answer is now. */
        List<Object> answers = List.of();

        Talk(int npc, Persuasion persuasion) {
            this.npc = npc;
            this.persuasion = persuasion;
        }
    }

    /** What there is to do with a gun they have. */
    private enum Do {
        PRACTISE("Let's practise."), SWAP("Try this one instead."), BACK("Let me have it back.");

        final String text;

        Do(String text) {
            this.text = text;
        }
    }

    /** One lesson. */
    private static final class Course {
        final UUID player;
        final UUID body;
        final int npc;
        final int teacher;
        final Gun gun;
        final int skill;
        final long seed;
        /** The ground under the middle of the target's face, and the way to it (degrees). */
        final Vec3 target;
        final float yaw;
        Lesson.Phase phase = Lesson.Phase.STANCE;
        long since;
        long driven;
        int faults;
        int wrong;
        int points;
        int after;
        boolean spent;
        final List<float[]> marks = new ArrayList<>();

        Course(ServerPlayer player, Civilian npc, Gun gun, Vec3 target, float yaw, long now) {
            this.player = player.m_20148_();
            this.body = npc.m_20148_();
            this.npc = npc.m_19879_();
            this.teacher = player.m_19879_();
            this.gun = gun;
            this.skill = skill(npc);
            this.after = this.skill;
            this.seed = npc.m_217043_().m_188505_();
            this.target = target;
            this.yaw = yaw;
            this.since = now;
            this.driven = now;
            this.faults = Lesson.faults(this.seed, this.skill);
        }
    }

    /** One who shoots in earnest. */
    private static final class Gunner {
        long loaded;
        long raised = -1;
        long said;
    }

    private static final Map<UUID, Talk> TALKS = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Course> COURSES = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Course> TAUGHT = WorldMemory.of(new HashMap<>());
    private static final Map<Integer, Gunner> GUNNERS = WorldMemory.of(new HashMap<>());
    /** The players who teach, for any thread to ask. */
    private static final Set<UUID> TEACHING = WorldMemory.of(ConcurrentHashMap.newKeySet());

    private AimServer() {
    }

    /** Whether {@code player} is in the middle of a lesson: none of their powers' keys is heard (network/PieceNetwork.power). */
    public static boolean teaching(Player player) {
        return player != null && TEACHING.contains(player.m_20148_());
    }

    /** Whether {@code npc} is in the middle of one. */
    public static boolean taught(LivingEntity npc) {
        return !TAUGHT.isEmpty() && TAUGHT.containsKey(npc.m_20148_());
    }

    // --------------------------------------------------------------------------------------------------------------- what is kept on them

    private static CompoundTag saved(LivingEntity npc) {
        return npc.getPersistentData().m_128469_(SAVED);
    }

    private static void save(LivingEntity npc, CompoundTag saved) {
        npc.getPersistentData().m_128365_(SAVED, saved);
    }

    /** The gun {@code npc} was given, as it was; empty: none. */
    private static ItemStack kept(LivingEntity npc) {
        CompoundTag saved = saved(npc);
        return saved.m_128441_("Item") ? ItemStack.m_41712_(saved.m_128469_("Item")) : ItemStack.f_41583_;
    }

    static int skill(LivingEntity npc) {
        return Math.max(0, Math.min(Marksman.BEST, saved(npc).m_128451_("Skill")));
    }

    /** Whether {@code body} has a gun and has learned to use it. */
    static boolean armed(LivingEntity body) {
        return body instanceof Civilian civilian && civilian.gun() != null && civilian.swimwear() == 0 && skill(body) >= Marksman.FIRES;
    }

    /** What {@code body} was given shown on them again (npc/Civilian, as it comes into the world). */
    public static void restored(Civilian body) {
        body.gun(GunItem.of(kept(body)));
    }

    /** Something was after {@code body} and its player (server/Bonds): it remembers. */
    static void danger(LivingEntity body, ServerPlayer player) {
        if (body instanceof Civilian) {
            CompoundTag saved = saved(body);
            int day = (int) SeaTalkServer.day(player);
            if (!saved.m_128441_("Danger") || saved.m_128451_("Danger") != day) {
                saved.m_128405_("Danger", day);
                save(body, saved);
            }
        }
    }

    /** Whoever has one drops it where they fall. */
    @SubscribeEvent
    public static void aimFallen(LivingDeathEvent event) {
        if (event.getEntity() instanceof Civilian body && body.m_9236_() instanceof ServerLevel) {
            ItemStack gun = kept(body);
            if (!gun.m_41619_()) {
                CompoundTag saved = saved(body);
                saved.m_128473_("Item");
                save(body, saved);
                body.gun(null);
                body.m_19983_(gun);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------------- the talk

    /** What the player's answer about it is called. */
    static String label(LivingEntity npc) {
        return npc instanceof Civilian civilian && civilian.gun() != null ? "About that gun of yours." : "I want you to learn to shoot.";
    }

    static String line(LivingEntity npc, ServerPlayer player, String word) {
        return AimLines.pick(word, HakiAwe.temper(npc).name(), npc.m_217043_().m_188503_(1 << 20),
            player == null ? FamilyServer.couple(npc).m_128461_("PartnerName") : player.m_36316_().getName());
    }

    /** {@code player} null: they are not there, and spoken of all the same. */
    private static void says(LivingEntity npc, ServerPlayer player, String word) {
        String line = line(npc, player, word);
        if (!line.isEmpty()) {
            NpcBarks.quiet(npc);
            Bubbles.say(npc, line);
        }
    }

    /** The player brings it up. */
    static void asked(ServerPlayer player, LivingEntity npc, SeaTalk.Context c) {
        if (!(npc instanceof Civilian civilian) || !c.family().partner()) {
            SeaTalkServer.close(player, npc);
            return;
        }
        CompoundTag saved = saved(npc);
        int day = (int) SeaTalkServer.day(player);
        if (civilian.gun() != null) {
            about(player, civilian, c, line(npc, player, "asks"));
        } else if (saved.m_128471_("Agreed")) {
            hands(player, civilian, c, "");
        } else if (saved.m_128441_("Asked") && saved.m_128451_("Asked") == day) {
            SeaTalk.Page page = SeaTalk.open(c);
            SeaTalkServer.send(player, npc, c, new SeaTalk.Page(line(npc, player, "tomorrow"), page.choices(), page.labels()), SeaTalkServer.Mode.MAIN);
        } else {
            boolean danger = saved.m_128441_("Danger") && day - saved.m_128451_("Danger") <= LATELY;
            boolean kids = !player.m_9236_().m_6443_(Child.class, player.m_20191_().m_82400_(48.0), one -> one.m_6084_() && one.parent().equals(player.m_20148_().toString())).isEmpty();
            Persuasion talk = new Persuasion(HakiAwe.temper(npc), npc.m_20148_().hashCode() + day,
                new Persuasion.Known(kids, danger, c.regard(), saved.m_128451_("Tries")));
            Talk going = new Talk(npc.m_19879_(), talk);
            TALKS.put(player.m_20148_(), going);
            words(player, civilian, c, going, line(npc, player, talk.worry().word()), Dialogue.Mood.WORRIED);
        }
    }

    /** Whether an answer of {@code player}'s to {@code npc} is to this (server/SeaTalkServer). */
    static boolean talks(ServerPlayer player, LivingEntity npc) {
        Talk going = TALKS.get(player.m_20148_());
        return going != null && going.npc == npc.m_19879_();
    }

    /** The talk is over, or about something else. */
    static void silent(ServerPlayer player) {
        TALKS.remove(player.m_20148_());
    }

    /** What the player can say to their worry. */
    private static void words(ServerPlayer player, Civilian npc, SeaTalk.Context c, Talk going, String line, Dialogue.Mood mood) {
        List<Object> says = new ArrayList<>(going.persuasion.says(SeaTalk.Choice.ANSWERS));
        Collections.shuffle(says, new Random(going.npc * 31L + going.persuasion.round()));
        going.answers = says;
        List<String> labels = new ArrayList<>();
        int[] stands = new int[says.size()];
        for (int i = 0; i < stands.length; i++) {
            Persuasion.Say say = (Persuasion.Say) says.get(i);
            labels.add(AimLines.pick("say_" + say.word(), "", 0, npc.m_7755_().getString()));
            stands[i] = (switch (say) {
                case LOVE, SLOW -> Dialogue.Word.SWEET;
                case KIDS, PROOF -> Dialogue.Word.HONEST;
                case GAME -> Dialogue.Word.PLAIN;
                case DARE -> Dialogue.Word.TEASE;
                case PUSH -> Dialogue.Word.COLD;
            }).ordinal();
        }
        page(player, npc, c, line, mood, labels, stands);
    }

    private static void page(ServerPlayer player, Civilian npc, SeaTalk.Context c, String line, Dialogue.Mood mood, List<String> labels, int[] stands) {
        List<SeaTalk.Choice> choices = new ArrayList<>();
        List<String> all = new ArrayList<>(labels);
        for (int i = 0; i < labels.size(); i++) {
            choices.add(SeaTalk.Choice.values()[SeaTalk.Choice.ANSWER_1.ordinal() + i]);
        }
        choices.add(SeaTalk.Choice.LEAVE);
        all.add("");
        SeaTalkServer.send(player, npc, c, new SeaTalk.Page(line, choices, all), SeaTalkServer.Mode.SCENE,
            new SeaTalkServer.Tone(npc.gun() == null ? "A gun of their own" : Marksman.name(skill(npc)), mood.ordinal(), stands));
    }

    /** The player's {@code at}-th answer. */
    static void heard(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, int at) {
        Talk going = TALKS.get(player.m_20148_());
        if (!(npc instanceof Civilian civilian) || going == null || at >= going.answers.size() || !c.family().partner()) {
            silent(player);
            SeaTalkServer.close(player, npc);
            return;
        }
        Object answer = going.answers.get(at);
        if (answer instanceof Persuasion.Say say) {
            persuades(player, civilian, c, going, say);
        } else if (answer instanceof Gun gun) {
            takes(player, civilian, c, gun);
        } else if (answer instanceof Do what) {
            does(player, civilian, c, what);
        }
    }

    private static void persuades(ServerPlayer player, Civilian npc, SeaTalk.Context c, Talk going, Persuasion.Say say) {
        Persuasion talk = going.persuasion;
        Persuasion.Answer answer = talk.say(say);
        String said = line(npc, player, answer == Persuasion.Answer.GLAD ? "glad_" + say.word() : answer.name().toLowerCase(java.util.Locale.ROOT));
        if (answer == Persuasion.Answer.HURT) {
            Hearts.regard(player, npc, -1);
        }
        // the day's talk is had with the first answer, however it ends
        CompoundTag saved = saved(npc);
        saved.m_128405_("Asked", (int) SeaTalkServer.day(player));
        save(npc, saved);
        if (!talk.over()) {
            // the first worry comes round again at the end, in fewer words
            String next = (talk.round() == 2 ? "still_" : "worry_") + talk.worry().name().toLowerCase(java.util.Locale.ROOT);
            words(player, npc, c, going, said + " " + line(npc, player, next), switch (answer) {
                case GLAD -> Dialogue.Mood.TENDER;
                case HEARD -> Dialogue.Mood.THINKING;
                case HURT -> Dialogue.Mood.HURT;
                default -> Dialogue.Mood.WORRIED;
            });
            return;
        }
        if (talk.yes()) {
            saved.m_128379_("Agreed", true);
            saved.m_128473_("Tries");
            save(npc, saved);
            hands(player, npc, c, line(npc, player, "yes"));
            return;
        }
        saved.m_128405_("Tries", saved.m_128451_("Tries") + 1);
        save(npc, saved);
        silent(player);
        ends(player, npc, c, said + " " + line(npc, player, "no"), Dialogue.Mood.SAD);
    }

    /** Their last word, and only the way out. */
    private static void ends(ServerPlayer player, Civilian npc, SeaTalk.Context c, String line, Dialogue.Mood mood) {
        page(player, npc, c, line, mood, List.of(), new int[0]);
    }

    /** They would take one: which of the player's? {@code said}: what they have just said ("" none). */
    private static void hands(ServerPlayer player, Civilian npc, SeaTalk.Context c, String said) {
        List<Object> guns = guns(player, npc.gun());
        if (guns.size() > OFFERED) {
            guns = new ArrayList<>(guns.subList(0, OFFERED));
        }
        if (guns.isEmpty()) {
            silent(player);
            ends(player, npc, c, (said + " " + line(npc, player, "nogun")).strip(), Dialogue.Mood.AMUSED);
            return;
        }
        Talk going = new Talk(npc.m_19879_(), null);
        going.answers = guns;
        TALKS.put(player.m_20148_(), going);
        List<String> labels = new ArrayList<>();
        for (Object gun : guns) {
            labels.add("Here. The " + ((Gun) gun).title() + ".");
        }
        page(player, npc, c, said.isEmpty() ? line(npc, player, "yes") : said, Dialogue.Mood.GLAD, labels, new int[0]);
    }

    /** The kinds of gun {@code player} has with them, but for {@code but}. */
    private static List<Object> guns(ServerPlayer player, Gun but) {
        List<Object> out = new ArrayList<>();
        for (int i = 0; i < player.m_150109_().m_6643_(); i++) {
            Gun gun = GunItem.of(player.m_150109_().m_8020_(i));
            if (gun != null && gun != but && !out.contains(gun)) {
                out.add(gun);
            }
        }
        return out;
    }

    /** One of the player's guns of {@code kind} handed over; empty if they have none any more. */
    private static ItemStack handed(ServerPlayer player, Gun kind) {
        for (int i = 0; i < player.m_150109_().m_6643_(); i++) {
            ItemStack stack = player.m_150109_().m_8020_(i);
            if (GunItem.of(stack) == kind) {
                ItemStack one = stack.m_41777_();
                one.m_41764_(1);
                stack.m_41774_(1);
                return one;
            }
        }
        return ItemStack.f_41583_;
    }

    private static void takes(ServerPlayer player, Civilian npc, SeaTalk.Context c, Gun kind) {
        ItemStack gun = npc.gun() == kind ? ItemStack.f_41583_ : handed(player, kind);
        if (gun.m_41619_()) {
            silent(player);
            ends(player, npc, c, line(npc, player, "nogun"), Dialogue.Mood.AMUSED);
            return;
        }
        ItemStack old = kept(npc);
        CompoundTag saved = saved(npc);
        saved.m_128365_("Item", gun.m_41739_(new CompoundTag()));
        saved.m_128379_("Agreed", true);
        save(npc, saved);
        npc.gun(kind);
        WorkshopServer.give(player, old);
        PieceSounds.play(npc, GunSounds.COCK, 0.6F, 1.0F);
        int seen = saved.m_128451_("Seen");
        if ((seen >> kind.ordinal() & 1) == 0) {
            saved.m_128405_("Seen", seen | 1 << kind.ordinal());
            save(npc, saved);
            marvels(player, npc, kind);
            return;
        }
        about(player, npc, c, line(npc, player, old.m_41619_() ? "takes" : "swaps"));
    }

    /** The first time they are given a gun like {@code kind}: they gasp, cannot believe it, and come for a hug or, for a rare one, a kiss. */
    private static void marvels(ServerPlayer player, Civilian npc, Gun kind) {
        boolean rare = kind.rank() >= 0;
        SeaTalkServer.close(player, npc);
        says(npc, player, "gasp");
        RomanceActs.plays(player, npc, List.of(
            new RomanceActs.Step(Gesture.GASP, () -> { }),
            new RomanceActs.Step(rare ? Gesture.SWOON : Gesture.CHEER, () -> {
                says(npc, player, rare ? "wonder" : "takes");
                JewelGifts.hearts(npc, rare ? 14 : 7);
            }),
            new RomanceActs.Step(null, () -> RomanceActs.thanks(player, npc, rare ? Longing.Ask.KISS : Longing.Ask.HUG, () -> says(npc, player, "thanks")))));
    }

    /** About the gun they have. */
    private static void about(ServerPlayer player, Civilian npc, SeaTalk.Context c, String line) {
        Talk going = new Talk(npc.m_19879_(), null);
        List<Object> what = new ArrayList<>(List.of(Do.PRACTISE));
        if (!guns(player, npc.gun()).isEmpty()) {
            what.add(Do.SWAP);
        }
        what.add(Do.BACK);
        going.answers = what;
        TALKS.put(player.m_20148_(), going);
        List<String> labels = new ArrayList<>();
        for (Object one : what) {
            labels.add(((Do) one).text);
        }
        page(player, npc, c, line, Dialogue.Mood.GLAD, labels, new int[0]);
    }

    private static void does(ServerPlayer player, Civilian npc, SeaTalk.Context c, Do what) {
        switch (what) {
            case PRACTISE -> {
                silent(player);
                String word = start(player, npc);
                if (word == null) {
                    SeaTalkServer.close(player, npc);
                } else {
                    ends(player, npc, c, line(npc, player, word), Dialogue.Mood.THINKING);
                }
            }
            case SWAP -> {
                List<Object> others = guns(player, npc.gun());
                if (others.isEmpty()) {
                    silent(player);
                    ends(player, npc, c, line(npc, player, "nogun"), Dialogue.Mood.AMUSED);
                } else {
                    if (others.size() == 1) {
                        takes(player, npc, c, (Gun) others.get(0));
                    } else {
                        hands(player, npc, c, "");
                    }
                }
            }
            default -> {
                ItemStack old = kept(npc);
                CompoundTag saved = saved(npc);
                saved.m_128473_("Item");
                save(npc, saved);
                npc.gun(null);
                WorkshopServer.give(player, old);
                silent(player);
                ends(player, npc, c, line(npc, player, "gives"), Dialogue.Mood.CALM);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------------- a lesson

    /** A lesson begins; null once it does, else what they have to say about it. */
    static String start(ServerPlayer player, Civilian npc) {
        if (!(player.m_9236_() instanceof ServerLevel level) || npc.gun() == null || teaching(player) || taught(npc) || !npc.m_6084_() || RomanceActs.held(player)
            || RomanceActs.holds(npc) || CarryServer.carrying(player) || CarryServer.taken(player) || CosyServer.abed(player) || npc.f_20916_ > 0 || player.f_20916_ > 0
            || Bonds.troubled(player) || npc.fear().on() || Transformed.zoan(player) || npc.m_5803_() || npc.m_20159_()) {
            return "notnow";
        }
        CompoundTag saved = saved(npc);
        int day = (int) SeaTalkServer.day(player);
        if (saved.m_128441_("Day") && saved.m_128451_("Day") == day && saved.m_128451_("Today") >= LESSONS) {
            return "enough";
        }
        double[] place = Decks.aboard(player) != null || Decks.aboard(npc) != null || npc.swimwear() != 0 || !npc.m_20096_() ? null : place(player, npc, level);
        if (place == null) {
            return "noroom";
        }
        long now = level.m_46467_();
        Bedtime.ends(npc);
        RomanceActs.end(npc, player, now);
        npc.act(Gesture.NONE, now);
        npc.m_21573_().m_26573_();
        Course d = new Course(player, npc, npc.gun(), new Vec3(place[0], place[1], place[2]), (float) place[3], now);
        COURSES.put(d.player, d);
        TAUGHT.put(d.body, d);
        TEACHING.add(d.player);
        if (!Powers.off(player)) {
            player.getPersistentData().m_128379_(HELD, true);
            Powers.set(player, true);
        }
        npc.holding(Holding.up(now));
        npc.stance(d.faults);
        PieceSounds.play(npc, GunSounds.COCK, 0.7F, 1.0F);
        tell(d, npc);
        says(npc, player, d.faults == 0 ? "stands" : "ready");
        if (d.faults == 0) {
            next(d, npc, Lesson.Phase.AIM, now);
        }
        LongingServer.teach(player, "aim", "Click what is wrong with how they stand. Then look at the straw to lead their sight, sneak to have them hold their breath, and click to fire.");
        return null;
    }

    /** Where the straw can stand for one at {@code npc}'s place, nearest to where the player looks: {x, y, z, yaw}; null: nowhere here. */
    private static double[] place(ServerPlayer player, Civilian npc, ServerLevel level) {
        Vec3 from = npc.m_20182_();
        Vec3 eye = npc.m_146892_();
        for (double far : FAR) {
            for (int i = 0; i < 360 / TURN; i++) {
                float yaw = player.m_146908_() + (i % 2 == 0 ? -1 : 1) * ((i + 1) / 2) * TURN;
                double a = Math.toRadians(yaw);
                double dx = -Math.sin(a);
                double dz = Math.cos(a);
                double x = from.f_82479_ + dx * far;
                double z = from.f_82481_ + dz * far;
                BlockHitResult ground = level.m_45547_(new ClipContext(new Vec3(x, from.f_82480_ + UNEVEN + 0.2, z), new Vec3(x, from.f_82480_ - UNEVEN, z),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, npc));
                if (ground.m_6662_() == HitResult.Type.MISS || !level.m_6425_(ground.m_82425_()).m_76178_()) {
                    continue;
                }
                double y = ground.m_82450_().f_82480_;
                Vec3 face = new Vec3(x, y + Butt.HIGH, z);
                if (y > from.f_82480_ + UNEVEN || !level.m_45756_(npc, new AABB(x - 0.7, y + 0.1, z - 0.7, x + 0.7, y + 2.1, z + 0.7)) || !open(level, npc, eye, face, dx, dz)) {
                    continue;
                }
                return new double[] {x, y, z, yaw};
            }
        }
        return null;
    }

    /** Nothing between them and the straw to a hand's breadth on either side, and nobody. */
    private static boolean open(ServerLevel level, Civilian npc, Vec3 eye, Vec3 face, double dx, double dz) {
        for (int side = -1; side <= 1; side++) {
            Vec3 off = new Vec3(-dz * side * 0.55, 0.0, dx * side * 0.55);
            Vec3 to = face.m_82549_(off);
            if (level.m_45547_(new ClipContext(eye.m_82549_(off.m_82490_(0.4)), to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, npc)).m_6662_() != HitResult.Type.MISS) {
                return false;
            }
        }
        return nobody(level, npc, eye, face, 1.1, null);
    }

    /** Whether nobody but {@code npc}, a player who can step aside, and {@code but} is within {@code wide} of the line. */
    private static boolean nobody(ServerLevel level, LivingEntity npc, Vec3 from, Vec3 to, double wide, LivingEntity but) {
        AABB box = new AABB(Math.min(from.f_82479_, to.f_82479_), Math.min(from.f_82480_, to.f_82480_) - 1.4, Math.min(from.f_82481_, to.f_82481_), Math.max(from.f_82479_, to.f_82479_),
            Math.max(from.f_82480_, to.f_82480_) + 0.4, Math.max(from.f_82481_, to.f_82481_)).m_82400_(wide);
        return level.m_6443_(LivingEntity.class, box, one -> one != npc && one != but && !(one instanceof Player) && one.m_6084_()
            && !Bond.clear(from.f_82479_, from.f_82481_, to.f_82479_, to.f_82481_, one.m_20185_(), one.m_20189_(), wide)).isEmpty();
    }

    private static void next(Course d, Civilian npc, Lesson.Phase phase, long now) {
        d.phase = phase;
        d.since = now;
        d.spent = false;
        tell(d, npc);
    }

    private static void tell(Course d, Civilian npc) {
        PieceNetwork.around(npc, message(d, true));
    }

    private static S2CAim message(Course d, boolean on) {
        float[] marks = new float[d.marks.size() * 2];
        for (int i = 0; i < d.marks.size(); i++) {
            marks[i * 2] = d.marks.get(i)[0];
            marks[i * 2 + 1] = d.marks.get(i)[1];
        }
        return new S2CAim(d.npc, d.teacher, on, d.phase.ordinal(), d.gun.ordinal(), d.faults, d.wrong, d.skill, d.after, d.points, d.seed, d.target.f_82479_, d.target.f_82480_, d.target.f_82481_, d.yaw,
            marks);
    }

    /** The player has touched {@code fault}, right or wrong. */
    public static void touched(ServerPlayer player, int fault) {
        Course d = COURSES.get(player.m_20148_());
        Lesson.Fault what = Lesson.Fault.byOrdinal(fault);
        Civilian npc = d == null ? null : body(d, player);
        long now = player.m_9236_().m_46467_();
        if (what == null || npc == null || d.phase != Lesson.Phase.STANCE || now - d.since < SOON) {
            return;
        }
        d.since = now;
        if ((d.faults & what.bit()) == 0) {
            d.wrong++;
            tell(d, npc);
            says(npc, player, "wrong");
            return;
        }
        d.faults &= ~what.bit();
        npc.stance(d.faults);
        if (d.faults == 0) {
            says(npc, player, "stands");
            next(d, npc, Lesson.Phase.AIM, now);
        } else {
            tell(d, npc);
            says(npc, player, "fix_" + what.word());
        }
    }

    /** They were told to hold their breath for longer than they can. */
    public static void spent(ServerPlayer player) {
        Course d = COURSES.get(player.m_20148_());
        Civilian npc = d == null ? null : body(d, player);
        if (npc != null && d.phase == Lesson.Phase.AIM && !d.spent) {
            d.spent = true;
            says(npc, player, "spent");
        }
    }

    /** "Now": the sight at ({@code x}, {@code y}) of the face. */
    public static void fires(ServerPlayer player, float x, float y) {
        Course d = COURSES.get(player.m_20148_());
        Civilian npc = d == null ? null : body(d, player);
        long now = player.m_9236_().m_46467_();
        if (npc == null || d.phase != Lesson.Phase.AIM || now - d.since < SOON || !Float.isFinite(x) || !Float.isFinite(y)) {
            return;
        }
        double[] jerk = Lesson.flinch(d.seed, d.marks.size(), d.skill);
        double hx = Math.max(-Lesson.FARTHEST, Math.min(Lesson.FARTHEST, x)) + jerk[0];
        double hy = Math.max(-Lesson.FARTHEST, Math.min(Lesson.FARTHEST, y)) + jerk[1];
        int score = Lesson.score(hx, hy);
        d.marks.add(new float[] {(float) hx, (float) hy});
        d.points += score;
        double a = Math.toRadians(d.yaw);
        Vec3 at = d.target.m_82520_(-Math.cos(a) * hx, Butt.HIGH + hy, -Math.sin(a) * hx);
        shot(npc, d.gun, at, now);
        GunShots.practice(npc, d.gun, muzzle(npc, at), at, score > 0);
        CompoundTag saved = saved(npc);
        boolean first = score > 0 && !saved.m_128471_("First");
        if (first) {
            saved.m_128379_("First", true);
            save(npc, saved);
        }
        next(d, npc, Lesson.Phase.LOADS, now);
        if (first || score == Lesson.RINGS || score == 0 || npc.m_217043_().m_188503_(2) == 0) {
            says(npc, player, first ? "first" : score == Lesson.RINGS ? "ten" : score == 0 ? "miss" : "hit");
        }
    }

    /** Where a ball of {@code npc}'s leaves the gun on its way to {@code at}. */
    private static Vec3 muzzle(Civilian npc, Vec3 at) {
        Vec3 eye = npc.m_146892_();
        return eye.m_82549_(at.m_82546_(eye).m_82541_().m_82490_(0.8)).m_82520_(0.0, -0.2, 0.0);
    }

    private static void shot(Civilian npc, Gun gun, Vec3 at, long now) {
        npc.shot(now);
        PieceSounds.play(npc, GunSounds.SHOT, gun.twoHanded() ? 1.9F : 1.5F, gun.twoHanded() ? 0.75F : 1.0F);
    }

    private static Civilian body(Course d, ServerPlayer player) {
        return player.m_9236_().m_6815_(d.npc) instanceof Civilian body && body.m_20148_().equals(d.body) ? body : null;
    }

    @SubscribeEvent
    public static void aimLesson(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || COURSES.isEmpty() || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        Course d = COURSES.get(player.m_20148_());
        if (d == null) {
            return;
        }
        long now = player.m_9236_().m_46467_();
        Civilian npc = body(d, player);
        // (whatever else has hold of them, a fright, a power, a stranger's gun, comes before straw)
        if (npc == null || !npc.m_6084_() || !player.m_6084_() || player.m_5833_() || npc.f_20916_ > 0 || player.f_20916_ > 0 || now - d.driven > 5 || npc.gun() != d.gun
            || Bonds.troubled(player)) {
            over(d, player, npc, null);
            return;
        }
        if (npc.m_20280_(player) > WITH * WITH || now - d.since > WAITS) {
            over(d, player, npc, d.phase == Lesson.Phase.DONE ? null : "left");
            return;
        }
        long t = now - d.since;
        switch (d.phase) {
            case AIM -> {
                if (t == 6 && d.marks.isEmpty()) {
                    says(npc, player, "aims");
                }
            }
            case LOADS -> {
                if (t == LOADS / 2) {
                    PieceSounds.play(npc, GunSounds.LOAD, 0.7F, 1.0F);
                }
                if (t >= LOADS) {
                    if (d.marks.size() < Lesson.SHOTS) {
                        PieceSounds.play(npc, GunSounds.COCK, 0.7F, 1.0F);
                        npc.holding(Holding.up(now));
                        next(d, npc, Lesson.Phase.AIM, now);
                    } else {
                        done(d, player, npc, now);
                    }
                } else if (t == 14) {
                    npc.holding(Holding.low(now));
                }
            }
            case DONE -> {
                if (t == 30) {
                    npc.holding(Holding.AWAY);
                }
                if (t >= SHOWN) {
                    over(d, player, npc, null);
                }
            }
            default -> {
            }
        }
        if ((now + d.npc) % 100 == 0) {
            tell(d, npc); // (for whoever has come near since)
        }
    }

    /** All five shots: what they have learned by it. */
    private static void done(Course d, ServerPlayer player, Civilian npc, long now) {
        CompoundTag saved = saved(npc);
        int day = (int) SeaTalkServer.day(player);
        int today = saved.m_128441_("Day") && saved.m_128451_("Day") == day ? saved.m_128451_("Today") : 0;
        double well = Lesson.well(d.points, d.wrong);
        d.after = Marksman.taught(d.skill, well, today);
        saved.m_128405_("Skill", d.after);
        saved.m_128405_("Day", day);
        saved.m_128405_("Today", today + 1);
        save(npc, saved);
        if (today == 0) {
            Hearts.regard(player, npc, REGARD);
        }
        LongingServer.eases(player, npc, (int) (com.hexhaki.piece.family.Longing.EVENING * 0.3));
        next(d, npc, Lesson.Phase.DONE, now);
        says(npc, player, well >= 0.62 ? "well" : well >= 0.34 ? "fair" : "badly");
    }

    private static void over(Course d, ServerPlayer player, Civilian npc, String word) {
        COURSES.remove(d.player, d);
        TAUGHT.remove(d.body, d);
        TEACHING.remove(d.player);
        if (npc != null) {
            npc.stance(0);
            npc.holding(Holding.AWAY);
            PieceNetwork.around(npc, message(d, false));
        }
        PieceNetwork.sendTo(player, message(d, false));
        free(player);
        if (word != null && npc != null && npc.m_6084_()) {
            says(npc, player, word);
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

    private static void stops(ServerPlayer player) {
        silent(player);
        Course d = COURSES.get(player.m_20148_());
        if (d != null) {
            over(d, player, body(d, player), null);
        }
    }

    @SubscribeEvent
    public static void aimLeft(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            stops(player);
        }
    }

    @SubscribeEvent
    public static void aimCame(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            free(player);
        }
    }

    @SubscribeEvent
    public static void aimStops(ServerStoppingEvent event) {
        for (Course d : new ArrayList<>(COURSES.values())) {
            ServerPlayer player = event.getServer().m_6846_().m_11259_(d.player);
            if (player != null) {
                stops(player);
            }
        }
    }

    // --------------------------------------------------------------------------------------------------------------------- when it counts

    /** Its tick: at a lesson, or alone with whatever struck it and a gun in its hand; true while that moves it. */
    public static boolean drives(Civilian body, ServerLevel level, long now) {
        if (body.gun() == null) {
            return false;
        }
        Course d = TAUGHT.isEmpty() ? null : TAUGHT.get(body.m_20148_());
        if (d != null) {
            d.driven = now;
            body.m_21573_().m_26573_();
            double y = d.target.f_82480_ + Butt.HIGH;
            Bonds.turn(body, d.target.f_82479_, d.target.f_82481_, 14.0F);
            body.m_21563_().m_24946_(d.target.f_82479_, y, d.target.f_82481_);
            return true;
        }
        LivingEntity foe = body.m_21188_();
        if (foe == null) {
            if (GUNNERS.containsKey(body.m_19879_())) {
                lowers(body); // (whatever it was is dead or long gone)
            }
            return false;
        }
        boolean stands = foe.m_6084_() && !foe.m_5833_() && body.f_19797_ - body.m_21213_() < STRUCK && foe.m_20280_(body) < ALONE * ALONE && armed(body)
            && body.m_21223_() > body.m_21233_() * NERVE && !theirs(body, foe) && (HakiAwe.temper(body) != SeaTalk.Temper.TIMID || skill(body) >= 30);
        Gunner g = GUNNERS.get(body.m_19879_());
        if (!stands) {
            if (g != null) {
                lowers(body);
            }
            return false;
        }
        if (g == null) {
            GUNNERS.put(body.m_19879_(), new Gunner());
            says(body, null, "alone");
        }
        body.fear().calm(now);
        body.m_21573_().m_26573_();
        body.m_21566_().m_24988_(foe.m_20280_(body) < 16.0 ? -0.6F : 0.0F, 0.0F);
        Bonds.turn(body, foe.m_20185_(), foe.m_20189_(), 24.0F);
        body.m_21563_().m_24960_(foe, 30.0F, 30.0F);
        shoots(body, foe, null, body.m_142582_(foe), now);
        return true;
    }

    /** Whether {@code foe} is the player {@code body} loves, or another of theirs: whatever happened, not with a gun. */
    private static boolean theirs(Civilian body, LivingEntity foe) {
        return Kin.ours(body, foe);
    }

    /**
     * {@code body} shoots at {@code at}, one ball after another: up it comes, a while to aim, and it is loaded again. Never past {@code player}
     * (null: there is none) nearer than it trusts itself to, nor with anybody who means no harm in the way.
     */
    static void shoots(Civilian body, LivingEntity at, ServerPlayer player, boolean sees, long now) {
        Gun gun = body.gun();
        Gunner g = GUNNERS.computeIfAbsent(body.m_19879_(), k -> new Gunner());
        int skill = skill(body);
        double far = Math.sqrt(at.m_20280_(body));
        if (now < g.loaded || !sees || far > Marksman.range(gun, skill)) {
            if (g.raised >= 0 && now >= g.loaded - Marksman.reload(gun, skill) + 14) {
                g.raised = -1;
                body.holding(Holding.low(now));
            } else if (body.held() == Holding.AWAY) {
                body.holding(Holding.low(now));
            }
            if (now == g.loaded - Marksman.reload(gun, skill) / 2) {
                PieceSounds.play(body, GunSounds.LOAD, 0.7F, 1.0F);
            }
            return;
        }
        if (g.raised < 0) {
            g.raised = now;
            body.holding(Holding.up(now));
            PieceSounds.play(body, GunSounds.COCK, 0.7F, 1.0F);
            return;
        }
        if (now - g.raised < Marksman.aim(skill)) {
            return;
        }
        Vec3 to = at.m_20182_().m_82520_(0.0, at.m_20206_() * 0.55, 0.0); // its body, never its head
        Vec3 eye = body.m_146892_();
        if (player != null && !Bond.clear(eye.f_82479_, eye.f_82481_, to.f_82479_, to.f_82481_, player.m_20185_(), player.m_20189_(), Marksman.berth(skill))) {
            if (now - g.said > 160) {
                g.said = now;
                says(body, player, "line");
            }
            return;
        }
        if (now % 4 != 0 || !(body.m_9236_() instanceof ServerLevel level) || !Minds.take(MindBudget.Cost.LOOK, now) || !harmless(level, body, eye, to, at)) {
            return;
        }
        Vec3 way = to.m_82546_(eye).m_82541_();
        double off = Math.toRadians(Marksman.spread(skill, far));
        double yaw = Math.atan2(way.f_82481_, way.f_82479_) + (body.m_217043_().m_188500_() - body.m_217043_().m_188500_()) * off;
        double pitch = Math.asin(Math.max(-1.0, Math.min(1.0, way.f_82480_))) + (body.m_217043_().m_188500_() - body.m_217043_().m_188500_()) * off * 0.7;
        Vec3 dir = new Vec3(Math.cos(yaw) * Math.cos(pitch), Math.sin(pitch), Math.sin(yaw) * Math.cos(pitch));
        GunShots.fire(body, gun, muzzle(body, to), dir, false);
        shot(body, gun, to, now);
        g.loaded = now + Marksman.reload(gun, skill);
        if (player != null && now - g.said > 160 && body.m_217043_().m_188503_(3) == 0) {
            g.said = now;
            says(body, player, body.m_217043_().m_188503_(3) == 0 ? "loads" : "shot");
        }
    }

    /** Nobody who means no harm is on the way to {@code at}. */
    private static boolean harmless(ServerLevel level, Civilian body, Vec3 from, Vec3 to, LivingEntity at) {
        return level.m_6443_(LivingEntity.class, new AABB(Math.min(from.f_82479_, to.f_82479_), Math.min(from.f_82480_, to.f_82480_), Math.min(from.f_82481_, to.f_82481_),
            Math.max(from.f_82479_, to.f_82479_), Math.max(from.f_82480_, to.f_82480_), Math.max(from.f_82481_, to.f_82481_)).m_82400_(1.2), one -> one != body && one != at && one.m_6084_()
            && (one instanceof Civilian || one instanceof Child || one instanceof net.minecraft.world.entity.npc.AbstractVillager || one instanceof Player || Kin.ours(body, one))
            && !Bond.clear(from.f_82479_, from.f_82481_, to.f_82479_, to.f_82481_, one.m_20185_(), one.m_20189_(), 1.0)).isEmpty();
    }

    /** It is put away again. */
    static void lowers(LivingEntity body) {
        GUNNERS.remove(body.m_19879_());
        if (body instanceof Civilian civilian && civilian.held() != Holding.AWAY && !taught(body)) {
            civilian.holding(Holding.AWAY);
        }
    }

    /** {@code body} stands by {@code player} with it: what it says to that. */
    static void covers(LivingEntity body, ServerPlayer player) {
        says(body, player, "covers");
    }
}
