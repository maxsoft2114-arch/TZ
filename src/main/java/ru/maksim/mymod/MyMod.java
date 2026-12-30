package ru.maksim.mymod;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import ru.maksim.mymod.client.SmartTableScreen;
import ru.maksim.mymod.crafting.CustomRecipeManager;

@Mod(MyMod.MODID)
public final class MyMod {

    public static final String MODID = "tz";

    public MyMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.register(modBus);
        ModItems.register(modBus);
        ModCreativeTabs.register(modBus);
        ModMenus.register(modBus);

        modBus.addListener(this::commonSetup);
        modBus.addListener(this::clientSetup);
        // событие игровое (не mod bus) — слушаем на глобальной шине
        MinecraftForge.EVENT_BUS.addListener(this::onServerStarting);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // рецепты из jar (базовые) — на обеих сторонах,
        // чтобы результат крафта сразу показывался в клиентском меню
        event.enqueueWork(CustomRecipeManager::loadFromJar);
    }

    private void clientSetup(FMLClientSetupEvent event) {
        // регистрация экрана меню (только клиент)
        event.enqueueWork(() ->
                net.minecraft.client.gui.screens.MenuScreens.register(
                        ModMenus.SMART_CRAFTING_TABLE.get(), SmartTableScreen::new));
    }

    private void onServerStarting(ServerStartingEvent event) {
        // на сервере пробуем переопределить рецепты из config (без пересборки мода)
        CustomRecipeManager.loadOverrideFromConfig();
    }
}
