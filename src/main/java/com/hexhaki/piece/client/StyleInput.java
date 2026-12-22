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

import com.hexhaki.client.devilfruit.GearClientState;
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.network.C2SStyleAction;
import com.hexhaki.piece.network.C2SSword;
import com.hexhaki.piece.sword.KatanaItem;
import net.minecraft.client.gui.screens.Screen;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.style.Slot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The inputs that are not the fruit's. A blade in the main hand ({@link #bladeInHand}: a katana, a saber, Yoru or a mace) gives its
 * cuts on M1, its charge and iai on the right button and, Ctrl + M1, its quick draw, to whoever holds it. The Abilities' second page
 * (client/SecondaryPreset) holds the powers that are not the fruit's: WiFi Haki on N with a blade in hand, Galaxy Impact on M once it is
 * open. Since 6.7.1 players fight with no fighting style, so the style's own inputs below (its M1 string, signature and specials, read
 * only with a chosen style that has moves) never come on for a player: an empty hand is the game's own punch and use. The server decides
 * what each press does.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class StyleInput {
    private StyleInput() {
    }

    /** 5.5.2: the Swordsman's N (WiFi Haki) is held: its press sent, its release not yet. */
    private static boolean wifiN;

    /** 2.1.4: the Swordsman's right button is held (a charge asked for, its release not yet sent). */
    private static boolean charging;

    /** The style reads key {@code k} now (client/SecondaryPreset: the preset it reaches, or the one that owns it while held). */
    static boolean ready(Minecraft minecraft, int k) {
        return ready(minecraft) && SecondaryPreset.style(k);
    }

    /** The style's moves can be thrown at all (whichever preset the keys reach). */
    static boolean ready(Minecraft minecraft) {
        LocalPlayer player = minecraft.f_91074_;
        if (player == null || minecraft.f_91080_ != null) {
            return false;
        }
        PieceProfile self = PieceClient.self();
        // 4.2.2: a Swordsman's moves only with the katana selected (without it the game's own defaults apply); the other styles' with
        // the hand empty
        boolean hand = self.style().sword() ? KatanaItem.of(player.m_21205_()) != null : player.m_21205_().m_41619_();
        return hand && self.chosen() && self.style().choice() && self.style().armed() && !GearClientState.devilFruitMode();
    }

    static boolean swordsman() {
        return PieceClient.self().style().sword();
    }

    /**
     * 2.3.3: a Swordsman is never bound to a sword: a Swordsman with no katana anywhere in the inventory (as the server last said:
     * {@link com.hexhaki.piece.client.sword.SwordClient#katana}) fights with the game's own punch; only the other styles' M1s are
     * always their own.
     */
    static boolean swordless(Minecraft minecraft) {
        return swordsman() && com.hexhaki.piece.client.sword.SwordClient.katana(minecraft.f_91074_.m_19879_()) == null;
    }

    /**
     * A blade in the main hand (a katana, a saber, Yoru or a mace; a gun is the gun's own): its cuts, its draw and its iai belong to
     * whoever holds it, whether or not combat mode is on (6.7.1: no style is needed, as the mace never needed one). In the Gomu
     * fruit's Devil Fruit mode only Napoleon keeps the buttons; any other blade leaves them to the fruit.
     */
    static boolean bladeInHand(Minecraft minecraft) {
        LocalPlayer player = minecraft.f_91074_;
        if (player == null || minecraft.f_91080_ != null) {
            return false;
        }
        com.hexhaki.piece.sword.Katana held = KatanaItem.of(player.m_21205_());
        if (GearClientState.hasFruit && (GearClientState.gearFive || GearClientState.transforming())) {
            return false; // Gear 5 fights with the fruit alone (server/NikaRules.alone): a blade strikes as any item does
        }
        // 5.3.2: Napoleon held in weapon form takes the M1 and M2 before Prometheus and Zeus: Napoleon's blade swings in Devil Fruit mode too; any other mace there leaves the buttons to the fruit
        if (GearClientState.devilFruitMode() && held != com.hexhaki.piece.sword.Katana.NAPOLEON) {
            return false;
        }
        return held != null && held.category() != com.hexhaki.piece.sword.Katana.Category.GUN;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void interact(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.m_91087_();
        int k = event.isAttack() ? SecondaryPreset.ATTACK : SecondaryPreset.USE;
        if (bladeInHand(minecraft)) {
            HitResult aimed = minecraft.f_91077_;
            if (event.isAttack()) {
                event.setCanceled(true);
                event.setSwingHand(false);
                // Ctrl + M1 the quick draw (a blade with a saya; a mace has none)
                boolean quick = Screen.m_96637_() && KatanaItem.of(minecraft.f_91074_.m_21205_()) != null
                    && KatanaItem.of(minecraft.f_91074_.m_21205_()).category() != com.hexhaki.piece.sword.Katana.Category.MACE;
                PieceNetwork.toServer(new C2SSword(quick ? C2SSword.QUICK_DRAW : C2SSword.PRESS));
            } else if (event.isUseItem() && !(aimed != null && aimed.m_6662_() == HitResult.Type.BLOCK)) {
                event.setCanceled(true);
                event.setSwingHand(false);
                if (!charging) {
                    charging = true;
                    PieceNetwork.toServer(new C2SSword(C2SSword.CHARGE));
                }
            }
            return;
        }
        if (!ready(minecraft, k) || swordless(minecraft)) {
            return; // the game's own punch and use (or the fruit's, when it owns the button)
        }
        HitResult aimed = minecraft.f_91077_;
        boolean atBlock = aimed != null && aimed.m_6662_() == HitResult.Type.BLOCK;
        if (event.isAttack()) {
            event.setCanceled(true);
            // 2.3.5: the cut itself is seen in first person (SwordClient.swing): no vanilla hand bob over it
            event.setSwingHand(false);
            if (swordsman()) {
                // 2.1.4: one press, one cut asked for; Ctrl + M1 the quick draw
                PieceNetwork.toServer(new C2SSword(Screen.m_96637_() ? C2SSword.QUICK_DRAW : C2SSword.PRESS));
            } else {
                PieceNetwork.toServer(new C2SStyleAction(Slot.M1_1.ordinal()));
            }
        } else if (event.isUseItem()) {
            if (atBlock) {
                return; // doors, chests and the like still open (and never start a charge)
            }
            event.setCanceled(true);
            event.setSwingHand(false);
            if (swordsman()) {
                if (!charging) {
                    charging = true; // held: the release is sent when the button is let go (tick)
                    PieceNetwork.toServer(new C2SSword(C2SSword.CHARGE));
                }
            } else {
                PieceNetwork.toServer(new C2SStyleAction(Slot.HEAVY.ordinal()));
            }
        }
    }

    private static boolean ironZ;
    private static boolean galaxyM;
    private static boolean ironN;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        boolean ready = ready(minecraft);
        boolean readyZ = ready && SecondaryPreset.style(SecondaryPreset.Z);
        boolean readyX = ready && SecondaryPreset.style(SecondaryPreset.X);
        boolean readyC = ready && SecondaryPreset.style(SecondaryPreset.C);
        boolean readyV = ready && SecondaryPreset.style(SecondaryPreset.V);
        boolean readyB = ready && SecondaryPreset.style(SecondaryPreset.B);
        boolean readyN = ready && SecondaryPreset.style(SecondaryPreset.N);
        if (charging) {
            if (minecraft.f_91080_ != null || minecraft.f_91074_ == null) {
                charging = false; // a screen opened: the charge is given up, never released by itself
                PieceNetwork.toServer(new C2SSword(C2SSword.CANCEL));
            } else if (!minecraft.f_91066_.f_92095_.m_90857_()) {
                charging = false;
                PieceNetwork.toServer(new C2SSword(C2SSword.RELEASE));
            }
        }
        // 3.5.8: Iron Fist's Z is held (Meteor Fist) and N is its ultimate (Galaxy Impact): pressed and let go are sent
        boolean iron = ready && PieceClient.self().style() == com.hexhaki.piece.style.FightingStyle.BRAWLER;
        // the Six Powers' Z (Storm Leg) is held as well: charged while held, thrown when let go
        boolean six = ready && PieceClient.self().style() == com.hexhaki.piece.style.FightingStyle.SIX_POWERS;
        boolean zHeld = (iron || six) && readyZ && PieceKeys.SPECIAL_A.m_90857_();
        if (zHeld != ironZ) {
            if (zHeld) {
                PieceNetwork.toServer(new C2SStyleAction(Slot.SPECIAL_A.ordinal()));
            } else if (minecraft.f_91074_ != null) {
                PieceNetwork.toServer(new C2SStyleAction(Slot.SPECIAL_A.ordinal() + com.hexhaki.piece.server.IronFist.RELEASE));
            }
            ironZ = zHeld;
        }
        // Black Leg's N lights the leg (Diable Jambe) and puts it out again
        boolean leg = ready && PieceClient.self().style() == com.hexhaki.piece.style.FightingStyle.BLACK_LEG;
        boolean nHeld = (iron || leg) && readyN && PieceKeys.FRUIT_N.m_90857_();
        if (nHeld && !ironN) {
            PieceNetwork.toServer(new C2SStyleAction(com.hexhaki.piece.server.IronFist.N_KEY));
        }
        ironN = nHeld;
        // WiFi Haki (held: its pull; let go: the strike) is the blade's: N on the Abilities' second page (6.7.1: whoever holds a blade;
        // with a kit fruit the page is reached with the secondary-preset key, client/SecondaryPreset)
        boolean wifiHeld = minecraft.f_91074_ != null && minecraft.f_91080_ == null && bladeInHand(minecraft)
            && SecondaryPreset.style(SecondaryPreset.N) && !GearClientState.devilFruitMode() && PieceKeys.FRUIT_N.m_90857_();
        if (wifiHeld != wifiN) {
            if (wifiHeld) {
                PieceNetwork.toServer(new C2SSword(C2SSword.WIFI));
            } else if (minecraft.f_91074_ != null) {
                PieceNetwork.toServer(new C2SSword(C2SSword.WIFI_RELEASE));
            }
            wifiN = wifiHeld;
        }
        // 6.7.1: Galaxy Impact is no style's: M on the Abilities' second page for whoever has it open (client/ironfist/GalaxyFx.open; the
        // server asks the rest, server/IronFist.needs); its arrow keys are GalaxyFx's own
        boolean galaxyDown = minecraft.f_91074_ != null && minecraft.f_91080_ == null && com.hexhaki.piece.client.ironfist.GalaxyFx.open()
            && SecondaryPreset.style(SecondaryPreset.M) && !GearClientState.devilFruitMode() && !CombatMode.zoan()
            && PieceKeys.FRUIT_M.m_90857_();
        if (galaxyDown && !galaxyM) {
            PieceNetwork.toServer(new C2SStyleAction(com.hexhaki.piece.server.IronFist.N_KEY));
        }
        galaxyM = galaxyDown;
        while (PieceKeys.SPECIAL_A.m_90859_()) {
            if (readyZ && !iron && !six) {
                PieceNetwork.toServer(new C2SStyleAction(Slot.SPECIAL_A.ordinal()));
            }
        }
        while (PieceKeys.SPECIAL_B.m_90859_()) {
            if (readyX) {
                PieceNetwork.toServer(new C2SStyleAction(Slot.SPECIAL_B.ordinal()));
            }
        }
        // 2.8.4: the show's own moves of each style on C, V and B (the Swordsman's keys stay the sword's)
        boolean extras = ready && !swordsman();
        while (PieceKeys.EXTRA_C.m_90859_()) {
            if (extras && readyC) {
                PieceNetwork.toServer(new C2SStyleAction(Slot.EXTRA_C.ordinal()));
            }
        }
        while (PieceKeys.EXTRA_V.m_90859_()) {
            if (extras && readyV) {
                PieceNetwork.toServer(new C2SStyleAction(Slot.EXTRA_V.ordinal()));
            }
        }
        while (PieceKeys.EXTRA_B.m_90859_()) {
            if (extras && readyB) {
                PieceNetwork.toServer(new C2SStyleAction(Slot.EXTRA_B.ordinal()));
            }
        }
    }
}
