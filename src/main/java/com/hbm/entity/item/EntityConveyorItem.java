package com.hbm.entity.item;

import com.hbm.blocks.network.BlockConveyor;
import com.hbm.blocks.machine.MachineConveyorPress;
import net.minecraft.world.level.block.state.BlockState;
import com.hbm.entity.ModEntities;
import com.hbm_addons.config.AddonConfig;
import com.hbm.tileentity.network.TileEntityCraneInserter;
import com.hbm.tileentity.network.TileEntityCraneRouter;
import com.hbm.tileentity.network.TileEntityCraneSplitter;
import com.hbm.tileentity.network.TileEntityCranePartitioner;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.ItemHandlerHelper;

/** Стандартный сохраняемый ItemEntity: транспортировка не создаёт вторую копию стека. */
public class EntityConveyorItem extends ItemEntity {
    public EntityConveyorItem(EntityType<? extends ItemEntity> type, Level level) { super(type, level); }
    public EntityConveyorItem(Level level, Vec3 position, ItemStack stack) {
        this(ModEntities.CONVEYOR_ITEM.get(), level);
        setPos(position);
        setItem(stack);
        setPickUpDelay(10);
    }

    private static BlockState beltState(Level level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return state.getBlock() instanceof MachineConveyorPress press ? press.beltState(level, pos) : state;
    }

    public static boolean isOnConveyor(ItemEntity item) {
        var state = beltState(item.level(), item.blockPosition());
        return state != null && state.getBlock() instanceof BlockConveyor;
    }

    @Override public void playerTouch(Player player) {
        if (!AddonConfig.enableConveyorExtensions || !isOnConveyor(this)) super.playerTouch(player);
    }

    public boolean pickUpFromConveyor(Player player) {
        if (!AddonConfig.enableConveyorExtensions || level().isClientSide || !isAlive() || !isOnConveyor(this)) return false;
        int count = getItem().getCount();
        setNoPickUpDelay();
        super.playerTouch(player);
        return !isAlive() || getItem().getCount() < count;
    }

    @Override public void tick() {
        if (level().isClientSide) { super.tick(); return; }
        BlockPos pos = blockPosition();
        var state = beltState(level(), pos);
        if (state == null || !(state.getBlock() instanceof BlockConveyor belt)) {
            setNoGravity(false);
            noPhysics = false;
            super.tick();
            return;
        }
        Vec3 before = position();
        setNoGravity(true);
        noPhysics = true;
        setDeltaMovement(Vec3.ZERO);
        // Как в эталоне, ожидание на ленте не расходует время до исчезновения.
        if (lifespan < Integer.MAX_VALUE) lifespan++;
        super.tick();
        if (!isAlive()) return;
        Vec3 next = belt.nextPosition(level(), pos, state, before);
        BlockPos target = BlockPos.containing(next);
        if (!level().hasChunkAt(target)) { setPos(before); return; }
        var destination = beltState(level(), target);
        if (!target.equals(pos) && (destination == null || !(destination.getBlock() instanceof BlockConveyor))) {
            Direction face = Direction.getNearest(next.x - before.x, next.y - before.y, next.z - before.z).getOpposite();
            var blockEntity = level().getBlockEntity(target);
            if (blockEntity instanceof TileEntityCranePartitioner partitioner) {
                ItemStack remainder = partitioner.receiveFromConveyor(face, getItem());
                if (remainder.isEmpty()) discard();
                else { setItem(remainder); setPos(before); }
                return;
            }
            // The splitter's right-hand dummy has no block entity. Resolve
            // its left-hand core before passing the incoming conveyor item.
            if (level().getBlockState(target).getBlock() instanceof com.hbm.blocks.network.CraneSplitter) {
                var splitterState = level().getBlockState(target);
                BlockPos corePos = splitterState.getValue(com.hbm.blocks.network.CraneSplitter.RIGHT_HALF)
                        ? target.relative(splitterState.getValue(com.hbm.blocks.network.CraneSplitter.FACING).getCounterClockWise())
                        : target;
                var coreEntity = level().getBlockEntity(corePos);
                if (coreEntity instanceof TileEntityCraneSplitter splitter) {
                    // Приём запрещён с любой стороны, кроме заднего входа.
                    // Возвращаем предмет наружу через сторону поступления.
                    Direction allowedInput = splitterState.getValue(
                            com.hbm.blocks.network.CraneSplitter.FACING).getOpposite();
                    if (face != allowedInput) {
                        rejectSplitterInput(target, face);
                        return;
                    }
                    ItemStack remainder = splitter.receiveFromConveyor(face, getItem());
                    if (remainder.isEmpty()) discard();
                    else { setItem(remainder); setPos(before); }
                } else {
                    setPos(before);
                }
                return;
            }
            if (blockEntity instanceof TileEntityCraneRouter router) {
                ItemStack remainder = router.receiveFromConveyor(face, getItem());
                if (remainder.isEmpty()) discard();
                else { setItem(remainder); setPos(before); }
                return;
            }
            if (blockEntity instanceof TileEntityCraneInserter inserter) {
                ItemStack remainder = inserter.receiveFromConveyor(face, getItem());
                if (remainder.isEmpty()) discard();
                else { setItem(remainder); setPos(before); }
                return;
            }
            if (blockEntity != null) {
                var inventory = blockEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, face).resolve();
                if (inventory.isPresent()) {
                    ItemStack remainder = ItemHandlerHelper.insertItemStacked(inventory.get(), getItem().copy(), false);
                    if (remainder.isEmpty()) discard();
                    else { setItem(remainder); setPos(before); }
                    return;
                }
            }
            if (!level().getBlockState(target).getCollisionShape(level(), target).isEmpty()) { setPos(before); return; }
        }
        setPos(next);
        // Пакет движения нужен и на поворотах; сам стек синхронизируется ItemEntity.
        hasImpulse = true;
    }
    /** Выбрасывает отклонённый стек перед той же гранью сплиттера, без копии в ленте. */
    private void rejectSplitterInput(BlockPos target, Direction incomingFace) {
        BlockPos sourceSide = target.relative(incomingFace);
        // Середина исходного блока — внутри конвейера. Выбрасываем
        // рядом с его внешним краем, чтобы предмет не пролетал сквозь машину.
        Vec3 release = Vec3.atCenterOf(sourceSide).add(
                incomingFace.getStepX() * 0.3, 0, incomingFace.getStepZ() * 0.3);
        ItemEntity rejected = new ItemEntity(level(), release.x, release.y, release.z, getItem().copy());
        rejected.setDeltaMovement(incomingFace.getStepX() * 0.12, 0.04,
                incomingFace.getStepZ() * 0.12);
        rejected.setPickUpDelay(10);
        if (level().addFreshEntity(rejected)) discard();
    }

}
