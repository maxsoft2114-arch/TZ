package ru.maksim.mymod;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * 10 обычных блоков-заглушек + умный верстак.
 * Названия (block_1..block_10) — временные, переименуем в конце.
 */
public final class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MyMod.MODID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MyMod.MODID);

    public static final List<RegistryObject<Block>> PLAIN_BLOCKS = new ArrayList<>();
    public static final RegistryObject<Block> SMART_CRAFTING_TABLE =
            register("smart_crafting_table", () -> new SmartCraftingTableBlock(blockProps()));

    static {
        for (int i = 1; i <= 10; i++) {
            final String name = "block_" + i;
            PLAIN_BLOCKS.add(register(name, () -> new Block(blockProps())));
        }
    }

    private static BlockBehaviour.Properties blockProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BLUE)
                .strength(1.5f, 6.0f);
    }

    /** Регистрирует блок + BlockItem к нему */
    private static RegistryObject<Block> register(String name, Supplier<Block> block) {
        RegistryObject<Block> obj = BLOCKS.register(name, block);
        ITEMS.register(name, () -> new BlockItem(obj.get(), new Item.Properties()));
        return obj;
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }

    private ModBlocks() {}
}
