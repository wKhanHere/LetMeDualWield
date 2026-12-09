package net.wkhan.lmdw.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.wkhan.lmdw.LetMeDualWield;
import net.wkhan.lmdw.data.ModTags;
import net.wkhan.lmdw.data.player.OffHandFighter;


public class ClientCommonEvents {
    @Mod.EventBusSubscriber(modid = LetMeDualWield.MODID,
            bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class duringGameplayClientEvents {
        private static final String offhandWeaponTag = "lmdw:off_hand_weapon";

        //Mimics vanilla crosshair rendering logic
        @SubscribeEvent
        public static void onOverlayRender(RenderGuiOverlayEvent.Post event) {
            if (!event.getOverlay().equals(VanillaGuiOverlay.CROSSHAIR.type()))
                return;
            Minecraft minecraft = Minecraft.getInstance();
            Player player = minecraft.player;
            if (player == null)
                return;
            ItemStack itemstack = player.getItemInHand(InteractionHand.OFF_HAND);
            boolean customOffHandRule = itemstack.hasTag() && itemstack.getTag().contains(offhandWeaponTag);
            boolean customOffHandAllow = customOffHandRule ? //NBT tag overrides Item tag; so false can stop those in item tag as well
                    itemstack.getTag().getBoolean(offhandWeaponTag) :
                    itemstack.is(ModTags.OFF_HAND_WEAPON);
            if (!customOffHandAllow)
                return;
            GuiGraphics guiGraphics = event.getGuiGraphics();
            ResourceLocation GUI_ICONS_LOCATION = ResourceLocation.parse("textures/gui/icons.png");
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
                    GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            int screenWidth = guiGraphics.guiWidth();
            int screenHeight = guiGraphics.guiHeight();

            if (minecraft.options.attackIndicator().get() == AttackIndicatorStatus.CROSSHAIR) {
                float atkChargeProgress = ((OffHandFighter) player).lmdw$getAttackStrengthScaleOffHand(0.0F);
                boolean flag = false;
                if (minecraft.crosshairPickEntity instanceof LivingEntity && atkChargeProgress >= 1.0F) {
                    flag = ((OffHandFighter) player).lmdw$getOffhandItemAttackStrengthDelay() > 5.0F;
                    flag &= minecraft.crosshairPickEntity.isAlive();
                }

                int y = screenHeight / 2 - 7 + 16 + 10;
                int x = screenWidth / 2 - 8;
                if (flag) {
                    guiGraphics.blit(GUI_ICONS_LOCATION, x, y, 68, 94, 16, 16);
                } else if (atkChargeProgress < 1.0F) {
                    int l = (int)(atkChargeProgress * 17.0F);
                    guiGraphics.blit(GUI_ICONS_LOCATION, x, y, 36, 94, 16, 4);
                    guiGraphics.blit(GUI_ICONS_LOCATION, x, y, 52, 94, l, 4);
                }
            }
            RenderSystem.defaultBlendFunc();
        }
    }
}
