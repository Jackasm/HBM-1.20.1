package com.hbm.items.weapon;

import com.hbm.entity.grenade.EntityGrenadeUniversal;
import com.hbm.items.ItemEnumMulti;
import com.hbm.items.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.Collections;

public final class ItemGrenadeUniversal extends Item {
    private record Equipped(ItemStack stack, int firstTick, int lastTick) {}
    private final Map<Player, Equipped> equipped = Collections.synchronizedMap(new WeakHashMap<>());

    public enum Shell {
        FRAG(4, 30, 0.5, 1), STICK(4, 43, 0.25, 1.5F),
        TECH(2, 30, 0.5, 1), NUKE(1, 43, 0.25, 1.5F);

        public final int limit, drawTicks;
        public final double bounce;
        public final float speed;

        Shell(int limit, int drawTicks, double bounce, float speed) {
            this.limit = limit;
            this.drawTicks = drawTicks;
            this.bounce = bounce;
            this.speed = speed;
        }
    }

    public enum Filling {
        POWDER, HE, DEMO, INC, WP, CLUSTER, EMP, PLASMA, LASER, CLUSTER_HEAVY, NUCLEAR, NUCLEAR_DEMO, SCHRAB;

        public boolean fits(Shell shell) {
            return switch (this) {
                case POWDER, HE, DEMO, INC, WP, CLUSTER -> shell == Shell.FRAG || shell == Shell.STICK;
                case EMP, PLASMA, LASER -> shell == Shell.TECH;
                case CLUSTER_HEAVY, NUCLEAR, NUCLEAR_DEMO, SCHRAB -> shell == Shell.NUKE;
            };
        }
    }

    public enum Fuze { S3, S7, S15, IMPACT, AIRBURST }
    public enum Extra { GLUE, PROXY_FUZE, FRAG_SLEEVE, TRIPLEX }

    public ItemGrenadeUniversal(Properties properties) { super(properties); }

    public record Parts(Shell shell, Filling filling, Fuze fuze, Extra extra) {
        public ItemStack stack() {
            ItemStack stack = new ItemStack(ModItems.GRENADE_UNIVERSAL.get());
            var tag = stack.getOrCreateTag();
            tag.putInt("shell", shell.ordinal());
            tag.putInt("filling", filling.ordinal());
            tag.putInt("fuze", fuze.ordinal());
            if (extra != null) tag.putInt("extra", extra.ordinal());
            return stack;
        }
    }

    public static List<Parts> combinations() {
        List<Parts> combinations = new ArrayList<>();
        for (Shell shell : Shell.values()) {
            for (Filling filling : Filling.values()) {
                if (!filling.fits(shell)) continue;
                for (Fuze fuze : Fuze.values()) {
                    combinations.add(new Parts(shell, filling, fuze, null));
                    for (Extra extra : Extra.values()) combinations.add(new Parts(shell, filling, fuze, extra));
                }
            }
        }
        return combinations;
    }

    public static Parts parts(ItemStack stack) {
        var tag = stack.getTag();
        Shell shell = read(Shell.values(), tag, "shell", Shell.FRAG);
        Filling filling = read(Filling.values(), tag, "filling", Filling.HE);
        if (!filling.fits(shell)) {
            filling = switch (shell) {
                case FRAG, STICK -> Filling.HE;
                case TECH -> Filling.EMP;
                case NUKE -> Filling.NUCLEAR;
            };
        }
        return new Parts(shell, filling, read(Fuze.values(), tag, "fuze", Fuze.S3),
                read(Extra.values(), tag, "extra", null));
    }

    private static <T> T read(T[] values, net.minecraft.nbt.CompoundTag tag, String key, T fallback) {
        if (tag == null || !tag.contains(key, net.minecraft.nbt.Tag.TAG_INT)) return fallback;
        int index = tag.getInt(key);
        return index >= 0 && index < values.length ? values[index] : fallback;
    }

    @Override public int getMaxStackSize(ItemStack stack) { return parts(stack).shell.limit; }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (selected && entity instanceof Player player) {
            int now = player.tickCount;
            equipped.compute(player, (ignored, previous) -> new Equipped(stack,
                    previous != null && previous.stack == stack && now - previous.lastTick <= 1
                            ? previous.firstTick : now, now));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) return InteractionResultHolder.pass(stack);
        Parts parts = parts(stack);
        Equipped progress = equipped.get(player);
        if (progress == null || progress.stack != stack || player.tickCount - progress.firstTick < parts.shell.drawTicks) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            if (!level.addFreshEntity(new EntityGrenadeUniversal(level, player, stack))) {
                return InteractionResultHolder.fail(stack);
            }
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        player.getCooldowns().addCooldown(this, parts.shell.drawTicks);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        Parts parts = parts(stack);
        lines.add(ItemEnumMulti.stackFromEnum(ModItems.GRENADE_SHELL.get(), parts.shell).getHoverName());
        lines.add(ItemEnumMulti.stackFromEnum(ModItems.GRENADE_FILLING.get(), parts.filling).getHoverName());
        lines.add(ItemEnumMulti.stackFromEnum(ModItems.GRENADE_FUZE.get(), parts.fuze).getHoverName());
        if (parts.extra != null) lines.add(ItemEnumMulti.stackFromEnum(ModItems.GRENADE_EXTRA.get(), parts.extra).getHoverName());
    }
}
