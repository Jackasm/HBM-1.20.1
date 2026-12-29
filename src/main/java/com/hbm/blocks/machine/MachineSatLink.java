package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.items.ISatChip;
import com.hbm.items.ModItems;
import net.minecraft.world.item.ItemUtils;
import net.minecraftforge.items.ItemHandlerHelper;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineSatLink;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class MachineSatLink extends BlockDummyable implements com.hbm.blocks.ILookOverlay {
    public MachineSatLink(Properties properties){super(properties);}
    @Override public int[] getDimensions(){return new int[]{6,0,1,0,0,1};}
    @Override public int getZOffset(){return -1;}
    @Override public int[][] getAllPorts(Direction dir){
        return new int[][]{
            {1,0,0,Direction.EAST.ordinal()}, {1,0,-1,Direction.EAST.ordinal()},
            {0,0,0,Direction.WEST.ordinal()}, {0,0,-1,Direction.WEST.ordinal()},
            {0,0,0,Direction.SOUTH.ordinal()}, {1,0,0,Direction.SOUTH.ordinal()},
            {1,0,-1,Direction.NORTH.ordinal()}, {0,0,-1,Direction.NORTH.ordinal()}
        };
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){
        if(isCore(state))return new TileEntityMachineSatLink(pos,state);
        if(isExtra(state))return new TileEntityProxyCombo(pos,state);
        return null;
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        if(!isCore(state))return null;
        return (l,p,s,t)->{if(t instanceof TileEntityMachineSatLink station)station.tick();};
    }
    @Override public InteractionResult use(BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
        if (player.isShiftKeyDown()) return InteractionResult.PASS;
        var held = player.getItemInHand(hand);
        boolean blankDisk = held.is(ModItems.DRIVE_DISK_EMPTY.get());
        boolean requestAssembly = hand == InteractionHand.MAIN_HAND && held.isEmpty() && player.getOffhandItem().isEmpty();
        if (!requestAssembly && !blankDisk && !(held.getItem() instanceof ISatChip)) return InteractionResult.PASS;
        BlockPos core=findCore(level,pos);
        if(core==null || !(level.getBlockEntity(core) instanceof TileEntityMachineSatLink station))return InteractionResult.PASS;
        if (requestAssembly) {
            if (level.isClientSide) return InteractionResult.PASS;
            var result = station.takeOrbitalAssembly();
            if (result.isEmpty()) return InteractionResult.PASS;
            ItemHandlerHelper.giveItemToPlayer(player, result);
            return InteractionResult.CONSUME;
        }
        if (blankDisk) {
            if (!level.isClientSide) {
                var recorded = station.recordFlightData(held.copyWithCount(1));
                if (recorded.isEmpty()) {
                    player.displayClientMessage(Component.translatable("satlink.flight_data.unavailable"), true);
                } else {
                    player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, recorded, false));
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if(!level.isClientSide){
            station.freq=ISatChip.getFreq(player.getItemInHand(hand));
            station.setChanged();
            level.playSound(null,player.getX(),player.getY(),player.getZ(),com.hbm.sound.ModSounds.TECH_BLEEP.get(),net.minecraft.sounds.SoundSource.PLAYERS,1F,1F);
            player.sendSystemMessage(Component.translatable("satlink.frequency.set",station.freq).withStyle(ChatFormatting.YELLOW));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public java.util.List<com.hbm.render.overlay.OverlaySection> getSections(Level level,BlockPos pos,com.hbm.render.overlay.OverlayContext context){
        BlockPos core=findCore(level,pos);
        if(core==null || !(level.getBlockEntity(core) instanceof TileEntityMachineSatLink station))return java.util.List.of();
        var section=new com.hbm.render.overlay.OverlaySection(com.hbm.render.overlay.OverlaySection.Type.BLOCK_MAIN);
        section.setIcon(new net.minecraft.world.item.ItemStack(this));
        section.addLine(Component.translatable(getDescriptionId()).withStyle(ChatFormatting.YELLOW));
        section.addLine(Component.translatable("satlink.frequency",station.freq));
        section.addLine(Component.translatable("satlink.connected",Component.translatable(station.connected?"satlink.yes":"satlink.no").withStyle(station.connected?ChatFormatting.GREEN:ChatFormatting.RED)));
        for(var line:station.info)if(line!=null)section.addLine(line);
        return java.util.List.of(section);
    }
    public static Properties createProperties(){return Properties.of().strength(5,10).noOcclusion().noLootTable();}
}
