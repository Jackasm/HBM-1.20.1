package com.hbm.tileentity.machine;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.blocks.BlockDummyable;
import com.hbm.items.machine.ItemFELCrystal;
import com.hbm.items.machine.ItemFELCrystal.EnumWavelengths;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public class TileEntityFEL extends TileEntityMachineBase implements IEnergyReceiver, net.minecraft.world.MenuProvider {
    public static final long MAX_POWER = 20_000_000L;
    public static final long BASE_POWER = 1250L;
    public long power;
    public boolean isOn;
    public boolean missingValidSilex = true;
    public int distance;
    public EnumWavelengths mode = EnumWavelengths.NULL;
    public final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };

    public TileEntityFEL(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_FEL.get(), pos, state);
    }

    @Override public long getPower() { return power; }
    @Override public long getMaxPower() { return MAX_POWER; }
    @Override public void setPower(long value) {
        power = Math.max(0, Math.min(MAX_POWER, value));
        setChanged();
    }

    public long getRequiredPower() {
        if (mode == EnumWavelengths.NULL) return 0;
        long required = BASE_POWER;
        for (int i = 0; i < mode.ordinal(); i++) required *= 3;
        return required;
    }

    public void tick() {
        if (level == null) return;
        if (level.isClientSide) { com.hbm.sound.FELClientAudio.tick(this); return; }
        for (Library.PosDir port : getPortConnections()) trySubscribe(level, port);
        power = Library.chargeTEFromItems(inventory, 0, power, MAX_POWER);
        mode = isOn && inventory.getStackInSlot(1).getItem() instanceof ItemFELCrystal crystal
                ? crystal.wavelength : EnumWavelengths.NULL;
        missingValidSilex = true;
        distance = 0;
        if (isOn) {
            long required = getRequiredPower();
            if (required > 0 && power < required) power = 0;
            else if (required > 0) {
                power -= required;
                scanBeam();
                affectEntities();
            }
        }
        networkPackNT(250);
        setChanged();
    }

    // Передача излучения в SILEX и обработка препятствий.
    private void scanBeam() {
        Direction direction = getBlockState().getValue(BlockDummyable.FACING);
        distance = 24;
        boolean spacing = false;
        for (int i = 3; i < 24; i++) {
            BlockPos target = worldPosition.above().relative(direction, i);
            if (!level.hasChunkAt(target)) { distance = i; break; }
            BlockState hit = level.getBlockState(target);
            if (hit.getBlock() instanceof com.hbm.blocks.machine.MachineSILEX silexBlock) {
                // Проверяем только входное сечение; остальные части корпуса пропускают луч.
                BlockPos core = silexBlock.findCore(level, target);
                if (core != null && core.equals(target.below().relative(direction))
                        && level.getBlockEntity(core) instanceof TileEntitySILEX silex) {
                    Direction facing = silex.getBlockState().getValue(BlockDummyable.FACING);
                    if (i >= 5 && !spacing && facing.getAxis() == direction.getAxis()) {
                        silex.acceptLaser(mode);
                        missingValidSilex = false;
                        spacing = true;
                    } else {
                        level.destroyBlock(core, true);
                    }
                }
                continue;
            }
            if (hit.isSolidRender(level, target) || hit.is(net.minecraft.world.level.block.Blocks.TNT)) {
                distance = i;
                if (hit.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock) {
                    playFizz(target);
                    level.removeBlock(target, false);
                } else if (hit.getBlock().getExplosionResistance() < 75F && level.random.nextInt(5) == 0) {
                    playFizz(target);
                    level.setBlockAndUpdate(target, mode == EnumWavelengths.DRX ? (com.hbm.main.MainRegistry.polaroidID == 11 ? com.hbm.blocks.ModBlocks.DIGAMMA_MATTER.get() : com.hbm.blocks.ModBlocks.FIRE_DIGAMMA.get()).defaultBlockState() : net.minecraft.world.level.block.BaseFireBlock.getState(level, target));
                    if (mode == EnumWavelengths.DRX) {
                        level.setBlockAndUpdate(target.below(), com.hbm.blocks.ModBlocks.ASH_DIGAMMA.get().defaultBlockState());
                    }
                }
                break;
            }
            spacing = false;
        }
    }

    private void playFizz(BlockPos pos) {
        level.playSound(null, pos, net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH,
                net.minecraft.sounds.SoundSource.BLOCKS, 1F, 1F);
    }

    private void affectEntities() {
        if (distance <= 3) return;
        Direction dir = getBlockState().getValue(BlockDummyable.FACING);
        var start = net.minecraft.world.phys.Vec3.atCenterOf(worldPosition.above().relative(dir, 3));
        var end = net.minecraft.world.phys.Vec3.atCenterOf(worldPosition.above().relative(dir, distance - 1));
        var bounds = new net.minecraft.world.phys.AABB(start, end).inflate(.5);
        for (var entity : level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, bounds)) {
            switch (mode) {
                case VISIBLE:
                    entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS, 60 * 60 * 65536));
                    // Видимый спектр также поджигает цель, как в оригинале.
                case IR:
                case UV:
                    entity.setSecondsOnFire(10);
                    break;
                case GAMMA:
                    com.hbm.util.ContaminationUtil.contaminate(entity,
                            com.hbm.util.ContaminationUtil.HazardType.RADIATION,
                            com.hbm.util.ContaminationUtil.ContaminationType.CREATIVE, 25F);
                    break;
                case DRX:
                    com.hbm.util.ContaminationUtil.applyDigammaData(entity, 0.1F);
                    break;
                default:
                    break;
            }
        }
    }

    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return super.getRenderBoundingBox().expandTowards(
                net.minecraft.world.phys.Vec3.atLowerCornerOf(
                        getBlockState().getValue(BlockDummyable.FACING).getNormal()).scale(24));
    }

    @Override public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("block.hbm.machines.machine_fel");
    }

    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inv, net.minecraft.world.entity.player.Player player) {
        return new com.hbm.inventory.container.ContainerFEL(id, inv, this);
    }

    @Override protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("power", power);
        tag.putBoolean("isOn", isOn);
        tag.put("inventory", inventory.serializeNBT());
        tag.putInt("mode", mode.ordinal());
        tag.putInt("distance", distance);
        tag.putBoolean("missingValidSilex", missingValidSilex);
    }

    @Override public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        power = Math.max(0, Math.min(MAX_POWER, tag.getLong("power")));
        isOn = tag.getBoolean("isOn");
        inventory.deserializeNBT(tag.getCompound("inventory"));
        mode = readMode(tag.getInt("mode"));
        distance = tag.getInt("distance");
        missingValidSilex = !tag.contains("missingValidSilex") || tag.getBoolean("missingValidSilex");
    }

    private static EnumWavelengths readMode(int index) {
        return index >= 0 && index < EnumWavelengths.values().length
                ? EnumWavelengths.values()[index] : EnumWavelengths.NULL;
    }

    @Override public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
        buf.writeBoolean(isOn);
        buf.writeInt(mode.ordinal());
        buf.writeInt(distance);
        buf.writeBoolean(missingValidSilex);
    }

    @Override public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        isOn = buf.readBoolean();
        mode = readMode(buf.readInt());
        distance = buf.readInt();
        missingValidSilex = buf.readBoolean();
    }
}
