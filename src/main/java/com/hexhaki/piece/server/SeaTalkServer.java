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
import com.hexhaki.piece.cosy.LoveSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CSeaTalk;
import com.hexhaki.piece.family.ChildRules;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.SeaBonds;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaNames;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Talking with pirates, marines and civilians, the server's half (HexGhoul's GhoulNpcTalk made HexPiece's). A right click on one opens the
 * talk (never with the other side's fighters, never with one in a fight or one that hates the player): its pages come from npc/SeaTalk, its
 * trust in each player is kept on it (its persistent data, by the player's UUID: the trust, whether they asked its name, the topics it told
 * them, the days they last chatted, heard its news, said a kind word), and each answer does what it says: the topics' page, sailing with
 * the player (a fighter of their side: it follows them and fights whoever strikes them), holding, parting, a grudge, running away. 4.2.0:
 * courting, marrying and the night together (server/FamilyServer), and talking with the player's own child (npc/Child): only its parent
 * may, and it learns what they teach it on its lessons' page.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class SeaTalkServer {
    /** Where the talks are kept on the NPC, how far a player may stand from it, how long it waits for an answer (ticks). */
    static final String TALKS = "HexPieceTalks";
    static final double REACH = 8.0;
    static final int WAIT = 1200;
    /** How many fighters may sail with one player, how far they are counted, how long a grudge lasts (ticks). */
    static final int MOST_ALLIES = 3;
    static final double ALLIES_RANGE = 160.0;
    static final int GRUDGE = 2400;

    /** Which page is open: the talk's own, the topics', a child's lessons'. */
    enum Mode {
        MAIN, TOPICS, LESSONS,
        /** 4.3.2: the page of other things to say. */
        SOCIAL,
        /** 4.7.3: HexGhoul's romance page, and talking about the two of them. */
        ROMANCE, ABOUT_US,
        /** Which kiss. */
        KISSES,
        /** Heart to heart (server/HeartServer): what about, the second page of it, one under way, one had. */
        HEART, HEART_MORE, SAY, SAID,
        /** A question of "How well do I know you?" (server/LongingServer). */
        QUIZ,
        /** What there is to talk about, and a conversation under way (server/DialogueServer). */
        TALK, SCENE
    }

    /** 5.4.9: the talk with {@code npc} left on its last page (only the way out), as an insult's last words leave it. */
    static void lastPage(ServerPlayer player, LivingEntity npc) {
        TALKING.put(player.m_20148_(), new Talking(npc.m_19879_(), List.of(), Mode.MAIN));
    }

    /** A talk under way: with which NPC, the answers offered, which page is open. */
    record Talking(int npc, List<SeaTalk.Choice> offered, Mode mode) {
    }

    private static final Map<UUID, Talking> TALKING = WorldMemory.of(new HashMap<>());

    private SeaTalkServer() {
    }

    @SubscribeEvent
    public static void interact(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Entity target = event.getTarget();
        if (!(target instanceof SeaFighter) && !(target instanceof Civilian) && !(target instanceof Child)) {
            return;
        }
        if (RomanceActs.answer(player, (LivingEntity) target)) {
            event.setCanceled(true); // it leaned in for a kiss: the answer to that, not a talk
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }
        if (CarryServer.asks(player, (LivingEntity) target)) {
            event.setCanceled(true); // swept up into the player's arms, not a talk
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }
        if (gift(player, (LivingEntity) target)) {
            event.setCanceled(true); // 5.6.0: a gift for the player's partner or child, not a talk
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }
        if (Bedtime.answers(player, (LivingEntity) target)) {
            event.setCanceled(true); // they sat up in bed for them: to bed
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }
        if (open(player, (LivingEntity) target)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    /** Opens a talk with {@code npc}; false if it will not talk to {@code player} now. */
    public static boolean open(ServerPlayer player, LivingEntity npc) {
        if (!npc.m_6084_() || npc instanceof SeaFighter fighter && fighter.fighting()) {
            return false;
        }
        if (npc instanceof Child child && !child.parent().equals(player.m_20148_().toString())) {
            return false; // 4.2.0: only its parent talks with a child
        }
        if (npc instanceof Civilian merchant && WorldEvents.merchant(merchant)) {
            // phase 6: a merchant of the merchant fleet: their wares open at once (cooking/Galley.wares)
            Bubbles.say(npc, "Have a look. You won't find these ashore.");
            merchant.talking(player, player.m_9236_().m_46467_() + GalleyServer.HOLD);
            GalleyServer.open(player, merchant);
            return true;
        }
        if (npc instanceof Civilian && WantedServer.heat(player) > 0 && FamilyServer.stage(player, npc) == 0
            && !ShipFamily.homeOf(npc).equals(player.m_20148_().toString())) {
            // Townsfolk shy from one the Marines hunt here (a partner never does)
            Bubbles.say(npc, WANTED_LINES[Math.floorMod(npc.m_20148_().hashCode() + (int) (day(player)), WANTED_LINES.length)]);
            return true;
        }
        if (npc instanceof Civilian witness && Minds.shuns(witness, player, player.m_9236_().m_46467_())) {
            // it saw them kill: not a word with them, and out of their way
            NpcBarks.event(npc, "dread", 1.0);
            witness.run(player, player.m_9236_().m_46467_());
            return true;
        }
        if (npc instanceof Child && npc.m_5803_()) {
            Bubbles.say(npc, com.hexhaki.piece.family.ChildLines.ASLEEP);
            return true; // let it sleep
        }
        if (npc instanceof Child) {
            // A talk with one's child, once a day a child
            CompoundTag mine = talks(npc);
            String key = "Talked_" + player.m_20148_();
            if (mine.m_128451_(key) != (int) day(player)) {
                mine.m_128405_(key, (int) day(player));
                Quests.post(player, com.hexhaki.piece.quest.Deed.FAMILY_TALK, npc.m_20148_().toString(), 1);
            }
        }
        StolenKiss.silent(player);
        FamilyServer.settle(player, npc);
        if (npc instanceof Civilian) {
            mends(player, npc);
        }
        SeaTalk.Context c = context(player, npc);
        if (c == null || !SeaTalk.talks(c)) {
            if (c != null && npc instanceof Civilian) {
                // a grudge is said, never a silence: it mends with the days (mends)
                Bubbles.say(npc, GRUDGE_LINES[Math.floorMod(npc.m_20148_().hashCode() + (int) day(player), GRUDGE_LINES.length)]);
                return true;
            }
            return false;
        }
        if (!c.hot() && DialogueServer.answered(player, npc, c)) {
            return true; // there is something they have to say first
        }
        if (!c.hot() && HeartServer.answered(player, npc, c)) {
            return true; // it had begun one itself, and this is the player's ear for it
        }
        SeaTalk.Page page = SeaTalk.open(c);
        // A sea king about: it can think of nothing else
        String scared = SeaBeastServer.about(npc) ? SeaTalk.seaKing(c) : null;
        String royal = scared == null ? Realm.hello(player, npc, c) : null;
        scared = royal == null ? scared : royal;
        if (c.hot() || c.warm() && Homefront.presses(npc)) {
            String danger = Homefront.line(npc, player, "insist"); // it is no time for small talk
            scared = danger.isEmpty() ? scared : danger;
        }
        send(player, npc, c, scared == null ? page : new SeaTalk.Page(scared, page.choices(), page.labels()), Mode.MAIN);
        return true;
    }

    /** The player's answer {@code ordinal} to the NPC of entity id {@code npcId} (only one they were offered, near enough). */
    public static void heard(ServerPlayer player, int npcId, int ordinal) {
        Talking talking = TALKING.get(player.m_20148_());
        SeaTalk.Choice choice = SeaTalk.Choice.byOrdinal(ordinal);
        if (talking == null || talking.npc() != npcId || choice != SeaTalk.Choice.LEAVE && !talking.offered().contains(choice)) {
            return;
        }
        if (!(player.m_9236_().m_6815_(npcId) instanceof LivingEntity npc) || !npc.m_6084_() || npc.m_20280_(player) > REACH * REACH) {
            close(player, null);
            return;
        }
        SeaTalk.Context c = context(player, npc);
        if (c == null) {
            close(player, npc);
            return;
        }
        if (choice == SeaTalk.Choice.GUN) {
            AimServer.asked(player, npc, c);
            return;
        }
        if (choice == SeaTalk.Choice.JEWELS) {
            AimServer.silent(player);
            JewelGifts.asked(player, npc, c);
            return;
        }
        if (choice == SeaTalk.Choice.HELP) {
            AimServer.silent(player);
            JewelGifts.silent(player);
            ChoreServer.asked(player, npc, c);
            return;
        }
        if (choice.answer() >= 0 && ChoreServer.talks(player, npc)) {
            ChoreServer.heard(player, npc, c, choice.answer());
            return;
        }
        ChoreServer.silent(player);
        if (choice.answer() >= 0 && JewelGifts.talks(player, npc)) {
            JewelGifts.heard(player, npc, c, choice.answer());
            return;
        }
        JewelGifts.silent(player);
        if (choice.answer() >= 0 && AimServer.talks(player, npc)) {
            AimServer.heard(player, npc, c, choice.answer());
            return;
        }
        AimServer.silent(player);
        if (StolenKiss.talks(player, npc)) {
            StolenKiss.heard(player, npc, c, choice.answer()); // what that kiss was supposed to mean, or not a word of it
            return;
        }
        if (choice == SeaTalk.Choice.LEAVE) {
            DialogueServer.left(player, npc);
        } else if (choice == SeaTalk.Choice.TALK || choice.ask() >= 0 || choice.answer() >= 0) {
            DialogueServer.heard(player, npc, c, choice);
            return;
        }
        if (talking.mode() == Mode.LESSONS && choice.topic() >= 0 && npc instanceof Child child) {
            teach(player, child, c, choice.topic());
            return;
        }
        if (choice == SeaTalk.Choice.ROB) {
            // 5.4.9: a pirate's robbery of a townsperson is the world's to decide (server/RobberyServer)
            if (npc instanceof com.hexhaki.piece.npc.Civilian civilian) {
                RobberyServer.rob(player, civilian, c);
            } else {
                close(player, npc);
            }
            return;
        }
        if (talking.mode() == Mode.QUIZ && choice.said() >= 0) {
            LongingServer.answered(player, npc, c, choice.said());
            return;
        }
        SeaTalk.Reply reply = SeaTalk.answer(c, choice);
        if (choice == SeaTalk.Choice.FLIRT) {
            Hearts.flirted(player, npc); // their partner may be looking on
            if (!c.family().partner()) {
                LongingServer.teach(player, "steal", "Sneak up face to face and hold it to steal a kiss");
            }
        }
        if (c.family().partner() && Hearts.hurt(npc)) {
            // still hurt by a flirt with somebody else, or cross over a child refused: the three words make it up, and until then there is no kiss and no hug
            if (choice == SeaTalk.Choice.LOVE_YOU) {
                reply = new SeaTalk.Reply(Hearts.madeUp(player, npc), 0, reply.effect());
            } else if (reply.effect() == SeaTalk.Effect.KISS || reply.effect() == SeaTalk.Effect.HUG || reply.effect() == SeaTalk.Effect.KISSES
                || reply.effect() == SeaTalk.Effect.BED || reply.effect() == SeaTalk.Effect.DANCE || reply.effect() == SeaTalk.Effect.STARS || reply.effect() == SeaTalk.Effect.STARE || reply.effect() == SeaTalk.Effect.NEAR || reply.effect() == SeaTalk.Effect.QUIZ || reply.effect() == SeaTalk.Effect.HEART) {
                reply = new SeaTalk.Reply(Hearts.cross(npc, player, "sulk"), 0, SeaTalk.Effect.ROMANCE);
            }
        }
        // 4.3.2: a joke, a compliment, a drink: the trust they bring, once a day each
        if (SeaTalk.socialRegard(choice) != 0 && bond(npc, player, c.speaker(), c.player()).m_128451_("S" + choice.name()) == (int) day(player)) {
            reply = new SeaTalk.Reply(reply.line(), 0, reply.effect());
        }
        remember(player, npc, c, choice, reply);
        SeaTalk.Context after = context(player, npc);
        long now = player.m_9236_().m_46467_();
        if (choice == SeaTalk.Choice.FLIRT && HeartServer.flirts(player, npc, after)) {
            return; // it fell on good ground: they talk
        }
        if (choice == SeaTalk.Choice.LOVE_YOU) {
            LongingServer.eases(player, npc, com.hexhaki.piece.family.Longing.Ask.WORDS.eases);
        }
        switch (reply.effect()) {
            case LIKES -> {
                LongingServer.likes(player, npc, after);
                return;
            }
            case QUIZ -> {
                LongingServer.quiz(player, npc, after);
                return;
            }
            case HEART -> {
                HeartServer.heard(player, npc, after, choice);
                return;
            }
            case PARTNER, MARRY -> {
                if (!FamilyServer.join(player, npc, reply.effect() == SeaTalk.Effect.MARRY ? FamilyServer.MARRIED : FamilyServer.PARTNER)) {
                    close(player, npc); // another player's by now
                    return;
                }
                after = context(player, npc);
            }
            case LESSONS -> {
                SeaTalk.Page lessons = SeaTalk.lessons(after);
                send(player, npc, after, new SeaTalk.Page(reply.line(), lessons.choices(), lessons.labels()), Mode.LESSONS);
                return;
            }
            case MOVE_IN, MOVE_OUT, MOVE_SHIP -> {
                String said = reply.effect() == SeaTalk.Effect.MOVE_IN ? ShipFamily.moveIn(player, npc)
                    : reply.effect() == SeaTalk.Effect.MOVE_OUT ? ShipFamily.moveOut(player, npc) : ShipFamily.movesShip(player, npc);
                if (npc instanceof Child child && !child.age().talks()) {
                    said = com.hexhaki.piece.family.ChildLines.of(child.age(), ShipFamily.homeOf(npc).isEmpty() || reply.effect() == SeaTalk.Effect.MOVE_OUT
                        ? com.hexhaki.piece.family.ChildLines.When.ASHORE : com.hexhaki.piece.family.ChildLines.When.ABOARD, c.seed() + c.regard(), "");
                }
                send(player, npc, after, new SeaTalk.Page(said, List.of(SeaTalk.Choice.LEAVE), List.of("")), Mode.MAIN);
                TALKING.put(player.m_20148_(), new Talking(npcId, List.of(), Mode.MAIN));
                return;
            }
            case GO_HOME, ALL_HOME -> {
                // the talk ends, and off they run
                close(player, npc);
                if (reply.effect() == SeaTalk.Effect.GO_HOME) {
                    Homefront.told(player, npc);
                } else {
                    Homefront.everyone(player, false);
                }
                return;
            }
            case ALL_COME, ALL_WAIT -> {
                String said = Ashore.everyone(player, npc, reply.effect() == SeaTalk.Effect.ALL_COME);
                if (npc instanceof Child child && !child.age().talks()) {
                    said = com.hexhaki.piece.family.ChildLines.own(child.age(), said, said.hashCode(), child.parentFemale() ? "Mom" : "Dad");
                }
                send(player, npc, context(player, npc), new SeaTalk.Page(said, List.of(SeaTalk.Choice.LEAVE), List.of("")), Mode.MAIN);
                TALKING.put(player.m_20148_(), new Talking(npcId, List.of(), Mode.MAIN));
                return;
            }
            case SET_HOME -> {
                boolean set = Homefront.settles(player) != null;
                send(player, npc, after, new SeaTalk.Page(Homefront.line(npc, player, set ? "sethome" : "nohome"), List.of(SeaTalk.Choice.LEAVE), List.of("")),
                    Mode.MAIN);
                TALKING.put(player.m_20148_(), new Talking(npcId, List.of(), Mode.MAIN));
                return;
            }
            case DATE -> {
                send(player, npc, after, new SeaTalk.Page(Hearts.ask(player, npc), List.of(SeaTalk.Choice.LEAVE), List.of("")), Mode.MAIN);
                TALKING.put(player.m_20148_(), new Talking(npcId, List.of(), Mode.MAIN));
                return;
            }
            case BED -> {
                String word = CosyServer.start(player, npc);
                if (word == null) {
                    close(player, npc);
                    return;
                }
                SeaTalk.Page romance = SeaTalk.romance(after);
                send(player, npc, after, new SeaTalk.Page(CosyServer.line(npc, player, word), romance.choices(), romance.labels()), Mode.ROMANCE);
                return;
            }
            case DANCE -> {
                String word = DanceServer.start(player, npc);
                if (word == null) {
                    close(player, npc);
                    return;
                }
                SeaTalk.Page romance = SeaTalk.romance(after);
                send(player, npc, after, new SeaTalk.Page(DanceServer.line(npc, player, word), romance.choices(), romance.labels()), Mode.ROMANCE);
                return;
            }
            case STARE -> {
                String word = StareServer.start(player, npc);
                if (word == null) {
                    close(player, npc);
                    return;
                }
                SeaTalk.Page romance = SeaTalk.romance(after);
                send(player, npc, after, new SeaTalk.Page(StareServer.line(npc, player, word), romance.choices(), romance.labels()), Mode.ROMANCE);
                return;
            }
            case STARS -> {
                String word = StarServer.start(player, npc);
                if (word == null) {
                    close(player, npc);
                    return;
                }
                SeaTalk.Page romance = SeaTalk.romance(after);
                send(player, npc, after, new SeaTalk.Page(StarServer.line(npc, player, word, null), romance.choices(), romance.labels()), Mode.ROMANCE);
                return;
            }
            case PICK_UP -> {
                close(player, npc);
                if (npc instanceof Child child && child.age().carried()) {
                    CarryServer.start(player, child);
                }
                return;
            }
            case KISS, HUG -> {
                // 4.7.3: HexGhoul's: the talk ends and the partner comes to them for it (server/RomanceActs)
                close(player, npc);
                RomanceActs.start(player, npc, choice.kiss() != null ? choice.kiss() : com.hexhaki.piece.npc.Kiss.HUG);
                return;
            }
            case NEAR -> {
                // the talk ends, and the two of them take each other's hands
                close(player, npc);
                RomanceActs.near(player, npc);
                return;
            }
            case KISSES -> {
                SeaTalk.Page kisses = SeaTalk.kisses(after);
                send(player, npc, after, new SeaTalk.Page(reply.line(), kisses.choices(), kisses.labels()), Mode.KISSES);
                return;
            }
            case ROMANCE, ABOUT_US -> {
                SeaTalk.Page romance = reply.effect() == SeaTalk.Effect.ROMANCE ? SeaTalk.romance(after) : SeaTalk.aboutUs(after);
                send(player, npc, after, new SeaTalk.Page(reply.line(), romance.choices(), romance.labels()),
                    reply.effect() == SeaTalk.Effect.ROMANCE ? Mode.ROMANCE : Mode.ABOUT_US);
                return;
            }
            default -> {
                if (talking.mode().ordinal() > Mode.HEART.ordinal() && talking.mode().ordinal() < Mode.TALK.ordinal() && reply.effect() == SeaTalk.Effect.BACK && after.family().partner()) {
                    HeartServer.about(player, npc, after, reply.line()); // back to what there is to talk about
                    return;
                }
                if ((talking.mode() == Mode.HEART || talking.mode() == Mode.ABOUT_US || talking.mode() == Mode.KISSES) && reply.effect() == SeaTalk.Effect.BACK) {
                    // 4.7.3: back from talking about the two of them: the romance page
                    SeaTalk.Page romance = SeaTalk.romance(after);
                    send(player, npc, after, new SeaTalk.Page(reply.line(), romance.choices(), romance.labels()), Mode.ROMANCE);
                    return;
                }
            }
        }
        if (reply.effect() == SeaTalk.Effect.SHIPYARD && npc instanceof Civilian shipwright) {
            // 5.1.2: the counter opens in place of the talk; its words over the shipwright's head
            Bubbles.say(npc, reply.line());
            close(player, npc);
            shipwright.talking(player, now + ShipwrightServer.HOLD);
            ShipwrightServer.open(player, shipwright);
            return;
        }
        if (reply.effect() == SeaTalk.Effect.GALLEY && npc instanceof Civilian cook) {
            // 5.4.7: the cook's menu opens in place of the talk; its words over the cook's head
            Bubbles.say(npc, reply.line());
            close(player, npc);
            cook.talking(player, now + GalleyServer.HOLD);
            GalleyServer.open(player, cook);
            return;
        }
        if (reply.effect() == SeaTalk.Effect.MARKET && npc instanceof Civilian trader) {
            // the market opens in place of the talk; their words over their head
            Bubbles.say(npc, reply.line());
            close(player, npc);
            trader.talking(player, now + MarketServer.HOLD);
            MarketServer.open(player, trader);
            return;
        }
        if (reply.effect() == SeaTalk.Effect.DEED && npc instanceof Civilian mayor) {
            // the deed is brought out in place of the talk
            Bubbles.say(npc, reply.line());
            close(player, npc);
            mayor.talking(player, now + Realm.HOLD);
            Realm.open(player, mayor);
            return;
        }
        switch (reply.effect()) {
            case CLOSE, ANGER, FLEE -> {
                if (reply.effect() == SeaTalk.Effect.ANGER && npc instanceof SeaFighter fighter) {
                    fighter.grudge(player, now + GRUDGE);
                }
                if (reply.effect() == SeaTalk.Effect.FLEE && npc instanceof Civilian civilian) {
                    civilian.shy(player, now);
                }
                if (reply.effect() == SeaTalk.Effect.FLEE && npc instanceof SeaFighter fighter) {
                    fighter.flee(player, now); // 4.2.7: a pirate told off by an Admiral runs for its life
                }
                if (reply.line().isEmpty()) {
                    close(player, npc);
                } else {
                    // its last words, and only the way out
                    send(player, npc, after, new SeaTalk.Page(reply.line(), List.of(SeaTalk.Choice.LEAVE), List.of("")), Mode.MAIN);
                    TALKING.put(player.m_20148_(), new Talking(npcId, List.of(), Mode.MAIN));
                }
                return;
            }
            case ALLY, FOLLOW, STAY, PART -> {
                if (npc instanceof Child child && (reply.effect() == SeaTalk.Effect.FOLLOW || reply.effect() == SeaTalk.Effect.STAY)) {
                    child.follow(reply.effect() == SeaTalk.Effect.FOLLOW);
                }
                if (npc instanceof Civilian civilian && c.family().partner() && (reply.effect() == SeaTalk.Effect.FOLLOW || reply.effect() == SeaTalk.Effect.STAY)) {
                    civilian.follow(reply.effect() == SeaTalk.Effect.FOLLOW ? player.m_20148_().toString() : "");
                }
                if (npc instanceof SeaFighter fighter) {
                    String uuid = player.m_20148_().toString();
                    switch (reply.effect()) {
                        case ALLY, FOLLOW -> fighter.sail(uuid, true);
                        case STAY -> fighter.sail(uuid, false);
                        default -> fighter.sail("", false);
                    }
                }
                after = context(player, npc);
            }
            default -> {
            }
        }
        boolean topics = reply.effect() == SeaTalk.Effect.TOPICS || talking.mode() == Mode.TOPICS && reply.effect() != SeaTalk.Effect.BACK;
        boolean social = !topics && (reply.effect() == SeaTalk.Effect.SOCIAL || talking.mode() == Mode.SOCIAL && reply.effect() != SeaTalk.Effect.BACK);
        SeaTalk.Page page = topics ? SeaTalk.topics(after) : social ? SeaTalk.social(after) : SeaTalk.open(after);
        send(player, npc, after, new SeaTalk.Page(reply.line(), page.choices(), page.labels()), topics ? Mode.TOPICS : social ? Mode.SOCIAL
            : Mode.MAIN);
    }

    /** 4.2.0: {@code player} teaches their child lesson {@code index}: a step further if it can take it today; the lessons' page again. */
    static void teach(ServerPlayer player, Child child, SeaTalk.Context c, int index) {
        SeaTalk.Reply reply = SeaTalk.teach(c, index);
        ChildRules.Lesson lesson = ChildRules.Lesson.values()[Math.max(0, Math.min(ChildRules.Lesson.values().length - 1, index))];
        int day = (int) day(player);
        boolean took = ChildRules.ready(lesson, child.age()) && (child.taught(day) & 1 << lesson.ordinal()) == 0;
        if (took) {
            child.teach(lesson.ordinal(), day);
            CompoundTag bond = bond(child, player, c.speaker(), c.player());
            bond.m_128405_("Regard", SeaBonds.clamp(bond.m_128451_("Regard") + reply.regard()));
        }
        SeaTalk.Context after = context(player, child);
        SeaTalk.Page lessons = SeaTalk.lessons(after);
        send(player, child, after, new SeaTalk.Page(reply.line(), lessons.choices(), lessons.labels()), Mode.LESSONS);
    }

    // ------------------------------------------------------------------------------------------------------ the pages

    /** What a page of a conversation has besides its words: what it is about, how they say it, what each answer stands for (npc/Dialogue). */
    record Tone(String subject, int mood, int[] stands) {
        static final Tone NONE = new Tone("", -1, new int[0]);
    }

    static void send(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, SeaTalk.Page page, Mode mode) {
        send(player, npc, c, page, mode, Tone.NONE);
    }

    static void send(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, SeaTalk.Page page, Mode mode, Tone tone) {
        if (npc instanceof Child child && !child.age().talks()) {
            // nothing but its own few words, whatever the occasion
            page = new SeaTalk.Page(com.hexhaki.piece.family.ChildLines.own(child.age(), page.line(), c.seed() + c.regard(), c.family().kid().parentWord()),
                page.choices(), page.labels());
        }
        TALKING.put(player.m_20148_(), new Talking(npc.m_19879_(), page.choices(), mode));
        long until = player.m_9236_().m_46467_() + WAIT;
        if (npc instanceof SeaFighter fighter) {
            fighter.talking(player, until);
        } else if (npc instanceof Civilian civilian) {
            civilian.talking(player, until);
        } else if (npc instanceof Child child) {
            child.talking(player, until);
        }
        int[] choices = new int[page.choices().size()];
        String[] labels = new String[choices.length];
        for (int i = 0; i < choices.length; i++) {
            choices[i] = page.choices().get(i).ordinal();
            labels[i] = page.choices().get(i) == SeaTalk.Choice.GUN ? AimServer.label(npc)
                : page.label(i).equals(page.choices().get(i).text()) ? "" : page.label(i);
        }
        int look = npc instanceof SeaFighter fighter ? fighter.look() : npc instanceof Civilian civilian ? civilian.look()
            : npc instanceof Child child ? child.look() : 0;
        PieceNetwork.sendTo(player, new S2CSeaTalk(npc.m_19879_(), c.given(), SeaTalk.title(c), c.temper().label, c.speaker().ordinal(), look,
            c.regard(), c.ally(), c.family().partner(), SeaTalk.tag(c), mode.ordinal(), page.line(), tone.subject(), tone.mood(),
            DialogueServer.creed(player, npc, c), choices, labels, tone.stands()));
        // Said out loud for whoever else stands near: the player reads it in the conversation itself
        Bubbles.say(npc, page.line(), player);
    }

    /** Ends {@code player}'s talk: the screen closed, the NPC free to go (unless another player has its ear by now). */
    static void close(ServerPlayer player, LivingEntity npc) {
        TALKING.remove(player.m_20148_());
        if (npc instanceof SeaFighter fighter) {
            fighter.letGo(player);
        } else if (npc instanceof Civilian civilian) {
            civilian.letGo(player);
        } else if (npc instanceof Child child) {
            child.letGo(player);
        }
        PieceNetwork.sendTo(player, S2CSeaTalk.over(npc == null ? -1 : npc.m_19879_()));
    }

    // ------------------------------------------------------------------------------------------------------ what it remembers

    /** Who is talking with {@code player} and how it stands with them now (null if it is no one who talks). */
    static SeaTalk.Context context(ServerPlayer player, LivingEntity npc) {
        Faction flag = ProfileServer.of(player).faction();
        SeaTalk.Speaker speaker;
        int rank = 0;
        boolean female;
        SeaTalk.Trade trade = null;
        boolean ally = false;
        boolean following = false;
        if (npc instanceof SeaFighter fighter) {
            speaker = fighter.faction() == Faction.MARINE ? SeaTalk.Speaker.MARINE : SeaTalk.Speaker.PIRATE;
            rank = fighter.rank();
            female = fighter.female();
            ally = fighter.leader().equals(player.m_20148_().toString());
            following = ally && fighter.following();
        } else if (npc instanceof Civilian civilian) {
            speaker = SeaTalk.Speaker.CIVILIAN;
            female = civilian.female();
            trade = civilian.trade();
            following = civilian.follows().equals(player.m_20148_().toString());
        } else if (npc instanceof Child child) {
            speaker = SeaTalk.Speaker.CHILD;
            female = child.female();
            following = child.following();
        } else {
            return null;
        }
        int seed = npc.m_20148_().hashCode();
        CompoundTag bond = bond(npc, player, speaker, flag);
        // a fighter who loves them, sails with them or was fed the Love Kibble by them talks with them as with its own side, whatever flag they fly
        if ((speaker == SeaTalk.Speaker.PIRATE || speaker == SeaTalk.Speaker.MARINE)
            && (ally || bond.m_128471_(com.hexhaki.piece.family.KibbleRules.DEVOTED) || FamilyServer.stage(player, npc) > 0)) {
            flag = speaker == SeaTalk.Speaker.MARINE ? Faction.MARINE : Faction.PIRATE;
        }
        long day = day(player);
        boolean playerFemale = ProfileServer.of(player).gender().female();
        SeaTalk.Family family;
        String given;
        if (npc instanceof Child child) {
            given = child.given();
            String style = ProfileServer.of(player).style().display();
            family = new SeaTalk.Family(false, 0, false, false, -1.0, playerFemale, new SeaTalk.Kid(child.age(), child.lessons(),
                child.taught((int) day), child.parentFemale() ? "Mom" : "Dad", child.otherParent().isEmpty() ? "my other parent"
                    : child.otherParent(), style));
        } else {
            given = SeaNames.given(seed, female);
            family = new SeaTalk.Family(playerFemale != female, FamilyServer.stage(player, npc), FamilyServer.taken(npc, player),
                FamilyServer.playerTaken(player, npc), FamilyServer.expecting(player, npc, player.m_9236_().m_46467_()), playerFemale, null);
        }
        return new SeaTalk.Context(speaker, SeaTalk.Temper.of(speaker, seed), rank, female, given, seed, trade, flag,
            bond.m_128451_("Regard"), ally, following, bond.m_128451_("Chat") == (int) day, bond.m_128471_("Asked"), bond.m_128451_("Learned"),
            bond.m_128451_("News") == (int) day, bond.m_128451_("Kind") == (int) day, allies(player) < MOST_ALLIES, family,
            ProfileServer.of(player).standing(),
            ShipFamily.offered(player, npc, bond.m_128451_("Regard")) | Homefront.offered(player, npc));
    }

    /** What happened in the talk kept on the NPC: the trust's change, its name asked, a topic told, today's chat, news, kind word. */
    static void remember(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, SeaTalk.Choice choice, SeaTalk.Reply reply) {
        CompoundTag bond = bond(npc, player, c.speaker(), c.player());
        int day = (int) day(player);
        int before = bond.m_128451_("Regard");
        bond.m_128405_("Regard", SeaBonds.clamp(before + reply.regard()));
        if (reply.regard() < 0 && bond.m_128451_("Regard") <= SeaBonds.ENEMY) {
            bond.m_128405_(SORE, day); // the days are counted from the last cause for it
        }
        if (reply.regard() > 0 && npc instanceof com.hexhaki.piece.npc.Civilian) {
            Quests.post(player, com.hexhaki.piece.quest.Deed.CHAT, npc.m_20148_().toString(), 1); // a civilian warmed (the dailies)
        }
        if (before < SeaBonds.FRIEND && bond.m_128451_("Regard") >= SeaBonds.FRIEND && npc instanceof com.hexhaki.piece.npc.Civilian) {
            // A civilian befriended (once a crossing: a friend lost and won again counts again, its "different civilians" quests count each
            // civilian once)
            Quests.post(player, com.hexhaki.piece.quest.Deed.BEFRIEND, npc.m_20148_().toString(), 1);
        }
        switch (choice) {
            case WHO -> bond.m_128379_("Asked", true);
            case CHAT -> bond.m_128405_("Chat", day);
            case NEWS -> bond.m_128405_("News", day);
            case KIND_WORD -> bond.m_128405_("Kind", day);
            case JOKE, COMPLIMENT, DRINK, FLIRT -> bond.m_128405_("S" + choice.name(), day); // 4.3.2: once a day each (4.7.3: a flirt)
            default -> {
                int topic = choice.topic();
                if (topic >= 0) {
                    bond.m_128405_("Learned", bond.m_128451_("Learned") | 1 << topic);
                }
            }
        }
        talks(npc).m_128365_(player.m_20148_().toString(), bond);
    }

    /** 5.6.0: what townsfolk say to one wanted on their island (and talk no more). */
    static final String[] WANTED_LINES = {"Stay back! The Marines are looking for you!", "I don't want any trouble. Please, go.",
        "You're the one on the posters! Leave me be!", "Not now. Not with the Marines out there.", "Don't drag me into this."};

    /** What a townsperson says to one they bear a grudge (npc/SeaBonds.ENEMY), and talks no more that day. */
    static final String[] GRUDGE_LINES = {"I've nothing to say to you. Come back when I've cooled down.", "Not after what you did. Give it a few days.",
        "You've got some nerve. Leave me be for a while.", "No. I haven't forgotten. Ask me another day.", "Go on, walk. I'm still angry with you."};

    /** The day a grudge was last seen, on the bond: what the days since then mend is worked out as the player comes back. */
    private static final String SORE = "SoreDay";

    /** A townsperson's grudge against {@code player}, less what the days since it began have mended (npc/SeaBonds.mended). */
    private static void mends(ServerPlayer player, LivingEntity npc) {
        CompoundTag talks = talks(npc);
        String key = player.m_20148_().toString();
        if (!talks.m_128441_(key)) {
            return;
        }
        CompoundTag bond = talks.m_128469_(key);
        int regard = bond.m_128451_("Regard");
        if (regard > SeaBonds.ENEMY) {
            bond.m_128473_(SORE);
            return;
        }
        int today = (int) day(player);
        int mended = bond.m_128441_(SORE) ? SeaBonds.mended(regard, today - bond.m_128451_(SORE)) : regard;
        bond.m_128405_("Regard", mended);
        if (mended > SeaBonds.ENEMY) {
            bond.m_128473_(SORE);
        } else {
            bond.m_128405_(SORE, today);
        }
    }

    /** The things a partner or a child is given: anything to eat (a meal), flowers, a gem. */
    static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> FLOWERS =
        net.minecraft.tags.ItemTags.create(new net.minecraft.resources.ResourceLocation("minecraft", "flowers"));
    /** The gems a partner or a child is given. */
    static final java.util.Set<String> JEWELS = java.util.Set.of("minecraft:diamond", "minecraft:emerald", "minecraft:gold_ingot",
        "minecraft:amethyst_shard");
    /** What a gift does to the trust (once a day each). */
    static final int GIFT_REGARD = 6;

    /**
     * A right-click on one's partner or one's own child with something to give in hand: a meal (anything to eat), flowers or a gem. Once a
     * day each: taken from the hand, their trust up a little, a word of thanks, the family's quests told (FAMILY_GIFT "partner:meal",
     * "child:flowers", ...); true if it was a gift (the talk is not opened then).
     */
    static boolean gift(ServerPlayer player, LivingEntity npc) {
        net.minecraft.world.item.ItemStack held = player.m_21205_();
        if (held.m_41619_()) {
            return false;
        }
        if (JewelGifts.given(player, npc)) {
            return true; // one to wear: theirs to keep on
        }
        String id = String.valueOf(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(held.m_41720_()));
        String kind = held.m_41614_() ? "meal" : held.m_204117_(FLOWERS) ? "flowers" : JEWELS.contains(id) || held.m_41720_() instanceof com.hexhaki.piece.jewel.JewelItem ? "jewel" : null;
        if (kind == null) {
            return false;
        }
        boolean partner = !(npc instanceof Child) && FamilyServer.stage(player, npc) > 0;
        boolean child = npc instanceof Child c && c.parent().equals(player.m_20148_().toString());
        if (!partner && !child) {
            if (!kind.equals("meal") || !Hearts.fed(player, npc)) {
                return false;
            }
            // what a first date over a meal waits for (server/StolenKiss)
            if (!player.m_150110_().f_35937_) {
                held.m_41774_(1);
            }
            JewelGifts.hearts(npc, 5);
            return true;
        }
        CompoundTag bond = talks(npc).m_128441_(player.m_20148_().toString()) ? talks(npc).m_128469_(player.m_20148_().toString()) : null;
        if (bond == null) {
            return false; // never talked with yet: a talk first
        }
        int day = (int) day(player);
        String name = partner ? FamilyServer.name(npc) : ((Child) npc).given();
        // a gift makes up for a flirt with somebody else, and a meal is what a date over one waits for, whatever was given today
        String forgiven = partner ? Hearts.madeUp(player, npc) : "";
        if (!forgiven.isEmpty()) {
            Bubbles.say(npc, forgiven);
        }
        if (partner && kind.equals("meal") && Hearts.fed(player, npc) && bond.m_128441_("Gift") && bond.m_128451_("Gift") == day) {
            if (!player.m_150110_().f_35937_) {
                held.m_41774_(1);
            }
            return true;
        }
        if (bond.m_128451_("Gift") == day && bond.m_128441_("Gift") && !(partner && LongingServer.craves(player, npc, id))) {
            return true;
        }
        // (their favourite is twice the gift, and what they were just craving three times)
        int worth = partner ? LongingServer.given(player, npc, id) : 1;
        bond = partner ? talks(npc).m_128469_(player.m_20148_().toString()) : bond;
        bond.m_128405_("Gift", day);
        bond.m_128405_("Regard", SeaBonds.clamp(bond.m_128451_("Regard") + GIFT_REGARD * worth));
        talks(npc).m_128365_(player.m_20148_().toString(), bond);
        if (!player.m_150110_().f_35937_) {
            held.m_41774_(1);
        }
        LoveTunes.play(npc, LoveSounds.Tune.GIFT);
        Quests.post(player, com.hexhaki.piece.quest.Deed.FAMILY_GIFT, (partner ? "partner:" : "child:") + kind, 1);
        if (partner && bond.m_128451_("Regard") >= SeaBonds.MOST) {
            Quests.post(player, com.hexhaki.piece.quest.Deed.DEVOTED, npc.m_20148_().toString(), 1); // True Love
        }
        return true;
    }

    /** Its memory of {@code player} (a new one starts where its kind starts: npc/SeaBonds.start). */
    static CompoundTag bond(LivingEntity npc, ServerPlayer player, SeaTalk.Speaker speaker, Faction flag) {
        CompoundTag talks = talks(npc);
        String key = player.m_20148_().toString();
        if (!talks.m_128441_(key)) {
            CompoundTag fresh = new CompoundTag();
            fresh.m_128405_("Regard", SeaBonds.start(speaker, flag));
            fresh.m_128405_("Chat", -1);
            fresh.m_128405_("News", -1);
            fresh.m_128405_("Kind", -1);
            talks.m_128365_(key, fresh);
        }
        return talks.m_128469_(key);
    }

    static CompoundTag talks(LivingEntity npc) {
        CompoundTag data = npc.getPersistentData();
        if (!data.m_128441_(TALKS)) {
            data.m_128365_(TALKS, new CompoundTag());
        }
        return data.m_128469_(TALKS);
    }

    /** The day it is (the world's days, for "once a day"). */
    static long day(ServerPlayer player) {
        return player.m_9236_().m_46468_() / 24000L;
    }

    /** How many fighters sail with {@code player} near them. */
    static int allies(ServerPlayer player) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return 0;
        }
        String uuid = player.m_20148_().toString();
        return level.m_6443_(SeaFighter.class, player.m_20191_().m_82400_(ALLIES_RANGE), f -> f.m_6084_() && uuid.equals(f.leader())).size();
    }

    /** Whether {@code player} is in a talk now. */
    static boolean talking(ServerPlayer player) {
        Talking talking = TALKING.get(player.m_20148_());
        return talking != null && player.m_9236_().m_6815_(talking.npc()) instanceof LivingEntity npc && npc.m_6084_() && npc.m_20280_(player) <= REACH * REACH;
    }

    /** Whether a player is talking with {@code npc} now. */
    static boolean talksWith(LivingEntity npc) {
        if (!(npc.m_9236_() instanceof ServerLevel level)) {
            return false;
        }
        for (Map.Entry<UUID, Talking> one : TALKING.entrySet()) {
            ServerPlayer player = one.getValue().npc() == npc.m_19879_() ? Hearts.find(level, one.getKey()) : null;
            if (player != null && npc.m_20280_(player) <= REACH * REACH) {
                return true;
            }
        }
        return false;
    }

    /** Struck in the middle of a talk: it is over at once, there are other things to see to. */
    @SubscribeEvent
    public static void struck(net.minecraftforge.event.entity.living.LivingHurtEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getSource().m_7639_() instanceof LivingEntity foe && foe != player) {
            Talking talking = TALKING.get(player.m_20148_());
            if (talking != null) {
                DialogueServer.dropped(player);
                close(player, player.m_9236_().m_6815_(talking.npc()) instanceof LivingEntity npc ? npc : null);
            }
        }
    }

    /** A player left: their talk ends. */
    public static void forget(ServerPlayer player) {
        TALKING.remove(player.m_20148_());
    }

    @SubscribeEvent
    public static void loggedOut(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            forget(player);
        }
    }
}
