package ru.maksim.mymod;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.maksim.mymod.menu.SmartCraftingMenu;

public final class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, MyMod.MODID);

    public static final RegistryObject<MenuType<SmartCraftingMenu>> SMART_CRAFTING_TABLE =
            MENUS.register("smart_crafting_table",
                    () -> IForgeMenuType.create((windowId, inventory, buf) -> new SmartCraftingMenu(windowId, inventory)));

    public static void register(IEventBus bus) {
        MENUS.register(bus);
    }

    private ModMenus() {}
}
