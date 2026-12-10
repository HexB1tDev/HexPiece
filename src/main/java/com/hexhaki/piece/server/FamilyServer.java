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
import java.util.List;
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
 * 4.2.0 (the owner: "We're gonna also have the pregnancy system from ... the Hex Ghoul mod ... the same belly model whenever you get
 * pregnant. Female players being able to be pregnant, npcs as well, being able to teach your kid this and that"): a player's family,
 * the server's half (HexGhoul's Pregnancies and Romance made HexPiece's). Each is kept on whoever it belongs to, so it goes where they go:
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
    /** How far a parent is shown the birth (blocks), and how far the commands reach. */
    static final double SHOWN = 96.0;
    static final double NEAR = 64.0;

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
    static CompoundTag couple(LivingEntity npc) {
        CompoundTag data = npc.getPersistentData();
        if (!data.m_128441_(COUPLE)) {
            data.m_128365_(COUPLE, new CompoundTag());
        }
        return data.m_128469_(COUPLE);
    }

    static boolean female(LivingEntity npc) {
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

    /** {@code player} and {@code npc} now at {@code stage}; it stays in the world from now on. */
    public static void join(ServerPlayer player, LivingEntity npc, int stage) {
        CompoundTag mine = family(player);
        mine.m_128359_("Partner", npc.m_20148_().toString());
        mine.m_128359_("PartnerName", name(npc));
        mine.m_128379_("PartnerFemale", female(npc));
        mine.m_128405_("Stage", stage);
        CompoundTag theirs = couple(npc);
        theirs.m_128359_("Partner", player.m_20148_().toString());
        theirs.m_128359_("PartnerName", player.m_36316_().getName());
        theirs.m_128405_("Stage", stage);
        npc.getPersistentData().m_128379_("HexPieceStays", true);
        if (stage == MARRIED) {
            // the family's island (where they wed): "Safe Haven" asks for the wanted stars there to cool
            mine.m_128356_("HomeIsland", com.hexhaki.piece.wanted.WantedRules.island(npc.m_20185_(), npc.m_20189_()));
        }
        // the owner's Progression list: courting and marriage (each quest pays once, ever: a divorce and a new marriage never again)
        Quests.post(player, stage == MARRIED ? com.hexhaki.piece.quest.Deed.MARRY : com.hexhaki.piece.quest.Deed.DATE,
            npc.m_20148_().toString(), 1);
        if (stage == MARRIED) {
            player.m_5661_(Component.m_237113_("§6❤ You and " + name(npc) + " are married."), false);
        } else {
            player.m_5661_(Component.m_237113_("§d❤ You and " + name(npc) + " are together now."), false);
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

    /** The night {@code player} and {@code npc}, married, spend together: the screen fades, and the woman of the two conceives. */
    public static void night(ServerPlayer player, LivingEntity npc) {
        long now = player.m_9236_().m_46467_();
        boolean she = ProfileServer.of(player).gender().female();
        LivingEntity mother = she ? player : npc;
        PieceNetwork.sendTo(player, new S2CScene(S2CScene.NIGHT, "Later that night...", "You stay with " + name(npc) + " until morning."));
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
            long conceived = c.m_128454_("Conceived");
            int alerted = alert(c.m_128451_("Alerted"), Pregnancy.progress(conceived, now), i -> player.m_5661_(Component.m_237113_(
                "§d" + Pregnancy.felt(i)), false));
            c.m_128405_("Alerted", alerted);
            if (now % 200 == 0) {
                PieceNetwork.around(player, new S2CBelly(player.m_20148_(), conceived));
            }
            if (Pregnancy.due(conceived, now) && player.m_6084_()) {
                birth(level, player, c);
            }
        }
        // his partner carries: he is told as her time goes on; at her time, that the child is born
        CompoundTag mine = family(player);
        long expecting = mine.m_128441_("Expecting") ? mine.m_128454_("Expecting") : -1L;
        if (expecting >= 0L) {
            String partner = mine.m_128461_("PartnerName");
            mine.m_128405_("Alerted", alert(mine.m_128451_("Alerted"), Pregnancy.progress(expecting, now), i -> player.m_5661_(
                Component.m_237113_("§d" + Pregnancy.told(i, partner)), false)));
            if (Pregnancy.due(expecting, now)) {
                mine.m_128356_("Expecting", -1L);
                player.m_5661_(Component.m_237113_("§d❤ " + partner + "'s time has come: your child is born. Go home to them."), false);
            }
        }
    }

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
        if (c != null && Pregnancy.due(c.m_128454_("Conceived"), now) && npc.m_6084_()) {
            birth(level, npc, c);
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
        if (child != null) {
            child.m_7678_(mother.m_20185_() + (random.nextDouble() - 0.5), mother.m_20186_(), mother.m_20189_() + (random.nextDouble() - 0.5),
                mother.m_146908_(), 0.0F);
            child.born(look, given, parent, motherPlays ? motherName : fatherName, motherPlays, motherPlays ? fatherName : motherName, now);
            level.m_7967_(child);
        }
        String what = (daughter ? "a girl. Her" : "a boy. His") + " name is " + given + ".";
        for (ServerPlayer player : level.m_6907_()) {
            if (!player.m_20148_().toString().equals(parent)) {
                continue;
            }
            // the owner's Progression list: a child born (A New Beginning, Growing Family)
            Quests.post(player, com.hexhaki.piece.quest.Deed.CHILD, child != null ? child.m_20148_().toString() : given + now, 1);
            if (!motherPlays) {
                family(player).m_128356_("Expecting", -1L);
            }
            if (player.m_20280_(mother) <= SHOWN * SHOWN) {
                PieceNetwork.sendTo(player, new S2CScene(S2CScene.BIRTH, "Some time later...", (motherPlays ? "You gave birth to " : motherName
                    + " gave birth to ") + what));
            } else {
                player.m_5661_(Component.m_237113_("§d❤ " + motherName + " had the baby: " + what + " Come home."), false);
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

    /** A partner dies: the player who loved them is told, and free. A child dies: its parent is told. */
    @SubscribeEvent
    public static void partnerLost(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (dead instanceof Child child && dead.m_9236_() instanceof ServerLevel there) {
            for (ServerPlayer player : there.m_6907_()) {
                if (player.m_20148_().toString().equals(child.parent())) {
                    player.m_5661_(Component.m_237113_("\u00a77Your " + (child.female() ? "daughter " : "son ") + child.given() + " has died."), false);
                }
            }
            return;
        }
        if (dead instanceof ServerPlayer || !(dead.m_9236_() instanceof ServerLevel level) || !dead.getPersistentData().m_128441_(COUPLE)) {
            return;
        }
        String partner = couple(dead).m_128461_("Partner");
        for (ServerPlayer player : level.m_6907_()) {
            if (player.m_20148_().toString().equals(partner) && dead.m_20148_().toString().equals(family(player).m_128461_("Partner"))) {
                ProfileServer.root(player).m_128473_(FAMILY);
                player.m_5661_(Component.m_237113_("§7" + name(dead) + " is gone. You will miss them."), false);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ for testing (commands)

    /** Every pregnancy of {@code player}'s family brought to {@code left} ticks before the birth; how many. */
    public static int hurry(ServerPlayer player, long left) {
        long now = player.m_9236_().m_46467_();
        long conceived = now - Pregnancy.TERM + left;
        int hurried = 0;
        CompoundTag mine = carrying(player);
        if (mine != null) {
            mine.m_128356_("Conceived", conceived);
            PieceNetwork.around(player, new S2CBelly(player.m_20148_(), conceived));
            hurried++;
        }
        CompoundTag family = family(player);
        for (LivingEntity partner : near(player, family.m_128461_("Partner"))) {
            CompoundTag theirs = carrying(partner);
            if (theirs != null) {
                theirs.m_128356_("Conceived", conceived);
                family.m_128356_("Expecting", conceived);
                PieceNetwork.around(partner, new S2CBelly(partner.m_20148_(), conceived));
                hurried++;
            }
        }
        return hurried;
    }

    /** {@code player}'s children near them made {@code days} older; how many. */
    public static int grow(ServerPlayer player, double days) {
        String uuid = player.m_20148_().toString();
        List<Child> children = player.m_9236_().m_6443_(Child.class, player.m_20191_().m_82400_(NEAR), child -> uuid.equals(child.parent()));
        for (Child child : children) {
            child.older(days);
        }
        return children.size();
    }

    /** {@code player} free again: no partner, nothing carried (theirs, or their partner's near them). */
    public static void reset(ServerPlayer player) {
        CompoundTag family = family(player);
        for (LivingEntity partner : near(player, family.m_128461_("Partner"))) {
            partner.getPersistentData().m_128473_(COUPLE);
            if (carrying(partner) != null) {
                carried(partner, null);
                PieceNetwork.around(partner, new S2CBelly(partner.m_20148_(), S2CBelly.NONE));
            }
        }
        ProfileServer.root(player).m_128473_(FAMILY);
        if (carrying(player) != null) {
            carried(player, null);
            PieceNetwork.around(player, new S2CBelly(player.m_20148_(), S2CBelly.NONE));
        }
    }

    static List<LivingEntity> near(ServerPlayer player, String uuid) {
        if (uuid == null || uuid.isEmpty()) {
            return List.of();
        }
        return player.m_9236_().m_6443_(LivingEntity.class, player.m_20191_().m_82400_(NEAR), e -> uuid.equals(e.m_20148_().toString()));
    }
}
