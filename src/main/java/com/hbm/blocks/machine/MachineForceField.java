package com.hbm.blocks.machine;

import com.hbm.tileentity.machine.TileEntityForceField;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;

public class MachineForceField extends BaseEntityBlock {
    public MachineForceField(Properties properties){super(properties);}
    @Override public RenderShape getRenderShape(BlockState state){return RenderShape.INVISIBLE;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new TileEntityForceField(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return (l,p,s,t)->{if(t instanceof TileEntityForceField field)field.tick();};
    }
    @Override public InteractionResult use(BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
        if(!player.isShiftKeyDown() && player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof TileEntityForceField field)
            NetworkHooks.openScreen(server,field,pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override public void animateTick(BlockState state,Level level,BlockPos pos,RandomSource random){
        if(!(level.getBlockEntity(pos) instanceof TileEntityForceField field))return;
        if(field.cooldown<=0 && (!field.isOn || field.power<=0))return;
        var particle=field.cooldown>0?ParticleTypes.SMOKE:field.color==0xFF0000?ParticleTypes.LAVA:net.minecraft.core.particles.DustParticleOptions.REDSTONE;
        for(int i=0;i<4;i++)level.addParticle(particle,pos.getX()+random.nextFloat(),pos.getY()+2,pos.getZ()+random.nextFloat(),0,0,0);
    }
    @Override public void onRemove(BlockState state,Level level,BlockPos pos,BlockState replacement,boolean moving){
        if(!state.is(replacement.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof TileEntityForceField field){
            for(int i=0;i<field.getItemHandler().getSlots();i++)
                net.minecraft.world.Containers.dropItemStack(level,pos.getX(),pos.getY(),pos.getZ(),field.getItemHandler().getStackInSlot(i));
            level.updateNeighbourForOutputSignal(pos,this);
        }
        super.onRemove(state,level,pos,replacement,moving);
    }
    public static Properties createProperties(){return Properties.of().strength(5,10).noOcclusion().requiresCorrectToolForDrops();}
}
