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

import com.hexhaki.piece.bajrang.BajrangArt;
import com.hexhaki.piece.gear.StarClock;
import com.hexhaki.piece.phoenix.PhoenixRig;
import com.hexhaki.piece.ushi.KakuRig;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.IntFunction;

/**
 * In a singleplayer world the server's thread and the one that draws run side by side in one game: what both of them work out with
 * gives each its own answer, whatever the other is in the middle of.
 */
public final class ThreadTests {
    /** How many different questions each thread asks, and for how long (ms) they ask them side by side. */
    private static final int ASKED = 64;
    private static final long SIDE_BY_SIDE = 400;

    private ThreadTests() {
    }

    public static void main(String[] args) throws Exception {
        apart("the thumb's side of a great fist", k -> {
            double a = k * 0.37;
            return BajrangArt.thumb(new double[] {Math.cos(a), 0.2, Math.sin(a)}, new double[] {0.1, 1.0, 0.3 * Math.sin(a * 2.0)});
        });
        apart("how far the star fist has flown", k -> new double[] {StarClock.fist(k * 0.05, 12.0 + k), StarClock.fist(k * 0.01, 30.0)});
        PhoenixRig bird = PhoenixRig.get();
        Check.that(bird != null, "the phoenix's model is read");
        String[] clips = {PhoenixRig.TALON, PhoenixRig.BEAK, PhoenixRig.BEAT, PhoenixRig.TAKEOFF};
        apart("where the phoenix's beak and talon are", k -> bird.point(clips[k % clips.length], k * 0.031, "head", PhoenixRig.BEAK_TIP));
        KakuRig giraffe = KakuRig.get();
        Check.that(giraffe != null, "the giraffe's model is read");
        apart("where the giraffe's nose is", k -> giraffe.point(com.hexhaki.piece.ushi.UshiRules.SWEEP, k * 0.031, "head", KakuRig.NOSE));
        Check.done("ThreadTests");
    }

    /** Each question's answer is the same with another thread asking the others as it is alone. */
    private static void apart(String what, IntFunction<double[]> ask) throws InterruptedException {
        double[][] alone = new double[ASKED][];
        for (int k = 0; k < ASKED; k++) {
            alone[k] = ask.apply(k).clone();
        }
        AtomicBoolean over = new AtomicBoolean();
        AtomicReference<String> wrong = new AtomicReference<>();
        Thread[] two = new Thread[2];
        for (int t = 0; t < two.length; t++) {
            int first = t * 17;
            int step = t == 0 ? 1 : 5;
            two[t] = new Thread(() -> {
                for (int i = 0; !over.get(); i++) {
                    int k = (first + i * step) % ASKED;
                    double[] now;
                    try {
                        now = ask.apply(k);
                    } catch (RuntimeException failure) {
                        wrong.compareAndSet(null, failure.toString());
                        return;
                    }
                    if (!Arrays.equals(now, alone[k])) {
                        wrong.compareAndSet(null, "question " + k + ": " + Arrays.toString(now) + " and not " + Arrays.toString(alone[k]));
                        return;
                    }
                }
            });
            two[t].start();
        }
        long end = System.currentTimeMillis() + SIDE_BY_SIDE;
        while (System.currentTimeMillis() < end && wrong.get() == null) {
            Thread.sleep(5);
        }
        over.set(true);
        for (Thread t : two) {
            t.join();
        }
        Check.that(wrong.get() == null, what + ", asked by two threads at once: " + wrong.get());
    }
}
