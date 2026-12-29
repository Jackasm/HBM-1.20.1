package com.hbm_addons.test;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.MachineWoodBurner;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.tileentity.machine.TileEntityMachineWoodBurner;
import com.hbm.util.ResLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

/** Серверная проверка полного цикла дровяного генератора и его портов. */
public final class WoodBurnerTestRunner extends TestRunner {
    public WoodBurnerTestRunner(ServerLevel level,String scenario) { super(level,scenario); }
    @Override public boolean tick(MinecraftServer server) {
        BlockPos core=new BlockPos(8,170,8);
        clearArea(core,5,8,5);
        var block=(MachineWoodBurner)ModBlocks.MACHINE_WOOD_BURNER.get();
        var operator=new net.minecraftforge.common.util.FakePlayer(level,new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"wood_test"));
        operator.setYRot(0);
        for(BlockPos floor:BlockPos.betweenClosed(core.offset(-3,-1,-3),core.offset(3,-1,3))) level.setBlockAndUpdate(floor,Blocks.STONE.defaultBlockState());
        var item=new ItemStack(com.hbm.items.ModItems.MACHINE_WOOD_BURNER_ITEM.get());
        operator.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,item);
        operator.setPos(core.getX()+.5,core.getY(),core.getZ()-1.5);
        var hit=new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(core.below()).add(0,.5,0),Direction.UP,core.below(),false);
        for(int attempt=0;attempt<3 && !(level.getBlockEntity(core) instanceof TileEntityMachineWoodBurner);attempt++) {
            level.setBlockAndUpdate(core.below(),Blocks.STONE.defaultBlockState());
            info("placement_"+attempt,item.getItem().useOn(new net.minecraft.world.item.context.UseOnContext(operator,net.minecraft.world.InteractionHand.MAIN_HAND,hit)));
        }
        info("core_state",level.getBlockState(core));
        if(!(level.getBlockEntity(core) instanceof TileEntityMachineWoodBurner te)) { check("placed_core",false); finish(false); return true; }
        check("placed_full_shape",block.getFilledPositions(core,te.getBlockState().getValue(MachineWoodBurner.FACING)).stream().allMatch(p->level.getBlockState(p).is(block)));
        check("two_inventory_energy_fluid_ports",block.getPortPositions(core,te.getBlockState().getValue(MachineWoodBurner.FACING)).stream().allMatch(p->level.getBlockEntity(p) instanceof com.hbm.tileentity.TileEntityProxyCombo));
        for(Direction dir:Direction.Plane.HORIZONTAL) {
            check("two_ports_"+dir,block.getPortConnections(core,dir).size()==2);
            check("ports_inside_shape_"+dir,block.getFilledPositions(core,dir).containsAll(block.getPortPositions(core,dir)));
        }
        check("recipe_registered",level.getRecipeManager().byKey(ResLocation.ResLocation("machines/machine_wood_burner")).isPresent());
        check("log_bonus",TileEntityMachineWoodBurner.getFuelTime(new ItemStack(Items.OAK_LOG))==1200);
        check("plank_bonus",TileEntityMachineWoodBurner.getFuelTime(new ItemStack(Items.OAK_PLANKS))==600);
        check("coal_time",TileEntityMachineWoodBurner.getFuelTime(new ItemStack(Items.COAL))==1600);
        var inv=te.getItemHandler(); inv.setStackInSlot(0,new ItemStack(Items.OAK_LOG,2));
        te.tick(); check("off_preloads_once",te.burnTime==1200 && te.power==0 && inv.getStackInSlot(0).getCount()==1);
        te.tick(); check("off_pauses",te.burnTime==1200 && inv.getStackInSlot(0).getCount()==1);
        var menu=new com.hbm.inventory.container.ContainerWoodBurner(1,operator.getInventory(),te);
        check("menu_toggle",menu.clickMenuButton(operator,0) && te.isOn);
        te.tick(); check("solid_generation",te.burnTime==1199 && te.power==100 && te.powerGen==100);
        te.power=te.maxPower; te.tick(); check("full_buffer_pauses",te.burnTime==1199);
        te.power=te.maxPower-1; te.tick(); check("caps_at_capacity",te.power==te.maxPower && te.burnTime==1198);
        te.burnTime=0; te.tick(); check("wood_ash",!inv.getStackInSlot(1).isEmpty() && te.saveWithoutMetadata().getLongArray("ash")[0]==400);
        var external=te.getCapability(ForgeCapabilities.ITEM_HANDLER,Direction.UP).orElseThrow(()->new AssertionError("inventory"));
        check("automation_two_slots",external.getSlots()==2);
        check("cannot_extract_fuel",external.extractItem(0,64,false).isEmpty());
        check("cannot_insert_ash",external.insertItem(1,new ItemStack(Items.STONE),false).is(Items.STONE));
        check("can_extract_ash",!external.extractItem(1,1,false).isEmpty());
        inv.setStackInSlot(0,new ItemStack(Items.LAVA_BUCKET)); te.burnTime=0; te.tick();
        check("fuel_container_returned",inv.getStackInSlot(0).is(Items.BUCKET));
        check("solid_slots",menu.getSlot(0).isActive() && menu.getSlot(1).isActive() && !menu.getSlot(2).isActive() && !menu.getSlot(3).isActive() && !menu.getSlot(4).isActive() && menu.getSlot(5).isActive());
        te.tank.setType(Fluids.WOODOIL.get()); te.tank.setFill(10);
        check("solid_rejects_fluid",te.getDemand(Fluids.WOODOIL.get(),0)==0 && te.transferFluid(Fluids.WOODOIL.get(),0,100)==100 && te.tank.getFill()==10);
        te.power=0; te.liquidBurn=true;
        check("liquid_slots",!menu.getSlot(0).isActive() && !menu.getSlot(1).isActive() && menu.getSlot(2).isActive() && menu.getSlot(3).isActive() && menu.getSlot(4).isActive() && menu.getSlot(5).isActive()); te.tank.setType(Fluids.WOODOIL.get()); te.tank.setFill(100);
        te.tick(); long expected=Fluids.WOODOIL.get().getTrait(FT_Flammable.class).getHeatEnergy()*2/2000L;
        check("liquid_generates_consumes_two",te.power==expected && te.tank.getFill()==98);
        te.tank.setFill(1); te.power=0; te.tick(); check("liquid_last_millibucket",te.tank.getFill()==0 && te.power==expected/2);
        te.tank.setType(Fluids.WATER.get()); te.tank.setFill(100); te.power=0; te.tick(); check("nonfuel_not_consumed",te.tank.getFill()==100 && te.power==0);
        te.tank.setType(Fluids.WOODOIL.get()); te.tank.setFill(100); te.power=te.maxPower; te.tick(); check("liquid_full_buffer_pauses",te.tank.getFill()==100);
        var restored=new TileEntityMachineWoodBurner(core,te.getBlockState()); restored.load(te.saveWithoutMetadata());
        check("saved_state",restored.power==te.power && restored.burnTime==te.burnTime && restored.maxBurnTime==te.maxBurnTime && restored.isOn==te.isOn && restored.liquidBurn && restored.tank.getFill()==100 && restored.getItemHandler().getStackInSlot(0).is(Items.BUCKET));
        check("saved_ash",java.util.Arrays.equals(restored.saveWithoutMetadata().getLongArray("ash"),te.saveWithoutMetadata().getLongArray("ash")));
        var sync=io.netty.buffer.Unpooled.buffer(); try { te.serialize(sync); restored.deserialize(sync); check("network_state",!sync.isReadable() && restored.power==te.power && restored.powerGen==te.powerGen); } finally { sync.release(); }
        operator.setPos(1000,170,1000); check("remote_control_rejected",!menu.clickMenuButton(operator,0));
        for(var port:block.getPortConnections(core,te.getBlockState().getValue(MachineWoodBurner.FACING))) {
            var battery = TestBatterySocket.receiver(level, port.pos(), port.dir().getOpposite());
                te.power=1000; te.isOn=false; te.tick(); check("real_receiver_"+port.pos().toShortString(),battery.getPower()>0 && te.power<1000);
            
            level.removeBlock(port.pos(),false);
        }
        for(var port:block.getPortConnections(core,te.getBlockState().getValue(MachineWoodBurner.FACING))) level.removeBlock(port.pos(),false);
        operator.setPos(core.getX()+.5,core.getY(),core.getZ()-1.5);
        te.tank.setType(Fluids.WOODOIL.get()); te.tank.setFill(0);
        var identifier=com.hbm.items.fluid.ItemFluidID.createForFluid(Fluids.WATER.get());
        inv.setStackInSlot(2,identifier); te.tick();
        check("fluid_id_changes_type",te.tank.getTankType()==Fluids.WATER.get());
        inv.setStackInSlot(2,ItemStack.EMPTY);
        te.tank.setType(Fluids.WOODOIL.get());
        check("fluid_transfer_selected_type",te.transferFluid(Fluids.WOODOIL.get(),0,100)==0 && te.tank.getFill()==100);
        check("fluid_transfer_rejects_other_type",te.transferFluid(Fluids.WATER.get(),0,100)==100 && te.tank.getFill()==100);
        var batteryItem=new ItemStack(com.hbm.items.ModItems.BATTERY_PACK_BATTERY_LEAD.get());
        var batteryApi=(com.hbm.api.energy.IBatteryItem)batteryItem.getItem(); batteryApi.setCharge(batteryItem,0);
        inv.setStackInSlot(5,batteryItem); te.power=1000; te.tick();
        check("charges_battery",batteryApi.getCharge(inv.getStackInSlot(5))>0 && te.power<1000);
        te.liquidBurn=false;
        inv.setStackInSlot(0,ItemStack.EMPTY);
        operator.getInventory().setItem(9,new ItemStack(Items.COAL,3));
        check("shift_click_fuel",!menu.quickMoveStack(operator,6).isEmpty() && inv.getStackInSlot(0).getCount()==3);
        var dropItems=new Item[]{Items.DIAMOND,Items.EMERALD,Items.LAPIS_LAZULI,Items.REDSTONE,Items.GOLD_INGOT,Items.IRON_INGOT};
        for(int i=0;i<6;i++) inv.setStackInSlot(i,new ItemStack(dropItems[i]));
        level.removeBlock(core,false);
        var drops=level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new net.minecraft.world.phys.AABB(core).inflate(4));
        for(var expectedItem:dropItems) check("drops_internal_"+expectedItem,drops.stream().filter(e->e.getItem().is(expectedItem)).mapToInt(e->e.getItem().getCount()).sum()==1);
        check("removes_all_dummies",block.getFilledPositions(core,te.getBlockState().getValue(MachineWoodBurner.FACING)).stream().noneMatch(p->level.getBlockState(p).is(block)));
        for(String path:new String[]{"models/block/machines/wood_burner.obj","textures/block/machines/wood_burner.png","textures/gui/generators/gui_wood_burner_alt.png"}) check("asset_"+path,getClass().getResource("/assets/hbm/"+path)!=null);
        finish(checks.stream().allMatch(c->c.pass)); return true;
    }
}
