package com.hbm.tileentity.machine;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.util.Library.PosDir;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import java.io.IOException;

public class TileEntityMachineRadarLarge extends TileEntityMachineRadarNT {
    public static int radarLargeRange = 3000;
    public TileEntityMachineRadarLarge(BlockPos pos, BlockState state) {
        super(ModTileEntity.MACHINE_RADAR_LARGE.get(),pos,state);
    }
    @Override public String getConfigName(){return "radar_large";}
    @Override public void readIfPresent(JsonObject obj){
        radarLargeRange=IConfigurableMachine.grab(obj,"I:radarLargeRange",radarLargeRange);
    }
    @Override public void writeConfig(JsonWriter writer) throws IOException {
        writer.name("I:radarLargeRange").value(radarLargeRange);
    }
    @Override public int getRange(){return radarLargeRange;}
    @Override public PosDir[] getConPos(){return getPortConnections().toArray(PosDir[]::new);}
    @Override public AABB getRenderBoundingBox(){
        return new AABB(worldPosition.offset(-5,0,-5),worldPosition.offset(6,10,6));
    }
}
