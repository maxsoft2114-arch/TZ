package ru.maksim.mymod;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MyMod.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN_TAB =
            TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.mymod"))
                    .icon(() -> new ItemStack(ModBlocks.SMART_CRAFTING_TABLE.get()))
                    .displayItems((params, output) -> {
                        // блоки
                        for (var block : ModBlocks.PLAIN_BLOCKS) {
                            output.accept(block.get());
                        }
                        output.accept(ModBlocks.SMART_CRAFTING_TABLE.get());
                        // предметы
                        output.accept(ModItems.PLACEHOLDER_ITEM_1.get());
                        output.accept(ModItems.PLACEHOLDER_ITEM_2.get());
                    })
                    .build());

    public static void register(IEventBus bus) {
        TABS.register(bus);
    }

    private ModCreativeTabs() {}
}
