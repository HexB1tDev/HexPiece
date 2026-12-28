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

import com.hexhaki.data.HakiData;
import com.hexhaki.piece.crew.CrewRules;
import com.hexhaki.piece.dance.DanceSong;
import com.hexhaki.piece.family.ShipLife;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.Decor;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.FloatingCrate;
import com.hexhaki.piece.fleet.Locker;
import com.hexhaki.piece.fleet.Orchard;
import com.hexhaki.piece.fleet.SeaTales;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CDecor;
import com.hexhaki.piece.npc.Acts;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.wanted.WantedRules;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * A ship's decorations used (fleet/Decor has what each is for and how often): checked and done here, shown on every client near her
 * (network/S2CDecor), its answer under the crosshair of the one who used it, never in the chat. What a piece gives each day is counted on
 * the piece itself (it goes with it to her next hull) and, twice over, on the player, so that setting it down anew gives nothing more.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class DecorServer {
    /** Kept with the player: until when each piece rests, and what they had of each today. */
    static final String DATA = "HexPieceDecor";
    /** The most of a day's gift one player has of all the pieces of its kind, in pieces. */
    static final int PIECES_A_DAY = 2;
    /** How far a piece's warmth and its noise reach (blocks), and how far the ring is thrown and the tackle reaches. */
    static final double CLOSE = 5.0;
    static final double RING_REACH = 28.0;
    static final double TACKLE_REACH = 24.0;
    /** How long nobody may have been hurt to be hauled in by one who is not of their crew (ticks). */
    static final int PEACE = 200;
    /** The flight of the ring out, and the haul back (ticks). */
    public static final int THROWN = 14;
    public static final int HAULED = 34;

    private record Later(long at, Runnable what) {
    }

    /** A music box playing: until when, and which song. */
    private record Tune(long until, int song) {
    }

    private static final List<Later> LATER = WorldMemory.of(new ArrayList<>());
    private static final Map<String, Tune> TUNES = WorldMemory.of(new HashMap<>());
    /** The server's ticks, counted here. */
    private static long ticked;
    private static final Set<UUID> HAULING = WorldMemory.of(new HashSet<>());

    private DecorServer() {
    }

    static void say(ServerPlayer p, String text) {
        PieceNetwork.sendTo(p, S2CDecor.words(text));
    }

    static CompoundTag data(ServerPlayer p) {
        CompoundTag all = p.getPersistentData();
        if (!all.m_128441_(DATA)) {
            all.m_128365_(DATA, new CompoundTag());
        }
        return all.m_128469_(DATA);
    }

    /** The decoration {@code id} at {@code socket} of hers used by {@code p}; {@code w}: its middle in the world. */
    static void use(ServerPlayer p, ServerLevel level, FleetShip ship, String socket, Decor what, double[] w) {
        long now = level.m_46467_();
        long day = SeaTalkServer.day(p);
        CompoundTag mine = data(p);
        String key = what.name();
        long rested = mine.m_128454_(key);
        // (a clock set back, or another world's: no rest is ever longer than its own)
        if (rested > now && rested - now <= what.rest) {
            if (what.rest > 100) {
                say(p, "Again in " + Decor.left(rested - now));
            }
            return;
        }
        int mark = ship.mark(socket);
        if (what.daily > 0) {
            int had = mine.m_128454_(key + "Day") == day ? mine.m_128451_(key + "Had") : 0;
            if (Decor.used(mark, day) >= (what == Decor.FERN ? 1 : what.daily) || had >= what.daily * PIECES_A_DAY) {
                say(p, what.spent());
                return;
            }
        }
        Done done = new Done();
        if (!run(p, level, ship, socket, what, w, day, now, mark, done)) {
            say(p, done.text);
            return;
        }
        mine.m_128356_(key, now + what.rest);
        if (what.daily > 0) {
            int had = mine.m_128454_(key + "Day") == day ? mine.m_128451_(key + "Had") : 0;
            mine.m_128356_(key + "Day", day);
            mine.m_128405_(key + "Had", had + 1);
            ship.mark(socket, Decor.mark(day, what == Decor.FERN ? Decor.watered(mark, day) : Decor.used(mark, day) + 1));
        }
        p.m_21011_(InteractionHand.MAIN_HAND, true);
        PieceNetwork.around(ship, new S2CDecor(ship.m_19879_(), socket, what.ordinal(), done.arg, p.m_19879_(), ""));
        if (!done.text.isEmpty()) {
            say(p, done.text);
        }
    }

    /** What came of it: what the clients show, and what it says. */
    private static final class Done {
        int arg;
        String text = "";

        boolean no(String why) {
            this.text = why;
            return false;
        }
    }

    private static boolean run(ServerPlayer p, ServerLevel level, FleetShip ship, String socket, Decor what, double[] w, long day, long now, int mark,
                               Done done) {
        switch (what) {
            case TEA -> tea(p, level, ship, w, day);
            case BREAD -> {
                if (!p.m_36391_(false)) {
                    return done.no("You couldn't eat another bite");
                }
                p.m_36324_().m_38707_(3, 0.6F);
            }
            case SNACK -> {
                if (!p.m_36391_(false)) {
                    return done.no("You couldn't eat another bite");
                }
                p.m_36324_().m_38707_(4, 0.6F);
            }
            case ORCHARD -> {
                return pick(p, level, ship, socket, mark, done);
            }
            case PANS -> pans(p, level, ship, now);
            case SPICE -> {
                data(p).m_128379_("Spiced", true);
                done.arg = p.m_217043_().m_188503_(4);
                done.text = "Your next meal will taste twice as good";
            }
            case HERBS -> {
                String[] fresh = {"carrot", "potato", "beetroot", "brown_mushroom"};
                Quests.give(p, "minecraft:" + fresh[p.m_217043_().m_188503_(fresh.length)], 2);
            }
            case FLOWERS -> Quests.give(p, flower(p), 1);
            case FERN -> {
                int days = Decor.watered(mark, day);
                if (days >= Decor.FERN_DAYS) {
                    Quests.give(p, "minecraft:glow_berries", 3);
                    Quests.give(p, "minecraft:experience_bottle", 2);
                    done.arg = 1;
                    done.text = "It has thrived. Something was hiding in the leaves!";
                } else {
                    done.text = "Watered " + days + (days == 1 ? " day" : " days") + " running of " + Decor.FERN_DAYS;
                }
            }
            case BONSAI -> {
                float most = HakiData.maxEnergy(p);
                HakiData.energy(p, Math.min(most, HakiData.energy(p) + most * 0.5F));
                done.text = "Calm. Haki energy restored";
            }
            case CLOCK -> {
                long time = level.m_46468_();
                done.arg = Decor.bells(time);
                done.text = "Day " + (time / 24000L + 1L) + " · " + Decor.hour(time);
            }
            case COMPASS -> done.text = bearing(p, level, ship);
            case SEXTANT -> done.text = uncharted(p, level);
            case SANDGLASS -> {
                for (ServerPlayer one : aboard(ship, level)) {
                    one.m_7292_(new MobEffectInstance(MobEffects.f_19598_, Decor.SAND, 0, true, false, true));
                }
                done.text = "Sixty seconds. Make them count!";
            }
            case JOURNALS -> done.text = SeaTales.get().page(p.m_217043_().m_188503_(1 << 20));
            case LETTER -> {
                Mob partner = Hearts.partner(p, 64.0);
                if (partner == null) {
                    return done.no("There's nobody close by to write to");
                }
                int close = p.m_19879_();
                later(60, () -> letter(level, close, partner));
            }
            case MUSIC, PIANO -> done.arg = music(p, level, ship, socket, now);
            case GLOBE -> done.text = island(p, level);
            case WEATHER -> {
                if (level.m_46472_() != Level.f_46428_ || !(level.m_6106_() instanceof net.minecraft.world.level.storage.ServerLevelData sky)) {
                    return done.no("No weather to read here");
                }
                done.text = Decor.forecast(level.m_46471_(), level.m_46470_(), sky.m_6537_(), sky.m_6531_());
            }
            case LOG -> done.text = Decor.knots(ship.motion.speed);
            case BELLOWS -> {
                if (!ship.stoked(now + Decor.STOKED)) {
                    return done.no("There's no stove aboard to feed");
                }
                done.text = "The fires roar!";
            }
            case PAINT -> {
                String dye = DYES[p.m_217043_().m_188503_(DYES.length)];
                Quests.give(p, "minecraft:" + dye + "_dye", 1);
                done.text = com.hexhaki.piece.fleet.Shipwright.materialName("minecraft:" + dye + "_dye", 1);
            }
            case HELMET -> {
                p.m_7292_(new MobEffectInstance(MobEffects.f_19608_, 3600, 0, true, false, true));
                done.text = "Three minutes of breath. Down you go!";
            }
            case COAT -> {
                String no = CrewServer.refusedAboard(p, ship, CrewRules.Right.SLEEP);
                if (no != null) {
                    return done.no(no);
                }
                Locker hung = ship.outfit(socket);
                if (hung == null) {
                    return done.no("");
                }
                return coat(p, ship, socket, hung, done);
            }
            case LINEN -> {
                boolean fire = p.m_6060_();
                List<MobEffect> bad = new ArrayList<>();
                for (MobEffectInstance e : p.m_21220_()) {
                    if (e.m_19544_().m_19483_() == net.minecraft.world.effect.MobEffectCategory.HARMFUL) {
                        bad.add(e.m_19544_());
                    }
                }
                if (bad.isEmpty() && !fire) {
                    return done.no("You're clean as a whistle already");
                }
                bad.forEach(p::m_21195_);
                p.m_20095_();
                done.text = "Fresh as a sea breeze";
            }
            case SEWING -> {
                return sew(p, done);
            }
            case RING -> {
                return ring(p, level, ship, w, done);
            }
            case BITTS -> {
                String no = CrewServer.refusedAboard(p, ship, CrewRules.Right.HELM);
                if (no != null) {
                    return done.no(no);
                }
                ship.toggleAnchor();
                done.text = ship.motion.anchored ? "Anchor dropped" : "Anchor weighed";
            }
            case NET -> {
                if (!level.m_6425_(BlockPos.m_274561_(ship.m_20185_(), ship.m_20186_() - 0.6, ship.m_20189_())).m_205070_(FluidTags.f_13131_) && !ship.m_20069_()) {
                    return done.no("There's no water under her");
                }
                int who = p.m_19879_();
                later(60, () -> {
                    if (level.m_6815_(who) instanceof ServerPlayer there && there.m_6084_()) {
                        int fish = 2 + there.m_217043_().m_188503_(3);
                        Quests.give(there, "minecraft:cod", fish);
                        Quests.give(there, "minecraft:salmon", 1 + there.m_217043_().m_188503_(2));
                        say(there, "A good haul!");
                    }
                });
            }
            case TACKLE -> {
                FloatingCrate near = null;
                for (FloatingCrate crate : level.m_45976_(FloatingCrate.class, ship.m_20191_().m_82400_(TACKLE_REACH))) {
                    if (!crate.m_213877_() && !crate.reeling() && crate.lets(p) && (near == null || crate.m_20280_(p) < near.m_20280_(p))) {
                        near = crate;
                    }
                }
                if (near == null) {
                    return done.no("No chest afloat near her");
                }
                near.reelTo(p);
                done.text = "Heave!";
            }
            case SAW -> {
                return saw(p, done);
            }
            case CREST -> {
                for (ServerPlayer one : aboard(ship, level)) {
                    one.m_7292_(new MobEffectInstance(MobEffects.f_19600_, 1200, 0, true, false, true));
                    one.m_7292_(new MobEffectInstance(MobEffects.f_19606_, 1200, 0, true, false, true));
                }
                for (Mob one : ShipFamily.people(ship, level)) {
                    if (free(one, now)) {
                        Hearts.glance(one, p);
                        ((Acts) one).act(Gesture.SALUTE, now);
                    }
                }
                done.text = "For the flag!";
            }
            default -> {
                // its client opens it (the spyglass, the chart, the logbook, the mirror)
            }
        }
        return true;
    }

    private static final String[] DYES = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue",
        "brown", "green", "red", "black"};

    /** One ripe fruit off a tree of hers, into the hand that picked it. */
    private static boolean pick(ServerPlayer p, ServerLevel level, FleetShip ship, String socket, int mark, Done done) {
        long time = level.m_46468_();
        String fruit = Orchard.fruit(ship.furniture.get(socket));
        if (fruit == null || Orchard.ripe(mark, time) == 0) {
            return done.no(Orchard.waits(mark, time));
        }
        int left = Orchard.pick(mark, time, 1);
        ship.mark(socket, left);
        Quests.give(p, "hexhaki:" + Orchard.item(fruit), 1);
        done.arg = 1;
        if (Orchard.ripe(left, time) == 0) {
            done.text = "The last one. " + Orchard.waits(left, time);
        }
        return true;
    }

    /** An island of the chart, as the globe stops at it: its name, how far it is and which way. */
    private static String island(ServerPlayer p, ServerLevel level) {
        List<Long> charted = level.m_46472_() == Level.f_46428_ ? IslandServer.charted(level) : List.of();
        if (charted.isEmpty()) {
            return "No island is on the chart yet";
        }
        long island = charted.get(p.m_217043_().m_188503_(charted.size()));
        double[] is = WantedServer.shape(level, island);
        if (is == null) {
            return IslandServer.name(level, island);
        }
        double dx = is[0] - p.m_20185_();
        double dz = is[1] - p.m_20189_();
        return IslandServer.name(level, island) + " · " + blocks(Math.max(0.0, Math.sqrt(dx * dx + dz * dz) - is[2])) + " " + Decor.way(dx, dz);
    }

    // ------------------------------------------------------------------------------------------------------ the people aboard

    /** The players aboard her now. */
    static List<ServerPlayer> aboard(FleetShip ship, ServerLevel level) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer one : level.m_6907_()) {
            if (one.m_6084_() && !one.m_5833_() && FurnitureServer.aboard(one, ship)) {
                out.add(one);
            }
        }
        return out;
    }

    /** Whether {@code mob} has nothing on its hands and mind, so that it can join in. */
    static boolean free(Mob mob, long now) {
        return mob instanceof Acts && !mob.m_5803_() && Hearts.free(mob, now) && !ShipFamily.talking(mob, now)
            && !(mob instanceof com.hexhaki.piece.npc.Child child && !child.age().walks());
    }

    /** {@code mob} says its line for {@code word} to {@code p}. */
    static void speak(Mob mob, ServerPlayer p, ShipLife.Word word) {
        String line = ShipFamily.line(mob, p, word);
        if (!line.isEmpty()) {
            NpcBarks.quiet(mob);
            Bubbles.say(mob, line);
        }
    }

    /** The partner glad of something shared with them: once a day of each kind they trust the player a little more; each time they miss them less. */
    static void shared(ServerPlayer p, Mob partner, String kind, int trust) {
        long day = SeaTalkServer.day(p);
        CompoundTag mine = data(p);
        LongingServer.eases(p, partner, com.hexhaki.piece.family.Longing.TALKED);
        if (!mine.m_128441_(kind) || mine.m_128454_(kind) != day) {
            mine.m_128356_(kind, day);
            Hearts.regard(p, partner, trust);
        }
    }

    private static void tea(ServerPlayer p, ServerLevel level, FleetShip ship, double[] w, long day) {
        for (ServerPlayer one : aboard(ship, level)) {
            if (one == p || one.m_20275_(w[0], w[1], w[2]) <= CLOSE * CLOSE) {
                one.m_36324_().m_38707_(2, 0.6F);
                one.m_7292_(new MobEffectInstance(MobEffects.f_19605_, 200, 0, true, false, true));
            }
        }
        Mob partner = Hearts.partner(p, CLOSE + 1.0);
        int who = p.m_19879_();
        if (partner != null && free(partner, level.m_46467_())) {
            later(50, () -> {
                if (partner.m_6084_() && level.m_6815_(who) instanceof ServerPlayer there) {
                    Hearts.glance(partner, there);
                    speak(partner, there, ShipLife.Word.TEA);
                    shared(there, partner, "SharedTea", 2);
                }
            });
        }
    }

    private static void pans(ServerPlayer p, ServerLevel level, FleetShip ship, long now) {
        List<Mob> people = new ArrayList<>();
        for (Mob one : ShipFamily.people(ship, level)) {
            if (free(one, now) && Decks.called(ship, one, p.m_20185_(), p.m_20186_(), p.m_20189_(), level)) {
                people.add(one);
            }
        }
        if (!people.isEmpty()) {
            Mob one = people.get(p.m_217043_().m_188503_(people.size()));
            later(24, () -> {
                if (one.m_6084_() && p.m_6084_()) {
                    speak(one, p, ShipLife.Word.DINNER);
                }
            });
        }
    }

    private static void letter(ServerLevel level, int who, Mob partner) {
        if (level.m_6815_(who) instanceof ServerPlayer there && partner.m_6084_()) {
            if (free(partner, level.m_46467_())) {
                Hearts.glance(partner, there);
                ((Acts) partner).act(Gesture.KISSED, level.m_46467_());
            }
            speak(partner, there, ShipLife.Word.LETTER);
            shared(there, partner, "SharedLetter", 3);
        }
    }

    /** The music box: which song it plays now, or below 0 as it is shut. */
    private static int music(ServerPlayer p, ServerLevel level, FleetShip ship, String socket, long now) {
        String box = ship.m_20148_() + socket;
        Tune on = TUNES.remove(box);
        if (on != null && on.until > now && on.until - now < 20000L) {
            return -1;
        }
        int song = p.m_217043_().m_188503_(DanceSong.values().length);
        TUNES.put(box, new Tune(now + DanceSong.byOrdinal(song).ticks(), song));
        for (Mob one : ShipFamily.people(ship, level)) {
            if (one.m_20280_(p) <= 12.0 * 12.0 && free(one, now)) {
                ((Acts) one).act(Gesture.EASE, now);
            }
        }
        Mob partner = Hearts.partner(p, 12.0);
        if (partner != null && free(partner, now)) {
            int who = p.m_19879_();
            later(50, () -> {
                if (partner.m_6084_() && level.m_6815_(who) instanceof ServerPlayer there) {
                    Hearts.glance(partner, there);
                    speak(partner, there, ShipLife.Word.TUNE);
                    shared(there, partner, "SharedTune", 1);
                }
            });
        }
        return song;
    }

    // ------------------------------------------------------------------------------------------------------ the way

    /** Which way she heads, and which way home is. */
    static String bearing(ServerPlayer p, ServerLevel level, FleetShip ship) {
        String heading = "Heading " + Decor.heading(ship.yawDegrees());
        BlockPos home = p.m_8961_();
        if (home == null || p.m_8963_() != level.m_46472_()) {
            return heading;
        }
        double dx = home.m_123341_() + 0.5 - p.m_20185_();
        double dz = home.m_123343_() + 0.5 - p.m_20189_();
        return heading + " · your bed is " + blocks(Math.sqrt(dx * dx + dz * dz)) + " " + Decor.way(dx, dz);
    }

    static String blocks(double far) {
        return String.format(Locale.ROOT, "%,d blocks", Math.round(far));
    }

    /** The nearest island that is on nobody's chart yet, and the way to it. */
    static String uncharted(ServerPlayer p, ServerLevel level) {
        if (level.m_46472_() != Level.f_46428_) {
            return "No sea to sail here";
        }
        int[] here = WantedRules.cell(WantedRules.island(p.m_20185_(), p.m_20189_()));
        Set<Long> known = new HashSet<>(IslandServer.charted(level));
        double best = Double.MAX_VALUE;
        String way = null;
        for (int i = -3; i <= 3; i++) {
            for (int j = -3; j <= 3; j++) {
                long island = (long) (here[0] + i) << 32 ^ (here[1] + j) & 0xFFFFFFFFL;
                double[] is = known.contains(island) ? null : WantedServer.shape(level, island);
                if (is == null) {
                    continue;
                }
                double dx = is[0] - p.m_20185_();
                double dz = is[1] - p.m_20189_();
                double far = Math.max(0.0, Math.sqrt(dx * dx + dz * dz) - is[2]);
                if (far < best) {
                    best = far;
                    way = Decor.way(dx, dz);
                }
            }
        }
        return way == null ? "Every island near here is on the chart" : "An uncharted island: " + blocks(best) + " " + way;
    }

    /** Whether {@code p} sits on the mat one gathers oneself on: Haki energy comes back sooner (server/EnergyServer). */
    static double calm(ServerPlayer p) {
        return p.m_20202_() instanceof FleetShip ship && Decor.MAT.equals(ship.furniture.get(ship.seatSocket(p))) ? Decor.CALM : 1.0;
    }

    // ------------------------------------------------------------------------------------------------------ things

    /** A flower: now and then the one the partner loves best. */
    private static String flower(ServerPlayer p) {
        Mob partner = Hearts.partner(p, 256.0);
        if (partner != null && p.m_217043_().m_188503_(3) == 0) {
            String loved = com.hexhaki.piece.npc.Like.FLOWER.item(LongingServer.seed(partner));
            if (!loved.isEmpty()) {
                return loved;
            }
        }
        String[] any = {"poppy", "allium", "red_tulip", "white_tulip", "oxeye_daisy", "cornflower", "blue_orchid", "lily_of_the_valley"};
        return "minecraft:" + any[p.m_217043_().m_188503_(any.length)];
    }

    private static final EquipmentSlot[] WORN = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    /** What {@code p} wears changed for what hangs there, piece for piece (a cursed one stays on). */
    private static boolean coat(ServerPlayer p, FleetShip ship, String socket, Locker hung, Done done) {
        boolean any = false;
        boolean left = false;
        for (int i = 0; i < WORN.length; i++) {
            ItemStack on = p.m_6844_(WORN[i]);
            ItemStack there = hung.m_8020_(i);
            if (!(on.m_41619_() && there.m_41619_()) && !EnchantmentHelper.m_44920_(on)) {
                ItemStack mine = on.m_41777_();
                p.m_8061_(WORN[i], there.m_41777_());
                hung.m_6836_(i, mine);
                any = true;
            }
            left |= !hung.m_8020_(i).m_41619_();
        }
        ship.mark(socket, left ? 1 : 0);
        return any || done.no("Nothing to hang up, nothing to put on");
    }

    /** The most worn piece of armour {@code p} wears mended by a quarter, for a string. */
    private static boolean sew(ServerPlayer p, Done done) {
        ItemStack worst = ItemStack.f_41583_;
        double wear = 0.0;
        for (EquipmentSlot slot : WORN) {
            ItemStack on = p.m_6844_(slot);
            double w = on.m_41763_() && on.m_41776_() > 0 ? (double) on.m_41773_() / on.m_41776_() : 0.0;
            if (w > wear) {
                wear = w;
                worst = on;
            }
        }
        if (worst.m_41619_()) {
            return done.no("Nothing you wear needs mending");
        }
        Item string = ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft", "string"));
        if (!p.m_150110_().f_35937_) {
            ItemStack thread = find(p, string);
            if (thread == null) {
                return done.no("It takes a string to mend with");
            }
            thread.m_41774_(1);
        }
        worst.m_41721_(Math.max(0, worst.m_41773_() - Math.max(1, worst.m_41776_() / 4)));
        done.text = worst.m_41786_().getString() + " mended to " + Math.round(100.0 * (worst.m_41776_() - worst.m_41773_()) / worst.m_41776_()) + "%";
        return true;
    }

    private static ItemStack find(ServerPlayer p, Item item) {
        for (int i = 0; i < p.m_150109_().m_6643_(); i++) {
            ItemStack stack = p.m_150109_().m_8020_(i);
            if (!stack.m_41619_() && stack.m_150930_(item)) {
                return stack;
            }
        }
        return null;
    }

    /** The planks a log of {@code path} is sawn into ("stripped_oak_log": "oak_planks"), or null if it is no log. */
    static String planks(String path) {
        String wood = path.startsWith("stripped_") ? path.substring(9) : path;
        for (String end : new String[] {"_log", "_wood", "_stem", "_hyphae"}) {
            if (wood.endsWith(end) && wood.length() > end.length()) {
                return wood.substring(0, wood.length() - end.length()) + "_planks";
            }
        }
        return null;
    }

    private static boolean saw(ServerPlayer p, Done done) {
        for (int i = 0; i < p.m_150109_().m_6643_(); i++) {
            ItemStack stack = p.m_150109_().m_8020_(i);
            ResourceLocation id = stack.m_41619_() ? null : ForgeRegistries.ITEMS.getKey(stack.m_41720_());
            String planks = id == null ? null : planks(id.m_135815_());
            Item sawn = planks == null ? null : ForgeRegistries.ITEMS.getValue(new ResourceLocation(id.m_135827_(), planks));
            if (sawn == null || new ItemStack(sawn).m_41619_()) {
                continue; // (no log, or one of another mod's with no planks of that name)
            }
            stack.m_41774_(1);
            Quests.give(p, id.m_135827_() + ":" + planks, 6);
            return true;
        }
        return done.no("You've no logs to saw");
    }

    // ------------------------------------------------------------------------------------------------------ the ring

    /** Whether {@code p} may haul {@code one} out of the sea: their own people, their crew, and any other player nobody is fighting. */
    private static boolean hauls(ServerPlayer p, FleetShip ship, LivingEntity one) {
        if (one == p || !one.m_6084_() || !one.m_20069_() || one.m_20159_() || HAULING.contains(one.m_20148_()) || Decks.aboard(one) != null
            || com.hexhaki.piece.boss.BossGuard.immovable(one)) {
            return false;
        }
        if (one instanceof ServerPlayer other) {
            return !other.m_5833_() && (CrewServer.mates(p, other) || other.f_19797_ - other.m_21213_() > PEACE && p.f_19797_ - p.m_21213_() > PEACE);
        }
        return one instanceof Mob mob && (Hearts.partner(p, RING_REACH * 2.0) == mob || ShipFamily.livesAboard(mob, ship)
            || mob instanceof com.hexhaki.piece.npc.Child child && child.parent().equals(p.m_20148_().toString()));
    }

    private static boolean ring(ServerPlayer p, ServerLevel level, FleetShip ship, double[] w, Done done) {
        LivingEntity to = null;
        for (LivingEntity one : level.m_45976_(LivingEntity.class, ship.m_20191_().m_82400_(RING_REACH))) {
            if (hauls(p, ship, one) && one.m_20275_(w[0], w[1], w[2]) <= RING_REACH * RING_REACH * 1.7 && (to == null || one.m_20280_(p) < to.m_20280_(p))) {
                to = one;
            }
        }
        if (to == null) {
            return done.no("Nobody's overboard");
        }
        LivingEntity swimmer = to;
        done.arg = swimmer.m_19879_();
        HAULING.add(swimmer.m_20148_());
        // where they are set down: beside the one who threw it, on her deck (it moves with her)
        double[] mine = new double[3];
        for (int i = 1; i <= HAULED; i++) {
            int step = i;
            later(THROWN + i, () -> {
                if (!swimmer.m_6084_() || !ship.m_6084_() || swimmer.m_9236_() != level || !p.m_6084_() || p.m_9236_() != level || Decks.aboard(p) != ship) {
                    HAULING.remove(swimmer.m_20148_());
                    return;
                }
                if (!HAULING.contains(swimmer.m_20148_())) {
                    return;
                }
                mine[0] = p.m_20185_();
                mine[1] = p.m_20186_();
                mine[2] = p.m_20189_();
                double part = 1.0 / (HAULED - step + 1.0);
                double x = swimmer.m_20185_() + (mine[0] - swimmer.m_20185_()) * part;
                double z = swimmer.m_20189_() + (mine[2] - swimmer.m_20189_()) * part;
                // up over the rail before it is reached
                double over = mine[1] + 1.4 * Math.sin(Math.PI * step / HAULED);
                double y = swimmer.m_20186_() + (over - swimmer.m_20186_()) * Math.min(1.0, 2.0 * part + 0.08);
                if (step == HAULED) {
                    y = mine[1] + 0.05;
                    HAULING.remove(swimmer.m_20148_());
                    if (swimmer instanceof Mob mob && (mob instanceof Acts)) {
                        speak(mob, p, ShipLife.Word.RESCUED);
                    }
                }
                if (swimmer instanceof ServerPlayer && step < HAULED) {
                    // a player is pulled along by their own game, smoothly; only the last step sets them down
                    swimmer.m_20334_(x - swimmer.m_20185_(), y - swimmer.m_20186_(), z - swimmer.m_20189_());
                    swimmer.f_19864_ = true;
                } else {
                    swimmer.m_6021_(x, y, z);
                    swimmer.m_20334_(0.0, 0.0, 0.0);
                }
                swimmer.f_19789_ = 0.0F;
            });
        }
        done.text = "Hold on!";
        return true;
    }

    // ------------------------------------------------------------------------------------------------------ later

    private static void later(int ticks, Runnable what) {
        LATER.add(new Later(ticked + ticks, what));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        long now = ++ticked;
        List<Runnable> due = new ArrayList<>();
        for (Iterator<Later> it = LATER.iterator(); it.hasNext();) {
            Later one = it.next();
            if (one.at <= now) {
                it.remove();
                due.add(one.what);
            }
        }
        due.forEach(Runnable::run);
    }

    /** The spiced meal: it gives as much again. */
    @SubscribeEvent
    public static void eaten(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !data(p).m_128471_("Spiced")) {
            return;
        }
        net.minecraft.world.food.FoodProperties food = event.getItem().getFoodProperties(p);
        if (food != null && food.m_38744_() > 0) {
            data(p).m_128473_("Spiced");
            p.m_36324_().m_38707_(Math.max(1, food.m_38744_()), food.m_38745_());
        }
    }
}
