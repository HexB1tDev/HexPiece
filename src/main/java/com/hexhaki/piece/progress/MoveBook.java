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
package com.hexhaki.piece.progress;

import com.hexhaki.fruit.FruitMove;
import java.util.HashMap;
import java.util.Map;

/**
 * The book of every Devil Fruit move: how heavy it is ({@link Weight}: what it costs to unlock in the Fruit tab, and how much whoever
 * sees it is impressed) and how long it rests at full strength. A fruit has no energy: its moves are held back by their rests alone, the
 * stronger the move the longer the rest, and a move thrown at less than its full charge rests for its share of it.
 *
 * <p>A move is found by its cooldown key, or by its name when it has none (a transformation). The moves of a fruit that open with the
 * first bite, and the first one of each of its forms, are its gifts: they cost nothing.</p>
 */
public final class MoveBook {
    /** How heavy a move is: what it costs to unlock (points, ProgressConfig may change them) and how loud it is (server/PowerTalk). */
    public enum Weight {
        /** An attack button's own blow, a passive: always open. */
        BASIC(0, 10, "Basic"),
        QUICK(2, 15, "Quick"),
        UTILITY(3, 22, "Utility"),
        SIGNATURE(5, 30, "Signature"),
        HEAVY(8, 40, "Heavy"),
        ULTIMATE(15, 70, "Ultimate"),
        /** A transformation: dearer than any attack. */
        FORM(20, 50, "Transformation"),
        /** A fruit's last form, the dearest of all. */
        AWAKENING(35, 90, "Awakening");

        public final int price;
        public final int might;
        public final String display;

        Weight(int price, int might, String display) {
            this.price = price;
            this.might = might;
            this.display = display;
        }
    }

    /**
     * One move's line: its weight, its rest at full strength in seconds (0: as the move itself asks), the longest rest it asks for in
     * ticks when what it asks grows with its charge (0: it always asks for the same), and whether it comes with the fruit or its form.
     */
    public record Line(Weight weight, double seconds, int most, boolean gift) {
    }

    private static final Map<String, Line> LINES = new HashMap<>();
    /** A line for a move the book does not know (another add-on's): a signature's price, the rest it asks for. */
    private static final Line UNKNOWN = new Line(Weight.SIGNATURE, 0.0, 0, false);
    private static final Line FREE = new Line(Weight.BASIC, 0.0, 0, true);

    private static void put(String key, Weight weight, double seconds, int most, boolean gift) {
        if (LINES.put(key, new Line(weight, seconds, most, gift)) != null) {
            throw new IllegalStateException("two lines for " + key);
        }
    }

    private static void move(String key, Weight weight, double seconds) {
        put(key, weight, seconds, 0, false);
    }

    private static void gift(String key, Weight weight, double seconds) {
        put(key, weight, seconds, 0, true);
    }

    /** A move whose rest grows with its charge: {@code most} ticks is what it asks for at full. */
    private static void charged(String key, Weight weight, double seconds, int most, boolean gift) {
        put(key, weight, seconds, most, gift);
    }

    static {
        // Gura
        charged("gura_kaishin", Weight.QUICK, 6, 100, true);
        charged("gura_shima", Weight.HEAVY, 20, 240, false);
        move("gura_kabutowari", Weight.SIGNATURE, 10);
        move("gura_tsunami", Weight.HEAVY, 22);
        charged("gura_gekishin", Weight.HEAVY, 18, 180, false);
        move("gura_split", Weight.SIGNATURE, 12);
        move("gura_ultimate", Weight.ULTIMATE, 180);
        // Hie
        charged("hie_partisan", Weight.QUICK, 6, 104, true);
        move("hie_ice_time", Weight.SIGNATURE, 10);
        move("hie_ice_ball", Weight.SIGNATURE, 11);
        move("hie_pheasant", Weight.SIGNATURE, 12);
        move("hie_ice_age", Weight.HEAVY, 22);
        move("hie_ice_road", Weight.UTILITY, 10);
        move("hie_glove", Weight.SIGNATURE, 13);
        // Magu
        charged("magu_dai_funka", Weight.QUICK, 8, 140, true);
        move("magu_meigo", Weight.SIGNATURE, 10);
        charged("magu_ryusei", Weight.HEAVY, 20, 290, false);
        move("magu_inugami", Weight.SIGNATURE, 13);
        move("magu_bakuretsu", Weight.HEAVY, 22);
        move("magu_flow", Weight.SIGNATURE, 10);
        // Pika
        charged("pika_laser", Weight.QUICK, 5, 80, true);
        move("pika_yata", Weight.SIGNATURE, 8);
        charged("pika_yasakani", Weight.HEAVY, 16, 192, false);
        move("pika_lunge", Weight.SIGNATURE, 8);
        charged("pika_light_kick", Weight.HEAVY, 15, 160, false);
        move("pika_clones", Weight.HEAVY, 22);
        // Noro
        charged("noro_photon", Weight.QUICK, 6, 120, true);
        charged("noro_spread", Weight.SIGNATURE, 9, 160, false);
        move("noro_mirror", Weight.UTILITY, 14);
        move("noro_timesup", Weight.SIGNATURE, 9);
        move("noro_field", Weight.HEAVY, 28);
        // Supa
        charged("supa_slash", Weight.QUICK, 5, 64, true);
        move("supa_atomic", Weight.SIGNATURE, 9);
        move("supa_spiral", Weight.SIGNATURE, 11);
        move("supa_spurt", Weight.SIGNATURE, 13);
        move("supa_spider", Weight.UTILITY, 20);
        move("supa_daisy", Weight.SIGNATURE, 12);
        move("supa_break", Weight.HEAVY, 18);
        // Horo
        charged("horo_negative", Weight.QUICK, 8, 90, true);
        move("horo_mini", Weight.SIGNATURE, 12);
        move("horo_toku", Weight.HEAVY, 18);
        move("horo_astral", Weight.UTILITY, 30);
        move("horo_network", Weight.UTILITY, 45);
        // Ito
        charged("ito_bullet", Weight.QUICK, 5, 60, true);
        move("ito_goshiki", Weight.SIGNATURE, 11);
        charged("ito_overheat", Weight.SIGNATURE, 13, 140, false);
        move("ito_parasite", Weight.HEAVY, 22);
        move("ito_web", Weight.UTILITY, 15);
        move("ito_knight", Weight.HEAVY, 45);
        move("ito_cage", Weight.ULTIMATE, 120);
        charged("ito_awaken", Weight.AWAKENING, 45, 900, false);
        // Mochi
        charged("mochi_yaki", Weight.SIGNATURE, 10, 160, true);
        move("mochi_muddle", Weight.SIGNATURE, 13);
        move("mochi_lotus", Weight.HEAVY, 18);
        move("mochi_chestnut", Weight.SIGNATURE, 15);
        charged("mochi_anemone", Weight.SIGNATURE, 14, 260, false);
        move("mochi_buzzcut", Weight.ULTIMATE, 150);
        move("mochi_awaken", Weight.AWAKENING, 10);
        gift("mochi_lance", Weight.HEAVY, 15);
        move("mochi_lasso", Weight.SIGNATURE, 11);
        move("mochi_oblivion", Weight.HEAVY, 18);
        move("mochi_power", Weight.UTILITY, 35);
        move("mochi_storm", Weight.HEAVY, 25);
        move("mochi_scorch", Weight.ULTIMATE, 180);
        // Soru
        charged("soru_beam", Weight.SIGNATURE, 9, 120, false);
        gift("soru_barrage", Weight.SIGNATURE, 8);
        charged("soru_pocus", Weight.HEAVY, 25, 500, false);
        move("soru_heavenly", Weight.HEAVY, 24);
        move("soru_blitz", Weight.HEAVY, 22);
        move("soru_ride", Weight.UTILITY, 25);
        move("soru_ride_storm", Weight.HEAVY, 22);
        move("soru_napoleon", Weight.UTILITY, 0);
        move("soru_ikoku", Weight.SIGNATURE, 12);
        move("soru_maser", Weight.ULTIMATE, 75);
        // Uo
        move("dragon form", Weight.AWAKENING, 0);
        gift("uo_air", Weight.QUICK, 5);
        move("uo_breath", Weight.SIGNATURE, 10);
        move("uo_wind", Weight.UTILITY, 12);
        move("uo_embers", Weight.HEAVY, 18);
        gift("uo_flame", Weight.SIGNATURE, 9);
        move("uo_blast", Weight.ULTIMATE, 45);
        move("uo_bite", Weight.HEAVY, 11);
        // Mera
        gift("mera_fist", Weight.SIGNATURE, 9);
        move("mera_fireflies", Weight.SIGNATURE, 13);
        move("mera_ace", Weight.UTILITY, 7);
        move("mera_lances", Weight.SIGNATURE, 14);
        charged("mera_sun", Weight.ULTIMATE, 75, 1200, false);
        // Tori, Phoenix
        move("phoenix half form", Weight.FORM, 0);
        move("awakening: full phoenix", Weight.AWAKENING, 0);
        gift("phoenix_bullets", Weight.SIGNATURE, 8);
        move("phoenix_flames", Weight.SIGNATURE, 13);
        gift("phoenix_kick", Weight.HEAVY, 16);
        gift("phoenix_rush", Weight.BASIC, 0);
        gift("phoenix_twister", Weight.HEAVY, 20);
        move("phoenix_sun", Weight.ULTIMATE, 35);
        move("phoenix_kick_full", Weight.HEAVY, 18);
        // Neko, Leopard
        move("leopard hybrid", Weight.FORM, 0);
        move("awakening", Weight.AWAKENING, 0);
        gift("lucci_shigan", Weight.QUICK, 4);
        move("lucci_rankyaku", Weight.SIGNATURE, 8);
        move("lucci_soru", Weight.UTILITY, 8);
        move("lucci_tekkai", Weight.SIGNATURE, 12);
        move("lucci_kamie", Weight.SIGNATURE, 14);
        move("lucci_cross", Weight.HEAVY, 42);
        gift("lucci_barrage", Weight.SIGNATURE, 9);
        move("lucci_rake", Weight.SIGNATURE, 10);
        move("lucci_pounce", Weight.HEAVY, 15);
        move("lucci_wheel", Weight.SIGNATURE, 12);
        move("lucci_guard", Weight.UTILITY, 15);
        move("lucci_rokuogan", Weight.ULTIMATE, 48);
        gift("lucci_pistol", Weight.HEAVY, 15);
        move("lucci_sonic", Weight.SIGNATURE, 11);
        move("lucci_drive", Weight.HEAVY, 32);
        move("lucci_demise", Weight.ULTIMATE, 120);
        // Ushi, Giraffe
        move("giraffe hybrid", Weight.FORM, 0);
        gift("ushi_shigan", Weight.QUICK, 4);
        move("ushi_rankyaku", Weight.SIGNATURE, 8);
        move("ushi_soru", Weight.UTILITY, 7);
        move("ushi_one_two", Weight.SIGNATURE, 9);
        gift("ushi_bigan", Weight.SIGNATURE, 8);
        move("ushi_sweep", Weight.SIGNATURE, 11);
        move("ushi_sky", Weight.HEAVY, 14);
        move("ushi_axe", Weight.HEAVY, 17);
        // Ryu, Allosaurus: every move needs a form, so the hybrid is what the bite gives
        gift("ancient transformation", Weight.FORM, 0);
        move("awakening: ancient beast", Weight.AWAKENING, 0);
        move("allo_grasp", Weight.SIGNATURE, 10);
        move("allo_whip", Weight.SIGNATURE, 9);
        move("allo_roar", Weight.HEAVY, 16);
        move("allo_rush", Weight.HEAVY, 20);
        charged("allo_extinction", Weight.ULTIMATE, 90, 1800, false);
        // Suna
        gift("suna_spada", Weight.SIGNATURE, 6);
        move("suna_barjan", Weight.SIGNATURE, 9);
        move("suna_sables", Weight.HEAVY, 15);
        move("suna_girasole", Weight.HEAVY, 22);
        move("suna_death", Weight.ULTIMATE, 90);
        // Jiki
        gift("jiki_saw", Weight.SIGNATURE, 6);
        move("jiki_field", Weight.HEAVY, 12);
        move("jiki_fist", Weight.SIGNATURE, 10);
        move("jiki_boots", Weight.UTILITY, 25);
        move("jiki_beam", Weight.ULTIMATE, 120);
        // Yami
        gift("yami_vortex", Weight.SIGNATURE, 8);
        move("yami_hole", Weight.HEAVY, 18);
        move("yami_liberation", Weight.HEAVY, 10);
        move("yami_sink", Weight.UTILITY, 8);
        move("yami_singularity", Weight.ULTIMATE, 50);
        move("yami_awaken", Weight.AWAKENING, 60);
        charged("yami_quake", Weight.HEAVY, 22, 200, true);
        gift("yami_breaker", Weight.HEAVY, 14);
        gift("yami_rend", Weight.ULTIMATE, 45);
        gift("yami_horizon", Weight.HEAVY, 24);
        gift("yami_end", Weight.ULTIMATE, 110);
        // the lesser fruits
        gift("bane_punch", Weight.SIGNATURE, 7);
        move("bane_jump", Weight.UTILITY, 7);
        move("bane_hopper", Weight.SIGNATURE, 13);
        move("bane_cannon", Weight.HEAVY, 16);
        gift("beri_split", Weight.UTILITY, 20);
        move("beri_scatter", Weight.UTILITY, 7);
        move("beri_strike", Weight.SIGNATURE, 9);
        gift("bomu_punch", Weight.SIGNATURE, 7);
        move("bomu_shot", Weight.SIGNATURE, 8);
        move("bomu_propel", Weight.UTILITY, 9);
        move("bomu_detonate", Weight.HEAVY, 22);
        gift("fuku_protect", Weight.UTILITY, 30);
        move("fuku_disguise", Weight.UTILITY, 45);
        move("fuku_change", Weight.UTILITY, 5);
        gift("kiro_light", Weight.UTILITY, 20);
        move("kiro_heavy", Weight.UTILITY, 25);
        move("kiro_press", Weight.SIGNATURE, 13);
        gift("kuku_convert", Weight.UTILITY, 4);
        move("kuku_meal", Weight.UTILITY, 30);
        move("kuku_feast", Weight.SIGNATURE, 45);
        gift("shari_drive", Weight.UTILITY, 18);
        move("shari_strike", Weight.SIGNATURE, 7);
        move("shari_charge", Weight.SIGNATURE, 11);
        gift("sube_slip", Weight.UTILITY, 7);
        move("sube_defense", Weight.UTILITY, 20);
        move("sube_kick", Weight.SIGNATURE, 9);
        // Nika: Gear 5 itself comes by death alone, its first move with it
        gift("nika_pistol", Weight.QUICK, 3);
        move("nika_rocket", Weight.SIGNATURE, 9);
        move("nika_gatling", Weight.SIGNATURE, 10);
        move("nika_swing", Weight.UTILITY, 0);
        gift("nika_ball", Weight.UTILITY, 5);
        move("nika_dawn", Weight.HEAVY, 11);
        move("nika_giant", Weight.HEAVY, 30);
        charged("nika_world", Weight.HEAVY, 30, 600, false);
        move("nika_bolt", Weight.HEAVY, 60);
        move("nika_star", Weight.ULTIMATE, 360);
        move("nika_bajrang", Weight.ULTIMATE, 600);
    }

    /** The least share of its rest a move thrown at a tap takes. */
    static final double LEAST_SHARE = 0.25;

    private MoveBook() {
    }

    /** {@code move}'s line. */
    public static Line line(FruitMove move) {
        if (move == null) {
            return FREE;
        }
        Line l = move.cooldown() == null ? null : LINES.get(move.cooldown());
        if (l == null) {
            l = LINES.get(move.name().toLowerCase(java.util.Locale.ROOT));
        }
        if (l != null) {
            return beastGift(move) ? new Line(l.weight(), l.seconds(), l.most(), true) : l;
        }
        return move.cooldown() == null ? FREE : UNKNOWN; // no rest and no line: an attack button's blow or a passive
    }

    /** The Ancient Beast's first move comes with the beast (it shares its rest with the hybrid's, which is bought). */
    private static boolean beastGift(FruitMove move) {
        return move.name().endsWith("Crushing Jaws");
    }

    /** Whether the book has a line for {@code key} (a cooldown key, or a transformation's name in lower case). */
    public static boolean knows(String key) {
        return key != null && LINES.containsKey(key);
    }

    /** A line by its key (the Nika fruit's moves have no FruitMove of the original's), or null. */
    public static Line line(String key) {
        return LINES.get(key);
    }

    public static Weight weight(FruitMove move) {
        return line(move).weight();
    }

    /**
     * How long {@code move} rests (ticks) when it asks for {@code asked}: its full rest, or, for one whose rest grows with its charge,
     * the share of it {@code asked} is of the most it asks for (a quarter at least).
     */
    public static int rest(FruitMove move, int asked) {
        return rest(line(move), asked);
    }

    public static int rest(Line line, int asked) {
        if (asked <= 0) {
            return asked;
        }
        double full = line.seconds() > 0.0 ? line.seconds() * 20.0 : asked;
        double share = line.seconds() > 0.0 && line.most() > 0 ? Math.max(LEAST_SHARE, Math.min(1.0, asked / (double) line.most())) : 1.0;
        return Math.max(1, (int) Math.round(full * share * ProgressConfig.get().cooldowns));
    }

    /** What a transformation let go rests under, and a fruit's awakening (server/MoveRests; FruitData's cooldowns). */
    public static final String FORM_REST = "rest_form";
    public static final String AWAKENING_REST = "rest_awakening";

    /** What {@code move}'s rest is kept under: its own cooldown's name, a transformation's for one without ("" for a move that never rests). */
    public static String restKey(FruitMove move) {
        if (move.cooldown() != null && !move.cooldown().isEmpty()) {
            return move.cooldown();
        }
        return switch (weight(move)) {
            case FORM -> FORM_REST;
            case AWAKENING -> AWAKENING_REST;
            default -> "";
        };
    }

    /** {@code move}'s full rest in seconds (0: none, or the book leaves it to the move). */
    public static double seconds(FruitMove move) {
        return line(move).seconds() * ProgressConfig.get().cooldowns;
    }
}
