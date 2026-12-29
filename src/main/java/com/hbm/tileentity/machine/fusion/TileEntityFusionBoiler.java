package com.hbm.tileentity.machine.fusion;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class TileEntityFusionBoiler extends TileEntityFusionFluidConsumer {
    public TileEntityFusionBoiler(BlockEntityType<?> type,BlockPos pos,BlockState state){
        super(type,pos,state,Fluids.WATER.get(),Fluids.SUPERHOTSTEAM.get(),32000);
    }
    @Override protected int plasmaDistance(){return 4;}
    @Override public void tick(){
        if(!serverActive())return;
        connectPlasma();updatePorts();consumePlasma();
        var trait=Fluids.WATER.get().getTrait(FT_Heatable.class);
        if(plasmaEnergy>0 && trait!=null){
            int heat=trait.getFirstStep().heatReq;
            if(heat>0){
                int cycles=(int)Math.min(plasmaEnergy/heat,Math.min(tanks[0].getFill(),tanks[1].getMaxFill()-tanks[1].getFill()));
                if(cycles>0){tanks[0].setFill(tanks[0].getFill()-cycles);tanks[1].setFill(tanks[1].getFill()+cycles);setChanged();if(level.random.nextInt(200)==0)level.playSound(null,worldPosition.getX()+.5,worldPosition.getY()+2,worldPosition.getZ()+.5,com.hbm.sound.ModSounds.BOILER_GROAN.get(),net.minecraft.sounds.SoundSource.BLOCKS,2.5F,1F);}
            }
        }
        networkPackNT(50);
    }
}
