package com.hbm.tileentity.turret;

import com.hbm.api.fluid.IFluidStandardReceiver;
import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankHBM;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.inventory.fluid.trait.FT_Liquid;
import com.hbm.items.ModAmmoItems;
import com.hbm.items.weapon.sedna.factory.BulletConfigRegistry;
import com.hbm.sound.ModSounds;
import com.hbm.tileentity.IFluidCopiable;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityTurretFritz extends TileEntityStandardTurret implements IFluidStandardReceiver, IFluidCopiable {
    public final FluidTankHBM fuel = new FluidTankHBM(Fluids.DIESEL.get(), 16000);

    public TileEntityTurretFritz(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override public FluidTankHBM[] getReceivingTanks() { return new FluidTankHBM[]{fuel}; }
    @Override public FluidTankHBM[] getAllTanks() { return getReceivingTanks(); }
    @Override public FluidTankHBM getTankToPaste() { return fuel; }

    @Override
    public boolean canConnect(FluidTypeHBM type, Direction side) {
        return (side == null || side.getAxis().isHorizontal()) && type == fuel.getTankType();
    }

    @Override
    protected void updateConnections() {
        super.updateConnections();
        var block = (BlockDummyable) getBlockState().getBlock();
        for (var port : block.getPortConnections(worldPosition, getBlockState().getValue(BlockDummyable.FACING))) {
            trySubscribe(fuel.getTankType(), level, port.pos(), port.dir());
        }
    }

    @Override
    public void tick() {
        if (level != null && !level.isClientSide) {
            ItemStack[] slots = new ItemStack[inventory.getSlots()];
            for (int i = 0; i < slots.length; i++) slots[i] = inventory.getStackInSlot(i);
            boolean changed = fuel.setType(9, 9, slots, inventory);
            for (int i = 1; i < 9; i++) {
                changed |= fuel.loadTank(i, 9, slots, inventory);
            }
            if (fuel.getTankType() == Fluids.DIESEL.get()) {
                for (int i = 1; i <= 9 && fuel.getFill() <= fuel.getMaxFill() - 1000; i++) {
                    if (inventory.getStackInSlot(i).is(ModAmmoItems.AMMO_FLAME_DIESEL.get())) {
                        inventory.extractItem(i, 1, false);
                        fuel.setFill(fuel.getFill() + 1000);
                        changed = true;
                    }
                }
            }
            if (changed) setChanged();
        }
        super.tick();
    }

    @Override
    public void updateFiringTick() {
        if (tPos == null || !isOn() || fuel.getFill() < 2) return;
        var type = fuel.getTankType();
        var flammable = type.getTrait(FT_Flammable.class);
        if (flammable == null || !type.hasTrait(FT_Liquid.class)) return;
        fuel.setFill(fuel.getFill() - 2);
        var bullet = type == Fluids.BALEFIRE.get()
                ? BulletConfigRegistry.flame_topaz_balefire : BulletConfigRegistry.flame_topaz_diesel;
        spawnBullet(bullet, Math.min(flammable.getHeatEnergy() / 500000F, 20F));
        level.playSound(null, worldPosition, ModSounds.FLAMETHROWER_SHOOT.get(), SoundSource.BLOCKS,
                2F, 1F + level.random.nextFloat() * 0.5F);
        setChanged();
    }

    @Override public void serialize(ByteBuf buffer) { super.serialize(buffer); fuel.serialize(buffer); }
    @Override public void deserialize(ByteBuf buffer) { super.deserialize(buffer); fuel.deserialize(buffer); }
    @Override protected void saveAdditional(CompoundTag tag) { super.saveAdditional(tag); fuel.writeToNBT(tag, "Fuel"); }
    @Override public void load(CompoundTag tag) { super.load(tag); if (tag.contains("Fuel")) fuel.readFromNBT(tag, "Fuel"); }
}
