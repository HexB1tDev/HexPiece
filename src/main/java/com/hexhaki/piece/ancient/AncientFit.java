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
package com.hexhaki.piece.ancient;

import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/**
 * An ancient cannon set into one of a ship's guns (pure): which it is and when its trigger was last pulled (the world's ticks). Everything
 * else, what it is doing now and how much of its strength is back, follows from the two, the same on the server and on every client.
 */
public final class AncientFit {
    public final AncientGun gun;
    /** When its trigger was last pulled; one newly set is as spent as after a shot. */
    public long pulled;
    /** Who pulled it (the server; null on a client and once the world is loaded again). */
    public UUID by;

    public AncientFit(AncientGun gun, long pulled) {
        this.gun = gun;
        this.pulled = pulled;
    }

    /** One set into a gun at {@code now}: it has its strength to draw first, so taking it off and on again gains nothing. */
    public static AncientFit set(AncientGun gun, long now) {
        return new AncientFit(gun, now - gun.gather - gun.lasts);
    }

    /** Ticks since its trigger was pulled, or -1 once its strength is back (or the world's clock was set back). */
    public long into(long now) {
        long t = now - this.pulled;
        return t < 0L || t >= this.gun.cycle() ? -1L : t;
    }

    /** Ticks until it may fire again. */
    public int left(long now) {
        long t = this.into(now);
        return t < 0L ? 0 : (int) (this.gun.cycle() - t);
    }

    /** Whether it gathers itself or fires now. */
    public boolean working(long now) {
        long t = this.into(now);
        return t >= 0L && t < this.gun.gather + this.gun.lasts;
    }

    /** How much of its strength is back (0 to 1): all of it while it gathers, none once it has let go. */
    public double full(double into) {
        return into < 0.0 || into < this.gun.gather || into >= this.gun.cycle() ? 1.0 : Math.max(0.0, (into - this.gun.gather - this.gun.lasts) / this.gun.recharge);
    }

    /** {@code fits} (by their guns' keys) as one line, for a ship's save and her clients. */
    public static String pack(Map<String, AncientFit> fits) {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, AncientFit> e : fits.entrySet()) {
            out.append(out.length() == 0 ? "" : ";").append(e.getKey()).append('=').append(e.getValue().gun.name()).append('@').append(e.getValue().pulled);
        }
        return out.toString();
    }

    /** {@link #pack}'s line read back; what is not well formed is left out. */
    public static Map<String, AncientFit> unpack(String line) {
        Map<String, AncientFit> out = new TreeMap<>();
        for (String one : (line == null ? "" : line).split(";")) {
            int eq = one.lastIndexOf('=');
            int at = one.lastIndexOf('@');
            AncientGun gun = eq > 0 && at > eq ? AncientGun.of(one.substring(eq + 1, at)) : null;
            if (gun == null) {
                continue;
            }
            try {
                out.put(one.substring(0, eq), new AncientFit(gun, Long.parseLong(one.substring(at + 1))));
            } catch (NumberFormatException broken) {
                // not a time: it is not set
            }
        }
        return out;
    }

    /** Whether one of {@code gun} is among {@code fits}: a ship carries one of each. */
    public static boolean carries(Map<String, AncientFit> fits, AncientGun gun) {
        for (AncientFit f : fits.values()) {
            if (f.gun == gun) {
                return true;
            }
        }
        return false;
    }
}
