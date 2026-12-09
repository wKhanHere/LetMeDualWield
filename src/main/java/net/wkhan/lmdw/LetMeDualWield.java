package net.wkhan.lmdw;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.wkhan.lmdw.network.ModNetwork;

@Mod(LetMeDualWield.MODID)
public class LetMeDualWield {
    public static final String MODID = "lmdw";
    public static boolean isPunchyLoaded;

    public LetMeDualWield(FMLJavaModLoadingContext context) {
        isPunchyLoaded = ModList.get().isLoaded("punchy");
        MinecraftForge.EVENT_BUS.register(this);
        ModNetwork.init();
//        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC, "lmdw_config.toml");
    }
}
