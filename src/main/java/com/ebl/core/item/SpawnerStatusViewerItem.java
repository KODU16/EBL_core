package com.ebl.core.item;

import com.ebl.core.spawn.SpawnerStatusReporter;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;

/** Right-clicks to print the player's current SableSpawner encounter state. */
public final class SpawnerStatusViewerItem extends Item {
    public SpawnerStatusViewerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            // Keep the item safe when EBL is installed without its optional Spawner integration.
            if (ModList.get().isLoaded("sablespawner")) {
                SpawnerStatusReporter.report(serverPlayer);
            } else {
                player.sendSystemMessage(Component.translatable(
                        "message.ebl_core.spawner_status.unavailable").withStyle(ChatFormatting.RED));
            }
            player.getCooldowns().addCooldown(this, 10);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ebl_core.spawner_status_viewer")
                .withStyle(ChatFormatting.GRAY));
    }
}
