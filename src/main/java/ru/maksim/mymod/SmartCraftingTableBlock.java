package ru.maksim.mymod;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import ru.maksim.mymod.menu.SmartCraftingMenu;

/**
 * Умный верстак: ПКМ — открывает интерфейс крафта 5x5.
 */
public class SmartCraftingTableBlock extends Block {

    private static final Component TITLE = Component.translatable("container.tz.smart_table");

    public SmartCraftingTableBlock(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide) {
            player.openMenu(new SimpleMenuProvider(
                    (id, inventory, p) -> new SmartCraftingMenu(id, inventory), TITLE));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
