package com.ebl.core.fleet;

import com.ebl.core.registry.ModBlocks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Only an offer number crosses the network. Prices, blueprints and payment are server-owned. */
public record FleetOrder(int index) implements CustomPacketPayload {
    public record Offer(String label,String file,int tier,int cost) {
        public Item currency(){return ModBlocks.MODULES.get(tier).get();}
    }
    public static final java.util.List<Offer> OFFERS=java.util.List.of(
        new Offer("Light Ship · 轻型舰","light_ship",1,24),
        new Offer("Light Hauler · 轻型货船","light_hauler",2,32),
        new Offer("Falco · 轻型护卫舰","falco",3,48));
    public static final int ACTIVATE=100;
    public static final int MODULE_COST=4;
    public static Item machine(){return BuiltInRegistries.ITEM.get(ResourceLocation.parse("gtceu:zpm_assembler"));}
    private static final Type<FleetOrder> TYPE=new Type<>(ResourceLocation.parse("ebl_core:fleet_order"));
    private static final StreamCodec<FriendlyByteBuf,FleetOrder> CODEC=CustomPacketPayload.codec(
            (p,b)->b.writeVarInt(p.index),b->new FleetOrder(b.readVarInt()));
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void register(RegisterPayloadHandlersEvent event){
        var reg=event.registrar("1");
        reg.playToServer(TYPE,CODEC,(msg,ctx)->ctx.enqueueWork(()->{
            if(ctx.player() instanceof ServerPlayer p && p.isAlive() && !p.isSpectator()
                    && p.isHolding(ModBlocks.DATA_TERMINAL.get())) msg.handle(p);
        }));
        reg.playToClient(Status.TYPE,Status.CODEC,(msg,ctx)->ctx.enqueueWork(()->Status.clientOpen=msg.open));
    }
    public record Status(boolean open) implements CustomPacketPayload {
        public static Boolean clientOpen;
        private static final Type<Status> TYPE=new Type<>(ResourceLocation.parse("ebl_core:relay_status"));
        private static final StreamCodec<FriendlyByteBuf,Status> CODEC=CustomPacketPayload.codec(
                (p,b)->b.writeBoolean(p.open),b->new Status(b.readBoolean()));
        public Type<? extends CustomPacketPayload> type(){return TYPE;}
    }
    public static void status(ServerPlayer p){
        PacketDistributor.sendToPlayer(p,new Status(RelayState.get(p.server).open()));
    }
    private static void pay(ServerPlayer p,Item item,int amount){
        for(var s:p.getInventory().items) if(s.is(item)&&amount>0){
            int n=Math.min(amount,s.getCount());s.shrink(n);amount-=n;
        }
        p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();
    }
    public static int count(net.minecraft.world.entity.player.Player p,Item item){
        int n=0;for(var s:p.getInventory().items) if(s.is(item)) n+=s.getCount();return n;
    }
    private void handle(ServerPlayer p) {
        if(p.getCooldowns().isOnCooldown(ModBlocks.DATA_TERMINAL.get())) return;
        if(index!=ACTIVATE && (index<0 || index>=OFFERS.size())) return;
        p.getCooldowns().addCooldown(ModBlocks.DATA_TERMINAL.get(),20);
        String result;
        if(index==ACTIVATE){
            var state=RelayState.get(p.server);
            var module=ModBlocks.MODULES.get(6).get();
            if(state.open()) result="本存档的初始星门已开放";
            else if(!ModList.get().isLoaded("deepspace")) result="未安装 DeepSpace";
            else if(!p.level().dimension().location().toString().equals("deepspace:space")) result="请前往初始星系太空提交";
            else if(machine()==net.minecraft.world.item.Items.AIR || count(p,machine())<1 || count(p,module)<MODULE_COST)
                result="需要 ZPM 组装机 ×1 和 ZPM 舰装模块 ×4";
            else {
                pay(p,machine(),1);pay(p,module,MODULE_COST);state.activate();
                result="初始星门已开放，全体玩家可通过星门前往其他星系";
            }
        } else {
            var offer=OFFERS.get(index);
            if(count(p,offer.currency())<offer.cost()) result="背包中的舰装模块不足";
            else if(!ModList.get().isLoaded("sable_schematic_api") || !ModList.get().isLoaded("sable")
                    || !ModList.get().isLoaded("vsie") || !ModList.get().isLoaded("deepspace")) result="缺少交付舰船需要的模组";
            else {
                try {
                    result=ShipDelivery.place(p,offer);
                    if(result==null){pay(p,offer.currency(),offer.cost());result=offer.label()+" 已交付，请查看前方";}
                } catch(Exception ex){
                    com.mojang.logging.LogUtils.getLogger().error("EBL ship delivery failed {}",offer.file(),ex);
                    result="交付失败，未扣款，请检查服务器日志";
                }
            }
        }
        status(p);
        p.sendSystemMessage(Component.literal("[EBL] "+result));
    }
}
