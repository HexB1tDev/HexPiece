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
package com.hexhaki.piece.fleet;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 4.9.5: a small strict JSON reader for the fleet's definitions (pure: the same code reads them in the game, on a dedicated server and
 * in the tests, which have no Gson). Objects come back as {@link LinkedHashMap} (keys in file order), arrays as {@link ArrayList},
 * numbers as {@link Double}, plus String, Boolean and null. Anything malformed throws {@link IllegalArgumentException} with the offset.
 */
public final class MiniJson {
    private final String text;
    private int at;

    private MiniJson(String text) {
        this.text = text;
    }

    public static Object parse(String text) {
        MiniJson p = new MiniJson(text);
        p.space();
        Object value = p.value();
        p.space();
        if (p.at != text.length()) {
            throw p.fail("trailing text");
        }
        return value;
    }

    private IllegalArgumentException fail(String what) {
        return new IllegalArgumentException("JSON: " + what + " at offset " + this.at);
    }

    private void space() {
        while (this.at < this.text.length()) {
            char c = this.text.charAt(this.at);
            if (c == ' ' || c == '\n' || c == '\r' || c == '\t') {
                this.at++;
            } else {
                break;
            }
        }
    }

    private Object value() {
        if (this.at >= this.text.length()) {
            throw this.fail("value expected");
        }
        char c = this.text.charAt(this.at);
        switch (c) {
            case '{':
                return this.object();
            case '[':
                return this.array();
            case '"':
                return this.string();
            case 't':
                this.word("true");
                return Boolean.TRUE;
            case 'f':
                this.word("false");
                return Boolean.FALSE;
            case 'n':
                this.word("null");
                return null;
            default:
                return this.number();
        }
    }

    private void word(String w) {
        if (!this.text.startsWith(w, this.at)) {
            throw this.fail("bad literal");
        }
        this.at += w.length();
    }

    private Map<String, Object> object() {
        Map<String, Object> map = new LinkedHashMap<>();
        this.at++;
        this.space();
        if (this.peek() == '}') {
            this.at++;
            return map;
        }
        while (true) {
            this.space();
            if (this.peek() != '"') {
                throw this.fail("key expected");
            }
            String key = this.string();
            this.space();
            if (this.peek() != ':') {
                throw this.fail("':' expected");
            }
            this.at++;
            this.space();
            map.put(key, this.value());
            this.space();
            char c = this.peek();
            this.at++;
            if (c == '}') {
                return map;
            }
            if (c != ',') {
                throw this.fail("',' or '}' expected");
            }
        }
    }

    private List<Object> array() {
        List<Object> list = new ArrayList<>();
        this.at++;
        this.space();
        if (this.peek() == ']') {
            this.at++;
            return list;
        }
        while (true) {
            this.space();
            list.add(this.value());
            this.space();
            char c = this.peek();
            this.at++;
            if (c == ']') {
                return list;
            }
            if (c != ',') {
                throw this.fail("',' or ']' expected");
            }
        }
    }

    private char peek() {
        if (this.at >= this.text.length()) {
            throw this.fail("unexpected end");
        }
        return this.text.charAt(this.at);
    }

    private String string() {
        StringBuilder out = new StringBuilder();
        this.at++;
        while (true) {
            char c = this.peek();
            this.at++;
            if (c == '"') {
                return out.toString();
            }
            if (c == '\\') {
                char e = this.peek();
                this.at++;
                switch (e) {
                    case '"', '\\', '/' -> out.append(e);
                    case 'b' -> out.append('\b');
                    case 'f' -> out.append('\f');
                    case 'n' -> out.append('\n');
                    case 'r' -> out.append('\r');
                    case 't' -> out.append('\t');
                    case 'u' -> {
                        if (this.at + 4 > this.text.length()) {
                            throw this.fail("bad escape");
                        }
                        out.append((char) Integer.parseInt(this.text.substring(this.at, this.at + 4), 16));
                        this.at += 4;
                    }
                    default -> throw this.fail("bad escape");
                }
            } else {
                out.append(c);
            }
        }
    }

    private Double number() {
        int start = this.at;
        while (this.at < this.text.length()) {
            char c = this.text.charAt(this.at);
            if ((c >= '0' && c <= '9') || c == '-' || c == '+' || c == '.' || c == 'e' || c == 'E') {
                this.at++;
            } else {
                break;
            }
        }
        if (start == this.at) {
            throw this.fail("value expected");
        }
        try {
            return Double.parseDouble(this.text.substring(start, this.at));
        } catch (NumberFormatException bad) {
            throw this.fail("bad number");
        }
    }
}
