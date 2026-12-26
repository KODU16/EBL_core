package com.ebl.core.client.terminal;

import com.ebl.core.fleet.FleetOrder;
import com.ebl.core.registry.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.*;

/** Scrollable order and progression pages. The client displays counts, the server decides every transaction. */
final class FleetPage {
    private record Button(int x,int y,int w,int h,int id){}
    private static final List<Button> buttons=new ArrayList<>();
    private static int scroll,max,confirm=-1;
    private static long until;
    private static String active="";
    static void reset(){scroll=max=0;buttons.clear();confirm=-1;active="";}
    static boolean wheel(double dy){
        scroll=Math.clamp(scroll-(int)Math.round(dy*26),0,max);buttons.clear();return true;
    }
    static boolean click(String page,double x,double y){
        if(!active.equals(page))return false;
        for(var b:buttons)if(x>=b.x && x<b.x+b.w && y>=b.y && y<b.y+b.h){
            if(confirm==b.id && System.nanoTime()<until){
                PacketDistributor.sendToServer(new FleetOrder(b.id));confirm=-1;
                // Show the authoritative server receipt in chat after submitting.
                Minecraft.getInstance().setScreen(null);
            }else {confirm=b.id; until=System.nanoTime()+4_000_000_000L;}
            return true;
        }
        return false;
    }
    private final TerminalRenderContext c;
    private int y;
    private FleetPage(TerminalRenderContext c,String page){
        if(!page.equals(active)){reset();active=page;}
        this.c=c;y=c.top()-scroll;buttons.clear();
    }
    private void text(String value,int color){
        for(var l:c.font().split(Component.literal(value),Math.max(40,c.width()-9))){
            c.graphics().drawString(c.font(),l,c.left(),y,color,false);y+=13;
        }
        y+=4;
    }
    private void section(String title){text(title,0xff89ddff);}
    private void note(String value){text(value,0xffd2e4e7);}
    private int item(Item item,int need){
        int n=FleetOrder.count(Minecraft.getInstance().player,item);
        c.graphics().renderItem(item.getDefaultInstance(),c.left(),y);
        c.graphics().drawString(c.font(),n+" / "+need,c.left()+22,y+4,n>=need?0xff85e6b3:0xffffbf83,false);
        y+=20;note(item.getDescription().getString());return n;
    }
    private void order(int id,boolean enabled,String title){
        int w=Math.min(170,c.width()-6),x=c.left();
        boolean pending=confirm==id && System.nanoTime()<until;
        c.graphics().fill(x,y,x+w,y+21,enabled?(pending?0xff835423:0xff205572):0xff393e44);
        c.graphics().drawCenteredString(c.font(),!enabled?"材料不足":pending?"再次点击确认":title,x+w/2,y+6,0xffefffff);
        if(enabled && y>=c.top() && y+21<=c.top()+c.height()) buttons.add(new Button(x,y,w,21,id));
        y+=33;
    }
    private void finish(){
        max=Math.max(0,y+scroll-c.top()-c.height());scroll=Math.min(scroll,max);
        if(max>0){
            int x=c.left()+c.width()-3,h=Math.max(7,c.height()*c.height()/(max+c.height()));
            int top=c.top()+(c.height()-h)*scroll/max;
            c.graphics().fill(x,top,x+2,top+h,0xff87cefa);
        }
    }
    static void market(TerminalRenderContext ctx){
        var p=new FleetPage(ctx,"shop");
        p.section("EAS  /  成品船交付");
        p.note("在主世界或初始星系朝向开阔处下单。交付点在前方 54 格，主世界额外上移 14 格。请自备能源与弹药。");
        for(int i=0;i<FleetOrder.OFFERS.size();i++){
            var o=FleetOrder.OFFERS.get(i);p.section(o.label());
            p.order(i,p.item(o.currency(),o.cost())>=o.cost(),"确认购船");
        }
        p.note("随舰商店 · 世界等级 2 可遇见轻型货船。登船后右键中央通道的双箭头柜台交易，每船限量。");p.finish();
    }
    static void guide(TerminalRenderContext ctx){
        var p=new FleetPage(ctx,"catalog");
        p.section("01   /   残骸回收");
        p.note("在初始星系击毁 XIR。灰色标记为残骸，拆取机械方块可获得随机 GT 零件。一级至五级分别覆盖 ULV–LV、LV–MV、MV–HV、HV–EV、EV–IV。");
        p.section("02   /   舰装制造");
        p.note("同级零件任选一组：电动马达＋传感器、电动泵＋电力活塞、传送带模块＋机械臂、力场发生器＋发射器。工作台合成 1 枚，同级 GT 组装机另加 2 铁锭产出 2 枚。四枚同级模块可合成一枚上级模块。");
        p.note("LV 驾驶与基础推进  ·  MV 储能与机动  ·  HV 中型设备  ·  EV 护盾与重型推进  ·  IV 重型装备  ·  LuV 跃迁  ·  ZPM 星门");
        for(var module:ModBlocks.MODULES){
            var item=module.get();p.note(item.getDescription().getString()+"  × "+FleetOrder.count(Minecraft.getInstance().player,item));
        }
        p.note("在 JEI 搜索 @ebl_core，查看模块的配方与用途。");
        p.finish();
    }
    static void relay(TerminalRenderContext ctx){
        var p=new FleetPage(ctx,"relay");
        var open=FleetOrder.Status.clientOpen;
        p.section("03   /   初始星门  ·  "+(open==null?"连接中":open?"已开放":"未开放"));
        if(!Boolean.TRUE.equals(open)){
            p.note("制造 GT 的 ZPM 组装机，并携带四枚 ZPM 舰装模块。进入初始星系太空后提交，材料将被消耗。解锁对本存档所有玩家永久生效。");
            int m=p.item(FleetOrder.machine(),1),n=p.item(ModBlocks.MODULES.get(6).get(),FleetOrder.MODULE_COST);
            p.order(FleetOrder.ACTIVATE,m>=1 && n>=FleetOrder.MODULE_COST,"提交并开放星门");
        }else p.note("驾驶 Sable 舰船进入星门 200 格范围，使用 DeepSpace 的跃迁控制前往其他星系。");
        p.finish();
    }
}
