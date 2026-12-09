package net.wkhan.lmdw.mixin;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.wkhan.lmdw.data.player.OffHandFighter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.minecraft.world.entity.EquipmentSlot.MAINHAND;
import static net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION;
import static net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED;

@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity implements OffHandFighter {
    protected PlayerMixin(EntityType<? extends LivingEntity> p_20966_, Level p_20967_) {
        super(p_20966_, p_20967_);
    }
    @Unique protected int lmdw$offHandAttackStrengthTicker = 0;
    @Unique private ItemStack lmdw$lastItemInOffHand = ItemStack.EMPTY;
    @Shadow @Final private Inventory inventory;
    @Unique private boolean lmdw$isOffhandAttacking = false;
    @Unique private float lmdw$cachedOffhandAttackDelay = 0;
    
    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/event/ForgeEventFactory;onPlayerPostTick(Lnet/minecraft/world/entity/player/Player;)V"
            )
    )
    private void lmdw$offHandAttackStrengthTicker(CallbackInfo ci) {
        ++this.lmdw$offHandAttackStrengthTicker;
        ItemStack itemstack = this.inventory.offhand.get(0);
        if (ItemStack.matches(this.lmdw$lastItemInOffHand, itemstack))
            return;
        if (!ItemStack.isSameItem(this.lmdw$lastItemInOffHand, itemstack)) {
            double speed = this.getAttributes().getBaseValue(ATTACK_SPEED);
            var modifiers = itemstack.getAttributeModifiers(MAINHAND).get(ATTACK_SPEED);
            double extraAdd = 0;
            double baseMult = 0;
            double totalMult = 1;
            for (var mod : modifiers) {
                AttributeModifier.Operation operation = mod.getOperation();
                double amount = mod.getAmount();
                if (operation == ADDITION)
                    extraAdd += amount;
                else if (operation == AttributeModifier.Operation.MULTIPLY_BASE)
                    baseMult += amount;
                else if (operation == AttributeModifier.Operation.MULTIPLY_TOTAL)
                    totalMult *= (1.0 + amount);
            }
            speed = (speed + extraAdd) * (1.0 + baseMult) * totalMult;
            if (speed <= 0.0)
                speed = this.getAttributes().getBaseValue(ATTACK_SPEED); //is this legit?
            this.lmdw$cachedOffhandAttackDelay = (float)(1.0D / speed * 20.0D);
            this.lmdw$resetOffHandAttackStrengthTicker();
        }
        this.lmdw$lastItemInOffHand = itemstack.copy();
    }

    @Inject(
            method = "getAttackStrengthScale",
            at = @At("HEAD"),
            cancellable = true
    )
    private void lmdw$getOffHandAttackStrengthScale(float p_36404_, CallbackInfoReturnable<Float> cir) {
        if (!lmdw$isOffhandAttacking())
             return;
        cir.setReturnValue(this.lmdw$getAttackStrengthScaleOffHand(p_36404_));
        cir.cancel();
    }

    @Inject(
            method = "resetAttackStrengthTicker",
            at = @At("HEAD"),
            cancellable = true
    )
    private void lmdw$onlyResetOffHandAttackStrengthTicker(CallbackInfo ci) {
        if (this.lmdw$isOffhandAttacking)
            ci.cancel();
    }

    @Override
    public void lmdw$resetOffHandAttackStrengthTicker() {
        this.lmdw$offHandAttackStrengthTicker = 0;
    }

    @Override
    public boolean lmdw$isOffhandAttacking() {
        return this.lmdw$isOffhandAttacking;
    }

    @Override
    public void lmdw$setOffhandAttacking(boolean status) {
        this.lmdw$isOffhandAttacking = status;
    }

    @Override
    public float lmdw$getAttackStrengthScaleOffHand(float readinessOffset) {
        return Mth.clamp(((float)this.lmdw$offHandAttackStrengthTicker + readinessOffset) / this.lmdw$getOffhandItemAttackStrengthDelay(), 0.0F, 1.0F);
    }

    @Override
    public float lmdw$getOffhandItemAttackStrengthDelay() {
        return this.lmdw$cachedOffhandAttackDelay;
    }
}
