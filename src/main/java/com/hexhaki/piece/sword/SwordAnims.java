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
package com.hexhaki.piece.sword;

/**
 * 2.1.4: what a player's sword is doing, as the server tells every client ({@code S2CSword}) (pure): sheathed (nothing playing), the
 * guard between cuts, the sheathing, the charge (from a drawn or a sheathed sword), the release, the quick draw (from the saya, or with
 * the blade already out), the recoil from a clash (2.3.6), or one of the {@link SwordMove}s ({@link #MOVES} + its ordinal). Each has its animation
 * ({@code assets/hexhaki/player_animation/<name>.json}) and, in {@link BladePaths}, the ticks the blade leaves and enters the saya.
 */
public final class SwordAnims {
    public static final int NONE = 0;
    public static final int GUARD = 1;
    public static final int SHEATHE = 2;
    public static final int CHARGE = 3;
    public static final int CHARGE_DRAW = 4;
    public static final int RELEASE = 5;
    public static final int QUICK_DRAW = 6;
    public static final int QUICK_CUT = 7;
    /** 2.2.1: the slow draw from the saya into the guard (nothing can be done with the blade until it is out). */
    public static final int DRAW = 8;
    /** 2.3.6: the blade knocked back in a clash, and the guard found again ({@code server/Clashes}). */
    public static final int CLASH = 9;
    /**
     * The iai held, from the saya (the hand on the hilt, the guard pushed out) or with the blade already out (coiled low); let go, the
     * quick draw's dash ({@link #QUICK_DRAW}, {@link #QUICK_CUT}), then the sheathing, whose click is the cut ({@code
     * server/SwordServer}). A katana's right click.
     */
    public static final int IAI = 10;
    public static final int IAI_DRAWN = 11;
    public static final int MOVES = 12;
    /**
     * 5.3.4: Napoleon's Conquest of the Sea (his right click let go with the Conqueror's Haki and Ryou on: server/ConquestServer): the
     * great planted swing that lets the tornado go ({@code sword_conquest}). Past every {@link SwordMove}'s number.
     */
    public static final int CONQUEST = 900;
    /** The saber's right click: the flurry while it is held (a loop of eight slashes), and its last wide cut. */
    public static final int FLURRY = 901;
    public static final int FLURRY_END = 902;
    /** 2.3.6: how long the clash's recoil lasts (ticks): the stagger. */
    public static final int CLASH_TICKS = 12;
    private static final String[] NAMES = {null, "sword_guard", "sword_sheathe", "sword_charge", "sword_charge_draw", "sword_release",
        "sword_quick_draw", "sword_quick_cut", "sword_draw", "sword_clash", "sword_iai", "sword_iai_drawn"};

    private SwordAnims() {
    }

    public static int of(SwordMove move) {
        return MOVES + move.ordinal();
    }

    /** The animation's name, or null (sheathed: nothing plays). */
    public static String name(int anim) {
        if (anim == CONQUEST) {
            return "sword_conquest";
        }
        if (anim == FLURRY || anim == FLURRY_END) {
            return anim == FLURRY ? "sword_flurry" : "sword_flurry_end";
        }
        if (anim >= MOVES) {
            SwordMove move = SwordMove.byOrdinal(anim - MOVES);
            return move == null ? null : move.animation();
        }
        return anim > 0 && anim < NAMES.length ? NAMES[anim] : null;
    }

    /** Crew weapons share the player's animation family. Preserve the existing clips for older NPCs. */
    public static String npcName(int anim, Katana katana) {
        return katana != null && katana.patrol() ? name(anim, katana) : name(anim);
    }

    /**
     * The animation a player with {@code katana} plays for {@code anim}: the katanas' one set, the sabers' own cuts, guard and flurry
     * where written ({@link #saber}), and Yoru's own moves that take it off its back or put it back ({@code <name>_yoru}: its draw, its
     * sheathing and its draw into the charge; a draw from the hip cannot take a sword off the back).
     * A blade that stays out ({@link Katana#stays}) is drawn the moment combat begins and never mid-fight: what would draw it from a saya
     * plays its drawn counterpart (a draw cut: its branch's first cut; the quick draw: the quick cut; the charge from the saya: the
     * charge).
     */
    public static String name(int anim, Katana katana) {
        if (katana != null && katana.category() == Katana.Category.SABER) {
            String base = name(anim);
            return base == null ? null : saber(base); // its own cuts and guard; the draw and the sheathing are the katanas'
        }
        if (katana == null || !katana.stays()) {
            return name(anim);
        }
        int own = anim;
        if (anim == QUICK_DRAW) {
            own = QUICK_CUT;
        } else if (anim == IAI) {
            own = IAI_DRAWN; // a blade that stays out has no saya to hold it in
        } else if (anim == CHARGE_DRAW && katana.carry() != Katana.Carry.BACK) {
            own = CHARGE;
        } else if (anim >= MOVES) {
            SwordMove move = SwordMove.byOrdinal(anim - MOVES);
            if (move != null && move.draw()) {
                own = of(SwordCombo.string(move.branch())[0]);
            }
        }
        String base = name(own);
        if (base == null) {
            return null;
        }
        String own2 = suffix(own, katana);
        if (own2.isEmpty() && katana.category() == Katana.Category.MACE) {
            return own(base, "_mace"); // 3.8.7: the Mace's heavy cuts, its guard on the shoulder
        }
        if (own2.isEmpty() && katana.category() == Katana.Category.NAGINATA) {
            return own(base, "_naginata"); // 6.8.5: the naginata's own cuts, guard and right click (tools/supreme_blades.py)
        }
        return base + own2;
    }

    /** 3.8.6: the Saber's cuts, by the katanas' name: its own "_saber" animation when it has one (sword_anims.py), else the katanas'. */
    private static final java.util.Map<String, String> SABER = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * The animation a weapon plays for the katanas' {@code base}: its own ({@code suffix}: a saber's cuts, guard and idle, the same
     * timing in a fencer's hand; a mace's, a naginata's) where one is written, the katanas' where none is (a saber's draw and sheathing).
     */
    public static String own(String base, String suffix) {
        return OWN.computeIfAbsent(base + suffix, n -> BladePaths.of(n) != null ? n : base);
    }

    private static final java.util.Map<String, String> OWN = new java.util.concurrent.ConcurrentHashMap<>();

    public static String saber(String base) {
        return SABER.computeIfAbsent(base, b -> BladePaths.of(b + "_saber") != null ? b + "_saber" : b);
    }

    /** 2.3.2: the suffix of {@code anim}'s animation with {@code katana}: "_yoru" for Yoru's moves on and off its back, else "". */
    public static String suffix(int anim, Katana katana) {
        // 3.8.7: every weapon worn on the back comes off it and goes back onto it as Yoru does (the mace: "rests on the back like Yoru,
        // the pull out is slow")
        return katana != null && katana.carry() == Katana.Carry.BACK && back(anim) ? "_yoru" : "";
    }

    /** 2.3.2: the moves Yoru does its own way (off its back, onto it): its draw, its sheathing, its draw into the charge. */
    public static boolean back(int anim) {
        return anim == DRAW || anim == SHEATHE || anim == CHARGE_DRAW;
    }

    /**
     * The guard between cuts is the right arm alone (the walk, the look and the free arm stay the game's); standing still, the client
     * plays this instead: the whole body breathing and shifting, the blade alive in the hand, the head still free. The sabers have a
     * fencer's, the mace and the naginata their own.
     */
    public static String idle(Katana katana) {
        if (katana != null && katana.category() == Katana.Category.MACE) {
            return own("sword_idle", "_mace"); // rested on the right shoulder
        }
        if (katana != null && katana.category() == Katana.Category.NAGINATA) {
            return own("sword_idle", "_naginata"); // 6.8.5: the naginata stood beside its wielder
        }
        if (katana != null && katana.category() == Katana.Category.SABER) {
            return saber("sword_idle"); // the fencer's: side on, the point up at the foe
        }
        return "sword_idle";
    }

    /** 2.2.7: {@link #drawn(int, float)} for the animation a player with {@code katana} plays. */
    public static boolean drawn(int anim, float ticks, Katana katana) {
        return drawnIn(name(anim, katana), ticks);
    }

    /**
     * 3.9.3: whether clip {@code name} is a mace's own cut, written {@link SwordRules#MACE_SLOW} times longer than the katanas' (its guard,
     * idle, charge, release, clash and quick cut keep the katanas' pace).
     */
    /**
     * Whether {@code katana}'s mace cuts go at a blade's pace with Armament Haki (the "_mace_haki" clips): the Kanabo's do, Napoleon's
     * stay slow, a great sword's.
     */
    public static boolean paced(Katana katana) {
        return katana != Katana.NAPOLEON;
    }

    /** 5.3.3: the name of Napoleon's own clip for a Kanabo's ("_mace" to "_napoleon": tools/napoleon_clips.py). */
    public static String napoleon(String mace) {
        return mace.replace("_mace", "_napoleon");
    }

    public static boolean slowed(String name) {
        return heavy(name) || name != null && name.endsWith("_mace") && !name.startsWith("sword_guard") && !name.startsWith("sword_idle")
            && !name.startsWith("sword_charge") && !name.startsWith("sword_release") && !name.startsWith("sword_clash")
            && !name.startsWith("sword_quick");
    }

    /**
     * How many of clip {@code name}'s ticks one of its move's is: a slowed cut's path ({@link BladePaths}, a point every half tick of the
     * move) is read at the clip's tick over this.
     */
    public static int pace(String name) {
        return heavy(name) ? SwordRules.NAGINATA_SLOW : slowed(name) ? SwordRules.MACE_SLOW : 1;
    }

    /** Whether clip {@code name} is one of the naginata's own cuts, written {@link SwordRules#NAGINATA_SLOW} times longer than the katanas'. */
    public static boolean heavy(String name) {
        return name != null && name.endsWith("_naginata") && !name.startsWith("sword_guard") && !name.startsWith("sword_idle")
            && !name.startsWith("sword_charge") && !name.startsWith("sword_release") && !name.startsWith("sword_draw")
            && !name.startsWith("sword_sheathe");
    }

    /** 2.3.2: how long {@code anim} lasts with {@code katana} (Yoru's draw and sheathing off its back are its own, slower). */
    public static int duration(int anim, Katana katana) {
        if (anim == DRAW) {
            return SwordRules.drawTicks(katana);
        }
        if (anim == SHEATHE) {
            return SwordRules.sheatheTicks(katana);
        }
        return duration(anim);
    }

    /** How long it lasts (ticks; a loop: its whole length, looping from {@link #loopFrom}). */
    public static int duration(int anim) {
        if (anim == CONQUEST) {
            return com.hexhaki.piece.soru.ConquestRules.SWING;
        }
        if (anim == FLURRY || anim == FLURRY_END) {
            return anim == FLURRY ? SwordRules.FLURRY_IN + SwordRules.FLURRY_LOOP : SwordRules.FLURRY_END;
        }
        if (anim >= MOVES) {
            SwordMove move = SwordMove.byOrdinal(anim - MOVES);
            return move == null ? 0 : move.duration();
        }
        return switch (anim) {
            case GUARD -> 40;
            case SHEATHE -> SwordRules.SHEATHE_TICKS;
            case DRAW -> SwordRules.DRAW_TICKS;
            case CHARGE, CHARGE_DRAW, IAI, IAI_DRAWN -> 26;
            case RELEASE -> 15;
            case QUICK_DRAW, QUICK_CUT -> 16;
            case CLASH -> CLASH_TICKS;
            default -> 0;
        };
    }

    /** Where a loop starts again (the guard from its start, the charges from their held pose). */
    public static int loopFrom(int anim) {
        if (anim == FLURRY) {
            return SwordRules.FLURRY_IN;
        }
        return anim == CHARGE || anim == CHARGE_DRAW || anim == IAI || anim == IAI_DRAWN ? 6 : 0;
    }

    /** The animation's own tick for a moment {@code ticks} after it began (loops wrapped). */
    public static float frame(int anim, float ticks) {
        if (!loops(anim)) {
            return ticks;
        }
        int end = duration(anim);
        int from = loopFrom(anim);
        if (ticks <= end || end <= from) {
            return ticks;
        }
        return from + (ticks - from) % (end - from);
    }

    /**
     * Whether {@code anim} is a right click or a quick draw held or under way, aimed along the look (the iai's stance, the flurry, a
     * charge, the release, the quick draw's dash): the player's own camera goes behind and over the head for it
     * (client/sword/SwordCamera), the move's line straight up the middle to the crosshair.
     */
    public static boolean aims(int anim) {
        return anim == IAI || anim == IAI_DRAWN || anim == CHARGE || anim == CHARGE_DRAW || anim == RELEASE || anim == QUICK_DRAW
            || anim == QUICK_CUT || anim == FLURRY || anim == FLURRY_END;
    }

    /** Loops (held until the server says otherwise): the guard, the charges and the iai (4.8.8). */
    public static boolean loops(int anim) {
        return anim == GUARD || anim == CHARGE || anim == CHARGE_DRAW || anim == IAI || anim == IAI_DRAWN || anim == FLURRY;
    }

    /** Is the blade in the hand {@code ticks} into {@code anim} (else in its saya)? */
    public static boolean drawn(int anim, float ticks) {
        return drawnIn(name(anim), ticks);
    }

    static boolean drawnIn(String name, float ticks) {
        if (name == null) {
            return false;
        }
        int draw = BladePaths.drawTick(name);
        int sheath = BladePaths.sheathTick(name);
        if (draw >= 0 && ticks < draw) {
            return false;
        }
        return sheath < 0 || ticks < sheath;
    }
}
