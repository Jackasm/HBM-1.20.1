package com.hbm.entity.effect;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;

public class EntityCloudSolinium extends EntityCloudFleija implements IEntityAdditionalSpawnData {

    public EntityCloudSolinium(EntityType<?> type, Level level) {
        super(type, level);
    }

    public EntityCloudSolinium(EntityType<?> type, Level level, int maxAge) {
        super(type, level, maxAge);
    }

    @Override
    public void writeSpawnData(FriendlyByteBuf buffer) {
        buffer.writeVarInt(age);
    }

    @Override
    public void readSpawnData(FriendlyByteBuf buffer) {
        age = buffer.readVarInt();
    }
}
