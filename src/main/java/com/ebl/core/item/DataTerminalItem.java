package com.ebl.core.item;

import com.ebl.core.client.terminal.TerminalScreen;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Handheld item that opens the client-side EBL data terminal. */
public final class DataTerminalItem extends Item {
    public DataTerminalItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (level.isClientSide) {
            ClientAccess.openTerminal();
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** Isolates client-only screen classes from dedicated-server class loading. */
    @OnlyIn(Dist.CLIENT)
    private static final class ClientAccess {
        private static void openTerminal() {
            Minecraft.getInstance().setScreen(new TerminalScreen());
        }
    }
}
