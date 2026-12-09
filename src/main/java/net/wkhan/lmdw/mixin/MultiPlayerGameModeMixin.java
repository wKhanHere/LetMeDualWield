package net.wkhan.lmdw.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.wkhan.lmdw.data.player.OffHandAttacking;
import net.wkhan.lmdw.network.ModNetwork;
import net.wkhan.lmdw.network.packets.C2SOffHandAttack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin implements OffHandAttacking {

    @Shadow private GameType localPlayerMode;
    @Shadow protected abstract void ensureHasSentCarriedItem();

    @Override
    public void lmdw$offHandAttack(Player player, Entity entity) {
        this.ensureHasSentCarriedItem();
        if (this.localPlayerMode == GameType.SPECTATOR)
            return;
        ModNetwork.CHANNEL.sendToServer(new C2SOffHandAttack(entity.getId(), player.isShiftKeyDown()));
        C2SOffHandAttack.simulateAttackFromOffHand(player, entity);
        Minecraft.getInstance().gameRenderer.itemInHandRenderer.itemUsed(InteractionHand.OFF_HAND);
    }
}
