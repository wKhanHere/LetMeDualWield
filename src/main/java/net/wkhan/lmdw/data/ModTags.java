package net.wkhan.lmdw.data;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.wkhan.lmdw.LetMeDualWield;

public class ModTags {
    public static final TagKey<Item> OFF_HAND_WEAPON = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(LetMeDualWield.MODID, "off_hand_weapon"));
}
