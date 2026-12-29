package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public class TileEntityMachineMiningLaser extends TileEntityMachineBase implements IEnergyReceiver, com.hbm.api.fluid.IFluidStandardSender, IUpgradeInfoProvider, net.minecraft.world.MenuProvider, net.minecraft.world.WorldlyContainer {
    public final UpgradeManagerNT upgradeManager = new UpgradeManagerNT(this);
    @Override public FluidTankHBM[] getSendingTanks() { return new FluidTankHBM[]{tank}; }
    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{tank}; }
    @Override public boolean canConnect(com.hbm.inventory.fluid.FluidTypeHBM type, Direction side) { return type == tank.getTankType() && side != null && side.getAxis().isHorizontal(); }
    public static final long MAX_POWER = 100_000_000L;
    public static final int CONSUMPTION = 10_000;
    public final FluidTankHBM tank = new FluidTankHBM(Fluids.OIL.get(), 64_000);
    public final ItemStackHandler inventory = new ItemStackHandler(30) {
        @Override protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide && slot >= 1 && slot <= 8
                    && getStackInSlot(slot).getItem() instanceof com.hbm.items.machine.ItemMachineUpgrade)
                level.playSound(null, worldPosition.getX()+.5, worldPosition.getY()+1.5, worldPosition.getZ()+.5,
                        com.hbm.sound.ModSounds.UPGRADE_PLUG.get(), net.minecraft.sounds.SoundSource.BLOCKS, 1F, 1F);
        }
    };
    public long power;
    public boolean isOn, beam, redstonePowered;
    public BlockPos target = BlockPos.ZERO, lastTarget = BlockPos.ZERO;
    public double breakProgress;
    private double clientBreakProgress;

    public TileEntityMachineMiningLaser(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_MINING_LASER.get(), pos, state);
        target = lastTarget = pos.below(2);
    }

    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return MAX_POWER; }
    @Override public void setPower(long value) {
        power = Math.max(0, Math.min(MAX_POWER, value));
        setChanged();
    }

    public void tick() {
        if (level == null || level.isClientSide) return;
        for (Library.PosDir port : getPortConnections())
            if (port.dir() == Direction.UP) trySubscribe(level, port);
        power = Library.chargeTEFromItems(inventory, 0, power, MAX_POWER);
        lastTarget = target;
        redstonePowered = false;
        for (Direction side : Direction.Plane.HORIZONTAL)
            redstonePowered |= level.hasNeighborSignal(worldPosition.relative(side));
        upgradeManager.checkSlots(this, inventory, 1, 8);
        int speed = 1 + upgradeManager.getLevel(UpgradeType.SPEED);
        int cycles = 1 + upgradeManager.getLevel(UpgradeType.OVERDRIVE);
        int consumption = CONSUMPTION - CONSUMPTION * upgradeManager.getLevel(UpgradeType.POWER) / 16
                + CONSUMPTION * upgradeManager.getLevel(UpgradeType.SPEED) / 16;
        if (isOn && !redstonePowered) {
            for (int cycle = 0; cycle < cycles; cycle++) {
            if (power < consumption) { beam = false; break; }
            power -= consumption;
            if (target.getY() < level.getMinBuildHeight() || target.equals(BlockPos.ZERO))
                target = worldPosition.below(2);
            BlockPos previous = target;
            scan(1 + 2 * upgradeManager.getLevel(UpgradeType.EFFECT));
            if (!previous.equals(target)) {
                level.destroyBlockProgress(worldPosition.hashCode(), previous, -1);
                breakProgress = 0;
            }
            if (level.hasChunkAt(target) && level.getBlockState(target).getBlock() instanceof net.minecraft.world.level.block.LiquidBlock) {
                level.removeBlock(target, false);
                buildDam();
                continue;
            }
            if (beam && canBreak(target)) {
                float hardness = level.getBlockState(target).getDestroySpeed(level, target);
                breakProgress += hardness == 0 ? 1 : speed / (hardness * 15D);
                clientBreakProgress = Math.min(breakProgress, 1D);
                if (breakProgress >= 1) {
                    level.destroyBlockProgress(worldPosition.hashCode(), target, -1);
                    breakBlock(upgradeManager.getLevel(UpgradeType.FORTUNE));
                    collectDrops();
                    buildDam();
                    breakProgress = 0;
                } else {
                    level.destroyBlockProgress(worldPosition.hashCode(), target, (int)(breakProgress * 10));
                }
            }
            }
        } else {
            beam = false;
            if (!isOn || redstonePowered) target = worldPosition.below(2);
        }
        for (Library.PosDir port : getPortConnections()) {
            if (port.dir().getAxis().isHorizontal()) {
                tryProvide(tank, level, port.pos(), port.dir());
                exportItems(port.pos(), port.dir().getOpposite());
            }
        }
        networkPackNT(250);
        setChanged();
    }

    @Override public AABB getRenderBoundingBox() { return net.minecraftforge.common.extensions.IForgeBlockEntity.INFINITE_EXTENT_AABB; }

    public int getRange() {
        int range = 1;
        for (int i = 1; i <= 8; i++) {
            if (inventory.getStackInSlot(i).getItem() instanceof com.hbm.items.machine.ItemMachineUpgrade upgrade
                    && upgrade.type == UpgradeType.EFFECT) range += 2 * upgrade.tier;
        }
        return Math.min(25, range);
    }

    @Override public java.util.HashMap<UpgradeType, Integer> getValidUpgrades() {
        var upgrades = new java.util.HashMap<UpgradeType, Integer>();
        upgrades.put(UpgradeType.SPEED, 12);
        upgrades.put(UpgradeType.POWER, 12);
        upgrades.put(UpgradeType.EFFECT, 12);
        upgrades.put(UpgradeType.FORTUNE, 3);
        upgrades.put(UpgradeType.OVERDRIVE, 9);
        return upgrades;
    }

    @Override public boolean canProvideInfo(UpgradeType type, int level, boolean extendedInfo) {
        return getValidUpgrades().containsKey(type);
    }

    @Override public void provideInfo(UpgradeType type, int level, java.util.List<net.minecraft.network.chat.Component> info, boolean extendedInfo) {
        info.add(IUpgradeInfoProvider.getStandardLabel(getBlockState().getBlock()));
        switch (type) {
            case SPEED -> {
                info.add(net.minecraft.network.chat.Component.translatable(KEY_DELAY, "-" + (100 - 100 / (level + 1)) + "%").withStyle(net.minecraft.ChatFormatting.GREEN));
                info.add(net.minecraft.network.chat.Component.translatable(KEY_CONSUMPTION, "+" + (100 * level / 16) + "%").withStyle(net.minecraft.ChatFormatting.RED));
            }
            case POWER -> info.add(net.minecraft.network.chat.Component.translatable(KEY_CONSUMPTION, "-" + (100 * level / 16) + "%").withStyle(net.minecraft.ChatFormatting.GREEN));
            case EFFECT -> info.add(net.minecraft.network.chat.Component.translatable(KEY_RANGE, "+" + (2 * level) + "m").withStyle(net.minecraft.ChatFormatting.GREEN));
            case FORTUNE -> info.add(net.minecraft.network.chat.Component.translatable(KEY_FORTUNE, "+" + level).withStyle(net.minecraft.ChatFormatting.GREEN));
            case OVERDRIVE -> info.add(net.minecraft.network.chat.Component.literal("YES").withStyle(net.minecraft.ChatFormatting.RED));
            default -> {}
        }
    }

    private boolean canBreak(BlockPos pos) {
        if (!level.hasChunkAt(pos) || level.isOutsideBuildHeight(pos)) return false;
        BlockState state = level.getBlockState(pos);
        return !state.isAir() && !state.is(Blocks.BEDROCK)
                && !(state.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock)
                && !(state.getBlock() instanceof com.hbm.blocks.gas.BlockGasBase) && state.getDestroySpeed(level, pos) >= 0;
    }

    private void scan(int range) {
        for (int x = -range; x <= range; x++) for (int z = -range; z <= range; z++) {
            BlockPos pos = new BlockPos(worldPosition.getX()+x, target.getY(), worldPosition.getZ()+z);
            if (canBreak(pos)) { target = pos; beam = true; return; }
        }
        beam = false;
        target = target.below();
    }

    @Override public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("block.hbm.machines.machine_mining_laser");
    }
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inv, net.minecraft.world.entity.player.Player player) {
        return new com.hbm.inventory.container.ContainerMiningLaser(id, inv, this);
    }
    @Override public int[] getSlotsForFace(Direction side) { return java.util.stream.IntStream.range(9, 30).toArray(); }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) { return false; }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) { return slot >= 9 && slot < 30; }
    @Override public int getContainerSize() { return 30; }
    @Override public boolean isEmpty() { for (int i=0;i<30;i++) if (!getItem(i).isEmpty()) return false; return true; }
    @Override public ItemStack getItem(int slot) { return inventory.getStackInSlot(slot); }
    @Override public ItemStack removeItem(int slot, int amount) { return inventory.extractItem(slot, amount, false); }
    @Override public ItemStack removeItemNoUpdate(int slot) { ItemStack stack=getItem(slot); inventory.setStackInSlot(slot, ItemStack.EMPTY); return stack; }
    @Override public void setItem(int slot, ItemStack stack) { inventory.setStackInSlot(slot, stack); }
    @Override public boolean stillValid(net.minecraft.world.entity.player.Player player) { return isUsableByPlayer(player); }
    @Override public void clearContent() { for(int i=0;i<30;i++) inventory.setStackInSlot(i, ItemStack.EMPTY); }

    private boolean hasUpgrade(net.minecraft.world.item.Item item) {
        for (int i = 1; i <= 8; i++) if (inventory.getStackInSlot(i).is(item)) return true;
        return false;
    }

    private void breakBlock(int fortune) {
        if (!(level instanceof net.minecraft.server.level.ServerLevel server)) return;
        BlockState state = level.getBlockState(target);
        ItemStack input = new ItemStack(state.getBlock());
        var drops = new java.util.ArrayList<ItemStack>();
        for (ProcessingMode mode : ProcessingMode.values()) {
            if (hasUpgrade(mode.upgrade().getItem())) {
                drops.addAll(mode.outputs(input, level));
                break;
            }
        }
        if (drops.isEmpty()) {
            ItemStack tool = new ItemStack(net.minecraft.world.item.Items.NETHERITE_PICKAXE);
            if (fortune > 0) tool.enchant(net.minecraft.world.item.enchantment.Enchantments.BLOCK_FORTUNE, fortune);
            drops.addAll(net.minecraft.world.level.block.Block.getDrops(state, server, target,
                    level.getBlockEntity(target), null, tool));
        }
        level.destroyBlock(target, false);
        for (ItemStack stack : drops) if (!stack.isEmpty())
            level.addFreshEntity(new ItemEntity(level, target.getX()+0.5, target.getY()+0.5, target.getZ()+0.5, stack));
        if (hasUpgrade(com.hbm.items.ModItems.UPGRADE_SCREM.get()))
            level.playSound(null, target, com.hbm.sound.ModSounds.MINING_LASER_SCREM.get(),
                    net.minecraft.sounds.SoundSource.BLOCKS, 2000F, 1F);
    }

    public enum ProcessingMode {
        CRYSTALLIZER(() -> com.hbm.items.ModItems.UPGRADE_CRYSTALLIZER.get()),
        CENTRIFUGE(() -> com.hbm.items.ModItems.UPGRADE_CENTRIFUGE.get()),
        SHREDDER(() -> com.hbm.items.ModItems.UPGRADE_SHREDDER.get()),
        SMELTER(() -> com.hbm.items.ModItems.UPGRADE_SMELTER.get());

        private final java.util.function.Supplier<net.minecraft.world.item.Item> upgrade;

        ProcessingMode(java.util.function.Supplier<net.minecraft.world.item.Item> upgrade) {
            this.upgrade = upgrade;
        }

        public ItemStack upgrade() {
            return new ItemStack(upgrade.get());
        }

        public java.util.List<ItemStack> outputs(ItemStack input, net.minecraft.world.level.Level level) {
            return switch (this) {
                case CRYSTALLIZER -> {
                    var recipe = com.hbm.inventory.recipes.CrystallizerRecipes.getOutput(input, Fluids.PEROXIDE.get());
                    if (recipe == null) recipe = com.hbm.inventory.recipes.CrystallizerRecipes.getOutput(input, Fluids.SULFURIC_ACID.get());
                    yield recipe == null ? java.util.List.of() : java.util.List.of(recipe.output.copy());
                }
                case CENTRIFUGE -> {
                    var result = com.hbm.inventory.recipes.CentrifugeRecipes.getOutput(input);
                    yield result == null ? java.util.List.of() : java.util.Arrays.stream(result)
                            .filter(stack -> stack != null && !stack.isEmpty()).map(ItemStack::copy).toList();
                }
                case SHREDDER -> {
                    var result = com.hbm.inventory.recipes.ShredderRecipes.getShredderResult(input);
                    yield result == null || result.isEmpty() || result.is(com.hbm.items.ModItems.SCRAP.get())
                            ? java.util.List.of() : java.util.List.of(result.copy());
                }
                case SMELTER -> level == null ? java.util.List.of() : level.getRecipeManager()
                        .getRecipeFor(net.minecraft.world.item.crafting.RecipeType.SMELTING,
                                new net.minecraft.world.SimpleContainer(input), level)
                        .map(recipe -> java.util.List.of(recipe.getResultItem(level.registryAccess()).copy()))
                        .orElseGet(java.util.List::of);
            };
        }
    }

    private boolean isWaste(ItemStack stack) {
        var item = stack.getItem();
        return item == Blocks.DIRT.asItem() || item == Blocks.STONE.asItem()
                || item == Blocks.COBBLESTONE.asItem() || item == Blocks.SAND.asItem()
                || item == Blocks.SANDSTONE.asItem() || item == Blocks.GRAVEL.asItem()
                || item == com.hbm.items.ModItems.BASALT.get() || item == com.hbm.items.ModItems.STONE_GNEISS.get()
                || item == net.minecraft.world.item.Items.FLINT || item == net.minecraft.world.item.Items.SNOWBALL
                || item == net.minecraft.world.item.Items.WHEAT_SEEDS;
    }

    private void collectDrops() {
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, new AABB(Vec3.atCenterOf(target), Vec3.atCenterOf(target)).inflate(3, 1, 3))) {
            ItemStack remaining = entity.getItem().copy();
            if (hasUpgrade(com.hbm.items.ModItems.UPGRADE_NULLIFIER.get()) && isWaste(remaining)) {
                entity.discard();
                continue;
            }
            if (remaining.is(com.hbm.items.ModItems.ORE_OIL.get())) {
                tank.setFill(Math.min(tank.getMaxFill(), tank.getFill() + 500));
                entity.discard();
                continue;
            }
            for (int slot = 9; slot < 30 && !remaining.isEmpty(); slot++)
                remaining = inventory.insertItem(slot, remaining, false);
            if (remaining.isEmpty()) entity.discard();
            else entity.setItem(remaining);
        }
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(Vec3.atCenterOf(target), Vec3.atCenterOf(target)).inflate(1)))
            entity.setSecondsOnFire(5);
    }

    private void buildDam() {
        for (Direction side : Direction.values()) {
            BlockPos pos = target.relative(side);
            if (level.hasChunkAt(pos) && level.getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.LiquidBlock)
                level.setBlockAndUpdate(pos, com.hbm.blocks.ModBlocks.BARRICADE.get().defaultBlockState());
        }
    }

    private void exportItems(BlockPos pos, Direction side) {
        if (!level.hasChunkAt(pos)) return;
        var block = level.getBlockState(pos).getBlock();
        if (block != Blocks.CHEST && block != Blocks.TRAPPED_CHEST && block != Blocks.HOPPER
                && block != com.hbm.blocks.ModBlocks.CRATE_IRON.get()
                && block != com.hbm.blocks.ModBlocks.CRATE_STEEL.get()
                && block != com.hbm.blocks.ModBlocks.CRATE_DESH.get()
                && block != com.hbm.blocks.ModBlocks.SAFE.get()) return;
        var tile = level.getBlockEntity(pos);
        if (tile == null) return;
        tile.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER, side).ifPresent(handler -> {
            for (int i = 9; i < 30; i++) {
                ItemStack stack = inventory.getStackInSlot(i);
                if (stack.isEmpty()) continue;
                ItemStack remaining = net.minecraftforge.items.ItemHandlerHelper.insertItemStacked(handler, stack.copy(), false);
                if (remaining.getCount() < stack.getCount()) {
                    inventory.setStackInSlot(i, remaining);
                    return;
                }
            }
        });
    }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("power", power);
        tag.putBoolean("isOn", isOn);
        tag.put("inventory", inventory.serializeNBT());
        tank.writeToNBT(tag, "oil");
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        power = Math.max(0, Math.min(MAX_POWER, tag.getLong("power")));
        isOn = tag.getBoolean("isOn");
        inventory.deserializeNBT(tag.getCompound("inventory"));
        if (tag.contains("oil_type")) tank.readFromNBT(tag, "oil");
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
        buf.writeLong(lastTarget.asLong());
        buf.writeLong(target.asLong());
        buf.writeBoolean(beam);
        buf.writeBoolean(isOn);
        buf.writeDouble(clientBreakProgress);
        tank.serialize(buf);
        buf.writeBoolean(redstonePowered);
    }

    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        lastTarget = BlockPos.of(buf.readLong());
        target = BlockPos.of(buf.readLong());
        beam = buf.readBoolean();
        isOn = buf.readBoolean();
        breakProgress = buf.readDouble();
        tank.deserialize(buf);
        redstonePowered = buf.readBoolean();
    }
}
