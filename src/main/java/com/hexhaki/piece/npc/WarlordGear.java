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
package com.hexhaki.piece.npc;

/**
 * What stands off the warlords' bodies, pure (tools/warlord_skins.py paints and writes it): each one's boxes, by npc/WarlordRules.Who's
 * order: the part it hangs from ({@link #PARTS}), its corner, its size and how far it is grown (model pixels, y down, the front toward -z),
 * its place on the sheet ({@link #SHEET} units a side), the point it turns about and its turn (degrees).
 */
public final class WarlordGear {
    /** The parts by number: the player model's, and a cape that hangs from the body's shoulders and swings. */
    public static final String[] PARTS = {"head", "body", "right_arm", "left_arm", "right_leg", "left_leg", "cape"};
    public static final int CAPE = 6;
    public static final int SHEET = 128;
    /** Whether each has a man's broad arms (else the slim ones). */
    public static final boolean[] WIDE = {false, false, true, true, false, true, false, true};

    private static final float[][][] BOXES = {
        // sojin
        {
            {0F, -9F, -8F, -9F, 18F, 1F, 18F, 0.18F, 0F, 0F, 0F, 0F, 0F, 7F, 0F, 0F},
            {0F, -7F, -9F, -7F, 14F, 1F, 14F, 0.14F, 72F, 0F, 0F, 0F, 0F, 7F, 0F, 0F},
            {0F, -5F, -10F, -5F, 10F, 1F, 10F, 0.1F, 8F, 19F, 0F, 0F, 0F, 7F, 0F, 0F},
            {0F, -3F, -11F, -3F, 6F, 1F, 6F, 0.06F, 0F, 33F, 0F, 0F, 0F, 7F, 0F, 0F},
            {0F, -1F, -12F, -1F, 2F, 1F, 2F, 0.02F, 24F, 33F, 0F, 0F, 0F, 7F, 0F, 0F},
            {1F, -5F, -1F, -3F, 10F, 3F, 6F, 0F, 56F, 19F, 0F, 0F, 0F, 0F, 0F, 0F},
            {6F, -4F, 1F, 0F, 3F, 13F, 1F, 0F, 0F, 19F, 0F, 0F, 0F, 4F, 0F, 6F},
            {6F, 0F, 1F, 0F, 3F, 10F, 1F, 0F, 48F, 19F, 0F, 0F, 0F, 7F, 0F, -5F},
            {1F, -5F, 8F, -3F, 10F, 3F, 6F, -0.4F, 88F, 19F, 0F, 0F, 0F, 0F, 0F, 0F},
        },
        // seraphine
        {
            {0F, -5F, -11F, -5F, 10F, 3F, 10F, 0F, 48F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -4F, -8F, -4F, 8F, 1F, 8F, 0.75F, 88F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -4F, 0F, -3F, 8F, 1F, 3F, 0F, 72F, 22F, 0F, -7.6F, -4.2F, 14F, 0F, 0F},
            {0F, -1F, -10F, -6F, 2F, 2F, 1F, 0.1F, 122F, 22F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -4F, -2F, 0F, 8F, 13F, 1F, 0F, 30F, 0F, 0F, -1F, 3.4F, 5F, 0F, 0F},
            {2F, -3F, -3F, -3F, 5F, 1F, 6F, 0.1F, 28F, 22F, 0F, 0F, 0F, 0F, 0F, 0F},
            {3F, -2F, -3F, -3F, 5F, 1F, 6F, 0.1F, 50F, 22F, 0F, 0F, 0F, 0F, 0F, 0F},
            {2F, -3F, -2F, -3F, 1F, 2F, 6F, 0.12F, 0F, 22F, 0F, 0F, 0F, 0F, 0F, 0F},
            {3F, 2F, -2F, -3F, 1F, 2F, 6F, 0.12F, 14F, 22F, 0F, 0F, 0F, 0F, 0F, 0F},
            {6F, -7F, 0F, 0F, 14F, 21F, 1F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {1F, -6F, -1F, 1F, 12F, 2F, 2F, 0F, 94F, 22F, 0F, 0F, 0F, 0F, 0F, 0F},
        },
        // halvard
        {
            {0F, -5F, -10F, -5F, 10F, 5F, 10F, -0.2F, 58F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -4F, -11F, -4F, 8F, 1F, 8F, 0F, 0F, 33F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -1F, -12F, -5F, 2F, 7F, 10F, 0.05F, 34F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -1F, -6F, -6F, 2F, 4F, 1F, 0F, 104F, 33F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -5F, -5F, -5F, 1F, 5F, 3F, 0.05F, 52F, 33F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, 4F, -5F, -5F, 1F, 5F, 3F, 0.05F, 60F, 33F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, 0F, -6F, 0F, 1F, 7F, 4F, 0F, 44F, 21F, -5.2F, -7F, 0F, -28F, 0F, -14F},
            {0F, -1F, -6F, 0F, 1F, 7F, 4F, 0F, 54F, 21F, 5.2F, -7F, 0F, -28F, 0F, 14F},
            {0F, 0F, -5F, 2F, 1F, 5F, 4F, 0F, 32F, 33F, -5.4F, -6F, 0F, -44F, 0F, -14F},
            {0F, -1F, -5F, 2F, 1F, 5F, 4F, 0F, 42F, 33F, 5.4F, -6F, 0F, -44F, 0F, 14F},
            {0F, -4F, -2F, -6F, 8F, 4F, 2F, 0F, 84F, 33F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -3F, 2F, -6F, 2F, 5F, 2F, 0F, 68F, 33F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, 1F, 2F, -6F, 2F, 5F, 2F, 0F, 76F, 33F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -1F, 2F, -6F, 2F, 3F, 2F, 0F, 110F, 33F, 0F, 0F, 0F, 0F, 0F, 0F},
            {1F, -7F, -2F, -4F, 14F, 4F, 8F, 0.35F, 0F, 21F, 0F, 0F, 0F, 0F, 0F, 0F},
            {2F, -5F, -3F, -3F, 6F, 4F, 6F, 0.2F, 64F, 21F, 0F, 0F, 0F, 0F, 0F, 0F},
            {3F, -1F, -3F, -3F, 6F, 4F, 6F, 0.2F, 88F, 21F, 0F, 0F, 0F, 0F, 0F, 0F},
            {6F, -8F, 1F, 1F, 16F, 20F, 1F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
        },
        // rashomaru
        {
            {0F, -1.5F, -4F, -1.5F, 3F, 4F, 3F, 0.1F, 28F, 16F, -3F, -7F, -2F, 10F, 0F, -48F},
            {0F, -1F, -5F, -1F, 2F, 5F, 2F, 0.25F, 40F, 16F, -5.675F, -9.409F, -2F, 10F, 0F, -28F},
            {0F, -0.5F, -4F, -0.5F, 1F, 4F, 1F, 0.25F, 72F, 16F, -7.835F, -13.47F, -2F, 10F, 0F, -2F},
            {0F, -1.5F, -4F, -1.5F, 3F, 4F, 3F, 0.1F, 48F, 16F, 3F, -7F, -2F, 10F, 0F, 48F},
            {0F, -1F, -5F, -1F, 2F, 5F, 2F, 0.25F, 60F, 16F, 5.675F, -9.409F, -2F, 10F, 0F, 28F},
            {0F, -0.5F, -4F, -0.5F, 1F, 4F, 1F, 0.25F, 76F, 16F, 7.835F, -13.47F, -2F, 10F, 0F, 2F},
            {0F, -5F, -9F, 1F, 10F, 12F, 4F, 0F, 0F, 0F, 0F, 0F, 0F, 8F, 0F, 0F},
            {0F, -4F, 2F, 2F, 8F, 6F, 3F, 0F, 72F, 0F, 0F, 0F, 0F, 14F, 0F, 0F},
            {1F, -5F, 9F, -3F, 10F, 2F, 6F, 0.15F, 94F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {1F, 3F, 8F, -4F, 3F, 4F, 1F, 0F, 80F, 16F, 0F, 0F, 0F, 0F, 0F, 0F},
            {1F, -4F, 11F, -4F, 1F, 4F, 1F, -0.2F, 88F, 16F, 0F, 0F, 0F, 0F, 0F, 0F},
            {1F, -1F, 11F, -4F, 1F, 5F, 1F, -0.2F, 68F, 16F, 0F, 0F, 0F, 0F, 0F, 0F},
            {1F, 2F, 11F, -4F, 1F, 4F, 1F, -0.2F, 92F, 16F, 0F, 0F, 0F, 0F, 0F, 0F},
            {1F, -5F, 0.4F, -3.6F, 10F, 2F, 1F, 0F, 96F, 16F, 0F, 0F, 0F, 0F, 0F, 0F},
            {1F, -6F, 0.4F, -3F, 1F, 2F, 6F, 0F, 0F, 16F, 0F, 0F, 0F, 0F, 0F, 0F},
            {1F, 5F, 0.4F, -3F, 1F, 2F, 6F, 0F, 14F, 16F, 0F, 0F, 0F, 0F, 0F, 0F},
            {1F, -5F, 0.4F, 2.6F, 10F, 2F, 1F, 0F, 0F, 24F, 0F, 0F, 0F, 0F, 0F, 0F},
            {1F, -2F, 2.4F, -3.6F, 4F, 2F, 1F, 0F, 22F, 24F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -3F, -3.2F, -4.7F, 1F, 2F, 1F, -0.12F, 32F, 24F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, 2F, -3.2F, -4.7F, 1F, 2F, 1F, -0.12F, 36F, 24F, 0F, 0F, 0F, 0F, 0F, 0F},
            {4F, -3F, -1F, -3F, 5F, 6F, 6F, 0F, 28F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {5F, -2F, -1F, -3F, 5F, 6F, 6F, 0F, 50F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
        },
        // valeria
        {
            {0F, -5F, -9F, -5F, 10F, 1F, 10F, -0.25F, 72F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -4.5F, -11F, -5F, 1F, 2F, 1F, 0.05F, 86F, 23F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -2.5F, -12F, -5F, 1F, 3F, 1F, 0.05F, 78F, 23F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -0.5F, -14F, -5F, 1F, 5F, 1F, 0.05F, 74F, 23F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, 1.5F, -12F, -5F, 1F, 3F, 1F, 0.05F, 82F, 23F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, 3.5F, -11F, -5F, 1F, 2F, 1F, 0.05F, 90F, 23F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -5F, -11F, -3F, 1F, 2F, 1F, 0F, 94F, 23F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, 4F, -11F, -3F, 1F, 2F, 1F, 0F, 98F, 23F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -5F, -11F, 0F, 1F, 2F, 1F, 0F, 102F, 23F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, 4F, -11F, 0F, 1F, 2F, 1F, 0F, 106F, 23F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -5F, -11F, 3F, 1F, 2F, 1F, 0F, 110F, 23F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, 4F, -11F, 3F, 1F, 2F, 1F, 0F, 114F, 23F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -4F, -1F, 0F, 8F, 14F, 1F, 0F, 30F, 0F, 0F, -1F, 3.4F, 4F, 0F, 0F},
            {1F, -5F, -6F, 0F, 10F, 7F, 1F, 0F, 52F, 23F, 0F, 0F, 2.4F, -16F, 0F, 0F},
            {1F, 0F, -5F, -3F, 1F, 6F, 5F, 0F, 112F, 0F, -5.2F, 0F, 0.6F, 0F, 0F, -20F},
            {1F, -1F, -5F, -3F, 1F, 6F, 5F, 0F, 0F, 23F, 5.2F, 0F, 0.6F, 0F, 0F, 20F},
            {6F, -7F, 0F, 0F, 14F, 22F, 1F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {2F, -3F, -3F, -3F, 4F, 3F, 6F, 0.1F, 12F, 23F, 0F, 0F, 0F, 0F, 0F, 0F},
            {3F, -1F, -3F, -3F, 4F, 3F, 6F, 0.1F, 32F, 23F, 0F, 0F, 0F, 0F, 0F, 0F},
            {2F, -5F, -4F, -1F, 3F, 1F, 2F, 0F, 118F, 23F, 0F, 0F, 0F, 0F, 0F, 24F},
            {3F, 2F, -4F, -1F, 3F, 1F, 2F, 0F, 0F, 34F, 0F, 0F, 0F, 0F, 0F, -24F},
            {4F, -3F, -1F, -2F, 1F, 10F, 5F, 0.05F, 48F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {5F, 2F, -1F, -2F, 1F, 10F, 5F, 0.05F, 60F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
        },
        // steele
        {
            {1F, -5F, -2F, -3F, 10F, 3F, 6F, 0.1F, 24F, 24F, 0F, 0F, 0F, 0F, 0F, 0F},
            {1F, -5F, -4F, 1F, 10F, 4F, 2F, 0F, 24F, 35F, 0F, 0F, 2F, -12F, 0F, 0F},
            {2F, -5F, -3F, -3F, 6F, 5F, 6F, 0.15F, 38F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {3F, -1F, -3F, -3F, 6F, 5F, 6F, 0.15F, 62F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {2F, -6F, -4F, -3F, 6F, 1F, 6F, 0.1F, 84F, 24F, 0F, 0F, 0F, 0F, 0F, 0F},
            {3F, 0F, -4F, -3F, 6F, 1F, 6F, 0.1F, 0F, 35F, 0F, 0F, 0F, 0F, 0F, 0F},
            {2F, -6F, -3F, -3F, 1F, 3F, 6F, 0.12F, 56F, 24F, 0F, 0F, 0F, 0F, 0F, 0F},
            {3F, 5F, -3F, -3F, 1F, 3F, 6F, 0.12F, 70F, 24F, 0F, 0F, 0F, 0F, 0F, 0F},
            {2F, -4F, 6F, -3F, 6F, 5F, 6F, 0.05F, 86F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {3F, -2F, 6F, -3F, 6F, 5F, 6F, 0.05F, 0F, 24F, 0F, 0F, 0F, 0F, 0F, 0F},
            {6F, -9F, -1F, 0F, 18F, 23F, 1F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -0.5F, -0.5F, -2.7F, 1F, 1F, 3F, 0F, 48F, 35F, 1.5F, -1.6F, -4F, 8F, -14F, 0F},
        },
        // hale
        {
            {0F, -5F, -10F, -5F, 10F, 3F, 10F, 0F, 58F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -4F, -8F, -4F, 8F, 1F, 8F, 0.75F, 22F, 24F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -4F, 0F, -3F, 8F, 1F, 3F, 0F, 88F, 35F, 0F, -7.2F, -4.2F, 16F, 0F, 0F},
            {0F, -1F, -9F, -6F, 2F, 2F, 1F, 0.1F, 110F, 35F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -4F, -2F, 0F, 8F, 5F, 2F, 0F, 0F, 35F, 0F, -1F, 3.2F, 16F, 0F, 0F},
            {1F, -5F, -3F, 1F, 10F, 4F, 2F, 0.32F, 64F, 35F, 0F, 0F, 0F, 0F, 0F, 0F},
            {1F, -5F, -2F, -3F, 3F, 3F, 5F, 0.32F, 54F, 24F, 0F, 0F, 0F, 0F, 0F, 0F},
            {1F, 2F, -2F, -3F, 3F, 3F, 5F, 0.32F, 70F, 24F, 0F, 0F, 0F, 0F, 0F, 0F},
            {2F, -4F, -3F, -3F, 5F, 5F, 6F, 0.15F, 98F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {3F, -1F, -3F, -3F, 5F, 5F, 6F, 0.15F, 0F, 24F, 0F, 0F, 0F, 0F, 0F, 0F},
            {2F, -5F, -4F, -3F, 5F, 1F, 6F, 0.1F, 20F, 35F, 0F, 0F, 0F, 0F, 0F, 0F},
            {3F, 0F, -4F, -3F, 5F, 1F, 6F, 0.1F, 42F, 35F, 0F, 0F, 0F, 0F, 0F, 0F},
            {2F, -5F, -3F, -3F, 1F, 2F, 6F, 0.12F, 86F, 24F, 0F, 0F, 0F, 0F, 0F, 0F},
            {3F, 4F, -3F, -3F, 1F, 2F, 6F, 0.12F, 100F, 24F, 0F, 0F, 0F, 0F, 0F, 0F},
            {6F, -8F, -1F, 0F, 16F, 23F, 1F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {4F, -3F, -1F, -2F, 1F, 9F, 5F, 0.05F, 34F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {5F, 2F, -1F, -2F, 1F, 9F, 5F, 0.05F, 46F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
        },
        // blackmaw
        {
            {1F, -4F, 0F, -4F, 4F, 4F, 8F, 0.3F, 38F, 0F, -2.5F, 0F, 0F, 0F, 0F, -8F},
            {1F, 0F, 0F, -4F, 4F, 4F, 8F, 0.3F, 62F, 0F, 2.5F, 0F, 0F, 0F, 0F, 8F},
            {1F, -5F, -3F, 2F, 10F, 4F, 3F, 0.35F, 24F, 22F, 0F, 0F, 0F, 0F, 0F, 0F},
            {2F, -5F, -3F, -3F, 6F, 5F, 6F, 0.2F, 86F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {3F, -1F, -3F, -3F, 6F, 5F, 6F, 0.2F, 0F, 22F, 0F, 0F, 0F, 0F, 0F, 0F},
            {2F, -6F, -4F, -3F, 6F, 1F, 6F, 0.05F, 50F, 22F, 0F, 0F, 0F, 0F, 0F, 0F},
            {3F, 0F, -4F, -3F, 6F, 1F, 6F, 0.05F, 74F, 22F, 0F, 0F, 0F, 0F, 0F, 0F},
            {2F, -7F, -7F, -1F, 1F, 4F, 2F, 0F, 98F, 22F, 0F, 0F, 0F, 0F, 0F, 0F},
            {3F, 6F, -7F, -1F, 1F, 4F, 2F, 0F, 104F, 22F, 0F, 0F, 0F, 0F, 0F, 0F},
            {2F, -5F, -6F, -2F, 1F, 3F, 1F, 0F, 110F, 22F, 0F, 0F, 0F, 0F, 0F, 0F},
            {3F, 4F, -6F, -2F, 1F, 3F, 1F, 0F, 114F, 22F, 0F, 0F, 0F, 0F, 0F, 0F},
            {6F, -9F, 0F, 1F, 18F, 21F, 1F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {1F, -4F, 3F, -3F, 8F, 1F, 1F, -0.1F, 4F, 33F, 0F, 0F, 0F, 0F, 0F, 0F},
            {1F, -3F, 4F, -3F, 6F, 1F, 1F, -0.1F, 22F, 33F, 0F, 0F, 0F, 0F, 0F, 0F},
            {1F, -1F, 5F, -4F, 2F, 2F, 1F, 0F, 118F, 22F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, -5F, -3F, -1F, 1F, 2F, 1F, 0.05F, 124F, 22F, 0F, 0F, 0F, 0F, 0F, 0F},
            {0F, 4F, -3F, -1F, 1F, 2F, 1F, 0.05F, 0F, 33F, 0F, 0F, 0F, 0F, 0F, 0F},
        },
    };

    private WarlordGear() {
    }

    public static float[][] of(WarlordRules.Who who) {
        return BOXES[who.ordinal()];
    }
}
