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
package com.hexhaki.piece.duo;

import com.hexhaki.piece.fleet.DecorCues.Cue;
import com.hexhaki.piece.cosy.LoveSounds;
import java.util.ArrayList;
import java.util.List;

/** What is heard of two at a decoration, and of one at a thing of their own: the game's own sounds, soft, on the ticks of cosy/DuoScene's and cosy/SoloScene's hands (pure). */
public final class DuoCues {
    private DuoCues() {
    }

    /** Every sound of a {@code move}, by its age; a held one's go on ({@link #again}). */
    public static List<Cue> of(DuoMove move) {
        List<Cue> out = new ArrayList<>();
        switch (move) {
            case CLINK -> out.add(new Cue(18, "block.amethyst_block.chime", 0.8F, 1.7F));
            case SIP -> out.add(new Cue(14, "entity.generic.drink", 0.35F, 1.2F));
            case TREAT -> out.add(new Cue(20, "entity.generic.drink", 0.35F, 1.35F));
            case FEED, FED -> {
                out.add(new Cue(DuoGame.BITTEN, "entity.generic.eat", 0.4F, 1.2F));
                out.add(new Cue(DuoGame.BITTEN + 6, "entity.generic.eat", 0.3F, 1.3F));
            }
            case CRUMB, RUFFLE, DRIED, COMB -> out.add(new Cue(14, "block.wool.step", 0.35F, 1.3F));
            case TUCK, SMELL, GIVE -> out.add(new Cue(DuoGame.TAKEN, "block.azalea_leaves.hit", 0.45F, 1.4F));
            case WRAP -> out.add(new Cue(8, "item.armor.equip_leather", 0.4F, 1.1F));
            case KISS -> out.add(new Cue(12, LoveSounds.LIPS, 0.45F, 1.0F));
            case CLOSE -> out.add(new Cue(8, LoveSounds.HUG, 0.45F, 0.95F));
            case REST -> out.add(new Cue(14, LoveSounds.HUG, 0.3F, 1.1F));
            case HOLD -> out.add(new Cue(14, LoveSounds.HANDS, 0.35F, 1.0F));
            case EARS -> out.add(new Cue(22, LoveSounds.GIGGLE, 0.35F, 1.15F));
            case PEEK -> out.add(new Cue(24, LoveSounds.GIGGLE, 0.3F, 1.05F));
            case WHISPER -> {
                for (int t = 16; t < 44; t += 9) {
                    out.add(new Cue(t, LoveSounds.WHISPER, 0.22F, 1.3F + t % 4 * 0.07F));
                }
            }
            case STEADY -> out.add(new Cue(6, "item.spyglass.use", 0.5F, 1.1F));
            default -> {
            }
        }
        return out;
    }

    /** What is heard as {@code move} is over; null: nothing. */
    public static Cue let(DuoMove move) {
        return move == DuoMove.KISS ? new Cue(0, LoveSounds.SMACK, 0.5F, 1.0F) : null;
    }

    /** What goes on while {@code move} is held, {@code age} ticks in; null: nothing now. */
    public static Cue again(DuoMove move, int age) {
        if (age < 20) {
            return null;
        }
        return switch (move) {
            case RUFFLE, DRIED -> age % 11 == 0 ? new Cue(age, "block.wool.step", 0.28F, 1.2F + age % 3 * 0.08F) : null;
            case COMB, STROKE -> age % 26 == 0 ? new Cue(age, "block.wool.step", 0.18F, 1.5F) : null;
            case KISS -> LoveSounds.held(age - 12);
            case CLOSE -> age > 40 && age % 23 == 0 ? new Cue(age, LoveSounds.HEARTBEAT, 0.3F, 1.0F) : null;
            case SIP, TREAT -> age % 46 == 0 ? new Cue(age, "entity.generic.drink", 0.3F, 1.2F) : null;
            default -> null;
        };
    }

    /** Every sound of a thing of their own. */
    public static List<Cue> of(Solo what) {
        List<Cue> out = new ArrayList<>();
        switch (what) {
            case SIP -> {
                out.add(new Cue(8, "block.decorated_pot.place", 0.35F, 1.6F));
                out.add(new Cue(62, "entity.generic.drink", 0.35F, 1.2F));
                out.add(new Cue(134, "entity.generic.drink", 0.35F, 1.15F));
                out.add(new Cue(182, "block.decorated_pot.place", 0.35F, 1.4F));
            }
            case NIBBLE -> {
                for (int t = 45; t <= 121; t += 38) {
                    out.add(new Cue(t, "entity.generic.eat", 0.35F, 1.2F));
                    out.add(new Cue(t + 8, "entity.generic.eat", 0.25F, 1.3F));
                }
            }
            case WATER -> {
                for (int t = 34; t < 92; t += 9) {
                    out.add(new Cue(t, "block.pointed_dripstone.drip_water", 0.9F, 1.1F + t % 4 * 0.1F));
                }
            }
            case TRIM -> {
                for (int t = 12; t < 126; t += 26) {
                    out.add(new Cue(t, "entity.sheep.shear", 0.28F, 1.55F));
                    out.add(new Cue(t + 6, "entity.sheep.shear", 0.28F, 1.7F));
                }
            }
            case SCAN -> out.add(new Cue(8, "item.spyglass.use", 0.6F, 1.0F));
            case READ -> {
                out.add(new Cue(8, "item.book.page_turn", 0.5F, 0.9F));
                out.add(new Cue(86, "item.book.page_turn", 0.6F, 1.1F));
                out.add(new Cue(166, "item.book.page_turn", 0.6F, 1.15F));
                out.add(new Cue(242, "item.book.put", 0.4F, 1.0F));
            }
            case SNIFF -> out.add(new Cue(10, "block.azalea_leaves.hit", 0.4F, 1.4F));
            case WRITE -> {
                for (int t = 14; t < 172; t += 13) {
                    if (t < 80 || t > 120) {
                        out.add(new Cue(t, "entity.villager.work_cartographer", 0.18F, 1.5F + t % 3 * 0.05F));
                    }
                }
            }
            case FOLD -> {
                out.add(new Cue(8, "block.wool.place", 0.35F, 1.3F));
                out.add(new Cue(40, "block.wool.step", 0.4F, 1.1F));
                out.add(new Cue(72, "block.wool.step", 0.4F, 1.2F));
            }
            case PICK -> {
                out.add(new Cue(Solo.PLUCKED + 18, "item.bundle.insert", 0.5F, 1.0F));
                out.add(new Cue(Solo.GATHERED, "block.sweet_berry_bush.pick_berries", 0.5F, 1.1F));
                out.add(new Cue(100, "item.bundle.insert", 0.5F, 1.1F));
            }
            case OFFER -> {
                out.add(new Cue(Solo.GIVEN, "item.bundle.drop_contents", 0.6F, 1.1F));
                out.add(new Cue(Solo.GIVEN + 3, "entity.item.pickup", 0.4F, 1.2F));
            }
            case STORE -> {
                out.add(new Cue(12, "block.barrel.open", 0.5F, 1.1F));
                out.add(new Cue(36, "item.bundle.insert", 0.5F, 1.0F));
                out.add(new Cue(54, "item.bundle.insert", 0.5F, 1.1F));
                out.add(new Cue(Solo.STORED, "item.bundle.insert", 0.5F, 0.95F));
                out.add(new Cue(94, "block.barrel.close", 0.5F, 1.1F));
            }
            case TIDY -> {
                // (a chest ashore has its own lid's sound: server/ChoreServer)
                out.add(new Cue(22, "item.bundle.insert", 0.45F, 0.9F));
                out.add(new Cue(32, "item.bundle.insert", 0.45F, 1.1F));
                out.add(new Cue(42, "item.bundle.remove_one", 0.5F, 1.0F));
                out.add(new Cue(Solo.TIDIED, "item.bundle.insert", 0.5F, 1.0F));
            }
            default -> {
            }
        }
        out.sort((a, b) -> Integer.compare(a.tick(), b.tick()));
        return out;
    }
}
