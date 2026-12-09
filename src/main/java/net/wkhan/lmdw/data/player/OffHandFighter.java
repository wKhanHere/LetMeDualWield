package net.wkhan.lmdw.data.player;

public interface OffHandFighter {
    void lmdw$resetOffHandAttackStrengthTicker();
    float lmdw$getAttackStrengthScaleOffHand(float p_36404_);
    void lmdw$setOffhandAttacking(boolean state);
    boolean lmdw$isOffhandAttacking();
    float lmdw$getOffhandItemAttackStrengthDelay();
}
