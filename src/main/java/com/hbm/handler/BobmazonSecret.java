package com.hbm.handler;

import com.hbm.items.ModItems;
import com.hbm.util.RefStrings;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Random;
import java.util.Set;

/** Серверная проверка четырёх ответов; совместимость с прежними решениями. */
@Mod.EventBusSubscriber(modid = RefStrings.MODID)
public final class BobmazonSecret {
    private static final Set<String> ACCEPTED = Set.of(
            "41de5c372b0589bbdb80571e87efa95ea9e34b0d74c6005b8eab495b7afd9994",
            "31da6223a100ed348ceb3254ceab67c9cc102cb2a04ac24de0df3ef3479b1036");

    private BobmazonSecret() {}

    @SubscribeEvent
    public static void onClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getLevel() instanceof ServerLevel level)) return;
        BlockPos clicked = event.getPos();
        BlockPos target = new BlockPos(clicked.getX(), clicked.getZ(), clicked.getY());
        if (!level.isInWorldBounds(target) || !level.hasChunkAt(target)
                || !level.mayInteract(event.getEntity(), target)
                || !event.getEntity().mayBuild()
                || !(level.getBlockEntity(target) instanceof SignBlockEntity sign)) return;
        String[] lines = new String[4];
        for (int i = 0; i < lines.length; i++) lines[i] = sign.getFrontText().getMessage(i, false).getString();
        if (!ACCEPTED.contains(digest(lines))) return;
        if (!level.removeBlock(target, false)) return;
        Block.popResource(level, target, new ItemStack(ModItems.BOBMAZON_HIDDEN.get()));
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static String digest(String[] lines) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        long seed = 0;
        for (int i = 0; i < lines.length; i++) {
            byte[] bytes = lines[i].getBytes(StandardCharsets.UTF_8);
            if (bytes.length == 0) return "";
            text.append(lines[i]);
            random.setSeed(seed + bytes[0]);
            text.append(random.nextInt(0xffffff));
            if (i < lines.length - 1) seed = random.nextInt(0xffffff);
        }
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(text.toString().getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
