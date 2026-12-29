package com.hbm_addons.carry;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.network.PacketHandler;
import com.hbm.tileentity.storage.TileEntityBarrel;
import com.hbm.tileentity.storage.TileEntityCrateBase;
import com.hbm.uninos.UniNodespace;
import com.hbm.api.fluid.FluidNode;
import com.hbm_addons.config.AddonConfig;
import com.hbm_addons.network.client.CarrySyncPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;

/** Серверное состояние переноски; клиент получает только визуальный предмет. */
@Mod.EventBusSubscriber(modid = "hbm")
public final class CarryContainers {
    private static final String LAST = "hbm_addons_carry_tick";
    private static final String KEY = "hbm_addons_carry";
    private static final UUID SLOW = UUID.fromString("6f8be5aa-2673-4f4a-94b9-bd9816f678a3");
    private CarryContainers() {}

    public static boolean carrying(ServerPlayer player) {
        return player.getPersistentData().contains(KEY, 10);
    }

    private static BlockState carriedState(ServerPlayer player) {
        return NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(),
                player.getPersistentData().getCompound(KEY).getCompound("state"));
    }

    /** Только точные ID контейнеров: никакие другие машины не разрешены. */
    public static boolean allowed(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof BlockDummyable) return false;
        if (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST)
            return true;
        return block == Blocks.BARREL
                || block == ModBlocks.CRATE_IRON.get() || block == ModBlocks.CRATE_STEEL.get()
                || block == ModBlocks.CRATE_DESH.get() || block == ModBlocks.CRATE_TUNGSTEN.get()
                || block == ModBlocks.BARREL_STEEL.get() || block == ModBlocks.BARREL_PLASTIC.get()
                || block == ModBlocks.BARREL_TCALLOY.get();
    }

    private static ItemStack visual(ServerPlayer player) {
        return carrying(player) ? new ItemStack(carriedState(player).getBlock()) : ItemStack.EMPTY;
    }

    private static void send(ServerPlayer subject, ServerPlayer recipient) {
        PacketHandler.sendToPlayer(new CarrySyncPacket(subject.getUUID(), visual(subject)), recipient);
    }

    private static void sync(ServerPlayer player) {
        if (player instanceof net.minecraftforge.common.util.FakePlayer) return;
        PacketHandler.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new CarrySyncPacket(player.getUUID(), visual(player)));
    }

    private static void detachBarrel(ServerPlayer player, BlockPos pos, TileEntityBarrel barrel) {
        var level = player.serverLevel();
        var provider = barrel.tank.getTankType().getNetworkProvider();
        for (Direction side : Direction.values()) {
            if (UniNodespace.getNode(level, pos.relative(side), provider) instanceof FluidNode node
                    && node.hasValidNet()) {
                node.net.removeProvider(barrel);
                node.net.removeReceiver(barrel);
            }
        }
        UniNodespace.destroyNode(level, pos, provider);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void interact(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!carrying(player) && (!AddonConfig.enableCarryContainers || !player.isShiftKeyDown()
                || !player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty())) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            if (carrying(player)) deny(event);
            return;
        }

        var level = player.serverLevel();
        BlockPos pos = event.getPos();
        if (carrying(player)) {
            deny(event);
            if (!sameTick(player)) place(player, pos.relative(event.getFace()), event.getFace());
            return;
        }

        if (!level.hasChunkAt(pos) || !allowed(level.getBlockState(pos))) return;
        deny(event);
        pickUp(player, pos);
    }

    private static void deny(PlayerInteractEvent.RightClickBlock event) {
        event.setUseBlock(net.minecraftforge.eventbus.api.Event.Result.DENY);
        event.setUseItem(net.minecraftforge.eventbus.api.Event.Result.DENY);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    private static boolean sameTick(ServerPlayer player) {
        return player.getPersistentData().contains(LAST)
                && player.getPersistentData().getLong(LAST) == player.serverLevel().getGameTime();
    }

    private static void markAction(ServerPlayer player) {
        player.getPersistentData().putLong(LAST, player.serverLevel().getGameTime());
    }

    private static boolean canModify(ServerPlayer player, BlockPos pos) {
        return !player.isSpectator() && player.getAbilities().mayBuild
                && player.serverLevel().hasChunkAt(pos)
                && player.serverLevel().getWorldBorder().isWithinBounds(pos)
                && player.serverLevel().mayInteract(player, pos)
                && player.distanceToSqr(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5) <= AddonConfig.carryDistance * AddonConfig.carryDistance;
    }

    // Read the saved inventory rather than opening a loot-table container.
    static double fillFraction(BlockEntity tile, CompoundTag data) {
        if (tile instanceof TileEntityBarrel barrel)
            return clampFill((double) barrel.tank.getFill() / Math.max(1, barrel.tank.getMaxFill()));
        if (tile instanceof net.minecraft.world.Container container) {
            var items = data.getList(tile instanceof TileEntityCrateBase ? "items" : "Items", 10);
            double filled = 0;
            for (int i = 0; i < items.size(); i++) {
                ItemStack stack = ItemStack.of(items.getCompound(i));
                if (!stack.isEmpty())
                    filled += clampFill((double) stack.getCount() /
                            Math.max(1, Math.min(stack.getMaxStackSize(), container.getMaxStackSize())));
            }
            return clampFill(filled / Math.max(1, container.getContainerSize()));
        }
        return 0;
    }

    private static double clampFill(double fraction) {
        return Math.max(0, Math.min(1, fraction));
    }

    static double slowdown(double fill) {
        double empty = AddonConfig.carryEmptySlowdown;
        double full = Math.max(empty, AddonConfig.carryFullSlowdown);
        return empty + (full - empty) * clampFill(fill);
    }

    static double servoRelief(ItemStack armor) {
        ItemStack servo = com.hbm.handler.ArmorModHandler.pryMod(armor, com.hbm.handler.ArmorModHandler.SERVOS);
        if (!com.hbm.handler.ArmorModHandler.isApplicable(armor, servo)) return 0;
        if (servo.is(com.hbm.items.ModItems.SERVO_SET_DESH.get())) return .5;
        if (servo.is(com.hbm.items.ModItems.SERVO_SET.get())) return .25;
        return 0;
    }

    private static double servoRelief(ServerPlayer player) {
        return Math.max(servoRelief(player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST)),
                servoRelief(player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS)));
    }

    static void pickUp(ServerPlayer player, BlockPos pos) {
        var level = player.serverLevel();
        BlockState state = level.getBlockState(pos);
        if (!canModify(player, pos) || !allowed(state) || carrying(player)) return;
        BlockEntity tile = level.getBlockEntity(pos);
        if (tile == null || tile.isRemoved()) return;
        if (tile instanceof TileEntityCrateBase crate && !crate.canAccess(player)) return;

        // Не переносим контейнер, пока кто-либо рядом работает с открытым меню.
        for (ServerPlayer other : level.players()) {
            if (other.containerMenu != other.inventoryMenu
                    && other.distanceToSqr(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5) <= 100) return;
        }
        CompoundTag data = tile.saveWithFullMetadata();
        if (!data.getString("Lock").isEmpty()) return;
        if (MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player))) return;

        CompoundTag snapshot = new CompoundTag();
        // Each chest half owns its own 27 slots. Never serialize the combined menu.
        BlockState carried = state.getBlock() instanceof ChestBlock
                ? state.setValue(ChestBlock.TYPE, ChestType.SINGLE) : state;
        snapshot.put("state", NbtUtils.writeBlockState(carried));
        snapshot.putInt("slot", player.getInventory().selected);
        snapshot.put("tile", data);
        snapshot.putDouble("fill", fillFraction(tile, data));
        if (tile instanceof TileEntityBarrel barrel) detachBarrel(player, pos, barrel);

        // Сначала убираем BlockEntity: onRemove не должен выбросить сохранённый инвентарь.
        level.removeBlockEntity(pos);
        if (!level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL)) {
            BlockEntity restored = BlockEntity.loadStatic(pos, state, data);
            if (restored != null) level.setBlockEntity(restored);
            return;
        }
        player.getPersistentData().put(KEY, snapshot);
        markAction(player);
        level.playSound(null, pos, state.getSoundType().getHitSound(), net.minecraft.sounds.SoundSource.BLOCKS, 1F, .8F);
        sync(player);
        player.displayClientMessage(Component.translatable("hbm.addons.carry.picked_up"), true);
    }

    static boolean place(ServerPlayer player, BlockPos pos, Direction face) {
        var level = player.serverLevel();
        if (!carrying(player) || !canModify(player, pos) || !level.isEmptyBlock(pos)) return false;
        BlockState state = carriedState(player);
        if (state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING))
            state = state.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, player.getDirection().getOpposite());
        if (state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING))
            state = state.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, Direction.orderedByNearest(player)[0].getOpposite());
        if (!allowed(state) || !state.canSurvive(level, pos)
                || !level.isUnobstructed(state, pos, CollisionContext.empty())
                || !player.mayUseItemAt(pos, face, ItemStack.EMPTY)) return false;
        if (state.getBlock() instanceof ChestBlock) {
            var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos), face, pos, false);
            var context = new net.minecraft.world.item.context.BlockPlaceContext(player, InteractionHand.MAIN_HAND, ItemStack.EMPTY, hit);
            BlockState placement = state.getBlock().getStateForPlacement(context);
            if (placement != null && placement.is(state.getBlock())) state = placement;
        }

        CompoundTag data = player.getPersistentData().getCompound(KEY).getCompound("tile").copy();
        data.putInt("x", pos.getX()); data.putInt("y", pos.getY()); data.putInt("z", pos.getZ());
        BlockSnapshot before = BlockSnapshot.create(level.dimension(), level, pos);
        if (!level.setBlock(pos, state, Block.UPDATE_ALL)) return false;
        BlockEntity tile = level.getBlockEntity(pos);
        if (tile == null || ForgeEventFactory.onBlockPlace(player, before, face)) {
            level.removeBlockEntity(pos);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            return false;
        }
        try {
            tile.load(data);
            tile.setChanged();
        } catch (RuntimeException ex) {
            level.removeBlockEntity(pos);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            return false;
        }
        player.getPersistentData().remove(KEY);
        markAction(player);
        level.playSound(null, pos, state.getSoundType().getPlaceSound(), net.minecraft.sounds.SoundSource.BLOCKS, 1F, .8F);
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
        sync(player);
        return true;
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        var speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        if (carrying(player)) {
            CompoundTag data = player.getPersistentData().getCompound(KEY);
            double penalty = player.isCreative() && !AddonConfig.carrySlowInCreative ? 0
                    : slowdown(data.contains("fill") ? data.getDouble("fill") : .5) * (1 - servoRelief(player));
            var current = speed.getModifier(SLOW);
            if (current != null && Double.compare(current.getAmount(), -penalty) != 0) {
                speed.removeModifier(SLOW);
                current = null;
            }
            if (penalty > 0) {
                if (current == null)
                    speed.addTransientModifier(new AttributeModifier(SLOW, "HBM carry", -penalty, AttributeModifier.Operation.MULTIPLY_TOTAL));
                player.setSprinting(false);
            }
            if (player.containerMenu != player.inventoryMenu) player.closeContainer();
            if (data.contains("slot")) player.getInventory().selected = Math.max(0, Math.min(8, data.getInt("slot")));
        } else if (speed.getModifier(SLOW) != null) speed.removeModifier(SLOW);
    }

    @SubscribeEvent public static void preventBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player && carrying(player)) event.setCanceled(true);
    }
    @SubscribeEvent public static void breakSpeed(PlayerEvent.BreakSpeed event) {
        if (event.getEntity() instanceof ServerPlayer player && carrying(player)) event.setNewSpeed(0);
    }

    @SubscribeEvent public static void attack(AttackEntityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && carrying(player)) event.setCanceled(true);
    }
    @SubscribeEvent public static void breakBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getEntity() instanceof ServerPlayer player && carrying(player)) event.setCanceled(true);
    }
    @SubscribeEvent public static void useItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getEntity() instanceof ServerPlayer player && carrying(player)) event.setCanceled(true);
    }
    @SubscribeEvent public static void entityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getEntity() instanceof ServerPlayer player && carrying(player)) event.setCanceled(true);
    }
    @SubscribeEvent public static void entityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        if (event.getEntity() instanceof ServerPlayer player && carrying(player)) event.setCanceled(true);
    }

    // Переносимый контейнер остаётся у игрока при смерти и смене измерения.
    @SubscribeEvent public static void clone(PlayerEvent.Clone event) {
        if (event.getOriginal().getPersistentData().contains(KEY, 10))
            event.getEntity().getPersistentData().put(KEY, event.getOriginal().getPersistentData().getCompound(KEY).copy());
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }
    @SubscribeEvent public static void track(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer recipient && event.getTarget() instanceof ServerPlayer subject)
            send(subject, recipient);
    }
}
