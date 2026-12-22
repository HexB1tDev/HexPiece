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
package com.hexhaki.piece.island;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Whose the islands are (pure). */
public final class Deeds {
    /**
     * One island's: its owner and their name, the day it was bought and for how much, the last day it paid its tax and all it has paid, and
     * the last day its people brought their owner a gift.
     */
    public record Deed(UUID owner, String name, int bought, long price, int paid, long earned, int gift) {
        public Deed called(String now) {
            return new Deed(this.owner, now, this.bought, this.price, this.paid, this.earned, this.gift);
        }

        public Deed taxed(int today, long amount) {
            return new Deed(this.owner, this.name, this.bought, this.price, today, this.earned + amount, this.gift);
        }

        public Deed gifted(int today) {
            return new Deed(this.owner, this.name, this.bought, this.price, this.paid, this.earned, today);
        }
    }

    private final Map<Long, Deed> deeds = new LinkedHashMap<>();

    public Deed of(long island) {
        return this.deeds.get(island);
    }

    public void put(long island, Deed deed) {
        this.deeds.put(island, deed);
    }

    public boolean free(long island) {
        return this.deeds.remove(island) != null;
    }

    /** The islands of {@code owner}, in the order they were bought. */
    public List<Long> of(UUID owner) {
        List<Long> out = new ArrayList<>();
        for (Map.Entry<Long, Deed> one : this.deeds.entrySet()) {
            if (one.getValue().owner.equals(owner)) {
                out.add(one.getKey());
            }
        }
        return out;
    }

    /** As it is saved. */
    public String text() {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<Long, Deed> one : this.deeds.entrySet()) {
            Deed d = one.getValue();
            out.append(out.length() > 0 ? ";" : "").append(one.getKey()).append(',').append(d.owner).append(',').append(d.name.replaceAll("[,;]", ""))
                .append(',').append(d.bought).append(',').append(d.price).append(',').append(d.paid).append(',').append(d.earned).append(',').append(d.gift);
        }
        return out.toString();
    }

    /** Read back; what cannot be read is left out. */
    public static Deeds read(String text) {
        Deeds all = new Deeds();
        for (String part : text.split(";")) {
            String[] p = part.split(",");
            try {
                all.deeds.put(Long.parseLong(p[0]), new Deed(UUID.fromString(p[1]), p[2], Integer.parseInt(p[3]), Long.parseLong(p[4]),
                    Integer.parseInt(p[5]), Long.parseLong(p[6]), Integer.parseInt(p[7])));
            } catch (RuntimeException unreadable) {
                // the other islands keep their owners
            }
        }
        return all;
    }
}
