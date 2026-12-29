package com.hbm.tileentity.machine.fusion;

import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.api.energy.IBatteryItem;
import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.inventory.recipes.PlasmaForgeRecipe;
import com.hbm.inventory.recipes.PlasmaForgeRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.uninos.networkproviders.*;
import com.hbm.util.Library;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

public final class TileEntityFusionPlasmaForge extends TileEntityFusionFluidConsumer implements IEnergyReceiver, net.minecraft.world.MenuProvider {
    private final FusionNodePort<PlasmaNetwork> inputPort = new FusionNodePort<>(PlasmaNetworkProvider.INSTANCE);
    private final FusionNodePort<PlasmaNetwork> outputPort = new FusionNodePort<>(PlasmaNetworkProvider.INSTANCE);
    private PlasmaNetwork inputNet, outputNet;
    private double pendingFlux;
    private float pendingR, pendingG, pendingB;
    public float plasmaRed, plasmaGreen, plasmaBlue;
    public long power, maxPower = 10000000;
    public int booster, maxBooster;
    public boolean didProcess, connected;
    public double ring, prevRing, ringTarget;
    private int ringDelay;
    public final ForgeArm striker=new ForgeArm(true), jet=new ForgeArm(false);
    public static final class ForgeArm {
        public final double[] angles, previous, target;
        private final boolean striker;
        private int stage, delay;
        ForgeArm(boolean striker){
            this.striker=striker;int n=striker?6:4;
            angles=new double[n];previous=new double[n];target=new double[n];
        }
        void tick(boolean active,net.minecraft.util.RandomSource random){
            System.arraycopy(angles,0,previous,0,angles.length);
            if(!active){java.util.Arrays.fill(target,0);stage=0;delay=0;}
            if(delay>0){delay--;return;}
            boolean arrived=true;
            for(int i=0;i<angles.length;i++){
                double delta=target[i]-angles[i],speed=i>=4?.5:15;
                angles[i]+=Math.copySign(Math.min(Math.abs(delta),speed),delta);
                if(angles[i]!=target[i])arrived=false;
            }
            if(!active||!arrived)return;
            if(!striker||stage==0){
                double[][] positions=striker?new double[][]{{20,-30,-20,30},{45,-80,15,30},{30,-45,-10,30},{15,-20,-30,30},{0,10,-55,30}}:
                    new double[][]{{10,45,-120},{20,45,-140},{0,30,-80},{0,40,-100},{30,50,-160}};
                var p=positions[random.nextInt(positions.length)];
                System.arraycopy(p,0,target,0,p.length);
                stage=striker?1:0;delay=striker?10:20+random.nextInt(3)*10;
            }else switch(stage){
                case 1 -> {target[4]=.5;stage=2;delay=5;}
                case 2 -> {target[4]=0;stage=3;}
                case 3 -> {target[5]=.5;stage=4;}
                case 4 -> {target[5]=0;stage=5;}
                case 5 -> {stage=random.nextInt(3)==0?0:1;}
                default -> stage=0;
            }
        }
        public double angle(int i,float partial){return previous[i]+(angles[i]-previous[i])*partial;}
    }
    private void tickAnimation(){
        prevRing=ring;
        if(didProcess){
            if(ring!=ringTarget){
                double delta=ringTarget-ring;
                ring+=Math.copySign(Math.min(2.5,Math.abs(delta)),delta);
                if(ring==ringTarget)ringDelay=100+level.random.nextInt(41);
            }else if(--ringDelay<=0)ringTarget+=(1+level.random.nextDouble())*60*(level.random.nextBoolean()?1:-1);
        }
        striker.tick(didProcess,level.random);jet.tick(didProcess,level.random);
        if(didProcess&&((striker.previous[4]<.5&&striker.angles[4]==.5)||(striker.previous[5]<.5&&striker.angles[5]==.5)))
            level.playLocalSound(worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5,
                com.hbm.sound.ModSounds.BOLTGUN.get(),net.minecraft.sounds.SoundSource.BLOCKS,.25F,1.25F,false);
    }
    public String selectedRecipe = "";
    private final ModuleMachinePlasma module = new ModuleMachinePlasma();
    private final ItemStackHandler inventory = new ItemStackHandler(16) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            if(slot==0) return stack.getItem() instanceof IBatteryItem;
            if(slot==1) return stack.getItem() instanceof ItemBlueprints;
            if(slot==2) return boosterTicks(stack)>0;
            return slot>=3 && slot<15;
        }
    };
    public TileEntityFusionPlasmaForge(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type,pos,state,Fluids.NONE.get(),Fluids.NONE.get(),16000);
    }
    @Override public net.minecraft.network.chat.Component getDisplayName(){return getBlockState().getBlock().getName();}
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id,net.minecraft.world.entity.player.Inventory inv,net.minecraft.world.entity.player.Player player){
        return new com.hbm.inventory.container.ContainerFusionPlasmaForge(id,inv,this);
    }
    private final net.minecraftforge.items.IItemHandler automation=new net.minecraftforge.items.IItemHandler(){
        public int getSlots(){return 14;}
        public ItemStack getStackInSlot(int slot){return inventory.getStackInSlot(slot+2);}
        public ItemStack insertItem(int slot,ItemStack stack,boolean simulate){return slot<13?inventory.insertItem(slot+2,stack,simulate):stack;}
        public ItemStack extractItem(int slot,int amount,boolean simulate){return slot==13?inventory.extractItem(15,amount,simulate):ItemStack.EMPTY;}
        public int getSlotLimit(int slot){return inventory.getSlotLimit(slot+2);}
        public boolean isItemValid(int slot,ItemStack stack){return slot<13&&inventory.isItemValid(slot+2,stack);}
    };
    private net.minecraftforge.common.util.LazyOptional<net.minecraftforge.items.IItemHandler> itemCap=net.minecraftforge.common.util.LazyOptional.of(()->automation);
    @Override public <T> net.minecraftforge.common.util.LazyOptional<T> getCapability(net.minecraftforge.common.capabilities.Capability<T> cap,Direction side){
        if(cap==net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER)return itemCap.cast();
        return super.getCapability(cap,side);
    }
    @Override public void invalidateCaps(){super.invalidateCaps();itemCap.invalidate();}
    @Override public void reviveCaps(){super.reviveCaps();itemCap=net.minecraftforge.common.util.LazyOptional.of(()->automation);}
    public ItemStackHandler getInventory(){return inventory;}
    public double getProgress(){return module.progress;}
    public PlasmaForgeRecipe getRecipe(){return PlasmaForgeRecipes.INSTANCE.recipeNameMap.get(selectedRecipe);}
    public boolean selectRecipe(String id){
        if(!serverActive() || id==null || id.length()>512)return false;
        var recipe=PlasmaForgeRecipes.INSTANCE.recipeNameMap.get(id);
        if(!id.isEmpty() && (recipe==null || recipe.isPooled() && !recipe.isPartOfPool(ItemBlueprints.grabPool(inventory.getStackInSlot(1)))))return false;
        if(!id.equals(selectedRecipe)){selectedRecipe=id;module.progress=0;didProcess=false;setChanged();}
        return true;
    }
    private static int boosterTicks(ItemStack s){
        if(s.is(ModItems.NUGGET_CO60.get()))return 20;
        if(s.is(ModItems.BILLET_CO60.get()))return 120;
        if(s.is(ModItems.INGOT_CO60.get()))return 200;
        if(s.is(ModItems.NUGGET_SR90.get())||s.is(ModItems.POWDER_SR90_TINY.get()))return 40;
        if(s.is(ModItems.BILLET_SR90.get()))return 240;
        if(s.is(ModItems.INGOT_SR90.get())||s.is(ModItems.POWDER_SR90.get()))return 400;
        if(s.is(ModItems.NUGGET_AU198.get())||s.is(ModItems.POWDER_I131_TINY.get())||s.is(ModItems.POWDER_XE135_TINY.get()))return 60;
        if(s.is(ModItems.BILLET_AU198.get()))return 360;
        if(s.is(ModItems.INGOT_AU198.get())||s.is(ModItems.POWDER_AU198.get())||s.is(ModItems.POWDER_I131.get())||s.is(ModItems.POWDER_XE135.get()))return 600;
        if(s.is(ModItems.POWDER_CS137_TINY.get()))return 50;
        if(s.is(ModItems.POWDER_CS137.get()))return 500;
        return 0;
    }
    @Override protected int plasmaDistance(){return 5;}
    @Override protected void connectPlasma(){
        Direction side=getBlockState().getValue(BlockDummyable.FACING).getClockWise();
        inputNet=inputPort.update(level,worldPosition.above(2).relative(side,5),side);
        outputNet=outputPort.update(level,worldPosition.above(2).relative(side.getOpposite(),5),side.getOpposite());
        if(inputNet!=null)inputNet.addReceiver(this);
        if(outputNet!=null)outputNet.addProvider(this);
    }
    @Override public void receiveFusionPower(long p,double flux,float r,float g,float b){
        if(!serverActive()||p<=0)return;
        super.receiveFusionPower(p,flux,r,g,b);
        pendingFlux=Double.isFinite(flux)?Math.max(0,flux):0;
        pendingR=r;pendingG=g;pendingB=b;
    }
    @Override public long getPower(){return power;}
    @Override public long getMaxPower(){return maxPower;}
    @Override public void setPower(long p){power=Math.max(0,Math.min(p,maxPower));setChanged();}
    @Override public long transferPower(long p){if(p<=0)return p;long n=Math.min(p,maxPower-power);setPower(power+n);return p-n;}
    @Override public long getDemand(FluidTypeHBM type,int pressure){return type==Fluids.NONE.get()?0:super.getDemand(type,pressure);}
    @Override public void tick(){
        if(level!=null&&level.isClientSide){tickAnimation();return;}
        if(!serverActive())return;
        connectPlasma();consumePlasma();
        double flux=pendingFlux;pendingFlux=0;
        plasmaRed=pendingR;plasmaGreen=pendingG;plasmaBlue=pendingB;
        var recipe=getRecipe();
        if(recipe!=null){
            maxPower=Math.max(power,Math.max(100000,recipe.power*100));
            if(recipe.inputFluid!=null&&recipe.inputFluid.length>0&&tanks[0].getFill()==0)tanks[0].setType(recipe.inputFluid[0].type);
        }
        power=Library.chargeTEFromItems(inventory,0,power,maxPower);
        for(var port:getPortConnections())if(level.hasChunkAt(port.pos()))trySubscribe(level,port.pos(),port.dir());
        updatePorts();
        if(booster<=0){
            int ticks=boosterTicks(inventory.getStackInSlot(2));
            if(ticks>0){booster=maxBooster=ticks;inventory.extractItem(2,1,false);}
        }
        power=module.update(recipe,inventory,tanks,power,plasmaEnergy,booster>0);
        didProcess=module.didProcess;
        if(didProcess&&booster>0)booster--;
        connected=false;
        if(outputNet!=null&&outputNet!=inputNet){
            long forwarded=plasmaEnergy-plasmaEnergy/4;
            for(var receiver:outputNet.activeReceivers())if(receiver!=this){
                connected=true;
                if(forwarded>0)receiver.receiveFusionPower(forwarded,flux,plasmaRed,plasmaGreen,plasmaBlue);
            }
        }
        setChanged();networkPackNT(100);
    }
    private void detach(){inputPort.detach(level);outputPort.detach(level);inputNet=outputNet=null;}
    @Override public void onChunkUnloaded(){detach();super.onChunkUnloaded();}
    @Override public void setRemoved(){detach();super.setRemoved();}
    @Override protected void saveAdditional(CompoundTag tag){
        super.saveAdditional(tag);tag.put("inventory",inventory.serializeNBT());tag.putLong("power",power);
        tag.putLong("maxPower",maxPower);tag.putInt("booster",booster);tag.putInt("maxBooster",maxBooster);
        tag.putString("recipe",selectedRecipe);tag.putDouble("progress",module.progress);
    }
    @Override public void load(CompoundTag tag){
        super.load(tag);var inv=tag.getCompound("inventory");inv.putInt("Size",16);inventory.deserializeNBT(inv);
        power=Math.max(0,tag.getLong("power"));maxPower=Math.max(power,Math.max(100000,tag.getLong("maxPower")));
        maxBooster=Math.max(0,tag.getInt("maxBooster"));booster=Math.max(0,Math.min(maxBooster,tag.getInt("booster")));
        selectedRecipe=tag.getString("recipe");var r=getRecipe();double p=tag.getDouble("progress");
        module.progress=r!=null&&Double.isFinite(p)&&p>=0&&p<r.duration?p:0;
    }
    @Override public void serialize(ByteBuf buf){
        super.serialize(buf);buf.writeLong(power);buf.writeLong(maxPower);buf.writeInt(booster);buf.writeInt(maxBooster);
        buf.writeBoolean(didProcess);buf.writeBoolean(connected);buf.writeFloat(plasmaRed);buf.writeFloat(plasmaGreen);buf.writeFloat(plasmaBlue);
        new FriendlyByteBuf(buf).writeUtf(selectedRecipe,512);buf.writeDouble(module.progress);
    }
    @Override public void deserialize(ByteBuf buf){
        super.deserialize(buf);power=buf.readLong();maxPower=buf.readLong();booster=buf.readInt();maxBooster=buf.readInt();
        didProcess=buf.readBoolean();connected=buf.readBoolean();plasmaRed=buf.readFloat();plasmaGreen=buf.readFloat();plasmaBlue=buf.readFloat();
        selectedRecipe=new FriendlyByteBuf(buf).readUtf(512);module.progress=buf.readDouble();
    }
}
