package com.ebl.core.item;

import com.ebl.core.spawn.SpawnPauseClientState;
import com.ebl.core.spawn.SpawnPauseControl;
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

/** Right-click toggles this save's shared hostile spawn and protection clocks. */
public final class EnemySpawnSwitchItem extends Item {
    public EnemySpawnSwitchItem(Properties properties) { super(properties); }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            boolean paused = SpawnPauseControl.toggle(serverPlayer.server);
            player.getCooldowns().addCooldown(this, 10);
            player.displayClientMessage(Component.translatable(paused
                    ? "message.ebl_core.enemy_spawn_paused" : "message.ebl_core.enemy_spawn_running")
                    .withStyle(paused ? ChatFormatting.RED : ChatFormatting.GREEN), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context,
                                          List<Component> tooltip, TooltipFlag flag) {
        // The status comes from the world, so newly obtained stacks show the correct state too.
        boolean paused = SpawnPauseClientState.isPaused();
        tooltip.add(Component.translatable(paused ? "tooltip.ebl_core.spawn_paused" : "tooltip.ebl_core.spawn_running")
                .withStyle(paused ? ChatFormatting.RED : ChatFormatting.GREEN));
        tooltip.add(Component.translatable("tooltip.ebl_core.spawn_switch").withStyle(ChatFormatting.GRAY));
    }
}
