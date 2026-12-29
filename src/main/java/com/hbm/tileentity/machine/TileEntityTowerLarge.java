package com.hbm.tileentity.machine;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import java.io.IOException;

/** HBM cooling tower: shared spent-steam to water conversion with its own tank sizes. */
public class TileEntityTowerLarge extends TileEntityCondenser {
    public static int inputTankSize = 10000;
    public static int outputTankSize = 10000;

    public TileEntityTowerLarge(BlockPos pos, BlockState state) {
        super(ModTileEntity.TOWER_LARGE.get(), pos, state, inputTankSize, outputTankSize);
    }

    @Override public String getConfigName() { return "condenserTowerLarge"; }
    @Override public void readIfPresent(JsonObject obj) {
        inputTankSize = IConfigurableMachine.grab(obj, "I:inputTankSize", inputTankSize);
        outputTankSize = IConfigurableMachine.grab(obj, "I:outputTankSize", outputTankSize);
    }
    @Override public void writeConfig(JsonWriter writer) throws IOException {
        writer.name("I:inputTankSize").value(inputTankSize);
        writer.name("I:outputTankSize").value(outputTankSize);
    }

    @Override public void tick() {
        if (level != null && level.isClientSide) {
            if (waterTimer > 0 && level.getGameTime() % 4 == 0) {


                CompoundTag data = new CompoundTag();

                data.putString("type", "tower");
                data.putFloat("lift", 0.5F);
                data.putFloat("base", 1F);
                data.putFloat("max", 10F);
                data.putInt("life", 750 + level.random.nextInt(250));

                data.putDouble("posX", worldPosition.getX() + 0.5 + level.random.nextDouble() * 3 - 1.5);
                data.putDouble("posZ", worldPosition.getZ() + 0.5 + level.random.nextDouble() * 3 - 1.5);
                data.putDouble("posY", worldPosition.getY() + 1);

                MainRegistry.proxy.effectNT(data);
            }
            return;
        }
        super.tick();
    }

    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return new net.minecraft.world.phys.AABB(
                worldPosition.getX() - 4, worldPosition.getY(), worldPosition.getZ() - 4,
                worldPosition.getX() + 5, worldPosition.getY() + 13, worldPosition.getZ() + 5);
    }


}
