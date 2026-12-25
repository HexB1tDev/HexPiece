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
import com.hexhaki.piece.npc.PathPace;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.gun.GunItem;
import com.hexhaki.piece.gun.GunSounds;
import com.hexhaki.piece.mind.Danger;
import com.hexhaki.piece.mind.Dread;
import com.hexhaki.piece.mind.Fright;
import com.hexhaki.piece.mind.Holdup;
import com.hexhaki.piece.mind.Holdup.Answer;
import com.hexhaki.piece.mind.Holdup.Held;
import com.hexhaki.piece.mind.Holdup.Order;
import com.hexhaki.piece.mind.Holdup.Stage;
import com.hexhaki.piece.mind.Holdup.Ward;
import com.hexhaki.piece.mind.Holdup.Word;
import com.hexhaki.piece.mind.MindBudget;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CHoldup;
import com.hexhaki.piece.npc.Acts;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.HoldupLines;
import com.hexhaki.piece.npc.Robbery;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.wanted.WantedRules;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A gun pointed at somebody (the rules: mind/Holdup). The player's own client says when the gun is up (network/C2SHoldup); who stands before
 * it is found here, along the look. Whoever it is stops where they are and does what is in them; what can be said to them goes to the
 * player's screen (network/S2CHoldup, client/gun/HoldupFx). Of those about, only who sees it with their own eyes does anything: with enough
 * of them the street stands up and throws stones, with too few they run and somebody fetches a Marine; the Marines draw their own guns, order
 * it put down, and have whoever did it leave. They never fire first. A player's own people take it for the joke it is.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class HoldupServer {
    /** How far a gun holds somebody up (blocks), how long it has to be on them first, how old the client's word may be (ticks). */
    static final double REACH = 18.0;
    static final int SURE = 6;
    static final int BEAT = 60;
    /** From how far it is seen by the street, and by the Marines (blocks). */
    static final double SEES = 18.0;
    static final double MARINES = 30.0;
    /** The most who stand up for one; how long they stay angry once the gun is down; how far off a stone is thrown from, and where they stand. */
    static final int CROWD = 6;
    static final int ANGER = 170;
    static final double THROW = 15.0;
    static final double STANDS = 9.0;
    /** A stone leaves the hand this long after the arm goes back; what it hurts. */
    static final int LOOSE = 9;
    static final float STONE = 1.0F;
    static final String ROCK = "HexPieceRock";
    /** The same person again after this long; the Marines leave one alone who went as told; they use their hands and not their guns for this long. */
    static final int AGAIN = 300;
    static final int TRUCE = 900;
    static final int BY_HAND = 1200;
    /** How far off somebody with money may live to be told of (blocks). */
    static final double RICH = 110.0;

    /** Whose a joke it is to. */
    private enum Own {
        PARTNER("partner"), SPOUSE("spouse"), CHILD("child"), CREW("crew");

        final String word;

        Own(String word) {
            this.word = word;
        }
    }

    /** A gun up: who stands before it, for how long. */
    private static final class Aim {
        long beat;
        LivingEntity at;
        int on;
    }

    /** One held up, or laughing at it. */
    private static final class Scene {
        final ServerPlayer player;
        final LivingEntity body;
        final long begun;
        /** Null for the player's own people, and for a pirate who will not have it. */
        Held held;
        Own own;
        boolean dares;
        boolean still;
        long on;
        String said = "";
        String sent = "";
        final Set<Integer> seen = new HashSet<>();
        final List<Civilian> hearts = new ArrayList<>();
        final List<PathfinderMob> others = new ArrayList<>();
        boolean stood;
        boolean told;

        Scene(ServerPlayer player, LivingEntity body, long now) {
            this.player = player;
            this.body = body;
            this.begun = now;
            this.on = now;
        }
    }

    /** One of the street who has had enough of {@code player}. */
    private static final class Anger {
        final ServerPlayer player;
        final int place;
        long until;
        long next;
        long loose = -1;

        Anger(ServerPlayer player, int place, long until, long next) {
            this.player = player;
            this.place = place;
            this.until = until;
            this.next = next;
        }
    }

    /** The Marines about {@code player}, and how far their orders have got. */
    private static final class Watch {
        final ServerPlayer player;
        final Ward ward;
        final double x;
        final double z;
        final boolean awe;
        final List<SeaFighter> who = new ArrayList<>();

        Watch(ServerPlayer player, long now, boolean awe) {
            this.player = player;
            this.ward = new Ward(now);
            this.x = player.m_20185_();
            this.z = player.m_20189_();
            this.awe = awe;
        }
    }

    /** What a Marine does about it: whom it watches, how near it lets itself come. */
    public record Guard(ServerPlayer player, double least, double most) {
    }

    private static final Map<UUID, Aim> AIMS = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Scene> SCENES = WorldMemory.of(new HashMap<>());
    private static final Map<Integer, Scene> HELD = WorldMemory.of(new HashMap<>());
    private static final Map<Integer, Anger> ANGRY = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Watch> WATCHES = WorldMemory.of(new HashMap<>());
    private static final Map<Integer, Watch> GUARDS = WorldMemory.of(new HashMap<>());
    private static final Map<Integer, Long> LATER = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> TRUCES = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> HANDS = WorldMemory.of(new HashMap<>());
    /** Whom the Marines are done giving orders to, until when; when somebody's last shot was heard. */
    private static final Map<UUID, Long> DONE = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> SHOTS = WorldMemory.of(new HashMap<>());

    private HoldupServer() {
    }

    // ------------------------------------------------------------------------------------------------------------- what others ask

    /** {@code player}'s client: the gun is up, or down. */
    public static void aim(ServerPlayer player, boolean up) {
        if (!up) {
            AIMS.remove(player.m_20148_());
            return;
        }
        AIMS.computeIfAbsent(player.m_20148_(), id -> new Aim()).beat = now(player);
    }

    /** Whether {@code player} looks down the gun in their hand now. */
    public static boolean aims(ServerPlayer player) {
        return !AIMS.isEmpty() && AIMS.containsKey(player.m_20148_());
    }

    /** Whether {@code player} holds somebody up and talks to them: their hands are full, no power comes of a key. */
    public static boolean speaking(ServerPlayer player) {
        Scene scene = player == null ? null : SCENES.get(player.m_20148_());
        return scene != null && scene.held != null && scene.held.asked() && now(player) - scene.on < 5;
    }

    /** Whether the Marines have {@code who} leave in peace: they did as they were told. */
    public static boolean truce(LivingEntity who, long now) {
        Long until = TRUCES.isEmpty() ? null : TRUCES.get(who.m_20148_());
        return until != null && now < until;
    }

    /** Whether the Marines take {@code foe} by hand: they did not listen, but nobody has fired. */
    public static boolean byHand(LivingEntity foe, long now) {
        Long until = HANDS.isEmpty() || foe == null ? null : HANDS.get(foe.m_20148_());
        return until != null && now < until;
    }

    /** Whoever {@code foe} holds up now (null: nobody): not somebody to shoot past. */
    public static LivingEntity hostage(LivingEntity foe) {
        Scene scene = SCENES.isEmpty() || foe == null ? null : SCENES.get(foe.m_20148_());
        return scene == null || scene.own != null ? null : scene.body;
    }

    /** What {@code marine} has to do with a player who holds somebody up; null: nothing. */
    public static Guard guard(SeaFighter marine, long now) {
        Watch watch = GUARDS.isEmpty() ? null : GUARDS.get(marine.m_19879_());
        if (watch == null) {
            return null;
        }
        if (WATCHES.get(watch.player.m_20148_()) != watch || !watch.player.m_6084_() || watch.player.m_9236_() != marine.m_9236_()) {
            GUARDS.remove(marine.m_19879_());
            return null;
        }
        return new Guard(watch.player, watch.awe ? 12.0 : 5.0, watch.awe ? 17.0 : 10.0);
    }

    /** {@code marine} was fetched because of {@code player}: they hold somebody up, so it goes there and sees for itself; false: an old story. */
    public static boolean called(SeaFighter marine, ServerPlayer player, long now) {
        Scene scene = SCENES.get(player.m_20148_());
        if (scene == null || scene.held == null || byHand(player, now)) {
            return false;
        }
        marine.march(player.m_20185_(), player.m_20189_(), now + 400);
        return true;
    }

    // ------------------------------------------------------------------------------------------------------------- tick by tick

    private static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        UUID id = player.m_20148_();
        Aim aim = AIMS.get(id);
        Scene scene = SCENES.get(id);
        Watch watch = WATCHES.get(id);
        if (aim == null && scene == null && watch == null) {
            return;
        }
        long now = level.m_46467_();
        if (aim != null && (now - aim.beat > BEAT || !armed(player))) {
            AIMS.remove(id);
            aim = null;
        }
        if (aim != null && PathPace.beat(now, player, 2)) {
            LivingEntity at = before(player);
            aim.on = at != null && at == aim.at ? aim.on + 2 : 0;
            aim.at = at;
        }
        LivingEntity at = aim == null ? null : aim.at;
        if (scene != null && scene.body == at) {
            scene.on = now;
        }
        if (at != null && aim.on >= SURE && (scene == null || scene.body != at) && (scene == null || now - scene.on > 12 || aim.on > 14)) {
            Scene next = begin(level, player, at, now);
            if (next != null) {
                if (scene != null) {
                    leaves(scene, now);
                }
                SCENES.put(id, next);
                HELD.put(at.m_19879_(), next);
                scene = next;
            }
        }
        if (scene != null) {
            step(level, scene, now);
        }
        if (scene != null && scene.own == null || at instanceof SeaFighter marine && marine.faction() == Faction.MARINE && aim.on >= SURE || watch != null) {
            watched(level, player, scene, at, aim != null, now);
        }
    }

    private static boolean armed(ServerPlayer player) {
        return player.m_6084_() && !player.m_5833_() && GunItem.of(player.m_21205_()) != null && !CosyServer.abed(player) && !RomanceActs.held(player)
            && !CarryServer.carrying(player);
    }

    /** Who stands before {@code player}'s gun, or null. */
    private static LivingEntity before(ServerPlayer player) {
        Vec3 eye = player.m_146892_();
        Vec3 to = eye.m_82549_(player.m_20154_().m_82490_(REACH));
        BlockHitResult wall = Hulls.clip(player.m_9236_(), eye, to, player);
        Vec3 end = wall.m_6662_() == HitResult.Type.MISS ? to : wall.m_82450_();
        LivingEntity found = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity body : player.m_9236_().m_6443_(LivingEntity.class, about(eye, end), e -> e != player && e.m_6084_() && !e.m_5833_())) {
            Optional<Vec3> on = body.m_20191_().m_82400_(0.25).m_82371_(eye, end);
            double off = on.isPresent() ? on.get().m_82557_(eye) : Double.MAX_VALUE;
            if (off < best) {
                best = off;
                found = body;
            }
        }
        return found;
    }

    private static AABB about(Vec3 a, Vec3 b) {
        return new AABB(Math.min(a.f_82479_, b.f_82479_), Math.min(a.f_82480_, b.f_82480_), Math.min(a.f_82481_, b.f_82481_),
            Math.max(a.f_82479_, b.f_82479_), Math.max(a.f_82480_, b.f_82480_), Math.max(a.f_82481_, b.f_82481_)).m_82400_(1.0);
    }

    // ------------------------------------------------------------------------------------------------------------- the one it is on

    private static SeaTalk.Temper temper(LivingEntity body) {
        return body instanceof Child child ? SeaTalk.Temper.of(SeaTalk.Speaker.CHILD, child.seed()) : RomanceActs.temper(body);
    }

    private static int seed(LivingEntity body) {
        return body.m_20148_().hashCode();
    }

    private static String line(LivingEntity body, String word, ServerPlayer player) {
        String called = body instanceof Child child ? (FamilyServer.female(player) ? "Mom" : "Dad") : player.m_36316_().getName();
        return HoldupLines.get().pick(word, temper(body).name(), body.m_217043_().m_188503_(1 << 20), called, 0L);
    }

    /** {@code player}'s gun is on {@code body}: what begins with it, or null (nothing, or nothing that lasts). */
    private static Scene begin(ServerLevel level, ServerPlayer player, LivingEntity body, long now) {
        if (HELD.containsKey(body.m_19879_()) || !(body instanceof PathfinderMob mob) || !(body instanceof Acts acts) || body.m_5803_()
            || acts.gesture().together() || CosyServer.lies(body)) {
            return null;
        }
        Long later = LATER.get(body.m_19879_());
        boolean again = later != null && now < later;
        Own own = own(player, body);
        if (own != null) {
            if (again || body instanceof Child child && !child.age().talks()) {
                return null;
            }
            Scene scene = new Scene(player, body, now);
            scene.own = own;
            return scene;
        }
        if (body instanceof Child child) {
            if (!again) {
                LATER.put(body.m_19879_(), now + AGAIN);
                Minds.dread(child, player, Dread.ME, now);
                child.fear().hear(player, Fright.BLOWS, null, false, now); // no words: away
            }
            return null;
        }
        double danger = Minds.danger(player, now);
        if (body instanceof Civilian person) {
            if (person.fear().on()) {
                return null; // on the run already
            }
            ANGRY.remove(body.m_19879_());
            Scene scene = new Scene(player, body, now);
            scene.held = new Held(temper(body), seed(body), danger, robbed(player, body), now);
            draws(player);
            return scene;
        }
        if (body instanceof SeaFighter pirate && pirate.faction() == Faction.PIRATE && !again && pirate.free() && pirate.foeNow() == null) {
            Scene scene = new Scene(player, body, now);
            double own1 = Danger.fighter(pirate.seaRank(), pirate.might(), pirate.gun() != null, pirate.m_21223_() / Math.max(1.0F, pirate.m_21233_()));
            if (own1 < danger * 0.6) {
                scene.held = new Held(temper(body), seed(body), danger, robbed(player, body), now);
            } else {
                scene.dares = true;
            }
            draws(player);
            return scene;
        }
        return null;
    }

    private static void draws(ServerPlayer player) {
        PieceSounds.play(player, GunSounds.COCK, 0.7F, 1.05F);
    }

    /** Whose a joke it is to {@code body}, or null: it is none of the player's own. */
    private static Own own(ServerPlayer player, LivingEntity body) {
        if (body instanceof Child && Kin.of(player, body)) {
            return Own.CHILD;
        }
        int stage = body instanceof Civilian || body instanceof SeaFighter ? FamilyServer.stage(player, body) : 0;
        if (stage >= FamilyServer.MARRIED) {
            return Own.SPOUSE;
        }
        if (stage >= FamilyServer.PARTNER) {
            return Own.PARTNER;
        }
        return Kin.of(player, body) || body instanceof SeaFighter fighter && fighter.leaderNow() == player ? Own.CREW : null;
    }

    private static boolean robbed(ServerPlayer player, LivingEntity body) {
        return java.util.Arrays.asList(body.getPersistentData().m_128461_(RobberyServer.ROBBED).split(",")).contains(player.m_20148_().toString());
    }

    /** {@code scene}'s body says {@code word}; the player reads it on their screen, the others over its head. */
    private static void says(Scene scene, String word, boolean screen) {
        String line = line(scene.body, word, scene.player);
        if (line.isEmpty()) {
            return;
        }
        says(scene, screen, line);
    }

    private static void says(Scene scene, boolean screen, String line) {
        if (screen) {
            scene.said = line;
            Bubbles.say(scene.body, line, scene.player);
        } else {
            Bubbles.say(scene.body, line);
        }
    }

    private static void step(ServerLevel level, Scene scene, long now) {
        LivingEntity body = scene.body;
        if (!body.m_6084_() || body.m_9236_() != level || !scene.player.m_6084_() || Minds.fear(body) != null && Minds.fear(body).on()
            || body.m_20280_(scene.player) > 26.0 * 26.0) {
            ends(scene, now);
            return;
        }
        boolean aimed = scene.on == now;
        if (scene.own != null) {
            joke(scene, now);
            return;
        }
        if (scene.dares) {
            dare(scene, aimed, now);
            return;
        }
        Stage was = scene.held.stage();
        Stage stage = scene.held.step(now, aimed);
        if (stage != was) {
            turns(level, scene, was, stage, now);
            if (SCENES.get(scene.player.m_20148_()) != scene) {
                return;
            }
        }
        boolean first = !scene.held.asked();
        if (scene.held.speaks(now)) {
            says(scene, stage == Stage.STANDS ? "stand" : first ? "ask" : "beg", true);
        }
        if (aimed && now - scene.begun > 18 && PathPace.beat(now, body, 10)) {
            street(level, scene, now);
        }
        send(scene);
    }

    private static void turns(ServerLevel level, Scene scene, Stage was, Stage stage, long now) {
        LivingEntity body = scene.body;
        switch (stage) {
            case DOWN -> says(scene, "down", true);
            case RUN -> {
                if (was == Stage.START) {
                    says(scene, "run", false);
                } else if (was == Stage.DOWN && (scene.stood || WATCHES.containsKey(scene.player.m_20148_()))) {
                    says(scene, "thanks", false);
                }
                Minds.dread(body, scene.player, scene.held.gave() ? Dread.ME : Dread.SHUNS, now);
                ends(scene, now);
                away(body, scene.player, now);
            }
            case OVER -> {
                if (was == Stage.STANDS) {
                    says(scene, "bluff", false);
                }
                Minds.dread(body, scene.player, Dread.WARY, now);
                ends(scene, now);
                ((Acts) body).act(Gesture.CROSS, now);
            }
            default -> {
            }
        }
    }

    private static void away(LivingEntity body, ServerPlayer from, long now) {
        if (body instanceof Civilian person) {
            person.run(from, now);
        } else if (body instanceof SeaFighter fighter) {
            fighter.flee(from, now);
        }
    }

    /** The player's own: a word and a bit of nonsense, and another if it goes on. */
    private static void joke(Scene scene, long now) {
        long t = now - scene.begun;
        Acts acts = (Acts) scene.body;
        if (t == 10 || t == 170 && now - scene.on < 10) {
            String line = line(scene.body, t == 10 ? scene.own.word : scene.own.word + "still", scene.player);
            says(scene, false, line);
            String low = line.toLowerCase(java.util.Locale.ROOT);
            Gesture gesture = switch (scene.own) {
                case PARTNER -> t == 10 ? Gesture.TAP : Gesture.CROSS;
                case SPOUSE -> low.contains("stretch") ? Gesture.STRETCH : low.contains("pew") || Math.floorMod(line.hashCode(), 3) != 0 ? Gesture.FINGERS
                    : Gesture.LAUGH;
                case CHILD -> Gesture.FINGERS;
                case CREW -> Gesture.SHRUG;
            };
            acts.act(gesture, now);
        }
        if (t > 260 || t > 80 && now - scene.on > 14) {
            ends(scene, now);
        }
    }

    /** A pirate who will not have it: put it away, or fight. */
    private static void dare(Scene scene, boolean aimed, long now) {
        long t = now - scene.begun;
        SeaFighter pirate = (SeaFighter) scene.body;
        if (t == 8) {
            says(scene, "pirate", false);
            pirate.act(Gesture.CRACK, now);
        }
        if (now - scene.on > 14) {
            if (t > 20) {
                says(scene, "pirateoff", false);
            }
            ends(scene, now);
        } else if (t >= 66) {
            ends(scene, now);
            pirate.feud(scene.player, now + BY_HAND);
        }
    }

    /** Another one stands before the gun now: whoever stood there gets away. */
    private static void leaves(Scene scene, long now) {
        ends(scene, now);
        if (scene.held != null) {
            Minds.dread(scene.body, scene.player, Dread.SHUNS, now);
            away(scene.body, scene.player, now);
        }
    }

    private static void ends(Scene scene, long now) {
        SCENES.remove(scene.player.m_20148_(), scene);
        HELD.remove(scene.body.m_19879_(), scene);
        LATER.put(scene.body.m_19879_(), now + AGAIN);
        if (LATER.size() > 256) {
            LATER.values().removeIf(t -> t < now);
        }
        if (scene.held != null) {
            PieceNetwork.sendTo(scene.player, new S2CHoldup(-1, "", "", new byte[0]));
        }
        if (scene.body.m_6084_() && scene.body instanceof Acts acts && (acts.gesture() == Gesture.HANDS_UP || acts.gesture() == Gesture.COWER)) {
            acts.act(Gesture.NONE, now);
        }
    }

    private static void send(Scene scene) {
        List<Word> words = scene.held.words(robs(scene.player));
        byte[] all = new byte[words.size()];
        for (int i = 0; i < all.length; i++) {
            all[i] = (byte) words.get(i).ordinal();
        }
        String now = scene.said + words;
        if (now.equals(scene.sent) || scene.said.isEmpty()) {
            return;
        }
        scene.sent = now;
        PieceNetwork.sendTo(scene.player, new S2CHoldup(scene.body.m_19879_(), FamilyServer.name(scene.body), scene.said, all));
    }

    private static boolean robs(ServerPlayer player) {
        return ProfileServer.of(player).faction() != Faction.MARINE;
    }

    /** Whoever {@code body} is held up by, or what it is angry at, moves it this tick. */
    public static boolean drives(PathfinderMob body, ServerLevel level, long now) {
        Scene scene = HELD.isEmpty() ? null : HELD.get(body.m_19879_());
        if (scene != null) {
            if (SCENES.get(scene.player.m_20148_()) != scene) {
                HELD.remove(body.m_19879_());
                return false;
            }
            body.m_21573_().m_26573_();
            body.m_21563_().m_24960_(scene.player, 40.0F, 40.0F);
            if (scene.held != null) {
                pose(body, switch (scene.held.stage()) {
                    case START -> Gesture.GASP;
                    case KNEES -> Gesture.COWER;
                    case STANDS -> Gesture.CROSS;
                    default -> scene.held.knees() ? Gesture.COWER : Gesture.HANDS_UP;
                }, now);
            }
            return true;
        }
        Anger anger = ANGRY.isEmpty() ? null : ANGRY.get(body.m_19879_());
        return anger != null && angry(body, anger, level, now);
    }

    private static void pose(PathfinderMob body, Gesture gesture, long now) {
        Acts acts = (Acts) body;
        if (acts.gesture() != gesture || ((now - acts.gestureStart()) & 0x3FFFFFFF) > gesture.ticks - 40 && gesture.ticks > 100) {
            acts.act(gesture, now);
        }
    }

    // ------------------------------------------------------------------------------------------------------------- what is said to them

    /** {@code player} says {@code word} (an ordinal of Holdup.Word) to the one they hold up. */
    public static void word(ServerPlayer player, int ordinal) {
        Scene scene = SCENES.get(player.m_20148_());
        Word word = Word.byOrdinal(ordinal);
        if (scene == null || scene.held == null || word == null || !scene.held.words(robs(player)).contains(word)) {
            return;
        }
        long now = now(player);
        Answer answer = scene.held.say(word, now);
        switch (answer) {
            case GIVES -> {
                gives(player, scene);
                says(scene, "give", true);
            }
            case GIVES_MORE -> {
                HexServer.earn(player, 15 + player.m_217043_().m_188503_(40), "Taken by force");
                says(scene, "givemore", true);
            }
            case NOTHING -> says(scene, "nothing", true);
            case REFUSES -> says(scene, "refuse", true);
            case KNEELS -> says(scene, "kneel", true);
            case TELLS -> says(scene, true, tells(player, scene.body));
            case GOES -> {
                says(scene, "go", false);
                Minds.dread(scene.body, player, scene.held.gave() ? Dread.ME : Dread.SHUNS, now);
                ends(scene, now);
                away(scene.body, player, now);
                return;
            }
            case ANGRY -> {
                says(scene, "angry", false);
                Minds.dread(scene.body, player, Dread.WARY, now);
                ends(scene, now);
                ((Acts) scene.body).act(Gesture.CROSS, now);
                return;
            }
            default -> {
            }
        }
        send(scene);
    }

    /** What they have on them, by their trade (npc/Robbery): once from each of them. */
    private static void gives(ServerPlayer player, Scene scene) {
        CompoundTag data = scene.body.getPersistentData();
        String all = data.m_128461_(RobberyServer.ROBBED);
        String id = player.m_20148_().toString();
        data.m_128359_(RobberyServer.ROBBED, all.isEmpty() ? id : all + "," + id);
        SeaTalk.Trade trade = scene.body instanceof Civilian person ? person.trade() : SeaTalk.Trade.SAILOR;
        for (Robbery.Take take : Robbery.loot(trade, false, player.m_217043_()::m_188503_)) {
            RobberyServer.give(player, take);
        }
        ProgressServer.robbery(player);
        if (scene.body instanceof Civilian) {
            WantedServer.crime(player, WantedRules.Crime.ROBBED_TOWNSFOLK);
            Quests.post(player, com.hexhaki.piece.quest.Deed.ROB, id(scene.body), 1);
        }
    }

    private static String id(LivingEntity body) {
        return body.m_20148_().toString();
    }

    /** Where somebody with money is, if there is anybody. */
    private static String tells(ServerPlayer player, LivingEntity body) {
        Civilian rich = null;
        double best = RICH * RICH;
        for (Civilian other : body.m_9236_().m_6443_(Civilian.class, body.m_20191_().m_82377_(RICH, 24.0, RICH), c -> c != body && c.m_6084_()
            && !Kin.of(player, c))) {
            SeaTalk.Trade trade = other.trade();
            double off = other.m_20280_(body);
            if ((trade == SeaTalk.Trade.NOBLE || trade == SeaTalk.Trade.MAYOR || trade == SeaTalk.Trade.MERCHANT || trade == SeaTalk.Trade.DEALER)
                && off < best && !robbed(player, other)) {
                best = off;
                rich = other;
            }
        }
        if (rich == null) {
            return line(body, "tellnone", player);
        }
        double dx = rich.m_20185_() - body.m_20185_();
        double dz = rich.m_20189_() - body.m_20189_();
        return line(body, "tell", player).replace("{rich}", FamilyServer.name(rich)).replace("{trade}", rich.trade().title.toLowerCase(java.util.Locale.ROOT))
            .replace("{way}", HoldupLines.way(dx, dz)).replace("{steps}", String.valueOf(Math.max(5, (int) Math.round(Math.sqrt(best) / 5.0) * 5)));
    }

    // ------------------------------------------------------------------------------------------------------------- the street

    /** Who of the street sees it, and what they make of it. */
    private static void street(ServerLevel level, Scene scene, long now) {
        if (!(scene.body instanceof Civilian) || scene.told && scene.stood) {
            return;
        }
        ServerPlayer player = scene.player;
        double danger = Minds.danger(player, now);
        for (PathfinderMob body : Minds.people(level, scene.body, SEES)) {
            int id = body.m_19879_();
            if (scene.seen.contains(id) || Kin.of(player, body) || Minds.fear(body).on() || HELD.containsKey(id) || body.m_5803_()
                || !Minds.sees(body, player, false, now)) {
                continue;
            }
            scene.seen.add(id);
            Minds.dread(body, player, Dread.WARY, now);
            if (body instanceof Civilian person && scene.hearts.size() < CROWD && Holdup.heart(temper(body), seed(body), danger)) {
                scene.hearts.add(person);
            } else {
                scene.others.add(body);
            }
            body.m_21563_().m_24960_(player, 40.0F, 40.0F);
        }
        if (!scene.stood && scene.seen.size() >= Holdup.STREET && scene.hearts.size() >= Holdup.HEARTS) {
            scene.stood = true;
            WantedServer.crime(player, WantedRules.Crime.THREATENED_TOWNSFOLK);
        }
        if (scene.stood) {
            for (Civilian person : scene.hearts) {
                if (!ANGRY.containsKey(person.m_19879_()) && person.m_6084_() && !person.fear().on()) {
                    ANGRY.put(person.m_19879_(), new Anger(player, ANGRY.size(), now + ANGER, now + 30 + person.m_217043_().m_188503_(50)));
                    if (scene.hearts.indexOf(person) == 0) {
                        Bubbles.say(person, line(person, "crowd", player));
                    }
                }
            }
        }
        if (!scene.told && now - scene.begun > 80) {
            // too few to do anything, or too frightened: they get away, and somebody runs for the Marines
            scene.told = true;
            List<PathfinderMob> off = new ArrayList<>(scene.others);
            if (!scene.stood) {
                off.addAll(scene.hearts);
            }
            double[] where = {scene.body.m_20185_(), scene.body.m_20186_(), scene.body.m_20189_()};
            if (!WATCHES.containsKey(player.m_20148_())) {
                Minds.fetch(level, off, player, now);
            }
            for (PathfinderMob body : off) {
                Minds.fear(body).hear(player, Fright.BLOWS, where, false, now + 4 + body.m_217043_().m_188503_(16));
            }
        }
    }

    /** One of the street: near enough to throw, a side of its own, a stone every few seconds until the gun is gone. */
    private static boolean angry(PathfinderMob body, Anger anger, ServerLevel level, long now) {
        ServerPlayer player = anger.player;
        double off = Math.sqrt(body.m_20280_(player));
        boolean up = AIMS.containsKey(player.m_20148_());
        if (up) {
            anger.until = now + ANGER;
        }
        if (!player.m_6084_() || player.m_9236_() != level || Minds.fear(body).on() || now >= anger.until || off > 30.0) {
            ANGRY.remove(body.m_19879_());
            if (player.m_6084_() && off > 20.0 && !Minds.fear(body).on()) {
                if (Minds.take(MindBudget.Cost.VOICE, now)) {
                    Bubbles.say(body, line(body, "chased", player));
                }
                ((Acts) body).act(Gesture.CHEER, now);
            }
            return false;
        }
        body.m_21563_().m_24960_(player, 40.0F, 40.0F);
        if (anger.loose >= 0) {
            if (now >= anger.loose) {
                anger.loose = -1;
                stone(body, player, level, true);
            }
            return true;
        }
        boolean sees = !PathPace.beat(now, body, 10) || Minds.sees(body, player, true, now);
        if (off > STANDS + 3.0 || !sees) {
            if (PathPace.beat(now, body, 10) && Minds.take(MindBudget.Cost.PATH, now)) {
                double a = Math.atan2(body.m_20189_() - player.m_20189_(), body.m_20185_() - player.m_20185_()) + (anger.place % 3 - 1) * 0.5;
                body.m_21573_().m_26519_(player.m_20185_() + Math.cos(a) * STANDS, player.m_20186_(), player.m_20189_() + Math.sin(a) * STANDS, 1.1);
            }
        } else if (off < STANDS - 3.5) {
            if (PathPace.beat(now, body, 15) && Minds.take(MindBudget.Cost.PATH, now)) {
                double[] to = Minds.away(body, player.m_20185_(), player.m_20189_(), 5.0, level);
                if (to != null) {
                    body.m_21573_().m_26519_(to[0], to[1], to[2], 1.1);
                }
            }
        } else {
            body.m_21573_().m_26573_();
        }
        if (now >= anger.next && off < THROW && body.m_142582_(player) && open(body, player)) {
            anger.next = now + 55 + body.m_217043_().m_188503_(50);
            anger.loose = now + LOOSE;
            body.m_21573_().m_26573_();
            ((Acts) body).act(Gesture.THROW, now);
            if (body.m_217043_().m_188503_(3) == 0 && Minds.take(MindBudget.Cost.VOICE, now)) {
                Bubbles.say(body, line(body, "throw", player));
            }
        }
        return true;
    }

    /** Whether the one held up does not stand in the way of a stone. */
    private static boolean open(LivingEntity body, ServerPlayer player) {
        LivingEntity held = hostage(player);
        return held == null || held.m_20191_().m_82400_(0.6).m_82371_(body.m_146892_(), player.m_146892_()).isEmpty();
    }

    /** A stone thrown at {@code at}; {@code held}: it is meant for whoever holds a gun on somebody, and hits nobody else ({@link #lands}). */
    static void stone(LivingEntity body, LivingEntity at, ServerLevel level, boolean held) {
        Snowball stone = new Snowball(level, body);
        stone.m_37446_(new ItemStack(RobberyServer.item("minecraft:cobblestone")));
        stone.getPersistentData().m_128379_(ROCK, held); // (else it is thrown for the thrower's player: at whatever is after them)
        double dx = at.m_20185_() - body.m_20185_();
        double dy = at.m_20186_() + at.m_20206_() * 0.55 - stone.m_20186_();
        double dz = at.m_20189_() - body.m_20189_();
        stone.m_6686_(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.14, dz, 1.2F, 5.0F);
        level.m_7967_(stone);
        level.m_6263_(null, body.m_20185_(), body.m_20186_(), body.m_20189_(), net.minecraft.sounds.SoundEvents.f_12473_, net.minecraft.sounds.SoundSource.NEUTRAL,
            0.6F, 0.7F + body.m_217043_().m_188501_() * 0.2F);
    }

    /** A stone hits: a bruise to whoever it was meant for, past anybody else. */
    @SubscribeEvent
    public static void lands(ProjectileImpactEvent event) {
        if (!event.getProjectile().getPersistentData().m_128441_(ROCK) || !(event.getRayTraceResult() instanceof EntityHitResult hit)) {
            return;
        }
        if (!event.getProjectile().getPersistentData().m_128471_(ROCK)) {
            // for their player: it strikes whatever is after them, and passes by the player and theirs
            LivingEntity by = event.getProjectile().m_19749_() instanceof LivingEntity thrower ? thrower : null;
            if (by != null && hit.m_82443_() instanceof LivingEntity struck && Bonds.meant(by, struck)) {
                struck.m_6469_(struck.m_269291_().m_269390_(event.getProjectile(), null), STONE); // (nobody's: it does not turn on the thrower)
            } else {
                event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
            }
        } else if (hit.m_82443_() instanceof ServerPlayer player) {
            player.m_6469_(player.m_269291_().m_269390_(event.getProjectile(), event.getProjectile().m_19749_()), STONE);
        } else {
            event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
        }
    }

    // ------------------------------------------------------------------------------------------------------------- the Marines

    /** Whether {@code marine} holds its fire for the one held up, and has nothing else on its hands. */
    private static boolean waits(SeaFighter marine, ServerPlayer player) {
        return marine.m_6084_() && marine.faction() == Faction.MARINE && marine.leaderNow() == null && !SiegeServer.foe(marine)
            && !marine.getPersistentData().m_128441_(SeaShipsServer.CREW) && !marine.getPersistentData().m_128441_(WorldEvents.TAG)
            && (marine.foeNow() == null || marine.foeNow() == player) && marine.m_21188_() != player;
    }

    private static void watched(ServerLevel level, ServerPlayer player, Scene scene, LivingEntity at, boolean up, long now) {
        UUID id = player.m_20148_();
        Watch watch = WATCHES.get(id);
        boolean own = at instanceof SeaFighter marine && marine.faction() == Faction.MARINE && own(player, at) == null;
        boolean person = scene != null && scene.held != null && scene.body instanceof Civilian;
        boolean held = own || person && now - scene.on < 10;
        if (watch == null && (!held || byHand(player, now) || now < DONE.getOrDefault(id, 0L))) {
            return;
        }
        if (PathPace.beat(now, player, 10)) {
            for (SeaFighter marine : level.m_6443_(SeaFighter.class, player.m_20191_().m_82377_(MARINES, 12.0, MARINES), m -> waits(m, player))) {
                if (watch != null && watch.who.contains(marine) || !(marine == at) && !Minds.sees(marine, player, false, now)) {
                    continue;
                }
                if (watch == null) {
                    double heart = Danger.fighter(marine.seaRank(), marine.might(), marine.gun() != null, 1.0);
                    watch = new Watch(player, now, heart < Minds.danger(player, now) * 0.3);
                    WATCHES.put(id, watch);
                    watch.who.add(marine);
                    GUARDS.put(marine.m_19879_(), watch);
                    orders(watch, own ? "own" : watch.awe ? "awe" : "first", now);
                    continue;
                }
                watch.who.add(marine);
                GUARDS.put(marine.m_19879_(), watch);
            }
        }
        if (watch == null) {
            return;
        }
        watch.who.removeIf(m -> !m.m_6084_() || m.m_9236_() != level);
        if (watch.who.isEmpty() || !player.m_6084_()) {
            over(watch);
            return;
        }
        TRUCES.put(id, now + 40);
        if (!watch.ward.step(now, held || up && watch.ward.order().ordinal() >= Order.LEAVE.ordinal(),
            Math.hypot(player.m_20185_() - watch.x, player.m_20189_() - watch.z))) {
            return;
        }
        switch (watch.ward.order()) {
            case AGAIN -> orders(watch, watch.awe ? "awe" : "again", now);
            case LAST -> orders(watch, "last", now);
            case LEAVE -> orders(watch, "leave", now);
            case LEAVE_NOW -> orders(watch, "leavenow", now);
            case GONE -> {
                orders(watch, "gone", now);
                TRUCES.put(id, now + TRUCE);
                over(watch);
            }
            case TAKE -> {
                orders(watch, "take", now);
                over(watch);
                TRUCES.remove(id);
                if (ProfileServer.of(player).faction() == Faction.MARINE || player.m_7500_()) {
                    DONE.put(id, now + BY_HAND); // one of their own: that is for a court to settle
                    return;
                }
                HANDS.put(id, now + BY_HAND);
                WantedServer.crime(player, WantedRules.Crime.THREATENED_TOWNSFOLK);
                for (SeaFighter marine : watch.who) {
                    marine.feud(player, now + BY_HAND);
                }
            }
            default -> {
            }
        }
    }

    /** The one of them nearest says it for all of them. */
    private static void orders(Watch watch, String word, long now) {
        SeaFighter best = null;
        for (SeaFighter marine : watch.who) {
            if (best == null || marine.m_20280_(watch.player) < best.m_20280_(watch.player)) {
                best = marine;
            }
        }
        if (best != null) {
            Bubbles.say(best, line(best, word, watch.player));
            best.act(word.equals("gone") ? Gesture.EASE : Gesture.ORDER, now);
        }
    }

    private static void over(Watch watch) {
        WATCHES.remove(watch.player.m_20148_(), watch);
        GUARDS.values().removeIf(w -> w == watch);
    }

    // ------------------------------------------------------------------------------------------------------------- it goes off

    /** {@code player} fired (server/GunServer): whoever hears it is afraid, and the Marines who watched them wait no longer. */
    static void fired(ServerPlayer player) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        long now = level.m_46467_();
        breaks(player, now);
        Long heard = SHOTS.get(player.m_20148_());
        if (heard != null && now - heard < 40) {
            return;
        }
        SHOTS.put(player.m_20148_(), now);
        double[] where = {player.m_20185_(), player.m_20186_(), player.m_20189_()};
        for (PathfinderMob body : Minds.people(level, player, 24.0)) {
            if (Kin.of(player, body)) {
                continue;
            }
            Minds.fear(body).hear(player, Minds.sees(body, player, false, now) ? Fright.BLOWS : Fright.NOISE, where, false,
                now + 1 + (int) (Math.sqrt(body.m_20280_(player)) * 0.3) + body.m_217043_().m_188503_(6));
        }
    }

    /** Whatever held them back is over: somebody was shot at, or hurt. */
    private static void breaks(ServerPlayer player, long now) {
        UUID id = player.m_20148_();
        HANDS.remove(id);
        TRUCES.remove(id);
        Watch watch = WATCHES.get(id);
        if (watch != null) {
            over(watch);
            DONE.put(id, now + BY_HAND);
            if (ProfileServer.of(player).faction() != Faction.MARINE && !player.m_7500_()) {
                for (SeaFighter marine : watch.who) {
                    marine.feud(player, now + BY_HAND);
                }
            }
        }
        Scene scene = SCENES.get(id);
        if (scene != null) {
            ends(scene, now);
            if (scene.held != null && scene.body.m_6084_()) {
                away(scene.body, player, now);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void hurt(LivingHurtEvent event) {
        if (!(event.getSource().m_7639_() instanceof ServerPlayer player) || !(event.getEntity().m_9236_() instanceof ServerLevel level)) {
            return;
        }
        LivingEntity victim = event.getEntity();
        if (HELD.containsKey(victim.m_19879_()) || GUARDS.containsKey(victim.m_19879_()) || ANGRY.containsKey(victim.m_19879_())
            || victim instanceof SeaFighter && byHand(player, level.m_46467_())) {
            breaks(player, level.m_46467_());
        }
    }

    /** {@code player} is gone from the world: so is what they did. */
    @SubscribeEvent
    public static void left(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            long now = now(player);
            AIMS.remove(player.m_20148_());
            Scene scene = SCENES.get(player.m_20148_());
            if (scene != null) {
                SCENES.remove(player.m_20148_());
                HELD.remove(scene.body.m_19879_());
                away(scene.body, player, now);
            }
            Watch watch = WATCHES.get(player.m_20148_());
            if (watch != null) {
                over(watch);
            }
            ANGRY.values().removeIf(a -> a.player == player);
        }
    }
}
