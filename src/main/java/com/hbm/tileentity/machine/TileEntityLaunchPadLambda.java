package com.hbm.tileentity.machine;

import com.hbm.entity.missile.EntityRocketLambda;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class TileEntityLaunchPadLambda extends TileEntityLaunchPadSoyuz {
    public static final int FUEL_PER_LAUNCH = 24_000;
    private static final int COUNTDOWN_TICKS = 200;

    public TileEntityLaunchPadLambda(BlockPos pos, BlockState state) {
        super(ModTileEntity.LAUNCH_PAD_LAMBDA.get(), pos, state, Fluids.GASOLINE_LEADED.get(), Fluids.PEROXIDE.get(), 64_000);
    }

    @Override protected Item rocketItem() { return ModItems.MISSILE_LAMBDA.get(); }
    @Override protected int fuelPerLaunch() { return FUEL_PER_LAUNCH; }
    @Override protected int countdownTicks() { return COUNTDOWN_TICKS; }
    @Override protected boolean supportsOrbitalModule() { return false; }
    @Override protected boolean acceptsPayload(ItemStack stack) { return EntityRocketLambda.acceptsCargo(stack); }
    @Override public BlockPos launchPosition() { return worldPosition.above(2); }

    @Override
    protected boolean launchVehicle(ServerLevel level, ItemStack payload, int frequency, ItemStack module) {
        return EntityRocketLambda.launch(level, launchPosition(), payload, frequency);
    }
}
