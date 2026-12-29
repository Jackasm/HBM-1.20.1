package com.hbm.blocks.machine;
import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineRadarLarge;
import com.hbm.tileentity.machine.TileEntityMachineRadarNT;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

public class MachineRadarLarge extends BlockDummyable {
    public MachineRadarLarge(Properties properties){super(properties);}
    @Override public int[] getDimensions(){return new int[]{4,0,1,1,1,1};}
    @Override public int getZOffset(){return -1;}
    @Override public int[][] getAllPorts(Direction dir){
        return new int[][]{{1,0,0,Direction.EAST.ordinal()},{-1,0,0,Direction.WEST.ordinal()},
            {0,0,1,Direction.SOUTH.ordinal()},{0,0,-1,Direction.NORTH.ordinal()}};
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){
        if(isCore(state))return new TileEntityMachineRadarLarge(pos,state);
        if(isExtra(state))return new TileEntityProxyCombo(pos,state).setPower();
        return null;
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        if(!isCore(state))return null;
        return (l,p,s,t)->{if(t instanceof TileEntityMachineRadarLarge radar)radar.tick();};
    }
    @Override public InteractionResult use(BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
        if(pos.getY()<TileEntityMachineRadarNT.radarAltitude){
            if(!level.isClientSide)player.displayClientMessage(Component.translatable("radar.error.altitude").withStyle(net.minecraft.ChatFormatting.RED),true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.use(state,level,pos,player,hand,hit);
    }
    @Override public boolean isSignalSource(BlockState state){return true;}
    @Override public int getSignal(BlockState state,BlockGetter level,BlockPos pos,Direction direction){
        if(!isExtra(state))return 0;
        for(Direction side:Direction.Plane.HORIZONTAL){
            if(level.getBlockEntity(pos.relative(side)) instanceof TileEntityMachineRadarLarge radar)return radar.getRedPower();
        }
        return 0;
    }
    @Override public int getDirectSignal(BlockState state,BlockGetter level,BlockPos pos,Direction direction){return getSignal(state,level,pos,direction);}
    @Override protected void handleDrops(Level level,BlockPos pos,BlockState state){
        if(!level.isClientSide && level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOBLOCKDROPS)
            && level.getBlockEntity(pos) instanceof TileEntityMachineRadarLarge radar){
            var inv=radar.getInventory();
            for(int i=0;i<inv.getSlots();i++)if(!inv.getStackInSlot(i).isEmpty())
                net.minecraft.world.Containers.dropItemStack(level,pos.getX(),pos.getY(),pos.getZ(),inv.getStackInSlot(i));
        }
    }
    public static Properties createProperties(){return Properties.of().strength(5,10).noOcclusion().noLootTable();}
}
