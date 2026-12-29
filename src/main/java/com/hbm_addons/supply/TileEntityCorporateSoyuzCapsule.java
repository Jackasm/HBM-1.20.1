package com.hbm_addons.supply;

import com.hbm_addons.intro.IntroSoyuzData;
import com.hbm_addons.main.AddonRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.UUID;

/** Контейнер доступен только через собственное меню. Capability и Container для воронок отсутствуют. */
public final class TileEntityCorporateSoyuzCapsule extends BlockEntity implements MenuProvider {
    private UUID delivery;
    public TileEntityCorporateSoyuzCapsule(BlockPos pos, BlockState state) {
        super(AddonRegistry.CORPORATE_SOYUZ_TILE.get(), pos, state);
    }
    public void bind(UUID id) { delivery = id; setChanged(); }
    public UUID delivery() { return delivery; }
    public SupplyCargo cargo() {
        if (!(level instanceof ServerLevel server) || !server.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)) return null;
        var data = IntroSoyuzData.get(server);
        return delivery != null && delivery.equals(data.delivery) && worldPosition.equals(data.landing) ? data.cargo : null;
    }
    public boolean owns(Player player) {
        return level instanceof ServerLevel server && cargo() != null
                && player.getUUID().equals(IntroSoyuzData.get(server).owner);
    }
    public void cargoChanged() {
        if (level instanceof ServerLevel server) IntroSoyuzData.get(server).setDirty();
        setChanged();
    }
    void teleportEffect(boolean sending) {
        if (!(level instanceof ServerLevel server)) return;
        var pos = getBlockPos();
        double x = pos.getX() + (sending ? .93 : .07);
        double y = pos.getY() + com.hbm_addons.intro.IntroSoyuzController.capsuleOffset(level, pos) + .75;
        double z = pos.getZ() + 1.15;
        var color = sending ? new org.joml.Vector3f(1F, .55F, .18F) : new org.joml.Vector3f(.28F, 1F, .75F);
        server.sendParticles(new net.minecraft.core.particles.DustParticleOptions(color, .9F),
                x, y, z, 22, .23, .18, .16, .025);
        server.sendParticles(net.minecraft.core.particles.ParticleTypes.PORTAL,
                x, y, z, 9, .18, .16, .14, .12);
        server.playSound(null, pos, net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT,
                net.minecraft.sounds.SoundSource.BLOCKS, .3F, sending ? 1.28F : 1.45F);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (delivery != null) tag.putUUID("delivery", delivery);

    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        delivery = tag.hasUUID("delivery") ? tag.getUUID("delivery") : null;
    }
    @Override public CompoundTag getUpdateTag() { return new CompoundTag(); }
    @Override public Component getDisplayName() { return Component.translatable("hbm.supply.title"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return owns(player) ? new CorporateSoyuzMenu(id, inv, this) : null;
    }
}
