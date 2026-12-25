package cn.blockforge.generated.goetysupreme.gui;

import cn.blockforge.generated.goetysupreme.entity.PickupPolicy;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;
import static cn.blockforge.generated.goetysupreme.gui.PlayerMobServantInventoryMenu.*;

/** 面板坐标相对于左上角。过滤格只画图标，从不创建可取出物品的 Slot。 */
public final class PlayerMobServantInventoryScreen extends AbstractContainerScreen<PlayerMobServantInventoryMenu> {
    private static final ResourceLocation PANEL=asset("servant_panel"),LOCK=asset("sprites/item/locked_storage");
    private static final ResourceLocation ICONS=ResourceLocation.parse("minecraft:textures/gui/icons.png");
    private static final ResourceLocation WIDGETS=ResourceLocation.parse("minecraft:textures/gui/widgets.png");
    private static final Item[] TABS={Items.CHEST,Items.RED_BANNER,Items.HOPPER,Items.WRITABLE_BOOK,Items.EXPERIENCE_BOTTLE};
    private static final String[] TITLES={"装备与背包","小队管理","拾取设置","仆从信息","经验管理"};
    private static final String[] EMPTY={"empty_armor_slot_helmet","empty_armor_slot_chestplate","empty_armor_slot_leggings","empty_armor_slot_boots","empty_slot_sword","empty_armor_slot_shield","empty_slot_banner"};
    private static final String[] HINT={"头盔","胸甲","护腿","靴子","主手","副手","队旗"};
    private static final String[] ATTR={"最大生命值","护甲值","盔甲韧性","攻击伤害","攻击速度","移动速度","击退抗性"};
    private static final int INK=0x404040;
    private record Hit(int x,int y,int width,int height,int id,String tip){
        boolean contains(double mx,double my){return mx>=x && my>=y && mx<x+width && my<y+height;}
    }
    private final List<Hit> hits=new ArrayList<>();
    private String tip;
    private int mx,my;
    private int consumedButton=-1;
    private static ResourceLocation asset(String name){return ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID,"textures/gui/"+name+".png");}
    public PlayerMobServantInventoryScreen(PlayerMobServantInventoryMenu menu,Inventory inventory,Component title){
        super(menu,inventory,title);imageWidth=250;imageHeight=menu.getImageHeight();
    }
    @Override protected void init(){super.init();send(menu.page==4?45:menu.page);}
    private void send(int id){if(minecraft!=null && minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    @Override public void render(GuiGraphics g,int x,int y,float partial){
        mx=x-leftPos;my=y-topPos;tip=null;hits.clear();renderBackground(g);super.render(g,x,y,partial);
        if(tip!=null)g.renderComponentTooltip(font,Arrays.stream(tip.split("\n")).map(s->(Component)Component.literal(s)).toList(),x,y);
        else renderTooltip(g,x,y);
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    private void text(GuiGraphics g,String s,int x,int y,int width,int color){g.drawString(font,font.plainSubstrByWidth(s,width),x,y,color,false);}
    private void box(GuiGraphics g,int x,int y,int w,int h){
        g.fill(x,y,x+w,y+h,0xffffffff);g.fill(x,y,x+w-1,y+h-1,0xff373737);g.fill(x+1,y+1,x+w-1,y+h-1,0xff8b8b8b);
    }
    private boolean hit(int x,int y,int w,int h,int id,String desc){
        var area=new Hit(x,y,w,h,id,desc);hits.add(area);boolean over=area.contains(mx,my);if(over && desc!=null)tip=desc;return over;
    }
    private void button(GuiGraphics g,int x,int y,int w,int h,int id,String label,String hint,boolean bright){
        boolean over=hit(x,y,w,h,id,hint);int v=id<0?46:over?86:66;
        g.blitNineSliced(WIDGETS,x,y,w,h,2,200,20,0,v);
        g.drawCenteredString(font,font.plainSubstrByWidth(label,w-4),x+w/2,y+(h-font.lineHeight)/2,id<0?0x999999:bright?0xffdf7d:0xffffff);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int x,int y){
        g.pose().pushPose();g.pose().translate(leftPos,topPos,0);
        try{
            g.blit(PANEL,0,0,0,0,imageWidth,imageHeight);
            for(int i=0;i<TABS.length;i++){
                int tx=8+30*i;boolean hover=hit(tx,0,28,24,i==4?45:i,TITLES[i]);
                if(i!=menu.page){g.fill(tx+2,2,tx+26,23,hover?0x33444444:0x55444444);g.fill(tx,23,tx+28,24,0xff555555);}
                g.renderFakeItem(new ItemStack(TABS[i]),tx+6,4);
            }
            text(g,title.getString(),160,11,85,0xffffff);
            text(g,playerInventoryTitle.getString(),INVENTORY_X,menu.getInventoryLabelY(),162,INK);
            switch(menu.page){case 0->equipment(g);case 1->squad(g);case 2->pickup(g);case 3->details(g);case 4->experience(g);}
        }finally{g.pose().popPose();}
    }
    private void equipment(GuiGraphics g){
        var mob=menu.getServant();if(mob==null)return;
        text(g,"装备",11,31,35,INK);text(g,"仆从背包",STORAGE_X,31,90,INK);
        box(g,52,40,60,76);g.fill(53,41,111,115,0xff161616);
        // 原版预览内部使用屏幕坐标和自己的变换栈。
        g.pose().pushPose();g.pose().translate(-leftPos,-topPos,0);
        try{InventoryScreen.renderEntityInInventoryFollowsMouse(g,leftPos+82,topPos+105,27,82-mx,77-my,mob);}finally{g.pose().popPose();}
        for(int i=0;i<PlayerMobServantInventoryMenu.ARCANE_STORAGE_SIZE;i++){
            int x=STORAGE_X+i%5*18,y=STORAGE_Y+i/5*18;box(g,x-1,y-1,18,18);
            if(i>=menu.getStorageSize()){
                g.fill(x,y,x+16,y+16,0xff686868);g.blit(LOCK,x,y,0,0,16,16,16,16);hit(x,y,16,16,-1,"使用奥术卷轴解锁这五格");
            }
        }
        for(int i=0;i<7;i++){
            var slot=menu.getSlot(menu.getSlotArmorFirst()+i);int x=slot.x,y=slot.y;box(g,x-1,y-1,18,18);
            if(!slot.hasItem()){
                g.blit(asset("sprites/item/"+EMPTY[i]),x,y,0,0,16,16,16,16);
                hit(x,y,16,16,-1,i!=6?HINT[i]:menu.panel.contains("members")?"指挥已暂停\n重新放入任意旗帜以恢复指挥":"队长旗帜\n放入任意旗帜以任命队长");
            }else if(i==6 && mx>=x && mx<x+16 && my>=y && my<y+16)tip=slot.getItem().getHoverName().getString()+"\n取下只暂停指挥，解散请到小队页";
        }
        float max=mob.getMaxHealth(),hp=mob.getHealth();int armor=mob.getArmorValue();
        String health=fmt(hp)+" / "+fmt(max);
        if(max<=40){
            int points=(int)Math.ceil(hp);
            for(int i=0;i<Math.ceil(max/2.0);i++){
                int x=8+i%10*8,y=127-i/10*10;
                g.blit(ICONS,x,y,16,0,9,9);
                if(points>2*i)g.blit(ICONS,x,y,points==2*i+1?61:52,0,9,9);
            }
        }else{
            g.blit(ICONS,8,127,52,0,9,9);text(g,health,19,127,70,INK);
        }
        hit(8,max>20 && max<=40?117:127,81,max>20 && max<=40?19:9,-1,"生命值："+health);
        if(armor<=20){
            for(int i=0;i<10;i++)g.blit(ICONS,92+i*7,127,armor<=2*i?16:armor==2*i+1?25:34,9,9,9);
        }else{
            g.blit(ICONS,92,127,34,9,9,9);text(g,""+armor,104,127,60,INK);
        }
        hit(92,127,72,9,-1,"护甲值："+armor);
        for(int i=0;i<10;i++){
            int x=169+i*7;g.blit(ICONS,x,127,16,27,9,9);
            if(mob.getGuiFoodLevel()>i*2)g.blit(ICONS,x,127,mob.getGuiFoodLevel()==i*2+1?61:52,27,9,9);
        }
        hit(169,127,72,9,-1,"饥饿值："+mob.getGuiFoodLevel()+" / 20");
        text(g,String.format(Locale.ROOT,"饱和度 %.1f",mob.getGuiSaturation()),182,31,64,INK);
    }
    private static String fmt(double v){return java.math.BigDecimal.valueOf(v).setScale(2,java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();}
    private void squad(GuiGraphics g){
        var d=menu.panel;
        if(!d.contains("members")){
            g.renderFakeItem(new ItemStack(Items.RED_BANNER),117,45);
            g.drawCenteredString(font,font.plainSubstrByWidth(d.contains("captain")?"所属队长："+d.getString("captain"):"尚未任命队长",220),125,68,0xffffff);
            text(g,"在装备页的队旗槽放入任意旗帜即可任命。",22,88,212,INK);
            text(g,"用命令聚晶或敕令聚晶选择下属，再右键队长。",10,104,232,INK);return;
        }
        int count=d.getInt("members"),off=d.getInt("offset");
        text(g,(d.getBoolean("active")?"正在指挥":"暂停指挥")+" · 下属 "+count,10,30,154,INK);
        text(g,count==0?"0 / 0":(off+1)+"–"+Math.min(count,off+ROWS)+" / "+count,165,30,78,INK);
        box(g,9,42,211,72);
        for(int i=0;i<ROWS;i++){
            var row=d.getCompound("row"+i);if(!row.hasUUID("id"))continue;
            int y=43+14*i;boolean selected=d.hasUUID("selected") && row.getUUID("id").equals(d.getUUID("selected"));
            String name=row.contains("name")?row.getString("name"):"未加载 · "+row.getUUID("id").toString().substring(0,8);
            boolean over=hit(10,y,209,14,10+i,name+"\n"+row.getUUID("id"));
            g.fill(10,y,219,y+14,selected?0xff344c66:over?0xff565656:i%2==0?0xff363636:0xff404040);
            text(g,name,13,y+3,100,0xffffff);
            if(row.contains("hp"))text(g,fmt(row.getFloat("hp"))+"/"+fmt(row.getFloat("max")),115,y+3,55,0xffaaaa);
            text(g,row.getString("mode"),172,y+3,46,0xffeaaa);
        }
        button(g,222,42,18,18,off>0?4:-1,"▲","向上滚动",false);button(g,222,96,18,18,off+ROWS<count?5:-1,"▼","向下滚动",false);
        boolean confirm=d.getBoolean("confirm");
        button(g,10,117,102,18,confirm?9:d.hasUUID("selected")?7:-1,confirm?"取消":"移出队伍",null,false);
        button(g,128,117,112,18,confirm?6:8,confirm?"确认解散":"解散小队","解散后所有下属脱队，并返还队旗。",confirm);
    }
    private void pickup(GuiGraphics g){
        var d=menu.panel;var p=d.getCompound("filter");boolean global=d.getBoolean("global"),custom=d.getBoolean("custom");
        button(g,9,28,85,15,20,global?"我的全部仆从":"当前仆从",global?"点击切回当前仆从。已独立设置者不受影响。":"点击管理我的全局规则。单独修改后不再继承。",true);
        button(g,96,28,71,15,custom?21:-1,custom?(global?"恢复默认":"恢复继承"):(global?"配置默认":"继承全局"),null,false);
        button(g,169,28,72,15,43,PickupPolicy.bit(p,19)?"白名单":"黑名单","白名单只收指定物品；黑名单从勾选分类中排除。",false);
        String[] labels={"自动拾取","缺物寻找","主人投喂"};
        for(int i=0;i<3;i++){
            boolean on=PickupPolicy.bit(p,16+i);button(g,9+78*i,45,76,15,40+i,labels[i]+(on?" ✓":" ×"),i==0&&!d.getBoolean("master")?"配置文件已关闭自动拾取总开关":i==2?"允许主人扔出的物品越过分类和名单。":null,on);
        }
        for(int i=0;i<16;i++){
            int x=11+58*(i%4),y=60+10*(i/4);boolean on=PickupPolicy.bit(p,i);boolean hover=hit(x,y,57,10,24+i,"白名单模式忽略分类；暗色为关闭。");
            if(hover)g.fill(x-1,y,x+56,y+10,0x44ffffff);
            box(g,x,y,9,9);if(on)g.fill(x+2,y+2,x+7,y+7,0xff37623f);
            text(g,PickupPolicy.TYPES.get(i),x+11,y,46,on?0x203c26:0x676767);
        }
        for(int i=0;i<18;i++){
            int x=9+i%9*18,y=101+i/9*18;
            String id=p.getString("i"+i);var key=ResourceLocation.tryParse(id);var item=key==null?null:ForgeRegistries.ITEMS.getValue(key);
            box(g,x-1,y-1,18,18);if(item!=null && item!=Items.AIR)g.renderFakeItem(new ItemStack(item),x,y);
            hit(x-1,y-1,18,18,50+i,(id.isEmpty()?"物品过滤槽":id)+"\n左键记录光标物品，右键清除。不会消耗物品。");
        }
        boolean retain=d.getBoolean("keep");
        button(g,174,101,67,17,44,retain?"经验保留 ✓":"经验保留 ×","开启后保留修补剩余经验。\n关闭时，主人进入仆从索敌范围后自动返还。",retain);
        text(g,"左录 / 右删",174,123,67,INK);
    }
    private void experience(GuiGraphics g){
        var data=menu.panel;if(data.getInt("page")!=4)return;
        int xp=data.getInt("balance"),wallet=data.getInt("wallet"),result=data.getInt("result");
        text(g,"仆从："+xp+" XP",10,31,139,INK);
        text(g,"等效等级："+cn.blockforge.generated.goetysupreme.entity.ServantExperience.levelFor(xp),150,31,91,INK);
        text(g,"主人："+(wallet<0?"超过范围":wallet+" XP"),10,45,139,INK);
        button(g,150,42,90,16,2,data.getBoolean("retain")?"保留中 · 设置":"自动返还 · 设置","前往拾取设置修改经验保留。",true);
        text(g,"数量",10,66,35,INK);button(g,46,62,18,17,108,"−",null,false);
        box(g,66,62,99,17);g.drawCenteredString(font,data.getBoolean("all")?"全部":Integer.toString(data.getInt("amount")),115,66,0xffffff);
        button(g,167,62,18,17,109,"+",null,false);button(g,187,62,53,17,100,"退格","直接键入经验点数，可按退格删除。",false);
        String[] labels={"1","10","100","1000","全部"};
        for(int i=0;i<labels.length;i++)button(g,10+i*46,82,45,16,101+i,labels[i],null,false);
        button(g,10,102,112,18,106,"给予经验","成功后自动开启当前仆从的经验保留。",true);
        button(g,127,102,113,18,107,"提取经验","按经验点数提取，不直接转移等级。",true);
        text(g,result>0?"转移成功":result<0?"转移失败：检查余额和数量":"键入数字或选择数量，按点数转移。",10,125,230,result<0?0xaa2222:INK);
    }
    @Override public boolean charTyped(char c,int modifiers){
        if(menu.page==4 && c>='0' && c<='9'){send(90+c-'0');return true;}
        return super.charTyped(c,modifiers);
    }
    @Override public boolean keyPressed(int key,int scan,int modifiers){
        if(menu.page==4){
            if(key==259){send(100);return true;}
            if(key>=48 && key<=57 || key>=320 && key<=329)return true;
        }
        return super.keyPressed(key,scan,modifiers);
    }
    private void details(GuiGraphics g){
        var d=menu.panel;var mob=menu.getServant();if(mob==null)return;
        text(g,"主人："+d.getString("owner"),10,31,117,INK);text(g,"行为："+d.getString("mode"),132,31,110,INK);
        text(g,"身份："+(d.contains("members")?d.getBoolean("active")?"队长":"队长（暂停）":d.contains("captain")?"队员":"未编队"),10,45,120,INK);
        text(g,"奥术强化："+(mob.hasArcaneScroll()?"已激活":"未激活"),132,45,110,INK);
        g.fill(10,58,240,59,0xff858585);
        for(int i=0;i<7;i++)text(g,ATTR[i]+"  "+(d.contains("a"+i)?fmt(d.getDouble("a"+i)):"—"),10+122*(i%2),64+i/2*14,112,INK);
        text(g,"生命值  "+fmt(mob.getHealth()),132,106,110,INK);
        text(g,"饥饿值  "+mob.getGuiFoodLevel(),10,123,110,INK);text(g,"饱和度  "+fmt(mob.getGuiSaturation()),132,123,110,INK);
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        consumedButton=-1;
        for(var h:hits)if(h.id>=0 && h.contains(x-leftPos,y-topPos)){
            consumedButton=button;
            if(menu.page==2 && h.id>=50){if(button==1)send(h.id+20);else if(button==0 && !menu.getCarried().isEmpty())send(h.id);}
            else if(button==0){if(h.id<4 || h.id==45){menu.page=h.id==45?4:h.id;hits.clear();}send(h.id);}
            return true;
        }
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean mouseReleased(double x,double y,int button){
        if(button==consumedButton){consumedButton=-1;return true;}
        return super.mouseReleased(x,y,button);
    }
    @Override public boolean mouseScrolled(double x,double y,double delta){
        if(menu.page==1 && isHovering(9,42,231,72,x,y) && delta!=0){send(delta>0?4:5);return true;}
        return super.mouseScrolled(x,y,delta);
    }
}
