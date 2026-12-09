package net.wkhan.lmdw.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.wkhan.lmdw.LetMeDualWield;
import net.wkhan.lmdw.network.packets.C2SOffHandAttack;

public class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(LetMeDualWield.MODID, "main_channel"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static void init() {
        CHANNEL.registerMessage(0, C2SOffHandAttack.class,
                C2SOffHandAttack::encodePacket, C2SOffHandAttack::new, C2SOffHandAttack::handlePacket);
    }
}
