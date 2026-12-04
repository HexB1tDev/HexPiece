package com.hexhaki.piece.fleet;

/**
 * 4.9.5: what every entity carries for the ships (mixin/EntityMixin adds it to Minecraft's Entity): its {@link DeckState}. Kept out of
 * the mixin package (Mixin loads nothing else from there).
 */
public interface DeckBody {
    DeckState hexpiece$deck();
}
