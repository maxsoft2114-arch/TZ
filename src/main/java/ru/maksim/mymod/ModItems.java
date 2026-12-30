package ru.maksim.mymod;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.maksim.mymod.item.PlaceholderItem;

/**
 * 2 предмета-заглушки. Функционал будет добавлен позже —
 * см. PlaceholderItem.onUseServer() (там стоят TODO).
 */
public final class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MyMod.MODID);

    public static final RegistryObject<Item> PLACEHOLDER_ITEM_1 =
            ITEMS.register("placeholder_item_1", () -> new PlaceholderItem(new Item.Properties().stacksTo(1), 1));

    public static final RegistryObject<Item> PLACEHOLDER_ITEM_2 =
            ITEMS.register("placeholder_item_2", () -> new PlaceholderItem(new Item.Properties().stacksTo(1), 2));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

    private ModItems() {}
}
