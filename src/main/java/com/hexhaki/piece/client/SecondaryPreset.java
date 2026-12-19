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
package com.hexhaki.piece.client;

import com.hexhaki.client.HakiKeys;
import com.hexhaki.client.devilfruit.GearClientState;
import com.hexhaki.piece.network.C2SSecondary;
import com.hexhaki.piece.style.PresetKeys;
import com.hexhaki.piece.network.PieceNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Abilities' two pages on the move keys Z to M. The first page is the kit fruit's moves; the second (the "style" side of the shared
 * state style/PresetKeys) holds the powers that are not the fruit's: a held blade's (WiFi Haki on N) and Galaxy Impact (M). While the
 * secondary-preset key is held (client/PieceKeys.SECONDARY: Left Alt by default, any key or mouse button in Controls) the keys reach
 * the second page; letting it go hands them back to the fruit. With no kit fruit the second page is the only one and is reached without
 * the key ({@link #stylePrimary}). Pure input routing: the server checks every move as before (server/StyleServer, server/SwordServer,
 * server/CombatActions for the shared recovery), and no cooldown, energy or recovery is reset by it.
 * <p>
 * Each key is owned from the moment it is pressed until it is let go (style/PresetKeys): a charge started on one page stays that page's
 * while the key is held, whatever the modifier does meanwhile, and its release goes to the move that started it. A key owned by the
 * second page is kept from the fruit's own key handling (the original's slot on the same letter sees neither its press nor its hold;
 * its M1 and M2 are asked per button through {@link #button}), and the second page's handling skips a key owned by the fruit, so one
 * press is never both. A screen, a lost window focus, a death or a disconnect let every key go at once (each owner sees its release:
 * no charge is left stuck); a rebound key is read as bound now (the modifier included, keyboard key or mouse button alike).
 * <p>
 * The modifier works only with a kit fruit and something on the second page ({@link #available}), outside a fruit's form, with the
 * powers on and no screen open. The Gomu fruit keeps R alone: its Devil Fruit mode is a mode of the original's server controller (its
 * moves are checked against that mode on the server, and entering or leaving it is a switch with its own transition), so it cannot be
 * reached for one key press without a mode switch on every press, which the second page never does.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class SecondaryPreset {
    /** The keys a preset reads (style/PresetKeys): Z, X, C, V, B, N, M, then the attack and use buttons. */
    public static final int Z = PresetKeys.Z;
    public static final int X = PresetKeys.X;
    public static final int C = PresetKeys.C;
    public static final int V = PresetKeys.V;
    public static final int B = PresetKeys.B;
    public static final int N = PresetKeys.N;
    public static final int M = PresetKeys.M;
    public static final int ATTACK = PresetKeys.ATTACK;
    public static final int USE = PresetKeys.USE;
    public static final int KEYS = PresetKeys.KEYS;

    /** Who a key belongs to while it is held. */
    public static final int NONE = PresetKeys.NONE;
    public static final int STYLE = PresetKeys.STYLE;
    public static final int FRUIT = PresetKeys.FRUIT;

    static final PresetKeys STATE = new PresetKeys();
    /** Whether the server was last told the style is reached through the modifier (C2SSecondary). */
    static boolean told;
    /** Whether a key the style owns was held as this tick began (before this tick's keys were read). */
    static boolean styleBefore;
    /** The button whose interaction is being handled now (ATTACK or USE), or -1 outside one (read by {@link #fruitLive}). */
    static int button = -1;

    private SecondaryPreset() {
    }

    static KeyMapping key(Minecraft minecraft, int k) {
        return switch (k) {
            case Z -> PieceKeys.SPECIAL_A;
            case X -> PieceKeys.SPECIAL_B;
            case C -> PieceKeys.EXTRA_C;
            case V -> PieceKeys.EXTRA_V;
            case B -> PieceKeys.EXTRA_B;
            case N -> PieceKeys.FRUIT_N;
            case M -> PieceKeys.FRUIT_M;
            case ATTACK -> minecraft.f_91066_.f_92096_;
            default -> minecraft.f_91066_.f_92095_;
        };
    }

    /** The original's fruit slot on the same letter (it follows the move key: client/KeyLayout), or null (N, M and the buttons). */
    static KeyMapping twin(int k) {
        return switch (k) {
            case Z -> HakiKeys.SLOT_6;
            case X -> HakiKeys.MODE;
            case C -> HakiKeys.SLOT_7;
            case V -> HakiKeys.SLOT_8;
            case B -> HakiKeys.STAR_GUN;
            default -> null;
        };
    }

    /** Whether the second page is there to reach: something on it and a kit fruit, outside a fruit's form, powers on. */
    static boolean available(Minecraft minecraft) {
        return minecraft.f_91074_ != null && minecraft.f_91080_ == null && (CombatMode.styled() || secondPage(minecraft))
            && com.hexhaki.fruit.client.FruitClient.owned() && !GearClientState.hasFruit && !CombatMode.zoan() && !CombatMode.powersOff();
    }

    /**
     * 6.7.1: whether the Abilities' second page (the powers that are not the fruit's, on the "style" side of style/PresetKeys) has
     * anything to reach now: a blade in the main hand (WiFi Haki on N) or Galaxy Impact (M) once the Conqueror's Haki and Ryou open it.
     */
    public static boolean secondPage(Minecraft minecraft) {
        if (minecraft.f_91074_ == null) {
            return false;
        }
        return StyleInput.bladeInHand(minecraft) || com.hexhaki.piece.client.ironfist.GalaxyFx.open();
    }

    /**
     * The primary preset is the "style" side: a fighting style in combat mode (none for players since 6.7.1), or, with no kit fruit to
     * hold Z to M, the Abilities' second page, reached without the modifier.
     */
    static boolean stylePrimary() {
        return CombatMode.on() || !com.hexhaki.fruit.client.FruitClient.owned();
    }

    /** Whether the modifier is held now (and the secondary preset there to reach). */
    public static boolean held() {
        return STATE.modifier();
    }

    /** Whether new presses go to the style now: the primary preset, turned over while the modifier is held. */
    public static boolean styleNow() {
        return stylePrimary() != STATE.modifier();
    }

    /** Who key {@code k} belongs to: its owner while held, else the preset a press would reach now. */
    public static int owner(int k) {
        STATE.primary(stylePrimary());
        return STATE.owner(k);
    }

    /** Whether the style reads key {@code k} now. */
    public static boolean style(int k) {
        return owner(k) == STYLE;
    }

    /** Whether any held key belongs to the fruit (its keys stay live for it whatever the preset now is). */
    public static boolean fruitHolds() {
        return STATE.holds(FRUIT);
    }

    /**
     * Whether any held key belongs to the style, or did at the start of this tick (R's change waits on the server until it is let go,
     * and one tick more: the key's release, sent at this tick's end, reaches the server first: client/CombatMode).
     */
    public static boolean styleHolds() {
        return STATE.holds(STYLE) || styleBefore;
    }

    /**
     * The fruit's own key handling is live (client/PieceHooks.fruitKeysActive): inside a button's interaction, only when the fruit owns
     * that button; outside one, in the Fruit preset, with the modifier turning the Style preset over, or while a key the fruit owns is
     * held (a key the style owns is kept from the fruit's slot on its letter all the same: {@link #tick}).
     */
    public static boolean fruitLive() {
        if (button >= 0) {
            return owner(button) == FRUIT;
        }
        return !styleNow() || fruitHolds();
    }

    /** The button an interaction is about, noted before any handler (the original's fruit keys included) reads it. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void interactStart(net.minecraftforge.client.event.InputEvent.InteractionKeyMappingTriggered event) {
        button = event.isAttack() ? ATTACK : event.isUseItem() ? USE : -1;
    }

    /** ... and forgotten after every handler, a cancelled interaction too. */
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void interactEnd(net.minecraftforge.client.event.InputEvent.InteractionKeyMappingTriggered event) {
        button = -1;
    }

    /**
     * First thing every tick, before any key is read: the modifier read; each key that went down owned by the preset it reaches, each key
     * let go freed; a key the style owns kept from the original's slot on its letter. Every key is let go together when there is no
     * player, a screen is open or the window lost its focus.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        button = -1;
        if (minecraft.f_91074_ == null) {
            STATE.release();
            styleBefore = false;
            told = false; // a new connection starts with nothing told
            return;
        }
        boolean live = minecraft.f_91080_ == null && minecraft.m_91302_();
        STATE.primary(stylePrimary());
        // what the server knew a tick ago stays true one tick longer: the release of a key the style held reaches the server (sent at
        // this tick's end) before it hears the style is no longer reached
        boolean before = STATE.reachedThroughModifier();
        styleBefore = STATE.holds(STYLE);
        if (!live) {
            STATE.release();
        } else {
            STATE.modifier(available(minecraft) && PieceKeys.SECONDARY.m_90857_());
            for (int k = 0; k < KEYS; k++) {
                STATE.key(k, key(minecraft, k).m_90857_());
            }
        }
        boolean tell = before || STATE.reachedThroughModifier();
        if (told != tell) {
            told = tell;
            PieceNetwork.toServer(new C2SSecondary(tell));
        }
        if (!com.hexhaki.fruit.client.FruitClient.active()) {
            return;
        }
        for (int k = 0; k < KEYS; k++) {
            KeyMapping twin = twin(k);
            if (twin != null && owner(k) == STYLE) {
                // the style's: the original's fruit slot on this letter never sees it (neither the press nor the hold)
                while (twin.m_90859_()) {
                    // drained
                }
                twin.m_7249_(false);
            }
        }
    }
}
