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
import com.hexhaki.fx.Impact;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.piece.PieceConfig;
import com.hexhaki.piece.PieceRules;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.clash.ClashBlows;
import com.hexhaki.piece.clash.ClashRules;
import com.hexhaki.piece.network.C2SSword;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CSword;
import com.hexhaki.piece.network.S2CSwordFx;
import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.style.Hit;
import com.hexhaki.piece.style.Motion;
import com.hexhaki.piece.sword.BladePaths;
import com.hexhaki.piece.sword.Katana;
import net.minecraft.server.level.ServerLevel;
import com.hexhaki.piece.sword.KatanaItem;
import com.hexhaki.piece.sword.SupremePaths;
import com.hexhaki.piece.sword.SwordAnims;
import com.hexhaki.piece.sword.SwordCombo;
import com.hexhaki.piece.sword.SwordMove;
import com.hexhaki.piece.sword.SwordRules;
import com.hexhaki.piece.sword.SwordSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.1.4: the blade on the server, which decides everything: the combo's progress, the selected sword, reach, charge, cooldowns and
 * resources are checked here, and the active sword, combo step, draw state, charge state and Ryou colour are sent so that everyone
 * watching sees the same actions. 6.7.1: whoever has set sail fights with the blade in the hand; no style is needed.
 * <ul>
 *   <li><b>The active katana</b> ({@link #scan}): of the katanas in the player's own inventory (the hotbar, the main inventory and
 *       the offhand; never a container inside it or the ender chest), the one in the main hand; else the one used last while it is
 *       still carried (each katana carries an id in its NBT, so moving it round the inventory keeps it the same sword); else the first
 *       by slot. Everyone sees it at the hip ({@link S2CSword}), whatever their style.</li>
 *   <li><b>Drawing</b>: only with the katana selected (4.2.2: the item in the main hand; never with the hand empty) is it drawn, and
 *       only by attacking: a cut, the charge or the quick draw. 2.2.1: the blade is of no use until it is fully out (the one drawback
 *       of a sword, unless it is a quick draw): from the saya, a cut or the charge first plays the slow draw ({@link SwordRules#DRAW_TICKS}) and nothing can be done until the blade is out; a
 *       press during it is kept for the moment it is (the first cut of the string), the charge held through it begins then. The quick
 *       draw alone goes straight from the saya. {@link PieceConfig#SHEATHE_DELAY} ticks after the last action it is sheathed (a
 *       {@link SwordRules#SHEATHE_TICKS}-tick animation); a cut asked for while it is being sheathed carries on from where the blade
 *       is while it is still in the hand, and needs the whole draw once it is home. Drawing never touches the inventory.</li>
 *   <li><b>Cuts</b>: one press, one cut; one press kept from {@link SwordCombo#BUFFER} ticks before the cut's cancel tick, never more.
 *       A cut hurts only inside its windows, along the blade's path swept from tick to tick ({@link BladePaths}, the clients' own
 *       keyframes) in four steps a tick and lengthened by {@link SwordRules#extend}, each body once per window.</li>
 *   <li><b>The charge</b> (the right button held): from the server's own clock, clamped to {@link PieceConfig#CHARGE_MAX}; never
 *       released by itself; one release per charge. Without Armament Haki the release is a heavy cut with a longer reach; with it, the
 *       Haki slash ({@link HakiSlashes}), its size, reach, damage and Haki cost by the charge, in the player's Ryou colour.</li>
 *   <li><b>A katana's right click</b> is the iai ({@link #iaiHold}); <b>a saber's</b> the flurry ({@link #flurry}).</li>
 *   <li><b>The quick draw</b> (Ctrl + M1): five blocks down the line in four ticks, everything along it cut once.</li>
 *   <li>Anything that makes a sword fight impossible (death, the katana gone, another style, combat mode off, an item in the hand or in
 *       use, swimming, climbing, riding) drops every action at once and the blade goes back in its saya ({@link #legend}).</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class SwordServer {
    static final String SWORD_ID = "HexPieceSword";
    /** Ticks between inventory looks for the active katana (and at once on any action). */
    static final int SCAN_EVERY = 5;
    static final int QUICK_COOLDOWN = 60;
    static final double QUICK_DISTANCE = 5.0;
    static final float QUICK_DAMAGE = 9.0F;
    /**
     * 4.8.8: every katana's right click is the iai, a bigger and longer quick draw: held longer, it carries further, the
     * damage lands as the blade is sheathed again, and the body stays still until it is home (the great swipe that cuts in half is
     * Yoru's alone). Held, a
     * stance on the spot (sword_iai: the hand on the hilt, the guard pushed out of the saya; sword_iai_drawn with the blade out);
     * let go, the quick draw's dash, {@link #IAI_NEAR} blocks for a tap to {@link #IAI_FAR} held full, everything it passes through
     * marked and held where it stands; rooted, the blade flicked clean and slid home, and at the guard's click every one marked takes
     * the cut ({@link #IAI_MIN} to {@link #IAI_MAX} with the hold, more with Armament Haki). Yoru keeps its charged slash, the mace its
     * slam and Thunder Bagua.
     */
    static final double IAI_NEAR = 5.0;
    static final double IAI_FAR = 15.0;
    static final float IAI_MIN = 10.0F;
    static final float IAI_MAX = 26.0F;
    static final int IAI_COOLDOWN = 50;
    /** The quick draw's clip is cut short here (its held finish) and the sheathing begins. */
    static final int IAI_QUICK_END = 13;
    /** How long the marked are held where they stand, at most (the sheathing's click comes before). */
    static final int IAI_STUN = 24;
    /** Beyond this many blocks from the swordsman at the click, one marked is spared. */
    static final double IAI_LEASH = 48.0;

    static final class State {
        /** 2.9.1: whose (for the Conqueror's lightning off the blade as it is drawn). */
        ServerPlayer owner;
        long swordId;
        Katana katana;
        boolean drawn;
        /** 5.0.2: Armament Haki over the drawn blade (its sound once, as it spreads); 5.0.3: Armament Haki on (its sound as it turns). */
        boolean coated;
        boolean armed;
        long sheathingUntil = -1;
        /** 2.2.1: the slow draw from the saya (when it began, -1 none), and what was asked for during it: a cut, the charge held. */
        long drawStart = -1;
        boolean drawCut;
        boolean drawCharge;
        long idleSince;
        SwordMove move;
        /**
         * After 4.8.2 (with Haki, a mace's M1s are much faster, never stun and throw far): whether this string's blows are
         * a mace's with Armament Haki (read when the blow begins): at a blade's pace, no cock-back, no stun, thrown far.
         */
        boolean hakiMace;
        long moveStart;
        SwordMove last;
        long lastEnd = -100000;
        long bufferedAt = -1;
        final List<Set<Integer>> struck = new ArrayList<>();
        long chargeStart = -1;
        boolean chargeDrew;
        long releaseStart = -1;
        double releaseCharge;
        boolean releaseHaki;
        boolean releaseRyou;
        Vec3 aim = Vec3.f_82478_;
        int releaseColor;
        /** 5.3.4: this release is Napoleon's Conquest of the Sea (server/ConquestServer), not Thunder Bagua's dash and slash. */
        boolean conquest;
        final Set<Integer> releaseStruck = new HashSet<>();
        long quickStart = -1;
        boolean quickDrew;
        Vec3 quickLast;
        final Set<Integer> quickStruck = new HashSet<>();
        /** 4.8.8: the charge held is an iai (a katana's or a saber's: {@link #iai(State)}). */
        boolean iai;
        /** 4.8.8: the quick draw running is an iai's dash; its cut waiting for the sheathing's click. */
        boolean quickIai;
        boolean iaiPending;
        double iaiCharge;
        double iaiDistance;
        Vec3 iaiFrom = Vec3.f_82478_;
        Vec3 iaiWay = new Vec3(0.0, 0.0, 1.0);
        final Set<Integer> iaiMarked = new HashSet<>();
        long iaiReady;
        long cutReady;
        long slashReady;
        long quickReady;
        double lastX;
        double lastZ;
        double speed;
        int sentKatana = -2;
        int sentAnim = -1;
        long sentStart;
        /** A blade being put away as its wielder left the fight (its sheathe plays to the end). */
        boolean stowing;
        /** 2.2.9: what has been heard of what the sword is doing (SwordSounds). */
        final SwordSounds.Cursor heard = new SwordSounds.Cursor();
        /** The saber's flurry: since when its slashes run (-1 none), whether it was let go, since when its last cut runs (-1 not yet). */
        long flurryStart = -1;
        boolean flurryLet;
        long flurryEnd = -1;
        long flurryReady;
        final Set<Integer> flurryStruck = new HashSet<>();
        /** 2.3.6: when its blow was met in a clash (the recoil plays from then; -1 none). */
        long clashStart = -1;
    }

    private static final Map<UUID, State> STATES = WorldMemory.of(new HashMap<>());

    private SwordServer() {
    }

    static State state(ServerPlayer player) {
        State state = STATES.computeIfAbsent(player.m_20148_(), id -> new State());
        state.owner = player;
        return state;
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    // --- the active katana ---------------------------------------------------------------------------------------------------

    /** The id a katana stack carries (given now if it has none: it stays with the stack wherever it is moved). */
    static long idOf(ServerPlayer player, ItemStack stack) {
        CompoundTag tag = stack.m_41783_();
        if (tag == null) {
            tag = new CompoundTag();
            stack.m_41751_(tag);
        }
        long id = tag.m_128454_(SWORD_ID);
        if (id == 0L) {
            id = player.m_217043_().m_188505_() | 1L;
            tag.m_128356_(SWORD_ID, id);
        }
        return id;
    }

    /** Finds the active katana (see the class comment); returns true if it changed. */
    static boolean scan(ServerPlayer player, State state) {
        Inventory inventory = player.m_150109_();
        ItemStack main = player.m_21205_();
        long chosen = 0L;
        Katana kind = null;
        long first = 0L;
        Katana firstKind = null;
        boolean keep = false;
        int size = Math.min(41, inventory.m_6643_());
        for (int slot = 0; slot < size; slot++) {
            if (slot >= 36 && slot < 40) {
                continue; // armour
            }
            ItemStack stack = inventory.m_8020_(slot);
            Katana katana = KatanaItem.of(stack);
            if (katana == null) {
                continue;
            }
            if (katana.category() == Katana.Category.MACE && stack != main) {
                // 3.9.5: a mace was taken up from the inventory without being selected; a mace is the weapon only while it is the item
                // in the hand
                continue;
            }
            long id = idOf(player, stack);
            if (stack == main) {
                chosen = id;
                kind = katana;
            }
            if (id == state.swordId) {
                keep = true;
            }
            if (firstKind == null) {
                first = id;
                firstKind = katana;
            }
        }
        if (kind == null && keep) {
            chosen = state.swordId;
            kind = state.katana;
        }
        if (kind == null) {
            chosen = first;
            kind = firstKind;
        }
        boolean changed = chosen != state.swordId || kind != state.katana;
        if (chosen != state.swordId && state.drawn && kind != Katana.NAPOLEON && state.katana != Katana.NAPOLEON) {
            reset(state); // another blade taken up: it is in its own saya, whatever the one before was doing
        }
        state.swordId = chosen;
        state.katana = kind;
        return changed;
    }

    /**
     * 3.5.9: the katana {@code player} carries at the hip with its blade in the saya (WiFi Haki's lightning leaves the saya's mouth), or
     * null (none, carried on the back, or drawn).
     */
    public static Katana sheathedAtHip(ServerPlayer player) {
        State state = STATES.get(player.m_20148_());
        if (state == null || state.katana == null || state.drawn || state.katana.carry() != Katana.Carry.HIP) {
            return null;
        }
        return state.katana;
    }

    /**
     * Whether {@code player} may fight with a blade (6.7.1: anyone who has set sail; the blade itself must be in the main hand,
     * {@link #free}). No style and no combat mode are needed: a sword is used by whoever holds it.
     */
    static boolean swordsman(ServerPlayer player) {
        return ProfileServer.of(player).chosen();
    }

    /**
     * Free to fight with the sword: alive, the katana selected, nothing in use, not swimming, climbing or riding. 4.2.2: the blade is used
     * only while it is selected in the hotbar, and without it in the hand the game's own defaults apply: the katana must be the item in
     * the main hand (until 4.2.1 an empty hand fought with the
     * katana at the hip too, 2.5.8). Selected, a legendary blade comes out by itself ({@link #legend}); put away, it goes back.
     */
    static boolean free(ServerPlayer player, State state) {
        if (!player.m_6084_() || player.m_5833_() || player.m_6117_() || player.m_6069_() || player.m_6147_() || player.m_20159_()) {
            return false;
        }
        Katana held = KatanaItem.of(player.m_21205_());
        return held != null && held == state.katana;
    }

    /** 5.3.2: the active blade looked for again at once and told (server/NapoleonServer: his form just changed in the hand). */
    static void refresh(ServerPlayer player) {
        State state = state(player);
        scan(player, state);
        sync(player, state);
    }

    /** 5.3.2: whether {@code player}'s blade is mid-blow (a cut, a hold, a release, a quick draw): Napoleon is not put away then. */
    static boolean fighting(ServerPlayer player) {
        State state = STATES.get(player.m_20148_());
        return state != null && (state.move != null || state.chargeStart >= 0 || state.releaseStart >= 0 || state.quickStart >= 0
            || state.flurryStart >= 0);
    }

    /** Whether {@code player} is in a blade's move or holds a charge (the fruit waits: server/CombatActions). */
    static boolean committed(ServerPlayer player) {
        State state = STATES.get(player.m_20148_());
        return state != null && (state.move != null || state.chargeStart >= 0 || state.releaseStart >= 0 || state.quickStart >= 0
            || state.flurryStart >= 0);
    }

    static boolean ready(ServerPlayer player, State state) {
        return state.katana != null && !NikaRules.alone(player) && (swordsman(player) || maceInHand(player, state)) && free(player, state);
    }

    /**
     * 3.9.3: a mace or a pistol needs no style: anyone holding a mace in the main hand fights
     * with it (its swings on M1, its slam on the right button: client/StyleInput sends them whatever the style or combat mode), as
     * anyone fires a gun.
     */
    static boolean maceInHand(ServerPlayer player, State state) {
        Katana held = KatanaItem.of(player.m_21205_());
        return held != null && held.category() == Katana.Category.MACE && state.katana == held;
    }

    // --- what everyone sees ----------------------------------------------------------------------------------------------------

    static int anim(State state) {
        if (state.move != null) {
            return SwordAnims.of(state.move);
        }
        if (state.flurryStart >= 0) {
            return state.flurryEnd >= 0 ? SwordAnims.FLURRY_END : SwordAnims.FLURRY;
        }
        if (state.quickStart >= 0) {
            return state.quickDrew ? SwordAnims.QUICK_DRAW : SwordAnims.QUICK_CUT;
        }
        if (state.releaseStart >= 0) {
            return state.conquest ? SwordAnims.CONQUEST : SwordAnims.RELEASE;
        }
        if (state.chargeStart >= 0 && state.iai) {
            return state.chargeDrew ? SwordAnims.IAI : SwordAnims.IAI_DRAWN; // 4.8.8: from the saya, or with the blade out
        }
        if (state.chargeStart >= 0) {
            return state.chargeDrew ? SwordAnims.CHARGE_DRAW : SwordAnims.CHARGE;
        }
        if (state.clashStart >= 0) {
            return SwordAnims.CLASH;
        }
        if (state.drawStart >= 0) {
            return SwordAnims.DRAW;
        }
        if (state.sheathingUntil >= 0) {
            return SwordAnims.SHEATHE;
        }
        return state.drawn ? SwordAnims.GUARD : SwordAnims.NONE;
    }

    static long animStart(State state) {
        if (state.move != null) {
            return state.moveStart;
        }
        if (state.flurryStart >= 0) {
            return state.flurryEnd >= 0 ? state.flurryEnd : state.flurryStart;
        }
        if (state.quickStart >= 0) {
            return state.quickStart;
        }
        if (state.releaseStart >= 0) {
            return state.releaseStart;
        }
        if (state.chargeStart >= 0) {
            return state.chargeStart;
        }
        if (state.clashStart >= 0) {
            return state.clashStart;
        }
        if (state.drawStart >= 0) {
            return state.drawStart;
        }
        if (state.sheathingUntil >= 0) {
            return state.sheathingUntil - SwordRules.sheatheTicks(state.katana);
        }
        return state.idleSince;
    }

    static S2CSword message(ServerPlayer player, State state) {
        return new S2CSword(player.m_19879_(), state.katana == null ? -1 : state.katana.ordinal(), anim(state),
            (int) (animStart(state) & 0x3FFFFFFF));
    }

    /** Tells everyone near (and the player) when what they see changed. */
    static void sync(ServerPlayer player, State state) {
        int katana = state.katana == null ? -1 : state.katana.ordinal();
        int anim = anim(state);
        long start = animStart(state);
        if (katana != state.sentKatana || anim != state.sentAnim || (anim != SwordAnims.NONE && start != state.sentStart)) {
            state.sentKatana = katana;
            state.sentAnim = anim;
            state.sentStart = start;
            PieceNetwork.around(player, message(player, state));
        }
    }

    // --- input -------------------------------------------------------------------------------------------------------------------

    /** One input from the client ({@link C2SSword}). */
    public static void input(ServerPlayer player, int action) {
        State state = state(player);
        scan(player, state);
        long now = now(player);
        if (action == C2SSword.CANCEL) {
            state.drawCharge = false;
            state.flurryLet = true;
            if (state.chargeStart >= 0) {
                state.chargeStart = -1;
                state.iai = false;
                state.idleSince = now;
                sync(player, state);
            }
            return;
        }
        if (action == C2SSword.WIFI_RELEASE) {
            HakiQuick.wifiRelease(player);
            return;
        }
        if (action == C2SSword.WIFI) {
            if (!Clashes.staggered(player, now) && !SoruMoves.ikoku(player) && !NikaRules.alone(player)) {
                HakiQuick.wifi(player); // 5.5.2: the Swordsman's N, WiFi Haki (no quick slot: K, L and H have no key any more)
            }
            return;
        }
        if (action != C2SSword.RELEASE && Clashes.staggered(player, now)) {
            return; // 2.3.6: knocked back by a clash, nothing new until it has passed
        }
        if (action != C2SSword.RELEASE && SoruMoves.ikoku(player)) {
            return; // 5.3.5: Ikoku Sovereignty's swing is Napoleon's blade's until it ends
        }
        if ((action == C2SSword.PRESS || action == C2SSword.CHARGE || action == C2SSword.QUICK_DRAW) && !CombatActions.styleMay(player)) {
            return; // the fruit's move has not handed over yet, or a fruit key is held (style/ActionGate)
        }
        if (!ready(player, state)) {
            if (action == C2SSword.RELEASE && state.chargeStart >= 0) {
                // a charge that can no longer be thrown (the blade lost, the Style preset no longer reached) is given up, never left held
                state.chargeStart = -1;
                state.iai = false;
                state.drawCharge = false;
                state.idleSince = now;
                sync(player, state);
            }
            return;
        }
        switch (action) {
            case C2SSword.PRESS -> press(player, state, now);
            case C2SSword.CHARGE -> charge(player, state, now);
            case C2SSword.RELEASE -> release(player, state, now);
            case C2SSword.QUICK_DRAW -> quick(player, state, now);
            default -> {
            }
        }
        sync(player, state);
    }

    /** Sheathed now? (2.2.1: or being sheathed with the blade already home in the saya; while it is still in the hand, it is not). */
    static boolean sheathed(State state, long now) {
        if (!state.drawn) {
            return true;
        }
        if (state.sheathingUntil < 0) {
            return false;
        }
        return !SwordAnims.drawn(SwordAnims.SHEATHE, now - (state.sheathingUntil - SwordRules.sheatheTicks(state.katana)), state.katana);
    }

    /**
     * 2.2.1: a cut or the charge asked for with the blade in its saya starts the slow draw instead ({@link SwordRules#DRAW_TICKS});
     * true if it did (or one is under way): what was asked for waits for its end. The quick draw never waits.
     */
    static boolean drawFirst(State state, long now) {
        if (state.drawStart >= 0) {
            return true;
        }
        if (!sheathed(state, now)) {
            if (state.sheathingUntil >= 0) {
                state.sheathingUntil = -1; // still in the hand: it carries on from where the blade is
            }
            return false;
        }
        if (state.owner != null) {
            ConquerorAura.drew(state.owner); // 2.9.1: a Conqueror's blade drawn bursts with lightning
        }
        state.drawStart = now;
        state.drawCut = false;
        state.drawCharge = false;
        state.sheathingUntil = -1;
        state.drawn = true;
        return true;
    }

    /**
     * 3.8.7 (the Mace: slow to cock back, fast on the swing): a mace's next blow waits {@link #MACE_CHAIN} ticks more
     * than a blade's to follow the one before, and {@link #MACE_REST} after a string ends: the weight cocked back each time (its swing
     * itself as fast as a blade's).
     */
    static final int MACE_CHAIN = 9;
    static final int MACE_REST = 16;
    /** 3.8.7 (the Mace's hits ragdoll): how long one struck by a mace lies thrown (ticks), and how much harder it is thrown. */
    static final int MACE_DOWN = 30;
    static final double MACE_THROW = 1.8;
    /**
     * After 4.8.2 (the mace without Haki: slower M1s, and a grace period after a stun so that one struck is never stunned again the
     * moment it recovers, which would chain stuns for ever): the blows cocked back longer (MACE_CHAIN 5 to 9, MACE_REST 8 to 16), and after one struck
     * has lain its MACE_DOWN, MACE_GRACE ticks more in which a mace's blow neither knocks it down nor slows it ({@link #GRACE}: when
     * each one's grace ends, the server's clock).
     */
    static final int MACE_GRACE = 40;
    static final Map<java.util.UUID, Long> GRACE = WorldMemory.of(new java.util.HashMap<>());
    /** After 4.8.2: with Armament Haki a mace's blow throws this many times as far as a blade's, flat along the swing, no stun. */
    static final double MACE_HAKI_THROW = 4.0;

    static boolean mace(State state) {
        return state != null && state.katana != null && state.katana.category() == Katana.Category.MACE;
    }

    /** 6.8.5: whether {@code state}'s blade is the naginata (Murakumogiri). */
    static boolean naginata(State state) {
        return state != null && state.katana != null && state.katana.category() == Katana.Category.NAGINATA;
    }

    /**
     * 6.8.5: whether the right click brings the weapon down on the ground ahead ({@link #maceSlam}): a Kanabo's, and the naginata's
     * (the Kanabo's slam with no Thunder Bagua; with Armament Haki its own short, wide flying slash besides: {@link #naginataSlash}).
     */
    static boolean slams(State state) {
        return mace(state) || naginata(state);
    }

    /**
     * 3.9.3: a mace swings far slower than a blade: its own cuts (its "_mace" clips) run {@link SwordRules#MACE_SLOW}
     * times slower than a blade's: their clips are written that much longer (tools/sword_anims.py), and the server reads the move's own
     * tick (its cut windows, its blade's path, its sounds, its clash window) on a clock that runs that much slower. 1 for everything else
     * (a cut the mace plays as the katanas do keeps their pace: its clip is theirs). The naginata's cuts run
     * {@link SwordRules#NAGINATA_SLOW} times slower, with Haki or without.
     */
    static int slow(State state) {
        if (naginata(state)) {
            return state.move != null && SwordAnims.heavy(SwordAnims.name(SwordAnims.of(state.move), state.katana)) ? SwordRules.NAGINATA_SLOW : 1;
        }
        // after 4.8.2: with Armament Haki the mace's cuts keep a blade's pace (its clips played as fast: the client's "_mace_haki")
        return mace(state) && !fastMace(state) && state.move != null && SwordAnims.slowed(SwordAnims.name(SwordAnims.of(state.move), state.katana))
            ? SwordRules.MACE_SLOW : 1;
    }

    /**
     * After 4.8.2, a mace's cuts at a blade's pace with Armament Haki (no cock-back, no slow clock): Kaido's club's. 5.3.3: never
     * Napoleon's (a very big blade, slow even with Haki): with Haki his blows still throw far and do not stun, at the heavy pace ({@link SwordAnims#paced}).
     */
    static boolean fastMace(State state) {
        return state.hakiMace && SwordAnims.paced(state.katana);
    }

    /** The move's own tick {@code now} (its clip's tick: slowed for a mace). */
    static int moveTick(State state, long now) {
        return (int) ((now - state.moveStart) / slow(state));
    }

    static void press(ServerPlayer player, State state, long now) {
        if (state.chargeStart >= 0 || state.releaseStart >= 0 || state.quickStart >= 0 || state.iaiPending || state.flurryStart >= 0) {
            return;
        }
        if (mace(state) && state.move == null && now < state.lastEnd + MACE_REST
            && (!HakiData.flag(player, "armamentOn") || !SwordAnims.paced(state.katana))) {
            return; // 3.8.7: the mace cocked back again first (not with Armament Haki: after 4.8.2, way faster; 5.3.3: Napoleon always)
        }
        if (state.move == null && drawFirst(state, now)) {
            if (now - state.drawStart > 0) {
                state.drawCut = true; // pressed again while drawing: the first cut the moment the blade is out
            }
            return;
        }
        if (state.move != null) {
            if (state.bufferedAt < 0) {
                long at = SwordCombo.buffered(state.move, state.moveStart, now, slow(state));
                if (mace(state) && at >= now && !fastMace(state)) {
                    at += MACE_CHAIN; // 3.8.7: the next blow of a mace cocked slowly (not with Armament Haki)
                }
                if (naginata(state) && at >= now) {
                    at += SwordRules.NAGINATA_CHAIN; // the shaft comes back up to the shoulder first
                }
                if (at > now) {
                    state.bufferedAt = at; // one kept, thrown at the cancel tick
                } else if (at == now) {
                    begin(player, state, now);
                }
            }
            return;
        }
        begin(player, state, now);
    }

    /** The next cut of the string, from the player's movement now. */
    static void begin(ServerPlayer player, State state, long now) {
        boolean sheathed = sheathed(state, now);
        SwordMove.Branch branch = SwordCombo.branch(player.m_20096_(), state.speed);
        if (state.move != null) {
            state.last = state.move;
            state.lastEnd = now;
        }
        SwordMove move = SwordCombo.next(branch, sheathed, state.last, state.lastEnd, now);
        state.move = move;
        state.moveStart = now;
        state.hakiMace = mace(state) && HakiData.flag(player, "armamentOn");
        state.bufferedAt = -1;
        state.sheathingUntil = -1;
        state.drawn = true;
        state.struck.clear();
        for (int i = 0; i < move.cuts().length; i++) {
            state.struck.add(new HashSet<>());
        }
        if (!move.draw() && move.branch() == branch && state.last != null) {
            Impact.combo(player, move.display());
        }
    }

    static void charge(ServerPlayer player, State state, long now) {
        if (state.chargeStart >= 0 || state.releaseStart >= 0 || state.quickStart >= 0 || state.move != null || state.iaiPending
            || state.flurryStart >= 0) {
            return;
        }
        if (iai(state)) {
            iaiHold(player, state, now);
            return;
        }
        if (flurries(state)) {
            flurry(player, state, now);
            return;
        }
        if (drawFirst(state, now)) {
            state.drawCharge = true; // held through the draw: the charge begins the moment the blade is out
            state.drawCut = false;
            return;
        }
        boolean haki = HakiData.flag(player, "armamentOn");
        // 2.5.4: the Haki slash cools for 30 seconds; meanwhile the charge is a steel cut (on its own cooldown), the slash's wait shown
        boolean op = OpMode.on(player); // 3.6.2: no cooldowns in op mode
        if (haki && mace(state) && now < state.slashReady && !op) {
            return;
        }
        boolean cooling = haki && now < state.slashReady && !op;
        long ready = haki && !cooling ? state.slashReady : state.cutReady;
        if (now < ready && !op) {
            return;
        }
        state.chargeDrew = sheathed(state, now);
        state.chargeStart = now;
        state.drawn = true;
        state.sheathingUntil = -1;
    }

    static void release(ServerPlayer player, State state, long now) {
        state.drawCharge = false;
        state.flurryLet = true; // (a flurry runs to the end of the slash it is in)
        if (state.chargeStart < 0) {
            return;
        }
        if (state.iai) {
            iaiGo(player, state, now);
            return;
        }
        long held = now - state.chargeStart;
        state.chargeStart = -1;
        double charge = SwordRules.charge(held, PieceConfig.chargeMax());
        boolean haki = HakiData.flag(player, "armamentOn");
        if (haki && !BladeServer.opens(player, state.katana, com.hexhaki.piece.sword.BladeMastery.SLASH)) {
            // 6.7.4: the flying slash (a Kanabo's Thunder Bagua) opens with the blade's own mastery: before it, a coated steel cut
            BladeServer.refuse(player, state.katana, com.hexhaki.piece.sword.BladeMastery.SLASH);
            haki = false;
        }
        if (haki) {
            double cost = SwordRules.lerp(PieceConfig.get(PieceConfig.SLASH_COST_MIN, SwordRules.SLASH_COST_MIN),
                PieceConfig.get(PieceConfig.SLASH_COST_MAX, SwordRules.SLASH_COST_MAX), charge);
            if (now < state.slashReady && !OpMode.on(player)) {
                haki = false; // 2.5.4: still cooling (told as the charge began): a steel cut
            } else if (!HakiData.consume(player, (float) cost)) {
                haki = false;
            } else {
                HakiServerController.sync(player);
            }
        }
        state.releaseStart = now;
        state.releaseCharge = charge;
        state.releaseHaki = haki;
        state.releaseRyou = haki && HakiData.flag(player, "acocOn");
        state.releaseColor = haki ? RyouServer.color(player) : 0;
        // 5.3.4: Napoleon's right click becomes Conquest of the Sea once the Conqueror's Haki and Ryou are unlocked:
        // Napoleon let go with Armament Haki paid for, Ryou on and the Conqueror's Haki awakened
        state.conquest = haki && state.katana == Katana.NAPOLEON && ConquerorAura.awakened(player);
        state.aim = player.m_20154_();
        state.releaseStruck.clear();
        if (state.conquest) {
            // 5.3.7: its sound was not heard before; heard now: this message comes between ticks, and the swing's
            // first tick ticked is its first, never its 0th
            ConquestServer.begin(player);
        }
        if (OpMode.on(player)) {
            return; // 3.6.2: no cooldowns in op mode
        }
        double swift = BladeServer.cooldown(player, state.katana); // 6.7.4: Swift Hand
        if (haki) {
            state.slashReady = now + Math.round(PieceConfig.get(PieceConfig.SLASH_COOLDOWN, SwordRules.SLASH_COOLDOWN) * swift);
        } else {
            state.cutReady = now + Math.round(PieceConfig.get(PieceConfig.CUT_COOLDOWN, SwordRules.CUT_COOLDOWN) * swift);
        }
    }

    static void quick(ServerPlayer player, State state, long now) {
        if (state.chargeStart >= 0 || state.releaseStart >= 0 || state.quickStart >= 0 || state.move != null || state.iaiPending
            || state.flurryStart >= 0) {
            return;
        }
        if (state.katana != null && state.katana.stays() && (sheathed(state, now) || state.drawStart >= 0)) {
            return; // a blade that stays out is never drawn mid-fight: the quick draw waits for its own draw to finish
        }
        if (now < state.quickReady && !OpMode.on(player)) {
            return;
        }
        // the quick draw never waits: from the saya (or half drawn), straight down the line
        state.quickDrew = sheathed(state, now) || state.drawStart >= 0 && !SwordAnims.drawn(SwordAnims.DRAW, now - state.drawStart, state.katana);
        if (state.quickDrew) {
            ConquerorAura.drew(player); // 2.9.1
        }
        state.drawStart = -1;
        state.drawCut = false;
        state.drawCharge = false;
        state.quickStart = now;
        state.quickIai = false;
        state.quickReady = OpMode.on(player) ? now : now + Math.round(QUICK_COOLDOWN * BladeServer.cooldown(player, state.katana)); // 3.6.2: no cooldown in op mode; 6.7.4: Swift Hand
        state.quickLast = player.m_20182_();
        state.quickStruck.clear();
        state.drawn = true;
        state.sheathingUntil = -1;
    }

    // --- the flurry (the right click of every saber) ----------------------------------------------------------------------------------

    /** Whether the right click of {@code state}'s blade is the flurry: every saber. */
    static boolean flurries(State state) {
        return state != null && state.katana != null && state.katana.category() == Katana.Category.SABER;
    }

    /** The right button held: the slashes begin (from the scabbard, once the blade is out). */
    static void flurry(ServerPlayer player, State state, long now) {
        if (now < state.flurryReady && !OpMode.on(player)) {
            return;
        }
        if (drawFirst(state, now)) {
            state.drawCharge = true; // held through the draw: they begin the moment the blade is out
            state.drawCut = false;
            return;
        }
        state.flurryStart = now;
        state.flurryLet = false;
        state.flurryEnd = -1;
        state.flurryStruck.clear();
        state.drawn = true;
        state.sheathingUntil = -1;
    }

    /**
     * The flurry this tick: every {@link SwordRules#FLURRY_STEP} ticks a new slash, each cutting whoever its blade passes through once and
     * holding nobody; let go (or held as long as it goes), the last cut, wide and harder, which another blow can meet. The legs are free.
     */
    static void tickFlurry(ServerPlayer player, State state, long now) {
        float scale = edge(state) * PieceRules.masteryDamage(mastery(player));
        double extend = SwordRules.extend(state.katana) + reach(state);
        if (state.flurryEnd >= 0) {
            int tick = (int) (now - state.flurryEnd);
            if (tick >= SwordRules.FLURRY_END) {
                state.flurryStart = -1;
                state.flurryEnd = -1;
                state.idleSince = now;
                return;
            }
            if (tick >= SwordRules.FLURRY_END_FROM && tick <= SwordRules.FLURRY_END_TO) {
                if (Clashes.landing(player, now, other -> FruitUtil.foe(player, other))) {
                    return;
                }
                sweep(player, SwordAnims.name(SwordAnims.FLURRY_END, state.katana), tick, extend, state.flurryStruck, SwordRules.FLURRY_LAST * scale,
                    Hit.Weight.HEAVY, 0.7, 0.15, 10, other -> FruitUtil.foe(player, other), StyleCombat.style(player));
                if (tick == SwordRules.FLURRY_END_TO) {
                    ConquerorAura.mixed(player, ahead(player, 1.6), 2.0, 4, -1.0); // POINT ONE: the Conqueror's lightning (visual only)
                }
            }
            return;
        }
        int tick = (int) (now - state.flurryStart);
        int slashing = tick - SwordRules.FLURRY_IN;
        if (slashing > 0) {
            if ((slashing - 1) % SwordRules.FLURRY_STEP == 0) {
                state.flurryStruck.clear(); // (its lightning runs on the blade itself: client/sword/HakiDraw.held)
            }
            sweep(player, SwordAnims.name(SwordAnims.FLURRY, state.katana), (int) SwordAnims.frame(SwordAnims.FLURRY, tick), extend, state.flurryStruck,
                SwordRules.FLURRY_DAMAGE * scale, Hit.Weight.LIGHT, 0.03, 0.0, 0, other -> FruitUtil.foe(player, other), StyleCombat.style(player));
        }
        if (slashing >= SwordRules.FLURRY_LEAST && slashing % SwordRules.FLURRY_STEP == 0 && (state.flurryLet || slashing >= SwordRules.FLURRY_MOST)) {
            state.flurryEnd = now;
            state.flurryStruck.clear();
            state.flurryReady = OpMode.on(player) ? now
                : now + Math.round(SwordRules.FLURRY_COOLDOWN * BladeServer.cooldown(player, state.katana));
        }
    }

    /** The point {@code far} blocks ahead of {@code player}'s chest. */
    static Vec3 ahead(ServerPlayer player, double far) {
        return player.m_20182_().m_82520_(0.0, 1.1, 0.0).m_82549_(StyleCombat.facing(player).m_82490_(far));
    }

    // --- 4.8.8: the iai (the right click of every katana) ---------------------------------------------------------------------------

    /** Whether the right click of {@code state}'s blade is the iai: every katana (a saber has its flurry, Yoru its slash, the mace its slam). */
    static boolean iai(State state) {
        return state != null && state.katana != null && state.katana.category() == Katana.Category.KATANA;
    }

    /** How far the iai's dash runs, {@code charge} (0 a tap, 1 held full) into the hold. */
    static double iaiDistance(double charge) {
        return IAI_NEAR + (IAI_FAR - IAI_NEAR) * Math.max(0.0, Math.min(1.0, charge));
    }

    /** What the iai's cut does to each one marked, {@code charge} into the hold (before the blade's edge, mastery and Haki). */
    static float iaiDamage(double charge) {
        return (float) (IAI_MIN + (IAI_MAX - IAI_MIN) * Math.max(0.0, Math.min(1.0, charge)));
    }

    /** The right button held: the iai's stance, on the spot (from the saya, or with the blade out). */
    static void iaiHold(ServerPlayer player, State state, long now) {
        if (state.drawStart >= 0) {
            state.drawCharge = true; // a blade being drawn (an M1's draw): the stance the moment it is out
            state.drawCut = false;
            return;
        }
        if (now < state.iaiReady && !OpMode.on(player)) {
            return;
        }
        boolean fromSaya = sheathed(state, now);
        if (fromSaya) {
            state.drawn = false; // home in the saya (a sheathing that had reached its click): it stays there until the dash
        }
        state.sheathingUntil = -1;
        state.chargeDrew = fromSaya;
        state.chargeStart = now;
        state.iai = true;
    }

    /** Let go: the quick draw's dash, as long as the stance was held, along the look as it was let go. */
    static void iaiGo(ServerPlayer player, State state, long now) {
        long held = now - state.chargeStart;
        state.chargeStart = -1;
        state.iai = false;
        double charge = SwordRules.charge(held, PieceConfig.chargeMax());
        state.iaiCharge = charge;
        state.iaiDistance = iaiDistance(charge);
        state.iaiMarked.clear();
        state.iaiPending = false;
        Vec3 look = StyleCombat.facing(player);
        Vec3 flat = new Vec3(look.f_82479_, 0.0, look.f_82481_);
        state.iaiWay = flat.m_82553_() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : flat.m_82541_();
        state.iaiFrom = player.m_20182_();
        state.quickDrew = state.chargeDrew;
        if (state.quickDrew) {
            ConquerorAura.drew(player); // 2.9.1
        }
        state.drawStart = -1;
        state.drawCut = false;
        state.drawCharge = false;
        state.quickStart = now;
        state.quickIai = true;
        state.quickLast = player.m_20182_();
        state.quickStruck.clear();
        state.drawn = true;
        state.sheathingUntil = -1;
        state.iaiReady = OpMode.on(player) ? now : now + IAI_COOLDOWN; // 3.6.2: no cooldown in op mode
    }

    /** Ticks from {@code tick} of the iai's dash to the sheathing's click (when the cut lands). */
    static int iaiClickIn(State state, int tick) {
        int click = BladePaths.sheathTick(SwordAnims.name(SwordAnims.SHEATHE, state.katana));
        return Math.max(0, IAI_QUICK_END - tick) + (click < 0 ? SwordRules.sheatheTicks(state.katana) : click) + 1;
    }

    /** The iai's dash: the quick draw's clip, the run as long as it was held; everything passed through marked and held still. */
    static void tickIai(ServerPlayer player, State state, long now) {
        int tick = (int) (now - state.quickStart);
        if (tick >= IAI_QUICK_END) {
            // the finish held a moment, then the blade flicked clean and slid home: the cut waits for the guard's click (tick)
            state.quickStart = -1;
            state.quickIai = false;
            state.iaiPending = true;
            state.sheathingUntil = now + SwordRules.sheatheTicks(state.katana);
            state.idleSince = now;
            root(player);
            return;
        }
        Vec3 way = state.iaiWay;
        if (tick >= 3 && tick <= 6) {
            double step = state.iaiDistance / 4.0;
            StyleCombat.push(player, new Vec3(way.f_82479_ * step, Math.min(player.m_20184_().f_82480_, 0.0), way.f_82481_ * step));
            player.f_19789_ = 0.0F;
            if (tick == 3) {
                PieceNetwork.around(player, new S2CSwordFx(S2CSwordFx.RUSH, player.m_20185_(), player.m_20186_(), player.m_20189_(),
                    way.f_82479_, state.iaiDistance, way.f_82481_, light(player, state.katana)));
                // POINT ONE: with the Conqueror's Haki and Ryou on, its lightning off the body as it goes (visual only)
                ConquerorAura.mixed(player, player.m_20182_().m_82520_(0.0, 1.0, 0.0), 2.2, 4, -1.0);
            }
        } else if (tick == 7) {
            StyleCombat.push(player, new Vec3(way.f_82479_ * 0.1, player.m_20184_().f_82480_, way.f_82481_ * 0.1));
        } else {
            root(player);
        }
        if (tick >= 3 && tick <= 8 && Clashes.landing(player, now, other -> FruitUtil.foe(player, other))) {
            return; // 2.3.6: the dash met a blow coming back at it
        }
        if (tick >= 3) {
            // the whole line run so far (a late movement packet never lets one slip by), within the flung blade's reach of it
            for (LivingEntity other : crossed(player, state.iaiFrom, player.m_20182_(), 1.7 + reach(state), state.iaiMarked,
                o -> FruitUtil.foe(player, o))) {
                state.iaiMarked.add(other.m_19879_());
                int hold = iaiClickIn(state, tick) + 2;
                if (other instanceof ServerPlayer held) {
                    PieceNetwork.sendTo(held, new com.hexhaki.piece.network.S2CHold(hold));
                } else {
                    other.m_7292_(new MobEffectInstance(MobEffects.f_19597_, hold, 9, false, false, false));
                }
            }
        }
        state.quickLast = player.m_20182_();
    }

    /** The guard's click: everyone the dash passed through takes the cut at once. */
    static void iaiCut(ServerPlayer player, State state, long now) {
        state.iaiPending = false;
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            state.iaiMarked.clear();
            return;
        }
        float damage = iaiDamage(state.iaiCharge) * edge(state) * PieceRules.masteryDamage(mastery(player));
        DamageSource source = StyleCombat.style(player);
        Vec3 way = state.iaiWay;
        // 5.4.0: the line run is cut through the ships on it too
        Vec3 runFrom = state.iaiFrom.m_82520_(0.0, 1.0, 0.0);
        ShipStrikes.line(player, runFrom, runFrom.m_82549_(way.m_82490_(state.iaiDistance)), 1.7 + reach(state), damage);
        int landed = 0;
        for (int id : new ArrayList<>(state.iaiMarked)) { // (a death may drop the iai itself: over a copy)
            if (!(level.m_6815_(id) instanceof LivingEntity other) || !other.m_6084_() || other.m_20280_(player) > IAI_LEASH * IAI_LEASH) {
                continue;
            }
            if (!(other instanceof ServerPlayer)) {
                other.m_21195_(MobEffects.f_19597_); // let go of where it was held: the cut's own stun follows
            }
            Vec3 c = StyleCombat.middle(other);
            if (strike(player, other, damage, Hit.Weight.FINISHER, way.m_82490_(0.25).m_82520_(0.0, 0.12, 0.0), IAI_STUN, source, c, way)) {
                landed++;
                // POINT ONE: the Conqueror's lightning out of every body cut (with Ryou on; visual only)
                ConquerorAura.mixed(player, c, 1.8, 3, -1.0);
            }
        }
        state.iaiMarked.clear();
        if (landed > 0) {
            PieceSounds.play(player, SwordSounds.of(SwordSounds.SHING, state.katana), 1.0F, SwordSounds.pitch(state.katana) * 0.9F);
        }
    }

    /**
     * 4.8.8: {@code player} held on the spot this tick (the iai's stance, and from its dash's end to the sheathing's click): their
     * movement keys taken (network/S2CHold, client/haki/ReleaseHold, as the Conqueror's release does: no slowness, whose speed would
     * narrow the view), and on the ground what speed they had stopped.
     */
    static void root(ServerPlayer player) {
        PieceNetwork.sendTo(player, new com.hexhaki.piece.network.S2CHold(3));
        if (player.m_20096_()) {
            StyleCombat.push(player, new Vec3(0.0, Math.min(0.0, player.m_20184_().f_82480_), 0.0));
        }
    }

    /** Every sword action dropped at once, the katana back in its saya (combat mode off, the style changed, death...). */
    public static void stop(ServerPlayer player) {
        State state = STATES.get(player.m_20148_());
        if (state != null) {
            reset(state);
            sync(player, state);
        }
    }

    /**
     * The blade put away as the fight ends: whatever is in the hand goes back where it is worn (its full sheathe) when its wielder is no
     * longer ready (another slot, the fruit's keys), and stays in the hand if they are again before it is home. A blade that stays out
     * ({@link Katana#stays}: worn on the back) is besides drawn, its full draw, the moment its wielder is ready, and never sheathed for
     * being idle.
     */
    static void legend(ServerPlayer player, State state, long now) {
        if (state.katana == Katana.NAPOLEON) {
            // 5.3.2: Napoleon's blade came out of his crown in the hand (the X's own transformation, server/NapoleonServer): there is
            // nothing to draw him from and nothing to put him back on, so he is simply out while he fights (put away, the tick drops it)
            if (ready(player, state) && !state.drawn && state.drawStart < 0) {
                state.drawn = true;
                state.stowing = false;
                state.sheathingUntil = -1;
                state.idleSince = now;
            }
            return;
        }
        if (ready(player, state)) {
            if (state.stowing) {
                state.stowing = false;
                state.idleSince = now;
                if (state.sheathingUntil >= 0 && !sheathed(state, now)) {
                    state.sheathingUntil = -1; // back in the fight before it was put away: it stays in the hand
                } else if (state.sheathingUntil >= 0) {
                    state.sheathingUntil = -1;
                    state.drawn = false;
                }
            }
            if (state.katana.stays() && !state.drawn && state.drawStart < 0) {
                drawFirst(state, now);
            }
            return;
        }
        if (state.drawn && !state.stowing && player.m_6084_()) {
            if (sheathed(state, now) || state.drawStart >= 0 && !SwordAnims.drawn(SwordAnims.DRAW, now - state.drawStart, state.katana)) {
                reset(state); // still in its saya, or home again already
                return;
            }
            boolean going = state.sheathingUntil >= 0; // on its way home: it goes on from there
            // out of the fight: everything dropped, the blade put back where it is worn, slowly
            state.drawStart = -1;
            state.drawCut = false;
            state.drawCharge = false;
            state.move = null;
            state.bufferedAt = -1;
            state.chargeStart = -1;
            state.releaseStart = -1;
            state.quickStart = -1;
            state.flurryStart = -1;
            state.flurryEnd = -1;
            dropIai(state);
            state.stowing = true;
            state.sheathingUntil = going ? state.sheathingUntil : now + SwordRules.sheatheTicks(state.katana);
        }
    }

    static void reset(State state) {
        state.clashStart = -1;
        state.stowing = false;
        state.drawStart = -1;
        state.drawCut = false;
        state.drawCharge = false;
        state.move = null;
        state.bufferedAt = -1;
        state.chargeStart = -1;
        state.releaseStart = -1;
        state.quickStart = -1;
        state.flurryStart = -1;
        state.flurryEnd = -1;
        dropIai(state);
        state.sheathingUntil = -1;
        state.drawn = false;
    }

    /** 4.8.8: the iai given up (held, running or waiting for its click): nobody marked is cut. */
    static void dropIai(State state) {
        state.iai = false;
        state.quickIai = false;
        state.iaiPending = false;
        state.iaiMarked.clear();
    }

    // --- the tick ---------------------------------------------------------------------------------------------------------------

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        State state = state(player);
        double dx = player.m_20185_() - state.lastX;
        double dz = player.m_20189_() - state.lastZ;
        state.speed = state.speed * 0.4 + Math.sqrt(dx * dx + dz * dz) * 0.6;
        state.lastX = player.m_20185_();
        state.lastZ = player.m_20189_();
        if (player.f_19797_ % SCAN_EVERY == 0) {
            scan(player, state);
        }
        long now = now(player);
        // 5.0.3: the Haki turn-on sound was missed most times; Armament Haki is heard the moment it turns on or off,
        // HexPiece's own (OwnerSounds), with Ryou on or not; with a blade out, its spreading over the blade instead (5.0.2's Sword_Armament_Sound),
        // and again when a blade is drawn with it on. One sound a moment: never both.
        boolean armed = HakiData.flag(player, "armamentOn");
        boolean blade = state.katana != null && (state.drawn || state.drawStart >= 0);
        if (armed && (!state.armed || blade && !state.coated)) {
            if (blade) {
                PieceSounds.play(player, com.hexhaki.piece.OwnerSounds.SWORD_ARMAMENT, 1.0F, SwordSounds.pitch(state.katana));
            } else {
                PieceSounds.play(player, com.hexhaki.piece.OwnerSounds.ARMAMENT_ON, 1.0F, 1.0F);
            }
        } else if (!armed && state.armed) {
            PieceSounds.play(player, com.hexhaki.piece.OwnerSounds.ARMAMENT_OFF, 0.8F, 1.0F);
        }
        state.armed = armed;
        state.coated = armed && blade;
        try {
            tick(player, state, now);
        } finally {
            hear(player, state, now);
            sync(player, state);
        }
    }

    /** 2.2.9: the beats of what the sword is doing now (the draw's slide and ring, each cut's swing...), heard by everyone near. */
    static void hear(ServerPlayer player, State state, long now) {
        long start = animStart(state);
        long clip = start + (now - start) / slow(state); // 3.9.3: a slowed mace's beats on its clip's clock
        for (SwordSounds.Beat beat : state.heard.advance(anim(state), start, clip, state.katana)) {
            PieceSounds.play(player, beat);
        }
    }

    static void tick(ServerPlayer player, State state, long now) {
        if (state.katana != null) {
            legend(player, state, now);
        }
        boolean busy = state.drawn || state.drawStart >= 0 || state.move != null || state.chargeStart >= 0 || state.releaseStart >= 0
            || state.quickStart >= 0 || state.flurryStart >= 0;
        if (!busy) {
            return;
        }
        if (!ready(player, state)) {
            if (state.stowing && state.katana != null && player.m_6084_() && now < state.sheathingUntil) {
                return; // the blade going back where it is worn, out of the fight
            }
            reset(state);
            return;
        }
        if (state.clashStart >= 0 && now - state.clashStart >= SwordAnims.duration(SwordAnims.CLASH)) {
            state.clashStart = -1;
            state.idleSince = now;
        }
        if (state.move != null) {
            tickMove(player, state, now);
        }
        if (state.flurryStart >= 0) {
            tickFlurry(player, state, now);
        }
        if (state.releaseStart >= 0) {
            tickRelease(player, state, now);
        }
        if (state.chargeStart >= 0 && mace(state) && HakiData.flag(player, "armamentOn") && (now - state.chargeStart) % BAGUA_CRACKLE == 0) {
            // after 4.8.2: Thunder Bagua held: lightning crackling off the club cocked behind (more as the hold gathers)
            double held = Math.min(1.0, (now - state.chargeStart) / (double) PieceConfig.chargeMax());
            Vec3 look = StyleCombat.facing(player);
            Vec3 flat = new Vec3(look.f_82479_, 0.0, look.f_82481_);
            flat = flat.m_82553_() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : flat.m_82541_();
            Vec3 right = new Vec3(-flat.f_82481_, 0.0, flat.f_82479_);
            Vec3 club = player.m_20182_().m_82549_(flat.m_82490_(-0.9)).m_82549_(right.m_82490_(0.5)).m_82520_(0.0, 0.8, 0.0);
            ConquerorAura.bolts(player, club, 1.0 + 1.2 * held, 1 + (int) (3 * held), -0.8, 0.7 + 0.6 * held);
            // 5.0.3: no old charge or crackle as it gathers (the recorded Thunder Bagua is heard as the blow lands)
        }
        if (state.quickStart >= 0) {
            tickQuick(player, state, now);
        }
        if (state.chargeStart >= 0 && state.iai) {
            root(player); // 4.8.8: the stance is held on the spot
        }
        if (state.iaiPending) {
            // 4.8.8: rooted while the blade is flicked clean and slid home; at the guard's click, the cut
            root(player);
            if (state.sheathingUntil < 0 || sheathed(state, now)) {
                iaiCut(player, state, now);
            }
        }
        if (state.drawStart >= 0 && now - state.drawStart >= SwordRules.drawTicks(state.katana)) {
            // fully drawn: now (and only now) the blade can be used
            state.drawStart = -1;
            state.idleSince = now;
            if (state.drawCharge) {
                state.drawCharge = false;
                charge(player, state, now);
            } else if (state.drawCut) {
                state.drawCut = false;
                begin(player, state, now);
            }
        }
        boolean acting = state.drawStart >= 0 || state.move != null || state.chargeStart >= 0 || state.releaseStart >= 0
            || state.quickStart >= 0 || state.flurryStart >= 0;
        if (state.drawn && !acting && state.sheathingUntil < 0 && !state.katana.stays()
            && now - state.idleSince >= Math.round(PieceConfig.get(PieceConfig.SHEATHE_DELAY, SwordRules.SHEATHE_DELAY))) {
            state.sheathingUntil = now + SwordRules.sheatheTicks(state.katana);
        }
        if (state.sheathingUntil >= 0 && now >= state.sheathingUntil) {
            state.sheathingUntil = -1;
            state.drawn = false;
        }
    }

    static void tickMove(ServerPlayer player, State state, long now) {
        SwordMove move = state.move;
        int tick = moveTick(state, now);
        if (state.bufferedAt >= 0 && now >= state.bufferedAt) {
            begin(player, state, now);
            return;
        }
        if (tick >= move.duration()) {
            state.last = move;
            state.lastEnd = now;
            state.move = null;
            state.idleSince = now;
            return;
        }
        if ((now - state.moveStart) % slow(state) == 0) {
            StyleCombat.carry(player, move.motion(), tick); // a slowed mace steps once a tick of its clip, not twice
        }
        SwordMove.Cut[] cuts = move.cuts();
        if (move.cutAt(tick) >= 0 && Clashes.landing(player, now, other -> FruitUtil.foe(player, other))) {
            return; // 2.3.6: the cut met a blow coming back at it
        }
        for (int i = 0; i < cuts.length; i++) {
            SwordMove.Cut cut = cuts[i];
            if (tick >= cut.from() && tick <= cut.to()) {
                float damage = cut.damage() * heft(state) * edge(state) * PieceRules.masteryDamage(mastery(player));
                int landed = sweep(player, SwordAnims.name(SwordAnims.of(move), state.katana), tick, SwordRules.extend(state.katana) + reach(state), state.struck.get(i), damage, cut.weight(), cut.back(),
                    cut.up(), cut.stun(), other -> FruitUtil.foe(player, other), StyleCombat.plain(player));
            }
        }
    }

    static void tickRelease(ServerPlayer player, State state, long now) {
        int tick = (int) (now - state.releaseStart);
        if (state.conquest) {
            if (tick >= com.hexhaki.piece.soru.ConquestRules.SWING) {
                state.releaseStart = -1;
                state.conquest = false;
                state.idleSince = now;
                return;
            }
            ConquestServer.swing(player, state, tick);
            return;
        }
        // 5.3.2: Napoleon's right click is always Kaido's dash at the one it is aimed at
        boolean bagua = mace(state) && (state.releaseHaki || state.katana == Katana.NAPOLEON);
        if (tick >= (bagua ? BAGUA_TICKS : 15)) {
            state.releaseStart = -1;
            state.idleSince = now;
            return;
        }
        if (bagua) {
            thunderBagua(player, state, tick);
            return;
        }
        StyleCombat.carry(player, Motion.lunge(1, 0.45), tick);
        double charge = state.releaseCharge;
        if (slams(state)) {
            maceSlam(player, state, tick);
            return;
        }
        if (state.releaseHaki) {
            if (tick == 2) {
                // 2.2.0: the size grows with the charge squared: a half charge is a big slash, only a full one splits the land
                double grow = charge * charge;
                double height = SwordRules.lerp(PieceConfig.get(PieceConfig.SLASH_HEIGHT_MIN, SwordRules.SLASH_HEIGHT_MIN),
                    PieceConfig.get(PieceConfig.SLASH_HEIGHT_MAX, SwordRules.SLASH_HEIGHT_MAX), grow);
                double range = SwordRules.lerp(PieceConfig.get(PieceConfig.SLASH_RANGE_MIN, SwordRules.SLASH_RANGE_MIN),
                    PieceConfig.get(PieceConfig.SLASH_RANGE_MAX, SwordRules.SLASH_RANGE_MAX), grow);
                double speed = SwordRules.lerp(SwordRules.SLASH_SPEED, SwordRules.SLASH_SPEED_MAX, charge);
                double damage = SwordRules.lerp(PieceConfig.get(PieceConfig.SLASH_DAMAGE_MIN, SwordRules.SLASH_DAMAGE_MIN),
                    PieceConfig.get(PieceConfig.SLASH_DAMAGE_MAX, SwordRules.SLASH_DAMAGE_MAX), charge)
                    * edge(state) * PieceRules.masteryDamage(mastery(player)) * BladeServer.sharpen(player, state.katana);
                Vec3 from = player.m_146892_().m_82549_(state.aim.m_82490_(0.6));
                HakiSlashes.launch(player, from, state.aim, height, range, speed, (float) damage, state.releaseColor, state.releaseRyou,
                    PieceConfig.get(PieceConfig.TERRAIN, true), StyleCombat.style(player), other -> FruitUtil.foe(player, other));
                // 2.2.9: the wave rushing off the blade, louder (and heard farther) the more it was charged
                PieceSounds.play(player, SwordSounds.of(SwordSounds.SLASH, state.katana), (float) (0.8 + 0.6 * charge), SwordSounds.pitch(state.katana));
            }
            return;
        }
        if (tick >= 1 && tick <= 3) {
            if (Clashes.landing(player, now, other -> FruitUtil.foe(player, other))) {
                return; // 2.3.6: the charged cut met a blow coming back at it
            }
            if (tick == 1) {
                Vec3 look = StyleCombat.facing(player);
                PieceNetwork.around(player, new S2CSwordFx(S2CSwordFx.RELEASE, player.m_20185_(), player.m_20186_(), player.m_20189_(),
                    look.f_82479_, charge, look.f_82481_, 0));
            }
            // 2.4.5: the blade's own reach on top (range by sword)
            double extend = SwordRules.lerp(PieceConfig.get(PieceConfig.CUT_REACH_MIN, SwordRules.CUT_REACH_MIN),
                PieceConfig.get(PieceConfig.CUT_REACH_MAX, SwordRules.CUT_REACH_MAX), charge) + reach(state);
            float damage = (float) SwordRules.lerp(PieceConfig.get(PieceConfig.CUT_DAMAGE_MIN, SwordRules.CUT_DAMAGE_MIN),
                PieceConfig.get(PieceConfig.CUT_DAMAGE_MAX, SwordRules.CUT_DAMAGE_MAX), charge) * edge(state)
                * PieceRules.masteryDamage(mastery(player));
            int landed = sweep(player, SwordAnims.name(SwordAnims.RELEASE, state.katana), tick, extend, state.releaseStruck, damage, Hit.Weight.FINISHER, 1.1, 0.25, 16,
                other -> FruitUtil.foe(player, other), StyleCombat.style(player));
        }
    }

    static void tickQuick(ServerPlayer player, State state, long now) {
        if (state.quickIai) {
            tickIai(player, state, now);
            return;
        }
        int tick = (int) (now - state.quickStart);
        if (tick >= 16) {
            state.quickStart = -1;
            state.idleSince = now;
            return;
        }
        Vec3 look = StyleCombat.facing(player);
        if (tick >= 3 && tick <= 6) {
            double step = QUICK_DISTANCE / 4.0;
            StyleCombat.push(player, new Vec3(look.f_82479_ * step, Math.min(player.m_20184_().f_82480_, 0.0), look.f_82481_ * step));
            player.f_19789_ = 0.0F;
            if (tick == 3) {
                boolean lit = sparks(state.katana);
                PieceNetwork.around(player, new S2CSwordFx(lit ? S2CSwordFx.RUSH : S2CSwordFx.QUICK, player.m_20185_(), player.m_20186_(),
                    player.m_20189_(), look.f_82479_, lit ? QUICK_DISTANCE : 0.0, look.f_82481_, lit ? light(player, state.katana) : 0));
            }
        } else if (tick == 7) {
            StyleCombat.push(player, new Vec3(look.f_82479_ * 0.1, player.m_20184_().f_82480_, look.f_82481_ * 0.1));
        }
        if (tick >= 3 && tick <= 8 && Clashes.landing(player, now, other -> FruitUtil.foe(player, other))) {
            return; // 2.3.6: the quick draw met a blow coming back at it
        }
        if (tick >= 3 && tick <= 8) {
            // everything along the line run since last tick, within the flung blade's reach of it, is cut once
            Vec3 from = state.quickLast == null ? player.m_20182_() : state.quickLast;
            Vec3 to = player.m_20182_();
            float damage = QUICK_DAMAGE * edge(state) * PieceRules.masteryDamage(mastery(player));
            int landed = along(player, from, to, 1.7 + reach(state), state.quickStruck, damage, other -> FruitUtil.foe(player, other), StyleCombat.style(player));
        }
        state.quickLast = player.m_20182_();
    }

    /** When {@code player}'s blow begins to cut (the blow itself is over at {@code lands}): its next cut's first tick. */
    static long cuts(ServerPlayer player, long now, long lands) {
        State state = STATES.get(player.m_20148_());
        if (state == null || state.move == null) {
            return lands;
        }
        int k = slow(state);
        for (SwordMove.Cut cut : state.move.cuts()) {
            if (state.moveStart + (long) cut.to() * k >= now) {
                return Math.max(now, state.moveStart + (long) cut.from() * k);
            }
        }
        return lands;
    }

    /**
     * 2.3.6: the cut {@code player}'s sword has on its way {@code now} ({@code ClashBlows}: a move's cut, the charged cut, the quick
     * draw's run), as a clash sees it; or null. The Haki slash flies off on its own and is not a blow here.
     */
    static ClashRules.Blow blow(ServerPlayer player, long now) {
        State state = STATES.get(player.m_20148_());
        if (state == null || state.katana == null) {
            return null;
        }
        float scale = edge(state) * PieceRules.masteryDamage(mastery(player));
        boolean armed = StyleServer.armed(player);
        int ryou = StyleServer.ryou(player);
        double extend = SwordRules.extend(state.katana) + reach(state);
        if (state.move != null) {
            SwordMove move = state.move;
            int tick = moveTick(state, now);
            SwordMove.Cut[] cuts = move.cuts();
            double reach = ClashBlows.bladeReach(SwordAnims.name(SwordAnims.of(move), state.katana), cuts[0].from() - 1,
                cuts[cuts.length - 1].to(), extend, 2.6) + BODY_EDGE;
            ClashBlows.Window window = ClashBlows.sword(move, tick, reach);
            int k = slow(state);
            if (window != null && k > 1) {
                window = new ClashBlows.Window(window.began() * k, window.lands() * k, window.reach(), window.hit(), window.kind(), window.shot());
            }
            return window == null ? null : window.at(state.moveStart, window.hit() * scale * heft(state), armed, ryou);
        }
        if (state.flurryStart >= 0) {
            // its last cut is a blow another can meet; the small slashes before it are too light to stop one
            if (state.flurryEnd < 0) {
                return null;
            }
            double reach = ClashBlows.bladeReach(SwordAnims.name(SwordAnims.FLURRY_END, state.katana), SwordRules.FLURRY_END_FROM - 1,
                SwordRules.FLURRY_END_TO, extend, 2.6) + BODY_EDGE;
            ClashBlows.Window window = ClashBlows.last((int) (now - state.flurryEnd), reach, SwordRules.FLURRY_LAST * scale);
            return window == null ? null : window.at(state.flurryEnd, window.hit(), armed, ryou);
        }
        if (state.releaseStart >= 0 && !state.releaseHaki) {
            double cut = SwordRules.lerp(PieceConfig.get(PieceConfig.CUT_REACH_MIN, SwordRules.CUT_REACH_MIN),
                PieceConfig.get(PieceConfig.CUT_REACH_MAX, SwordRules.CUT_REACH_MAX), state.releaseCharge);
            double reach = ClashBlows.bladeReach(SwordAnims.name(SwordAnims.RELEASE, state.katana), 0, ClashBlows.RELEASE_LANDS, cut, 2.6)
                + BODY_EDGE;
            double damage = SwordRules.lerp(PieceConfig.get(PieceConfig.CUT_DAMAGE_MIN, SwordRules.CUT_DAMAGE_MIN),
                PieceConfig.get(PieceConfig.CUT_DAMAGE_MAX, SwordRules.CUT_DAMAGE_MAX), state.releaseCharge) * scale;
            ClashBlows.Window window = ClashBlows.release((int) (now - state.releaseStart), reach, damage);
            return window == null ? null : window.at(state.releaseStart, damage, armed, ryou);
        }
        if (state.quickStart >= 0) {
            ClashBlows.Window window = ClashBlows.quick((int) (now - state.quickStart), reach(state), QUICK_DAMAGE * scale);
            return window == null ? null : window.at(state.quickStart, QUICK_DAMAGE * scale, armed, ryou);
        }
        return null;
    }

    /** 2.3.6: a body's half width and the sweep's radius: how far past the blade's own reach a body is still cut. */
    static final double BODY_EDGE = SwordRules.RADIUS + 0.3;

    /** {@code player} goes down stunned: the slash they were charging is given up with their blow. */
    static void felled(ServerPlayer player, long now) {
        State state = STATES.get(player.m_20148_());
        if (state == null || state.chargeStart < 0 && !state.drawCharge) {
            return;
        }
        state.chargeStart = -1;
        state.drawCharge = false;
        dropIai(state);
        state.idleSince = now;
        sync(player, state);
    }

    /**
     * 2.3.6: {@code player}'s cut stopped by a clash ({@code Clashes}): the move, the charged cut or the quick draw dropped where it is;
     * {@code recoil}: knocked back (the recoil plays), else simply dropped.
     */
    static void clashed(ServerPlayer player, long now, boolean recoil) {
        State state = STATES.get(player.m_20148_());
        if (state == null || state.move == null && state.releaseStart < 0 && state.quickStart < 0 && state.flurryStart < 0) {
            return;
        }
        if (state.move != null) {
            state.last = state.move;
            state.lastEnd = now;
        }
        state.move = null;
        state.bufferedAt = -1;
        state.releaseStart = -1;
        state.quickStart = -1;
        state.flurryStart = -1;
        state.flurryEnd = -1;
        dropIai(state);
        state.idleSince = now;
        state.clashStart = recoil ? now : -1;
        sync(player, state);
    }

    /** How much harder than a katana's this weapon's cuts land for its weight: a naginata's {@link SwordRules#NAGINATA_HEFT} times. */
    static float heft(State state) {
        return naginata(state) ? SwordRules.NAGINATA_HEFT : 1.0F;
    }

    static float edge(State state) {
        return state.katana == null ? 1.0F : state.katana.edge();
    }

    /** 2.2.7: blocks the held blade's cuts reach past a katana's (Yoru's great sword); 2.4.5: every blade its own ({@link Katana#reach()}). */
    static double reach(State state) {
        return state.katana == null ? 0.0 : state.katana.reach();
    }

    static int mastery(ServerPlayer player) {
        return ProfileServer.of(player).mastery(FightingStyle.SWORDSMAN);
    }

    // --- cutting -------------------------------------------------------------------------------------------------------------------

    /** The blade's point {@code along} (0 base, 1 tip) at {@code time} ticks of {@code path} (6 floats a half tick), player frame. */
    static double[] blade(float[] path, double time, double along, double extend) {
        int samples = path.length / 6;
        double h = Math.max(0.0, Math.min(samples - 1, time * 2.0));
        int a = (int) Math.floor(h);
        int b = Math.min(samples - 1, a + 1);
        double u = h - a;
        double[] base = new double[3];
        double[] tip = new double[3];
        for (int k = 0; k < 3; k++) {
            base[k] = path[a * 6 + k] + (path[b * 6 + k] - path[a * 6 + k]) * u;
            tip[k] = path[a * 6 + 3 + k] + (path[b * 6 + 3 + k] - path[a * 6 + 3 + k]) * u;
        }
        double len = Math.sqrt((tip[0] - base[0]) * (tip[0] - base[0]) + (tip[1] - base[1]) * (tip[1] - base[1])
            + (tip[2] - base[2]) * (tip[2] - base[2]));
        double reach = along * (len + extend);
        double s = len < 1.0E-6 ? 0.0 : reach / len;
        return new double[] {base[0] + (tip[0] - base[0]) * s, base[1] + (tip[1] - base[1]) * s, base[2] + (tip[2] - base[2]) * s};
    }

    /**
     * The cut of {@code animation} from tick {@code tick - 1} to {@code tick}: the blade's swept path (four steps, seven points along
     * the blade and {@code extend} past its tip) placed on the user (its feet and its facing now); every foe it passes through that
     * this window has not hit yet is hit. Returns how many were.
     */
    public static int sweep(LivingEntity user, String animation, int tick, double extend, Set<Integer> struck, float damage,
                            Hit.Weight weight, double back, double up, int stun, Predicate<LivingEntity> foe, DamageSource source) {
        float[] path = BladePaths.of(animation);
        if (path == null) {
            return 0;
        }
        double yaw = Math.toRadians(user.m_146908_());
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        double rx = -Math.cos(yaw);
        double rz = -Math.sin(yaw);
        Vec3 feet = user.m_20182_();
        List<Vec3> points = new ArrayList<>();
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double minZ = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
        double maxZ = -Double.MAX_VALUE;
        for (int step = 0; step <= 4; step++) {
            double time = tick - 1 + step / 4.0;
            for (int j = 0; j <= 7; j++) {
                double[] p = blade(path, time, j / 7.0, extend);
                double x = feet.f_82479_ + rx * p[0] + fx * p[2];
                double y = feet.f_82480_ + p[1];
                double z = feet.f_82481_ + rz * p[0] + fz * p[2];
                points.add(new Vec3(x, y, z));
                minX = Math.min(minX, x);
                minY = Math.min(minY, y);
                minZ = Math.min(minZ, z);
                maxX = Math.max(maxX, x);
                maxY = Math.max(maxY, y);
                maxZ = Math.max(maxZ, z);
            }
        }
        AABB around = new AABB(minX, minY, minZ, maxX, maxY, maxZ).m_82400_(SwordRules.RADIUS + 0.5);
        // 5.4.0: the blade's tip run this tick cuts the ships it meets
        ShipStrikes.line(user, points.get(7), points.get(points.size() - 1), SwordRules.RADIUS + 0.75, damage);
        int landed = 0;
        Vec3 look = StyleCombat.facing(user);
        for (LivingEntity other : user.m_9236_().m_6443_(LivingEntity.class, around,
            e -> e != user && e.m_6084_() && !e.m_5833_() && !struck.contains(e.m_19879_()) && foe.test(e))) {
            AABB body = other.m_20191_().m_82400_(SwordRules.RADIUS);
            Vec3 hitAt = null;
            for (Vec3 p : points) {
                if (body.m_82390_(p)) {
                    hitAt = p;
                    break;
                }
            }
            if (hitAt == null) {
                continue;
            }
            struck.add(other.m_19879_());
            if (strike(user, other, damage, weight, look.m_82490_(back).m_82520_(0.0, up, 0.0), stun, source, hitAt, look)) {
                landed++;
            }
        }
        return landed;
    }

    /** Everything within {@code radius} of the segment from..to (the quick draw's line), not struck yet, is hit. */
    static int along(LivingEntity user, Vec3 from, Vec3 to, double radius, Set<Integer> struck, float damage, Predicate<LivingEntity> foe,
                     DamageSource source) {
        Vec3 run = to.m_82546_(from);
        double length = run.m_82553_();
        Vec3 look = length < 1.0E-6 ? StyleCombat.facing(user) : run.m_82490_(1.0 / length);
        ShipStrikes.line(user, from, to, radius, damage); // 5.4.0: the ships it cuts
        int landed = 0;
        for (LivingEntity other : crossed(user, from, to, radius, struck, foe)) {
            struck.add(other.m_19879_());
            Vec3 c = StyleCombat.middle(other);
            if (strike(user, other, damage, Hit.Weight.HEAVY, look.m_82490_(0.6).m_82520_(0.0, 0.2, 0.0), 14, source, c, look)) {
                landed++;
            }
        }
        return landed;
    }

    /** What the line run from {@code from} to {@code to} passed through (within {@code radius} of it), not in {@code struck}. */
    static List<LivingEntity> crossed(LivingEntity user, Vec3 from, Vec3 to, double radius, Set<Integer> struck, Predicate<LivingEntity> foe) {
        AABB around = new AABB(Math.min(from.f_82479_, to.f_82479_), Math.min(from.f_82480_, to.f_82480_), Math.min(from.f_82481_, to.f_82481_),
            Math.max(from.f_82479_, to.f_82479_), Math.max(from.f_82480_, to.f_82480_) + 2.0, Math.max(from.f_82481_, to.f_82481_))
            .m_82400_(radius + 0.5);
        Vec3 run = to.m_82546_(from);
        double length = run.m_82553_();
        Vec3 look = length < 1.0E-6 ? StyleCombat.facing(user) : run.m_82490_(1.0 / length);
        List<LivingEntity> found = new ArrayList<>();
        for (LivingEntity other : user.m_9236_().m_6443_(LivingEntity.class, around,
            e -> e != user && e.m_6084_() && !e.m_5833_() && !struck.contains(e.m_19879_()) && foe.test(e))) {
            Vec3 c = StyleCombat.middle(other);
            Vec3 rel = c.m_82546_(from);
            double t = length < 1.0E-6 ? 0.0 : Math.max(0.0, Math.min(length, rel.f_82479_ * look.f_82479_ + rel.f_82481_ * look.f_82481_));
            Vec3 closest = from.m_82549_(look.m_82490_(t)).m_82520_(0.0, 1.0, 0.0);
            double dx = c.f_82479_ - closest.f_82479_;
            double dz = c.f_82481_ - closest.f_82481_;
            if (Math.sqrt(dx * dx + dz * dz) > radius + other.m_20205_() * 0.5 || Math.abs(c.f_82480_ - closest.f_82480_) > 2.0) {
                continue;
            }
            found.add(other);
        }
        return found;
    }

    /**
     * After 4.8.2, a mace's right click with Haki is Thunder Bagua: damage that grows with the hold, the one struck thrown flat along the
     * ground (at least twice as far as the Conqueror's clash throws, further and through more blocks the longer it was held) and the
     * Conqueror's lightning bursting out at the end: Kaido's Raimei Hakke, his blindingly fast charge and one blow. Held (the client's
     * sword_charge_mace_haki: the club cocked low behind, lightning crackling on it), let go (sword_release_mace_haki): a straight
     * dash along the look ({@link #BAGUA_DASH} ticks, faster the longer it was held), the club whipped round through what is before
     * it; each one struck once, hurt {@link #BAGUA_MIN} to {@link #BAGUA_MAX} with the hold, and hurled flat along the swing as the
     * Conqueror's clash hurls its loser (ConquerorClash.hurl: level, smashing through what it can break) at {@link #BAGUA_THROW_LEAST}
     * to {@link #BAGUA_THROW_MOST} times the clash's speed with the hold (the speed it smashes blocks with and how far it goes); where
     * it comes down it bursts into the Conqueror's lightning ({@link #baguaBlast}). Its cooldown the Haki slash's.
     */
    static void thunderBagua(ServerPlayer player, State state, int tick) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        double charge = state.releaseCharge;
        Vec3 look = StyleCombat.facing(player);
        Vec3 flat = new Vec3(look.f_82479_, 0.0, look.f_82481_);
        flat = flat.m_82553_() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : flat.m_82541_();
        Vec3 feet = player.m_20182_();
        boolean napoleon = state.katana == Katana.NAPOLEON;
        if (tick == 1 && (state.releaseHaki || !napoleon)) {
            // 5.3.7: its first tick ticked (the let-go's message comes between ticks: tick 0 never is)
            Vec3 club = feet.m_82549_(flat.m_82490_(-0.6)).m_82520_(0.0, 1.0, 0.0);
            ConquerorAura.bolts(player, club, 2.0 + 1.5 * charge, 4 + (int) (4 * charge), -1.0, 1.0);
            // 5.0.3: let go, its lightning silent (the recorded Thunder Bagua is the blow's one sound)
        }
        boolean struck = !state.releaseStruck.isEmpty();
        if (tick < BAGUA_DASH && !struck) {
            // the charge: straight along the look, faster the longer it was held (stopped by the blow landing)
            double speed = BAGUA_DASH_SPEED + BAGUA_DASH_MORE * charge;
            player.m_20256_(new Vec3(flat.f_82479_ * speed, Math.min(0.0, player.m_20184_().f_82480_), flat.f_82481_ * speed));
            player.f_19864_ = true;
        } else if (tick == BAGUA_DASH || struck && tick < BAGUA_DASH) {
            player.m_20256_(new Vec3(flat.f_82479_ * 0.15, player.m_20184_().f_82480_, flat.f_82481_ * 0.15));
            player.f_19864_ = true;
        }
        if (tick < BAGUA_HIT_FROM || tick > BAGUA_HIT_TO) {
            return;
        }
        Vec3 ahead = feet.m_82549_(flat.m_82490_(1.8)).m_82520_(0.0, 1.0, 0.0);
        float least = napoleon && !state.releaseHaki ? NAPOLEON_MIN : BAGUA_MIN;
        float most = napoleon && !state.releaseHaki ? NAPOLEON_MAX : BAGUA_MAX;
        float damage = (float) ((least + (most - least) * Math.pow(charge, 1.3)) * edge(state)
            * PieceRules.masteryDamage(mastery(player)));
        double throwSpeed = com.hexhaki.piece.haki.ConquerorClashRules.THROW_SPEED
            * (BAGUA_THROW_LEAST + (BAGUA_THROW_MOST - BAGUA_THROW_LEAST) * Math.pow(charge, BAGUA_THROW_CURVE));
        DamageSource source = StyleCombat.style(player);
        ShipStrikes.sphere(player, ahead, BAGUA_REACH, damage); // 5.4.0: the club's head on a hull
        int landed = 0;
        for (LivingEntity body : ItoMoves.foes(player, ahead, BAGUA_REACH)) {
            if (!FruitUtil.foe(player, body) || state.releaseStruck.contains(body.m_19879_())) {
                continue;
            }
            Vec3 to = StyleCombat.middle(body).m_82546_(feet);
            if (to.f_82479_ * flat.f_82479_ + to.f_82481_ * flat.f_82481_ < -0.5) {
                continue; // behind: the club goes round in front
            }
            state.releaseStruck.add(body.m_19879_());
            body.f_19802_ = 0;
            if (!body.m_6469_(source, damage)) {
                continue;
            }
            landed++;
            NamedEdges.landed(player, state.katana, body, flat);
            Vec3 at = StyleCombat.middle(body);
            final double hold = charge;
            if (napoleon) {
                napoleonSlash(player, level, state, body, at, flat, charge);
                continue;
            }
            ConquerorClash.hurl(level, body, player, flat.f_82479_ * throwSpeed, flat.f_82481_ * throwSpeed, BAGUA_DOWN,
                where -> baguaBlast(player, level, where, hold));
            ConquerorAura.bolts(player, at, 2.5 + 2.0 * charge, 6 + (int) (6 * charge), -1.0, 1.3);
            PieceNetwork.around(body, new S2CSwordFx(S2CSwordFx.HIT, at.f_82479_, at.f_82480_, at.f_82481_, flat.f_82479_,
                Hit.Weight.FINISHER.ordinal(), flat.f_82481_, 0));
            // 4.8.6: the Conqueror's lightning striking; 5.0.2: the blow itself HexPiece's own recorded Thunder Bagua (its sounds.json volume a
            // quarter, sent up to 4 times as loud: heard as far as the Conqueror's explosion)
            com.hexhaki.piece.PieceSounds.playAt(player, at.f_82479_, at.f_82480_, at.f_82481_, com.hexhaki.piece.OwnerSounds.THUNDER_BAGUA,
                3.0F + 1.0F * (float) charge, 1.0F);
            Impact.quake(level, at, 10.0 + 8.0 * charge, 0.45F + 0.3F * (float) charge, 6);
        }
    }

    /**
     * 5.3.2: Napoleon's right click dashes and slams as Kaido's club does, but cuts and stuns in place of the knock-back: the one
     * Napoleon's dash meets is cut through where it stands, never thrown (5.3.7: its hurt the game's own, no
     * crescent drawn), and it drops limp where it is for {@link #NAPOLEON_DOWN} ticks
     * (HakiFalls, the Kanabo's ragdoll fall, no throw), not again until the Kanabo's grace after it is up (no stun locks). With Armament
     * the Conqueror's lightning off the cut as Thunder Bagua's (its own rules: only with the Conqueror's Haki awakened).
     */
    static void napoleonSlash(ServerPlayer player, ServerLevel level, State state, LivingEntity body, Vec3 at, Vec3 flat, double charge) {
        body.m_20256_(new Vec3(0.0, Math.min(0.0, body.m_20184_().f_82480_), 0.0));
        body.f_19864_ = true;
        long now = level.m_46467_();
        Long grace = GRACE.get(body.m_20148_());
        if (grace == null || now >= grace) {
            HakiFalls.knockDown(level, body, NAPOLEON_DOWN, false);
            GRACE.put(body.m_20148_(), now + NAPOLEON_DOWN + MACE_GRACE);
        }
        // 5.3.7: Napoleon's hit is shown as the game shows any hurt: no crescent, no sparks: the one it hits is hurt as the game hurts anything
        if (state.releaseHaki) {
            ConquerorAura.bolts(player, at, 2.0 + 1.5 * charge, 4 + (int) (5 * charge), -1.0, 1.1);
        }
        // one sound: the great blade's cut landing (6.0.5: the blades' own, SwordSounds.CUT), louder with the hold
        com.hexhaki.piece.PieceSounds.playAt(player, at.f_82479_, at.f_82480_, at.f_82481_, SwordSounds.CUT, 1.6F + 0.8F * (float) charge,
            0.8F);
        Impact.quake(level, at, 8.0 + 6.0 * charge, 0.3F + 0.25F * (float) charge, 5);
    }

    /** 5.3.2: Napoleon's slash without Haki, from the shortest hold to the longest (times his edge), and how long it leaves one limp. */
    static final float NAPOLEON_MIN = 10.0F;
    static final float NAPOLEON_MAX = 34.0F;
    static final int NAPOLEON_DOWN = 40;

    /** After 4.8.2: Thunder Bagua's end: where the one hurled comes down it bursts into the Conqueror's lightning (its release's own bolts). */
    static void baguaBlast(ServerPlayer player, ServerLevel level, Vec3 at, double charge) {
        if (player == null || player.m_213877_()) {
            return;
        }
        Vec3 mid = at.m_82520_(0.0, 0.8, 0.0);
        ConquerorAura.bolts(player, mid, 5.0 + 3.0 * charge, 10 + (int) (6 * charge), -0.8, 1.5);
        Impact.quake(level, mid, 10.0 + 8.0 * charge, 0.4F + 0.3F * (float) charge, 8);
        // 4.8.6: where the one struck lands, the Buzz Cut slam's great cloud of dust; with the Conqueror's Haki awakened, bolts shot up into the
        // sky out of it (more with the hold); the Conqueror's explosion, its lightning striking and its rumble
        PieceNetwork.around(player, new S2CSwordFx(S2CSwordFx.DUST, at.f_82479_, at.f_82480_, at.f_82481_, 0.0, 0.0, 0.0, 0));
        if (ConquerorAura.conqueror(player)) {
            ConquerorAura.sky(player, at, BAGUA_SKY + (int) Math.round(BAGUA_SKY_MORE * charge), 1.2 + 0.4 * charge);
        }
        com.hexhaki.piece.PieceSounds.playAt(player, mid.f_82479_, mid.f_82480_, mid.f_82481_, "piece.conqueror.explosion", 2.4F, 0.9F);
    }

    /** Thunder Bagua's length (its clip's), its dash's length (ticks) and speed (blocks a tick, more with the hold), its blow's window. */
    static final int BAGUA_TICKS = 18;
    /** Thunder Bagua held: the club crackles every this many ticks. */
    static final int BAGUA_CRACKLE = 4;
    static final int BAGUA_DASH = 5;
    static final double BAGUA_DASH_SPEED = 1.2;
    static final double BAGUA_DASH_MORE = 1.2;
    static final int BAGUA_HIT_FROM = 2;
    static final int BAGUA_HIT_TO = 8;
    /** How far round the club's head the blow reaches (blocks), the hurt from the shortest hold to the longest, the ragdoll's ticks. */
    static final double BAGUA_REACH = 3.4;
    static final float BAGUA_MIN = 14.0F;
    static final float BAGUA_MAX = 52.0F;
    static final int BAGUA_DOWN = 50;
    /**
     * The throw: this many times the Conqueror's clash's (ConquerorClashRules.THROW_SPEED), from the shortest hold to the longest. 4.8.6:
     * a tap of the right click threw too far; a tap throws a third as far as before (was
     * 2), the longest hold as far as ever, the throw growing with the hold faster near its end ({@link #BAGUA_THROW_CURVE}).
     */
    static final double BAGUA_THROW_LEAST = 0.6;
    static final double BAGUA_THROW_MOST = 3.0;
    static final double BAGUA_THROW_CURVE = 1.4;
    /** 4.8.6: with the Conqueror's Haki, the bolts shot up into the sky where the one thrown comes down: so many, more with the hold. */
    static final int BAGUA_SKY = 3;
    static final int BAGUA_SKY_MORE = 4;

    /** 3.9.3: the release's tick the mace's head meets the ground (its clip's downward blow). */
    static final int MACE_SLAM_TICK = 2;

    /**
     * 3.9.3: a mace's right click keeps the blade's animation but tears a crater in place of a cut (with Haki on, and the Conqueror's
     * lightning): the charged blow (the same charge and release clips) brings the mace down on the
     * ground ahead: a crater torn out there (server/Craters: grown back after 30 seconds; the terrain setting obeyed as the Haki slash
     * obeys it), wider and harder the longer it was charged and half again with Armament Haki on; everyone in it hurt, thrown up and
     * out and knocked down as the mace's blows throw; earth thrown up, the ground shaking; with Ryou and the Conqueror's Haki, the
     * Conqueror's lightning thrown out of the crater (POINT ONE: a move that ends in a blast throws it from the blast). No Haki slash.
     */
    static void maceSlam(ServerPlayer player, State state, int tick) {
        if (tick != MACE_SLAM_TICK || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        double charge = state.releaseCharge;
        boolean haki = state.releaseHaki;
        Vec3 look = StyleCombat.facing(player);
        Vec3 flat = new Vec3(look.f_82479_, 0.0, look.f_82481_);
        flat = flat.m_82553_() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : flat.m_82541_();
        // 6.8.5: the naginata's head meets the ground where its own clip brings it down, further out than a club's
        boolean naginata = naginata(state);
        Vec3 ahead = player.m_20182_().m_82549_(flat.m_82490_(naginata ? SupremePaths.SLAM_AHEAD : 2.3)).m_82520_(0.0, 0.6, 0.0);
        Vec3 ground = IronFist.ground(level, ahead, 1.5, 4.0);
        // after 4.8.2: without Haki a smaller one (was 1.7 + 1.9 x charge)
        double radius = haki ? (1.7 + 1.9 * charge) * 1.5 : 1.15 + 1.25 * charge;
        float damage = (float) (SwordRules.lerp(PieceConfig.get(PieceConfig.CUT_DAMAGE_MIN, SwordRules.CUT_DAMAGE_MIN),
            PieceConfig.get(PieceConfig.CUT_DAMAGE_MAX, SwordRules.CUT_DAMAGE_MAX), charge) * edge(state)
            * PieceRules.masteryDamage(mastery(player)));
        DamageSource source = StyleCombat.style(player);
        ShipStrikes.sphere(player, ground, radius + 0.5, damage); // 5.4.0: the mace brought down on a deck
        int landed = 0;
        for (LivingEntity body : ItoMoves.foes(player, ground, radius + 1.0)) {
            if (!FruitUtil.foe(player, body) || state.releaseStruck.contains(body.m_19879_())) {
                continue;
            }
            state.releaseStruck.add(body.m_19879_());
            Vec3 away = StyleCombat.middle(body).m_82546_(ground);
            double d = Math.sqrt(away.f_82479_ * away.f_82479_ + away.f_82481_ * away.f_82481_);
            double fall = Math.max(0.4, 1.0 - d / (radius + 1.0));
            Vec3 out = d < 1.0E-3 ? flat : new Vec3(away.f_82479_ / d, 0.0, away.f_82481_ / d);
            Vec3 launch = out.m_82490_(0.5 + 0.4 * charge).m_82520_(0.0, 0.45 + 0.25 * charge, 0.0).m_82490_(fall);
            if (strike(player, body, damage * (float) fall, Hit.Weight.FINISHER, launch, 16, source, StyleCombat.middle(body), out)) {
                landed++;
            }
        }
        if (PieceConfig.get(PieceConfig.TERRAIN, true)) {
            Craters.open(level, player, ground.m_82520_(0.0, -0.4, 0.0), radius);
        }
        IronFist.debris(player, ground, radius * 1.6, 0.5 + 0.3 * charge, (int) (8 + 10 * charge));
        Impact.quake(level, ground, 10.0 + 8.0 * charge, 0.4F + 0.3F * (float) charge, 6);
        ConquerorAura.exploded(player, level, ground, radius);
        IronFist.sound(player, ground, com.hexhaki.piece.ironfist.IronSounds.BOOM, 1.1F + 0.5F * (float) charge, 1.05F - 0.2F * (float) charge);
        if (naginata && haki) {
            naginataSlash(player, state, ground, flat, charge);
        }
    }

    /**
     * 6.8.5: the naginata's flying slash, sent off from where its Haki slam struck: Yoru's upright wave, a fraction of its range and
     * height and three times as wide. It cuts a channel through the blocks in its way (the terrain setting obeyed) but never cuts
     * anyone in half.
     */
    static void naginataSlash(ServerPlayer player, State state, Vec3 ground, Vec3 flat, double charge) {
        double grow = charge * charge;
        double height = SwordRules.lerp(SwordRules.NAGINATA_SLASH_HEIGHT_MIN, SwordRules.NAGINATA_SLASH_HEIGHT_MAX, grow);
        double range = SwordRules.lerp(SwordRules.NAGINATA_SLASH_RANGE_MIN, SwordRules.NAGINATA_SLASH_RANGE_MAX, grow);
        double speed = SwordRules.lerp(SwordRules.SLASH_SPEED, SwordRules.SLASH_SPEED_MAX, charge);
        double damage = SwordRules.lerp(PieceConfig.get(PieceConfig.SLASH_DAMAGE_MIN, SwordRules.SLASH_DAMAGE_MIN),
            PieceConfig.get(PieceConfig.SLASH_DAMAGE_MAX, SwordRules.SLASH_DAMAGE_MAX), charge)
            * edge(state) * PieceRules.masteryDamage(mastery(player)) * BladeServer.sharpen(player, state.katana);
        // its plane stands on the ground where the head struck (a slash's start is an eye's height up: HakiSlashes)
        Vec3 from = ground.m_82520_(0.0, player.m_20192_(), 0.0);
        HakiSlashes.launch(player, from, flat, height, range, speed, (float) damage, state.releaseColor, false,
            PieceConfig.get(PieceConfig.TERRAIN, true), StyleCombat.style(player), other -> FruitUtil.foe(player, other),
            SwordRules.NAGINATA_SLASH_WIDE);
        PieceSounds.play(player, SwordSounds.of(SwordSounds.SLASH, state.katana), (float) (0.8 + 0.5 * charge), SwordSounds.pitch(state.katana));
    }

    /** Whether {@code katana}'s cuts throw its own sparks where they land (sword/BladeSparks): a katana's, a saber's and Yoru's. */
    static boolean sparks(Katana katana) {
        return katana != null && (katana.category() == Katana.Category.KATANA || katana.category() == Katana.Category.SABER || katana == Katana.YORU);
    }

    /** The colour of the sparks {@code user}'s blade throws: the blade's own, or, with Armament Haki and Ryou up, the colour of the player's will. */
    static int light(LivingEntity user, Katana katana) {
        int haki = user instanceof ServerPlayer player && HakiData.flag(player, "armamentOn") && HakiData.flag(player, "acocOn") ? RyouServer.color(player) : 0;
        return com.hexhaki.piece.sword.BladeSparks.look(katana, haki).body() | 0xFF000000;
    }

    /** One cut lands on {@code target}: hurt, thrown through the original's impact, stunned, seen (a glint and sparks where it hit). */
    static boolean strike(LivingEntity user, LivingEntity target, float damage, Hit.Weight weight, Vec3 launch, int stun, DamageSource source,
                          Vec3 at, Vec3 dir) {
        Footing.open(user, target);
        State maceState = user instanceof ServerPlayer p0 ? STATES.get(p0.m_20148_()) : null;
        // 6.7.4: a player's blade cuts as its own mastery and character have it (server/BladeServer)
        ServerPlayer wielder = user instanceof ServerPlayer p1 && maceState != null && maceState.katana != null ? p1 : null;
        if (wielder != null) {
            BladeServer.Shaped shaped = BladeServer.shape(wielder, maceState.katana, target, damage, launch, stun);
            damage = shaped.damage();
            launch = shaped.launch();
            stun = shaped.stun();
        }
        Footing.Met met = Footing.meet(user, target, weight, stun); // (a player struck by one of the sea's fighters keeps their footing)
        stun = met.stun();
        if (!target.m_6469_(source, damage)) {
            return false;
        }
        int tint = wielder == null ? 0 : BladeServer.follow(wielder, maceState.katana, target, damage);
        boolean named = wielder != null && maceState.move == null && (weight == Hit.Weight.FINISHER || maceState.flurryEnd >= 0);
        Wounds.cut(user, target, maceState != null ? maceState.katana : Wounds.held(user));
        if (wielder != null && naginata(maceState) && maceState.move != null) {
            // the great blade's cuts always open a wound (its right click is a blow of the whole weapon on the ground, not a cut)
            com.hexhaki.gore.Gore.bleed(wielder, target, weight == Hit.Weight.FINISHER ? SwordRules.NAGINATA_BLEED_DEEP
                : SwordRules.NAGINATA_BLEED, SwordRules.NAGINATA_BLEED_TICKS);
        }
        if (user instanceof ServerPlayer player && mace(maceState) && maceState.hakiMace && target.m_9236_() instanceof ServerLevel) {
            // after 4.8.2 (with Haki, a mace's M1s never stun and throw far): thrown far and flat along
            // the swing, never knocked down nor slowed
            Vec3 flat = new Vec3(launch.f_82479_, 0.0, launch.f_82481_);
            double fl = flat.m_82553_();
            Vec3 way = fl < 1.0E-4 ? new Vec3(dir.f_82479_, 0.0, dir.f_82481_) : flat.m_82490_(1.0 / fl);
            double push = Math.max(0.6, fl) * MACE_HAKI_THROW;
            Impact.hit(user, target, StyleCombat.spec(Hit.Weight.HEAVY, new Vec3(way.f_82479_ * push, 0.32, way.f_82481_ * push)));
            stun = 0;
        } else if (user instanceof ServerPlayer player && mace(maceState) && target.m_9236_() instanceof ServerLevel level) {
            // 3.8.7 (the Mace's hits ragdoll): thrown harder and down, ragdolled (HakiFalls), as a blunt blow should; after
            // 4.8.2 not again until MACE_GRACE after it got up (no stun locks)
            Vec3 thrown = new Vec3(launch.f_82479_ * MACE_THROW, Math.max(0.35, launch.f_82480_ * MACE_THROW), launch.f_82481_ * MACE_THROW);
            Impact.hit(user, target, StyleCombat.spec(Hit.Weight.HEAVY, thrown));
            long now = level.m_46467_();
            Long grace = GRACE.get(target.m_20148_());
            if (grace == null || now >= grace) {
                HakiFalls.knockDown(level, target, MACE_DOWN, false);
                GRACE.put(target.m_20148_(), now + MACE_DOWN + MACE_GRACE);
            } else {
                stun = 0; // down still, or just up: hurt and thrown, never held
            }
            if (GRACE.size() > 512) {
                GRACE.values().removeIf(t -> t < now);
            }
        } else {
            met.land(user, launch);
        }
        if (stun > 0) {
            target.m_7292_(new MobEffectInstance(MobEffects.f_19597_, stun, 3, false, false, false));
        }
        if (maceState == null || maceState.katana != Katana.NAPOLEON) {
            // 5.3.7: Napoleon's hits are the game's own: the one struck just takes the damage
            Katana with = maceState != null ? maceState.katana : Wounds.held(user);
            boolean lit = sparks(with);
            PieceNetwork.around(target, new S2CSwordFx(lit ? S2CSwordFx.CUT : S2CSwordFx.HIT, at.f_82479_, at.f_82480_, at.f_82481_, dir.f_82479_,
                weight.ordinal(), dir.f_82481_, tint != 0 || !lit ? tint : light(user, with)));
        }
        if (named) {
            NamedEdges.landed(wielder, maceState.katana, target, dir); // the right click of a legendary or a mythical blade
        }
        // a blade's cut landing (6.0.5: the blades' own, SwordSounds.CUT), or a mace's blow (the recorded one, OwnerSounds)
        boolean heavy = weight.ordinal() >= Hit.Weight.HEAVY.ordinal();
        PieceSounds.play(user, mace(maceState) ? com.hexhaki.piece.OwnerSounds.MACE_HIT : SwordSounds.CUT, heavy ? 1.0F : 0.85F,
            heavy ? 0.92F : 1.0F);
        return true;
    }

    // --- who sees what ---------------------------------------------------------------------------------------------------------

    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof ServerPlayer subject) {
            State state = STATES.get(subject.m_20148_());
            if (state != null && state.katana != null) {
                PieceNetwork.sendTo(viewer, message(subject, state));
            }
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        STATES.remove(event.getEntity().m_20148_());
    }

    @SubscribeEvent
    public static void respawned(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            State state = state(player);
            reset(state);
            state.sentKatana = -2;
            scan(player, state);
            sync(player, state);
        }
    }
}
