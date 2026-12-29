package com.hbm.tileentity.machine.pwr;

import com.hbm.saveddata.satellites.SatelliteRayScan;

import com.hbm.api.fluid.IFluidStandardTransceiver;
import com.hbm.api.redstoneoverradio.IRORInteractive;
import com.hbm.api.redstoneoverradio.IRORValueProvider;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.items.machine.PWRFuel;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import com.hbm.inventory.container.ContainerPWR;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import com.hbm.sound.AudioWrapper;
import com.hbm.sound.SoundHelper;
import com.hbm.sound.ModSounds;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.BlockPWR;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Контроллер игровой структуры PWR, отвечающий за атомарную сборку и демонтаж. */
public class TileEntityPWRController extends TileEntityMachineBase
        implements IFluidStandardTransceiver, IRORValueProvider, IRORInteractive, MenuProvider {
    private UUID assemblyId;
    private final Set<BlockPos> parts = new LinkedHashSet<>();
    private boolean changing;
    private boolean fullyLoaded;
    private PWRTopology topology;
    private final PWRProcess process = new PWRProcess();
    private final FluidTankHBM cold = new FluidTankHBM(Fluids.COOLANT.get(), 128_000);
    private final FluidTankHBM hot = new FluidTankHBM(Fluids.COOLANT_HOT.get(), 128_000);
    private final ItemStackHandler inventory = new ItemStackHandler(3) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 ? PWRFuel.fromStack(stack) != null
                    : slot == 2 && stack.getItem() instanceof IItemFluidIdentifier;
        }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    private int loadedTicks;
    private boolean clientActive;
    private AudioWrapper audio;
    public ItemStackHandler getInventory() { return inventory; }
    public PWRProcess getProcess() { return process; }
    public FluidTankHBM getCold() { return cold; }
    public FluidTankHBM getHot() { return hot; }


    public TileEntityPWRController(BlockPos pos, BlockState state) {
        super(ModTileEntity.PWR_CONTROLLER.get(), pos, state);
    }

    public boolean isAssembled() { return assemblyId != null; }
    public boolean isFullyLoaded() { return isAssembled() && fullyLoaded; }
    public boolean ownsAssembly(UUID id) { return id != null && id.equals(assemblyId); }
    public Set<BlockPos> getParts() { return Set.copyOf(parts); }
    public PWRTopology getTopology() { return topology; }

    public boolean assemble(Player player, Direction front) {
        if (level == null || level.isClientSide || changing || isAssembled()) return false;
        PWRStructure.Result result = PWRStructure.inspect(level, worldPosition, front);
        if (!result.valid()) {
            BlockPos p = result.errorPos();
            if (player != null) player.displayClientMessage(Component.translatable(
                    "hbm.pwr.error." + result.failure().name().toLowerCase(java.util.Locale.ROOT),
                    p.getX(), p.getY(), p.getZ()), true);
            return false;
        }
        // До записи проверяем, что мир всё ещё совпадает со снимком обхода.
        for (Map.Entry<BlockPos, BlockState> entry : result.parts().entrySet()) {
            if (!level.hasChunkAt(entry.getKey()) || !level.getBlockState(entry.getKey()).equals(entry.getValue()))
                return false;
            if (!entry.getKey().equals(worldPosition) && level.getBlockEntity(entry.getKey()) != null)
                return false;
        }

        changing = true;
        UUID id = UUID.randomUUID();
        List<Map.Entry<BlockPos, BlockState>> replaced = new ArrayList<>();
        boolean success = false;
        try {
            for (Map.Entry<BlockPos, BlockState> entry : result.parts().entrySet()) {
                BlockPos pos = entry.getKey();
                if (pos.equals(worldPosition)) continue;
                BlockState state = ModBlocks.PWR_BLOCK.get().defaultBlockState()
                        .setValue(BlockPWR.PORT, entry.getValue().is(ModBlocks.PWR_PORT.get()));
                if (!level.setBlock(pos, state, Block.UPDATE_CLIENTS)) return false;
                replaced.add(entry);
                if (!(level.getBlockEntity(pos) instanceof TileEntityPWRPart part)) return false;
                part.bind(worldPosition, id, entry.getValue());
            }
            parts.clear();
            for (Map.Entry<BlockPos, BlockState> entry : replaced) parts.add(entry.getKey());
            assemblyId = id;
            topology = PWRTopology.of(result.parts());
            fullyLoaded = true;
            loadedTicks = 0;
            success = true;
            setChanged();
            if (player != null) player.displayClientMessage(Component.translatable("hbm.pwr.assembled"), true);
            return true;
        } finally {
            if (!success) {
                for (int i = replaced.size() - 1; i >= 0; i--) {
                    Map.Entry<BlockPos, BlockState> entry = replaced.get(i);
                    if (level.getBlockState(entry.getKey()).is(ModBlocks.PWR_BLOCK.get()))
                        level.setBlock(entry.getKey(), entry.getValue(), Block.UPDATE_ALL);
                }
                if (player != null) player.displayClientMessage(Component.translatable("hbm.pwr.error.rollback"), true);
            }
            changing = false;
        }
    }

    public void disassemble(BlockPos excluded) {
        if (level == null || level.isClientSide || changing || !isAssembled()) return;
        changing = true;
        UUID old = assemblyId;
        assemblyId = null;
        fullyLoaded = false;
        topology = null;
        loadedTicks = 0;
        try {
            for (BlockPos pos : parts) {
                if (pos.equals(excluded) || !level.hasChunkAt(pos)) continue;
                if (level.getBlockEntity(pos) instanceof TileEntityPWRPart part && part.belongsTo(worldPosition, old))
                    part.restore();
            }
            parts.clear();
            setChanged();
        } finally {
            changing = false;
        }
    }

    public void serverTick() {
        if (level == null || changing) return;
        if (!isAssembled()) {
            if (level.getGameTime() % 20 == 0) networkPackNT(150);
            return;
        }
        if (Math.floorMod(level.getGameTime() + worldPosition.asLong(), 20) == 0)
            validateStructure();
        if (!isFullyLoaded() || topology == null) {
            loadedTicks = 0;
            if (level.getGameTime() % 20 == 0) networkPackNT(150);
            return;
        }
        if (loadedTicks < 60) {
            loadedTicks++;
            if (level.getGameTime() % 20 == 0) networkPackNT(150);
            return;
        }
        if (process.amount == 0) selectCoolant();
        for (BlockPos port : topology.ports()) {
            if (!level.hasChunkAt(port)) continue;
            for (Direction side : Direction.values()) {
                BlockPos neighbor = port.relative(side);
                if (!level.hasChunkAt(neighbor) || parts.contains(neighbor) || neighbor.equals(worldPosition)) continue;
                if (cold.getTankType() != Fluids.NONE.get())
                    trySubscribe(cold.getTankType(), level, neighbor, side);
                if (hot.getFill() > 0) tryProvide(hot, level, neighbor, side);
            }
        }
        process.tick(topology, inventory, cold, hot);
        if (process.fuel != null && process.flux > 0 && level.getGameTime() % 100 == 0) {
            SatelliteRayScan.reportEmission(level, worldPosition, SatelliteRayScan.Emission.NEUTRON_EMISSION, 200);
        }
        setChanged();
        if (process.overheated(topology)) {
            meltDown();
            return;
        }
        networkPackNT(150);
    }

    /** Авария игровой машины: демонтаж корпуса и замена топливных блоков расплавом. */
    private void meltDown() {
        if (!(level instanceof net.minecraft.server.level.ServerLevel server)
                || topology == null || changing || !isAssembled()) return;
        List<BlockPos> rods = List.copyOf(topology.rods());
        if (rods.isEmpty()) {
            process.tripped = true;
            setChanged();
            return;
        }
        // Не обращаемся к выгруженным частям и не создаём расплав поверх чужих блоков.
        for (BlockPos pos : parts) {
            if (!server.hasChunkAt(pos)) return;
        }
        for (BlockPos pos : rods) {
            if (!(server.getBlockEntity(pos) instanceof TileEntityPWRPart part)
                    || !part.belongsTo(worldPosition, assemblyId)) return;
        }
        process.tripped = true;
        setChanged();
        // Центр игрового взрыва вычисляется до демонтажа структуры.
        double x = 0, y = 0, z = 0;
        for (BlockPos pos : rods) {
            x += pos.getX() + 0.5;
            y += pos.getY() + 0.5;
            z += pos.getZ() + 0.5;
        }
        disassemble(null);
        server.destroyBlock(worldPosition, false);
        for (BlockPos pos : rods) {
            if (server.getBlockState(pos).is(ModBlocks.PWR_FUEL.get())) {
                server.setBlock(pos, ModBlocks.CORIUM_BLOCK.get().defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        server.explode(null, x / rods.size(), y / rods.size(), z / rods.size(),
                15F, true, net.minecraft.world.level.Level.ExplosionInteraction.BLOCK);
    }

    private void validateStructure() {
        boolean loaded = true;
        for (BlockPos pos : parts) {
            if (!level.hasChunkAt(pos)) {
                loaded = false;
                continue;
            }
            if (!(level.getBlockEntity(pos) instanceof TileEntityPWRPart part) || !part.belongsTo(worldPosition, assemblyId)) {
                disassemble(null);
                return;
            }
        }
        fullyLoaded = loaded;
        if (loaded && topology == null) {
            Map<BlockPos, BlockState> original = new java.util.LinkedHashMap<>();
            for (BlockPos pos : parts) {
                TileEntityPWRPart part = (TileEntityPWRPart) level.getBlockEntity(pos);
                if (part.getOriginal() == null) {
                    disassemble(null);
                    return;
                }
                original.put(pos, part.getOriginal());
            }
            original.put(worldPosition, getBlockState());
            topology = PWRTopology.of(original);
        }
    }

    @Override public Component getDisplayName() { return Component.translatable("container.pwrController"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ContainerPWR(id, inv, worldPosition);
    }

    public void setRodTarget(int percent) {
        if (level != null && !level.isClientSide && isAssembled()) {
            process.rodTarget = 100 - Math.max(0, Math.min(100, percent));
            setChanged();
        }
    }

    /** При разрушении самого контроллера выгружаем предметы один раз. */
    public void dropInventory() {
        if (level == null || level.isClientSide) return;
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                inventory.setStackInSlot(i, ItemStack.EMPTY);
                Block.popResource(level, worldPosition, stack);
            }
        }
        // Загруженное игровое топливо не превращаем обратно в свежее.
        process.jettison();
    }

    private void selectCoolant() {
        ItemStack selector = inventory.getStackInSlot(2);
        if (!(selector.getItem() instanceof IItemFluidIdentifier identifier)) return;
        FluidTypeHBM candidate = identifier.getType(level, worldPosition, selector);
        if (candidate == null || candidate == cold.getTankType()) return;
        FT_Heatable trait = candidate.getTrait(FT_Heatable.class);
        if (trait == null || trait.getEfficiency(FT_Heatable.HeatingType.PWR) <= 0) return;
        // Не уничтожаем содержимое баков при смене типа.
        if (cold.getFill() == 0 && hot.getFill() == 0) {
            cold.setType(candidate);
            hot.setType(trait.getFirstStep().typeProduced);
        }
    }

    @Override public FluidTankHBM[] getAllTanks() { return new FluidTankHBM[]{cold, hot}; }
    @Override public FluidTankHBM[] getReceivingTanks() {
        return isFullyLoaded() ? new FluidTankHBM[]{cold} : new FluidTankHBM[0];
    }
    @Override public FluidTankHBM[] getSendingTanks() {
        return isFullyLoaded() ? new FluidTankHBM[]{hot} : new FluidTankHBM[0];
    }
    @Override public boolean canConnect(FluidTypeHBM type, Direction side) {
        return false; // Трубы подключаются только к сформированным портам.
    }
    @Override public long transferFluid(FluidTypeHBM type, int pressure, long amount) {
        if (amount <= 0) return amount;
        long left = IFluidStandardTransceiver.super.transferFluid(type, pressure, amount);
        if (left != amount) setChanged();
        return left;
    }
    @Override public void useUpFluid(FluidTypeHBM type, int pressure, long amount) {
        if (amount > 0) {
            IFluidStandardTransceiver.super.useUpFluid(type, pressure, amount);
            setChanged();
        }
    }

    public static final String[] ROR = {
            PREFIX_VALUE + "rods", PREFIX_VALUE + "coreheat", PREFIX_VALUE + "hullheat",
            PREFIX_VALUE + "coldbuf", PREFIX_VALUE + "hotbuf", PREFIX_VALUE + "flux",
            PREFIX_VALUE + "depletion", PREFIX_FUNCTION + "setrods" + NAME_SEPARATOR + "percent",
            PREFIX_FUNCTION + "jettison"
    };
    @Override public String[] getFunctionInfo() { return ROR.clone(); }
    @Override public String provideRORValue(String name) {
        return switch (name) {
            case PREFIX_VALUE + "rods" -> Integer.toString((int) (100 - process.rodLevel));
            case PREFIX_VALUE + "coreheat" -> Long.toString(process.coreHeat);
            case PREFIX_VALUE + "hullheat" -> Long.toString(process.hullHeat);
            case PREFIX_VALUE + "coldbuf" -> Integer.toString(cold.getFill());
            case PREFIX_VALUE + "hotbuf" -> Integer.toString(hot.getFill());
            case PREFIX_VALUE + "flux" -> Integer.toString((int) process.flux);
            case PREFIX_VALUE + "depletion" -> Integer.toString(process.fuel == null ? 0
                    : (int) (100 * process.progress / process.fuel.yield()));
            default -> null;
        };
    }
    @Override public String runRORFunction(String name, String[] params) {
        if (level == null || level.isClientSide || !isAssembled()) return null;
        if ((PREFIX_FUNCTION + "setrods").equals(name) && params.length > 0) {
            process.rodTarget = 100 - IRORInteractive.parseInt(params[0], 0, 100);
            setChanged();
        } else if ((PREFIX_FUNCTION + "jettison").equals(name)) {
            process.jettison();
            setChanged();
        }
        return null;
    }

    @OnlyIn(Dist.CLIENT)
    public void clientTick() {
        if (clientActive) {
            if (audio == null || !audio.isPlaying()) {
                stopAudio();
                audio = SoundHelper.createLoopedSound(ModSounds.PWR_REACTOR_LOOP.get(),
                        worldPosition.getX() + 0.5F, worldPosition.getY() + 0.5F, worldPosition.getZ() + 0.5F,
                        1F, 10F, 1F, 20);
                audio.startSound();
            }
            audio.updateVolume(getVolume(1F));
            audio.keepAlive();
        } else stopAudio();
    }

    private void stopAudio() {
        if (audio != null) {
            audio.stopSound();
            audio = null;
        }
    }

    @Override public void setRemoved() {
        stopAudio();
        super.setRemoved();
    }

    @Override public void onChunkUnloaded() {
        stopAudio();
        super.onChunkUnloaded();
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeBoolean(isFullyLoaded() && loadedTicks >= 60 && process.amount > 0 && !process.tripped);
        process.serialize(buf, topology);
        cold.serialize(buf);
        hot.serialize(buf);
    }
    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        clientActive = buf.readBoolean();
        process.deserialize(buf);
        cold.deserialize(buf);
        hot.deserialize(buf);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Inventory", inventory.serializeNBT());
        tag.put("Process", process.save());
        cold.writeToNBT(tag, "Cold");
        hot.writeToNBT(tag, "Hot");
        if (isAssembled()) {
            tag.putUUID("AssemblyId", assemblyId);
            tag.putLongArray("Parts", parts.stream().mapToLong(BlockPos::asLong).toArray());
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Inventory", Tag.TAG_COMPOUND)) inventory.deserializeNBT(tag.getCompound("Inventory"));
        if (tag.contains("Process", Tag.TAG_COMPOUND)) process.load(tag.getCompound("Process"));
        if (tag.contains("Cold_type", Tag.TAG_STRING)) cold.readFromNBT(tag, "Cold");
        if (tag.contains("Hot_type", Tag.TAG_STRING)) hot.readFromNBT(tag, "Hot");
        assemblyId = null;
        parts.clear();
        fullyLoaded = false;
        topology = null;
        if (!tag.hasUUID("AssemblyId") || !tag.contains("Parts", Tag.TAG_LONG_ARRAY)) return;
        long[] saved = tag.getLongArray("Parts");
        if (saved.length == 0 || saved.length >= PWRStructure.MAX_PARTS) return;
        for (long value : saved) {
            BlockPos pos = BlockPos.of(value);
            if (pos.equals(worldPosition) || !parts.add(pos)) {
                parts.clear();
                return;
            }
        }
        assemblyId = tag.getUUID("AssemblyId");
    }
}
