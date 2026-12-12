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
package com.hexhaki.piece;

/**
 * 4.6.7 (the owner, item 18: fruit users in their full forms "don't, like, show signs of taking damage. At least there's no hit markers
 * or anything ... They don't really demonstrate pain right now. Especially the Dragon, Phoenix, the new [Itsumade]"), pure: what a full
 * form does when it is hurt, past 4.6.3's red flash (client/FormHurt). It flinches: rears back at the blow and shakes, easing out over
 * the hurt time ({@link #flinch}, {@link #shake}); and it cries as the creature it is, not as a person: the human hurt grunt swapped
 * for the form's own (Minecraft's sounds, tools/vanilla_sounds.py FORMS: client/FormPainSounds).
 */
public final class FormPain {
    /** Minecraft's hurt time (ticks) at the blow, counting down (LivingEntity.hurtDuration for every ordinary hurt). */
    public static final int HURT = 10;
    /** How far a form rears back at the blow (degrees), and how far it shakes side to side. */
    public static final float REAR = 20.0F;
    public static final float SHAKE = 8.0F;

    /** The forms' cries (sounds.json: Minecraft's own creatures' hurt sounds). */
    public static final String DRAGON = "piece.form.pain_dragon";
    public static final String PHOENIX = "piece.form.pain_phoenix";
    public static final String ITSUMADE = "piece.form.pain_itsumade";
    /** 5.8.8: the Bakotsu's. */
    public static final String BAKOTSU = "piece.form.pain_bakotsu";
    /** The SandWorm's. */
    public static final String SANDWORM = "piece.form.pain_sandworm";
    public static final String[] SOUNDS = {DRAGON, PHOENIX, ITSUMADE, BAKOTSU, SANDWORM};

    private FormPain() {
    }

    /** 0..1: how much the form flinches with {@code left} hurt ticks left (0: none), {@code partial} into the tick: sharp, then easing out. */
    public static float flinch(int left, float partial) {
        if (left <= 0 || left > HURT) {
            return 0.0F;
        }
        float since = (HURT - left) + partial;
        float t = since / HURT;
        if (t >= 1.0F) {
            return 0.0F;
        }
        float in = Math.min(1.0F, (since + 0.5F) / 1.5F);
        return in * (1.0F - t) * (1.0F - t);
    }

    /** -1..1: the side-to-side shake of a flinch (times {@link #SHAKE} and the flinch). */
    public static float shake(int left, float partial) {
        float since = (HURT - Math.max(0, left)) + partial;
        return (float) Math.sin(since * 2.6);
    }

    /**
     * How the flinch turns a form with its tail on the ground ({@code perch} 0 in the air, 1 standing): in the air it rears back (1);
     * standing it cowers (-0.5: the head dips, the tail lifts), since rearing about its feet sinks a tail lying on the ground into it.
     */
    public static float rear(float perch) {
        float p = Math.max(0.0F, Math.min(1.0F, perch));
        return 1.0F - 1.5F * p;
    }

    /** Whether a sound (Minecraft's, by its path) is a person's hurt grunt (entity.player.hurt and its fire, drowning, freezing, berry kinds). */
    public static boolean humanHurt(String namespace, String path) {
        return "minecraft".equals(namespace) && path != null && path.startsWith("entity.player.hurt");
    }
}
