package com.hbm.tileentity.machine;

import com.hbm.api.energy.IBatteryItem;
import com.hbm.api.energy.IEnergyReceiver;
import com.hbm.items.ModItems;
import com.hbm.tileentity.ModTileEntity;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Library;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

public class TileEntityForceField extends TileEntityMachineBase implements IEnergyReceiver, MenuProvider, com.hbm.tileentity.IConfigurableMachine {
    public int health=100,maxHealth=100,powerCons=1000,cooldown,blink;
    public long power;
    public float radius=16;
    public boolean isOn;
    public int color=0x0000FF;
    public static int baseCon=1000,radCon=500,shCon=250;
    public static long maxPower=1000000;
    public static int baseRadius=16,radUpgrade=16,shUpgrade=50;
    public static double cooldownModif=1,healthRegenModif=1;

    private final ItemStackHandler inventory=new ItemStackHandler(3){
        @Override protected void onContentsChanged(int slot){setChanged();}
    };
    private final IItemHandler automation=new IItemHandler(){
        @Override public int getSlots(){return 1;}
        @Override public ItemStack getStackInSlot(int slot){return slot==0?inventory.getStackInSlot(0):ItemStack.EMPTY;}
        @Override public ItemStack insertItem(int slot,ItemStack stack,boolean simulate){
            return isItemValid(slot,stack)?inventory.insertItem(0,stack,simulate):stack;
        }
        @Override public ItemStack extractItem(int slot,int amount,boolean simulate){return ItemStack.EMPTY;}
        @Override public int getSlotLimit(int slot){return slot==0?inventory.getSlotLimit(0):0;}
        @Override public boolean isItemValid(int slot,ItemStack stack){return slot==0 && stack.getItem() instanceof IBatteryItem;}
    };
    private LazyOptional<IItemHandler> itemCap=LazyOptional.of(()->automation);

    public TileEntityForceField(BlockPos pos,BlockState state){super(ModTileEntity.MACHINE_FORCEFIELD.get(),pos,state);}
    public ItemStackHandler getItemHandler(){return inventory;}
    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap,Direction side){
        if(cap==ForgeCapabilities.ITEM_HANDLER)return itemCap.cast();
        return super.getCapability(cap,side);
    }
    @Override public void invalidateCaps(){super.invalidateCaps();itemCap.invalidate();}
    @Override public void reviveCaps(){super.reviveCaps();itemCap=LazyOptional.of(()->automation);}
    @Override public long getPower(){return power;}
    @Override public long getMaxPower(){return maxPower;}
    @Override public void setPower(long value){power=Math.max(0,Math.min(value,maxPower));setChanged();}
    @Override public boolean canConnect(Direction side){return side!=null && side!=Direction.UP;}

    public void tick(){
        if(level==null || level.isClientSide)return;
        if(level.getGameTime()%20==0)
            for(Direction dir:Direction.values())if(canConnect(dir))trySubscribe(level,worldPosition.relative(dir),dir);
        power=Library.chargeTEFromItems(inventory,0,power,maxPower);
        int r=inventory.getStackInSlot(1).is(ModItems.UPGRADE_RADIUS.get())?inventory.getStackInSlot(1).getCount():0;
        int h=inventory.getStackInSlot(2).is(ModItems.UPGRADE_HEALTH.get())?inventory.getStackInSlot(2).getCount():0;
        radius=baseRadius+r*radUpgrade;
        maxHealth=100+h*shUpgrade;
        powerCons=baseCon+r*radCon+h*shCon;
        if(blink>0){blink--;color=0xFF0000;}else color=0x00FF00;
        if(cooldown>0)cooldown--;
        else if(health<maxHealth)health+=(int)((maxHealth/100)*healthRegenModif);
        health=Math.min(health,maxHealth);
        if(isOn && cooldown==0 && health>0 && power>=powerCons){
            doField();
            power-=powerCons;
        }else{
            outside.clear();
            inside.clear();
        }
        if(power<powerCons)power=0;
        setChanged();
        networkPackNT(500);
    }

    private java.util.Set<net.minecraft.world.entity.Entity> outside=new java.util.HashSet<>();
    private java.util.Set<net.minecraft.world.entity.Entity> inside=new java.util.HashSet<>();

    private void doField(){
        var oldOutside=outside;
        var oldInside=inside;
        outside=new java.util.HashSet<>();
        inside=new java.util.HashSet<>();
        var center=net.minecraft.world.phys.Vec3.atCenterOf(worldPosition);
        var bounds=new net.minecraft.world.phys.AABB(center,center).inflate(radius+25);
        for(var entity:level.getEntities((net.minecraft.world.entity.Entity)null,bounds,e->!(e instanceof Player))){
            var delta=entity.position().subtract(center);
            boolean out=delta.lengthSqr()>radius*radius;
            boolean entering=oldOutside.contains(entity)&&!out;
            boolean leaving=oldInside.contains(entity)&&out;
            if(entering||leaving){
                var normal=delta.normalize();
                if(normal.lengthSqr()==0)normal=entity.getDeltaMovement().normalize();
                if(normal.lengthSqr()==0)normal=new net.minecraft.world.phys.Vec3(1,0,0);
                double speed=entity.getDeltaMovement().length();
                var motion=normal.scale(entering?speed:-speed);
                var target=center.add(normal.scale(entering?radius+1:radius-1)).subtract(motion);
                entity.moveTo(target.x,target.y,target.z,0,0);
                entity.setDeltaMovement(motion);
                entity.hurtMarked=true;
                if(!entering || !muffled) level.playSound(null,entity.getX(),entity.getY(),entity.getZ(),com.hbm.sound.ModSounds.SPARK_SHOOT.get(),net.minecraft.sounds.SoundSource.PLAYERS,2.5F,1F);
                double displacement=entity.position().distanceTo(new net.minecraft.world.phys.Vec3(entity.xo,entity.yo,entity.zo));
                double effective=speed==0?displacement:displacement==0?speed:Math.min(speed,displacement);
                damageField((int)(entity.getBbHeight()*entity.getBbWidth()*entity.getBbWidth()*effective*50));
                out=entering;
            }
            (out?outside:inside).add(entity);
        }
    }

    private void damageField(int amount){
        health-=amount;
        if(amount>=maxHealth/250)blink=5;
        if(health<=0){
            health=0;
            cooldown=(int)(100+radius*cooldownModif);
        }
    }

    @Override public String getConfigName(){return "forcefield";}
    @Override public void readIfPresent(com.google.gson.JsonObject obj){
        maxPower=com.hbm.tileentity.IConfigurableMachine.grab(obj,"L:powerCap",maxPower);
        baseCon=com.hbm.tileentity.IConfigurableMachine.grab(obj,"I:baseConsumption",baseCon);
        radCon=com.hbm.tileentity.IConfigurableMachine.grab(obj,"I:radiusConsumption",radCon);
        shCon=com.hbm.tileentity.IConfigurableMachine.grab(obj,"I:shieldConsumption",shCon);
        baseRadius=com.hbm.tileentity.IConfigurableMachine.grab(obj,"I:baseRadius",baseRadius);
        radUpgrade=com.hbm.tileentity.IConfigurableMachine.grab(obj,"I:radiusUpgrade",radUpgrade);
        shUpgrade=com.hbm.tileentity.IConfigurableMachine.grab(obj,"I:shieldUpgrade",shUpgrade);
        cooldownModif=com.hbm.tileentity.IConfigurableMachine.grab(obj,"D:cooldownModifier",cooldownModif);
        healthRegenModif=com.hbm.tileentity.IConfigurableMachine.grab(obj,"D:healthRegenModifier",healthRegenModif);
    }
    @Override public void writeConfig(com.google.gson.stream.JsonWriter writer) throws java.io.IOException {
        writer.name("L:powerCap").value(maxPower);
        writer.name("I:baseConsumption").value(baseCon);
        writer.name("I:radiusConsumption").value(radCon);
        writer.name("I:shieldConsumption").value(shCon);
        writer.name("I:baseRadius").value(baseRadius);
        writer.name("I:radiusUpgrade").value(radUpgrade);
        writer.name("I:shieldUpgrade").value(shUpgrade);
        writer.name("D:cooldownModifier").value(cooldownModif);
        writer.name("D:healthRegenModifier").value(healthRegenModif);
    }
    @Override public void saveAdditional(net.minecraft.nbt.CompoundTag tag){
        super.saveAdditional(tag);
        tag.putLong("powerTime",power);
        tag.putInt("health",health);
        tag.putInt("maxHealth",maxHealth);
        tag.putInt("cooldown",cooldown);
        tag.putInt("blink",blink);
        tag.putFloat("radius",radius);
        tag.putBoolean("isOn",isOn);
        tag.put("inventory",inventory.serializeNBT());
    }
    @Override public void load(net.minecraft.nbt.CompoundTag tag){
        super.load(tag);
        if(tag.contains("powerTime"))power=tag.getLong("powerTime");
        if(tag.contains("health"))health=tag.getInt("health");
        if(tag.contains("maxHealth"))maxHealth=tag.getInt("maxHealth");
        if(tag.contains("cooldown"))cooldown=tag.getInt("cooldown");
        if(tag.contains("blink"))blink=tag.getInt("blink");
        if(tag.contains("radius"))radius=tag.getFloat("radius");
        if(tag.contains("isOn"))isOn=tag.getBoolean("isOn");
        if(tag.contains("inventory"))inventory.deserializeNBT(tag.getCompound("inventory"));
        outside.clear();
        inside.clear();
    }
    @Override public void serialize(io.netty.buffer.ByteBuf buf){
        super.serialize(buf);
        buf.writeFloat(radius);
        buf.writeInt(health);
        buf.writeInt(maxHealth);
        buf.writeLong(power);
        buf.writeBoolean(isOn);
        buf.writeInt(color);
        buf.writeInt(cooldown);
        buf.writeInt(powerCons);
    }
    @Override public void deserialize(io.netty.buffer.ByteBuf buf){
        super.deserialize(buf);
        radius=buf.readFloat();
        health=buf.readInt();
        maxHealth=buf.readInt();
        power=buf.readLong();
        isOn=buf.readBoolean();
        color=buf.readInt();
        cooldown=buf.readInt();
        powerCons=buf.readInt();
    }
    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox(){
        return new net.minecraft.world.phys.AABB(worldPosition).inflate(Math.max(2,radius+1));
    }

    public int getHealthScaled(int scale){return maxHealth>0?health*scale/maxHealth:0;}
    public long getPowerScaled(long scale){return maxPower>0?power*scale/maxPower:0;}
    @Override public Component getDisplayName(){return Component.translatable("container.forceField");}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inv,Player player){
        return new com.hbm.inventory.container.ContainerForceField(id,inv,worldPosition);
    }
}
