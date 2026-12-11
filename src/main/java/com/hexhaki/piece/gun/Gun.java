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
package com.hexhaki.piece.gun;

import com.hexhaki.piece.sword.Katana;

/**
 * 3.8.8: the guns (the owner's category Gun: "Pistols, usually held with one hand (right) in a badass pose, all weapons only shoot 1
 * bullet at a time, and auto reloads after, bullets are also the same model from now one"). Each is one of the owner's models, baked by
 * tools/gun_bake.py into art/gun and packed by build.py ({@code assets/hexhaki/gun/<key>.hkm}); every gun fires the same bullet, the
 * owner's lead ball ({@link #BULLET}). Every gun the owner gives from now on is one more constant here, played by the same animations
 * (the owner: "these animations will serve for every gun from now on").
 *
 * <p>4.9.4: the owner's Marine Longarm (input/rifle/Marine_Longarm.blend, baked by tools/rifle_bake.py), the first long gun: held in
 * both hands ({@link #twoHanded}), its own clips (tools/gun_anims.py, the "rifle_" set: the owner's "ambient / proper big rifle
 * holding, same as the pistol") and its own numbers (GunRules.LONGARM). Each gun's places on its model (px, its frame): the trigger
 * (the right finger's), the muzzle's centre, the left hand's on a long gun's fore-end, its butt's middle, its hammer.
 */
public enum Gun {
    FLINTLOCK("flintlock", "Flintlock Pistol",
        "A brass-mouthed flintlock on a chestnut stock, gilt from the lock to the guard. One lead ball, pressed home by hand, and a crack that "
            + "carries across the bay.", false, new float[] {0.0F, -0.3F, -2.8F}, new float[] {0.0F, 2.2F, -15.1F}, null, null, null),
    LONGARM("longarm", "Marine Longarm",
        "The Marines' long rifle: a swept walnut stock, a satin silver barrel bound in six bands, a brass guard. Slow to load, and what it "
            + "fires goes through a wall.", true, new float[] {0.0F, -0.36F, -1.92F}, new float[] {0.0F, 1.38F, -30.72F},
        new float[] {0.0F, 0.3F, -13.5F}, new float[] {0.0F, -2.1F, 4.4F}, new float[] {-0.85F, 2.2F, -2.6F});

    /** The bullet's mesh: the owner's cast lead ball, every gun's. */
    public static final String BULLET = "lead_ball";
    /** Blocks per model px of a gun in the hand (the owner's flintlock, 16.7 px long, is about 0.7 of a block). */
    public static final float SCALE = 0.7F / 16.0F;
    /** Blocks per model px of a flying bullet (drawn well over its true size, or a ball the size of a pea is never seen). */
    public static final float BULLET_SCALE = 2.6F / 16.0F;

    private final String key;
    private final String title;
    private final String description;
    private final boolean twoHanded;
    private final float[] trigger;
    private final float[] muzzle;
    private final float[] fore;
    private final float[] butt;
    private final float[] hammer;

    Gun(String key, String title, String description, boolean twoHanded, float[] trigger, float[] muzzle, float[] fore, float[] butt,
        float[] hammer) {
        this.key = key;
        this.title = title;
        this.description = description;
        this.twoHanded = twoHanded;
        this.trigger = trigger;
        this.muzzle = muzzle;
        this.fore = fore;
        this.butt = butt;
        this.hammer = hammer;
    }

    /** Held in both hands (a long gun: the left on its fore-end). */
    public boolean twoHanded() {
        return this.twoHanded;
    }

    /** Model px: the trigger (where the right finger is: the grip's place in the fist). */
    public float[] trigger() {
        return this.trigger.clone();
    }

    /** Model px: the muzzle's centre. */
    public float[] muzzle() {
        return this.muzzle.clone();
    }

    /** Model px: the underside of a long gun's fore-end, where it rests on the left fist (null for a pistol). */
    public float[] fore() {
        return this.fore == null ? null : this.fore.clone();
    }

    /** Model px: the middle of a long gun's butt (null for a pistol). */
    public float[] butt() {
        return this.butt == null ? null : this.butt.clone();
    }

    /** Model px: its hammer (the flint), cocked by the left thumb in a long gun's reload (null: not cocked by hand). */
    public float[] hammer() {
        return this.hammer == null ? null : this.hammer.clone();
    }

    /**
     * Fist px: the right finger's place (the trigger's) on the fist with the gun's pivot at the fist's centre, the gun held in the
     * grip (its barrel along the fist, its top to the back of the hand: GunLayer, tools/gun_anims.py FINGER).
     */
    public float[] finger() {
        float k = SCALE * 16.0F;
        return new float[] {-this.trigger[0] * k, -this.trigger[2] * k, -this.trigger[1] * k};
    }

    public String key() {
        return this.key;
    }

    public String title() {
        return this.title;
    }

    public String description() {
        return this.description;
    }

    /** Its weapon category (sword/Katana.Category): every gun is a Gun. */
    public Katana.Category category() {
        return Katana.Category.GUN;
    }

    /** The tooltip's line under the name: the category first, as every weapon's. */
    public String kindLine() {
        return category().label + (this.twoHanded ? "  ·  one ball, a long reload  ·  both hands" : "  ·  one ball, then a reload  ·  right hand");
    }

    /** Its numbers (GunRules). */
    public GunRules.Spec spec() {
        return GunRules.of(this);
    }

    /** The gun of an ordinal ({@link #ordinal()}), or null. */
    public static Gun byOrdinal(int ordinal) {
        Gun[] all = values();
        return ordinal >= 0 && ordinal < all.length ? all[ordinal] : null;
    }
}
