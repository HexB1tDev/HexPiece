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

import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * A model of the mod's own jar, read once. The large ones take a tenth of a second to read, longer than any frame or tick may wait, so
 * they are read on a thread of their own as soon as it is known that they may be wanted ({@link #ahead}: a player has the fruit whose
 * form they are), and are there when the form is taken. One wanted before that is read where it is asked for.
 */
public final class Shelf<T> {
    /** Makes the model out of its file. */
    public interface Reader<T> {
        T read(InputStream in) throws IOException;
    }

    /** One thread, which ends when nothing has been read for a while. */
    private static final ThreadPoolExecutor READS = new ThreadPoolExecutor(0, 1, 20L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), work -> {
        Thread thread = new Thread(work, "HexPiece models");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        return thread;
    });

    private final String file;
    private final Reader<T> reader;
    private volatile T model;
    private volatile boolean failed;
    private volatile boolean asked;

    public Shelf(String file, Reader<T> reader) {
        this.file = file;
        this.reader = reader;
    }

    /** The model, read now if it has not been (and waited for if it is being read); null if it cannot be. */
    public T get() {
        if (this.model == null && !this.failed) {
            synchronized (this) {
                if (this.model == null && !this.failed) {
                    try (InputStream in = Shelf.class.getResourceAsStream(this.file)) {
                        if (in == null) {
                            throw new IOException(this.file + " is missing");
                        }
                        this.model = this.reader.read(in);
                    } catch (IOException | RuntimeException failure) {
                        this.failed = true;
                        Guard.failed(failure, "reading " + this.file);
                    }
                }
            }
        }
        return this.model;
    }

    /** The model if it is there; else null, and it is read ahead. */
    public T ready() {
        this.ahead();
        return this.model;
    }

    /** The model if it is there; nothing is read for it. */
    public T peek() {
        return this.model;
    }

    /** Has it read on the models' own thread, unless it has been or is about to be. */
    public void ahead() {
        if (!this.asked && this.model == null) {
            this.asked = true;
            later(this::get);
        }
    }

    /** {@code work} on the models' own thread, after what is waiting there. */
    public static void later(Runnable work) {
        READS.execute(() -> {
            try {
                work.run();
            } catch (RuntimeException | LinkageError failure) {
                Guard.failed(failure, "Shelf.later");
            }
        });
    }
}
