package com.example.aimdrag;

import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(
        modid = AimDragMod.MODID,
        name = AimDragMod.NAME,
        version = AimDragMod.VERSION,
        clientSideOnly = true,
        acceptedMinecraftVersions = "[1.8.9]"
)
public class AimDragMod {
    public static final String MODID = "aimdrag";
    public static final String NAME = "AimDrag";
    public static final String VERSION = "1.0.0";

    public static final AimAssistHandler HANDLER = new AimAssistHandler();

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        FMLCommonHandler.instance().bus().register(HANDLER);
        ClientCommandHandler.instance.registerCommand(new AimAssistCommand(HANDLER));
    }
}
