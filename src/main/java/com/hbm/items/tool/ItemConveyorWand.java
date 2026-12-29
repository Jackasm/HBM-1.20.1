package com.hbm.items.tool;

import com.hbm.blocks.network.BlockConveyor;
import com.hbm.blocks.network.BlockConveyor.Kind;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.Nullable;
import java.util.*;

/** Четыре registry ID заменяют damage-варианты оригинального conveyor_wand. */
public class ItemConveyorWand extends Item {
    public static final String ROUTE = "ConveyorRoute";
    public final Kind kind;
    public ItemConveyorWand(Kind kind) { super(new Properties()); this.kind = kind; }
    public static boolean selected(ItemStack stack) { return stack.hasTag() && stack.getTag().contains(ROUTE, 10); }
    public static void clear(ItemStack stack) { if (stack.hasTag()) stack.removeTagKey(ROUTE); }
    public static int count(Player player, Item item) {
        if (player.getAbilities().instabuild) return ConveyorRoute.LIMIT;
        int count = 0;
        for (ItemStack stack : player.getInventory().items) if (stack.is(item)) count += stack.getCount();
        for (ItemStack stack : player.getInventory().offhand) if (stack.is(item)) count += stack.getCount();
        return Math.min(count, ConveyorRoute.LIMIT);
    }

    public record Endpoint(BlockPos pos, Direction side) {}
    public static Endpoint endpoint(Level world, BlockPos clicked, Direction side, boolean end) {
        BlockState state = world.getBlockState(clicked);
        if (state.getBlock() instanceof BlockConveyor belt && !belt.vertical()) {
            Direction snap = end ? belt.input(state) : belt.output(state);
            if (ConveyorRoute.replaceable(world, clicked.relative(snap))) side = snap;
        }
        return new Endpoint(clicked, side);
    }

    @Override public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) { return useOn(context); }

    @Override public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        Level world = context.getLevel();
        ItemStack held = context.getItemInHand();
        if (!player.mayBuild()) return InteractionResult.FAIL;
        if (world.isClientSide) return InteractionResult.SUCCESS;
        BlockPos clicked = context.getClickedPos();
        Direction side = context.getClickedFace();
        if (!world.mayInteract(player, clicked)) return InteractionResult.FAIL;
        if (player.isShiftKeyDown() && !selected(held)) {
            Kind place = kind;
            BlockState on = world.getBlockState(clicked);
            List<ConveyorRoute.Placement> blocks = new ArrayList<>();
            if (kind == Kind.REGULAR && side.getAxis().isVertical() && on.getBlock() instanceof BlockConveyor belt) {
                if (belt.kind == Kind.REGULAR && BlockConveyor.turn(on) == 0) {
                    place = side == Direction.UP ? Kind.LIFT : Kind.CHUTE;
                    blocks.add(new ConveyorRoute.Placement(clicked, BlockConveyor.of(place).defaultBlockState()
                            .setValue(BlockConveyor.PATH, on.getValue(BlockConveyor.PATH))));
                } else if (side == Direction.UP && belt.kind == Kind.LIFT || side == Direction.DOWN && belt.kind == Kind.CHUTE) place = belt.kind;
            }
            BlockPos target = clicked.relative(side);
            if (!ConveyorRoute.replaceable(world, target)) { report(player, "obstructed"); return InteractionResult.FAIL; }
            blocks.add(new ConveyorRoute.Placement(target, BlockConveyor.of(place).defaultBlockState()
                    .setValue(BlockConveyor.PATH, player.getDirection().get3DDataValue())));
            return build(player, held, new ConveyorRoute.Plan(blocks, ""), 1) ? InteractionResult.SUCCESS : InteractionResult.FAIL;
        }
        Endpoint point = endpoint(world, clicked, side, selected(held));
        if (!selected(held)) {
            CompoundTag tag = new CompoundTag();
            tag.putLong("Pos", point.pos.asLong());
            tag.putInt("Side", point.side.get3DDataValue());
            tag.putString("Dimension", world.dimension().location().toString());
            held.getOrCreateTag().put(ROUTE, tag);
            report(player, "start");
        } else {
            CompoundTag tag = held.getTag().getCompound(ROUTE);
            if (!tag.getString("Dimension").equals(world.dimension().location().toString())) { clear(held); report(player, "range"); return InteractionResult.FAIL; }
            var plan = ConveyorRoute.plan(world, kind, BlockPos.of(tag.getLong("Pos")), Direction.from3DDataValue(tag.getInt("Side")),
                    point.pos, point.side, player.getDirection(), count(player, this));
            clear(held);
            if (!plan.valid()) report(player, plan.error());
            else build(player, held, plan, plan.blocks().size());
        }
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
        return InteractionResult.CONSUME;
    }

    /** Проверка всей линии до записи; отмена Forge-события откатывает уже установленные блоки. */
    public static boolean build(Player player, ItemStack held, ConveyorRoute.Plan plan, int cost) {
        Level world = player.level();
        if (world.isClientSide || !plan.valid() || plan.blocks().isEmpty() || cost <= 0 || count(player, held.getItem()) < cost) {
            report(player, "shortage"); return false;
        }
        for (var block : plan.blocks()) {
            boolean conversion = world.getBlockState(block.pos()).getBlock() instanceof BlockConveyor old
                    && old.kind == Kind.REGULAR && block.state().getBlock() instanceof BlockConveyor replacement && replacement.vertical();
            if ((!conversion && !ConveyorRoute.replaceable(world, block.pos())) || !world.mayInteract(player, block.pos())
                    || !player.mayUseItemAt(block.pos(), Direction.UP, held)) { report(player, "obstructed"); return false; }
        }
        List<BlockSnapshot> snapshots = new ArrayList<>();
        for (var block : plan.blocks()) {
            BlockSnapshot snapshot = BlockSnapshot.create(world.dimension(), world, block.pos());
            snapshots.add(snapshot);
            if (!world.setBlock(block.pos(), block.state(), 3) || ForgeEventFactory.onBlockPlace(player, snapshot, Direction.UP)) {
                for (int i = snapshots.size() - 1; i >= 0; i--) snapshots.get(i).restore(true, false);
                report(player, "obstructed");
                return false;
            }
        }
        if (!player.getAbilities().instabuild) {
            int remaining = cost;
            List<ItemStack> inventory = new ArrayList<>(player.getInventory().items);
            inventory.addAll(player.getInventory().offhand);
            Item material = held.getItem();
            for (ItemStack stack : inventory) {
                if (stack.is(material)) { int take = Math.min(remaining, stack.getCount()); stack.shrink(take); remaining -= take; }
                if (remaining == 0) break;
            }
        }
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
        world.playSound(null, plan.blocks().get(0).pos(), SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 1, 1);
        report(player, "built");
        return true;
    }

    private static void report(Player player, String key) { if (!player.level().isClientSide) player.displayClientMessage(Component.translatable("item.hbm.conveyor." + key), true); }

    @Override public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (selected(stack)) { if (!world.isClientSide) clear(stack); return InteractionResultHolder.sidedSuccess(stack, world.isClientSide); }
        return InteractionResultHolder.pass(stack);
    }

    @Override public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean inHand) {
        if (!world.isClientSide && selected(stack) && entity instanceof Player player
                && !player.getMainHandItem().is(this) && !player.getOffhandItem().is(this)) clear(stack);
    }

    @Override public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.hbm.conveyor.desc").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("item.hbm.conveyor.single").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.hbm.conveyor.cancel").withStyle(ChatFormatting.GRAY));
        if (kind == Kind.REGULAR) tooltip.add(Component.translatable("item.hbm.conveyor.vertical.desc").withStyle(ChatFormatting.AQUA));
        if (selected(stack)) tooltip.add(Component.translatable("item.hbm.conveyor.start").withStyle(ChatFormatting.GREEN));
    }

    @Override public boolean onBlockStartBreak(ItemStack stack, BlockPos pos, Player player) {
        if (!(player instanceof ServerPlayer server) || !player.getAbilities().instabuild || !player.isShiftKeyDown()
                || !(player.level().getBlockState(pos).getBlock() instanceof BlockConveyor root)) return false;
        if (!player.level().mayInteract(player, pos)
                || ForgeHooks.onBlockBreakEvent(player.level(), server.gameMode.getGameModeForPlayer(), server, pos) == -1) return true;
        // Обход ограничен и не загружает чанки. Корневой блок ломает штатный обработчик.
        Set<BlockPos> visited = new HashSet<>(); visited.add(pos);
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(pos.relative(root.input(player.level().getBlockState(pos))));
        queue.add(pos.relative(root.output(player.level().getBlockState(pos))));
        while (!queue.isEmpty() && visited.size() <= 32) {
            BlockPos next = queue.removeFirst();
            if (!visited.add(next) || !player.level().hasChunkAt(next)) continue;
            var state = player.level().getBlockState(next);
            if (!(state.getBlock() instanceof BlockConveyor belt) || !player.level().mayInteract(player, next)
                    || ForgeHooks.onBlockBreakEvent(player.level(), server.gameMode.getGameModeForPlayer(), server, next) == -1) continue;
            queue.add(next.relative(belt.input(state))); queue.add(next.relative(belt.output(state)));
            player.level().destroyBlock(next, false, player);
        }
        return false;
    }
}
