package com.hbm.blocks.machine;

import com.hbm.api.block.ICrucibleAcceptor;
import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineStrandCaster;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MachineStrandCaster extends BlockDummyable implements ICrucibleAcceptor, com.hbm.api.block.IToolable, com.hbm.blocks.ILookOverlay {
    public MachineStrandCaster(Properties properties) { super(properties); }

    @Override public int[] getDimensions() { return new int[]{0, 0, 6, 0, 0, 1}; }
    @Override public int[][] getAllDimensions() {
        return new int[][]{getDimensions(), {2, 0, 1, 0, 0, 1}};
    }
    @Override public int getZOffset() { return -3; }

    @Override
    protected Direction getDirModified(Direction dir) {
        return dir.getClockWise();
    }

    @Override public int[][] getAllPorts(Direction dir) {
        return new int[][]{
            {1, 0, -1, Direction.EAST.ordinal()},
            {0, 0, -1, Direction.WEST.ordinal()},
            {0, 0, -5, Direction.WEST.ordinal()},
            {1, 0, -5, Direction.EAST.ordinal()}
        };
    }

    public java.util.List<BlockPos> getMetalPourPositions(BlockPos core, Direction dir) {
        return java.util.List.of(portPos(core, dir, new int[]{1,2,-1}),
                portPos(core, dir, new int[]{0,2,-1}),
                portPos(core, dir, new int[]{1,2,0}),
                portPos(core, dir, new int[]{0,2,0}));
    }

    @Override protected void fillSpace(LevelAccessor level, BlockPos original, BlockPos core, Direction dir) {
        super.fillSpace(level, original, core, dir);
        for (BlockPos port : getMetalPourPositions(core, dir)) {
            makeExtra(level, port);
        }
    }

    @Override public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isCore(state)) return new TileEntityMachineStrandCaster(pos, state);
        if (isExtra(state)) return new TileEntityProxyCombo(pos, state).setInventory().setFluid().setMoltenMetal();
        return null;
    }

    @Override public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(
            @NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        return isCore(state) ? (lvl, pos, st, tile) -> {
            if (tile instanceof TileEntityMachineStrandCaster caster) caster.tick();
        } : null;
    }

    private @Nullable TileEntityMachineStrandCaster casterAt(Level level, BlockPos pos) {
        BlockPos core = findCore(level, pos);
        return core != null && level.getBlockEntity(core) instanceof TileEntityMachineStrandCaster caster ? caster : null;
    }

    @Override public boolean canAcceptPartialPour(Level level, BlockPos pos, double dx, double dy, double dz,
                                                   Direction side, MaterialStack stack) {
        TileEntityMachineStrandCaster caster = casterAt(level, pos);
        return caster != null && getMetalPourPositions(caster.getBlockPos(), caster.getBlockState().getValue(FACING)).contains(pos)
                && caster.canAcceptPartialPour(level, pos, dx, dy, dz, side, stack);
    }

    @Override public MaterialStack pour(Level level, BlockPos pos, double dx, double dy, double dz,
                                        Direction side, MaterialStack stack) {
        if (!canAcceptPartialPour(level, pos, dx, dy, dz, side, stack)) return stack;
        TileEntityMachineStrandCaster caster = casterAt(level, pos);
        return caster == null ? stack : caster.pour(level, pos, dx, dy, dz, side, stack);
    }

    @Override public boolean canAcceptPartialFlow(Level level, BlockPos pos, Direction side, MaterialStack stack) { return false; }
    @Override public MaterialStack flow(Level level, BlockPos pos, Direction side, MaterialStack stack) { return null; }

    @Override public net.minecraft.world.InteractionResult use(BlockState state, Level level, BlockPos pos,
            net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand,
            net.minecraft.world.phys.BlockHitResult hit) {
        if (level.isClientSide) return net.minecraft.world.InteractionResult.SUCCESS;
        TileEntityMachineStrandCaster caster = casterAt(level, pos);
        if (caster == null) return net.minecraft.world.InteractionResult.PASS;
        var held = player.getItemInHand(hand);
        if (held.getItem() instanceof com.hbm.items.machine.ItemMold && caster.inventory.getStackInSlot(0).isEmpty()) {
            var mold = held.copy();
            mold.setCount(1);
            caster.inventory.setStackInSlot(0, mold);
            held.shrink(1);
            level.playSound(null, pos, com.hbm.sound.ModSounds.UPGRADE_PLUG.get(), net.minecraft.sounds.SoundSource.BLOCKS, 1F, 1F);
            caster.setChanged();
            caster.networkPackNT(150);
            return net.minecraft.world.InteractionResult.CONSUME;
        }
        if (held.getItem() instanceof net.minecraft.world.item.ShovelItem) {
            if (caster.amount > 0 && caster.type != null) {
                var scrap = com.hbm.items.machine.ItemScraps.create(new MaterialStack(caster.type, caster.amount));
                if (!player.getInventory().add(scrap)) player.drop(scrap, false);
                caster.amount = 0;
                caster.type = null;
                caster.setChanged();
                caster.networkPackNT(150);
            }
            return net.minecraft.world.InteractionResult.CONSUME;
        }
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            net.minecraftforge.network.NetworkHooks.openScreen(serverPlayer, caster, caster.getBlockPos());
            return net.minecraft.world.InteractionResult.CONSUME;
        }
        return net.minecraft.world.InteractionResult.PASS;
    }

    @Override public boolean onScrew(Level level, net.minecraft.world.entity.player.Player player, BlockPos pos,
            Direction side, float x, float y, float z, ToolType tool) {
        if (tool != ToolType.SCREWDRIVER) return false;
        TileEntityMachineStrandCaster caster = casterAt(level, pos);
        if (caster == null || caster.inventory.getStackInSlot(0).isEmpty()) return false;
        if (level.isClientSide) return true;
        var mold = caster.inventory.extractItem(0, 1, false);
        if (!player.getInventory().add(mold)) player.drop(mold, false);
        caster.setChanged();
        caster.networkPackNT(150);
        return true;
    }

    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!level.isClientSide && !state.is(replacement.getBlock()) && level.getBlockEntity(pos) instanceof TileEntityMachineStrandCaster caster) {
            if (caster.amount > 0 && caster.type != null) {
                var scrap = com.hbm.items.machine.ItemScraps.create(new MaterialStack(caster.type, caster.amount));
                level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, pos.getX()+0.5, pos.getY()+2, pos.getZ()+0.5, scrap));
                caster.amount = 0;
                caster.type = null;
            }
        }
        super.onRemove(state, level, pos, replacement, moving);
    }

    @Override protected void handleDrops(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide || !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOBLOCKDROPS)) return;
        if (level.getBlockEntity(pos) instanceof TileEntityMachineStrandCaster caster) {
            for (int i=0;i<caster.inventory.getSlots();i++) {
                var stack=caster.inventory.getStackInSlot(i);
                if (!stack.isEmpty()) net.minecraft.world.Containers.dropItemStack(level,pos.getX(),pos.getY(),pos.getZ(),stack);
            }
        }
    }

    @Override @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public java.util.List<com.hbm.render.overlay.OverlaySection> getSections(Level level, BlockPos pos, com.hbm.render.overlay.OverlayContext context) {
        var caster=casterAt(level,pos);
        if(caster==null) return java.util.List.of();
        var section=new com.hbm.render.overlay.OverlaySection(com.hbm.render.overlay.OverlaySection.Type.BLOCK_MAIN);
        section.setIcon(new net.minecraft.world.item.ItemStack(this));
        section.addLine(net.minecraft.network.chat.Component.translatable(getDescriptionId()).withStyle(style->style.withColor(0xFF4000)));
        var mold=caster.inventory.getStackInSlot(0);
        section.addLine(mold.isEmpty() ? net.minecraft.network.chat.Component.translatable("hbm.text.no_mold_installed").withStyle(net.minecraft.ChatFormatting.RED)
                : mold.getHoverName().copy().withStyle(net.minecraft.ChatFormatting.BLUE));
        return java.util.List.of(section);
    }
    @Override public boolean shouldRender(Level level, BlockPos pos) { return true; }

    public static Properties createProperties() {
        return Properties.of().mapColor(MapColor.METAL).strength(5F, 10F).sound(SoundType.METAL)
                .noOcclusion().requiresCorrectToolForDrops();
    }
}
