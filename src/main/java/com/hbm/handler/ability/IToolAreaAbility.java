package com.hbm.handler.ability;

import com.hbm.config.ToolConfig;
import com.hbm.blocks.ModBlocks;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.handler.ThreeInts;
import com.hbm.items.tool.ItemToolAbility;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

public interface IToolAreaAbility extends IBaseAbility {

    void onDig(int level, Level world, BlockPos pos, BlockState reference, Direction face, Player player, ItemToolAbility tool);

    default boolean allowsHarvest(int level) {
        return true;
    }

    int SORT_ORDER_BASE = 0;

    IToolAreaAbility NONE = new IToolAreaAbility() {
        @Override
        public String getName() {
            return "";
        }

        @Override
        public int sortOrder() {
            return SORT_ORDER_BASE;
        }

        @Override
        public void onDig(int level, Level world, BlockPos pos, BlockState reference, Direction face, Player player, ItemToolAbility tool) {
        }
    };

    IToolAreaAbility RECURSION = new IToolAreaAbility() {
        @Override
        public String getName() {
            return "item.hbm.ability.recursion";
        }

        @Override
        public boolean isAllowed() {
            return ToolConfig.ABILITY_VEIN;
        }

        private final int[] radiusAtLevel = {3, 4, 5, 6, 7, 9, 10};

        @Override
        public int levels() {
            return radiusAtLevel.length;
        }

        @Override
        public String getExtension(int level) {
            return " (" + radiusAtLevel[level] + ")";
        }

        @Override
        public int sortOrder() {
            return SORT_ORDER_BASE + 1;
        }


        private final List<ThreeInts> offsets = new ArrayList<>(26) {{
            for(int dx = -1; dx <= 1; dx++) {
                for(int dy = -1; dy <= 1; dy++) {
                    for(int dz = -1; dz <= 1; dz++) {
                        if(dx != 0 || dy != 0 || dz != 0) {
                            add(new ThreeInts(dx, dy, dz));
                        }
                    }
                }
            }
        }};

        @Override
        public void onDig(int level, Level world, BlockPos pos, BlockState reference, Direction face, Player player, ItemToolAbility tool) {
            Block block = reference.getBlock();

            if (!isOreBlock(block)
                    && !(block == Blocks.STONE && ToolConfig.RECURSIVE_STONE)
                    && !(block == Blocks.NETHERRACK && ToolConfig.RECURSIVE_NETHERRACK)) {
                return;
            }
            record Node(BlockPos pos, int depth) {}
            Set<BlockPos> visited = new HashSet<>();
            Deque<Node> queue = new ArrayDeque<>();
            visited.add(pos);
            queue.add(new Node(pos, 0));
            int radius = radiusAtLevel[level];
            int limit = ToolConfig.RECURSION_DEPTH;
            int broken = 0;
            while (!queue.isEmpty() && broken < limit) {
                Node node = queue.removeFirst();
                if (node.depth() >= limit) continue;
                for (ThreeInts offset : offsets) {
                    ItemStack held = player.getMainHandItem();
                    if (held.isEmpty() || held.getItem() != tool || !tool.canOperate(held)) return;
                    BlockPos next = node.pos().offset(offset.x(), offset.y(), offset.z());
                    if (!visited.add(next) || next.distSqr(pos) > radius * radius || !world.hasChunkAt(next)) continue;
                    BlockState candidate = world.getBlockState(next);
                    if (!isSameBlock(candidate, reference)) continue;
                    tool.breakExtraBlock(world, next, player, true);
                    if (world.getBlockState(next).getBlock() != block) {
                        broken++;
                        queue.addLast(new Node(next, node.depth()+1));
                        if (broken >= limit) return;
                    }
                }
            }
        }

        private boolean isSameBlock(BlockState candidate, BlockState reference) {
            if (candidate.getBlock() != reference.getBlock()) return false;
            // These deposits encode different resources in their block state.
            if (reference.is(ModBlocks.ORE_BASALT.get()) || reference.is(ModBlocks.STONE_RESOURCE.get())) {
                return candidate.equals(reference);
            }
            return true;
        }

        private boolean isOreBlock(Block block) {
            if (block == Blocks.ANCIENT_DEBRIS || block == ModBlocks.STONE_RESOURCE.get()) return true;
            ResourceLocation blockId = ForgeRegistries.BLOCKS.getKey(block);
            if (blockId == null) return false;
            String path = blockId.getPath();

            // Do not use forge:ores here until the legacy tag that includes
            // all pickaxe-mineable blocks has been corrected and regenerated.
            boolean isStandardOre = path.endsWith("_ore")
                    || path.contains("_ore_")
                    || path.startsWith("ore_");
            return isStandardOre && block.defaultBlockState().is(BlockTags.MINEABLE_WITH_PICKAXE);
        }

    };

    IToolAreaAbility HAMMER = new IToolAreaAbility() {
        @Override
        public String getName() {
            return "item.hbm.ability.hammer";
        }

        @Override
        public boolean isAllowed() {
            return ToolConfig.ABILITY_HAMMER;
        }

        private final int[] rangeAtLevel = {1, 2, 3, 4};

        @Override
        public int levels() {
            return rangeAtLevel.length;
        }

        @Override
        public String getExtension(int level) {
            return " (" + rangeAtLevel[level] + ")";
        }

        @Override
        public int sortOrder() {
            return SORT_ORDER_BASE + 2;
        }

        @Override
        public void onDig(int level, Level world, BlockPos pos, BlockState reference, Direction face, Player player, ItemToolAbility tool) {
            int range = rangeAtLevel[level];

            for (int dx = -range; dx <= range; dx++) {
                for (int dy = -range; dy <= range; dy++) {
                    for (int dz = -range; dz <= range; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) continue;
                        BlockPos target = pos.offset(dx, dy, dz);
                        tool.breakExtraBlock(world, target, player, true);
                    }
                }
            }
        }
    };

    IToolAreaAbility HAMMER_FLAT = new IToolAreaAbility() {
        @Override
        public String getName() {
            return "item.hbm.ability.hammer_flat";
        }

        @Override
        public boolean isAllowed() {
            return ToolConfig.ABILITY_HAMMER;
        }

        private final int[] rangeAtLevel = {1, 2, 3, 4};

        @Override
        public int levels() {
            return rangeAtLevel.length;
        }

        @Override
        public String getExtension(int level) {
            return " (" + rangeAtLevel[level] + ")";
        }

        @Override
        public int sortOrder() {
            return SORT_ORDER_BASE + 3;
        }

        @Override
        public void onDig(int level, Level world, BlockPos pos, BlockState reference, Direction face, Player player, ItemToolAbility tool) {
            int range = rangeAtLevel[level];

            if (face == null) return;
            Direction side = face;

            int xRange = range, yRange = range, zRange;

            zRange = switch (side) {
                case UP, DOWN -> {
                    yRange = 0;
                    yield range;
                }
                case NORTH, SOUTH -> {
                    xRange = range;
                    yield 0;
                }
                case EAST, WEST -> {
                    xRange = 0;
                    yield range;
                }
            };

            for (int dx = -xRange; dx <= xRange; dx++) {
                for (int dy = -yRange; dy <= yRange; dy++) {
                    for (int dz = -zRange; dz <= zRange; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) continue;
                        BlockPos target = pos.offset(dx, dy, dz);
                        tool.breakExtraBlock(world, target, player, true);
                    }
                }
            }
        }

        private HitResult getPlayerPOVHitResult(Level world, Player player) {
            float f = player.getXRot();
            float f1 = player.getYRot();
            Vec3 vec3 = player.getEyePosition();
            float f2 = Mth.cos(-f1 * ((float) Math.PI / 180F) - (float) Math.PI);
            float f3 = Mth.sin(-f1 * ((float) Math.PI / 180F) - (float) Math.PI);
            float f4 = -Mth.cos(-f * ((float) Math.PI / 180F));
            float f5 = Mth.sin(-f * ((float) Math.PI / 180F));
            float f6 = f3 * f4;
            float f7 = f2 * f4;
            double d0 = player.getBlockReach();
            Vec3 vec31 = vec3.add((double) f6 * d0, (double) f5 * d0, (double) f7 * d0);
            return world.clip(new ClipContext(vec3, vec31, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        }
    };

    IToolAreaAbility EXPLOSION = new IToolAreaAbility() {
        @Override
        public String getName() {
            return "item.hbm.ability.explosion";
        }

        @Override
        public boolean isAllowed() {
            return ToolConfig.ABILITY_EXPLOSION;
        }

        private final float[] strengthAtLevel = {2.5F, 5F, 10F, 15F};

        @Override
        public int levels() {
            return strengthAtLevel.length;
        }

        @Override
        public String getExtension(int level) {
            return " (" + strengthAtLevel[level] + ")";
        }

        @Override
        public boolean allowsHarvest(int level) {
            return false;
        }

        @Override
        public int sortOrder() {
            return SORT_ORDER_BASE + 4;
        }

        @Override
        public void onDig(int level, Level world, BlockPos pos, BlockState reference, Direction face, Player player, ItemToolAbility tool) {
            float strength = strengthAtLevel[level];

            ExplosionVNT ex = new ExplosionVNT(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, strength, player);

            ex.addAllAttrib(List.of(
                    ExplosionVNT.ExAttrib.ALLDROP,
                    ExplosionVNT.ExAttrib.NOHURT,
                    ExplosionVNT.ExAttrib.NOPARTICLE
            ));

            ex.explode();

            world.explode(player, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.1F, Level.ExplosionInteraction.NONE);
        }
    };

    IToolAreaAbility[] ABILITIES = {NONE, RECURSION, HAMMER, HAMMER_FLAT, EXPLOSION};

    static IToolAreaAbility getByName(String name) {
        for(IToolAreaAbility ability : ABILITIES) {
            if(ability.getName().equals(name)) {
                return ability;
            }
        }
        return NONE;
    }
}