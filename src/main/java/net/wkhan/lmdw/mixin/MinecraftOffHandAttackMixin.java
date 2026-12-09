package net.wkhan.lmdw.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.common.ForgeHooks;
import net.wkhan.lmdw.data.ModTags;
import net.wkhan.lmdw.data.player.OffHandAttacking;
import net.wkhan.lmdw.data.player.OffHandFighter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(Minecraft.class)
public abstract class MinecraftOffHandAttackMixin extends ReentrantBlockableEventLoop<Runnable> {
    public MinecraftOffHandAttackMixin(String p_18765_) {
        super(p_18765_);
    }
    @Shadow @Nullable public LocalPlayer player;
    @Shadow @Nullable public MultiPlayerGameMode gameMode;
    @Shadow @Nullable public ClientLevel level;
    @Shadow @Nullable public HitResult hitResult;
    @Shadow @Final public Options options;
    @Shadow @Nullable private Overlay overlay;
    @Shadow @Nullable public Screen screen;
    @Shadow private int rightClickDelay;

    @Unique private int lmdw$offHandMissTimer = 0;
    @Unique private boolean lmdw$isFreshRightClick = false;
    @Unique private final String lmdw$offhandWeaponTag = "lmdw:off_hand_weapon";

    @Inject(
            method = "startUseItem",
            at = @At("HEAD"),
            cancellable = true
    )
    private void lmdw$offHandAttack(CallbackInfo ci) {
        if (this.level == null)
            return;
        if (this.player == null)
            return;
        if (this.gameMode == null)
            return;
        if (!this.lmdw$isFreshRightClick)
            return;
        if (this.lmdw$offHandMissTimer > 0) {
            ((OffHandFighter) this.player).lmdw$resetOffHandAttackStrengthTicker();
            return;
        }
        if (this.hitResult == null) {
            System.out.println("Null returned as hitResult, this should not happen");
            if (this.gameMode.hasMissTime())
                this.lmdw$offHandMissTimer = 10;
            ((OffHandFighter) this.player).lmdw$resetOffHandAttackStrengthTicker();
            return;
        }
        if (this.player.isHandsBusy())
            return;
        ItemStack itemstack = this.player.getItemInHand(InteractionHand.OFF_HAND);
        boolean customOffHandRule = itemstack.hasTag() && itemstack.getTag().contains(lmdw$offhandWeaponTag);
        boolean customOffHandAllow = customOffHandRule ? //NBT tag overrides Item tag; so false can stop those in item tag as well
                itemstack.getTag().getBoolean(lmdw$offhandWeaponTag) :
                itemstack.is(ModTags.OFF_HAND_WEAPON);
        if (!customOffHandAllow)
            return;
        if (!itemstack.isItemEnabled(this.level.enabledFeatures()))
            return;
        HitResult.Type hitResultType = this.hitResult.getType();
        if (hitResultType == HitResult.Type.BLOCK)
            return;

        var inputEvent = ForgeHooksClient.onClickInput(1, this.options.keyUse, InteractionHand.OFF_HAND);// 1 should be rmb
        if (!inputEvent.isCanceled())
            switch (hitResultType) {
            case ENTITY:
                ((OffHandAttacking) this.gameMode).lmdw$offHandAttack(this.player, ((EntityHitResult)this.hitResult).getEntity());
                break;
            case MISS:
                if (this.gameMode.hasMissTime())
                    this.lmdw$offHandMissTimer = 10;
                ((OffHandFighter) this.player).lmdw$resetOffHandAttackStrengthTicker();
                ForgeHooks.onEmptyClick(this.player, InteractionHand.OFF_HAND);
            }
        if (inputEvent.shouldSwingHand()) {
            this.player.swing(InteractionHand.OFF_HAND);
        }
        this.rightClickDelay = 4;
        ci.cancel();
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/event/ForgeEventFactory;onPostClientTick()V"
            )
    )
    private void lmdw$offHandMissTimeTicker(CallbackInfo ci) {
        if (this.overlay != null || this.screen != null)
            return;
        if (this.lmdw$offHandMissTimer > 0)
            --this.lmdw$offHandMissTimer;
    }

    @WrapOperation(
            method = "handleKeybinds",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/Minecraft;startUseItem()V",
                    ordinal = 0
            )
    )
    private void lmdw$flagFreshRightClick(Minecraft instance, Operation<Void> original) {
        this.lmdw$isFreshRightClick = true;
        original.call(instance);
        this.lmdw$isFreshRightClick = false;
    }
}
