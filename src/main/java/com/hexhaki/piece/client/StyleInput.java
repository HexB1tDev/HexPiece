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
 * 2.1.1: a fighting style's inputs. 2.1.2: only in combat mode (R, {@link CombatMode}), with an empty main hand, outside Devil Fruit
 * mode (2.1.3: a kit fruit's M1 steps aside in combat mode, {@link PieceHooks#fruitKeysActive}): M1 throws the string (at a block too: to mine, leave combat
 * mode), the right click the signature (not at a block: doors and chests still open), Z and X the specials (2.7.1; Y and U before), C, V and
 * B the show's own moves (2.8.4). The server decides what each press does.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class StyleInput {
    private StyleInput() {
    }

    /** 5.5.2: the Swordsman's N (WiFi Haki) is held: its press sent, its release not yet. */
    private static boolean wifiN;

    /** 2.1.4: the Swordsman's right button is held (a charge asked for, its release not yet sent). */
    private static boolean charging;

    static boolean ready(Minecraft minecraft) {
        LocalPlayer player = minecraft.f_91074_;
        if (player == null || minecraft.f_91080_ != null) {
            return false;
        }
        PieceProfile self = PieceClient.self();
        // 4.2.2 (the owner: "having swordsman on and not having the sword in your hand, then it shouldn't do anything ... just normal
        // Minecraft default"): a Swordsman's moves only with the katana selected; the other styles' with the hand empty
        boolean hand = self.style().sword() ? KatanaItem.of(player.m_21205_()) != null : player.m_21205_().m_41619_();
        return hand && CombatMode.on() && self.chosen() && self.style().choice() && self.style().armed() && !GearClientState.devilFruitMode();
    }

    static boolean swordsman() {
        return PieceClient.self().style().sword();
    }

    /**
     * 2.3.3 (the owner: "just because you're a swordsman, it doesn't mean you're required a fucking sword. You can use normal
     * Minecraft hits when you don't have a sword on"): a Swordsman with no katana anywhere in the inventory (as the server last said:
     * {@link com.hexhaki.piece.client.sword.SwordClient#katana}) fights with the game's own punch; only the other styles' M1s are
     * always their own.
     */
    static boolean swordless(Minecraft minecraft) {
        return swordsman() && com.hexhaki.piece.client.sword.SwordClient.katana(minecraft.f_91074_.m_19879_()) == null;
    }

    /**
     * 3.9.3 (the owner: "you do not need to be a swords man to use the mace or pistol"): a mace in the main hand, whoever holds it and
     * whether or not combat mode is on (outside Devil Fruit mode): its swings and its slam are sent as a Swordsman's are.
     */
    static boolean maceInHand(Minecraft minecraft) {
        LocalPlayer player = minecraft.f_91074_;
        if (player == null || minecraft.f_91080_ != null) {
            return false;
        }
        com.hexhaki.piece.sword.Katana held = KatanaItem.of(player.m_21205_());
        // 5.3.2 (the owner's spec: "When Napoleon is actively held in weapon form, his M1 and M2 attacks take priority over Prometheus
        // and Zeus"): Napoleon's blade swings in Devil Fruit mode too; any other mace there leaves the buttons to the fruit
        if (GearClientState.devilFruitMode() && held != com.hexhaki.piece.sword.Katana.NAPOLEON) {
            return false;
        }
        return held != null && held.category() == com.hexhaki.piece.sword.Katana.Category.MACE;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void interact(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (maceInHand(minecraft) && !(ready(minecraft) && swordsman())) {
            HitResult aimed = minecraft.f_91077_;
            if (event.isAttack()) {
                event.setCanceled(true);
                event.setSwingHand(false);
                PieceNetwork.toServer(new C2SSword(C2SSword.PRESS));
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
        if (!ready(minecraft) || swordless(minecraft)) {
            return; // the game's own punch and use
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
    private static boolean ironN;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        boolean ready = ready(minecraft);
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
        boolean zHeld = (iron || six) && PieceKeys.SPECIAL_A.m_90857_();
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
        boolean nHeld = (iron || leg) && PieceKeys.FRUIT_N.m_90857_();
        if (nHeld && !ironN) {
            PieceNetwork.toServer(new C2SStyleAction(com.hexhaki.piece.server.IronFist.N_KEY));
        }
        ironN = nHeld;
        // 5.5.2: the Swordsman's N in the Style preset is WiFi Haki (held: its pull; let go: the strike), off the quick slots whose K, L
        // and H keys are gone (the owner: "All keys for the options menu ONLY these")
        boolean wifiHeld = minecraft.f_91074_ != null && minecraft.f_91080_ == null && swordsman() && CombatMode.on()
            && !GearClientState.devilFruitMode() && PieceKeys.FRUIT_N.m_90857_();
        if (wifiHeld != wifiN) {
            if (wifiHeld) {
                PieceNetwork.toServer(new C2SSword(C2SSword.WIFI));
            } else if (minecraft.f_91074_ != null) {
                PieceNetwork.toServer(new C2SSword(C2SSword.WIFI_RELEASE));
            }
            wifiN = wifiHeld;
        }
        while (PieceKeys.SPECIAL_A.m_90859_()) {
            if (ready && !iron && !six) {
                PieceNetwork.toServer(new C2SStyleAction(Slot.SPECIAL_A.ordinal()));
            }
        }
        while (PieceKeys.SPECIAL_B.m_90859_()) {
            if (ready) {
                PieceNetwork.toServer(new C2SStyleAction(Slot.SPECIAL_B.ordinal()));
            }
        }
        // 2.8.4: the show's own moves of each style on C, V and B (the Swordsman's keys stay the sword's)
        boolean extras = ready && !swordsman();
        while (PieceKeys.EXTRA_C.m_90859_()) {
            if (extras) {
                PieceNetwork.toServer(new C2SStyleAction(Slot.EXTRA_C.ordinal()));
            }
        }
        while (PieceKeys.EXTRA_V.m_90859_()) {
            if (extras) {
                PieceNetwork.toServer(new C2SStyleAction(Slot.EXTRA_V.ordinal()));
            }
        }
        while (PieceKeys.EXTRA_B.m_90859_()) {
            if (extras) {
                PieceNetwork.toServer(new C2SStyleAction(Slot.EXTRA_B.ordinal()));
            }
        }
    }
}
