package ru.maksim.mymod.menu;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.SimpleContainer;
import ru.maksim.mymod.ModMenus;
import ru.maksim.mymod.crafting.CustomRecipeManager;

/**
 * Контейнер умного верстака: сетка крафта 5x5 + результат.
 * Работает как обычный верстак — предметы из сетки выпадают при закрытии.
 */
public class SmartCraftingMenu extends AbstractContainerMenu {

    public static final int GRID = 5;
    public static final int GRID_SLOTS = GRID * GRID;

    private final SimpleContainer grid = new SimpleContainer(GRID_SLOTS) {
        @Override
        public void setChanged() {
            super.setChanged();
            SmartCraftingMenu.this.refreshResult();
        }
    };
    private final SimpleContainer result = new SimpleContainer(1);

    public SmartCraftingMenu(int id, Inventory playerInventory) {
        super(ModMenus.SMART_CRAFTING_TABLE.get(), id);

        // результат: справа от сетки; взятие результата списывает ингредиенты
        this.addSlot(new Slot(result, 0, 148, 44) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                SmartCraftingMenu.this.consumeGrid();
            }
        });

        // сетка 5x5
        for (int row = 0; row < GRID; row++) {
            for (int col = 0; col < GRID; col++) {
                this.addSlot(new Slot(grid, col + row * GRID, 26 + col * 18, 18 + row * 18));
            }
        }

        // инвентарь игрока (как в ванилле)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 128 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 186));
        }
    }

    /** Пересчитать результат по рецептам */
    private void refreshResult() {
        result.setItem(0, CustomRecipeManager.match(grid));
    }

    /** Забрать результат: списать по 1 предмету из каждой занятой клетки */
    public void consumeGrid() {
        for (int i = 0; i < grid.getContainerSize(); i++) {
            ItemStack stack = grid.getItem(i);
            if (!stack.isEmpty()) {
                stack.shrink(1);
            }
        }
        refreshResult();
    }

    public SimpleContainer getGrid() {
        return grid;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;

        ItemStack original = slot.getItem();
        ItemStack copy = original.copy();
        int gridSize = GRID_SLOTS + 1;      // сетка + результат
        int invStart = gridSize;            // инвентарь игрока
        int invEnd = this.slots.size();

        if (index < invStart) {
            // из сетки/результата в инвентарь
            if (!this.moveItemStackTo(original, invStart, invEnd, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            // из инвентаря в сетку крафта (слот 0 — результат, его не трогаем)
            if (!this.moveItemStackTo(original, 1, gridSize - 1, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (original.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    /** Предметы из сетки выпадают при закрытии (как у обычного верстака) */
    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide) {
            this.clearContainer(player, grid);
        }
    }
}
