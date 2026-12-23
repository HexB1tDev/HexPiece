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
package com.hexhaki.piece.crew;

import com.hexhaki.piece.Faction;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 5.5.5: the rules of a crew, pure. A crew is run from the Crew page of the log (P), never by a command. A crew has one captain, officers and deckhands, at
 * most {@link #MEMBERS_MAX}; its name is {@link #NAME_MIN} to {@link #NAME_MAX} letters, no two alike; it sails for one side (its
 * founder's: a pirate crew, a Marine crew), and only players of that side join it. Who may do what: {@link #may}.
 */
public final class CrewRules {
    public static final int NAME_MIN = 3;
    public static final int NAME_MAX = 24;
    public static final int MEMBERS_MAX = 24;
    /** How long an invitation stands (ticks: two minutes). */
    public static final long INVITE_TICKS = 2400L;
    /** The most invitations a player holds at once (the oldest goes). */
    public static final int INVITES_MAX = 6;
    /** The most players offered on the Crew page to invite (the nearest first). */
    public static final int CANDIDATES_MAX = 16;

    /** A place in a crew, highest first. */
    public enum Role {
        CAPTAIN("Captain"), OFFICER("Officer"), HAND("Deckhand");

        public final String title;

        Role(String title) {
            this.title = title;
        }

        public static Role byName(String name) {
            for (Role r : values()) {
                if (r.name().equals(name)) {
                    return r;
                }
            }
            return HAND;
        }

        public static Role byOrdinal(int i) {
            return i >= 0 && i < values().length ? values()[i] : HAND;
        }
    }

    /** What a member may do to the crew or to another member. */
    public enum Act {
        /** Rename the crew; promote or demote a member; hand over the captaincy; disband. */
        RENAME, PROMOTE, DEMOTE, CAPTAINCY, DISBAND,
        /** Invite a player; build on a crewmate's own ship (not the captain's: every member builds on hers). */
        INVITE, REFIT,
        /** Choose the banner every ship of the crew flies ({@link #bannerRefused}). */
        BANNER,
        /** Put a member out of the crew. */
        KICK
    }

    /** What a press on the Crew page asks of the server (network/C2SCrew, server/CrewServer.act). */
    public static final class Op {
        public static final int REFRESH = 0;
        public static final int FOUND = 1;
        public static final int RENAME = 2;
        public static final int INVITE = 3;
        public static final int ACCEPT = 4;
        public static final int DECLINE = 5;
        public static final int LEAVE = 6;
        public static final int KICK = 7;
        public static final int PROMOTE = 8;
        public static final int DEMOTE = 9;
        public static final int CAPTAINCY = 10;
        public static final int DISBAND = 11;
        public static final int COUNT = 12;

        private Op() {
        }
    }

    private CrewRules() {
    }

    /**
     * Whether one in {@code role} may do {@code act} (to a member in {@code target}, for PROMOTE, DEMOTE, CAPTAINCY and KICK; null for
     * the rest). The captain does everything; an officer invites, works on crewmates' ships and puts out deckhands; a
     * deckhand only sails with them. One never acts on oneself here (leaving is its own thing), nor on the captain.
     */
    public static boolean may(Role role, Act act, Role target) {
        if (role == null) {
            return false;
        }
        return switch (act) {
            case RENAME, DISBAND, BANNER -> role == Role.CAPTAIN;
            case PROMOTE -> role == Role.CAPTAIN && target == Role.HAND;
            case DEMOTE -> role == Role.CAPTAIN && target == Role.OFFICER;
            case CAPTAINCY -> role == Role.CAPTAIN && target != null && target != Role.CAPTAIN;
            case INVITE, REFIT -> role == Role.CAPTAIN || role == Role.OFFICER;
            case KICK -> target != null && target != Role.CAPTAIN && (role == Role.CAPTAIN || role == Role.OFFICER && target == Role.HAND);
        };
    }

    /**
     * 7.1.8: why one may not choose the flag of a ship (null: one may). A ship whose owner sails with a crew flies that crew's banner, her
     * captain's to choose and nobody else's, on every ship of the crew alike; one with no crew flies her owner's own. {@code mine}: one's
     * place in her owner's crew (null: not in it); {@code crew}: that crew's name ("": her owner is in none).
     */
    public static String bannerRefused(String crew, Role mine) {
        return crew == null || crew.isEmpty() || may(mine, Act.BANNER, null) ? null : "Only the captain chooses the banner";
    }

    /** What one may do aboard a player's ship ({@link #aboard}). */
    public enum Right {
        /** Build on her: her furniture placed, turned or taken up, her parts, figurehead, hull and look at the shipwright's. */
        BUILD,
        /** Take her helm: sail and steer her, let go or weigh her anchor. */
        HELM,
        /** Man her guns. */
        GUNS,
        /** Sleep in her beds. */
        SLEEP
    }

    /**
     * 6.0.9: what one may do aboard a player's ship. {@code own}: she is theirs. {@code mine}: their place in her owner's crew (null: they
     * are not in it). {@code owners}: her owner's place in that crew.
     *
     * <p>Her owner does everything. A crew captain's ship is the crew's official ship: every member of the crew, whatever their place,
     * builds on her, takes her helm, mans her guns and sleeps aboard, as her owner does. A member's own ship stays theirs to build on
     * (with the captain and the officers, {@link Act#REFIT}); the rest of the crew may sail her, man her guns and sleep aboard. Anyone
     * outside the crew may do none of it. Fighting her is the other way round: no member of her owner's crew harms her (their blows
     * and balls pass through her, as her owner's own do), while anyone outside it may.
     */
    public static boolean aboard(boolean own, Role mine, Role owners, Right right) {
        if (own) {
            return true;
        }
        if (mine == null || owners == null) {
            return false;
        }
        if (owners == Role.CAPTAIN) {
            return true;
        }
        return right != Right.BUILD || may(mine, Act.REFIT, null);
    }

    /** 6.0.9: whether a ship whose owner holds {@code owners} in their crew is the crew's official ship (the captain's). */
    public static boolean official(Role owners) {
        return owners == Role.CAPTAIN;
    }

    /** 6.0.9: why one may not do {@code right} aboard a player's ship ({@code crewmate}: one of her owner's crew, not its captain). */
    public static String refusal(Right right, boolean crewmate) {
        if (crewmate) {
            return "She is her owner's own ship: only they, the captain and the officers build on her";
        }
        return switch (right) {
            case BUILD -> "She is not your crew's ship to build on";
            case HELM -> "Her helm is her own crew's";
            case GUNS -> "Her guns are her own crew's";
            case SLEEP -> "Her beds are her own crew's";
        };
    }

    /** A typed name made safe: no formatting codes or control characters, single spaces, trimmed, at most {@link #NAME_MAX} long. */
    public static String cleanName(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        boolean space = false;
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (ch == '§') {
                i++; // a formatting code, and its letter
                continue;
            }
            if (Character.isISOControl(ch) || Character.getType(ch) == Character.FORMAT || Character.isSurrogate(ch)) {
                continue;
            }
            if (Character.isWhitespace(ch)) {
                space = out.length() > 0;
                continue;
            }
            if (space) {
                out.append(' ');
                space = false;
            }
            out.append(ch);
        }
        String s = out.toString();
        return s.length() > NAME_MAX ? s.substring(0, NAME_MAX).stripTrailing() : s;
    }

    /** Whether {@code ch} may be typed into a crew's name. */
    public static boolean typable(char ch) {
        return ch != '§' && !Character.isISOControl(ch) && Character.getType(ch) != Character.FORMAT && !Character.isSurrogate(ch);
    }

    /** What is wrong with a cleaned name ({@code taken}: the other crews' names), or null. */
    public static String nameProblem(String cleaned, Collection<String> taken) {
        if (cleaned.length() < NAME_MIN) {
            return "A crew's name needs at least " + NAME_MIN + " letters";
        }
        boolean letter = false;
        for (int i = 0; i < cleaned.length() && !letter; i++) {
            letter = Character.isLetterOrDigit(cleaned.charAt(i));
        }
        if (!letter) {
            return "A crew's name needs letters";
        }
        String key = cleaned.toLowerCase(Locale.ROOT);
        for (String other : taken) {
            if (other.toLowerCase(Locale.ROOT).equals(key)) {
                return "There is already a crew called " + other;
            }
        }
        return null;
    }

    /** Why a player of {@code side} may not found a crew, or null. */
    public static String sideProblem(Faction side) {
        return side == null || !side.choice() ? "Choose your side first: a crew sails for the pirates or the Marines" : null;
    }

    /** Why a player of {@code side} may not join a crew of {@code crewSide}, or null. */
    public static String joinProblem(Faction crewSide, Faction side) {
        if (side == null || !side.choice()) {
            return "Choose your side first";
        }
        if (side != crewSide) {
            return crewSide == Faction.MARINE ? "A Marine crew takes Marines only" : "A pirate crew takes pirates only";
        }
        return null;
    }

    /** What a crew of {@code side} is called on the page ("pirate crew", "Marine crew"). */
    public static String kind(Faction side) {
        return side == Faction.MARINE ? "Marine crew" : "pirate crew";
    }

    /** Who takes over a crew whose captain is gone: its first officer, else its first deckhand (null: no one left). */
    public static UUID successor(LinkedHashMap<UUID, Role> members) {
        UUID hand = null;
        for (Map.Entry<UUID, Role> e : members.entrySet()) {
            if (e.getValue() == Role.OFFICER) {
                return e.getKey();
            }
            if (e.getValue() == Role.HAND && hand == null) {
                hand = e.getKey();
            }
        }
        return hand;
    }
}
