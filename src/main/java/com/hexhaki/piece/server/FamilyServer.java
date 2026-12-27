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

import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.family.Pregnancy;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CBelly;
import com.hexhaki.piece.network.S2CScene;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaNames;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A player's family, the server's half (HexGhoul's Pregnancies and Romance made HexPiece's). Each is kept on whoever it belongs to, so it
 * goes where they go:
 * <ul>
 *   <li>a couple, a player and a townsperson or a fighter of their side, a man and a woman (npc/SeaTalk: courted, then married): on the
 *   player ({@code Family} in their HexPiece data: the partner's UUID, name, whether a woman, the stage) and on the NPC
 *   ({@link #COUPLE}: the player's UUID and name, the stage), who never goes away any more;</li>
 *   <li>a pregnancy, on the mother ({@link #CARRYING}: the tick she conceived the night they spent together, the father, the alerts
 *   given), a player or an NPC; a father who plays keeps when she conceived ({@code Expecting}) to be told as her time goes on.</li>
 * </ul>
 * Two Minecraft days on (family/Pregnancy.TERM), wherever she is, the birth: a child (npc/Child) beside her, a daughter or a son, named,
 * that follows its parent who plays; the parents are shown it (S2CScene). Every client that sees her draws her belly (S2CBelly).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class FamilyServer {
    /** On an NPC: its partner who plays. On the mother: her pregnancy. On a player (in their HexPiece data): their family. */
    static final String COUPLE = "HexPieceFamily";
    static final String CARRYING = "HexPieceCarrying";
    static final String FAMILY = "Family";
    /** Courting, married. */
    public static final int PARTNER = 1;
    public static final int MARRIED = 2;
    /** How far a parent is shown the birth (blocks). */
    static final double SHOWN = 96.0;

    private FamilyServer() {
    }

    // ------------------------------------------------------------------------------------------------------ who is whose

    /** {@code player}'s family (their partner, the stage, a child expected by their partner). */
    static CompoundTag family(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        if (!root.m_128441_(FAMILY)) {
            CompoundTag fresh = new CompoundTag();
            fresh.m_128356_("Expecting", -1L);
            root.m_128365_(FAMILY, fresh);
        }
        return root.m_128469_(FAMILY);
    }

    /** {@code npc}'s partner who plays. */
    public static CompoundTag couple(LivingEntity npc) {
        CompoundTag data = npc.getPersistentData();
        if (!data.m_128441_(COUPLE)) {
            data.m_128365_(COUPLE, new CompoundTag());
        }
        return data.m_128469_(COUPLE);
    }

    /** The id of the player who is {@code npc}'s partner ("" none); nothing is written into it to find out. */
    public static String partnerOf(LivingEntity npc) {
        CompoundTag data = npc.getPersistentData();
        return data.m_128441_(COUPLE) ? data.m_128469_(COUPLE).m_128461_("Partner") : "";
    }

    /** The name of the player {@code npc} is married to ("" none). */
    public static String spouse(LivingEntity npc) {
        CompoundTag data = npc.getPersistentData();
        CompoundTag theirs = data.m_128441_(COUPLE) ? data.m_128469_(COUPLE) : null;
        return theirs != null && theirs.m_128451_("Stage") == MARRIED ? theirs.m_128461_("PartnerName") : "";
    }

    /** Whether {@code npc} is a woman (both sides know their looks). */
    public static boolean female(LivingEntity npc) {
        return npc instanceof Civilian civilian ? civilian.female() : npc instanceof SeaFighter fighter && fighter.female();
    }

    static String name(LivingEntity npc) {
        int seed = npc.m_20148_().hashCode();
        return SeaNames.given(seed, female(npc));
    }

    /** Where {@code player} and {@code npc} are as a couple: 0 nothing, {@link #PARTNER}, {@link #MARRIED}. */
    public static int stage(ServerPlayer player, LivingEntity npc) {
        CompoundTag mine = family(player);
        CompoundTag theirs = couple(npc);
        if (!npc.m_20148_().toString().equals(mine.m_128461_("Partner")) || !player.m_20148_().toString().equals(theirs.m_128461_("Partner"))) {
            return 0;
        }
        return Math.min(mine.m_128451_("Stage"), theirs.m_128451_("Stage"));
    }

    /** True if {@code npc} is someone else's. */
    public static boolean taken(LivingEntity npc, ServerPlayer player) {
        String partner = couple(npc).m_128461_("Partner");
        return !partner.isEmpty() && !partner.equals(player.m_20148_().toString());
    }

    /** True if {@code player} is someone else's (not {@code npc}'s). */
    public static boolean playerTaken(ServerPlayer player, LivingEntity npc) {
        String partner = family(player).m_128461_("Partner");
        return !partner.isEmpty() && !partner.equals(npc.m_20148_().toString());
    }

    /** The island {@code player}'s family lives on (where they wed), or null while they are not married. */
    public static Long homeIsland(ServerPlayer player) {
        CompoundTag mine = family(player);
        return mine.m_128451_("Stage") == MARRIED && mine.m_128441_("HomeIsland") ? mine.m_128454_("HomeIsland") : null;
    }

    /**
     * {@code player} and {@code npc} now at {@code stage}; it stays in the world from now on. Never with another player's partner or spouse
     * (7.1.8: false, and nothing changes): the one place a couple is written, so no path can take one from another player.
     */
    public static boolean join(ServerPlayer player, LivingEntity npc, int stage) {
        if (taken(npc, player)) {
            return false;
        }
        CompoundTag mine = family(player);
        if (!npc.m_20148_().toString().equals(mine.m_128461_("Partner"))) {
            WishServer.forget(player);
        }
        mine.m_128359_("Partner", npc.m_20148_().toString());
        mine.m_128359_("PartnerName", name(npc));
        mine.m_128405_("Stage", stage);
        mine.m_128356_(stage == MARRIED ? "Wed" : "Since", SeaTalkServer.day(player)); // the days are counted from here (server/Hearts)
        mine.m_128356_(stage == MARRIED ? "WedCounted" : "SinceCounted", 0L);
        CompoundTag theirs = couple(npc);
        theirs.m_128359_("Partner", player.m_20148_().toString());
        theirs.m_128359_("PartnerName", player.m_36316_().getName());
        theirs.m_128405_("Stage", stage);
        npc.getPersistentData().m_128379_("HexPieceStays", true);
        if (npc instanceof com.hexhaki.piece.npc.Wed one) {
            one.wed(spouse(npc));
        }
        if (stage == MARRIED) {
            // the family's island (where they wed): "Safe Haven" asks for the heat there to cool
            mine.m_128356_("HomeIsland", com.hexhaki.piece.wanted.WantedRules.island(npc.m_20185_(), npc.m_20189_()));
        }
        // the Progression list: courting and marriage (each quest pays once, ever: a divorce and a new marriage never again)
        Quests.post(player, stage == MARRIED ? com.hexhaki.piece.quest.Deed.MARRY : com.hexhaki.piece.quest.Deed.DATE,
            npc.m_20148_().toString(), 1);
        if (stage == MARRIED) {
            Say.to(player, Say.Look.FAMILY, "Married", name(npc) + ", for good");
        } else {
            Say.to(player, Say.Look.LOVE, "Together", name(npc) + " said yes");
        }
        return true;
    }

    /**
     * 7.1.8: a couple from before no one could be won away from another player: {@code player}'s family still names {@code npc}, who is
     * another player's now. Theirs is over, and they are free to love again.
     */
    static void settle(ServerPlayer player, LivingEntity npc) {
        if (taken(npc, player) && npc.m_20148_().toString().equals(family(player).m_128461_("Partner"))) {
            ProfileServer.root(player).m_128473_(FAMILY);
        }
    }

    // ------------------------------------------------------------------------------------------------------ carrying

    /** Her pregnancy (a player's or an NPC's), or null. */
    static CompoundTag carrying(LivingEntity mother) {
        CompoundTag data = mother instanceof ServerPlayer player ? ProfileServer.root(player) : mother.getPersistentData();
        return data.m_128441_(CARRYING) ? data.m_128469_(CARRYING) : null;
    }

    static void carried(LivingEntity mother, CompoundTag pregnancy) {
        CompoundTag data = mother instanceof ServerPlayer player ? ProfileServer.root(player) : mother.getPersistentData();
        if (pregnancy == null) {
            data.m_128473_(CARRYING);
        } else {
            data.m_128365_(CARRYING, pregnancy);
        }
    }

    /**
     * The day's own clock kept up with: a night slept through moves the time of day, not the game's, so what {@code of} counts from
     * ({@code since}: game ticks) is set back by as much. True if it was. (Looked at once a second, and again after any time away.)
     */
    public static boolean keep(CompoundTag of, String since, ServerLevel level, long now) {
        long day = level.m_46468_();
        long slept = of.m_128441_("SeenDay") ? Pregnancy.slept(now - of.m_128454_("SeenAt"), day - of.m_128454_("SeenDay")) : 0L;
        of.m_128356_("SeenAt", now);
        of.m_128356_("SeenDay", day);
        if (slept > 0L) {
            of.m_128356_(since, of.m_128454_(since) - slept);
        }
        return slept > 0L;
    }

    /** How far along {@code mother} is (0..1), or -1 if she is not carrying. */
    public static double progress(LivingEntity mother, long now) {
        CompoundTag c = carrying(mother);
        return c == null ? -1.0 : Pregnancy.progress(c.m_128454_("Conceived"), now);
    }

    /** How far along the mother of {@code player} and {@code npc} is (the woman of the two), or -1. */
    public static double expecting(ServerPlayer player, LivingEntity npc, long now) {
        boolean she = ProfileServer.of(player).gender().female();
        return progress(she ? player : npc, now);
    }

    /** Whether {@code player} and {@code npc} can wish for a baby now: married, a man and a woman, none on the way. */
    static boolean canExpect(ServerPlayer player, LivingEntity npc) {
        if (npc == null || stage(player, npc) != MARRIED) {
            return false;
        }
        boolean she = ProfileServer.of(player).gender().female();
        CompoundTag mine = family(player);
        return she != female(npc) && carrying(she ? player : npc) == null && !(mine.m_128441_("Expecting") && mine.m_128454_("Expecting") != -1L);
    }

    /** {@code player} and {@code npc} have wished for a baby (server/CosyServer): the light goes out, and the woman of the two is expecting. */
    static void expects(ServerPlayer player, LivingEntity npc) {
        long now = player.m_9236_().m_46467_();
        boolean she = ProfileServer.of(player).gender().female();
        LivingEntity mother = she ? player : npc;
        PieceNetwork.sendTo(player, new S2CScene(S2CScene.NIGHT, player.m_9236_() instanceof ServerLevel level && RestServer.day(level) ? "A while later..." : "Later that night...",
            "Two under one blanket, and one big wish."));
        WishServer.done(player);
        if (carrying(mother) != null) {
            return;
        }
        CompoundTag pregnancy = new CompoundTag();
        pregnancy.m_128356_("Conceived", now);
        pregnancy.m_128359_("Father", she ? "npc:" + npc.m_20148_() : "player:" + player.m_20148_());
        pregnancy.m_128359_("FatherName", she ? name(npc) : player.m_36316_().getName());
        pregnancy.m_128359_("MotherName", she ? player.m_36316_().getName() : name(npc));
        pregnancy.m_128405_("Alerted", 0);
        carried(mother, pregnancy);
        if (!she) {
            CompoundTag mine = family(player);
            mine.m_128356_("Expecting", now);
            mine.m_128405_("Alerted", 0);
        }
        PieceNetwork.around(mother, new S2CBelly(mother.m_20148_(), now));
    }

    // ------------------------------------------------------------------------------------------------------ as time goes on

    @SubscribeEvent
    public static void familyTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        long now = level.m_46467_();
        if (now % 20 != 0) {
            return;
        }
        // she carries: what she feels, her belly told around her now and then, the birth
        CompoundTag c = carrying(player);
        if (c != null) {
            boolean slept = keep(c, "Conceived", level, now);
            long conceived = c.m_128454_("Conceived");
            int alerted = alert(c.m_128451_("Alerted"), Pregnancy.progress(conceived, now), i -> Say.to(player, Say.Look.FAMILY, "",
                Pregnancy.felt(i)));
            c.m_128405_("Alerted", alerted);
            if (slept || now % 200 == 0) {
                PieceNetwork.around(player, new S2CBelly(player.m_20148_(), conceived));
            }
            if (Pregnancy.due(conceived, now) && player.m_6084_()) {
                birth(level, player, c);
            }
        }
        // his partner carries: he is told as her time goes on; at her time, that the child is born
        CompoundTag mine = family(player);
        boolean waits = mine.m_128441_("Expecting") && mine.m_128454_("Expecting") != -1L;
        if (waits) {
            keep(mine, "Expecting", level, now);
            long expecting = mine.m_128454_("Expecting");
            String partner = mine.m_128461_("PartnerName");
            // she says so herself, once he stands by her: told late, only the last of it
            int told = mine.m_128451_("Alerted");
            int all = alert(told, Pregnancy.progress(expecting, now), i -> {
            });
            net.minecraft.world.entity.Mob her = all == told ? null : Hearts.partner(player, TOLD_NEAR);
            if (her != null && Hearts.free(her, now) && Voice.sees(her, player)) {
                Hearts.glance(her, player);
                NpcBarks.quiet(her);
                Bubbles.say(her, Pregnancy.told(31 - Integer.numberOfLeadingZeros(all & ~told)));
                mine.m_128405_("Alerted", all);
            }
            if (Pregnancy.due(expecting, now)) {
                mine.m_128356_("Expecting", -1L);
                Say.to(player, Say.Look.FAMILY, "A child is born", partner + " waits at home with the baby");
            }
        }
    }

    /** How near he stands to her when she tells him of the child she carries (blocks). */
    static final double TOLD_NEAR = 6.0;

    interface Alert {
        void tell(int index);
    }

    /** The alerts reached at {@code along} not yet given (bits {@code given}): each told once; the bits after. */
    static int alert(int given, double along, Alert alert) {
        for (int i = 0; i < Pregnancy.ALERTS.length; i++) {
            if ((given & 1 << i) == 0 && along >= Pregnancy.ALERTS[i]) {
                given |= 1 << i;
                alert.tell(i);
            }
        }
        return given;
    }

    /** An NPC's own tick (a townsperson's, a fighter's), once a second: carrying, at her time, she gives birth. */
    public static void npcTick(LivingEntity npc, ServerLevel level, long now) {
        CompoundTag c = carrying(npc);
        if (c == null) {
            return;
        }
        boolean slept = keep(c, "Conceived", level, now);
        if (Pregnancy.due(c.m_128454_("Conceived"), now) && npc.m_6084_()) {
            birth(level, npc, c);
        } else if (slept) {
            PieceNetwork.around(npc, new S2CBelly(npc.m_20148_(), c.m_128454_("Conceived")));
        }
    }

    /** The birth: her pregnancy over, a child beside her, the parents shown it. */
    static void birth(ServerLevel level, LivingEntity mother, CompoundTag c) {
        carried(mother, null);
        PieceNetwork.around(mother, new S2CBelly(mother.m_20148_(), S2CBelly.NONE));
        long now = level.m_46467_();
        String father = c.m_128461_("Father");
        String motherName = c.m_128461_("MotherName");
        String fatherName = c.m_128461_("FatherName");
        // the parent who plays: the mother herself, or the father
        boolean motherPlays = mother instanceof ServerPlayer;
        String parent = motherPlays ? mother.m_20148_().toString() : father.startsWith("player:") ? father.substring(7) : "";
        java.util.Random random = new java.util.Random(now ^ mother.m_20148_().getLeastSignificantBits());
        boolean daughter = random.nextBoolean();
        int look = (daughter ? 0 : Child.LOOKS / 2) + random.nextInt(Child.LOOKS / 2);
        String given = SeaNames.given(random.nextInt(), daughter);
        Child child = PieceEntities.CHILD.get().m_20615_(level);
        boolean bed = false;
        if (child != null) {
            child.m_7678_(mother.m_20185_() + (random.nextDouble() - 0.5), mother.m_20186_(), mother.m_20189_() + (random.nextDouble() - 0.5),
                mother.m_146908_(), 0.0F);
            child.born(look, given, parent, motherPlays ? motherName : fatherName, motherPlays, motherPlays ? fatherName : motherName, now);
            level.m_7967_(child);
            ShipFamily.born(mother, child, parent);
            bed = ChildBeds.born(child, level, now);
            LoveTunes.play(mother, com.hexhaki.piece.cosy.LoveSounds.Tune.FULL);
            LoveTunes.voice(child, com.hexhaki.piece.cosy.LoveSounds.COO, 0.5F, 1.0F);
        }
        String what = (daughter ? "a girl. Her" : "a boy. His") + " name is " + given + (bed ? ", and " + (daughter ? "she" : "he")
            + " is already asleep in " + (daughter ? "her" : "his") + " own little bed." : ".");
        for (ServerPlayer player : level.m_6907_()) {
            if (!player.m_20148_().toString().equals(parent)) {
                continue;
            }
            // the Progression list: a child born (A New Beginning, Growing Family)
            Quests.post(player, com.hexhaki.piece.quest.Deed.CHILD, child != null ? child.m_20148_().toString() : given + now, 1);
            if (!motherPlays) {
                family(player).m_128356_("Expecting", -1L);
            }
            if (player.m_20280_(mother) <= SHOWN * SHOWN) {
                PieceNetwork.sendTo(player, new S2CScene(S2CScene.BIRTH, "Some time later...", (motherPlays ? "The baby is here: "
                    : motherName + " gave birth to ") + what));
            } else {
                Say.to(player, Say.Look.FAMILY, "A child is born", motherName + " had " + what);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ told, and lost

    /** A player starts seeing a woman who carries: her belly. */
    @SubscribeEvent
    public static void bellySeen(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof LivingEntity body) {
            CompoundTag c = carrying(body);
            if (c != null) {
                PieceNetwork.sendTo(viewer, new S2CBelly(body.m_20148_(), c.m_128454_("Conceived")));
            }
        }
    }

    /**
     * A partner dies: the player who loved them is told, and free, wherever they are; one who is off the server then as they come back
     * ({@link Lost}). A child dies: its parent is told.
     */
    @SubscribeEvent
    public static void partnerLost(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (dead instanceof Child child && dead.m_9236_() instanceof ServerLevel there) {
            for (ServerPlayer player : there.m_6907_()) {
                if (player.m_20148_().toString().equals(child.parent())) {
                    Say.to(player, Say.Look.LOSS, child.given(), "a " + (child.female() ? "daughter" : "son") + " lost, never forgotten");
                }
            }
            return;
        }
        if (dead instanceof ServerPlayer || !(dead.m_9236_() instanceof ServerLevel level) || !dead.getPersistentData().m_128441_(COUPLE)) {
            return;
        }
        String partner = couple(dead).m_128461_("Partner");
        if (partner.isEmpty()) {
            return;
        }
        for (ServerPlayer player : level.m_7654_().m_6846_().m_11314_()) {
            if (player.m_20148_().toString().equals(partner)) {
                widowed(player, dead.m_20148_().toString(), name(dead));
                return;
            }
        }
        Lost lost = lost(level);
        lost.told.put(partner, new String[] {dead.m_20148_().toString(), name(dead)});
        lost.m_77762_();
    }

    /** {@code player}'s partner of UUID {@code npc} (as text) has died: told, and free (nothing if their family names someone else). */
    private static void widowed(ServerPlayer player, String npc, String name) {
        if (npc.equals(family(player).m_128461_("Partner"))) {
            ProfileServer.root(player).m_128473_(FAMILY);
            Say.to(player, Say.Look.LOSS, name, "gone, and dearly missed");
        }
    }

    /** One whose partner died while they were away hears of it as they come back. */
    @SubscribeEvent
    public static void familyLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.m_9236_() instanceof ServerLevel level) {
            Lost lost = lost(level);
            String[] gone = lost.told.remove(player.m_20148_().toString());
            if (gone != null) {
                lost.m_77762_();
                widowed(player, gone[0], gone[1]);
            }
        }
    }

    static Lost lost(ServerLevel any) {
        return any.m_7654_().m_129783_().m_8895_().m_164861_(Lost::load, Lost::new, "hexpiece_lost_partners");
    }

    /** 7.1.8: partners who died while the player who loved them was off the server: by that player, who it was and their name. */
    static final class Lost extends net.minecraft.world.level.saveddata.SavedData {
        final java.util.Map<String, String[]> told = new java.util.LinkedHashMap<>();

        static Lost load(CompoundTag tag) {
            Lost lost = new Lost();
            for (int i = 0; i < tag.m_128451_("n"); i++) {
                CompoundTag one = tag.m_128469_("p" + i);
                lost.told.put(one.m_128461_("player"), new String[] {one.m_128461_("partner"), one.m_128461_("name")});
            }
            return lost;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            int n = 0;
            for (java.util.Map.Entry<String, String[]> e : this.told.entrySet()) {
                CompoundTag one = new CompoundTag();
                one.m_128359_("player", e.getKey());
                one.m_128359_("partner", e.getValue()[0]);
                one.m_128359_("name", e.getValue()[1]);
                tag.m_128365_("p" + n++, one);
            }
            tag.m_128405_("n", n);
            return tag;
        }
    }
}
