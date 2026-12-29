package com.hbm.inventory.container;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.inventory.UpgradeTooltipSlot;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.machine.oil.TileEntityOilDrillBase;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * Контейнер нефтяной вышки: слоты как в эталоне (батарея, две пары под
 * канистры, два улучшения) плюс инвентарь игрока.
 *
 * <p>Канистры пока не работают: в бурильной основе не перенесён
 * {@code unloadTank}. Слоты стоят на своих местах, но пустые.</p>
 */
public class ContainerMachineOilWell extends AbstractContainerMenu {

    private final TileEntityOilDrillBase well;

    public ContainerMachineOilWell(int windowId, Inventory playerInv, TileEntityOilDrillBase well) {
        super(ModContainers.OIL_WELL.get(), windowId);
        this.well = well;

        IItemHandler handler = well.getItemHandler();
        this.addSlot(new SlotItemHandler(handler, 0, 8, 58) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.getItem() instanceof IBatteryItem;
            }
        });
        this.addSlot(new SlotItemHandler(handler, 1, 94, 22));
        this.addSlot(new SlotItemHandler(handler, 2, 94, 58));
        this.addSlot(new SlotItemHandler(handler, 3, 130, 22));
        this.addSlot(new SlotItemHandler(handler, 4, 130, 58));
        this.addSlot(new UpgradeTooltipSlot(handler, 5, 156, 36, well, Map.of(UpgradeType.AFTERBURN, "hbm.upgrade_slot.effect.oil_afterburn")) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.getItem() instanceof ItemMachineUpgrade;
            }
        });
        this.addSlot(new UpgradeTooltipSlot(handler, 6, 156, 54, well, Map.of(UpgradeType.AFTERBURN, "hbm.upgrade_slot.effect.oil_afterburn")) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.getItem() instanceof ItemMachineUpgrade;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 12 + col * 18, 108 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 12 + col * 18, 166));
        }
    }

    public TileEntityOilDrillBase getWell() {
        return well;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return well.isUsableByPlayer(player);
    }
}
