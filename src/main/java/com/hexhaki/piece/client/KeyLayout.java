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
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.5.2 (the owner: "All keys for the options menu ONLY these: General Fruit/Style usable keys: z,x,c,v,b,n,m (ONLY) Haki: g- Conqueror
 * h- Visual j- Armement / Ryou ... Change Preset key: R Toggle powers: hold R"; and "you dont have to worry about old worlds"): the keys
 * as one layout. Controls lists {@link #SHOWN}; the original's fruit slots that are no longer listed (PiecePatch.hiddenKeys) follow the
 * move key on the same letter ({@link #TWINS}), so a move key rebound in Controls moves the fruit's slot with it. Once per game folder
 * (a mark), every listed key is set to its default, whatever an older version left in options.txt.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class KeyLayout {
    static final String MARK = "hexpiece-keys-5.5.2.txt";
    /** 6.4.9: the gate key moved off K (the original's Conqueror's Dominion's) once per game folder. */
    static final String GATES_MARK = "hexpiece-keys-6.4.9.txt";
    private static boolean reset;

    private KeyLayout() {
    }

    /** The keys Controls lists, each set to its default once: the seven move keys, G, H, J, R and P. */
    static KeyMapping[] shown() {
        return new KeyMapping[] {PieceKeys.SPECIAL_A, PieceKeys.SPECIAL_B, PieceKeys.EXTRA_C, PieceKeys.EXTRA_V, PieceKeys.EXTRA_B,
            PieceKeys.FRUIT_N, PieceKeys.FRUIT_M, HakiKeys.CONQUEROR, HakiKeys.OBSERVATION, PieceKeys.ARMAMENT, HakiKeys.ARMAMENT,
            HakiKeys.MASTERY};
    }

    /** {hidden, shown}: the original's fruit slots on Z, X, C, V and B, each following the move key on its letter. */
    static KeyMapping[][] twins() {
        return new KeyMapping[][] {{HakiKeys.SLOT_6, PieceKeys.SPECIAL_A}, {HakiKeys.MODE, PieceKeys.SPECIAL_B},
            {HakiKeys.SLOT_7, PieceKeys.EXTRA_C}, {HakiKeys.SLOT_8, PieceKeys.EXTRA_V}, {HakiKeys.STAR_GUN, PieceKeys.EXTRA_B}};
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (!reset) {
            reset = true;
            once(minecraft);
            gatesOnce(minecraft);
        }
        follow();
    }

    /**
     * The gate key on K (its first default, shared with the original's Conqueror's Dominion, which took its presses) moved to its own
     * default once per game folder; a key chosen by hand is left as it is.
     */
    static void gatesOnce(Minecraft minecraft) {
        try {
            File mark = new File(minecraft.f_91069_, GATES_MARK);
            if (mark.exists()) {
                return;
            }
            KeyMapping gates = PieceKeys.WILL_GATES;
            if ("key.keyboard.k".equals(gates.m_90865_())) {
                gates.setKeyModifierAndCode(gates.getDefaultKeyModifier(), gates.m_90861_());
                KeyMapping.m_90854_();
                minecraft.f_91066_.m_92169_();
            }
            Files.writeString(mark.toPath(), "HexPiece 6.4.9 moved the gate key off K once (to U).\n", StandardCharsets.UTF_8);
        } catch (Exception e) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: the gate key could not be moved", e);
        }
    }

    /** Every listed key to its default, once per game folder. */
    static void once(Minecraft minecraft) {
        try {
            File mark = new File(minecraft.f_91069_, MARK);
            if (mark.exists()) {
                return;
            }
            for (KeyMapping key : shown()) {
                key.setKeyModifierAndCode(key.getDefaultKeyModifier(), key.m_90861_());
            }
            KeyMapping.m_90854_();
            minecraft.f_91066_.m_92169_();
            Files.writeString(mark.toPath(), "HexPiece 5.5.2 set its keys to the new layout once: Z X C V B N M, G, H, J, R and P.\n",
                StandardCharsets.UTF_8);
        } catch (Exception e) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: the key layout could not be set", e);
        }
    }

    /** The hidden fruit slots onto their move keys (the key and its modifier), the key map rebuilt only when one moved. */
    static void follow() {
        boolean moved = false;
        for (KeyMapping[] twin : twins()) {
            KeyMapping hidden = twin[0];
            KeyMapping shown = twin[1];
            if (hidden == null || shown == null) {
                continue;
            }
            if (!hidden.m_90865_().equals(shown.m_90865_()) || hidden.getKeyModifier() != shown.getKeyModifier()) {
                hidden.setKeyModifierAndCode(shown.getKeyModifier(), shown.getKey());
                moved = true;
            }
        }
        if (moved) {
            KeyMapping.m_90854_();
        }
    }
}
