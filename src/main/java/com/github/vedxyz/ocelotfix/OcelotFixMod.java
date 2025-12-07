package com.github.vedxyz.ocelotfix;

import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.Mixins;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(OcelotFixMod.MODID)
public final class OcelotFixMod {
    public static final String MODID = "ocelotfix";
    private static final Logger LOGGER = LogUtils.getLogger();

    static {
        LOGGER.info("Setting up mixin for ocelotfix...");
        MixinBootstrap.init();
        Mixins.addConfiguration("mixins.ocelotfix.json");
        LOGGER.info("Finished setting up mixin for ocelotfix");
    }

    public OcelotFixMod(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("ocelotfix mod is set up!");
    }
}
