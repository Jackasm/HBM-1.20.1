package com.hbm.tileentity.machine.oil;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.container.ContainerMachineOilWell;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class TileEntityMachineFrackingTower extends TileEntityOilDrillBase implements com.hbm.tileentity.IConfigurableMachine {
    protected static int maxPower = 5000000;
    protected static int consumption = 5000;
    protected static int solutionRequired = 10;
    protected static int delay = 20;
    protected static int oilPerDeposit = 1000;
    protected static int gasPerDepositMin = 100;
    protected static int gasPerDepositMax = 500;
    protected static double drainChance = 0.02D;
    protected static int oilPerBedrockDeposit = 100;
    protected static int gasPerBedrockDepositMin = 10;
    protected static int gasPerBedrockDepositMax = 50;
    protected static int destructionRange = 75;

    public TileEntityMachineFrackingTower(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_FRACKING_TOWER.get(), pos, state, 3);
        tanks[2] = new FluidTankHBM(Fluids.FRACKSOL.get(), 64_000);
    }

    @Override public long getMaxPower() { return maxPower; }
    @Override public int getPowerReq() { return consumption; }
    @Override public int getDelay() { return delay; }
    @Override public int getDrillDepth() { return 0; }
    @Override public boolean canPump() {
        boolean available = tanks[2].getFill() >= solutionRequired;
        if (!available) indicator = 3;
        return available;
    }

    @Override public boolean canSuckBlock(BlockState state) {
        return super.canSuckBlock(state) || state.is(ModBlocks.ORE_BEDROCK_OIL.get());
    }

    @Override protected void doSuck(BlockPos pos) {
        super.doSuck(pos);
        if (level.getBlockState(pos).is(ModBlocks.ORE_BEDROCK_OIL.get()))
            onSuck(pos.getX(), pos.getY(), pos.getZ());
    }

    @Override public void onSuck(int x, int y, int z) {
        if (level == null || level.isClientSide || !canPump()) return;
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        int oil, gas;
        if (state.is(ModBlocks.ORE_OIL.get())) {
            oil = oilPerDeposit;
            gas = gasPerDepositMin + level.random.nextInt(gasPerDepositMax - gasPerDepositMin + 1);
            if (level.random.nextDouble() < drainChance)
                level.setBlock(pos, ModBlocks.ORE_OIL_EMPTY.get().defaultBlockState(), 3);
        } else if (state.is(ModBlocks.ORE_BEDROCK_OIL.get())) {
            oil = oilPerBedrockDeposit;
            gas = gasPerBedrockDepositMin + level.random.nextInt(gasPerBedrockDepositMax - gasPerBedrockDepositMin + 1);
        } else return;
        tanks[0].setFill(Math.min(tanks[0].getMaxFill(), tanks[0].getFill() + oil));
        tanks[1].setFill(Math.min(tanks[1].getMaxFill(), tanks[1].getFill() + gas));
        tanks[2].setFill(tanks[2].getFill() - solutionRequired);
        com.hbm.world.feature.OilSpot.generateOilSpot(level, worldPosition.getX(), worldPosition.getZ(), destructionRange, 10);
        setChanged();
    }

    @Override public FluidTankHBM[] getReceivingTanks() {
        return new FluidTankHBM[]{tanks[2]};
    }

    @Override public boolean canConnect(FluidTypeHBM type, Direction dir) {
        return super.canConnect(type, dir) || (dir != null && type == Fluids.FRACKSOL.get());
    }

    @Override public void writeNBT(@NotNull CompoundTag nbt) {
        super.writeNBT(nbt);
        if (power == 0 && tanks[0].getFill() == 0 && tanks[1].getFill() == 0 && tanks[2].getFill() == 0) return;
        CompoundTag data = nbt.getCompound(NBT_PERSISTENT_KEY);
        data.putLong("power", power);
        for (int i = 0; i < tanks.length; i++) tanks[i].writeToNBT(data, "t" + i);
        nbt.put(NBT_PERSISTENT_KEY, data);
    }

    @Override public void readNBT(@NotNull CompoundTag nbt) {
        super.readNBT(nbt);
        CompoundTag data = nbt.getCompound(NBT_PERSISTENT_KEY);
        if (data.contains("t2_type", net.minecraft.nbt.Tag.TAG_STRING)) {
            tanks[2].readFromNBT(data, "t2");
            tanks[2].changeTankSize(64_000);
            if (tanks[2].getTankType() != Fluids.FRACKSOL.get()) tanks[2].setType(Fluids.FRACKSOL.get());
        }
    }

    @Override public @NotNull Component getDisplayName() {
        return Component.translatable("container.frackingTower");
    }

    @Override public AbstractContainerMenu createMenu(int id, @NotNull Inventory inventory, @NotNull Player player) {
        return new ContainerMachineOilWell(id, inventory, this);
    }
    @Override
    public void provideInfo(com.hbm.items.machine.ItemMachineUpgrade.UpgradeType type, int level,
                            java.util.List<Component> info, boolean extendedInfo) {
        info.add(com.hbm.tileentity.IUpgradeInfoProvider.getStandardLabel(ModBlocks.MACHINE_FRACKING_TOWER.get()));
        switch (type) {
            case SPEED -> {
                info.add(Component.translatable(KEY_DELAY, "-" + level * 25 + "%").withStyle(net.minecraft.ChatFormatting.GREEN));
                info.add(Component.translatable(KEY_CONSUMPTION, "+" + level * 25 + "%").withStyle(net.minecraft.ChatFormatting.RED));
            }
            case POWER -> {
                info.add(Component.translatable(KEY_CONSUMPTION, "-" + level * 25 + "%").withStyle(net.minecraft.ChatFormatting.GREEN));
                info.add(Component.translatable(KEY_DELAY, "+" + level * 10 + "%").withStyle(net.minecraft.ChatFormatting.RED));
            }
            case AFTERBURN -> info.add(Component.translatable(KEY_BURN, level * 10, level * 50).withStyle(net.minecraft.ChatFormatting.GREEN));
            case OVERDRIVE -> info.add(Component.literal("YES").withStyle((System.currentTimeMillis() / 500L) % 2 == 0
                    ? net.minecraft.ChatFormatting.RED : net.minecraft.ChatFormatting.DARK_GRAY));
            default -> { }
        }
    }

    @Override public String getConfigName() { return "frackingtower"; }
    @Override public void readIfPresent(com.google.gson.JsonObject obj) {
        maxPower = com.hbm.tileentity.IConfigurableMachine.grab(obj, "I:powerCap", maxPower);
        consumption = com.hbm.tileentity.IConfigurableMachine.grab(obj, "I:consumption", consumption);
        solutionRequired = com.hbm.tileentity.IConfigurableMachine.grab(obj, "I:solutionRequired", solutionRequired);
        delay = com.hbm.tileentity.IConfigurableMachine.grab(obj, "I:delay", delay);
        oilPerDeposit = com.hbm.tileentity.IConfigurableMachine.grab(obj, "I:oilPerDeposit", oilPerDeposit);
        gasPerDepositMin = com.hbm.tileentity.IConfigurableMachine.grab(obj, "I:gasPerDepositMin", gasPerDepositMin);
        gasPerDepositMax = com.hbm.tileentity.IConfigurableMachine.grab(obj, "I:gasPerDepositMax", gasPerDepositMax);
        drainChance = com.hbm.tileentity.IConfigurableMachine.grab(obj, "D:drainChance", drainChance);
        oilPerBedrockDeposit = com.hbm.tileentity.IConfigurableMachine.grab(obj, "I:oilPerBedrockDeposit", oilPerBedrockDeposit);
        gasPerBedrockDepositMin = com.hbm.tileentity.IConfigurableMachine.grab(obj, "I:gasPerBedrockDepositMin", gasPerBedrockDepositMin);
        gasPerBedrockDepositMax = com.hbm.tileentity.IConfigurableMachine.grab(obj, "I:gasPerBedrockDepositMax", gasPerBedrockDepositMax);
        destructionRange = com.hbm.tileentity.IConfigurableMachine.grab(obj, "I:destructionRange", destructionRange);
    }
    @Override public void writeConfig(com.google.gson.stream.JsonWriter writer) throws java.io.IOException {
        writer.name("I:powerCap").value(maxPower);
        writer.name("I:consumption").value(consumption);
        writer.name("I:solutionRequired").value(solutionRequired);
        writer.name("I:delay").value(delay);
        writer.name("I:oilPerDeposit").value(oilPerDeposit);
        writer.name("I:gasPerDepositMin").value(gasPerDepositMin);
        writer.name("I:gasPerDepositMax").value(gasPerDepositMax);
        writer.name("D:drainChance").value(drainChance);
        writer.name("I:oilPerBedrockDeposit").value(oilPerBedrockDeposit);
        writer.name("I:gasPerBedrockDepositMin").value(gasPerBedrockDepositMin);
        writer.name("I:gasPerBedrockDepositMax").value(gasPerBedrockDepositMax);
        writer.name("I:destructionRange").value(destructionRange);
    }

    public static Production production(boolean bedrock) {
        return bedrock ? new Production(oilPerBedrockDeposit, gasPerBedrockDepositMin, gasPerBedrockDepositMax, solutionRequired)
                : new Production(oilPerDeposit, gasPerDepositMin, gasPerDepositMax, solutionRequired);
    }
}
