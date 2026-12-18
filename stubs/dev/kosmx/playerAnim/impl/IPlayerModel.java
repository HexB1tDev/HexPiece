package dev.kosmx.playerAnim.impl;

/**
 * Compile-only stub: playerAnimator's PlayerModel mixin implements it; client/haki/ClashPortrait asks the shared player model to clear
 * the animation's bends before it poses that model on its own.
 */
public interface IPlayerModel {
    void playerAnimator_prepForFirstPersonRender();
}
