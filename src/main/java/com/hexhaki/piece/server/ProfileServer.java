package com.hexhaki.piece.server;

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.Gender;
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.PieceRules;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2COpenCreation;
import com.hexhaki.piece.network.S2CProfile;
import com.hexhaki.piece.style.FightingStyle;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.1.1: every player's HexPiece profile ({@link PieceProfile}), kept in Forge's persisted player data (it goes with them through death),
 * sent to them in full and to everyone who sees them in part (their gender changes how they are drawn, their side and style how NPCs
 * and the menus treat them). A player who has not been through the start menu is asked to on every login until they have.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ProfileServer {
    /** Forge's persisted player data (copied over on respawn) and HexPiece's tag in it. */
    static final String PERSISTED = "PlayerPersisted";
    static final String ROOT = "HexPiece";

    private ProfileServer() {
    }

    static CompoundTag root(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (!data.m_128441_(PERSISTED)) {
            data.m_128365_(PERSISTED, new CompoundTag());
        }
        CompoundTag persisted = data.m_128469_(PERSISTED);
        if (!persisted.m_128441_(ROOT)) {
            persisted.m_128365_(ROOT, new CompoundTag());
        }
        return persisted.m_128469_(ROOT);
    }

    public static PieceProfile of(ServerPlayer player) {
        CompoundTag root = root(player);
        int[] mastery = new int[FightingStyle.values().length];
        for (FightingStyle style : FightingStyle.values()) {
            mastery[style.ordinal()] = PieceRules.clampMastery(root.m_128451_("Mastery_" + style.id()));
        }
        Faction faction = Faction.byOrdinal(root.m_128451_("Faction"));
        // 4.5.2: a pirate's bounty as the world knows it: their last poster's (server/BountyPosters)
        long renown = faction == Faction.PIRATE ? BountyPosters.posted(root) : root.m_128454_("Renown");
        return new PieceProfile(Gender.byOrdinal(root.m_128451_("Gender")), faction, FightingStyle.byCode(root.m_128451_("Style")),
            root.m_128471_("Chosen"), mastery, renown, com.hexhaki.piece.Alignment.clamp(root.m_128451_("Alignment")));
    }

    /** The start menu's picks: kept, the player told, everyone who sees them told. Refused once set sail (an operator can reset). */
    public static void create(ServerPlayer player, Gender gender, Faction faction, FightingStyle style) {
        CompoundTag root = root(player);
        if (root.m_128471_("Chosen")) {
            player.m_5661_(Component.m_237113_("You have already set sail. An operator can let you choose again with /hexpiece reset."), false);
            return;
        }
        if (!gender.choice() || !faction.choice() || !style.choice()) {
            PieceNetwork.sendTo(player, new S2COpenCreation(true));
            return;
        }
        root.m_128405_("Gender", gender.ordinal());
        root.m_128405_("Faction", faction.ordinal());
        root.m_128405_("Style", style.code());
        root.m_128379_("Chosen", true);
        RyouServer.ensure(player);
        hakiOn(player); // 5.5.2 (the owner: "/hp haki on (REMOVED) Haki is on the moment the player finishes the welcome screen")
        sync(player);
        String side = faction == Faction.PIRATE ? "a pirate" : "a marine";
        player.m_5661_(Component.m_237113_("You set sail as " + side + ", fighting with " + style.display() + "."), false);
    }

    /**
     * 5.5.2 (the owner: "/hp haki on (REMOVED) Haki is on the moment the player finishes the welcome screen"): the original's Haki switch
     * (HakiData "enabled", once only /hp haki on) set on, and told to their client, if it was off.
     */
    static void hakiOn(ServerPlayer player) {
        if (!com.hexhaki.data.HakiData.enabled(player)) {
            com.hexhaki.data.HakiData.enabled(player, true);
            com.hexhaki.gameplay.HakiServerController.sync(player);
        }
    }

    public static void reset(ServerPlayer player) {
        StyleServer.combat(player, false); // 2.1.2: no style, no combat stance
        CompoundTag root = root(player);
        root.m_128379_("Chosen", false);
        sync(player);
        PieceNetwork.sendTo(player, new S2COpenCreation(true));
    }

    /** Style mastery for landing blows; the player is told when it opens a special. */
    public static void addMastery(ServerPlayer player, FightingStyle style, int amount) {
        if (!style.choice() || amount <= 0) {
            return;
        }
        CompoundTag root = root(player);
        String key = "Mastery_" + style.id();
        int before = PieceRules.clampMastery(root.m_128451_(key));
        int after = PieceRules.clampMastery(before + amount);
        if (after == before) {
            return;
        }
        root.m_128405_(key, after);
        for (com.hexhaki.piece.style.StyleMove move : com.hexhaki.piece.style.StyleMove.values()) {
            if (move.style() == style && move.mastery() > before && move.mastery() <= after) {
                player.m_5661_(Component.m_237113_(style.display() + ": " + move.display() + " learned!"), true);
            }
        }
        if (before < PieceRules.MAX_MASTERY && after >= PieceRules.MAX_MASTERY) {
            Quests.post(player, com.hexhaki.piece.quest.Deed.MASTERED, "style:" + style.name(), 1); // the owner's Progression list
        }
        if (after / 50 != before / 50) {
            sync(player);
        }
    }

    /**
     * 3.4.8 (the owner: "we need a mastery command for the styles so I can test the moves ... hex piece space style space mastery space
     * then the number"): {@code style}'s mastery set to {@code value} (0 to PieceRules.MAX_MASTERY), every special it opens on the way up
     * announced as when it is earned; returns the value set.
     */
    public static int setMastery(ServerPlayer player, FightingStyle style, int value) {
        CompoundTag root = root(player);
        String key = "Mastery_" + style.id();
        int before = PieceRules.clampMastery(root.m_128451_(key));
        int after = PieceRules.clampMastery(value);
        root.m_128405_(key, after);
        for (com.hexhaki.piece.style.StyleMove move : com.hexhaki.piece.style.StyleMove.values()) {
            if (move.style() == style && move.mastery() > before && move.mastery() <= after) {
                player.m_5661_(Component.m_237113_(style.display() + ": " + move.display() + " learned!"), false);
            }
        }
        sync(player);
        return after;
    }

    /** Renown for beating someone of the other side; a new title or rank is announced. */
    public static void addRenown(ServerPlayer player, long amount) {
        PieceProfile profile = of(player);
        if (!profile.faction().choice() || amount <= 0) {
            return;
        }
        // the owner's Progression list: bounty or honor earned, in thousands (A Name on the Sea ... One Billion)
        Quests.post(player, com.hexhaki.piece.quest.Deed.RENOWN, profile.faction().name().toLowerCase(java.util.Locale.ROOT),
            (int) Math.min(Integer.MAX_VALUE, Math.max(1L, amount / 1000L)));
        if (profile.faction() == Faction.PIRATE) {
            // 4.5.2: a pirate's bounty is published with their next poster (server/BountyPosters): what they earn waits for it
            CompoundTag root = root(player);
            root.m_128356_("Renown", root.m_128454_("Renown") + amount);
            player.m_5661_(Component.m_237113_("+" + PieceRules.berries(amount) + " berries on your next wanted poster"), true);
            return;
        }
        long after = profile.renown() + amount;
        root(player).m_128356_("Renown", after);
        String before = profile.title();
        String now = PieceRules.title(profile.faction(), after);
        if (profile.faction() == Faction.PIRATE) {
            player.m_5661_(Component.m_237113_("Bounty: " + PieceRules.berries(after) + " berries"), true);
        } else {
            player.m_5661_(Component.m_237113_("Honor: " + PieceRules.berries(after)), true);
        }
        if (!now.equals(before)) {
            player.m_5661_(Component.m_237113_(profile.faction() == Faction.PIRATE ? "The world now calls you: " + now : "Promoted to " + now + "!"),
                false);
        }
        sync(player);
    }

    /**
     * 4.2.6: {@code player}'s renown set to {@code value} (a pirate's bounty in berries, a marine's honor), the title or rank it gives
     * announced; returns it (0 for a drifter, who has none).
     */
    public static long setRenown(ServerPlayer player, long value) {
        PieceProfile profile = of(player);
        if (!profile.faction().choice()) {
            return 0L;
        }
        long after = Math.max(0L, value);
        root(player).m_128356_("Renown", after);
        if (profile.faction() == Faction.PIRATE) {
            BountyPosters.post(player); // 4.5.2: published at once, the seagull with it (a test)
            return after;
        }
        String now = PieceRules.title(profile.faction(), after);
        player.m_5661_(Component.m_237113_(profile.faction() == Faction.PIRATE ? "Bounty: " + PieceRules.berries(after) + " berries. The world "
            + "now calls you: " + now : "Honor: " + PieceRules.berries(after) + ". Your rank: " + now), false);
        sync(player);
        return after;
    }

    /** 2.4.6: sets {@code player}'s alignment ({@link com.hexhaki.piece.Alignment}: -100 pure evil, 0 neutral, 100 pure good); returns it. */
    public static int setAlignment(ServerPlayer player, int value) {
        int alignment = com.hexhaki.piece.Alignment.clamp(value);
        root(player).m_128405_("Alignment", alignment);
        sync(player);
        return alignment;
    }

    static S2CProfile full(ServerPlayer player, PieceProfile profile) {
        return new S2CProfile(player.m_19879_(), profile.gender().ordinal(), profile.faction().ordinal(), profile.style().ordinal(), true,
            profile.chosen(), profile.mastery().clone(), profile.renown(), profile.alignment());
    }

    static S2CProfile seen(ServerPlayer player, PieceProfile profile) {
        // 4.5.1: the renown too (the title before their name is everyone's to see, as a bounty is)
        return new S2CProfile(player.m_19879_(), profile.gender().ordinal(), profile.faction().ordinal(), profile.style().ordinal(), false,
            false, new int[0], profile.renown(), 0);
    }

    /** The player told everything, everyone who sees them what shows. */
    public static void sync(ServerPlayer player) {
        PieceProfile profile = of(player);
        PieceNetwork.sendTo(player, full(player, profile));
        PieceNetwork.around(player, seen(player, profile));
        HakiQuick.styleChanged(player); // 3.5.9: WiFi Haki on a Swordsman's quick slots alone
        player.refreshDisplayName(); // 4.5.1: the title before their name (server/NameTitles)
    }

    /**
     * 4.5.1: the profile from before the new ranks brought over once: a marine's old merit becomes honor rank for rank
     * (PieceRules.honorFromMerit); a pirate's bounty stays as it was (its titles are read from the new table).
     */
    static final String RANKS_V2 = "Ranks451";

    static void migrate(ServerPlayer player) {
        CompoundTag root = root(player);
        if (root.m_128471_(RANKS_V2)) {
            return;
        }
        root.m_128379_(RANKS_V2, true);
        if (Faction.byOrdinal(root.m_128451_("Faction")) == Faction.MARINE && root.m_128454_("Renown") > 0) {
            long honor = PieceRules.honorFromMerit(root.m_128454_("Renown"));
            root.m_128356_("Renown", honor);
            player.m_5661_(Component.m_237113_("The Marines count honor now: " + PieceRules.berries(honor) + ". Your rank: "
                + PieceRules.title(Faction.MARINE, honor)), false);
        }
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            migrate(player); // 4.5.1: merit to honor, once
            CompoundTag root = root(player);
            if (root.m_128471_("Chosen") && !FightingStyle.byCode(root.m_128451_("Style")).choice()) {
                // 3.5.7: their style is gone (Fishman Karate, the owner: "Remove FIshman karate from the game entirely"): they set
                // sail again and pick another
                root.m_128379_("Chosen", false);
                player.m_5661_(Component.m_237113_("Fishman Karate is no more: choose a new fighting style."), false);
            }
            sync(player);
            if (!of(player).chosen()) {
                PieceNetwork.sendTo(player, new S2COpenCreation(false));
            }
        }
    }

    @SubscribeEvent
    public static void respawned(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
        }
    }

    @SubscribeEvent
    public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
        }
    }

    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof ServerPlayer subject) {
            PieceNetwork.sendTo(viewer, seen(subject, of(subject)));
        }
    }
}
