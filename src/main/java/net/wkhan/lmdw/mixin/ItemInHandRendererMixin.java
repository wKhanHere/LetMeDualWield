package net.wkhan.lmdw.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;
import net.wkhan.lmdw.data.player.OffHandFighter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow private ItemStack offHandItem;
    @Shadow private float offHandHeight;

    @ModifyArg(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/Mth;clamp(FFF)F",
                    ordinal = 3
            ),
            index = 0
    )
    private float lmdw$enableOffHandAnimation(float isWeaponReady) {
        LocalPlayer localPlayer = this.minecraft.player;
        if (localPlayer == null)
            return isWeaponReady;
        float atkChargeProgress = ((OffHandFighter) localPlayer).lmdw$getAttackStrengthScaleOffHand(1.0F);
        boolean requipO = ForgeHooksClient.shouldCauseReequipAnimation(this.offHandItem, localPlayer.getOffhandItem(), -1);
        return (!requipO ? atkChargeProgress * atkChargeProgress * atkChargeProgress : 0) - this.offHandHeight;
    }
}
