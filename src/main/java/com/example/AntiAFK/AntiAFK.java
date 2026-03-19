package com.example.AntiAFK;

import com.mojang.logging.LogUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

@Mod(AntiAFK.MODID)
public class AntiAFK {

    public static final String MODID = "antiafk";
    private static final Logger LOGGER = LogUtils.getLogger();

    public static KeyMapping toggleKey;

    public AntiAFK(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        modEventBus.addListener(this::clientSetup);
        modEventBus.addListener(this::registerKeys);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        LOGGER.info("AntiAFK loaded!");
    }

    private void registerKeys(RegisterKeyMappingsEvent event) {
        toggleKey = new KeyMapping(
                "key.antiafk.toggle",   // translation key
                GLFW.GLFW_KEY_K,           // default key: K
                "key.categories.antiafk" // category name in controls menu
        );
        event.register(toggleKey);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        while (toggleKey.consumeClick()) {
            AntiAFKHandler.isEnabled = !AntiAFKHandler.isEnabled;
            String status = AntiAFKHandler.isEnabled ? "§aEnabled" : "§cDisabled";
            mc.player.sendSystemMessage(Component.literal("AntiAFK: " + status));
        }
    }
}