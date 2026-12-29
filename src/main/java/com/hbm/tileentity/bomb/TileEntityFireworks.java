package com.hbm.tileentity.bomb;

import com.hbm.entity.item.EntityFireworks;
import com.hbm.items.ModItems;
import com.hbm.sound.ModSounds;
import com.hbm.tileentity.ModTileEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class TileEntityFireworks extends BlockEntity {
    private int color = 0xff0000;
    private String message = "NUCLEAR TECH";
    private int charges, index, delay, tube;

    public TileEntityFireworks(BlockPos pos, BlockState state) {
        super(ModTileEntity.FIREWORKS.get(), pos, state);
    }

    public void interact(Player player, ItemStack stack) {
        int consumed = 1;
        if (stack.is(Items.GUNPOWDER) || stack.is(ModItems.SULFUR.get())) {
            int value = stack.is(Items.GUNPOWDER) ? 3 : 1;
            consumed = Math.min(stack.getCount(), (Integer.MAX_VALUE - charges) / value);
            charges += consumed * value;
        } else if (stack.getItem() instanceof DyeItem dye) {
            color = dye.getDyeColor().getFireworkColor();
        } else if (stack.is(Items.NAME_TAG)) {
            message = stack.getHoverName().getString();
            reset();
        } else {
            player.sendSystemMessage(Component.translatable("block.hbm.fireworks").withStyle(ChatFormatting.GOLD));
            player.sendSystemMessage(Component.translatable("block.hbm.fireworks.charges", charges).withStyle(ChatFormatting.YELLOW));
            player.sendSystemMessage(Component.translatable("block.hbm.fireworks.color", "%06x".formatted(color)).withStyle(ChatFormatting.YELLOW));
            player.sendSystemMessage(Component.translatable("block.hbm.fireworks.message", message).withStyle(ChatFormatting.YELLOW));
            return;
        }
        if (!player.getAbilities().instabuild) stack.shrink(consumed);
        setChanged();
    }

    private void reset() {
        index = delay = tube = 0;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TileEntityFireworks battery) {
        if (!(level instanceof ServerLevel server)) return;
        if (battery.charges == 0 || battery.message.isEmpty() || !level.hasNeighborSignal(pos)) {
            battery.reset();
            return;
        }
        if (--battery.delay > 0) return;
        int letter = battery.message.codePointAt(battery.index);
        double x = pos.getX() + 0.5 + (battery.tube / 3 - 1) * 0.3125;
        double z = pos.getZ() + 0.5 + (battery.tube % 3 - 1) * 0.3125;
        var rocket = new EntityFireworks(level, x, pos.getY() + 1.5, z, battery.color, letter);
        battery.delay = 30;
        if (!level.addFreshEntity(rocket)) return;
        level.playSound(null, x, rocket.getY(), z, ModSounds.ROCKET_FLAME.get(), SoundSource.BLOCKS, 3, 1);
        server.sendParticles(ParticleTypes.FLAME, x, pos.getY() + 1.125, z, 1, 0, 0, 0, 0);
        battery.charges--;
        battery.tube = (battery.tube + 1) % 9;
        battery.index += Character.charCount(letter);
        if (battery.index >= battery.message.length()) {
            battery.reset();
            battery.delay = 100;
        }
        battery.setChanged();
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("charges", charges);
        tag.putInt("color", color);
        tag.putString("message", message);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        charges = Math.max(0, tag.getInt("charges"));
        color = tag.getInt("color") & 0xffffff;
        message = tag.getString("message");
        reset();
    }
}
