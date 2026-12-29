package com.hbm.blocks.turret;

import com.hbm.items.ModItems;
import com.hbm.tileentity.turret.TileEntityTurretHowardDamaged;
import com.hbm.tileentity.turret.TileEntityTurretSentryDamaged;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public final class DamagedTurretHits {
    private static final String DAMAGE = "hbm:turret_damage";

    private DamagedTurretHits() {}

    public static void explode(Level level, Vec3 center, float power) {
        if (!(level instanceof ServerLevel server) || !Float.isFinite(power) || power <= 0) return;
        double range = Math.min(64, power * 2.0);
        BlockPos min = BlockPos.containing(center.subtract(range, range, range));
        BlockPos max = BlockPos.containing(center.add(range, range, range));
        // Only cores have block entities. Collect before destroying any multiblocks.
        var targets = new ArrayList<BlockPos>();
        for (int x = min.getX() >> 4; x <= max.getX() >> 4; x++) {
            for (int z = min.getZ() >> 4; z <= max.getZ() >> 4; z++) {
                var chunk = server.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (var be : chunk.getBlockEntities().values()) {
                    if (be instanceof TileEntityTurretSentryDamaged || be instanceof TileEntityTurretHowardDamaged) {
                        targets.add(be.getBlockPos());
                    }
                }
            }
        }
        for (BlockPos core : targets) {
            Vec3 target = Vec3.atCenterOf(core);
            double distance = center.distanceTo(target);
            if (distance >= range) continue;
            var hit = level.clip(new ClipContext(center, target, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null));
            if (hit.getType() == HitResult.Type.BLOCK && !core.equals(hit.getBlockPos())) {
                Block obstacle = level.getBlockState(hit.getBlockPos()).getBlock();
                if (!(obstacle instanceof TurretHowardDamaged howard)
                        || !core.equals(howard.findCore(level, hit.getBlockPos()))) continue;
            }
            double impact = 1 - distance / range;
            apply(level, core, (float) ((impact * impact + impact) * 3.5 * range + 1));
        }
    }

    private static void apply(Level level, BlockPos core, float damage) {
        var turret = level.getBlockEntity(core);
        boolean howard = turret instanceof TileEntityTurretHowardDamaged;
        if (!howard && !(turret instanceof TileEntityTurretSentryDamaged)) return;
        var data = turret.getPersistentData();
        float total = data.getFloat(DAMAGE) + damage;
        if (total < (howard ? 120F : 40F)) {
            data.putFloat(DAMAGE, total);
            turret.setChanged();
        } else if (level.destroyBlock(core, false)) {
            Block.popResource(level, core, new ItemStack(ModItems.SCRAP.get(), howard ? 6 : 2));
        }
    }
}
