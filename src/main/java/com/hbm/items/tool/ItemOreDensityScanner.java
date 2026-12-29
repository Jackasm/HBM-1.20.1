package com.hbm.items.tool;

import com.hbm.items.special.ItemBedrockOreBase;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.FluidTypeHBM;
import com.hbm.items.special.ItemBedrockOreNew.BedrockOreType;
import com.hbm.network.PacketDispatcher;
import com.hbm.network.client.PlayerInformPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class ItemOreDensityScanner extends Item {

    public ItemOreDensityScanner(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity,
                              int slot, boolean selected) {
        if (!(entity instanceof Player player) || level.isClientSide) return;
        if (level.getGameTime() % 5 != 0) return;

        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            BlockPos pos = BlockPos.containing(entity.getX(), entity.getY(), entity.getZ());

            double totalLevel = 0D;
            for (BedrockOreType type : BedrockOreType.values()) {
                double levelDensity = ItemBedrockOreBase.getOreLevel(pos.getX(), pos.getZ(), type);
                totalLevel += levelDensity;
                String densityKey = translateDensity(levelDensity);
                int color = getColor(levelDensity);

                Component message = Component.literal("")
                        .append(Component.translatable("item.hbm.bedrock_ore.type." + type.suffix + ".name"))
                        .append(Component.literal(": " + ((int) (levelDensity * 100) / 100D) + " ("))
                        .append(Component.translatable(densityKey).withStyle(Style.EMPTY.withColor(color)))
                        .append(Component.literal(")"));

                PacketDispatcher.sendTo(new PlayerInformPacket(message, 777 + type.ordinal(), 4000), serverPlayer);
            }

            // Match the tier thresholds and drilling-fluid requirements used by
            // BedrockOreFeature for the current port's generated deposits.
            double average = totalLevel / BedrockOreType.values().length;
            int tier = average > 1.5 ? 4 : average > 1.0 ? 3 : average > 0.75 ? 2 : 1;
            FluidTypeHBM boreFluid = switch (tier) {
                case 4 -> Fluids.SOLVENT.get();
                case 3 -> Fluids.SULFURIC_ACID.get();
                case 2 -> Fluids.WATER.get();
                default -> null;
            };
            int amount = switch (tier) {
                case 4 -> 2000;
                case 3, 2 -> 1000;
                default -> 0;
            };
            Component tierMessage = Component.literal("Tier " + tier).withStyle(Style.EMPTY.withColor(0xFFFF55));
            if (boreFluid != null) {
                tierMessage = tierMessage.copy()
                        .append(Component.literal(" - " + amount + "mB "))
                        .append(boreFluid.getDescription());
            }
            PacketDispatcher.sendTo(new PlayerInformPacket(
                    tierMessage, 777 + BedrockOreType.values().length, 4000), serverPlayer);
        }
    }

    public static String translateDensity(double density) {
        if (density <= 0.1) return "item.ore_density_scanner.verypoor";
        if (density <= 0.35) return "item.ore_density_scanner.poor";
        if (density <= 0.75) return "item.ore_density_scanner.low";
        if (density >= 1.9) return "item.ore_density_scanner.excellent";
        if (density >= 1.65) return "item.ore_density_scanner.veryhigh";
        if (density >= 1.25) return "item.ore_density_scanner.high";
        return "item.ore_density_scanner.moderate";
    }

    public static int getColor(double density) {
        if (density <= 0.1) return 0x8B0000; // Dark Red
        if (density <= 0.35) return 0xFF0000; // Red
        if (density <= 0.75) return 0xFFA500; // Gold
        if (density > 2.0) return 0xFF55FF; // Light purple (original HBM)
        if (density >= 1.9) return 0x00FFFF; // Aqua
        if (density >= 1.65) return 0x0000FF; // Blue
        if (density >= 1.25) return 0x00FF00; // Green
        return 0xFFFF00; // Yellow
    }
}