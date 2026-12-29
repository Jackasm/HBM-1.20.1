package com.hbm.tileentity.machine;

import com.hbm.inventory.AutomationItemHandler;
import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.container.ContainerMachineArcFurnaceLarge;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.recipes.ArcFurnaceRecipes;
import com.hbm.inventory.recipes.ArcFurnaceRecipes.ArcFurnaceRecipe;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemArcElectrode;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.items.machine.ItemScraps;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.CrucibleUtil;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Большая дуговая печь. Раскладка оригинала: 0–2 электроды, 3 батарея,
 * 4 улучшение, 5–24 сетка входов, 25–29 очередь загрузки.
 *
 * <p>Порядок работы как в 1.7.10: пока есть материал и электроды, крышка
 * закрывается, затем копится прогресс за счёт энергии, по завершении рецепт
 * перерабатывается (твёрдый выход или расплав), электроды изнашиваются. Расплав
 * выливается через {@link CrucibleUtil}, пока крышка открыта.</p>
 */
public class TileEntityMachineArcFurnaceLarge extends TileEntityMachineBase
        implements IEnergyReceiver, MenuProvider, IControlReceiver {

    public static final long MAX_POWER = 2_500_000L;
    public static final int MAX_LIQUID = MaterialShapes.BLOCK.q(128);
    public static final byte ELECTRODE_NONE = 0;
    public static final byte ELECTRODE_FRESH = 1;
    public static final byte ELECTRODE_USED = 2;
    public static final byte ELECTRODE_DEPLETED = 3;

    public long power;
    public boolean liquidMode;
    public float progress;
    public boolean isProgressing;
    public boolean hasMaterial;
    public int delay;
    public int upgrade;

    public float lid;
    public float prevLid;
    public float syncLid;
    public int approachNum;

    public final byte[] electrodes = new byte[3];
    public final List<MaterialStack> liquids = new ArrayList<>();

    private final ItemStackHandler inventory = new ItemStackHandler(30) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return TileEntityMachineArcFurnaceLarge.this.isItemValid(slot, stack);
        }

        @Override
        public int getSlotLimit(int slot) {
            if (slot < 3) return 1;
            return slot >= 5 && slot < 25 ? getMaxInputSize() : 64;
        }
    };
    private final IItemHandler automation = new AutomationItemHandler(inventory, this::canExtractFromAutomation);
    private LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(() -> inventory);
    private LazyOptional<IItemHandler> automationCap = LazyOptional.of(() -> automation);

    public TileEntityMachineArcFurnaceLarge(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_ARC_FURNACE_LARGE.get(), pos, state);
    }

    public IItemHandler getInventory() {
        return inventory;
    }

    public int getMaxInputSize() {
        return upgrade == 0 ? 1 : upgrade == 1 ? 4 : upgrade == 2 ? 8 : 16;
    }

    public void tick() {
        if (level == null) return;

        if (level.isClientSide) {
            prevLid = lid;
            if (approachNum > 0) {
                lid += (syncLid - lid) / approachNum;
                approachNum--;
            } else {
                lid = syncLid;
            }
            return;
        }

        upgrade = resolveUpgrade();
        for (Library.PosDir port : getPortConnections()) trySubscribe(level, port);
        power = Library.chargeTEFromItems(inventory, 3, power, MAX_POWER);
        isProgressing = false;

        if (lid > 0) loadIngredients();

        if (power > 0) {
            boolean ingredients = hasIngredients();
            boolean electrodes = hasElectrodes();
            int consumption = (int) (1_000 * Math.pow(5, upgrade));
            float speed = upgrade * 0.5F + 1F;

            if (ingredients && electrodes && delay <= 0 && canStartBatch()) {
                if (lid > 0) {
                    lid -= 1F / (60F / speed);
                    if (lid < 0) lid = 0;
                    progress = 0;
                } else if (power >= consumption) {
                    int duration = (int) (400 / (upgrade * 2 + 1));
                    progress += 1F / duration;
                    isProgressing = true;
                    power -= consumption;
                    if (progress >= 1F) {
                        process();
                        progress = 0;
                        setChanged();
                        delay = (int) (120 / speed);
                    }
                }
            } else {
                if (delay > 0) delay--;
                progress = 0;
                if (lid < 1) {
                    lid += 1F / (60F / speed);
                    if (lid > 1) lid = 1;
                }
            }

            hasMaterial = ingredients;
        }

        decideElectrodeState();
        if (!hasMaterial) hasMaterial = hasIngredients();
        if (!liquids.isEmpty() && lid > 0F) pourLiquid();
        liquids.removeIf(stack -> stack.amount <= 0);

        networkPackNT(150);
    }

    private int resolveUpgrade() {
        ItemStack stack = inventory.getStackInSlot(4);
        if (stack.getItem() instanceof ItemMachineUpgrade upgradeItem
                && upgradeItem.type == ItemMachineUpgrade.UpgradeType.SPEED) {
            return Math.max(0, upgradeItem.tier);
        }
        return 0;
    }

    /** Переносит предметы из очереди 25–29 в сетку входов. */
    public void loadIngredients() {
        boolean changed = false;

        for (int queue = 25; queue < 30; queue++) {
            ItemStack queued = inventory.getStackInSlot(queue);
            if (queued.isEmpty()) continue;
            ArcFurnaceRecipe recipe = ArcFurnaceRecipes.getOutput(queued, liquidMode);
            if (recipe == null) continue;

            int max = getMaxInputSize();
            int recipeMax = liquidMode ? max : queued.getMaxStackSize() / Math.max(1, recipe.solidOutput().getCount());
            max = Math.min(max, recipeMax);

            for (int target = 5; target < 25; target++) {
                ItemStack existing = inventory.getStackInSlot(target);
                if (existing.isEmpty() || !ItemStack.isSameItemSameTags(existing, queued)) continue;
                int toMove = Math.min(Math.min(existing.getMaxStackSize() - existing.getCount(), queued.getCount()),
                        max - existing.getCount());
                if (toMove > 0) {
                    inventory.extractItem(queue, toMove, false);
                    inventory.insertItem(target, new ItemStack(queued.getItem(), toMove), false);
                    changed = true;
                }
                if (inventory.getStackInSlot(queue).isEmpty()) break;
            }

            if (!inventory.getStackInSlot(queue).isEmpty()) {
                for (int target = 5; target < 25; target++) {
                    if (!inventory.getStackInSlot(target).isEmpty()) continue;
                    int toMove = Math.min(max, inventory.getStackInSlot(queue).getCount());
                    inventory.insertItem(target, new ItemStack(queued.getItem(), toMove), false);
                    inventory.extractItem(queue, toMove, false);
                    changed = true;
                    break;
                }
            }
        }

        if (changed) setChanged();
    }

    public void decideElectrodeState() {
        for (int i = 0; i < 3; i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack.isEmpty()) {
                electrodes[i] = ELECTRODE_NONE;
                continue;
            }
            if (isBurntElectrode(stack.getItem())) {
                electrodes[i] = ELECTRODE_DEPLETED;
                continue;
            }
            if (stack.getItem() instanceof ItemArcElectrode electrode) {
                electrodes[i] = isProgressing || electrode.getDurability(stack) > 0
                        ? ELECTRODE_USED : ELECTRODE_FRESH;
                continue;
            }
            electrodes[i] = ELECTRODE_NONE;
        }
    }

    public void process() {
        for (int i = 5; i < 25; i++) {
            ItemStack input = inventory.getStackInSlot(i);
            if (input.isEmpty()) continue;
            ArcFurnaceRecipe recipe = ArcFurnaceRecipes.getOutput(input, liquidMode);
            if (recipe == null) continue;

            if (!liquidMode && recipe.hasSolid()) {
                ItemStack out = recipe.solidOutput().copy();
                out.setCount(out.getCount() * input.getCount());
                inventory.setStackInSlot(i, out);
            }

            if (liquidMode && recipe.hasFluid()) {
                while (!inventory.getStackInSlot(i).isEmpty()) {
                    int stored = getStackAmount(liquids);
                    int toAdd = getStackAmount(recipe.fluidOutput());
                    if (stored + toAdd > MAX_LIQUID) break;
                    inventory.extractItem(i, 1, false);
                    for (MaterialStack stack : recipe.fluidOutput()) {
                        addToStack(stack);
                    }
                }
            }
        }

        for (int i = 0; i < 3; i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack.getItem() instanceof ItemArcElectrode electrode) {
                if (electrode.damage(stack)) {
                    Item burnt = burntFor(stack.getItem());
                    inventory.setStackInSlot(i, burnt == null ? ItemStack.EMPTY : new ItemStack(burnt));
                }
            }
        }
    }

    private boolean canStartBatch() {
        if (liquids.isEmpty()) return true;
        if (!liquidMode) return false;

        int remaining = MAX_LIQUID - getStackAmount();
        if (remaining <= 0) return false;

        // process() handles all slots, so check every output before closing the lid.
        boolean fits = false;
        for (int i = 5; i < 25; i++) {
            ItemStack input = inventory.getStackInSlot(i);
            if (input.isEmpty()) continue;
            ArcFurnaceRecipe recipe = ArcFurnaceRecipes.getOutput(input, true);
            if (recipe == null || !recipe.hasFluid()) continue;

            for (MaterialStack output : recipe.fluidOutput()) {
                if (liquids.stream().noneMatch(stored -> stored.material == output.material)) return false;
            }
            // As in process(), one whole input must fit. Excess inputs stay in their slots.
            if (getStackAmount(recipe.fluidOutput()) <= remaining) fits = true;
        }
        return fits;
    }

    public boolean hasIngredients() {
        for (int i = 5; i < 25; i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            ArcFurnaceRecipe recipe = ArcFurnaceRecipes.getOutput(stack, liquidMode);
            if (recipe == null) continue;
            if (liquidMode ? recipe.hasFluid() : recipe.hasSolid()) return true;
        }
        return false;
    }

    public boolean hasElectrodes() {
        for (int i = 0; i < 3; i++) {
            if (!(inventory.getStackInSlot(i).getItem() instanceof ItemArcElectrode)) return false;
        }
        return true;
    }

    private boolean canExtractFromAutomation(int slot, ItemStack stack) {
        if (slot < 3) return lid >= 1 && isBurntElectrode(stack.getItem());
        if (slot < 5 || slot < 25 && lid <= 0) return false;
        return ArcFurnaceRecipes.getOutput(stack, liquidMode) == null;
    }

    public boolean isItemValid(int slot, ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (slot < 3) return stack.getItem() instanceof ItemArcElectrode && !isBurntElectrode(stack.getItem());
        if (slot == 3) return stack.getCapability(ForgeCapabilities.ENERGY).isPresent();
        if (slot == 4) return stack.getItem() instanceof ItemMachineUpgrade;
        if (slot >= 5) {
            ArcFurnaceRecipe recipe = ArcFurnaceRecipes.getOutput(stack, liquidMode);
            return recipe != null && (liquidMode ? recipe.hasFluid() : recipe.hasSolid());
        }
        return false;
    }

    public void addToStack(MaterialStack materialStack) {
        for (MaterialStack existing : liquids) {
            if (existing.material == materialStack.material) {
                existing.amount += materialStack.amount;
                return;
            }
        }
        liquids.add(materialStack.copy());
    }

    public int getStackAmount() {
        return getStackAmount(liquids);
    }

    private static int getStackAmount(List<MaterialStack> stacks) {
        int amount = 0;
        for (MaterialStack stack : stacks) amount += stack.amount;
        return amount;
    }

    private void pourLiquid() {
        Direction dir = level.getBlockState(worldPosition).getValue(BlockDummyable.FACING);
        Vec3[] impact = new Vec3[]{Vec3.ZERO};
        CrucibleUtil.pourFullStack(level,
                worldPosition.getX() + 0.5D + dir.getStepX() * 2.875D,
                worldPosition.getY() + 1.25D,
                worldPosition.getZ() + 0.5D + dir.getStepZ() * 2.875D,
                6, true, liquids, MaterialShapes.INGOT.q(1), impact);
    }

    private static boolean isBurntElectrode(Item item) {
        return item == ModItems.ARC_ELECTRODE_BURNT_GRAPHITE.get()
                || item == ModItems.ARC_ELECTRODE_BURNT_LANTHANIUM.get()
                || item == ModItems.ARC_ELECTRODE_BURNT_DESH.get()
                || item == ModItems.ARC_ELECTRODE_BURNT_SATURNITE.get();
    }

    @Nullable
    private static Item burntFor(Item electrode) {
        if (electrode == ModItems.ARC_ELECTRODE_GRAPHITE.get()) return ModItems.ARC_ELECTRODE_BURNT_GRAPHITE.get();
        if (electrode == ModItems.ARC_ELECTRODE_LANTHANIUM.get()) return ModItems.ARC_ELECTRODE_BURNT_LANTHANIUM.get();
        if (electrode == ModItems.ARC_ELECTRODE_DESH.get()) return ModItems.ARC_ELECTRODE_BURNT_DESH.get();
        if (electrode == ModItems.ARC_ELECTRODE_SATURNITE.get()) return ModItems.ARC_ELECTRODE_BURNT_SATURNITE.get();
        return null;
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        BlockPos p = worldPosition;
        return new net.minecraft.world.phys.AABB(p.getX() - 4, p.getY(),
                p.getZ() - 4, p.getX() + 5, p.getY() + 6, p.getZ() + 5);
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("container.machineArcFurnaceLarge");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, @NotNull Inventory inv, @NotNull Player player) {
        return new ContainerMachineArcFurnaceLarge(id, inv, this);
    }

    @Override
    public boolean hasPermission(@NotNull Player player) {
        return true;
    }

    @Override
    public void receiveControl(@NotNull CompoundTag data) {
        if (data.contains("liquid")) {
            liquidMode = !liquidMode;
            setChanged();
        }
    }

    @Override
    public long getPower() {
        return power;
    }

    @Override
    public void setPower(long power) {
        this.power = Math.max(0L, Math.min(power, MAX_POWER));
    }

    @Override
    public long getMaxPower() {
        return MAX_POWER;
    }

    @Override
    public void load(@NotNull CompoundTag nbt) {
        super.load(nbt);
        inventory.deserializeNBT(nbt.getCompound("inventory"));
        power = nbt.getLong("power");
        liquidMode = nbt.getBoolean("liquidMode");
        progress = nbt.getFloat("progress");
        lid = nbt.getFloat("lid");
        delay = nbt.getInt("delay");
        liquids.clear();
        int count = Math.min(256, nbt.getShort("count"));
        for (int i = 0; i < count; i++) {
            var material = Mats.matById.get(nbt.getInt("m" + i));
            int amount = nbt.getInt("a" + i);
            if (material != null && amount > 0) liquids.add(new MaterialStack(material, amount));
        }
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag nbt) {
        super.saveAdditional(nbt);
        nbt.put("inventory", inventory.serializeNBT());
        nbt.putLong("power", power);
        nbt.putBoolean("liquidMode", liquidMode);
        nbt.putFloat("progress", progress);
        nbt.putFloat("lid", lid);
        nbt.putInt("delay", delay);
        nbt.putShort("count", (short) liquids.size());
        for (int i = 0; i < liquids.size(); i++) {
            MaterialStack mat = liquids.get(i);
            nbt.putInt("m" + i, mat.material.id);
            nbt.putInt("a" + i, mat.amount);
        }
    }

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
        buf.writeFloat(progress);
        buf.writeFloat(lid);
        buf.writeBoolean(isProgressing);
        buf.writeBoolean(liquidMode);
        buf.writeBoolean(hasMaterial);
        for (byte electrode : electrodes) buf.writeByte(electrode);
        buf.writeShort(liquids.size());
        for (MaterialStack material : liquids) {
            buf.writeInt(material.material.id);
            buf.writeInt(material.amount);
        }
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        progress = buf.readFloat();
        syncLid = buf.readFloat();
        isProgressing = buf.readBoolean();
        liquidMode = buf.readBoolean();
        hasMaterial = buf.readBoolean();
        for (int i = 0; i < electrodes.length; i++) electrodes[i] = buf.readByte();
        liquids.clear();
        int count = Math.max(0, Math.min(256, buf.readShort()));
        for (int i = 0; i < count; i++) {
            var material = Mats.matById.get(buf.readInt());
            int amount = buf.readInt();
            if (material != null && amount > 0) liquids.add(new MaterialStack(material, amount));
        }
        if (syncLid != 0F && syncLid != 1F) approachNum = 2;
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return (side == null ? inventoryCap : automationCap).cast();
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        inventoryCap.invalidate();
        automationCap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        inventoryCap = LazyOptional.of(() -> inventory);
        automationCap = LazyOptional.of(() -> automation);
    }
}
