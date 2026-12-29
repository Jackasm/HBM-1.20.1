package com.hbm.tileentity.machine.fusion;
import com.hbm.sound.AudioWrapper;
import com.hbm.sound.SoundHelper;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.entity.BlockEntity;

final class FusionLoopSound {
    private AudioWrapper audio;
    private float speed;
    void tick(BlockEntity tile,SoundEvent event,float target,float step,float height,float range,float cutoff){
        var level=tile.getLevel();
        if(level==null||!level.isClientSide)return;
        speed+=Math.copySign(Math.min(step,Math.abs(target-speed)),target-speed);
        var p=tile.getBlockPos();
        float x=p.getX()+.5F,y=p.getY()+height,z=p.getZ()+.5F;
        if(speed<=0||level.getNearestPlayer(x,y,z,cutoff,false)==null){stop();return;}
        if(audio==null){
            audio=SoundHelper.createLoopedSound(event,x,y,z,speed,range,Math.max(.05F,speed),20);
            audio.startSound();
        }else{
            audio.updateVolume(speed);audio.updatePitch(Math.max(.05F,speed));audio.keepAlive();
        }
    }
    void stop(){if(audio!=null){audio.stopSound();audio=null;}}
}
