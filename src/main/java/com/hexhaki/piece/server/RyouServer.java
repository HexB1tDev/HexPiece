package com.hexhaki.piece.server;

import com.hexhaki.data.HakiData;
import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.gameplay.HakiProgression;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.haki.RyouPalette;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CRyou;
import com.hexhaki.registry.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.1.3: Ryou, the original's Advanced Haki (CONQ_ACOC) renamed, on the server. Its unlock, mastery and power are the original's
 * ({@code HakiProgression.advancedHakiUnlocked}, the {@code acocOn} flag every technique reads); only how it comes on changed:
 * <ul>
 *   <li>the owner: "whenever Ryou is unlcked it fully replaces regular haki, and we empty out the J key for now": once unlocked,
 *       switching Armament on brings Ryou with it ({@link #afterArmament}, run at the end of the original's {@code toggleArmament}; off
 *       takes it off as before) and J does nothing ({@link #acocKey} is the original's {@code toggleAcoc} now);</li>
 *   <li>the owner: "When a player first unlocks Ryou, assign them one random, clearly visible glow colour on the server and save it
 *       permanently with their player data ... Reconnecting, dying, changing dimensions, toggling Haki or restarting the server must not
 *       reroll it. Existing players who already possess the unlock must receive a colour once during migration": {@link #ensure} gives it
 *       once (at the unlock, or the first check after this update for a player who had it already), kept in Forge's persisted player
 *       data next to the HexPiece profile ({@code PlayerPersisted.HexPiece.RyouColor}), never given again; every client that sees the
 *       player is told ({@link S2CRyou}), and everyone who starts seeing them later.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class RyouServer {
    static final String COLOR = "RyouColor";
    /** Ticks between the checks that give a colour to a player who unlocked Ryou. */
    static final int CHECK_EVERY = 40;

    private RyouServer() {
    }

    /**
     * 3.9.7 (the owner's Itsumade: "changes color to the exact color scheme of the reference I attached in the ZIP called Haki_color. This
     * changes every color of the user's haki including ryou to be a greeish/blueish scary tone"): an Itsumade eater's Haki wears the
     * reference's colours (its lightning a deep blue-indigo, its glow a sick green) whatever they chose; their own choice comes back with
     * the fruit gone. 4.0.4 (the owner: "clearly vivid blue with like green parts to it ... way brighter ... with the greenish tint to
     * it as well, like a fade sort of"): its lightning a vivid electric blue whose glow fades into teal-green (haki/HakiColour.ITSU_RIM,
     * ITSU_FADE), its Ryou glow that teal-green.
     */
    public static final int ITSU_COLOR = 0xFF000000 | com.hexhaki.piece.haki.HakiColour.ITSU_RIM;
    public static final int ITSU_AURA = 0xFF000000 | com.hexhaki.piece.haki.HakiColour.ITSU_FADE;

    static boolean itsumade(ServerPlayer player) {
        try {
            return com.hexhaki.fruit.FruitData.fruit(player) == com.hexhaki.fruit.Fruit.ITSU;
        } catch (RuntimeException failure) {
            return false;
        }
    }

    /**
     * The player's Haki (and Ryou rim) colour (ARGB). 4.4.9: their Conqueror's will's (server/WillServer), the rest is history. 4.1.1 (the owner: "from now on the conqueror haki color picking is removed and from
     * now on EVERY conqueror haki but the Itsumade will be red with the core pure black (tubes still)"): the Conqueror's red
     * (haki/HakiColour.CONQUEROR) for every player, whatever they once chose or were given; the Itsumade's for its eater (3.9.7).
     */
    public static int color(ServerPlayer player) {
        if (itsumade(player)) {
            return ITSU_COLOR;
        }
        // 4.4.9: the will's (haki/ConquerorWill: the Protector's red, Strength's purple and pink, a King's gold and yellow; no will yet:
        // the red)
        com.hexhaki.piece.haki.HakiColour haki = WillServer.stored(player).haki;
        return 0xFF000000 | (haki == null ? com.hexhaki.piece.haki.HakiColour.RED : haki).rim;
    }

    /**
     * The colour, given now if none was given yet. 2.2.4 (the owner: "make sure it matches the color of RYOU always, same for the
     * conquerors haki releases, all lightnings in the game are to reflect the same color as RYOU"): every player has it from their first
     * login, Ryou unlocked or not (it was given at the unlock), since all their Haki lightning and their Haki slash wear it; it is still
     * given once and kept for good.
     */
    static int ensure(ServerPlayer player) {
        // 4.1.1: the Conqueror's red for everyone (the colour once chosen on the start menu or given at random, kept in their data,
        // replaced once: every client told)
        // 4.4.9: the will's colour (the red before a will is found), the Itsumade's while it is eaten
        CompoundTag root = ProfileServer.root(player);
        int color = color(player);
        if (root.m_128451_(COLOR) != color) {
            root.m_128405_(COLOR, color);
            root.m_128473_(OLD_CHOICE);
            tell(player);
        }
        return color;
    }

    /** 3.6.0's saved Haki colour choice (the start menu's), dropped (4.1.1: no more choosing). */
    static final String OLD_CHOICE = "HakiColour";

    /** 3.6.0: the Ryou colour chosen on the start menu (haki/RyouColour.code; 0: not chosen yet). */
    static final String AURA = "RyouAura";

    /** 3.6.0: {@code player}'s Ryou glow colour (the band of their chosen Ryou colour), or 0 (drawn in their Haki colour). */
    public static int aura(ServerPlayer player) {
        if (itsumade(player)) {
            return ITSU_AURA; // 3.9.7: the Itsumade's glow
        }
        // 4.4.9: the will's Ryou (the owner: Good "red/yellow ryou", Strength "Pink/purple ryou", King "Gold/Yellow ryou"); before a will,
        // a colour picked on 3.6.0's start menu; else none (drawn in the Haki colour)
        com.hexhaki.piece.haki.RyouColour will = WillServer.stored(player).ryou;
        if (will != null) {
            return 0xFF000000 | will.band;
        }
        com.hexhaki.piece.haki.RyouColour colour = com.hexhaki.piece.haki.RyouColour.byCode(ProfileServer.root(player).m_128451_(AURA));
        return colour == null ? 0 : 0xFF000000 | colour.band;
    }

    /** 3.6.0 (the owner: "also add a menu to pick the Ryou color"): the Ryou colour chosen, kept for good, every client told. */
    public static void chooseRyou(ServerPlayer player, com.hexhaki.piece.haki.RyouColour colour) {
        ProfileServer.root(player).m_128405_(AURA, colour.code());
        PieceNetwork.around(player, new S2CRyou(player.m_19879_(), color(player), aura(player)));
    }

    /** End of the original's toggleArmament: Armament just came on and Ryou is unlocked, so Ryou comes on with it. */
    public static void afterArmament(ServerPlayer player) {
        if (!HakiData.flag(player, "armamentOn") || HakiData.flag(player, "acocOn") || !HakiProgression.advancedHakiUnlocked(player)
            || !HakiGates.open(player, com.hexhaki.piece.quest.QuestBook.RYOU)) {
            return; // (5.5.9: and Ryou's own quest done, the owner's Progression list)
        }
        ensure(player);
        HakiData.flag(player, "acocOn", true);
        HakiServerController.sync(player);
        // 2.9.4 (the owner: "remove this fuck ass sound for the Rio sound"): Ryou comes on silently (its acoc_on and acoc_off events
        // play nothing either, sounds.json)
    }

    /** J (the original's toggleAcoc): empty for now. */
    /**
     * 5.4.9 (the owner: "check WHY armament haki (tested with only ryou) causes a ton of lag whenever it's turned on + Ryou no longer will
     * give a speed boost"): every Haki effect the original gives (its applyHakiMovement, every tick: Ryou's speed, resistance, jump and fire
     * resistance, Armament's speed and resistance, each for 8 ticks) comes through here (patch/PiecePatch VIRTUAL_REDIRECTS). The original
     * gave each again EVERY tick: each re-add re-applies the effect's attribute modifiers, marks the player's attributes for sending,
     * sends the effect's packet and runs the effects advancement trigger, four effects twenty times a second for every Ryou user, on
     * the server and their client. Now one is given again only when the one they have runs out within {@link #EFFECT_REFRESH} ticks (once
     * in six, with no gap), and Ryou (its switch on) gives no speed at all.
     */
    public static boolean hakiEffect(ServerPlayer player, net.minecraft.world.effect.MobEffectInstance effect) {
        net.minecraft.world.effect.MobEffect kind = effect.m_19544_();
        if (kind == net.minecraft.world.effect.MobEffects.f_19596_ && com.hexhaki.data.HakiData.flag(player, "acocOn")) {
            return false;
        }
        net.minecraft.world.effect.MobEffectInstance had = player.m_21124_(kind);
        if (had != null && had.m_19564_() == effect.m_19564_() && had.m_19557_() > EFFECT_REFRESH) {
            return false;
        }
        return player.m_7292_(effect);
    }

    /** 5.4.9: a Haki effect is given again when the one held has this many ticks left or fewer (the original's last 8). */
    static final int EFFECT_REFRESH = 2;

    public static void acocKey(ServerPlayer player) {
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player && player.f_19797_ % CHECK_EVERY == 0) {
            WillServer.check(player); // 4.4.9: the Itsumade eaten or lost, the will's questions due
            WillDeeds.explore(player); // 4.4.9: a King's travels
            ensure(player);
        }
    }

    /** 3.9.7: every client told {@code player}'s colours again (the Itsumade eaten or lost). */
    public static void retell(ServerPlayer player) {
        tell(player);
    }

    static void tell(ServerPlayer player) {
        int color = color(player);
        if (color != 0) {
            PieceNetwork.around(player, new S2CRyou(player.m_19879_(), color, aura(player)));
        }
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ensure(player);
            tell(player);
        }
    }

    @SubscribeEvent
    public static void respawned(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            tell(player);
        }
    }

    @SubscribeEvent
    public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            tell(player);
        }
    }

    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof ServerPlayer subject) {
            int color = color(subject);
            if (color != 0) {
                PieceNetwork.sendTo(viewer, new S2CRyou(subject.m_19879_(), color, aura(subject)));
            }
        }
    }

    /**
     * 2.2.4: the server half of {@code PieceHooks.hakiKeysOff}: {@code HakiServerController.onAction} asked the original's "powers off"
     * switch ({@code Binds.off}) and dropped every Haki action while it was on. Haki answers whatever the fruit's switch says.
     */
    public static boolean hakiOff(Player player) {
        // 2.7.3 (the owner: "Uo Uo, you cannot switch from fruit mode to any mode or use any form of haki, ONLY use what the
        // transformation abilities allow"): no Haki at all while the dragon is out (or coming or going)
        // 3.4.2 (the owner, on the Horo fruit's Astral Projection: "cant use style or haki at all"): none while out of the body either
        // 3.5.9: and none while every power is off (R held: server/Powers)
        return DragonServer.phase(player) != com.hexhaki.piece.dragon.DragonForm.HUMAN
            || player instanceof net.minecraft.server.level.ServerPlayer server && HoroMoves.astral(server) || Powers.off(player);
    }
}
