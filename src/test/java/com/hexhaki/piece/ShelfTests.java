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

import com.hexhaki.piece.allo.AlloForm;
import com.hexhaki.piece.allo.AlloScene;
import com.hexhaki.piece.client.sword.KatanaMesh;
import com.hexhaki.piece.gun.Gun;
import com.hexhaki.piece.lucci.DemiseScene;
import com.hexhaki.piece.sword.Katana;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The models read ahead ({@link Shelf}): each read once however many ask for it at once, never on the thread that only asks for it to be
 * there, a broken one told once and not tried again; and a blade always has a mesh to be drawn by.
 */
public final class ShelfTests {
    private static final String FILE = AlloScene.PATHS;
    private static final List<String> REPORTS = java.util.Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) throws Exception {
        Guard.report = (text, failure) -> REPORTS.add(text);
        once();
        ahead();
        broken();
        scenes();
        blades();
        Check.that(REPORTS.size() == 3, "and the models of the jar are all read: " + REPORTS);
        Check.done("ShelfTests");
    }

    private static void once() throws Exception {
        AtomicInteger reads = new AtomicInteger();
        Shelf<Object> shelf = new Shelf<>(FILE, in -> {
            reads.incrementAndGet();
            pause(30);
            return new Object();
        });
        Check.that(shelf.peek() == null, "a model nobody asked for is not there");
        List<Object> got = java.util.Collections.synchronizedList(new ArrayList<>());
        List<Thread> threads = new ArrayList<>();
        shelf.ahead();
        for (int i = 0; i < 8; i++) {
            Thread thread = new Thread(() -> got.add(shelf.get()));
            threads.add(thread);
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join(5000);
        }
        Check.that(got.size() == 8 && got.stream().distinct().count() == 1 && got.get(0) != null, "all who ask have the same model");
        Check.that(reads.get() == 1, "which is read once: " + reads.get());
    }

    private static void ahead() throws Exception {
        CountDownLatch open = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(1);
        Thread[] reader = new Thread[1];
        Shelf<String> shelf = new Shelf<>(FILE, in -> {
            reader[0] = Thread.currentThread();
            await(open);
            done.countDown();
            return "read";
        });
        Check.that(shelf.ready() == null && shelf.ready() == null, "a model being read is not there yet, and nobody waits for it");
        open.countDown();
        Check.that(done.await(5, TimeUnit.SECONDS), "it is read without being asked for again");
        Check.that("read".equals(shelf.get()) && "read".equals(shelf.ready()) && "read".equals(shelf.peek()), "and there from then on");
        Check.that(reader[0] != Thread.currentThread() && reader[0].isDaemon(), "on a thread that never keeps the game open");
        CountDownLatch after = new CountDownLatch(1);
        Shelf.later(() -> {
            throw new IllegalStateException("a sample failure");
        });
        Shelf.later(after::countDown);
        Check.that(after.await(5, TimeUnit.SECONDS), "work that fails there does not stop what comes after it");
    }

    private static void broken() {
        AtomicInteger reads = new AtomicInteger();
        Shelf<String> shelf = new Shelf<>(FILE, in -> {
            reads.incrementAndGet();
            throw new IOException("a sample failure");
        });
        Check.that(shelf.get() == null && shelf.get() == null && shelf.ready() == null, "a model that cannot be read is none");
        Check.that(reads.get() == 1, "and is not tried again at every frame");
        Check.that(new Shelf<>("/assets/hexhaki/none.sry", in -> "read").get() == null, "nor is one that is missing");
        Check.that(REPORTS.size() == 3, "each of these failures is told once: " + REPORTS);
    }

    private static void scenes() throws Exception {
        AlloScene.ahead();
        DemiseScene.ahead();
        CountDownLatch done = new CountDownLatch(1);
        Shelf.later(done::countDown);
        Check.that(done.await(60, TimeUnit.SECONDS), "the scenes are read ahead");
        for (String file : new String[] {AlloScene.PATHS, AlloScene.SHIFT, AlloScene.HYBRID, AlloScene.BEAST}) {
            Check.that(AlloScene.model(file) != null, file);
        }
        Check.that(AlloScene.jaws(AlloForm.EXTINCTION, 30) != null && DemiseScene.model() != null, "with the ways laid from them");
    }

    private static void blades() throws Exception {
        List<String> files = new ArrayList<>();
        for (Katana katana : Katana.values()) {
            String name = "/assets/hexhaki/katana/" + katana.key();
            for (String file : new String[] {name, name + "_sheath"}) {
                // (KatanaRenderer.file's rule: what it names must be in the jar, and nothing in the jar go unnamed)
                boolean none = katana == Katana.NAPOLEON || !file.equals(name) && katana.carry() == Katana.Carry.BACK;
                Check.that((ShelfTests.class.getResource(file + "_far.hkm") == null) == none, file + (none ? " has no mesh" : " has one"));
                if (!none) {
                    files.add(file);
                }
            }
        }
        for (Gun gun : Gun.values()) {
            files.add("/assets/hexhaki/gun/" + gun.key());
        }
        for (String file : files) {
            KatanaMesh.ahead(file);
            KatanaMesh first = KatanaMesh.at(file, "");
            Check.that(first != null && first.quadCount() > 0, file + " is drawn from the first frame on");
        }
        CountDownLatch done = new CountDownLatch(1);
        Shelf.later(done::countDown);
        Check.that(done.await(60, TimeUnit.SECONDS), "the blades and guns are read");
        for (String file : files) {
            int whole = KatanaMesh.at(file, "").quadCount();
            int far = KatanaMesh.at(file, "_far").quadCount();
            Check.that(whole >= far, file + " is whole near by: " + whole + " quads, " + far + " far away");
        }
        Check.that(KatanaMesh.only("/assets/hexhaki/gun/" + Gun.BULLET) != null, "the lead ball has one mesh for every distance");
    }

    private static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
        }
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await(5, TimeUnit.SECONDS);
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
        }
    }
}
