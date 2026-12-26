package com.ebl.core.fleet;

import com.ebl.core.registry.ModBlocks;
import com.google.gson.JsonParser;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.*;
import net.minecraft.world.phys.Vec3;
import java.util.*;

/** Use the vanilla merchant screen. Its sound path expects an Entity, kept off-world here. */
final class HaulerMarket extends WanderingTrader {
    private static final Map<ServerSubLevel,java.lang.ref.WeakReference<MerchantMenu>> BUSY=new WeakHashMap<>();
    private final ServerSubLevel ship;
    private final BlockPos kiosk;
    private BlockPos helm;
    private final MerchantOffers offers=new MerchantOffers();
    private final Map<MerchantOffer,String> keys=new IdentityHashMap<>();
    private HaulerMarket(ServerPlayer p,ServerSubLevel ship,BlockPos pos){
        super(EntityType.WANDERING_TRADER,p.level());
        this.ship=ship;kiosk=pos;
        setPos(p.position());
    }
    private boolean nearby(Player p){
        if(p.level()!=level() || ship.isRemoved() || !p.isAlive() || p.isSpectator()
                || !level().getBlockState(kiosk).is(ModBlocks.MARKET.get()))return false;
        // Require the NPC helm on the same intact hull. A detached kiosk cannot keep trading.
        if (Sable.HELPER.getContaining(level(), kiosk) != ship) return false;
        if (helm == null) helm = findHelm();
        if (helm == null || Sable.HELPER.getContaining(level(), helm) != ship
                || !isHelm(level().getBlockState(helm))) return false;
        var eye = p.getEyePosition();
        var riding = Sable.HELPER.getContaining(p.level(), p.blockPosition());
        if (riding != null) eye = riding.logicalPose().transformPosition(eye);
        return ship.logicalPose().transformPosition(Vec3.atCenterOf(kiosk)).distanceToSqr(eye) <= 64;
    }

    private static boolean isHelm(net.minecraft.world.level.block.state.BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString().equals("vsie:automatic_control_seat");
    }

    // Cache the helm position for the duration of this trade.
    private BlockPos findHelm() {
        for(var holder:ship.getPlot().getLoadedChunks()){
            var chunk=holder.getChunk();
            if(chunk==null) continue;
            for(var be:chunk.getBlockEntities().values()){
                if (!be.isRemoved() && isHelm(be.getBlockState())) return be.getBlockPos().immutable();
            }
        }
        return null;
    }
    @Override public MerchantOffers getOffers(){return offers;}
    @Override public void notifyTrade(MerchantOffer offer){
        offer.increaseUses();
        var tag=ship.getUserDataTag().copy();
        tag.putInt(keys.get(offer),offer.getUses());
        ship.setUserDataTag(tag);
    }
    static void open(ServerPlayer p,BlockPos pos){
        if(!(Sable.HELPER.getContaining(p.level(),pos) instanceof ServerSubLevel ship))return;
        var tag=ship.getUserDataTag();
        if(tag==null || !tag.getBoolean("sablespawner:eas_patrol")
                || !tag.getCompound("vsie:spawner_ship_label").getString("Blueprint").contains("hauler"))return;
        var trader=new HaulerMarket(p,ship,pos);
        if(!trader.nearby(p))return;
        var ref=BUSY.get(ship);
        if(ref!=null && ref.get()!=null){
            var active=ref.get();
            if(p.server.getPlayerList().getPlayers().stream().anyMatch(other->other.containerMenu==active)){
                p.displayClientMessage(Component.literal("货船正在为另一位船员结算"),true);return;
            }
        }
        int rank=net.neoforged.fml.ModList.get().isLoaded("sablespawner")
                ? com.ebl.core.spawn.SpawnerProgressProvider.snapshot(p,0).level():1;
        // Offers are re-read on each docking. Stable IDs preserve purchases after reload.
        try(var reader=p.server.getResourceManager().openAsReader(ResourceLocation.parse("ebl_core:shop_offers/hauler.json"))){
            for(var element:JsonParser.parseReader(reader).getAsJsonArray()){
                var row=element.getAsJsonObject();
                if(rank<row.get("level").getAsInt())continue;
                String key="ebl_core:sold/"+row.get("id").getAsString();
                var buy=BuiltInRegistries.ITEM.get(ResourceLocation.parse(row.get("input").getAsString()));
                var sell=BuiltInRegistries.ITEM.get(ResourceLocation.parse(row.get("output").getAsString()));
                if(buy==net.minecraft.world.item.Items.AIR || sell==net.minecraft.world.item.Items.AIR)continue;
                int price=row.get("price").getAsInt(),qty=row.get("count").getAsInt(),limit=row.get("stock").getAsInt();
                if(price<1 || price>buy.getDefaultMaxStackSize() || qty<1 || qty>sell.getDefaultMaxStackSize() || limit<1)continue;
                var offer=new MerchantOffer(new ItemCost(buy,price),Optional.empty(),new ItemStack(sell,qty),
                        Math.max(0,tag.getInt(key)),limit,0,0f);
                trader.offers.add(offer);trader.keys.put(offer,key);
            }
        }catch(Exception e){com.mojang.logging.LogUtils.getLogger().error("EBL hauler offers unavailable",e);return;}
        if(trader.offers.isEmpty())return;
        trader.setTradingPlayer(p);
        var id=p.openMenu(new SimpleMenuProvider((sync,inv,player)->new MerchantMenu(sync,inv,trader){
            @Override public boolean stillValid(Player who){return super.stillValid(who)&&trader.nearby(who);}
        },Component.literal("EAS  /  随舰商店")));
        if(id.isPresent() && p.containerMenu instanceof MerchantMenu menu){
            BUSY.put(ship,new java.lang.ref.WeakReference<>(menu));
            p.sendMerchantOffers(id.getAsInt(),trader.offers,0,0,false,false);
        }
    }
}
