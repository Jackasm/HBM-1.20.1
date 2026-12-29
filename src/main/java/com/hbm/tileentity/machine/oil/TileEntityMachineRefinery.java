package com.hbm.tileentity.machine.oil;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.inventory.FluidStackHBM;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.recipes.RefineryRecipes;
import com.hbm.items.fluid.ItemFluidContainer;
import com.hbm.items.fluid.ItemFluidID;
import com.hbm.items.fluid.ItemGasTank;
import com.hbm.sound.AudioWrapper;
import com.hbm.sound.ModSounds;
import com.hbm.sound.SoundHelper;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

/**
 * Нефтепереработка Oil 1: HOTOIL → четыре фракции плюс твёрдый остаток.
 *
 * <p>Операция — 100 мБ входа и 5 HE. Каждые 10 операций выпадает один твёрдый
 * предмет: сера на обычной нефти, смола на крекинговой. Числа и порядок
 * выходов — из 1.7.10 {@code TileEntityMachineRefinery}.</p>
 */
public class TileEntityMachineRefinery extends TileEntityMachineBase
        implements IEnergyReceiver, IFluidStandardTransceiver, net.minecraft.world.MenuProvider,
        IPersistentNBT {

    public static final long MAX_POWER = 1_000;
    public static final int POWER_PER_OP = 5;
    public static final int INPUT_PER_OP = 100;
    public static final int SOLID_LIMIT = 10;

    /** 0 — вход HOTOIL, 1..4 — фракции. */
    public final FluidTankHBM[] tanks = new FluidTankHBM[5];
    public long power;
    public int solidProgress;
    public boolean isOn;

    private AudioWrapper audio;
    private int audioTime;

    /** 0 — батарея, 11 — выход твёрдого остатка (как в эталоне). */
    private final ItemStackHandler inventory = new ItemStackHandler(13) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            boolean isLiquidContainer = stack.getItem() instanceof ItemFluidContainer && !(stack.getItem() instanceof ItemGasTank);
            if (slot == 0) return stack.getItem() instanceof IBatteryItem;
            if (slot >= 1 && slot <= 8 && slot % 2 != 0) return isLiquidContainer;

            if (slot == 9) return ItemFluidContainer.acceptsGasContainerSlot(stack);
            if (slot == 12) return stack.getItem() instanceof ItemFluidID;
            return false;
        }
    };

    public TileEntityMachineRefinery(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_REFINERY.get(), pos, state);
        tanks[0] = new FluidTankHBM(Fluids.HOTOIL.get(), 64_000);
        tanks[1] = new FluidTankHBM(Fluids.HEAVYOIL.get(), 24_000);
        tanks[2] = new FluidTankHBM(Fluids.NAPHTHA.get(), 24_000);
        tanks[3] = new FluidTankHBM(Fluids.LIGHTOIL.get(), 24_000);
        tanks[4] = new FluidTankHBM(Fluids.PETROLEUM.get(), 24_000);
    }

    public ItemStackHandler getItemHandler() {
        return inventory;
    }

    public void tick() {
        if (level == null) return;

        if (level.isClientSide) {
            if (this.isOn) audioTime = 20;

            if (audioTime > 0) {
                audioTime--;
                if (audio == null) {
                    audio = createAudioLoop();
                    audio.startSound();
                } else if (!audio.isPlaying()) {
                    audio = rebootAudio(audio);
                }
                audio.updateVolume(getVolume(1F));
                audio.keepAlive();
            } else {
                if (audio != null) {
                    audio.stopSound();
                    audio = null;
                }
            }
            return;
        }

        tanks[0].setType(12, 12, slots(), inventory);
        tanks[0].loadTank(1, 2, slots(), inventory);

        tanks[1].unloadTank(3, 4, slots(), inventory);
        tanks[2].unloadTank(5, 6, slots(), inventory);
        tanks[3].unloadTank(7, 8, slots(), inventory);
        tanks[4].unloadTank(9, 10, slots(), inventory);

        power = Library.chargeTEFromItems(inventory, 0, power, MAX_POWER);

        RefineryRecipes.RefineryRecipe recipe = RefineryRecipes.getRefinery(tanks[0].getTankType());
        if (recipe == null) {
            for (int i = 1; i < 5; i++) tanks[i].setType(Fluids.NONE.get());
            isOn = false;
        } else {
            FluidStackHBM[] outputs = recipe.outputs();
            for (int i = 0; i < outputs.length; i++) tanks[i + 1].setType(outputs[i].type);

            if (power >= POWER_PER_OP && tanks[0].getFill() >= INPUT_PER_OP && hasSpace(outputs)) {
                power -= POWER_PER_OP;
                tanks[0].setFill(tanks[0].getFill() - INPUT_PER_OP);
                for (int i = 0; i < outputs.length; i++) {
                    tanks[i + 1].setFill(tanks[i + 1].getFill() + outputs[i].fill);
                }
                solidProgress++;
                if (solidProgress >= SOLID_LIMIT) {
                    solidProgress -= SOLID_LIMIT;
                    addSolid(recipe.solid());
                }
                isOn = true;
                setChanged();
            } else {
                isOn = false;
            }
        }

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos pos = worldPosition.relative(dir);
            trySubscribe(level, pos, dir);
            trySubscribe(tanks[0].getTankType(), level, pos, dir);
            for (int i = 1; i < 5; i++) sendFluid(tanks[i], level, pos, dir);
        }
        // Порты на углах корпуса: снаружи труба стоит у extra-заглушки, прокси
        // пробрасывает её к ядру. Без этого все четыре соседа ядра — заглушки.
        for (Library.PosDir port : getPortConnections()) {
            trySubscribe(level, port.pos(), port.dir());
            trySubscribe(tanks[0].getTankType(), level, port.pos(), port.dir());
            for (int i = 1; i < 5; i++) sendFluid(tanks[i], level, port.pos(), port.dir());
        }

        networkPackNT(50);
    }

    private ItemStack[]  slots() {
        ItemStack[] allSlots = new ItemStack[inventory.getSlots()];
        for (int i = 0; i < allSlots.length; i++) {
            allSlots[i] = inventory.getStackInSlot(i);
        }

        return allSlots;
    }

    public AudioWrapper createAudioLoop() {
        return SoundHelper.createLoopedSound(ModSounds.BLOCK_BOILER.get(), worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), 0.25F, 15F, 1.0F, 20);
    }

    @Override
    public void onChunkUnloaded() {
        if (audio != null) {
            audio.stopSound();
            audio = null;
        }
        super.onChunkUnloaded();
    }

    @Override
    public void setRemoved() {
        if (audio != null) {
            audio.stopSound();
            audio = null;
        }
        super.setRemoved();
    }

    private boolean hasSpace(FluidStackHBM[] outputs) {
        for (int i = 0; i < outputs.length; i++) {
            if (tanks[i + 1].getFill() + outputs[i].fill > tanks[i + 1].getMaxFill()) return false;
        }
        return true;
    }

    private void addSolid(ItemStack solid) {
        if (solid.isEmpty()) return;
        ItemStack slot = inventory.getStackInSlot(11);
        if (slot.isEmpty()) {
            inventory.setStackInSlot(11, solid.copy());
        } else if (slot.is(solid.getItem()) && slot.getCount() + solid.getCount() <= slot.getMaxStackSize()) {
            slot.grow(solid.getCount());
            inventory.setStackInSlot(11, slot);
        }
    }

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
        buf.writeInt(solidProgress);
        buf.writeBoolean(isOn);
        for (FluidTankHBM tank : tanks) tank.serialize(buf);
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        solidProgress = buf.readInt();
        isOn = buf.readBoolean();
        for (FluidTankHBM tank : tanks) tank.deserialize(buf);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("power", power);
        tag.putInt("solidProgress", solidProgress);
        for (int i = 0; i < tanks.length; i++) tanks[i].writeToNBT(tag, "t" + i);
        tag.put("inventory", inventory.serializeNBT());
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        power = tag.getLong("power");
        solidProgress = tag.getInt("solidProgress");
        for (int i = 0; i < tanks.length; i++) tanks[i].readFromNBT(tag, "t" + i);
        if (tag.contains("inventory")) inventory.deserializeNBT(tag.getCompound("inventory"));
    }

    /**
     * Перенос питания и пяти танков в предмет при разборке — как в эталоне
     * ({@code IPersistentNBT.getDrops}). Содержимое слотов сюда не входит: оно
     * выпадает отдельными стаками.
     */
    @Override
    public void writeNBT(@NotNull CompoundTag nbt) {
        boolean empty = power == 0;
        for (FluidTankHBM tank : tanks) if (tank.getFill() > 0) empty = false;
        if (empty) return;

        CompoundTag data = new CompoundTag();
        data.putLong("power", power);
        for (int i = 0; i < tanks.length; i++) tanks[i].writeToNBT(data, "t" + i);
        nbt.put(NBT_PERSISTENT_KEY, data);
    }

    @Override
    public void readNBT(@NotNull CompoundTag nbt) {
        // Посторонний тег (имя, зачарования) не должен обнулять танки.
        if (!nbt.contains(NBT_PERSISTENT_KEY, net.minecraft.nbt.Tag.TAG_COMPOUND)) return;
        CompoundTag data = nbt.getCompound(NBT_PERSISTENT_KEY);
        setPower(data.getLong("power"));

        // Item NBT is not trusted. A refinery output must match the recipe for
        // the restored input. Otherwise a renamed/edited item could replant
        // arbitrary fluids into the product tanks and silently lose them when
        // the next tick corrects the output types.
        RefineryRecipes.RefineryRecipe recipe = RefineryRecipes.getRefinery(tanks[0].getTankType());
        if (data.contains("t0_type", net.minecraft.nbt.Tag.TAG_STRING)) {
            FluidTypeHBM inputType = Fluids.fromName(data.getString("t0_type"));
            RefineryRecipes.RefineryRecipe itemRecipe = RefineryRecipes.getRefinery(inputType);
            if (itemRecipe != null) {
                int inputCapacity = tanks[0].getMaxFill();
                tanks[0].readFromNBT(data, "t0");
                tanks[0].changeTankSize(inputCapacity);
                recipe = itemRecipe;
            }
        }

        if (recipe == null) return;
        FluidStackHBM[] products = recipe.outputs();
        for (int i = 1; i < tanks.length; i++) {
            FluidTypeHBM expected = products[i - 1].type;
            tanks[i].setType(expected);
            String key = "t" + i + "_type";
            if (!data.contains(key, net.minecraft.nbt.Tag.TAG_STRING)) continue;
            if (Fluids.fromName(data.getString(key)) != expected) continue;
            int capacity = tanks[i].getMaxFill();
            tanks[i].readFromNBT(data, "t" + i);
            tanks[i].changeTankSize(capacity);
        }
    }

    @Override
    public long getPower() {
        return power;
    }

    public long getPowerScaled(long i) {
        return (power * i) / MAX_POWER;
    }

    @Override
    public void setPower(long power) {
        this.power = Math.min(Math.max(0, power), MAX_POWER);
    }

    @Override
    public long getMaxPower() {
        return MAX_POWER;
    }

    @Override
    public FluidTankHBM[] getReceivingTanks() {
        return new FluidTankHBM[]{tanks[0]};
    }

    @Override
    public FluidTankHBM[] getSendingTanks() {
        return new FluidTankHBM[]{tanks[1], tanks[2], tanks[3], tanks[4]};
    }

    @Override
    public FluidTankHBM[] getAllTanks() {
        return tanks;
    }

    @Override
    public boolean canConnect(FluidTypeHBM type, Direction dir) {
        if (dir == null) return false;
        for (FluidTankHBM tank : tanks) {
            if (tank.getTankType() == type) return true;
        }
        return false;
    }

    @Override
    public net.minecraft.network.chat.@NotNull Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("container.refinery");
    }

    @Override
    public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int windowId,
                                                                         @NotNull net.minecraft.world.entity.player.Inventory inventory,
                                                                         @NotNull net.minecraft.world.entity.player.Player player) {
        return new com.hbm.inventory.container.ContainerMachineRefinery(windowId, inventory, this);
    }
}
