package com.hbm.handler.ability;

import com.hbm.items.tool.ItemToolAbility;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.minecraft.core.Direction;
import java.util.WeakHashMap;
import java.util.Map;


@Mod.EventBusSubscriber
public class ToolAbilityHandler {
    private record Target(BlockPos pos, Direction face) {}
    private static final Map<Player, Target> TARGETS = new WeakHashMap<>();

    public static Direction miningFace(Player player, BlockPos pos) {
        Target target = TARGETS.get(player);
        return target != null && target.pos().equals(pos) ? target.face() : null;
    }

    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void onBlockBroken(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (player == null || player.level().isClientSide || event.isCanceled() || ItemToolAbility.isExtraMining()) return;

        ItemStack stack = player.getMainHandItem();

        if (stack.getItem() instanceof ItemToolAbility tool) {

            Level world = player.level();
            BlockPos pos = event.getPos();
            BlockState state = event.getState();

            ItemToolAbility.Configuration config = tool.getConfiguration(stack);
            ToolPreset preset = config.getActivePreset();

            // Non-explosive area mining runs from mineBlock after the central use cost.
            if (preset.areaAbility != IToolAreaAbility.NONE && preset.areaAbility != IToolAreaAbility.EXPLOSION) return;
            if (preset.areaAbility == IToolAreaAbility.EXPLOSION && preset.areaAbility.isAllowed() && tool.canOperate(stack)
                    && tool.isCorrectToolForDrops(stack, state) && state.getDestroyProgress(player, world, pos) > 0) {
                event.setCanceled(true);
                preset.areaAbility.onDig(preset.areaAbilityLevel, world, pos, state, miningFace(player, pos), player, tool);
                tool.consumeAbilityUse(stack, player);
                return;
            }

            // Harvest transformations run in ToolLootModifier.
        }
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (!event.getLevel().isClientSide && !event.isCanceled() && event.getFace() != null) {
            TARGETS.put(event.getEntity(), new Target(event.getPos().immutable(), event.getFace()));
        }
    }


}