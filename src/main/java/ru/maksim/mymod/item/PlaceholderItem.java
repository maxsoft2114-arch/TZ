package ru.maksim.mymod.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Предмет-заглушка: функционал будет добавлен позже.
 * Точка расширения — onUseServer(): вызывается при ПКМ по воздуху.
 * variant: 1 или 2 — какой это предмет (можно потом заменить на подклассы).
 */
public class PlaceholderItem extends Item {

    private final int variant;

    public PlaceholderItem(Properties props, int variant) {
        super(props);
        this.variant = variant;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            onUseServer(level, player, stack);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /** Хук для будущего функционала. Сейчас — заглушка. */
    private void onUseServer(Level level, Player player, ItemStack stack) {
        switch (variant) {
            case 1 -> {
                // TODO: действие предмета #1 (появится позже)
                // подсказки на будущее:
                //  - взаимодействие с блоком: вместо use() использовать useOn(UseOnContext)
                //  - активация при зажатом ПКМ: inventoryTick()
            }
            case 2 -> {
                // TODO: действие предмета #2 (появится позже)
            }
        }
    }
}
