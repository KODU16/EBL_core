package com.ebl.core.fleet;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A deck kiosk has no transferable inventory. Stock stays with its host ship. */
public final class TradeBlock extends Block {
    public TradeBlock(Properties p){super(p);}
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit){
        if(player instanceof ServerPlayer p && !p.isSpectator() && net.neoforged.fml.ModList.get().isLoaded("sable"))
            HaulerMarket.open(p,pos.immutable());
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
