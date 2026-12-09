package net.wkhan.lmdw.network.packets;

import com.google.common.collect.Multimap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import net.wkhan.lmdw.data.player.OffHandFighter;

import java.util.function.Supplier;

public record C2SOffHandAttack(int targetEntityId, boolean isShiftKeyDown) {

    public C2SOffHandAttack(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readBoolean());
    }

    public void encodePacket(FriendlyByteBuf buf) {
        buf.writeInt(targetEntityId);
        buf.writeBoolean(isShiftKeyDown);
    }

    public void handlePacket(Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer attacker = ctx.getSender();
            if (attacker == null)
                return;
            Entity target = attacker.level().getEntity(this.targetEntityId);
            attacker.resetLastActionTime();
            if (target == null)
                return;
            final ServerLevel serverlevel = attacker.serverLevel();
            if (!serverlevel.getWorldBorder().isWithinBounds(target.blockPosition()))
                return;
            if (!attacker.canReachRaw(target, attacker.getEntityReach())) //Is attacker.getEntityReach() correct instead of constant 3 padding?
                return;
            if (target instanceof ItemEntity || target instanceof ExperienceOrb || target instanceof AbstractArrow || target == attacker)
                //may wanna make this a tag or something idk not sure
                return;
            simulateAttackFromOffHand(attacker,target);
        });
        ctx.setPacketHandled(true);
    }

    public static void simulateAttackFromOffHand(Player attacker, Entity target) {
        //Item Swap
        ItemStack mainHandItem = attacker.getItemInHand(InteractionHand.MAIN_HAND);
        ItemStack offHandItem = attacker.getItemInHand(InteractionHand.OFF_HAND);
        attacker.setItemInHand(InteractionHand.MAIN_HAND, offHandItem);
        attacker.setItemInHand(InteractionHand.OFF_HAND, mainHandItem);
        //Attribute Swap
        AttributeMap attributeMap = attacker.getAttributes();
        Multimap<Attribute, AttributeModifier> mainModifiers = mainHandItem.getAttributeModifiers
                (net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        Multimap<Attribute, AttributeModifier> offModifiers = offHandItem.getAttributeModifiers
                (net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        attacker.getAttributes().removeAttributeModifiers(mainModifiers);
        attributeMap.addTransientAttributeModifiers(offModifiers);
        //Attack
        ((OffHandFighter) attacker).lmdw$setOffhandAttacking(true);
        try {
            attacker.attack(target);
        }
        finally {
            ((OffHandFighter) attacker).lmdw$resetOffHandAttackStrengthTicker();
            ((OffHandFighter) attacker).lmdw$setOffhandAttacking(false);
            //Revert items and attributes to as it as
            attacker.setItemInHand(InteractionHand.MAIN_HAND, mainHandItem);
            attacker.setItemInHand(InteractionHand.OFF_HAND, offHandItem);
            attributeMap.removeAttributeModifiers(offModifiers);
            attributeMap.addTransientAttributeModifiers(mainModifiers);
        }
    }
}
