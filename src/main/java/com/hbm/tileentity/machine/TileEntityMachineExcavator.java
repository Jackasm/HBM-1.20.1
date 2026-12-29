package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.fluid.IFluidStandardReceiver;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.interfaces.IControlReceiver;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fluids.capability.IFluidHandler;
import com.hbm.inventory.container.ContainerMachineExcavator;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.tileentity.IUpgradeInfoProvider;
import java.util.HashMap;
import java.util.List;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemDrillbit;
import com.hbm.items.special.ItemBedrockOreBase;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.block.TileEntityBedrockOre;
import com.hbm.util.Library;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.BlockTags;
import com.hbm.inventory.recipes.ShredderRecipes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.entity.item.ItemEntity;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Серверный каркас экскаватора: питание, буровая головка, накопление и выдача бедроковой руды.
 * Расширенный карьерный режим оригинала (дробление/отвалы/жилы) переносится отдельно.
 */
public class TileEntityMachineExcavator extends TileEntityMachineBase implements MenuProvider, IEnergyReceiver, IFluidStandardReceiver, IControlReceiver, IUpgradeInfoProvider {
    public static final long MAX_POWER = 1_000_000L;
    public static final long BASE_CONSUMPTION = 10_000L;

    public final UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
    private final ItemStackHandler inventory = new ItemStackHandler(14) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            if (slot == 4) return stack.getItem() instanceof ItemDrillbit;
            if (slot == 2 || slot == 3) return stack.getItem() instanceof ItemMachineUpgrade;
            return slot < 2;
        }
    };
    private final LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(() -> inventory);
    public final FluidTankHBM tank = new FluidTankHBM(Fluids.NONE.get(), 16_000);
    private final LazyOptional<IFluidHandler> fluidCap = LazyOptional.of(() -> tank);
    public long power;
    public boolean enableDrill = true;
    public boolean enableCrusher;
    public boolean enableWalling;
    public boolean enableVeinMiner;
    public boolean enableSilkTouch;
    public boolean operational;
    public int targetDepth;
    public int ticksWorked;
    public int chuteTimer;
    public float drillRotation;
    public float crusherRotation;
    public float drillExtension;

    @Override
    public AABB getRenderBoundingBox() {
        // Forge 1.20.1 obtains the BER culling bounds from the BlockEntity.
        // Include the entire 7x7 assembly and its vertical moving parts.
        return new AABB(
                worldPosition.getX() - 4, level == null ? -64 : level.getMinBuildHeight(),
                worldPosition.getZ() - 4,
                worldPosition.getX() + 5, worldPosition.getY() + 6,
                worldPosition.getZ() + 5);
    }

    public TileEntityMachineExcavator(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_EXCAVATOR.get(), pos, state);
    }

    public IItemHandler getItemHandler() {
        return inventory;
    }

    @Nullable
    public ItemDrillbit getInstalledDrill() {
        ItemStack bit = inventory.getStackInSlot(4);
        return bit.getItem() instanceof ItemDrillbit drill ? drill : null;
    }

    public void tick() {
        if (level == null) return;
        upgradeManager.checkSlots(this, inventory, 2, 3);
        if (level.isClientSide) {
            if (operational) {
                drillRotation = (drillRotation + 15F) % 360F;
                if (enableCrusher) crusherRotation = (crusherRotation + 15F) % 360F;
            }
            if (chuteTimer > 0) chuteTimer--;
            drillExtension += (targetDepth - drillExtension) * 0.15F;
            return;
        }

        // The core sits inside the 7x7 multiblock; its immediate neighbours
        // are dummy blocks, not the external cable connections.
        Direction facing = getBlockState().getValue(com.hbm.blocks.BlockDummyable.FACING);
        com.hbm.blocks.machine.MachineExcavator machine =
                (com.hbm.blocks.machine.MachineExcavator) getBlockState().getBlock();
        java.util.List<Library.PosDir> portConnections = machine.getPortConnections(worldPosition, facing);
        for (Library.PosDir connection : portConnections) {
            trySubscribe(level, connection.pos(), connection.dir());
        }
        power = Library.chargeTEFromItems(inventory, 0, power, MAX_POWER);
        if (level.getGameTime() % 20 == 0) ejectBuffer();
        ItemStack[] items = new ItemStack[inventory.getSlots()];
        for (int i = 0; i < items.length; i++) items[i] = inventory.getStackInSlot(i);
        tank.setType(1, 1, items, inventory);
        if (tank.getTankType() != Fluids.NONE.get() && level.getGameTime() % 20 == 0) {
            for (Library.PosDir connection : portConnections) {
                trySubscribe(tank.getTankType(), level, connection.pos(), connection.dir());
            }
        }

        if (chuteTimer > 0) chuteTimer--;
        operational = false;
        int speedLevel = upgradeManager.getLevel(UpgradeType.SPEED);
        int powerLevel = upgradeManager.getLevel(UpgradeType.POWER);
        long consumption = BASE_CONSUMPTION * (1L + speedLevel) / (1L + powerLevel);
        ItemDrillbit bit = getInstalledDrill();
        if (!enableDrill || bit == null || power < consumption) {
            ticksWorked = 0;
            networkPackNT(100);
            return;
        }

        int y = worldPosition.getY() - 4 - targetDepth;
        if (y < level.getMinBuildHeight()) {
            enableDrill = false;
            networkPackNT(100);
            return;
        }

        // Original Excavator processes one ring at a time. EFFECT expands the
        // radius by two per level; only the perimeter of outer rings is mined.
        int radius = 1 + upgradeManager.getLevel(UpgradeType.EFFECT) * 2;
        if (targetDepth == 0 || y == 0) radius = 1;
        java.util.List<BlockPos> mineable = new java.util.ArrayList<>();
        BlockPos orePos = null;
        float hardness = 0;
        boolean foundWork = false;
        int activeRing = 0;
        for (int ring = 1; ring <= radius; ring++) {
            mineable.clear();
            orePos = null;
            hardness = 0;
            for (int dx = -ring; dx <= ring && orePos == null; dx++) {
                for (int dz = -ring; dz <= ring; dz++) {
                    if (ring > 1 && Math.abs(dx) != ring && Math.abs(dz) != ring) continue;
                    BlockPos candidate = worldPosition.offset(dx, y - worldPosition.getY(), dz);
                    BlockState state = level.getBlockState(candidate);
                    if (state.is(com.hbm.blocks.ModBlocks.ORE_BEDROCK.get())) {
                        orePos = candidate;
                        break;
                    }
                    if (state.isAir() || state.is(net.minecraft.world.level.block.Blocks.BEDROCK)
                            || !state.getFluidState().isEmpty()) continue;
                    float value = state.getDestroySpeed(level, candidate);
                    if (value < 0) continue;
                    mineable.add(candidate);
                    hardness += value;
                }
            }
            if (orePos != null || !mineable.isEmpty()) {
                activeRing = ring;
                foundWork = true;
                break;
            }
        }

        if (!foundWork) {
            buildWall(radius + 1, y, enableWalling);
            targetDepth++;
            ticksWorked = 0;
            networkPackNT(100);
            return;
        }

        TileEntityBedrockOre deposit = null;
        ItemStack result = ItemStack.EMPTY;
        if (orePos != null) {
            if (!(level.getBlockEntity(orePos) instanceof TileEntityBedrockOre found)) {
                networkPackNT(100);
                return;
            }
            deposit = found;
            if (deposit.tier > bit.getTier()) {
                networkPackNT(100);
                return;
            }
            if (deposit.acidRequirement != null &&
                    (tank.getTankType() != deposit.acidRequirement.type
                            || tank.getFill() < deposit.acidRequirement.fill)) {
                networkPackNT(100);
                return;
            }
            result = deposit.resource.copy();
            if (result.isEmpty()) {
                networkPackNT(100);
                return;
            }
            if (result.is(ModItems.BEDROCK_ORE_BASE.get())) {
                // Deposit NBT already stores the dimension-specific composition.
                // Recalculating it here would reintroduce ores excluded by config.
                ItemBedrockOreBase.applyFortune(result, bit.getFortune());
            }
            if (!canStore(result)) {
                networkPackNT(100);
                return;
            }
            // Исходный блок месторождения не исчезает после добычи.
            hardness = 5 * 60 * 20;
        }

        operational = true;
        power -= consumption;
        if (level.getGameTime() % 35 == 0) {
            level.playSound(null, worldPosition, com.hbm.sound.ModSounds.EXCAVATOR_OPERATE.get(),
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, 1.0F);
        }
        ticksWorked++;
        int workTime = Math.max(1, (int) Math.ceil(hardness / (bit.getSpeed() * (1D + speedLevel / 2D))));
        if (ticksWorked >= workTime) {
            ticksWorked = 0;
            if (deposit != null) {
                if (deposit.acidRequirement != null) {
                    tank.setFill(tank.getFill() - deposit.acidRequirement.fill);
                }
                store(result);
                chuteTimer = 40;
            } else {
                // Добытые блоки используют ванильные дропы. Подбираем их в буфер
                // без уничтожения предметов, не поместившихся в слоты.
                for (BlockPos pos : mineable) {
                    mineBlock(pos, bit, y);
                }
                buildWall(activeRing + 1, y, activeRing == radius && enableWalling);
                collectDrops(y, activeRing);
                // Advance only after all rings at this depth are exhausted.
                // The next tick re-scans the current layer.
            }
            setChanged();
        }
        networkPackNT(100);
    }

    /**
     * Original vein miner follows identical connected ore blocks up to ten
     * steps from the first block. The visited set prevents loops.
     */
    private void mineBlock(BlockPos origin, ItemDrillbit bit, int collectionY) {
        if (level == null) return;
        BlockState original = level.getBlockState(origin);
        if (!enableVeinMiner || !bit.hasVeinMiner() || !original.is(BlockTags.MINEABLE_WITH_PICKAXE)
                || !isOreBlock(original)) {
            breakSingleBlock(origin, bit);
            return;
        }

        record VeinNode(BlockPos pos, int depth) {}
        ArrayDeque<VeinNode> pending = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        pending.add(new VeinNode(origin, 0));
        while (!pending.isEmpty() && visited.size() < 4096) {
            VeinNode node = pending.removeFirst();
            BlockPos pos = node.pos();
            if (!visited.add(pos)) continue;
            if (!level.isLoaded(pos) || !level.getBlockState(pos).is(original.getBlock())) continue;
            if (node.depth() < 10) {
                for (Direction direction : Direction.values()) {
                    pending.addLast(new VeinNode(pos.relative(direction), node.depth() + 1));
                }
            }
            // Collect drops from distant vein blocks at the drill head.
            AABB before = new AABB(pos);
            Set<ItemEntity> existing = new HashSet<>(level.getEntitiesOfClass(ItemEntity.class, before));
            breakSingleBlock(pos, bit);
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, before.inflate(0.5))) {
                if (!existing.contains(item)) {
                    item.setPos(origin.getX() + 0.5, collectionY + 0.5, origin.getZ() + 0.5);
                }
            }
        }
    }

    /**
     * Reproduce the original order: obtain normal/fortune or silk drops, then
     * optionally run those drops through ShredderRecipes.
     */
    private void breakSingleBlock(BlockPos pos, ItemDrillbit bit) {
        if (!(level instanceof ServerLevel server)) return;
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.getDestroySpeed(level, pos) < 0) return;

        ItemStack tool = new ItemStack(Items.DIAMOND_PICKAXE);
        if (enableSilkTouch && bit.hasSilkTouch()) {
            tool.enchant(Enchantments.SILK_TOUCH, 1);
        } else if (bit.getFortune() > 0) {
            tool.enchant(Enchantments.BLOCK_FORTUNE, bit.getFortune());
        }

        java.util.List<ItemStack> drops = Block.getDrops(state, server, pos, level.getBlockEntity(pos), null, tool);
        if (enableCrusher) {
            java.util.List<ItemStack> crushed = new java.util.ArrayList<>();
            for (ItemStack drop : drops) {
                ItemStack recipe = ShredderRecipes.getShredderResult(drop);
                if (!recipe.isEmpty() && !recipe.is(ModItems.SCRAP.get())
                        && !recipe.is(ModItems.DUST.get())) {
                    ItemStack output = recipe.copy();
                    output.setCount(recipe.getCount() * drop.getCount());
                    crushed.add(output);
                } else {
                    crushed.add(drop);
                }
            }
            drops = crushed;
        }

        if (!level.destroyBlock(pos, false)) return;
        for (ItemStack drop : drops) {
            if (!drop.isEmpty()) {
                Block.popResource(level, pos, drop);
            }
        }
    }

    /**
     * Vanilla ore tags plus Forge's mineral-specific tags and HBM ore block
     * registry names. Do not use generic forge:ores here: the current tag
     * generator includes every pickaxe-mineable block in that tag.
     */
    private boolean isOreBlock(BlockState state) {
        if (state.is(net.minecraft.tags.BlockTags.COAL_ORES)
                || state.is(net.minecraft.tags.BlockTags.IRON_ORES)
                || state.is(net.minecraft.tags.BlockTags.GOLD_ORES)
                || state.is(net.minecraft.tags.BlockTags.COPPER_ORES)
                || state.is(net.minecraft.tags.BlockTags.DIAMOND_ORES)
                || state.is(net.minecraft.tags.BlockTags.EMERALD_ORES)
                || state.is(net.minecraft.tags.BlockTags.LAPIS_ORES)
                || state.is(net.minecraft.tags.BlockTags.REDSTONE_ORES)
                || state.is(com.hbm.blocks.ModBlockTags.ORE_URANIUM)
                || state.is(com.hbm.blocks.ModBlockTags.ORE_ASBESTOS)) {
            return true;
        }
        net.minecraft.resources.ResourceLocation id =
                net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(state.getBlock());
        if (id == null) return false;
        String path = id.getPath();
        // HBM registers ore variants as ore_*, *_ore and *_ore_*.
        return id.getNamespace().equals("hbm")
                && (path.startsWith("ore_") || path.endsWith("_ore") || path.contains("_ore_"));
    }

    /**
     * Seal the outside perimeter with the original sandbag barricade.
     * Fluids are always sealed; replaceable non-fluids only when walling
     * is enabled. Remove fluids inside the ring, matching the 1.7.10 logic.
     */
    private void buildWall(int ring, int y, boolean wallEverything) {
        if (level == null || level.isClientSide) return;
        for (int dx = -ring; dx <= ring; dx++) {
            for (int dz = -ring; dz <= ring; dz++) {
                BlockPos pos = new BlockPos(worldPosition.getX() + dx, y, worldPosition.getZ() + dz);
                if (!level.isLoaded(pos)) continue;
                BlockState state = level.getBlockState(pos);
                boolean edge = Math.abs(dx) == ring || Math.abs(dz) == ring;
                boolean liquid = !state.getFluidState().isEmpty();
                if (edge) {
                    if (state.canBeReplaced() && (wallEverything || liquid)) {
                        level.setBlock(pos, com.hbm.blocks.ModBlocks.BARRICADE.get().defaultBlockState(), 3);
                    }
                } else if (liquid) {
                    level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }

    /** Output to a connected inventory or a conveyor at the original chute position. */
    private void ejectBuffer() {
        if (level == null) return;
        Direction front = getBlockState().getValue(com.hbm.blocks.BlockDummyable.FACING).getOpposite();
        BlockPos output = worldPosition.relative(front, 4).below(3);
        if (!level.isLoaded(output)) return;
        var target = level.getBlockEntity(output);
        var belt = level.getBlockState(output).getBlock();
        if (target == null && !(belt instanceof com.hbm.blocks.network.BlockConveyor)) return;
        var capability = target == null ? LazyOptional.<IItemHandler>empty()
                : target.getCapability(ForgeCapabilities.ITEM_HANDLER, front.getOpposite());
        IItemHandler handler = capability.orElse(null);
        for (int slot = 5; slot < 14; slot++) {
            ItemStack source = inventory.getStackInSlot(slot);
            if (source.isEmpty()) continue;
            ItemStack remainder = source.copy();
            if (handler != null) {
                for (int targetSlot = 0; targetSlot < handler.getSlots() && !remainder.isEmpty(); targetSlot++) {
                    remainder = handler.insertItem(targetSlot, remainder, false);
                }
            } else if (belt instanceof com.hbm.blocks.network.BlockConveyor) {
                var moving = new com.hbm.entity.item.EntityConveyorItem(level,
                        new net.minecraft.world.phys.Vec3(output.getX() + 0.5,
                                output.getY() + 0.25, output.getZ() + 0.5), remainder.copy());
                if (level.addFreshEntity(moving)) remainder = ItemStack.EMPTY;
            }
            if (remainder.getCount() < source.getCount()) chuteTimer = 40;
            inventory.setStackInSlot(slot, remainder);
        }
    }

    /** Переносит предметы из зоны бурения в девять выходных ячеек. */
    private void collectDrops(int y, int radius) {
        if (level == null || level.isClientSide) return;
        net.minecraft.world.phys.AABB area = new net.minecraft.world.phys.AABB(
                worldPosition.getX() - radius, y - 1, worldPosition.getZ() - radius,
                worldPosition.getX() + radius + 1, y + 2, worldPosition.getZ() + radius + 1);
        for (net.minecraft.world.entity.item.ItemEntity entity : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, area)) {
            ItemStack remainder = entity.getItem().copy();
            for (int slot = 5; slot < 14 && !remainder.isEmpty(); slot++) {
                ItemStack existing = inventory.getStackInSlot(slot);
                if (existing.isEmpty()) {
                    int count = Math.min(remainder.getCount(), remainder.getMaxStackSize());
                    ItemStack inserted = remainder.copy();
                    inserted.setCount(count);
                    inventory.setStackInSlot(slot, inserted);
                    remainder.shrink(count);
                } else if (ItemStack.isSameItemSameTags(existing, remainder)) {
                    int room = existing.getMaxStackSize() - existing.getCount();
                    if (room <= 0) continue;
                    int moved = Math.min(room, remainder.getCount());
                    ItemStack inserted = existing.copy();
                    inserted.grow(moved);
                    inventory.setStackInSlot(slot, inserted);
                    remainder.shrink(moved);
                }
            }
            if (remainder.getCount() < entity.getItem().getCount()) chuteTimer = 40;
            if (remainder.isEmpty()) entity.discard();
            else entity.setItem(remainder);
        }
    }

    /** Account for partial stacks across all nine output slots. */
    private boolean canStore(ItemStack stack) {
        int remaining = stack.getCount();
        for (int i = 5; i < 14; i++) {
            ItemStack slot = inventory.getStackInSlot(i);
            if (slot.isEmpty()) {
                remaining -= Math.min(stack.getMaxStackSize(), remaining);
            } else if (ItemStack.isSameItemSameTags(slot, stack)) {
                remaining -= Math.max(0, Math.min(slot.getMaxStackSize(), inventory.getSlotLimit(i)) - slot.getCount());
            }
            if (remaining <= 0) return true;
        }
        return false;
    }

    private void store(ItemStack stack) {
        ItemStack remaining = stack.copy();
        for (int i = 5; i < 14 && !remaining.isEmpty(); i++) {
            ItemStack slot = inventory.getStackInSlot(i);
            if (slot.isEmpty()) continue;
            if (!ItemStack.isSameItemSameTags(slot, remaining)) continue;
            int room = Math.min(slot.getMaxStackSize(), inventory.getSlotLimit(i)) - slot.getCount();
            if (room <= 0) continue;
            int moved = Math.min(room, remaining.getCount());
            ItemStack merged = slot.copy();
            merged.grow(moved);
            inventory.setStackInSlot(i, merged);
            remaining.shrink(moved);
        }
        for (int i = 5; i < 14 && !remaining.isEmpty(); i++) {
            if (!inventory.getStackInSlot(i).isEmpty()) continue;
            int moved = Math.min(remaining.getCount(), Math.min(remaining.getMaxStackSize(), inventory.getSlotLimit(i)));
            ItemStack inserted = remaining.copy();
            inserted.setCount(moved);
            inventory.setStackInSlot(i, inserted);
            remaining.shrink(moved);
        }
    }

    @Override
    public void load(@NotNull CompoundTag nbt) {
        super.load(nbt);
        inventory.deserializeNBT(nbt.getCompound("inventory"));
        power = nbt.getLong("power");
        ticksWorked = nbt.getInt("ticksWorked");
        targetDepth = nbt.getInt("targetDepth");
        enableDrill = !nbt.contains("enableDrill") || nbt.getBoolean("enableDrill");
        enableCrusher = nbt.getBoolean("enableCrusher");
        enableWalling = nbt.getBoolean("enableWalling");
        enableVeinMiner = nbt.getBoolean("enableVeinMiner");
        enableSilkTouch = nbt.getBoolean("enableSilkTouch");
        int id = nbt.getInt("fluid");
        tank.setType(Fluids.fromID(id));
        tank.setFill(nbt.getInt("fluidAmount"));
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag nbt) {
        super.saveAdditional(nbt);
        nbt.put("inventory", inventory.serializeNBT());
        nbt.putLong("power", power);
        nbt.putInt("ticksWorked", ticksWorked);
        nbt.putInt("targetDepth", targetDepth);
        nbt.putBoolean("enableDrill", enableDrill);
        nbt.putBoolean("enableCrusher", enableCrusher);
        nbt.putBoolean("enableWalling", enableWalling);
        nbt.putBoolean("enableVeinMiner", enableVeinMiner);
        nbt.putBoolean("enableSilkTouch", enableSilkTouch);
        nbt.putInt("fluid", Fluids.getID(tank.getTankType()));
        nbt.putInt("fluidAmount", tank.getFill());
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("container.machineExcavator");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, @NotNull Inventory inv, @NotNull Player player) {
        return new ContainerMachineExcavator(id, inv, this);
    }

    @Override
    public FluidTankHBM[] getAllTanks() {
        return new FluidTankHBM[]{tank};
    }

    @Override
    public FluidTankHBM[] getReceivingTanks() {
        return getAllTanks();
    }

    @Override
    public boolean canConnect(FluidTypeHBM type, Direction dir) {
        return type == tank.getTankType();
    }

    @Override
    public boolean hasPermission(Player player) {
        return isUsableByPlayer(player);
    }

    @Override
    public void receiveControl(CompoundTag data) {
        // Сервер принимает только известные управляющие команды от игрока
        // с доступом к машине; клиент не устанавливает энергию и инвентарь.
        switch (data.getString("toggle")) {
            case "drill" -> {
                enableDrill = !enableDrill;
                ticksWorked = 0;
            }
            case "crusher" -> enableCrusher = !enableCrusher;
            case "walling" -> enableWalling = !enableWalling;
            case "veinminer" -> enableVeinMiner = !enableVeinMiner;
            case "silktouch" -> enableSilkTouch = !enableSilkTouch;
            default -> { return; }
        }
        setChanged();
        networkPackNT(100);
    }

    @Override
    public HashMap<UpgradeType, Integer> getValidUpgrades() {
        HashMap<UpgradeType, Integer> upgrades = new HashMap<>();
        upgrades.put(UpgradeType.SPEED, 3);
        upgrades.put(UpgradeType.POWER, 3);
        upgrades.put(UpgradeType.EFFECT, 3);
        return upgrades;
    }

    @Override
    public boolean canProvideInfo(UpgradeType type, int level, boolean extendedInfo) {
        return type == UpgradeType.SPEED || type == UpgradeType.POWER || type == UpgradeType.EFFECT;
    }

    @Override
    public void provideInfo(UpgradeType type, int level, List<Component> info, boolean extendedInfo) {
        info.add(Component.translatable("container.machineExcavator"));
        switch (type) {
            case SPEED -> info.add(Component.literal("Speed x" + (1D + level / 2D)
                    + ", energy x" + (1 + level)));
            case POWER -> info.add(Component.literal("Energy divisor: " + (1 + level)));
            case EFFECT -> info.add(Component.literal("Mining radius: " + (1 + level * 2)));
            default -> { }
        }
    }

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
        buf.writeInt(targetDepth);
        buf.writeInt(chuteTimer);
        buf.writeBoolean(enableDrill);
        buf.writeBoolean(operational);
        buf.writeBoolean(enableCrusher);
        buf.writeBoolean(enableWalling);
        buf.writeBoolean(enableVeinMiner);
        buf.writeBoolean(enableSilkTouch);
        buf.writeInt(tank.getFill());
        buf.writeInt(Fluids.getID(tank.getTankType()));
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        targetDepth = buf.readInt();
        chuteTimer = buf.readInt();
        enableDrill = buf.readBoolean();
        operational = buf.readBoolean();
        enableCrusher = buf.readBoolean();
        enableWalling = buf.readBoolean();
        enableVeinMiner = buf.readBoolean();
        enableSilkTouch = buf.readBoolean();
        int fill = buf.readInt();
        tank.setType(Fluids.fromID(buf.readInt()));
        tank.setFill(fill);
    }

    @Override
    public long getPower() { return power; }

    @Override
    public void setPower(long value) { power = Math.max(0, Math.min(value, MAX_POWER)); }

    @Override
    public long getMaxPower() { return MAX_POWER; }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return inventoryCap.cast();
        if (cap == ForgeCapabilities.FLUID_HANDLER) return fluidCap.cast();
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        inventoryCap.invalidate();
        fluidCap.invalidate();
    }
}
