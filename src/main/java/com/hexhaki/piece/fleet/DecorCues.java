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
package com.hexhaki.piece.fleet;

import java.util.ArrayList;
import java.util.List;

/**
 * What a decoration sounds like as it is used: which of the game's own sounds falls on which tick, against how it moves (fleet/Decor.pose).
 * Pure.
 */
public final class DecorCues {
    /** One of the game's sounds ("block.bell.use"), its tick, loudness and pitch. */
    public record Cue(int tick, String sound, float loud, float pitch) {
    }

    private DecorCues() {
    }

    private static final int[] CLANGS = {0, 5, 9, 15, 20, 24, 30, 36};

    /** Every sound of one use of {@code what} ({@code arg}: what came with it), in the order they fall. */
    public static List<Cue> of(Decor what, int arg) {
        List<Cue> out = new ArrayList<>();
        switch (what) {
            case TEA -> {
                out.add(new Cue(2, "block.decorated_pot.place", 0.5F, 1.6F));
                out.add(new Cue(14, "item.bottle.fill", 0.6F, 1.25F));
                out.add(new Cue(48, "block.decorated_pot.place", 0.5F, 1.4F));
                out.add(new Cue(56, "entity.generic.drink", 0.6F, 1.1F));
            }
            case BREAD -> {
                out.add(new Cue(0, "block.wood.hit", 0.6F, 1.7F));
                out.add(new Cue(8, "entity.generic.eat", 0.6F, 1.0F));
                out.add(new Cue(13, "entity.generic.eat", 0.5F, 1.1F));
            }
            case PANS -> {
                for (int i = 0; i < CLANGS.length; i++) {
                    out.add(new Cue(CLANGS[i], i % 3 == 2 ? "block.bell.use" : "block.anvil.land", i % 3 == 2 ? 0.7F : 0.28F, 1.55F + 0.12F * (i % 4)));
                }
            }
            case SPICE -> {
                out.add(new Cue(0, "block.barrel.open", 0.45F, 1.7F));
                out.add(new Cue(12, "block.sand.fall", 0.4F, 1.8F));
                out.add(new Cue(26, "block.barrel.close", 0.45F, 1.7F));
            }
            case HERBS, FLOWERS -> out.add(new Cue(2, what == Decor.HERBS ? "block.sweet_berry_bush.pick_berries" : "block.azalea_leaves.hit", 0.7F, 1.2F));
            case FERN -> {
                out.add(new Cue(2, "item.bucket.empty", 0.45F, 1.6F));
                out.add(new Cue(20, "block.growing_plant.crop", 0.5F, 1.2F));
                if (arg == 1) {
                    out.add(new Cue(26, "block.note_block.chime", 0.7F, 1.4F));
                }
            }
            case BONSAI -> {
                out.add(new Cue(2, "entity.sheep.shear", 0.45F, 1.5F));
                out.add(new Cue(13, "entity.sheep.shear", 0.45F, 1.65F));
                out.add(new Cue(24, "entity.sheep.shear", 0.45F, 1.55F));
                out.add(new Cue(36, "block.note_block.chime", 0.5F, 1.0F));
            }
            case CLOCK -> {
                for (int i = 0; i < arg; i++) {
                    out.add(new Cue(Decor.stroke(i), "block.bell.use", 0.8F, 1.5F));
                }
            }
            case COMPASS -> out.add(new Cue(1, "block.copper.hit", 0.5F, 1.6F));
            case SEXTANT -> {
                out.add(new Cue(1, "block.copper.hit", 0.5F, 1.4F));
                out.add(new Cue(16, "block.wooden_button.click_on", 0.5F, 1.8F));
            }
            case SANDGLASS -> {
                out.add(new Cue(0, "block.wood.place", 0.6F, 1.3F));
                out.add(new Cue(14, "block.sand.fall", 0.6F, 1.4F));
            }
            case SPYGLASS -> out.add(new Cue(0, "item.spyglass.use", 0.9F, 1.0F));
            case CHART -> out.add(new Cue(0, "ui.cartography_table.take_result", 0.7F, 1.1F));
            case JOURNALS -> {
                out.add(new Cue(4, "item.book.page_turn", 0.9F, 1.0F));
                out.add(new Cue(38, "item.book.put", 0.6F, 1.0F));
            }
            case DESK, LETTER -> {
                for (int t = 9; t < what.moves - 14; t += 7) {
                    out.add(new Cue(t, "entity.villager.work_cartographer", 0.35F, 1.5F + 0.05F * (t % 3)));
                }
                out.add(new Cue(what.moves - 4, "item.book.page_turn", 0.7F, 1.2F));
            }
            case MUSIC -> {
                if (arg >= 0) {
                    for (int t = 0; t < 12; t += 3) {
                        out.add(new Cue(t, "block.wooden_button.click_on", 0.35F, 1.7F + 0.02F * t));
                    }
                } else {
                    out.add(new Cue(0, "block.barrel.close", 0.5F, 1.6F));
                }
            }
            case COAT -> out.add(new Cue(0, "item.armor.equip_leather", 0.9F, 1.0F));
            case LINEN -> out.add(new Cue(2, "block.wool.place", 0.9F, 1.2F));
            case SEWING -> {
                out.add(new Cue(6, "entity.leash_knot.place", 0.5F, 1.6F));
                out.add(new Cue(20, "entity.leash_knot.place", 0.5F, 1.75F));
                out.add(new Cue(34, "item.armor.equip_leather", 0.7F, 1.3F));
            }
            case RING -> {
                out.add(new Cue(0, "entity.fishing_bobber.throw", 0.9F, 0.7F));
                out.add(new Cue(14, "entity.fishing_bobber.splash", 0.6F, 0.9F));
                out.add(new Cue(20, "entity.fishing_bobber.retrieve", 0.8F, 0.8F));
            }
            case NET -> {
                out.add(new Cue(4, "entity.fishing_bobber.throw", 1.0F, 0.6F));
                out.add(new Cue(22, "entity.fishing_bobber.splash", 0.8F, 0.8F));
                out.add(new Cue(44, "entity.fishing_bobber.retrieve", 1.0F, 0.6F));
                out.add(new Cue(60, "entity.player.splash", 0.4F, 1.3F));
            }
            case TACKLE -> {
                for (int t = 0; t < 50; t += 10) {
                    out.add(new Cue(t, "block.chain.hit", 0.8F, 0.8F + 0.06F * (t % 20) / 10.0F));
                }
            }
            case SAW -> {
                out.add(new Cue(1, "item.axe.strip", 0.7F, 0.8F));
                out.add(new Cue(8, "item.axe.strip", 0.7F, 0.95F));
                out.add(new Cue(15, "block.wood.break", 0.7F, 1.0F));
            }
            case ORCHARD -> {
                out.add(new Cue(3, "block.azalea_leaves.hit", 0.5F, 1.1F));
                out.add(new Cue(6, "block.sweet_berry_bush.pick_berries", 0.8F, 1.0F));
            }
            case SNACK -> {
                out.add(new Cue(2, "block.decorated_pot.place", 0.4F, 1.7F));
                out.add(new Cue(9, "entity.generic.eat", 0.6F, 1.0F));
                out.add(new Cue(14, "entity.generic.eat", 0.5F, 1.1F));
            }
            case PIANO -> out.add(new Cue(0, arg >= 0 ? "block.wood.hit" : "block.barrel.close", 0.4F, 1.5F));
            case GLOBE -> {
                for (int t = 0, step = 3; t < 70; t += step, step += 2) {
                    out.add(new Cue(t, "block.wooden_button.click_on", 0.3F, 1.8F - 0.008F * t));
                }
            }
            case WEATHER -> {
                out.add(new Cue(0, "block.copper.hit", 0.5F, 1.5F));
                out.add(new Cue(8, "entity.phantom.flap", 0.25F, 1.6F));
            }
            case LOG -> {
                out.add(new Cue(0, "entity.fishing_bobber.throw", 0.7F, 0.8F));
                for (int t = 4; t < 38; t += 4) {
                    out.add(new Cue(t, "block.wooden_button.click_on", 0.3F, 1.5F));
                }
                out.add(new Cue(42, "entity.fishing_bobber.retrieve", 0.7F, 0.9F));
            }
            case BELLOWS -> {
                for (int i = 0; i < 3; i++) {
                    out.add(new Cue(9 + 18 * i, "block.fire.extinguish", 0.18F, 0.6F));
                    out.add(new Cue(10 + 18 * i, "block.furnace.fire_crackle", 0.8F, 1.0F));
                }
            }
            case PAINT -> {
                out.add(new Cue(1, "item.bucket.empty", 0.4F, 1.6F));
                out.add(new Cue(10, "block.slime_block.step", 0.5F, 1.3F));
                out.add(new Cue(18, "item.dye.use", 0.8F, 1.0F));
            }
            case HELMET -> {
                out.add(new Cue(0, "item.armor.equip_iron", 0.9F, 0.8F));
                out.add(new Cue(10, "ambient.underwater.enter", 0.4F, 1.4F));
            }
            case CREST -> out.add(new Cue(0, "item.armor.equip_elytra", 1.0F, 0.9F));
            default -> {
                // the anchor has its own sound, the mirror none
            }
        }
        return out;
    }
}
