package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.recipes.ExposureChamberRecipes;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.items.ItemStackHandler;

public class TileEntityMachineExposureChamber extends TileEntityMachineBase implements IEnergyReceiver, com.hbm.tileentity.IUpgradeInfoProvider, net.minecraft.world.WorldlyContainer, net.minecraft.world.MenuProvider {
    public static final long maxPower = 1_000_000;
    public static final int processTimeBase = 200, consumptionBase = 10_000, maxParticles = 8;
    public long power;
    public int progress, processTime = processTimeBase, consumption = consumptionBase, savedParticles;
    public boolean isOn;
    public float rotation, prevRotation;
    private ItemStack particle = ItemStack.EMPTY;
    public final UpgradeManagerNT upgradeManager = new UpgradeManagerNT(this);
    public final ItemStackHandler inventory = new ItemStackHandler(8) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return validInput(slot, stack); }
    };

    public TileEntityMachineExposureChamber(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_EXPOSURE_CHAMBER.get(), pos, state);
    }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) {
            prevRotation = rotation;
            if (isOn) {
                rotation += 10;
                if (rotation >= 720) { rotation -= 720; prevRotation -= 720; }
            }
            return;
        }
        if (getBlockState().getBlock() instanceof BlockDummyable block)
            for (var port : block.getPortConnections(worldPosition, getBlockState().getValue(BlockDummyable.FACING)))
                trySubscribe(level, port);
        isOn = false;
        power = Library.chargeTEFromItems(inventory, 5, power, maxPower);
        upgradeManager.checkSlots(this, inventory, 6, 7);
        int speed = upgradeManager.getLevel(UpgradeType.SPEED);
        int efficiency = upgradeManager.getLevel(UpgradeType.POWER);
        int overdrive = upgradeManager.getLevel(UpgradeType.OVERDRIVE);
        processTime = (processTimeBase - processTimeBase / 4 * speed) * (efficiency / 2 + 1) / (overdrive + 1);
        consumption = consumptionBase * (speed / 2 + 1) / (efficiency + 1) * (overdrive * 2 + 1);
        ItemStack capsule = inventory.getStackInSlot(0);
        ItemStack ingredient = inventory.getStackInSlot(3);
        if (particle.isEmpty() && savedParticles <= 0 && ExposureChamberRecipes.getRecipe(capsule, ingredient) != null) {
            ItemStack container = capsule.getCraftingRemainingItem();
            if (canStore(2, container)) {
                store(2, container);
                particle = capsule.copyWithCount(1);
                inventory.extractItem(0, 1, false);
                savedParticles = maxParticles;
            }
        }
        var recipe = ExposureChamberRecipes.getRecipe(particle, ingredient);
        if (savedParticles > 0 && power >= consumption && recipe != null && canStore(4, recipe.output())) {
            progress++;
            power -= consumption;
            isOn = true;
            if (progress >= processTime) {
                progress = 0;
                savedParticles--;
                inventory.extractItem(3, 1, false);
                store(4, recipe.output());
            }
        } else progress = 0;
        if (savedParticles <= 0) particle = ItemStack.EMPTY;
        networkPackNT(50);
        setChanged();
    }

    private boolean validInput(int slot, ItemStack stack) {
        if (slot == 5) return stack.getItem() instanceof com.hbm.api.energy.IBatteryItem || stack.is(com.hbm.items.ModItems.BATTERY_CREATIVE.get());
        if (slot == 6 || slot == 7) return stack.getItem() instanceof com.hbm.items.machine.ItemMachineUpgrade upgrade && getValidUpgrades().containsKey(upgrade.type);
        if (slot != 0 && slot != 3) return false;
        if (!inventory.getStackInSlot(slot).isEmpty()) return true;
        ItemStack reference = particle.isEmpty() ? inventory.getStackInSlot(0) : particle;
        ItemStack ingredient = inventory.getStackInSlot(3);
        if (slot == 0 && reference.isEmpty() && !ingredient.isEmpty()) return ExposureChamberRecipes.getRecipe(stack, ingredient) != null;
        if (slot == 3 && !reference.isEmpty()) return ExposureChamberRecipes.getRecipe(reference, stack) != null;
        if (reference.isEmpty() && ingredient.isEmpty())
            for (var recipe : ExposureChamberRecipes.getRecipes())
                if (slot == 0 ? recipe.particle().test(stack) : recipe.ingredient().test(stack)) return true;
        return false;
    }
    @Override public java.util.HashMap<UpgradeType, Integer> getValidUpgrades() {
        var map = new java.util.HashMap<UpgradeType, Integer>();
        map.put(UpgradeType.SPEED, 3);
        map.put(UpgradeType.POWER, 3);
        map.put(UpgradeType.OVERDRIVE, 3);
        return map;
    }
    @Override public boolean canProvideInfo(UpgradeType type, int level, boolean extendedInfo) { return getValidUpgrades().containsKey(type); }
    @Override public void provideInfo(UpgradeType type, int level, java.util.List<net.minecraft.network.chat.Component> info, boolean extendedInfo) {
        info.add(com.hbm.tileentity.IUpgradeInfoProvider.getStandardLabel(getBlockState().getBlock()));
        switch (type) {
            case SPEED -> {
                info.add(net.minecraft.network.chat.Component.translatable(KEY_DELAY, "-" + level * 25 + "%").withStyle(net.minecraft.ChatFormatting.GREEN));
                info.add(net.minecraft.network.chat.Component.translatable(KEY_CONSUMPTION, "+" + level * 50 + "%").withStyle(net.minecraft.ChatFormatting.RED));
            }
            case POWER -> {
                info.add(net.minecraft.network.chat.Component.translatable(KEY_CONSUMPTION, "-" + (100 - 100 / (level + 1)) + "%").withStyle(net.minecraft.ChatFormatting.GREEN));
                info.add(net.minecraft.network.chat.Component.translatable(KEY_DELAY, "+" + level * 50 + "%").withStyle(net.minecraft.ChatFormatting.RED));
            }
            case OVERDRIVE -> info.add(net.minecraft.network.chat.Component.literal("YES").withStyle(net.minecraft.ChatFormatting.RED));
            default -> {}
        }
    }
    @Override public int[] getSlotsForFace(net.minecraft.core.Direction side) { return new int[]{0,2,3,4}; }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, net.minecraft.core.Direction side) { return (slot == 0 || slot == 3) && validInput(slot, stack); }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, net.minecraft.core.Direction side) { return slot == 2 || slot == 4; }
    @Override public int getContainerSize() { return 8; }
    @Override public boolean isEmpty() { for(int i=0;i<8;i++) if(!getItem(i).isEmpty()) return false; return true; }
    @Override public ItemStack getItem(int slot) { return inventory.getStackInSlot(slot); }
    @Override public ItemStack removeItem(int slot,int amount) { return inventory.extractItem(slot,amount,false); }
    @Override public ItemStack removeItemNoUpdate(int slot) { ItemStack stack=getItem(slot); inventory.setStackInSlot(slot,ItemStack.EMPTY); return stack; }
    @Override public void setItem(int slot,ItemStack stack) { if(slot != 1) inventory.setStackInSlot(slot,stack); }
    @Override public boolean stillValid(net.minecraft.world.entity.player.Player player) { return isUsableByPlayer(player); }
    @Override public void clearContent() { for(int i=0;i<8;i++) inventory.setStackInSlot(i,ItemStack.EMPTY); }
    @Override public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("container.exposureChamber");
    }
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inv, net.minecraft.world.entity.player.Player player) {
        return new com.hbm.inventory.container.ContainerMachineExposureChamber(id, inv, this);
    }
    private boolean canStore(int slot, ItemStack stack) {
        if (stack.isEmpty()) return true;
        ItemStack current = inventory.getStackInSlot(slot);
        return current.isEmpty() || (ItemStack.isSameItemSameTags(current, stack)
                && current.getCount() + stack.getCount() <= current.getMaxStackSize());
    }
    private void store(int slot, ItemStack stack) {
        if (stack.isEmpty()) return;
        ItemStack current = inventory.getStackInSlot(slot);
        inventory.setStackInSlot(slot, current.isEmpty() ? stack.copy() : current.copyWithCount(current.getCount() + stack.getCount()));
    }
    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return maxPower; }
    @Override public void setPower(long power) { this.power = power; setChanged(); }
    @Override public AABB getRenderBoundingBox() { return new AABB(worldPosition.offset(-8,0,-8), worldPosition.offset(9,5,9)); }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("power", power);
        tag.putInt("progress", progress);
        tag.putInt("savedParticles", savedParticles);
        tag.put("particle", particle.save(new CompoundTag()));
        tag.put("inventory", inventory.serializeNBT());
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        power = tag.getLong("power");
        progress = tag.getInt("progress");
        savedParticles = tag.getInt("savedParticles");
        particle = ItemStack.of(tag.getCompound("particle"));
        inventory.deserializeNBT(tag.getCompound("inventory"));
    }
    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeBoolean(isOn);
        buf.writeInt(progress);
        buf.writeInt(processTime);
        buf.writeInt(consumption);
        buf.writeLong(power);
        buf.writeByte(savedParticles);
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        isOn = buf.readBoolean();
        progress = buf.readInt();
        processTime = buf.readInt();
        consumption = buf.readInt();
        power = buf.readLong();
        savedParticles = buf.readByte();
    }
}
