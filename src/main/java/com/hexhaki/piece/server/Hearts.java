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

import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.cosy.LoveSounds;
import com.hexhaki.piece.family.Longing;
import com.hexhaki.piece.family.Outing;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.SeaBonds;
import com.hexhaki.piece.npc.SeaFighter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A player's partner with a heart of their own (npc/HeartLines has the words). While the player stands about in peace near them they say
 * something sweet now and then, begin a talk (server/HeartServer), or come over and lean in for a kiss, which is only ever given if the player answers it (server/RomanceActs):
 * one not taken is no matter. They count the days and bring something every {@link #DAYS}. They see the player flirt with somebody else, and
 * give no kiss or hug until it is made up, by a gift or the three words. And they go on a date (family/Outing) once a day: they follow the
 * player to a place that suits it, and the two of them stay there a while.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Hearts {
    static final int EVERY = 10;
    /** How near the partner is to say or do anything of their own accord, and how far off they see the player flirt (blocks). */
    static final double NEAR = 10.0;
    static final double SEES = 20.0;
    /** The player at peace this long, and standing about this long, before they are come to (ticks). */
    static final int PEACE = 400;
    static final int STILL = 60;
    /** How often in ten it is a kiss rather than a word. */
    static final int KISSES = 5;
    /** Every so many days together something is given, and what a flirt with another costs. */
    public static final int DAYS = 10;
    static final int HURT = 10;
    static final String[] GIFTS = {"minecraft:cake", "minecraft:golden_apple", "minecraft:diamond", "minecraft:emerald", "minecraft:pumpkin_pie",
        "minecraft:golden_carrot", "minecraft:amethyst_shard", "minecraft:gold_ingot"};

    /** A date: its kind, when it was asked for, how far in it is (0: on the way), when its next word is due. */
    static final class Date {
        final Outing outing;
        final UUID with;
        final long asked;
        int beat;
        long next;
        boolean fed;

        Date(Outing outing, UUID with, long asked) {
            this.outing = outing;
            this.with = with;
            this.asked = asked;
            this.next = asked + Outing.REMIND;
        }
    }

    /** One player's peace and quiet, when their partner next does something of their own accord, and their date (null: none). */
    static final class Heart {
        long peaceFrom;
        long stillFrom;
        Vec3 at = Vec3.f_82478_;
        long next;
        Date date;
        /** When their partner was last anywhere near, and whether they are owed a welcome since. */
        long together = Long.MIN_VALUE / 2;
        boolean back;
        /** When their partner last called the player's name, out of sight of them ({@link Voice#calls}). */
        long called = Long.MIN_VALUE / 2;
    }

    private static final Map<UUID, Heart> HEARTS = WorldMemory.of(new HashMap<>());
    /** Those on a first date with a player who is not theirs yet (server/StolenKiss), and that player. */
    private static final Map<UUID, UUID> FIRST = WorldMemory.of(new HashMap<>());

    private Hearts() {
    }

    // ------------------------------------------------------------------------------------------------------ who, and what they say

    /** {@code player}'s partner, if they are about in the same world and within {@code reach}; else null. */
    static Mob partner(ServerPlayer player, double reach) {
        String id = FamilyServer.family(player).m_128461_("Partner");
        if (id.isEmpty() || !(player.m_9236_() instanceof ServerLevel level)) {
            return null;
        }
        try {
            return level.m_8791_(UUID.fromString(id)) instanceof Mob mob && mob.m_6084_() && mob.m_20280_(player) <= reach * reach
                && FamilyServer.stage(player, mob) > 0 ? mob : null;
        } catch (IllegalArgumentException broken) {
            return null;
        }
    }

    static void say(LivingEntity npc, ServerPlayer player, String word, long days) {
        NpcBarks.quiet(npc);
        Bubbles.say(npc, line(npc, player, word, days));
    }

    static String line(LivingEntity npc, ServerPlayer player, String word, long days) {
        return HeartLines.get().pick(word, RomanceActs.temper(npc).name(), npc.m_217043_().m_188503_(1 << 20), player.m_36316_().getName(), days);
    }

    /** Whether {@code npc} is free for it: awake, on their feet, neither fighting, running, talking nor in a kiss. */
    static boolean free(Mob npc, long now) {
        return !npc.m_5803_() && !npc.m_20159_() && !Bedtime.sits(npc) && !RomanceActs.holds(npc) && !ShipFamily.talking(npc, now) && !Wreck.wrecked(npc)
            && !(npc instanceof SeaFighter fighter && fighter.busy()) && !(npc instanceof Civilian civilian && civilian.running());
    }

    // ------------------------------------------------------------------------------------------------------ of their own accord

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.f_19797_ % EVERY != 0
            || !(player.m_9236_() instanceof ServerLevel level) || !player.m_6084_() || player.m_5833_()) {
            return;
        }
        try {
            long now = level.m_46467_();
            Heart heart = HEARTS.computeIfAbsent(player.m_20148_(), id -> fresh(player, now));
            if (player.f_20916_ > 0 || RomanceActs.busy(player) || Rage.grieving(player) || NikaAwakening.on(player)) {
                heart.peaceFrom = now;
            }
            Vec3 at = player.m_20182_();
            if (at.m_82557_(heart.at) > 0.04 && !Decks.onShip(player)) {
                heart.stillFrom = now;
            }
            heart.at = at;
            if (now % 40 < EVERY && partner(player, Longing.FAR) != null) {
                heart.back |= now - heart.together > Longing.AWAY;
                heart.together = now;
            }
            if (heart.date != null) {
                date(player, level, heart, now);
                return;
            }
            if (now % 40 >= EVERY || now - heart.peaceFrom < 60) {
                return;
            }
            Mob partner = partner(player, NEAR);
            boolean near = partner != null;
            if (!near) {
                partner = partner(player, Voice.ABOARD);
                partner = partner != null && Voice.shipmates(partner, player) ? partner : null;
            }
            if (partner == null || !free(partner, now) || SeaTalkServer.talking(player)) {
                return;
            }
            if (!near || !Voice.sees(partner, player)) {
                // out of sight they say nothing; with something on their mind they call the player's name, and say it once they see each other
                if (now >= heart.next && now - heart.called >= Voice.CALL_AGAIN && now - heart.peaceFrom >= PEACE && now - heart.stillFrom >= STILL
                    && !player.m_5803_() && !hurt(partner) && !hunted(player, level)) {
                    heart.called = now;
                    Voice.calls(partner, player);
                }
                if (near) {
                    LongingServer.grows(player, partner);
                }
                return;
            }
            if (heart.back && !hurt(partner) && !player.m_20159_() && !player.m_5803_() && !hunted(player, level)) {
                heart.back = false;
                heart.next = now + Longing.gap(LongingServer.need(player), player.m_217043_().m_188501_());
                LongingServer.welcomes(player, partner);
                return;
            }
            if (LongingServer.grows(player, partner)) {
                heart.next = Math.min(heart.next, now + Longing.gap(LongingServer.need(player), player.m_217043_().m_188501_()));
            }
            if (now - heart.peaceFrom < PEACE) {
                return;
            }
            if (counted(player, partner)) {
                heart.next = now + Longing.gap(0, 0.0);
                return;
            }
            if (now < heart.next || now - heart.stillFrom < STILL || player.m_6144_() || player.m_6117_() || hunted(player, level)) {
                return;
            }
            int need = LongingServer.need(player);
            heart.next = now + Longing.gap(need, player.m_217043_().m_188501_());
            if (hurt(partner)) {
                say(partner, player, "sulk", 0);
            } else if (!player.m_20159_() && !player.m_5803_() && Longing.asks(need, player.m_217043_().m_188501_())) {
                long time = Math.floorMod(level.m_46468_(), 24000L);
                LongingServer.asks(player, partner, time > 12_500L && time < 23_000L);
            } else if (player.m_217043_().m_188503_(10) < KISSES && !player.m_20159_()) {
                say(partner, player, "lean", 0);
                RomanceActs.own(player, partner);
            } else {
                glance(partner, player);
                if (player.m_217043_().m_188503_(4) == 0 || !HeartServer.begins(player, partner)) {
                    say(partner, player, "love", 0);
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a partner's own accord failed", failure);
            HEARTS.remove(player.m_20148_());
        }
    }

    private static Heart fresh(ServerPlayer player, long now) {
        Heart heart = new Heart();
        heart.peaceFrom = now;
        heart.stillFrom = now;
        heart.next = now + Longing.gap(LongingServer.need(player), player.m_217043_().m_188501_()) / 2;
        return heart;
    }

    static void glance(Mob npc, LivingEntity at) {
        npc.m_21563_().m_24960_(at, 30.0F, 30.0F);
    }

    /** Whether anything near means the player harm. */
    static boolean hunted(ServerPlayer player, ServerLevel level) {
        return !level.m_6443_(Mob.class, player.m_20191_().m_82400_(24.0), mob -> mob.m_6084_() && mob.m_5448_() == player).isEmpty();
    }

    // ------------------------------------------------------------------------------------------------------ the days they count

    /** The day {@code player} and {@code partner} are counted from: kept with the player's family ("Since", "Wed"), today where it never was. */
    static long since(ServerPlayer player, String key) {
        CompoundTag mine = FamilyServer.family(player);
        if (!mine.m_128441_(key)) {
            mine.m_128356_(key, SeaTalkServer.day(player));
        }
        return mine.m_128454_(key);
    }

    /**
     * Every {@link #DAYS} days together (married: since the wedding) they say so and give something, once; a player away on the day finds it
     * waiting. True if it is now.
     */
    static boolean counted(ServerPlayer player, Mob partner) {
        CompoundTag mine = FamilyServer.family(player);
        boolean wed = mine.m_128451_("Stage") == FamilyServer.MARRIED;
        long days = SeaTalkServer.day(player) - since(player, wed ? "Wed" : "Since");
        String counted = wed ? "WedCounted" : "SinceCounted";
        if (days / DAYS <= mine.m_128454_(counted)) {
            return false;
        }
        mine.m_128356_(counted, days / DAYS);
        glance(partner, player);
        say(partner, player, wed ? "wed" : "days", days);
        Item item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new ResourceLocation(GIFTS[player.m_217043_().m_188503_(GIFTS.length)]));
        if (item != null) {
            ItemStack stack = new ItemStack(item, 1);
            if (!player.m_150109_().m_36054_(stack)) {
                player.m_36176_(stack, false);
            }
        }
        LoveTunes.play(partner, LoveSounds.Tune.GIFT);
        regard(player, partner, 4);
        return true;
    }

    /** Their trust in {@code player} changed by {@code by}. */
    static void regard(ServerPlayer player, LivingEntity npc, int by) {
        CompoundTag talks = SeaTalkServer.talks(npc);
        String key = player.m_20148_().toString();
        if (talks.m_128441_(key)) {
            CompoundTag bond = talks.m_128469_(key);
            bond.m_128405_("Regard", SeaBonds.clamp(bond.m_128451_("Regard") + by));
            talks.m_128365_(key, bond);
        }
    }

    // ------------------------------------------------------------------------------------------------------ jealousy

    static final String CROSS = "HexPieceJealous";
    /** What they are cross over ("": a flirt with somebody else; {@link #OVER_WISH}: a child they wish for and were refused;
     * {@link #OVER_JEWELS}: every jewel they had from the player, borrowed). */
    private static final String CROSS_OVER = "HexPieceCrossOver";
    static final String OVER_WISH = "wish";
    static final String OVER_JEWELS = "jewels";

    /** Whether {@code partner} is still hurt by a flirt with somebody else. */
    static boolean hurt(LivingEntity partner) {
        return partner.getPersistentData().m_128471_(CROSS);
    }

    /** {@code partner} is cross with their player from now on, {@code over} something, until it is made up. */
    static void crosses(LivingEntity partner, String over) {
        partner.getPersistentData().m_128379_(CROSS, true);
        partner.getPersistentData().m_128359_(CROSS_OVER, over);
    }

    /** What they say while they are cross ({@code word}: "sulk", or "forgiven" once it is made up): of what they are cross over. */
    static String cross(LivingEntity partner, ServerPlayer player, String word) {
        String over = partner.getPersistentData().m_128461_(CROSS_OVER);
        return line(partner, player, OVER_WISH.equals(over) || OVER_JEWELS.equals(over) ? word + "_" + over : word, 0);
    }

    /** {@code player} flirted with {@code other}: their partner, near enough to see it, minds. */
    static void flirted(ServerPlayer player, LivingEntity other) {
        Mob partner = partner(player, SEES);
        if (partner == null || partner == other || partner.m_5803_() || !partner.m_142582_(player)) {
            return;
        }
        crosses(partner, "");
        regard(player, partner, -HURT);
        glance(partner, player);
        long now = partner.m_9236_().m_46467_();
        if (free(partner, now)) {
            RomanceActs.sulks(player, partner);
        }
        say(partner, player, "jealous", 0);
    }

    /** It is made up: what they say of it, or "" if there was nothing to make up. */
    static String madeUp(ServerPlayer player, LivingEntity partner) {
        if (!hurt(partner)) {
            return "";
        }
        String said = cross(partner, player, "forgiven");
        partner.getPersistentData().m_128473_(CROSS);
        partner.getPersistentData().m_128473_(CROSS_OVER);
        return said;
    }

    // ------------------------------------------------------------------------------------------------------ a date

    /** {@code player} asks {@code npc} on a date: what they say to it, and the date itself if it is one. */
    static String ask(ServerPlayer player, LivingEntity npc) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        long now = level.m_46467_();
        if (hurt(npc)) {
            return cross(npc, player, "sulk");
        }
        Heart heart = HEARTS.computeIfAbsent(player.m_20148_(), id -> fresh(player, now));
        CompoundTag mine = FamilyServer.family(player);
        long day = SeaTalkServer.day(player);
        if (heart.date == null && mine.m_128441_("Dated") && mine.m_128454_("Dated") == day) {
            return line(npc, player, "done", 0);
        }
        Outing outing = Outing.of(Decks.aboard(player) != null, Math.floorMod(level.m_46468_(), 24000L), level.m_46471_(), player.m_217043_().m_188503_(1 << 16));
        heart.date = new Date(outing, npc.m_20148_(), now);
        Say.to(player, Say.Look.LOVE, FamilyServer.name(npc), "follows \u00a77" + switch (outing) {
            case SEA -> "Stand still on deck.";
            case STARS, SUNSET -> "Find a spot under the open sky and stand still.";
            case RAIN -> "Go out in the rain and stand still.";
            case SHORE -> "Go down to the water and stand still.";
            case MEAL -> "Give them something to eat.";
        });
        return line(npc, player, outing.asked(), 0);
    }

    /**
     * {@code player} asks {@code npc}, who is nobody's, out for the first time: what they say to it, or "" when there is no going now (the player
     * has had a date today). It goes as any other date does, with words of its own, and ends in a question (server/StolenKiss).
     */
    static String first(ServerPlayer player, LivingEntity npc) {
        CompoundTag mine = FamilyServer.family(player);
        Heart heart = HEARTS.get(player.m_20148_());
        if (heart != null && heart.date != null || mine.m_128441_("Dated") && mine.m_128454_("Dated") == SeaTalkServer.day(player)) {
            return "";
        }
        FIRST.put(npc.m_20148_(), player.m_20148_());
        return ask(player, npc);
    }

    /** Whether {@code npc} is on a first date with {@code player}. */
    private static boolean first(LivingEntity npc, ServerPlayer player) {
        return !FIRST.isEmpty() && player.m_20148_().equals(FIRST.get(npc.m_20148_()));
    }

    /** One look at the date {@code heart} is on. */
    private static void date(ServerPlayer player, ServerLevel level, Heart heart, long now) {
        Date date = heart.date;
        long time = Math.floorMod(level.m_46468_(), 24000L);
        if (!(level.m_8791_(date.with) instanceof Mob partner) || !partner.m_6084_()
            || FamilyServer.stage(player, partner) == 0 && !first(partner, player)) {
            heart.date = null;
            FIRST.remove(date.with);
            return;
        }
        boolean first = first(partner, player);
        double off = Math.sqrt(partner.m_20280_(player));
        boolean trouble = player.f_20916_ > 0 || partner.f_20916_ > 0 || partner instanceof SeaFighter fighter && fighter.busy()
            || partner instanceof Civilian civilian && civilian.running();
        if (trouble || date.beat == 0 && (now - date.asked > Outing.FIND || date.outing.over(time, level.m_46471_())) || off > (date.beat == 0 ? 48.0 : Outing.LEFT)) {
            heart.date = null;
            FIRST.remove(date.with);
            RomanceActs.gesture(partner, Gesture.NONE, now);
            if (!trouble && first) {
                StolenKiss.says(partner, player, "first_broken");
            } else if (!trouble) {
                say(partner, player, "broken", 0);
            }
            return;
        }
        if (RomanceActs.holds(partner) || SeaTalkServer.talking(player)) {
            date.next = Math.max(date.next, now + 40);
            return;
        }
        if (date.beat == 0) {
            if (off <= Outing.NEAR && now - heart.stillFrom >= 20 && fits(date, player, level)) {
                date.beat = 1;
                date.next = now + 20;
            } else if (now >= date.next && off <= NEAR && now - heart.stillFrom >= 40) {
                date.next = now + Outing.REMIND;
                say(partner, player, date.outing.waits(), 0);
            }
            return;
        }
        if (now < date.next) {
            return;
        }
        if (date.beat <= Outing.BEATS) {
            if (date.outing == Outing.RAIN) {
                RomanceActs.gesture(partner, Gesture.DANCE, now);
            }
            if (first) {
                StolenKiss.says(partner, player, "first" + date.beat);
            } else {
                say(partner, player, date.outing.beat(date.beat), 0);
            }
            date.beat++;
            date.next = now + Outing.BEAT;
            return;
        }
        // its last word, the trust it brings, and a kiss to end it if the player wants one
        heart.date = null;
        heart.next = now + Longing.gap(LongingServer.need(player), player.m_217043_().m_188501_());
        RomanceActs.gesture(partner, Gesture.NONE, now);
        FamilyServer.family(player).m_128356_("Dated", SeaTalkServer.day(player));
        regard(player, partner, Outing.REGARD);
        if (first) {
            FIRST.remove(date.with);
            LoveTunes.play(partner, LoveSounds.Tune.GIFT);
            StolenKiss.wonders(player, partner);
            return;
        }
        LongingServer.eases(player, partner, Longing.DATED);
        say(partner, player, date.outing.ends(), 0);
        LoveTunes.play(partner, LoveSounds.Tune.GIFT);
        if (!player.m_20159_()) {
            RomanceActs.own(player, partner);
        }
    }

    private static boolean fits(Date date, ServerPlayer player, ServerLevel level) {
        BlockPos at = player.m_20183_();
        boolean sky = Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.m_123341_(), at.m_123343_()) <= at.m_123342_() + 1;
        return date.outing.fits(sky, date.outing == Outing.SHORE && water(level, at), Decks.aboard(player) != null, date.fed);
    }

    /** Whether there is water close by, no higher than the feet. */
    private static boolean water(ServerLevel level, BlockPos at) {
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                for (int y = 0; y >= -2; y--) {
                    if (level.m_6425_(new BlockPos(at.m_123341_() + x, at.m_123342_() + y, at.m_123343_() + z)).m_205070_(FluidTags.f_13131_)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** {@code npc} was given something to eat by {@code player}: what a date over a meal waits for; true if it was. */
    static boolean fed(ServerPlayer player, LivingEntity npc) {
        Heart heart = HEARTS.get(player.m_20148_());
        if (heart == null || heart.date == null || heart.date.outing != Outing.MEAL || heart.date.fed || !heart.date.with.equals(npc.m_20148_())) {
            return false;
        }
        heart.date.fed = true;
        heart.stillFrom = Math.min(heart.stillFrom, npc.m_9236_().m_46467_() - 20);
        return true;
    }

    /** The player of {@code id} in {@code level}, or null. */
    static ServerPlayer find(ServerLevel level, UUID id) {
        for (ServerPlayer player : level.m_6907_()) {
            if (player.m_20148_().equals(id)) {
                return player;
            }
        }
        return null;
    }

    /** The one {@code npc} is on a date with now, or null. */
    private static ServerPlayer dates(LivingEntity npc) {
        if (HEARTS.isEmpty() || !(npc.m_9236_() instanceof ServerLevel level)) {
            return null;
        }
        UUID first = FIRST.isEmpty() ? null : FIRST.get(npc.m_20148_());
        String id = first != null ? first.toString() : FamilyServer.partnerOf(npc);
        if (id.isEmpty()) {
            return null;
        }
        for (Map.Entry<UUID, Heart> one : HEARTS.entrySet()) {
            Date date = one.getValue().date;
            if (date != null && date.with.equals(npc.m_20148_()) && id.equals(one.getKey().toString())) {
                return find(level, one.getKey());
            }
        }
        return null;
    }

    /** The player {@code npc} is walking after on a date, or null (aboard a ship her own graph walks them there: fleet/DeckHome). */
    public static LivingEntity follows(LivingEntity npc) {
        ServerPlayer player = dates(npc);
        return player != null && npc.m_20280_(player) > 2.4 * 2.4 ? player : null;
    }

    /** Whether {@code npc} is on a date: they stay with the player, whatever else they do of a day. */
    public static boolean out(LivingEntity npc) {
        return dates(npc) != null;
    }

    /** Each tick of their brain: true while a date drives it (they follow, then stand and look where there is something to see). */
    public static boolean walks(Mob npc, ServerLevel level, long now) {
        ServerPlayer player = dates(npc);
        if (player == null || ShipFamily.talking(npc, now)) {
            return false;
        }
        Heart heart = HEARTS.get(player.m_20148_());
        double off = Math.sqrt(npc.m_20280_(player));
        if (off > 2.4) {
            npc.m_21563_().m_24960_(player, 30.0F, 30.0F);
            if (now % 5 == 0) {
                npc.m_21573_().m_26519_(player.m_20185_(), player.m_20186_(), player.m_20189_(), off > 8.0 ? 1.25 : 0.95);
            }
            return true;
        }
        npc.m_21573_().m_26573_();
        Date date = heart == null ? null : heart.date;
        boolean view = date != null && date.beat > 0 && now % 220 < 130;
        if (view && date.outing == Outing.STARS) {
            npc.m_21563_().m_24946_(npc.m_20185_() + 5.0, npc.m_20186_() + 9.0, npc.m_20189_() + 3.0);
        } else if (view && date.outing == Outing.SUNSET) {
            npc.m_21563_().m_24946_(npc.m_20185_() - 20.0, npc.m_20186_() + 3.0, npc.m_20189_());
        } else {
            npc.m_21563_().m_24960_(player, 30.0F, 30.0F);
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------------ coming, going

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        HEARTS.remove(event.getEntity().m_20148_());
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        HEARTS.clear();
    }
}
